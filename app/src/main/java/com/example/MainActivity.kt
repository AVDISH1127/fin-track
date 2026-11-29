package com.example

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.auth.signOut
import com.example.data.FinTrackRepository
import com.example.data.Transaction
import com.example.ui.components.AddEditTransactionSheet
import com.example.ui.components.AdvancedFilterSheet
import com.example.ui.components.ClearSampleDataDialog
import com.example.ui.components.DeleteTransactionDialog
import com.example.ui.components.FinTrackTab
import com.example.ui.components.GlacierAmbientBackground
import com.example.ui.components.GlacierFloatingBottomNav
import com.example.ui.components.GlacierTopBar
import com.example.ui.components.MonthSelectorSheet
import com.example.ui.components.NotificationsSheet
import com.example.ui.components.ProfileSettingsSheet
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.OverviewScreen
import com.example.ui.theme.FinTrackTheme
import com.example.ui.theme.GlacierError
import com.example.ui.theme.GlacierOnPrimary
import com.example.ui.theme.GlacierOnSurface
import com.example.ui.theme.GlacierOnSurfaceVariant
import com.example.ui.theme.GlacierPrimary
import com.example.ui.theme.GlacierPrimaryContainer
import com.example.ui.theme.GlacierSurface
import com.example.ui.theme.GlacierSurfaceContainerHigh
import com.example.viewmodel.FinTrackDashboardData
import com.example.viewmodel.FinTrackViewModel
import com.example.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            FinTrackTheme {
                FinTrackRoot()
            }
        }
    }
}

@Composable
private fun FinTrackRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            onAuthSuccess = { currentUser = Firebase.auth.currentUser }
        )
    } else {
        key(user.uid) {
            FinTrackAuthenticatedShell(user = user)
        }
    }
}

