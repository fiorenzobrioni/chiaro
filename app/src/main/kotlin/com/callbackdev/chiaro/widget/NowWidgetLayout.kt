package com.callbackdev.chiaro.widget

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp

/**
 * The three forms of the Now widget, and the grant that picks one (committente, 8 set
 * 2026, with the launcher's own weather widget beside ours at four sizes for reference).
 *
 * - [NARROW] is the one-row card at two or three cells: the place over the glyph and the
 *   temperature, nothing else — there is no honest room for a sentence beside them.
 * - [WIDE] is the one-row card at four cells or more: the same column, and the day's
 *   sentence against the far edge, right-aligned and centred on the row. Both are laid
 *   out like the text card's one-row forms since 15 nov 2026 ([nowRowIsWide]).
 * - [TALL] is any card two rows high: the glyph alone in the top corner, and under it
 *   the temperature, the sentence and the place stacked against the leading edge.
 *
 * This reverses a decision of 4 set: the sky's state used to be a per-widget switch
 * precisely so a card would not rewrite itself while its handles were being dragged.
 * Living with it beside a widget that reflows showed the opposite is what a reader
 * expects — a card that shows what fits at the size it was given is the launcher's own
 * grammar — so the choice moved from a setting to the grant, and the setting went.
 *
 * Everything here is arithmetic on dp so it can be pinned by a table
 * (`NowWidgetLayoutTest`) rather than by a screenshot of one phone's idea of a cell.
 */
internal enum class NowLayout { NARROW, WIDE, TALL }

internal fun nowLayout(size: DpSize): NowLayout = when {
    size.height >= TallMinHeight -> NowLayout.TALL
    nowRowIsWide(size) -> NowLayout.WIDE
    else -> NowLayout.NARROW
}

/**
 * Whether the card carries the hours: two rows tall and three cells wide (13 ott 2026, the
 * widget review). There the two widgets that were «At a glance» and «The hours ahead» are
 * one: the first's forms below this size, the second's from it. Three cells is ~210 dp on
 * every grid measured (the arc's own threshold), where the strip still holds four hours.
 */
internal fun nowShowsHours(size: DpSize): Boolean =
    size.height >= TallMinHeight && size.width >= HoursMinWidth

internal val HoursMinWidth = 210.dp

/**
 * Two rows on any launcher grid this has been measured on: one row lands between
 * ~82 and ~101 dp depending on how the host pads its cells, two rows never under 170.
 */
internal val TallMinHeight = 150.dp

/**
 * **The one-row card is the «In words» card with the glyph in front of the number**
 * (committente, 15 nov 2026, from the home screen with the two four-by-one cards one over
 * the other: «Si potrebbe fare uguale a quello di "In parole" con in più l'icona meteo a
 * sinistra della temperatura? Lo vorrei proprio uguale nel layout, compreso la parte
 * tipografia», and then: «se usiamo lo stesso identico layout e spostiamo solo la
 * temperatura a destra per lasciare lo spazio per l'icona meteo il nome della località non
 * lo tocchiamo»).
 *
 * Until then this card drew the glyph the height of the row, the temperature at a fixed
 * 34 sp over the place, the high and low as «9° / 7°», and split the row between its two
 * text columns by measuring both. Beside the text card it read as the weaker of the two:
 * the place under the number reads as a caption, the number was small against a 66 dp
 * drawing, and the slash between two temperatures says nothing the arrows do not say
 * better. Now every number on the row is the text card's ([TextWidgetLayout]):
 *
 * - the place on top, at [TextFactSp], in the column [textLeadingColumn] sizes — the same
 *   168 dp that prints «Cavenago di Brianza» whole;
 * - under it the number, sized to the grant by the same arithmetic as the text card's
 *   ([rowHeroLine]: its baseline as far over the bottom as the place's capitals under the
 *   top), Bold, with the stale marker under it when the data is old;
 * - against the far edge the sentence, the warning and the day's range with its ↑ ↓,
 *   filled in the text card's order ([textRowPlan]).
 *
 * **What the glyph takes is the height under the place, and no width the words need.** It
 * stands in front of the number, its ink from the place's line to the number's baseline
 * ([nowRowGlyphSize], 8 dic 2026: 42.0 dp on the reference 85 dp row, 57.9 on a 96 dp one),
 * so the place keeps its whole column and the sentence keeps its whole measure; the number
 * moves right by the glyph, its inset and its gap, which the 168 dp column has room for at
 * every number this app prints (6 + 58 + 8 + 71 for «−12°» at 34 sp is 143, and the glyph is
 * capped by the width where the line is shorter). The one thing that is not the
 * text card's is the warning: here it is the coloured chip, as on every card with a drawing
 * on it, and the column pays the chip's box for it ([warningBlock]).
 *
 * The card's leading inset is the glyph's 4 dp ([WidgetCardPaddingLeading]) and every line
 * of words pays back [NowGlyphEdgeGive], so the place's first letter stands 14 dp in, as
 * the text card's words do; the glyph stands [NowGlyphShift] further in than the inset, so
 * a cloud's ink meets that same edge.
 */
