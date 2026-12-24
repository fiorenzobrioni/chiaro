package com.callbackdev.chiaro.domain.warnings

import com.callbackdev.chiaro.domain.WeatherFreshness
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneId

// The Aeronautica Militare's awareness levels (committente, 4 dic 2026; PLANNING, «Fase 20»),
// read from MeteoAlarm's Italian feed. A second voice beside the Protezione Civile's and
// never merged with it: the Dipartimento grades the IMPACT on a zone of a few valleys, the
// Aeronautica the INTENSITY of a phenomenon over a whole region, and its own CAP says it is
// not the official alert. Hence a model of its own rather than three more values in
// [WarningHazard]: a banner that said «Allerta gialla per nebbia» in the Dipartimento's
// voice would be the one sentence the issuer asks not to be read into its data.
//
// «Awareness» is MeteoAlarm's own word (`awareness_level`, `awareness_type`), and it keeps
// the two words this package already holds apart: a warning is the Dipartimento's, an alert
// the reader's.

/**
 * What the awareness is of: MeteoAlarm's `awareness_type`, by the number its CAP profile
 * gives each. The number is the only field read: the same day (4 dic 2026) twelve producers
 * wrote fog as «Yellow Fog Warning», «Yellow fog warning» and «Moderate fog warning» in
 * `event`, and always `4` in the parameter. 11 is not assigned.
 */
enum class AwarenessHazard(val type: Int) {
    WIND(1),
    SNOW_ICE(2),
    THUNDERSTORM(3),
    FOG(4),
    HEAT(5),
    COLD(6),
    COASTAL(7),
    FOREST_FIRE(8),
    AVALANCHE(9),
    RAIN(10),
    FLOOD(12),
    RAIN_FLOOD(13);

    companion object {
        fun ofType(type: Int): AwarenessHazard? = entries.firstOrNull { it.type == type }
    }
}

/**
 * One awareness as issued: a phenomenon at a level, over one area, from [onset] to
 * [expires]. The hours are the issuer's and are precise, which a day of the Dipartimento's
 * bulletin is not. [level] is never NONE: MeteoAlarm's green is the absence of a notice.
 */
data class AwarenessNotice(
    /** The CAP identifier, with the area after it: one CAP may name several areas. */
    val id: String,
    /** MeteoAlarm's code for the area, `IT003`: for the join, never for the screen. */
    val areaCode: String,
    val hazard: AwarenessHazard,
    val level: WarningLevel,
    val onset: Instant,
    val expires: Instant,
    val sent: Instant,
    /** The issuer's own words, one per language of the CAP (20.6): empty when it wrote none. */
    val texts: List<IssuerText> = emptyList()
)

/**
 * What the issuer wrote under a level, unchanged (20.6, 4 dic 2026): the CAP's `description`
 * and `instruction` in one of its languages. MeteoAlarm's terms (§5) ask that information
 * redistributed with changes, as the app's rows and sentences are, travel with the same
 * information unchanged, and these two are where the issuer's words are. Not its `event` and
 * `headline`: those are the level, the phenomenon and the region, already on the sheet, and in
 * Italian they say «Allerta», which these levels are not.
 */
data class IssuerText(
    /** The language's primary subtag, `it` or `en`. */
    val language: String,
    val description: String?,
    val instruction: String?
)

/** The issuer's words under one level of a region's reading, in every language it wrote. */
data class LevelIssuerText(val level: WarningLevel, val texts: List<IssuerText>) {
    /** The text in [language], else in English, else the first: the issuer's, never translated. */
    fun inLanguage(language: String): IssuerText? =
        texts.firstOrNull { it.language == language }
            ?: texts.firstOrNull { it.language == "en" }
            ?: texts.firstOrNull()
}

/**
 * The feed as last read, for the areas the reader's places are in. A document with a
 * validity of its own, like a bulletin: a notice holds until its [AwarenessNotice.expires]
 * whether or not anything was fetched since.
 *
 * [areas] is what the reading COVERS, and [unread] the areas whose entries could not all be
 * read. Both exist so that an absence can be told from a failure (the lesson of Fase 12,
 * where an area that did not join read as «no warning» over seventy-three live ones): a
 * place whose area is not in [areas] has not been looked at, one in [unread] has something
 * this build could not read, and only an area in the first and not in the second with no
 * notice is a quiet one.
 */
