package com.callbackdev.chiaro.data.warnings

import com.callbackdev.chiaro.domain.model.City
import com.callbackdev.chiaro.domain.warnings.AwarenessAnswer
import com.callbackdev.chiaro.domain.warnings.AwarenessAreas
import com.callbackdev.chiaro.domain.warnings.AwarenessEngine
import com.callbackdev.chiaro.domain.warnings.AwarenessFeed
import com.callbackdev.chiaro.domain.warnings.PlaceAwareness
import com.callbackdev.chiaro.domain.warnings.WarningZoneIndex
import java.time.Instant
import kotlinx.coroutines.flow.Flow

/**
 * What a SCREEN may say of the Aeronautica Militare's awareness levels for one place (Fase
 * 20): the reader side of the document [AwarenessSource] writes through the job's step, as
 * [OfficialWarningReader] is of the bulletin.
 *
 * A place's region is the region of its warning zone: the index has already put every
 * Italian place in one, with the municipality settling the borders, and a second geometry
 * for twenty regions would be a second answer to «where is this place».
 */
class AwarenessReader(
    private val store: OfficialWarningStore,
    private val index: () -> WarningZoneIndex
) {

    /** The reading in hand, re-emitted whenever the job replaces it. */
    val feed: Flow<AwarenessFeed?> = store.awareness

    /** When a look last reached the feed, new reading or same stamp: the age Alerts states. */
    val checked: Flow<Instant?> = store.awarenessChecked

    /** The region [city] is in, or null outside Italy. Blocking on first call: loads the index. */
    fun regionOf(city: City): String? = index().locate(city.coordinates, city.admin3)?.region

    /** MeteoAlarm's area for [city], or null outside Italy: what a fetch asks for. */
    fun areaOf(city: City): String? = regionOf(city)?.let(AwarenessAreas::codeOf)

    /** What [feed] says of a place in [region] at [now]; null when there is nothing to draw. */
    fun state(region: String?, feed: AwarenessFeed?, now: Instant): PlaceAwareness? =
        region?.let { AwarenessEngine.forPlace(feed, it, now) }

    /** The same reading with its absences said, for Alerts (20.2). */
    fun answer(region: String?, feed: AwarenessFeed?, checked: Instant?, now: Instant): AwarenessAnswer =
        AwarenessEngine.answer(feed, region, checked, now)
}
