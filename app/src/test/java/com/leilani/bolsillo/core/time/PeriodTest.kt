package com.leilani.bolsillo.core.time

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class PeriodTest {

    private fun d(y: Int, m: Int, day: Int) = LocalDate.of(y, m, day)

    @Test
    fun `la semana empieza en lunes y termina en domingo`() {
        val p = Period.of(PeriodType.WEEK, d(2026, 12, 11)) // viernes
        assertEquals(d(2026, 12, 7), p.start)
        assertEquals(DayOfWeek.MONDAY, p.start.dayOfWeek)
        assertEquals(d(2026, 12, 13), p.end)
        assertEquals(7, p.lengthInDays)
    }

    @Test
    fun `un domingo pertenece a la semana que empezo el lunes anterior`() {
        val p = Period.of(PeriodType.WEEK, d(2026, 12, 13))
        assertEquals(d(2026, 12, 7), p.start)
    }

    @Test
    fun `semana que cruza de año`() {
        val p = Period.of(PeriodType.WEEK, d(2027, 1, 1)) // viernes
        assertEquals(d(2026, 12, 28), p.start)
        assertEquals(d(2027, 1, 3), p.end)
        assertTrue(d(2026, 12, 31) in p)
        assertTrue(d(2027, 1, 3) in p)
        assertEquals(d(2027, 1, 4), p.next().start)
    }

    @Test
    fun `cambio de mes y meses de distinta longitud`() {
        val jan = Period.of(PeriodType.MONTH, d(2026, 1, 31))
        assertEquals(d(2026, 1, 1), jan.start)
        assertEquals(d(2026, 1, 31), jan.end)
        val feb = jan.next()
        assertEquals(d(2026, 2, 1), feb.start)
        assertEquals(d(2026, 2, 28), feb.end)
        assertEquals(jan, feb.previous())
        val dec = Period.of(PeriodType.MONTH, d(2026, 12, 15))
        assertEquals(d(2027, 1, 1), dec.next().start)
    }

    @Test
    fun `febrero en año bisiesto`() {
        val feb = Period.of(PeriodType.MONTH, d(2028, 2, 10))
        assertEquals(d(2028, 2, 29), feb.end)
        assertEquals(29, feb.lengthInDays)
        val year = Period.of(PeriodType.YEAR, d(2028, 6, 1))
        assertEquals(366, year.lengthInDays)
        assertEquals(365, year.next().lengthInDays)
    }

    @Test
    fun `dia anterior y siguiente cruzan de año`() {
        val p = Period.of(PeriodType.DAY, d(2027, 1, 1))
        assertEquals(d(2026, 12, 31), p.previous().start)
        assertEquals(d(2028, 3, 1), Period.of(PeriodType.DAY, d(2028, 2, 29)).next().start)
    }

    @Test
    fun `rango personalizado se mueve por su misma duracion`() {
        val p = Period.custom(d(2026, 12, 1), d(2026, 12, 10))
        assertEquals(10, p.lengthInDays)
        val prev = p.previous()
        assertEquals(d(2026, 11, 21), prev.start)
        assertEquals(d(2026, 11, 30), prev.end)
        assertEquals(p, prev.next())
    }

    @Test
    fun `contains respeta los bordes`() {
        val p = Period.of(PeriodType.MONTH, d(2026, 3, 1))
        assertTrue(d(2026, 3, 1) in p)
        assertTrue(d(2026, 3, 31) in p)
        assertFalse(d(2026, 2, 28) in p)
        assertFalse(d(2026, 4, 1) in p)
    }
}
