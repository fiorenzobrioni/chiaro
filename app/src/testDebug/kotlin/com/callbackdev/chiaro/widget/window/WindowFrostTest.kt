package com.callbackdev.chiaro.widget.window

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.readme.MilanRecording
import com.callbackdev.chiaro.ui.format.Formats
import com.callbackdev.chiaro.widget.WidgetKind
import com.callbackdev.chiaro.widget.WidgetModel
import java.time.LocalDateTime
import java.util.Locale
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

/**
 * The frost on the window's glass (Fase 19.4, 1 dic 2026): on a night the morning's frost
 * whitens the glass, the picture's edge white and «Frosty glass from …» written on it, from the
 * evening until the frost is over; on by default, never behind the clouds, never by day.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w384dp-h832dp-xhdpi")
class WindowFrostTest {

    private val app: Application = ApplicationProvider.getApplicationContext()

    /** The recording at [hour] on its own day, its rows mild until 03:00 the next morning and
     * +2 under a clear sky in a calm from then to ten: the glass whitens at 03:00. */
    private fun frosty(hour: Int): WidgetModel {
        val model = MilanRecording.widget(app, WidgetKind.WINDOW)
        val content = checkNotNull(model.content)
        val day = content.now.toLocalDate()
        val rows = content.report.hourly.map {
            val frost = it.time.toLocalDate() == day.plusDays(1) && it.time.hour in 3..9
            it.copy(tempC = if (frost) 2.0 else 8.0, cloudCoverPct = 0, windKph = 4.0)
        }
        return model.copy(content = content.copy(now = day.atTime(hour, 0), report = content.report.copy(hourly = rows)))
    }

    private val threeAm: LocalDateTime
        get() = checkNotNull(MilanRecording.widget(app, WidgetKind.WINDOW).content).now.toLocalDate().plusDays(1).atTime(3, 0)

    @Test
    fun `a frosty night is on the glass from the evening, and says from when`() {
        val frost = checkNotNull(WindowSky.of(frosty(hour = 21))?.frost)
        assertEquals(threeAm, frost.from)
        assertFalse(frost.ongoing)
        val clock = Formats.timeFormatter(android.text.format.DateFormat.is24HourFormat(app), Locale.getDefault())
        assertEquals("Frosty glass from ${threeAm.format(clock)}", WindowPainter.frostNote(app, frost))
        // At five the frost is on the glass: the note says so, without an hour.
        val now = checkNotNull(WindowFrost.of(frosty(hour = 21).content!!.report.hourly, threeAm.plusHours(2)))
        assertTrue(now.ongoing)
        assertEquals("Frosty glass", WindowPainter.frostNote(app, now))
    }

    @Test
    fun `on by default, and nowhere when switched off, behind the clouds, or by day`() {
        val night = frosty(hour = 21)
        assertTrue(night.look.windowFrost)
        assertNotNull(WindowSky.of(night)?.frost)
        assertNull(WindowSky.of(night.copy(look = night.look.copy(windowFrost = false)))?.frost)
        assertNull(WindowSky.of(night.copy(look = night.look.copy(windowBareSky = true)))?.frost)
        // At two in the afternoon the night's frost is a forecast hours ahead of the sky it
        // would stand on: not drawn.
        assertNull(WindowSky.of(frosty(hour = 14))?.frost)
    }

    /** The review of 2 dic 2026: the note is painted into the picture, so the picture says it to
     * a reader who listens; without frost the picture says nothing, as before. */
    @OptIn(androidx.glance.appwidget.ExperimentalGlanceRemoteViewsApi::class)
    @Test
    fun `the frost's note is the picture's description, for TalkBack`() {
        fun descriptions(model: WidgetModel): List<String> {
            val composed = kotlinx.coroutines.runBlocking {
                androidx.glance.appwidget.GlanceRemoteViews().compose(app, DpSize(340.dp, 189.dp)) {
                    WindowWidgetContent(model, com.callbackdev.chiaro.widget.widgetSchemes(app, model.settings.dynamicColor, model.settings.palette), null)
                }
            }
            val view = composed.remoteViews.apply(app, android.widget.FrameLayout(app))
            val found = ArrayList<String>()
            fun walk(v: android.view.View) {
                if (v is android.widget.ImageView) v.contentDescription?.let { found += it.toString() }
                if (v is android.view.ViewGroup) for (i in 0 until v.childCount) walk(v.getChildAt(i))
            }
            walk(view)
            return found
        }
        val night = frosty(hour = 21)
        val note = WindowPainter.frostNote(app, checkNotNull(WindowSky.of(night)?.frost))
        assertTrue(descriptions(night).toString(), note in descriptions(night))
        assertFalse(note in descriptions(night.copy(look = night.look.copy(windowFrost = false))))
    }

    @Test
    fun `the glass is white at its corners, and the caption's strip stays clear`() {
        val night = frosty(hour = 21)
        val size = DpSize(340.dp, 189.dp)
        val plan = windowPlan(size, 1f, night.moments.size, warning = false)
        val at = night.content!!.now.atZone(night.zone).toInstant()
        val white = checkNotNull(WindowPainter.paint(app, night, size, plan, at, gpu = false))
        val plain = checkNotNull(WindowPainter.paint(app, night.copy(look = night.look.copy(windowFrost = false)), size, plan, at, gpu = false))
        assertTrue("frost drawn", white.frost)
        assertFalse("frost switched off", plain.frost)
        fun luminance(picture: WindowPicture, x: Int, y: Int) = Color(picture.bitmap.getPixel(x, y)).luminance()
        val density = app.resources.displayMetrics.density
        val corner = (6 * density).toInt()
        val whiteCorner = luminance(white, corner, corner)
        val plainCorner = luminance(plain, corner, corner)
        assertTrue("the corner: $plainCorner → $whiteCorner", whiteCorner > plainCorner + 0.2f)
        val skyH = (plan.skyHeight.value * density).toInt()
        val caption = skyH - (20 * density).toInt()
        assertEquals(luminance(plain, white.bitmap.width / 2, caption), luminance(white, white.bitmap.width / 2, caption), 0.001f)
    }
}
