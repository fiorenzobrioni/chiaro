package com.callbackdev.chiaro.notifications

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.callbackdev.chiaro.MainActivity
import com.callbackdev.chiaro.ui.shell.ShellDestination
import com.callbackdev.chiaro.ui.shell.ShellTab
import com.callbackdev.chiaro.R
import com.callbackdev.chiaro.domain.model.City
import com.callbackdev.chiaro.domain.model.GpsCityId
import com.callbackdev.chiaro.domain.model.notificationKey
import com.callbackdev.chiaro.domain.warnings.PlaceWarnings
import com.callbackdev.chiaro.domain.warnings.WarningHazard
import com.callbackdev.chiaro.domain.warnings.WarningLevel
import com.callbackdev.chiaro.domain.warnings.WarningNotification
import com.callbackdev.chiaro.ui.warnings.WarningText
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/**
 * An official warning as a system notification (Fase 11). The title is the level and
 * the place («Allerta arancione · Milano»); the collapsed body is one sentence — the
 * hazards, the day, the bulletin's hour; expanded, the same sentence leads and the
 * facts follow one per line, each present only if it has its data: the levels per
 * day, the zone, what the level means in the Dipartimento's words, the bulletin's
 * note when it concerns this zone, and the source last. Zone codes and bulletin ids
 * never appear (`OfficialWarningNotifierTest` checks).
 *
 * Under the picture (21 ott 2026) the body carries only what the grid does not draw:
 * the zone, the meaning and the source, which is the licence's attribution and is never
 * left out. The day lines ARE the grid, and the note is a paragraph — in Italian it alone
 * took the five lines the body has, and the source after it never showed; it stays in the
 * long text and in the Alerts sheet, where it has room.
 *
 * Two channels, because Android lets the reader silence the yellow from the system
 * without losing the orange, and the «Avvisami da» row in Avvisi does the same from
 * inside: two honest roads to one choice. One notification per place, filed under the
 * place's own tag ([tagOf]): a new bulletin replaces the old notification instead of
 * stacking, and never another place's.
 *
 * **It stays true while it stays in the shade** (7 dic 2026, the committente): posted at
 * 16:00 with «Domani: arancione», it said the same the morning of the orange. The system
 * takes it away at the midnight closing its last graded day, and the shared job writes it
 * again for the new day, silently and under its first time, from the bulletin in hand
 * ([refresh], [NotificationRewrite]).
 */
object OfficialWarningNotifier {

    const val CHANNEL_HIGH = "warning_high"
    const val CHANNEL_YELLOW = "warning_yellow"

    /**
     * Posts the warning; false when notifications are off or the channel is muted —
     * the caller must then NOT burn the fingerprint. [today] is the issuer's day and [zone]
     * its clock: the notification leaves the shade at the midnight closing its last graded
     * day (7 dic 2026).
     */
    fun notify(
        context: Context,
        notification: WarningNotification,
        city: City,
        today: LocalDate,
        zone: ZoneId,
        now: Instant = Instant.now()
    ): Boolean = post(context, notification.warnings, city, today, zone, now, rewriteOf = null)

    /**
     * Writes again for [today], without a sound, each place's notification still in the shade
     * from an earlier day (7 dic 2026), from what the bulletin in hand still says of the place
     * ([places], from `OfficialWarningEngine.standing`); takes it away where nothing is left.
     * One the reader dismissed is not in the shade, and is never brought back.
     */
    fun refresh(
        context: Context,
        places: List<Pair<City, PlaceWarnings?>>,
        today: LocalDate,
        zone: ZoneId,
        now: Instant = Instant.now()
    ) {
        val tagged = NotificationRewrite.shownTagged(context)
        val untagged = NotificationRewrite.shown(context)
        if (tagged.isEmpty() && untagged.isEmpty()) return
        val manager = NotificationManagerCompat.from(context)
        places.forEach { (city, warnings) ->
            val tag = tagOf(city)
            // One posted under the id alone, by a build before 8 dic 2026: this place's only
            // where no other place passed here has the same id, and then moved under its tag.
            val legacy = legacyId(city)
                .takeIf { id -> places.count { legacyId(it.first) == id } == 1 }
                ?.let(untagged::get)
            val current = tagged[tag]
            // A new one for the place already went under its tag: the old is superseded.
            if (current != null && legacy != null) manager.cancel(legacyId(city))
            val posted = current ?: legacy ?: return@forEach
            if (!NotificationRewrite.outdated(posted, today, now)) return@forEach
            // The reader's channels (8 dic 2026, the review): the place's highest level on a
            // channel they muted, and a lower one on a channel they kept. The grid cannot be
            // drawn without the level they muted, and taking the notification away would take
            // the one they kept: it stays as it is, until its own midnight.
            if (warnings != null && mutedAbove(context, manager, warnings)) return@forEach
            val written = warnings != null &&
                post(context, warnings, city, today, zone, now, rewriteOf = posted)
            if (posted === legacy) manager.cancel(legacyId(city))
            else if (!written) manager.cancel(tag, NotificationId)
        }
        // A place no longer followed (8 dic 2026): nothing reads it any more, and nothing can
        // keep its notification true. It goes when it is due, like one with nothing left.
        val followed = places.map { tagOf(it.first) }.toSet()
        tagged.filter { (tag, posted) ->
            tag.startsWith(TagPrefix) && tag !in followed && NotificationRewrite.outdated(posted, today, now)
        }.keys.forEach { manager.cancel(it, NotificationId) }
    }

