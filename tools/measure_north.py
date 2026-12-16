#!/usr/bin/env python3
"""I modelli a km al Nord: lo scarico (PLANNING, «Il Nord prima di tutto», 16 dic 2026, e il criterio
scritto lì prima dei dati).

Per tre reti di stazioni del Nord Italia e della Svizzera italiana scarica, per lo stesso periodo:

- **le osservazioni**: i METAR degli aeroporti (Iowa Environmental Mesonet), le stazioni
  automatiche di MeteoSwiss (SwissMetNet, Open Government Data) e quelle di ARPA Lombardia
  (dati.lombardia.it, CC0), Milano citta' compresa;
- **le previsioni** di `best_match`, ICON-D2, ICON-EU, ICON-CH1, ICON-CH2 e ICON-2I per giorno di
  anticipo: il giorno 1 dall'archivio delle previsioni (le prime ore di ogni corsa), il giorno N
  dalla Previous Runs API (`previous_day(N-1)`), come in 14.4 e 14.10;
- **la quota** del punto e di sedici punti intorno (Elevation API di Open-Meteo), da cui la fascia
  (pianura, rilievo, montagna) con la regola che l'app potrebbe calcolare per ogni luogo.

Tutto allineato sulle ore UTC del periodo, l'ora i e' l'istante i:00. Le osservazioni:

- `t`: la temperatura. METAR: il rapporto piu' vicino a i entro 30 minuti. ARPA: il valore a dieci
  minuti marcato i. MeteoSwiss: la media dell'ora che finisce a i (il file orario marca la fine
  dell'intervallo, verificato il 16 dic 2026 su Lugano contro i dieci minuti); l'analisi la
  confronta con la media del modello fra i-1 e i.
- `p`: la pioggia dell'ora che finisce a i, come la `precipitation` di Open-Meteo alla stessa ora:
  ARPA e MeteoSwiss in mm, i METAR come 1/0 (un fenomeno in caduta sulla stazione in [i-1, i), come
  `analyze_against_metar.wet_seen`), null senza rapporti.

Salva un file per periodo in tools/measurements/north-<inizio>-<fine>.json.gz e riprende da dove
si era fermato: una stazione gia' scaricata non si richiede. Solo libreria standard di Python 3.8+.

    python tools/measure_north.py                 # i tre periodi del criterio
    python tools/measure_north.py --period winter

Il peso (scritto nel criterio): ~1 900 chiamate pesate al piu', sul runner (workflow `Measure
north`, una corsa per periodo: e' una misura grande, «Come è fatto», «Le misure»); nessuna nell'app. Lo strumento serve solo a misurare: nessuna osservazione entra nell'app.
"""

import argparse
import csv
import datetime as dt
import gzip
import io
import json
import math
import os
import sys
import time
import urllib.error
import urllib.parse
import urllib.request

FORECAST_API = "https://historical-forecast-api.open-meteo.com/v1/forecast"
PREVIOUS_RUNS_API = "https://previous-runs-api.open-meteo.com/v1/forecast"
ELEVATION_API = "https://api.open-meteo.com/v1/elevation"
METAR_API = "https://mesonet.agron.iastate.edu/cgi-bin/request/asos.py"
SWISS = "https://data.geo.admin.ch/ch.meteoschweiz.ogd-smn"
ARPA = "https://www.dati.lombardia.it/resource/647i-nhxk.json"
ARPA_STATIONS = "https://www.dati.lombardia.it/resource/nf78-nj6b.json"

OUT_DIR = os.path.join(os.path.dirname(os.path.abspath(__file__)), "measurements")

# The criterion's periods, and the networks each one is downloaded for: ARPA Lombardia's API
# keeps about seven months (from 17 May 2026 on 16 Dec 2026), so its winter is not there, and its
# autumn stands in for Milan's second season.
PERIODS = {
    "winter": ("2025-12-01", "2026-01-31", ("metar", "swiss")),
    "summer": ("2026-06-01", "2026-08-31", ("metar", "swiss", "arpa")),
    "autumn": ("2026-09-01", "2026-11-29", ("arpa",)),
}

