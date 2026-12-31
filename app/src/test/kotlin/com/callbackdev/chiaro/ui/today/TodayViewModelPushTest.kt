package com.callbackdev.chiaro.ui.today

import android.app.Application
import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.lifecycle.ViewModelStore
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.data.CityStore
import com.callbackdev.chiaro.data.LocationProvider
import com.callbackdev.chiaro.data.ServiceLocator
import com.callbackdev.chiaro.data.SettingsStore
import com.callbackdev.chiaro.data.WeatherRepository
import com.callbackdev.chiaro.data.WorkspaceStore
import com.callbackdev.chiaro.data.local.ChiaroDatabase
import com.callbackdev.chiaro.data.remote.OpenMeteoAirQualityApi
import com.callbackdev.chiaro.data.remote.OpenMeteoForecastApi
import com.callbackdev.chiaro.data.remote.OpenMeteoGeocodingApi
import com.callbackdev.chiaro.data.remote.dto.AirQualityResponseDto
import com.callbackdev.chiaro.data.remote.dto.ForecastResponseDto
import com.callbackdev.chiaro.data.remote.dto.GeocodingResponseDto
import com.callbackdev.chiaro.data.warnings.AwarenessReader
import com.callbackdev.chiaro.data.warnings.OfficialWarningReader
import com.callbackdev.chiaro.data.warnings.OfficialWarningStore
import com.callbackdev.chiaro.domain.model.City
import com.callbackdev.chiaro.ui.endWork
import com.callbackdev.chiaro.domain.model.Coordinates
import com.callbackdev.chiaro.domain.model.GeoFix
import com.callbackdev.chiaro.domain.warnings.AwarenessFeed
import com.callbackdev.chiaro.domain.warnings.AwarenessHazard
import com.callbackdev.chiaro.domain.warnings.AwarenessNotice
import com.callbackdev.chiaro.domain.warnings.WarningLevel
import com.callbackdev.chiaro.domain.warnings.WarningZoneIndex
import com.callbackdev.chiaro.data.PowerSaveState
import com.callbackdev.chiaro.domain.RadarAbsence
import com.callbackdev.chiaro.domain.RadarArea
import com.callbackdev.chiaro.domain.RadarLook
import com.callbackdev.chiaro.domain.RadarMosaic
import com.callbackdev.chiaro.domain.RadarSight
import com.callbackdev.chiaro.domain.WmoCode
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import java.io.IOException
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset
import java.util.concurrent.Executors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExecutorCoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.serialization.json.Json
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The page's last state is built from the last values (4 dic 2026). Today's collectors push
 * from several threads; before the push was put in line, the bulletin's push could read the
 * Aeronautica's levels as not yet there and send after the push that had them, and the row
 * stayed off the page until the minute tick or a pull: the committente met it on the phone on
 * every return to Today, and this test lost the row on two returns in eight.
 *
 * Real stores on temp files, the README's recorded Milan as the forecast (cached after the
 * first page, as on a phone coming back), a real main thread, and a yellow fog in hand.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class TodayViewModelPushTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val viewModels = mutableListOf<TodayViewModel>()
    private fun prefs(name: String) = PreferenceDataStoreFactory.create(scope = scope) { tmp.newFile(name) }

    private val settingsStore = SettingsStore(prefs("settings.preferences_pb"))
    private val cityStore = CityStore(prefs("cities.preferences_pb"), Json)
    private val workspaceStore = WorkspaceStore(prefs("workspace.preferences_pb"))
    private val warningStore = OfficialWarningStore(prefs("warnings.preferences_pb"), Json { ignoreUnknownKeys = true })
    private val index by lazy {
        WarningZoneIndex.decode(java.io.File("../core/data/src/main/assets/warning_zones_it.json").readText())
    }
    private lateinit var database: ChiaroDatabase
    private lateinit var main: ExecutorCoroutineDispatcher

    private val milan = City(
        id = 3173435, name = "Milano", region = "Lombardia", country = "Italia",
        coordinates = Coordinates(45.4642, 9.19), timezone = "Europe/Rome", countryCode = "IT"
    )

    /** Five minutes after the recording was fetched: the forecast is current. */
    private val now: Instant = Instant.parse("2026-09-25T10:15:22Z")

    private object Recorded : OpenMeteoForecastApi {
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
        override suspend fun search(name: String, language: String, count: Int, format: String) = GeocodingResponseDto()
    }

    private object NoLocation : LocationProvider {
        override suspend fun currentFix(maxAge: Duration, timeout: Duration): GeoFix = throw IOException("none")
    }

    @Before
    fun setUp() {
        // A real thread for viewModelScope: the race is between threads, and the page's own
        // five-second stop must really elapse.
        main = Executors.newSingleThreadExecutor().asCoroutineDispatcher()
        Dispatchers.setMain(main)
        database = Room.inMemoryDatabaseBuilder(context, ChiaroDatabase::class.java).allowMainThreadQueries().build()
        ServiceLocator.overrideForTests(cityStore = cityStore, settingsStore = settingsStore)
    }

    @After
    fun tearDown() {
        endWork(viewModels)
        ServiceLocator.overrideForTests()
        database.close()
        scope.cancel()
        Dispatchers.resetMain()
        main.close()
    }

    private fun viewModel(
        saving: Boolean = false,
        at: Instant = now,
        radarLast: (suspend (City) -> RadarLook?)? = null,
        radarHeight: (suspend (RadarArea) -> Double?)? = null,
        radarAt: (suspend (City, Instant, Boolean, Boolean) -> RadarLook?)? = null
    ): TodayViewModel {
        val clock = Clock.fixed(at, ZoneOffset.UTC)
        return TodayViewModel(
            repository = WeatherRepository(
                forecastApi = Recorded, airQualityApi = NoAirQuality, geocodingApi = NoGeocoding,
                historyDao = database.weatherHistoryDao(), clock = clock
            ),
            cityStore = cityStore,
            settingsStore = settingsStore,
            workspaceStore = workspaceStore,
            locationProvider = NoLocation,
            warnings = OfficialWarningReader(warningStore, { index }),
            // What a look that finds the same stamp does: no new reading, nothing to re-emit.
            fetchWarnings = { _ ->
                warningStore.markAwarenessAttempt(now)
                warningStore.markAwarenessChecked(now)
            },
            awareness = AwarenessReader(warningStore) { index },
            radarAt = radarAt,
            radarLast = radarLast,
            radarHeight = radarHeight,
            powerSave = PowerSaveState { saving },
            clock = clock
        ).also { viewModels += it }
    }

    @Test
    fun `the row of the Aeronautica is on the page every time Today comes back`() = runBlocking {
        cityStore.add(milan)
        warningStore.setAwareness(
            AwarenessFeed(
                stamp = "s", readAt = now.minusSeconds(600), areas = setOf("IT003"),
                notices = listOf(
                    AwarenessNotice(
                        id = "a:IT003", areaCode = "IT003", hazard = AwarenessHazard.FOG, level = WarningLevel.YELLOW,
                        onset = now.minusSeconds(3_600), expires = now.plusSeconds(36_000), sent = now.minusSeconds(7_200)
                    )
                )
            )
        )
        // The same page leaving and coming back, as Today does under Sky and Alerts: its flow
        // stops five seconds after the last look and starts again on the next, with the
        // report in the cache from the first round.
        val store = ViewModelStore()
        val vm = viewModel().also { store.put("today", it) }
        val last = (1..ROUNDS).map {
            var seen: TodayUiState = TodayUiState.Starting
            val job = launch(Dispatchers.Default) {
                vm.stateFor(PlacePage.Saved(milan)).collect { seen = it }
            }
            delay(1_500)
            job.cancel()
            delay(5_500)
            (seen as? TodayUiState.Content)?.awareness?.hazards?.map { it.hazard }
        }
        store.clear()
        assertEquals(List(ROUNDS) { listOf(AwarenessHazard.FOG) }, last)
    }

    /** 27 dic 2026: the page goes out on the forecast and takes the radar's word when it comes. */
    @Test
    fun `the radar's rain reaches the hero, and a radar that fails leaves the forecast`() = runBlocking {
        cityStore.add(milan)
        fun hero(vm: TodayViewModel) = vm.stateFor(PlacePage.Saved(milan)).filterIsInstance<TodayUiState.Content>()
        val seen = hero(viewModel { _, at, _, _ -> delay(300); RadarLook.Seen(RadarSight(at.minusSeconds(600), 3.0, 3.0)) })
        val wet = withTimeout(20_000) { seen.first { it.report.current.radar != null } }
        assertTrue(WmoCode.isPrecipitation(wet.report.current.condition.wmoCode))
        val failing = hero(viewModel { _, _, _, _ -> throw IOException("off") })
        val without = withTimeout(20_000) { failing.first { it.radarHere?.absence != null } }
        assertEquals(RadarAbsence.UNAVAILABLE, without.radarHere?.absence)
        assertNull(without.report.current.radar)
        val saving = hero(viewModel(saving = true) { _, _, _, _ -> error("never asked") })
        assertEquals(RadarAbsence.PAUSED, withTimeout(20_000) { saving.first { it.radarHere?.absence != null } }.radarHere?.absence)
    }

    /** 27 dic 2026: the cards read the job's last look, and Today under battery saver said it was not raining. */
    @Test
    fun `under battery saver the page reads the look the cards read, and asks nothing`() = runBlocking {
        cityStore.add(milan)
        fun page(last: RadarLook?) = viewModel(saving = true, radarLast = { last }) { _, _, _, _ -> error("never asked") }
            .stateFor(PlacePage.Saved(milan)).filterIsInstance<TodayUiState.Content>()
        val wet = withTimeout(20_000) {
            page(RadarLook.Seen(RadarSight(now.minusSeconds(600), 3.0, 3.0))).first { it.report.current.radar != null || it.radarHere?.absence != null }
        }
        assertTrue(WmoCode.isPrecipitation(wet.report.current.condition.wmoCode))
        assertNull(wet.radarHere?.absence)
        // One too old says nothing on a card either: the page says why it has no newer one.
        val old = withTimeout(20_000) {
            page(RadarLook.Seen(RadarSight(now.minusSeconds(1_600), 3.0, 3.0))).first { it.radarHere?.absence != null }
        }
        assertEquals(RadarAbsence.PAUSED, old.radarHere?.absence)
        assertNull(old.report.current.radar)
    }

    private companion object {
        /** Two returns in eight lost the row before the fix: sixteen leave little to chance. */
        const val ROUNDS = 16
    }

    private val around = RadarArea(
        now.minusSeconds(600), 151, FloatArray(151 * 151) { 3f }, 0.5, -0.5, -75.0, 75.0
    )

    /**
     * Out of Italy (31 dic 2026) the page has the image and its card, and the top stays the forecast's: a radar that misses one rain in two, two in three in
     * winter, takes nothing away and puts nothing in.
     */
    @Test
    fun `abroad the radar's image is on the page and the top is the forecast's`() = runBlocking {
        val abroad = milan.copy(countryCode = "FR")
        cityStore.add(abroad)
        val image = RadarArea(
            now.minusSeconds(900), 101, FloatArray(101 * 101) { 3f }, 1.0, -1.0, -100.0, 100.0,
            mosaic = RadarMosaic.EUROPE, squareKm = 2, reachKm = 75
        )
        var silent = false
        val model = viewModel { _, _, _, _ ->
            if (silent) RadarLook.NoAnswer else RadarLook.Seen(RadarSight(now.minusSeconds(900), 3.0, 3.0, RadarMosaic.EUROPE), image)
        }
        val content = model.stateFor(PlacePage.Saved(abroad)).filterIsInstance<TodayUiState.Content>()
        val seen = withTimeout(20_000) { content.first { it.radarView != null } }
        assertNull(seen.report.current.radar)
        assertNull(seen.report.current.votedRain)
        assertTrue(seen.radarHere!!.view != null && seen.radarHere!!.absence == null)
        silent = true
        val watching = launch(Dispatchers.Default) { content.collect {} }
        model.radarRetry(abroad)
        val mute = withTimeout(20_000) { content.first { it.radarHere?.absence != null } }
        assertEquals(seen.report.current.condition, mute.report.current.condition)
        watching.cancel()
        // And where there is no image there is no row: New York.
        val far = milan.copy(id = 77, countryCode = "US", coordinates = com.callbackdev.chiaro.domain.model.Coordinates(40.7, -74.0))
        assertNull(com.callbackdev.chiaro.data.radar.RadarSource.mosaicOf(far))
    }

    /** 28 dic 2026: past five seconds the flow starts again, and the page went back to the forecast's sky until the radar had answered. */
    @Test
    fun `coming back to Today finds the radar's rain where it was`() = runBlocking {
        cityStore.add(milan)
        var looks = 0
        val page = viewModel { _, _, _, _ ->
            if (looks++ > 0) delay(700)
            RadarLook.Seen(RadarSight(now.minusSeconds(600), 3.0, 3.0), around)
        }.stateFor(PlacePage.Saved(milan))
        withTimeout(20_000) { page.filterIsInstance<TodayUiState.Content>().first { it.radarView != null } }
        delay(6_000)
        val seen = java.util.concurrent.CopyOnWriteArrayList<TodayUiState.Content>()
        val watching = launch(Dispatchers.Default) { page.filterIsInstance<TodayUiState.Content>().collect { seen += it } }
        delay(2_000)
        watching.cancel()
        assertEquals(2, looks)
        assertTrue(seen.isNotEmpty())
        assertTrue(seen.all { it.radarView != null && WmoCode.isPrecipitation(it.report.current.condition.wmoCode) })
    }

    /** 29 dic 2026: «rain or snow» comes with its image, never a moment after it, and a radar that falls silent does not take it back. */
    @Test
    fun `what the ground under the rain says is told with the image`() = runBlocking {
        cityStore.add(milan)
        // The recording's own morning: the hour of now has its snow line, at some 1 500 m.
        val at = Instant.parse("2026-11-23T10:15:00Z")
        val look = RadarLook.Seen(RadarSight(at.minusSeconds(600), 3.0, 3.0), RadarArea(at.minusSeconds(600), 151, FloatArray(151 * 151) { 3f }, 0.5, -0.5, -75.0, 75.0))
        var silent = false
        val model = viewModel(at = at, radarHeight = { delay(300); 9_000.0 }) { _, _, _, _ ->
            if (silent) RadarLook.NoAnswer else look
        }
        val content = model.stateFor(PlacePage.Saved(milan)).filterIsInstance<TodayUiState.Content>()
        val seen = java.util.concurrent.CopyOnWriteArrayList<TodayUiState.Content>()
        val watching = launch(Dispatchers.Default) { content.collect { seen += it } }
        withTimeout(20_000) { content.first { it.radarView != null } }
        silent = true
        model.radarRetry(milan)
        withTimeout(20_000) { content.first { it.radarHere?.absence != null } }
        delay(300)
        watching.cancel()
        assertTrue(seen.filter { it.radarView != null || it.radarHere?.absence != null }.all { it.radarMaySnow })
        assertTrue(seen.any { it.radarHere?.absence != null })
        // A plain under the rain, and the place's mild air: a rain.
        val low = viewModel(at = at, radarHeight = { 0.0 }) { _, _, _, _ -> look }
            .stateFor(PlacePage.Saved(milan)).filterIsInstance<TodayUiState.Content>()
        val rain = withTimeout(20_000) { low.first { it.radarView != null } }
        assertEquals(com.callbackdev.chiaro.domain.RadarSnow.isCold(rain.report.current.tempC), rain.radarMaySnow)
    }

    /** The radar's own page wants the whole image, whatever the weather, and says when it is waiting for it. */
    @Test
    fun `the radar's page opened asks for the whole image, and again when the reader does`() = runBlocking {
        cityStore.add(milan)
        val asks = java.util.concurrent.CopyOnWriteArrayList<Pair<Boolean, Boolean>>()
        val model = viewModel(saving = true) { _, _, whole, insist ->
            asks += whole to insist
            delay(200)
            if (asks.size == 1) RadarLook.NoAnswer else RadarLook.Seen(RadarSight(now.minusSeconds(600), 3.0, 3.0), around)
        }
        val page = model.stateFor(PlacePage.Saved(milan))
        val watching = launch(Dispatchers.Default) { page.collect {} }
        val content = page.filterIsInstance<TodayUiState.Content>()
        // Battery saver: nothing is asked until the reader does.
        assertEquals(RadarAbsence.PAUSED, withTimeout(20_000) { content.first { it.radarHere != null } }.radarHere!!.absence)
        assertTrue(asks.isEmpty())
        model.radarPageOpen(milan, true)
        withTimeout(20_000) { content.first { it.radarAsking } }
        assertEquals(RadarAbsence.UNAVAILABLE, withTimeout(20_000) { content.first { !it.radarAsking } }.radarHere!!.absence)
        model.radarRetry(milan)
        val here = withTimeout(20_000) { content.first { !it.radarAsking && it.radarHere?.view != null } }.radarHere!!
        assertNull(here.absence)
        assertTrue(here.wet)
        assertEquals(listOf(true to true, true to true), asks.toList())
        watching.cancel()
    }
}
