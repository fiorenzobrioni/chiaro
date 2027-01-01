package com.callbackdev.chiaro.domain

import com.callbackdev.chiaro.domain.model.City
import com.callbackdev.chiaro.domain.model.CloudLayers
import com.callbackdev.chiaro.domain.model.CurrentConditions
import com.callbackdev.chiaro.domain.model.HourlyForecast
import com.callbackdev.chiaro.domain.model.WeatherCondition
import com.callbackdev.chiaro.domain.model.WeatherReport
import java.time.Duration
import java.time.Instant

/**
 * What the radar saw around a place, in the last image (27 dic 2026).
 *
 * @property at when the image is of.
 * @property hereMmPerHour the rain on the place's own square kilometre; null where not seen.
 * @property nearMmPerHour the heaviest within the five kilometres around it.
 */
data class RadarSight(val at: Instant, val hereMmPerHour: Double?, val nearMmPerHour: Double, val mosaic: RadarMosaic = RadarMosaic.ITALY)

/** What a look at the radar found at a place where there is one: the page says which (27 dic 2026). */
sealed interface RadarLook {

    /** Of when the image is; null where there is none. */
    val imageAt: Instant? get() = null

    /** [area] is the image around the place, only where the page asked for it. */
    data class Seen(val sight: RadarSight, val area: RadarArea? = null) : RadarLook {
        override val imageAt: Instant get() = sight.at
    }

