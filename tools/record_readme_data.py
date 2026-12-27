#!/usr/bin/env python3
"""I dati veri da cui sono disegnate le schermate del README (25 set 2026).

Le immagini di `docs/screenshots/` le disegnano i test `ReadmeScreenshots` di `:app`,
e le disegnano da **risposte vere**, non da numeri inventati per stare bene in foto:
Milano, registrata una volta con questo script e poi tenuta ferma in
`app/src/test/resources/readme/`, cosi' ogni rigenerazione disegna la stessa giornata
e un'immagine cambia solo quando cambia l'app.

Cosa registra, e da dove:

- `geocoding.json`: il geocoder di Open-Meteo in inglese, come lo interroga l'app su un
  telefono in inglese (il README e' in inglese: «Milan», «Lombardy»).
- `forecast.json`: la previsione, con **le stesse variabili che chiede l'app**. Le liste
  non sono copiate qui: sono lette da `OpenMeteoApis.kt` a ogni esecuzione, cosi' una
  variabile aggiunta all'app finisce anche nella registrazione successiva.
- `air-quality.json`: la qualita' dell'aria, stesse regole.
- `witnesses.json` (Fase 18.4, 23 nov 2026): gli stessi istanti dagli altri modelli che l'app
  chiede accanto alla previsione (`OpenMeteoWitnessApi`), con i suoi modelli e le sue variabili,
  letti dallo stesso file. Senza, la nebbia avrebbe un voto solo e il cielo non sarebbe la
  media dei tre modelli: le schermate non sarebbero quelle che un telefono mostra.
- `bulletin.xml`: l'ultimo bollettino di criticita' della Protezione Civile (il CAP dentro
  `latest_all.zip`), per la scheda degli avvisi ufficiali.
- `recording.json`: quando e' stata fatta la registrazione. E' l'«adesso» dei test: le
  schermate sono disegnate cinque minuti dopo, come le vedrebbe chi apre l'app subito
  dopo l'aggiornamento.

Si rilancia quando la registrazione non basta piu' (un campo nuovo che nessuna risposta
vecchia contiene), poi
`./gradlew :app:testDebugUnitTest --tests "*ReadmeScreenshots" -PupdateScreenshots`.

    python3 tools/record_readme_data.py

**Il giorno si sceglie, i dati no** (committente, 15 dic 2026). La registrazione del 23 nov
2026 era una mattina velata con la luna piena, e le immagini, vere, mostravano poco di quel
che l'app sa disegnare. Da allora il giorno e l'ora in cui si lancia questo script si
scelgono per quel che fanno vedere (una mattina serena, con una sera e una notte limpide);
quel che il fornitore risponde non si tocca mai. Tre cose da guardare prima di tenere una
registrazione:

- **quella principale si fa di mattina, prima delle 12**: l'immagine del riepilogo del
  mattino e' la notifica che il motore trova al momento della registrazione, dentro la
  finestra del riepilogo (6-12); lo script lo ricorda se e' piu' tardi;
- **l'aria**: il 14-15 dic 2026 il feed europeo della qualita' dell'aria ha servito 0 per
  ogni inquinante. L'app da allora lo riconosce e non disegna la scheda (`PLANNING.md`,
  «L'aria a zero: il feed vuoto non e' uno zero»): le immagini verrebbero senza l'aria e
  senza il polline; lo script lo dice se lo vede;
- **la registrazione principale e' anche la Milano di una trentina di test dell'app**
  (`MilanRecording`): rifarla e' un cambio a se', con tutti i test rilanciati.

**Le scene** (15 dic 2026). Un'immagine che e' di un altro momento, l'ora dorata, la pioggia,
non si disegna spostando l'orologio sulla registrazione del mattino, che a quell'ora porta
il suo «Aggiornato 6 ore fa»: si registra quel momento, in una cartella dentro quella
principale, e solo l'immagine che ne ha bisogno la legge.

    python3 tools/record_readme_data.py --scene golden

**La scena della pioggia** (committente, 27 dic 2026) e' della citta' in cui piove quel giorno, non per
forza Milano: `--place`, e il README dice quale. Con la previsione registra `radar.tif`, l'ultima
immagine del radar della Protezione Civile intera, com'e' servita (CC BY-SA 4.0): l'app ne legge solo le
righe che le servono, e il test gliele da' allo stesso modo.

    python3 tools/record_readme_data.py --scene rain --place Pisa
"""

import argparse
import io
import json
import re
import sys
import time
import urllib.error
import urllib.parse
import urllib.request
import zipfile
from datetime import datetime, timezone
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
APIS = ROOT / "core/data/src/main/kotlin/com/callbackdev/chiaro/data/remote/OpenMeteoApis.kt"
OUT = ROOT / "app/src/test/resources/readme"

