package com.leilani.bolsillo.core.designsystem

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Paleta corporativa Executive Premium
val MidnightNavy = Color(0xFF101B2D)
val CorporateNavy = Color(0xFF243B55)
val MatteGold = Color(0xFFC5A46D)
val Silver = Color(0xFFAAB4C3)
val Background = Color(0xFFF5F7FA)
val Success = Color(0xFF239B75)
val Danger = Color(0xFFD9534F)
val White = Color(0xFFFFFFFF)

// Derivados para texto, fondos suaves y bordes (mismo tono, sin saturar)
val InkSecondary = Color(0xFF5B6676)
val NavySoft = Color(0xFFE7ECF3)
val GoldSoft = Color(0xFFF4EDE1)
val GoldText = Color(0xFF8A6D3B)
val SuccessText = Color(0xFF1C7D5F)
val SuccessSoft = Color(0xFFE3F3EC)
val DangerText = Color(0xFFB5403C)
val DangerSoft = Color(0xFFFBE9E8)
val Outline = Color(0xFFD3DAE4)
val OutlineSoft = Color(0xFFE6EAF0)

/** Colores semánticos propios (ingreso/egreso/acento) que Material 3 no cubre. */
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
    /** Acento dorado mate: detalles, indicadores activos, líneas finas. Nunca para texto largo. */
    val accent: Color,
    val accentText: Color,
    val accentSoft: Color,
    /** Tarjeta principal oscura (balance, saldo pendiente). */
    val darkCard: Color,
    val onDarkCard: Color,
    val onDarkCardSecondary: Color,
    /** Cifras positivas y negativas sobre la tarjeta oscura. */
    val onDarkPositive: Color,
    val onDarkNegative: Color,
    val textSecondary: Color,
    val divider: Color,
)

val LightBolsilloColors = BolsilloColors(
    income = Success, incomeText = SuccessText, incomeSoft = SuccessSoft,
    expense = Danger, expenseText = DangerText, expenseSoft = DangerSoft, expenseBar = Color(0xFFE48A87),
    info = CorporateNavy, infoSoft = NavySoft,
    accent = MatteGold, accentText = GoldText, accentSoft = GoldSoft,
    darkCard = MidnightNavy, onDarkCard = White, onDarkCardSecondary = Silver,
    onDarkPositive = Color(0xFF6CCFAA), onDarkNegative = Color(0xFFF09995),
    textSecondary = InkSecondary,
    divider = OutlineSoft,
)

val DarkBolsilloColors = BolsilloColors(
    income = Color(0xFF3FB98F), incomeText = Color(0xFF6CCFAA), incomeSoft = Color(0xFF143229),
    expense = Color(0xFFE5716D), expenseText = Color(0xFFF09995), expenseSoft = Color(0xFF3A1F22), expenseBar = Color(0xFFE5716D),
    info = Color(0xFF9DB3D1), infoSoft = Color(0xFF1C2A40),
    accent = Color(0xFFD2B47F), accentText = Color(0xFFD2B47F), accentSoft = Color(0xFF2E2819),
    darkCard = Color(0xFF1A2A42), onDarkCard = White, onDarkCardSecondary = Silver,
    onDarkPositive = Color(0xFF6CCFAA), onDarkNegative = Color(0xFFF09995),
    textSecondary = Color(0xFFA0AABA),
    divider = Color(0xFF243247),
)

val LocalBolsilloColors = staticCompositionLocalOf { LightBolsilloColors }
