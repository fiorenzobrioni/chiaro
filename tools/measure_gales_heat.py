#!/usr/bin/env python3
"""Le raffiche e il caldo di «Maltempo» contro quel che si e' visto (PLANNING, «Le raffiche e il
caldo: la misura», 27 dic 2026).

**Le raffiche**: la raffica oraria di `best_match`, l'archivio delle prime ore di ogni corsa e quel
che si diceva un giorno prima, contro due verita'. Il METAR, che riporta la raffica dei dieci
minuti prima e solo se supera di dieci nodi il vento medio: vede un terzo di ogni ora, quindi e'
un minimo. MeteoSwiss (Open Government Data; fonte: MeteoSwiss), il massimo vero di ogni ora. A
Zurigo e a Ginevra ci sono tutti e due nello stesso aeroporto, e dicono quanto il primo toglie.

**Il caldo**: la percepita, la temperatura e quel che la fa, ora per ora, nelle 27 citta' dei
bollettini delle ondate di calore, tre estati (25 mag - 20 set). Il livello del bollettino, la
verita', non e' qui.

Peso (una chiamata ogni due settimane, fino a dieci variabili): 30 l'archivio e 30 il giorno prima
per ognuna delle 55 stazioni del vento, 25 per ognuna delle 27 citta': ~4 000 in tutto, sotto i
5 000 all'ora e i 10 000 al giorno di un indirizzo. Un file che c'e' si completa, non si riscarica.

    python tools/measure_gales_heat.py [--only gales|heat] [--stations LIMJ,KLO]
"""

import argparse
import csv
import datetime as dt
import gzip
import io
import json
import os
import sys
import time
import urllib.parse

from measure_against_metar import FORECAST_API, METAR_API, PREVIOUS_RUNS_API, STATIONS, get, write

SWISS = "https://data.geo.admin.ch/ch.meteoschweiz.ogd-smn"
HERE = os.path.join(os.path.dirname(os.path.abspath(__file__)), "measurements")
# The months a rule is chosen on, and the ones it is checked on.
GALE_PERIODS = [("2025-10-01", "2026-04-30"), ("2026-06-01", "2026-12-24")]
SUMMERS = [(f"{year}-05-25", f"{year}-09-20") for year in (2024, 2025, 2026)]

# Beside the 26 airports of the other measures, the ones where the wind is the news.
WINDY = [
    ("LIPQ", "Trieste Ronchi", 45.828, 13.472), ("LIMJ", "Genova", 44.413, 8.838),
    ("LIRP", "Pisa", 43.684, 10.393), ("LIRQ", "Firenze", 43.810, 11.205),
    ("LIPY", "Ancona", 43.616, 13.362), ("LIBP", "Pescara", 42.432, 14.181),
    ("LIBR", "Brindisi", 40.658, 17.947), ("LICR", "Reggio Calabria", 38.071, 15.652),
    ("LICT", "Trapani", 37.911, 12.488), ("LIEO", "Olbia", 40.899, 9.518),
    ("LIEA", "Alghero", 40.632, 8.291), ("LFML", "Marsiglia", 43.436, 5.215),
    ("EIDW", "Dublino", 53.421, -6.270), ("EGPH", "Edimburgo", 55.950, -3.372),
    ("LSGG", "Ginevra", 46.238, 6.109),
]
# MeteoSwiss, all under the 1 600 m of the app's line: the plateau, the foehn's valleys, Insubria.
SWISS_STATIONS = ["KLO", "GVE", "BAS", "BER", "SMA", "PAY", "STG", "LUZ", "ALT", "SIO", "CHU", "VAD", "LUG", "OTL"]

