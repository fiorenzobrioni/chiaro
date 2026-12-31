package com.callbackdev.chiaro.data.radar

import com.callbackdev.chiaro.domain.RadarLook
import com.callbackdev.chiaro.domain.RadarSight
import com.callbackdev.chiaro.domain.model.City
import com.callbackdev.chiaro.domain.model.Coordinates
import java.nio.ByteOrder
import java.nio.ByteBuffer
import java.io.File
import java.io.IOException
import java.time.Duration
import java.time.Instant
import kotlin.math.cos
import kotlin.math.floor
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The radar read by pieces, on pieces of a real image (resources/radar). */
class RadarSourceTest {

    private val now: Instant = Instant.parse("2026-12-27T11:20:00Z")
    private val stamp = Instant.parse("2026-12-27T11:10:00Z")
    private val directory = piece("directory.bin")
    private val rows = piece("rows.bin")
    private val asked = java.util.concurrent.CopyOnWriteArrayList<String>()
    private var answers = true
    private var partial = 206
    private var body: String? = null

    private fun piece(name: String) = checkNotNull(javaClass.getResourceAsStream("/radar/$name")).use { it.readBytes() }

    private val file = File.createTempFile("radar", ".json").apply { delete(); deleteOnExit() }
    private val client =
        OkHttpClient.Builder().addInterceptor(
            Interceptor { chain ->
                if (!answers) throw IOException("off")
                val request = chain.request()
                val range = request.header("Range")
                asked += request.url.encodedPath + (range?.let { " $it" } ?: "")
                val (code, bytes) = when {
                    range == null && request.header("Origin") == null -> 403 to ByteArray(0)
                    "findLast" in request.url.encodedPath -> 200 to
                        (body ?: """{"total":1,"lastProducts":[{"productType":"SRI","time":${stamp.toEpochMilli()},"period":"PT5M"}]}""").toByteArray()
                    "downloadProduct" in request.url.encodedPath -> 200 to """{"url":"https://images.test/sri.tif?signed=1"}""".toByteArray()
                    range == "bytes=0-7" -> partial to byteArrayOf(0x49, 0x49, 0x2A, 0, 0x44, 0x1D, 0x07, 0)
                    range == "bytes=466244-" || range == "bytes=-11814" -> partial to directory
                    range == "bytes=219662-221286" -> partial to rows
                    else -> 404 to ByteArray(0)
                }
                Response.Builder().request(request).protocol(Protocol.HTTP_1_1).code(code).message("-")
                    .apply { if (range == "bytes=-11814") header("Content-Range", "bytes 466244-478057/478058") }
                    .body(bytes.toResponseBody()).build()
            }
        ).build()
    private val source = RadarSource(client, file = file)

    /** 27 dic 2026: the cards' alarm gives it five seconds, and on a stalled network waited for the client's thirty. */
    @Test
    fun `who stops waiting is not held by a server that does not answer, and nothing is kept of the ask`() {
        java.net.ServerSocket(0).use { mute ->
            val kept = File.createTempFile("radar-mute", ".json").apply { delete(); deleteOnExit() }
            val stalled = RadarSource(
                OkHttpClient.Builder().callTimeout(Duration.ofSeconds(20)).build(), "http://127.0.0.1:${mute.localPort}", kept
            )
            val from = System.nanoTime()
            assertNull(runBlocking { withTimeoutOrNull(500) { stalled.at(place(300), now) } })
            assertTrue(Duration.ofNanos(System.nanoTime() - from) < Duration.ofSeconds(10))
            assertNull(runBlocking { stalled.last(place(300)) })
        }
    }

    /** The place at the centre of a square of row 340: the plane's formulas turned back by steps. */
    private fun place(column: Int, country: String = "IT"): City {
        var lat = 45.0
        var lon = 9.0
        repeat(12) {
            val (x, y) = RadarImage.project(lat, lon)
            lon += (column * 1000 - 599_500 - x) / (111_320 * cos(Math.toRadians(lat)))
            lat += (649_500 - 340 * 1000 - y) / 111_100
        }
        assertEquals(340 to column, RadarImage.of(directory, 466244)!!.cellOf(lat, lon))
        return City(column.toLong(), "x", null, null, Coordinates(lat, lon), "Europe/Rome", countryCode = country)
    }

    private fun look(city: City, at: Instant = now): RadarLook? = runBlocking { source.at(city, at) }

    private fun at(city: City, at: Instant = now): RadarSight? = (look(city, at) as? RadarLook.Seen)?.sight

    @Test
    fun `the plane puts the airports on the squares of the archive`() {
        // Row and column of the nearest square, from the coordinates IT-DPC-SRI prints for each.
        listOf(
            Triple(45.4454, 9.2767, 262 to 347), Triple(41.8003, 12.2389, 672 to 578), Triple(38.1760, 13.0910, 1074 to 651)
        ).forEach { (lat, lon, square) ->
            val (x, y) = RadarImage.project(lat, lon)
            val row = (650_000 - y) / 1000
            val column = (x + 600_000) / 1000
            // The centre of a square is half a square in: an airport stands within one of it.
            assertTrue("$row $column", kotlin.math.abs(row - 0.5 - square.first) < 1.0 && kotlin.math.abs(column - 0.5 - square.second) < 1.0)
        }
        assertEquals(0.0 to 0.0, RadarImage.project(42.0, 12.5).let { floor(it.first) to floor(it.second) })
    }

