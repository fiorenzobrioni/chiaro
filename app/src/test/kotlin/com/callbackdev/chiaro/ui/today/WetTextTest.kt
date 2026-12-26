package com.callbackdev.chiaro.ui.today

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.domain.settings.UnitSettings
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The wet sentences in words after the review of 13 dic 2026: a rain that outlasts the window
 * says where the window ends, never «for the rest of the day»; a rain that turns to snow says
 * the snow and its hour, on the page with its end, on the cards alone; the umbrella says the
 * snow that follows in the clearing's place.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "it")
class WetTextTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val timeFmt: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    private val at: LocalDateTime = LocalDateTime.of(2026, 12, 13, 17, 0)

    private fun text(headline: Headline, brief: Boolean = false) =
        HeadlineText.of(context, headline, timeFmt, UnitSettings(), brief = brief)

    @Test
    fun `wet now says when it stops, the rest of the day, or until at least`() {
        val rain = Headline.Falling.RAIN
        assertEquals("La pioggia dovrebbe smettere verso le 17:00", text(Headline.WetNow(at, rain)))
        assertEquals("Pioggia fino alle 17:00 circa", text(Headline.WetNow(at, rain), brief = true))
        assertEquals("Pioggia per il resto della giornata", text(Headline.WetNow(null, rain)))
        val outlasting = Headline.WetNow(null, rain, atLeastUntil = at)
        assertEquals("Pioggia almeno fino alle 17:00", text(outlasting))
        assertEquals("Pioggia almeno fino alle 17:00", text(outlasting, brief = true))
        assertEquals(
            "Neve almeno fino alle 17:00",
            text(Headline.WetNow(null, Headline.Falling.SNOW, atLeastUntil = at))
        )
    }

    @Test
    fun `rain that turns to snow says the snow, its hour and the end`() {
        val turning = Headline.WetNow(
            stopsAt = at.plusHours(5), falling = Headline.Falling.RAIN,
            turnsTo = Headline.Falling.SNOW, turnsAt = at
        )
        assertEquals("Neve dalle 17:00, fino alle 22:00 circa", text(turning))
        assertEquals("Neve dalle 17:00", text(turning, brief = true))
        assertEquals(
            "Neve dalle 17:00, almeno fino alle 03:00",
            text(turning.copy(stopsAt = null, atLeastUntil = at.plusHours(10)))
        )
        assertEquals("Neve dalle 17:00", text(turning.copy(stopsAt = null)))
        assertEquals(
            "Pioggia e neve dalle 17:00, fino alle 22:00 circa",
            text(turning.copy(turnsTo = Headline.Falling.MIXED))
        )
        assertEquals(
            "Pioggia dalle 17:00, fino alle 22:00 circa",
            text(turning.copy(falling = Headline.Falling.SNOW, turnsTo = Headline.Falling.RAIN))
        )
    }

    @Test
    fun `the umbrella says the snow that follows in the clearing's place`() {
        val soon = Headline.WetSoon(
            at = at.minusHours(3), pct = 80, falling = Headline.Falling.RAIN, clearsAt = at.plusHours(4),
            turnsTo = Headline.Falling.SNOW, turnsAt = at
        )
        assertEquals("Ombrello verso le 14:00, poi neve dalle 17:00", text(soon))
        assertEquals("Ombrello verso le 14:00, poi neve", text(soon, brief = true))
        // The end of the rain, not a clearing of the sky (13 dic 2026).
        assertEquals(
            "Ombrello verso le 14:00, fino alle 21:00 circa",
            text(soon.copy(turnsTo = null, turnsAt = null))
        )
        // The day's possible storm in the umbrella's part of the day comes first.
        assertEquals("Ombrello verso le 14:00, possibile qualche temporale", text(soon.copy(storm = true)))
        assertEquals("Ombrello verso le 14:00, possibile temporale", text(soon.copy(storm = true), brief = true))
        assertEquals("Ombrello verso le 14:00", text(soon.copy(turnsTo = null, turnsAt = null), brief = true))
    }

    /** 26 dic 2026: a rain that stops and comes back the same day says both. */
    @Test
    fun `a rain that comes back is a pause`() {
        val rain = Headline.Falling.RAIN
        val back = Headline.WetNow(at.minusHours(7), rain, returnsAt = at, returnsAs = rain)
        assertEquals("Pausa verso le 10:00, poi ancora pioggia dalle 17:00", text(back))
        assertEquals("Pausa verso le 10:00, poi pioggia dalle 17:00", text(back, brief = true))
        assertEquals("Pausa verso le 10:00, poi neve dalle 17:00", text(back.copy(returnsAs = Headline.Falling.SNOW)))
        val soon = Headline.WetSoon(at.minusHours(9), 80, rain, clearsAt = at.minusHours(7), returnsAt = at)
        assertEquals("Ombrello verso le 08:00 e ancora verso le 17:00", text(soon))
        assertEquals("Ombrello verso le 08:00 e ancora verso le 17:00", text(soon, brief = true))
    }

    @Test
    @Config(qualifiers = "en")
    fun `a rain that comes back, in English`() {
        val rain = Headline.Falling.RAIN
        val back = Headline.WetNow(at.minusHours(7), rain, returnsAt = at, returnsAs = rain)
        assertEquals("A break around 10:00, then more rain from 17:00", text(back))
        assertEquals("A break around 10:00, then rain from 17:00", text(back, brief = true))
    }

    /** 26 dic 2026: a spell too small for a wet day, in the week's own words. */
    @Test
    fun `a few drops are no umbrella`() {
        val drops = Headline.FewDrops(at, Headline.Falling.RAIN)
        assertEquals("Qualche goccia verso le 17:00", text(drops))
        assertEquals("Qualche goccia verso le 17:00", text(drops, brief = true))
        assertEquals("Domani qualche goccia nel pomeriggio", text(drops.copy(tomorrow = true)))
        assertEquals("Qualche goccia stanotte", text(drops.copy(at = at.plusDays(1).withHour(3), tomorrow = true)))
        assertEquals("Qualche fiocco verso le 17:00", text(drops.copy(falling = Headline.Falling.SNOW)))
    }

    /** 13 dic 2026: tomorrow by the part of the day, the night ahead by its hour. */
    @Test
    fun `tomorrow's umbrella says its part of the day, the night ahead its hour`() {
        val tomorrowAfternoon = LocalDateTime.of(2026, 12, 14, 15, 0)
        assertEquals(
            "Domani ombrello nel pomeriggio",
            text(Headline.WetTomorrow(tomorrowAfternoon, 80, Headline.Falling.RAIN))
        )
        assertEquals(
            "Domani neve al mattino",
            text(Headline.WetTomorrow(tomorrowAfternoon.withHour(8), 80, Headline.Falling.SNOW))
        )
        assertEquals(
            "Stanotte ombrello dalle 03:00",
            text(Headline.WetTomorrow(tomorrowAfternoon.withHour(3), 80, Headline.Falling.RAIN), brief = true)
        )
    }
}
