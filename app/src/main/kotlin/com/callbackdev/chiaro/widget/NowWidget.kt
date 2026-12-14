package com.callbackdev.chiaro.widget

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import com.callbackdev.chiaro.ui.format.Formats
import com.callbackdev.chiaro.ui.format.LocalClock
import com.callbackdev.chiaro.ui.icons.ChiaroIcons
import com.callbackdev.chiaro.domain.settings.UnitSettings
import com.callbackdev.chiaro.ui.today.Headline
import com.callbackdev.chiaro.ui.today.HeadlineText
import com.callbackdev.chiaro.ui.today.TodayUiState
import com.callbackdev.chiaro.ui.today.WeatherText
import java.time.Instant
import java.util.Locale

/**
 * The Now widget (VISION §5.9): icon, temperature, place — the glance in the word's
 * old sense, drawn big enough to be one (device review, 3 set) — and, where the grant
 * has room and the reader has not turned it off, the day's sentence. Three forms, one
 * per kind of grant ([NowLayout]): the launcher's size picks the form, the widget's own
 * settings whether the sentence is there at all. The one-row forms are the drawing the
 * row's height with the number over the place beside it since 11 dic 2026 ([NowHeroRow]);
 * from 15 nov 2026 to that day they were the text card's with the glyph in front of the
 * number, and the second arrangement they had before, the glyph at the far edge, went on
 * 15 nov (committente: «toglierei l'opzione per l'icona a destra»). Stale data states its
 * age; no place says so; nothing here is ever a guess.
 */
class NowWidget : GlanceAppWidget() {

    /** Exact sizing so [LocalSize] is the size the launcher really granted: the form,
     * the glyph and the sentence's line count are all read off it. */
    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val appWidgetId = runCatching {
            GlanceAppWidgetManager(context).getAppWidgetId(id)
        }.getOrDefault(0)
        // The revision is read BEFORE the load, so the model composed below is only
        // re-read when something really changed after it (see [WidgetRefresh]: Glance
        // does not run this function again while the session is alive, which is why
        // everything the widget draws is observed from inside the composition).
        val loadedAt = WidgetRefresh.revision.value
        val initial = WidgetData.load(context, appWidgetId)
        provideContent {
            val model = rememberWidgetModel(context, appWidgetId, initial, loadedAt)
            val schemes = rememberWidgetSchemes(
                context, model.settings.dynamicColor, model.settings.palette
            )
            NowWidgetContent(model, schemes, rememberSkyBitmap(model))
        }
    }
}

/**
 * The one-row card, and the hero row of the hours' card: **the drawing the row's height, and
 * beside it the number over the place** (committente, 11 dic 2026; the arithmetic and its
 * reasons are [nowRowIsWide]'s and [nowRowBlock]'s). On a [wide] row, against the far edge,
 * the sentence, the warning's chip and the day's high and low with their marks, as before.
 *
 * It assumes the card's leading inset is the glyph's ([WidgetCardPaddingLeading]): the
 * drawing's box stands [NowGlyphShift] in from it, and a row that draws none pays
 * [NowGlyphEdgeGive] back, so its words stand where every card's do.
 *
 * [wide] and [warning] are the hours' card's to settle when it is the caller — its budget
 * decides them for the whole card, strip included — and the row's own otherwise.
 *
 * [size] is the card the row is reckoned on, and [inset] how far the row's box stands in
 * from it above and below: nothing on a one-row card, whose row is the card; the snug 6 dp on
 * the hours' card, whose hero is the four-by-one's between those insets ([todayHeroSize]).
 * [cardHigh] says whether the row is the card's height or its content's (the hours' card's
 * hero): only the first may stretch its words' column to the row, because Glance turns a
 * container that wraps its content into one that fills as soon as a child fills, and the hero
 * would take the hours' room. There the column's airs are all fixed, and on the estimate the
 * band was measured with it is as tall as the drawing's box and its insets, to the dp.
 *
 * **A screen reader hears the number first, then the place** (the number stands over it),
 * then the far edge: the order the two-row card has always had. With the place over the row
 * it was the place first (7 dic 2026, `WidgetReadingOrderTest`).
 */