data class AwarenessFeed(
    /** The feed's own `<updated>`: a stamp of its content, not of the request. */
    val stamp: String,
    val readAt: Instant,
    val areas: Set<String>,
    val notices: List<AwarenessNotice>,
    val unread: Set<String> = emptySet()
)

/** One stretch of time a phenomenon is graded over, at one level. */
data class AwarenessWindow(
    val level: WarningLevel,
    val onset: Instant,
    val expires: Instant
) {
    fun isOn(now: Instant): Boolean = !onset.isAfter(now) && now.isBefore(expires)
}

/** A phenomenon over a place's region: its highest level still ahead and when. */
data class HazardAwareness(
    val hazard: AwarenessHazard,
    /** In time order, none over yet, never empty. */
    val windows: List<AwarenessWindow>
) {
    init {
        require(windows.isNotEmpty()) { "a phenomenon is graded over at least one window" }
    }

    val level: WarningLevel get() = windows.maxOf { it.level }

    /** The first window at [level]: the one a line with room for one says. */
    val peak: AwarenessWindow get() = windows.first { it.level == level }
}

/**
 * What the feed says about one place: its region, every phenomenon still ahead, and whether
 * something for the region could not be read. Produced by [AwarenessEngine.forPlace], which
 * answers null rather than a [quiet] one of these when there is nothing to draw, and by
 * [AwarenessEngine.answer], for the page where a quiet region is the answer.
 */
data class PlaceAwareness(
    /** The region as the app names it («Emilia-Romagna»), not as the feed spells it. */
    val region: String,
    /** Highest level first, then in the profile's order. */
    val hazards: List<HazardAwareness>,
    val unread: Boolean,
    /** When the newest of them was issued; null when nothing could be read. */
    val sentAt: Instant?,
    /** The issuer's words, one entry per level still ahead, the highest first (20.6). */
    val issuerTexts: List<LevelIssuerText> = emptyList()
) {
    val maxLevel: WarningLevel get() = hazards.maxOfOrNull { it.level } ?: WarningLevel.NONE

    /** When the last of its windows ends: a notification of it leaves the shade then (7 dic 2026). */
    val endsAt: Instant? get() = hazards.flatMap { it.windows }.maxOfOrNull { it.expires }

    /** When the first of its windows ends: a notification of it is written again then, so it
     * never lists a window that is over (7 dic 2026). */
    val nextEnd: Instant? get() = hazards.flatMap { it.windows }.minOfOrNull { it.expires }

    /** A region that was read, whole, and has nothing ahead: «nothing reported». */
    val quiet: Boolean get() = hazards.isEmpty() && !unread

    /**
     * The same, with only the windows [keep] lets through, and the phenomena left with one
     * (8 dic 2026): what a notification written again may say, against what it said before and
     * the channels the reader left open.
     */
    fun only(keep: (AwarenessHazard, WarningLevel) -> Boolean): PlaceAwareness {
        val kept = hazards.mapNotNull { hazard ->
            hazard.windows.filter { keep(hazard.hazard, it.level) }
                .takeIf { it.isNotEmpty() }
                ?.let { hazard.copy(windows = it) }
        }
        val levels = kept.flatMap { hazard -> hazard.windows.map { it.level } }.toSet()
        return copy(hazards = kept, issuerTexts = issuerTexts.filter { it.level in levels })
    }
}

/**
 * What a region's notification still in the shade becomes when it is due to be written again
 * (8 dic 2026, the review), from [AwarenessEngine.rewriteOf].
 */
sealed interface AwarenessStanding {

    /** What it still has to say, at the reader's level ([AwarenessEngine.standing]). */
    data class Says(val awareness: PlaceAwareness) : AwarenessStanding

    /** Nothing left at the reader's level: it goes. */
    data object Over : AwarenessStanding

    /**
     * The region has entries the app could not read: the notification stays as it is, until
     * its own end or a reading that can. The source fails closed, and a rewrite from the part
     * that was read would make the part that was not a silence.
     */
    data object Unread : AwarenessStanding
}

/**
 * What Alerts answers about the Aeronautica Militare's levels for a place (Fase 20.2): the
 * page where an absence is a value, so every state is one and none is a silence. Today draws
 * only what [AwarenessEngine.forPlace] gives; this is the same reading with its absences.
 */
sealed interface AwarenessAnswer {

    /** The place is not in Italy: the levels do not exist for it, and nothing is drawn. */
    data object NotCovered : AwarenessAnswer

