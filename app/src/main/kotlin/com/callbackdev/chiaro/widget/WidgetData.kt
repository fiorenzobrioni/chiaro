package com.callbackdev.chiaro.widget

import android.content.Context
import com.callbackdev.chiaro.data.ActiveSource
import com.callbackdev.chiaro.data.AppSettings
import com.callbackdev.chiaro.data.GpsArrival
import com.callbackdev.chiaro.data.ServiceLocator
import com.callbackdev.chiaro.data.WidgetCityStore
import com.callbackdev.chiaro.domain.WeatherFreshness
import com.callbackdev.chiaro.domain.model.City
import com.callbackdev.chiaro.domain.model.GpsCityId
import com.callbackdev.chiaro.domain.model.MoonPhase
import com.callbackdev.chiaro.domain.placeZone
import com.callbackdev.chiaro.domain.model.WeatherReport
import com.callbackdev.chiaro.domain.sky.SkyJob
import com.callbackdev.chiaro.domain.sky.MoonOfTheNight
import com.callbackdev.chiaro.domain.sky.SkyJobCatalog
import com.callbackdev.chiaro.domain.sky.SkyOccurrence
import com.callbackdev.chiaro.domain.sky.SkyVerdict
import com.callbackdev.chiaro.domain.sky.SkyVerdictEngine
import com.callbackdev.chiaro.data.PowerSaveState
import com.callbackdev.chiaro.domain.RadarLook
import com.callbackdev.chiaro.domain.RadarNow
import com.callbackdev.chiaro.domain.RadarReading
import com.callbackdev.chiaro.domain.WeatherNow
import com.callbackdev.chiaro.domain.warnings.PlaceAwareness
import com.callbackdev.chiaro.domain.warnings.PlaceWarnings
import com.callbackdev.chiaro.domain.warnings.UsAlert
import com.callbackdev.chiaro.domain.warnings.UsAlertEngine
import com.callbackdev.chiaro.ui.sky.SkyStateBuilder
import com.callbackdev.chiaro.ui.sky.SkyUpcoming
import com.callbackdev.chiaro.ui.sky.Tonight
import com.callbackdev.chiaro.ui.today.TodayStateBuilder
import com.callbackdev.chiaro.ui.today.TodayUiState
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.flow.first

/**
 * What a widget knows when it draws. A widget never invents (VISION §5.9): [content]
 * is [TodayStateBuilder]'s own answer over the CACHED report — the same numbers, the
 * same staleness verdict, the same recency trim the app shows, with no network asked
 * at render time. Null city means no place configured; null content means a place
 * with no data yet. Both are said, never papered over.
 */
data class WidgetModel(
    val settings: AppSettings,
    val look: WidgetLook,
    val city: City?,
    /**
     * Whether [city] is where the phone says it is, rather than a place off the saved
     * list. It is the widget's half of Today's header rule (§5.1): a saved "Cavenago"
     * and a fix standing in Cavenago are two identical cards otherwise, and where a
     * number comes from is part of its truth. False for a widget pinned to a saved
     * city — it stays that city while the reader travels — and true for one pinned to the
     * position (14 nov 2026), which is the position wherever the app is looking.
     */
    val fromGps: Boolean,
    val content: TodayUiState.Content?,
    /**
     * The subscribed moments in front of the reader, soonest first (Fase 8b). A list
     * rather than one, because the Sky widget draws as many as the launcher's grant
     * has room for; on a one-cell widget that is exactly [nextMoment] and nothing
     * changes. Capped at [WidgetData.MaxMoments] — every entry costs a verdict, and
     * no home screen is tall enough for more.
     */
    val moments: List<NextMoment>,
    val zone: ZoneId,
    /**
     * The official warning for [city] (Fase 11), or null when there is nothing to draw:
     * no bulletin, a place in no graded zone, or a zone the bulletin leaves green. Read
     * from the store the periodic job writes — never from the network at render time,
     * like everything else on a card.
     */
    val warning: PlaceWarnings? = null,
    /**
     * Whether [warning]'s highest level is tomorrow's only (13 dic 2026, the review of the day's
     * sentence, step 14): its chip and its word then say «domani». On a sunny day a chip that said
     * «Allerta arancione» of tomorrow's storms read as today's.
     */
    val warningTomorrow: Boolean = false,
    /**
     * Tonight as the Sky tab judges it (20 ott 2026): the window's caption at night is the
     * Sky hero's verdict with the numbers that decided it. Null without a report.
     */
    val tonight: Tonight? = null
) {
    /** The one a one-cell widget shows, and the head of every taller one. */
    val nextMoment: NextMoment? get() = moments.firstOrNull()
}

