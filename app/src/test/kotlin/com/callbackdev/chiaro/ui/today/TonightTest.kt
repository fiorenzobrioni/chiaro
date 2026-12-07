package com.callbackdev.chiaro.ui.today

import com.callbackdev.chiaro.domain.model.Coordinates
import com.callbackdev.chiaro.domain.model.DailyForecast
import com.callbackdev.chiaro.domain.model.HourlyForecast
import com.callbackdev.chiaro.domain.model.WeatherCondition
import com.callbackdev.chiaro.domain.model.WeatherReport
import com.callbackdev.chiaro.domain.sample.sampleWeatherReport
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * The hero's evening line (7 dic 2026): from sunset to midnight, the night's low to the hour
 * after tomorrow's sunrise and tomorrow's high, and the day's line wherever there is no evening.
 */
class TonightTest {

    private val zone = ZoneId.of("Europe/Rome")
    private val milan = Coordinates(45.4642, 9.19)
    private val today = LocalDate.of(2026, 12, 7)

    private fun instant(at: LocalDateTime): Instant = at.atZone(zone).toInstant()

    /** The hours from [from] on, each with [temp] of its time, and three days of forecast. */
    private fun report(from: LocalDateTime, to: LocalDateTime, temp: (LocalDateTime) -> Double): WeatherReport {
        val hours = generateSequence(from) { it.plusHours(1) }.takeWhile { !it.isAfter(to) }.map { t ->
            HourlyForecast(time = t, at = instant(t), tempC = temp(t), condition = WeatherCondition(0), precipChancePct = 0, cloudCoverPct = 10)
        }.toList()
        val days = (0L..2L).map { i -> DailyForecast(today.plusDays(i), 10.0 + i, 0.0 + i, WeatherCondition(0), 0, 5) }
        return sampleWeatherReport().copy(hourly = hours, daily = days)
    }

    /** A clear night down to 1° at 7:00, 2° at 8:00, and a cold front at 11:00 the night's low must not take. */
    private fun night(t: LocalDateTime): Double = when {
        t.toLocalDate() == today -> 6.0
        t.hour == 7 -> 1.0
        t.hour == 8 -> 2.0
        t.hour == 11 -> -5.0
        else -> 4.0
    }

    @Test
    fun `before sunset the hero says the day`() {
        val at = today.atTime(15, 0)
        assertNull(Tonight.of(report(at, today.plusDays(1).atTime(12, 0), ::night), instant(at.plusMinutes(30)), zone, milan))
    }

    @Test
    fun `after sunset, the night's low to the hour after the dawn and tomorrow's high`() {
        val at = today.atTime(18, 0)
        val range = Tonight.of(report(at, today.plusDays(1).atTime(12, 0), ::night), instant(at.plusMinutes(10)), zone, milan)
        // Milan's sunrise on 8 Dec is about 7:53: the hours up to 8:00 are the night's, 11:00 is not.
        assertEquals(Tonight.Range(lowC = 1.0, tomorrowHighC = 11.0), range)
    }

    @Test
    fun `a report that stops before the dawn has no night's low`() {
        val at = today.atTime(18, 0)
        assertNull(Tonight.of(report(at, today.plusDays(1).atTime(2, 0), ::night), instant(at), zone, milan))
    }

    @Test
    fun `after midnight the day that has just begun has its own line`() {
        val at = today.plusDays(1).atTime(0, 0)
        assertNull(Tonight.of(report(at, today.plusDays(1).atTime(12, 0), ::night), instant(at.plusMinutes(30)), zone, milan))
    }

    @Test
    fun `where the sun does not set there is no evening`() {
        // Tromsø in the polar night: no sunset on 7 Dec.
        val tromso = Coordinates(69.6496, 18.956)
        val oslo = ZoneId.of("Europe/Oslo")
        val at = today.atTime(20, 0)
        val r = report(at, today.plusDays(1).atTime(12, 0), ::night).let { rep ->
            rep.copy(hourly = rep.hourly.map { it.copy(at = it.time.atZone(oslo).toInstant()) })
        }
        assertNull(Tonight.of(r, at.atZone(oslo).toInstant(), oslo, tromso))
    }
}
