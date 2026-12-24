package com.callbackdev.chiaro.domain.sky

import com.callbackdev.chiaro.domain.model.Coordinates
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/** Why a job has no occurrence on a given day — the `∅ not scheduled` state's cause. */
enum class SkyNotScheduled {
    /** The sun does not set today: above the horizon for the whole local day. */
    POLAR_DAY,

    /** The sun does not rise today. */
    POLAR_NIGHT,

    /** No moonrise (or moonset) falls inside this calendar day — happens ~monthly. */
    MOON_ABSENT,

    /** The sun never gets 18° below the horizon: no astronomical darkness tonight. */
    NO_DARKNESS,

    /**
     * The opposite sky with the same empty window (8 set 2026): the sun never climbs
     * back UP to 18° below the horizon, so the day has no dusk and no dawn because it
     * is dark throughout — the deep polar night, above 84.6° of latitude at the
     * solstice. Told apart from [NO_DARKNESS] because the two sentences a screen would
     * print for them are each other's reverse.
     */
    DARK_ALL_DAY,

    /** The night is astronomically dark all year here: there are no white nights. */
    DARKNESS_ALL_YEAR,

    /**
     * The ecliptic lies too flat on the horizon for the zodiacal light to stand out
     * of it — a fact about the season, not about tonight's weather.
     */
    ECLIPTIC_TOO_FLAT,

    /** The galactic core does not get high enough above the horizon tonight. */
    CORE_TOO_LOW,

    /** No eclipse of this kind is visible from here inside the search horizon. */
    NO_ECLIPSE_AHEAD,

    /**
     * The sky gets astronomically dark tonight and the moon is up for every minute of
     * it, so there is no genuinely dark window (Fase 27). A fact about where the moon
     * is in its cycle, and the one the guide page has always described: "some nights
     * the window is the whole night, some nights it is ninety minutes, and some
     * nights there is none at all."
     */
    MOON_ALL_NIGHT,

    /**
     * The moon is not the thin crescent earthshine needs (Fase 28): either it is out
     * of the sky's glare and too fat for the ashen light to show, or it is so new that
     * it is still inside the sun's.
     */
    MOON_NOT_CRESCENT,

    /**
     * The planet is in the sky but not high enough to be a sight — usually because it
     * is on its way behind the sun. A fact about where it is this month.
     */
    PLANET_TOO_LOW,

    /**
     * The planet is up and high enough, and too faint to be told from the stars round it
     * (Fase 16, step 16.8): Mars on the far side of its orbit. A fact about these months.
     */
    PLANET_TOO_FAINT,

    /** No close approach of this pair is visible from here inside the search horizon. */
    NO_CONJUNCTION_AHEAD,

    /** No full moon rises inside the twilight here inside the search window. */
    NO_MOONRISE_AT_DUSK
}

/**
 * One resolved line of `sky.crontab`. [SkyOccurrence.At] carries the instant (and the
 * far end, for a job shaped as a window); [SkyOccurrence.None] carries the reason
 * there isn't one.
 *
 * There is deliberately no third case for "we could not work it out". The whole
 * module is local computation: given a latitude and a date the answer exists, and if
 * it doesn't exist the reason is a fact about the sky, not about the app.
 */
sealed interface SkyOccurrence {
    val job: SkyJob

    data class At(
        override val job: SkyJob,
        val start: Instant,
        /** Null for an instant job; the far end for a window. */
        val end: Instant? = null
    ) : SkyOccurrence {
        val isRange: Boolean get() = end != null
    }

    data class None(override val job: SkyJob, val reason: SkyNotScheduled) : SkyOccurrence
}

/**
 * Turns a subscribed [SkyJob] into the occurrences that follow a given instant (Fase
 * 16b). Pure, like [AstronomyEngine] under it: coordinates, zone, an instant in, a
 * list of occurrences out.
 *
 * **Everything is resolved in the CITY's zone**, never the phone's. A sunrise in
 * Tokyo rendered on Rome's clock is the file lying, and the zone is the one piece of
 * context that has to travel all the way down from the active city to this call.
 *
 * The daily jobs walk forward one local calendar day at a time — `date.plusDays(1)`,
 * not "+24 hours" — so a DST switch shortens or lengthens the day the way the clock
 * really does instead of leaving an hour unsearched.
 *
 * Solar and lunar days come through [SkyAlmanac] rather than straight from the
 * engine: `sky.crontab` resolves every subscribed job against the same date, and
 * without the memo one screen would recompute one day thirty-two times.
 */
