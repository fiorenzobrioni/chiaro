package com.callbackdev.chiaro.sync

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.data.ServiceLocator
import com.callbackdev.chiaro.data.warnings.AwarenessSource
import com.callbackdev.chiaro.data.warnings.OfficialWarningStore
import com.callbackdev.chiaro.domain.model.City
import com.callbackdev.chiaro.domain.Alert
import com.callbackdev.chiaro.domain.model.Coordinates
import com.callbackdev.chiaro.domain.model.WeatherReport
import com.callbackdev.chiaro.domain.rules.RuleTrigger
import com.callbackdev.chiaro.domain.settings.NotificationSettings
import com.callbackdev.chiaro.domain.settings.UnitSettings
import com.callbackdev.chiaro.domain.warnings.AwarenessHazard
import com.callbackdev.chiaro.domain.warnings.AwarenessNotification
import com.callbackdev.chiaro.domain.warnings.AwarenessStanding
import com.callbackdev.chiaro.domain.warnings.PlaceAwareness
import com.callbackdev.chiaro.domain.warnings.PlaceWarnings
import com.callbackdev.chiaro.domain.warnings.WarningLevel
import com.callbackdev.chiaro.domain.warnings.WarningNotification
import com.callbackdev.chiaro.domain.warnings.WarningZoneIndex
import java.io.File
import java.io.IOException
import java.time.Duration
import java.time.Instant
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

/**
 * The awareness leg of the job over the feed MeteoAlarm served for Italy on 4 dic 2026 (the
 * data module's fixture): when it asks the network, for whom, and that a look that fails
 * leaves the reading as it was. The zone index is the real asset.
 */
