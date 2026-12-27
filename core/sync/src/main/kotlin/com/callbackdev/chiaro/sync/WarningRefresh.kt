package com.callbackdev.chiaro.sync

import android.content.Context
import com.callbackdev.chiaro.data.ActiveSource
import com.callbackdev.chiaro.data.ServiceLocator
import com.callbackdev.chiaro.domain.model.notificationKey
import com.callbackdev.chiaro.domain.warnings.AwarenessFetchPolicy
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

/**
 * The bulletin, fetched because a SCREEN asked — not because the periodic job woke up.
 *
 * **Why this exists** (found 11 set 2026, and it is a gap Fase 11 left). The plan for that
 * phase said the bulletin is looked for «all'apertura di Oggi… un trascinamento per
 * aggiornare lo forza», and it was never wired: [OfficialWarningsStep] ran from
 * [WeatherSyncWorker] and nowhere else, `SyncScheduler` only ever enqueued *periodic* work,
 * and Today's pull to refresh went to the repository without touching the step. On a fresh
 * install nothing official appeared until WorkManager first fired — up to an hour at the
 * default interval, and the reader had no way to ask.
 *
 * **What it is not.** It does not schedule anything and it does not fetch weather: it is the
 * one leg of the job that a screen may run on its own, and it runs **silently** — it hands
 * the step no notifiers, so a warning found here reaches the banner and the widgets but
 * posts no notification. That is the same division the rest of the app already follows:
 * opening Today fetches the weather and never posts an alert; speaking is the job's.
 * Leaving the fingerprint unburnt is deliberate too — if the reader closes the app before
 * the warning registers, the job will still say it.
 *
 * Everything expensive is already gated inside the step: it is inert when no saved place is
 * graded, its cadence decides whether the network is touched at all, and it never throws.
 *
 * **One at a time.** Today is a pager, so landing on it subscribes one flow per saved place
 * and each of them asks — and the step's cadence does NOT stop them on a fresh install,
 * where `shouldFetch` answers true for as long as there is no bulletin in hand. Without a
 * guard, five saved places would mean five simultaneous downloads of the same bulletin. The
 * first caller runs; the others return at once rather than queueing, and leave a mark.
 *
 * **A mark, not a drop** (8 dic 2026). Until then the others were simply dropped: they all
 * wanted the same document, and the store collector hands it to every page anyway. Not
 * always the same, though. The run in hand read the places when it started, and an ask that
 * came during it may be for a place it did not see (one just added, in a region the reading
 * did not cover), or a pull, which skips the paces the run in hand obeyed: dropped, the
 * page waited for its ten-minute tick, and the pull did nothing. So the caller that runs runs
 * once more when it finds a mark, forced if any of the asks it absorbed was a pull. That
 * second pass is gated by the steps' own paces like the first, and touches the network where
 * the first would: for a region not yet read, for a pull (the head of a feed, 2 to 8 KB), and
 * for the bulletin's own conditional look on an afternoon whose bulletin is not out yet. It
 * runs to its end even when the caller running it is cancelled meanwhile (a page that left):
 * the asks it carries are of callers that have already returned, and nobody else holds them.
 */
object WarningRefresh {

    private val running = AtomicBoolean(false)

    /** An ask that came while a run was going: null none, else whether one of them was a pull. */
    private val missed = AtomicReference<Boolean?>(null)

    /**
     * Runs the warnings leg for the active place, or does nothing when there is no active
     * place. Never throws: a screen that asked for a bulletin and did not get one shows the
     * bulletin it already had, which is the whole contract of that surface.
     *
     * @param force skip the fetch cadence — what a pull to refresh means. A [force] of false
     *   still respects the issuer's publication window, so landing on Today at nine in the
     *   morning costs nothing.
     */
    suspend fun run(context: Context, force: Boolean = false) {
        var ask: Boolean? = force
        // Whether the pass carries other callers' asks, taken from the mark.
        var carried = false
        while (ask != null) {
            val pull: Boolean = ask
            if (!running.compareAndSet(false, true)) {
                // Someone is running: they find the mark when they finish.
                missed.getAndUpdate { (it ?: false) || pull }
                // Unless they finished between the two lines above and nobody else took
                // over: then the mark is this caller's to take back and run.
                if (running.get()) return
                ask = missed.getAndSet(null)
                carried = true
                continue
            }
            try {
                if (carried) withContext(NonCancellable) { fetch(context, pull) } else fetch(context, pull)
                // What came in while this run was going, as one more run.
                ask = missed.getAndSet(null)
            } finally {
                running.set(false)
            }
            // A mark left between the read above and the release: this caller runs it too.
            if (ask == null) ask = missed.getAndSet(null)
            carried = true
        }
    }

    private suspend fun fetch(context: Context, force: Boolean) {
        runCatching {
            val city = when (val source = ServiceLocator.cityStore(context).activeSource.first()) {
                is ActiveSource.Saved -> source.city
                // Background location is off the table by design: last persisted fix only.
                is ActiveSource.Gps -> source.lastFix ?: return
                ActiveSource.None -> return
            }
            // Stable identity, not cacheKey — the same rule the worker follows, so the two
            // paths cannot burn different fingerprints for one place.
            val cityKey = city.notificationKey
            // Every page's place, the position's included whichever page is active (8 dic
            // 2026): a reading is replaced whole and holds only the regions it was asked for.
            val followed = ServiceLocator.cityStore(context).followed.first()
            // The Aeronautica Militare's awareness levels with it (Fase 20): the same
            // screen asks, and a failure of one must not cost the other. At a page's pace,
            // ten minutes, not the job's hour: MeteoAlarm's terms ask for what is shown to
            // be at most ten minutes behind the site (20.6).
            runCatching {
                AwarenessStep(context).run(
                    places = listOf(city) + followed,
                    force = force,
                    pace = AwarenessFetchPolicy.OnScreen
                )
            }
            // The National Weather Service's, for places in the United States (27 dic 2026).
            runCatching {
                UsAlertsStep(context).run(
                    active = city, followed = followed,
                    settings = ServiceLocator.settingsStore(context).settings.first().notifications,
                    notifiers = null, force = force, pace = AwarenessFetchPolicy.OnScreen
                )
            }
            OfficialWarningsStep(context).run(
                active = city,
                cityKey = cityKey,
                others = followed,
                settings = ServiceLocator.settingsStore(context).settings.first().notifications,
                // No notifiers: this run fetches, it does not speak.
                notifiers = null,
                force = force
            )
        }
    }
}
