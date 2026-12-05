package com.callbackdev.chiaro.notifications

import android.content.Context
import androidx.core.app.NotificationManagerCompat
import com.callbackdev.chiaro.domain.Alert
import com.callbackdev.chiaro.domain.model.City
import com.callbackdev.chiaro.domain.model.WeatherReport
import com.callbackdev.chiaro.domain.rules.RuleTrigger
import com.callbackdev.chiaro.domain.settings.UnitSettings
import com.callbackdev.chiaro.domain.warnings.AwarenessNotification
import com.callbackdev.chiaro.domain.warnings.PlaceAwareness
import com.callbackdev.chiaro.domain.warnings.PlaceWarnings
import com.callbackdev.chiaro.domain.warnings.WarningNotification
import com.callbackdev.chiaro.sync.SyncNotifiers
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * The app's answer to [SyncNotifiers] (Fase 6): the worker in `:core:sync` decides
 * when something is worth saying, these three objects decide how Chiaro says it.
 * Installed by `ChiaroApplication`, exactly as `ServiceLocator.install` hands the
 * data layer its User-Agent.
 */
class ChiaroNotifiers(private val context: Context) : SyncNotifiers {

    override fun notificationsEnabled(): Boolean =
        NotificationManagerCompat.from(context).areNotificationsEnabled()

    override fun notifyAlert(
        alert: Alert,
        report: WeatherReport,
        units: UnitSettings,
        warnings: PlaceWarnings?,
        awareness: PlaceAwareness?
    ): Boolean = AlertNotifier.notify(context, alert, report, units, warnings, awareness)

    override fun notifyRule(
        trigger: RuleTrigger,
        cityLabel: String,
        report: WeatherReport,
        now: LocalDateTime,
        units: UnitSettings
    ): Boolean = RuleNotifier.notify(context, trigger, cityLabel, report, now, units)

    override suspend fun rearmSkyReminders() {
        runCatching { SkyAlarmScheduler.reschedule(context) }
    }

    override fun notifyOfficialWarning(
        notification: WarningNotification,
        city: City,
        today: LocalDate
    ): Boolean = OfficialWarningNotifier.notify(context, notification, city, today)

    override fun notifyAwareness(notification: AwarenessNotification, now: Instant): Boolean =
        AwarenessNotifier.notify(context, notification, now)
}
