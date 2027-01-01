package com.callbackdev.chiaro.ui.today

import com.callbackdev.chiaro.domain.AlertEngine
import com.callbackdev.chiaro.domain.DayPart
import com.callbackdev.chiaro.domain.MorningFrost
import com.callbackdev.chiaro.domain.NowcastEngine
import com.callbackdev.chiaro.domain.PossibleStorm
import com.callbackdev.chiaro.domain.RestOfDay
import com.callbackdev.chiaro.domain.WeatherFreshness
import com.callbackdev.chiaro.domain.WeatherNow
import com.callbackdev.chiaro.domain.model.City
import com.callbackdev.chiaro.domain.model.DailyForecast
import com.callbackdev.chiaro.domain.model.HourlyForecast
import com.callbackdev.chiaro.domain.model.WeatherCondition
import com.callbackdev.chiaro.domain.model.WeatherReport
import com.callbackdev.chiaro.domain.placeZone
import com.callbackdev.chiaro.domain.rules.NotificationRule
import com.callbackdev.chiaro.domain.rules.RuleCheck
import com.callbackdev.chiaro.domain.rules.RuleEngine
import com.callbackdev.chiaro.domain.rules.RulePlaces
import com.callbackdev.chiaro.domain.rules.RuleWindows
import com.callbackdev.chiaro.domain.sky.AstronomyEngine
import com.callbackdev.chiaro.domain.sky.SkyAlmanac
import com.callbackdev.chiaro.domain.sky.SkyJob
import com.callbackdev.chiaro.domain.sky.SkyJobCatalog
import com.callbackdev.chiaro.domain.sky.SkyOccurrence
import com.callbackdev.chiaro.domain.sky.SkyScheduler
import com.callbackdev.chiaro.domain.sky.SkyVerdict
import com.callbackdev.chiaro.domain.sky.SkyVerdictEngine
import com.callbackdev.chiaro.domain.warnings.PlaceWarnings
import com.callbackdev.chiaro.domain.warnings.WarningLevel
import com.callbackdev.chiaro.ui.components.LightPhase
import com.callbackdev.chiaro.ui.components.RibbonHour
import kotlin.math.roundToInt
import java.time.Duration
import java.time.Instant
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

/**
 * The states Today can be in, each one the honest name of a situation the reader is
 * actually in. There is deliberately no "Loading": before anything is known the screen
 * is [Starting] (a skeleton, §8.11), and while a refresh runs the CONTENT stays up —
 * no full-screen spinner exists in this product.
 *
 * [Content.userRefreshing] is narrower than it looks and the name is the point (Fase
 * 3b). It is true only while a refresh the READER asked for is running, because the
 * only thing it drives is the pull-to-refresh indicator, and that indicator means
 * "doing what you just asked". The automatic fetch — cold start, TTL expiry, landing
 * on a page — runs with this false and says nothing: VISION §5.2 spells it out,
 * content first, freshness stated, refresh silent. What the reader is told about an
 * automatic refresh is the freshness chip, which states the real age either way.
 */
sealed interface TodayUiState {

    /** The stores have not answered yet. Painted as a skeleton, never as values. */
    data object Starting : TodayUiState

    /** A fresh install, or every place removed: the one action that fixes it is the
     * whole screen. */
    data object NoPlace : TodayUiState

    /** A place is set but no report for it has ever landed (or the last one no longer
     * covers the present). The skeleton, plus the fetch state and its error. */
    data class Empty(
        val city: City,
        val userRefreshing: Boolean,
        val error: TodayError?
    ) : TodayUiState

    /** The screen. [report] is trimmed to now — hours already over are not in it. */
    data class Content(
        val city: City,
        val report: WeatherReport,
        val zone: ZoneId,
        val now: LocalDateTime,
        /** [now] as the instant it is (23 nov 2026): what the clock's labels cannot tell apart,
         * the night the clocks go back and two hours read 02:00. */
        val nowAt: Instant,
        val night: Boolean,
        val sky: SkySnapshot,
        val headline: Headline?,
        val strip: List<StripHour>,
        val timeline: List<TimelineItem>,
        val week: List<WeekDay>,
        val lastSync: Instant,
        /** The report's cloud is a mean of models (Fase 18.3): the footer says so only then. */
        val cloudsFromModels: Boolean,
        val isStale: Boolean,
        val userRefreshing: Boolean,
        val error: TodayError?,
        /**
         * The official warning for this place (Fase 11), or null where there is none to
         * draw — abroad, no bulletin, or a bulletin whose days are over. Green is null
         * HERE and a value in Avvisi: on this screen an absence is not drawn (§1.1),
         * on that one it is the answer somebody came for.
         */
        val warnings: PlaceWarnings? = null,
        /**
         * The Aeronautica Militare's awareness for the place's region (Fase 20, 4 dic 2026),
         * or null where there is nothing to draw: abroad, a region not read yet, a region
         * with nothing ahead. A second voice beside [warnings], never merged with it.
         */
        val awareness: com.callbackdev.chiaro.domain.warnings.PlaceAwareness? = null,
        /** The National Weather Service's alerts in force or ahead, for a place in the United
         * States (27 dic 2026), the highest class first; empty where there is none to draw. */
        val usAlerts: List<com.callbackdev.chiaro.domain.warnings.UsAlert> = emptyList(),
        /** When the service was last read for them: the sheet's age. Filled by the ViewModel. */
        val usCheckedAt: Instant? = null,
        /** Something in the service's answer could not be read: said, with alerts in [usAlerts] or with none. */
        val usUnread: Boolean = false,
        /** The radar's image around the place, when it has rain to show (27 dic 2026, [RadarView.of]): the section over the hours. */
        val radarView: RadarView? = null,
        /** The same place's radar, rain or not (28 dic 2026): the last row of the details, and what its page opens on. Null
         * abroad and before the first look. */
        val radarHere: RadarHere? = null,
        /** What the radar sees around the place may be snow (29 dic 2026, [com.callbackdev.chiaro.domain.RadarSnow]): its title says so. */
        val radarMaySnow: Boolean = false,
        /** The reader is waiting for the radar's answer, on its page. Filled by the ViewModel. */
        val radarAsking: Boolean = false,
        /**
         * The next two hours a quarter at a time (17 ott 2026), only when something falls in
         * them: the section is not drawn for a dry window, and is never drawn where the app
         * has no 15-minute forecast it stands behind ([NowcastEngine.read] is null there).
         */
        val nowcast: NowcastEngine.Reading? = null,
        /**
         * On the position page, how far the reader now is from [city], in whole
         * kilometres, while the place they reached has no weather yet (20 ott 2026): the
         * page stays on the place it has a forecast for and says so. Null everywhere else.
         * Filled by the ViewModel and the widgets, never by the builder, which knows
         * nothing of fixes.
         */
        val elsewhereKm: Int? = null,
        /**
         * From sunset to midnight, the night's low and tomorrow's high the hero prints in the
         * day's range's place (7 dic 2026, [Tonight]); null while the hero says the day's.
         */
        val tonight: Tonight.Range? = null
    ) : TodayUiState {
        /** Whether the National Weather Service has a card: an alert, or one that could not be read. */
        val drawsUsAlerts: Boolean get() = usAlerts.isNotEmpty() || usUnread

        /** Rain now or in the next two hours, the umbrella's included (27 dic 2026): the radar's image is then worth its whole width. */
        val speaksOfRain: Boolean get() = speaksOfRain(nowcast, report, nowAt)
    }
}

