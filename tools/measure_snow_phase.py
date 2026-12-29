#!/usr/bin/env python3
"""Sulla mappa del radar, dove nevica e dove piove? (PLANNING, «Pioggia o neve sulla mappa: il piano della misura», 29 dic 2026)

Il radar misura l'acqua, non che cos'e'. La regola in prova: **sopra la quota neve prevista e' neve, sotto e' pioggia, e in una fascia
intorno non si sa**. La quota e' quella che l'app ha gia' (`SnowLine`: `snowfall_height` di `best_match`, o lo zero termico meno 300 m), ed e'
**del luogo aperto**, non dei suoi dintorni: percio' qui un luogo giudica stazioni fino a 75 km, come farebbe la mappa.

- **la verita'**: i METAR che dicono pioggia, neve o le due insieme, ottobre 2025 - aprile 2026, di stazioni da 12 a 2129 m;
- **la previsione**: per ogni stazione il suo punto e fino a quattro luoghi dell'app entro 75 km, dall'archivio di Open-Meteo.

Costo: circa 80 punti per 15 chiamate = **1 200 chiamate** (il limite e' 5 000 l'ora), 17 richieste di METAR, un quarto d'ora. Nessuna
immagine del radar: la domanda e' che cosa cade, non dove.

**Il criterio, scritto prima dei numeri** (29 dic 2026):

1. la mezza fascia si sceglie fra 100, 200, 300 e 400 m su ottobre-dicembre: la piu' stretta che passa; poi si verifica su gennaio-aprile, mai guardato;
2. «neve» e' giusta almeno il **90%** delle volte, e «pioggia» almeno il **90%**, in media fra le stazioni (almeno 20 rapporti di quel verdetto);
   neve e pioggia insieme non smentiscono nessuna delle due;
3. margine tollerato: una fetta (la quota della stazione: sotto 400 m, 400-1500, sopra; la distanza del luogo: 0, fino a 40, fino a 75 km) puo'
   scendere all'**80%**; sotto, la regola non entra;
4. deve servire: almeno il **70%** dei rapporti ha un verdetto. Se la fascia si mangia il resto, tanto vale «pioggia o neve»;
5. se non passa **non si ritaglia** su dove passa: la mappa resta di un colore solo.

Seconda domanda, sugli stessi dati: **il titolo**. Oggi dice «Pioggia o neve» solo se nel luogo aperto ci sono 3 gradi o meno. Quante volte dice
«Pioggia» mentre una stazione entro 75 km riporta neve, contro la stessa scritta decisa dalla quota neve e dal terreno intorno? Entra se queste
bugie almeno si dimezzano. Vale anche se la prima risposta e' no.

    python tools/measure_snow_phase.py [--days 3]     scarica (con --days non salva)
    python tools/measure_snow_phase.py --analyze      legge l'archivio e dice i numeri
"""

import argparse
import collections
import csv
import datetime as dt
import gzip
import io
import json
import math
import os
import time
import urllib.parse

from gen_radar_map import project
from measure_against_metar import FORECAST_API, METAR_API, get, write

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSETS = os.path.join(ROOT, "app", "src", "main", "assets")
OUT = os.path.join(ROOT, "tools", "measurements", "snow-phase-2025-10-01-2026-04-30.json.gz")
START, SPLIT, END = dt.date(2025, 10, 1), dt.date(2026, 1, 1), dt.date(2026, 4, 30)
#: Quelle che nel periodo hanno riportato neve, contate prima di scrivere il criterio: sigla, nome, latitudine, longitudine, quota.
STATIONS = [
    ("LIVP", "Paganella", 46.143, 11.037, 2129), ("LIVR", "Passo Rolle", 46.298, 11.787, 2006), ("LIBQ", "Monte Scuro", 39.330, 16.396, 1720),
    ("LSZS", "Samedan", 46.534, 9.884, 1707), ("LIVD", "Dobbiaco", 46.730, 12.220, 1226), ("LOWI", "Innsbruck", 47.260, 11.344, 581),
    ("LIMW", "Aosta", 45.738, 7.368, 545), ("LSGS", "Sion", 46.219, 7.327, 482), ("LIMZ", "Cuneo Levaldigi", 44.547, 7.623, 380),
    ("LIMF", "Torino Caselle", 45.200, 7.650, 287), ("LSZA", "Lugano", 46.004, 8.910, 279), ("LIPB", "Bolzano", 46.460, 11.326, 241),
    ("LIME", "Bergamo", 45.669, 9.700, 237), ("LIMC", "Milano Malpensa", 45.630, 8.723, 211), ("LIPE", "Bologna", 44.535, 11.289, 42),
    ("LIPH", "Treviso", 45.648, 12.194, 23), ("LIPQ", "Trieste Ronchi", 45.828, 13.472, 12)]
