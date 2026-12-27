package com.callbackdev.chiaro.sync

import android.content.Context
import com.callbackdev.chiaro.data.ServiceLocator
import com.callbackdev.chiaro.domain.model.City
import com.callbackdev.chiaro.domain.model.notificationKey
import com.callbackdev.chiaro.domain.settings.NotificationSettings
import com.callbackdev.chiaro.domain.warnings.UsAlertEngine
import java.time.Duration
import java.time.Instant
import kotlinx.coroutines.flow.first

/**
 * The National Weather Service's leg of the periodic job (27 dic 2026): one look a place, for the
 * followed places in the United States, **inert** when there is none (and then what was read for the
 * ones there were leaves the disk). It rides on the job as the other two do: an hour's pace, no
 * wake-up of its own. That is late for a tornado, whose warning lives half an hour; the page, the
 * sheet and the guide say so, and send to the phone's own emergency alerts.
 *
 * A look that does not come keeps the reading in hand and its age, which the page states.
 */
class UsAlertsStep(private val context: Context) {

    /**
     * @param notifiers who posts, or null for a run that does not speak (a page's own ask)
     * @param pace how old a place's look may be before another
     */
    suspend fun run(
        active: City,
        followed: List<City>,
        settings: NotificationSettings,
        notifiers: SyncNotifiers?,
        force: Boolean = false,
        now: Instant = Instant.now(),
        pace: Duration = JobPace
    ) {
        val store = ServiceLocator.usAlertStore(context)
        val places = (listOf(active) + followed).filter(UsAlertEngine::covers).distinctBy { it.cacheKey }
        val held = store.readings.first()
        if (places.isEmpty()) {
            if (held.isNotEmpty()) store.clear()
            return
        }
        val source = ServiceLocator.usAlertSource(context)
        val readings = places.mapNotNull { city ->
            val had = held[city.cacheKey]
            val due = force || had == null || Duration.between(had.checkedAt, now).abs() >= pace
            val reading = (if (due) source.at(city.coordinates, now) else null) ?: had
            reading?.let { city.cacheKey to it }
        }.toMap()
        if (readings != held) store.set(readings)
        // A warning or a watch is a step of the widgets' sentence, and it can land on a run whose
        // weather came from the cache, with no commit to repaint them: the bulletin's own road.
        if (readings.mapValues { it.value.alerts } != held.mapValues { it.value.alerts }) {
            SyncDependencies.widgets?.repaintAll()
        }

        if (notifiers == null || !settings.officialWarnings || !UsAlertEngine.covers(active)) return
        val reading = readings[active.cacheKey] ?: return
        val live = UsAlertEngine.live(reading, now)
        val key = active.notificationKey
        val say = UsAlertEngine.toSay(live, settings.officialWarningsFrom, key, store.told.first())
        if (say.isNotEmpty()) {
            if (notifiers.notifyUsAlerts(active, say, now)) store.recordTold(say.map { UsAlertEngine.token(key, it) })
        } else if (live.none { it.level >= settings.officialWarningsFrom } && !reading.unread) {
            // Cancelled or over before its hour: nothing in the shade says it any more.
            notifiers.withdrawUsAlerts(active)
        }
    }

    companion object {
        /** The job's hour, less the minutes it is early by. */
        val JobPace: Duration = Duration.ofMinutes(50)
    }
}
