#!/usr/bin/env python3
"""«Piove adesso?»: il radar contro l'app (PLANNING, «Il radar: R1, la misura», 27 dic 2026).

Per 24 aeroporti italiani, sei mesi del 2025, tre cose alla stessa ora:

- **il radar**: IT-DPC-SRI, l'archivio del mosaico nazionale della Protezione Civile (intensita' in
  mm/h, 1 km, un'immagine ogni 5 minuti; Franch et al. 2026, doi 10.48550/arXiv.2602.15088; radar
  data (c) Dipartimento della Protezione Civile, CC BY-SA 4.0). Pubblico, senza chiave, sull'object
  store dell'ECMWF, un'immagine per oggetto. Se ne leggono due all'ora, ai minuti 10 e 40: un
  METAR dei minuti 20 e 50 ha cosi' un'immagine di 10 minuti prima, uno dei minuti 0 e 30 di 20, il
  ritardo vero della piattaforma (11 minuti, misurato il 9 set 2026);
- **l'app**: i quarti d'ora, le ore e la probabilita' di `best_match`, dall'archivio;
- **la verita'**: i METAR.

Dell'immagine restano solo i numeri intorno a ogni aeroporto. ~8 800 immagini da circa 50 KB, ~320
chiamate a Open-Meteo. Serve `pip install numcodecs numpy` (il formato Zarr dell'archivio).

    python tools/measure_radar.py [--days 2]
"""

import argparse
import concurrent.futures as futures
import datetime as dt
import gzip
import json
import math
import os
import sys
import time
import urllib.error
import urllib.parse
import urllib.request

import numcodecs
import numpy as np

from measure_against_metar import FORECAST_API, STATIONS, get, metars, write
from measure_gales_heat import WINDY

STORE = ("https://object-store.os-api.cci2.ecmwf.int/mlcast-source-datasets/IT-DPC-SRI/v0.1.0/"
         "italian-radar-dpc-sri.zarr")
PERIODS = [("2025-06-01", "2025-08-31"), ("2025-10-01", "2025-12-30")]
MINUTES = (10, 40)
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "measurements", "radar-2025.json.gz")
PLACES = [p for p in STATIONS + WINDY if p[0].startswith("LI")]


def chunk(name):
    """One object of the store, or None: Zarr writes no object for a chunk that is all missing."""
    for attempt in range(6):
        try:
            with urllib.request.urlopen(f"{STORE}/{name}", timeout=60) as answer:
                return answer.read()
        except urllib.error.HTTPError as error:
            if error.code in (403, 404):
                return None
            time.sleep(2 ** attempt)
        except (urllib.error.URLError, TimeoutError, ConnectionError):
            time.sleep(2 ** attempt)
    raise RuntimeError(f"{name}: nessuna risposta")


def array(name, kind):
    return np.frombuffer(numcodecs.blosc.decompress(chunk(name)), dtype=kind)


def around(image, y, x):
    """What the image says at a place: the pixel, the wettest and the mean of 3x3, the wettest of 5x5
    and of 21x21 km, and the share of 21x21 that rains. None where the radar does not see it."""
    def box(r):
        cut = image[y - r:y + r + 1, x - r:x + r + 1]
        return cut[~np.isnan(cut)]
    three, five, wide = box(1), box(2), box(10)
    if not len(three):
        return None
    here = image[y, x]
    return [None if math.isnan(here) else round(float(here), 2), round(float(three.max()), 2), round(float(three.mean()), 2),
            round(float(five.max()), 2), round(float(wide.max()), 2), round(float((wide >= 0.1).mean()), 3)]


def whole(data):
    """Se ogni aeroporto c'e' in ogni periodo. Una corsa in cui uno non ha risposto non prende il posto dell'archivio
    che c'e': le cifre di STATES si rifanno da quel file, e con un aeroporto in meno sarebbero altre."""
    gaps = [f"{p['start']}: {', '.join(sorted({s[0] for s in PLACES} - {s['id'] for s in p['stations']}))}"
            for p in data["periods"] if len(p["stations"]) < len(PLACES)]
    if gaps:
        print("NON salvato, mancano aeroporti. " + "; ".join(gaps), flush=True)
    return not gaps