    /** In Italy, and its region has never been read: no answer yet, and the page says so. */
    data class Waiting(val region: String) : AwarenessAnswer

    /**
     * The region as last read. [awareness] may be [PlaceAwareness.quiet]: nothing reported.
     * [checkedAt] is the last look that reached the feed, whether it brought something new
     * or found the same stamp. [stale] is that look older than [AwarenessEngine.StaleAfter]:
     * «nothing reported» then is not an answer about now, and what is in hand, which holds
     * until its own hours, is shown with the age of the look.
     */
    data class Read(val awareness: PlaceAwareness, val checkedAt: Instant, val stale: Boolean) : AwarenessAnswer
}

/**
 * The levels of a region worth a notification (20.3), and what the store burns once it has
 * been shown: one token per phenomenon and day at its level ([AwarenessEngine.toldTokens]).
 * [awareness] holds only the phenomena at or above the level the reader asked to be told
 * from; the page and the sheet keep the rest.
 *
 * [news] is the part of it the reader has not been told (7 dic 2026, the committente): each
 * phenomenon with only the windows that carry a day or a level no earlier notification
 * said. It is why the phone spoke, and what the collapsed line names the hours of. The
 * issuer writes every morning at about half past ten, when last night's fog, already told
 * yesterday, still runs until one: «Nebbia, fino alle 13:00» was the notification of the
 * next night saying the hours of the one ending.
 */
data class AwarenessNotification(
    val awareness: PlaceAwareness,
    val told: List<String>,
    val news: List<HazardAwareness> = emptyList()
)

/**
 * The Italian regions as MeteoAlarm codes them, keyed by the name the warning zones carry
 * ([WarningZone.region]): the join between a place the app has already put in a zone and a
 * feed that speaks in `EMMA_ID`s.
 *
 * Copied on 4 dic 2026 from `MeteoAlarm_Geocodes_2026_11_13.json` (the project's own
 * published table, `meteoalarm-pm-group/documents`): twenty areas for Italy, all `EMMA_ID`,
 * no alias. A table and not a comparison of names on purpose: the feed says «Emilia e
 * Romagna» and «Trentino Alto Adige» where the zones say «Emilia-Romagna» and
 * «Trentino-Alto Adige», and a name that stops matching must fail a test
 * (`AwarenessAreasTest`, against the bundled zones), not a reader.
 */
object AwarenessAreas {

    private val byRegion: Map<String, String> = mapOf(
        "Calabria" to "IT001",
        "Trentino-Alto Adige" to "IT002",
        "Lombardia" to "IT003",
        "Valle d'Aosta" to "IT004",
        "Piemonte" to "IT005",
        "Veneto" to "IT006",
        "Liguria" to "IT007",
        "Emilia-Romagna" to "IT008",
        "Toscana" to "IT009",
        "Umbria" to "IT010",
        "Marche" to "IT011",
        "Lazio" to "IT012",
        "Abruzzo" to "IT013",
        "Molise" to "IT014",
        "Puglia" to "IT015",
        "Campania" to "IT016",
        "Basilicata" to "IT017",
        "Sicilia" to "IT018",
        "Sardegna" to "IT019",
        "Friuli-Venezia Giulia" to "IT020"
    )

    val codes: Set<String> = byRegion.values.toSet()

    val regions: Set<String> = byRegion.keys

    /** The area of a zone's region, or null for a region this table does not know. */
    fun codeOf(region: String): String? = byRegion[region]

    /** The region of an area, as the app names it, or null for a code this table does not know. */
    fun regionOf(code: String): String? = byRegion.entries.firstOrNull { it.value == code }?.key
}

/**
 * Pure reading of the awareness feed: a CAP into notices, the notices into what a place's
 * region is graded at. No clock and no I/O: the caller hands in the instant.
 */
object AwarenessEngine {

