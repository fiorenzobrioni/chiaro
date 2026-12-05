package com.callbackdev.chiaro.ui.today

import com.callbackdev.chiaro.R
import com.callbackdev.chiaro.domain.AmountBacking
import com.callbackdev.chiaro.domain.model.AirQuality
import com.callbackdev.chiaro.domain.model.AqiScale
import com.callbackdev.chiaro.domain.model.CloudLayers
import com.callbackdev.chiaro.ui.format.Formats
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

/** The bands and words of the quantities the second pass put on screen (24 set 2026). */
class NewQuantitiesTextTest {

    @Test
    fun `rain bands switch at 0,2 - 2 - 10 - 30 mm`() {
        // Edges as printed: 0,1 / 0,2 mm, 1,9 / 2,0, 9,9 / 10, 29 / 30.
        assertEquals(listOf(0, 0, 1, 1, 2, 2, 3, 3, 4), listOf(0.0, 0.14, 0.2, 1.9, 2.0, 9.9, 10.0, 29.4, 30.0).map(WeatherText::rainBand))
        assertEquals(R.string.rain_meaning_none, WeatherText.rainMeaning(0.0))
        assertEquals(R.string.rain_meaning_umbrella, WeatherText.rainMeaning(5.0))
        assertEquals(R.string.rain_meaning_heavy, WeatherText.rainMeaning(45.0))
    }

    @Test
    fun `snow bands switch at 1 - 5 - 20 cm`() {
        assertEquals(listOf(0, 1, 1, 2, 3), listOf(0.5, 1.0, 4.9, 5.0, 20.0).map(WeatherText::snowBand))
        assertEquals(R.string.snow_meaning_heavy, WeatherText.snowMeaning(25.0))
    }

    /**
     * The line under the amount is the day's reading (5 dic 2026, `DayAmounts`): Cavenago di
     * Brianza's Friday, 15 mm with no hour the app calls wet, said «Giornata bagnata» under
     * «Nuvoloso tutto il giorno». Under the umbrella's band (the dusting's, for snow) the line
     * asks nothing and stays; from it, an amount the day's hours do not carry is unlikely.
     */
    @Test
    fun `an amount the day's hours do not carry is said unlikely`() {
        assertEquals(R.string.rain_meaning_wet, WeatherText.rainMeaning(15.0, AmountBacking.DAY))
        assertEquals(R.string.fall_meaning_unlikely, WeatherText.rainMeaning(15.0, AmountBacking.NONE))
        assertEquals(R.string.rain_meaning_unlikely_drops, WeatherText.rainMeaning(15.0, AmountBacking.HOURS))
        assertEquals(R.string.fall_meaning_unlikely, WeatherText.rainMeaning(2.0, AmountBacking.NONE))
        assertEquals(R.string.rain_meaning_drops, WeatherText.rainMeaning(1.9, AmountBacking.NONE))
        assertEquals(R.string.rain_meaning_drops, WeatherText.rainMeaning(0.6, AmountBacking.HOURS))
        assertEquals(R.string.snow_meaning_shovel, WeatherText.snowMeaning(6.0, AmountBacking.DAY))
        assertEquals(R.string.fall_meaning_unlikely, WeatherText.snowMeaning(6.0, AmountBacking.NONE))
        assertEquals(R.string.snow_meaning_unlikely_flakes, WeatherText.snowMeaning(1.0, AmountBacking.HOURS))
        assertEquals(R.string.snow_meaning_dusting, WeatherText.snowMeaning(0.5, AmountBacking.NONE))
    }

    @Test
    fun `the cloud's line turns on the layer as much as on the percentage`() {
        assertEquals(R.string.cloud_meaning_open, WeatherText.cloudMeaning(10, null, night = false))
        assertEquals(R.string.cloud_meaning_veiled, WeatherText.cloudMeaning(100, CloudLayers(0, 0, 100), night = false))
        assertEquals(R.string.cloud_meaning_closed, WeatherText.cloudMeaning(100, CloudLayers(100, 0, 0), night = false))
        // The README's Milan (9 nov 2026): 86% of cloud, of which the low deck is 66 and the
        // rest thinner. It takes 74% of the light, the hero says «Partly cloudy», and the tile
        // said «Closed sky» on the total alone. The sky is closed where the engine says so.
        val milan = CloudLayers(66, 13, 49)
        assertEquals(74, (CloudLayers.lightTaken(86, milan) * 100).toInt())
        assertEquals(
            com.callbackdev.chiaro.domain.WmoCode.PARTLY_CLOUDY.code,
            com.callbackdev.chiaro.domain.WeatherStateEngine.skyOf((CloudLayers.lightTaken(86, milan) * 100).toInt())
        )
        assertEquals(R.string.cloud_meaning_broken, WeatherText.cloudMeaning(86, milan, night = false))
        assertEquals(R.string.cloud_meaning_broken_night, WeatherText.cloudMeaning(86, milan, night = true))
        // A deck that does take the light closes the sky, at the engine's own 80%.
        assertEquals(R.string.cloud_meaning_closed, WeatherText.cloudMeaning(86, CloudLayers(84, 0, 20), night = false))
        assertEquals(R.string.cloud_meaning_closed, WeatherText.cloudMeaning(90, null, night = false))
        assertEquals(R.string.cloud_meaning_broken, WeatherText.cloudMeaning(50, null, night = false))
        assertEquals(R.string.cloud_meaning_veiled_night, WeatherText.cloudMeaning(100, CloudLayers(0, 0, 100), night = true))
    }

    @Test
    fun `the air is said on the scale the place reads`() {
        val milan = AirQuality(aqiIndex = 69, europeanAqi = 51, scale = AqiScale.EUROPEAN)
        // EEA «moderate» (40-60): nothing to change for the general public.
        assertEquals(R.string.aqi_meaning_moderate, WeatherText.airMeaning(milan))
        assertEquals(R.string.aqi_meaning_sensitive, WeatherText.airMeaning(milan.copy(europeanAqi = 70)))
        assertEquals(R.string.aqi_meaning_hazardous, WeatherText.airMeaning(milan.copy(europeanAqi = 120)))
        // The same 69 on the US scale is its own band.
        assertEquals(R.string.aqi_meaning_moderate, WeatherText.airMeaning(milan.copy(scale = AqiScale.US)))
    }

    @Test
    fun `amounts print one decimal below ten, whole above`() {
        assertEquals("1,4 mm", Formats.millimetres(1.4, Locale.ITALY))
        assertEquals("12 mm", Formats.millimetres(12.4, Locale.ITALY))
        assertEquals("9.8 cm", Formats.centimetres(9.81, Locale.US))
        assertEquals("20 cm", Formats.centimetres(19.81, Locale.US))
    }

    /** The band follows the printed number: «20 cm» is not «under 20» (Everest, 24 set). */
    @Test
    fun `the band is decided on the number the reader sees`() {
        assertEquals(3, WeatherText.snowBand(19.81))
        assertEquals(R.string.snow_meaning_heavy, WeatherText.snowMeaning(19.81))
        assertEquals(4, WeatherText.rainBand(29.6)) // prints «30 mm»
        assertEquals(1, WeatherText.rainBand(0.16)) // prints «0,2 mm»
    }
}