internal fun nowRowIsWide(size: DpSize): Boolean {
    if (textForm(size) != TextForm.ROW) return false
    // At the reference font scale, and fresh: the form is the grant's, never the data's
    // age or the reader's font size, so a card cannot change shape while it is looked at.
    // On the budget the forms were measured on (`cardBottom = false`): the number the mirrored
    // margin leaves (8 dic 2026) is 4 sp smaller and would fit its glyph beside a sentence at
    // three cells, where this card is the place and the number by design, not for want of a
    // dp; the margin changes the number, never the form.
    val bare = nowRowBareSp(size, 1f, stale = false, column = textLeadingColumn(size), cardBottom = false)
    return nowGlyphLineSp(size, 1f, stale = false, wide = true, cardBottom = false) >= bare
}

/**
 * The width the number's line has: the leading column where there is a far edge to share
 * the row with, the whole row where there is not, plus what the glyph's inset gives back.
 */
internal fun nowHeroLine(size: DpSize, wide: Boolean): Dp =
    (if (wide) textLeadingColumn(size) else size.width - WidgetCardPadding * 2) + NowGlyphEdgeGive

/**
 * What a words' edge gives a glyph's: the card's leading inset is 4 dp because the
 * drawings carry about 10 dp of margin of their own, and every line that is words pays
 * the other 10 back, so the place starts where the text card's place starts.
 */
internal val NowGlyphEdgeGive = WidgetCardPadding - WidgetCardPaddingLeading

/**
 * How far in from the card's leading inset the row's glyph stands (committente, 16 nov 2026:
 * «mi sembra un po' troppo vicina al bordo di sinistra»).
 *
 * The 4 dp inset counts on the margin a drawing keeps inside its own box, and that margin is
 * a share of the box: 7.5% for the drizzle, 8.3% for the snow, 9.2% for the cloud and the
 * rain, 15.5% for the sun (measured on the shipped drawings, drawn at 400 px). On the 66 dp
 * glyph the card had until 15 nov 2026 the sun's ink stood 14 dp in; on the 52 dp glyph the
 * row has since then a cloud's stood 8.8 dp in and the sun's 12, against the 14 dp of the
 * place over them. Five more put the cloud's ink at 13.8, the snow's at 13.3, the sun's at 17: the
 * widest drawings, the ones that read as touching the edge, land on the words' edge.
 *
 * One number for every drawing, not each drawing's own margin: the temperature must not step
 * sideways when the weather changes. Paid out of the number's line, which has it to spare
 * wherever the height sets the number.
 *
 * **Six since 7 dic 2026**, the same rule on a smaller glyph: the place went down to the
 * family's inset ([RowPlaceTop]) and the number's line, which is the glyph, from 51.9 dp to
 * 43.9, so the cloud's 9.2% is 4 dp and five would have left its ink at 13. Six put the
 * cloud's at 14.0, the snow's at 13.6, the drizzle's at 13.3, the sun's at 16.8; on the
 * 38.3 dp glyph the mirrored bottom margin left that morning (8 dic 2026, [rowMargin]) the
 * cloud's was at 13.5, and on the band under the place since that evening ([nowRowGlyphSize]:
 * 42.0 dp on the reference row, 57.9 on a 96 dp one) it is at 13.9 and 15.3, the sun's at 16.5
 * and 19.0: the margin grows with the drawing, so a larger glyph never reads as nearer the
 * edge. The reference row allows 48.0 sp by width and draws 29.0, two cells on a launcher's
 * 82 dp row allow 37.1 and draw 26.2: only a two-cell card on a row taller than 93 dp pays.
 *
 * **Five since 11 Dec 2026**, the same rule on the app's own drawings (the review of the
 * sizes). Their margins are wider than the ones those shares were measured on: 11.1% for a
 * night's showers, 12.3% for the cloud and for everything that falls from it, 20.1% for the
 * sun alone (measured on the ink `tools/draw_icons.py` draws). With six the cloud's ink
 * stood at 15.2 dp on the reference row's 42.0 dp glyph, a dp inside the place's 14; with
 * five the cloud's is at 14.2, the showers' at 13.7 and the sun's at 17.4, and on the
 * 57.9 dp glyph of a 96 dp row at 16.1, 15.4 and 20.6.
 */
