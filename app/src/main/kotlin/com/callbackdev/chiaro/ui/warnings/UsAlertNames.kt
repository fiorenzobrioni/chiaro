package com.callbackdev.chiaro.ui.warnings

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import com.callbackdev.chiaro.ui.theme.balanced

/**
 * The names of [UsAlertText.names] on a card (30 dic 2026): on one line with a dot between them where
 * it holds them all, else a line each, so no line starts with the dot. A name longer than its line
 * breaks between its [UsAlertText.pieces]; a piece wider than the line (a huge type size) breaks at
 * its words, since a space that may not break there would cut a word in two. [UsAlertText.leadWhen]
 * is drawn here too: its hours are a piece of their own, after the comma of the name.
 */
@Composable
internal fun UsAlertNames(names: List<String>, style: TextStyle, color: Color, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer()
    BoxWithConstraints(modifier = modifier) {
        val max = constraints.maxWidth
        val text = remember(names, style, max, measurer) {
            fun fits(text: String) = measurer.measure(text = text, style = style, softWrap = false).size.width <= max
            names.joinToString(" · ").takeIf(::fits) ?: names.joinToString("\n") { name ->
                UsAlertText.pieces(name).joinToString(" ") { if (fits(it)) it.replace(' ', NoBreak) else it }
            }
        }
        Text(text = text, style = style.balanced(), color = color)
    }
}

private const val NoBreak = '\u00A0'
