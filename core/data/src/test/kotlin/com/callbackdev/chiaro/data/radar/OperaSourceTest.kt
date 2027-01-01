package com.callbackdev.chiaro.data.radar

import com.callbackdev.chiaro.domain.RadarHour
import com.callbackdev.chiaro.domain.RadarLook
import com.callbackdev.chiaro.domain.RadarMosaic
import com.callbackdev.chiaro.domain.model.City
import com.callbackdev.chiaro.domain.model.Coordinates
import java.io.IOException
import java.time.Duration
import java.time.Instant
import java.util.concurrent.CopyOnWriteArrayList
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.runBlocking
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

/**
 * The radar of the rest of Europe, on two pieces of a real image (31 dic 2026, 14:00 UTC): its header and its first tile, Iceland's. What each square
 * should be was read from the whole file by another reader (tifffile), and where a place falls by PROJ.
 */
class OperaSourceTest {

    private val head = piece("opera-head.bin")
    private val tile = piece("opera-tile-0.bin")
    private val now: Instant = Instant.parse("2026-12-31T14:14:00Z")
    private val asked = CopyOnWriteArrayList<String>()

    /** What each store does with a file: its hour in, a code out. */
    private var first: (String) -> Int = { 206 }
    private var second: (String) -> Int = { 206 }

    private fun piece(name: String) = checkNotNull(javaClass.getResourceAsStream("/radar/$name")).use { it.readBytes() }

