package com.callbackdev.chiaro.ui.today

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.callbackdev.chiaro.R
import com.callbackdev.chiaro.domain.settings.UnitSettings
import com.callbackdev.chiaro.domain.sky.SkyAlmanac
import com.callbackdev.chiaro.domain.sky.SolarDay
import com.callbackdev.chiaro.ui.components.DaylightRibbon
import com.callbackdev.chiaro.ui.components.SkyBand
import com.callbackdev.chiaro.ui.components.SkyCanvas
import com.callbackdev.chiaro.ui.components.SkySheet
import com.callbackdev.chiaro.ui.format.Formats
import com.callbackdev.chiaro.ui.shell.PageColumns
import com.callbackdev.chiaro.ui.theme.SkyGradient
import com.callbackdev.chiaro.ui.theme.SkyPalette
import com.callbackdev.chiaro.ui.theme.skyInkShadow
import com.callbackdev.chiaro.ui.theme.balanced
import com.callbackdev.chiaro.ui.theme.tabular
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

/**
 * The canvas' height before the status bar's own height is added on top — a FLOOR since
 * 8 set 2026, not a size. Everything on the canvas is measured in sp (the 88sp
 * temperature, a 22sp sentence that runs to two lines in Italian) and the block was
 * measured in dp: at 100% type a two-line sentence left 2dp before the hero climbed into
 * the place row, and at 115% the two overlapped by 30dp. The canvas is now at least this
 * tall and grows with what it holds — see [CanvasHeader]. The place row is pinned over
 * the list rather than scrolling inside the canvas (18 set 2026), and the canvas holds a
 * spacer its height in its place, so this floor still measures the same block.
 *
 * 328 since 15 ott 2026: the figure went from a 68sp line to an 88sp one and the day's range
 * took a line of its own under the word, 20 + 28dp, and the floor (which the skeleton quotes)
 * grew by what the hero did.
 */
internal val CanvasBaseHeight = 328.dp

