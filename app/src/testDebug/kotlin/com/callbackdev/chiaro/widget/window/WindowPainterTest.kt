package com.callbackdev.chiaro.widget.window

import android.app.Application
import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.domain.sky.AstronomyEngine
import com.callbackdev.chiaro.domain.sky.SkyBody
import com.callbackdev.chiaro.readme.MilanRecording
import com.callbackdev.chiaro.ui.components.BodyRadius
import com.callbackdev.chiaro.ui.components.EdgeInset
import com.callbackdev.chiaro.ui.components.StarMark
import com.callbackdev.chiaro.ui.components.bodyAcross
import com.callbackdev.chiaro.ui.components.starPlace
import com.callbackdev.chiaro.ui.theme.WidgetFinish
import com.callbackdev.chiaro.widget.WidgetEdgeStroke
import com.callbackdev.chiaro.widget.WidgetKind
import java.io.File
import kotlin.math.ceil
import kotlin.math.roundToInt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The window's picture on the recorded Milan, by night and by day, through the shader where
 * the environment lets it draw and through the plain fallback on request. Saved under
 * `CHIARO_RENDER_DIR` when that is set, so the card can be looked at on a machine with no
 * device (as the sky's pixel tests are).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w384dp-h832dp-xhdpi")
class WindowPainterTest {

    /** A window, as the sky's pixel tests have one: the hardware renderer draws into its
     * image only inside the graphics environment an activity's window sets up. */
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val app: Application = ApplicationProvider.getApplicationContext()
    private val size = DpSize(340.dp, 189.dp)

    private fun luminanceAt(bitmap: Bitmap, x: Int, y: Int): Float {
        val p = bitmap.getPixel(x.coerceIn(0, bitmap.width - 1), y.coerceIn(0, bitmap.height - 1))
        return Color(((p shr 16) and 0xFF) / 255f, ((p shr 8) and 0xFF) / 255f, (p and 0xFF) / 255f).luminance()
    }

    private fun save(name: String, bitmap: Bitmap) {
        System.getenv("CHIARO_RENDER_DIR")?.let { dir ->
            File(dir).apply { mkdirs() }.resolve("$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    @Test
    fun `at night the window turns to the moon and draws it where the stars' camera puts it`() {
        val at = MilanRecording.night
        val model = MilanRecording.widget(app, WidgetKind.WINDOW, at)
        val plan = windowPlan(size, 1f, model.moments.size, warning = false)
        val picture = checkNotNull(WindowPainter.paint(app, model, size, plan, at))
        save("widget-window-night", picture.bitmap)
        val density = app.resources.displayMetrics.density
        assertEquals((size.width.value * density).roundToInt(), picture.bitmap.width)
        assertEquals((size.height.value * density).roundToInt(), picture.bitmap.height)
        assertTrue(picture.night)
        // Full night: the picture is drawn for the hour's middle, thirty minutes on.
        val drawAt = at.plusSeconds(30 * 60)
        assertEquals(drawAt, picture.drawnAt)
        val coords = MilanRecording.city.coordinates
        val moonAltitude = AstronomyEngine.moonAltitude(drawAt, coords)
        assertTrue("the moon is up that evening", moonAltitude > WindowPainter.MoonFacingFloorDeg)
        assertEquals(AstronomyEngine.bodyAzimuth(SkyBody.MOON, drawAt, coords), picture.facingDeg, 1e-9)
        // The moon stands in the middle column, at its altitude in the stars' camera: a bright disc there.
        val spot = starPlace(StarMark(0f, moonAltitude.toFloat(), 1f, 0f, 0f), picture.bitmap.width, picture.bitmap.height)!!
        val moon = luminanceAt(picture.bitmap, spot.first.roundToInt(), spot.second.roundToInt())
        val corner = luminanceAt(picture.bitmap, 12, 12)
        assertTrue("the moon ($moon) outshines the sky's corner ($corner)", moon > corner * 3f && moon > 0.5f)
        // The moon is named on the disc, so the caption will leave its number to it.
        assertTrue(picture.moonNamed)
    }

    @Test
    fun `by day the window faces the equator and draws no stars`() {
        val at = MilanRecording.now
        val model = MilanRecording.widget(app, WidgetKind.WINDOW, at)
        val plan = windowPlan(size, 1f, model.moments.size, warning = false)
        val picture = checkNotNull(WindowPainter.paint(app, model, size, plan, at))
        save("widget-window-day", picture.bitmap)
        assertFalse(picture.night)
        assertEquals(180.0, picture.facingDeg, 1e-9)
        // By day the picture is drawn for now, and names no moon.
        assertEquals(at, picture.drawnAt)
        assertFalse(picture.moonNamed)
        // An overcast noon: a light sky, not a night.
        assertTrue(luminanceAt(picture.bitmap, picture.bitmap.width / 2, 20) > 0.2f)
    }

    /**
     * By day the sun stands on the hero's band, and the band is the picture above the
     * caption's strip (committente, 22 ott 2026): a low sun of the afternoon is drawn over
     * the words, not in them. A notification's picture carries no words, and its band is the
     * whole picture, so the same sun stands lower there.
     */
    @Test
    fun `by day a low sun stands above the caption's strip, and lower where there is no caption`() {
        val at = java.time.Instant.parse("2026-09-25T15:30:00Z") // 17:30 in Milan, a clear late afternoon
        val coords = MilanRecording.city.coordinates
        val altitude = AstronomyEngine.sunAltitude(at, coords)
        assertTrue("a low sun: $altitude", altitude > WindowPainter.WindowAltLowDeg && altitude < 25.0)
        val model = MilanRecording.widget(app, WidgetKind.WINDOW, at)
        val plan = windowPlan(size, 1f, model.moments.size, warning = false)
        val card = checkNotNull(WindowPainter.paint(app, model, size, plan, at))
        save("widget-window-afternoon", card.bitmap)
        assertFalse(card.night)
        val density = app.resources.displayMetrics.density
        val w = card.bitmap.width
        val skyH = card.bitmap.height
        val r = BodyRadius.value * density
        val inset = w * EdgeInset
        val x = inset + (w - 2 * inset) * bodyAcross(AstronomyEngine.sunAzimuth(at, coords), southern = false)
        val up = (altitude / 60.0).toFloat()
        // On the card the band ends where the caption's strip begins: the disc is above it.
        val strip = skyH - 70f * density
        val yCard = r + (strip - 2 * r) * (1f - up)
        assertTrue("the sun ($yCard) stands above the strip ($strip)", yCard + r < strip)
        val disc = luminanceAt(card.bitmap, x.roundToInt(), yCard.roundToInt())
        val beside = luminanceAt(card.bitmap, (x + 120f * density).roundToInt().coerceAtMost(w - 1), yCard.roundToInt())
        assertTrue("the disc ($disc) outshines the sky beside it ($beside)", disc > 0.6f && disc > beside * 1.2f)
        // With no words on the picture the band is the whole of it, and the sun stands in the strip's place.
        val sky = checkNotNull(WindowSky.of(model))
        val bare = WindowPainter.paintSky(app, sky, w, skyH, skyH, at, density, names = false)
        save("widget-window-afternoon-no-caption", bare.bitmap)
        val yWhole = r + (skyH - 2 * r) * (1f - up)
        assertTrue("without a caption the sun stands lower ($yWhole) than with one ($yCard)", yWhole > yCard + 20f * density)
        val discWhole = luminanceAt(bare.bitmap, x.roundToInt(), yWhole.roundToInt())
        val above = luminanceAt(bare.bitmap, x.roundToInt(), yCard.roundToInt())
        assertTrue("the disc ($discWhole) is where the whole band puts it, not where the card's does ($above)", discWhole > above * 1.2f)
    }

    @Test
    fun `the plain fallback draws the gradient, the stars and the moon with no shader`() {
        val at = MilanRecording.night
        val model = MilanRecording.widget(app, WidgetKind.WINDOW, at)
        val plan = windowPlan(size, 1f, model.moments.size, warning = false)
        val picture = checkNotNull(WindowPainter.paint(app, model, size, plan, at, gpu = false))
        save("widget-window-night-fallback", picture.bitmap)
        assertFalse(picture.gpu)
        assertTrue(picture.night)
        val moonAltitude = AstronomyEngine.moonAltitude(picture.drawnAt, MilanRecording.city.coordinates)
        val spot = starPlace(StarMark(0f, moonAltitude.toFloat(), 1f, 0f, 0f), picture.bitmap.width, picture.bitmap.height)!!
        assertTrue(luminanceAt(picture.bitmap, spot.first.roundToInt(), spot.second.roundToInt()) > 0.5f)
    }

    @Test
    fun `the tall card's picture keeps the sky over the rows' ground`() {
        val tall = DpSize(340.dp, 293.dp)
        val at = MilanRecording.now
        val model = MilanRecording.widget(app, WidgetKind.WINDOW, at)
        val plan = windowPlan(tall, 1f, model.moments.size, warning = false)
        assertTrue(plan.momentRows > 0)
        val picture = checkNotNull(WindowPainter.paint(app, model, tall, plan, at))
        val density = app.resources.displayMetrics.density
        assertEquals((tall.height.value * density).roundToInt(), picture.bitmap.height)
        val skyH = (plan.skyHeight.value * density).roundToInt()
        // Under the picture the ground is darker than the sky above it.
        assertTrue(luminanceAt(picture.bitmap, 40, skyH + 20) < luminanceAt(picture.bitmap, 40, 20))
    }

    /**
     * The names in the canvas' one ink (committente, 5 dic 2026, §3.6): the moon's name reaches
     * full white in its glyphs' cores. At 85% it could not, over any ground: 0.85 of white and
     * 0.15 of the night is under 0.94 in every channel.
     */
    @Test
    fun `the moon's name is written in full white`() {
        val at = MilanRecording.night
        val model = MilanRecording.widget(app, WidgetKind.WINDOW, at)
        val plan = windowPlan(size, 1f, model.moments.size, warning = false)
        val picture = checkNotNull(WindowPainter.paint(app, model, size, plan, at))
        assertTrue(picture.moonNamed)
        val bitmap = picture.bitmap
        val moonAltitude = AstronomyEngine.moonAltitude(picture.drawnAt, MilanRecording.city.coordinates)
        val (mx, my) = starPlace(StarMark(0f, moonAltitude.toFloat(), 1f, 0f, 0f), bitmap.width, bitmap.height)!!
        val density = app.resources.displayMetrics.density
        // The name's line beside the disc, the disc itself left out.
        val clear = 2f * BodyRadius.value * density
        var brightest = 0
        for (y in (my - 12f * density).roundToInt()..(my + 12f * density).roundToInt()) {
            for (x in 0 until bitmap.width) {
                if (kotlin.math.abs(x - mx) < clear) continue
                val p = bitmap.getPixel(x, y.coerceIn(0, bitmap.height - 1))
                brightest = maxOf(brightest, minOf((p shr 16) and 0xFF, (p shr 8) and 0xFF, p and 0xFF))
            }
        }
        assertTrue("the name's brightest pixel is $brightest of 255", brightest >= 245)
    }

    /**
     * The window's Glass (committente, 5 dic 2026, DESIGN §2.8): the thread along the top edge,
     * lighter than the picture under it, and not one pixel repainted under the corner's strip.
     */
    @Test
    fun `the window's glass is a thread along its top edge and repaints nothing under it`() {
        for ((name, at) in listOf("day" to MilanRecording.now, "night" to MilanRecording.night)) {
            val model = MilanRecording.widget(app, WidgetKind.WINDOW, at)
            val plan = windowPlan(size, 1f, model.moments.size, warning = false)
            val flat = checkNotNull(WindowPainter.paint(app, model, size, plan, at)).bitmap
            val glassModel = model.copy(look = model.look.copy(finish = WidgetFinish.GLASS))
            val glass = checkNotNull(WindowPainter.paint(app, glassModel, size, plan, at)).bitmap
            save("widget-window-glass-$name", glass)
            val middle = flat.width / 2
            assertTrue(
                "$name: the thread is lighter than the sky at the top edge",
                luminanceAt(glass, middle, 0) > luminanceAt(flat, middle, 0)
            )
            val density = app.resources.displayMetrics.density
            val radius = app.resources.getDimension(android.R.dimen.system_app_widget_background_radius)
            val strip = ceil(radius + WidgetEdgeStroke.value * density).toInt()
            for (y in strip until flat.height step 3) {
                for (x in 0 until flat.width step 3) {
                    assertEquals("$name: the picture at $x, $y", flat.getPixel(x, y), glass.getPixel(x, y))
                }
            }
        }
    }

    /** In twilight the stars are out but the sky still moves in minutes: the picture is for now. */
    @Test
    fun `in twilight the window is drawn for now, not for the hour's middle`() {
        val at = java.time.Instant.parse("2026-09-25T18:00:00Z") // 20:00 in Milan, the sun under −6° and over −12°
        val coords = MilanRecording.city.coordinates
        val sun = AstronomyEngine.sunAltitude(at, coords)
        assertTrue("twilight: $sun", sun < -6.0 && sun > WindowPainter.FullNightSunDeg)
        val model = MilanRecording.widget(app, WidgetKind.WINDOW, at)
        val plan = windowPlan(size, 1f, model.moments.size, warning = false)
        val picture = checkNotNull(WindowPainter.paint(app, model, size, plan, at))
        assertTrue(picture.night)
        assertEquals(at, picture.drawnAt)
    }

    /** «Behind the clouds»: the overcast noon becomes a blue sky, and the picture says which it is. */
    @Test
    fun `behind the clouds the overcast noon is a blue sky, and the picture says so`() {
        val at = MilanRecording.now
        val model = MilanRecording.widget(app, WidgetKind.WINDOW, at)
        val plan = windowPlan(size, 1f, model.moments.size, warning = false)
        val clouded = checkNotNull(WindowPainter.paint(app, model, size, plan, at))
        val bare = checkNotNull(WindowPainter.paint(app, model.copy(look = model.look.copy(windowBareSky = true)), size, plan, at))
        save("widget-window-bare", bare.bitmap)
        assertFalse(clouded.bare)
        assertTrue(bare.bare)
        fun blueness(bitmap: Bitmap, x: Int, y: Int): Float {
            val p = bitmap.getPixel(x, y)
            return ((p and 0xFF) - ((p shr 16) and 0xFF)) / 255f
        }
        val x = bare.bitmap.width / 2
        val y = bare.bitmap.height / 3
        assertTrue(
            "a clear sky is bluer than an overcast one: ${blueness(bare.bitmap, x, y)} over ${blueness(clouded.bitmap, x, y)}",
            blueness(bare.bitmap, x, y) > blueness(clouded.bitmap, x, y) + 0.1f
        )
    }
}
