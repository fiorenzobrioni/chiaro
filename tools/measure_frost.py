#!/usr/bin/env python3
"""Misura della brina del mattino contro il suolo osservato (PLANNING, Fase 19, step 19.1).

La domanda e' quella di chi la mattina trova il vetro dell'auto bianco: l'app oggi la risponde
solo con l'aria a 2 m a 0 °C o meno (la frase «Gelo verso le…», la riga della minima «Gelo:
ghiaccio sui vetri al mattino», l'idea «Ghiaccio domattina»). Il vetro pero' sotto un cielo
sereno e senza vento si raffredda sotto l'aria, e gela anche con l'aria a +2 o +3 °C. Per
sapere quale regola lo dice meglio, lo strumento scarica per lo stesso periodo passato:

- **le osservazioni** delle stazioni automatiche di MeteoSwiss (Open Government Data, gratuite,
  senza chiave; fonte: MeteoSwiss), ora per ora: la minima dell'aria a 5 cm sull'erba
  (`tre005hn`), che e' il suolo osservato, la minima a 2 m (`tre200hn`) e il punto di rugiada a
  2 m (`tde200h0`). I METAR non dicono la brina ne' il suolo; i dati giornalieri del DWD si'
  (`TGK`), ma su un giorno da mezzanotte a mezzanotte, che taglia la notte in due: restano una
  verifica incrociata se questa misura non basta;
- **le previsioni** che `best_match` aveva fatto per quelle ore, come l'app le chiede (nessuna
  quota passata, nessun modello scelto): dall'archivio di Open-Meteo (`historical-forecast-api`,
  le prime ore di ogni corsa cucite insieme, il giorno 1) la temperatura e la rugiada a 2 m, la
  copertura, il vento a 10 m e la temperatura della superficie del modello
  (`soil_temperature_0cm`, che l'app oggi non chiede); dalle corse precedenti
  (`previous-runs-api`, `previous_day1`) le prime quattro, quel che si diceva un giorno prima.
  La superficie non c'e' nelle corse precedenti (null a Stabio, 1 dic 2026);
- **la copertura dei due testimoni globali** (IFS e UKMO) per le stesse ore, l'archivio e un
  giorno prima: dal 22 nov 2026 la copertura di un'ora nell'app e' la media dei tre modelli
  (STATES, regola 6), e la regola della brina legge quella (step 19.2).

Le stazioni sono quattro fette: l'Insubria (il bordo della pianura padana, il terreno dell'app:
Stabio e' a 10 km da Varese), l'altopiano (la pianura d'Europa a nord delle Alpi), le valli
interne sotto i 700 m e la montagna sopra i 1 000 m. I periodi sono due: l'inverno 2025-26 da
ottobre ad aprile, su cui una regola si sceglie, e l'autunno 2026, su cui si controlla.

Salva tutto **grezzo** in un solo file JSON compresso, ora per ora e allineato: l'analisi
(`tools/analyze_frost.py`) si fa dopo e si rifa' con soglie diverse senza riscaricare niente.
Lo strumento serve solo a misurare: nessuna osservazione entra nell'app.

Peso in chiamate (CLAUDE.md, «Free and without a key is a constraint»): una richiesta pesa una
chiamata ogni dieci variabili e una ogni due settimane. Per stazione, l'inverno (30,3 settimane)
pesa 15,1 chiamate nell'archivio (5 variabili) e 15,1 nelle corse precedenti (4), l'autunno
(8,7 settimane) 4,4 e 4,4: 39 chiamate a stazione, circa 1 050 per le 27 stazioni. I due
testimoni, un modello e una variabile a richiesta, altrettante: in tutto circa 2 100.

**Un file che c'e' gia' si completa**, non si riscarica: un archivio di previsioni non cambia,
e lo strumento aggiunge solo quel che una sua versione piu' nuova chiede e il file non ha (il
1 dic 2026 la copertura dei testimoni, dopo il 19.1). `--fresh` riscarica tutto.

Solo libreria standard di Python 3.8+.

    python tools/measure_frost.py                       # completa il file, o lo scarica tutto
    python tools/measure_frost.py --stations SBO,MAG --out /tmp/frost.json.gz
    python tools/measure_frost.py --stations SBO --observations-only --out /tmp/obs.json.gz

Il workflow `Measure frost` lo fa girare su un runner di GitHub, che ha un indirizzo suo:
Open-Meteo conta le chiamate per indirizzo, e quello di un container condiviso le finisce
presto (il 1 dic 2026 rispondeva «Daily API request limit exceeded»).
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
import urllib.error
import urllib.parse
import urllib.request

FORECAST_API = "https://historical-forecast-api.open-meteo.com/v1/forecast"
PREVIOUS_RUNS_API = "https://previous-runs-api.open-meteo.com/v1/forecast"
SWISS = "https://data.geo.admin.ch/ch.meteoschweiz.ogd-smn"

# The winter the rule is chosen on, and the autumn it is checked on. MeteoSwiss keeps the
# current year in `_h_recent.csv` and the decade up to last year in `_h_historical_*.csv`.
PERIODS = [("2025-10-01", "2026-04-30"), ("2026-10-01", "2026-11-30")]

# Station, slice. Every one measures `tre005hn` and has since before 2014 (the inventory
# `ogd-smn_meta_datainventory.csv`, read on 1 Dec 2026).
STATIONS = [
    # Insubria: the edge of the Po plain, under 400 m.
    ("SBO", "insubria"), ("MAG", "insubria"), ("LUG", "insubria"), ("OTL", "insubria"),
    ("GRO", "insubria"),
    # The plateau: lowland Europe north of the Alps, 300 to 600 m.
    ("KLO", "plateau"), ("SMA", "plateau"), ("BER", "plateau"), ("PAY", "plateau"),
    ("GVE", "plateau"), ("BAS", "plateau"), ("LUZ", "plateau"), ("WYN", "plateau"),
    ("REH", "plateau"), ("TAE", "plateau"), ("GUT", "plateau"), ("CGI", "plateau"),
    # Inner valleys under 700 m: cold pools, calm nights.
    ("SIO", "valleys"), ("VIS", "valleys"), ("CHU", "valleys"), ("VAD", "valleys"),
    ("ALT", "valleys"), ("AIG", "valleys"),
    # Mountains over 1 000 m, where most winter nights freeze.
    ("DAV", "mountains"), ("SAM", "mountains"), ("SCU", "mountains"), ("ENG", "mountains"),
]

# Observed: the ground (air at 5 cm over grass, the hour's minimum), the air at 2 m (the
# hour's minimum) and the dew point at 2 m (the hour's mean).
OBSERVED = {"t5_min": "tre005hn", "t2_min": "tre200hn", "td": "tde200h0"}

# Forecast, the archive (day 1) and one day earlier (previous_day1). The keys are the file's.
DAY0 = {"t2": "temperature_2m", "td": "dew_point_2m", "cc": "cloud_cover",
        "wind": "wind_speed_10m", "soil0": "soil_temperature_0cm"}
DAY1 = {"t2": "temperature_2m", "td": "dew_point_2m", "cc": "cloud_cover",
        "wind": "wind_speed_10m"}

# The global witnesses whose cloud the app averages with `best_match`'s since 22 Nov 2026
# (`Witnesses.MEAN_MODELS`, STATES rule 6): an hour's cover on screen, and so the cover the
# frost rule reads, is the mean of the three (19.2, 1 Dec 2026). The total cover only: the rule
# reads no layer. Weight: two models of one variable, the same 39 calls a station again.
WITNESSES = ["ecmwf_ifs", "ukmo_global_deterministic_10km"]


class NoData(Exception):
    """Open-Meteo's 400: the request is wrong for this point. Asking again does not help."""


