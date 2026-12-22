package com.leilani.bolsillo.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightScheme = lightColorScheme(
    primary = MidnightNavy,
    onPrimary = White,
    primaryContainer = NavySoft,
    onPrimaryContainer = MidnightNavy,
    secondary = CorporateNavy,
    onSecondary = White,
    secondaryContainer = NavySoft,
    onSecondaryContainer = MidnightNavy,
    tertiary = MatteGold,
    onTertiary = MidnightNavy,
    tertiaryContainer = GoldSoft,
    onTertiaryContainer = GoldText,
    error = Danger,
    onError = White,
    errorContainer = DangerSoft,
    onErrorContainer = DangerText,
    background = Background,
    onBackground = MidnightNavy,
    surface = White,
    onSurface = MidnightNavy,
    surfaceVariant = Color(0xFFEDF0F5),
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = White,
    surfaceContainerLow = White,
    surfaceContainer = White,
    surfaceContainerHigh = Color(0xFFF8F9FB),
    surfaceContainerHighest = Color(0xFFEDF0F5),
    outline = Outline,
    outlineVariant = OutlineSoft,
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFFD2B47F),
    onPrimary = MidnightNavy,
    primaryContainer = Color(0xFF2E2819),
    onPrimaryContainer = Color(0xFFEBD9B8),
    secondary = Silver,
    onSecondary = MidnightNavy,
    secondaryContainer = Color(0xFF243247),
    onSecondaryContainer = Color(0xFFE3E8F0),
    tertiary = Color(0xFFD2B47F),
    onTertiary = MidnightNavy,
    error = Color(0xFFE5716D),
    onError = MidnightNavy,
    errorContainer = Color(0xFF3A1F22),
    onErrorContainer = Color(0xFFF09995),
    background = Color(0xFF0B1322),
    onBackground = Color(0xFFE6EAF0),
    surface = Color(0xFF121C2D),
    onSurface = Color(0xFFE6EAF0),
    surfaceVariant = Color(0xFF1C2739),
    onSurfaceVariant = Color(0xFFA0AABA),
    surfaceContainerLowest = Color(0xFF121C2D),
    surfaceContainerLow = Color(0xFF121C2D),
    surfaceContainer = Color(0xFF121C2D),
    surfaceContainerHigh = Color(0xFF172234),
    surfaceContainerHighest = Color(0xFF1C2739),
    outline = Color(0xFF34435A),
    outlineVariant = Color(0xFF243247),
)

val BolsilloShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp),
)

@Composable
fun BolsilloTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalBolsilloColors provides if (darkTheme) DarkBolsilloColors else LightBolsilloColors) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkScheme else LightScheme,
            typography = BolsilloTypography,
            shapes = BolsilloShapes,
            content = content,
        )
    }
}

object BolsilloTheme {
    val colors: BolsilloColors
        @Composable @ReadOnlyComposable get() = LocalBolsilloColors.current
}