internal val NowGlyphShift = 5.dp

/**
 * The height the number may take, the text card's own budget. Where the row's bottom is the
 * card's ([cardBottom], a one-row card) the line whose baseline mirrors the place's capitals
 * ([rowHeroLine], 8 dic 2026), with old data's marker paid out of it ([rowStaleLine]). Where it
 * is not (the hours' card, whose hero stands over the hours) the row inside its snug insets,
 * less the place's room ([rowPlaceRoom]) and the marker's line: a margin to mirror is the
 * card's, and that row has the hours under it.
 */
private fun nowHeroRoom(size: DpSize, fontScale: Float, stale: Boolean, cardBottom: Boolean, face: RowFace): Dp = when {
    !cardBottom -> size.height - WidgetCardPaddingSnug * 2 - rowPlaceRoom(fontScale) -
        (if (stale) textLineHeight(TextStaleSp, fontScale) else 0.dp)
    stale -> rowStaleLine(size.height, fontScale, nowRowHeroSp(size, fontScale, stale = false, face = face), face)
    else -> rowHeroLine(size.height, fontScale, face)
}

/** The number alone in a column [column] wide: the text card's [textRowHeroSp]. */
private fun nowRowBareSp(
    size: DpSize,
    fontScale: Float,
    stale: Boolean,
    column: Dp,
    cardBottom: Boolean,
    face: RowFace = RobotoRowFace
): Float {
    val byWidth = column.value / (TempEmWidth * fontScale.coerceAtLeast(0.1f))
    return minOf(textSizeForLine(nowHeroRoom(size, fontScale, stale, cardBottom, face), fontScale), byWidth)
        .coerceIn(rowHeroFloor(stale), TextHeroRowMax)
}

/**
 * The number with the glyph in front of it. The width is reckoned with a glyph the size of
 * the number's line box, so a line of *s* sp is `s × (TempEmWidth + 1.32) × fontScale` dp
 * wide plus the gap; on the reference four-cell card the width allows 48.0 sp and the
 * height 29.0, which is the text card's own number. On a one-row card ([cardBottom]) the
 * number stops at [NowRowHeroMax]; the glyph is sized afterwards ([nowRowGlyphSize]).
 */
private fun nowGlyphLineSp(
    size: DpSize,
    fontScale: Float,
    stale: Boolean,
    wide: Boolean,
    cardBottom: Boolean,
    face: RowFace = RobotoRowFace
): Float =
    minOf(
        textSizeForLine(nowHeroRoom(size, fontScale, stale, cardBottom, face), fontScale),
        nowGlyphLineWidthSp(size, fontScale, wide)
    ).coerceIn(rowHeroFloor(stale), if (cardBottom) NowRowHeroMax else TextHeroRowMax)

/**
 * **A one-row card's number stops at the family's hero, and its glyph takes the rest**
 * (committente, 8 dic 2026, with the four-by-one over the family's cards on his home screen:
 * «la temperatura attuale mi sembra troppo grande da soffocare l'icona del meteo»).
 *
 * Measured on his screenshot (96 dp row): the number was 39.5 sp, its «6» 29 dp tall, the
 * largest figure on a screen whose other cards print theirs at 34 sp («5.798», the same
 * Bold); the drawing's ink 35 dp, the smallest drawing there, where the family's cards draw
 * their rings at ~80. The family's grammar is a large drawing and a 34 sp number; this card
 * had it the other way round, because the glyph was the number's line box and grew only with
 * the number, so the height a taller row has went to the number alone.
 *
 * So on a one-row card with its glyph the number stops at [WidgetType.Hero], and the glyph is
 * sized by the band under the place instead ([nowRowGlyphSize]). Nothing changes where the
 * height already keeps the number under 34 sp: the reference 85 dp row prints 29.0 as before.
 * The card without its glyph (the provider's narrowest grant) keeps [TextHeroRowMax]: there
 * is no drawing to give the height to. The hours' card's row never reaches 34 sp
 * ([TodayHeroBandMax]).
 */
internal const val NowRowHeroMax = WidgetType.Hero

/** The largest number whose line, glyph in front, the width holds. */
private fun nowGlyphLineWidthSp(size: DpSize, fontScale: Float, wide: Boolean): Float {
    val scale = fontScale.coerceAtLeast(0.1f)
    val perSp = TempEmWidth * scale + textLineHeight(1f, scale).value
    return (nowHeroLine(size, wide) - NowGlyphShift - IconTextGap).value / perSp
}

