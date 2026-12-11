package com.callbackdev.chiaro.widget

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Which form the Now widget takes for a given grant, and how big its glyph gets
 * (committente, 8 set 2026).
 *
 * The sizes below are the reference device's, read off its screenshot at ~2.35 px/dp
 * (1080 px wide, density ~2.75, image scaled to 923): a one-row card is ~82 dp tall,
 * two cells are ~159 dp wide, three ~250, four ~340, and a two-by-two is ~159 × 189.
 * The 101 dp row is the other figure the launcher has been seen to grant (4th device
 * pass), and 320 is four cells on a five-column grid. The form is arithmetic on dp
 * precisely so it can be pinned here rather than by one phone's idea of a cell.
 *
 * **The density was re-read on 12 set 2026** and the reference device is 2.8125 px/dp,
 * not 2.75: on the Today screenshot its 16 dp tile inset measures 45 px and its 12 dp
 * gutter 34, so the screen is 384 dp wide and the one-row card is ~85 dp rather than
 * ~82. The fixtures below keep their old figures — every one of them is on the same
 * side of every threshold at either reading — and the 85 dp row is pinned beside them.
 */
class NowWidgetLayoutTest {

    private val twoByOne = DpSize(159.dp, 82.dp)
    private val threeByOne = DpSize(250.dp, 82.dp)
    private val fourByOne = DpSize(340.dp, 82.dp)
    private val twoByTwo = DpSize(159.dp, 189.dp)

    /** From three cells by two rows the card is the hours' card (13 ott 2026). */
    @Test
    fun `the hours come with three cells and two rows, never with one of the two`() {
        assertTrue(nowShowsHours(DpSize(250.dp, 189.dp)))
        assertTrue(nowShowsHours(DpSize(340.dp, 189.dp)))
        assertTrue(nowShowsHours(DpSize(340.dp, 397.dp)))
        assertFalse(nowShowsHours(fourByOne))
        assertFalse(nowShowsHours(twoByTwo))
        assertFalse(nowShowsHours(DpSize(159.dp, 397.dp)))
    }

    @Test
    fun `one row at two or three cells is the narrow form`() {
        assertEquals(NowLayout.NARROW, nowLayout(twoByOne))
        assertEquals(NowLayout.NARROW, nowLayout(threeByOne))
        // A taller row grows the number, and its glyph with it; still narrow.
        assertEquals(NowLayout.NARROW, nowLayout(DpSize(250.dp, 101.dp)))
    }

    @Test
    fun `one row at four cells carries the sentence`() {
        assertEquals(NowLayout.WIDE, nowLayout(fourByOne))
        assertEquals(NowLayout.WIDE, nowLayout(DpSize(340.dp, 101.dp)))
        // Four cells on a five-column grid: the narrowest card that still qualifies.
        assertEquals(NowLayout.WIDE, nowLayout(DpSize(320.dp, 101.dp)))
    }

    @Test
    fun `two rows are the tall form whatever the width`() {
        assertEquals(NowLayout.TALL, nowLayout(twoByTwo))
        assertEquals(NowLayout.TALL, nowLayout(DpSize(340.dp, 189.dp)))
        assertEquals(NowLayout.TALL, nowLayout(DpSize(159.dp, 150.dp)))
        assertEquals(NowLayout.WIDE, nowLayout(DpSize(340.dp, 149.dp)))
    }

    @Test
    fun `the tall glyph is what the text block leaves, plus the shared leading band`() {
        // Text: 34 × 1.32 + 2 × 16 × 1.32 + 16 × 1.32 = 108.24. Room: 189 − 6 − 14 −
        // 108.24 + 34 × 0.24 = 68.92 — about 50 dp of drawing on the reference two-by-two.
        assertEquals(68.92f, nowTallIconSize(twoByTwo, fontScale = 1f, stale = false).value, 0.05f)
        // A stale marker under the place costs its 11 sp line: 68.92 − 14.52.
        assertEquals(54.4f, nowTallIconSize(twoByTwo, fontScale = 1f, stale = true).value, 0.05f)
        // The shorter two-row grant the launcher has also been seen to make.
        assertEquals(62.92f, nowTallIconSize(DpSize(159.dp, 183.dp), fontScale = 1f, stale = false).value, 0.05f)
    }

