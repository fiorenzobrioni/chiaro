package com.callbackdev.chiaro.domain

/**
 * The WMO weather interpretation codes Open-Meteo serves, and everything the app
 * decides from one — the single table (24 set 2026, the engine review's suggestion 1).
 *
 * Until this file the vocabulary lived in five places that had to agree by hand: the
 * mapper's `HazardCodes` and `FogCodes`, `AlertEngine.SevereCodes`, the Today headline's
 * `WET_CODES`/`SNOW_CODES`/`FOG_CODES`, and the two `when` tables that pick a word and an
 * icon. They did agree, which is exactly why the one thing none of them said went
 * unnoticed: **the WMO number is not an order of severity**. The day's label took the
 * `max()` of its wet hours, and 80 (a slight shower) outranks 75 (heavy snow), 85 outranks
 * 82, 71 outranks 65 — a day of heavy snow with one shower at five o'clock printed
 * «Rovesci». Severity is now a column of its own, next to the phase that keeps snow and
 * rain from being compared as if they were the same thing.
 *
 * **What a code means depends on the model that wrote it**, and the response does not say
 * which model that was. For the DWD ICON family Open-Meteo relays the model's own `ww`;
 * for every other model it derives the code itself (`WeatherCode.calculate` upstream,
 * read 24 set 2026): drizzle is then any precipitation under 1.3 mm/h, 82 is ≥ 7.6 mm/h
 * — the same floor as 65 —, 96 is a thunderstorm whose score passes 85, and 99 and
 * hail are never produced at all. The words the app prints for a code (see
 * [ConditionWord]) are chosen to be true under both readings.
 *
 * **Since 25 set 2026 the table is also the vocabulary of [WeatherStateEngine]**, which
 * derives an hour's state from the physical fields instead of relaying the code. That
 * added two WMO codes Open-Meteo never serves but the engine can honestly write — 68 and
 * 69, rain and snow together (WMO 4677) — and three states that are the app's own and
 * carry numbers above 1000 so they can never be mistaken for a code a provider sent:
 * precipitation that is likely without any amount in the hour (1061, 1071), and a
 * thunderstorm with no measurable rain in its hour (1095). Since 17 nov 2026 a fourth, a sky
 * no WMO code names: a sky covered by a veil of high cloud that takes less than half of the
 * sun's light (1003, [VEILED]). Since 6 dic 2026 a fifth, a light shower the ensemble does not
 * call likely (1080, [SHOWERS_POSSIBLE]): a possibility of the hour, a shower of the day. Since 31 dic
 * 2026 the rain and the snow most models do not have (1062, 1072), on the same terms.
 */