CITIES = [
    ("Ancona", 43.617, 13.517), ("Bari", 41.125, 16.867), ("Bologna", 44.494, 11.343),
    ("Bolzano", 46.498, 11.355), ("Brescia", 45.539, 10.220), ("Cagliari", 39.224, 9.122),
    ("Campobasso", 41.561, 14.668), ("Catania", 37.502, 15.087), ("Civitavecchia", 42.092, 11.795),
    ("Firenze", 43.770, 11.256), ("Frosinone", 41.640, 13.342), ("Genova", 44.407, 8.934),
    ("Latina", 41.468, 12.904), ("Messina", 38.194, 15.554), ("Milano", 45.464, 9.190),
    ("Napoli", 40.852, 14.268), ("Palermo", 38.116, 13.361), ("Perugia", 43.111, 12.389),
    ("Pescara", 42.464, 14.214), ("Reggio Calabria", 38.111, 15.647), ("Rieti", 42.404, 12.857),
    ("Roma", 41.893, 12.483), ("Torino", 45.070, 7.687), ("Trieste", 45.650, 13.777),
    ("Venezia", 45.438, 12.335), ("Verona", 45.438, 10.992), ("Viterbo", 42.417, 12.105),
]
HEAT = {"t": "temperature_2m", "feels": "apparent_temperature", "td": "dew_point_2m",
        "wind": "wind_speed_10m", "sun": "shortwave_radiation"}


def hourly(api, lat, lon, start, end, variables):
    query = urllib.parse.urlencode({"latitude": lat, "longitude": lon, "hourly": ",".join(variables),
                                    "start_date": start, "end_date": end, "timezone": "GMT"})
    answer = json.loads(get(f"{api}?{query}"))
    time.sleep(2.0)
    return answer


def grid(start, end):
    first = dt.datetime.fromisoformat(start)
    return first, ((dt.date.fromisoformat(end) - first.date()).days + 1) * 24