    @Test
    fun `the tall glyph keeps its floor and its ceiling`() {
        // At the largest font the text block outgrows the room; the floor holds and
        // the glyph's own margin absorbs the few dp of overlap.
        assertEquals(52f, nowTallIconSize(twoByTwo, fontScale = 1.3f, stale = false).value, 0.01f)
        // Three rows: the ceiling stops the icon turning into a poster.
        assertEquals(104f, nowTallIconSize(DpSize(159.dp, 290.dp), fontScale = 1f, stale = false).value, 0.01f)
    }

    @Test
    fun `with the sentence turned off the tall glyph takes its two lines`() {
        // 68.92 + 2 × 16 × 1.32 = 111.16, over the ceiling.
        assertEquals(
            104f,
            nowTallIconSize(twoByTwo, fontScale = 1f, stale = false, withSentence = false).value,
            0.01f
        )
        // On the shorter grant too (62.92 + 42.24 = 105.16); with a stale marker it
        // comes back under the ceiling: 105.16 − 14.52.
        assertEquals(
            104f,
            nowTallIconSize(DpSize(159.dp, 183.dp), fontScale = 1f, stale = false, withSentence = false).value,
            0.01f
        )
        assertEquals(
            90.64f,
            nowTallIconSize(DpSize(159.dp, 183.dp), fontScale = 1f, stale = true, withSentence = false).value,
            0.05f
        )
    }

    // ------------------------------------- the one-row card (15 nov 2026): the text card's

    private val reference = DpSize(340.dp, 85.dp)

    /** The committente's four-by-one, measured on his phone's screenshot (8 dic 2026). */
    private val committente = DpSize(398.dp, 96.dp)

    /** How far over a one-row card's bottom the middle of the number's figures stands, reckoned
     * from the column and not from the glyph: the baseline over the air, the marker's line and
     * the number's descent, or right under the place where the column is fuller than the card;
     * and half a capital over it. */
    private fun figuresMiddle(size: DpSize, scale: Float, stale: Boolean): Dp {
        val sp = nowRowHeroSp(size, scale, stale)
        val face = RobotoRowFace
        val planned = (face.bottomEm * sp * scale).dp + (if (stale) face.line(StaleSp, scale) else 0.dp) +
            nowRowAir(size, scale)
        val squeezed = size.height - RowPlaceTop - face.line(TextFactSp, scale) - (face.topEm * sp * scale).dp
        return minOf(planned, squeezed) + (face.capEm * sp * scale / 2).dp
    }

    /** «Proprio uguale nel layout»: the place's column is the text card's to the dp, so a
     * name it prints whole this card prints whole. */
    @Test
    fun `the wide row's leading column is the text card's, glyph inset lent back`() {
        assertEquals(textLeadingColumn(fourByOne), nowHeroLine(fourByOne, wide = true) - NowGlyphEdgeGive)
        assertEquals(168f, textLeadingColumn(reference).value, 0.01f)
        assertEquals(10f, NowGlyphEdgeGive.value, 0.01f)
    }

    /** The number is the text card's own on the same row up to the family's hero, 34 sp
     * (8 dic 2026, [NowRowHeroMax]): 29.0 sp on the reference 85 dp as before (39.3 until the
     * place went down to the family's inset, 33.2 until the bottom margin came to mirror the
     * top one), 34 on the committente's 96 dp row and the other launcher's 101, where the text
     * card prints 39.5 and 44. */
    @Test
    fun `the number is the text card's up to the family's hero`() {
        listOf(reference, fourByOne).forEach { size ->
            assertEquals(
                "$size",
                textRowHeroSp(size, 1f, stale = false),
                nowRowHeroSp(size, 1f, stale = false),
                0.01f
            )
        }
        assertEquals(29.05f, nowRowHeroSp(reference, 1f, stale = false), 0.01f)
        listOf(committente, DpSize(340.dp, 101.dp), DpSize(320.dp, 101.dp), DpSize(159.dp, 101.dp)).forEach { size ->
            assertEquals("$size", NowRowHeroMax, nowRowHeroSp(size, 1f, stale = false), 0.01f)
            assertTrue("$size", textRowHeroSp(size, 1f, stale = false) > NowRowHeroMax)
        }
        assertEquals(WidgetType.Hero, NowRowHeroMax, 0f)
    }

