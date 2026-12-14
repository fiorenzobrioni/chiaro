package com.callbackdev.chiaro.widget

import android.content.Context
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.domain.model.City
import com.callbackdev.chiaro.domain.model.Coordinates
import com.callbackdev.chiaro.domain.model.DailyForecast
import com.callbackdev.chiaro.domain.model.HourlyForecast
import com.callbackdev.chiaro.domain.model.WeatherCondition
import com.callbackdev.chiaro.domain.sample.sampleWeatherReport
import com.callbackdev.chiaro.domain.settings.UnitSettings
import com.callbackdev.chiaro.ui.today.Headline
import com.callbackdev.chiaro.ui.today.TodayStateBuilder
import com.callbackdev.chiaro.ui.today.TodayUiState
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The cards' pair and the numbers of their sentence (13 dic 2026, the committente, on his card at
 * 23:28: «Gelo stanotte, −1°» over «↑10° ↓−2°»). From sunset the pair is tonight's low and
 * tomorrow's high, as the hero's line; the sentence does not say that low again, and a number it
 * does say carries its noun, or goes where the card has no room for both.
 */
// Native graphics: the card measures its lines with the platform's own line breaker.
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "it")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CardPairTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val zone = ZoneId.of("Europe/Rome")
    private val city = City(
        id = 1L, name = "Milano", region = "Lombardia", country = "Italia",
        coordinates = Coordinates(45.4643, 9.1895), timezone = "Europe/Rome"
    )
    private val clear = WeatherCondition(0)
    private val day: LocalDate = LocalDate.of(2026, 12, 13)

    /** A clear December day at Milan, 10° in the afternoon, down to −1° before dawn. */
    private fun temp(at: LocalDateTime): Double {
        val h = at.hour + (if (at.toLocalDate().isAfter(day)) 24 else 0)
        return when {
            h < 8 -> -2.0
            h <= 14 -> -2.0 + (h - 8) * 2.0
            h <= 21 -> 10.0 - (h - 14) * 1.2
            else -> (1.6 - (h - 21) * 0.33).coerceAtLeast(-1.0)
        }
    }

    private fun report(fetched: LocalDateTime) = sampleWeatherReport().let { sample ->
        sample.copy(
            location = sample.location.copy(
                city = "Milano", coordinates = city.coordinates, timezone = "Europe/Rome", localTime = fetched
            ),
            current = sample.current.copy(condition = clear, tempC = temp(fetched)),
            hourly = (0 until 40).map { i ->
                val at = fetched.withMinute(0).plusHours(i.toLong())
                HourlyForecast(
                    time = at, at = at.atZone(zone).toInstant(), tempC = temp(at), condition = clear,
                    precipChancePct = 0, cloudCoverPct = 5, feelsLikeC = temp(at) - 2, humidityPct = 80,
                    dewPointC = temp(at) - 3, pressureMb = 1025.0, windKph = 4.0, windDirectionDeg = 200, gustKph = 8.0
                )
            },
            daily = listOf(
                DailyForecast(day, 10.0, -2.0, clear, 0, 1),
                DailyForecast(day.plusDays(1), 8.0, -1.0, clear, 0, 1),
                DailyForecast(day.plusDays(2), 9.0, 0.0, clear, 0, 1)
            ),
            systemInfo = sample.systemInfo.copy(lastSync = fetched.atZone(zone).toInstant())
        )
    }

    private fun content(at: LocalDateTime): TodayUiState.Content =
        TodayStateBuilder.build(city, report(at), at.atZone(zone).toInstant(), 60, false, null, readQuarters = false)
            as TodayUiState.Content

    @Test
    fun `by day the pair is the day's, from sunset tonight's low and tomorrow's high`() {
        val afternoon = cardPair(content(LocalDateTime.of(day, java.time.LocalTime.of(14, 10))))!!
        assertFalse(afternoon.evening)
        assertEquals(10.0, afternoon.highC, 0.0)
        assertEquals(-2.0, afternoon.lowC, 0.0)
        val evening = cardPair(content(LocalDateTime.of(day, java.time.LocalTime.of(23, 28))))!!
        assertTrue(evening.evening)
        assertEquals(8.0, evening.highC, 0.0)
        assertEquals(-1.0, evening.lowC, 0.0)
    }

    @Test
    fun `the night's low the pair prints is not said again, and said with its noun where it is not`() {
        val late = content(LocalDateTime.of(day, java.time.LocalTime.of(23, 28)))
        assertTrue(late.headline is Headline.Frost)
        assertEquals("Gelo stanotte, minima -1°", sentence(context, late, UnitSettings()))
        assertEquals("Gelo stanotte", sentence(context, late, UnitSettings(), pairShowsNight = true))
    }

    @Test
    fun `where the noun and the number do not fit, the number goes`() {
        val late = content(LocalDateTime.of(day, java.time.LocalTime.of(23, 28)))
        // One line of 120 dp: «Gelo stanotte, minima -1°» takes two.
        assertEquals(
            "Gelo stanotte",
            cardSentence(context, late, UnitSettings(), pairShowsNight = false, sizeSp = 16f, width = 120.dp, lines = 1)
        )
        assertEquals(
            "Gelo stanotte, minima -1°",
            cardSentence(context, late, UnitSettings(), pairShowsNight = false, sizeSp = 16f, width = 300.dp, lines = 1)
        )
    }

    @Test
    fun `a plan that gives the pair no line keeps the number in the sentence`() {
        val late = content(LocalDateTime.of(day, java.time.LocalTime.of(23, 28)))
        val (text, _) = cardSentence(
            context, late, UnitSettings(), nightPairAsked = true,
            needs = { 1 }, plan = { it }, lines = { 2 }, pairShown = { false }
        )
        assertEquals("Gelo stanotte, minima -1°", text)
        val (shown, _) = cardSentence(
            context, late, UnitSettings(), nightPairAsked = true,
            needs = { 1 }, plan = { it }, lines = { 2 }, pairShown = { true }
        )
        assertEquals("Gelo stanotte", shown)
    }

    /** The evening's pair says whose figures they are where it stands (14 dic 2026): the hero's
     * own line where it fits, a shorter one, or tonight's low alone; never the bare marks. */
    @Test
    fun `the evening's pair is said in words, in the longest form that fits`() {
        fun said(room: Int) = eveningPairText(context, 8.0, -1.0, UnitSettings(), 16f, room.dp)
        // A tablet's card, or a four-by-one from ~412 dp.
        assertEquals("Stanotte -1° · domani 8°", said(300))
        // The committente's 398 dp card with «Cavenago di Brianza» and its pin: 169 dp.
        assertEquals("Notte -1° · domani 8°", said(169))
        // The reference four-by-one, a two-by-two.
        assertEquals("Stanotte -1°", said(111))
        // Below even that the line holds the low with its name, and the card cuts it.
        assertEquals("Stanotte -1°", said(40))
    }

    @Test
    @Config(qualifiers = "en")
    fun `in English`() {
        val late = content(LocalDateTime.of(day, java.time.LocalTime.of(23, 28)))
        assertEquals("Frost tonight, low of -1°", sentence(context, late, UnitSettings()))
        assertEquals("Frost tonight", sentence(context, late, UnitSettings(), pairShowsNight = true))
        fun said(room: Int) = eveningPairText(context, 8.0, -1.0, UnitSettings(), 16f, room.dp)
        assertEquals("Tonight -1° · tomorrow 8°", said(300))
        assertEquals("Night -1° · tomorrow 8°", said(175))
        assertEquals("Tonight -1°", said(111))
    }
}
