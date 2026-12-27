package com.callbackdev.chiaro.sync

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.data.ServiceLocator
import com.callbackdev.chiaro.data.warnings.OfficialWarningStore
import com.callbackdev.chiaro.data.warnings.WarningFetchFailure
import com.callbackdev.chiaro.data.warnings.WarningFetchResult
import com.callbackdev.chiaro.data.warnings.WarningFetchState
import com.callbackdev.chiaro.data.warnings.WarningSource
import com.callbackdev.chiaro.domain.Alert
import com.callbackdev.chiaro.domain.model.City
import com.callbackdev.chiaro.domain.model.Coordinates
import com.callbackdev.chiaro.domain.model.WeatherReport
import com.callbackdev.chiaro.domain.rules.RuleTrigger
import com.callbackdev.chiaro.domain.settings.NotificationSettings
import com.callbackdev.chiaro.domain.settings.UnitSettings
import com.callbackdev.chiaro.domain.warnings.PlaceWarnings
import com.callbackdev.chiaro.domain.warnings.WarningBulletin
import com.callbackdev.chiaro.domain.warnings.WarningHazard
import com.callbackdev.chiaro.domain.warnings.WarningLevel
import com.callbackdev.chiaro.domain.warnings.WarningNotification
import com.callbackdev.chiaro.domain.warnings.WarningZoneIndex
import com.callbackdev.chiaro.domain.warnings.ZoneWarning
import java.io.File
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
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * The warnings leg of the job with a scripted source and a recording notifier: when
 * it asks the network, what it keeps, when it speaks.
 * The zone index is the real asset, read off the data module's tree.
 */
