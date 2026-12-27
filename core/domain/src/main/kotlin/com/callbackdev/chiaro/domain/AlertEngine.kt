package com.callbackdev.chiaro.domain

import com.callbackdev.chiaro.domain.settings.NotificationSettings
import com.callbackdev.chiaro.domain.model.HourlyForecast
import com.callbackdev.chiaro.domain.model.WeatherCondition
import com.callbackdev.chiaro.domain.model.WeatherReport
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/** HEAT last (14.6, 27 Oct 2026): a hazard of the app's own, read off the feels-like, not a code. */
enum class AlertKind { SEVERE, PRECIPITATION, DAILY_SUMMARY, EVENING_SUMMARY, HEAT }

/**
 * One notification-worthy finding. Domain data stays canonical English; the
 * notifier localizes the chrome (title) at render time, per the l10n rule.
 */
data class Alert(
    val kind: AlertKind,
    /** Dedup key persisted after a successful notify (see [AlertState]). */
    val fingerprint: String,
    val cityLabel: String,
    val condition: WeatherCondition? = null,
    /** Triggering hour, in the city's timezone (SEVERE, PRECIPITATION). */
    val at: LocalDateTime? = null,
    val precipPct: Int? = null,
    val highC: Double? = null,
    val lowC: Double? = null,
    /**
     * The hazard class of a [AlertKind.SEVERE] alert (14.7, 27 Oct 2026): what the
     * fingerprint already embeds, carried in the open so the notifier can tell a gale from
     * a storm without parsing a key. Null for the other kinds.
     */
    val bucket: AlertEngine.SevereBucket? = null,
    /**
     * The strongest gust of the run a [AlertEngine.SevereBucket.WIND] alert announces, in
     * km/h: the number its sentence says («Raffiche fino a 112 km/h verso le 08:00»), read
     * off the same hours the engine judged. Null for every other bucket and kind.
     */
    val gustKph: Double? = null,
    /**
     * The DAY the summaries are about, in the city's calendar: today for
     * [AlertKind.DAILY_SUMMARY], tomorrow for [AlertKind.EVENING_SUMMARY]. The
     * notifier needs it and must not derive it from the device clock, which can be
     * a day off the city's own (a place east of the date line, a phone still on
     * holiday time): the numbers above were read off that day and no other.
     */
    val forDate: LocalDate? = null
)

/**
 * Recently notified fingerprints — what keeps hourly polling from re-notifying.
 * Severe and precipitation are per-kind sets rather than single slots: their
 * fingerprints embed the city, so a single slot would be clobbered every time the
 * evaluated city changes (alternating saved cities), re-notifying events already
 * notified. The two summaries are one per date across all cities, so a bare date
 * is enough — and they keep SEPARATE slots: the morning one has already burned
 * today's date by the time the evening one is due, and sharing a slot would mean
 * one summary a day, whichever came first.
 */
data class AlertState(
    val severeFingerprints: Set<String> = emptySet(),
    val precipFingerprints: Set<String> = emptySet(),
    val summaryDate: LocalDate? = null,
    val eveningDate: LocalDate? = null,
    /** The heat's own set (14.6): the days it rang and which at 38 °C ([AlertEngine.HEAT_QUIET_DAYS]). */
    val heatFingerprints: Set<String> = emptySet()
)

/**
 * Pure alert evaluation: no clocks, no Android, no I/O — everything injected so
 * the rules are table-testable. `now` must be in the report's local timezone
 * (the worker derives it from `report.location.timezone`, never the device zone).
 */
object AlertEngine {

    /**
     * Hazard classes for severe weather. The bucket doubles as the fingerprint
     * component: a 95→96 evolution is the same storm, THUNDER→SNOW is news.
     * Keyed on the WMO code — descriptions collapse distinct codes — except [WIND]
     * (Fase 14, step 14.7, 27 Oct 2026), the one hazard no code carries: it is read off
     * the hour's gust against [windGustBar], the place's elevation deciding the bar.
     */
    enum class SevereBucket { THUNDER, ICE, RAIN, SNOW, WIND }

