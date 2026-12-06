package com.callbackdev.chiaro.ui.icons

import androidx.annotation.DrawableRes
import com.callbackdev.chiaro.R

/**
 * I disegni che **questo repo compone** dai pezzi di Meteocons, invece di importarli.
 *
 * **File generato da `tools/compose_sun_cloud.py` — non si modifica a mano.** Ha la
 * stessa forma di [MeteoconsSets], perche' `ChiaroIcons` lo interroga allo stesso modo:
 * la chiave e' l'id del set line su fondo chiaro, e le tabelle danno le altre tre facce
 * e i gemelli animati. Sta in un file suo e non dentro [MeteoconsSets] per la ragione
 * che rende sicura tutta la faccenda: quel file lo riscrive l'importatore a ogni giro,
 * questo no.
 *
 * Sono una scala: il «quasi sereno» (il sereno di Meteocons intatto piu' una nuvoletta
 * nell'angolo, perche' il `mostly-clear` della libreria porta il 72% della nuvola del «poco
 * nuvoloso» per un cielo che ne ha il 39% di copertura) e dal 13 ott 2026 il «poco
 * nuvoloso» (lo stesso sole, la nuvola al 78%), che ha preso il posto di `partly-cloudy`
 * perche' fra i due disegni la scala saltava, e con lui gli acquazzoni: lo stesso cielo
 * con le gocce o i fiocchi di Meteocons sotto la nuvola; dal 6 dic 2026 il rovescio possibile,
 * lo stesso acquazzone con una goccia in meno e le due rimaste piu' chiare. Dal 17 nov 2026 anche «Velato»:
 * lo stesso sereno intatto, attraversato sulla calotta del disco da due tratti di `haze`.
 * Il perche' per esteso, con le misure, sta in testa allo strumento.
 */
internal object ComposedIcons {

    /** line, fondo scuro. */
    val lineDarkOf: Map<Int, Int> = mapOf(
        R.drawable.mc3_sun_one_cloud_day to R.drawable.mc3n_sun_one_cloud_day,
        R.drawable.mc3_sun_one_cloud_night to R.drawable.mc3n_sun_one_cloud_night,
        R.drawable.mc3_sun_half_cloud_day to R.drawable.mc3n_sun_half_cloud_day,
        R.drawable.mc3_sun_half_cloud_night to R.drawable.mc3n_sun_half_cloud_night,
        R.drawable.mc3_sun_half_cloud_rain_day to R.drawable.mc3n_sun_half_cloud_rain_day,
        R.drawable.mc3_sun_half_cloud_rain_night to R.drawable.mc3n_sun_half_cloud_rain_night,
        R.drawable.mc3_sun_half_cloud_rain_possible_day to R.drawable.mc3n_sun_half_cloud_rain_possible_day,
        R.drawable.mc3_sun_half_cloud_rain_possible_night to R.drawable.mc3n_sun_half_cloud_rain_possible_night,
        R.drawable.mc3_sun_half_cloud_snow_day to R.drawable.mc3n_sun_half_cloud_snow_day,
        R.drawable.mc3_sun_half_cloud_snow_night to R.drawable.mc3n_sun_half_cloud_snow_night,
        R.drawable.mc3_sun_veiled_day to R.drawable.mc3n_sun_veiled_day,
        R.drawable.mc3_sun_veiled_night to R.drawable.mc3n_sun_veiled_night,
    )

    /** flat, fondo chiaro. */
    val flatOf: Map<Int, Int> = mapOf(
        R.drawable.mc3_sun_one_cloud_day to R.drawable.mc3f_sun_one_cloud_day,
        R.drawable.mc3_sun_one_cloud_night to R.drawable.mc3f_sun_one_cloud_night,
        R.drawable.mc3_sun_half_cloud_day to R.drawable.mc3f_sun_half_cloud_day,
        R.drawable.mc3_sun_half_cloud_night to R.drawable.mc3f_sun_half_cloud_night,
        R.drawable.mc3_sun_half_cloud_rain_day to R.drawable.mc3f_sun_half_cloud_rain_day,
        R.drawable.mc3_sun_half_cloud_rain_night to R.drawable.mc3f_sun_half_cloud_rain_night,
        R.drawable.mc3_sun_half_cloud_rain_possible_day to R.drawable.mc3f_sun_half_cloud_rain_possible_day,
        R.drawable.mc3_sun_half_cloud_rain_possible_night to R.drawable.mc3f_sun_half_cloud_rain_possible_night,
        R.drawable.mc3_sun_half_cloud_snow_day to R.drawable.mc3f_sun_half_cloud_snow_day,
        R.drawable.mc3_sun_half_cloud_snow_night to R.drawable.mc3f_sun_half_cloud_snow_night,
        R.drawable.mc3_sun_veiled_day to R.drawable.mc3f_sun_veiled_day,
        R.drawable.mc3_sun_veiled_night to R.drawable.mc3f_sun_veiled_night,
    )