/**
 * The Sky widget's subject: the subscribed moment in front of the reader, judged.
 * [inProgress] is a window that has opened and not closed — the widget says so
 * rather than printing a start time that has been and gone.
 */
data class NextMoment(
    val job: SkyJob,
    val start: Instant,
    val end: Instant?,
    val verdict: SkyVerdict?,
    val inProgress: Boolean,
    /**
     * The moon's shape on the day-moment, and null on every other job — the Sky screen's
     * own rule ([com.callbackdev.chiaro.ui.sky.Moment.moonPhase]): for «La luna oggi» the
     * phase IS the value, so it is what the card draws. Until 21 set 2026 the widget drew
     * a full moon there whatever the sky was doing, which is a picture of a moon nobody
     * could see.
     */
    val moonPhase: MoonPhase? = null
)

object WidgetData {

    /**
     * The model for ONE widget instance: its pinned city if it has one (the
     * inherited [com.callbackdev.chiaro.data.WidgetCityStore], off the bench since
     * the reconfigure flow landed), the app's active place otherwise, and its own
     * look. A pin whose city was removed falls back to the active place — the honest
     * nearest answer, and the reconfigure flow is one long-press away.
     */
    suspend fun load(context: Context, appWidgetId: Int): WidgetModel {
        val settings = ServiceLocator.settingsStore(context).settings.first()
        val kind = ChiaroWidgets.kindOf(context, appWidgetId)
        val look = WidgetLookStore.get(context).lookFor(appWidgetId, kind)
        val pinned = pinnedCity(context, appWidgetId)
        // The active source is only asked for when nothing is pinned: a pin answers
        // the question on its own, and asking anyway would let a GPS fix put its pin
        // on a card that is deliberately watching somewhere else.
        val active = if (pinned == null) activeSource(context) else null
        val city = pinned ?: activeCity(active)
        if (city == null) {
            return WidgetModel(
                settings, look, null, false, null, emptyList(), ZoneId.systemDefault()
            )
        }
        val now = Instant.now()
        val report = ServiceLocator.weatherRepository(context).cachedReport(city)
        // AFTER the report, and not before it (20 set 2026). The position's City carries
        // no timezone on purpose, so this used to fall through to the device's while the
        // content below — built by TodayStateBuilder, which reads the report — used the
        // place's. One card, two clocks, which is the exact thing the note above says
        // this object exists to prevent.
        val zone = placeZone(report, city)
        // Before the content, because the content is built FROM it: the day's sentence
        // is [TodayStateBuilder]'s, and its step zero is the official warning (Fase 11).
        // A card whose sentence did not carry the warning would then draw the chip
        // beside a sentence that says nothing about it — the widget and the app telling
        // two stories about one afternoon, which is the thing this object exists to
        // prevent. Never lets a card fail to draw: a store that cannot be read is a line
        // missing, not a home screen with a hole.
        val warning = runCatching {
            ServiceLocator.warningReader(context).graded(city)
        }.getOrNull()
        // The Aeronautica Militare's level for the place's region (20.4, 4 dic 2026), for the
        // same reason: an orange or a red is a step of the day's sentence on Today, after the
        // place's own severe hour, and a card that left it out would tell the morning a
        // different story than the page under it. It reaches the card ONLY through that
        // sentence: no chip of its own (the committente, 4 dic 2026), because a chip on a
        // card is the place's alert, and a yellow, which is never in the sentence, is never
        // on a card. Read from the store, never fails the card.
        val awareness = awarenessAt(context, city)
        val us = usAlertsAt(context, city)
        // The radar's last look, the one Today reads (27 dic 2026): «Pioggia» on the page over a
        // cloud on the card was two answers to one question. Judged at the instant asked.
        val radar = runCatching { ServiceLocator.radarSource(context).last(city) }.getOrNull()
        // A card on the position that stays on the place it has weather for while the
        // reader is elsewhere says so on its marker line (20 ott 2026), as the page does.
        // The position is the card's place whether it follows the app there or is pinned to
        // it (14 nov 2026): the pin and the «you are elsewhere» are the position's in both.
        val onPosition = city.id == GpsCityId
        val elsewhereKm = city.takeIf { onPosition }?.let {
            ServiceLocator.cityStore(context).locationSettings.first().arrival
                ?.let { reached -> GpsArrival.distanceKm(city, reached) }
        }
        val content = report?.let {
            contentAt(city, it, now, settings, warning, awareness?.invoke(now), us(now), radar)?.copy(elsewhereKm = elsewhereKm)
        }
        return WidgetModel(
            settings = settings,
            look = look,
            city = city,
            fromGps = onPosition,
            content = content,
            moments = moments(context, city, zone, now, report, settings),
            zone = zone,
            warning = warning,
            warningTomorrow = warningTomorrow(warning, now, zone),
            // Only the window reads tonight: the Sky state is a build, and a card that
            // never prints it should not pay for it at every repaint.
            tonight = if (kind == WidgetKind.WINDOW) tonight(context, city, report, settings, now) else null
        )
    }