@Composable
internal fun CanvasHeader(
    content: TodayUiState.Content,
    gradient: SkyGradient,
    units: UnitSettings,
    timeFmt: DateTimeFormatter,
    locale: Locale,
    placeRowHeight: Dp,
    /** Where the hero's number rests, measured for the bar (DESIGN §8.1e); null measures nothing. */
    figure: HeroFigure? = null,
    /** How the paper under the canvas is laid out (§8.12c): the hero stands over its first pane. */
    columns: PageColumns? = null,
    /** A navigation rail over the canvas' start (§8.12c): the sky runs under it, nothing else. */
    railInset: Dp = 0.dp
) {
    // The canvas item's own coordinates, for where the number rests inside it.
    var canvasCoords by remember { mutableStateOf<androidx.compose.ui.layout.LayoutCoordinates?>(null) }
    val current = content.report.current
    // The ribbon dragged through the hours of today (9 nov 2026), ahead and, since 23 nov 2026,
    // gone by: while a finger holds it on an hour the canvas draws that hour's sky, the figure
    // and the word are that hour's, and the line under them says whose they are; let go, and
    // it is now again. The hour is kept by its instant, so a report that arrives mid-drag
    // changes the numbers and not the place; not by its label (23 nov 2026), because the day the
    // clocks go back two hours read 02:00, and the second could not be reached.
    val behind = remember(content.report, content.nowAt) { TodayStateBuilder.hoursBehind(content) }
    val ahead = remember(content.report, content.nowAt) { TodayStateBuilder.hoursAhead(content) }
    val walk = remember(behind, ahead) { behind + ahead }
    var scrubbedAt by remember(content.city) { mutableStateOf<java.time.Instant?>(null) }
    val hour = scrubbedAt?.let { at -> walk.firstOrNull { it.at == at } }
    val sky = if (hour == null) content.sky else remember(content, hour) { TodayStateBuilder.skyOf(content, hour) }
    // The canvas owns the top edge of the screen: its height grows by the status bar
    // so the sky sits behind the clock, over the top scrim that keeps both legible.
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val floor = CanvasBaseHeight + statusTop
    // The page laid over the sky's last few dp (DESIGN §8.1, 23 set 2026). Its lip is
    // inside the floor, not added to it: the skeleton quotes the floor, and the block
    // must still end where the skeleton's does.
    val sheet = SkySheet(surface = MaterialTheme.colorScheme.surface, start = railInset)
    // The scene over the gradient (DESIGN §3.9): the hour's clouds, its light, its stars, what
    // falls in it, moving with the wind while the sky may move — the reader's «Animated sky»
    // (its own switch since 10 nov 2026), the system's animations, battery saver and a page
    // at rest all have to agree.
    val palette = com.callbackdev.chiaro.ui.theme.ChiaroTheme.sky
    // The gradient of the sky drawn: the page's own for now, the scrubbed hour's for that hour.
    val shownGradient = if (hour == null) gradient else remember(sky, palette) {
        palette.gradient(sky.sunAltitudeDeg, sky.cloudPct, sky.precipPct, sky.moonIllumination, sky.moonAltitudeDeg, sky.lightPct)
    }
    val scene = remember(sky, shownGradient, palette) {
        com.callbackdev.chiaro.ui.components.skyScene(
            palette = palette,
            gradient = shownGradient,
            sunAltitudeDeg = sky.sunAltitudeDeg,
            sunAzimuthDeg = sky.sunAzimuthDeg,
            moonAltitudeDeg = sky.moonAltitudeDeg,
            moonAzimuthDeg = sky.moonAzimuthDeg,
            moonIllumination = sky.moonIllumination,
            moonLimbAngleDeg = sky.moonLimbAngleDeg,
            southern = sky.facingNorth,
            cloudPct = sky.cloudPct,
            layers = sky.layers,
            precipPct = sky.precipPct,
            fall = sky.fall,
            fallMmPerHour = sky.fallMmPerHour,
            windKph = sky.windKph,
            windFromDeg = sky.windFromDeg,
            starMarks = sky.stars,
            galactic = sky.galactic,
            fog = sky.fog,
            thunder = sky.thunder,
            radiant = sky.radiant,
            moonNorthAngleDeg = sky.moonNorthAngleDeg
        )
    }
    val context = LocalContext.current
    val saving = remember(context) { com.callbackdev.chiaro.data.PowerSaveState.of(context) }
    val moving = com.callbackdev.chiaro.ui.components.LocalAnimatedSky.current &&
        !com.callbackdev.chiaro.ui.theme.reducedMotion() &&
        !com.callbackdev.chiaro.ui.components.LocalMotionPaused.current &&
        !saving.isOn()
    // The band of sky the sun and the moon stand in, as the column lays it out, reported to
    // the shader that draws them there (§8.1c, 19 ott 2026).
    var band by remember { mutableStateOf<SkyBand?>(null) }
    val density = LocalDensity.current
    // From one sky to the next without a cut (9 nov 2026, `SkyTransition`): the turn of an
    // hour, a refresh, the ribbon dragged.
    val transition = com.callbackdev.chiaro.ui.components.rememberSkyTransition(shownGradient, scene, moving)
    SkyCanvas(
        gradient = shownGradient,
        minHeight = floor,
        sheet = sheet,
        scene = scene,
        moving = moving,
        band = band,
        transition = transition,
        modifier = Modifier.onGloballyPositioned { canvasCoords = it }
    ) {
        // One column with the place row's seat at the top and the hero at the bottom,
        // rather than two children aligned to opposite edges of a fixed box:
        // `SpaceBetween` on a floor keeps them apart when there is room and stacks them
        // when there is not, and a fixed box let them overlap instead.
        //
        // The seat and not the row: the row is pinned over the list now, and the sky is
        // still the thing it stands on. A spacer as tall as the real bar keeps the
        // geometry the row used to make for itself — the hero lands where it always did,
        // and it cannot climb under a bar it no longer belongs to.
        //
        // Between the two, since 23 set 2026, the sun and the moon, in a band of sky the
        // layout keeps for them ([SkyColumn]): the discs can never stand behind the place
        // row or the hero, and the band is never so thin that there is no room for one.
        // The shader draws them (19 ott 2026); the band's only child tells it where the
        // band is, in the canvas' own coordinates.
        Box(Modifier.padding(start = railInset)) {
        SkyColumn(seat = placeRowHeight, floor = floor - sheet.lip) {
            Spacer(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 4.dp)
                    .onGloballyPositioned { slot ->
                        val canvas = canvasCoords ?: return@onGloballyPositioned
                        if (!canvas.isAttached || !slot.isAttached) return@onGloballyPositioned
                        val top = canvas.localPositionOf(slot, Offset.Zero).y
                        val next = with(density) { SkyBand(top = top.toDp(), height = slot.size.height.toDp()) }
                        if (next != band) band = next
                    }
            )
            // Three groups, set apart by the air between them rather than by one even step
            // (review of Today, 15 ott 2026): the NOW — the number, the sky's word, what it
            // feels like and whether it is an estimate — packed tight under the figure; the
            // DAY's sentence a step below it; the ribbon with its clock times closing the
            // canvas. With 6dp between every line the word and the sentence read as one
            // paragraph of three lines.
            //
            // Every line is [SkyPalette.Ink] at full strength (DESIGN §3.6): the secondary
            // ones are told apart by their size, never by a thinner white.
            // Over the first pane on a wide page (§8.12c), so the number, its word and the
            // day's sentence keep a line a reader can take in one look, and stand where the
            // paper's first column does.
            val heroStart = (columns?.start ?: railInset) - railInset
            val heroWidth = columns?.takeIf { it.twoPanes }?.pane ?: Dp.Infinity
            Column(
                modifier = Modifier
                    .padding(start = heroStart)
                    .widthIn(max = heroWidth)
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Whole degrees (committente, 24 set 2026), like every other temperature
                // in the app. The tenths were the model's resolution, not its accuracy: a
                // 2 m temperature from a forecast model is good to a degree or two, and
                // since the same day the hero may be an estimate interpolated between two
                // hours — «20,8°» claimed a precision nobody had.
                //
                // With a [figure] the number also tells the page where it rests, so the bar
                // knows when it has gone under it (DESIGN §8.1e).
                // Every line wears the canvas' halo (DESIGN §3.6, step 7 of the sky review,
                // 19 ott 2026): the figure sat at 2.3:1 on a clear noon, and the deck now
                // draws white cloud tops under white glyphs.
                val halo = skyInkShadow()
                // An hour gone by is the models' estimate of it, not a measurement (23 nov 2026):
                // «Stima delle 9:00» where an hour ahead says «Previsione delle 18:00».
                val forecastAt = hour?.let {
                    val whose = if (it.at.isBefore(content.nowAt)) R.string.hero_estimate_at else R.string.hero_forecast_at
                    stringResource(whose, it.time.format(timeFmt))
                }
                Text(
                    text = Formats.temperature(hour?.tempC ?: current.tempC, units.temperature, locale),
                    style = heroStyle().copy(shadow = halo),
                    color = SkyPalette.Ink,
                    modifier = if (figure == null) {
                        Modifier
                    } else {
                        Modifier.onGloballyPositioned { number ->
                            val item = canvasCoords ?: return@onGloballyPositioned
                            if (!item.isAttached || !number.isAttached) return@onGloballyPositioned
                            figure.rest = item.localPositionOf(number, Offset.Zero)
                            figure.size = number.size
                        }
                    }
                )
                // The condition is `titleLarge` since the review of 23 set 2026: from the
                // hero straight down to 16sp was a cliff, and the word that says what the sky
                // is doing is the second thing a reader wants. No space over it: the figure's
                // own line already leaves air under its digits.
                //
                // What the air feels like stands beside it since 14 dic 2026 ([ConditionLine]):
                // it is the now's, like the word, and at the end of the day's figures it read as
                // theirs («Stanotte −1° · domani 8° · percepiti −1°», tomorrow's?). Only when it
                // says something (§1.2): "21°, feels like 21°" is a number with nothing to do about
                // it, and a degree apart is where a body starts to notice.
                ConditionLine(
                    word = stringResource(WeatherText.condition(hour?.condition?.wmoCode ?: current.condition.wmoCode)),
                    feels = if (kotlin.math.abs(current.feelsLikeC - current.tempC) >= FeelsLikeMinDeltaC) {
                        stringResource(R.string.feels_like, Formats.temperature(current.feelsLikeC, units.temperature, locale))
                    } else {
                        null
                    },
                    nowWord = stringResource(WeatherText.condition(current.condition.wmoCode)),
                    scrubbing = hour != null,
                    halo = halo,
                    locale = locale
                )
                // The day's range under the word (15 ott 2026), the number a reader looks for
                // right after the one above: it was only in the week's first row, two screens
                // down.
                //
                // From sunset to midnight it says the night and tomorrow in the day's place
                // (committente, 7 dic 2026, [Tonight]): by then the high is over and the low was
                // often the morning's, so the line spoke of what had passed.
                val day = content.week.firstOrNull { it.forecast.date == content.now.toLocalDate() }?.forecast
                val tonight = content.tonight
                val figures = listOfNotNull(
                    if (tonight != null) {
                        stringResource(
                            R.string.hero_tonight_tomorrow,
                            Formats.temperature(tonight.lowC, units.temperature, locale),
                            Formats.temperature(tonight.tomorrowHighC, units.temperature, locale)
                        )
                    } else {
                        day?.let {
                            stringResource(
                                R.string.hero_high_low,
                                Formats.temperature(it.highC, units.temperature, locale),
                                Formats.temperature(it.lowC, units.temperature, locale)
                            )
                        }
                    }
                )
                // Under a scrubbed hour the line says whose the figure is, in the day's place: a
                // forecast for an hour, never mistaken for the air outside (§1.1), and one line
                // for one line, so nothing on the canvas moves when the finger lands.
                if (forecastAt != null || figures.isNotEmpty()) {
                    Text(
                        text = forecastAt ?: figures.joinToString(" · "),
                        style = MaterialTheme.typography.bodyLarge.tabular().copy(shadow = halo),
                        color = SkyPalette.Ink,
                        modifier = Modifier.padding(top = HeroLineGap)
                    )
                }
                // A now rebuilt from the forecast says so under its own numbers
                // (DESIGN §1.1, 24 set 2026): the chip above says how old the data is,
                // this says what the hero did about it. Under a dragged hour it is about numbers no
                // longer on the canvas (23 nov 2026: «Stima delle 09:00» over «Stima dalla
                // previsione»), so it steps aside, keeping its line: nothing moves when the
                // finger lands, and a screen reader does not read it either.
                if (current.estimated) {
                    Text(
                        text = stringResource(R.string.estimate_hero),
                        style = MaterialTheme.typography.bodyMedium.copy(shadow = halo),
                        color = SkyPalette.Ink,
                        modifier = Modifier
                            .padding(top = HeroLineGap)
                            .then(
                                if (hour == null) {
                                    Modifier
                                } else {
                                    Modifier
                                        .alpha(0f)
                                        .clearAndSetSemantics { }
                                }
                            )
                    )
                }
                // The sentence before the ribbon (review of 12 ott 2026): it is the second
                // thing the hero says, under the word for the sky, and the ribbon with its two
                // clock times closes the canvas as its floor line.
                //
                // Prose at `bodyLarge` since the review of 15 ott 2026. At `titleLarge` it
                // wore the sky's word's own size and weight, so two lines about the day
                // outweighed the one word about now; set as a sentence it reads as one, and
                // the order the eye takes is the order of the screen — the number, the word,
                // the day.
                // The day's high is two lines up, so the peak is its hour alone (24 dic 2026):
                // «Massima 10° · minima 5°» over «massima 10° verso le 14:00» said one figure twice.
                headlineText(content.headline, timeFmt, units, highShown = tonight == null && day != null)?.let { sentence ->
                    Text(
                        text = sentence,
                        // Balanced: on two lines it broke before the hour and left «14:00» alone.
                        style = MaterialTheme.typography.bodyLarge.copy(shadow = halo).balanced(),
                        color = SkyPalette.Ink,
                        modifier = Modifier.padding(top = HeroGroupGap)
                    )
                }
                // The ribbon is a handle on the day (9 nov 2026). Its disc looked like a slider's
                // and was not one; now a finger dragged along it walks today's full hours, those
                // ahead and (23 nov 2026) those gone by, one at a time with a tick under the
                // finger, and the sky above is the one the models give the hour it rests on. The
                // reach is the ribbon, its times and the air over it, 54dp, so the finger does
                // not have to find an 8dp band. For a reader who cannot drag, the same hours are
                // two actions on the ribbon, and the hour stays until they walk back to now.
                val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
                val hoursNow = androidx.compose.runtime.rememberUpdatedState(walk)
                val behindNow = androidx.compose.runtime.rememberUpdatedState(behind)
                val aheadNow = androidx.compose.runtime.rememberUpdatedState(ahead)
                val nowAt = androidx.compose.runtime.rememberUpdatedState(content.sky.nowFraction)
                val scrubTo: (java.time.Instant?) -> Unit = { next ->
                    if (next != scrubbedAt) {
                        scrubbedAt = next
                        haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                    }
                }
                val nextLabel = stringResource(R.string.ribbon_action_next)
                val previousLabel = stringResource(R.string.ribbon_action_previous)
                // Whether the step moved, which is what the action answers: an action that does
                // nothing is not offered (below), and one that finds nothing says so.
                val step: (Int) -> Boolean = { by ->
                    val from = scrubbedAt
                    val next = ribbonStep(behindNow.value.map { it.at }, aheadNow.value.map { it.at }, from, by)
                    scrubTo(next)
                    next != from
                }
                Column(
                    modifier = Modifier
                        .pointerInput(Unit) {
                            detectHorizontalDragGestures(
                                onDragStart = { at ->
                                    scrubTo(scrubTarget(hoursNow.value, nowAt.value, at.x / size.width)?.at)
                                },
                                onDragEnd = {
                                    scrubbedAt = null
                                },
                                onDragCancel = {
                                    scrubbedAt = null
                                },
                                onHorizontalDrag = { change, _ ->
                                    change.consume()
                                    scrubTo(scrubTarget(hoursNow.value, nowAt.value, change.position.x / size.width)?.at)
                                }
                            )
                        }
                        .padding(top = HeroRibbonGap)
                ) {
                DaylightRibbon(
                    phases = sky.phases,
                    nowFraction = content.sky.nowFraction,
                    description = ribbonDescription(content, timeFmt),
                    // Today wears its sky (DESIGN §4, 12 ott 2026): what is left of it the
                    // forecast's, and since 23 nov 2026 what is already spent the models'
                    // estimate, dimmed as before.
                    hours = sky.hours,
                    // From the first hour it was given (the place's midnight, since 23 nov 2026
                    // the hours so far are in it), never later than now.
                    skyFrom = (sky.hours.firstOrNull()?.at ?: 1f).coerceAtMost(content.sky.nowFraction),
                    marker = hour?.let { DaylightPhases.fraction(it.time) },
                    modifier = Modifier.semantics {
                        // Only the moves there are (23 nov 2026): at 23:30 nothing is ahead, just
                        // after midnight nothing is behind, and an action that does nothing
                        // would still be read out as one.
                        val behindAt = behind.map { it.at }
                        val aheadAt = ahead.map { it.at }
                        val actions = listOfNotNull(
                            androidx.compose.ui.semantics.CustomAccessibilityAction(nextLabel) { step(1) }
                                .takeIf { ribbonStep(behindAt, aheadAt, scrubbedAt, 1) != scrubbedAt },
                            androidx.compose.ui.semantics.CustomAccessibilityAction(previousLabel) { step(-1) }
                                .takeIf { ribbonStep(behindAt, aheadAt, scrubbedAt, -1) != scrubbedAt }
                        )
                        if (actions.isNotEmpty()) {
                            customActions = actions
                        }
                        forecastAt?.let { stateDescription = it }
                    }
                )
                ribbonTimes(content, timeFmt).takeIf { it.isNotEmpty() }?.let { times ->
                    RibbonTimes(
                        times = times,
                        color = SkyPalette.Ink,
                        shadow = halo,
                        modifier = Modifier.padding(top = HeroLineGap)
                    )
                }
                }
            }
        }
        }
    }
}

