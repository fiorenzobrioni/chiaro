#!/usr/bin/env python3
"""Le risposte da cui si conta «La giornata» (PLANNING, Fase 21, step 21.1).

La domanda dello step: con il motore com'e', per ogni luogo e giorno alle 7, alle 13 e alle 19,
quale gradino prende la frase dell'hero, quali fatti del giorno restano sopra la loro soglia tolto
quel che l'hero e «Il resto della giornata» dicono gia', quante righe farebbero nella card, e cosa
dice la frase della forma di oggi. Il conto lo fa il **motore Kotlin**, non una sua copia: il test
`DayBriefCount` di `:app` passa queste risposte per i DTO, il mapper e `TodayStateBuilder` dell'app,
un giorno alla volta, come se un telefono le avesse appena scaricate.

Per questo lo strumento scarica, per lo stesso periodo passato, **le stesse richieste dell'app**,
con le stesse variabili (lette a ogni esecuzione da `OpenMeteoApis.kt`, come fa
`tools/record_readme_data.py`, cosi' una variabile aggiunta all'app finisce anche qui):

- **la previsione** di `best_match` (`OpenMeteoForecastApi`: le ore e i giorni; non il blocco
  `current`, che l'archivio non ha e che il test ricostruisce dalle ore, come l'app fa con un
  blocco vecchio, `CurrentEstimate`; non i quarti d'ora, che l'archivio non ha), dall'archivio di
  Open-Meteo (`historical-forecast-api`: le prime ore di ogni corsa cucite insieme, il giorno 0-1);
- **i testimoni** (`OpenMeteoWitnessApi`: IFS, UKMO, KNMI, DMI, le stesse sette variabili), per
  la nebbia dei due modelli e il cielo dei tre;
- **l'aria e i pollini** (`OpenMeteoAirQualityApi`): gli indici, che l'app chiede per l'ora
  corrente e qui si chiedono per ogni ora, e i sei pollini.

Le stazioni sono i 39 aeroporti degli archivi della misura contro i METAR e dei pericoli: il nord
Italia (la pianura padana), il resto d'Italia, l'Europa e il mondo. I periodi sono i tre di quegli
archivi (l'inverno 2025-26, l'estate 2026, l'ottobre 2026), cosi' la frase di oggi si confronta con
lo stesso satellite; ogni periodo si chiede con un giorno prima (la massima di ieri della frase
quieta) e sette dopo (l'orizzonte della settimana dell'ultimo giorno).

Un limite detto subito: con `timezone=auto` Open-Meteo scrive tutta la risposta sull'offset in
vigore quando la si chiede (`ForecastResponseDto.utcOffsetSeconds`), e una risposta d'estate
chiesta a dicembre e' sull'ora solare. Le ore il mapper le rimette sull'orologio del luogo; i
blocchi del giorno (la massima, le somme) restano quelli dell'offset, un'ora spostati d'estate.

Peso in chiamate (CLAUDE.md, «Free and without a key is a constraint»): una richiesta pesa una
chiamata ogni dieci variabili (per modello) e una ogni due settimane. Per stazione: l'estate
(100 giorni) circa 22 chiamate di previsione, 20 di testimoni e 7 d'aria, l'inverno (70 giorni) 16,
14 e 5, l'ottobre (38 giorni) 9, 8 e 3: circa 104 a stazione, poco piu' di 4 000 per le 39. Lo
strumento tiene il conto e non ne spende piu' di 4 500 in un'ora (il limite e' 5 000), e un 429
aspetta un minuto intero.

**Un file che c'e' gia' si completa**, non si riscarica: un archivio di previsioni non cambia, e
lo strumento chiede solo le stazioni che il file non ha. `--fresh` riscarica tutto.

Solo libreria standard di Python 3.8+.

    python tools/measure_day_brief.py                      # completa i tre file, o li scarica
    python tools/measure_day_brief.py --stations LIML,LIRF --periods summer --out /tmp/x

Il workflow `Measure day brief` lo fa girare su un runner di GitHub, che ha un indirizzo suo:
Open-Meteo conta le chiamate per indirizzo, e quello di un container condiviso le finisce presto
(il 6 dic 2026 rispondeva «Daily API request limit exceeded»).
"""

import argparse
import collections
import datetime as dt
import gzip
import json
import re
import sys
import time
import urllib.error
import urllib.parse
import urllib.request
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
APIS = ROOT / "core/data/src/main/kotlin/com/callbackdev/chiaro/data/remote/OpenMeteoApis.kt"
OUT = ROOT / "tools/measurements"

