package com.callbackdev.chiaro.ui

import android.content.Context
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.R
import com.callbackdev.chiaro.domain.RadarArea
import com.callbackdev.chiaro.domain.RadarMosaic
import com.callbackdev.chiaro.domain.RadarRoad
import com.callbackdev.chiaro.readme.RainScene
import com.callbackdev.chiaro.ui.theme.ChiaroTheme
import com.callbackdev.chiaro.ui.today.DataFooter
import com.callbackdev.chiaro.ui.today.RadarCredit
import com.callbackdev.chiaro.ui.today.RadarView
import java.time.Instant
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/** Whose the radar's image is, where it is met (31 dic 2026): each of the two mosaics has its own names, and OpenStreetMap's are asked for by its licence. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class RadarCreditTest {

    @get:Rule
    val compose = createComposeRule()

    private val app: Context = ApplicationProvider.getApplicationContext()
    private val timeFmt = DateTimeFormatter.ofPattern("HH:mm")

    @Test
    fun `the page of an image of Europe names EUMETNET and OpenStreetMap, and no map of the Protezione Civile`() {
        compose.setContent { ChiaroTheme(dynamicColor = false) { RadarCredit(RadarRoad.SERVICE, RadarMosaic.EUROPE) } }
        compose.onNodeWithText(app.getString(R.string.radar_credit_europe) + "\n" + app.getString(R.string.radar_map_credit_europe)).assertExists()
        compose.onNodeWithText(app.getString(R.string.radar_site_open)).assertDoesNotExist()
    }

    @Test
    fun `today's foot says whose the image over the hours is`() {
        val scene = RainScene.today(app)
        val at: Instant = scene.report.current.radar!!.at
        val dry = scene.report.copy(current = scene.report.current.copy(radar = null))
        val europe = RadarArea(at, 5, FloatArray(25), 1.0, -1.0, -4.0, 4.0, mosaic = RadarMosaic.EUROPE, squareKm = 2)
        val abroad = scene.copy(report = dry, radarView = RadarView.whatever(europe))
        compose.setContent { ChiaroTheme(dynamicColor = false) { DataFooter(abroad, timeFmt) } }
        val hour = LocalDateTime.ofInstant(at, abroad.zone).format(timeFmt)
        compose.onNodeWithText(app.getString(R.string.today_radar_source_europe, hour), substring = true).assertExists()
        compose.onNodeWithText(app.getString(R.string.today_radar_source, hour), substring = true).assertDoesNotExist()
    }
}
