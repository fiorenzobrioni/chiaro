package com.callbackdev.chiaro.ui.sky

import com.callbackdev.chiaro.data.AppSettings
import com.callbackdev.chiaro.domain.model.City
import com.callbackdev.chiaro.domain.model.Coordinates
import com.callbackdev.chiaro.domain.model.HourlyForecast
import com.callbackdev.chiaro.domain.model.WeatherCondition
import com.callbackdev.chiaro.domain.sample.sampleWeatherReport
import com.callbackdev.chiaro.domain.sky.SkyJobCatalog
import com.callbackdev.chiaro.domain.sky.SkyVerdictKind
import com.callbackdev.chiaro.ui.today.TimelineKind
import com.callbackdev.chiaro.ui.today.TodayStateBuilder
import com.callbackdev.chiaro.ui.today.TodayUiState
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The screens in the minutes between midnight and a dusk that comes after it (23 dic 2026):
 * Paris, the night of 4 June 2027, a new moon, dark from a little before one. At five past
 * midnight «tonight» is still the evening of the 4th, and its dark has yet to begin.
 */
class NightAfterMidnightTest {

    private val zone = ZoneId.of("Europe/Paris")
    private val paris = City(
        id = 1L, name = "Paris", region = "Ile-de-France", country = "France",
        coordinates = Coordinates(48.8566, 2.3522), timezone = "Europe/Paris"
    )
    private val evening = LocalDate.of(2027, 6, 4)
    private val now: LocalDateTime = evening.plusDays(1).atTime(0, 5)
    private val at = now.atZone(zone).toInstant()

    /** Clear until the morning of the 5th, overcast from then on. */
    private fun report() = sampleWeatherReport().let { sample ->
        val from = now.toLocalDate().atStartOfDay()
        sample.copy(
            location = sample.location.copy(city = "Paris", coordinates = paris.coordinates, timezone = zone.id, localTime = now),
            hourly = (0L until 72L).map { h ->
                val time = from.plusHours(h)
                HourlyForecast(
                    time = time, at = time.atZone(zone).toInstant(), tempC = 15.0, condition = WeatherCondition(0),
                    precipChancePct = 0, cloudCoverPct = if (h < 6) 0 else 100
                )
            },
            daily = (0L until 3L).map { sample.daily.first().copy(date = now.toLocalDate().plusDays(it)) },
            systemInfo = sample.systemInfo.copy(lastSync = at.minusSeconds(300))
        )
    }

    @Test
    fun `tonight is the evening that has just gone, its dark still ahead`() {
        val tonight = SkyStateBuilder.build(paris, report(), emptyList(), AppSettings(), at).tonight
        assertEquals(evening, tonight.date)
        val night = tonight.night!!
        assertTrue(night.start.isAfter(at) && Duration.between(at, night.end) < Duration.ofHours(5))
        assertEquals(SkyVerdictKind.PASS, tonight.verdict?.kind)
    }

    @Test
    fun `at noon it is the evening to come`() {
        val noon = evening.plusDays(1).atTime(12, 0).atZone(zone).toInstant()
        val tonight = SkyStateBuilder.build(paris, report(), emptyList(), AppSettings(), noon).tonight
        assertEquals(evening.plusDays(1), tonight.date)
        assertTrue(tonight.night!!.start.isAfter(noon))
    }

    @Test
    fun `the dark window waited for is the one about to open`() {
        val next = SkyUpcoming.of(SkyJobCatalog.DarknessWindow, at, zone, paris.coordinates)
        assertFalse(next.inProgress)
        assertEquals(now.toLocalDate(), next.date)
        assertTrue(Duration.between(at, next.at!!.start) < Duration.ofHours(2))
    }

    @Test
    fun `the agenda judges the dark that begins now, not the next evening's`() {
        val content = TodayStateBuilder.build(paris, report(), at, 60, false, null) as TodayUiState.Content
        val dark = content.timeline.single { it.kind == TimelineKind.DARK }
        assertEquals(SkyVerdictKind.PASS, dark.verdict?.kind)
    }
}
