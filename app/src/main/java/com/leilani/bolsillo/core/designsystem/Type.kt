package com.leilani.bolsillo.core.designsystem

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.leilani.bolsillo.R

private fun variable(res: Int, weight: FontWeight) = Font(
    resId = res,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)

/** Encabezados (Executive Premium). */
val Manrope = FontFamily(
    variable(R.font.manrope, FontWeight.Normal),
    variable(R.font.manrope, FontWeight.Medium),
    variable(R.font.manrope, FontWeight.SemiBold),
    variable(R.font.manrope, FontWeight.Bold),
    variable(R.font.manrope, FontWeight.ExtraBold),
)

/** Contenido. */
val Inter = FontFamily(
    variable(R.font.inter, FontWeight.Normal),
    variable(R.font.inter, FontWeight.Medium),
    variable(R.font.inter, FontWeight.SemiBold),
    variable(R.font.inter, FontWeight.Bold),
)

/** Números tabulares: todas las cifras miden lo mismo y las columnas de montos quedan alineadas. */
const val TABULAR_NUMBERS = "tnum"

private val base = Typography()

private fun TextStyle.heading(weight: FontWeight) = copy(fontFamily = Manrope, fontWeight = weight)
private fun TextStyle.body(weight: FontWeight? = null) =
    copy(fontFamily = Inter, fontWeight = weight ?: fontWeight, fontFeatureSettings = TABULAR_NUMBERS)

val BolsilloTypography = Typography(
    displayLarge = base.displayLarge.heading(FontWeight.Bold),
    displayMedium = base.displayMedium.heading(FontWeight.Bold),
    displaySmall = base.displaySmall.heading(FontWeight.Bold),
    headlineLarge = base.headlineLarge.heading(FontWeight.Bold),
    headlineMedium = base.headlineMedium.heading(FontWeight.Bold),
    headlineSmall = base.headlineSmall.heading(FontWeight.SemiBold),
    titleLarge = base.titleLarge.heading(FontWeight.SemiBold).copy(fontFeatureSettings = TABULAR_NUMBERS),
    titleMedium = base.titleMedium.body(FontWeight.SemiBold),
    titleSmall = base.titleSmall.body(FontWeight.SemiBold),
    bodyLarge = base.bodyLarge.body(),
    bodyMedium = base.bodyMedium.body(),
    bodySmall = base.bodySmall.body(),
    labelLarge = base.labelLarge.body(FontWeight.SemiBold),
    labelMedium = base.labelMedium.body(FontWeight.Medium),
    labelSmall = base.labelSmall.body(FontWeight.Medium).copy(letterSpacing = 0.6.sp),
)

/** Estilo para montos grandes (balance, teclado), con números tabulares. */
val AmountStyle = TextStyle(
    fontFamily = Manrope,
    fontWeight = FontWeight.Bold,
    fontSize = 36.sp,
    letterSpacing = (-0.5).sp,
    fontFeatureSettings = TABULAR_NUMBERS,
)

/** Etiqueta pequeña en mayúsculas para encabezados de sección y descriptores (ej. FINANCIAL MANAGEMENT). */
val OverlineStyle = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.SemiBold,
    fontSize = 11.sp,
    letterSpacing = 1.6.sp,
)
