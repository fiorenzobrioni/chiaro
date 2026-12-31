#!/usr/bin/env python3
"""Il radar europeo contro l'«adesso» dell'app, fuori d'Italia (PLANNING, «Il radar fuori d'Italia: il piano della misura», 31 dic 2026).

Dal 1 al 29 dicembre 2026, nei 40 aeroporti qui sotto:

- **il radar**: il prodotto RATE di EUMETNET OPERA (NIMBUS, mm/h, 2 km, CC BY 4.0), un'immagine ogni 75 minuti, cosi' passa per
  tutti i quarti d'ora; ~560 da 2 MB, cinque alla volta, non tenute: restano i nove quadrati intorno a ogni aeroporto;
- **i modelli**: `best_match` (quarti, ore, probabilita') e la pioggia dei quattro testimoni, ~170 chiamate a Open-Meteo;
- **i METAR**.

Nel GeoTIFF «sotto il rumore» e' NaN e «non coperto» e' -9999000 (nell'HDF5 sono undetect e nodata): il primo e' 0, il secondo un buco.
Serve `pip install numpy tifffile imagecodecs pyproj`. Riprende da dove si era fermato.

    python tools/measure_opera.py [--radar | --models]
"""

import concurrent.futures as futures
import datetime as dt
import io
import os
import sys
import urllib.parse

import measure_current_models as current
from measure_against_metar import FORECAST_API, write

START, END = "2026-12-01", "2026-12-29"
STEP = dt.timedelta(minutes=75)
RADAR_OUT, MODELS_OUT = (os.path.join(current.OUT, f"opera-{name}.json.gz") for name in ("radar", "models"))
WITNESSES = current.WITNESSES[:4]
ARCHIVE = "https://s3.r1.cloud.eumetsat.int/openradar-archive-{0:%Y%m}/{0:%Y/%m/%d}/OPERA/COMP/OPERA@{0:%Y%m%dT%H%M}@0@RATE.tiff"
PLANE = "+proj=laea +lat_0=55 +lon_0=10 +x_0=1950000 +y_0=-2100000 +ellps=WGS84"
METRES, NOT_COVERED = 2000, -9e6
PLACES = [
    ("EGLL", 51.478, -0.461), ("EGPH", 55.950, -3.373), ("EIDW", 53.421, -6.270),
    ("LFPG", 49.010, 2.548), ("LFML", 43.436, 5.215), ("LFLL", 45.726, 5.091), ("LFBD", 44.828, -0.715), ("EBBR", 50.901, 4.484),
    ("EHAM", 52.308, 4.764), ("EDDF", 50.033, 8.571), ("EDDM", 48.354, 11.786), ("EDDB", 52.362, 13.501), ("EDDH", 53.630, 9.988),
    ("LSZH", 47.458, 8.548), ("LOWW", 48.110, 16.570),
    ("LEMD", 40.472, -3.561), ("LEBL", 41.297, 2.078), ("LEZL", 37.418, -5.893), ("LPPT", 38.774, -9.134), ("LPPR", 41.248, -8.681),
    ("EKCH", 55.618, 12.656), ("ENGM", 60.194, 11.100), ("ENBR", 60.293, 5.218), ("ESSA", 59.652, 17.919), ("EFHK", 60.317, 24.963),
    ("EETN", 59.413, 24.833), ("EVRA", 56.924, 23.971), ("EYVI", 54.634, 25.286),
    ("LKPR", 50.101, 14.260), ("EPWA", 52.166, 20.967), ("EPKK", 50.078, 19.785), ("LHBP", 47.437, 19.256), ("LJLJ", 46.224, 14.458),
    ("LDZA", 45.743, 16.069), ("LDSP", 43.539, 16.298), ("LZIB", 48.170, 17.213), ("LROP", 44.572, 26.102), ("LRCL", 46.785, 23.686),
    ("LBSF", 42.695, 23.406), ("LYBE", 44.818, 20.309)]


def radar():
    import numpy as np
    import tifffile
    from pyproj import Transformer
    plane = Transformer.from_crs(4326, PLANE, always_xy=True)
    cells = {}
    for icao, la, lo in PLACES:
        x, y = plane.transform(lo, la)
        cells[icao] = int(-y // METRES), int(x // METRES)
    data = current.load(RADAR_OUT, {"radar": "EUMETNET OPERA RATE, CC BY 4.0", "fields": ["here", "max3x3"], "images": {}})
    last = dt.datetime.fromisoformat(END) + dt.timedelta(days=1)
    times, at = [], dt.datetime.fromisoformat(START)
    while at < last:
        times.append(at)
        at += STEP

    def read(at):
        raw = current.ask(ARCHIVE.format(at), kind="raw")
        if raw is None:
            return None
        try:
            image = tifffile.imread(io.BytesIO(raw), key=0)[..., 0]
        except (ValueError, tifffile.TiffFileError):
            return None
        image = np.where(image < NOT_COVERED, np.nan, np.nan_to_num(image, nan=0.0))
        out = {}
        for icao, (row, column) in cells.items():
            box = image[row - 1:row + 2, column - 1:column + 2]
            seen, here = box[~np.isnan(box)], float(image[row, column])
            out[icao] = [None if here != here else round(here, 2), round(float(seen.max()), 2)] if len(seen) else None
        return out

    todo = [t for t in times if t.isoformat(timespec="minutes") not in data["images"]]
    for k in range(0, len(todo), 100):
        some = todo[k:k + 100]
        with futures.ThreadPoolExecutor(5) as pool:
            for at, found in zip(some, pool.map(read, some)):
                data["images"][at.isoformat(timespec="minutes")] = found
        write(RADAR_OUT, data)
        print(f"radar {k + len(some)}/{len(todo)}, buchi {sum(v is None for v in data['images'].values())}", flush=True)


def models():
    current.START, current.END = START, END
    data = current.load(MODELS_OUT, {"start": START, "end": END, "witnesses": WITNESSES, "stations": {}})
    for icao, la, lo in PLACES:
        st = data["stations"].setdefault(icao, {"lat": la, "lon": lo})
        where = {"latitude": la, "longitude": lo, "start_date": START, "end_date": END, "timezone": "GMT"}
        if not st.get("metar"):
            st["metar"] = [r[:2] for r in current.reports(icao) or []]
        if "best" not in st:
            found = current.ask(f"{FORECAST_API}?" + urllib.parse.urlencode({**where, "hourly": "precipitation,precipitation_probability", "minutely_15": "precipitation"}))
            if found is None:
                break
            st["best"], st["quarter_mm"] = {k: v for k, v in found["hourly"].items() if k != "time"}, found["minutely_15"]["precipitation"]
        if "rain" not in st:
            found = current.ask(f"{FORECAST_API}?" + urllib.parse.urlencode({**where, "hourly": "precipitation", "models": ",".join(WITNESSES)}))
            if found is None:
                break
            st["rain"] = {w: found["hourly"].get(f"precipitation_{w}") for w in WITNESSES}
        write(MODELS_OUT, data)
        print(icao, len(st["metar"]), flush=True)
    write(MODELS_OUT, data)


if __name__ == "__main__":
    if "--models" not in sys.argv:
        radar()
    if "--radar" not in sys.argv:
        models()
