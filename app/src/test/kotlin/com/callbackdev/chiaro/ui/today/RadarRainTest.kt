package com.callbackdev.chiaro.ui.today

import com.callbackdev.chiaro.domain.RadarArea
import com.callbackdev.chiaro.domain.RadarBand
import com.callbackdev.chiaro.domain.RadarMosaic
import com.callbackdev.chiaro.domain.RadarTurn
import java.time.Instant
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The rain as shapes (29 dic 2026): what a line says of a square is what the radar said of it. */
class RadarRainTest {

    /** [size] squares a side with the place in the middle of the middle one, and [rain] by kilometres east and north of it. */
    private fun area(size: Int = 51, rain: (Int, Int) -> Float): RadarArea {
        val reach = size / 2
        return RadarArea(
            Instant.EPOCH, size, FloatArray(size * size) { rain(it % size - reach, reach - it / size) }, 0.5, -0.5, -reach.toDouble(), reach.toDouble()
        )
    }

    /** Within the rings by the even and odd rule, the one they are filled with. */
    private fun List<FloatArray>.hold(x: Float, y: Float): Boolean = sumOf { ring ->
        var crossed = 0
        var j = ring.size / 2 - 1
        for (i in 0 until ring.size / 2) {
            val (ax, ay) = ring[2 * i] to ring[2 * i + 1]
            val (bx, by) = ring[2 * j] to ring[2 * j + 1]
            if ((ay > y) != (by > y) && x < (bx - ax) * (y - ay) / (by - ay) + ax) crossed++
            j = i
        }
        crossed
    } % 2 == 1

    /** Rain at random, every kind of neighbour included: each square's centre is in the bands its own value reaches, and in no other. */
    @Test
    fun `every square stands in its own band`() {
        repeat(3) { seed ->
            val random = Random(seed)
            val rain = FloatArray(51 * 51) { if (random.nextInt(3) == 0) 0f else random.nextFloat() * random.nextFloat() * 60f }
            val image = area { e, n -> rain[(25 - n) * 51 + e + 25] }
            val rings = rainRings(image)
            for (e in -24..24) for (n in -24..24) {
                val row = 25 - n
                val fell = rain[row * 51 + e + 25]
                val mm = if (fell < 0.1f || image.isRain(row, e + 25)) fell else if (image.isFaint(row, e + 25)) minOf(fell, 0.49f) else 0f
                RadarBand.entries.forEach { band ->
                    if (abs(mm - band.fromMmPerHour) > 0.02) {
                        // A hair off the centre, where no line's own point can be.
                        assertEquals("$seed $e $n $mm $band", mm >= band.fromMmPerHour, rings[band.ordinal].hold(e + 0.0007f, -n + 0.0004f))
                    }
                }
            }
        }
    }

    /** Europe's image (31 dic 2026): a square is two kilometres, and the plane leans. The shape is where the true north would have it. */
    @Test
    fun `a rain of two-kilometre squares is as wide as it is, and turned upright`() {
        // Seven by seven squares, twenty of them up in the file: forty kilometres to its north.
        fun europe(turn: Double) = RadarArea(
            Instant.EPOCH, 101, FloatArray(101 * 101) { if (it % 101 - 50 in -3..3 && 50 - it / 101 in 17..23) 5f else 0f }, 1.0, -1.0, -100.0, 100.0,
            mosaic = RadarMosaic.EUROPE, squareKm = 2, reachKm = 75, turn = RadarTurn(turn)
        )
        val straight = rainRings(europe(0.0))[RadarBand.LIGHT.ordinal]
        assertTrue(straight.hold(0.1f, -40.1f) && straight.hold(6.4f, -40.1f))
        assertFalse(straight.hold(8.1f, -40.1f) || straight.hold(0.1f, -31.5f))
        // Its north is 28 degrees to the right of ours: what is up in it is to our left.
        val turned = rainRings(europe(28.0))[RadarBand.LIGHT.ordinal]
        assertTrue(turned.hold(-40f * 0.4695f, -40f * 0.8829f))
        assertFalse(turned.hold(0.1f, -40.1f))
    }

    /** 30 dic 2026: a lone square over the hero's bar is no rain, and within a drizzle it is as faint as that. */
    @Test
    fun `a lone square within the faintest is drawn as faint, and alone it is not drawn`() {
        val within = rainRings(area { e, n -> if (e == 10 && n == 0) 5f else if (e in 7..13 && n in -3..3) 0.2f else 0f })
        assertTrue(within[RadarBand.VERY_LIGHT.ordinal].hold(10.1f, 0.1f))
        assertTrue(within.drop(1).all { it.isEmpty() })
        assertTrue(rainRings(area { e, n -> if (e == 10 && n == 0) 0.4f else 0f }).all { it.isEmpty() })
        assertTrue(rainRings(area { _, _ -> 0.09f }).all { it.isEmpty() })
    }

    @Test
    fun `a shower is round, and as wide as its squares`() {
        val shower = rainRings(area { e, n -> if (hypot(e.toFloat(), n.toFloat()) <= 6) 5f else 0f })
        val ring = shower[RadarBand.LIGHT.ordinal].single()
        val radii = (0 until ring.size / 2).map { hypot(ring[2 * it], ring[2 * it + 1]) }
        assertTrue("${radii.min()} ${radii.max()}", radii.min() > 5.5f && radii.max() < 7f)
        // No step of the squares: from a point to the next it never turns a corner of one.
        assertTrue((0 until ring.size / 2 - 1).all { hypot(ring[2 * it + 2] - ring[2 * it], ring[2 * it + 3] - ring[2 * it + 1]) < 0.36f })
        assertTrue(shower[RadarBand.HEAVY.ordinal].isEmpty())
    }

    @Test
    fun `a hole in the rain is dry, and two showers that touch at a corner are whole`() {
        val ring = rainRings(area { e, n -> if (abs(e) <= 8 && abs(n) <= 8 && !(abs(e) <= 3 && abs(n) <= 3)) 1f else 0f }).first()
        assertEquals(2, ring.size)
        assertFalse(ring.hold(0.1f, 0.1f))
        assertTrue(ring.hold(5.1f, 0.1f))
        val corner = rainRings(area { e, n -> if (e in 0..4 && n in 0..4 || e in -5..-1 && n in -5..-1) 2f else 0f }).first()
        assertTrue(corner.hold(2.1f, -2.1f) && corner.hold(-2.9f, 3.1f))
        assertFalse(corner.hold(2.1f, 3.1f) || corner.hold(-2.9f, -2.1f))
    }

    /** The image ends, the rain does not: no line is drawn along its edge, where the page would show a shore. */
    @Test
    fun `a rain cut by the image goes on past what is seen`() {
        val everywhere = rainRings(area(151) { _, _ -> 1f }).first().single()
        assertTrue((0 until everywhere.size / 2).all { maxOf(abs(everywhere[2 * it]), abs(everywhere[2 * it + 1])) > 77 })
        assertTrue(rainRings(area { _, _ -> 0f }).all { it.isEmpty() })
    }

    @Test
    fun `what the radar does not see is no rain`() {
        val blind = area { e, _ -> if (e < -10) Float.NaN else if (e < 0) 3f else 0f }
        val rings = rainRings(blind).first()
        assertTrue(rings.hold(-5f, 0.1f))
        assertFalse(rings.hold(-15f, 0.1f))
    }
}
