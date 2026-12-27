package com.callbackdev.chiaro.domain

import com.callbackdev.chiaro.domain.RadarReading.Effect
import com.callbackdev.chiaro.domain.model.HourlyForecast
import com.callbackdev.chiaro.domain.model.Nowcast
import com.callbackdev.chiaro.domain.model.QuarterHour
import com.callbackdev.chiaro.domain.model.WeatherCondition
import com.callbackdev.chiaro.domain.model.WeatherReport
import com.callbackdev.chiaro.domain.sample.sampleWeatherReport
import java.time.Duration
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/** The radar's word on whether it rains now (27 dic 2026): the rule as it was measured. */
class RadarNowTest {

    private val now: Instant = Instant.parse("2026-12-27T12:20:00Z")

    private fun report(code: WmoCode, tempC: Double = 9.0): WeatherReport = sampleWeatherReport().let {
        it.copy(current = it.current.copy(condition = WeatherCondition(code.code), tempC = tempC, cloudCoverPct = 90, cloudLayers = null))
    }

    private fun sight(near: Double, here: Double? = near, minutesAgo: Long = 10) =
        RadarSight(now.minus(Duration.ofMinutes(minutesAgo)), here, near)

    private fun after(report: WeatherReport, sight: RadarSight?) = RadarNow.apply(report, sight, now).current

    @Test
    fun `a rain the model did not have becomes the now, as hard as it is on the place`() {
        val heavyNearby = after(report(WmoCode.OVERCAST), sight(near = 12.0, here = 1.2))
        assertEquals(WmoCode.RAIN_SLIGHT.code, heavyNearby.condition.wmoCode)
        assertEquals(Effect.RAIN, heavyNearby.radar!!.effect)
        assertEquals(0.3, heavyNearby.precipitation.lastQuarterHourMm!!, 1e-9)
        assertEquals(WmoCode.RAIN_MODERATE.code, after(report(WmoCode.OVERCAST), sight(4.0)).condition.wmoCode)
        // Nothing on the square itself, half a millimetre beside it: it rains, and lightly.
        assertTrue(WmoCode.isPrecipitation(after(report(WmoCode.CLEAR), sight(0.5, here = null)).condition.wmoCode))
        assertTrue(WmoCode.of(after(report(WmoCode.OVERCAST, tempC = -1.0), sight(1.0)).condition.wmoCode)!!.isSnow)
    }

    @Test
    fun `under the bar nothing falls, and the sky is the cloud's`() {
        val dry = after(report(WmoCode.RAIN_MODERATE), sight(0.49))
        assertEquals(WmoCode.OVERCAST.code, dry.condition.wmoCode)
        assertEquals(Effect.DRY, dry.radar!!.effect)
        assertEquals(0.0, dry.precipitation.lastQuarterHourMm!!, 0.0)
    }

    @Test
    fun `where they agree the model keeps its word, and the image's hour is said`() {
        val rain = after(report(WmoCode.RAIN_HEAVY), sight(0.8))
        assertEquals(WmoCode.RAIN_HEAVY.code, rain.condition.wmoCode)
        assertEquals(Effect.AGREES, rain.radar!!.effect)
        assertEquals(now.minus(Duration.ofMinutes(10)), rain.radar!!.at)
        assertEquals(WmoCode.FOG.code, after(report(WmoCode.FOG), sight(0.0)).condition.wmoCode)
    }

    @Test
    fun `a danger of now is not taken away`() {
        listOf(WmoCode.THUNDERSTORM, WmoCode.FREEZING_RAIN_LIGHT, WmoCode.FREEZING_DRIZZLE_LIGHT).forEach {
            assertEquals(it.code, after(report(it), sight(0.0)).condition.wmoCode)
        }
    }

    @Test
    fun `no image, or an old one, is the model as it was`() {
        val report = report(WmoCode.OVERCAST)
        assertSame(report, RadarNow.apply(report, null, now))
        assertSame(report, RadarNow.apply(report, sight(5.0, minutesAgo = 26), now))
        assertNull(report.current.radar)
    }

