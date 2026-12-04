package com.callbackdev.chiaro.data.warnings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.callbackdev.chiaro.domain.warnings.AwarenessFeed
import com.callbackdev.chiaro.domain.warnings.AwarenessHazard
import com.callbackdev.chiaro.domain.warnings.AwarenessNotice
import com.callbackdev.chiaro.domain.warnings.IssuerText
import com.callbackdev.chiaro.domain.warnings.WarningBulletin
import com.callbackdev.chiaro.domain.warnings.WarningHazard
import com.callbackdev.chiaro.domain.warnings.WarningLevel
import com.callbackdev.chiaro.domain.warnings.ZoneWarning
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.warningsDataStore by preferencesDataStore(name = "warnings")

/** A bulletin as held: which source, under which stamp, and the document itself. */
data class StoredBulletin(
    val sourceId: String,
    val stamp: String,
    val bulletin: WarningBulletin
)

/** Everything the step needs to know about one source before asking the network. */
data class WarningSourceState(
    val current: StoredBulletin?,
    /** The discovery feed's ETag as last seen, for a free re-check. */
    val feedTag: String?,
    /** When the network was last asked, success or failure. */
    val lastAttempt: Instant?
)

/**
 * The official warnings' own DataStore (Fase 11): the current bulletin per source as
 * JSON, the fetch bookkeeping, and the ring of notified fingerprints. Its own file
 * and never `settings`, for the reason [com.callbackdev.chiaro.data.AlertStateStore]
 * gives: this is engine bookkeeping, not something the reader edited. A bulletin is
 * a document with a validity window that outlives any fetch and must be shown on
 * days nothing was fetched, which is why it lives here and not in a history row.
 */
