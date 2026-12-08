package com.callbackdev.chiaro.sync

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.data.ActiveSource
import com.callbackdev.chiaro.data.CityStore
import com.callbackdev.chiaro.data.ServiceLocator
import com.callbackdev.chiaro.data.SettingsStore
import com.callbackdev.chiaro.data.warnings.AwarenessSource
import com.callbackdev.chiaro.data.warnings.OfficialWarningStore
import com.callbackdev.chiaro.data.warnings.WarningFetchFailure
import com.callbackdev.chiaro.data.warnings.WarningFetchResult
import com.callbackdev.chiaro.data.warnings.WarningFetchState
import com.callbackdev.chiaro.data.warnings.WarningSource
import com.callbackdev.chiaro.domain.model.City
import com.callbackdev.chiaro.domain.model.Coordinates
import com.callbackdev.chiaro.domain.model.GeoFix
import com.callbackdev.chiaro.domain.warnings.WarningZoneIndex
import java.io.File
import java.time.Instant
import java.time.ZoneId
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * What a screen's ask reads the Aeronautica's levels for (8 dic 2026). The committente, at
 * Cavenago di Brianza on the position's page with a yellow fog for Lombardia: a pull on
 * another page, and back on the position the card was gone, until a pull there or a visit to
 * Alerts. A reading is replaced whole and holds only the regions it was asked for, and the
 * ask was for «the active place and the saved ones»: with a saved page active, the position
 * was neither. MeteoAlarm's recorded feed of 4 dic 2026, the real zone index.
 */