    @Test
    fun `an absence is said with its reason, and never before a look`() {
        fun of(look: RadarLook?) = RadarNow.absence(look, now)
        assertNull(of(null))
        assertNull(of(RadarLook.Seen(sight(0.0))))
        assertEquals(RadarAbsence.UNAVAILABLE, of(RadarLook.Seen(sight(5.0, minutesAgo = 26))))
        assertEquals(RadarAbsence.UNAVAILABLE, of(RadarLook.NoAnswer))
        assertEquals(RadarAbsence.BLIND, of(RadarLook.Blind(now.minus(Duration.ofMinutes(10)))))
        assertEquals(RadarAbsence.UNAVAILABLE, of(RadarLook.Blind(now.minus(Duration.ofMinutes(26)))))
        assertEquals(RadarAbsence.PAUSED, of(RadarLook.Paused))
    }

    @Test
    fun `a look's word is the rain and its strength, and none when it is old`() {
        fun word(look: RadarLook?) = RadarNow.word(look, now)
        assertNull(word(null))
        assertNull(word(RadarLook.NoAnswer))
        assertNull(word(RadarLook.Seen(sight(3.0, minutesAgo = 26))))
        assertEquals(word(RadarLook.Seen(sight(0.0))), word(RadarLook.Seen(sight(0.4))))
        assertEquals(word(RadarLook.Seen(sight(1.0))), word(RadarLook.Seen(sight(2.0))))
        val words = listOf(0.0, 1.0, 4.0, 9.0).map { word(RadarLook.Seen(sight(it))) }
        assertEquals(4, words.toSet().size)
        assertFalse(WmoCode.isPrecipitation(words.first()!!))
    }

    @Test
    fun `with nothing asked, the newest image in hand answers`() {
        val old = RadarLook.Seen(sight(0.0, minutesAgo = 20))
        val new = RadarLook.Seen(sight(3.0, minutesAgo = 10))
        val blind = RadarLook.Blind(now.minus(Duration.ofMinutes(5)))
        assertEquals(new, RadarNow.newest(now, old, new))
        assertEquals(new, RadarNow.newest(now, new, old))
        assertEquals(blind, RadarNow.newest(now, new, blind))
        assertEquals(new, RadarNow.newest(now, RadarLook.Paused, new))
        assertNull(RadarNow.newest(now, null, RadarLook.NoAnswer, RadarLook.Paused, RadarLook.Seen(sight(3.0, minutesAgo = 26))))
        // One image twice: the page's own, which has the surroundings too, comes first.
        val whole = RadarLook.Seen(new.sight, RadarArea(new.sight.at, 5, FloatArray(25), 0.0, 0.0, -2.5, 2.5))
        assertSame(whole, RadarNow.newest(now, whole, new))
    }

    /** Dry quarters under a rain only the radar has are a forecast that missed it, not a rain about to stop. */
    @Test
    fun `the quarters do not say it is about to stop`() {
        val start = Instant.parse("2026-12-27T12:15:00Z")
        val hour = Instant.parse("2026-12-27T12:00:00Z")
        val base = report(WmoCode.OVERCAST).let { r ->
            r.copy(
                systemInfo = r.systemInfo.copy(lastSync = now),
                hourly = (0..3L).map { i ->
                    val at = hour.plus(Duration.ofHours(i))
                    HourlyForecast(LocalDateTime.ofInstant(at, ZoneOffset.UTC), at, 9.0, WeatherCondition(3), 70, cloudCoverPct = 90)
                },
                nowcast = Nowcast((0..8L).map { QuarterHour(start.plus(QuarterHour.LENGTH.multipliedBy(it)), 0.0, 0.0) })
            )
        }
        val reading = NowcastEngine.read(RadarNow.apply(base, sight(2.0), now), now)!!
        assertFalse(reading.endingNow)
        // The model's own wet block over dry quarters still is.
        val wet = base.copy(current = base.current.copy(condition = WeatherCondition(WmoCode.RAIN_SLIGHT.code)))
        assertTrue(NowcastEngine.read(RadarNow.apply(wet, sight(2.0), now), now)!!.endingNow)
    }
}
