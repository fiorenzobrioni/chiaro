package com.callbackdev.chiaro.ui.today

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import com.callbackdev.chiaro.ui.components.SegmentGap
import com.callbackdev.chiaro.ui.components.segmentShape
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.callbackdev.chiaro.R
import com.callbackdev.chiaro.domain.DayAmounts
import com.callbackdev.chiaro.domain.DayPart
import com.callbackdev.chiaro.domain.WmoCode
import com.callbackdev.chiaro.domain.model.DailyForecast
import com.callbackdev.chiaro.domain.model.HourlyForecast
import com.callbackdev.chiaro.domain.settings.UnitSettings
import com.callbackdev.chiaro.ui.components.DayRow
import com.callbackdev.chiaro.ui.components.HourStrip
import com.callbackdev.chiaro.ui.format.Formats
import com.callbackdev.chiaro.ui.icons.ChiaroIcons
import com.callbackdev.chiaro.ui.icons.ConditionGlyph
import com.callbackdev.chiaro.ui.icons.WeatherIconSize
import com.callbackdev.chiaro.ui.theme.ChiaroMotion
import com.callbackdev.chiaro.ui.theme.GroupCorner
import com.callbackdev.chiaro.ui.theme.reducedMotion
import java.util.Locale

/**
 * The week, one lazy item per day (8 set 2026). It was one item holding a column of
 * seven rows, all composed in the frame the section scrolled into
 * view; as seven items the list's prefetcher takes them one row ahead of the scroll. The
 * rhythm is unchanged: the column spaced its rows by 12dp and the list spaces its items
 * by the same 12dp.
 *
 * The scale is the week's own extremes, computed once here and shared by all seven rows
 * so the week has a shape (DESIGN §8.5).
 */