def metar_wind(icao, start, end):
    """Per hour of the period, in km/h: the strongest gust reported, the strongest mean wind, and how
    many reports there were."""
    first, count = grid(start, end)
    stop = dt.date.fromisoformat(end) + dt.timedelta(days=1)
    params = [("station", icao), ("data", "sknt"), ("data", "gust"),
              ("year1", first.year), ("month1", first.month), ("day1", first.day),
              ("year2", stop.year), ("month2", stop.month), ("day2", stop.day),
              ("tz", "Etc/UTC"), ("format", "onlycomma"), ("latlon", "no"), ("missing", "null"),
              ("trace", "T"), ("direct", "no"), ("report_type", 3), ("report_type", 4)]
    out = {"gust": [None] * count, "wind": [None] * count, "reports": [0] * count}
    for row in csv.DictReader(io.StringIO(get(f"{METAR_API}?{urllib.parse.urlencode(params)}").decode("utf-8"))):
        i = int((dt.datetime.strptime(row["valid"], "%Y-%m-%d %H:%M") - first).total_seconds() // 3600)
        if not 0 <= i < count:
            continue
        out["reports"][i] += 1
        for key, column in (("gust", "gust"), ("wind", "sknt")):
            if row[column] not in ("", "null", "M"):
                kph = round(float(row[column]) * 1.852, 1)
                out[key][i] = kph if out[key][i] is None else max(out[key][i], kph)
    time.sleep(1.0)
    return out


def swiss_wind(abbr, periods):
    """Per period, the hour's true maximum in km/h: the three-second gust, and the one-second one."""
    grids = [(*grid(a, b), ) for a, b in periods]
    out = [{"gust": [None] * count, "gust_1s": [None] * count} for _, count in grids]
    decade = f"{periods[0][0][:3]}0-{periods[0][0][:3]}9"
    for name in (f"historical_{decade}", "recent"):
        text = get(f"{SWISS}/{abbr.lower()}/ogd-smn_{abbr.lower()}_h_{name}.csv").decode("latin-1")
        for row in csv.DictReader(io.StringIO(text), delimiter=";"):
            stamp = row["reference_timestamp"]
            if int(stamp[6:10]) < int(periods[0][0][:4]):
                continue
            when = dt.datetime.strptime(stamp, "%d.%m.%Y %H:%M")
            for (first, count), series in zip(grids, out):
                i = int((when - first).total_seconds() // 3600)
                if 0 <= i < count:
                    for key, column in (("gust", "fu3010h3"), ("gust_1s", "fu3010h1")):
                        value = (row.get(column) or "").strip()
                        series[key][i] = float(value) if value else series[key][i]
    return out


def swiss_places():
    text = get(f"{SWISS}/ogd-smn_meta_stations.csv").decode("latin-1")
    return {r["station_abbr"]: (r["station_name"], float(r["station_coordinates_wgs84_lat"]),
                                float(r["station_coordinates_wgs84_lon"])) for r in csv.DictReader(io.StringIO(text), delimiter=";")}


def load(path):
    if os.path.exists(path):
        with gzip.open(path, "rt", encoding="utf-8") as f:
            return json.load(f)
    return {"fetched_at_utc": dt.datetime.now(dt.timezone.utc).isoformat(timespec="seconds"), "stations": []}


def gales(only):
    path = os.path.join(HERE, "gales.json.gz")
    data = load(path)
    data["periods"] = GALE_PERIODS
    names = swiss_places()
    places = [(i, n, la, lo, "metar") for i, n, la, lo in STATIONS + WINDY]
    places += [(a, *names[a], "meteoswiss") for a in SWISS_STATIONS]
    done, failed = {s["id"] for s in data["stations"]}, []
    for ident, name, lat, lon, source in places:
        if ident in done or (only and ident not in only):
            continue
        try:
            seen = swiss_wind(ident, GALE_PERIODS) if source == "meteoswiss" else [metar_wind(ident, *p) for p in GALE_PERIODS]
            periods = []
            for (start, end), observed in zip(GALE_PERIODS, seen):
                now = hourly(FORECAST_API, lat, lon, start, end, ["wind_gusts_10m", "weather_code"])
                before = hourly(PREVIOUS_RUNS_API, lat, lon, start, end, ["wind_gusts_10m_previous_day1"])
                periods.append({"start": start, "end": end, "seen": observed, "elevation": now.get("elevation"),
                                "gust": now["hourly"]["wind_gusts_10m"], "code": now["hourly"]["weather_code"],
                                "gust_day_before": before["hourly"]["wind_gusts_10m_previous_day1"]})
        except Exception as error:  # one station lost does not stop the others; run it again
            print(f"   {ident} ERRORE: {error}", flush=True)
            failed.append(ident)
            continue
        data["stations"].append({"id": ident, "name": name, "lat": lat, "lon": lon, "source": source, "periods": periods})
        print(f"   {ident} {name} ok", flush=True)
        write(path, data)
    return failed


def heat(only):
    path = os.path.join(HERE, "heat-cities.json.gz")
    data = load(path)
    data["summers"] = SUMMERS
    done, failed = {s["id"] for s in data["stations"]}, []
    for name, lat, lon in CITIES:
        if name in done or (only and name not in only):
            continue
        try:
            summers = []
            for start, end in SUMMERS:
                h = hourly(FORECAST_API, lat, lon, start, end, HEAT.values())["hourly"]
                summers.append({"start": start, "end": end, **{key: h[v] for key, v in HEAT.items()}})
        except Exception as error:
            print(f"   {name} ERRORE: {error}", flush=True)
            failed.append(name)
            continue
        data["stations"].append({"id": name, "lat": lat, "lon": lon, "summers": summers})
        print(f"   {name} ok", flush=True)
        write(path, data)
    return failed


def main():
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--only", choices=("gales", "heat"))
    parser.add_argument("--stations")
    args = parser.parse_args()
    only = set(args.stations.split(",")) if args.stations else None
    failed = (gales(only) if args.only != "heat" else []) + (heat(only) if args.only != "gales" else [])
    print(f"Fatto, mancano {failed}")
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main())
