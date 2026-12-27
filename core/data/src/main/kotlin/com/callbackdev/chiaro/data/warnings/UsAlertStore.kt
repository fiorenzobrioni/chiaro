package com.callbackdev.chiaro.data.warnings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.callbackdev.chiaro.domain.warnings.UsAlert
import com.callbackdev.chiaro.domain.warnings.UsAlertClass
import com.callbackdev.chiaro.domain.warnings.UsAlertReading
import com.callbackdev.chiaro.domain.warnings.UsHazard
import java.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

private val Context.usAlertsDataStore by preferencesDataStore(name = "us_alerts")

/**
 * What the National Weather Service last answered for each followed place of its own, by
 * `City.cacheKey`, and what the reader has been told (27 dic 2026). Bounded by its owner: [set]
 * writes the places followed now and no other, so one no longer followed leaves with the next look.
 */
class UsAlertStore(private val dataStore: DataStore<Preferences>, private val json: Json) {

    val readings: Flow<Map<String, UsAlertReading>> = dataStore.data
        .map { prefs -> prefs[Readings]?.let(::decode).orEmpty() }
        .distinctUntilChanged()

    val told: Flow<Set<String>> = dataStore.data
        .map { prefs -> prefs[Told]?.split(SEPARATOR)?.filter { it.isNotBlank() }?.toSet().orEmpty() }
        .distinctUntilChanged()

    suspend fun set(readings: Map<String, UsAlertReading>) {
        dataStore.edit { prefs -> prefs[Readings] = json.encodeToString(readings.mapValues { it.value.toDto() }) }
    }

    /** Only after a successful post: a muted channel keeps its chance. */
    suspend fun recordTold(tokens: List<String>) {
        dataStore.edit { prefs ->
            val before = prefs[Told]?.split(SEPARATOR).orEmpty()
            prefs[Told] = (tokens + before).filter { it.isNotBlank() }.distinct().take(MAX_TOLD).joinToString(SEPARATOR)
        }
    }

    /** No place of the service's any more. */
    suspend fun clear() {
        dataStore.edit { it.clear() }
    }

    private fun decode(raw: String): Map<String, UsAlertReading> =
        runCatching { json.decodeFromString<Map<String, ReadingDto>>(raw).mapValues { it.value.toReading() } }.getOrDefault(emptyMap())

    companion object {
        private val Readings = stringPreferencesKey("readings")
        private val Told = stringPreferencesKey("told")
        private const val SEPARATOR = "\n"

        /** An event a token: weeks of a stormy place, and only the ones in force are read back. */
        private const val MAX_TOLD = 120

        fun create(context: Context, json: Json) = UsAlertStore(context.usAlertsDataStore, json)
    }
}

@Serializable
private data class ReadingDto(val checkedAt: String, val unread: Boolean = false, val alerts: List<AlertDto>)

@Serializable
private data class AlertDto(
    val key: String,
    val event: String,
    val kind: String,
    val onset: String,
    val ends: String? = null,
    val expires: String,
    val sent: String,
    val office: String? = null,
    val description: String? = null,
    val instruction: String? = null
)

private fun UsAlertReading.toDto() = ReadingDto(
    checkedAt.toString(), unread,
    alerts.map {
        AlertDto(
            it.key, it.event, it.kind.name, it.onset.toString(), it.ends?.toString(), it.expires.toString(),
            it.sent.toString(), it.office, it.description, it.instruction
        )
    }
)

private fun ReadingDto.toReading() = UsAlertReading(
    checkedAt = Instant.parse(checkedAt),
    unread = unread,
    alerts = alerts.map {
        UsAlert(
            key = it.key, event = it.event, kind = UsAlertClass.valueOf(it.kind), hazard = UsHazard.of(it.event),
            onset = Instant.parse(it.onset), ends = it.ends?.let(Instant::parse), expires = Instant.parse(it.expires),
            sent = Instant.parse(it.sent), office = it.office, description = it.description, instruction = it.instruction
        )
    }
)
