package com.callbackdev.chiaro.widget

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.callbackdev.chiaro.ui.today.StripHour
import java.time.Duration
import java.time.LocalDateTime

/**
 * The text widget's forms and its type scale (committente, 19 set 2026: «un widget 4x1,
 * ridimensionabile, con informazioni solo testuali — niente icona meteo o altra grafica;
 * una tipografia ordinata e leggibile con le info principali in primo piano»).
 *
 * The other four cards are drawings with words beside them: the glyph fills the height
 * the launcher grants and the words arrange themselves around it. Take the drawing away
 * and the card has no hierarchy left — so this one builds it out of type alone, in four
 * ranks that differ by size AND weight AND ink, never by one of the three on its own:
 *
 * | rank | what | size | weight | ink |
 * |---|---|---|---|---|
 * | 1 | the temperature | [TextHeroFloor]…[TextHeroPanelMax], scaled to the grant | Bold | strong |
 * | 2 | the day's sentence | [TextSentenceSp] | Medium | strong |
 * | 3 | the day's range, the warning's word | [TextFactSp] | Regular (Medium for the figures) | quiet (strong for the figures) |
 * | 4 | the stale marker | [TextStaleSp] | Regular | the freshness ink |
 *
 * **The place is out of the ranks since 7 dic 2026** (committente): it was rank 3, Regular in
 * the quiet ink, and it is now the card's label, as every card of the family has one at its
 * top: the sentence's 16 sp in the strong ink, Regular where the sentence is Medium
 * ([PlaceWeight], 8 dic 2026, after a day in the sentence's own Medium that read as loud as
 * the sentence). It is told from the sentence by its weight and its corner, the top of the
 * card over the number, where the sentence stands at the far side or under the number.
 *
 * **The number is sized by the grant, the way the other cards size their glyph.** A fixed
 * hero could only ever be right on one cell size; [heroIconSize] solves that for a drawing
 * and this file solves the same problem for a figure, with the same shape of answer — what
 * the height leaves once the lines around it are paid, between a floor and a ceiling.
 *
 * Four forms, picked by the grant like [NowLayout]'s:
 *
 * - [TextForm.LINE] — one row too narrow for two columns: the place, the number, the
 *   stale marker, and nothing else.
 * - [TextForm.ROW] — one row with a second column, which is the default 4×1 placement and
 *   also what three cells buys here: the place over the number on the leading side, and
 *   against the far edge the day's sentence with the warning and the day's range under it.
 *   Three cells is one cell better than the Now widget manages, and for a plain reason —
 *   the 66 dp of glyph and its gap that card spends before the first letter, this one does
 *   not have.
 * - [TextForm.STACK] — two rows and up, under four cells wide: the place as an eyebrow at
 *   the top, and everything else against the BOTTOM edge with the air between them.
 * - [TextForm.PANEL] — two rows and up, four cells or wider (committente, 19 set 2026,
 *   second device pass): the same eyebrow, and along the bottom the number on the leading
 *   side at a size the one-row card cannot afford, with the sentence and the day's range
 *   right-aligned beside it.
 *
 * **There are no hourly temperatures on any form** (same pass: «praticamente facciamo
 * sempre senza temperature orarie»). The first draft printed the next hours as figures on
 * a tall card; on a device it read as a second widget stapled under the first, and the
 * card that exists for the hours is the Today widget. What the height buys instead is air
 * between the eyebrow and the block, which is what makes the bottom alignment read as a
 * composition rather than as a list that ran out.
 *
 * Everything here is arithmetic on dp and sp so a table can pin it
 * (`TextWidgetLayoutTest`) rather than a screenshot of one launcher's idea of a cell. The
 * reference figures below are the ones the other layouts are measured against: a one-row
 * card is ~85 dp tall (and ~101 on the other launcher seen to grant one), two cells are
 * ~159 dp wide, three ~250, four ~340, and a four-by-two is ~340 × 189.
 */
internal enum class TextForm { LINE, ROW, STACK, PANEL }

internal fun textForm(size: DpSize): TextForm = when {
    size.height >= TallMinHeight && size.width >= TextPanelMinWidth -> TextForm.PANEL
    size.height >= TallMinHeight -> TextForm.STACK
    textSentenceColumn(size) >= TextSentenceColumnMin -> TextForm.ROW
    else -> TextForm.LINE
}

/**
 * Four cells, on every grid this has been measured on: four cells are ~340 dp on the
 * reference device and ~320 on a five-column grid, three are ~250. A dp threshold and not
 * a cell count because a widget is never told how many cells it got — [TallMinHeight] is
 * the same kind of number for the same reason.
 */
internal val TextPanelMinWidth = 300.dp

/**
 * The leading column of a one-row card: **what a long place name needs, but never out of
 * the sentence's minimum.**
 *
 * It was a flat 42% of the row's slack until 19 set 2026, and on a device that column was
 * 126 dp against the 165 «⌖ Cavenago di Brianza» wants — so the card printed «Cavenago di
 * Bri…» on a row with 174 dp of white space in its other column (committente: «vorrei che
 * si riesca a vedere completamente una località lunga… lasciando così il layout e le
 * dimensioni dei vari testi»). A share cannot fix that, because the two columns do not
 * want the same thing: the leading one wants exactly as much as the name it is holding,
 * and the trailing one wants a measure.
 *
 * So every dp past [TextSentenceColumnMin] goes to the name until the name is satisfied
 * ([TextPlaceColumnIdeal]), and the floor under it is what a narrow card falls back to.
 * On the reference four-cell card that is 168 dp against 132 — where a flat share gave 126
 * against 174 — and three cells still land exactly on the sentence's minimum, so the form
 * this card gains at three cells is not given back. Past the reference card the place takes
 * the next 16 dp ([TextPlaceColumnRoomy], 8 dic 2026) and the sentence everything after them.
 */
internal fun textLeadingColumn(size: DpSize): Dp {
    val words = size.width - WidgetCardPadding * 2 - SentenceGap
    val reference = (words - TextSentenceColumnMin).coerceAtMost(TextPlaceColumnIdeal)
    val roomy = (words - TextSentenceColumnReference).coerceAtMost(TextPlaceColumnRoomy)
    return maxOf(reference, roomy).coerceAtLeast(TextWordsMin)
}

/** What is left for the sentence once the leading column and the gap are paid. Negative
 * on a card too narrow to hold both; the caller compares, never draws. */
internal fun textSentenceColumn(size: DpSize): Dp =
    size.width - WidgetCardPadding * 2 - SentenceGap - textLeadingColumn(size)

/**
 * What the place column wants: «Cavenago di Brianza» is 145 dp at [TextFactSp] (measured,
 * and the same number `NowWidgetLayout` records for the same name at the same size), plus
 * the position pin's box and the air after it — 165 dp, rounded up to 168 so a name a
 * letter longer still lands inside it. Past this the column stops growing and the sentence
 * takes the rest, up to the reference card's measure ([TextSentenceColumnReference]): a
 * column wider than the longest name it will ever hold is white space taken from prose.
 */
internal val TextPlaceColumnIdeal = 168.dp

