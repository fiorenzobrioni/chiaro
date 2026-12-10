package com.callbackdev.chiaro.ui.alerts

import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import androidx.activity.ComponentActivity
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextInputSelection
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.unit.dp
import com.callbackdev.chiaro.ui.theme.ChiaroTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The message field with a placeholder painted as words (15.8, 28 Oct 2026; on the field with
 * a state since 10 dic 2026): what the reader sees and what is saved, and that the id under a
 * chip has no inside for the keys, for the keyboard's own road, for a finger or for whoever
 * asks for a selection by its offsets. Until that day the map of offsets and the backspace
 * that takes a chip whole were arithmetic of this app and were tested as such; now they are
 * the field's, and this holds the field to them.
 *
 * Not here: a double tap and a long press, which open the selection's toolbar and that needs
 * a surface the sandbox does not have. They are tried on a phone.
 *
 * In `testDebug` because the Compose rule's activity comes from a debug-only manifest.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "it-w384dp-h832dp-xhdpi")
class PlaceholderFieldTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val words = mapOf("current.temp_c" to "la temperatura adesso")
    private val phrase: (String) -> String? = { words[it] }
    private val pad = PlaceholderWords.Pad

    // Si pedala: {current.temp_c} e {refuso} fine
    //            ^11             ^27
    private val saved = "Si pedala: {current.temp_c} e {refuso} fine"
    private val shown = "Si pedala: ${pad}la temperatura adesso$pad e {refuso} fine"
    private val without = "Si pedala:  e {refuso} fine"

    private fun show(cursor: TextRange = TextRange(saved.length)): TextFieldState {
        val state = TextFieldState(saved, cursor)
        compose.setContent {
            ChiaroTheme(dynamicColor = false) {
                RuleMessageField(state = state, phrase = phrase, modifier = Modifier.testTag("message"))
            }
        }
        field().performSemanticsAction(SemanticsActions.RequestFocus)
        compose.waitForIdle()
        return state
    }

    private fun field() = compose.onNodeWithTag("message")

    private fun shownText(): String = field().fetchSemanticsNode().config[SemanticsProperties.EditableText].text

    private fun shownSelection(): TextRange = field().fetchSemanticsNode().config[SemanticsProperties.TextSelectionRange]

    private fun press(key: Key) {
        field().performKeyInput { pressKey(key) }
        compose.waitForIdle()
    }

    /** The connection a keyboard is handed for the field in focus. */
    private fun keyboard(): InputConnection {
        fun host(view: View): View? {
            if (view.javaClass.name.contains("AndroidComposeView")) return view
            if (view is ViewGroup) for (i in 0 until view.childCount) host(view.getChildAt(i))?.let { return it }
            return null
        }
        val connection = compose.runOnUiThread<InputConnection?> {
            host(compose.activity.window.decorView)?.onCreateInputConnection(EditorInfo())
        }
        assertNotNull("the field in focus gave the keyboard no connection", connection)
        return connection!!
    }

    @Test
    fun `the field shows the words and keeps the id, and a name it does not know stays as typed`() {
        val state = show()
        assertEquals(shown, shownText())
        assertEquals(saved, state.text.toString())
        assertEquals(TextRange(shown.length), shownSelection())
    }

    @Test
    fun `a backspace after a chip takes the placeholder whole`() {
        val state = show(TextRange(27))
        press(Key.Backspace)
        assertEquals(without, state.text.toString())
        assertEquals(TextRange(11), state.selection)
    }

    @Test
    fun `the delete key before a chip takes it whole too`() {
        val state = show(TextRange(11))
        press(Key.Delete)
        assertEquals(without, state.text.toString())
        assertEquals(TextRange(11), state.selection)
    }

    @Test
    fun `the keyboard is given the words, and its own deletion takes the placeholder whole`() {
        val state = show(TextRange(27))
        val keyboard = keyboard()
        val before = compose.runOnUiThread<CharSequence?> { keyboard.getTextBeforeCursor(60, 0) }
        assertEquals("Si pedala: ${pad}la temperatura adesso$pad", before.toString())
        compose.runOnUiThread { keyboard.deleteSurroundingText(1, 0) }
        compose.waitForIdle()
        assertEquals(without, state.text.toString())
        assertEquals(TextRange(11), state.selection)
    }

    @Test
    fun `what the keyboard commits after a chip lands after its brace`() {
        val state = show(TextRange(27))
        val keyboard = keyboard()
        compose.runOnUiThread { keyboard.commitText("ciao", 1) }
        compose.waitForIdle()
        assertEquals("Si pedala: {current.temp_c}ciao e {refuso} fine", state.text.toString())
    }

    @Test
    fun `the arrows step over a chip`() {
        val state = show(TextRange(27))
        press(Key.DirectionLeft)
        assertEquals(TextRange(11), state.selection)
        press(Key.DirectionLeft)
        assertEquals(TextRange(10), state.selection)
        press(Key.DirectionRight)
        assertEquals(TextRange(11), state.selection)
        press(Key.DirectionRight)
        assertEquals(TextRange(27), state.selection)
    }

    @Test
    fun `a letter typed after a chip lands after its brace, and one typed before it before`() {
        val state = show(TextRange(27))
        field().performTextInput("X")
        assertEquals("Si pedala: {current.temp_c}X e {refuso} fine", state.text.toString())
        state.edit { selection = TextRange(11) }
        compose.waitForIdle()
        field().performTextInput("Y")
        assertEquals("Si pedala: Y{current.temp_c}X e {refuso} fine", state.text.toString())
        assertEquals("Si pedala: Y${pad}la temperatura adesso${pad}X e {refuso} fine", shownText())
    }

    @Test
    fun `a cursor asked for inside an id goes after it, and a letter typed then does not break it`() {
        val state = show(TextRange(0))
        field().performTextInputSelection(TextRange(15))
        compose.waitForIdle()
        assertEquals(TextRange(27), state.selection)
        field().performTextInput("Z")
        assertEquals("Si pedala: {current.temp_c}Z e {refuso} fine", state.text.toString())
        field().performTextInputSelection(TextRange(5, 15))
        compose.waitForIdle()
        assertEquals(TextRange(5, 27), state.selection)
    }

    /** Taps all along the first line, the chip included: none leaves the cursor inside the id. */
    @Test
    fun `a finger never puts the cursor inside an id`() {
        val state = show(TextRange(0))
        val width = field().fetchSemanticsNode().size.width
        val (y, from, step) = with(compose.density) { Triple(32.dp.toPx(), 20.dp.toPx(), 12.dp.toPx()) }
        val landed = mutableSetOf<Int>()
        var x = from
        while (x < width - from) {
            field().performTouchInput { click(Offset(x, y)) }
            // A second tap soon after the first would be a double tap.
            compose.mainClock.advanceTimeBy(1_000)
            compose.waitForIdle()
            val selection = state.selection
            assertTrue("a tap at $x left $selection", selection.collapsed && (selection.start <= 11 || selection.start >= 27))
            landed += selection.start
            x += step
        }
        assertTrue("the taps landed at $landed", 11 in landed && 27 in landed && landed.size >= 6)
        assertEquals(saved, state.text.toString())
    }
}