FORECAST_API = "https://historical-forecast-api.open-meteo.com/v1/forecast"
AIR_API = "https://air-quality-api.open-meteo.com/v1/air-quality"

# The three periods of the METAR and hazards archives, named for the file and the analysis.
PERIODS = {
    "winter": ("2025-12-01", "2026-01-31"),
    "summer": ("2026-06-01", "2026-08-31"),
    "october": ("2026-09-26", "2026-10-25"),
}

# Before the period, the day whose high the quiet sentence compares today with; after it, the
# week the last day's page shows.
DAYS_BEFORE = 1
DAYS_AFTER = 7

# The airports of the METAR archives (26) and the hazards' (13 more, outside Europe), with the
# country the app would have from the geocoder: the air's scale (EU or US) and the warnings read it.
STATIONS = [
    # The Po valley, the app's home ground.
    ("LIML", "Milano Linate", 45.445, 9.277, "IT"),
    ("LIMC", "Milano Malpensa", 45.63, 8.723, "IT"),
    ("LIME", "Bergamo Orio al Serio", 45.669, 9.7, "IT"),
    ("LIMF", "Torino Caselle", 45.2, 7.65, "IT"),
    ("LIPX", "Verona Villafranca", 45.396, 10.888, "IT"),
    ("LIPE", "Bologna", 44.535, 11.289, "IT"),
    ("LIPZ", "Venezia Tessera", 45.505, 12.352, "IT"),
    # The rest of Italy.
    ("LIRF", "Roma Fiumicino", 41.8, 12.239, "IT"),
    ("LIRN", "Napoli Capodichino", 40.886, 14.291, "IT"),
    ("LICJ", "Palermo Punta Raisi", 38.176, 13.091, "IT"),
    ("LIEE", "Cagliari Elmas", 39.251, 9.054, "IT"),
    ("LIBD", "Bari Palese", 41.138, 16.76, "IT"),
    ("LICC", "Catania Fontanarossa", 37.467, 15.066, "IT"),
    # Europe.
    ("LSZH", "Zurigo", 47.458, 8.548, "CH"),
    ("EDDM", "Monaco di Baviera", 48.354, 11.786, "DE"),
    ("LOWW", "Vienna", 48.11, 16.57, "AT"),
    ("LFPG", "Parigi Charles de Gaulle", 49.01, 2.548, "FR"),
    ("EHAM", "Amsterdam Schiphol", 52.308, 4.764, "NL"),
    ("EGLL", "Londra Heathrow", 51.47, -0.454, "GB"),
    ("LEMD", "Madrid Barajas", 40.472, -3.561, "ES"),
    ("LGAV", "Atene", 37.936, 23.944, "GR"),
    ("ENGM", "Oslo Gardermoen", 60.194, 11.1, "NO"),
    ("ESSA", "Stoccolma Arlanda", 59.652, 17.919, "SE"),
    ("EFHK", "Helsinki", 60.317, 24.963, "FI"),
    ("BIKF", "Keflavik", 63.985, -22.605, "IS"),
    ("ENSB", "Longyearbyen", 78.246, 15.466, "SJ"),
    # The world.
    ("MIA", "Miami", 25.793, -80.291, "US"),
    ("ATL", "Atlanta", 33.637, -84.428, "US"),
    ("IAH", "Houston", 29.984, -95.341, "US"),
    ("DEN", "Denver", 39.862, -104.673, "US"),
    ("ORD", "Chicago O'Hare", 41.979, -87.905, "US"),
    ("MMMX", "Mexico City", 19.436, -99.072, "MX"),
    ("SKBO", "Bogota", 4.702, -74.147, "CO"),
    ("WSSS", "Singapore Changi", 1.359, 103.989, "SG"),
    ("WMKK", "Kuala Lumpur", 2.746, 101.71, "MY"),
    ("VTBS", "Bangkok", 13.69, 100.75, "TH"),
    ("VHHH", "Hong Kong", 22.309, 113.915, "HK"),
    ("RJTT", "Tokyo Haneda", 35.553, 139.781, "JP"),
    ("VIDP", "Delhi", 28.566, 77.103, "IN"),
]

# Under Open-Meteo's 5 000 calls an hour, with room for a retry.
HOURLY_BUDGET = 4500.0