/**
 * **A card wider than the reference gives the place 16 dp more before the sentence takes the
 * rest** (committente, 8 dic 2026, on his phone: «se c'è anche l'icona del GPS la scritta
 * "Cavenago di Brianza" viene troncata. Vorrei che questa scritta ci stia per intero»). 168 dp
 * holds the name and its pin with 3 dp to spare in Roboto, the face the column was measured
 * in; a phone whose system font sets the same letters a few percent wider cut the name on its
 * last letters. 184 holds it with 19 dp to spare, an eighth of the name. (That phone was taken
 * to be the committente's, on a four-by-one 398 dp wide, from a screenshot read at 2.36 px/dp.
 * Re-measured on 14 dic 2026 at the device's 2.8125 his card is ~334 × 81 dp and his text is
 * ~84% of the default, smaller and not wider: on his card this rule does not come into play,
 * and the name stands whole because the text is smaller. The rule stays, for the wider cards
 * it was written for. PLANNING, «Il telefono del committente, rimisurato».)
 *
 * Paid only where the sentence already has the reference card's 132 dp
 * ([TextSentenceColumnReference]): the reference four-cell card is unchanged, a card 16 dp
 * wider gives them all to the place, and past that the sentence takes the rest again, as it
 * did. On a 398 dp card the sentence keeps 174.
 */
internal val TextPlaceColumnRoomy = 184.dp

/** The sentence's measure on the reference four-cell card (340 dp): what a wider card keeps
 * for it before the place takes [TextPlaceColumnRoomy]. */
internal val TextSentenceColumnReference = 132.dp

/**
 * What the leading column must keep: «−12°» at the hero's floor is ~55 dp and a ten-letter
 * place with its pin ~93, so 96 is where the column stops being able to hold the number
 * AND a name worth reading — the argument the Now widget's one-row card made for its own
 * words' column until 15 nov 2026, at this card's sizes.
 */
internal val TextWordsMin = 96.dp

/**
 * The narrowest column worth a sentence: 96 dp was the household's number for
 * 16 sp, and this card sets prose two points larger, so it asks for one step more room.
 * 104 dp is about eleven characters of 18 sp, and three lines of eleven hold every sentence
 * the brief register can say. The reference three-cell card lands exactly here; two cells
 * give 23 and stay on the narrow form.
 */
internal val TextSentenceColumnMin = 104.dp

/**
 * The hero on a one-row card: the line whose baseline mirrors the place's capitals
 * ([rowHeroLine]), capped at [TextHeroRowMax].
 *
 * The stale marker sits in THIS column rather than under the sentence, and pays for itself
 * out of the number ([rowStaleLine]): a card whose data is old says so before it says
 * anything else loudly, and on the reference 85 dp row that leaves the number its own floor
 * ([TextHeroStaleFloor]). The number is 29.0 sp on the same row when the data is fresh: 39.3
 * until the place went down to the family's inset (7 dic 2026, [RowPlaceTop]), 33.2 until the
 * bottom margin came to match the top one (8 dic 2026).
 *
 * The column it must not overflow is [textLeadingColumn] where there is a second column to
 * share the row with, and the whole width where there is not: the narrow form has no
 * trailing column, so pretending it did would hand the number 96 dp on a card that only
 * has 82.
 */
internal fun textRowHeroSp(size: DpSize, fontScale: Float, stale: Boolean, face: RowFace = RobotoRowFace): Float {
    val column = if (textForm(size) == TextForm.LINE) {
        size.width - WidgetCardPadding * 2
    } else {
        textLeadingColumn(size)
    }
    val fresh = heroSp(rowHeroLine(size.height, fontScale, face), column, fontScale, TextHeroRowMax)
    if (!stale) return fresh
    return heroSp(rowStaleLine(size.height, fontScale, fresh, face), column, fontScale, TextHeroRowMax, TextHeroStaleFloor)
}

/**
 * **A one-row card's place stands at the family's top inset** (committente, 7 dic 2026, with
 * the four-by-one over the family's cards on the home screen: «fare in modo che il margine
 * superiore sia uguale a quello delle app gemelle»). Every card of the family writes its label
 * from the top of the words' 14dp inset ([WidgetCardPadding]), and a home screen reads those
 * labels as one line. A one-row card centred its place and its number as one block in the snug
 * 6dp, so the place's capitals stood ~11dp from the card's top against the family's ~17.5
 * (measured on the committente's screenshot, the four cards side by side).
 *
 * So the block keeps, above the number, the place's line and the 8dp down to that inset; the
 * place stands at the inset, the number centred under it ([RowLeading]), and the number takes
 * what is left. **The number pays the 8dp**: on the reference 85dp row it goes from 39.3sp to
 * 33.2, about the family's own hero (34sp, [WidgetType.Hero]), and its glyph from 51.9dp to
 * 43.9. Its baseline stayed where it was, ~16dp over the card's bottom edge, where the
 * family's last lines stand; since 8 dic 2026 it stands as far over the bottom as the place's
 * capitals under the top ([rowMargin]), and the number paid again. The alternative measured
 * on 7 dic 2026, the place moved and the number kept by laying the two
 * line boxes over each other, left 1dp between a place's descenders and the sun's rays and
 * was dropped: «Bergamo» touched its own glyph.
 */
internal val RowPlaceTop = WidgetCardPadding

/** What the hours' card's hero keeps above its number: the 8dp from the snug inset down to
 * [RowPlaceTop], and the place's line. A one-row card measures from its own top instead
 * ([rowHeroLine]). */
internal fun rowPlaceRoom(fontScale: Float): Dp =
    RowPlaceTop - WidgetCardPaddingSnug + textLineHeight(TextFactSp, fontScale)

/**
 * **A one-row card's bottom margin is its top one** (committente, 8 dic 2026, with the
 * four-by-one under another weather card on his home screen: «voglio che rivedi un attimo il
 * layout in modo che il margine basso sia uguale a quello alto in modo da avere simmetria… Il
 * margine superiore deve rimanere uguale a ora»). The top margin is the space over the place's
 * capitals: [RowPlaceTop], and the part of the place's line box above a capital, 0.338 em of
 * Roboto ([RowFace], measured on the phone): 19.4 dp at the reader's default size, 19.5
 * measured on the committente's phone. The bottom margin is the same distance under the number's baseline, so
 * the card's ink stands between two equal margins: the capitals at the top, the figures at the
 * bottom, which is where the eye measures a block of words.
 *
 * The baseline, not the glyph: the drawings end at different heights (a sun's rays, a cloud's
 * flat foot, the drops of rain under it), and a margin measured on one would move with the
 * weather. The glyph stands on the number's line box, centred on it as before.
 *
 * Paid by the number: on the reference 85 dp row 29.0 sp from 33.2, 26.2 on the 82 dp row two
 * launchers grant, 39.5 from 41.6 on the committente's 96 dp row. Measured the same day, the
 * other mirror, the glyph's ink at the margin, left the number 25.4 sp at 85 dp and 22.9 at 82,
 * under the floor, for a margin that changed with the drawing: dropped.
 */
internal fun rowMargin(fontScale: Float, face: RowFace = RobotoRowFace): Dp =
    RowPlaceTop + ((face.topEm - face.capEm) * TextFactSp * fontScale).dp

/**
 * The system face's line box, as a one-row card's two margins need it, in ems: how far the
 * box reaches over the baseline ([topEm]) and under it ([bottomEm]), and how tall a capital
 * stands ([capEm]). A widget's `TextView` keeps its font padding, so a line is the face's
 * `top` to `bottom`. **Measured on the phone** ([widgetRowFace]), for the reason
 * [measureWidgetText] gives: the card is drawn in the phone's face, not the app's, and a face
 * whose box is a few hundredths of an em taller than Roboto's moved the number 1.6 dp down on
 * the committente's phone (8 dic 2026, measured on his screenshot), which is a margin out of
 * true. [RobotoRowFace] in the tests, and where a face answers something implausible.
 */
