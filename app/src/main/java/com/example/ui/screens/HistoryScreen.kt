package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingDown
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.IosShare
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.QueryBuilder
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Transaction
import com.example.ui.components.CategoryIconBadge
import com.example.ui.components.GlacierCard
import com.example.ui.components.GlacierSubtleCard
import com.example.ui.components.StatusTagPill
import com.example.ui.components.categoryVisualStyle
import com.example.ui.theme.GlacierBackground
import com.example.ui.theme.GlacierError
import com.example.ui.theme.GlacierErrorContainer
import com.example.ui.theme.GlacierOnPrimary
import com.example.ui.theme.GlacierOnSurface
import com.example.ui.theme.GlacierOnSurfaceVariant
import com.example.ui.theme.GlacierOutline
import com.example.ui.theme.GlacierOutlineVariant
import com.example.ui.theme.GlacierPrimary
import com.example.ui.theme.GlacierPrimaryContainer
import com.example.ui.theme.GlacierPrimaryFixed
import com.example.ui.theme.GlacierSurface
import com.example.ui.theme.GlacierSurfaceContainer
import com.example.ui.theme.GlacierSurfaceContainerHigh
import com.example.ui.theme.GlacierSurfaceContainerHighest
import com.example.ui.theme.GlacierTertiary
import com.example.ui.theme.GlacierTertiaryContainer
import com.example.ui.theme.GlacierTileBg
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.viewmodel.FinTrackDashboardData
import com.example.viewmodel.FinTrackViewModel
import com.example.viewmodel.QuickFilter
import com.example.viewmodel.ReconciliationSummary
import com.example.viewmodel.TransactionDateGroup
import java.util.Locale

@Composable
fun HistoryScreen(
    data: FinTrackDashboardData,
    onSearchQueryChange: (String) -> Unit,
    onClearSearch: () -> Unit,
    onOpenAdvancedFilters: () -> Unit,
    onSelectQuickFilter: (QuickFilter) -> Unit,
    onOpenMonthSelector: () -> Unit,
    onExportClick: () -> Unit,
    onEditBudgetClick: () -> Unit,
    onTransactionClick: (Transaction) -> Unit,
    onToggleTaxDeductible: (Transaction) -> Unit,
    onRequestDeleteTransaction: (Transaction) -> Unit,
    onRequestClearSampleData: () -> Unit,
    onToggleSeptemberArchive: () -> Unit,
    onResetFilters: () -> Unit,
    bottomPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 680.dp)
    ) {
        // Sticky Futuristic Command Search & Filter Section
        CommandSearchAndFilterHeader(
            searchQuery = data.searchQuery,
            onSearchQueryChange = onSearchQueryChange,
            onClearSearch = onClearSearch,
            filterBadgeCount = data.displayedFilterBadgeCount,
            activeQuickFilter = data.activeQuickFilter,
            onOpenAdvancedFilters = onOpenAdvancedFilters,
            onSelectQuickFilter = onSelectQuickFilter
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = bottomPadding.calculateBottomPadding() + 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Contextual Banner while pre-loaded sample data exists
            item(key = "sample_data_banner") {
                AnimatedVisibility(
                    visible = data.hasSampleData,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    SampleDataBanner(
                        sampleCount = data.sampleTransactionCount,
                        onClearSampleClick = onRequestClearSampleData
                    )
                }
            }

            // Monthly Reconciliation Card with Glacier Glass Styling
            item(key = "reconciliation_card") {
                MonthlyReconciliationCard(
                    summary = data.reconciliation,
                    onMonthClick = onOpenMonthSelector,
                    onExportClick = onExportClick,
                    onBudgetClick = onEditBudgetClick
                )
            }

            if (data.groupedFeed.isEmpty()) {
                item(key = "empty_state") {
                    EmptyTransactionsCard(
                        hasActiveFilters = data.searchQuery.isNotBlank() ||
                            data.activeQuickFilter != QuickFilter.ALL ||
                            data.advancedFilter.activeCount > 0,
                        onResetFilters = onResetFilters
                    )
                }
            } else {
                items(
                    items = data.groupedFeed,
                    key = { it.dateLabel }
                ) { group ->
                    TransactionGroupSection(
                        group = group,
                        onTransactionClick = onTransactionClick,
                        onToggleTaxDeductible = onToggleTaxDeductible,
                        onRequestDeleteTransaction = onRequestDeleteTransaction
                    )
                }
            }

            // End of Loaded Feed State
            item(key = "reconciled_footer") {
                ReconciledFeedFooter(
                    summary = data.reconciliation,
                    onToggleArchive = onToggleSeptemberArchive
                )
            }
        }
    }
}