#: A che distanza si cercano i luoghi che giudicano una stazione, in km: uno per gradino, il piu' popoloso li' intorno.
STEPS = (20, 38, 55, 70)
BANDS = (100, 200, 300, 400)


def distance(a, b):
    (x, y), (u, v) = project(*a), project(*b)
    return math.hypot(x - u, y - v) / 10


def places():
    """I luoghi dell'app intorno a ogni stazione, dai nomi della mappa (in italiano: oltre confine nessuno apre il radar)."""
    import geonamescache
    known = [(c["name"], c["latitude"], c["longitude"], c["population"])
             for c in geonamescache.GeonamesCache(min_city_population=5000).get_cities().values() if c["countrycode"] == "IT"]
    found = {}
    for icao, _, la, lo, _ in STATIONS:
        chosen = [("", la, lo, 0.0)]
        for step in STEPS:
            around = [(p, n, a, o, d) for n, a, o, p in known for d in [distance((la, lo), (a, o))] if abs(d - step) <= 7]
            if around:
                _, name, a, o, away = max(around)
                chosen.append((name, a, o, round(away, 1)))
        found[icao] = chosen
    return found


def kind(codes):
    """0 pioggia, 1 le due insieme, 2 neve; None senza precipitazione, o con quel che non e' ne' l'una ne' l'altra."""
    codes = (codes or "").upper()
    if "FZ" in codes:
        return None
    snow, rain = any(c in codes for c in ("SN", "SG")), any(c in codes for c in ("RA", "DZ"))
    return 1 if snow and rain else 2 if snow else 0 if rain else None


def reports(icao, start, end):
    stop = end + dt.timedelta(days=1)
    query = urllib.parse.urlencode([
        ("station", icao), ("data", "wxcodes"), ("data", "tmpf"), ("year1", start.year), ("month1", start.month), ("day1", start.day),
        ("year2", stop.year), ("month2", stop.month), ("day2", stop.day), ("tz", "Etc/UTC"), ("format", "onlycomma"), ("latlon", "no"),
        ("missing", "null"), ("report_type", 3), ("report_type", 4)])
    rows = csv.DictReader(io.StringIO(get(f"{METAR_API}?{query}").decode("utf-8")))
    return [[r["valid"], kind(r["wxcodes"])] for r in rows if kind(r["wxcodes"]) is not None]