@Composable
internal fun NowHeroRow(
    content: TodayUiState.Content,
    model: WidgetModel,
    palette: WidgetPalette,
    size: DpSize,
    modifier: GlanceModifier = GlanceModifier.fillMaxSize(),
    wide: Boolean = nowLayout(size) == NowLayout.WIDE,
    warning: WarningSlot? = null,
    inset: Dp = 0.dp,
    cardHigh: Boolean = true
) {
    val context = LocalContext.current
    val scale = fontScale(context)
    // On a one-row card the two margins are reckoned in the phone's own face ([rowMargin]);
    // the hours' card's row has the hours under it and keeps the estimate its band was
    // measured with.
    val face = if (cardHigh) widgetRowFace() else RobotoRowFace
    val block = nowRowBlock(size, scale, content.marked, cardBottom = cardHigh, face = face)
    val glyph = if (nowRowShowsIcon(size, scale)) nowRowGlyphBox(size, scale) else 0.dp
    // What the number and the place have: the whole of the words on a narrow row; on a wide
    // one the column their own widths ask for, measured, so the far edge keeps the rest.
    val marker = if (content.marked) markerText(context, content, Instant.now(LocalClock.current)) else null
    val column = if (wide) {
        nowRowLeading(
            size, scale, block.heroSp,
            words = maxOf(
                placeLineWidth(context, content.city.name, model.fromGps, NowRowPlaceSp),
                marker?.let { measureWidgetText(context, it, StaleSp, medium = false) + RowFitSlack } ?: 0.dp
            )
        )
    } else {
        nowRowWords(size, scale, glyph = glyph > 0.dp)
    }
    val wordsStart = if (glyph > 0.dp) IconTextGap else NowGlyphEdgeGive
    // Six children at most, against Glance's ten. The air between the two lines is the
    // column's weight on a one-row card, so a face that boxes taller than the estimate grows
    // into it and the two margins hold.
    val words: @Composable (GlanceModifier) -> Unit = { outer ->
        Column(modifier = outer.padding(start = wordsStart)) {
            Spacer(modifier = GlanceModifier.height((block.top - inset).coerceAtLeast(0.dp)))
            Temperature(content, model, palette, block.heroSp)
            if (cardHigh) {
                Spacer(modifier = GlanceModifier.defaultWeight())
            } else {
                Spacer(modifier = GlanceModifier.height(block.air))
            }
            PlaceLine(
                name = content.city.name,
                fromGps = model.fromGps,
                palette = palette,
                size = NowRowPlaceSp.sp
            )
            StaleLine(content, palette, width = column)
            Spacer(modifier = GlanceModifier.height((block.bottom - inset).coerceAtLeast(0.dp)))
        }
    }
    // Three children at most, against Glance's ten.
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
        if (glyph > 0.dp) {
            // The box between the card's insets: the row's own height centres it on a one-row
            // card; on the hours' card the insets are the box's, and give the row its height.
            // The air is the wrapper's, never the drawing's own (`WidgetGlyphBoxTest`).
            val edge = if (cardHigh) 0.dp else (WidgetCardPadding - inset).coerceAtLeast(0.dp)
            Box(modifier = GlanceModifier.padding(start = NowGlyphShift, top = edge, bottom = edge)) {
                HeroIcon(content, model, palette, glyph)
            }
        }
        if (!wide) {
            val whole = GlanceModifier.defaultWeight()
            words(if (cardHigh) whole.fillMaxHeight() else whole)
        } else {
            // A width and not a weight: the column is the number's and the place's
            // ([nowRowLeading]), and the far edge takes what is left.
            val leading = GlanceModifier.width(column + wordsStart)
            words(if (cardHigh) leading.fillMaxHeight() else leading)
            val sentenceOn = model.look.showSentence
            // Settled on the card the reader would have WITHOUT the warning, as the text card
            // does: the layout depends on the budget and the budget on the layout, and one
            // goes first.
            val slot = warning ?: warningSlot(
                level = model.warning?.maxLevel,
                enabled = model.look.showWarning,
                headlineShown = sentenceOn,
                sentenceSlot = true,
                ownRow = nowRowHasWarningRow(size, scale, sentenceOn),
                headlineIsWarning = content.headline is Headline.Official
            )
            val day = cardPair(content)?.takeIf { model.look.showDayRange }
            // Counted at the width the place leaves, so a sentence that needs the column is
            // never cut for the range.
            fun needs(text: String) =
                widgetTextLines(context, text, SentenceSp, medium = true, nowRowSentenceColumn(size, column))
            val (sentenceText, plan) = cardSentence(
                context, content, model.settings.units,
                nightPairAsked = day?.evening == true,
                needs = ::needs,
                plan = { nowRowPlan(size, scale, sentenceOn, slot.drawn, range = day != null, sentenceNeeds = needs(it)) },
                lines = { it.sentenceLines },
                pairShown = { it.showRange }
            )
            // Three children at most, against Glance's ten.
            Column(
                horizontalAlignment = Alignment.End,
                modifier = GlanceModifier.padding(start = SentenceGap).defaultWeight()
            ) {
                if (plan.sentenceLines > 0) {
                    Text(
                        text = sentenceText,
                        style = sentenceStyle(palette, TextAlign.End),
                        maxLines = plan.sentenceLines,
                        modifier = GlanceModifier.fillMaxWidth()
                    )
                }
                model.warning?.maxLevel?.takeIf { plan.showWarning }?.let { level ->
                    WarningChipRow(
                        level, palette, if (plan.sentenceLines > 0) WarningChipGap else 0.dp, model.warningTomorrow,
                        room = nowRowSentenceColumn(size, column)
                    )
                }
                day?.takeIf { plan.showRange }?.let {
                    DayRange(
                        it.highC, it.lowC, model.settings.units, palette,
                        size = TextFactSp.sp, marks = true, evening = it.evening,
                        room = nowRowSentenceColumn(size, column)
                    )
                }
            }
        }
    }
}