/** Why the last refresh failed, said in words at render time. */
enum class TodayError { OFFLINE, SERVICE, UNKNOWN }

/** Everything the canvas and the ribbon need for this exact moment. */
data class SkySnapshot(
    val sunAltitudeDeg: Double,
    val cloudPct: Int,
    val precipPct: Int,
    val moonIllumination: Double,
    val moonAltitudeDeg: Double,
    val phases: List<LightPhase>,
    val nowFraction: Float,
    /** Where the sun and the moon stand, for the discs on the canvas (23 set 2026):
     * compass bearings, clockwise from north, and the moon's elongation for its phase. */
    val sunAzimuthDeg: Double = 180.0,
    val moonAzimuthDeg: Double = 180.0,
    val moonElongationDeg: Double = 0.0,
    /** The angle of the moon's bright limb as this place sees it now (step 6 of the sky
     * review, 19 ott 2026), and the stars in the canvas' window; the stars only once the sun
     * is under −6°, because until then none is drawn and the engine need not place them. */
    val moonLimbAngleDeg: Double = 0.0,
    val stars: List<com.callbackdev.chiaro.ui.components.StarMark> = emptyList(),
    /** The galactic frame for the Milky Way (20 ott 2026), with the stars; null by day. */
    val galactic: com.callbackdev.chiaro.ui.components.SkyFrame? = null,
    /** Whether the canvas' reader faces north: the side the sun culminates on that day
     * (24 nov 2026, `facesNorth`), the hemisphere's everywhere outside the tropics. */
    val facingNorth: Boolean = false,
    /** Today's sky hour by hour, for the canvas' ribbon (12 ott 2026): the hours ahead, and
     * since 23 nov 2026 the hours so far before them. */
    val hours: List<RibbonHour> = emptyList(),
    /** The canvas' scene (DESIGN §3.9, 15 ott 2026): the cloud layers of the hour, what
     * falls in it by the state engine and how much, and the wind that moves the clouds. */
    val layers: com.callbackdev.chiaro.domain.model.CloudLayers? = null,
    val fall: com.callbackdev.chiaro.ui.components.SkyFall = com.callbackdev.chiaro.ui.components.SkyFall.NONE,
    val fallMmPerHour: Double = 0.0,
    val windKph: Double = 0.0,
    val windFromDeg: Int = 0,
    /** What the scene draws since the review of 9 nov 2026: how thick the fog of an hour in
     * fog is, whether the hour is a thunderstorm, a peak night's radiant in the canvas'
     * camera (degrees across and up) and where celestial north points at the moon. */
    val fog: Float = 0f,
    val thunder: Boolean = false,
    val radiant: androidx.compose.ui.geometry.Offset? = null,
    val moonNorthAngleDeg: Double = 90.0
) {
    /**
     * The share of the light this sky's cloud takes, for its colour ([com.callbackdev.chiaro.ui.theme.SkyPalette.gradient],
     * 23 nov 2026): the light its layers take, or the whole cover while something falls,
     * the same number the clouds drawn on it read ([com.callbackdev.chiaro.ui.components.cloudOpacity]).
     */
    val lightPct: Int
        get() = (com.callbackdev.chiaro.ui.components.cloudOpacity(cloudPct, layers, fall) * 100).roundToInt()
}

enum class TimelineKind {
    SUNRISE, GOLDEN_MORNING_END, GOLDEN_EVENING, SUNSET, BLUE_EVENING, DARK,
    MOONRISE, MOONSET, RAIN_START, RAIN_STOP, RAINBOW,
    /** One of the reader's own rules that holds today (VISION §5.2.4, 15 ott 2026). */
    ALERT
}

/**
 * The Sky's moment a row of the day is (15 ott 2026), whose page the row opens, whose name it
 * prints and whose verdict it carries. The morning's golden hour ends here rather than starts,
 * so its row keeps its own words and opens the morning's page. Null for what the Sky has no
 * page for: the weather's turns, the rainbow and the reader's rules.
 */
val TimelineKind.skyJob: SkyJob?
    get() = when (this) {
        TimelineKind.SUNRISE -> SkyJobCatalog.SunRise
        TimelineKind.GOLDEN_MORNING_END -> SkyJobCatalog.GoldenAm
        TimelineKind.GOLDEN_EVENING -> SkyJobCatalog.GoldenPm
        TimelineKind.SUNSET -> SkyJobCatalog.SunSet
        TimelineKind.BLUE_EVENING -> SkyJobCatalog.BluePm
        // From the sun at −18° the sky is as dark as the sun leaves it: the Sky's «Buio pieno».
        TimelineKind.DARK -> SkyJobCatalog.DarknessWindow
        TimelineKind.MOONRISE -> SkyJobCatalog.MoonRise
        TimelineKind.MOONSET -> SkyJobCatalog.MoonSet
        TimelineKind.RAINBOW, TimelineKind.RAIN_START, TimelineKind.RAIN_STOP, TimelineKind.ALERT -> null
    }

/**
 * A rule of the reader's that holds on this report (15 ott 2026): the rule, and what its
 * first condition read and when, which is what its message's `{trigger.*}` placeholders say.
 */
