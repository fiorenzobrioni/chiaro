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
 * The frost's words (committente, 9 dic 2026): a night ahead says it is tonight's, with its low
 * only while the hero does not print it; the night the reader is in needs neither.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "it")
class FrostTextTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val timeFmt: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    private val five: LocalDateTime = LocalDateTime.of(2026, 12, 10, 5, 0)

    private fun text(frost: Headline.Frost, brief: Boolean = false) =
        HeadlineText.of(context, frost, timeFmt, UnitSettings(), brief = brief)

    /** A fog at 0 °C or under, before the night's frost since 12 dic 2026, says what it is. */
    @Test
    fun `a freezing fog on the way says so`() {
        val at = LocalDateTime.of(2026, 12, 12, 23, 0)
        // By the part of the day since 13 dic 2026, never the hour.
        assertEquals("Nebbia gelata in serata", HeadlineText.of(context, Headline.Fog(at, freezing = true), timeFmt, UnitSettings()))
        assertEquals("Nebbia in serata", HeadlineText.of(context, Headline.Fog(at), timeFmt, UnitSettings()))
        assertEquals("Nebbia stanotte", HeadlineText.of(context, Headline.Fog(at.plusHours(3), tomorrow = true), timeFmt, UnitSettings()))
        assertEquals(
            "Nebbia gelata domattina",
            HeadlineText.of(context, Headline.Fog(at.plusHours(9), freezing = true, tomorrow = true), timeFmt, UnitSettings(), brief = true)
        )
        assertEquals("Nebbia in mattinata", HeadlineText.of(context, Headline.Fog(at.withHour(9)), timeFmt, UnitSettings()))
    }

    @Test
    fun `the night ahead is tonight's`() {
        val tonight = Headline.Frost(five, -0.4, tonight = true)
        assertEquals("Gelo stanotte, minima 0° verso le 05:00", text(tonight))
        assertEquals("Gelo stanotte, 0°", text(tonight, brief = true))
    }

    /** From sunset the hero prints «Stanotte 0°»: the sentence says when, not the number again. */
    @Test
    fun `a low the hero prints is not said twice`() {
        val shown = Headline.Frost(five, -0.4, tonight = true, lowShown = true)
        assertEquals("Gelo stanotte, più intenso verso le 05:00", text(shown))
        // A card has no hero's night: its brief keeps the number.
        assertEquals("Gelo stanotte, 0°", text(shown, brief = true))
    }

    /** The hour is the low's, and the words say so (10 dic 2026): «Gelo verso le 05:00» read as
     * the hour the frost starts, as «Nebbia verso le…» is. */
    @Test
    fun `the night the reader is in says when the frost is hardest`() {
        val now = Headline.Frost(five, -0.4)
        assertEquals("Gelo, più intenso verso le 05:00", text(now))
        assertEquals("Gelo, più intenso verso le 05:00", text(now, brief = true))
    }

    /** A front's low past the night (10 dic 2026): tomorrow morning's, and always with its
     * number, which the hero's «Stanotte» never holds. */
    @Test
    fun `a low past the night is tomorrow morning's`() {
        val nine = Headline.Frost(five.withHour(9), -1.2, tomorrowMorning = true, lowShown = true)
        assertEquals("Gelo domattina, minima -1° verso le 09:00", text(nine))
        assertEquals("Gelo domattina, -1°", text(nine, brief = true))
    }

    @Test
    @Config(qualifiers = "en")
    fun `in English`() {
        assertEquals("Frost tonight, low of -2° around 05:00", text(Headline.Frost(five, -2.0, tonight = true)))
        assertEquals("Frost tonight, hardest around 05:00", text(Headline.Frost(five, -2.0, tonight = true, lowShown = true)))
        assertEquals("Frost tonight, -2°", text(Headline.Frost(five, -2.0, tonight = true), brief = true))
        assertEquals("Frost, hardest around 05:00", text(Headline.Frost(five, -2.0)))
        assertEquals("Frost tomorrow morning, low of -2° around 05:00", text(Headline.Frost(five, -2.0, tomorrowMorning = true)))
        assertEquals("Frost tomorrow morning, -2°", text(Headline.Frost(five, -2.0, tomorrowMorning = true), brief = true))
    }
}
