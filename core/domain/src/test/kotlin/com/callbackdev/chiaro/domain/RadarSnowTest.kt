package com.callbackdev.chiaro.domain

import com.callbackdev.chiaro.domain.sample.sampleWeatherReport
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** «Rain or snow» around a place (29 dic 2026): the measured rule, and what it reads. */
class RadarSnowTest {

    private val line = SnowLine(1_200, estimated = false)

    @Test
    fun `cold air at the place is enough, as it was before`() {
        assertTrue(RadarSnow.maybe(3.0, null, null))
        assertFalse(RadarSnow.maybe(3.1, null, null))
        assertTrue(RadarSnow.maybe(-2.0, 0.0, line))
    }

    /** Six degrees at Cavenago and snow on the hills before the Alps: the title said «rain». */
    @Test
    fun `in mild air it is the ground under the rain, from three hundred metres under the line`() {
        assertTrue(RadarSnow.maybe(6.0, 1_500.0, line))
        assertTrue(RadarSnow.maybe(6.0, 900.0, line))
        assertFalse(RadarSnow.maybe(6.0, 899.0, line))
        // Without the one or the other the place's air is all there is to go by.
        assertFalse(RadarSnow.maybe(6.0, null, line))
        assertFalse(RadarSnow.maybe(6.0, 2_500.0, null))
    }

    /** 151 squares with the place in the middle, ground that rises to the north a hundred metres a kilometre. */
    private fun height(rain: (Int, Int) -> Float) = RadarSnow.highestRain(
        RadarArea(Instant.EPOCH, 151, FloatArray(151 * 151) { rain(it % 151 - 75, 75 - it / 151) }, 0.5, -0.5, -75.0, 75.0)
    ) { _, north -> (north + 0.5) * 100 }

    @Test
    fun `the ground is read where the rain is, and not on the highest around`() {
        assertEquals(500.0, height { e, n -> if (e in 0..4 && n in 3..5) 2f else 0f }!!, 1e-6)
        assertNull(height { _, _ -> 0f })
        // A lone square on a peak is no rain, here as on the map; what the radar does not see is none either.
        assertEquals(500.0, height { e, n -> if (e in 0..4 && n in 3..5 || e == 20 && n == 60) 2f else if (n > 65) Float.NaN else 0f }!!, 1e-6)
        // The image is a square and speaks of a circle: its corners are farther than it says.
        assertNull(height { e, n -> if (e > 60 && n > 60) 2f else 0f })
    }

    @Test
    fun `the line is the nearest hour's, and an hour too far has none`() {
        val sample = sampleWeatherReport().hourly.first()
        val at = Instant.parse("2026-12-29T12:00:00Z")
        val hours = listOf(900.0, 1_400.0).mapIndexed { i, metres -> sample.copy(at = at.plusSeconds(3_600L * i), snowfallHeightM = metres) }
        assertEquals(900, RadarSnow.lineAt(hours, at.plusSeconds(1_700))!!.metres)
        assertEquals(1_400, RadarSnow.lineAt(hours, at.plusSeconds(1_900))!!.metres)
        assertNull(RadarSnow.lineAt(hours, at.plusSeconds(4 * 3_600)))
        assertNull(RadarSnow.lineAt(emptyList(), at))
    }
}