/**
 * The two-row card: the glyph alone in the top trailing corner, the words stacked
 * against the bottom leading one — temperature, sentence, place, in the order the
 * reference stacks them and the order the app's own Today reads.
 *
 * A [Box] rather than a [Column], so the glyph is sized by [nowTallIconSize] and
 * anchored to the top while the words hang from the bottom: the two may share the
 * temperature's empty leading band (the budget counts on it), which a Column that
 * stacks boxes could never let them do. Horizontally they do not meet either — the
 * glyph is on the trailing side, the number on the leading one — so the only place
 * the two could touch is a band that is empty by construction. With the sentence
 * turned off the budget gives its two lines to the glyph.
 */
@Composable
private fun TallContent(
    content: TodayUiState.Content,
    model: WidgetModel,
    palette: WidgetPalette,
    size: DpSize,
    withSentence: Boolean,
    warning: WarningSlot = WarningSlot.NONE
) {
    val context = LocalContext.current
    val scale = fontScale(context)
    val temperatureSp = nowTallTemperatureSp(
        size, scale, content.marked, withSentence, warning.drawn
    )
    Box(
        contentAlignment = Alignment.TopEnd,
        modifier = GlanceModifier.fillMaxSize()
    ) {
        HeroIcon(
            content, model, palette,
            heroIconSize(
                nowTallIconRoom(
                    size, scale, content.marked, withSentence, warning.drawn, temperatureSp
                )
            )
        )
        // The words stop at the words' inset on the trailing side too: the card's
        // end padding is the glyph's 4, so the column pays the difference itself.
        Column(
            verticalAlignment = Alignment.Bottom,
            horizontalAlignment = Alignment.Start,
            modifier = GlanceModifier
                .fillMaxSize()
                .padding(end = WidgetCardPadding - WidgetCardPaddingLeading)
        ) {
            Temperature(content, model, palette, temperatureSp)
            if (withSentence) {
                Text(
                    // The words' measure: the card's 14 at the start, its 4 and the column's 10
                    // at the end.
                    text = cardSentence(
                        context, content, model.settings.units, pairShowsNight = false,
                        sizeSp = SentenceSp, width = size.width - WidgetCardPadding * 2,
                        lines = TallSentenceMaxLines
                    ),
                    style = sentenceStyle(palette, TextAlign.Start),
                    maxLines = TallSentenceMaxLines,
                    modifier = GlanceModifier.fillMaxWidth()
                )
            }
            // Five children at most in this column, against Glance's ten.
            model.warning?.maxLevel?.takeIf { warning.drawn }?.let { level ->
                WarningChipRow(level, palette, if (withSentence) WarningChipGap else 0.dp, model.warningTomorrow)
            }
            // Under the sentence the place closes it rather than heading the card.
            PlaceLine(
                name = content.city.name,
                fromGps = model.fromGps,
                palette = palette,
                size = PlaceSp.sp
            )
            StaleLine(content, palette)
        }
    }
}

/** One hour of the narrow tall card's list: the hour, its drawing, its temperature. The
 * strip's three things on a line, in the strip's sizes, the temperature against the words'
 * edge like the hero's words. */
