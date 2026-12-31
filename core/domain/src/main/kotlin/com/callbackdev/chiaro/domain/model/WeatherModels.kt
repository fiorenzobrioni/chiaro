package com.callbackdev.chiaro.domain.model

import com.callbackdev.chiaro.domain.SnowLine
import com.callbackdev.chiaro.domain.ConditionWord
import com.callbackdev.chiaro.domain.DayPart
import com.callbackdev.chiaro.domain.WmoCode
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import kotlin.math.roundToInt
import kotlinx.serialization.Serializable

// Domain model, shaped after weather_data.json_full_sample.json. Times are java.time
// values in the location's local timezone; formatting happens at render time.

@Serializable
data class Coordinates(val lat: Double, val lon: Double)

/** A place as returned by city search; also identifies the report's subject.
 * Serializable because the saved-cities list persists as JSON in DataStore. */
@Serializable
data class City(
    val id: Long,
    val name: String,
    val region: String?,   // Open-Meteo admin1
    val country: String?,
    val coordinates: Coordinates,
    val timezone: String?,
    /**
     * ISO 3166-1 alpha-2 (`"IT"`), 9 set 2026: the official warnings are issued per
     * country and "Italia"/"Italy" in [country] is a localized name, not a
     * discriminator. Open-Meteo has always sent `country_code` and the mapper used to
     * drop it; the position path takes it from the geocoder. Nullable with a default so
     * every saved list written before this field decodes unchanged.
     */
    val countryCode: String? = null,
    /**
     * The municipality, 9 set 2026: Open-Meteo's `admin3` ("Comune di Segrate", for the
     * hamlet of Redecesio too), the geocoder's locality for the position. It is the
     * warning-zone index's fallback for a point on a zone border — never a display
     * name, which [name] already is.
     */
    val admin3: String? = null
) {
    val label: String
        get() = listOfNotNull(name, region ?: country).joinToString(", ")

    /** Stable cache/history key independent of float noise in coordinates. */
    val cacheKey: String
        get() = "${(coordinates.lat * 100).roundToInt()}:${(coordinates.lon * 100).roundToInt()}"
}

data class Location(
    val city: String,
    val region: String?,
    val country: String?,
    val coordinates: Coordinates,
    val timezone: String,
    val localTime: LocalDateTime,
    /**
     * The place's height above the sea in metres, the provider's own (Open-Meteo's
     * `elevation`: the grid cell's, or the one its downscaling corrected the temperature
     * to), since Fase 14, step 14.7 (27 Oct 2026): the gust that makes an hour «Maltempo»
     * is higher in the mountains ([com.callbackdev.chiaro.domain.AlertEngine.windGustBar]).
     * **Null where the response did not say, never guessed**: a cache entry from before
     * the field was read, or a provider that stops serving it, leaves the lowland bar in
     * force, which is the bar that rings more, not less.
     */
    val elevationM: Double? = null
)

/**
 * A condition is its WMO code and nothing else (24 set 2026).
 *
 * It used to carry the earlier app's English description and an emoji beside the code —
 * `"Partly Cloudy ⛅"` — which no screen of this app ever showed (`WeatherText` picks
 * the word, `ChiaroIcons` the drawing) but which the history snapshots stored and
 * compared. Everything a reader or an engine needs is read off the code through
 * [WmoCode], the one table.
 */
data class WeatherCondition(val wmoCode: Int) {
    /** The table's entry, or null for a number Open-Meteo does not serve. */
    val wmo: WmoCode? get() = WmoCode.of(wmoCode)

    /** The word a screen prints for this condition. */
    val word: ConditionWord get() = ConditionWord.of(wmoCode)
}

data class Wind(
    val speedKph: Double,
    val degree: Int,
    val gustKph: Double
)

/**
 * The rain around now: what fell in the provider's current quarter of an hour, what fell
 * in the hours that have just closed, and the chance for the hour under way.
 *
 * Reshaped 24 set 2026. It carried one `lastHourMm`, read off `current.precipitation`
 * and documented as "the sum of the preceding hour" — but `current` is Open-Meteo's
 * 15-minutely block (`"interval": 900`, and the docs' 15-minutely table says «Preceding
 * 15 minutes sum»). Measured that morning: Reykjavík `current` 0.4 mm, equal to the
 * 08:45 quarter, where the hour behind it held 2.7 mm; Singapore `current` 0.0 mm after
 * an hour of 0.3 mm. The forecast check of the Journal (gone since 14 ott 2026) had been
 * vouching for whole hours of dry weather on a quarter of an hour of evidence. The hours now come from the hourly series, whose
 * values ARE sums of the preceding hour, each with the moment it ended.
 */