internal data class RowFace(val topEm: Float, val bottomEm: Float, val capEm: Float) {
    /** A line of [sp] at the reader's [fontScale]: the box the `TextView` really draws. */
    fun line(sp: Float, fontScale: Float): Dp = ((topEm + bottomEm) * sp * fontScale).dp
}

/** Roboto's, the estimate every budget in this file rests on: a 1.32 em box ([textLineHeight])
 * with 0.271 em under the baseline ([TextDescentEm]) and capitals of 1456 of its 2048 units. */
internal val RobotoRowFace = RowFace(
    topEm = textLineHeight(1f, 1f).value - TextDescentEm,
    bottomEm = TextDescentEm,
    capEm = 0.711f
)

/**
 * The number's line box on a one-row card, its baseline [rowMargin] over the card's bottom:
 * what the height leaves under the place's line, less that margin, is the part of the line
 * above the baseline. Returned as [textLineHeight] reckons a line, so [heroSp] reads it back
 * as the size whose baseline stands there in [face].
 */
internal fun rowHeroLine(height: Dp, fontScale: Float, face: RowFace = RobotoRowFace): Dp {
    val aboveBaseline = height - RowPlaceTop - face.line(TextFactSp, fontScale) - rowMargin(fontScale, face)
    return textLineHeight(aboveBaseline.value / (face.topEm * fontScale.coerceAtLeast(0.1f)), fontScale)
}

/**
 * The air under a one-row card's block: the margin less the number's descent, so the baseline
 * of a number of [heroSp] stands [rowMargin] over the bottom; less where the number is on its
 * floor and the height cannot pay the margin whole. The same for old data as for fresh
 * ([rowStaleLine]): the marker is paid out of the number, never out of the margin, so the
 * block's foot does not move when the data ages and the glyph, sized on the fresh number,
 * still fits beside the two lines. It is also the card's headroom: a face that boxes taller
 * than [face] says grows into it, the last child of the block, before a line is cut.
 */
internal fun rowAir(height: Dp, fontScale: Float, heroSp: Float, face: RowFace = RobotoRowFace): Dp {
    val under = height - RowPlaceTop - face.line(TextFactSp, fontScale) - face.line(heroSp, fontScale)
    return minOf(rowMargin(fontScale, face) - (heroSp * face.bottomEm * fontScale).dp, under).coerceAtLeast(0.dp)
}

/** The number's line box on a one-row card with old data, as [textLineHeight] reckons it: the
 * fresh card's block, with the marker's line taken out of the number's ([rowAir]). [freshSp]
 * is the fresh card's number. */
internal fun rowStaleLine(height: Dp, fontScale: Float, freshSp: Float, face: RowFace = RobotoRowFace): Dp {
    val line = height - RowPlaceTop - face.line(TextFactSp, fontScale) - rowAir(height, fontScale, freshSp, face) -
        face.line(TextStaleSp, fontScale)
    return textLineHeight(line.value / ((face.topEm + face.bottomEm) * fontScale.coerceAtLeast(0.1f)), fontScale)
}

/**
 * **The number never outgrows the block beside it** — the rule the Now widget stated for its
 * one-row glyph until 15 nov 2026, read off this card's own anchor. The trailing column of a one-row
 * card carries two lines of sentence and a line of fact, which is 2 × 23.76 + 21.12 ≈
 * 68 dp; 44 sp has a line box of 58, and 52 would already be taller than everything it
 * stands next to. Without the cap the 101 dp row the other launcher grants would print a
 * 51 sp number beside an 18 sp sentence, which is a poster, not a hierarchy.
 */
internal const val TextHeroRowMax = 44f

/**
 * The trailing column of a one-row card, in the order it fills: one line of sentence
 * first — the column exists for the sentence, and a column that opened with a footnote
 * would be a different card — then the warning's word, then **the lines the sentence
 * needs** at the column's width ([sentenceNeeds], counted by the caller), then the day's
 * range, then as many more lines of sentence as what is left will hold, up to
 * [TextRowSentenceMaxLines].
 *
 * The warning comes before the sentence's second line: a warning is the one fact a card
 * must not drop for prose. **The range comes after the sentence's own lines since
 * 7 dic 2026** (committente, on «Umbrella tomorrow from 2…» in the README's four-by-one:
 * «guarda la frase tagliata»). Until then it came before them, on the argument that every
 * brief sentence takes two lines in a four-cell column ([SentenceSp]). Counted that day
 * ([widgetTextLines]) at the column's 132 dp, one sentence of each kind a card prints, 9 of
 * 35 take three lines or more in Italian («Possibile temporale nel pomeriggio», «Raffiche
 * fino a 70 km/h verso le 21:00») and 6 of 33 in English, so the range cut them where the
 * hour is. A sentence cut on its hour says nothing a reader can use, and the day's high and
 * low are still on the app's page; so on a day whose sentence needs the whole column the
 * range steps aside, and it is back the next day the sentence is shorter.
 *
 * The extra lines after the range are the old safety net, kept: a count is the app's face,
 * and a launcher whose face breaks a word earlier finds the line there when the row has it.
 * On the reference 85 dp row a sentence of two lines keeps the range under it, one of three
 * reads three and no range, and with a warning a sentence of two reads two over the warning.
 */
internal data class TextRowPlan(
    val sentenceLines: Int,
    val showWarning: Boolean,
    val showRange: Boolean
)

internal fun textRowPlan(
    size: DpSize,
    fontScale: Float,
    sentence: Boolean,
    warning: Boolean,
    range: Boolean,
    /** What the warning costs the column: a line of fact here, where it is a word. The Now
     * card lays the same column with the coloured chip in that place, and passes the
     * chip's own box ([warningBlock]). */
    warningLine: Dp = textLineHeight(TextFactSp, fontScale),
    /** The lines the sentence takes at the column's width ([textSentenceColumn]), counted by
     * the caller ([widgetTextLines]); 1, the sentence's guaranteed line, when nobody counted. */
    sentenceNeeds: Int = 1
): TextRowPlan = fillColumn(
    room = size.height - WidgetCardPaddingSnug * 2,
    fontScale = fontScale,
    sentence = sentence,
    warning = warning,
    range = range,
    maxLines = TextRowSentenceMaxLines,
    warningLine = warningLine,
    sentenceNeeds = sentenceNeeds
).asRowPlan()

internal const val TextRowSentenceMaxLines = 3

/**
 * Whether a one-row card has a line to spare for the warning's word — the `ownRow` half of
 * [warningSlot], asked of the card the reader would have WITHOUT the warning on it. The
 * layout depends on the budget and the budget on the layout, and one of the two has to go
 * first; the Today widget unties the same knot the same way.
 */
internal fun textRowHasFactLine(size: DpSize, fontScale: Float, sentence: Boolean): Boolean =
    textRowPlan(size, fontScale, sentence, warning = true, range = false).showWarning

/**
 * The two-column tall card (committente, 19 set 2026: «se la dimensione poi è su 2 righe e
 * le colonne sono almeno 4 valuta di cambiare il layout con la temperatura allineata in
 * basso con font un po' più grande e testo e temperature max e min allineate a destra in
 * basso»).
 *
 * The place stays at the top as the card's eyebrow, on the full width — which is where a
 * long name finally has nothing to compete with — and everything else sits on the BOTTOM
 * edge: the number on the leading side, the sentence and the day's range right-aligned
 * beside it. The air lands in the middle, between the two, which is what makes the card
 * read as a composition instead of a column that ran out of things to say.
 *
 * The two columns are budgeted separately and neither can overflow by construction: the
 * left one is paid out of `height − place − stale` and the right one out of
 * `height − place`, so whichever is taller is still inside the card.
 */
