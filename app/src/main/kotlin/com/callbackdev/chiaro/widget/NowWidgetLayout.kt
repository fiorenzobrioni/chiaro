package com.callbackdev.chiaro.widget

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp

/**
 * The three forms of the Now widget, and the grant that picks one (committente, 8 set
 * 2026, with the launcher's own weather widget beside ours at four sizes for reference).
 *
 * - [NARROW] is the one-row card at two or three cells: the glyph the row's height, and
 *   beside it the temperature over the place, nothing else — there is no honest room for
 *   a sentence beside them.
 * - [WIDE] is the one-row card at four cells or more: the same, and the day's sentence
 *   against the far edge, right-aligned and centred on the row. Both were laid out like
 *   the text card's one-row forms from 15 nov to 11 dic 2026 ([nowRowIsWide]).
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
 * **The one-row card: the drawing the row's height, the number over the place beside it**
 * (committente, 11 dic 2026, with the four-by-one on his phone: «mettere l'icona a sinistra a
 * tutta grandezza senza la scritta della località sopra… a destra dell'icona in basso la
 * località… sopra la località allineato a sinistra con la località la temperatura corrente
 * nella dimensione come è ora… i testi a destra del widget li lascerei così come sono»).
 *
 * It changes two decisions of his: 15 nov 2026, this card laid out as the «In words» card
 * with the glyph in front of the number, and 8 dic 2026, the glyph sized on the band under
 * the place. A place over the row kept the drawing to what was left under it, 42 dp on the
 * reference 85 dp row and 58 on his 96 dp one, the smallest sky on a home screen whose other
 * cards draw theirs the height of the card. It is the form this card had until 15 nov 2026,
 * with what those two days found kept in its numbers: the number stops at the family's hero
 * ([NowRowHeroMax]), the card's ink stands between two equal margins ([rowMargin]), and the
 * far edge is filled in the text card's order ([nowRowPlan]).
 *
 * - **The drawing** is a box the row's height less the card's inset above and below
 *   ([nowRowGlyphBox]: 57 dp on the reference row, 68 on his), centred on the row and
 *   [NowGlyphShift] in from the card's leading inset, so that a cloud's ink, not its box,
 *   stands on the words' edge.
 * - **The number and the place** stand beside it, left aligned ([nowRowBlock]): the
 *   number's capitals as far under the card's top as the place's baseline over its bottom,
 *   the margin the row had. The number is the size it was to a tenth of a point where the
 *   height sets it (29.1 sp on the reference row) and the family's 34 on his; the place is
 *   a step smaller ([NowRowPlaceSp]), so the longest name still leaves the sentence a column.
 * - **The far edge** is laid as it was, in the width it had wherever the place leaves it
 *   ([nowRowLeading]).
 *
 * Whether the row has a far edge: where the words beside the drawing hold the sentence's
 * narrowest column ([TextSentenceColumnMin]) and still leave the number and a name worth
 * reading theirs ([TextWordsMin]). Four cells do on every grid measured (320 dp on a 101 dp
 * row is the narrowest that does, with 7 dp to spare), three do not. Asked of the grant and
 * nothing else, never of the data's age or the reader's font size, so a card cannot change
 * shape while it is looked at.
 */
internal fun nowRowIsWide(size: DpSize): Boolean =
    nowRowWords(size) - SentenceGap - TextSentenceColumnMin >= TextWordsMin

/**
 * The drawing's box on a one-row card: the row's height less the card's inset above and
 * below ([WidgetCardPadding], the margin every card of the family keeps), up to the family's
 * ceiling. 54 dp on a launcher's 82 dp row, 57 on the reference 85, 68 on the committente's
 * 96, 73 on the 101 the other launcher grants: until 11 dic 2026 the same rows drew 37.6,
 * 42.0, 57.9 and 65.2 ([nowRowIsWide]).
 *
 * The box, not the ink: the drawings end at different heights (the sun alone runs from 0.20
 * to 0.80 of its box, a night's showers from 0.066 to 0.95, measured on the files
 * `tools/draw_icons.py` writes), and a box sized on one of them would change with the
 * weather. On the reference row a night's showers' ink stands 3.8 dp under the top inset
 * and 2.9 over the bottom one, the sun's 11.4 from both.
 *
 * **Never wider than leaves the widest number its line**, at the size the height gives the
 * fresh number ([nowRowHeightSp]): it binds on two cells of a row taller than 89 dp, where
 * the box is 59.6 dp beside a 34 sp number (73 would have left the number 27.6 sp and the
 * place 58 dp). The fresh number's, so the drawing is the same size whatever the data's age.
 */
