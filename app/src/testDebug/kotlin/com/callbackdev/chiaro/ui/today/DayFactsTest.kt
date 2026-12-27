package com.callbackdev.chiaro.ui.today

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import com.callbackdev.chiaro.domain.DayPart
import com.callbackdev.chiaro.domain.SnowLine
import com.callbackdev.chiaro.domain.model.DailyForecast
import com.callbackdev.chiaro.domain.model.FallHours
import com.callbackdev.chiaro.domain.model.PollenLevel
import com.callbackdev.chiaro.domain.model.PollenReport
import com.callbackdev.chiaro.domain.model.WeatherCondition
import com.callbackdev.chiaro.domain.settings.UnitSettings
import com.callbackdev.chiaro.ui.theme.ChiaroTheme
import java.time.LocalDate
import java.util.Locale
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * The open day's snow line (14.8): «Snow above 1,200 m», «roughly» when it is read off the
 * freezing level, with its consequence for the place's own height; drawn only when the
 * line is near enough to matter here. In `testDebug` because the Compose rule's activity
 * comes from the debug-only manifest.
 */
@RunWith(RobolectricTestRunner::class)
class DayFactsTest {

    @get:Rule
    val compose = createComposeRule()

    private fun wetDay(snowLine: SnowLine?) = DailyForecast(
        date = LocalDate.of(2026, 1, 16), highC = 4.0, lowC = -1.0, condition = WeatherCondition(61),
        precipPct = 80, uvIndexMax = 1, precipMm = 6.0, rainMm = 6.0, precipHours = 5, snowLine = snowLine
    )

    private fun show(day: DailyForecast, elevationM: Double?) {
        compose.setContent {
            ChiaroTheme(dynamicColor = false) {
                DayFacts(forecast = day, units = UnitSettings(), locale = Locale.ENGLISH, elevationM = elevationM)
            }
        }
    }

    /** 27 dic 2026: the pollen of a day ahead, from «moderate» up and by its plants. */
    @Test
    fun `a day of pollen says how much and which`() {
        show(wetDay(null).copy(pollen = PollenReport(PollenLevel.HIGH, PollenLevel.HIGH, PollenLevel.LOW)), elevationM = 120.0)
        compose.onNodeWithText("High pollen: grass and trees").assertExists()
        compose.onNodeWithText("A hard day for allergies").assertExists()
    }

    @Test
    fun `a low pollen is no fact of the day`() {
        show(wetDay(null).copy(pollen = PollenReport(PollenLevel.LOW, PollenLevel.NONE, PollenLevel.NONE)), elevationM = 120.0)
        compose.onAllNodesWithText("pollen", substring = true).assertCountEquals(0)
    }

    // The hours beside the millimetres (17 nov 2026): the hours the model gives an amount to,
    // the ones the total is the sum of, and none on a day the strip draws no wet hour in.

    @Test
    fun `the day's rain says over how many hours it falls`() {
        show(wetDay(null), elevationM = 120.0)
        compose.onNodeWithText("6.0 mm of rain over 5 hours").assertExists()
    }

    @Test
    fun `one hour is said as one`() {
        show(wetDay(null).copy(precipHours = 1), elevationM = 120.0)
        compose.onNodeWithText("6.0 mm of rain over 1 hour").assertExists()
    }

    @Test
    fun `with no hours to say the millimetres stand alone`() {
        // Turin, 22 Nov 2026: 2.4 mm over nine hours, none of them wet for the app.
        show(wetDay(null).copy(precipMm = 2.4, rainMm = 2.4, precipHours = null), elevationM = 120.0)
        compose.onNodeWithText("2.4 mm of rain").assertExists()
        compose.onAllNodesWithText("over", substring = true).assertCountEquals(0)
    }

    // What the millimetres mean is the day's reading, not the model's sum (5 dic 2026,
    // `DayAmounts`): the number stays, the line under it follows the icon and the strip.

