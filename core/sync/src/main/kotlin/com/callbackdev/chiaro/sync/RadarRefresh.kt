package com.callbackdev.chiaro.sync

import android.content.Context
import com.callbackdev.chiaro.data.ServiceLocator
import com.callbackdev.chiaro.domain.RadarLook
import com.callbackdev.chiaro.domain.RadarNow
import com.callbackdev.chiaro.domain.model.City
import java.time.Instant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * The one road to the radar (27 dic 2026, the committente: «nell'ultima versione quando dava pioggia nel
 * widget non lo diceva. Deve esserci coerenza»). Whoever looks, the page or the job, the cards are painted
 * again as soon as the radar's word on the place is another: it rains and how hard, it does not, nothing to say.
 */
object RadarRefresh {

    private val painting = CoroutineScope(Dispatchers.Default + SupervisorJob())

    /**
     * The page's look at [city], with the image around it, the [whole] of it where the page wants it; [insist] is a reader's own tap. The
     * cards follow on their own, and the caller does not wait for them.
     */
    suspend fun look(
        context: Context, city: City, now: Instant = Instant.now(), whole: Boolean = false, insist: Boolean = false
    ): RadarLook? {
        val source = ServiceLocator.radarSource(context)
        val before = RadarNow.word(source.last(city), now)
        val look = source.at(city, now, withArea = true, whole = whole, insist = insist)
        val widgets = SyncDependencies.widgets
        if (RadarNow.word(look, now) != before && widgets != null) {
            painting.launch { if (widgets.hasWidgets()) widgets.repaintAll() }
        }
        return look
    }

    /** The job's: every place a card is on, read with the forecast, when there is a card at all. */
    internal suspend fun forCards(context: Context, active: City?, now: Instant = Instant.now()) {
        val widgets = SyncDependencies.widgets?.takeIf { it.hasWidgets() } ?: return
        val places = (listOfNotNull(active) + widgets.pinnedCities()).filter(RadarNow::covers).distinctBy { it.cacheKey }
        val source = ServiceLocator.radarSource(context)
        val changed = places.map { city ->
            val before = RadarNow.word(source.last(city), now)
            RadarNow.word(source.at(city, now), now) != before
        }
        if (changed.any { it }) widgets.repaintAll()
    }
}
