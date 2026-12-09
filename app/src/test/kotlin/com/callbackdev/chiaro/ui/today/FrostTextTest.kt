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

    @Test
    fun `the night the reader is in is the hour alone`() {
        val now = Headline.Frost(five, -0.4)
        assertEquals("Gelo verso le 05:00", text(now))
        assertEquals("Gelo verso le 05:00", text(now, brief = true))
    }

    @Test
    @Config(qualifiers = "en")
    fun `in English`() {
        assertEquals("Frost tonight, low of -2° around 05:00", text(Headline.Frost(five, -2.0, tonight = true)))
        assertEquals("Frost tonight, hardest around 05:00", text(Headline.Frost(five, -2.0, tonight = true, lowShown = true)))
        assertEquals("Frost tonight, -2°", text(Headline.Frost(five, -2.0, tonight = true), brief = true))
        assertEquals("Frost around 05:00", text(Headline.Frost(five, -2.0)))
    }
}
