package com.callbackdev.chiaro.ui.today

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.domain.RadarArea
import com.callbackdev.chiaro.ui.theme.DarkMapColors
import com.callbackdev.chiaro.ui.theme.LightMapColors
import java.time.Instant
import kotlin.coroutines.CoroutineContext
import kotlin.math.abs
import kotlin.math.hypot
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/** What is under the radar's rain (29 dic 2026): the files `tools/gen_radar_map.py` writes, and the land made of them around a place. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class RadarLandTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val land = checkNotNull(runBlocking { RadarLand.load(context) })

    private fun town(name: String) = land.towns.first { it.name.said(true) == name }
    private fun ground(name: String) = town(name).let { RadarGround.of(context, land, it.east, it.north) }

    @Test
    fun `the towns are the largest first, by both names, where they are`() {
        assertEquals("Roma", land.towns.first().name.said(true))
        assertEquals("Rome", land.towns.first().name.said(false))
        // In the mosaic's own plane: Milan is 259 km west and 390 north of its origin (RadarImage.project).
        assertEquals(-258.9, town("Milano").east, 1.0)
        assertEquals(390.2, town("Milano").north, 1.0)
        assertTrue(land.towns.none { it.name.said(true) == "Lingotto" })
        // The one on its island, not the hamlet by Cagliari that has its name.
        assertTrue(land.towns.none { it.name.said(true) == "La Maddalena" && it.north < -200 })
        assertEquals("Nizza", land.towns.first { it.name.said(false) == "Nice" }.name.said(true))
    }

    /**
     * Everywhere a place can be opened, the islands and the corners of the country included. The first draft had no land under half of Italy: a
     * WebP is cut only at even pixels, and whether a place met them was a matter of chance.
     */
    @Test
    fun `there is land under every place`() {
        val spread = mutableListOf(town("Cagliari"), town("Aosta"), town("Udine"), town("Lecce"))
        land.towns.forEach { t -> if (spread.none { hypot(it.east - t.east, it.north - t.north) < 130 }) spread += t }
        assertTrue("${spread.size}", spread.size > 20)
        spread.forEach { t ->
            val made = RadarGround.of(context, land, t.east, t.north)
            // A town is on dry land, or at the water's edge.
            assertTrue("${t.name.said(true)}: ${made.offshoreKm(0.0, 0.0)}", made.offshoreKm(0.0, 0.0) < 1.5)
            assertTrue(t.name.said(true), made.towns.contains(t))
        }
        assertTrue(lampedusa.offshoreKm(0.0, 0.0) < 1.5)
        assertTrue(lampedusa.offshoreKm(0.0, 60.0) > 20)
        assertEquals("Stretto di Sicilia", lampedusa.seaAt(0.0, 30.0)!!.said(true))
    }

    /** The farthest place from the rest, and the first draft's sea ended before it: too small for a name of its own. */
    private val lampedusa by lazy { RadarGround.of(context, land, 9.9, -720.8) }

    @Test
    fun `the sea is where it is, and has its name`() {
        val genoa = ground("Genova")
        assertTrue(genoa.offshoreKm(0.0, 30.0) > 15)
        assertEquals(0.0, genoa.offshoreKm(0.0, -30.0), 0.5)
        assertEquals("Mar Ligure", genoa.seaAt(0.0, 30.0)!!.said(true))
        assertEquals("Ligurian Sea", genoa.seaAt(0.0, 30.0)!!.said(false))
        assertEquals("Mare Adriatico", ground("Ancona").seaAt(20.0, -20.0)!!.said(true))
        assertEquals("Mar Tirreno", ground("Napoli").seaAt(-40.0, 30.0)!!.said(true))
        assertEquals("Mar Ionio", ground("Catania").seaAt(40.0, 0.0)!!.said(true))
        assertEquals("Golfo di Taranto", ground("Taranto").seaAt(0.0, 30.0)!!.said(true))
        assertEquals("Mare di Sardegna", ground("Alghero").seaAt(-30.0, 0.0)!!.said(true))
        assertNull(ground("Milano").seaAt(0.0, 0.0))
    }

    @Test
    fun `a lake is among the waters, and inland there is no sea`() {
        val garda = ground("Desenzano del Garda")
        assertTrue(garda.lakes.any { it.name.said(true) == "Lago di Garda" })
        assertTrue(garda.offshoreKm(6.0, -8.0) > 1)
        assertTrue(!garda.waters.isEmpty && !garda.largeWaters.isEmpty)
        // Rivers of every size: the Po is within seventy-five kilometres, the Mincio and smaller ones nearer.
        assertTrue(garda.rivers.none { it.isEmpty })
    }

    @Test
    fun `the paths stay within the square they are cut to`() {
        listOf(ground("Venezia"), lampedusa, ground("Messina")).forEach { made ->
            val bounds = made.waters.getBounds()
            assertTrue("$bounds", listOf(bounds.left, bounds.top, bounds.right, bounds.bottom).all { abs(it) <= RadarGround.HALF_KM + 0.01 })
        }
    }

    @Test
    fun `its picture is the theme's, the plain at its own colour and the peaks at another`() {
        val milan = ground("Milano")
        listOf(LightMapColors, DarkMapColors).forEach { colors ->
            val tile = milan.paint(colors).land
            // The image covers the square, and its middle is Milan's plain within a breath of the token.
            assertTrue(tile.x <= -RadarGround.HALF_KM && tile.x + tile.bitmap.width * tile.kmPerPixel >= RadarGround.HALF_KM)
            assertTrue(tile.y <= -RadarGround.HALF_KM && tile.y + tile.bitmap.height * tile.kmPerPixel >= RadarGround.HALF_KM)
            fun at(x: Float, y: Float) = androidx.compose.ui.graphics.Color(tile.bitmap.getPixel(((x - tile.x) / tile.kmPerPixel).toInt(), ((y - tile.y) / tile.kmPerPixel).toInt()))
            val plain = at(0f, 30f)
            assertEquals(colors.plain.red, plain.red, 0.06f)
            assertEquals(colors.plain.green, plain.green, 0.06f)
            assertEquals(colors.plain.blue, plain.blue, 0.06f)
            assertNotEquals(plain, at(-20f, -80f))
        }
    }

    private fun area(name: String) = town(name).let { RadarArea(Instant.EPOCH, 51, FloatArray(51 * 51), it.east, it.north, it.east - 25, it.north + 25) }

    /** The ground under the rain, for the title: where the rain is, on the map's own heights. */
    @Test
    fun `the rain on the Alps is higher than the one on the plain`() = runBlocking {
        val at = area("Bergamo")
        fun rain(north: IntRange) = RadarArea(
            Instant.EPOCH, 151, FloatArray(151 * 151) { if (75 - it / 151 in north && it % 151 in 60..90) 2f else 0f },
            at.placeEast, at.placeNorth, at.placeEast - 75.5, at.placeNorth + 75.5
        )
        val plain = checkNotNull(RadarGround.highestRain(context, rain(-40..-10)))
        val alps = checkNotNull(RadarGround.highestRain(context, rain(35..50)))
        assertTrue("$plain $alps", plain < 400 && alps > 2_000)
        assertNull(RadarGround.highestRain(context, rain(200..201)))
        // The same from the land already made for the page.
        checkNotNull(RadarGround.around(context, at))
        assertEquals(alps, checkNotNull(RadarGround.highestRain(context, rain(35..50))), 1.0)
    }

    /** A page closed while its land was being made, and its thread with it: the next page still has its own. The first draft waited forever. */
    @Test
    fun `who goes away half way leaves the land to the others`() {
        val gone = object : CoroutineDispatcher() {
            override fun dispatch(context: CoroutineContext, block: Runnable) = Unit
        }
        CoroutineScope(gone).launch(start = CoroutineStart.UNDISPATCHED) { RadarGround.around(context, area("Perugia")) }
        val made = runBlocking { withTimeout(20_000) { RadarGround.around(context, area("Bari")) } }
        assertTrue(checkNotNull(made).isOf(area("Bari")))
    }

    /** The card and the page ask together: the land is made once, and it is the same. */
    @Test
    fun `it is made once for a place`() = runBlocking {
        val asked = List(4) { async { RadarGround.around(context, area("Bologna")) } }.awaitAll()
        assertNotNull(asked[0])
        asked.forEach { assertSame(asked[0], it) }
        val other = checkNotNull(RadarGround.around(context, area("Bari")))
        assertTrue(other.isOf(area("Bari")) && !other.isOf(area("Bologna")))
    }

    @Test
    fun `a shape is cut to the square, and one within it is not`() {
        fun shape(vararg at: Double) = doubleArrayOf(*at)
        val within = shape(-1.0, -1.0, 1.0, -1.0, 1.0, 1.0, -1.0, 1.0)
        assertEquals(within.toSet(), clipToSquare(within, 2.0).toSet())
        assertEquals(8, clipToSquare(within, 2.0).size)
        // All around the square: the square itself.
        val around = clipToSquare(shape(-9.0, -9.0, 9.0, -9.0, 9.0, 9.0, -9.0, 9.0), 2.0)
        assertEquals(4, (0 until around.size / 2).map { around[2 * it] to around[2 * it + 1] }.toSet().size)
        assertTrue(around.all { abs(it) == 2.0 })
        // Half out, on the right: the side at 2 and nothing past it.
        val half = clipToSquare(shape(0.0, -1.0, 6.0, -1.0, 6.0, 1.0, 0.0, 1.0), 2.0)
        assertEquals(2.0, half.filterIndexed { i, _ -> i % 2 == 0 }.max(), 0.0)
        assertArrayEquals(doubleArrayOf(), clipToSquare(shape(5.0, 5.0, 6.0, 5.0, 6.0, 6.0), 2.0), 0.0)
    }
}
