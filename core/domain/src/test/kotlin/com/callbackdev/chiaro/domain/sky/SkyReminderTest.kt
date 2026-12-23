package com.callbackdev.chiaro.domain.sky

import com.callbackdev.chiaro.domain.model.Coordinates
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The reminders of upstream Fase 16f: which one is next, and whether it is worth posting.
 * Both halves are pure, which is the point — the alarm plumbing has no opinions.
 */
class SkyReminderTest {

    private val milan = Coordinates(45.4642, 9.19)
    private val rome: ZoneId = ZoneId.of("Europe/Rome")

    private fun at(local: String): Instant =
        java.time.LocalDateTime.parse(local).atZone(rome).toInstant()

    private fun plan(
        now: String,
        vararg jobs: Pair<SkyJob, SkyLead>
    ) = SkyReminderPlanner.next(jobs.toList(), at(now), rome, milan)

    /**
     * Fase 27. The dark window is the night minus the moon now, so it is `∅` for every
     * night the moon is up from dusk to dawn — and those come in runs: measured over
     * 2026, nine consecutive nights at Milan, eleven at Edinburgh. The planner has to
     * walk out of one, or a subscribed reminder goes quiet for a week and a half.
     *
     * 26 June 2026 sits inside Milan's longest run of the year (it ends on 4 July), so
     * the answer here is a night on the far side of it.
     */
    @Test
    fun `a reminder walks out of a run of nights the moon owns`() {
        val start = at("2026-06-26T12:00")
        // The fixture has to be a run, or the test proves nothing.
        repeat(5) { day ->
            val date = java.time.LocalDate.of(2026, 6, 26).plusDays(day.toLong())
            assertTrue(
                "26 June + $day must be a moonlit night for this test to mean anything",
                SkyScheduler.resolve(SkyJobCatalog.DarknessWindow, date, rome, milan)
                    is SkyOccurrence.None
            )
        }
        val reminder = SkyReminderPlanner.next(
            listOf(SkyJobCatalog.DarknessWindow to SkyLead.THIRTY), start, rome, milan
        )
        assertNotNull("the run must not silence the reminder", reminder)
        assertTrue(reminder!!.fireAt.isAfter(start))
        // And it announces a night that really has a window.
        assertTrue(
            SkyScheduler.resolve(
                SkyJobCatalog.DarknessWindow,
                reminder.occurrenceAt.atZone(rome).toLocalDate(),
                rome,
                milan
            ) is SkyOccurrence.At ||
                SkyScheduler.resolve(
                    SkyJobCatalog.DarknessWindow,
                    reminder.occurrenceAt.atZone(rome).toLocalDate().minusDays(1),
                    rome,
                    milan
                ) is SkyOccurrence.At
        )
    }

    // ------------------------------------------------------------- the leads

    /**
     * There is no five-minute lead and there never will be. These ride inexact
     * alarms, which drift about ten minutes, so a five-minute lead can be delivered
     * AFTER the thing it announces. `VISION_SKY.md` offered `5m` in one section and
     * forbade it in another; the section that forbade it was right.
     */
    @Test
    fun `the shortest lead the app offers is fifteen minutes`() {
        val shortest = SkyLead.entries.mapNotNull { it.minutes }.min()
        assertEquals(15, shortest)
    }

    @Test
    fun `the leads cycle back round to off`() {
        var lead = SkyLead.OFF
        val seen = mutableListOf<String>()
        repeat(SkyLead.entries.size) {
            lead = lead.next()
            seen += lead.label
        }
        assertEquals(listOf("15m", "30m", "1h", "3h", "1d", "off"), seen)
    }

    // ---------------------------------------------------------- the planning

    @Test
    fun `the reminder lands its lead ahead of the occurrence`() {
        // Milan sets at 20:12 on 26 Aug 2026.
        val reminder = plan("2026-08-26T12:00", SkyJobCatalog.SunSet to SkyLead.THIRTY)!!
        assertEquals("sun.set", reminder.jobId)
        assertEquals(
            30,
            Duration.between(reminder.fireAt, reminder.occurrenceAt).toMinutes()
        )
    }

    @Test
    fun `a job with no lead schedules nothing`() {
        assertNull(plan("2026-08-26T12:00", SkyJobCatalog.SunSet to SkyLead.OFF))
    }

