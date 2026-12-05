package com.callbackdev.chiaro.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.callbackdev.chiaro.domain.settings.PressureUnit
import com.callbackdev.chiaro.domain.settings.TemperatureUnit
import com.callbackdev.chiaro.domain.settings.WindSpeedUnit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/**
 * New with Fase 4 (the store predates it, its first screen does not): the defaults a
 * fresh install reads, the round-trips the Settings screen performs, and the rule
 * that a stored value the app no longer understands falls back instead of crashing.
 */
class SettingsStoreTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    private fun dataStore(): DataStore<Preferences> =
        PreferenceDataStoreFactory.create(scope = scope) { tmp.newFile("s.preferences_pb") }

    @After
    fun tearDown() {
        scope.cancel()
    }

    @Test
    fun `a fresh install reads every default`() = runBlocking {
        val settings = SettingsStore(dataStore()).settings.first()

        assertEquals(TemperatureUnit.CELSIUS, settings.units.temperature)
        assertEquals(WindSpeedUnit.KMH, settings.units.windSpeed)
        assertEquals(PressureUnit.HPA, settings.units.pressure)
        // The 7 set 2026 defaults (committente): the app opens looking like itself,
        // vivid and with the weather moving, in whichever mode the phone is in.
        assertEquals(ThemeMode.SYSTEM, settings.themeMode)
        assertEquals(false, settings.dynamicColor)
        // Vivid since the same pass, with dynamic color off beside it: the two were
        // chosen together and neither says much without the other.
        assertEquals(AppPalette.VIVID, settings.palette)
        assertEquals(WeatherIcons.FILL, settings.weatherIcons)
        // Google Sans since the device pass of 20 set 2026 (committente: «va
        // benissimo»); the system font is a choice, never what a fresh install reads.
        assertEquals(AppFont.GOOGLE_SANS, settings.font)
        assertEquals(true, settings.animatedIcons)
        assertEquals(true, settings.animatedSky)
        assertNull(settings.skyNotifyDefaultMin)
        assertEquals(false, settings.skyNotifyOnFail)
        assertEquals(true, settings.skyConstellations)
        assertEquals(DefaultUpdateFrequencyMin, settings.updateFrequencyMin)
    }

    /** Fase 11: on by default and from yellow, held or raised after the week of live use. */
    @Test
    fun `the official warnings default to on from yellow and round-trip`() = runBlocking {
        val store = SettingsStore(dataStore())
        val defaults = store.settings.first().notifications
        assertEquals(true, defaults.officialWarnings)
        assertEquals(com.callbackdev.chiaro.domain.warnings.WarningLevel.YELLOW, defaults.officialWarningsFrom)

        store.setOfficialWarnings(false)
        store.setOfficialWarningsFrom(com.callbackdev.chiaro.domain.warnings.WarningLevel.ORANGE)
        val edited = store.settings.first().notifications
        assertEquals(false, edited.officialWarnings)
        assertEquals(com.callbackdev.chiaro.domain.warnings.WarningLevel.ORANGE, edited.officialWarningsFrom)
    }

    /** 20.3 (committente, 4 dic 2026): on by default and from yellow, like the alert's. */
    @Test
    fun `the Aeronautica's levels default to on from yellow and round-trip`() = runBlocking {
        val store = SettingsStore(dataStore())
        val defaults = store.settings.first().notifications
        assertEquals(true, defaults.awarenessNotices)
        assertEquals(com.callbackdev.chiaro.domain.warnings.WarningLevel.YELLOW, defaults.awarenessFrom)

        store.setAwarenessNotices(false)
        store.setAwarenessFrom(com.callbackdev.chiaro.domain.warnings.WarningLevel.ORANGE)
        val edited = store.settings.first().notifications
        assertEquals(false, edited.awarenessNotices)
        assertEquals(com.callbackdev.chiaro.domain.warnings.WarningLevel.ORANGE, edited.awarenessFrom)
        // The alert's own switch and level are another pair of keys.
        assertEquals(true, edited.officialWarnings)
        assertEquals(com.callbackdev.chiaro.domain.warnings.WarningLevel.YELLOW, edited.officialWarningsFrom)
    }

    @Test
    fun `choices round-trip`() = runBlocking {
        val store = SettingsStore(dataStore())

        store.setTemperatureUnit(TemperatureUnit.FAHRENHEIT)
        store.setWindSpeedUnit(WindSpeedUnit.MPH)
        store.setPressureUnit(PressureUnit.INHG)
        store.setThemeMode(ThemeMode.LIGHT)
        store.setDynamicColor(true)
        store.setPalette(AppPalette.PAPER)
        store.setWeatherIcons(WeatherIcons.FILL)
        store.setFont(AppFont.INTER)
        store.setAnimatedIcons(false)
        store.setAnimatedSky(false)
        store.setUpdateFrequency(30)
        store.setSkyConstellations(false)

        val settings = store.settings.first()
        assertEquals(TemperatureUnit.FAHRENHEIT, settings.units.temperature)
        assertEquals(WindSpeedUnit.MPH, settings.units.windSpeed)
        assertEquals(PressureUnit.INHG, settings.units.pressure)
        assertEquals(ThemeMode.LIGHT, settings.themeMode)
        assertEquals(true, settings.dynamicColor)
        assertEquals(AppPalette.PAPER, settings.palette)
        assertEquals(WeatherIcons.FILL, settings.weatherIcons)
        assertEquals(AppFont.INTER, settings.font)
        assertEquals(false, settings.animatedIcons)
        assertEquals(false, settings.animatedSky)
        assertEquals(30, settings.updateFrequencyMin)
        assertEquals(false, settings.skyConstellations)
    }

    /** A stored name this version no longer ships must read as the default, never throw. */
    @Test
    fun `an unrecognized stored enum falls back to its default`() = runBlocking {
        val ds = dataStore()
        ds.edit {
            it[stringPreferencesKey("units_temperature")] = "KELVIN"
            it[stringPreferencesKey("appearance_theme_mode")] = "OBSIDIAN"
            it[stringPreferencesKey("appearance_palette")] = "NEON"
            it[stringPreferencesKey("appearance_font")] = "COMIC"
        }

        val settings = SettingsStore(ds).settings.first()
        assertEquals(TemperatureUnit.CELSIUS, settings.units.temperature)
        assertEquals(ThemeMode.SYSTEM, settings.themeMode)
        assertEquals(AppPalette.VIVID, settings.palette)
        assertEquals(AppFont.GOOGLE_SANS, settings.font)
    }

    /** An interval outside the offered set reads as the default, same rule as the enums. */
    @Test
    fun `an update frequency the app does not offer falls back`() = runBlocking {
        val ds = dataStore()
        ds.edit { it[intPreferencesKey("sync_update_frequency_min")] = 7 }

        assertEquals(DefaultUpdateFrequencyMin, SettingsStore(ds).settings.first().updateFrequencyMin)
    }

    @Test
    fun `reset returns every choice to its default`() = runBlocking {
        val store = SettingsStore(dataStore())
        store.setThemeMode(ThemeMode.LIGHT)
        store.setTemperatureUnit(TemperatureUnit.FAHRENHEIT)
        store.setUpdateFrequency(15)

        store.resetToDefaults()

        val settings = store.settings.first()
        assertEquals(ThemeMode.SYSTEM, settings.themeMode)
        assertEquals(TemperatureUnit.CELSIUS, settings.units.temperature)
        assertEquals(DefaultUpdateFrequencyMin, settings.updateFrequencyMin)
    }
}