data class Precipitation(
    /**
     * Millimetres in the 15 minutes ending at the provider's `current.time`, or null when
     * the provider served no amount for the quarter (19 ott 2026) — never a zero nobody
     * forecast. Its one reader is the sky's rain intensity, a tint and not a printed
     * number, which draws nothing falling for it.
     */
    val lastQuarterHourMm: Double?,
    /**
     * The hours that have already closed, newest first, as the hourly series has them
     * (up to [PAST_HOURS]). Empty for a report built from a cache entry written before
     * the hourly amounts were fetched.
     */
    val pastHours: List<PastHour>,
    /**
     * The chance for the hour now under way, or null when the provider did not
     * forecast one — never a silent 0. Read off the slot that ENDS after now: an
     * hourly probability is Open-Meteo's «of the preceding hour», and the slot
     * labelled with the current hour describes the one already gone (24 set 2026).
     */
    val chancePct: Int?,
    /**
     * When [lastQuarterHourMm]'s quarter ended: the provider's `current.time`, which is
     * aligned to the quarter and can sit up to fifteen minutes before the fetch. Null
     * only where a report is built by hand.
     */
    val quarterEndedAt: Instant? = null
) {
    companion object {
        /** Three: enough that a reading every two hours, give or take the job's flex,
         * still leaves no hour between two readings unaccounted for. */
        const val PAST_HOURS = 3
    }
}

/** One closed hour: what fell in it and the temperature at its end. */
data class PastHour(
    val endedAt: Instant,
    val precipMm: Double,
    val tempC: Double
)

data class CurrentConditions(
    val condition: WeatherCondition,
    val tempC: Double,
    val feelsLikeC: Double,
    val humidityPct: Int,
    val dewPointC: Double,
    /** Null when the model behind this response does not carry visibility. */
    val visibilityKm: Double?,
    val pressureMb: Double,
    /**
     * The UV index right now, **null when the model behind this response does not
     * carry one** (24 set 2026) — the same sentence [DailyForecast.uvIndexMax] has
     * carried since 20 set, found out one block later. Measured on the live endpoint:
     * `models=icon_seamless` serves `current.uv_index: null`, and the non-nullable
     * field would have failed the whole report to parse rather than cost one tile.
     * The English `uvDescription` beside it went with it: nothing read it.
     */
    val uvIndex: Int?,
    val wind: Wind,
    val precipitation: Precipitation,
    /** Total cloud cover now, 0..100 — null only in a report built by hand. */
    val cloudCoverPct: Int? = null,
    /** The same cloud by layer (24 set 2026), null when the model does not split it. */
    val cloudLayers: CloudLayers? = null,
    /**
     * True when these values are not the provider's `current` block but the forecast for
     * this hour, because the block had grown too old to show (24 set 2026, the review's
     * suggestion 3). Set by [com.callbackdev.chiaro.domain.CurrentEstimate], never by the
     * mapper; every surface that prints it says so (DESIGN §1.1).
     */
    val estimated: Boolean = false,
    /** The radar's word on whether it rains now, where one was read (27 dic 2026). Set by
     * [com.callbackdev.chiaro.domain.RadarNow], never by the mapper: it is not in the cache. */
    val radar: com.callbackdev.chiaro.domain.RadarReading? = null,
    /**
     * What the models' votes did to the now where no radar speaks (31 dic 2026,
     * [com.callbackdev.chiaro.domain.RadarNow]): it rains, or it does not, against the block. Null where they left it.
     */
    val votedRain: com.callbackdev.chiaro.domain.RadarReading.Effect? = null
) {
    /** It rains now and the place's own forecast does not have it: the radar's word, or the other models'. */
    val rainMissed: Boolean
        get() = listOf(radar?.effect, votedRain).any { it == com.callbackdev.chiaro.domain.RadarReading.Effect.RAIN }
}