object SkyScheduler {

    /** The occurrence of [job] on the local day [date], with the reason when there is none. */
    fun resolve(
        job: SkyJob,
        date: LocalDate,
        zone: ZoneId,
        coords: Coordinates
    ): SkyOccurrence {
        MeteorShowerTable.showerOf(job.id)?.let { return meteorPeak(job, it, date.year, zone, coords) }
        return when (job.id) {
            SkyJobCatalog.SunRise.id -> solar(job, date, zone, coords) { it.sunrise }
            SkyJobCatalog.SunSet.id -> solar(job, date, zone, coords) { it.sunset }
            SkyJobCatalog.SolarNoon.id -> SkyOccurrence.At(
                job, SkyAlmanac.solarDay(date, zone, coords).solarNoon
            )
            SkyJobCatalog.CivilAm.id -> solar(job, date, zone, coords) { it.civilDawn }
            SkyJobCatalog.CivilPm.id -> solar(job, date, zone, coords) { it.civilDusk }
            SkyJobCatalog.NauticalAm.id -> solar(job, date, zone, coords) { it.nauticalDawn }
            SkyJobCatalog.NauticalPm.id -> solar(job, date, zone, coords) { it.nauticalDusk }
            SkyJobCatalog.AstronomicalAm.id -> solar(job, date, zone, coords) { it.astronomicalDawn }
            SkyJobCatalog.AstronomicalPm.id -> solar(job, date, zone, coords) { it.astronomicalDusk }
            SkyJobCatalog.GoldenAm.id -> solarRange(job, date, zone, coords) { it.goldenHourMorning }
            SkyJobCatalog.GoldenPm.id -> solarRange(job, date, zone, coords) {
                SkyAlmanac.goldenEvening(date, zone, coords)
            }
            SkyJobCatalog.BlueAm.id -> solarRange(job, date, zone, coords) { it.blueHourMorning }
            SkyJobCatalog.BluePm.id -> solarRange(job, date, zone, coords) {
                SkyAlmanac.blueEvening(date, zone, coords)
            }
            SkyJobCatalog.DarknessWindow.id -> darkness(job, date, zone, coords)
            SkyJobCatalog.MilkyWayCore.id -> milkyWayCore(job, date, zone, coords)
            SkyJobCatalog.ZodiacalPm.id -> zodiacal(job, date, zone, coords, evening = true)
            SkyJobCatalog.ZodiacalAm.id -> zodiacal(job, date, zone, coords, evening = false)
            SkyJobCatalog.MoonRise.id -> lunar(job, date, zone, coords) { it.moonrise }
            SkyJobCatalog.MoonSet.id -> lunar(job, date, zone, coords) { it.moonset }
            // The phase is a statement about the day, so it lands at local noon —
            // the same instant its illumination is measured at.
            SkyJobCatalog.MoonToday.id -> SkyOccurrence.At(
                job, date.atTime(LocalTime.NOON).atZone(zone).toInstant()
            )
            SkyJobCatalog.MoonPhase.id -> SkyOccurrence.At(
                job,
                AstronomyEngine.nextMoonQuarter(date.atStartOfDay(zone).toInstant()).at
            )
            in QuarterJobs.keys -> SkyOccurrence.At(
                job,
                AstronomyEngine.nextMoonQuarter(
                    date.atStartOfDay(zone).toInstant(), QuarterJobs.getValue(job.id)
                ).at
            )
            SkyJobCatalog.MoonClosestFull.id -> yearly(job, date, zone, coords) {
                YearEvents.closestFullMoon(date.year)
            }
            SkyJobCatalog.MoonFullAtDusk.id ->
                SkyAlmanac.fullMoonAtDusk(date, zone, coords)
                    ?.let { SkyOccurrence.At(job, it) }
                    ?: SkyOccurrence.None(job, SkyNotScheduled.NO_MOONRISE_AT_DUSK)
            SkyJobCatalog.EarthshinePm.id ->
                sight(job, SkySights.earthshine(date, zone, coords, evening = true))
            SkyJobCatalog.EarthshineAm.id ->
                sight(job, SkySights.earthshine(date, zone, coords, evening = false))
            SkyJobCatalog.VenusEvening.id -> sight(
                job, SkySights.planetWindow(Planet.VENUS, date, zone, coords, evening = true)
            )
            SkyJobCatalog.VenusMorning.id -> sight(
                job, SkySights.planetWindow(Planet.VENUS, date, zone, coords, evening = false)
            )
            SkyJobCatalog.JupiterNight.id ->
                sight(job, SkySights.planetNight(Planet.JUPITER, date, zone, coords))
            SkyJobCatalog.MarsNight.id ->
                sight(job, SkySights.planetNight(Planet.MARS, date, zone, coords))
            SkyJobCatalog.SaturnNight.id ->
                sight(job, SkySights.planetNight(Planet.SATURN, date, zone, coords))
            in ConjunctionJobs.keys -> {
                val (a, b) = ConjunctionJobs.getValue(job.id)
                SkyAlmanac.conjunction(a, b, date, zone, coords)
                    ?.let { SkyOccurrence.At(job, it.at) }
                    ?: SkyOccurrence.None(job, SkyNotScheduled.NO_CONJUNCTION_AHEAD)
            }
            SkyJobCatalog.LunarEclipse.id -> lunarEclipse(job, date, zone, coords)
            SkyJobCatalog.SolarEclipse.id -> solarEclipse(job, date, zone, coords)
            SkyJobCatalog.EquinoxSpring.id -> season(job, date.year, Season.MARCH_EQUINOX)
            SkyJobCatalog.SolsticeSummer.id -> season(job, date.year, Season.JUNE_SOLSTICE)
            SkyJobCatalog.EquinoxAutumn.id -> season(job, date.year, Season.SEPTEMBER_EQUINOX)
            SkyJobCatalog.SolsticeWinter.id -> season(job, date.year, Season.DECEMBER_SOLSTICE)
            SkyJobCatalog.Perihelion.id -> yearly(job, date, zone, coords) {
                YearEvents.perihelion(date.year)
            }
            SkyJobCatalog.Aphelion.id -> yearly(job, date, zone, coords) {
                YearEvents.aphelion(date.year)
            }
            SkyJobCatalog.EarliestSunset.id -> yearly(job, date, zone, coords) {
                YearEvents.earliestSunset(date.year, zone, coords)
            }
            SkyJobCatalog.LatestSunrise.id -> yearly(job, date, zone, coords) {
                YearEvents.latestSunrise(date.year, zone, coords)
            }
            SkyJobCatalog.WhiteNightsStart.id -> whiteNight(job, date, zone, coords) {
                YearEvents.whiteNightsStart(date.year, zone, coords)
            }
            SkyJobCatalog.WhiteNightsEnd.id -> whiteNight(job, date, zone, coords) {
                YearEvents.whiteNightsEnd(date.year, zone, coords)
            }
            else -> error("unknown sky job ${job.id}")
        }
    }

