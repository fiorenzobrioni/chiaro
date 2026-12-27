package com.callbackdev.chiaro.domain

import com.callbackdev.chiaro.domain.model.DailyForecast
import com.callbackdev.chiaro.domain.model.FallHours
import com.callbackdev.chiaro.domain.model.HourlyForecast
import com.callbackdev.chiaro.domain.model.WeatherCondition
import kotlin.math.roundToInt

/**
 * Today's row as the rest of the day (committente, 23 nov 2026, `docs/STATES.md` §6): what
 * the row says — its icon and word, its chance, and the facts it opens on — is read from the
 * hours still ahead, by the day's own rules ([DayLabel]); its high and low stay the whole
 * day's, because its bar wears «now» on that range.
 *
 * Why: Paris, 23 nov 2026 at 09:30. It rained from midnight to six, 1.2 mm, and from there the
 * day opened into sun. The row said «Pioggia» over a ribbon of sun drawn from now on: an icon
 * about hours nobody can still go out in, under a band about the ones they can. Apple's
 * forecast data carry the same split (a day's forecast and the rest of today's, WeatherKit's
 * `restOfDayForecast`), and the same complaint is made of its app's daily icon: rain at
 * night, sun all day, a rain icon.
 *
 * Read when the page is looked at, never when the forecast is fetched: [hours] are the
 * report's hours as `WeatherNow` prepared them, the first being the one now is in. The day in
 * the report stays the provider's whole day, which is what the reader's rules
 * and the summaries compare and read.
 */
object RestOfDay {

    /**
     * The code a row of the week draws (committente, 26 dic 2026): the day's rules on the hours a
     * reader is up for, from six to midnight, out of the hours its strip shows. A day starts at
     * midnight, and one hour of freezing drizzle at 00:00 was the icon of a Sunday of fog and
     * cloud. On a day ahead of 26 airports, one wet icon in ten came only from hours before six
     * (106 of 1 085), and on six in ten of those days nothing fell from six to ten in the evening;
     * a storm said only for the night was heard from six on 6 times in 50, against 113 in 173.
     *
     * The drawing alone: the day's state ([DailyForecast.condition]) keeps its night, and with it
     * what the day's sentence, the next rain, the amounts, the summaries and the rules read. Null
     * with no hour from six on, and the row draws the state.
     */
    fun icon(hours: List<HourlyForecast>, daylight: (HourlyForecast) -> Boolean): Int? =
        label(fromSix(hours), daylight)

    /**
     * The chance of rain the row prints beside [icon] (committente, 26 dic 2026, after the review of the
     * icon and the sentences): the highest of the same hours, from six on. Until then it was the whole
     * day's, the night's only mark on the closed row, and a sun wore «90%»: on the days ahead of 26
     * airports whose icon was a sky and whose chance was a half or more, 139 of 382 took it from the
     * hours before six alone. The day's own chance ([DailyForecast.precipPct]) keeps the night, for the
     * summaries and the rules. [day]'s where no hour starts from six on; null where none of them has one.
     *
     * [near], today and tomorrow, adds the model's vote (27 dic 2026, `docs/STATES.md` §6): a day can
     * get wet in any of its hours, so the highest of them is the least the day can be, not what it is.
     * Where one of those hours is wet by the state engine's own rule 3 — a measurable amount at
     * [WeatherStateEngine.PROBABLE_PCT] or more — the chance is halfway between the highest and a
     * certainty: the ensemble has one vote, the model that rains the other. From the third day the
     * model's own hour is right too much less often to have one.
     */
    fun chancePct(day: DailyForecast, hours: List<HourlyForecast>, near: Boolean): Int? {
        val awake = fromSix(hours)
        if (awake.isEmpty()) return day.precipPct
        val highest = awake.mapNotNull { it.precipChancePct }.maxOrNull() ?: return null
        val wet = near && awake.any { hour ->
            hour.precipMm?.let(WeatherStateEngine::measurable) == true &&
                (hour.precipChancePct ?: 0) >= WeatherStateEngine.PROBABLE_PCT
        }
        return if (wet) ((highest + 100) / 2.0).roundToInt() else highest
    }

