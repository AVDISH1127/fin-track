package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Coffee
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.DirectionsSubway
import androidx.compose.material.icons.outlined.LocalCafe
import androidx.compose.material.icons.outlined.LocalTaxi
import androidx.compose.material.icons.outlined.Medication
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.QueryStats
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.FinTrackConstants
import com.example.ui.theme.CoffeeBadgeBg
import com.example.ui.theme.CoffeeBadgeBorder
import com.example.ui.theme.CoffeeBadgeIcon
import com.example.ui.theme.GlacierBackground
import com.example.ui.theme.GlacierCardEnd
import com.example.ui.theme.GlacierCardStart
import com.example.ui.theme.GlacierError
import com.example.ui.theme.GlacierErrorContainer
import com.example.ui.theme.GlacierNavEnd
import com.example.ui.theme.GlacierNavStart
import com.example.ui.theme.GlacierOnPrimary
import com.example.ui.theme.GlacierOnSurface
import com.example.ui.theme.GlacierOnSurfaceVariant
import com.example.ui.theme.GlacierOutline
import com.example.ui.theme.GlacierOutlineVariant
import com.example.ui.theme.GlacierPrimary
import com.example.ui.theme.GlacierPrimaryContainer
import com.example.ui.theme.GlacierPrimaryFixed
import com.example.ui.theme.GlacierSubtleCardEnd
import com.example.ui.theme.GlacierSubtleCardStart
import com.example.ui.theme.GlacierSurfaceBright
import com.example.ui.theme.GlacierSurfaceContainer
import com.example.ui.theme.GlacierSurfaceContainerHigh
import com.example.ui.theme.GlacierTertiary
import com.example.ui.theme.GlacierTertiaryContainer

enum class FinTrackTab(val labelRes: Int, val title: String, val icon: ImageVector) {
    OVERVIEW(R.string.nav_overview, "Overview", Icons.Outlined.Dashboard),
    ANALYTICS(R.string.nav_analytics, "Analytics", Icons.Outlined.QueryStats),
    HISTORY(R.string.nav_history, "History", Icons.Outlined.ReceiptLong)
}

@Composable
fun GlacierAmbientBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .background(GlacierBackground)
            .drawBehind {
                // Top center cyan ambient glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            GlacierPrimary.copy(alpha = 0.14f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.05f),
                        radius = size.width * 0.75f
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.05f),
                    radius = size.width * 0.75f
                )
                // Right middle tertiary lavender glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            GlacierTertiary.copy(alpha = 0.11f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 1.05f, size.height * 0.42f),
                        radius = size.width * 0.65f
                    ),
                    center = Offset(size.width * 1.05f, size.height * 0.42f),
                    radius = size.width * 0.65f
                )
                // Bottom left cyan glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            GlacierPrimary.copy(alpha = 0.09f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * -0.05f, size.height * 0.78f),
                        radius = size.width * 0.6f
                    ),
                    center = Offset(size.width * -0.05f, size.height * 0.78f),
                    radius = size.width * 0.6f
                )
            },
        content = content
    )
}

@Composable
fun GlacierCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    borderColor: Color = GlacierPrimary.copy(alpha = 0.16f),
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(GlacierCardStart, GlacierCardEnd)
                )
            )
            .border(BorderStroke(1.dp, borderColor), shape),
        content = content
    )
}

@Composable
fun GlacierSubtleCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(GlacierSubtleCardStart, GlacierSubtleCardEnd)
                )
            )
            .border(BorderStroke(1.dp, GlacierPrimary.copy(alpha = 0.10f)), shape),
        content = content
    )
}

@Composable
fun PulsingCyanDot(
    modifier: Modifier = Modifier,
    dotSize: Dp = 6.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 2.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_scale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_alpha"
    )

    Box(modifier = modifier.size(dotSize * 2f), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(dotSize)
                .scale(pulseScale)
                .clip(CircleShape)
                .background(GlacierPrimary.copy(alpha = pulseAlpha))
        )
        Box(
            modifier = Modifier
                .size(dotSize)
                .clip(CircleShape)
                .background(GlacierPrimary)
        )
    }
}

