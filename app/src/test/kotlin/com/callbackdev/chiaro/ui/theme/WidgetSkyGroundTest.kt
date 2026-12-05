package com.callbackdev.chiaro.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import kotlin.math.abs
import kotlin.math.min
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The sky a widget card wears (DESIGN.md §2.8, owner, 5 Dec 2026): the canvas' stops brought down
 * in their own hues until the white pair reads, where the card used to lay the canvas' grey scrim
 * over every pixel at every hour, and the two finishes a sky takes.
 */
class WidgetSkyGroundTest {

    /** The white inks a sky card writes with (DESIGN §2.6): the ink, the quiet one at 75%, the freshness one at 85%. */
    private val whiteInks = listOf(Color.White, Color.White.copy(alpha = 0.75f), Color.White.copy(alpha = 0.85f))

    private class Sky(val name: String, val gradient: SkyGradient)

    /** Every sky either table draws: the sun from the nadir to the zenith, clear, veiled and overcast, dry and wet, with and without a high full moon. */
    private val skies: List<Sky> = buildList {
        for ((table, tableName) in listOf(SkyPalette.Paper to "paper", SkyPalette.Vivid to "vivid")) {
            for (altitude in -90..90) {
                for ((cloud, light) in listOf(0 to 0, 90 to 10, 40 to 40, 100 to 100)) {
                    for (precip in listOf(0, 100)) {
                        for ((moon, moonAltitude) in listOf(0.0 to -90.0, 1.0 to 45.0)) {
                            val gradient = table.gradient(
                                sunAltitudeDeg = altitude.toDouble(),
                                cloudPct = cloud,
                                precipPct = precip,
                                moonIllumination = moon,
                                moonAltitudeDeg = moonAltitude,
                                lightPct = light
                            )
                            add(Sky("$tableName sun $altitude° cloud $cloud/$light rain $precip moon $moon", gradient))
                        }
                    }
                }
            }
        }
    }

    private fun ratio(ink: Color, ground: Color) = contrastRatio(ink.compositeOver(ground), ground)

    /** The card's sky before 5 Dec 2026: each stop under the canvas' scrim, composited as the brush does. */
    private fun veiled(stop: Color): Color {
        val scrim = SkyPalette.ScrimColor
        val a = SkyPalette.ScrimAlpha
        return Color(
            scrim.red * a + stop.red * (1 - a),
            scrim.green * a + stop.green * (1 - a),
            scrim.blue * a + stop.blue * (1 - a)
        )
    }

    @Test
    fun `every ink reads on every colour the sky card paints, plain or finished, at every moment`() {
        for (sky in skies) {
            for (finish in SkyFinishes) {
                for (color in widgetSkyGround(finish, sky.gradient, whiteInks).colors) {
                    for (ink in whiteInks) {
                        val r = ratio(ink, color)
                        assertTrue("$finish on ${sky.name}: $ink on $color is $r:1", r >= 4.5f)
                    }
                }
            }
        }
    }

    @Test
    fun `the veil left the quiet ink under the bar, which is why the card changed`() {
        // The measurement the change starts from: a clear noon of the vivid sky, under the scrim.
        val noon = SkyPalette.Vivid.gradient(sunAltitudeDeg = 30.0)
        val quiet = ratio(whiteInks[1], veiled(noon.bottom))
        assertTrue("the quiet ink on the veiled horizon is $quiet:1", quiet < 4.5f)
    }

    @Test
    fun `the sky card keeps each stop's hue, and more of its colour than the veil did`() {
        for (sky in skies) {
            val worn = widgetSky(sky.gradient, whiteInks)
            for ((stop, shown) in sky.gradient.stops().zip(worn.stops())) {
                // A stop with no hue worth the name, an overcast's grey, has none to keep.
                if (oklchChroma(stop) < 0.04f) continue
                val apart = abs(oklchHue(shown) - oklchHue(stop)).let { min(it, 360f - it) }
                // Twelve degrees is the warm stops' turn toward red, and a degree for the rounding.
                assertTrue("${sky.name}: $stop is worn at a hue $apart° off", apart <= 13f)
                val chroma = oklchChroma(shown)
                val underVeil = oklchChroma(veiled(stop))
                assertTrue("${sky.name}: $stop keeps $chroma of colour, the veil kept $underVeil", chroma >= underVeil)
            }
        }
    }

    @Test
    fun `the sky card keeps the sky's shape, its zenith as deep against its horizon as it was`() {
        for (sky in skies) {
            val worn = widgetSky(sky.gradient, whiteInks)
            val wasDeeper = oklchLightness(sky.gradient.top) < oklchLightness(sky.gradient.bottom) - 0.02f
            if (wasDeeper) {
                assertTrue(
                    "${sky.name}: the zenith is no longer deeper than the horizon",
                    oklchLightness(worn.top) < oklchLightness(worn.bottom)
                )
            }
        }
    }

    @Test
    fun `a sky its inks already read on is worn as it is`() {
        // The night: white stands on it at 8:1 and more, and a veil there only drew a darker panel.
        for (table in SkyPalette.entries) {
            val night = table.gradient(sunAltitudeDeg = -40.0)
            assertSame(night, widgetSky(night, whiteInks))
            assertEquals(night.top, widgetSkyGround(WidgetFinish.FLAT, night, whiteInks).linear!!.stops.first().second)
        }
    }

    @Test
    fun `the glow and the glass reach a colour told from the plain sky`() {
        // The palette's reach, as a card's finish must have it (§2.7): what the whole card shows is
        // measured on the painted bitmap (`GroundPainterTest`).
        // Each colour is held against the plain sky where it is painted: the glow's light against
        // the zenith in its corner and its depth against the horizon, the pane's top and foot
        // against the sky's.
        for (sky in skies) {
            val plain = widgetSky(sky.gradient, whiteInks)
            val glow = widgetSkyGround(WidgetFinish.GLOW, sky.gradient, whiteInks).washes
            val glowReach = maxOf(oklabDistance(glow[0].color, plain.top), oklabDistance(glow[1].color, plain.bottom))
            assertTrue("the glow on ${sky.name} moves the sky by $glowReach only", glowReach >= 0.06f)
            val pane = widgetSkyGround(WidgetFinish.GLASS, sky.gradient, whiteInks).linear!!.stops
            val glassReach = maxOf(
                oklabDistance(pane.first().second, plain.top),
                oklabDistance(pane.last().second, plain.bottom)
            )
            assertTrue("the glass on ${sky.name} moves the sky by $glassReach only", glassReach >= 0.06f)
        }
    }

    @Test
    fun `the sky takes no aurora`() {
        // Its turned hues would be colours this sky does not have, and on a computed sky a violet
        // or a green corner reads as weather.
        assertEquals(listOf(WidgetFinish.FLAT, WidgetFinish.GLOW, WidgetFinish.GLASS), SkyFinishes)
        assertEquals(WidgetFinish.FLAT, WidgetFinish.AURORA.onSky())
        val dusk = SkyPalette.Vivid.gradient(sunAltitudeDeg = 2.0)
        assertEquals(
            widgetSkyGround(WidgetFinish.FLAT, dusk, whiteInks),
            widgetSkyGround(WidgetFinish.AURORA, dusk, whiteInks)
        )
    }
}
