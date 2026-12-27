package com.callbackdev.chiaro.domain

import com.callbackdev.chiaro.domain.model.DailyForecast
import com.callbackdev.chiaro.domain.model.HourlyForecast
import com.callbackdev.chiaro.domain.model.WeatherCondition
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Test

/** Today's row as the rest of the day (23 nov 2026, [RestOfDay]), and the day's rules it reads by ([DayLabel]). */
class RestOfDayTest {

    private val zone = ZoneId.of("Europe/Paris")
    private val date = LocalDate.of(2026, 11, 23)

    /** Paris that morning, as the provider's day had it: 1.2 mm in the night, a rain label. */
    private val paris = DailyForecast(
        date = date, highC = 10.0, lowC = 5.0, condition = WeatherCondition(WmoCode.RAIN_SLIGHT.code),
        precipPct = 90, uvIndexMax = 1, precipMm = 1.2, precipHours = 4, snowCm = 0.0, gustMaxKph = 30.0, rainMm = 1.2
    )

    private fun hour(
        h: Int, code: Int, cloud: Int = 5, mm: Double? = 0.0, chance: Int? = 0, snow: Double? = 0.0,
        uv: Double? = null, gust: Double? = null, snowfallHeight: Double? = null
    ) = HourlyForecast(
        time = LocalDateTime.of(date, java.time.LocalTime.of(h, 0)),
        at = date.atTime(h, 0).atZone(zone).toInstant(),
        tempC = 8.0,
        condition = WeatherCondition(code),
        precipChancePct = chance,
        cloudCoverPct = cloud,
        precipMm = mm,
        snowCm = snow,
        uvIndex = uv,
        gustKph = gust,
        snowfallHeightM = snowfallHeight
    )

    private fun daylight(h: HourlyForecast) = h.time.hour in 8..16

    @Test
    fun `a night's rain does not label the rest of a sunny day`() {
        // From 09:00, the hours ahead: clear, a breeze, the sun at its winter low.
        val ahead = (9..23).map { hour(it, WmoCode.CLEAR.code, uv = if (it in 11..14) 1.4 else 0.0, gust = 12.0 + it) }
        val rest = RestOfDay.of(paris, ahead, ::daylight)
        assertEquals(WmoCode.CLEAR.code, rest.condition.wmoCode)
        assertEquals(0, rest.precipPct)
        assertEquals(0.0, rest.precipMm!!, 0.0)
        assertEquals(0.0, rest.rainMm!!, 0.0)
        assertNull("no hours of rain over a strip that draws none", rest.precipHours)
        assertNull(rest.snowLine)
        // What the amounts mean is read on the hours ahead (5 dic 2026, [DayAmounts]).
        assertEquals(com.callbackdev.chiaro.domain.model.FallHours(rain = 0, snow = 0), rest.fallHours)
        assertEquals(1, rest.uvIndexMax)
        assertEquals(35.0, rest.gustMaxKph!!, 0.0)
        // The bar keeps the whole day: «now» is drawn on its range.
        assertEquals(10.0, rest.highC, 0.0)
        assertEquals(5.0, rest.lowC, 0.0)
    }

    @Test
    fun `possible showers are a possibility of their hours and the showers of their day`() {
        // 6 dic 2026: three hours of light showers at 40%. Each hour is «Rovesci possibili»;
        // the day, which the model places them in far better than the hour, is «Rovesci».
        val ahead = (12..23).map { h ->
            if (h in 14..16) hour(h, WmoCode.SHOWERS_POSSIBLE.code, cloud = 70, mm = 0.4, chance = 40, snowfallHeight = 2900.0)
            else hour(h, WmoCode.PARTLY_CLOUDY.code, cloud = 60, chance = 10)
        }
        val rest = RestOfDay.of(paris, ahead, ::daylight)
        assertEquals(WmoCode.SHOWERS_SLIGHT.code, rest.condition.wmoCode)
        assertEquals(3, rest.precipHours)
        assertEquals(2900, rest.snowLine!!.metres)
        assertEquals(com.callbackdev.chiaro.domain.model.FallHours(rain = 3, snow = 0), rest.fallHours)
        assertEquals(AmountBacking.DAY, DayAmounts.rain(rest))
    }

    @Test
    fun `possible showers that do not earn the day leave its sky`() {
        // One hour of 0.3 mm: under 1 mm and three hours, the day keeps its sky, as a shower's would.
        val ahead = (12..23).map { h ->
            if (h == 15) hour(h, WmoCode.SHOWERS_POSSIBLE.code, cloud = 60, mm = 0.3, chance = 40)
            else hour(h, WmoCode.PARTLY_CLOUDY.code, cloud = 60, chance = 10)
        }
        val rest = RestOfDay.of(paris, ahead, ::daylight)
        assertEquals(WmoCode.PARTLY_CLOUDY.code, rest.condition.wmoCode)
        assertEquals(AmountBacking.HOURS, DayAmounts.rain(rest))
    }

