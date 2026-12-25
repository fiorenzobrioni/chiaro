package com.callbackdev.chiaro.ui.guide

import android.content.Context
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.R
import com.callbackdev.chiaro.ui.theme.ChiaroTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * The guide in chapters (25 dic 2026): it opens on their titles, each closed, and a tap on one
 * leaves the others as they were.
 */
@RunWith(RobolectricTestRunner::class)
class GuideScreenTest {

    @get:Rule
    val compose = createComposeRule()

    private val app: Context = ApplicationProvider.getApplicationContext()
    private var skyGuide = 0

    private val chapters = listOf(
        R.string.guide_today_title, R.string.guide_sky_title, R.string.guide_alerts_title, R.string.guide_places_title,
        R.string.guide_widgets_title, R.string.guide_settings_title, R.string.guide_data_title
    )

    private fun show() {
        compose.setContent {
            ChiaroTheme(dynamicColor = false) { GuideRoute(onBack = {}, onOpenSkyGuide = { skyGuide++ }) }
        }
        compose.waitForIdle()
    }

    /** A tab of the map can have a chapter's name, and is no door. */
    private fun chapter(title: Int) = compose.onNode(hasText(app.getString(title)) and hasClickAction())

    private fun body(text: Int) = compose.onNodeWithText(app.getString(text))

    @Test
    fun `it opens on the map and seven closed chapters, each a heading`() {
        show()
        body(R.string.guide_map_title).assertExists()
        chapters.forEach {
            chapter(it).performScrollTo().assert(isHeading()).assert(SemanticsMatcher.keyIsDefined(SemanticsActions.Expand))
        }
        body(R.string.guide_today_p1).assertDoesNotExist()
        body(R.string.guide_data_p1).assertDoesNotExist()
    }

    @Test
    fun `a chapter opens and closes, and the others stay as they were`() {
        show()
        chapter(R.string.guide_today_title).performSemanticsAction(SemanticsActions.Expand)
        chapter(R.string.guide_data_title).performSemanticsAction(SemanticsActions.Expand)
        body(R.string.guide_data_p1).assertExists()
        chapter(R.string.guide_data_title).performSemanticsAction(SemanticsActions.Collapse)
        body(R.string.guide_data_p1).assertDoesNotExist()
        body(R.string.guide_today_p1).assertExists()
    }

    /** What the licenses and MeteoAlarm's terms ask to be said is still in the chapter on Alerts. */
    @Test
    fun `the Alerts chapter names its two sources, and the Sky's opens the guide to the events`() {
        show()
        chapter(R.string.guide_alerts_title).performSemanticsAction(SemanticsActions.Expand)
        body(R.string.guide_alerts_official_credit).assertExists()
        body(R.string.guide_alerts_awareness_credit).assertExists()
        chapter(R.string.guide_sky_title).performSemanticsAction(SemanticsActions.Expand)
        body(R.string.guide_sky_events_action).performScrollTo().performSemanticsAction(SemanticsActions.OnClick)
        assertEquals(1, skyGuide)
    }
}
