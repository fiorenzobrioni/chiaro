package com.callbackdev.chiaro.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import com.callbackdev.chiaro.widget.SkyInkContrast
import com.callbackdev.chiaro.widget.SkyInks
import kotlin.math.abs
import kotlin.math.min
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The sky a widget card wears (DESIGN.md §2.8, owner, 5 Dec 2026): the canvas' stops brought down
 * in their own hues until its one white reads, where the card used to lay the canvas' grey scrim
 * over every pixel at every hour, and the two finishes a sky takes.
 */
class WidgetSkyGroundTest {

    /** The quiet ink the sky card wrote with until 5 Dec 2026, white at 75%: the reason it changed. */
    private val quietInk = Color.White.copy(alpha = 0.75f)

    private fun worn(sky: SkyGradient) = widgetSky(sky, SkyInks, SkyInkContrast)

    private fun ground(finish: WidgetFinish, sky: SkyGradient) = widgetSkyGround(finish, sky, SkyInks, SkyInkContrast)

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
    fun `white reads on every colour the sky card paints, plain or finished, at every moment`() {
        // At the card's own bar, which is the word's 4.6 and a little more for the icon's sun (§13.1).
        assertTrue(SkyInkContrast >= MIN_INK_CONTRAST)
        for (sky in skies) {
            for (finish in SkyFinishes) {
                for (color in ground(finish, sky.gradient).colors) {
                    val r = ratio(Color.White, color)
                    // The search stops a hair under the bar; a hundredth is the rounding.
                    assertTrue("$finish on ${sky.name}: white on $color is $r:1", r >= SkyInkContrast - 0.01f)
                }
            }
        }
    }

    @Test
    fun `the sky card is one ink, as the hero is`() {
        assertEquals(listOf(Color.White), SkyInks)
    }

    @Test
    fun `the veil left the quiet ink under the bar, which is why the card changed`() {
        // The measurement the change starts from: a clear noon of the vivid sky, under the scrim.
        val noon = SkyPalette.Vivid.gradient(sunAltitudeDeg = 30.0)
        val quiet = ratio(quietInk, veiled(noon.bottom))
        assertTrue("the quiet ink on the veiled horizon is $quiet:1", quiet < 4.5f)
    }

    @Test
    fun `the sky card keeps each stop's hue, and more of its colour than the veil did`() {
        for (sky in skies) {
            val worn = worn(sky.gradient)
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
            val worn = worn(sky.gradient)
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
            assertSame(night, worn(night))
            assertEquals(night.top, ground(WidgetFinish.FLAT, night).linear!!.stops.first().second)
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
            val plain = worn(sky.gradient)
            val glow = ground(WidgetFinish.GLOW, sky.gradient).washes
            val glowReach = maxOf(oklabDistance(glow[0].color, plain.top), oklabDistance(glow[1].color, plain.bottom))
            assertTrue("the glow on ${sky.name} moves the sky by $glowReach only", glowReach >= 0.06f)
            val pane = ground(WidgetFinish.GLASS, sky.gradient).linear!!.stops
            val glassReach = maxOf(
                oklabDistance(pane.first().second, plain.top),
                oklabDistance(pane.last().second, plain.bottom)
            )
            assertTrue("the glass on ${sky.name} moves the sky by $glassReach only", glassReach >= 0.06f)
        }
    }

    @Test
    fun `the window takes the flat picture and the glass's thread, nothing that repaints it`() {
        assertEquals(listOf(WidgetFinish.FLAT, WidgetFinish.GLASS), WindowFinishes)
        assertEquals(WidgetFinish.FLAT, WidgetFinish.GLOW.onWindow())
        assertEquals(WidgetFinish.FLAT, WidgetFinish.AURORA.onWindow())
        assertEquals(WidgetFinish.GLASS, WidgetFinish.GLASS.onWindow())
        for (sky in skies) {
            // One thread for the sky, on the card and on the window: the sky card's Glass wears it.
            assertEquals(skyGlassEdge(worn(sky.gradient)), ground(WidgetFinish.GLASS, sky.gradient).edge)
            // The window's tile is the hour's own sky, unworn, as the window's picture is, and the
            // thread only on Glass.
            val glass = windowGround(WidgetFinish.GLASS, sky.gradient)
            assertEquals(sky.gradient.stops(), glass.linear!!.stops.map { it.second })
            assertEquals(skyGlassEdge(sky.gradient), glass.edge)
            assertNotNull(glass.edge)
            assertNull(windowGround(WidgetFinish.FLAT, sky.gradient).edge)
            assertNull(windowGround(WidgetFinish.GLOW, sky.gradient).edge)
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
            ground(WidgetFinish.FLAT, dusk),
            ground(WidgetFinish.AURORA, dusk)
        )
    }
}
