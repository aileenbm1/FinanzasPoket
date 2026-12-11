package com.leilani.bolsillo.core.time

import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

val LOCALE_MX: Locale = Locale.forLanguageTag("es-MX")

/** Textos de fechas en español de México. */
object DateTexts {
    private val dayMonth = DateTimeFormatter.ofPattern("d MMM", LOCALE_MX)
    private val dayMonthYear = DateTimeFormatter.ofPattern("d MMM yyyy", LOCALE_MX)
    private val weekdayDayMonth = DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", LOCALE_MX)
    private val time = DateTimeFormatter.ofPattern("HH:mm", LOCALE_MX)

    fun capitalize(s: String) = s.replaceFirstChar { it.titlecase(LOCALE_MX) }

    private fun clean(s: String) = s.replace(".", "")

    fun dayMonth(date: LocalDate): String = clean(dayMonth.format(date))
    fun dayMonthYear(date: LocalDate): String = clean(dayMonthYear.format(date))
    fun weekdayLong(date: LocalDate): String = capitalize(weekdayDayMonth.format(date))
    fun time(t: LocalTime): String = time.format(t)
    fun monthName(ym: YearMonth): String = capitalize(ym.month.getDisplayName(TextStyle.FULL, LOCALE_MX))
    fun monthShort(ym: YearMonth): String = capitalize(clean(ym.month.getDisplayName(TextStyle.SHORT, LOCALE_MX)))
    fun weekdayShort(date: LocalDate): String = capitalize(clean(date.dayOfWeek.getDisplayName(TextStyle.SHORT, LOCALE_MX)))
    fun weekdayInitial(dayIndex: Int): String = listOf("L", "M", "M", "J", "V", "S", "D")[dayIndex]

    /** Título del periodo, sin "Hoy"/"Ayer" (eso lo resuelve la UI con strings.xml). */
    fun periodTitle(period: Period): String = when (period.type) {
        PeriodType.DAY -> weekdayLong(period.start)
        PeriodType.WEEK, PeriodType.CUSTOM ->
            if (period.start.year == period.end.year) {
                "${dayMonth(period.start)} – ${dayMonthYear(period.end)}"
            } else {
                "${dayMonthYear(period.start)} – ${dayMonthYear(period.end)}"
            }
        PeriodType.MONTH -> "${monthName(YearMonth.from(period.start))} ${period.start.year}"
        PeriodType.YEAR -> period.start.year.toString()
    }
}