# ICAO, name, latitude, longitude: the plain's airports, two Alpine valleys, the Ligurian coast.
METARS = [
    ("LIML", "Milano Linate", 45.445, 9.277),
    ("LIMC", "Milano Malpensa", 45.630, 8.723),
    ("LIME", "Bergamo Orio al Serio", 45.669, 9.700),
    ("LIMF", "Torino Caselle", 45.200, 7.650),
    ("LIPX", "Verona Villafranca", 45.396, 10.888),
    ("LIPE", "Bologna", 44.535, 11.289),
    ("LIPZ", "Venezia Tessera", 45.505, 12.352),
    ("LIPB", "Bolzano", 46.460, 11.326),
    ("LIMW", "Aosta", 45.739, 7.368),
    ("LIMJ", "Genova", 44.413, 8.838),
]

# SwissMetNet: Insubria and the lakes, the valleys south and north of the Alps, the Engadine.
SWISS_STATIONS = ["LUG", "SBO", "MAG", "OTL", "GRO", "BIA", "COM", "CEV", "ROB", "VIO",
                  "SIO", "VIS", "SAM", "SIA"]

# ARPA Lombardia: id, name, temperature sensor, rain gauge. Milan's four urban stations first.
ARPA_LIST = [
    ("MI-BRERA", "Milano Brera", 5897, 19373),
    ("MI-JUVARA", "Milano Juvara", 5909, 5908),
    ("MI-LAMBRATE", "Milano Lambrate", 2001, 2006),
    ("MI-ZAVATTARI", "Milano Zavattari", 5920, 9341),
    ("COMO", "Como Villa Gallia", 9310, 9308),
    ("LECCO", "Lecco", 10377, 10376),
    ("VARESE", "Varese", 8229, 8228),
    ("LUINO", "Luino", 8164, 8163),
    ("SONDRIO", "Sondrio", 2096, 2103),
    ("MORBEGNO", "Morbegno", 19375, 19377),
    ("TIRANO", "Tirano", 19401, 19403),
    ("CHIAVENNA", "Villa di Chiavenna", 121, 122),
    ("BORMIO", "Bormio", 19388, 19390),
]
MILAN = {"MI-BRERA", "MI-JUVARA", "MI-LAMBRATE", "MI-ZAVATTARI"}

# The models and their lead days (criterion): best_match as served, the three km models outside it,
# and ICON-D2 and ICON-EU printed beside. Day 1 is the archive, day N `previous_day(N-1)`.
MODELS = {
    "best_match": 5,
    "icon_d2": 2,
    "icon_eu": 5,
    "meteoswiss_icon_ch1": 2,
    "meteoswiss_icon_ch2": 5,
    "italia_meteo_arpae_icon_2i": 3,
}
VARIABLES = {"t": "temperature_2m", "p": "precipitation"}

# The bands (criterion): sixteen points at 5 and 10 km in eight directions around the place.
RING_KM = (5.0, 10.0)
MOUNTAIN_M = 1000.0
RELIEF_M = 400.0


class NoData(Exception):
    """Open-Meteo's 400: the request is wrong for this point. Asking again does not help."""


def get(url, attempts=10):
    """A GET with patience: a 429 waits a whole minute (Open-Meteo's quota is per minute), a
    network error a growing pause; a 400 is final."""
    request = urllib.request.Request(url, headers={"User-Agent": "chiaro-measure/1"})
    for attempt in range(attempts):
        try:
            with urllib.request.urlopen(request, timeout=180) as response:
                return response.read()
        except (urllib.error.URLError, TimeoutError, ConnectionError) as error:
            if isinstance(error, urllib.error.HTTPError) and error.code == 400:
                raise NoData(error.read().decode("utf-8", "replace")[:300]) from None
            if attempt == attempts - 1:
                raise
            limited = isinstance(error, urllib.error.HTTPError) and error.code == 429
            wait = 60 if limited else min(2 ** (attempt + 1), 60)
            print(f"   riprovo tra {wait} s ({error})", file=sys.stderr)
            time.sleep(wait)


def hours_of(start, end):
    first = dt.datetime.fromisoformat(start)
    count = ((dt.date.fromisoformat(end) - dt.date.fromisoformat(start)).days + 1) * 24
    return first, count


