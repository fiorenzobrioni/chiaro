package com.callbackdev.chiaro.data.warnings

import com.callbackdev.chiaro.domain.warnings.AwarenessAreas
import com.callbackdev.chiaro.domain.warnings.AwarenessEngine
import com.callbackdev.chiaro.domain.warnings.AwarenessFeed
import com.callbackdev.chiaro.domain.warnings.AwarenessNotice
import java.io.IOException
import java.time.Instant
import java.time.OffsetDateTime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okio.Buffer

sealed interface AwarenessFetchResult {

    /** A reading the caller did not have: a changed feed, or an area not covered before. */
    data class Fresh(val feed: AwarenessFeed) : AwarenessFetchResult

    /** The feed says what the reading in hand already says. */
    data object Unchanged : AwarenessFetchResult

    /** The network or MeteoAlarm let us down; the caller keeps what it has. */
    data class Failed(val reason: WarningFetchFailure, val cause: Throwable? = null) : AwarenessFetchResult
}

/**
 * The Aeronautica Militare's awareness levels, from MeteoAlarm's Atom for Italy (terms
 * equivalent to CC BY 4.0, the feed's own `<rights>`). Measured live on 4 dic 2026 and, for
 * what a feed of MeteoAlarm answers and does not, on 11 set 2026 (PLANNING, «Fase 12» and
 * «Fase 20»).
 *
 * **One request when nothing changed, and not a whole one.** The feed honours no
 * conditional request: no `ETag`, no `Last-Modified`, the body in full to an
 * `If-Modified-Since`. Its `<updated>` is a stamp of the content and sits in the first
 * kilobyte, so the body is read up to it and, when it is the stamp in hand, dropped: the
 * idiom [DpcBulletinSource] reads the first line of a diff with.
 *
 * **The level and the phenomenon come from the CAP**, one small document (3.9 KB) for each
 * entry of an area the reader has a place in, and only for the entries not in hand already:
 * a CAP has an identifier and never changes under it. The entry's own `cap:event` is prose
 * and is not read.
 *
 * **It fails closed.** An entry that cannot be placed or stands under an area the table
 * does not have, a CAP that does not download, does not read or speaks of another area than
 * its entry's, a link that leaves the feed's host: each makes its area *unread* in the
 * reading, which the screen says, and never a quiet area. Only a connection that drops
 * fails the whole look, and then the reading in hand stays as it was.
 */
class AwarenessSource(
    private val client: OkHttpClient,
    private val feedUrl: String = FEED_URL
) {

    /**
     * @param held the reading in hand, [wanted] the area codes of the reader's places
     */
    suspend fun fetch(held: AwarenessFeed?, wanted: Set<String>, now: Instant): AwarenessFetchResult =
        withContext(Dispatchers.IO) {
            try {
                read(held, wanted, now)
            } catch (e: IOException) {
                AwarenessFetchResult.Failed(WarningFetchFailure.OFFLINE, e)
            }
        }

    private fun read(held: AwarenessFeed?, wanted: Set<String>, now: Instant): AwarenessFetchResult {
        val feedHost = feedUrl.toHttpUrlOrNull()?.host
        val body = Buffer()
        client.newCall(Request.Builder().url(feedUrl).build()).execute().use { response ->
            if (!response.isSuccessful) return AwarenessFetchResult.Failed(WarningFetchFailure.SERVICE)
            val source = response.body?.source()
                ?: return AwarenessFetchResult.Failed(WarningFetchFailure.MALFORMED)
            // The head of the feed, up to its own <updated> (before the first entry: an
            // entry has an <updated> too), and no further when it is the one in hand.
            var stamp: String? = null
            while (stamp == null && body.size < HEAD_LIMIT) {
                if (source.read(body, HEAD_STEP) == -1L) break
                val head = body.snapshot().utf8()
                stamp = FeedUpdated.find(head.substringBefore("<entry"))?.groupValues?.get(1)?.trim()
                if (stamp == null && "<entry" in head) break
            }
            if (stamp != null && held != null && stamp == held.stamp && held.areas.containsAll(wanted)) {
                return AwarenessFetchResult.Unchanged
            }
            source.readAll(body)
        }

        val atom = try {
            AwarenessFeedParser.parse(body.inputStream())
        } catch (e: Exception) {
            return AwarenessFetchResult.Failed(WarningFetchFailure.MALFORMED, e)
        }

        val inHand = held?.notices.orEmpty().groupBy { it.id.substringBeforeLast(':') }
        val notices = mutableListOf<AwarenessNotice>()
        val unread = mutableSetOf<String>()
        var downloads = 0
        for (entry in atom.entries) {
            if (entry.status != null && entry.status != "Actual") continue
            if (entry.messageType == "Cancel") continue
            val area = entry.areaCode
            if (area == null || area !in AwarenessAreas.codes) {
                // An entry with no area, or with one the table of the twenty regions does
                // not have (the day MeteoAlarm cuts Italy another way), could be anybody's:
                // nobody is quiet.
                unread += wanted
                continue
            }
            if (area !in wanted) continue
            if (entry.expires?.let(::instant)?.let { !it.isAfter(now) } == true) continue
            val known = entry.identifier?.let(inHand::get)
            if (known != null) {
                notices += known
                continue
            }
            val url = entry.capUrl?.toHttpUrlOrNull()?.takeIf { it.host == feedHost }
            if (url == null || downloads >= MAX_CAPS) {
                unread += area
                continue
            }
            downloads++
            val read = cap(url)
            // A CAP that says something, and nothing of the area its entry stands under,
            // was not understood: an empty one is the green level, and is an answer.
            if (read == null || (read.isNotEmpty() && read.none { it.areaCode == area })) {
                unread += area
            } else {
                notices += read
            }
        }
        return AwarenessFetchResult.Fresh(
            AwarenessFeed(
                stamp = atom.updated.orEmpty(),
                readAt = now,
                areas = wanted,
                notices = notices.filter { it.areaCode in wanted && now.isBefore(it.expires) }.distinctBy { it.id },
                unread = unread
            )
        )
    }

    /** The notices of one CAP, or null when it does not come or does not read. */
    private fun cap(url: HttpUrl): List<AwarenessNotice>? =
        client.newCall(Request.Builder().url(url).build()).execute().use { response ->
            if (!response.isSuccessful) return null
            val stream = response.body?.byteStream() ?: return null
            try {
                AwarenessEngine.notices(CapParser.parse(stream))
            } catch (e: IOException) {
                throw e
            } catch (e: Exception) {
                null
            }
        }

    private fun instant(text: String): Instant? =
        runCatching { OffsetDateTime.parse(text).toInstant() }.getOrNull()

    companion object {
        const val FEED_URL = "https://feeds.meteoalarm.org/feeds/meteoalarm-legacy-atom-italy"

        /** The feed's `<updated>` was at 700 B on 4 dic 2026 and at 1 385 B on 11 set. */
        private const val HEAD_STEP = 2_048L
        private const val HEAD_LIMIT = 8_192L

        /**
         * A ceiling on one look. Seven entries the whole country on 4 dic 2026; a day of
         * wind, snow and ice over three regions of places is a few dozen. Past it an area
         * is unread, not quiet.
         */
        private const val MAX_CAPS = 40

        private val FeedUpdated = Regex("<updated>([^<]+)</updated>")
    }
}
