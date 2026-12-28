package com.callbackdev.chiaro.readme

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.R
import com.callbackdev.chiaro.domain.RadarHour
import com.callbackdev.chiaro.domain.RadarNow
import com.callbackdev.chiaro.domain.RadarReading
import com.callbackdev.chiaro.domain.WmoCode
import com.callbackdev.chiaro.domain.model.City
import com.callbackdev.chiaro.domain.settings.UnitSettings
import com.callbackdev.chiaro.ui.theme.ChiaroTheme
import com.callbackdev.chiaro.ui.today.Headline
import com.callbackdev.chiaro.ui.today.RadarAsks
import com.callbackdev.chiaro.ui.today.RadarHere
import com.callbackdev.chiaro.ui.today.RadarPage
import com.callbackdev.chiaro.ui.today.RadarView
import com.callbackdev.chiaro.ui.today.TodayPage
import com.callbackdev.chiaro.ui.today.TodayUiState
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/**
 * A whole image of the radar and the forecast of the same moment, through the app's own road (27 dic 2026): Pisa,
 * dry for every model at 18:00 with a shower on it. The README's radar picture stands on this.
 */
@RunWith(RobolectricTestRunner::class)
class RainSceneTest {

    @get:Rule
    val compose = createComposeRule()

    private val app: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun `the forecast had it dry, the radar sees the rain, and the page says so`() {
        assertEquals("Pisa", RainScene.city.name)
        assertTrue(!WmoCode.isPrecipitation(RainScene.report.current.condition.wmoCode))
        val state = RainScene.today(app)
        assertEquals(RadarReading.Effect.RAIN, state.report.current.radar?.effect)
        assertTrue(WmoCode.isPrecipitation(state.report.current.condition.wmoCode))
        assertTrue("${state.headline}", state.headline is Headline.RadarRain)
        val view = checkNotNull(state.radarView)
        assertTrue(view.around.here)
        assertTrue(view.area.hasRain())
        assertTrue((0 until view.area.size).any { row -> (0 until view.area.size).any { view.area.rainAt(row, it) > RadarNow.WET_MM_PER_HOUR * 20 } })
    }

    /** 27 dic 2026: the way to the platform's own map, on the rain the app reads and with no place in the address. */
    @Test
    fun `the page's foot opens the whole of Italy, and says nothing of where the reader is`() {
        val state = RainScene.today(app)
        compose.setContent {
            ChiaroTheme(dynamicColor = false) {
                RadarPage(
                    checkNotNull(state.radarView), "Rain nearby", state.report.current.condition.wmoCode, state.zone,
                    DateTimeFormatter.ofPattern("HH:mm"), hourOf = { emptyFlow() }
                )
            }
        }
        compose.onNodeWithText(app.getString(R.string.radar_site_open)).performScrollTo().performClick()
        val opened = shadowOf(app as Application).nextStartedActivity
        assertEquals(Intent.ACTION_VIEW, opened.action)
        assertEquals("https://radar.protezionecivile.it/?productType=SRI", opened.dataString)
    }

    /** From Today to the hour before: the card opens the page, and the tap asks for the images of this place. */
    @Test
    fun `the last hour is asked for the place the page is of`() {
        val state = RainScene.today(app)
        val asked = mutableListOf<Pair<City, RadarHour>>()
        compose.setContent {
            ChiaroTheme(dynamicColor = false) {
                TodayPage(
                    state = state, title = state.city.name, isGps = false, dots = null, units = UnitSettings(), locating = false,
                    guideCardVisible = false, onRefresh = {}, onOpenPlaces = {}, onOpenSettings = {}, onOpenGuide = {},
                    onDismissGuideCard = {}, isCurrent = true, onCanvasBehindBar = {},
                    radar = RadarAsks(hour = { city, hour -> asked += city to hour; flowOf(hour.settle()) })
                )
            }
        }
        val card = app.getString(R.string.radar_here_rain)
        compose.onAllNodes(hasScrollToNodeAction()).onFirst().performScrollToNode(hasText(card))
        compose.onNodeWithText(card).performClick()
        compose.onNodeWithText(app.getString(R.string.radar_hour_show)).performScrollTo().performClick()
        compose.waitForIdle()
        val (city, hour) = asked.single()
        assertEquals(RainScene.city, city)
        assertEquals(checkNotNull(state.radarView).area, hour.last)
        compose.onNodeWithText(app.getString(R.string.radar_hour_failed)).assertExists()
    }

    @Test
    fun `a recording with no radar has none, and says nothing of it`() {
        val state = MilanRecording.today(app)
        assertNull(state.report.current.radar)
        assertNull(state.radarView)
        assertNull(state.radarHere)
        assertNotNull(state.headline)
    }

    @androidx.compose.runtime.Composable
    private fun Today(state: TodayUiState.Content, radar: RadarAsks = RadarAsks()) = ChiaroTheme(dynamicColor = false) {
        TodayPage(
            state = state, title = state.city.name, isGps = false, dots = null, units = UnitSettings(), locating = false,
            guideCardVisible = false, onRefresh = {}, onOpenPlaces = {}, onOpenSettings = {}, onOpenGuide = {},
            onDismissGuideCard = {}, isCurrent = true, onCanvasBehindBar = {}, radar = radar
        )
    }

    /** 28 dic 2026: with no rain nearby there is no card, and the row under the details still opens the radar. */
    @Test
    fun `on a dry day the row under the details opens the radar's page, which asks for the whole image`() {
        val rain = RainScene.today(app)
        val dry = com.callbackdev.chiaro.domain.RadarArea(rain.radarView!!.area.at, 51, FloatArray(51 * 51), 0.5, -0.5, -25.0, 25.0)
        val state = rain.copy(radarView = null, radarHere = RadarHere(null, RadarView.whatever(dry), wet = false))
        val pages = mutableListOf<Boolean>()
        compose.setContent { Today(state, RadarAsks(onPage = { _, open -> pages += open })) }
        val row = app.getString(R.string.radar_row_title)
        compose.onAllNodes(hasScrollToNodeAction()).onFirst().performScrollToNode(hasText(row))
        compose.onNodeWithText(row).performClick()
        compose.waitForIdle()
        assertEquals(listOf(true), pages)
        compose.onNodeWithText(app.getString(R.string.radar_hour_show)).assertExists()
    }

    /** 28 dic 2026: the card that came in over the reader pushed down what they were reading. */
    @Test
    fun `a section that comes in above does not move the page`() {
        val state = RainScene.today(app)
        var shown by mutableStateOf(state.copy(radarView = null))
        compose.setContent { Today(shown) }
        val title = app.getString(R.string.section_details)
        compose.onAllNodes(hasScrollToNodeAction()).onFirst().performScrollToNode(hasText(title))
        compose.waitForIdle()
        val before = compose.onNodeWithText(title).fetchSemanticsNode().positionInRoot.y
        shown = state
        compose.waitForIdle()
        assertEquals(before, compose.onNodeWithText(title).fetchSemanticsNode().positionInRoot.y, 1f)
    }
}
