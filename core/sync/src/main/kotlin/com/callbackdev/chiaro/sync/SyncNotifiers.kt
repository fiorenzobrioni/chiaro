package com.callbackdev.chiaro.sync

import com.callbackdev.chiaro.domain.Alert
import com.callbackdev.chiaro.domain.model.WeatherReport
import com.callbackdev.chiaro.domain.rules.RuleTrigger
import com.callbackdev.chiaro.domain.settings.UnitSettings
import com.callbackdev.chiaro.domain.warnings.PlaceWarnings
import java.time.LocalDateTime

/**
 * What the worker asks of the app (Fase 6). Notifiers are TEXT — titles, bodies,
 * channels — and text is presentation, which a `:core:*` module must not own. This
 * module decides when something is worth saying; the app decides how to say it.
 *
 * Every `notify*` returns whether the notification actually posted: a fingerprint
 * burns only on a successful post, so a muted channel never consumes the one chance
 * an alert had.
 */
interface SyncNotifiers {

    /** Whether the system will show anything at all right now. */
    fun notificationsEnabled(): Boolean

    /**
     * [report] is the fetch the alert was found in, handed over so the app can say
     * more than the alert's own fingerprint fields carry (Fase 6b): the expanded
     * notification names the window the weather covers, its worst hour and the day's
     * own facts, and all of it has to come from data rather than from a guess. The
     * domain [Alert] stays as narrow as its dedup needs it to be.
     */
    fun notifyAlert(
        alert: Alert,
        report: WeatherReport,
        units: UnitSettings,
        /**
         * The official warnings graded for the place, as the step before the alerts left
         * them, or null where there are none (21 ott 2026): a summary leads with the day's
         * sentence, and the sentence's first step is an orange or red warning — the same
         * ladder Oggi and the widgets read, which must not stop one step short here.
         */
        warnings: PlaceWarnings? = null,
        /** The Aeronautica Militare's levels for the place's region (20.3): an orange or a
         * red of theirs is a step of the same sentence, after the place's own severe hour. */
        awareness: com.callbackdev.chiaro.domain.warnings.PlaceAwareness? = null,
        /** The National Weather Service's alerts, where the place is in the United States. */
        usAlerts: List<com.callbackdev.chiaro.domain.warnings.UsAlert> = emptyList()
    ): Boolean

    fun notifyRule(
        trigger: RuleTrigger,
        cityLabel: String,
        report: WeatherReport,
        now: LocalDateTime,
        units: UnitSettings
    ): Boolean

    /**
     * The notifications of the instant rules whose condition reads false again, by latch key
     * ([com.callbackdev.chiaro.domain.rules.RuleEvaluation.unlatch]), taken out of the shade
     * (7 dic 2026): what they said is over. Nothing by default.
     */
    fun withdrawRules(latchKeys: Set<String>) = Unit

    /** Re-arm the sky reminder alarm: the periodic run is its safety net — an alarm
     * lost to a force-stop comes back at the next fetch instead of never. */
    suspend fun rearmSkyReminders()

    /**
     * An official warning for [city] (Fase 11). [today] is the ISSUER's day, so the
     * notification can call a day "oggi" with the bulletin's own calendar, and [zone] its
     * clock, so the notification leaves the shade at the midnight that closes its last graded
     * day (7 dic 2026). Returns whether it posted: the fingerprint burns only on `true`, like
     * every other.
     */
    fun notifyOfficialWarning(
        notification: com.callbackdev.chiaro.domain.warnings.WarningNotification,
        city: com.callbackdev.chiaro.domain.model.City,
        today: java.time.LocalDate,
        zone: java.time.ZoneId
    ): Boolean

