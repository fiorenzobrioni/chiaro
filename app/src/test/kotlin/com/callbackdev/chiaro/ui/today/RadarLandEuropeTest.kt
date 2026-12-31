package com.callbackdev.chiaro.ui.today

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.domain.RadarArea
import com.callbackdev.chiaro.domain.RadarMosaic
import com.callbackdev.chiaro.domain.RadarTurn
import com.callbackdev.chiaro.ui.theme.LightMapColors
import java.time.Instant
import kotlin.math.abs
import kotlin.math.hypot
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/** The land under OPERA's rain (31 dic 2026): the squares `tools/gen_radar_map_eu.py` writes, and the ground made of them around a place. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class RadarLandEuropeTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    /** Every square there is, by its column and its row. */
    private val squares: Map<Pair<Int, Int>, RadarLand> by lazy {
        context.assets.list("radar_eu").orEmpty().filter { it.endsWith(".json") }.associate { file ->
            val (column, row) = file.removeSuffix(".json").split("_").map(String::toInt)
            (column to row) to checkNotNull(at((column + 0.5) * RadarLand.TILE_KM, -(row + 0.5) * RadarLand.TILE_KM)) { file }
        }
    }

    private fun at(east: Double, north: Double) = runBlocking { RadarLand.load(context, RadarMosaic.EUROPE, east, north) }

    private fun ground(town: RadarLand.Town) =
        RadarGround.of(context, checkNotNull(at(town.east, town.north)), town.east, town.north, RadarMosaic.EUROPE)

    /** The towns of the square itself, not the ones it repeats from beyond its edge. */
    private fun own(square: Pair<Int, Int>, land: RadarLand) = land.towns.filter {
        it.east >= square.first * RadarLand.TILE_KM && it.east < (square.first + 1) * RadarLand.TILE_KM &&
            -it.north >= square.second * RadarLand.TILE_KM && -it.north < (square.second + 1) * RadarLand.TILE_KM
    }

    private val towns by lazy { squares.flatMap { (square, land) -> own(square, land) } }
    private fun town(english: String) = towns.filter { it.name.said(false) == english }.maxBy { it.people }

    @Test
    fun `every square reads, and is as wide as the app takes it to be`() {
        assertTrue("${squares.size}", squares.size > 60)
        squares.forEach { (square, land) ->
            assertEquals("$square", RadarLand.TILE_KM, land.frame.tile)
            assertEquals("$square", 0.25, land.frame.cell, 0.0)
        }
        // Out of the image, and in the middle of the ocean: nothing to read, and the rain is drawn without a land.
        assertNull(at(-10.0, -10.0))
        assertNull(at(200.0, -200.0))
    }

    @Test
    fun `there is land under every place, from one end of Europe to the other`() {
        val spread = mutableListOf<RadarLand.Town>()
        towns.sortedByDescending { it.people }.forEach { t -> if (spread.none { hypot(it.east - t.east, it.north - t.north) < 170 }) spread += t }
        assertTrue("${spread.size}", spread.size > 100)
        spread.forEach { t ->
            val made = ground(t)
            assertTrue("${t.name.said(false)}: ${made.offshoreKm(0.0, 0.0)}", made.offshoreKm(0.0, 0.0) < 2.5)
            assertTrue(t.name.said(false), made.towns.any { it.east == t.east && it.north == t.north })
        }
    }

    @Test
    fun `the towns have both names, and a quarter is not one of them`() {
        assertEquals("Londra", town("London").name.said(true))
        assertEquals("Vienna", town("Vienna").name.said(true))
        assertEquals("Siviglia", town("Seville").name.said(true))
        assertEquals("Monaco di Baviera", town("Munich").name.said(true))
        val written = towns.map { it.name.said(false) }.toSet()
        listOf("Paris 15 Vaugirard", "Mokotów", "Ciudad Lineal", "Islington").forEach { assertFalse(it, it in written) }
        // Towns of their own beside a great one, and they stay.
        listOf("Boulogne-Billancourt", "Getafe", "Watford").forEach { assertTrue(it, it in written) }
    }

    @Test
    fun `the seas have their names`() {
        fun off(town: String, x: Double, y: Double) = ground(town(town)).seaAt(x, y)?.said(true)
        assertEquals("La Manica", off("Le Havre", -30.0, -20.0))
        assertEquals("Mare del Nord", off("The Hague", -40.0, -10.0))
        assertEquals("Golfo del Leone", off("Marseille", -40.0, 30.0))
        // The Italian map's own names go first: the general one has only the Mediterranean here.
        assertEquals("Mar Ligure", off("Nice", 15.0, 20.0))
        assertEquals("Mar Baltico", off("Gdansk", 20.0, -55.0))
        assertEquals("Oceano Atlantico", off("Porto", -50.0, 0.0))
        assertNull(off("Prague", 0.0, 0.0))
    }

    /** A place by the edge of its square has the pictures of the one beside it: no step, and no flat land where there are mountains. */
    @Test
    fun `the ground goes on past the edge of a square`() {
        val edge = towns.filter { t ->
            val (e, n) = t.east.mod(RadarLand.TILE_KM) to (-t.north).mod(RadarLand.TILE_KM)
            minOf(e, RadarLand.TILE_KM - e) < 25 && minOf(n, RadarLand.TILE_KM - n) < 60
        }
        assertTrue("${edge.size}", edge.size > 20)
        edge.take(40).forEach { t ->
            val made = ground(t)
            val bounds = made.waters.getBounds()
            assertTrue(t.name.said(false), listOf(bounds.left, bounds.top, bounds.right, bounds.bottom).all { abs(it) <= RadarGround.HALF_KM + 0.01 })
            // The heights go on across the edge: a step no more than the country's own and what two compressed pictures differ by (30 m).
            val e = t.east.mod(RadarLand.TILE_KM).let { if (it < 200) -it else RadarLand.TILE_KM - it }
            var across = 0.0
            var beside = 0.0
            for (y in -70..70 step 2) {
                across += abs(made.heightM(e + 0.5, y.toDouble()) - made.heightM(e - 0.5, y.toDouble()))
                beside += abs(made.heightM(e + 3.5, y.toDouble()) - made.heightM(e + 2.5, y.toDouble())) + abs(made.heightM(e - 2.5, y.toDouble()) - made.heightM(e - 3.5, y.toDouble()))
            }
            assertTrue("${t.name.said(false)}: $across, $beside", across <= beside + 71 * 30)
        }
    }

    /**
     * Where OPERA's plane leans the land stands up straight: a town is where a compass would send you. Distances and sides worked out from the
     * coordinates of the two, on the sphere.
     */
    @Test
    fun `the true north is up, in Lisbon and in Reykjavik`() {
        data class Way(val from: String, val turn: Double, val to: String, val east: Double, val north: Double)
        listOf(
            Way("Lisbon", 13.292, "Santarém", 39.3, 57.0), Way("Lisbon", 13.292, "Setúbal", 21.5, -21.5),
            Way("Reykjavik", 28.163, "Akranes", -6.5, 19.5), Way("Reykjavik", 28.163, "Selfoss", 45.5, -23.5)
        ).forEach { (from, turn, to, east, north) ->
            val place = town(from)
            val made = RadarGround.of(
                context, checkNotNull(at(place.east, place.north)), place.east, place.north, RadarMosaic.EUROPE, RadarTurn(turn)
            )
            val seen = made.towns.first { it.name.said(false) == to }
            assertEquals("$from, $to", east, seen.east - made.east, 3.0)
            assertEquals("$from, $to", north, seen.north - made.north, 3.0)
            // And what is under the name is what the pictures have there: dry land, or the water's edge.
            assertTrue("$to: ${made.offshoreKm(seen.east - made.east, made.north - seen.north)}", made.offshoreKm(seen.east - made.east, made.north - seen.north) < 2.0)
            val tile = made.paint(LightMapColors).land
            assertTrue(tile.x <= -RadarGround.HALF_KM && tile.x + tile.bitmap.width * tile.kmPerPixel >= RadarGround.HALF_KM)
        }
        // West of Lisbon there is the ocean, and it is straight west.
        val lisbon = town("Lisbon")
        val made = RadarGround.of(context, checkNotNull(at(lisbon.east, lisbon.north)), lisbon.east, lisbon.north, RadarMosaic.EUROPE, RadarTurn(13.292))
        assertEquals("Oceano Atlantico", made.seaAt(-60.0, 0.0)!!.said(true))
        assertTrue(made.offshoreKm(-60.0, 0.0) > 10)
    }

    /** The same two numbers are two places in the two planes: the land of one is never under the rain of the other. */
    @Test
    fun `a place of one plane is not the place of the other`() = runBlocking {
        val vienna = town("Vienna")
        fun area(mosaic: RadarMosaic) = RadarArea(
            Instant.EPOCH, 51, FloatArray(51 * 51), vienna.east, vienna.north, vienna.east - 25, vienna.north + 25, mosaic = mosaic
        )
        assertFalse(area(RadarMosaic.EUROPE).isOfPlace(area(RadarMosaic.ITALY)))
        assertFalse(area(RadarMosaic.EUROPE) == area(RadarMosaic.ITALY))
        val made = checkNotNull(RadarGround.around(context, area(RadarMosaic.EUROPE)))
        assertTrue(made.isOf(area(RadarMosaic.EUROPE)) && !made.isOf(area(RadarMosaic.ITALY)))
        assertTrue(made.towns.any { it.name.said(true) == "Vienna" })
        // And Italy's is read again after it.
        assertNotNull(RadarLand.load(context)?.towns?.firstOrNull { it.name.said(true) == "Roma" })
    }
}
