package com.callbackdev.chiaro.widget

import android.app.Activity
import android.app.Application
import android.graphics.Rect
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
 * A one-row card as a launcher draws it (committente, 8 dic 2026, on his phone): the phone's
 * own name, «Cavenago di Brianza» with the position pin, whole on the four-by-one; and the
 * number's baseline as far over the card's bottom as the place's capitals under its top
 * ([rowMargin]). Composed from the recording into the `RemoteViews` a launcher receives and
 * applied to a view attached to a window, then measured where the views really stand.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "it-rIT-w411dp-h891dp-xhdpi")
class WidgetRowMarginsTest {

    private val app: Application = ApplicationProvider.getApplicationContext()
    private val schemes by lazy {
        widgetSchemes(app, MilanRecording.settings.dynamicColor, MilanRecording.settings.palette)
    }

    /** A text on the card: its words, whether the line was cut, where its capitals start
     * and where its baseline stands, from the card's top, in dp. */
    private data class Line(val text: String, val ellipsized: Boolean, val sizePx: Float, val capTop: Float, val baseline: Float)

    @OptIn(ExperimentalGlanceRemoteViewsApi::class)
    private fun lines(size: DpSize, content: @Composable () -> Unit): List<Line> {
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
        val card = IntArray(2).also { root.getLocationInWindow(it) }
        val found = mutableListOf<Line>()
        fun walk(view: View) {
            if (view is TextView && view.text.isNotEmpty() && view.visibility == View.VISIBLE) {
                val at = IntArray(2).also { view.getLocationInWindow(it) }
                val baseline = (at[1] - card[1] + view.baseline) / density
                found += Line(
                    text = view.text.toString(),
                    ellipsized = (view.layout?.getEllipsisCount(0) ?: 0) > 0,
                    sizePx = view.textSize,
                    capTop = baseline + Rect().also { view.paint.getTextBounds("H", 0, 1, it) }.top / density,
                    baseline = baseline
                )
            }
            if (view is ViewGroup) for (i in 0 until view.childCount) walk(view.getChildAt(i))
        }
        walk(root)
        return found
    }

    private fun atCavenago(kind: WidgetKind): WidgetModel {
        val model = MilanRecording.widget(app, kind)
        val content = requireNotNull(model.content)
        return model.copy(fromGps = true, content = content.copy(city = content.city.copy(name = Cavenago)))
    }

    @Test
    fun `the phone's own long name stands whole with its pin`() {
        listOf(Committente, Reference).forEach { size ->
            val now = lines(size) { NowWidgetContent(atCavenago(WidgetKind.NOW), schemes, null) }
            val words = lines(size) { TextWidgetContent(atCavenago(WidgetKind.TEXT), schemes, null) }
            listOf("now" to now, "words" to words).forEach { (card, read) ->
                val place = read.single { it.text == Cavenago }
                assertTrue("$card at $size: «$Cavenago» cut", !place.ellipsized)
            }
        }
    }

    @Test
    fun `the number's baseline is as far over the bottom as the place's capitals under the top`() {
        listOf(Committente, Reference, DpSize(340.dp, 82.dp)).forEach { size ->
            listOf(WidgetKind.NOW, WidgetKind.TEXT).forEach { kind ->
                val read = lines(size) {
                    if (kind == WidgetKind.NOW) {
                        NowWidgetContent(atCavenago(kind), schemes, null)
                    } else {
                        TextWidgetContent(atCavenago(kind), schemes, null)
                    }
                }
                val top = read.single { it.text == Cavenago }.capTop
                val number = read.maxBy { it.sizePx }
                assertTrue("$kind at $size: the number is «${number.text}»", number.text.endsWith("°"))
                val bottom = size.height.value - number.baseline
                // To the pixel's rounding: the budget is the face's own line box ([RowFace]).
                assertEquals("$kind at $size: top $top, bottom $bottom", top, bottom, 0.5f)
                assertEquals("$kind at $size: the top margin", rowMargin(1f, widgetRowFace()).value, top, 0.5f)
            }
        }
    }

    private companion object {
        const val Cavenago = "Cavenago di Brianza"

        /** The committente's four-by-one, measured on his phone's screenshot. */
        val Committente = DpSize(398.dp, 96.dp)
        val Reference = DpSize(340.dp, 85.dp)
    }
}