data class AgendaRule(
    val rule: NotificationRule,
    val value: Double,
    val at: LocalDateTime?
)

/**
 * One row of "the rest of the day". [pct] carries the rain probability of the turns
 * and of the rainbow window; [bearingDeg] is the rainbow's only, and is where to
 * look — a rainbow is the one row on this screen that comes with a direction.
 */
data class TimelineItem(
    val at: LocalDateTime,
    val kind: TimelineKind,
    val pct: Int? = null,
    val bearingDeg: Double? = null,
    /** Where a span ends, for the rows that are spans and not moments (12 ott 2026):
     * the evening's golden hour runs to sunset, its blue hour to the sun at −6°. Null for a
     * moment, and for a span whose end the day does not have. */
    val until: LocalDateTime? = null,
    /** Will the sky allow it (15 ott 2026): the Sky tab's verdict for the same moment, from
     * the same engine on the same hours, so the two tabs cannot disagree. Null for a row
     * that is not a sight (a weather turn, a rule) and for a sight the clouds cannot spoil. */
    val verdict: SkyVerdict? = null,
    /** Why the Sky has no occurrence of this row's sight today («the moon is up all night»),
     * for a row whose clock time is the sun's and not the sky's: full darkness at 20:54 under
     * a full moon is a time the sky will not keep, and the row says so in the Sky's words. */
    val skipped: com.callbackdev.chiaro.domain.sky.SkyNotScheduled? = null,
    /** The reader's rule, on an [TimelineKind.ALERT] row. */
    val rule: AgendaRule? = null,
    /** Holding now rather than at [at]: a rule about this very moment. The row's clock column
     * says «Now», and the row stands before every moment still ahead. */
    val now: Boolean = false
)

/** One cell's worth of forecast, with its own day/night already decided — the strip
 * crosses midnight, so "is it night" is per hour, not per screen. */
data class StripHour(val hour: HourlyForecast, val night: Boolean)

/** One row of the week: the forecast, the day's light, its hours for the in-place
 * expansion, and its forecast sky for the ribbon (12 ott 2026). */
data class WeekDay(
    val forecast: DailyForecast,
    val phases: List<LightPhase>,
    val hours: List<StripHour>,
    val sky: List<RibbonHour> = emptyList(),
    /**
     * The parts of the day in which a storm is possible though no hour is one (Fase 17.5):
     * the day's own field, and on today's row only the parts whose hours are not over
     * ([com.callbackdev.chiaro.domain.PossibleStorm.ahead]). Empty says nothing.
     */
    val storm: List<DayPart> = emptyList(),
    /**
     * Whether the night that ends on this day's morning freezes the ground (Fase 19.3,
     * committente, 2 dic 2026; [com.callbackdev.chiaro.domain.MorningFrost]), **on tomorrow's
     * row only**: the rule is measured on the night ahead and said the day before (Heidke 0.57 in
     * Insubria), and from the day after the forecast of cloud and wind it reads is not measured.
     * The open day's sentence says «brina al mattino».
     */
    val frost: Boolean = false,
    /**
     * Whether that night's air freezes too (committente, 12 dic 2026): the open day's sentence
     * says «gelo al mattino» where it said «brina al mattino». Until then the row said «brina»
     * of a night at −4°, under a hero that said «Gelo stanotte, minima −4°» and an evening summary
     * that said «Gelo: ghiaccio sui vetri»: in the rest of the app «brina» is the ground's frost
     * under an air over zero, and «gelo» the air's.
     */
    val freeze: Boolean = false,
    /** What the row draws, and names to a screen reader: the day from six on (26 dic 2026,
     * [com.callbackdev.chiaro.domain.RestOfDay.icon]). [forecast]'s own state keeps the night. */
    val icon: WeatherCondition = forecast.condition,
    /** The chance the row prints, of the hours [icon] reads and, today and tomorrow, with the
     * model's own wet hour as a second vote (26 and 27 dic 2026,
     * [com.callbackdev.chiaro.domain.RestOfDay.chancePct]). */
    val chancePct: Int? = forecast.precipPct,
    /** Whether the row draws [icon]'s night (26 dic 2026): today's, once the hours it reads are all
     * dark. A clear evening drew a sun on six evenings in ten that were already dark at 18:20. */
    val night: Boolean = false,
    /** A day open enough to draw its rain, its snow and its storm with the sun (26 dic 2026,
     * [com.callbackdev.chiaro.domain.RestOfDay.open]). */
    val open: Boolean = false,
    /** The day's strongest gust where it is a gale, which the closed row marks (26 dic 2026,
     * [com.callbackdev.chiaro.domain.RestOfDay.galeKph]); null on any other day. */
    val galeKph: Double? = null
)

/**
 * Builds [TodayUiState.Content] from a raw report and a moment. Pure and clock-free —
 * everything time-dependent is a parameter — so the whole screen's state is
 * table-testable the way the engines are.
 */
object TodayStateBuilder {

    /** §8.3: the strip is the next 24 full hours; `hourly[0]` is the hour we are in
     * and the canvas' business, not the strip's. */
    const val STRIP_HOURS = 24

    private const val RAIN_TURN_PCT = 50