enum class WmoCode(
    val code: Int,
    val word: ConditionWord,
    val phase: Phase,
    /**
     * How much the code weighs when one of them has to speak for a whole day. Equal
     * values are the same intensity in two shapes — steady rain and a shower of the
     * same millimetres, snow and a snow shower — and the day's own hours break the tie.
     * Hazards first, then snow over rain of the same grade (it closes more roads), then
     * the intensity ladder, then fog, then the sky.
     *
     * The skies climb by the light they take (17 nov 2026, when [VEILED] joined them): clear,
     * mostly clear, veiled, partly cloudy, overcast. A veil sits under «partly cloudy» because
     * under it the satellite sees the sun dominate more often: in 73% of the veiled daylight
     * hours of October 2026, against 58% of the covered hours worded «partly cloudy»
     * (`tools/analyze_against_metar.py --veiled`, `docs/STATES.md` §3, rule 6). The numbers are not on disk — the history stores the
     * word's [ConditionWord.id] — so they could be renumbered to make room.
     */
    val severity: Int,
    /** The class of «Maltempo» this code belongs to, or null when it is not one. */
    val hazard: AlertEngine.SevereBucket?,
    /**
     * A state of possibility, not of fact: precipitation the hour may bring and the app cannot
     * say it brings — the ensemble makes it likely where the model has none to measure (1061,
     * 1071), or the model's light shower is one the ensemble does not call likely (1080). It
     * has a phase — the headline still says snow or rain from it — but it is not
     * [isPrecipitation]: nothing is falling that the app could say is falling, so it never
     * makes «it is raining now» and draws no rain. What it says of its day is [ofDay].
     */
    val likely: Boolean = false
) {
    CLEAR(0, ConditionWord.CLEAR, Phase.NONE, 0, null),
    MAINLY_CLEAR(1, ConditionWord.MOSTLY_CLEAR, Phase.NONE, 1, null),
    PARTLY_CLOUDY(2, ConditionWord.PARTLY_CLOUDY, Phase.NONE, 3, null),
    OVERCAST(3, ConditionWord.OVERCAST, Phase.NONE, 4, null),
    FOG(45, ConditionWord.FOG, Phase.NONE, 10, null),
    /**
     * Listed in Open-Meteo's enum and never derived by it; only a relayed `ww` carries it.
     * [WeatherStateEngine] writes it for fog at or below 0 °C (25 set 2026): the droplets
     * are supercooled and freeze on what they touch, which is what «nebbia gelata» means.
     */
    RIME_FOG(48, ConditionWord.FREEZING_FOG, Phase.NONE, 11, null),

    DRIZZLE_LIGHT(51, ConditionWord.DRIZZLE, Phase.LIQUID, 20, null),
    DRIZZLE_MODERATE(53, ConditionWord.DRIZZLE, Phase.LIQUID, 21, null),
    DRIZZLE_DENSE(55, ConditionWord.DRIZZLE, Phase.LIQUID, 22, null),
    FREEZING_DRIZZLE_LIGHT(56, ConditionWord.FREEZING_DRIZZLE, Phase.FREEZING, 70, AlertEngine.SevereBucket.ICE),
    FREEZING_DRIZZLE_DENSE(57, ConditionWord.FREEZING_DRIZZLE, Phase.FREEZING, 72, AlertEngine.SevereBucket.ICE),

    RAIN_SLIGHT(61, ConditionWord.RAIN_LIGHT, Phase.LIQUID, 30, null),
    RAIN_MODERATE(63, ConditionWord.RAIN, Phase.LIQUID, 40, null),
    RAIN_HEAVY(65, ConditionWord.RAIN_HEAVY, Phase.LIQUID, 60, AlertEngine.SevereBucket.RAIN),
    FREEZING_RAIN_LIGHT(66, ConditionWord.FREEZING_RAIN, Phase.FREEZING, 80, AlertEngine.SevereBucket.ICE),
    FREEZING_RAIN_HEAVY(67, ConditionWord.FREEZING_RAIN, Phase.FREEZING, 82, AlertEngine.SevereBucket.ICE),

    /** Rain and snow in the same hour, both measurable (WMO 4677: 68 slight, 69 moderate
     * or heavy). Never served by Open-Meteo; written by [WeatherStateEngine]. */
    RAIN_AND_SNOW_LIGHT(68, ConditionWord.RAIN_AND_SNOW, Phase.MIXED, 36, null),
    RAIN_AND_SNOW(69, ConditionWord.RAIN_AND_SNOW, Phase.MIXED, 52, null),

    SNOW_SLIGHT(71, ConditionWord.SNOW_LIGHT, Phase.FROZEN, 35, null),
    SNOW_MODERATE(73, ConditionWord.SNOW, Phase.FROZEN, 50, null),
    SNOW_HEAVY(75, ConditionWord.SNOW_HEAVY, Phase.FROZEN, 65, AlertEngine.SevereBucket.SNOW),
    SNOW_GRAINS(77, ConditionWord.SNOW_GRAINS, Phase.FROZEN, 33, null),

    SHOWERS_SLIGHT(80, ConditionWord.SHOWERS, Phase.LIQUID, 30, null),
    SHOWERS_MODERATE(81, ConditionWord.SHOWERS, Phase.LIQUID, 40, null),
    SHOWERS_HEAVY(82, ConditionWord.SHOWERS_HEAVY, Phase.LIQUID, 60, AlertEngine.SevereBucket.RAIN),
    SNOW_SHOWERS_SLIGHT(85, ConditionWord.SNOW_SHOWERS, Phase.FROZEN, 35, null),
    SNOW_SHOWERS_HEAVY(86, ConditionWord.SNOW_SHOWERS, Phase.FROZEN, 65, AlertEngine.SevereBucket.SNOW),

    THUNDERSTORM(95, ConditionWord.THUNDERSTORM, Phase.LIQUID, 90, AlertEngine.SevereBucket.THUNDER),
    THUNDERSTORM_STRONG(96, ConditionWord.THUNDERSTORM_STRONG, Phase.LIQUID, 95, AlertEngine.SevereBucket.THUNDER),
    THUNDERSTORM_SEVERE(99, ConditionWord.THUNDERSTORM_STRONG, Phase.LIQUID, 96, AlertEngine.SevereBucket.THUNDER),

    // The app's own states (25 set 2026, [WeatherStateEngine]). Numbers above 1000: no
    // provider writes them, and a reader of a stored code can tell the two apart.

    /**
     * A covered sky that keeps its sun (17 nov 2026): cloud cover at 80% or more, of which
     * less than half of the light is taken — a veil of high cloud, the cirrostratus of a
     * milky sky with shadows on the ground. Written by [WeatherStateEngine.skyOf] (rule 6),
     * day and night; before it, these hours said «Quasi sereno» under a sky with no gap in it.
     */
    VEILED(1003, ConditionWord.VEILED, Phase.NONE, 2, null),

    /** Likely rain with no amount in the hour: the ensemble at ≥ 60%, the model dry. */
    RAIN_LIKELY(1061, ConditionWord.RAIN_LIKELY, Phase.LIQUID, 15, null, likely = true),

    /** The same for snow. */
    SNOW_LIKELY(1071, ConditionWord.SNOW_LIKELY, Phase.FROZEN, 16, null, likely = true),

    /**
     * Rain the place's own model has in the hour and most of the others do not (31 dic 2026, [HourVotes], `docs/STATES.md` §3, rule 3b): it
     * has an amount, unlike a [RAIN_LIKELY] hour, and something falls in about one such hour in four. The same word and drawing as that
     * one, a possibility of its hour, and a rain of its day ([ofDay]).
     */
    RAIN_POSSIBLE(1062, ConditionWord.RAIN_LIKELY, Phase.LIQUID, 15, null, likely = true),

    /** The same for snow. */
    SNOW_POSSIBLE(1072, ConditionWord.SNOW_LIKELY, Phase.FROZEN, 16, null, likely = true),

    /**
     * A light shower (under 2.5 mm/h) at a chance under 60% (6 dic 2026, `docs/STATES.md` §3,
     * rule 3, and §11, «Possible showers»): the model has the rain, the ensemble does not call
     * it likely, and the airports saw rain in that hour about one time in three (34%), as often
     * as in a [RAIN_LIKELY] hour and less than in the other showers (58%). A shower is right
     * about its day and wrong about its hour: an hour of the possibility, a shower of the day
     * ([ofDay]).
     */
    SHOWERS_POSSIBLE(1080, ConditionWord.SHOWERS_POSSIBLE, Phase.LIQUID, 15, null, likely = true),

    /**
     * A thunderstorm code over an hour with no measurable rain: Open-Meteo derives 95 from
     * CAPE before it looks at precipitation, so a storm can be forecast in a dry hour. Still
     * a «Maltempo» hazard — the engine may remove a distortion, never a warning — but drawn
     * without rain and worded as a possibility.
     */
    THUNDERSTORM_POSSIBLE(1095, ConditionWord.THUNDERSTORM_POSSIBLE, Phase.NONE, 89, AlertEngine.SevereBucket.THUNDER);

    /**
     * What is falling, if anything. Drizzle, rain, showers and thunderstorms are
     * [LIQUID]; the freezing codes are their own phase because they are ice on the
     * ground whatever the amount; snow, snow grains and snow showers are [FROZEN]; rain
     * and snow together are [MIXED].
     */
    enum class Phase { NONE, LIQUID, FREEZING, FROZEN, MIXED }

    val isPrecipitation: Boolean get() = phase != Phase.NONE && !likely

    /**
     * What the hour says of its DAY (6 dic 2026): itself, except the three possibilities, [SHOWERS_POSSIBLE] first, which is a
     * shower of the day. The model places a shower in the day better than in the hour: against
     * the METARs of 26 European airports, the days whose label these hours alone make «Rovesci»
     * saw rain on 45 of 52 (87%; 9 of 10 in the Po valley, 14 of 20 in the rest of Italy, all 22
     * in the rest of Europe), while their hours saw it one time in three. So the day's label,
     * its amounts, its snow line and
     * whether the day is dry read the hour as the shower it is; the hour's icon, its word and
     * the present read the possibility. A likely hour with no amount (1061, 1071) stays what it
     * is: the day has no rain of it to count.
     */
    val ofDay: WmoCode
        get() = when (this) {
            SHOWERS_POSSIBLE -> SHOWERS_SLIGHT
            // Counted in their day they make its label better, 61% of the rainy days seen against 53% (31 dic 2026).
            RAIN_POSSIBLE -> RAIN_SLIGHT
            SNOW_POSSIBLE -> SNOW_SLIGHT
            else -> this
        }
    val isFog: Boolean get() = word == ConditionWord.FOG || word == ConditionWord.FREEZING_FOG
    val isSnow: Boolean get() = phase == Phase.FROZEN

    companion object {
        private val byCode: Map<Int, WmoCode> = entries.associateBy { it.code }

        /** The entry for [code], or null for a number Open-Meteo does not serve. */
        fun of(code: Int): WmoCode? = byCode[code]

        /**
         * Whether [code] is precipitation of any kind. A number outside the table is
         * not: nobody forecast anything falling, and "unknown" is not "wet".
         */
        fun isPrecipitation(code: Int): Boolean = of(code)?.isPrecipitation == true

        /** Whether an hour of [code] counts as something falling for its day ([ofDay]). */
        fun fallsInDay(code: Int): Boolean = of(code)?.ofDay?.isPrecipitation == true
        fun isFog(code: Int): Boolean = of(code)?.isFog == true
        fun isSnow(code: Int): Boolean = of(code)?.isSnow == true
    }
}

