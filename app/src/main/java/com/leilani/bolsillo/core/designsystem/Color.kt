package com.leilani.bolsillo.core.designsystem

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Paleta de la maqueta
val Background = Color(0xFFF3F5F4)
val Surface = Color(0xFFFFFFFF)
val Ink = Color(0xFF10201B)
val InkSecondary = Color(0xFF5A6B65)
val Green = Color(0xFF0E7C5A)
val GreenText = Color(0xFF0E6B4F)
val GreenSoft = Color(0xFFDDF3EA)
val Orange = Color(0xFFC2410C)
val OrangeText = Color(0xFFB23B0A)
val OrangeSoft = Color(0xFFFDE7DA)
val OrangeBar = Color(0xFFF08A4B)
val Blue = Color(0xFF1D4ED8)
val BlueSoft = Color(0xFFE6F0FB)

/** Colores semánticos propios (ingreso/egreso/info) que Material 3 no cubre. */
@Immutable
data class BolsilloColors(
    val income: Color,
    val incomeText: Color,
    val incomeSoft: Color,
    val expense: Color,
    val expenseText: Color,
    val expenseSoft: Color,
    val expenseBar: Color,
    val info: Color,
    val infoSoft: Color,
    val darkCard: Color,
    val onDarkCard: Color,
    val onDarkCardSecondary: Color,
    val textSecondary: Color,
)

val LightBolsilloColors = BolsilloColors(
    income = Green, incomeText = GreenText, incomeSoft = GreenSoft,
    expense = Orange, expenseText = OrangeText, expenseSoft = OrangeSoft, expenseBar = OrangeBar,
    info = Blue, infoSoft = BlueSoft,
    darkCard = Ink, onDarkCard = Color.White, onDarkCardSecondary = Color(0xFFA9B8B2),
    textSecondary = InkSecondary,
)

// Modo oscuro: preparado, pendiente de pulir.
val DarkBolsilloColors = BolsilloColors(
    income = Color(0xFF34C08E), incomeText = Color(0xFF6EDBB2), incomeSoft = Color(0xFF123A2D),
    expense = Color(0xFFF08A4B), expenseText = Color(0xFFF7A777), expenseSoft = Color(0xFF3D2417), expenseBar = OrangeBar,
    info = Color(0xFF7AA2F7), infoSoft = Color(0xFF1A2540),
    darkCard = Color(0xFF1C2C27), onDarkCard = Color.White, onDarkCardSecondary = Color(0xFFA9B8B2),
    textSecondary = Color(0xFFA3B3AD),
)

val LocalBolsilloColors = staticCompositionLocalOf { LightBolsilloColors }
