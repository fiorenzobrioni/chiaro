package com.callbackdev.chiaro.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.doubleOrNull

/**
 * The witnesses' response ([com.callbackdev.chiaro.data.remote.OpenMeteoWitnessApi]).
 * A multi-model response names every column `<variable>_<model>`, so the block is kept as
 * it came and read by name: a model the provider does not serve at the place, or a
 * variable it does not carry, is simply a missing column.
 */
@Serializable
data class WitnessResponseDto(
    val hourly: JsonObject,
    /**
     * The offset this response's labels are written on (5 dic 2026): one for the whole
     * series, the one in force when the request landed, as `ForecastResponseDto.utcOffsetSeconds`
     * says of the forecast's. Read so that the witnesses are laid on `best_match`'s hours only
     * when both were written on the same one (`Witnesses.of`). Null is a cache entry from
     * before the field was read.
     */
    @SerialName("utc_offset_seconds") val utcOffsetSeconds: Int? = null
) {

    val time: List<String>
        get() = (hourly["time"] as? JsonArray)?.mapNotNull { (it as? JsonPrimitive)?.content }.orEmpty()

    /** The column of [variable] for [model], or null when the response has none. */
    fun series(variable: String, model: String): List<Double?>? =
        (hourly["${variable}_$model"] as? JsonArray)?.map { (it as? JsonPrimitive)?.doubleOrNull }
}

/**
 * What `best_match` said of the witnesses' hours when they were asked (27 dic 2026): its
 * temperature and its cloud, the two numbers a witness that is `best_match` itself is recognised
 * by. The witnesses are asked every three hours and the forecast at every fetch, so against the
 * forecast of now the older run of the same model would no longer look like it, and it would vote
 * twice (`Witnesses.copies`).
 */
@Serializable
data class WitnessedBestDto(
    val time: List<String>,
    val temperatureC: List<Double?>,
    val cloudCoverPct: List<Int?>
) {
    companion object {
        fun of(best: HourlyDto) = WitnessedBestDto(best.time, best.temperatureC, best.cloudCoverPct)
    }
}
