package com.callbackdev.chiaro.data.radar

import com.callbackdev.chiaro.domain.RadarHour
import com.callbackdev.chiaro.domain.RadarHour.Frame
import com.callbackdev.chiaro.domain.RadarLook
import com.callbackdev.chiaro.domain.model.City
import com.callbackdev.chiaro.domain.model.Coordinates
import java.io.IOException
import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The hour before the last image (27 dic 2026), on the pieces of a real one served at every hour asked for. */
class RadarSourceHourTest {

    private val now: Instant = Instant.parse("2026-12-27T11:20:00Z")
    private val stamp = Instant.parse("2026-12-27T11:10:00Z")
    private val directory = piece("directory.bin")
    private val rows = piece("rows.bin")
    private val keyHour = DateTimeFormatter.ofPattern("dd-MM-yyyy-HH-mm").withZone(ZoneOffset.UTC)

    /** What each request was, and of when: the hour is in the file's address, as on the platform. */
    private val asked = CopyOnWriteArrayList<String>()
    private val running = AtomicInteger()
    private val together = AtomicInteger()

    /** By the image's hour: how many of its first addresses fail with a 503. */
    private val refused = mutableMapOf<Instant, Int>()

    /** The hours the service has no image of: it answers with the one five minutes before. */
    private val absent = mutableSetOf<Instant>()

    /** An hour whose file never ends arriving. */
    private var stalled: Instant? = null
    private val stalling = CountDownLatch(1)
    private val dropped = CountDownLatch(1)

    private fun piece(name: String) = checkNotNull(javaClass.getResourceAsStream("/radar/$name")).use { it.readBytes() }

    private fun reply(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val path = request.url.encodedPath
        val range = request.header("Range")?.removePrefix("bytes=")
        asked += path + (range?.let { " $it" } ?: "")
        fun answer(code: Int, bytes: ByteArray, contentRange: String? = null) = Response.Builder().request(request)
            .protocol(Protocol.HTTP_1_1).code(code).message("-").apply { contentRange?.let { header("Content-Range", it) } }
            .body(bytes.toResponseBody()).build()
        // The site's files, the reserve, have none of these hours: what is counted here is the service alone.
        if (path.endsWith(".webp")) return answer(403, ByteArray(0)).also { asked.removeIf { it.endsWith(".webp") } }
        if ("findLast" in path) return answer(200, """{"lastProducts":[{"time":${stamp.toEpochMilli()}}]}""".toByteArray())
        if ("downloadProduct" in path) {
            val body = Buffer().also { request.body!!.writeTo(it) }.readUtf8()
            val at = Instant.ofEpochMilli(body.substringAfter("\"productDate\":").removeSuffix("}").toLong())
            val left = refused[at] ?: 0
            if (left > 0) return answer(503, ByteArray(0)).also { refused[at] = left - 1 }
            val key = "SRI/${keyHour.format(if (at in absent) at - Duration.ofMinutes(5) else at)}.tif"
            return answer(200, """{"bucket":"b","key":"$key","url":"https://images.test/$key"}""".toByteArray())
        }
        if (stalled?.let { keyHour.format(it) in path } == true) {
            stalling.countDown()
            while (!chain.call().isCanceled()) Thread.sleep(5)
            dropped.countDown()
            throw IOException("Canceled")
        }
        return when (range) {
            "0-7" -> answer(206, byteArrayOf(0x49, 0x49, 0x2A, 0, 0x44, 0x1D, 0x07, 0))
            "466244-" -> answer(206, directory)
            "-11814" -> answer(206, directory, "bytes 466244-478057/478058")
            "219662-221286" -> {
                // No other image is whole before the stalled one is on its way: on a slow machine it was dropped before it was asked for.
                if (stalled != null) stalling.await(5, TimeUnit.SECONDS)
                answer(206, rows)
            }
            else -> answer(416, ByteArray(0))
        }
    }

    private val source = RadarSource(
        OkHttpClient.Builder().addInterceptor { chain ->
            together.accumulateAndGet(running.incrementAndGet(), ::maxOf)
            try { reply(chain) } finally { running.decrementAndGet() }
        }.build()
    )

    /** On square 172 of row 340, where the piece has 3.56 mm/h. */
    private val city = City(1, "x", null, null, coordinates(172), "Europe/Rome", countryCode = "IT")