internal fun LazyListScope.weekRows(
    content: TodayUiState.Content,
    units: UnitSettings,
    is24h: Boolean,
    locale: Locale,
    expandedDay: java.time.LocalDate?,
    onToggle: (java.time.LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = WeekShape.of(content, locale)
    itemsIndexed(content.week, key = { _, day -> "week-${day.forecast.date}" }) { index, day ->
        Box(modifier) { WeekRow(content, shape, day, index, units, is24h, locale, expandedDay, onToggle) }
    }
}

/**
 * The same week in a plain column, for the second pane of a wide page (DESIGN §8.12c), where
 * the panes are one item of the list and a nested lazy list is not allowed.
 */
@Composable
internal fun WeekColumn(
    content: TodayUiState.Content,
    units: UnitSettings,
    is24h: Boolean,
    locale: Locale,
    expandedDay: java.time.LocalDate?,
    onToggle: (java.time.LocalDate) -> Unit
) {
    val shape = WeekShape.of(content, locale)
    Column {
        content.week.forEachIndexed { index, day ->
            androidx.compose.runtime.key(day.forecast.date) {
                WeekRow(content, shape, day, index, units, is24h, locale, expandedDay, onToggle)
            }
        }
    }
}

/**
 * What the seven rows share, computed once for the week so the week has a shape (§8.5): the
 * scale is its own extremes, and the lanes are there for every row or for none.
 */
private class WeekShape(
    val scaleLow: Double,
    val scaleHigh: Double,
    val today: java.time.LocalDate,
    /** One lane for the whole week or none: a row that grew by its wet hours would make the
     * week uneven, and a dry week pays nothing for a lane it would leave empty. */
    val wetLane: Boolean,
    /** The same for the chance under the icon, and a gale's mark: a line for all seven rows or for none. */
    val rainLine: Boolean
) {
    companion object {
        fun of(content: TodayUiState.Content, locale: Locale) = WeekShape(
            scaleLow = content.week.minOf { it.forecast.lowC },
            scaleHigh = content.week.maxOf { it.forecast.highC },
            today = content.now.toLocalDate(),
            wetLane = content.week.any { day -> day.sky.any { it.wet && it.at < 1f } },
            rainLine = content.week.any { chanceLabel(it.chancePct, locale) != null || it.galeKph != null }
        )
    }
}

@Composable
private fun WeekRow(
    content: TodayUiState.Content,
    shape: WeekShape,
    day: WeekDay,
    index: Int,
    units: UnitSettings,
    is24h: Boolean,
    locale: Locale,
    expandedDay: java.time.LocalDate?,
    onToggle: (java.time.LocalDate) -> Unit
) {
    val isToday = day.forecast.date == shape.today
    val lead = java.time.temporal.ChronoUnit.DAYS.between(shape.today, day.forecast.date)
    WeekRow(
        day = day,
        index = index,
        count = content.week.size,
        isToday = isToday,
        scaleLowC = shape.scaleLow,
        scaleHighC = shape.scaleHigh,
        units = units,
        is24h = is24h,
        locale = locale,
        expanded = expandedDay == day.forecast.date,
        onToggle = { onToggle(day.forecast.date) },
        nowC = content.report.current.tempC,
        wetLane = shape.wetLane,
        rainLine = shape.rainLine,
        skyFrom = if (isToday) content.sky.nowFraction else 0f,
        elevationM = content.report.location.elevationM,
        // The last three rows say what falls without its part of the day.
        sentenceTimed = lead <= OpenDaySentence.TIMED_UNTIL_LEAD
    )
}

/**
 * One day of the week and, when it is open, its hours.
 *
 * **Every day is a segment of the week's group** (15 ott 2026, DESIGN §8.0). Until then the
 * closed rows stood bare on the paper and only the open one became a card, which made the
 * week the one section of the page with two grammars in it, and the page the one tab whose
 * lists did not look like the Sky's. Now the seven days are the Sky's segments, 2dp apart,
 * the group's outer corners round and the inner ones tight; one lazy item each still, so
 * the seven rows arrive one at a time. **Open, the day grows inside its own
 * segment** and its ground goes one step up (`surfaceContainerHigh`), so which day the facts
 * and the hours belong to is the segment they stand in.
 *
 * On a segment the range bar's empty track is `outlineVariant`: `surfaceContainerHighest`
 * stands 1.11:1 off `surfaceContainer` and the bar had no track (committente, device, 15 ott
 * 2026, when only the open day stood on a card). The ring of today's disc is cut from the
 * segment's ground.
 */
@Composable
private fun WeekRow(
    day: WeekDay,
    index: Int,
    count: Int,
    isToday: Boolean,
    scaleLowC: Double,
    scaleHighC: Double,
    units: UnitSettings,
    is24h: Boolean,
    locale: Locale,
    expanded: Boolean,
    onToggle: () -> Unit,
    nowC: Double? = null,
    wetLane: Boolean = false,
    rainLine: Boolean = false,
    /** Today's row: where now is in the day, so what is spent of it reads as spent. */
    skyFrom: Float = 0f,
    /** The place's height, for the snow line's two questions (14.8); null reads as the sea. */
    elevationM: Double? = null,
    /** Whether its falls say their part of the day: up to the third day. */
    sentenceTimed: Boolean = true
) {
    val f = day.forecast
    val label = if (isToday) stringResource(R.string.week_today) else Formats.dayLabel(f.date, locale)
    val low = Formats.temperature(f.lowC, units.temperature, locale)
    val high = Formats.temperature(f.highC, units.temperature, locale)
    val reduced = reducedMotion()
    val opens = day.hours.isNotEmpty()
    val ground by animateColorAsState(
        targetValue = if (expanded) {
            MaterialTheme.colorScheme.surfaceContainerHigh
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        animationSpec = ChiaroMotion.effects(reduced),
        label = "week day ground"
    )
    val shape = segmentShape(index, count)
    Column(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .padding(
                top = if (index > 0) SegmentGap / 2 else 0.dp,
                bottom = if (index < count - 1) SegmentGap / 2 else 0.dp
            )
            .clip(shape)
            .background(ground)
    ) {
        DayRow(
            dayLabel = label,
            condition = ConditionGlyph(day.icon.wmoCode, night = day.night, open = day.open),
            rainPct = day.chancePct,
            rainLabel = chanceLabel(day.chancePct, locale),
            lowC = f.lowC,
            highC = f.highC,
            lowLabel = low,
            highLabel = high,
            scaleLowC = scaleLowC,
            scaleHighC = scaleHighC,
            phases = day.phases,
            sky = day.sky,
            wetLane = wetLane,
            rainLine = rainLine,
            gale = day.galeKph != null,
            skyFrom = skyFrom,
            // Two forms, because a day with no probability must not announce one:
            // the row that prints nothing says nothing (§1.1). The ribbon's wet marks
            // are spoken after them (§4.6: no mark without its word).
            description = listOfNotNull(day.chancePct?.let { pct ->
                stringResource(
                    R.string.week_day_desc,
                    label,
                    stringResource(WeatherText.condition(day.icon.wmoCode)),
                    low, high, pct
                )
            } ?: stringResource(
                R.string.week_day_desc_no_rain,
                label,
                stringResource(WeatherText.condition(day.icon.wmoCode)),
                low, high
            ), rowWetWords(day, isToday, sentenceTimed, is24h, locale), day.galeKph?.let {
                stringResource(R.string.headline_gusts, Formats.wind(it, units.windSpeed, locale))
            }).joinToString(". "),
            onClick = if (opens) onToggle else null,
            expanded = if (opens) expanded else null,
            // The day's sky comes with the day opened, in full voice, and a row that opens
            // says so at its end (review of Today, 9 nov 2026, DESIGN §8.5).
            ribbon = expanded,
            chevron = opens,
            track = MaterialTheme.colorScheme.outlineVariant,
            ground = ground,
            nowC = if (isToday) nowC else null,
            // The press fills the segment, whose shape it takes.
            targetShape = shape,
            contentPadding = PaddingValues(horizontal = SegmentInset, vertical = 10.dp)
        )
        AnimatedVisibility(
            visible = expanded,
            enter = ChiaroMotion.enter(reduced),
            exit = ChiaroMotion.exit(reduced)
        ) {
            Column(modifier = Modifier.padding(bottom = OpenDayBottom)) {
                // Every open day starts with its sentence (31 ott 2026), today's too since
                // 7 dic 2026 (PLANNING, «La frase sulla riga di oggi e la riga della sera
                // dell'hero»): on its hours still ahead, the rest of the day its row is.
                OpenDayLine(day, sentenceTimed, rest = isToday)
                DayFacts(
                    forecast = f, units = units, locale = locale, elevationM = elevationM,
                    storm = day.storm, stormTimed = sentenceTimed
                )
                HourStrip(
                    hours = day.hours.map { it.toCell(units, is24h, locale, markDayStart = false) },
                    modifier = Modifier.padding(top = 4.dp),
                    // The segment's own inset, so the first hour stands on the row's column
                    // and the strip scrolls under the segment's edge, not the screen's.
                    contentPadding = PaddingValues(horizontal = SegmentInset),
                    ground = ground,
                    // Opened on the morning, not on midnight (review of 12 ott 2026): the
                    // first six cells of a later day were 00–05, all night, and the hours
                    // a reader opens a day for were off the screen. Remembered inside the
                    // expansion, so every opening starts there again.
                    rowState = rememberLazyListState(
                        initialFirstVisibleItemIndex = openingHour(day.hours)
                    )
                )
            }
        }
    }
}

/**
 * The open day's sentence (31 ott 2026, PLANNING «La frase del giorno aperto», DESIGN §8.5b):
 * the first line inside the open segment, on the row's column, before the facts — one
 * sentence before any number, at the level of the day as the hero says it at the level of the
 * page. `bodyMedium` in `onSurface`, the size of the facts' values it stands over: it is the
 * open day's first line, not a second headline. [timed] is whether what falls says its part
 * of the day (up to the third day, [OpenDaySentence.TIMED_UNTIL_LEAD]). Nothing to say draws
 * nothing (§1.1).
 *
 * [rest] is today's row (7 dic 2026): the same sentence on the hours still ahead, whose sky
 * that holds is «per il resto della giornata», since by then «tutto il giorno» is not true.
 */
@Composable
private fun OpenDayLine(day: WeekDay, timed: Boolean, rest: Boolean) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val text = remember(day, timed, rest, context) {
        OpenDaySentenceText.of(context, OpenDaySentence.of(day, timed), rest = rest)
    } ?: return
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(horizontal = SegmentInset).padding(top = 4.dp, bottom = 4.dp)
    )
}

