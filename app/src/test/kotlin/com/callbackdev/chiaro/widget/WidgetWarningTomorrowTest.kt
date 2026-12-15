package com.callbackdev.chiaro.widget

import com.callbackdev.chiaro.domain.warnings.PlaceWarnings
import com.callbackdev.chiaro.domain.warnings.WarningHazard
import com.callbackdev.chiaro.domain.warnings.WarningLevel
import com.callbackdev.chiaro.domain.warnings.WarningZone
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * When the cards' chip and word say «domani» (13 dic 2026, the review of the day's sentence, step
 * 14): when the warning's highest level falls on tomorrow only, on the place's calendar, as the
 * headline's step zero reads it. On a sunny day «Allerta arancione» of tomorrow's storms read as
 * today's.
 */
class WidgetWarningTomorrowTest {

    private val zone = ZoneId.of("Europe/Rome")
    private val today = LocalDate.of(2026, 12, 13)
    private val now: Instant = today.atTime(10, 0).atZone(zone).toInstant()

    private fun warnings(today: WarningLevel, tomorrow: WarningLevel) = PlaceWarnings(
        zone = WarningZone("Lomb-09", "Nodo Idraulico di Milano", "Lombardia"),
        bulletinId = "DPC_BULLETIN_2026_12_13_1",
        issuedAt = this.today.atTime(15, 0),
        days = listOf(
            PlaceWarnings.DayWarnings(this.today, levels(today)),
            PlaceWarnings.DayWarnings(this.today.plusDays(1), levels(tomorrow))
        ),
        note = null
    )

    private fun levels(thunder: WarningLevel) = mapOf(
        WarningHazard.HYDRAULIC to WarningLevel.NONE,
        WarningHazard.HYDROGEOLOGICAL to WarningLevel.NONE,
        WarningHazard.THUNDERSTORM to thunder
    )

    @Test
    fun `tomorrow's level alone says tomorrow`() {
        assertTrue(WidgetData.warningTomorrow(warnings(WarningLevel.NONE, WarningLevel.ORANGE), now, zone))
        // A yellow today and an orange tomorrow: the chip is the orange, and its day is tomorrow.
        assertTrue(WidgetData.warningTomorrow(warnings(WarningLevel.YELLOW, WarningLevel.ORANGE), now, zone))
    }

    @Test
    fun `a level that is today's, or today's too, says no day`() {
        assertFalse(WidgetData.warningTomorrow(warnings(WarningLevel.ORANGE, WarningLevel.NONE), now, zone))
        assertFalse(WidgetData.warningTomorrow(warnings(WarningLevel.ORANGE, WarningLevel.ORANGE), now, zone))
        assertFalse(WidgetData.warningTomorrow(warnings(WarningLevel.NONE, WarningLevel.NONE), now, zone))
        assertFalse(WidgetData.warningTomorrow(null, now, zone))
    }

    @Test
    fun `the day is the place's`() {
        // 23:30 in Rome is already tomorrow nowhere else that matters: the bulletin's days are Rome's.
        val late = today.atTime(23, 30).atZone(zone).toInstant()
        assertTrue(WidgetData.warningTomorrow(warnings(WarningLevel.NONE, WarningLevel.ORANGE), late, zone))
    }
}
