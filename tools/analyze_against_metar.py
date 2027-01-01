#!/usr/bin/env python3
"""Analisi della misura contro il cielo osservato (tools/measure_against_metar.py).

Risponde, ora per ora, a quanto le regole del motore e le loro varianti avrebbero detto il
vero, con la verita' presa da fuori dai modelli:

- **nebbia e foschia** contro la visibilita' e i fenomeni dei METAR;
- **il cielo** contro la radiazione solare vista dal satellite (il sole si vedeva o no);
- **la fase** (pioggia, neve, miste) contro i fenomeni dei METAR;
- **la nebbia senza la visibilita' di `best_match`** (14.2): le varianti della regola 5 per
  quando DWD toglie la visibilita' da ICON (30 nov 2026), che leggono solo il codice e
  l'umidita' propri e la visibilita' e l'umidita' dei testimoni; e **i doppioni**, le ore in
  cui la visibilita' di `best_match` e' quella di un testimone;
- **ICON-2I contro `best_match`, ICON-EU e ICON-D2** (14.4) sugli aeroporti italiani, per
  giorno di anticipo (il giorno 1 e' l'archivio, i giorni 2 e 3 le corse precedenti): errore
  medio della temperatura e CSI dell'ora bagnata contro il METAR, fase giusta, cielo giusto
  contro il satellite. Il criterio di decisione e' scritto in PLANNING.md, «14.4», prima dei
  numeri;
- **la concordanza dei modelli** (14.10): per aeroporto, giorno di calendario e giorno di
  anticipo 1-7, lo scarto fra `best_match` e i testimoni dell'app sulla massima e sul cielo,
  letto dalle corse intere per giorno di anticipo (Previous Runs API), contro l'errore che
  `best_match` ha poi fatto (METAR per la massima, satellite per il cielo): con quale soglia
  «i modelli non concordano» e' vera piu' di due volte su tre. Il criterio e' in PLANNING.md,
  «14.10», prima dei numeri;
- **le ore della frase del giorno aperto** (31 ott 2026): per giorno di anticipo 0-6, quanto
  spesso una corsa bagnata di `best_match` («dalle 17:00 alle 20:00») ha davvero qualcosa che
  cade nelle sue ore, contro le parti del giorno che tocca («nel pomeriggio»): fin dove la frase
  dice le ore. Il criterio e' in PLANNING.md, «La frase del giorno aperto», prima dei numeri;
- **la nebbia e la copertura** (16 nov 2026): sulle ore che il motore chiama nebbia (la regola
  5 com'e' nel codice, con la visibilita' propria e senza), quale copertura da' `best_match`,
  cioe' cosa ne direbbe il verdetto del Cielo, che legge la copertura e non lo stato; e, dove
  la copertura lascia il cielo aperto, cosa ha visto l'aeroporto. Nessun criterio di decisione
  prima dei numeri: la domanda era quanto spesso (PLANNING.md, «La misura: la nebbia contro
  la copertura»);
- **la nebbia dei due modelli** (17 nov 2026): la regola 5 com'e' nel codice da quel giorno,
  che non legge la visibilita' di `best_match`, contro quella che sostituisce (con la
  visibilita' di ICON e senza), le sue varianti, la griglia delle soglie, i giorni 4-7 senza
  KNMI e DMI, e l'errore della media dell'umidita' contro il METAR (PLANNING.md, «La nebbia:
  due modelli»);
- **il velato** (17 nov 2026): le ore che la regola 6 chiamava «Sereno» o «Quasi sereno» sotto
  una copertura dell'80% o piu', che dal 17 nov 2026 sono «Velato», contro il satellite: quante
  sono, e se il sole c'era (PLANNING.md, «Velato: il passo, pronto da eseguire»);
- **i pericoli del provider** (17 nov 2026): il temporale della regola 1 e il gelicidio della
  regola 2, che passano il codice del provider, contro i TS, i VCTS, gli FZRA e gli FZDZ dei
  METAR, ora per ora e, per il temporale, giorno per giorno; con le varianti che una regola
  diversa sarebbe (un'altra soglia di probabilita', la CAPE, il potenziale di fulmini di
  ICON-D2, il gelicidio dedotto dal liquido sotto zero). I file sono quelli di
  `tools/measure_hazards.py`, che hanno le grandezze convettive, e gli archivi `metar-*`, che
  non le hanno (PLANNING.md, «La review del motore, punto 4»). Dal 19 nov 2026 (Fase 17.4)
  anche **il temporale possibile del giorno** (`PossibleStorm` nell'app): il codice, e nei
  giorni in cui tace la CAPE, per giorno UTC e per zona (la tabella del punto 3 di PLANNING,
  «Fase 17»), per soglia, sul giorno del luogo come lo conta l'app, e quanto spesso il
  temporale cade nella parte del giorno detta (tzdata serve a `zoneinfo` su Windows);
- **i rovesci** (19 nov 2026, Fase 17.6): sulle ore che la regola 3 chiama pioggia e che
  l'aeroporto ha visto bagnate, quando la pioggia e' un rovescio contro gli SH e i TS dei METAR:
  la regola di `showers` (fino a quel giorno), la CAPE, la forma dell'episodio e le loro
  combinazioni, per fetta e per stagione, con e senza le ore di temporale; in fondo la tavola
  della decisione (PLANNING, «17.6»).
- **i rovesci possibili** (6 dic 2026): sulle ore che la regola 3 chiama pioggia, quanto spesso
  l'aeroporto vede qualcosa cadere nell'ora, per classe: i rovesci deboli (la regola dei rovesci
  dell'app, sotto il 60% e sotto 2,5 mm), gli altri rovesci, la pioggia che non e' un rovescio
  sotto il 60% e sotto 1 mm, e le ore che la regola 4 chiama «Pioggia possibile»; per fetta e
  per stagione, solo in Europa, dove i METAR sono due l'ora (fuori sono uno, e un rovescio breve
  lo vedono ancora meno). Poi i giorni che i rovesci deboli da soli fanno «Rovesci» (1 mm o tre
  ore, la soglia di DayLabel): se e' piovuto quel giorno, sul giorno del luogo. Il limite e'
  detto: due istantanee l'ora vedono meno un rovescio di dieci minuti che una pioggia di un'ora,
  e il confronto vale fra classi misurate nello stesso modo (PLANNING, «I rovesci possibili»).

- **il piano della review della frase** (13 dic 2026): `--sentence-plan`, l'ombrello sulla
  finestra, la nebbia che si alza, il periodo asciutto per anticipo, la scala e la distanza, la
  pioggia su suolo gelato, l'inizio della nebbia, l'ora della minima di una notte di gelo, e con i
  dati del runner il periodo asciutto sull'accordo dei testimoni (PLANNING.md, «Il piano della
  review della frase: le misure», «… la sessione sul runner»); `--nowcast-timing`, il quarto d'ora
  contro i METAR, sui quarti di `measure_against_metar.py --add-quarters`.

- **la media dei modelli nei numeri e nel cielo** (22 nov 2026, Fase 18): `--blend`, la
  temperatura di `best_match`, di IFS, di UKMO, della media dei tre (un testimone che e'
  `best_match` stesso, `same_model`, fuori) e delle tre rampe del peso, per giorno di anticipo
  1-7 e per gruppo, contro il METAR; massima e minima del giorno; quanto cambia la stessa ora
  da una corsa alla successiva; il criterio di 18.2. `--sky-blend`, il cielo dalla luce degli
  strati di ogni modello e degli strati medi contro il satellite al giorno 1, i giorni 1-7
  sulla copertura totale, la copertura contro le okta dei METAR, la quota di «Velato»; il
  criterio di 18.3. I criteri sono in PLANNING.md, «Fase 18», «I criteri, scritti prima
  dell'estate», e decidono sull'estate 2026: su ogni altro periodo il verdetto si stampa e
  non decide.

Dal 19 nov 2026 i rovesci e il temporale possibile del giorno stampano, accanto al CSI, l'HSS
(Heidke), il bias e il CSI di «sempre», cioe' la frequenza dell'evento: il CSI non conta i «no»
giusti, e dove l'evento e' frequente dirlo sempre ha gia' un CSI alto (PLANNING, «La misura
dei rovesci con l'HSS»).

Le ore sono quelle dell'app (WeatherReportMapper.rows): la riga i prende gli istanti
(visibilita', nuvole, umidita') dallo slot i e i valori d'intervallo (quantita', neve) dallo
slot i+1, che e' l'ora i..i+1. Il METAR della riga e' quello piu' vicino all'istante i (entro
30 minuti); il satellite e' lo slot i+1, la media dell'ora i..i+1.

Limiti, detti subito: l'archivio delle previsioni e' fatto delle prime ore di ogni corsa (e'
la previsione del giorno 1, non del giorno 5; i giorni 2 e 3 ci sono solo per l'Italia, da
14.4, e le corse dei giorni 1-7 di `best_match` e dei testimoni, da 14.10, hanno la temperatura
e la copertura totale soltanto); la probabilita' di precipitazione c'e' solo per `best_match`, e la regola del 20% non
si puo' rifare per gli altri modelli; un aeroporto non e' un centro citta'.

    python tools/analyze_against_metar.py tools/measurements/metar-*.json.gz   # uno o piu' periodi, sommati
    python tools/analyze_against_metar.py --wet-timing tools/measurements/metar-*.json.gz   # solo la frase del giorno
    python tools/analyze_against_metar.py --fog-cover tools/measurements/metar-*.json.gz    # solo la nebbia e la copertura
    python tools/analyze_against_metar.py --fog-votes tools/measurements/metar-*.json.gz    # solo la nebbia dei due modelli
    python tools/analyze_against_metar.py --veiled tools/measurements/metar-*.json.gz       # solo il velato
    python tools/analyze_against_metar.py --hazards tools/measurements/hazards-*.json.gz tools/measurements/metar-2025-*.json.gz   # solo temporale e gelicidio
    python tools/analyze_against_metar.py --showers tools/measurements/hazards-*.json.gz   # solo i rovesci
    python tools/analyze_against_metar.py --possible-showers tools/measurements/hazards-*.json.gz   # i rovesci possibili
    python tools/analyze_against_metar.py --blend tools/measurements/metar-*.json.gz        # la temperatura della media (18.2)
    python tools/analyze_against_metar.py --sky-blend tools/measurements/metar-*.json.gz    # il cielo della media (18.3)
    python tools/analyze_against_metar.py --sky-ties tools/measurements/metar-*.json.gz     # il pareggio delle parti del giorno
    python tools/analyze_against_metar.py --frost-ladder tools/measurements/metar-2025-*.json.gz   # il gelo della sera e quel che copre
    python tools/analyze_against_metar.py --early-fog tools/measurements/metar-*.json.gz    # la nebbia del primo mattino nella frase del giorno
    python tools/analyze_against_metar.py --hazard-hours tools/measurements/metar-*.json.gz # un'ora sola di pericolo e il giorno
    python tools/analyze_against_metar.py --current tools/measurements/current-radar.json.gz tools/measurements/current-models.json.gz 2026-12-01   # i voti e la temperatura, solo dai modelli in uso
    python tools/analyze_against_metar.py --opera tools/measurements/opera-radar.json.gz tools/measurements/opera-models.json.gz   # il radar europeo, fuori d'Italia
"""

import bisect
import collections
import datetime as dt
import gzip
import json
import math
import random
import sys

FOG_M = 1000.0
MIST_M = 5000.0
MEASURABLE_MM = 0.1
SNOW_CM_PER_MM = 0.7
WITNESSES = ["ecmwf_ifs", "ukmo_global_deterministic_10km", "gfs_global"]
PRECIP_TOKENS = ("DZ", "RA", "SN", "SG", "PL", "GR", "GS", "UP")


# ----------------------------------------------------------------------------- osservazioni

def parse_time(s):
    return dt.datetime.strptime(s, "%Y-%m-%d %H:%M")


def number(s):
    return None if s in (None, "", "null", "M") else float(s)


def observations(metar):
    """The reports as (time, record), sorted."""
    out = []
    for r in metar:
        wx = (r.get("wxcodes") or "")
        wx = "" if wx == "null" else wx
        tokens = [t for t in wx.split() if not t.startswith("VC") and not t.startswith("RE")]
        vis_mi = number(r.get("vsby"))
        temp_f = number(r.get("tmpf"))
        precip = any(p in t for t in tokens for p in PRECIP_TOKENS)
        snow = any(("SN" in t or "SG" in t) for t in tokens)
        rain = any(("RA" in t or "DZ" in t) for t in tokens)
        fog_code = any("FG" in t and not t.startswith(("MI", "BC", "PR")) for t in tokens)
        out.append((parse_time(r["valid"]), {
            "vis": None if vis_mi is None else vis_mi * 1609.344,
            "temp_c": None if temp_f is None else (temp_f - 32) * 5 / 9,
            "precip": precip, "snow": snow, "rain": rain, "fog_code": fog_code, "wx": wx,
        }))
    out.sort(key=lambda x: x[0])
    return out


def nearest(obs, at):
    """The report nearest to [at] within 30 minutes, or None."""
    lo, hi = 0, len(obs)
    while lo < hi:
        mid = (lo + hi) // 2
        if obs[mid][0] < at:
            lo = mid + 1
        else:
            hi = mid
    best = None
    for k in (lo - 1, lo):
        if 0 <= k < len(obs):
            gap = abs((obs[k][0] - at).total_seconds())
            if gap <= 1800 and (best is None or gap < best[0]):
                best = (gap, obs[k][1])
    return best[1] if best else None


def observed_class(o):
    """fog, mist, precip, clear-air or None (no usable report)."""
    if o is None:
        return None
    if o["precip"]:
        return "precip"
    if (o["vis"] is not None and o["vis"] < FOG_M) or o["fog_code"]:
        return "fog"
    if o["vis"] is not None and o["vis"] < MIST_M:
        return "mist"
    if o["vis"] is None:
        return None
    return "clear"


def observed_phase(o):
    if o is None or not o["precip"]:
        return None
    if o["snow"] and o["rain"]:
        return "mixed"
    if o["snow"]:
        return "snow"
    if o["rain"]:
        return "rain"
    return None


# ------------------------------------------------------------------------------ satellite

def cos_zenith(lat, lon, at):
    """NOAA's solar position, good to a fraction of a degree: enough for a clear-sky ratio."""
    doy = at.timetuple().tm_yday
    hour = at.hour + at.minute / 60
    g = 2 * math.pi / 365 * (doy - 1 + (hour - 12) / 24)
    decl = (0.006918 - 0.399912 * math.cos(g) + 0.070257 * math.sin(g) - 0.006758 * math.cos(2 * g)
            + 0.000907 * math.sin(2 * g) - 0.002697 * math.cos(3 * g) + 0.00148 * math.sin(3 * g))
    eqtime = 229.18 * (0.000075 + 0.001868 * math.cos(g) - 0.032077 * math.sin(g)
                       - 0.014615 * math.cos(2 * g) - 0.040849 * math.sin(2 * g))
    solar_min = hour * 60 + eqtime + 4 * lon
    ha = math.radians(solar_min / 4 - 180)
    phi = math.radians(lat)
    return math.sin(phi) * math.sin(decl) + math.cos(phi) * math.cos(decl) * math.cos(ha)


def clearness(lat, lon, slot_time, ghi):
    """Measured over clear-sky (Haurwitz) for the hour that ENDS at [slot_time]; None when the
    sun is under 15 degrees for that hour, where the ratio stops meaning anything."""
    if ghi is None:
        return None
    mid = slot_time - dt.timedelta(minutes=30)
    cz = cos_zenith(lat, lon, mid)
    if cz < math.sin(math.radians(15)):
        return None
    clear = 1098 * cz * math.exp(-0.057 / cz)
    return ghi / clear


def seen_sky(k):
    """The sky as a person saw it: sun, some sun, no sun. The thresholds are the usual ones of
    the clearness index (under 0.4 the sun's disc is gone, over 0.7 it dominates)."""
    if k is None:
        return None
    return "sunny" if k >= 0.7 else "partly" if k >= 0.4 else "cloudy"


# ----------------------------------------------------------------------------------- modelli

class Series:
    def __init__(self, hourly, model):
        self.h = hourly
        self.m = model

    def __call__(self, var, i):
        xs = self.h.get(f"{var}_{self.m}")
        if xs is None or not (0 <= i < len(xs)):
            return None
        return xs[i]

    def has(self, var):
        xs = self.h.get(f"{var}_{self.m}")
        return xs is not None and any(x is not None for x in xs)


def low(s, i, limit):
    v = s("visibility", i)
    return v is not None and v <= limit


def persists(s, i, limit):
    return low(s, i, limit) and (low(s, i - 1, limit) or low(s, i + 1, limit))


def wet(s, i):
    mm = s("precipitation", i + 1)
    return mm is not None and mm >= MEASURABLE_MM - 1e-9


def code_fog(s, i):
    return s("weather_code", i) in (45, 48)


def engine_fog(s, i):
    """Rule 5 as the engine has it today: kept where the code says fog and the visibility
    agrees, invented where it persists into a neighbouring hour."""
    return low(s, i, FOG_M) and (code_fog(s, i) or persists(s, i, FOG_M))


def humid(s, i, rh_min):
    rh = s("relative_humidity_2m", i)
    return rh is not None and rh >= rh_min


def confirmed(best, witnesses, i, witness_rh=97, own_rh=97, share=0.0, own_always=False):
    """The app's fog confirmation (`WeatherStateEngine.fogConfirmed`): with witnesses that
    have a visibility or a humidity, more than [share] of them (and at least one) see fog,
    under 1 km or at witness_rh; without them, the hour's own humidity at own_rh; with
    neither, nothing contradicts. [own_always]: the own humidity is asked in every case."""
    rh = best("relative_humidity_2m", i)
    if own_always and rh is not None and rh < own_rh:
        return False
    voters = [w for w in witnesses
              if w("visibility", i) is not None or w("relative_humidity_2m", i) is not None]
    if voters:
        yes = sum(low(w, i, FOG_M) or humid(w, i, witness_rh) for w in voters)
        return yes >= 1 and yes / len(voters) > share
    return True if rh is None else rh >= own_rh


def phase(s, i):
    mm = s("precipitation", i + 1)
    sn = s("snowfall", i + 1)
    if mm is None or mm < MEASURABLE_MM - 1e-9 or sn is None:
        return None
    snow_water = sn / SNOW_CM_PER_MM
    liquid = max(0.0, mm - snow_water)
    if liquid >= MEASURABLE_MM and snow_water >= MEASURABLE_MM:
        return "mixed"
    return "snow" if snow_water > liquid else "rain"


def same_model(a, b, i, reach=6, min_hours=6):
    """b is a copy of a around hour i: the temperature within 0.05 °C and the cloud within
    0.5% in every hour of reach either side that has both. The app's own test
    (`Witnesses.copies` in the mapper), so the measure scores what the app will do."""
    hours = 0
    for k in range(i - reach, i + reach + 1):
        t, c, bt, bc = b("temperature_2m", k), b("cloud_cover", k), a("temperature_2m", k), a("cloud_cover", k)
        if None in (t, c, bt, bc):
            continue
        if abs(t - bt) > 0.05 or abs(c - bc) > 0.5:
            return False
        hours += 1
    return hours >= min_hours


def sky_bucket(cc):
    """The engine's sky, folded to what a person sees: clear and mainly clear are sun, partly
    cloudy is some sun, overcast is none."""
    if cc is None:
        return None
    return "sunny" if cc < 50 else "partly" if cc < 80 else "cloudy"


def combined(l, m, h=None, high_weight=0.0):
    """Cover of layers seen together, random overlap: 1 − Π(1 − f)."""
    if l is None or m is None:
        return None
    clear = (1 - l / 100) * (1 - m / 100)
    if h is not None and high_weight:
        clear *= 1 - high_weight * h / 100
    return 100 * (1 - clear)


def opacity(l, m, h):
    """The share of the sun's light the hour's cloud takes, as the app's sky canvas already
    draws it (`cloudOpacity`, 16 ott 2026): a low layer in full, a middle one at 0.8 of its
    share, a high one at 0.3, combined like the cover."""
    if l is None or m is None or h is None:
        return None
    return 100 * (1 - (1 - l / 100) * (1 - 0.8 * m / 100) * (1 - 0.3 * h / 100))


# ------------------------------------------------------------------------------------ pioggia

def wet_seen(obs, start):
    """Precipitation in the hour that starts at [start]: any report inside it with a
    phenomenon falling at the station (not «in the vicinity», not «recent»)."""
    end = start + dt.timedelta(hours=1)
    reports = [o for t, o in obs if start <= t < end]
    if not reports:
        return None
    return any(o["precip"] for o in reports)


def liquid_rate(s, i):
    mm, sn = s("precipitation", i + 1), s("snowfall", i + 1)
    if mm is None:
        return None
    return max(0.0, mm - (sn or 0.0) / SNOW_CM_PER_MM)


def drizzle_like(s, i):
    """The engine's drizzle: measurable, liquid, under 0.5 mm/h, not convective."""
    mm = s("precipitation", i + 1)
    if mm is None or mm < MEASURABLE_MM - 1e-9:
        return False
    liquid = liquid_rate(s, i)
    showers = s("showers", i + 1) or 0.0
    return liquid >= (mm - liquid) and liquid < 0.5 and min(showers, liquid) < liquid / 2


def improver_drizzle(s, i):
    """IMPROVER's extra condition for drizzle: a visibility under 5 km or a low deck."""
    v, low_cc = s("visibility", i), s("cloud_cover_low", i)
    return (v is not None and v < MIST_M) or (low_cc is not None and low_cc >= 85)


def rain_report(data):
    """When does the app call an hour wet, against the METARs of that hour."""
    scores = collections.OrderedDict()
    likely = collections.Counter()
    drizzle = collections.Counter()
    stations = 0
    for st in data["stations"]:
        prob = (st.get("probability") or {}).get("hourly", {})
        pop_by_time = dict(zip(prob.get("time", []), prob.get("precipitation_probability", [])))
        if not pop_by_time:
            continue
        stations += 1
        h = st["forecast"]["hourly"]
        times = [dt.datetime.strptime(t, "%Y-%m-%dT%H:%M") for t in h["time"]]
        obs = observations(st["metar"])
        best = Series(h, "best_match")
        for i in range(len(times) - 1):
            seen = wet_seen(obs, times[i])
            mm = best("precipitation", i + 1)
            pop = pop_by_time.get(h["time"][i + 1])
            if seen is None or mm is None or pop is None:
                continue
            measurable = mm >= MEASURABLE_MM - 1e-9

            def add(name, said):
                scores.setdefault(name, Score()).add(said, seen)

            for floor in (0, 10, 20, 30, 40, 50):
                add(f"quantità ≥ 0,1 mm e probabilità ≥ {floor}%", measurable and pop >= floor)
            for floor in (30, 40, 50, 60):
                add(f"solo probabilità ≥ {floor}% (come IMPROVER)", pop >= floor)
            add("quantità ≥ 0,2 mm e probabilità ≥ 20%", mm >= 0.2 - 1e-9 and pop >= 20)
            add("motore attuale + pioviggine come IMPROVER",
                measurable and pop >= 20 and (not drizzle_like(best, i) or improver_drizzle(best, i)))
            if not measurable and pop >= 60:
                likely["ore"] += 1
                likely["bagnate"] += seen
            if measurable and pop >= 20 and drizzle_like(best, i):
                key = "con la condizione" if improver_drizzle(best, i) else "senza la condizione"
                drizzle[f"{key}: ore"] += 1
                drizzle[f"{key}: bagnate"] += seen
    if not stations:
        print("PIOGGIA: nessun aeroporto ha la probabilità (measure_against_metar.py --add-probability)\n")
        return
    print(f"PIOGGIA contro i METAR dell'ora, {stations} aeroporti")
    for name, sc in scores.items():
        print(sc.row(name).replace(" (di cui su aria limpida   0)", ""))
    if likely["ore"]:
        print(f"  «probabile» (niente di misurabile, ≥ 60%): {likely['ore']} ore, "
              f"bagnate {likely['bagnate'] / likely['ore']:.0%}")
    for key in ("con la condizione", "senza la condizione"):
        n = drizzle[f"{key}: ore"]
        if n:
            print(f"  pioviggine del motore {key} di IMPROVER: {n} ore, bagnate {drizzle[f'{key}: bagnate'] / n:.0%}")
    print()


# --------------------------------------------------- la nebbia senza la visibilità propria

# The Po valley, the fog that opened the measurement: scored apart (14.2).
PO_VALLEY = {"LIML", "LIMC", "LIME", "LIMF", "LIPX", "LIPE", "LIPZ"}
IFS, UKMO, GFS = "ecmwf_ifs", "ukmo_global_deterministic_10km", "gfs_global"
KNMI, DMI = "knmi_harmonie_arome_europe", "dmi_harmonie_arome_europe"
SHORT = {IFS: "IFS", UKMO: "UKMO", GFS: "GFS", KNMI: "KNMI", DMI: "DMI", "icon_eu": "ICON-EU",
         "icon_global": "ICON", "best_match": "best_match", "icon_d2": "ICON-D2"}

# The rows of the per-airport table: the reference, what rule 4 would do, and the candidates.
KEY_VARIANTS = [
    "oggi (visibilità propria + um. ≥ 95 + 1 testimone IFS/UKMO/GFS)",
    "(i) solo il codice del provider",
    "(ii) um. propria ≥ 95 + 1 testimone IFS/UKMO/GFS",
    "(iii) IFS ≤ 1 km e (codice o persistente), um. ≥ 95, + 1 altro IFS/UKMO/KNMI",
    "(iii) min(IFS/UKMO/GFS) ≤ 1 km e (codice o persistente), um. ≥ 95, + 2 testimoni",
    "(iii) min(IFS/UKMO/KNMI/DMI) ≤ 1 km e (codice o persistente), um. ≥ 95, + 2 testimoni",
    "(iii) min(IFS/UKMO/KNMI/DMI) ≤ 1 km e (codice o persistente), um. ≥ 97, + 2 testimoni",
    "(iv) IFS al posto della propria, regola di oggi, IFS vota (si conferma da sé)",
    "(iv) IFS al posto della propria, regola di oggi, IFS non vota",
]


class MinSeries:
    """The lowest visibility the witnesses forecast for each hour: the vote's visibility
    when no single model lends it."""

    def __init__(self, series):
        self.s = series
        self.m = "min(" + "/".join(SHORT[x.m] for x in series) + ")"

    def __call__(self, var, i):
        if var != "visibility":
            return None
        xs = [s("visibility", i) for s in self.s]
        xs = [x for x in xs if x is not None]
        return min(xs) if xs else None


class Split:
    """A Score for the whole, and one per period, per group and per airport."""

    def __init__(self):
        self.by = collections.OrderedDict()

    def add(self, said, seen, gross, keys):
        for k in keys:
            self.by.setdefault(k, Score()).add(said, seen, gross)


def sees_fog(w, i, rh_min=97):
    """The witness' vote of today's rule: under 1 km, or its air at rh_min."""
    return low(w, i, FOG_M) or humid(w, i, rh_min)


def one_agrees(ws, i, rh_min=97):
    return any(sees_fog(w, i, rh_min) for w in ws
               if w("visibility", i) is not None or w("relative_humidity_2m", i) is not None)


def n_agree(ws, i, rh_min=97):
    return sum(sees_fog(w, i, rh_min) for w in ws)


def lent_fog(lender, best, i, with_code=True):
    """Rule 5's shape with a lent visibility: under 1 km on the lender's series, kept by the
    own code or by persistence on the same series."""
    if not low(lender, i, FOG_M):
        return False
    return (with_code and code_fog(best, i)) or persists(lender, i, FOG_M)


def fog_without_own_visibility(data):
    """Rule 5 for December (PLANNING, Fase 14, step 14.2): `best_match`'s visibility is not
    read at all, as it will not be there once DWD drops it from ICON, and every variant is
    scored on what remains, the own code and humidity and the witnesses' visibility and
    humidity. Reported whole, per period, with the Po valley apart, and per airport."""
    split = collections.OrderedDict()
    seen_hours = collections.Counter()
    observed = collections.Counter()

    def score(name):
        return split.setdefault(name, Split())

    for st in data["stations"]:
        h = st["forecast"]["hourly"]
        times = [dt.datetime.strptime(t, "%Y-%m-%dT%H:%M") for t in h["time"]]
        obs = observations(st["metar"])
        best = Series(h, "best_match")
        models = {m: Series(h, m) for m in (IFS, UKMO, GFS, KNMI, DMI)}
        has = {m for m, s in models.items() if s.has("visibility") or s.has("relative_humidity_2m")}
        group = "pianura padana" if st["icao"] in PO_VALLEY else "altrove"
        keys = [("tutto",), ("periodo", st["period"]), ("gruppo", group), ("aeroporto", st["icao"])]

        for i in range(1, len(times) - 1):
            o = nearest(obs, times[i])
            seen = observed_class(o)
            if seen is None or seen == "precip" or wet(best, i):
                continue
            is_fog = seen == "fog"
            clear_air = o["vis"] is not None and o["vis"] >= MIST_M
            seen_hours[("tutto",)] += 1
            seen_hours[("periodo", st["period"])] += 1
            seen_hours[("gruppo", group)] += 1
            observed[st["icao"]] += is_fog
            # The witnesses of the hour, as the mapper keeps them: not a copy of best_match.
            w = {m: s for m, s in models.items() if m in has and not same_model(best, s, i)}
            sets = {
                "IFS/UKMO/GFS": [w[m] for m in (IFS, UKMO, GFS) if m in w],
                "IFS/UKMO/GFS/KNMI": [w[m] for m in (IFS, UKMO, GFS, KNMI) if m in w],
                "IFS/UKMO/KNMI": [w[m] for m in (IFS, UKMO, KNMI) if m in w],
                "IFS/UKMO/KNMI/DMI": [w[m] for m in (IFS, UKMO, KNMI, DMI) if m in w],
                "IFS/UKMO/DMI": [w[m] for m in (IFS, UKMO, DMI) if m in w],
            }

            def add(name, said):
                score(name).add(said, is_fog, clear_air, keys)

            # The reference: today's engine, with its own visibility.
            add(KEY_VARIANTS[0], engine_fog(best, i)
                and confirmed(best, sets["IFS/UKMO/GFS"], i, 97, 95, 0.0, own_always=True))
            # (i) The code alone: rule 4 of STATES §4 with a null visibility.
            add(KEY_VARIANTS[1], code_fog(best, i))
            add("(i) il codice + um. propria ≥ 95", code_fog(best, i) and humid(best, i, 95))
            add("(i) il codice + um. propria ≥ 95 + 1 testimone IFS/UKMO/GFS",
                code_fog(best, i) and humid(best, i, 95) and one_agrees(sets["IFS/UKMO/GFS"], i))
            # (ii) Humidity and a witness, no visibility of any kind on the own side.
            for label, ws in sets.items():
                for rh in (95, 97):
                    add(f"(ii) um. propria ≥ {rh} + 1 testimone {label}", humid(best, i, rh) and one_agrees(ws, i))
                add(f"(ii) um. propria ≥ 95 + 2 testimoni {label}", humid(best, i, 95) and n_agree(ws, i) >= 2)
            # Each witness' visibility alone, persistent: which one lends best, and whether
            # GFS's visibility means anything.
            for m in (IFS, UKMO, GFS, KNMI, DMI):
                if m in w:
                    add(f"{SHORT[m]} ≤ 1 km persistente, da solo", persists(w[m], i, FOG_M))
            # (iii) Persistence on a lent visibility, with the own humidity, with and
            # without another witness.
            lenders = [(SHORT[m], w[m]) for m in (IFS, UKMO, KNMI) if m in w]
            for label in ("IFS/UKMO/GFS", "IFS/UKMO/KNMI", "IFS/UKMO/DMI", "IFS/UKMO/KNMI/DMI", "IFS/UKMO/GFS/KNMI"):
                lenders.append((f"min({label})", MinSeries(sets[label])))
            for label, lender in lenders:
                for rh in (95, 97):
                    for with_code, how in ((True, "codice o persistente"), (False, "persistente")):
                        fog = lent_fog(lender, best, i, with_code) and humid(best, i, rh)
                        add(f"(iii) {label} ≤ 1 km e ({how}), um. ≥ {rh}", fog)
                        if label.startswith("min"):
                            inner = sets[label[4:-1]]
                            add(f"(iii) {label} ≤ 1 km e ({how}), um. ≥ {rh}, + 2 testimoni",
                                fog and n_agree(inner, i) >= 2)
                        else:
                            for others_label in ("IFS/UKMO/GFS", "IFS/UKMO/KNMI"):
                                others = [x for x in sets[others_label] if x is not lender]
                                add(f"(iii) {label} ≤ 1 km e ({how}), um. ≥ {rh}, + 1 altro {others_label}",
                                    fog and one_agrees(others, i))
            # (iv) IFS's visibility in place of the own one, with today's rule as it is:
            # Open-Meteo's fill, which the mapper does not recognise, so IFS also votes.
            if IFS in w:
                ifs = w[IFS]
                base = lent_fog(ifs, best, i, True)
                add(KEY_VARIANTS[7], base and confirmed(best, sets["IFS/UKMO/GFS"], i, 97, 95, 0.0, own_always=True))
                add(KEY_VARIANTS[8], base and confirmed(best, [x for x in sets["IFS/UKMO/GFS"] if x is not ifs],
                                                        i, 97, 95, 0.0, own_always=True))
                add("(iv) IFS al posto della propria, regola di oggi, IFS non vota, + KNMI al posto di GFS",
                    base and confirmed(best, [x for x in sets["IFS/UKMO/KNMI"] if x is not ifs],
                                       i, 97, 95, 0.0, own_always=True))
                add("(iv) IFS al posto della propria, regola di oggi, nessun testimone (solo um. ≥ 95)",
                    base and humid(best, i, 95))

    def table(key, title):
        n = seen_hours[key]
        fog_n = split[KEY_VARIANTS[1]].by[key]
        print(f"\n{title}: {n} ore asciutte con METAR, {fog_n.hit + fog_n.miss} di nebbia")
        for name, sp in split.items():
            if key in sp.by:
                print(sp.by[key].row(name))

    print("\nNEBBIA SENZA LA VISIBILITÀ DI best_match (14.2): la regola 5 di dicembre")
    print("  (nessuna variante legge visibility_best_match, salvo «oggi», il riferimento)")
    table(("tutto",), "Tutto")
    for key in sorted(k for k in seen_hours if k[0] == "periodo"):
        table(key, f"Periodo {key[1]}")
    for key in (("gruppo", "pianura padana"), ("gruppo", "altrove")):
        table(key, key[1].capitalize())

    print("\n  per aeroporto: ore di nebbia osservate, poi «dette/prese» per variante")
    for k, name in enumerate(KEY_VARIANTS):
        print(f"    [{k}] {name}")
    print(f"  {'ICAO':<6}{'viste':>6}" + "".join(f"{'[' + str(k) + ']':>12}" for k in range(len(KEY_VARIANTS))))
    for icao in sorted(observed):
        key = ("aeroporto", icao)
        cells = []
        for name in KEY_VARIANTS:
            s = split[name].by.get(key) if name in split else None
            cells.append("—" if s is None else f"{s.hit + s.false}/{s.hit}")
        print(f"  {icao:<6}{observed[icao]:>6}" + "".join(f"{c:>12}" for c in cells))


def duplicate_report(data):
    """How often `best_match`'s visibility is a witness' own, hour by hour, against how often
    the mapper's test (temperature and cloud, `same_model`) recognises that witness as
    `best_match`: the hours in the first column and not in the second are the fill the vote
    would count twice (PLANNING, 14.1: Marseille's visibility is IFS's under AROME's
    temperature; Italy's will be from 30 Nov 2026)."""
    models = [IFS, UKMO, GFS, "icon_eu", KNMI, DMI]
    print("\nDOPPIONI: ore in cui la visibilità di best_match è identica a quella di un testimone")
    print("  (vis=: visibilità uguale; T&nubi: riconosciuto dal mapper; vis sola: uguale e non riconosciuto)")
    print(f"  {'ICAO':<6}{'periodo':<24}{'ore':>6}" + "".join(f"{SHORT[m]:>22}" for m in models))
    totals = collections.Counter()
    for st in data["stations"]:
        h = st["forecast"]["hourly"]
        best = Series(h, "best_match")
        n = len(h["time"])
        cells = []
        for m in models:
            w = Series(h, m)
            if not w.has("visibility"):
                cells.append("—")
                continue
            vis_eq = same = vis_only = 0
            for i in range(n):
                a, b = best("visibility", i), w("visibility", i)
                if a is None or b is None:
                    continue
                eq = abs(a - b) < 0.5
                sm = same_model(best, w, i)
                vis_eq += eq
                same += sm
                vis_only += eq and not sm
            totals[(m, "vis")] += vis_eq
            totals[(m, "same")] += same
            totals[(m, "only")] += vis_only
            cells.append(f"{vis_eq}/{same}/{vis_only}")
        print(f"  {st['icao']:<6}{st['period']:<24}{n:>6}" + "".join(f"{c:>22}" for c in cells))
    print(f"  {'tutti':<30}{'':>6}" + "".join(
        f"{totals[(m, 'vis')]}/{totals[(m, 'same')]}/{totals[(m, 'only')]:>0}".rjust(22) for m in models))
    both = equal = same = 0
    for st in data["stations"]:
        h = st["forecast"]["hourly"]
        k, d = Series(h, KNMI), Series(h, DMI)
        if not (k.has("visibility") and d.has("visibility")):
            continue
        for i in range(len(h["time"])):
            a, b = k("visibility", i), d("visibility", i)
            if a is None or b is None:
                continue
            both += 1
            equal += abs(a - b) < 0.5
            same += same_model(k, d, i)
    if both:
        print(f"  KNMI e DMI HARMONIE Europe: visibilità uguale in {equal} ore su {both} ({equal / both:.0%}), "
              f"stesso modello per il mapper in {same} ({same / both:.0%})")


# ------------------------------------------------------------------- ICON-2I in Italia (14.4)