@Composable
private fun SampleDataBanner(
    sampleCount: Int,
    onClearSampleClick: () -> Unit
) {
    GlacierCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sample_data_banner"),
        cornerRadius = 16.dp,
        borderColor = GlacierTertiary.copy(alpha = 0.32f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(GlacierTertiaryContainer.copy(alpha = 0.45f))
                        .border(
                            BorderStroke(1.dp, GlacierTertiary.copy(alpha = 0.35f)),
                            RoundedCornerShape(10.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = GlacierTertiary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.sample_banner_title),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = GlacierOnSurface
                    )
                    Text(
                        text = "$sampleCount starter entries • Your own records stay safe",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = GlacierOnSurfaceVariant,
                        maxLines = 2
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Row(
                modifier = Modifier
                    .defaultMinSize(minHeight = 36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(GlacierTertiaryContainer.copy(alpha = 0.55f))
                    .border(
                        BorderStroke(1.dp, GlacierTertiary.copy(alpha = 0.45f)),
                        RoundedCornerShape(10.dp)
                    )
                    .clickable(onClick = onClearSampleClick)
                    .padding(horizontal = 11.dp, vertical = 8.dp)
                    .testTag("banner_clear_sample_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteSweep,
                    contentDescription = null,
                    tint = GlacierTertiary,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = stringResource(R.string.action_clear_sample),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = GlacierTertiary
                )
            }
        }
    }
}

@Composable
private fun CommandSearchAndFilterHeader(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onClearSearch: () -> Unit,
    filterBadgeCount: Int,
    activeQuickFilter: QuickFilter,
    onOpenAdvancedFilters: () -> Unit,
    onSelectQuickFilter: (QuickFilter) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(GlacierBackground.copy(alpha = 0.88f))
            .padding(top = 10.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Search Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Search Input Box
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(GlacierSurfaceContainer.copy(alpha = 0.72f))
                    .border(
                        BorderStroke(
                            1.dp,
                            if (searchQuery.isNotEmpty()) GlacierPrimary.copy(alpha = 0.65f)
                            else GlacierPrimary.copy(alpha = 0.22f)
                        ),
                        RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = null,
                    tint = GlacierPrimary.copy(alpha = 0.75f),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = stringResource(R.string.search_placeholder),
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 13.5.sp),
                            color = GlacierOutline.copy(alpha = 0.80f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        singleLine = true,
                        cursorBrush = SolidColor(GlacierPrimary),
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = GlacierOnSurface,
                            fontSize = 13.5.sp
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("history_search_input")
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onClearSearch)
                            .testTag("clear_search_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = stringResource(R.string.cd_clear_search),
                            tint = GlacierOutline,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Advanced Filter Trigger Button
            Row(
                modifier = Modifier
                    .height(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(GlacierSurfaceContainerHigh.copy(alpha = 0.75f))
                    .border(
                        BorderStroke(
                            1.dp,
                            if (filterBadgeCount > 0) GlacierPrimary.copy(alpha = 0.55f)
                            else GlacierPrimary.copy(alpha = 0.26f)
                        ),
                        RoundedCornerShape(12.dp)
                    )
                    .clickable(onClick = onOpenAdvancedFilters)
                    .padding(horizontal = 12.dp)
                    .testTag("open_filters_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Tune,
                    contentDescription = null,
                    tint = GlacierPrimary,
                    modifier = Modifier.size(19.dp)
                )
                Text(
                    text = stringResource(R.string.filters_label),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = GlacierOnSurface
                )
                if (filterBadgeCount > 0) {
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 18.dp, minHeight = 18.dp)
                            .clip(CircleShape)
                            .background(GlacierPrimary)
                            .padding(horizontal = 5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = filterBadgeCount.toString(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = GlacierBackground
                        )
                    }
                }
            }
        }

        // Horizontal Filter Chips with Illuminated Glow
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            QuickFilter.entries.forEach { chip ->
                val isSelected = activeQuickFilter == chip
                val isThisMonthSpecial = chip == QuickFilter.THIS_MONTH

                val shape = RoundedCornerShape(999.dp)
                val bgColor = when {
                    isSelected && chip == QuickFilter.ALL -> GlacierPrimary
                    isSelected -> GlacierPrimary
                    isThisMonthSpecial -> GlacierPrimaryContainer.copy(alpha = 0.42f)
                    else -> GlacierSurfaceContainer.copy(alpha = 0.65f)
                }
                val borderColor = when {
                    isSelected -> GlacierPrimary
                    isThisMonthSpecial -> GlacierPrimary.copy(alpha = 0.45f)
                    else -> GlacierOutlineVariant.copy(alpha = 0.65f)
                }
                val textColor = when {
                    isSelected -> GlacierBackground
                    isThisMonthSpecial -> GlacierPrimary
                    else -> GlacierOnSurfaceVariant
                }

                Row(
                    modifier = Modifier
                        .height(34.dp)
                        .then(
                            if (isSelected) {
                                Modifier.shadow(
                                    elevation = 10.dp,
                                    shape = shape,
                                    ambientColor = GlacierPrimary,
                                    spotColor = GlacierPrimary
                                )
                            } else Modifier
                        )
                        .clip(shape)
                        .background(bgColor)
                        .border(BorderStroke(1.dp, borderColor), shape)
                        .clickable { onSelectQuickFilter(chip) }
                        .padding(horizontal = 14.dp)
                        .testTag("filter_chip_${chip.name.lowercase(Locale.US)}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isThisMonthSpecial) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) GlacierBackground else GlacierPrimary)
                        )
                    }
                    Text(
                        text = chip.label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                        ),
                        color = textColor
                    )
                }
            }
        }
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(GlacierPrimary.copy(alpha = 0.10f))
    )
}

