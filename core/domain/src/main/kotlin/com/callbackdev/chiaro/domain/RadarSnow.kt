package com.callbackdev.chiaro.domain

import com.callbackdev.chiaro.domain.model.HourlyForecast
import java.time.Duration
import java.time.Instant
import kotlin.math.hypot

/**
 * Whether what the radar sees around a place may be snow (29 dic 2026, the committente; `PLANNING.md`, «Pioggia o neve sulla mappa: il
 * risultato»). The radar measures the water and not what it is, so the words are «rain» or «rain or snow», never «snow».
 *
 * Until that day it was the place's own temperature alone, and the title speaks of what is around it: over seventeen stations and a winter it said
 * «rain» of a snow nearby 40 to 47% of the times. With the ground under the rain, 8 to 12%; the price is «rain or snow» over a mere rain 19 to 34% of the
 * times, from 6 to 9, which is vague and not false. Snow drawn on the map, on the same data, was right eight times in ten at best, and is not there.
 */
object RadarSnow {
    /** The place's own air: two degrees over the one where the two are as likely. */
    private const val COLD_C = WeatherStateEngine.RAIN_SNOW_C + 2.0

    /** How far under the snow line a ground may still be under snow, metres. */
    const val UNDER_LINE_M = 300

    /** A shower's worth of squares: the highest one or two say little of where the rain is. */
    private const val SQUARES = 3

    fun isCold(tempC: Double): Boolean = tempC <= COLD_C

    /**
     * [highestRainM] is the ground under the rain ([highestRain]) and [line] the snow line of the hour, each null where it is not known: then the
     * air at the place answers by itself, as it did before.
     */
    fun maybe(tempC: Double, highestRainM: Double?, line: SnowLine?): Boolean =
        isCold(tempC) || highestRainM != null && line != null && highestRainM >= line.metres - UNDER_LINE_M

    /** The snow line of the hour nearest to [now], as it was measured. */
    fun lineAt(hours: List<HourlyForecast>, now: Instant): SnowLine? =
        hours.minByOrNull { Duration.between(it.at, now).abs() }
            ?.takeIf { Duration.between(it.at, now).abs() <= Duration.ofHours(1) }?.snowLine

    /**
     * How high the ground is under the highest of [area]'s rain, by [heightAt] (kilometres east and north in the mosaic's plane, to metres);
     * null where there is no rain. As far as the image speaks of, its corners left out.
     */
    fun highestRain(area: RadarArea, heightAt: (Double, Double) -> Double): Double? {
        val highest = mutableListOf<Double>()
        for (row in 0 until area.size) for (column in 0 until area.size) {
            if (!area.isRain(row, column)) continue
            val (east, north) = area.west + (column + 0.5) * area.squareKm to area.north - (row + 0.5) * area.squareKm
            if (hypot(east - area.placeEast, north - area.placeNorth) > area.reachKm) continue
            highest += heightAt(east, north)
            if (highest.size > SQUARES) highest.remove(highest.min())
        }
        return highest.minOrNull()
    }
}
