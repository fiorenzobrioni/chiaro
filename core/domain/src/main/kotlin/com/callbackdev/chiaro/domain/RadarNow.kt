package com.callbackdev.chiaro.domain

import com.callbackdev.chiaro.domain.model.City
import com.callbackdev.chiaro.domain.model.CloudLayers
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

/** What a look at the radar found at a place where there is one: the page says which (27 dic 2026). */
sealed interface RadarLook {

    /** Of when the image is; null where there is none. */
    val imageAt: Instant? get() = null

    /** [area] is the image around the place, only where the page asked for it. */
    data class Seen(val sight: RadarSight, val area: RadarArea? = null) : RadarLook {
        override val imageAt: Instant get() = sight.at
    }

    /** The image is there and does not see the place: too far, behind a mountain, a radar switched off. */
    data class Blind(val at: Instant) : RadarLook {
        override val imageAt: Instant get() = at
    }

    /** No answer, or one that could not be read. */
    data object NoAnswer : RadarLook

    /** Not asked, because the phone is saving its battery. */
    data object Paused : RadarLook
}

/** Why the hero's rain is the forecast's at a place where the radar should say it. */
enum class RadarAbsence { UNAVAILABLE, BLIND, PAUSED }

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

    /**
     * Why [look] has no word on the now, or null: it has one, or nobody has looked yet, which is not
     * an absence to announce. An image past [MAX_AGE] is no image, seen or blind.
     */
    fun absence(look: RadarLook?, now: Instant): RadarAbsence? = when (look) {
        null -> null
        is RadarLook.Seen -> RadarAbsence.UNAVAILABLE.takeIf { isOld(look.sight.at, now) }
        is RadarLook.Blind -> if (isOld(look.at, now)) RadarAbsence.UNAVAILABLE else RadarAbsence.BLIND
        RadarLook.NoAnswer -> RadarAbsence.UNAVAILABLE
        RadarLook.Paused -> RadarAbsence.PAUSED
    }

    /**
     * The look to go on with when no other is asked: of the ones in hand the one with the newest image, a blind one
     * included; null where none has an image young enough. At the same image, the first given.
     */
    fun newest(now: Instant, vararg looks: RadarLook?): RadarLook? = looks.filterNotNull()
        .filter { absence(it, now).let { why -> why == null || why == RadarAbsence.BLIND } }
        .maxByOrNull { it.imageAt ?: Instant.MIN }

    /**
     * What [look] would have a card say: nothing (null), no rain, or a rain of its strength, as the state the engine
     * gives it in mild air. Two looks with one word leave the cards as they are painted; until the last review of
     * 27 dic 2026 the word was whether it rains alone, and a rain that grew heavy stayed light on a card.
     */
    fun word(look: RadarLook?, now: Instant): Int? = (look as? RadarLook.Seen)
        ?.takeUnless { isOld(it.sight.at, now) }?.let { stateOf(rateOf(it.sight), MILD_C, cloudCoverPct = 100, cloudLayers = null) }

    /** How hard it rains by [sight], 0 where it does not: read on the place itself, never on the heaviest of what is
     * near it; at the least what the bar says, because the rule has just called it wet. */
    private fun rateOf(sight: RadarSight): Double =
        if (sight.nearMmPerHour >= WET_MM_PER_HOUR) maxOf(sight.hereMmPerHour ?: 0.0, WET_MM_PER_HOUR) else 0.0

    private fun stateOf(rate: Double, temperatureC: Double, cloudCoverPct: Int?, cloudLayers: CloudLayers?): Int =
        WeatherStateEngine.state(
            WeatherStateEngine.Hour(
                providerCode = WmoCode.OVERCAST.code,
                precipitationMm = rate,
                chancePct = if (rate > 0) 100 else 0,
                temperatureC = temperatureC,
                cloudCoverPct = cloudCoverPct,
                cloudLayers = cloudLayers
            ),
            likely = false
        )

    /** Well over the air where a rain may be a snow: a card's word is compared by its strength. */
    private const val MILD_C = 15.0

    private fun isOld(at: Instant, now: Instant): Boolean = Duration.between(at, now) > MAX_AGE

    /** [report], already prepared for [now] ([WeatherNow]), with the radar's word on its conditions. */
    fun apply(report: WeatherReport, sight: RadarSight?, now: Instant): WeatherReport {
        if (sight == null || isOld(sight.at, now)) return report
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
        val rate = rateOf(sight)
        val state = stateOf(rate, current.tempC, current.cloudCoverPct, current.cloudLayers)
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