    @Test
    fun `a wet square, a dry one and one the radar does not see`() {
        val wet = at(place(172))!!
        assertEquals(stamp, wet.at)
        assertEquals(3.56, wet.hereMmPerHour!!, 0.001)
        assertEquals(3.56, wet.nearMmPerHour, 0.001)
        assertEquals(0.0, at(place(58))!!.nearMmPerHour, 0.0)
        assertEquals(RadarImage.Cells.Unseen, RadarImage.of(directory, 466244)!!.read(rows, 340, 5))
        assertEquals(RadarLook.Blind(stamp), look(place(5)))
        // Rows cut short are not a place it does not see.
        assertEquals(RadarImage.Cells.Unreadable, RadarImage.of(directory, 466244)!!.read(rows.copyOf(900), 340, 172))
    }

    @Test
    fun `fifteen kilobytes of a file of 478, and nothing inside its pace`() {
        val city = place(172)
        at(city)
        assertEquals(5, asked.size)
        assertTrue(directory.size + rows.size < 15_000)
        assertNotNull(at(city, now.plus(Duration.ofMinutes(4))))
        assertEquals(5, asked.size)
        // The second look knows how long a directory is, and asks for the file's end with no header first.
        at(city, now.plus(Duration.ofMinutes(5)))
        assertEquals(9, asked.size)
        assertEquals("/sri.tif bytes=-11814", asked[7])
    }

    @Test
    fun `out of Italy its service is not asked`() {
        look(place(172, country = "FR"))
        assertTrue("$asked", asked.all { "OPERA" in it })
    }

    @Test
    fun `a failure is no radar, is not asked again at once, and keeps the image in hand`() {
        val city = place(172)
        answers = false
        assertEquals(RadarLook.NoAnswer, look(city))
        answers = true
        assertNull(at(city, now.plus(Duration.ofMinutes(1))))
        assertNotNull(at(city, now.plus(Duration.ofMinutes(6))))
        answers = false
        assertEquals(stamp, at(city, now.plus(Duration.ofMinutes(12)))!!.at)
    }

    /** The page asks for the image too: more rows by the same requests, and not again inside the pace. */
    @Test
    fun `the image around the place has the same square in its middle`() {
        val image = RadarImage.of(directory, 466244)!!
        val city = place(172)
        val area = image.area(rows, 340, 172, RadarImage.REACH, city.coordinates.lat, city.coordinates.lon, stamp)!!
        assertEquals(5, area.size)
        assertEquals(3.56f, area.rainAt(2, 2), 0.001f)
        // The place stands in the middle square.
        assertEquals(2, floor(area.placeEast - area.west).toInt())
        assertEquals(2, floor(area.north - area.placeNorth).toInt())
        // At the mosaic's edge what is missing is not dry.
        assertEquals(false, image.area(rows, 340, 1, RadarImage.REACH, 0.0, 0.0, stamp)!!.isSeen(2, 0))
        // This recording has five rows and no more: the page's ask fails, once in the pace, and the word stays.
        assertTrue(at(city)!!.nearMmPerHour > 0)
        val before = asked.size
        val page = runBlocking { source.at(city, now.plusSeconds(60), withArea = true) }
        assertTrue(page is RadarLook.Seen && page.area == null)
        assertTrue(asked.size > before)
        val after = asked.size
        runBlocking { source.at(city, now.plusSeconds(120), withArea = true) }
        assertEquals(after, asked.size)
    }

    /** A card is often drawn by a process that has just started: the look is the one the page read. */
    @Test
    fun `the last look outlives the process, and leaves within the hour`() {
        val wet = place(172)
        val blind = place(5)
        look(wet)
        look(blind)
        val another = RadarSource(client, file = file)
        asked.clear()
        assertEquals(look(wet), runBlocking { another.last(wet) })
        assertEquals(RadarLook.Blind(stamp), runBlocking { another.last(blind) })
        assertNull(runBlocking { another.last(place(58)) })
        assertTrue(asked.isEmpty())
        runBlocking { another.at(place(58), now.plus(Duration.ofMinutes(61))) }
        assertNull(runBlocking { RadarSource(client, file = file).last(wet) })
        // A file that does not read is no look, never a crash.
        file.writeText("{broken")
        assertNull(runBlocking { RadarSource(client, file = file).last(wet) })
    }

    @Test
    fun `an answer that is not the documented one is no radar`() {
        listOf("<html>", "{}", """{"lastProducts":[]}""", "[]", """{"lastProducts":[{"time":"x"}]}""").forEach {
            body = it
            assertEquals(it, RadarLook.NoAnswer, anotherPlace())
        }
        // The whole file in place of a piece of it is not read.
        body = null
        partial = 200
        assertEquals(RadarLook.NoAnswer, anotherPlace())
    }

    private var column = 172
    private fun anotherPlace(): RadarLook? = look(place(column++))

    /** 31 dic 2026: a row of the image of 13:10 UTC, whose last code is the 1 023rd entry's. The radar's page had no image for it. */
    @Test
    fun `a row whose end is written a bit narrower is read all the same`() {
        val row = javaClass.getResourceAsStream("/radar/row_20261231_1310.lzw")!!.readBytes()
        val rain = ByteBuffer.wrap(RadarImage.unpack(row, 4800)!!).order(ByteOrder.LITTLE_ENDIAN).asFloatBuffer().let { b -> FloatArray(1200) { b[it] } }
        assertEquals(578, rain.count { it < 0f })
        assertEquals(309, rain.count { it > 0f })
        assertEquals(2.64f, rain.max(), 0.005f)
        // One that stops short is still no row.
        assertNull(RadarImage.unpack(row.copyOf(900), 4800))
    }

    @Test
    fun `a file that is not this one is not read`() {
        assertNull(RadarImage.directoryAt("MM".toByteArray() + ByteArray(6)))
        assertNull(RadarImage.of(ByteArray(40), 0))
        assertNull(RadarImage.of(directory.copyOf(200), 466244))
        assertNull(RadarImage.unpack(byteArrayOf(1, 2, 3), 4800))
    }
}
