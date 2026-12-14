package com.callbackdev.chiaro.widget

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The text widget's forms, its type scale and the order its budgets spend in (committente,
 * 19 set 2026, over two device passes).
 *
 * The card has nothing drawn on it, so there is no screenshot that says whether it is
 * right — only the arithmetic, which is exactly why the arithmetic lives in
 * `TextWidgetLayout.kt` and is pinned here. The fixtures are the household's own reference
 * sizes, the ones `NowWidgetLayoutTest` reads off the reference device: a one-row card is
 * ~85 dp tall (~101 on the other launcher seen to grant one), two cells are ~159 dp wide,
 * three ~250, four ~340, and a four-by-two is ~340 × 189.
 */
class TextWidgetLayoutTest {

    /** A slot and the space it has to fit in are two routes through the same arithmetic, so
     * they land on the same dp and meet exactly. A hundredth of a dp of float slack, because
     * an estimate to that precision is not a layout claim. */
    private fun assertFits(what: String, taken: Dp, available: Dp) =
        assertTrue(
            "$what: ${taken.value} dp into ${available.value}",
            taken.value <= available.value + 0.01f
        )

    private val twoByOne = DpSize(159.dp, 85.dp)
    private val threeByOne = DpSize(250.dp, 85.dp)
    private val fourByOne = DpSize(340.dp, 85.dp)
    private val tallRow = DpSize(340.dp, 101.dp)
    private val fourByTwo = DpSize(340.dp, 189.dp)
    private val twoByTwo = DpSize(159.dp, 189.dp)
    private val threeByTwo = DpSize(250.dp, 189.dp)
    private val fourByThree = DpSize(340.dp, 293.dp)

    @Test
    fun `three cells already carry the sentence, two do not`() {
        assertEquals(TextForm.LINE, textForm(twoByOne))
        assertEquals(TextForm.ROW, textForm(threeByOne))
        assertEquals(TextForm.ROW, textForm(fourByOne))
        assertEquals(TextForm.ROW, textForm(tallRow))
    }

    /** The one place this card beats the Now widget on the same grant, and the reason is
     * arithmetic: the glyph and its 8 dp gap that card puts in front of its number, in a
     * column this card leaves to the number alone (15 nov 2026). */
    @Test
    fun `the Now widget's narrow card is this card's wide one`() {
        assertEquals(NowLayout.NARROW, nowLayout(DpSize(250.dp, 82.dp)))
        assertEquals(TextForm.ROW, textForm(threeByOne))
    }

    @Test
    fun `two rows are the panel from four cells and the stack under it`() {
        assertEquals(TextForm.PANEL, textForm(fourByTwo))
        assertEquals(TextForm.PANEL, textForm(fourByThree))
        // Four cells on a five-column grid still qualifies; three cells do not.
        assertEquals(TextForm.PANEL, textForm(DpSize(320.dp, 189.dp)))
        assertEquals(TextForm.STACK, textForm(threeByTwo))
        assertEquals(TextForm.STACK, textForm(twoByTwo))
        // The height threshold is the household's, and one dp under it is still a row.
        assertEquals(TextForm.PANEL, textForm(DpSize(340.dp, 150.dp)))
        assertEquals(TextForm.ROW, textForm(DpSize(340.dp, 149.dp)))
    }

    /**
     * The leading column is not a share of the row: it is what a long place name needs,
     * bounded below by [TextWordsMin] and above by the sentence's own minimum. The device
     * pass that asked for this printed «Cavenago di Bri…» in a 126 dp column while the
     * other column held 174 dp of white space.
     */
    @Test
    fun `the leading column is what the place name needs, not a share of the row`() {
        // 340 − 14 − 14 − 12 = 300 of words; the sentence keeps 104 and the name takes
        // what it wants, which is 168.
        assertEquals(TextPlaceColumnIdeal.value, textLeadingColumn(fourByOne).value, 0.01f)
        assertEquals(132f, textSentenceColumn(fourByOne).value, 0.01f)
        // «⌖ Cavenago di Brianza» is 145 dp of name plus the pin's box and its air.
        assertTrue(textLeadingColumn(fourByOne) >= 145.dp + TextFactSp.dp + 4.dp)
        // Three cells: 210 of words, so the name gets 106 and the sentence lands exactly
        // on its minimum — the form this card gains at three cells is not given back.
        assertEquals(106f, textLeadingColumn(threeByOne).value, 0.01f)
        assertEquals(TextSentenceColumnMin.value, textSentenceColumn(threeByOne).value, 0.01f)
        assertEquals(TextForm.ROW, textForm(threeByOne))
        // Two cells: the floor, and 23 dp left over, which is no column at all.
        assertEquals(TextWordsMin.value, textLeadingColumn(twoByOne).value, 0.01f)
        assertEquals(23f, textSentenceColumn(twoByOne).value, 0.01f)
    }

    @Test
    fun `the number fills the row the way the other cards' glyph fills it`() {
        // 85 − 14 − 21.12 (the place at the family's inset, its 16 sp line; 7 dic 2026) −
        // 19.41 (the margin under the baseline, the place's capitals' over them; 8 dic 2026)
        // = 30.47 dp above the baseline: a line box of 38.34 dp, 29.0 sp.
        assertEquals(29.049f, textRowHeroSp(fourByOne, 1f, stale = false), 0.01f)
        // A stale marker is never dropped, so it is paid for out of the number: on this row
        // the number is on old data's own floor, which is the reason it has one.
        assertEquals(TextHeroStaleFloor, textRowHeroSp(fourByOne, 1f, stale = true), 0.01f)
        // On a wider phone's 96 dp row old data pays it above the floor: 28.5 sp.
        assertEquals(28.535f, textRowHeroSp(DpSize(398.dp, 96.dp), 1f, stale = true), 0.01f)
        assertTrue(TextHeroStaleFloor < TextHeroFloor)
        // The taller row the other launcher grants would print 44.3 sp without the cap.
        assertEquals(TextHeroRowMax, textRowHeroSp(tallRow, 1f, stale = false), 0.01f)
        // A reader's larger font scale grows the lines around it, so the number yields.
        assertTrue(
            textRowHeroSp(fourByOne, 1.3f, stale = false) <
                textRowHeroSp(fourByOne, 1f, stale = false)
        )
    }