    /** The image is there and does not see the place: too far, behind a mountain, a radar switched off. */
    data class Blind(val at: Instant, val mosaic: RadarMosaic = RadarMosaic.ITALY) : RadarLook {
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
data class RadarReading(val at: Instant, val effect: Effect, val mosaic: RadarMosaic = RadarMosaic.ITALY) {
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
 * The rule is the one that was measured: it rains when the heaviest of the five
 * kilometres around the place is [WET_MM_PER_HOUR] or more (a light one with two models, below), it does not when it is less, and where
 * the radar does not see the place the model's word stands. On 24 Italian airports, August and
 * December 2025: right 70% of the times it says rain against 59%, and 72% of the rains seen against 55%.
 *
 * **Between [FAINT_MM_PER_HOUR] and [WET_MM_PER_HOUR] the models decide** (31 dic 2026): it rains when at least half of them, the hour's
 * own and the witnesses, have a tenth of a millimetre in the hour. A radar this faint is a drizzle one time in five and an echo the
 * others, and what tells them apart is how many models have rain there: 84% of the times with five of five in the Po valley's cold
 * months, 15% with none. In December 2026, on the models in use: 74% of the rains seen against 64%, right 76% against 77%.
 *
 * **A light rain on the radar needs two of the models** (1 gen 2027), from [WET_MM_PER_HOUR] to [SURE_MM_PER_HOUR]. The radar measures the
 * water up where its beam is, and under it a light rain can dry up before the ground («false light precipitation», which the United States' own
 * radar system corrects with a model's humidity): on the evening of that day it had 1 to 1.5 mm/h over Segrate, one model of six had a tenth of a
 * millimetre, and nothing fell. Two and never one, as for the fog: IFS alone has too much light rain, by ECMWF's own account. From [SURE_MM_PER_HOUR] up the radar is enough, and so it is
 * where fewer than [HourVotes.FEWEST] models have answered.
 *
 * **Where the radar should speak and does not, more than half of the models decide** ([byModels]): the image missing, old or blind. More than
 * half and not half, because nothing has seen it: with half, a rain the place's own model did not have was there 36% of the times, with
 * more than half 53%. In Italy only, where it was measured, and the witnesses' rain is not asked elsewhere.
 *
 * **The hour under way follows the now** ([withHour]), both ways: the ribbon, today's row and its first hour said dry under a top that
 * said rain. Against what fell in the hour it is right 85% of the times with the radar, where the forecast's own row was 66%.
 *
 * **Out of Italy the radar adds a rain and never takes one away** (31 dic 2026, the committente; `docs/STATES.md` §11, «The European radar outside
 * Italy»). [RadarMosaic.EUROPE] hears one rain in two, one in three in winter: where the model has a rain and it has none, something falls 54% of the times,
 * so its silence is not an answer. A rain it sees is ([WET_MM_PER_HOUR], on more than a lone square), and nothing else of the rule above is its: not
 * the faintest, with the models' votes, nor the votes with no radar.
 *
 * Only the hero's now: not an hour, not the day, not a notification. And a danger the model has now, a
 * storm or a freezing rain, is not taken away: the bar was measured on whether something falls, and
 * a freezing drizzle is what a radar hears least.
 */
object RadarNow {

    /** Chosen on June, July, October and November 2025 among four bars and five ways of looking. */
    const val WET_MM_PER_HOUR = 0.5

    /** From here the radar needs no witness: where the app's own light rain ends ([RadarBand.MODERATE]). */
    const val SURE_MM_PER_HOUR = WeatherStateEngine.RAIN_LIGHT_MAX_MM

    /** How many models a light rain of the radar's needs. */
    private const val WITNESSES_OF_LIGHT = 2

    /** Where the radar begins to say something, the map's own first band ([RadarBand.VERY_LIGHT]): under it nothing falls. */
    const val FAINT_MM_PER_HOUR = 0.1

    /** How long a place out of every radar's reach stays so without another look: Athens would download a tile every quarter of an hour to hear it again. */
    val BLIND_FOR: Duration = Duration.ofMinutes(90)

    /** Whether the place is under Italy's mosaic: Italy, and the two states inside it (31 dic 2026; until then they had no radar at all). */
    fun covers(city: City): Boolean = coversCountry(city.countryCode)

    /** The same of a country's code: where the radar leaves a faint rain to the models' votes, the votes are asked for too (1 gen 2027). */
    fun coversCountry(code: String?): Boolean = code?.uppercase() in Countries

    private val Countries = setOf("IT", "SM", "VA")

    /**
     * Why [look] has no word on the now, or null: it has one, or nobody has looked yet, which is not
     * an absence to announce. An image past its [RadarMosaic.maxAge] is no image, and in Italy a blind one neither.
     */
    fun absence(look: RadarLook?, now: Instant): RadarAbsence? = when (look) {
        null -> null
        is RadarLook.Seen -> RadarAbsence.UNAVAILABLE.takeIf { isOld(look.sight.at, look.sight.mosaic, now) }
        // Where Europe's radars do not reach they do not an hour later either, and it is not asked for that long ([BLIND_FOR]).
        is RadarLook.Blind -> if (Duration.between(look.at, now) > if (look.mosaic == RadarMosaic.EUROPE) BLIND_FOR else look.mosaic.maxAge) RadarAbsence.UNAVAILABLE else RadarAbsence.BLIND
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
        ?.takeUnless { isOld(it.sight.at, it.sight.mosaic, now) }
        // Out of Italy a radar that sees no rain has said nothing.
        ?.takeIf { it.sight.mosaic == RadarMosaic.ITALY || it.sight.nearMmPerHour >= WET_MM_PER_HOUR }
        ?.let { stateOf(rateOf(it.sight), MILD_C, cloudCoverPct = 100, cloudLayers = null) }

    /** How hard it rains by [sight], 0 where it does not: read on the place itself, never on the heaviest of what is
     * near it; at the least what the bar it passed says. A faint or a light one is a rain only if the models have said so. */
    private fun rateOf(sight: RadarSight): Double = when {
        sight.nearMmPerHour >= WET_MM_PER_HOUR -> maxOf(sight.hereMmPerHour ?: 0.0, WET_MM_PER_HOUR)
        sight.nearMmPerHour >= FAINT_MM_PER_HOUR -> maxOf(sight.hereMmPerHour ?: 0.0, FAINT_MM_PER_HOUR)
        else -> 0.0
    }

    /** The row of the hour [now] is in, whose rain the models vote on. */
    private fun rowAt(report: WeatherReport, now: Instant): HourlyForecast? =
        report.hourly.firstOrNull { !it.at.isAfter(now) && now.isBefore(it.at.plus(HOUR)) }

    /**
     * [report] with the hour under way saying what the now says of rain (31 dic 2026), where the radar or the votes have spoken. The state
     * alone: the amount and the chance stay the forecast's, and a row that already agrees keeps its own words. A danger of the hour, which
     * may still be ahead of the now, is not taken away.
     */
    private fun withHour(report: WeatherReport, now: Instant): WeatherReport {
        val row = rowAt(report, now) ?: return report
        val said = row.condition.wmoCode
        val wet = WmoCode.isPrecipitation(report.current.condition.wmoCode)
        if (wet == WmoCode.isPrecipitation(said) || isDanger(said) || WmoCode.of(said)?.hazard != null) return report
        return report.copy(hourly = report.hourly.map { if (it === row) it.copy(condition = report.current.condition, saidByNow = true) else it })
    }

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
    private val HOUR: Duration = Duration.ofHours(1)

    private fun isOld(at: Instant, mosaic: RadarMosaic, now: Instant): Boolean = Duration.between(at, now) > mosaic.maxAge

    /** [report], already prepared for [now] ([WeatherNow]), with the radar's word on its conditions, or the models' where it has none. */
    fun apply(report: WeatherReport, sight: RadarSight?, now: Instant): WeatherReport = when {
        sight == null || isOld(sight.at, sight.mosaic, now) -> byModels(report, now)
        sight.mosaic == RadarMosaic.EUROPE -> withRainOf(report, sight, now)
        else -> withHour(byRadar(report, sight, now), now)
    }

    /**
     * A rain the radar of the rest of Europe has and the model does not, on the now and on its hour. Where both have it or neither, the reading says whose
     * image was looked at; where the model alone has it there is none, because the two do not agree and the model's word stands. A rain it sees is the hour's
     * too, whoever else has it (1 gen 2027: with the two in agreement a dry hour stayed so under «it rains»); its silence dries nothing.
     */
    private fun withRainOf(report: WeatherReport, sight: RadarSight, now: Instant): WeatherReport {
        val current = report.current
        val seen = sight.nearMmPerHour >= WET_MM_PER_HOUR
        val modelWet = WmoCode.isPrecipitation(current.condition.wmoCode)
        if (seen && !modelWet) {
            val reading = RadarReading(sight.at, RadarReading.Effect.RAIN, sight.mosaic)
            return withHour(report.copy(current = current.raining(rateOf(sight)).copy(radar = reading)), now)
        }
        if (seen != modelWet) return report
        val agreed = report.copy(current = current.copy(radar = RadarReading(sight.at, RadarReading.Effect.AGREES, sight.mosaic)))
        return if (seen) withHour(agreed, now) else agreed
    }

    private fun byRadar(report: WeatherReport, sight: RadarSight, now: Instant): WeatherReport {
        val current = report.current
        val code = current.condition.wmoCode
        val modelWet = WmoCode.isPrecipitation(code)
        val votes = rowAt(report, now)?.let { row -> HourVotes.of(row.precipMm?.let(HourVotes::hasRain), row.witnessRainMm) }
        val radarWet = when {
            sight.nearMmPerHour >= SURE_MM_PER_HOUR -> true
            sight.nearMmPerHour >= WET_MM_PER_HOUR -> votes == null || votes.of < HourVotes.FEWEST || votes.wet >= WITNESSES_OF_LIGHT
            sight.nearMmPerHour >= FAINT_MM_PER_HOUR -> votes?.half == true
            else -> false
        }
        val effect = when {
            radarWet == modelWet || modelWet && isDanger(code) -> RadarReading.Effect.AGREES
            radarWet -> RadarReading.Effect.RAIN
            else -> RadarReading.Effect.DRY
        }
        val reading = RadarReading(sight.at, effect)
        if (effect == RadarReading.Effect.AGREES) return report.copy(current = current.copy(radar = reading))
        val rate = if (radarWet) rateOf(sight) else 0.0
        return report.copy(current = current.raining(rate).copy(radar = reading))
    }

    /**
     * The now with no radar (31 dic 2026): it rains when more than half of the models say so, the block with its own quarter and its hour's
     * chance, the witnesses with the hour. One model alone, which the now was until then, saw half of the rains. How hard is one model's
     * own, the middle one of those that have rain, the lower of two: never a mean, and never printed. With no witness, and outside
     * Italy, the block's word stands, and a storm or a freezing rain of the block is not touched.
     */
    private fun byModels(report: WeatherReport, now: Instant): WeatherReport {
        val current = report.current
        val code = current.condition.wmoCode
        if (isDanger(code) || code == WmoCode.THUNDERSTORM_POSSIBLE.code) return report
        val row = rowAt(report, now)
        val own = WmoCode.isPrecipitation(code)
        val wet = row?.let { HourVotes.of(own, it.witnessRainMm) }?.majority ?: return report
        if (wet == own) return withHour(report, now)
        val rate = if (wet) HourVotes.amountOf(row.witnessRainMm) ?: 0.0 else 0.0
        val voted = if (wet) RadarReading.Effect.RAIN else RadarReading.Effect.DRY
        return withHour(report.copy(current = current.raining(rate).copy(votedRain = voted)), now)
    }

    /** These conditions with [rate] mm/h falling, or with nothing and the sky of their cloud. */
    private fun CurrentConditions.raining(rate: Double) = copy(
        condition = WeatherCondition(stateOf(rate, tempC, cloudCoverPct, cloudLayers)),
        // The sky's tint of what falls, never a printed number.
        precipitation = precipitation.copy(lastQuarterHourMm = rate / 4)
    )

    private fun isDanger(code: Int): Boolean =
        WmoCode.of(code)?.let { it.phase == WmoCode.Phase.FREEZING || it in Storms } == true

    private val Storms = setOf(WmoCode.THUNDERSTORM, WmoCode.THUNDERSTORM_STRONG, WmoCode.THUNDERSTORM_SEVERE)
}