PLACE = "Milan"
#: La scena che porta con se' l'immagine del radar.
RAIN = "rain"
LANGUAGE = "en"

RADAR = "https://radar-api.protezionecivile.it"
#: La piattaforma chiede la sua stessa origine in ogni richiesta (`RadarSource`).
RADAR_ORIGIN = "https://radar.protezionecivile.it"

DPC_LATEST = (
    "https://raw.githubusercontent.com/pcm-dpc/"
    "DPC-Bollettini-Criticita-Idrogeologica-Idraulica/master/files/all/latest_all.zip"
)


def kotlin_constants(source: str, interface: str) -> dict:
    """Le `const val X = "a" + "b"` dentro il companion di [interface], concatenate."""
    start = source.index(f"interface {interface}")
    nxt = source.find("\ninterface ", start + 1)
    body = source[start: nxt if nxt != -1 else len(source)]
    values = {}
    for match in re.finditer(r"const val (\w+) =", body):
        name = match.group(1)
        literals = []
        # The rest of the `=` line first (often empty), then the continuation lines;
        # comment lines between the literals are skipped, and the first line that does
        # not end with `+` closes the expression.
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
            values[name] = "".join(literals)
    return values


def get(url: str, params: dict | None = None, attempts: int = 3) -> bytes:
    """Una GET, ritentata sugli errori di rete: una registrazione a meta' e' peggio di niente."""
    if params:
        url = f"{url}?{urllib.parse.urlencode(params)}"
    request = urllib.request.Request(url, headers={"User-Agent": "chiaro-readme-recorder"})
    for attempt in range(1, attempts + 1):
        try:
            with urllib.request.urlopen(request, timeout=60) as response:
                return response.read()
        except urllib.error.URLError:
            if attempt == attempts:
                raise
            time.sleep(2 * attempt)
    raise AssertionError("unreachable")


def radar() -> tuple[bytes, datetime]:
    """L'ultima immagine del radar (prodotto SRI) e di quando e', per la stessa strada dell'app."""
    def ask(path: str, body: dict | None = None) -> dict:
        request = urllib.request.Request(
            f"{RADAR}/{path}", data=json.dumps(body).encode() if body else None,
            headers={"Origin": RADAR_ORIGIN, "Content-Type": "application/json", "User-Agent": "chiaro-readme-recorder"})
        with urllib.request.urlopen(request, timeout=60) as response:
            return json.loads(response.read())

    stamp = ask("findLastProductByType?type=SRI")["lastProducts"][0]["time"]
    url = ask("downloadProduct", {"productType": "SRI", "productDate": stamp})["url"]
    return get(url), datetime.fromtimestamp(stamp / 1000, timezone.utc)


def pretty(raw: bytes) -> str:
    return json.dumps(json.loads(raw), ensure_ascii=False, indent=1) + "\n"


