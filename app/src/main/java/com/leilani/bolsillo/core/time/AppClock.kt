package com.leilani.bolsillo.core.time

import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

val MEXICO_CITY: ZoneId = ZoneId.of("America/Mexico_City")

/** Reloj de la app, siempre en la zona America/Mexico_City. Inyectable para pruebas. */
class AppClock(private val clock: Clock = Clock.system(MEXICO_CITY)) {
    fun today(): LocalDate = LocalDate.now(clock.withZone(MEXICO_CITY))
    fun now(): LocalDateTime = LocalDateTime.now(clock.withZone(MEXICO_CITY))
    fun millis(): Long = clock.millis()
}
