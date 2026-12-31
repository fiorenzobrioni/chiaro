#!/usr/bin/env python3
"""Le regole sui modelli di oggi (PLANNING, «Le misure e i modelli che cambiano», 31 dic 2026).

Dal 13 maggio 2026, il giorno dopo IFS 50r1, al 29 dicembre:

- **il radar**: l'immagine SRI del servizio della Protezione Civile (CC BY-SA 4.0), una ogni tre ore al minuto 10, tre
  alla volta. Il nome del file dice la sua ora: un'altra ora e' un buco. Restano i numeri intorno agli aeroporti;
- **i modelli**, nei 24 aeroporti italiani e nei 13 del resto d'Europa: `best_match` (quarti, ore, probabilita',
  temperatura) e la pioggia dei quattro testimoni e di ICON-2I;
- **la temperatura per giorno di anticipo** di `best_match`, IFS e UKMO, dal 26 ottobre, nei 26 aeroporti di
  `measure_against_metar.py`;
- **i METAR** con la temperatura.

~2 000 chiamate a Open-Meteo. Serve `pip install numpy tifffile imagecodecs numcodecs`. Riprende da dove si era fermato.

    python tools/measure_current_models.py [--radar | --models]
"""

import concurrent.futures as futures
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

from measure_against_metar import FORECAST_API, METAR_API, PREVIOUS_RUNS_API, STATIONS, write
from measure_gales_heat import WINDY

START, AUTUMN, END = "2026-05-13", "2026-10-26", "2026-12-29"
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "measurements")
RADAR_OUT, MODELS_OUT = (os.path.join(OUT, f"current-{name}.json.gz") for name in ("radar", "models"))
WITNESSES = ("ecmwf_ifs", "ukmo_global_deterministic_10km", "knmi_harmonie_arome_europe", "dmi_harmonie_arome_europe",
             "italia_meteo_arpae_icon_2i")
PLACES = list(dict.fromkeys(STATIONS + [p for p in WINDY if p[0].startswith("LI")]))
RADAR = "https://radar-api.protezionecivile.it"
HEADERS = {"User-Agent": "weather-radar-check/1.0", "Origin": "https://radar.protezionecivile.it", "Content-Type": "application/json"}


def ask(url, kind="json", body=None, headers=None):
    """La risposta, o None. Un minuto finito si aspetta, un giorno finito no."""
    for attempt in range(6):
        try:
            with urllib.request.urlopen(urllib.request.Request(url, data=body, headers=headers or {"User-Agent": "chiaro-measure/1"}), timeout=90) as answer:
                raw = answer.read()
                return json.loads(raw) if kind == "json" else raw
        except urllib.error.HTTPError as error:
            why = error.read()[:160].decode("utf-8", "replace")
            if error.code == 429 and "Daily" not in why:
                time.sleep(60)
            elif error.code in (500, 502, 503) and attempt < 2:
                time.sleep(3)
            else:
                print(f"   HTTP {error.code} {why}", flush=True)
                return None
        except (urllib.error.URLError, TimeoutError, ConnectionError, ValueError):
            time.sleep(2 ** attempt)
    return None


def load(path, empty):
    if not os.path.exists(path):
        return empty
    with gzip.open(path, "rt", encoding="utf-8") as f:
        return json.load(f)