    /**
     * The next [limit] occurrences of [job] strictly after [from].
     *
     * A day (or a year) whose answer is `∅` is REPORTED, not skipped: "the moon does
     * not rise today" is the occurrence, and a scheduler that quietly jumped to the
     * next day that worked would turn a fact about the sky into a gap in the file.
     */
    fun next(
        job: SkyJob,
        from: Instant,
        zone: ZoneId,
        coords: Coordinates,
        limit: Int = 1
    ): List<SkyOccurrence> {
        require(limit > 0) { "limit must be positive" }
        val results = mutableListOf<SkyOccurrence>()
        // An annual job's answer does not have to fall in its own year — the latest
        // sunrise of the winter of 2026 is a morning in January 2027 — so the walk
        // starts a year back and lets the "after `from`" filter below do the work.
        // Anything already past is dropped there; nothing else moves.
        val today = from.atZone(zone).toLocalDate()
        var date = if (job.kind == SkyJobKind.ANNUAL) today.minusYears(1) else today
        // A daily window is dated the evening it belongs to and can open after midnight
        // (the dark of a June night at Paris, the core of the Milky Way in spring): last
        // evening's may still be ahead. Only when it is: its `∅` is yesterday's news.
        if (job.kind == SkyJobKind.DAILY) {
            val lastEvening = resolve(job, today.minusDays(1), zone, coords)
            if (lastEvening is SkyOccurrence.At && lastEvening.start.isAfter(from)) results += lastEvening
        }
        var guard = 0
        while (results.size < limit && guard++ < MAX_STEPS) {
            val occurrence = resolve(job, date, zone, coords)
            val startsAfter = occurrence !is SkyOccurrence.At || occurrence.start.isAfter(from)
            if (startsAfter) results += occurrence
            date = when (job.kind) {
                SkyJobKind.DAILY -> date.plusDays(1)
                // A polling job has one "next" by definition: the following quarter
                // is found from the one just returned, not from the following day.
                SkyJobKind.POLLING -> return pollingSeries(job, from, zone, coords, limit)
                SkyJobKind.ANNUAL -> date.plusYears(1).withDayOfYear(1)
            }
        }
        return results
    }