@Composable
private fun HourListRow(
    strip: com.callbackdev.chiaro.ui.today.StripHour,
    model: WidgetModel,
    palette: WidgetPalette
) {
    val context = LocalContext.current
    val locale = glanceLocale()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = GlanceModifier
            .fillMaxWidth()
            .height(HourListRowHeight)
            .padding(end = WidgetCardPadding - WidgetCardPaddingLeading)
    ) {
        Text(
            text = Formats.hourClockLabel(
                strip.hour.time, android.text.format.DateFormat.is24HourFormat(context), locale
            ),
            style = secondaryStyle(palette, StripHourSp.sp),
            maxLines = 1,
            modifier = GlanceModifier.defaultWeight()
        )
        Image(
            provider = ImageProvider(
                ChiaroIcons.conditionRes(
                    strip.hour.condition.wmoCode, strip.night, palette.darkGround
                )
            ),
            contentDescription = null,
            modifier = GlanceModifier.size(HourListIconSize)
        )
        Text(
            text = Formats.temperature(strip.hour.tempC, model.settings.units.temperature, locale),
            style = TextStyle(
                color = palette.primary,
                fontSize = StripTempSp.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.End
            ),
            maxLines = 1,
            modifier = GlanceModifier.width(HourListTempWidth)
        )
    }
}

@Composable
private fun HeroIcon(
    content: TodayUiState.Content,
    model: WidgetModel,
    palette: WidgetPalette,
    size: androidx.compose.ui.unit.Dp
) {
    val current = content.report.current
    Image(
        provider = ImageProvider(
            ChiaroIcons.conditionRes(
                current.condition.wmoCode, content.night, palette.darkGround
            )
        ),
        contentDescription = null, // the temperature and the sentence say it in words
        modifier = GlanceModifier.size(size)
    )
}

/**
 * The hero number. **Bold since 20 set 2026** (committente, with the two cards side by
 * side on the home screen): it was Medium, which is the weight every fact on these cards
 * is set in, and beside the text widget's Bold hero it read as one more fact rather than
 * as the thing the card is for. The rule is now the household's and not that one card's:
 * on the three cards where the temperature IS the hero it is Bold, and the weight sorts
 * it from the sentence and the place under it the way size and ink already did.
 *
 * One line, always — a temperature that wrapped would have stopped being a number. Its
 * degree is a ring of its own since 8 dic 2026 ([HeroFigure]).
 */
@Composable
private fun Temperature(
    content: TodayUiState.Content,
    model: WidgetModel,
    palette: WidgetPalette,
    sizeSp: Float = TemperatureSp,
    modifier: GlanceModifier = GlanceModifier
) {
    HeroFigure(
        text = Formats.temperature(
            content.report.current.tempC, model.settings.units.temperature, glanceLocale()
        ),
        sizeSp = sizeSp,
        palette = palette,
        modifier = modifier
    )
}

/** The stale marker (VISION §5.9): with old data the widget says how old, under the
 * place. In a column of [width], the one-row forms' beside the drawing, it says it in the
 * longest form the column holds ([markerTextFitting]): two cells leave it 74 dp, where
 * «Aggiornato 8 ore fa» would be cut on the hours, the one thing the line is there for. */
@Composable
private fun StaleLine(content: TodayUiState.Content, palette: WidgetPalette, width: Dp? = null) {
    if (!content.marked) return
    val context = LocalContext.current
    val now = Instant.now(LocalClock.current)
    Text(
        text = if (width == null) markerText(context, content, now) else markerTextFitting(context, content, now, width),
        style = TextStyle(color = palette.stale, fontSize = StaleSp.sp),
        maxLines = 1
    )
}

/**
 * What the sentence slot says: the day's headline when there is one — the same
 * [HeadlineText] Today opens with, in its brief register, so the widget and the screen
 * never tell two stories about the same afternoon — and the sky's present state when
 * there is nothing to warn about. The fallback is not a filler: «Poco nuvoloso» is a
 * true thing about the sky right now, which is what this card is for, and a slot that
 * went blank on every quiet day would read as a card that failed to load. Shared with
 * the Today widget, which prints the same slot for the same reason.
 *
 * A quiet morning that still changes (committente, 9 dic 2026) says its turn after that same
 * word, which the hero prints on a line of its own and this card has nowhere else: «Velato,
 * nuvoloso in serata» ([Headline.Calm.sayingNow]). Until then the turn took the word's place,
 * and «In parole», with no icon, said nothing of the sky right now. A quiet evening or morning
 * of ground frost says the frost the same way (10 dic 2026): «Sereno, brina stanotte».
 */
