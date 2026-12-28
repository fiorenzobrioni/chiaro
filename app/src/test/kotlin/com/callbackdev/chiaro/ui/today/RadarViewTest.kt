package com.callbackdev.chiaro.ui.today

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.R
import com.callbackdev.chiaro.domain.NowcastEngine
import com.callbackdev.chiaro.domain.RadarArea
import com.callbackdev.chiaro.domain.RadarAround
import com.callbackdev.chiaro.domain.RadarLook
import com.callbackdev.chiaro.domain.RadarNow
import com.callbackdev.chiaro.domain.RadarSight
import com.callbackdev.chiaro.domain.WmoCode
import com.callbackdev.chiaro.domain.model.HourlyForecast
import com.callbackdev.chiaro.domain.model.WeatherCondition
import com.callbackdev.chiaro.domain.sample.sampleWeatherReport
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** «Pioggia nei dintorni» (27 dic 2026): when the section stands, what it says, what the picture draws. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "it")
class RadarViewTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    /** 151 squares, the place in the middle one, and [rain] by kilometres east and north of it. */
    private fun area(rain: (Int, Int) -> Float) = RadarArea(
        Instant.EPOCH, 151, FloatArray(151 * 151) { rain(it % 151 - 75, 75 - it / 151) }, 0.5, -0.5, -75.0, 75.0
    )

    private fun shower(east: Int, north: Int, mm: Float = 3f) =
        area { e, n -> if (e in east..east + 2 && n in north..north + 2) mm else 0f }

    @Test
    fun `a dry image, or a rain far from a page that speaks of none, is no section`() {
        assertNull(RadarView.of(null, expected = true))
        assertNull(RadarView.of(area { _, _ -> 0f }, expected = true))
        assertNull(RadarView.of(shower(-60, 0), expected = false))
        assertNotNull(RadarView.of(shower(-60, 0), expected = true))
        assertNotNull(RadarView.of(shower(-20, 0), expected = false))
        // The image is a square: what stands in its corner is past the seventy-five kilometres it speaks of.
        assertNull(RadarView.of(shower(-70, 65), expected = true))
        // One lone square is as often a hill's echo.
        assertNull(RadarView.of(area { e, n -> if (e == 5 && n == 5) 9f else 0f }, expected = true))
    }

    /** South of Florence and Ancona no model computes the quarter: the umbrella's hour asks the same question. */
    @Test
    fun `an umbrella within two hours opens the wider image, a later one and a few drops do not`() {
        val now = Instant.parse("2026-12-27T12:10:00Z")
        fun speaks(startsAt: Int, chance: Int = 80, mm: Double = 2.0): Boolean {
            val report = sampleWeatherReport().let { sample ->
                sample.copy(
                    current = sample.current.copy(condition = WeatherCondition(WmoCode.OVERCAST.code)),
                    hourly = (12..22).map { h ->
                        val at = Instant.parse("2026-12-27T%02d:00:00Z".format(h))
                        val wet = h == startsAt
                        HourlyForecast(
                            LocalDateTime.ofInstant(at, ZoneOffset.UTC), at, 12.0,
                            WeatherCondition(if (wet) WmoCode.RAIN_SLIGHT.code else WmoCode.OVERCAST.code),
                            if (wet) chance else 5, cloudCoverPct = 90, precipMm = if (wet) mm else 0.0
                        )
                    }
                )
            }
            return speaksOfRain(null, report, now)
        }
        assertTrue(speaks(startsAt = 12))
        assertTrue(speaks(startsAt = 14))
        assertFalse(speaks(startsAt = 15))
        assertFalse(speaks(startsAt = 14, chance = 60))
        assertFalse(speaks(startsAt = 14, mm = 0.3))
    }

    @Test
    fun `it says how far, on which side, how much and how hard`() {
        fun said(area: RadarArea, hero: WmoCode = WmoCode.OVERCAST) = RadarAround.of(area).let {
            radarWhere(context, it, hero.code) + " · " + radarHow(context, it)
        }
        assertEquals("A 12 km, verso ovest · Isolata, a tratti moderata", said(shower(-14, -1)))
        assertEquals("A 14 km, verso nord-est · Isolata, a tratti forte", said(shower(10, 10, 9f)))
        assertEquals("Piove qui · Estesa, debole", said(area { _, _ -> 1f }, WmoCode.RAIN_SLIGHT))
        assertEquals("Nevica qui · Estesa, debole", said(area { _, _ -> 1f }, WmoCode.SNOW_SLIGHT))
        assertEquals("A 30 km, verso sud · Sparsa, debole", said(area { _, n -> if (n in -60..-30) 1f else 0f }))
        // A cloudburst of three squares does not name a rain over half the country.
        assertEquals("Piove qui · Estesa, debole", said(area { e, n -> if (e in 0..2 && n == 0) 20f else 1f }, WmoCode.RAIN_SLIGHT))
    }

    /** 27 dic 2026: a storm the forecast has is not taken away by a dry radar, and its image has no rain on the place. */
    @Test
    fun `here is said only where the radar sees it too`() {
        val now = Instant.parse("2026-12-27T12:10:00Z")
        val storm = sampleWeatherReport().let { it.copy(current = it.current.copy(condition = WeatherCondition(WmoCode.THUNDERSTORM.code))) }
        fun said(area: RadarArea, near: Double): String {
            val current = RadarNow.apply(storm, RadarSight(now.minusSeconds(600), near, near), now).current
            assertEquals(WmoCode.THUNDERSTORM.code, current.condition.wmoCode)
            return radarWhere(context, checkNotNull(RadarView.of(area, expected = true)).around, current.condition.wmoCode)
        }
        assertEquals("A 20 km, verso ovest", said(shower(-22, 0), near = 0.0))
        assertEquals("Piove qui", said(shower(0, 0), near = 3.0))
        // The five kilometres around are the place, as they are for the hero.
        assertTrue(shower(2, 0).rainsHere())
        assertFalse(shower(3, 0).rainsHere())
    }

    @Test
    fun `cold air may be snow, and the title says so`() {
        assertEquals(R.string.radar_title, radarTitleRes(3.1))
        assertEquals(R.string.radar_title_cold, radarTitleRes(3.0))
    }

    @Test
    fun `the picture has the three bands, a rim, and squares nobody sees`() {
        val bands = listOf(Color(0xFF111111), Color(0xFF222222), Color(0xFF333333))
        val rim = Color(0xFF444444)
        val blind = Color(0xFF555555)
        val image = radarBitmap(
            area { e, _ -> if (e < -40) Float.NaN else if (e < 0) 0f else if (e < 25) 1f else if (e < 50) 4f else 12f },
            bands, rim, blind, detail = 3
        ).toPixelMap()
        fun at(east: Int) = image[(east + 75) * 3 + 1, 75 * 3 + 1]
        assertEquals(blind, at(-60))
        assertEquals(Color.Transparent, at(-20))
        assertEquals(bands[0], at(12))
        assertEquals(bands[1], at(37))
        assertEquals(bands[2], at(65))
        assertTrue((0 until image.width).any { image[it, 75 * 3 + 1] == rim })
    }

    @Test
    fun `the map under it reads, the largest towns first and by both names`() {
        val land = checkNotNull(runBlocking { RadarLand.load(context) })
        assertTrue(land.lines.size > 20)
        assertEquals("Roma", land.towns.first().name)
        assertEquals("Rome", land.towns.first().english)
        // In the mosaic's own plane: Milan is 259 km west and 390 north of its origin (RadarImage.project).
        val milan = land.towns.first { it.name == "Milano" }
        assertEquals(-258.9, milan.east, 1.0)
        assertEquals(390.2, milan.north, 1.0)
        assertTrue(land.towns.none { it.name == "Lingotto" })
    }

    @Test
    fun `every band is a word too`() {
        assertEquals(3, NowcastEngine.Intensity.entries.map { context.getString(bandRes(it)) }.toSet().size)
    }

    /** 28 dic 2026, from the phone: «A 4 km», and the picture's own mark stood on it. */
    @Test
    fun `a near rain is shown from near, and only as far as the image goes`() {
        assertEquals(25, RadarView.whatever(shower(3, 0)).bestKm)
        assertEquals(75, RadarView.whatever(shower(20, 0)).bestKm)
        assertEquals(75, RadarView.whatever(area { _, _ -> 0f }).bestKm)
        assertEquals(25, RadarView.whatever(RadarArea(Instant.EPOCH, 51, FloatArray(51 * 51), 0.5, -0.5, -25.0, 25.0)).bestKm)
    }

    /** A speck under «no rain seen» would be the page contradicting itself; around the place it is the hero's rain, and stands. */
    @Test
    fun `a lone square is neither said nor drawn, but at the place`() {
        val color = Color(0xFF111111)
        fun drawn(area: RadarArea) = radarBitmap(area, List(3) { color }, color, Color.Red, detail = 3).toPixelMap()
            .let { map -> (0 until map.width).any { x -> (0 until map.height).any { map[x, it] == color } } }
        val far = area { e, n -> if (e == 5 && n == 5) 9f else 0f }
        assertNull(RadarView.whatever(far).around.nearestKm)
        assertFalse(drawn(far))
        val here = area { e, n -> if (e == 1 && n == 1) 9f else 0f }
        assertEquals(1, RadarView.whatever(here).around.nearestKm)
        assertTrue(drawn(here))
    }

    /** The row under the details (28 dic 2026): what the radar sees, how far it looked, or why it says nothing. */
    @Test
    fun `the radar's row says what it sees, or why it does not`() {
        val now = Instant.EPOCH.plusSeconds(600)
        fun said(look: RadarLook?, hero: WmoCode = WmoCode.OVERCAST, cold: Boolean = false) =
            RadarHere.of(look, now)?.let { radarRowLines(context, it, hero.code, cold) }
        fun look(area: RadarArea?, near: Double = 0.0) = RadarLook.Seen(RadarSight(Instant.EPOCH, near, near), area)
        assertNull(said(null))
        assertEquals("A 4 km, verso est" to "Isolata, a tratti moderata", said(look(shower(4, -1))))
        assertEquals("Piove qui" to "Isolata, a tratti moderata", said(look(shower(0, 0), 3.0), WmoCode.RAIN_SLIGHT))
        assertEquals("Nessuna pioggia vista entro 75 km" to null, said(look(area { _, _ -> 0f })))
        val near = RadarArea(Instant.EPOCH, 51, FloatArray(51 * 51), 0.5, -0.5, -25.0, 25.0)
        assertEquals("Nessuna pioggia o neve vista entro 25 km" to null, said(look(near), cold = true))
        // The cards' look has no image: it speaks of the place alone.
        assertEquals("Nessuna pioggia vista qui" to null, said(look(null)))
        assertEquals("Nevica qui" to null, said(look(null, 3.0), WmoCode.SNOW_SLIGHT))
        assertEquals("Non risponde", said(RadarLook.NoAnswer)!!.first)
        assertEquals("Non copre questo luogo", said(RadarLook.Blind(Instant.EPOCH))!!.first)
        assertEquals("In pausa per il risparmio energetico", said(RadarLook.Paused)!!.first)
        assertEquals("Non risponde", RadarHere.of(look(near), now.plusSeconds(3_600))!!.let { radarRowLines(context, it, 3, false).first })
    }
}