    /**
     * The occurrence of [job] that starts at [start], whole, or null when none does
     * (10 nov 2026). A reminder carries the instant its occurrence starts at and nothing
     * else; the far end is found again here, so the reminder can judge the window the row
     * judges. Looked for on the day of [start], on the day before (a window dated the
     * evening it begins on) and a year back (an annual answer that falls in the January
     * after its year), to the minute: an alarm keeps whole seconds.
     */
    fun occurrenceAt(job: SkyJob, start: Instant, zone: ZoneId, coords: Coordinates): SkyOccurrence.At? {
        val date = start.atZone(zone).toLocalDate()
        return sequenceOf(date, date.minusDays(1), date.minusYears(1))
            .map { resolve(job, it, zone, coords) }
            .filterIsInstance<SkyOccurrence.At>()
            .firstOrNull { Duration.between(it.start, start).abs() < Duration.ofMinutes(1) }
    }

    /** The first of [jobs] to fire after [from] — the crontab header's `# next:` line. */
    fun nextToFire(
        jobs: List<SkyJob>,
        from: Instant,
        zone: ZoneId,
        coords: Coordinates
    ): SkyOccurrence.At? = jobs
        .flatMap { next(it, from, zone, coords, limit = 1) }
        .filterIsInstance<SkyOccurrence.At>()
        .minByOrNull { it.start }

    // ------------------------------------------------------------- resolution

    private inline fun solar(
        job: SkyJob,
        date: LocalDate,
        zone: ZoneId,
        coords: Coordinates,
        pick: (SolarDay) -> Instant?
    ): SkyOccurrence {
        val day = SkyAlmanac.solarDay(date, zone, coords)
        val instant = pick(day) ?: return SkyOccurrence.None(job, polarReason(day))
        return SkyOccurrence.At(job, instant)
    }

    private inline fun solarRange(
        job: SkyJob,
        date: LocalDate,
        zone: ZoneId,
        coords: Coordinates,
        pick: (SolarDay) -> ClosedRange<Instant>?
    ): SkyOccurrence {
        val day = SkyAlmanac.solarDay(date, zone, coords)
        val range = pick(day) ?: return SkyOccurrence.None(job, polarReason(day))
        return SkyOccurrence.At(job, range.start, range.endInclusive)
    }

    private inline fun lunar(
        job: SkyJob,
        date: LocalDate,
        zone: ZoneId,
        coords: Coordinates,
        pick: (LunarDay) -> Instant?
    ): SkyOccurrence {
        val instant = pick(SkyAlmanac.lunarDay(date, zone, coords))
            ?: return SkyOccurrence.None(job, SkyNotScheduled.MOON_ABSENT)
        return SkyOccurrence.At(job, instant)
    }

    /**
     * The astronomical night of [date] and the genuinely dark window inside it
     * (Fase 27).
     *
     * Two answers because the screen needs both and they are not the same fact: the
     * hero prints the dark window, and the line under it can only say WHY the window
     * is short — or missing — if it still knows how long the night was.
     */
    data class DarkNight(
        /** Astronomical dusk to tomorrow's dawn, or the reason there is none. */
        val night: SkyOccurrence,
        /** The longest moonless stretch of it: the job's own answer. */
        val moonless: SkyOccurrence
    )

