package com.callbackdev.chiaro.ui.today

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.domain.RadarArea
import com.callbackdev.chiaro.domain.RadarPlane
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

    private fun at(east: Double, north: Double) = runBlocking { RadarLand.load(context, RadarPlane.EUROPE, east, north) }

    private fun ground(town: RadarLand.Town) =
        RadarGround.of(context, checkNotNull(at(town.east, town.north)), town.east, town.north, RadarPlane.EUROPE)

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

    /** The same two numbers are two places in the two planes: the land of one is never under the rain of the other. */
    @Test
    fun `a place of one plane is not the place of the other`() = runBlocking {
        val vienna = town("Vienna")
        fun area(plane: RadarPlane) = RadarArea(
            Instant.EPOCH, 51, FloatArray(51 * 51), vienna.east, vienna.north, vienna.east - 25, vienna.north + 25, plane = plane
        )
        assertFalse(area(RadarPlane.EUROPE).isOfPlace(area(RadarPlane.ITALY)))
        assertFalse(area(RadarPlane.EUROPE) == area(RadarPlane.ITALY))
        val made = checkNotNull(RadarGround.around(context, area(RadarPlane.EUROPE)))
        assertTrue(made.isOf(area(RadarPlane.EUROPE)) && !made.isOf(area(RadarPlane.ITALY)))
        assertTrue(made.towns.any { it.name.said(true) == "Vienna" })
        // And Italy's is read again after it.
        assertNotNull(RadarLand.load(context)?.towns?.firstOrNull { it.name.said(true) == "Roma" })
    }
}
