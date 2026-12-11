package com.leilani.bolsillo.core.time

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

enum class PeriodType { DAY, WEEK, MONTH, YEAR, CUSTOM }

/**
 * Rango de fechas cerrado [start, end] en hora local de México.
 * Las semanas empiezan en lunes.
 */
data class Period(
    val type: PeriodType,
    val start: LocalDate,
    val end: LocalDate,
) {
    init {
        require(!end.isBefore(start)) { "end ($end) antes de start ($start)" }
    }

    val lengthInDays: Long get() = ChronoUnit.DAYS.between(start, end) + 1

    operator fun contains(date: LocalDate): Boolean = !date.isBefore(start) && !date.isAfter(end)

    fun days(): List<LocalDate> = (0 until lengthInDays).map { start.plusDays(it) }

    fun next(): Period = shift(1)

    fun previous(): Period = shift(-1)

    private fun shift(steps: Long): Period = when (type) {
        PeriodType.DAY -> of(type, start.plusDays(steps))
        PeriodType.WEEK -> of(type, start.plusWeeks(steps))
        PeriodType.MONTH -> of(type, start.plusMonths(steps))
        PeriodType.YEAR -> of(type, start.plusYears(steps))
        PeriodType.CUSTOM -> {
            val len = lengthInDays * steps
            custom(start.plusDays(len), end.plusDays(len))
        }
    }

    /** Cambia el tipo de periodo conservando una fecha ancla dentro del periodo actual. */
    fun withType(newType: PeriodType, anchor: LocalDate = start): Period =
        if (newType == PeriodType.CUSTOM) custom(start, end) else of(newType, anchor)

    companion object {
        val FIRST_DAY_OF_WEEK: DayOfWeek = DayOfWeek.MONDAY

        fun of(type: PeriodType, date: LocalDate): Period = when (type) {
            PeriodType.DAY -> Period(type, date, date)
            PeriodType.WEEK -> {
                val start = date.with(TemporalAdjusters.previousOrSame(FIRST_DAY_OF_WEEK))
                Period(type, start, start.plusDays(6))
            }
            PeriodType.MONTH -> Period(
                type,
                date.withDayOfMonth(1),
                date.with(TemporalAdjusters.lastDayOfMonth()),
            )
            PeriodType.YEAR -> Period(
                type,
                date.withDayOfYear(1),
                date.with(TemporalAdjusters.lastDayOfYear()),
            )
            PeriodType.CUSTOM -> Period(type, date, date)
        }

        fun custom(start: LocalDate, end: LocalDate): Period = Period(PeriodType.CUSTOM, start, end)
    }
}
