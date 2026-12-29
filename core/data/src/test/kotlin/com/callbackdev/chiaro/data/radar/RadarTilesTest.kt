package com.callbackdev.chiaro.data.radar

import android.graphics.Bitmap
import com.callbackdev.chiaro.domain.RadarArea
import com.callbackdev.chiaro.domain.RadarHour
import com.callbackdev.chiaro.domain.RadarLook
import com.callbackdev.chiaro.domain.RadarRoad
import com.callbackdev.chiaro.domain.model.City
import com.callbackdev.chiaro.domain.model.Coordinates
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.time.Duration
import java.time.Instant
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.math.abs
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/** The reserve (29 dic 2026): the files of the platform's own site, against the service's image of the same moment (resources/radar). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class RadarTilesTest {

    private val stamp = Instant.parse("2026-12-27T11:10:00Z")
    private val now: Instant = Instant.parse("2026-12-27T11:19:00Z")
    private val directory = piece("directory.bin")
    private val rows = piece("rows.bin")
    private val tile = piece("tile-66-46.webp")
    private val asked = CopyOnWriteArrayList<String>()

    /** What the site answers of a file, by its address; 403 is what it says of one it does not have. */
    private var site: (String) -> Pair<Int, ByteArray> = { path -> if ("/1110/7/66/46/" in path) 200 to tile else 403 to ByteArray(0) }

    /** What the service answers, null where it does not. */
    private var service: (String, String?) -> Pair<Int, ByteArray> = { _, _ -> 503 to ByteArray(0) }

    private fun piece(name: String) = checkNotNull(javaClass.getResourceAsStream("/radar/$name")).use { it.readBytes() }

    private val client = OkHttpClient.Builder().addInterceptor(
        Interceptor { chain ->
            val request = chain.request()
            val path = request.url.encodedPath
            asked += path
            val (code, bytes) = if (request.url.host == "s3-prod-dpc-radar-webp-cache.s3.eu-south-1.amazonaws.com") site(path)
            else service(path, request.header("Range")?.removePrefix("bytes="))
            Response.Builder().request(request).protocol(Protocol.HTTP_1_1).code(code).message("-").body(bytes.toResponseBody()).build()
        }
    ).build()
    private val source = RadarSource(client)

    /** On the middle of a square of row 340, where the piece of the service's image is. */
    private fun place(column: Int): City {
        val (lat, lon) = RadarImage.unproject(-600_000 + (column + 0.5) * 1000, 650_000 - 340.5 * 1000)
        return City(column.toLong(), "x$column", null, null, Coordinates(lat, lon), "Europe/Rome", countryCode = "IT")
    }

    private fun ofService(column: Int): RadarArea = place(column).coordinates.let { (lat, lon) ->
        RadarImage.of(directory, 466244)!!.area(rows, 340, column, RadarImage.REACH, lat, lon, stamp)!!
    }

    private fun ofSite(column: Int, at: Instant = stamp): RadarFound = place(column).coordinates.let { (lat, lon) ->
        runBlocking { RadarTiles(client).at(lat, lon, RadarImage.REACH, at) }
    }

    /** The service, well. */
    private fun answers(at: Instant = stamp): (String, String?) -> Pair<Int, ByteArray> = { path, range ->
        when {
            "findLast" in path -> 200 to """{"lastProducts":[{"time":${at.toEpochMilli()}}]}""".toByteArray()
            "downloadProduct" in path -> 200 to """{"key":"SRI/27-12-2026-11-10.tif","url":"https://images.test/sri.tif"}""".toByteArray()
            range == "0-7" -> 206 to byteArrayOf(0x49, 0x49, 0x2A, 0, 0x44, 0x1D, 0x07, 0)
            range == "466244-" -> 206 to directory
            range == "219662-221286" -> 206 to rows
            else -> 416 to ByteArray(0)
        }
    }

    @Test
    fun `there and back on the plane is the same place, to the metre`() {
        for (lat in 35..47) for (lon in 5..20) {
            val (x, y) = RadarImage.project(lat.toDouble(), lon.toDouble())
            val (la, lo) = RadarImage.unproject(x, y)
            assertEquals(lat.toDouble(), la, 1e-5)
            assertEquals(lon.toDouble(), lo, 1e-5)
        }
    }

    /** Two hundred places of one row, rain and dry: the same squares, within half a step of the file's. */
    @Test
    fun `it is the service's image, rounded`() {
        var squares = 0
        var wet = 0
        for (column in 60 until 276) {
            val service = ofService(column)
            val site = (ofSite(column) as? RadarFound.Image)?.area ?: continue
            assertEquals(RadarRoad.SITE, site.road)
            assertTrue(site.isAround(service))
            assertEquals(service.west, site.west, 1e-9)
            assertEquals(service.north, site.north, 1e-9)
            for (row in 1..3) for (at in 1..3) {
                val one = service.rainAt(row, at)
                val other = site.rainAt(row, at)
                assertEquals("$column", one.isNaN(), other.isNaN())
                if (one.isNaN()) continue
                squares++
                // Half a step is 0.2; past it the pixel stands across two squares, on the side of a shower, and is between the two.
                if (abs(one - other) > 0.2) {
                    val around = (row - 1..row + 1).flatMap { r -> (at - 1..at + 1).map { service.rainAt(r, it) } }
                    assertTrue("$column: $one $other", other in around.min() - 0.2f..around.max() + 0.2f)
                }
                if (one > 0) wet++
            }
        }
        assertTrue("$squares $wet", squares > 1_500 && wet > 40)
    }

    @Test
    fun `the service answers, and the site is not asked`() {
        service = answers()
        val look = runBlocking { source.at(place(172), now) } as RadarLook.Seen
        assertEquals(3.56, look.sight.nearMmPerHour, 0.001)
        assertTrue(asked.none { it.endsWith(".webp") })
    }

    @Test
    fun `the service does not answer, and the same look comes from the site`() {
        val look = runBlocking { source.at(place(172), now) } as RadarLook.Seen
        assertEquals(stamp, look.sight.at)
        assertEquals(3.56, look.sight.nearMmPerHour, 0.2)
        // One file, of the newest hour there can be, eight minutes back from the clock.
        assertEquals(listOf("/SRI/2026/12/27/1110/7/66/46/sri.webp"), asked.filter { it.endsWith(".webp") })
        // The page's look has the whole image, and says by which road.
        val page = runBlocking { source.at(place(172), now, withArea = true) } as RadarLook.Seen
        assertEquals(RadarSource.AREA_REACH, page.area!!.reachKm)
        assertEquals(RadarRoad.SITE, page.area!!.road)
    }

    /** 28 dic 2026: it went on saying that the last image was of hours before, and once of six days before. */
    @Test
    fun `an old last image is not used where the site has a new one, and never takes the place of a newer`() {
        service = answers(stamp.minus(Duration.ofHours(3)))
        val city = place(172)
        assertEquals(stamp, (runBlocking { source.at(city, now) } as RadarLook.Seen).sight.at)
        site = { 403 to ByteArray(0) }
        assertEquals(stamp, (runBlocking { source.at(city, now.plusSeconds(360)) } as RadarLook.Seen).sight.at)
        // With nothing better it is what there is, and whoever reads it judges its age.
        val other = place(180)
        assertEquals(stamp.minus(Duration.ofHours(3)), (runBlocking { source.at(other, now) } as RadarLook.Seen).sight.at)
    }

    /** A silent service is not waited for: the cards' alarm has five seconds in all. */
    @Test
    fun `a service that is silent is given two seconds`() {
        service = { _, _ -> Thread.sleep(6_000); 503 to ByteArray(0) }
        val from = System.nanoTime()
        val look = runBlocking { source.at(place(172), now) }
        assertTrue(look is RadarLook.Seen)
        // The fake cannot be interrupted as a socket is: what is counted is when the site was asked and had answered.
        assertTrue(asked.any { it.endsWith(".webp") })
        assertTrue(Duration.ofNanos(System.nanoTime() - from) < Duration.ofSeconds(9))
    }

    @Test
    fun `the image not there yet is the one before it, and past the third there is none`() {
        val tiles = RadarTiles(client)
        val (lat, lon) = place(172).coordinates
        fun last(minutes: Long) = runBlocking { tiles.last(lat, lon, RadarImage.REACH, stamp.plus(Duration.ofMinutes(minutes))) }
        assertNull(last(7))
        assertEquals(stamp, last(8)!!.at)
        assertEquals(stamp, last(22)!!.at)
        assertNull(last(23))
    }

    @Test
    fun `a place it does not see is not a dry one, nor is a file that is missing beside it`() {
        assertEquals(RadarLook.Blind(stamp), runBlocking { source.at(seenByNobody(), now) })
        // Seventy-five kilometres round, on four files of which one is there.
        val (lat, lon) = place(172).coordinates
        val area = (runBlocking { RadarTiles(client).at(lat, lon, RadarSource.AREA_REACH, stamp) } as RadarFound.Image).area
        assertTrue(area.hasBlind)
        assertTrue(area.seesPlace)
        assertFalse(area.isSeen(area.reachKm, 0) && area.isSeen(0, area.reachKm))
        // With the place's own missing there is no image at all.
        site = { path -> if ("/7/66/46/" in path) 403 to ByteArray(0) else 200 to tile }
        assertEquals(RadarFound.None, runBlocking { RadarTiles(client).at(lat, lon, RadarSource.AREA_REACH, stamp) })
    }

    /** At the west edge of what the radars see, in the same file. */
    private fun seenByNobody(): City = (54 until 70).firstNotNullOf { column ->
        place(column).takeIf { (ofSite(column) as? RadarFound.Image)?.area?.seesPlace == false }
    }

    @Test
    fun `what is not such a file is no image`() {
        fun file(side: Int, color: Int): ByteArray = ByteArrayOutputStream().also { out ->
            Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888).apply { eraseColor(color) }.compress(Bitmap.CompressFormat.WEBP_LOSSLESS, 100, out)
        }.toByteArray()
        fun read(bytes: ByteArray, code: Int = 200): RadarFound { site = { code to bytes }; return ofSite(172) }
        assertTrue(read(file(256, 0xFF140000.toInt())) is RadarFound.Image)
        // A picture in colours, another size, a page of words, an error.
        assertEquals(RadarFound.Failed, read(file(256, 0xFF0096FA.toInt())))
        assertEquals(RadarFound.Failed, read(file(512, 0xFF140000.toInt())))
        assertEquals(RadarFound.Failed, read("<html>".toByteArray()))
        assertEquals(RadarFound.Failed, read(tile, code = 500))
        site = { throw IOException("off") }
        assertEquals(RadarFound.Failed, ofSite(172))
        assertEquals(RadarLook.NoAnswer, runBlocking { source.at(place(172), now) })
    }

    /** The page is on the site's image: the hour is the site's from the start, and a service that is down is not asked twelve times. */
    @Test
    fun `the hour goes by the road its last image came by`() {
        site = { 200 to tile }
        val last = (runBlocking { source.at(place(172), now, withArea = true) } as RadarLook.Seen).area!!
        asked.clear()
        val hour = runBlocking { source.hour(place(172), RadarHour.endingOn(last)).toList().last() }
        assertEquals(0, hour.missing)
        assertTrue(hour.moves)
        assertTrue(asked.all { it.endsWith(".webp") })
        assertTrue(hour.frames.indices.all { hour.areaAt(it)!!.road == RadarRoad.SITE })
    }

    /** The page is on the service's image and the service goes down: two images are asked of it at most, and the site has them all. */
    @Test
    fun `a service that goes down in the middle of an hour is let go`() {
        site = { 200 to tile }
        val hour = runBlocking { source.hour(place(172), RadarHour.endingOn(ofService(172))).toList().last() }
        assertEquals(0, hour.missing)
        assertTrue(asked.count { "downloadProduct" in it } <= 2)
        assertEquals(RadarRoad.SERVICE, hour.last.road)
        assertEquals(RadarRoad.SITE, hour.areaAt(0)!!.road)
    }
}