internal data class TextPanelPlan(
    val heroSp: Float,
    val sentenceLines: Int,
    val showWarning: Boolean,
    val showRange: Boolean,
    /** «Più tardi»'s rows under the block, 0 when it is not drawn ([textLaterRows]). */
    val laterRows: Int = 0,
    /** The air under the trailing column that puts its last line on the number's
     * baseline ([textPanelBaselineLift]). */
    val baselineLift: Dp = 0.dp
)

/**
 * [sentenceFitsOneLine] is the sentence MEASURED against its column (24 set 2026, on the
 * device): false, the default, reserves the two lines a sentence may take, which is what
 * every plan did before. The reservation was the bug. «Nuvoloso» under an «Allerta gialla»
 * was budgeted as two lines of sentence plus the two facts, 89.8 dp against the number's
 * 84.5, so the block counted 5 dp taller than the card would ever draw it, «Più tardi» lost
 * a row to it, and the number, pinned to the bottom, dropped a whole row away from its
 * eyebrow on exactly the days with a warning. A sentence that fits one line now reserves
 * one, and the block is the height the card really draws.
 *
 * [descentEm] is the system font's line box under the baseline, in ems: measured on the
 * device by the caller ([widgetTextDescentEm]), a constant in the tests.
 */
internal fun textPanelPlan(
    size: DpSize,
    fontScale: Float,
    stale: Boolean,
    sentence: Boolean,
    warning: Boolean,
    range: Boolean,
    later: Boolean = false,
    sentenceFitsOneLine: Boolean = false,
    descentEm: Float = TextDescentEm
): TextPanelPlan {
    val top = size.height - WidgetCardPadding * 2 - textLineHeight(TextFactSp, fontScale)
    val column = fillColumn(
        room = top,
        fontScale = fontScale,
        sentence = sentence,
        warning = warning,
        range = range,
        maxLines = if (sentenceFitsOneLine) 1 else TextPanelSentenceMaxLines
    )
    val stalePart = if (stale) textLineHeight(TextStaleSp, fontScale) else 0.dp
    val hero = heroSp(top - stalePart, TextPanelLeading, fontScale, TextHeroPanelMax)
    val trailingLast = when {
        column.showRange || column.showWarning -> TextFactSp
        column.sentenceLines > 0 -> TextSentenceSp
        else -> null
    }
    // The alignment is paid only out of what the column left: it is air, and air never
    // costs a line of words.
    val lift = trailingLast?.let {
        textPanelBaselineLift(if (stale) TextStaleSp else hero, it, fontScale, descentEm)
            .coerceAtMost(column.left.coerceAtLeast(0.dp))
    } ?: 0.dp
    // «Più tardi» is paid out of the band the two columns leave between them and the
    // eyebrow — the air that makes this form a composition — and only past the air the
    // form keeps for itself ([TextLaterPanelAir]): a panel that spent its whole band on
    // a table would be a list again. The glyph, when it is on, takes what is left after
    // the table ([textPanelIconSize]); it is still never an input here.
    val block = maxOf(textLineHeight(hero, fontScale) + stalePart, top - column.left + lift)
    return TextPanelPlan(
        heroSp = hero,
        sentenceLines = column.sentenceLines,
        showWarning = column.showWarning,
        showRange = column.showRange,
        laterRows = if (later) textLaterRows(top - block - TextLaterPanelAir, fontScale) else 0,
        baselineLift = lift
    )
}

/**
 * **The number and the day's range on one baseline** (committente, 24 set 2026: «mettere
 * allineati in basso temperatura corrente e temperature min e max»).
 *
 * The two columns were bottom-aligned by their line BOXES, and a line box carries the
 * font's descent under its baseline in proportion to its size: 64 sp keeps ~17 dp under
 * the digits, 16 sp ~4. So the big number stood 13 dp above the «↑ 24° ↓ 12°» it was meant
 * to sit level with, which read as an accident rather than as a choice. The difference
 * between the two descents, put under the trailing column, lands its last line on the
 * number's baseline, and the digits of both stand on one line.
 *
 * [leadingLastSp] is the size of the leading column's last line: the number, or the stale
 * marker when the data is old. That line is smaller than the range, so on a stale card the
 * lift is nothing and the two columns share the marker's baseline as they always did.
 */
internal fun textPanelBaselineLift(
    leadingLastSp: Float,
    trailingLastSp: Float,
    fontScale: Float,
    descentEm: Float = TextDescentEm
): Dp = ((leadingLastSp - trailingLastSp) * descentEm * fontScale).coerceAtLeast(0f).dp

/** The system font's line box under the baseline: Roboto's `bottom` (555 of 2048 units),
 * which the device measures for its own face ([widgetTextDescentEm]). */
internal const val TextDescentEm = 0.271f

/** [textRowHasFactLine] for the panel: the same question, asked of the same card without
 * the warning on it. */
internal fun textPanelHasFactLine(
    size: DpSize,
    fontScale: Float,
    sentence: Boolean
): Boolean = textPanelPlan(
    size, fontScale, stale = false, sentence = sentence, warning = true, range = false
).showWarning

/**
 * The panel's leading column: fixed, because what stands in it is one figure and not a
 * measure. 140 dp is «−12°» at [TextHeroPanelMax] (134.4) plus a couple of dp of slack, so
 * the ceiling and not the width is what decides the number's size on every grant. The
 * sentence takes the rest — 160 dp on the reference four-by-two, 120 at the narrowest card
 * that qualifies as a panel at all.
 *
 * It is NOT [textLeadingColumn]: that column is sized for a place name, and on this form
 * the place is not in it. The name is the full-width eyebrow above both columns.
 */
internal val TextPanelLeading = 140.dp

internal fun textPanelSentenceColumn(size: DpSize): Dp =
    size.width - WidgetCardPadding * 2 - SentenceGap - TextPanelLeading

/**
 * The panel's number, and the reason it may be bigger than any other form's: it does not
 * stand under the words, it stands BESIDE them, so the rule is the one [TextHeroRowMax]
 * states — the number never outgrows the block beside it. That block at its fullest is two
 * lines of sentence, the warning's word and the day's range, 89.8 dp; 64 sp has a line box
 * of 84.5, so the number is as tall as the column beside it and no taller.
 *
 * On every grant a launcher makes, this ceiling is what decides. The height bound in
 * [textPanelPlan] is the guard behind it: a card squeezed to the two-row minimum with a
 * stale marker on it gives 65.4 sp, and anything shorter than that is not a panel.
 */
internal const val TextHeroPanelMax = 64f

/** Two lines on the panel, like the stack and for the same reason the Now widget's tall
 * card gives: the third line is worth more to the number than to the prose, and at 160 dp
 * of measure the brief register almost never asks for it. */
internal const val TextPanelSentenceMaxLines = 2

/**
 * The plan for a tall card too narrow for two columns: what the height buys, in the order
 * it buys it.
 *
 * The order IS the hierarchy, and it is this widget's whole layout argument. The number is
 * reserved first at [TextHeroStackFloor] — on a tall card it is the page's title, and a
 * title that shrank so a footnote could fit would be the card arguing with itself. Then
 * the sentence's two lines, then the warning's word, then the day's range; whatever is left
 * over grows the number, up to [TextHeroMax]. A section that does not fit is not drawn
 * (`DESIGN` §1.1) — the Today widget's own rule for its rain row.
 *
 * The place and the stale marker are never in the order, because they are never optional:
 * a card that dropped its place would be a number about nowhere, and one that dropped its
 * age would be lying about how old it is (VISION §5.9).
 *
 * The sentence's lines are RESERVED, not measured — Glance cannot measure text — so a
 * one-line sentence leaves its second line as air. Since 19 set 2026 that air lands
 * between the eyebrow and the block rather than inside the block, because the place is
 * pinned to the top of the card and everything else to the bottom.
 */