    /** The hazard codes and their classes — read off [WmoCode], which owns the table. */
    val SevereCodes: Map<Int, SevereBucket> =
        WmoCode.entries.mapNotNull { code -> code.hazard?.let { code.code to it } }.toMap()

    /** Long enough to warn before an evening storm seen at a morning poll. */
    const val SEVERE_LOOKAHEAD_HOURS = 12L

    /**
     * The chance of rain under which a downpour code is not «Maltempo» (24 set 2026). The
     * code comes from one model run; the chance from the ensemble, and when they disagree
     * on how much rain falls the ensemble is the one that verifies. Measured over 31 places
     * and 60 days (21 Jul - 18 Sep 2026, 148 severe runs checked against ERA5 rain within
     * two hours of the run): runs whose highest chance was under 10% saw 1 mm of rain 24%
     * of the time, 10-19% saw it 47%, 20-29% saw it 75%, 30% and over 96%.
     *
     * **Only for [SevereBucket.RAIN] since 17 nov 2026.** It held the thunderstorm too,
     * on that same measure, which read a storm off the rain a reanalysis saw. Against the
     * thunder the airports report (`docs/STATES.md` §11, «The provider's hazards», summer
     * 2026, October and a winter, 39 airports) the chance of rain is not a chance of
     * lightning: a storm code under 20% had thunder within an hour 59% of the time, one at
     * 20% or over 34%, and in the Po valley the floor silenced 39 storm days of 109, 33 of
     * them with a storm. Ice and snow never had it: freezing drizzle is dangerous in
     * amounts an ensemble may barely count. An hour with no chance at all
     * (model-dependent, §1.1) keeps its code: a missing number is not evidence that the
     * downpour will not come.
     */
    const val SEVERE_MIN_CHANCE_PCT = 20

    /**
     * The gust that makes an hour «Maltempo» (Fase 14, step 14.7, 27 Oct 2026): MeteoSwiss'
     * level 2 («stürmischer Wind», the first level that warns the public) from its
     * «Beschreibung zu den Gefahrenstufen» (May 2021), table 3, read on 27 Oct 2026:
     *
     * | region                                   | below the line | from the line |
     * |------------------------------------------|---------------:|--------------:|
     * | plains and Jura (line 1 000 m)           |        70 km/h |      100 km/h |
     * | Alps, Prealps, south side (line 1 600 m) |        70 km/h |      100 km/h |
     *
     * (levels 3, 4, 5: 90/110/140 below the line, 130/160/200 from it). The same two bars
     * everywhere, and one line that moves: 1 000 m on the plains and the Jura, where that
     * height is already a crest, 1 600 m in the Alps, where it is still a valley floor. The
     * app cannot tell a crest from a valley, and between the two heights it keeps the
     * Alpine reading, [WIND_GUST_KPH]: the towns at 1 000–1 600 m are mostly in mountain
     * valleys (Cortina, Bormio, Chamonix, Davos), the bar that rings more is the safer
     * mistake for a hazard that costs one notification a gale day, and a plateau town
     * (Ávila, Salt Lake City) gets a warning MeteoSwiss' plains row would have withheld,
     * not a silence. DWD's «Sturmböen» (its orange, Bft 8–9) start at 65 km/h: the Swiss
     * 70 is the stricter of the two national bars, chosen so that a reader at the sea
     * (Palermo, Cagliari: 36 and 13 hours over 70 in January 2026) is not told every
     * windy day. Measured on the winter the fog was measured on (`PLANNING.md`, «14.7»), and
     * against the gusts seen on 27 dic 2026 (`docs/STATES.md` §11, «The gales»): a day said has
     * its gale eight times in ten, and two gales in three come unsaid; 60 did not hold.
     *
     * The bar is read off [com.callbackdev.chiaro.domain.model.Location.elevationM], the
     * provider's own figure; a place with no elevation takes the lowland bar, never a
     * guess at its height.
     */
    const val WIND_GUST_KPH = 70.0
    const val WIND_GUST_MOUNTAIN_KPH = 100.0
    const val WIND_MOUNTAIN_FROM_M = 1600.0