    /**
     * [warnings] is what the official-warnings step last wrote for this place. It reaches
     * the builder rather than being read here because this object never touches a store. A
     * warning with nothing above NONE is dropped on the way in — the banner is not drawn for a
     * green day, and neither is the sentence.
     */
    fun build(
        city: City,
        report: WeatherReport,
        now: Instant,
        updateFrequencyMin: Int,
        userRefreshing: Boolean,
        error: TodayError?,
        warnings: PlaceWarnings? = null,
        /** Yesterday's high as the history last wrote it ([yesterdayHigh]), for the
         * quiet day's sentence; null where the history has no yesterday. */
        yesterdayHighC: Double? = null,
        /** The reader's rules, for the rest of the day's rows (15 ott 2026); those bound to
         * another place are left out here (15.12). */
        rules: List<NotificationRule> = emptyList(),
        /**
         * Whether to read the quarters at all (17 ott 2026). The page does; a widget must not
         * (`WidgetData` passes false): a card repainted once a sync cannot keep a sentence
         * said in minutes, and «La pioggia smette tra circa 45 minuti» stood on a home screen
         * long after it stopped being true. Off, the state has no section and the sentence is
         * the hourly ladder's, as it was before the quarters.
         */
        readQuarters: Boolean = true,
        /**
         * The Aeronautica Militare's levels for the place's region (Fase 20), as the reader
         * holds them now: the row under the hero, and since 20.3 a step of the sentence when
         * it is an orange or a red. The widgets pass none.
         */
        awareness: com.callbackdev.chiaro.domain.warnings.PlaceAwareness? = null,
        usAlerts: List<com.callbackdev.chiaro.domain.warnings.UsAlert> = emptyList(),
        /** The last look at the radar at the place (27 dic 2026), the same for the page and the cards. */
        radar: com.callbackdev.chiaro.domain.RadarLook? = null,
        /** How high the ground is under the highest of its rain, in metres ([RadarGround.highestRain]); the widgets, that have no title, pass none. */
        highestRainM: Double? = null
    ): TodayUiState {
        val zone = placeZone(report, city)
        // The report as every screen reads it for now (`WeatherNow`, 15.1, 28 Oct 2026): the
        // forecast for now in place of a `current` block over an hour old (24 set 2026,
        // `CurrentEstimate`), then the hours and the days gone dropped; nothing left about the
        // present is the empty state. The widgets build through here too, and inherit it; the
        // Alerts cards read the same preparation, so the two pages answer one way.
        val prepared = WeatherNow.prepare(report, now) ?: return TodayUiState.Empty(city, userRefreshing, error)
        // Everything under the hero that reads the now reads this one: the sky, the sentence, the quarters.
        val trimmed = com.callbackdev.chiaro.domain.RadarNow.apply(
            prepared, (radar as? com.callbackdev.chiaro.domain.RadarLook.Seen)?.sight, now
        )
        val local = LocalDateTime.ofInstant(now, zone)
        val coords = report.location.coordinates
        val sunAltitude = AstronomyEngine.sunAltitude(now, coords)
        val today = AstronomyEngine.solarDay(local.toLocalDate(), zone, coords)
        val currentHour = trimmed.hourly.first()
        val graded = warnings?.takeIf { it.maxLevel != WarningLevel.NONE }
        // The quarters ahead (17 ott 2026): one reading for the sentence and the section.
        val nowcast = if (readQuarters) NowcastEngine.read(trimmed, now) else null
        // The evening's figures (7 dic 2026): from sunset the hero prints tomorrow's high, and
        // the quiet sentence does not say it a second time.
        val tonight = Tonight.of(trimmed, now, zone, coords)
        // The week's rows, today's among them: the quiet morning's sentence is today's row's own
        // (9 dic 2026), read once here so the hero and the row cannot say two days.
        val week = week(trimmed, zone, coords, local)

        return TodayUiState.Content(
            city = city,
            report = trimmed,
            zone = zone,
            now = local,
            nowAt = now,
            night = sunAltitude < 0.0,
            sky = sky(
                at = now,
                local = local,
                zone = zone,
                coords = coords,
                phases = DaylightPhases.phases(today, zone),
                // The whole of today (23 nov 2026): the hours so far paint the spent part too,
                // which the canvas keeps at its 60%, so a grey morning is not drawn as clear.
                hours = DaylightPhases.sky(trimmed.hoursSoFar + trimmed.hourly, local.toLocalDate()),
                // The block's own cover, the one its layers, its word and the cloud tile read
                // (23 nov 2026): the hour's row is the cover at the full hour, up to 59 minutes
                // earlier, and drawn with the block's layers it drew Cavenago's 82% under a
                // word and a tile that said 41%. The row only where the block has none.
                cloudPct = trimmed.current.cloudCoverPct ?: currentHour.cloudCoverPct,
                // A tint, never a printed number: an hour with no chance draws the
                // sky undimmed, the same "not told is not wet" the verdicts apply.
                precipPct = currentHour.precipChancePct ?: 0,
                layers = trimmed.current.cloudLayers,
                wmoCode = trimmed.current.condition.wmoCode,
                visibilityKm = trimmed.current.visibilityKm,
                // The quarter hour just measured, as a rate: the hourly series carries no
                // amounts. No amount served draws as nothing falling: a tint, not a number.
                fallMmPerHour = trimmed.current.precipitation.lastQuarterHourMm?.times(4.0) ?: 0.0,
                windKph = trimmed.current.wind.speedKph,
                windFromDeg = trimmed.current.wind.degree
            ),
            // The ladder first; on a day it has nothing to warn about, the quiet day's own
            // sentence (12 ott 2026) — still the model's facts, never a filler.
            headline = HeadlineEngine.headline(
                trimmed, local, graded,
                nextRain = HeadlineEngine.nextRain(nowcast, zone, trimmed.current.condition.wmoCode),
                awareness = awareness,
                tonightLowC = tonight?.lowC,
                usAlerts = usAlerts
            ) ?: HeadlineEngine.calm(
                trimmed, local, yesterdayHighC,
                tomorrowShown = tonight != null,
                todayRow = todaySentence(week, local),
                warnings = graded,
                awareness = awareness,
                usAlerts = usAlerts
            ),
            strip = trimmed.hourly.drop(1).take(STRIP_HOURS).map { stripHour(it, zone, coords) },
            timeline = timeline(
                trimmed, today, zone, local,
                dataAge = Duration.between(report.systemInfo.lastSync, now),
                staleAfter = WeatherFreshness.staleAfter(updateFrequencyMin),
                // The rules read on this place (15.12, 29 Oct 2026): those that follow the
                // active place and those bound to this one. A rule bound to Bormio is no row
                // of Milano's day, whatever Bormio's forecast says.
                rules = rules.filter { RulePlaces.readsActive(it, city) }
            ),
            week = week,
            lastSync = report.systemInfo.lastSync,
            cloudsFromModels = report.systemInfo.cloudsFromModels,
            isStale = WeatherFreshness.isStale(report.systemInfo.lastSync, updateFrequencyMin, now),
            userRefreshing = userRefreshing,
            error = error,
            warnings = graded,
            awareness = awareness,
            usAlerts = usAlerts,
            radarView = (radar as? com.callbackdev.chiaro.domain.RadarLook.Seen)
                ?.takeIf { com.callbackdev.chiaro.domain.RadarNow.absence(it, now) == null }
                ?.let {
                    RadarView.of(
                        it.area,
                        expected = speaksOfRain(nowcast, trimmed, now)
                    )
                },
            radarHere = RadarHere.of(radar, now),
            radarMaySnow = com.callbackdev.chiaro.domain.RadarSnow.let {
                it.maybe(trimmed.current.tempC, highestRainM, it.lineAt(trimmed.hourly, now))
            },
            nowcast = nowcast?.takeIf { it.wet },
            tonight = tonight
        )
    }

