package com.leilani.bolsillo.feature.reports.domain

import com.leilani.bolsillo.core.time.Period
import com.leilani.bolsillo.core.time.PeriodType
import com.leilani.bolsillo.feature.movements.domain.MovementType.EXPENSE
import com.leilani.bolsillo.feature.movements.domain.MovementType.INCOME
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.math.BigDecimal
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth

class PeriodTotalsCalculatorTest {

    private fun d(y: Int, m: Int, day: Int) = LocalDate.of(y, m, day)
    private fun inc(date: LocalDate, cents: Long, cat: Long = 100) = MovementLine(date, INCOME, cents, cat)
    private fun exp(date: LocalDate, cents: Long, cat: Long = 1) = MovementLine(date, EXPENSE, cents, cat)

    private val calc = PeriodTotalsCalculator

    @Test
    fun `totales del dia solo cuentan ese dia`() {
        val lines = listOf(inc(d(2026, 12, 11), 50_000), exp(d(2026, 12, 11), 12_345), exp(d(2026, 12, 10), 999))
        val t = calc.totals(lines, Period.of(PeriodType.DAY, d(2026, 12, 11)))
        assertEquals(50_000, t.incomeCents)
        assertEquals(12_345, t.expenseCents)
        assertEquals(37_655, t.balanceCents)
    }

    @Test
    fun `cambio de mes separa el 31 del 1`() {
        val lines = listOf(exp(d(2026, 1, 31), 100), exp(d(2026, 2, 1), 200), exp(d(2026, 2, 28), 300), exp(d(2026, 3, 1), 400))
        val feb = Period.of(PeriodType.MONTH, d(2026, 2, 14))
        assertEquals(500, calc.totals(lines, feb).expenseCents)
        assertEquals(100, calc.totals(lines, feb.previous()).expenseCents)
        assertEquals(400, calc.totals(lines, feb.next()).expenseCents)
    }

    @Test
    fun `semana que cruza de año suma ambos años`() {
        val lines = listOf(exp(d(2026, 12, 27), 1), exp(d(2026, 12, 28), 10), exp(d(2026, 12, 31), 20), exp(d(2027, 1, 3), 30), exp(d(2027, 1, 4), 1000))
        val week = Period.of(PeriodType.WEEK, d(2027, 1, 1))
        assertEquals(60, calc.totals(lines, week).expenseCents)
        val byWeekday = calc.byWeekday(lines, week)
        assertEquals(listOf(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY, DayOfWeek.SUNDAY), byWeekday.keys.toList())
        assertEquals(10, byWeekday.getValue(DayOfWeek.MONDAY).expenseCents)
        assertEquals(20, byWeekday.getValue(DayOfWeek.THURSDAY).expenseCents)
        assertEquals(30, byWeekday.getValue(DayOfWeek.SUNDAY).expenseCents)
        assertEquals(d(2027, 1, 3), calc.topExpenseDay(lines, week)!!.date)
    }

    @Test
    fun `año bisiesto incluye 29 de febrero`() {
        val lines = listOf(exp(d(2028, 2, 29), 777), inc(d(2028, 2, 29), 1000))
        val feb = Period.of(PeriodType.MONTH, d(2028, 2, 1))
        assertEquals(777, calc.totals(lines, feb).expenseCents)
        val days = calc.byDay(lines, feb)
        assertEquals(29, days.size)
        assertEquals(777, days.last().totals.expenseCents)
        val year = calc.byMonth(lines, 2028)
        assertEquals(12, year.size)
        assertEquals(223, year[1].totals.balanceCents)
    }

    @Test
    fun `porcentaje de cambio`() {
        assertEquals(BigDecimal("50.0"), calc.changePercent(15_000, 10_000))
        assertEquals(BigDecimal("-25.0"), calc.changePercent(7_500, 10_000))
        assertEquals(BigDecimal("33.3"), calc.changePercent(4, 3))
        assertNull(calc.changePercent(100, 0))
        // base negativa (balance): mejora de -100 a 50 es +150 %
        assertEquals(BigDecimal("150.0"), calc.changePercent(50, -100))
    }

    @Test
    fun `mejor y peor mes`() {
        val lines = listOf(inc(d(2026, 1, 5), 10_000), exp(d(2026, 3, 5), 5_000), inc(d(2026, 7, 1), 20_000), exp(d(2026, 7, 2), 1_000))
        val (best, worst) = calc.bestAndWorstMonth(calc.byMonth(lines, 2026))!!
        assertEquals(YearMonth.of(2026, Month.JULY), best.month)
        assertEquals(YearMonth.of(2026, Month.MARCH), worst.month)
        assertNull(calc.bestAndWorstMonth(calc.byMonth(emptyList(), 2026)))
    }

    @Test
    fun `egresos por categoria principal ordenados`() {
        val p = Period.of(PeriodType.MONTH, d(2026, 12, 1))
        val lines = listOf(exp(d(2026, 12, 1), 300, cat = 1), exp(d(2026, 12, 2), 100, cat = 2), exp(d(2026, 12, 3), 600, cat = 2), inc(d(2026, 12, 3), 9999), exp(d(2026, 11, 30), 5000, cat = 3))
        val shares = calc.expensesByCategory(lines, p)
        assertEquals(listOf(2L, 1L), shares.map { it.parentCategoryId })
        assertEquals(700, shares[0].cents)
        assertEquals(0.7f, shares[0].fraction, 0.0001f)
    }

    @Test
    fun `intensidad del calendario`() {
        assertEquals(0, calc.intensityLevel(0, 100))
        assertEquals(1, calc.intensityLevel(10, 100))
        assertEquals(2, calc.intensityLevel(50, 100))
        assertEquals(3, calc.intensityLevel(51, 100))
        assertEquals(4, calc.intensityLevel(100, 100))
    }
}