/**
 * The canvas' column (23 set 2026): the place row's seat, the band of sky the sun and the
 * moon are drawn in, and the hero, top to bottom. It was a `Column` with `SpaceBetween`,
 * which left the sky whatever the floor had over — 14dp on a page with the place's own
 * hour, which is no room for a sun. Now the band is **at least [BodiesBand]**, more when
 * the floor leaves more, and the canvas grows by what that costs: the sky is the hero of
 * this screen, and a hero with no sky in it is a temperature on a gradient.
 *
 * Children: the band's content, then the hero.
 */
@Composable
internal fun SkyColumn(seat: Dp, floor: Dp, content: @Composable () -> Unit) {
    androidx.compose.ui.layout.Layout(content = content) { measurables, constraints ->
        val width = constraints.maxWidth
        // Up to the full width and not exactly it: the hero fills it itself, and a wide page
        // narrows it to its first pane (§8.12c).
        val hero = measurables[1].measure(androidx.compose.ui.unit.Constraints(maxWidth = width))
        val seatPx = seat.roundToPx()
        val band = maxOf(BodiesBand.roundToPx(), floor.roundToPx() - seatPx - hero.height)
        val bodies = measurables[0].measure(androidx.compose.ui.unit.Constraints.fixed(width, band))
        layout(width, seatPx + band + hero.height) {
            bodies.place(0, seatPx)
            hero.place(0, seatPx + band)
        }
    }
}