class OfficialWarningStore(
    private val dataStore: DataStore<Preferences>,
    private val json: Json
) {

    fun state(sourceId: String): Flow<WarningSourceState> = dataStore.data
        .map { prefs ->
            WarningSourceState(
                current = prefs[bulletinKey(sourceId)]?.let { decode(it) },
                feedTag = prefs[feedTagKey(sourceId)],
                lastAttempt = prefs[lastAttemptKey(sourceId)]?.let(Instant::ofEpochMilli)
            )
        }
        .distinctUntilChanged()

    /** The bulletin in hand for [sourceId], for the surfaces that only need that. */
    fun current(sourceId: String): Flow<StoredBulletin?> = state(sourceId).map { it.current }

    val notified: Flow<Set<String>> = dataStore.data
        .map { it[Notified].toFingerprints() }
        .distinctUntilChanged()

    suspend fun setBulletin(stored: StoredBulletin) {
        dataStore.edit { prefs ->
            prefs[bulletinKey(stored.sourceId)] = json.encodeToString(stored.toDto())
        }
    }

    /** Remembers or forgets the feed's tag; null makes the next look a full one. */
    suspend fun setFeedTag(sourceId: String, tag: String?) {
        dataStore.edit { prefs ->
            if (tag == null) prefs.remove(feedTagKey(sourceId)) else prefs[feedTagKey(sourceId)] = tag
        }
    }

    suspend fun markAttempt(sourceId: String, at: Instant) {
        dataStore.edit { prefs ->
            prefs[lastAttemptKey(sourceId)] = at.toEpochMilli()
            // The day the Journal last wrote «bulletin not reached» (until 14 ott 2026):
            // the Journal is gone, and so is the key, on the first look after the update.
            prefs.remove(failureLoggedKey(sourceId))
        }
    }

    /**
     * The Aeronautica Militare's awareness feed as last read (Fase 20, 4 dic 2026). One
     * document, replaced whole by each reading and holding only the areas of the reader's
     * places with what is still ahead in them: its size is bounded by the feed's own day.
     */
    val awareness: Flow<AwarenessFeed?> = dataStore.data
        .map { prefs -> prefs[Awareness]?.let(::decodeAwareness) }
        .distinctUntilChanged()

    /** When the awareness feed was last asked, success or failure. */
    val awarenessAttempt: Flow<Instant?> = dataStore.data
        .map { prefs -> prefs[AwarenessAttempt]?.let(Instant::ofEpochMilli) }
        .distinctUntilChanged()

    /**
     * When a look last REACHED the feed (20.2): a new reading, or the same stamp found again.
     * The reading's own `readAt` moves only when the feed changes, and on a quiet week it is
     * days old while the answer is an hour old: this is the age Alerts states.
     */
    val awarenessChecked: Flow<Instant?> = dataStore.data
        .map { prefs -> prefs[AwarenessChecked]?.let(Instant::ofEpochMilli) }
        .distinctUntilChanged()

    suspend fun setAwareness(feed: AwarenessFeed) {
        dataStore.edit { prefs ->
            prefs[Awareness] = json.encodeToString(feed.toDto())
            prefs[AwarenessChecked] = feed.readAt.toEpochMilli()
        }
    }

    /** The feed answered and says what the reading in hand says. */
    suspend fun markAwarenessChecked(at: Instant) {
        dataStore.edit { prefs -> prefs[AwarenessChecked] = at.toEpochMilli() }
    }

    suspend fun markAwarenessAttempt(at: Instant) {
        dataStore.edit { prefs -> prefs[AwarenessAttempt] = at.toEpochMilli() }
    }

    /**
     * What the reader has been told of the levels (20.3): the tokens of
     * `AwarenessEngine.toldTokens`, newest first. A ring of its own and not the bulletin's:
     * a foggy fortnight burns two or three tokens a day, and in one ring they would push out
     * the fingerprints that keep a two-day orange of the Protezione Civile from ringing twice.
     */
    val awarenessNotified: Flow<Set<String>> = dataStore.data
        .map { it[AwarenessNotified].toFingerprints() }
        .distinctUntilChanged()

    /** Called only after a successful post, like [recordNotified]. */
    suspend fun recordAwarenessNotified(tokens: List<String>) {
        if (tokens.isEmpty()) return
        dataStore.edit { prefs ->
            prefs[AwarenessNotified] = (tokens + prefs[AwarenessNotified].toFingerprints())
                .distinct()
                .take(MAX_AWARENESS_TOKENS)
                .joinToString(SEPARATOR)
        }
    }

    /** No place in Italy any more: the reading, its marks and what was told of it leave the
     * disk with their owner. */
    suspend fun clearAwareness() {
        dataStore.edit { prefs ->
            prefs.remove(Awareness)
            prefs.remove(AwarenessAttempt)
            prefs.remove(AwarenessChecked)
            prefs.remove(AwarenessNotified)
        }
    }

    private fun decodeAwareness(raw: String): AwarenessFeed? =
        runCatching { json.decodeFromString<StoredAwarenessDto>(raw).toFeed() }.getOrNull()

    /** Called only after a successful post — an unposted warning can still fire. */
    suspend fun recordNotified(fingerprint: String) {
        dataStore.edit { prefs ->
            prefs[Notified] = (listOf(fingerprint) + prefs[Notified].toFingerprints())
                .distinct()
                .take(MAX_FINGERPRINTS)
                .joinToString(SEPARATOR)
        }
    }

    private fun decode(raw: String): StoredBulletin? =
        runCatching { json.decodeFromString<StoredBulletinDto>(raw).toStored() }.getOrNull()

    private fun String?.toFingerprints(): Set<String> =
        this?.split(SEPARATOR)?.filter { it.isNotBlank() }?.toSet() ?: emptySet()

    companion object {
        private fun bulletinKey(sourceId: String) = stringPreferencesKey("bulletin_$sourceId")
        private fun feedTagKey(sourceId: String) = stringPreferencesKey("feed_tag_$sourceId")
        private fun lastAttemptKey(sourceId: String) = longPreferencesKey("last_attempt_$sourceId")
        /** Written by builds before 14 ott 2026 and only ever removed now. */
        private fun failureLoggedKey(sourceId: String) = stringPreferencesKey("failure_logged_$sourceId")
        private val Notified = stringPreferencesKey("notified_fingerprints")
        private val Awareness = stringPreferencesKey("awareness_it")
        private val AwarenessAttempt = longPreferencesKey("awareness_it_last_attempt")
        private val AwarenessChecked = longPreferencesKey("awareness_it_last_checked")
        private val AwarenessNotified = stringPreferencesKey("awareness_it_notified")

        /** A token is a region, a phenomenon, a day and a level: three a day covers a month,
         * and only the days still ahead are ever read back. */
        private const val MAX_AWARENESS_TOKENS = 90

        /** Fingerprints carry the bulletin id and the level; a bulletin a day, a few
         * places, a few levels: forty covers weeks. */
        // 120 since 23 set 2026: a notification now burns its told cells with it (up to
        // nine: three hazards on three days), and forty would forget a week of them.
        private const val MAX_FINGERPRINTS = 120

        /** Never appears in a fingerprint (city keys, bulletin ids, level names). */
        private const val SEPARATOR = "|"

        fun create(context: Context, json: Json) = OfficialWarningStore(context.warningsDataStore, json)
    }
}

