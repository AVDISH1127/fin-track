package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FinTrackConstants
import com.example.data.FinTrackRepository
import com.example.data.Transaction
import com.example.data.UserProfile
import com.example.data.isSampleEntry
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class QuickFilter(val label: String) {
    ALL("All"),
    THIS_MONTH("This Month"),
    FOOD_DINING("Food & Dining"),
    TRANSPORT("Transport"),
    OVER_50("> ₹50"),
    TAX_DEDUCTIBLE("Tax Deductible"),
    GROCERY("Grocery"),
    BILLS("Bills"),
    HEALTH("Health")
}

enum class SortOption(val label: String) {
    NEWEST_FIRST("Newest First"),
    OLDEST_FIRST("Oldest First"),
    AMOUNT_HIGH_LOW("Amount: High to Low"),
    AMOUNT_LOW_HIGH("Amount: Low to High")
}

data class AdvancedFilterState(
    val sortOption: SortOption = SortOption.NEWEST_FIRST,
    val paymentMethod: String? = null,
    val statusTag: String? = null,
    val minAmount: Double? = null,
    val recurringOnly: Boolean = false
) {
    val activeCount: Int
        get() {
            var count = 0
            if (sortOption != SortOption.NEWEST_FIRST) count++
            if (paymentMethod != null) count++
            if (statusTag != null) count++
            if (minAmount != null && minAmount > 0.0) count++
            if (recurringOnly) count++
            return count
        }
}

data class TransactionDateGroup(
    val dateLabel: String,
    val transactions: List<Transaction>,
    val dayTotal: Double,
    val isToday: Boolean
)

data class CategoryBreakdown(
    val category: String,
    val totalAmount: Double,
    val percentage: Float,
    val transactionCount: Int
)

data class ReconciliationSummary(
    val selectedMonthKey: String,
    val monthLabel: String,
    val totalExpenses: Double,
    val transactionCount: Int,
    val dailyAverage: Double,
    val budgetLimit: Double,
    val budgetProgressFraction: Float,
    val budgetPercent: Int,
    val deltaVsPreviousPercent: Double?,
    val isSpendingDown: Boolean,
    val isPacedOnBudget: Boolean
)

data class FinTrackDashboardData(
    val profile: UserProfile,
    val allTransactions: List<Transaction>,
    val monthTransactions: List<Transaction>,
    val filteredTransactions: List<Transaction>,
    val groupedFeed: List<TransactionDateGroup>,
    val reconciliation: ReconciliationSummary,
    val categoryBreakdowns: List<CategoryBreakdown>,
    val recurringTransactions: List<Transaction>,
    val searchQuery: String,
    val activeQuickFilter: QuickFilter,
    val advancedFilter: AdvancedFilterState,
    val displayedFilterBadgeCount: Int,
    val sampleTransactionCount: Int,
    val availableMonthOptions: List<Pair<String, String>>
) {
    val hasSampleData: Boolean get() = sampleTransactionCount > 0
}

