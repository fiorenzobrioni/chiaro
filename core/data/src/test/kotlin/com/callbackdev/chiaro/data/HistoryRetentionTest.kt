package com.callbackdev.chiaro.data

import android.content.Context
import android.database.sqlite.SQLiteFullException
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.data.local.ChiaroDatabase
import com.callbackdev.chiaro.data.local.ReportDiskCache
import com.callbackdev.chiaro.data.local.WeatherHistoryDao
import com.callbackdev.chiaro.data.local.WeatherHistoryEntry
import com.callbackdev.chiaro.data.remote.OpenMeteoAirQualityApi
import com.callbackdev.chiaro.data.remote.OpenMeteoForecastApi
import com.callbackdev.chiaro.data.remote.OpenMeteoGeocodingApi
import com.callbackdev.chiaro.data.remote.dto.AirQualityResponseDto
import com.callbackdev.chiaro.data.remote.dto.ForecastResponseDto
import com.callbackdev.chiaro.data.remote.dto.GeocodingResponseDto
import com.callbackdev.chiaro.domain.model.City
import com.callbackdev.chiaro.domain.model.Coordinates
import com.callbackdev.chiaro.domain.rules.NotificationRule
import com.callbackdev.chiaro.domain.rules.RuleCondition
import com.callbackdev.chiaro.domain.rules.RuleOp
import java.io.IOException
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * What the history keeps and for how long (14 ott 2026): one commit per fetch unless the
 * fetch lands inside the previous commit's window, the rules a commit lists only ever
 * added to, three days a place, never fewer than two rows, and the in-memory cache
 * holding only the places the app still follows.
 */