    /**
     * The notices one CAP makes, one for each area it names, or **null when it cannot be
     * read**: no `awareness_level` or `awareness_type`, a type or level number the profile
     * does not have, hours that do not parse, an area without an `EMMA_ID`. Null is not an
     * empty list. An empty list is a CAP that was read and says nothing to draw (level 1,
     * MeteoAlarm's green); null is one the caller must count as unread.
     *
     * The first `<info>` is read: the blocks differ in language only, and the parameters are
     * numbers.
     */
    fun notices(cap: CapAlert): List<AwarenessNotice>? {
        val info = cap.infos.firstOrNull() ?: return null
        val levelNumber = number(info.parameters["awareness_level"]) ?: return null
        val typeNumber = number(info.parameters["awareness_type"]) ?: return null
        val level = when (levelNumber) {
            1 -> return emptyList()
            2 -> WarningLevel.YELLOW
            3 -> WarningLevel.ORANGE
            4 -> WarningLevel.RED
            else -> return null
        }
        val hazard = AwarenessHazard.ofType(typeNumber) ?: return null
        val onset = instant(info.onset) ?: return null
        val expires = instant(info.expires) ?: return null
        val sent = instant(cap.sent) ?: return null
        if (info.areas.isEmpty()) return null
        val texts = cap.infos.mapNotNull { block ->
            val language = block.language?.substringBefore('-')?.trim()?.lowercase()
                ?.takeIf { it.isNotEmpty() } ?: return@mapNotNull null
            val description = block.description?.trim()?.takeIf { it.isNotEmpty() }
            val instruction = block.instruction?.trim()?.takeIf { it.isNotEmpty() }
            if (description == null && instruction == null) null
            else IssuerText(language, description, instruction)
        }.distinctBy { it.language }
        return info.areas.map { area ->
            val code = area.geocodes["EMMA_ID"]?.trim()?.takeIf { it.isNotEmpty() } ?: return null
            AwarenessNotice(
                id = "${cap.identifier}:$code",
                areaCode = code,
                hazard = hazard,
                level = level,
                onset = onset,
                expires = expires,
                sent = sent,
                texts = texts
            )
        }
    }

    /**
     * What [feed] says about a place in [region] as of [now], or null when there is nothing
     * to draw: no feed, a region the table does not know, an area this reading did not
     * cover, or a covered area with nothing still ahead and nothing unread.
     *
     * A notice over is dropped. The windows of one phenomenon at one level that touch or
     * overlap are one window: the issuer writes a night and the morning after it as two
     * entries, and «fino alle 13» twice is one statement.
     */
    fun forPlace(feed: AwarenessFeed?, region: String, now: Instant): PlaceAwareness? {
        if (feed == null) return null
        val code = AwarenessAreas.codeOf(region) ?: return null
        if (code !in feed.areas) return null
        return read(feed, code, region, now).takeUnless { it.quiet }
    }

    /**
     * The answer for Alerts (20.2): [forPlace] with its absences said. [region] is null for a
     * place outside Italy. [checkedAt] is the last look that reached the feed (the store's
     * mark); a reading written before the mark existed is as old as itself.
     */
    fun answer(feed: AwarenessFeed?, region: String?, checkedAt: Instant?, now: Instant): AwarenessAnswer {
        val code = region?.let(AwarenessAreas::codeOf) ?: return AwarenessAnswer.NotCovered
        if (feed == null || code !in feed.areas) return AwarenessAnswer.Waiting(region)
        // Never older than the reading it confirms: a mark behind the reading is a clock set back.
        val checked = maxOf(checkedAt ?: feed.readAt, feed.readAt)
        return AwarenessAnswer.Read(
            awareness = read(feed, code, region, now),
            checkedAt = checked,
            stale = Duration.between(checked, now) > StaleAfter
        )
    }

    /**
     * What a notification of [region] still has to say at [now] (7 dic 2026): the phenomena
     * at [minLevel] or above, with their windows not yet over, from the reading in hand; null
     * when nothing is left, and the notification goes. A notification still in the shade on
     * a new day, or past the end of one of its windows, is written again from this.
     *
     * The reading in hand even when it is old: its notices hold until their own hours, and
     * what is written again is what the notification already said, told from now and less
     * what is over. What is new in it is [notificationFor]'s to say, with a sound, once a
     * look has confirmed it: the notifier keeps a rewrite to what the notification carried
     * (8 dic 2026; until then this was only said here, and a rewrite could add a phenomenon,
     * or a level, that no notification had told).
     */
    fun standing(feed: AwarenessFeed?, region: String, minLevel: WarningLevel, now: Instant): PlaceAwareness? {
        val read = forPlace(feed, region, now) ?: return null
        val from = maxOf(minLevel, WarningLevel.YELLOW)
        return read.copy(hazards = read.hazards.filter { it.level >= from }).takeIf { it.hazards.isNotEmpty() }
    }