    /** A card too narrow to hold the number it computed would clip it, so the width has a
     * guard of its own. On a card with two columns the leading one's floor (96 dp, good for
     * 45 sp) already clears the row's ceiling, so the guard bites only where there is one
     * column: the narrow one-row form and a one-cell-wide tall card. */
    @Test
    fun `the number is capped by the column it really has`() {
        assertEquals(29.049f, textRowHeroSp(fourByOne, 1f, stale = false), 0.01f)
        // One cell wide, one row: no second column, so the whole 110 − 28 = 82 dp is the
        // measure, and 82 / 2.1 = 39.05 sp — over what the height gives since 7 dic 2026, so
        // the height sets it; on a taller row the guard bites.
        assertEquals(TextForm.LINE, textForm(DpSize(110.dp, 85.dp)))
        assertEquals(29.049f, textRowHeroSp(DpSize(110.dp, 85.dp), 1f, stale = false), 0.01f)
        assertEquals(39.048f, textRowHeroSp(DpSize(110.dp, 101.dp), 1f, stale = false), 0.01f)
        // One cell wide and two tall: the same 82 dp, against a budget that would
        // otherwise have taken the number to its ceiling.
        val narrowStack = textStackPlan(
            DpSize(110.dp, 189.dp), 1f,
            stale = false, sentence = true, warning = false, range = false
        )
        assertEquals(39.048f, narrowStack.heroSp, 0.01f)
    }

    @Test
    fun `the trailing column spends on the sentence first and grows it last`() {
        // Nothing else to say: three lines of prose on the reference four-cell row.
        assertEquals(
            TextRowPlan(sentenceLines = 3, showWarning = false, showRange = false),
            textRowPlan(fourByOne, 1f, sentence = true, warning = false, range = false)
        )
        // A warning takes one of those lines, never the first.
        assertEquals(
            TextRowPlan(sentenceLines = 2, showWarning = true, showRange = false),
            textRowPlan(fourByOne, 1f, sentence = true, warning = true, range = false)
        )
        // Both facts, and the sentence is down to the line it is guaranteed.
        assertEquals(
            TextRowPlan(sentenceLines = 1, showWarning = true, showRange = true),
            textRowPlan(fourByOne, 1f, sentence = true, warning = true, range = true)
        )
        // With the sentence switched off the column is facts alone, and nothing pads it.
        assertEquals(
            TextRowPlan(sentenceLines = 0, showWarning = true, showRange = true),
            textRowPlan(fourByOne, 1f, sentence = false, warning = true, range = true)
        )
    }

    /**
     * The sentence's own lines come before the range (7 dic 2026): «Umbrella tomorrow from
     * 21:00» takes three lines in the reference column's 132 dp, and the range cut it to
     * «tomorrow from 2…», the hour gone.
     */
    @Test
    fun `a sentence that needs the column is never cut for the range`() {
        // Two lines: the range keeps its line under them, as before.
        assertEquals(
            TextRowPlan(sentenceLines = 2, showWarning = false, showRange = true),
            textRowPlan(fourByOne, 1f, sentence = true, warning = false, range = true, sentenceNeeds = 2)
        )
        // Three: the sentence whole, and the range steps aside for the day.
        assertEquals(
            TextRowPlan(sentenceLines = 3, showWarning = false, showRange = false),
            textRowPlan(fourByOne, 1f, sentence = true, warning = false, range = true, sentenceNeeds = 3)
        )
        // A warning still comes before the sentence's second line, the range after it.
        assertEquals(
            TextRowPlan(sentenceLines = 2, showWarning = true, showRange = false),
            textRowPlan(fourByOne, 1f, sentence = true, warning = true, range = true, sentenceNeeds = 2)
        )
        // A sentence of one line leaves both facts their lines.
        assertEquals(
            TextRowPlan(sentenceLines = 1, showWarning = true, showRange = true),
            textRowPlan(fourByOne, 1f, sentence = true, warning = true, range = true, sentenceNeeds = 1)
        )
        // More than the column holds: as many as fit, and nothing else.
        assertEquals(
            TextRowPlan(sentenceLines = 3, showWarning = false, showRange = false),
            textRowPlan(fourByOne, 1f, sentence = true, warning = false, range = true, sentenceNeeds = 5)
        )
        // Switched off, the count is nobody's business.
        assertEquals(
            TextRowPlan(sentenceLines = 0, showWarning = false, showRange = true),
            textRowPlan(fourByOne, 1f, sentence = false, warning = false, range = true, sentenceNeeds = 3)
        )
    }

    @Test
    fun `a one-row card has a line for the warning, a squeezed one does not`() {
        assertTrue(textRowHasFactLine(fourByOne, 1f, sentence = true))
        assertTrue(textRowHasFactLine(threeByOne, 1f, sentence = true))
        // 50 dp of row: one line of sentence and nothing after it. A section that does
        // not fit is not drawn.
        assertFalse(textRowHasFactLine(DpSize(340.dp, 50.dp), 1f, sentence = true))
    }

    /**
     * The panel's number stands beside the words, not under them, so it may be as tall as
     * the block beside it — two lines of sentence, the warning and the range is 89.8 dp
     * against the 84.5 a 64 sp line box occupies.
     */
    @Test
    fun `the panel's number is as tall as the column beside it`() {
        val plan = textPanelPlan(
            fourByTwo, 1f,
            stale = false, sentence = true, warning = false, range = true
        )
        assertEquals(TextHeroPanelMax, plan.heroSp, 0.01f)
        assertEquals(2, plan.sentenceLines)
        assertTrue(plan.showRange)
        // The block it must not outgrow, at its fullest.
        val block = textLineHeight(TextSentenceSp, 1f) * TextPanelSentenceMaxLines +
            textLineHeight(TextFactSp, 1f) * 2
        assertTrue(textLineHeight(TextHeroPanelMax, 1f) <= block)
        // And it is bigger than anything a one-row card can print, which is the point.
        assertTrue(plan.heroSp > TextHeroRowMax)
    }