    /**
     * The canvas' sky for one instant: where the sun, the moon, the stars and a peak night's
     * radiant stand at [at], and the weather the scene is drawn from. One function for the
     * sky of now and for the sky of a later hour of today ([skyOf]), so the two cannot be
     * drawn by two arithmetics.
     */
    private fun sky(
        at: Instant,
        local: LocalDateTime,
        zone: ZoneId,
        coords: com.callbackdev.chiaro.domain.model.Coordinates,
        phases: List<LightPhase>,
        hours: List<RibbonHour>,
        cloudPct: Int,
        precipPct: Int,
        layers: com.callbackdev.chiaro.domain.model.CloudLayers?,
        wmoCode: Int,
        visibilityKm: Double?,
        fallMmPerHour: Double,
        windKph: Double,
        windFromDeg: Int
    ): SkySnapshot {
        val sunAltitude = AstronomyEngine.sunAltitude(at, coords)
        val moon = AstronomyEngine.moonIllumination(at)
        val moonAltitude = AstronomyEngine.moonAltitude(at, coords)
        val moonAzimuth = AstronomyEngine.bodyAzimuth(com.callbackdev.chiaro.domain.sky.SkyBody.MOON, at, coords)
        // The reader faces where the sun culminates (24 nov 2026), one frame for the day: the
        // hemisphere's outside the tropics, the sun's side inside them, where facing the
        // equator put the noon sun behind the reader.
        val facingNorth = com.callbackdev.chiaro.ui.components.facesNorth(coords, local.toLocalDate(), zone)
        val facing = com.callbackdev.chiaro.ui.components.StarField.facing(facingNorth)
        return SkySnapshot(
            sunAltitudeDeg = sunAltitude,
            cloudPct = cloudPct,
            precipPct = precipPct,
            moonIllumination = moon.illuminatedFraction,
            moonAltitudeDeg = moonAltitude,
            phases = phases,
            nowFraction = DaylightPhases.fraction(local),
            sunAzimuthDeg = AstronomyEngine.sunAzimuth(at, coords),
            moonAzimuthDeg = moonAzimuth,
            moonElongationDeg = moon.elongation,
            moonLimbAngleDeg = AstronomyEngine.moonBrightLimbAngle(at, coords),
            // The stars that are there, and Venus and Jupiter among them (20 ott 2026); the
            // planets from the sun at −3°, before the stars, because Venus is seen in the dusk.
            stars = (
                if (sunAltitude < -6.0) {
                    com.callbackdev.chiaro.ui.components.StarField.visible(at, coords, facingNorth)
                } else {
                    emptyList()
                }
            ) + (
                if (sunAltitude < com.callbackdev.chiaro.ui.components.StarField.PLANETS_SUN_DEG) {
                    com.callbackdev.chiaro.ui.components.StarField.planets(at, coords, facingNorth)
                } else {
                    emptyList()
                }
            ),
            galactic = if (sunAltitude < -6.0) {
                com.callbackdev.chiaro.ui.components.StarField.galacticFrame(at, coords, facing)
            } else {
                null
            },
            facingNorth = facingNorth,
            hours = hours,
            layers = layers,
            fall = fallOf(wmoCode),
            fallMmPerHour = fallMmPerHour,
            windKph = windKph,
            windFromDeg = windFromDeg,
            fog = fogOf(wmoCode, visibilityKm),
            thunder = thunderOf(wmoCode),
            // A strong shower's peak night, as the window names it (`WindowScene.peakRadiant`):
            // its radiant in the canvas' camera, which faces as the canvas does. Asked for in the dark
            // only, where a meteor could be drawn at all.
            radiant = if (sunAltitude < -10.0) {
                com.callbackdev.chiaro.widget.window.WindowScene.peakRadiant(at, zone, coords, emptySet())?.let {
                    androidx.compose.ui.geometry.Offset(
                        com.callbackdev.chiaro.widget.window.WindowScene.acrossOf(it.azimuthDeg, facing),
                        it.altitudeDeg.toFloat()
                    )
                }
            } else {
                null
            },
            // Where celestial north points at the moon, in the frame of its bright limb: the
            // same projection, with the pole where the sun was (altitude the latitude, due north).
            moonNorthAngleDeg = AstronomyEngine.brightLimbAngle(coords.lat, 0.0, moonAltitude, moonAzimuth)
        )
    }

    /**
     * The sky of another [hour] of today as the models have it (9 nov 2026), for the ribbon
     * dragged through the hours ahead and, since 23 nov 2026, those gone by: the sun and the
     * moon where they stand at the hour's instant, the hour's own cover, layers, state, wind
     * and amount. The model's hour, not a
     * blend of two (CLAUDE.md, «Numbers are one model's per hour»); the canvas glides between
     * one hour's sky and the next, and that is a drawing's motion, not a number.
     */
    fun skyOf(content: TodayUiState.Content, hour: HourlyForecast): SkySnapshot = sky(
        at = hour.at,
        local = hour.time,
        zone = content.zone,
        coords = content.report.location.coordinates,
        phases = content.sky.phases,
        hours = content.sky.hours,
        cloudPct = hour.cloudCoverPct,
        precipPct = hour.precipChancePct ?: 0,
        layers = hour.cloudLayers,
        wmoCode = hour.condition.wmoCode,
        visibilityKm = hour.visibilityKm,
        fallMmPerHour = hour.precipMm ?: 0.0,
        windKph = hour.windKph ?: content.report.current.wind.speedKph,
        windFromDeg = hour.windDirectionDeg ?: content.report.current.wind.degree
    )

