package com.callbackdev.chiaro.ui.today

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.R
import com.callbackdev.chiaro.domain.RadarArea
import com.callbackdev.chiaro.domain.RadarAround
import com.callbackdev.chiaro.domain.RadarLook
import com.callbackdev.chiaro.domain.RadarMosaic
import com.callbackdev.chiaro.domain.RadarNow
import com.callbackdev.chiaro.domain.RadarSight
import com.callbackdev.chiaro.domain.WmoCode
import com.callbackdev.chiaro.domain.model.HourlyForecast
import com.callbackdev.chiaro.domain.model.WeatherCondition
import com.callbackdev.chiaro.domain.sample.sampleWeatherReport
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset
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
        fun said(area: RadarArea, hero: WmoCode = WmoCode.OVERCAST) = RadarView.whatever(area).let {
            radarWhere(context, it, hero.code, cold = false) + " · " + radarHow(context, it.around)
        }
        assertEquals("A 12 km, verso ovest · Isolata, a tratti moderata", said(shower(-14, -1)))
        assertEquals("A 14 km, verso nord-est · Isolata, a tratti forte", said(shower(10, 10, 9f)))
        assertEquals("Piove qui · Estesa, debole", said(area { _, _ -> 1f }, WmoCode.RAIN_SLIGHT))
        assertEquals("Nevica qui · Estesa, debole", said(area { _, _ -> 1f }, WmoCode.SNOW_SLIGHT))
        assertEquals("A 30 km, verso sud · Sparsa, debole", said(area { _, n -> if (n in -60..-30) 1f else 0f }))
        // A cloudburst of three squares does not name a rain over half the country.
        assertEquals("Piove qui · Estesa, debole", said(area { e, n -> if (e in 0..2 && n == 0) 20f else 1f }, WmoCode.RAIN_SLIGHT))
    }

    /** 30 dic 2026, over Novegro: 0.21 mm/h at the place, the first rain 38 km away. The words are the rain's, and the veil on the map says the rest. */
    @Test
    fun `what is fainter than a rain changes no word of the rain, opens no section, and is not denied`() {
        fun patch(e: Int, n: Int, east: Int, north: Int) = e in east..east + 2 && n in north..north + 2
        fun lines(cold: Boolean = false, rain: (Int, Int) -> Float) =
            radarLines(context, RadarView.whatever(area(rain)), WmoCode.OVERCAST.code, cold)
        val novegro = { e: Int, n: Int -> if (patch(e, n, -1, -1)) 0.21f else if (patch(e, n, -1, 38)) 1f else 0f }
        assertEquals("A 38 km, verso nord" to "Isolata, debole", lines(rain = novegro))
        assertNull(RadarView.of(area(novegro), expected = false))
        val faint = { e: Int, n: Int -> if (patch(e, n, -1, -1)) 0.21f else 0f }
        assertNull(RadarView.of(area(faint), expected = true))
        assertEquals("Solo pioggia molto debole entro 75 km" to null, lines(rain = faint))
        assertEquals("Solo pioggia o neve molto debole entro 75 km" to null, lines(cold = true, rain = faint))
        // Under a tenth, and a lone square, there is nothing on the map either.
        assertEquals("Nessuna pioggia vista entro 75 km" to null, lines { _, _ -> 0.09f })
        assertEquals("Nessuna pioggia vista entro 75 km" to null, lines { e, n -> if (e == 5 && n == 5) 0.4f else 0f })
    }

    /** The cards' look has the place alone, and who does not see the colour is told of it. */
    @Test
    fun `the row and the last hour do not deny the faintest at the place`() {
        val now = Instant.parse("2026-12-30T18:15:00Z")
        fun row(near: Double, cold: Boolean = false) = radarRowLines(
            context, checkNotNull(RadarHere.of(RadarLook.Seen(RadarSight(now.minusSeconds(600), near, near)), now)), WmoCode.OVERCAST.code, cold
        ).first
        assertEquals("Solo pioggia molto debole qui", row(0.21))
        assertEquals("Solo pioggia o neve molto debole qui", row(0.21, cold = true))
        assertEquals("Nessuna pioggia vista qui", row(0.05))
        assertEquals("18:05, sul luogo molto debole", imageState(context, area { _, _ -> 0.21f }) { "18:05" })
    }

    /** Out of Italy the top is the forecast's (31 dic 2026): a rain on the place under a dry top is the radar's word, and said so, never «one kilometre away». */
    @Test
    fun `abroad a rain on the place is what the radar sees, until the top says it too`() {
        val now = Instant.parse("2026-12-31T16:44:00Z")
        val at = now.minusSeconds(14 * 60)
        val area = RadarArea(
            at, 101, FloatArray(101 * 101) { if (it % 101 in 45..55 && it / 101 in 45..55) 1f else 0f }, 1.0, -1.0, -100.0, 100.0,
            mosaic = RadarMosaic.EUROPE, squareKm = 2, reachKm = 75
        )
        val view = RadarView.whatever(area)
        assertEquals("Il radar vede pioggia qui", radarWhere(context, view, WmoCode.OVERCAST.code, cold = false))
        assertEquals("Il radar vede pioggia o neve qui", radarWhere(context, view, WmoCode.OVERCAST.code, cold = true))
        assertEquals("Piove qui", radarWhere(context, view, WmoCode.RAIN_SLIGHT.code, cold = false))
        // The row, before the page has asked for the image: it does not say that none is seen.
        val look = RadarLook.Seen(RadarSight(at, 1.0, 1.0, RadarMosaic.EUROPE))
        assertEquals("Il radar vede pioggia qui", radarRowLines(context, RadarHere.of(look, now)!!, WmoCode.OVERCAST.code, cold = false).first)
        // A place that no radar reaches is not «not answering», an hour later either.
        val blind = RadarHere.of(RadarLook.Blind(now.minusSeconds(80 * 60), RadarMosaic.EUROPE), now)!!
        assertEquals("Non copre questo luogo", radarRowLines(context, blind, WmoCode.OVERCAST.code, cold = false).first)
    }

    /** 27 dic 2026: a storm the forecast has is not taken away by a dry radar, and its image has no rain on the place. */
    @Test
    fun `here is said only where the radar sees it too`() {
        val now = Instant.parse("2026-12-27T12:10:00Z")
        val storm = sampleWeatherReport().let { it.copy(current = it.current.copy(condition = WeatherCondition(WmoCode.THUNDERSTORM.code))) }
        fun said(area: RadarArea, near: Double): String {
            val current = RadarNow.apply(storm, RadarSight(now.minusSeconds(600), near, near), now).current
            assertEquals(WmoCode.THUNDERSTORM.code, current.condition.wmoCode)
            return radarWhere(context, checkNotNull(RadarView.of(area, expected = true)), current.condition.wmoCode, cold = false)
        }
        assertEquals("A 20 km, verso ovest", said(shower(-22, 0), near = 0.0))
        assertEquals("Piove qui", said(shower(0, 0), near = 3.0))
        // The five kilometres around are the place, as they are for the hero.
        assertTrue(shower(2, 0).rainsHere())
        assertFalse(shower(3, 0).rainsHere())
    }

    @Test
    fun `what may be snow is in the title`() {
        assertEquals("Pioggia nei dintorni", context.getString(radarTitleRes(maySnow = false)))
        assertEquals("Pioggia o neve nei dintorni", context.getString(radarTitleRes(maySnow = true)))
    }

    @Test
    fun `every band is a word too, and a cloudburst has its own`() {
        fun said(mm: Float, side: Int) = radarHow(
            context,
            RadarAround.of(area { e, n -> if (e in 10 until 10 + side && n in 10 until 10 + side) mm else if (e in -30..-1 && n in 0..9) 1f else 0f })
        )
        assertEquals("Isolata, debole", said(1f, 3))
        assertEquals("Isolata, a tratti forte", said(8f, 3))
        assertEquals("Isolata, a tratti forte", said(29.9f, 3))
        // Four squares in three hundred are a cloudburst, and too few for a heavy rain.
        assertEquals("Isolata, a tratti molto forte", said(30f, 2))
        assertEquals("Isolata, debole", said(8f, 2))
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
        fun drawn(area: RadarArea) = rainRings(area).first().isNotEmpty()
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
