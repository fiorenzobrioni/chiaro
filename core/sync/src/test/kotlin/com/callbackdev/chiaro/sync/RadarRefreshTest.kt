package com.callbackdev.chiaro.sync

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.data.ServiceLocator
import com.callbackdev.chiaro.data.radar.RadarSource
import com.callbackdev.chiaro.domain.RadarLook
import com.callbackdev.chiaro.domain.RadarNow
import com.callbackdev.chiaro.domain.WmoCode
import com.callbackdev.chiaro.domain.model.City
import com.callbackdev.chiaro.domain.model.Coordinates
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.ByteOrder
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The cards follow the radar's word (27 dic 2026), on a file of the service's shape with 4 mm/h everywhere. */
@RunWith(RobolectricTestRunner::class)
class RadarRefreshTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val now: Instant = Instant.parse("2026-12-27T11:20:00Z")
    private var image: Instant = Instant.parse("2026-12-27T11:10:00Z")
    private var asked = 0
    private var answers = true
    private val widgets = Cards()

    private val wet = City(1, "x", null, null, Coordinates(42.0, 12.5), "Europe/Rome", countryCode = "IT")
    /** Under neither image: nothing is asked of it. */
    private val far = City(2, "New York", null, null, Coordinates(40.7, -74.0), "America/New_York", countryCode = "US")
    private val lyon = City(3, "Lyon", null, null, Coordinates(45.75, 4.85), "Europe/Paris", countryCode = "FR")

    /** Two hundred squares each way around the plane's origin, uncompressed: the header, the rows, the directory. */
    private var rain = 4f
    private val file: ByteArray get() = run {
        val side = 200
        val rows = side * side * 4
        val tables = 8 + rows + 2 + 15 * 12 + 4
        val b = ByteBuffer.allocate(tables + side * 8 + 16 + 48 + 16).order(ByteOrder.LITTLE_ENDIAN)
        b.put("II".toByteArray()).putShort(42).putInt(8 + rows)
        repeat(side * side) { b.putFloat(rain) }
        fun entry(tag: Int, kind: Int, count: Int, value: Int) = b.putShort(tag.toShort()).putShort(kind.toShort()).putInt(count).putInt(value)
        b.putShort(15)
        listOf(256 to side, 257 to side, 258 to 32, 259 to 1, 277 to 1, 278 to 1, 339 to 3).forEach { (tag, value) -> entry(tag, 3, 1, value) }
        entry(273, 4, side, tables)
        entry(279, 4, side, tables + side * 4)
        entry(33550, 12, 2, tables + side * 8)
        entry(33922, 12, 6, tables + side * 8 + 16)
        entry(34736, 12, 2, tables + side * 8 + 64)
        repeat(3) { entry(60000 + it, 3, 1, 0) }
        b.putInt(0)
        repeat(side) { b.putInt(8 + it * side * 4) }
        repeat(side) { b.putInt(side * 4) }
        listOf(1000.0, 1000.0, 0.0, 0.0, 0.0, -100_000.0, 100_000.0, 0.0, 12.5, 42.0).forEach { b.putDouble(it) }
        b.array()
    }

    /** From where, and the bytes: «-1000» is the file's last thousand. */
    private fun piece(range: String): Pair<Int, ByteArray> {
        val (from, to) = range.removePrefix("bytes=").split("-")
        val file = file
        return if (from.isEmpty()) (file.size - to.toInt()).let { it to file.copyOfRange(it, file.size) }
        else from.toInt() to file.copyOfRange(from.toInt(), to.toIntOrNull()?.plus(1) ?: file.size)
    }

    @Before
    fun setUp() {
        val client = OkHttpClient.Builder().addInterceptor(
            Interceptor { chain ->
                asked++
                if (!answers) throw IOException("off")
                val request = chain.request()
                val cut = request.header("Range")?.let(::piece)
                val body = when (cut) {
                    null -> if ("findLast" in request.url.encodedPath) {
                        """{"lastProducts":[{"time":${image.toEpochMilli()}}]}""".toByteArray()
                    } else """{"url":"https://images.test/sri.tif"}""".toByteArray()
                    else -> cut.second
                }
                Response.Builder().request(request).protocol(Protocol.HTTP_1_1).message("-")
                    .code(if (cut == null) 200 else 206)
                    .apply { cut?.let { (from, bytes) -> header("Content-Range", "bytes $from-${from + bytes.size - 1}/${file.size}") } }
                    .body(body.toResponseBody()).build()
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

    private fun cards(at: Instant = now) = runBlocking { RadarRefresh.forCards(context, far, at) }

    @Test
    fun `no card - not a byte`() {
        widgets.placed = false
        widgets.pinned = listOf(wet)
        cards()
        assertEquals(0, asked)
    }

    @Test
    fun `the job looks for the cards' places, and paints them again only when the word is another`() {
        widgets.pinned = listOf(wet, far)
        cards()
        assertEquals(5, asked)
        assertEquals(1, widgets.painted)
        // The next image says the same: the cards stand as they are.
        image = image.plus(Duration.ofMinutes(10))
        cards(now.plus(Duration.ofMinutes(10)))
        assertEquals(9, asked)
        assertEquals(1, widgets.painted)
    }

    /** Out of Italy the cards read the same radar as the page (31 dic 2026): here it does not answer, which is no word, and no card is painted for it. */
    @Test
    fun `the job looks for a card's place in the rest of Europe too`() {
        answers = false
        widgets.pinned = listOf(lyon)
        cards()
        // Both the stores of the image.
        assertEquals(2, asked)
        assertEquals(0, widgets.painted)
    }

    @Test
    fun `a page's look paints the cards too, and one inside the pace does not`() {
        fun look(at: Instant) = runBlocking { RadarRefresh.look(context, wet, at) }
        val seen = look(now)
        assertTrue(WmoCode.isPrecipitation(RadarNow.word(seen, now)!!))
        // Three pieces of the image for five small ones: the near rows first, then what is above and below them.
        assertEquals(7, asked)
        // The page's look brings the image of seventy-five kilometres each way.
        assertEquals(151, (seen as RadarLook.Seen).area!!.size)
        waitFor(1)
        look(now.plus(Duration.ofMinutes(1)))
        assertEquals(7, asked)
        // No answer since, and the image has grown old: nothing to say is another word than «it rains».
        answers = false
        look(now.plus(Duration.ofMinutes(20)))
        Thread.sleep(200)
        assertEquals(1, widgets.painted)
    }

    /** The last review of 27 dic 2026: Today said a heavy rain and the card, painted under a light one, kept it light. */
    @Test
    fun `a rain that grows heavy paints the cards again, one that stays does not`() {
        widgets.pinned = listOf(wet)
        fun next(minutes: Long, mm: Float) {
            rain = mm
            image = now.plus(Duration.ofMinutes(minutes - 10))
            cards(now.plus(Duration.ofMinutes(minutes)))
        }
        next(0, 1f)
        assertEquals(1, widgets.painted)
        next(10, 1.4f)
        assertEquals(1, widgets.painted)
        next(20, 9f)
        assertEquals(2, widgets.painted)
        next(30, 0f)
        assertEquals(3, widgets.painted)
    }

    /** Dry within twenty-five kilometres: the other hundred rows are asked for only on a page that speaks of rain. */
    @Test
    fun `the whole image is asked for when it has something to show`() {
        rain = 0f
        fun look(at: Instant, whole: Boolean) = runBlocking { RadarRefresh.look(context, wet, at, whole) } as RadarLook.Seen
        // The near rows are an answer of their own (28 dic 2026), and say how far they go.
        assertEquals(51, look(now, whole = false).area!!.size)
        assertEquals(5, asked)
        // Whole from the start it is one piece, and inside the pace it is asked for only where the one in hand is narrower.
        assertEquals(151, look(now.plus(Duration.ofMinutes(1)), whole = true).area!!.size)
        assertEquals(9, asked)
        assertEquals(151, look(now.plus(Duration.ofMinutes(2)), whole = true).area!!.size)
        assertEquals(151, look(now.plus(Duration.ofMinutes(2)), whole = false).area!!.size)
        assertEquals(9, asked)
    }

    /** A tap on «Riprova»: what failed is asked for again at once, and what did not is not. */
    @Test
    fun `a reader who insists does not wait for the pace of an ask that failed`() {
        fun look(minutes: Long, insist: Boolean) =
            runBlocking { RadarRefresh.look(context, wet, now.plus(Duration.ofMinutes(minutes)), whole = true, insist = insist) }
        answers = false
        assertEquals(RadarLook.NoAnswer, look(0, insist = false))
        answers = true
        val failed = asked
        assertEquals(RadarLook.NoAnswer, look(1, insist = false))
        assertEquals(failed, asked)
        assertTrue(look(1, insist = true) is RadarLook.Seen)
        val done = asked
        look(2, insist = true)
        assertEquals(done, asked)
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