def index_of(first, when):
    return int((when - first).total_seconds() // 3600)


# ---------------------------------------------------------------------------------------- quota

def ring(lat, lon):
    """The place and its sixteen neighbours, as (lat, lon)."""
    points = [(lat, lon)]
    for km in RING_KM:
        for k in range(8):
            angle = math.radians(45 * k)
            points.append((lat + km * math.cos(angle) / 111.32,
                           lon + km * math.sin(angle) / (111.32 * math.cos(math.radians(lat)))))
    return points


def elevations(points):
    out = []
    for i in range(0, len(points), 100):
        chunk = points[i:i + 100]
        query = urllib.parse.urlencode({
            "latitude": ",".join(f"{p[0]:.5f}" for p in chunk),
            "longitude": ",".join(f"{p[1]:.5f}" for p in chunk),
        })
        out.extend(json.loads(get(f"{ELEVATION_API}?{query}"))["elevation"])
    return out


def band(heights):
    centre, relief = heights[0], max(heights) - min(heights)
    if centre >= MOUNTAIN_M:
        name = "montagna"
    elif relief >= RELIEF_M:
        name = "rilievo"
    else:
        name = "pianura"
    return {"centre": centre, "relief": relief, "band": name}


# ------------------------------------------------------------------------------------ previsioni

def suffixed(hourly, model):
    """One model's answer named as a many-model answer names it (Open-Meteo suffixes `_<model>`
    only when more than one model answers)."""
    return {k if k == "time" or k.endswith("_" + model) else f"{k}_{model}": v
            for k, v in hourly.items()}


def ask(api, lat, lon, start, end, columns, models):
    """The hourly columns of [models]; a model the API refuses or that does not reach the point
    is simply missing. A refused many-model request is asked again one model at a time, so that
    one model the API does not have does not cost the others."""
    def one(ms):
        query = urllib.parse.urlencode({
            "latitude": lat, "longitude": lon, "hourly": ",".join(columns),
            "models": ",".join(ms), "start_date": start, "end_date": end, "timezone": "GMT",
        })
        hourly = json.loads(get(f"{api}?{query}")).get("hourly", {})
        return suffixed(hourly, ms[0]) if len(ms) == 1 else hourly
    try:
        return one(models)
    except NoData as error:
        print(f"   {', '.join(models)}: rifiutata ({error}); un modello alla volta",
              file=sys.stderr)
    out = {}
    for m in models:
        try:
            out.update(one([m]))
        except NoData as error:
            print(f"   {m}: nessun dato ({error})", file=sys.stderr)
    return out


def forecasts(lat, lon, start, end, count):
    """{"day1": {model: {"t": [...], "p": [...]}}, "day2": ..., ...}, nulls where a model is
    absent or beyond its horizon."""
    def series(hourly, column):
        values = hourly.get(column)
        if not values or all(v is None for v in values):
            return None
        if len(values) != count:
            raise ValueError(f"{column}: {len(values)} ore invece di {count}")
        return values

    out = {}
    hourly = ask(FORECAST_API, lat, lon, start, end, list(VARIABLES.values()), list(MODELS))
    out["day1"] = {m: {k: series(hourly, f"{v}_{m}") for k, v in VARIABLES.items()}
                   for m in MODELS}
    # One request per group of lead days with the same models: what a lead day beyond a model's
    # horizon would cost is not paid (criterion: 32 columns, not 48).
    groups = {}
    for day in range(2, max(MODELS.values()) + 1):
        models = tuple(m for m, last in MODELS.items() if last >= day)
        groups.setdefault(models, []).append(day)
    for models, days in groups.items():
        columns = [f"{v}_previous_day{d - 1}" for d in days for v in VARIABLES.values()]
        hourly = ask(PREVIOUS_RUNS_API, lat, lon, start, end, columns, list(models))
        for d in days:
            out[f"day{d}"] = {
                m: {k: series(hourly, f"{v}_previous_day{d - 1}_{m}") for k, v in VARIABLES.items()}
                for m in models}
    return out


# --------------------------------------------------------------------------------- osservazioni

PRECIP_TOKENS = ("DZ", "RA", "SN", "SG", "PL", "GR", "GS", "UP")  # as analyze_against_metar


def metar_obs(icao, start, end):
    first, count = hours_of(start, end)
    stop = dt.date.fromisoformat(end) + dt.timedelta(days=1)
    begin = first - dt.timedelta(hours=1)
    params = [("station", icao), ("data", "tmpf"), ("data", "wxcodes"),
              ("year1", begin.year), ("month1", begin.month), ("day1", begin.day),
              ("year2", stop.year), ("month2", stop.month), ("day2", stop.day),
              ("tz", "Etc/UTC"), ("format", "onlycomma"), ("latlon", "no"),
              ("missing", "null"), ("trace", "T"), ("direct", "no"),
              ("report_type", 3), ("report_type", 4)]
    text = get(f"{METAR_API}?{urllib.parse.urlencode(params)}").decode("utf-8")
    reports = []
    for r in csv.DictReader(io.StringIO(text)):
        when = dt.datetime.strptime(r["valid"], "%Y-%m-%d %H:%M")
        f = r.get("tmpf")
        temp = None if f in (None, "", "null", "M") else (float(f) - 32) * 5 / 9
        wx = r.get("wxcodes") or ""
        wx = "" if wx == "null" else wx
        tokens = [t for t in wx.split() if not t.startswith(("VC", "RE"))]
        reports.append((when, temp, any(p in t for t in tokens for p in PRECIP_TOKENS)))
    reports.sort()
    t, p = [None] * count, [None] * count
    for i in range(count):
        at = first + dt.timedelta(hours=i)
        best = None
        for when, temp, _ in reports:
            gap = abs((when - at).total_seconds())
            if temp is not None and gap <= 1800 and (best is None or gap < best[0]):
                best = (gap, temp)
        if best:
            t[i] = round(best[1], 2)
        inside = [wet for when, _, wet in reports if at - dt.timedelta(hours=1) <= when < at]
        if inside:
            p[i] = 1.0 if any(inside) else 0.0
    return {"t": t, "p": p}


def swiss_meta():
    text = get(f"{SWISS}/ogd-smn_meta_stations.csv").decode("latin-1")
    return {r["station_abbr"]: {"name": r["station_name"],
                                "lat": float(r["station_coordinates_wgs84_lat"]),
                                "lon": float(r["station_coordinates_wgs84_lon"]),
                                "height": float(r["station_height_masl"])}
            for r in csv.DictReader(io.StringIO(text), delimiter=";")}


def swiss_obs(abbr, start, end):
    first, count = hours_of(start, end)
    this_year = dt.date.today().year
    names = set()
    for year in range(int(start[:4]), int(end[:4]) + 1):
        if year >= this_year:
            names.add(f"ogd-smn_{abbr.lower()}_h_recent.csv")
        else:
            decade = year - year % 10
            names.add(f"ogd-smn_{abbr.lower()}_h_historical_{decade}-{decade + 9}.csv")
    t, p = [None] * count, [None] * count
    for name in sorted(names):
        text = get(f"{SWISS}/{abbr.lower()}/{name}").decode("latin-1")
        for row in csv.DictReader(io.StringIO(text), delimiter=";"):
            s = row["reference_timestamp"]
            when = dt.datetime(int(s[6:10]), int(s[3:5]), int(s[0:2]), int(s[11:13]), int(s[14:16]))
            i = index_of(first, when)
            if 0 <= i < count:
                tv, pv = (row.get("tre200h0") or "").strip(), (row.get("rre150h0") or "").strip()
                t[i] = float(tv) if tv else None
                p[i] = float(pv) if pv else None
    return {"t": t, "p": p}


def arpa_sensor(sensor, start, end):
    """[(UTC time, value)], valid values only. The data are in «ora solare», UTC+1 all year."""
    begin = dt.datetime.fromisoformat(start) + dt.timedelta(hours=1)
    stop = dt.datetime.fromisoformat(end) + dt.timedelta(days=1, hours=1)
    out, offset = [], 0
    while True:
        query = urllib.parse.urlencode({
            "idsensore": sensor,
            "$where": f"data between '{begin.isoformat()}' and '{stop.isoformat()}'",
            "$order": "data", "$limit": 50000, "$offset": offset,
        })
        rows = json.loads(get(f"{ARPA}?{query}"))
        for r in rows:
            value = float(r["valore"])
            if r.get("stato", "VA") != "VA" or value <= -999:
                continue
            out.append((dt.datetime.fromisoformat(r["data"][:19]) - dt.timedelta(hours=1), value))
        if len(rows) < 50000:
            return out
        offset += 50000


def arpa_obs(t_sensor, p_sensor, start, end):
    first, count = hours_of(start, end)
    t, p = [None] * count, [None] * count
    for when, value in arpa_sensor(t_sensor, start, end):
        if when.minute == 0:
            i = index_of(first, when)
            if 0 <= i < count:
                t[i] = value
    sums, n = [0.0] * count, [0] * count
    for when, value in arpa_sensor(p_sensor, start, end):
        # A ten-minute amount marked at its end: the stamps after i-1:00 up to i:00 are hour i.
        i = index_of(first, when - dt.timedelta(minutes=1)) + 1
        if 0 <= i < count:
            sums[i] += value
            n[i] += 1
    for i in range(count):
        if n[i] == 6:
            p[i] = round(sums[i], 2)
    return {"t": t, "p": p}


def arpa_meta():
    query = urllib.parse.urlencode({"$limit": 5000})
    rows = json.loads(get(f"{ARPA_STATIONS}?{query}"))
    return {int(r["idsensore"]): r for r in rows}


# ----------------------------------------------------------------------------------------- main

def write(path, data):
    tmp = path + ".tmp"
    with gzip.open(tmp, "wt", encoding="utf-8") as f:
        json.dump(data, f, ensure_ascii=False, separators=(",", ":"))
    os.replace(tmp, path)


def stations_for(networks):
    out = []
    if "metar" in networks:
        out += [{"id": icao, "network": "metar", "name": name, "lat": lat, "lon": lon}
                for icao, name, lat, lon in METARS]
    if "swiss" in networks:
        meta = swiss_meta()
        out += [{"id": abbr, "network": "swiss", **meta[abbr]} for abbr in SWISS_STATIONS]
    if "arpa" in networks:
        meta = arpa_meta()
        for sid, name, ts, ps in ARPA_LIST:
            m = meta[ts]
            out.append({"id": sid, "network": "arpa", "name": name, "lat": float(m["lat"]),
                        "lon": float(m["lng"]), "height": float(m["quota"]),
                        "sensors": [ts, ps], "milan": sid in MILAN})
    return out


def measure(name):
    start, end, networks = PERIODS[name]
    path = os.path.join(OUT_DIR, f"north-{start}-{end}.json.gz")
    if os.path.exists(path):
        with gzip.open(path, "rt", encoding="utf-8") as f:
            data = json.load(f)
    else:
        data = {"period": {"name": name, "start": start, "end": end},
                "hours": "UTC, hour i is the instant i:00 from the first day's 00:00",
                "models": MODELS,
                "sources": {
                    "forecast": "Open-Meteo historical-forecast-api (day 1), previous-runs-api",
                    "metar": "Iowa Environmental Mesonet",
                    "swiss": "MeteoSwiss SwissMetNet, Open Government Data (source: MeteoSwiss)",
                    "arpa": "ARPA Lombardia, dati.lombardia.it, CC0",
                    "elevation": "Open-Meteo elevation API (Copernicus DEM 90 m)",
                },
                "stations": {}}
    _, count = hours_of(start, end)
    todo = [s for s in stations_for(networks) if s["id"] not in data["stations"]]
    if todo:
        heights = elevations([p for s in todo for p in ring(s["lat"], s["lon"])])
    failed = 0
    for k, st in enumerate(todo):
        print(f"{name}: {st['id']} {st['name']}", file=sys.stderr)
        try:
            if st["network"] == "metar":
                obs = metar_obs(st["id"], start, end)
            elif st["network"] == "swiss":
                obs = swiss_obs(st["id"], start, end)
            else:
                obs = arpa_obs(*st["sensors"], start, end)
            fc = forecasts(st["lat"], st["lon"], start, end, count)
        except Exception as error:  # one station that fails costs that station, not the run
            print(f"   {st['id']}: non riuscita ({error})", file=sys.stderr)
            failed += 1
            continue
        st["terrain"] = band(heights[k * 17:(k + 1) * 17])
        data["stations"][st["id"]] = {**st, "obs": obs, "fc": fc}
        write(path, data)
        print(f"   {st['terrain']['band']} (rilievo {st['terrain']['relief']:.0f} m), "
              f"T {sum(v is not None for v in obs['t'])} ore, "
              f"modelli al giorno 1: {[m for m, v in fc['day1'].items() if v['t']]}",
              file=sys.stderr)
    return failed


def main():
    parser = argparse.ArgumentParser(description=__doc__.split("\n")[0])
    parser.add_argument("--period", choices=list(PERIODS), action="append")
    args = parser.parse_args()
    os.makedirs(OUT_DIR, exist_ok=True)
    failed = sum(measure(p) for p in (args.period or list(PERIODS)))
    sys.exit(1 if failed else 0)


if __name__ == "__main__":
    main()
