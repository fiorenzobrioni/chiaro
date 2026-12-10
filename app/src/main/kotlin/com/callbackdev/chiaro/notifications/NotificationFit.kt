package com.callbackdev.chiaro.notifications

import android.content.Context
import android.graphics.Paint
import android.graphics.Typeface
import android.text.StaticLayout
import android.text.TextPaint
import android.util.TypedValue
import java.util.Locale
import kotlin.math.floor
import kotlin.math.roundToInt

/**
 * What fits in a notification's body, decided BEFORE it is posted (21 ott 2026, device
 * report: the expanded summary ended in «…» on a Samsung S24 Ultra).
 *
 * The pictured body (`notification_expanded.xml`) gives its lines one `TextView` with
 * `maxLines` and `ellipsize="end"`, and that cap counts the VISUAL lines after wrapping.
 * A `RemoteViews` cannot measure, so when the lines ran past the cap the platform cut
 * whatever followed and replaced the end of the last visible line with an ellipsis: the
 * sixth line of a rainy morning vanished and the fifth lost its tail; the evening's two
 * long lines did it on their own; an official warning's note, a paragraph, did it every
 * time and took the licence's attribution line with it. Measured in Italian at 360, 384
 * and 411 dp and three font scales: the dry morning at the default size was the one case
 * that fitted everywhere.
 *
 * The notifier does know two things the view does not: the phone's width and the reader's
 * font scale. So the lines are flowed here with a `StaticLayout` at the notification's own
 * type size, in the width the system's template leaves a custom body, and only the whole
 * lines that fit go in — the same method the widgets use to decide what a card carries
 * («In words»' `textRowPlan`, which fills a column line by line). A line that does not fit is left
 * out whole, never cut; the ones after it are left out too, because the order is worth-first
 * and skipping ahead to a shorter line would betray it. The view keeps its `maxLines` as a
 * net under an estimate, and the long text (`BigTextStyle`) keeps every line for the
 * surfaces that do not inflate custom views.
 *
 * **A line that does not fit one is stacked where its phrases meet** (6 dic 2026, the
 * committente, from a screenshot on the S24 Ultra): «Stanotte minima -1° verso le 04:00 ·
 * Gelo:» over «ghiaccio sui vetri al mattino», «dic 2026, 10:33» alone under «emesso il 5». A
 * line that had no form holding one line was flowed by the view, which breaks wherever the
 * width ends: inside a phrase, a date or a name, with the dot left at the end of a row. Now
 * such a line takes its form stacked at the [Seam], the fact over its consequence, each part
 * a row of its own beginning as a sentence; the same words, in the same visual lines the
 * wrap took, and the breaks where the meaning breaks. The order of the forms is the
 * banner's (`AwarenessBanner`, 5 dic 2026): fewer rows first, and at the same count the
 * whole phrase before the short one. Where no form has every row on one line (a narrow
 * phone at a large font, a consequence longer than a row) the line is left to the view's own
 * wrap, as before, stacked only where that costs no line.
 */
internal object NotificationFit {

    /**
     * What the decorated template takes around a custom body, in dp: the shade's side
     * margins (12 and 12) and the content's start (52) and end (16), stock Android 12 to
     * 16. Probe of 21 ott 2026: 292 dp of text at a 384 dp screen.
     */
    const val TemplateMarginsDp = 92f

    /** Of [TemplateMarginsDp], what the template itself takes: the content's start and end. */
    const val TemplateInsetsDp = 68f

    /**
     * What the template redesigned in 2025 takes more at the content's start: its icon stands
     * in a 40 dp circle and the content begins at 72 dp where it began at 52 (AOSP
     * `notification_2025_content_margin_start`). It is the template of Android 17's image:
     * measured 10 dic 2026, 248 dp of text at a 360 dp screen where Android 16's has 268, and
     * 272 at 384 where it had 292. A phone does not say which of the two it draws, so a row is
     * flowed in the narrower of this and the maker's share ([textWidthPx]).
     */
    const val RedesignedStartDp = 20f