    /**
     * The glyph is the band under the place down to the number's baseline (8 dic 2026): its
     * ink from [NowGlyphPlaceAir] under the place's line to [NowGlyphBaselineDrop] under the
     * baseline, over [NowGlyphInk]. On the reference row (30.47 dp from the place's line to the
     * baseline) (30.47 + 1.5 − 3) / 0.69 = 41.99 dp, where the number's line box was 38.34; on
     * the committente's row, the number at 34 sp, (41.47 − 1.5) / 0.69 = 57.93 against 52.1.
     */
    @Test
    fun `the glyph takes the band under the place`() {
        assertEquals(41.99f, nowRowGlyphSize(reference, 1f, stale = false).value, 0.01f)
        assertEquals(57.93f, nowRowGlyphSize(committente, 1f, stale = false).value, 0.01f)
        assertEquals(65.18f, nowRowGlyphSize(DpSize(340.dp, 101.dp), 1f, stale = false).value, 0.01f)
        assertEquals(37.64f, nowRowGlyphSize(fourByOne, 1f, stale = false).value, 0.01f)
        // Two cells on the other launcher's row: the line, not the band, sets it (5 + 56.6 + 8 +
        // 34 × 2.1 is the 141 dp the narrow line has).
        assertEquals(56.6f, nowRowGlyphSize(DpSize(159.dp, 101.dp), 1f, stale = false).value, 0.01f)
        // The ink stands about 1.65 times the figures' height on the committente's row.
        val ink = nowRowGlyphSize(committente, 1f, stale = false).value * NowGlyphInk
        assertEquals(1.65f, ink / (RobotoRowFace.capEm * NowRowHeroMax), 0.01f)
    }

