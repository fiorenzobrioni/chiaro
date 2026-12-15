package com.callbackdev.chiaro.widget

import java.time.Duration
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * When a card's sentence stops being true (13 dic 2026): the quarters ahead read on the same
 * cache, the first one that reads otherwise narrowed to its minute ([WidgetData.firstChange]).
 */
class WidgetSentenceChangeTest {

    private val now: Instant = Instant.parse("2026-12-13T13:10:00Z")

    private fun change(at: Duration, horizon: Duration = WidgetData.SentenceHorizon) =
        WidgetData.firstChange(now, horizon, WidgetData.SentenceStep) { t ->
            if (t.isBefore(now.plus(at))) "Pioggia fino alle 15:00 circa" else "Prossima pioggia domani"
        }

    @Test
    fun `the change is found inside its quarter, to the minute`() {
        val found = change(Duration.ofMinutes(50))!!
        val late = Duration.between(now.plus(Duration.ofMinutes(50)), found)
        assertTrue("found $late after the change", !late.isNegative && late <= Duration.ofMinutes(1))
    }

    @Test
    fun `a change on a quarter is found on it`() {
        val found = change(Duration.ofMinutes(45))!!
        val late = Duration.between(now.plus(Duration.ofMinutes(45)), found)
        assertTrue("found $late after the change", !late.isNegative && late <= Duration.ofMinutes(1))
    }

    @Test
    fun `a sentence that holds through the horizon has no change inside it`() {
        assertNull(change(Duration.ofHours(4)))
        assertNull(WidgetData.firstChange(now, WidgetData.SentenceHorizon, WidgetData.SentenceStep) { "Sereno" })
    }

    /** 14 dic 2026: the earliest place decides, and with no change the chain goes on at the
     * horizon's end, where until then it stopped and waited for a sync that may not come. */
    @Test
    fun `the next look is the earliest change, else the horizon's end, and nothing with no place`() {
        val soon = now.plus(Duration.ofMinutes(40))
        val later = now.plus(Duration.ofMinutes(95))
        assertEquals(soon, WidgetData.nextLook(now, listOf(later, null, soon)))
        assertEquals(now.plus(WidgetData.SentenceHorizon), WidgetData.nextLook(now, listOf(null, null)))
        assertNull(WidgetData.nextLook(now, emptyList()))
    }

    @Test
    fun `the horizon outlasts the longest sync`() {
        // The shared job repaints every card at two hours at most: past that a sync has landed.
        assertTrue(WidgetData.SentenceHorizon > Duration.ofHours(2))
        assertEquals(Duration.ofMinutes(15), WidgetData.SentenceStep)
    }
}
