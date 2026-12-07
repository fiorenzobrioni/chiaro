package com.callbackdev.chiaro.notifications

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.callbackdev.chiaro.MainActivity
import com.callbackdev.chiaro.R
import com.callbackdev.chiaro.domain.warnings.AwarenessAreas
import com.callbackdev.chiaro.domain.warnings.AwarenessEngine
import com.callbackdev.chiaro.domain.warnings.AwarenessHazard
import com.callbackdev.chiaro.domain.warnings.AwarenessNotification
import com.callbackdev.chiaro.domain.warnings.AwarenessWindow
import com.callbackdev.chiaro.domain.warnings.HazardAwareness
import com.callbackdev.chiaro.domain.warnings.PlaceAwareness
import com.callbackdev.chiaro.domain.warnings.WarningLevel
import com.callbackdev.chiaro.ui.shell.ShellDestination
import com.callbackdev.chiaro.ui.shell.ShellTab
import com.callbackdev.chiaro.ui.warnings.AwarenessText
import com.callbackdev.chiaro.ui.warnings.WarningText
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/**
 * A level of the Aeronautica Militare as a system notification (20.3, 4 dic 2026). The
 * second voice, and built to sound like one: the title is the level and the **region**
 * («Livello arancione · Lombardia»), never the place and never «Allerta», which is the
 * Protezione Civile's notification beside this one (`AwarenessNotifierTest` holds the word
 * out of the title and the line). The collapsed line is the phenomenon, its hours and who
 * says it; expanded, every phenomenon with its windows and the source with the hour of issue.
 * What such a level is and is not stays on the sheet the tap opens (20.6, the committente,
 * 4 dic 2026): seen on a phone, the paragraph took the shade's whole room and cut the source
 * off at its end.
 *
 * The opened body has no picture, so its big text is what the shade shows, and its lines are
 * laid out for this phone (6 dic 2026, the committente, from a screenshot on the S24 Ultra:
 * «oggi 17:00 – domani» over «11:00», «dell'Aeronautica» over «Militare»). Each line is
 * stacked at its seams where it does not fit one ([NotificationFit.rows]); the windows, when
 * one of them does not fit, go under their phenomenon and level («Nebbia, livello giallo:»
 * over «Oggi 17:00 – domani 11:00»); the source breaks where its name allows, never inside it.
 *
 * Two channels, like the alert's, and each a step quieter than its twin. An orange or a red
 * sounds without taking the screen (`IMPORTANCE_DEFAULT`, where the alert's is `HIGH`): it is
 * a level for a whole region, not a warning for the place's zone. **A yellow makes no
 * sound** (`IMPORTANCE_LOW`): a yellow for fog is on most days of a winter in the plain, and
 * a phone that rings every morning of December is one whose channel gets switched off, the
 * orange with it. It still arrives, in the shade, for whoever is about to drive.
 *
 * **Nothing here rings at night**, a red included. The alert's red does, because it is the
 * one level the Dipartimento means as «act now» for the place's zone; a red of the region's
 * intensity is said in the morning's shade, and Alerts' own sentence («tranne le allerte
 * rosse») stays true.
 *
 * One fixed id per region: a new issue replaces the notification, never stacks.
 *
 * **It stays true while it stays in the shade** (7 dic 2026, the committente): the system
 * takes it away when its last window ends, and the shared job writes it again, silently and
 * under its first time, when a new day has made its «oggi» yesterday's or one of its windows
 * has ended ([refresh], [NotificationRewrite]).
 *
 * **It speaks from now** (7 dic 2026, the committente: «ieri… oggi… domani…» in the opened
 * body). The issuer writes at about half past ten, when last night's fog, told the day
 * before, still runs until one; its window said whole was «ieri 20:00 – oggi 13:00», a
 * start nobody can act on, and the collapsed line gave its hours, not the next night's that
 * made the phone speak. So the line names the hours of the news
 * ([AwarenessNotification.news]), and a window under way is told by its end («fino alle
 * 13:00»), as on Today's row; the sheet keeps the windows whole, with their start.
 */
object AwarenessNotifier {

    const val CHANNEL_HIGH = "awareness_high"
    const val CHANNEL_YELLOW = "awareness_yellow"

    /**
     * Posts the level; false when notifications are off or the channel is muted, and the
     * caller must then NOT burn the tokens. [now] is the instant the windows are told from.
     */
    fun notify(context: Context, notification: AwarenessNotification, now: Instant): Boolean =
        post(context, notification.awareness, notification.news, now, rewriteOf = null)

