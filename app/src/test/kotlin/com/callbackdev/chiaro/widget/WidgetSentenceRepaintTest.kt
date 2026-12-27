package com.callbackdev.chiaro.widget

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.domain.RadarLook
import com.callbackdev.chiaro.domain.RadarSight
import com.callbackdev.chiaro.domain.model.City
import com.callbackdev.chiaro.domain.model.Coordinates
import com.callbackdev.chiaro.domain.model.DailyForecast
import com.callbackdev.chiaro.domain.model.HourlyForecast
import com.callbackdev.chiaro.domain.model.WeatherCondition
import com.callbackdev.chiaro.domain.sample.sampleWeatherReport
import com.callbackdev.chiaro.domain.settings.UnitSettings
import com.callbackdev.chiaro.ui.today.TodayStateBuilder
import com.callbackdev.chiaro.ui.today.TodayUiState
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The whole road of the cards' repaint (13 dic 2026): the page built at later instants on the same
 * cached report, the card's sentence read off it, and the instant it changes. A rain read at 14:10
 * that the rows end at 15:00: the card says «Pioggia fino alle 15:00 circa» until the forecast for
 * now replaces the block, an hour after the fetch, and not «fino alle 16:00» from the hour boundary
 * on, which it said before the block of an earlier hour was read as one.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "it")
class WidgetSentenceRepaintTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val zone = ZoneId.of("Europe/Rome")
    private val city = City(
        id = 1L, name = "Milano", region = "Lombardia", country = "Italia",
        coordinates = Coordinates(45.4643, 9.1895), timezone = "Europe/Rome"
    )
    private val fetched: LocalDateTime = LocalDateTime.of(2026, 12, 13, 14, 10)
    private val rain = WeatherCondition(63)
    private val clear = WeatherCondition(0)

    private fun hour(at: LocalDateTime, condition: WeatherCondition, pct: Int) = HourlyForecast(
        time = at,
        at = at.atZone(zone).toInstant(),
        tempC = 6.0,
        condition = condition,
        precipChancePct = pct,
        cloudCoverPct = 90,
        feelsLikeC = 4.0,
        humidityPct = 90,
        dewPointC = 4.5,
        pressureMb = 1012.0,
        windKph = 8.0,
        windDirectionDeg = 200,
        gustKph = 15.0
    )

    private val report = sampleWeatherReport().let { sample ->
        sample.copy(
            location = sample.location.copy(
                city = "Milano", coordinates = city.coordinates, timezone = "Europe/Rome", localTime = fetched
            ),
            current = sample.current.copy(condition = rain, tempC = 6.0),
            hourly = (0 until 36).map { i ->
                val at = fetched.withMinute(0).plusHours(i.toLong())
                if (i == 0) hour(at, rain, 90) else hour(at, clear, 10)
            },
            daily = (0 until 7).map {
                DailyForecast(LocalDate.of(2026, 12, 13).plusDays(it.toLong()), 8.0, 2.0, clear, 10, 1)
            },
            systemInfo = sample.systemInfo.copy(lastSync = fetched.atZone(zone).toInstant())
        )
    }

    private fun said(at: Instant): String =
        sentence(
            context,
            TodayStateBuilder.build(city, report, at, 60, false, null, readQuarters = false) as TodayUiState.Content,
            UnitSettings()
        )

    @Test
    fun `the card keeps its rain's end across the hour, and changes when the forecast for now comes in`() {
        val now = fetched.atZone(zone).toInstant()
        assertEquals("Pioggia fino alle 15:00 circa", said(now))
        // Past the hour, the block of 14:10 is an earlier hour's: the 15:00 row is still the
        // forecast's, and it is where the rain ends.
        assertEquals("Pioggia fino alle 15:00 circa", said(now.plus(Duration.ofMinutes(55))))
        val change = WidgetData.firstChange(now, WidgetData.SentenceHorizon, WidgetData.SentenceStep, ::said)!!
        val fromEstimate = Duration.between(now.plus(Duration.ofMinutes(60)), change)
        assertTrue("changed $fromEstimate after the estimate", !fromEstimate.isNegative && fromEstimate <= Duration.ofMinutes(1))
    }

    /** 27 dic 2026, the committente: Today said it rained and the card did not. */
    @Test
    fun `the card and the page read one look, and the card is painted again when its image is old`() {
        val now = fetched.atZone(zone).toInstant()
        val cloudy = WeatherCondition(3)
        val dry = report.copy(
            current = report.current.copy(condition = cloudy),
            hourly = report.hourly.map { it.copy(condition = cloudy, precipChancePct = 10) }
        )
        val look = RadarLook.Seen(RadarSight(now.minus(Duration.ofMinutes(10)), 0.6, 0.8))
        fun at(instant: Instant, card: Boolean) = TodayStateBuilder.build(
            city, dry, instant, 60, false, null, readQuarters = !card, radar = look
        ) as TodayUiState.Content
        val card = at(now, card = true)
        assertEquals(at(now, card = false).report.current.condition, card.report.current.condition)
        assertEquals("Sta piovendo", sentence(context, card, UnitSettings()))
        assertEquals(at(now, card = false).headline, card.headline)
        val change = WidgetData.firstChange(now, WidgetData.SentenceHorizon, WidgetData.SentenceStep) {
            sentence(context, at(it, card = true), UnitSettings())
        }!!
        // Twenty-five minutes of the image, ten of them gone.
        val left = Duration.between(now, change)
        assertTrue("$left", left > Duration.ofMinutes(15) && left <= Duration.ofMinutes(17))
        assertEquals(cloudy, at(change, card = true).report.current.condition)
    }
}