ICON_2I = "italia_meteo_arpae_icon_2i"
LEAD_MODELS = ["best_match", "icon_eu", "icon_d2", ICON_2I]
LEAD_SHORT = {"best_match": "best_match", "icon_eu": "ICON-EU", "icon_d2": "ICON-D2", ICON_2I: "ICON-2I"}
# The south: the Italian airports where the probe of 27 Oct 2026 finds no ICON-D2 in
# best_match (Rome, Naples, Bari, Palermo, Cagliari) and Catania, south-east of Palermo. The
# north is the Po valley, where best_match is ICON-D2 on days 1-2 and ICON-EU from day 3.
ITALY_SOUTH = {"LIRF", "LIRN", "LIBD", "LICC", "LICJ", "LIEE"}
ITALY_NORTH = PO_VALLEY
# The decision's margins (PLANNING, 14.4, written before the numbers): ICON-2I enters where it
# beats best_match on the wet hour AND on the temperature, in both periods, by at least this.
CSI_MARGIN = 0.02
MAE_MARGIN_C = 0.2
MIN_WET_SEEN = 30


class Tally:
    """One cell of the comparison: the temperature's absolute error, the wet hour's score,
    the phase and the sky as right/total."""

    def __init__(self):
        self.t_err = 0.0
        self.t_n = 0
        self.wet = Score()
        self.phase_n = self.phase_ok = 0
        self.sky_n = self.sky_ok = 0

    @property
    def mae(self):
        return self.t_err / self.t_n if self.t_n else None

    @property
    def csi(self):
        w = self.wet
        return w.hit / (w.hit + w.miss + w.false) if w.hit + w.miss + w.false else None

    @property
    def wet_seen(self):
        return self.wet.hit + self.wet.miss

    def row(self, label):
        mae = "    —" if self.mae is None else f"{self.mae:5.2f}"
        csi = "   —" if self.csi is None else f"{self.csi:4.2f}"
        ph = "   —" if not self.phase_n else f"{self.phase_ok / self.phase_n:4.0%}"
        sky = "   —" if not self.sky_n else f"{self.sky_ok / self.sky_n:4.0%}"
        w = self.wet
        return (f"  {label:<22} T: ore {self.t_n:>5} MAE {mae} °C   bagnate: viste {self.wet_seen:>4} "
                f"dette {w.hit + w.false:>4} prese {w.hit:>4} false {w.false:>4} CSI {csi}   "
                f"fase {ph} su {self.phase_n:>3}   cielo {sky} su {self.sky_n:>4}")


def lead_series(st, day, model):
    """The model's series for the app's day [day]: the archive for day 1, the previous runs
    (24 and 48 hours before) for days 2 and 3. None when the station has no such column."""
    if day == 1:
        s = Series(st["forecast"]["hourly"], model)
    else:
        block = st.get("previous_runs")
        if not block:
            return None
        s = Series(block["hourly"], f"previous_day{day - 1}_{model}")
    return s if s.has("temperature_2m") or s.has("precipitation") else None


def icon_2i_report(data):
    """ICON-2I against best_match, ICON-EU and ICON-D2 on the Italian airports, per lead day,
    period, group and airport (PLANNING, 14.4). Every model is scored on the same hours: a
    row counts for the temperature when the METAR has one, for the wet hour when the METAR
    covers the hour, for the phase when both have precipitation, for the sky when the
    satellite sees the sun above 15° and the METAR saw neither precipitation nor fog (the
    hour's own forecast of rain is not a filter here, or the models would be scored on
    different hours)."""
    cells = collections.OrderedDict()
    stations = [st for st in data["stations"] if st["icao"].startswith("LI")]
    if not any(st.get("previous_runs") for st in stations) and not any(
            Series(st["forecast"]["hourly"], ICON_2I).has("temperature_2m") for st in stations):
        print("ICON-2I (14.4): nessun aeroporto ha le colonne di ICON-2I (measure_against_metar.py --add-models)\n")
        return

    def cell(*key):
        return cells.setdefault(key, Tally())

    for st in stations:
        group = "sud" if st["icao"] in ITALY_SOUTH else "nord" if st["icao"] in ITALY_NORTH else None
        if group is None:
            continue
        h = st["forecast"]["hourly"]
        times = [dt.datetime.strptime(t, "%Y-%m-%dT%H:%M") for t in h["time"]]
        obs = observations(st["metar"])
        sat = (st.get("satellite") or {}).get("hourly", {})
        sat_ghi = dict(zip(sat.get("time", []), sat.get("shortwave_radiation", [])))
        for day in (1, 2, 3):
            series = {m: lead_series(st, day, m) for m in LEAD_MODELS}
            series = {m: s for m, s in series.items() if s is not None}
            if ICON_2I not in series or "best_match" not in series:
                continue
            for i in range(1, len(times) - 1):
                o = nearest(obs, times[i])
                seen = observed_class(o)
                seen_wet = wet_seen(obs, times[i])
                ph_obs = observed_phase(o)
                slot = h["time"][i + 1]
                truth = seen_sky(clearness(st["lat"], st["lon"], times[i + 1], sat_ghi.get(slot)))
                sky_hour = truth is not None and seen not in ("precip", "fog")
                for m, s in series.items():
                    keys = [(m, day, "tutto", group), (m, day, st["period"], group),
                            (m, day, st["period"], st["icao"])]
                    t = s("temperature_2m", i)
                    mm = s("precipitation", i + 1)
                    said_phase = phase(s, i) if ph_obs is not None else None
                    if day == 1:
                        cc = opacity(*(s(v, i) for v in ("cloud_cover_low", "cloud_cover_mid", "cloud_cover_high")))
                    else:
                        cc = s("cloud_cover", i)
                    said_sky = sky_bucket(cc) if sky_hour else None
                    for key in keys:
                        c = cell(*key)
                        if o is not None and o["temp_c"] is not None and t is not None:
                            c.t_err += abs(t - o["temp_c"])
                            c.t_n += 1
                        if seen_wet is not None and mm is not None:
                            c.wet.add(mm >= MEASURABLE_MM - 1e-9, seen_wet)
                        if said_phase is not None:
                            c.phase_n += 1
                            c.phase_ok += said_phase == ph_obs
                        if said_sky is not None:
                            c.sky_n += 1
                            c.sky_ok += said_sky == truth

    periods = sorted({k[2] for k in cells if k[2] != "tutto"})
    print("ICON-2I CONTRO best_match, ICON-EU E ICON-D2 (14.4), aeroporti italiani")
    print("  giorno 1 = l'archivio; giorno 2 e 3 = le corse di 24 e 48 ore prima (Previous Runs API)")
    print("  T contro il METAR; ora bagnata ≥ 0,1 mm contro il METAR dell'ora, senza probabilità;")
    print("  fase dove METAR e modello hanno precipitazione; cielo contro il satellite (giorno 1 con gli")
    print("  strati, regola 6; giorni 2-3 con la copertura totale)")
    for group in ("sud", "nord"):
        for period in ["tutto"] + periods:
            title = "entrambi i periodi" if period == "tutto" else period
            print(f"\n  {group.upper()} — {title}")
            for day in (1, 2, 3):
                for m in LEAD_MODELS:
                    c = cells.get((m, day, period, group))
                    if c is not None:
                        print(c.row(f"giorno {day}  {LEAD_SHORT[m]}"))

    print("\n  per aeroporto (MAE °C / CSI), best_match → ICON-2I")
    header = f"  {'ICAO':<6}{'periodo':<24}" + "".join(f"{'giorno ' + str(d):>22}" for d in (1, 2, 3))
    print(header)
    for group in ("sud", "nord"):
        for icao in sorted(ITALY_SOUTH if group == "sud" else ITALY_NORTH):
            for period in periods:
                row = []
                for day in (1, 2, 3):
                    a, b = cells.get(("best_match", day, period, icao)), cells.get((ICON_2I, day, period, icao))
                    if a is None or b is None or a.mae is None or a.csi is None or b.csi is None:
                        row.append("—")
                        continue
                    row.append(f"{a.mae:.2f}/{a.csi:.2f} → {b.mae:.2f}/{b.csi:.2f}")
                if any(x != "—" for x in row):
                    print(f"  {icao:<6}{period:<24}" + "".join(f"{x:>22}" for x in row))

    # The decision, as written before the numbers: the south on days 1 and 2, the north on
    # day 3, against best_match, both margins, both periods, enough wet hours seen.
    print("\n  IL CRITERIO (PLANNING, 14.4): CSI + 0,02 e MAE − 0,2 °C contro best_match, in ogni periodo")
    verdicts = {}
    for group, days in (("sud", (1, 2)), ("nord", (3,))):
        for day in days:
            wins, thin = True, False
            for period in periods:
                a, b = cells.get(("best_match", day, period, group)), cells.get((ICON_2I, day, period, group))
                if a is None or b is None or a.csi is None or b.csi is None or a.mae is None or b.mae is None:
                    wins = False
                    print(f"    {group} giorno {day} {period}: cella vuota")
                    continue
                d_csi, d_mae = b.csi - a.csi, a.mae - b.mae
                ok = d_csi >= CSI_MARGIN and d_mae >= MAE_MARGIN_C
                thin = thin or min(a.wet_seen, b.wet_seen) < MIN_WET_SEEN
                wins = wins and ok
                print(f"    {group} giorno {day} {period}: ΔCSI {d_csi:+.3f} ΔMAE {d_mae:+.2f} °C "
                      f"(bagnate viste {b.wet_seen}) → {'vince' if ok else 'non vince'}")
            verdicts[(group, day)] = "non deciso (poche ore bagnate)" if wins and thin else "entra" if wins else "non entra"
    for (group, day), v in verdicts.items():
        print(f"  → ICON-2I al {group}, giorno {day}: {v}")
    print()


# ------------------------------------------------- la concordanza dei modelli (14.10)

# The witnesses 14.11 would read, the app's four (`OpenMeteoWitnessApi.MODELS`); from day 3
# only IFS and UKMO have a run (the two HARMONIE Europe run 60 hours, in the app too).
AGREE_WITNESSES = [IFS, UKMO, KNMI, DMI]
AGREE_DAYS = range(1, 8)
# "A large error" (PLANNING, 14.10, written before the numbers): the day's high 2 °C off,
# twice the threshold at which «What changed» told a revision (`ForecastDiff`, 1 °C; the
# section left the app on 23 nov 2026); 3 °C is printed beside it to read, never to decide. The sky's: best_match's bucket
# wrong in more than half of the day's measurable hours.
HIGH_ERROR_C = 2.0
HIGH_ERROR_READ_C = 3.0
HIGH_THRESHOLDS_C = (1, 2, 3, 4, 5, 6)
SKY_THRESHOLDS_PCT = (20, 30, 40, 50, 60)
MIN_METAR_HOURS = 18     # hours of the day with a report within 30 min, or the high is not seen
MIN_SKY_HOURS = 3        # measurable daylight hours, or the day has no sky
COPY_MIN_HOURS = 12      # hours a witness must equal best_match on to be its copy for the day
# The decision's three conditions, on days 3-7 pooled over both periods.
PRECISION_MIN = 2 / 3
LIFT_MIN = 0.15
SAID_MIN = 0.05


def spearman(xs, ys):
    """Spearman's rank correlation, ties averaged; None under three pairs."""
    if len(xs) < 3:
        return None

    def ranks(vs):
        order = sorted(range(len(vs)), key=lambda k: vs[k])
        r = [0.0] * len(vs)
        i = 0
        while i < len(order):
            j = i
            while j + 1 < len(order) and vs[order[j + 1]] == vs[order[i]]:
                j += 1
            for k in range(i, j + 1):
                r[order[k]] = (i + j) / 2 + 1
            i = j + 1
        return r

    rx, ry = ranks(xs), ranks(ys)
    mx, my = sum(rx) / len(rx), sum(ry) / len(ry)
    sxy = sum((a - mx) * (b - my) for a, b in zip(rx, ry))
    sxx = sum((a - mx) ** 2 for a in rx)
    syy = sum((b - my) ** 2 for b in ry)
    return sxy / math.sqrt(sxx * syy) if sxx and syy else None


def day_copy(best, w, idx):
    """[w] is best_match's own model on these hours: temperature within 0.05 °C and cloud
    within 0.5% wherever both have them, on at least COPY_MIN_HOURS hours (the app's
    `Witnesses.copies`, on the day's hours instead of six either side)."""
    hours = 0
    for i in idx:
        t, c, bt, bc = w("temperature_2m", i), w("cloud_cover", i), best("temperature_2m", i), best("cloud_cover", i)
        if None in (t, c, bt, bc):
            continue
        if abs(t - bt) > 0.05 or abs(c - bc) > 0.5:
            return False
        hours += 1
    return hours >= COPY_MIN_HOURS


def run_series(block, day, model):
    """[model]'s run for the app's day [day] in the witnesses' runs block: the Previous Runs
    API names `previous_day0` as the bare variable, so day 1 is `<var>_<model>` and day N
    `<var>_previous_day<N-1>_<model>`."""
    return Series(block["hourly"], model if day == 1 else f"previous_day{day - 1}_{model}")


def agreement_rows(data):
    """One row a station, period, calendar day (UTC) and lead day: the spread of the models
    on the day's high and on its sky, and the error best_match then made (PLANNING, 14.10).
    Also returns, per station, the hours where best_match's `previous_day0` differs from the
    archive: they are the same forecast and must be the same numbers."""
    rows = []
    day0_check = {}
    for st in data["stations"]:
        block = st.get("previous_runs")
        if not block or not st.get("witness_models") or "temperature_2m_best_match" not in block["hourly"]:
            continue
        h = st["forecast"]["hourly"]
        times = [dt.datetime.strptime(t, "%Y-%m-%dT%H:%M") for t in h["time"]]
        obs = observations(st["metar"])
        sat = (st.get("satellite") or {}).get("hourly", {})
        sat_ghi = dict(zip(sat.get("time", []), sat.get("shortwave_radiation", [])))
        archive = Series(h, "best_match")
        run0 = run_series(block, 1, "best_match")
        day0_check[st["icao"]] = sum(
            1 for i in range(len(times))
            if archive("temperature_2m", i) is not None and run0("temperature_2m", i) is not None
            and abs(archive("temperature_2m", i) - run0("temperature_2m", i)) > 0.05)
        by_date = collections.defaultdict(list)
        for i, t in enumerate(times):
            by_date[t.date()].append(i)
        # The observations and the satellite's truth, once a day: the same for every lead.
        for date, idx in sorted(by_date.items()):
            if len(idx) != 24:
                continue
            reports = [nearest(obs, times[i]) for i in idx]
            temps = [o["temp_c"] for o in reports if o is not None and o["temp_c"] is not None]
            obs_high = max(temps) if len(temps) >= MIN_METAR_HOURS else None
            sky_hours = []
            for i in idx:
                if i + 1 >= len(times):
                    continue
                truth = seen_sky(clearness(st["lat"], st["lon"], times[i + 1], sat_ghi.get(h["time"][i + 1])))
                seen = observed_class(nearest(obs, times[i]))
                if truth is not None and seen not in ("precip", "fog"):
                    sky_hours.append((i, truth))
            for day in AGREE_DAYS:
                best = run_series(block, day, "best_match")
                witnesses = [run_series(block, day, m) for m in AGREE_WITNESSES]
                witnesses = [w for w in witnesses if w.has("temperature_2m") and not day_copy(best, w, idx)]
                models = [best] + witnesses
                highs = []
                for s in models:
                    ts = [s("temperature_2m", i) for i in idx]
                    highs.append(None if any(t is None for t in ts) else max(ts))
                have_high = highs[0] is not None and any(x is not None for x in highs[1:])
                row = {"period": st["period"], "icao": st["icao"], "date": date, "day": day,
                       "witnesses": sum(x is not None for x in highs[1:])}
                if have_high and obs_high is not None:
                    seen_highs = [x for x in highs if x is not None]
                    row["spread_high"] = max(seen_highs) - min(seen_highs)
                    row["err_high"] = abs(highs[0] - obs_high)
                if len(sky_hours) >= MIN_SKY_HOURS:
                    means = []
                    for s in models:
                        cs = [s("cloud_cover", i) for i, _ in sky_hours]
                        means.append(None if any(c is None for c in cs) else sum(cs) / len(cs))
                    if means[0] is not None and any(x is not None for x in means[1:]):
                        seen_means = [x for x in means if x is not None]
                        row["spread_sky"] = max(seen_means) - min(seen_means)
                        wrong = sum(sky_bucket(best("cloud_cover", i)) != truth for i, truth in sky_hours)
                        row["err_sky"] = wrong / len(sky_hours)
                if "err_high" in row or "err_sky" in row:
                    rows.append(row)
    return rows, day0_check


def agreement_table(rows, spread_key, err_key, big, thresholds, unit, title, groups, periods):
    """For every group of lead days and period: the days, the base rate of a large error,
    Spearman's rho between spread and error, and for every threshold S how often the word
    would be said, how often it would be true (precision), and how often the complementary
    «the models agree» would be true. Returns the cells the decision reads."""
    cells = {}
    print(f"\n{title}")
    print(f"  {'giorno':<7}{'periodo':<24}{'giorni':>7}{'base':>6}{'ρ':>7}  "
          + "".join(f"{'S≥' + str(s) + unit:>16}" for s in thresholds))
    print(f"  {'':<7}{'':<24}{'':>7}{'':>6}{'':>7}  " + "".join(f"{'dice/vera/conc.':>16}" for _ in thresholds))
    for label, days in groups:
        for period in ["tutto"] + periods:
            sel = [r for r in rows if r["day"] in days and spread_key in r and (period == "tutto" or r["period"] == period)]
            if not sel:
                continue
            n = len(sel)
            errs = [r[err_key] for r in sel]
            spreads = [r[spread_key] for r in sel]
            base = sum(big(e) for e in errs) / n
            rho = spearman(spreads, errs)
            line = f"  {label:<7}{('entrambi' if period == 'tutto' else period):<24}{n:>7}{base:>6.0%}{('   —' if rho is None else f'{rho:7.2f}'):>7}  "
            for s in thresholds:
                said = [r for r in sel if r[spread_key] >= s]
                silent = [r for r in sel if r[spread_key] < s]
                share = len(said) / n
                precision = sum(big(r[err_key]) for r in said) / len(said) if said else None
                concord = sum(not big(r[err_key]) for r in silent) / len(silent) if silent else None
                cells[(label, period, s)] = {"n": n, "base": base, "share": share, "precision": precision,
                                             "concord": concord, "rho": rho}
                p = "  —" if precision is None else f"{precision:3.0%}"
                c = "  —" if concord is None else f"{concord:3.0%}"
                line += f"{share:>5.0%}/{p}/{c}"
            print(line)
    return cells


def agreement_verdict(cells, thresholds, periods, unit, name):
    """The three conditions of PLANNING 14.10 on days 3-7: precision over two thirds in each
    period and pooled, at least LIFT_MIN over the base rate, said on at least SAID_MIN of the
    days. Prints every threshold and returns the ones that pass, with whether «the models
    agree» is true more than two thirds of the time as well."""
    passing = []
    print(f"\n  IL CRITERIO (PLANNING, 14.10) sulla {name}, giorni 3–7: vera > 2/3 in ogni periodo e nell'insieme, "
          f"+{LIFT_MIN:.0%} sul tasso di base, detta in ≥ {SAID_MIN:.0%} dei giorni")
    for s in thresholds:
        pooled = cells.get(("3–7", "tutto", s))
        if pooled is None or pooled["precision"] is None:
            print(f"    S ≥ {s}{unit}: cella vuota")
            continue
        per_period = [cells.get(("3–7", p, s)) for p in periods]
        precise = pooled["precision"] > PRECISION_MIN and all(
            c is not None and c["precision"] is not None and c["precision"] > PRECISION_MIN for c in per_period)
        lift = pooled["precision"] - pooled["base"] >= LIFT_MIN
        said = pooled["share"] >= SAID_MIN
        concord = pooled["concord"] is not None and pooled["concord"] > PRECISION_MIN and all(
            c is not None and c["concord"] is not None and c["concord"] > PRECISION_MIN for c in per_period)
        detail = ", ".join(f"{p[:7]} {c['precision']:.0%}" if c and c["precision"] is not None else f"{p[:7]} —"
                           for p, c in zip(periods, per_period))
        ok = precise and lift and said
        print(f"    S ≥ {s}{unit}: detta {pooled['share']:.0%}, vera {pooled['precision']:.0%} ({detail}), "
              f"base {pooled['base']:.0%} (+{pooled['precision'] - pooled['base']:.0%}), "
              f"«concordano» vera {pooled['concord']:.0%} → {'passa' if ok else 'non passa'}"
              f"{' (la frase «concordano» ' + ('sì' if concord else 'no') + ')' if ok else ''}")
        if ok:
            passing.append((s, concord))
    return passing


def agreement_report(data):
    """The models' agreement against best_match's error (PLANNING, 14.10): per station,
    calendar day and lead day 1-7, the spread between best_match and the witnesses on the
    day's high and on its sky, from the whole runs per lead day (the Previous Runs API), and
    the error best_match then made against the METAR's high and the satellite's sky. The
    decision's criterion is written in PLANNING before the numbers."""
    rows, day0_check = agreement_rows(data)
    if not rows:
        print("CONCORDANZA (14.10): nessun aeroporto ha le corse dei testimoni (measure_against_metar.py --add-witness-runs)\n")
        return
    periods = sorted({r["period"] for r in rows})
    stations = sorted({r["icao"] for r in rows})
    print("LA CONCORDANZA DEI MODELLI CONTRO L'ERRORE DI best_match (14.10)")
    print(f"  {len(stations)} aeroporti; giorno N = previous_day(N−1) della Previous Runs API, la corsa intera;")
    print("  testimoni: IFS, UKMO, KNMI, DMI dove hanno la corsa (dal giorno 3 IFS e UKMO), i doppioni tolti;")
    print(f"  massima: la più alta delle 24 ore contro il massimo dei METAR del giorno (≥ {MIN_METAR_HOURS} ore);")
    print(f"  cielo: media della copertura totale sulle ore di luce misurabili (≥ {MIN_SKY_HOURS}) contro il satellite")
    bad = {k: v for k, v in day0_check.items() if v}
    print(f"  previous_day0 di best_match contro l'archivio: {'uguale ora per ora in ogni aeroporto' if not bad else f'ore diverse {bad}'}")
    for day in AGREE_DAYS:
        sel = [r for r in rows if r["day"] == day]
        highs = [r for r in sel if "err_high" in r]
        skies = [r for r in sel if "err_sky" in r]
        w = collections.Counter(r["witnesses"] for r in highs)
        print(f"  giorno {day}: {len(highs):>5} giorni con la massima, {len(skies):>5} con il cielo; testimoni per giorno {dict(sorted(w.items()))}")

    groups = [(str(d), {d}) for d in AGREE_DAYS] + [("3–7", set(range(3, 8)))]
    high_cells = agreement_table(
        rows, "spread_high", "err_high", lambda e: e >= HIGH_ERROR_C, HIGH_THRESHOLDS_C, "°",
        f"MASSIMA — scarto fra i modelli (°C) contro l'errore ≥ {HIGH_ERROR_C:.0f} °C di best_match "
        f"(dice = giorni con la parola; vera = l'errore è grande quando è detta; conc. = è piccolo quando non lo è)",
        groups, periods)
    high_passing = agreement_verdict(high_cells, HIGH_THRESHOLDS_C, periods, "°", "massima")
    agreement_table(
        rows, "spread_high", "err_high", lambda e: e >= HIGH_ERROR_READ_C, HIGH_THRESHOLDS_C, "°",
        f"MASSIMA con l'errore ≥ {HIGH_ERROR_READ_C:.0f} °C (si legge, non decide)",
        [("3–7", set(range(3, 8)))], periods)
    sky_cells = agreement_table(
        rows, "spread_sky", "err_sky", lambda e: e > 0.5, SKY_THRESHOLDS_PCT, "pt",
        "CIELO — scarto fra le medie di copertura (punti) contro best_match sbagliato in più di metà delle ore",
        groups, periods)
    sky_passing = agreement_verdict(sky_cells, SKY_THRESHOLDS_PCT, periods, "pt", "cielo")

    print("\n  MAE della massima di best_match per giorno di anticipo (°C), e con la parola detta / non detta a S ≥ 3°")
    for day in AGREE_DAYS:
        sel = [r for r in rows if r["day"] == day and "err_high" in r]
        if not sel:
            continue
        said = [r["err_high"] for r in sel if r["spread_high"] >= 3]
        silent = [r["err_high"] for r in sel if r["spread_high"] < 3]
        mae = sum(r["err_high"] for r in sel) / len(sel)
        ms = sum(said) / len(said) if said else None
        mq = sum(silent) / len(silent) if silent else None
        print(f"    giorno {day}: MAE {mae:4.2f}  detta {('—' if ms is None else f'{ms:4.2f}')} su {len(said):>4}  "
              f"non detta {('—' if mq is None else f'{mq:4.2f}')} su {len(silent):>4}")

    print("\n  per aeroporto, giorni 3–7, entrambi i periodi: giorni, MAE della massima, ρ, base e vera a S ≥ 3°")
    for icao in stations:
        sel = [r for r in rows if r["icao"] == icao and r["day"] >= 3 and "err_high" in r]
        if not sel:
            continue
        said = [r for r in sel if r["spread_high"] >= 3]
        rho = spearman([r["spread_high"] for r in sel], [r["err_high"] for r in sel])
        base = sum(r["err_high"] >= HIGH_ERROR_C for r in sel) / len(sel)
        prec = sum(r["err_high"] >= HIGH_ERROR_C for r in said) / len(said) if said else None
        print(f"    {icao}  giorni {len(sel):>4}  MAE {sum(r['err_high'] for r in sel) / len(sel):4.2f}  "
              f"ρ {('  —' if rho is None else f'{rho:5.2f}')}  base {base:3.0%}  "
              f"detta {len(said) / len(sel):3.0%} vera {('  —' if prec is None else f'{prec:3.0%}')}")

    print()
    if high_passing:
        s, concord = high_passing[0]
        print(f"  → 14.11 esiste: sulla massima la parola è vera più di due volte su tre da S ≥ {s}°"
              f"{' (soglie che passano: ' + ', '.join(str(x) for x, _ in high_passing) + ')' if len(high_passing) > 1 else ''};"
              f" «I modelli concordano» {'entra' if concord else 'non entra'}")
    else:
        print("  → 14.11 non esiste: nessuna soglia sulla massima passa il criterio")
    if sky_passing:
        print(f"  → il cielo passa da S ≥ {sky_passing[0][0]} punti")
    else:
        print("  → il cielo non passa: nessuna soglia in punti regge il criterio")
    print()


# ---------------------------------------------------------------------------------- punteggi

class Score:
    """Hits, misses, false alarms of a yes/no forecast against a yes/no observation."""

    def __init__(self):
        self.hit = self.miss = self.false = self.none = 0
        self.gross = 0  # said fog over air clear to 5 km or more: the Lissone error

    def add(self, said, seen, gross=False):
        if said and seen:
            self.hit += 1
        elif seen:
            self.miss += 1
        elif said:
            self.false += 1
            self.gross += gross
        else:
            self.none += 1

    def row(self, name):
        said = self.hit + self.false
        pod = self.hit / (self.hit + self.miss) if self.hit + self.miss else 0
        far = self.false / said if said else 0
        csi = self.hit / (self.hit + self.miss + self.false) if self.hit + self.miss + self.false else 0
        return (f"  {name:<44} detto {said:>4}  presi {self.hit:>4}  persi {self.miss:>4}  "
                f"falsi {self.false:>4} (di cui su aria limpida {self.gross:>3})  "
                f"POD {pod:4.0%}  FAR {far:4.0%}  CSI {csi:4.2f}")


# ------------------------------------------------------------------- la frase del giorno aperto

# The stations' own clocks, for the parts of the day (31 ott 2026): the archive is in GMT and a
# reader's afternoon is local. By the ICAO prefix, Longyearbyen first because it shares Norway's.
ZONES = [("ENSB", "Arctic/Longyearbyen"), ("LI", "Europe/Rome"), ("LS", "Europe/Zurich"),
         ("ED", "Europe/Berlin"), ("LO", "Europe/Vienna"), ("LF", "Europe/Paris"),
         ("EH", "Europe/Amsterdam"), ("EG", "Europe/London"), ("LE", "Europe/Madrid"),
         ("LG", "Europe/Athens"), ("EN", "Europe/Oslo"), ("ES", "Europe/Stockholm"),
         ("EF", "Europe/Helsinki"), ("BI", "Atlantic/Reykjavik"),
         # The airports outside Europe of `measure_hazards.py` (17.4, 19 nov 2026), by their
         # names in the Iowa Mesonet's archive: the day's possible storm is said by the part
         # of the place's own day.
         ("MIA", "America/New_York"), ("ATL", "America/New_York"), ("IAH", "America/Chicago"),
         ("ORD", "America/Chicago"), ("DEN", "America/Denver"), ("MMMX", "America/Mexico_City"),
         ("SKBO", "America/Bogota"), ("WSSS", "Asia/Singapore"), ("WMKK", "Asia/Kuala_Lumpur"),
         ("VTBS", "Asia/Bangkok"), ("VHHH", "Asia/Hong_Kong"), ("RJTT", "Asia/Tokyo"),
         ("VIDP", "Asia/Kolkata")]

# The parts of the day the sentence names: night, morning, afternoon, evening.
PARTS = ((0, 6), (6, 12), (12, 18), (18, 24))
WET_DAYS = range(0, 7)
COVERED = 0.75


def zone_of(icao):
    """The station's zone, None for an airport ZONES does not name. A missing tz database
    (Windows without the `tzdata` package) stops the run instead: caught as an unknown airport,
    it emptied the local-day tables of `--hazards` without a word (20 nov 2026, the review of
    PR #185)."""
    import zoneinfo
    for prefix, name in ZONES:
        if icao.startswith(prefix):
            try:
                return zoneinfo.ZoneInfo(name)
            except zoneinfo.ZoneInfoNotFoundError as e:
                raise SystemExit(f"{name}: no tz database here; pip install tzdata, or put it on PYTHONPATH") from e
    return None


def part_of(hour):
    return next(k for k, (a, b) in enumerate(PARTS) if a <= hour < b)


def wet_timing_report(data):
    """How far out «dalle 17:00 alle 20:00» is right (PLANNING, «La frase del giorno aperto»,
    31 ott 2026): per lead day, the share of `best_match`'s wet runs in which the METAR sees
    something fall inside the run's hours, against the same share inside the parts of the day
    the run touches. Day 0 is the archive, days 1-6 the previous runs (`--add-wet-runs`): the
    rows of the week from tomorrow to the seventh. Only days with one or two runs, the ones the
    sentence would say in hours; a window counts when the METAR covers 3/4 of its hours."""
    utc = dt.timezone.utc
    tally = collections.defaultdict(collections.Counter)
    asked = 0
    for st in data["stations"]:
        block = (st.get("previous_runs") or {}).get("hourly", {})
        if not st.get("wet_runs"):
            continue
        asked += 1
        zone = zone_of(st["icao"])
        if zone is None:
            raise KeyError(st["icao"])
        h = st["forecast"]["hourly"]
        times = [dt.datetime.strptime(t, "%Y-%m-%dT%H:%M") for t in h["time"]]
        local = [t.replace(tzinfo=utc).astimezone(zone) for t in times]
        obs = observations(st["metar"])
        seen = [wet_seen(obs, t) for t in times]
        prob = (st.get("probability") or {}).get("hourly", {})
        pop_by_time = dict(zip(prob.get("time", []), prob.get("precipitation_probability", [])))
        rows_by_day = collections.defaultdict(list)
        for i in range(len(times) - 1):
            rows_by_day[local[i].date()].append(i)

        def window(rows):
            known = [seen[r] for r in rows if 0 <= r < len(seen)]
            told = [s for s in known if s is not None]
            if not rows or len(told) < COVERED * len(rows):
                return None
            return any(told)

        for day in WET_DAYS:
            column = h.get("precipitation_best_match") if day == 0 else \
                block.get(f"precipitation_previous_day{day}_best_match")
            if not column:
                continue
            variants = [("", None)] + ([(" con il 20%", 20)] if day == 0 and pop_by_time else [])
            for suffix, floor in variants:
                key = (st["period"], day, suffix)
                for date, rows in rows_by_day.items():
                    if len(rows) < 23:
                        continue

                    def wet_row(i):
                        mm = column[i + 1] if i + 1 < len(column) else None
                        if mm is None or mm < MEASURABLE_MM - 1e-9:
                            return False
                        if floor is None:
                            return True
                        pop = pop_by_time.get(h["time"][i + 1])
                        return pop is None or pop >= floor

                    runs, current = [], []
                    for i in rows:
                        if wet_row(i):
                            current.append(i)
                        elif current:
                            runs.append(current)
                            current = []
                    if current:
                        runs.append(current)
                    if not runs:
                        continue
                    tally[key]["giorni bagnati"] += 1
                    if len(runs) > 2:
                        tally[key]["giorni con 3+ corse"] += 1
                        continue
                    for run in runs:
                        parts = {part_of(local[i].hour) for i in run}
                        in_parts = [i for i in rows if part_of(local[i].hour) in parts]
                        for name, rows_ in (("ore", run),
                                            ("ore ±1", list(range(run[0] - 1, run[-1] + 2))),
                                            ("parti", in_parts)):
                            verdict = window(rows_)
                            if verdict is None:
                                continue
                            tally[key][f"{name} n"] += 1
                            tally[key][f"{name} vere"] += verdict

    if not asked:
        print("FRASE DEL GIORNO: nessun aeroporto ha le corse dei giorni 1-6 (measure_against_metar.py --add-wet-runs)\n")
        return
    print(f"FRASE DEL GIORNO APERTO: le corse bagnate di best_match contro il METAR, {asked} aeroporti-periodo")
    print("  (giorno 0 l'archivio, 1-6 le corse precedenti: domani e' 1; solo giorni con una o due corse)")
    periods = sorted({k[0] for k in tally})
    verdicts = {}
    for period in periods + ["insieme"]:
        print(f"\n  {period}")
        print(f"    {'giorno':<16} {'g. bagnati':>10} {'3+ corse':>9} {'corse':>6}   "
              f"{'in ore':>7} {'ore ±1':>7} {'in parti':>8}")
        for day in WET_DAYS:
            for suffix in ("", " con il 20%"):
                keys = [k for k in tally if k[1] == day and k[2] == suffix and (period == "insieme" or k[0] == period)]
                if not keys:
                    continue
                c = sum((tally[k] for k in keys), collections.Counter())
                n = c["ore n"]
                if not n:
                    continue

                def share(name):
                    return c[f"{name} vere"] / c[f"{name} n"] if c[f"{name} n"] else float("nan")

                print(f"    {str(day) + suffix:<16} {c['giorni bagnati']:>10} {c['giorni con 3+ corse']:>9} "
                      f"{n:>6}   {share('ore'):>7.0%} {share('ore ±1'):>7.0%} {share('parti'):>8.0%}")
                if not suffix:
                    verdicts[(period, day)] = share("ore")
    hours_until = 0
    for day in range(1, 7):
        if all(verdicts.get((p, day), 0) >= 2 / 3 for p in periods + ["insieme"]):
            hours_until = day
        else:
            break
    if hours_until:
        print(f"\n  DECISIONE: le ore fino al giorno {hours_until}, le parti del giorno dal {hours_until + 1}")
    else:
        print("\n  DECISIONE: l'affermazione in ore non e' vera due volte su tre nemmeno domani: le parti del giorno ovunque")
    print()


# The Sky's verdict reads the cover (`SkyVerdictEngine.CLOUD_PASS_PCT`, `CLOUD_FAIL_PCT`).
VERDICT_PASS_PCT = 25
VERDICT_FAIL_PCT = 65
# Rule 5's confirmations as the engine had them from 14.3 (27 Oct 2026) to 17 Nov 2026: the own
# humidity, the witnesses' humidity, and how many witnesses see it with an own and with a lent
# visibility. Kept to re-run the measurements made on that rule.
ENGINE_OWN_RH = 95
ENGINE_WITNESS_RH = 97
ENGINE_WITNESSES_OWN = 1
ENGINE_WITNESSES_LENT = 2
# Rule 5 as the engine has it since 17 Nov 2026 (`WeatherStateEngine.fogVotes`, `fogOrSky`):
# two models see fog, each witness by its visibility under a kilometre, the own model by its
# humidity in a calm; kept by the code or persisting; under a mean humidity, without the
# highest and the lowest, of 93% or more. `best_match`'s visibility is not read.
VOTES_OWN_RH = 98
VOTES_CALM_KPH = 12.0
VOTES_NEEDED = 2
VOTES_MEAN_RH = 93.0
VOTES_WITNESSES = ("ecmwf_ifs", "ukmo_global_deterministic_10km",
                   "knmi_harmonie_arome_europe", "dmi_harmonie_arome_europe")


def trimmed_mean(xs):
    """The mean without the highest and the lowest, when there are three or more."""
    xs = sorted(xs)
    if len(xs) >= 3:
        xs = xs[1:-1]
    return sum(xs) / len(xs) if xs else None


def fog_votes(best, witnesses, i, own_rh=VOTES_OWN_RH, calm_kph=VOTES_CALM_KPH):
    """The models that see fog at hour i: each witness under a kilometre, and the own model
    with its air at [own_rh] or more in a wind of [calm_kph] or less."""
    if i < 0:
        return 0
    seen = sum(low(w, i, FOG_M) for w in witnesses)
    rh, wind = best("relative_humidity_2m", i), best("wind_speed_10m", i)
    return seen + (rh is not None and wind is not None and rh >= own_rh and wind <= calm_kph)


def votes_fog_now(best, witnesses_at, i, own_rh=VOTES_OWN_RH, calm_kph=VOTES_CALM_KPH,
                  mean_rh=VOTES_MEAN_RH, needed=VOTES_NEEDED, with_code=True):
    """Rule 5 since 17 Nov 2026. [witnesses_at] gives the hour's witnesses (not `best_match`)."""
    def seen(k):
        return fog_votes(best, witnesses_at(k), k, own_rh, calm_kph) >= needed
    if not seen(i):
        return False
    if not ((with_code and code_fog(best, i)) or seen(i - 1) or seen(i + 1)):
        return False
    rhs = [x for x in [best("relative_humidity_2m", i)] + [w("relative_humidity_2m", i) for w in witnesses_at(i)]
           if x is not None]
    mean = trimmed_mean(rhs)
    return mean is not None and mean >= mean_rh


