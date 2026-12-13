package com.callbackdev.chiaro.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.getSystemService
import java.time.Instant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * The cards repainted when their sentence stops being true (13 dic 2026, the review of the
 * day's sentence, point 18).
 *
 * A card is repainted when a sync lands, an hour apart by default and two at the most
 * (`updatePeriodMillis` is 0 on purpose: the shared job is the clock). In between the sentence
 * stood still while the clock moved, and the cards said «Pioggia fino alle 15:00 circa» at half
 * past four, «Ombrello verso le 14:00» in the rain. So after every repaint the household reads
 * on the cache when the first card's sentence would read otherwise ([WidgetData.sentenceChange])
 * and arms **one** alarm there, which repaints from the same cache.
 *
 * **What it costs.** No fetch: the repaint reads what the cache already holds, as every repaint
 * does. An `RTC` alarm, not a wake-up one: a phone asleep is a home screen nobody looks at, and
 * the alarm is delivered when the screen comes back, which is the moment it is for. Inexact, like
 * every alarm of the app, so the system batches it with its own. One fixed request code, so
 * arming the next replaces the last and no queue can pile up; cancelled when no card would
 * change inside the horizon, or when no card is placed.
 */
object WidgetSentenceAlarm {

    const val ACTION = "com.callbackdev.chiaro.WIDGET_SENTENCE"

    /** Arms the alarm at the first card's next change, or clears it. Called after every repaint. */
    suspend fun arm(context: Context, now: Instant = Instant.now()) {
        val alarms = context.getSystemService<AlarmManager>() ?: return
        val next = ChiaroWidgets.placedIds(context)
            .mapNotNull { id -> runCatching { WidgetData.sentenceChange(context, id, now) }.getOrNull() }
            .minOrNull()
        val intent = pendingIntent(context)
        if (next == null) {
            alarms.cancel(intent)
            return
        }
        alarms.set(AlarmManager.RTC, next.toEpochMilli(), intent)
    }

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

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != WidgetSentenceAlarm.ACTION) return
        val appContext = context.applicationContext
        val pending = goAsync()
        CoroutineScope(Dispatchers.Default + SupervisorJob()).launch {
            try {
                runCatching { ChiaroWidgets.updateAll(appContext) }
            } finally {
                pending.finish()
            }
        }
    }
}