    @Test
    fun `a rain no hour of the day carries is said unlikely`() {
        // Cavenago di Brianza, Friday 11 Dec 2026 six days ahead: 15 mm, every hour under 20%,
        // a sky icon, «Nuvoloso tutto il giorno» and a strip with no drop.
        show(
            wetDay(null).copy(
                condition = WeatherCondition(2), precipPct = 15, precipMm = 15.0, rainMm = 15.0,
                precipHours = null, fallHours = FallHours(rain = 0, snow = 0)
            ),
            elevationM = 170.0
        )
        compose.onNodeWithText("15 mm of rain").assertExists()
        compose.onNodeWithText("Unlikely: check again later").assertExists()
        compose.onAllNodesWithText("A wet day", substring = true).assertCountEquals(0)
    }

    @Test
    fun `a rain a few hours carry under a sky is a few drops at most`() {
        show(
            wetDay(null).copy(
                condition = WeatherCondition(3), precipMm = 15.0, rainMm = 15.0,
                precipHours = 12, fallHours = FallHours(rain = 2, snow = 0)
            ),
            elevationM = 170.0
        )
        compose.onNodeWithText("15 mm of rain over 12 hours").assertExists()
        compose.onNodeWithText("Unlikely: a few drops at most").assertExists()
    }

    @Test
    fun `a rain the day's label carries means what its size says`() {
        show(wetDay(null).copy(precipMm = 15.0, rainMm = 15.0, precipHours = 9, fallHours = FallHours(rain = 9, snow = 0)), elevationM = 170.0)
        compose.onNodeWithText("15 mm of rain over 9 hours").assertExists()
        compose.onNodeWithText("A wet day: dress for it").assertExists()
    }

    @Test
    fun `an estimated line says roughly, and above the place the rain here is snow higher up`() {
        show(wetDay(SnowLine(1200, estimated = true)), elevationM = 120.0)
        compose.onNodeWithText("Snow above roughly 1,200 m").assertExists()
        compose.onNodeWithText("Rain here, snow on the roads higher up").assertExists()
    }

    @Test
    fun `the model's own line is said as it is, to the hundred metres`() {
        // Bergamo, 250 m: 1 720 m is within the 1 500 m above it that make a line its own.
        show(wetDay(SnowLine(1720, estimated = false)), elevationM = 250.0)
        compose.onNodeWithText("Snow above 1,700 m").assertExists()
        compose.onAllNodesWithText("roughly", substring = true).assertCountEquals(0)
    }

    @Test
    fun `at or below the place, the snow is the place's own`() {
        show(wetDay(SnowLine(800, estimated = false)), elevationM = 1225.0)
        compose.onNodeWithText("Snow above 800 m").assertExists()
        compose.onNodeWithText("Snow down to here, rain lower down").assertExists()
    }

    @Test
    fun `a line too far above the place is not a fact of its day`() {
        show(wetDay(SnowLine(2800, estimated = true)), elevationM = 120.0)
        compose.onAllNodesWithText("Snow above", substring = true).assertCountEquals(0)
        // The day's other facts stand as before.
        compose.onNodeWithText("6.0 mm of rain over 5 hours").assertExists()
    }

    // The day's possible storm (17.5, 19 nov 2026): its parts as the sentence says them, and
    // under it what to do (committente); no part past the third day; nothing when none.

    private fun showStorm(storm: List<DayPart>, timed: Boolean = true) {
        compose.setContent {
            ChiaroTheme(dynamicColor = false) {
                DayFacts(
                    forecast = wetDay(null), units = UnitSettings(), locale = Locale.ENGLISH,
                    elevationM = 120.0, storm = storm, stormTimed = timed
                )
            }
        }
    }

    @Test
    fun `a possible storm is a fact of its day, with what to do`() {
        showStorm(listOf(DayPart.AFTERNOON))
        compose.onNodeWithText("A chance of thunderstorms in the afternoon").assertExists()
        compose.onNodeWithText("Keep an eye on the sky").assertExists()
        compose.onNodeWithText("6.0 mm of rain over 5 hours").assertExists()
    }

    @Test
    fun `past the third day it has no part`() {
        showStorm(listOf(DayPart.AFTERNOON), timed = false)
        compose.onNodeWithText("A chance of thunderstorms").assertExists()
    }

    @Test
    fun `with no part there is no row`() {
        showStorm(emptyList())
        compose.onAllNodesWithText("thunderstorms", substring = true).assertCountEquals(0)
    }
}