/**
 * The cloud cover split by height, 0..100 each (Open-Meteo's `cloud_cover_low/mid/high`:
 * below ~2 km, ~2-6 km, above ~6 km). They do not add up to the total: layers overlap.
 *
 * Why it is carried (24 set 2026): the total says how much of the sky is covered and
 * nothing about what that sky looks like — 70% of high, thin cloud is a veiled sun and
 * often a coloured sunset, 70% of low cloud is a grey day. The details and the sky's
 * verdicts say which one it is.
 */
data class CloudLayers(val lowPct: Int?, val midPct: Int?, val highPct: Int?) {

    enum class Layer { LOW, MID, HIGH }

    /**
     * The layer that makes the sky, or null when none does. A layer "makes" it when it
     * is at least [MIN_PCT] and at least twice each of the others: 60% high over 10% low
     * is a veiled sky; 50% low under 40% high is not one layer's sky, and naming one
     * would be a guess. A missing layer counts as nothing, not as a reason to name none.
     */
    fun dominant(): Layer? {
        val values = mapOf(Layer.LOW to (lowPct ?: 0), Layer.MID to (midPct ?: 0), Layer.HIGH to (highPct ?: 0))
        val (layer, top) = values.maxBy { it.value }
        if (lowPct == null && midPct == null && highPct == null) return null
        if (top < MIN_PCT) return null
        return layer.takeIf { values.filterKeys { it != layer }.values.all { other -> top >= 2 * other } }
    }

    companion object {
        /** Below this no layer is worth naming: the sky is essentially open. */
        const val MIN_PCT = 20

        /**
         * What a middle and a high layer take of the sun's light, against a low one's whole
         * (16 ott 2026): a low deck (stratus, stratocumulus) hides the sun, a middle one
         * (altostratus) shows it «as through ground glass» when it shows it at all, a high
         * one (cirrus, cirrostratus) never stops it from casting shadows, in the words of the
         * WMO's cloud atlas. The README's recorded Milan says the same in the provider's own
         * numbers: UV 0.75 under 100% low cloud, 4.45 under 92% high, against 4.55 on the
         * clear day before.
         */
        const val MID_OPACITY = 0.8f
        const val HIGH_OPACITY = 0.3f

        /**
         * How much of the sun's light an hour's cloud takes, 0 (none) to 1 (all of it): each
         * layer by its opacity, combined like the cover is (at random), never more than the
         * [coverPct] total. With no layers, or layers that explain nothing of the cover, it is
         * the cover.
         *
         * One formula for everything that shows the sky (26 ott 2026): the canvas draws its
         * clouds' light from it since 16 ott, and the state engine's sky reads it since the
         * measurement against the satellite (`docs/STATES.md` §3, rule 6), where it called
         * 66% of 4 380 daylight hours right against the total's 55%, and said «overcast»
         * under a visible sun in 5.8% of them against 17.5%.
         */
        fun lightTaken(coverPct: Int, layers: CloudLayers?): Float {
            val cover = coverPct.coerceIn(0, 100) / 100f
            val l = layers?.takeIf { (it.lowPct ?: 0) + (it.midPct ?: 0) + (it.highPct ?: 0) > 0 }
                ?: return cover
            val layered = 1f - (1f - share(l.lowPct)) * (1f - MID_OPACITY * share(l.midPct)) *
                (1f - HIGH_OPACITY * share(l.highPct))
            return minOf(layered, cover)
        }

        private fun share(pct: Int?): Float = (pct ?: 0).coerceIn(0, 100) / 100f
    }
}

/** Which scale the air is read on: the place's own. */
enum class AqiScale { US, EUROPEAN }

/**
 * The air: the US AQI (what rules and history have always stored), the European index
 * beside it, and which of the two this place reads (24 set 2026). An Italian reader's
 * bulletins speak the EEA's scale — 0-20 good to over 100 extremely poor — and a US
 * number on a US scale was a foreign unit on the one tile that most needs no translating.
 */
data class AirQuality(
    val aqiIndex: Int,
    val europeanAqi: Int? = null,
    val scale: AqiScale = AqiScale.US
) {
    /** The index the place reads: the European one only where it is served. */
    val shownIndex: Int get() = if (scale == AqiScale.EUROPEAN) europeanAqi ?: aqiIndex else aqiIndex
}

/**
 * The pollen load classes, as MeteoSwiss publishes them («Threshold values for pollen
 * load classes of allergenic pollen types»): nothing, then low, moderate, high and **very
 * high** — the fifth arrived on 24 set 2026, when the thresholds became per species. Until
 * then every species shared one scale (1/30/100 grains/m³) and the top was «high» for a
 * grass count of 100 and of 1 000 alike.
 */