    /**
     * The dark window of [date]: astronomical night **minus the hours the moon is up**.
     *
     * The intersection is the whole point of the line, and until Fase 27 it was only
     * ever in the prose: the guide page promised "the sun far enough down AND the moon
     * not up", the card printed dusk-to-dawn whatever the moon was doing, and the moon
     * came back at the far end as a verdict the window itself contradicted. A gibbous
     * moon washes out a faint galaxy as thoroughly as twilight does, so an hour with
     * one in the sky is not part of a dark window and never was.
     *
     * The **longest** moonless run, not the first: a moon that rises at ten and sets at
     * three leaves a sliver before it and the hours after it, and handing over the
     * sliver because it happens first would be the answer nobody wants about half the
     * time.
     *
     * No floor on the length. A twelve-minute window is a strange thing to be told and
     * it is true, and inventing a threshold under which the app calls it `∅` would
     * trade a fact for a tidier screen — the trade this module exists to refuse.
     */
    fun darkNight(date: LocalDate, zone: ZoneId, coords: Coordinates): DarkNight {
        val night = astronomicalNight(SkyJobCatalog.DarknessWindow, date, zone, coords)
        if (night !is SkyOccurrence.At) return DarkNight(night, night)
        val end = night.end ?: night.start
        val moonless = AstronomyEngine.moonDownRuns(night.start, end, coords)
            .maxByOrNull { Duration.between(it.start, it.endInclusive) }
            ?: return DarkNight(
                night,
                SkyOccurrence.None(SkyJobCatalog.DarknessWindow, SkyNotScheduled.MOON_ALL_NIGHT)
            )
        return DarkNight(
            night,
            SkyOccurrence.At(SkyJobCatalog.DarknessWindow, moonless.start, moonless.endInclusive)
        )
    }

    private fun darkness(
        job: SkyJob,
        date: LocalDate,
        zone: ZoneId,
        coords: Coordinates
    ): SkyOccurrence = darkNight(date, zone, coords).moonless.retarget(job)

    /**
     * Astronomical dusk tonight to astronomical dawn tomorrow. Deliberately NOT the
     * dusk-to-dawn pair inside one calendar day: those are the two ends of two
     * different nights, and a window that ran from tonight's dusk back to this
     * morning's dawn would be a negative-length night rendered as a fact.
     *
     * Nor the dusk inside [date] and the dawn inside the next day, which is what it was
     * until 23 dic 2026: see [AstronomyEngine.sunNight] on the dusk that comes after
     * midnight.
     */
    private fun astronomicalNight(
        job: SkyJob,
        date: LocalDate,
        zone: ZoneId,
        coords: Coordinates
    ): SkyOccurrence {
        val tonight = SkyAlmanac.solarDay(date, zone, coords)
        val (dusk, dawn) = SkyAlmanac.sunNight(date, zone, coords, AstronomyEngine.ASTRONOMICAL_TWILIGHT)
        if (dusk == null || dawn == null) {
            // Two opposite skies have no window, and until 8 set 2026 both were called
            // NO_DARKNESS: the sun that never sinks 18° under the horizon (a white
            // night), and the sun that never climbs back UP to 18° under — the deep
            // polar night, above 84.6° of latitude at the solstice, where it is dark at
            // noon. "The sky never gets fully dark" is the exact reverse of that sky.
            // The night is judged at its brightest, tonight's solar noon: still under
            // astronomical twilight there means there was never a twilight to wait for.
            val darkAllDay = tonight.sunDownAllDay &&
                AstronomyEngine.sunAltitude(tonight.solarNoon, coords) <
                AstronomyEngine.ASTRONOMICAL_TWILIGHT
            return SkyOccurrence.None(
                job,
                if (darkAllDay) SkyNotScheduled.DARK_ALL_DAY else SkyNotScheduled.NO_DARKNESS
            )
        }
        return SkyOccurrence.At(job, dusk, dawn)
    }

    /**
     * The galactic core, high enough to be worth looking at, inside tonight's dark
     * window: the intersection of two windows the module already computes, which is
     * what makes it a line worth having rather than a second name for `darkness`.
     *
     * Ten degrees is the threshold. Lower than that the core sits in the horizon
     * murk, and at Milan's latitude it never climbs past sixteen, so a stricter
     * number would delete the whole of Italy from the answer.
     */
    private fun milkyWayCore(
        job: SkyJob,
        date: LocalDate,
        zone: ZoneId,
        coords: Coordinates
    ): SkyOccurrence {
        // No dark window, no core: the window's own reason travels with the answer,
        // so a polar night is not renamed a white night on the way through — and
        // since Fase 27 a moonlit night reaches here as `MOON_ALL_NIGHT` rather than
        // as a core window nobody could have seen through the moonlight.
        val dark = when (val tonight = darkness(job, date, zone, coords)) {
            is SkyOccurrence.At -> tonight
            is SkyOccurrence.None -> return tonight
        }
        val window = AstronomyEngine.galacticCoreAbove(
            dark.start, dark.end ?: dark.start, coords, CORE_MIN_ALTITUDE
        ) ?: return SkyOccurrence.None(job, SkyNotScheduled.CORE_TOO_LOW)
        return SkyOccurrence.At(job, window.start, window.endInclusive)
    }

