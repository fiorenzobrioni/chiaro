package com.callbackdev.chiaro.ui.sky

import android.content.Context
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.R
import com.callbackdev.chiaro.data.SkySubscription
import com.callbackdev.chiaro.domain.sky.SkyJobCatalog
import com.callbackdev.chiaro.readme.MilanRecording
import com.callbackdev.chiaro.ui.format.LocalClock
import com.callbackdev.chiaro.ui.theme.ChiaroTheme
import java.time.Clock
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * «See that night's sky» under the rows of the calendar ahead (Fase 16, step 16.9): under
 * the events that have a night of their own and under no other, and what the link asks the
 * shell for. A tall window, so the whole page is composed.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "en-rGB-w384dp-h2600dp-xhdpi")
class SkyEventNightLinkTest {

    @get:Rule
    val compose = createComposeRule()

    private val app = ApplicationProvider.getApplicationContext<Context>()
    private val asked = mutableListOf<EventNight>()

    private fun show(): SkyUiState.Content {
        val state = SkyStateBuilder.build(
            city = MilanRecording.city,
            report = MilanRecording.report,
            subscriptions = SkyJobCatalog.defaults.map { SkySubscription(it.id) },
            settings = MilanRecording.settings,
            now = MilanRecording.now
        )
        compose.setContent {
            ChiaroTheme(dynamicColor = false) {
                CompositionLocalProvider(LocalClock provides Clock.fixed(MilanRecording.now, state.zone)) {
                    SkyScreen(
                        state = state,
                        actions = SkyActions({}, {}, { _, _ -> }, {}),
                        onOpenPlaces = {},
                        onOpenSettings = {},
                        onOpenGuide = {},
                        onExploreNight = { asked += it }
                    )
                }
            }
        }
        compose.waitForIdle()
        return state
    }

    /** Opens the page of the row at [index] of the calendar ahead. */
    private fun openPage(name: String) {
        compose.onAllNodes(hasScrollToNodeAction()).onFirst().performScrollToNode(hasText(name))
        compose.onAllNodes(hasText(name) and hasClickAction()).onFirst().performSemanticsAction(SemanticsActions.OnClick)
        compose.waitForIdle()
    }

    private fun name(event: UpcomingEvent) = app.getString(SkyText.nameRes(event.job.id))

    /** On the event's page since 25 dic 2026: under its row until then, the same words three times in
     * six. */
    @Test
    fun `no row of the calendar carries the night, and the page of an event that has one does`() {
        val state = show()
        val first = state.events.first { SkyEventNights.dateOf(it, state.zone) != null && it.sharesNightWith.isEmpty() && it.quarter == null }
        compose.onAllNodes(hasTestTag(EventNightTag)).assertCountEquals(0)
        openPage(name(first))
        compose.onAllNodes(hasTestTag(EventNightTag)).assertCountEquals(1)
        compose.onAllNodes(hasText(app.getString(R.string.sky_event_night))).assertCountEquals(1)
    }

    @Test
    fun `the page of an event that is a date offers no night`() {
        val state = show()
        openPage(name(state.events.first { SkyEventNights.dateOf(it, state.zone) == null && it.quarter == null }))
        compose.onAllNodes(hasTestTag(EventNightTag)).assertCountEquals(0)
    }

    @Test
    fun `the button asks for the explorer on that event's night, on its thing, and closes the page`() {
        val state = show()
        val first = state.events.first { SkyEventNights.dateOf(it, state.zone) != null && it.sharesNightWith.isEmpty() && it.quarter == null }
        openPage(name(first))
        compose.onNode(hasTestTag(EventNightTag)).performSemanticsAction(SemanticsActions.OnClick)
        compose.waitForIdle()
        val expected = SkyEventNights.of(first, state.zone, state.coordinates!!, state.subscribedIds)!!
        assertEquals(listOf(expected), asked)
        assertEquals(SkyEventNights.dateOf(first, state.zone), expected.date)
        assertTrue("a thing to turn to: ${expected.pick}", expected.pick != null && expected.facingDeg != null)
        compose.onAllNodes(hasTestTag(EventNightTag)).assertCountEquals(0)
    }
}