    /** Neither of the panel's columns can overflow: the left is paid out of the height
     * without the place and the stale marker, the right without the place. */
    @Test
    fun `the panel fits at every grant that is one`() {
        listOf(
            DpSize(300.dp, 150.dp), DpSize(320.dp, 189.dp), fourByTwo, fourByThree,
            DpSize(520.dp, 400.dp)
        ).forEach { size ->
            listOf(false, true).forEach { stale ->
                listOf(1f, 1.3f).forEach { scale ->
                    val plan = textPanelPlan(
                        size, scale, stale = stale,
                        sentence = true, warning = true, range = true
                    )
                    val place = textLineHeight(TextFactSp, scale)
                    val left = textLineHeight(plan.heroSp, scale) +
                        (if (stale) textLineHeight(TextStaleSp, scale) else 0.dp)
                    val right = textLineHeight(TextSentenceSp, scale) * plan.sentenceLines +
                        (if (plan.showWarning) textLineHeight(TextFactSp, scale) else 0.dp) +
                        (if (plan.showRange) textLineHeight(TextFactSp, scale) else 0.dp)
                    val used = place + maxOf(left, right)
                    assertTrue(
                        "$size at scale $scale (stale=$stale) needs ${used.value} of " +
                            "${(size.height - WidgetCardPadding * 2).value}",
                        used <= size.height - WidgetCardPadding * 2
                    )
                }
            }
        }
    }

    /** The panel's leading column is fixed, because what stands in it is one figure: it
     * holds «−12°» at the ceiling with a couple of dp to spare, and the rest goes to the
     * sentence. */
    @Test
    fun `the panel splits its width for the figure, not for a name`() {
        assertTrue(TextPanelLeading.value >= TextHeroPanelMax * 2.1f)
        assertEquals(160f, textPanelSentenceColumn(fourByTwo).value, 0.01f)
        // The narrowest card that is a panel at all still clears the sentence's minimum.
        assertTrue(textPanelSentenceColumn(DpSize(TextPanelMinWidth, 189.dp)) >= TextSentenceColumnMin)
    }

    @Test
    fun `a narrow tall card pays the number first and the facts after`() {
        val plan = textStackPlan(
            twoByTwo, 1f,
            stale = false, sentence = true, warning = false, range = true
        )
        // 189 − 28 − 21.12 (place) = 139.88; the number reserves 52.8, two lines of the
        // 16 sp sentence take 42.24 and the range 21.12, and what is left goes back to the
        // number, which reaches its 56 sp ceiling (it was 53.97 under an 18 sp sentence).
        assertEquals(56f, plan.heroSp, 0.01f)
        assertEquals(2, plan.sentenceLines)
        assertTrue(plan.showRange)
    }

    @Test
    fun `on a narrow tall card the warning outranks the day's range`() {
        val plan = textStackPlan(
            twoByTwo, 1f,
            stale = true, sentence = true, warning = true, range = true
        )
        assertTrue(plan.showWarning)
        assertFalse(plan.showRange)
        // The stale marker and the warning both cost the number, and it stays well over
        // its floor.
        assertEquals(46.97f, plan.heroSp, 0.01f)
    }

    @Test
    fun `both tall forms ask for the warning's line the way the one-row card does`() {
        assertTrue(textStackHasFactLine(twoByTwo, 1f, stale = false, sentence = true))
        assertTrue(textPanelHasFactLine(fourByTwo, 1f, sentence = true))
    }

    /** Never three on a tall card: the Now widget's tall card made the same call for the
     * same reason, and here the third line is worth more to the number than to the prose. */
    @Test
    fun `a tall card's sentence stops at two lines`() {
        listOf(twoByTwo, DpSize(159.dp, 293.dp), DpSize(159.dp, 397.dp)).forEach { size ->
            val plan = textStackPlan(
                size, 1f, stale = false, sentence = true, warning = false, range = true
            )
            assertEquals(TextStackSentenceMaxLines, plan.sentenceLines)
        }
        listOf(fourByTwo, fourByThree, DpSize(340.dp, 397.dp)).forEach { size ->
            val plan = textPanelPlan(
                size, 1f, stale = false, sentence = true, warning = false, range = true
            )
            assertEquals(TextPanelSentenceMaxLines, plan.sentenceLines)
        }
    }

    /**
     * The weather glyph (committente, 20 set 2026) is drawn only into space the card
     * already leaves empty, so the promise worth pinning is not where it goes but what it
     * costs: **nothing**. Every plan on this card is computed without it, and these are the
     * sizes that fall out of the air that is left: the number's line box whole, or nothing
     * (7 dic 2026, the Now widget's row rule).
     */
    @Test
    fun `the glyph rides in the air beside the number on a one-row card`() {
        // 340: the name's column is 168, the widest number it can print is 61.0, and the
        // glyph is the number's own line box, 38.3.
        assertEquals(38.34f, textRowIconSize(fourByOne, 1f).value, 0.01f)
        assertEquals(38.34f, textRowIconSize(DpSize(320.dp, 85.dp), 1f).value, 0.01f)
        assertEquals(38.34f, textRowIconSize(DpSize(430.dp, 85.dp), 1f).value, 0.01f)
        // The taller row the other launcher grants has a taller line to fill.
        assertEquals(58.08f, textRowIconSize(tallRow, 1f).value, 0.01f)
        // Two cells: no second column, so the whole width is the number's and there is
        // room for a glyph at the card's own trailing edge.
        assertEquals(38.34f, textRowIconSize(twoByOne, 1f).value, 0.01f)
    }

    /**
     * Three cells drew no glyph from 20 set 2026 (committente: the glyph only in air the card
     * already leaves) to 8 dic 2026: beside the widest number there were 36.2 dp of air
     * against a 43.9 dp line, the width this card spends on its sentence. The number went to
     * 29.0 sp when the bottom margin came to mirror the top one, and the same rule finds 45.0 dp
     * of air against a 38.3 dp line: the glyph is drawn, and still costs nothing.
     */
    @Test
    fun `three cells on one row draw the glyph where the air holds it`() {
        assertEquals(TextForm.ROW, textForm(threeByOne))
        assertEquals(38.34f, textRowIconSize(threeByOne, 1f).value, 0.01f)
        assertEquals(38.34f, textRowIconSize(DpSize(256.dp, 85.dp), 1f).value, 0.01f)
        // One cell: the number fills its own column, so there is nothing to give.
        assertEquals(0f, textRowIconSize(DpSize(110.dp, 85.dp), 1f).value, 0.001f)
        // A reader's larger font scale grows the text and shrinks the air, and the glyph
        // yields rather than the words: at three cells and 1.3 the number is on its floor and
        // its line, 44.6 dp, is more than the 35 dp of air beside it.
        assertEquals(0f, textRowIconSize(threeByOne, 1.3f).value, 0.001f)
    }