/**
 * Whether the row draws its glyph: where the fresh number's line is at least [NowGlyphMin]
 * (the glyph is never smaller than that line, [nowRowGlyphSize]) and the line still holds the
 * widest number beside it. Every one-row grant
 * from two cells up does (51 dp at 159 dp of width); the provider's 110 dp minimum does
 * not, and there the card is the place and the number — the number is what the card is
 * for, and the place is what makes a position card honest.
 */
internal fun nowRowShowsIcon(
    size: DpSize,
    fontScale: Float,
    cardBottom: Boolean = true,
    face: RowFace = RobotoRowFace
): Boolean {
    val wide = nowLayout(size) == NowLayout.WIDE
    val sp = nowGlyphLineSp(size, fontScale, stale = false, wide = wide, cardBottom = cardBottom, face = face)
    // The line holds the glyph and the widest number exactly when the width alone would
    // not push the number under its floor: asked that way, so a line that fits to the dp
    // is not lost to a rounding.
    return textLineHeight(sp, fontScale) >= NowGlyphMin &&
        nowGlyphLineWidthSp(size, fontScale, wide) >= TextHeroFloor
}

/**
 * The smallest drawing the row puts in front of its number: the hour strip's own glyph,
 * the smallest sky these cards draw. A fresh card never comes near it (the reference row's
 * number has a 38.3 dp line and draws a 42.0 dp glyph). It gates the fresh card only: a stale
 * one on the reference row draws 29.8 dp, the band its marker leaves, more than the stale
 * number's own line ([TextHeroStaleFloor]), so a glyph does not come and go with the age of
 * the data.
 */
internal val NowGlyphMin = 32.dp

/** The number on a one-row card at the reader's [fontScale], old data's marker paid.
 * [cardBottom]: whether the row's bottom is the card's ([nowHeroRoom]); [face], the phone's
 * line box, where it is ([RowFace]). */
internal fun nowRowHeroSp(
    size: DpSize,
    fontScale: Float,
    stale: Boolean,
    cardBottom: Boolean = true,
    face: RowFace = RobotoRowFace
): Float {
    val wide = nowLayout(size) == NowLayout.WIDE
    return if (nowRowShowsIcon(size, fontScale, cardBottom, face)) {
        nowGlyphLineSp(size, fontScale, stale, wide, cardBottom, face)
    } else {
        nowRowBareSp(size, fontScale, stale, nowHeroLine(size, wide) - NowGlyphEdgeGive, cardBottom, face)
    }
}

/**
 * **The glyph in front of the number: the band under the place, down to the number's
 * baseline** (committente, 8 dic 2026, [NowRowHeroMax]), or nothing.
 *
 * Until that day it was the number's own line box, centred on it: the drawing was the
 * number's companion at the number's optical size, and on the committente's 96 dp row that
 * made a 35 dp drawing beside a 29 dp «6». Now the drawing is sized on the height between the
 * place and the number's baseline: an ink from [NowGlyphPlaceAir] under the place's line to
 * [NowGlyphBaselineDrop] under the figures' baseline, over [NowGlyphInk], the share of its box
 * every drawing is normalised to. That band sizes the drawing and no longer places it: since
 * the evening of the same day the box is centred on the figures ([nowRowGlyphBottom]), so the
 * ink stands a little lower than the band, never higher.
 *
 * On the reference 85 dp row 42.0 dp (38.3 until then) beside the same 29.0 sp number; on the
 * committente's 96 dp row 57.9 beside 34 sp (52.1 beside 39.5): the ink 1.65 times the
 * figures' height, where it was 1.2 (35 dp beside a 29 dp «6», on his screenshot). The
 * drawing stands out of the row's flow, over the
 * leading column ([nowRowGlyphBottom]): its box may reach into the place's line, where a box
 * has only its own empty margin.
 *
 * Never wider than the line leaves beside the widest number this card prints, never lower
 * than the column's foot, and never smaller than the number's line box ([nowRowGlyph]). Old data's number stands higher (its marker under it), so its
 * band is shorter and its glyph smaller; it is drawn wherever the fresh card's is
 * ([nowRowShowsIcon]), so a glyph does not come and go with the age of the data.
 *
 * The hours' card's row ([cardBottom] false) takes the same rule: its leading column wraps
 * its content, so the number's line stands right under the place's.
 */
internal fun nowRowGlyphSize(
    size: DpSize,
    fontScale: Float,
    stale: Boolean,
    cardBottom: Boolean = true,
    face: RowFace = RobotoRowFace
): Dp = nowRowGlyph(size, fontScale, stale, cardBottom, face).size

