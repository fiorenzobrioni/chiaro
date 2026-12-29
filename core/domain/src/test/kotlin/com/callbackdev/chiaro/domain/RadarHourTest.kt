package com.callbackdev.chiaro.domain

import com.callbackdev.chiaro.domain.RadarHour.Frame
import java.time.Duration
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The radar's last hour (27 dic 2026): its images in order, its holes, and where a finger may stop. */
class RadarHourTest {

    private val last: Instant = Instant.parse("2026-12-27T16:50:00Z")

    private fun area(at: Instant, east: Double = 0.5, rain: Float = 0f) =
        RadarArea(at, 5, FloatArray(25) { rain }, east, -0.5, -2.0, 2.0)

    /** The hour with the images of [minutesAgo] in hand and the others gone. */
    private fun hour(vararg minutesAgo: Int): RadarHour = RadarHour.endingOn(area(last)).let { asked ->
        asked.frames.filterIsInstance<Frame.Waiting>().fold(asked) { known, frame ->
            val ago = Duration.between(frame.at, last).toMinutes().toInt()
            known.with(if (ago in minutesAgo) Frame.Seen(area(frame.at)) else Frame.Missing(frame.at))
        }
    }

    @Test
    fun `thirteen images, one every five minutes, and the last is the one in hand`() {
        val asked = RadarHour.endingOn(area(last))
        assertEquals(
            listOf("15:50", "15:55", "16:00", "16:05", "16:10", "16:15", "16:20", "16:25", "16:30", "16:35", "16:40", "16:45", "16:50"),
            asked.frames.map { it.at.toString().substring(11, 16) }
        )
        assertFalse(asked.settled)
        assertFalse(asked.moves)
        assertEquals(12, asked.from(0))
        assertEquals(last, asked.last.at)
    }

    @Test
    fun `it moves with seven images, and not before every one of them is known`() {
        assertTrue(hour(5, 10, 15, 20, 25, 60).moves)
        assertFalse(hour(5, 10, 15, 20, 25).moves)
        assertTrue(hour(5, 10, 15, 20, 25).settled)
        assertEquals(6, hour(5, 10, 15, 20, 25, 60).missing)
        val almost = RadarHour.endingOn(area(last)).let { asked -> asked.frames.drop(1).dropLast(1).fold(asked) { h, f -> h.with(Frame.Seen(area(f.at))) } }
        assertFalse(almost.moves)
    }

    /** An image that did not arrive is passed over, never shown under its own hour with another's rain. */
    @Test
    fun `a hole is jumped, and a finger over it goes to an image`() {
        // Images 2, 4, 11 and the last.
        val holed = hour(5, 40, 50)
        assertEquals(2, holed.from(0))
        assertEquals(11, holed.from(5))
        assertNull(holed.from(13))
        assertNull(holed.areaAt(3))
        assertEquals(2, holed.nearest(0))
        assertEquals(4, holed.nearest(7))
        assertEquals(11, holed.nearest(8))
        // A step of a screen reader goes on to the next one, and stops at the ends.
        assertEquals(11, holed.beside(4, forward = true))
        assertEquals(4, holed.beside(11, forward = false))
        assertEquals(2, holed.beside(2, forward = false))
        assertEquals(12, holed.beside(12, forward = true))
    }

    @Test
    fun `asked again, it asks for the holes alone`() {
        val again = hour(5, 10).again()
        assertEquals(10, again.frames.count { it is Frame.Waiting })
        assertEquals(last - Duration.ofMinutes(5), again.areaAt(11)!!.at)
    }

    /** The page left open: five minutes on, the hour ends on the new image and the oldest leaves. */
    @Test
    fun `it goes on with the next image, and a step lost is a hole`() {
        val whole = hour(*IntArray(12) { (it + 1) * 5 })
        val next = whole.next(area(last + RadarHour.STEP))!!
        assertEquals(last + RadarHour.STEP, next.last.at)
        assertEquals(last - Duration.ofMinutes(55), next.frames.first().at)
        assertTrue(next.moves)
        assertNull(whole.next(area(last + Duration.ofMinutes(3))))
        assertNull(whole.next(area(last + Duration.ofMinutes(8))))
        assertNull(whole.next(area(last)))
        assertNull(whole.next(area(last + RadarHour.STEP, east = 9.5)))
        assertNull(RadarHour.endingOn(area(last)).next(area(last + RadarHour.STEP)))
        val late = whole.next(area(last + Duration.ofMinutes(10)))!!
        assertEquals(last - Duration.ofMinutes(50), late.frames.first().at)
        assertEquals(Frame.Missing(last + Duration.ofMinutes(5)), late.frames[11])
        assertEquals(1, late.missing)
        // Seven images of it are the least that moves.
        assertEquals(7, whole.next(area(last + Duration.ofMinutes(35)))!!.frames.count { it is Frame.Seen })
        assertNull(whole.next(area(last + Duration.ofMinutes(40))))
    }

    /** Where the radar does not see the place, no rain is not a dry place. */
    @Test
    fun `a place out of its sight is said apart`() {
        assertTrue(area(last).seesPlace)
        assertFalse(area(last).hasBlind)
        assertFalse(area(last, rain = Float.NaN).seesPlace)
        assertTrue(area(last, rain = Float.NaN).hasBlind)
        assertFalse(area(last, rain = Float.NaN).rainsHere())
    }
}