    /**
     * Whether the day [icon] reads is an open one (committente, 26 dic 2026, the second pass of the
     * review): at least half of its hours of light have no closed sky, no fog and nothing falling. A
     * storm of such a day is drawn with the sun behind its cloud: on the days ahead of 26 airports
     * whose icon was a storm, 117 of 171 were open, and the closed cloud said a day of storm of a
     * sunny one with an hour of it. Its rain is drawn as a shower for the same reason: 83 of 434 days
     * of rain or drizzle were open, and 5 of 53 of snow. False with no hour of light left.
     */
    fun open(hours: List<HourlyForecast>, daylight: (HourlyForecast) -> Boolean): Boolean {
        val lit = fromSix(hours).filter(daylight)
        val clear = lit.count { hour ->
            WmoCode.of(hour.condition.wmoCode)?.let {
                it.phase == WmoCode.Phase.NONE && it.hazard == null && !it.isFog && it != WmoCode.OVERCAST
            } == true
        }
        return lit.isNotEmpty() && clear * 2 >= lit.size
    }

    /**
     * The day's strongest gust from six on, where it is a gale at the place ([AlertEngine.windGustBar],
     * the «Maltempo» of the wind): the closed row marks it, because no icon says it and a gale stood
     * under a sun (committente, 26 dic 2026). Null under the bar, or with no gust forecast.
     */
    fun galeKph(hours: List<HourlyForecast>, elevationM: Double?): Double? =
        fromSix(hours).filter { AlertEngine.isWind(it, elevationM) }.mapNotNull { it.gustKph }.maxOrNull()

    private fun fromSix(hours: List<HourlyForecast>): List<HourlyForecast> =
        hours.filter { DayPart.of(it.time) != DayPart.NIGHT }

    private fun label(hours: List<HourlyForecast>, daylight: (HourlyForecast) -> Boolean): Int? = DayLabel.of(
        hours.map {
            DayLabel.Hour(
                code = it.condition.wmoCode,
                precipitationMm = it.precipMm,
                chancePct = it.precipChancePct,
                daylight = daylight(it),
                cloudCoverPct = it.cloudCoverPct,
                layers = it.cloudLayers
            )
        },
        fallback = null
    )

    /**
     * [day] as its remaining [hours] say it (in order, the day's own, the first the one now
     * is in), [daylight] telling which of them have the sun up. [day] itself when no hour is
     * left to read: a row is never emptied of what the provider said.
     */
    fun of(day: DailyForecast, hours: List<HourlyForecast>, daylight: (HourlyForecast) -> Boolean): DailyForecast {
        if (hours.isEmpty()) return day
        val code = label(hours, daylight) ?: day.condition.wmoCode
        // The hours that fall for the day, a possible shower among them ([WmoCode.ofDay]).
        val wet = hours.filter { WmoCode.fallsInDay(it.condition.wmoCode) }
        val amounts = hours.mapNotNull { it.precipMm }
        val snow = hours.mapNotNull { it.snowCm }
        // The rain alone, as the day's own line prints it: each hour's total less its snow's
        // water. An hour that has an amount and no snow number cannot be split, and the rain is
        // then not said rather than guessed.
        val unsplit = hours.any { (it.precipMm ?: 0.0) > 0.0 && it.snowCm == null }
        val rain = if (amounts.isEmpty() || unsplit) null else hours.sumOf { hour ->
            val mm = hour.precipMm ?: 0.0
            (mm - (hour.snowCm ?: 0.0) / WeatherStateEngine.SNOW_CM_PER_MM).coerceAtLeast(0.0)
        }
        return day.copy(
            condition = WeatherCondition(code),
            precipPct = hours.mapNotNull { it.precipChancePct }.maxOrNull(),
            uvIndexMax = hours.mapNotNull { it.uvIndex }.maxOrNull()?.roundToInt(),
            precipMm = amounts.takeIf { it.isNotEmpty() }?.sum(),
            // Over how many hours the amount falls, and only on a rest of the day the strip
            // draws rain in (the mapper's own rule for the whole day).
            precipHours = if (wet.isEmpty()) null else hours.count { (it.precipMm ?: 0.0) > 0.0 },
            snowCm = snow.takeIf { it.isNotEmpty() }?.sum(),
            gustMaxKph = hours.mapNotNull { it.gustKph }.maxOrNull(),
            rainMm = rain,
            // The lowest line of the wet hours, and only under a label that says something falls.
            snowLine = if (WmoCode.of(code)?.isPrecipitation != true) null else SnowLine.lowest(
                wet.mapNotNull { SnowLine.of(it.snowfallHeightM, it.freezingLevelM) }
            ),
            // What the amounts above mean is read on the same hours (5 dic 2026, [DayAmounts]).
            fallHours = FallHours.of(hours.map { it.condition.wmoCode })
        )
    }
}