def kotlin_constants(source, interface):
    """The `const val X = "a" + "b"` inside [interface]'s companion, concatenated (the same
    reader as `tools/record_readme_data.py`)."""
    start = source.index(f"interface {interface}")
    nxt = source.find("\ninterface ", start + 1)
    body = source[start: nxt if nxt != -1 else len(source)]
    values = {}
    for match in re.finditer(r"const val (\w+) =", body):
        literals = []
        for line in body[match.end():].splitlines():
            code = line.split("//", 1)[0].strip()
            if not code:
                continue
            found = re.findall(r'"([^"]*)"', code)
            if not found:
                break
            literals.extend(found)
            if not code.endswith("+"):
                break
        if literals:
            values[match.group(1)] = "".join(literals)
    return values


def requests_of_the_app():
    """The app's variable lists, read from its source, as one dict."""
    source = APIS.read_text(encoding="utf-8")
    forecast = kotlin_constants(source, "OpenMeteoForecastApi")
    witness = kotlin_constants(source, "OpenMeteoWitnessApi")
    air = kotlin_constants(source, "OpenMeteoAirQualityApi")
    for name, group in (("HOURLY_VARIABLES", forecast), ("DAILY_VARIABLES", forecast),
                        ("MODELS", witness), ("HOURLY_VARIABLES", witness),
                        ("CURRENT_VARIABLES", air), ("HOURLY_VARIABLES", air)):
        if name not in group:
            sys.exit(f"{name} not found in {APIS.name}: has the file changed shape?")
    return {
        "forecast_hourly": forecast["HOURLY_VARIABLES"],
        "forecast_daily": forecast["DAILY_VARIABLES"],
        "witness_models": witness["MODELS"],
        "witness_hourly": witness["HOURLY_VARIABLES"],
        # The indices the app asks for the current hour, asked here for every hour.
        "air_hourly": air["CURRENT_VARIABLES"] + "," + air["HOURLY_VARIABLES"],
    }


def weight(variables, days):
    """Open-Meteo's weight of a request: a call per ten variables, a call per two weeks."""
    return max(1.0, variables / 10.0) * max(1.0, days / 14.0)


class Budget:
    """The calls spent in the last hour; waits before a request that would go over."""

    def __init__(self):
        self.spent = collections.deque()
        self.total = 0.0

    def take(self, calls):
        while True:
            now = time.time()
            while self.spent and now - self.spent[0][0] > 3600:
                self.spent.popleft()
            used = sum(c for _, c in self.spent)
            if used + calls <= HOURLY_BUDGET:
                break
            wait = 3600 - (now - self.spent[0][0]) + 1
            print(f"   {used:.0f} chiamate nell'ultima ora: aspetto {wait:.0f} s", file=sys.stderr)
            time.sleep(wait)
        self.spent.append((time.time(), calls))
        self.total += calls


class NoData(Exception):
    """Open-Meteo's 400: the request is wrong for this point. Asking again does not help."""


def get(url, attempts=10):
    """A GET with patience: a 429 waits a whole minute, a network error a growing pause. A 400
    is final."""
    request = urllib.request.Request(url, headers={"User-Agent": "chiaro-measure/1"})
    for attempt in range(attempts):
        try:
            with urllib.request.urlopen(request, timeout=180) as response:
                return json.loads(response.read())
        except (urllib.error.URLError, TimeoutError, ConnectionError) as error:
            if isinstance(error, urllib.error.HTTPError) and error.code == 400:
                raise NoData(error.read().decode("utf-8", "replace")[:200]) from None
            if attempt == attempts - 1:
                raise
            limited = isinstance(error, urllib.error.HTTPError) and error.code == 429
            wait = 60 if limited else min(2 ** (attempt + 1), 60)
            print(f"   riprovo tra {wait} s ({error})", file=sys.stderr)
            time.sleep(wait)