// --- the wire shape: dates as ISO strings, nothing the domain has to know about -----

@Serializable
private data class StoredBulletinDto(
    val sourceId: String,
    val stamp: String,
    val id: String,
    val issuedAt: String,
    val days: List<String>,
    val note: String? = null,
    val warnings: List<StoredRowDto>
)

@Serializable
private data class StoredRowDto(
    val zone: String,
    val day: String,
    val hazard: String,
    val level: String
)

private fun StoredBulletin.toDto() = StoredBulletinDto(
    sourceId = sourceId,
    stamp = stamp,
    id = bulletin.id,
    issuedAt = bulletin.issuedAt.toString(),
    days = bulletin.days.map { it.toString() },
    note = bulletin.note,
    warnings = bulletin.warnings.map {
        StoredRowDto(it.zoneCode, it.day.toString(), it.hazard.name, it.level.name)
    }
)

private fun StoredBulletinDto.toStored() = StoredBulletin(
    sourceId = sourceId,
    stamp = stamp,
    bulletin = WarningBulletin(
        id = id,
        issuedAt = LocalDateTime.parse(issuedAt),
        days = days.map(LocalDate::parse),
        note = note,
        // A hazard or level this build does not know (a future issuer's) is dropped,
        // not guessed: the row is silence, which is what the model calls NONE.
        warnings = warnings.mapNotNull { row ->
            val hazard = WarningHazard.entries.firstOrNull { it.name == row.hazard } ?: return@mapNotNull null
            val level = WarningLevel.entries.firstOrNull { it.name == row.level } ?: return@mapNotNull null
            ZoneWarning(row.zone, LocalDate.parse(row.day), hazard, level)
        }
    )
)

// --- the awareness feed: instants as ISO strings ------------------------------------

@Serializable
private data class StoredAwarenessDto(
    val stamp: String,
    val readAt: String,
    val areas: List<String>,
    val unread: List<String> = emptyList(),
    val notices: List<StoredNoticeDto>
)

@Serializable
private data class StoredNoticeDto(
    val id: String,
    val area: String,
    val hazard: String,
    val level: String,
    val onset: String,
    val expires: String,
    val sent: String,
    /** The issuer's words (20.6): a few hundred characters a language, for the regions of the
     * reader's places and only until the notice ends, like the rest of the document. */
    val texts: List<StoredTextDto> = emptyList()
)

@Serializable
private data class StoredTextDto(
    val language: String,
    val description: String? = null,
    val instruction: String? = null
)

private fun AwarenessFeed.toDto() = StoredAwarenessDto(
    stamp = stamp,
    readAt = readAt.toString(),
    areas = areas.sorted(),
    unread = unread.sorted(),
    notices = notices.map {
        StoredNoticeDto(
            it.id, it.areaCode, it.hazard.name, it.level.name,
            it.onset.toString(), it.expires.toString(), it.sent.toString(),
            it.texts.map { text -> StoredTextDto(text.language, text.description, text.instruction) }
        )
    }
)

private fun StoredAwarenessDto.toFeed(): AwarenessFeed {
    // A phenomenon or a level this build does not know is not dropped as a bulletin's row
    // is: its area becomes unread, because a notice that vanishes reads as a quiet region.
    val lost = mutableSetOf<String>()
    val read = notices.mapNotNull { row ->
        val hazard = AwarenessHazard.entries.firstOrNull { it.name == row.hazard }
        val level = WarningLevel.entries.firstOrNull { it.name == row.level && it != WarningLevel.NONE }
        if (hazard == null || level == null) {
            lost += row.area
            return@mapNotNull null
        }
        AwarenessNotice(
            id = row.id,
            areaCode = row.area,
            hazard = hazard,
            level = level,
            onset = Instant.parse(row.onset),
            expires = Instant.parse(row.expires),
            sent = Instant.parse(row.sent),
            texts = row.texts.map { IssuerText(it.language, it.description, it.instruction) }
        )
    }
    return AwarenessFeed(
        stamp = stamp,
        readAt = Instant.parse(readAt),
        areas = areas.toSet(),
        notices = read,
        unread = unread.toSet() + lost
    )
}
