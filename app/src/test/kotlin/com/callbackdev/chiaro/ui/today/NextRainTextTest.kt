package com.callbackdev.chiaro.ui.today

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.domain.NowcastEngine
import com.callbackdev.chiaro.domain.NowcastEngine.Intensity
import com.callbackdev.chiaro.domain.WmoCode
import com.callbackdev.chiaro.domain.model.HourlyForecast
import com.callbackdev.chiaro.domain.model.Nowcast
import com.callbackdev.chiaro.domain.model.QuarterHour
import com.callbackdev.chiaro.domain.model.WeatherCondition
import com.callbackdev.chiaro.domain.sample.sampleWeatherReport
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The next two hours in words (17 ott 2026): the sentence at the top of Today where the
 * quarters are read, and its place on the ladder.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "it")
class NextRainTextTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val zone = ZoneId.of("Europe/Rome")
    private val fmt = DateTimeFormatter.ofPattern("HH:mm")
    private val base = sampleWeatherReport()

    private fun at(hour: Int, minute: Int = 0): Instant =
        LocalDateTime.of(2026, 10, 17, hour, minute).atZone(zone).toInstant()

    private fun row(hour: Int, code: Int = WmoCode.OVERCAST.code) = HourlyForecast(
        time = LocalDateTime.of(2026, 10, 17, hour, 0),
        at = at(hour),
        tempC = 12.0,
        condition = WeatherCondition(code),
        precipChancePct = 70,
        cloudCoverPct = 90
    )

    /** Quarters from 14:00, fetched at 14:05, read at 14:07. */
    private fun reading(vararg mm: Double, currentCode: Int = WmoCode.OVERCAST.code): NowcastEngine.Reading? {
        val report = base.copy(
            current = base.current.copy(condition = WeatherCondition(currentCode)),
            hourly = (14..19).map { row(it) },
            systemInfo = base.systemInfo.copy(lastSync = at(14, 5)),
            nowcast = Nowcast(mm.mapIndexed { i, v -> QuarterHour(at(14).plusSeconds(900L * i), v, 0.0) })
        )
        return NowcastEngine.read(report, at(14, 7))
    }

    private fun say(reading: NowcastEngine.Reading?, currentCode: Int = WmoCode.OVERCAST.code): String? =
        HeadlineEngine.nextRain(reading, zone, currentCode)?.let { HeadlineText.nextRain(context, it) { t -> t.format(fmt) } }

    private fun dry(n: Int) = DoubleArray(n) { 0.0 }

    @Test
    fun `rain on the way within the hour is a possibility, with no minutes and no length`() {
        // Starts 14:30, 23 minutes from 14:07, stops 15:00. Measured (13 dic 2026): the quarter
        // is right within fifteen minutes less than one time in two, within the hour two in three.
        assertEquals("Possibile pioggia debole entro un'ora", say(reading(0.0, 0.0, 0.2, 0.2, *dry(12))))
        assertEquals("Possibile pioggia moderata entro un'ora", say(reading(0.0, 0.0, 0.8, 0.8, 0.8, 0.8, *dry(10))))
    }

    /** 26 dic 2026: a rain the quarters see stopping, and the umbrella's next hour past them. */
    @Test
    fun `a stop with rain again later says when it comes back`() {
        val stop = Headline.NextRain(
            falling = Headline.Falling.RAIN, intensity = NowcastEngine.Intensity.LIGHT, wetNow = true,
            change = LocalDateTime.of(2026, 10, 17, 14, 30), changeInMinutes = 23, then = null, thenInMinutes = null,
            until = LocalDateTime.of(2026, 10, 17, 16, 0)
        )
        fun hours(vararg wet: Int) = base.copy(hourly = (14..23).map { row(it, if (it in wet) WmoCode.RAIN_SLIGHT.code else 3) })
        val now = LocalDateTime.of(2026, 10, 17, 14, 7)
        val again = HeadlineEngine.headline(hours(14, 18, 19), now, nextRain = stop) as Headline.NextRain
        assertEquals(LocalDateTime.of(2026, 10, 17, 18, 0), again.returnsAt)
        assertEquals(
            "La pioggia potrebbe smettere entro un'ora, poi riprendere verso le 18:00",
            HeadlineText.nextRain(context, again) { it.format(fmt) }
        )
        assertNull((HeadlineEngine.headline(hours(14), now, nextRain = stop) as Headline.NextRain).returnsAt)
    }

    @Test
    fun `a start under ten minutes away is within the hour too`() {
        // 14:15 is eight minutes from 14:07: «a momenti» was right within a quarter 59% of the time.
        assertEquals("Possibile pioggia forte entro un'ora", say(reading(0.0, 2.5, *dry(14))))
    }

    @Test
    fun `a start that would outlast the window says no length either`() {
        assertEquals(
            "Possibile pioggia debole entro un'ora",
            say(reading(0.0, 0.0, 0.2, *DoubleArray(13) { 0.2 }))
        )
    }

    @Test
    fun `a start an hour away or more is said by the clock's nearest hour`() {
        // 15:15, 68 minutes from 14:07: «verso le 15:00», not the quarter's 15:15.
        assertEquals(
            "Possibile pioggia debole verso le 15:00",
            say(reading(0.0, 0.0, 0.0, 0.0, 0.0, 0.2, 0.2, 0.2, *DoubleArray(8) { 0.2 }))
        )
    }

    @Test
    fun `wet now, a stop is a possibility, and the return has no time`() {
        val code = WmoCode.RAIN_SLIGHT.code
        assertEquals(
            "La pioggia potrebbe smettere entro un'ora, poi riprendere",
            say(reading(0.3, 0.3, 0.0, 0.0, 0.0, 0.3, *dry(10), currentCode = code), code)
        )
        assertEquals(
            "La pioggia potrebbe smettere verso le 16:00",
            say(reading(*DoubleArray(6) { 0.3 }, *dry(10), currentCode = code), code)
        )
    }

    @Test
    fun `the nearest hour of a quarter`() {
        val day = LocalDateTime.of(2026, 10, 17, 15, 0)
        assertEquals(day, HeadlineText.nearestHour(day))
        assertEquals(day, HeadlineText.nearestHour(day.plusMinutes(15)))
        assertEquals(day.plusHours(1), HeadlineText.nearestHour(day.plusMinutes(30)))
        assertEquals(day.plusHours(1), HeadlineText.nearestHour(day.plusMinutes(45)))
    }

    @Test
    fun `under a dry hero the rain in the quarter we are in is starting, not stopping`() {
        // Cavenago di Brianza, 17 Nov 2026, 12:32: «Coperto» above, and below it «La pioggia
        // smette tra circa 30 minuti». The hero says whether it rains now; the quarters, next.
        assertEquals("Possibile pioggia debole entro un'ora", say(reading(0.3, 0.3, *dry(14))))
    }

    @Test
    fun `wet throughout, it holds at least to the window's end`() {
        val code = WmoCode.RAIN_SLIGHT.code
        assertEquals(
            "Pioggia moderata almeno fino alle 16:00",
            say(reading(*DoubleArray(16) { 0.8 }, currentCode = code), code)
        )
    }

    @Test
    fun `the rain the hero shows over a dry window is about to stop`() {
        val code = WmoCode.RAIN_SLIGHT.code
        assertEquals("La pioggia potrebbe smettere entro un'ora", say(reading(*dry(16), currentCode = code), code))
    }

    @Test
    fun `snow has its own words`() {
        val headline = Headline.NextRain(
            falling = Headline.Falling.SNOW,
            intensity = Intensity.MODERATE,
            wetNow = false,
            change = LocalDateTime.of(2026, 10, 17, 14, 30),
            changeInMinutes = 23,
            then = null,
            thenInMinutes = null,
            until = LocalDateTime.of(2026, 10, 17, 16, 0)
        )
        assertEquals(
            "Possibile neve moderata entro un'ora",
            HeadlineText.nextRain(context, headline) { it.format(fmt) }
        )
    }

    @Test
    fun `a dry window under a dry sky has no sentence`() {
        assertNull(say(reading(*dry(16))))
    }

    @Test
    @Config(qualifiers = "en")
    fun `in English`() {
        assertEquals("Light rain possible within the hour", say(reading(0.0, 0.0, 0.2, 0.2, *dry(12))))
        val code = WmoCode.RAIN_SLIGHT.code
        assertEquals(
            "The rain may stop within the hour, then start again",
            say(reading(0.3, 0.3, 0.0, 0.0, 0.0, 0.3, *dry(10), currentCode = code), code)
        )
        assertEquals(
            "Light rain possible around 15:00",
            say(reading(0.0, 0.0, 0.0, 0.0, 0.0, 0.2, 0.2, 0.2, *DoubleArray(8) { 0.2 }))
        )
    }

    @Test
    fun `on the ladder it comes after a severe hour and before the hourly umbrella`() {
        val report = base.copy(hourly = (14..19).map { row(it, if (it == 15) WmoCode.THUNDERSTORM.code else WmoCode.RAIN_MODERATE.code) })
        val next = HeadlineEngine.nextRain(reading(0.0, 0.0, 0.2, 0.2, *dry(12)), zone, WmoCode.OVERCAST.code)!!
        val now = LocalDateTime.of(2026, 10, 17, 14, 7)
        assertTrue(HeadlineEngine.headline(report, now, nextRain = next) is Headline.Severe)
        val calm = base.copy(hourly = (14..19).map { row(it, WmoCode.RAIN_MODERATE.code) })
        assertEquals(next, HeadlineEngine.headline(calm, now, nextRain = next))
        // Without a reading — the widgets — the hourly ladder answers as before.
        assertTrue(HeadlineEngine.headline(calm, now) is Headline.WetSoon)
    }
}
