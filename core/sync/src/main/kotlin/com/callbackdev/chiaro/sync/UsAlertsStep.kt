package com.callbackdev.chiaro.sync

import android.content.Context
import com.callbackdev.chiaro.data.ServiceLocator
import com.callbackdev.chiaro.domain.model.City
import com.callbackdev.chiaro.domain.model.notificationKey
import com.callbackdev.chiaro.domain.settings.NotificationSettings
import com.callbackdev.chiaro.domain.warnings.UsAlertEngine
import com.callbackdev.chiaro.domain.warnings.UsAlertReading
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
        // One a page: the position on a saved place is two notifications, and one look.
        val pages = (listOf(active) + followed).filter(UsAlertEngine::covers).distinctBy { it.notificationKey }
        val places = pages.distinctBy { it.cacheKey }
        val held = store.readings.first()
        if (places.isEmpty()) {
            if (held.isNotEmpty()) store.clear()
            // None left to keep one in the shade true.
            if (settings.officialWarnings) notifiers?.refreshUsAlerts(emptyList(), now)
            return
        }
        val source = ServiceLocator.usAlertSource(context)
        val readings = places.mapNotNull { city ->
            val had = held[city.cacheKey]
            val due = force || had == null || Duration.between(had.checkedAt, now).abs() >= pace
            val reading = (if (due) source.at(city.coordinates, now, had?.alerts.orEmpty()) else null) ?: had
            reading?.let { city.cacheKey to it }
        }.toMap()
        if (readings != held) store.set(readings)
        // A warning or a watch is a step of the widgets' sentence, and it can land on a run whose
        // weather came from the cache, with no commit to repaint them: the bulletin's own road.
        if (readings.mapValues { it.value.alerts } != held.mapValues { it.value.alerts }) {
            SyncDependencies.widgets?.repaintAll()
        }

        if (notifiers == null || !settings.officialWarnings) return
        val told = announce(active, readings[active.cacheKey], settings, notifiers, now)
        // After the news: what is in the shade for any place followed, the active one or not, is
        // written again as the service now says it, or taken away.
        notifiers.refreshUsAlerts(
            pages.map { city ->
                val reading = readings[city.cacheKey]
                // Just told, never read or not read whole: what is there stays.
                val standing = if (reading == null || reading.unread || (told && city == active)) null
                else UsAlertEngine.live(reading, now).filter { it.level >= settings.officialWarningsFrom }
                city to standing
            },
            now
        )
    }

    /** Says what is new at [active]; whether it posted. */
    private suspend fun announce(
        active: City, reading: UsAlertReading?, settings: NotificationSettings, notifiers: SyncNotifiers, now: Instant
    ): Boolean {
        reading ?: return false
        val store = ServiceLocator.usAlertStore(context)
        val key = active.notificationKey
        val say = UsAlertEngine.toSay(UsAlertEngine.live(reading, now), settings.officialWarningsFrom, key, store.told.first())
        if (say.isEmpty() || !notifiers.notifyUsAlerts(active, say, now)) return false
        store.recordTold(say.map { UsAlertEngine.token(key, it) })
        return true
    }

    companion object {
        /** The job's hour, less the minutes it is early by. */
        val JobPace: Duration = Duration.ofMinutes(50)
    }
}
