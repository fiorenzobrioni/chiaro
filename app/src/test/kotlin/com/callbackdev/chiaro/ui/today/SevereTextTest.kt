package com.callbackdev.chiaro.ui.today

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.domain.AlertEngine
import com.callbackdev.chiaro.domain.ConditionWord
import com.callbackdev.chiaro.domain.settings.UnitSettings
import com.callbackdev.chiaro.domain.settings.WindSpeedUnit
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The severe hour's sentence in words, for the one bucket that carries a number (14.7, 27 Oct
 * 2026): the gale says its strongest gust in the reader's unit and the hour it starts; the
 * storm says only its hour, as before.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "it")
class SevereTextTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val timeFmt: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    private val midnight: LocalDateTime = LocalDateTime.of(2025, 12, 24, 0, 0)

    private fun text(headline: Headline, units: UnitSettings = UnitSettings(), brief: Boolean = false) =
        HeadlineText.of(context, headline, timeFmt, units, brief = brief)

    @Test
    fun `the gale says its strongest gust and its hour, in the reader's unit`() {
        val bora = Headline.Severe(AlertEngine.SevereBucket.WIND, midnight, gustKph = 112.0)
        assertEquals("Raffiche fino a 112 km/h verso le 00:00", text(bora))
        assertEquals("Raffiche fino a 70 mph verso le 00:00", text(bora, UnitSettings(windSpeed = WindSpeedUnit.MPH)))
        // The units of 14.9: whole metres a second and knots; Beaufort the force and the
        // Italian scale's word, inside the same sentence.
        assertEquals("Raffiche fino a 31 m/s verso le 00:00", text(bora, UnitSettings(windSpeed = WindSpeedUnit.M_S)))
        assertEquals("Raffiche fino a 60 kn verso le 00:00", text(bora, UnitSettings(windSpeed = WindSpeedUnit.KNOTS)))
        assertEquals(
            "Raffiche fino a 11 Bft (fortunale) verso le 00:00",
            text(bora, UnitSettings(windSpeed = WindSpeedUnit.BEAUFORT))
        )
        // The widgets' brief register is the same sentence: a gale has no shorter form.
        assertEquals("Raffiche fino a 112 km/h verso le 00:00", text(bora, brief = true))
    }

    @Test
    fun `without a number the gale still names its hour`() {
        assertEquals(
            "Raffiche forti verso le 00:00",
            text(Headline.Severe(AlertEngine.SevereBucket.WIND, midnight, gustKph = null))
        )
    }

    @Test
    fun `the storm says its hour as before`() {
        assertEquals(
            "Temporale verso le 00:00",
            text(Headline.Severe(AlertEngine.SevereBucket.THUNDER, midnight))
        )
    }

    /** 13 dic 2026: a storm hour with no rain in the word its icon and the notification use. */
    @Test
    fun `a storm hour with no rain is said as possible`() {
        val possible = Headline.Severe(AlertEngine.SevereBucket.THUNDER, midnight, word = ConditionWord.THUNDERSTORM_POSSIBLE)
        assertEquals("Temporali possibili verso le 00:00", text(possible))
        assertEquals("Temporali possibili verso le 00:00", text(possible, brief = true))
    }

    /** 13 dic 2026: a hazard under way says when it ends, in both registers. */
    @Test
    fun `a hazard under way says when it ends, or where the window does`() {
        val storm = Headline.Severe(AlertEngine.SevereBucket.THUNDER, midnight, ongoing = true)
        assertEquals("Temporale fino alle 00:00 circa", text(storm))
        assertEquals("Temporale fino alle 00:00 circa", text(storm, brief = true))
        assertEquals("Temporale almeno fino alle 00:00", text(storm.copy(lasting = true)))
        assertEquals("Temporali possibili fino alle 00:00 circa", text(storm.copy(word = ConditionWord.THUNDERSTORM_POSSIBLE)))
        assertEquals(
            "Pioggia forte fino alle 00:00 circa",
            text(Headline.Severe(AlertEngine.SevereBucket.RAIN, midnight, ongoing = true))
        )
        assertEquals(
            "Neve fitta almeno fino alle 00:00",
            text(Headline.Severe(AlertEngine.SevereBucket.SNOW, midnight, ongoing = true, lasting = true))
        )
        assertEquals(
            "Pioggia che gela fino alle 00:00 circa: strade e marciapiedi ghiacciati",
            text(Headline.Severe(AlertEngine.SevereBucket.ICE, midnight, ongoing = true))
        )
        val gale = Headline.Severe(AlertEngine.SevereBucket.WIND, midnight, gustKph = 92.0, ongoing = true)
        assertEquals("Raffiche fino a 92 km/h, in calo verso le 00:00", text(gale))
        assertEquals("Raffiche fino a 92 km/h, ancora alle 00:00", text(gale.copy(lasting = true)))
    }

    /** 25 dic 2026: freezing drizzle in the word its icon and the notification use, ahead, under
     * way and taking over a gale. 26 dic 2026: «che gela», a possibility while it is ahead, and on
     * the page what to do with it. */
    @Test
    fun `freezing drizzle is said as drizzle`() {
        val ice = Headline.Severe(AlertEngine.SevereBucket.ICE, midnight, word = ConditionWord.FREEZING_DRIZZLE)
        assertEquals("Possibile pioviggine che gela verso le 00:00: strade e marciapiedi ghiacciati", text(ice))
        assertEquals("Forse pioviggine che gela verso le 00:00", text(ice, brief = true))
        assertEquals("Forse pioggia che gela verso le 00:00", text(ice.copy(word = ConditionWord.FREEZING_RAIN), brief = true))
        assertEquals("Pioviggine che gela fino alle 00:00 circa", text(ice.copy(ongoing = true), brief = true))
        val gale = Headline.Severe(AlertEngine.SevereBucket.WIND, midnight, gustKph = 95.0, ongoing = true, then = ice)
        assertEquals("Raffiche fino a 95 km/h, possibile pioviggine che gela verso le 00:00", text(gale))
    }

    /** 25 dic 2026: the names the notification uses too; heavy snow showers are the heavy snow. */
    @Test
    fun `a strong storm and heavy showers are said as such, heavy snow showers as heavy snow`() {
        fun said(bucket: AlertEngine.SevereBucket, word: ConditionWord) = text(Headline.Severe(bucket, midnight, word = word))
        assertEquals("Temporale forte verso le 00:00", said(AlertEngine.SevereBucket.THUNDER, ConditionWord.THUNDERSTORM_STRONG))
        assertEquals("Rovesci forti verso le 00:00", said(AlertEngine.SevereBucket.RAIN, ConditionWord.SHOWERS_HEAVY))
        assertEquals("Pioggia forte verso le 00:00", said(AlertEngine.SevereBucket.RAIN, ConditionWord.RAIN_HEAVY))
        assertEquals("Neve fitta verso le 00:00", said(AlertEngine.SevereBucket.SNOW, ConditionWord.SNOW_SHOWERS))
    }

    /** 14 dic 2026: a gale another hazard takes over says that arrival, never «in calo». */
    @Test
    fun `a gale a storm takes over says the gusts and the storm's arrival`() {
        val storm = Headline.Severe(AlertEngine.SevereBucket.THUNDER, midnight.plusHours(2))
        val gale = Headline.Severe(
            AlertEngine.SevereBucket.WIND, midnight.plusHours(4), gustKph = 95.0, ongoing = true, then = storm
        )
        assertEquals("Raffiche fino a 95 km/h, temporale verso le 02:00", text(gale))
        assertEquals("Raffiche fino a 95 km/h, temporale verso le 02:00", text(gale, brief = true))
        assertEquals(
            "Raffiche fino a 95 km/h, temporali possibili verso le 02:00",
            text(gale.copy(then = storm.copy(word = ConditionWord.THUNDERSTORM_POSSIBLE)))
        )
        assertEquals(
            "Raffiche fino a 95 km/h, neve fitta verso le 02:00",
            text(gale.copy(then = Headline.Severe(AlertEngine.SevereBucket.SNOW, midnight.plusHours(2))))
        )
    }

    /** 13 dic 2026: a wind whose steady speed stays under the bar is said by its gusts. */
    @Test
    fun `gusts alone are gusts, a steady wind is a strong wind`() {
        assertEquals("Raffiche fino a 66 km/h", text(Headline.Wind(25.0, 66.0)))
        assertEquals("Raffiche fino a 66 km/h verso le 00:00", text(Headline.Wind(25.0, 66.0, at = midnight), brief = true))
        assertEquals("Vento forte, fino a 52 km/h", text(Headline.Wind(42.0, 52.0)))
        assertEquals("Vento verso le 00:00, fino a 52 km/h", text(Headline.Wind(42.0, 52.0, at = midnight), brief = true))
    }
}
