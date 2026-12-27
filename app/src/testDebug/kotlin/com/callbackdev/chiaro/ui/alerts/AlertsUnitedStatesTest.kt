package com.callbackdev.chiaro.ui.alerts

import android.content.Context
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.R
import com.callbackdev.chiaro.data.warnings.PlaceWarningState
import com.callbackdev.chiaro.domain.warnings.AwarenessAnswer
import com.callbackdev.chiaro.domain.warnings.UsAlert
import com.callbackdev.chiaro.domain.warnings.UsAlertAnswer
import com.callbackdev.chiaro.domain.warnings.UsAlertEngine
import com.callbackdev.chiaro.domain.warnings.UsHazard
import com.callbackdev.chiaro.domain.warnings.WarningLevel
import com.callbackdev.chiaro.readme.MilanRecording
import com.callbackdev.chiaro.ui.format.LocalClock
import com.callbackdev.chiaro.ui.theme.ChiaroTheme
import com.callbackdev.chiaro.ui.warnings.UsAlertBanner
import com.callbackdev.chiaro.ui.warnings.UsAlertSheetBody
import java.time.Clock
import java.time.Duration
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Alerts for a place in the United States (27 dic 2026): who answers, and what an absence may say. */
@RunWith(RobolectricTestRunner::class)
class AlertsUnitedStatesTest {

    @get:Rule
    val compose = createComposeRule()

    private val app: Context = ApplicationProvider.getApplicationContext()
    private val now = MilanRecording.now

    private fun alert(event: String) = UsAlert(
        key = event, event = event, kind = UsAlertEngine.kindOf(event), hazard = UsHazard.of(event),
        onset = now, ends = now.plus(Duration.ofHours(5)), expires = now.plus(Duration.ofHours(5)), sent = now,
        office = "NWS New York NY", description = null, instruction = null
    )

    private fun read(vararg events: String, stale: Boolean = false, unread: Boolean = false) =
        UsAlertAnswer.Read(events.map(::alert), now, stale, unread)

    private fun show(answer: UsAlertAnswer) {
        val state = MilanRecording.alerts(app).copy(
            placeName = "New York", warnings = PlaceWarningState.Unavailable, awareness = AwarenessAnswer.NotCovered, usAlerts = answer
        )
        compose.setContent {
            CompositionLocalProvider(LocalClock provides Clock.fixed(now, state.zone)) {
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

    private fun exists(id: Int) = compose.onNodeWithText(app.getString(id), useUnmergedTree = true).assertExists()

    @Test
    fun `an alert in force is the answer, under the service's name`() {
        show(read("High Wind Watch", "Flood Watch"))
        compose.onNodeWithText("High Wind Watch · Flood Watch", useUnmergedTree = true).assertExists()
        exists(R.string.us_alert_issuer)
        compose.onAllNodesWithText(app.getString(R.string.warning_card_unavailable), useUnmergedTree = true).assertCountEquals(0)
        // The switch speaks of this service, not of a bulletin.
        compose.onAllNodes(hasScrollToNodeAction()).onFirst()
            .performScrollToNode(hasText(app.getString(R.string.us_alert_switch_desc), substring = true))
    }

    @Test
    fun `none in force is said of a whole and recent look`() {
        show(read())
        exists(R.string.us_alert_none)
    }

    @Test
    fun `an old look does not say none`() {
        show(read(stale = true))
        exists(R.string.us_alert_stale)
        compose.onAllNodesWithText(app.getString(R.string.us_alert_none), useUnmergedTree = true).assertCountEquals(0)
    }

    @Test
    fun `nor does one that could not be read`() {
        show(read(unread = true))
        exists(R.string.us_alert_unread)
        compose.onAllNodesWithText(app.getString(R.string.us_alert_none), useUnmergedTree = true).assertCountEquals(0)
    }

    /** 27 dic 2026: a yellow that read beside a red that did not was the whole answer. */
    @Test
    fun `beside an alert that reads, one that does not is said`() {
        show(read("Wind Advisory", unread = true))
        compose.onNodeWithText("Wind Advisory", useUnmergedTree = true).assertExists()
        exists(R.string.us_alert_unread_some)
    }

    private fun sheet(vararg events: String, stale: Boolean = false, unread: Boolean = false) = compose.setContent {
        ChiaroTheme(dynamicColor = false) {
            UsAlertSheetBody(
                "New York", events.map(::alert), now, now, ZoneOffset.UTC, DateTimeFormatter.ofPattern("HH:mm"), unread, stale
            )
        }
    }

    private fun absent(id: Int) = compose.onAllNodesWithText(app.getString(id), useUnmergedTree = true).assertCountEquals(0)

    @Test
    fun `the sheet says there is one more`() {
        sheet("Wind Advisory", unread = true)
        exists(R.string.us_alert_sheet_unread_some)
        absent(R.string.us_alert_none)
    }

    @Test
    fun `the sheet does not say none of an answer it could not read`() {
        sheet(unread = true)
        exists(R.string.us_alert_sheet_unread_all)
        absent(R.string.us_alert_none)
    }

    @Test
    fun `nor of an old one`() {
        sheet(stale = true)
        exists(R.string.us_alert_stale)
        absent(R.string.us_alert_none)
    }

    @Test
    fun `on Today an answer nothing could be read of has a card, with no class`() {
        compose.setContent {
            ChiaroTheme(dynamicColor = false) {
                UsAlertBanner(emptyList(), now, ZoneOffset.UTC, DateTimeFormatter.ofPattern("HH:mm"), onOpen = {})
            }
        }
        compose.onNodeWithContentDescription(
            app.getString(R.string.us_alert_unread) + ". " + app.getString(R.string.us_alert_issuer)
        ).assertExists()
    }

    @Test
    fun `the bar carries the highest class`() {
        assertEquals(WarningLevel.ORANGE, warningInBar(read("High Wind Watch", "Dense Fog Advisory")))
        assertNull(warningInBar(read()))
        assertNull(warningInBar(UsAlertAnswer.NotCovered))
    }
}
