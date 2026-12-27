package com.callbackdev.chiaro.data.warnings

import com.callbackdev.chiaro.domain.model.Coordinates
import com.callbackdev.chiaro.domain.warnings.UsAlert
import com.callbackdev.chiaro.domain.warnings.UsAlertEngine
import com.callbackdev.chiaro.domain.warnings.UsAlertReading
import com.callbackdev.chiaro.domain.warnings.UsHazard
import java.io.IOException
import java.time.Instant
import java.time.OffsetDateTime
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import okhttp3.OkHttpClient
import okhttp3.Request

/**
 * The National Weather Service's alerts in force at a point (27 dic 2026): `api.weather.gov`, free,
 * without a key, public domain; it asks for a User-Agent that names the application, which the
 * shared client sends. 230 bytes when there is nothing, 25 KB for New York with three.
 *
 * **It fails closed.** The service does the geometry, so there is no area of ours to fail to match;
 * what is left is an entry that does not read, and then the reading is [UsAlertReading.unread] and
 * no page calls it quiet. An answer that does not come is null, and what is held stays.
 */
class UsAlertSource(
    private val client: OkHttpClient,
    private val baseUrl: String = BASE_URL
) {

    /** The alerts at [point], rounded to about a kilometre as everything the app asks is; [held] are
     * the ones the last look read there, whose keys an update keeps. */
    suspend fun at(point: Coordinates, now: Instant, held: List<UsAlert> = emptyList()): UsAlertReading? = withContext(Dispatchers.IO) {
        val url = "$baseUrl/alerts/active?point=" + String.format(Locale.ROOT, "%.2f,%.2f", point.lat, point.lon)
        try {
            client.newCall(Request.Builder().url(url).header("Accept", "application/geo+json").build()).execute()
                .use { response -> if (response.isSuccessful) read(response.body.string(), now, held) else null }
        } catch (_: IOException) {
            null
        }
    }

    internal fun read(body: String, now: Instant, held: List<UsAlert> = emptyList()): UsAlertReading? {
        val features = runCatching { Json.parseToJsonElement(body).jsonObject["features"] as? JsonArray }.getOrNull()
            ?: return null
        var unread = false
        val alerts = features.mapNotNull { feature ->
            val fields = (feature as? JsonObject)?.get("properties") as? JsonObject
            val event = fields?.text("event")
            if (fields == null || event == null) {
                unread = true
                return@mapNotNull null
            }
            if (fields.text("status") != "Actual" || fields.text("messageType") == "Cancel") return@mapNotNull null
            if (UsAlertEngine.isMarine(event)) return@mapNotNull null
            val hazard = UsHazard.of(event)
            // The channel carries more than the weather (a missing child, a telephone outage).
            if (hazard == UsHazard.OTHER && fields.text("category") != "Met") return@mapNotNull null
            val vtec = ((fields["parameters"] as? JsonObject)?.get("VTEC") as? JsonArray)
                ?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }.orEmpty()
            if (UsAlertEngine.isClosed(vtec)) return@mapNotNull null
            // With the office's own clock: the day of an evening in New York is not tomorrow's.
            val written = fields.time("sent")
            val sent = written?.toInstant()
            val onset = fields.instant("onset") ?: fields.instant("effective") ?: sent
            val expires = fields.instant("expires")
            val id = fields.text("id")
            if (written == null || sent == null || onset == null || expires == null || id == null) {
                unread = true
                return@mapNotNull null
            }
            val numbered = UsAlertEngine.keyOf(vtec, written.year, held.map { it.key })
            (numbered ?: id) to UsAlert(
                key = numbered ?: "${fields.text("senderName")}/$event/${written.toLocalDate()}",
                event = event,
                kind = UsAlertEngine.kindOf(event),
                hazard = hazard,
                onset = onset,
                // No end and no open one either: a statement, over when its text is.
                ends = fields.instant("ends") ?: expires.takeUnless { UsAlertEngine.isOpenEnded(vtec) },
                expires = expires,
                sent = sent,
                office = fields.text("senderName"),
                description = fields.text("description"),
                instruction = fields.text("instruction")
            )
        }
        // One event can come in two entries, a county's and a zone's: the newest text stands.
        val shown = alerts.sortedByDescending { it.second.sent }.distinctBy { it.first }.map { it.second }
        return UsAlertReading(now, shown, unread)
    }

    private fun JsonObject.text(name: String): String? =
        (this[name] as? JsonPrimitive)?.contentOrNull?.trim()?.takeIf { it.isNotEmpty() }

    private fun JsonObject.time(name: String): OffsetDateTime? =
        text(name)?.let { runCatching { OffsetDateTime.parse(it) }.getOrNull() }

    private fun JsonObject.instant(name: String): Instant? = time(name)?.toInstant()

    companion object {
        const val BASE_URL = "https://api.weather.gov"

        /** The service's page for a place, where the sheet sends whoever wants the source. */
        const val SITE_URL = "https://www.weather.gov"
    }
}