@RunWith(RobolectricTestRunner::class)
class WarningRefreshTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val context: Context = ApplicationProvider.getApplicationContext()
    private fun prefs(name: String) = PreferenceDataStoreFactory.create(scope = scope) {
        tmp.newFile("$name-${System.nanoTime()}.preferences_pb")
    }

    private lateinit var cities: CityStore
    private lateinit var store: OfficialWarningStore
    private val transport = Transport()

    private val cavenago = GeoFix(
        Coordinates(45.58, 9.41), "Cavenago di Brianza", "Lombardia", "Italia",
        countryCode = "IT", admin3 = "Cavenago di Brianza"
    )
    private val roma = City(
        3_169_070, "Roma", "Lazio", "Italia", Coordinates(41.8919, 12.5113), "Europe/Rome",
        countryCode = "IT", admin3 = "Roma"
    )
    private val lugano = City(
        2_659_836, "Lugano", "Ticino", "Svizzera", Coordinates(46.0037, 8.9511), "Europe/Zurich",
        countryCode = "CH", admin3 = "Lugano"
    )

    @Before
    fun setUp() {
        cities = CityStore(prefs("cities"), Json)
        store = OfficialWarningStore(prefs("warnings"), Json { ignoreUnknownKeys = true })
        ServiceLocator.overrideForTests(
            cityStore = cities,
            settingsStore = SettingsStore(prefs("settings")),
            warningStore = store,
            warningZoneIndex = WarningZoneIndex.decode(File("../data/src/main/assets/warning_zones_it.json").readText()),
            warningSource = Offline,
            awarenessSource = AwarenessSource(OkHttpClient.Builder().addInterceptor(transport).build())
        )
    }

    @After
    fun tearDown() {
        ServiceLocator.overrideForTests()
        scope.cancel()
    }

    private fun areas() = runBlocking { store.awareness.first() }?.areas

    /** The position on, at Cavenago, read once from its own page. */
    private fun onThePosition() = runBlocking {
        cities.setUseGps(true)
        cities.adoptGpsFix(cavenago, Instant.now())
        WarningRefresh.run(context)
        assertEquals(setOf("IT003"), areas())
    }

    @Test
    fun `a pull on a page abroad keeps the position's region`() = runBlocking {
        onThePosition()
        cities.add(lugano)
        assertEquals(ActiveSource.Saved(lugano), cities.activeSource.first())
        // Before the fix: no place in Italy among «the active one and the saved ones», and
        // the reading left the disk.
        WarningRefresh.run(context, force = true)
        assertEquals(setOf("IT003"), areas())
    }

    @Test
    fun `a new reading taken on a page in another region keeps the position's region`() = runBlocking {
        onThePosition()
        cities.add(roma)
        // The feed changed since: the reading is taken again, whole.
        transport.stamp = "2026-12-04T09:06:06.355031Z"
        WarningRefresh.run(context, force = true)
        // Before the fix: Lazio alone, and Lombardia's fog off the position's page.
        assertEquals(setOf("IT003", "IT012"), areas())
    }

    /**
     * An ask that comes while a run is going is not dropped (8 dic 2026): the run in hand
     * runs once more after it, forced when the ask was a pull. Dropped, a pull made while
     * landing on Today did nothing.
     */
    @Test
    fun `a pull during a run is run after it, not dropped`() = runBlocking {
        onThePosition()
        transport.feedAsks = 0
        val hold = CountDownLatch(1)
        val reached = CountDownLatch(1)
        transport.hold = hold
        transport.reached = reached
        // An automatic ask that the pace lets through: forced here, to make it look.
        val first = thread { runBlocking { WarningRefresh.run(context, force = true) } }
        assertTrue(reached.await(10, TimeUnit.SECONDS))
        // The pull lands while the first is in the network: it returns at once.
        WarningRefresh.run(context, force = true)
        assertEquals(1, transport.feedAsks)
        hold.countDown()
        first.join(10_000)
        // The first run ran it after itself: a second look, which the ten-minute pace alone
        // would not have let through.
        assertEquals(2, transport.feedAsks)
    }

    /**
     * The caller running is a page that leaves while it is in the network: the asks it took
     * in are run all the same, because their callers have returned and nobody else has them.
     */
    @Test
    fun `the asks taken in are run even when the caller running is cancelled`() = runBlocking {
        onThePosition()
        transport.feedAsks = 0
        val hold = CountDownLatch(1)
        val reached = CountDownLatch(1)
        transport.hold = hold
        transport.reached = reached
        val page = CoroutineScope(Dispatchers.Default).launch { WarningRefresh.run(context, force = true) }
        assertTrue(reached.await(10, TimeUnit.SECONDS))
        WarningRefresh.run(context, force = true)
        page.cancel()
        hold.countDown()
        page.join()
        assertEquals(2, transport.feedAsks)
    }

    private object Offline : WarningSource {
        override val id = "dpc"
        override val zone: ZoneId = ZoneId.of("Europe/Rome")
        override suspend fun fetch(known: WarningFetchState, allowLargeDownload: Boolean): WarningFetchResult =
            WarningFetchResult.Failed(WarningFetchFailure.OFFLINE)
    }

    /** The recorded feed, under a stamp a test may move; held at the network when asked to. */
    private class Transport : Interceptor {
        @Volatile var stamp: String? = null
        @Volatile var feedAsks = 0
        @Volatile var hold: CountDownLatch? = null
        @Volatile var reached: CountDownLatch? = null
        private val feed = File("../data/src/test/resources/meteoalarm/italy_20261204.atom").readText()

        override fun intercept(chain: Interceptor.Chain): Response {
            val request = chain.request()
            check(request.url.encodedPath.endsWith("meteoalarm-legacy-atom-italy")) {
                // Every notice of the recording is over by now: no CAP is ever asked for.
                "unexpected ${request.url}"
            }
            feedAsks++
            reached?.countDown()
            reached = null
            hold?.let { latch ->
                hold = null
                latch.await(10, TimeUnit.SECONDS)
            }
            val body = stamp?.let { feed.replaceFirst(Updated, "<updated>$it</updated>") } ?: feed
            return Response.Builder()
                .request(request).protocol(Protocol.HTTP_1_1).code(200).message("OK")
                .body(body.toByteArray().toResponseBody(null))
                .build()
        }

        private companion object {
            val Updated = Regex("<updated>[^<]+</updated>")
        }
    }
}
