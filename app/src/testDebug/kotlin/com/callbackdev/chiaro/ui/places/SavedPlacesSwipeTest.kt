package com.callbackdev.chiaro.ui.places

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import com.callbackdev.chiaro.domain.model.City
import com.callbackdev.chiaro.domain.model.Coordinates
import com.callbackdev.chiaro.domain.settings.TemperatureUnit
import com.callbackdev.chiaro.ui.theme.ChiaroTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * A saved place swiped away (11 dic 2026, when the swipe moved to Material 3 1.5's
 * `onDismiss`): the removal runs once, when the row has left the screen, and the place the
 * undo puts back stands where it was, at rest. The row's swipe is remembered and not saved
 * for that: a saved «swiped away» would bring the row back off the screen, and `onDismiss`
 * would remove it a second time.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "it-w384dp-h832dp-xhdpi")
class SavedPlacesSwipeTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val milan = SavedPlace(City(1, "Milano", "Lombardia", "Italia", Coordinates(45.46, 9.19), "Europe/Rome"), 4.0)
    private val rome = SavedPlace(City(2, "Roma", "Lazio", "Italia", Coordinates(41.89, 12.48), "Europe/Rome"), 12.0)

    private var places by mutableStateOf(listOf(milan, rome))
    private val removed = mutableListOf<RemovedPlace>()

    private fun show() {
        compose.setContent {
            ChiaroTheme(darkTheme = false, dynamicColor = false) {
                SavedAndRecents(
                    places = places,
                    recents = emptyList(),
                    active = null,
                    onRecent = {},
                    onRemoveRecent = {},
                    onClearRecents = {},
                    onSelect = {},
                    onMove = { _, _ -> },
                    onRemove = { memo ->
                        removed += memo
                        places = places.filterNot { it.city.id == memo.city.id }
                    }
                )
            }
        }
        compose.waitForIdle()
    }

    private fun rowLeft(name: String): Float =
        compose.onNodeWithText(name).fetchSemanticsNode().boundsInRoot.left

    @Test
    fun `a row swiped away is removed once, and the undo puts it back at rest`() {
        show()
        assertEquals(0f, rowLeft("Milano"), 0f)

        compose.onNodeWithText("Milano").performTouchInput { swipeLeft() }
        compose.waitForIdle()
        assertEquals(listOf(RemovedPlace(milan.city, index = 0, wasActive = false)), removed)
        compose.onNodeWithText("Milano").assertDoesNotExist()
        assertEquals(0f, rowLeft("Roma"), 0f)

        // The undo: the place back where it was.
        compose.runOnUiThread { places = listOf(milan, rome) }
        compose.waitForIdle()
        assertEquals(0f, rowLeft("Milano"), 0f)
        assertEquals("removed once, not again when it came back", 1, removed.size)
    }

    @Test
    fun `the other way removes too, and a swipe let go early removes nothing`() {
        show()
        compose.onNodeWithText("Roma").performTouchInput { swipeRight() }
        compose.waitForIdle()
        assertEquals(listOf(rome.city.id), removed.map { it.city.id })

        compose.onNodeWithText("Milano").performTouchInput { swipeLeft(startX = centerX, endX = centerX - 20f) }
        compose.waitForIdle()
        assertEquals(1, removed.size)
        assertEquals(0f, rowLeft("Milano"), 0f)
    }

    /** Celsius to everybody, until 23 dic 2026. */
    @Test
    fun `the temperature beside a place is in the reader's unit`() {
        places = listOf(milan.copy(temperatureC = 20.0, unit = TemperatureUnit.FAHRENHEIT), rome)
        show()
        compose.onNodeWithText("68°", useUnmergedTree = true).assertExists()
        compose.onNodeWithText("12°", useUnmergedTree = true).assertExists()
    }
}