    /** Tonight, as `SkyStateBuilder` builds it for the Sky tab, over the same subscriptions
     * the moments come from; never lets a card fail to draw. */
    private suspend fun tonight(
        context: Context,
        city: City,
        report: WeatherReport?,
        settings: AppSettings,
        now: Instant
    ): Tonight? {
        if (report == null) return null
        val subscriptions = ServiceLocator.skySubscriptionStore(context).subscriptions.first()
        return runCatching { SkyStateBuilder.build(city, report, subscriptions, settings, now).tonight }.getOrNull()
    }

    /** The widget's pin, the position included ([WidgetCityStore.resolve]). */
    private suspend fun pinnedCity(context: Context, appWidgetId: Int): City? {
        val cityId = ServiceLocator.widgetCityStore(context)
            .current()[appWidgetId] ?: return null
        val store = ServiceLocator.cityStore(context)
        return WidgetCityStore.resolve(cityId, store.cities.first(), store.locationSettings.first())
    }

    private suspend fun activeSource(context: Context): ActiveSource =
        ServiceLocator.cityStore(context).activeSource.first()

    private fun activeCity(source: ActiveSource?): City? = when (source) {
        is ActiveSource.Saved -> source.city
        is ActiveSource.Gps -> source.lastFix
        ActiveSource.None, null -> null
    }

    /**
     * Whether [warning]'s highest level falls on no day but tomorrow (13 dic 2026): the day the
     * headline's own step zero reads ([com.callbackdev.chiaro.ui.today.HeadlineEngine], «today
     * before tomorrow when both carry the peak»), on the place's calendar.
     */
    internal fun warningTomorrow(warning: PlaceWarnings?, now: Instant, zone: ZoneId): Boolean {
        val peak = warning?.takeIf { it.maxLevel != com.callbackdev.chiaro.domain.warnings.WarningLevel.NONE }?.peakDays
            ?: return false
        // Through ZonedDateTime: LocalDate.ofInstant is API 34, the app starts at 33.
        val today = now.atZone(zone).toLocalDate()
        return peak.isNotEmpty() && peak.none { it.date == today }
    }

    /**
     * The region's level ([load] says why a card reads it), read from the store once and judged
     * at the instant asked (13 dic 2026: the cards' sentence is read at later instants too,
     * [sentenceChanges]); never fails the card.
     */
    private suspend fun awarenessAt(context: Context, city: City): ((Instant) -> PlaceAwareness?)? =
        runCatching {
            val reader = ServiceLocator.awarenessReader(context)
            val region = reader.regionOf(city)
            val feed = reader.feed.first()
            return@runCatching { at: Instant -> runCatching { reader.state(region, feed, at) }.getOrNull() }
        }.getOrNull()

    /** The National Weather Service's alerts for [city] (27 dic 2026), read the same way: a step of
     * the sentence and no chip, as the Aeronautica Militare's levels. */
    private suspend fun usAlertsAt(context: Context, city: City): (Instant) -> List<UsAlert> {
        val reading = if (!UsAlertEngine.covers(city)) null
        else runCatching { ServiceLocator.usAlertStore(context).readings.first()[city.cacheKey] }.getOrNull()
        return { at -> reading?.let { UsAlertEngine.live(it, at) }.orEmpty() }
    }

    /** The card's content at [now] over the cached [report]: [TodayStateBuilder]'s own answer. */
    private fun contentAt(
        city: City,
        report: WeatherReport,
        now: Instant,
        settings: AppSettings,
        warning: PlaceWarnings?,
        awareness: PlaceAwareness?,
        usAlerts: List<UsAlert>,
        radar: RadarLook?
    ): TodayUiState.Content? =
        TodayStateBuilder.build(
            city, report, now, settings.updateFrequencyMin,
            userRefreshing = false, error = null, warnings = warning,
            // No quarter-hour sentence on a card that is repainted once a sync.
            readQuarters = false,
            awareness = awareness,
            usAlerts = usAlerts,
            radar = radar
        ) as? TodayUiState.Content