internal data class TextStackPlan(
    val heroSp: Float,
    val sentenceLines: Int,
    val showWarning: Boolean,
    val showRange: Boolean,
    /** «Più tardi»'s rows at the foot of the block, 0 when it is not drawn. */
    val laterRows: Int = 0
)

internal fun textStackPlan(
    size: DpSize,
    fontScale: Float,
    stale: Boolean,
    sentence: Boolean,
    warning: Boolean,
    range: Boolean,
    later: Boolean = false
): TextStackPlan {
    val floor = textLineHeight(TextHeroStackFloor, fontScale)
    val room = size.height - WidgetCardPadding * 2 -
        textLineHeight(TextFactSp, fontScale) -
        (if (stale) textLineHeight(TextStaleSp, fontScale) else 0.dp) -
        floor
    val column = fillColumn(
        room = room,
        fontScale = fontScale,
        sentence = sentence,
        warning = warning,
        range = range,
        maxLines = TextStackSentenceMaxLines,
        growSentenceLast = false
    )
    val heroRoom = floor + column.left.coerceAtLeast(0.dp)
    val hero = heroSp(heroRoom, size.width - WidgetCardPadding * 2, fontScale, TextHeroMax)
    // «Più tardi» comes LAST in the order, after the number has reached its ceiling: on a
    // tall narrow card the number is the page's title and a table is a footnote, so the
    // table is only ever paid out of what the title could not use.
    return TextStackPlan(
        heroSp = hero,
        sentenceLines = column.sentenceLines,
        showWarning = column.showWarning,
        showRange = column.showRange,
        laterRows = if (later) {
            textLaterRows(heroRoom - textLineHeight(hero, fontScale), fontScale)
        } else {
            0
        }
    )
}

internal const val TextStackSentenceMaxLines = 2

/**
 * **«Più tardi»** (23 set 2026): on a card tall enough to have air left over once every
 * other rank is paid, the next hours as lines of type — the time, the temperature, the sky
 * in a word, and the chance of rain when it is worth reading. It is the one thing this card
 * does with height that it could not do with width, and it is what the provider's own
 * description promised for two rows and up before the stack and the panel took their
 * current shape.
 *
 * Budgeted last, always: the number reaches its ceiling first, then the table takes what
 * is left, in whole rows. [TextLaterMinRows] because one hour is not «later», it is a
 * second current condition; [TextLaterMaxRows] because four rows three hours apart already
 * reach the night, and a fifth would be tomorrow's business. On every card one row high,
 * and on the reference two-row cards, it is not drawn at all — those were measured to
 * have no air to give (see `TextWidgetLayoutTest`), so the switch changes nothing there.
 */
internal fun textLaterRows(room: Dp, fontScale: Float): Int {
    val rows = ((room - TextLaterGap) / textLaterRowHeight(fontScale)).toInt()
    return if (rows >= TextLaterMinRows) minOf(rows, TextLaterMaxRows) else 0
}

/** What [rows] of «Più tardi» cost, gap included; nothing for none. */
internal fun textLaterHeight(rows: Int, fontScale: Float): Dp =
    if (rows <= 0) 0.dp else TextLaterGap + textLaterRowHeight(fontScale) * rows

/** A row is one fact line: the temperature sets it, at rank 3 ([TextFactSp]). */
internal fun textLaterRowHeight(fontScale: Float): Dp = textLineHeight(TextFactSp, fontScale)

internal const val TextLaterMinRows = 2
internal const val TextLaterMaxRows = 4

/** Three hours between rows: the stride at which four rows reach from the afternoon into
 * the night, which is the question a glance at «later» is asking. */
internal const val TextLaterStrideHours = 3L

/** The air between the block and the table: enough to read as a new paragraph. */
internal val TextLaterGap = 10.dp

/** The air a panel keeps between its eyebrow and its block even with a table in it — the
 * composition the form exists for (see [TextForm.PANEL]). */
internal val TextLaterPanelAir = 16.dp

/** A rain chance under this is not printed in the table: the word already names the sky,
 * and «10%» beside «Sereno» says nothing a reader can act on. */
internal const val TextLaterRainFloorPct = 30

/** [textRowHasFactLine]'s answer for a narrow tall card, asked the same way and for the
 * same reason: the plan without the warning says whether there is a line for one. */
internal fun textStackHasFactLine(
    size: DpSize,
    fontScale: Float,
    stale: Boolean,
    sentence: Boolean
): Boolean = textStackPlan(
    size, fontScale, stale, sentence, warning = true, range = false
).showWarning

/**
 * The one piece of arithmetic all three budgets share: fill a column of prose and facts
 * out of [room], in the order the hierarchy spends in.
 *
 * One line of sentence first, then the warning's word, then the lines the sentence needs
 * ([sentenceNeeds]; the row's reason is [TextRowPlan]'s), then the day's range, and then —
 * where [growSentenceLast] is on — as many more lines of sentence as what is left will
 * hold. The stack turns that last step off because there the leftover belongs to the
 * number instead, which is the one thing that form does differently.
 */
private data class FilledColumn(
    val sentenceLines: Int,
    val showWarning: Boolean,
    val showRange: Boolean,
    val left: Dp
)

private fun fillColumn(
    room: Dp,
    fontScale: Float,
    sentence: Boolean,
    warning: Boolean,
    range: Boolean,
    maxLines: Int,
    growSentenceLast: Boolean = true,
    warningLine: Dp = textLineHeight(TextFactSp, fontScale),
    sentenceNeeds: Int = 1
): FilledColumn {
    val line = textLineHeight(TextSentenceSp, fontScale)
    val fact = textLineHeight(TextFactSp, fontScale)
    var left = room
    var lines = 0
    if (sentence && left >= line) {
        left -= line
        lines = 1
    }
    if (!growSentenceLast) {
        while (sentence && lines < maxLines && left >= line) {
            left -= line
            lines++
        }
    }
    val showWarning = warning && left >= warningLine
    if (showWarning) left -= warningLine
    while (lines in 1 until minOf(sentenceNeeds, maxLines) && left >= line) {
        left -= line
        lines++
    }
    val showRange = range && left >= fact
    if (showRange) left -= fact
    if (growSentenceLast) {
        while (lines in 1 until maxLines && left >= line) {
            left -= line
            lines++
        }
    }
    return FilledColumn(lines, showWarning, showRange, left)
}

private fun FilledColumn.asRowPlan() = TextRowPlan(sentenceLines, showWarning, showRange)

/**
 * **Where the weather glyph goes, when the reader asks for one** (committente, 20 set 2026:
 * «per ogni layout/dimensione del widget senza cambiare assolutamente niente del testo che
 * c'è adesso… dove si potrebbe aggiungere anche l'icona del meteo attuale»).
 *
 * The condition is the whole design: **no budget above this line changes.** The glyph is
 * not a section the card makes room for — it is drawn only into space the card already
 * leaves empty, so a reader who turns it on loses no line of sentence, no warning, no
 * range, and no dp of number. Every one of the four functions below therefore returns a
 * size or nothing; none of them is an input to a plan.
 *
 * There are two slots, and which one a form uses depends on where its empty space is:
 *
 * - **Beside the number** ([textRowIconSize], [textStackIconSize]). The number is at most
 *   [TempEmWidth] ems wide («−12°»), and on a wide enough card the rest of its line is air.
 *   The glyph fills that air, against the trailing edge of the column, and never grows the
 *   line it sits on.
 * - **Over the words** ([textPanelIconSize]). The panel pins its eyebrow to the top and its
 *   block to the bottom, so the band between them is empty by construction; the glyph
 *   hangs at the end of that band, directly over the sentence.
 *
 * Both are geometric — measured against the WIDEST temperature this app can print, never
 * against the one it is printing — for the reason the Sky widget states about its own
 * forms: a card that changed shape with the forecast could not be aimed.
 */