internal fun nowRowGlyphBox(size: DpSize, fontScale: Float = 1f): Dp {
    val byHeight = (size.height - WidgetCardPadding * 2).coerceAtMost(HeroIconMax)
    val number = nowRowHeightSp(size.height, fontScale, stale = false, face = RobotoRowFace) *
        TempEmWidth * fontScale
    val byWidth = size.width - WidgetCardPaddingTrailing - WidgetCardPaddingLeading -
        NowGlyphShift - IconTextGap - number.dp
    return minOf(byHeight, byWidth).coerceAtLeast(0.dp)
}

/**
 * The width the row's words have: from the drawing's box and its gap, or from the words'
 * own inset where the row draws none ([nowRowShowsIcon]), to the card's trailing inset. On a
 * narrow row the number and the place have all of it; on a wide one they share it with the
 * far edge ([nowRowLeading]).
 */
internal fun nowRowWords(size: DpSize, fontScale: Float = 1f, glyph: Boolean = true): Dp {
    val start = if (glyph) {
        WidgetCardPaddingLeading + NowGlyphShift + nowRowGlyphBox(size, fontScale) + IconTextGap
    } else {
        WidgetCardPadding
    }
    return size.width - WidgetCardPaddingTrailing - start
}

/**
 * What a words' edge gives a glyph's: the card's leading inset is 4 dp because the
 * drawings carry a margin of their own, and a row that draws no glyph pays the other 10
 * back, so its number and its place start where every card's words start.
 */
internal val NowGlyphEdgeGive = WidgetCardPadding - WidgetCardPaddingLeading

/**
 * How far in from the card's leading inset the row's drawing stands: **two dp since
 * 11 dic 2026**, so its box starts 6 dp from the card's edge, 8 before the words' 14.
 *
 * The committente asked for the drawing's margin at the side to be the one it has above and
 * below. Read on the box that puts a cloud's ink 21 dp from the edge on the reference row
 * and 22.4 on his, and takes 8 dp from the words for a margin nobody sees: the drawings keep
 * 12.3% of their box empty at the side (the cloud and everything that falls from it, 11.1%
 * a night's showers, 20.1% the sun alone, measured on the ink `tools/draw_icons.py` draws).
 * So the ink stands on the margin, not the box: with two, a cloud's at 13.0 dp on the
 * reference row's 57 dp box and at 14.4 on his 68, a night's showers' at 12.3 and 13.5, the
 * sun's at 17.5 and 19.7.
 *
 * One number for every drawing, not each drawing's own margin: the temperature must not
 * step sideways when the weather changes (16 nov 2026, when the shift was five, then six,
 * then five again on drawings of 38 to 58 dp, whose margins were narrower in dp).
 */
internal val NowGlyphShift = 2.dp

/**
 * **A one-row card's number stops at the family's hero** (committente, 8 dic 2026, with the
 * four-by-one over the family's cards on his home screen: «la temperatura attuale mi sembra
 * troppo grande da soffocare l'icona del meteo»).
 *
 * Measured on his screenshot (96 dp row): the number was 39.5 sp, its «6» 29 dp tall, the
 * largest figure on a screen whose other cards print theirs at 34 sp («5.798», the same
 * Bold); the drawing's ink 35 dp, the smallest drawing there. The family's grammar is a
 * large drawing and a 34 sp number, and since 11 dic 2026 the drawing is the row's height
 * ([nowRowGlyphBox]). The card without its drawing (the provider's narrowest grant) stops
 * there too since that day: its number stands over its place like every other row's.
 */
internal const val NowRowHeroMax = WidgetType.Hero

/**
 * Whether the row draws its glyph: where the box the widest number leaves it
 * ([nowRowGlyphBox]) is at least [NowGlyphMin]. Every one-row grant from two cells up does
 * (54 dp at 159 dp of width on an 82 dp row, the words 77); the provider's 110 dp minimum
 * does not (27 dp), and there the card is the number and the place, which is what the card
 * is for and what makes a position card honest.
 */
internal fun nowRowShowsIcon(size: DpSize, fontScale: Float): Boolean =
    nowRowGlyphBox(size, fontScale) >= NowGlyphMin

/**
 * The smallest drawing the row puts beside its number: the hour strip's own glyph, the
 * smallest sky these cards draw. No row a launcher grants comes near it (54 dp on the
 * shortest measured); it is there for a grant no launcher has been seen to make.
 */
internal val NowGlyphMin = 32.dp

