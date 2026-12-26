package com.callbackdev.chiaro.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getAlignmentLinePosition
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import com.callbackdev.chiaro.data.AppFont
import com.callbackdev.chiaro.ui.icons.ChiaroIcons
import com.callbackdev.chiaro.ui.icons.ConditionGlyph
import com.callbackdev.chiaro.ui.theme.ChiaroTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** What stands side by side on Today stands on one line (review of Today, 24 dic 2026). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class RowAlignmentTest {

    @get:Rule
    val compose = createComposeRule()

    /** In Google Sans a value with letters was a taller line than one of digits: 2dp apart. */
    @Test
    fun `two values side by side share a baseline whatever they are written with`() {
        val values = listOf("94%", "9 hPa", "0 mm")
        compose.setContent {
            ChiaroTheme(dynamicColor = false, font = AppFont.GOOGLE_SANS) {
                Row {
                    values.forEach { value ->
                        MetricTile(
                            icon = ChiaroIcons.humidity,
                            label = "L",
                            value = value,
                            meaning = "m $value",
                            modifier = Modifier.width(120.dp)
                        )
                    }
                }
            }
        }
        compose.waitForIdle()
        val lines = values.map {
            val node = compose.onNodeWithText(it)
            node.getUnclippedBoundsInRoot().top.value + node.getAlignmentLinePosition(FirstBaseline).value
        }
        lines.forEach { assertEquals("the baselines of $values", lines.first(), it, 0.1f) }
        // The meaning under a value starts where the value's line ends: one height for all.
        val feet = values.map { compose.onNodeWithText("m $it").getUnclippedBoundsInRoot().top.value }
        feet.forEach { assertEquals("the lines under $values", feet.first(), it, 0.1f) }
    }

    /** The grid sizes a row by its intrinsic height: the value's line must not count for more there
     * than it takes (`paddingFromBaseline` did, and put 24dp of air in every tile). */
    @Test
    fun `a tile in the grid's row is as tall as the tile alone`() {
        val heights = mutableMapOf<String, Int>()
        compose.setContent {
            ChiaroTheme(dynamicColor = false, font = AppFont.GOOGLE_SANS) {
                Column {
                    @androidx.compose.runtime.Composable
                    fun tile(key: String) = MetricTile(
                        icon = ChiaroIcons.humidity, label = "L", value = "9 hPa", meaning = "m",
                        modifier = Modifier.width(160.dp).onGloballyPositioned { heights[key] = it.size.height }
                    )
                    // Free to be its own height, as the intrinsic question is.
                    Box(Modifier.wrapContentHeight(unbounded = true)) { tile("alone") }
                    Row(Modifier.height(IntrinsicSize.Max)) { tile("row") }
                }
            }
        }
        compose.waitForIdle()
        assertEquals(heights["alone"]!!.toFloat(), heights["row"]!!.toFloat(), 2f)
    }

    /** A verdict under a name (24 dic 2026): one line in the 190dp a 360dp phone gives it, the
     * number whole under the word in the 142 beside the Sky's bell. */
    @Test
    fun `a verdict keeps its number whole, beside the word or under it`() {
        compose.setContent {
            ChiaroTheme(dynamicColor = false, font = AppFont.GOOGLE_SANS) {
                Column {
                    VerdictLine(VerdictKind.UNSTABLE, "Così così", "nuvole 28%, alte", Modifier.width(190.dp).testTag("wide"))
                    VerdictLine(VerdictKind.UNSTABLE, "Così così", "nuvole 28%, alte", Modifier.width(142.dp).testTag("bell"))
                }
            }
        }
        fun height(tag: String) = compose.onNodeWithTag(tag).getUnclippedBoundsInRoot().run { bottom - top }.value
        assertEquals("one line of 20", 20f, height("wide"), 2f)
        assertEquals("two lines, 20 and 16", 36f, height("bell"), 3f)
    }

    /** With or without a chance to print, a day's row is one height. */
    @Test
    fun `a dry day's row is as tall as a wet one's`() {
        val heights = mutableMapOf<String?, Int>()
        compose.setContent {
            ChiaroTheme(dynamicColor = false) {
                Column {
                    listOf(null, "88%").forEach { chance ->
                        DayRow(
                            dayLabel = "Mar",
                            condition = ConditionGlyph(3),
                            rainPct = 88,
                            rainLabel = chance,
                            lowC = 6.0, highC = 10.0, lowLabel = "6°", highLabel = "10°",
                            scaleLowC = 2.0, scaleHighC = 12.0,
                            phases = emptyList(),
                            description = "Mar",
                            rainLine = true,
                            ribbon = false,
                            modifier = Modifier.onGloballyPositioned { heights[chance] = it.size.height }
                        )
                    }
                }
            }
        }
        compose.waitForIdle()
        assertEquals(heights["88%"]!!.toFloat(), heights[null]!!.toFloat(), 1f)
    }

    /** 26 dic 2026: the gale's mark on the chance's line, alone or after «100%», moves nothing. */
    @Test
    fun `a gale's mark keeps the row's height and its bar`() {
        val heights = mutableMapOf<String, Int>()
        compose.setContent {
            ChiaroTheme(dynamicColor = false) {
                Column {
                    listOf(Triple("a", "88%", false), Triple("b", null, true), Triple("c", "100%", true)).forEach { (row, chance, gale) ->
                        DayRow(
                            dayLabel = "Mar",
                            condition = ConditionGlyph(3),
                            rainPct = 88,
                            rainLabel = chance,
                            lowC = 6.0, highC = 10.0, lowLabel = "6$row", highLabel = "10°",
                            scaleLowC = 2.0, scaleHighC = 12.0,
                            phases = emptyList(),
                            description = "Mar",
                            rainLine = true,
                            gale = gale,
                            ribbon = false,
                            modifier = Modifier.onGloballyPositioned { heights[row] = it.size.height }
                        )
                    }
                }
            }
        }
        compose.waitForIdle()
        listOf("b", "c").forEach { row ->
            assertEquals(heights["a"]!!.toFloat(), heights[row]!!.toFloat(), 1f)
            assertEquals(
                compose.onNodeWithText("6a").getUnclippedBoundsInRoot().right.value,
                compose.onNodeWithText("6$row").getUnclippedBoundsInRoot().right.value, 0.5f
            )
        }
    }
}