    /**
     * The share of the stock width the body is flowed in. A maker's font (One UI's) is wider
     * than Roboto and its margins are not narrower, and the estimate must err on the side
     * of a line left out rather than a line cut. Confirmed by the device on 6 dic 2026: on
     * the S24 Ultra at 384 dp (One UI 8) the text of a custom body and of a big text runs
     * from 85 to 354 dp, 269 dp, where this share of the stock 292 gives 268.6.
     */
    const val MakerShare = 0.92f

    /**
     * Where a line's phrases meet, and where it is stacked when it does not fit one: the
     * fact and its consequence («Tramonto 16:38 · 1 minuto di luce in meno di oggi»), the
     * phenomenon and who says it, the source and its hour.
     */
    const val Seam = " · "

    /**
     * From this smallest width the shade is a large screen's (AOSP's `sw600dp` resources):
     * in portrait a panel with margins of its own, in landscape split in two, the quick
     * settings in one half and the notifications in the other.
     */
    const val LargeScreenDp = 600

    /**
     * A large screen's shade in portrait, around the template: the panel's margins and the
     * stack's paddings, a side each, AOSP `values-sw600dp-port` (48 and 16) and
     * `values-sw720dp-port` (80 and 40), read 6 dic 2026.
     */
    const val LargePortraitMarginsDp = 128f
    const val WidePortraitMarginsDp = 240f
    const val WideScreenDp = 720

    /**
     * A split shade, landscape: the panel's outer margins (24 a side, AOSP
     * `values-sw600dp-land`) out of the whole width, then the stack's paddings (16 a side) out
     * of its half.
     */
    const val SplitOuterMarginsDp = 48f
    const val SplitPaddingsDp = 32f

    /**
     * The tallest the picture is drawn (`notif_chart_max_height`), whatever the width: the
     * charts are 65 to 95 dp at a phone's width (DESIGN §8.17), and on a tablet's column a
     * picture that kept its proportions ran to 137 dp at 600 and 192 at 800 (probe of
     * 6 dic 2026), took the whole body under the ceiling and left no room for a line.
     */
    const val MaxPictureDp = 95f

    /**
     * The most visual lines the details may take under a picture, whatever the room: the
     * view's own `maxLines` net (`notification_expanded`), and the ceiling's arithmetic
     * ([detailBudget]) never asks for more.
     */
    const val MaxDetailLines = 6

    /** The platform clips an expanded custom view at this height (DESIGN §8.17). */
    const val CeilingDp = 256f

    /**
     * The body around the details, in dp at font scale 1, as `notification_expanded` lays
     * it out: the title's line, one line of the headline, the air above and below the
     * picture. The same figures `NotificationChartsTest` does the ceiling's arithmetic with.
     */
    const val TitleDp = 24f
    const val HeadlineLineDp = 20f
    const val DetailLineDp = 19f
    const val PictureGapsDp = 14f

    /** The notification's text size, `TextAppearance.Compat.Notification`. */
    const val TextSp = 14f

    /** The phone's width in portrait, dp. */
    private fun screenDp(context: Context): Int {
        val config = context.resources.configuration
        return config.smallestScreenWidthDp.takeIf { it > 0 } ?: config.screenWidthDp
    }

    /**
     * What the template leaves a custom body on this phone, dp: the picture spans it. The
     * widest the column may be, which is what the picture's height is reckoned from.
     */
    fun contentWidthDp(context: Context): Float = (screenDp(context) - TemplateMarginsDp).coerceAtLeast(1f)