/**
 * The hour the ribbon rests on at [fraction] of its width (pure, `RibbonScrubTest`): the
 * nearest of now ([nowFraction]) and the [hours] it walks, each at its own place in the day;
 * null is now. Since 23 nov 2026 the hours are today's on both sides of now: a finger in the
 * part of the day already spent rests on the hour gone by under it.
 */
internal fun scrubTarget(
    hours: List<com.callbackdev.chiaro.domain.model.HourlyForecast>,
    nowFraction: Float,
    fraction: Float
): com.callbackdev.chiaro.domain.model.HourlyForecast? {
    val nearest = hours.minByOrNull { kotlin.math.abs(DaylightPhases.fraction(it.time) - fraction) } ?: return null
    val toHour = kotlin.math.abs(DaylightPhases.fraction(nearest.time) - fraction)
    return if (kotlin.math.abs(nowFraction - fraction) <= toHour) null else nearest
}

/**
 * Where the ribbon's two actions go from [at] (null is now), [by] hours on (23 nov 2026, pure,
 * `RibbonScrubTest`): through the hours [behind], now and the hours [ahead], in that order,
 * stopping at either end, where it answers [at] itself. An hour no longer on the ribbon (a
 * report that moved under it) counts as now. The hours are their instants on the page, so
 * the day's two 02:00 are two stops.
 */