/** A week segment's content stands this far inside its edge. */
internal val SegmentInset = 12.dp


/** The air under the open day's strip, before the card's edge. */
internal val OpenDayBottom = 12.dp

/**
 * Where an open day's strip starts: the hour before the first daylight hour, so the
 * sunrise is the second cell and the dawn before it is in view. Today's row starts at the
 * hour we are in already (the report holds nothing earlier), and opens there, as does a
 * day the sun never rises on.
 */
internal fun openingHour(hours: List<StripHour>): Int =
    (hours.indexOfFirst { !it.night } - 1).coerceAtLeast(0)

/**
 * A week row's wet marks in words, as TalkBack says them after the row (§4.6), at the precision
 * the screen keeps for words (committente, 31 ott 2026). **Today's row by the hour**
 * ([wetDescription]): its headline and its rest of the day speak in hours, and on the day itself
 * an hour of rain is right 70% of the time against the METARs, 81% with the 20% floor the app
 * applies (PLANNING, «La frase del giorno aperto»). **The other rows as their open day's sentence
 * says what falls** ([OpenDaySentenceText.marks]): by the part of the day up to the third day,
 * without when beyond. Until then every row said the hours, «Pioggia dalle 15:00 alle 18:00» six
 * days out, where the hour is right about half the time: the ribbon may suggest it, a voice
 * asserts it.
 */
