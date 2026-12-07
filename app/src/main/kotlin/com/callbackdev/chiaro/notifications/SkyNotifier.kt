package com.callbackdev.chiaro.notifications

import android.app.PendingIntent
import android.content.Context
import android.graphics.Bitmap
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.callbackdev.chiaro.MainActivity
import com.callbackdev.chiaro.ui.shell.ShellDestination
import com.callbackdev.chiaro.ui.shell.ShellTab
import com.callbackdev.chiaro.R
import com.callbackdev.chiaro.domain.sky.SkyJobCatalog
import com.callbackdev.chiaro.domain.sky.SkyVerdict
import com.callbackdev.chiaro.domain.sky.SkyVerdictKind
import com.callbackdev.chiaro.ui.sky.SkyText
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * The sky reminder as a system notification (Fase 5). The title is the moment's own
 * name in the reader's language; the body is the lead, the time, and the verdict
 * WITH its number — a reminder that says "clear" without the figure it read is an
 * opinion, and this app does not send opinions. The dotted job ids never appear.
 *
 * Expanded (Fase 6b), the same pieces stop sharing a line — the lead, then the
 * verdict with its number, then the catalog's own sentence on what this moment IS.
 * That last line is the reminder's whole point for anyone who subscribed to "the
 * blue hour" once and has forgotten what it means, and it is already written: the
 * Sky screen prints the same sentence.
 *
 * Opened with a [picture] (21 ott 2026, [SkyPictures]): the scene of the moment — the
 * window widget's and the hero's drawing of that hour's sky — between the lead and the
 * catalog's sentence, with the long text kept whole for the surfaces that draw no
 * picture. No picture, and the body is the long text as before.
 *
 * One channel, one notification id per job: a second reminder for the same moment
 * replaces the first instead of stacking.
 *
 * It says the time and not how long to wait (7 dic 2026, the committente): «Tra 30 minuti»
 * was true at the instant it was posted and wrong at every later reading, and a reminder is
 * read when the reader looks. It leaves the shade when its moment is over ([over],
 * [com.callbackdev.chiaro.domain.sky.SkyReminderPlanner.over]), on the system's timer.
 */
object SkyNotifier {

    const val CHANNEL_ID = "sky_reminders"

    /**
     * Posts the reminder; false when notifications are off or the channel is muted —
     * the caller must then NOT burn the fingerprint, so the reminder can still fire
     * if the reader re-enables the channel.
     */
    fun notify(
        context: Context,
        jobId: String,
        occurrenceAt: Instant,
        zone: ZoneId,
        verdict: SkyVerdict?,
        now: Instant,
        picture: Bitmap? = null,
        /** When the moment is over, and the notification leaves; null leaves it to the reader. */
        over: Instant? = null
    ): Boolean {
        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled()) return false
        ensureChannel(context, manager)
        if (manager.getNotificationChannelCompat(CHANNEL_ID)?.importance ==
            NotificationManagerCompat.IMPORTANCE_NONE
        ) {
            return false
        }