/**
 * Where the glyph's box ends over the foot of the leading column: **the box centred on the
 * figures**, its middle half a capital over the number's baseline (committente, 8 dic 2026, on
 * six screenshots of his four-by-one: «sembra un po' sfalsato verso il basso»), and never lower
 * than the column's foot.
 *
 * Until then the box was placed as it is sized ([nowRowGlyphSize]), its ink's foot
 * [NowGlyphBaselineDrop] under the baseline, so all the height the drawing has over the
 * figures went upwards. Measured on his 96 dp row (2.35 px a dp, figures 56 px tall), the
 * drawings' middle stood 10 to 11 px over the figures' on all six, about 4.5 dp; and a cloud,
 * whose ink ends at 0.75 of its box where the sun's ends at 0.845 (measured on the shipped
 * drawings), had its foot 6 px over the baseline: neither on the figures' ground nor centred on
 * them, and the number read as dropped.
 *
 * **The number did not move**, which was the first thing asked: with a two-line sentence its
 * baseline is the day's range's on the far edge to the pixel (338 px both, four cards of six),
 * and it is the bottom margin that mirrors the top one ([rowMargin]); 4 dp up would have broken
 * both. One rule for every drawing: the shipped drawings keep their body at the middle of
 * their box (the sun, the sun with its clouds, the clear night, the cloud, the overcast sky:
 * 0.50, measured on the drawables; the drops, the flakes and the fog's lines hang under it like
 * a descender), so the glyph does not move with the weather. On the reference row the box goes
 * 2.7 dp down, the sun's rays end 4.2 dp under the baseline and 15.2 over the card's edge, and
 * their top stands 5.7 dp under the place's line; on his row 6.4 dp down, 7.9 under the
 * baseline, 11.5 over the edge, 9.4 under the place.
 *
 * Where the column's foot stops it, it stands as low as the column lets it, its middle over the
 * figures': the hours' card, whose column ends at the number's descent (its box ends there as it
 * did), and a one-row card from about 100 dp up (on 340 × 101, 1.1 dp over the middle). The
 * glyph that is the number's own line box ([nowRowGlyph]) stays centred on that line, which is
 * 0.03 em over the figures' middle (0.7 dp at old data's 21 sp), and out of the place's line.
 */
internal fun nowRowGlyphBottom(
    size: DpSize,
    fontScale: Float,
    stale: Boolean,
    cardBottom: Boolean = true,
    face: RowFace = RobotoRowFace
): Dp = nowRowGlyph(size, fontScale, stale, cardBottom, face).bottom

private class RowGlyph(val size: Dp, val bottom: Dp)

/**
 * The glyph's box and its foot over the column's. **Never smaller than the number's line
 * box**, the glyph this row drew until 8 dic 2026: where the band is shorter than that line
 * (a large font on the shortest rows, where the column is already fuller than the card and
 * the number stands at its floor right under the place) the row draws the glyph it drew,
 * centred on the number's line.
 */
private fun nowRowGlyph(size: DpSize, fontScale: Float, stale: Boolean, cardBottom: Boolean, face: RowFace): RowGlyph {
    if (!nowRowShowsIcon(size, fontScale, cardBottom, face)) return RowGlyph(0.dp, 0.dp)
    val sp = nowRowHeroSp(size, fontScale, stale, cardBottom, face)
    val under = nowRowUnderBaseline(size, fontScale, stale, cardBottom, face, sp)
    val overBaseline = if (cardBottom) {
        size.height - under - RowPlaceTop - face.line(TextFactSp, fontScale)
    } else {
        (face.topEm * sp * fontScale).dp
    }
    val band = (overBaseline + NowGlyphBaselineDrop - NowGlyphPlaceAir) / NowGlyphInk
    val wide = nowLayout(size) == NowLayout.WIDE
    val byWidth = nowHeroLine(size, wide) - NowGlyphShift - IconTextGap - (sp * TempEmWidth * fontScale).dp
    // No larger than a foot on the baseline's drop would fit over the column's foot: it binds
    // where the column ends close under the number (the hours' card), and keeps those glyphs
    // the size they had.
    val byFoot = (under - NowGlyphBaselineDrop) / NowGlyphInkTop
    val drawn = minOf(band, byWidth, byFoot)
    val line = face.line(sp, fontScale)
    return if (drawn >= line) {
        // The figures' middle over the column's foot, less half the box ([nowRowGlyphBottom]).
        val figuresMiddle = under + (face.capEm * sp * fontScale / 2).dp
        RowGlyph(drawn, (figuresMiddle - drawn / 2).coerceAtLeast(0.dp))
    } else {
        RowGlyph(line, (under - (face.bottomEm * sp * fontScale).dp).coerceAtLeast(0.dp))
    }
}

