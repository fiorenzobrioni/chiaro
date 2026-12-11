package com.callbackdev.chiaro.ui.icons

import com.callbackdev.chiaro.R

/**
 * Chiaro's own conditions: the 28 drawings of the trial of 11 Dec 2026, one per ground.
 *
 * **Written by `tools/draw_conditions.py`, never edited by hand**: the head of the tool says
 * what the family is and why. The key is the id `ChiaroIcons` has always turned on, the line
 * drawing on a light ground of the drawing each one replaces, so the policy that gives a code
 * its drawing (`ChiaroIcons.conditionLineRes`) did not move.
 *
 * One variant: the reader's icon style does not choose between two of these, and none has a
 * moving twin yet.
 */
internal object ChiaroConditions {

    /** On a light ground. */
    val lightOf: Map<Int, Int> = mapOf(
        R.drawable.mc3_clear_day to R.drawable.ch_clear_day,
        R.drawable.mc3_sun_one_cloud_day to R.drawable.ch_mostly_clear_day,
        R.drawable.mc3_sun_half_cloud_day to R.drawable.ch_partly_cloudy_day,
        R.drawable.mc3_cloudy to R.drawable.ch_overcast,
        R.drawable.mc3_sun_veiled_day to R.drawable.ch_veiled_day,
        R.drawable.mc3_fog_day to R.drawable.ch_fog_day,
        R.drawable.mc3_drizzle to R.drawable.ch_drizzle,
        R.drawable.mc3_rain to R.drawable.ch_rain,
        R.drawable.mc3_rain_possible to R.drawable.ch_rain_possible,
        R.drawable.mc3_sun_half_cloud_rain_day to R.drawable.ch_showers_day,
        R.drawable.mc3_sun_half_cloud_rain_possible_day to R.drawable.ch_showers_possible_day,
        R.drawable.mc3_snow to R.drawable.ch_snow,
        R.drawable.mc3_snow_possible to R.drawable.ch_snow_possible,
        R.drawable.mc3_sun_half_cloud_snow_day to R.drawable.ch_snow_showers_day,
        R.drawable.mc3_sleet to R.drawable.ch_sleet,
        R.drawable.mc3_freezing_rain to R.drawable.ch_freezing_rain,
        R.drawable.mc3_freezing_drizzle to R.drawable.ch_freezing_drizzle,
        R.drawable.mc3_thunderstorms_rain to R.drawable.ch_thunderstorm,
        R.drawable.mc3_thunderstorms to R.drawable.ch_thunderstorm_dry,
        R.drawable.mc3_not_available to R.drawable.ch_not_available,
        R.drawable.mc3_clear_night to R.drawable.ch_clear_night,
        R.drawable.mc3_sun_one_cloud_night to R.drawable.ch_mostly_clear_night,
        R.drawable.mc3_sun_half_cloud_night to R.drawable.ch_partly_cloudy_night,
        R.drawable.mc3_sun_veiled_night to R.drawable.ch_veiled_night,
        R.drawable.mc3_fog_night to R.drawable.ch_fog_night,
        R.drawable.mc3_sun_half_cloud_rain_night to R.drawable.ch_showers_night,
        R.drawable.mc3_sun_half_cloud_rain_possible_night to R.drawable.ch_showers_possible_night,
        R.drawable.mc3_sun_half_cloud_snow_night to R.drawable.ch_snow_showers_night,
    )

