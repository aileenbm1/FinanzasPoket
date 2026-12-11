package com.leilani.bolsillo.core.money

import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.abs

/**
 * El dinero siempre se maneja como Long en centavos.
 */
object Money {

    /** Formato es-MX: $1,234.50 ; negativos: -$1,234.50 */
    fun format(cents: Long, withSign: Boolean = false): String {
        val negative = cents < 0
        val absCents = if (cents == Long.MIN_VALUE) Long.MAX_VALUE else abs(cents)
        val pesos = absCents / 100
        val centavos = (absCents % 100).toInt()
        val grouped = groupThousands(pesos)
        val body = "$" + grouped + "." + centavos.toString().padStart(2, '0')
        return when {
            negative -> "-$body"
            withSign && cents > 0 -> "+$body"
            else -> body
        }
    }

    /** Formato corto sin centavos cuando son cero: $1,234 */
    fun formatShort(cents: Long): String {
        if (cents % 100 != 0L) return format(cents)
        val negative = cents < 0
        val body = "$" + groupThousands(abs(cents) / 100)
        return if (negative) "-$body" else body
    }

    private fun groupThousands(value: Long): String {
        val s = value.toString()
        val sb = StringBuilder()
        s.forEachIndexed { i, c ->
            if (i > 0 && (s.length - i) % 3 == 0) sb.append(',')
            sb.append(c)
        }
        return sb.toString()
    }

    /** Convierte un BigDecimal en pesos a centavos con redondeo HALF_EVEN. */
    fun toCents(pesos: BigDecimal): Long =
        pesos.setScale(2, RoundingMode.HALF_EVEN).movePointRight(2).longValueExact()

    fun toPesos(cents: Long): BigDecimal = BigDecimal.valueOf(cents, 2)
}