    /**
     * The narrowest column the shade may give the text on this device, dp, the one a line
     * must fit (6 dic 2026). On a phone it is [contentWidthDp]: the shade is the portrait
     * width, and no wider in landscape. On a large screen it is the narrower of the portrait
     * panel and the half of a split shade: a notification is posted once and read in either
     * orientation, and a line measured at the portrait's 708 dp of an 800 dp tablet wrapped
     * anywhere in the landscape's half. Erring narrow costs a line stacked that would have
     * fitted, never a line wrapped inside a phrase.
     */
    fun textColumnDp(context: Context): Float {
        val sw = screenDp(context)
        if (sw < LargeScreenDp) return contentWidthDp(context)
        val config = context.resources.configuration
        val long = maxOf(config.screenWidthDp, config.screenHeightDp, sw)
        val portrait = sw - (if (sw >= WideScreenDp) WidePortraitMarginsDp else LargePortraitMarginsDp) - TemplateInsetsDp
        val split = (long - SplitOuterMarginsDp) / 2f - SplitPaddingsDp - TemplateInsetsDp
        return minOf(portrait, split, contentWidthDp(context)).coerceAtLeast(1f)
    }

    /**
     * The width a line of the body is flowed in, for this phone and this reader: the
     * narrower of the column a maker's font leaves ([MakerShare]) and the column of the
     * redesigned template ([RedesignedStartDp]). From 342 dp up the maker's share is the
     * narrower and nothing changes; under it (a 320 dp phone) the redesigned template is.
     */
    fun textWidthPx(context: Context): Int {
        val column = textColumnDp(context)
        val dp = minOf(column * MakerShare, column - RedesignedStartDp)
        return (dp * context.resources.displayMetrics.density).roundToInt().coerceAtLeast(1)
    }

    /**
     * How many visual lines of details fit under a picture of [pictureHeightPx] by
     * [pictureWidthPx] before the body meets the platform's ceiling, for this reader's font
     * scale and this [headline]'s own lines. Until 21 ott 2026 the body took five lines
     * whatever the scale, and at 1.3 five lines and a day chart ran to about 290 dp: the
     * system clipped the last of them at the bottom, with no ellipsis to say so.
     */
    fun detailBudget(context: Context, headline: String, pictureHeightPx: Int, pictureWidthPx: Int): Int {
        val scale = context.resources.configuration.fontScale
        val pictureDp = (pictureHeightPx * contentWidthDp(context) / pictureWidthPx.coerceAtLeast(1))
            .coerceAtMost(MaxPictureDp)
        val headlineLines = lines(headline, paint(context), textWidthPx(context)).coerceIn(1, 2)
        val room = CeilingDp - TitleDp * scale - HeadlineLineDp * scale * headlineLines - PictureGapsDp - pictureDp
        return floor(room / (DetailLineDp * scale)).toInt().coerceIn(0, MaxDetailLines)
    }

