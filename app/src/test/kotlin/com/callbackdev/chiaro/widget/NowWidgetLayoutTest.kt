package com.callbackdev.chiaro.widget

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
        // A taller row grows the glyph, and the number up to the family's hero; still narrow.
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
        // A dp under it the card is one row still: wide where the drawing, at its ceiling
        // there, leaves the sentence its column (11 dic 2026), and narrow where it does not.
        assertEquals(NowLayout.WIDE, nowLayout(DpSize(398.dp, 149.dp)))
        assertEquals(NowLayout.NARROW, nowLayout(DpSize(340.dp, 149.dp)))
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

    // ------------------- the one-row card (11 dic 2026): the drawing the row's height

    private val reference = DpSize(340.dp, 85.dp)

    /**
     * A wider phone's four-by-one, 398 × 96 dp. Until 14 dic 2026 it was taken for the
     * committente's, read off his screenshot at 2.36 px/dp; at the device's 2.8125 his card is
     * [committente], with his text at ~84% of the default (PLANNING, «Il telefono del
     * committente, rimisurato»). It stays as the wider card it is.
     */
    private val wider = DpSize(398.dp, 96.dp)

    /** The committente's four-by-one, re-measured on 14 dic 2026 with the app's own fixed-dp
     * marks (the tab's 56 × 32 dp pill, the hours' 42 dp cells): ~334 × 81 dp. */
    private val committente = DpSize(334.dp, 81.dp)

    private val oneRow = listOf(
        twoByOne, threeByOne, fourByOne, reference, wider, committente, DpSize(340.dp, 101.dp),
        DpSize(320.dp, 101.dp), DpSize(159.dp, 101.dp), DpSize(140.dp, 82.dp), DpSize(110.dp, 82.dp)
    )

    /** The drawing's box is the row's height less the card's 14 dp above and below
     * (committente, 11 dic 2026: «a tutta grandezza… fino a lasciare liberi i margini superiore
     * e inferiore predefiniti»): 57 dp on the reference row where the band under the place
     * left 42.0, 68 on the wider 96 dp row where it left 57.9. */
    @Test
    fun `the drawing is the row's height less the card's insets`() {
        assertEquals(57f, nowRowGlyphBox(reference).value, 0.01f)
        assertEquals(68f, nowRowGlyphBox(wider).value, 0.01f)
        assertEquals(54f, nowRowGlyphBox(fourByOne).value, 0.01f)
        assertEquals(73f, nowRowGlyphBox(DpSize(340.dp, 101.dp)).value, 0.01f)
        // Two and three cells draw the box four cells draw on the same row.
        assertEquals(54f, nowRowGlyphBox(twoByOne).value, 0.01f)
        assertEquals(54f, nowRowGlyphBox(threeByOne).value, 0.01f)
        // Two cells on the other launcher's row: the widest 34 sp number keeps its line
        // (71.4 dp), and the box is what is left of 159 − 14 − 4 − 2 − 8.
        assertEquals(59.6f, nowRowGlyphBox(DpSize(159.dp, 101.dp)).value, 0.01f)
        // Never past the family's ceiling.
        assertEquals(HeroIconMax.value, nowRowGlyphBox(DpSize(398.dp, 149.dp)).value, 0.01f)
    }

    /**
     * The box stands 6 dp from the card's edge (the 4 dp inset and [NowGlyphShift]), so the
     * ink stands on the words' 14: a cloud keeps 12.3% of its box empty at the side, the sun
     * alone 20.1% (`ChiaroFamilyTest` holds that no condition's ink starts before 10% of its
     * box). The shift was five on the 42 dp glyph the row drew until 11 dic 2026.
     */
    @Test
    fun `the drawing's box stands six dp in, and a cloud's ink on the words' margin`() {
        assertEquals(2f, NowGlyphShift.value, 0.01f)
        val box = WidgetCardPaddingLeading.value + NowGlyphShift.value
        assertEquals(6f, box, 0.01f)
        assertEquals("the cloud's ink", 13.01f, box + 0.123f * nowRowGlyphBox(reference).value, 0.05f)
        assertEquals("the cloud's ink on the wider row", 14.36f, box + 0.123f * nowRowGlyphBox(wider).value, 0.05f)
        assertEquals("the sun's ink", 17.46f, box + 0.201f * nowRowGlyphBox(reference).value, 0.05f)
        // The words start after the box and its gap, and end at the card's trailing inset.
        assertEquals(255f, nowRowWords(reference).value, 0.01f)
        assertEquals(302f, nowRowWords(wider).value, 0.01f)
        assertEquals(77f, nowRowWords(twoByOne).value, 0.01f)
    }

    /** «Nella dimensione come è ora»: where the height sets the number it is the size it had
     * with the place over the row, to a fifth of a point (29.05 sp on the reference row, 26.19
     * on a launcher's 82 dp), and on a wider phone's 96 dp row and the other launcher's 101
     * the family's hero, 34 sp, as since 8 dic 2026. */
    @Test
    fun `the number is the size it was, up to the family's hero`() {
        assertEquals(29.07f, nowRowHeroSp(reference, 1f, stale = false), 0.02f)
        assertEquals(26.02f, nowRowHeroSp(fourByOne, 1f, stale = false), 0.02f)
        // The same at two, three and four cells of one row: the height sets it.
        assertEquals(nowRowHeroSp(fourByOne, 1f, stale = false), nowRowHeroSp(twoByOne, 1f, stale = false), 0.01f)
        assertEquals(nowRowHeroSp(fourByOne, 1f, stale = false), nowRowHeroSp(threeByOne, 1f, stale = false), 0.01f)
        listOf(
            wider, DpSize(340.dp, 101.dp), DpSize(320.dp, 101.dp), DpSize(250.dp, 101.dp), DpSize(159.dp, 101.dp)
        ).forEach { size ->
            assertEquals("$size", NowRowHeroMax, nowRowHeroSp(size, 1f, stale = false), 0.01f)
        }
        assertEquals(WidgetType.Hero, NowRowHeroMax, 0f)
        assertEquals(WidgetType.Label, NowRowPlaceSp, 0f)
    }

    /**
     * The number's capitals stand as far under the card's top as the last line's baseline over
     * its bottom, and on a row that holds its lines that is the margin the row had with the
     * place on top ([rowMargin], 8 dic 2026): 19.41 dp at the default font size. Where the
     * lines are taller than the card the two margins give the same, down to nothing.
     */
    @Test
    fun `the number's capitals and the last line's baseline stand on one margin`() {
        val face = RobotoRowFace
        oneRow.forEach { size ->
            listOf(1f, 1.15f, 1.3f).forEach { scale ->
                listOf(false, true).forEach { stale ->
                    val at = "$size @$scale stale=$stale"
                    val block = nowRowBlock(size, scale, stale)
                    val capitals = block.top + ((face.topEm - face.capEm) * block.heroSp * scale).dp
                    val baseline = block.bottom + (face.bottomEm * (if (stale) StaleSp else NowRowPlaceSp) * scale).dp
                    assertTrue("$at: the capitals at $capitals", capitals <= rowMargin(scale) + 0.01.dp)
                    if (block.top > 0.dp && block.bottom > 0.dp) {
                        assertEquals("$at: the two margins", capitals.value, baseline.value, 0.01f)
                        val lines = block.top + face.line(block.heroSp, scale) + block.air +
                            face.line(NowRowPlaceSp, scale) + (if (stale) face.line(StaleSp, scale) else 0.dp) +
                            block.bottom
                        assertEquals("$at: the lines and their airs are the row", size.height.value, lines.value, 0.01f)
                    }
                    if (block.air > 0.dp) assertEquals("$at: the margin whole", rowMargin(scale).value, capitals.value, 0.01f)
                }
            }
        }
        // The reference row: the number's line 9.58 dp under the top, its capitals at 19.41;
        // four dp of air over the place's line; the place's baseline 19.41 over the bottom.
        val row = nowRowBlock(reference, 1f, stale = false)
        assertEquals(19.41f, rowMargin(1f).value, 0.01f)
        assertEquals(9.58f, row.top.value, 0.02f)
        assertEquals(NowRowLineAir.value, row.air.value, 0.01f)
        assertEquals(15.89f, row.bottom.value, 0.02f)
        // On the wider 96 dp row the family's hero stops the number, and the air is 10.16.
        assertEquals(10.16f, nowRowBlock(wider, 1f, stale = false).air.value, 0.02f)
    }

    /** Old data's marker stands under the place and is the last line; the number pays for it,
     * down to old data's floor. On the reference row that floor's line, the place's and the
     * marker's are 3.1 dp taller than the card between its margins, and the margins give half
     * each (17.84 dp); on a wider phone's 96 dp row the number is 24.9 sp between margins
     * that are whole. The drawing is the size it was: a glyph does not change with the age of
     * the data. */
    @Test
    fun `a stale card's number pays for the marker, and the drawing does not change`() {
        assertEquals(TextHeroStaleFloor, nowRowHeroSp(reference, 1f, stale = true), 0.01f)
        val row = nowRowBlock(reference, 1f, stale = true)
        assertEquals(0f, row.air.value, 0.01f)
        val capitals = row.top + ((RobotoRowFace.topEm - RobotoRowFace.capEm) * TextHeroStaleFloor).dp
        assertEquals(17.84f, capitals.value, 0.02f)
        assertEquals(24.93f, nowRowHeroSp(wider, 1f, stale = true), 0.02f)
        assertEquals(NowRowLineAir.value, nowRowBlock(wider, 1f, stale = true).air.value, 0.01f)
        assertTrue(nowRowShowsIcon(reference, 1f))
        assertEquals(57f, nowRowGlyphBox(reference).value, 0.01f)
    }

    /** The row's words always hold the widest number the row prints: beside the drawing, or
     * across the card where the row draws none. */
    @Test
    fun `the widest number fits the words beside the drawing`() {
        oneRow.forEach { size ->
            listOf(1f, 1.15f, 1.3f).forEach { scale ->
                listOf(false, true).forEach { stale ->
                    val words = nowRowWords(size, scale, glyph = nowRowShowsIcon(size, scale))
                    val number = (nowRowHeroSp(size, scale, stale) * TempEmWidth * scale).dp
                    assertTrue("$size @$scale stale=$stale: $number in $words", number <= words + 0.01.dp)
                }
            }
        }
    }

    /** A wide row is one whose words, beside the drawing, hold the sentence's narrowest column
     * and still leave the number and a name worth reading theirs: 297 dp on the reference row,
     * so four cells on every grid measured and never three. */
    @Test
    fun `four cells have a far edge beside the drawing, three do not`() {
        listOf(reference, wider, committente, fourByOne, DpSize(320.dp, 85.dp), DpSize(320.dp, 101.dp)).forEach {
            assertEquals("$it", NowLayout.WIDE, nowLayout(it))
        }
        listOf(twoByOne, threeByOne, DpSize(250.dp, 101.dp), DpSize(270.dp, 85.dp)).forEach {
            assertEquals("$it", NowLayout.NARROW, nowLayout(it))
        }
        assertTrue(nowRowIsWide(DpSize(297.dp, 85.dp)))
        assertFalse(nowRowIsWide(DpSize(296.dp, 85.dp)))
    }

    /**
     * «I testi a destra li lascerei così come sono»: the far edge keeps the width it had with
     * the place on top ([textSentenceColumn]) until the place asks for more, gives it down to
     * the sentence's narrowest column, and no further. «Cavenago di Brianza» with its pin and
     * the slack is 139.1 dp at 13 sp in Roboto.
     */
    @Test
    fun `the far edge keeps the width it had until the place needs it`() {
        val cavenago = 139.1.dp
        val sp = nowRowHeroSp(reference, 1f, stale = false)
        val short = nowRowLeading(reference, 1f, sp, words = 60.dp)
        assertEquals(111f, short.value, 0.01f)
        assertEquals(132f, nowRowSentenceColumn(reference, short).value, 0.01f)
        assertEquals(textSentenceColumn(reference).value, nowRowSentenceColumn(reference, short).value, 0.01f)
        // The long name whole on the reference card, to the dp, and the sentence at its minimum.
        val long = nowRowLeading(reference, 1f, sp, words = cavenago)
        assertEquals(139f, long.value, 0.01f)
        assertEquals(TextSentenceColumnMin.value, nowRowSentenceColumn(reference, long).value, 0.01f)
        // On a 398 dp card: 174 dp for the sentence with a short name, 150.9 with the long one.
        val long398 = nowRowLeading(wider, 1f, NowRowHeroMax, words = cavenago)
        assertEquals(139.1f, long398.value, 0.01f)
        assertEquals(150.9f, nowRowSentenceColumn(wider, long398).value, 0.01f)
        val short398 = nowRowLeading(wider, 1f, NowRowHeroMax, words = 60.dp)
        assertEquals(174f, nowRowSentenceColumn(wider, short398).value, 0.01f)
        // Never narrower than the widest number, never past what the sentence must keep.
        listOf(reference, wider, committente, fourByOne, DpSize(320.dp, 85.dp), DpSize(320.dp, 101.dp)).forEach { size ->
            listOf(0.dp, 60.dp, cavenago, 400.dp).forEach { words ->
                val number = nowRowHeroSp(size, 1f, stale = false)
                val column = nowRowLeading(size, 1f, number, words)
                assertTrue("$size $words: $column", column >= (number * TempEmWidth).dp - 0.01.dp)
                assertTrue("$size $words", nowRowSentenceColumn(size, column) >= TextSentenceColumnMin - 0.01.dp)
            }
        }
    }

    /** The provider's 110 dp minimum cannot hold the drawing beside the widest number, and the
     * drawing goes; two cells and up keep it. */
    @Test
    fun `a row too narrow for the drawing beside the number drops the drawing`() {
        assertFalse(nowRowShowsIcon(DpSize(110.dp, 82.dp), 1f))
        assertTrue(nowRowShowsIcon(DpSize(140.dp, 82.dp), 1f))
        assertTrue(nowRowShowsIcon(twoByOne, 1f))
        assertTrue(nowRowShowsIcon(twoByOne, 1.3f))
        assertTrue(nowRowShowsIcon(threeByOne, 1.3f))
        assertTrue(nowRowShowsIcon(fourByOne, 1.3f))
        // With no drawing the words start at their own inset and have the card's width.
        assertEquals(82f, nowRowWords(DpSize(110.dp, 82.dp), 1f, glyph = false).value, 0.01f)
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

    /** The sentence's own lines before the range, as on the text card (7 dic 2026), and in
     * that card's width wherever the place leaves it ([nowRowLeading]). */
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
