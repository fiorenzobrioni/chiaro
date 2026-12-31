package com.callbackdev.chiaro.ui.today

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.BoxWithConstraints
import com.callbackdev.chiaro.R
import com.callbackdev.chiaro.domain.RadarReading
import com.callbackdev.chiaro.domain.RadarSnow
import com.callbackdev.chiaro.domain.AmountBacking
import com.callbackdev.chiaro.domain.DayAmounts
import com.callbackdev.chiaro.domain.WeatherStateEngine
import com.callbackdev.chiaro.domain.model.AqiScale
import com.callbackdev.chiaro.domain.model.CloudLayers
import com.callbackdev.chiaro.domain.model.DailyForecast
import com.callbackdev.chiaro.domain.model.PollenLevel
import com.callbackdev.chiaro.domain.settings.UnitSettings
import com.callbackdev.chiaro.domain.settings.WindSpeedUnit
import com.callbackdev.chiaro.ui.components.MetricTile
import com.callbackdev.chiaro.ui.components.SegmentGap
import com.callbackdev.chiaro.ui.components.TrackScale
import com.callbackdev.chiaro.ui.components.airTrack
import com.callbackdev.chiaro.ui.components.euAirTrack
import com.callbackdev.chiaro.ui.components.gridSegmentShape
import com.callbackdev.chiaro.ui.components.humidityTrack
import com.callbackdev.chiaro.ui.components.pollenTrack
import com.callbackdev.chiaro.ui.components.pressureTrack
import com.callbackdev.chiaro.ui.components.rainTrack
import com.callbackdev.chiaro.ui.components.uvTrack
import com.callbackdev.chiaro.ui.format.Formats
import com.callbackdev.chiaro.ui.icons.ChiaroIcons
import com.callbackdev.chiaro.ui.icons.WeatherIconSize
import com.callbackdev.chiaro.ui.sky.SkyText
import com.callbackdev.chiaro.ui.theme.reflowForText
import java.util.Locale

/** The day's strongest gust is news from here: «strong» on the wind tile's own ladder. */
internal const val DayGustNewsKph = 39.0

/** …and when it is clearly above what the tile already prints. */
internal const val DayGustMarginKph = 5.0

/**
 * The details grid (DESIGN §8.6), reviewed card by card on 8 set 2026. What each tile
 * carries beyond its value and its meaning, and why:
 *
 * - **UV, humidity, air, pressure, pollen**: a track on the scale the world uses (0–11,
 *   0–100, 0–300, 980–1046 around 1013, four levels), each in its own hue with a disc on
 *   the value (design review, 23 set 2026), so "where on the scale" arrives before the
 *   number is read. Visibility is logarithmic and the wind's meaning is the gust, and
 *   neither gets one.
 * - **Wind**: the words for where it comes from, and the gusts on the days they matter,
 *   when the wind a body feels is the gust.
 * - **Humidity**: one tile where there were two. The dew point tile said "pleasant"
 *   under the humidity tile's "comfortable", the same fact in two cards; the dew point
 *   is the better predictor of how the air feels, so it writes the meaning line and
 *   stays on the tile as a note, and "Rugiada" — the least understood word on the
 *   screen — stops being a headline.
 * - **Air**: the index without its acronym. "AQI" was the one piece of jargon on a
 *   screen built to have none; the label already says what the number is.
 * - **Pollen**: which pollen. "High" tells an allergic reader nothing to act on,
 *   "grass" does.
 */
