package com.callbackdev.chiaro.data.radar

import com.callbackdev.chiaro.domain.RadarLook
import com.callbackdev.chiaro.domain.RadarNow
import com.callbackdev.chiaro.domain.RadarSight
import com.callbackdev.chiaro.domain.model.City
import java.io.File
import java.io.IOException
import java.time.Duration
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

/**
 * The last image of the Protezione Civile's radar at a place (27 dic 2026): the platform's public API
 * (dpc-radar.readthedocs.io, «REST API», written «for third-party applications» too), its product SRI,
 * the rain at the ground in mm/h, one image every five minutes, CC BY-SA 4.0, the source «Radar-DPC».
 *
 * An image is 480 KB and a place needs about 15 of them: the directory at the file's end and five of its
 * rows, asked for by their bytes. Two small requests say which image is the last and where it is.
 *
 * **An addition, never a dependency**: whatever does not arrive or does not read is null, and the hero
 * stays the model's.
 *
 * **One look for the whole app**: Today and the cards on the home screen read the same one ([last]),
 * so that the two cannot tell two stories of one minute. It is kept in the app's cache directory,
 * because a card is often drawn by a process that has just started; what is older than [KEPT] goes at the next look.
 */
class RadarSource(
    private val client: OkHttpClient,
    private val baseUrl: String = BASE_URL,
    /** Where the looks outlive the process; null keeps them in memory alone. */
    private val file: File? = null
) {
    @Serializable
    private data class Held(
        val askedAtMs: Long,
        /** When the image is of; null where nothing answered. */
        val imageAtMs: Long? = null,
        val hereMmPerHour: Double? = null,
        /** Null where the image does not see the place. */
        val nearMmPerHour: Double? = null
    ) {
        val look: RadarLook
            get() = when {
                imageAtMs == null -> RadarLook.NoAnswer
                nearMmPerHour == null -> RadarLook.Blind(Instant.ofEpochMilli(imageAtMs))
                else -> RadarLook.Seen(RadarSight(Instant.ofEpochMilli(imageAtMs), hereMmPerHour, nearMmPerHour))
            }
    }

    private val held: ConcurrentHashMap<String, Held> by lazy {
        val kept = runCatching { file?.takeIf { it.exists() }?.readText()?.let { Json.decodeFromString<Map<String, Held>>(it) } }
        ConcurrentHashMap(kept.getOrNull().orEmpty())
    }

    /** The last look at [city], whatever its age and with nothing asked: whoever reads it judges it. */
    suspend fun last(city: City): RadarLook? = withContext(Dispatchers.IO) { held[city.cacheKey]?.look }

    /**
     * The look at [city], null abroad, asked again only when the last ask is [PACE] old, failed or
     * not: an image comes every five minutes, and a service that does not answer is not asked every
     * minute. A look that fails keeps the image in hand, whose age is judged by who reads it.
     */
    suspend fun at(city: City, now: Instant): RadarLook? {
        if (!RadarNow.covers(city)) return null
        return withContext(Dispatchers.IO) {
            val before = held[city.cacheKey]
            if (before != null && Duration.between(Instant.ofEpochMilli(before.askedAtMs), now).abs() < PACE) return@withContext before.look
            val after = when (val fresh = look(city.coordinates.lat, city.coordinates.lon)) {
                is RadarLook.Seen -> Held(now.toEpochMilli(), fresh.sight.at.toEpochMilli(), fresh.sight.hereMmPerHour, fresh.sight.nearMmPerHour)
                is RadarLook.Blind -> Held(now.toEpochMilli(), fresh.at.toEpochMilli())
                else -> before?.copy(askedAtMs = now.toEpochMilli()) ?: Held(now.toEpochMilli())
            }
            held[city.cacheKey] = after
            keep(now)
            after.look
        }
    }

    /** The looks still worth something, written whole beside the old ones and moved over them. */
    @Synchronized
    private fun keep(now: Instant) {
        held.values.removeIf { Duration.between(Instant.ofEpochMilli(it.askedAtMs), now).abs() > KEPT }
        val file = file ?: return
        runCatching {
            val fresh = File(file.path + ".new")
            fresh.writeText(Json.encodeToString(held.toMap()))
            fresh.renameTo(file)
        }
    }

    private fun look(lat: Double, lon: Double): RadarLook? = try {
        read(lat, lon)
    } catch (_: IOException) {
        null
    } catch (_: IllegalArgumentException) {
        null // an answer that is not the documented one
    } catch (_: NoSuchElementException) {
        null
    }

    private fun read(lat: Double, lon: Double): RadarLook? {
        val stamp = lastImage() ?: return null
        val url = urlOf(stamp) ?: return null
        val at = RadarImage.directoryAt(bytes(url, "0-${RadarImage.HEADER - 1}") ?: return null) ?: return null
        val image = RadarImage.of(bytes(url, "$at-") ?: return null, at) ?: return null
        val (row, column) = image.cellOf(lat, lon) ?: return RadarLook.Blind(Instant.ofEpochMilli(stamp))
        val rows = image.bytesAround(row) ?: return null
        return when (val cells = image.read(bytes(url, "${rows.first}-${rows.last}") ?: return null, row, column)) {
            RadarImage.Cells.Unreadable -> null
            RadarImage.Cells.Unseen -> RadarLook.Blind(Instant.ofEpochMilli(stamp))
            is RadarImage.Cells.Seen -> RadarLook.Seen(RadarSight(Instant.ofEpochMilli(stamp), cells.here, cells.near))
        }
    }

    private fun lastImage(): Long? = text(api("findLastProductByType?type=$PRODUCT").build())?.let {
        Json.parseToJsonElement(it).jsonObject.getValue("lastProducts").jsonArray
            .firstOrNull()?.jsonObject?.getValue("time")?.jsonPrimitive?.long
    }

    private fun urlOf(stamp: Long): String? = text(
        api("downloadProduct")
            .post("""{"productType":"$PRODUCT","productDate":$stamp}""".toRequestBody("application/json".toMediaType()))
            .build()
    )?.let { Json.parseToJsonElement(it).jsonObject.getValue("url").jsonPrimitive.content }

    /** The documentation asks for the platform's own `origin` in every request. */
    private fun api(path: String) = Request.Builder().url("$baseUrl/$path").header("Origin", ORIGIN)

    private fun text(request: Request): String? =
        client.newCall(request).execute().use { if (it.isSuccessful) it.body.string() else null }

    /** Only a partial answer is read: a server that ignored the range would send the whole image. */
    private fun bytes(url: String, range: String): ByteArray? =
        client.newCall(Request.Builder().url(url).header("Range", "bytes=$range").build()).execute()
            .use { if (it.code == 206) it.body.bytes() else null }

    companion object {
        const val BASE_URL = "https://radar-api.protezionecivile.it"
        private const val ORIGIN = "https://radar.protezionecivile.it"
        private const val PRODUCT = "SRI"

        /** The images' own pace. */
        val PACE: Duration = Duration.ofMinutes(5)

        /** Past this a look is of no use to anybody. */
        val KEPT: Duration = Duration.ofHours(1)
    }
}
