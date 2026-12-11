package com.callbackdev.chiaro.ui.places

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.R
import com.callbackdev.chiaro.ui.theme.ChiaroTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The cross that removes a recent search (11 dic 2026). At the end of a list item Material 3
 * 1.5 lays a button out at its own 40dp, where it was held to 48: the touch it answers must
 * still be 48dp wide, and a finger just off the drawing must remove the search, not open it.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "it-w384dp-h832dp-xhdpi")
class RecentSearchRowTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val app: Application = ApplicationProvider.getApplicationContext()

    @Test
    fun `the cross answers a touch 48dp wide, and the row is not opened by it`() {
        val opened = mutableListOf<String>()
        val removed = mutableListOf<String>()
        compose.setContent {
            ChiaroTheme(darkTheme = false, dynamicColor = false) {
                SavedAndRecents(
                    places = emptyList(),
                    recents = listOf("Bergamo"),
                    active = null,
                    onRecent = { opened += it },
                    onRemoveRecent = { removed += it },
                    onClearRecents = {},
                    onSelect = {},
                    onMove = { _, _ -> },
                    onRemove = {}
                )
            }
        }
        val cross = compose.onNodeWithContentDescription(app.getString(R.string.places_recent_remove, "Bergamo"))
        val node = cross.fetchSemanticsNode()
        val least = with(compose.density) { 48.dp.toPx() }
        val touch = node.touchBoundsInRoot
        assertTrue("drawn ${node.boundsInRoot}, touched $touch", touch.width >= least && touch.height >= least)

        // 3dp to the left of the button's own edge.
        cross.performTouchInput { click(Offset(-3.dp.toPx(), centerY)) }
        compose.waitForIdle()
        assertEquals(listOf("Bergamo"), removed)
        assertEquals(emptyList<String>(), opened)
    }
}