/**
 * The words the reader sees for a condition, one per string resource: several codes
 * share a word (51/53/55 are all «Pioviggine»).
 *
 * [id] is the word's stable name. History commits carried it from 24 set to 23 nov 2026,
 * for «What changed», which compared days by word; that section left the app, and the
 * commits keep only today's high since. [UNKNOWN] is what a number outside the table maps
 * to, never a guess at the nearest code.
 */
enum class ConditionWord(val id: String) {
    CLEAR("clear"),
    MOSTLY_CLEAR("mostly_clear"),
    PARTLY_CLOUDY("partly_cloudy"),
    OVERCAST("overcast"),
    FOG("fog"),
    DRIZZLE("drizzle"),
    FREEZING_DRIZZLE("freezing_drizzle"),
    RAIN_LIGHT("rain_light"),
    RAIN("rain"),
    RAIN_HEAVY("rain_heavy"),
    FREEZING_RAIN("freezing_rain"),
    SNOW_LIGHT("snow_light"),
    SNOW("snow"),
    SNOW_HEAVY("snow_heavy"),
    SNOW_GRAINS("snow_grains"),
    SHOWERS("showers"),
    SHOWERS_HEAVY("showers_heavy"),
    SNOW_SHOWERS("snow_showers"),
    THUNDERSTORM("thunderstorm"),
    /** 96 and 99. Not «with hail»: see [WmoCode] — outside the ICON family no model says so. */
    THUNDERSTORM_STRONG("thunderstorm_strong"),
    UNKNOWN("unknown"),
    // 25 set 2026, the states of [WeatherStateEngine]. Appended, so every id above keeps
    // its place: they are on disk in the history.
    FREEZING_FOG("freezing_fog"),
    RAIN_AND_SNOW("rain_and_snow"),
    RAIN_LIKELY("rain_likely"),
    SNOW_LIKELY("snow_likely"),
    THUNDERSTORM_POSSIBLE("thunderstorm_possible"),
    // 17 nov 2026, the veiled sky. Appended for the same reason.
    VEILED("veiled"),
    // 6 dic 2026, the possible shower. Appended for the same reason.
    SHOWERS_POSSIBLE("showers_possible");

    companion object {
        fun of(code: Int): ConditionWord = WmoCode.of(code)?.word ?: UNKNOWN
    }
}