/**
 * How far the number's baseline stands over the foot of the leading column: the number's
 * descent, the stale marker's line under it, and on a one-row card the air under the block
 * ([nowRowAir]). Where the block is taller than the column under the place (old data on the
 * shortest rows, the marker paid out of a number already at its floor) the column squeezes
 * the air and the number's line stands right under the place's, so the baseline is the
 * lower of the two.
 */
private fun nowRowUnderBaseline(
    size: DpSize,
    fontScale: Float,
    stale: Boolean,
    cardBottom: Boolean,
    face: RowFace,
    sp: Float
): Dp {
    val block = (face.bottomEm * sp * fontScale).dp +
        (if (stale) face.line(StaleSp, fontScale) else 0.dp)
    if (!cardBottom) return block
    val planned = block + nowRowAir(size, fontScale, face)
    val squeezed = size.height - RowPlaceTop - face.line(TextFactSp, fontScale) - (face.topEm * sp * fontScale).dp
    return minOf(planned, squeezed)
}

/**
 * The air between the place's line and the top of the glyph's ink: the line box already
 * reaches ~1 dp under a descender, so a sun's top ray stands ~4 dp under the «g» of
 * «Bergamo». One dp was measured on 7 dic 2026 and read as touching.
 */
internal val NowGlyphPlaceAir = 3.dp

/**
 * How far under the number's baseline the band the glyph is sized on reaches
 * ([nowRowGlyphSize]): a round figure's own overshoot. It placed the ink's foot too until the
 * evening of 8 dic 2026, meant as a cloud standing on the digits' ground; a cloud's ink ends
 * at 0.75 of its box, not the sun's 0.845, so its foot stood over the baseline instead, and the
 * box is centred on the figures since ([nowRowGlyphBottom]). Kept for the size: the glyphs
 * stay the size they were.
 */
internal val NowGlyphBaselineDrop = 1.5.dp

/**
 * The share of its box the band is sized on, 0.69 from 0.155 to 0.845 of the box: the height
 * every drawing of the family before 11 Dec 2026 was brought to.
 *
 * The app's own drawings are not brought to one height, and the review of the sizes of that
 * day kept the share after measuring what it leaves them (on the files `tools/draw_icons.py`
 * writes): the sun alone runs from 0.20 to 0.80 of its box, the closed cloud with what falls
 * from it from 0.139 to 0.87–0.92, the showers from 0.10 (0.066 at night) to 0.92–0.95. The
 * box is centred on the figures ([nowRowGlyphBottom]), so what a larger glyph meets first is
 * the place's line: on the reference row's 42.0 dp glyph a rain's cloud stands 5.0 dp under
 * it, a day's showers 3.4 and a night's 2.0, where [NowGlyphPlaceAir] asks for 3; on a 96 dp
 * row's 57.9 dp glyph 4.2 at the least, and there a night's snow showers end 5.6 dp over the
 * card's edge. So the glyph is the size the row holds: a larger share would draw every sky
 * smaller for the tip of one drawing's moon, a smaller one would put that moon in the
 * place's line.
 */
internal const val NowGlyphInk = 0.69f

/** The empty margin over the ink of those drawings, and under it: (1 − [NowGlyphInk]) / 2. */
internal const val NowGlyphInkTop = 0.155f

/** The air under a one-row card's block ([rowAir]), for the fresh number this card prints. */
internal fun nowRowAir(size: DpSize, fontScale: Float, face: RowFace = RobotoRowFace): Dp =
    rowAir(size.height, fontScale, nowRowHeroSp(size, fontScale, stale = false, face = face), face)

/**
 * The far edge of a wide row, filled in the text card's order — a line of sentence, the
 * warning, the lines the sentence needs, the day's range, then more sentence ([TextRowPlan])
 * — with the chip's box where that card has a line of fact. The sentence is laid in the text
 * card's own width ([textSentenceColumn]): the glyph's 4 dp inset and the 10 the leading
 * column gives back are the words' 14.
 */
internal fun nowRowPlan(
    size: DpSize,
    fontScale: Float,
    sentence: Boolean,
    warning: Boolean,
    range: Boolean,
    sentenceNeeds: Int = 1
): TextRowPlan = textRowPlan(
    size, fontScale, sentence, warning, range,
    warningLine = warningBlock(fontScale, drawn = true),
    sentenceNeeds = sentenceNeeds
)