    /**
     * The body's type: the notification's size at the reader's font scale, the default face.
     * In whole pixels, as the view reads its size from the layout (`getDimensionPixelSize`):
     * at a scale of 1.15 on a 2x screen the size is 32.8 px and the view draws at 33, and the
     * same row measured 556 px here and 574 in the view (10 dic 2026), a line the fit counted
     * as one and the view wrapped. The maker's share had been hiding it.
     */
    fun paint(context: Context): TextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_SP, TextSp, context.resources.displayMetrics
        ).roundToInt().coerceAtLeast(1).toFloat()
        typeface = Typeface.DEFAULT
    }

    /** The visual lines [text] takes at [widthPx] in [paint]. */
    fun lines(text: CharSequence, paint: TextPaint, widthPx: Int): Int =
        StaticLayout.Builder.obtain(text, 0, text.length, paint, widthPx)
            .setIncludePad(true)
            .build()
            .lineCount

    /**
     * The longest head of [candidates] whose lines add up to at most [budget] visual lines:
     * whole lines, in their order, and nothing past the first that does not fit.
     */
    fun fit(context: Context, candidates: List<String>, budget: Int): List<String> =
        fitForms(context, candidates.map { listOf(it) }, budget)

    /**
     * Each candidate in the first of its forms that holds one line, the long form when
     * none does (22 ott 2026, from the device: «Tramonto 18:25 · 3 minuti di luce in meno
     * di ieri» wrapped at 384 dp and took the air's line with it). The forms are the
     * line's own words shortened, long first; the long text's body keeps the long one.
     * Since 6 dic 2026 the forms are followed by the same stacked at their seams
     * ([stackings]), and the first whose every row holds one line is taken ([rowsFit]).
     * Then as [fit]: worth-first, the first line that does not fit closes the list.
     */
    fun fitForms(context: Context, candidates: List<List<String>>, budget: Int): List<String> {
        if (candidates.isEmpty()) return emptyList()
        val paint = paint(context)
        val width = textWidthPx(context)
        val locale = locale(context)
        var used = 0
        val kept = ArrayList<String>(candidates.size)
        for (forms in candidates) {
            require(forms.isNotEmpty()) { "a line with no form" }
            val chosen = choose(forms, paint, width, locale)
            val lines = lines(chosen, paint, width)
            if (used + lines > budget) break
            used += lines
            kept += chosen
        }
        return kept
    }

    /**
     * Each of [lines] in the first of its forms whose rows all hold one line, for a body
     * with no budget: the big text of a notification that has no picture, which is what the
     * shade shows of it.
     */
    fun rows(context: Context, lines: List<List<String>>): List<String> =
        fitForms(context, lines, budget = Int.MAX_VALUE)

    /**
     * The first of [forms]' [stackings] whose rows each hold one line. Where none does, the
     * long form, stacked if that takes no more lines than whole: a phrase too long for a row
     * then starts a row of its own instead of following the seam's dot at the end of one, and
     * the budget under a picture pays nothing for it.
     */
    private fun choose(forms: List<String>, paint: TextPaint, width: Int, locale: Locale): String {
        stackings(forms, locale).firstOrNull { rowsFit(it, paint, width) }?.let { return it }
        val whole = forms.first()
        val stacked = stacked(whole, locale)
        return if (stacked != whole && lines(stacked, paint, width) <= lines(whole, paint, width)) stacked else whole
    }

    /** Whether every row of [text] holds one line at [widthPx]: a row of its own, no wrap. */
    fun rowsFit(text: String, paint: TextPaint, widthPx: Int): Boolean =
        text.split('\n').all { lines(it, paint, widthPx) <= 1 }

    /** The same on this phone, for this reader. */
    fun rowsFit(context: Context, text: String): Boolean = rowsFit(text, paint(context), textWidthPx(context))

    /**
     * [forms], then each of them stacked at its seams, fewer rows first and in their order
     * at the same count: the whole phrase before the short one, one row before two.
     */
    fun stackings(forms: List<String>, locale: Locale): List<String> =
        (forms + forms.map { stacked(it, locale) }).distinct().sortedBy { form -> form.count { it == '\n' } }

    /**
     * [text] with a row for each of its phrases: «Tramonto 16:38 · 1 minuto di luce in meno»
     * over two rows, the second beginning as a sentence, as every row of the body does
     * («Bollettino delle 15:07», not «bollettino»).
     */
    fun stacked(text: String, locale: Locale): String =
        text.split('\n').joinToString("\n") { row ->
            row.split(Seam).mapIndexed { i, part ->
                if (i == 0) part else part.replaceFirstChar { it.titlecase(locale) }
            }.joinToString("\n")
        }

    private fun locale(context: Context): Locale =
        context.resources.configuration.locales.takeIf { !it.isEmpty }?.get(0) ?: Locale.getDefault()

    /**
     * The first of [candidates] that fits in [lines] visual lines, or the last one when none
     * does: a sentence is offered longest first, and the shortest form is the fallback that
     * is said whatever the width.
     */
    fun firstThatFits(context: Context, candidates: List<String>, lines: Int = 1): String {
        require(candidates.isNotEmpty()) { "nothing to fit" }
        val paint = paint(context)
        val width = textWidthPx(context)
        return candidates.firstOrNull { lines(it, paint, width) <= lines } ?: candidates.last()
    }
}