    private fun coordinates(column: Int): Coordinates {
        var lat = 45.0
        var lon = 9.0
        repeat(12) {
            val (x, y) = RadarImage.project(lat, lon)
            lon += (column * 1000 - 599_500 - x) / (111_320 * kotlin.math.cos(Math.toRadians(lat)))
            lat += (649_500 - 340 * 1000 - y) / 111_100
        }
        return Coordinates(lat, lon)
    }

    /** The hour before the image in hand, five squares wide: the pieces have no more rows than that. */
    private val ending = RadarHour.endingOn(
        RadarImage.of(directory, 466244)!!.area(rows, 340, 172, RadarImage.REACH, city.coordinates.lat, city.coordinates.lon, stamp)!!
    )

    private fun ago(minutes: Long): Instant = stamp - Duration.ofMinutes(minutes)

    private fun known(): RadarHour = runBlocking { source.hour(city, ending).toList().last() }

    private fun askedOf(at: Instant) = asked.count { keyHour.format(at) in it }

    @Test
    fun `a whole hour is twelve images of three requests each, two at a time`() {
        assertTrue(runBlocking { source.at(city, now) } is RadarLook.Seen)
        asked.clear()
        together.set(0)
        val said = runBlocking { source.hour(city, ending).toList() }
        assertEquals(12, said.size)
        assertEquals((1..12).toList(), said.map { hour -> hour.frames.count { it is Frame.Seen } - 1 })
        val hour = said.last()
        assertTrue(hour.moves)
        assertEquals(0, hour.missing)
        assertEquals(36, asked.size)
        assertTrue("${together.get()} at once", together.get() <= 2)
        // The newest first: what a network that drops leaves is the stretch nearest to now. Two at a time, so that when one starts at
        // the most one of those before it has still to.
        val files = (1..12).map { "/SRI/${keyHour.format(ago(it * 5L))}.tif" }
        val order = asked.map { it.substringBefore(' ') }.filter { it in files }.distinct().map(files::indexOf)
        assertEquals(12, order.size)
        assertTrue("$order", order.withIndex().all { (turn, image) -> image <= turn + 1 })
        // Each on its own hour, in order, and read like the last one.
        assertEquals((12 downTo 0).map { ago(it * 5L) }, hour.frames.indices.map { hour.areaAt(it)!!.at })
        assertEquals(3.56f, hour.areaAt(0)!!.rainAt(2, 2), 0.001f)
        assertEquals(ending.last, hour.last)
    }

    /** 27 dic 2026, live: asked for 21:12 the platform hands over 21:10, with no error. */
    @Test
    fun `an hour with no image is a hole, not the image before it, and is not asked twice`() {
        absent += ago(30)
        val hour = known()
        assertEquals(Frame.Missing(ago(30)), hour.frames[6])
        assertEquals(1, hour.missing)
        assertTrue(hour.moves)
        assertEquals(12, asked.count { "downloadProduct" in it })
    }

    @Test
    fun `an error is tried once more, and twice is a hole`() {
        refused[ago(20)] = 1
        refused[ago(40)] = 9
        val hour = known()
        assertEquals(ago(20), hour.areaAt(8)!!.at)
        assertEquals(Frame.Missing(ago(40)), hour.frames[4])
        assertEquals(14, asked.count { "downloadProduct" in it })
        // The reader who asks again pays for that one alone.
        refused.clear()
        asked.clear()
        val again = runBlocking { source.hour(city, hour.again()).toList().last() }
        assertEquals(0, again.missing)
        assertEquals(3, asked.size)
    }

    @Test
    fun `nothing that answers is an hour that does not move`() {
        (1..12).forEach { refused[ago(it * 5L)] = 9 }
        val hour = known()
        assertTrue(hour.settled)
        assertTrue(!hour.moves)
        assertEquals(ending.last, hour.last)
    }

    /** The page closed half way: the requests go with it. */
    @Test
    fun `who stops looking drops the request that was running, and no other is made`() {
        stalled = ago(10)
        val hour = runBlocking { source.hour(city, ending).first() }
        assertEquals(1, hour.frames.count { it is Frame.Seen } - 1)
        assertTrue(dropped.await(5, TimeUnit.SECONDS))
        val before = asked.size
        Thread.sleep(300)
        assertEquals(before, asked.size)
    }

    @Test
    fun `what has not arrived in time is a hole, and the rest is kept`() {
        stalled = ago(10)
        val hour = runBlocking { source.hour(city, ending, within = Duration.ofSeconds(1)).toList().last() }
        assertTrue(hour.settled)
        assertEquals(Frame.Missing(ago(10)), hour.frames[10])
        assertEquals(1, hour.missing)
        assertTrue(hour.moves)
    }
}