/** Whether the far edge has a line for the chip of its own: the `ownRow` half of
 * [warningSlot], asked of the card the reader would have without the warning. */
internal fun nowRowHasWarningRow(size: DpSize, fontScale: Float, sentence: Boolean): Boolean =
    nowRowPlan(size, fontScale, sentence, warning = true, range = false).showWarning

/** What a drawn chip costs a budget: its own box and the air above it, or nothing. */
internal fun warningBlock(fontScale: Float, drawn: Boolean): Dp =
    if (drawn) warningChipHeight(fontScale) + WarningChipGap else 0.dp

/** On a tall card the sentence takes two lines, as the reference does: the third line
 * would cost the glyph 21 dp, and at the ~131 dp a two-cell card leaves the words every
 * brief sentence fits two lines of 16 sp (measured — which is why «per il resto della
 * giornata» has a brief form, «del giorno»: the full one needed three). */
internal const val TallSentenceMaxLines = 2

/**
 * The hero glyph of a [NowLayout.TALL] card: what the height leaves once the text
 * block under it is paid for, plus the one band the two may share.
 *
 * The text block is the temperature's line, the sentence's two, the place's, and the
 * stale marker's when there is one — each line the box its TextView really occupies
 * ([textLineHeight]). The shared band is [textInkBalance]: the system font leaves about
 * a quarter of an em empty above the temperature's capitals, and the glyph leaves 9 to
 * 12 dp of its own box empty at the bottom (measured over the family, see
 * [WidgetCardPaddingLeading]), so the glyph's box may sink into that leading without
 * any ink meeting. On the reference device's two-by-two (~159 × 189 dp) this puts the
 * glyph at ~69 dp — about 50 dp of drawing against the neighbour's 64 — where a plain
 * stack would have left 61. (It was ~75 at 14 and 15 sp; the two extra points of text
 * the committente asked for on 8 set are paid here, and knowingly.)
 */
internal fun nowTallIconSize(
    size: DpSize,
    fontScale: Float,
    stale: Boolean,
    withSentence: Boolean = true,
    withWarning: Boolean = false
): Dp = heroIconSize(nowTallIconRoom(size, fontScale, stale, withSentence, withWarning))

/**
 * The same arithmetic before the family's floor and ceiling are applied. The RAW number
 * is what [nowTallHasWarningRow] has to see: `heroIconSize` clamps at 52 dp, so a card
 * that has already run out of room and one that has 20 dp to spare come back identical.
 */
internal fun nowTallIconRoom(
    size: DpSize,
    fontScale: Float,
    stale: Boolean,
    withSentence: Boolean,
    withWarning: Boolean,
    temperatureSp: Float = TemperatureSp
): Dp {
    val text = textLineHeight(temperatureSp, fontScale) +
        (if (withSentence) textLineHeight(SentenceSp, fontScale) * TallSentenceMaxLines else 0.dp) +
        textLineHeight(PlaceSp, fontScale) +
        (if (stale) textLineHeight(StaleSp, fontScale) else 0.dp) +
        warningBlock(fontScale, withWarning)
    return size.height - WidgetCardPaddingSnug - WidgetCardPadding - text +
        textInkBalance(temperatureSp, fontScale)
}

/**
 * **The number on a tall card grows with the card** (23 set 2026, widget review). Up to
 * two rows the tall form spends its height on the glyph, and the glyph stops at the
 * family's ceiling ([HeroIconMax], 104 dp) — which is where a three-row card used to stop
 * spending: a 34 sp number and a 104 dp drawing in a card with a hundred dp of nothing
 * between them. What the glyph cannot use now goes to the number, up to [TallTemperatureMax],
 * and never past what the words' column can hold at the widest temperature this app prints.
 *
 * Nothing changes where the glyph has not reached its ceiling: the reference two-by-two
 * (~69 dp of glyph) prints the same 34 sp it always did. The glyph never shrinks for it
 * either — the number takes only the surplus, and a larger number also lends the glyph a
 * larger band of leading ([textInkBalance]), so the recomputed room only grows.
 */
internal fun nowTallTemperatureSp(
    size: DpSize,
    fontScale: Float,
    stale: Boolean,
    withSentence: Boolean,
    withWarning: Boolean
): Float {
    val surplus = nowTallIconRoom(size, fontScale, stale, withSentence, withWarning) - HeroIconMax
    if (surplus <= 0.dp) return TemperatureSp
    val byHeight = textSizeForLine(textLineHeight(TemperatureSp, fontScale) + surplus, fontScale)
    val byWidth = (size.width - WidgetCardPadding * 2).value /
        (TempEmWidth * fontScale.coerceAtLeast(0.1f))
    return minOf(byHeight, byWidth, TallTemperatureMax).coerceAtLeast(TemperatureSp)
}

