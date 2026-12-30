package com.callbackdev.chiaro.domain

import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Test

/** How hard the radar's rain falls (29 dic 2026): the four bands, and which of them names an image. */
class RadarBandTest {

    @Test
    fun `a band begins at its own number`() {
        assertEquals(
            listOf(RadarBand.VERY_LIGHT, RadarBand.VERY_LIGHT, RadarBand.LIGHT, RadarBand.LIGHT, RadarBand.MODERATE, RadarBand.MODERATE, RadarBand.HEAVY, RadarBand.HEAVY, RadarBand.VERY_HEAVY),
            listOf(0.1, 0.49, 0.5, 2.49, 2.5, 7.59, 7.6, 29.9, 30.0).map(RadarBand::of)
        )
        assertEquals(listOf(0.1, 0.5, 2.5, 7.6, 30.0), RadarBand.entries.map { it.fromMmPerHour })
    }

    /** An image of a thousand wet squares, [hard] of them at [mm]. */
    private fun peak(mm: Float, hard: Int): RadarBand {
        val rain = FloatArray(151 * 151)
        for (i in 0 until 1_000) rain[(60 + i / 40) * 151 + 55 + i % 40] = if (i < hard) mm else 1f
        return RadarAround.of(RadarArea(Instant.EPOCH, 151, rain, 0.5, -0.5, -75.0, 75.0)).peak
    }

    @Test
    fun `a band names the rain where it is a part of it, and a cloudburst by half as much`() {
        assertEquals(RadarBand.LIGHT, peak(5f, 99))
        assertEquals(RadarBand.MODERATE, peak(5f, 100))
        assertEquals(RadarBand.LIGHT, peak(12f, 19))
        assertEquals(RadarBand.HEAVY, peak(12f, 20))
        assertEquals(RadarBand.LIGHT, peak(45f, 9))
        assertEquals(RadarBand.VERY_HEAVY, peak(45f, 10))
    }
}
