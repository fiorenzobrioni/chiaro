package com.callbackdev.chiaro.notifications

import android.app.Notification
import android.content.Context
import android.os.Bundle
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.callbackdev.chiaro.R
import com.callbackdev.chiaro.domain.model.City
import com.callbackdev.chiaro.domain.model.notificationKey
import com.callbackdev.chiaro.domain.warnings.UsAlert
import com.callbackdev.chiaro.domain.warnings.WarningLevel
import com.callbackdev.chiaro.ui.warnings.UsAlertText
import java.time.Instant
import java.time.ZoneId
import java.util.Locale

/**
 * The National Weather Service's alerts as a system notification (27 dic 2026), on the two channels
 * of the official warnings, because they are the ones of a place in the United States: a warning and
 * a watch on the first, an advisory on the quieter. One a place, under its own tag; it leaves the
 * shade at the end of its last alert, and while it is there it says what the service still does ([refresh]).
 */
object UsAlertNotifier {

    private const val NotificationId = 3000

    private const val TagPrefix = "us-alert:"

    /** The keys of the alerts a notification says, for [refresh]. */
    private const val ExtraCarried = "com.callbackdev.chiaro.notification.US_ALERTS_CARRIED"

    /** What it says and until when, in one number: the same is not written twice. */
    private const val ExtraSaid = "com.callbackdev.chiaro.notification.US_ALERTS_SAID"

    internal fun tagOf(city: City): String = TagPrefix + city.notificationKey

    /** False when it could not be posted: the caller then keeps its chance. */
    fun notify(context: Context, city: City, alerts: List<UsAlert>, now: Instant): Boolean =
        post(context, city, alerts, now, rewriteOf = null)

    /**
     * What is still in the shade, kept true by the shared job as the Aeronautica's levels are
     * ([AwarenessNotifier.refresh]): **only what it said**, less what the service withdrew or what is over, with
     * the hours of now, and without a sound. An alert it did not carry is news, and news is [notify]'s.
     * [places] are the ones followed, each with what holds there; null, a place not read, leaves its own as it is.
     */
    fun refresh(context: Context, places: List<Pair<City, List<UsAlert>?>>, now: Instant) {
        val shown = NotificationRewrite.shownTagged(context).filterKeys { it.startsWith(TagPrefix) }
        if (shown.isEmpty()) return
        val manager = NotificationManagerCompat.from(context)
        OfficialWarningNotifier.ensureChannels(context, manager)
        val byTag = places.associateBy { tagOf(it.first) }
        shown.forEach { (tag, posted) ->
            val (city, standing) = byTag[tag] ?: run {
                manager.cancel(tag, NotificationId)
                return@forEach
            }
            standing ?: return@forEach
            val carried = posted.extras.getStringArray(ExtraCarried)?.toSet().orEmpty()
            val left = standing.filter { it.key in carried && isOpen(manager, it) }
            if (left.isNotEmpty() && said(context, city, left, now) == posted.extras.getInt(ExtraSaid)) return@forEach
            if (left.isEmpty() || !post(context, city, left, now, rewriteOf = posted)) manager.cancel(tag, NotificationId)
        }
    }

    private fun isOpen(manager: NotificationManagerCompat, alert: UsAlert): Boolean =
        manager.getNotificationChannelCompat(OfficialWarningNotifier.channelFor(alert.level))?.importance !=
            NotificationManagerCompat.IMPORTANCE_NONE

    private fun post(context: Context, city: City, alerts: List<UsAlert>, now: Instant, rewriteOf: Notification?): Boolean {
        val first = alerts.firstOrNull() ?: return false
        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled()) return false
        OfficialWarningNotifier.ensureChannels(context, manager)
        if (!isOpen(manager, first)) return false
        val builder = NotificationCompat.Builder(context, OfficialWarningNotifier.channelFor(first.level))
            .setSmallIcon(R.drawable.ic_stat_chiaro)
            .setColor(NotificationViews.accent(context))
            .setContentTitle(title(context, city, alerts))
            .setContentText(line(context, city, alerts, now))
            .setStyle(NotificationCompat.BigTextStyle().bigText(expanded(context, city, alerts, now)))
            .setContentIntent(OfficialWarningNotifier.openApp(context, OfficialWarningNotifier.legacyId(city)))
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .addExtras(
                Bundle().apply {
                    putStringArray(ExtraCarried, alerts.map { it.key }.toTypedArray())
                    putInt(ExtraSaid, said(context, city, alerts, now))
                }
            )
        NotificationViews.quietAtNight(builder, urgent = first.level == WarningLevel.RED)
        NotificationViews.expireAt(builder, endOf(alerts), now)
        rewriteOf?.let { NotificationRewrite.quietly(builder, it) }
        return try {
            manager.notify(tagOf(city), NotificationId, builder.build())
            true
        } catch (_: SecurityException) {
            false // POST_NOTIFICATIONS revoked between the check and the post
        }
    }

    private fun endOf(alerts: List<UsAlert>): Instant = alerts.maxOf { it.ends ?: it.expires }

    private fun said(context: Context, city: City, alerts: List<UsAlert>, now: Instant): Int =
        listOf(title(context, city, alerts), line(context, city, alerts, now), expanded(context, city, alerts, now), endOf(alerts))
            .hashCode()

    private fun title(context: Context, city: City, alerts: List<UsAlert>): String =
        context.getString(R.string.notif_warning_title, UsAlertText.sentence(context, alerts), city.name)

    /** «Until 19:00 · National Weather Service», with the first alert's name where the title says others with other hours. */
    private fun line(context: Context, city: City, alerts: List<UsAlert>, now: Instant): String = context.getString(
        R.string.warning_banner_detail,
        UsAlertText.leadWhen(context, alerts, now, zoneOf(city), OfficialWarningNotifier.clockFormat(context), Locale.getDefault()),
        context.getString(R.string.us_alert_issuer)
    )

    /**
     * Each alert with its hours, the source, and what the service says to do about the first: last,
     * because it is the one paragraph the shade may cut, and the sheet a tap away has it whole.
     */
    internal fun expanded(context: Context, city: City, alerts: List<UsAlert>, now: Instant): String = (
        alerts.map { "${UsAlertText.name(context, it)}, ${whenever(context, city, it, now)}" } +
            (alerts.first().office ?: context.getString(R.string.us_alert_issuer)) +
            listOfNotNull(alerts.first().instruction?.let { "\n" + UsAlertText.unwrapped(it) })
        ).joinToString("\n")

    private fun whenever(context: Context, city: City, alert: UsAlert, now: Instant): String =
        UsAlertText.whenPhrase(context, alert, now, zoneOf(city), OfficialWarningNotifier.clockFormat(context), Locale.getDefault())

    private fun zoneOf(city: City): ZoneId =
        city.timezone?.let { runCatching { ZoneId.of(it) }.getOrNull() } ?: ZoneId.systemDefault()
}