@Composable
internal fun Details(content: TodayUiState.Content, units: UnitSettings, locale: Locale, onOpenRadar: () -> Unit = {}) {
    val report = content.report
    val current = report.current
    val today = report.daily.firstOrNull()
    // Today's by its date (27 dic 2026): a report fetched yesterday carries today's pollen in its
    // days, and the tile and today's open row say one level.
    val pollenToday = today?.pollen ?: report.pollen
    val context = androidx.compose.ui.platform.LocalContext.current
    val tiles = buildList {
        // The day's rain first (24 set 2026): how much, over how long, and — while the
        // report is fresh — what fell in the hour just closed. The one number on this grid
        // that answers "do I need the umbrella" rather than "what is it like".
        //
        // The rain ALONE (24 set 2026), like the week's open day: the total carries the
        // snow's water too. On a day with snow in it the hours and the hour just closed
        // stay off this tile, because both count the snow as well and it has its own.
        val snowy = (today?.snowCm ?: 0.0) >= 0.1
        today?.rainMm?.let { mm ->
            val lastHour = current.precipitation.pastHours.firstOrNull()
                ?.takeIf { !current.estimated && !snowy && it.precipMm > 0.0 }
            val hours = today.precipHours?.takeIf { !snowy && mm >= 0.2 && it >= 1 }
            add(
                Tile(
                    kind = DetailKind.RAIN,
                    icon = { ChiaroIcons.precipitation },
                    label = R.string.metric_rain,
                    value = Formats.millimetres(mm, locale),
                    // The day's reading, as the open day's facts (5 dic 2026, [DayAmounts]).
                    // Under the rain of now that only the radar or the other models have (27 and 31 dic 2026), «no umbrella
                    // today» would be the page contradicting itself: the amount is the forecast's.
                    meaning = if (current.rainMissed && report.hourly.firstOrNull()?.saidByNow != false && WeatherText.rainBand(mm) < 2) {
                        R.string.rain_meaning_missed
                    } else {
                        WeatherText.rainMeaning(mm, DayAmounts.rain(today), icy = (today.fallHours?.ice ?: 0) > 0)
                    },
                    track = rainTrack(WeatherText.rainBand(mm), WeatherText.RAIN_BANDS, none = Formats.printsZero(mm)),
                    note = listOfNotNull(
                        hours?.let {
                            pluralStringResource(
                                R.plurals.rain_hours_note, it, Formats.hours(it, locale)
                            )
                        },
                        lastHour?.let {
                            stringResource(R.string.rain_last_hour, Formats.millimetres(it.precipMm, locale))
                        }
                    ).joinToString(" · ").ifEmpty { null }
                        ?.replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }
                )
            )
        }
        // Snow only on a day that has some: a «0 cm» every day of the year would be the
        // tile saying nothing about nothing.
        today?.snowCm?.takeIf { it >= 0.1 }?.let { cm ->
            add(
                Tile(
                    kind = DetailKind.SNOW,
                    icon = { ChiaroIcons.snow },
                    label = R.string.metric_snow,
                    value = Formats.centimetres(cm, locale),
                    meaning = WeatherText.snowMeaning(cm, DayAmounts.snow(today)),
                    track = rainTrack(WeatherText.snowBand(cm), WeatherText.SNOW_BANDS)
                )
            )
        }
        // The UV tile says NOW, like every other tile in this grid (20 set 2026).
        //
        // It printed `uv_index_max` — the day's PEAK — under the bare label "UV" and
        // under a meaning line written for the present: at 23:00 on a July day it read
        // «UV 8 — Scotta in circa 25 minuti, copriti», advice about a sun that had set
        // four hours earlier. `DailyForecast.uvIndexMax` defends the peak "under a Today
        // heading" and it is right to; this grid is not that heading, it is the wind,
        // the humidity and the pressure of this minute.
        //
        // So the value is the current index — fetched since the first commit and
        // rendered nowhere until now — and the peak rides along as a note, the way the
        // wind tile carries its gusts: the planning number kept, the consequence line
        // no longer wearing it.
        //
        // The tile is still drawn at night, deliberately. §1.2: a metric whose value
        // asks nothing of the reader today still gets its band's line, because
        // "nothing to do about it" is also an answer — and «UV 0, nessuna protezione
        // necessaria» at midnight is exactly that answer, where the old line was a
        // different one about a different hour.
        // No tile when the model carries no index (24 set 2026): the screen draws no
        // section it has no data for, and a «UV 0» would be a sun that cannot burn.
        current.uvIndex?.let { uvNow ->
            add(
                Tile(
                    kind = DetailKind.UV,
                    icon = { ChiaroIcons.uv },
                    label = R.string.metric_uv,
                    value = uvNow.toString(),
                    meaning = WeatherText.uvMeaning(uvNow),
                    track = uvTrack(uvNow),
                    // Only while it is news: a peak that equals the reading is the tile
                    // printing its own number twice.
                    note = today?.uvIndexMax?.takeIf { it > uvNow }
                        ?.let { stringResource(R.string.uv_peak_today, it) }
                )
            )
        }
        val wind = current.wind
        val gusty = WeatherText.gustsMaterial(wind.speedKph, wind.gustKph)
        add(
            Tile(
                kind = DetailKind.WIND,
                icon = { ChiaroIcons.wind },
                label = R.string.metric_wind,
                // The value is the number alone: in Beaufort «6 Bft», the scale's word
                // opening the note (14.9), because the value's type has no room for it.
                value = Formats.wind(wind.speedKph, units.windSpeed, locale, short = true),
                // On a gusty day the wind a body feels is the gust, and the advice
                // follows it: "hold on to your hat" over a steady 20 km/h is the gust
                // talking, and it is right.
                meaning = WeatherText.windMeaning(if (gusty) wind.gustKph else wind.speedKph),
                detail = { WindDirection(fromDegrees = wind.degree) },
                mark = { WindCompass(fromDegrees = wind.degree) },
                // The day's strongest gust joins the note (24 set 2026) when it is news:
                // strong on the tile's own ladder (39 km/h, «tieni il cappello») and
                // clearly above what the tile already shows. A calm morning before a
                // windy afternoon said nothing about the afternoon until then.
                note = run {
                    val shownNow = if (gusty) wind.gustKph else wind.speedKph
                    val dayMax = today?.gustMaxKph
                        ?.takeIf { it >= DayGustNewsKph && it >= shownNow + DayGustMarginKph }
                    val max = dayMax?.let { Formats.wind(it, units.windSpeed, locale) }
                    val now = Formats.wind(wind.gustKph, units.windSpeed, locale)
                    val gusts = when {
                        gusty && max != null -> stringResource(R.string.wind_gusts_and_max, now, max)
                        gusty -> stringResource(R.string.wind_gusts, now)
                        max != null -> stringResource(R.string.wind_gust_max_today, max)
                        else -> null
                    }
                    // The Beaufort word of the number shown (14.9): «Strong breeze», then
                    // the gusts, the way the notification's wind line joins its two facts.
                    val force = if (units.windSpeed == WindSpeedUnit.BEAUFORT) {
                        Formats.beaufortWord(shownNow, locale).replaceFirstChar { it.titlecase(locale) }
                    } else {
                        null
                    }
                    listOfNotNull(force, gusts).takeIf { it.isNotEmpty() }?.joinToString(" · ")
                }
            )
        )
        // The sky by layer (24 set 2026): the total says how much is covered, the layer
        // says what that looks like — 90% of high veil still lets the sun through. No
        // track: the meaning turns on the layer as much as on the percentage, and a
        // 0–100 line would draw a veiled sun and a grey day as the same place.
        current.cloudCoverPct?.let { total ->
            val layer = current.cloudLayers?.dominant()
            add(
                Tile(
                    kind = DetailKind.CLOUD,
                    icon = { ChiaroIcons.cloud },
                    label = R.string.metric_cloud,
                    value = Formats.percent(total, locale),
                    meaning = WeatherText.cloudMeaning(total, current.cloudLayers, content.night),
                    note = layer?.takeIf { total >= CloudLayers.MIN_PCT }
                        ?.let { stringResource(WeatherText.cloudLayerNote(it)) }
                )
            )
        }
        add(
            Tile(
                kind = DetailKind.HUMIDITY,
                icon = { ChiaroIcons.humidity },
                label = R.string.metric_humidity,
                value = Formats.percent(current.humidityPct, locale),
                meaning = WeatherText.dewPointMeaning(current.dewPointC, current.humidityPct, current.tempC),
                track = humidityTrack(current.humidityPct),
                note = stringResource(
                    R.string.humidity_dew_note,
                    Formats.temperature(current.dewPointC, units.temperature, locale)
                )
            )
        )
        // Where the barometer is going, when it is going somewhere (12 ott 2026): the
        // meaning follows the tendency and the note carries its arithmetic; a steady
        // barometer keeps the absolute reading's meaning and no note.
        val trend = WeatherText.pressureTrend(report.hourly)
        add(
            Tile(
                kind = DetailKind.PRESSURE,
                icon = { ChiaroIcons.pressure },
                label = R.string.metric_pressure,
                value = Formats.pressure(current.pressureMb, units.pressure, locale),
                meaning = WeatherText.pressureMeaning(current.pressureMb, trend),
                track = pressureTrack(current.pressureMb),
                note = trend?.takeIf { it.direction != WeatherText.PressureTrend.Direction.STEADY }
                    ?.let { stringResource(R.string.pressure_trend_note, Formats.pressureChange(it.deltaHpa, units.pressure, locale)) }
            )
        )
        // Only in fog (27 ott 2026, Fase 14): the tile follows the engine's state, confirmed
        // twice, never the model's visibility alone, which the measurement found right about
        // mist in 22% of the hours it said it (STATES §10) — Lissone's «Foschia fitta» lived
        // here after the hero had stopped saying «Nebbia». Out of fog the tile has no honest
        // second line, so it is not drawn (CLAUDE.md, «Every number says what to do with
        // it»). The number is the model's where the response has one AND it is a fog's,
        // a kilometre or less (17 nov 2026): fog is two models' votes, the model's own
        // visibility is not one of them, and «4 km — prudenza in strada» would be the tile
        // contradicting itself. Otherwise — over the kilometre, or none at all, ICON's from
        // 30 Nov 2026 — the tile prints the state's word.
        if (current.condition.wmo?.isFog == true) {
            add(
                Tile(
                    kind = DetailKind.VISIBILITY,
                    icon = { ChiaroIcons.visibility },
                    label = R.string.metric_visibility,
                    value = fogTileKm(current.visibilityKm)?.let { Formats.kilometers(it, locale) }
                        ?: stringResource(WeatherText.condition(current.condition.wmoCode)),
                    meaning = WeatherText.visibilityMeaning(current.condition)
                )
            )
        }
        // §1.1: data the provider does not have for here is not drawn — no dashes.
        // On the scale the place reads (24 set 2026): the EEA's in Europe, the US one
        // elsewhere — each with its own bands and track.
        report.airQuality?.let { air ->
            add(
                Tile(
                    kind = DetailKind.AIR,
                    icon = { ChiaroIcons.airQuality },
                    label = R.string.metric_air,
                    value = air.shownIndex.toString(),
                    meaning = WeatherText.airMeaning(air),
                    track = if (air.scale == AqiScale.EUROPEAN) euAirTrack(air.shownIndex) else airTrack(air.shownIndex)
                )
            )
        }
        pollenToday?.let { pollen ->
            val worst = WeatherText.pollenWorst(pollen)
            add(
                Tile(
                    kind = DetailKind.POLLEN,
                    icon = { ChiaroIcons.pollen },
                    label = R.string.metric_pollen,
                    value = stringResource(WeatherText.pollenLevel(worst)),
                    meaning = WeatherText.pollenMeaning(worst),
                    track = pollenTrack(worst.ordinal, PollenLevel.entries.size),
                    // The families are stored lowercase so they can be listed; the
                    // line then starts like a sentence.
                    note = WeatherText.pollenFamilies(context, pollen)
                        ?.replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }
                )
            )
        }
    }
    // Today's one tile to notice, if any (`notableDetail`): the grid keeps its order.
    val notable = notableDetail(
        rainMm = today?.rainMm,
        snowCm = today?.snowCm,
        rainBacking = today?.let(DayAmounts::rain) ?: AmountBacking.DAY,
        snowBacking = today?.let(DayAmounts::snow) ?: AmountBacking.DAY,
        windShownKph = current.wind.let {
            if (WeatherText.gustsMaterial(it.speedKph, it.gustKph)) it.gustKph else it.speedKph
        },
        dayGustKph = today?.gustMaxKph,
        air = report.airQuality,
        uvNow = current.uvIndex,
        pollen = pollenToday?.let { WeatherText.pollenWorst(it) },
        fog = current.condition.wmo?.isFog == true,
        dewPointC = current.dewPointC
    )
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        // An estimated now says so where its numbers are (DESIGN §1.1, 24 set 2026): the
        // tiles below are the forecast for this hour, and the air and pollen still what
        // was measured when the data arrived.
        if (current.estimated) {
            Text(
                text = stringResource(R.string.estimate_details, freshnessAge(content.lastSync)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }
        // §10: two columns is a budget, not a layout. At 150% the label beside the
        // 34dp icon has 84dp for a word that wants 115, and the tile becomes three
        // wrapped lines of two words. One column keeps the pair rule (a row of one is
        // still a row) and gives the label the whole width it needed all along.
        // Wider than a phone, as many tiles a row as the width holds at a phone's tile
        // (DESIGN §8.12c): the grid spans a wide page under its two panes.
        val reflow = reflowForText()
        BoxWithConstraints {
        val perRow = if (reflow) 1 else detailsPerRow(tiles.size, maxWidth)
        val rows = tiles.chunked(perRow)
        // The radar's row closes the grid where there is a radar (28 dic 2026): a segment of the same block.
        val shapeRows = rows.size + if (content.radarHere != null) 1 else 0
        // One group, as the Sky's and Alerts' rows are (review of Today, 15 ott 2026,
        // committente): the tiles are segments of a grid 2dp apart, the grid's four outer
        // corners round and every corner where two tiles meet tight, so the details read
        // as one block of facts rather than nine loose cards 12dp apart.
        Column(verticalArrangement = Arrangement.spacedBy(SegmentGap)) {
            rows.forEachIndexed { rowIndex, rowTiles ->
                // The pair shares one height: two cards whose bottoms disagree read as a
                // misalignment, not as content of different lengths (device check, 2 set).
                Row(
                    horizontalArrangement = Arrangement.spacedBy(SegmentGap),
                    modifier = Modifier.height(IntrinsicSize.Max)
                ) {
                    // An odd tile out takes the whole row (review of 12 ott 2026): it used
                    // to sit beside an empty box, half a row of nothing at the foot of the
                    // grid, which read as a tile that had failed to load.
                    rowTiles.forEachIndexed { colIndex, tile ->
                        MetricTile(
                            icon = tile.icon(),
                            label = stringResource(tile.label),
                            value = tile.value,
                            meaning = stringResource(tile.meaning),
                            track = tile.track,
                            detail = tile.detail,
                            note = tile.note,
                            mark = tile.mark,
                            notable = tile.kind == notable,
                            shape = gridSegmentShape(rowIndex, shapeRows, colIndex, rowTiles.size),
                            // As tall as what the row holds (9 nov 2026), the pair still one
                            // height: until then every row stood at least as tall as the
                            // tallest tile a day draws, 160dp, and a row of two short tiles
                            // was half air.
                            modifier = Modifier.weight(1f).fillMaxHeight()
                        )
                    }
                }
            }
            content.radarHere?.let {
                RadarRow(
                    it, current.condition.wmoCode, cold = RadarSnow.isCold(current.tempC),
                    shape = gridSegmentShape(rows.size, shapeRows, 0, 1), onOpen = onOpenRadar
                )
            }
        }
        }
    }
}