        val lines = lines(context, occurrenceAt, zone, verdict, now)
        val title = context.getString(SkyText.nameRes(jobId))
        val collapsed = lines.joinToString(" · ")
        val explanation = context.getString(SkyText.explanationRes(jobId))
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_chiaro)
            .setColor(NotificationViews.accent(context))
            .setContentTitle(title)
            // Collapsed: one line, so the pieces share it. BigTextStyle is also what
            // stops the system from eliding the verdict on a narrow screen.
            .setContentText(collapsed)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText((lines + explanation).joinToString("\n"))
            )
            .setContentIntent(openApp(context, notificationId(jobId)))
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_EVENT)
        NotificationViews.expireAt(builder, over, now)
        // The moment's sky, when the receiver could draw it: one bitmap for both grounds,
        // because a picture of the sky has no dress to change with the shade.
        picture?.let {
            NotificationViews.expandWithChart(
                context, builder, title, collapsed, listOf(explanation).map { listOf(it) },
                NotificationCharts.Themed(it, it),
                context.getString(
                    R.string.notif_sky_picture_desc,
                    occurrenceAt.atZone(zone).format(clockFormat(context))
                )
            )
        }
        val notification = builder.build()
        return try {
            manager.notify(notificationId(jobId), notification)
            true
        } catch (e: SecurityException) {
            false // POST_NOTIFICATIONS revoked between the check and the post
        }
    }

    /**
     * The two facts the reminder is made of: «Alle 18:32» and «Bello, nuvole 8%». Joined by
     * a dot when the notification has one line, stacked when it has more — same words
     * either way, so the two forms cannot drift. A moment on another day than the one the
     * reminder is posted on (a one-day lead, a three-hour lead past midnight) is named by its
     * day, «Martedì alle 18:32»: the time alone would read as today's, and «domani» would be
     * wrong by the morning.
     */
    private fun lines(
        context: Context,
        occurrenceAt: Instant,
        zone: ZoneId,
        verdict: SkyVerdict?,
        now: Instant
    ): List<String> {
        val moment = occurrenceAt.atZone(zone)
        val time = moment.format(clockFormat(context))
        val lead = if (moment.toLocalDate() == now.atZone(zone).toLocalDate()) {
            context.getString(R.string.sky_notification_at, time)
        } else {
            val locale = context.resources.configuration.locales[0]
            val day = moment.format(DateTimeFormatter.ofPattern("EEEE", locale))
                .replaceFirstChar { it.titlecase(locale) }
            context.getString(R.string.sky_notification_day_at, day, time)
        }
        return listOfNotNull(lead, verdict?.let { verdictLine(context, it) })
    }

    /** The verdict word and its arithmetic, or the honest reason there is none. */
    private fun verdictLine(context: Context, verdict: SkyVerdict): String {
        val word = context.getString(SkyText.verdictWordRes(verdict.kind))
        val detail = if (verdict.kind == SkyVerdictKind.UNKNOWN) {
            SkyText.unknownReason(context.resources, verdict)
        } else {
            SkyText.chipEvidence(context.resources, verdict)
        }
        return if (detail != null) "$word, $detail" else word
    }

    private fun clockFormat(context: Context): DateTimeFormatter =
        DateTimeFormatter.ofPattern(
            if (android.text.format.DateFormat.is24HourFormat(context)) "HH:mm" else "h:mm a"
        )

    /**
     * One id per job: a second reminder for the same job replaces the first. Derived
     * from the catalog position rather than `jobId.hashCode()` — two colliding hashes
     * would silently make one moment's reminder overwrite another's.
     */
    private fun notificationId(jobId: String): Int =
        7000 + SkyJobCatalog.all.indexOfFirst { it.id == jobId }.coerceAtLeast(0)

    /**
     * Cielo (21 set 2026), which is where this reminder comes from and where the rest
     * of the answer is: the moment's row with its bell, the verdict with the number
     * that decided it, and the catalog's sentence on what the moment even is.
     *
     * [requestCode] is the notification's own id and not the `0` it was, now that the
     * destination rides in the extras: every door into this app is one intent, and
     * `PendingIntent` tells two of them apart by the request code alone — a shared
     * `0` would let `FLAG_UPDATE_CURRENT` rewrite another notifier's destination under
     * a notification already on the shade. See [ShellDestination].
     */
    private fun openApp(context: Context, requestCode: Int): PendingIntent =
        PendingIntent.getActivity(
            context,
            requestCode,
            ShellDestination.intent(context, MainActivity::class.java, ShellTab.SKY),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

    private fun ensureChannel(context: Context, manager: NotificationManagerCompat) {
        manager.createNotificationChannel(
            NotificationChannelCompat.Builder(
                CHANNEL_ID, NotificationManagerCompat.IMPORTANCE_DEFAULT
            )
                .setName(context.getString(R.string.sky_channel_name))
                .setDescription(context.getString(R.string.sky_channel_description))
                .build()
        )
    }
}