@Composable
private fun MonthlyReconciliationCard(
    summary: ReconciliationSummary,
    onMonthClick: () -> Unit,
    onExportClick: () -> Unit,
    onBudgetClick: () -> Unit
) {
    GlacierCard(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(GlacierPrimary.copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(size.width * 0.92f, size.height * 0.08f),
                        radius = size.width * 0.48f
                    ),
                    center = Offset(size.width * 0.92f, size.height * 0.08f),
                    radius = size.width * 0.48f
                )
            },
        cornerRadius = 18.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Row: Month Selector & Export Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(GlacierSurfaceContainer.copy(alpha = 0.85f))
                        .border(
                            BorderStroke(1.dp, GlacierPrimary.copy(alpha = 0.22f)),
                            RoundedCornerShape(12.dp)
                        )
                        .clickable(onClick = onMonthClick)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("month_selector_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarToday,
                        contentDescription = null,
                        tint = GlacierPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = summary.monthLabel,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = GlacierOnSurface
                    )
                    Icon(
                        imageVector = Icons.Outlined.ExpandMore,
                        contentDescription = stringResource(R.string.cd_month_selector),
                        tint = GlacierPrimary.copy(alpha = 0.75f),
                        modifier = Modifier.size(18.dp)
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(GlacierPrimary.copy(alpha = 0.12f))
                        .border(
                            BorderStroke(1.dp, GlacierPrimary.copy(alpha = 0.32f)),
                            RoundedCornerShape(12.dp)
                        )
                        .clickable(onClick = onExportClick)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("export_csv_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.IosShare,
                        contentDescription = stringResource(R.string.cd_export_csv),
                        tint = GlacierPrimary,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = stringResource(R.string.export_label).uppercase(Locale.US),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        ),
                        color = GlacierPrimary
                    )
                }
            }

            // Luminous Metric Tiles (2-Column Grid)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Total Expenses Tile
                val (totalWhole, totalFrac) = splitCurrencyParts(summary.totalExpenses)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(GlacierTileBg)
                        .border(
                            BorderStroke(1.dp, GlacierPrimary.copy(alpha = 0.16f)),
                            RoundedCornerShape(14.dp)
                        )
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.total_expenses),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.8.sp
                            ),
                            color = GlacierOutline
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(GlacierPrimary.copy(alpha = 0.10f))
                                .border(
                                    BorderStroke(1.dp, GlacierPrimary.copy(alpha = 0.22f)),
                                    RoundedCornerShape(6.dp)
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "${summary.transactionCount} txns",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = GlacierPrimary.copy(alpha = 0.90f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "₹$totalWhole",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 23.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = GlacierOnSurface
                        )
                        Text(
                            text = totalFrac,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = GlacierPrimary.copy(alpha = 0.65f),
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    val deltaText = summary.deltaVsPreviousPercent?.let {
                        val formatted = String.format(Locale.US, "%.1f%%", it)
                        val prevLabel = if (summary.selectedMonthKey == "2024-10") "vs Sep" else "vs Prev"
                        "$formatted $prevLabel"
                    } ?: "Ledger active"
                    val deltaTint = if (summary.isSpendingDown) GlacierPrimary else GlacierError
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (summary.isSpendingDown) {
                                Icons.AutoMirrored.Outlined.TrendingDown
                            } else {
                                Icons.AutoMirrored.Outlined.TrendingUp
                            },
                            contentDescription = null,
                            tint = deltaTint,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = deltaText,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = deltaTint
                        )
                    }
                }

                // Daily Average Tile
                val (avgWhole, avgFrac) = splitCurrencyParts(summary.dailyAverage)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(GlacierTileBg)
                        .border(
                            BorderStroke(1.dp, GlacierPrimary.copy(alpha = 0.16f)),
                            RoundedCornerShape(14.dp)
                        )
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.daily_average),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.8.sp
                            ),
                            color = GlacierOutline
                        )
                        Icon(
                            imageVector = Icons.Outlined.QueryBuilder,
                            contentDescription = null,
                            tint = GlacierPrimary.copy(alpha = 0.65f),
                            modifier = Modifier.size(15.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "₹$avgWhole",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 23.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = GlacierOnSurface
                        )
                        Text(
                            text = avgFrac,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = GlacierPrimary.copy(alpha = 0.65f),
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (summary.isPacedOnBudget) GlacierPrimary.copy(alpha = 0.85f)
                                    else GlacierError
                                )
                        )
                        Text(
                            text = stringResource(
                                if (summary.isPacedOnBudget) R.string.paced_on_budget
                                else R.string.over_budget_pace
                            ),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Medium
                            ),
                            color = GlacierOnSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Sleek Pacing Progress Bar (Tappable to edit monthly budget)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onBudgetClick)
                    .padding(vertical = 2.dp)
                    .testTag("budget_progress_bar"),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = stringResource(R.string.monthly_spend_limit),
                            style = MaterialTheme.typography.bodySmall,
                            color = GlacierOnSurfaceVariant
                        )
                        Text(
                            text = "₹${FinTrackViewModel.formatAmount(summary.budgetLimit)}",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = GlacierOnSurface
                        )
                    }
                    Text(
                        text = "${summary.budgetPercent}%",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (summary.budgetPercent > 100) GlacierError else GlacierPrimary
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(9.dp)
                        .clip(CircleShape)
                        .background(GlacierSurfaceContainerHighest.copy(alpha = 0.65f))
                        .border(BorderStroke(1.dp, GlacierPrimary.copy(alpha = 0.16f)), CircleShape)
                        .padding(1.dp)
                ) {
                    val barFraction = summary.budgetProgressFraction.coerceAtLeast(0.02f)
                    val barBrush = if (summary.budgetPercent > 100) {
                        Brush.horizontalGradient(listOf(GlacierError.copy(alpha = 0.8f), GlacierError))
                    } else {
                        Brush.horizontalGradient(
                            listOf(
                                GlacierPrimary.copy(alpha = 0.72f),
                                GlacierPrimary,
                                GlacierPrimaryFixed
                            )
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(barFraction)
                            .height(7.dp)
                            .clip(CircleShape)
                            .background(barBrush)
                    )
                }
            }
        }
    }
}