@Composable
private fun FinTrackAuthenticatedShell(user: FirebaseUser) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val viewModel: FinTrackViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                FinTrackViewModel(
                    repository = FinTrackRepository(db),
                    currentUserId = user.uid,
                    userDisplayName = user.displayName ?: "FinTrack Member",
                    userEmail = user.email
                )
            }
        }
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.snackbarMessages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    var selectedTab by remember { mutableStateOf(FinTrackTab.HISTORY) }
    var showAddEditSheet by remember { mutableStateOf(false) }
    var editingTransaction by remember { mutableStateOf<Transaction?>(null) }
    var pendingDeleteTransaction by remember { mutableStateOf<Transaction?>(null) }
    var showClearSampleConfirm by remember { mutableStateOf(false) }
    var presetCategory by remember { mutableStateOf<String?>(null) }
    var showAdvancedFilterSheet by remember { mutableStateOf(false) }
    var showMonthSelectorSheet by remember { mutableStateOf(false) }
    var showNotificationsSheet by remember { mutableStateOf(false) }
    var showProfileSheet by remember { mutableStateOf(false) }

    // Return to primary History tab on system back when browsing secondary tabs
    BackHandler(enabled = selectedTab != FinTrackTab.HISTORY) {
        selectedTab = FinTrackTab.HISTORY
    }

    GlacierAmbientBackground(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 600.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = GlacierSurface.copy(alpha = 0.92f),
                        contentColor = GlacierOnSurface,
                        header = {
                            Spacer(modifier = Modifier.height(16.dp))
                            FloatingActionButton(
                                onClick = {
                                    editingTransaction = null
                                    presetCategory = null
                                    showAddEditSheet = true
                                },
                                containerColor = GlacierPrimary,
                                contentColor = GlacierOnPrimary,
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = stringResource(R.string.cd_add_transaction)
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                        },
                        modifier = Modifier
                            .fillMaxHeight()
                            .navigationBarsPadding()
                    ) {
                        FinTrackTab.entries.forEach { tab ->
                            NavigationRailItem(
                                selected = selectedTab == tab,
                                onClick = { selectedTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = GlacierPrimary,
                                    selectedTextColor = GlacierPrimary,
                                    indicatorColor = GlacierPrimaryContainer.copy(alpha = 0.55f),
                                    unselectedIconColor = GlacierOnSurfaceVariant,
                                    unselectedTextColor = GlacierOnSurfaceVariant
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    Scaffold(
                        containerColor = Color.Transparent,
                        topBar = {
                            GlacierTopBar(
                                screenTitle = selectedTab.title,
                                avatarUrl = user.photoUrl?.toString(),
                                hasUnreadAlert = (uiState as? UiState.Success)?.data?.reconciliation?.budgetPercent?.let { it >= 70 } == true,
                                onNotificationsClick = { showNotificationsSheet = true },
                                onProfileClick = { showProfileSheet = true }
                            )
                        },
                        snackbarHost = {
                            SnackbarHost(
                                hostState = snackbarHostState,
                                modifier = Modifier.padding(bottom = if (useNavigationRail) 16.dp else 88.dp)
                            ) { data ->
                                Snackbar(
                                    snackbarData = data,
                                    containerColor = GlacierSurfaceContainerHigh,
                                    contentColor = GlacierOnSurface,
                                    actionColor = GlacierPrimary,
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = innerPadding.calculateTopPadding()),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            when (val state = uiState) {
                                is UiState.Loading -> {
                                    Column(
                                        modifier = Modifier.fillMaxSize(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        CircularProgressIndicator(
                                            color = GlacierPrimary,
                                            strokeWidth = 2.5.dp
                                        )
                                        Spacer(modifier = Modifier.height(14.dp))
                                        Text(
                                            text = "Syncing FinTrack ledger…",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = GlacierOnSurfaceVariant
                                        )
                                    }
                                }

                                is UiState.Error -> {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(32.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.CloudOff,
                                            contentDescription = null,
                                            tint = GlacierError,
                                            modifier = Modifier.size(44.dp)
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(
                                            text = "Unable to load ledger",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = GlacierOnSurface
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = state.message,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = GlacierOnSurfaceVariant
                                        )
                                    }
                                }

                                is UiState.Success -> {
                                    val dashboardData = state.data
                                    val contentBottomPadding = PaddingValues(
                                        bottom = innerPadding.calculateBottomPadding()
                                    )

                                    Crossfade(
                                        targetState = selectedTab,
                                        label = "tab_crossfade"
                                    ) { tab ->
                                        when (tab) {
                                            FinTrackTab.HISTORY -> HistoryScreen(
                                                data = dashboardData,
                                                onSearchQueryChange = viewModel::onSearchQueryChanged,
                                                onClearSearch = viewModel::clearSearch,
                                                onOpenAdvancedFilters = { showAdvancedFilterSheet = true },
                                                onSelectQuickFilter = viewModel::selectQuickFilter,
                                                onOpenMonthSelector = { showMonthSelectorSheet = true },
                                                onExportClick = {
                                                    shareCsvReport(
                                                        context = context,
                                                        monthLabel = dashboardData.reconciliation.monthLabel,
                                                        csvContent = viewModel.buildExportCsv(dashboardData)
                                                    )
                                                },
                                                onEditBudgetClick = { showProfileSheet = true },
                                                onTransactionClick = { txn ->
                                                    editingTransaction = txn
                                                    presetCategory = null
                                                    showAddEditSheet = true
                                                },
                                                onToggleTaxDeductible = viewModel::toggleTaxDeductible,
                                                onRequestDeleteTransaction = { txn ->
                                                    pendingDeleteTransaction = txn
                                                },
                                                onRequestClearSampleData = {
                                                    showClearSampleConfirm = true
                                                },
                                                onToggleSeptemberArchive = {
                                                    val next = if (dashboardData.reconciliation.selectedMonthKey == "2024-09") {
                                                        "2024-10"
                                                    } else {
                                                        "2024-09"
                                                    }
                                                    viewModel.selectMonth(next)
                                                },
                                                onResetFilters = viewModel::resetAllFilters,
                                                bottomPadding = contentBottomPadding
                                            )

                                            FinTrackTab.OVERVIEW -> OverviewScreen(
                                                data = dashboardData,
                                                onQuickAddCategory = { category ->
                                                    editingTransaction = null
                                                    presetCategory = category
                                                    showAddEditSheet = true
                                                },
                                                onOpenHistory = { selectedTab = FinTrackTab.HISTORY },
                                                onTransactionClick = { txn ->
                                                    editingTransaction = txn
                                                    presetCategory = null
                                                    showAddEditSheet = true
                                                },
                                                onToggleTaxDeductible = viewModel::toggleTaxDeductible,
                                                onRequestDeleteTransaction = { txn ->
                                                    pendingDeleteTransaction = txn
                                                },
                                                onEditBudgetClick = { showProfileSheet = true },
                                                bottomPadding = contentBottomPadding
                                            )

                                            FinTrackTab.ANALYTICS -> AnalyticsScreen(
                                                data = dashboardData,
                                                onOpenMonthSelector = { showMonthSelectorSheet = true },
                                                bottomPadding = contentBottomPadding
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Elevated Floating Glacier Bottom Navigation Bar on Compact / Handheld screens
                    if (!useNavigationRail) {
                        GlacierFloatingBottomNav(
                            selectedTab = selectedTab,
                            onSelectTab = { selectedTab = it },
                            onAddClick = {
                                editingTransaction = null
                                presetCategory = null
                                showAddEditSheet = true
                            },
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }
                }
            }
        }
    }

    // Active Modal Bottom Sheets
    val currentData: FinTrackDashboardData? = (uiState as? UiState.Success)?.data

    if (showAddEditSheet) {
        AddEditTransactionSheet(
            existingTransaction = editingTransaction,
            defaultMonthKey = currentData?.reconciliation?.selectedMonthKey ?: "2024-10",
            presetCategory = presetCategory,
            isSaving = isSaving,
            onDismiss = {
                showAddEditSheet = false
                editingTransaction = null
                presetCategory = null
            },
            onSave = { txn ->
                if (editingTransaction != null && editingTransaction!!.id.isNotBlank()) {
                    viewModel.updateTransaction(editingTransaction!!.id, txn) {
                        showAddEditSheet = false
                        editingTransaction = null
                    }
                } else {
                    viewModel.addTransaction(txn) {
                        showAddEditSheet = false
                        presetCategory = null
                    }
                }
            },
            onDelete = { txn ->
                showAddEditSheet = false
                editingTransaction = null
                pendingDeleteTransaction = txn
            }
        )
    }

    if (showAdvancedFilterSheet && currentData != null) {
        AdvancedFilterSheet(
            currentFilter = currentData.advancedFilter,
            onDismiss = { showAdvancedFilterSheet = false },
            onApply = viewModel::updateAdvancedFilter,
            onResetAll = viewModel::resetAllFilters
        )
    }

    if (showMonthSelectorSheet && currentData != null) {
        MonthSelectorSheet(
            selectedMonthKey = currentData.reconciliation.selectedMonthKey,
            monthOptions = currentData.availableMonthOptions,
            onSelectMonth = viewModel::selectMonth,
            onDismiss = { showMonthSelectorSheet = false }
        )
    }

    if (showNotificationsSheet && currentData != null) {
        NotificationsSheet(
            data = currentData,
            onDismiss = { showNotificationsSheet = false }
        )
    }

    if (showProfileSheet && currentData != null) {
        ProfileSettingsSheet(
            profile = currentData.profile,
            photoUrl = user.photoUrl?.toString(),
            sampleTransactionCount = currentData.sampleTransactionCount,
            isSaving = isSaving,
            onDismiss = { showProfileSheet = false },
            onUpdateBudget = { limit ->
                viewModel.updateMonthlyBudgetLimit(limit) {
                    showProfileSheet = false
                }
            },
            onRequestClearSampleData = {
                showProfileSheet = false
                showClearSampleConfirm = true
            },
            onSignOut = {
                showProfileSheet = false
                signOut(
                    credentialManager = credentialManager,
                    scope = scope
                )
            }
        )
    }

    val deleteTarget = pendingDeleteTransaction
    if (deleteTarget != null) {
        DeleteTransactionDialog(
            transaction = deleteTarget,
            isSaving = isSaving,
            onConfirmDelete = {
                viewModel.deleteTransaction(deleteTarget) {
                    pendingDeleteTransaction = null
                }
            },
            onDismiss = { pendingDeleteTransaction = null }
        )
    }

    if (showClearSampleConfirm && currentData != null) {
        ClearSampleDataDialog(
            sampleCount = currentData.sampleTransactionCount,
            isSaving = isSaving,
            onConfirmClear = {
                viewModel.clearSampleData {
                    showClearSampleConfirm = false
                }
            },
            onDismiss = { showClearSampleConfirm = false }
        )
    }
}

private fun shareCsvReport(
    context: android.content.Context,
    monthLabel: String,
    csvContent: String
) {
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/csv"
        putExtra(Intent.EXTRA_SUBJECT, "FinTrack Ledger Export - $monthLabel")
        putExtra(Intent.EXTRA_TEXT, csvContent)
    }
    context.startActivity(Intent.createChooser(shareIntent, "Export FinTrack CSV"))
}
