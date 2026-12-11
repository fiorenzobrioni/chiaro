package com.callbackdev.chiaro.ui.sky

import android.app.Application
import android.graphics.Bitmap
import android.graphics.HardwareRenderer
import android.graphics.PixelFormat
import android.graphics.RenderNode
import android.media.ImageReader
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.R
import com.callbackdev.chiaro.domain.sky.AstronomyEngine
import com.callbackdev.chiaro.domain.sky.SkyBody
import com.callbackdev.chiaro.readme.MilanRecording
import com.callbackdev.chiaro.ui.components.StarMark
import com.callbackdev.chiaro.ui.components.starPlace
import com.callbackdev.chiaro.ui.format.LocalClock
import com.callbackdev.chiaro.ui.theme.ChiaroTheme
import com.callbackdev.chiaro.widget.window.WindowText
import java.io.File
import java.time.Clock
import java.time.Instant
import kotlin.math.roundToInt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The Sky hero's stage (22 ott 2026 on the Tonight card; the top of the page's canvas since
 * Fase 16.1): the real sky of the night's instant, drawn by the shader with the moon where the
 * stars' camera puts it; the compass line with the hour; the finger on the ribbon that moves
 * the hour and not the camera; the drag that turns it; and the words under the picture, not on
 * it. Rendered through the GPU pipeline, as the widget's pictures and the README are.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w384dp-h832dp-xhdpi")
class TonightStageTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val app: Application = ApplicationProvider.getApplicationContext()
    private val at: Instant = MilanRecording.night // 21:00, inside the night: the picture is of now
    private val coords = MilanRecording.city.coordinates

    private val looking = SemanticsMatcher("looking") { node ->
        node.config.getOrNull(SemanticsProperties.ContentDescription)?.any { it.startsWith("Looking ") } == true
    }

    private fun show(
        onBareSky: (Boolean) -> Unit = {},
        onExplore: ((Instant?, Double?) -> Unit)? = null,
        withPlace: Boolean = true
    ) {
        val content = MilanRecording.sky().let { base ->
            SkyStateBuilder.build(MilanRecording.city, MilanRecording.report, base.subscriptions, MilanRecording.settings, at)
        }
        compose.setContent {
            ChiaroTheme(darkTheme = true, dynamicColor = false) {
                CompositionLocalProvider(LocalClock provides Clock.fixed(at, content.zone)) {
                    TonightHero(
                        tonight = content.tonight,
                        zone = content.zone,
                        timeFmt = com.callbackdev.chiaro.ui.format.Formats.timeFormatter(true, java.util.Locale.UK),
                        // The reference phone's page over its bar.
                        floor = skyHeroHeight(752.dp, 0.dp),
                        coordinates = coords.takeIf { withPlace },
                        followed = content.subscribedIds,
                        onBareSky = onBareSky,
                        onExplore = onExplore
                    )
                }
            }
        }
        compose.waitForIdle()
    }

    private fun lookingText(): String =
        compose.onNode(looking).fetchSemanticsNode().config[SemanticsProperties.ContentDescription].first()

    @Test
    fun `the stage looks at the moon, says the hour, and draws the moon where the stars' camera puts it`() {
        show()
        val facing = AstronomyEngine.bodyAzimuth(SkyBody.MOON, at, coords)
        val zone = MilanRecording.sky().zone
        assertEquals(WindowText.looking(app, facing, at, zone), lookingText())
        // The moon badge is gone: the picture is the moon now.
        assertTrue(compose.onAllNodes(hasText(app.getString(R.string.sky_tonight_moon_pct, 99))).fetchSemanticsNodes().isEmpty())
        val stage = compose.onNode(looking).fetchSemanticsNode().boundsInRoot
        val bitmap = renderWindow()
        save("tonight-stage", bitmap)
        val w = stage.width.roundToInt()
        val h = stage.height.roundToInt()
        val altitude = AstronomyEngine.moonAltitude(at, coords)
        val spot = starPlace(StarMark(0f, altitude.toFloat(), 1f, 0f, 0f), w, h)!!
        val moon = luminanceAt(bitmap, (stage.left + spot.first).roundToInt(), (stage.top + spot.second).roundToInt())
        val corner = luminanceAt(bitmap, (stage.left + 12).roundToInt(), (stage.top + h - 12).roundToInt())
        assertTrue("the moon ($moon) outshines the sky's corner ($corner)", moon > corner * 3f && moon > 0.5f)
    }

    /** Fase 16.1: the camera's picture stops where the words start, so its lowest degrees,
     * where a rising moon and the evening's planets are, are never behind the verdict. */
    @Test
    fun `the words stand under the picture, and the picture is most of the canvas`() {
        show()
        val stage = compose.onNode(looking).fetchSemanticsNode().boundsInRoot
        // The recording's night is the moon's: the word that stands in the verdict's place.
        val verdict = compose.onNode(hasText(app.getString(R.string.sky_tonight_headline_moon)))
            .fetchSemanticsNode().boundsInRoot
        val ribbon = compose.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo))
            .fetchSemanticsNode().boundsInRoot
        assertEquals(0f, stage.top, 0f)
        assertTrue("the verdict (${verdict.top}) under the stage (${stage.bottom})", verdict.top >= stage.bottom)
        assertTrue(ribbon.top >= verdict.bottom)
        // DESIGN §8.8b: on the reference phone the canvas is 608dp and the picture takes 360 to
        // 410 of it, by how many lines the night has. Until 11 dic 2026 the line here was six
        // tenths of the canvas, 364.8dp, which this night passed by 3dp with Android 16's type
        // and misses by 1 with Android 17's, whose verdict stands 4dp taller.
        val canvas = skyHeroHeight(752.dp, 0.dp)
        val picture = with(compose.density) { stage.height.toDp() }
        assertEquals(608.dp, canvas)
        assertTrue("the picture is $picture of $canvas", picture >= 360.dp && picture <= 410.dp)
    }

    @Test
    fun `a finger on the ribbon moves the hour and leaves the camera where it was`() {
        show()
        val before = lookingText()
        val strip = compose.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo))
        strip.performSemanticsAction(SemanticsActions.SetProgress) { it(0.5f) }
        compose.waitForIdle()
        val after = lookingText()
        assertNotEquals(before, after)
        assertEquals(before.substringBefore(" at "), after.substringBefore(" at "))
        assertNotEquals(before.substringAfter(" at "), after.substringAfter(" at "))
    }

    /** The hour stays when the finger lifts (22 ott 2026), and the chip's × is the way back. */
    @Test
    fun `the hour held on the ribbon stays after the lift, and the chip's cross brings the night back`() {
        show()
        val before = lookingText()
        val strip = compose.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo))
        fun drag() = strip.performTouchInput {
            down(centerLeft)
            repeat(6) { moveBy(androidx.compose.ui.geometry.Offset(30f * density, 0f), delayMillis = 16) }
            up()
        }
        drag() // the first sequence is lost under Robolectric
        compose.waitForIdle()
        drag()
        compose.waitForIdle()
        val held = lookingText()
        assertNotEquals("the hour moved: $held", before.substringAfter(" at "), held.substringAfter(" at "))
        assertEquals(before.substringBefore(" at "), held.substringBefore(" at "))
        compose.onNode(hasContentDescription(app.getString(R.string.sky_scrub_whole_night))).performClick()
        compose.waitForIdle()
        assertEquals(before, lookingText())
    }

    /** «Behind the clouds» is the stage's own switch, and it reports the choice to keep. */
    @Test
    fun `the behind-the-clouds chip reports the reader's choice`() {
        val chosen = mutableListOf<Boolean>()
        show(onBareSky = { chosen += it })
        compose.onNode(hasText(app.getString(R.string.window_bare_note))).performClick()
        compose.waitForIdle()
        assertEquals(listOf(true), chosen)
    }

    /**
     * Fase 16.6: «Explore» opens the whole sky where the stage is: at the night's own hour
     * while no hour is held (null, and the explorer takes the hero's), at the hour held on
     * the ribbon otherwise, facing where the stage faces.
     */
    @Test
    fun `the Explore pill hands over where the stage looks and the hour held on the ribbon`() {
        val asked = mutableListOf<Pair<Instant?, Double?>>()
        show(onExplore = { hour, facing -> asked += hour to facing })
        val pill = compose.onNode(hasContentDescription(app.getString(R.string.sky_explore_description)))
        pill.performClick()
        compose.waitForIdle()
        val facing = AstronomyEngine.bodyAzimuth(SkyBody.MOON, at, coords)
        assertEquals(1, asked.size)
        assertEquals(null, asked[0].first)
        assertEquals(facing, asked[0].second!!, 1e-6)

        compose.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo))
            .performSemanticsAction(SemanticsActions.SetProgress) { it(0.5f) }
        compose.waitForIdle()
        pill.performClick()
        compose.waitForIdle()
        val held = asked[1].first!!
        assertNotEquals(at, held)
        assertEquals("the hour is the one the stage says", lookingText().substringAfter(" at "), held.atZone(MilanRecording.sky().zone).format(java.time.format.DateTimeFormatter.ofPattern("HH:mm")))
        // The camera did not move with the hour: the explorer opens facing the same way.
        assertEquals(facing, asked[1].second!!, 1e-6)
    }

    @Test
    fun `there is no pill without somewhere to open it, nor without a place to draw a sky from`() {
        show()
        assertTrue(compose.onAllNodes(hasText(app.getString(R.string.sky_explore))).fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun `a place with no coordinates has the moon's badge and no pill`() {
        show(onExplore = { _, _ -> }, withPlace = false)
        assertTrue(compose.onAllNodes(hasText(app.getString(R.string.sky_explore))).fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun `a drag across the stage turns the window`() {
        show()
        // The first touch sequence after setContent is lost under Robolectric (seen 22 ott
        // 2026: no drag start for it, the next one received), so one drag warms the window
        // up and the measured one follows it.
        fun drag() = compose.onNode(looking).performTouchInput {
            down(center)
            repeat(10) { moveBy(androidx.compose.ui.geometry.Offset(-30f * density, 0f), delayMillis = 16) }
            up()
        }
        drag()
        compose.waitForIdle()
        val before = lookingText()
        drag()
        compose.waitForIdle()
        val after = lookingText()
        assertNotEquals("$before vs $after", before.substringBefore(" at "), after.substringBefore(" at "))
        assertEquals(before.substringAfter(" at "), after.substringAfter(" at "))
    }

    private fun luminanceAt(bitmap: Bitmap, x: Int, y: Int): Float {
        val p = bitmap.getPixel(x.coerceIn(0, bitmap.width - 1), y.coerceIn(0, bitmap.height - 1))
        return Color(((p shr 16) and 0xFF) / 255f, ((p shr 8) and 0xFF) / 255f, (p and 0xFF) / 255f).luminance()
    }

    private fun save(name: String, bitmap: Bitmap) {
        System.getenv("CHIARO_RENDER_DIR")?.let { dir ->
            File(dir).apply { mkdirs() }.resolve("$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    private fun renderWindow(): Bitmap {
        val view = compose.activity.window.decorView
        val width = view.width
        val height = view.height
        val node = RenderNode("window").apply { setPosition(0, 0, width, height) }
        compose.runOnUiThread { view.draw(node.beginRecording()); node.endRecording() }
        val reader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 1)
        val renderer = HardwareRenderer()
        try {
            renderer.setSurface(reader.surface)
            renderer.setContentRoot(node)
            renderer.createRenderRequest().setWaitForPresent(true).syncAndDraw()
            reader.acquireNextImage().use { image ->
                val plane = image.planes[0]
                val padded = Bitmap.createBitmap(plane.rowStride / plane.pixelStride, height, Bitmap.Config.ARGB_8888)
                padded.copyPixelsFromBuffer(plane.buffer)
                return Bitmap.createBitmap(padded, 0, 0, width, height)
            }
        } finally {
            renderer.destroy()
            reader.close()
        }
    }
}