enum class PollenLevel(val label: String) {
    NONE("None"),
    LOW("Low"),
    MODERATE("Moderate"),
    HIGH("High"),
    VERY_HIGH("Very high")
}

data class PollenReport(
    val grass: PollenLevel,
    val tree: PollenLevel,
    val weed: PollenLevel
)

/**
 * The sun and the moon over the report's day.
 *
 * **Nullable since upstream Fase 16e**, and not for tidiness: these values come from
 * [com.callbackdev.chiaro.domain.sky.AstronomyEngine] now rather than from the
 * provider's daily block, and above the Arctic circle in June there is no sunrise to
 * have. The old type could not say that — it could only carry some other time and
 * let the reader assume it meant something.
 */
data class Astronomical(
    val sunrise: LocalTime?,
    val sunset: LocalTime?,
    val moonPhase: MoonPhase,
    /** Sunset − sunrise; null on the days one of them does not happen. */
    val daylightDuration: Duration?
)

/**
 * `"10h 52m"` — how every surface writes a span of daylight.
 *
 * Lives in the domain rather than next to `weather_data.json`'s builder because it
 * has three readers in two layers now: the JSON, `README.md`'s `## Astronomy`, and
 * the history snapshot that `history.diff` is a diff OF. A second copy of the format
 * is a second answer to "how long was today", which is the one thing the sky module
 * was built not to have.
 */
fun Duration.hhMm(): String = "${toHours()}h ${toMinutesPart()}m"

