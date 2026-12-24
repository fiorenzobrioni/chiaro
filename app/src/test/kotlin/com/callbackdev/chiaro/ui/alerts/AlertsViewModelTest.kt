package com.callbackdev.chiaro.ui.alerts

import android.app.Application
import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.data.CityStore
import com.callbackdev.chiaro.data.RuleStateStore
import com.callbackdev.chiaro.data.RuleStore
import com.callbackdev.chiaro.data.ServiceLocator
import com.callbackdev.chiaro.data.SettingsStore
import com.callbackdev.chiaro.data.WeatherRepository
import com.callbackdev.chiaro.data.local.ChiaroDatabase
import com.callbackdev.chiaro.data.warnings.AwarenessReader
import com.callbackdev.chiaro.data.warnings.OfficialWarningStore
import com.callbackdev.chiaro.data.local.WeatherHistoryEntry
import com.callbackdev.chiaro.data.remote.OpenMeteoAirQualityApi
import com.callbackdev.chiaro.data.remote.OpenMeteoForecastApi
import com.callbackdev.chiaro.data.remote.OpenMeteoGeocodingApi
import com.callbackdev.chiaro.data.remote.dto.AirQualityResponseDto
import com.callbackdev.chiaro.data.remote.dto.ForecastResponseDto
import com.callbackdev.chiaro.data.remote.dto.GeocodingResponseDto
import com.callbackdev.chiaro.domain.model.City
import com.callbackdev.chiaro.ui.endWork
import com.callbackdev.chiaro.domain.model.Coordinates
import com.callbackdev.chiaro.domain.model.notificationKey
import com.callbackdev.chiaro.domain.rules.NotificationRule
import com.callbackdev.chiaro.domain.rules.RuleCondition
import com.callbackdev.chiaro.domain.rules.RuleEngine
import com.callbackdev.chiaro.domain.rules.RuleOp
import com.callbackdev.chiaro.domain.rules.RulePlace
import com.callbackdev.chiaro.domain.rules.RuleTrigger
import com.callbackdev.chiaro.domain.rules.RuleWindow
import com.callbackdev.chiaro.domain.warnings.AwarenessAnswer
import com.callbackdev.chiaro.domain.warnings.AwarenessFeed
import com.callbackdev.chiaro.domain.warnings.AwarenessHazard
import com.callbackdev.chiaro.domain.warnings.AwarenessNotice
import com.callbackdev.chiaro.domain.warnings.WarningLevel
import com.callbackdev.chiaro.domain.warnings.WarningZoneIndex
import java.io.IOException
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.Json
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The page's own bookkeeping of the rules (15.4, 28 Oct 2026): a rule switched back on is
 * re-armed, and «last fired» is read off the history by id, by name only off the rows written
 * before 15.4. Real stores on temp files and a real in-memory history; the network is a stub
 * that fails, because nothing here needs a forecast, but for the rules bound to a place (15.11),
 * whose cards are read on the README's recorded Milan.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class AlertsViewModelTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val viewModels = mutableListOf<AlertsViewModel>()

    private fun prefs(name: String) = PreferenceDataStoreFactory.create(scope = scope) { tmp.newFile(name) }

    private val settingsStore = SettingsStore(prefs("settings.preferences_pb"))
    private val ruleStore = RuleStore(prefs("rules.preferences_pb"), Json)
    private val ruleStateStore = RuleStateStore(prefs("rule_state.preferences_pb"))
    private val cityStore = CityStore(prefs("cities.preferences_pb"), Json)
    private lateinit var database: ChiaroDatabase

    private val milan = City(
        id = 3173435, name = "Milano", region = "Lombardia", country = "Italia",
        coordinates = Coordinates(45.4642, 9.19), timezone = "Europe/Rome"
    )
    private val turin = City(
        id = 3165524, name = "Torino", region = "Piemonte", country = "Italia",
        coordinates = Coordinates(45.0703, 7.6869), timezone = "Europe/Rome"
    )
    private val now: Instant = Instant.parse("2026-10-28T08:00:00Z")
    private val warm = listOf(RuleCondition("current.temp_c", RuleOp.GTE, 20.0))

    private object NoForecast : OpenMeteoForecastApi {
        override suspend fun forecast(
            latitude: Double, longitude: Double, current: String, hourly: String, daily: String,
            timezone: String, forecastDays: Int, minutely15: String, forecastQuarters: Int, pastQuarters: Int
        ): ForecastResponseDto = throw IOException("no network in this test")
    }

    /** Milan as the README's pictures record it (`tools/record_readme_data.py`), fetched at
     * [Recorded.fetchedAt]. */
    private object Recorded : OpenMeteoForecastApi {
        val fetchedAt: Instant = Instant.parse("2026-09-25T10:10:22Z")
        private val json = Json { ignoreUnknownKeys = true }
        override suspend fun forecast(
            latitude: Double, longitude: Double, current: String, hourly: String, daily: String,
            timezone: String, forecastDays: Int, minutely15: String, forecastQuarters: Int, pastQuarters: Int
        ): ForecastResponseDto = json.decodeFromString(
            ForecastResponseDto.serializer(),
            checkNotNull(javaClass.getResource("/readme/forecast.json")).readText()
        )
    }

    private object NoAirQuality : OpenMeteoAirQualityApi {
        override suspend fun current(
            latitude: Double, longitude: Double, current: String, timezone: String, hourly: String, forecastDays: Int
        ): AirQualityResponseDto = throw IOException("best effort")
    }

    private object NoGeocoding : OpenMeteoGeocodingApi {
        override suspend fun search(name: String, language: String, count: Int, format: String) =
            GeocodingResponseDto()
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        database = Room.inMemoryDatabaseBuilder(context, ChiaroDatabase::class.java)
            .allowMainThreadQueries().build()
        // The scheduler's reconcile, run after every edit, reads the stores from here.
        ServiceLocator.overrideForTests(
            cityStore = cityStore, settingsStore = settingsStore,
            ruleStore = ruleStore, ruleStateStore = ruleStateStore
        )
    }

    @After
    fun tearDown() {
        endWork(viewModels)
        ServiceLocator.overrideForTests()
        database.close()
        scope.cancel()
        Dispatchers.resetMain()
    }

    private fun repository(forecast: OpenMeteoForecastApi, at: Instant) = WeatherRepository(
        forecastApi = forecast,
        airQualityApi = NoAirQuality,
        geocodingApi = NoGeocoding,
        historyDao = database.weatherHistoryDao(),
        clock = Clock.fixed(at, ZoneOffset.UTC)
    )

    private fun viewModel(
        forecast: OpenMeteoForecastApi = NoForecast,
        at: Instant = now,
        repository: WeatherRepository = repository(forecast, at),
        awarenessReader: AwarenessReader? = null,
        refreshWarnings: (suspend () -> Unit)? = null
    ) = AlertsViewModel(
        appContext = context,
        settingsStore = settingsStore,
        ruleStore = ruleStore,
        ruleStateStore = ruleStateStore,
        cityStore = cityStore,
        repository = repository,
        warningReader = null,
        clock = Clock.fixed(at, ZoneOffset.UTC),
        awarenessReader = awarenessReader,
        refreshWarnings = refreshWarnings
    ).also { viewModels += it }

    private suspend fun rule(name: String) = checkNotNull(ruleStore.add(name, warm, "m"))

    private suspend fun latched(key: String) = key in ruleStateStore.state.first().latched

    /** The stores write on their own threads: the test waits for what it asked to land. */
    private suspend fun await(condition: suspend () -> Boolean) {
        withTimeout(10_000) {
            while (!condition()) kotlinx.coroutines.delay(20)
        }
    }

    // ------------------------------------------------------------------ the second voice (20.2)

    @Test
    fun `the Aeronautica's answer follows the place - waiting, read, quiet, and none abroad`() = runBlocking {
        val store = OfficialWarningStore(prefs("warnings.preferences_pb"), Json { ignoreUnknownKeys = true })
        val reader = AwarenessReader(store) {
            WarningZoneIndex.decode(java.io.File("../core/data/src/main/assets/warning_zones_it.json").readText())
        }
        val lugano = City(
            id = 2659836, name = "Lugano", region = "Ticino", country = "Svizzera",
            coordinates = Coordinates(46.0037, 8.9511), timezone = "Europe/Zurich"
        )
        cityStore.add(milan)
        val viewModel = viewModel(awarenessReader = reader)
        suspend fun answer() = (viewModel.state.first { it is AlertsUiState.Content } as AlertsUiState.Content).awareness
        suspend fun awaitAnswer(condition: (AwarenessAnswer) -> Boolean) = await { condition(answer()) }

        // In Italy and never read: an answer of its own, not a silence.
        awaitAnswer { it == AwarenessAnswer.Waiting("Lombardia") }

        // Read, with a yellow fog ahead in Lombardia and nothing in Piemonte.
        store.setAwareness(
            AwarenessFeed(
                stamp = "s", readAt = now.minusSeconds(600), areas = setOf("IT003", "IT005"),
                notices = listOf(
                    AwarenessNotice(
                        id = "a:IT003", areaCode = "IT003", hazard = AwarenessHazard.FOG, level = WarningLevel.YELLOW,
                        onset = now.plusSeconds(3_600), expires = now.plusSeconds(36_000), sent = now.minusSeconds(7_200)
                    )
                )
            )
        )
        awaitAnswer { it is AwarenessAnswer.Read }
        val read = answer() as AwarenessAnswer.Read
        assertEquals(AwarenessHazard.FOG, read.awareness.hazards.single().hazard)
        assertFalse(read.stale)
        assertEquals(now.minusSeconds(600), read.checkedAt)

        // Another region of the same reading: read, and quiet.
        cityStore.add(turin)
        cityStore.setActive(turin)
        awaitAnswer { it is AwarenessAnswer.Read && it.awareness.region == "Piemonte" }
        assertTrue((answer() as AwarenessAnswer.Read).awareness.quiet)

        // Abroad the levels do not exist: nothing to draw.
        cityStore.add(lugano)
        cityStore.setActive(lugano)
        awaitAnswer { it == AwarenessAnswer.NotCovered }
    }

    // ------------------------------------------------------------------ the re-arm

    @Test
    fun `a rule switched back on is re-armed`() = runBlocking {
        cityStore.add(milan)
        val rule = rule("Caldo")
        val latch = RuleEngine.latchKey(milan.notificationKey, rule.id)
        ruleStateStore.record(RuleTrigger(rule, fingerprint = null, latchKey = latch, value = 21.0, at = null))
        await { latched(latch) }
        val viewModel = viewModel()

        // Off: nothing to re-arm at rest, the latch stays.
        viewModel.update(rule.copy(enabled = false))
        await { !ruleStore.rules.first().single().enabled }
        assertTrue(latched(latch))

        // On again: the worker never read it false while it was off, so the page unlatches it.
        viewModel.update(rule.copy(enabled = true))
        await { !latched(latch) }
        assertTrue(ruleStore.rules.first().single().enabled)
    }

    @Test
    fun `a rename leaves the latch alone`() = runBlocking {
        cityStore.add(milan)
        val rule = rule("Caldo")
        val latch = RuleEngine.latchKey(milan.notificationKey, rule.id)
        ruleStateStore.record(RuleTrigger(rule, fingerprint = null, latchKey = latch, value = 21.0, at = null))
        await { latched(latch) }

        viewModel().update(rule.copy(name = "Afa"))
        await { ruleStore.rules.first().single().name == "Afa" }
        assertTrue(latched(latch))
    }

    @Test
    fun `what re-arms, what does not`() {
        val on = NotificationRule(1, "Caldo", enabled = true, conditions = warm, message = "m")
        val off = on.copy(enabled = false)
        assertTrue(AlertsViewModel.rearms(before = off, after = on))
        assertFalse(AlertsViewModel.rearms(before = on, after = off))
        assertFalse(AlertsViewModel.rearms(before = on, after = on.copy(name = "Afa", message = "x")))
        assertTrue(AlertsViewModel.rearms(before = on, after = on.copy(conditions = listOf(warm[0].copy(threshold = 25.0)))))
        assertTrue(AlertsViewModel.rearms(before = on, after = on.copy(window = RuleWindow.Daylight)))
        // Where it is read (15.12): the latch is filed under the place.
        assertTrue(AlertsViewModel.rearms(before = on, after = on.copy(place = RulePlace(3165524, "Torino"))))
        assertFalse(
            AlertsViewModel.rearms(
                before = on.copy(place = RulePlace(3165524, "Torino")),
                after = on.copy(place = RulePlace(3165524, "Turin"))
            )
        )
    }

    // ------------------------------------------------------------------ «last fired»

    @Test
    fun `last fired is read by id, and by name off the rows written before`() = runBlocking {
        cityStore.add(milan)
        val bici = rule("Bici")
        val corsa = rule("Corsa")
        val nuoto = rule("Nuoto")
        // Renamed after it fired: its past is its id's.
        ruleStore.update(corsa.copy(name = "Jogging"))
        val dao = database.weatherHistoryDao()
        val earlier = now.minusSeconds(7_200)
        val later = now.minusSeconds(3_600)
        // A row written before 15.4: names only. «Corsa» there is nobody's now, by design.
        dao.insert(WeatherHistoryEntry(
            cityKey = milan.cacheKey, timestampEpochSeconds = earlier.epochSecond,
            forecastJson = "{}", firedRulesJson = """["Bici","Corsa"]"""
        ))
        // A row of the new form, written under the old name: the id finds it.
        dao.insert(WeatherHistoryEntry(
            cityKey = milan.cacheKey, timestampEpochSeconds = later.epochSecond,
            forecastJson = "{}", firedRulesJson = """["${corsa.id}:Corsa"]"""
        ))

        val content = withTimeout(10_000) {
            viewModel().state.first { it is AlertsUiState.Content } as AlertsUiState.Content
        }
        val fired = content.rules.associate { it.rule.id to it.lastFired }
        assertEquals(earlier, fired[bici.id])
        assertEquals(later, fired[corsa.id])
        assertNull(fired[nuoto.id])
        assertEquals(listOf("Bici", "Jogging", "Nuoto"), content.rules.map { it.rule.name })
    }

    @Test
    fun `two rules never share a past, and the newest firing wins`() = runBlocking {
        cityStore.add(milan)
        val bici = rule("Bici")
        val other = rule("Bici 2")
        val dao = database.weatherHistoryDao()
        val earlier = now.minusSeconds(7_200)
        val later = now.minusSeconds(3_600)
        dao.insert(WeatherHistoryEntry(
            cityKey = milan.cacheKey, timestampEpochSeconds = earlier.epochSecond,
            forecastJson = "{}", firedRulesJson = """["${bici.id}:Bici","${other.id}:Bici 2"]"""
        ))
        dao.insert(WeatherHistoryEntry(
            cityKey = milan.cacheKey, timestampEpochSeconds = later.epochSecond,
            forecastJson = "{}", firedRulesJson = """["${bici.id}:Bici"]"""
        ))

        val content = withTimeout(10_000) {
            viewModel().state.first { it is AlertsUiState.Content } as AlertsUiState.Content
        }
        val fired = content.rules.associate { it.rule.id to it.lastFired }
        assertEquals(later, fired[bici.id])
        assertEquals(earlier, fired[other.id])
    }

    // ------------------------------------------------------------------ the place (15.11-15.12)

    private val genoa = City(
        id = 3176219, name = "Genova", region = "Liguria", country = "Italia",
        coordinates = Coordinates(44.4056, 8.9463), timezone = "Europe/Rome"
    )

    /** Five minutes after the recording, as the README's pictures are read. */
    private val recordedNow: Instant = Recorded.fetchedAt.plusSeconds(300)

    private suspend fun bound(name: String, place: RulePlace) =
        rule(name).copy(place = place).also { ruleStore.update(it) }

    /** A rule bound to another saved place is read on that place's cache, says where on its
     * card, and reads «last fired» off that place's history (15.12); one bound to a place with
     * no forecast yet says so; one whose place is gone is marked from the moment it is, before
     * the job has switched it off, and read nowhere. */
    @Test
    fun `a rule bound elsewhere is read on its own place, and says where`() = runBlocking {
        cityStore.add(genoa)
        cityStore.add(turin)
        cityStore.add(milan) // the active place
        val repository = repository(Recorded, recordedNow)
        repository.getWeather(turin) // Turin's cache: the recording, mapped for Turin
        val firedThere = recordedNow.minusSeconds(3_600)
        val here = rule("Qui")
        val there = bound("Torino", RulePlace(turin.id, turin.name))
        val unseen = bound("Genova", RulePlace(genoa.id, genoa.name))
        val gone = bound("Bormio", RulePlace(3181554, "Bormio"))
        database.weatherHistoryDao().insert(WeatherHistoryEntry(
            cityKey = turin.cacheKey, timestampEpochSeconds = firedThere.epochSecond,
            forecastJson = "{}", firedRulesJson = """["${there.id}:Torino"]"""
        ))
        await { ruleStore.rules.first().count { it.place != null } == 3 }

        val content = withTimeout(10_000) {
            viewModel(Recorded, recordedNow, repository).state.first {
                it is AlertsUiState.Content && it.rules.count { card -> card.now != null } == 2
            } as AlertsUiState.Content
        }
        val cards = content.rules.associateBy { it.rule.id }
        assertNotNull(cards.getValue(here.id).now)
        assertNull(cards.getValue(here.id).place)
        assertNotNull(cards.getValue(there.id).now)
        assertEquals(RuleCardPlace.Saved("Torino"), cards.getValue(there.id).place)
        assertEquals(firedThere, cards.getValue(there.id).lastFired)
        assertNull(cards.getValue(unseen.id).now)
        assertEquals(RuleCardPlace.Saved("Genova", noForecast = true), cards.getValue(unseen.id).place)
        assertNull(cards.getValue(gone.id).now)
        assertEquals(RuleCardPlace.Gone("Bormio"), cards.getValue(gone.id).place)
        assertEquals(listOf(false, false, false, true), listOf(here, there, unseen, gone).map { cards.getValue(it.id).placeGone })
        assertEquals(listOf(milan, turin, genoa).map { it.id }.sorted(), content.savedPlaces.map { it.id }.sorted())
    }

    /** A bound place's forecast older than the stale bar says its age on the card's place line:
     * the page's title states the active place's, not this one's. */
    @Test
    fun `a bound place's old forecast says its age`() = runBlocking {
        cityStore.add(turin)
        cityStore.add(milan)
        val repository = repository(Recorded, recordedNow)
        repository.getWeather(turin)
        val there = bound("Torino", RulePlace(turin.id, turin.name))
        await { ruleStore.rules.first().single().place != null }

        // Three hours on, every hour polled: past the two-hour bar.
        val later = recordedNow.plusSeconds(3 * 3_600)
        val content = withTimeout(10_000) {
            viewModel(Recorded, later, repository).state.first {
                it is AlertsUiState.Content && (it.rules.single().place as? RuleCardPlace.Saved)?.staleSince != null
            } as AlertsUiState.Content
        }
        assertEquals(there.id, content.rules.single().rule.id)
        assertEquals(recordedNow, (content.rules.single().place as RuleCardPlace.Saved).staleSince)
    }

    /** The editor asks, so the editor fetches (15.12): a bound place with no forecast is
     * fetched once for the answer, and the cards find it in the cache. */
    @Test
    fun `the editor fetches a bound place it has no forecast for`() = runBlocking {
        cityStore.add(genoa)
        cityStore.add(milan)
        val repository = repository(Recorded, recordedNow)
        val rule = bound("Genova", RulePlace(genoa.id, genoa.name))
        await { ruleStore.rules.first().single().place != null }
        assertNull(repository.cachedReport(genoa))

        val answer = viewModel(Recorded, recordedNow, repository).preview(rule)

        assertTrue(answer !is RulePreview.NoData)
        assertNotNull(repository.cachedReport(genoa))
        // A place no longer saved has nothing to answer with.
        assertEquals(RulePreview.NoData, viewModel(Recorded, recordedNow, repository).preview(rule.copy(place = RulePlace(3181554, "Bormio"))))
    }

    /** Choosing where a rule holds binds it and re-arms it: a latch filed under the old place
     * would hold it silent under the new one. A rule whose place was gone comes back on, since
     * the place is what it was off for; one switched off by the reader stays off. */
    @Test
    fun `choosing a place binds, re-arms, and brings an orphan back on`() = runBlocking {
        cityStore.add(turin)
        cityStore.add(milan)
        val orphan = rule("Bormio").copy(place = RulePlace(3181554, "Bormio"), enabled = false)
            .also { ruleStore.update(it) }
        val resting = rule("Spenta").copy(enabled = false).also { ruleStore.update(it) }
        val latch = RuleEngine.latchKey(milan.notificationKey, orphan.id)
        ruleStateStore.record(RuleTrigger(orphan, fingerprint = null, latchKey = latch, value = 21.0, at = null))
        await { latched(latch) && ruleStore.rules.first().none { it.enabled } }
        val viewModel = viewModel()

        viewModel.choosePlace(orphan, turin)
        await { ruleStore.rules.first().first { it.id == orphan.id }.place?.id == turin.id }
        val moved = ruleStore.rules.first().first { it.id == orphan.id }
        assertEquals(RulePlace(turin.id, "Torino"), moved.place)
        assertTrue(moved.enabled)
        await { !latched(latch) }

        // Each choice ends by clearing the rule's latch: one is set first, so the test can see
        // the last write land and nothing is still writing when it ends.
        val restingLatch = RuleEngine.latchKey(milan.notificationKey, resting.id)
        ruleStateStore.record(RuleTrigger(resting, fingerprint = null, latchKey = restingLatch, value = 21.0, at = null))
        await { latched(restingLatch) }
        viewModel.choosePlace(resting, turin)
        await { !latched(restingLatch) }
        assertTrue(ruleStore.rules.first().first { it.id == resting.id }.place != null)
        assertFalse(ruleStore.rules.first().first { it.id == resting.id }.enabled)

        val turinLatch = RuleEngine.latchKey(turin.notificationKey, orphan.id)
        ruleStateStore.record(RuleTrigger(moved, fingerprint = null, latchKey = turinLatch, value = 21.0, at = null))
        await { latched(turinLatch) }
        viewModel.choosePlace(moved, null)
        await { !latched(turinLatch) }
        assertNull(ruleStore.rules.first().first { it.id == orphan.id }.place)
        assertTrue(ruleStore.rules.first().first { it.id == orphan.id }.enabled)
    }

    // ------------------------------------------------------------------ a slow line

    /** What is on disk is drawn at once; the documents land when they land (23 dic 2026). */
    @Test
    fun `the page does not wait for the documents it asks for`() = runBlocking {
        cityStore.add(milan)
        val asked = CompletableDeferred<Unit>()
        val viewModel = viewModel(refreshWarnings = {
            asked.complete(Unit)
            awaitCancellation()
        })
        withTimeout(10_000) {
            val content = viewModel.state.first { it is AlertsUiState.Content } as AlertsUiState.Content
            assertEquals("Milano", content.placeName)
            asked.await()
        }
    }
}
