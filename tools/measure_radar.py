#!/usr/bin/env python3
"""Il radar della Protezione Civile contro i METAR e l'ora del modello (PLANNING, Fase 22, 22.1).

La domanda: su «sta piovendo adesso, qui?», detto dal METAR dell'aeroporto, il radar sbaglia
meno dell'ora di `best_match`? Per rispondere, lo strumento scarica per lo stesso periodo passato:

- **il radar**: il prodotto SRI (Surface Rainfall Intensity, mm/h) del mosaico nazionale della
  Protezione Civile (Radar-DPC, licenza CC BY-SA 4.0), dall'API documentata
  (`dpc-radar.readthedocs.io`): `downloadProduct` da' un indirizzo S3 firmato per l'immagine di
  quei cinque minuti, e il GeoTIFF si legge qui, con un lettore TIFF e LZW di libreria standard.
  Per ogni immagine e aeroporto si tengono i valori del quadrato di 21x21 km intorno al punto:
  solo i pixel sopra zero, piu' quanti sono fuori copertura, cosi' soglie e intorni si
  riprovano senza riscaricare. Le immagini sono quelle dei minuti dei METAR (in Italia 20 e 50,
  letti dal file dei METAR, non ricordati), tutte quelle che l'archivio ha ancora;
- **i METAR** dei 13 aeroporti italiani di `measure_against_metar.py` (i primi tredici di
  `STATIONS`), dall'archivio dell'Iowa Environmental Mesonet;
- **l'ora del modello**: quel che `best_match` aveva previsto per quelle ore
  (`historical-forecast-api` di Open-Meteo: precipitazione, neve, rovesci, codice) e la
  probabilita' di precipitazione, piu' il quarto d'ora che l'hero legge oggi, se l'archivio lo
  conserva.

Due file grezzi in `tools/measurements`: `radar-<inizio>-<fine>.json.gz` (il radar) e
`radar-metar-<inizio>-<fine>.json.gz` (i METAR e il modello). L'analisi
(`tools/analyze_radar.py`) si fa dopo, sui file. Lo strumento serve solo a misurare: nessun dato
del radar entra nell'app.

Le regole della fonte: una richiesta al secondo all'API, un nome di client generico, nessun dato
personale. Se l'API risponde «Access Denied» (403) **non si aggira**: lo strumento si ferma e lo
dice, e lo scaricamento del radar si fa dal PC del committente con lo stesso comando.

Peso in chiamate a Open-Meteo (CLAUDE.md, «Free and without a key is a constraint»): una
richiesta pesa una chiamata ogni dieci variabili e una ogni due settimane. Per aeroporto, su
29 settimane: l'ora (4 variabili) 14,6 chiamate, la probabilita' 14,6, il quarto d'ora 14,6;
circa 570 per i 13 aeroporti. Da un container l'indirizzo e' condiviso e risponde 429: il
modello lo aggiunge allora il workflow `Measure radar` su un runner (`--add-model`).

Solo libreria standard di Python 3.8+.

    python tools/measure_radar.py --archive                      # quanto indietro va l'archivio
    python tools/measure_radar.py --verify                       # la griglia contro GetFeatureInfo
    python tools/measure_radar.py                                # tutto l'archivio fino a ieri
    python tools/measure_radar.py --start 2026-05-15 --end 2026-12-04 --resume
    python tools/measure_radar.py --start 2026-05-15 --end 2026-12-04 --add-model
"""

import argparse
import concurrent.futures
import datetime as dt
import gzip
from http.client import IncompleteRead
import json
import math
import os
import struct
import sys
import threading
import time
import urllib.error
import urllib.parse
import urllib.request

import measure_against_metar as mam

API = "https://radar-api.protezionecivile.it"
WMTS = "https://radar-geowebcache.protezionecivile.it/service/wmts"
PRODUCT = "SRI"
# A generic client name and nothing about who runs it (PLANNING, 22.1).
USER_AGENT = "radar-measure/1"
API_PAUSE_S = 1.0

# The thirteen Italian airports, Linate to Catania.
STATIONS = mam.STATIONS[:13]
# Half the side of the square kept around each airport: 21 x 21 pixels of 1 km.
HALF = 10