    /**
     * What the notification of [region], a region [feed] covers, becomes at a rewrite (8 dic
     * 2026, the review): [standing], unless the region has entries the app could not read.
     * Then it is [AwarenessStanding.Unread], and stays as it is: until that day [standing]
     * read what it could, a region read in no part had nothing left, and its notification,
     * an orange included, went as if the issuer had withdrawn it.
     */
    fun rewriteOf(feed: AwarenessFeed, region: String, minLevel: WarningLevel, now: Instant): AwarenessStanding {
        val code = AwarenessAreas.codeOf(region)
        if (code != null && code in feed.unread) return AwarenessStanding.Unread
        return standing(feed, region, minLevel, now)?.let(AwarenessStanding::Says) ?: AwarenessStanding.Over
    }

    /**
     * The notification [awareness] earns (20.3), or null: nothing at [minLevel] or above, or
     * every phenomenon and day of it already told at the same level or higher. The rule is
     * the Protezione Civile's ([OfficialWarningEngine.notificationFor]): a day the reader
     * has not heard about, or a level that went up, is news; the same night said again by
     * the next day's issue, or a level that came down, is the page's.
     *
     * Keyed by [areaCode] and not by place: the level is the region's, and two places in
     * Lombardia are told once. [notified] is the store's ring of burnt tokens.
     */
    fun notificationFor(
        awareness: PlaceAwareness,
        areaCode: String,
        minLevel: WarningLevel,
        notified: Set<String>,
        now: Instant
    ): AwarenessNotification? {
        val from = maxOf(minLevel, WarningLevel.YELLOW)
        val worth = awareness.hazards.filter { it.level >= from }
        if (worth.isEmpty()) return null
        val told = toldTokens(areaCode, worth, from, now)
        if (told.all { covered(it, notified) }) return null
        val news = worth.mapNotNull { hazard ->
            hazard.windows
                .filter { window ->
                    window.level >= from &&
                        windowTokens(areaCode, hazard.hazard, window, now).any { !covered(it, notified) }
                }
                .takeIf { it.isNotEmpty() }
                ?.let { HazardAwareness(hazard.hazard, it) }
        }
        return AwarenessNotification(awareness.copy(hazards = worth), told, news)
    }

    /**
     * `"$areaCode:$HAZARD:$day:$LEVEL"` for every day, from today on, that a window of
     * [hazards] at [minLevel] or above touches: what a notification tells, one phenomenon
     * and day at a time. The days are the issuer's ([IssuerZone]), which for an Italian
     * region are the place's; a window closed at midnight does not touch the day after.
     */
    fun toldTokens(
        areaCode: String,
        hazards: List<HazardAwareness>,
        minLevel: WarningLevel,
        now: Instant
    ): List<String> =
        hazards.flatMap { hazard ->
            hazard.windows.filter { it.level >= minLevel }.flatMap { window ->
                windowTokens(areaCode, hazard.hazard, window, now)
            }
        }.distinct()

    /** The tokens of one window: a day each, from today on, at the window's level. */
    private fun windowTokens(
        areaCode: String,
        hazard: AwarenessHazard,
        window: AwarenessWindow,
        now: Instant
    ): List<String> {
        val today = now.atZone(IssuerZone).toLocalDate()
        val first = maxOf(window.onset.atZone(IssuerZone).toLocalDate(), today)
        val last = window.expires.minusSeconds(1).atZone(IssuerZone).toLocalDate()
        return generateSequence(first) { it.plusDays(1) }.takeWhile { !it.isAfter(last) }
            .map { day -> "$areaCode:${hazard.name}:$day:${window.level.name}" }
            .toList()
    }

    /** Whether [token] is covered by one burnt for the same area, phenomenon and day at the
     * same level or higher. */
    private fun covered(token: String, notified: Set<String>): Boolean {
        val stem = token.substringBeforeLast(':')
        val level = WarningLevel.valueOf(token.substringAfterLast(':'))
        return notified.any { burnt ->
            burnt.substringBeforeLast(':') == stem &&
                WarningLevel.entries.firstOrNull { it.name == burnt.substringAfterLast(':') }
                    ?.let { it >= level } == true
        }
    }

    /** The issuer's calendar, which is every Italian region's. */
    val IssuerZone: ZoneId = ZoneId.of("Europe/Rome")

