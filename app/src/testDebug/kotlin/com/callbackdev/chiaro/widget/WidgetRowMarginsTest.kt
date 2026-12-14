package com.callbackdev.chiaro.widget

import android.app.Activity
import android.app.Application
import android.graphics.Rect
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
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
 * card's ink between two equal margins ([rowMargin]): on the card of words the place's
 * capitals at the top and the number's baseline at the bottom, on «At a glance» since
 * 11 dic 2026 the number's capitals at the top and the place's baseline at the bottom, beside
 * a drawing the row's height less its insets. Composed from the recording into the
 * `RemoteViews` a launcher receives and applied to a view attached to a window, then measured
 * where the views really stand.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "it-rIT-w411dp-h891dp-xhdpi")
class WidgetRowMarginsTest {

    private val app: Application = ApplicationProvider.getApplicationContext()
    private val schemes by lazy {
        widgetSchemes(app, MilanRecording.settings.dynamicColor, MilanRecording.settings.palette)
    }

    /** A text on the card: its words, what a screen reader hears, whether the line was cut,
     * where its capitals start, where its baseline stands and where its box starts and ends,
     * from the card's top and leading edge, in dp. */
    private data class Line(
        val text: String,
        val spoken: String,
        val ellipsized: Boolean,
        val sizePx: Float,
        val capTop: Float,
        val baseline: Float,
        val left: Float = 0f,
        val right: Float = 0f,
        val bottom: Float = 0f
    )

    /** A drawing on the card: its box, from the card's top and leading edge, in dp. */
    private data class Drawing(val left: Float, val top: Float, val right: Float, val bottom: Float) {
        val height get() = bottom - top
    }

    private class Card(val lines: List<Line>, val drawings: List<Drawing>)

    private fun lines(size: DpSize, content: @Composable () -> Unit): List<Line> = card(size, content).lines

    @OptIn(ExperimentalGlanceRemoteViewsApi::class)
    private fun card(size: DpSize, content: @Composable () -> Unit): Card {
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
        val drawn = mutableListOf<Drawing>()
        fun walk(view: View) {
            val at = IntArray(2).also { view.getLocationInWindow(it) }
            val left = (at[0] - card[0]) / density
            val top = (at[1] - card[1]) / density
            if (view is TextView && view.text.isNotEmpty() && view.visibility == View.VISIBLE) {
                val baseline = top + view.baseline / density
                found += Line(
                    text = view.text.toString(),
                    spoken = (view.contentDescription ?: view.text).toString(),
                    ellipsized = (view.layout?.getEllipsisCount(0) ?: 0) > 0,
                    sizePx = view.textSize,
                    capTop = baseline + Rect().also { view.paint.getTextBounds("H", 0, 1, it) }.top / density,
                    baseline = baseline,
                    left = left,
                    right = left + view.width / density,
                    bottom = top + view.height / density
                )
            }
            if (view is ImageView && view.drawable != null && view.visibility == View.VISIBLE && view.width > 0) {
                drawn += Drawing(left, top, left + view.width / density, top + view.height / density)
            }
            if (view is ViewGroup) for (i in 0 until view.childCount) walk(view.getChildAt(i))
        }
        walk(root)
        return Card(found, drawn)
    }

    private fun atCavenago(kind: WidgetKind): WidgetModel {
        val model = MilanRecording.widget(app, kind)
        val content = requireNotNull(model.content)
        return model.copy(fromGps = true, content = content.copy(city = content.city.copy(name = Cavenago)))
    }