    /**
     * The hours ahead the ribbon is dragged through (9 nov 2026): the full hours of today
     * still to start, in order; [hoursBehind] are the other side. The hour we are in is the
     * canvas' own and is not one of them. Read off the instants (23 nov 2026): the night the
     * clocks go back, the second 02:00 is ahead of 02:30 the first time round.
     */
    fun hoursAhead(content: TodayUiState.Content): List<HourlyForecast> {
        val today = content.now.toLocalDate()
        return content.report.hourly.filter { it.time.toLocalDate() == today && it.at.isAfter(content.nowAt) }
    }

    /**
     * The hours the ribbon walks back through (23 nov 2026): today's full hours already over,
     * in order, as the models had them ([com.callbackdev.chiaro.domain.model.WeatherReport.hoursSoFar]).
     * An estimate, and the hero says so under the figure. Over is the END passed, by the
     * phone's clock, as [com.callbackdev.chiaro.domain.WeatherRecency] reads it: the report's
     * hours so far are cut at the provider's hour, which a phone whose clock is behind has not
     * reached, and the hour it is in must stay now's.
     */
    fun hoursBehind(content: TodayUiState.Content): List<HourlyForecast> {
        val today = content.now.toLocalDate()
        return content.report.hoursSoFar.filter {
            it.time.toLocalDate() == today && !it.at.plus(Duration.ofHours(1)).isAfter(content.nowAt)
        }
    }

    /** How thick a fog the canvas draws (9 nov 2026): only on an hour whose state is fog. */
    internal fun fogOf(wmoCode: Int, visibilityKm: Double?): Float =
        if (com.callbackdev.chiaro.domain.WmoCode.isFog(wmoCode)) {
            com.callbackdev.chiaro.ui.components.fogDensity(visibilityKm)
        } else {
            0f
        }

    /** A thunderstorm in the hour's state: the three codes that are one, not the possibility
     * of one (1095), which is a dry hour under a sky that might, and draws nothing. */
    internal fun thunderOf(wmoCode: Int): Boolean = when (com.callbackdev.chiaro.domain.WmoCode.of(wmoCode)) {
        com.callbackdev.chiaro.domain.WmoCode.THUNDERSTORM,
        com.callbackdev.chiaro.domain.WmoCode.THUNDERSTORM_STRONG,
        com.callbackdev.chiaro.domain.WmoCode.THUNDERSTORM_SEVERE -> true
        else -> false
    }

    /** What falls now, by the hour's state (the state engine's, not the provider's code):
     * snow when its phase is frozen, rain for any other falling phase. */
    internal fun fallOf(wmoCode: Int): com.callbackdev.chiaro.ui.components.SkyFall {
        if (!com.callbackdev.chiaro.domain.WmoCode.isPrecipitation(wmoCode)) return com.callbackdev.chiaro.ui.components.SkyFall.NONE
        return if (com.callbackdev.chiaro.domain.WmoCode.of(wmoCode)?.phase == com.callbackdev.chiaro.domain.WmoCode.Phase.FROZEN) {
            com.callbackdev.chiaro.ui.components.SkyFall.SNOW
        } else {
            com.callbackdev.chiaro.ui.components.SkyFall.RAIN
        }
    }

    /**
     * The merged rest of the day (VISION §5.2.4): today's remaining sun moments, the hours
     * where rain becomes likely or stops being, and the reader's own rules that hold today.
     * The cut at midnight of [agenda], plus three things the day's list does and the widget's
     * does not (15 ott 2026):
     *
     * - **a verdict on every sight** ([judged]): «will the sky allow it», the product's first
     *   promise, was the Sky tab's alone, and Today listed a golden hour with no answer;
     * - **the reader's rules** ([ruleRows]), which this list had promised since its first
     *   draft and never drawn;
     * - **the sunset folded into the golden hour** that ends with it ([foldSunset]): «Ora d'oro,
     *   until 19:15» over «Tramonto 19:15» said one time twice.
     */
    private fun timeline(
        report: WeatherReport,
        today: com.callbackdev.chiaro.domain.sky.SolarDay,
        zone: ZoneId,
        now: LocalDateTime,
        dataAge: Duration,
        staleAfter: Duration,
        rules: List<NotificationRule>
    ): List<TimelineItem> {
        val sky = agenda(report, zone, now, until = now.toLocalDate().atTime(LocalTime.MAX), today = today)
            // The moon stays on the Sky tab (committente, 13 ott 2026): on a dry day
            // Today's agenda was the Sky tab again, led by a moonrise nobody plans an
            // afternoon by. The day's arc widget keeps the whole agenda, moon included.
            .filterNot { it.kind == TimelineKind.MOONRISE || it.kind == TimelineKind.MOONSET }
        return (foldSunset(sky).map { judged(it, report, zone, dataAge, staleAfter) } + ruleRows(rules, report, zone, now))
            .sortedWith(compareBy<TimelineItem>({ !it.now }, { it.at }))
    }

    /**
     * The evening's golden hour runs until sunset, and its row says so («until sunset at
     * 19:15»): the sunset's own row, at that same minute, is folded into it. Only when the
     * golden hour is still ahead; once it has begun its row is gone and the sunset keeps its own.
     */
    internal fun foldSunset(items: List<TimelineItem>): List<TimelineItem> {
        val golden = items.firstOrNull { it.kind == TimelineKind.GOLDEN_EVENING } ?: return items
        return items.filterNot { it.kind == TimelineKind.SUNSET && it.at == golden.until }
    }

    /**
     * A sight's verdict, from [SkyVerdictEngine] on the job's own occurrence that day — the
     * window the Sky tab judges, not the row's minute — so the two tabs give one answer.
     */
    private fun judged(
        item: TimelineItem,
        report: WeatherReport,
        zone: ZoneId,
        dataAge: Duration,
        staleAfter: Duration
    ): TimelineItem {
        val job = item.kind.skyJob?.takeIf { it.observable } ?: return item
        val coords = report.location.coordinates
        // An evening's light and its dark are dated by the evening, and can come after midnight.
        val date = when (item.kind) {
            TimelineKind.GOLDEN_EVENING, TimelineKind.BLUE_EVENING, TimelineKind.DARK ->
                item.at.minusHours(12).toLocalDate()
            else -> item.at.toLocalDate()
        }
        val at = when (val occurrence = SkyScheduler.resolve(job, date, zone, coords)) {
            is SkyOccurrence.At -> occurrence
            is SkyOccurrence.None -> return item.copy(skipped = occurrence.reason)
        }
        return item.copy(
            verdict = SkyVerdictEngine.evaluate(
                job = job,
                start = at.start,
                end = at.end,
                hours = report.hourly,
                zone = zone,
                coordinates = coords,
                dataAge = dataAge,
                staleAfter = staleAfter
            )
        )
    }

