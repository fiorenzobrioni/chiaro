#!/usr/bin/env python3
"""Quali delle 519 icone di Meteocons v3 l'app nomina davvero.

Il repo tiene la famiglia **intera** (PLANNING Fase 13). Questo file dice quale
sottoinsieme le tabelle Kotlin referenziano, e quindi l'unico che finisce nell'APK di
release: tutto il resto lo toglie `shrinkResources`, al prezzo misurato di 64 byte a
drawable in `resources.arsc`.

**SHIPPED e' cio' che una schermata disegna oggi, non cio' che vorremmo disegnare.**
La differenza e' stata misurata l'11 set 2026: spedire anche le 90 gia' scelte ma non
ancora cablate costava **570 KB** su un APK di 6,8 MB, cioe' l'8%, per disegni che nessun
lettore vedeva. Stanno in PLANNED, e ognuna si sposta di qui a li' nella stessa modifica
che le da' una schermata — una riga, senza reimportare niente e senza rete. E' questa la
ragione per cui il set completo vive nel repo.

ANIMATED e' piu' stretta apposta (DESIGN §7.1): **muove solo la famiglia delle
condizioni**, perche' il marchio di un tile etichetta una quantita' e un barometro che
gira per sempre e' decorazione.
"""

#: I cieli che `ChiaroIcons.conditionLineRes` puo' restituire, i marchi delle schede, del
#: Cielo e dell'agenda: tutto quello che oggi arriva su uno schermo.
#:
#: **Non tutto quel che arriva a uno schermo e' qui**: `sun-one-cloud-*` e (dal 13 ott 2026)
#: `sun-half-cloud-*` (con gli acquazzoni `sun-half-cloud-rain-*` e `-snow-*`, e dal 6 dic 2026
#: il rovescio possibile `sun-half-cloud-rain-possible-*`) non sono
#: disegni di Meteocons ma composizioni di questo repo (`tools/compose_sun_cloud.py`), e
#: hanno la loro lista li'; cosi' `freezing-rain`, `freezing-drizzle`, `rain-possible` e
#: `snow-possible` (`tools/compose_falls.py`, Fase 14.13) e i segni del cielo
#: (`tools/compose_sky_marks.py`). `partly-cloudy-day/-night` e `partly-cloudy-*-rain/-snow`
#: restano qui anche se nessuna schermata li nomina piu': lo strumento ne legge la maschera,
#: le gocce e i fiocchi. Questa resta la lista di **cosa importare**, e un nome che
#: non esiste a monte la farebbe fallire.
SHIPPED = [
    "smoke",
    "clear-day", "clear-night",
    "partly-cloudy-day", "partly-cloudy-night", "cloudy", "fog-day",
    "fog-night", "partly-cloudy-day-rain", "partly-cloudy-night-rain",
    "partly-cloudy-day-snow", "partly-cloudy-night-snow",
    # una nuvola sola sotto quel che cade (revisione delle icone, 13 ott 2026): `overcast-*`
    # porta la seconda nuvola scura che sporge in alto a destra, la stessa che a misura di
    # striscia si leggeva come una falce e che il codice 3 ha lasciato il 12 ott. La
    # pioggia, la pioggerella, la neve e la neve mista prendono il disegno a nuvola sola;
    # il temporale quello senza lo spicchio di sole dietro una nuvola piena, il disegno che
    # il codice 2 e gli acquazzoni hanno lasciato lo stesso giorno
    # `drizzle`, `rain`, `snow` e `snowflake` sono anche le sorgenti delle icone che compone
    # `tools/compose_falls.py` (Fase 14.13, 27 ott 2026): la pioggia e la pioviggine gelata
    # (quel che cade piu' il cristallo di `snowflake` in basso), la pioggia e la neve
    # possibile (la nuvola di `drizzle` e di `snow` con una goccia e un fiocco in meno, piu'
    # chiari). Quelle hanno la loro lista in `ComposedFalls.kt`; queste restano da importare
    "drizzle", "rain", "sleet", "snow", "thunderstorms", "thunderstorms-rain",
    "not-available", "wind", "humidity", "uv-index",
    "thermometer", "barometer", "raindrops", "mist", "snowflake", "smoke-particles",
    "pollen", "sunrise", "sunset", "moonrise", "moonset", "horizon",
    # `star`, `clear-night`, `moonrise`, `moon-full` e `horizon` sono anche le sorgenti dei
    # segni del cielo che compone `tools/compose_sky_marks.py` (14 ott 2026, rivisti il 9 nov
    # 2026): la meteora, la luna con la stella, le due stelle, il sole sotto l'orizzonte, le
    # tre stelle, la luna piena che sorge, l'eclissi di luna e la luce zodiacale; `horizon`
    # e `code-red` (che non arriva a nessuno schermo) prestano anche i colori dei tratti che
    # lo strumento disegna. `falling-stars` non e' piu' una sorgente dal 9 nov 2026 (la
    # meteora e' una stella con le scie), ma resta da importare per `ChiaroIcons.fallingStars`
    "star", "starry-night", "falling-stars", "solar-eclipse", "moon-new",
    "moon-waxing-crescent", "moon-first-quarter", "moon-waxing-gibbous", "moon-full",
    "moon-waning-gibbous", "moon-last-quarter", "moon-waning-crescent", "rainbow",
    "uv-index-1", "uv-index-2", "uv-index-3", "uv-index-4", "uv-index-5",
    "uv-index-6", "uv-index-7", "uv-index-8", "uv-index-9", "uv-index-10",
    "uv-index-11", "uv-index-11-plus", "barometer-moderate",
    "pollen-grass", "pollen-tree", "pollen-weed",
    "pollen-grass-low", "pollen-grass-moderate", "pollen-grass-high",
    "pollen-tree-low", "pollen-tree-moderate", "pollen-tree-high", "pollen-weed-low",
    # `haze` e `fog-day` sono anche le sorgenti del «Velato» (17 nov 2026) che compone
    # `tools/compose_sun_cloud.py`: i tratti del velo sono quelli di `haze`, il loro scorrere
    # quello delle righe di `fog-day`
    "pollen-weed-moderate", "pollen-weed-high", "haze", "fog",
    # il quinto livello dei pollini (24 set 2026): le soglie per specie di MeteoSwiss hanno
    # «molto alto», e il tile ora lo dice in parole, quindi il disegno puo' dirlo
    "pollen-grass-very-high", "pollen-tree-very-high", "pollen-weed-very-high",
    # il freddo che non e' ancora ghiaccio (26 set 2026): l'idea «Corsa al freddo», tra
    # 0 e 5°, un gradino sopra il fiocco del gelo
    "thermometer-colder",
]