    @Test
    fun `the phone's own long name stands whole with its pin`() {
        listOf(Wider, Reference).forEach { size ->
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
        listOf(Wider, Reference, DpSize(340.dp, 82.dp)).forEach { size ->
            val read = lines(size) { TextWidgetContent(atCavenago(WidgetKind.TEXT), schemes, null) }
            val top = read.single { it.text == Cavenago }.capTop
            val number = read.maxBy { it.sizePx }
            assertTrue("words at $size: the number says «${number.spoken}»", number.spoken.endsWith("°"))
            val bottom = size.height.value - number.baseline
            // To the pixel's rounding: the budget is the face's own line box ([RowFace]).
            assertEquals("words at $size: top $top, bottom $bottom", top, bottom, 0.5f)
            assertEquals("words at $size: the top margin", rowMargin(1f, widgetRowFace()).value, top, 0.5f)
        }
    }

    /**
     * «At a glance» since 11 dic 2026 ([nowRowBlock]): the number over the place, its capitals
     * as far under the card's top as the place's baseline over its bottom, on the margin the
     * row had.
     *
     * To a dp, where the card of words holds half: three roundings stand between the budget
     * and the views here instead of two, and at this density a pixel is half a dp. The air
     * over the number and the air under the place reach the launcher in whole pixels, the
     * capital's top is a whole pixel, and a line box ends a whole pixel under its baseline,
     * which at the place's 26 px is 8 where the face says 7.05: the place's baseline stands
     * half a dp higher than the budget's on every row.
     */
    @Test
    fun `at a glance, the number's capitals are as far under the top as the place's baseline over the bottom`() {
        listOf(Wider, Reference, DpSize(340.dp, 82.dp)).forEach { size ->
            val read = lines(size) { NowWidgetContent(atCavenago(WidgetKind.NOW), schemes, null) }
            val number = read.maxBy { it.sizePx }
            assertTrue("at $size: the number says «${number.spoken}»", number.spoken.endsWith("°"))
            val place = read.single { it.text == Cavenago }
            val top = number.capTop
            val bottom = size.height.value - place.baseline
            assertTrue("at $size: the place under the number", place.capTop > number.baseline)
            assertEquals("at $size: top $top, bottom $bottom", top, bottom, 1f)
            val margin = rowMargin(1f, widgetRowFace()).value
            assertEquals("at $size: the top margin", margin, top, 1f)
            assertEquals("at $size: the bottom margin", margin, bottom, 1f)
        }
    }

    /**
     * The hero's degree is a ring after the figures (8 dic 2026, [DegreeRingShare]): its top on
     * the figures' top, 36% of their height, a little air after the figure; and the figures say
     * the whole temperature to a screen reader, the ring nothing.
     */
    @Test
    fun `the hero's degree is a ring on the figures' top, a third of their height`() {
        listOf(Wider, Reference, DpSize(159.dp, 189.dp), DpSize(340.dp, 189.dp)).forEach { size ->
            listOf(WidgetKind.NOW, WidgetKind.TEXT).forEach { kind ->
                val read = card(size) {
                    if (kind == WidgetKind.NOW) {
                        NowWidgetContent(atCavenago(kind), schemes, null)
                    } else {
                        TextWidgetContent(atCavenago(kind), schemes, null)
                    }
                }
                val at = "$kind at $size"
                val number = read.lines.maxBy { it.sizePx }
                assertTrue("$at: «${number.text}»", !number.text.endsWith("°"))
                assertEquals("$at: what is heard", number.text + "°", number.spoken)
                val figures = number.baseline - number.capTop
                val ring = read.drawings.single {
                    it.left >= number.right - 0.5f && it.left <= number.right + figures && it.bottom <= number.baseline
                }
                // To a pixel in each of the two views (xhdpi: half a dp each): the figures'
                // line box starts at a whole pixel over their baseline (the face's top rounded
                // out), and the ring's padding reaches the launcher in whole pixels.
                assertEquals("$at: the ring's top", number.capTop, ring.top, 1f)
                assertEquals("$at: the ring's side", DegreeRingShare * figures, ring.height, 0.5f)
                assertTrue("$at: the ring after the figures", ring.left > number.right - 0.01f)
            }
        }
    }

    /**
     * The one-row card's drawing (11 dic 2026, [nowRowGlyphBox]): a box the row's height less
     * the card's 14 dp above and below, 6 dp from the card's edge; the number after it and its
     * gap, and the place's pin under the number's first figure, read where the views really
     * stand.
     */
    @Test
    fun `the drawing stands between the card's insets, the number and the place beside it`() {
        listOf(Wider, Reference, DpSize(340.dp, 82.dp)).forEach { size ->
            val read = card(size) { NowWidgetContent(atCavenago(WidgetKind.NOW), schemes, null) }
            val at = "at $size"
            val number = read.lines.maxBy { it.sizePx }
            val glyph = read.drawings.filter { it.right <= number.left + 0.5f }.maxBy { it.height }
            // To a pixel on each side (half a dp at this density).
            assertEquals("$at: the box", size.height.value - WidgetCardPadding.value * 2, glyph.height, 0.5f)
            assertEquals("$at: its top", WidgetCardPadding.value, glyph.top, 0.75f)
            assertEquals("$at: its foot", size.height.value - WidgetCardPadding.value, glyph.bottom, 0.75f)
            assertEquals("$at: its side", (WidgetCardPaddingLeading + NowGlyphShift).value, glyph.left, 0.5f)
            assertEquals("$at: the number after the gap", glyph.right + IconTextGap.value, number.left, 0.75f)
            val pin = read.drawings
                .filter { it.top > number.baseline && it.height < 20f && it.right < size.width.value / 2 }
                .minBy { it.left }
            assertEquals("$at: the pin under the number's edge", number.left, pin.left, 0.75f)
        }
    }

    private companion object {
        const val Cavenago = "Cavenago di Brianza"

        /** A wider phone's four-by-one. Until 14 dic 2026 taken for the committente's, read off
         * his screenshot at 2.36 px/dp; his is ~334 × 81 dp (PLANNING, «Il telefono del
         * committente, rimisurato»). */
        val Wider = DpSize(398.dp, 96.dp)
        val Reference = DpSize(340.dp, 85.dp)
    }
}