/**
 * The kilometres the fog tile prints (17 nov 2026): the model's visibility where it is a fog's,
 * [WeatherStateEngine.FOG_VISIBILITY_M] or less, else none and the tile prints the state's word.
 */
internal fun fogTileKm(visibilityKm: Double?): Double? =
    visibilityKm?.takeIf { it * 1000.0 <= WeatherStateEngine.FOG_VISIBILITY_M }

/**
 * How many tiles a row of the details holds in [width] (pure, `DetailsPerRowTest`): as many as
 * fit at [DetailTileMinWidth], a phone's tile, between two and [DetailsMaxPerRow]. Of the
 * counts that fit, the largest that leaves **no short last row**, so nine tiles stand three by
 * three rather than four, four and one, whose odd tile would run the whole width of a tablet;
 * when none divides the tiles evenly, the most that fit. A phone always gets its two.
 */
internal fun detailsPerRow(count: Int, width: Dp): Int {
    val fit = (width / DetailTileMinWidth).toInt().coerceIn(2, DetailsMaxPerRow)
    return (fit downTo 2).firstOrNull { count % it == 0 } ?: fit
}

/** A detail tile's narrowest on a wide page: about a phone's, (360 - 32 - 2) / 2. */
internal val DetailTileMinWidth: Dp = 160.dp