/**
 * The place under the number: the scale's [WidgetType.Label], 13 sp, Regular in the strong
 * ink ([PlaceWeight]), a step under the 16 sp it had over the row (committente, 11 dic 2026,
 * the fourth of four sketches of his card).
 *
 * The step is what the far edge costs. Beside the drawing the words have 302 dp on a 398 dp
 * card and 255 on the reference 340: «Cavenago di Brianza» with its position pin is 165 dp at
 * 16 sp and 135 at 13 (the name 145.3 and 118.1 in Roboto, the pin its size and 4 dp), so at
 * 16 sp the sentence was left 125 dp on the wider card and 78 on the reference one, under its
 * narrowest column; at 13 it has 151 and 104. Under a 34 sp number a 13 sp place reads as its
 * caption, which is what a place under a number is. (The 398 dp card was taken for the
 * committente's until 14 dic 2026: read at the device's 2.8125 px/dp his is ~334 × 81 dp, the
 * reference card's class, with his text at ~84% of the default; PLANNING, «Il telefono del
 * committente, rimisurato».)
 */
internal const val NowRowPlaceSp = WidgetType.Label

/**
 * The least air between the number's line box and the place's, where the height sets the
 * number. Four dp is the air the row's number is «the size it is now» with (committente,
 * 11 dic 2026): 29.07 sp on the reference 85 dp row and 26.02 on a launcher's 82, where
 * the place over the row left 29.05 and 26.19. On his 96 dp row the family's 34 sp stops
 * the number first and the air is 10.2.
 */
internal val NowRowLineAir = 4.dp

/**
 * The number and the place of a one-row card, top to bottom: the number's size, the air
 * over its line ([top]), the air between its line and the place's ([air]) and under the
 * last line ([bottom]).
 */
internal class NowRowBlock(val heroSp: Float, val top: Dp, val air: Dp, val bottom: Dp)

/**
 * **The number over the place, between the row's two margins.** The number's capitals stand
 * [rowMargin] under the card's top and the last line's baseline the same over its bottom:
 * the margin the row had with the place on top (8 dic 2026, committente: «il margine basso
 * sia uguale a quello alto»), 19.4 dp at the default font size, where the family's cards
 * write their labels' capitals. So the card's ink still stands between two equal margins,
 * the figures at the top and a line of words at the bottom, and the drawing's box between
 * the card's own insets beside them ([nowRowGlyphBox]).
 *
 * The number takes what the height leaves once the place's line and [NowRowLineAir] are
 * paid, never more than the words' line holds of the widest number ([TempEmWidth]), between
 * the hero's floor and [NowRowHeroMax]. Old data's marker stands under the place and is the
 * last line then; the number pays for it, down to its own floor ([TextHeroStaleFloor]): 21 sp
 * on the reference row, 24.9 on the committente's.
 *
 * Where the lines are taller than the card (old data on the shortest rows, a large font) a
 * one-row card ([cardBottom]) takes the difference out of the two margins in equal parts, so
 * the ink stays centred and no line is cut before both are spent. The hours' card's row is
 * as tall as its content instead, and grows into the air over the hours: its margins stay
 * whole and [air] is what the band leaves, or nothing.
 *
 * [face] is the phone's line box where the card is drawn ([widgetRowFace]), Roboto's in the
 * tables.
 */
internal fun nowRowBlock(
    size: DpSize,
    fontScale: Float,
    stale: Boolean,
    cardBottom: Boolean = true,
    face: RowFace = RobotoRowFace
): NowRowBlock {
    val margin = rowMargin(fontScale, face)
    val under = nowRowUnder(fontScale, stale, face)
    val bottom = nowRowBottom(fontScale, stale, face)
    val byWidth = nowRowNumberLine(size, fontScale).value / (TempEmWidth * fontScale.coerceAtLeast(0.1f))
    val sp = minOf(nowRowHeightSp(size.height, fontScale, stale, face), byWidth)
        .coerceAtLeast(rowHeroFloor(stale))
    val top = (margin - ((face.topEm - face.capEm) * sp * fontScale).dp).coerceAtLeast(0.dp)
    val spare = size.height - top - face.line(sp, fontScale) - under - bottom
    if (spare >= 0.dp || !cardBottom) return NowRowBlock(sp, top, spare.coerceAtLeast(0.dp), bottom)
    val give = spare / -2f
    return NowRowBlock(sp, (top - give).coerceAtLeast(0.dp), 0.dp, (bottom - give).coerceAtLeast(0.dp))
}

/** The lines under the number's: the place's, and old data's marker's under it. */
private fun nowRowUnder(fontScale: Float, stale: Boolean, face: RowFace): Dp =
    face.line(NowRowPlaceSp, fontScale) + (if (stale) face.line(StaleSp, fontScale) else 0.dp)

/** The air under the last line, its baseline [rowMargin] over the card's bottom. */
private fun nowRowBottom(fontScale: Float, stale: Boolean, face: RowFace): Dp =
    rowMargin(fontScale, face) - (face.bottomEm * (if (stale) StaleSp else NowRowPlaceSp) * fontScale).dp

/**
 * The number the height gives: its capitals' top at the margin, its line's foot
 * [NowRowLineAir] over the place's line, between the hero's floor and [NowRowHeroMax].
 */
