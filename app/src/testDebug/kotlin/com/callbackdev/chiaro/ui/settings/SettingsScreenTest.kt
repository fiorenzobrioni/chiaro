package com.callbackdev.chiaro.ui.settings

import android.content.Context
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.R
import com.callbackdev.chiaro.data.AppPalette
import com.callbackdev.chiaro.data.AppSettings
import com.callbackdev.chiaro.ui.theme.ChiaroTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The Settings page as a plain composable (review of 30 ott 2026): what its rows say, what
 * a tap opens, and that the groups stand in the family's order. In `testDebug` like the
 * other screen tests: the Compose rule's activity comes from a debug-only manifest.
 */
@RunWith(RobolectricTestRunner::class)
class SettingsScreenTest {

    @get:Rule
    val compose = createComposeRule()

    private val app: Context = ApplicationProvider.getApplicationContext()

    private var palette: AppPalette? = null
    private var sky: Boolean? = null
    private var resets = 0
    private var credits = 0

    private fun show(settings: AppSettings = AppSettings()) {
        compose.setContent {
            ChiaroTheme(dynamicColor = false) {
                SettingsScreen(
                    settings = settings,
                    actions = SettingsActions(
                        setTemperatureUnit = {},
                        setWindSpeedUnit = {},
                        setPressureUnit = {},
                        setThemeMode = {},
                        setDynamicColor = {},
                        setPalette = { palette = it },
                        setFont = {},
                        setAnimatedSky = { sky = it },
                        setUpdateFrequency = {},
                        setSkyDefaultLead = {},
                        setSkyNotifyOnFail = {},
                        resetToDefaults = { resets++ }
                    ),
                    onBack = {},
                    onOpenGuide = {},
                    onOpenCredits = { credits++ }
                )
            }
        }
    }

    private fun string(id: Int, vararg args: Any) = app.getString(id, *args)

    /** The page is a lazy list: a row is composed only once the list reaches it. */
    private fun scrollTo(text: String) {
        compose.onAllNodes(hasScrollToNodeAction()).onFirst().performScrollToNode(hasText(text))
        compose.waitForIdle()
    }


    @Test
    fun `the palette picker opens from its row and hands the choice back`() {
        show()
        scrollTo(string(R.string.settings_palette))
        compose.onNodeWithText(string(R.string.settings_palette)).performClick()

        compose.onNodeWithText(string(R.string.settings_palette_paper)).assertIsDisplayed()
        compose.onNodeWithText(string(R.string.settings_palette_paper)).performClick()
        assertEquals(AppPalette.PAPER, palette)
    }

    /** The sky has a switch of its own (10 nov 2026): on as shipped, and a tap turns it off. */
    @Test
    fun `the sky has its own switch`() {
        show()
        scrollTo(string(R.string.settings_animated_sky))
        compose.onNodeWithText(string(R.string.settings_animated_sky_note)).assertExists()
        compose.onNodeWithText(string(R.string.settings_animated_sky)).performClick()

        assertEquals(false, sky)
    }

    @Test
    fun `the widgets group names the three widgets and says each keeps its own settings`() {
        show()
        val add = string(
            R.string.settings_widget_add_note,
            string(R.string.widget_now_label),
            string(R.string.widget_window_label),
            string(R.string.widget_text_label)
        )
        scrollTo(add)
        compose.onNodeWithText(add).assertExists()
        scrollTo(string(R.string.settings_widget_change_note))
        compose.onNodeWithText(string(R.string.settings_widget_change_note)).assertExists()
    }

    /** On a window tall enough to hold the whole page, so every header has a position. */
    @Test
    @Config(qualifiers = "w384dp-h4000dp-xhdpi")
    fun `the features come first, then the appearance, then the language and the rest`() {
        show()
        val order = listOf(
            R.string.settings_group_units, R.string.settings_group_updates,
            R.string.settings_group_sky_reminders, R.string.settings_group_widgets,
            R.string.settings_group_appearance, R.string.settings_group_language,
            R.string.settings_privacy, R.string.settings_group_about, R.string.settings_group_credits
        ).map { string(it) }
        val tops = order.map { compose.onNodeWithText(it).fetchSemanticsNode().positionInRoot.y }
        assertEquals(tops.sorted(), tops)
        assertTrue(tops.zipWithNext().all { (a, b) -> a < b })
    }

    @Test
    fun `the reset asks first, then resets once`() {
        show()
        scrollTo(string(R.string.settings_reset))
        compose.onNodeWithText(string(R.string.settings_reset)).performClick()

        compose.onNodeWithText(string(R.string.settings_reset_dialog_title)).assertIsDisplayed()
        assertEquals(0, resets)
        compose.onNodeWithText(string(R.string.settings_reset_confirm)).performClick()
        assertEquals(1, resets)
    }

    @Test
    fun `the credits open from the foot of the page`() {
        show()
        scrollTo(string(R.string.settings_language))
        compose.onNodeWithText(string(R.string.settings_language)).assertExists()
        scrollTo(string(R.string.settings_group_credits))
        compose.onNodeWithText(string(R.string.settings_group_credits)).performClick()
        assertEquals(1, credits)
    }

    /** The credits have a page of their own (25 dic 2026), and every one of them is still on it: the
     * licenses ask for the names, and the row for the way to the source. */
    @Test
    fun `the credits' page names everything that ships and every source`() {
        compose.setContent { ChiaroTheme(dynamicColor = false) { CreditsScreen(font = AppSettings().font, onBack = {}) } }
        listOf(
            R.string.settings_data_source_note, R.string.settings_credit_warnings_note, R.string.settings_credit_awareness_note,
            R.string.settings_credit_radar_note, R.string.settings_credit_radar_europe_note, R.string.settings_credit_map_note,
            R.string.settings_credit_borders_note,
            R.string.settings_credit_constellations_note, R.string.settings_credit_font, R.string.settings_credit_ui_icons_note
        ).forEach { compose.onNodeWithText(string(it)).assertExists().assertHasClickAction() }
    }

    /** 31 dic 2026: the notice Copernicus' licence dictates is long, and whole one tap away: every word of it, and the disclaimer. */
    @Test
    fun `the relief's row is short, and opens on the whole notice`() {
        compose.setContent { ChiaroTheme(dynamicColor = false) { CreditsScreen(font = AppSettings().font, onBack = {}) } }
        val notice = string(R.string.settings_credit_terrain_note)
        compose.onNodeWithText(notice).assertDoesNotExist()
        compose.onNodeWithText(string(R.string.settings_credit_terrain_summary)).performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithText(notice).assertExists()
        compose.onNodeWithText(string(R.string.settings_credit_terrain_open)).assertExists()
        assertTrue("roduced using Copernicus WorldDEM-90 © DLR e.V. 2010-2014 and © Airbus Defence and Space GmbH 2014-2018 provided under COPERNICUS by the European Union and ESA; all rights reserved" in notice)
    }

    /** The promise stands closed, and the whole account is one tap away (25 dic 2026). */
    @Test
    fun `the privacy row opens on what the app sends and to whom`() {
        show()
        scrollTo(string(R.string.settings_privacy_headline))
        compose.onNodeWithText(string(R.string.settings_privacy_summary)).assertExists()
        compose.onNodeWithText(string(R.string.settings_privacy_body)).assertDoesNotExist()
        compose.onNodeWithText(string(R.string.settings_privacy_headline)).performClick()
        compose.waitForIdle()
        compose.onNodeWithText(string(R.string.settings_privacy_body)).assertExists()
    }
}