def get(url, attempts=10):
    """A GET with patience: Open-Meteo answers 429 when a minute's quota of weighted calls is
    spent, so a 429 waits a whole minute; a network error, a growing pause. A 400 is final."""
    request = urllib.request.Request(url, headers={"User-Agent": "chiaro-measure/1"})
    for attempt in range(attempts):
        try:
            with urllib.request.urlopen(request, timeout=120) as response:
                return response.read()
        except (urllib.error.URLError, TimeoutError, ConnectionError) as error:
            if isinstance(error, urllib.error.HTTPError) and error.code == 400:
                raise NoData(error.read().decode("utf-8", "replace")[:200]) from None
            if attempt == attempts - 1:
                raise
            limited = isinstance(error, urllib.error.HTTPError) and error.code == 429
            wait = 60 if limited else min(2 ** (attempt + 1), 60)
            print(f"   riprovo tra {wait} s ({error})", file=sys.stderr)
            time.sleep(wait)


def hours_of(start, end):
    """The period's hours, UTC, from the first day's 00:00 to the last day's 23:00."""
    first = dt.datetime.fromisoformat(start)
    count = ((dt.date.fromisoformat(end) - dt.date.fromisoformat(start)).days + 1) * 24
    return first, count


def swiss_stations():
    """abbr -> name, latitude, longitude, height, from MeteoSwiss's own station list."""
    text = get(f"{SWISS}/ogd-smn_meta_stations.csv").decode("latin-1")
    out = {}
    for row in csv.DictReader(io.StringIO(text), delimiter=";"):
        out[row["station_abbr"]] = {
            "name": row["station_name"],
            "lat": float(row["station_coordinates_wgs84_lat"]),
            "lon": float(row["station_coordinates_wgs84_lon"]),
            "height": float(row["station_height_masl"]),
        }
    return out