    /** Where the drawing really stands, read back from the box and its foot: its ink's top
     * [NowGlyphPlaceAir] under the place's line or lower, the box centred on the figures
     * (8 dic 2026, [nowRowGlyphBottom]) unless the column's foot stops it, and then on that foot
     * and over the figures' middle, never under it; the box inside the column; and never a box
     * smaller than the number's line, the glyph the row drew until 8 dic 2026 (a large font on
     * the shortest rows keeps that one). */
    @Test
    fun `the glyph is centred on the figures, under the place`() {
        val sizes = listOf(twoByOne, threeByOne, fourByOne, reference, committente, DpSize(340.dp, 101.dp), DpSize(159.dp, 101.dp))
        sizes.forEach { size ->
            listOf(1f, 1.15f, 1.3f).forEach { scale ->
                listOf(false, true).forEach { stale ->
                    if (!nowRowShowsIcon(size, scale)) return@forEach
                    val at = "$size @$scale stale=$stale"
                    val glyph = nowRowGlyphSize(size, scale, stale)
                    val foot = nowRowGlyphBottom(size, scale, stale)
                    val sp = nowRowHeroSp(size, scale, stale)
                    val line = RobotoRowFace.line(sp, scale)
                    assertTrue("$at: $glyph under the line $line", glyph >= line - 0.01.dp)
                    assertTrue("$at: the foot $foot", foot >= 0.dp)
                    val top = size.height - foot - glyph
                    assertTrue("$at: the box's top $top", top >= 0.dp)
                    if (glyph > line + 0.01.dp) {
                        val placeLine = RowPlaceTop + RobotoRowFace.line(TextFactSp, scale)
                        val inkTop = top + glyph * NowGlyphInkTop
                        assertTrue("$at: ink at $inkTop, the place's line at $placeLine", inkTop >= placeLine + NowGlyphPlaceAir - 0.01.dp)
                        // The figures' middle and the box's, over the card's bottom.
                        val figures = figuresMiddle(size, scale, stale)
                        val middle = foot + glyph / 2
                        if (foot > 0.01.dp) {
                            assertEquals("$at: the box's middle", figures.value, middle.value, 0.01f)
                        } else {
                            assertTrue("$at: stopped at the foot, $middle under $figures", middle >= figures - 0.01.dp)
                        }
                    }
                }
            }
        }
        // On the reference row the figures' middle stands 29.73 dp over the card's bottom: the
        // baseline at rowMargin (19.41), half of a 29.05 sp capital (10.33) over it; the box
        // goes 2.66 dp down from where the baseline's drop put it, and the sun's ink (from
        // 15.5% to 84.5% of the box) ends 4.16 dp under the baseline and 15.25 over the edge,
        // its top 5.66 dp under the place's line, where it was 3.
        val glyph = nowRowGlyphSize(reference, 1f, stale = false)
        val foot = nowRowGlyphBottom(reference, 1f, stale = false)
        assertEquals(29.73f, figuresMiddle(reference, 1f, stale = false).value, 0.01f)
        assertEquals(29.73f, (foot + glyph / 2).value, 0.01f)
        val wasFoot = rowMargin(1f) - NowGlyphBaselineDrop - glyph * NowGlyphInkTop
        assertEquals(2.66f, (wasFoot - foot).value, 0.01f)
        val inkFoot = foot + glyph * NowGlyphInkTop
        assertEquals(15.25f, inkFoot.value, 0.01f)
        assertEquals(4.16f, (rowMargin(1f) - inkFoot).value, 0.01f)
        val placeLine = RowPlaceTop + RobotoRowFace.line(TextFactSp, 1f)
        assertEquals(5.66f, (reference.height - foot - glyph + glyph * NowGlyphInkTop - placeLine).value, 0.01f)
        // On the committente's 96 dp row, 6.40 dp down, the sun's foot 7.90 under the baseline.
        val big = nowRowGlyphSize(committente, 1f, stale = false)
        val bigFoot = nowRowGlyphBottom(committente, 1f, stale = false)
        assertEquals(6.40f, (rowMargin(1f) - NowGlyphBaselineDrop - big * NowGlyphInkTop - bigFoot).value, 0.01f)
        assertEquals(7.90f, (rowMargin(1f) - bigFoot - big * NowGlyphInkTop).value, 0.01f)
        // From about 100 dp up the column's foot stops it: on 340 × 101 the box sits on the
        // card's bottom, its middle 1.10 dp over the figures'.
        val tall = DpSize(340.dp, 101.dp)
        assertEquals(0f, nowRowGlyphBottom(tall, 1f, stale = false).value, 0.01f)
        assertEquals(1.10f, (nowRowGlyphSize(tall, 1f, stale = false) / 2 - figuresMiddle(tall, 1f, stale = false)).value, 0.01f)
        assertTrue(nowRowGlyphBottom(DpSize(340.dp, 99.dp), 1f, stale = false) > 0.dp)
        // A large font on the launcher's 82 dp row: the column is fuller than the card, and the
        // glyph is the number's line, as it was.
        assertEquals(
            RobotoRowFace.line(nowRowHeroSp(fourByOne, 1.3f, stale = false), 1.3f).value,
            nowRowGlyphSize(fourByOne, 1.3f, stale = false).value,
            0.01f
        )
    }

    /** The glyph and the widest number always fit the line together: 6 + 42.0 + 8 + 61.0 on
     * the reference, against the 178 the column and the lent inset give; 6 + 55.6 + 8 + 71.4
     * on two cells of a 101 dp row, where the width caps the glyph (8 dic 2026). Old data's
     * card too, whose glyph is the band its marker leaves. */
    @Test
    fun `the glyph, the gap and the widest number fit the line`() {
        listOf(
            twoByOne, threeByOne, fourByOne, reference, committente, DpSize(320.dp, 101.dp),
            DpSize(159.dp, 101.dp), DpSize(140.dp, 82.dp)
        ).forEach { size ->
            listOf(1f, 1.15f, 1.3f).forEach { scale ->
                if (!nowRowShowsIcon(size, scale)) return@forEach
                listOf(false, true).forEach { stale ->
                    val sp = nowRowHeroSp(size, scale, stale)
                    val line = NowGlyphShift + nowRowGlyphSize(size, scale, stale) + IconTextGap +
                        (sp * TempEmWidth * scale).dp
                    val wide = nowLayout(size) == NowLayout.WIDE
                    assertTrue("$size @$scale stale=$stale: $line", line <= nowHeroLine(size, wide) + 0.01.dp)
                }
            }
        }
    }

