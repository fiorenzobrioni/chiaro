package com.callbackdev.chiaro.domain

import java.time.Instant
import kotlin.math.hypot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** An image of two-kilometre squares in a plane that leans (31 dic 2026): distances and sides are the world's, not the file's. */
class RadarAreaEuropeTest {

    private val side = 101
    private val middle = side / 2

    /** The place in the middle of its square; [rain] by the squares away from it, east and north in the plane. */
    private fun area(turn: Double = 0.0, reach: Int = 75, rain: (Int, Int) -> Float) = RadarArea(
        Instant.EPOCH, side, FloatArray(side * side) { rain(it % side - middle, middle - it / side) }, 1.0, -1.0, -middle * 2.0, middle * 2.0,
        mosaic = RadarMosaic.EUROPE, squareKm = 2, reachKm = reach, turn = RadarTurn(turn)
    )

    /** A patch of three by three around a square. */
    private fun patch(x: Int, y: Int, rate: Float = 3f) = { e: Int, n: Int -> if (e in x - 1..x + 1 && n in y - 1..y + 1) rate else 0f }

    @Test
    fun `a distance is in kilometres and not in squares`() {
        val around = RadarAround.of(area(rain = patch(20, 0)))
        // The nearest of the patch is nineteen squares away.
        assertEquals(38, around.nearestKm)
        assertEquals(90, around.bearing)
        // Past the distance it answers for, what the corners hold is not said.
        assertNull(RadarAround.of(area(rain = patch(45, 0))).nearestKm)
    }

    /** In Reykjavik the plane's north is 28 degrees off: a rain straight up in the file is not to the north. */
    @Test
    fun `a side is by the true north`() {
        assertEquals(0, RadarAround.of(area(rain = patch(0, 20))).bearing)
        assertEquals(360 - 28, RadarAround.of(area(turn = 28.0, rain = patch(0, 20))).bearing)
        assertEquals(13, RadarAround.of(area(turn = -13.0, rain = patch(0, 20))).bearing)
        val turn = RadarTurn(28.0)
        val (e, n) = turn.east(3.0, 5.0) to turn.north(3.0, 5.0)
        assertEquals(hypot(3.0, 5.0), hypot(e, n), 1e-9)
        assertEquals(3.0, turn.planeEast(e, n), 1e-9)
        assertEquals(5.0, turn.planeNorth(e, n), 1e-9)
        assertEquals(75 * (0.8829 + 0.4695), turn.cornerOf(75.0), 0.1)
    }

    /** Budapest's airport, 57 times in December: an echo on one square, and nothing falling. */
    @Test
    fun `a lone square is not a rain, by the place either`() {
        val lone = area { e, n -> if (e == 1 && n == 0) 8f else 0f }
        assertFalse(lone.rainsHere())
        assertNull(RadarAround.of(lone).nearestKm)
        assertTrue(area(rain = patch(1, 0)).rainsHere())
        // What the file says stays what it says: the sight is the measured rule's, whatever is made of it.
        assertEquals(8.0, lone.sight()!!.nearMmPerHour, 0.0)
        // In Italy, where a square is one kilometre, every one of the five by five still counts.
        val italy = RadarArea(Instant.EPOCH, 51, FloatArray(51 * 51) { if (it == 25 * 51 + 26) 8f else 0f }, 0.5, -0.5, -25.0, 25.0)
        assertTrue(italy.rainsHere())
    }

    @Test
    fun `at the place is six kilometres by six, and out of it is out`() {
        assertEquals(3.0, area { e, n -> if (e == 1 && n == 1) 3f else 0f }.sight()!!.nearMmPerHour, 0.0)
        assertEquals(0.0, area { e, n -> if (e == 2 && n == 0) 3f else 0f }.sight()!!.nearMmPerHour, 0.0)
        assertNull(area { e, n -> if (e in -1..1 && n in -1..1) Float.NaN else 0f }.sight())
        assertEquals(RadarMosaic.EUROPE, area { _, _ -> 0f }.sight()!!.mosaic)
    }

    @Test
    fun `the same numbers in the two planes are two places`() {
        val europe = area { _, _ -> 0f }
        val italy = RadarArea(Instant.EPOCH, side, FloatArray(side * side), 1.0, -1.0, -middle * 2.0, middle * 2.0)
        assertFalse(europe.isOfPlace(italy))
        assertFalse(europe == italy)
    }
}
