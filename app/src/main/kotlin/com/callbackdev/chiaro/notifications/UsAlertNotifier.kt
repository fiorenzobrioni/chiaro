package com.callbackdev.chiaro.notifications

import android.content.Context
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
 * shade at the end of its last alert, or when the service has nothing in force any more.
 */
object UsAlertNotifier {

    private const val NotificationId = 3000

    internal fun tagOf(city: City): String = "us-alert:" + city.notificationKey

    /** False when it could not be posted: the caller then keeps its chance. */
    fun notify(context: Context, city: City, alerts: List<UsAlert>, now: Instant): Boolean {
        val first = alerts.firstOrNull() ?: return false
        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled()) return false
        OfficialWarningNotifier.ensureChannels(context, manager)
        val channel = OfficialWarningNotifier.channelFor(first.level)
        if (manager.getNotificationChannelCompat(channel)?.importance == NotificationManagerCompat.IMPORTANCE_NONE) return false
        val collapsed = line(context, city, first, now)
        val builder = NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_stat_chiaro)
            .setColor(NotificationViews.accent(context))
            .setContentTitle(context.getString(R.string.notif_warning_title, UsAlertText.sentence(context, alerts), city.name))
            .setContentText(collapsed)
            .setStyle(NotificationCompat.BigTextStyle().bigText(expanded(context, city, alerts, now)))
            .setContentIntent(OfficialWarningNotifier.openApp(context, OfficialWarningNotifier.legacyId(city)))
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
        NotificationViews.quietAtNight(builder, urgent = first.level == WarningLevel.RED)
        NotificationViews.expireAt(builder, alerts.maxOf { it.ends ?: it.expires }, now)
        return try {
            manager.notify(tagOf(city), NotificationId, builder.build())
            true
        } catch (_: SecurityException) {
            false // POST_NOTIFICATIONS revoked between the check and the post
        }
    }

    fun withdraw(context: Context, city: City) =
        NotificationManagerCompat.from(context).cancel(tagOf(city), NotificationId)

    /** «Until 19:00 · National Weather Service». */
    private fun line(context: Context, city: City, alert: UsAlert, now: Instant): String =
        context.getString(R.string.warning_banner_detail, whenever(context, city, alert, now), context.getString(R.string.us_alert_issuer))

    /**
     * Each alert with its hours, the source, and what the service says to do about the first: last,
     * because it is the one paragraph the shade may cut, and the sheet a tap away has it whole.
     */
    internal fun expanded(context: Context, city: City, alerts: List<UsAlert>, now: Instant): String = (
        alerts.map { "${UsAlertText.name(context, it)}, ${whenever(context, city, it, now).replaceFirstChar(Char::lowercase)}" } +
            (alerts.first().office ?: context.getString(R.string.us_alert_issuer)) +
            listOfNotNull(alerts.first().instruction?.let { "\n" + UsAlertText.unwrapped(it) })
        ).joinToString("\n")

    private fun whenever(context: Context, city: City, alert: UsAlert, now: Instant): String {
        val zone = city.timezone?.let { runCatching { ZoneId.of(it) }.getOrNull() } ?: ZoneId.systemDefault()
        val locale = Locale.getDefault()
        return UsAlertText.whenPhrase(context, alert, now, zone, OfficialWarningNotifier.clockFormat(context), locale)
            .replaceFirstChar { it.titlecase(locale) }
    }
}