    @Test
    fun `the narrow tall card gives the glyph the number's line, where it has one`() {
        val plan = textStackPlan(
            threeByTwo, 1f, stale = false, sentence = true, warning = false, range = true
        )
        assertEquals(73.92f, textStackIconSize(threeByTwo, 1f, plan.heroSp).value, 0.01f)
        // Two cells: the number takes every leftover dp, so there is no air to take and
        // taking it from the number would be changing the text.
        val narrow = textStackPlan(
            twoByTwo, 1f, stale = false, sentence = true, warning = false, range = true
        )
        assertEquals(0f, textStackIconSize(twoByTwo, 1f, narrow.heroSp).value, 0.001f)
    }

    @Test
    fun `the panel hangs the glyph in the band it keeps empty by construction`() {
        val plan = textPanelPlan(
            fourByTwo, 1f, stale = false, sentence = true, warning = false, range = true
        )
        // 76.52 of band under a 16 sp sentence (71.24 under the 18 it had), less the 13.01
        // that lifts the range onto the number's baseline.
        assertEquals(63.51f, textPanelIconSize(fourByTwo, 1f, plan).value, 0.01f)
        // A sentence measured to fit one line gives its reserved second line back.
        val short = textPanelPlan(
            fourByTwo, 1f, stale = false, sentence = true, warning = false, range = true,
            sentenceFitsOneLine = true
        )
        assertEquals(84.63f, textPanelIconSize(fourByTwo, 1f, short).value, 0.01f)
        // The stale marker lives in the LEADING column, under the number, so it never
        // costs the glyph a dp — which is the reason the band is measured against the
        // trailing column and not against the taller of the two. On a stale card the
        // columns share the marker's baseline, so there is no lift to pay either.
        val stale = textPanelPlan(
            fourByTwo, 1f, stale = true, sentence = true, warning = false, range = true
        )
        assertEquals(76.52f, textPanelIconSize(fourByTwo, 1f, stale).value, 0.01f)
        // A warning's word is a line the card grew for a reason, and the drawing yields.
        val warned = textPanelPlan(
            fourByTwo, 1f, stale = false, sentence = true, warning = true, range = true
        )
        assertTrue(textPanelIconSize(fourByTwo, 1f, warned) < textPanelIconSize(fourByTwo, 1f, plan))
        // Three rows: all band, so the family's own ceiling is what stops it.
        val tall = textPanelPlan(
            fourByThree, 1f, stale = false, sentence = true, warning = false, range = true
        )
        assertEquals(104f, textPanelIconSize(fourByThree, 1f, tall).value, 0.01f)
        // The shortest card that is a panel at all has no band to spare.
        val squeezed = DpSize(300.dp, 150.dp)
        val tight = textPanelPlan(
            squeezed, 1f, stale = false, sentence = true, warning = false, range = true
        )
        assertEquals(0f, textPanelIconSize(squeezed, 1f, tight).value, 0.001f)
    }

    /** Everything a one-row card stacks from its top, on a stale card: the family's inset
     * the place stands at, the place's line, the number the budget sized, and the marker that
     * is never dropped. The air under them is the card's headroom. */
    private fun oneRowColumn(size: DpSize, scale: Float): Dp =
        RowPlaceTop + textLineHeight(TextFactSp, scale) +
            textLineHeight(textRowHeroSp(size, scale, stale = true), scale) +
            textLineHeight(TextStaleSp, scale)

    /**
     * **The bottom margin is the top one** (committente, 8 dic 2026: «il margine basso sia
     * uguale a quello alto»). The top margin is the inset over the place's line and the room
     * in it above a capital; the bottom one is the air under the number and its descent. Where
     * the number is neither on its floor nor at its ceiling the two are equal and the block
     * spends the card's whole height, so the arithmetic is pinned at the grants that have it.
     */
    @Test
    fun `a one-row card's number stands as far over the bottom as the place's capitals under the top`() {
        val rows = listOf(twoByOne, threeByOne, fourByOne, DpSize(340.dp, 82.dp), DpSize(398.dp, 96.dp))
        rows.forEach { size ->
            listOf(0.85f, 1f).forEach { scale ->
                val sp = textRowHeroSp(size, scale, stale = false)
                val air = rowAir(size.height, scale, sp)
                val underBaseline = air + (sp * TextDescentEm * scale).dp
                assertEquals("$size/$scale: the two margins", rowMargin(scale).value, underBaseline.value, 0.01f)
                // At its ceiling the number leaves more than the block, and the more goes
                // between the place and the number ([RowLeading]): the margins hold anyway.
                if (sp >= TextHeroRowMax) return@forEach
                assertEquals(
                    "$size/$scale: the block is the card, to the dp",
                    size.height.value,
                    (RowPlaceTop + textLineHeight(TextFactSp, scale) + textLineHeight(sp, scale) + air).value,
                    0.01f
                )
            }
        }
        // 14 dp of inset and 0.338 em of a 16 sp line over a capital: 19.4 dp, where the
        // committente's screenshot gave 19.5, read at 2.36 px/dp (16.4 at the device's 2.8125,
        // where his text, smaller than the default, makes the capital lower too).
        assertEquals(19.41f, rowMargin(1f).value, 0.01f)
        // Old data keeps the fresh card's air: the marker is paid out of the number.
        val wider = DpSize(398.dp, 96.dp)
        assertEquals(
            rowAir(96.dp, 1f, textRowHeroSp(wider, 1f, stale = false)).value,
            (wider.height - oneRowColumn(wider, 1f)).value,
            0.01f
        )
    }

    /**
     * **The air under the block is the card's headroom**, now that the place stands at the
     * family's inset and only the bottom has air to give: a face whose top-to-bottom box is 4%
     * past the estimate ([TallerBox], the shape of the error behind «Aggiornato 2 ore fa»
     * tagliato in basso, committente, 22 set 2026) grows into it before the last line is cut,
     * fresh and stale, at the reader's default size and under it.
     */
    @Test
    fun `the air under the block carries a font box taller than the estimate`() {
        listOf(twoByOne, threeByOne, fourByOne).forEach { size ->
            listOf(0.85f, 1f).forEach { scale ->
                val stale = RowPlaceTop + (oneRowColumn(size, scale) - RowPlaceTop) * TallerBox
                assertFits("$size/$scale: old data", stale, size.height)
                val sp = textRowHeroSp(size, scale, stale = false)
                val fresh = RowPlaceTop + (textLineHeight(TextFactSp, scale) + textLineHeight(sp, scale)) * TallerBox
                assertFits("$size/$scale: fresh", fresh, size.height)
            }
        }
    }

