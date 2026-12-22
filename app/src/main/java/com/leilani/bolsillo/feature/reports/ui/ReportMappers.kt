package com.leilani.bolsillo.feature.reports.ui

import androidx.compose.ui.graphics.Color
import com.leilani.bolsillo.core.time.Period
import com.leilani.bolsillo.core.ui.DonutSlice
import com.leilani.bolsillo.feature.movements.domain.MovementDetail
import com.leilani.bolsillo.feature.reports.domain.MovementLine
import com.leilani.bolsillo.feature.reports.domain.PeriodTotalsCalculator

fun List<MovementDetail>.toLines(): List<MovementLine> =
    map { MovementLine(it.movement.date, it.movement.type, it.movement.amountCents, it.parentId) }

private const val MAX_SLICES = 6
private val OthersColor = com.leilani.bolsillo.core.designsystem.Silver

/** Rebanadas de la dona de egresos por categoría principal. */
fun expenseSlices(details: List<MovementDetail>, period: Period, othersLabel: String): List<DonutSlice> {
    val shares = PeriodTotalsCalculator.expensesByCategory(details.toLines(), period)
    val info = details.associateBy({ it.parentId }, { it.parentName to it.parentColor })
    val top = shares.take(MAX_SLICES - 1).map { s ->
        val (name, color) = info.getValue(s.parentCategoryId)
        DonutSlice(name, s.cents, s.fraction, Color(color))
    }
    val rest = shares.drop(MAX_SLICES - 1)
    return when {
        rest.isEmpty() -> top
        rest.size == 1 -> top + rest.map { s ->
            val (name, color) = info.getValue(s.parentCategoryId)
            DonutSlice(name, s.cents, s.fraction, Color(color))
        }
        else -> top + DonutSlice(othersLabel, rest.sumOf { it.cents }, rest.sumOf { it.fraction.toDouble() }.toFloat(), OthersColor)
    }
}