private fun nowRowHeightSp(height: Dp, fontScale: Float, stale: Boolean, face: RowFace): Float {
    val figures = height - rowMargin(fontScale, face) - NowRowLineAir -
        nowRowUnder(fontScale, stale, face) - nowRowBottom(fontScale, stale, face)
    return (figures.value / ((face.capEm + face.bottomEm) * fontScale.coerceAtLeast(0.1f)))
        .coerceIn(rowHeroFloor(stale), NowRowHeroMax)
}

/** The number on a one-row card at the reader's [fontScale], old data's marker paid
 * ([nowRowBlock]). */
internal fun nowRowHeroSp(
    size: DpSize,
    fontScale: Float,
    stale: Boolean,
    face: RowFace = RobotoRowFace
): Float = nowRowBlock(size, fontScale, stale, face = face).heroSp

/** The width the number's line may take: the words' on a narrow row, what the sentence's
 * narrowest column leaves of them on a wide one ([nowRowLeading]). */
private fun nowRowNumberLine(size: DpSize, fontScale: Float): Dp {
    val words = nowRowWords(size, fontScale, glyph = nowRowShowsIcon(size, fontScale))
    return if (nowRowIsWide(size)) words - SentenceGap - TextSentenceColumnMin else words
}

/**
 * The column a wide row's number and place stand in: **as wide as its words, and no wider
 * than leaves the far edge the column it had.**
 *
 * [words] is what the place's line takes, its pin and the family's slack with it, measured
 * in the phone's own face ([placeLineWidth]), or old data's marker where that is longer.
 * The column is that, never under the widest number at [heroSp], and never under what
 * leaves the sentence the measure the row gave it with the place on top
 * ([textSentenceColumn]: 132 dp on the reference card, 174 on the committente's): a short
 * name gives the far edge nothing more, so «the texts on the right stay as they are» is true
 * to the dp wherever the name allows, a name and its pin of 107 dp on the reference card.
 *
 * A longer name takes from the sentence down to its narrowest column
 * ([TextSentenceColumnMin]) and is cut after that. «Cavenago di Brianza» with its pin
 * (139 dp with the slack) leaves the sentence 151 dp on the committente's card and 104 on
 * the reference one, where it stands whole to the dp.
 *
 * A width from a measure and not from a table, as this card's two columns were split until
 * 15 nov 2026: the row's form and the plan of its far edge's lines are still the grant's
 * ([nowRowIsWide], [nowRowPlan]); what the name changes is how wide the sentence is set.
 */
internal fun nowRowLeading(size: DpSize, fontScale: Float, heroSp: Float, words: Dp): Dp {
    val row = nowRowWords(size) - SentenceGap
    val asBefore = row - textSentenceColumn(size)
    return maxOf((heroSp * TempEmWidth * fontScale).dp, words, asBefore)
        .coerceAtMost(row - TextSentenceColumnMin)
}

/** What a wide row leaves the sentence beside a column of [leading] ([nowRowLeading]). */
internal fun nowRowSentenceColumn(size: DpSize, leading: Dp): Dp =
    nowRowWords(size) - SentenceGap - leading

/**
 * The far edge of a wide row, filled in the text card's order — a line of sentence, the
 * warning, the lines the sentence needs, the day's range, then more sentence ([TextRowPlan])
 * — with the chip's box where that card has a line of fact. The sentence's lines are counted
 * by the caller at the width the row leaves it ([nowRowSentenceColumn]).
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
    val row = hourListRowHeight(fontScale)
    val room = size.height - NowTallHeroCard - HourListGap
    val rows = (room / row).toInt().coerceIn(0, minOf(HourListMax, available))
    return if (rows < 2) 0 else rows
}

/** The hero's height when the narrow tall card lists hours under it: the reference
 * two-by-two's, so the two cards' heroes are the same drawing at the same size. */
internal val NowTallHeroCard = 189.dp

internal val HourListGap = 8.dp
internal val HourListRowHeight = 30.dp

/** An hour's row as it is counted and as it is drawn (23 dic 2026: counted at the reader's text
 * size and drawn 30 dp tall, its words were cut top and bottom at the largest one). */
internal fun hourListRowHeight(fontScale: Float): Dp =
    maxOf(HourListRowHeight, textLineHeight(StripHourSp, fontScale))

/** An hour's drawing on the list: 28 dp of the row's 30 since 11 Dec 2026 (24 until then),
 * the step the strip's took ([StripIconSize]). The row is as tall as it was; a drawing's
 * ink is 25 dp at the most, and two rows' never meet. */
internal val HourListIconSize = 28.dp

/** Wide enough for «-10°», measured at 13 sp Medium with the family's slack: at the default
 * text size, and times the reader's where it is drawn. */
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
