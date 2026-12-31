package com.callbackdev.chiaro.data.mapper

import com.callbackdev.chiaro.data.remote.OpenMeteoWitnessApi
import com.callbackdev.chiaro.data.remote.dto.HourlyDto
import com.callbackdev.chiaro.data.remote.dto.WitnessResponseDto
import com.callbackdev.chiaro.data.remote.dto.WitnessedBestDto
import com.callbackdev.chiaro.domain.ModelMean
import com.callbackdev.chiaro.domain.WeatherStateEngine
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * The witnesses' columns laid on `best_match`'s hours (26 ott 2026), and the tests that
 * keep a model from voting twice.
 *
 * `best_match` picks its model per place and per day, and sometimes picks one of the
 * witnesses: ECMWF over Sydney all week and over the north of Europe from the fourth day,
 * the Met Office over London. A witness that is `best_match` itself agrees with it by
 * construction, and its vote would be the same model counted twice. So it is recognised
 * from the numbers, hour by hour — the temperature and the cloud equal to the decimal for
 * the hours around — and not from a table of Open-Meteo's choices, which can change
 * tomorrow (the principle of `NowcastCoverage.looksInterpolated`).
 *
 * `best_match`'s own visibility is not read since 17 nov 2026 (`WeatherStateEngine.fogVotes`):
 * its model votes on fog with its humidity and wind, the witnesses with their visibility. So
 * the copy Open-Meteo makes of a variable the chosen model lacks — IFS's visibility under MET
 * Nordic's temperature at Oslo, under ICON's in Italy from 30 Nov 2026 — can no longer count
 * twice, and needs no test of its own (it had one, per variable, from 27 Oct 2026).
 *
 * Since 22 nov 2026 (Fase 18.3) the two global witnesses lend their cloud too: the sky of an
 * hour is the mean of `best_match`'s and theirs ([skyAt], [ModelMean]), and the copy test is
 * what keeps `best_match`'s own model from counting twice in it. The test reads the cloud
 * `best_match` served, kept here from [of]: once the mean has replaced the hour's cloud, a
 * copy would no longer look like one.
 */