@RunWith(RobolectricTestRunner::class)
class HistoryRetentionTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val json = Json { ignoreUnknownKeys = true }
    private val milanResponse: ForecastResponseDto = json.decodeFromString(
        ForecastResponseDto.serializer(),
        javaClass.getResource("/openmeteo/milan-2026-09-24.json")!!.readText()
    )
    private lateinit var database: ChiaroDatabase

    private val start: Instant = Instant.parse("2026-09-24T08:00:00Z")

    private class MovableClock(var now: Instant) : Clock() {
        override fun getZone(): ZoneId = ZoneOffset.UTC
        override fun withZone(zone: ZoneId?): Clock = this
        override fun instant(): Instant = now
    }

    private inner class CountingForecastApi : OpenMeteoForecastApi {
        var calls = 0
        override suspend fun forecast(
            latitude: Double,
            longitude: Double,
            current: String,
            hourly: String,
            daily: String,
            timezone: String,
            forecastDays: Int,
            minutely15: String,
            forecastQuarters: Int, pastQuarters: Int
        ): ForecastResponseDto {
            calls++
            return milanResponse
        }
    }

    private object NoAirQuality : OpenMeteoAirQualityApi {
        override suspend fun current(
            latitude: Double,
            longitude: Double,
            current: String,
            timezone: String, hourly: String, forecastDays: Int
        ): AirQualityResponseDto = throw IOException("best effort")
    }

    private object NoGeocoding : OpenMeteoGeocodingApi {
        override suspend fun search(name: String, language: String, count: Int, format: String) =
            GeocodingResponseDto()
    }

    private val milan = City(1, "Milano", "Lombardia", "Italia", Coordinates(45.4642, 9.19), "Europe/Rome")
    private val turin = City(2, "Torino", "Piemonte", "Italia", Coordinates(45.0703, 7.6869), "Europe/Rome")

    private val clock = MovableClock(start)
    private val api = CountingForecastApi()
    private var housekept: Set<String>? = null

    private fun repository(
        liveKeys: Set<String>? = null,
        disk: ReportDiskCache? = null,
        dao: WeatherHistoryDao = database.weatherHistoryDao(),
        onCommitted: () -> Unit = {}
    ) = WeatherRepository(
        forecastApi = api,
        airQualityApi = NoAirQuality,
        geocodingApi = NoGeocoding,
        historyDao = dao,
        diskCache = disk,
        json = json,
        clock = clock,
        onHistoryCommitted = { onCommitted() },
        liveKeys = liveKeys?.let { keys -> suspend { keys } },
        onHousekeeping = { housekept = it }
    )

    private fun rule(id: Long, name: String) = NotificationRule(
        id = id, name = name, enabled = true,
        conditions = listOf(RuleCondition("current.temp_c", RuleOp.GT, 0.0)), message = "m"
    )

    private fun rows(city: City = milan) =
        runBlocking { database.weatherHistoryDao().historyFor(city.cacheKey, 1_000) }

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(context, ChiaroDatabase::class.java)
            .allowMainThreadQueries().build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `a pull inside the window rewrites the commit instead of standing beside it`() = runBlocking {
        val repository = repository()
        repository.getWeather(milan, forceRefresh = true)
        clock.now = start.plus(Duration.ofMinutes(5))
        repository.getWeather(milan, forceRefresh = true)
        clock.now = start.plus(Duration.ofMinutes(9))
        repository.getWeather(milan, forceRefresh = true)

        assertEquals(3, api.calls)
        assertEquals(listOf(start.plus(Duration.ofMinutes(9)).epochSecond), rows().map { it.timestampEpochSeconds })

        clock.now = start.plus(Duration.ofMinutes(25))
        repository.getWeather(milan, forceRefresh = true)
        assertEquals(2, rows().size)
    }

    /** A commit that stands for two fetches lists what fired on either. */
    @Test
    fun `the rules a commit lists are added to, never written over`() = runBlocking {
        val repository = repository()
        repository.getWeather(milan, forceRefresh = true)
        repository.recordFiredRules(milan, listOf(rule(1, "bici")))
        clock.now = start.plus(Duration.ofMinutes(5))
        repository.getWeather(milan, forceRefresh = true)
        repository.recordFiredRules(milan, listOf(rule(2, "ombrello"), rule(1, "bici")))

        val only = rows().single()
        assertEquals(listOf(FiredRule(1, "bici"), FiredRule(2, "ombrello")), repository.firedRules(only))
        // Written as `id:nome` (15.4), which is what a rename and a second «bici» survive.
        assertEquals("""["1:bici","2:ombrello"]""", only.firedRulesJson)
    }

    @Test
    fun `a place keeps three days of commits`() = runBlocking {
        val dao = database.weatherHistoryDao()
        listOf(5L, 4L, 2L, 1L).forEach { days ->
            dao.insert(
                WeatherHistoryEntry(
                    cityKey = milan.cacheKey,
                    timestampEpochSeconds = start.minus(Duration.ofDays(days)).epochSecond,
                    forecastJson = "{}"
                )
            )
        }

        repository().getWeather(milan, forceRefresh = true)

        assertEquals(
            listOf(start, start.minus(Duration.ofDays(1)), start.minus(Duration.ofDays(2))).map { it.epochSecond },
            rows().map { it.timestampEpochSeconds }
        )
    }

    /** A phone back from a week in a drawer still has a forecast to compare against. */
    @Test
    fun `never fewer than two commits, however old the last one is`() = runBlocking {
        val dao = database.weatherHistoryDao()
        listOf(10L, 9L).forEach { days ->
            dao.insert(
                WeatherHistoryEntry(
                    cityKey = milan.cacheKey,
                    timestampEpochSeconds = start.minus(Duration.ofDays(days)).epochSecond,
                    forecastJson = "{}"
                )
            )
        }

        repository().getWeather(milan, forceRefresh = true)

        assertEquals(
            listOf(start, start.minus(Duration.ofDays(9))).map { it.epochSecond },
            rows().map { it.timestampEpochSeconds }
        )
    }

    @Test
    fun `the in-memory cache keeps only the places the app follows`() = runBlocking {
        val repository = repository(liveKeys = setOf(milan.cacheKey))
        repository.getWeather(turin, forceRefresh = true)
        assertEquals(1, api.calls)

        // Turin is not followed: the next commit (Milan's) forgets it in memory, so asking
        // for it again inside the TTL goes back to the network (no disk cache here).
        repository.getWeather(milan, forceRefresh = true)
        assertEquals(setOf(milan.cacheKey), housekept)
        repository.getWeather(milan)
        assertEquals("Milan is still a hit", 2, api.calls)
        repository.getWeather(turin)
        assertEquals(3, api.calls)
    }

    /**
     * The clock set back two days (23 dic 2026): the report in hand is from the future, and
     * until then it was «fresh» until the clock caught up. In memory and on disk.
     */
    @Test
    fun `a report from the future is asked again, and the new one is a hit`() = runBlocking {
        val disk = ReportDiskCache(tmp.newFolder(), json)
        repository(disk = disk).getWeather(milan)
        clock.now = start.minus(Duration.ofDays(2))
        val reopened = repository(disk = disk)
        assertEquals(clock.now, reopened.getWeather(milan).systemInfo.lastSync)
        assertEquals(2, api.calls)
        reopened.getWeather(milan)
        assertEquals("the new one holds", 2, api.calls)

        clock.now = clock.now.minus(Duration.ofDays(1))
        assertEquals(clock.now, reopened.getWeather(milan).systemInfo.lastSync)
        assertEquals(3, api.calls)
    }

    /** A full disk costs the history a line, not the reader the forecast (23 dic 2026). */
    @Test
    fun `a history that cannot be written leaves the forecast, and the widgets their repaint`() = runBlocking {
        val real = database.weatherHistoryDao()
        val full = object : WeatherHistoryDao by real {
            override suspend fun insert(entry: WeatherHistoryEntry): Long = throw SQLiteFullException("disk full")
        }
        var repaints = 0
        val report = repository(liveKeys = setOf(milan.cacheKey), dao = full, onCommitted = { repaints++ })
            .getWeather(milan)
        assertEquals("Milano", report.location.city)
        assertEquals(1, repaints)
        assertEquals("the housekeeping still runs", setOf(milan.cacheKey), housekept)
        assertEquals(0, rows().size)
    }
}