    /** A font box 4% taller than [textLineHeight]'s estimate: the shape of the error the
     * headroom absorbs, sized so it is a few dp on a one-row card rather than a claim about
     * one launcher's font. */
    private val TallerBox = 1.04f

    @Test
    fun `only the one-row forms lend their vertical inset back`() {
        // The two forms that centre what they hold, so a symmetric inset is free to go.
        assertEquals(0f, textCardPaddingVertical(TextForm.ROW).value, 0.001f)
        assertEquals(0f, textCardPaddingVertical(TextForm.LINE).value, 0.001f)
        // The stack and the panel pin an eyebrow to the top and a block to the bottom, so
        // there the inset is a position; a card with no report yet has no form at all.
        assertEquals(WidgetCardPadding, textCardPaddingVertical(TextForm.STACK))
        assertEquals(WidgetCardPadding, textCardPaddingVertical(TextForm.PANEL))
        assertEquals(WidgetCardPadding, textCardPaddingVertical(null))
        // And what the budget spends is what the card lends back, in one place.
        assertEquals(WidgetCardPaddingSnug * 2, TextRowHeadroom)
        assertTrue(textOneRow(TextForm.ROW) && textOneRow(TextForm.LINE))
        assertFalse(textOneRow(TextForm.STACK) || textOneRow(TextForm.PANEL) || textOneRow(null))
    }

    /**
     * **Where the headroom stops, on the record.** From font scale 1.15 an 85 dp row with old
     * data overruns: the number is on its floor ([TextHeroStaleFloor]) and has nothing left to
     * pay the marker with, so the column wants 86.9 dp at 1.15 and 96.4 at 1.3 with no air at
     * all, and the marker, the last line, loses part of its descent. It did since 7 dic 2026,
     * when the place went down to the family's inset (this test counted the inset's 8 dp and not
     * its 14 until the day after, and read 80.9). The only dp left are the number's own under
     * its floor or the top margin the committente asked to keep, both decisions of their own,
     * so it is written down rather than quietly made here (PLANNING, 8 dic 2026, «Aperto»).
     */
    @Test
    fun `the largest font on the shortest row is past what any inset can carry`() {
        assertEquals(TextHeroStaleFloor, textRowHeroSp(fourByOne, 1.3f, stale = true), 0.01f)
        assertEquals(TextHeroStaleFloor, textRowHeroSp(fourByOne, 1.15f, stale = true), 0.01f)
        assertTrue(
            "the 1.15 column is ${oneRowColumn(fourByOne, 1.15f).value} dp of an 85 dp card",
            oneRowColumn(fourByOne, 1.15f) > fourByOne.height
        )
        assertEquals(86.87f, oneRowColumn(fourByOne, 1.15f).value, 0.01f)
        // At the reader's default size it is inside the card with 7.6 dp of air.
        assertFits("scale 1", oneRowColumn(fourByOne, 1f) + 7.6.dp, fourByOne.height)
    }

    /**
     * The promise the whole feature rests on, asserted rather than reviewed: **the glyph
     * fits in space the card was already leaving empty.** The failure mode is not an ugly
     * card, it is a line of sentence or a stale marker quietly clipped on somebody's home
     * screen the day they turn the switch on — which is exactly the kind of thing nobody
     * reports as a bug.
     */
    @Test
    fun `the glyph never takes a dp from anything the card already drew`() {
        val oneRow = listOf(twoByOne, threeByOne, fourByOne, tallRow, DpSize(300.dp, 85.dp))
        oneRow.forEach { size ->
            listOf(1f, 1.3f, 0.85f).forEach { scale ->
                val icon = textRowIconSize(size, scale)
                if (icon <= 0.dp) return@forEach
                val column = if (textForm(size) == TextForm.LINE) {
                    size.width - WidgetCardPadding - WidgetCardPaddingLeading
                } else {
                    textLeadingColumn(size)
                }
                listOf(false, true).forEach { stale ->
                    val hero = textRowHeroSp(size, scale, stale)
                    // Under the place's line, on a fresh card and on a stale one: the band
                    // the glyph sits in is everything the column holds below that line.
                    val band = textLineHeight(hero, scale) +
                        (if (stale) textLineHeight(TextStaleSp, scale) else 0.dp)
                    assertFits("$size/$scale stale=$stale: glyph over the place line", icon, band)
                    // And clear of the number itself, at its widest.
                    assertFits(
                        "$size/$scale stale=$stale: glyph over the number",
                        icon, column - (hero * TempEmWidth * scale).dp
                    )
                }
                // Clear of the stale marker too: six ems of its own size is «7 giorni fa»
                // with room to spare, and the glyph never comes within that of the start.
                assertTrue(
                    "$size/$scale: glyph over the stale marker",
                    column - icon >= (TextStaleSp * 6f).dp
                )
            }
        }
    }

    @Test
    fun `neither tall form grows to make room for the glyph`() {
        listOf(twoByTwo, threeByTwo, DpSize(250.dp, 293.dp)).forEach { size ->
            listOf(1f, 1.3f).forEach { scale ->
                listOf(false, true).forEach { stale ->
                    val plan = textStackPlan(
                        size, scale, stale, sentence = true, warning = true, range = true
                    )
                    val icon = textStackIconSize(size, scale, plan.heroSp)
                    // It rides the number's own line and is never taller than it, so the
                    // row it shares is the line the budget already paid for.
                    assertFits(
                        "$size/$scale: glyph taller than the number's line",
                        icon, textLineHeight(plan.heroSp, scale)
                    )
                    assertFits(
                        "$size/$scale: glyph over the number", icon,
                        size.width - WidgetCardPadding - WidgetCardPaddingLeading -
                            (plan.heroSp * TempEmWidth * scale).dp
                    )
                }
            }
        }
        listOf(fourByTwo, fourByThree, DpSize(320.dp, 189.dp), DpSize(300.dp, 150.dp)).forEach { size ->
            listOf(1f, 1.3f).forEach { scale ->
                listOf(false, true).forEach { stale ->
                    val plan = textPanelPlan(
                        size, scale, stale, sentence = true, warning = true, range = true
                    )
                    val icon = textPanelIconSize(size, scale, plan)
                    val fact = textLineHeight(TextFactSp, scale)
                    val trailing = textLineHeight(TextSentenceSp, scale) * plan.sentenceLines +
                        (if (plan.showWarning) fact else 0.dp) +
                        (if (plan.showRange) fact else 0.dp)
                    // The glyph grows the trailing column upward into the band the spacer
                    // was holding, and the eyebrow plus the whole column still fit.
                    assertFits(
                        "$size/$scale stale=$stale: the panel grew for the glyph",
                        fact + icon + trailing, size.height - WidgetCardPadding * 2
                    )
                    assertFits(
                        "$size/$scale: glyph wider than the column it sits in",
                        icon, textPanelSentenceColumn(size) + TextIconEdgeGive
                    )
                }
            }
        }
    }

