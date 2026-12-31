package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = SproutTeal,
    onPrimary = Color.White,
    primaryContainer = SproutMintContainer,
    onPrimaryContainer = SproutOnMint,
    secondary = SunnyMarigold,
    onSecondary = SunnyOnCream,
    secondaryContainer = SunnyCreamContainer,
    onSecondaryContainer = SunnyOnCream,
    tertiary = BerryCoral,
    onTertiary = Color.White,
    tertiaryContainer = BerryContainer,
    onTertiaryContainer = BerryOnContainer,
    background = CreamBackground,
    onBackground = InkDark,
    surface = CreamSurface,
    onSurface = InkDark,
    surfaceVariant = CreamSurfaceVariant,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = CreamSurface,
    surfaceContainer = CreamSurfaceVariant,
    surfaceContainerHigh = CreamSurfaceHigh,
    surfaceContainerHighest = WarmOutline,
    outline = WarmOutline,
    outlineVariant = Color(0xFFE7DECE),
    error = Color(0xFFD64545),
    onError = Color.White,
)

private val DarkColorScheme = darkColorScheme(
    primary = SproutTealBright,
    onPrimary = Color(0xFF00382B),
    primaryContainer = Color(0xFF0E513F),
    onPrimaryContainer = Color(0xFFC4F6E6),
    secondary = SunnyMarigoldBright,
    onSecondary = Color(0xFF3E2900),
    secondaryContainer = Color(0xFF5D4000),
    onSecondaryContainer = Color(0xFFFFE5A5),
    tertiary = BerryCoralBright,
    onTertiary = Color(0xFF4D120B),
    tertiaryContainer = Color(0xFF6B241A),
    onTertiaryContainer = Color(0xFFFFDBD5),
    background = NightBackground,
    onBackground = NightText,
    surface = NightSurface,
    onSurface = NightText,
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = NightMuted,
    surfaceContainerLowest = Color(0xFF0E1613),
    surfaceContainerLow = NightSurface,
    surfaceContainer = NightSurfaceVariant,
    surfaceContainerHigh = NightSurfaceHigh,
    surfaceContainerHighest = NightOutline,
    outline = NightOutline,
    outlineVariant = Color(0xFF2D433B),
    error = Color(0xFFFF8989),
    onError = Color(0xFF5C0A0A),
)

val AppShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun MathSproutTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