    /**
     * The glyph stands in from the card's inset (16 nov 2026): a cloud keeps 9.2% of its box
     * empty at the start (measured on the shipped drawing), so on the reference row its ink
     * stood 8.8 dp from the card's edge, under a place that starts at 14. With the shift it
     * stands on the words' edge to a quarter of a dp, and the sun's, which keeps 15.5%, three
     * dp inside it. Six dp since 7 dic 2026, when the glyph went from 51.9 dp to 43.9 with the
     * number's line: five would have left the cloud's ink at 13. Where the height sets the
     * number nothing else moves, and on a launcher's 82 dp row that is every card from two
     * cells up; a two-cell card on a row taller than 93 dp is the only one whose number pays.
     * On the 38.3 dp glyph of the morning of 8 dic 2026, when the bottom margin came to mirror
     * the top one, the cloud's ink stood at 13.5 and the sun's at 15.9; on the band under the
     * place since that evening (42.0 dp) at 13.9 and 16.5.
     *
     * Five since 11 Dec 2026, the same rule on the app's own drawings, whose margins are
     * wider: 12.3% for the cloud, 20.1% for the sun alone (`ChiaroFamilyTest` holds that no
     * condition's ink starts before 10% of its box). The cloud's ink at 14.2, the sun's at
     * 17.4; with six they stood at 15.2 and 18.4.
     */
    @Test
    fun `the glyph stands in from the edge, and a cloud's ink meets the words'`() {
        assertEquals(5f, NowGlyphShift.value, 0.01f)
        val glyph = nowRowGlyphSize(reference, 1f, stale = false).value
        val box = WidgetCardPaddingLeading.value + NowGlyphShift.value
        assertEquals("the cloud's ink", 14.16f, box + 0.123f * glyph, 0.05f)
        assertEquals("the sun's ink", 17.44f, box + 0.201f * glyph, 0.05f)
        // Four cells, three cells and the taller rows keep the number they had.
        assertEquals(29.05f, nowRowHeroSp(reference, 1f, stale = false), 0.01f)
        assertEquals(textRowHeroSp(fourByOne, 1f, stale = false), nowRowHeroSp(threeByOne, 1f, stale = false), 0.01f)
        assertEquals(NowLayout.WIDE, nowLayout(fourByOne))
        assertEquals(NowLayout.NARROW, nowLayout(threeByOne))
        // Two cells on the launcher's row: the height still sets the number (26.19 sp, its
        // baseline 19.41 dp over the bottom), under the 37.1 the narrower line allows.
        assertEquals(26.19f, nowRowHeroSp(twoByOne, 1f, stale = false), 0.01f)
        // On a row taller than 93 dp the width allowed 37.1; the family's hero stops it first
        // since 8 dic 2026, and the glyph takes the width (56.6 dp, 44.9 until then).
        assertEquals(NowRowHeroMax, nowRowHeroSp(DpSize(159.dp, 101.dp), 1f, stale = false), 0.01f)
    }

    /** Old data pays for its marker out of the number, as on the text card, and the glyph
     * follows the number's baseline up: on the reference row the number at old data's own
     * floor, 21 sp, and the glyph 29.75 dp (the number's line, 27.7, until 8 dic 2026). Under
     * [NowGlyphMin], which gates the fresh card only: the glyph does not come and go with the
     * age of the data. On the committente's 96 dp row the marker is paid above the floor, out
     * of the 34 sp the fresh card prints there (the text card pays it out of its 39.5). */
    @Test
    fun `a stale card's number pays for the marker and the glyph shrinks with it`() {
        assertEquals(textRowHeroSp(reference, 1f, stale = true), nowRowHeroSp(reference, 1f, stale = true), 0.01f)
        assertEquals(TextHeroStaleFloor, nowRowHeroSp(reference, 1f, stale = true), 0.01f)
        assertEquals(29.75f, nowRowGlyphSize(reference, 1f, stale = true).value, 0.01f)
        assertTrue(nowRowShowsIcon(reference, 1f))
        assertEquals(27.4f, nowRowHeroSp(committente, 1f, stale = true), 0.01f)
        assertEquals(39.48f, nowRowGlyphSize(committente, 1f, stale = true).value, 0.01f)
    }