    /** A glyph that met the card's edge at the words' inset would read 10 dp too far in
     * (the Now widget measured it); the card gives it the glyph's inset and every text that
     * reached that edge pays the difference back, which is what keeps the promise literal. */
    @Test
    fun `the edge the glyph meets is a glyph's edge`() {
        assertEquals(10f, TextIconEdgeGive.value, 0.001f)
        assertEquals(WidgetCardPadding, WidgetCardPaddingLeading + TextIconEdgeGive)
    }

    /** The inset and the give-back are one condition read twice, so a line of words
     * measures against [WidgetCardPadding] on every form and either side of the switch. */
    @Test
    fun `what the card keeps at its trailing edge, the words are given back`() {
        (TextForm.entries + null).forEach { form ->
            listOf(false, true).forEach { showIcon ->
                assertEquals(
                    "$form/icon=$showIcon: the words' measure moved",
                    WidgetCardPadding,
                    textCardPaddingEnd(form, showIcon) + textEdgeGive(form, showIcon)
                )
            }
        }
        // ROW is the one form whose glyph never meets the card: it is interior, inside
        // the name's own column, so that edge is never given away in the first place.
        assertEquals(WidgetCardPadding, textCardPaddingEnd(TextForm.ROW, true))
        assertEquals(0.dp, textEdgeGive(TextForm.ROW, true))
        // A card with no report yet draws no glyph, so it has none to make room for.
        assertEquals(WidgetCardPadding, textCardPaddingEnd(null, true))
    }

    /**
     * The regression that put the pair in one place (21 set 2026): the edge went to the
     * glyph on the reader's switch alone, while the words paid it back only where a glyph
     * really came out of [textIconSize] — so on every grant too small for one the card
     * moved every line 10 dp towards its 24 dp corner and drew nothing there at all.
     *
     * Both of these grants ask for the glyph and get none, and both still write at 14.
     */
    @Test
    fun `a card with no room for a glyph keeps the words' own edge`() {
        val narrow = textStackPlan(
            twoByTwo, 1f, stale = false, sentence = true, warning = false, range = true
        )
        assertEquals(0f, textStackIconSize(twoByTwo, 1f, narrow.heroSp).value, 0.001f)
        assertEquals(TextIconEdgeGive, textEdgeGive(TextForm.STACK, showIcon = true))
        // The reference panel at a reader's larger font scale: the same question, and the
        // band between the eyebrow and the block has gone to the words.
        val panel = textPanelPlan(
            fourByTwo, 1.3f, stale = false, sentence = true, warning = true, range = true
        )
        assertEquals(0f, textPanelIconSize(fourByTwo, 1.3f, panel).value, 0.001f)
        assertEquals(TextIconEdgeGive, textEdgeGive(TextForm.PANEL, showIcon = true))
    }

    /** The inverse the whole file rests on: a size asked for a line box, and the line box
     * asked back for the size. */
    @Test
    fun `the line box inverts`() {
        listOf(11f, 16f, 18f, 30f, 64f).forEach { sp ->
            listOf(1f, 1.3f, 0.85f).forEach { scale ->
                assertEquals(sp, textSizeForLine(textLineHeight(sp, scale), scale), 0.001f)
            }
        }
        assertEquals(0f, textSizeForLine((-10).dp, 1f), 0.001f)
    }

    /** The four ranks are ordered by size, and never by one axis alone: the hero is larger
     * than everything under it; the sentence and the facts share the scale's 16 sp since
     * 13 ott 2026 and sort by weight and ink, Medium and strong over Regular and quiet. */
    @Test
    fun `the ranks are ordered`() {
        assertTrue(TextHeroFloor > TextSentenceSp)
        assertTrue(TextSentenceSp >= TextFactSp)
        assertTrue(TextFactSp > TextStaleSp)
        assertTrue(TextHeroStackFloor in TextHeroFloor..TextHeroMax)
        assertTrue(TextHeroMax < TextHeroPanelMax)
    }

    /**
     * The hero's degree (8 dic 2026, [DegreeRingShare]): a ring 36% of the figures' height, its
     * top on theirs, inside their line box over the baseline; at the committente's 34 sp, 8.7 dp
     * on figures of 24.2, where the phone's own sign stood 11.6. With its air it takes 0.30 em,
     * under the 0.4 the width guard counts for the font's sign ([TempEmWidth]).
     */
    @Test
    fun `the hero's degree is a ring on the figures' top`() {
        val em = 34.dp
        val face = RobotoRowFace
        val figures = em * face.capEm
        assertEquals(8.70f, degreeRingSize(em, face).value, 0.01f)
        assertEquals(DegreeRingShare, degreeRingSize(em, face) / figures, 0.001f)
        // Its top is where the capitals start under the line box's top, and its foot is over
        // the baseline: a mark at the figures' shoulder, never beside their foot.
        assertEquals((em * face.topEm - figures).value, degreeRingTop(em, face).value, 0.001f)
        assertTrue(degreeRingTop(em, face) + degreeRingSize(em, face) < em * face.topEm)
        assertEquals(1.36f, degreeRingGap(em).value, 0.01f)
        assertTrue((degreeRingGap(em) + degreeRingSize(em, face)) / em < 0.4f)
        // At every size it scales with the figures, so it is one proportion on every card.
        listOf(16.dp, 21.dp, 29.05.dp, 44.dp, 56.dp).forEach { size ->
            assertEquals(DegreeRingShare, degreeRingSize(size, face) / (size * face.capEm), 0.001f)
        }
    }
}