@Composable
fun GlacierTopBar(
    screenTitle: String,
    avatarUrl: String?,
    hasUnreadAlert: Boolean,
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(GlacierBackground.copy(alpha = 0.90f))
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AsyncImage(
                    model = FinTrackConstants.LOGO_URL,
                    contentDescription = stringResource(R.string.cd_brand_logo),
                    fallback = painterResource(R.drawable.img_fintrack_launcher_icon_1795945296946),
                    error = painterResource(R.drawable.img_fintrack_launcher_icon_1795945296946),
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Fit
                )
                Column {
                    Text(
                        text = stringResource(R.string.brand_name),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        ),
                        color = GlacierPrimary.copy(alpha = 0.75f)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = screenTitle,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = GlacierOnSurface
                        )
                        PulsingCyanDot(dotSize = 5.dp)
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val notifCd = stringResource(R.string.cd_notifications)
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onNotificationsClick)
                        .semantics { contentDescription = notifCd }
                        .testTag("notifications_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(GlacierSurfaceContainer.copy(alpha = 0.65f))
                            .border(
                                BorderStroke(1.dp, GlacierPrimary.copy(alpha = 0.18f)),
                                RoundedCornerShape(12.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = null,
                            tint = GlacierOnSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        if (hasUnreadAlert) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(GlacierPrimary)
                            )
                        }
                    }
                }

                val profileCd = stringResource(R.string.cd_profile)
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onProfileClick)
                        .semantics { contentDescription = profileCd }
                        .testTag("profile_avatar_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        GlacierPrimary.copy(alpha = 0.85f),
                                        GlacierTertiary.copy(alpha = 0.7f)
                                    )
                                )
                            )
                            .padding(1.5.dp)
                    ) {
                        AsyncImage(
                            model = avatarUrl ?: FinTrackConstants.DEFAULT_AVATAR_URL,
                            contentDescription = null,
                            fallback = painterResource(R.drawable.img_fintrack_launcher_icon_1795945296946),
                            error = painterResource(R.drawable.img_fintrack_launcher_icon_1795945296946),
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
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
}

@Composable
fun GlacierFloatingBottomNav(
    selectedTab: FinTrackTab,
    onSelectTab: (FinTrackTab) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        val shape = RoundedCornerShape(18.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 440.dp)
                .height(66.dp)
                .shadow(
                    elevation = 20.dp,
                    shape = shape,
                    ambientColor = Color.Black,
                    spotColor = Color.Black
                )
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(GlacierNavStart, GlacierNavEnd)
                    )
                )
                .border(BorderStroke(1.dp, GlacierPrimary.copy(alpha = 0.18f)), shape)
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            BottomNavTabItem(
                tab = FinTrackTab.OVERVIEW,
                selected = selectedTab == FinTrackTab.OVERVIEW,
                onClick = { onSelectTab(FinTrackTab.OVERVIEW) },
                modifier = Modifier.testTag("nav_overview")
            )
            BottomNavTabItem(
                tab = FinTrackTab.ANALYTICS,
                selected = selectedTab == FinTrackTab.ANALYTICS,
                onClick = { onSelectTab(FinTrackTab.ANALYTICS) },
                modifier = Modifier.testTag("nav_analytics")
            )

            // Luminous Central Add Expense FAB
            val addCd = stringResource(R.string.cd_add_transaction)
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .shadow(
                        elevation = 14.dp,
                        shape = RoundedCornerShape(14.dp),
                        ambientColor = GlacierPrimary,
                        spotColor = GlacierPrimary
                    )
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(GlacierPrimary, GlacierPrimaryFixed)
                        )
                    )
                    .clickable(onClick = onAddClick)
                    .semantics { contentDescription = addCd }
                    .testTag("nav_add_expense_fab"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                    tint = GlacierOnPrimary,
                    modifier = Modifier.size(26.dp)
                )
            }

            BottomNavTabItem(
                tab = FinTrackTab.HISTORY,
                selected = selectedTab == FinTrackTab.HISTORY,
                onClick = { onSelectTab(FinTrackTab.HISTORY) },
                modifier = Modifier.testTag("nav_history")
            )
        }
    }
}

