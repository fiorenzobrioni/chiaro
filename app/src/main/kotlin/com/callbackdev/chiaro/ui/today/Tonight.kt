package com.callbackdev.chiaro.ui.today

import com.callbackdev.chiaro.domain.model.Coordinates
import com.callbackdev.chiaro.domain.model.WeatherReport
import com.callbackdev.chiaro.domain.sky.SkyAlmanac
import java.time.Duration
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * The hero's evening line (committente, 7 dic 2026; PLANNING, «La frase sulla riga di oggi e la
 * riga della sera dell'hero»). From sunset to midnight the figures under the sky's word stop
 * saying the day, «Massima 10° · minima 5°», whose high is over and whose low was often the
 * morning's, and say what comes: «Stanotte 3° · domani 11°». A replacement, never a line more.
 *
 * - **When**: the place's sunset, the moment the hero's own sky turns to night, so the numbers
 *   under it turn with it. Midnight gives the line back to the day that has just begun. Where the
 *   sun does not set today, or does not rise tomorrow (the white nights, the polar night), there
 *   is no evening to speak of, and the day's line stays.
 * - **Tonight**: the lowest of the hours from the one we are in to the one after tomorrow's
 *   sunrise, where a night's cold bottoms out. A report that stops before the dawn has no
 *   night's low to give, and the day's line stays rather than print the low of half a night.
 * - **Tomorrow**: tomorrow's high, the number its row in the week prints.
 *
 * Both are the model's numbers, no combination and no state (CLAUDE.md, «Numbers are what
 * models forecast»): nothing here was measured, because nothing here is a claim of the app's.
 * Pure and clock-free, as [HeadlineEngine] is.
 */
object Tonight {

    /** The night's low and tomorrow's high, in °C. */
    data class Range(val lowC: Double, val tomorrowHighC: Double)

    /** The evening's figures at [now], or null when the hero still says the day's. [report]
     * is trimmed to now: its first hour is the one now is in. */
    fun of(report: WeatherReport, now: Instant, zone: ZoneId, coords: Coordinates): Range? {
        val today = LocalDateTime.ofInstant(now, zone).toLocalDate()
        val sunset = SkyAlmanac.solarDay(today, zone, coords).sunset ?: return null
        if (now.isBefore(sunset)) return null
        val tomorrow = today.plusDays(1)
        val sunrise = SkyAlmanac.solarDay(tomorrow, zone, coords).sunrise ?: return null
        val night = report.hourly.filter { inNight(it.at, sunrise) }
        if (night.isEmpty() || night.last().at.plus(HOUR).isBefore(sunrise)) return null
        val high = report.daily.firstOrNull { it.date == tomorrow }?.highC ?: return null
        return Range(lowC = night.minOf { it.tempC }, tomorrowHighC = high)
    }

    /**
     * Whether an hour starting at [at] is still the night that ends with [sunrise]: up to the
     * hour after it, where a night's cold bottoms out. One edge for the low this line prints and
     * for the frost the sentence calls tonight's ([HeadlineEngine], 10 dic 2026): until then the
     * sentence stopped at the dawn itself, and a low in the hour after it, which «Stanotte −2°»
     * counted, was said with no night and no number.
     */
    internal fun inNight(at: Instant, sunrise: Instant): Boolean = at.isBefore(sunrise.plus(HOUR))

    private val HOUR: Duration = Duration.ofHours(1)
}