    /** The gust from which an hour is «Maltempo» at a place [elevationM] metres up. */
    fun windGustBar(elevationM: Double?): Double =
        if (elevationM != null && elevationM >= WIND_MOUNTAIN_FROM_M) WIND_GUST_MOUNTAIN_KPH else WIND_GUST_KPH

    /** An hour whose gust reaches the bar; a row with no gust is never one (§1.1). */
    fun isWind(hour: HourlyForecast, elevationM: Double?): Boolean =
        hour.gustKph?.let { it >= windGustBar(elevationM) } == true

    /**
     * The bucket of a severe hour, or null when the hour is not one: the single
     * definition of «Maltempo» that the alert, the Today headline, the notification's
     * window and the rules' `wmo_severe` all read, so none of them can call a storm
     * the others dropped. The code's hazard first; the gust after it (14.7), so that a
     * thunderstorm with a squall is the storm, and a gale under a clear sky is the gale.
     * [elevationM] is the place's, [com.callbackdev.chiaro.domain.model.Location.elevationM].
     */
    fun severeBucket(hour: HourlyForecast, elevationM: Double?): SevereBucket? =
        severeBucket(hour.condition.wmoCode, hour.precipChancePct)
            ?: SevereBucket.WIND.takeIf { isWind(hour, elevationM) }

    /**
     * The same judgement on a bare code and chance, for the one reader that has no
     * [HourlyForecast] yet: the mapper, deciding whether a hazard hour may label its
     * day (24 set 2026). Until then the day's row claimed «Temporale» for every storm
     * code this function had already dropped as improbable, so the week said storm
     * where the banner, the headline and the rules all said nothing.
     */
    fun severeBucket(wmoCode: Int, precipChancePct: Int?): SevereBucket? {
        val bucket = SevereCodes[wmoCode] ?: return null
        val improbable = bucket == SevereBucket.RAIN &&
            precipChancePct != null && precipChancePct < SEVERE_MIN_CHANCE_PCT
        return bucket.takeUnless { improbable }
    }

    fun isSevere(hour: HourlyForecast, elevationM: Double?): Boolean = severeBucket(hour, elevationM) != null

    /**
     * The heat (Fase 14, step 14.6, 27 Oct 2026): the one hazard the table of codes could not
     * carry, read off the feels-like the rows have had since 24 set 2026. The bar is a
     * perceived **35 °C for at least [HEAT_MIN_HOURS] of the next [SEVERE_LOOKAHEAD_HOURS]
     * hours**. DWD warns at a perceived 32 °C (level 1, «starke Wärmebelastung») and 38
     * (level 2, «extreme»); the Today sentence takes the first, because a page may say a hot
     * afternoon, and the notification, which interrupts, sits between the two so that only
     * an afternoon that is dangerous rings. Checked on 27 dic 2026 against the Ministero della
     * Salute's heat bulletins (27 cities, three summers, `docs/STATES.md` §11, «The heat»): the
     * best bar of the 43 rules tried. The fingerprint is the date of the first hour over the bar,
     * so a poll at noon inside the heat does not announce it again, and a heat that ends at 19:00
     * is not announced a second time by an evening poll. The thresholds and their sources are in
     * `PLANNING.md`, «14.6».
     */
    const val HEAT_FEELS_C = 35.0
    const val HEAT_MIN_HOURS = 2

    /**
     * How often a heat that lasts rings (27 dic 2026, the committente): when it begins, again
     * every this many days, and in between the day it first reaches [HEAT_EXTREME_C]. Until then
     * every heat day had its own, one day in two of a summer in Rome, and a warning that rings
     * every day is one nobody reads. Measured on the same bulletins: 15 a summer and a city instead
     * of 34, and the spells at risk told on time 83% instead of 86%. The state is what rang, not
     * how hot yesterday was, which nothing here knows: a cool day in between starts nothing anew.
     */
    const val HEAT_QUIET_DAYS = 3

