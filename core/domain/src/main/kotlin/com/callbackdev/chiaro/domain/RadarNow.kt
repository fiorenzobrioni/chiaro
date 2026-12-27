package com.callbackdev.chiaro.domain

import com.callbackdev.chiaro.domain.model.City
import com.callbackdev.chiaro.domain.model.WeatherCondition
import com.callbackdev.chiaro.domain.model.WeatherReport
import java.time.Duration
import java.time.Instant

/**
 * What the Protezione Civile's radar saw around a place, in the last image (27 dic 2026).
 *
 * @property at when the image is of.
 * @property hereMmPerHour the rain on the place's own square kilometre; null where not seen.
 * @property nearMmPerHour the heaviest within the five kilometres around it.
 */
data class RadarSight(val at: Instant, val hereMmPerHour: Double?, val nearMmPerHour: Double)

/** What the radar did to the hero, and of when: carried by the conditions it touched. */
data class RadarReading(val at: Instant, val effect: Effect) {
    enum class Effect {
        /** Radar and model agree on whether something falls. */
        AGREES,

        /** It rains and the model did not have it. */
        RAIN,

        /** The model had something falling and nothing is. */
        DRY
    }
}

/**
 * «Is it raining now?», answered by the radar where there is one (committente, 27 dic 2026;
 * `docs/STATES.md` §5 and §11, «Raining now»; `PLANNING.md`, «Il radar nell'app»).
 *
 * The rule is the one that was measured, and nothing past it: it rains when the heaviest of the five
 * kilometres around the place is [WET_MM_PER_HOUR] or more, it does not when it is less, and where
 * the radar does not see the place the model's word stands. On 24 Italian airports, August and
 * December 2025: right 70% of the times it says rain against 59%, and 72% of the rains seen against 55%.
 *
 * Only the hero's now: not an hour, not the day, not a notification. And a danger the model has now, a
 * storm or a freezing rain, is not taken away: the bar was measured on whether something falls, and
 * a freezing drizzle is what a radar hears least.
 */
object RadarNow {

    /** Chosen on June, July, October and November 2025 among four bars and five ways of looking. */
    const val WET_MM_PER_HOUR = 0.5

    /** Measured with images 10 and 20 minutes old; past this it is no longer that rule. */
    val MAX_AGE: Duration = Duration.ofMinutes(25)

    /** The mosaic is Italy's. */
    fun covers(city: City): Boolean = city.countryCode.equals("IT", ignoreCase = true)

    /** [report], already prepared for [now] ([WeatherNow]), with the radar's word on its conditions. */
    fun apply(report: WeatherReport, sight: RadarSight?, now: Instant): WeatherReport {
        if (sight == null || Duration.between(sight.at, now) > MAX_AGE) return report
        val current = report.current
        val code = current.condition.wmoCode
        val modelWet = WmoCode.isPrecipitation(code)
        val radarWet = sight.nearMmPerHour >= WET_MM_PER_HOUR
        val effect = when {
            radarWet == modelWet || modelWet && isDanger(code) -> RadarReading.Effect.AGREES
            radarWet -> RadarReading.Effect.RAIN
            else -> RadarReading.Effect.DRY
        }
        val reading = RadarReading(sight.at, effect)
        if (effect == RadarReading.Effect.AGREES) return report.copy(current = current.copy(radar = reading))
        // How hard is read on the place itself, never on the heaviest of what is near it; at the least
        // what the bar says, because the rule has just called it wet.
        val rate = if (radarWet) maxOf(sight.hereMmPerHour ?: 0.0, WET_MM_PER_HOUR) else 0.0
        val state = WeatherStateEngine.state(
            WeatherStateEngine.Hour(
                providerCode = WmoCode.OVERCAST.code,
                precipitationMm = rate,
                chancePct = if (radarWet) 100 else 0,
                temperatureC = current.tempC,
                cloudCoverPct = current.cloudCoverPct,
                cloudLayers = current.cloudLayers
            ),
            likely = false
        )
        return report.copy(
            current = current.copy(
                condition = WeatherCondition(state),
                // The sky's tint of what falls, never a printed number.
                precipitation = current.precipitation.copy(lastQuarterHourMm = rate / 4),
                radar = reading
            )
        )
    }

    private fun isDanger(code: Int): Boolean =
        WmoCode.of(code)?.let { it.phase == WmoCode.Phase.FREEZING || it in Storms } == true

    private val Storms = setOf(WmoCode.THUNDERSTORM, WmoCode.THUNDERSTORM_STRONG, WmoCode.THUNDERSTORM_SEVERE)
}
