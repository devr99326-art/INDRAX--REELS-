package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val ColorContainerGold = Color(0xFF3A2B00)
private val ColorOutlineSubtle = Color(0xFF1C2B52)

private val IndraXColorScheme = darkColorScheme(
    primary = IndraGold,
    onPrimary = IndraOnGold,
    primaryContainer = ColorContainerGold,
    onPrimaryContainer = IndraGoldLight,
    secondary = CyberBlue,
    onSecondary = PearlWhite,
    secondaryContainer = CyberBlueDeep,
    onSecondaryContainer = CyberCyan,
    tertiary = CyberCyan,
    onTertiary = CosmicVoid,
    background = CosmicVoid,
    onBackground = PearlWhite,
    surface = CosmicNavy,
    onSurface = PearlWhite,
    surfaceVariant = CosmicCard,
    onSurfaceVariant = SilverMuted,
    surfaceContainerLowest = CosmicVoid,
    surfaceContainerLow = CosmicNavy,
    surfaceContainer = CosmicSurface,
    surfaceContainerHigh = CosmicCard,
    surfaceContainerHighest = CosmicElevated,
    outline = CosmicBorder,
    outlineVariant = ColorOutlineSubtle,
    error = HeartCrimson,
    onError = PearlWhite,
)

val IndraXShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun IndraXTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = IndraXColorScheme,
        typography = IndraXTypography,
        shapes = IndraXShapes,
        content = content,
    )
}