# The grid of the mosaic, as the GeoTIFF's own tags give it (read on 5 Dec 2026 from
# SRI/02-12-2026-18-25.tif): transverse Mercator on WGS84 (GeoKeys 3080, 3081: origin
# 12.5 E, 42 N), scale factor 1, no false easting or northing; pixel 1 km (tag 33550), the upper
# left corner of pixel (0, 0) at x -600 000, y 650 000 (tag 33922, PixelIsArea), 1200 x 1400.
LON0, LAT0 = 12.5, 42.0
X0, Y0, STEP = -600000.0, 650000.0, 1000.0
WIDTH, HEIGHT = 1200, 1400
NODATA = -9999.0

# Best_match's hour, as the state engine reads it (docs/STATES.md): the amount, the snow, the
# showers and the code. The weight is in the module's docstring.
MODEL_HOURLY = ["precipitation", "snowfall", "showers", "weather_code"]
METAR_FIELDS = ["wxcodes", "vsby", "tmpf", "dwpf"]


class Refused(Exception):
    """The API's 403: the address is refused. Not to be worked around (PLANNING, 22.1)."""


class NoImage(Exception):
    """The archive has no image for that time: `downloadProduct` answers 500 with S3's own
    error («HeadObject operation: Forbidden», 5 Dec 2026, for any day before mid-May)."""


# ------------------------------------------------------------------------------- la griglia

def tm_forward(lat, lon):
    """Geographic WGS84 to the mosaic's transverse Mercator, in metres from its origin
    (Krüger's series to the third order: millimetres within 10 degrees of the meridian)."""
    a, f = 6378137.0, 1 / 298.257223563
    n = f / (2 - f)
    big_a = a / (1 + n) * (1 + n * n / 4 + n ** 4 / 64)
    alpha = (n / 2 - 2 * n * n / 3 + 5 * n ** 3 / 16,
             13 * n * n / 48 - 3 * n ** 3 / 5,
             61 * n ** 3 / 240)
    k = 2 * math.sqrt(n) / (1 + n)

    def xi_eta(phi, dlam):
        t = math.sinh(math.atanh(math.sin(phi)) - k * math.atanh(k * math.sin(phi)))
        xi = math.atan2(t, math.cos(dlam))
        eta = math.atanh(math.sin(dlam) / math.sqrt(1 + t * t))
        e = eta + sum(al * math.cos(2 * j * xi) * math.sinh(2 * j * eta) for j, al in enumerate(alpha, 1))
        nn = xi + sum(al * math.sin(2 * j * xi) * math.cosh(2 * j * eta) for j, al in enumerate(alpha, 1))
        return big_a * e, big_a * nn

    x, y = xi_eta(math.radians(lat), math.radians(lon - LON0))
    _, y0 = xi_eta(math.radians(LAT0), 0.0)
    return x, y - y0


def pixel_of(lat, lon):
    """The (column, row) of the pixel that holds the point, and its fractional position."""
    x, y = tm_forward(lat, lon)
    fc, fr = (x - X0) / STEP, (Y0 - y) / STEP
    return int(math.floor(fc)), int(math.floor(fr)), fc, fr


# ------------------------------------------------------------------------- il lettore TIFF

def lzw_decode(data):
    """TIFF's LZW: MSB first, codes of 9 to 12 bits, the width growing one code early."""
    out = bytearray()
    table = [bytes([i]) for i in range(256)] + [b"", b""]
    width, bits, nbits, pos, prev = 9, 0, 0, 0, None
    size = len(data)
    while True:
        while nbits < width:
            if pos >= size:
                return bytes(out)
            bits = (bits << 8) | data[pos]
            pos += 1
            nbits += 8
        nbits -= width
        code = (bits >> nbits) & ((1 << width) - 1)
        if code == 256:
            table = table[:258]
            width, prev = 9, None
            continue
        if code == 257:
            return bytes(out)
        if prev is None:
            entry = table[code]
        else:
            if code < len(table):
                entry = table[code]
                table.append(prev + entry[:1])
            else:
                entry = prev + prev[:1]
                table.append(entry)
        out += entry
        prev = entry
        if len(table) + 1 >= (1 << width) and width < 12:
            width += 1