@Composable
private fun rowWetWords(day: WeekDay, isToday: Boolean, timed: Boolean, is24h: Boolean, locale: Locale): String? {
    if (isToday) return wetDescription(day.hours.map { it.hour }, is24h, locale)
    val context = androidx.compose.ui.platform.LocalContext.current
    return remember(day, timed, context) {
        OpenDaySentenceText.marks(context, OpenDaySentence.of(day, timed), named = WmoCode.isPrecipitation(day.icon.wmoCode))
    }
}

/**
 * The words for a row's wet marks (12 ott 2026): what falls, named from the hours' own
 * states the way the rain chart's caption names it, and when — «Pioggia dalle 15:00 alle
 * 18:00, alle 20:00». Null on a dry day, which says nothing about it.
 */
@Composable
internal fun wetDescription(hours: List<HourlyForecast>, is24h: Boolean, locale: Locale): String? {
    val context = androidx.compose.ui.platform.LocalContext.current
    val timeFmt = remember(locale, is24h) { Formats.timeFormatter(is24h, locale) }
    return wetDescription(context, hours, timeFmt)
}

/**
 * [wetDescription] on a [android.content.Context], so a test can read it.
 *
 * **A run ends where its last hour ends** (committente, 31 ott 2026): a row is the hour that
 * starts at its label, the hours 15, 16 and 17 are rain from 15:00 to 18:00, and the words said
 * «dalle 15:00 alle 17:00», an hour short, the start of the last hour read as the end of the
 * rain. A run of one hour stays «alle 20:00», the hour it falls in.
 */
internal fun wetDescription(
    context: android.content.Context,
    hours: List<HourlyForecast>,
    timeFmt: java.time.format.DateTimeFormatter
): String? {
    val runs = DaylightPhases.wetRuns(hours)
    if (runs.isEmpty()) return null
    val phases = hours.filter { WmoCode.isPrecipitation(it.condition.wmoCode) }
        .mapNotNull { WmoCode.of(it.condition.wmoCode)?.phase }
        .toSet()
    val snow = WmoCode.Phase.FROZEN in phases || WmoCode.Phase.MIXED in phases
    val rain = WmoCode.Phase.LIQUID in phases || WmoCode.Phase.FREEZING in phases ||
        WmoCode.Phase.MIXED in phases
    val spans = runs.map { (from, to) ->
        if (from == to) context.getString(R.string.ribbon_wet_at, from.format(timeFmt))
        else context.getString(R.string.ribbon_wet_span, from.format(timeFmt), to.plusHours(1).format(timeFmt))
    }.joinToString(", ")
    return context.getString(
        when {
            snow && rain -> R.string.ribbon_wet_mixed
            snow -> R.string.ribbon_wet_snow
            else -> R.string.ribbon_wet_rain
        },
        spans
    )
}

/**
 * The open day's facts (24 set 2026): how much rain and over how many hours, the snow,
 * the strongest gust, the highest UV — one line each with its consequence (§1.2), and
 * only the lines that say something that day. The closed row stays what it was, weekday,
 * sky, chance and range: §1.3 puts the numbers one level down, and a row that grew four
 * figures would stop being a week you read at a glance. A day with nothing to say draws
 * nothing, not an empty block (§1.1).
 *
 * The snow line (14.8) is the fifth: «Neve oltre i 1 200 m», «circa» when it is read off
 * the freezing level, on the days the forecast carries one and it sits within 1 500 m above
 * the place or anywhere below it (`SnowLine.matters`, [elevationM]) — a line at 2 800 m over
 * Milan is every winter rain, and would be a fact about somebody else's weather.
 *
 * The day's possible storm (Fase 17.5, 19 nov 2026) follows what falls: «Possibile qualche
 * temporale nel pomeriggio», with the storm cloud the possible-storm hour draws, and under it
 * «Tieni d'occhio il cielo» (committente). [storm] is the day's parts, today's only those still
 * ahead; said with them up to the third day ([stormTimed]), as the sentence above says what
 * falls. The one fact with no number: what it has to say is that the air could, which is a
 * fact of the day and not of an hour.
 *
 * The pollen closes the list (27 dic 2026), from «moderate» up, on today and the days the European
 * model reaches: who is allergic plans the day out, and until then only today's was said.
 */