    /** On a dark ground. */
    val darkOf: Map<Int, Int> = mapOf(
        R.drawable.mc3_clear_day to R.drawable.chn_clear_day,
        R.drawable.mc3_sun_one_cloud_day to R.drawable.chn_mostly_clear_day,
        R.drawable.mc3_sun_half_cloud_day to R.drawable.chn_partly_cloudy_day,
        R.drawable.mc3_cloudy to R.drawable.chn_overcast,
        R.drawable.mc3_sun_veiled_day to R.drawable.chn_veiled_day,
        R.drawable.mc3_fog_day to R.drawable.chn_fog_day,
        R.drawable.mc3_drizzle to R.drawable.chn_drizzle,
        R.drawable.mc3_rain to R.drawable.chn_rain,
        R.drawable.mc3_rain_possible to R.drawable.chn_rain_possible,
        R.drawable.mc3_sun_half_cloud_rain_day to R.drawable.chn_showers_day,
        R.drawable.mc3_sun_half_cloud_rain_possible_day to R.drawable.chn_showers_possible_day,
        R.drawable.mc3_snow to R.drawable.chn_snow,
        R.drawable.mc3_snow_possible to R.drawable.chn_snow_possible,
        R.drawable.mc3_sun_half_cloud_snow_day to R.drawable.chn_snow_showers_day,
        R.drawable.mc3_sleet to R.drawable.chn_sleet,
        R.drawable.mc3_freezing_rain to R.drawable.chn_freezing_rain,
        R.drawable.mc3_freezing_drizzle to R.drawable.chn_freezing_drizzle,
        R.drawable.mc3_thunderstorms_rain to R.drawable.chn_thunderstorm,
        R.drawable.mc3_thunderstorms to R.drawable.chn_thunderstorm_dry,
        R.drawable.mc3_not_available to R.drawable.chn_not_available,
        R.drawable.mc3_clear_night to R.drawable.chn_clear_night,
        R.drawable.mc3_sun_one_cloud_night to R.drawable.chn_mostly_clear_night,
        R.drawable.mc3_sun_half_cloud_night to R.drawable.chn_partly_cloudy_night,
        R.drawable.mc3_sun_veiled_night to R.drawable.chn_veiled_night,
        R.drawable.mc3_fog_night to R.drawable.chn_fog_night,
        R.drawable.mc3_sun_half_cloud_rain_night to R.drawable.chn_showers_night,
        R.drawable.mc3_sun_half_cloud_rain_possible_night to R.drawable.chn_showers_possible_night,
        R.drawable.mc3_sun_half_cloud_snow_night to R.drawable.chn_snow_showers_night,
    )

    /** The drawings by their name in the tool, on a light ground. */
    val byName: Map<String, Int> = mapOf(
        "clear-day" to R.drawable.ch_clear_day,
        "mostly-clear-day" to R.drawable.ch_mostly_clear_day,
        "partly-cloudy-day" to R.drawable.ch_partly_cloudy_day,
        "overcast" to R.drawable.ch_overcast,
        "veiled-day" to R.drawable.ch_veiled_day,
        "fog-day" to R.drawable.ch_fog_day,
        "drizzle" to R.drawable.ch_drizzle,
        "rain" to R.drawable.ch_rain,
        "rain-possible" to R.drawable.ch_rain_possible,
        "showers-day" to R.drawable.ch_showers_day,
        "showers-possible-day" to R.drawable.ch_showers_possible_day,
        "snow" to R.drawable.ch_snow,
        "snow-possible" to R.drawable.ch_snow_possible,
        "snow-showers-day" to R.drawable.ch_snow_showers_day,
        "sleet" to R.drawable.ch_sleet,
        "freezing-rain" to R.drawable.ch_freezing_rain,
        "freezing-drizzle" to R.drawable.ch_freezing_drizzle,
        "thunderstorm" to R.drawable.ch_thunderstorm,
        "thunderstorm-dry" to R.drawable.ch_thunderstorm_dry,
        "not-available" to R.drawable.ch_not_available,
        "clear-night" to R.drawable.ch_clear_night,
        "mostly-clear-night" to R.drawable.ch_mostly_clear_night,
        "partly-cloudy-night" to R.drawable.ch_partly_cloudy_night,
        "veiled-night" to R.drawable.ch_veiled_night,
        "fog-night" to R.drawable.ch_fog_night,
        "showers-night" to R.drawable.ch_showers_night,
        "showers-possible-night" to R.drawable.ch_showers_possible_night,
        "snow-showers-night" to R.drawable.ch_snow_showers_night,
    )
}