@Composable
private fun BottomNavTabItem(
    tab: FinTrackTab,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tint = if (selected) GlacierPrimary else GlacierOnSurfaceVariant
    Column(
        modifier = modifier
            .defaultMinSize(minWidth = 60.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = tab.icon,
            contentDescription = stringResource(tab.labelRes),
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = stringResource(tab.labelRes),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = tint
        )
    }
}

data class CategoryVisualStyle(
    val icon: ImageVector,
    val bgColor: Color,
    val borderColor: Color,
    val iconColor: Color,
    val pillBg: Color,
    val pillBorder: Color,
    val pillText: Color
)

fun categoryVisualStyle(category: String, merchant: String = ""): CategoryVisualStyle {
    return when {
        category.equals("Coffee", ignoreCase = true) -> CategoryVisualStyle(
            icon = Icons.Outlined.LocalCafe,
            bgColor = CoffeeBadgeBg,
            borderColor = CoffeeBadgeBorder,
            iconColor = CoffeeBadgeIcon,
            pillBg = GlacierSurfaceContainerHigh.copy(alpha = 0.85f),
            pillBorder = GlacierPrimary.copy(alpha = 0.16f),
            pillText = GlacierPrimary
        )
        category.equals("Food & Dining", ignoreCase = true) -> CategoryVisualStyle(
            icon = Icons.Outlined.Restaurant,
            bgColor = GlacierPrimary.copy(alpha = 0.15f),
            borderColor = GlacierPrimary.copy(alpha = 0.30f),
            iconColor = GlacierPrimary,
            pillBg = GlacierSurfaceContainerHigh.copy(alpha = 0.85f),
            pillBorder = GlacierPrimary.copy(alpha = 0.16f),
            pillText = GlacierPrimary
        )
        category.equals("Food & Drink", ignoreCase = true) -> CategoryVisualStyle(
            icon = Icons.Outlined.Coffee,
            bgColor = GlacierPrimary.copy(alpha = 0.10f),
            borderColor = GlacierPrimary.copy(alpha = 0.22f),
            iconColor = GlacierPrimary,
            pillBg = GlacierSurfaceContainerHigh.copy(alpha = 0.85f),
            pillBorder = GlacierPrimary.copy(alpha = 0.16f),
            pillText = GlacierOutline
        )
        category.equals("Transport", ignoreCase = true) -> {
            val isTaxi = merchant.contains("uber", ignoreCase = true) ||
                merchant.contains("lyft", ignoreCase = true) ||
                merchant.contains("cab", ignoreCase = true)
            CategoryVisualStyle(
                icon = if (isTaxi) Icons.Outlined.LocalTaxi else Icons.Outlined.DirectionsSubway,
                bgColor = if (isTaxi) GlacierSurfaceBright.copy(alpha = 0.72f) else GlacierSurfaceContainerHigh.copy(alpha = 0.85f),
                borderColor = GlacierPrimary.copy(alpha = 0.16f),
                iconColor = if (isTaxi) GlacierOnSurface else GlacierOnSurfaceVariant,
                pillBg = GlacierSurfaceContainerHigh.copy(alpha = 0.85f),
                pillBorder = GlacierPrimary.copy(alpha = 0.16f),
                pillText = GlacierOnSurfaceVariant
            )
        }
        category.equals("Grocery", ignoreCase = true) -> CategoryVisualStyle(
            icon = Icons.Outlined.ShoppingCart,
            bgColor = GlacierPrimaryContainer.copy(alpha = 0.35f),
            borderColor = GlacierPrimary.copy(alpha = 0.30f),
            iconColor = GlacierPrimary,
            pillBg = GlacierPrimary.copy(alpha = 0.10f),
            pillBorder = GlacierPrimary.copy(alpha = 0.22f),
            pillText = GlacierPrimary
        )
        category.equals("Bills", ignoreCase = true) -> CategoryVisualStyle(
            icon = Icons.Outlined.Bolt,
            bgColor = GlacierTertiaryContainer.copy(alpha = 0.35f),
            borderColor = GlacierTertiary.copy(alpha = 0.32f),
            iconColor = GlacierTertiary,
            pillBg = GlacierTertiaryContainer.copy(alpha = 0.42f),
            pillBorder = GlacierTertiary.copy(alpha = 0.32f),
            pillText = GlacierTertiary
        )
        category.equals("Health", ignoreCase = true) -> CategoryVisualStyle(
            icon = Icons.Outlined.Medication,
            bgColor = GlacierErrorContainer.copy(alpha = 0.45f),
            borderColor = GlacierError.copy(alpha = 0.32f),
            iconColor = GlacierError,
            pillBg = GlacierSurfaceContainerHigh.copy(alpha = 0.85f),
            pillBorder = GlacierPrimary.copy(alpha = 0.16f),
            pillText = GlacierOutline
        )
        category.equals("Shopping", ignoreCase = true) -> CategoryVisualStyle(
            icon = Icons.Outlined.ShoppingBag,
            bgColor = GlacierPrimaryContainer.copy(alpha = 0.35f),
            borderColor = GlacierPrimary.copy(alpha = 0.28f),
            iconColor = GlacierPrimaryFixed,
            pillBg = GlacierSurfaceContainerHigh.copy(alpha = 0.85f),
            pillBorder = GlacierPrimary.copy(alpha = 0.16f),
            pillText = GlacierPrimaryFixed
        )
        else -> CategoryVisualStyle(
            icon = Icons.Outlined.Movie,
            bgColor = GlacierTertiaryContainer.copy(alpha = 0.25f),
            borderColor = GlacierTertiary.copy(alpha = 0.25f),
            iconColor = GlacierTertiary,
            pillBg = GlacierSurfaceContainerHigh.copy(alpha = 0.85f),
            pillBorder = GlacierPrimary.copy(alpha = 0.16f),
            pillText = GlacierOnSurfaceVariant
        )
    }
}

