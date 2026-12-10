package com.callbackdev.chiaro.ui.alerts

import androidx.compose.ui.text.TextRange
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * The message field's placeholders as words (15.8, 28 Oct 2026), the arithmetic: where the
 * placeholders the registry knows stand in a message with two of them and a typo, what a chip
 * is, and where a cursor or a selection asked for inside an id is put. What the field does
 * with them is `PlaceholderFieldTest`'s.
 */
class PlaceholderWordsTest {

    private val words = mapOf(
        "current.temp_c" to "la temperatura adesso",
        "next_6h.precip_chance_max" to "la pioggia nelle prossime 6 ore"
    )
    private val phrase: (String) -> String? = { words[it] }
    private val pad = PlaceholderWords.Pad

    // Si pedala: {current.temp_c} e pioggia al {next_6h.precip_chance_max} {refuso
    //            ^11             ^27           ^41                        ^68
    private val message = "Si pedala: {current.temp_c} e pioggia al {next_6h.precip_chance_max} {refuso"
    private val spans = PlaceholderWords.spans(message, phrase)

    private fun outside(selection: TextRange) = PlaceholderWords.outside(selection, spans)

    @Test
    fun `the placeholders the registry knows are found where they stand, a typo is not one`() {
        assertEquals(listOf(11 to 27, 41 to 68), spans.map { it.start to it.end })
        assertEquals(listOf("la temperatura adesso", "la pioggia nelle prossime 6 ore"), spans.map { it.phrase })
    }

    @Test
    fun `a chip is its words with a thin space each side`() {
        assertEquals(pad + "la temperatura adesso" + pad, PlaceholderWords.chipText("la temperatura adesso"))
        // 23 characters where the placeholder had 16.
        assertEquals(7, spans[0].growth)
    }

    @Test
    fun `a cursor inside an id stands after it, and at its edges it stays`() {
        assertEquals(TextRange(27), outside(TextRange(12)))
        assertEquals(TextRange(27), outside(TextRange(26)))
        assertEquals(TextRange(68), outside(TextRange(50)))
        assertEquals(TextRange(11), outside(TextRange(11)))
        assertEquals(TextRange(27), outside(TextRange(27)))
        assertEquals(TextRange(5), outside(TextRange(5)))
        // The typo is on screen as typed: it has an inside.
        assertEquals(TextRange(72), outside(TextRange(72)))
    }

    @Test
    fun `a selection that begins or ends inside an id takes it whole, in its own direction`() {
        assertEquals(TextRange(5, 27), outside(TextRange(5, 15)))
        assertEquals(TextRange(11, 30), outside(TextRange(15, 30)))
        assertEquals(TextRange(11, 68), outside(TextRange(20, 50)))
        assertEquals(TextRange(27, 5), outside(TextRange(15, 5)))
        assertEquals(TextRange(3, 9), outside(TextRange(3, 9)))
    }
}
