package com.callbackdev.chiaro.domain.sky

import com.callbackdev.chiaro.domain.model.Coordinates
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The night where the clock runs ahead of the sun (23 dic 2026): from the middle of spring
 * to the middle of summer the dusk of an evening can come after midnight, on the next date.
 * Read off calendar days, that evening's night was paired with the wrong dusk and ran for
 * twenty-seven hours, a noon inside it; and in the week the dusk crosses midnight a date
 * had none at all. The assertions are the definition and not this code's own output: the
 * sun is under the threshold all through, and what is not a night has no such sun in it.
 */
class NightAfterMidnightTest {

    private class Place(val name: String, lat: Double, lon: Double, zone: String) {
        val coords = Coordinates(lat, lon)
        val zone: ZoneId = ZoneId.of(zone)
    }

    private val places = listOf(
        Place("Milano", 45.4642, 9.19, "Europe/Rome"),
        Place("Aosta", 45.737, 7.32, "Europe/Rome"),
        Place("Santiago", 42.88, -8.54, "Europe/Madrid"),
        Place("Paris", 48.8566, 2.3522, "Europe/Paris"),
        Place("Amsterdam", 52.37, 4.9, "Europe/Amsterdam"),
        Place("London", 51.5, -0.12, "Europe/London")
    )
    private val paris = places[3]
    private val spring = LocalDate.of(2027, 4, 15)
    private val dates = (0L until 120L).map(spring::plusDays)

    private fun Place.sun(at: Instant) = AstronomyEngine.sunAltitude(at, coords)

    private fun Place.noon(date: LocalDate) = SkyAlmanac.solarDay(date, zone, coords).solarNoon

    @Test
    fun `a night lies between two noons, and the sun is down all through it`() {
        places.forEach { place ->
            dates.forEach { date ->
                val night = SkyScheduler.darkNight(date, place.zone, place.coords).night as? SkyOccurrence.At
                    ?: return@forEach
                val end = night.end!!
                val label = "${place.name}, $date: ${night.start} .. $end"
                assertTrue(label, night.start.isAfter(place.noon(date)) && end.isBefore(place.noon(date.plusDays(1))))
                var at = night.start.plusSeconds(60)
                while (at.isBefore(end.minusSeconds(60))) {
                    assertTrue("$label, sun up at $at", place.sun(at) < AstronomyEngine.ASTRONOMICAL_TWILIGHT)
                    at = at.plus(Duration.ofMinutes(20))
                }
            }
        }
    }

    @Test
    fun `no night is lost in the week its dusk crosses midnight`() {
        places.forEach { place ->
            dates.forEach { date ->
                val night = SkyScheduler.darkNight(date, place.zone, place.coords).night
                if (night is SkyOccurrence.At) return@forEach
                var at = place.noon(date)
                while (at.isBefore(place.noon(date.plusDays(1)))) {
                    // Half a degree of slack: a dip shorter than the engine's grid is not a night.
                    assertTrue("${place.name}, $date has a dark sky at $at", place.sun(at) > -18.5)
                    at = at.plus(Duration.ofMinutes(10))
                }
            }
        }
    }

    /** The case these tests exist for, so the fixture is known to hold it. */
    @Test
    fun `at Paris in June the evening's dusk is on the next date`() {
        val evening = LocalDate.of(2027, 6, 4)
        val night = SkyScheduler.darkNight(evening, paris.zone, paris.coords).night as SkyOccurrence.At
        assertEquals(evening.plusDays(1), night.start.atZone(paris.zone).toLocalDate())
        assertTrue(Duration.between(night.start, night.end) < Duration.ofHours(4))
    }

    @Test
    fun `an evening that ends before midnight is the calendar day's, to the millisecond`() {
        val milan = places[0]
        listOf(LocalDate.of(2026, 12, 23), LocalDate.of(2026, 3, 28), LocalDate.of(2026, 10, 24)).forEach { date ->
            val night = AstronomyEngine.sunNight(date, milan.zone, milan.coords, AstronomyEngine.ASTRONOMICAL_TWILIGHT)
            assertEquals(SkyAlmanac.solarDay(date, milan.zone, milan.coords).astronomicalDusk, night.dusk)
            assertEquals(SkyAlmanac.solarDay(date.plusDays(1), milan.zone, milan.coords).astronomicalDawn, night.dawn)
        }
    }

