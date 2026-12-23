package com.callbackdev.chiaro.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.callbackdev.chiaro.data.ServiceLocator
import com.callbackdev.chiaro.domain.WeatherFreshness
import com.callbackdev.chiaro.domain.placeZone
import com.callbackdev.chiaro.domain.sky.SkyJobCatalog
import com.callbackdev.chiaro.domain.sky.SkyReminder
import com.callbackdev.chiaro.domain.sky.SkyReminderPolicy
import com.callbackdev.chiaro.domain.sky.SkyVerdictEngine
import java.time.Duration
import java.time.Instant
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * A sky reminder has come due (Fase 5): decide whether it is worth posting, post it
 * if so, and arm the next one either way.
 *
 * Also handles `BOOT_COMPLETED`. Alarms do not survive a reboot, so without this the
 * reminders would go quiet after a restart and nothing would say why. The shared
 * periodic job (Fase 6) will re-arm on every fetch too, which makes this the fast
 * path rather than the only one.
 */
class SkyAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val appContext = context.applicationContext
        // goAsync, because everything here is a DataStore read and a notification:
        // work measured in milliseconds, but not synchronous.
        val pending = goAsync()
        CoroutineScope(Dispatchers.Default + SupervisorJob()).launch {
            try {
                handle(appContext, intent)
            } finally {
                pending.finish()
            }
        }
    }

    /**
     * The whole of [onReceive] minus the dispatch, so a test can await it instead of
     * racing a fire-and-forget coroutine. [context] is already the application one.
     */
    internal suspend fun handle(context: Context, intent: Intent, now: Instant = Instant.now()) {
        // A reboot only needs the alarm back. One that came due while the phone was off is
        // armed in the past, rings at once and is delivered, or dropped if its moment is over.
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            runCatching { SkyAlarmScheduler.reschedule(context, now) }
            return
        }
        SkyAlarmScheduler.fired(context, now) { due ->
            val carried = carriedBy(intent, now)
            // The one the alarm names, as it was planned, and whatever else is due with it.
            // Each on its own: one that throws must not take the others with it.
            (listOfNotNull(carried) + due.filter { it.jobId != carried?.jobId }).forEach { reminder ->
                try {
                    deliver(context, reminder, now)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    // Not posted, and its fingerprint not burnt.
                }
            }
        }
    }

    private fun carriedBy(intent: Intent, now: Instant): SkyReminder? {
        val jobId = intent.getStringExtra(SkyAlarmScheduler.EXTRA_JOB_ID) ?: return null
        val occurrenceSeconds = intent.getLongExtra(SkyAlarmScheduler.EXTRA_OCCURRENCE, 0L)
        if (occurrenceSeconds == 0L) return null
        return SkyReminder(jobId, now, Instant.ofEpochSecond(occurrenceSeconds))
    }

    private suspend fun deliver(context: Context, reminder: SkyReminder, now: Instant) {
        val jobId = reminder.jobId
        val occurrenceAt = reminder.occurrenceAt
        val job = SkyJobCatalog.byId(jobId) ?: return
        val settings = ServiceLocator.settingsStore(context).settings.first()

        val state = ServiceLocator.skyAlertStateStore(context)
        // One notification per job per occurrence. The alarm can fire twice — a
        // reboot re-arms one that already went out — and the fingerprint is what
        // makes the second one a no-op.
        if (state.wasPosted(reminder.fingerprint)) return

        val city = SkyAlarmScheduler.activeCity(context) ?: return
        val report = ServiceLocator.weatherRepository(context).cachedReport(city)
        val zone = placeZone(report, city)
        // The whole window, as the row of the Sky tab judges it (10 nov 2026): the alarm
        // carries the start alone, and judged on that hour a reminder could say «Great» of a
        // night the row called «So-so». An instant has no far end. Its far end is also when
        // the reminder leaves the shade (7 dic 2026).
        val window = com.callbackdev.chiaro.domain.sky.SkyScheduler
            .occurrenceAt(job, occurrenceAt, zone, city.coordinates)
        val over = com.callbackdev.chiaro.domain.sky.SkyReminderPlanner
            .over(job, occurrenceAt, window?.end)
        // Delivered past its moment (an alarm the device held back): nothing to announce, and
        // the occurrence is decided on, so the fingerprint burns as for a suppressed one.
        if (com.callbackdev.chiaro.domain.sky.SkyReminderPlanner.late(over, now)) {
            state.record(reminder.fingerprint)
            return
        }
        val verdict = if (job.observable) {
            SkyVerdictEngine.evaluate(
                job = job,
                start = occurrenceAt,
                end = window?.end,
                hours = report?.hourly.orEmpty(),
                zone = zone,
                coordinates = city.coordinates,
                dataAge = report?.let { Duration.between(it.systemInfo.lastSync, now) },
                staleAfter = WeatherFreshness.staleAfter(settings.updateFrequencyMin)
            )
        } else {
            null
        }

        if (SkyReminderPolicy.decide(job, verdict, settings.skyNotifyOnFail) !=
            SkyReminderPolicy.Decision.SEND
        ) {
            // Suppressed reminders burn the fingerprint too: the occurrence has been
            // decided on, and re-deciding it at the next re-arm would only produce
            // the same answer a second time.
            state.record(reminder.fingerprint)
            return
        }

        // The moment's sky (21 ott 2026): drawn from the forecast hour the moment falls in,
        // so only with a report, and not from a report the verdict itself refused as stale
        // or missing — the clouds in it would be a forecast nobody stands behind. The job
        // itself counts as followed, so a weak shower's radiant is in its own reminder. A
        // painter that fails is a reminder without a picture, never a reminder not sent.
        val picture = report
            ?.takeIf { verdict?.isRefusedForData != true }
            ?.let {
                runCatching {
                    SkyPictures.scene(
                        context, it, city.coordinates, zone, occurrenceAt,
                        palette = settings.palette, followed = setOf(jobId)
                    )
                }.getOrNull()
            }
        val posted = SkyNotifier.notify(context, jobId, occurrenceAt, zone, verdict, now, picture, over)
        // Only a successful post burns the fingerprint: a muted channel must not
        // consume the one reminder this occurrence had.
        if (posted) state.record(reminder.fingerprint)
    }
}