def main() -> int:
    parser = argparse.ArgumentParser(description="Registra Milano per le immagini del README.")
    parser.add_argument(
        "--scene",
        metavar="NOME",
        help="registra una scena (una cartella dentro quella principale) invece della "
        "registrazione principale: golden, l'ora dorata del pieghevole; rain, la pioggia col radar",
    )
    parser.add_argument("--place", metavar="CITTA'", default=PLACE, help="la citta' di una scena, in inglese; senza, Milano")
    args = parser.parse_args()
    if args.scene is not None and not re.fullmatch(r"[a-z][a-z0-9-]*", args.scene):
        sys.exit("the scene's name is a folder's: lowercase letters, digits and dashes")
    if args.scene is None and args.place != PLACE:
        sys.exit("the main recording is Milan's, and some thirty tests read it: --place is a scene's")
    out = OUT / args.scene if args.scene else OUT

    source = APIS.read_text(encoding="utf-8")
    forecast_vars = kotlin_constants(source, "OpenMeteoForecastApi")
    air_vars = kotlin_constants(source, "OpenMeteoAirQualityApi")
    witness_vars = kotlin_constants(source, "OpenMeteoWitnessApi")
    for name in ("MODELS", "HOURLY_VARIABLES"):
        if name not in witness_vars:
            sys.exit(f"the witnesses' {name} not found in {APIS.name}")
    for name in ("CURRENT_VARIABLES", "HOURLY_VARIABLES", "DAILY_VARIABLES"):
        if name not in forecast_vars:
            sys.exit(f"{name} not found in {APIS.name}: has the file changed shape?")
    for name in ("CURRENT_VARIABLES", "HOURLY_VARIABLES"):
        if name not in air_vars:
            sys.exit(f"the air quality {name} not found in {APIS.name}")

    days = re.search(r"const val FORECAST_DAYS = (\d+)", source)
    pollen_days = re.search(r"const val POLLEN_DAYS = (\d+)", source)
    if days is None:
        sys.exit(f"FORECAST_DAYS not found in {APIS.name}")

    fetched_at = datetime.now(timezone.utc).replace(microsecond=0)

    geocoding = get(
        "https://geocoding-api.open-meteo.com/v1/search",
        {"name": args.place, "language": LANGUAGE, "count": 1, "format": "json"},
    )
    place = json.loads(geocoding)["results"][0]
    lat, lon = place["latitude"], place["longitude"]

    forecast = get(
        "https://api.open-meteo.com/v1/forecast",
        {
            "latitude": lat,
            "longitude": lon,
            "current": forecast_vars["CURRENT_VARIABLES"],
            "hourly": forecast_vars["HOURLY_VARIABLES"],
            "daily": forecast_vars["DAILY_VARIABLES"],
            "timezone": "auto",
            "forecast_days": int(days.group(1)),
        },
    )
    # The witnesses' request as the app sends it, the same forecast days and zone.
    witnesses = get(
        "https://api.open-meteo.com/v1/forecast",
        {
            "latitude": lat,
            "longitude": lon,
            "hourly": witness_vars["HOURLY_VARIABLES"],
            "models": witness_vars["MODELS"],
            "timezone": "auto",
            "forecast_days": int(days.group(1)),
        },
    )
    air = get(
        "https://air-quality-api.open-meteo.com/v1/air-quality",
        {
            "latitude": lat, "longitude": lon, "current": air_vars["CURRENT_VARIABLES"],
            "hourly": air_vars["HOURLY_VARIABLES"], "forecast_days": int(pollen_days.group(1)), "timezone": "auto",
        },
    )

    image, image_at = radar() if args.scene == RAIN else (None, None)

    with zipfile.ZipFile(io.BytesIO(get(DPC_LATEST))) as archive:
        caps = [n for n in archive.namelist() if re.fullmatch(r"(.*/)?Cap_\d{8}_\d{4}\.xml", n)]
        if not caps:
            sys.exit("no Cap_*.xml in the DPC archive")
        bulletin = archive.read(caps[0])

    out.mkdir(parents=True, exist_ok=True)
    (out / "geocoding.json").write_text(pretty(geocoding), encoding="utf-8")
    (out / "forecast.json").write_text(pretty(forecast), encoding="utf-8")
    (out / "air-quality.json").write_text(pretty(air), encoding="utf-8")
    (out / "witnesses.json").write_text(pretty(witnesses), encoding="utf-8")
    (out / "bulletin.xml").write_bytes(bulletin)
    if image is not None:
        (out / "radar.tif").write_bytes(image)
    moment = {} if image_at is None else {"radarAt": image_at.isoformat().replace("+00:00", "Z")}
    (out / "recording.json").write_text(
        json.dumps(
            {
                "fetchedAt": fetched_at.isoformat().replace("+00:00", "Z"),
                "place": place["name"],
                "bulletin": Path(caps[0]).name,
                **moment,
            },
            indent=1,
        )
        + "\n",
        encoding="utf-8",
    )
    current = json.loads(forecast)["current"]
    print(f"{place['name']} at {current['time']} ({json.loads(forecast)['timezone']}): "
          f"{current['temperature_2m']} °C, code {current['weather_code']}, "
          f"cloud {current['cloud_cover']}%; bulletin {Path(caps[0]).name}")
    print(f"written to {out.relative_to(ROOT).as_posix()}")

    # The two things a recording was found wrong for on 15 dic 2026: said, never decided here.
    air_now = json.loads(air).get("current", {})
    # The app's own test (`WeatherReportMapper.isEmptyFeed`): the carbon monoxide at 0 with an
    # index at 0.
    indices = [air_now.get(name) for name in ("us_aqi", "european_aqi")]
    if air_now.get("carbon_monoxide") == 0 and any(value == 0 for value in indices):
        print("WARNING: the air feed is empty (the carbon monoxide and an index at 0): the app "
              "reads it as no air, so the pictures would have no air tile, no pollen and no air "
              "line in the summary. Record again when the feed answers.", file=sys.stderr)
    if args.scene is None and int(current["time"][11:13]) >= 12:
        print("WARNING: the main recording is made before 12:00, inside the morning summary's "
              "window: with this one ReadmeScreenshots.notificationSummary fails.", file=sys.stderr)
    return 0


if __name__ == "__main__":
    sys.exit(main())