    /**
     * The radar asked again for the cards whose now it had changed, when its image is about to be too old
     * for them (27 dic 2026): called by the alarm that image armed, so about every
     * quarter of an hour, only with the screen on, and only while radar and forecast disagree. Without
     * it a rain that lasts went back to the forecast's cloud on the card while Today kept saying it.
     */
    suspend fun renewRadar(context: Context, appWidgetIds: Collection<Int>, now: Instant) {
        if (appWidgetIds.isEmpty() || PowerSaveState.of(context).isOn()) return
        val source = ServiceLocator.radarSource(context)
        val active = activeCity(activeSource(context))
        appWidgetIds.mapNotNull { pinnedCity(context, it) ?: active }.distinctBy { it.cacheKey }.forEach { city ->
            val sight = (source.last(city) as? RadarLook.Seen)?.sight ?: return@forEach
            val report = ServiceLocator.weatherRepository(context).cachedReport(city)?.let { WeatherNow.prepare(it, now) } ?: return@forEach
            val said = RadarNow.apply(report, sight, sight.at).current.radar?.effect
            if (said != null && said != RadarReading.Effect.AGREES) source.at(city, now)
        }
    }

    /**
     * When the sentence the cards print, or their pair of figures ([cardPair]), changes next on
     * the report they already have, inside [SentenceHorizon] from [now]: one answer a place that
     * has a report, null where nothing changes inside the horizon (13 dic 2026, the review of the
     * day's sentence). A card is repainted when a sync lands, an hour apart by default and two at
     * the most, and in between its sentence stood still while the clock moved: «Pioggia fino alle
     * 15:00 circa» at half past four, «Ombrello verso le 14:00» in the rain, «Possibile temporale
     * nel pomeriggio» at seven. The cards' sentence and their weather line are read at the
     * quarters ahead as they would be drawn then — the same report, the hours gone trimmed, the
     * forecast for now in a block grown old — and the first quarter that reads otherwise is
     * narrowed to its minute. Nothing is fetched: what the card will say then is what the cache
     * already says.
     *
     * **A place, not a card** (14 dic 2026, the review of PR #230): what is read depends on the
     * place and on nothing of the card, and until then five cards on one city read its forecast
     * five times over after every repaint, thirteen quarters each, for one answer. The settings
     * are read once, each place once.
     */
    suspend fun sentenceChanges(context: Context, appWidgetIds: Collection<Int>, now: Instant): List<Instant?> {
        if (appWidgetIds.isEmpty()) return emptyList()
        val settings = ServiceLocator.settingsStore(context).settings.first()
        val units = settings.units
        val active = activeCity(activeSource(context))
        val places = appWidgetIds.mapNotNull { pinnedCity(context, it) ?: active }.distinct()
        return buildList {
            for (city in places) {
                // A place that fails to read is a place with nothing to say, as a card of it is.
                runCatching {
                    val report = ServiceLocator.weatherRepository(context).cachedReport(city) ?: return@runCatching
                    val warning = runCatching { ServiceLocator.warningReader(context).graded(city) }.getOrNull()
                    val awareness = awarenessAt(context, city)
                    val us = usAlertsAt(context, city)
                    // Its image grows old at a minute of its own: the card is painted again then.
                    val radar = runCatching { ServiceLocator.radarSource(context).last(city) }.getOrNull()
                    // The pair too (13 dic 2026): at sunset it becomes tonight's low and tomorrow's
                    // high, as the hero's line does, and back to the day's at midnight.
                    fun said(at: Instant): Triple<String?, String?, CardPair?>? =
                        contentAt(city, report, at, settings, warning, awareness?.invoke(at), us(at), radar)
                            ?.let { Triple(sentence(context, it, units), headline(context, it, units), cardPair(it)) }
                    add(firstChange(now, SentenceHorizon, SentenceStep, ::said))
                }
            }
        }
    }

    /**
     * When the cards are next looked at ([sentenceChanges], one answer a place with a report):
     * the earliest change; the horizon's end where no place changes inside it; null with no
     * place to say. Pure, for the test.
     *
     * The horizon's end (14 dic 2026, the review of PR #230): until then no change inside the
     * three hours armed nothing, on the word that a sync lands within two. A phone with no
     * network, or a job the system holds back, has no sync, and the chain stopped there: a change
     * four hours on («Ombrello verso le 18:00» read at two) was never repainted. One look at the
     * horizon's end reads the three hours after it, from the same cache, and the chain goes on.
     */
    internal fun nextLook(now: Instant, changes: List<Instant?>): Instant? =
        if (changes.isEmpty()) null else changes.filterNotNull().minOrNull() ?: now.plus(SentenceHorizon)