def engine_fog_now(best, witnesses, i, own_visibility=True):
    """Rule 5 as `WeatherStateEngine.fogOrSky` and `fogConfirmed` have it since 14.3: the
    visibility the hour has (its own, else the lowest of the witnesses'), under 1 km, with the
    fog code or persisting on the series read; the own humidity at 95 where there is one; one
    witness that sees it when the visibility is the hour's own, two when it is lent.
    [own_visibility] false reads the hour as it will be where DWD drops the visibility."""
    own = best("visibility", i) if own_visibility else None
    lent = own is None
    if lent and not witnesses:
        return False
    series = MinSeries(witnesses) if lent else best
    if not low(series, i, FOG_M) or not (code_fog(best, i) or persists(series, i, FOG_M)):
        return False
    rh = best("relative_humidity_2m", i)
    if rh is not None and rh < ENGINE_OWN_RH:
        return False
    voters = [w for w in witnesses
              if w("visibility", i) is not None or w("relative_humidity_2m", i) is not None]
    if not voters:
        return not lent
    seeing = sum(low(w, i, FOG_M) or humid(w, i, ENGINE_WITNESS_RH) for w in voters)
    return seeing >= (ENGINE_WITNESSES_LENT if lent else ENGINE_WITNESSES_OWN)


def fog_cover_report(data):
    """The fog and the cover (PLANNING, «La misura: la nebbia contro la copertura», 16 nov
    2026): on the hours the engine calls fog, the cloud cover `best_match` gives, in the
    Sky's verdict's own buckets, and under 65% what the airport saw. Per hour, where the
    verdict reads a window's mean: an upper bound on how often a verdict could disagree."""
    names = ("fino al 25% (il verdetto direbbe «ottimo»)", "dal 26 al 65% («cosi' cosi'»)", "oltre il 65% («niente da fare»)")

    def bucket(cc):
        return 0 if cc <= VERDICT_PASS_PCT else 1 if cc <= VERDICT_FAIL_PCT else 2

    print("La nebbia e la copertura: sulle ore che il motore chiama nebbia, la copertura di best_match")
    for title, rule in (("la regola di oggi (17 nov 2026): due modelli che la vedono", "votes"),
                        ("la regola del 27 ott, con la visibilita' propria dove c'e'", "own"),
                        ("la regola del 27 ott, senza la visibilita' propria, prestata dai testimoni", "lent")):
        total = collections.Counter()
        night = collections.Counter()
        per_period = collections.OrderedDict()
        seen = collections.Counter()
        per_station = collections.defaultdict(collections.Counter)
        for st in data["stations"]:
            h = st["forecast"]["hourly"]
            times = [dt.datetime.strptime(t, "%Y-%m-%dT%H:%M") for t in h["time"]]
            obs = observations(st["metar"])
            best = Series(h, "best_match")
            models = {m: Series(h, m) for m in (IFS, UKMO, KNMI, DMI)}
            has = {m for m, s in models.items() if s.has("visibility") or s.has("relative_humidity_2m")}
            cache = {}

            def witnesses_at(k):
                if k not in cache:
                    cache[k] = [s for m, s in models.items() if m in has and not same_model(best, s, k)]
                return cache[k]

            for i in range(1, len(times) - 1):
                cc = best("cloud_cover", i)
                if cc is None or wet(best, i):
                    continue
                if rule == "votes":
                    fog = votes_fog_now(best, witnesses_at, i)
                else:
                    fog = engine_fog_now(best, witnesses_at(i), i, rule == "own")
                if not fog:
                    continue
                b = bucket(cc)
                total[b] += 1
                if cos_zenith(st["lat"], st["lon"], times[i]) < 0:
                    night[b] += 1
                per_period.setdefault(st["period"], collections.Counter())[b] += 1
                per_station[st["icao"]][b] += 1
                if b < 2:
                    seen[(b, observed_class(nearest(obs, times[i])))] += 1
        n = sum(total.values())
        print(f"\n  {title}: {n} ore di nebbia")
        if not n:
            continue
        nn = sum(night.values())
        for b, name in enumerate(names):
            print(f"    {name:<48} {total[b]:>5}  {100 * total[b] / n:5.1f}%   di notte {night[b]:>5} di {nn} ({100 * night[b] / max(1, nn):.1f}%)")
        for period, c in per_period.items():
            k = sum(c.values())
            print(f"    {period}: {k} ore, fino al 25% {c[0]} ({100 * c[0] / k:.1f}%), dal 26 al 65% {c[1]} ({100 * c[1] / k:.1f}%)")
        print("    sotto il 65%, cosa ha visto l'aeroporto:")
        words = {"fog": "nebbia", "mist": "foschia", "clear": "aria limpida (5 km o piu')", "precip": "qualcosa che cade", None: "nessun METAR"}
        for b in (0, 1):
            row = ", ".join(f"{words[k]} {v}" for (bb, k), v in sorted(seen.items(), key=lambda x: -x[1]) if bb == b)
            print(f"      {names[b]}: {row or 'nessuna ora'}")
        worst = sorted(per_station.items(), key=lambda kv: -(kv[1][0] + kv[1][1]))[:6]
        print("    gli aeroporti che ne hanno di piu' sotto il 65%: " + ", ".join(
            f"{icao} {c[0] + c[1]} di {sum(c.values())}" for icao, c in worst if c[0] + c[1]))


def fog_votes_report(data):
    """Rule 5 of 17 Nov 2026, two models (PLANNING, «La nebbia: due modelli», 17 nov 2026):
    against the rule it replaces, as it ran with ICON's visibility and as it would run from
    December without it; its variants; the plateau of its thresholds; the fourth to seventh
    day, when KNMI and DMI are gone; and how far the mean humidity it filters with is from the
    METAR's, against the own model's alone. `best_match`'s visibility is read by no row but
    the two references and the variant that says so."""
    split = collections.OrderedDict()
    err = collections.defaultdict(list)
    double = collections.Counter()

    def score(name):
        return split.setdefault(name, Split())

    grid = [(x, w, t) for x in (98, 99, 100) for w in (8.0, 12.0, 16.0) for t in (93.0, 94.0, 95.0)]
    for st in data["stations"]:
        h = st["forecast"]["hourly"]
        times = [dt.datetime.strptime(t, "%Y-%m-%dT%H:%M") for t in h["time"]]
        obs = observations(st["metar"])
        raw = []
        for r in st["metar"]:
            try:
                raw.append((parse_time(r["valid"]), float(r["tmpf"]), float(r["dwpf"])))
            except (TypeError, ValueError, KeyError):
                pass
        raw.sort()
        raw_t = [x[0] for x in raw]
        best = Series(h, "best_match")
        models = {m: Series(h, m) for m in VOTES_WITNESSES}
        has = {m for m, s in models.items() if s.has("visibility") or s.has("relative_humidity_2m")}
        group = "pianura padana" if st["icao"] in PO_VALLEY else "altrove"
        keys = [("tutto",), ("periodo", st["period"]), ("gruppo", group)]
        caches = {}

        def witnesses_of(which):
            cache = caches.setdefault(which, {})

            def at(k):
                if k not in cache:
                    cache[k] = [models[m] for m in which if m in has and not same_model(best, models[m], k)]
                return cache[k]
            return at

        everyone = witnesses_of(VOTES_WITNESSES)
        two_globals = witnesses_of((IFS, UKMO))

        def own_visibility(k):
            """`best_match`'s visibility where it is its own, not a witness's fill."""
            v = best("visibility", k)
            if v is None:
                return None
            for w in everyone(k):
                hours, same = 0, True
                for j in range(k - 6, k + 7):
                    a, b = w("visibility", j), best("visibility", j)
                    if a is None or b is None:
                        continue
                    if abs(a - b) >= 0.5:
                        same = False
                        break
                    hours += 1
                if same and hours >= 6:
                    return None
            return v

        def shipped_until_today(i):
            """The rule of 27 Oct as the app ran it until 17 Nov: the hour's own visibility where
            it is its own, else the witnesses' lowest; persistence on that series."""
            def vis_of(k):
                ov = own_visibility(k)
                if ov is not None:
                    return ov
                vs = [w("visibility", k) for w in everyone(k) if w("visibility", k) is not None]
                return min(vs) if vs else None
            lowk = lambda k: vis_of(k) is not None and vis_of(k) <= FOG_M
            if not (lowk(i) and (code_fog(best, i) or lowk(i - 1) or lowk(i + 1))):
                return False
            rh = best("relative_humidity_2m", i)
            if rh is not None and rh < ENGINE_OWN_RH:
                return False
            lent = own_visibility(i) is None
            voters = [w for w in everyone(i) if w("visibility", i) is not None or w("relative_humidity_2m", i) is not None]
            if not voters:
                return not lent
            seeing = sum(low(w, i, FOG_M) or humid(w, i, ENGINE_WITNESS_RH) for w in voters)
            return seeing >= (ENGINE_WITNESSES_LENT if lent else ENGINE_WITNESSES_OWN)

        def own_vis_rule(i):
            def votes(k):
                if k < 0:
                    return 0
                ov = own_visibility(k)
                own = (ov <= FOG_M) if ov is not None else fog_votes(best, [], k) == 1
                return sum(low(w, k, FOG_M) for w in everyone(k)) + own
            seen = lambda k: votes(k) >= VOTES_NEEDED
            if not (seen(i) and (code_fog(best, i) or seen(i - 1) or seen(i + 1))):
                return False
            m = trimmed_mean([x for x in [best("relative_humidity_2m", i)] + [w("relative_humidity_2m", i) for w in everyone(i)] if x is not None])
            return m is not None and m >= VOTES_MEAN_RH

        for i in range(1, len(times) - 1):
            # The mean humidity against the METAR's, on every hour with a report.
            j = bisect.bisect_left(raw_t, times[i])
            near = [raw[k] for k in (j - 1, j) if 0 <= k < len(raw) and abs((raw[k][0] - times[i]).total_seconds()) <= 1800]
            rb = best("relative_humidity_2m", i)
            rhs = [x for x in [rb] + [w("relative_humidity_2m", i) for w in everyone(i)] if x is not None]
            if near and rb is not None and len(rhs) >= 3:
                _, tf, df = min(near, key=lambda x: abs((x[0] - times[i]).total_seconds()))
                t_c, d_c = (tf - 32) * 5 / 9, (df - 32) * 5 / 9
                seen_rh = 100 * math.exp(17.62 * d_c / (243.12 + d_c)) / math.exp(17.62 * t_c / (243.12 + t_c))
                for key in ("tutto", group):
                    err[(key, "own")].append(abs(rb - seen_rh))
                    err[(key, "mean")].append(abs(trimmed_mean(rhs) - seen_rh))
                    if seen_rh >= 93:
                        err[(key, "own93")].append(abs(rb - seen_rh))
                        err[(key, "mean93")].append(abs(trimmed_mean(rhs) - seen_rh))

            o = nearest(obs, times[i])
            seen = observed_class(o)
            if seen is None or seen == "precip" or wet(best, i):
                continue
            is_fog = seen == "fog"
            clear_air = o["vis"] is not None and o["vis"] >= MIST_M

            def add(name, said):
                score(name).add(said, is_fog, clear_air, keys)

            add("la regola del 27 ott, come girava fino a oggi", shipped_until_today(i))
            add("la regola del 27 ott, da dicembre (senza ICON)", engine_fog_now(best, everyone(i), i, False))
            new = votes_fog_now(best, everyone, i)
            add("LA REGOLA DEL 17 NOV: due modelli", new)
            add("  il principale vota con la sua visibilita' dove ce l'ha", own_vis_rule(i))
            add("  senza il codice (solo la persistenza)", votes_fog_now(best, everyone, i, with_code=False))
            add("  senza il filtro della media", votes_fog_now(best, everyone, i, mean_rh=0.0))
            add("  99% / 12 km/h / 94% (la prima proposta)", votes_fog_now(best, everyone, i, 99, 12.0, 94.0))
            add("  giorni 4-7 (solo IFS e UKMO): la regola del 27 ott, senza", engine_fog_now(best, two_globals(i), i, False))
            add("  giorni 4-7 (solo IFS e UKMO): la regola del 17 nov", votes_fog_now(best, two_globals, i))
            for x, w, t in grid:
                add(f"griglia {x}/{int(w)}/{int(t)}", votes_fog_now(best, everyone, i, x, w, t))
            # The two votes that are one series twice: KNMI and DMI identical.
            if new:
                k_, d_ = models[KNMI], models[DMI]
                kv, dv = k_("visibility", i), d_("visibility", i)
                if (kv is not None and dv is not None and abs(kv - dv) < 0.5 and kv <= FOG_M
                        and k_("temperature_2m", i) == d_("temperature_2m", i)
                        and fog_votes(best, [w for w in everyone(i) if w is not d_], i) < VOTES_NEEDED):
                    double["dette"] += 1
                    double["giuste"] += is_fog

    def table(key, title):
        print(f"\n{title}")
        for name, sp in split.items():
            if name.startswith("griglia") or key not in sp.by:
                continue
            print(sp.by[key].row(name))

    print("LA NEBBIA: DUE MODELLI (17 nov 2026). La visibilita' di best_match non e' letta, salvo dove detto.")
    table(("tutto",), "Tutto")
    for key in sorted(k for k in next(iter(split.values())).by if k[0] == "periodo"):
        table(key, f"Periodo {key[1]}")
    for key in (("gruppo", "pianura padana"), ("gruppo", "altrove")):
        table(key, key[1].capitalize())

    print("\nLe soglie (umidita' del principale / vento / media senza estremi): CSI tutto, padana, altrove, per periodo")
    periods = sorted(k for k in next(iter(split.values())).by if k[0] == "periodo")
    for name, sp in split.items():
        if not name.startswith("griglia"):
            continue
        cells = []
        for key in [("tutto",), ("gruppo", "pianura padana"), ("gruppo", "altrove")] + periods:
            s = sp.by[key]
            cells.append(f"{s.hit / max(1, s.hit + s.miss + s.false):.3f}")
        print(f"  {name[8:]:<14}" + "  ".join(cells))

    print("\nL'umidita' contro il METAR, errore medio in punti: il principale da solo, la media senza estremi")
    for key in ("tutto", "pianura padana", "altrove"):
        f = lambda k: sum(err[(key, k)]) / max(1, len(err[(key, k)]))
        print(f"  {key:<15} tutte le ore: {f('own'):.2f} contro {f('mean'):.2f} ({len(err[(key, 'own')])} ore);"
              f" aria quasi satura (METAR >= 93%): {f('own93'):.2f} contro {f('mean93'):.2f} ({len(err[(key, 'own93')])} ore)")
    print(f"\nKNMI e DMI la stessa serie, unici due voti di una nebbia detta: {double['dette']} ore, {double['giuste']} giuste")


# --------------------------------------------- i pericoli del provider: temporale e gelicidio

# Rules 1 and 2 of the state engine relay the provider's code. They were the two hazard rules
# never scored against what was seen (17 nov 2026): the storm against the rain of ERA5 only,
# the freezing rain against nothing. The files are `tools/measure_hazards.py`'s, which carry
# the convective fields, and the `metar-*` archives, which do not.
THUNDER_CODES = (95, 96, 99)
FREEZING_CODES = (56, 57, 66, 67)
PROBABLE_PCT = 20
DAY_MIN_REPORTS = 12     # reports in a UTC day, or what the day saw is not known
CAPE_FLOORS = (100, 300, 500, 1000)
LIGHTNING_FLOORS = (1, 5, 20)

# The day's possible storm (Fase 17.4, 19 nov 2026; `PossibleStorm` in the app): on a day no
# hour of which has the provider's storm code, an hour with CAPE at this or more (the higher of
# its two ends), at least 0.1 mm and a chance of 20% or more, or none. 500 sits on the plateau:
# 300 scores the same per day and is right less often in Europe, 1000 scores lower.
STORM_CAPE_JKG = 500
CODE_ANY = "il codice, a qualunque probabilità"


def level_name(floor):
    return f"senza il codice: CAPE ≥ {floor}, ≥ 0,1 mm, ≥ 20%"


class Days:
    """Days said against days seen, for the storm by the day: a day is right when it saw a TS
    or a VCTS in any of its hours. The showers count hours in it, the same table.

    With the CSI, the Heidke skill score and the bias (19 nov 2026, after the external review of
    Fase 17): the CSI counts no correct «no», so where the event is frequent it rewards saying
    «yes» often, and saying it always scores the event's own frequency (the summer's showers at
    ICON-D2's airports: 0.47, more than the rule chosen). The HSS is the share of the hits beyond
    those chance would make with the same frequencies, 0 for «always» and for «never»; the bias
    is the said over the seen, 1 when the rule says the event as often as it happens."""

    def __init__(self):
        self.said = self.seen = self.hit = self.n = 0

    def add(self, said, seen):
        self.n += 1
        self.said += bool(said)
        self.seen += bool(seen)
        self.hit += bool(said and seen)

    @property
    def csi(self):
        miss = self.seen - self.hit
        return self.hit / (self.said + miss) if self.said + miss else 0

    @property
    def hss(self):
        """Heidke: (right − right by chance) / (all − right by chance), right counting the «no»s."""
        n = self.n
        if not n:
            return 0
        right = n - self.said - self.seen + 2 * self.hit
        chance = (self.said * self.seen + (n - self.said) * (n - self.seen)) / n
        return (right - chance) / (n - chance) if n != chance else 0

    @property
    def bias(self):
        return self.said / self.seen if self.seen else 0

    @property
    def always(self):
        """The CSI of saying the event every time: its frequency, the floor a CSI must clear."""
        return self.seen / self.n if self.n else 0

    def right(self):
        return f"{self.hit / self.said:4.0%}" if self.said else "   –"

    def taken(self):
        return f"{self.hit / self.seen:4.0%}" if self.seen else "   –"


class Hazard:
    """A hazard said for an hour against the reports of that hour and of the hours either
    side: a storm an hour early is not the false alarm a dry afternoon is."""

    def __init__(self):
        self.said = self.seen = self.hit = self.near = 0

    def add(self, said, seen, near):
        self.said += bool(said)
        self.seen += bool(seen)
        self.hit += bool(said and seen)
        self.near += bool(said and near)

    def row(self, name):
        miss = self.seen - self.hit
        csi = self.hit / (self.said + miss) if self.said + miss else 0
        share = (lambda n: f"{n / self.said:4.0%}") if self.said else (lambda n: "   –")
        return (f"  {name:<50} dette {self.said:>5}  giuste {self.hit:>4} ({share(self.hit)})  "
                f"entro un'ora {self.near:>4} ({share(self.near)})  viste {self.seen:>4}  "
                f"perse {miss:>4}  CSI {csi:4.2f}")


def hazard_hours(metar, times):
    """What the airport reported in each hour that starts at times[i]: how many reports,
    thunder at the station, thunder in the vicinity, freezing rain or drizzle, anything
    falling, the lowest temperature."""
    reports = sorted(((parse_time(r["valid"]), r) for r in metar), key=lambda x: x[0])
    stamps = [t for t, _ in reports]
    out = []
    for start in times:
        lo = bisect.bisect_left(stamps, start)
        hi = bisect.bisect_left(stamps, start + dt.timedelta(hours=1))
        ts = vcts = fz = falling = sh = False
        coldest = None
        for _, r in reports[lo:hi]:
            wx = r.get("wxcodes") or ""
            tokens = [] if wx == "null" else wx.split()
            here = [t for t in tokens if not t.startswith("VC") and not t.startswith("RE")]
            ts |= any("TS" in t for t in here)
            sh |= any("SH" in t for t in here)
            vcts |= any(t.startswith("VC") and "TS" in t for t in tokens)
            fz |= any("FZRA" in t or "FZDZ" in t for t in here)
            falling |= any(p in t for t in here for p in PRECIP_TOKENS)
            temp_f = number(r.get("tmpf"))
            if temp_f is not None:
                temp_c = (temp_f - 32) * 5 / 9
                coldest = temp_c if coldest is None else min(coldest, temp_c)
        out.append({"n": hi - lo, "ts": ts, "vcts": vcts, "fz": fz, "falling": falling, "cold": coldest,
                    "sh": sh})
    return out


def hazards_report(data):
    """Thunderstorm (rule 1) and freezing rain (rule 2) against the METARs, hour by hour and,
    for the storm, day by day; with the variants a different rule would be."""
    thunder = collections.defaultdict(Hazard)
    thunder_days = collections.defaultdict(Hazard)
    freezing = collections.defaultdict(Hazard)
    said_freezing = collections.Counter()
    seen_freezing = collections.Counter()
    per_station = collections.defaultdict(collections.Counter)
    order = {"temporale": [], "gelicidio": []}
    hours_scored = 0
    # The day's possible storm (17.4): the code alone, the code or the CAPE level where it is
    # silent, and the level alone on the days it is silent; by UTC day as the table above, and
    # by the place's own day with its parts, as the app says it.
    code_days = collections.defaultdict(Days)
    union_days = collections.defaultdict(Days)
    extra_days = collections.defaultdict(Days)
    local_days_score = collections.defaultdict(Days)
    part_tally = collections.defaultdict(collections.Counter)
    local_names = ("il codice", "il codice, o dove tace il livello", "il livello, dove il codice tace")

    def variant(kind, name):
        if name not in order[kind]:
            order[kind].append(name)
        return name

    for st in data["stations"]:
        h = st["forecast"]["hourly"]
        times = [dt.datetime.strptime(t, "%Y-%m-%dT%H:%M") for t in h["time"]]
        best = Series(h, "best_match")
        prob = (st.get("probability") or {}).get("hourly", {})
        pop_by_time = dict(zip(prob.get("time", []), prob.get("precipitation_probability") or []))
        truth = hazard_hours(st["metar"], times)
        # Europe by the ICAO prefix (E, L, and Iceland's B); the Mesonet's three-letter names
        # of the United States and every other prefix are the world beyond it.
        europe = len(st["icao"]) == 4 and st["icao"][0] in "ELB"
        place = ("pianura padana" if st["icao"] in PO_VALLEY
                 else "resto d'Italia" if st["icao"].startswith("LI")
                 else "resto d'Europa" if europe else "fuori dall'Europa")
        groups = ("tutti", place, st["period"])
        days = collections.defaultdict(lambda: {"n": 0, "seen": False, "said": collections.Counter()})
        has_cape = best.has("cape")
        zone = zone_of(st["icao"])
        local_days = collections.defaultdict(lambda: {"n": 0, "seen": set(), "coded": False, "level": set()})
        for i in range(1, len(times) - 2):
            now = truth[i]
            code = best("weather_code", i + 1)
            if not now["n"] or code is None:
                continue
            hours_scored += 1
            mm = best("precipitation", i + 1)
            pop = pop_by_time.get(h["time"][i + 1])
            probable = pop is None or pop >= PROBABLE_PCT
            wet = mm is not None and mm >= MEASURABLE_MM - 1e-9
            around = (truth[i - 1], now, truth[i + 1])

            # ---- the thunderstorm. The instants (CAPE, the lightning potential) are the
            # higher of the hour's two ends.
            def peak(var):
                ends = [v for v in (best(var, i), best(var, i + 1)) if v is not None]
                return max(ends) if ends else None

            cape, lightning = peak("cape"), peak("lightning_potential")
            coded = code in THUNDER_CODES
            rule = coded and probable
            said = [("il codice, a qualunque probabilità", coded),
                    ("regola 1: il codice e ≥ 20% (o ignota)", rule)]
            if pop is not None:
                said += [(f"il codice e ≥ {floor}%", coded and pop >= floor) for floor in (30, 50)]
                said.append(("regola 1 e almeno 0,1 mm", rule and wet))
                said.append(("regola 1 e niente di misurabile («possibili»)", rule and not wet))
            if cape is not None:
                said += [(f"regola 1 e CAPE ≥ {floor}", rule and cape >= floor) for floor in CAPE_FLOORS]
                said += [(f"senza il codice: CAPE ≥ {floor}, ≥ 0,1 mm, ≥ 20%",
                          cape >= floor and wet and probable) for floor in CAPE_FLOORS[1:]]
            if lightning is not None:
                said += [(f"regola 1 e potenziale di fulmini ≥ {floor}", rule and lightning >= floor)
                         for floor in LIGHTNING_FLOORS]
                said += [(f"senza il codice: potenziale di fulmini ≥ {floor}", lightning >= floor)
                         for floor in LIGHTNING_FLOORS]
                said += [(f"regola 1 o potenziale di fulmini ≥ {floor}", rule or lightning >= floor)
                         for floor in LIGHTNING_FLOORS[1:]]
            seen = now["ts"]
            near = any(x["ts"] or x["vcts"] for x in around)
            day = days[times[i].date()]
            day["n"] += now["n"]
            day["seen"] |= now["ts"] or now["vcts"]
            for name, yes in said:
                variant("temporale", name)
                for g in groups:
                    thunder[(g, name)].add(yes, seen, near)
                day["said"][name] += bool(yes)
            per_station[st["icao"]]["temporale detto"] += rule
            per_station[st["icao"]]["temporale giusto entro un'ora"] += rule and near
            per_station[st["icao"]]["temporale visto"] += seen
            if zone is not None and has_cape:
                # The hour on the place's clock, by the part of the day it starts in, as the
                # app's row is (`PossibleStorm`, `DayPart`).
                at = times[i].replace(tzinfo=dt.timezone.utc).astimezone(zone)
                local_day = local_days[at.date()]
                part = part_of(at.hour)
                local_day["n"] += now["n"]
                local_day["coded"] |= coded
                if now["ts"] or now["vcts"]:
                    local_day["seen"].add(part)
                if cape is not None and cape >= STORM_CAPE_JKG and wet and probable:
                    local_day["level"].add(part)

            # ---- freezing rain. «Deduced» is the rule STATES §10 kept switched off until a
            # winter was measured: liquid the model measures at 0 °C or under.
            temp = best("temperature_2m", i)
            liquid = liquid_rate(best, i)
            icy = code in FREEZING_CODES
            deduced = liquid is not None and liquid >= MEASURABLE_MM - 1e-9 and temp is not None and temp <= 0.0
            said = [("regola 2: il codice, a qualunque probabilità", icy)]
            if pop is not None:
                said.append(("il codice e ≥ 20%", icy and pop >= PROBABLE_PCT))
                said.append(("il codice e almeno 0,1 mm", icy and wet))
                said.append(("dedotto e ≥ 20%", deduced and pop >= PROBABLE_PCT))
            said.append(("dedotto: liquido ≥ 0,1 mm a 0 °C o meno", deduced))
            said.append(("il codice o il dedotto", icy or deduced))
            seen, near = now["fz"], any(x["fz"] for x in around)
            for name, yes in said:
                variant("gelicidio", name)
                for g in groups:
                    freezing[(g, name)].add(yes, seen, near)
            if icy:
                cold = now["cold"] is not None and now["cold"] <= 0
                what = ("gelicidio" if seen else "altro che cade" if now["falling"] else "niente che cade")
                said_freezing[f"{what}, {'a 0 °C o meno' if cold else 'sopra 0 °C'}"] += 1
            if seen:
                seen_freezing["gelicidio" if icy else "altra precipitazione" if code >= 51 else "asciutto"] += 1
            per_station[st["icao"]]["gelicidio detto"] += icy
            per_station[st["icao"]]["gelicidio giusto entro un'ora"] += icy and near
            per_station[st["icao"]]["gelicidio visto"] += seen
        for day in days.values():
            if day["n"] < DAY_MIN_REPORTS:
                continue
            for name in order["temporale"]:
                for g in groups:
                    thunder_days[(g, name)].add(day["said"][name] > 0, day["seen"], day["seen"])
            if not has_cape:
                continue
            coded_day = day["said"][CODE_ANY] > 0
            for g in groups:
                code_days[g].add(coded_day, day["seen"])
            for floor in CAPE_FLOORS[1:]:
                level = day["said"][level_name(floor)] > 0
                for g in groups:
                    union_days[(g, floor)].add(coded_day or level, day["seen"])
                    if not coded_day:
                        extra_days[(g, floor)].add(level, day["seen"])
        for local_day in local_days.values():
            if local_day["n"] < DAY_MIN_REPORTS:
                continue
            seen = bool(local_day["seen"])
            level = bool(local_day["level"]) and not local_day["coded"]
            for g in groups:
                local_days_score[(g, local_names[0])].add(local_day["coded"], seen)
                local_days_score[(g, local_names[1])].add(local_day["coded"] or level, seen)
                if not local_day["coded"]:
                    local_days_score[(g, local_names[2])].add(level, seen)
            if not level:
                continue
            named = local_day["level"]
            beside = named | {p + d for p in named for d in (-1, 1) if 0 <= p + d < len(PARTS)}
            for g in groups:
                t = part_tally[g]
                t["detti"] += 1
                t["giusti nel giorno"] += seen
                t["nella parte detta"] += bool(named & local_day["seen"])
                t["nella parte detta o accanto"] += bool(beside & local_day["seen"])
                t["il pomeriggio, detto sempre"] += 2 in local_day["seen"]
                t[f"parti dette: {len(named)}"] += 1

    periods = sorted({st["period"] for st in data["stations"]})
    groups = ["tutti", "pianura padana", "resto d'Italia", "resto d'Europa", "fuori dall'Europa"] + periods
    print(f"PERICOLI contro i METAR, {len(data['stations'])} aeroporti-periodo, {hours_scored} ore con un METAR")
    print("\nTEMPORALE, ora per ora (giusta: TS alla stazione nell'ora; entro un'ora: TS o VCTS "
          "nell'ora, in quella prima o in quella dopo)")
    for g in groups:
        rows = [thunder[(g, name)] for name in order["temporale"]]
        if not any(r.said or r.seen for r in rows):
            continue
        print(f" {g}")
        for name, r in zip(order["temporale"], rows):
            if r.said:
                print(r.row(name))
    print("\nGIORNI DI TEMPORALE (un giorno UTC con almeno un'ora detta, contro un giorno con almeno "
          f"un TS o VCTS; almeno {DAY_MIN_REPORTS} METAR nel giorno)")
    for g in groups:
        rows = [thunder_days[(g, name)] for name in order["temporale"]]
        if not any(r.said or r.seen for r in rows):
            continue
        print(f" {g}")
        for name, r in zip(order["temporale"], rows):
            if r.said:
                miss = r.seen - r.hit
                print(f"  {name:<50} detti {r.said:>4}  giusti {r.hit:>4} ({r.hit / r.said:4.0%})  "
                      f"visti {r.seen:>4}  persi {miss:>4}  CSI {r.hit / (r.said + miss):4.2f}")
    if code_days:
        print(f"\nIL TEMPORALE POSSIBILE DEL GIORNO (17.4): il codice, e nei giorni in cui nessuna ora "
              f"ha il codice un'ora con CAPE ≥ {STORM_CAPE_JKG} J/kg (il più alto dei due estremi), "
              "≥ 0,1 mm e ≥ 20% (o ignota). Giorni UTC come sopra, solo gli archivi con la CAPE")
        print(f"  {'zona (giorni con temporale, sui giorni)':<40}{'sempre':>7}  "
              f"{'il codice: detti, giusti, presi, CSI, HSS':<46}"
              f"{'il livello: in più, giusti':<30}insieme: giusti, presi, CSI, HSS, bias")
        for g in groups:
            c, x, u = code_days[g], extra_days[(g, STORM_CAPE_JKG)], union_days[(g, STORM_CAPE_JKG)]
            if not c.seen:
                continue
            print(f"  {f'{g} ({c.seen} su {c.n})':<40}{c.always:>7.2f}  "
                  f"{f'{c.said:>4}, {c.right()}, {c.taken()}, {c.csi:4.2f}, {c.hss:4.2f}':<46}"
                  f"{f'{x.said:>4}, {x.right()}':<30}{u.right()}, {u.taken()}, {u.csi:4.2f}, {u.hss:4.2f}, "
                  f"{u.bias:4.2f}")
        print("\n  la soglia della CAPE, insieme al codice: giusti, presi, CSI")
        for g in groups:
            if not code_days[g].seen:
                continue
            cells = "   ".join(f"CAPE ≥ {floor}: {union_days[(g, floor)].right()}, "
                               f"{union_days[(g, floor)].taken()}, {union_days[(g, floor)].csi:4.2f}"
                               for floor in CAPE_FLOORS[1:])
            print(f"  {g:<32}{cells}")
        print(f"\n  sul giorno del luogo (il suo orologio, come l'app), CAPE ≥ {STORM_CAPE_JKG}: "
              "detti, giusti, presi, CSI, HSS")
        for g in groups:
            rows = [local_days_score[(g, name)] for name in local_names]
            if not rows[0].seen:
                continue
            print(f"  {f'{g} ({rows[0].seen} su {rows[0].n}, sempre {rows[0].always:.2f})':<48}" + "   ".join(
                f"{name}: {r.said}, {r.right()}, {r.taken()}, {r.csi:4.2f}, HSS {r.hss:4.2f}"
                for name, r in zip(local_names, rows)))
        print("\n  la parte del giorno, sui giorni che il livello dice (il codice tace): quanto spesso il "
              "temporale (TS o VCTS) cade nella parte detta, sui giorni detti e su quelli giusti")
        for g in groups:
            t = part_tally[g]
            if not t["detti"]:
                continue
            n, ok = t["detti"], t["giusti nel giorno"]
            spread = ", ".join(f"{k} {t[f'parti dette: {k}']}" for k in range(1, len(PARTS) + 1))
            print(f"  {g:<32}detti {n:>4}  giusti nel giorno {ok / n:4.0%}  "
                  f"nella parte detta {t['nella parte detta'] / n:4.0%} "
                  f"({t['nella parte detta'] / ok if ok else 0:4.0%} dei giusti)  "
                  f"o accanto {t['nella parte detta o accanto'] / n:4.0%}  "
                  f"il pomeriggio, detto sempre {t['il pomeriggio, detto sempre'] / n:4.0%}  "
                  f"(parti dette: {spread})")
    print("\nGELICIDIO, ora per ora (FZRA o FZDZ alla stazione)")
    for g in groups:
        rows = [freezing[(g, name)] for name in order["gelicidio"]]
        if not any(r.said or r.seen for r in rows):
            continue
        print(f" {g}")
        for name, r in zip(order["gelicidio"], rows):
            if r.said or r.seen:
                print(r.row(name))
    print("\n  quando il codice dice gelicidio, l'aeroporto ha visto:", dict(said_freezing))
    print("  quando l'aeroporto ha visto gelicidio, il codice diceva:", dict(seen_freezing))
    print("\n  per aeroporto (dette dalla regola / giuste entro un'ora / viste):")
    for icao, c in sorted(per_station.items()):
        if any(c.values()):
            print(f"   {icao}  temporale {c['temporale detto']:>4} / {c['temporale giusto entro un\'ora']:>4} / "
                  f"{c['temporale visto']:>4}    gelicidio {c['gelicidio detto']:>3} / "
                  f"{c['gelicidio giusto entro un\'ora']:>3} / {c['gelicidio visto']:>3}")


# --------------------------------------------------------------------------- i rovesci

# «Rovesci» (Fase 17.6, 19 nov 2026): rule 3 calls a rain a shower when `showers`, the model's
# convective part, is at least half of the liquid. ICON-D2 resolves convection and its
# `showers` is almost empty, ICON-EU parametrizes it: the same event is «Pioggia» on days 1-2 in
# the north of Italy and «Rovesci» from the third. The candidates read the air (CAPE) and the
# shape of the episode, which do not change with the model serving the hour. The truth: SH or
# TS at the station in the hour, on the hours the engine calls rain and the airport saw wet.
# Europe only: the stations of the United States do not write SH.
SHOWER_CAPE_FLOORS = (50, 100, 200)
ICON_D2 = PO_VALLEY | {"LSZH", "EDDM", "LOWW"}