    /** flat, fondo scuro. */
    val flatDarkOf: Map<Int, Int> = mapOf(
        R.drawable.mc3_sun_one_cloud_day to R.drawable.mc3fn_sun_one_cloud_day,
        R.drawable.mc3_sun_one_cloud_night to R.drawable.mc3fn_sun_one_cloud_night,
        R.drawable.mc3_sun_half_cloud_day to R.drawable.mc3fn_sun_half_cloud_day,
        R.drawable.mc3_sun_half_cloud_night to R.drawable.mc3fn_sun_half_cloud_night,
        R.drawable.mc3_sun_half_cloud_rain_day to R.drawable.mc3fn_sun_half_cloud_rain_day,
        R.drawable.mc3_sun_half_cloud_rain_night to R.drawable.mc3fn_sun_half_cloud_rain_night,
        R.drawable.mc3_sun_half_cloud_rain_possible_day to R.drawable.mc3fn_sun_half_cloud_rain_possible_day,
        R.drawable.mc3_sun_half_cloud_rain_possible_night to R.drawable.mc3fn_sun_half_cloud_rain_possible_night,
        R.drawable.mc3_sun_half_cloud_snow_day to R.drawable.mc3fn_sun_half_cloud_snow_day,
        R.drawable.mc3_sun_half_cloud_snow_night to R.drawable.mc3fn_sun_half_cloud_snow_night,
        R.drawable.mc3_sun_veiled_day to R.drawable.mc3fn_sun_veiled_day,
        R.drawable.mc3_sun_veiled_night to R.drawable.mc3fn_sun_veiled_night,
    )

    /** I quattro gemelli animati, nello stesso ordine dei set fermi. */
    val movingOf: Map<Int, MeteoconsSets.Moving> = mapOf(
        R.drawable.mc3_sun_one_cloud_day to MeteoconsSets.Moving(
            R.drawable.mc3a_sun_one_cloud_day, R.drawable.mc3an_sun_one_cloud_day,
            R.drawable.mc3fa_sun_one_cloud_day, R.drawable.mc3fan_sun_one_cloud_day
        ),
        R.drawable.mc3_sun_one_cloud_night to MeteoconsSets.Moving(
            R.drawable.mc3a_sun_one_cloud_night, R.drawable.mc3an_sun_one_cloud_night,
            R.drawable.mc3fa_sun_one_cloud_night, R.drawable.mc3fan_sun_one_cloud_night
        ),
        R.drawable.mc3_sun_half_cloud_day to MeteoconsSets.Moving(
            R.drawable.mc3a_sun_half_cloud_day, R.drawable.mc3an_sun_half_cloud_day,
            R.drawable.mc3fa_sun_half_cloud_day, R.drawable.mc3fan_sun_half_cloud_day
        ),
        R.drawable.mc3_sun_half_cloud_night to MeteoconsSets.Moving(
            R.drawable.mc3a_sun_half_cloud_night, R.drawable.mc3an_sun_half_cloud_night,
            R.drawable.mc3fa_sun_half_cloud_night, R.drawable.mc3fan_sun_half_cloud_night
        ),
        R.drawable.mc3_sun_half_cloud_rain_day to MeteoconsSets.Moving(
            R.drawable.mc3a_sun_half_cloud_rain_day, R.drawable.mc3an_sun_half_cloud_rain_day,
            R.drawable.mc3fa_sun_half_cloud_rain_day, R.drawable.mc3fan_sun_half_cloud_rain_day
        ),
        R.drawable.mc3_sun_half_cloud_rain_night to MeteoconsSets.Moving(
            R.drawable.mc3a_sun_half_cloud_rain_night, R.drawable.mc3an_sun_half_cloud_rain_night,
            R.drawable.mc3fa_sun_half_cloud_rain_night, R.drawable.mc3fan_sun_half_cloud_rain_night
        ),
        R.drawable.mc3_sun_half_cloud_rain_possible_day to MeteoconsSets.Moving(
            R.drawable.mc3a_sun_half_cloud_rain_possible_day, R.drawable.mc3an_sun_half_cloud_rain_possible_day,
            R.drawable.mc3fa_sun_half_cloud_rain_possible_day, R.drawable.mc3fan_sun_half_cloud_rain_possible_day
        ),
        R.drawable.mc3_sun_half_cloud_rain_possible_night to MeteoconsSets.Moving(
            R.drawable.mc3a_sun_half_cloud_rain_possible_night, R.drawable.mc3an_sun_half_cloud_rain_possible_night,
            R.drawable.mc3fa_sun_half_cloud_rain_possible_night, R.drawable.mc3fan_sun_half_cloud_rain_possible_night
        ),
        R.drawable.mc3_sun_half_cloud_snow_day to MeteoconsSets.Moving(
            R.drawable.mc3a_sun_half_cloud_snow_day, R.drawable.mc3an_sun_half_cloud_snow_day,
            R.drawable.mc3fa_sun_half_cloud_snow_day, R.drawable.mc3fan_sun_half_cloud_snow_day
        ),
        R.drawable.mc3_sun_half_cloud_snow_night to MeteoconsSets.Moving(
            R.drawable.mc3a_sun_half_cloud_snow_night, R.drawable.mc3an_sun_half_cloud_snow_night,
            R.drawable.mc3fa_sun_half_cloud_snow_night, R.drawable.mc3fan_sun_half_cloud_snow_night
        ),
        R.drawable.mc3_sun_veiled_day to MeteoconsSets.Moving(
            R.drawable.mc3a_sun_veiled_day, R.drawable.mc3an_sun_veiled_day,
            R.drawable.mc3fa_sun_veiled_day, R.drawable.mc3fan_sun_veiled_day
        ),
        R.drawable.mc3_sun_veiled_night to MeteoconsSets.Moving(
            R.drawable.mc3a_sun_veiled_night, R.drawable.mc3an_sun_veiled_night,
            R.drawable.mc3fa_sun_veiled_night, R.drawable.mc3fan_sun_veiled_night
        ),
    )

