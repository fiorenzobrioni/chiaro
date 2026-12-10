package com.callbackdev.chiaro.ui.sky

import android.content.Context
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.R
import com.callbackdev.chiaro.data.SkySubscription
import com.callbackdev.chiaro.domain.sky.SkyJobCatalog
import com.callbackdev.chiaro.readme.MilanRecording
import com.callbackdev.chiaro.ui.format.LocalClock
import com.callbackdev.chiaro.ui.theme.ChiaroTheme
import java.time.Clock
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The verdicts refused for the data's age (review of the Sky screen, 22 ott 2026): the rows
 * keep the moment and its time and carry no «?», and each section says the reason once,
 * with the data's real age. A tall window, so the whole page is composed.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "en-rGB-w384dp-h2600dp-xhdpi")
class SkyStaleVerdictsTest {

    @get:Rule
    val compose = createComposeRule()

    private val app = ApplicationProvider.getApplicationContext<Context>()

    private fun show(at: Instant) {
        val state = SkyStateBuilder.build(
            city = MilanRecording.city,
            report = MilanRecording.report,
            subscriptions = SkyJobCatalog.defaults.map { SkySubscription(it.id) },
            settings = MilanRecording.settings,
            now = at
        )
        compose.setContent {
            ChiaroTheme(dynamicColor = false) {
                CompositionLocalProvider(LocalClock provides Clock.fixed(at, state.zone)) {
                    SkyScreen(
                        state = state,
                        actions = SkyActions({}, {}, { _, _ -> }, {}),
                        onOpenPlaces = {},
                        onOpenSettings = {},
                        onOpenGuide = {}
                    )
                }
            }
        }
        compose.waitForIdle()
    }

    private fun count(text: String, substring: Boolean = false): Int =
        compose.onAllNodes(hasText(text, substring = substring), useUnmergedTree = true).fetchSemanticsNodes().size

    @Test
    fun `with an old forecast no row says «not sure yet», and each section says the age once`() {
        // The recording's evening: the forecast of 09:35 is 9 h 25 old, past the two hours
        // the default interval allows, so every verdict is refused for its age.
        show(MilanRecording.night)
        assertEquals("no «?» chip on a row", 0, count(app.getString(R.string.verdict_unknown), substring = true))
        assertEquals("no «too old» on a row", 0, count(app.getString(R.string.sky_unknown_stale), substring = true))
        val note = app.getString(
            R.string.sky_verdicts_stale_note, app.resources.getQuantityString(R.plurals.freshness_hours_ago, 9, 9)
        )
        assertEquals("once under the moments, once under the calendar: $note", 2, count(note))
        // The moments and their times are still there: the phone computes them on its own.
        assertTrue(count(app.getString(R.string.sky_name_sun_rise)) >= 1)
        assertTrue(count("07:34") >= 1)
    }

    /** The guide's row at the foot of the page (review of the Sky screen, 22 ott 2026), under the calendar. */
    @Test
    fun `the guide's row stands under the calendar ahead, at the end of the page`() {
        show(MilanRecording.now)
        val guide = compose.onNode(hasText(app.getString(R.string.sky_guide_entry_title)), useUnmergedTree = true)
            .fetchSemanticsNode().boundsInRoot.top
        val calendar = compose.onNode(hasText(app.getString(R.string.sky_section_events)), useUnmergedTree = true)
            .fetchSemanticsNode().boundsInRoot.top
        assertTrue("the guide ($guide) under the calendar's title ($calendar)", guide > calendar)
    }

    @Test
    fun `with a fresh forecast the chips are there and no section says the age`() {
        show(MilanRecording.now)
        // Whatever the day's verdicts are (the recording of 23 nov 2026 has «So-so» and «No
        // chance», no «Great»), they are on their rows.
        val chips = listOf(R.string.verdict_pass, R.string.verdict_unstable, R.string.verdict_fail)
            .sumOf { count(app.getString(it), substring = true) }
        assertTrue("the verdicts' chips ($chips)", chips >= 1)
        assertEquals(0, count(": the verdicts wait", substring = true))
        assertEquals(0, count(app.getString(R.string.sky_verdicts_no_data_note)))
    }
}