    /**
     * The first instant after [now], to the minute, at which [said] reads otherwise than at
     * [now]: stepped by [step] up to [horizon], then narrowed by halves inside the step that
     * changed. Null when nothing changes inside the horizon. Pure, for the test.
     */
    internal fun <T> firstChange(now: Instant, horizon: Duration, step: Duration, said: (Instant) -> T): Instant? {
        val first = said(now)
        var before = now
        var at = now.plus(step)
        val end = now.plus(horizon)
        while (!at.isAfter(end)) {
            if (said(at) != first) {
                var low = before
                var high = at
                while (Duration.between(low, high) > Duration.ofMinutes(1)) {
                    val middle = low.plus(Duration.between(low, high).dividedBy(2))
                    if (said(middle) != first) high = middle else low = middle
                }
                return high
            }
            before = at
            at = at.plus(step)
        }
        return null
    }

    /**
     * How far ahead the cards' sentence is read: past it a sync has landed, at two hours, and
     * where none has the cards are looked at again there ([nextLook]).
     */
    internal val SentenceHorizon: Duration = Duration.ofHours(3)

    /** The quarters the cards' sentence is read at before it is narrowed to the minute. */
    internal val SentenceStep: Duration = Duration.ofMinutes(15)

    /**
     * The subscribed moments in front of the reader, judged — [SkyUpcoming]'s own
     * answers, which are exactly the scheduled rows of the Sky screen's list in the
     * screen's order. The widget and the screen printed two different sunrises until
     * the rule lived in one place (committente, 3 set), and a widget that now prints
     * SEVERAL of them has that much more to disagree about.
     */
    private suspend fun moments(
        context: Context,
        city: City,
        zone: ZoneId,
        now: Instant,
        report: WeatherReport?,
        settings: AppSettings
    ): List<NextMoment> {
        val jobs = ServiceLocator.skySubscriptionStore(context).subscriptions.first()
            .filter { it.enabled }
            .mapNotNull { SkyJobCatalog.byId(it.jobId) }
        return momentsFor(jobs, city, zone, now, report, settings)
    }

    /**
     * [moments] once the subscriptions are read: pure, so the README's pictures of the
     * Sky widget are the moments this function judges and not a copy of it.
     */
    internal fun momentsFor(
        jobs: List<SkyJob>,
        city: City,
        zone: ZoneId,
        now: Instant,
        report: WeatherReport?,
        settings: AppSettings
    ): List<NextMoment> {
        if (jobs.isEmpty()) return emptyList()
        val hours = report?.hourly.orEmpty()
        val dataAge = report?.let { Duration.between(it.systemInfo.lastSync, now) }
        val staleAfter = WeatherFreshness.staleAfter(settings.updateFrequencyMin)
        return SkyUpcoming.allAt(jobs, now, zone, city.coordinates)
            .take(MaxMoments)
            .mapNotNull { upcoming ->
                val at: SkyOccurrence.At = upcoming.at ?: return@mapNotNull null
                val verdict = if (at.job.observable) {
                    SkyVerdictEngine.evaluate(
                        job = at.job,
                        start = at.start,
                        end = at.end,
                        hours = hours,
                        zone = zone,
                        coordinates = city.coordinates,
                        dataAge = dataAge,
                        staleAfter = staleAfter
                    // No verdict on a card when there was no fresh forecast to judge by
                    // (21 ott 2026): the card's word for that «?» would be «Not sure yet»,
                    // the wrong reason. The moment and its clock are the phone's own, and true.
                    ).takeUnless { it.isRefusedForData }
                } else {
                    null
                }
                NextMoment(
                    at.job, at.start, at.end, verdict, upcoming.inProgress,
                    // The screen's one moon ([MoonOfTheNight]): the card on the home screen
                    // names the phase the Sky screen names.
                    moonPhase = if (at.job.id == SkyJobCatalog.MoonToday.id) {
                        MoonPhase.at(MoonOfTheNight.instant(upcoming.date, zone, city.coordinates))
                    } else {
                        null
                    }
                )
            }
    }

    /**
     * How many moments are worth resolving at all. Six compact rows under the hero
     * need a widget five cells tall, which no launcher grid offers; past that the
     * only thing another verdict buys is battery spent on a row nobody can see.
     */
    private const val MaxMoments = 6
}
