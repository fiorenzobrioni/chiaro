package com.callbackdev.chiaro.widget

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Path
import android.view.View
import android.widget.FrameLayout
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.glance.appwidget.ExperimentalGlanceRemoteViewsApi
import androidx.glance.appwidget.GlanceRemoteViews
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.readme.MilanRecording
import com.callbackdev.chiaro.ui.theme.WidgetCardColor
import com.callbackdev.chiaro.ui.theme.WidgetFinish
import java.io.File
import kotlin.math.roundToInt
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The finished cards as a launcher receives them (DESIGN §2.7): Glance composes each into its
 * `RemoteViews`, which are applied to a real view and drawn. What a ground paints is
 * `GroundPainterTest`'s; here is what only the composed card shows, the glass's thread set
 * in its corners, and the cards drawn to be looked at.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w384dp-h832dp-xhdpi")
class WidgetFinishCardsTest {

    private val app: Application = ApplicationProvider.getApplicationContext()

    private companion object {
        val OneRow = DpSize(340.dp, 82.dp)
        val TwoRows = DpSize(340.dp, 189.dp)

        /** The thread over the ground beside it, in luminance: about half of what it gives. */
        const val ThreadSeen = 0.004f
    }

    private fun colour(color: WidgetCardColor, finish: WidgetFinish, opacityPct: Int = 100) =
        WidgetLook(background = WidgetBackground.COLOR, cardColor = color, finish = finish, opacityPct = opacityPct)

    /** A card of [kind] wearing [look], drawn at [size] as a launcher laying out in [direction] draws it. */
    @OptIn(ExperimentalGlanceRemoteViewsApi::class)
    private fun drawn(
        kind: WidgetKind,
        look: WidgetLook,
        size: DpSize,
        direction: Int = View.LAYOUT_DIRECTION_LOCALE
    ): Bitmap = runBlocking {
        val model = MilanRecording.widget(app, kind).copy(look = look)
        val schemes = widgetSchemes(app, model.settings.dynamicColor, model.settings.palette)
        val views = GlanceRemoteViews().compose(app, size) {
            when (kind) {
                WidgetKind.TEXT -> TextWidgetContent(model, schemes, null)
                else -> NowWidgetContent(model, schemes, null)
            }
        }.remoteViews
        val host = FrameLayout(app).apply { layoutDirection = direction }
        host.addView(views.apply(app, host))
        val density = app.resources.displayMetrics.density
        val w = (size.width.value * density).roundToInt()
        val h = (size.height.value * density).roundToInt()
        host.measure(
            View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY)
        )
        host.layout(0, 0, w, h)
        Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).also { host.draw(Canvas(it)) }
    }

    /**
     * How much lighter the card is where the thread crosses the diagonal of its corner than
     * beside it on the same row, where the other corner's piece would cross if the two were
     * set the wrong way round. [left] or right corner, top edge.
     */
    private fun threadOverGround(card: Bitmap, left: Boolean): Float {
        val radius = app.resources.getDimension(android.R.dimen.system_app_widget_background_radius)
        val on = (radius * 0.293f).roundToInt()
        val beside = (radius * 0.707f).roundToInt()
        fun at(x: Int) = Color(card.getPixel(if (left) x else card.width - 1 - x, on)).luminance()
        return at(on) - at(beside)
    }

    private val glass = colour(WidgetCardColor.GREEN, WidgetFinish.GLASS)

    @Test
    fun `the glass's thread in three pieces follows both corners`() {
        assertFalse(cardReadsRightToLeft(app))
        val card = drawn(WidgetKind.NOW, glass, OneRow)
        assertTrue(threadOverGround(card, left = true) > ThreadSeen)
        assertTrue(threadOverGround(card, left = false) > ThreadSeen)
    }

    /**
     * A card composed from the right sets a row's first piece on the right: the thread's two
     * ends, each in the other's corner, turned the wrong way (seen so on 1 Dec 2026, before the
     * whole strip was carried there: the thread stood 0.07 darker than the ground beside it,
     * where it stands 0.009 lighter).
     */
    @Test
    @Config(qualifiers = "ar-w384dp-h832dp-xhdpi")
    fun `where a card reads right to left the thread still follows both corners`() {
        assertTrue(cardReadsRightToLeft(app))
        val card = drawn(WidgetKind.NOW, glass, OneRow, View.LAYOUT_DIRECTION_RTL)
        assertTrue(threadOverGround(card, left = true) > ThreadSeen)
        assertTrue(threadOverGround(card, left = false) > ThreadSeen)
    }

    /**
     * Every finish on every kind of ground, drawn to `build/widget-finishes` to be looked at
     * after a change to a finish. Not an assertion: what a finish must be is pinned by
     * `WidgetFinishTest` and `GroundPainterTest`.
     */
    @Test
    fun `every finish, on every kind of ground, drawn to be looked at`() {
        val density = app.resources.displayMetrics.density
        fun px(dp: Float) = (dp * density).roundToInt()
        WidgetFinish.entries.forEach { finish ->
            val cards = listOf(
                drawn(WidgetKind.NOW, colour(WidgetCardColor.GREEN, finish), OneRow),
                drawn(WidgetKind.TEXT, colour(WidgetCardColor.OCHRE, finish), OneRow),
                drawn(WidgetKind.NOW, colour(WidgetCardColor.CLAY, finish), OneRow),
                drawn(WidgetKind.TEXT, colour(WidgetCardColor.PLUM, finish), OneRow),
                drawn(WidgetKind.NOW, colour(WidgetCardColor.BLUE, finish), TwoRows),
                drawn(WidgetKind.NOW, colour(WidgetCardColor.AZURE, finish), OneRow),
                drawn(WidgetKind.NOW, WidgetLook(background = WidgetBackground.LIGHT, finish = finish), OneRow),
                drawn(WidgetKind.NOW, WidgetLook(background = WidgetBackground.DARK, finish = finish), OneRow),
                drawn(WidgetKind.NOW, colour(WidgetCardColor.TEAL, finish, opacityPct = 60), OneRow)
            )
            val margin = px(22f)
            val gap = px(16f)
            val board = Bitmap.createBitmap(
                px(384f),
                margin * 2 + cards.sumOf { it.height } + gap * (cards.size - 1),
                Bitmap.Config.ARGB_8888
            )
            val canvas = Canvas(board)
            canvas.drawColor(0xFF14171C.toInt())
            var top = margin.toFloat()
            cards.forEach { card ->
                val left = ((board.width - card.width) / 2).toFloat()
                // The launcher clips a card to its corner; a view drawn on a plain canvas is not.
                val corner = app.resources.getDimension(android.R.dimen.system_app_widget_background_radius)
                val clip = Path().apply {
                    addRoundRect(left, top, left + card.width, top + card.height, corner, corner, Path.Direction.CW)
                }
                canvas.save()
                canvas.clipPath(clip)
                canvas.drawBitmap(card, left, top, null)
                canvas.restore()
                top += card.height + gap
            }
            val dir = File("build/widget-finishes").apply { mkdirs() }
            File(dir, "finish-${finish.name.lowercase()}.png").outputStream().use {
                board.compress(Bitmap.CompressFormat.PNG, 100, it)
            }
        }
    }
}