    /** Whether [warnings]' highest level is on a muted channel while a lower one of it is not. */
    private fun mutedAbove(context: Context, manager: NotificationManagerCompat, warnings: PlaceWarnings): Boolean {
        ensureChannels(context, manager)
        fun open(level: WarningLevel) =
            manager.getNotificationChannelCompat(channelFor(level))?.importance != NotificationManagerCompat.IMPORTANCE_NONE
        if (warnings.maxLevel == WarningLevel.NONE || open(warnings.maxLevel)) return false
        return warnings.days.flatMap { it.levels.values }.any { it != WarningLevel.NONE && open(it) }
    }

    /**
     * The notification of [warnings], new ([rewriteOf] null) or written again over the one
     * in the shade, marked with the day it was written for ([NotificationRewrite]).
     */
    private fun post(
        context: Context,
        warnings: PlaceWarnings,
        city: City,
        today: LocalDate,
        zone: ZoneId,
        now: Instant,
        rewriteOf: Notification?
    ): Boolean {
        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled()) return false
        val level = warnings.maxLevel
        if (level == WarningLevel.NONE) return false
        val channel = channelFor(level)
        ensureChannels(context, manager)
        if (manager.getNotificationChannelCompat(channel)?.importance ==
            NotificationManagerCompat.IMPORTANCE_NONE
        ) {
            return false
        }