    /**
     * The zodiacal light: the ninety minutes at the dark end of twilight, on the
     * nights the ecliptic stands steeply enough out of the horizon for the dust along
     * it to be a cone rather than a smear.
     *
     * Fifty degrees, measured for the ecliptic point a quarter-turn from the sun,
     * picks out the evenings of late winter and the mornings of autumn at mid-northern
     * latitudes — which is where the observing guides put them.
     */
    private fun zodiacal(
        job: SkyJob,
        date: LocalDate,
        zone: ZoneId,
        coords: Coordinates,
        evening: Boolean
    ): SkyOccurrence {
        val day = SkyAlmanac.solarDay(date, zone, coords)
        val edge = (if (evening) day.astronomicalDusk else day.astronomicalDawn)
            ?: return SkyOccurrence.None(job, polarReason(day))
        if (AstronomyEngine.eclipticStand(edge, coords, evening) < ECLIPTIC_MIN_STAND) {
            return SkyOccurrence.None(job, SkyNotScheduled.ECLIPTIC_TOO_FLAT)
        }
        return if (evening) {
            SkyOccurrence.At(job, edge, edge.plus(ZODIACAL_WINDOW))
        } else {
            SkyOccurrence.At(job, edge.minus(ZODIACAL_WINDOW), edge)
        }
    }

    /**
     * The next lunar eclipse the moon is up for here, as the window that can actually
     * be watched — the umbral phase clipped to the moon being above the horizon.
     */
    private fun lunarEclipse(
        job: SkyJob,
        date: LocalDate,
        zone: ZoneId,
        coords: Coordinates
    ): SkyOccurrence {
        val local = SkyAlmanac.nextLunarEclipse(date, zone, coords)
            ?: return SkyOccurrence.None(job, SkyNotScheduled.NO_ECLIPSE_AHEAD)
        return SkyOccurrence.At(job, local.window.start, local.window.endInclusive)
    }

    /** The next solar eclipse with a bite visible from here, in daylight. */
    private fun solarEclipse(
        job: SkyJob,
        date: LocalDate,
        zone: ZoneId,
        coords: Coordinates
    ): SkyOccurrence {
        val eclipse = SkyAlmanac.nextSolarEclipse(date, zone, coords)
            ?: return SkyOccurrence.None(job, SkyNotScheduled.NO_ECLIPSE_AHEAD)
        return SkyOccurrence.At(job, eclipse.contacts.start, eclipse.contacts.endInclusive)
    }

    /**
     * A once-a-year instant, through the almanac's memo: these are searches over
     * dozens of days, and the Sky screen resolves every annual job in the catalog on
     * every state build. A polar latitude that simply cannot have it gets the reason.
     */
    private fun yearly(
        job: SkyJob,
        date: LocalDate,
        zone: ZoneId,
        coords: Coordinates,
        pick: () -> Instant?
    ): SkyOccurrence {
        val instant = SkyAlmanac.yearEvent(job.id, date.year, zone, coords, pick)
            ?: return SkyOccurrence.None(job, polarReason(SkyAlmanac.solarDay(date, zone, coords)))
        return SkyOccurrence.At(job, instant)
    }

    private fun whiteNight(
        job: SkyJob,
        date: LocalDate,
        zone: ZoneId,
        coords: Coordinates,
        pick: () -> Instant?
    ): SkyOccurrence =
        SkyAlmanac.yearEvent(job.id, date.year, zone, coords, pick)
            ?.let { SkyOccurrence.At(job, it) }
            ?: SkyOccurrence.None(job, SkyNotScheduled.DARKNESS_ALL_YEAR)

    private fun season(job: SkyJob, year: Int, season: Season): SkyOccurrence =
        SkyOccurrence.At(job, AstronomyEngine.season(year, season))