@Composable
internal fun DayFacts(
    forecast: DailyForecast,
    units: UnitSettings,
    locale: Locale,
    elevationM: Double? = null,
    storm: List<DayPart> = emptyList(),
    stormTimed: Boolean = true
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    // The rain is the rain alone (24 set 2026): the total also carries the snow's water,
    // and printed «0,6 mm di pioggia in 6 ore» over a day whose 0.6 mm were 0.4 cm of snow.
    // The day's hours count every kind of precipitation, so they ride on whichever line is
    // the day's only one, and on neither when rain and snow share the day.
    val rainMm = forecast.rainMm?.takeIf { it >= 0.2 }
    val snowCm = forecast.snowCm?.takeIf { it >= 0.1 }
    val hours = forecast.precipHours?.takeIf { it >= 1 && (rainMm == null || snowCm == null) }?.let {
        pluralStringResource(R.plurals.rain_hours_note, it, Formats.hours(it, locale))
    }
    val facts = buildList {
        rainMm?.let { mm ->
            val amount = stringResource(R.string.day_fact_rain, Formats.millimetres(mm, locale))
            // What the rain means is the day's reading, not the sum's (5 dic 2026, [DayAmounts]).
            add(DayFact({ ChiaroIcons.precipitation }, listOfNotNull(amount, hours).joinToString(" "), WeatherText.rainMeaning(mm, DayAmounts.rain(forecast), icy = (forecast.fallHours?.ice ?: 0) > 0)))
        }
        snowCm?.let { cm ->
            val amount = stringResource(R.string.day_fact_snow, Formats.centimetres(cm, locale))
            add(
                DayFact(
                    { ChiaroIcons.snow },
                    listOfNotNull(amount, hours).joinToString(" "),
                    WeatherText.snowMeaning(cm, DayAmounts.snow(forecast))
                )
            )
        }
        if (storm.isNotEmpty()) {
            add(
                DayFact(
                    { ChiaroIcons.possibleStorm },
                    OpenDaySentenceText.stormLine(context, storm, stormTimed),
                    R.string.storm_possible_meaning
                )
            )
        }
        forecast.snowLine?.takeIf { it.matters(elevationM) }?.let { line ->
            add(
                DayFact(
                    { ChiaroIcons.snowLine },
                    stringResource(
                        if (line.estimated) R.string.day_fact_snow_line_about else R.string.day_fact_snow_line,
                        Formats.altitude(line.metres, locale)
                    ),
                    WeatherText.snowLineMeaning(line, elevationM)
                )
            )
        }
        forecast.gustMaxKph?.takeIf { it >= DayGustNewsKph }?.let { gust ->
            add(
                DayFact(
                    { ChiaroIcons.wind },
                    stringResource(R.string.day_fact_gust, Formats.wind(gust, units.windSpeed, locale)),
                    WeatherText.windMeaning(gust)
                )
            )
        }
        // From «moderate» up (3): a low UV asks nothing of the day, and a line saying so
        // on every winter day would be the block talking to fill itself.
        forecast.uvIndexMax?.takeIf { it >= 3 }?.let { uv ->
            add(DayFact({ ChiaroIcons.uv(uv) }, stringResource(R.string.day_fact_uv, uv), WeatherText.uvPeakMeaning(uv, forecast.condition)))
        }
        forecast.pollen?.let { pollen ->
            WeatherText.pollenFact(context, pollen)?.let { fact ->
                add(DayFact({ ChiaroIcons.pollen(pollen) }, fact, WeatherText.pollenMeaning(WeatherText.pollenWorst(pollen))))
            }
        }
    }
    if (facts.isEmpty()) return
    Column(
        // Inside the open day's segment, on the row's own column.
        modifier = Modifier.padding(horizontal = SegmentInset).padding(top = 4.dp, bottom = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        facts.forEach { fact ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = fact.icon(),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(DayFactIconSize)
                )
                Column {
                    Text(text = fact.value, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = stringResource(fact.meaning),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

internal class DayFact(
    val icon: @Composable () -> androidx.compose.ui.graphics.vector.ImageVector,
    val value: String,
    @androidx.annotation.StringRes val meaning: Int
)

/** The open day's glyphs: the timeline's rung, a leading glyph for a line or two of
 * prose — which is what each fact is. */
internal val DayFactIconSize = WeatherIconSize.Timeline