/** Past four the tiles of one row are too far apart to compare. */
internal const val DetailsMaxPerRow = 4

/**
 * Where the wind comes from, in words alone (DESIGN §8.6; committente, 11 set 2026). The
 * eighth of the compass is `SkyText`'s vocabulary — the same "north-east" the Sky screen
 * says for a rainbow — because a general audience reads "from the north-east" and decodes
 * "NNE"; the 16-point label the model carries stays in the data.
 *
 * There was an arrow beside it, hand-drawn and then a compass needle. It turned by the
 * true degrees, so it said the direction more precisely than the words; it went because at
 * 16 to 18dp it was not good to look at, and in a tile where everything else is a line of
 * text it was the one thing noticed for the wrong reason. The direction was already
 * written, so only a drawing was lost. It is back since 9 nov 2026 as what it should have
 * been, a dial of its own at the tile's corner ([WindCompass]); the words stay, and stay the
 * thing that says it.
 */
@Composable
internal fun WindDirection(fromDegrees: Int) {
    Text(
        text = stringResource(
            R.string.wind_from,
            stringResource(SkyText.bearingRes(fromDegrees.toDouble()))
        ),
        style = MaterialTheme.typography.bodySmall
    )
}

/**
 * The wind on a dial (review of Today, 9 nov 2026): a ring with north marked at its top and
 * an arrow across it that flies with the wind, from where it comes to where it goes, by the
 * true degrees. 40dp at the tile's top corner, beside the reading: the size the arrow of
 * 11 set 2026 never had (it stood in a line of text at 16dp, and went for it). A drawing of
 * what the line under it says in words, so it says nothing to a screen reader.
 */