    /**
     * A shower's peak as the local NIGHT it falls in, not the bare instant: from
     * astronomical dusk to dawn, whole. A stream is a degree wide, which is a day of the
     * earth's road or more, and the app is not going to pretend otherwise.
     *
     * **The whole night since 10 nov 2026.** Until then a peak that fell inside the night
     * opened the window: «that is when the rate is highest and there is no reason to send
     * anybody out earlier». There is one. The instant is the middle of a maximum a day
     * wide, and the hours before it are as good as the hours after it; what does change
     * inside one night is how high the radiant stands. The Geminids of 2026 peak at 05:51
     * on 14 December from Milan: the window was 05:51 to 06:07, sixteen minutes with the
     * radiant already going down in the west, on a night it had been up since dusk and
     * at 77 degrees around two. The row's date was the 14th, and the night to be out was
     * the one that begins on the 13th. [MeteorShowerTable]'s own first rule already said
     * it: a peak is a night, not an instant.
     */
    private fun meteorPeak(
        job: SkyJob,
        shower: MeteorShowerTable.MeteorShower,
        year: Int,
        zone: ZoneId,
        coords: Coordinates
    ): SkyOccurrence {
        val peak = AstronomyEngine.solarLongitudeInstant(year, shower.solarLongitudeDeg)
        val night = peak.atZone(zone).toLocalDate()
        // The peak can fall in the small hours, which belong to the PREVIOUS evening's
        // night: dusk then lies on the day before.
        val eveningOf = if (peak.atZone(zone).hour < NIGHT_ENDS_HOUR) night.minusDays(1) else night
        val (dusk, dawn) = SkyAlmanac.sunNight(eveningOf, zone, coords, AstronomyEngine.ASTRONOMICAL_TWILIGHT)
        if (dusk == null || dawn == null) return SkyOccurrence.None(job, SkyNotScheduled.NO_DARKNESS)
        // The night whole, wherever in it (or outside it) the peak falls: a peak at
        // breakfast time is watched on the dark hours before it, and one at two in the
        // morning on the hours either side of it.
        return SkyOccurrence.At(job, dusk, dawn)
    }

    /**
     * The aperiodic jobs, walked forward one answer at a time: each next occurrence is
     * found from the last one rather than from a calendar step, which is what
     * "aperiodic" means and why they are their own kind.
     */
    private fun pollingSeries(
        job: SkyJob,
        from: Instant,
        zone: ZoneId,
        coords: Coordinates,
        limit: Int
    ): List<SkyOccurrence> {
        var at = from
        val results = mutableListOf<SkyOccurrence>()
        repeat(limit) {
            val occurrence: SkyOccurrence = when {
                job.id == SkyJobCatalog.LunarEclipse.id ->
                    EclipseEngine.nextLunarFrom(at, coords)?.let { local ->
                        at = local.eclipse.penumbral.endInclusive
                        SkyOccurrence.At(job, local.window.start, local.window.endInclusive)
                    } ?: SkyOccurrence.None(job, SkyNotScheduled.NO_ECLIPSE_AHEAD)

                job.id == SkyJobCatalog.SolarEclipse.id ->
                    EclipseEngine.nextSolar(at, coords)?.let { eclipse ->
                        at = eclipse.contacts.endInclusive
                        SkyOccurrence.At(job, eclipse.contacts.start, eclipse.contacts.endInclusive)
                    } ?: SkyOccurrence.None(job, SkyNotScheduled.NO_ECLIPSE_AHEAD)

                job.id == SkyJobCatalog.MoonFullAtDusk.id ->
                    SkySights.nextFullMoonAtDusk(at.atZone(zone).toLocalDate(), zone, coords)
                        ?.let { moonrise ->
                            // The next one is a month away; step past this evening so the
                            // walk does not find the same moonrise again.
                            at = moonrise.plus(Duration.ofDays(1))
                            SkyOccurrence.At(job, moonrise)
                        } ?: SkyOccurrence.None(job, SkyNotScheduled.NO_MOONRISE_AT_DUSK)

                job.id in ConjunctionJobs -> {
                    val (a, b) = ConjunctionJobs.getValue(job.id)
                    // Through the almanac, not straight at the search: a conjunction
                    // walk is three years at six-hour steps with a moon position in
                    // each, and this runs on every rebuild of the screen. Asked by the
                    // local DAY, which is the memo's key and is exact here — two
                    // conjunctions of one pair are never the same day.
                    conjunctionFrom(a, b, at, zone, coords)?.let { close ->
                        at = close.at.plus(Duration.ofDays(1))
                        SkyOccurrence.At(job, close.at)
                    } ?: SkyOccurrence.None(job, SkyNotScheduled.NO_CONJUNCTION_AHEAD)
                }

                // `nextMoonQuarter` is strictly-after, so feeding it its own answer
                // walks the series. That guard lives in the engine rather than here,
                // where the second caller to need it would have had to remember it.
                else -> {
                    val kind = QuarterJobs[job.id]
                    val quarter = if (kind == null) {
                        AstronomyEngine.nextMoonQuarter(at)
                    } else {
                        AstronomyEngine.nextMoonQuarter(at, kind)
                    }
                    at = quarter.at
                    SkyOccurrence.At(job, quarter.at)
                }
            }
            results += occurrence
            if (occurrence is SkyOccurrence.None) return results
        }
        return results
    }