internal fun <T> ribbonStep(behind: List<T>, ahead: List<T>, at: T?, by: Int): T? {
    val stops: List<T?> = behind + listOf(null) + ahead
    val here = stops.indexOf(at).takeIf { it >= 0 } ?: behind.size
    return stops[(here + by).coerceIn(0, stops.lastIndex)]
}

/** The least sky the canvas keeps between the place row and the hero: a 22dp disc and
 * room for it to climb. */
internal val BodiesBand = 56.dp

/** Between two lines of one group on the canvas: the estimate's note under the word, the
 * clock times under the ribbon. */
internal val HeroLineGap = 4.dp

/** Between the now and the day's sentence: a step, so the two read as two things.
 *
 * 8dp since 17 ott 2026, with [HeroRibbonGap] taking the 4dp: at 12 and 16 the sentence
 * stood 25dp of air under the day's figures and 26dp over the ribbon (measured on a
 * phone), because a line of text carries its leading on both sides and the ribbon none,
 * so it belonged to neither. Now it is 21 under the figures, a step over the 17 between
 * the word and the figures, and 30 over the ribbon, and the canvas keeps its height. */
internal val HeroGroupGap = 8.dp

/** Over the ribbon: the canvas' floor line stands clear of the prose above it, by more
 * air than any step inside the prose (see [HeroGroupGap]). */