class Tiff:
    """The strips of one GeoTIFF of the mosaic: little-endian, float32, one row a strip, LZW,
    with or without the horizontal predictor (tag 317; absent in the files read on 5 Dec 2026)."""

    TYPES = {1: (1, "B"), 2: (1, "s"), 3: (2, "H"), 4: (4, "I"), 5: (8, "II"), 11: (4, "f"),
             12: (8, "d"), 16: (8, "Q")}

    def __init__(self, blob):
        if blob[:4] != b"II*\x00":
            raise ValueError(f"not a little-endian TIFF: {blob[:8]!r}")
        self.blob = blob
        off = struct.unpack_from("<I", blob, 4)[0]
        n = struct.unpack_from("<H", blob, off)[0]
        self.tags = {}
        for k in range(n):
            tag, typ, cnt, _ = struct.unpack_from("<HHII", blob, off + 2 + 12 * k)
            unit, fmt = self.TYPES[typ]
            size = unit * cnt
            at = off + 2 + 12 * k + 8
            if size > 4:
                at = struct.unpack_from("<I", blob, at)[0]
            raw = blob[at:at + size]
            self.tags[tag] = raw.rstrip(b"\0").decode("latin-1") if typ == 2 else \
                struct.unpack("<" + fmt * cnt, raw)
        w, h = self.tags[256][0], self.tags[257][0]
        if (w, h) != (WIDTH, HEIGHT) or self.tags[258][0] != 32 or self.tags[339][0] != 3:
            raise ValueError(f"unexpected raster {w}x{h}, {self.tags[258]} bits, format {self.tags.get(339)}")
        if self.tags.get(278, (1,))[0] != 1 or self.tags[259][0] not in (1, 5):
            raise ValueError(f"unexpected layout: rows per strip {self.tags.get(278)}, compression {self.tags[259]}")
        scale, tie = self.tags[33550], self.tags[33922]
        if (scale[0], scale[1], tie[3], tie[4]) != (STEP, STEP, X0, Y0):
            raise ValueError(f"the grid moved: step {scale}, tie point {tie}")
        self.offsets, self.counts = self.tags[273], self.tags[279]
        self.lzw = self.tags[259][0] == 5
        self.predictor = self.tags.get(317, (1,))[0]
        if self.predictor not in (1, 2, 3):
            raise ValueError(f"unknown predictor {self.predictor}")

    def row(self, r):
        raw = self.blob[self.offsets[r]:self.offsets[r] + self.counts[r]]
        data = lzw_decode(raw) if self.lzw else raw
        if self.predictor == 2:  # horizontal differencing on 32-bit words
            words = list(struct.unpack(f"<{WIDTH}I", data[:4 * WIDTH]))
            for i in range(1, WIDTH):
                words[i] = (words[i] + words[i - 1]) & 0xFFFFFFFF
            return struct.unpack(f"<{WIDTH}f", struct.pack(f"<{WIDTH}I", *words))
        if self.predictor == 3:  # floating point predictor: bytes differenced, then planar
            b = bytearray(data[:4 * WIDTH])
            for i in range(1, len(b)):
                b[i] = (b[i] + b[i - 1]) & 0xFF
            planes = [b[p * WIDTH:(p + 1) * WIDTH] for p in range(4)]
            # big-endian byte planes back to little-endian floats
            return struct.unpack(f"<{WIDTH}f", bytes(planes[3 - (i % 4)][i // 4] for i in range(4 * WIDTH)))
        return struct.unpack(f"<{WIDTH}f", data[:4 * WIDTH])


# ------------------------------------------------------------------------------- le chiamate

def http(url, body=None, attempts=6):
    """A GET (or a POST with a JSON body) with patience for the network, none for a refusal."""
    headers = {"User-Agent": USER_AGENT}
    data = None
    if body is not None:
        headers["Content-Type"] = "application/json"
        data = json.dumps(body).encode()
    request = urllib.request.Request(url, data=data, headers=headers)
    for attempt in range(attempts):
        try:
            with urllib.request.urlopen(request, timeout=60) as response:
                return response.read()
        except urllib.error.HTTPError as error:
            text = error.read()[:300].decode("utf-8", "replace")
            if error.code == 403 and "Access Denied" in text:
                raise Refused(f"{url.split('?')[0]}: 403 {text[:120]}") from None
            if "S3 error" in text:
                raise NoImage(text[:160]) from None
            if error.code in (400, 403, 404) or attempt == attempts - 1:
                raise
            wait = min(2 ** (attempt + 1), 60)
        except (urllib.error.URLError, IncompleteRead, TimeoutError, ConnectionError) as error:
            # a body cut short by S3 or the proxy (5 Dec 2026, a few in a thousand) is a network error
            if attempt == attempts - 1:
                raise
            wait = min(2 ** (attempt + 1), 60)
            print(f"   riprovo tra {wait} s ({error})", file=sys.stderr)
        time.sleep(wait)


class Pacer:
    """One request a second to the API, whatever the threads do."""

    def __init__(self, pause):
        self.pause, self.last, self.lock = pause, 0.0, threading.Lock()

    def wait(self):
        with self.lock:
            delay = self.last + self.pause - time.monotonic()
            if delay > 0:
                time.sleep(delay)
            self.last = time.monotonic()


PACER = Pacer(API_PAUSE_S)


def millis(at):
    return int(at.replace(tzinfo=dt.timezone.utc).timestamp() * 1000)


def last_image():
    PACER.wait()
    answer = json.loads(http(f"{API}/findLastProductByType?type={PRODUCT}"))
    ms = answer["lastProducts"][0]["time"]
    return dt.datetime.fromtimestamp(ms / 1000, dt.timezone.utc).replace(tzinfo=None)


def image_url(at):
    """The signed address of the image of [at], or None when the archive has no such image
    (the API answers an error that names S3's HeadObject, or no `url`)."""
    PACER.wait()
    try:
        answer = json.loads(http(f"{API}/downloadProduct",
                                 {"productType": PRODUCT, "productDate": millis(at)}))
    except NoImage:
        return None
    except urllib.error.HTTPError as error:
        if error.code in (400, 404):
            return None
        raise
    return answer.get("url")


def fetch_image(at):
    url = image_url(at)
    if url is None:
        return None
    return Tiff(http(url))


# ------------------------------------------------------------------------- quanto indietro

def archive_first(today=None):
    """The first day whose noon image the archive still gives: a bisection on days, from 400
    days back (5 Dec 2026: 205 days answered, 210 did not)."""
    today = today or dt.datetime.now(dt.timezone.utc).replace(tzinfo=None).date()

    def has(day):
        url = image_url(dt.datetime.combine(day, dt.time(12, 0)))
        print(f"   {day}: {'si' if url else 'no'}")
        return url is not None

    lo, hi = today - dt.timedelta(days=400), today - dt.timedelta(days=1)
    if has(lo):
        return lo
    while (hi - lo).days > 1:
        mid = lo + (hi - lo) / 2
        if has(mid):
            hi = mid
        else:
            lo = mid
    return hi


# -------------------------------------------------------------------------- i METAR, il modello

def metar_rows(icao, start, end):
    """The routine and special reports, only the fields the analysis reads."""
    import csv
    import io
    stop = end + dt.timedelta(days=1)
    params = [("station", icao)] + [("data", f) for f in METAR_FIELDS] + [
        ("year1", start.year), ("month1", start.month), ("day1", start.day),
        ("year2", stop.year), ("month2", stop.month), ("day2", stop.day),
        ("tz", "Etc/UTC"), ("format", "onlycomma"), ("latlon", "no"),
        ("missing", "null"), ("trace", "T"), ("direct", "no"),
        ("report_type", 3), ("report_type", 4),
    ]
    text = mam.get(f"{mam.METAR_API}?{urllib.parse.urlencode(params)}").decode("utf-8")
    return list(csv.DictReader(io.StringIO(text)))


def model_hours(lat, lon, start, end):
    query = urllib.parse.urlencode({
        "latitude": lat, "longitude": lon, "hourly": ",".join(MODEL_HOURLY),
        "start_date": start.isoformat(), "end_date": end.isoformat(), "timezone": "GMT",
    })
    return json.loads(mam.get(f"{mam.FORECAST_API}?{query}"))


def model_quarters(lat, lon, start, end):
    """The quarter of an hour the hero reads, if the archive keeps it: an answer of nulls says
    it does not."""
    query = urllib.parse.urlencode({
        "latitude": lat, "longitude": lon, "minutely_15": "precipitation",
        "start_date": start.isoformat(), "end_date": end.isoformat(), "timezone": "GMT",
    })
    return json.loads(mam.get(f"{mam.FORECAST_API}?{query}"))


def load(path):
    with gzip.open(path, "rt", encoding="utf-8") as f:
        return json.load(f)


def ground(path, start, end, with_model):
    """The METARs (Iowa answers a container) and, when asked, the model (Open-Meteo, which
    from a shared address may not): what is missing is added, what is there is kept."""
    data = load(path) if os.path.exists(path) else {
        "fetched_at_utc": dt.datetime.now(dt.timezone.utc).replace(tzinfo=None).isoformat(timespec="seconds"),
        "start": start.isoformat(), "end": end.isoformat(),
        "metar_api": mam.METAR_API, "forecast_api": mam.FORECAST_API,
        "model": "best_match", "hourly": MODEL_HOURLY, "stations": [],
    }
    by_icao = {st["icao"]: st for st in data["stations"]}
    for icao, name, lat, lon in STATIONS:
        st = by_icao.get(icao)
        if st is None:
            st = {"icao": icao, "name": name, "lat": lat, "lon": lon}
            data["stations"].append(st)
            by_icao[icao] = st
        changed = []
        if "metar" not in st:
            st["metar"] = metar_rows(icao, start, end)
            changed.append(f"{len(st['metar'])} METAR")
            time.sleep(3.0)
        if with_model:
            try:
                if "forecast" not in st:
                    st["forecast"] = model_hours(lat, lon, start, end)
                    changed.append("l'ora")
                    time.sleep(3.0)
                if "probability" not in st:
                    st["probability"] = mam.probability(lat, lon, start.isoformat(), end.isoformat())
                    changed.append("la probabilita'")
                    time.sleep(3.0)
                if "quarters" not in st:
                    st["quarters"] = model_quarters(lat, lon, start, end)
                    q = st["quarters"].get("minutely_15", {}).get("precipitation", [])
                    changed.append(f"il quarto d'ora ({sum(v is not None for v in q)} valori)")
                    time.sleep(3.0)
            except Exception as error:  # the METARs stay; the model is added by the next run
                print(f"   {icao} senza il modello: {error}")
        if changed:
            print(f"   {icao} {name:<24} " + ", ".join(changed))
            mam.write(path, data)
    missing = [st["icao"] for st in data["stations"] if with_model and "quarters" not in st]
    return data, missing


def metar_minutes(data):
    """The minutes of the routine reports, most frequent first: the radar is read at those."""
    import collections
    count = collections.Counter()
    for st in data["stations"]:
        for r in st["metar"]:
            count[r["valid"][-2:]] += 1
    total = sum(count.values())
    print("   minuti dei METAR: " + ", ".join(f":{m} {n / total:.0%}" for m, n in count.most_common(6)))
    return sorted(int(m) for m, n in count.most_common() if n >= total * 0.2)


# ------------------------------------------------------------------------------- il radar

def wettest_days(ground_data, count):
    """The [count] days with the most wet reports, a quarter in each of the Po valley's summer
    (May to September) and autumn and the rest of Italy's, so that the delay is measured where
    the gate is and on both kinds of rain: chosen by what the stations saw, never by what the
    radar or the model said."""
    import collections
    north = {"LIML", "LIMC", "LIME", "LIMF", "LIPX", "LIPE", "LIPZ"}
    tokens = ("DZ", "RA", "SN", "SG", "PL", "GR", "GS", "UP")
    wet = collections.defaultdict(collections.Counter)
    for st in ground_data["stations"]:
        for r in st["metar"]:
            wx = r.get("wxcodes") or ""
            if wx != "null" and any(p in t for t in wx.split() if not t.startswith(("VC", "RE")) for p in tokens):
                day = r["valid"][:10]
                wet[(st["icao"] in north, int(day[5:7]) <= 9)][day] += 1
    chosen = set()
    for group in sorted(wet):
        picked = 0
        for day, _ in wet[group].most_common():
            if picked >= count // 4:
                break
            if day not in chosen:
                chosen.add(day)
                picked += 1
    return sorted(dt.date.fromisoformat(d) for d in chosen)


def sample(tiff, where):
    """For each airport: the pixels of its square no radar sees, and the wet ones as
    [index, mm/h], the index running over the square by rows (0 is the north-west corner, the
    airport's pixel is HALF * (2 * HALF + 1) + HALF). The pixels not seen are a count when the
    square is all seen or all blind, and their indices when it is partly seen, so that an
    analysis can tell whether the airport's own neighbourhood is covered."""
    rows = {}
    out = []
    side = 2 * HALF + 1
    for col, row in where:
        blind, wet = [], []
        for dy in range(-HALF, HALF + 1):
            r = row + dy
            if r not in rows:
                rows[r] = tiff.row(r)
            values = rows[r]
            for dx in range(-HALF, HALF + 1):
                v = values[col + dx]
                index = (dy + HALF) * side + dx + HALF
                if v <= NODATA + 1 or v != v:
                    blind.append(index)
                elif v > 0:
                    wet.append([index, round(v, 3)])
        out.append([len(blind) if len(blind) in (0, side * side) else blind, wet])
    return out


def radar(path, start, end, minutes, resume, days=None):
    """The images of every day from [start] to [end] (or of [days] only) at [minutes] past
    each hour, sampled around the airports, into [path]."""
    where = []
    for icao, name, lat, lon in STATIONS:
        col, row, _, _ = pixel_of(lat, lon)
        where.append((col, row))
    data = load(path) if resume and os.path.exists(path) else {
        "fetched_at_utc": dt.datetime.now(dt.timezone.utc).replace(tzinfo=None).isoformat(timespec="seconds"),
        "start": start.isoformat(), "end": end.isoformat(), "api": API, "product": PRODUCT,
        "source": "Radar-DPC (Dipartimento della Protezione Civile), CC BY-SA 4.0",
        "grid": {"crs": "transverse Mercator WGS84, origin 42N 12.5E, k 1", "x0": X0, "y0": Y0,
                 "step_m": STEP, "width": WIDTH, "height": HEIGHT},
        "half": HALF, "minutes": minutes, "days": [d.isoformat() for d in days] if days else None,
        "stations": [{"icao": icao, "name": name, "lat": lat, "lon": lon, "col": c, "row": r}
                     for (icao, name, lat, lon), (c, r) in zip(STATIONS, where)],
        "images": {}, "missing": [],
    }
    done = set(data["images"]) | set(data["missing"])
    wanted = []
    every = days or [start + dt.timedelta(days=k) for k in range((end - start).days + 1)]
    for day in every:
        for hour in range(24):
            for minute in minutes:
                at = dt.datetime.combine(day, dt.time(hour, minute))
                if at.strftime("%Y-%m-%dT%H:%M") not in done:
                    wanted.append(at)
    print(f"Radar: {len(wanted)} immagini da scaricare ({len(done)} gia' nel file), ai minuti {minutes}")
    if not wanted:
        return data

    def work(at):
        url = image_url(at)
        if url is None:
            return at, None
        return at, sample(Tiff(http(url)), where)

    began, last_save, count = time.monotonic(), time.monotonic(), 0
    # The API is paced by PACER; the threads overlap the download from S3 and the reading.
    with concurrent.futures.ThreadPoolExecutor(max_workers=4) as pool:
        pending = set()
        queue = iter(wanted)
        exhausted = False
        while pending or not exhausted:
            while not exhausted and len(pending) < 8:
                try:
                    pending.add(pool.submit(work, next(queue)))
                except StopIteration:
                    exhausted = True
            finished, pending = concurrent.futures.wait(pending, return_when=concurrent.futures.FIRST_COMPLETED)
            for future in finished:
                try:
                    at, values = future.result()
                except Refused:
                    mam.write(path, data)
                    raise
                except Exception as error:  # not counted as missing: a --resume asks again
                    print(f"   errore, si riprende dopo: {error}", file=sys.stderr)
                    continue
                key = at.strftime("%Y-%m-%dT%H:%M")
                if values is None:
                    data["missing"].append(key)
                else:
                    data["images"][key] = values
                count += 1
            if time.monotonic() - last_save > 120:
                data["images"] = dict(sorted(data["images"].items()))
                mam.write(path, data)
                last_save = time.monotonic()
                rate = count / (time.monotonic() - began)
                print(f"   {len(data['images'])} immagini, {len(data['missing'])} mancanti, "
                      f"{rate:.2f}/s, ne restano {len(wanted) - count} (~{(len(wanted) - count) / rate / 60:.0f} min)",
                      flush=True)
    data["images"] = dict(sorted(data["images"].items()))
    data["missing"] = sorted(data["missing"])
    mam.write(path, data)
    return data


# ---------------------------------------------------------------------- la griglia verificata

def mercator_tile(lat, lon, zoom):
    """The WMTS tile of EPSG:900913 that holds the point, and the pixel inside it."""
    n = 256 * 2 ** zoom
    x = (lon + 180) / 360 * n
    y = (1 - math.log(math.tan(math.radians(lat)) + 1 / math.cos(math.radians(lat))) / math.pi) / 2 * n
    return int(y // 256), int(x // 256), int(x % 256), int(y % 256)


def feature_info(lat, lon, at, zoom=10):
    row, col, i, j = mercator_tile(lat, lon, zoom)
    query = urllib.parse.urlencode({
        "SERVICE": "WMTS", "REQUEST": "GetFeatureInfo", "VERSION": "1.0.0", "LAYER": "radar:sri",
        "STYLE": "", "TILEMATRIXSET": "EPSG:900913", "TILEMATRIX": f"EPSG:900913:{zoom}",
        "TILEROW": row, "TILECOL": col, "FORMAT": "image/png", "INFOFORMAT": "application/json",
        "I": i, "J": j, "TIME": at.strftime("%Y-%m-%dT%H:%M:00.000Z"),
    })
    PACER.wait()
    features = json.loads(http(f"{WMTS}?{query}")).get("features") or []
    return features[0]["properties"]["PALETTE_INDEX"] if features else None


def tm_inverse(x, y):
    """Back from the grid to latitude and longitude, by Newton on tm_forward (a few steps)."""
    lat, lon = LAT0 + y / 111000.0, LON0 + x / (111000.0 * math.cos(math.radians(LAT0)))
    for _ in range(8):
        fx, fy = tm_forward(lat, lon)
        d = 1e-4
        ax, ay = tm_forward(lat + d, lon)
        bx, by = tm_forward(lat, lon + d)
        j11, j12, j21, j22 = (ax - fx) / d, (bx - fx) / d, (ay - fy) / d, (by - fy) / d
        det = j11 * j22 - j12 * j21
        ex, ey = x - fx, y - fy
        lat += (j22 * ex - j12 * ey) / det
        lon += (-j21 * ex + j11 * ey) / det
    return lat, lon


def verify(per_axis=4, at=None):
    """The grid read from the tags against the tile service. The service does not answer a
    pixel's own value: it resamples (5 Dec 2026, 144 points of rain: 49% identical to the file's
    pixel, the rest a blend of its neighbours, 4.5 mm/h with a dry edge served as 1.9), so a
    comparison of values cannot place the grid closer than a kilometre or two. A sharp edge can:
    the border of the radars' coverage, -9999 next to 0. Straight stretches of it, vertical and
    horizontal, are crossed at steps of 0.2 pixel, and the service must switch from 0 to -9999
    within half a pixel of where the file does (5 Dec 2026: -0.4 to +0.4 in x, -0.2 to 0 in y,
    from Sardinia to Slovenia)."""
    import random
    at = at or (last_image() - dt.timedelta(minutes=30)).replace(second=0, microsecond=0)
    tiff = fetch_image(at)
    rows = {r: tiff.row(r) for r in range(HEIGHT)}

    def blind(c, r):
        return rows[r][c] <= NODATA + 1

    edges = {"x": [], "y": []}
    for r in range(100, HEIGHT - 100, 7):
        for c in range(100, WIDTH - 100):
            if all(not blind(c - 1, rr) and not blind(c, rr) and blind(c + 1, rr) and blind(c + 2, rr)
                   for rr in range(r - 2, r + 3)):
                edges["x"].append((c, r))
            if all(not blind(cc, r - 1) and not blind(cc, r) and blind(cc, r + 1) and blind(cc, r + 2)
                   for cc in range(c - 2, c + 3)):
                edges["y"].append((c, r))
    random.seed(at.toordinal())
    worst = 0.0
    print(f"Il confine della copertura, {at:%Y-%m-%d %H:%M} UTC: "
          f"{len(edges['x'])} tratti verticali, {len(edges['y'])} orizzontali")
    for axis in ("x", "y"):
        for c, r in random.sample(edges[axis], min(per_axis, len(edges[axis]))):
            marks = []
            for k in range(-10, 11):
                f = k / 5  # from the file's edge, in pixels
                if axis == "x":
                    x, y = X0 + (c + 1 + f) * STEP, Y0 - (r + 0.5) * STEP
                else:
                    x, y = X0 + (c + 0.5) * STEP, Y0 - (r + 1 + f) * STEP
                lat, lon = tm_inverse(x, y)
                s = feature_info(lat, lon, at)
                marks.append((f, "B" if s is not None and s <= NODATA + 1 else "0" if s == 0 else "?"))
            switch = [f + 0.1 for (f, a), (_, b) in zip(marks, marks[1:]) if a != b]
            off = max((abs(v) for v in switch), default=9.9)
            worst = max(worst, off if len(switch) == 1 else 9.9)
            print(f"   {axis} {lat:6.2f} {lon:6.2f}  {''.join(m for _, m in marks)}  "
                  f"cambia a {', '.join(f'{v:+.1f}' for v in switch)} px")
    print(f"\nLo scarto piu' grande: {worst:.1f} pixel" + (" (la griglia e' giusta)" if worst <= 0.6 else " (DA RIVEDERE)"))
    return 0 if worst <= 0.6 else 1


# ------------------------------------------------------------------------------------ main

def main():
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--start", type=dt.date.fromisoformat)
    parser.add_argument("--end", type=dt.date.fromisoformat)
    parser.add_argument("--resume", action="store_true",
                        help="tiene le immagini gia' nel file e scarica solo quelle che mancano")
    parser.add_argument("--archive", action="store_true", help="dice soltanto quanto indietro va l'archivio")
    parser.add_argument("--verify", action="store_true", help="verifica la griglia contro GetFeatureInfo")
    parser.add_argument("--add-model", action="store_true",
                        help="aggiunge al file dei METAR l'ora del modello che manca (per il runner)")
    parser.add_argument("--lag-days", type=int, metavar="N",
                        help="every image (ogni 5 minuti) of the N wettest days, for the radar's delay")
    parser.add_argument("--no-model", action="store_true",
                        help="non chiede il modello a Open-Meteo (da un indirizzo che risponde 429)")
    args = parser.parse_args()
    here = os.path.join(os.path.dirname(os.path.abspath(__file__)), "measurements")
    try:
        if args.verify:
            return verify()
        if args.archive or args.start is None:
            print("Quanto indietro va l'archivio:")
            first = archive_first()
            print(f"Il primo giorno nell'archivio: {first}")
            if args.archive:
                return 0
            args.start = first
        args.end = args.end or dt.datetime.now(dt.timezone.utc).replace(tzinfo=None).date() - dt.timedelta(days=1)
        period = f"{args.start}-{args.end}"
        metar_path = os.path.join(here, f"radar-metar-{period}.json.gz")
        radar_path = os.path.join(here, f"radar-{period}.json.gz")
        os.makedirs(here, exist_ok=True)
        print(f"METAR{'' if args.no_model else ' e modello'}, 13 aeroporti, dal {args.start} al {args.end}")
        ground_data, missing = ground(metar_path, args.start, args.end, not args.no_model)
        if args.add_model:
            print(f"Fatto: modello per {13 - len(missing)} aeroporti su 13, mancano {missing}")
            return 0 if not missing else 1
        if args.lag_days:
            days = wettest_days(ground_data, args.lag_days)
            print(f"Il ritardo: ogni immagine di {len(days)} giorni, {', '.join(d.isoformat() for d in days)}")
            lag_path = os.path.join(here, f"radar-lag-{period}.json.gz")
            data = radar(lag_path, args.start, args.end, list(range(0, 60, 5)), args.resume, days)
            print(f"\nFatto: {len(data['images'])} immagini, {len(data['missing'])} mancanti, {lag_path}")
            return 0
        minutes = metar_minutes(ground_data)
        data = radar(radar_path, args.start, args.end, minutes, args.resume)
        print(f"\nFatto: {len(data['images'])} immagini, {len(data['missing'])} mancanti, "
              f"{radar_path} ({os.path.getsize(radar_path) / 1024:.0f} KB)")
        if missing:
            print(f"Il modello manca per {missing}: --add-model da un indirizzo che Open-Meteo non limita.")
        return 0
    except Refused as error:
        print(f"\nL'API rifiuta questo indirizzo ({error}). Non si aggira: lo scaricamento del radar si "
              f"fa dal PC del committente, con lo stesso comando.", file=sys.stderr)
        return 2


if __name__ == "__main__":
    sys.exit(main())