    /** At three cells the glyph's line would take the number under the size the height
     * gives it, so the row is the narrow form: the place over the glyph and the number,
     * across the whole card, the number at its full size. */
    @Test
    fun `three cells are the narrow form with the full number`() {
        assertEquals(TextForm.ROW, textForm(threeByOne))
        assertEquals(NowLayout.NARROW, nowLayout(threeByOne))
        assertEquals(textRowHeroSp(fourByOne, 1f, stale = false), nowRowHeroSp(threeByOne, 1f, stale = false), 0.01f)
        assertEquals(232f, nowHeroLine(threeByOne, wide = false).value, 0.01f)
    }

    /** The provider's 110 dp minimum cannot hold the glyph beside the widest number, and the
     * glyph goes; two cells and up keep it. */
    @Test
    fun `a row too narrow for the glyph beside the number drops the glyph`() {
        assertFalse(nowRowShowsIcon(DpSize(110.dp, 82.dp), 1f))
        assertEquals(0f, nowRowGlyphSize(DpSize(110.dp, 82.dp), 1f, stale = false).value, 0.01f)
        assertTrue(nowRowShowsIcon(DpSize(140.dp, 82.dp), 1f))
        assertTrue(nowRowShowsIcon(twoByOne, 1f))
        assertTrue(nowRowShowsIcon(threeByOne, 1.3f))
        assertTrue(nowRowShowsIcon(fourByOne, 1.3f))
        // With no glyph the number is sized to the words' column alone.
        assertTrue(nowRowHeroSp(DpSize(110.dp, 82.dp), 1f, stale = false) * TempEmWidth <= 82f + 0.01f)
    }

    // ------------------------------------------------- the warning chip (Fase 11)

    /** The chip's box at the default font size, the one number every budget below
     * subtracts: the 11 sp word's line (14.52) over the 12 dp mark, plus 3 either side,
     * and 4 dp of air above it. */
    private val chipBlock = warningChipHeight(1f) + WarningChipGap

    /** The far edge fills in the text card's order — a line of sentence, the warning, the
     * range, then more sentence — with the chip's box in the warning's place. */
    @Test
    fun `the far edge fills in the text card's order`() {
        assertEquals(TextRowPlan(3, false, false), nowRowPlan(fourByOne, 1f, true, warning = false, range = false))
        assertEquals(TextRowPlan(2, false, true), nowRowPlan(fourByOne, 1f, true, warning = false, range = true))
        assertEquals(TextRowPlan(2, true, false), nowRowPlan(fourByOne, 1f, true, warning = true, range = false))
        assertEquals(TextRowPlan(1, true, true), nowRowPlan(fourByOne, 1f, true, warning = true, range = true))
        // Never fewer than one line of sentence, whatever else the column holds.
        assertEquals(1, nowRowPlan(fourByOne, 1.3f, true, warning = true, range = true).sentenceLines)
        // The chip costs its own box, which is more than the text card's line of fact.
        assertTrue(chipBlock > textLineHeight(TextFactSp, 1f))
    }

    /** The sentence's own lines before the range, as on the text card (7 dic 2026), in the
     * same width: the glyph's inset and what the column gives back are the words' 14. */
    @Test
    fun `the far edge never cuts the sentence for the range`() {
        assertEquals(TextRowPlan(2, false, true), nowRowPlan(fourByOne, 1f, true, warning = false, range = true, sentenceNeeds = 2))
        assertEquals(TextRowPlan(3, false, false), nowRowPlan(fourByOne, 1f, true, warning = false, range = true, sentenceNeeds = 3))
        // The chip's box first, then the sentence's second line; the range waits.
        assertEquals(TextRowPlan(2, true, false), nowRowPlan(fourByOne, 1f, true, warning = true, range = true, sentenceNeeds = 2))
        assertEquals(132f, textSentenceColumn(DpSize(340.dp, 82.dp)).value, 0.01f)
    }

