package com.callbackdev.chiaro.notifications

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * What the pictured body carries is decided before the post (21 ott 2026): whole lines,
 * in their order, as many as fit the budget of visual lines at the phone's width and the
 * reader's font scale. The properties held here do not depend on a font's metrics — the
 * device's are not the sandbox's — only on [NotificationFit.lines] being the same measure
 * the fit uses. `NotificationFitRenderTest` (testDebug) then inflates the real bodies in
 * the platform's template and asks for no ellipsis anywhere.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "sw384dp-w384dp-h832dp-xhdpi")
class NotificationFitTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    private val short = "Adesso 20° · Coperto"
    /** Longer than a row, and with no seam to stack it at: the view wraps it whatever the fit. */
    private val long = "Stanotte minima 16° verso le 04:00, notte mite, si può lasciare la finestra aperta, " +
        "e domani alba alle 07:15 con tre minuti di luce in meno di oggi"

    private fun linesOf(text: String) =
        NotificationFit.lines(text, NotificationFit.paint(context), NotificationFit.textWidthPx(context))

    /** The stock template leaves 292 dp at 384 dp; the body is flowed in 92% of it. */
    @Test
    fun `the width is the template's, less a maker's share`() {
        val density = context.resources.displayMetrics.density
        val expectedDp = (384 - NotificationFit.TemplateMarginsDp) * NotificationFit.MakerShare
        assertEquals(expectedDp, NotificationFit.textWidthPx(context) / density, 0.5f)
    }

    @Test
    fun `a sentence longer than the width wraps, a short line does not`() {
        assertEquals(1, linesOf(short))
        assertTrue(linesOf(long) >= 2)
    }

    /** The budget follows the ceiling: a one-line headline and the default font leave room
     * for more than five lines under the day chart, a font at 1.3 for fewer, and never
     * does title, headline, picture and lines add up to more than the ceiling. */
    @Test
    fun `the budget is what the ceiling leaves, and shrinks with the font`() {
        val day = NotificationCharts.DayChartHeight
        val width = NotificationCharts.WIDTH
        val atNormal = NotificationFit.detailBudget(context, short, day, width)
        assertTrue("$atNormal", atNormal >= 5)
        val big = context.createConfigurationContext(
            android.content.res.Configuration(context.resources.configuration).apply { fontScale = 1.3f }
        )
        val atBig = NotificationFit.detailBudget(big, short, day, width)
        assertTrue("$atBig", atBig in 1 until atNormal)
        for ((ctx, budget) in listOf(context to atNormal, big to atBig)) {
            val scale = ctx.resources.configuration.fontScale
            val pictureDp = day * NotificationFit.contentWidthDp(ctx) / width
            val total = NotificationFit.TitleDp * scale + NotificationFit.HeadlineLineDp * scale +
                NotificationFit.PictureGapsDp + pictureDp + budget * NotificationFit.DetailLineDp * scale
            assertTrue("$total dp at $scale", total <= NotificationFit.CeilingDp)
        }
        // A headline that wraps takes a line from the details.
        assertTrue(NotificationFit.detailBudget(context, long, day, width) < atNormal)
        assertTrue(NotificationFit.detailBudget(context, short, day, width) <= NotificationFit.MaxDetailLines)
    }

    @Test
    fun `the lines kept are a head of the candidates, and never more than the budget`() {
        val candidates = listOf(short, long, short, long, short, short)
        val kept = NotificationFit.fit(context, candidates, budget = 5)
        assertEquals(candidates.take(kept.size), kept)
        assertTrue(kept.sumOf { linesOf(it) } <= 5)
        // Adding the next one would have gone over: nothing that fitted was left out.
        val next = candidates.getOrNull(kept.size)
        if (next != null) assertTrue(kept.sumOf { linesOf(it) } + linesOf(next) > 5)
    }

    /** Worth-first: the first line that does not fit closes the list, even when a shorter
     * one after it would have fitted — a body that skipped a line would reorder the story. */
    @Test
    fun `the first line that does not fit closes the list`() {
        val longLines = linesOf(long)
        val kept = NotificationFit.fit(context, listOf(long, long, long, short), budget = longLines * 2)
        assertEquals(listOf(long, long), kept)
    }

    @Test
    fun `a budget nothing fits in gives an empty body, and an empty offer stays empty`() {
        assertEquals(emptyList<String>(), NotificationFit.fit(context, listOf(long), budget = 1))
        assertEquals(emptyList<String>(), NotificationFit.fit(context, emptyList(), budget = 5))
    }

    /** From the device (22 ott 2026): the sunset line wrapped and took the air's line with
     * it. A line in forms takes the first that holds one line, the long one when none does. */
    @Test
    fun `a line's shorter form is taken when its long one would wrap, and the long one when none fits`() {
        val sunset = "Tramonto 18:25 · 3 minuti di luce in meno di ieri"
        val sunsetShort = "Tramonto 18:25 · 3 min di luce in meno"
        assertTrue(linesOf(sunset) > 1)
        assertEquals(1, linesOf(sunsetShort))
        val kept = NotificationFit.fitForms(
            context,
            listOf(listOf(short), listOf(sunset, sunsetShort), listOf(long, long), listOf(short)),
            budget = 3 + linesOf(long)
        )
        assertEquals(listOf(short, sunsetShort, long, short), kept)
        // The plain fit is the same with one form a line.
        assertEquals(NotificationFit.fit(context, listOf(short, long), 5), NotificationFit.fitForms(context, listOf(listOf(short), listOf(long)), 5))
    }

    /** From the device (6 dic 2026, an S24 Ultra): a line with no form on one row wrapped
     * wherever the width ended, «· Gelo:» over «ghiaccio sui vetri al mattino». It is stacked
     * where its phrases meet, each a row, the second beginning as a sentence, in the same
     * visual lines the wrap took. */
    @Test
    fun `a line that fits no row is stacked at its seam, a phrase a row`() {
        val night = "Stanotte minima -1° verso le 04:00 · gelo: ghiaccio sui vetri al mattino"
        assertTrue(linesOf(night) > 1)
        val kept = NotificationFit.fitForms(context, listOf(listOf(night), listOf(short)), budget = 3)
        assertEquals(listOf("Stanotte minima -1° verso le 04:00\nGelo: ghiaccio sui vetri al mattino", short), kept)
        assertEquals(2, linesOf(kept.first()))
        // The plain fit stacks too: it is the same with one form a line.
        assertEquals(kept, NotificationFit.fit(context, listOf(night, short), budget = 3))
    }

    /** Fewer rows first, and at the same count the whole phrase before the short one: the
     * order of the banner's forms (5 dic 2026). A short form that holds a row is taken over
     * the long one stacked, as on 22 ott; where neither holds one, the long one stacked. */
    @Test
    fun `fewer rows first, then the whole phrase before the short one`() {
        val sunset = "Tramonto 18:25 · 3 minuti di luce in meno di ieri"
        val sunsetShort = "Tramonto 18:25 · 3 min di luce in meno"
        assertEquals(listOf(sunsetShort), NotificationFit.fitForms(context, listOf(listOf(sunset, sunsetShort)), 5))
        val sun = "Domani alba 07:47, tramonto 16:38 · 1 minuto di luce in meno di oggi"
        val sunShort = "Domani alba 07:47, tramonto 16:38 · 1 min di luce in meno"
        assertTrue(linesOf(sun) > 1 && linesOf(sunShort) > 1)
        assertEquals(
            listOf("Domani alba 07:47, tramonto 16:38\n1 minuto di luce in meno di oggi"),
            NotificationFit.fitForms(context, listOf(listOf(sun, sunShort)), 5)
        )
    }

    /** Where a phrase does not fit a row either, the line is the view's to wrap, as it was, and
     * counted as the lines it takes; stacked only where that costs no line, so that the long
     * phrase starts a row of its own instead of following the dot at the end of one. */
    @Test
    fun `a line whose phrase does not fit a row is stacked only where that costs no line`() {
        val it = java.util.Locale.ITALY
        assertEquals(listOf(long), NotificationFit.fitForms(context, listOf(listOf(long)), budget = 10))
        for (line in listOf("Adesso 16° · $long", "Dalle 11:00 alle 18:00 · Fuori solo la mattina e la sera, acqua spesso e all'ombra")) {
            val stacked = NotificationFit.stacked(line, it)
            assertTrue(stacked, !NotificationFit.rowsFit(context, stacked))
            val expected = if (linesOf(stacked) <= linesOf(line)) stacked else line
            assertEquals(listOf(expected), NotificationFit.fitForms(context, listOf(listOf(line)), budget = 10))
        }
    }

    @Test
    fun `a stacked phrase begins as a sentence, and a line without a seam stays as it is`() {
        val it = java.util.Locale.ITALY
        assertEquals(
            "Dipartimento della Protezione Civile\nBollettino delle 15:07",
            NotificationFit.stacked("Dipartimento della Protezione Civile · bollettino delle 15:07", it)
        )
        assertEquals("Tramonto 16:38\n1 minuto di luce in meno", NotificationFit.stacked("Tramonto 16:38 · 1 minuto di luce in meno", it))
        assertEquals(short.replace(" · ", "\n"), NotificationFit.stacked(short, it))
        assertEquals("Dalle 14:00 alle 17:00", NotificationFit.stacked("Dalle 14:00 alle 17:00", it))
        assertEquals(listOf("Dalle 14:00 alle 17:00"), NotificationFit.stackings(listOf("Dalle 14:00 alle 17:00"), it))
        assertTrue(NotificationFit.rowsFit(context, "Adesso 20°\nCoperto"))
        assertTrue(!NotificationFit.rowsFit(context, "Adesso 20°\n$long"))
    }

    /** A large screen's text is measured in the narrower of its two shades: the portrait
     * panel and the half of the landscape's split one (6 dic 2026). A phone keeps its own. */
    @Test
    fun `a large screen's text column is the narrower of its portrait panel and its split half`() {
        fun screen(sw: Int, w: Int, h: Int) = context.createConfigurationContext(
            android.content.res.Configuration(context.resources.configuration).apply {
                smallestScreenWidthDp = sw; screenWidthDp = w; screenHeightDp = h
            }
        )
        assertEquals(384 - NotificationFit.TemplateMarginsDp, NotificationFit.textColumnDp(context), 0.01f)
        // Tab S9-like, 800 × 1280: portrait 800 - 240 - 68 = 492, the split half 1232 / 2 - 100 = 516.
        assertEquals(492f, NotificationFit.textColumnDp(screen(800, 800, 1280)), 0.01f)
        assertEquals(492f, NotificationFit.textColumnDp(screen(800, 1280, 800)), 0.01f)
        // A small tablet, 600 × 960: the split half (356) is narrower than the portrait (404).
        assertEquals(356f, NotificationFit.textColumnDp(screen(600, 960, 600)), 0.01f)
        // The picture is still reckoned from the widest column.
        assertEquals(800 - NotificationFit.TemplateMarginsDp, NotificationFit.contentWidthDp(screen(800, 800, 1280)), 0.01f)
    }

    /** On a tablet the picture stops at its height, and the body keeps room for lines under
     * it: at 800 dp the day chart at its proportions was 192 dp and left none (6 dic 2026). */
    @Test
    fun `on a tablet the picture is capped and the details keep their room`() {
        val tablet = context.createConfigurationContext(
            android.content.res.Configuration(context.resources.configuration).apply {
                smallestScreenWidthDp = 800; screenWidthDp = 800; screenHeightDp = 1280
            }
        )
        val budget = NotificationFit.detailBudget(tablet, short, NotificationCharts.DayChartHeight, NotificationCharts.WIDTH)
        val room = NotificationFit.CeilingDp - NotificationFit.TitleDp - NotificationFit.HeadlineLineDp -
            NotificationFit.PictureGapsDp - NotificationFit.MaxPictureDp
        assertEquals(kotlin.math.floor(room / NotificationFit.DetailLineDp).toInt().coerceAtMost(NotificationFit.MaxDetailLines), budget)
        assertTrue("$budget", budget >= 5)
    }

    @Test
    fun `the first form that fits one line is chosen, the last form is the fallback`() {
        assertEquals(short, NotificationFit.firstThatFits(context, listOf(long, short)))
        assertEquals(short, NotificationFit.firstThatFits(context, listOf(short, long)))
        assertEquals(long, NotificationFit.firstThatFits(context, listOf(long, long)))
    }

    /** A larger font takes more lines of the same width: the fit follows the reader's scale. */
    @Test
    @Config(qualifiers = "sw384dp-w384dp-h832dp-xhdpi", fontScale = 1.3f)
    fun `a larger font scale is measured as such`() {
        val big: Context = ApplicationProvider.getApplicationContext()
        val base = android.content.res.Configuration(big.resources.configuration).apply { fontScale = 1.0f }
        val normal = big.createConfigurationContext(base)
        val atNormal = NotificationFit.lines(long, NotificationFit.paint(normal), NotificationFit.textWidthPx(normal))
        val atBig = NotificationFit.lines(long, NotificationFit.paint(big), NotificationFit.textWidthPx(big))
        assertEquals(1, NotificationFit.lines(short, NotificationFit.paint(big), NotificationFit.textWidthPx(big)))
        assertTrue("$atBig lines at 1.3 against $atNormal", atBig > atNormal)
        assertTrue(NotificationFit.paint(big).textSize > NotificationFit.paint(normal).textSize)
    }

    /** The view reads its size in whole pixels; a fit that measured at 32.8 px counted as one
     * line a row the view, at 33, wrapped (10 dic 2026). */
    @Test
    @Config(qualifiers = "sw384dp-w384dp-h832dp-xhdpi", fontScale = 1.15f)
    fun `the text is measured at the size the view draws it, in whole pixels`() {
        val scaled: Context = ApplicationProvider.getApplicationContext()
        val exact = android.util.TypedValue.applyDimension(
            android.util.TypedValue.COMPLEX_UNIT_SP, NotificationFit.TextSp, scaled.resources.displayMetrics
        )
        assertTrue("the scale gives a size between two pixels ($exact)", exact != Math.round(exact).toFloat())
        assertEquals(Math.round(exact).toFloat(), NotificationFit.paint(scaled).textSize, 0f)
    }

    /** The template redesigned in 2025 starts its content 20 dp further in: on a narrow phone
     * that is less than the maker's share leaves, and the row is flowed in it. */
    @Test
    fun `a row is flowed in the narrower of the maker's share and the redesigned template`() {
        fun phone(sw: Int) = context.createConfigurationContext(
            android.content.res.Configuration(context.resources.configuration).apply {
                smallestScreenWidthDp = sw; screenWidthDp = sw; screenHeightDp = sw * 2
            }
        )
        val density = context.resources.displayMetrics.density
        // 320 dp: the stock column is 228, the maker's share of it 209.8, the redesigned 208.
        assertEquals(208f, NotificationFit.textWidthPx(phone(320)) / density, 0.5f)
        // 360 dp: 268, of which the share is 246.6 and the redesigned 248; the share stands.
        assertEquals(246.6f, NotificationFit.textWidthPx(phone(360)) / density, 0.5f)
    }
}
