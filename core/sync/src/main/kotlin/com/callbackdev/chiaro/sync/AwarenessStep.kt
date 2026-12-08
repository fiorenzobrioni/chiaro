package com.callbackdev.chiaro.sync

import android.content.Context
import com.callbackdev.chiaro.data.ServiceLocator
import com.callbackdev.chiaro.data.warnings.AwarenessFetchResult
import com.callbackdev.chiaro.domain.model.City
import com.callbackdev.chiaro.domain.settings.NotificationSettings
import com.callbackdev.chiaro.domain.warnings.AwarenessAnswer
import com.callbackdev.chiaro.domain.warnings.AwarenessAreas
import com.callbackdev.chiaro.domain.warnings.AwarenessEngine
import com.callbackdev.chiaro.domain.warnings.AwarenessFetchPolicy
import java.time.Duration
import java.time.Instant
import kotlinx.coroutines.flow.first

/**
 * The Aeronautica Militare's awareness levels' leg of the periodic job (Fase 20, 4 dic
 * 2026): one look at MeteoAlarm's Italian feed when the hour's pace says so, for the regions
 * of the reader's places. One step per device, **inert** when no place is in Italy (and
 * then the reading kept for the places that were leaves the disk). It writes a document
 * the screens read, and since 20.3 it may say what is new in it for the active place's
 * region, behind a switch of its own.
 *
 * It never throws to the worker: a look that fails keeps the reading in hand, whose notices
 * hold until their own expiry.
 */
class AwarenessStep(private val context: Context) {

    /** Who may speak, and of which place: the job's, never a screen's. */
    class Speak(val place: City, val settings: NotificationSettings, val notifiers: SyncNotifiers)

    /**
     * @param places the active place and every place the reader follows, the position's last
     *   fix included whichever page is active (`CityStore.followed`, 8 dic 2026): every region
     *   among them is read, and a reading holds no other, so a place left out here is a place
     *   whose card goes
     * @param force skip the pace (a pull to refresh)
     * @param speak the active place and who posts, or **null for a run that does not speak**:
     *   what a screen asking for the levels passes ([WarningRefresh]), as it does for the
     *   bulletin. A silent run burns nothing, so the job can still say it.
     * @param pace how old the last look may be before another: the job's hour, or ten minutes
     *   when a page asks ([AwarenessFetchPolicy.OnScreen], 20.6)
     */
    suspend fun run(
        places: List<City>,
        force: Boolean = false,
        now: Instant = Instant.now(),
        speak: Speak? = null,
        pace: Duration = AwarenessFetchPolicy.Every
    ) {
        val reader = ServiceLocator.awarenessReader(context)
        val wanted = places.mapNotNull { runCatching { reader.areaOf(it) }.getOrNull() }.toSet()
        val store = ServiceLocator.warningStore(context)
        val held = store.awareness.first()
        if (wanted.isEmpty()) {
            // The last place in Italy is gone: what was read for it goes too (storage is
            // bounded by owner), and nothing is asked.
            if (held != null) store.clearAwareness()
            // And a notification still in the shade for one of its regions has nothing left
            // to keep it true: it goes when it is due to be written again (8 dic 2026).
            if (speak != null) rewrite(speak, now)
            return
        }

        val lastAttempt = store.awarenessAttempt.first()
        if (force || AwarenessFetchPolicy.shouldFetch(now, held, wanted, lastAttempt, pace)) {
            store.markAwarenessAttempt(now)
            when (val result = ServiceLocator.awarenessSource(context).fetch(held, wanted, now)) {
                is AwarenessFetchResult.Fresh -> {
                    store.setAwareness(result.feed)
                    // An orange or a red is a step of the widgets' sentence (20.4), and a
                    // reading can land on a run whose weather came from the cache, with no
                    // commit to repaint them: the bulletin's own road, for the same reason.
                    SyncDependencies.widgets?.repaintAll()
                }
                // The same stamp: nothing to rewrite, and the answer is as fresh as this look.
                AwarenessFetchResult.Unchanged -> store.markAwarenessChecked(now)
                // Nothing to record: the reading in hand stays, with its own hours.
                is AwarenessFetchResult.Failed -> Unit
            }
        }

        if (speak != null) {
            announce(speak, now)
            // After the news, so a level just told is not written twice (7 dic 2026).
            rewrite(speak, now)
        }
    }

    /**
     * What is still in the shade, written again where it was written on an earlier day or one
     * of its windows has ended since (7 dic 2026): every region read, since a notification may
     * have been posted for a region while its place was the active one. No look of its own and
     * no wake-up of its own: it rides on the job's run. A region the reading could not read is
     * left as it is, and one no followed place is in any more is not in the map, nor is any
     * when there is no reading (8 dic 2026, [AwarenessEngine.rewriteOf],
     * [SyncNotifiers.refreshAwareness]).
     */
    private suspend fun rewrite(speak: Speak, now: Instant) {
        if (!speak.settings.awarenessNotices) return
        val feed = ServiceLocator.warningStore(context).awareness.first()
        val regions = feed?.let { read ->
            read.areas.mapNotNull(AwarenessAreas::regionOf).associateWith { region ->
                AwarenessEngine.rewriteOf(read, region, speak.settings.awarenessFrom, now)
            }
        }.orEmpty()
        speak.notifiers.refreshAwareness(regions, now)
    }

    /**
     * What is new for the active place's region, said once (20.3). Read on every run and not
     * only after a look that brought something: a channel muted this morning keeps its
     * chance, as the bulletin's does. Never from a stale reading: a level told from a look
     * of last night may have been withdrawn since, and the page says «not up to date» of the
     * same reading for the same reason.
     */
    private suspend fun announce(speak: Speak, now: Instant) {
        if (!speak.settings.awarenessNotices) return
        val reader = ServiceLocator.awarenessReader(context)
        val region = runCatching { reader.regionOf(speak.place) }.getOrNull() ?: return
        val area = AwarenessAreas.codeOf(region) ?: return
        val store = ServiceLocator.warningStore(context)
        val read = AwarenessEngine.answer(
            store.awareness.first(), region, store.awarenessChecked.first(), now
        ) as? AwarenessAnswer.Read ?: return
        if (read.stale) return
        val notification = AwarenessEngine.notificationFor(
            awareness = read.awareness,
            areaCode = area,
            minLevel = speak.settings.awarenessFrom,
            notified = store.awarenessNotified.first(),
            now = now
        ) ?: return
        // Burns only on a successful post: a muted channel keeps its chance.
        if (speak.notifiers.notifyAwareness(notification, now)) {
            store.recordAwarenessNotified(notification.told)
        }
    }
}
