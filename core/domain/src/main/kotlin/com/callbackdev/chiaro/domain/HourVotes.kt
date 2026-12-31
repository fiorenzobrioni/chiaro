package com.callbackdev.chiaro.domain

/**
 * Whether it rains in an hour, asked of every model that answers for it (31 dic 2026, `docs/STATES.md` §3, rule 3b, and §11, «Every hour
 * by the votes»): the place's own (`best_match`) and the witnesses, a tenth of a millimetre being a vote. **More than half make a rain**, and
 * with fewer than [FEWEST] there is no majority to speak of: the own model decides alone, as it does outside Italy, where the witnesses'
 * rain is not asked.
 *
 * Few good models together are closer than the best of them, and no single one is to be believed alone: ECMWF's has too much light rain,
 * by its own account, and ICON-D2 missed the drizzle of Cavenago that the other four had. In December 2026, the first month of every
 * model as it is now, on 24 Italian airports, the hours said rainy with nothing falling went from 403 to 301 and the rains seen from
 * 699 to 742 of 1 308.
 *
 * Amounts are never averaged: [amountOf] is one model's.
 */
object HourVotes {

    const val FEWEST = 3

    /**
     * How far ahead of the report the hours are voted on. The gain is in the runs' first hours: on what the models said a day before it
     * is gone (CSI 0.395 → 0.388), and in the south and the islands it is a loss (0.289 → 0.246). The hours after are [farAgreed]'s.
     */
    const val REACH_HOURS = 24L

    /** How far the two of three reach (31 dic 2026): the runs of ICON-2I last 72 hours, and past them the own model is alone. */
    const val FAR_REACH_HOURS = 72L

    data class Votes(val wet: Int, val of: Int) {
        val half: Boolean get() = 2 * wet >= of

        /** Whether more than half have rain; null where too few answered to say. */
        val majority: Boolean? get() = if (of < FEWEST) null else 2 * wet > of
    }

    /** A vote for rain: an amount a response can state. */
    fun hasRain(mm: Double): Boolean = WeatherStateEngine.measurable(mm)

    /** The votes of the own model ([ownWet], null: it has none) and of the witnesses' [amounts]; null with no witness: one model is not a vote. */
    fun of(ownWet: Boolean?, amounts: List<Double>): Votes? {
        if (amounts.isEmpty()) return null
        val votes = amounts.map(::hasRain) + listOfNotNull(ownWet)
        return Votes(votes.count { it }, votes.size)
    }

    /**
     * The hours from [REACH_HOURS] to [FAR_REACH_HOURS]: **two of three**, the own model, ICON-2I and ECMWF's IFS, whose amounts [pair] is (31 dic
     * 2026). From afar six votes are no better than one model and these three are, a day ahead 0.425 against 0.395 and two days 0.406
     * against 0.385, in no zone of Italy worse. Here the chance keeps its floor, [WeatherStateEngine.PROBABLE_PCT], as in every hour of one model.
     *
     * Whether the own model's rain stands: false where neither of the two has it and the ensemble does not call it likely
     * ([WeatherStateEngine.LIKELY_PCT]), and it is then a possibility; null where there is nothing to take from it.
     */
    fun farAgreed(ownWet: Boolean, pair: List<Double>?, chancePct: Int?): Boolean? =
        if (ownWet && pair != null && pair.none(::hasRain) && chancePct != null && chancePct < WeatherStateEngine.LIKELY_PCT) false else null

    /** The rain the own model does not have in one of those hours and both of the others do, at a chance the ensemble backs: the smaller
     * of their amounts. Null where nothing is missed. */
    fun farMissed(pair: List<Double>?, chancePct: Int?): Double? =
        pair?.takeIf { it.all(::hasRain) && (chancePct == null || chancePct >= WeatherStateEngine.PROBABLE_PCT) }?.let(::amountOf)

    /** How much falls where the own model has nothing: the middle amount of the models that have rain, the lower of two. Null where none has. */
    fun amountOf(amounts: List<Double>): Double? =
        amounts.filter(::hasRain).sorted().let { wet -> wet.getOrNull((wet.size - 1) / 2) }
}
