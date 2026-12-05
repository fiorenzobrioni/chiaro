package com.callbackdev.chiaro.widget

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.data.AppPalette
import com.callbackdev.chiaro.ui.theme.SkyFinishes
import com.callbackdev.chiaro.ui.theme.SkyGradient
import com.callbackdev.chiaro.ui.theme.SkyPalette
import com.callbackdev.chiaro.ui.theme.WidgetCardColor
import com.callbackdev.chiaro.ui.theme.WidgetFinish
import com.callbackdev.chiaro.ui.theme.WidgetGround
import com.callbackdev.chiaro.ui.theme.oklabDistance
import kotlin.math.abs
import kotlin.math.roundToInt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/**
 * A finished ground as it is painted (DESIGN §2.7): what the whole card shows, which the
 * palette's own test cannot say. A finish's farthest colour may stand at full strength in one
 * corner only: the first aurora on a green card reached 0.066 from the flat card there and
 * 0.034 over the card, the faintest of the three (review of 1 Dec 2026).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class GroundPainterTest {

    private val app: Application = ApplicationProvider.getApplicationContext()
    private val finishes = WidgetFinish.entries - WidgetFinish.FLAT

    private inner class Card(val name: String, val look: WidgetLook, palette: AppPalette = AppPalette.entries.first()) {
        val schemes = widgetSchemes(app, dynamicColor = false, palette = palette)

        fun ground(finish: WidgetFinish, opacityPct: Int = 100): WidgetGround? = widgetFinishedGround(
            look.copy(finish = finish, opacityPct = opacityPct),
            look.background,
            schemes,
            night = false
        )

        val flat: Color get() = widgetCardFill(look.background, schemes, false, 1f, look.cardColor)
    }

    private val colours = WidgetCardColor.entries.map { color ->
        Card("$color", WidgetLook(background = WidgetBackground.COLOR, cardColor = color))
    }

    private val surfaces = AppPalette.entries.flatMap { palette ->
        listOf(WidgetBackground.LIGHT, WidgetBackground.DARK).map { background ->
            Card("$palette $background", WidgetLook(background = background), palette)
        }
    }

    /** A four-by-one and a two-by-two, in the pixels of a 2.6 density phone. */
    private val sizes = listOf(890 to 222, 416 to 494)

    private fun pixels(bitmap: Bitmap): IntArray = IntArray(bitmap.width * bitmap.height).also {
        bitmap.getPixels(it, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
    }

    private fun painted(card: Card, finish: WidgetFinish, width: Int, height: Int): IntArray =
        pixels(GroundPainter.paintGround(checkNotNull(card.ground(finish)), width, height, alpha = 1f))

    @Test
    fun `every finish changes the whole card, not a corner of it`() {
        for (card in colours + surfaces) {
            for ((width, height) in sizes) {
                for (finish in finishes) {
                    val mean = painted(card, finish, width, height).map { oklabDistance(Color(it), card.flat) }.average()
                    assertTrue("$finish on ${card.name}, $width by $height, moves the card by $mean only", mean >= Seen)
                }
            }
        }
    }

    @Test
    fun `the three finishes are three pictures, on every ground`() {
        for (card in colours + surfaces) {
            for ((width, height) in sizes) {
                val pictures = finishes.associateWith { painted(card, it, width, height) }
                for (first in finishes) {
                    for (second in finishes.filter { it.ordinal > first.ordinal }) {
                        val one = pictures.getValue(first)
                        val other = pictures.getValue(second)
                        val mean = one.indices.map { oklabDistance(Color(one[it]), Color(other[it])) }.average()
                        assertTrue(
                            "$first and $second on ${card.name}, $width by $height, are $mean apart only",
                            mean >= Seen
                        )
                    }
                }
            }
        }
    }

    @Test
    fun `on a colour the aurora is told from the glow at a glance`() {
        // The two that were mistaken for each other: Glow is depth, a light over a ground that
        // deepens; an aurora deepens nothing. On green, terracotta and ochre they stood 0.05
        // apart, card for card, when the aurora's second corner was the colour made deeper.
        for (card in colours) {
            for ((width, height) in sizes) {
                val glow = painted(card, WidgetFinish.GLOW, width, height)
                val aurora = painted(card, WidgetFinish.AURORA, width, height)
                val mean = glow.indices.map { oklabDistance(Color(glow[it]), Color(aurora[it])) }.average()
                assertTrue("Glow and Aurora on ${card.name}, $width by $height, are $mean apart only", mean >= 2 * Seen)
            }
        }
    }

    @Test
    fun `a finish is one picture at every opacity, and the opacity only thins it`() {
        for (card in colours + surfaces) {
            for (finish in finishes) {
                val solid = card.ground(finish)
                // Either side of the opacity where the card stops being its inks' ground.
                assertEquals(solid, card.ground(finish, InkTrustFloorPct))
                assertEquals(solid, card.ground(finish, InkTrustFloorPct - 1))
                assertEquals(solid, card.ground(finish, 1))
            }
        }
        val ground = checkNotNull(colours.first().ground(WidgetFinish.AURORA))
        val whole = pixels(GroundPainter.paintGround(ground, 400, 200, alpha = 1f))
        val thin = pixels(GroundPainter.paintGround(ground, 400, 200, alpha = 0.4f))
        for (i in whole.indices step 7) {
            val full = Color(whole[i])
            val thinned = Color(thin[i])
            assertEquals(0.4f, thinned.alpha, 0.01f)
            // The same colour under the alpha: 8 bits premultiplied by 0.4 leave it a few levels' play.
            assertTrue(abs(thinned.red - full.red) < 0.02f)
            assertTrue(abs(thinned.green - full.green) < 0.02f)
            assertTrue(abs(thinned.blue - full.blue) < 0.02f)
        }
    }

    @Test
    fun `a flat card, a sky with nothing to draw and a card with no ground left have nothing to paint`() {
        val card = colours.first()
        assertNull(card.ground(WidgetFinish.FLAT))
        val dusk = SkyPalette.Vivid.gradient(sunAltitudeDeg = 2.0)
        for (finish in finishes) {
            assertNull(card.ground(finish, opacityPct = 0))
            // A sky with no report yet is the system's card, which this look did not finish.
            val look = WidgetLook(background = WidgetBackground.SKY, finish = finish)
            assertNull(widgetFinishedGround(look, WidgetBackground.SKY, card.schemes, night = false))
            // The sky takes Glow and Glass (DESIGN §2.8); an aurora kept from another ground is
            // the plain sky, which the sky's own bitmap paints.
            val finished = widgetFinishedGround(look, WidgetBackground.SKY, card.schemes, night = false, sky = dusk)
            if (finish in SkyFinishes) assertNotNull(finish.name, finished) else assertNull(finish.name, finished)
        }
    }

    /** The skies of a day and a night, both tables: what the sky card's finishes are seen on. */
    private val skies: List<Pair<String, SkyGradient>> = SkyPalette.entries.flatMapIndexed { index, table ->
        listOf(
            "dawn" to table.gradient(sunAltitudeDeg = 1.0),
            "morning" to table.gradient(sunAltitudeDeg = 9.0, cloudPct = 10),
            "noon" to table.gradient(sunAltitudeDeg = 40.0),
            "overcast noon" to table.gradient(sunAltitudeDeg = 40.0, cloudPct = 100),
            "rain" to table.gradient(sunAltitudeDeg = 20.0, cloudPct = 100, precipPct = 100),
            "golden hour" to table.gradient(sunAltitudeDeg = 2.0),
            "blue hour" to table.gradient(sunAltitudeDeg = -4.0),
            "moonlit night" to table.gradient(sunAltitudeDeg = -40.0, moonIllumination = 1.0, moonAltitudeDeg = 40.0),
            "night" to table.gradient(sunAltitudeDeg = -40.0)
        ).map { (name, gradient) -> "${if (index == 0) "paper" else "vivid"} $name" to gradient }
    }

    private fun paintedSky(finish: WidgetFinish, sky: SkyGradient, width: Int, height: Int): IntArray {
        val look = WidgetLook(background = WidgetBackground.SKY, finish = finish)
        val ground = widgetFinishedGround(look, WidgetBackground.SKY, colours.first().schemes, night = false, sky = sky)
            ?: com.callbackdev.chiaro.ui.theme.widgetSkyGround(WidgetFinish.FLAT, sky, SkyInks, SkyInkContrast)
        return pixels(GroundPainter.paintGround(ground, width, height, alpha = 1f))
    }

    @Test
    fun `on the sky the glow and the glass are each a picture of their own`() {
        // The plain sky, the glow and the glass, two by two: told apart over the whole card, the
        // bar every card's finishes clear (5 dic 2026, DESIGN §2.8).
        for ((name, sky) in skies) {
            for ((width, height) in sizes) {
                val pictures = SkyFinishes.associateWith { paintedSky(it, sky, width, height) }
                for (first in SkyFinishes) {
                    for (second in SkyFinishes.filter { it.ordinal > first.ordinal }) {
                        val one = pictures.getValue(first)
                        val other = pictures.getValue(second)
                        val mean = one.indices.map { oklabDistance(Color(one[it]), Color(other[it])) }.average()
                        assertTrue("$first and $second on the $name sky, $width by $height, are $mean apart only", mean >= Seen)
                    }
                }
            }
        }
    }

    @Test
    fun `the thread's three pieces are the strip's own ends and run`() {
        val width = 890
        val radius = 28 * 2.625f
        val stroke = 2.625f
        for (top in listOf(true, false)) {
            val edge = WidgetGround.Edge(Color.White.copy(alpha = 0.26f), top)
            val strip = GroundPainter.paintEdge(edge, width, radius, stroke, alpha = 1f)
            val thread = GroundPainter.paintThread(edge, width, radius, stroke, alpha = 1f)
            val corner = thread.start.width
            assertEquals(corner, thread.end.width)
            assertEquals(setOf(strip.height), setOf(thread.start.height, thread.run.height, thread.end.height))

            fun slice(from: Int, columns: Int) = pixels(Bitmap.createBitmap(strip, from, 0, columns, strip.height))
            assertSamePicture(pixels(thread.start), slice(0, corner))
            assertSamePicture(pixels(thread.end), slice(width - corner, corner))
            // Every column of the run is the one the launcher stretches.
            val run = pixels(thread.run)
            for (x in corner until width - corner step 37) {
                val column = slice(x, 1)
                assertSamePicture(IntArray(column.size) { run[it * thread.run.width] }, column)
            }
            assertTrue(run.any { Color(it).alpha > 0f })
        }
    }

    @Test
    fun `the thread weighs less than the ground it lies on`() {
        // A four-by-two card on a 2.6 density phone whose launcher rounds its cards by 28 dp.
        val width = (340 * 2.625f).roundToInt()
        val height = (189 * 2.625f).roundToInt()
        val glass = checkNotNull(colours.first().ground(WidgetFinish.GLASS))
        val ground = GroundPainter.paintGround(glass, width, height, alpha = 1f)
        val edge = checkNotNull(glass.edge)
        val strip = GroundPainter.paintEdge(edge, width, 28 * 2.625f, 2.625f, alpha = 1f)
        val thread = GroundPainter.paintThread(edge, width, 28 * 2.625f, 2.625f, alpha = 1f)
        val pieces = thread.start.byteCount + thread.run.byteCount + thread.end.byteCount
        // The whole strip is why the thread is carried in pieces: it outweighs the ground.
        assertTrue(strip.byteCount > ground.byteCount)
        assertTrue(pieces < ground.byteCount / 2)
        assertTrue(pieces < strip.byteCount / 5)
    }

    @Test
    fun `a card narrower than two corners still gets a thread that fits it`() {
        val edge = WidgetGround.Edge(Color.White.copy(alpha = 0.26f), top = true)
        val thread = GroundPainter.paintThread(edge, widthPx = 40, radiusPx = 56f, strokePx = 2f, alpha = 1f)
        assertTrue(thread.start.width + thread.end.width <= 40)
    }

    /**
     * The same pixels, to a level of alpha or two: the antialiasing of the same curve rounds a
     * coverage differently in a strip of another width (32 against 33 of 255, at one pixel).
     */
    private fun assertSamePicture(actual: IntArray, expected: IntArray) {
        assertEquals(expected.size, actual.size)
        for (i in actual.indices) {
            val one = actual[i]
            val other = expected[i]
            val alphaApart = abs((one ushr 24) - (other ushr 24))
            val inkApart = one ushr 24 > 0 && one and 0xFFFFFF != other and 0xFFFFFF
            if (alphaApart > 2 || inkApart) {
                assertEquals("pixel $i", Integer.toHexString(other), Integer.toHexString(one))
            }
        }
    }

    private companion object {
        /**
         * The least a card must change on average, pixel by pixel, to be another card: one and a
         * half times the 0.02 an eye tells apart side by side, over the whole card.
         */
        const val Seen = 0.03
    }
}