internal fun sentence(
    context: Context,
    content: TodayUiState.Content,
    units: UnitSettings,
    pairShowsNight: Boolean = false,
    numbers: Boolean = true
): String {
    val now = content.report.current.condition.wmoCode
    val headline = (content.headline as? Headline.Calm)?.sayingNow(now) ?: content.headline
    // The night's low the card's own pair prints (13 dic 2026): «Gelo stanotte» over «↓−1° ↑8°»,
    // as the hero says it over «Stanotte −1° · domani 8°», and not the number twice.
    val repeats = pairShowsNight && headline is Headline.Frost && headline.tonight &&
        !headline.tomorrowMorning && headline.lowShown
    return brief(context, headline, units, numbers && !repeats)
        ?: context.getString(WeatherText.condition(now))
}

/**
 * The card's sentence and its plan, settled together (13 dic 2026): the sentence with its
 * numbers, each with its noun, and without the night's low when the card's evening pair prints
 * it ([pairShowsNight], asked of [plan] through [pairShown]); when the plan would cut it, the
 * same sentence without its numbers («Gelo stanotte», «Domani caldo»), which loses the number
 * and keeps what it is about. [needs] counts the lines a text takes at the card's measure.
 */
internal fun <P> cardSentence(
    context: Context,
    content: TodayUiState.Content,
    units: UnitSettings,
    nightPairAsked: Boolean,
    needs: (String) -> Int,
    plan: (String) -> P,
    lines: (P) -> Int,
    pairShown: (P) -> Boolean
): Pair<String, P> {
    var text = sentence(context, content, units, pairShowsNight = nightPairAsked)
    var settled = plan(text)
    if (nightPairAsked && !pairShown(settled)) {
        text = sentence(context, content, units)
        settled = plan(text)
    }
    val given = lines(settled)
    if (given in 1 until needs(text)) {
        val bare = sentence(context, content, units, pairShowsNight = nightPairAsked && pairShown(settled), numbers = false)
        if (bare != text) {
            text = bare
            settled = plan(text)
        }
    }
    return text to settled
}

/** The sentence for a card whose lines do not depend on it: with its numbers, or without them
 * where they would be cut at [lines] lines of [width] ([cardSentence]'s rule). */
internal fun cardSentence(
    context: Context,
    content: TodayUiState.Content,
    units: UnitSettings,
    pairShowsNight: Boolean,
    sizeSp: Float,
    width: Dp,
    lines: Int
): String {
    val text = sentence(context, content, units, pairShowsNight)
    if (lines <= 0 || widgetTextLines(context, text, sizeSp, medium = true, width) <= lines) return text
    return sentence(context, content, units, pairShowsNight, numbers = false)
}

/** The day's headline in its brief register, null on a quiet day: [sentence] without its
 * fallback, for a card that already prints the sky's word elsewhere and would say it twice
 * (the window's weather line, «20° · Velato»): a quiet morning's turn, or a ground frost,
 * without the word too. */
internal fun headline(context: Context, content: TodayUiState.Content, units: UnitSettings): String? =
    brief(context, content.headline, units)

private fun brief(context: Context, headline: Headline?, units: UnitSettings, numbers: Boolean = true): String? {
    val timeFmt = Formats.timeFormatter(
        android.text.format.DateFormat.is24HourFormat(context), Locale.getDefault()
    )
    return HeadlineText.of(context, headline, timeFmt, units, brief = true, numbers = numbers)
}

/** The sentence's dress on every form: 16 sp Medium in the strong ink — the second
 * thing read after the number, and the same sentence on both widgets that print it,
 * so it wears the same clothes there and here. */
internal fun sentenceStyle(palette: WidgetPalette, align: TextAlign): TextStyle = TextStyle(
    color = palette.primary,
    fontSize = SentenceSp.sp,
    fontWeight = FontWeight.Medium,
    textAlign = align
)

/** Read off a Context rather than a composition local for the reason [isNight] is:
 * there is no `LocalConfiguration` on the launcher's side of the fence. */
internal fun fontScale(context: Context): Float = context.resources.configuration.fontScale

/**
 * The whole card for [model] at the launcher's [LocalSize], split off the receiver's
 * `provideGlance` (23 set 2026) so the configuration screen's preview and the render tests
 * draw the SAME composition the launcher does rather than a lookalike.
 */