    @Test
    fun `rain still ahead labels the rest of the day by the day's own rules`() {
        val ahead = (12..23).map { h ->
            if (h in 17..19) hour(h, WmoCode.RAIN_SLIGHT.code, cloud = 95, mm = 0.6, chance = 80, snowfallHeight = 1400.0 - h)
            else hour(h, WmoCode.OVERCAST.code, cloud = 95, chance = 30)
        }
        val rest = RestOfDay.of(paris, ahead, ::daylight)
        assertEquals(WmoCode.RAIN_SLIGHT.code, rest.condition.wmoCode)
        assertEquals(80, rest.precipPct)
        assertEquals(1.8, rest.rainMm!!, 1e-9)
        assertEquals(3, rest.precipHours)
        assertEquals(1381, rest.snowLine!!.metres)
        assertEquals(com.callbackdev.chiaro.domain.model.FallHours(rain = 3, snow = 0), rest.fallHours)
        assertEquals(AmountBacking.DAY, DayAmounts.rain(rest))
    }

    @Test
    fun `a stray hour of drizzle does not label the rest of the day`() {
        // One hour of 0.2 mm: under 1 mm and under 3 hours, the day is its sky.
        val ahead = (12..23).map { h ->
            if (h == 15) hour(h, WmoCode.DRIZZLE_LIGHT.code, cloud = 70, mm = 0.2, chance = 40)
            else hour(h, WmoCode.PARTLY_CLOUDY.code, cloud = 70)
        }
        val rest = RestOfDay.of(paris, ahead, ::daylight)
        assertEquals(WmoCode.PARTLY_CLOUDY.code, rest.condition.wmoCode)
        assertEquals(1, rest.precipHours)
        assertNull("the label is a sky: no snow line", rest.snowLine)
        // A wet hour under a sky label: its amount is a few drops (5 dic 2026).
        assertEquals(AmountBacking.HOURS, DayAmounts.rain(rest))
    }

    @Test
    fun `an amount with no snow number is not split into rain`() {
        val ahead = (18..23).map { hour(it, WmoCode.RAIN_SLIGHT.code, cloud = 95, mm = 0.4, chance = 70, snow = null) }
        val rest = RestOfDay.of(paris, ahead, ::daylight)
        assertNull(rest.rainMm)
        assertEquals(2.4, rest.precipMm!!, 1e-9)
    }

    /** 26 dic 2026, the committente's Sunday at Bellusco: freezing drizzle at midnight, then fog. */
    @Test
    fun `the icon is the day from six on`() {
        fun icon(vararg codes: Pair<Int, Int>) = RestOfDay.icon((0..23).map { hour(it, codes.toMap()[it] ?: WmoCode.FOG.code, mm = 0.5, chance = 60) }, ::daylight)
        val ice = WmoCode.FREEZING_DRIZZLE_LIGHT.code
        assertEquals(WmoCode.FOG.code, icon(0 to ice))
        assertEquals(WmoCode.FOG.code, icon(3 to WmoCode.THUNDERSTORM.code, 5 to WmoCode.THUNDERSTORM.code))
        assertEquals(WmoCode.FOG.code, icon(*(0..5).map { it to WmoCode.RAIN_MODERATE.code }.toTypedArray()))
        // From six on every rule of the day stands: one hour of a danger, the late evening's too.
        assertEquals(ice, icon(6 to ice))
        assertEquals(WmoCode.THUNDERSTORM.code, icon(23 to WmoCode.THUNDERSTORM.code))
        // No hour from six on to read.
        assertNull(RestOfDay.icon((0..5).map { hour(it, ice) }, ::daylight))
    }

    /** 26 dic 2026: a storm of an afternoon of sun is not a day of storm. */
    @Test
    fun `an open day is half of its light with a sky that is not closed`() {
        fun open(vararg codes: Pair<Int, Int>) = RestOfDay.open((0..23).map { hour(it, codes.toMap()[it] ?: 0) }, ::daylight)
        fun span(hours: IntRange, code: Int) = hours.map { it to code }.toTypedArray()
        assertTrue(open(15 to 95, 16 to 95))
        // Nine hours of light, 8 to 16: four closed ones leave it open, five do not.
        assertTrue(open(*span(8..11, 3)))
        assertFalse(open(*span(8..12, 3)))
        assertFalse(open(*span(8..12, 45)))
        assertFalse(open(*span(8..12, 61)))
        // The dark hours have no say, and a day with no light left is not open.
        assertTrue(open(*span(17..23, 3)))
        assertFalse(RestOfDay.open((18..23).map { hour(it, 0) }, ::daylight))
    }