internal fun textIconSize(slot: Dp): Dp =
    if (slot >= TextIconMin) heroIconSize(slot, min = TextIconMin) else 0.dp

/**
 * The glyph on a one-row card: the number's own line box, and whatever the column has left
 * beside the widest number it could print.
 *
 * Measured against the FRESH number on purpose. A stale card prints a smaller one and puts
 * the marker under it, and the band below the place line is the same height either way
 * (the column fills the row by construction) — so sizing on the fresh number gives a glyph
 * that neither overflows the stale card nor changes size when the data ages.
 *
 * **The number's line box whole, or nothing, since 7 dic 2026**: the rule the Now widget's
 * row had until 11 dic 2026, when its drawing became the row's height ([nowRowGlyphBox];
 * the floor is still [NowGlyphMin]). Until 7 dic it was [TextIconMin] or more, out of a
 * 51.9 dp line; the place went down to the family's inset ([RowPlaceTop]), the number paid
 * 8 dp, and its 43.9 dp line would have dropped the glyph from every one-row card. The glyph
 * is the number's companion at the number's own optical size, so it follows the line.
 *
 * On the reference four-cell row that is 38.3 dp since the bottom margin came to mirror the
 * top one (8 dic 2026; 43.9 until then), and 58.1 on the 101 dp row the other launcher grants.
 * At three cells it was nothing until that day (36.2 dp of air against the line's 43.9, the
 * width this card spends on its sentence); the smaller number leaves 45.0 against 38.3, and
 * the glyph is drawn there too. The line is [face]'s, the box the number really draws.
 */
internal fun textRowIconSize(size: DpSize, fontScale: Float, face: RowFace = RobotoRowFace): Dp {
    val hero = textRowHeroSp(size, fontScale, stale = false, face = face)
    val column = if (textForm(size) == TextForm.LINE) {
        // The narrow form has no second column, so the glyph meets the card's own edge and
        // that edge is a glyph's (4 dp), not a word's — see [TextIconEdgeGive].
        size.width - WidgetCardPadding - WidgetCardPaddingLeading
    } else {
        textLeadingColumn(size)
    }
    val line = face.line(hero, fontScale)
    return if (line >= NowGlyphMin && column - heroWidth(hero, fontScale) >= line) line else 0.dp
}

/**
 * The glyph on a narrow tall card: the same slot, beside the number, against the card's own
 * trailing edge. [heroSp] is the plan's, not the fresh card's, because here the number
 * really does shrink when the marker appears and the glyph shrinks with it — the two sit on
 * one line and the line is what the budget already paid for.
 *
 * Two cells is nothing (27.7 dp against 48 needed) and there is no honest way round it: the
 * stack spends every leftover dp on the number, so there is no air to take and taking it
 * from the number would be changing the text. Two and a half cells upwards it is 48 to 71 dp.
 */
internal fun textStackIconSize(size: DpSize, fontScale: Float, heroSp: Float): Dp {
    val column = size.width - WidgetCardPadding - WidgetCardPaddingLeading
    return textIconSize(
        minOf(textLineHeight(heroSp, fontScale), column - heroWidth(heroSp, fontScale))
    )
}

/**
 * The glyph on the panel: the band between the eyebrow and the block, at the end of it, over
 * the words.
 *
 * The band is `height − the place's line − the trailing column`, and the trailing column is
 * the only thing under the glyph — so the stale marker, which lives in the LEADING column,
 * never costs the glyph a dp. On the reference four-by-two that is 71.2 dp, and 50.1 on a
 * day with a warning, which is the one thing that does take from it: the warning's word is
 * a line the card grew for a reason, and a drawing yields to it.
 */
internal fun textPanelIconSize(size: DpSize, fontScale: Float, plan: TextPanelPlan): Dp {
    val fact = textLineHeight(TextFactSp, fontScale)
    val trailing = textLineHeight(TextSentenceSp, fontScale) * plan.sentenceLines +
        (if (plan.showWarning) fact else 0.dp) +
        (if (plan.showRange) fact else 0.dp) + plan.baselineLift
    val band = size.height - WidgetCardPadding * 2 - fact - trailing - textLaterHeight(plan.laterRows, fontScale)
    return textIconSize(minOf(band, textPanelSentenceColumn(size) + TextIconEdgeGive))
}

/** The widest this app can print a temperature at [sp]: see [TempEmWidth]. */
private fun heroWidth(sp: Float, fontScale: Float): Dp = (sp * TempEmWidth * fontScale).dp

/**
 * The smallest glyph this card's tall forms draw, one step under the family's own hero floor
 * ([heroIconSize] clamps at 52). The step is deliberate and it is not a relaxation of
 * `DESIGN` §13.1: on the other four cards the glyph IS the hero and 52 is where it stops
 * carrying the card at arm's length. Here the hero is the number and the glyph is its
 * companion, at the number's own optical size — 48 dp of box is about 33 of ink, which is
 * what a 39 sp figure puts on the same line. The one-row card's glyph is its number's line
 * since 7 dic 2026 ([textRowIconSize]).
 */
internal val TextIconMin = 48.dp

/**
 * What the card gives back at its trailing edge when a glyph meets it.
 *
 * A glyph edge takes [WidgetCardPaddingLeading] and a words edge [WidgetCardPadding] —
 * the Now widget's measured rule, and the drawings carry 9 to 12.5 dp of margin of their
 * own, so a glyph at the words' inset reads about 10 dp further in than it should. On the
 * three forms whose glyph meets the card (everything but [TextForm.ROW], where it is
 * interior) the card's end padding becomes the glyph's and **the text pays the difference
 * back**, so every line measures exactly as it did without the glyph. That is the whole
 * "nothing moves" promise, written as one number.
 */
internal val TextIconEdgeGive = WidgetCardPadding - WidgetCardPaddingLeading

/**
 * **The card's trailing inset and the give-back that answers it, settled together** —
 * one condition, because the two drifted the moment they were two (21 set 2026).
 *
 * The edge went to the glyph on the strength of the reader's switch alone, while each
 * text paid the 10 dp back only where a glyph really came out of [textIconSize] — and
 * that function answers 0 dp on every grant too small for one: a two-cell stack at any
 * font scale, the reference panel at 1.3, a narrow one-row card at 1.3. On exactly those
 * cards turning the glyph ON moved every line 10 dp towards a 24 dp corner and drew
 * nothing there at all, which is the reverse of what the switch promises.
 *
 * So the pair is decided off the FORM and the switch and nothing else. Whether this grant
 * has room for the drawing is the drawing's business; the inset's business is that the
 * words measure at [WidgetCardPadding] on every card, with a glyph and without one.
 */
internal fun textCardPaddingEnd(form: TextForm?, showIcon: Boolean): Dp =
    if (textGlyphMeetsEdge(form, showIcon)) WidgetCardPaddingLeading else WidgetCardPadding

/** What a text that reaches the trailing edge pays back so that its measure is the one it
 * had without the glyph: [WidgetCardPadding] less whatever the card kept for itself. */