    /**
     * The reader's rules that hold on this report, as rows of the day (15 ott 2026). What the
     * row says is what the rule's card on Alerts says — [RuleEngine.check], no latch, no
     * fingerprint — so it is a reading of the forecast in the reader's own words, never a
     * promise that the phone will ring: whether it already has today is the job's to know.
     *
     * When: the hour the rule's subject points at, if it is still ahead today (the rain at
     * 17:00 a «rain in the next 6 hours» rule found); no earlier than its window opens, if its
     * window is closed now; and «now» for a rule about this moment. A rule whose window does
     * not open again today is not a row of today.
     */
    internal fun ruleRows(
        rules: List<NotificationRule>,
        report: WeatherReport,
        zone: ZoneId,
        now: LocalDateTime
    ): List<TimelineItem> {
        val coords = report.location.coordinates
        val endOfDay = now.toLocalDate().atTime(LocalTime.MAX)
        return rules.filter { it.enabled }.mapNotNull { rule ->
            val fires = RuleEngine.check(rule, report, now) as? RuleCheck.Fires ?: return@mapNotNull null
            val open = RuleWindows.isOpen(rule.window, now, zone, coords)
            val opening = if (open) {
                null
            } else {
                RuleWindows.nextOpening(rule.window, now, zone, coords)
                    ?.takeIf { !it.isAfter(endOfDay) }
                    ?: return@mapNotNull null
            }
            val ahead = fires.at?.takeIf { it.isAfter(now) && !it.isAfter(endOfDay) }
            val at = listOfNotNull(ahead, opening).maxOrNull()
            TimelineItem(
                at = at ?: now,
                kind = TimelineKind.ALERT,
                rule = AgendaRule(rule, fires.value, fires.at),
                now = at == null
            )
        }
    }

    /**
     * The merged agenda of everything still ahead between [now] and [until]: the sun's
     * moments and the moon's of every date the window touches, the rainbow windows, and
     * the hours where the rain chance crosses half either way. Public and windowed since
     * the day's arc widget (9 set 2026), which lists the next twenty-four hours rather than
     * the rest of today — the widget and the screen printed two different sunrises once
     * before, and the cure was one rule in one place. [today] is the solar day the caller
     * has already computed for [now]'s date, if it has; the others are computed here.
     */
    fun agenda(
        report: WeatherReport,
        zone: ZoneId,
        now: LocalDateTime,
        until: LocalDateTime,
        today: com.callbackdev.chiaro.domain.sky.SolarDay? = null
    ): List<TimelineItem> {
        val coords = report.location.coordinates
        val items = mutableListOf<TimelineItem>()
        fun sun(at: Instant?, kind: TimelineKind, until: Instant? = null) {
            at?.let {
                items += TimelineItem(
                    LocalDateTime.ofInstant(it, zone),
                    kind,
                    until = until?.let { end -> LocalDateTime.ofInstant(end, zone) }
                )
            }
        }
        val firstDate = now.toLocalDate()
        val lastDate = until.toLocalDate()
        var date = firstDate
        while (!date.isAfter(lastDate)) {
            val solar = if (date == firstDate && today != null) {
                today
            } else {
                AstronomyEngine.solarDay(date, zone, coords)
            }
            sun(solar.sunrise, TimelineKind.SUNRISE)
            sun(solar.goldenHourMorningEnd, TimelineKind.GOLDEN_MORNING_END)
            sun(solar.sunset, TimelineKind.SUNSET)

            val lunar = AstronomyEngine.lunarDay(date, zone, coords)
            sun(lunar.moonrise, TimelineKind.MOONRISE)
            sun(lunar.moonset, TimelineKind.MOONSET)
            date = date.plusDays(1)
        }

        // What belongs to an evening, asked of the evening and not of the date: after midnight
        // the last of yesterday's light can still be ahead (23 dic 2026).
        // The two evening hours are spans, and the agenda printed them as moments
        // (review of 12 ott 2026): «Ora d'oro 18:36» left the reader to find out
        // that it lasts until sunset.
        var evening = firstDate.minusDays(1)
        while (!evening.isAfter(lastDate)) {
            SkyAlmanac.goldenEvening(evening, zone, coords)
                ?.let { sun(it.start, TimelineKind.GOLDEN_EVENING, until = it.endInclusive) }
            SkyAlmanac.blueEvening(evening, zone, coords)
                ?.let { sun(it.start, TimelineKind.BLUE_EVENING, until = it.endInclusive) }
            sun(
                SkyAlmanac.sunNight(evening, zone, coords, AstronomyEngine.ASTRONOMICAL_TWILIGHT).dusk,
                TimelineKind.DARK
            )
            evening = evening.plusDays(1)
        }

        // The rainbow windows of the window: geometry (the sun under 42°) and weather
        // (rain likely, sky not shut) at the same time. A possibility, printed with the
        // number it rests on — never a promise (RainbowWindow's own rule).
        com.callbackdev.chiaro.domain.sky.RainbowWindow
            .windows(report.hourly, coords)
            .forEach { rainbow ->
                items += TimelineItem(
                    at = LocalDateTime.ofInstant(rainbow.start, zone),
                    kind = TimelineKind.RAINBOW,
                    pct = rainbow.precipChancePct,
                    bearingDeg = rainbow.lookTowardsDeg,
                    // A window, so the row says until when, as the golden hour's does, and
                    // its page knows whether the bow is now or still ahead.
                    until = LocalDateTime.ofInstant(rainbow.end, zone)
                )
            }

        // Rain turns: the hours where the chance crosses half, up or down.
        val hours = report.hourly.filter {
            val day = it.time.toLocalDate()
            !day.isBefore(firstDate) && !day.isAfter(lastDate)
        }
        hours.zipWithNext().forEach { (a, b) ->
            // A turn needs two hours that both said something: an hour with no
            // forecast chance cannot start the rain and cannot stop it (Fase 26).
            val from = a.precipChancePct ?: return@forEach
            val to = b.precipChancePct ?: return@forEach
            if (from < RAIN_TURN_PCT && to >= RAIN_TURN_PCT) {
                items += TimelineItem(b.time, TimelineKind.RAIN_START, to)
            }
            if (from >= RAIN_TURN_PCT && to < RAIN_TURN_PCT) {
                items += TimelineItem(b.time, TimelineKind.RAIN_STOP)
            }
        }

        return items
            .filter { it.at.isAfter(now) && !it.at.isAfter(until) }
            .sortedBy { it.at }
    }