data class HourlyForecast(
    /**
     * The hour on the city's own clock, which is what every surface prints and what
     * the engines compare against a local `now`.
     *
     * It is **not** the string the provider sent (20 set 2026). Open-Meteo builds its
     * series as `UTC + utc_offset_seconds` with ONE offset for the whole response, so
     * after a DST change its labels drift an hour from the real wall clock; the mapper
     * re-expresses them through [at]. See `ForecastResponseDto.utcOffsetSeconds`.
     *
     * Consequence worth knowing before writing anything that indexes on this: on the
     * day a zone falls back, **two consecutive hours carry the same value** (02:00
     * twice), and on the day it springs forward one is missing. It is a label, not an
     * identity — [at] is the identity.
     */
    val time: LocalDateTime,
    /**
     * The same hour as the moment it actually is (20 set 2026).
     *
     * Unique across the list where [time] is not, so it is what a `LazyRow` key and
     * any other identity must be built from; exact where `time.atZone(zone)` only
     * guesses, since that call has to pick one of the two offsets an ambiguous local
     * hour can wear. Four readers were re-deriving it and now read it: the strip's
     * day/night flag, the arc widget's series, and `RainbowWindow`'s two ends.
     */
    val at: Instant,
    val tempC: Double,
    val condition: WeatherCondition,
    /**
     * Chance of precipitation, 0..100, or **null when the provider did not forecast
     * one for this hour** (Fase 26). It used to be a non-nullable Int that the mapper
     * filled with `0` whenever the field came back null — which is a claim, not a
     * fallback: "no chance of rain" is a forecast, and "we were not told" is not.
     * Probed on twelve places across five continents and never seen null, so this
     * closes a rule rather than a bug; every reader either compares it (where null
     * simply does not meet a threshold) or prints it (where null prints as null).
     */
    val precipChancePct: Int?,
    /**
     * Total cloud cover, 0..100 (upstream Fase 16a). Open-Meteo has been sending it since Fase
     * 13c, where it repairs `weather_code`'s unreliable fog inside the mapper, but it
     * never reached the domain: nothing rendered it and nothing reasoned about it. The
     * sky module does — whether tonight's sunset is worth walking outside for is a
     * statement about this number and almost nothing else — so it stops being a local
     * variable of the fog repair and becomes part of the hour.
     *
     * Rendered nowhere still: `weather_data.json` has no `cloud_cover` key and gains
     * none. The condition emoji already says what the sky looks like.
     *
     * Non-null, and deliberately so. The first draft made it nullable to give the sky
     * verdict's `? unknown` an input that could produce it — but the mapper cannot
     * produce an hour without a cloud cover (the fog repair reads the same column one
     * step earlier and would fail first), so the null would have been a state the type
     * allows and the data never holds. Every reader would then have written `?: 0`,
     * and 0 % cloud is "clear sky": the nullable version was the shortest route to the
     * exact lie it was meant to prevent. The absence 16d actually has to handle is a
     * missing HOUR — an event past the end of [WeatherReport.hourly] — which the list
     * expresses on its own.
     */
    val cloudCoverPct: Int,
    // 24 set 2026 — the rest of an hour, so that the forecast for THIS hour can stand in
    // for a `current` block gone stale ([com.callbackdev.chiaro.domain.CurrentEstimate]),
    // and the headline can see a gale coming. All nullable: a model may lack one, and a
    // cache entry from before carries none. Instant values at [time], except [gustKph],
    // which is the strongest gust of the hour that STARTS at [time] (see the mapper).
    val feelsLikeC: Double? = null,
    val humidityPct: Int? = null,
    val dewPointC: Double? = null,
    val pressureMb: Double? = null,
    val windKph: Double? = null,
    val windDirectionDeg: Int? = null,
    val gustKph: Double? = null,
    val uvIndex: Double? = null,
    val visibilityKm: Double? = null,
    val cloudLayers: CloudLayers? = null,
    // Fase 14.8 (28 Oct 2026): the 0 °C isotherm and the model's own snow line, metres above
    // sea level, instants at [time]; both nullable, since a model may carry neither and a
    // cache entry from before carries none. Read through [snowLine], never on their own.
    val freezingLevelM: Double? = null,
    val snowfallHeightM: Double? = null,
    // 15.10 (29 Oct 2026): what falls in the hour that STARTS at [time], interval values like
    // [precipChancePct] and [gustKph] — the total in mm (rain, showers and the snow's water)
    // and the snowfall in cm, the two the state engine splits the rain from (STATES §1). For
    // the reader's rules on how much falls in the next hours; null where the model or an older
    // cache entry has none, never a zero nobody forecast.
    val precipMm: Double? = null,
    val snowCm: Double? = null,
    /**
     * The convective available potential energy at [time], J/kg (Fase 17.4, 19 nov 2026): an
     * instant, like the temperature. What the air could give a storm, not a storm: the day
     * reads this field for its possible storm ([DailyForecast.possibleStorm],
     * `PossibleStorm.ahead`). The hour's state reads the same CAPE too, from the response and
     * not from here: since Fase 17.6 (19 nov 2026) it decides whether a rain is «Rovesci»
     * (`WeatherStateEngine.SHOWER_CAPE_JKG`); it never makes an hour a storm.
     * Null where the model carries none and in a cache entry from before it was asked for.
     */
    val capeJkg: Double? = null,
    /**
     * What each other model puts in the hour that STARTS at [time], mm (31 dic 2026): votes on whether it rains now
     * ([com.callbackdev.chiaro.domain.RadarNow]), one a witness, `best_match` itself left out. Never printed and never
     * averaged. Empty outside Italy, with no witnesses, or in a cache entry from before their rain was asked for.
     */
    val witnessRainMm: List<Double> = emptyList(),
    /** The hour under way with the now's word on rain in place of its forecast's (31 dic 2026,
     * [com.callbackdev.chiaro.domain.RadarNow]): never set by the mapper, and not in the cache. */
    val saidByNow: Boolean = false
) {
    /**
     * The height above which this hour's precipitation is snow
     * ([SnowLine]): the model's own line where it has one,
     * otherwise the freezing level less 300 m, said to be an estimate; null with neither.
     */
    val snowLine: SnowLine?
        get() = SnowLine.of(snowfallHeightM, freezingLevelM)
}

