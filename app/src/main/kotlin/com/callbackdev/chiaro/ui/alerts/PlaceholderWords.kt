package com.callbackdev.chiaro.ui.alerts

import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange

/**
 * The message field's placeholders as words (15.8, 28 Oct 2026; the Alerts review's point 9).
 *
 * The saved message keeps `{current.temp_c}`: it is what the engine interpolates and what the
 * notification prints from, and the reader's text is never rewritten. The field paints it as
 * its phrase, «la temperatura adesso», on a chip in the line — the one place the dotted ids
 * reached a screen, against the rule of CLAUDE.md. A name the registry does not know stays as
 * typed: a typo is not hidden, it is the one thing the reader must see.
 *
 * [phrase] answers a placeholder's name with its words, or null for a name it does not know.
 * The field's state holds the saved text and this paints each placeholder it knows; the
 * field itself keeps the two texts in step. A range the painting replaced has no inside for
 * the field: the arrows step over it, a tap lands on its nearer edge, and a backspace after
 * it, from the keys or from the keyboard, takes the placeholder whole.
 *
 * Until 10 dic 2026 this was a `VisualTransformation` with a map of offsets made by hand and
 * a rule that read a one-brace deletion and removed the placeholder instead; Compose 1.13
 * deprecates that road, and on the field with a state the two came with the painting
 * (measured that day on a runner, the keyboard's own deletion included: `PlaceholderFieldTest`).
 */
class PlaceholderChips(
    private val phrase: (String) -> String?,
    private val chip: SpanStyle
) : OutputTransformation {

    override fun TextFieldBuffer.transformOutput() {
        val spans = PlaceholderWords.spans(asCharSequence().toString(), phrase)
        // From the last to the first, so each placeholder is still where the saved text has it
        // when its words go in.
        spans.asReversed().forEach { replace(it.start, it.end, PlaceholderWords.chipText(it.phrase)) }
        // The grounds once the words are all in: each chip stands after what the ones before
        // it grew.
        var grown = 0
        spans.forEach { span ->
            val start = span.start + grown
            grown += span.growth
            addStyle(chip, start, span.end + grown)
        }
    }
}

/**
 * The cursor never stands inside an id nobody sees. The field keeps the reader's hands out
 * of a chip by itself; this is for whoever asks for a selection in the saved text's own
 * offsets (an accessibility service does), where a letter typed next would land inside the
 * braces, break the placeholder and put its dotted id on screen ([PlaceholderWords.outside]).
 */
class PlaceholderCursor(private val phrase: (String) -> String?) : InputTransformation {

    override fun TextFieldBuffer.transformInput() {
        val asked = selection
        val kept = PlaceholderWords.outside(asked, PlaceholderWords.spans(asCharSequence().toString(), phrase))
        if (kept != asked) selection = kept
    }
}

/** A placeholder the field paints: its place in the saved text, `[start, end)`, and its words. */
class PlaceholderSpan(val start: Int, val end: Int, val phrase: String) {
    /** How many characters the chip's text has in place of the placeholder's. */
    val growth: Int get() = PlaceholderWords.chipText(phrase).length - (end - start)
}

/** The arithmetic of the field's placeholders, pure, so a test can walk the offsets. */
object PlaceholderWords {

    /** The same braces `RuleMessages` reads: a name is letters, digits, dots and underscores. */
    private val Pattern = Regex("""\{([A-Za-z0-9_.]+)\}""")

    /** A thin space each side of the words, so the chip's ground does not hug the glyphs. */
    const val Pad = " "

    fun chipText(phrase: String): String = Pad + phrase + Pad

    /** The placeholders of [text] that [phrase] knows, in order. */
    fun spans(text: String, phrase: (String) -> String?): List<PlaceholderSpan> =
        Pattern.findAll(text).mapNotNull { match ->
            phrase(match.groupValues[1])?.let { PlaceholderSpan(match.range.first, match.range.last + 1, it) }
        }.toList()

    /**
     * [selection], in the saved text, with nothing of it inside a placeholder: a cursor
     * inside one stands after it, as a chip just picked leaves it, and a selection that
     * begins or ends inside one takes it whole. Its direction is kept.
     */
    fun outside(selection: TextRange, spans: List<PlaceholderSpan>): TextRange {
        fun holding(offset: Int) = spans.firstOrNull { offset > it.start && offset < it.end }
        if (selection.collapsed) return holding(selection.start)?.let { TextRange(it.end) } ?: selection
        val min = holding(selection.min)?.start ?: selection.min
        val max = holding(selection.max)?.end ?: selection.max
        return if (selection.reversed) TextRange(max, min) else TextRange(min, max)
    }
}