    @Test
    fun `nothing worth seeing is offered in daylight`() {
        places.forEach { place ->
            (0L until 120L step 6L).map(spring::plusDays).forEach { date ->
                WorthSeeing.of(date, place.zone, place.coords).forEach { sight ->
                    assertTrue(
                        "${place.name}, $date: ${sight.subject} at ${sight.best}",
                        place.sun(sight.best) < AstronomyEngine.CIVIL_TWILIGHT + 0.1
                    )
                }
            }
        }
    }

    @Test
    fun `a shower's night is one night`() {
        SkyJobCatalog.meteorShowers.forEach { job ->
            val peak = SkyScheduler.resolve(job, LocalDate.of(2027, 6, 1), paris.zone, paris.coords)
            if (peak is SkyOccurrence.At) {
                assertTrue("${job.id}: ${peak.start} .. ${peak.end}", Duration.between(peak.start, peak.end) < Duration.ofHours(16))
            }
        }
    }

    @Test
    fun `between midnight and the dusk the next dark window is the one about to open`() {
        val fivePastMidnight = LocalDateTime.of(2027, 6, 5, 0, 5).atZone(paris.zone).toInstant()
        val next = SkyScheduler.next(SkyJobCatalog.DarknessWindow, fivePastMidnight, paris.zone, paris.coords, limit = 2)
        val first = next.first() as SkyOccurrence.At
        assertTrue(Duration.between(fivePastMidnight, first.start) < Duration.ofHours(2))
        assertTrue("one after the other", (next[1] as SkyOccurrence.At).start.isAfter(first.end))
        assertNotNull(SkyScheduler.occurrenceAt(SkyJobCatalog.DarknessWindow, first.start, paris.zone, paris.coords))
    }

    // ------------------------------------------------------- the evening's light

    /** Trondheim, 63 degrees north: in May the blue hour begins before midnight and ends after. */
    private val trondheim = Place("Trondheim", 63.4305, 10.3951, "Europe/Oslo")

    @Test
    fun `an evening's blue hour is whole when it runs past midnight`() {
        var crossing = 0
        (places + trondheim).forEach { place ->
            dates.forEach { date ->
                val blue = SkyScheduler.resolve(SkyJobCatalog.BluePm, date, place.zone, place.coords)
                val label = "${place.name}, $date"
                if (blue !is SkyOccurrence.At) {
                    // None only where that night the sun does not get to six degrees under.
                    val low = SkyAlmanac.sunNight(date, place.zone, place.coords, AstronomyEngine.CIVIL_TWILIGHT)
                    assertEquals(label, null, low.dusk)
                    return@forEach
                }
                assertEquals(label, -4.0, place.sun(blue.start), 0.02)
                assertEquals(label, -6.0, place.sun(blue.end!!), 0.02)
                assertTrue(label, Duration.between(blue.start, blue.end) < Duration.ofHours(3))
                if (blue.start.atZone(place.zone).toLocalDate() != blue.end.atZone(place.zone).toLocalDate()) crossing++
            }
        }
        assertTrue("the fixture holds the case", crossing > 0)
    }

    @Test
    fun `an evening's golden hour ends at its own sunset`() {
        (places + trondheim).forEach { place ->
            dates.forEach { date ->
                val golden = SkyScheduler.resolve(SkyJobCatalog.GoldenPm, date, place.zone, place.coords)
                if (golden !is SkyOccurrence.At) return@forEach
                assertEquals(6.0, place.sun(golden.start), 0.02)
                assertEquals(AstronomyEngine.SUNRISE_ALTITUDE, place.sun(golden.end!!), 0.02)
                assertTrue(golden.end.isAfter(golden.start))
            }
        }
    }
}