def fetch(days):
    end = START + dt.timedelta(days=days - 1) if days else END
    data = {"fetched_at_utc": dt.datetime.now(dt.timezone.utc).isoformat(timespec="seconds"), "start": str(START), "end": str(end), "stations": []}
    around, missing = places(), []
    for icao, name, la, lo, height in STATIONS:
        station = {"id": icao, "name": name, "lat": la, "lon": lo, "height": height, "reports": reports(icao, START, end), "places": []}
        for place, a, o, away in around[icao]:
            query = urllib.parse.urlencode({
                "latitude": round(a, 4), "longitude": round(o, 4), "hourly": "snowfall_height,freezing_level_height,temperature_2m",
                "start_date": START, "end_date": end, "timezone": "GMT"})
            answer = json.loads(get(f"{FORECAST_API}?{query}"))
            hourly = answer["hourly"]
            if all(v is None for v in hourly["snowfall_height"]) and all(v is None for v in hourly["freezing_level_height"]):
                missing.append(f"{icao}/{place or name}")
            station["places"].append({
                "name": place or name, "lat": a, "lon": o, "away": away, "height": answer.get("elevation"),
                "line": hourly["snowfall_height"], "zero": hourly["freezing_level_height"], "temp": hourly["temperature_2m"]})
            time.sleep(0.2 if days else 2.0)
        data["stations"].append(station)
        counts = collections.Counter(k for _, k in station["reports"])
        print(f"{icao} {name}: {counts[0]} pioggia, {counts[1]} insieme, {counts[2]} neve; "
              f"{', '.join(p['name'] + ' ' + str(p['away']) for p in station['places'][1:])}", flush=True)
    print("senza quota neve: " + (", ".join(missing) or "nessuno"))
    if days:
        print("prova: niente salvato")
        return
    empty = [s["id"] for s in data["stations"] if not s["reports"] or len(s["places"]) < 2]
    if empty:
        raise SystemExit(f"NON salvato, stazioni a meta': {', '.join(empty)}")
    write(OUT, data)
    print(f"{os.path.relpath(OUT, ROOT)}: {os.path.getsize(OUT) / 1e6:.1f} MB")


def line_at(place, i):
    """`SnowLine.of`, la stessa regola dell'app."""
    if i >= len(place["line"]):
        return None
    if place["line"][i] is not None:
        return max(0.0, place["line"][i])
    return max(0.0, place["zero"][i] - 300) if place["zero"][i] is not None else None


def pairs(data):
    """Ogni rapporto con ogni luogo che lo giudica: la stazione, il luogo, il giorno, l'ora, che cosa cadeva, quanto la stazione sta sopra la quota."""
    first = dt.datetime.fromisoformat(data["start"])
    for s, station in enumerate(data["stations"]):
        for at, seen in station["reports"]:
            hours = (dt.datetime.fromisoformat(at) - first).total_seconds() / 3600
            for p, place in enumerate(station["places"]):
                line = line_at(place, round(hours))
                if line is not None:
                    yield s, p, at, round(hours), seen, station["height"] - line


def slice_of(station, place):
    high = "sotto 400 m" if station["height"] < 400 else "400-1500 m" if station["height"] < 1500 else "sopra 1500 m"
    return high, "sul posto" if place["away"] == 0 else "fino a 40 km" if place["away"] <= 45 else "fino a 75 km"


def score(rows, band):
    """Quante volte «neve» e «pioggia» sono giuste, in media fra le stazioni, e quanti rapporti hanno un verdetto."""
    said = collections.defaultdict(lambda: [0, 0])
    decided = 0
    for s, *_, seen, over in rows:
        if abs(over) <= band:
            continue
        decided += 1
        snow = over > band
        cell = said[(snow, s)]
        cell[0] += 1
        cell[1] += seen == 1 or (seen == 2) == snow
    def right(snow):
        shares = [good / all_ for (kind_, _), (all_, good) in said.items() if kind_ == snow and all_ >= 20]
        return sum(shares) / len(shares) if shares else None, len(shares)
    return right(True), right(False), decided / len(rows) if rows else 0


def percent(value):
    return "  -" if value is None else f"{100 * value:3.0f}%"


def highest_around(stations):
    """La quota piu' alta entro 75 km da ogni luogo, dalla mappa dell'app (un chilometro di media): per il titolo."""
    import numpy as np
    from PIL import Image
    with open(os.path.join(ASSETS, "radar_map_it.json"), encoding="utf-8") as f:
        frame = json.load(f)["frame"]
    metres = np.asarray(Image.open(os.path.join(ASSETS, "radar_height_it.webp")).convert("L")).astype(float) * frame["metres"]
    rows, columns = np.mgrid[0:metres.shape[0], 0:metres.shape[1]]
    out = {}
    for station in stations:
        for place in station["places"]:
            x, y = project(place["lat"], place["lon"])
            off = np.hypot(frame["west"] / 10 + columns + 0.5 - x / 10, frame["north"] / 10 - rows - 0.5 - y / 10)
            out[(place["lat"], place["lon"])] = float(metres[off <= 75].max()) if (off <= 75).any() else 0.0
    return out