def fetch_station(station, first, last, req, budget):
    """The three answers of one station over [first, last], as the app would decode them."""
    icao, name, lat, lon, country = station
    days = (dt.date.fromisoformat(last) - dt.date.fromisoformat(first)).days + 1
    common = {"latitude": lat, "longitude": lon, "start_date": first, "end_date": last,
              "timezone": "auto"}
    out = {"icao": icao, "name": name, "lat": lat, "lon": lon, "country": country}

    hourly = req["forecast_hourly"].split(",")
    daily = req["forecast_daily"].split(",")
    budget.take(weight(len(hourly) + len(daily), days))
    out["forecast"] = get(f"{FORECAST_API}?" + urllib.parse.urlencode(
        dict(common, hourly=req["forecast_hourly"], daily=req["forecast_daily"])))

    models = req["witness_models"].split(",")
    budget.take(weight(len(models) * len(req["witness_hourly"].split(",")), days))
    try:
        out["witnesses"] = get(f"{FORECAST_API}?" + urllib.parse.urlencode(
            dict(common, hourly=req["witness_hourly"], models=req["witness_models"])))
    except NoData as error:
        # Best-effort, as in the app: no witnesses, and the place's fog and sky are its own model's.
        out["witnesses"] = None
        out["witnesses_error"] = str(error)

    budget.take(weight(len(req["air_hourly"].split(",")), days))
    try:
        out["air"] = get(f"{AIR_API}?" + urllib.parse.urlencode(dict(common, hourly=req["air_hourly"])))
    except NoData as error:
        out["air"] = None
        out["air_error"] = str(error)
    return out


def save(path, data):
    """The file, its stations in the order of [STATIONS]."""
    data["made"] = dt.datetime.now(dt.timezone.utc).replace(microsecond=0).isoformat()
    order = {s[0]: i for i, s in enumerate(STATIONS)}
    data["stations"].sort(key=lambda s: order.get(s["icao"], len(order)))
    with gzip.open(path, "wt", encoding="utf-8") as f:
        json.dump(data, f, ensure_ascii=False, separators=(",", ":"))


def main():
    parser = argparse.ArgumentParser(description=__doc__.split("\n\n")[0])
    parser.add_argument("--periods", default=",".join(PERIODS), help="winter,summer,october")
    parser.add_argument("--stations", default="", help="ICAO list; empty for all 39")
    parser.add_argument("--out", default=str(OUT), help="the directory of the files")
    parser.add_argument("--fresh", action="store_true", help="download again what the files have")
    args = parser.parse_args()

    req = requests_of_the_app()
    wanted = [s for s in STATIONS if not args.stations or s[0] in args.stations.split(",")]
    budget = Budget()
    out_dir = Path(args.out)
    out_dir.mkdir(parents=True, exist_ok=True)

    for key in args.periods.split(","):
        start, end = PERIODS[key]
        first = (dt.date.fromisoformat(start) - dt.timedelta(days=DAYS_BEFORE)).isoformat()
        last = (dt.date.fromisoformat(end) + dt.timedelta(days=DAYS_AFTER)).isoformat()
        path = out_dir / f"daybrief-{start}-{end}.json.gz"
        data = None
        if path.exists() and not args.fresh:
            with gzip.open(path, "rt", encoding="utf-8") as f:
                data = json.load(f)
            if data.get("request") != req:
                print(f"{path.name}: the app's request has changed since; downloading again")
                data = None
        if data is None:
            data = {"period": key, "start": start, "end": end, "first": first, "last": last,
                    "forecast_api": FORECAST_API, "air_api": AIR_API, "request": req,
                    "stations": [], "failed": []}
        have = {s["icao"] for s in data["stations"]}
        todo = [s for s in wanted if s[0] not in have]
        print(f"{key} {first}..{last}: {len(todo)} stazioni da chiedere, {len(have)} gia' nel file")
        changed = False
        for station in todo:
            try:
                record = fetch_station(station, first, last, req, budget)
            except NoData as error:
                print(f"   {station[0]}: nessun dato ({error})")
                data["failed"].append({"icao": station[0], "error": str(error)})
                changed = True
                continue
            data["stations"].append(record)
            data["failed"] = [f for f in data["failed"] if f["icao"] != station[0]]
            hours = len(record["forecast"]["hourly"]["time"])
            print(f"   {station[0]} {station[1]}: {hours} ore, "
                  f"testimoni {'si' if record.get('witnesses') else 'no'}, "
                  f"aria {'si' if record.get('air') else 'no'} ({budget.total:.0f} chiamate finora)")
            # Written after every station: a run cut short by the runner's clock keeps what it
            # has, and the next one completes it.
            save(path, data)
        if changed:
            save(path, data)
            print(f"   scritto {path} ({path.stat().st_size / 1e6:.1f} MB)")
    print(f"in tutto {budget.total:.0f} chiamate")
    return 0


if __name__ == "__main__":
    sys.exit(main())
