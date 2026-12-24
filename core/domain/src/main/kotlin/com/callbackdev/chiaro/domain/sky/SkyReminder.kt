package com.callbackdev.chiaro.domain.sky

import java.time.Duration
import java.time.Instant

/**
 * The leads a `--notify` token can hold (upstream Fase 16f), in the order it cycles them.
 *
 * **`off` and then fifteen minutes.** There is no five-minute lead and there never
 * will be: these reminders ride inexact alarms (`VISION_SKY.md` §10), which drift by
 * about ten minutes, so a five-minute lead can be delivered after the thing it
 * announces. That is not a shorter lead, it is a lie — the draft offered `5m` in one
 * section and forbade it in another, and the section that forbade it was right.
 */
enum class SkyLead(val minutes: Int?, val label: String) {
    OFF(null, "off"),
    FIFTEEN(15, "15m"),
    THIRTY(30, "30m"),
    ONE_HOUR(60, "1h"),
    THREE_HOURS(180, "3h"),
    ONE_DAY(24 * 60, "1d");

    fun next(): SkyLead = entries[(ordinal + 1) % entries.size]

    companion object {
        /** The lead a job added from the catalog starts with (`notify_default`). */
        val Default = THIRTY

        fun ofMinutes(minutes: Int?): SkyLead =
            entries.firstOrNull { it.minutes == minutes } ?: OFF
    }
}

/** One reminder waiting to be delivered: which job, for which occurrence, when. */
data class SkyReminder(
    val jobId: String,
    /** When the alarm should fire. */
    val fireAt: Instant,
    /** The occurrence it announces — half of the dedup fingerprint. */
    val occurrenceAt: Instant
) {
    /**
     * One notification per job per occurrence. The occurrence is identified to the
     * MINUTE, not the second: the engine's answer for one sunset moves by fractions
     * of a second between two evaluations, and a fingerprint that moved with it would
     * dedup nothing at all.
     */
    val fingerprint: String get() = "$jobId@${occurrenceAt.epochSecond / 60}"
}

/**
 * Works out which reminder is next (upstream Fase 16f). Pure: subscriptions and a clock
 * reading in, at most one reminder out.
 *
 * **One at a time.** The app arms a single alarm for the nearest reminder and, when
 * it fires, arms the following one. A queue of twenty alarms would buy nothing — the
 * schedule is recomputed on every fetch anyway — and would cost twenty wakeups to
 * cancel every time the user edited a line.
 *
 * What one alarm must not do is stand for one reminder only (23 dic 2026): two moments can
 * begin at the same instant (the sunrise and the morning's golden hour, the civil dawn and
 * the blue hour), and an inexact alarm fires late enough for a second one to come due
 * meanwhile. So the alarm that fires answers for everything [due] by then.
 */
object SkyReminderPlanner {

    /**
     * When a reminder's moment is over, and its notification leaves the shade (7 dic 2026, the
     * committente): a window at its far end [end]; an instant [InstantLingers] after [start],
     * long enough to be read by someone who was looking at the sky and not at the phone, short
     * enough that the reminder of a sunset is not read as the evening goes on. A window whose
     * end could not be found again is left to the reader: closing it on a guess could take it
     * away in the middle of the night it announces.
     */
    fun over(job: SkyJob, start: Instant, end: Instant?): Instant? = when (job.shape) {
        SkyJobShape.RANGE -> end
        SkyJobShape.INSTANT -> start.plus(InstantLingers)
    }

    /** How long the reminder of an instant stays after it: half an hour. */
    val InstantLingers: Duration = Duration.ofMinutes(30)

    /**
     * Whether a reminder delivered at [now] comes too late to be posted: its moment is [over].
     * An inexact alarm the device held back (Doze, a long sleep) can fire past it, and a
     * reminder of a moment that is over announces nothing, and posted then its timer could
     * not take it away.
     */
    fun late(over: Instant?, now: Instant): Boolean = over != null && !now.isBefore(over)