@Composable
internal fun NowWidgetContent(model: WidgetModel, schemes: WidgetSchemes, skyBitmap: Bitmap?) {
    val context = LocalContext.current
    val content = model.content
    val size = LocalSize.current
    // From three cells by two rows the card is the hours' card (13 ott 2026, when «Le
    // prossime ore» joined this one and left the picker): the same hero row, and under it
    // the next hours and, taller, the next days. The tall form this card drew there had a
    // glyph in one corner, three lines in the other and the middle empty.
    if (nowShowsHours(size)) {
        TodayWidgetContent(model, schemes, skyBitmap)
        return
    }
    val layout = if (content == null) null else nowLayout(size)
    // Each edge is inset for what sits against it — a glyph brings a margin of
    // its own, words bring none (the numbers are in [WidgetCardPaddingLeading]).
    // One-row forms: the text card's insets, the leading one lent to the glyph — 4 dp,
    // with a row that draws none paying the 10 back ([NowGlyphEdgeGive]) — and nothing
    // above and below: the row reckons its own margins from the card's edges
    // ([nowRowBlock]), and the far edge's budget still spends the snug 6 at each edge,
    // which the card lends back as headroom so a font that boxes taller than the
    // estimate grows into air instead of losing its last line
    // ([textCardPaddingVertical]'s reason, and its arithmetic). The tall form: the
    // glyph sits in the top trailing corner, so those two edges take the glyph's
    // numbers and the other two the words'. An empty state has no glyph, only words,
    // and words get the words' inset on every side.
    val oneRow = layout == NowLayout.NARROW || layout == NowLayout.WIDE
    val paddingStart = if (oneRow) WidgetCardPaddingLeading else WidgetCardPadding
    val paddingEnd =
        if (layout == NowLayout.TALL) WidgetCardPaddingLeading else WidgetCardPaddingTrailing
    val paddingTop = when {
        oneRow -> 0.dp
        layout != null -> WidgetCardPaddingSnug
        else -> WidgetCardPadding
    }
    val paddingBottom = if (oneRow) 0.dp else WidgetCardPadding
    WidgetCard(
        model, schemes, skyBitmap,
        contentPaddingStart = paddingStart,
        contentPaddingEnd = paddingEnd,
        contentPaddingTop = paddingTop,
        contentPaddingBottom = paddingBottom
    ) { palette ->
        val sentenceOn = model.look.showSentence
        val level = model.warning?.maxLevel
        val stale = content?.marked == true
        val scale = fontScale(context)
        when {
            content == null && model.city == null -> NoPlaceContent(palette)
            content == null -> NoDataContent(palette)
            layout == NowLayout.TALL -> {
                // A narrow card taller than the reference two-by-two (widget review,
                // 13 ott 2026): the two-by-two's own hero at its own height, and under it
                // the next hours, one per line. It used to be that hero stretched, a glyph
                // in one corner and the words in the other with half the card empty.
                val rows = nowTallHourRows(size, scale, content.strip.size)
                val hero = if (rows > 0) DpSize(size.width, NowTallHeroCard) else size
                val heroContent: @Composable () -> Unit = {
                    TallContent(
                        content, model, palette, hero,
                        withSentence = sentenceOn,
                        // A tall card always HAS a sentence slot, so orange and red take
                        // it whenever the reader turned the sentence off; a line of its
                        // own is the budget's answer, not the form's.
                        warning = warningSlot(
                            level = level,
                            enabled = model.look.showWarning,
                            headlineShown = sentenceOn,
                            sentenceSlot = true,
                            ownRow = nowTallHasWarningRow(hero, scale, stale, sentenceOn),
                            headlineIsWarning = content.headline is Headline.Official
                        )
                    )
                }
                if (rows == 0) {
                    heroContent()
                } else {
                    // Ten children at most: the hero, the gap and eight hours.
                    Column(modifier = GlanceModifier.fillMaxSize()) {
                        Box(
                            modifier = GlanceModifier
                                .fillMaxWidth()
                                .height(NowTallHeroCard - WidgetCardPaddingSnug - WidgetCardPadding)
                        ) { heroContent() }
                        Spacer(modifier = GlanceModifier.height(HourListGap))
                        content.strip.take(rows).forEach { HourListRow(it, model, palette) }
                    }
                }
            }
            // The narrow form has no far edge, so it has nowhere to put a sentence or a
            // warning either: two or three cells are the glyph, the number and the place,
            // and that is the whole card. The row settles both for itself.
            else -> NowHeroRow(content, model, palette, size)
        }
    }
}