    /**
     * The warning notifications still in the shade from an earlier day of the issuer's
     * calendar, written again for [today] without a sound (7 dic 2026): posted at 16:00 with
     * «Domani: arancione», one said the same on the morning of the orange. [places] are the
     * reader's places with what the bulletin in hand still says of each
     * ([com.callbackdev.chiaro.domain.warnings.OfficialWarningEngine.standing]); null takes
     * the place's notification away. A place no longer among them has its notification
     * taken away when it is due, since nothing can keep it true (8 dic 2026). A notification
     * the reader has dismissed is never brought back. Nothing by default: a run that does not
     * speak has nothing to rewrite.
     */
    fun refreshOfficialWarnings(
        places: List<Pair<com.callbackdev.chiaro.domain.model.City, PlaceWarnings?>>,
        today: java.time.LocalDate,
        zone: java.time.ZoneId
    ) = Unit

    /**
     * A level of the Aeronautica Militare for a region (20.3). Not an official warning and
     * never worded as one: the app's side owns the words, and its test holds them. [now] is
     * the instant the windows are told from. Returns whether it posted: the tokens burn only
     * on `true`.
     */
    fun notifyAwareness(
        notification: com.callbackdev.chiaro.domain.warnings.AwarenessNotification,
        now: java.time.Instant
    ): Boolean

    /**
     * The Aeronautica Militare's notifications still in the shade, written again without a
     * sound where they were written on an earlier day or one of their windows has ended
     * since (7 dic 2026): they speak from now, and never of a window that is over. [regions]
     * maps each region read to what its notification becomes
     * ([com.callbackdev.chiaro.domain.warnings.AwarenessEngine.rewriteOf]): what it still has
     * to say, nothing (it goes), or a region not read (it stays as it is). A region not in the
     * map has no followed place in it any more, and its notification, which nothing can keep
     * true, goes when it is due (8 dic 2026). A notification the reader has dismissed is never
     * brought back.
     */
    fun refreshAwareness(
        regions: Map<String, com.callbackdev.chiaro.domain.warnings.AwarenessStanding>,
        now: java.time.Instant
    ) = Unit

    /**
     * Posts the National Weather Service's [alerts] for [city], the highest first (27 dic 2026);
     * false when it could not, and nothing is burnt. Nothing by default.
     */
    fun notifyUsAlerts(
        city: com.callbackdev.chiaro.domain.model.City,
        alerts: List<com.callbackdev.chiaro.domain.warnings.UsAlert>,
        now: java.time.Instant
    ): Boolean = false

    /**
     * Writes again, without a sound, the National Weather Service's notifications still in the shade, from
     * what holds now at each of [places], every one followed in the United States; null leaves a place's as it
     * is. One with nothing left, or of a place not among them, goes. Never one the reader dismissed.
     */
    fun refreshUsAlerts(
        places: List<Pair<com.callbackdev.chiaro.domain.model.City, List<com.callbackdev.chiaro.domain.warnings.UsAlert>?>>,
        now: java.time.Instant
    ) = Unit
}

/**
 * The widgets, as the worker sees them (Fase 8): whether any are placed — a placed
 * widget keeps the periodic job alive on its own — and how to repaint them all,
 * which the worker does after a FAILED fetch so the stale marker can appear (a
 * successful one repaints through the repository's commit hook instead).
 */
interface SyncWidgets {
    fun hasWidgets(): Boolean
    suspend fun repaintAll()

    /** The places pinned to placed widgets (device review, 3 set): a widget
     * watching Milano while the app watches Roma has no other producer of data, so
     * the periodic job fetches each pinned city too — one extra fetch per distinct
     * pin per period, only while such a widget is placed. The position's last fix is
     * one of them when a widget is pinned to it (14 nov 2026). */
    suspend fun pinnedCities(): List<com.callbackdev.chiaro.domain.model.City>
}

/**
 * The worker's one seam to the app, in the exact shape of `ServiceLocator.install`
 * (Fase 0): the library does not know the app, so the app introduces itself at
 * startup. `ChiaroApplication` calls [install] before any work can run — a worker
 * only ever executes after `Application.onCreate` in its process.
 */
object SyncDependencies {

    @Volatile
    var notifiers: SyncNotifiers? = null
        private set

    @Volatile
    var widgets: SyncWidgets? = null
        private set

    fun install(notifiers: SyncNotifiers, widgets: SyncWidgets? = null) {
        this.notifiers = notifiers
        this.widgets = widgets
    }
}
