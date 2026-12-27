package com.callbackdev.chiaro.data

import com.callbackdev.chiaro.data.local.ReportDiskCache
import com.callbackdev.chiaro.data.local.WeatherHistoryDao
import com.callbackdev.chiaro.data.local.WeatherHistoryEntry
import com.callbackdev.chiaro.data.remote.OpenMeteoAirQualityApi
import com.callbackdev.chiaro.data.remote.OpenMeteoForecastApi
import com.callbackdev.chiaro.data.remote.OpenMeteoGeocodingApi
import com.callbackdev.chiaro.data.remote.OpenMeteoWitnessApi
import com.callbackdev.chiaro.data.remote.dto.AirQualityResponseDto
import com.callbackdev.chiaro.data.remote.dto.ForecastResponseDto
import com.callbackdev.chiaro.data.remote.dto.GeocodingResponseDto
import com.callbackdev.chiaro.data.remote.dto.WitnessResponseDto
import com.callbackdev.chiaro.domain.model.City
import com.callbackdev.chiaro.domain.model.Coordinates
import java.io.IOException
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/**
 * The witnesses are asked every three hours and the forecast at every fetch (27 dic 2026,
 * `docs/STATES.md` §12): what is held is read again with the `best_match` it came with, asked
 * again when it is old or off the forecast's hours, and stands in for an answer that fails.
 */
class WitnessCadenceTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val json = Json { ignoreUnknownKeys = true }
    private val milan: ForecastResponseDto = json.decodeFromString(
        ForecastResponseDto.serializer(),
        javaClass.getResource("/openmeteo/milan-2026-09-24.json")!!.readText()
    )
    private val city = City(1, "Milano", "Lombardia", "Italia", Coordinates(45.4642, 9.19), "Europe/Rome")

    private var now: Instant = Instant.parse("2026-09-24T08:00:00Z")
    private val clock = object : Clock() {
        override fun instant() = now
        override fun getZone(): ZoneId = ZoneOffset.UTC
        override fun withZone(zone: ZoneId?) = this
    }

    private var served = milan
    private val forecastApi = object : OpenMeteoForecastApi {
        override suspend fun forecast(
            latitude: Double, longitude: Double, current: String, hourly: String, daily: String, timezone: String,
            forecastDays: Int, minutely15: String, forecastQuarters: Int, pastQuarters: Int
        ) = served
    }

    /** One witness on [served]'s own hours; fails while [down]. */
    private inner class CountingWitnesses : OpenMeteoWitnessApi {
        var calls = 0
        var down = false
        override suspend fun witnesses(
            latitude: Double, longitude: Double, hourly: String, models: String, timezone: String, forecastDays: Int
        ): WitnessResponseDto {
            calls++
            if (down) throw IOException("down")
            val time = served.hourly.time
            fun column(value: Double) = JsonArray(time.map { JsonPrimitive(value) })
            return WitnessResponseDto(
                JsonObject(
                    mapOf(
                        "time" to JsonArray(time.map(::JsonPrimitive)),
                        "temperature_2m_ecmwf_ifs" to column(3.0),
                        "cloud_cover_ecmwf_ifs" to column(10.0)
                    )
                ),
                served.utcOffsetSeconds
            )
        }
    }

    private object NoAir : OpenMeteoAirQualityApi {
        override suspend fun current(
            latitude: Double, longitude: Double, current: String, timezone: String, hourly: String, forecastDays: Int
        ): AirQualityResponseDto = throw IOException("best effort")
    }

    private object NoGeocoding : OpenMeteoGeocodingApi {
        override suspend fun search(name: String, language: String, count: Int, format: String) = GeocodingResponseDto()
    }

    private object NoHistory : WeatherHistoryDao {
        override suspend fun insert(entry: WeatherHistoryEntry): Long = 1
        override suspend fun update(entry: WeatherHistoryEntry) = Unit
        override suspend fun historyFor(cityKey: String, limit: Int) = emptyList<WeatherHistoryEntry>()
        override suspend fun latestFor(cityKey: String): WeatherHistoryEntry? = null
        override suspend fun pruneCity(cityKey: String, cutoffEpochSeconds: Long, keepAtLeast: Int) = Unit
        override suspend fun prune(keep: Int) = Unit
        override suspend fun pruneForeign(liveKeys: List<String>, cutoffEpochSeconds: Long) = Unit
        override suspend fun setFiredRules(id: Long, firedRulesJson: String) = Unit
    }

    private val witnesses = CountingWitnesses()
    private val disk by lazy { ReportDiskCache(folder.root, json) }
    private val repository by lazy {
        WeatherRepository(
            forecastApi = forecastApi, airQualityApi = NoAir, geocodingApi = NoGeocoding, historyDao = NoHistory,
            diskCache = disk, clock = clock, witnessApi = witnesses
        )
    }

    private suspend fun fetchAfter(wait: Duration) {
        now += wait
        repository.getWeather(city, forceRefresh = true)
    }

    private suspend fun entry() = disk.read(city.cacheKey)!!

    @Test
    fun `an hourly job asks the witnesses every third hour`() = runTest {
        fetchAfter(Duration.ZERO)
        assertNull("they came with the forecast", entry().witnessedBest)
        repeat(2) { fetchAfter(Duration.ofHours(1)) }
        assertEquals(1, witnesses.calls)
        // Two minutes early, as a job may be: the third hour all the same.
        fetchAfter(Duration.ofMinutes(58))
        assertEquals(2, witnesses.calls)
    }

    @Test
    fun `the held ones keep their moment and the best_match they came with`() = runTest {
        fetchAfter(Duration.ZERO)
        val asked = now
        served = milan.copy(hourly = milan.hourly.copy(temperatureC = milan.hourly.temperatureC.map { it?.plus(1) }))
        repeat(2) {
            fetchAfter(Duration.ofHours(1))
            assertEquals(asked.toEpochMilli(), entry().witnessesAtEpochMs)
            assertEquals(milan.hourly.temperatureC, entry().witnessedBest!!.temperatureC)
        }
        assertNotNull(entry().witnesses)
    }

    @Test
    fun `off the forecast's hours they are asked again at once`() = runTest {
        fetchAfter(Duration.ZERO)
        // The day after: the week ends a day later than the one the witnesses were asked for.
        served = milan.copy(hourly = milan.hourly.copy(time = milan.hourly.time.map { "$it-later" }))
        runCatching { fetchAfter(Duration.ofHours(1)) }
        assertEquals(2, witnesses.calls)
        // A clock change between the two.
        served = milan
        fetchAfter(Duration.ofHours(4))
        served = milan.copy(utcOffsetSeconds = (milan.utcOffsetSeconds ?: 0) - 3_600)
        fetchAfter(Duration.ofHours(1))
        assertEquals(4, witnesses.calls)
    }

    @Test
    fun `an answer that does not come leaves the held ones, for one run of the models`() = runTest {
        fetchAfter(Duration.ZERO)
        witnesses.down = true
        fetchAfter(Duration.ofHours(3))
        assertNotNull(entry().witnesses)
        // Asked again at the next fetch, not three hours later.
        fetchAfter(Duration.ofHours(1))
        assertEquals(3, witnesses.calls)
        assertNotNull(entry().witnesses)
        fetchAfter(Duration.ofHours(2))
        assertNull(entry().witnesses)
    }
}