def analyze():
    with gzip.open(OUT, "rt", encoding="utf-8") as f:
        data = json.load(f)
    stations = data["stations"]
    rows = list(pairs(data))
    learn, check = ([r for r in rows if (r[2] < str(SPLIT)) == first] for first in (True, False))
    for title, part in (("ottobre-dicembre, dove si sceglie", learn), ("gennaio-aprile, dove si verifica", check)):
        print(f"\n{title}: {len(part)} confronti")
        for band in BANDS:
            (snow, n), (rain, m), decided = score(part, band)
            print(f"  fascia ±{band} m: neve giusta {percent(snow)} ({n} stazioni), pioggia giusta {percent(rain)} ({m}), con un verdetto {percent(decided)}")
        for index in (0, 1):
            for name in sorted({slice_of(s, p)[index] for s in stations for p in s["places"]}):
                cut = [r for r in part if slice_of(stations[r[0]], stations[r[0]]["places"][r[1]])[index] == name]
                line = "; ".join(f"±{b} {percent(score(cut, b)[0][0])} {percent(score(cut, b)[1][0])}" for b in BANDS)
                print(f"    {name:14} ({len(cut):6}) neve, pioggia: {line}")
    # Il titolo: un'ora di un luogo, una volta sola, qualunque sia il numero delle stazioni che la vedono.
    peaks = highest_around(stations)
    hours = {}
    for s, p, _, hour, seen, _ in rows:
        place = stations[s]["places"][p]
        key = (place["lat"], place["lon"], hour)
        hours.setdefault(key, [place, set()])[1].add(seen)
    for title, snowing in (("ore con neve entro 75 km", True), ("ore di sola pioggia nelle stazioni", False)):
        cases = [(k, place) for k, (place, seen) in hours.items() if (2 in seen) == snowing]
        now = sum((place["temp"][k[2]] or 99) <= 3 for k, place in cases if k[2] < len(place["temp"]))
        new = sum((line_at(place, k[2]) or 0) <= peaks[(k[0], k[1])] for k, place in cases)
        print(f"\n{title}: {len(cases)}; «Pioggia o neve» oggi {percent(now / max(1, len(cases)))}, con la quota neve {percent(new / max(1, len(cases)))}")

    titles(stations, learn, check)


def titles(stations, learn, check):
    """Il titolo letto dove il radar vede pioggia, e non sulla cima piu' alta intorno: quella regola direbbe «o neve» quasi sempre. **Guardato dopo i
    primi numeri** (29 dic 2026), e percio' detto nei due periodi separati. In media fra le stazioni con almeno 20 rapporti di quel che cadeva."""
    def cold(row):
        temps = stations[row[0]]["places"][row[1]]["temp"]
        return row[3] < len(temps) and temps[row[3]] is not None and temps[row[3]] <= 3
    rules = [("oggi: 3 gradi nel luogo", cold)]
    for under in (0, 200, 300, 400):
        rules.append((f"terreno da {under} m sotto la quota neve", lambda row, under=under: row[5] >= -under))
        rules.append((f"  l'una o l'altra, {under} m", lambda row, under=under: row[5] >= -under or cold(row)))
    for title, part in (("ottobre-dicembre", learn), ("gennaio-aprile", check)):
        print(f"\nil titolo, {title}")
        for name, rule in rules:
            def share(seen, said):
                cells = collections.defaultdict(lambda: [0, 0])
                for row in part:
                    if row[4] == seen:
                        cells[row[0]][0] += 1
                        cells[row[0]][1] += rule(row) == said
                shares = [hit / all_ for all_, hit in cells.values() if all_ >= 20]
                return sum(shares) / len(shares)
            print(f"  {name:42} «Pioggia» sulla neve {percent(share(2, False))}, «o neve» sulla pioggia {percent(share(0, True))}")


def main():
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--days", type=int, help="solo i primi giorni, per prova, senza salvare")
    parser.add_argument("--analyze", action="store_true", help="i numeri dell'archivio gia' scaricato")
    args = parser.parse_args()
    if args.analyze:
        analyze()
    else:
        fetch(args.days)


if __name__ == "__main__":
    main()
