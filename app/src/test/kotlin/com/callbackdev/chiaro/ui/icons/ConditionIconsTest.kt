package com.callbackdev.chiaro.ui.icons

import com.callbackdev.chiaro.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/**
 * Che disegno prende un codice meteo.
 *
 * **Questa tabella non aveva un test, ed è per questo che il difetto è vissuto tre fasi**:
 * nessun test chiedeva quale disegno esca da un codice, e così i codici 1 e 2 hanno potuto
 * condividerne uno senza che niente diventasse rosso. La segnalazione che ha aperto la
 * Fase 13 è arrivata da un lettore, non dalla suite.
 */
class ConditionIconsTest {

    /** Ogni codice che Open-Meteo può servire, e il disegno che gli tocca di giorno. */
    private val byDay = mapOf(
        0 to R.drawable.ch_clear_day,
        1 to R.drawable.ch_mostly_clear_day,
        2 to R.drawable.ch_partly_cloudy_day,
        // Una nuvola sola (12 ott 2026): una seconda dietro si leggeva come una luna.
        3 to R.drawable.ch_overcast,
        45 to R.drawable.ch_fog_day,
        48 to R.drawable.ch_fog_day,
        51 to R.drawable.ch_drizzle,
        53 to R.drawable.ch_drizzle,
        55 to R.drawable.ch_drizzle,
        // Il gelicidio è pioggia che gela a terra: quel che cade sopra una lastra di
        // ghiaccio (26 dic 2026; dal 27 ott 2026 un cristallo accanto). Pioggia e neve insieme, 68/69, hanno gocce E fiocchi.
        56 to R.drawable.ch_freezing_drizzle,
        57 to R.drawable.ch_freezing_drizzle,
        61 to R.drawable.ch_rain,
        63 to R.drawable.ch_rain,
        65 to R.drawable.ch_rain,
        66 to R.drawable.ch_freezing_rain,
        67 to R.drawable.ch_freezing_rain,
        68 to R.drawable.ch_sleet,
        69 to R.drawable.ch_sleet,
        71 to R.drawable.ch_snow,
        73 to R.drawable.ch_snow,
        75 to R.drawable.ch_snow,
        77 to R.drawable.ch_snow,
        80 to R.drawable.ch_showers_day,
        81 to R.drawable.ch_showers_day,
        82 to R.drawable.ch_rain,
        85 to R.drawable.ch_snow_showers_day,
        86 to R.drawable.ch_snow_showers_day,
        // Il temporale con la sua pioggia dal 25 set 2026, e anche per 96/99 (dal 24 set:
        // fuori dalla famiglia ICON Open-Meteo scrive 96 per «temporale forte» e 99 mai;
        // la grandine disegnata era grandine che nessuno aveva previsto).
        95 to R.drawable.ch_thunderstorm,
        96 to R.drawable.ch_thunderstorm,
        99 to R.drawable.ch_thunderstorm,
        // Gli stati del motore: la pioggia e la neve possibile hanno una goccia e un fiocco
        // in meno, più chiari (Fase 14.13); il temporale su un'ora asciutta il fulmine senza
        // gocce.
        1061 to R.drawable.ch_rain_possible,
        // Il cielo velato (17 nov 2026): il sole intero con due tratti sopra.
        1003 to R.drawable.ch_veiled_day,
        1071 to R.drawable.ch_snow_possible,
        // La pioggia e la neve che la maggioranza dei modelli non ha (31 dic 2026): la stessa possibilità.
        1062 to R.drawable.ch_rain_possible,
        1072 to R.drawable.ch_snow_possible,
        // Il rovescio possibile (6 dic 2026): il cielo dei rovesci con una goccia in meno e le
        // due rimaste più chiare.
        1080 to R.drawable.ch_showers_possible_day,
        1095 to R.drawable.ch_thunderstorm_dry
    )

    /** I codici che di notte cambiano disegno, e in cosa. */
    private val byNight = mapOf(
        0 to R.drawable.ch_clear_night,
        1 to R.drawable.ch_mostly_clear_night,
        2 to R.drawable.ch_partly_cloudy_night,
        1003 to R.drawable.ch_veiled_night,
        45 to R.drawable.ch_fog_night,
        48 to R.drawable.ch_fog_night,
        80 to R.drawable.ch_showers_night,
        81 to R.drawable.ch_showers_night,
        85 to R.drawable.ch_snow_showers_night,
        86 to R.drawable.ch_snow_showers_night,
        1080 to R.drawable.ch_showers_possible_night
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
                ChiaroIcons.conditionDrawing(code, night = false)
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
                ChiaroIcons.conditionDrawing(code, night = true)
            )
        }
    }

    /** Un giorno per lo più aperto (26 dic 2026): la sua pioggia, la sua neve e il suo temporale hanno il sole dietro la
     * nuvola, e nessun altro codice cambia disegno. */
    @Test
    fun `an open day changes the drawing of rain, snow and storm and no other`() {
        val open = listOf(51, 53, 55, 61, 63, 65, 82).associateWith { R.drawable.ch_showers_day } +
            listOf(71, 73, 75, 77).associateWith { R.drawable.ch_snow_showers_day } + mapOf(
            95 to R.drawable.ch_thunderstorm_day, 96 to R.drawable.ch_thunderstorm_day, 99 to R.drawable.ch_thunderstorm_day,
            1095 to R.drawable.ch_thunderstorm_dry_day
        )
        byDay.forEach { (code, closed) ->
            assertEquals("il codice $code", open[code] ?: closed, ChiaroIcons.conditionDrawing(code, open = true))
        }
    }

    /**
     * Il difetto che ha aperto la Fase 13, in una riga.
     *
     * Il codice 1 è «quasi sereno» (25% di copertura mediana, misurata su 1 680 ore) e il 2
     * è «poco nuvoloso», 64%: le due metà opposte del cielo sereno. Hanno disegnato la stessa
     * cosa, e poi 0 e 1 la stessa cosa. Sono tre disegni diversi, e il test fissa le tre
     * distanze, così nessuna delle due confusioni può tornare per caso.
     */
    @Test
    fun `mostly clear is its own drawing, neither clear nor partly cloudy`() {
        listOf(false, true).forEach { night ->
            val clear = ChiaroIcons.conditionDrawing(0, night)
            val mostly = ChiaroIcons.conditionDrawing(1, night)
            val partly = ChiaroIcons.conditionDrawing(2, night)
            assertNotEquals("quasi sereno e sereno sono lo stesso disegno", clear, mostly)
            assertNotEquals("quasi sereno e poco nuvoloso sono lo stesso disegno", mostly, partly)
            assertNotEquals("sereno e poco nuvoloso sono lo stesso disegno", clear, partly)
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
            val veiled = ChiaroIcons.conditionDrawing(1003, night)
            listOf(0, 1, 2, 3).forEach { code ->
                assertNotEquals(
                    "velato e il codice $code sono lo stesso disegno (notte=$night)",
                    ChiaroIcons.conditionDrawing(code, night),
                    veiled
                )
            }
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
                R.drawable.ch_not_available,
                ChiaroIcons.conditionDrawing(code)
            )
        }
    }
}
