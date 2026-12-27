package com.callbackdev.chiaro.sync

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.data.ServiceLocator
import com.callbackdev.chiaro.data.radar.RadarSource
import com.callbackdev.chiaro.domain.RadarNow
import com.callbackdev.chiaro.domain.model.City
import com.callbackdev.chiaro.domain.model.Coordinates
import java.io.File
import java.io.IOException
import java.time.Duration
import java.time.Instant
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The cards follow the radar's word (27 dic 2026), on the pieces of a real image the data module keeps. */
@RunWith(RobolectricTestRunner::class)
class RadarRefreshTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val now: Instant = Instant.parse("2026-12-27T11:20:00Z")
    private var image: Instant = Instant.parse("2026-12-27T11:10:00Z")
    private var asked = 0
    private var answers = true
    private val widgets = Cards()

    /** On the image's row 340, column 172: 3.6 mm/h. */
    private val wet = City(1, "x", null, null, Coordinates(44.6584, 7.1101), "Europe/Rome", countryCode = "IT")
    private val abroad = City(2, "Lyon", null, null, Coordinates(45.75, 4.85), "Europe/Paris", countryCode = "FR")

    private fun piece(name: String) = File("../data/src/test/resources/radar/$name").readBytes()

    @Before
    fun setUp() {
        val client = OkHttpClient.Builder().addInterceptor(
            Interceptor { chain ->
                asked++
                if (!answers) throw IOException("off")
                val request = chain.request()
                val body = when (request.header("Range")) {
                    null -> if ("findLast" in request.url.encodedPath) {
                        """{"lastProducts":[{"time":${image.toEpochMilli()}}]}""".toByteArray()
                    } else """{"url":"https://images.test/sri.tif"}""".toByteArray()
                    "bytes=0-7" -> byteArrayOf(0x49, 0x49, 0x2A, 0, 0x44, 0x1D, 0x07, 0)
                    "bytes=466244-" -> piece("directory.bin")
                    else -> piece("rows.bin")
                }
                Response.Builder().request(request).protocol(Protocol.HTTP_1_1).message("-")
                    .code(if (request.header("Range") == null) 200 else 206).body(body.toResponseBody()).build()
            }
        ).build()
        ServiceLocator.overrideForTests(radarSource = RadarSource(client))
        SyncDependencies.install(Silent, widgets)
    }

    @After
    fun tearDown() {
        ServiceLocator.overrideForTests()
        SyncDependencies.install(Silent, widgets = null)
    }

    private fun cards(at: Instant = now) = runBlocking { RadarRefresh.forCards(context, abroad, at) }

    @Test
    fun `no card - not a byte`() {
        widgets.placed = false
        widgets.pinned = listOf(wet)
        cards()
        assertEquals(0, asked)
    }

    @Test
    fun `the job looks for the cards' places in Italy, and paints them again only when the word is another`() {
        widgets.pinned = listOf(wet, abroad)
        cards()
        assertEquals(5, asked)
        assertEquals(1, widgets.painted)
        // The next image says the same: the cards stand as they are.
        image = image.plus(Duration.ofMinutes(10))
        cards(now.plus(Duration.ofMinutes(10)))
        assertEquals(10, asked)
        assertEquals(1, widgets.painted)
    }

    @Test
    fun `a page's look paints the cards too, and one inside the pace does not`() {
        fun look(at: Instant) = runBlocking { RadarRefresh.look(context, wet, at) }
        assertTrue(RadarNow.wet(look(now), now)!!)
        waitFor(1)
        look(now.plus(Duration.ofMinutes(1)))
        assertEquals(5, asked)
        // No answer since, and the image has grown old: nothing to say is another word than «it rains».
        answers = false
        look(now.plus(Duration.ofMinutes(20)))
        Thread.sleep(200)
        assertEquals(1, widgets.painted)
    }

    private fun waitFor(paints: Int) {
        val end = System.nanoTime() + 5_000_000_000
        while (widgets.painted < paints && System.nanoTime() < end) Thread.sleep(20)
        assertEquals(paints, widgets.painted)
    }

    private class Cards : SyncWidgets {
        var placed = true
        var pinned = emptyList<City>()

        @Volatile
        var painted = 0
        override fun hasWidgets() = placed
        override suspend fun repaintAll() {
            painted++
        }
        override suspend fun pinnedCities(): List<City> = pinned
    }

    private object Silent : SyncNotifiers by unused()

    private companion object {
        fun unused(): SyncNotifiers = java.lang.reflect.Proxy.newProxyInstance(
            SyncNotifiers::class.java.classLoader, arrayOf(SyncNotifiers::class.java)
        ) { _, method, _ -> error("not asked for in this test: ${method.name}") } as SyncNotifiers
    }
}
