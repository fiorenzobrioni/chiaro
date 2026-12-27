package com.callbackdev.chiaro.readme

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.domain.RadarNow
import com.callbackdev.chiaro.domain.RadarReading
import com.callbackdev.chiaro.domain.WmoCode
import com.callbackdev.chiaro.ui.today.Headline
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * A whole image of the radar and the forecast of the same moment, through the app's own road (27 dic 2026): Pisa,
 * dry for every model at 18:00 with a shower on it. The README's radar picture stands on this.
 */
@RunWith(RobolectricTestRunner::class)
class RainSceneTest {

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

    @Test
    fun `a recording with no radar has none, and says nothing of it`() {
        val state = MilanRecording.today(app)
        assertNull(state.report.current.radar)
        assertNull(state.radarView)
        assertNull(state.radarAbsence)
        assertNotNull(state.headline)
    }
}