internal fun textEdgeGive(form: TextForm?, showIcon: Boolean): Dp =
    WidgetCardPadding - textCardPaddingEnd(form, showIcon)

/** [TextForm.ROW] keeps the words' edge whatever the switch says: there the glyph is
 * interior, inside the name's own column, and never touches the card. A null form is a
 * card with no report yet, which has no glyph to make room for either. */
private fun textGlyphMeetsEdge(form: TextForm?, showIcon: Boolean): Boolean =
    showIcon && form != null && form != TextForm.ROW

/**
 * **The air a one-row card reserves at its top and bottom edges, and why the card itself
 * no longer enforces it** (committente, 22 set 2026, on the device: la riga
 * «Aggiornato 2 ore fa» tagliata a metà in basso su una card 4×1).
 *
 * Every budget on a one-row card is paid out of `height − [WidgetCardPaddingSnug] × 2`,
 * and [textRowHeroSp] hands the number **everything that is left** once the place's line
 * and the stale marker's are taken off. That is what makes the hero worth calling one —
 * and it also means the leading column measures EXACTLY the height the card gives it, at
 * every grant and every font scale. Zero slack, by construction.
 *
 * [textLineHeight] is an estimate: 1.32 em is Roboto's own top-to-bottom box, and the
 * file that defines it says in as many words that the budgets resting on it «keep a band
 * of slack ([textInkBalance]) that absorbs a font whose box is a few hundredths taller».
 * This one keeps none — so on a device whose system font boxes at ~1.37 em the column
 * wants ~3 dp more than the card allows, the vertical LinearLayout the row compiles to
 * measures its last child with what is left, and a `TextView` measured under its own line
 * height draws the line and cuts it. The last child is the stale marker, which is why the
 * only thing that ever showed the error was the one line that can never be dropped
 * (VISION §5.9). Past font scale 1.15 the same column overruns for a second reason — the
 * number is already on its floor ([TextHeroFloor]) and cannot pay for the marker any
 * more — and lands on the same casualty.
 *
 * **The fix is that the two numbers are not the same number.** The budget still SPENDS
 * the snug 6 dp at each edge, so every size and every position on this card is the one it
 * was; the card stops RESERVING it, so the block may grow into it when the real font is
 * taller than the estimate. Nothing moves when it does not need to: a one-row card
 * centres its columns vertically ([TextForm.ROW]'s row and [TextForm.LINE]'s column both
 * do), and a centred block of height *h* sits at `(height − h) / 2` whatever the
 * symmetric inset around it is. So on every grant where the estimate holds the card draws
 * to the dp what it drew before, and on the ones where it does not the column has
 * [TextRowHeadroom] to overrun into before anything is clipped — 12 dp, which is ~16% of
 * the reference 85 dp row's own budget.
 *
 * Only the one-row forms. The stack and the panel pin their eyebrow to the top and their
 * block to the bottom, so their inset is a position and not just air, and there the words
 * keep the card's own [WidgetCardPadding] exactly as before — as does a card with no
 * report yet, whose form is null.
 */
internal fun textCardPaddingVertical(form: TextForm?): Dp =
    if (textOneRow(form)) 0.dp else WidgetCardPadding

/** What a one-row card may overrun its own budget by before a line is clipped: the air
 * the budget spends at both edges, lent back by [textCardPaddingVertical]. */
internal val TextRowHeadroom = WidgetCardPaddingSnug * 2

/** The two forms that are one row of words: both centre what they hold, which is what
 * makes the headroom free of charge. */
internal fun textOneRow(form: TextForm?): Boolean =
    form == TextForm.ROW || form == TextForm.LINE

/**
 * The number's size, given the height it may occupy and the column it must not overflow.
 * [textSizeForLine] inverts the line box; the width guard is the other half of
 * the glyph's `minOf(byHeight, byWidth)` on the other cards, at this card's units — the widest
 * temperature this app prints is «−12°», about [TempEmWidth] ems of the system font at the
 * weight this card sets it in, so a column of *w* dp carries at most `w / (2.1 × fontScale)`
 * sp of it.
 */
private fun heroSp(room: Dp, column: Dp, fontScale: Float, max: Float, floor: Float = TextHeroFloor): Float {
    val byWidth = column.value / (TempEmWidth * fontScale.coerceAtLeast(0.1f))
    return minOf(textSizeForLine(room, fontScale), byWidth)
        .coerceIn(floor, max)
}

/** «−12°»: a minus (~0.55 em), two digits (~0.57 each) and a degree sign (~0.4) of Roboto
 * Bold, rounded up so the guard errs towards the smaller number. The hero's degree is a ring
 * of its own since 8 dic 2026, [DegreeRingGapEm] and [DegreeRingShare] of the figures, ~0.30 em
 * where the font's sign was ~0.4: the guard still errs the same way. */
internal const val TempEmWidth = 2.1f

/**
 * **The hero number's degree is a ring a third of the figures' height** (committente, 8 dic
 * 2026, on the four-by-one on his phone: «il pallino indicativo dei gradi nella temperatura
 * attuale mi sembra grande… sembra un po' massiccio»).
 *
 * Measured on his screenshot: the phone's face draws its «°» at 48% of the figures' height,
 * with a stroke of 11 px against the «6»'s 14, a second figure in miniature at the hero's size;
 * the launcher's own weather card beside it, 38%; Google Sans, the app's face, 34%. A widget is
 * drawn in the phone's face and never the app's, so the sign's size was the phone's to choose.
 * Now the figures are a text and the degree a ring drawn after them ([HeroFigure]): its top on
 * the figures' top, 36% of their height, its stroke a quarter of its width, so it is a mark
 * beside the number rather than a second one, on every phone alike. The committente chose it on
 * a drawing of his own card (option «A1», the same day) over a lighter number, which would
 * have stood thinner than the family's 34 sp Bold on the same screen.
 *
 * The figures keep their whole description for a screen reader («6°»): the ring says nothing.
 * Only the hero's: at 16 sp the font's own sign is in proportion (the day's high and low, the
 * hours).
 */
internal const val DegreeRingShare = 0.36f

/** The air between the figures and the ring, after the figure's own side bearing: about a
 * tenth of the figures' height in all, as drawn on the committente's card. */
internal const val DegreeRingGapEm = 0.04f

/** The ring's side at a hero of [em] (the text size the `TextView` really draws, in dp). */
internal fun degreeRingSize(em: Dp, face: RowFace): Dp = em * (DegreeRingShare * face.capEm)

/** How far under the top of the figures' line box the ring stands: the font padding over a
 * capital, so its top is the figures' top. */
internal fun degreeRingTop(em: Dp, face: RowFace): Dp = em * (face.topEm - face.capEm)

/** The air before the ring. */
internal fun degreeRingGap(em: Dp): Dp = em * DegreeRingGapEm

/**
 * Below this a temperature stops being a hero and becomes just another line.
 *
 * **26 since 19 set 2026**, from 30, and the reason is arithmetic rather than taste: rank 3
 * went from 14 sp to 16, so the place's line grew by 2.6 dp and the stale marker's budget
 * with it. On the reference 85 dp row a stale card now leaves 37.4 dp, which is 28.3 sp —
 * under the old floor, and a floor that cannot be paid is not a floor, it is a clipped
 * line. At 26 the same card keeps its real number and the floor goes back to being what it
 * is meant to be: the point below which a squeezed card stops shrinking the figure, not a
 * size any measured grant reaches. Fresh data on that row read 39.3 sp.
 *
 * **Fresh data's floor since 7 dic 2026.** The place went down to the family's inset that day
 * ([RowPlaceTop]) and the number paid the 8 dp: fresh data on the reference row reads 33.2 sp,
 * a stale card's 29.4 dp of line are 22.2 sp, under this floor again. A stale card has its own
 * ([TextHeroStaleFloor]); this one stays the fresh card's, and the one the Now widget's row
 * stops its own number at ([nowRowBlock]).
 */