internal val HeroRibbonGap = 20.dp

/**
 * The hero's style at the reader's type scale (15 ott 2026): the figure grows with the reader's
 * type up to [HeroScaleCeiling] and no further. At 88sp a 200% scale would set «−12°» some 400dp
 * wide on a 360dp phone; the figure is already the largest thing on the screen, and what a
 * larger type is for — the words — still grows in full beside it.
 */
@Composable
internal fun heroStyle(): TextStyle =
    heroScaled(com.callbackdev.chiaro.ui.theme.LocalChiaroType.current.heroTemperature)

/** [base] at the reader's type scale up to [HeroScaleCeiling]: the hero's figure, and the
 * Sky's verdict, which stands where the figure does. */
@Composable
internal fun heroScaled(base: TextStyle): TextStyle {
    val scale = LocalDensity.current.fontScale
    val capped = heroFontScale(scale)
    if (capped == scale) return base
    return base.copy(
        fontSize = (base.fontSize.value * capped / scale).sp,
        lineHeight = (base.lineHeight.value * capped / scale).sp
    )
}

/** The scale the hero figure actually grows by: the reader's, up to [HeroScaleCeiling]. */
internal fun heroFontScale(fontScale: Float): Float = fontScale.coerceAtMost(HeroScaleCeiling)

