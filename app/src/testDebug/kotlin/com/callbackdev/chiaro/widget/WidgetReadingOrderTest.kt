package com.callbackdev.chiaro.widget

import android.app.Activity
import android.app.Application
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.glance.appwidget.ExperimentalGlanceRemoteViewsApi
import androidx.glance.appwidget.GlanceRemoteViews
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.domain.placeZone
import com.callbackdev.chiaro.readme.MilanRecording
import com.callbackdev.chiaro.ui.format.LocalClock
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Clock

/**
 * The order a screen reader reads a card in: the place first on a card that writes it on top
 * (review, 7 dic 2026). A place drawn over the number's block was read last, because Android
 * hands a card's views to a screen reader sorted by where they stand and, at a tie, the taller
 * first ([RowLeading]). The cards are composed from the recording into the `RemoteViews` a
 * launcher receives, applied to a view attached to a window as the launcher's is, and read in
 * the order the platform gives an accessibility service.
 *
 * «At a glance» writes its place under its number since 11 dic 2026 ([NowHeroRow]), on one
 * row and over the hours, and is read as it is written: the number, then the place, then the
 * rest, the order its two-row card has always had.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w384dp-h832dp-xhdpi")
class WidgetReadingOrderTest {

    private val app: Application = ApplicationProvider.getApplicationContext()
    private val schemes by lazy {
        widgetSchemes(app, MilanRecording.settings.dynamicColor, MilanRecording.settings.palette)
    }
    private val place = MilanRecording.city.name

    @OptIn(ExperimentalGlanceRemoteViewsApi::class)
    private fun readingOrder(size: DpSize, content: @Composable () -> Unit): List<Read> {
        val clock = Clock.fixed(MilanRecording.now, placeZone(MilanRecording.report, MilanRecording.city))
        val composed = runBlocking {
            GlanceRemoteViews().compose(app, size) {
                CompositionLocalProvider(LocalClock provides clock) { content() }
            }
        }
        val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
        val root = FrameLayout(activity)
        activity.setContentView(root)
        val density = app.resources.displayMetrics.density
        root.addView(
            composed.remoteViews.apply(activity, root),
            FrameLayout.LayoutParams((size.width.value * density).toInt(), (size.height.value * density).toInt())
        )
        shadowOf(Looper.getMainLooper()).idle()
        val read = mutableListOf<Read>()
        fun walk(view: View) {
            if (view is TextView && view.text.isNotEmpty()) {
                val at = IntArray(2).also { view.getLocationInWindow(it) }
                val card = IntArray(2).also { root.getLocationInWindow(it) }
                // What a screen reader says: the description where there is one (the hero's
                // figures carry the whole temperature, its ring is a drawing, 8 dic 2026).
                read += Read((view.contentDescription ?: view.text).toString(), at[1] - card[1] + view.height)
            }
            if (view is ViewGroup) {
                val children = ArrayList<View>()
                view.addChildrenForAccessibility(children)
                children.forEach(::walk)
            }
        }
        walk(root)
        return read
    }

    /** A text as a screen reader is offered it, with where it ends in the card, in px. */
    private data class Read(val text: String, val bottom: Int)

    private val now get() = MilanRecording.widget(app, WidgetKind.NOW)
    private val words get() = MilanRecording.widget(app, WidgetKind.TEXT)

    @Test
    fun `a one-row card of words says the place first`() {
        val wide = DpSize(340.dp, 82.dp)
        val narrow = DpSize(159.dp, 82.dp)
        assertEquals(place, readingOrder(wide) { TextWidgetContent(words, schemes, null) }.first().text)
        assertEquals(place, readingOrder(narrow) { TextWidgetContent(words, schemes, null) }.first().text)
    }

    @Test
    fun `a one-row card with its drawing says the number, then the place`() {
        listOf(DpSize(340.dp, 82.dp), DpSize(159.dp, 82.dp)).forEach { size ->
            val read = readingOrder(size) { NowWidgetContent(now, schemes, null) }
            assertTrue("$size: ${read[0].text}", read[0].text.endsWith("°"))
            assertEquals("$size", place, read[1].text)
        }
    }

    @Test
    fun `the hours card says the number first, then the place, and keeps its hours`() {
        val size = DpSize(340.dp, 189.dp)
        val read = readingOrder(size) { NowWidgetContent(now, schemes, null) }
        assertTrue(read[0].text, read[0].text.endsWith("°"))
        assertEquals(place, read[1].text)
        // The hero wraps its content: a leading column stretched to the row once made the row
        // fill the card, and the strip went out of it with every hour still in the tree.
        val bottom = (size.height.value * app.resources.displayMetrics.density).toInt()
        assertTrue(read.size > 3)
        read.forEach { assertTrue("${it.text} ends at ${it.bottom} px, the card at $bottom", it.bottom <= bottom) }
    }
}