    /**
     * Yesterday's high, read off the history (13 ott 2026): the newest commit written on
     * yesterday's date in the place's zone, and the `<date>.high_c` it flattened for that
     * date — the forecast for yesterday as it stood at its last fetch, which by then is as
     * close to the day as the app ever gets. No network and no new field: every fetch has
     * been writing it since today joined the horizon (8 set 2026). Null when no commit of
     * yesterday's is there (a new install, a phone that never fetched), or it carries no
     * high for the date. [commits] are in any order; [forecast] is called once, on the
     * commit chosen.
     */
    fun <T> yesterdayHigh(
        commits: List<T>,
        at: (T) -> Instant,
        forecast: (T) -> Map<String, String>,
        today: java.time.LocalDate,
        zone: ZoneId
    ): Double? {
        val yesterday = today.minusDays(1)
        // The date first, the JSON last: one commit is decoded, not the hundred.
        return commits
            .filter { at(it).atZone(zone).toLocalDate() == yesterday }
            .maxByOrNull { at(it) }
            ?.let(forecast)
            ?.get("$yesterday.high_c")
            ?.toDoubleOrNull()
    }

    private fun stripHour(
        hour: HourlyForecast,
        zone: ZoneId,
        coords: com.callbackdev.chiaro.domain.model.Coordinates
    ): StripHour = StripHour(
        hour = hour,
        // The hour's own instant, not its label put back through the zone: on the day
        // a zone falls back the label is ambiguous and `atZone` has to pick one of the
        // two offsets, which is a guess the mapper already answered exactly.
        night = AstronomyEngine.sunAltitude(hour.at, coords) < 0.0
    )

    /**
     * Today's row of the week in its sentence, as its open segment says it (7 dic 2026): the
     * quiet morning's sentence on the hero reads it (committente, 9 dic 2026), so the hero and
     * the row say one day. Null when the week has no today, or the row nothing to say.
     */
    internal fun todaySentence(week: List<WeekDay>, local: LocalDateTime): OpenDaySentence.Sentence? =
        week.firstOrNull { it.forecast.date == local.toLocalDate() }?.let { OpenDaySentence.of(it, timed = true) }

    /** The same from a report trimmed to [local], for a surface that draws no week: the
     * morning summary says the hero's sentence, and reads it from the same row. */
    internal fun todaySentence(report: WeatherReport, zone: ZoneId, local: LocalDateTime): OpenDaySentence.Sentence? =
        todaySentence(week(report, zone, report.location.coordinates, local), local)

    /** The week's rows, each with its light, its hours for the tap-to-expand, its sky, and its
     * possible storm: today's as much of it as is still ahead at [local]. */
    private fun week(
        report: WeatherReport,
        zone: ZoneId,
        coords: com.callbackdev.chiaro.domain.model.Coordinates,
        local: LocalDateTime
    ): List<WeekDay> = report.daily.map { day ->
        val hours = report.hourly
            .filter { it.time.toLocalDate() == day.date }
            .map { stripHour(it, zone, coords) }
        // The night that ends on tomorrow's morning, the only one a row says (19.3).
        val frostNight = if (day.date == local.toLocalDate().plusDays(1)) MorningFrost.night(report.hourly, day.date) else null
        val night = hours.associate { it.hour.at to it.night }
        // Today's row is the rest of the day (23 nov 2026, [RestOfDay]): its icon, chance
        // and facts from the hours still ahead, which are the ones its ribbon draws. The
        // report's hours start at the one now is in, so [hours] already are those.
        val forecast = if (day.date == local.toLocalDate()) {
            RestOfDay.of(day, hours.map { it.hour }) { night[it.at] != true }
        } else {
            day
        }
        WeekDay(
            forecast = forecast,
            phases = DaylightPhases.phases(
                AstronomyEngine.solarDay(day.date, zone, coords), zone
            ),
            hours = hours,
            sky = DaylightPhases.sky(report.hourly, day.date),
            storm = if (day.date == local.toLocalDate()) PossibleStorm.ahead(day, report.hourly, local)
            else day.possibleStorm.orEmpty(),
            frost = frostNight != null,
            freeze = frostNight?.airFreezes == true,
            icon = RestOfDay.icon(hours.map { it.hour }) { night[it.at] != true }
                ?.let(::WeatherCondition) ?: forecast.condition,
            // Today and tomorrow, where the model's own wet hour has a vote (27 dic 2026).
            chancePct = RestOfDay.chancePct(
                forecast, hours.map { it.hour }, near = !day.date.isAfter(local.toLocalDate().plusDays(1))
            ),
            night = day.date == local.toLocalDate() &&
                hours.filter { DayPart.of(it.hour.time) != DayPart.NIGHT }.let { left -> left.isNotEmpty() && left.all { it.night } },
            open = RestOfDay.open(hours.map { it.hour }) { night[it.at] != true },
            galeKph = RestOfDay.galeKph(hours.map { it.hour }, report.location.elevationM)
        )
    }
}

/**
 * The page has rain in it: falling now, in the quarters ahead, or an umbrella's hour that starts within two
 * hours (the committente, 27 dic 2026). The last is the same question where no model computes the quarter,
 * south of Florence and Ancona. Two hours and not the day: of a rain at seven in the evening the radar of
 * noon says nothing. Read on the hours and not on the sentence, which a warning may have taken.
 */
internal fun speaksOfRain(nowcast: NowcastEngine.Reading?, report: WeatherReport, now: Instant): Boolean =
    nowcast?.wet == true || com.callbackdev.chiaro.domain.WmoCode.isPrecipitation(report.current.condition.wmoCode) ||
        report.hourly.any {
            it.at.plus(Duration.ofHours(1)).isAfter(now) && !it.at.isAfter(now.plus(NowcastEngine.WINDOW)) &&
                AlertEngine.isUmbrella(it) && !AlertEngine.isFewDrops(report.hourly, it)
        }