internal const val HeroScaleCeiling = 1.3f

/** Below this the feels-like is not drawn: the air feels like what it is. */
internal const val FeelsLikeMinDeltaC = 1.0

/**
 * The sky's word and, beside it, what the air feels like (14 dic 2026, the committente: «il
 * valore percepito messo lì in fondo alla riga potrebbe essere frainteso»): «Sereno · percepiti
 * −1°». Both are the now's, so they share its line, the feels-like a step down at the day's
 * figures' `bodyLarge`, tabular, on the word's baseline, after the same « · » the figures use.
 * Until that day it closed the day's figures, and «Stanotte −1° · domani 8° · percepiti −1°»
 * read as tomorrow's.
 *
 * **When the two do not fit one line it takes a line of its own** under the word, «Percepiti
 * −1°», never a break inside it: the choice is measured ([feelsBesideWord]) on the now's own
 * word, so it does not change when a finger walks the ribbon. Under a dragged hour the word is
 * that hour's and the feels-like, the now's, steps aside keeping its place, as the estimate's
 * note does: nothing on the canvas moves when the finger lands. A screen reader hears «Sereno,
 * percepiti −1°».
 */
@Composable
internal fun ConditionLine(
    word: String,
    feels: String?,
    nowWord: String,
    scrubbing: Boolean,
    halo: androidx.compose.ui.graphics.Shadow?,
    locale: Locale
) {
    val wordStyle = MaterialTheme.typography.titleLarge.copy(shadow = halo)
    val feelsStyle = MaterialTheme.typography.bodyLarge.tabular().copy(shadow = halo)
    if (feels == null) {
        Text(text = word, style = wordStyle, color = SkyPalette.Ink)
        return
    }
    val tail = FeelsSeparator + feels.replaceFirstChar { it.lowercase(locale) }
    val measurer = androidx.compose.ui.text.rememberTextMeasurer()
    androidx.compose.foundation.layout.BoxWithConstraints {
        val beside = feelsBesideWord(measurer, nowWord, wordStyle, tail, feelsStyle, constraints.maxWidth)
        val hide = if (scrubbing) Modifier.alpha(0f).clearAndSetSemantics { } else Modifier
        if (beside) {
            Row(
                modifier = Modifier.clearAndSetSemantics {
                    contentDescription = if (scrubbing) word else "$word, ${tail.removePrefix(FeelsSeparator)}"
                }
            ) {
                Text(text = word, style = wordStyle, color = SkyPalette.Ink, modifier = Modifier.alignByBaseline())
                if (!scrubbing) {
                    Text(
                        text = tail, style = feelsStyle, color = SkyPalette.Ink, maxLines = 1,
                        modifier = Modifier.alignByBaseline()
                    )
                }
            }
        } else {
            Column {
                Text(text = word, style = wordStyle, color = SkyPalette.Ink)
                Text(text = feels, style = feelsStyle, color = SkyPalette.Ink, maxLines = 1, modifier = hide)
            }
        }
    }
}

