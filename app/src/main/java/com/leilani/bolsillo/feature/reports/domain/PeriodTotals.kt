package com.leilani.bolsillo.feature.reports.domain

import com.leilani.bolsillo.core.time.Period
import com.leilani.bolsillo.feature.movements.domain.MovementType
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth

/** Lo mínimo de un movimiento que necesitan los cálculos de reportes. */
data class MovementLine(
    val date: LocalDate,
    val type: MovementType,
    val amountCents: Long,
    val parentCategoryId: Long,
)

data class Totals(val incomeCents: Long = 0, val expenseCents: Long = 0) {
    val balanceCents: Long get() = incomeCents - expenseCents

    operator fun plus(line: MovementLine): Totals = when (line.type) {
        MovementType.INCOME -> copy(incomeCents = incomeCents + line.amountCents)
        MovementType.EXPENSE -> copy(expenseCents = expenseCents + line.amountCents)
    }

    companion object {
        val ZERO = Totals()
    }
}

data class CategoryShare(val parentCategoryId: Long, val cents: Long, val fraction: Float)

data class DayTotals(val date: LocalDate, val totals: Totals)

data class MonthTotals(val month: YearMonth, val totals: Totals)

/**
 * Cálculos de totales por periodo. Kotlin puro, sin Android.
 */
object PeriodTotalsCalculator {

    fun totals(lines: List<MovementLine>, period: Period): Totals =
        lines.asSequence().filter { it.date in period }.fold(Totals.ZERO) { acc, l -> acc + l }

    /**
     * % de cambio de [current] contra [previous]. Null si el anterior es 0 (no hay base).
     * Se redondea a un decimal con HALF_EVEN.
     */
    fun changePercent(current: Long, previous: Long): BigDecimal? {
        if (previous == 0L) return null
        return BigDecimal.valueOf(current - previous)
            .multiply(BigDecimal(100))
            .divide(BigDecimal.valueOf(kotlin.math.abs(previous)), 1, RoundingMode.HALF_EVEN)
    }

    /** Totales por cada día del periodo (incluye días sin movimientos). */
    fun byDay(lines: List<MovementLine>, period: Period): List<DayTotals> {
        val map = HashMap<LocalDate, Totals>()
        lines.forEach { if (it.date in period) map[it.date] = (map[it.date] ?: Totals.ZERO) + it }
        return period.days().map { DayTotals(it, map[it] ?: Totals.ZERO) }
    }

    /** Totales por día de la semana, de lunes a domingo. */
    fun byWeekday(lines: List<MovementLine>, period: Period): Map<DayOfWeek, Totals> {
        val result = linkedMapOf<DayOfWeek, Totals>()
        DayOfWeek.entries.forEach { result[it] = Totals.ZERO }
        lines.forEach { if (it.date in period) result[it.date.dayOfWeek] = result.getValue(it.date.dayOfWeek) + it }
        return result
    }

    /** Día con más gasto; null si no hubo egresos. En empate gana el primero. */
    fun topExpenseDay(lines: List<MovementLine>, period: Period): DayTotals? =
        byDay(lines, period)
            .filter { it.totals.expenseCents > 0 }
            .maxWithOrNull(compareBy<DayTotals> { it.totals.expenseCents }.thenByDescending { it.date })

    /** Totales de los 12 meses del año. */
    fun byMonth(lines: List<MovementLine>, year: Int): List<MonthTotals> {
        val map = HashMap<Month, Totals>()
        lines.forEach { if (it.date.year == year) map[it.date.month] = (map[it.date.month] ?: Totals.ZERO) + it }
        return Month.entries.map { MonthTotals(YearMonth.of(year, it), map[it] ?: Totals.ZERO) }
    }

    /**
     * Mejor y peor mes por balance, considerando solo meses con movimientos.
     * En empate gana el mes más temprano.
     */
    fun bestAndWorstMonth(months: List<MonthTotals>): Pair<MonthTotals, MonthTotals>? {
        val active = months.filter { it.totals != Totals.ZERO }
        if (active.isEmpty()) return null
        val best = active.maxWith(compareBy<MonthTotals> { it.totals.balanceCents }.thenByDescending { it.month })
        val worst = active.minWith(compareBy<MonthTotals> { it.totals.balanceCents }.thenBy { it.month })
        return best to worst
    }

    /** Egresos agrupados por categoría principal, de mayor a menor. */
    fun expensesByCategory(lines: List<MovementLine>, period: Period): List<CategoryShare> {
        val map = HashMap<Long, Long>()
        lines.forEach {
            if (it.type == MovementType.EXPENSE && it.date in period) {
                map[it.parentCategoryId] = (map[it.parentCategoryId] ?: 0L) + it.amountCents
            }
        }
        val total = map.values.sum()
        if (total == 0L) return emptyList()
        return map.entries
            .sortedWith(compareByDescending<Map.Entry<Long, Long>> { it.value }.thenBy { it.key })
            .map { CategoryShare(it.key, it.value, it.value.toFloat() / total) }
    }

    /**
     * Intensidad 0..4 del gasto de un día relativo al día de mayor gasto del periodo,
     * para colorear el calendario del mes.
     */
    fun intensityLevel(dayExpense: Long, maxExpense: Long): Int {
        if (dayExpense <= 0 || maxExpense <= 0) return 0
        val ratio = dayExpense.toDouble() / maxExpense
        return when {
            ratio <= 0.25 -> 1
            ratio <= 0.5 -> 2
            ratio <= 0.75 -> 3
            else -> 4
        }
    }
}
