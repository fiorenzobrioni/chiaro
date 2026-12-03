package com.callbackdev.chiaro.domain

import com.callbackdev.chiaro.domain.model.HourlyForecast
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/**
 * The morning's frost (Fase 19.2, 1 dic 2026; `docs/STATES.md` §6, «The morning's frost»):
 * whether a night freezes the ground, and so whitens a car's glass, when the air above it may
 * stay over zero. **A statement about a night, never a state**: it is no hour's icon or word,
 * not the day's label, not a hazard. Until 19.2 the app's only answer to «will I have to scrape
 * the windscreen?» was the air at 2 m at 0 °C or less, which a clear, calm night beats by
 * several degrees: the ground radiates its heat to a cloudless sky and, with no wind to mix the
 * air, freezes under an air at +3 °C.
 *
 * **The rule**: in some hour of the night the air less [CLEAR_CALM_DROP_C] degrees of clear,
 * calm sky is at 0 °C or less — `t − 6 × (1 − cover/100) × calm ≤ 0`, where calm is 1 in a
 * wind of [CALM_KPH] or less and 0 above it, and the cover is the hour's as the app has it, the
 * mean of three models (STATES rule 6). A freezing air is always a frosty night (the rule at any
 * sky); the drop only adds nights to it, never takes one away.
 *
 * **Measured** (`tools/measure_frost.py`, `tools/analyze_frost.py`; STATES §11, «The morning's
 * frost»): the forecast as the app reads it — `best_match`'s air and wind, the cover of three
 * models — against the ground MeteoSwiss observes (the air at 5 cm over grass, the hour's
 * minimum) at 27 stations, the winter 2025-26 to choose the rule and the autumn 2026 to check
 * it. At the edge of the Po plain (Insubria) the air at 0 °C saw one frozen night in four
 * (Heidke 0.29) in the winter and one in eight (0.17) in the autumn; this rule sees two in three
 * in the winter (0.60) and one in two in the autumn (0.54), and said the evening before it
 * holds (0.57, 0.55). The ground is not the glass: the glass of a car is a little warmer than
 * the grass, and the rule says the frost a little less often than the ground freezes (bias 0.86
 * on the winter's plain and valleys).
 */
object MorningFrost {

    /**
     * How far under the air a clear, calm night takes the ground, °C, on the cover of three
     * models. On the winter's plain and valleys 5, 6 and 7 score the same (Heidke 0.63–0.64), 4
     * and 8 less, 0 — the air alone, the app's answer until 19.2 — 0.38; on the autumn the rule
     * did not see, 5 falls away in Insubria (0.48) where 6 holds (0.54). Six (committente, 2 dic
     * 2026): as good or better than 5 everywhere but the mountains' winter (0.71 against 0.73),
     * and still under the ground's frequency, as the glass is (7 says it as often as the ground
     * freezes). Five on `best_match`'s own cover, where it was first chosen: the mean of three
     * models is rarely a cloudless sky, and a clear night reads a little greyer in it.
     */
    const val CLEAR_CALM_DROP_C = 6.0

    /**
     * The calm in which the ground cools under the air: the wind of the fog's own calm
     * ([WeatherStateEngine.FOG_CALM_KPH], about the 7 knots the US National Weather Service puts
     * between radiation fog and the wind that mixes it away), one physics for both. Any cap from
     * 10 km/h up scores within 0.01 of none.
     */
    const val CALM_KPH = WeatherStateEngine.FOG_CALM_KPH

    /** The night starts at this hour of the evening before… */
    val EVENING: LocalTime = LocalTime.of(18, 0)

    /** …and ends at this hour of its morning, where «by morning» has always ended for the
     * frost sentence: past it the sun has had its say. */
    val MORNING: LocalTime = LocalTime.of(10, 0)

    /**
     * A night that freezes the ground. [from] is its first frosty hour; [peak] is the hour in
     * which the rule finds the ground coldest, whose air, cover and wind are the arithmetic a
     * screen prints beside the frost («aria a +1°, sereno, vento calmo») — never the ground's
     * own number, which the rule estimates and nobody measured as a number. [lowC] is the
     * coldest air of the night, and [airFreezes] says whether the air itself reaches 0 °C or
     * less: the frost the app has always said («Gelo verso le…»).
     */
    data class Night(
        val morning: LocalDate,
        val from: LocalDateTime,
        val peak: HourlyForecast,
        val lowC: Double,
        val airFreezes: Boolean
    )

    /**
     * Whether an hour freezes the ground: its air less the drop its sky and wind allow at 0 °C
     * or less. A wind the model did not give is no calm: the hour then freezes only by its air.
     */
    fun freezes(hour: HourlyForecast): Boolean = groundOf(hour) <= 0.0

    /**
     * The rule's own reading of the hour, °C: the air less the drop. For ordering hours inside
     * the rule only; it is not a temperature to show.
     */
    private fun groundOf(hour: HourlyForecast): Double {
        val calm = hour.windKph?.let { it <= CALM_KPH } ?: false
        val clear = 1.0 - hour.cloudCoverPct.coerceIn(0, 100) / 100.0
        return hour.tempC - if (calm) CLEAR_CALM_DROP_C * clear else 0.0
    }

    /** Whether [time] falls in a night as the rule reads it, from [EVENING] to [MORNING]. */
    fun isNight(time: LocalDateTime): Boolean =
        !time.toLocalTime().isBefore(EVENING) || time.toLocalTime().isBefore(MORNING)

    /**
     * Whether the ground freezes in [hour], at any time of the day (19.3, the rules'
     * `next_Nh.frost`): at night the rule, by day the air alone. A clear, calm afternoon at
     * +3 °C is not a frosty one: the drop is the night sky's, and the sun has had its say.
     */
    fun frosty(hour: HourlyForecast): Boolean =
        if (isNight(hour.time)) freezes(hour) else hour.tempC <= 0.0

    /** The morning the night in progress or the next one ends on, seen at [now]. */
    fun nextMorning(now: LocalDateTime): LocalDate =
        if (now.toLocalTime().isBefore(MORNING)) now.toLocalDate() else now.toLocalDate().plusDays(1)

    /**
     * The night ending on [morning], read on the [rows] that start inside it — from [EVENING]
     * the day before to [MORNING] — and, with [from], only on those not over at [from]: at
     * 07:00 a frost forecast for 05:00 has happened or not, and is not news. Null when no hour
     * read freezes, and when there is no hour to read.
     */
    fun night(rows: List<HourlyForecast>, morning: LocalDate, from: LocalDateTime? = null): Night? {
        val start = morning.minusDays(1).atTime(EVENING)
        val end = morning.atTime(MORNING)
        val hours = rows.filter {
            !it.time.isBefore(start) && it.time.isBefore(end) &&
                (from == null || it.time.plusHours(1).isAfter(from))
        }
        val first = hours.firstOrNull(::freezes) ?: return null
        val lowC = hours.minOf { it.tempC }
        return Night(
            morning = morning,
            from = first.time,
            peak = hours.minBy(::groundOf),
            lowC = lowC,
            airFreezes = lowC <= 0.0
        )
    }

    /** What is still to say at [now]: the rest of the night in progress, or the next one. */
    fun ahead(rows: List<HourlyForecast>, now: LocalDateTime): Night? =
        night(rows, nextMorning(now), from = now)
}
