package com.callbackdev.chiaro.domain.warnings

import com.callbackdev.chiaro.domain.model.City
import com.callbackdev.chiaro.domain.model.Coordinates
import java.time.Duration
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UsAlertEngineTest {

    private val now: Instant = Instant.parse("2026-12-27T18:00:00Z")

    private fun city(code: String?) = City(1, "New York", "New York", "USA", Coordinates(40.71, -74.0), "America/New_York", countryCode = code)

    private fun alert(event: String, from: Long = -1, until: Long? = 6, key: String = event) = UsAlert(
        key = key, event = event, kind = UsAlertEngine.kindOf(event), hazard = UsHazard.of(event),
        onset = now.plus(Duration.ofHours(from)), ends = until?.let { now.plus(Duration.ofHours(it)) },
        expires = now.plus(Duration.ofHours(3)), sent = now, office = "NWS New York NY", description = null, instruction = null
    )

    @Test
    fun `the last word of the event is its class`() {
        assertEquals(UsAlertClass.WARNING, UsAlertEngine.kindOf("Tornado Warning"))
        assertEquals(UsAlertClass.WARNING, UsAlertEngine.kindOf("Flash Flood Emergency"))
        assertEquals(UsAlertClass.WATCH, UsAlertEngine.kindOf("High Wind Watch"))
        listOf("Dense Fog Advisory", "Special Weather Statement", "Air Quality Alert", "Hydrologic Outlook")
            .forEach { assertEquals(it, UsAlertClass.ADVISORY, UsAlertEngine.kindOf(it)) }
    }

    @Test
    fun `the hazard is the most exact one of the name`() {
        mapOf(
            "Flash Flood Warning" to UsHazard.FLASH_FLOOD, "Coastal Flood Watch" to UsHazard.COASTAL_FLOOD,
            "Flood Warning" to UsHazard.FLOOD, "Severe Thunderstorm Warning" to UsHazard.THUNDERSTORM,
            "Winter Weather Advisory" to UsHazard.SNOW, "Wind Chill Warning" to UsHazard.COLD,
            "High Wind Watch" to UsHazard.WIND, "Extreme Wind Warning" to UsHazard.HURRICANE,
            "Extreme Cold Warning" to UsHazard.COLD, "Freezing Fog Advisory" to UsHazard.FREEZING_FOG,
            "Dense Fog Advisory" to UsHazard.FOG, "Freeze Warning" to UsHazard.FROST, "Red Flag Warning" to UsHazard.FIRE,
            "Ice Storm Warning" to UsHazard.ICE, "Special Weather Statement" to UsHazard.OTHER
        ).forEach { (event, hazard) -> assertEquals(event, hazard, UsHazard.of(event)) }
    }

    @Test
    fun `what is for who is at sea stays there`() {
        listOf("Small Craft Advisory", "Gale Warning", "Storm Warning", "Hurricane Force Wind Watch", "Special Marine Warning")
            .forEach { assertTrue(it, UsAlertEngine.isMarine(it)) }
        listOf("Winter Storm Warning", "Tropical Storm Warning", "Hurricane Warning", "Storm Surge Warning", "Lake Wind Advisory")
            .forEach { assertFalse(it, UsAlertEngine.isMarine(it)) }
    }

    @Test
    fun `an update is the same event, a warning that takes a watch's place is another`() {
        val watch = listOf("/O.NEW.KSTO.HW.A.0001.261229T2100Z-261231T0300Z/")
        assertEquals("KSTO.HW.A.0001.2026", UsAlertEngine.keyOf(watch, 2026))
        assertEquals("KSTO.HW.A.0001.2026", UsAlertEngine.keyOf(listOf(watch.single().replace("NEW", "EXT")), 2026))
        assertEquals(
            "KSTO.HW.W.0003.2026",
            UsAlertEngine.keyOf(listOf(watch.single().replace("NEW", "UPG"), "/O.NEW.KSTO.HW.W.0003.261229T2100Z-261231T0300Z/"), 2026)
        )
        assertNull(UsAlertEngine.keyOf(emptyList(), 2026))
    }

    @Test
    fun `the answer - not covered, waiting, read, stale`() {
        assertEquals(UsAlertAnswer.NotCovered, UsAlertEngine.answer(city("IT"), null, now))
        assertEquals(UsAlertAnswer.NotCovered, UsAlertEngine.answer(city(null), null, now))
        assertEquals(UsAlertAnswer.Waiting, UsAlertEngine.answer(city("us"), null, now))
        assertEquals(UsAlertAnswer.Waiting, UsAlertEngine.answer(city("PR"), null, now))
        val reading = UsAlertReading(
            now, listOf(alert("Dense Fog Advisory"), alert("High Wind Watch", from = 20, until = 40), alert("Frost Advisory", -9, -1))
        )
        val read = UsAlertEngine.answer(city("US"), reading, now) as UsAlertAnswer.Read
        assertEquals(listOf("High Wind Watch", "Dense Fog Advisory"), read.alerts.map { it.event })
        assertFalse(read.stale)
        assertTrue((UsAlertEngine.answer(city("US"), reading, now.plus(Duration.ofHours(3))) as UsAlertAnswer.Read).stale)
    }

    @Test
    fun `without an end it holds as long as its text does`() {
        assertFalse(alert("Flood Warning", until = null).isOver(now))
        assertTrue(alert("Flood Warning", until = null).isOver(now.plus(Duration.ofHours(3))))
    }

    @Test
    fun `an alert is told once, and from the class the reader chose`() {
        val fog = alert("Dense Fog Advisory")
        val wind = alert("High Wind Watch")
        assertEquals(listOf(wind, fog), UsAlertEngine.toSay(listOf(wind, fog), WarningLevel.YELLOW, "gps", emptySet()))
        assertEquals(listOf(wind), UsAlertEngine.toSay(listOf(wind, fog), WarningLevel.ORANGE, "gps", emptySet()))
        val told = setOf(UsAlertEngine.token("gps", wind), UsAlertEngine.token("gps", fog))
        assertTrue(UsAlertEngine.toSay(listOf(wind, fog), WarningLevel.YELLOW, "gps", told).isEmpty())
        // One more: the notification says all that is in force again.
        val flood = alert("Flood Warning")
        assertEquals(3, UsAlertEngine.toSay(listOf(flood, wind, fog), WarningLevel.YELLOW, "gps", told).size)
        assertTrue(UsAlertEngine.toSay(emptyList(), WarningLevel.YELLOW, "gps", told).isEmpty())
    }
}