    @Test
    fun `the nearest reminder wins, whichever job it belongs to`() {
        val reminder = plan(
            "2026-08-26T12:00",
            SkyJobCatalog.SunSet to SkyLead.THIRTY,
            SkyJobCatalog.GoldenPm to SkyLead.FIFTEEN
        )!!
        // Golden hour opens at 19:32, so its 15-minute reminder (19:17) beats the
        // sunset's (19:42).
        assertEquals("golden_hour.pm", reminder.jobId)
    }

    /**
     * With a long lead the NEXT occurrence's reminder is already behind us, and the
     * honest answer is the one after it rather than nothing at all.
     */
    @Test
    fun `a lead longer than the gap looks past the next occurrence`() {
        // 18:00, sunset at 20:12, one-day lead: today's reminder was due yesterday.
        val reminder = plan("2026-08-26T18:00", SkyJobCatalog.SunSet to SkyLead.ONE_DAY)!!
        assertTrue(reminder.fireAt.isAfter(at("2026-08-26T18:00")))
        assertEquals(27, reminder.occurrenceAt.atZone(rome).dayOfMonth)
    }

    /**
     * One notification per job per occurrence, and the occurrence is identified to
     * the MINUTE: the engine's answer for one sunset moves by fractions of a second
     * between two evaluations, and a fingerprint that moved with it would dedup
     * nothing at all.
     */
    @Test
    fun `the fingerprint survives the engine answering twice`() {
        val first = plan("2026-08-26T12:00", SkyJobCatalog.SunSet to SkyLead.THIRTY)!!
        val again = plan("2026-08-26T12:34", SkyJobCatalog.SunSet to SkyLead.THIRTY)!!
        assertEquals(first.fingerprint, again.fingerprint)
    }

    @Test
    fun `two jobs at the same instant keep separate fingerprints`() {
        val sunset = plan("2026-08-26T12:00", SkyJobCatalog.SunSet to SkyLead.THIRTY)!!
        val golden = plan("2026-08-26T12:00", SkyJobCatalog.GoldenPm to SkyLead.THIRTY)!!
        assertTrue(sunset.fingerprint != golden.fingerprint)
    }

    // ------------------------------------------------------------ the policy

    private fun verdict(kind: SkyVerdictKind) = SkyVerdict(kind, cloudPct = 50)

    @Test
    fun `a reminder for something you cannot see is noise, unless you asked for it`() {
        assertEquals(
            SkyReminderPolicy.Decision.SUPPRESSED_FAIL,
            SkyReminderPolicy.decide(
                SkyJobCatalog.SunSet, verdict(SkyVerdictKind.FAIL), notifyOnFail = false
            )
        )
        assertEquals(
            SkyReminderPolicy.Decision.SEND,
            SkyReminderPolicy.decide(
                SkyJobCatalog.SunSet, verdict(SkyVerdictKind.FAIL), notifyOnFail = true
            )
        )
    }

    /**
     * The `? unknown` rule, and the distinction is `visibilityDependent` rather than
     * `observable`: a sunset happens whether or not anyone can see it, and you may
     * have somewhere to be at dusk; a shower's peak is only an event if the sky is
     * clear, so a reminder the app cannot vouch for is noise.
     */
    @Test
    fun `an unknown verdict is sent for what happens anyway and withheld for the rest`() {
        assertEquals(
            SkyReminderPolicy.Decision.SEND,
            SkyReminderPolicy.decide(
                SkyJobCatalog.SunSet, verdict(SkyVerdictKind.UNKNOWN), notifyOnFail = false
            )
        )
        assertEquals(
            SkyReminderPolicy.Decision.SUPPRESSED_UNKNOWN,
            SkyReminderPolicy.decide(
                requireNotNull(SkyJobCatalog.byId("meteor.perseids.peak")),
                verdict(SkyVerdictKind.UNKNOWN),
                notifyOnFail = false
            )
        )
    }

    @Test
    fun `a pass and an unstable sky both go out`() {
        listOf(SkyVerdictKind.PASS, SkyVerdictKind.UNSTABLE).forEach { kind ->
            assertEquals(
                kind.toString(),
                SkyReminderPolicy.Decision.SEND,
                SkyReminderPolicy.decide(SkyJobCatalog.SunSet, verdict(kind), false)
            )
        }
    }

