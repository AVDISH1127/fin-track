package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val FinTrackDarkColorScheme = darkColorScheme(
    primary = GlacierPrimary,
    onPrimary = GlacierOnPrimary,
    primaryContainer = GlacierPrimaryContainer,
    onPrimaryContainer = GlacierOnPrimaryContainer,
    secondary = GlacierSecondary,
    onSecondary = GlacierOnSecondary,
    secondaryContainer = GlacierSecondaryContainer,
    onSecondaryContainer = GlacierOnSecondaryContainer,
    tertiary = GlacierTertiary,
    onTertiary = GlacierOnTertiary,
    tertiaryContainer = GlacierTertiaryContainer,
    onTertiaryContainer = GlacierOnTertiaryContainer,
    background = GlacierBackground,
    onBackground = GlacierOnSurface,
    surface = GlacierSurface,
    onSurface = GlacierOnSurface,
    surfaceVariant = GlacierSurfaceVariant,
    onSurfaceVariant = GlacierOnSurfaceVariant,
    surfaceContainerLowest = GlacierSurfaceContainerLowest,
    surfaceContainerLow = GlacierSurfaceContainerLow,
    surfaceContainer = GlacierSurfaceContainer,
    surfaceContainerHigh = GlacierSurfaceContainerHigh,
    surfaceContainerHighest = GlacierSurfaceContainerHighest,
    outline = GlacierOutline,
    outlineVariant = GlacierOutlineVariant,
    error = GlacierError,
    onError = GlacierOnError,
    errorContainer = GlacierErrorContainer,
    onErrorContainer = GlacierOnErrorContainer,
    inverseSurface = GlacierOnSurface,
    inverseOnSurface = GlacierSurfaceDim,
    inversePrimary = GlacierPrimaryContainer,
    surfaceTint = GlacierPrimary
)

private val FinTrackShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun FinTrackTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FinTrackDarkColorScheme,
        typography = FinTrackTypography,
        shapes = FinTrackShapes,
        content = content
    )
}