    fun next(
        subscriptions: List<Pair<SkyJob, SkyLead>>,
        now: Instant,
        zone: java.time.ZoneId,
        coordinates: com.callbackdev.chiaro.domain.model.Coordinates
    ): SkyReminder? = subscriptions
        .asSequence()
        .filter { (_, lead) -> lead.minutes != null }
        .mapNotNull { (job, lead) -> reminderFor(job, lead, now, zone, coordinates) }
        .minByOrNull { it.fireAt }

    /**
     * Every reminder that came due after [after] and by [until], the earliest first: what a
     * single alarm armed for the first of them has to deliver when it fires.
     */
    fun due(
        subscriptions: List<Pair<SkyJob, SkyLead>>,
        after: Instant,
        until: Instant,
        zone: java.time.ZoneId,
        coordinates: com.callbackdev.chiaro.domain.model.Coordinates
    ): List<SkyReminder> = subscriptions
        .flatMap { (job, lead) ->
            generateSequence(reminderFor(job, lead, after, zone, coordinates)) {
                reminderFor(job, lead, it.fireAt, zone, coordinates)
            }.takeWhile { !it.fireAt.isAfter(until) }.toList()
        }
        .sortedBy { it.fireAt }

    /**
     * Where the next plan starts reading: after [now], or just before a reminder that was
     * [armed] and whose alarm has not fired yet though its time is past. The device holds
     * an inexact alarm back, and in those minutes the app can start or the periodic job
     * run: re-arming from [now] replaced the held alarm with the next one, and the reminder
     * was gone. Never further back than [CatchUp], for a phone that was off for a week.
     */
    fun readFrom(armed: Instant?, now: Instant): Instant =
        if (armed == null || armed.isAfter(now)) now
        else maxOf(armed.minusMillis(1), now.minus(CatchUp))

    /** The longest lead: past it, the moment a reminder announces has begun. */
    private val CatchUp: Duration = Duration.ofDays(1)

    /**
     * The next occurrence of [job] whose reminder is still ahead of [now].
     *
     * Looks at more than one occurrence on purpose: with a one-day lead the NEXT
     * sunset's reminder is already behind us, and the honest answer is the one after
     * it rather than nothing at all.
     */
    private fun reminderFor(
        job: SkyJob,
        lead: SkyLead,
        now: Instant,
        zone: java.time.ZoneId,
        coordinates: com.callbackdev.chiaro.domain.model.Coordinates
    ): SkyReminder? {
        val minutes = lead.minutes ?: return null
        fun search(limit: Int): SkyReminder? = SkyScheduler
            .next(job, now, zone, coordinates, limit = limit)
            .filterIsInstance<SkyOccurrence.At>()
            .asSequence()
            .map { SkyReminder(job.id, it.start.minus(Duration.ofMinutes(minutes.toLong())), it.start) }
            .firstOrNull { it.fireAt.isAfter(now) }
        // Shallow first, deep only if the shallow walk found nothing: the deep one
        // exists for one case and paying for it on every job would be a walk of the
        // almanac per subscription, every re-arm.
        return search(LOOKAHEAD) ?: search(DEEP_LOOKAHEAD)
    }

    /** Enough occurrences that even a one-day lead finds one still in the future. */
    private const val LOOKAHEAD = 3

    /**
     * And enough to walk out of a run of nights the sky simply does not have (Fase 27).
     *
     * Since the dark window became the astronomical night minus the moon, it is `∅`
     * for every night the moon is up from dusk to dawn — and those come in runs.
     * Measured over 2026: **9 consecutive nights at Milan, 10 at Copenhagen, 11 at
     * Edinburgh**, 6 as far south as Palermo. At `LOOKAHEAD` a subscribed dark-window
     * reminder would have gone quiet for a week and a half at a time and come back
     * with no explanation, which is a worse failure than the one this phase fixed.
     *
     * Sixteen covers the worst measured run with a one-day lead on top and a margin
     * that is not a coincidence to re-measure every year.
     */
    private const val DEEP_LOOKAHEAD = 16
}
