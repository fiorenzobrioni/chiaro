package com.callbackdev.chiaro.sync

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.data.ServiceLocator
import com.callbackdev.chiaro.data.warnings.UsAlertSource
import com.callbackdev.chiaro.data.warnings.UsAlertStore
import com.callbackdev.chiaro.domain.Alert
import com.callbackdev.chiaro.domain.model.City
import com.callbackdev.chiaro.domain.model.Coordinates
import com.callbackdev.chiaro.domain.model.GpsCityId
import com.callbackdev.chiaro.domain.model.WeatherReport
import com.callbackdev.chiaro.domain.rules.RuleTrigger
import com.callbackdev.chiaro.domain.settings.NotificationSettings
import com.callbackdev.chiaro.domain.settings.UnitSettings
import com.callbackdev.chiaro.domain.warnings.AwarenessNotification
import com.callbackdev.chiaro.domain.warnings.PlaceAwareness
import com.callbackdev.chiaro.domain.warnings.PlaceWarnings
import com.callbackdev.chiaro.domain.warnings.UsAlert
import com.callbackdev.chiaro.domain.warnings.WarningLevel
import com.callbackdev.chiaro.domain.warnings.WarningNotification
import java.io.IOException
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class UsAlertsStepTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val context: Context = ApplicationProvider.getApplicationContext()
    private lateinit var store: UsAlertStore
    private val asked = mutableListOf<String>()
    private var answer: String? = WIND
    private val notifiers = Notifiers()
    private val now: Instant = Instant.parse("2026-12-27T18:00:00Z")

    private val newYork = City(5128581, "New York", "New York", "USA", Coordinates(40.7143, -74.006), "America/New_York", countryCode = "US")
    private val milano = City(3173435, "Milano", "Lombardia", "Italia", Coordinates(45.4643, 9.1895), "Europe/Rome", countryCode = "IT")

    @Before
    fun setUp() {
        store = UsAlertStore(
            PreferenceDataStoreFactory.create(scope = scope) { tmp.newFile("us-${System.nanoTime()}.preferences_pb") },
            Json { ignoreUnknownKeys = true }
        )
        val client = OkHttpClient.Builder().addInterceptor(
            Interceptor { chain ->
                asked += chain.request().url.toString()
                Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1).code(200).message("-")
                    .body((answer ?: throw IOException("off")).toResponseBody()).build()
            }
        ).build()
        ServiceLocator.overrideForTests(usAlertSource = UsAlertSource(client), usAlertStore = store)
    }

    @After
    fun tearDown() {
        ServiceLocator.overrideForTests()
        SyncDependencies.notifiers?.let { SyncDependencies.install(it, widgets = null) }
        scope.cancel()
    }

    private fun run(
        active: City = newYork, followed: List<City> = listOf(milano), at: Instant = now, from: WarningLevel = WarningLevel.YELLOW, on: Boolean = true
    ) = runBlocking {
        UsAlertsStep(context).run(
            active, followed,
            NotificationSettings(officialWarnings = on, officialWarningsFrom = from), notifiers, now = at
        )
    }

    private fun held() = runBlocking { store.readings.first() }

    @Test
    fun `no place in the United States - not a byte, and what was held leaves`() {
        run()
        assertEquals(1, held().size)
        asked.clear()
        run(active = milano)
        assertTrue(asked.isEmpty())
        assertTrue(held().isEmpty())
    }

    @Test
    fun `it asks once an hour, says an alert once and survives the disk`() {
        run()
        run(at = now.plus(Duration.ofMinutes(20)))
        assertEquals(1, asked.size)
        run(at = now.plus(Duration.ofMinutes(60)))
        assertEquals(2, asked.size)
        assertEquals(listOf(listOf("High Wind Watch")), notifiers.said)
        val alert = held().getValue(newYork.cacheKey).alerts.single()
        assertEquals("KOKX.HW.A.0001.2026", alert.key)
        assertEquals("NWS New York NY", alert.office)
    }

    @Test
    fun `the widgets are drawn again when the alerts change, not at every look`() {
        var painted = 0
        SyncDependencies.install(notifiers, object : SyncWidgets {
            override fun hasWidgets() = true
            override suspend fun repaintAll() { painted++ }
            override suspend fun pinnedCities(): List<City> = emptyList()
        })
        run()
        run(at = now.plus(Duration.ofHours(1)))
        assertEquals(1, painted)
        answer = """{"features":[]}"""
        run(at = now.plus(Duration.ofHours(2)))
        assertEquals(2, painted)
    }

    @Test
    fun `a look that does not come keeps the reading and its age`() {
        run()
        answer = null
        run(at = now.plus(Duration.ofHours(2)))
        assertEquals(now, held().getValue(newYork.cacheKey).checkedAt)
        // What it held still stands there: nothing to take away.
        assertEquals(listOf("High Wind Watch"), notifiers.standing[newYork])
    }

    @Test
    fun `a muted channel keeps its chance, a switch off says nothing`() {
        run(on = false)
        assertTrue(notifiers.said.isEmpty())
        notifiers.posts = false
        run(at = now.plus(Duration.ofHours(1)))
        notifiers.posts = true
        run(at = now.plus(Duration.ofHours(2)))
        assertEquals(2, notifiers.said.size)
    }

    @Test
    fun `an alert the service withdrew leaves the shade`() {
        run()
        answer = """{"features":[]}"""
        run(at = now.plus(Duration.ofHours(1)))
        assertEquals(emptyList<String>(), notifiers.standing[newYork])
    }

    @Test
    fun `one alert withdrawn of two - nothing new to say, and what is left is handed on`() {
        val fog = WIND.replace("High Wind Watch", "Dense Fog Advisory").replace("HW.A.0001", "FG.Y.0002").replace("urn:1", "urn:2")
        answer = WIND.removeSuffix("]}") + "," + fog.removePrefix("""{"features":[""")
        run()
        // Just told: the shade may not have it yet, and is left alone.
        assertNull(notifiers.standing.getValue(newYork))
        answer = fog
        run(at = now.plus(Duration.ofHours(1)))
        assertEquals(1, notifiers.said.size)
        assertEquals(listOf("Dense Fog Advisory"), notifiers.standing[newYork])
    }

    @Test
    fun `a place that is not the active one any more is still looked after, a removed one is let go`() {
        run()
        answer = """{"features":[]}"""
        run(active = milano, followed = listOf(newYork), at = now.plus(Duration.ofHours(1)))
        assertEquals(mapOf(newYork to emptyList<String>()), notifiers.standing)
        run(active = milano, at = now.plus(Duration.ofHours(2)))
        assertTrue(notifiers.standing.isEmpty())
        assertEquals(1, notifiers.said.size)
    }

    @Test
    fun `an answer not read whole takes nothing away`() {
        run()
        answer = """{"features":[{"properties":{"event":"Tornado Warning","status":"Actual","category":"Met"}}]}"""
        run(at = now.plus(Duration.ofHours(1)))
        assertTrue(held().getValue(newYork.cacheKey).unread)
        assertNull(notifiers.standing.getValue(newYork))
    }

    @Test
    fun `the position on a saved place is one look and two notifications to keep`() {
        val here = newYork.copy(id = GpsCityId)
        run(active = here, followed = listOf(newYork))
        assertEquals(1, asked.size)
        assertEquals(setOf(here, newYork), notifiers.standing.keys)
    }

    private class Notifiers : SyncNotifiers {
        val said = mutableListOf<List<String>>()
        /** What the last run handed on for the shade, place by place; null leaves a place's as it is. */
        var standing = emptyMap<City, List<String>?>()
        var posts = true
        override fun notificationsEnabled() = true
        override fun notifyAlert(
            alert: Alert, report: WeatherReport, units: UnitSettings, warnings: PlaceWarnings?,
            awareness: PlaceAwareness?, usAlerts: List<UsAlert>
        ) = true
        override fun notifyRule(
            trigger: RuleTrigger, cityLabel: String, report: WeatherReport, now: LocalDateTime, units: UnitSettings
        ) = true
        override suspend fun rearmSkyReminders() = Unit
        override fun notifyOfficialWarning(
            notification: WarningNotification, city: City, today: LocalDate, zone: ZoneId
        ) = true
        override fun notifyAwareness(notification: AwarenessNotification, now: Instant) = true
        override fun notifyUsAlerts(city: City, alerts: List<UsAlert>, now: Instant): Boolean {
            said += alerts.map { it.event }
            return posts
        }
        override fun refreshUsAlerts(places: List<Pair<City, List<UsAlert>?>>, now: Instant) {
            standing = places.associate { (city, alerts) -> city to alerts?.map { it.event } }
        }
    }

    private companion object {
        val WIND = """{"features":[{"properties":{"id":"urn:1","status":"Actual","messageType":"Alert","category":"Met",
            "event":"High Wind Watch","senderName":"NWS New York NY","sent":"2026-12-27T12:00:00-05:00",
            "onset":"2026-12-29T10:00:00-05:00","expires":"2026-12-28T04:00:00-05:00","ends":"2026-12-30T01:00:00-05:00",
            "description":"Winds","instruction":"Watch","parameters":{"VTEC":["/O.NEW.KOKX.HW.A.0001.261229T1500Z-261230T0600Z/"]}}}]}"""
    }
}