internal class Witnesses private constructor(
    private val best: Best?,
    private val models: List<Series>,
    /** The last slot whose rain all of them vote on, and the last that the two of [FAR_MODELS] do ([votingRainUntil]). */
    private val lastRain: Int = Int.MAX_VALUE,
    private val lastFarRain: Int = Int.MAX_VALUE
) {

    /** `best_match`'s numbers of the copy test, on the forecast's hours. */
    private class Best(val temperatureC: List<Double?>, val cloudCoverPct: List<Int?>)

    private class Series(
        val model: String,
        val temperatureC: List<Double?>,
        val cloudCoverPct: List<Double?>,
        val visibilityM: List<Double?>,
        val humidityPct: List<Double?>,
        val rainMm: List<Double?>,
        val cloudLowPct: List<Double?>,
        val cloudMidPct: List<Double?>,
        val cloudHighPct: List<Double?>
    )

    /**
     * The witnesses of the hour that starts at [instant] (fog is read at the instant, like
     * the visibility of a row), without the ones that are `best_match` around it.
     */
    fun at(instant: Int): List<WeatherStateEngine.Witness> =
        voting(instant).filterNot { it.model == OpenMeteoWitnessApi.ITALIAN_MODEL }.map { w ->
            WeatherStateEngine.Witness(
                visibilityM = w.visibilityM.getOrNull(instant),
                humidityPct = w.humidityPct.getOrNull(instant)?.roundToInt()
            )
        }

    /**
     * What each witness puts in the slot [interval], mm in the hour that ends at it (31 dic 2026): the votes on whether it rains
     * now (`RadarNow`), none of a witness that is `best_match` around it. Here Italy's own model votes too; on fog it does not,
     * because it carries no visibility and its humidity would move a mean measured without it.
     */
    fun rainAt(interval: Int): List<Double> =
        if (interval > lastRain) emptyList() else voting(interval).mapNotNull { it.rainMm.getOrNull(interval) }

    /**
     * What the two models that vote on the farther hours put in the slot [interval], from where [rainAt] stops: null where they did not both
     * answer, and the hour's own model is then alone.
     */
    fun farRainAt(interval: Int): List<Double>? =
        if (interval !in (lastRain + 1L)..lastFarRain) null
        else voting(interval).filter { it.model in FAR_MODELS }.mapNotNull { it.rainMm.getOrNull(interval) }.takeIf { it.size == FAR_MODELS.size }

    /** These witnesses with all their votes on the rain up to [slot] and two of them up to [far]
     * ([com.callbackdev.chiaro.domain.HourVotes.REACH_HOURS], `FAR_REACH_HOURS`). */
    fun votingRainUntil(slot: Int, far: Int) = Witnesses(best, models, lastRain = slot, lastFarRain = far)

    /**
     * The cloud the witnesses of [MEAN_MODELS] give the slot [instant], each with all four of
     * its numbers and none that is `best_match` around it: what [ModelMean.sky] adds to the
     * hour's own. Empty with no witnesses, and the sky is `best_match`'s.
     */
    fun skyAt(instant: Int): List<ModelMean.Sky> =
        voting(instant).filter { it.model in MEAN_MODELS }.mapNotNull { w ->
            ModelMean.Sky.of(
                w.cloudCoverPct.getOrNull(instant)?.roundToInt(),
                w.cloudLowPct.getOrNull(instant)?.roundToInt(),
                w.cloudMidPct.getOrNull(instant)?.roundToInt(),
                w.cloudHighPct.getOrNull(instant)?.roundToInt()
            )
        }

    /** The temperature the witnesses of [MEAN_MODELS] give the slot [instant], none that is `best_match` around it (31 dic 2026). */
    fun temperaturesAt(instant: Int): List<Double> =
        voting(instant).filter { it.model in MEAN_MODELS }.mapNotNull { it.temperatureC.getOrNull(instant) }

    private fun voting(instant: Int): List<Series> {
        val best = best ?: return emptyList()
        return models.filterNot { it.copies(best, instant) }
    }

    /**
     * The same model as [best] around [at]: over the hours within [SAME_REACH_HOURS], at
     * least [SAME_MIN_HOURS] with both numbers, and the temperature and the cloud
     * equal within what a rounding leaves.
     */
    private fun Series.copies(best: Best, at: Int): Boolean =
        sameAround(at) { k ->
            val t = temperatureC.getOrNull(k) ?: return@sameAround null
            val c = cloudCoverPct.getOrNull(k) ?: return@sameAround null
            val bt = best.temperatureC.getOrNull(k) ?: return@sameAround null
            val bc = best.cloudCoverPct.getOrNull(k) ?: return@sameAround null
            abs(t - bt) <= SAME_TEMPERATURE_C && abs(c - bc) <= SAME_CLOUD_PCT
        }

    /** [equalAt] over the hours around [at]: null where a number is missing, else whether
     * they agree; a copy agrees in every hour that has them and has at least [SAME_MIN_HOURS]. */
    private inline fun sameAround(at: Int, equalAt: (Int) -> Boolean?): Boolean {
        var hours = 0
        for (k in at - SAME_REACH_HOURS..at + SAME_REACH_HOURS) {
            val same = equalAt(k) ?: continue
            if (!same) return false
            hours++
        }
        return hours >= SAME_MIN_HOURS
    }

    companion object {
        private val NONE = Witnesses(null, emptyList())

        /**
         * The witnesses whose cloud is in the hour's mean (Fase 18, decision 3): the two
         * global ones, every day of the week. Not KNMI's and DMI's HARMONIE: they run two and
         * a half days and over Europe only, and would make the sky's recipe change with the
         * day and the place; they stay fog's witnesses.
         */
        val MEAN_MODELS = setOf("ecmwf_ifs", "ukmo_global_deterministic_10km")

        /** The two that vote with the own model on the rain past a day (31 dic 2026): Italy's own and ECMWF's. */
        private val FAR_MODELS = setOf(OpenMeteoWitnessApi.ITALIAN_MODEL, "ecmwf_ifs")

        /** Six hours either side: a model change in `best_match` falls on a day's edge. */
        private const val SAME_REACH_HOURS = 6
        private const val SAME_MIN_HOURS = 6
        private const val SAME_TEMPERATURE_C = 0.05
        private const val SAME_CLOUD_PCT = 0.5

        /**
         * The witnesses of [dto] aligned on [best]'s hours by their labels, which share the
         * zone of the same `timezone=auto`. No response, or one whose hours do not match,
         * is no witness at all.
         *
         * Nor is one written on another offset than [bestOffsetSeconds], the forecast's
         * (5 dic 2026). The provider writes each response on the offset in force when its
         * request landed (`ForecastResponseDto.utcOffsetSeconds`), and the two requests leave
         * together but are two: across the instant a zone changes its clock, twice a year, the
         * same label would name two hours an hour apart, and every vote and every cloud would
         * sit on the wrong row until the next fetch. No vote is the answer the engine already
         * has a road for; a vote an hour late is not. An offset nobody recorded (a cache entry
         * from before either field was read) is compared with nothing, as before.
         *
         * [witnessed] is `best_match` as it was when [dto] was asked, which is what the copy test
         * reads (27 dic 2026); null is an answer that came with [best] itself.
         */
        fun of(
            dto: WitnessResponseDto?,
            best: HourlyDto,
            bestOffsetSeconds: Int? = null,
            witnessed: WitnessedBestDto? = null
        ): Witnesses {
            dto ?: return NONE
            val theirs = dto.utcOffsetSeconds
            if (theirs != null && bestOffsetSeconds != null && theirs != bestOffsetSeconds) return NONE
            val index = dto.time.withIndex().associate { (i, t) -> t to i }
            if (best.time.none { it in index }) return NONE
            fun column(variable: String, model: String): List<Double?>? =
                dto.series(variable, model)?.let { values -> best.time.map { t -> index[t]?.let(values::getOrNull) } }
            val models = OpenMeteoWitnessApi.ITALY_MODELS.split(',').mapNotNull { model ->
                Series(
                    model = model,
                    temperatureC = column("temperature_2m", model) ?: return@mapNotNull null,
                    cloudCoverPct = column("cloud_cover", model) ?: return@mapNotNull null,
                    visibilityM = column("visibility", model).orEmpty(),
                    humidityPct = column("relative_humidity_2m", model).orEmpty(),
                    rainMm = column("precipitation", model).orEmpty(),
                    // A cache entry from before 22 nov 2026 has no layers: no mean, and the
                    // sky is `best_match`'s until the next fetch.
                    cloudLowPct = column("cloud_cover_low", model).orEmpty(),
                    cloudMidPct = column("cloud_cover_mid", model).orEmpty(),
                    cloudHighPct = column("cloud_cover_high", model).orEmpty()
                )
            }
            val then = witnessed?.let { w ->
                val at = w.time.withIndex().associate { (i, t) -> t to i }
                Best(
                    best.time.map { t -> at[t]?.let(w.temperatureC::getOrNull) },
                    best.time.map { t -> at[t]?.let(w.cloudCoverPct::getOrNull) }
                )
            }
            return Witnesses(then ?: Best(best.temperatureC, best.cloudCoverPct), models)
        }
    }
}
