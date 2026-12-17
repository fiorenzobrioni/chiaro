package com.callbackdev.chiaro.sync

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.callbackdev.chiaro.data.ServiceLocator
import com.callbackdev.chiaro.domain.settings.NotificationSettings
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.first

/**
 * Desired-state reconciliation for the single periodic background job (Fase 6),
 * inherited from the earlier app with its battery choices intact: no flex window (default =
 * whole period = maximum OS batching freedom), only a CONNECTED constraint, no
 * battery-not-low (it would suppress severe alerts exactly when they matter; flip
 * here if ever reconsidered), backoff only for the no-network edge. Survives reboots
 * via WorkManager itself.
 *
 * Called after anything that changes the answer: an alert toggle, a rule edit, the
 * update frequency, app start.
 */
object SyncScheduler {

    const val UNIQUE_NAME = "weather-sync"

    /**
     * Whether the job would post anything: gates the alert evaluation in the worker.
     * User rules count only while an enabled one exists — an empty rule list must not
     * keep the phone polling (their master switch went with 15.6, 28 Oct 2026: a rule's
     * own switch is the whole of it), wherever they are bound: a rule on another saved
     * place is read by this same job (15.11, 29 Oct 2026), and one whose place is gone is
     * switched off by [reconcile] itself and by the job's next run (15.13), which then stop
     * counting it. The official
     * warnings count on their own (Fase 11): a reader who wants nothing but the
     * Protezione Civile's bulletin keeps the job alive with that switch alone.
     */
    fun alertsWanted(
        settings: NotificationSettings,
        notificationsEnabled: Boolean,
        hasEnabledRules: Boolean = false
    ): Boolean =
        notificationsEnabled &&
            (
                settings.severeWeatherAlerts || settings.dailySummary ||
                    settings.eveningSummary || settings.precipitationWarning ||
                    settings.officialWarnings || settings.awarenessNotices || hasEnabledRules
                )

    /**
     * Split out pure so the enqueue-vs-cancel decision is unit-testable. A placed
     * home widget keeps the job alive on its own (Fase 8): same interval, same
     * single fetch — it just renders instead of notifying.
     */
    fun shouldRun(
        settings: NotificationSettings,
        notificationsEnabled: Boolean,
        hasEnabledRules: Boolean = false,
        hasWidgets: Boolean = false
    ): Boolean = alertsWanted(settings, notificationsEnabled, hasEnabledRules) || hasWidgets

    suspend fun reconcile(context: Context) {
        val settings = ServiceLocator.settingsStore(context).settings.first()
        val ruleStore = ServiceLocator.ruleStore(context)
        // A rule bound to a place the reader has removed goes off here too (15.13, 29 Oct
        // 2026), before it is counted: the worker switches it off at its next run, but
        // with notifications denied and no widget there is no run, and the orphan stayed
        // on in the store — counted among the enabled, and back to ringing on its own the
        // day its place was saved again, where 15.11 says «off until the reader turns
        // them on». This is the point every edit of Alerts, the widgets, the settings and
        // the app's start already pass through, and the removal of a place now does too.
        ruleStore.switchOffOrphans(ServiceLocator.cityStore(context).cities.first().map { it.id }.toSet())
        val hasEnabledRules = ruleStore.rules.first().any { it.enabled }
        val notificationsEnabled =
            SyncDependencies.notifiers?.notificationsEnabled() ?: false
        val hasWidgets = SyncDependencies.widgets?.hasWidgets() ?: false
        if (shouldRun(settings.notifications, notificationsEnabled, hasEnabledRules, hasWidgets)) {
            val request = PeriodicWorkRequestBuilder<WeatherSyncWorker>(
                settings.updateFrequencyMin.coerceAtLeast(15).toLong(), TimeUnit.MINUTES
            )
                .setConstraints(
                    Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
                )
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.MINUTES)
                .build()
            // UPDATE keeps the periodic cycle on frequency changes; idempotent
            WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork(UNIQUE_NAME, ExistingPeriodicWorkPolicy.UPDATE, request)
        } else {
            cancel(context)
        }
    }

    fun cancel(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(UNIQUE_NAME)
    }
}