class FinTrackViewModel(
    private val repository: FinTrackRepository,
    private val currentUserId: String,
    private val userDisplayName: String,
    private val userEmail: String?
) : ViewModel() {

    private val _selectedMonthKey = MutableStateFlow("2024-10")
    val selectedMonthKey: StateFlow<String> = _selectedMonthKey.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _activeQuickFilter = MutableStateFlow(QuickFilter.ALL)
    val activeQuickFilter: StateFlow<QuickFilter> = _activeQuickFilter.asStateFlow()

    private val _advancedFilter = MutableStateFlow(AdvancedFilterState())
    val advancedFilter: StateFlow<AdvancedFilterState> = _advancedFilter.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _snackbarMessages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarMessages: SharedFlow<String> = _snackbarMessages.asSharedFlow()

    private val profileFlow: StateFlow<UserProfile?> = repository.observeUserProfile(currentUserId)
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing profile", firestoreError ?: error)
            emit(null)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = null
        )

    private val transactionsState: StateFlow<UiState<List<Transaction>>> =
        repository.observeTransactions(currentUserId)
            .map<List<Transaction>, UiState<List<Transaction>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing transactions", rootError)
                emit(UiState.Error(rootError.message ?: "Unable to sync your transactions."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    private data class FilterInputs(
        val monthKey: String,
        val query: String,
        val quickFilter: QuickFilter,
        val advancedFilter: AdvancedFilterState
    )

    private val filterInputsFlow = combine(
        _selectedMonthKey,
        _searchQuery,
        _activeQuickFilter,
        _advancedFilter
    ) { month, query, quick, advanced ->
        FilterInputs(month, query, quick, advanced)
    }

    val uiState: StateFlow<UiState<FinTrackDashboardData>> = combine(
        transactionsState,
        profileFlow,
        filterInputsFlow
    ) { txnState, profile, filters ->
        when (txnState) {
            is UiState.Loading -> UiState.Loading
            is UiState.Error -> UiState.Error(txnState.message)
            is UiState.Success -> {
                val effectiveProfile = profile ?: UserProfile(
                    userId = currentUserId,
                    displayName = userDisplayName.ifBlank { "FinTrack Member" },
                    email = userEmail,
                    monthlyBudgetLimit = 2000.0,
                    currencySymbol = "₹"
                )
                UiState.Success(
                    buildDashboardData(
                        profile = effectiveProfile,
                        allTransactions = txnState.data,
                        filters = filters
                    )
                )
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading
    )

    init {
        viewModelScope.launch {
            val result = repository.ensureProfileAndSeedOnce(
                userId = currentUserId,
                displayName = userDisplayName,
                email = userEmail
            )
            if (result.isFailure) {
                val msg = result.exceptionOrNull()?.localizedMessage
                    ?: "Could not initialize your FinTrack profile."
                _snackbarMessages.tryEmit(msg)
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun clearSearch() {
        _searchQuery.value = ""
    }

    fun selectMonth(monthKey: String) {
        _selectedMonthKey.value = monthKey
    }

    fun selectQuickFilter(filter: QuickFilter) {
        if (filter == QuickFilter.THIS_MONTH) {
            _selectedMonthKey.value = "2024-10"
        }
        _activeQuickFilter.value = if (_activeQuickFilter.value == filter && filter != QuickFilter.ALL) {
            QuickFilter.ALL
        } else {
            filter
        }
    }

    fun updateAdvancedFilter(newFilter: AdvancedFilterState) {
        _advancedFilter.value = newFilter
    }

    fun resetAllFilters() {
        _searchQuery.value = ""
        _activeQuickFilter.value = QuickFilter.ALL
        _advancedFilter.value = AdvancedFilterState()
    }

    fun addTransaction(transaction: Transaction, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.addTransaction(currentUserId, transaction)
            _isSaving.value = false
            result.fold(
                onSuccess = {
                    _snackbarMessages.tryEmit("Added ${transaction.merchant} (-₹${formatAmount(transaction.amount)})")
                    onSuccess()
                },
                onFailure = { error ->
                    _snackbarMessages.tryEmit(error.localizedMessage ?: "Failed to add transaction.")
                }
            )
        }
    }

    fun updateTransaction(
        transactionId: String,
        updated: Transaction,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.updateTransaction(currentUserId, transactionId, updated)
            _isSaving.value = false
            result.fold(
                onSuccess = {
                    _snackbarMessages.tryEmit("Updated ${updated.merchant}")
                    onSuccess()
                },
                onFailure = { error ->
                    _snackbarMessages.tryEmit(error.localizedMessage ?: "Failed to update transaction.")
                }
            )
        }
    }

    fun deleteTransaction(transaction: Transaction, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.deleteTransaction(currentUserId, transaction.id)
            _isSaving.value = false
            result.fold(
                onSuccess = {
                    _snackbarMessages.tryEmit("Deleted ${transaction.merchant}")
                    onSuccess()
                },
                onFailure = { error ->
                    _snackbarMessages.tryEmit(error.localizedMessage ?: "Failed to delete transaction.")
                }
            )
        }
    }

    fun toggleTaxDeductible(transaction: Transaction) {
        if (transaction.id.isBlank()) return
        viewModelScope.launch {
            val newTaxState = !transaction.taxDeductible
            val newStatus = when {
                newTaxState && transaction.statusTag == "Cleared" -> "HSA Tagged"
                !newTaxState && transaction.statusTag == "HSA Tagged" -> "Cleared"
                else -> transaction.statusTag
            }
            val result = repository.toggleTaxDeductible(
                userId = currentUserId,
                transactionId = transaction.id,
                taxDeductible = newTaxState,
                statusTag = newStatus
            )
            result.fold(
                onSuccess = {
                    val label = if (newTaxState) "Marked as Tax Deductible" else "Removed Tax Deductible flag"
                    _snackbarMessages.tryEmit("${transaction.merchant}: $label")
                },
                onFailure = { error ->
                    _snackbarMessages.tryEmit(error.localizedMessage ?: "Failed to update tax status.")
                }
            )
        }
    }

    fun clearSampleData(onSuccess: () -> Unit = {}) {
        val currentTxns = (transactionsState.value as? UiState.Success)?.data.orEmpty()
        val sampleIds = currentTxns.filter { it.isSampleEntry() }.map { it.id }
        if (sampleIds.isEmpty()) {
            _snackbarMessages.tryEmit("No sample transactions left to clear.")
            onSuccess()
            return
        }
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.clearSampleTransactions(currentUserId, sampleIds)
            _isSaving.value = false
            result.fold(
                onSuccess = { clearedCount ->
                    _snackbarMessages.tryEmit("Cleared $clearedCount sample transactions. Your own entries are safe.")
                    onSuccess()
                },
                onFailure = { error ->
                    _snackbarMessages.tryEmit(error.localizedMessage ?: "Failed to clear sample data.")
                }
            )
        }
    }

    fun updateMonthlyBudgetLimit(newLimit: Double, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.updateMonthlyBudgetLimit(currentUserId, newLimit)
            _isSaving.value = false
            result.fold(
                onSuccess = {
                    _snackbarMessages.tryEmit("Monthly spend limit set to ₹${formatAmount(newLimit)}")
                    onSuccess()
                },
                onFailure = { error ->
                    _snackbarMessages.tryEmit(error.localizedMessage ?: "Failed to update budget limit.")
                }
            )
        }
    }

    fun buildExportCsv(data: FinTrackDashboardData): String {
        val sb = StringBuilder()
        sb.appendLine("Date,Time,Merchant,Category,Payment Method,Amount (INR),Status,Tax Deductible,Note")
        data.filteredTransactions.forEach { t ->
            val safeMerchant = t.merchant.replace("\"", "\"\"")
            val safeNote = (t.note ?: "").replace("\"", "\"\"")
            sb.appendLine(
                "\"${t.dateLabel}\",\"${t.timeLabel}\",\"$safeMerchant\",\"${t.category}\",\"${t.paymentMethod}\",${String.format(Locale.US, "%.2f", t.amount)},\"${t.statusTag}\",${t.taxDeductible},\"$safeNote\""
            )
        }
        return sb.toString()
    }

    private fun buildDashboardData(
        profile: UserProfile,
        allTransactions: List<Transaction>,
        filters: FilterInputs
    ): FinTrackDashboardData {
        val monthTransactions = if (filters.monthKey == "ALL") {
            allTransactions
        } else {
            allTransactions.filter { it.monthKey == filters.monthKey }
        }

        val queryLower = filters.query.trim().lowercase(Locale.getDefault())
        val filtered = monthTransactions.filter { txn ->
            val matchesQuery = queryLower.isEmpty() ||
                txn.merchant.lowercase(Locale.getDefault()).contains(queryLower) ||
                txn.category.lowercase(Locale.getDefault()).contains(queryLower) ||
                txn.paymentMethod.lowercase(Locale.getDefault()).contains(queryLower) ||
                txn.statusTag.lowercase(Locale.getDefault()).contains(queryLower) ||
                (txn.note?.lowercase(Locale.getDefault())?.contains(queryLower) == true) ||
                formatAmount(txn.amount).contains(queryLower)

            val matchesQuick = when (filters.quickFilter) {
                QuickFilter.ALL, QuickFilter.THIS_MONTH -> true
                QuickFilter.FOOD_DINING -> txn.category.equals("Food & Dining", ignoreCase = true) ||
                    txn.category.equals("Coffee", ignoreCase = true) ||
                    txn.category.equals("Food & Drink", ignoreCase = true)
                QuickFilter.TRANSPORT -> txn.category.equals("Transport", ignoreCase = true)
                QuickFilter.OVER_50 -> txn.amount > 50.0
                QuickFilter.TAX_DEDUCTIBLE -> txn.taxDeductible
                QuickFilter.GROCERY -> txn.category.equals("Grocery", ignoreCase = true)
                QuickFilter.BILLS -> txn.category.equals("Bills", ignoreCase = true)
                QuickFilter.HEALTH -> txn.category.equals("Health", ignoreCase = true)
            }

            val adv = filters.advancedFilter
            val matchesPayment = adv.paymentMethod == null ||
                txn.paymentMethod.equals(adv.paymentMethod, ignoreCase = true)
            val matchesStatus = adv.statusTag == null ||
                txn.statusTag.equals(adv.statusTag, ignoreCase = true)
            val matchesMin = adv.minAmount == null || txn.amount >= adv.minAmount
            val matchesRecurring = !adv.recurringOnly || txn.recurring

            matchesQuery && matchesQuick && matchesPayment && matchesStatus && matchesMin && matchesRecurring
        }

        val sorted = when (filters.advancedFilter.sortOption) {
            SortOption.NEWEST_FIRST -> filtered.sortedByDescending { it.occurredAtMillis }
            SortOption.OLDEST_FIRST -> filtered.sortedBy { it.occurredAtMillis }
            SortOption.AMOUNT_HIGH_LOW -> filtered.sortedByDescending { it.amount }
            SortOption.AMOUNT_LOW_HIGH -> filtered.sortedBy { it.amount }
        }

        val grouped = sorted
            .groupBy { it.dateLabel }
            .map { (label, items) ->
                TransactionDateGroup(
                    dateLabel = label,
                    transactions = items,
                    dayTotal = items.sumOf { it.amount },
                    isToday = label.startsWith("Today", ignoreCase = true)
                )
            }

        val totalMonthExpenses = monthTransactions.sumOf { it.amount }
        val daysDivisor = when (filters.monthKey) {
            "2024-10" -> 30.0
            "2024-09" -> 30.0
            "ALL" -> 60.0
            else -> 30.0
        }
        val dailyAverage = if (totalMonthExpenses > 0.0) totalMonthExpenses / daysDivisor else 0.0
        val budgetLimit = profile.monthlyBudgetLimit.coerceAtLeast(1.0)
        val rawFraction = (totalMonthExpenses / budgetLimit).toFloat()
        val budgetPercent = (rawFraction * 100f).roundToInt()

        val previousMonthKey = when (filters.monthKey) {
            "2024-10" -> "2024-09"
            "2024-11" -> "2024-10"
            else -> null
        }
        val previousMonthTotal = previousMonthKey?.let { key ->
            allTransactions.filter { it.monthKey == key }.sumOf { it.amount }
        }
        val deltaPercent = if (previousMonthTotal != null && previousMonthTotal > 0.0) {
            ((totalMonthExpenses - previousMonthTotal) / previousMonthTotal) * 100.0
        } else {
            null
        }

        val reconciliation = ReconciliationSummary(
            selectedMonthKey = filters.monthKey,
            monthLabel = FinTrackConstants.monthDisplayName(filters.monthKey),
            totalExpenses = totalMonthExpenses,
            transactionCount = monthTransactions.size,
            dailyAverage = dailyAverage,
            budgetLimit = budgetLimit,
            budgetProgressFraction = rawFraction.coerceIn(0f, 1f),
            budgetPercent = budgetPercent,
            deltaVsPreviousPercent = deltaPercent?.let { abs(it) },
            isSpendingDown = (deltaPercent ?: 0.0) <= 0.0,
            isPacedOnBudget = rawFraction <= 0.85f
        )

        val categoryBreakdowns = monthTransactions
            .groupBy { it.category }
            .map { (category, list) ->
                val sum = list.sumOf { it.amount }
                CategoryBreakdown(
                    category = category,
                    totalAmount = sum,
                    percentage = if (totalMonthExpenses > 0.0) (sum / totalMonthExpenses).toFloat() else 0f,
                    transactionCount = list.size
                )
            }
            .sortedByDescending { it.totalAmount }

        val recurringList = allTransactions
            .filter { it.recurring }
            .distinctBy { it.merchant }
            .sortedByDescending { it.amount }

        val activeQuickCount = if (filters.quickFilter != QuickFilter.ALL) 1 else 0
        val badgeCount = filters.advancedFilter.activeCount + activeQuickCount
        val sampleCount = allTransactions.count { it.isSampleEntry() }

        val dynamicMonths = linkedMapOf<String, String>()
        allTransactions
            .map { it.monthKey }
            .distinct()
            .sortedDescending()
            .forEach { key -> dynamicMonths[key] = FinTrackConstants.monthDisplayName(key) }
        FinTrackConstants.MONTH_OPTIONS.forEach { (key, label) ->
            if (!dynamicMonths.containsKey(key)) {
                dynamicMonths[key] = label
            }
        }
        val orderedMonths = dynamicMonths.entries
            .filter { it.key != "ALL" }
            .sortedByDescending { it.key }
            .map { it.key to it.value } + ("ALL" to "All Months")

        return FinTrackDashboardData(
            profile = profile,
            allTransactions = allTransactions,
            monthTransactions = monthTransactions,
            filteredTransactions = sorted,
            groupedFeed = grouped,
            reconciliation = reconciliation,
            categoryBreakdowns = categoryBreakdowns,
            recurringTransactions = recurringList,
            searchQuery = filters.query,
            activeQuickFilter = filters.quickFilter,
            advancedFilter = filters.advancedFilter,
            displayedFilterBadgeCount = badgeCount,
            sampleTransactionCount = sampleCount,
            availableMonthOptions = orderedMonths
        )
    }

    companion object {
        private const val TAG = "FinTrackVM"
        private const val STOP_TIMEOUT_MILLIS = 5000L

        fun formatAmount(amount: Double): String {
            return String.format(Locale.US, "%,.2f", amount)
        }
    }
}
