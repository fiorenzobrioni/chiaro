package com.callbackdev.chiaro.widget

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithText
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.readme.MilanRecording
import com.callbackdev.chiaro.ui.theme.ChiaroTheme
import com.callbackdev.chiaro.ui.today.SkySnapshot
import com.callbackdev.chiaro.ui.theme.WidgetCardColor
import com.callbackdev.chiaro.ui.theme.WidgetFinish
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The «Finish» group of a widget's settings (DESIGN §2.7), as a plain composable: the four
 * tiles, what a touch picks, and how they stand. In `testDebug` like the other screen tests:
 * the Compose rule's activity comes from a debug-only manifest.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w384dp-h832dp-xhdpi")
class WidgetFinishSectionTest {

    @get:Rule
    val compose = createComposeRule()

    private var look by mutableStateOf(WidgetLook(background = WidgetBackground.COLOR, cardColor = WidgetCardColor.GREEN))

    private val names = listOf("Flat", "Glow", "Glass", "Aurora")

    /** The group as the settings page lays it: the screen's width less the group's margins. */
    private fun show(screen: Dp, sky: SkySnapshot? = null, window: Boolean = false) {
        compose.setContent {
            ChiaroTheme(dynamicColor = false) {
                Box(Modifier.width(screen - 32.dp)) {
                    FinishSection(look, app = null, sky = sky, window = window, onPick = { look = it })
                }
            }
        }
        compose.waitForIdle()
    }

    private fun tops() = names.map { compose.onNodeWithText(it).getUnclippedBoundsInRoot().top }

    @Test
    fun `a finish is picked from its tile, on whichever ground, and the ground is kept`() {
        look = WidgetLook(background = WidgetBackground.DARK, opacityPct = 40)
        show(384.dp)
        compose.onNodeWithText("Flat").assertIsSelected()
        compose.onNodeWithText("Aurora").performClick()
        assertEquals(WidgetFinish.AURORA, look.finish)
        compose.onNodeWithText("Aurora").assertIsSelected()
        compose.onNodeWithText("Flat").assertIsNotSelected()
        // The finish is the ground's, not the background's: the ground and its opacity stay.
        assertEquals(WidgetBackground.DARK, look.background)
        assertEquals(40, look.opacityPct)
        compose.onNodeWithText("Glass").performClick()
        assertEquals(WidgetFinish.GLASS, look.finish)
    }

    /**
     * The sky takes a finish since 5 dic 2026 (DESIGN §2.8): the flat sky, the glow and the glass,
     * no aurora; one kept from another ground reads as the flat sky, and a pick keeps the sky.
     */
    @Test
    fun `on the sky three finishes are offered, and an aurora kept from a colour reads as the flat sky`() {
        val sky = checkNotNull(MilanRecording.widget(ApplicationProvider.getApplicationContext(), WidgetKind.NOW).content).sky
        look = WidgetLook(background = WidgetBackground.SKY, finish = WidgetFinish.AURORA, opacityPct = 80)
        show(360.dp, sky)
        compose.onAllNodesWithText("Aurora").assertCountEquals(0)
        compose.onNodeWithText("Flat").assertIsSelected()
        val tops = listOf("Flat", "Glow", "Glass").map { compose.onNodeWithText(it).getUnclippedBoundsInRoot().top }
        assertEquals(1, tops.toSet().size)
        compose.onNodeWithText("Glow").performClick()
        assertEquals(WidgetFinish.GLOW, look.finish)
        assertEquals(WidgetBackground.SKY, look.background)
        assertEquals(80, look.opacityPct)
        compose.onNodeWithText("Glow").assertIsSelected()
    }

    /**
     * The window (5 dic 2026, DESIGN §2.8): flat and Glass, the thread over its picture; a glow
     * stored on it reads as flat, and a pick keeps the rest of the look.
     */
    @Test
    fun `on the window two finishes are offered, flat and glass`() {
        val sky = checkNotNull(MilanRecording.widget(ApplicationProvider.getApplicationContext(), WidgetKind.WINDOW).content).sky
        look = WidgetLook(finish = WidgetFinish.GLOW)
        show(360.dp, sky, window = true)
        compose.onAllNodesWithText("Glow").assertCountEquals(0)
        compose.onAllNodesWithText("Aurora").assertCountEquals(0)
        compose.onNodeWithText("Flat").assertIsSelected()
        compose.onNodeWithText("Glass").performClick()
        assertEquals(WidgetFinish.GLASS, look.finish)
        compose.onNodeWithText("Glass").assertIsSelected()
    }

    @Test
    fun `the four finishes stand in one row on a 360dp phone`() {
        show(360.dp)
        assertEquals(1, tops().toSet().size)
    }

    @Test
    @Config(qualifiers = "en-rGB-w384dp-h832dp-xhdpi", fontScale = 2f)
    fun `at twice the text size the four finishes are two over two, never three and one`() {
        show(384.dp)
        val tops = tops()
        assertEquals(tops[0], tops[1])
        assertEquals(tops[2], tops[3])
        assertTrue(tops[2] > tops[0])
    }
}