def showers_report(data):
    """Rain or showers, against the SH and TS of the METARs (PLANNING, «Fase 17», point 2)."""
    scores = collections.defaultdict(Days)
    summary = collections.defaultdict(Days)   # (slice, period, rule), the storm hours out
    order = []
    hours_by_group = collections.Counter()
    seen_by_group = collections.Counter()

    def score(group, name, said, seen):
        if name not in order:
            order.append(name)
        scores[(group, name)].add(said, seen)

    for st in data["stations"]:
        icao = st["icao"]
        europe = len(icao) == 4 and icao[0] in "ELB"
        icao_world = len(icao) == 4 and not europe   # the tropics and Asia write SH too
        if not (europe or icao_world):
            continue
        h = st["forecast"]["hourly"]
        times = [dt.datetime.strptime(t, "%Y-%m-%dT%H:%M") for t in h["time"]]
        best = Series(h, "best_match")
        if not best.has("showers"):
            continue
        has_cape = best.has("cape")
        prob = (st.get("probability") or {}).get("hourly", {})
        pop_by_time = dict(zip(prob.get("time", []), prob.get("precipitation_probability") or []))
        truth = hazard_hours(st["metar"], times)
        place = ("pianura padana" if icao in PO_VALLEY
                 else "resto d'Italia" if icao.startswith("LI")
                 else "resto d'Europa" if europe else "fuori dall'Europa (METAR ICAO)")
        groups = [place, st["period"], f"{place}, {st['period']}"]
        if europe:
            groups += ["Europa", f"Europa, {st['period']}"]
        if icao in ICON_D2:
            groups += ["aeroporti di ICON-D2", f"aeroporti di ICON-D2, {st['period']}"]

        # The model's episodes: runs of consecutive hours with a measurable amount, and the
        # same on the hours the engine calls wet (measurable and probable).
        n = len(times)
        mm_at = [best("precipitation", i + 1) for i in range(n)]
        pop_at = [pop_by_time.get(h["time"][i + 1]) if i + 1 < n else None for i in range(n)]
        measurable = [m is not None and m >= MEASURABLE_MM - 1e-9 for m in mm_at]
        probable = [p is None or p >= PROBABLE_PCT for p in pop_at]
        engine_wet = [a and b for a, b in zip(measurable, probable)]

        def run_lengths(flags):
            out = [0] * len(flags)
            i = 0
            while i < len(flags):
                if not flags[i]:
                    i += 1
                    continue
                j = i
                while j < len(flags) and flags[j]:
                    j += 1
                for k in range(i, j):
                    out[k] = j - i
                i = j
            return out

        run_model = run_lengths(measurable)
        run_engine = run_lengths(engine_wet)

        for i in range(1, n - 2):
            now = truth[i]
            code = best("weather_code", i + 1)
            if not now["n"] or code is None or not engine_wet[i]:
                continue
            mm = mm_at[i]
            snow_water = (best("snowfall", i + 1) or 0.0) / SNOW_CM_PER_MM
            liquid = max(0.0, mm - snow_water)
            # Rule 3's rain branch only: not both phases measurable, the liquid dominant.
            if snow_water >= MEASURABLE_MM - 1e-9 and liquid >= MEASURABLE_MM - 1e-9:
                continue
            if snow_water > liquid:
                continue
            if code in FREEZING_CODES:
                continue
            if not now["falling"]:
                continue
            coded = code in THUNDER_CODES
            seen = now["sh"] or now["ts"]
            showers = best("showers", i + 1)
            today = showers is not None and min(showers, liquid) >= liquid / 2
            ends = [v for v in (best("cape", i), best("cape", i + 1)) if v is not None]
            cape = max(ends) if ends else None
            start_cape = best("cape", i)
            short_model = 1 <= run_model[i] <= 2
            short_engine = 1 <= run_engine[i] <= 2
            said = [("oggi: `showers` ≥ metà del liquido", today),
                    ("la forma sola: episodio di 1-2 ore (quantità del modello)", short_model),
                    ("la forma sola: episodio di 1-2 ore (ore bagnate del motore)", short_engine)]
            if has_cape and cape is not None:
                for floor in SHOWER_CAPE_FLOORS:
                    said.append((f"CAPE ≥ {floor} (il più alto dei due estremi)", cape >= floor))
                said.append(("CAPE ≥ 100 all'inizio dell'ora", start_cape is not None and start_cape >= 100))
                for floor in SHOWER_CAPE_FLOORS:
                    said.append((f"CAPE ≥ {floor} o episodio di 1-2 ore (modello)", cape >= floor or short_model))
                said.append(("CAPE ≥ 100 o episodio di 1-2 ore (motore)", cape >= 100 or short_engine))
                said.append(("CAPE ≥ 100 o `showers` ≥ metà", cape >= 100 or today))
                # The shape only in air with some energy: a short winter drizzle in stable air
                # is not a shower (the Po valley's winter: no SH or TS in two months).
                for floor in (10, 25, 50):
                    said.append((f"CAPE ≥ 100 o episodio di 1-2 ore con CAPE ≥ {floor} (motore)",
                                 cape >= 100 or (short_engine and cape >= floor)))
            for name, yes in said:
                summary[(place, st["period"], name)].add(yes, seen) if not coded else None
                if europe and not coded:
                    summary[("Europa", st["period"], name)].add(yes, seen)
                if icao in ICON_D2 and not coded:
                    summary[("aeroporti di ICON-D2", st["period"], name)].add(yes, seen)
            for with_storms in (True, False):
                if not with_storms and coded:
                    continue
                tag = "con le ore di temporale" if with_storms else "senza le ore di temporale (regola 1)"
                for g in groups:
                    key = f"{g} — {tag}"
                    hours_by_group[key] += 1
                    seen_by_group[key] += seen
                    for name, yes in said:
                        score(key, name, yes, seen)

    print("ROVESCI contro i METAR (SH o TS alla stazione nell'ora), sulle ore che il motore chiama "
          "pioggia e che l'aeroporto ha visto bagnate")
    for key in sorted(hours_by_group, key=lambda k: (k.split(" — ")[1], k)):
        print(f"\n {key}: {hours_by_group[key]} ore, SH/TS in {seen_by_group[key]} "
              f"({seen_by_group[key] / hours_by_group[key]:.0%}: «Rovesci» detto sempre farebbe CSI "
              f"{seen_by_group[key] / hours_by_group[key]:.2f}, HSS 0)")
        for name in order:
            r = scores.get((key, name))
            if r is None or not r.said:
                continue
            print(f"  {name:<58} dette {r.said:>5}  giuste {r.right()}  prese {r.taken()}  CSI {r.csi:4.2f}"
                  f"  HSS {r.hss:5.2f}  bias {r.bias:4.2f}")

    # The decision's table (17.6): the rules side by side, slice by slice and season by season,
    # the storm-coded hours out (rule 1's): CSI and, in brackets, the hours said.
    rules = ["oggi: `showers` ≥ metà del liquido",
             "CAPE ≥ 100 o episodio di 1-2 ore (motore)",
             "CAPE ≥ 100 o episodio di 1-2 ore con CAPE ≥ 10 (motore)",
             "CAPE ≥ 100 o episodio di 1-2 ore con CAPE ≥ 25 (motore)",
             "CAPE ≥ 100 (il più alto dei due estremi)",
             "CAPE ≥ 100 o `showers` ≥ metà"]
    short = ["oggi", "CAPE100|ep", "…ep≥10", "…ep≥25", "CAPE100", "CAPE100|sh"]
    slices = ["pianura padana", "resto d'Italia", "resto d'Europa", "aeroporti di ICON-D2", "Europa",
              "fuori dall'Europa (METAR ICAO)"]
    periods = sorted({p for (_, p, _) in summary})
    print("\nLA TAVOLA DELLA DECISIONE (senza le ore di temporale): CSI / HSS (ore dette); "
          "«sempre» è il CSI di «Rovesci» detto su ogni pioggia, la frequenza (HSS 0)")
    print(f"  {'fetta, periodo (viste)':<64}{'sempre':>8}" + "".join(f"{s:>19}" for s in short))
    for sl in slices:
        for p in periods:
            cells = [summary.get((sl, p, r)) for r in rules]
            if not any(c and (c.said or c.seen) for c in cells):
                continue
            first = next(c for c in cells if c)
            print(f"  {f'{sl}, {p} ({first.seen})':<64}{first.always:>8.2f}" + "".join(
                f"{f'{c.csi:.2f} / {c.hss:.2f} ({c.said})' if c else '–':>19}" for c in cells))


# --------------------------------------------------------------------------- il velato

#: Le soglie di «Velato» com'e' nell'app (`WeatherStateEngine.VEILED_COVER_PCT` e
#: `VEILED_LIGHT_PCT`, 17 nov 2026): la copertura da cui il cielo non ha buchi, e la luce
#: tolta sotto cui la regola 6 dice ancora parole di sole.
VEILED_COVER_PCT = 80
VEILED_LIGHT_PCT = 50


def light_taken(cc, l, m, h):
    """`CloudLayers.lightTaken` com'e' nell'app: la luce degli strati ([opacity]), mai piu'
    della copertura; senza strati, o con strati tutti a zero, la copertura."""
    if cc is None:
        return None
    if l is None or m is None or h is None or (l + m + h) <= 0:
        return cc
    return min(opacity(l, m, h), cc)


def sky_word(cc, light, cover_pct=VEILED_COVER_PCT, light_pct=VEILED_LIGHT_PCT):
    """La parola della regola 6 com'e' nell'app dal 17 nov 2026, con le soglie del velato date."""
    taken = round(light)
    if cc >= cover_pct and taken < light_pct:
        return "velato"
    return ("sereno" if taken < 20 else "quasi sereno" if taken < 50
            else "nuvoloso" if taken < 80 else "coperto")


def veiled_report(data):
    """«Velato», la misura ripetibile (17 nov 2026, PLANNING «Velato: il passo, pronto da
    eseguire»): sulle ore di luce asciutte con il satellite, il sole sopra 15° e niente nebbia
    detta (la regola 5 com'e' nel codice) o vista, il cielo del motore contro quello del
    satellite. Per ogni gruppo di ore: quante sono, quante volte il sole dominava (indice di
    serenita' da 0,7), c'era un po' (da 0,4) o non c'era, e l'indice mediano. A parte la
    pianura padana; per confronto le ore sotto il 50% di copertura e la soglia al 90%.

    Da rilanciare sull'inverno quando l'archivio del satellite lo avra': la misura di ottobre
    non dice cosa fa un velo con il sole basso di dicembre."""
    groups = collections.OrderedDict((name, collections.defaultdict(list)) for name in (
        "velato (copertura ≥ 80%, luce < 50%)",
        "  …di cui lo strato alto fa il cielo",
        "velato con la copertura ≥ 90%",
        "copertura ≥ 80%, «nuvoloso»",
        "copertura ≥ 80%, «coperto»",
        "per confronto, copertura < 50%",
    ))
    totals = collections.Counter()
    for st in data["stations"]:
        h = st["forecast"]["hourly"]
        times = [dt.datetime.strptime(t, "%Y-%m-%dT%H:%M") for t in h["time"]]
        obs = observations(st["metar"])
        sat = (st.get("satellite") or {}).get("hourly", {})
        sat_ghi = dict(zip(sat.get("time", []), sat.get("shortwave_radiation", [])))
        best = Series(h, "best_match")
        models = {m: Series(h, m) for m in (IFS, UKMO, KNMI, DMI)}
        has = {m for m, s in models.items() if s.has("visibility") or s.has("relative_humidity_2m")}
        cache = {}

        def witnesses_at(k):
            if k not in cache:
                cache[k] = [s for m, s in models.items() if m in has and not same_model(best, s, k)]
            return cache[k]

        zone = "pianura padana" if st["icao"] in PO_VALLEY else "altrove"
        for i in range(1, len(times) - 1):
            k = clearness(st["lat"], st["lon"], times[i + 1], sat_ghi.get(h["time"][i + 1]))
            truth = seen_sky(k)
            seen = observed_class(nearest(obs, times[i]))
            if truth is None or wet(best, i) or seen in ("precip", "fog"):
                continue
            cc = best("cloud_cover", i)
            if cc is None or votes_fog_now(best, witnesses_at, i):
                continue
            l, m, hi_ = (best(v, i) for v in ("cloud_cover_low", "cloud_cover_mid", "cloud_cover_high"))
            light = light_taken(cc, l, m, hi_)
            word = sky_word(cc, light)
            totals["tutto"] += 1
            totals[zone] += 1
            names = []
            if word == "velato":
                names.append("velato (copertura ≥ 80%, luce < 50%)")
                if hi_ is not None and hi_ >= max(l or 0, m or 0):
                    names.append("  …di cui lo strato alto fa il cielo")
            if sky_word(cc, light, cover_pct=90) == "velato":
                names.append("velato con la copertura ≥ 90%")
            if cc >= VEILED_COVER_PCT and word in ("nuvoloso", "coperto"):
                names.append(f"copertura ≥ 80%, «{word}»")
            if cc < 50:
                names.append("per confronto, copertura < 50%")
            for name in names:
                groups[name]["tutto"].append((truth, k))
                groups[name][zone].append((truth, k))

    print("«Velato» contro il satellite: ore di luce con il sole sopra 15°, asciutte, senza "
          "nebbia detta o vista")
    print(f"  ore: {totals['tutto']} in tutto, {totals['pianura padana']} in pianura padana\n")
    print(f"  {'':<40}{'dove':<16}{'ore':>6}{'quota':>8}{'sole':>7}{'un po’':>8}{'niente':>8}{'indice':>8}")
    for name, by in groups.items():
        for where in ("tutto", "pianura padana"):
            rows = by[where]
            if not rows:
                continue
            n = len(rows)
            c = collections.Counter(t for t, _ in rows)
            ks = sorted(k for _, k in rows)
            print(f"  {name if where == 'tutto' else '':<40}{where:<16}{n:>6}{n / totals[where]:>8.1%}"
                  f"{c['sunny'] / n:>7.0%}{c['partly'] / n:>8.0%}{c['cloudy'] / n:>8.0%}{ks[n // 2]:>8.2f}")


# ------------------------------------------------- più modelli nei numeri e nel cielo (Fase 18)

# The models of the mean (PLANNING, Fase 18, decision 3): best_match and the two global
# witnesses the app already downloads, at equal weight; KNMI and DMI only in the printed
# five-model mean. A witness that is best_match around the hour (`same_model`, the app's own
# test) or that has no number is left out, and the mean is of what remains.
BLEND_MODELS = (IFS, UKMO)
BLEND_FIVE = (IFS, UKMO, KNMI, DMI)
BLEND_DAYS = range(1, 8)
# The weight of the mean, from the hours counted from the report's moment: zero up to the
# first number, in a straight line to one at the second, full after. A is the criterion's
# (PLANNING, «I criteri, scritti prima dell'estate»); B and C are printed beside it.
BLEND_RAMPS = (("rampa A (24 → 72 h)", 24, 72), ("rampa B (48 h, a gradino)", 48, 48),
               ("rampa C (48 → 120 h)", 48, 120))
BLEND_CHANGE_C = (1, 2)
MEAN_OF_EXTREMES = "media degli estremi propri"


def blend_weight(day, start_h, full_h):
    """The ramp's weight on lead day [day], at the centre of its hours (12 + 24·(N − 1))."""
    h = 12 + 24 * (day - 1)
    if full_h <= start_h:
        return 0.0 if h < start_h else 1.0
    return min(1.0, max(0.0, (h - start_h) / (full_h - start_h)))


def lead_model(st, day, model):
    """[model]'s series for the app's day [day]: the archive (the first hours of every run)
    for day 1, the witnesses' runs (`previous_day<N-1>`) after; None without the column."""
    if day == 1:
        s = Series(st["forecast"]["hourly"], model)
    else:
        block = st.get("previous_runs")
        if not block:
            return None
        s = run_series(block, day, model)
    return s if s.has("temperature_2m") or s.has("cloud_cover") else None


def model_mean(best, others, var, i, need=None):
    """The mean of [var] at hour [i] of best_match and of the [others] that have it and are
    not best_match around the hour; None without best_match's own number. [need]: the
    variables a model must have all of to count (the sky's four)."""
    need = need or (var,)
    if any(best(v, i) is None for v in need):
        return None
    xs = [best(var, i)]
    for w in others:
        if w is None or any(w(v, i) is None for v in need) or same_model(best, w, i):
            continue
        xs.append(w(var, i))
    return sum(xs) / len(xs)


class Mae:
    def __init__(self):
        self.err = 0.0
        self.n = 0

    def add(self, said, seen):
        self.err += abs(said - seen)
        self.n += 1

    @property
    def value(self):
        return self.err / self.n if self.n else None


def blend_group(icao):
    return "pianura padana" if icao in PO_VALLEY else "altrove"


def by_period(data):
    out = collections.OrderedDict()
    for st in data["stations"]:
        out.setdefault(st["period"], []).append(st)
    return out


def blend_report(data):
    """The temperature of the mean of three models (PLANNING, Fase 18, «Cosa ho trovato»,
    point 1, and the criterion of 18.2): per lead day 1-7, the hourly error against the METAR
    within 30 minutes of best_match, of each witness, of the mean and of the ramps; the day's
    high and low (the UTC day with at least 18 hours of METAR, the extremes of the hours, as
    14.10); how often a run changes the same hour by 1 and 2 °C against the next day's; by
    group, the Po valley and the rest. The verdict of the criterion is printed per period: it
    decides on the summer 2026 only."""
    for period, stations in by_period(data).items():
        mae = collections.defaultdict(Mae)          # (group, day, variant)
        ext = collections.defaultdict(Mae)          # (group, day, variant, "max"/"min")
        changes = collections.defaultdict(collections.Counter)   # (day, variant)
        variants = ["best_match", "IFS", "UKMO", "media a tre"] + [r[0] for r in BLEND_RAMPS] + [
            "media a cinque", "rampa A, a cinque"]
        for st in stations:
            h = st["forecast"]["hourly"]
            times = [dt.datetime.strptime(t, "%Y-%m-%dT%H:%M") for t in h["time"]]
            obs = observations(st["metar"])
            temps = [None] * len(times)
            for i, t in enumerate(times):
                o = nearest(obs, t)
                temps[i] = None if o is None else o["temp_c"]
            group = blend_group(st["icao"])
            said = {}                                # (day, variant) -> list of values per hour
            for day in BLEND_DAYS:
                best = lead_model(st, day, "best_match")
                if best is None or not best.has("temperature_2m"):
                    continue
                ws = {m: lead_model(st, day, m) for m in BLEND_FIVE}
                three = [ws[m] for m in BLEND_MODELS]
                five = [ws[m] for m in BLEND_FIVE]
                cols = {v: [None] * len(times) for v in variants}
                for i in range(len(times)):
                    b = best("temperature_2m", i)
                    if b is None or any(w is None or w("temperature_2m", i) is None for w in three):
                        continue
                    m3 = model_mean(best, three, "temperature_2m", i)
                    m5 = model_mean(best, five, "temperature_2m", i)
                    cols["best_match"][i] = b
                    cols["IFS"][i] = ws[IFS]("temperature_2m", i)
                    cols["UKMO"][i] = ws[UKMO]("temperature_2m", i)
                    cols["media a tre"][i] = m3
                    for name, start_h, full_h in BLEND_RAMPS:
                        cols[name][i] = b + blend_weight(day, start_h, full_h) * (m3 - b)
                    cols["media a cinque"][i] = m5
                    cols["rampa A, a cinque"][i] = b + blend_weight(day, 24, 72) * (m5 - b)
                for v in variants:
                    said[(day, v)] = cols[v]
                    for i, x in enumerate(cols[v]):
                        if x is not None and temps[i] is not None:
                            mae[(group, day, v)].add(x, temps[i])
                # The day's high and low, UTC days whole in the series.
                by_date = collections.defaultdict(list)
                for i, t in enumerate(times):
                    by_date[t.date()].append(i)
                for idx in by_date.values():
                    seen = [temps[i] for i in idx if temps[i] is not None]
                    if len(idx) != 24 or len(seen) < MIN_METAR_HOURS:
                        continue
                    for v in variants:
                        xs = [cols[v][i] for i in idx]
                        if any(x is None for x in xs):
                            continue
                        ext[(group, day, v, "max")].add(max(xs), max(seen))
                        ext[(group, day, v, "min")].add(min(xs), min(seen))
                    # Printed, not the criterion's: the mean of the models' own extremes, the
                    # figure «Cosa ho trovato» gave (computed there without the copy test).
                    if any(cols["best_match"][i] is None for i in idx):
                        continue
                    highs, lows = [], []
                    for s in [best] + three:
                        xs = [s("temperature_2m", i) for i in idx]
                        if any(x is None for x in xs) or (s is not best and day_copy(best, s, idx)):
                            continue
                        highs.append(max(xs))
                        lows.append(min(xs))
                    ext[(group, day, MEAN_OF_EXTREMES, "max")].add(sum(highs) / len(highs), max(seen))
                    ext[(group, day, MEAN_OF_EXTREMES, "min")].add(sum(lows) / len(lows), min(seen))
            for day in range(1, 7):
                for v in ("best_match", "media a tre", "rampa A (24 → 72 h)"):
                    a, b = said.get((day, v)), said.get((day + 1, v))
                    if a is None or b is None:
                        continue
                    for x, y in zip(a, b):
                        if x is None or y is None:
                            continue
                        c = changes[(day, v)]
                        c["n"] += 1
                        for limit in BLEND_CHANGE_C:
                            c[limit] += abs(x - y) >= limit - 1e-9

        groups = ("tutti", "pianura padana", "altrove")

        def pooled(table, group, days, v, *rest):
            m = Mae()
            for g in (("pianura padana", "altrove") if group == "tutti" else (group,)):
                for d in days:
                    cell = table.get((g, d, v) + rest)
                    if cell:
                        m.err += cell.err
                        m.n += cell.n
            return m

        print(f"\nTEMPERATURA, la media dei modelli contro il METAR: {period}")
        print("  errore medio assoluto dell'ora, °C, per giorno di anticipo (1: l'archivio; N: previous_day(N−1))")
        for group in groups:
            print(f"\n  {group}")
            print(f"    {'':<28}" + "".join(f"{d:>7}" for d in BLEND_DAYS))
            print(f"    {'ore':<28}" + "".join(f"{pooled(mae, group, [d], 'best_match').n:>7}" for d in BLEND_DAYS))
            for v in variants:
                cells = [pooled(mae, group, [d], v).value for d in BLEND_DAYS]
                print(f"    {v:<28}" + "".join("      —" if c is None else f"{c:7.2f}" for c in cells))
        print("\n  massima e minima del giorno (giorno UTC con almeno 18 ore di METAR), errore medio, °C: gli estremi"
              " delle ore della serie, il criterio; sotto, la media degli estremi propri dei modelli")
        for group in groups:
            for kind in ("max", "min"):
                print(f"    {group + ', ' + ('massima' if kind == 'max' else 'minima'):<28}"
                      + "".join(f"{d:>7}" for d in BLEND_DAYS) + f"{'giorni':>9}")
                for v in ("best_match", "media a tre", "rampa A (24 → 72 h)", MEAN_OF_EXTREMES):
                    cells = [pooled(ext, group, [d], v, kind).value for d in BLEND_DAYS]
                    n = pooled(ext, group, [1], v, kind).n
                    print(f"      {v:<26}" + "".join("      —" if c is None else f"{c:7.2f}" for c in cells)
                          + f"{n:>9}")
        print("\n  le corse che cambiano: ore in cui la stessa ora cambia di 1 o 2 °C o più fra il giorno N e il N+1")
        print(f"    {'':<28}" + "".join(f"{f'{d}→{d + 1}':>14}" for d in range(1, 7)))
        for v in ("best_match", "media a tre", "rampa A (24 → 72 h)"):
            cells = []
            for d in range(1, 7):
                c = changes[(d, v)]
                cells.append("—" if not c["n"] else
                             f"{c[1] / c['n']:.1%} {c[2] / c['n']:.1%}")
            print(f"    {v:<28}" + "".join(f"{x:>14}" for x in cells))

        # The criterion of 18.2, as written before the summer's numbers.
        ramp = "rampa A (24 → 72 h)"
        base, new = pooled(mae, "tutti", range(5, 8), "best_match"), pooled(mae, "tutti", range(5, 8), ramp)
        gain = 1 - new.value / base.value if base.n and new.n else None
        a = gain is not None and gain >= 0.05
        worst = []
        for group in ("pianura padana", "altrove"):
            for d in BLEND_DAYS:
                b, r = pooled(mae, group, [d], "best_match").value, pooled(mae, group, [d], ramp).value
                if b is not None and r is not None:
                    worst.append((r - b, group, d))
        worst.sort(reverse=True)
        b_ok = bool(worst) and worst[0][0] <= 0.02 + 1e-9
        c_cells = []
        for group in ("pianura padana", "altrove"):
            for kind in ("max", "min"):
                b = pooled(ext, group, range(4, 8), "best_match", kind).value
                r = pooled(ext, group, range(4, 8), ramp, kind).value
                c_cells.append((group, kind, b, r))
        c_ok = all(b is not None and r is not None and r <= b + 1e-9 for _, _, b, r in c_cells)
        print("\n  CRITERIO 18.2 su questo periodo (decide solo l'estate 2026), con la rampa A:")
        print(f"    (a) giorni 5–7: {base.value:.3f} → {new.value:.3f} °C, {gain:+.1%} di errore in meno "
              f"(serve ≥ 5%): {'sì' if a else 'no'}" if gain is not None else "    (a) senza ore")
        if worst:
            print(f"    (b) il giorno e il gruppo peggiore: {worst[0][1]}, giorno {worst[0][2]}, "
                  f"{worst[0][0]:+.3f} °C (al più +0,02): {'sì' if b_ok else 'no'}")
        print("    (c) massima e minima dei giorni 4–7: " + "; ".join(
            f"{g} {('massima' if k == 'max' else 'minima')} {b:.2f} → {r:.2f}" for g, k, b, r in c_cells
            if b is not None and r is not None) + f": {'sì' if c_ok else 'no'}")
        print("        stampata, non decide: la media degli estremi propri dei modelli, giorni 4–7: " + "; ".join(
            f"{g} {('massima' if k == 'max' else 'minima')} {pooled(ext, g, range(4, 8), 'best_match', k).value:.2f} → "
            f"{pooled(ext, g, range(4, 8), MEAN_OF_EXTREMES, k).value:.2f}"
            for g in ("pianura padana", "altrove") for k in ("max", "min")
            if pooled(ext, g, range(4, 8), MEAN_OF_EXTREMES, k).n))
        print(f"    → la media della temperatura {'ENTRA' if a and b_ok and c_ok else 'NON ENTRA'} su questo periodo")


def hss(confusion, classes=("sunny", "partly", "cloudy")):
    """Heidke's skill over the three skies: the right share against the share chance
    would get with the same proportions said and seen."""
    n = sum(confusion.values())
    if not n:
        return None
    right = sum(confusion[(c, c)] for c in classes) / n
    chance = sum(sum(confusion[(c, t)] for t in classes) * sum(confusion[(s, c)] for s in classes)
                 for c in classes) / n / n
    return (right - chance) / (1 - chance) if chance < 1 else None


def metar_okta(o_raw):
    """The cover a METAR reports, in okta, from its most covering layer: FEW 1-2, SCT 3-4,
    BKN 5-7, OVC 8, as the middle of each; NSC, NCD, CLR and SKC are none, a vertical
    visibility is a sky not seen, and a report without a layer says nothing."""
    covers = [(o_raw.get(f"skyc{k}") or "").strip() for k in range(1, 5)]
    covers = [c for c in covers if c and c not in ("null", "///", "M")]
    if not covers or "VV" in covers:
        return None
    okta = {"FEW": 1.5, "SCT": 3.5, "BKN": 6.0, "OVC": 8.0, "NSC": 0.0, "NCD": 0.0, "CLR": 0.0,
            "SKC": 0.0, "CAVOK": 0.0}
    xs = [okta[c] for c in covers if c in okta]
    return max(xs) if xs else None


def okta_class(okta):
    return ("0" if okta < 0.5 else "FEW" if okta < 2.5 else "SCT" if okta < 4.5
            else "BKN" if okta < 7.5 else "OVC")


SKY_MODELS = ["best_match", "icon_eu", "icon_d2", IFS, UKMO, KNMI, DMI]


def sky_blend_report(data):
    """The sky of the mean of three models (PLANNING, Fase 18, «Cosa ho trovato», point 2,
    and the criterion of 18.3): on the daylight hours of day 1 (the archive, which has the
    layers) with the sun above 15° and no precipitation or fog seen, the sky from the light
    the layers take (`opacity`) for each model and for the mean of best_match, IFS and UKMO,
    against the satellite (§11 of STATES); days 2-7 on the total cover alone; the cover
    against the METAR's okta by day and by night; the share of «Velato»."""
    names = SKY_MODELS + ["media a tre", "media a cinque"]
    for period, stations in by_period(data).items():
        conf = collections.defaultdict(collections.Counter)    # (group, name) -> (said, truth)
        lead_conf = collections.defaultdict(collections.Counter)  # (group, day, name)
        okta = collections.defaultdict(Mae)
        okta_hit = collections.defaultdict(collections.Counter)
        veiled = collections.defaultdict(collections.Counter)
        for st in stations:
            h = st["forecast"]["hourly"]
            times = [dt.datetime.strptime(t, "%Y-%m-%dT%H:%M") for t in h["time"]]
            obs = observations(st["metar"])
            raw = sorted(((parse_time(r["valid"]), r) for r in st["metar"]), key=lambda x: x[0])
            sat = (st.get("satellite") or {}).get("hourly", {})
            sat_ghi = dict(zip(sat.get("time", []), sat.get("shortwave_radiation", [])))
            group = blend_group(st["icao"])
            series = {m: Series(h, m) for m in SKY_MODELS}
            best = series["best_match"]
            three = [series[IFS], series[UKMO]]
            five = [series[m] for m in BLEND_FIVE]
            layers = ("cloud_cover", "cloud_cover_low", "cloud_cover_mid", "cloud_cover_high")

            def mean_sky(others, i):
                return [model_mean(best, others, v, i, need=layers) for v in layers]

            for i in range(1, len(times) - 1):
                k = clearness(st["lat"], st["lon"], times[i + 1], sat_ghi.get(h["time"][i + 1]))
                truth = seen_sky(k)
                o = nearest(obs, times[i])
                seen = observed_class(o)
                if seen in ("precip", "fog"):
                    continue
                m3 = mean_sky(three, i)
                # The cover against the METAR, day and night: the number of the tile.
                r = nearest(raw, times[i])
                ok = None if r is None else metar_okta(r)
                if ok is not None and m3[0] is not None:
                    when = "giorno" if cos_zenith(st["lat"], st["lon"], times[i]) > 0 else "notte"
                    for name, cc in (("best_match", best("cloud_cover", i)), ("media a tre", m3[0])):
                        okta[(when, name)].add(cc / 12.5, ok)
                        okta_hit[(when, name)]["n"] += 1
                        okta_hit[(when, name)]["giusto"] += okta_class(cc / 12.5) == okta_class(ok)
                if truth is None:
                    continue
                for name in SKY_MODELS:
                    s = series[name]
                    l, m, hi_ = (s(v, i) for v in layers[1:])
                    said = sky_bucket(opacity(l, m, hi_))
                    if said is not None:
                        conf[(group, name)][(said, truth)] += 1
                if None not in m3:
                    conf[(group, "media a tre")][(sky_bucket(opacity(*m3[1:])), truth)] += 1
                    for name, (cc, l, m, hi_) in (("best_match", [best(v, i) for v in layers]),
                                                  ("media a tre", m3)):
                        word = sky_word(cc, light_taken(cc, l, m, hi_))
                        veiled[(group, name)]["n"] += 1
                        if word == "velato":
                            veiled[(group, name)]["velato"] += 1
                            veiled[(group, name)][truth] += 1
                m5 = mean_sky(five, i)
                if None not in m5:
                    conf[(group, "media a cinque")][(sky_bucket(opacity(*m5[1:])), truth)] += 1
            # Days 1-7 on the total cover alone: the runs have no layers (14.4).
            for day in BLEND_DAYS:
                b = lead_model(st, day, "best_match")
                if b is None or not b.has("cloud_cover"):
                    continue
                ws = [lead_model(st, day, m) for m in BLEND_MODELS]
                for i in range(1, len(times) - 1):
                    k = clearness(st["lat"], st["lon"], times[i + 1], sat_ghi.get(h["time"][i + 1]))
                    truth = seen_sky(k)
                    if truth is None or observed_class(nearest(obs, times[i])) in ("precip", "fog"):
                        continue
                    if b("cloud_cover", i) is None or any(w is None or w("cloud_cover", i) is None for w in ws):
                        continue
                    lead_conf[(group, day, "best_match")][(sky_bucket(b("cloud_cover", i)), truth)] += 1
                    mc = model_mean(b, ws, "cloud_cover", i)
                    lead_conf[(group, day, "media a tre")][(sky_bucket(mc), truth)] += 1

        def merged(table, group, *key):
            out = collections.Counter()
            for g in (("pianura padana", "altrove") if group == "tutti" else (group,)):
                out.update(table.get((g,) + key, collections.Counter()))
            return out

        def line(c):
            n = sum(c.values())
            if not n:
                return "—"
            right = sum(c[(x, x)] for x in ("sunny", "partly", "cloudy")) / n
            said = [sum(c[(x, t)] for t in ("sunny", "partly", "cloudy")) / n for x in ("sunny", "partly", "cloudy")]
            seen = [sum(c[(s, x)] for s in ("sunny", "partly", "cloudy")) / n for x in ("sunny", "partly", "cloudy")]
            wrong_sun = c[("cloudy", "sunny")] / n
            return (f"ore {n:>6}  giuste {right:5.1%}  HSS {hss(c):5.3f}  detti {said[0]:3.0%}/{said[1]:3.0%}/{said[2]:3.0%}"
                    f"  visti {seen[0]:3.0%}/{seen[1]:3.0%}/{seen[2]:3.0%}  «niente sole» col sole {wrong_sun:5.1%}")

        print(f"\nCIELO, la media dei modelli contro il satellite: {period}")
        print("  giorno 1, ore di luce col sole sopra 15°, senza precipitazione né nebbia viste; "
              "il cielo dalla luce degli strati (opacity): sole / un po' / niente")
        for group in ("tutti", "pianura padana", "altrove"):
            print(f"\n  {group}")
            for name in names:
                print(f"    {SHORT.get(name, name):<16}{line(merged(conf, group, name))}")
        print("\n  giorni 1–7 sulla sola copertura totale (1: l'archivio; N: previous_day(N−1))")
        for group in ("tutti", "pianura padana", "altrove"):
            for name in ("best_match", "media a tre"):
                cells = []
                for day in BLEND_DAYS:
                    c = merged(lead_conf, group, day, name)
                    n = sum(c.values())
                    cells.append("—" if not n else
                                 f"{sum(c[(x, x)] for x in ('sunny', 'partly', 'cloudy')) / n:.1%} {hss(c):.2f}")
                print(f"    {group + ', ' + name:<30}" + "".join(f"{x:>13}" for x in cells))
        print("\n  la copertura contro le okta del METAR (lo strato più coperto; FEW 1–2, SCT 3–4, BKN 5–7, OVC 8)")
        for when in ("giorno", "notte"):
            for name in ("best_match", "media a tre"):
                m, c = okta[(when, name)], okta_hit[(when, name)]
                if m.n:
                    print(f"    {when:<8}{name:<14} ore {m.n:>6}  errore {m.value:4.2f} okta  "
                          f"classe giusta {c['giusto'] / c['n']:5.1%}")
        print("\n  «Velato» (copertura ≥ 80%, luce < 50%): quota delle ore e che cosa ha visto il satellite")
        for group in ("tutti", "pianura padana", "altrove"):
            for name in ("best_match", "media a tre"):
                c = merged(veiled, group, name)
                if c["n"]:
                    v = c["velato"]
                    seen = "" if not v else (f"  sole {c['sunny'] / v:3.0%} un po' {c['partly'] / v:3.0%} "
                                             f"niente {c['cloudy'] / v:3.0%}")
                    print(f"    {group + ', ' + name:<30} {v:>5} ore su {c['n']:>6} ({v / c['n']:4.1%}){seen}")

        # The criterion of 18.3, as written before the summer's numbers.
        def score(group, name):
            c = merged(conf, group, name)
            n = sum(c.values())
            return (sum(c[(x, x)] for x in ("sunny", "partly", "cloudy")) / n, hss(c), c[("cloudy", "sunny")], n) if n else None

        allb, allm = score("tutti", "best_match"), score("tutti", "media a tre")
        print("\n  CRITERIO 18.3 su questo periodo (decide solo l'estate 2026):")
        if not allb or not allm:
            print("    senza ore")
            continue
        a = allm[0] - allb[0] >= 0.05 - 1e-9 and allm[1] - allb[1] >= 0.05 - 1e-9
        print(f"    (a) ore giuste {allb[0]:.1%} → {allm[0]:.1%} (≥ +5 punti), HSS {allb[1]:.3f} → {allm[1]:.3f} "
              f"(≥ +0,05): {'sì' if a else 'no'}")
        b_ok = True
        parts = []
        for group in ("pianura padana", "altrove"):
            gb, gm = score(group, "best_match"), score(group, "media a tre")
            if gb and gm:
                ok = gm[0] >= gb[0] - 1e-9 and gm[1] >= gb[1] - 1e-9
                b_ok &= ok
                parts.append(f"{group} {gb[0]:.1%} → {gm[0]:.1%}, HSS {gb[1]:.3f} → {gm[1]:.3f}")
        print(f"    (b) {'; '.join(parts)}: {'sì' if b_ok else 'no'}")
        c_ok = allm[2] / allm[3] <= allb[2] / allb[3] + 1e-12
        print(f"    (c) «niente sole» col sole (k ≥ 0,7): {allb[2]} ore ({allb[2] / allb[3]:.1%}) → {allm[2]} "
              f"({allm[2] / allm[3]:.1%}): {'sì' if c_ok else 'no'}")
        print(f"    → la media del cielo {'ENTRA' if a and b_ok and c_ok else 'NON ENTRA'} su questo periodo")


# ------------------------------------------------- il pareggio delle parti del giorno (23 nov 2026)

TIE_PARTS = ((6, 12, "mattina"), (12, 18, "pomeriggio"))
TIE_ORDER = ("sun", "sun_and_cloud", "grey")   # dal più leggero al più pesante, come `OpenDaySentence.Look`
# I codici di cielo dal più leggero al più pesante, come `WmoCode.severity` (il velato fra quasi
# sereno e nuvoloso, STATES §3 regola 6).
TIE_SEVERITY = ("sereno", "quasi sereno", "velato", "nuvoloso", "coperto")


def tie_look(word):
    """Il «look» della frase del giorno (`OpenDaySentence.look`): sereno, quasi sereno e velato
    sono il sole, nuvoloso il sole e le nuvole, coperto il grigio."""
    return {"sereno": "sun", "quasi sereno": "sun", "velato": "sun", "nuvoloso": "sun_and_cloud",
            "coperto": "grey"}[word]


def seen_look(truth):
    return {"sunny": "sun", "partly": "sun_and_cloud", "cloudy": "grey"}[truth]