@RunWith(RobolectricTestRunner::class)
class AwarenessStepTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val context: Context = ApplicationProvider.getApplicationContext()
    private lateinit var store: OfficialWarningStore
    private val transport = Transport()

    private val milano = City(
        3_173_435, "Milano", "Lombardia", "Italia", Coordinates(45.4643, 9.1895), "Europe/Rome",
        countryCode = "IT", admin3 = "Comune di Milano"
    )
    private val roma = City(
        3_169_070, "Roma", "Lazio", "Italia", Coordinates(41.8919, 12.5113), "Europe/Rome",
        countryCode = "IT", admin3 = "Roma"
    )
    private val lugano = City(
        2_659_836, "Lugano", "Ticino", "Svizzera", Coordinates(46.0037, 8.9511), "Europe/Zurich",
        countryCode = "CH", admin3 = "Lugano"
    )

    private val morning: Instant = Instant.parse("2026-12-04T08:40:00Z")

    @Before
    fun setUp() {
        store = OfficialWarningStore(
            PreferenceDataStoreFactory.create(scope = scope) {
                tmp.newFile("warnings-${System.nanoTime()}.preferences_pb")
            },
            Json { ignoreUnknownKeys = true }
        )
        ServiceLocator.overrideForTests(
            warningStore = store,
            warningZoneIndex = WarningZoneIndex.decode(File("../data/src/main/assets/warning_zones_it.json").readText()),
            awarenessSource = AwarenessSource(OkHttpClient.Builder().addInterceptor(transport).build())
        )
    }

    @After
    fun tearDown() {
        ServiceLocator.overrideForTests()
        SyncDependencies.notifiers?.let { SyncDependencies.install(it, widgets = null) }
        scope.cancel()
    }

    private fun run(vararg places: City, at: Instant = morning, force: Boolean = false) =
        runBlocking { AwarenessStep(context).run(places.toList(), force = force, now = at) }

    private fun held() = runBlocking { store.awareness.first() }

    @Test
    fun `no place in Italy - not a byte, not a mark`() {
        run(lugano)
        assertTrue(transport.asked.isEmpty())
        assertNull(held())
        assertNull(runBlocking { store.awarenessAttempt.first() })
    }

    @Test
    fun `a place in Lombardia and one in Lazio - both regions read, the quiet one covered`() {
        run(milano, roma, lugano)
        val feed = held()!!
        assertEquals(setOf("IT003", "IT012"), feed.areas)
        assertEquals(setOf("IT003"), feed.notices.map { it.areaCode }.toSet())
        assertTrue(feed.unread.isEmpty())
    }

    @Test
    fun `inside the hour nothing is asked, past it one request, and a pull always asks`() {
        run(milano)
        transport.asked.clear()
        run(milano, at = morning.plus(Duration.ofMinutes(30)))
        assertTrue(transport.asked.isEmpty())
        run(milano, at = morning.plus(Duration.ofMinutes(61)))
        assertEquals(1, transport.asked.size)
        transport.asked.clear()
        run(milano, at = morning.plus(Duration.ofMinutes(70)), force = true)
        assertEquals(1, transport.asked.size)
    }

    @Test
    fun `the last place in Italy removed - the reading leaves the disk, and nothing is asked`() {
        run(milano)
        transport.asked.clear()
        run(lugano, at = morning.plus(Duration.ofMinutes(5)))
        assertTrue(transport.asked.isEmpty())
        assertNull(held())
        assertNull(runBlocking { store.awarenessAttempt.first() })
        assertNull(runBlocking { store.awarenessChecked.first() })
    }

    @Test
    fun `a look that finds the same stamp moves the hour of the answer, not the reading`() {
        run(milano)
        val first = held()!!
        assertEquals(morning, runBlocking { store.awarenessChecked.first() })
        val later = morning.plus(Duration.ofMinutes(61))
        run(milano, at = later)
        assertEquals(first, held())
        assertEquals(later, runBlocking { store.awarenessChecked.first() })
    }

    /** The widgets' sentence carries an orange (20.4): a new reading repaints them, the
     * same stamp found again does not. */
    @Test
    fun `a new reading repaints the widgets, the same stamp does not`() {
        var repaints = 0
        SyncDependencies.install(Notifiers(), object : SyncWidgets {
            override fun hasWidgets() = true
            override suspend fun repaintAll() { repaints++ }
            override suspend fun pinnedCities(): List<City> = emptyList()
        })
        run(milano)
        assertEquals(1, repaints)
        run(milano, at = morning.plus(Duration.ofMinutes(61)))
        assertEquals(1, repaints)
    }

    @Test
    fun `a place added in a region never read is read at once`() {
        run(milano)
        transport.asked.clear()
        run(milano, roma, at = morning.plus(Duration.ofMinutes(5)))
        assertTrue(transport.asked.isNotEmpty())
        assertEquals(setOf("IT003", "IT012"), held()!!.areas)
    }

    @Test
    fun `a look that fails keeps the reading in hand`() {
        run(milano)
        val before = held()
        transport.offline = true
        run(milano, at = morning.plus(Duration.ofHours(2)))
        assertEquals(before, held())
        // And the answer is as old as the last look that got through, not as this one.
        assertEquals(morning, runBlocking { store.awarenessChecked.first() })
    }

    // --- what the job says (20.3) --------------------------------------------------------

    private val notifiers = Notifiers()

    private fun speak(
        place: City,
        at: Instant = morning,
        settings: NotificationSettings = NotificationSettings(),
        vararg others: City
    ) = runBlocking {
        AwarenessStep(context).run(
            places = listOf(place) + others, now = at,
            speak = AwarenessStep.Speak(place, settings, notifiers)
        )
    }

    @Test
    fun `the region's level is said once, and not again by the next run`() {
        speak(milano)
        val said = notifiers.said.single()
        assertEquals("Lombardia", said.awareness.region)
        assertEquals(AwarenessHazard.FOG, said.awareness.hazards.single().hazard)
        assertEquals(WarningLevel.YELLOW, said.awareness.maxLevel)
        speak(milano, at = morning.plus(Duration.ofMinutes(61)))
        speak(milano, at = morning.plus(Duration.ofMinutes(130)))
        assertEquals(1, notifiers.said.size)
    }

    @Test
    fun `a run that does not speak burns nothing, so the job can still say it`() {
        run(milano)
        assertTrue(notifiers.said.isEmpty())
        assertTrue(runBlocking { store.awarenessNotified.first() }.isEmpty())
        speak(milano, at = morning.plus(Duration.ofMinutes(5)))
        assertEquals(1, notifiers.said.size)
    }

    @Test
    fun `a muted channel keeps its chance`() {
        notifiers.posts = false
        speak(milano)
        assertTrue(runBlocking { store.awarenessNotified.first() }.isEmpty())
        notifiers.posts = true
        speak(milano, at = morning.plus(Duration.ofMinutes(20)))
        assertEquals(2, notifiers.said.size)
        assertTrue(runBlocking { store.awarenessNotified.first() }.isNotEmpty())
    }

    @Test
    fun `the switch off, or from orange on a yellow day, says nothing`() {
        speak(milano, settings = NotificationSettings(awarenessNotices = false))
        speak(
            milano, at = morning.plus(Duration.ofMinutes(5)),
            settings = NotificationSettings(awarenessFrom = WarningLevel.ORANGE)
        )
        assertTrue(notifiers.said.isEmpty())
        assertTrue(runBlocking { store.awarenessNotified.first() }.isEmpty())
    }

    @Test
    fun `it speaks for the active place's region only, and never for a place abroad`() {
        // Roma is active and Lazio is quiet in the recording; Milano is only saved.
        speak(roma, others = arrayOf(milano))
        assertTrue(notifiers.said.isEmpty())
        speak(lugano, at = morning.plus(Duration.ofMinutes(5)), others = arrayOf(milano))
        assertTrue(notifiers.said.isEmpty())
    }

    @Test
    fun `a reading too old to answer is not announced`() {
        run(milano)
        transport.offline = true
        // Seven hours on, still inside the fog's window, and no look has got through since.
        speak(milano, at = morning.plus(Duration.ofHours(7)))
        assertTrue(notifiers.said.isEmpty())
    }

    /**
     * After the news, every region read is handed over with what its notification still has
     * to say (7 dic 2026): Lombardia its fog, Lazio nothing, which takes a notification away.
     */
    @Test
    fun `a run that speaks hands every region read over for its notification to be written again`() {
        speak(milano, others = arrayOf(roma))
        val regions = notifiers.rewritten.single()
        assertEquals(setOf("Lombardia", "Lazio"), regions.keys)
        val lombardia = regions.getValue("Lombardia") as AwarenessStanding.Says
        assertEquals(AwarenessHazard.FOG, lombardia.awareness.hazards.single().hazard)
        assertEquals(AwarenessStanding.Over, regions.getValue("Lazio"))
    }

    /**
     * The last place in Italy removed: no region is read, and a notification still in the shade
     * has nothing to keep it true (8 dic 2026). Before, the run stopped with the reading gone,
     * and the notification said «oggi» of yesterday until its own end.
     */
    @Test
    fun `with no place in Italy left, a run that speaks hands over no region`() {
        speak(milano)
        notifiers.rewritten.clear()
        speak(lugano, at = morning.plus(Duration.ofMinutes(5)))
        assertEquals(emptyMap<String, AwarenessStanding>(), notifiers.rewritten.single())
    }

    @Test
    fun `a run that does not speak, or with the switch off, writes nothing again`() {
        run(milano)
        speak(milano, at = morning.plus(Duration.ofMinutes(5)), settings = NotificationSettings(awarenessNotices = false))
        assertTrue(notifiers.rewritten.isEmpty())
    }

    @Test
    fun `what was told leaves the disk with the last place in Italy`() {
        speak(milano)
        assertTrue(runBlocking { store.awarenessNotified.first() }.isNotEmpty())
        run(lugano, at = morning.plus(Duration.ofMinutes(5)))
        assertTrue(runBlocking { store.awarenessNotified.first() }.isEmpty())
    }

    private class Notifiers : SyncNotifiers {
        var posts = true
        val said = mutableListOf<AwarenessNotification>()
        override fun notificationsEnabled() = true
        override fun notifyAlert(
            alert: Alert, report: WeatherReport, units: UnitSettings, warnings: PlaceWarnings?,
            awareness: PlaceAwareness?,
            usAlerts: List<com.callbackdev.chiaro.domain.warnings.UsAlert>
        ) = true
        override fun notifyRule(
            trigger: RuleTrigger, cityLabel: String, report: WeatherReport,
            now: java.time.LocalDateTime, units: UnitSettings
        ) = true
        override suspend fun rearmSkyReminders() = Unit
        override fun notifyOfficialWarning(
            notification: WarningNotification, city: City, today: java.time.LocalDate, zone: java.time.ZoneId
        ) = true
        override fun notifyAwareness(notification: AwarenessNotification, now: Instant): Boolean {
            said += notification
            return posts
        }
        val rewritten = mutableListOf<Map<String, AwarenessStanding>>()
        override fun refreshAwareness(regions: Map<String, AwarenessStanding>, now: Instant) {
            rewritten += regions
        }
    }

    /** The recorded feed, and for every CAP the recorded one re-addressed to Lombardia. */
    private class Transport : Interceptor {
        val asked = mutableListOf<String>()
        var offline = false
        private val feed = File("../data/src/test/resources/meteoalarm/italy_20261204.atom").readBytes()
        private val cap = File("../data/src/test/resources/meteoalarm/cap_fog_emilia_20261203.xml").readText()

        override fun intercept(chain: Interceptor.Chain): Response {
            val request = chain.request()
            asked += request.url.encodedPath
            if (offline) throw IOException("offline")
            val body = if (request.url.encodedPath.endsWith("meteoalarm-legacy-atom-italy")) {
                feed
            } else {
                cap.replace("261203103403.014", "261203103403." + request.url.encodedPath.takeLast(6))
                    .replace("<value>IT008</value>", "<value>IT003</value>")
                    .toByteArray()
            }
            return Response.Builder()
                .request(request).protocol(Protocol.HTTP_1_1).code(200).message("OK")
                .body(body.toResponseBody(null))
                .build()
        }
    }
}