@Composable
fun CategoryIconBadge(
    category: String,
    merchant: String = "",
    size: Dp = 40.dp
) {
    val style = categoryVisualStyle(category, merchant)
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .background(style.bgColor)
            .border(BorderStroke(1.dp, style.borderColor), shape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = style.icon,
            contentDescription = category,
            tint = style.iconColor,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun StatusTagPill(statusTag: String) {
    val (bg, border, textColor, weight) = when (statusTag) {
        "Cleared" -> QuadStyle(
            GlacierPrimary.copy(alpha = 0.10f),
            GlacierPrimary.copy(alpha = 0.22f),
            GlacierPrimary,
            FontWeight.Medium
        )
        "HSA Tagged" -> QuadStyle(
            GlacierPrimary.copy(alpha = 0.16f),
            GlacierPrimary.copy(alpha = 0.32f),
            GlacierPrimary,
            FontWeight.Bold
        )
        "Recurring" -> QuadStyle(
            GlacierTertiaryContainer.copy(alpha = 0.35f),
            GlacierTertiary.copy(alpha = 0.32f),
            GlacierTertiary,
            FontWeight.SemiBold
        )
        "Auto-categorized" -> QuadStyle(
            GlacierSurfaceContainerHigh.copy(alpha = 0.85f),
            GlacierOutlineVariant.copy(alpha = 0.65f),
            GlacierOutline,
            FontWeight.Medium
        )
        "Personal" -> QuadStyle(
            GlacierSurfaceContainerHigh.copy(alpha = 0.85f),
            GlacierOutlineVariant.copy(alpha = 0.65f),
            GlacierOnSurfaceVariant,
            FontWeight.Medium
        )
        else -> QuadStyle(
            GlacierErrorContainer.copy(alpha = 0.35f),
            GlacierError.copy(alpha = 0.30f),
            GlacierError,
            FontWeight.Medium
        )
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(5.dp))
            .background(bg)
            .border(BorderStroke(1.dp, border), RoundedCornerShape(5.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = statusTag,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = weight
            ),
            color = textColor,
            maxLines = 1
        )
    }
}

private data class QuadStyle(
    val bg: Color,
    val border: Color,
    val textColor: Color,
    val weight: FontWeight
)