def radar():
    import numpy as np
    import tifffile
    from measure_radar import array
    lat, lon = (array(f"{n}/0.0", "<f8").reshape(1400, 1200) for n in ("lat", "lon"))
    cells = {}
    for icao, _, la, lo in PLACES:
        if icao.startswith("LI"):
            gap = (lat - la) ** 2 + ((lon - lo) * math.cos(math.radians(la))) ** 2
            cells[icao] = tuple(int(v) for v in np.unravel_index(int(gap.argmin()), gap.shape))
    data = load(RADAR_OUT, {"radar": "Radar-DPC SRI, Dipartimento della Protezione Civile, CC BY-SA 4.0", "fields": ["here", "max5km"], "images": {}})
    first = dt.datetime.fromisoformat(START)
    days = (dt.date.fromisoformat(END) - first.date()).days + 1
    times = [first + dt.timedelta(hours=h, minutes=10) for h in range(0, days * 24, 3)]

    def read(at):
        body = json.dumps({"productType": "SRI", "productDate": int(at.replace(tzinfo=dt.timezone.utc).timestamp() * 1000)}).encode()
        found = ask(f"{RADAR}/downloadProduct", body=body, headers=HEADERS)
        if not found or f"{at:%d-%m-%Y-%H-%M}" not in found.get("key", ""):
            return None
        raw = ask(found["url"], kind="raw", headers={"User-Agent": HEADERS["User-Agent"]})
        if raw is None:
            return None
        image = tifffile.imread(io.BytesIO(raw))
        image = np.where(image < 0, np.nan, image)
        out = {}
        for icao, (y, x) in cells.items():
            box = image[y - 2:y + 3, x - 2:x + 3]
            seen = box[~np.isnan(box)]
            here = float(image[y, x])
            out[icao] = [None if math.isnan(here) else round(here, 2), math.floor(float(seen.max()) * 100 + 0.5) / 100] if len(seen) else None
        return out

    todo = [t for t in times if t.isoformat(timespec="minutes") not in data["images"]]
    for k in range(0, len(todo), 150):
        some = todo[k:k + 150]
        with futures.ThreadPoolExecutor(3) as pool:
            for at, found in zip(some, pool.map(read, some)):
                data["images"][at.isoformat(timespec="minutes")] = found
        write(RADAR_OUT, data)
        print(f"radar {k + len(some)}/{len(todo)}, buchi {sum(v is None for v in data['images'].values())}", flush=True)


def reports(icao):
    stop = dt.date.fromisoformat(END) + dt.timedelta(days=1)
    query = urllib.parse.urlencode([
        ("station", icao), ("data", "wxcodes"), ("data", "tmpf"), ("data", "vsby"), ("year1", START[:4]), ("month1", int(START[5:7])), ("day1", int(START[8:])),
        ("year2", stop.year), ("month2", stop.month), ("day2", stop.day), ("tz", "Etc/UTC"), ("format", "onlycomma"), ("latlon", "no"),
        ("missing", "null"), ("trace", "T"), ("direct", "no"), ("report_type", 3), ("report_type", 4)])
    raw = ask(f"{METAR_API}?{query}", kind="raw")
    return raw and [[r["valid"], r["wxcodes"], r["tmpf"], r["vsby"]] for r in csv.DictReader(io.StringIO(raw.decode("utf-8")))]


def models():
    data = load(MODELS_OUT, {"start": START, "autumn": AUTUMN, "end": END, "witnesses": WITNESSES, "stations": {}})
    whole, late = {"start_date": START, "end_date": END, "timezone": "GMT"}, {"start_date": AUTUMN, "end_date": END, "timezone": "GMT"}
    lead = {p[0] for p in STATIONS}
    for icao, name, la, lo in PLACES:
        st = data["stations"].setdefault(icao, {"name": name, "lat": la, "lon": lo})
        where = {"latitude": la, "longitude": lo}
        if "metar" not in st:
            st["metar"] = reports(icao) or st.pop("metar", None)
        if "best" not in st:
            found = ask(f"{FORECAST_API}?" + urllib.parse.urlencode({**where, **whole, "hourly": "precipitation,precipitation_probability,temperature_2m,cloud_cover", "minutely_15": "precipitation"}))
            if found is None:
                break
            st["best"], st["quarter_mm"] = {k: v for k, v in found["hourly"].items() if k != "time"}, found["minutely_15"]["precipitation"]
        if "rain" not in st:
            found = ask(f"{FORECAST_API}?" + urllib.parse.urlencode({**where, **whole, "hourly": "precipitation", "models": ",".join(WITNESSES)}))
            if found is None:
                break
            st["rain"] = {w: found["hourly"].get(f"precipitation_{w}") for w in WITNESSES}
        if icao in lead and "lead" not in st:
            found = ask(f"{PREVIOUS_RUNS_API}?" + urllib.parse.urlencode({
                **where, **late, "hourly": ",".join(["temperature_2m"] + [f"temperature_2m_previous_day{d}" for d in range(1, 7)]),
                "models": "best_match,ecmwf_ifs,ukmo_global_deterministic_10km"}))
            if found is None:
                break
            st["lead"] = {k: v for k, v in found["hourly"].items() if k != "time"}
        write(MODELS_OUT, data)
        print(icao, len(st["metar"] or []), flush=True)
    write(MODELS_OUT, data)


if __name__ == "__main__":
    if "--models" not in sys.argv:
        radar()
    if "--radar" not in sys.argv:
        models()