def swiss_files(abbr, periods):
    """The hourly files that cover [periods]: a past year's decade file, and this year's."""
    this_year = dt.date.today().year
    names = set()
    for start, end in periods:
        for year in range(int(start[:4]), int(end[:4]) + 1):
            if year >= this_year:
                names.add(f"ogd-smn_{abbr.lower()}_h_recent.csv")
            else:
                decade = year - year % 10
                names.add(f"ogd-smn_{abbr.lower()}_h_historical_{decade}-{decade + 9}.csv")
    return sorted(names)


def observations(abbr, periods):
    """[period index] -> {key: [value or None per hour]}, from MeteoSwiss's hourly files."""
    grids = []
    for start, end in periods:
        first, count = hours_of(start, end)
        grids.append((first, count, {key: [None] * count for key in OBSERVED}))
    for name in swiss_files(abbr, periods):
        text = get(f"{SWISS}/{abbr.lower()}/{name}").decode("latin-1")
        for row in csv.DictReader(io.StringIO(text), delimiter=";"):
            # «dd.mm.yyyy HH:MM», UTC. Whether it names the start or the end of its hour moves
            # a value by one hour in a night of sixteen; the analysis does not depend on it.
            stamp = row["reference_timestamp"]
            when = dt.datetime(int(stamp[6:10]), int(stamp[3:5]), int(stamp[0:2]),
                               int(stamp[11:13]), int(stamp[14:16]))
            for first, count, grid in grids:
                index = int((when - first).total_seconds() // 3600)
                if 0 <= index < count:
                    for key, column in OBSERVED.items():
                        value = (row.get(column) or "").strip()
                        grid[key][index] = float(value) if value else None
    return [grid for _, _, grid in grids]


def archive(lat, lon, start, end):
    """`best_match` as the archive kept it: the first hours of every run, the app's day 1."""
    query = urllib.parse.urlencode({
        "latitude": lat, "longitude": lon, "hourly": ",".join(DAY0.values()),
        "start_date": start, "end_date": end, "timezone": "GMT",
    })
    hourly = json.loads(get(f"{FORECAST_API}?{query}"))["hourly"]
    return {key: hourly.get(variable) for key, variable in DAY0.items()}


def day_before(lat, lon, start, end):
    """What `best_match` said for the same hours one day earlier."""
    query = urllib.parse.urlencode({
        "latitude": lat, "longitude": lon,
        "hourly": ",".join(f"{v}_previous_day1" for v in DAY1.values()),
        "start_date": start, "end_date": end, "timezone": "GMT",
    })
    hourly = json.loads(get(f"{PREVIOUS_RUNS_API}?{query}"))["hourly"]
    return {key: hourly.get(f"{variable}_previous_day1") for key, variable in DAY1.items()}


def witness_cloud(lat, lon, start, end, lead):
    """The witnesses' total cover for the period: the archive (`day0`) or one day earlier
    (`day1`), model -> series. A model that does not cover the point or the dates is absent
    or all null, and the mean is then made of the models there are, as the app makes it."""
    out = {}
    for model in WITNESSES:
        variable = "cloud_cover" if lead == "day0" else "cloud_cover_previous_day1"
        query = urllib.parse.urlencode({
            "latitude": lat, "longitude": lon, "hourly": variable, "models": model,
            "start_date": start, "end_date": end, "timezone": "GMT",
        })
        api = FORECAST_API if lead == "day0" else PREVIOUS_RUNS_API
        try:
            hourly = json.loads(get(f"{api}?{query}"))["hourly"]
        except NoData as error:
            print(f"   {model} {lead}: nessuna copertura ({error})", file=sys.stderr)
            continue
        # One model asked: the column comes bare, or suffixed on some days of the API.
        out[model] = hourly.get(variable, hourly.get(f"{variable}_{model}"))
    return out


def filled(series, count):
    """A series of [count] hours, or None when the provider sent nothing or all nulls."""
    if not series or all(value is None for value in series):
        return None
    if len(series) != count:
        raise ValueError(f"{len(series)} ore invece di {count}")
    return series


def main():
    parser = argparse.ArgumentParser(description=__doc__.split("\n")[0])
    parser.add_argument("--stations", help="abbreviazioni separate da virgole (tutte se manca)")
    parser.add_argument("--observations-only", action="store_true",
                        help="solo MeteoSwiss, senza chiedere niente a Open-Meteo")
    parser.add_argument("--out", help="il file da scrivere (tools/measurements/... se manca)")
    parser.add_argument("--fresh", action="store_true",
                        help="riscarica tutto anche se il file c'e' gia' (di norma lo completa)")
    args = parser.parse_args()

    wanted = set(args.stations.upper().split(",")) if args.stations else None
    chosen = [(abbr, part) for abbr, part in STATIONS if not wanted or abbr in wanted]
    out_path = args.out or os.path.join(
        os.path.dirname(os.path.abspath(__file__)), "measurements",
        f"frost-{PERIODS[0][0]}-{PERIODS[-1][1]}.json.gz")

    # A file that is already there is completed, not downloaded again: an archived forecast
    # does not change, and the whole file is a thousand calls (the witnesses' cloud, 19.2).
    if os.path.exists(out_path) and not args.fresh:
        complete(out_path, wanted)
        return

    meta = swiss_stations()

    stations = []
    for abbr, part in chosen:
        info = meta[abbr]
        print(f"{abbr} {info['name']} ({part}, {info['height']:.0f} m)", file=sys.stderr)
        observed = observations(abbr, PERIODS)
        # Said, not swallowed (the review of 2 dic 2026): a period short of its observations, a
        # decade file not yet rolled over in January among the causes, drops nights silently.
        for (start, end), obs in zip(PERIODS, observed):
            seen = sum(value is not None for value in obs["t5_min"]) / len(obs["t5_min"])
            if seen < 0.95:
                print(f"   {start}..{end}: il suolo osservato copre il {seen:.0%} delle ore", file=sys.stderr)
        periods = []
        for (start, end), obs in zip(PERIODS, observed):
            _, count = hours_of(start, end)
            entry = {"start": start, "end": end, "hours": count, "obs": obs}
            if not args.observations_only:
                try:
                    day0 = archive(info["lat"], info["lon"], start, end)
                    day1 = day_before(info["lat"], info["lon"], start, end)
                except NoData as error:
                    print(f"   nessuna previsione: {error}", file=sys.stderr)
                    day0, day1 = {}, {}
                entry["day0"] = {key: filled(value, count) for key, value in day0.items()}
                entry["day1"] = {key: filled(value, count) for key, value in day1.items()}
                for lead in ("day0", "day1"):
                    entry[lead]["witness_cc"] = {
                        model: filled(series, count) for model, series in
                        witness_cloud(info["lat"], info["lon"], start, end, lead).items()}
            periods.append(entry)
        stations.append({"abbr": abbr, "slice": part, **info, "periods": periods})

    document = {
        "made": dt.datetime.now(dt.timezone.utc).isoformat(timespec="seconds"),
        "observations": "MeteoSwiss SwissMetNet, Open Government Data, hourly, UTC",
        "forecast": "Open-Meteo best_match: historical-forecast-api (day0), "
                    "previous-runs-api previous_day1 (day1), timezone GMT, no elevation",
        "observed": OBSERVED, "day0": DAY0, "day1": DAY1,
        "periods": PERIODS, "stations": stations,
    }
    os.makedirs(os.path.dirname(out_path), exist_ok=True)
    with gzip.open(out_path, "wt", encoding="utf-8") as handle:
        json.dump(document, handle, separators=(",", ":"))
    print(f"scritto {out_path}", file=sys.stderr)


def complete(path, wanted):
    """Adds to the file at [path] what a newer version of this tool downloads and the file
    lacks: today, the witnesses' cloud of every station and period, both leads."""
    with gzip.open(path, "rt", encoding="utf-8") as handle:
        document = json.load(handle)
    added = 0
    for station in document["stations"]:
        if wanted and station["abbr"] not in wanted:
            continue
        for entry in station["periods"]:
            for lead in ("day0", "day1"):
                forecast = entry.get(lead)
                if forecast is None or "witness_cc" in forecast:
                    continue
                print(f"{station['abbr']} {entry['start']} {lead}: la copertura dei testimoni",
                      file=sys.stderr)
                forecast["witness_cc"] = {
                    model: filled(series, entry["hours"]) for model, series in
                    witness_cloud(station["lat"], station["lon"], entry["start"], entry["end"],
                                  lead).items()}
                added += 1
    if not added:
        print(f"{path}: niente da aggiungere", file=sys.stderr)
        return
    document["witnesses"] = WITNESSES
    document["completed"] = dt.datetime.now(dt.timezone.utc).isoformat(timespec="seconds")
    with gzip.open(path, "wt", encoding="utf-8") as handle:
        json.dump(document, handle, separators=(",", ":"))
    print(f"completato {path}: {added} serie di testimoni", file=sys.stderr)


if __name__ == "__main__":
    main()