/** Whether «word · percepiti −1°» holds one line of [maxWidth] px, each half in its own style. */
internal fun feelsBesideWord(
    measurer: androidx.compose.ui.text.TextMeasurer,
    word: String,
    wordStyle: TextStyle,
    tail: String,
    tailStyle: TextStyle,
    maxWidth: Int
): Boolean =
    measurer.measure(word, wordStyle, maxLines = 1, softWrap = false).size.width +
        measurer.measure(tail, tailStyle, maxLines = 1, softWrap = false).size.width <= maxWidth

/** Between the word and its feels-like: the separator the day's figures use. */
private const val FeelsSeparator = " · "

/** The sentence, or nothing: [HeadlineText]'s mapping, shared with the Today widget. */
@Composable
internal fun headlineText(
    headline: Headline?,
    timeFmt: DateTimeFormatter,
    units: UnitSettings,
    highShown: Boolean = false
): String? = HeadlineText.of(LocalContext.current, headline, timeFmt, units, highShown = highShown)

@Composable
internal fun ribbonDescription(
    content: TodayUiState.Content,
    timeFmt: DateTimeFormatter
): String {
    val astro = content.report.astronomical
    return when {
        astro.sunrise != null && astro.sunset != null -> stringResource(
            R.string.ribbon_desc, astro.sunrise!!.format(timeFmt), astro.sunset!!.format(timeFmt)
        )
        else -> stringResource(
            noSunTimesRes(
                SkyAlmanac.solarDay(content.now.toLocalDate(), content.zone, content.report.location.coordinates)
            )
        )
    }
}

/**
 * What a day without both its times is: one the sun never climbs into, or one it never
 * leaves. Two missing times say neither (both skies miss both), and until 23 dic 2026 they
 * were read as the night, so under the midnight sun TalkBack said the sun does not rise.
 */
@StringRes
internal fun noSunTimesRes(day: SolarDay): Int =
    if (day.sunDownAllDay) R.string.ribbon_desc_all_night else R.string.ribbon_desc_all_day

/**
 * The ribbon's two clock times (review of 12 ott 2026): sunrise and sunset, each under the
 * point of the band where it falls. Until then the band was a strip of colors that could
 * be read only by somebody who already knew it: the blue in the middle is the day, the
 * amber flecks are the sun's ends. The same two times the ribbon's description reads, so
 * TalkBack hears them once, from the ribbon, and the labels are cleared from semantics.
 * A day with no sunrise or no sunset draws neither: one time on its own is half a span.
 */
@Composable
internal fun ribbonTimes(
    content: TodayUiState.Content,
    timeFmt: DateTimeFormatter
): List<Pair<Float, String>> {
    val astro = content.report.astronomical
    val rise = astro.sunrise ?: return emptyList()
    val set = astro.sunset ?: return emptyList()
    fun at(time: java.time.LocalTime) = time.toSecondOfDay() / 86_400f
    return listOf(at(rise) to rise.format(timeFmt), at(set) to set.format(timeFmt))
}

/** Labels placed under the fractions of the width they name, centred there and kept
 * inside the row. */
@Composable
internal fun RibbonTimes(
    times: List<Pair<Float, String>>,
    color: Color,
    modifier: Modifier = Modifier,
    /** The canvas' halo under the labels, when they stand on the sky. */
    shadow: androidx.compose.ui.graphics.Shadow? = null
) {
    androidx.compose.ui.layout.Layout(
        content = {
            times.forEach { (_, text) ->
                Text(text = text, style = MaterialTheme.typography.labelSmall.tabular().copy(shadow = shadow), color = color)
            }
        },
        modifier = modifier
            .fillMaxWidth()
            .clearAndSetSemantics { }
    ) { measurables, constraints ->
        val placeables = measurables.map { it.measure(constraints.copy(minWidth = 0)) }
        val width = constraints.maxWidth
        layout(width, placeables.maxOfOrNull { it.height } ?: 0) {
            placeables.forEachIndexed { i, label ->
                val x = (times[i].first * width - label.width / 2f).roundToInt()
                    .coerceIn(0, (width - label.width).coerceAtLeast(0))
                label.place(x, 0)
            }
        }
    }
}
