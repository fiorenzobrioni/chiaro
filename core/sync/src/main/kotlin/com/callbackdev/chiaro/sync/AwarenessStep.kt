package com.callbackdev.chiaro.sync

import android.content.Context
import com.callbackdev.chiaro.data.ServiceLocator
import com.callbackdev.chiaro.data.warnings.AwarenessFetchResult
import com.callbackdev.chiaro.domain.model.City
import com.callbackdev.chiaro.domain.warnings.AwarenessFetchPolicy
import java.time.Instant
import kotlinx.coroutines.flow.first

/**
 * The Aeronautica Militare's awareness levels' leg of the periodic job (Fase 20, 4 dic
 * 2026): one look at MeteoAlarm's Italian feed when the hour's pace says so, for the regions
 * of the reader's places. One step per device, **inert** when no place is in Italy (and
 * then the reading kept for the places that were leaves the disk), and
 * silent: it writes a document the screens read and posts nothing. A notification for an
 * orange or a red is a later step of the phase, with its own switch.
 *
 * It never throws to the worker: a look that fails keeps the reading in hand, whose notices
 * hold until their own expiry.
 */
class AwarenessStep(private val context: Context) {

    /**
     * @param places the active place and the saved ones: every region among them is read
     * @param force skip the pace (a pull to refresh)
     */
    suspend fun run(places: List<City>, force: Boolean = false, now: Instant = Instant.now()) {
        val reader = ServiceLocator.awarenessReader(context)
        val wanted = places.mapNotNull { runCatching { reader.areaOf(it) }.getOrNull() }.toSet()
        val store = ServiceLocator.warningStore(context)
        val held = store.awareness.first()
        if (wanted.isEmpty()) {
            // The last place in Italy is gone: what was read for it goes too (storage is
            // bounded by owner), and nothing is asked.
            if (held != null) store.clearAwareness()
            return
        }

        val lastAttempt = store.awarenessAttempt.first()
        if (!force && !AwarenessFetchPolicy.shouldFetch(now, held, wanted, lastAttempt)) return

        store.markAwarenessAttempt(now)
        when (val result = ServiceLocator.awarenessSource(context).fetch(held, wanted, now)) {
            is AwarenessFetchResult.Fresh -> store.setAwareness(result.feed)
            // The same stamp: nothing to rewrite, and the answer is as fresh as this look.
            AwarenessFetchResult.Unchanged -> store.markAwarenessChecked(now)
            // Nothing to record: the reading in hand stays, with its own hours.
            is AwarenessFetchResult.Failed -> Unit
        }
    }
}
