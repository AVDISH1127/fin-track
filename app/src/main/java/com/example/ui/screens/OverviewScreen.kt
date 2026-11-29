package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.DirectionsSubway
import androidx.compose.material.icons.outlined.LocalCafe
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Transaction
import com.example.ui.components.CategoryIconBadge
import com.example.ui.components.GlacierCard
import com.example.ui.components.GlacierSubtleCard
import com.example.ui.theme.GlacierError
import com.example.ui.theme.GlacierOnSurface
import com.example.ui.theme.GlacierOnSurfaceVariant
import com.example.ui.theme.GlacierOutline
import com.example.ui.theme.GlacierPrimary
import com.example.ui.theme.GlacierPrimaryFixed
import com.example.ui.theme.GlacierSurfaceContainerHigh
import com.example.ui.theme.GlacierSurfaceContainerHighest
import com.example.ui.theme.GlacierTertiary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.viewmodel.FinTrackDashboardData
import com.example.viewmodel.FinTrackViewModel

@Composable
fun OverviewScreen(
    data: FinTrackDashboardData,
    onQuickAddCategory: (String) -> Unit,
    onOpenHistory: () -> Unit,
    onTransactionClick: (Transaction) -> Unit,
    onToggleTaxDeductible: (Transaction) -> Unit,
    onRequestDeleteTransaction: (Transaction) -> Unit,
    onEditBudgetClick: () -> Unit,
    bottomPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val summary = data.reconciliation
    val remaining = (summary.budgetLimit - summary.totalExpenses).coerceAtLeast(0.0)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 680.dp),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 14.dp,
            bottom = bottomPadding.calculateBottomPadding() + 96.dp
        ),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Hero Budget Health Card with Luminous Circular Arc
        item(key = "overview_hero") {
            GlacierCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onEditBudgetClick)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${summary.monthLabel.uppercase()} BUDGET",
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 1.2.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = GlacierPrimary.copy(alpha = 0.85f)
                        )
                        Text(
                            text = "₹${FinTrackViewModel.formatAmount(remaining)}",
                            style = MaterialTheme.typography.displaySmall.copy(fontSize = 26.sp),
                            color = GlacierOnSurface
                        )
                        Text(
                            text = "Remaining of ₹${FinTrackViewModel.formatAmount(summary.budgetLimit)} limit",
                            style = MaterialTheme.typography.bodySmall,
                            color = GlacierOnSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            Column {
                                Text(
                                    text = "Spent",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GlacierOutline
                                )
                                Text(
                                    text = "₹${FinTrackViewModel.formatAmount(summary.totalExpenses)}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = GlacierPrimary
                                )
                            }
                            Column {
                                Text(
                                    text = "Daily Pace",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GlacierOutline
                                )
                                Text(
                                    text = "₹${FinTrackViewModel.formatAmount(summary.dailyAverage)}/d",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = GlacierOnSurface
                                )
                            }
                        }
                    }

                    // Circular Pacing Ring
                    Box(
                        modifier = Modifier.size(92.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val stroke = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round)
                            drawArc(
                                color = GlacierSurfaceContainerHighest,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = stroke
                            )
                            val sweep = (summary.budgetProgressFraction * 360f).coerceIn(10f, 360f)
                            drawArc(
                                brush = Brush.sweepGradient(
                                    colors = if (summary.budgetPercent > 100) {
                                        listOf(GlacierError, GlacierError)
                                    } else {
                                        listOf(GlacierPrimary, GlacierPrimaryFixed, GlacierTertiary, GlacierPrimary)
                                    }
                                ),
                                startAngle = -90f,
                                sweepAngle = sweep,
                                useCenter = false,
                                style = stroke
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${summary.budgetPercent}%",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = if (summary.budgetPercent > 100) GlacierError else GlacierPrimary
                            )
                            Text(
                                text = "used",
                                style = MaterialTheme.typography.labelSmall,
                                color = GlacierOutline
                            )
                        }
                    }
                }
            }
        }

        // Quick Log Shortcuts
        item(key = "quick_log") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "QUICK LOG EXPENSE",
                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.sp),
                    color = GlacierOnSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickLogTile(
                        label = "Coffee",
                        icon = Icons.Outlined.LocalCafe,
                        onClick = { onQuickAddCategory("Coffee") },
                        modifier = Modifier.weight(1f)
                    )
                    QuickLogTile(
                        label = "Dining",
                        icon = Icons.Outlined.Restaurant,
                        onClick = { onQuickAddCategory("Food & Dining") },
                        modifier = Modifier.weight(1f)
                    )
                    QuickLogTile(
                        label = "Transit",
                        icon = Icons.Outlined.DirectionsSubway,
                        onClick = { onQuickAddCategory("Transport") },
                        modifier = Modifier.weight(1f)
                    )
                    QuickLogTile(
                        label = "Grocery",
                        icon = Icons.Outlined.ShoppingCart,
                        onClick = { onQuickAddCategory("Grocery") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Recurring Bills & Fixed Commitments
        if (data.recurringTransactions.isNotEmpty()) {
            item(key = "recurring_bills") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Bolt,
                                contentDescription = null,
                                tint = GlacierTertiary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "RECURRING COMMITMENTS",
                                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.sp),
                                color = GlacierOnSurfaceVariant
                            )
                        }
                        Text(
                            text = "₹${FinTrackViewModel.formatAmount(data.recurringTransactions.sumOf { it.amount })}/mo",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = GlacierTertiary
                        )
                    }
                    GlacierSubtleCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            data.recurringTransactions.take(4).forEachIndexed { idx, txn ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onTransactionClick(txn) }
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        CategoryIconBadge(category = txn.category, merchant = txn.merchant)
                                        Column {
                                            Text(
                                                text = txn.merchant,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = GlacierOnSurface
                                            )
                                            Text(
                                                text = "${txn.category} • ${txn.paymentMethod}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = GlacierOutline
                                            )
                                        }
                                    }
                                    Text(
                                        text = "-₹${FinTrackViewModel.formatAmount(txn.amount)}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = GlacierOnSurface
                                    )
                                }
                                if (idx < data.recurringTransactions.take(4).lastIndex) {
                                    HorizontalDivider(color = GlacierPrimary.copy(alpha = 0.08f))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Recent Activity Preview
        item(key = "recent_preview") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "LATEST ACTIVITY",
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.sp),
                        color = GlacierOnSurfaceVariant
                    )
                    TextButton(
                        onClick = onOpenHistory,
                        modifier = Modifier.testTag("overview_view_all_history")
                    ) {
                        Text("View History", color = GlacierPrimary, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                            contentDescription = null,
                            tint = GlacierPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                GlacierSubtleCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        data.monthTransactions.take(4).forEachIndexed { idx, txn ->
                            TransactionRowItem(
                                transaction = txn,
                                onClick = { onTransactionClick(txn) },
                                onEdit = { onTransactionClick(txn) },
                                onToggleTaxDeductible = { onToggleTaxDeductible(txn) },
                                onDelete = { onRequestDeleteTransaction(txn) }
                            )
                            if (idx < data.monthTransactions.take(4).lastIndex) {
                                HorizontalDivider(color = GlacierPrimary.copy(alpha = 0.10f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickLogTile(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(GlacierSurfaceContainerHigh.copy(alpha = 0.72f))
            .border(BorderStroke(1.dp, GlacierPrimary.copy(alpha = 0.18f)), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp, horizontal = 6.dp)
            .testTag("quick_log_${label.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = GlacierPrimary,
            modifier = Modifier.size(21.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = GlacierOnSurface
        )
    }
}