    @Test
    fun `a job with no verdict at all is never suppressed`() {
        // The moments of pure geometry: nothing about the sky can spoil them, so
        // there is nothing for the policy to withhold them over.
        assertEquals(
            SkyReminderPolicy.Decision.SEND,
            SkyReminderPolicy.decide(SkyJobCatalog.SolsticeWinter, null, notifyOnFail = false)
        )
    }

    // --- when the reminder leaves the shade (7 dic 2026) ---

    @Test
    fun `a window's reminder leaves at its far end, an instant's half an hour after it`() {
        val start = at("2026-12-07T16:20")
        val end = at("2026-12-07T16:55")
        assertEquals(SkyJobShape.RANGE, SkyJobCatalog.GoldenPm.shape)
        assertEquals(end, SkyReminderPlanner.over(SkyJobCatalog.GoldenPm, start, end))
        val sunset = SkyJobCatalog.all.first { it.shape == SkyJobShape.INSTANT }
        assertEquals(at("2026-12-07T16:50"), SkyReminderPlanner.over(sunset, start, null))
        // A window whose end was not found again is left to the reader.
        assertNull(SkyReminderPlanner.over(SkyJobCatalog.GoldenPm, start, null))
    }

    @Test
    fun `a reminder delivered past its moment is not posted`() {
        val over = at("2026-12-07T16:50")
        assertTrue(SkyReminderPlanner.late(over, at("2026-12-07T16:50")))
        assertTrue(SkyReminderPlanner.late(over, at("2026-12-07T18:00")))
        assertFalse(SkyReminderPlanner.late(over, at("2026-12-07T16:49")))
        // A window whose end is unknown is never too late to be told.
        assertFalse(SkyReminderPlanner.late(null, at("2026-12-08T03:00")))
    }

    // ------------------------------------------------ one alarm, every reminder due with it

    private fun due(after: Instant, until: Instant, vararg jobs: Pair<SkyJob, SkyLead>) =
        SkyReminderPlanner.due(jobs.toList(), after, until, rome, milan)

    /** The sun comes up and the morning's golden hour begins: one instant, two bells. */
    @Test
    fun `two reminders of the same instant are both due`() {
        val jobs = arrayOf(SkyJobCatalog.SunRise to SkyLead.THIRTY, SkyJobCatalog.GoldenAm to SkyLead.THIRTY)
        val first = plan("2026-12-23T00:00", *jobs)!!
        val due = due(first.fireAt.minusMillis(1), first.fireAt.plusSeconds(60), *jobs)
        assertEquals(setOf("sun.rise", "golden_hour.am"), due.map { it.jobId }.toSet())
        assertEquals(1, due.map { it.occurrenceAt }.distinct().size)
    }

    @Test
    fun `what comes due while the alarm is held back is due with it, and nothing else`() {
        // Sunset at half an hour, the civil dusk an hour before it: three minutes apart.
        val jobs = arrayOf(SkyJobCatalog.SunSet to SkyLead.THIRTY, SkyJobCatalog.CivilPm to SkyLead.ONE_HOUR)
        val first = plan("2026-12-23T12:00", *jobs)!!
        val from = first.fireAt.minusMillis(1)
        assertEquals(1, due(from, first.fireAt, *jobs).size)
        assertEquals(2, due(from, first.fireAt.plus(Duration.ofMinutes(10)), *jobs).size)
        assertEquals(emptyList<SkyReminder>(), due(first.fireAt.plus(Duration.ofMinutes(10)), first.fireAt.plus(Duration.ofMinutes(20)), *jobs))
    }

    @Test
    fun `an armed reminder past its time is read again, an armed one ahead is not`() {
        val now = at("2026-12-23T16:20")
        assertEquals(now, SkyReminderPlanner.readFrom(null, now))
        assertEquals(now, SkyReminderPlanner.readFrom(now.plusSeconds(600), now))
        val held = now.minusSeconds(300)
        assertTrue(SkyReminderPlanner.readFrom(held, now).isBefore(held))
        // A phone off for a week does not walk the week again.
        assertEquals(now.minus(Duration.ofDays(1)), SkyReminderPlanner.readFrom(now.minus(Duration.ofDays(7)), now))
    }
}