/**
 * «Più tardi» (23 set 2026): the next hours as lines of type on a tall card. What is pinned
 * is the promise the switch makes — it only ever takes air the card was leaving empty — and
 * the two things that make a table a table: whole rows, and hours three apart on the clock.
 */
class TextLaterTest {

    private val twoByTwo = DpSize(159.dp, 189.dp)
    private val threeByTwo = DpSize(250.dp, 189.dp)
    private val fourByTwo = DpSize(340.dp, 189.dp)
    private val twoByThree = DpSize(159.dp, 293.dp)
    private val threeByThree = DpSize(250.dp, 293.dp)
    private val fourByThree = DpSize(340.dp, 293.dp)

    private val combos = listOf(false, true).flatMap { stale ->
        listOf(false, true).flatMap { warning ->
            listOf(false, true).map { range -> Triple(stale, warning, range) }
        }
    }

    @Test
    fun `the reference two-row cards have no air for a table`() {
        listOf(twoByTwo, threeByTwo).forEach { size ->
            combos.forEach { (stale, warning, range) ->
                val plan = textStackPlan(size, 1f, stale, true, warning, range, later = true)
                assertEquals("$size stale=$stale", 0, plan.laterRows)
            }
        }
        combos.forEach { (stale, warning, range) ->
            val plan = textPanelPlan(fourByTwo, 1f, stale, true, warning, range, later = true)
            assertEquals("4x2 stale=$stale", 0, plan.laterRows)
        }
    }

    @Test
    fun `three rows high, every form carries at least two hours`() {
        listOf(twoByThree, threeByThree).forEach { size ->
            combos.forEach { (stale, warning, range) ->
                val plan = textStackPlan(size, 1f, stale, true, warning, range, later = true)
                assertTrue("$size stale=$stale warning=$warning", plan.laterRows >= TextLaterMinRows)
            }
        }
        combos.forEach { (stale, warning, range) ->
            val plan = textPanelPlan(fourByThree, 1f, stale, true, warning, range, later = true)
            assertTrue("4x3 stale=$stale warning=$warning", plan.laterRows >= TextLaterMinRows)
        }
    }

    /** The switch's whole promise: turning it on changes no other line on the card. */
    @Test
    fun `the table never changes the rest of the plan`() {
        val sizes = listOf(twoByTwo, threeByTwo, twoByThree, threeByThree, DpSize(159.dp, 397.dp))
        sizes.forEach { size ->
            listOf(1f, 1.3f).forEach { scale ->
                combos.forEach { (stale, warning, range) ->
                    val off = textStackPlan(size, scale, stale, true, warning, range)
                    val on = textStackPlan(size, scale, stale, true, warning, range, later = true)
                    assertEquals("$size@$scale", off, on.copy(laterRows = 0))
                }
            }
        }
        listOf(fourByTwo, fourByThree, DpSize(340.dp, 397.dp), DpSize(300.dp, 150.dp)).forEach { size ->
            listOf(1f, 1.3f).forEach { scale ->
                combos.forEach { (stale, warning, range) ->
                    val off = textPanelPlan(size, scale, stale, true, warning, range)
                    val on = textPanelPlan(size, scale, stale, true, warning, range, later = true)
                    assertEquals("$size@$scale", off, on.copy(laterRows = 0))
                }
            }
        }
    }

    /** And it fits: the stack's column and the panel's block, eyebrow and air included. */
    @Test
    fun `the table fits inside the card`() {
        val fact = textLineHeight(TextFactSp, 1f)
        listOf(twoByThree, threeByThree, DpSize(159.dp, 397.dp), DpSize(250.dp, 500.dp)).forEach { size ->
            combos.forEach { (stale, warning, range) ->
                val plan = textStackPlan(size, 1f, stale, true, warning, range, later = true)
                val used = WidgetCardPadding * 2 + fact +
                    (if (stale) textLineHeight(TextStaleSp, 1f) else 0.dp) +
                    textLineHeight(plan.heroSp, 1f) +
                    textLineHeight(TextSentenceSp, 1f) * plan.sentenceLines +
                    (if (plan.showWarning) fact else 0.dp) +
                    (if (plan.showRange) fact else 0.dp) +
                    textLaterHeight(plan.laterRows, 1f)
                assertTrue("$size: ${used.value} into ${size.height.value}", used.value <= size.height.value + 0.01f)
            }
        }
        listOf(fourByThree, DpSize(340.dp, 397.dp)).forEach { size ->
            combos.forEach { (stale, warning, range) ->
                val plan = textPanelPlan(size, 1f, stale, true, warning, range, later = true)
                val trailing = textLineHeight(TextSentenceSp, 1f) * plan.sentenceLines +
                    (if (plan.showWarning) fact else 0.dp) + (if (plan.showRange) fact else 0.dp)
                val leading = textLineHeight(plan.heroSp, 1f) +
                    (if (stale) textLineHeight(TextStaleSp, 1f) else 0.dp)
                val used = WidgetCardPadding * 2 + fact + maxOf(leading, trailing) +
                    textLaterHeight(plan.laterRows, 1f) + TextLaterPanelAir
                assertTrue("$size: ${used.value} into ${size.height.value}", used.value <= size.height.value + 0.01f)
            }
        }
    }

    @Test
    fun `rows are whole, at least two, at most four`() {
        val row = textLaterRowHeight(1f)
        assertEquals(0, textLaterRows(TextLaterGap + row * 1.9f, 1f))
        assertEquals(2, textLaterRows(TextLaterGap + row * 2, 1f))
        assertEquals(3, textLaterRows(TextLaterGap + row * 3.5f, 1f))
        assertEquals(TextLaterMaxRows, textLaterRows(1000.dp, 1f))
        assertEquals(0.dp, textLaterHeight(0, 1f))
    }

    /** Two cells print the time and the figures; three cells, even with the rain column and
     * the glyph's 10 dp given back, keep the word. */
    @Test
    fun `the word is dropped only where it would be clipped`() {
        val two = laterColumns(159.dp - WidgetCardPadding * 2, 1f, is24h = true, rain = false)
        assertFalse(two.word)
        val three = laterColumns(
            250.dp - WidgetCardPadding * 2 - TextIconEdgeGive, 1f, is24h = true, rain = true
        )
        assertTrue(three.word)
        assertEquals(0.dp, laterColumns(300.dp, 1f, true, rain = false).rain)
    }