    /**
     * How old the last look may be before «nothing reported» stops being an answer: six
     * hours, six looks of the job's pace missed. One or two missed are a phone asleep; six
     * are a phone offline or a channel that does not answer, and the issuer writes once a
     * day, in the morning (10:14, 10:34 and 10:36 on 2, 3 and 4 dic 2026), so half a day
     * without a look can be the day's issue missed. A judgement, not a measurement: the
     * levels are shown as the issuer writes them, and nothing of theirs is measured (the
     * committente, 4 dic 2026, PLANNING «I livelli dell'Aeronautica così come sono»).
     */
    val StaleAfter: Duration = Duration.ofHours(6)

    private fun read(feed: AwarenessFeed, code: String, region: String, now: Instant): PlaceAwareness {
        val live = feed.notices.filter { it.areaCode == code && now.isBefore(it.expires) }
        val hazards = live.groupBy { it.hazard }
            .map { (hazard, notices) -> HazardAwareness(hazard, windows(notices)) }
            .sortedWith(compareByDescending<HazardAwareness> { it.level }.thenBy { it.hazard.ordinal })
        return PlaceAwareness(
            region = region,
            hazards = hazards,
            unread = code in feed.unread,
            sentAt = live.maxOfOrNull { it.sent },
            // One text a level: the issuer writes the same words under every phenomenon of a
            // level, and the newest issue's are the ones that stand.
            issuerTexts = live.filter { it.texts.isNotEmpty() }
                .groupBy { it.level }
                .toSortedMap(compareByDescending { it })
                .map { (level, notices) -> LevelIssuerText(level, notices.maxBy { it.sent }.texts) }
        )
    }

    private fun windows(notices: List<AwarenessNotice>): List<AwarenessWindow> {
        val merged = mutableListOf<AwarenessWindow>()
        notices.sortedWith(compareBy({ it.onset }, { it.expires })).forEach { notice ->
            val last = merged.lastOrNull()
            if (last != null && last.level == notice.level && !notice.onset.isAfter(last.expires.plus(Touching))) {
                merged[merged.lastIndex] = last.copy(expires = maxOf(last.expires, notice.expires))
            } else {
                merged += AwarenessWindow(notice.level, notice.onset, notice.expires)
            }
        }
        return merged
    }

    /** The issuer ends a window at :59 and starts the next at :00: a minute apart is touching. */
    private val Touching: Duration = Duration.ofMinutes(1)

    /** «2; yellow; Moderate» → 2: the number before the first semicolon, and only that. */
    private fun number(value: String?): Int? = value?.substringBefore(';')?.trim()?.toIntOrNull()

    private fun instant(text: String?): Instant? =
        text?.let { runCatching { OffsetDateTime.parse(it.trim()).toInstant() }.getOrNull() }
}

/**
 * When the job may ask the feed again. The feed answers no conditional request (measured
 * 11 set 2026, PLANNING «Fase 12»), so an unchanged look is the first packet of the body,
 * read up to its `<updated>` and dropped; cheap, and still a radio wake-up, hence an hour.
 * The Aeronautica issued once a day on the two days seen (10:14 and 10:34, 2 and 3 dic
 * 2026): two days are not a publication hour, so the look has no window.
 */
object AwarenessFetchPolicy {

    val Every: Duration = Duration.ofHours(1)

    /**
     * The pace when a PAGE asks (20.6, 4 dic 2026): ten minutes. MeteoAlarm's terms
     * (§5, last updated 15 mar 2024) ask a redistributor for information «in real-time», on
     * average under five minutes behind the site and never more than ten. A phone cannot poll
     * every ten minutes in the background without paying for it in battery, so the job keeps
     * [Every] and its notifications may come up to an hour late, which the disclaimer the same
     * terms ask for says; but what a reader looks at, on Today or Alerts with the network on,
     * is never older than this. An unchanged look is the first packet of the feed, read up to
     * its `<updated>` (2 to 8 KB).
     */
    val OnScreen: Duration = Duration.ofMinutes(10)

    /**
     * @param held the reading in hand, [wanted] the areas of the reader's places now
     * @param every how old the last attempt may be: [Every] for the job, [OnScreen] for a page
     */
    fun shouldFetch(
        now: Instant,
        held: AwarenessFeed?,
        wanted: Set<String>,
        lastAttempt: Instant?,
        every: Duration = Every
    ): Boolean {
        if (wanted.isEmpty()) return false
        // A place in a region the reading in hand never covered: nothing true can be said
        // of it until it is read, and the hour's pace is not a reason to wait.
        if (held == null || !held.areas.containsAll(wanted)) return true
        return lastAttempt == null || !WeatherFreshness.isFresh(lastAttempt, now, every)
    }
}