    /** DWD's second level, «extreme Wärmebelastung»: a perceived 38 °C, for [HEAT_MIN_HOURS]. */
    const val HEAT_EXTREME_C = 38.0

    /** An hour over the heat alert's bar; a row with no feels-like is never one (§1.1). */
    fun isHeat(hour: HourlyForecast): Boolean = hour.feelsLikeC?.let { it >= HEAT_FEELS_C } == true

    /** "Take the umbrella" horizon — actionable, not noise. */
    const val PRECIP_LOOKAHEAD_HOURS = 6L
    const val PRECIP_THRESHOLD_PCT = 70

    /**
     * An hour the umbrella is for: **wet for the engine**, a measurable amount the ensemble
     * backs, at a chance of [PRECIP_THRESHOLD_PCT] or more (17 nov 2026, `docs/STATES.md` §7).
     * The one definition of «rain coming» the notification, its window, the evening's line
     * and Today's sentence all read. Until then it was the chance alone, and rang on hours
     * the strip draws as «Pioggia possibile»: nothing measurable under a high chance, wet 42%
     * of the time at 70–79% and 61% from 80% against the METARs (45% in the Po valley).
     * An hour with no chance stated is never one: a missing number meets no threshold.
     */
    fun isUmbrella(hour: HourlyForecast): Boolean =
        WmoCode.isPrecipitation(hour.condition.wmoCode) && (hour.precipChancePct ?: 0) >= PRECIP_THRESHOLD_PCT

    /**
     * Whether the spell [hour] belongs to is a few drops, or a few flakes (26 dic 2026, the
     * committente, the second pass of the review of the icon and the sentences): one that would not
     * label a day, under [DayLabel.WET_DAY_MM] and [DayLabel.WET_DAY_HOURS]. The bar the week's rows
     * already say «qualche goccia» by, so that the hero no longer says «Ombrello» over a row that does.
     *
     * Measured on Today's sentence over the three archives, around the hour it names (26 airports): a few
     * drops brought something 81% of the time and more than a light rain 8%; the umbrellas left 94% and
     * 26%. So they are said, and not as an umbrella.
     *
     * The spell is the run of wet hours around [hour] among [hours], over one dry hour at the most, as
     * the notification's runs. Never one with a danger in it, nor rain and snow together, nor one with
     * an hour whose amount the model does not give: what is not known is not called little.
     */
    fun isFewDrops(hours: List<HourlyForecast>, hour: HourlyForecast): Boolean {
        val at = hours.indexOfFirst { it.at == hour.at }
        if (at < 0) return false
        fun wet(i: Int) = hours.getOrNull(i)?.let { WmoCode.isPrecipitation(it.condition.wmoCode) } == true
        fun edge(step: Int): Int {
            var i = at
            while (true) i = (1..RunGapHours + 1).map { i + it * step }.firstOrNull(::wet) ?: return i
        }
        val spell = (edge(-1)..edge(1)).filter(::wet).map { hours[it] }
        if (spell.isEmpty() || spell.size >= DayLabel.WET_DAY_HOURS) return false
        val little = spell.sumOf { it.precipMm ?: return false } < DayLabel.WET_DAY_MM - 1e-9
        return little && spell.none {
            val code = WmoCode.of(it.condition.wmoCode)
            code?.hazard != null || code?.phase == WmoCode.Phase.MIXED
        }
    }

    /** The 12:00 cap stops a "today's summary" from landing in the evening. */
    val SummaryWindowStart: LocalTime = LocalTime.of(6, 0)
    val SummaryWindowEnd: LocalTime = LocalTime.of(12, 0)