    private val client = OkHttpClient.Builder().addInterceptor(
        Interceptor { chain ->
            val url = chain.request().url
            if (url.host == "127.0.0.1") return@Interceptor chain.proceed(chain.request())
            val range = checkNotNull(chain.request().header("Range"))
            val hour = url.encodedPath.substringAfter("T").substringBefore("@")
            asked += "${url.host} $hour $range"
            val code = (if (url.host == "first.test") first else second)(hour)
            if (code < 0) throw IOException("off")
            val bytes = when {
                code != 206 -> ByteArray(0)
                range == "bytes=0-6143" -> head
                range == "bytes=649429-690228" -> tile
                else -> error(range)
            }
            Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1).code(code).message("-").body(bytes.toResponseBody()).build()
        }
    ).build()
    private val source = RadarSource(client, operaStores = listOf("https://first.test", "https://second.test"))

    private fun city(lat: Double, lon: Double, country: String? = "IS") = City((lat * 1000).toLong(), "x", null, null, Coordinates(lat, lon), "Atlantic/Reykjavik", countryCode = country)
    private val wet = city(65.16842, -14.37034)
    private val reykjavik = city(64.147, -21.943)
    private val ocean = city(66.94308, -35.45635)

    private fun look(city: City, at: Instant = now, withArea: Boolean = false) = runBlocking { source.at(city, at, withArea) }

    @Test
    fun `a place falls where PROJ puts it, and the north leans as it does there`() {
        listOf(
            doubleArrayOf(64.147, -21.943, 455_117.812, -722_555.287, 28.1628), doubleArrayOf(38.72, -9.14, 289_558.897, -3_686_741.963, 13.2920),
            doubleArrayOf(60.17, 24.94, 2_772_921.686, -1_434_843.312, -12.7964), doubleArrayOf(48.8566, 2.3522, 1_389_240.636, -2_753_205.953, 5.9045)
        ).forEach { (lat, lon, east, north, turn) ->
            val (x, y) = OperaImage.project(lat, lon)
            assertEquals(east, x, 0.01)
            assertEquals(north, y, 0.01)
            assertEquals(turn, OperaImage.turnAt(lat, lon).degrees, 0.001)
        }
        assertEquals(1376 to 694, OperaImage.cellOf(48.8566, 2.3522))
        // The Canaries, Ankara and New York are outside the image.
        listOf(28.12 to -15.43, 39.93 to 32.86, 40.7 to -74.0).forEach { (lat, lon) -> assertNull(OperaImage.cellOf(lat, lon)) }
    }

    @Test
    fun `the header reads, and another file's does not`() {
        assertEquals(649_429..690_228, OperaImage.of(head)!!.bytesOf(0))
        assertNull(OperaImage.of(head.copyOf().also { it[0] = 'M'.code.toByte() }))
        assertNull(OperaImage.of(head.copyOf(100)))
        // The first entry of the directory is the width: an image of another size is another image.
        val at = java.nio.ByteBuffer.wrap(head).order(java.nio.ByteOrder.LITTLE_ENDIAN).getInt(4)
        assertNull(OperaImage.of(head.copyOf().also { it[at + 2 + 8] = 1 }))
    }

    /** The two that Italy's reader would have taken for one: under the noise is dry, out of reach is not covered. */
    @Test
    fun `a rain, a dry sky and a place no radar sees`() {
        val seen = look(wet) as RadarLook.Seen
        assertEquals(Instant.parse("2026-12-31T14:00:00Z"), seen.sight.at)
        assertEquals(RadarMosaic.EUROPE, seen.sight.mosaic)
        assertEquals(2.17, seen.sight.hereMmPerHour!!, 0.001)
        assertEquals(2.73, seen.sight.nearMmPerHour, 0.001)
        assertNull(seen.area)
        assertEquals(0.0, (look(reykjavik) as RadarLook.Seen).sight.nearMmPerHour, 0.0)
        assertEquals(RadarLook.Blind(Instant.parse("2026-12-31T14:00:00Z"), RadarMosaic.EUROPE), look(ocean))
    }

    @Test
    fun `the image around a place answers for seventy-five kilometres, and has the squares its corners need`() {
        val area = (look(wet, withArea = true) as RadarLook.Seen).area!!
        assertEquals(75, area.reachKm)
        assertEquals(2, area.squareKm)
        assertTrue("${area.size}", area.size * area.squareKm / 2.0 >= area.turn.cornerOf(75.0))
        val middle = area.size / 2
        assertEquals(2.17f, area.rainAt(middle, middle), 0.001f)
        assertEquals(2.05f, area.rainAt(middle - 1, middle - 1), 0.001f)
        // The place is on its middle square.
        assertTrue(area.placeEast - (area.west + middle * 2) in 0.0..2.0 && area.north - middle * 2 - area.placeNorth in 0.0..2.0)
    }

    /** The card asks for the place alone and the page for what is around it: two answers to one question would be a defect. */
    @Test
    fun `the card and the page read the same of the place`() {
        val places = (0 until 40).map { city(64.2 + it % 8 * 0.28, -21.0 + it / 8 * 1.6) }
        var wetOnes = 0
        places.forEach { place ->
            val card = runBlocking { RadarSource(client, operaStores = listOf("https://first.test", "https://second.test")).at(place, now) }
            val page = runBlocking { RadarSource(client, operaStores = listOf("https://first.test", "https://second.test")).at(place, now, withArea = true) }
            assertEquals((page as? RadarLook.Seen)?.sight, (card as? RadarLook.Seen)?.sight)
            page as? RadarLook.Seen ?: return@forEach
            assertEquals(page.area!!.rainsHere(), page.sight.nearMmPerHour >= 0.5)
            if (page.area!!.rainsHere()) wetOnes++
        }
        assertTrue("$wetOnes", wetOnes > 0)
    }

    @Test
    fun `two requests a look, and none until another image can be there`() {
        look(wet)
        assertEquals(listOf("first.test 1400 bytes=0-6143", "first.test 1400 bytes=649429-690228"), asked)
        // The image of 14:15 is out at 14:28.
        look(wet, now.plus(Duration.ofMinutes(13)))
        assertEquals(2, asked.size)
        look(wet, now.plus(Duration.ofMinutes(14)))
        assertEquals("first.test 1415 bytes=0-6143", asked[2])
    }

    /** Athens has an image and nobody looking: a tile every quarter of an hour would say it again each time. */
    @Test
    fun `a place no radar reaches is asked of once an hour`() {
        look(ocean, withArea = true)
        // One image may be the radar's that missed it: the next is asked for as soon as it can be there, and then it is the place.
        look(ocean, now.plus(Duration.ofMinutes(14)), withArea = true)
        val twice = asked.size
        assertEquals("first.test 1415", asked.last().substringBefore(" bytes"))
        look(ocean, now.plus(Duration.ofMinutes(68)), withArea = true)
        assertEquals(twice, asked.size)
        look(ocean, now.plus(Duration.ofMinutes(70)), withArea = true)
        assertTrue(asked.size > twice)
        assertEquals(RadarMosaic.EUROPE, RadarSource.mosaicOf(ocean))
        assertNull(RadarSource.mosaicOf(city(40.7, -74.0, "US")))
    }

    @Test
    fun `an image that is late is the one before it, as long as that is young enough`() {
        first = { if (it == "1400") 404 else 206 }
        second = { if (it == "1400") 404 else 206 }
        assertEquals(Instant.parse("2026-12-31T13:45:00Z"), look(wet)!!.imageAt)
        assertEquals(listOf("first.test 1400", "second.test 1400", "first.test 1345", "first.test 1345"), asked.map { it.substringBefore(" bytes") })
        // At 14:27 the one of 13:45 is 42 minutes old, and nothing is what the radar says.
        first = { 404 }
        second = { 404 }
        assertEquals(RadarLook.NoAnswer, look(reykjavik, now.plus(Duration.ofMinutes(13))))
    }

    @Test
    fun `the second store answers for the first, down or without the image`() {
        listOf(-1, 503, 404).forEach { code ->
            first = { code }
            asked.clear()
            val fresh = RadarSource(client, operaStores = listOf("https://first.test", "https://second.test"))
            assertEquals("$code", 2.17, (runBlocking { fresh.at(wet, now) } as RadarLook.Seen).sight.hereMmPerHour!!, 0.001)
            assertEquals("$code", listOf("first.test", "second.test", "second.test"), asked.map { it.substringBefore(" ") })
        }
    }

    @Test
    fun `no store is no answer, asked again after five minutes`() {
        first = { -1 }
        second = { 503 }
        assertEquals(RadarLook.NoAnswer, look(wet))
        val once = asked.size
        look(wet, now.plus(Duration.ofMinutes(4)))
        assertEquals(once, asked.size)
        first = { 206 }
        assertTrue(look(wet, now.plus(Duration.ofMinutes(5))) is RadarLook.Seen)
    }

    /** 1 gen 2027: until then the image in hand stood for its quarter of an hour, or for the hour of a blind place, after an ask that had failed. */
    @Test
    fun `an ask that fails with an image in hand is made again after five minutes`() {
        listOf(wet to true, ocean to false).forEach { (place, seen) ->
            first = { 206 }
            look(place)
            first = { -1 }
            second = { -1 }
            // The card's look had no image around; the page's ask for it fails.
            look(place, now.plus(Duration.ofMinutes(14)), withArea = true)
            first = { 206 }
            val before = asked.size
            look(place, now.plus(Duration.ofMinutes(18)), withArea = true)
            assertEquals(before, asked.size)
            val again = look(place, now.plus(Duration.ofMinutes(19)), withArea = true)
            assertTrue(asked.size > before)
            assertEquals(seen, (again as? RadarLook.Seen)?.area != null)
        }
    }

    /** The phone's geocoder did not answer (1 gen 2027): Rome was under Europe's radar, which does not see it, and was told so. */
    @Test
    fun `a place with no country is under Europe's image only where Italy's does not reach`() {
        listOf(41.9 to 12.5, 45.46 to 9.19, 38.12 to 13.36, 46.05 to 14.51).forEach { (lat, lon) -> assertNull(RadarSource.mosaicOf(city(lat, lon, null))) }
        listOf(52.52 to 13.4, 40.42 to -3.7, 64.147 to -21.943).forEach { (lat, lon) ->
            assertEquals(RadarMosaic.EUROPE, RadarSource.mosaicOf(city(lat, lon, null)))
        }
        assertEquals(RadarMosaic.EUROPE, RadarSource.mosaicOf(city(46.05, 14.51, "SI")))
        assertEquals(RadarMosaic.ITALY, RadarSource.mosaicOf(city(41.9, 12.5, "IT")))
    }

    /** Italy's rule takes a rain away, and must never do it on the word of the other radar. */
    @Test
    fun `a look is given back only as of the radar it is of`() = runBlocking {
        look(reykjavik)
        assertEquals(RadarMosaic.EUROPE, (source.last(reykjavik) as RadarLook.Seen).sight.mosaic)
        assertNull(source.last(reykjavik.copy(countryCode = "IT")))
    }

    /** A silent first store is not waited for past its patience, and the look is the second's. */
    @Test
    fun `a store that is silent does not hold the look`() {
        java.net.ServerSocket(0).use { mute ->
            val stalled = RadarSource(client, operaStores = listOf("http://127.0.0.1:${mute.localPort}", "https://second.test"))
            val from = System.nanoTime()
            assertTrue(runBlocking { stalled.at(wet, now) } is RadarLook.Seen)
            assertTrue(Duration.ofNanos(System.nanoTime() - from) < Duration.ofSeconds(5))
            assertTrue(asked.all { it.startsWith("second.test") })
        }
    }

    @Test
    fun `the hour is five images, and one that is not there is a hole`() {
        first = { if (it == "1315") 404 else 206 }
        second = { 404 }
        val area = (look(wet, withArea = true) as RadarLook.Seen).area!!
        val hour = runBlocking { source.hour(wet, RadarHour.endingOn(area)).last() }
        assertEquals(listOf("13:00", "13:15", "13:30", "13:45", "14:00"), hour.frames.map { it.at.toString().substring(11, 16) })
        assertEquals(1, hour.missing)
        assertTrue(hour.frames[1] is RadarHour.Frame.Missing)
        assertTrue(hour.moves)
    }

    @Test
    fun `out of both images nothing is asked, and San Marino is under Italy's`() {
        assertNull(look(city(40.7, -74.0, "US")))
        assertTrue(asked.isEmpty())
        runCatching { look(city(43.94, 12.45, "SM")) }
        assertTrue(asked.none { "first.test" in it })
        assertNotNull(OperaImage.cellOf(43.94, 12.45))
    }
}