def sky_ties_report(data):
    """Il pareggio fra i cieli di una parte del giorno (PLANNING, «Le tre cose del 23 nov 2026»,
    il criterio scritto prima dei numeri): per aeroporto, giorno e parte (mattina 6–12,
    pomeriggio 12–18 locali), le ore di luce del giorno 1 con il sole sopra 15° e senza
    precipitazione né nebbia viste votano il loro cielo, com'è nell'app dal 23 nov 2026 (la
    media di `best_match`, IFS e UKMO, la luce presa, il velato); dove due cieli pareggiano, il
    cielo detto con il pareggio al più pesante (oggi) e al più leggero, contro il satellite. Per
    ogni regola: le ore delle parti in pareggio in cui il satellite vede il cielo detto, e le
    parti in cui il cielo detto è quello che il satellite vede più spesso."""
    for period, stations in by_period(data).items():
        tally = collections.defaultdict(collections.Counter)
        for st in stations:
            zone = zone_of(st["icao"])
            if zone is None:
                continue
            h = st["forecast"]["hourly"]
            times = [dt.datetime.strptime(t, "%Y-%m-%dT%H:%M") for t in h["time"]]
            obs = observations(st["metar"])
            sat = (st.get("satellite") or {}).get("hourly", {})
            sat_ghi = dict(zip(sat.get("time", []), sat.get("shortwave_radiation", [])))
            best = Series(h, "best_match")
            three = [Series(h, IFS), Series(h, UKMO)]
            layers = ("cloud_cover", "cloud_cover_low", "cloud_cover_mid", "cloud_cover_high")
            group = blend_group(st["icao"])
            parts = collections.defaultdict(list)
            days = collections.defaultdict(list)
            for i in range(1, len(times) - 1):
                k = clearness(st["lat"], st["lon"], times[i + 1], sat_ghi.get(h["time"][i + 1]))
                truth = seen_sky(k)
                if truth is None or observed_class(nearest(obs, times[i])) in ("precip", "fog"):
                    continue
                sky = [model_mean(best, three, v, i, need=layers) for v in layers]
                if None in sky:
                    continue
                cc, l, m, hi_ = sky
                word = sky_word(cc, light_taken(cc, l, m, hi_))
                said = tie_look(word)
                local = times[i].replace(tzinfo=dt.timezone.utc).astimezone(zone)
                for start, end, name in TIE_PARTS:
                    if start <= local.hour < end:
                        parts[(local.date(), name)].append((said, seen_look(truth)))
                days[local.date()].append((word, seen_look(truth)))
            # The day's label (`DayLabel`, step 3): the codes vote, a tie by severity.
            for votes in days.values():
                if len(votes) < 2:
                    continue
                count = collections.Counter(word for word, _ in votes)
                top = max(count.values())
                tied = sorted((w for w in count if count[w] == top), key=TIE_SEVERITY.index)
                seen = collections.Counter(truth for _, truth in votes)
                t = tally[("tutti", "giorno (etichetta)")]
                t["parti"] += 1
                if len(tied) < 2:
                    continue
                t["pareggi"] += 1
                t["ore"] += len(votes)
                seen_top = max(seen.values())
                for rule, word in (("pesante", tied[-1]), ("leggero", tied[0])):
                    look = tie_look(word)
                    t[rule + " ore"] += seen[look]
                    t[rule + " parti"] += seen[look] == seen_top
            for (_, name), votes in parts.items():
                if len(votes) < 2:
                    continue
                count = collections.Counter(said for said, _ in votes)
                top = max(count.values())
                tied = [look for look in TIE_ORDER if count[look] == top]
                seen = collections.Counter(truth for _, truth in votes)
                seen_top = max(seen.values())
                for key in (("tutti", "tutte"), (group, "tutte"), ("tutti", name)):
                    t = tally[key]
                    t["parti"] += 1
                    if len(tied) < 2:
                        continue
                    t["pareggi"] += 1
                    t["ore"] += len(votes)
                    for rule, look in (("pesante", tied[-1]), ("leggero", tied[0])):
                        t[rule + " ore"] += seen[look]
                        t[rule + " parti"] += seen[look] == seen_top
                        t[rule + " grigio col sole"] += look == "grey" and seen["sun"] == seen_top
                        t[rule + " sole col grigio"] += look == "sun" and seen["grey"] == seen_top
        print(f"\nIL PAREGGIO DELLE PARTI DEL GIORNO: {period}")
        print("  le parti (mattina, pomeriggio) del giorno 1 con almeno due ore di luce misurabili; "
              "il cielo della media dei tre modelli contro il satellite")
        print(f"  {'':<26}{'parti':>7}{'pareggi':>9}{'ore':>7}   {'al più pesante (oggi)':<34}{'al più leggero':<34}")
        for key in sorted(tally, key=lambda k: (k[0] != "tutti", k)):
            t = tally[key]
            if not t["pareggi"]:
                continue
            cells = []
            for rule in ("pesante", "leggero"):
                cells.append(f"ore {t[rule + ' ore'] / t['ore']:5.1%} parti {t[rule + ' parti'] / t['pareggi']:5.1%}")
            print(f"  {key[0] + ', ' + key[1]:<26}{t['parti']:>7}{t['pareggi']:>9}{t['ore']:>7}   {cells[0]:<34}{cells[1]:<34}")
        d = tally[("tutti", "giorno (etichetta)")]
        if d["pareggi"]:
            better = d["leggero ore"] > d["pesante ore"]
            print(f"  → l'etichetta del giorno: il pareggio al più leggero {'VINCE' if better else 'NON VINCE'} sulle ore "
                  f"({d['pesante ore'] / d['ore']:.1%} → {d['leggero ore'] / d['ore']:.1%}, {d['pareggi']} giorni in pareggio)")
        t = tally[("tutti", "tutte")]
        if t["pareggi"]:
            print(f"  «grigio» detto dove il satellite vede soprattutto sole: pesante {t['pesante grigio col sole']}, "
                  f"leggero {t['leggero grigio col sole']}; «sole» detto dove vede soprattutto grigio: "
                  f"pesante {t['pesante sole col grigio']}, leggero {t['leggero sole col grigio']}")
            better = t["leggero ore"] > t["pesante ore"]
            print(f"  → criterio, su questo periodo: il pareggio al più leggero {'VINCE' if better else 'NON VINCE'} sulle ore "
                  f"({t['pesante ore'] / t['ore']:.1%} → {t['leggero ore'] / t['ore']:.1%})")



# A light shower: the engine's SHOWERS_SLIGHT, under 2.5 mm/h of liquid (the AMS's light rain).
LIGHT_SHOWER_MM = 2.5
# Under this chance a light shower is a possibility of its hour (the NWS's «likely», rule 4's).
LIKELY_PCT = 60
# The day's label (DayLabel): wet hours that bring 1 mm or run for three hours.
WET_DAY_MM = 1.0
WET_DAY_HOURS = 3


def possible_showers_report(data):
    """How often the airport sees rain in the hours the app calls a possible shower, against the
    other classes measured the same way (6 dic 2026, PLANNING, «I rovesci possibili»); then the
    days those hours alone label «Rovesci»."""
    classes = ["rovescio debole (< 60%, < 2,5 mm): «Rovesci possibili»",
               "gli altri rovesci",
               "pioggia non rovescio, < 60% e < 1 mm",
               "pioggia non rovescio, il resto",
               "«Pioggia possibile» (regola 4)"]
    hours = collections.defaultdict(lambda: [0, 0])   # (slice, period, class) -> [n, seen]
    days = collections.defaultdict(lambda: [0, 0])    # (slice, kind) -> [days, seen]
    for st in data["stations"]:
        icao = st["icao"]
        if not (len(icao) == 4 and icao[0] in "ELB"):
            continue
        h = st["forecast"]["hourly"]
        best = Series(h, "best_match")
        if not best.has("cape"):
            continue
        times = [dt.datetime.strptime(t, "%Y-%m-%dT%H:%M") for t in h["time"]]
        prob = (st.get("probability") or {}).get("hourly", {})
        pop_by_time = dict(zip(prob.get("time", []), prob.get("precipitation_probability") or []))
        truth = hazard_hours(st["metar"], times)
        zone = zone_of(icao)
        place = ("pianura padana" if icao in PO_VALLEY
                 else "resto d'Italia" if icao.startswith("LI") else "resto d'Europa")
        n = len(times)
        mm_at = [best("precipitation", i + 1) for i in range(n)]
        pop_at = [pop_by_time.get(h["time"][i + 1]) if i + 1 < n else None for i in range(n)]
        wet = [m is not None and m >= MEASURABLE_MM - 1e-9 and (p is None or p >= PROBABLE_PCT)
               for m, p in zip(mm_at, pop_at)]

        def episode(i):
            a = b = i
            while a > 0 and wet[a - 1]:
                a -= 1
            while b + 1 < n and wet[b + 1]:
                b += 1
            return b - a + 1

        by_day = collections.defaultdict(lambda: {"weak": [], "other": [], "hazard": False, "seen": False,
                                                  "reports": 0})
        for i in range(1, n - 2):
            local = times[i].replace(tzinfo=dt.timezone.utc).astimezone(zone).date() if zone else times[i].date()
            day = by_day[local]
            now = truth[i]
            day["reports"] += now["n"]
            day["seen"] |= now["falling"]
            code = best("weather_code", i + 1)
            if code in THUNDER_CODES or code in FREEZING_CODES:
                day["hazard"] = True
                continue
            mm, pop = mm_at[i], pop_at[i]
            if mm is None:
                continue
            cls = None
            if wet[i]:
                snow_water = (best("snowfall", i + 1) or 0.0) / SNOW_CM_PER_MM
                liquid = max(0.0, mm - snow_water)
                rain = not (snow_water >= MEASURABLE_MM - 1e-9 and liquid >= MEASURABLE_MM - 1e-9) and liquid >= snow_water
                ends = [v for v in (best("cape", i), best("cape", i + 1)) if v is not None]
                cape = max(ends) if ends else None
                shower = rain and cape is not None and (cape >= 100 or (episode(i) <= 2 and cape >= 10))
                weak = shower and pop is not None and pop < LIKELY_PCT and liquid < LIGHT_SHOWER_MM
                day["weak" if weak else "other"].append(mm)
                if rain and cape is not None:
                    cls = (classes[0] if weak else classes[1] if shower
                           else classes[2] if pop is not None and pop < LIKELY_PCT and mm < 1.0 else classes[3])
            elif pop is not None and pop >= LIKELY_PCT and (best("snowfall", i + 1) or 0.0) == 0.0:
                cls = classes[4]
            # Two reports in the hour, as Europe's airports write them: the classes are compared
            # on the same sampling.
            if cls is None or now["n"] < 2:
                continue
            for group in (place, "Europa"):
                for period in (st["period"], "tutto"):
                    r = hours[(group, period, cls)]
                    r[0] += 1
                    r[1] += now["falling"]

        def labels(mms):
            return len(mms) >= WET_DAY_HOURS or sum(mms) >= WET_DAY_MM

        for day in by_day.values():
            if day["hazard"] or not day["reports"]:
                continue
            if labels(day["other"]):
                kind = "«Rovesci» o pioggia anche senza i rovesci deboli"
            elif labels(day["other"] + day["weak"]):
                kind = "«Rovesci» per i soli rovesci deboli"
            elif day["weak"]:
                kind = "rovesci deboli che non fanno l'etichetta"
            else:
                continue
            for group in (place, "Europa"):
                r = days[(group, kind)]
                r[0] += 1
                r[1] += day["seen"]

    print("ROVESCI POSSIBILI contro i METAR: quanto spesso l'aeroporto vede qualcosa cadere nell'ora "
          "(due METAR l'ora, solo Europa)")
    groups = ["pianura padana", "resto d'Italia", "resto d'Europa", "Europa"]
    periods = sorted({p for (_, p, _) in hours if p != "tutto"}) + ["tutto"]
    for group in groups:
        print(f"\n {group}")
        for period in periods:
            print(f"  {period}")
            for cls in classes:
                r = hours.get((group, period, cls))
                if r and r[0]:
                    print(f"    {cls:<58} ore {r[0]:>5}  piove {r[1] / r[0]:4.0%}")
    print("\nI GIORNI (giorno del luogo, senza i giorni con un'ora di temporale o di gelicidio): "
          "se e' piovuto quel giorno")
    for group in groups:
        for kind in ("«Rovesci» per i soli rovesci deboli", "rovesci deboli che non fanno l'etichetta",
                     "«Rovesci» o pioggia anche senza i rovesci deboli"):
            r = days.get((group, kind))
            if r and r[0]:
                print(f"  {group:<16} {kind:<50} giorni {r[0]:>5}  piove {r[1] / r[0]:4.0%}")


# The reports that read one or more files and sum their periods, by the flag that asks for one.

# ----------------------------------------------------- il gelo della sera e quel che copre

LADDER_READS = (18, 20, 22)
LADDER_UMBRELLA_PCT = 70
LADDER_MAYBE_PCT = 50
LADDER_WET_PCT = 20
LADDER_WIND_KPH = 39.0


def frost_ladder_report(data):
    """The evening's frost rung against what it covers (12 dic 2026, PLANNING, «La review di gelo e
    brina», «Il gelo dopo la nebbia»). Until that day the ladder said «Gelo stanotte, minima…»
    (rung 4) when the hour is over zero and the night to ten the next morning freezes, and under
    it, unsaid that evening, the fog on the way within twelve hours (5), a strong wind later today
    (6), rain possible today (7) and tomorrow's umbrella (8). Since then the fog and the frost are
    said in the order they come: «prima del gelo» counts the covered fogs that come before the air
    starts to freeze, or freezing ones (which say the frost too) by the night's coldest hour: the
    ones the sentence now says first («detta prima»). Read at 18:30, 20:30 and
    22:30 local on the day-one forecast, as `HeadlineEngine` reads it: the air of the hour's row,
    the fog of the two models' votes (rule 5, `votes_fog_now`), the umbrella a wet hour at 70% or
    more, rain possible an hour at 50% or more. Evenings whose ladder speaks before the frost (wet
    now, the umbrella of the next six hours) are left out: there the frost is unsaid anyway. Then,
    for what the frost covered, what the airport saw: fog in the twelve hours, precipitation
    tomorrow, and the air at zero or under in the night."""
    tables = collections.OrderedDict()

    def table(key):
        return tables.setdefault(key, collections.Counter())

    for st in data["stations"]:
        zone = zone_of(st["icao"])
        if zone is None:
            continue
        h = st["forecast"]["hourly"]
        times = [dt.datetime.strptime(t, "%Y-%m-%dT%H:%M").replace(tzinfo=dt.timezone.utc) for t in h["time"]]
        index = {t: k for k, t in enumerate(times)}
        prob_h = (st.get("probability") or {}).get("hourly") or {}
        prob_at = {dt.datetime.strptime(t, "%Y-%m-%dT%H:%M").replace(tzinfo=dt.timezone.utc): p
                   for t, p in zip(prob_h.get("time", []), prob_h.get("precipitation_probability", []))}
        obs = observations(st["metar"])
        best = Series(h, "best_match")
        models = {m: Series(h, m) for m in VOTES_WITNESSES}
        has = {m for m, s_ in models.items() if s_.has("visibility") or s_.has("relative_humidity_2m")}
        cache = {}

        def witnesses_at(k):
            if k not in cache:
                cache[k] = [models[m] for m in VOTES_WITNESSES if m in has and not same_model(best, models[m], k)]
            return cache[k]

        fog_cache = {}

        def fog(k):
            if k not in fog_cache:
                fog_cache[k] = 0 <= k < len(times) and votes_fog_now(best, witnesses_at, k)
            return fog_cache[k]

        def chance(k):
            return prob_at.get(times[k]) if 0 <= k < len(times) else None

        def wet_hour(k):
            c = chance(k)
            return wet(best, k) and c is not None and c >= LADDER_WET_PCT

        def umbrella(k):
            c = chance(k)
            return wet(best, k) and c is not None and c >= LADDER_UMBRELLA_PCT

        def local(k):
            return times[k].astimezone(zone)

        group = "pianura padana" if st["icao"] in PO_VALLEY else "altrove"
        first_day = local(0).date() + dt.timedelta(days=1)
        last_day = local(len(times) - 1).date() - dt.timedelta(days=2)
        day = first_day
        while day <= last_day:
            for hour in LADDER_READS:
                at = dt.datetime.combine(day, dt.time(hour), zone).astimezone(dt.timezone.utc)
                i = index.get(at)
                if i is None:
                    continue
                t_now = best("temperature_2m", i)
                tomorrow = day + dt.timedelta(days=1)
                night = [k for k in range(i + 1, len(times)) if local(k) <= dt.datetime.combine(tomorrow, dt.time(10), zone)]
                rest_tomorrow = [k for k in range(i + 1, len(times)) if local(k).date() == tomorrow]
                temps = [best("temperature_2m", k) for k in night]
                if t_now is None or not night or any(x is None for x in temps):
                    continue
                key = (group, f"{hour:02d}:30")
                tb = table(key)
                tb["sere"] += 1
                if not (t_now > 0 and min(temps) <= 0):
                    continue
                # The rungs before the frost: wet now, the umbrella of today or the next six hours.
                today_or_six = [k for k in range(i + 1, len(times)) if local(k).date() == day or k <= i + 6]
                if wet_hour(i) or any(umbrella(k) for k in today_or_six):
                    tb["gelo sotto un gradino più alto"] += 1
                    continue
                tb["gelo detto"] += 1
                covered = []
                if not fog(i) and any(fog(k) for k in range(i + 1, i + 13)):
                    covered.append("nebbia in arrivo")
                    first_fog = next(k for k in range(i + 1, i + 13) if fog(k))
                    t_fog = best("temperature_2m", first_fog)
                    # The engine calls fog at 0 °C or under freezing fog (rule 5, code 48).
                    tb["nebbia coperta: gelata"] += t_fog is not None and t_fog <= 0
                    # Since 12 dic 2026 the fog is said first only when it comes before the air
                    # starts to freeze: what comes first first.
                    frost_starts = next(k for k in night if best("temperature_2m", k) <= 0)
                    coldest = min(night, key=lambda k: best("temperature_2m", k))
                    freezing = t_fog is not None and t_fog <= 0
                    tb["nebbia coperta: detta prima"] += first_fog <= frost_starts or (freezing and first_fog <= coldest)
                today_rows = [k for k in range(i, len(times)) if local(k).date() == day]
                if any((best("wind_speed_10m", k) or 0) >= LADDER_WIND_KPH for k in today_rows):
                    covered.append("vento forte")
                if any((chance(k) or 0) >= LADDER_MAYBE_PCT for k in today_rows[1:]):
                    covered.append("pioggia possibile oggi")
                if any(umbrella(k) for k in rest_tomorrow):
                    covered.append("ombrello domani")
                for c in covered:
                    tb[f"copre: {c}"] += 1
                if covered:
                    tb["copre almeno una"] += 1
                # What the airport saw.
                night_obs = [o for t, o in obs if times[night[0]].replace(tzinfo=None) <= t <= times[night[-1]].replace(tzinfo=None)]
                temps_seen = [o["temp_c"] for o in night_obs if o["temp_c"] is not None]
                if temps_seen:
                    tb["gelo: aria letta"] += 1
                    tb["gelo: aria a 0 o meno vista"] += min(temps_seen) <= 0
                if "nebbia in arrivo" in covered:
                    seen = [observed_class(o) for t, o in obs
                            if times[i].replace(tzinfo=None) <= t <= times[min(i + 12, len(times) - 1)].replace(tzinfo=None)]
                    seen = [x for x in seen if x is not None]
                    if seen:
                        tb["nebbia coperta: letta"] += 1
                        tb["nebbia coperta: vista"] += "fog" in seen
                if "ombrello domani" in covered:
                    wets = [wet_seen(obs, times[k].replace(tzinfo=None)) for k in rest_tomorrow]
                    wets = [x for x in wets if x is not None]
                    if wets:
                        tb["ombrello coperto: letto"] += 1
                        tb["ombrello coperto: pioggia vista"] += any(wets)
            # The morning (12 dic 2026): before ten, the hero at 0 °C or under says «Gelo
            # stamattina» in the quiet sentence; a fog in twelve hours took its line until then,
            # and since then only a freezing fog of this same morning does.
            for hour in (6, 7, 8):
                at = dt.datetime.combine(day, dt.time(hour), zone).astimezone(dt.timezone.utc)
                i = index.get(at)
                if i is None:
                    continue
                t_now = best("temperature_2m", i)
                if t_now is None:
                    continue
                mb = table((group, f"mattino {hour:02d}:30"))
                mb["mattine"] += 1
                if t_now > 0:
                    continue
                mb["gela adesso"] += 1
                if fog(i):
                    continue
                coming = next((k for k in range(i + 1, i + 13) if fog(k)), None)
                if coming is None:
                    continue
                mb["nebbia entro 12 h"] += 1
                ten = dt.datetime.combine(day, dt.time(10), zone)
                t_fog = best("temperature_2m", coming)
                freezing_morning_fog = t_fog is not None and t_fog <= 0 and local(coming) < ten
                mb["nebbia dopo il gelo, non gelata del mattino"] += not freezing_morning_fog
            day += dt.timedelta(days=1)

    print("## Il gelo della sera e quel che copriva (nell'ordine fino al 12 dic 2026, il gelo sopra la nebbia)\n")
    morning_rows = ["mattine", "gela adesso", "nebbia entro 12 h", "nebbia dopo il gelo, non gelata del mattino"]
    rows = ["sere", "gelo sotto un gradino più alto", "gelo detto", "copre almeno una",
            "copre: nebbia in arrivo", "nebbia coperta: detta prima", "nebbia coperta: gelata", "copre: vento forte",
            "copre: pioggia possibile oggi", "copre: ombrello domani"]
    print("| gruppo | ora | " + " | ".join(rows) + " |")
    print("|---|---|" + "---:|" * len(rows))
    for (group, hour), tb in tables.items():
        if hour.startswith("mattino"):
            continue
        print(f"| {group} | {hour} | " + " | ".join(str(tb[r]) for r in rows) + " |")
    print()
    print("## Il mattino che gela e la nebbia più tardi (12 dic 2026)\n")
    print("| gruppo | ora | " + " | ".join(morning_rows) + " |")
    print("|---|---|" + "---:|" * len(morning_rows))
    for (group, hour), tb in tables.items():
        if hour.startswith("mattino"):
            print(f"| {group} | {hour[8:]} | " + " | ".join(str(tb[r]) for r in morning_rows) + " |")
    print()
    print("## Che cosa ha visto l'aeroporto\n")
    print("| gruppo | ora | gelo detto: aria a 0 o meno vista | nebbia coperta: vista | ombrello coperto: pioggia vista |")
    print("|---|---|---:|---:|---:|")

    def share(tb, a, b):
        return f"{tb[a]}/{tb[b]}" + (f" ({tb[a] / tb[b]:.0%})" if tb[b] else "")
    for (group, hour), tb in tables.items():
        if hour.startswith("mattino"):
            continue
        print(f"| {group} | {hour} | {share(tb, 'gelo: aria a 0 o meno vista', 'gelo: aria letta')} | "
              f"{share(tb, 'nebbia coperta: vista', 'nebbia coperta: letta')} | "
              f"{share(tb, 'ombrello coperto: pioggia vista', 'ombrello coperto: letto')} |")
    print()

# ------------------------------------------- il piano della review della frase (13 dic 2026)

def plan_group(icao):
    if icao in PO_VALLEY:
        return "pianura padana"
    if icao.startswith("LI"):
        return "resto d'Italia"
    return "resto d'Europa"


class PlanStation:
    """One airport as the plan's measurements read it: the day-one forecast of `best_match` with its
    chance, the reports, the local clock, and rule 5's fog of the two models' votes."""

    def __init__(self, st):
        self.st = st
        self.h = st["forecast"]["hourly"]
        self.times = [dt.datetime.strptime(t, "%Y-%m-%dT%H:%M") for t in self.h["time"]]
        self.zone = zone_of(st["icao"])
        utc = dt.timezone.utc
        self.local = [t.replace(tzinfo=utc).astimezone(self.zone) for t in self.times] if self.zone else None
        self.obs = observations(st["metar"])
        prob = (st.get("probability") or {}).get("hourly", {})
        self.pop = dict(zip(prob.get("time", []), prob.get("precipitation_probability", [])))
        self.best = Series(self.h, "best_match")
        self.models = {m: Series(self.h, m) for m in VOTES_WITNESSES}
        self.has = {m for m, s_ in self.models.items() if s_.has("visibility") or s_.has("relative_humidity_2m")}
        self._wit, self._fog, self._seen = {}, {}, {}

    def chance(self, i):
        """The chance of the hour that starts at row i (the interval value, as the app reads it)."""
        if not (0 <= i + 1 < len(self.times)):
            return None
        return self.pop.get(self.h["time"][i + 1])

    def wet(self, i, floor=20):
        c = self.chance(i)
        return wet(self.best, i) and c is not None and c >= floor

    def seen_wet(self, i):
        if i not in self._seen:
            self._seen[i] = wet_seen(self.obs, self.times[i]) if 0 <= i < len(self.times) else None
        return self._seen[i]

    def witnesses_at(self, k):
        if k not in self._wit:
            self._wit[k] = [self.models[m] for m in VOTES_WITNESSES
                            if m in self.has and not same_model(self.best, self.models[m], k)]
        return self._wit[k]

    def fog(self, k):
        if k not in self._fog:
            self._fog[k] = 0 <= k < len(self.times) and votes_fog_now(self.best, self.witnesses_at, k)
        return self._fog[k]

    def seen_fog(self, k):
        o = nearest(self.obs, self.times[k]) if 0 <= k < len(self.times) else None
        c = observed_class(o)
        return None if c is None else c == "fog"


def contingency(cells):
    a, b, c, d = cells["a"], cells["b"], cells["c"], cells["d"]
    pod = a / (a + c) if a + c else float("nan")
    far = b / (a + b) if a + b else float("nan")
    den = (a + c) * (c + d) + (a + b) * (b + d)
    hss = 2 * (a * d - b * c) / den if den else float("nan")
    bias = (a + b) / (a + c) if a + c else float("nan")
    return f"{a + b + c + d} | {a + c} | {a + b} | {a} | {pod:.2f} | {far:.2f} | {hss:.2f} | {bias:.2f}"


def add_cell(cells, said, seen):
    cells["a" if said and seen else "b" if said else "c" if seen else "d"] += 1


PLAN_WET_WITNESSES = ("ecmwf_ifs", "ukmo_global_deterministic_10km")

PLAN_UMBRELLA_RULES = {
    "oggi: un'ora bagnata al 70%": lambda S, rows: any(S.wet(k, 70) for k in rows),
    "un'ora bagnata al 60%": lambda S, rows: any(S.wet(k, 60) for k in rows),
    "2 ore bagnate al 50% su 3": lambda S, rows: any(sum(S.wet(k, 50) for k in rows[j:j + 3]) >= 2
                                                     for j in range(len(rows))),
    "2 ore bagnate al 40% su 3": lambda S, rows: any(sum(S.wet(k, 40) for k in rows[j:j + 3]) >= 2
                                                     for j in range(len(rows))),
    "oggi, o 2 al 50% su 3": lambda S, rows: any(S.wet(k, 70) for k in rows) or
        any(sum(S.wet(k, 50) for k in rows[j:j + 3]) >= 2 for j in range(len(rows))),
}


def sentence_plan_report(data):
    """The measurements of the plan of the day's sentence's review (13 dic 2026, PLANNING, «Il piano
    della review della frase: le misure»), on the archives that are here, zero calls:

    1. **L'ombrello sulla finestra** (passo 6): a reading every three hours, dry now; said when the
       rule finds its hours in the next six; seen when the airport reports something falling in
       them (at least five of the six hours read). The rule of today against the window variants.
    2. **La nebbia che si alza** (passo 9): mornings (06-09) whose forecast is fog now (rule 5) and
       whose airport sees it: the first hour the forecast is not fog, against the first the airport
       does not see it, inside twelve hours.
    3. **Il periodo asciutto** (passo 5): per local day and lead (0 the archive, 1-6 the previous
       runs, `--add-wet-runs`), a day with no hour of 0.1 mm against a day with nothing seen; then
       the claim «asciutto per N giorni» made on a day, every day of it by its own lead; and at lead
       0 the strict day against the engine's (0.1 mm and 20%), where the archive has the chance.
    4. **La scala e la distanza** (passo 1): mornings (06-09) whose umbrella of today is six hours
       or more away while fog, a steady wind of 39 km/h (the archive has no gusts) or the air at
       0 °C comes within three.
    5. **La pioggia su suolo gelato** (passo 2): morning hours (04-10) of liquid rain at +2 °C or
       under after twelve hours with an hour of freezing air, in winter and October: how often, and
       what the airport reported.
    """
    groups = ("pianura padana", "resto d'Italia", "resto d'Europa", "tutti")
    umbrella = collections.defaultdict(collections.Counter)
    lift = collections.defaultdict(collections.Counter)
    day_dry = collections.defaultdict(collections.Counter)
    spell = collections.defaultdict(collections.Counter)
    day0 = collections.defaultdict(collections.Counter)
    distance = collections.defaultdict(collections.Counter)
    frozen = collections.defaultdict(collections.Counter)
    agreed = collections.defaultdict(collections.Counter)
    onset = collections.defaultdict(collections.Counter)
    low_hour = collections.defaultdict(collections.Counter)
    witnesses_wet = 0
    for st in data["stations"]:
        S = PlanStation(st)
        if S.zone is None:
            continue
        g = plan_group(st["icao"])
        keys = ((g,), ("tutti",))
        n = len(S.times)
        rows_by_day = collections.defaultdict(list)
        for i in range(n - 1):
            rows_by_day[S.local[i].date()].append(i)

        # 1. The umbrella on the window.
        for i in range(0, n - 8, 3):
            rows = list(range(i + 1, i + 7))
            known = [x for x in (S.seen_wet(k) for k in rows) if x is not None]
            if len(known) < 5 or S.wet(i, 20) or wet_seen(S.obs, S.times[i]):
                continue
            for name, rule in PLAN_UMBRELLA_RULES.items():
                said = rule(S, rows)
                for key in keys:
                    add_cell(umbrella[key + (name,)], said, any(known))

        for i in range(1, n - 20):
            hour = S.local[i].hour
            # 2. The fog that lifts.
            if hour in (6, 7, 8, 9) and S.fog(i):
                for key in keys:
                    lift[key]["nebbia prevista"] += 1
                if S.seen_fog(i):
                    pred = next((k for k in range(i + 1, i + 13) if not S.fog(k)), None)
                    seen_lift = next((k for k in range(i + 1, i + 13) if S.seen_fog(k) is False), None)
                    for key in keys:
                        lift[key]["vista adesso"] += 1
                    if pred is not None and seen_lift is not None:
                        d = pred - seen_lift
                        for key in keys:
                            c = lift[key]
                            c["coppie"] += 1
                            c["esatta"] += d == 0
                            c["entro 1 h"] += abs(d) <= 1
                            c["entro 2 h"] += abs(d) <= 2
                            c["parte giusta"] += part_of(S.local[pred].hour) == part_of(S.local[seen_lift].hour)
            # 4. The ladder and the distance.
            if hour in (6, 7, 8, 9) and not S.wet(i, 20):
                day = S.local[i].date()
                today = [k for k in range(i + 1, i + 19) if S.local[k].date() == day or k <= i + 6]
                umb = next((k for k in today if S.wet(k, 70)), None)
                for key in keys:
                    distance[key]["mattine"] += 1
                if umb is not None and umb - i >= 6:
                    near = range(i + 1, i + 4)
                    t_now = S.best("temperature_2m", i)
                    kinds = []
                    if not S.fog(i) and any(S.fog(k) for k in near):
                        kinds.append("nebbia")
                    if any((S.best("wind_speed_10m", k) or 0) >= LADDER_WIND_KPH for k in near):
                        kinds.append("vento")
                    if t_now is not None and t_now > 0 and any((S.best("temperature_2m", k) or 9) <= 0 for k in near):
                        kinds.append("gelo")
                    for key in keys:
                        distance[key]["ombrello a 6 h o più"] += 1
                        distance[key]["con un evento più vicino"] += bool(kinds)
                        for kd in kinds:
                            distance[key][f"vicino: {kd}"] += 1
                    if "nebbia" in kinds:
                        seen = [x for x in (S.seen_fog(k) for k in range(i + 1, i + 5)) if x is not None]
                        for key in keys:
                            distance[key]["nebbia vicina: letta"] += bool(seen)
                            distance[key]["nebbia vicina: vista"] += any(seen)
            # 5. Rain on frozen ground.
            if S.local[i].month in (10, 11, 12, 1, 2, 3) and hour in range(4, 11) and i >= 12 and S.wet(i, 20):
                snow = (S.best("snowfall", i + 1) or 0) / SNOW_CM_PER_MM > (S.best("precipitation", i + 1) or 0) / 2
                t = S.best("temperature_2m", i)
                before = [S.best("temperature_2m", k) for k in range(i - 12, i)]
                if not snow and t is not None and t <= 2 and all(x is not None for x in before) and min(before) <= 0:
                    reports = [o for tt, o in S.obs if S.times[i] <= tt < S.times[i] + dt.timedelta(hours=2)]
                    fz = any("FZ" in o["wx"] for o in reports)
                    for key in keys:
                        c = frozen[key]
                        c["ore"] += 1
                        c["FZRA, FZDZ"] += fz
                        c["pioggia con l'aria a 0 o meno"] += not fz and any(
                            o["rain"] and o["temp_c"] is not None and o["temp_c"] <= 0 for o in reports)
                        c["gelicidio nel codice previsto"] += S.best("weather_code", i + 1) in FREEZING_CODES

        # 3. The dry spell.
        block = (st.get("previous_runs") or {}).get("hourly", {})

        def forecast_dry(day, lead):
            rows = rows_by_day.get(day)
            if not rows or len(rows) < 23:
                return None
            col = S.h.get("precipitation_best_match") if lead == 0 else \
                block.get(f"precipitation_previous_day{lead}_best_match")
            if not col:
                return None
            mms = [col[k + 1] if k + 1 < len(col) else None for k in rows]
            if any(x is None for x in mms):
                return None
            return all(x < MEASURABLE_MM - 1e-9 for x in mms)

        def seen_dry(day):
            rows = rows_by_day.get(day)
            if not rows or len(rows) < 23:
                return None
            told = [x for x in (S.seen_wet(k) for k in rows) if x is not None]
            if len(told) < COVERED * len(rows):
                return None
            return not any(told)

        wet_witnesses = [m for m in PLAN_WET_WITNESSES if any(
            block.get(f"precipitation_previous_day{d}_{m}") for d in range(7))]
        if wet_witnesses:
            witnesses_wet += 1

        def agreed_dry(day, lead):
            """`best_match` dry, and every witness that answers for the day dry too."""
            own = forecast_dry(day, lead)
            if not own:
                return own
            rows = rows_by_day.get(day)
            for m in wet_witnesses:
                col = block.get(f"precipitation_previous_day{lead}_{m}")
                if not col:
                    continue
                mms = [col[k + 1] if k + 1 < len(col) else None for k in rows]
                if any(x is None for x in mms):
                    continue
                if any(x >= MEASURABLE_MM - 1e-9 for x in mms):
                    return False
            return True

        for day, rows in rows_by_day.items():
            seen = seen_dry(day)
            if seen is None:
                continue
            strict = forecast_dry(day, 0)
            engine = all(not S.wet(k, 20) for k in rows)
            for key in keys:
                c = day0[key + (st["period"],)]
                if strict:
                    c["stretto: detti"] += 1
                    c["stretto: veri"] += seen
                if engine:
                    c["motore: detti"] += 1
                    c["motore: veri"] += seen
            if not st.get("wet_runs"):
                continue
            for lead in range(7):
                said = forecast_dry(day, lead)
                if said:
                    for key in keys:
                        day_dry[key + (lead,)]["detti"] += 1
                        day_dry[key + (lead,)]["veri"] += seen
            for length in range(3, 8):
                days = [day + dt.timedelta(days=k) for k in range(length)]
                said = [forecast_dry(d, k) for k, d in enumerate(days)]
                seens = [seen_dry(d) for d in days]
                if any(x is None for x in said + seens) or not all(said):
                    continue
                for key in keys + ((g, st["period"]),):
                    spell[key + (length,)]["detti"] += 1
                    spell[key + (length,)]["veri"] += all(seens)
            if wet_witnesses:
                for length in range(3, 8):
                    days = [day + dt.timedelta(days=k) for k in range(length)]
                    said = [agreed_dry(d, k) for k, d in enumerate(days)]
                    seens = [seen_dry(d) for d in days]
                    if any(x is None for x in said + seens) or not all(said):
                        continue
                    for key in keys + ((g, st["period"]),):
                        agreed[key + (length,)]["detti"] += 1
                        agreed[key + (length,)]["veri"] += all(seens)

        # 6. The fog's onset (13 dic 2026, step 3): readings at 12-22 with no fog now, the first
        # fog hour said within twelve, against the first the airport sees (fog not seen at the
        # reading, twelve of the fourteen hours read). The archive is the optimistic bound: its
        # hours come from runs at most six hours old.
        for i in range(1, n - 14):
            if S.local[i].hour not in (12, 14, 16, 18, 20, 22) or S.fog(i):
                continue
            said = next((k for k in range(i + 1, i + 13) if S.fog(k)), None)
            if said is None:
                continue
            seens = [S.seen_fog(k) for k in range(i, i + 15)]
            if sum(x is not None for x in seens) < 12 or seens[0]:
                continue
            first = next((k for k in range(i + 1, i + 15) if S.seen_fog(k)), None)
            band = "fra 1 e 5 h" if said - i <= 5 else "fra 6 e 12 h"
            for key in (keys[0] + (band,), keys[1] + (band,), keys[0] + ("tutte",), keys[1] + ("tutte",)):
                c = onset[key]
                c["dette"] += 1
                if first is None:
                    c["mai vista"] += 1
                    continue
                c["vista"] += 1
                c["entro 1 h"] += abs(said - first) <= 1
                c["parte giusta"] += part_of(S.local[said].hour) == part_of(S.local[first].hour)

        # 7. The hour of the night's low (13 dic 2026, step 3): nights (18-10 local) of winter and
        # October whose forecast low is 0 °C or under, a day before (previous_day1) and on the
        # archive; the hour said against the coldest hour reported, and whether at the hour said the
        # airport was within 1 °C of its low (METAR temperatures are whole degrees).
        prev_t = block.get("temperature_2m_previous_day1_best_match")
        own_t = S.h.get("temperature_2m_best_match")
        nights_ = collections.defaultdict(list)
        for k, t in enumerate(S.local):
            if t.month in (10, 11, 12, 1, 2, 3):
                if t.hour >= 18:
                    nights_[t.date() + dt.timedelta(days=1)].append(k)
                elif t.hour < 10:
                    nights_[t.date()].append(k)
        for rows in nights_.values():
            if len(rows) != 16:
                continue
            reported = {}
            for k in rows:
                temps = [o["temp_c"] for tt, o in S.obs
                         if S.times[k] <= tt < S.times[k] + dt.timedelta(hours=1) and o["temp_c"] is not None]
                if temps:
                    reported[k] = min(temps)
            if len(reported) < 13:
                continue
            coldest = min(reported, key=lambda k: (reported[k], k))
            for lead, col in (("un giorno prima", prev_t), ("archivio", own_t)):
                if not col or any(col[k] is None for k in rows):
                    continue
                said = min(rows, key=lambda k: (col[k], k))
                if col[said] > 0:
                    continue
                for key in (keys[0] + (lead,), keys[1] + (lead,)):
                    c = low_hour[key]
                    c["notti"] += 1
                    c["entro 1 h"] += abs(said - coldest) <= 1
                    c["entro 1 °C dal minimo"] += said in reported and reported[said] <= reported[coldest] + 1.0

    print("## 1. L'ombrello sulla finestra (passo 6)\n")
    print("| gruppo | regola | letture | viste | dette | colpite | POD | FAR | HSS | bias |")
    print("|---|---|---:|---:|---:|---:|---:|---:|---:|---:|")
    for g in groups:
        for name in PLAN_UMBRELLA_RULES:
            if (g, name) in umbrella:
                print(f"| {g} | {name} | {contingency(umbrella[(g, name)])} |")
    print("\n## 2. La nebbia che si alza (passo 9)\n")
    cols = ["nebbia prevista", "vista adesso", "coppie", "esatta", "entro 1 h", "entro 2 h", "parte giusta"]
    print("| gruppo | " + " | ".join(cols) + " |")
    print("|---|" + "---:|" * len(cols))
    for g in groups:
        c = lift[(g,)]
        cells = [str(c[x]) if x in cols[:3] else (f"{c[x]} ({c[x] / c['coppie']:.0%})" if c["coppie"] else "0")
                 for x in cols]
        print(f"| {g} | " + " | ".join(cells) + " |")
    print("\n## 3. Il periodo asciutto (passo 5)\n")
    print("Un giorno detto asciutto (nessuna ora da 0,1 mm), per anticipo, e quante volte lo era:\n")
    print("| gruppo | " + " | ".join(f"giorno {k}" for k in range(7)) + " |")
    print("|---|" + "---:|" * 7)
    for g in groups:
        cells = []
        for lead in range(7):
            c = day_dry[(g, lead)]
            cells.append(f"{c['veri']}/{c['detti']} ({c['veri'] / c['detti']:.0%})" if c["detti"] else "–")
        print(f"| {g} | " + " | ".join(cells) + " |")
    print("\n«Asciutto per N giorni», detto in un giorno: quante volte tutti i giorni lo erano:\n")
    print("| gruppo | " + " | ".join(f"{k} giorni" for k in range(3, 8)) + " |")
    print("|---|" + "---:|" * 5)
    for g in groups:
        cells = []
        for length in range(3, 8):
            c = spell.get((g, length))
            cells.append(f"{c['veri']}/{c['detti']} ({c['veri'] / c['detti']:.0%})" if c and c["detti"] else "–")
        if any(x != "–" for x in cells):
            print(f"| {g} | " + " | ".join(cells) + " |")
    for (g, period) in sorted({k[:2] for k in spell if len(k) == 3 and k[0] in groups[:3]}):
        cells = []
        for length in range(3, 8):
            c = spell.get((g, period, length))
            cells.append(f"{c['veri']}/{c['detti']} ({c['veri'] / c['detti']:.0%})" if c and c["detti"] else "–")
        print(f"| {g}, {period} | " + " | ".join(cells) + " |")
    if witnesses_wet:
        print(f"\nLo stesso con l'accordo dei testimoni ({', '.join(PLAN_WET_WITNESSES)}, {witnesses_wet} aeroporti-periodo):")
        print("un giorno asciutto se best_match e ogni testimone che risponde non hanno un'ora da 0,1 mm.\n")
        print("| gruppo | " + " | ".join(f"{k} giorni" for k in range(3, 8)) + " |")
        print("|---|" + "---:|" * 5)
        rows_ = [(g,) for g in groups] + sorted({k[:2] for k in agreed if len(k) == 3 and k[0] in groups[:3]})
        for key in rows_:
            cells = []
            for length in range(3, 8):
                c = agreed.get(key + (length,))
                cells.append(f"{c['veri']}/{c['detti']} ({c['veri'] / c['detti']:.0%})" if c and c["detti"] else "–")
            print(f"| {', '.join(key)} | " + " | ".join(cells) + " |")
    else:
        print("\n(Manca la pioggia dei testimoni per giorno di anticipo: `measure_against_metar.py --add-witness-wet-runs`.)")
    print("\nIl giorno 0 (l'archivio, che ha la probabilità): il giorno stretto (nessuna ora da 0,1 mm) e")
    print("quello del motore (nessuna ora da 0,1 mm al 20%), detti e veri:\n")
    print("| gruppo | periodo | stretto | motore |")
    print("|---|---|---:|---:|")
    for key in sorted(day0):
        c = day0[key]
        def share(name):
            return f"{c[name + ': veri']}/{c[name + ': detti']} ({c[name + ': veri'] / c[name + ': detti']:.0%})" \
                if c[name + ": detti"] else "–"
        print(f"| {key[0]} | {key[1]} | {share('stretto')} | {share('motore')} |")
    print("\n## 4. La scala e la distanza (passo 1)\n")
    cols = ["mattine", "ombrello a 6 h o più", "con un evento più vicino", "vicino: nebbia", "nebbia vicina: vista",
            "nebbia vicina: letta", "vicino: vento", "vicino: gelo"]
    print("| gruppo | " + " | ".join(cols) + " |")
    print("|---|" + "---:|" * len(cols))
    for g in groups:
        print(f"| {g} | " + " | ".join(str(distance[(g,)][x]) for x in cols) + " |")
    print("\n## 5. La pioggia su suolo gelato (passo 2), inverno e ottobre\n")
    cols = ["ore", "FZRA, FZDZ", "pioggia con l'aria a 0 o meno", "gelicidio nel codice previsto"]
    print("| gruppo | " + " | ".join(cols) + " |")
    print("|---|" + "---:|" * len(cols))
    for g in groups:
        print(f"| {g} | " + " | ".join(str(frozen[(g,)][x]) for x in cols) + " |")
    print("\n## 6. L'inizio della nebbia (passo 3), sull'archivio: il limite ottimistico\n")
    print("| gruppo | anticipo | dette | mai vista in 14 h | vista | l'ora entro 1 h | la parte giusta |")
    print("|---|---|---:|---:|---:|---:|---:|")
    for g in groups:
        for band in ("fra 1 e 5 h", "fra 6 e 12 h", "tutte"):
            c = onset[(g, band)]
            if not c["dette"]:
                continue
            seen_n = c["vista"]
            print(f"| {g} | {band} | {c['dette']} | {c['mai vista']} ({c['mai vista'] / c['dette']:.0%}) | {seen_n} | "
                  f"{c['entro 1 h'] / seen_n if seen_n else float('nan'):.0%} | "
                  f"{c['parte giusta'] / seen_n if seen_n else float('nan'):.0%} |")
    print("\n## 7. L'ora della minima di una notte di gelo (passo 3), inverno e ottobre\n")
    print("| gruppo | previsione | notti | l'ora entro 1 h | all'ora detta entro 1 °C dal minimo |")
    print("|---|---|---:|---:|---:|")
    for g in groups:
        for lead in ("archivio", "un giorno prima"):
            c = low_hour[(g, lead)]
            if c["notti"]:
                print(f"| {g} | {lead} | {c['notti']} | {c['entro 1 h'] / c['notti']:.0%} | "
                      f"{c['entro 1 °C dal minimo'] / c['notti']:.0%} |")
    print()