    /**
     * The evening summary's window. The 18:00 floor is where "this evening" starts
     * being true in the shortest days of the year; the 23:00 cap is what keeps the
     * word "domani" honest — past midnight it means the day after the one the
     * numbers were read for, and a summary that lands at 00:10 saying "tomorrow"
     * is off by a day. Five hours wide, so the periodic job lands inside it even
     * at the slowest polling interval the settings allow (120 min).
     */
    val EveningWindowStart: LocalTime = LocalTime.of(18, 0)
    val EveningWindowEnd: LocalTime = LocalTime.of(23, 0)

    fun evaluate(
        report: WeatherReport,
        settings: NotificationSettings,
        state: AlertState,
        now: LocalDateTime,
        cityKey: String
    ): List<Alert> = buildList {
        val elevation = report.location.elevationM
        val severe = if (settings.severeWeatherAlerts) {
            findSevere(report, state, now, cityKey, elevation)
        } else {
            null
        }
        severe?.let(::add)
        // The heat rides on the same switch (14.6): the row on Alerts says «severe weather»
        // and names it, and a fifth switch for a hazard that comes two months a year would be
        // a switch nobody finds. It silences nothing: a hot day with a storm at five is two
        // things worth saying.
        if (settings.severeWeatherAlerts) {
            findHeat(report, state, now, cityKey)?.let(::add)
        }
        // A severe alert already covers its own rain — don't notify twice. Not only on
        // the run that posts it (the rule until 23 set 2026): an hour later the storm's
        // fingerprint is burnt, `severe` is null, and the storm's own 90% was posting a
        // second notification, «Ombrello verso le 16», about the storm announced at 13.
        // So the rain is silenced whenever it IS the storm's rain — its first hour inside
        // a severe run, or an hour either side of one — told or not.
        if (settings.precipitationWarning && severe == null) {
            findPrecipitation(report, state, now, cityKey)
                ?.takeUnless { settings.severeWeatherAlerts && nearSevere(report, it.at, elevation) }
                ?.let(::add)
        }
        if (settings.dailySummary) {
            findDailySummary(report, state, now)?.let(::add)
        }
        if (settings.eveningSummary) {
            findEveningSummary(report, state, now)?.let(::add)
        }
    }

    /**
     * The first hour in `[now, now + lookahead]` that STARTS a run of [holds] — the
     * hour the weather arrives, not an hour of weather already under way (23 set 2026).
     *
     * Both hour-anchored alerts say «in arrivo», and until this rule they fired on the
     * first matching hour from now, whatever came before it. Three things followed from
     * that, all measured on the fixtures: rain already falling at 10 got «Ombrello verso
     * le 12» at noon, because noon opened a new half-day fingerprint; a storm running
     * past midnight was announced again at 00:30, because the hour after midnight has
     * tomorrow's date; and the first poll into a storm announced it as arriving. A run's
     * start is stable across polls, so both fingerprints now hang off an hour that does
     * not move as the clock does.
     *
     * A run survives one quiet hour ([RunGapHours]): «70, 65, 80» is one spell of rain
     * with a dip in it, and a forecast that flickers across the threshold for an hour
     * must not read as rain stopping and starting again.
     */
    private fun firstArrival(
        report: WeatherReport,
        now: LocalDateTime,
        lookaheadHours: Long,
        holds: (HourlyForecast) -> Boolean
    ): HourlyForecast? {
        val end = now.plusHours(lookaheadHours)
        val hours = report.hourly
        hours.forEachIndexed { index, hour ->
            if (hour.time.isBefore(now) || hour.time.isAfter(end) || !holds(hour)) return@forEachIndexed
            val continues = (1..RunGapHours + 1).any { back ->
                hours.getOrNull(index - back)?.let(holds) == true
            }
            if (!continues) return hour
        }
        return null
    }

    /** One quiet hour inside a run does not end it; two do. */
    private const val RunGapHours = 1

