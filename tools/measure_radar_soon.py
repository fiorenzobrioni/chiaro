#!/usr/bin/env python3
"""«Pioggia tra poco»: il radar dei dintorni contro l'annuncio dell'app (PLANNING, «La pioggia tra poco: la misura»,
27 dic 2026).

Per 24 aeroporti italiani, a ogni METAR: quel che l'app annuncia per l'ora che viene (quarti d'ora, ore e
probabilita' di `best_match`), che cosa vede il radar entro 2, 5, 10, 15, 20, 30 e 50 km, e che cosa e' caduto. Il
radar e' lo stesso archivio di `measure_radar.py` (IT-DPC-SRI, Dipartimento della Protezione Civile / FBK, CC BY-SA
4.0), con lo stesso ritardo di 10 o 20 minuti.

- **per scegliere**: giugno-agosto e ottobre-dicembre 2025, gia' guardati a 10 km;
- **per controllare**, mai guardati: gennaio-maggio e settembre 2025, giugno-agosto 2024.

Dei METAR si tiene anche il gruppo «RE», la pioggia finita dopo l'ultimo rapporto: senza, un rovescio fra due rapporti
sembra non arrivato. ~22 000 immagini, ~800 chiamate a Open-Meteo. Serve `pip install numcodecs numpy`.

    python tools/measure_radar_soon.py [--days 2]
"""

import argparse
import concurrent.futures as futures
import csv
import datetime as dt
import io
import json
import math
import os
import re
import sys
import time
import urllib.parse

import numcodecs
import numpy as np

from measure_against_metar import FORECAST_API, METAR_API, get, write
from measure_radar import MINUTES, PLACES, array, chunk, whole

PERIODS = [("2024-06-01", "2024-08-31"), ("2025-01-01", "2025-05-31"), ("2025-06-01", "2025-08-31"),
           ("2025-09-01", "2025-09-30"), ("2025-10-01", "2025-12-30")]
RADII = (2, 5, 10, 15, 20, 30, 50)
#: Un raggio di cui il radar non vede almeno questa parte non puo' dire «niente».
SEEN = 0.9
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "measurements", "radar-soon.json.gz")
RECENT = re.compile(r"\bRE(?:TS|SH|FZ)?(?:RA|DZ|SN|SG|PL|GR|GS)\w*\b")


def around(image, y, x):
    """[fino a che raggio il radar vede, il massimo entro ogni raggio]; None dove non vede il luogo."""
    peaks, reach = [], 0
    for r in RADII:
        cut = image[max(0, y - r):y + r + 1, max(0, x - r):x + r + 1]
        there = cut[~np.isnan(cut)]
        whole = (2 * r + 1) ** 2
        peaks.append(math.floor(float(there.max()) * 100 + 0.5) / 100 if len(there) else None)
        if len(there) >= SEEN * whole and reach == (RADII[len(peaks) - 2] if len(peaks) > 1 else 0):
            reach = r
    return [reach] + peaks if peaks[0] is not None else None


def reports(icao, start, end):
    """[ora, tempo presente, c'e' un gruppo RE di precipitazione] di ogni METAR del periodo."""
    stop = end + dt.timedelta(days=1)
    query = urllib.parse.urlencode([
        ("station", icao), ("data", "wxcodes"), ("data", "metar"),
        ("year1", start.year), ("month1", start.month), ("day1", start.day),
        ("year2", stop.year), ("month2", stop.month), ("day2", stop.day), ("tz", "Etc/UTC"), ("format", "onlycomma"),
        ("latlon", "no"), ("missing", "null"), ("trace", "T"), ("direct", "no"), ("report_type", 3), ("report_type", 4)])
    rows = csv.DictReader(io.StringIO(get(f"{METAR_API}?{query}").decode("utf-8")))
    return [[r["valid"], r["wxcodes"], int(bool(RECENT.search((r["metar"] or "").split(" RMK")[0])))] for r in rows]


def main():
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--days", type=int, help="solo i primi giorni di ogni periodo, per prova, senza salvare")
    parser.add_argument("--no-model", action="store_true", help="senza chiedere niente a Open-Meteo, per prova")
    args = parser.parse_args()
    index = {int(m): i for i, m in enumerate(array("time/0", "<i8"))}
    lat, lon = (array(f"{n}/0.0", "<f8").reshape(1400, 1200) for n in ("lat", "lon"))
    cells = {}
    for icao, _, la, lo in PLACES:
        gap = (lat - la) ** 2 + ((lon - lo) * math.cos(math.radians(la))) ** 2
        cells[icao] = tuple(int(v) for v in np.unravel_index(int(gap.argmin()), gap.shape))
    epoch = dt.datetime(2010, 1, 1)
    data = {"fetched_at_utc": dt.datetime.now(dt.timezone.utc).isoformat(timespec="seconds"), "minutes": MINUTES,
            "radar": "IT-DPC-SRI v0.1.0, Dipartimento della Protezione Civile / Fondazione Bruno Kessler, CC BY-SA 4.0",
            "radii": RADII, "periods": []}
    for start, end in PERIODS:
        first = dt.datetime.fromisoformat(start)
        days = args.days or (dt.date.fromisoformat(end) - first.date()).days + 1
        last = (first + dt.timedelta(days=days - 1)).date()
        times = [first + dt.timedelta(hours=h, minutes=m) for h in range(days * 24) for m in MINUTES]

        def read(at):
            i = index.get(int((at - epoch).total_seconds() // 60))
            raw = chunk(f"RR/{i}.0.0") if i is not None else None
            if raw is None:
                return None
            image = np.frombuffer(numcodecs.blosc.decompress(raw), dtype="<f4").reshape(1400, 1200)
            return {icao: around(image, *cell) for icao, cell in cells.items()}

        with futures.ThreadPoolExecutor(12) as pool:
            images = list(pool.map(read, times))
        period = {"start": start, "end": last.isoformat(), "stations": []}
        for icao, name, la, lo in PLACES:
            query = urllib.parse.urlencode({
                "latitude": la, "longitude": lo, "hourly": "precipitation,precipitation_probability,weather_code",
                "minutely_15": "precipitation", "start_date": start, "end_date": last.isoformat(), "timezone": "GMT"})
            try:
                none = {"hourly": {k: [] for k in ("precipitation", "precipitation_probability", "weather_code")},
                        "minutely_15": {"precipitation": []}}
                model = none if args.no_model else json.loads(get(f"{FORECAST_API}?{query}"))
                seen = reports(icao, first.date(), last)
            except Exception as error:
                print(f"   {icao} ERRORE: {error}", flush=True)
                continue
            time.sleep(1.5)
            period["stations"].append({
                "id": icao, "name": name, "lat": la, "lon": lo, "radar": [v and v[icao] for v in images],
                "hour_mm": model["hourly"]["precipitation"], "chance": model["hourly"]["precipitation_probability"],
                "code": model["hourly"]["weather_code"], "quarter_mm": model["minutely_15"]["precipitation"], "metar": seen})
        data["periods"].append(period)
        st = period["stations"]
        print(f"{start}: {len(images)} immagini, {sum(v is None for v in images)} mancanti, {len(st)} aeroporti, probabilita' "
              f"{sum(v is not None for s in st for v in s['chance']) / max(1, sum(len(s['chance']) for s in st)):.0%}, "
              f"gruppi RE {sum(m[2] for s in st for m in s['metar'])}", flush=True)
    if args.days:
        s = data["periods"][0]["stations"][0]
        print(s["id"], s["radar"][:3], s["metar"][:3])
    elif whole(data):
        write(OUT, data)
    else:
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