PLAN_NOWCAST_LEADS = ((0, 10, "sotto i 10 min («a momenti»)"), (10, 30, "10-30 min"), (30, 60, "30-60 min"),
                      (60, 121, "1-2 h"))


# ------------------------------------------- la nebbia del primo mattino (26 dic 2026)

EARLY_FOG_RULES = ("6-alba, 2 ore", "6-alba entro le 9, 2 ore", "prima delle 9, 2 ore", "prima delle 9, 1 ora", "prima delle 9, 3 ore")


def early_fog(fog, night, rule):
    """Whether the early morning is foggy by [rule]: [fog] and [night] are by local hour, 6-11.
    «Prima delle 9» is a run of consecutive foggy hours that begins at 6, 7 or 8."""
    if rule == "6-alba, 2 ore":
        return sum(fog[h] for h in fog if night[h]) >= 2
    if rule == "6-alba entro le 9, 2 ore":
        return not all(night.values()) and sum(fog[h] for h in (6, 7, 8) if night[h]) >= 2
    need = {"1": 1, "2": 2, "3": 3}[rule.split(", ")[1][0]]
    return any(all(fog.get(k, False) for k in range(start, start + need)) for start in (6, 7, 8))


def early_fog_report(data):
    """La nebbia del primo mattino nella frase del giorno aperto (PLANNING, «La nebbia del primo
    mattino», il criterio scritto prima dei numeri). Il cielo del mattino (6-12) lo votano le ore di
    luce: d'inverno una nebbia delle 6-8 che si alza resta fuori dalla frase. Per ogni mattina del
    giorno 1 la cui parola non e' la nebbia, quante volte una regola direbbe la nebbia del primo
    mattino, e se l'aeroporto l'ha vista fra le 6 e le 10. Il metro e' il «Nebbia al mattino» che la
    frase dice gia', vista fra le 6 e le 12: la clausola entra se e' vera almeno quanto quello."""
    tables = collections.defaultdict(collections.Counter)
    layers = ("cloud_cover", "cloud_cover_low", "cloud_cover_mid", "cloud_cover_high")
    for st in data["stations"]:
        S = PlanStation(st)
        if S.zone is None:
            continue
        three = [Series(S.h, IFS), Series(S.h, UKMO)]
        mornings = collections.defaultdict(dict)
        for i in range(1, len(S.times) - 1):
            if 6 <= S.local[i].hour < 12:
                mornings[S.local[i].date()][S.local[i].hour] = i
        for rows in mornings.values():
            if len(rows) != 6:
                continue
            fog = {h: S.fog(i) for h, i in rows.items()}
            night = {h: cos_zenith(st["lat"], st["lon"], S.times[i]) < 0 for h, i in rows.items()}
            seen = {h: S.seen_fog(i) for h, i in rows.items()}
            early = [seen[h] for h in (6, 7, 8, 9)]
            if sum(x is not None for x in early) < 3 or sum(x is not None for x in seen.values()) < 5:
                continue
            looks = {}
            for h, i in rows.items():
                sky = [model_mean(S.best, three, v, i, need=layers) for v in layers]
                looks[h] = "fog" if fog[h] else None if None in sky else tie_look(sky_word(sky[0], light_taken(*sky)))
            voters = [looks[h] for h in rows if not night[h]] or list(looks.values())
            if None in voters:
                continue
            count = collections.Counter(voters)
            says_fog = count["fog"] == max(count.values())
            for key in (("tutti", "tutti i periodi"), ("tutti", st["period"]), (plan_group(st["icao"]), "tutti i periodi")):
                t = tables[key]
                t["mattine"] += 1
                t["nebbia vista 6-10"] += any(early)
                if says_fog:
                    t["metro: dette"] += 1
                    t["metro: viste"] += any(seen.values())
                    continue
                t["taciute"] += any(early)
                for rule in EARLY_FOG_RULES:
                    if early_fog(fog, night, rule):
                        t[rule + ": dette"] += 1
                        t[rule + ": viste"] += any(early)
    for (group, period), t in sorted(tables.items(), key=lambda kv: (kv[0][0] != "tutti", kv[0][1] != "tutti i periodi", kv[0])):
        def share(name):
            a, b = t[name + ": viste"], t[name + ": dette"]
            return f"{a}/{b}" + (f" ({a / b:.0%})" if b else "")
        print(f"\n{group}, {period}: {t['mattine']} mattine, {t['nebbia vista 6-10']} con la nebbia vista fra le 6 e le 10, "
              f"{t['taciute']} di queste senza la nebbia nella frase")
        print(f"  {'«Nebbia al mattino», il metro':<34}{share('metro'):>16}")
        for rule in EARLY_FOG_RULES:
            print(f"  {rule:<34}{share(rule):>16}")


HAZARD_DAY_CODES = collections.OrderedDict((
    ("gelicidio", (56, 57, 66, 67)), ("temporale", (95, 96, 99)),
    ("pioggia forte", (65, 82)), ("neve forte", (75, 86))))


def hazard_seen(kind, wx):
    """Whether a report shows the kind: FZRA/FZDZ, TS or VCTS, any rain, any snow."""
    here = [t for t in wx.split() if not t.startswith(("VC", "RE"))]
    if kind == "temporale":
        return any("TS" in t for t in wx.split() if not t.startswith("RE"))
    tokens = {"gelicidio": ("FZRA", "FZDZ"), "pioggia forte": ("RA",), "neve forte": ("SN",)}[kind]
    return any(p in t for t in here for p in tokens)


def hazard_hours_report(data):
    """Un'ora sola di pericolo, e il giorno (PLANNING, «L'icona del giorno e un'ora sola», 26 dic
    2026): per giorno del luogo e per tipo, i giorni con una sola ora del codice contro quelli con
    due o piu', e in quanti l'aeroporto l'ha visto in un'ora qualsiasi del giorno. Della pioggia e
    della neve forti si chiede solo se e' piovuto o nevicato: due rapporti l'ora non ne vedono la
    forza. La pioggia forte ha il pavimento del 20% dell'app."""
    tally = collections.Counter()
    for st in data["stations"]:
        S = PlanStation(st)
        if S.zone is None:
            continue
        days = collections.defaultdict(list)
        for i in range(len(S.times) - 1):
            days[S.local[i].date()].append(i)
        for rows in days.values():
            if len(rows) != 24:
                continue
            end = S.times[rows[-1]] + dt.timedelta(hours=1)
            reports = [o["wx"] for t, o in S.obs if S.times[rows[0]] <= t < end]
            if len(reports) < 18:
                continue
            for kind, codes in HAZARD_DAY_CODES.items():
                n = sum(S.best("weather_code", i + 1) in codes
                        and (kind != "pioggia forte" or (S.chance(i) if S.chance(i) is not None else 100) >= PROBABLE_PCT)
                        for i in rows)
                if n:
                    key = (st["period"], kind, "1 ora" if n == 1 else "2 ore o piu'")
                    tally[key + ("giorni",)] += 1
                    tally[key + ("visti",)] += any(hazard_seen(kind, wx) for wx in reports)
    for key in sorted({k[:3] for k in tally}):
        print(f"{key[0]}  {key[1]:<14}{key[2]:<14}visto {tally[key + ('visti',)]} giorni su {tally[key + ('giorni',)]}")


def nowcast_timing_report(data):
    """«Pioggia debole tra circa 20 minuti» against the reports (13 dic 2026, PLANNING, «Il piano
    della review della frase: la sessione sul runner», step 4), on the quarters `--add-quarters`
    downloads. A reading every half hour, seven minutes into its quarter, dry now (the quarter under way dry and the last report
    with nothing falling); said: the first quarter of the next two hours that the app calls wet
    (its rate at 0.1 mm/h or more and its hour's chance at 20% or more), at its start; seen: the
    onset lies between the last report with nothing falling and the first with something, which a
    report every half hour places only that well. Right within a tolerance when the start said is
    within it of that interval. The minutes said as the app says them are right when the start is
    within 15 minutes two times in three; the half hour within 30; else the hour."""
    tally = collections.defaultdict(collections.Counter)
    ends = collections.defaultdict(collections.Counter)
    asked = 0
    for st in data["stations"]:
        q = st.get("quarters") or {}
        if not q.get("time") or not any(v is not None for v in (q.get("precipitation") or [])):
            continue
        asked += 1
        S = PlanStation(st)
        g = plan_group(st["icao"])
        times = [dt.datetime.strptime(t, "%Y-%m-%dT%H:%M") for t in q["time"]]
        rain = q["precipitation"]
        hour_index = {t: k for k, t in enumerate(S.times)}

        def wet_quarter(k):
            mm = rain[k]
            if mm is None or mm * 4 < MEASURABLE_MM - 1e-9:
                return False
            row = hour_index.get(times[k].replace(minute=0))
            chance = S.chance(row) if row is not None else None
            return chance is None or chance >= PROBABLE_PCT

        # The hour cut in four: every quarter of a wet hour equal. The app reads no quarters there.
        cut_hours = set()
        for k in range(0, len(times) - 3):
            if times[k].minute == 0 and all(rain[k + j] is not None for j in range(4)):
                four = rain[k:k + 4]
                if sum(four) > 0 and max(four) - min(four) < 1e-9:
                    cut_hours.add(times[k])
        reports = [(t, o) for t, o in S.obs]
        for k in range(0, len(times) - 8, 2):
            # Seven minutes into the quarter, as a page is read at any minute: the next quarter is
            # then eight minutes away, «a momenti» in the app's words.
            now = times[k] + dt.timedelta(minutes=7)
            if times[k].replace(minute=0) in cut_hours or wet_quarter(k):
                continue
            before = [o for t, o in reports if now - dt.timedelta(minutes=40) <= t <= now]
            if not before or before[-1]["precip"]:
                continue
            said = next((j for j in range(k + 1, k + 8) if wet_quarter(j)), None)
            if said is None:
                continue
            minutes = (times[said] - now).total_seconds() / 60
            bucket = next(name for a, b, name in PLAN_NOWCAST_LEADS if a <= minutes < b)
            after = [(t, o) for t, o in reports if now < t <= now + dt.timedelta(hours=3)]
            first = next((t for t, o in after if o["precip"]), None)
            for key in ((g, bucket), ("tutti", bucket), ("tutti", "tutti")):
                c = tally[key]
                c["dette"] += 1
                if first is None:
                    c["niente in 3 h"] += 1
                    continue
                last_dry = max([now] + [t for t, o in after if t < first and not o["precip"]])
                start = times[said]
                for tolerance in (15, 30, 60):
                    tau = dt.timedelta(minutes=tolerance)
                    c[f"entro {tolerance} min"] += last_dry - tau <= start <= first + tau
                # The forms that say less (13 dic 2026, after the table above): «entro mezz'ora»
                # and «entro un'ora» from now, right when the onset may lie inside them; the
                # clock's hour nearest the quarter («verso le 15»), within the hour.
                # The same forms counted on what was seen (14 dic 2026, the review of PR #230):
                # a report with something falling inside the span. «May lie inside» gives the
                # sentence every onset the half-hourly reports cannot place; this one gives it
                # none, and the truth is between the two.
                for span in (30, 60):
                    c[f"entro {span} min da ora"] += last_dry <= now + dt.timedelta(minutes=span)
                    c[f"visto entro {span} min da ora"] += first <= now + dt.timedelta(minutes=span)
                hour = (start + dt.timedelta(minutes=30)).replace(minute=0)
                c["l'ora tonda entro 60 min"] += last_dry - dt.timedelta(hours=1) <= hour <= first + dt.timedelta(hours=1)
            # The end, the same way: wet now (the quarter under way and the last report), said:
            # the first dry quarter of the next two hours; seen: between the last report with
            # something falling and the first with nothing.
    for st in data["stations"]:
        q = st.get("quarters") or {}
        if not q.get("time") or not any(v is not None for v in (q.get("precipitation") or [])):
            continue
        S = PlanStation(st)
        g = plan_group(st["icao"])
        times = [dt.datetime.strptime(t, "%Y-%m-%dT%H:%M") for t in q["time"]]
        rain = q["precipitation"]
        hour_index = {t: k for k, t in enumerate(S.times)}

        def wet_q(k):
            mm = rain[k]
            if mm is None or mm * 4 < MEASURABLE_MM - 1e-9:
                return False
            row = hour_index.get(times[k].replace(minute=0))
            chance = S.chance(row) if row is not None else None
            return chance is None or chance >= PROBABLE_PCT

        reports = [(t, o) for t, o in S.obs]
        for k in range(0, len(times) - 8, 2):
            now = times[k] + dt.timedelta(minutes=7)
            if not wet_q(k):
                continue
            before = [o for t, o in reports if now - dt.timedelta(minutes=40) <= t <= now]
            if not before or not before[-1]["precip"]:
                continue
            said = next((j for j in range(k + 1, k + 8) if not wet_q(j)), None)
            if said is None:
                continue
            minutes = (times[said] - now).total_seconds() / 60
            bucket = next(name for a, b, name in PLAN_NOWCAST_LEADS if a <= minutes < b)
            after = [(t, o) for t, o in reports if now < t <= now + dt.timedelta(hours=3)]
            first = next((t for t, o in after if not o["precip"]), None)
            for key in ((g, bucket), ("tutti", bucket), ("tutti", "tutti")):
                c = ends[key]
                c["dette"] += 1
                if first is None:
                    c["ancora in 3 h"] += 1
                    continue
                last_wet = max([now] + [t for t, o in after if t < first and o["precip"]])
                stop = times[said]
                for tolerance in (15, 30, 60):
                    tau = dt.timedelta(minutes=tolerance)
                    c[f"entro {tolerance} min"] += last_wet - tau <= stop <= first + tau
                for span in (30, 60):
                    c[f"entro {span} min da ora"] += last_wet <= now + dt.timedelta(minutes=span)
                hour = (stop + dt.timedelta(minutes=30)).replace(minute=0)
                c["l'ora tonda entro 60 min"] += last_wet - dt.timedelta(hours=1) <= hour <= first + dt.timedelta(hours=1)
    if not asked:
        print("IL QUARTO D'ORA: nessun aeroporto ha i quarti d'ora (measure_against_metar.py --add-quarters)\n")
        return
    print(f"## Il quarto d'ora contro i METAR (passo 4), {asked} aeroporti-periodo\n")
    print("| gruppo | il quarto detto fra | dette | niente in 3 h | entro 15 min | entro 30 min | entro 60 min |")
    print("|---|---|---:|---:|---:|---:|---:|")
    for key in sorted(tally):
        c = tally[key]
        print(f"| {key[0]} | {key[1]} | {c['dette']} | {c['niente in 3 h'] / c['dette']:.0%} | "
              + " | ".join(f"{c[f'entro {m} min'] / c['dette']:.0%}" for m in (15, 30, 60)) + " |")
    print("\nDECISIONE, per anticipo (su tutti gli aeroporti, sulle frasi dette):")
    for a, b, name in PLAN_NOWCAST_LEADS:
        c = tally[("tutti", name)]
        if not c["dette"]:
            continue
        share = {m: c[f"entro {m} min"] / c["dette"] for m in (15, 30, 60)}
        verdict = ("i minuti" if share[15] >= 2 / 3 else "la mezz'ora" if share[30] >= 2 / 3
                   else "l'ora" if share[60] >= 2 / 3 else "niente di piu' preciso della possibilita'")
        print(f"  {name}: {verdict} (15 min {share[15]:.0%}, 30 min {share[30]:.0%}, 60 min {share[60]:.0%})")
    cols = ("entro 30 min da ora", "entro 60 min da ora", "l'ora tonda entro 60 min")
    seen = ("visto entro 30 min da ora", "visto entro 60 min da ora")
    print("\nLe forme che dicono meno, sull'inizio: «entro mezz'ora», «entro un'ora» da adesso (giuste se")
    print("l'inizio visto può cadere lì dentro), e l'ora del quadrante più vicina al quarto («verso le 15»);")
    print("«visto»: le stesse, giuste solo se un rapporto con qualcosa che cade sta lì dentro:\n")
    print("| gruppo | il quarto detto fra | dette | " + " | ".join(cols + seen) + " |")
    print("|---|---|---:|" + "---:|" * len(cols + seen))
    for key in sorted(tally):
        c = tally[key]
        print(f"| {key[0]} | {key[1]} | {c['dette']} | " + " | ".join(f"{c[x] / c['dette']:.0%}" for x in cols + seen) + " |")
    print("\nLa fine, allo stesso modo: piove adesso (il quarto in corso e l'ultimo rapporto), detto il primo")
    print("quarto asciutto delle prossime due ore, visto fra l'ultimo rapporto bagnato e il primo asciutto:\n")
    cols = ("entro 15 min", "entro 30 min", "entro 60 min") + cols
    print("| gruppo | il quarto detto fra | dette | ancora in 3 h | " + " | ".join(cols) + " |")
    print("|---|---|---:|---:|" + "---:|" * len(cols))
    for key in sorted(ends):
        c = ends[key]
        print(f"| {key[0]} | {key[1]} | {c['dette']} | {c['ancora in 3 h'] / c['dette']:.0%} | "
              + " | ".join(f"{c[x] / c['dette']:.0%}" for x in cols) + " |")
    print()


DAY_CHANCE_FLOOR = 20  # WeatherStateEngine.PROBABLE_PCT
DAY_CHANCE_MIN_HOURS = 14


def day_chance(top, wet_hour):
    """`DayChance.of`: halfway between the highest hour and a certainty where the model has a wet
    hour, the highest hour elsewhere. In percent, as the app rounds it."""
    return int((top + 100) / 2 + 0.5) if wet_hour else top


def day_chance_report(data):
    """The day's chance (27 dic 2026, STATES §6): the highest hour's, as the row printed it, against
    the same with the model's own wet hour as a second vote. On the row's hours, from six to
    midnight on the place's clock, the first day of every run; the truth is something falling at
    the airport in one hour of them or more (two or more is printed and does not decide)."""
    rows = []
    for st in data["stations"]:
        prob = (st.get("probability") or {}).get("hourly", {})
        if not prob:
            continue
        zone = zone_of(st["icao"])
        h = st["forecast"]["hourly"]
        times = [dt.datetime.strptime(t, "%Y-%m-%dT%H:%M") for t in h["time"]]
        chance = dict(zip(prob["time"], prob["precipitation_probability"]))
        mm = h["precipitation_best_match"]
        seen = collections.defaultdict(list)
        for t, o in observations(st["metar"]):
            seen[t.replace(minute=0, second=0)].append(o["precip"])
        days = collections.defaultdict(list)
        for i in range(len(times) - 1):
            local = times[i].replace(tzinfo=dt.timezone.utc).astimezone(zone)
            if local.hour >= 6:
                days[local.date()].append((chance.get(h["time"][i + 1]), mm[i + 1], seen.get(times[i])))
        for hours in days.values():
            told = [any(s) for _, _, s in hours if s]
            if len(hours) < 18 or len(told) < DAY_CHANCE_MIN_HOURS or any(c is None or a is None for c, a, _ in hours):
                continue
            top = max(c for c, _, _ in hours)
            wet_hour = any(c >= DAY_CHANCE_FLOOR and a >= 0.1 - 1e-9 for c, a, _ in hours)
            rows.append((st["period"], blend_group(st["icao"]), top, day_chance(top, wet_hour), wet_hour, sum(told)))

    def brier(rs, k, hours):
        return sum((r[k] / 100 - (r[5] >= hours)) ** 2 for r in rs) / len(rs)

    print("| periodo | gruppo | giorni | Brier, la massima | con l'ora bagnata | in due ore o piu' |")
    print("|---|---|---:|---:|---:|---:|")
    slices = [(p, g) for p in dict.fromkeys(r[0] for r in rows) for g in ("pianura padana", "altrove")] + [("tutti", "")]
    for p, g in slices:
        rs = rows if p == "tutti" else [r for r in rows if r[:2] == (p, g)]
        if rs:
            print(f"| {p} | {g} | {len(rs)} | {brier(rs, 2, 1):.4f} | {brier(rs, 3, 1):.4f} | "
                  f"{brier(rs, 2, 2):.4f} -> {brier(rs, 3, 2):.4f} |")
    print("\n| percentuale detta | la massima: giorni, visto | con l'ora bagnata: giorni, visto |\n|---|---:|---:|")
    for a, b in ((0, 20), (20, 40), (40, 60), (60, 80), (80, 101)):
        cells = []
        for k in (2, 3):
            rs = [r for r in rows if a <= r[k] < b]
            cells.append(f"{len(rs)}, {sum(r[5] >= 1 for r in rs) / max(1, len(rs)):.0%}")
        print(f"| {a}-{min(b, 100)}% | " + " | ".join(cells) + " |")
    lifted = [r for r in rows if r[4]]
    if lifted:
        print(f"\nGiorni con un'ora bagnata: {len(lifted)}; detto in media {sum(r[2] for r in lifted) / len(lifted):.0f}% "
              f"prima, {sum(r[3] for r in lifted) / len(lifted):.0f}% dopo; visto {sum(r[5] >= 1 for r in lifted) / len(lifted):.0%}\n")


RADAR_CHECK_MONTHS = (8, 12)
RADAR_LATENCY_MIN = 10


