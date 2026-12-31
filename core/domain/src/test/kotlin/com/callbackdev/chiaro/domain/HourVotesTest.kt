package com.callbackdev.chiaro.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Every hour by the models' votes, in Italy (31 dic 2026, `docs/STATES.md` §3, rule 3b). */
class HourVotesTest {

    private fun majority(own: Boolean?, vararg mm: Double) = HourVotes.of(own, mm.toList())?.majority

    @Test
    fun `more than half make a rain, and half does not`() {
        assertEquals(true, majority(false, 0.1, 0.2, 0.4, 0.1, 0.0))
        assertEquals(false, majority(false, 0.1, 0.2, 0.4, 0.0, 0.0))
        assertEquals(true, majority(true, 0.1, 0.2, 0.4, 0.0, 0.0))
        assertEquals("a trace is no vote", false, majority(false, 0.09, 0.09, 0.4))
        assertEquals("an own model with no amount does not vote", true, majority(null, 0.1, 0.1, 0.0))
    }

    @Test
    fun `too few answers say nothing`() {
        assertNull(majority(true))
        assertNull(majority(true, 0.0))
        assertEquals(false, majority(true, 0.0, 0.0))
    }

    /** Past a day: the own model, ICON-2I and IFS (the six rows the committente was shown). */
    @Test
    fun `from afar it is two of three, and the chance keeps its floor`() {
        assertNull("two of three", HourVotes.farAgreed(true, listOf(0.5, 0.0), 50))
        assertEquals("both others have it: the smaller", 0.4, HourVotes.farMissed(listOf(1.2, 0.4), 45)!!, 0.0)
        assertNull("one of three, not the own one", HourVotes.farMissed(listOf(1.2, 0.0), 45))
        assertEquals("the own one alone", false, HourVotes.farAgreed(true, listOf(0.0, 0.0), 40))
        assertNull("alone, and likely", HourVotes.farAgreed(true, listOf(0.0, 0.0), 70))
        assertNull("the ensemble does not back it", HourVotes.farMissed(listOf(1.2, 0.4), 10))
        assertNull("nobody answered", HourVotes.farAgreed(true, null, 40))
        assertNull(HourVotes.farMissed(null, 45))
        assertNull("a dry own model has nothing to lose", HourVotes.farAgreed(false, listOf(0.0, 0.0), 40))
    }

    @Test
    fun `the amount is one model's, the middle of those that have rain`() {
        assertEquals(0.4, HourVotes.amountOf(listOf(3.0, 0.0, 0.4, 0.1))!!, 0.0)
        assertEquals("the lower of two", 0.4, HourVotes.amountOf(listOf(3.0, 0.4))!!, 0.0)
        assertNull(HourVotes.amountOf(listOf(0.0, 0.05)))
    }

    private fun state(agreed: Boolean?, chance: Int?, mm: Double = 1.0, snow: Double = 0.0, cape: Double = 0.0, code: Int = 3) =
        WeatherStateEngine.state(
            WeatherStateEngine.Hour(
                providerCode = code, precipitationMm = mm, snowfallCm = snow, chancePct = chance, temperatureC = 5.0,
                cloudCoverPct = 100, capeJkg = cape, agreed = agreed
            )
        )

    @Test
    fun `with the majority an hour rains at any chance, without it is possible`() {
        assertEquals(WmoCode.RAIN_SLIGHT.code, state(agreed = true, chance = 5))
        assertEquals(WmoCode.RAIN_POSSIBLE.code, state(agreed = false, chance = 90))
        assertEquals("under the floor it is the sky, as before", WmoCode.OVERCAST.code, state(agreed = false, chance = 19))
        assertEquals("nobody was asked", WmoCode.RAIN_SLIGHT.code, state(agreed = null, chance = 20))
        assertEquals(WmoCode.OVERCAST.code, state(agreed = null, chance = 5))
        assertEquals(WmoCode.SNOW_POSSIBLE.code, state(agreed = false, chance = 40, mm = 0.5, snow = 0.35))
        assertEquals(WmoCode.SHOWERS_POSSIBLE.code, state(agreed = false, chance = 90, mm = 4.0, cape = 300.0))
        assertEquals("a light shower keeps its own rule", WmoCode.SHOWERS_POSSIBLE.code, state(agreed = true, chance = 40, cape = 300.0))
    }

    @Test
    fun `a danger is never taken away`() {
        assertEquals(WmoCode.RAIN_HEAVY.code, state(agreed = false, chance = 40, mm = 8.0))
        assertEquals(WmoCode.SNOW_HEAVY.code, state(agreed = false, chance = 10, mm = 2.0, snow = 1.4))
        assertEquals(WmoCode.THUNDERSTORM.code, state(agreed = false, chance = 10, code = 95))
        assertEquals(WmoCode.FREEZING_RAIN_LIGHT.code, state(agreed = false, chance = 10, code = 66))
    }

    @Test
    fun `a possible rain is not one of its hour and is one of its day`() {
        listOf(WmoCode.RAIN_POSSIBLE to WmoCode.RAIN_SLIGHT, WmoCode.SNOW_POSSIBLE to WmoCode.SNOW_SLIGHT).forEach { (hour, day) ->
            assertFalse(hour.isPrecipitation)
            assertTrue(hour.likely)
            assertEquals(day, hour.ofDay)
            assertTrue(WmoCode.fallsInDay(hour.code))
        }
    }
}
