#!/usr/bin/env python3
"""I voti sulla pioggia di un'ora, uno e due giorni prima (PLANNING, «Ogni ora coi voti, in Italia: il piano», 31 dic 2026).

La pioggia oraria di `best_match`, dei quattro testimoni e di ICON-2I come la davano le corse di oggi, di ieri e dell'altro ieri, nei 24
aeroporti italiani, dal cambio di griglia di ICON. I METAR e la probabilita' sono in `current-models.json.gz`. ~120 chiamate.

    python tools/measure_hour_votes.py
"""

import os
import sys
import urllib.parse

from measure_against_metar import PREVIOUS_RUNS_API, write
from measure_current_models import END, OUT, PLACES, WITNESSES, ask

START = "2026-12-01"


def main():
    data = {"start": START, "end": END, "stations": {}}
    for icao, _, la, lo in PLACES:
        if not icao.startswith("LI"):
            continue
        found = ask(f"{PREVIOUS_RUNS_API}?" + urllib.parse.urlencode({
            "latitude": la, "longitude": lo, "start_date": START, "end_date": END, "timezone": "GMT",
            "hourly": "precipitation,precipitation_previous_day1,precipitation_previous_day2", "models": ",".join(("best_match",) + WITNESSES)}))
        if found is None:
            print(f"{icao}: nessuna risposta")
            return 1
        data["stations"][icao] = {k: v for k, v in found["hourly"].items() if k != "time"}
        print(icao, sum(any(x is not None for x in v) for v in data["stations"][icao].values()), flush=True)
    write(os.path.join(OUT, "hour-votes.json.gz"), data)
    return 0


if __name__ == "__main__":
    sys.exit(main())
