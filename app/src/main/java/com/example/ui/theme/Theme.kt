package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val ColorAlphaOutline = SubtleBorder.copy(alpha = 0.85f)

private val ZyroLuxuryDarkColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = ObsidianVoid,
    primaryContainer = GoldContainer,
    onPrimaryContainer = StarYellow,
    secondary = ElectricCyan,
    onSecondary = ObsidianVoid,
    secondaryContainer = CyanContainer,
    onSecondaryContainer = ElectricCyan,
    tertiary = RoseQuartz,
    onTertiary = Color.White,
    tertiaryContainer = RoseContainer,
    onTertiaryContainer = RoseQuartz,
    background = ObsidianVoid,
    onBackground = TextPrimary,
    surface = MidnightSurface,
    onSurface = TextPrimary,
    surfaceVariant = VelvetSlate,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = Color(0xFF0A061A),
    surfaceContainerLow = Color(0xFF150E30),
    surfaceContainer = MidnightSurface,
    surfaceContainerHigh = VelvetSlate,
    surfaceContainerHighest = ElevatedSlate,
    outline = SubtleBorder,
    outlineVariant = ColorAlphaOutline,
    error = CrimsonAlert,
    onError = Color.White,
    errorContainer = CrimsonContainer,
    onErrorContainer = CrimsonAlert
)

val ZyroShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ZyroTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ZyroLuxuryDarkColorScheme,
        typography = Typography,
        shapes = ZyroShapes,
        content = content
    )
}