/**
 * The tall card's ceiling: the text widget's own for a number that stands over its
 * sentence ([TextHeroMax]) — past it a temperature stops being read as a number and starts
 * being read as an ornament, and two cards on one home screen should agree about where.
 */
internal const val TallTemperatureMax = TextHeroMax

/**
 * Whether a tall card can give the chip a line of its own: what the budget leaves once
 * the chip is paid for, against the glyph's own floor. On the reference two-by-two
 * (159 × 189 dp) with the sentence on it does NOT — 68.96 dp of room minus the chip's
 * 24.5 is 44.5, under the family's 52 — and the yellow chip stays home rather than
 * pushing the glyph below the size at which a drawing stops being legible. Turn the
 * sentence off on that same card and the two lines it gives back pay for the chip twice
 * over. A section that does not fit is not drawn: the Today widget's own rule.
 */
internal fun nowTallHasWarningRow(
    size: DpSize,
    fontScale: Float,
    stale: Boolean,
    withSentence: Boolean
): Boolean =
    nowTallIconRoom(size, fontScale, stale, withSentence, withWarning = true) >= HeroIconFloor

/** The floor `heroIconSize` clamps to, named here so the budget above can compare
 * against it rather than against a number it cannot see. */
internal val HeroIconFloor = 52.dp

/**
 * **The next hours on a narrow tall card** (widget review, 13 ott 2026): how many lines of
 * hours fit under the reference two-by-two's hero ([NowTallHeroCard]), at most eight
 * (Glance's ten children, less the hero and its gap) and never more than the strip
 * carries. Zero below two lines: one hour under a hero is a footnote, not a list, and the
 * card keeps the hero it had. On the reference two-by-three it is three, on the two-by-four
 * six.
 */
internal fun nowTallHourRows(size: DpSize, fontScale: Float, available: Int): Int {
    val row = maxOf(HourListRowHeight, textLineHeight(StripHourSp, fontScale))
    val room = size.height - NowTallHeroCard - HourListGap
    val rows = (room / row).toInt().coerceIn(0, minOf(HourListMax, available))
    return if (rows < 2) 0 else rows
}

/** The hero's height when the narrow tall card lists hours under it: the reference
 * two-by-two's, so the two cards' heroes are the same drawing at the same size. */
internal val NowTallHeroCard = 189.dp

internal val HourListGap = 8.dp
internal val HourListRowHeight = 30.dp

/** An hour's drawing on the list: 28 dp of the row's 30 since 11 Dec 2026 (24 until then),
 * the step the strip's took ([StripIconSize]). The row is as tall as it was; a drawing's
 * ink is 25 dp at the most, and two rows' never meet. */
internal val HourListIconSize = 28.dp

/** Wide enough for «-10°», measured at 13 sp Medium with the family's slack. */
internal val HourListTempWidth = 40.dp
internal const val HourListMax = 8

/** The hero number's size, named because two budgets are measured off it. */
internal const val TemperatureSp = WidgetType.Hero

/**
 * The sentence and the place share one size, 16 sp: the sentence Medium in the strong ink
 * (the second thing read after the number), the place Regular in the quiet ink until
 * 7 dic 2026, apart by weight and ink. Since then the place is in the strong ink, Regular
 * since 8 dic 2026 after a day in Medium ([PlaceWeight]): the two are told apart by weight and
 * by their corners. **16 since 8 set 2026** (committente, with the screenshot
 * beside the launcher's own widget, whose description and place both sit at ~17 sp
 * under a ~30 sp number): they were 14 and 15, and read small. Sixteen under a 34 sp
 * hero keeps the reference's ratio, and it is the size at which most brief sentences
 * take two lines in a four-cell column (26 of 35 kinds in Italian, counted on 7 dic 2026:
 * the others take the whole column, and the range steps aside for them, [TextRowPlan]) and
 * «Cavenago di Brianza» (145 dp,
 * measured) still fits the 154 dp a three-cell
 * card leaves the words.
 */
internal const val SentenceSp = WidgetType.Body
internal const val PlaceSp = WidgetType.Body
internal const val StaleSp = WidgetType.Caption

/**
 * 8 dp between glyph and words, not 12: the glyph leaves 9 to 12.5 dp of its own box
 * empty on that side too, so the gap the eye reads is 17 to 20 (5th device pass).
 */
internal val IconTextGap = 8.dp

/** The air between the temperature block and the sentence: the card's own 12. */
internal val SentenceGap = 12.dp
