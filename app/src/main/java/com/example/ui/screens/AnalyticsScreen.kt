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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CategoryIconBadge
import com.example.ui.components.GlacierCard
import com.example.ui.components.GlacierSubtleCard
import com.example.ui.theme.CoffeeBadgeIcon
import com.example.ui.theme.GlacierError
import com.example.ui.theme.GlacierOnSurface
import com.example.ui.theme.GlacierOnSurfaceVariant
import com.example.ui.theme.GlacierOutline
import com.example.ui.theme.GlacierPrimary
import com.example.ui.theme.GlacierPrimaryFixed
import com.example.ui.theme.GlacierSecondary
import com.example.ui.theme.GlacierSurfaceContainer
import com.example.ui.theme.GlacierSurfaceContainerHighest
import com.example.ui.theme.GlacierTertiary
import com.example.ui.theme.GlacierTileBg
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.viewmodel.FinTrackDashboardData
import com.example.viewmodel.FinTrackViewModel
import kotlin.math.roundToInt

private val AnalyticsPalette = listOf(
    GlacierPrimary,
    GlacierTertiary,
    CoffeeBadgeIcon,
    GlacierPrimaryFixed,
    GlacierError,
    GlacierSecondary
)

@Composable
fun AnalyticsScreen(
    data: FinTrackDashboardData,
    onOpenMonthSelector: () -> Unit,
    bottomPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val summary = data.reconciliation
    val taxDeductibleTotal = data.monthTransactions.filter { it.taxDeductible }.sumOf { it.amount }
    val taxCount = data.monthTransactions.count { it.taxDeductible }
    val topMerchants = data.monthTransactions
        .groupBy { it.merchant }
        .map { (merchant, txns) -> Triple(merchant, txns.first().category, txns.sumOf { it.amount }) }
        .sortedByDescending { it.third }
        .take(5)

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
        // Period Header + Donut Breakdown Card
        item(key = "analytics_donut") {
            GlacierCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "SPEND DISTRIBUTION",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    letterSpacing = 1.2.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = GlacierPrimary.copy(alpha = 0.85f)
                            )
                            Text(
                                text = "By Category",
                                style = MaterialTheme.typography.titleLarge,
                                color = GlacierOnSurface
                            )
                        }

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(GlacierSurfaceContainer.copy(alpha = 0.85f))
                                .border(
                                    BorderStroke(1.dp, GlacierPrimary.copy(alpha = 0.22f)),
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable(onClick = onOpenMonthSelector)
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CalendarToday,
                                contentDescription = null,
                                tint = GlacierPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = summary.monthLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = GlacierOnSurface
                            )
                            Icon(
                                imageVector = Icons.Outlined.ExpandMore,
                                contentDescription = null,
                                tint = GlacierPrimary.copy(alpha = 0.7f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        // Luminous Category Donut Chart
                        Box(
                            modifier = Modifier.size(136.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val stroke = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Butt)
                                if (data.categoryBreakdowns.isEmpty()) {
                                    drawArc(
                                        color = GlacierSurfaceContainerHighest,
                                        startAngle = 0f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        style = stroke
                                    )
                                } else {
                                    var startAngle = -90f
                                    data.categoryBreakdowns.forEachIndexed { idx, item ->
                                        val sweep = (item.percentage * 360f).coerceAtLeast(4f)
                                        val color = AnalyticsPalette[idx % AnalyticsPalette.size]
                                        drawArc(
                                            color = color,
                                            startAngle = startAngle,
                                            sweepAngle = (sweep - 2.5f).coerceAtLeast(2f),
                                            useCenter = false,
                                            style = stroke
                                        )
                                        startAngle += sweep
                                    }
                                }
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "TOTAL",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = GlacierOutline
                                )
                                Text(
                                    text = "₹${FinTrackViewModel.formatAmount(summary.totalExpenses)}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = GlacierOnSurface
                                )
                            }
                        }

                        // Legend List
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            data.categoryBreakdowns.take(5).forEachIndexed { idx, item ->
                                val swatch = AnalyticsPalette[idx % AnalyticsPalette.size]
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(swatch)
                                        )
                                        Text(
                                            text = item.category,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = GlacierOnSurface,
                                            maxLines = 1
                                        )
                                    }
                                    Text(
                                        text = "${(item.percentage * 100f).roundToInt()}%",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp,
                                        color = swatch
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Tax Deductible & Insight Metric Row
        item(key = "analytics_metrics") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(GlacierTileBg)
                        .border(BorderStroke(1.dp, GlacierPrimary.copy(alpha = 0.16f)), RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "TAX & HSA ELIGIBLE",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        color = GlacierOutline
                    )
                    Text(
                        text = "₹${FinTrackViewModel.formatAmount(taxDeductibleTotal)}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        color = GlacierPrimary
                    )
                    Text(
                        text = "$taxCount tagged entries",
                        style = MaterialTheme.typography.bodySmall,
                        color = GlacierOnSurfaceVariant
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(GlacierTileBg)
                        .border(BorderStroke(1.dp, GlacierTertiary.copy(alpha = 0.22f)), RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "AVG TRANSACTION",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        color = GlacierOutline
                    )
                    val avgTxn = if (summary.transactionCount > 0) {
                        summary.totalExpenses / summary.transactionCount
                    } else 0.0
                    Text(
                        text = "₹${FinTrackViewModel.formatAmount(avgTxn)}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        color = GlacierTertiary
                    )
                    Text(
                        text = "${summary.transactionCount} total entries",
                        style = MaterialTheme.typography.bodySmall,
                        color = GlacierOnSurfaceVariant
                    )
                }
            }
        }

        // Ranked Category Breakdown Bars
        item(key = "category_bars") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "CATEGORY BREAKDOWN",
                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.sp),
                    color = GlacierOnSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                GlacierSubtleCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        if (data.categoryBreakdowns.isEmpty()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ReceiptLong,
                                    contentDescription = null,
                                    tint = GlacierOutline
                                )
                                Text(
                                    text = "No transactions in ${summary.monthLabel} to analyze.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = GlacierOnSurfaceVariant
                                )
                            }
                        } else {
                            data.categoryBreakdowns.forEachIndexed { idx, item ->
                                val barColor = AnalyticsPalette[idx % AnalyticsPalette.size]
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = item.category,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = GlacierOnSurface
                                            )
                                            Text(
                                                text = "${item.transactionCount} txns",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = GlacierOutline
                                            )
                                        }
                                        Text(
                                            text = "₹${FinTrackViewModel.formatAmount(item.totalAmount)}",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = GlacierOnSurface
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(CircleShape)
                                            .background(GlacierSurfaceContainerHighest.copy(alpha = 0.65f))
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(item.percentage.coerceIn(0.03f, 1f))
                                                .height(7.dp)
                                                .clip(CircleShape)
                                                .background(barColor)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Top Merchants
        if (topMerchants.isNotEmpty()) {
            item(key = "top_merchants") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "TOP MERCHANTS",
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.sp),
                        color = GlacierOnSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    GlacierSubtleCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            topMerchants.forEachIndexed { idx, (merchant, category, total) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        CategoryIconBadge(category = category, merchant = merchant)
                                        Column {
                                            Text(
                                                text = merchant,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = GlacierOnSurface
                                            )
                                            Text(
                                                text = category,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = GlacierOutline
                                            )
                                        }
                                    }
                                    Text(
                                        text = "₹${FinTrackViewModel.formatAmount(total)}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = GlacierPrimary
                                    )
                                }
                                if (idx < topMerchants.lastIndex) {
                                    HorizontalDivider(color = GlacierPrimary.copy(alpha = 0.08f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
