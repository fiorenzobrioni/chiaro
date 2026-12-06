package com.callbackdev.chiaro.ui.icons

import com.callbackdev.chiaro.R
import com.callbackdev.chiaro.data.WeatherIcons
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Che disegno prende un codice meteo.
 *
 * **Questa tabella non aveva un test, ed è per questo che il difetto è vissuto tre
 * fasi.** `AnimatedIconTest` cammina i gemelli animati, `IconContrastTest` misura i
 * colori, `WidgetIconsTest` copre la scelta dello stile: nessuno dei tre ha mai chiesto
 * quale disegno esca da un codice, e così i codici 1 e 2 hanno potuto condividerne uno
 * senza che niente diventasse rosso. La segnalazione che ha aperto la Fase 13 è arrivata
 * da un lettore, non dalla suite.
 */
class ConditionIconsTest {

    /** Ogni codice che Open-Meteo può servire, e il disegno che gli tocca di giorno. */
    private val byDay = mapOf(
        0 to R.drawable.mc3_clear_day,
        1 to R.drawable.mc3_sun_one_cloud_day,
        2 to R.drawable.mc3_sun_half_cloud_day,
        // Una nuvola sola dal 12 ott 2026: la seconda di `overcast` si leggeva come una luna.
        3 to R.drawable.mc3_cloudy,
        45 to R.drawable.mc3_fog_day,
        48 to R.drawable.mc3_fog_day,
        51 to R.drawable.mc3_drizzle,
        53 to R.drawable.mc3_drizzle,
        55 to R.drawable.mc3_drizzle,
        // Il gelicidio è pioggia che gela a terra: quel che cade più il cristallo in basso,
        // composto (Fase 14.13, 27 ott 2026; fino ad allora la pioggia e la pioviggine
        // normali, l'unico pericolo della tabella senza un glifo suo). `overcast-sleet` —
        // gocce E fiocchi — è andato a pioggia e neve insieme, 68/69 (25 set 2026).
        56 to R.drawable.mc3_freezing_drizzle,
        57 to R.drawable.mc3_freezing_drizzle,
        61 to R.drawable.mc3_rain,
        63 to R.drawable.mc3_rain,
        65 to R.drawable.mc3_rain,
        66 to R.drawable.mc3_freezing_rain,
        67 to R.drawable.mc3_freezing_rain,
        68 to R.drawable.mc3_sleet,
        69 to R.drawable.mc3_sleet,
        71 to R.drawable.mc3_snow,
        73 to R.drawable.mc3_snow,
        75 to R.drawable.mc3_snow,
        77 to R.drawable.mc3_snow,
        80 to R.drawable.mc3_sun_half_cloud_rain_day,
        81 to R.drawable.mc3_sun_half_cloud_rain_day,
        82 to R.drawable.mc3_rain,
        85 to R.drawable.mc3_sun_half_cloud_snow_day,
        86 to R.drawable.mc3_sun_half_cloud_snow_day,
        // Il temporale con la sua pioggia dal 25 set 2026, e anche per 96/99 (dal 24 set:
        // fuori dalla famiglia ICON Open-Meteo scrive 96 per «temporale forte» e 99 mai;
        // la grandine disegnata era grandine che nessuno aveva previsto).
        95 to R.drawable.mc3_thunderstorms_rain,
        96 to R.drawable.mc3_thunderstorms_rain,
        99 to R.drawable.mc3_thunderstorms_rain,
        // Gli stati del motore: la pioggia e la neve possibile prendono la nuvola della
        // pioviggine e della neve con una goccia e un fiocco in meno, più chiari, composte
        // (Fase 14.13; fino ad allora la pioviggine e la neve reali, che nella striscia
        // erano lo stesso disegno di una possibilità); il temporale su un'ora asciutta il
        // fulmine senza gocce.
        1061 to R.drawable.mc3_rain_possible,
        // Il cielo velato (17 nov 2026): il sereno intatto con due tratti di `haze` sulla
        // calotta del disco, composto.
        1003 to R.drawable.mc3_sun_veiled_day,
        1071 to R.drawable.mc3_snow_possible,
        // Il rovescio possibile (6 dic 2026): il cielo dei rovesci con una goccia in meno e le
        // due rimaste più chiare, composto.
        1080 to R.drawable.mc3_sun_half_cloud_rain_possible_day,
        1095 to R.drawable.mc3_thunderstorms
    )

    /** I codici che di notte cambiano disegno, e in cosa. */
    private val byNight = mapOf(
        0 to R.drawable.mc3_clear_night,
        1 to R.drawable.mc3_sun_one_cloud_night,
        2 to R.drawable.mc3_sun_half_cloud_night,
        1003 to R.drawable.mc3_sun_veiled_night,
        45 to R.drawable.mc3_fog_night,
        48 to R.drawable.mc3_fog_night,
        80 to R.drawable.mc3_sun_half_cloud_rain_night,
        81 to R.drawable.mc3_sun_half_cloud_rain_night,
        85 to R.drawable.mc3_sun_half_cloud_snow_night,
        86 to R.drawable.mc3_sun_half_cloud_snow_night,
        1080 to R.drawable.mc3_sun_half_cloud_rain_possible_night
    )