    /** Whether [at] falls inside a run of severe hours, or an hour either side of one. */
    private fun nearSevere(report: WeatherReport, at: LocalDateTime?, elevationM: Double?): Boolean {
        at ?: return false
        return report.hourly.any { hour ->
            isSevere(hour, elevationM) &&
                !hour.time.isBefore(at.minusHours(1)) && !hour.time.isAfter(at.plusHours(1))
        }
    }

    private fun findSevere(
        report: WeatherReport,
        state: AlertState,
        now: LocalDateTime,
        cityKey: String,
        elevationM: Double?
    ): Alert? {
        val hit = firstArrival(report, now, SEVERE_LOOKAHEAD_HOURS) { isSevere(it, elevationM) } ?: return null
        val bucket = severeBucket(hit, elevationM) ?: return null
        val fingerprint = "$cityKey:sev:${bucket.name}:${hit.time.toLocalDate()}"
        if (fingerprint in state.severeFingerprints) return null
        return Alert(
            kind = AlertKind.SEVERE,
            fingerprint = fingerprint,
            cityLabel = report.location.city,
            condition = hit.condition,
            at = hit.time,
            precipPct = hit.precipChancePct,
            bucket = bucket,
            gustKph = if (bucket == SevereBucket.WIND) peakGust(report.hourly, hit.time, elevationM) else null
        )
    }

    /**
     * The strongest gust of the consecutive hours over the bar from [first] on (14.7): what
     * «raffiche fino a» says. Consecutive, like the window the notifier draws from the same
     * hours (`AlertDetails`), so the sentence and the expanded body name one number.
     */
    fun peakGust(hours: List<HourlyForecast>, first: LocalDateTime, elevationM: Double?): Double? =
        hours.asSequence()
            .dropWhile { it.time.isBefore(first) }
            .takeWhile { isWind(it, elevationM) }
            .mapNotNull { it.gustKph }
            .maxOrNull()

    /** The end of a heat's fingerprint that rang at [HEAT_EXTREME_C], after its ISO date. */
    private const val HEAT_EXTREME_MARK = ":38"
    private const val ISO_DATE_LENGTH = 10

    /**
     * The heat of the next twelve hours: at least [HEAT_MIN_HOURS] hours over
     * [HEAT_FEELS_C], told as [HEAT_QUIET_DAYS] says. [Alert.at] is the first hour over the bar —
     * the anchor the notifier reads the window from — and [Alert.highC] the worst feels-like
     * of those hours, the number the sentence says.
     *
     * The twelve hours are the rules' ([WeatherReport.hoursAhead], 15.10, 29 Oct 2026): the
     * hour we are in and the eleven after it. The heat counts hours, it does not announce an
     * arrival, so the hour under way is one of them: the rows labelled in `[now, now + 12]` left
     * it out — two hot hours, this one and the next, were one — and counted thirteen on the hour.
     */
    private fun findHeat(
        report: WeatherReport,
        state: AlertState,
        now: LocalDateTime,
        cityKey: String
    ): Alert? {
        val hot = report.hoursAhead(now, SEVERE_LOOKAHEAD_HOURS).filter(::isHeat)
        if (hot.size < HEAT_MIN_HOURS) return null
        val first = hot.first()
        val day = first.time.toLocalDate()
        val extreme = hot.count { it.feelsLikeC!! >= HEAT_EXTREME_C } >= HEAT_MIN_HOURS
        val prefix = "$cityKey:heat:"
        // The days it rang for this city, each with whether it rang at the second level.
        val recent = state.heatFingerprints.filter { it.startsWith(prefix) }.mapNotNull { told ->
            val date = runCatching { LocalDate.parse(told.removePrefix(prefix).take(ISO_DATE_LENGTH)) }.getOrNull()
            date?.let { it to told.endsWith(HEAT_EXTREME_MARK) }
        }.filter { (date, _) -> date.plusDays(HEAT_QUIET_DAYS.toLong()).isAfter(day) }
        if (recent.any { (date, _) -> !date.isBefore(day) }) return null
        if (recent.isNotEmpty() && !(extreme && recent.none { it.second })) return null
        val fingerprint = prefix + day + if (extreme) HEAT_EXTREME_MARK else ""
        val peak = hot.maxBy { it.feelsLikeC!! }
        return Alert(
            kind = AlertKind.HEAT,
            fingerprint = fingerprint,
            cityLabel = report.location.city,
            condition = peak.condition,
            at = first.time,
            highC = peak.feelsLikeC
        )
    }