    /**
     * Writes again, without a sound, each region's notification still in the shade that was
     * written on an earlier day or lists a window ended since (7 dic 2026), from what it still
     * has to say ([regions], from `AwarenessEngine.standing`); takes it away where nothing is
     * left. One the reader dismissed is not in the shade, and is never brought back.
     */
    fun refresh(context: Context, regions: Map<String, PlaceAwareness?>, now: Instant) {
        val shown = NotificationRewrite.shown(context)
        if (shown.isEmpty()) return
        val today = now.atZone(Zone).toLocalDate()
        regions.forEach { (region, awareness) ->
            val id = notificationId(region)
            val posted = shown[id] ?: return@forEach
            if (!NotificationRewrite.outdated(posted, today, now)) return@forEach
            if (awareness == null || !post(context, awareness, emptyList(), now, rewriteOf = posted)) {
                NotificationManagerCompat.from(context).cancel(id)
            }
        }
    }

    /**
     * The notification of [awareness], new ([rewriteOf] null) or written again over the one
     * in the shade. It leaves the shade by itself when its last window ends, and carries the
     * day it was written for and the end of its first window, which say when it is due to be
     * written again ([NotificationRewrite]).
     */
    private fun post(
        context: Context,
        awareness: PlaceAwareness,
        news: List<HazardAwareness>,
        now: Instant,
        rewriteOf: Notification?
    ): Boolean {
        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled()) return false
        val level = awareness.maxLevel
        if (level == WarningLevel.NONE) return false
        val channel = channelFor(level)
        ensureChannels(context, manager)
        if (manager.getNotificationChannelCompat(channel)?.importance ==
            NotificationManagerCompat.IMPORTANCE_NONE
        ) {
            return false
        }

