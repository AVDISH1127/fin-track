package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.FinTrackConstants
import com.example.data.Transaction
import com.example.data.UserProfile
import com.example.ui.theme.GlacierError
import com.example.ui.theme.GlacierOnPrimary
import com.example.ui.theme.GlacierOnSurface
import com.example.ui.theme.GlacierOnSurfaceVariant
import com.example.ui.theme.GlacierOutline
import com.example.ui.theme.GlacierOutlineVariant
import com.example.ui.theme.GlacierPrimary
import com.example.ui.theme.GlacierPrimaryContainer
import com.example.ui.theme.GlacierSurface
import com.example.ui.theme.GlacierSurfaceContainer
import com.example.ui.theme.GlacierSurfaceContainerHigh
import com.example.ui.theme.GlacierTertiary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.viewmodel.AdvancedFilterState
import com.example.viewmodel.FinTrackDashboardData
import com.example.viewmodel.FinTrackViewModel
import com.example.viewmodel.SortOption
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditTransactionSheet(
    existingTransaction: Transaction?,
    defaultMonthKey: String,
    presetCategory: String? = null,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (Transaction) -> Unit,
    onDelete: ((Transaction) -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isEditing = existingTransaction != null

    val initialOccurredMillis = remember(existingTransaction, defaultMonthKey) {
        existingTransaction?.occurredAtMillis ?: when (defaultMonthKey) {
            "2024-10" -> 1729775700000L
            "2024-09" -> 1727700000000L
            "2024-11" -> 1730460000000L
            else -> System.currentTimeMillis()
        }
    }
    val initialParts = remember(existingTransaction, initialOccurredMillis) {
        if (existingTransaction != null) {
            com.example.data.FormattedDateTimeParts(
                monthKey = existingTransaction.monthKey,
                dateLabel = existingTransaction.dateLabel,
                timeLabel = existingTransaction.timeLabel
            )
        } else {
            FinTrackConstants.formatDateTimeParts(initialOccurredMillis)
        }
    }

    var merchant by remember(existingTransaction) { mutableStateOf(existingTransaction?.merchant ?: "") }
    var amountText by remember(existingTransaction) {
        mutableStateOf(
            if (existingTransaction != null) String.format(Locale.US, "%.2f", existingTransaction.amount) else ""
        )
    }
    var category by remember(existingTransaction, presetCategory) {
        mutableStateOf(existingTransaction?.category ?: presetCategory ?: "Food & Dining")
    }
    var paymentMethod by remember(existingTransaction) {
        mutableStateOf(existingTransaction?.paymentMethod ?: "Visa *4821")
    }
    var statusTag by remember(existingTransaction) {
        mutableStateOf(existingTransaction?.statusTag ?: "Cleared")
    }
    var occurredAtMillis by remember(existingTransaction, initialOccurredMillis) {
        mutableStateOf(initialOccurredMillis)
    }
    var monthKey by remember(existingTransaction, initialParts) { mutableStateOf(initialParts.monthKey) }
    var dateLabel by remember(existingTransaction, initialParts) { mutableStateOf(initialParts.dateLabel) }
    var timeLabel by remember(existingTransaction, initialParts) { mutableStateOf(initialParts.timeLabel) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var taxDeductible by remember(existingTransaction) {
        mutableStateOf(existingTransaction?.taxDeductible ?: false)
    }
    var recurring by remember(existingTransaction) {
        mutableStateOf(existingTransaction?.recurring ?: false)
    }
    var note by remember(existingTransaction) { mutableStateOf(existingTransaction?.note ?: "") }
    var validationError by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = GlacierSurface,
        contentColor = GlacierOnSurface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CategoryIconBadge(category = category, merchant = merchant)
                    Column {
                        Text(
                            text = if (isEditing) "Edit Transaction" else "Log New Expense",
                            style = MaterialTheme.typography.titleLarge,
                            color = GlacierOnSurface
                        )
                        Text(
                            text = if (isEditing) "Update ledger entry in real time" else "Synced instantly to FinTrack cloud",
                            style = MaterialTheme.typography.bodySmall,
                            color = GlacierOnSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Close",
                        tint = GlacierOnSurfaceVariant
                    )
                }
            }

            if (validationError != null) {
                Text(
                    text = validationError ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = GlacierError
                )
            }

            OutlinedTextField(
                value = merchant,
                onValueChange = {
                    merchant = it.take(100)
                    validationError = null
                },
                label = { Text("Merchant or Payee") },
                placeholder = { Text("e.g. Starbucks Reserve") },
                singleLine = true,
                colors = glacierTextFieldColors(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("txn_merchant_input")
            )

            OutlinedTextField(
                value = amountText,
                onValueChange = { input ->
                    val filtered = input.filter { it.isDigit() || it == '.' }
                    if (filtered.count { it == '.' } <= 1) {
                        amountText = filtered.take(12)
                        validationError = null
                    }
                },
                label = { Text("Amount (₹)") },
                placeholder = { Text("0.00") },
                prefix = {
                    Text(
                        text = "₹ ",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = GlacierPrimary
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                colors = glacierTextFieldColors(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("txn_amount_input")
            )

            SheetSectionLabel("Category")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FinTrackConstants.CATEGORIES.forEach { cat ->
                    SelectableGlacierChip(
                        label = cat,
                        selected = category == cat,
                        onClick = { category = cat }
                    )
                }
            }

            SheetSectionLabel("Payment Method")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FinTrackConstants.PAYMENT_METHODS.forEach { method ->
                    SelectableGlacierChip(
                        label = method,
                        selected = paymentMethod == method,
                        onClick = { paymentMethod = method }
                    )
                }
            }

            SheetSectionLabel("Status Tag")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FinTrackConstants.STATUS_TAGS.forEach { tag ->
                    SelectableGlacierChip(
                        label = tag,
                        selected = statusTag == tag,
                        onClick = {
                            statusTag = tag
                            if (tag == "Recurring") recurring = true
                            if (tag == "HSA Tagged") taxDeductible = true
                        }
                    )
                }
            }

            SheetSectionLabel("Date & Time")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1.25f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(GlacierSurfaceContainer.copy(alpha = 0.72f))
                        .border(
                            BorderStroke(1.dp, GlacierPrimary.copy(alpha = 0.24f)),
                            RoundedCornerShape(14.dp)
                        )
                        .clickable { showDatePicker = true }
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                        .testTag("txn_date_picker_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarToday,
                        contentDescription = "Select date",
                        tint = GlacierPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(
                            text = dateLabel,
                            style = MaterialTheme.typography.titleSmall,
                            color = GlacierOnSurface
                        )
                        Text(
                            text = FinTrackConstants.monthDisplayName(monthKey),
                            style = MaterialTheme.typography.labelSmall,
                            color = GlacierOnSurfaceVariant
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(GlacierSurfaceContainer.copy(alpha = 0.72f))
                        .border(
                            BorderStroke(1.dp, GlacierPrimary.copy(alpha = 0.24f)),
                            RoundedCornerShape(14.dp)
                        )
                        .clickable { showTimePicker = true }
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                        .testTag("txn_time_picker_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = "Select time",
                        tint = GlacierPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(
                            text = timeLabel,
                            style = MaterialTheme.typography.titleSmall,
                            color = GlacierOnSurface
                        )
                        Text(
                            text = "Tap to edit",
                            style = MaterialTheme.typography.labelSmall,
                            color = GlacierOnSurfaceVariant
                        )
                    }
                }
            }

            GlacierSubtleCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 14.dp) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Tax Deductible / HSA",
                                style = MaterialTheme.typography.titleSmall,
                                color = GlacierOnSurface
                            )
                            Text(
                                text = "Flag for year-end deduction reports",
                                style = MaterialTheme.typography.bodySmall,
                                color = GlacierOnSurfaceVariant
                            )
                        }
                        Switch(
                            checked = taxDeductible,
                            onCheckedChange = { taxDeductible = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = GlacierOnPrimary,
                                checkedTrackColor = GlacierPrimary
                            )
                        )
                    }
                    HorizontalDivider(color = GlacierPrimary.copy(alpha = 0.08f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Recurring Monthly",
                                style = MaterialTheme.typography.titleSmall,
                                color = GlacierOnSurface
                            )
                            Text(
                                text = "Highlight in upcoming fixed bills",
                                style = MaterialTheme.typography.bodySmall,
                                color = GlacierOnSurfaceVariant
                            )
                        }
                        Switch(
                            checked = recurring,
                            onCheckedChange = {
                                recurring = it
                                if (it && statusTag == "Cleared") statusTag = "Recurring"
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = GlacierOnPrimary,
                                checkedTrackColor = GlacierTertiary
                            )
                        )
                    }
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it.take(300) },
                label = { Text("Note (optional)") },
                placeholder = { Text("Add receipt details or memo…") },
                minLines = 2,
                maxLines = 3,
                colors = glacierTextFieldColors(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("txn_note_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (isEditing && onDelete != null) {
                    OutlinedButton(
                        onClick = { onDelete(existingTransaction!!) },
                        enabled = !isSaving,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, GlacierError.copy(alpha = 0.45f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = GlacierError),
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("delete_txn_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Delete transaction",
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                Button(
                    onClick = {
                        val trimmedMerchant = merchant.trim()
                        val parsedAmount = amountText.toDoubleOrNull()
                        when {
                            trimmedMerchant.isEmpty() -> {
                                validationError = "Please enter a merchant name."
                            }
                            parsedAmount == null || parsedAmount <= 0.0 || parsedAmount > 10_000_000.0 -> {
                                validationError = "Enter a valid amount greater than ₹0."
                            }
                            else -> {
                                onSave(
                                    Transaction(
                                        id = existingTransaction?.id ?: "",
                                        userId = existingTransaction?.userId ?: "",
                                        merchant = trimmedMerchant,
                                        amount = parsedAmount,
                                        category = category,
                                        paymentMethod = paymentMethod,
                                        statusTag = statusTag,
                                        monthKey = monthKey,
                                        dateLabel = dateLabel,
                                        timeLabel = timeLabel,
                                        occurredAtMillis = occurredAtMillis,
                                        taxDeductible = taxDeductible,
                                        recurring = recurring,
                                        note = note.trim().takeIf { it.isNotEmpty() }
                                    )
                                )
                            }
                        }
                    },
                    enabled = !isSaving,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GlacierPrimary,
                        contentColor = GlacierOnPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("save_txn_button")
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = GlacierOnPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = if (isEditing) "Save Changes" else "Save Expense",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        val localCal = remember(occurredAtMillis) {
            Calendar.getInstance().apply { timeInMillis = occurredAtMillis }
        }
        val initialUtcDateMillis = remember(occurredAtMillis) {
            Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                clear()
                set(
                    localCal.get(Calendar.YEAR),
                    localCal.get(Calendar.MONTH),
                    localCal.get(Calendar.DAY_OF_MONTH)
                )
            }.timeInMillis
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialUtcDateMillis
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val selectedUtcMillis = datePickerState.selectedDateMillis
                        if (selectedUtcMillis != null) {
                            val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                                timeInMillis = selectedUtcMillis
                            }
                            val mergedLocal = Calendar.getInstance().apply {
                                timeInMillis = occurredAtMillis
                                set(Calendar.YEAR, utcCal.get(Calendar.YEAR))
                                set(Calendar.MONTH, utcCal.get(Calendar.MONTH))
                                set(Calendar.DAY_OF_MONTH, utcCal.get(Calendar.DAY_OF_MONTH))
                            }
                            val updatedMillis = mergedLocal.timeInMillis
                            val updatedParts = FinTrackConstants.formatDateTimeParts(updatedMillis)
                            occurredAtMillis = updatedMillis
                            monthKey = updatedParts.monthKey
                            dateLabel = updatedParts.dateLabel
                            timeLabel = updatedParts.timeLabel
                        }
                        showDatePicker = false
                    },
                    modifier = Modifier.testTag("txn_date_picker_confirm")
                ) {
                    Text("Confirm", color = GlacierPrimary, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = GlacierOnSurfaceVariant)
                }
            },
            colors = DatePickerDefaults.colors(containerColor = GlacierSurface)
        ) {
            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    containerColor = GlacierSurface,
                    titleContentColor = GlacierOnSurface,
                    headlineContentColor = GlacierOnSurface,
                    selectedDayContainerColor = GlacierPrimary,
                    selectedDayContentColor = GlacierOnPrimary,
                    todayContentColor = GlacierPrimary,
                    todayDateBorderColor = GlacierPrimary
                )
            )
        }
    }

    if (showTimePicker) {
        val localCal = remember(occurredAtMillis) {
            Calendar.getInstance().apply { timeInMillis = occurredAtMillis }
        }
        val timePickerState = rememberTimePickerState(
            initialHour = localCal.get(Calendar.HOUR_OF_DAY),
            initialMinute = localCal.get(Calendar.MINUTE),
            is24Hour = false
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            containerColor = GlacierSurface,
            titleContentColor = GlacierOnSurface,
            title = {
                Text(
                    text = "Select Time",
                    style = MaterialTheme.typography.titleMedium,
                    color = GlacierOnSurface
                )
            },
            text = {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    TimePicker(
                        state = timePickerState,
                        colors = TimePickerDefaults.colors(
                            clockDialColor = GlacierSurfaceContainer,
                            selectorColor = GlacierPrimary,
                            containerColor = GlacierSurface,
                            periodSelectorBorderColor = GlacierOutlineVariant,
                            periodSelectorSelectedContainerColor = GlacierPrimaryContainer,
                            periodSelectorSelectedContentColor = GlacierPrimary,
                            timeSelectorSelectedContainerColor = GlacierPrimaryContainer,
                            timeSelectorSelectedContentColor = GlacierPrimary,
                            timeSelectorUnselectedContainerColor = GlacierSurfaceContainer,
                            timeSelectorUnselectedContentColor = GlacierOnSurface
                        )
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val mergedLocal = Calendar.getInstance().apply {
                            timeInMillis = occurredAtMillis
                            set(Calendar.HOUR_OF_DAY, timePickerState.hour)
                            set(Calendar.MINUTE, timePickerState.minute)
                            set(Calendar.SECOND, 0)
                            set(Calendar.MILLISECOND, 0)
                        }
                        val updatedMillis = mergedLocal.timeInMillis
                        val updatedParts = FinTrackConstants.formatDateTimeParts(updatedMillis)
                        occurredAtMillis = updatedMillis
                        monthKey = updatedParts.monthKey
                        dateLabel = updatedParts.dateLabel
                        timeLabel = updatedParts.timeLabel
                        showTimePicker = false
                    },
                    modifier = Modifier.testTag("txn_time_picker_confirm")
                ) {
                    Text("Confirm", color = GlacierPrimary, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text("Cancel", color = GlacierOnSurfaceVariant)
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AdvancedFilterSheet(
    currentFilter: AdvancedFilterState,
    onDismiss: () -> Unit,
    onApply: (AdvancedFilterState) -> Unit,
    onResetAll: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var draft by remember(currentFilter) { mutableStateOf(currentFilter) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = GlacierSurface,
        contentColor = GlacierOnSurface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Tune,
                        contentDescription = null,
                        tint = GlacierPrimary
                    )
                    Text(
                        text = "Advanced Filters",
                        style = MaterialTheme.typography.titleLarge,
                        color = GlacierOnSurface
                    )
                }
                TextButton(
                    onClick = {
                        onResetAll()
                        onDismiss()
                    }
                ) {
                    Text("Reset All", color = GlacierPrimary)
                }
            }

            SheetSectionLabel("Sort By")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SortOption.entries.forEach { option ->
                    SelectableGlacierChip(
                        label = option.label,
                        selected = draft.sortOption == option,
                        onClick = { draft = draft.copy(sortOption = option) }
                    )
                }
            }

            SheetSectionLabel("Minimum Amount")
            val amountPresets = listOf(null to "Any", 10.0 to "₹10+", 25.0 to "₹25+", 50.0 to "₹50+", 100.0 to "₹100+")
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                amountPresets.forEach { (value, label) ->
                    SelectableGlacierChip(
                        label = label,
                        selected = draft.minAmount == value,
                        onClick = { draft = draft.copy(minAmount = value) }
                    )
                }
            }

            SheetSectionLabel("Payment Instrument")
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SelectableGlacierChip(
                    label = "All Methods",
                    selected = draft.paymentMethod == null,
                    onClick = { draft = draft.copy(paymentMethod = null) }
                )
                FinTrackConstants.PAYMENT_METHODS.forEach { method ->
                    SelectableGlacierChip(
                        label = method,
                        selected = draft.paymentMethod == method,
                        onClick = {
                            draft = draft.copy(
                                paymentMethod = if (draft.paymentMethod == method) null else method
                            )
                        }
                    )
                }
            }

            SheetSectionLabel("Reconciliation Tag")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SelectableGlacierChip(
                    label = "All Tags",
                    selected = draft.statusTag == null,
                    onClick = { draft = draft.copy(statusTag = null) }
                )
                FinTrackConstants.STATUS_TAGS.forEach { tag ->
                    SelectableGlacierChip(
                        label = tag,
                        selected = draft.statusTag == tag,
                        onClick = {
                            draft = draft.copy(
                                statusTag = if (draft.statusTag == tag) null else tag
                            )
                        }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recurring transactions only",
                    style = MaterialTheme.typography.titleSmall,
                    color = GlacierOnSurface
                )
                Switch(
                    checked = draft.recurringOnly,
                    onCheckedChange = { draft = draft.copy(recurringOnly = it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = GlacierOnPrimary,
                        checkedTrackColor = GlacierPrimary
                    )
                )
            }

            Button(
                onClick = {
                    onApply(draft)
                    onDismiss()
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GlacierPrimary,
                    contentColor = GlacierOnPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("apply_filters_button")
            ) {
                Text(
                    text = "Apply Filters",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonthSelectorSheet(
    selectedMonthKey: String,
    monthOptions: List<Pair<String, String>>,
    onSelectMonth: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = GlacierSurface,
        contentColor = GlacierOnSurface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.CalendarToday,
                    contentDescription = null,
                    tint = GlacierPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Select Billing Period",
                    style = MaterialTheme.typography.titleLarge,
                    color = GlacierOnSurface
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            monthOptions.forEach { (key, label) ->
                val isSelected = selectedMonthKey == key
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (isSelected) GlacierPrimaryContainer.copy(alpha = 0.45f)
                            else GlacierSurfaceContainer.copy(alpha = 0.65f)
                        )
                        .border(
                            BorderStroke(
                                1.dp,
                                if (isSelected) GlacierPrimary.copy(alpha = 0.55f)
                                else GlacierOutlineVariant
                            ),
                            RoundedCornerShape(14.dp)
                        )
                        .clickable {
                            onSelectMonth(key)
                            onDismiss()
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isSelected) GlacierPrimary else GlacierOnSurface
                    )
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Outlined.Check,
                            contentDescription = "Selected",
                            tint = GlacierPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsSheet(
    data: FinTrackDashboardData,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = GlacierSurface,
        contentColor = GlacierOnSurface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.NotificationsActive,
                    contentDescription = null,
                    tint = GlacierPrimary
                )
                Text(
                    text = "Ledger Alerts",
                    style = MaterialTheme.typography.titleLarge,
                    color = GlacierOnSurface
                )
            }

            GlacierSubtleCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 14.dp) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Monthly Spend Pacing (${data.reconciliation.budgetPercent}%)",
                        style = MaterialTheme.typography.titleSmall,
                        color = GlacierPrimary
                    )
                    Text(
                        text = "You have spent ₹${FinTrackViewModel.formatAmount(data.reconciliation.totalExpenses)} of your ₹${FinTrackViewModel.formatAmount(data.reconciliation.budgetLimit)} monthly limit in ${data.reconciliation.monthLabel}.",
                        style = MaterialTheme.typography.bodySmall,
                        color = GlacierOnSurfaceVariant
                    )
                }
            }

            data.monthTransactions.take(3).forEach { txn ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(GlacierSurfaceContainer.copy(alpha = 0.6f))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ReceiptLong,
                        contentDescription = null,
                        tint = GlacierPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${txn.merchant} • ${txn.statusTag}",
                            style = MaterialTheme.typography.titleSmall,
                            color = GlacierOnSurface
                        )
                        Text(
                            text = "${txn.dateLabel} at ${txn.timeLabel} via ${txn.paymentMethod}",
                            style = MaterialTheme.typography.bodySmall,
                            color = GlacierOnSurfaceVariant
                        )
                    }
                    Text(
                        text = "-₹${FinTrackViewModel.formatAmount(txn.amount)}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = GlacierOnSurface
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSettingsSheet(
    profile: UserProfile,
    photoUrl: String?,
    sampleTransactionCount: Int,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onUpdateBudget: (Double) -> Unit,
    onRequestClearSampleData: () -> Unit,
    onSignOut: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var budgetInput by remember(profile.monthlyBudgetLimit) {
        mutableStateOf(String.format(Locale.US, "%.2f", profile.monthlyBudgetLimit))
    }
    var budgetError by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = GlacierSurface,
        contentColor = GlacierOnSurface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AsyncImage(
                    model = photoUrl ?: FinTrackConstants.DEFAULT_AVATAR_URL,
                    contentDescription = "Profile photo",
                    fallback = painterResource(R.drawable.img_fintrack_launcher_icon_1795945296946),
                    error = painterResource(R.drawable.img_fintrack_launcher_icon_1795945296946),
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, GlacierPrimary, CircleShape),
                    contentScale = ContentScale.Crop
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = profile.displayName,
                        style = MaterialTheme.typography.titleLarge,
                        color = GlacierOnSurface
                    )
                    if (!profile.email.isNullOrBlank()) {
                        Text(
                            text = profile.email,
                            style = MaterialTheme.typography.bodySmall,
                            color = GlacierOnSurfaceVariant
                        )
                    }
                }
            }

            HorizontalDivider(color = GlacierPrimary.copy(alpha = 0.12f))

            SheetSectionLabel("Monthly Spend Limit (₹)")
            OutlinedTextField(
                value = budgetInput,
                onValueChange = { raw ->
                    val clean = raw.filter { it.isDigit() || it == '.' }
                    if (clean.count { it == '.' } <= 1) {
                        budgetInput = clean.take(12)
                        budgetError = null
                    }
                },
                prefix = {
                    Text(
                        text = "₹ ",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = GlacierPrimary
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                colors = glacierTextFieldColors(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("budget_limit_input")
            )
            if (budgetError != null) {
                Text(
                    text = budgetError ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = GlacierError
                )
            }

            Button(
                onClick = {
                    val value = budgetInput.toDoubleOrNull()
                    if (value == null || value <= 0.0 || value > 10_000_000.0) {
                        budgetError = "Enter a valid budget between ₹1 and ₹10,000,000."
                    } else {
                        onUpdateBudget(value)
                    }
                },
                enabled = !isSaving,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GlacierPrimary,
                    contentColor = GlacierOnPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("save_budget_button")
            ) {
                Text(
                    text = "Update Monthly Spend Limit",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
            }

            HorizontalDivider(color = GlacierPrimary.copy(alpha = 0.12f))

            // Data Management Section
            SheetSectionLabel("Data Management")
            GlacierSubtleCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 14.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            tint = GlacierTertiary,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (sampleTransactionCount > 0) {
                                    "$sampleTransactionCount pre-loaded sample entries"
                                } else {
                                    "Sample data cleared"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = GlacierOnSurface
                            )
                            Text(
                                text = if (sampleTransactionCount > 0) {
                                    "Removes starter demo records while keeping every transaction you added."
                                } else {
                                    "Your ledger contains only your own personal transactions."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = GlacierOnSurfaceVariant
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onRequestClearSampleData,
                        enabled = sampleTransactionCount > 0 && !isSaving,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            1.dp,
                            if (sampleTransactionCount > 0) GlacierTertiary.copy(alpha = 0.55f)
                            else GlacierOutlineVariant
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = GlacierTertiary,
                            disabledContentColor = GlacierOutline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_clear_sample_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteSweep,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (sampleTransactionCount > 0) {
                                "Clear Sample Data ($sampleTransactionCount)"
                            } else {
                                "No Sample Data Remaining"
                            },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = onSignOut,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, GlacierError.copy(alpha = 0.4f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = GlacierError),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("sign_out_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Sign Out",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                )
            }
        }
    }
}

@Composable
fun DeleteTransactionDialog(
    transaction: Transaction,
    isSaving: Boolean,
    onConfirmDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        containerColor = GlacierSurface,
        titleContentColor = GlacierOnSurface,
        textContentColor = GlacierOnSurfaceVariant,
        shape = RoundedCornerShape(20.dp),
        icon = {
            Icon(
                imageVector = Icons.Outlined.DeleteOutline,
                contentDescription = null,
                tint = GlacierError,
                modifier = Modifier.size(28.dp)
            )
        },
        title = {
            Text(
                text = "Delete Transaction?",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Text(
                text = "Permanently remove \"${transaction.merchant}\" (-₹${FinTrackViewModel.formatAmount(transaction.amount)}) from your ledger?",
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirmDelete,
                enabled = !isSaving,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GlacierError,
                    contentColor = GlacierOnSurface
                ),
                modifier = Modifier.testTag("confirm_delete_txn_button")
            ) {
                Text(
                    text = if (isSaving) "Deleting…" else "Delete",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSaving
            ) {
                Text("Cancel", color = GlacierOnSurfaceVariant)
            }
        }
    )
}

@Composable
fun ClearSampleDataDialog(
    sampleCount: Int,
    isSaving: Boolean,
    onConfirmClear: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        containerColor = GlacierSurface,
        titleContentColor = GlacierOnSurface,
        textContentColor = GlacierOnSurfaceVariant,
        shape = RoundedCornerShape(20.dp),
        icon = {
            Icon(
                imageVector = Icons.Outlined.DeleteSweep,
                contentDescription = null,
                tint = GlacierTertiary,
                modifier = Modifier.size(28.dp)
            )
        },
        title = {
            Text(
                text = "Clear Sample Data?",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Text(
                text = "This will permanently delete all $sampleCount pre-loaded starter transactions. Every expense you created yourself and your monthly spend limit will stay untouched.",
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirmClear,
                enabled = !isSaving,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GlacierPrimary,
                    contentColor = GlacierOnPrimary
                ),
                modifier = Modifier.testTag("confirm_clear_sample_button")
            ) {
                Text(
                    text = if (isSaving) "Clearing…" else "Clear Sample ($sampleCount)",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSaving
            ) {
                Text("Cancel", color = GlacierOnSurfaceVariant)
            }
        }
    )
}

@Composable
private fun SheetSectionLabel(text: String) {
    Text(
        text = text.uppercase(Locale.US),
        style = MaterialTheme.typography.labelSmall.copy(
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp
        ),
        color = GlacierOutline
    )
}

@Composable
private fun SelectableGlacierChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(999.dp)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(
                if (selected) GlacierPrimary else GlacierSurfaceContainerHigh.copy(alpha = 0.75f)
            )
            .border(
                BorderStroke(
                    1.dp,
                    if (selected) GlacierPrimary else GlacierOutlineVariant
                ),
                shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) GlacierOnPrimary else GlacierOnSurfaceVariant
        )
    }
}

@Composable
private fun glacierTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = GlacierPrimary,
    unfocusedBorderColor = GlacierPrimary.copy(alpha = 0.22f),
    focusedContainerColor = GlacierSurfaceContainerHigh.copy(alpha = 0.7f),
    unfocusedContainerColor = GlacierSurfaceContainer.copy(alpha = 0.7f),
    focusedTextColor = GlacierOnSurface,
    unfocusedTextColor = GlacierOnSurface,
    focusedLabelColor = GlacierPrimary,
    unfocusedLabelColor = GlacierOnSurfaceVariant,
    cursorColor = GlacierPrimary
)