@RunWith(RobolectricTestRunner::class)
class OfficialWarningsStepTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val rome: ZoneId = ZoneId.of("Europe/Rome")
    private lateinit var store: OfficialWarningStore
    private val source = ScriptedSource()
    private val notifiers = RecordingNotifiers()

    private val milano = City(
        3_173_435, "Milano", "Lombardia", "Italia", Coordinates(45.4643, 9.1895), "Europe/Rome",
        countryCode = "IT", admin3 = "Comune di Milano"
    )
    private val lugano = City(
        2_659_836, "Lugano", "Ticino", "Svizzera", Coordinates(46.0037, 8.9511), "Europe/Zurich",
        countryCode = "CH", admin3 = "Lugano"
    )

    private val sept9: LocalDate = LocalDate.of(2026, 9, 9)

    @Before
    fun setUp() {
        store = OfficialWarningStore(
            PreferenceDataStoreFactory.create(scope = scope) {
                tmp.newFile("warnings-${System.nanoTime()}.preferences_pb")
            },
            Json { ignoreUnknownKeys = true }
        )
        val index = WarningZoneIndex.decode(File("../data/src/main/assets/warning_zones_it.json").readText())
        ServiceLocator.overrideForTests(
            warningStore = store,
            warningZoneIndex = index,
            warningSource = source
        )
    }

    @After
    fun tearDown() {
        ServiceLocator.overrideForTests()
        scope.cancel()
    }

    private fun row(day: LocalDate, hazard: WarningHazard, level: WarningLevel) =
        ZoneWarning("Lomb-09", day, hazard, level)

    private fun bulletin(issued: LocalDateTime, id: String, vararg rows: ZoneWarning) = WarningBulletin(
        id = id, issuedAt = issued, days = listOf(issued.toLocalDate(), issued.toLocalDate().plusDays(1)),
        note = null, warnings = rows.toList()
    )

    private fun fresh(bulletin: WarningBulletin, stamp: String = "20260909_1546") =
        WarningFetchResult.Fresh(bulletin, stamp, feedTag = "\"tag\"")

    private fun run(
        city: City = milano,
        at: LocalDateTime,
        settings: NotificationSettings = NotificationSettings(),
        force: Boolean = false,
        silent: Boolean = false
    ) = runBlocking {
        OfficialWarningsStep(context).run(
            active = city,
            cityKey = city.id.toString(),
            others = listOf(city),
            settings = settings,
            notifiers = if (silent) null else notifiers,
            force = force,
            now = at.atZone(rome).toInstant()
        )
    }

    @Test
    fun `a place outside every zone never touches the network`() {
        source.next = fresh(bulletin(sept9.atTime(15, 46), "B1", row(sept9, WarningHazard.THUNDERSTORM, WarningLevel.ORANGE)))
        run(city = lugano, at = sept9.atTime(16, 0))
        assertEquals(emptyList<WarningFetchState>(), source.calls)
        assertEquals(0, notifiers.warnings.size)
        // No place left to read (8 dic 2026): a notification still in the shade for one that
        // was graded is handed over with nothing to keep it, and goes when it is due.
        assertEquals(emptyList<Pair<City, PlaceWarnings?>>(), notifiers.rewritten.single().first)
        run(city = lugano, at = sept9.atTime(16, 10), silent = true)
        assertEquals(1, notifiers.rewritten.size)
    }

    @Test
    fun `a fresh bulletin is kept, and an orange one is announced once`() {
        val orange = bulletin(sept9.atTime(15, 46), "B1", row(sept9, WarningHazard.THUNDERSTORM, WarningLevel.ORANGE))
        source.next = fresh(orange)
        run(at = sept9.atTime(16, 0))

        val state = runBlocking { store.state("dpc").first() }
        assertEquals("20260909_1546", state.current?.stamp)
        assertEquals(orange, state.current?.bulletin)
        assertEquals("\"tag\"", state.feedTag)
        assertEquals(1, notifiers.warnings.size)
        assertEquals("3173435:warn:B1:ORANGE", notifiers.warnings.single().fingerprint)
        // The fingerprint, and the cell it told (23 set 2026): the next bulletin repeating
        // orange on the 9th will not be announced again.
        assertEquals(
            setOf("3173435:warn:B1:ORANGE", "3173435:told:2026-09-09:THUNDERSTORM:ORANGE"),
            runBlocking { store.notified.first() }
        )
        assertEquals(WarningFetchState(stamp = null, feedTag = null), source.calls.single())
    }

    @Test
    fun `today's bulletin in hand - the cadence waits an hour, and nothing is said twice`() {
        source.next = fresh(bulletin(sept9.atTime(15, 46), "B1", row(sept9, WarningHazard.THUNDERSTORM, WarningLevel.ORANGE)))
        run(at = sept9.atTime(16, 0))
        run(at = sept9.atTime(16, 20))
        assertEquals(1, source.calls.size)

        source.next = WarningFetchResult.Unchanged("\"tag\"")
        run(at = sept9.atTime(17, 5))
        assertEquals(2, source.calls.size)
        assertEquals(WarningFetchState(stamp = "20260909_1546", feedTag = "\"tag\""), source.calls.last())
        assertEquals(1, notifiers.warnings.size)
    }

    @Test
    fun `an update that raises the level is announced again`() {
        source.next = fresh(bulletin(sept9.atTime(15, 46), "B1", row(sept9, WarningHazard.THUNDERSTORM, WarningLevel.ORANGE)))
        run(at = sept9.atTime(16, 0))

        source.next = fresh(
            bulletin(
                sept9.atTime(17, 30), "B1",
                row(sept9, WarningHazard.THUNDERSTORM, WarningLevel.ORANGE),
                row(sept9, WarningHazard.HYDROGEOLOGICAL, WarningLevel.RED)
            ),
            stamp = "20260909_1730"
        )
        run(at = sept9.atTime(17, 40))

        assertEquals(listOf("3173435:warn:B1:ORANGE", "3173435:warn:B1:RED"), notifiers.warnings.map { it.fingerprint })
    }

    @Test
    fun `a failure keeps the bulletin in hand`() {
        val held = bulletin(sept9.minusDays(1).atTime(15, 19), "B0", row(sept9, WarningHazard.HYDRAULIC, WarningLevel.YELLOW))
        source.next = fresh(held, stamp = "20260908_1519")
        run(at = sept9.atTime(9, 0))
        source.next = WarningFetchResult.Failed(WarningFetchFailure.SERVICE)
        run(at = sept9.atTime(16, 0))
        assertEquals("20260908_1519", runBlocking { store.state("dpc").first() }.current?.stamp)
    }

    // --- the screen's own run (11 set 2026): fetches, never speaks -------------------

    @Test
    fun `a run with no notifiers keeps the bulletin and says nothing`() {
        val orange = bulletin(sept9.atTime(15, 46), "B1", row(sept9, WarningHazard.THUNDERSTORM, WarningLevel.ORANGE))
        source.next = fresh(orange)
        run(at = sept9.atTime(16, 0), silent = true)

        // The content landed: this is the whole point of the screen being able to ask.
        assertEquals("20260909_1546", runBlocking { store.state("dpc").first() }.current?.stamp)
        assertEquals(0, notifiers.warnings.size)
    }

    @Test
    fun `a silent run leaves the fingerprint unburnt, so the job can still speak`() {
        val orange = bulletin(sept9.atTime(15, 46), "B1", row(sept9, WarningHazard.THUNDERSTORM, WarningLevel.ORANGE))
        source.next = fresh(orange)
        run(at = sept9.atTime(16, 0), silent = true)
        assertEquals(0, notifiers.warnings.size)

        // The reader walked away; the job runs next and the warning is still news.
        source.next = WarningFetchResult.Unchanged("\"tag\"")
        run(at = sept9.atTime(17, 5))
        assertEquals(1, notifiers.warnings.size)
    }

    @Test
    fun `with the switch off the bulletin is kept and nothing is said`() {
        source.next = fresh(bulletin(sept9.atTime(15, 46), "B1", row(sept9, WarningHazard.THUNDERSTORM, WarningLevel.ORANGE)))
        run(at = sept9.atTime(16, 0), settings = NotificationSettings(officialWarnings = false))
        assertEquals("20260909_1546", runBlocking { store.state("dpc").first() }.current?.stamp)
        assertEquals(0, notifiers.warnings.size)
    }

    @Test
    fun `below the reader's threshold nothing is said, and green never is`() {
        source.next = fresh(bulletin(sept9.atTime(15, 46), "B1", row(sept9, WarningHazard.HYDRAULIC, WarningLevel.YELLOW)))
        run(at = sept9.atTime(16, 0), settings = NotificationSettings(officialWarningsFrom = WarningLevel.ORANGE))
        assertEquals(0, notifiers.warnings.size)
        run(at = sept9.atTime(16, 1), settings = NotificationSettings(officialWarningsFrom = WarningLevel.YELLOW))
        assertEquals(1, notifiers.warnings.size)

        source.next = fresh(bulletin(sept9.atTime(17, 0), "B2"), stamp = "20260909_1700")
        run(at = sept9.atTime(17, 30), force = true)
        assertEquals(1, notifiers.warnings.size)
    }

    /**
     * The committente's case (7 dic 2026): told at 16:00 that tomorrow is orange, the next
     * morning the notification is handed over to be written again for the new day, with the
     * bulletin as it reads that day, and nothing is announced twice.
     */
    @Test
    fun `every run that speaks hands the places over for their notifications to be written again`() {
        val sept10 = sept9.plusDays(1)
        source.next = fresh(bulletin(sept9.atTime(15, 46), "B1", row(sept10, WarningHazard.THUNDERSTORM, WarningLevel.ORANGE)))
        run(at = sept9.atTime(16, 0))
        val (places, today, zone) = notifiers.rewritten.last()
        assertEquals(sept9, today)
        assertEquals(rome, zone)
        assertEquals(listOf(milano), places.map { it.first })
        assertEquals(listOf(sept9, sept10), places.single().second!!.days.map { it.date })

        run(at = sept10.atTime(7, 0))
        assertEquals(1, notifiers.warnings.size)
        val (next, nextDay, _) = notifiers.rewritten.last()
        assertEquals(sept10, nextDay)
        assertEquals(listOf(sept10), next.single().second!!.days.map { it.date })
    }

    @Test
    fun `below the reader's threshold, or with the switch off or a silent run, nothing is written again`() {
        source.next = fresh(bulletin(sept9.atTime(15, 46), "B1", row(sept9, WarningHazard.THUNDERSTORM, WarningLevel.YELLOW)))
        run(at = sept9.atTime(16, 0), settings = NotificationSettings(officialWarningsFrom = WarningLevel.ORANGE))
        assertNull(notifiers.rewritten.single().first.single().second)
        run(at = sept9.atTime(17, 30), settings = NotificationSettings(officialWarnings = false))
        run(at = sept9.atTime(19, 0), silent = true)
        assertEquals(1, notifiers.rewritten.size)
    }

    @Test
    fun `an unposted notification keeps its chance`() {
        source.next = fresh(bulletin(sept9.atTime(15, 46), "B1", row(sept9, WarningHazard.THUNDERSTORM, WarningLevel.ORANGE)))
        notifiers.posts = false
        run(at = sept9.atTime(16, 0))
        assertEquals(1, notifiers.warnings.size)
        assertEquals(emptySet<String>(), runBlocking { store.notified.first() })

        notifiers.posts = true
        source.next = WarningFetchResult.Unchanged("\"tag\"")
        run(at = sept9.atTime(16, 10))
        assertEquals(2, notifiers.warnings.size)
        // The fingerprint, and the cell it told (23 set 2026): the next bulletin repeating
        // orange on the 9th will not be announced again.
        assertEquals(
            setOf("3173435:warn:B1:ORANGE", "3173435:told:2026-09-09:THUNDERSTORM:ORANGE"),
            runBlocking { store.notified.first() }
        )
    }

    private class ScriptedSource : WarningSource {
        override val id = "dpc"
        override val zone: ZoneId = ZoneId.of("Europe/Rome")
        var next: WarningFetchResult = WarningFetchResult.Unchanged(null)
        val calls = mutableListOf<WarningFetchState>()
        override suspend fun fetch(known: WarningFetchState, allowLargeDownload: Boolean): WarningFetchResult {
            calls += known
            return next
        }
    }

    private class RecordingNotifiers : SyncNotifiers {
        var posts = true
        val warnings = mutableListOf<WarningNotification>()
        override fun notificationsEnabled() = true
        override fun notifyAlert(
            alert: Alert, report: WeatherReport, units: UnitSettings, warnings: PlaceWarnings?,
            awareness: com.callbackdev.chiaro.domain.warnings.PlaceAwareness?,
            usAlerts: List<com.callbackdev.chiaro.domain.warnings.UsAlert>
        ) = true
        override fun notifyAwareness(
            notification: com.callbackdev.chiaro.domain.warnings.AwarenessNotification, now: java.time.Instant
        ) = true
        override fun notifyRule(
            trigger: RuleTrigger, cityLabel: String, report: WeatherReport, now: LocalDateTime, units: UnitSettings
        ) = true
        override suspend fun rearmSkyReminders() = Unit
        override fun notifyOfficialWarning(
            notification: WarningNotification, city: City, today: LocalDate, zone: java.time.ZoneId
        ): Boolean {
            warnings += notification
            return posts
        }
        val rewritten = mutableListOf<Triple<List<Pair<City, PlaceWarnings?>>, LocalDate, java.time.ZoneId>>()
        override fun refreshOfficialWarnings(
            places: List<Pair<City, PlaceWarnings?>>, today: LocalDate, zone: java.time.ZoneId
        ) {
            rewritten += Triple(places, today, zone)
        }
    }
}