    /**
     * The number and the day's range on one baseline (committente, 24 set 2026): the
     * trailing column is lifted by the difference between the two line boxes' descents,
     * so what is under the number's digits equals what is under the range's.
     */
    @Test
    fun `the panel puts the range on the number's baseline`() {
        val plan = textPanelPlan(
            fourByTwo, 1f, stale = false, sentence = true, warning = false, range = true
        )
        assertEquals(TextHeroPanelMax, plan.heroSp, 0.01f)
        val underNumber = TextHeroPanelMax * TextDescentEm
        val underRange = plan.baselineLift.value + TextFactSp * TextDescentEm
        assertEquals(underNumber, underRange, 0.01f)
        assertEquals(13.01f, plan.baselineLift.value, 0.01f)
        // Only the sentence under the number: its own, larger descent is the reference.
        val sentenceOnly = textPanelPlan(
            fourByTwo, 1f, stale = false, sentence = true, warning = false, range = false
        )
        assertEquals((TextHeroPanelMax - TextSentenceSp) * TextDescentEm, sentenceOnly.baselineLift.value, 0.01f)
        // A stale card ends its leading column on the marker, which is smaller than the
        // range: the columns share the marker's baseline and nothing is lifted.
        val stale = textPanelPlan(
            fourByTwo, 1f, stale = true, sentence = true, warning = false, range = true
        )
        assertEquals(0f, stale.baselineLift.value, 0.001f)
        // The device's own face decides the size of the lift, not the constant.
        val taller = textPanelPlan(
            fourByTwo, 1f, stale = false, sentence = true, warning = false, range = true,
            descentEm = 0.3f
        )
        assertEquals((TextHeroPanelMax - TextFactSp) * 0.3f, taller.baselineLift.value, 0.01f)
    }

    /** The alignment is air: on the tightest panels it gives way, and no line of words is
     * ever dropped to pay for it. */
    @Test
    fun `the baseline lift never costs a line`() {
        listOf(DpSize(300.dp, 150.dp), DpSize(320.dp, 160.dp), fourByTwo, fourByThree).forEach { size ->
            listOf(1f, 1.15f, 1.3f).forEach { scale ->
                combos.forEach { (stale, warning, range) ->
                    val flat = textPanelPlan(size, scale, stale, true, warning, range, descentEm = 0f)
                    val lifted = textPanelPlan(size, scale, stale, true, warning, range)
                    assertEquals("$size@$scale", flat.sentenceLines, lifted.sentenceLines)
                    assertEquals("$size@$scale", flat.showWarning, lifted.showWarning)
                    assertEquals("$size@$scale", flat.showRange, lifted.showRange)
                    assertEquals("$size@$scale", flat.heroSp, lifted.heroSp, 0.001f)
                    // And the lifted column still fits under the eyebrow.
                    val trailing = textLineHeight(TextSentenceSp, scale) * lifted.sentenceLines +
                        (if (lifted.showWarning) textLineHeight(TextFactSp, scale) else 0.dp) +
                        (if (lifted.showRange) textLineHeight(TextFactSp, scale) else 0.dp) +
                        lifted.baselineLift
                    val room = size.height - WidgetCardPadding * 2 - textLineHeight(TextFactSp, scale)
                    assertTrue("$size@$scale", trailing.value <= room.value + 0.01f)
                }
            }
        }
    }

    /**
     * The device pass of 24 set 2026: Catania, «Nuvoloso» and «Allerta gialla», printed one
     * hour of «Più tardi» fewer than Cavenago beside it, and its number sat a whole row
     * lower, because the plan reserved a second line for a one-word sentence. Measured,
     * the sentence reserves what it takes, and a warning that fits beside the number moves
     * nothing.
     */
    @Test
    fun `a warning that fits beside the number does not move it`() {
        val size = DpSize(376.dp, 225.dp)
        val quiet = textPanelPlan(
            size, 1f, stale = false, sentence = true, warning = false, range = true,
            later = true, sentenceFitsOneLine = true
        )
        val warned = textPanelPlan(
            size, 1f, stale = false, sentence = true, warning = true, range = true,
            later = true, sentenceFitsOneLine = true
        )
        assertTrue(warned.showWarning && warned.showRange)
        assertEquals(3, quiet.laterRows)
        assertEquals(quiet.laterRows, warned.laterRows)
        // The reservation that was the bug: two lines budgeted for «Nuvoloso».
        val reserved = textPanelPlan(
            size, 1f, stale = false, sentence = true, warning = true, range = true, later = true
        )
        assertEquals(2, reserved.laterRows)
    }

}

/** Which hours «Più tardi» reads: on the stride's clock, far enough ahead, on the instant. */
class LaterHoursTest {
    private val zone = java.time.ZoneId.of("Europe/Rome")

    private fun strip(from: java.time.LocalDateTime, hours: Int, skip: Set<Int> = emptySet()) =
        (1..hours).filterNot { it in skip }.map { i ->
            val t = from.withMinute(0).plusHours(i.toLong())
            com.callbackdev.chiaro.ui.today.StripHour(
                com.callbackdev.chiaro.domain.model.HourlyForecast(
                    time = t, at = t.atZone(zone).toInstant(), tempC = 10.0 + i,
                    condition = com.callbackdev.chiaro.domain.model.WeatherCondition(0),
                    precipChancePct = 0, cloudCoverPct = 0
                ),
                night = false
            )
        }

    @Test
    fun `hours land on the three-hour clock after the lead`() {
        val now = java.time.LocalDateTime.of(2026, 9, 23, 15, 10)
        val hours = laterHours(strip(now, 24), now).map { it.hour.time.hour }
        assertEquals(listOf(18, 21, 0, 3), hours)
        // Ten to five: 18:00 is an hour and ten away, under the lead, so the table opens at 21.
        val later = java.time.LocalDateTime.of(2026, 9, 23, 16, 50)
        assertEquals(21, laterHours(strip(later, 24), later).first().hour.time.hour)
    }

    @Test
    fun `a missing hour is a missing row, never a shifted one`() {
        val now = java.time.LocalDateTime.of(2026, 9, 23, 15, 10)
        val hours = laterHours(strip(now, 24, skip = setOf(6)), now).map { it.hour.time.hour }
        assertEquals(listOf(18, 0, 3), hours)
        assertTrue(laterHours(emptyList(), now).isEmpty())
    }
}
