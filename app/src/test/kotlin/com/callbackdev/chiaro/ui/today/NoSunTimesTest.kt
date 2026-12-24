package com.callbackdev.chiaro.ui.today

import com.callbackdev.chiaro.R
import com.callbackdev.chiaro.domain.model.Coordinates
import com.callbackdev.chiaro.domain.sky.SkyAlmanac
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** What the ribbon says to TalkBack on a day with no sunrise and no sunset (23 dic 2026):
 * the midnight sun and the polar night miss the same two times, and are opposite days. */
class NoSunTimesTest {

    private fun tromso(date: LocalDate) =
        SkyAlmanac.solarDay(date, ZoneId.of("Europe/Oslo"), Coordinates(69.6492, 18.9553))
            .also { assertNull(it.sunrise); assertNull(it.sunset) }

    @Test
    fun `under the midnight sun it never sets`() {
        assertEquals(R.string.ribbon_desc_all_day, noSunTimesRes(tromso(LocalDate.of(2026, 6, 21))))
    }

    @Test
    fun `in the polar night it never rises`() {
        assertEquals(R.string.ribbon_desc_all_night, noSunTimesRes(tromso(LocalDate.of(2026, 12, 21))))
    }
}
