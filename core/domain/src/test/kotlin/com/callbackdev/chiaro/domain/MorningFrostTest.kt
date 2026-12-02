package com.callbackdev.chiaro.domain

import com.callbackdev.chiaro.domain.model.HourlyForecast
import com.callbackdev.chiaro.domain.model.WeatherCondition
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The morning's frost (Fase 19.2, 1 dic 2026): some hour of the night, from 18:00 the evening
 * before to 10:00, in which the air less 6 °C of clear, calm sky (a wind of 12 km/h or less) is
 * at 0 °C or less. The rule as `tools/analyze_frost.py --rule 6,12` scored it.
 */
class MorningFrostTest {

    private val zone = ZoneId.of("Europe/Rome")
    private val morning = LocalDate.parse("2026-12-02")
    private val evening = morning.minusDays(1).atTime(18, 0)

    private fun hour(time: LocalDateTime, temp: Double, cloud: Int = 0, wind: Double? = 4.0) = HourlyForecast(
        time = time,
        at = time.atZone(zone).toInstant(),
        tempC = temp,
        condition = WeatherCondition(WmoCode.CLEAR.code),
        precipChancePct = 0,
        cloudCoverPct = cloud,
        windKph = wind
    )

    /** The night's sixteen hours at [temp], clear and calm, with [edit] applied to the hours
     * it names by their offset from 18:00. */
    private fun night(temp: Double = 8.0, vararg edit: Pair<Int, HourlyForecast.() -> HourlyForecast>): List<HourlyForecast> {
        val edits = edit.toMap()
        return List(16) { h ->
            val row = hour(evening.plusHours(h.toLong()), temp)
            edits[h]?.invoke(row) ?: row
        }
    }

    @Test
    fun `a clear calm night freezes the ground under an air at plus three`() {
        val frost = MorningFrost.night(night(8.0, 11 to { copy(tempC = 3.0) }), morning)!!
        assertEquals(evening.plusHours(11), frost.from)
        assertEquals(3.0, frost.lowC, 0.0)
        assertFalse(frost.airFreezes)
    }

    @Test
    fun `the drop is six degrees of clear sky`() {
        assertTrue(MorningFrost.freezes(hour(evening, 6.0)))
        assertFalse(MorningFrost.freezes(hour(evening, 6.1)))
    }

    @Test
    fun `cloud takes the drop away in its share`() {
        // Half the sky: three degrees.
        assertTrue(MorningFrost.freezes(hour(evening, 3.0, cloud = 50)))
        assertFalse(MorningFrost.freezes(hour(evening, 3.1, cloud = 50)))
        // Overcast: the air alone.
        assertFalse(MorningFrost.freezes(hour(evening, 0.1, cloud = 100)))
        assertTrue(MorningFrost.freezes(hour(evening, 0.0, cloud = 100)))
    }

    @Test
    fun `the calm is the fog's twelve kilometres an hour`() {
        assertTrue(MorningFrost.freezes(hour(evening, 3.0, wind = 12.0)))
        assertFalse(MorningFrost.freezes(hour(evening, 3.0, wind = 12.1)))
        assertEquals(WeatherStateEngine.FOG_CALM_KPH, MorningFrost.CALM_KPH, 0.0)
    }

    @Test
    fun `a wind nobody forecast is no calm`() {
        assertFalse(MorningFrost.freezes(hour(evening, 3.0, wind = null)))
        assertTrue(MorningFrost.freezes(hour(evening, 0.0, wind = null)))
    }

    @Test
    fun `a freezing air is a frosty night at any sky and in any wind`() {
        val rows = night(4.0, 12 to { copy(tempC = -1.5) }).map { it.copy(cloudCoverPct = 100, windKph = 30.0) }
        val frost = MorningFrost.night(rows, morning)!!
        assertTrue(frost.airFreezes)
        assertEquals(-1.5, frost.lowC, 0.0)
        assertEquals(evening.plusHours(12), frost.from)
    }

    @Test
    fun `a mild night says nothing`() {
        assertNull(MorningFrost.night(night(8.0), morning))
    }

    @Test
    fun `the night runs from six in the evening to ten in the morning`() {
        val frosty = { t: LocalDateTime -> listOf(hour(t, -2.0)) }
        assertNull(MorningFrost.night(frosty(evening.minusHours(1)), morning))
        assertEquals(evening, MorningFrost.night(frosty(evening), morning)!!.from)
        val nine = morning.atTime(9, 0)
        assertEquals(nine, MorningFrost.night(frosty(nine), morning)!!.from)
        assertNull(MorningFrost.night(frosty(morning.atTime(10, 0)), morning))
    }

    @Test
    fun `the peak is the hour the rule finds coldest, and its air is the night's arithmetic`() {
        val rows = night(
            9.0,
            9 to { copy(tempC = 4.5, cloudCoverPct = 20) }, // 4.5 - 4.8 < 0: the first
            11 to { copy(tempC = 2.0, cloudCoverPct = 0) }, // 2 - 6 = -4: the peak
            13 to { copy(tempC = 1.0, cloudCoverPct = 100) } // 1: the coldest air, under cloud
        )
        val frost = MorningFrost.night(rows, morning)!!
        assertEquals(evening.plusHours(9), frost.from)
        assertEquals(evening.plusHours(11), frost.peak.time)
        assertEquals(1.0, frost.lowC, 0.0)
    }

    @Test
    fun `the morning is today until ten, then tomorrow`() {
        val day = LocalDate.parse("2026-12-01")
        assertEquals(day, MorningFrost.nextMorning(day.atTime(0, 30)))
        assertEquals(day, MorningFrost.nextMorning(day.atTime(9, 59)))
        assertEquals(day.plusDays(1), MorningFrost.nextMorning(day.atTime(10, 0)))
        assertEquals(day.plusDays(1), MorningFrost.nextMorning(day.atTime(23, 0)))
    }

    @Test
    fun `ahead reads only the hours not over yet`() {
        // Frost at 05:00 only: at 07:00 it has happened or not, and is not news.
        val rows = night(8.0, 11 to { copy(tempC = 2.0) })
        assertEquals(evening.plusHours(11), MorningFrost.ahead(rows, evening.minusHours(3))!!.from)
        assertEquals(evening.plusHours(11), MorningFrost.ahead(rows, morning.atTime(5, 40))!!.from)
        assertNull(MorningFrost.ahead(rows, morning.atTime(7, 0)))
    }

    @Test
    fun `by day the glass is white only in a freezing air`() {
        val afternoon = morning.atTime(14, 0)
        assertFalse(MorningFrost.isNight(afternoon))
        assertFalse(MorningFrost.frosty(hour(afternoon, 3.0)))
        assertTrue(MorningFrost.frosty(hour(afternoon, 0.0)))
        assertTrue(MorningFrost.isNight(evening))
        assertTrue(MorningFrost.frosty(hour(evening, 3.0)))
        assertTrue(MorningFrost.isNight(morning.atTime(9, 59)))
        assertFalse(MorningFrost.isNight(morning.atTime(10, 0)))
    }

    @Test
    fun `after ten the next night is read`() {
        val tomorrow = morning.plusDays(1)
        val rows = night(8.0) + List(16) { h -> hour(morning.atTime(18, 0).plusHours(h.toLong()), 1.0) }
        val frost = MorningFrost.ahead(rows, morning.atTime(11, 0))!!
        assertEquals(tomorrow, frost.morning)
        assertEquals(morning.atTime(18, 0), frost.from)
    }
}
