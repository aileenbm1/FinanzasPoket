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
    primary = Green,
    onPrimary = Color.White,
    primaryContainer = GreenSoft,
    onPrimaryContainer = GreenText,
    secondary = Ink,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE4EAE7),
    onSecondaryContainer = Ink,
    tertiary = Blue,
    tertiaryContainer = BlueSoft,
    error = Orange,
    errorContainer = OrangeSoft,
    onErrorContainer = OrangeText,
    background = Background,
    onBackground = Ink,
    surface = Surface,
    onSurface = Ink,
    surfaceVariant = Color(0xFFE9EEEC),
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = Surface,
    surfaceContainerLow = Surface,
    surfaceContainer = Surface,
    surfaceContainerHigh = Color(0xFFF7F9F8),
    surfaceContainerHighest = Color(0xFFE9EEEC),
    outline = Color(0xFFC9D3CF),
    outlineVariant = Color(0xFFE1E7E4),
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFF34C08E),
    onPrimary = Color(0xFF00382A),
    primaryContainer = Color(0xFF123A2D),
    onPrimaryContainer = Color(0xFF9EF0CF),
    secondary = Color(0xFFDCE5E1),
    onSecondary = Ink,
    tertiary = Color(0xFF7AA2F7),
    error = Color(0xFFF08A4B),
    background = Color(0xFF0D1714),
    onBackground = Color(0xFFE6EEEA),
    surface = Color(0xFF16221E),
    onSurface = Color(0xFFE6EEEA),
    surfaceVariant = Color(0xFF22302B),
    onSurfaceVariant = Color(0xFFA3B3AD),
    surfaceContainerLowest = Color(0xFF16221E),
    surfaceContainerLow = Color(0xFF16221E),
    surfaceContainer = Color(0xFF16221E),
    surfaceContainerHigh = Color(0xFF1C2A25),
    surfaceContainerHighest = Color(0xFF22302B),
    outline = Color(0xFF3B4A45),
    outlineVariant = Color(0xFF2A3833),
)

val BolsilloShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(22.dp),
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
