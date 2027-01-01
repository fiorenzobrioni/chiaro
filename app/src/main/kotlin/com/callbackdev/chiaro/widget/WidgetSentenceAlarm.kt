package com.callbackdev.chiaro.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.getSystemService
import java.time.Duration
import java.time.Instant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/**
 * The cards repainted when their sentence stops being true (13 dic 2026, the review of the
 * day's sentence, point 18).
 *
 * A card is repainted when a sync lands, an hour apart by default and two at the most
 * (`updatePeriodMillis` is 0 on purpose: the shared job is the clock). In between the sentence
 * stood still while the clock moved, and the cards said «Pioggia fino alle 15:00 circa» at half
 * past four, «Ombrello verso le 14:00» in the rain. So after every repaint the household reads
 * on the cache when the first place's sentence would read otherwise ([WidgetData.sentenceChanges])
 * and arms **one** alarm there, which repaints from the same cache.
 *
 * **What it costs.** No fetch: the repaint reads what the cache already holds, as every repaint
 * does; but for the radar's image, 15 KB in Italy and 23 to 240 in the rest of Europe, where it had changed the card's now ([WidgetData.renewRadar]).
 * An `RTC` alarm, not a wake-up one: a phone asleep is a home screen nobody looks at, and
 * the alarm is delivered when the screen comes back, which is the moment it is for. Inexact, like
 * every alarm of the app, so the system batches it with its own. One fixed request code, so
 * arming the next replaces the last and no queue can pile up; cancelled when no card is placed
 * or no place has a report.
 *
 * **Inexact, inside ten minutes** (14 dic 2026, the review of PR #230). Armed with `set`, the
 * alarm was the system's to move as far as it liked («may be deferred and delivered some time
 * later», `AlarmManager.set`; the further ahead, the longer): a change two hours on could be
 * painted long after it, which is the stale sentence the alarm is there to end. `setWindow`
 * asks for a delivery inside [Window] of the change, ten minutes, the shortest window the
 * platform keeps for an inexact alarm (shorter ones are stretched to it since Android 12): still
 * batched, still no `SCHEDULE_EXACT_ALARM`, and a card is about ten minutes behind its clock at the most
 * while the screen is on.
 *
 * **The chain does not stop** (same day). With no change inside the horizon the household is
 * looked at again at the horizon's end ([WidgetData.nextLook]): a sync normally lands before and
 * arms the next, and where none does (no network, a job held back) the cache still says what the
 * card will read four hours on. At most one repaint every three hours of a screen that is on.
 */
object WidgetSentenceAlarm {

    const val ACTION = "com.callbackdev.chiaro.WIDGET_SENTENCE"

    /** Arms the alarm at the first place's next change, or clears it. Called after every repaint. */
    suspend fun arm(context: Context, now: Instant = Instant.now()) {
        val alarms = context.getSystemService<AlarmManager>() ?: return
        val changes = runCatching { WidgetData.sentenceChanges(context, ChiaroWidgets.placedIds(context), now) }
            .getOrDefault(emptyList())
        val next = WidgetData.nextLook(now, changes)
        val intent = pendingIntent(context)
        if (next == null) {
            alarms.cancel(intent)
            return
        }
        alarms.setWindow(AlarmManager.RTC, next.toEpochMilli(), Window.toMillis(), intent)
    }

    /** How long after the change the system may deliver: the platform's floor for an inexact alarm. */
    internal val Window: Duration = Duration.ofMinutes(10)

    private fun pendingIntent(context: Context): PendingIntent = PendingIntent.getBroadcast(
        context,
        REQUEST_CODE,
        Intent(context, WidgetSentenceReceiver::class.java).setAction(ACTION),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    /** One code, because there is one alarm. */
    private const val REQUEST_CODE = 0x5E7
}

/** The alarm come due: the cards repainted from the cache, which arms the next one. */
class WidgetSentenceReceiver : BroadcastReceiver() {

    /** A receiver has ten seconds, and the painting wants its part. */
    private val RadarWait: Duration = Duration.ofSeconds(5)

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != WidgetSentenceAlarm.ACTION) return
        val appContext = context.applicationContext
        val pending = goAsync()
        CoroutineScope(Dispatchers.Default + SupervisorJob()).launch {
            try {
                // The cards the radar speaks on get a new image first, in the few seconds a receiver has.
                runCatching {
                    withTimeoutOrNull(RadarWait.toMillis()) {
                        WidgetData.renewRadar(appContext, ChiaroWidgets.placedIds(appContext), Instant.now())
                    }
                }
                runCatching { ChiaroWidgets.updateAll(appContext) }
            } finally {
                pending.finish()
            }
        }
    }
}