    @Test
    fun `the row marks a gale, by the place's own bar and from six on`() {
        fun gale(at: Int, kph: Double?, elevation: Double? = 100.0) =
            RestOfDay.galeKph((0..23).map { hour(it, 0, gust = if (it == at) kph else 20.0) }, elevation)
        assertEquals(74.0, gale(14, 74.0)!!, 0.0)
        assertNull(gale(14, 69.0))
        assertNull(gale(3, 90.0))
        assertNull(gale(14, 90.0, elevation = 2000.0))
        assertNull(gale(14, null))
    }

    /** 26 dic 2026: the chance beside the icon is of the icon's hours. */
    @Test
    fun `the chance is the day from six on`() {
        fun row(vararg chances: Pair<Int, Int?>) = (0..23).map { hour(it, 0, chance = chances.toMap().getOrDefault(it, 5)) }
        assertEquals(5, RestOfDay.chancePct(paris, row(2 to 90), near = true))
        assertEquals(60, RestOfDay.chancePct(paris, row(2 to 90, 6 to 60), near = true))
        // The night's hours alone keep the day's number; a day with no chance at all has none.
        assertEquals(90, RestOfDay.chancePct(paris, row(2 to 90).take(6), near = true))
        assertNull(RestOfDay.chancePct(paris, (0..23).map { hour(it, 0, chance = null) }, near = true))
    }

    /** 27 dic 2026: the ensemble has one vote, the model that rains the other. */
    @Test
    fun `a wet hour takes the near day's chance halfway to a certainty`() {
        fun row(at: Int, mm: Double?, chance: Int?, highest: Int = 40) = (0..23).map {
            hour(it, 0, mm = if (it == at) mm else 0.0, chance = if (it == at) chance else if (it == 20) highest else 5)
        }
        fun near(hours: List<HourlyForecast>) = RestOfDay.chancePct(paris, hours, near = true)
        assertEquals(70, near(row(15, 0.1, 20)))
        assertEquals(80, near(row(15, 2.0, 60)))
        assertEquals(100, near(row(15, 2.0, 100)))
        // One hour has to be both: a trace, an amount the ensemble does not back, a missing number.
        assertEquals(40, near(row(15, 0.0, 30)))
        assertEquals(40, near(row(15, 0.4, 19)))
        assertEquals(40, near(row(15, null, 30)))
        assertEquals(40, near(row(15, 0.4, null)))
        // The night has no say in the row's chance.
        assertEquals(40, near(row(3, 2.0, 90)))
        // From the third day the highest hour stands alone.
        assertEquals(40, RestOfDay.chancePct(paris, row(15, 0.4, 30), near = false))
    }

    @Test
    fun `no hour left keeps the provider's day`() {
        assertSame(paris, RestOfDay.of(paris, emptyList(), ::daylight))
    }

    @Test
    fun `the day's rules, step by step`() {
        fun h(code: Int?, mm: Double? = 0.0, chance: Int? = 50, day: Boolean = true, cloud: Int? = 50) =
            DayLabel.Hour(code, mm, chance, day, cloud, null)
        // A hazard claims the day, whatever else falls.
        assertEquals(WmoCode.THUNDERSTORM.code, DayLabel.of(listOf(h(0), h(WmoCode.THUNDERSTORM.code), h(61, 3.0)), null))
        // Rain must be material: 1 mm or 3 hours.
        assertEquals(WmoCode.PARTLY_CLOUDY.code, DayLabel.of(listOf(h(61, 0.4), h(2), h(2)), null))
        assertEquals(61, DayLabel.of(listOf(h(61, 0.4), h(61, 0.3), h(61, 0.1)), null))
        // The sky is the daylight's: a grey night does not darken a clear day.
        assertEquals(0, DayLabel.of(listOf(h(3, day = false), h(3, day = false), h(0), h(0)), null))
        // A tie goes to the lighter sky (23 nov 2026), and fog keeps its own.
        assertEquals(0, DayLabel.of(listOf(h(0), h(3)), null))
        assertEquals(WmoCode.FOG.code, DayLabel.of(listOf(h(0), h(WmoCode.FOG.code)), null))
        // Nothing to read: the fallback.
        assertEquals(2, DayLabel.of(listOf(h(null)), 2))
    }
}