def radar_report(path):
    """«Is it raining now?»: the radar's image of ten or twenty minutes ago against the app's hero, the
    truth being what falls at the airport (PLANNING, «Il radar: R1, la misura»). Chosen on June, July,
    October and November 2025, checked on August and December."""
    with gzip.open(path, "rt", encoding="utf-8") as f:
        data = json.load(f)
    fields = {name: i for i, name in enumerate(data["fields"])}
    quarter = dt.timedelta(minutes=15)
    rows, unseen = [], collections.Counter()
    for period in data["periods"]:
        first = dt.datetime.fromisoformat(period["start"])
        images = [first + dt.timedelta(hours=h // 2, minutes=data["minutes"][h % 2]) for h in range(len(period["stations"][0]["radar"]))]
        for st in period["stations"]:
            computed = st["lat"] >= 43.6  # NowcastCoverage: the quarter is ICON-D2's own down to here

            def app(at):
                """The hero at [at]: the quarter just ended, or its hour where that is cut in four."""
                q = int((at - first).total_seconds() // 900)
                i = -(-q // 4)  # the slot whose hour holds that quarter
                if not 0 < q < len(st["quarter_mm"]) or i >= len(st["hour_mm"]):
                    return None
                mm = st["quarter_mm"][q] * 4 if computed and st["quarter_mm"][q] is not None else st["hour_mm"][i]
                chance = st["chance"][i]
                return None if mm is None else mm >= 0.1 - 1e-9 and (chance is None or chance >= 20)

            reports = {}
            for valid, wx in st["metar"]:
                tokens = [] if wx in (None, "", "null", "M") else [t for t in wx.split() if not t.startswith(("VC", "RE"))]
                reports[parse_time(valid)] = [t for t in tokens if any(p in t for p in PRECIP_TOKENS)]
            for at, falls in reports.items():
                k = int(((at - dt.timedelta(minutes=RADAR_LATENCY_MIN + data["minutes"][0])) - first).total_seconds() // 1800)
                if not 0 <= k < len(images) or at - images[k] > dt.timedelta(minutes=30):
                    continue
                said = app(at)
                if said is None:
                    continue
                seen = st["radar"][k]
                group = "pianura padana" if st["id"] in PO_VALLEY else "resto d'Italia"
                unseen[group, seen is None] += 1
                drizzle = bool(falls) and all("DZ" in t for t in falls)
                later = {}
                for ahead in (30, 60):
                    then = reports.get(at + dt.timedelta(minutes=ahead))
                    if then is not None:
                        later[ahead] = (app(at + dt.timedelta(minutes=ahead) + quarter), bool(then))
                rows.append((at.month, group, seen, said, bool(falls), drizzle, later, st["id"]))
    for group in ("pianura padana", "resto d'Italia"):
        print(f"{group}: {unseen[group, True] + unseen[group, False]} rapporti, il radar non vede il luogo nel "
              f"{unseen[group, True] / max(1, unseen[group, True] + unseen[group, False]):.1%}")

    def wet(seen, stat, bar):
        value = seen and seen[fields[stat]]
        return None if value is None else value >= bar

    rules = collections.OrderedDict({"l'app (l'hero)": lambda r: r[3]})
    for stat in ("pixel", "max3", "mean3", "max5"):
        for bar in (0.1, 0.2, 0.5, 1.0):
            name = f"{stat} {bar}"
            rules[f"radar, {name}"] = lambda r, s=stat, b=bar: bool(wet(r[2], s, b))
            rules[f"radar o app, {name}"] = lambda r, s=stat, b=bar: bool(wet(r[2], s, b)) or r[3]
            rules[f"radar, app dove non vede, {name}"] = lambda r, s=stat, b=bar: r[3] if wet(r[2], s, b) is None else wet(r[2], s, b)

    def score(rs, rule, truth=lambda r: r[4]):
        a = b = c = d = 0
        for r in rs:
            said, real = rule(r), truth(r)
            a, b, c, d = a + (said and real), b + (said and not real), c + (not said and real), d + (not said and not real)
        expected = ((a + b) * (a + c) + (c + d) * (b + d)) / max(1, a + b + c + d)
        return {"detti": a + b, "giusti": a / max(1, a + b), "presi": a / max(1, a + c), "csi": a / max(1, a + b + c),
                "hss": (a + d - expected) / max(1, a + b + c + d - expected), "visti": a + c}

    learn = [r for r in rows if r[0] not in RADAR_CHECK_MONTHS]
    check = [r for r in rows if r[0] in RADAR_CHECK_MONTHS]
    order = sorted(rules, key=lambda n: -score(learn, rules[n])["csi"])
    print(f"\n{len(learn)} rapporti per scegliere, {len(check)} per controllare\n\nLe prime nei mesi di scelta (CSI):")
    for name in order[:8] + ["l'app (l'hero)"]:
        v = score(learn, rules[name])
        print(f"  {name:<44}{v['csi']:.3f}  giusti {v['giusti']:.0%}  presi {v['presi']:.0%}")
    best = order[0]
    alone = next(n for n in order if n.startswith("radar, ") and "app" not in n)
    # The files of the platform's own site (29 dic 2026), the reserve when the service does not answer: the same rain in
    # steps of 100/255 mm/h, so that the bar of 0.5 falls on the second step, 0.59. Read here, never chosen here.
    site = "i file del sito, app dove non vede"
    step = 100 / 255
    rules[site] = lambda r: r[3] if wet(r[2], "max5", 0) is None else round(r[2][fields["max5"]] / step) * step >= 0.5
    print(f"\nScelta: {best}\n\n| mesi di controllo | rapporti | piove | regola | giusti | presi | CSI | HSS |\n|---|---:|---:|---|---:|---:|---:|---:|")
    slices = [("tutti", lambda r: True), ("pianura padana", lambda r: r[1] == "pianura padana"), ("resto d'Italia", lambda r: r[1] != "pianura padana"),
              ("agosto", lambda r: r[0] == 8), ("dicembre", lambda r: r[0] == 12),
              ("pianura padana, agosto", lambda r: r[0] == 8 and r[1] == "pianura padana"),
              ("pianura padana, dicembre", lambda r: r[0] == 12 and r[1] == "pianura padana")]
    for name, of in slices:
        rs = [r for r in check if of(r)]
        for rule in dict.fromkeys(("l'app (l'hero)", best, alone, site)):
            v = score(rs, rules[rule])
            print(f"| {name} | {len(rs)} | {v['visti']} | {rule} | {v['giusti']:.0%} | {v['presi']:.0%} | {v['csi']:.2f} | {v['hss']:.2f} |")
    print("\nLa pioggia che il radar sente, tutti i mesi: pioviggine sola / il resto")
    for month in sorted({r[0] for r in rows}):
        for group in ("pianura padana", "resto d'Italia"):
            rs = [r for r in rows if r[0] == month and r[1] == group and r[4] and r[2]]
            dz, ra = [r for r in rs if r[5]], [r for r in rs if not r[5]]
            print(f"  mese {month:>2}, {group:<15}" + "  /  ".join(
                f"{sum(rules[alone](r) for r in part) / max(1, len(part)):.0%} di {len(part)}" for part in (dz, ra)))
    print("\nLa stessa immagine letta come previsione, mesi di controllo (R3): CSI")
    for ahead in (30, 60):
        for name, of in slices[:5]:
            rs = [r for r in check if of(r) and ahead in r[6] and r[6][ahead][0] is not None]
            now = score(rs, rules[best], lambda r: r[6][ahead][1])
            model = score(rs, lambda r: r[6][ahead][0], lambda r: r[6][ahead][1])
            print(f"  fra {ahead} min, {name:<16} l'app {model['csi']:.2f} (giusti {model['giusti']:.0%}, presi {model['presi']:.0%})   "
                  f"il radar di adesso {now['csi']:.2f} (giusti {now['giusti']:.0%}, presi {now['presi']:.0%})")
    print()


def radar_soon_report(path):
    """«Rain within the hour»: what the app announces against what the radar sees around the place
    (PLANNING, «La pioggia tra poco: la misura»). Chosen on June-August and October-December 2025, checked on
    January-May and September 2025 and June-August 2024."""
    with gzip.open(path, "rt", encoding="utf-8") as f:
        data = json.load(f)
    radii = data["radii"]
    rows = []
    for period in data["periods"]:
        first = dt.datetime.fromisoformat(period["start"])
        check = period["start"] not in ("2025-06-01", "2025-10-01")
        for st in period["stations"]:
            north = st["lat"] >= 43.6  # NowcastCoverage: here the app reads the quarters
            mm, chance, quarter = st["hour_mm"], st["chance"], st["quarter_mm"]

            def falls(i):
                """The hour that ENDS at slot i is wet for the engine: 0.1 mm at 20%, or at no chance said."""
                return 0 <= i < len(mm) and mm[i] is not None and mm[i] >= 0.1 - 1e-9 and (chance[i] is None or chance[i] >= 20)

            def umbrella(i):
                """AlertEngine.isUmbrella and not isFewDrops: 70%, in a spell of 1 mm or of three hours."""
                if not falls(i) or chance[i] is None or chance[i] < 70:
                    return False
                lo = hi = i
                while falls(lo - 1) or falls(lo - 2):
                    lo -= 1 if falls(lo - 1) else 2
                while falls(hi + 1) or falls(hi + 2):
                    hi += 1 if falls(hi + 1) else 2
                spell = [k for k in range(lo, hi + 1) if falls(k)]
                return sum(mm[k] for k in spell) >= 1.0 - 1e-9 or len(spell) >= 3

            def starts_in(at):
                """Minutes to the rain the app announces, 0 when its slot is under way; None when there is none within two hours."""
                gone = (at - first).total_seconds() / 60
                if north:
                    for q in range(int(gone // 15) + 1, int(gone // 15) + 10):  # the quarter that ends at slot q
                        if q < len(quarter) and quarter[q] is not None and quarter[q] * 4 >= 0.1 - 1e-9:
                            c = chance[-(-q // 4)] if -(-q // 4) < len(chance) else None
                            if c is None or c >= 20:
                                return max(0.0, (q - 1) * 15 - gone)
                    return None
                for i in range(int(gone // 60) + 1, int(gone // 60) + 4):
                    if umbrella(i):
                        return max(0.0, (i - 1) * 60 - gone)
                return None

            seen = {}
            for valid, wx, recent in st["metar"]:
                tokens = [] if wx in (None, "", "null", "M") else [t for t in wx.split() if not t.startswith(("VC", "RE"))]
                seen[parse_time(valid)] = (any(p in t for t in tokens for p in PRECIP_TOKENS), bool(recent))
            times = sorted(seen)
            for at in times:
                k = int((at - dt.timedelta(minutes=RADAR_LATENCY_MIN + data["minutes"][0]) - first).total_seconds() // 1800)
                if not 0 <= k < len(st["radar"]) or st["radar"][k] is None:
                    continue
                reach, peaks = st["radar"][k][0], st["radar"][k][1:]
                if peaks[0] >= 0.5:  # it rains now, by RadarNow: nothing is announced
                    continue
                arrived, whole = {}, True
                for ahead in (30, 60, 120):
                    after = times[bisect.bisect_right(times, at):bisect.bisect_right(times, at + dt.timedelta(minutes=ahead + 5))]
                    whole = whole and bool(after) and after[-1] >= at + dt.timedelta(minutes=ahead - 10)
                    arrived[ahead] = any(seen[t][0] or seen[t][1] for t in after)
                if not whole:
                    continue
                rows.append((check, north, at.month in (6, 7, 8), starts_in(at), reach, peaks, arrived, at.year))

    def quiet(r, i, bar):
        """Nothing around the place, by a radar that sees it all."""
        return r[4] >= radii[i] and (r[5][i] or 0.0) < bar

    def soon(r):
        return r[3] is not None and r[3] <= 60

    def tell(rs, i, bar):
        said = [r for r in rs if soon(r)]
        off = [r for r in said if quiet(r, i, bar)]
        left = [r for r in said if not quiet(r, i, bar)]
        came, lost = sum(r[6][60] for r in said), sum(r[6][60] for r in off)
        return {"detti": len(said), "tolti": len(off), "quota": len(off) / max(1, len(said)), "prima": came / max(1, len(said)),
                "tolti_veri": lost / max(1, len(off)), "restano": (came - lost) / max(1, len(left)), "persi": lost / max(1, came)}

    learn, check = [r for r in rows if not r[0]], [r for r in rows if r[0]]
    print(f"{len(learn)} momenti asciutti per scegliere, {len(check)} per controllare\n\nLe regole nei mesi di scelta:")
    rules = [(i, bar) for i in range(1, len(radii)) for bar in (0.1, 0.2, 0.5, 1.0)]
    announced = [r for r in learn if soon(r)]
    scored = {rule: tell(announced, *rule) for rule in rules}
    for (i, bar), v in scored.items():
        ok = v["persi"] <= 0.20 and v["tolti_veri"] <= 0.20
        print(f"  niente entro {radii[i]:>2} km da {bar} mm/h: toglie {v['quota']:.0%}, di cui arrivate {v['tolti_veri']:.0%}; "
              f"piogge perse {v['persi']:.0%}; restano giusti {v['restano']:.0%} (prima {v['prima']:.0%}){'  *' if ok else ''}")
    able = [rule for rule in rules if scored[rule]["persi"] <= 0.20 and scored[rule]["tolti_veri"] <= 0.20]
    if not able:
        print("\nNessuna regola sta nei due limiti: non entra.")
        return
    i, bar = max(able, key=lambda rule: scored[rule]["quota"])
    print(f"\nScelta: niente entro {radii[i]} km da {bar} mm/h\n\n| mesi di controllo | annunci | tolti | arrivate fra i tolti | restano giusti | prima | piogge perse |"
          "\n|---|---:|---:|---:|---:|---:|---:|")
    slices = [("tutti", lambda r: True), ("Nord, i quarti d'ora", lambda r: r[1]), ("Centro-Sud, le ore", lambda r: not r[1]),
              ("estate 2024", lambda r: r[2]), ("resto dell'anno", lambda r: not r[2])]
    result = {}
    for name, of in slices:
        v = result[name] = tell([r for r in check if of(r)], i, bar)
        print(f"| {name} | {v['detti']} | {v['tolti']} ({v['quota']:.0%}) | {v['tolti_veri']:.0%} | {v['restano']:.0%} | {v['prima']:.0%} | {v['persi']:.0%} |")
    whole = result["tutti"]
    tests = {
        "(a) i tolti si avverano al piu' il 20%": whole["tolti_veri"] <= 0.20,
        "(a) e al piu' il 25% in ogni fetta con 100 tolti": all(v["tolti_veri"] <= 0.25 for v in result.values() if v["tolti"] >= 100),
        "(b) i restanti hanno ragione 10 punti in piu'": whole["restano"] - whole["prima"] >= 0.10,
        "(c) piogge perse al piu' il 25%": whole["persi"] <= 0.25,
        "(d) toglie almeno un annuncio su quattro": whole["quota"] >= 0.25,
    }
    print()
    for name, passed in tests.items():
        print(f"  {'si' if passed else 'NO'}  {name}")
    print("\nPASSA" if all(tests.values()) else "\nNON PASSA")
    print("\nMesi di controllo, quando arriva (30 / 60 / 120 minuti):")
    for name, of in (("annuncio tolto", lambda r: soon(r) and quiet(r, i, bar)), ("annuncio che resta", lambda r: soon(r) and not quiet(r, i, bar)),
                     ("nessun annuncio, niente intorno", lambda r: not soon(r) and quiet(r, i, bar)),
                     ("nessun annuncio, pioggia entro 10 km", lambda r: not soon(r) and (r[5][radii.index(10)] or 0) >= 0.5)):
        rs = [r for r in check if of(r)]
        print(f"  {name:<38}{len(rs):>7}  " + " / ".join(f"{sum(r[6][a] for r in rs) / max(1, len(rs)):.0%}" for a in (30, 60, 120)))


def radar_drizzle_report(path):
    """The radar between 0.1 and 0.5 mm/h around the place: does it take a rain away from the model, or say nothing? (PLANNING, «La
    pioviggine del radar: il piano della misura»). One rule, chosen before; the months are the ones nobody had looked at."""
    with gzip.open(path, "rt", encoding="utf-8") as f:
        data = json.load(f)
    rows = []
    for period in data["periods"]:
        if period["start"] in ("2025-06-01", "2025-10-01"):
            continue
        first = dt.datetime.fromisoformat(period["start"])
        for st in period["stations"]:
            computed = st["lat"] >= 43.6  # NowcastCoverage, as in radar_report

            def app(at):
                q = int((at - first).total_seconds() // 900)
                i = -(-q // 4)
                if not 0 < q < len(st["quarter_mm"]) or i >= len(st["hour_mm"]):
                    return None
                mm = st["quarter_mm"][q] * 4 if computed and st["quarter_mm"][q] is not None else st["hour_mm"][i]
                chance = st["chance"][i]
                return None if mm is None else mm >= 0.1 - 1e-9 and (chance is None or chance >= 20)

            for valid, wx, _ in st["metar"]:
                at = parse_time(valid)
                k = int((at - dt.timedelta(minutes=RADAR_LATENCY_MIN + data["minutes"][0]) - first).total_seconds() // 1800)
                said = app(at)
                if not 0 <= k < len(st["radar"]) or said is None:
                    continue
                tokens = [] if wx in (None, "", "null", "M") else [t for t in wx.split() if not t.startswith(("VC", "RE"))]
                falls = any(p in t for t in tokens for p in PRECIP_TOKENS)
                near = st["radar"][k] and st["radar"][k][1]  # within two squares each way: RadarNow's five by five
                rows.append((st["id"] in PO_VALLEY, at.month in (10, 11, 12, 1, 2, 3), near, said, falls))

    def between(low):
        """Rain from 0.5, dry under [low], the model's word between the two and where the radar does not see."""
        return lambda r: r[3] if r[2] is None or low <= r[2] < 0.5 else r[2] >= 0.5

    step = 100 / 255
    rules = collections.OrderedDict([
        ("l'app sola", lambda r: r[3]), ("oggi", between(0.5)), ("la regola: fra 0.1 e 0.5 il modello", between(0.1)),
        ("fra 0.2 e 0.5 il modello", between(0.2)), ("piove da 0.1 in su", lambda r: r[3] if r[2] is None else r[2] >= 0.1),
        ("la regola, dai file del sito", lambda r: between(0.1)(r[:2] + (None if r[2] is None else round(r[2] / step) * step,) + r[3:]))])

    def score(rs, rule):
        a = sum(rule(r) and r[4] for r in rs)
        b = sum(rule(r) and not r[4] for r in rs)
        c = sum(not rule(r) and r[4] for r in rs)
        return a / max(1, a + b), a / max(1, a + c), a / max(1, a + b + c)

    slices = [("tutti", lambda r: True), ("pianura padana, gen-mar", lambda r: r[0] and r[1]), ("pianura padana, apr-set", lambda r: r[0] and not r[1]),
              ("resto d'Italia, gen-mar", lambda r: not r[0] and r[1]), ("resto d'Italia, apr-set", lambda r: not r[0] and not r[1])]
    print(f"{len(rows)} rapporti\n\n| | regola | giusti | presi | CSI |\n|---|---|---:|---:|---:|")
    for name, of in slices:
        rs = [r for r in rows if of(r)]
        for rule, says in rules.items():
            print(f"| {name} | {rule} | {{:.1%}} | {{:.1%}} | {{:.3f}} |".format(*score(rs, says)))
    print("\nFra 0.1 e 0.5 mm/h, quante volte cade davvero qualcosa:\n\n| | col modello che ha pioggia (i casi che cambiano) | col modello asciutto |\n|---|---:|---:|")
    share = {}
    for name, of in slices:
        cells = []
        for model in (True, False):
            rs = [r for r in rows if of(r) and r[2] is not None and 0.1 <= r[2] < 0.5 and r[3] == model]
            hits = sum(r[4] for r in rs)
            cells.append(f"{hits / max(1, len(rs)):.0%} di {len(rs)}")
            if model:
                share[name] = (hits / max(1, len(rs)), len(rs))
        print(f"| {name} | " + " | ".join(cells) + " |")
    dry = [r for r in rows if r[2] is not None and r[2] < 0.1 and r[3]]
    print(f"\nSotto 0.1 col modello che ha pioggia: cade {sum(r[4] for r in dry) / max(1, len(dry)):.0%} di {len(dry)}")
    now, then = score(rows, rules["oggi"]), score(rows, rules["la regola: fra 0.1 e 0.5 il modello"])
    tests = {"(a) almeno il 50% dei casi cambiati": share["tutti"][0] >= 0.5,
             "(b) almeno il 40% in ogni fetta da 100 casi": all(v >= 0.4 for v, n in share.values() if n >= 100),
             "(c) il CSI non scende": then[2] >= now[2], "(c) giusti: al piu' 2 punti meno": now[0] - then[0] <= 0.02}
    print()
    for name, passed in tests.items():
        print(f"  {'si' if passed else 'NO'}  {name}")
    print("\nNON SI DECIDE" if share["tutti"][1] < 100 else "\nPASSA" if all(tests.values()) else "\nNON PASSA")


VOTE_ALL = ("best_match", IFS, UKMO, KNMI, DMI, "icon_d2", "icon_eu", "italia_meteo_arpae_icon_2i", "icon_global", GFS)
VOTE_RULES = collections.OrderedDict([
    ("oggi", None), ("almeno due modelli", lambda n, of: n >= 2), ("almeno metà", lambda n, of: 2 * n >= of),
    ("più di metà", lambda n, of: 2 * n > of)])


def csi_of(cells):
    a, b, c = cells
    return a / max(1, a + b), a / max(1, a + c), a / max(1, a + b + c)


def vote_difference(rows, rule, other, draws=400):
    """[rule]'s CSI less [other]'s and the 90% of it, the days drawn again with all their airports: near rains are one case."""
    days = collections.defaultdict(lambda: [0] * 6)
    for day, seen, said in rows:
        for at, name in ((0, rule), (3, other)):
            if said[name] or seen:
                days[day][at + (0 if said[name] and seen else 1 if said[name] else 2)] += 1
    kept, dice = list(days.values()), random.Random(1)
    if not kept:
        return 0.0, 0.0, 0.0

    def gap(some):
        t = [sum(column) for column in zip(*some)]
        return csi_of(t[:3])[2] - csi_of(t[3:])[2]
    drawn = sorted(gap(dice.choices(kept, k=len(kept))) for _ in range(draws))
    return gap(kept), drawn[int(draws * 0.05)], drawn[int(draws * 0.95) - 1]


def vote_table(title, rows, names, against="oggi"):
    print(f"\n{title}: {len(rows)} casi, {sum(r[1] for r in rows)} con qualcosa che cade\n\n| regola | giusti | viste | CSI | differenza (90%) |\n|---|---:|---:|---:|---:|")
    for name in names:
        cells = [sum(r[2][name] and r[1] for r in rows), sum(r[2][name] and not r[1] for r in rows), sum(not r[2][name] and r[1] for r in rows)]
        gap = "" if name == against else "%+.3f (%+.3f, %+.3f)" % vote_difference(rows, name, against)
        print("| %s | %.1f%% | %.1f%% | %.3f | %s |" % ((name,) + tuple(100 * v for v in csi_of(cells)[:2]) + (csi_of(cells)[2], gap)))


def rain_votes_report(data):
    """The witnesses' rain as votes on an hour (PLANNING, «La pioggia dei testimoni: il piano della misura», A)."""
    rows, alone = [], collections.defaultdict(lambda: [0, 0, 0])
    for st in data["stations"]:
        S = PlanStation(st)
        models = {m: Series(S.h, m) for m in VOTE_ALL}
        for i in range(len(S.times) - 1):
            seen, chance = S.seen_wet(i), S.chance(i)
            mm = S.best("precipitation", i + 1)
            if seen is None or mm is None or chance is None:
                continue
            votes = [wet(S.best, i)] + [wet(models[m], i) for m in (IFS, UKMO, KNMI, DMI)
                                        if models[m]("precipitation", i + 1) is not None and not same_model(S.best, models[m], i)]
            said = {name: rule(sum(votes), len(votes)) if rule else S.wet(i) for name, rule in VOTE_RULES.items()}
            season = {12: "inverno", 1: "inverno", 6: "estate", 7: "estate", 8: "estate"}.get(S.times[i].month, "ottobre")
            rows.append((S.times[i].date(), seen, said, plan_group(st["icao"]), season))
            for m in VOTE_ALL:
                if models[m]("precipitation", i + 1) is not None:
                    w = wet(models[m], i)
                    if w or seen:
                        alone[plan_group(st["icao"]), season, m][0 if w and seen else 1 if w else 2] += 1
    for season in ("inverno", "estate", "ottobre"):
        vote_table(season, [r[:3] for r in rows if r[4] == season], VOTE_RULES)
    control = [r for r in rows if r[4] != "inverno"]
    vote_table("controllo (estate e ottobre)", [r[:3] for r in control], VOTE_RULES)
    for group in ("pianura padana", "resto d'Italia", "resto d'Europa"):
        for season in ("inverno", "estate", "ottobre"):
            vote_table(f"{group}, {season}", [r[:3] for r in rows if r[3] == group and r[4] == season], VOTE_RULES)
        vote_table(f"{group}, controllo", [r[:3] for r in control if r[3] == group], VOTE_RULES)
    print("\nOgni modello da solo, 0,1 mm: giusti / viste / CSI\n\n| | " + " | ".join(SHORT.get(m, "ICON-2I") for m in VOTE_ALL) + " |\n|---|" + "---:|" * len(VOTE_ALL))
    for group in ("pianura padana", "resto d'Italia", "resto d'Europa"):
        for season in ("inverno", "estate", "ottobre"):
            print(f"| {group}, {season} | " + " | ".join(
                "%.0f / %.0f / **%.2f**" % (lambda v: (100 * v[0], 100 * v[1], v[2]))(csi_of(alone[group, season, m])) if sum(alone[group, season, m]) else "–"
                for m in VOTE_ALL) + " |")


def radar_votes_report(path, witnesses_path):
    """The radar between 0.1 and 0.5 mm/h, decided by the models' votes (the same plan, B)."""
    with gzip.open(path, "rt", encoding="utf-8") as f:
        data = json.load(f)
    with gzip.open(witnesses_path, "rt", encoding="utf-8") as f:
        rain = json.load(f)["periods"]
    rules = ("oggi", "fra 0,1 e 0,5 almeno metà dei modelli", "la stessa, con ICON-2I", "piove da 0,1 in su")
    italian = "italia_meteo_arpae_icon_2i"
    rows, faint = [], collections.defaultdict(lambda: [0, 0])
    for period in data["periods"]:
        first = dt.datetime.fromisoformat(period["start"])
        for st in period["stations"]:
            others = rain.get(period["start"], {}).get(st["id"])
            if others is None:
                continue
            computed = st["lat"] >= 43.6
            for report in st["metar"]:
                at, wx = parse_time(report[0]), report[1]
                k = int((at - dt.timedelta(minutes=RADAR_LATENCY_MIN + data["minutes"][0]) - first).total_seconds() // 1800)
                q = int((at - first).total_seconds() // 900)
                i = -(-q // 4)
                if not 0 <= k < len(st["radar"]) or not 0 < q < len(st["quarter_mm"]) or i >= len(st["hour_mm"]) or st["hour_mm"][i] is None:
                    continue
                mm = st["quarter_mm"][q] * 4 if computed and st["quarter_mm"][q] is not None else st["hour_mm"][i]
                app = mm >= 0.1 - 1e-9 and (st["chance"][i] is None or st["chance"][i] >= 20)
                votes = [st["hour_mm"][i] >= 0.1 - 1e-9] + [v[i] >= 0.1 - 1e-9 for m, v in others.items() if m != italian and v and i < len(v) and v[i] is not None]
                own = others.get(italian)
                six = votes + ([own[i] >= 0.1 - 1e-9] if own and i < len(own) and own[i] is not None else [])
                near = st["radar"][k] and st["radar"][k][1]
                tokens = [] if wx in (None, "", "null", "M") else [t for t in wx.split() if not t.startswith(("VC", "RE"))]
                falls = any(p in t for t in tokens for p in PRECIP_TOKENS)
                half = 2 * sum(votes) >= len(votes)
                said = dict(zip(rules, (app,) * 4 if near is None else (near >= 0.5, near >= 0.5 or near >= 0.1 and half, near >= 0.5 or near >= 0.1 and 2 * sum(six) >= len(six), near >= 0.1)))
                group = ("pianura padana" if st["id"] in PO_VALLEY else "resto d'Italia") + (", ottobre-marzo" if at.month in (10, 11, 12, 1, 2, 3) else ", aprile-settembre")
                rows.append((at.date(), falls, said, group))
                if near is not None and 0.1 <= near < 0.5 and len(votes) == 5:
                    faint[group, sum(votes)][0] += falls
                    faint[group, sum(votes)][1] += 1
    vote_table("Italia", [r[:3] for r in rows], rules)
    groups = sorted({r[3] for r in rows})
    for group in groups:
        vote_table(group, [r[:3] for r in rows if r[3] == group], rules)
    print("\nFra 0,1 e 0,5 mm/h: quante volte cade qualcosa, per modelli su cinque che danno pioggia\n\n| | 0 | 1 | 2 | 3 | 4 | 5 |\n|---|" + "---:|" * 6)
    for group in groups:
        print(f"| {group} | " + " | ".join("%.0f%% di %d" % (100 * faint[group, n][0] / max(1, faint[group, n][1]), faint[group, n][1]) for n in range(6)) + " |")


RADAR_LIGHT_RULES = ("oggi", "debole con due modelli", "debole con un modello", "debole con metà dei modelli")


def radar_light_report(radar_path, models_path):
    """A light rain on the radar (0.5-2.5 mm/h within 5 km) and how many models have rain with it (PLANNING, «Il radar sopra Segrate»), every half
    hour of December 2026, each report with the image 10 to 39 minutes older. From 0.1 to 0.5 half of them decide, as in the app."""
    with gzip.open(radar_path, "rt", encoding="utf-8") as f:
        images = json.load(f)["images"]
    with gzip.open(models_path, "rt", encoding="utf-8") as f:
        data = json.load(f)
    first, start = dt.datetime.fromisoformat(data["start"]), min(map(parse_time, (k.replace("T", " ") for k in images)))
    rows, cases = [], collections.defaultdict(lambda: [0, 0])
    for icao, st in data["stations"].items():
        if not icao.startswith("LI"):
            continue
        others = {m: v for m, v in st["rain"].items() if v}
        for valid, wx, _, _ in st["metar"]:
            at = parse_time(valid)
            image = (at - dt.timedelta(minutes=10)).replace(minute=0) + dt.timedelta(minutes=40 if (at - dt.timedelta(minutes=10)).minute >= 40 else 10)
            if (at - dt.timedelta(minutes=10)).minute < 10:
                image -= dt.timedelta(minutes=30)
            i = -(-int((at - first).total_seconds() // 900) // 4)
            seen = (images.get(image.isoformat(timespec="minutes")) or {}).get(icao) if at >= start else None
            if not seen or i >= len(st["best"]["precipitation"]) or st["best"]["precipitation"][i] is None:
                continue
            votes = votes_at(st["best"]["precipitation"][i] >= 0.1 - 1e-9, others, i)
            if len(votes) < 3:
                continue
            near, wet, half, falls = seen[1], sum(votes), 2 * sum(votes) >= len(votes), fell(wx)
            faint = 0.1 <= near < 0.5 and half
            said = (near >= 0.5 or faint,) + tuple(near >= 2.5 or faint or near >= 0.5 and ok for ok in (wet >= 2, wet >= 1, half))
            rows.append((at.date(), falls, dict(zip(RADAR_LIGHT_RULES, said)), current_group(icao)))
            if near >= 0.5:
                case = cases["0,5-2,5" if near < 2.5 else "2,5 e più", min(wet, 3)]
                case[0] += falls
                case[1] += 1
    for name, some in [("Italia", rows)] + [(g, [r for r in rows if r[3] == g]) for g in ("pianura padana", "resto d'Italia")]:
        vote_table(name, [r[:3] for r in some], RADAR_LIGHT_RULES)
        for rule in RADAR_LIGHT_RULES[1:]:
            changed = [r[1] for r in some if r[2][rule] != r[2]["oggi"]]
            print(f"   «{rule}» ne cambia {len(changed)}, e cade qualcosa in {sum(changed)}")
    print("\nQuante volte cade qualcosa, per modelli che danno pioggia\n\n| radar, mm/h | 0 | 1 | 2 | 3 e più |\n|---|" + "---:|" * 4)
    for band in ("0,5-2,5", "2,5 e più"):
        print(f"| {band} | " + " | ".join("%.0f%% di %d" % (100 * cases[band, n][0] / max(1, cases[band, n][1]), cases[band, n][1]) for n in range(4)) + " |")


NOW_RULES = ("oggi", "almeno metà dei modelli", "oggi, o almeno metà")
ICON_2I = "italia_meteo_arpae_icon_2i"
#: Where `NowcastCoverage` reads the quarter: Italy north of 43.6° and these four of the airports outside it.
NOW_COMPUTED = {"LSZH", "EDDM", "LOWW", "LFPG"}


def fell(wx):
    tokens = [] if wx in (None, "", "null", "M") else [t for t in wx.split() if not t.startswith(("VC", "RE"))]
    return any(p in t for t in tokens for p in PRECIP_TOKENS)


def now_of(at, first, quarter_mm, hour_mm, chance, computed):
    """The app's own now at a report and the slot of its hour, or None: the quarter where one is computed, with the hour's chance."""
    q = int((at - first).total_seconds() // 900)
    i = -(-q // 4)
    if not 0 < q < len(quarter_mm) or i >= len(hour_mm) or hour_mm[i] is None:
        return None
    mm = quarter_mm[q] * 4 if computed and quarter_mm[q] is not None else hour_mm[i]
    return mm >= 0.1 - 1e-9 and (chance[i] is None or chance[i] >= 20), i


def votes_at(own, others, i, skip=()):
    return [own] + [v[i] >= 0.1 - 1e-9 for m, v in others.items() if m not in skip and v and i < len(v) and v[i] is not None]


def now_votes_report(path, witnesses_path):
    """With no radar: which rule on the models' votes (PLANNING, «Le misure e i modelli che cambiano», D), chosen on 2024-25."""
    with gzip.open(path, "rt", encoding="utf-8") as f:
        data = json.load(f)
    with gzip.open(witnesses_path, "rt", encoding="utf-8") as f:
        rain = json.load(f)["periods"]
    rows = []
    for period in data["periods"]:
        first = dt.datetime.fromisoformat(period["start"])
        for st in period["stations"]:
            others = rain.get(period["start"], {}).get(st["id"]) or {}
            for report in st["metar"]:
                at = parse_time(report[0])
                now = now_of(at, first, st["quarter_mm"], st["hour_mm"], st["chance"], st["lat"] >= 43.6)
                if now is None:
                    continue
                votes = votes_at(now[0], others, now[1], (ICON_2I,))
                half = 2 * sum(votes) >= len(votes)
                rows.append((at.date(), fell(report[1]), dict(zip(NOW_RULES, (now[0], half, now[0] or half))),
                             ("pianura padana" if st["id"] in PO_VALLEY else "resto d'Italia") + (", ottobre-marzo" if at.month in (10, 11, 12, 1, 2, 3) else ", aprile-settembre")))
    vote_table("Senza radar, Italia 2024-25", [r[:3] for r in rows], NOW_RULES)
    for group in sorted({r[3] for r in rows}):
        vote_table(group, [r[:3] for r in rows if r[3] == group], NOW_RULES)


BLEND_CHOICES = ("best_match", "media a tre", "casa pesa doppio", "solo di giorno")


def blend_choice(own, others, day, hour_local, name):
    """E's candidates: [own]'s temperature and the mean's, by ramp A on the lead day."""
    if name == "best_match" or not others:
        return own
    if name == "solo di giorno" and not 9 <= hour_local < 18:
        return own
    weight = 2 if name == "casa pesa doppio" else 1
    mean = (weight * own + sum(others)) / (weight + len(others))
    return own + blend_weight(day, 24, 72) * (mean - own)


def extreme_errors(times, zone, temps, series, day, out, group):
    """The errors of the day's high and low (UTC days, 18 hours of METAR at least), into [out]: (group, kind, day, date) -> {name: error}."""
    by_date = collections.defaultdict(list)
    for i, t in enumerate(times):
        by_date[t.date()].append(i)
    for date, idx in by_date.items():
        seen = [temps[i] for i in idx if temps[i] is not None]
        if len(idx) != 24 or len(seen) < MIN_METAR_HOURS or any(series(i, "best_match") is None for i in idx):
            continue
        for kind, pick in (("massima", max), ("minima", min)):
            out[group, kind].append((date, day, {n: abs(pick(series(i, n) for i in idx) - pick(seen)) for n in BLEND_CHOICES}))


def blend_choice_report(data):
    """E's choice among the three recipes, on the periods already seen: days 4-7, the high and the low, the Po valley and the rest."""
    out = collections.defaultdict(list)
    for st in data["stations"]:
        h = st["forecast"]["hourly"]
        times = [dt.datetime.strptime(t, "%Y-%m-%dT%H:%M") for t in h["time"]]
        obs = observations(st["metar"])
        near = [nearest(obs, t) for t in times]
        temps = [None if o is None else o["temp_c"] for o in near]
        zone = zone_of(st["icao"]) or dt.timezone.utc
        local = [t.replace(tzinfo=dt.timezone.utc).astimezone(zone).hour for t in times]
        for day in range(2, 8):
            best = lead_model(st, day, "best_match")
            ws = [lead_model(st, day, m) for m in BLEND_MODELS]
            if best is None or any(w is None for w in ws):
                continue
            others = [None if any(w("temperature_2m", i) is None for w in ws) else
                      [w("temperature_2m", i) for w in ws if not same_model(best, w, i)] for i in range(len(times))]

            def series(i, name):
                own = best("temperature_2m", i)
                return None if own is None or others[i] is None else blend_choice(own, others[i], day, local[i], name)
            extreme_errors(times, zone, temps, series, day, out, (st["period"], blend_group(st["icao"])))
    blend_table(out)


def blend_table(out):
    groups = sorted(out)
    print("\nErrore medio, °C, giorni 4-7 (fra parentesi i giorni 2-3)\n\n| | giorni | " + " | ".join(BLEND_CHOICES) + " |\n|---|---:|" + "---:|" * len(BLEND_CHOICES))

    def mean(cells, name, days):
        some = [c[2][name] for c in cells if c[1] in days]
        return sum(some) / max(1, len(some))
    total = collections.defaultdict(list)
    for key in groups:
        total[key[0][1] if isinstance(key[0], tuple) else key[0], key[1]] += out[key]
    for title, cells in [(f"{k[0]}, {k[1]}", out[k]) for k in groups] + [(f"**insieme, {g}, {k}**", c) for (g, k), c in sorted(total.items())]:
        print(f"| {title} | {len(cells)} | " + " | ".join("%.2f (%.2f)" % (mean(cells, n, range(4, 8)), mean(cells, n, (2, 3))) for n in BLEND_CHOICES) + " |")
    return total


CURRENT_RADAR_RULES = ("oggi", "almeno metà dei modelli", "la stessa, con ICON-2I", "piove da 0,1 in su")
CURRENT_NOW_RULES = ("oggi", "almeno metà dei modelli", "la stessa, con ICON-2I")


def current_group(icao):
    return "pianura padana" if icao in PO_VALLEY else "resto d'Italia" if icao.startswith("LI") else "resto d'Europa"


def copies_of(best, others):
    """The witnesses that are `best_match` at a station, read off the rain alone, the one column asked of them: the same amount in nine
    wet hours out of ten. The app's own test reads the temperature and the cloud."""
    out = set()
    for m, v in others.items():
        both = [(a, b) for a, b in zip(best, v or []) if a is not None and b is not None and (a > 0 or b > 0)]
        if len(both) >= 50 and sum(abs(a - b) < 0.05 for a, b in both) >= 0.9 * len(both):
            out.add(m)
    return out


def current_report(radar_path, models_path, since=None):
    """The rules on the models in use (PLANNING, «Le misure e i modelli che cambiano»): B with the radar, D without, on 13 May - 29 Dec
    2026; E, the temperature, on the autumn. [since] (YYYY-MM-DD) leaves out what a model no longer in use said: a report before that
    day, and a day ahead whose run is older."""
    since = since and dt.date.fromisoformat(since)
    with gzip.open(radar_path, "rt", encoding="utf-8") as f:
        images = json.load(f)["images"]
    with gzip.open(models_path, "rt", encoding="utf-8") as f:
        data = json.load(f)
    first, autumn = dt.datetime.fromisoformat(data["start"]), dt.datetime.fromisoformat(data["autumn"])
    seen_radar, seen_now, out = [], [], collections.defaultdict(list)
    copies = {}
    for icao, st in data["stations"].items():
        if not st.get("metar") or "rain" not in st:
            print(f"   manca {icao}")
            continue
        best, group = st["best"], current_group(icao)
        others = {m: v for m, v in st["rain"].items() if v}
        gone = copies_of(best["precipitation"], others)
        if gone:
            copies[icao] = sorted(gone)
            others = {m: v for m, v in others.items() if m not in gone}
        computed = icao in NOW_COMPUTED or icao.startswith("LI") and st["lat"] >= 43.6
        for valid, wx, _, _ in st["metar"]:
            at = parse_time(valid)
            now = now_of(at, first, st["quarter_mm"], best["precipitation"], best["precipitation_probability"], computed)
            if now is None:
                continue
            if since and at.date() < since:
                continue
            own, i = now
            falls = fell(wx)
            season = ", ottobre-dicembre" if at.month >= 10 else ", maggio-settembre"
            five, six = votes_at(own, others, i, (ICON_2I,)), votes_at(own, others, i)
            seen_now.append((at.date(), falls, dict(zip(CURRENT_NOW_RULES, (own, 2 * sum(five) >= len(five), 2 * sum(six) >= len(six)))), group, season))
            if not icao.startswith("LI") or at.minute < 20 or at.minute > 40 or at.hour % 3:
                continue
            image = images.get(f"{at:%Y-%m-%dT%H}:10")
            near = image and image.get(icao) and image[icao][1]
            if near is None:
                said = (own,) * 4
            else:
                hour = best["precipitation"][i] >= 0.1 - 1e-9
                five, six = votes_at(hour, others, i, (ICON_2I,)), votes_at(hour, others, i)
                said = (near >= 0.5, near >= 0.5 or near >= 0.1 and 2 * sum(five) >= len(five), near >= 0.5 or near >= 0.1 and 2 * sum(six) >= len(six), near >= 0.1)
            seen_radar.append((at.date(), falls, dict(zip(CURRENT_RADAR_RULES, said)), group, season))
        if "lead" in st:
            count = len(st["lead"]["temperature_2m_best_match"])
            times = [autumn + dt.timedelta(hours=k) for k in range(count)]
            obs = sorted((parse_time(v), None if number(t) is None else (number(t) - 32) * 5 / 9) for v, _, t, _ in st["metar"] if number(t) is not None)
            stamps = [o[0] for o in obs]
            temps = []
            for t in times:
                k = bisect.bisect_left(stamps, t)
                close = [obs[j] for j in (k - 1, k) if 0 <= j < len(obs) and abs((obs[j][0] - t).total_seconds()) <= 1800]
                temps.append(min(close, key=lambda o: abs((o[0] - t).total_seconds()))[1] if close else None)
            zone = zone_of(icao) or dt.timezone.utc
            local = [t.replace(tzinfo=dt.timezone.utc).astimezone(zone).hour for t in times]
            for day in range(2, 8):
                own_t, *rest = (st["lead"].get(f"temperature_2m_previous_day{day - 1}_{m}") for m in ("best_match", IFS, UKMO))
                if own_t is None or any(r is None for r in rest):
                    continue

                def series(i, name):
                    if own_t[i] is None or any(r[i] is None for r in rest):
                        return None
                    return blend_choice(own_t[i], [r[i] for r in rest if abs(r[i] - own_t[i]) > 0.001], day, local[i], name)
                extreme_errors(times, zone, temps, series, day, out, blend_group(icao))
    if since:
        out = {key: [c for c in cells if c[0] - dt.timedelta(days=c[1]) >= since] for key, cells in out.items()}
    print("Testimoni che sono best_match, tolti:", copies or "nessuno")
    for title, rows, rules in (("B, col radar", seen_radar, CURRENT_RADAR_RULES), ("D, senza radar", seen_now, CURRENT_NOW_RULES)):
        parts = [("tutti", rows)] + ([("Italia", [r for r in rows if r[3] != "resto d'Europa"])] if rules is CURRENT_NOW_RULES else [])
        for group in ("pianura padana", "resto d'Italia", "resto d'Europa"):
            for season in ("", ", maggio-settembre", ", ottobre-dicembre"):
                parts.append((group + season, [r for r in rows if r[3] == group and season in ("", r[4])]))
        for name, some in parts:
            if some:
                vote_table(f"{title}: {name}", [r[:3] for r in some], rules)
    total = blend_table(out)
    print("\nE, giorni 4-7, «casa pesa doppio» meno best_match, °C (90%: i giorni ricampionati, con tutti i loro aeroporti)\n")
    for kind in ("massima", "minima"):
        for group in (None, "pianura padana", "altrove"):
            days = collections.defaultdict(list)
            for (g, k), cells in total.items():
                if k == kind and group in (None, g):
                    for date, day, errors in cells:
                        if day >= 4:
                            days[date].append(errors["casa pesa doppio"] - errors["best_match"])
            kept, dice = list(days.values()), random.Random(1)

            def mean(some):
                return sum(map(sum, some)) / max(1, sum(map(len, some)))
            drawn = sorted(mean(dice.choices(kept, k=len(kept))) for _ in range(400)) if kept else [0] * 400
            print(f"| {kind}, {group or 'tutti'} | {sum(map(len, kept))} | {mean(kept):+.3f} ({drawn[20]:+.3f}, {drawn[379]:+.3f}) |")


def hour_votes_report(models_path, votes_path):
    """Every hour by more than half of the models, in Italy, one, two and three days ahead (PLANNING, «Ogni ora coi voti, in Italia: il
    piano»). The chance is the last run's at every distance, for both rules."""
    with gzip.open(models_path, "rt", encoding="utf-8") as f:
        data = json.load(f)
    with gzip.open(votes_path, "rt", encoding="utf-8") as f:
        ahead = json.load(f)
    first, start = dt.datetime.fromisoformat(data["start"]), dt.datetime.fromisoformat(ahead["start"])
    names = ("oggi", "più di metà dei modelli", "due su tre: casa, ICON-2I, IFS")
    for day, suffix in ((1, ""), (2, "_previous_day1"), (3, "_previous_day2")):
        rows, voters = [], collections.Counter()
        for icao, runs in ahead["stations"].items():
            st = data["stations"][icao]
            column = {m: runs.get(f"precipitation{suffix}_{m}") or [] for m in ("best_match", IFS, UKMO, KNMI, DMI, ICON_2I)}
            seen = collections.defaultdict(list)
            for valid, wx, _, _ in st["metar"]:
                at = parse_time(valid)
                if at >= start:
                    seen[at.replace(minute=0)].append(fell(wx))
            zone = "pianura padana" if icao in PO_VALLEY else "resto del nord e centro" if st["lat"] >= 43.6 else "sud e isole"
            for hour, falls in seen.items():
                i = int((hour - start).total_seconds() // 3600) + 1
                chance = st["best"]["precipitation_probability"][min(int((hour - first).total_seconds() // 3600) + 1, len(st["best"]["precipitation_probability"]) - 1)]
                own = column["best_match"][i] if i < len(column["best_match"]) else None
                if own is None or chance is None:
                    continue
                wet = own >= 0.1 - 1e-9
                votes = [wet] + [v[i] >= 0.1 - 1e-9 for m, v in column.items() if m != "best_match" and i < len(v) and v[i] is not None]
                voters[len(votes)] += 1
                alone = wet and chance >= 20
                pair = [column[m][i] for m in (ICON_2I, IFS) if i < len(column[m]) and column[m][i] is not None]
                others = sum(v >= 0.1 - 1e-9 for v in pair)
                two = alone if len(pair) < 2 else alone and (others >= 1 or chance >= 60) or not wet and chance >= 20 and others == 2
                rows.append((hour.date(), any(falls), dict(zip(names, (alone, 2 * sum(votes) > len(votes) if len(votes) >= 3 else alone, two))), zone))
        vote_table(f"Giorno {day}, Italia (modelli che rispondono: {dict(voters)})", [r[:3] for r in rows], names)
        print("ore false:", {n: sum(r[2][n] and not r[1] for r in rows) for n in names})
        for zone in ("pianura padana", "resto del nord e centro", "sud e isole"):
            vote_table(f"Giorno {day}, {zone}", [r[:3] for r in rows if r[3] == zone], names)


OPERA_RULES = ("oggi", "il radar aggiunge", "come in Italia", "aggiunge, coi voti da 0,1")
#: Where `NowcastCoverage` reads the quarter, of the airports of `measure_opera.py`.
OPERA_COMPUTED = {"LFPG", "LFLL", "LFBD", "EDDF", "EDDM", "EDDB", "EDDH", "LSZH", "LOWW", "LKPR", "EPKK", "LJLJ", "LDZA", "LZIB"}
OPERA_GROUPS = (
    ("isole britanniche", ("EG", "EI")), ("Europa di mezzo", ("LF", "EB", "EH", "ED", "LS", "LO")), ("penisola iberica", ("LE", "LP")),
    ("nord", ("EK", "EN", "ES", "EF", "EE", "EV", "EY")), ("est", ("LK", "EP", "LH", "LJ", "LD", "LZ", "LR", "LB", "LY")))


def opera_report(radar_path, models_path):
    """The European radar against the app's now, outside Italy (PLANNING, «Il radar fuori d'Italia: il piano della misura»): does a rain
    the radar adds, and never takes away, do harm? An image is read 13 to 28 minutes old, as on a phone."""
    with gzip.open(radar_path, "rt", encoding="utf-8") as f:
        images = sorted((dt.datetime.fromisoformat(k), v) for k, v in json.load(f)["images"].items() if v)
    with gzip.open(models_path, "rt", encoding="utf-8") as f:
        data = json.load(f)
    first, rows, copies, blind = dt.datetime.fromisoformat(data["start"]), [], {}, collections.Counter()
    for icao, st in data["stations"].items():
        others = {m: v for m, v in st["rain"].items() if v}
        gone = copies_of(st["best"]["precipitation"], others)
        if gone:
            copies[icao] = sorted(gone)
            others = {m: v for m, v in others.items() if m not in gone}
        reports = sorted((parse_time(valid), wx) for valid, wx in st["metar"])
        stamps = [r[0] for r in reports]
        group = next(name for name, prefixes in OPERA_GROUPS if icao.startswith(prefixes))
        for taken, image in images:
            lo, hi = (bisect.bisect_left(stamps, taken + dt.timedelta(minutes=m)) for m in (13, 29))
            for at, wx in reports[lo:hi]:
                now = now_of(at, first, st["quarter_mm"], st["best"]["precipitation"], st["best"]["precipitation_probability"], icao in OPERA_COMPUTED)
                if now is None:
                    continue
                own, i = now
                if image[icao] is None:
                    blind[icao] += 1
                    said = (own,) * 4
                    near = None
                else:
                    near = image[icao][1]
                    votes = votes_at(st["best"]["precipitation"][i] >= 0.1 - 1e-9, others, i)
                    faint = near >= 0.1 and 2 * sum(votes) >= len(votes)
                    said = (own, own or near >= 0.5, near >= 0.5 or faint, own or near >= 0.5 or faint)
                rows.append((at.date(), fell(wx), dict(zip(OPERA_RULES, said)), group, near))
    print("Immagini", len(images), "· testimoni che sono best_match, tolti:", copies or "nessuno", "· momenti senza radar:", dict(blind) or 0)
    for name, some in [("tutti", rows)] + [(g, [r for r in rows if r[3] == g]) for g, _ in OPERA_GROUPS]:
        vote_table(name, [r[:3] for r in some], OPERA_RULES)
    print("\n| dove la regola cambia: modello asciutto, radar bagnato | momenti | cade davvero (90%) |\n|---|---:|---:|")
    for name, test in [("da 0,5 mm/h", lambda r: r[4] >= 0.5), ("da 0,1 a 0,5, con metà dei modelli", lambda r: r[4] < 0.5 and r[2][OPERA_RULES[3]])]:
        for group in (None,) + tuple(g for g, _ in OPERA_GROUPS):
            days = collections.defaultdict(list)
            for r in rows:
                if r[4] is not None and not r[2]["oggi"] and test(r) and group in (None, r[3]):
                    days[r[0]].append(r[1])
            kept, dice = list(days.values()), random.Random(1)
            if not kept:
                continue

            def share(some):
                return 100 * sum(map(sum, some)) / sum(map(len, some))
            drawn = sorted(share(dice.choices(kept, k=len(kept))) for _ in range(400))
            print(f"| {name}, {group or 'tutti'} | {sum(map(len, kept))} | {share(kept):.0f}% ({drawn[20]:.0f}–{drawn[379]:.0f}) |")
    wrong = [r for r in rows if r[4] is not None and r[2]["oggi"] and r[4] < 0.1]
    print(f"\nModello bagnato e radar sotto 0,1: {len(wrong)} momenti, cade davvero nel {100 * sum(r[1] for r in wrong) / max(1, len(wrong)):.0f}%")


#: Where `NowcastCoverage` reads the quarter, of the second forty.
OPERA_COMPUTED_AGAIN = {"LFBO", "LFRS", "LFST", "LFMN", "EDDK", "EDDS", "EDDN", "EDDP", "LSGG", "LOWS", "LOWG", "LKTB", "EPGD", "EPWR"}
OPERA_AGAIN_RULES = ("oggi", "il radar aggiunge, come nell'app", "senza togliere i quadrati soli")


def opera_again_report(radar_path, *models_paths):
    """The same rule as it is in the app, with no lone square, at airports nobody had looked at (PLANNING, «Il radar fuori d'Italia: la seconda
    misura»): the first of [models_paths] decides, the others are read."""
    with gzip.open(radar_path, "rt", encoding="utf-8") as f:
        images = sorted((dt.datetime.fromisoformat(k), v) for k, v in json.load(f)["images"].items() if v)
    print("Immagini", len(images))
    for path in models_paths:
        with gzip.open(path, "rt", encoding="utf-8") as f:
            data = json.load(f)
        first, rows = dt.datetime.fromisoformat(data["start"]), []
        for icao, st in data["stations"].items():
            reports = sorted((parse_time(valid), wx) for valid, wx in st["metar"])
            stamps = [r[0] for r in reports]
            group = next(name for name, prefixes in OPERA_GROUPS if icao.startswith(prefixes))
            for taken, image in images:
                lo, hi = (bisect.bisect_left(stamps, taken + dt.timedelta(minutes=m)) for m in (13, 29))
                for at, wx in reports[lo:hi]:
                    now = now_of(at, first, st["quarter_mm"], st["best"]["precipitation"], st["best"]["precipitation_probability"],
                                 icao in OPERA_COMPUTED | OPERA_COMPUTED_AGAIN)
                    if now is None:
                        continue
                    _, raw, kept = image[icao] or (None, 0.0, 0.0)
                    rows.append((at.date(), fell(wx), dict(zip(OPERA_AGAIN_RULES, (now[0], now[0] or kept >= 0.5, now[0] or raw >= 0.5))), group, icao))
        print(f"\n# {path}: {len(data['stations'])} aeroporti")
        for name, some in [("tutti", rows)] + [(g, [r for r in rows if r[3] == g]) for g, _ in OPERA_GROUPS]:
            vote_table(name, [r[:3] for r in some], OPERA_AGAIN_RULES)
        today, app, raw = OPERA_AGAIN_RULES
        print("\n| dove | momenti | cade davvero (90%) |\n|---|---:|---:|")

        def line(name, some):
            days = collections.defaultdict(list)
            for r in some:
                days[r[0]].append(r[1])
            kept, dice = list(days.values()), random.Random(1)
            if kept:
                drawn = sorted(100 * sum(map(sum, d)) / sum(map(len, d)) for d in (dice.choices(kept, k=len(kept)) for _ in range(400)))
                print(f"| {name} | {len(some)} | {100 * sum(r[1] for r in some) / len(some):.0f}% ({drawn[20]:.0f}–{drawn[379]:.0f}) |")
        changed = [r for r in rows if r[2][app] and not r[2][today]]
        line("la regola cambia qualcosa", changed)
        for g, _ in OPERA_GROUPS:
            line(f"… {g}", [r for r in changed if r[3] == g])
        line("… senza il filtro", [r for r in rows if r[2][raw] and not r[2][today]])
        line("quel che il filtro toglie", [r for r in rows if r[2][raw] and not r[2][app]])
        most = collections.Counter(r[4] for r in changed)
        print("Gli aeroporti che contano di più:", ", ".join(f"{i} {sum(r[1] for r in changed if r[4] == i)} su {n}" for i, n in most.most_common(8)))


HEAT_NORTH = {"Bologna", "Bolzano", "Brescia", "Genova", "Milano", "Torino", "Trieste", "Venezia", "Verona"}
HEAT_CENTRE = {"Ancona", "Civitavecchia", "Firenze", "Frosinone", "Latina", "Perugia", "Rieti", "Roma", "Viterbo"}


def heat_report(cities, bulletins):
    """The heat's notification against the Ministry of Health's bulletin (PLANNING, «Le raffiche e il
    caldo: la misura»): a day of level 2 or 3 in one of its 27 cities, against rules read off
    `best_match`'s hours. Chosen on 2024 and 2025, checked on 2026."""
    import csv
    import zoneinfo
    zone = zoneinfo.ZoneInfo("Europe/Rome")
    with open(bulletins, encoding="utf-8") as f:
        level = {(r["citta"], r["data"]): int(r["livello"]) for r in csv.DictReader(x for x in f if x[0] != "#")}
    with gzip.open(cities, "rt", encoding="utf-8") as f:
        data = json.load(f)
    rows, hot_days = [], collections.defaultdict(list)
    for st in data["stations"]:
        group = "nord" if st["id"] in HEAT_NORTH else "centro" if st["id"] in HEAT_CENTRE else "sud e isole"
        for part in st["summers"]:
            first = dt.datetime.fromisoformat(part["start"]).replace(tzinfo=dt.timezone.utc)
            days = collections.defaultdict(list)
            for i, (feels, t) in enumerate(zip(part["feels"], part["t"])):
                at = (first + dt.timedelta(hours=i)).astimezone(zone)
                days[at.date()].append((at.hour, feels, t))
            before = 0.0
            for day, hours in sorted(days.items()):
                if len(hours) < 23:
                    continue
                second = sorted((f for _, f, _ in hours), reverse=True)[1]  # two hours at it or over
                row = {"city": st["id"], "group": group, "year": day.year, "day": day, "second": second, "before": before,
                       "night": min(t for h, _, t in hours if h < 9), "mean": sum(t for _, _, t in hours) / len(hours)}
                before = second
                row["level"] = level.get((st["id"], day.isoformat()))
                hot_days[(st["id"], day.year)].append((day, second))
                if row["level"] is not None:
                    rows.append(row)

    rules = collections.OrderedDict()
    for bar in range(33, 41):
        rules[f"percepita {bar}"] = lambda r, b=bar: r["second"] >= b
    for bar in range(33, 41):
        rules[f"percepita {bar}, 2o giorno"] = lambda r, b=bar: r["second"] >= b and r["before"] >= b
    for night in (20, 22, 24):
        for bar in range(33, 39):
            rules[f"percepita {bar}, notte {night}"] = lambda r, b=bar, n=night: r["second"] >= b and r["night"] >= n
    for bar in range(23, 32):
        rules[f"media {bar}"] = lambda r, b=bar: r["mean"] >= b

    def score(rs, rule):
        said = [r for r in rs if rule(r)]
        hit, real = sum(r["level"] >= 2 for r in said), sum(r["level"] >= 2 for r in rs)
        return len(said), hit, real, hit / max(1, len(said) + real - hit)

    learn, check = [r for r in rows if r["year"] < 2026], [r for r in rows if r["year"] == 2026]
    print(f"{len(learn)} giorni-citta' per scegliere, {len(check)} per controllare\n")
    print("| regola | 2024-25: CSI | 2026: detti | giusti | presi | CSI | nord | centro | sud e isole |\n|---|---:|---:|---:|---:|---:|---:|---:|---:|")
    best = sorted(rules, key=lambda name: -score(learn, rules[name])[3])
    shown = ["percepita 35"] + [name for name in best[:8] if name != "percepita 35"]
    shown += [next(n for n in best if n.startswith(kind) and tail(n)) for kind, tail in (
        ("percepita", lambda n: "," not in n), ("percepita", lambda n: "2o" in n), ("media", lambda n: True))]
    for name in dict.fromkeys(shown):
        rule = rules[name]
        said, hit, real, csi = score(check, rule)
        print(f"| {name} | {score(learn, rule)[3]:.2f} | {said / len(check):.0%} | {hit / max(1, said):.0%} | {hit / real:.0%} | {csi:.2f} | "
              + " | ".join(f"{score([r for r in check if r['group'] == g], rule)[3]:.2f}" for g in ("nord", "centro", "sud e isole")) + " |")
    print("\nLa regola di oggi (percepita 35 per due ore), per livello del bollettino: quante volte suona\n")
    today = rules["percepita 35"]
    for lv in range(4):
        rs = [r for r in rows if r["level"] == lv]
        print(f"  livello {lv}: {sum(map(today, rs)) / len(rs):.0%} di {len(rs)}")
    # How often it rings (`AlertEngine.findHeat`): a spell at risk is told when it rings on one of its
    # days or the day before.
    def rings(days, quiet, extreme):
        out = {}
        for day, second in days:
            recent = [out[d] for d in out if 0 < (day - d).days < quiet]
            if second >= 35 and (not recent or extreme and second >= 38 and max(recent) < 38):
                out[day] = second
        return out

    print("\nQuanto spesso suona: per estate e citta', Roma, Milano, e le serie a livello 2-3 annunciate\n")
    for name, quiet, extreme in (("ogni giorno", 1, False), ("ogni tre giorni", 3, False), ("ogni tre giorni, o a 38", 3, True),
                                 ("ogni quattro giorni, o a 38", 4, True)):
        total, by_city, spells, told = 0, collections.Counter(), 0, 0
        for (city, _), days in hot_days.items():
            rung = rings(days, quiet, extreme)
            total += len(rung)
            by_city[city] += len(rung)
            spell = []
            for day, _ in days + [(None, 0)]:
                if day and (level.get((city, day.isoformat())) or 0) >= 2:
                    spell.append(day)
                elif spell:
                    spells += 1
                    told += any(d in rung or d - dt.timedelta(1) in rung for d in spell)
                    spell = []
        print(f"  {name:<28}{total / len(hot_days):>5.1f}  Roma {by_city['Roma'] / 3:.0f}, Milano {by_city['Milano'] / 3:.0f}   {told}/{spells} ({told / spells:.0%})")
    print("\nPer citta', la regola di oggi, tre estati: giorni a livello 2-3, detti, giusti, e la percepita che li separa meglio\n")
    for city in dict.fromkeys(r["city"] for r in rows):
        rs = [r for r in rows if r["city"] == city]
        said, hit, real, csi = score(rs, today)
        top = max(range(30, 42), key=lambda b: score(rs, lambda r: r["second"] >= b)[3])
        print(f"  {city:<17}{real:>4}{said:>5}{hit / max(1, said):>6.0%}  CSI {csi:.2f}   {top}: {score(rs, lambda r: r['second'] >= top)[3]:.2f}")
    print()


GALE_KPH = 70.0  # AlertEngine.WIND_GUST_KPH
GALE_PAIRS = (("LSZH", "KLO"), ("LSGG", "GVE"))  # an airport's METAR beside its MeteoSwiss station


def gales_report(path, k=None):
    """The gusts of «Maltempo» against the ones seen (PLANNING, «Le raffiche e il caldo: la misura»):
    per day of the place, the archive's strongest gust against the strongest reported. MeteoSwiss
    gives the hour's true maximum; a METAR the ten minutes before it, so its bar is the gale's times k.
    [k] by hand is how the answer is tried for: the median below picks its days on the true gust, which
    lowers it (0.81, against 0.83 to 0.89 with the days picked on both), and the best bar turns on it."""
    import statistics
    import zoneinfo
    with gzip.open(path, "rt", encoding="utf-8") as f:
        data = json.load(f)

    def days_of(st, which):
        """(day, said, said the day before, seen, storm code in the day) of one period."""
        part = st["periods"][which]
        zone = zoneinfo.ZoneInfo("Europe/Zurich") if st["source"] == "meteoswiss" else zone_of(st["id"])
        first = dt.datetime.fromisoformat(part["start"]).replace(tzinfo=dt.timezone.utc)
        seen, days = part["seen"], collections.defaultdict(list)
        for i in range(len(part["gust"]) - 1):
            days[(first + dt.timedelta(hours=i)).astimezone(zone).date()].append(i)
        for day, hours in sorted(days.items()):
            if len(hours) < 23:
                continue
            if st["source"] == "meteoswiss":
                told = [seen["gust"][i] for i in hours if seen["gust"][i] is not None]
            else:
                told = [max(seen["gust"][i] or 0.0, seen["wind"][i] or 0.0) for i in hours if seen["reports"][i]]
            # The provider's gust is the hour's before its label, the rows' «next slot».
            said = [part["gust"][i + 1] for i in hours]
            before = [part["gust_day_before"][i + 1] for i in hours]
            if len(told) < 18 or any(v is None for v in said):
                continue
            storm = any(part["code"][i + 1] in (95, 96, 99) for i in hours)
            yield day, max(said), max(before) if None not in before else None, max(told), storm

    stations = {st["id"]: st for st in data["stations"]}
    ratios = []
    for airport, station in GALE_PAIRS:
        if airport in stations and station in stations:
            for which in (0, 1):
                true = {d: seen for d, _, _, seen, _ in days_of(stations[station], which)}
                pair = [seen / true[d] for d, _, _, seen, _ in days_of(stations[airport], which) if true.get(d, 0) >= 50]
                print(f"{airport} / {station}, periodo {which + 1}: {len(pair)} giorni da 50 km/h, METAR / vero {statistics.median(pair):.2f}")
                ratios += pair
    k = k or statistics.median(ratios)
    print(f"k = {k:.3f} su {len(ratios)} giorni: una burrasca nel METAR da {GALE_KPH * k:.0f} km/h\n")

    rows = []
    for st in data["stations"]:
        group = "Svizzera" if st["source"] == "meteoswiss" else "Italia" if st["id"].startswith("LI") else "resto d'Europa"
        for which in (0, 1):
            for day, said, before, seen, storm in days_of(st, which):
                rows.append((which, group, st["id"], said, before, seen if group == "Svizzera" else seen / k, storm))

    def score(rs, bar, k_said=3):
        told = [r for r in rs if r[k_said] is not None]
        hit = sum(r[k_said] >= bar and r[5] >= GALE_KPH for r in told)
        said = sum(r[k_said] >= bar for r in told)
        real = sum(r[5] >= GALE_KPH for r in told)
        return said, hit, real, hit / max(1, said + real - hit)

    slices = [("tutti", lambda r: True)] + [(g, lambda r, g=g: r[1] == g) for g in ("Italia", "resto d'Europa", "Svizzera")]
    print("| periodo | fetta | giorni | detti a 70 | visti | presi | CSI | un giorno prima: detti, visti |")
    print("|---|---|---:|---:|---:|---:|---:|---:|")
    for which in (0, 1, None):
        for name, of in slices:
            rs = [r for r in rows if of(r) and which in (r[0], None)]
            said, hit, real, csi = score(rs, GALE_KPH)
            s2, h2, _, _ = score(rs, GALE_KPH, 4)
            print(f"| {'tutto' if which is None else which + 1} | {name} | {len(rs)} | {said} | {hit / max(1, said):.0%} | "
                  f"{hit / max(1, real):.0%} di {real} | {csi:.2f} | {s2}, {h2 / max(1, s2):.0%} |")
    print("\nIl CSI per soglia detta, periodo 1 / periodo 2 (la verita' resta 70)\n")
    bars = (55, 60, 65, 70, 75, 80, 85, 90, 100)
    print("| fetta | " + " | ".join(map(str, bars)) + " |\n|---|" + "---:|" * len(bars))
    for name, of in slices:
        print(f"| {name} | " + " | ".join(
            " / ".join(f"{score([r for r in rows if of(r) and r[0] == w], b)[3]:.2f}" for w in (0, 1)) for b in bars) + " |")
    print("\nQuanto e' giusto un giorno detto, per la raffica detta, e il numero (vista su detta, mediana e quartili)\n")
    for name, of in slices:
        for lo, hi in ((60, 70), (70, 80), (80, 90), (90, 110), (110, 300)):
            rs = [r for r in rows if of(r) and lo <= r[3] < hi]
            if len(rs) >= 8:
                q = statistics.quantiles([r[5] / r[3] for r in rs], n=4)
                print(f"  {name:<16}{lo}-{hi}: {len(rs):>4} giorni, vista da 70 {sum(r[5] >= 70 for r in rs) / len(rs):.0%}, "
                      f"da 62 {sum(r[5] >= 62 for r in rs) / len(rs):.0%}, numero {q[1]:.2f} ({q[0]:.2f}-{q[2]:.2f})")
        rs = [r for r in rows if of(r) and r[3] >= GALE_KPH]
        if rs:
            print(f"  {name:<16}tutti i detti: numero {statistics.median(r[5] / r[3] for r in rs):.2f}")
    print("\nPer stazione, i detti a 70: detti, visti, veri\n")
    for ident in stations:
        said, hit, real, csi = score([r for r in rows if r[2] == ident], GALE_KPH)
        if said or real:
            print(f"  {ident:<5}{stations[ident]['name'][:26]:<27}{said:>4}{hit:>4}{real:>4}")
    print()


FOG_AHEAD_READS = (7, 13, 18, 21)


def fog_ahead_report(data):
    """A fog that has not begun, as a fact or a possibility (27 dic 2026, STATES §7). First the hero's:
    read at four hours of the day with no fog now, the first fog hour within twelve, and whether the
    airport sees one in the part of the day said. Then the open day's: a part most of whose hours (the
    lit ones by day) are fog, seen in it or not. The first day of every run: the best case."""
    hero, parts = collections.defaultdict(collections.Counter), collections.defaultdict(collections.Counter)
    names = ("notte", "mattino", "pomeriggio", "sera")
    for st in data["stations"]:
        zone = zone_of(st["icao"])
        h = st["forecast"]["hourly"]
        times = [dt.datetime.strptime(t, "%Y-%m-%dT%H:%M") for t in h["time"]]
        local = [t.replace(tzinfo=dt.timezone.utc).astimezone(zone) for t in times]
        obs = observations(st["metar"])
        seen = [observed_class(nearest(obs, t)) for t in times]
        best = Series(h, "best_match")
        models = [Series(h, m) for m in VOTES_WITNESSES]
        fog = [0 < i < len(times) - 1 and not wet(best, i) and votes_fog_now(
            best, lambda k: [w for w in models if not same_model(best, w, k)], i) for i in range(len(times))]
        place = blend_group(st["icao"])
        by_part = collections.defaultdict(list)
        for i, at in enumerate(local):
            by_part[(at.date(), part_of(at.hour))].append(i)
        for i in range(1, len(times) - 15):
            if local[i].hour not in FOG_AHEAD_READS or fog[i]:
                continue
            first = next((k for k in range(i + 1, i + 13) if fog[k]), None)
            if first is None or sum(seen[k] is not None for k in range(i + 1, i + 15)) < 10:
                continue
            part = part_of(local[first].hour)
            came = any(seen[k] == "fog" for k in by_part[(local[first].date(), part)] if k > i)
            for key in ("tutte", place, names[part]):
                hero[key]["dette"] += 1
                hero[key]["viste"] += came
        for (_, part), hours in by_part.items():
            if part == 0 or len(hours) < 6 or sum(seen[k] is not None for k in hours) < 5:
                continue
            lit = [k for k in hours if cos_zenith(st["lat"], st["lon"], times[k]) > 0]
            voters = hours if part == 3 or not lit else lit
            if sum(fog[k] for k in voters) * 2 >= len(voters):
                for key in ("tutte", names[part], f"{names[part]}, {place}"):
                    parts[key]["dette"] += 1
                    parts[key]["viste"] += any(seen[k] == "fog" for k in hours)
    for title, table in (("La nebbia in arrivo della frase in cima", hero), ("La nebbia di una parte del giorno aperto", parts)):
        print(f"\n{title}, vista in quella parte\n")
        for key, c in table.items():
            print(f"  {key:<28}{c['viste']:>4}/{c['dette']:<4} {c['viste'] / c['dette']:.0%}")
    print()


REPORTS = {
    "--blend-choice": blend_choice_report,
    "--rain-votes": rain_votes_report,
    "--fog-ahead": fog_ahead_report,
    "--day-chance": day_chance_report,
    "--early-fog": early_fog_report,
    "--hazard-hours": hazard_hours_report,
    "--frost-ladder": frost_ladder_report,
    "--blend": blend_report,
    "--sky-blend": sky_blend_report,
    "--sky-ties": sky_ties_report,
    "--fog-votes": fog_votes_report,
    "--veiled": veiled_report,
    "--showers": showers_report,
    "--possible-showers": possible_showers_report,
    "--hazards": hazards_report,
    "--fog-cover": fog_cover_report,
    "--wet-timing": wet_timing_report,
    "--sentence-plan": sentence_plan_report,
    "--nowcast-timing": nowcast_timing_report,
}


def main(paths):
    if paths and paths[0] == "--radar-soon":
        radar_soon_report(paths[1])
        return
    if paths and paths[0] == "--radar-drizzle":
        radar_drizzle_report(paths[1])
        return
    if paths and paths[0] == "--radar-light":
        radar_light_report(paths[1], paths[2])
        return
    if paths and paths[0] == "--hour-votes":
        hour_votes_report(paths[1], paths[2])
        return
    if paths and paths[0] == "--opera":
        opera_report(paths[1], paths[2])
        return
    if paths and paths[0] == "--opera-again":
        opera_again_report(*paths[1:])
        return
    if paths and paths[0] == "--current":
        current_report(paths[1], paths[2], paths[3] if len(paths) > 3 else None)
        return
    if paths and paths[0] == "--now-votes":
        now_votes_report(paths[1], paths[2])
        return
    if paths and paths[0] == "--radar-votes":
        radar_votes_report(paths[1], paths[2])
        return
    if paths and paths[0] == "--radar":
        radar_report(paths[1])
        return
    if paths and paths[0] == "--heat":
        heat_report(paths[1], paths[2])
        return
    if paths and paths[0] == "--gales":
        gales_report(paths[1], float(paths[2]) if len(paths) > 2 else None)
        return
    report = REPORTS.get(paths[0]) if paths else None
    if report is not None:
        data = {"stations": []}
        for path in paths[1:]:
            with gzip.open(path, "rt", encoding="utf-8") as f:
                part = json.load(f)
            for st in part["stations"]:
                st["period"] = f"{part['start']} – {part['end']}"
            data["stations"] += part["stations"]
        report(data)
        return
    data = {"stations": []}
    for path in paths:
        with gzip.open(path, "rt", encoding="utf-8") as f:
            part = json.load(f)
        print(f"Misura {part['start']} – {part['end']}, {len(part['stations'])} aeroporti")
        for st in part["stations"]:
            st["period"] = f"{part['start']} – {part['end']}"
        data["stations"] += part["stations"]
    print()

    fog_variants = collections.OrderedDict()
    mist_variants = collections.OrderedDict()
    sky_variants = collections.OrderedDict()
    sky_confusion = collections.defaultdict(collections.Counter)
    phase_variants = collections.OrderedDict()
    duplicates = collections.Counter()
    hours_seen = collections.Counter()
    per_station_fog = collections.defaultdict(lambda: collections.Counter())

    def fog_score(name):
        return fog_variants.setdefault(name, Score())

    def mist_score(name):
        return mist_variants.setdefault(name, Score())

    for st in data["stations"]:
        h = st["forecast"]["hourly"]
        times = [dt.datetime.strptime(t, "%Y-%m-%dT%H:%M") for t in h["time"]]
        obs = observations(st["metar"])
        sat = (st.get("satellite") or {}).get("hourly", {})
        sat_ghi = dict(zip(sat.get("time", []), sat.get("shortwave_radiation", [])))
        best = Series(h, "best_match")
        witnesses_all = [Series(h, m) for m in WITNESSES]

        for i in range(1, len(times) - 1):
            o = nearest(obs, times[i])
            seen = observed_class(o)
            # Witnesses for this hour: the families that are not best_match itself.
            witnesses = []
            for w in witnesses_all:
                if same_model(best, w, i):
                    duplicates[w.m] += 1
                else:
                    witnesses.append(w)
            hours_seen["ore"] += 1

            if seen is not None and seen != "precip" and not wet(best, i):
                hours_seen["ore asciutte con METAR"] += 1
                is_fog = seen == "fog"
                clear_air = o["vis"] is not None and o["vis"] >= MIST_M
                per_station_fog[st["icao"]]["osservata"] += is_fog
                base = engine_fog(best, i)
                per_station_fog[st["icao"]]["motore"] += base
                fog_score("oggi (motore attuale)").add(base, is_fog, clear_air)
                fog_score("solo il codice del provider").add(code_fog(best, i) and low(best, i, FOG_M), is_fog, clear_air)
                for rh in (90, 93, 95, 97):
                    fog_score(f"oggi + umidità ≥ {rh}%").add(base and humid(best, i, rh), is_fog, clear_air)
                vis_w = [w for w in witnesses if w.has("visibility")]
                votes = sum(low(w, i, FOG_M) for w in vis_w)
                fog_score("oggi + almeno 1 testimone < 1 km").add(base and votes >= 1, is_fog, clear_air)
                fog_score("oggi + almeno 2 testimoni < 1 km").add(base and votes >= 2, is_fog, clear_air)
                share = (1 + votes) / (1 + len(vis_w)) if vis_w else 1
                fog_score("oggi + metà dei modelli < 1 km").add(base and share >= 0.5, is_fog, clear_air)
                for rh in (93, 95):
                    fog_score(f"oggi + 1 testimone + umidità ≥ {rh}%").add(
                        base and votes >= 1 and humid(best, i, rh), is_fog, clear_air)
                    fog_score(f"oggi + (1 testimone o umidità ≥ {rh}%)").add(
                        base and (votes >= 1 or humid(best, i, rh)), is_fog, clear_air)
                agree = sum(low(w, i, FOG_M) or humid(w, i, 97) for w in witnesses)
                fog_score("oggi + 1 testimone (< 1 km o umidità ≥ 97%)").add(base and agree >= 1, is_fog, clear_air)
                fog_score("oggi + 2 testimoni (< 1 km o umidità ≥ 97%)").add(base and agree >= 2, is_fog, clear_air)
                for rh in (93, 95):
                    fog_score(f"oggi + 1 testim. (< 1 km o um. ≥ 97%) + um. ≥ {rh}%").add(
                        base and agree >= 1 and humid(best, i, rh), is_fog, clear_air)
                for wrh, own, share, label in ((97, 97, 0.0, "uno"), (97, 97, 0.49, "metà"),
                                               (97, 97, 0.5, "maggioranza"), (95, 97, 0.5, "maggioranza"),
                                               (98, 97, 0.5, "maggioranza"), (97, 97, 0.99, "tutti")):
                    fog_score(f"REGOLA APP {label}, testim. um.≥{wrh}, da solo um.≥{own}").add(
                        base and confirmed(best, witnesses, i, wrh, own, share), is_fog, clear_air)
                for wrh, own in ((97, 95), (97, 93), (97, 97), (95, 95), (98, 95)):
                    fog_score(f"REGOLA APP uno + sempre um. propria ≥{own}, testim. ≥{wrh}").add(
                        base and confirmed(best, witnesses, i, wrh, own, 0.0, own_always=True), is_fog, clear_air)
                fog_score("REGOLA APP senza testimoni: um. propria ≥95").add(
                    base and confirmed(best, [], i, 97, 95, 0.0, own_always=True), is_fog, clear_air)
                fog_score("un testimone qualsiasi < 1 km (persistente)").add(
                    any(persists(w, i, FOG_M) for w in vis_w), is_fog, clear_air)

                # Mist: 1–5 km. Everything under 5 km that is not fog.
                is_mist = seen == "mist"
                said_mist_base = (not base) and persists(best, i, MIST_M)
                mist_score("best_match < 5 km, persistente").add(said_mist_base, is_mist, clear_air)
                for rh in (85, 90, 93):
                    mist_score(f"best_match < 5 km, persistente, umidità ≥ {rh}%").add(
                        said_mist_base and humid(best, i, rh), is_mist, clear_air)
                mvotes = sum(low(w, i, MIST_M) for w in vis_w)
                mist_score("best_match < 5 km, persistente, + 1 testimone").add(
                    said_mist_base and mvotes >= 1, is_mist, clear_air)
                mist_score("best_match < 5 km, persistente, + 1 testimone, um. ≥ 90%").add(
                    said_mist_base and mvotes >= 1 and humid(best, i, 90), is_mist, clear_air)

            # The sky, against the satellite, in dry hours with no fog said or seen.
            slot = h["time"][i + 1]
            k = clearness(st["lat"], st["lon"], times[i + 1], sat_ghi.get(slot))
            truth = seen_sky(k)
            if truth is not None and not wet(best, i) and seen not in ("precip", "fog"):
                l, m, hi_ = (best(v, i) for v in ("cloud_cover_low", "cloud_cover_mid", "cloud_cover_high"))
                variants = {
                    "totale (motore attuale)": best("cloud_cover", i),
                    "basse + medie": combined(l, m),
                    "basse + medie + alte × 0,5": combined(l, m, hi_, 0.5),
                    "basse + medie + alte × 0,3": combined(l, m, hi_, 0.3),
                    "max(basse, medie)": None if l is None or m is None else max(l, m),
                    "luce del disegno (1; 0,8; 0,3)": opacity(l, m, hi_),
                }
                for name, cc in variants.items():
                    said = sky_bucket(cc)
                    if said is None:
                        continue
                    c = sky_variants.setdefault(name, collections.Counter())
                    c["n"] += 1
                    c["giusto"] += said == truth
                    c["coperto, c'era il sole"] += said == "cloudy" and truth == "sunny"
                    c["sole, era coperto"] += said == "sunny" and truth == "cloudy"
                    sky_confusion[name][(said, truth)] += 1

            # The phase, where the METAR saw precipitation and the model had some.
            ph_obs = observed_phase(o)
            if ph_obs is not None:
                said = phase(best, i)
                if said is not None:
                    c = phase_variants.setdefault("best_match", collections.Counter())
                    c["n"] += 1
                    c["giusto"] += said == ph_obs
                    c[f"{said}→{ph_obs}"] += said != ph_obs
                    others = [phase(w, i) for w in witnesses]
                    others = [p for p in others if p is not None]
                    if others:
                        tally = collections.Counter([said] + others)
                        top, n_top = tally.most_common(1)[0]
                        voted = top if n_top * 2 > len(others) + 1 else said
                        c = phase_variants.setdefault("voto (maggioranza, altrimenti best_match)", collections.Counter())
                        c["n"] += 1
                        c["giusto"] += voted == ph_obs
                        c[f"{voted}→{ph_obs}"] += voted != ph_obs

    rain_report(data)
    fog_without_own_visibility(data)
    duplicate_report(data)
    icon_2i_report(data)
    agreement_report(data)
    wet_timing_report(data)
    print("\nOre:", dict(hours_seen))
    print("Testimoni scartati perché identici a best_match (ore):", dict(duplicates))

    print("\nNEBBIA (< 1 km) nelle ore asciutte con un METAR")
    for name, s in fog_variants.items():
        print(s.row(name))
    print("\n  per aeroporto (ore di nebbia osservate / dette dal motore attuale):")
    print("  " + "  ".join(f"{k} {v['osservata']}/{v['motore']}" for k, v in sorted(per_station_fog.items())))

    print("\nFOSCHIA (1–5 km) nelle ore asciutte con un METAR, dove il motore non dice nebbia")
    for name, s in mist_variants.items():
        print(s.row(name))

    print("\nCIELO contro il satellite (ore di luce con il sole sopra 15°, asciutte, senza nebbia)")
    for name, c in sky_variants.items():
        n = c["n"]
        print(f"  {name:<30} ore {n:>5}  giusto {c['giusto'] / n:4.0%}  "
              f"«coperto» col sole {c['coperto, c\'era il sole'] / n:4.1%}  "
              f"«sole» col coperto {c['sole, era coperto'] / n:4.1%}")
    for name in ("totale (motore attuale)", "basse + medie", "luce del disegno (1; 0,8; 0,3)"):
        conf = sky_confusion[name]
        print(f"\n  {name}: detto (righe) contro visto (colonne)")
        print("            " + "".join(f"{t:>9}" for t in ("sunny", "partly", "cloudy")))
        for said in ("sunny", "partly", "cloudy"):
            print(f"    {said:<8}" + "".join(f"{conf[(said, t)]:>9}" for t in ("sunny", "partly", "cloudy")))

    print("\nFASE nelle ore con precipitazione nel METAR e nel modello")
    for name, c in phase_variants.items():
        n = c["n"]
        errors = {k: v for k, v in c.items() if "→" in k and v}
        print(f"  {name:<44} ore {n:>4}  giusto {c['giusto'] / n:4.0%}  errori {errors}")


if __name__ == "__main__":
    main(sys.argv[1:])
