package com.callbackdev.chiaro.domain

import com.callbackdev.chiaro.domain.model.DailyForecast

/**
 * How far the app's own reading of a day backs the day's amounts (committente, 5 dic 2026,
 * `docs/STATES.md` §7): the line under «15 mm di pioggia» says what the rain means, and that is
 * a verdict on the day, which is the app's, not the model's.
 *
 * Why: Cavenago di Brianza, Friday 11 Dec 2026 seen six days ahead. The open day said
 * «Nuvoloso tutto il giorno» under a sky icon, its strip had no drop and no chance in any hour,
 * and its facts said «15 mm di pioggia — Giornata bagnata: vestiti di conseguenza». Each part
 * followed its rule: the amount is the day's `rain_sum`, the model's every hour at any chance;
 * the icon, the sentence and the strip are the states, where an hour is wet only from 20%
 * (rule 3), and every hour of that day was under it. The number stays the model's (a number
 * on screen is what a model forecast); what it means follows the states, as the open day's
 * sentence already does, which says a wet hour under a sky label lighter, «qualche goccia».
 *
 * The rule mirrors the sentence's registers (`OpenDaySentence.Register`): the day's label says
 * something falls, the label is a sky with hours that fall, or no hour falls at all. By what
 * falls: the rain line reads the rain hours, the snow line the snow hours, so that a day of rain
 * with two centimetres of snow nobody believes does not say «Strade scivolose».
 */
enum class AmountBacking {
    /** The day's label says something falls, and hours of this kind fall: the amount means
     * what its size says. Also a day whose hours are not known: the amounts speak as before. */
    DAY,

    /** The label is a sky, but some hours of this kind fall: a few drops, a few flakes. */
    HOURS,

    /** No hour of this kind falls: the amount is the model's, at chances the app does not call
     * wet. */
    NONE
}

object DayAmounts {

    /** How far [day]'s hours back its rain ([DailyForecast.rainMm]). */
    fun rain(day: DailyForecast): AmountBacking = backing(day, day.fallHours?.rain)

    /** How far [day]'s hours back its snow ([DailyForecast.snowCm]). */
    fun snow(day: DailyForecast): AmountBacking = backing(day, day.fallHours?.snow)

    private fun backing(day: DailyForecast, hours: Int?): AmountBacking {
        if (hours == null) return AmountBacking.DAY
        if (hours == 0) return AmountBacking.NONE
        // The label «falls» as the open day's sentence reads it: something falling, or a
        // hazard (a storm with no measurable rain is still a day that is not a sky).
        val label = WmoCode.of(day.condition.wmoCode)
        val labelFalls = label != null && (label.isPrecipitation || label.hazard != null)
        return if (labelFalls) AmountBacking.DAY else AmountBacking.HOURS
    }
}
