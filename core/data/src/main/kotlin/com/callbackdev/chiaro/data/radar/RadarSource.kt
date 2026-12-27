package com.callbackdev.chiaro.data.radar

import com.callbackdev.chiaro.domain.RadarArea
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
import kotlinx.coroutines.suspendCancellableCoroutine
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
import okhttp3.Response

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

    private val areas = ConcurrentHashMap<String, RadarArea>()

    /** The ask that wanted the image too, so that one that failed is not made again at every minute. */
    private val areaAsked = ConcurrentHashMap<String, Long>()

    /** The last look at [city], whatever its age and with nothing asked: whoever reads it judges it. */
    suspend fun last(city: City): RadarLook? = withContext(Dispatchers.IO) { held[city.cacheKey]?.look }

    /**
     * The look at [city], null abroad, asked again only when the last ask is [PACE] old, failed or
     * not: an image comes every five minutes, and a service that does not answer is not asked every
     * minute. A look that fails keeps the image in hand, whose age is judged by who reads it.
     *
     * [withArea] is the page's ask, for the image of [AREA_REACH] kilometres around: first the rows of
     * [NEAR_REACH], and the others only when there is rain in those or the page already speaks of rain
     * ([rainExpected]). Measured on 27 dic 2026: 25 to 50 KB with a dry sky around, 50 to 135 with the whole image. It
     * is kept in memory alone.
     */
    suspend fun at(city: City, now: Instant, withArea: Boolean = false, rainExpected: Boolean = false): RadarLook? {
        if (!RadarNow.covers(city)) return null
        return withContext(Dispatchers.IO) {
            val before = held[city.cacheKey]
            if (before != null && Duration.between(Instant.ofEpochMilli(before.askedAtMs), now).abs() < PACE &&
                (!withArea || before.nearMmPerHour == null || areas.containsKey(city.cacheKey) || areaAsked[city.cacheKey] == before.askedAtMs)
            ) return@withContext withArea(city, before.look)
            val fresh = look(city.coordinates.lat, city.coordinates.lon, withArea, rainExpected)
            if (fresh is RadarLook.Seen) fresh.area?.let { areas[city.cacheKey] = it } ?: areas.remove(city.cacheKey)
            val after = when (fresh) {
                is RadarLook.Seen -> Held(now.toEpochMilli(), fresh.sight.at.toEpochMilli(), fresh.sight.hereMmPerHour, fresh.sight.nearMmPerHour)
                is RadarLook.Blind -> Held(now.toEpochMilli(), fresh.at.toEpochMilli())
                else -> before?.copy(askedAtMs = now.toEpochMilli()) ?: Held(now.toEpochMilli())
            }
            held[city.cacheKey] = after
            if (withArea) areaAsked[city.cacheKey] = after.askedAtMs
            keep(now)
            withArea(city, after.look)
        }
    }

    /** The image in hand, when it is the one [look] speaks of. */
    private fun withArea(city: City, look: RadarLook): RadarLook =
        if (look is RadarLook.Seen) look.copy(area = areas[city.cacheKey]?.takeIf { it.at == look.sight.at }) else look

    /** The looks still worth something, written whole beside the old ones and moved over them. */
    @Synchronized
    private fun keep(now: Instant) {
        held.values.removeIf { Duration.between(Instant.ofEpochMilli(it.askedAtMs), now).abs() > KEPT }
        areas.keys.retainAll(held.keys)
        areaAsked.keys.retainAll(held.keys)
        val file = file ?: return
        runCatching {
            val fresh = File(file.path + ".new")
            fresh.writeText(Json.encodeToString(held.toMap()))
            fresh.renameTo(file)
        }
    }

    private suspend fun look(lat: Double, lon: Double, withArea: Boolean, rainExpected: Boolean): RadarLook? = try {
        read(lat, lon, withArea, rainExpected)
    } catch (_: IOException) {
        null
    } catch (_: IllegalArgumentException) {
        null // an answer that is not the documented one
    } catch (_: NoSuchElementException) {
        null
    }

    private suspend fun read(lat: Double, lon: Double, withArea: Boolean, rainExpected: Boolean): RadarLook? {
        val reach = if (withArea) NEAR_REACH else RadarImage.REACH
        val stamp = lastImage() ?: return null
        val url = urlOf(stamp) ?: return null
        val at = RadarImage.directoryAt(bytes(url, "0-${RadarImage.HEADER - 1}") ?: return null) ?: return null
        val image = RadarImage.of(bytes(url, "$at-") ?: return null, at) ?: return null
        val (row, column) = image.cellOf(lat, lon) ?: return RadarLook.Blind(Instant.ofEpochMilli(stamp))
        val rows = image.bytesAround(row, reach) ?: return null
        val bytes = bytes(url, "${rows.first}-${rows.last}") ?: return null
        return when (val cells = image.read(bytes, row, column, reach)) {
            RadarImage.Cells.Unreadable -> null
            RadarImage.Cells.Unseen -> RadarLook.Blind(Instant.ofEpochMilli(stamp))
            is RadarImage.Cells.Seen -> RadarLook.Seen(
                RadarSight(Instant.ofEpochMilli(stamp), cells.here, cells.near),
                if (withArea) area(image, url, bytes, rows, row, column, lat, lon, Instant.ofEpochMilli(stamp), rainExpected) else null
            )
        }
    }

    /** The whole image when it is worth its bytes: the rows above and below the ones already in hand. */
    private suspend fun area(
        image: RadarImage, url: String, near: ByteArray, nearRows: IntRange, row: Int, column: Int, lat: Double, lon: Double,
        at: Instant, rainExpected: Boolean
    ): RadarArea? {
        val rains = image.area(near, row, column, NEAR_REACH, lat, lon, at)?.hasRain() == true
        if (!rains && !rainExpected) return null
        val all = image.bytesAround(row, AREA_REACH) ?: return null
        val above = if (all.first < nearRows.first) bytes(url, "${all.first}-${nearRows.first - 1}") ?: return null else ByteArray(0)
        val below = if (all.last > nearRows.last) bytes(url, "${nearRows.last + 1}-${all.last}") ?: return null else ByteArray(0)
        return image.area(above + near + below, row, column, AREA_REACH, lat, lon, at)
    }

    private suspend fun lastImage(): Long? = text(api("findLastProductByType?type=$PRODUCT").build())?.let {
        Json.parseToJsonElement(it).jsonObject.getValue("lastProducts").jsonArray
            .firstOrNull()?.jsonObject?.getValue("time")?.jsonPrimitive?.long
    }

    private suspend fun urlOf(stamp: Long): String? = text(
        api("downloadProduct")
            .post("""{"productType":"$PRODUCT","productDate":$stamp}""".toRequestBody("application/json".toMediaType()))
            .build()
    )?.let { Json.parseToJsonElement(it).jsonObject.getValue("url").jsonPrimitive.content }

    /** The documentation asks for the platform's own `origin` in every request. */
    private fun api(path: String) = Request.Builder().url("$baseUrl/$path").header("Origin", ORIGIN)

    private suspend fun text(request: Request): String? = ask(request) { if (it.isSuccessful) it.body.string() else null }

    /** Only a partial answer is read: a server that ignored the range would send the whole image. */
    private suspend fun bytes(url: String, range: String): ByteArray? =
        ask(Request.Builder().url(url).header("Range", "bytes=$range").build()) { if (it.code == 206) it.body.bytes() else null }

    /**
     * One request, dropped the moment who asked stops waiting. A blocking call hears no cancellation: on a network
     * that stalls the cards' alarm, which has five seconds, waited for the client's thirty at every request.
     */
    private suspend fun <T> ask(request: Request, read: (Response) -> T): T = suspendCancellableCoroutine { waiting ->
        val call = client.newCall(request)
        waiting.invokeOnCancellation { call.cancel() }
        waiting.resumeWith(runCatching { call.execute().use(read) })
    }

    companion object {
        const val BASE_URL = "https://radar-api.protezionecivile.it"
        private const val ORIGIN = "https://radar.protezionecivile.it"
        private const val PRODUCT = "SRI"

        /**
         * The platform's own page, where the radar's page sends whoever wants the whole of Italy (27 dic 2026). By itself it
         * opens on the reflectivity, in dBZ; this opens it on the rain the app reads, so that the two say one thing. With no
         * place in it: the page starts on the whole country, and the reader's place stays on the phone.
         */
        const val SITE_URL = "$ORIGIN/?productType=$PRODUCT"

        /** The images' own pace. */
        val PACE: Duration = Duration.ofMinutes(5)

        /** The page's image: seventy-five kilometres each way, its wider zoom. */
        const val AREA_REACH = 75

        /** Its closer zoom, and how near a rain has to be to be shown on a page that speaks of none. */
        const val NEAR_REACH = 25

        /** Past this a look is of no use to anybody. */
        val KEPT: Duration = Duration.ofHours(1)
    }
}