internal const val TextHeroFloor = 26f

/**
 * **A one-row card with old data has a floor of its own** (7 dic 2026), because the marker
 * pays for itself out of the number and the place's room took 8 dp more that day: on the
 * reference 85 dp row a stale card leaves 29.4 dp, 22.2 sp. At 26 the column wanted 78 dp of
 * 73, eating 5 of the 12 the card lends back for a font that boxes taller
 * ([TextRowHeadroom]) before any font was taller, and at font scale 1.15 it wanted 88.5 of
 * 85: the marker, the last child, clipped. At 21 the reference row pays its budget to the dp
 * and the 1.15 column is 80.9, so a font box 4% taller than the estimate still fits the
 * card's 85 (`TextWidgetLayoutTest`). A smaller number is also the right one where it is: the
 * card says first that the figure is old. Only for the number: the glyph's gate stays at
 * [TextHeroFloor], so a card does not grow or lose its glyph because its data aged.
 */
internal const val TextHeroStaleFloor = 21f

/** The floor a one-row card's number stops at: old data's ([TextHeroStaleFloor]) or fresh. */
internal fun rowHeroFloor(stale: Boolean): Float = if (stale) TextHeroStaleFloor else TextHeroFloor

/** A narrow tall card reserves this much for its number before anything optional is paid:
 * the rank-1 line of a page, not what is left after the footnotes. */
internal const val TextHeroStackFloor = 40f

/** The narrow tall card's ceiling: past this a temperature set OVER its own sentence stops
 * being read as a number and starts being read as an ornament. The panel's is higher
 * ([TextHeroPanelMax]), because there the number stands beside the words instead. */
internal const val TextHeroMax = 56f

/**
 * Rank 2, the day's sentence: **the scale's [WidgetType.Body], 16 sp, since 13 ott 2026**
 * (committente, after the widget review: «mettila in scala»), Medium in the strong ink, over
 * rank 3's 16 sp Regular in the quiet one. Ranks 2 and 3 now share a size and sort by weight
 * and ink, which is exactly how the Now card has always set its sentence over its place; the
 * hero above them still differs by all three. Since 7 dic 2026 the place is the card's label,
 * out of the ranks, in this sentence's size and ink and in Regular ([PlaceWeight]): the two are
 * told apart by their weight and their corners, the label at the top over the number, the
 * sentence at the far side or under the number. What follows is the size's history.
 *
 * It was 18 sp, two points above the household's 16. The other cards put the sentence beside a drawing, and the drawing is
 * what carries the card at arm's length; here the sentence IS the second thing to read, so
 * it takes the step the glyph's absence pays for.
 *
 * **18 since 19 set 2026** (committente, on the device), from 17: rank 3 went up to the
 * household's 16 in the same pass and 17 over 16 is not a rank, it is a rounding error. Two
 * points, with Medium against Regular and the strong ink against the quiet one, is the
 * smallest gap that still sorts at arm's length. At 18 the reference four-cell card's
 * trailing column still holds «Temporale forte verso le 15:00» in two lines, which is the
 * measurement that stopped it going to 19.
 */
internal const val TextSentenceSp = WidgetType.Body

/**
 * Rank 3, the facts: the place, the day's high and low, the warning's word. **16 sp since
 * 19 set 2026** (committente, on the device: «la località un pochino più grande», «max e
 * min un po' più grandi»), from 14 — which lands it on the household's own 16, the size
 * every other card prints a place and a range at, so the five widgets now agree about what
 * rank a fact is.
 *
 * Inside the rank the other two axes still do the sorting: the warning's word is Regular in
 * the quiet ink, the figures Medium in the strong one, and the range carries its two marks.
 * The place was in this rank, Regular in the quiet ink, until 7 dic 2026; it keeps the size
 * and the weight as the card's label, in the strong ink ([PlaceWeight]).
 */
internal const val TextFactSp = WidgetType.Body

/** Rank 4, the footnote: the stale marker, at the household's own stale size and in the
 * freshness ink it wears on every other card. */
internal const val TextStaleSp = WidgetType.Caption

/**
 * The hours «Più tardi» prints: from the first one at least [TextLaterLeadMinutes] ahead
 * that falls on the stride's own clock (18:00, 21:00, 00:00 — times a reader can say out
 * loud, not 16:00 and 19:00 because it happened to be ten past three), then every
 * [TextLaterStrideHours] after it, as many as the strip holds.
 *
 * The lead is there because the hour already under way is the big number's, and the next
 * one is so close to it that a row for it would repeat the hero rather than add to it.
 * Matched on time rather than on list positions, so a gap in the strip can never shift a
 * row onto the wrong hour — a missing hour is a missing row.
 */
internal fun laterHours(strip: List<StripHour>, now: LocalDateTime): List<StripHour> {
    val from = now.plusMinutes(TextLaterLeadMinutes)
    val first = strip.firstOrNull {
        !it.hour.time.isBefore(from) && it.hour.time.hour % TextLaterStrideHours.toInt() == 0
    } ?: return emptyList()
    // Stepped on the instant, which is an hour's identity, and not on its label: on the
    // night the clocks change the label repeats or skips (`HourlyForecast.time`), and a
    // row three hours on should be three real hours on, printed with the time it will be.
    return (0 until TextLaterMaxRows).mapNotNull { step ->
        val at = first.hour.at.plus(Duration.ofHours(step * TextLaterStrideHours))
        strip.firstOrNull { it.hour.at == at }
    }
}

internal const val TextLaterLeadMinutes = 90L

/** The table's quiet columns, the time and the word: a step under the temperature beside
 * them, so the figure is what the eye lands on in every row. */
internal const val TextLaterSp = WidgetType.Label

/** «00:00» at [TextLaterSp] with a gap after it, and «12:00 AM» for a 12-hour clock. */
internal val TextLaterTimeColumn24 = 44.dp
internal val TextLaterTimeColumn12 = 70.dp

/** «−12°» at [TextFactSp] Medium with a gap after it. */
internal val TextLaterTempColumn = 42.dp

/** «100%» at [TextLaterSp] Medium with a gap after it. */
internal val TextLaterRainColumn = 42.dp

/**
 * The narrowest the sky's word may be given: «Poco nuvoloso» at [TextLaterSp] is ~88 dp,
 * and the table's words are short enough that this is most of them. Under it the column is
 * not drawn — the card keeps the time and the figures, which is what a two-cell card has
 * room to say.
 */
internal val TextLaterWordMin = 84.dp

internal data class LaterColumns(
    val time: Dp,
    val temperature: Dp,
    /** 0 when no row has a chance worth printing: no empty column is kept for nothing. */
    val rain: Dp,
    val word: Boolean
)

/** «Più tardi»'s columns for a table [width] wide, at the reader's [fontScale]. */
internal fun laterColumns(width: Dp, fontScale: Float, is24h: Boolean, rain: Boolean): LaterColumns {
    val time = (if (is24h) TextLaterTimeColumn24 else TextLaterTimeColumn12) * fontScale
    val temperature = TextLaterTempColumn * fontScale
    val rainColumn = if (rain) TextLaterRainColumn * fontScale else 0.dp
    return LaterColumns(
        time = time,
        temperature = temperature,
        rain = rainColumn,
        word = width - time - temperature - rainColumn >= TextLaterWordMin * fontScale
    )
}