#: Scelte, verificate presenti a monte, e **non spedite**: nessuna schermata le disegna
#: ancora. I pollini nelle tre piante e quattro livelli, l'UV graduato, le bande del
#: barometro, la scala Beaufort, i momenti del giorno, i tipi di allerta della Fase 12.
#: Spostarne una in SHIPPED e' la meta' del lavoro che serve a usarla.
PLANNED = [
    # le nuvole doppie e il temporale con lo spicchio di sole, spediti fino al 13 ott 2026:
    # la revisione delle icone ha portato la pioggia, la neve e il temporale sotto la
    # nuvola sola di `cloudy` (vedi SHIPPED). `overcast` era gia' fermo dal 12 ott. Il
    # temporale con la sua pioggia e quello su un'ora asciutta («Temporali possibili»,
    # 25 set 2026) restano due disegni: `thunderstorms-rain` e `thunderstorms`
    "overcast", "overcast-drizzle", "overcast-rain", "overcast-sleet", "overcast-snow",
    "extreme-rain", "thunderstorms-day", "thunderstorms-night", "thunderstorms-day-rain",
    "thunderstorms-night-rain",
    # la grandine: disegnata per 96/99 fino al 24 set 2026, quando la revisione del
    # motore ha letto che fuori dalla famiglia ICON Open-Meteo scrive 96 per «temporale
    # forte» e non produce mai 99 — nessuno prevede grandine, e il disegno la
    # prometteva. 96/99 prendono il temporale semplice; queste restano sullo scaffale
    # per il giorno in cui la risposta dira' quale modello ha scritto il codice
    "thunderstorms-day-hail", "thunderstorms-night-hail",
    # il disegno del «quasi sereno» di Meteocons: esiste, e resta sullo scaffale. Dal
    # 12 set 2026 il codice 1 prende `sun-one-cloud-*`, che `tools/compose_sun_cloud.py`
    # compone dal sereno piu' una nuvoletta, perche' questo disegno porta il 72% della
    # nuvola del «poco nuvoloso» per un cielo che ne ha il 39% di copertura — vedi
    # ChiaroIcons.conditionLineRes
    "mostly-clear-day", "mostly-clear-night",
    "raindrop", "umbrella", "dust", "barometer-very-high",
    "barometer-extreme", "windsock", "windsock-calm", "windsock-weak",
    "windsock-moderate", "wind-beaufort-0", "wind-beaufort-1", "wind-beaufort-2",
    "wind-beaufort-3", "wind-beaufort-4", "wind-beaufort-5", "wind-beaufort-6",
    "wind-beaufort-7", "wind-beaufort-8", "wind-beaufort-9", "wind-beaufort-10",
    "wind-beaufort-11", "wind-beaufort-12", "umbrella-wind", "smoke",
    "thermometer-warmer", "wind-direction-n",
    "wind-direction-ne", "wind-direction-e", "wind-direction-se", "wind-direction-s",
    "wind-direction-sw", "wind-direction-w", "wind-direction-nw", "rainbow-clear",
    "rainbow-cloud", "time-morning", "time-late-morning", "time-afternoon",
    "time-late-afternoon", "time-evening", "time-late-evening", "time-night",
    "time-late-night", "weather-alert", "weather-alert-day", "weather-alert-night",
    "wind-alert", "thermometer-alert", "uv-index-alert", "water-alert", "fire-alert",
    "avalanche-danger-alert", "tornado", "hurricane", "cyclone", "waterspout",
    "falling-rocks-alert",
    # la bussola, spedita fino al 17 ott 2026 per la riga «La mia posizione» del foglio
    # Luoghi: il suo cerchio e' inchiostro scuro e sul foglio scuro spariva, lasciando
    # due aghi. Quella riga prende ora il segnaposto che «la mia posizione» porta in
    # tutta l'app (l'intestazione di Oggi, la guida, i widget)
    "compass",
]

#: Le condizioni si muovono, e solo loro. `not-available` no: Meteocons lo disegna fermo,
#: ed e' la quantita' di movimento giusta per «non lo sappiamo».
ANIMATED = {n for n in SHIPPED
            if n.startswith(("clear-", "mostly-clear-", "partly-cloudy-", "overcast",
                             "fog-", "thunderstorms", "extreme-", "cloudy"))
            or n in ("drizzle", "rain", "sleet", "snow")}
