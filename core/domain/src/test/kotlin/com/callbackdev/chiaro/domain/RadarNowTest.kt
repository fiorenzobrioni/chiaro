package com.callbackdev.chiaro.domain

import com.callbackdev.chiaro.domain.RadarReading.Effect
import com.callbackdev.chiaro.domain.model.Coordinates
import com.callbackdev.chiaro.domain.model.City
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

    /** [report] in an hour its own model gives [ownMm] and the witnesses [others]. */
    private fun voted(code: WmoCode, ownMm: Double?, vararg others: Double, tempC: Double = 5.0) = report(code, tempC).let { r ->
        val at = Instant.parse("2026-12-27T12:00:00Z")
        r.copy(
            hourly = listOf(
                HourlyForecast(
                    LocalDateTime.ofInstant(at, ZoneOffset.UTC), at, tempC, WeatherCondition(code.code), 33, cloudCoverPct = 99,
                    precipMm = ownMm, witnessRainMm = others.toList()
                )
            )
        )
    }

    /** Cavenago di Brianza, 31 Dec 2026, 09:42: fog on the page, 0.39 mm/h on the radar, a drizzle outside, rain in four models of five. */
    @Test
    fun `under the bar a faint radar is a drizzle where half of the models have rain`() {
        val drizzle = after(voted(WmoCode.FOG, 0.0, 0.2, 0.4, 0.1, 0.1), sight(0.39))
        assertEquals(WmoCode.DRIZZLE_LIGHT.code, drizzle.condition.wmoCode)
        assertEquals(Effect.RAIN, drizzle.radar!!.effect)
        assertTrue(drizzle.rainMissed)
        // Half is enough, less is not.
        assertEquals(WmoCode.DRIZZLE_LIGHT.code, after(voted(WmoCode.FOG, 0.1, 0.1, 0.0, 0.0), sight(0.1)).condition.wmoCode)
        assertEquals(WmoCode.FOG.code, after(voted(WmoCode.FOG, 0.0, 0.1, 0.1, 0.0, 0.0), sight(0.39)).condition.wmoCode)
        // Under a tenth the radar is dry whatever the models say, and one model alone is no vote.
        assertEquals(WmoCode.FOG.code, after(voted(WmoCode.FOG, 0.3, 0.2, 0.4, 0.1, 0.1), sight(0.09)).condition.wmoCode)
        assertEquals(WmoCode.OVERCAST.code, after(voted(WmoCode.DRIZZLE_LIGHT, 0.3), sight(0.39)).condition.wmoCode)
    }

    /** Segrate, 1 Jan 2027, 18:10: 1.12 mm/h on the radar, a tenth in IFS and nothing in the other five, and a dry street. */
    @Test
    fun `a light rain on the radar needs two of the models`() {
        val dry = voted(WmoCode.OVERCAST, 0.0, 0.1, 0.0, 0.0, 0.0, 0.0)
        val top = after(dry, sight(1.12))
        assertEquals(WmoCode.OVERCAST.code, top.condition.wmoCode)
        assertEquals(Effect.AGREES, top.radar!!.effect)
        assertEquals(WmoCode.OVERCAST.code, hour(dry, sight(1.12)).condition.wmoCode)
        // The place's own model is one of them, and alone it is not enough either.
        assertEquals(Effect.DRY, after(voted(WmoCode.RAIN_SLIGHT, 0.8, 0.0, 0.0, 0.0, 0.0, 0.0), sight(1.12)).radar!!.effect)
        assertEquals(WmoCode.RAIN_SLIGHT.code, after(voted(WmoCode.OVERCAST, 0.0, 0.1, 0.1, 0.0, 0.0, 0.0), sight(1.12)).condition.wmoCode)
        // Where the app's light rain ends the radar is enough, and so it is with too few models to ask.
        assertEquals(WmoCode.RAIN_MODERATE.code, after(dry, sight(2.5)).condition.wmoCode)
        assertEquals(WmoCode.OVERCAST.code, after(dry, sight(2.49)).condition.wmoCode)
        assertEquals(WmoCode.RAIN_SLIGHT.code, after(voted(WmoCode.OVERCAST, 0.0, 0.0), sight(1.12)).condition.wmoCode)
        // A danger is not taken away.
        assertEquals(WmoCode.THUNDERSTORM.code, after(voted(WmoCode.THUNDERSTORM, 1.0, 0.0, 0.0), sight(1.12)).condition.wmoCode)
    }

    @Test
    fun `with no radar more than half of the models decide, and nobody has seen it`() {
        val rain = after(voted(WmoCode.FOG, 0.0, 0.2, 1.2, 3.0, 0.0), null)
        assertEquals("the middle one of those that have rain", WmoCode.RAIN_SLIGHT.code, rain.condition.wmoCode)
        assertEquals(Effect.RAIN, rain.votedRain)
        assertNull(rain.radar)
        assertTrue(rain.rainMissed)
        assertTrue(WmoCode.of(after(voted(WmoCode.OVERCAST, 0.0, 0.4, 0.4, tempC = -1.0), null).condition.wmoCode)!!.isSnow)
        // One model's rain that the others do not have is not falling.
        val dry = after(voted(WmoCode.RAIN_SLIGHT, 0.8, 0.0, 0.0, 0.0, 0.1), null)
        assertEquals(WmoCode.OVERCAST.code, dry.condition.wmoCode)
        assertEquals(Effect.DRY, dry.votedRain)
        assertFalse(dry.rainMissed)
        // An old image is no radar.
        assertEquals(Effect.RAIN, after(voted(WmoCode.FOG, 0.0, 0.2, 0.4), sight(0.0, minutesAgo = 26)).votedRain)
        // Half is not enough where nothing has seen it: three of six, or the two of three witnesses the islands have.
        assertEquals(WmoCode.FOG.code, after(voted(WmoCode.FOG, 0.0, 0.2, 0.4, 0.1, 0.0, 0.0), null).condition.wmoCode)
        assertEquals(WmoCode.FOG.code, after(voted(WmoCode.FOG, 0.0, 0.2, 0.4, 0.0), null).condition.wmoCode)
        // Two models that disagree have no majority.
        assertNull(after(voted(WmoCode.RAIN_SLIGHT, 0.8, 0.0), null).votedRain)
    }

    private fun hour(report: WeatherReport, sight: RadarSight?) = RadarNow.apply(report, sight, now).hourly.single()

    /** The ribbon, today's row and its first hour are drawn from the row: under a top that says rain they said dry. */
    @Test
    fun `the hour under way says what the now says, and keeps its numbers`() {
        val wet = hour(voted(WmoCode.OVERCAST, 0.0, 0.0), sight(2.0))
        assertEquals(WmoCode.RAIN_SLIGHT.code, wet.condition.wmoCode)
        assertTrue(wet.saidByNow)
        assertEquals(0.0, wet.precipMm!!, 0.0)
        assertEquals(33, wet.precipChancePct)
        assertEquals(WmoCode.OVERCAST.code, hour(voted(WmoCode.RAIN_SLIGHT, 0.8, 0.8), sight(0.0)).condition.wmoCode)
        assertEquals(WmoCode.RAIN_SLIGHT.code, hour(voted(WmoCode.FOG, 0.0, 1.2, 1.2, 1.2), null).condition.wmoCode)
        // The now and its hour can start apart: a dry quarter in a wet hour.
        val apart = voted(WmoCode.RAIN_SLIGHT, 0.8, 0.0, 0.0, 0.0).let { r -> r.copy(current = r.current.copy(condition = WeatherCondition(WmoCode.OVERCAST.code))) }
        assertEquals(WmoCode.OVERCAST.code, hour(apart, null).condition.wmoCode)
        // Where they agree the hour keeps its own word, and a danger of the hour is never taken away.
        assertEquals(WmoCode.RAIN_HEAVY.code, hour(voted(WmoCode.RAIN_HEAVY, 9.0, 1.0), sight(0.8)).condition.wmoCode)
        val storm = voted(WmoCode.THUNDERSTORM, 1.0, 0.0, 0.0).let { r -> r.copy(current = r.current.copy(condition = WeatherCondition(WmoCode.OVERCAST.code))) }
        assertEquals(WmoCode.THUNDERSTORM.code, hour(storm, sight(0.0)).condition.wmoCode)
        // Outside Italy, with no votes, the row is not touched.
        assertFalse(hour(voted(WmoCode.OVERCAST, 0.8), null).saidByNow)
    }

    @Test
    fun `the votes leave what they agree with, a danger, and a place with no witness`() {
        listOf(
            voted(WmoCode.RAIN_MODERATE, 3.0, 0.2, 0.2), voted(WmoCode.FOG, 0.0, 0.0, 0.1, 0.0), voted(WmoCode.THUNDERSTORM, 1.0, 0.0, 0.0),
            voted(WmoCode.THUNDERSTORM_POSSIBLE, 0.0, 1.0, 1.0), voted(WmoCode.FREEZING_DRIZZLE_LIGHT, 0.1, 0.0, 0.0), voted(WmoCode.RAIN_SLIGHT, 0.8)
        ).forEach { assertSame(it, RadarNow.apply(it, null, now)) }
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
        assertEquals(word(RadarLook.Seen(sight(0.0))), word(RadarLook.Seen(sight(0.09))))
        // A faint one is a word of its own: with the models' votes it may be a rain, and the cards are painted again.
        assertEquals(WmoCode.DRIZZLE_LIGHT.code, word(RadarLook.Seen(sight(0.4))))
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

    /** Out of Italy the radar misses one rain in two (`docs/STATES.md` §11): what it sees is added, and what it does not see is not an answer. */
    @Test
    fun `the radar of the rest of Europe adds a rain and never takes one away`() {
        fun europe(rate: Double, minutesAgo: Long = 14) = RadarSight(now.minus(Duration.ofMinutes(minutesAgo)), rate, rate, RadarMosaic.EUROPE)
        val dry = report(WmoCode.OVERCAST)
        val wet = report(WmoCode.RAIN_SLIGHT)
        val added = RadarNow.apply(dry, europe(5.0), now).current
        assertTrue(WmoCode.isPrecipitation(added.condition.wmoCode))
        assertEquals(RadarReading(now.minus(Duration.ofMinutes(14)), RadarReading.Effect.RAIN, RadarMosaic.EUROPE), added.radar)
        // Its strength is the place's own square's.
        assertEquals(WmoCode.RAIN_MODERATE.code, added.condition.wmoCode)
        // The model's rain stands, and nobody says that the radar agrees with it.
        assertSame(wet, RadarNow.apply(wet, europe(0.0), now))
        assertEquals(RadarReading.Effect.AGREES, RadarNow.apply(wet, europe(5.0), now).current.radar?.effect)
        assertEquals(wet.current.condition, RadarNow.apply(wet, europe(5.0), now).current.condition)
        // Under the bar it decides nothing, whatever the models have.
        assertFalse(WmoCode.isPrecipitation(RadarNow.apply(dry, europe(0.4), now).current.condition.wmoCode))
        // Half an hour old it still speaks, and not a minute more.
        assertTrue(WmoCode.isPrecipitation(RadarNow.apply(dry, europe(5.0, 30), now).current.condition.wmoCode))
        assertSame(dry, RadarNow.apply(dry, europe(5.0, 31), now))
    }

    @Test
    fun `out of Italy the hour under way becomes wet with the now, and never dry`() {
        val hour = now.truncatedTo(java.time.temporal.ChronoUnit.HOURS)
        fun row(code: Int) = HourlyForecast(LocalDateTime.ofInstant(hour, ZoneOffset.UTC), hour, 9.0, WeatherCondition(code), 10, cloudCoverPct = 90)
        fun sight(rate: Double) = RadarSight(now.minus(Duration.ofMinutes(14)), rate, rate, RadarMosaic.EUROPE)
        val dry = report(WmoCode.OVERCAST).copy(hourly = listOf(row(WmoCode.OVERCAST.code)))
        val said = RadarNow.apply(dry, sight(5.0), now).hourly.single()
        assertTrue(said.saidByNow && WmoCode.isPrecipitation(said.condition.wmoCode))
        assertEquals(10, said.precipChancePct)
        val wet = report(WmoCode.OVERCAST).copy(hourly = listOf(row(WmoCode.RAIN_SLIGHT.code)))
        assertEquals(WmoCode.RAIN_SLIGHT.code, RadarNow.apply(wet, sight(0.0), now).hourly.single().condition.wmoCode)
        // Both the radar and the quarter have the rain and the hour's row does not (1 gen 2027): a dry hour under «it rains».
        val late = report(WmoCode.RAIN_SLIGHT).copy(hourly = listOf(row(WmoCode.OVERCAST.code)))
        assertEquals(WmoCode.RAIN_SLIGHT.code, RadarNow.apply(late, sight(3.0), now).hourly.single().condition.wmoCode)
        // The radar has not seen that rain: the hour is the forecast's, as before.
        assertSame(late, RadarNow.apply(late, sight(0.0), now))
    }

    /** A card is painted again for a rain that comes and for one that goes, and not for a radar that sees none. */
    @Test
    fun `the word for a card out of Italy is a rain or nothing`() {
        fun look(rate: Double, minutesAgo: Long = 14) =
            RadarLook.Seen(RadarSight(now.minus(Duration.ofMinutes(minutesAgo)), rate, rate, RadarMosaic.EUROPE))
        assertTrue(WmoCode.isPrecipitation(RadarNow.word(look(5.0), now)!!))
        assertNull(RadarNow.word(look(0.0), now))
        assertNull(RadarNow.word(look(0.4), now))
        assertNull(RadarNow.word(look(5.0, 31), now))
        assertNull(RadarNow.absence(look(0.0, 28), now))
        assertEquals(RadarAbsence.UNAVAILABLE, RadarNow.absence(look(0.0, 31), now))
        assertEquals(RadarAbsence.BLIND, RadarNow.absence(RadarLook.Blind(now.minus(Duration.ofMinutes(28)), RadarMosaic.EUROPE), now))
    }

    @Test
    fun `San Marino and the Vatican are under Italy's radar`() {
        fun covers(code: String?) = RadarNow.covers(City(1, "x", null, null, Coordinates(43.9, 12.4), "Europe/Rome", countryCode = code))
        listOf("IT", "it", "SM", "VA").forEach { assertTrue(it, covers(it)) }
        listOf("FR", "CH", null).forEach { assertFalse("$it", covers(it)) }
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
