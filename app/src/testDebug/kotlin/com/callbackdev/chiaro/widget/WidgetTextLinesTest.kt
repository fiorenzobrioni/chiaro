package com.callbackdev.chiaro.widget

import android.content.Context
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/**
 * The lines a sentence takes in a one-row card's column, counted with the platform's own
 * line breaker (7 dic 2026), so the column gives the sentence its lines before the day's
 * range ([TextRowPlan]). Native graphics: the legacy shadows lay every text on one line.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class WidgetTextLinesTest {

    private val app: Context = ApplicationProvider.getApplicationContext()

    /** The reference four-by-one's sentence column, 132 dp. */
    private val column = textSentenceColumn(DpSize(340.dp, 85.dp))

    private fun lines(text: String) = widgetTextLines(app, text, TextSentenceSp, medium = true, column)

    @Test
    fun `most sentences take two lines and keep the range under them`() {
        assertEquals(2, lines("Domani ombrello dalle 21:00"))
        assertEquals(2, lines("Temporale forte verso le 15:00"))
        assertEquals(2, lines("Rovesci forti verso le 15:00"))
    }

    @Test
    fun `the long ones take the column, where the range used to cut them`() {
        // The README's four-by-one printed «tomorrow from 2…».
        assertEquals(3, lines("Umbrella tomorrow from 21:00"))
        assertEquals(3, lines("Possibile temporale nel pomeriggio"))
        // Freezing drizzle ahead is a possibility (26 dic 2026).
        assertEquals(3, lines("Forse pioviggine che gela verso le 15:00"))
        assertEquals(3, lines("Freezing drizzle possible around 3:00 PM"))
        assertEquals(3, lines("Raffiche fino a 70 km/h verso le 21:00"))
        // The sentences of 26 dic 2026: tomorrow's danger, the pause, the umbrella twice, the next rain.
        val longest = listOf(
            "Domani possibile temporale nel pomeriggio", "Domani forse pioviggine che gela al mattino",
            "Possibile temporale forte verso le 15:00", "Pausa verso le 10:00, poi pioggia dalle 15:00",
            "Ombrello verso le 14:00 e ancora verso le 18:00", "Quasi sereno, forse temporali mercoledì",
            "Storms possible tomorrow in the afternoon", "A break around 10:00, then rain from 15:00",
            "Umbrella around 14:00 and again around 18:00", "Partly cloudy, storms possible Wednesday", "Strong storm possible around 3:00 PM"
        )
        assertEquals(emptyList<String>(), longest.map { "${lines(it)} $it" }.filter { it.first() > '3' })
    }

    @Test
    fun `a wider column takes fewer lines`() {
        assertEquals(
            2,
            widgetTextLines(app, "Umbrella tomorrow from 21:00", TextSentenceSp, medium = true, 180.dp)
        )
    }
}
