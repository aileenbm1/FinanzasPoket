package com.leilani.bolsillo.core.money

import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

class MoneyTest {
    @Test
    fun `formato es-MX`() {
        assertEquals("$0.00", Money.format(0))
        assertEquals("$0.05", Money.format(5))
        assertEquals("$1,234.50", Money.format(123_450))
        assertEquals("$1,000,000.00", Money.format(100_000_000))
        assertEquals("-$999.99", Money.format(-99_999))
        assertEquals("+$10.00", Money.format(1_000, withSign = true))
        assertEquals("$1,234", Money.formatShort(123_400))
        assertEquals("$12.30", Money.formatShort(1_230))
    }

    @Test
    fun `toCents redondea HALF_EVEN`() {
        assertEquals(1_000L, Money.toCents(BigDecimal("10.005")))
        assertEquals(1_002L, Money.toCents(BigDecimal("10.015")))
        assertEquals(1_001L, Money.toCents(BigDecimal("10.0051")))
    }
}

class AmountInputTest {
    private fun type(s: String) = s.fold(AmountInput()) { acc, c -> acc.press(c) }

    @Test
    fun `teclea montos y convierte a centavos`() {
        assertEquals(123_450L, type("1234.5").cents)
        assertEquals(123_455L, type("1234.55").cents)
        assertEquals(123_455L, type("1234.559").cents)
        assertEquals(50L, type(".5").cents)
        assertEquals("0.5", type(".5").text)
        assertEquals("7", type("07").text)
        assertEquals("1.2", type("1..2").text)
        assertEquals(0L, AmountInput().cents)
    }

    @Test
    fun `muestra con separadores`() {
        assertEquals("$1,234.5", type("1234.5").display)
        assertEquals("$0", AmountInput().display)
        assertEquals("$12", type("12").display)
    }

    @Test
    fun `borrar y limite de digitos`() {
        assertEquals("12", type("123").backspace().text)
        assertEquals(10, type("12345678901234").text.length)
    }

    @Test
    fun `desde centavos ida y vuelta`() {
        listOf(1L, 10L, 99L, 100L, 123_450L, 123_455L).forEach {
            assertEquals(it, AmountInput.fromCents(it).cents)
        }
        assertEquals("1234.5", AmountInput.fromCents(123_450).text)
    }
}