    private fun findPrecipitation(
        report: WeatherReport,
        state: AlertState,
        now: LocalDateTime,
        cityKey: String
    ): Alert? {
        // A few drops ring nothing (26 dic 2026, the committente): there is nothing to do about them,
        // and told they would leave the umbrella of the same half day without its own ring.
        val hit = firstArrival(report, now, PRECIP_LOOKAHEAD_HOURS) { isUmbrella(it) && !isFewDrops(report.hourly, it) }
            ?: return null
        // Half-day bucket of the spell's START: at most two rain warnings per day per
        // city, and never two for one spell.
        val halfDay = if (hit.time.hour < 12) "AM" else "PM"
        val fingerprint = "$cityKey:pre:${hit.time.toLocalDate()}:$halfDay"
        if (fingerprint in state.precipFingerprints) return null
        return Alert(
            kind = AlertKind.PRECIPITATION,
            fingerprint = fingerprint,
            cityLabel = report.location.city,
            condition = hit.condition,
            at = hit.time,
            precipPct = hit.precipChancePct
        )
    }

    private fun findDailySummary(
        report: WeatherReport,
        state: AlertState,
        now: LocalDateTime
    ): Alert? {
        val time = now.toLocalTime()
        if (time < SummaryWindowStart || time > SummaryWindowEnd) return null
        if (state.summaryDate == now.toLocalDate()) return null
        // By date, like the evening's twin (23 set 2026): the first row of a report is
        // today only while the report is today's, and the numbers must be the day's
        // the summary names.
        val today = report.daily.firstOrNull { it.date == now.toLocalDate() } ?: return null
        return Alert(
            kind = AlertKind.DAILY_SUMMARY,
            // ISO date: AlertStateStore stores it straight into summaryDate
            fingerprint = now.toLocalDate().toString(),
            cityLabel = report.location.city,
            condition = today.condition,
            precipPct = today.precipPct,
            highC = today.highC,
            lowC = today.lowC,
            forDate = today.date
        )
    }

    /**
     * The evening's twin of [findDailySummary], and its subject is TOMORROW: at
     * 20:00 the day is over and the only summary left worth sending is the one you
     * can still act on — the alarm, the coat by the door, the umbrella. The night
     * itself rides along in the expanded notification, where the notifier reads it
     * off the same hours this report carries.
     *
     * It does not fire when the report has no tomorrow in it. That is not a defensive
     * null check: a cached report can outlive its own week, and an evening summary
     * whose entire collapsed sentence would be dashes is the screen lying (DESIGN
     * §1.1) in the one place the reader cannot check it.
     */
    private fun findEveningSummary(
        report: WeatherReport,
        state: AlertState,
        now: LocalDateTime
    ): Alert? {
        val time = now.toLocalTime()
        if (time < EveningWindowStart || time > EveningWindowEnd) return null
        if (state.eveningDate == now.toLocalDate()) return null
        val tomorrowDate = now.toLocalDate().plusDays(1)
        val tomorrow = report.daily.firstOrNull { it.date == tomorrowDate } ?: return null
        return Alert(
            kind = AlertKind.EVENING_SUMMARY,
            // The ISO date of the EVENING, not of the day described: the dedup slot
            // answers "has tonight's summary gone out", and tonight is today.
            fingerprint = now.toLocalDate().toString(),
            cityLabel = report.location.city,
            condition = tomorrow.condition,
            precipPct = tomorrow.precipPct,
            highC = tomorrow.highC,
            lowC = tomorrow.lowC,
            forDate = tomorrow.date
        )
    }
}