        val title = title(context, awareness)
        val headline = collapsed(context, awareness, now, news)
        val id = notificationId(awareness.region)
        val builder = NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_stat_chiaro)
            .setColor(NotificationViews.accent(context))
            .setContentTitle(title)
            .setContentText(headline)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bigText(context, awareness, now, news)))
            .setContentIntent(openApp(context, id))
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
        NotificationViews.quietAtNight(builder)
        NotificationRewrite.mark(builder, now.atZone(Zone).toLocalDate(), awareness.nextEnd)
        NotificationRewrite.expireAt(builder, awareness.endsAt, now)
        rewriteOf?.let { NotificationRewrite.quietly(builder, it) }
        return try {
            manager.notify(id, builder.build())
            true
        } catch (e: SecurityException) {
            false // POST_NOTIFICATIONS revoked between the check and the post
        }
    }

    /** «Livello arancione · Lombardia»: the level is the region's, and the title says whose. */
    internal fun title(context: Context, awareness: PlaceAwareness): String =
        context.getString(
            R.string.notif_warning_title,
            AwarenessText.phrase(context, awareness.maxLevel),
            awareness.region
        )

    /**
     * «Nebbia, dalle 18:00 · Aeronautica Militare»: the phenomena at the highest level, the
     * hours of one of them, and the issuer. The hours are the news' ([news]): the first of
     * those phenomena with a window at that level the reader has not been told of, and its
     * first such window. Where the news is elsewhere (a yellow come under an orange told
     * yesterday), the orange still leads the line, as it leads the title, with its first window.
     */
    internal fun collapsed(
        context: Context,
        awareness: PlaceAwareness,
        now: Instant,
        news: List<HazardAwareness> = emptyList()
    ): String {
        val level = awareness.maxLevel
        val top = awareness.hazards.filter { it.level == level }
        val lead = top.firstNotNullOfOrNull { hazard ->
            news.firstOrNull { it.hazard == hazard.hazard }?.windows?.firstOrNull { it.level == level }
        } ?: top.first().peak
        val locale = Locale.getDefault()
        return context.getString(
            R.string.notif_awareness_collapsed,
            AwarenessText.hazards(context, top.map { it.hazard })
                .replaceFirstChar { it.titlecase(locale) },
            AwarenessText.whenPhrase(context, lead, now, Zone, clockFormat(context), locale)
        )
    }

    /**
     * The opened body: the collapsed line, then [expanded]. Both laid out for this phone: the
     * line stacked at its seam where it does not fit one («Nebbia, fino a domani alle 11:00»
     * over «Aeronautica Militare»).
     */
    internal fun bigText(
        context: Context,
        awareness: PlaceAwareness,
        now: Instant,
        news: List<HazardAwareness> = emptyList()
    ): String =
        NotificationFit.rows(context, listOf(listOf(collapsed(context, awareness, now, news)))).single() +
            "\n\n" + expanded(context, awareness, now).joinToString("\n")

    /**
     * Every phenomenon with its windows, and the source with its hour of issue last, laid out
     * for this phone: a line a window where every one fits a row, else each phenomenon and
     * level over its windows; the source in the first of its forms whose rows all fit. A
     * window to come is said whole («domani, 01:00 – 13:00»), one under way by its end
     * («fino alle 13:00»): its start is behind the reader, and was a day ago more often than
     * not («ieri 20:00 – oggi 13:00»).
     */
    internal fun expanded(context: Context, awareness: PlaceAwareness, now: Instant): List<String> {
        val locale = Locale.getDefault()
        val today = now.atZone(Zone).toLocalDate()
        val timeFmt = clockFormat(context)
        val windows = awareness.hazards.flatMap { hazard -> hazard.windows.map { hazard.hazard to it } }
        fun hazardWord(hazard: AwarenessHazard) =
            context.getString(AwarenessText.hazardRes(hazard)).replaceFirstChar { it.titlecase(locale) }
        fun span(window: AwarenessWindow) =
            if (window.isOn(now)) {
                AwarenessText.whenPhrase(context, window, now, Zone, timeFmt, locale)
                    .replaceFirstChar { it.titlecase(locale) }
            } else {
                AwarenessText.range(context, window, today, Zone, timeFmt, locale)
            }
        val inline = windows.map { (hazard, window) ->
            context.getString(
                R.string.notif_awareness_window,
                hazardWord(hazard),
                context.getString(WarningText.levelWordRes(window.level)),
                span(window).replaceFirstChar { it.lowercase(locale) }
            )
        }
        return buildList {
            if (inline.all { NotificationFit.rowsFit(context, it) }) {
                addAll(inline)
            } else {
                // «Nebbia, livello giallo:» once, over each of its windows: on a phone the line
                // was «oggi 17:00 – domani» over «11:00», and a window is one row only alone.
                var head: Pair<AwarenessHazard, WarningLevel>? = null
                windows.forEach { (hazard, window) ->
                    if (head != hazard to window.level) {
                        head = hazard to window.level
                        add(
                            context.getString(
                                R.string.notif_awareness_window_head,
                                hazardWord(hazard),
                                context.getString(WarningText.levelWordRes(window.level))
                            )
                        )
                    }
                    add(span(window))
                }
            }
            add(NotificationFit.rows(context, listOf(sourceForms(context, awareness, timeFmt))).single())
        }
    }

    /**
     * The source with its hour of issue, the sheet's line, in its forms: whole, then over the
     * hour, then with the name broken where it allows («Servizio Meteorologico» over
     * «dell'Aeronautica Militare»), never inside it as the view's own wrap did.
     */
    private fun sourceForms(context: Context, awareness: PlaceAwareness, timeFmt: DateTimeFormatter): List<String> {
        val locale = Locale.getDefault()
        val names = listOf(
            R.string.awareness_sheet_source, R.string.notif_awareness_source_split, R.string.notif_awareness_source_narrow
        ).map { context.getString(it) }
        val sent = awareness.sentAt?.atZone(Zone) ?: return names
        val date = sent.toLocalDate().format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
        val time = sent.toLocalTime().format(timeFmt)
        val issued = context.getString(R.string.notif_awareness_issued, date, time)
        return listOf(context.getString(R.string.awareness_sheet_source_issued, date, time)) +
            names.map { NotificationFit.stacked(it + NotificationFit.Seam + issued, locale) }
    }

    internal fun channelFor(level: WarningLevel): String =
        if (level >= WarningLevel.ORANGE) CHANNEL_HIGH else CHANNEL_YELLOW

    /**
     * One id per region, `4001`–`4020` from the area's own number (`IT003` is 4003): a new
     * issue for Lombardia replaces Lombardia's notification, and the alert's ids (3000–3999)
     * are never touched.
     */
    internal fun notificationId(region: String): Int =
        4000 + (AwarenessAreas.codeOf(region)?.removePrefix("IT")?.toIntOrNull() ?: 0)

    private fun ensureChannels(context: Context, manager: NotificationManagerCompat) {
        manager.createNotificationChannel(
            NotificationChannelCompat.Builder(CHANNEL_HIGH, NotificationManagerCompat.IMPORTANCE_DEFAULT)
                .setName(context.getString(R.string.notif_channel_awareness_high))
                .build()
        )
        manager.createNotificationChannel(
            NotificationChannelCompat.Builder(CHANNEL_YELLOW, NotificationManagerCompat.IMPORTANCE_LOW)
                .setName(context.getString(R.string.notif_channel_awareness_yellow))
                .build()
        )
    }

    /** The hours are the region's, which are the issuer's. */
    private val Zone: ZoneId get() = AwarenessEngine.IssuerZone

    private fun clockFormat(context: Context): DateTimeFormatter =
        DateTimeFormatter.ofPattern(
            if (android.text.format.DateFormat.is24HourFormat(context)) "HH:mm" else "h:mm a"
        )

    private fun openApp(context: Context, requestCode: Int): PendingIntent =
        PendingIntent.getActivity(
            context,
            requestCode,
            // Avvisi, whose head card answers for the region and opens the sheet with every
            // phenomenon and its hours (20.2). The request code is the notification's own id,
            // 4001–4020: see [ShellDestination] for why it must differ from every other.
            ShellDestination.intent(context, MainActivity::class.java, ShellTab.ALERTS),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
}
