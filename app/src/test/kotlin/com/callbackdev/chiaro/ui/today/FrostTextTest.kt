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
        // By the part of the day since 13 dic 2026, never the hour; a possibility since 27 dic 2026.
        assertEquals("Possibile nebbia gelata in serata", HeadlineText.of(context, Headline.Fog(at, freezing = true), timeFmt, UnitSettings()))
        assertEquals("Possibile nebbia in serata", HeadlineText.of(context, Headline.Fog(at), timeFmt, UnitSettings()))
        assertEquals("Possibile nebbia stanotte", HeadlineText.of(context, Headline.Fog(at.plusHours(3), tomorrow = true), timeFmt, UnitSettings()))
        assertEquals(
            "Forse nebbia gelata domattina",
            HeadlineText.of(context, Headline.Fog(at.plusHours(9), freezing = true, tomorrow = true), timeFmt, UnitSettings(), brief = true)
        )
        assertEquals("Possibile nebbia in mattinata", HeadlineText.of(context, Headline.Fog(at.withHour(9)), timeFmt, UnitSettings()))
    }

    @Test
    fun `the night ahead is tonight's`() {
        val tonight = Headline.Frost(five, -0.4, tonight = true)
        assertEquals("Gelo stanotte, minima 0°", text(tonight))
        // On the cards with its noun since 13 dic 2026, and without the number where the card's
        // pair prints it or the card has no room for both.
        assertEquals("Gelo stanotte, minima 0°", text(tonight, brief = true))
        assertEquals("Gelo stanotte", HeadlineText.of(context, tonight, timeFmt, UnitSettings(), brief = true, numbers = false))
    }

    /** From sunset the hero prints «Stanotte 0°»: the sentence says the night, not the number again,
     * and since 13 dic 2026 no hour of the low either. */
    @Test
    fun `a low the hero prints is not said twice`() {
        val shown = Headline.Frost(five, -0.4, tonight = true, lowShown = true)
        assertEquals("Gelo stanotte", text(shown))
        // A card prints the low only in its pair, which it may not draw: its brief keeps the number,
        // with its noun, and the card drops it itself when the pair is there (`CardPairTest`).
        assertEquals("Gelo stanotte, minima 0°", text(shown, brief = true))
    }

    /** The night the reader is in, after midnight: «Gelo stamattina» (13 dic 2026). Until then
     * «Gelo, più intenso verso le 05:00», and the hour of a frosty night's low is right within one
     * 26% of the time a day ahead in the Po valley. */
    @Test
    fun `the night the reader is in is this morning's frost, with no hour`() {
        val now = Headline.Frost(five, -0.4)
        assertEquals("Gelo stamattina", text(now))
        assertEquals("Gelo stamattina", text(now, brief = true))
    }

    /** A front's low past the night (10 dic 2026): tomorrow morning's, and always with its
     * number, which the hero's «Stanotte» never holds. */
    @Test
    fun `a low past the night is tomorrow morning's`() {
        val nine = Headline.Frost(five.withHour(9), -1.2, tomorrowMorning = true, lowShown = true)
        assertEquals("Gelo domattina, minima -1°", text(nine))
        assertEquals("Gelo domattina, minima -1°", text(nine, brief = true))
        assertEquals("Gelo domattina", HeadlineText.of(context, nine, timeFmt, UnitSettings(), brief = true, numbers = false))
    }

    @Test
    @Config(qualifiers = "en")
    fun `in English`() {
        assertEquals("Frost tonight, low of -2°", text(Headline.Frost(five, -2.0, tonight = true)))
        assertEquals("Frost tonight", text(Headline.Frost(five, -2.0, tonight = true, lowShown = true)))
        assertEquals("Frost tonight, low of -2°", text(Headline.Frost(five, -2.0, tonight = true), brief = true))
        assertEquals("Frost this morning", text(Headline.Frost(five, -2.0)))
        assertEquals("Frost tomorrow morning, low of -2°", text(Headline.Frost(five, -2.0, tomorrowMorning = true)))
        assertEquals("Frost tomorrow morning, low of -2°", text(Headline.Frost(five, -2.0, tomorrowMorning = true), brief = true))
    }

    /** The heat's number is the feels-like, and on a card it says so (13 dic 2026): «Domani caldo,
     * 33°» over a pair whose high was 28° read as a contradiction. */
    @Test
    fun `the heat's number says it is the feels-like, or goes`() {
        val noon = five.withHour(12)
        val tomorrow = Headline.HeatTomorrow(33.0, noon.plusDays(1))
        assertEquals("Domani caldo, percepiti 33°", HeadlineText.of(context, tomorrow, timeFmt, UnitSettings(), brief = true))
        assertEquals("Domani caldo", HeadlineText.of(context, tomorrow, timeFmt, UnitSettings(), brief = true, numbers = false))
        val ahead = Headline.Heat(ongoing = false, peakC = 35.0, peakAt = noon.withHour(15), until = null)
        assertEquals("Caldo, percepiti 35° verso le 15:00", HeadlineText.of(context, ahead, timeFmt, UnitSettings(), brief = true))
        assertEquals("Caldo verso le 15:00", HeadlineText.of(context, ahead, timeFmt, UnitSettings(), brief = true, numbers = false))
        // The full register is the hero's, and unchanged.
        assertEquals("Domani caldo: percepiti 33° verso le 12:00", HeadlineText.of(context, tomorrow, timeFmt, UnitSettings()))
    }
}
