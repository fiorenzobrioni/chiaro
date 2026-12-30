package com.callbackdev.chiaro.ui.alerts

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.data.warnings.PlaceWarningState
import com.callbackdev.chiaro.domain.warnings.AwarenessAnswer
import com.callbackdev.chiaro.domain.warnings.UsAlert
import com.callbackdev.chiaro.domain.warnings.UsAlertAnswer
import com.callbackdev.chiaro.domain.warnings.UsAlertEngine
import com.callbackdev.chiaro.domain.warnings.UsHazard
import com.callbackdev.chiaro.readme.MilanRecording
import com.callbackdev.chiaro.ui.format.LocalClock
import com.callbackdev.chiaro.ui.theme.ChiaroTheme
import com.callbackdev.chiaro.ui.warnings.UsAlertBanner
import java.time.Clock
import java.time.Duration
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The seven alerts of San Francisco on 29 dic 2026 (the committente's phone): on Alerts they were one
 * paragraph at the answer's size, with a dot at the head of a line and «mare mosso a / riva». What is
 * read here is how each text really breaks, on native metrics.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "it-w384dp-h832dp-xhdpi")
class AlertsManyAtOnceTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val now = MilanRecording.now

    private fun alert(event: String, hours: Long = 5) = UsAlert(
        key = event, event = event, kind = UsAlertEngine.kindOf(event), hazard = UsHazard.of(event),
        onset = now, ends = now.plus(Duration.ofHours(hours)), expires = now.plus(Duration.ofHours(hours)), sent = now,
        office = "NWS San Francisco CA", description = null, instruction = null
    )

    private val seven = listOf(
        "High Wind Warning", "Coastal Flood Warning", "High Surf Warning", "Flood Watch",
        "Coastal Flood Advisory", "High Surf Advisory", "Flood Advisory"
    )

    /** Each with hours of its own, as they nearly always are. */
    private val sevenApart = seven.mapIndexed { i, event -> alert(event, hours = 5L + i) }

    private fun page(alerts: List<UsAlert>, fontScale: Float = 1f) {
        val state = MilanRecording.alerts(ApplicationProvider.getApplicationContext()).copy(
            placeName = "San Francisco", warnings = PlaceWarningState.Unavailable, awareness = AwarenessAnswer.NotCovered,
            usAlerts = UsAlertAnswer.Read(alerts, now, stale = false, unread = false)
        )
        compose.setContent {
            val density = LocalDensity.current.density
            CompositionLocalProvider(
                LocalClock provides Clock.fixed(now, state.zone), LocalDensity provides Density(density, fontScale)
            ) {
                ChiaroTheme(dynamicColor = false) {
                    AlertsScreen(
                        state = state,
                        actions = AlertsActions({}, {}, {}, {}, {}, {}, {}, { _, _ -> }),
                        onEdit = {}, onOpenPlaces = {}, onOpenSettings = {}
                    )
                }
            }
        }
    }

    /** Every text on screen that names an alert's class, with its size and the lines it breaks in. */
    private fun drawn(): List<Pair<Float, List<String>>> {
        val nodes = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult), useUnmergedTree = true)
        return nodes.fetchSemanticsNodes().mapNotNull { node ->
            val results = mutableListOf<TextLayoutResult>()
            node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(results)
            val layout = results.firstOrNull() ?: return@mapNotNull null
            val text = layout.layoutInput.text.text
            val lines = (0 until layout.lineCount).map {
                text.substring(layout.getLineStart(it), layout.getLineEnd(it)).replace('\u00A0', ' ').trim()
            }
            (layout.layoutInput.style.fontSize.value to lines)
                .takeIf { Regex("^(Allerta|Preallerta|Attenzione):").containsMatchIn(text) }
        }
    }

    /** No line starts with a dot, and none ends inside a hazard. */
    private fun assertWhole(lines: List<String>) {
        lines.forEach { assertTrue(it, !it.startsWith("·")) }
        lines.dropLast(1).zip(lines.drop(1)).forEach { (line, next) ->
            assertTrue("$line / $next", line.endsWith(",") || line.endsWith(":") || next.first().isUpperCase())
        }
    }

    @Test
    fun `the highest class is the answer, the others stand under it a class a line`() {
        page(seven.map(::alert))
        val texts = drawn()
        assertEquals(
            listOf(
                "Allerta: vento, inondazione costiera, mare mosso a riva",
                "Preallerta: inondazioni",
                "Attenzione: inondazione costiera, mare mosso a riva, inondazioni"
            ),
            texts.map { it.second.joinToString(" ") }
        )
        assertEquals(listOf(24f, 16f, 16f), texts.map { it.first })
        texts.forEach { assertWhole(it.second) }
    }

    @Test
    fun `at a huge type size no word is cut`() {
        page(seven.map(::alert), fontScale = 2f)
        val words = drawn().flatMap { it.second }.flatMap { it.split(' ') }
        assertTrue(words.toString(), words.all { it.trimEnd(',', ':') in Known })
    }

    @Test
    fun `on Today no line starts with a dot or ends inside a hazard`() {
        compose.setContent {
            ChiaroTheme(dynamicColor = false) {
                Column { UsAlertBanner(seven.map(::alert), now, ZoneOffset.UTC, DateTimeFormatter.ofPattern("HH:mm"), onOpen = {}) }
            }
        }
        assertWhole(drawn().single().second)
    }

    private fun todaySays(alerts: List<UsAlert>, detail: String) {
        compose.setContent {
            ChiaroTheme(dynamicColor = false) {
                UsAlertBanner(alerts, now, ZoneOffset.UTC, DateTimeFormatter.ofPattern("HH:mm"), onOpen = {})
            }
        }
        compose.onNodeWithContentDescription(detail, substring = true).assertExists()
    }

    @Test
    fun `on Today the hours are said when every alert shares them`() {
        val until = DateTimeFormatter.ofPattern("HH:mm").format(now.plus(Duration.ofHours(5)).atZone(ZoneOffset.UTC))
        todaySays(seven.map(::alert), "Fino alle $until · National Weather Service")
    }

    @Test
    fun `on Today hours not everybody's carry the name of whose they are`() {
        todaySays(sevenApart, "Allerta: vento, fino alle ")
        val hours = drawn().map { it.second }.single { lines -> lines.any { "fino alle" in it } }
        assertWhole(hours)
        assertEquals("National Weather Service", hours.last())
    }

    @Test
    fun `on Alerts too, over the classes under it`() {
        page(sevenApart)
        val texts = drawn().map { it.second.joinToString(" ") }
        assertEquals("Allerta: vento, inondazione costiera, mare mosso a riva", texts[0])
        assertTrue(texts[1], texts[1].startsWith("Allerta: vento, fino alle "))
        assertEquals("Preallerta: inondazioni", texts[2])
    }

    private companion object {
        val Known = setOf(
            "Allerta", "Preallerta", "Attenzione", "vento", "inondazione", "costiera", "mare", "mosso", "a", "riva", "inondazioni"
        )
    }
}