        val headline = collapsed(context, warnings, today)
        val title = context.getString(
            R.string.notif_warning_title,
            context.getString(WarningText.phraseRes(level)),
            city.name
        )
        val details = facts(context, warnings, today, pictured = false)
        val builder = NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_stat_chiaro)
            .setColor(NotificationViews.accent(context))
            .setContentTitle(title)
            .setContentText(headline)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(headline + "\n\n" + details.joinToString("\n"))
            )
            .setContentIntent(openApp(context, legacyId(city)))
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
        NotificationViews.quietAtNight(builder, urgent = level == WarningLevel.RED)
        NotificationRewrite.mark(builder, today)
        NotificationViews.expireAt(builder, warnings.endsAt(zone), now)
        rewriteOf?.let { NotificationRewrite.quietly(builder, it) }
        // The Dipartimento's own grid (23 set 2026): hazards by day, each cell its level's
        // word on its level's colour. The lines of levels per day are what it replaces in
        // the pictured body, which keeps zone, meaning and source (see the class comment).
        runCatching {
            NotificationCharts.themed(context) { inks ->
                NotificationCharts.levels(context, warnings, today, inks)
            }
        }.getOrNull()?.let { grid ->
            NotificationViews.expandWithChart(
                context, builder, title, headline,
                facts(context, warnings, today, pictured = true).map { listOf(it) },
                grid,
                context.getString(R.string.notif_chart_levels_desc)
            )
        }
        val built = builder.build()
        return try {
            manager.notify(tagOf(city), NotificationId, built)
            true
        } catch (e: SecurityException) {
            false // POST_NOTIFICATIONS revoked between the check and the post
        }
    }

    /**
     * «Temporali, oggi fino a mezzanotte · bollettino delle 15:19»: the hazards at the
     * highest level, on the day(s) that carry it, and when the bulletin was issued.
     */
    internal fun collapsed(context: Context, warnings: PlaceWarnings, today: LocalDate): String {
        val level = warnings.maxLevel
        val peakDays = warnings.peakDays
        val hazards = WarningHazard.displayOrder.filter { hazard ->
            peakDays.any { it.levels[hazard] == level }
        }
        val hazardWords = WarningText.hazards(context, hazards, capitalize = true)
        val dayPhrase = WarningText.days(context, peakDays.map { it.date }, today)
        return context.getString(
            R.string.notif_warning_collapsed,
            hazardWords,
            dayPhrase,
            context.getString(R.string.notif_warning_bulletin_at, issued(context, warnings, today))
        )
    }

    /** The facts under the headline, worth-first, each only if it has its data. */
    internal fun expanded(context: Context, warnings: PlaceWarnings, today: LocalDate): List<String> =
        facts(context, warnings, today, pictured = false)

    /**
     * The facts, for the long text ([pictured] false: every one) or for the space under the
     * grid ([pictured] true: no day lines, which the grid draws, and no note, which has no
     * room there — the class comment says why).
     */
    internal fun facts(context: Context, warnings: PlaceWarnings, today: LocalDate, pictured: Boolean): List<String> =
        buildList {
            if (!pictured) warnings.days.forEach { day ->
                val ranked = day.ranked
                if (ranked.isEmpty()) return@forEach
                val levels = ranked.joinToString(" · ") { (hazard, level) ->
                    context.getString(WarningText.shortHazardRes(hazard)) + " " + context.getString(WarningText.levelWordRes(level))
                }
                add(
                    when (day.date) {
                        today -> context.getString(R.string.notif_warning_day_today, levels)
                        today.plusDays(1) -> context.getString(R.string.notif_warning_day_tomorrow, levels)
                        else -> context.getString(
                            R.string.notif_warning_day_other,
                            day.date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)),
                            levels
                        )
                    }
                )
            }
            // The zone's own line, and only when the zone HAS a name: for the thirteen
            // the Region never named there is nothing to print here that is not a code,
            // and a line without its data is not drawn (this notifier's own rule).
            warnings.zone.takeIf { it.named }?.let {
                add(context.getString(R.string.notif_warning_zone, it.name))
            }
            add(context.getString(R.string.notif_warning_meaning, context.getString(WarningText.meaningRes(warnings.maxLevel))))
            if (!pictured) warnings.note?.let { add(context.getString(R.string.notif_warning_note, it)) }
            add(context.getString(R.string.notif_warning_source, issued(context, warnings, today)))
        }

    /** «delle 15:07», «di ieri alle 15:07» — the same phrase every surface says it with
     * (`WarningText.issued`). A notification usually carries the bulletin that has just
     * arrived, so it is normally today's; it is the same helper because a notification
     * read the morning after is the case the hour alone got wrong. */
    private fun issued(context: Context, warnings: PlaceWarnings, today: LocalDate): String =
        WarningText.issued(context, warnings.issuedAt, today, clockFormat(context))

    internal fun channelFor(level: WarningLevel): String =
        if (level >= WarningLevel.ORANGE) CHANNEL_HIGH else CHANNEL_YELLOW

    /**
     * The tag a place's notification is filed under, with [NotificationId] (8 dic 2026, the
     * review): the tag says whose, so a new bulletin for the place replaces its notification
     * and never another place's. Until then the id alone said it, `3000 + id % 1000` and
     * `3000` for the position ([legacyId]): two places with the same remainder, or one whose
     * id ends in 000 and the position, wrote over each other, and the rewrite of 7 dic took
     * one place's notification away, or wrote it with the other's levels.
     */
    internal fun tagOf(city: City): String = TagPrefix + city.notificationKey

    private const val TagPrefix = "warning:"

    /** The id every place's notification shares under its own tag ([tagOf]). */
    internal const val NotificationId = 3000

    /**
     * The id a place's notification had before [tagOf], read by [refresh] to move one still in
     * the shade under its tag; and the request code of the tap, where a shared one would be
     * harmless anyway (every tap opens Alerts).
     */
    internal fun legacyId(city: City): Int =
        if (city.id == GpsCityId) 3000 else 3000 + (city.id % 1000).toInt()

    internal fun ensureChannels(context: Context, manager: NotificationManagerCompat) {
        manager.createNotificationChannel(
            NotificationChannelCompat.Builder(CHANNEL_HIGH, NotificationManagerCompat.IMPORTANCE_HIGH)
                .setName(context.getString(R.string.notif_channel_warning_high))
                .build()
        )
        manager.createNotificationChannel(
            NotificationChannelCompat.Builder(CHANNEL_YELLOW, NotificationManagerCompat.IMPORTANCE_DEFAULT)
                .setName(context.getString(R.string.notif_channel_warning_yellow))
                .build()
        )
    }

    internal fun clockFormat(context: Context): DateTimeFormatter =
        DateTimeFormatter.ofPattern(
            if (android.text.format.DateFormat.is24HourFormat(context)) "HH:mm" else "h:mm a"
        )

    internal fun openApp(context: Context, requestCode: Int): PendingIntent =
        PendingIntent.getActivity(
            context,
            requestCode,
            // Avvisi (21 set 2026), which is the screen this is about: it leads with
            // the place's warning card and opens the sheet with the arithmetic — the
            // grid of hazards by day, what the level means, the attribution. Oggi
            // carries the banner too, but only from yellow up and only while the
            // bulletin is live, and it says nothing at all about a zone that is green
            // (DESIGN §8.13): Avvisi is where somebody came to ask.
            //
            // The request code is load-bearing now that the destination rides in the
            // extras: see [ShellDestination]. These are the warning ids, 3000-3999.
            ShellDestination.intent(context, MainActivity::class.java, ShellTab.ALERTS),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
}
