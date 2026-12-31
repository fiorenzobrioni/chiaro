#!/usr/bin/env python3
"""La pioggia dei testimoni nei mesi del radar (PLANNING, «La pioggia dei testimoni: il piano della misura», 31 dic 2026).

Per i 24 aeroporti italiani e i mesi di `radar-soon.json.gz`, che ha gia' il radar, i METAR e `best_match`: i millimetri
dell'ora di IFS, UKMO, KNMI e DMI dall'archivio di Open-Meteo. Quattro colonne, una chiamata ogni due settimane: circa
470 in tutto. Riprende da dove si era fermato.

    python tools/measure_radar_witnesses.py
"""

import gzip
import json
import os
import sys
import time
import urllib.error
import urllib.parse
import urllib.request

from measure_against_metar import FORECAST_API, write

HERE = os.path.join(os.path.dirname(os.path.abspath(__file__)), "measurements")
WITNESSES = ("ecmwf_ifs", "ukmo_global_deterministic_10km", "knmi_harmonie_arome_europe", "dmi_harmonie_arome_europe")
#: Il modello italiano, chiesto dopo (31 dic 2026): una richiesta a parte, altre 470 chiamate, dove manca.
ITALIAN = "italia_meteo_arpae_icon_2i"


def ask(request):
    """The hours, or None. A spent minute is waited for, a spent day is not: it is the free tier's limit."""
    for attempt in range(6):
        time.sleep(1)
        try:
            with urllib.request.urlopen(request, timeout=60) as answer:
                return json.load(answer)["hourly"]
        except urllib.error.HTTPError as error:
            why = error.read()[:160].decode("utf-8", "replace")
            print(f"   HTTP {error.code} {why}", flush=True)
            if error.code != 429 or "Daily" in why:
                return None
            time.sleep(60)
        except (urllib.error.URLError, TimeoutError, ConnectionError):
            time.sleep(2 ** attempt)
    return None


def main():
    out = os.path.join(HERE, "radar-witnesses.json.gz")
    with gzip.open(os.path.join(HERE, "radar-soon.json.gz"), "rt", encoding="utf-8") as f:
        periods = json.load(f)["periods"]
    data = {"witnesses": WITNESSES, "periods": {}}
    if os.path.exists(out):
        with gzip.open(out, "rt", encoding="utf-8") as f:
            data = json.load(f)
    for period in periods:
        held = data["periods"].setdefault(period["start"], {})
        for st in period["stations"]:
            have = held.setdefault(st["id"], {})
            wanted = [w for w in (*WITNESSES, ITALIAN) if w not in have]
            if not wanted:
                continue
            query = urllib.parse.urlencode({
                "latitude": st["lat"], "longitude": st["lon"], "hourly": "precipitation", "models": ",".join(wanted),
                "start_date": period["start"], "end_date": period["end"], "timezone": "GMT"})
            request = urllib.request.Request(f"{FORECAST_API}?{query}", headers={"User-Agent": "chiaro-measure/1"})
            hourly = ask(request)
            if hourly is None:
                write(out, data)
                print(f"{period['start']} {st['id']}: nessuna risposta; il resto alla prossima corsa")
                return 1
            # Un modello solo, e la colonna arriva senza il suo nome.
            have.update({w: hourly.get(f"precipitation_{w}", hourly.get("precipitation") if len(wanted) == 1 else None) for w in wanted})
        write(out, data)
        print(period["start"], len(held), {w: sum(any(v is not None for v in s.get(w) or []) for s in held.values()) for w in (*WITNESSES, ITALIAN)}, flush=True)
    return 0


if __name__ == "__main__":
    sys.exit(main())