data class DailyForecast(
    val date: LocalDate,
    val highC: Double,
    val lowC: Double,
    val condition: WeatherCondition,
    /**
     * The day's peak probability of precipitation, **null when the model behind this
     * response does not carry one** — the hourly field has travelled that way since
     * the 6 set 2026 review of the provider's codes, and the daily one used to be
     * coerced to `0`, which is the one value a probability must never be invented as:
     * a zero is a forecast of no rain, and "we were not told" is not that. Null goes
     * all the way to the surfaces, which print absence rather than a number nobody
     * forecast, and the snapshot leaves the key out.
     */
    val precipPct: Int?,
    /**
     * The day's PEAK UV (Open-Meteo `uv_index_max`) — never the instant reading
     * [CurrentConditions.uvIndex]: under a "Today" heading only the maximum says
     * anything, since at 23:52 the current index is 0 whatever the day was (which is
     * exactly what the README used to print). On Today's own details grid the current
     * reading is the value and this rides as a note, which is a different question and
     * `TodayScreen.Details` answers it there.
     *
     * **Null when the model behind this response does not carry one** (20 set 2026).
     * It was coerced to `0` — and a zero UV is not an absence, it is a forecast of a
     * sun that cannot burn, printed under "Nessuna protezione necessaria". The same
     * sentence [precipPct] carries, for the same reason, about the field beside it in
     * the same block.
     *
     * It used to travel with a `uvDescription` label. That was the earlier app's JSON
     * vocabulary — English, never localized, and read by nothing in this app but the
     * test that asserted the mapper had written it, the way `WeatherCondition.description`
     * is (see `WeatherText`'s own note). A nullable index forced the question of what
     * its label should say when there is no index, and the honest answer was that
     * nobody was asking.
     */
    val uvIndexMax: Int?,
    /**
     * How much falls (mm, rain and melted snow together); the snow on its own in cm; the
     * strongest gust in km/h (24 set 2026). Null when the model or the cached response does
     * not carry it — never a zero, which would be a dry, calm day nobody forecast.
     *
     * [precipHours] is over how many hours that amount falls: the hours of the day the
     * model gives an amount to, so the two are one statement (17 nov 2026). Null on a day
     * with no hour the app calls wet: the hours are not said over a strip that draws none.
     * What the amounts mean, a line under them, is the app's reading of the day's hours
     * ([fallHours], [com.callbackdev.chiaro.domain.DayAmounts], 5 dic 2026).
     */
    val precipMm: Double? = null,
    val precipHours: Int? = null,
    val snowCm: Double? = null,
    val gustMaxKph: Double? = null,
    /**
     * The rain alone, in mm: rain and showers, without the snow's water that [precipMm]
     * also carries. What every line that says «di pioggia» prints — 0.4 cm of snow is
     * 0.6 mm of [precipMm], and «0,6 mm di pioggia» over a day of snow was a rain nobody
     * forecast. Null when the response does not split it and the day has snow in it: the
     * total can then not be told apart, and a guess is not a forecast.
     */
    val rainMm: Double? = null,
    /**
     * Where the day's precipitation turns to snow (Fase 14.8, 28 Oct 2026): the lowest
     * [SnowLine] of the day's wet hours, carried **only when
     * the precipitation is material enough to label the day** ([condition] is a wet state),
     * because a line over a rain the app does not believe is a fact about nothing. Null on
     * a dry day, on a day whose model carries neither the line nor the freezing level, and
     * in a cache entry from before. Whether it is worth a row at this place is
     * `SnowLine.matters`'s question, answered where the place's height is at hand.
     */
    val snowLine: SnowLine? = null,
    /**
     * The parts of the day in which a thunderstorm is possible though no hour of it has the
     * provider's code (Fase 17.4, 19 nov 2026, [com.callbackdev.chiaro.domain.PossibleStorm]):
     * an hour with CAPE of 500 J/kg or more over a measurable, probable amount. A possibility,
     * never a state: it does not touch [condition], the hours' states, «Maltempo» or the
     * reader's rules. Empty when nothing is possible beyond what the hours already say, a
     * storm-coded hour included; null when the response carries no CAPE (a cache entry from
     * before, a model without it), where «no storm» would be a forecast nobody made.
     */
    val possibleStorm: List<DayPart>? = null,
    /**
     * How many of the day's hours the app reads as rain and as snow falling (5 dic 2026,
     * [com.callbackdev.chiaro.domain.DayAmounts]): the hours behind [condition], counted on
     * the same hours. [rainMm] and [snowCm] are the model's sums, every hour's amount at any
     * chance; this says how much of them the app believes, so that what a line says the amount
     * means agrees with the icon, the sentence and the strip above it. Null when no hour of the
     * day had a state to read (a date the hourly run does not reach): the amounts then speak
     * as they always did.
     */
    val fallHours: FallHours? = null,
    /**
     * The day's pollen (27 dic 2026), on the day's mean as [WeatherReport.pollen]'s: today and the
     * days the European model reaches, two or three more with the hour of its run. Null beyond, outside Europe, on an empty feed and
     * in a cache entry from before.
     */
    val pollen: PollenReport? = null
)

