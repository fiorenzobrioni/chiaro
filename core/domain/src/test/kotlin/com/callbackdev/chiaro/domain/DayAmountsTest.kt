package com.callbackdev.chiaro.domain

import com.callbackdev.chiaro.domain.model.DailyForecast
import com.callbackdev.chiaro.domain.model.FallHours
import com.callbackdev.chiaro.domain.model.WeatherCondition
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** How far a day's hours back its amounts (5 dic 2026, [DayAmounts], `docs/STATES.md` §7). */
class DayAmountsTest {

    private fun day(code: Int, fallHours: FallHours?, rainMm: Double? = 15.0, snowCm: Double? = 0.0) = DailyForecast(
        date = LocalDate.of(2026, 12, 11), highC = 6.0, lowC = 2.0, condition = WeatherCondition(code),
        precipPct = 15, uvIndexMax = 1, precipMm = rainMm, rainMm = rainMm, snowCm = snowCm, fallHours = fallHours
    )

    @Test
    fun `a day of sky with no hour that falls backs none of its millimetres`() {
        // Cavenago di Brianza, Friday 11 Dec 2026 six days ahead: 15 mm, every hour under 20%.
        val friday = day(WmoCode.PARTLY_CLOUDY.code, FallHours(rain = 0, snow = 0))
        assertEquals(AmountBacking.NONE, DayAmounts.rain(friday))
        assertEquals(AmountBacking.NONE, DayAmounts.snow(friday))
    }

    @Test
    fun `a sky label over a few wet hours backs them as a few drops`() {
        assertEquals(AmountBacking.HOURS, DayAmounts.rain(day(WmoCode.OVERCAST.code, FallHours(rain = 2, snow = 0))))
    }

    @Test
    fun `a wet label backs the kind its hours are`() {
        val rainy = day(WmoCode.RAIN_MODERATE.code, FallHours(rain = 6, snow = 0), snowCm = 2.0)
        assertEquals(AmountBacking.DAY, DayAmounts.rain(rainy))
        // Two centimetres of snow that no hour shows fall: the rain day does not back them.
        assertEquals(AmountBacking.NONE, DayAmounts.snow(rainy))
        val mixed = day(WmoCode.SNOW_MODERATE.code, FallHours(rain = 2, snow = 7))
        assertEquals(AmountBacking.DAY, DayAmounts.rain(mixed))
        assertEquals(AmountBacking.DAY, DayAmounts.snow(mixed))
    }

    @Test
    fun `a hazard label is a day that falls, as the sentence reads it`() {
        val storm = day(WmoCode.THUNDERSTORM_POSSIBLE.code, FallHours(rain = 1, snow = 0))
        assertEquals(AmountBacking.DAY, DayAmounts.rain(storm))
    }

    @Test
    fun `a day whose hours are not known speaks as before`() {
        assertEquals(AmountBacking.DAY, DayAmounts.rain(day(WmoCode.PARTLY_CLOUDY.code, null)))
    }

    @Test
    fun `the hours are counted by what falls, a possibility for neither`() {
        val codes = listOf(
            WmoCode.RAIN_SLIGHT.code, WmoCode.FREEZING_DRIZZLE_LIGHT.code, WmoCode.RAIN_AND_SNOW.code,
            WmoCode.SNOW_SLIGHT.code, WmoCode.RAIN_LIKELY.code, WmoCode.SNOW_LIKELY.code,
            WmoCode.THUNDERSTORM_POSSIBLE.code, WmoCode.CLEAR.code, null
        )
        assertEquals(FallHours(rain = 3, snow = 2, ice = 1), FallHours.of(codes))
        assertEquals(FallHours(rain = 0, snow = 0), FallHours.of(listOf(WmoCode.OVERCAST.code, null)))
        assertNull(FallHours.of(listOf(null, null)))
        assertNull(FallHours.of(emptyList()))
    }
}