    @Test
    fun `every WMO code the provider can serve has its drawing`() {
        // Ogni voce della tabella dei codici, stati del motore compresi, è qui.
        assertEquals(
            com.callbackdev.chiaro.domain.WmoCode.entries.map { it.code }.toSet(),
            byDay.keys
        )
        byDay.forEach { (code, expected) ->
            assertEquals(
                "il codice $code non prende il disegno che dovrebbe, di giorno",
                expected,
                ChiaroIcons.conditionLineRes(code, night = false)
            )
        }
    }

    @Test
    fun `night changes the drawing only where the sky differs`() {
        byDay.keys.forEach { code ->
            val expected = byNight[code] ?: byDay.getValue(code)
            assertEquals(
                "il codice $code non prende il disegno che dovrebbe, di notte",
                expected,
                ChiaroIcons.conditionLineRes(code, night = true)
            )
        }
    }

    /**
     * Il difetto che ha aperto la fase, in una riga, e le due decisioni che gli sono
     * seguite.
     *
     * Il codice 1 è «quasi sereno» — 25% di copertura mediana, misurata su 1 680 ore — e
     * il 2 è «poco nuvoloso», 64%. Fino alla Fase 13 disegnavano **la stessa cosa**, ed è
     * quella la confusione che non deve poter tornare: sono le due metà opposte del cielo
     * sereno. L'11 set 2026 il codice 1 ha preso il sole pieno, perché il disegno che
     * Meteocons chiama `mostly-clear` porta il 72% della nuvola del poco nuvoloso; e così
     * 0 e 1 si sono ritrovati uguali dove non ci sono parole, cioè nella striscia oraria.
     *
     * Dal 12 set 2026 sono **tre disegni diversi**: il codice 1 prende `sun-one-cloud`,
     * che questo repo compone (il sereno intatto più una nuvoletta nell'angolo,
     * `tools/compose_sun_cloud.py`). Il test fissa le tre distanze, così nessuna delle
     * due confusioni può tornare per caso.
     */
    @Test
    fun `mostly clear is its own drawing, neither clear nor partly cloudy`() {
        listOf(false, true).forEach { night ->
            val clear = ChiaroIcons.conditionLineRes(0, night)
            val mostly = ChiaroIcons.conditionLineRes(1, night)
            val partly = ChiaroIcons.conditionLineRes(2, night)
            assertNotEquals("quasi sereno e sereno sono lo stesso disegno", clear, mostly)
            assertNotEquals("quasi sereno e poco nuvoloso sono lo stesso disegno", mostly, partly)
            assertNotEquals("sereno e poco nuvoloso sono lo stesso disegno", clear, partly)
            assertTrue(
                "il quasi sereno non è il disegno composto",
                mostly in ComposedIcons.byName.values
            )
        }
    }

    /**
     * **Velato è un disegno suo** (17 nov 2026), diverso da ognuno dei quattro cieli fra cui
     * sta: è il cielo che diceva «Quasi sereno» sotto un velo senza un buco, e se prendesse
     * il disegno del sereno o del quasi sereno la striscia oraria, dove non ci sono parole,
     * tacerebbe proprio la differenza che lo stato esiste per dire.
     */
    @Test
    fun `veiled is its own drawing, none of the four skies`() {
        listOf(false, true).forEach { night ->
            val veiled = ChiaroIcons.conditionLineRes(1003, night)
            listOf(0, 1, 2, 3).forEach { code ->
                assertNotEquals(
                    "velato e il codice $code sono lo stesso disegno (notte=$night)",
                    ChiaroIcons.conditionLineRes(code, night),
                    veiled
                )
            }
            assertTrue("il velato non è il disegno composto", veiled in ComposedIcons.byName.values)
        }
    }

    /**
     * Un codice che non conosciamo non diventa una nuvola. La parola accanto dice già
     * «condizioni sconosciute», e disegnare del tempo che nessuno ha previsto è
     * esattamente la bugia che DESIGN §1.1 vieta.
     */
    @Test
    fun `an unknown code says it does not know`() {
        listOf(-1, 4, 19, 42, 100, 999).forEach { code ->
            assertEquals(
                "il codice $code inventa un tempo",
                R.drawable.mc3_not_available,
                ChiaroIcons.conditionLineRes(code)
            )
        }
    }

    /**
     * Ogni disegno che la mappatura può restituire esiste in tutti e quattro i set, e
     * `styledRes` lo trova. Usa `getValue`, quindi una tabella incompleta qui è
     * un'eccezione in faccia al lettore, non un'icona vuota.
     */
    @Test
    fun `every drawing the mapping can return exists in all four sets`() {
        val codes = byDay.keys + listOf(-1, 4, 999)
        codes.forEach { code ->
            listOf(false, true).forEach { night ->
                val line = ChiaroIcons.conditionLineRes(code, night)
                listOf(WeatherIcons.LINE, WeatherIcons.FILL).forEach { style ->
                    listOf(false, true).forEach { dark ->
                        assertTrue(
                            "nessun disegno per $code (notte=$night, $style, scuro=$dark)",
                            ChiaroIcons.styledRes(line, style, dark) != 0
                        )
                    }
                }
            }
        }
    }
}
