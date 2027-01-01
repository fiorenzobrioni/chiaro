#!/usr/bin/env python3
"""La pioggia debole del radar e i modelli, dicembre 2026 (PLANNING, «Il radar sopra Segrate», 1 gen 2027).

L'immagine SRI del servizio della Protezione Civile (CC BY-SA 4.0) ai minuti 10 e 40 di ogni ora, dal 1° al 29 dicembre 2026, il primo
mese di tutti i modelli come sono adesso. Restano i due numeri che legge l'app, il quadrato del luogo e il massimo dei cinque per cinque,
intorno ai 24 aeroporti italiani; i METAR e i modelli sono gia' in `current-models.json.gz`. 1 392 immagini, nessuna chiamata a Open-Meteo.
Serve `pip install numpy tifffile imagecodecs numcodecs`. Riprende da dove si era fermato; il rapporto e'
`analyze_against_metar.py --radar-light`.

    python tools/measure_radar_light.py
"""

import concurrent.futures as futures
import datetime as dt
import io
import json
import math
import os

from measure_against_metar import write
from measure_current_models import HEADERS, OUT, PLACES, RADAR, ask, load

START, DAYS = dt.datetime(2026, 12, 1), 29
LIGHT_OUT = os.path.join(OUT, "radar-light.json.gz")


def main():
    import numpy as np
    import tifffile
    from measure_radar import array
    lat, lon = (array(f"{n}/0.0", "<f8").reshape(1400, 1200) for n in ("lat", "lon"))
    cells = {}
    for icao, _, la, lo in PLACES:
        if icao.startswith("LI"):
            gap = (lat - la) ** 2 + ((lon - lo) * math.cos(math.radians(la))) ** 2
            cells[icao] = tuple(int(v) for v in np.unravel_index(int(gap.argmin()), gap.shape))
    data = load(LIGHT_OUT, {"radar": "Radar-DPC SRI, Dipartimento della Protezione Civile, CC BY-SA 4.0", "fields": ["here", "max5km"], "images": {}})

    def read(at):
        body = json.dumps({"productType": "SRI", "productDate": int(at.replace(tzinfo=dt.timezone.utc).timestamp() * 1000)}).encode()
        found = ask(f"{RADAR}/downloadProduct", body=body, headers=HEADERS)
        if not found or f"{at:%d-%m-%Y-%H-%M}" not in found.get("key", ""):
            return None
        raw = ask(found["url"], kind="raw", headers={"User-Agent": HEADERS["User-Agent"]})
        if raw is None:
            return None
        image, out = tifffile.imread(io.BytesIO(raw)), {}
        for icao, (y, x) in cells.items():
            box = image[y - 2:y + 3, x - 2:x + 3]
            seen, here = box[box >= 0], float(image[y, x])
            out[icao] = [round(here, 2) if here >= 0 else None, math.floor(float(seen.max()) * 100 + 0.5) / 100] if len(seen) else None
        return out

    times = [START + dt.timedelta(minutes=30 * k + 10) for k in range(DAYS * 48)]
    todo = [t for t in times if data["images"].get(t.isoformat(timespec="minutes")) is None]
    for k in range(0, len(todo), 200):
        with futures.ThreadPoolExecutor(8) as pool:
            for at, found in zip(todo[k:k + 200], pool.map(read, todo[k:k + 200])):
                data["images"][at.isoformat(timespec="minutes")] = found
        write(LIGHT_OUT, data)
        print(f"{min(k + 200, len(todo))}/{len(todo)}, buchi {sum(v is None for v in data['images'].values())}", flush=True)


if __name__ == "__main__":
    main()