    @Test
    fun `a one-row card has room for a line of sentence and the chip`() {
        assertTrue(nowRowHasWarningRow(fourByOne, 1f, sentence = true))
        assertTrue(nowRowHasWarningRow(fourByOne, 1f, sentence = false))
        // A row the launcher granted 45 dp of is not a row with a line to spare.
        assertFalse(nowRowHasWarningRow(DpSize(340.dp, 45.dp), 1f, sentence = true))
    }
    /**
     * The two-by-two is the card the chip does NOT fit on with the sentence up: 68.9 dp
     * of room for the glyph, 24.5 of which the chip would want, leaves 44.4 against the
     * family's 52 dp floor. Turn the sentence off and its two lines pay for the chip
     * twice over.
     */
    @Test
    fun `a tall card gives the chip a line only when the glyph can spare it`() {
        assertFalse(nowTallHasWarningRow(twoByTwo, 1f, stale = false, withSentence = true))
        assertTrue(nowTallHasWarningRow(twoByTwo, 1f, stale = false, withSentence = false))
        // Three rows: room for everything.
        assertTrue(nowTallHasWarningRow(DpSize(159.dp, 290.dp), 1f, false, withSentence = true))
    }

    @Test
    fun `a drawn chip costs the tall glyph exactly its own block`() {
        val without = nowTallIconRoom(DpSize(159.dp, 290.dp), 1f, false, withSentence = true, withWarning = false)
        val with = nowTallIconRoom(DpSize(159.dp, 290.dp), 1f, false, withSentence = true, withWarning = true)
        assertEquals(chipBlock.value, (without - with).value, 0.01f)
    }

    /** The tall card's number (23 set 2026): 34 sp until the glyph reaches its ceiling —
     * so the reference two-by-two does not move — then whatever the glyph cannot use, up
     * to the text card's 56, and never wider than the words' column holds. */
    @Test
    fun `the tall number grows only with the glyph's surplus`() {
        assertEquals(TemperatureSp, nowTallTemperatureSp(twoByTwo, 1f, false, true, false), 0.001f)
        assertEquals(TemperatureSp, nowTallTemperatureSp(DpSize(340.dp, 189.dp), 1f, true, true, true), 0.001f)
        val threeRows = listOf(DpSize(159.dp, 293.dp), DpSize(250.dp, 293.dp), DpSize(340.dp, 293.dp))
        threeRows.forEach { size ->
            val sp = nowTallTemperatureSp(size, 1f, false, true, false)
            assertTrue("$size: $sp", sp > TemperatureSp && sp <= TallTemperatureMax)
            // The glyph keeps its ceiling with the bigger number in the budget.
            assertEquals(
                HeroIconMax.value,
                heroIconSize(nowTallIconRoom(size, 1f, false, true, false, sp)).value,
                0.01f
            )
        }
        // The width guard: a narrow tall card never gets a number wider than its column.
        val narrow = DpSize(110.dp, 400.dp)
        val sp = nowTallTemperatureSp(narrow, 1f, false, true, false)
        assertTrue(sp * TempEmWidth <= (narrow.width - WidgetCardPadding * 2).value + 0.01f)
    }

    /** The narrow tall card lists the next hours under the two-by-two's hero (widget
     * review, 13 ott 2026): three on the reference two-by-three, six on the two-by-four,
     * none on the two-by-two itself, and fewer lines as the text grows. */
    @Test
    fun `a narrow tall card lists the next hours under its hero`() {
        assertEquals(0, nowTallHourRows(DpSize(159.dp, 189.dp), 1f, available = 24))
        assertEquals(3, nowTallHourRows(DpSize(159.dp, 293.dp), 1f, available = 24))
        assertEquals(6, nowTallHourRows(DpSize(159.dp, 397.dp), 1f, available = 24))
        assertEquals(2, nowTallHourRows(DpSize(159.dp, 293.dp), 2f, available = 24))
        // Never more than the strip carries, and one line alone is no list.
        assertEquals(4, nowTallHourRows(DpSize(159.dp, 397.dp), 1f, available = 4))
        assertEquals(0, nowTallHourRows(DpSize(159.dp, 397.dp), 1f, available = 1))
    }
}