    /**
     * The next conjunction of the pair strictly after [at], through [SkyAlmanac].
     *
     * The memo is keyed on a local date, and the date of [at] can hold a conjunction
     * that is already behind it — which is exactly the case the walk hits, since it
     * steps forward from the one it just returned. One more day, at most once.
     */
    private fun conjunctionFrom(
        a: SkyBody,
        b: SkyBody,
        at: Instant,
        zone: ZoneId,
        coords: Coordinates
    ): Conjunction? {
        val date = at.atZone(zone).toLocalDate()
        val first = SkyAlmanac.conjunction(a, b, date, zone, coords)
        if (first != null && first.at.isAfter(at)) return first
        return SkyAlmanac.conjunction(a, b, date.plusDays(1), zone, coords)
    }

    /** One of [SkySights]' answers, attributed to the job that asked for it. */
    private fun sight(job: SkyJob, result: SkySights.SightResult): SkyOccurrence = when (result) {
        is SkySights.SightResult.At -> SkyOccurrence.At(job, result.start, result.end)
        is SkySights.SightResult.None -> SkyOccurrence.None(job, result.reason)
    }

    /** The three pairs a conjunction line can be about, and which bodies each one means. */
    val ConjunctionJobs: Map<String, Pair<SkyBody, SkyBody>> = mapOf(
        SkyJobCatalog.MoonVenus.id to (SkyBody.MOON to SkyBody.VENUS),
        SkyJobCatalog.MoonJupiter.id to (SkyBody.MOON to SkyBody.JUPITER),
        SkyJobCatalog.VenusJupiter.id to (SkyBody.VENUS to SkyBody.JUPITER)
    )

    /** The four named quarters and the elongation each one is. */
    private val QuarterJobs: Map<String, MoonQuarterKind> = mapOf(
        SkyJobCatalog.MoonNew.id to MoonQuarterKind.NEW_MOON,
        SkyJobCatalog.MoonFirstQuarter.id to MoonQuarterKind.FIRST_QUARTER,
        SkyJobCatalog.MoonFull.id to MoonQuarterKind.FULL_MOON,
        SkyJobCatalog.MoonLastQuarter.id to MoonQuarterKind.LAST_QUARTER
    )

    /**
     * The same occurrence, attributed to [job]. [darkNight] answers about the dark
     * window itself, and `milky_way.core` asks it the same question for its own line:
     * without this the core's `∅` would arrive carrying the dark window's name.
     */
    private fun SkyOccurrence.retarget(job: SkyJob): SkyOccurrence = when {
        this.job.id == job.id -> this
        this is SkyOccurrence.At -> SkyOccurrence.At(job, start, end)
        else -> SkyOccurrence.None(job, (this as SkyOccurrence.None).reason)
    }

    private fun polarReason(day: SolarDay): SkyNotScheduled = when {
        day.sunUpAllDay -> SkyNotScheduled.POLAR_DAY
        day.sunDownAllDay -> SkyNotScheduled.POLAR_NIGHT
        // The sun rises and sets but never reaches the requested depth: a white night
        // at 60°N has no astronomical dusk without having polar anything.
        else -> SkyNotScheduled.NO_DARKNESS
    }

    /** Local hour before which the small hours still belong to the previous night. */
    private const val NIGHT_ENDS_HOUR = 12

    /** How high the galactic core has to stand to be worth a line. */
    private const val CORE_MIN_ALTITUDE = 10.0

    /** How steeply the ecliptic has to stand for the zodiacal light to be a cone. */
    private const val ECLIPTIC_MIN_STAND = 50.0

    /** How long the zodiacal light is worth looking for after (or before) the dark. */
    private val ZODIACAL_WINDOW: Duration = Duration.ofMinutes(90)

    /**
     * Ceiling on the day-by-day walk. A daily job answers every day, `∅` included, so
     * the loop cannot actually spin — this is here so a future job with a rarer
     * recurrence cannot turn a scroll of the crontab into a hang.
     */
    private const val MAX_STEPS = 400
}
