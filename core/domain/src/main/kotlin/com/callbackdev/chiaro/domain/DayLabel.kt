package com.callbackdev.chiaro.domain

import com.callbackdev.chiaro.domain.model.CloudLayers

/**
 * What a day IS, the one code its row wears (`docs/STATES.md` §6): the rules the mapper
 * applies to the provider's day, and since 23 nov 2026 the ones Today applies to the rest of
 * today ([RestOfDay]). One implementation, so the two rows of one week cannot be read by two
 * arithmetics.
 *
 * Three steps, in this order:
 *
 * 1. **A hazard claims the day** ([AlertEngine.severeBucket], the banner's own test): freezing
 *    anything, the heavy grades, every thunderstorm, whatever else falls. An hour whose hazard
 *    code fails the chance test is dropped entirely, millimetres included: the app has
 *    decided not to believe it. **Freezing rain needs [ICE_HOURS] of them** (committente, 26 dic
 *    2026): one hour of it at midnight wore the icon of a Sunday of fog and cloud.
 * 2. **Rain that is really there labels the day**: the other wet hours must bring [WET_DAY_MM]
 *    or run for [WET_DAY_HOURS]. The phase that brought more water (hours, without amounts)
 *    names the day; the heaviest intensity inside it picks the word.
 * 3. **Otherwise the sky, and the daylight's**: the most frequent sky of the daylight hours,
 *    ties to the LIGHTER ([WmoCode.severity]; fog keeps its tie), then to the lower number. A
 *    wet hour that did not earn the day votes with the sky its own cloud makes.
 *
 * The reasons and the measurements behind each step are in STATES §6 and in the mapper's
 * `dailyCode`, where these rules were born (Fase 26, 24 set and 17 nov 2026).
 */
object DayLabel {

    /** Precipitation that labels a day: this much over it... */
    const val WET_DAY_MM = 1.0

    /** ...or this many of its hours. */
    const val WET_DAY_HOURS = 3

    /**
     * The hours of freezing rain that claim a day (26 dic 2026). Against the airports of a winter
     * (`analyze_against_metar.py --hazard-hours`), a day with one hour of it saw some 1 time in 7,
     * a day with two or more 7 in 8: few days, and one way. Of ice alone: one hour of heavy rain
     * or heavy snow was a day of rain or snow 14 times in 14, and a storm's day is as good with one
     * hour as with more in the summer (68% against 77%). The hour keeps its icon, its word in the
     * day's sentence, the hero's sentence and the notification. On the last hour of today, the one
     * hour left is enough: it is all the day there is.
     */
    const val ICE_HOURS = 2

    /**
     * One hour of the day as the label reads it: its [code] (the app's state, null where the
     * provider gave it nothing to read a state from, and it does not vote), what falls in it,
     * its chance, whether it is daylight, and the cloud its sky is read from when its code is
     * not a sky.
     */
    data class Hour(
        val code: Int?,
        val precipitationMm: Double?,
        val chancePct: Int?,
        val daylight: Boolean,
        val cloudCoverPct: Int?,
        val layers: CloudLayers?
    )

    /**
     * The day's code from its [hours], or [fallback] when none has anything to read. Each hour
     * speaks with what it says of its day ([WmoCode.ofDay], 6 dic 2026): a possible shower is a
     * shower of the day, and labels it as one.
     */
    fun of(hours: List<Hour>, fallback: Int?): Int? {
        val stated = hours.filter { it.code != null }
            .map { hour -> WmoCode.of(hour.code!!)?.ofDay?.let { hour.copy(code = it.code) } ?: hour }
        if (stated.isEmpty()) return fallback

        fun bucket(hour: Hour) = AlertEngine.severeBucket(hour.code!!, hour.chancePct)
        val ice = stated.count { bucket(it) == AlertEngine.SevereBucket.ICE } >= minOf(ICE_HOURS, stated.size)
        val hazards = stated.filter { hour ->
            bucket(hour).let { it != null && (ice || it != AlertEngine.SevereBucket.ICE) }
        }
        if (hazards.isNotEmpty()) return heaviest(hazards.map { it.code!! })

        // Hazard codes that failed the test are not wet hours of a lesser kind.
        val wet = stated.filter { WmoCode.of(it.code!!)?.let { w -> w.isPrecipitation && w.hazard == null } == true }
        fun mm(of: List<Hour>) = of.sumOf { it.precipitationMm ?: 0.0 }
        val wetMm = mm(wet)
        if (wet.size >= WET_DAY_HOURS || wetMm >= WET_DAY_MM) {
            // An hour with no amount (a cache entry from before they were asked for) cannot
            // weigh by millimetres: the phases then weigh by their hours.
            val weight: (List<Hour>) -> Double = if (wetMm > 0.0) ::mm else { phaseHours -> phaseHours.size.toDouble() }
            val dominant = wet.groupBy { WmoCode.of(it.code!!)!!.phase }.values
                .maxWithOrNull(compareBy(weight).thenBy { phaseHours -> phaseHours.maxOf { severity(it.code!!) } })!!
            return heaviest(dominant.map { it.code!! })
        }

        // A tie goes to the lighter sky since 23 nov 2026 (the heavier from 17 nov, the number
        // before): measured against the satellite on the days that tie (`analyze_against_metar.py
        // --sky-ties`, «giorno»), the satellite sees the lighter one's look in 73.6% of their
        // hours against 58.0% (summer 2026, 141 days) and 72.6% against 57.1% (October, 74), and
        // the open day's sentence, whose parts tie the same way, takes this word when its sky is
        // one stretch. Fog keeps its tie: it was not measured, and it is a warning before a sky.
        // Then the lower number, so the answer never depends on order.
        val daylight = stated.filter { it.daylight }.ifEmpty { stated }
        return daylight.mapNotNull(::skyOf)
            .groupingBy { it }.eachCount()
            .maxWithOrNull(
                compareBy(
                    { it.value },
                    { WmoCode.isFog(it.key) },
                    { -(WmoCode.of(it.key)?.severity ?: -1) },
                    { -it.key }
                )
            )?.key
            ?: fallback
    }

    /** The heaviest of [codes] by [WmoCode.severity]; among equally heavy codes, the one more
     * hours carry, then the higher number, so the answer never depends on order. */
    private fun heaviest(codes: List<Int>): Int {
        val top = codes.maxOf(::severity)
        return codes.filter { severity(it) == top }
            .groupingBy { it }.eachCount()
            .maxWithOrNull(compareBy({ it.value }, { it.key }))!!.key
    }

    /** Only ever called on codes the table knows: hazards and wet hours are filtered through it. */
    private fun severity(code: Int): Int = WmoCode.of(code)!!.severity

    /** The sky an hour shows: its own code when that is a sky or a fog, else the one its cloud
     * makes by the light its layers take (rule 6); none without a cloud cover. */
    private fun skyOf(hour: Hour): Int? {
        val code = hour.code!!
        return if (WmoCode.of(code)?.phase == WmoCode.Phase.NONE) code
        else hour.cloudCoverPct?.let { WeatherStateEngine.skyOf(it, hour.layers) }
    }
}