    /** Il disegno composto, per nome: la lista che i test camminano. */
    val byName: Map<String, Int> = mapOf(
        "sun-one-cloud-day" to R.drawable.mc3_sun_one_cloud_day,
        "sun-one-cloud-night" to R.drawable.mc3_sun_one_cloud_night,
        "sun-half-cloud-day" to R.drawable.mc3_sun_half_cloud_day,
        "sun-half-cloud-night" to R.drawable.mc3_sun_half_cloud_night,
        "sun-half-cloud-rain-day" to R.drawable.mc3_sun_half_cloud_rain_day,
        "sun-half-cloud-rain-night" to R.drawable.mc3_sun_half_cloud_rain_night,
        "sun-half-cloud-rain-possible-day" to R.drawable.mc3_sun_half_cloud_rain_possible_day,
        "sun-half-cloud-rain-possible-night" to R.drawable.mc3_sun_half_cloud_rain_possible_night,
        "sun-half-cloud-snow-day" to R.drawable.mc3_sun_half_cloud_snow_day,
        "sun-half-cloud-snow-night" to R.drawable.mc3_sun_half_cloud_snow_night,
        "sun-veiled-day" to R.drawable.mc3_sun_veiled_day,
        "sun-veiled-night" to R.drawable.mc3_sun_veiled_night,
    )

    /** Il disegno del «quasi sereno», di giorno e di notte. */
    @DrawableRes
    val mostlyClearDay: Int = R.drawable.mc3_sun_one_cloud_day

    @DrawableRes
    val mostlyClearNight: Int = R.drawable.mc3_sun_one_cloud_night

    /** Il disegno del «poco nuvoloso», di giorno e di notte. */
    @DrawableRes
    val partlyCloudyDay: Int = R.drawable.mc3_sun_half_cloud_day

    @DrawableRes
    val partlyCloudyNight: Int = R.drawable.mc3_sun_half_cloud_night

    /** Gli acquazzoni di pioggia, di giorno e di notte. */
    @DrawableRes
    val showersDay: Int = R.drawable.mc3_sun_half_cloud_rain_day

    @DrawableRes
    val showersNight: Int = R.drawable.mc3_sun_half_cloud_rain_night

    /** Il rovescio possibile, di giorno e di notte. */
    @DrawableRes
    val showersPossibleDay: Int = R.drawable.mc3_sun_half_cloud_rain_possible_day

    @DrawableRes
    val showersPossibleNight: Int = R.drawable.mc3_sun_half_cloud_rain_possible_night

    /** Gli acquazzoni di neve, di giorno e di notte. */
    @DrawableRes
    val snowShowersDay: Int = R.drawable.mc3_sun_half_cloud_snow_day

    @DrawableRes
    val snowShowersNight: Int = R.drawable.mc3_sun_half_cloud_snow_night

    /** Il disegno di «Velato», di giorno e di notte. */
    @DrawableRes
    val veiledDay: Int = R.drawable.mc3_sun_veiled_day

    @DrawableRes
    val veiledNight: Int = R.drawable.mc3_sun_veiled_night
}