def main():
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--days", type=int, help="solo i primi giorni di ogni periodo, per prova, senza salvare")
    args = parser.parse_args()
    stamps = array("time/0", "<i8")  # minutes since 2010-01-01
    index = {int(m): i for i, m in enumerate(stamps)}
    lat, lon = (array(f"{n}/0.0", "<f8").reshape(1400, 1200) for n in ("lat", "lon"))
    cells = {}
    for icao, _, la, lo in PLACES:
        gap = (lat - la) ** 2 + ((lon - lo) * math.cos(math.radians(la))) ** 2
        cells[icao] = tuple(int(v) for v in np.unravel_index(int(gap.argmin()), gap.shape))
    epoch = dt.datetime(2010, 1, 1)
    data = {"fetched_at_utc": dt.datetime.now(dt.timezone.utc).isoformat(timespec="seconds"), "minutes": MINUTES,
            "radar": "IT-DPC-SRI v0.1.0, Dipartimento della Protezione Civile / Fondazione Bruno Kessler, CC BY-SA 4.0",
            "fields": ["pixel", "max3", "mean3", "max5", "max21", "wet21"], "periods": []}
    size, missing = 0, 0
    for start, end in PERIODS:
        first = dt.datetime.fromisoformat(start)
        days = args.days or (dt.date.fromisoformat(end) - first.date()).days + 1
        times = [first + dt.timedelta(hours=h, minutes=m) for h in range(days * 24) for m in MINUTES]

        def read(at):
            i = index.get(int((at - epoch).total_seconds() // 60))
            raw = chunk(f"RR/{i}.0.0") if i is not None else None
            if raw is None:
                return None, 0
            image = np.frombuffer(numcodecs.blosc.decompress(raw), dtype="<f4").reshape(1400, 1200)
            return {icao: around(image, *cell) for icao, cell in cells.items()}, len(raw)

        with futures.ThreadPoolExecutor(8) as pool:
            images = list(pool.map(read, times))
        size += sum(n for _, n in images)
        missing += sum(v is None for v, _ in images)
        period = {"start": start, "end": (first + dt.timedelta(days=days - 1)).date().isoformat(), "stations": []}
        for icao, name, la, lo in PLACES:
            query = urllib.parse.urlencode({
                "latitude": la, "longitude": lo, "hourly": "precipitation,precipitation_probability,weather_code",
                "minutely_15": "precipitation", "start_date": period["start"],
                "end_date": period["end"], "timezone": "GMT"})
            try:
                model = json.loads(get(f"{FORECAST_API}?{query}"))
                seen = metars(icao, dt.date.fromisoformat(period["start"]), dt.date.fromisoformat(period["end"]))
            except Exception as error:
                print(f"   {icao} ERRORE: {error}", flush=True)
                continue
            time.sleep(2.0)
            period["stations"].append({
                "id": icao, "name": name, "lat": la, "lon": lo, "radar": [v and v[icao] for v, _ in images],
                "hour_mm": model["hourly"]["precipitation"], "chance": model["hourly"]["precipitation_probability"],
                "code": model["hourly"]["weather_code"], "quarter_mm": model["minutely_15"]["precipitation"],
                "metar": [[r["valid"], r["wxcodes"]] for r in seen]})
        data["periods"].append(period)
        print(f"{start}: {len(images)} immagini, {missing} mancanti finora, {size / 1e6:.0f} MB, "
              f"{len(period['stations'])} aeroporti", flush=True)
    if args.days:
        st = data["periods"][-1]["stations"]
        print([(s["id"], sum(v is None for v in s["radar"]), max((v[1] for v in s["radar"] if v), default=None)) for s in st])
    elif whole(data):
        write(OUT, data)
    else:
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