@Composable
internal fun WindCompass(fromDegrees: Int, modifier: Modifier = Modifier) {
    val ring = MaterialTheme.colorScheme.outlineVariant
    val north = MaterialTheme.colorScheme.onSurfaceVariant
    val arrow = MaterialTheme.colorScheme.primary
    androidx.compose.foundation.Canvas(modifier = modifier.size(WindDial)) {
        val centre = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension / 2f - 1.dp.toPx()
        drawCircle(ring, radius = radius, center = centre, style = androidx.compose.ui.graphics.drawscope.Stroke(1.5.dp.toPx()))
        // North: a tick inside the ring's top.
        drawLine(
            north, centre.copy(y = centre.y - radius), centre.copy(y = centre.y - radius + 5.dp.toPx()),
            strokeWidth = 2.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round
        )
        val along = windVector(fromDegrees)
        val reach = radius * 0.58f
        val tail = centre - along * reach
        val head = centre + along * reach
        val stroke = 2.5.dp.toPx()
        drawLine(arrow, tail, head, strokeWidth = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        // The head: two barbs back from the tip, 35° either side of the shaft.
        val barb = radius * 0.34f
        listOf(145f, -145f).forEach { turn ->
            val a = Math.toRadians(turn.toDouble())
            val dir = androidx.compose.ui.geometry.Offset(
                (along.x * kotlin.math.cos(a) - along.y * kotlin.math.sin(a)).toFloat(),
                (along.x * kotlin.math.sin(a) + along.y * kotlin.math.cos(a)).toFloat()
            )
            drawLine(arrow, head, head + dir * barb, strokeWidth = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        }
    }
}

/**
 * Where the wind goes on a dial with north up, as a unit vector on the screen (x to the
 * right, y down), from the direction it comes FROM, which is what a forecast carries: a wind
 * from the east (90°) flies to the left. Pure, `NewQuantitiesTextTest`.
 */
internal fun windVector(fromDegrees: Int): androidx.compose.ui.geometry.Offset {
    val to = Math.toRadians((fromDegrees + 180.0) % 360.0)
    return androidx.compose.ui.geometry.Offset(kotlin.math.sin(to).toFloat(), -kotlin.math.cos(to).toFloat())
}

private val WindDial = 40.dp

internal data class Tile(
    /** Which quantity, for which tile is today's to notice. */
    val kind: DetailKind,
    /** The eyebrow's mark: the family's drawing of the quantity ([ChiaroIcons]). */
    val icon: @Composable () -> androidx.compose.ui.graphics.vector.ImageVector,
    val label: Int,
    val value: String,
    val meaning: Int,
    /** The metric's world scale, when it has one (DESIGN §8.6). */
    val track: TrackScale? = null,
    /** A composed fact about the value (where the wind comes from). */
    val detail: (@Composable () -> Unit)? = null,
    /** A printed fact about the value (gusts, dew point, which pollen). */
    val note: String? = null,
    /** A drawing at the tile's top corner, beside the reading (the wind's dial). */
    val mark: (@Composable () -> Unit)? = null
)


