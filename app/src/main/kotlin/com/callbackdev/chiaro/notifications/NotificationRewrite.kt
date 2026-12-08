package com.callbackdev.chiaro.notifications

import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.os.Bundle
import androidx.core.app.NotificationCompat
import java.time.Instant
import java.time.LocalDate

/**
 * What lets a warning's notification speak from now for as long as it stays in the shade
 * (7 dic 2026, the committente). Its words are a day's («Oggi», «Domani», «fino alle
 * 13:00»), and a notification is read when the reader looks, not when it was posted: at
 * 16:00 the Protezione Civile's said «Domani: arancione», and said it again the morning of
 * the orange.
 *
 * So each one carries the issuer's day it was written for and, for the Aeronautica's, the
 * end of its first window ([mark]); the shared job, at the run it makes anyway, writes again
 * the ones still in the shade that a new day or an ended window has made wrong ([shown],
 * [quietly]); and the system takes each away when its last hour is over
 * ([NotificationViews.expireAt]), with a timer of its own that wakes nothing of the app.
 */
internal object NotificationRewrite {

    /** The issuer's day the notification's words were written for, `2026-12-07`. */
    const val ExtraDay = "com.callbackdev.chiaro.notification.DAY"

    /** When the first window it lists ends, in epoch milliseconds; absent where none ends
     * inside a day. */
    const val ExtraNextEnd = "com.callbackdev.chiaro.notification.NEXT_END"

    fun mark(builder: NotificationCompat.Builder, day: LocalDate, nextEnd: Instant? = null) {
        builder.addExtras(
            Bundle().apply {
                putString(ExtraDay, day.toString())
                nextEnd?.let { putLong(ExtraNextEnd, it.toEpochMilli()) }
            }
        )
    }

    /**
     * Whether [posted] needs writing again on [today] at [now]: written for another day, or
     * past the end of one of its windows. One posted before the mark existed is written
     * once, and carries it from then on.
     */
    fun outdated(posted: Notification, today: LocalDate, now: Instant): Boolean {
        val extras = posted.extras
        if (extras.getString(ExtraDay) != today.toString()) return true
        val nextEnd = extras.getLong(ExtraNextEnd, 0L)
        return nextEnd > 0L && now.toEpochMilli() >= nextEnd
    }

    /**
     * This app's notifications in the shade, by id: what the reader has not dismissed. Empty
     * when the system will not say, and then nothing is written again.
     */
    fun shown(context: Context): Map<Int, Notification> = runCatching {
        context.getSystemService(NotificationManager::class.java)?.activeNotifications.orEmpty()
            .filter { it.tag == null }
            .associate { it.id to it.notification }
    }.getOrDefault(emptyMap())

    /**
     * The same, for the notifications filed under a tag of their own, by tag (8 dic 2026: the
     * Protezione Civile's, one per place).
     */
    fun shownTagged(context: Context): Map<String, Notification> = runCatching {
        context.getSystemService(NotificationManager::class.java)?.activeNotifications.orEmpty()
            .mapNotNull { posted -> posted.tag?.let { it to posted.notification } }
            .toMap()
    }.getOrDefault(emptyMap())

    /**
     * A rewrite is a correction of words, not news: no sound, no heads-up, a red included, and
     * under the time the reader was first told, so it neither rings nor climbs the shade.
     */
    fun quietly(builder: NotificationCompat.Builder, original: Notification) {
        builder.setWhen(original.`when`)
            .setShowWhen(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
    }
}