@Composable
private fun TransactionGroupSection(
    group: TransactionDateGroup,
    onTransactionClick: (Transaction) -> Unit,
    onToggleTaxDeductible: (Transaction) -> Unit,
    onRequestDeleteTransaction: (Transaction) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Date Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                if (group.isToday) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .shadow(6.dp, CircleShape, ambientColor = GlacierPrimary, spotColor = GlacierPrimary)
                            .clip(CircleShape)
                            .background(GlacierPrimary)
                    )
                }
                Text(
                    text = group.dateLabel.uppercase(Locale.US),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    ),
                    color = GlacierOnSurface
                )
                val txnWord = if (group.transactions.size == 1) "transaction" else "transactions"
                Text(
                    text = "• ${group.transactions.size} $txnWord",
                    style = MaterialTheme.typography.bodySmall,
                    color = GlacierOutline
                )
            }

            Text(
                text = "-₹${FinTrackViewModel.formatAmount(group.dayTotal)}",
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = GlacierPrimary.copy(alpha = 0.85f)
            )
        }

        // Group List Container
        GlacierSubtleCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
            Column(modifier = Modifier.fillMaxWidth()) {
                group.transactions.forEachIndexed { idx, txn ->
                    TransactionRowItem(
                        transaction = txn,
                        onClick = { onTransactionClick(txn) },
                        onEdit = { onTransactionClick(txn) },
                        onToggleTaxDeductible = { onToggleTaxDeductible(txn) },
                        onDelete = { onRequestDeleteTransaction(txn) }
                    )
                    if (idx < group.transactions.lastIndex) {
                        HorizontalDivider(
                            color = GlacierPrimary.copy(alpha = 0.10f),
                            thickness = 1.dp
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionRowItem(
    transaction: Transaction,
    onClick: () -> Unit,
    onEdit: () -> Unit = onClick,
    onToggleTaxDeductible: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val style = categoryVisualStyle(transaction.category, transaction.merchant)
    var menuExpanded by remember { mutableStateOf(false) }

    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { targetValue ->
            when (targetValue) {
                SwipeToDismissBoxValue.StartToEnd -> {
                    onEdit()
                    false
                }
                SwipeToDismissBoxValue.EndToStart -> {
                    onDelete?.invoke()
                    false
                }
                SwipeToDismissBoxValue.Settled -> true
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = true,
        enableDismissFromEndToStart = onDelete != null,
        backgroundContent = {
            val direction = dismissState.dismissDirection
            val isEditSwipe = direction == SwipeToDismissBoxValue.StartToEnd
            val isDeleteSwipe = direction == SwipeToDismissBoxValue.EndToStart
            val bgColor = when {
                isEditSwipe -> GlacierPrimaryContainer.copy(alpha = 0.92f)
                isDeleteSwipe -> GlacierErrorContainer.copy(alpha = 0.92f)
                else -> Color.Transparent
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(bgColor)
                    .padding(horizontal = 20.dp),
                contentAlignment = if (isEditSwipe) Alignment.CenterStart else Alignment.CenterEnd
            ) {
                if (isEditSwipe) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = stringResource(R.string.action_edit_transaction),
                            tint = GlacierPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Edit",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = GlacierPrimary
                        )
                    }
                } else if (isDeleteSwipe) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Delete",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = GlacierError
                        )
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = stringResource(R.string.action_delete_transaction),
                            tint = GlacierError,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        },
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(GlacierSurfaceContainer.copy(alpha = 0.35f))
                .clickable(onClick = onClick)
                .padding(start = 14.dp, end = 4.dp, top = 11.dp, bottom = 11.dp)
                .testTag("txn_row_${transaction.id}"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CategoryIconBadge(
                    category = transaction.category,
                    merchant = transaction.merchant,
                    size = 40.dp
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = transaction.merchant,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = GlacierOnSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(5.dp))
                                .background(style.pillBg)
                                .border(BorderStroke(1.dp, style.pillBorder), RoundedCornerShape(5.dp))
                                .padding(horizontal = 6.dp, vertical = 1.5.dp)
                        ) {
                            Text(
                                text = transaction.category,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = style.pillText,
                                maxLines = 1
                            )
                        }
                        Text(
                            text = "• ${transaction.paymentMethod} • ${transaction.timeLabel}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = GlacierOutline,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(start = 8.dp),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "-₹${FinTrackViewModel.formatAmount(transaction.amount)}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = GlacierOnSurface
                    )
                    StatusTagPill(statusTag = transaction.statusTag)
                }

                // 48dp touch-target three-dot overflow menu
                Box {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .defaultMinSize(minWidth = 44.dp, minHeight = 48.dp)
                            .clip(CircleShape)
                            .clickable { menuExpanded = true }
                            .testTag("txn_menu_${transaction.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.MoreVert,
                            contentDescription = stringResource(R.string.cd_transaction_actions),
                            tint = GlacierOnSurfaceVariant.copy(alpha = 0.85f),
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        containerColor = GlacierSurfaceContainerHigh,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, GlacierPrimary.copy(alpha = 0.22f))
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = stringResource(R.string.action_edit_transaction),
                                    color = GlacierOnSurface,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = null,
                                    tint = GlacierPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onEdit()
                            },
                            modifier = Modifier.testTag("menu_edit_${transaction.id}")
                        )

                        if (onToggleTaxDeductible != null) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = stringResource(
                                            if (transaction.taxDeductible) R.string.action_remove_tax_tag
                                            else R.string.action_mark_tax_deductible
                                        ),
                                        color = GlacierOnSurface,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.LocalOffer,
                                        contentDescription = null,
                                        tint = GlacierTertiary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    onToggleTaxDeductible()
                                },
                                modifier = Modifier.testTag("menu_tax_${transaction.id}")
                            )
                        }

                        if (onDelete != null) {
                            HorizontalDivider(color = GlacierPrimary.copy(alpha = 0.10f))
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = stringResource(R.string.action_delete_transaction),
                                        color = GlacierError,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = null,
                                        tint = GlacierError,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    onDelete()
                                },
                                modifier = Modifier.testTag("menu_delete_${transaction.id}")
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReconciledFeedFooter(
    summary: ReconciliationSummary,
    onToggleArchive: () -> Unit
) {
    val monthShort = summary.monthLabel.substringBefore(" ")
    val isViewingSep = summary.selectedMonthKey == "2024-09"
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(GlacierSurfaceContainer.copy(alpha = 0.72f))
                .border(BorderStroke(1.dp, GlacierPrimary.copy(alpha = 0.24f)), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Verified,
                contentDescription = null,
                tint = GlacierPrimary,
                modifier = Modifier.size(19.dp)
            )
        }
        Text(
            text = "All ${summary.transactionCount} transactions for $monthShort reconciled",
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            ),
            color = GlacierOutline
        )
        TextButton(
            onClick = onToggleArchive,
            modifier = Modifier.testTag("toggle_archive_button")
        ) {
            Text(
                text = stringResource(
                    if (isViewingSep) R.string.show_october_current
                    else R.string.load_september_archive
                ).uppercase(Locale.US),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                ),
                color = GlacierPrimary
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Outlined.History,
                contentDescription = null,
                tint = GlacierPrimary,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

@Composable
private fun EmptyTransactionsCard(
    hasActiveFilters: Boolean,
    onResetFilters: () -> Unit
) {
    GlacierSubtleCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
                tint = GlacierPrimary.copy(alpha = 0.75f),
                modifier = Modifier.size(32.dp)
            )
            Text(
                text = if (hasActiveFilters) "No matching transactions" else "No expenses recorded yet",
                style = MaterialTheme.typography.titleMedium,
                color = GlacierOnSurface
            )
            Text(
                text = if (hasActiveFilters) {
                    "Try adjusting your search query, category chip, or advanced filters."
                } else {
                    "Tap the glowing + button below to record your first expense."
                },
                style = MaterialTheme.typography.bodySmall,
                color = GlacierOnSurfaceVariant
            )
            if (hasActiveFilters) {
                TextButton(onClick = onResetFilters) {
                    Text("Reset Filters", color = GlacierPrimary, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private fun splitCurrencyParts(amount: Double): Pair<String, String> {
    val formatted = FinTrackViewModel.formatAmount(amount)
    val dotIndex = formatted.lastIndexOf('.')
    return if (dotIndex >= 0) {
        formatted.substring(0, dotIndex) to formatted.substring(dotIndex)
    } else {
        formatted to ".00"
    }
}
