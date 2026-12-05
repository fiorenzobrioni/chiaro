package com.callbackdev.chiaro.widget.window

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import com.callbackdev.chiaro.ui.theme.SkyPalette
import com.callbackdev.chiaro.ui.theme.contrastRatio
import com.callbackdev.chiaro.ui.theme.oklchChroma
import com.callbackdev.chiaro.ui.theme.oklchHue
import com.callbackdev.chiaro.ui.theme.oklchLightness
import com.callbackdev.chiaro.widget.SkyInkContrast
import kotlin.math.abs
import kotlin.math.min
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The window's caption veil in the sky's own colour (committente, 22 ott 2026): the band of
 * before, as dark as the black veil at 50% was over the same ground, in a deeper shade of
 * the sky's zenith instead of a neutral black. And the rows' ground under the picture in the
 * horizon's own colour (committente, 5 dic 2026), by the sky card's rule (DESIGN §2.8).
 */
class WindowScrimTest {

    private val clear = SkyPalette.Paper.gradient(40.0, 0, 0, 0.0, -20.0)
    private val night = SkyPalette.Paper.gradient(-30.0, 0, 0, 0.0, -20.0)
    private val blackAtHalf = Color.Black.copy(alpha = 0.5f)

    @Test
    fun `under a clear sky the veil is a blue, not a grey`() {
        val veil = WindowPainter.captionVeil(clear)
        assertTrue("blue over red: $veil", veil.blue > veil.red + 0.15f)
    }

    /** Only the hue moves: over the pale horizon and a sunlit cloud the coloured veil is as
     * dark as the black one was, to the step of the search. */
    @Test
    fun `by day the coloured veil keeps the darkness of the black one`() {
        listOf(SkyPalette.Paper.brightestBottomStop(), Color(0xFFF4F6F8)).forEach { ground ->
            val veil = WindowPainter.captionVeil(clear)
            val alpha = WindowPainter.todaysDarknessIn(ground, veil)
            assertTrue("$alpha", alpha > 0f && alpha < WindowPainter.CaptionScrimMax)
            val was = blackAtHalf.compositeOver(ground).luminance()
            val now = veil.copy(alpha = alpha).compositeOver(ground).luminance()
            assertTrue("not lighter than before over $ground: $now against $was", now <= was + 1e-4f)
            val lighter = veil.copy(alpha = alpha - 0.025f).compositeOver(ground).luminance()
            assertTrue("the least that does it over $ground", lighter > was)
        }
    }

    /** At night the navy veil cannot be as dark as black at half: it stops at its cap, a
     * touch lighter than before, and white over it stays far above any floor. */
    @Test
    fun `at night the veil stops at its cap and white stays far above the floor`() {
        val ground = night.bottom
        val veil = WindowPainter.captionVeil(night)
        assertEquals(WindowPainter.CaptionScrimMax, WindowPainter.todaysDarknessIn(ground, veil), 1e-6f)
        val l = veil.copy(alpha = WindowPainter.CaptionScrimMax).compositeOver(ground).luminance()
        val contrast = 1.05f / (l + 0.05f)
        assertTrue("white over the night's veiled foot: $contrast", contrast > 9f)
    }

    /** Every horizon either table draws: the sun from the nadir to the zenith, clear, veiled, overcast, wet. */
    private val horizons = SkyPalette.entries.flatMap { table ->
        (-90..90).flatMap { altitude ->
            listOf(0 to 0, 40 to 0, 100 to 0, 100 to 100).map { (cloud, rain) ->
                table.gradient(altitude.toDouble(), cloud, rain, 0.0, -20.0)
            }
        }
    }

    @Test
    fun `the rows stand on the horizon's own colour, and white reads on it`() {
        for (sky in horizons) {
            val horizon = sky.bottom
            val rows = WindowPainter.rowsGround(sky)
            val white = contrastRatio(Color.White, rows)
            assertTrue("white on the rows under $horizon: $white:1", white >= SkyInkContrast - 0.01f)
            if (oklchChroma(horizon) < 0.04f) continue
            // Its hue, within the warm stops' turn toward red and a degree for the rounding.
            val apart = abs(oklchHue(rows) - oklchHue(horizon)).let { min(it, 360f - it) }
            assertTrue("the rows under $horizon are $apart° off its hue", apart <= 13f)
            // And more of its colour than the black at 45% it replaces left it.
            val shaded = Color.Black.copy(alpha = 0x73 / 255f).compositeOver(horizon)
            assertTrue("the rows under $horizon lost colour", oklchChroma(rows) >= oklchChroma(shaded))
        }
    }

    @Test
    fun `a horizon white already reads on is the rows' ground as it is`() {
        // The night's: the black at 45% only drew a darker night under it.
        for (table in SkyPalette.entries) {
            val night = table.gradient(-40.0, 0, 0, 0.0, -20.0)
            assertEquals(night.bottom, WindowPainter.rowsGround(night))
        }
        // And by day the rows are no lighter than the horizon they come from.
        assertTrue(oklchLightness(WindowPainter.rowsGround(clear)) < oklchLightness(clear.bottom))
    }

    @Test
    fun `a ground the black veil could not darken asks for nothing`() {
        assertEquals(0f, WindowPainter.todaysDarknessIn(Color.Black, WindowPainter.captionVeil(night)))
    }
}