/**
 * The hours of a day whose state is something falling, by what falls (5 dic 2026): [rain] the
 * liquid, freezing and mixed ones, [snow] the frozen and mixed ones, so that an hour of rain and
 * snow together counts for both. Each hour as it speaks of its day ([WmoCode.ofDay]): a possible
 * shower (1080) is a rain hour, as it is a shower for the day's label; the other possibilities
 * (1061, 1071, 1095) are not something falling and count for neither. [ice] is the freezing ones
 * alone (26 dic 2026): the amount of a rain that freezes says nothing of what it does.
 */
data class FallHours(val rain: Int, val snow: Int, val ice: Int = 0) {
    companion object {
        /** The fall hours of [codes], the day's states; null when none of them is known. */
        fun of(codes: List<Int?>): FallHours? {
            val known = codes.filterNotNull()
            if (known.isEmpty()) return null
            val falling = known.mapNotNull { WmoCode.of(it)?.ofDay?.takeIf { w -> w.isPrecipitation }?.phase }
            return FallHours(
                rain = falling.count { it == WmoCode.Phase.LIQUID || it == WmoCode.Phase.FREEZING || it == WmoCode.Phase.MIXED },
                snow = falling.count { it == WmoCode.Phase.FROZEN || it == WmoCode.Phase.MIXED },
                ice = falling.count { it == WmoCode.Phase.FREEZING }
            )
        }
    }
}

enum class CacheStatus { HIT, MISS }

data class SystemInfo(
    val source: String,
    val lastSync: Instant,
    val cacheStatus: CacheStatus,
    /**
     * The cloud of the report is a mean of models (Fase 18.3, `ModelMean`): true when at least
     * one hour, or the current block, had a witness's cloud in it. False without witnesses —
     * a failed request, a cache entry from before their layers — and the sky is then the one
     * model's, which the page's footer must not claim otherwise.
     */
    val cloudsFromModels: Boolean = false
)

data class WeatherReport(
    val location: Location,
    val current: CurrentConditions,
    val airQuality: AirQuality?,   // air quality API can fail independently of forecast
    val pollen: PollenReport?,     // Open-Meteo pollen coverage is Europe-only
    val astronomical: Astronomical,
    val hourly: List<HourlyForecast>,
    val daily: List<DailyForecast>,
    val systemInfo: SystemInfo,
    /**
     * The next hours a quarter of an hour at a time (17 ott 2026), or null where the app
     * has no 15-minute forecast it can stand behind: outside `NowcastCoverage`, in a cache
     * entry from before it was asked for, or in a series that reads as the hourly one cut
     * in four. Defaulted, like every field this class gained after its first release.
     */
    val nowcast: Nowcast? = null,
    /**
     * Today's hours already over, in order, on the place's calendar (23 nov 2026): the rows
     * of the response from the place's midnight up to the hour [hourly] starts at, with the
     * state the engine read for each of them, exactly as an hour ahead gets its own. They are
     * what the models said for those hours (Open-Meteo serves an hour gone by from the latest
     * run that covered it, a few hours ahead at most), not what happened: the ribbon walks
     * them as an estimate and says so. Apart from [hourly] because `hourly[0]` is the hour we
     * are in by contract, and every engine reads it that way. [com.callbackdev.chiaro.domain.WeatherRecency]
     * moves an hour here when it ends and drops what is not today's, so the list is a day at
     * most and nothing of it is stored: it is read off the cached response.
     */
    val hoursSoFar: List<HourlyForecast> = emptyList()
)

/**
 * One quarter of an hour of forecast (17 ott 2026): what falls in it, as the model
 * computes it every fifteen minutes. [precipMm] is the total, rain, showers and the
 * snow's water together, like the hours' own; [snowCm] is null when the response does not
 * carry the snow, and then the phase is read from the temperature, as an hour's is.
 */
data class QuarterHour(
    /** When the quarter starts; it ends [LENGTH] later. */
    val start: Instant,
    val precipMm: Double,
    val snowCm: Double?
) {
    val end: Instant get() = start.plus(LENGTH)

    companion object {
        val LENGTH: Duration = Duration.ofMinutes(15)
    }
}

/** The quarters of the hours ahead, in order and without gaps. */
data class Nowcast(val quarters: List<QuarterHour>)
