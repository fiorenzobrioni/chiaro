#!/usr/bin/env python3
"""La percentuale del giorno contro la pioggia vista (docs/STATES.md §6 e §11, «The day's chance»).

Scarica, per gli aeroporti di `measure_against_metar.py`, il minimo che la domanda chiede: la
quantita' e la probabilita' orarie di `best_match` (l'archivio delle prime ore di ogni corsa) e i
METAR. Un file leggero, con la forma degli archivi `metar-*`, che
`analyze_against_metar.py --day-chance` legge accanto a loro.

Peso: due variabili, una chiamata ogni due settimane e per aeroporto (4,3 per sessanta giorni,
8,6 per centoventi). Uno strumento a parte, e non un modo dell'altro, perche' un push che tocca
quello fa partire il suo workflow.

    python tools/measure_day_chance.py --start 2026-02-01 --end 2026-05-31
    python tools/analyze_against_metar.py --day-chance tools/measurements/*.json.gz
"""

import argparse
import concurrent.futures as futures
import datetime as dt
import gzip
import json
import os
import sys
import urllib.parse

from measure_against_metar import FORECAST_API, STATIONS, get, metars, write


def forecast(lat, lon, start, end):
    query = urllib.parse.urlencode({
        "latitude": lat, "longitude": lon, "hourly": "precipitation,precipitation_probability",
        "start_date": start.isoformat(), "end_date": end.isoformat(), "timezone": "GMT",
    })
    return json.loads(get(f"{FORECAST_API}?{query}"))["hourly"]


def main():
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--start", type=dt.date.fromisoformat, required=True)
    parser.add_argument("--end", type=dt.date.fromisoformat, required=True)
    parser.add_argument("--out")
    args = parser.parse_args()
    here = os.path.dirname(os.path.abspath(__file__))
    out = args.out or os.path.join(here, "measurements", f"rain-{args.start}-{args.end}.json.gz")
    data = {"start": args.start.isoformat(), "end": args.end.isoformat(),
            "fetched_at_utc": dt.datetime.now(dt.timezone.utc).isoformat(timespec="seconds"), "stations": []}
    if os.path.exists(out):
        with gzip.open(out, "rt", encoding="utf-8") as f:
            data = json.load(f)
    done = {st["icao"] for st in data["stations"]}
    todo = [s for s in STATIONS if s[0] not in done]
    failed = []
    # The two archives are two hosts: their requests go side by side, one at a time each.
    with futures.ThreadPoolExecutor(1) as models, futures.ThreadPoolExecutor(1) as reports:
        asked = [(s, models.submit(forecast, s[2], s[3], args.start, args.end),
                  reports.submit(metars, s[0], args.start, args.end)) for s in todo]
        for (icao, name, lat, lon), hourly, seen in asked:
            try:
                h = hourly.result()
                rows = [{k: r[k] for k in ("valid", "wxcodes")} for r in seen.result()]
            except Exception as error:  # one airport lost does not stop the others; run it again
                print(f"   {icao} ERRORE: {error}")
                failed.append(icao)
                continue
            data["stations"].append({
                "icao": icao, "name": name, "lat": lat, "lon": lon, "metar": rows,
                "forecast": {"hourly": {"time": h["time"], "precipitation_best_match": h["precipitation"]}},
                "probability": {"hourly": {"time": h["time"],
                                           "precipitation_probability": h["precipitation_probability"]}},
            })
            print(f"   {icao} ok  {len(h['time'])} ore, {len(rows)} METAR")
            write(out, data)
    print(f"Fatto: {len(data['stations'])} aeroporti, mancano {failed}")
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main())
