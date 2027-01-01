#!/usr/bin/env python3
"""Il radar del resto d'Europa, visto dalla sonda (31 dic 2026).

L'app legge la pioggia di EUMETNET OPERA a pezzi (`OperaSource`, `OperaImage`) da due magazzini, il primo di EUMETSAT e la riserva di ECMWF, e
tace su qualunque cosa non riconosca. La sonda rifa' la stessa strada su tutti e due: l'ultima immagine e la sua eta', la lettura per
intervalli di byte, le voci del GeoTIFF da cui dipendono la riga e la colonna di un luogo, e un riquadro che si apre ancora e distingue
l'asciutto (NaN) da quel che nessun radar vede. Un magazzino solo che manca si dice e non fa scattare niente: e' per questo che sono due.

Solo libreria standard. Da solo stampa il rapporto e esce con 1 se la sentinella scatta.

    python tools/probe_opera.py
"""

import datetime as dt
import math
import struct
import sys
import urllib.error
import urllib.request
import zlib

STORES = {"EUMETSAT": "https://s3.r1.cloud.eumetsat.int/openradar-24h",
          "ECMWF": "https://object-store.os-api.cci1.ecmwf.int/openradar-24h-backup"}
FILE = "{0:%Y/%m/%d}/OPERA/COMP/OPERA@{0:%Y%m%dT%H%M}@0@RATE.tiff"
HEADER, TILE, TILES = 6144, 512, 20
#: Cio' che `OperaImage.of` pretende: tag -> valore.
EXPECTED = {256: 1900, 257: 2200, 258: 32, 259: 8, 277: 2, 322: 512, 323: 512, 339: 3}
SCALE, PLANE = (2000.0, 2000.0), (55.0, 10.0, 1950000.0, -2100000.0)
#: Oltre, il canale e' fermo: un'immagine ogni quarto d'ora, fuori dopo tredici minuti.
MAX_AGE_MINUTES = 120


def _get(url, first, last):
    request = urllib.request.Request(url, headers={"User-Agent": "weather-radar-format-check/1.0", "Range": f"bytes={first}-{last}"})
    with urllib.request.urlopen(request, timeout=40) as response:
        return response.status, response.read()


def probe():
    """Quel che risponde oggi ogni magazzino, per nome; `error` dove non risponde o non si legge."""
    return {name: _probe(store) for name, store in STORES.items()}


def _probe(store):
    now = dt.datetime.now(dt.timezone.utc)
    newest = now - dt.timedelta(minutes=13)
    newest -= dt.timedelta(minutes=newest.minute % 15, seconds=newest.second, microseconds=newest.microsecond)
    why = "nessuna immagine nelle ultime due ore"
    for back in range(8):
        at = newest - dt.timedelta(minutes=15 * back)
        url = f"{store}/{FILE.format(at)}"
        try:
            status, head = _get(url, 0, HEADER - 1)
            return {"stamp": at.isoformat(), "age_minutes": round((now - at).total_seconds() / 60), "partial": status == 206, **_read(url, head)}
        except urllib.error.HTTPError as error:
            if error.code != 404:
                return {"error": f"HTTP {error.code}"}
        except (OSError, ValueError, KeyError, IndexError, struct.error, zlib.error) as error:
            return {"error": f"{type(error).__name__}: {error}"}
    return {"error": why}


def _read(url, head):
    if head[:4] != b"II*\0":
        raise ValueError(f"non e' il TIFF di sempre ({head[:4]!r})")
    at, tags = struct.unpack("<I", head[4:8])[0], {}
    for i in range(struct.unpack("<H", head[at:at + 2])[0]):
        tag, kind, count, value = struct.unpack("<HHII", head[at + 2 + i * 12:at + 14 + i * 12])
        tags[tag] = (value & 0xFFFF if kind == 3 else value, count)

    def table(tag, kind, count):
        begin = tags[tag][0]
        return struct.unpack(f"<{count}{kind}", head[begin:begin + count * struct.calcsize(kind)])
    offsets, sizes = table(324, "I", tags[324][1]), table(325, "I", tags[325][1])
    # Il riquadro in mezzo all'Europa: aperto per intero, che la compressione sia ancora quella.
    middle = 10
    raw = zlib.decompress(_get(url, offsets[middle], offsets[middle] + sizes[middle] - 1)[1])
    rain = [v for v, _ in struct.iter_unpack("<2f", raw)]
    return {"tags": {str(t): tags.get(t, (None,))[0] for t in EXPECTED}, "tiles": len(offsets), "scale": table(33550, "d", 2), "plane": table(34736, "d", 4),
            "tile_bytes": len(raw), "dry": sum(math.isnan(v) for v in rain), "not_covered": sum(v < -9e6 for v in rain),
            "odd": sum(-9e6 <= v < 0 or v > 1e5 for v in rain)}


def _wrong(name, found):
    if "error" in found:
        return [f"radar OPERA, {name}: {found['error']}"]
    out = [f"radar OPERA, {name}: il tag {tag} vale {found['tags'][str(tag)]}, l'app si aspetta {value}"
           for tag, value in EXPECTED.items() if found["tags"][str(tag)] != value]
    if (tuple(found["scale"]), tuple(found["plane"]), found["tiles"]) != (SCALE, PLANE, TILES):
        out.append(f"radar OPERA, {name}: la griglia o la proiezione sono cambiate")
    if not found["partial"]:
        out.append(f"radar OPERA, {name}: il file non si legge piu' a pezzi")
    if found["tile_bytes"] != TILE * TILE * 8 or found["odd"]:
        out.append(f"radar OPERA, {name}: un riquadro non ha piu' i valori di sempre")
    if not found["dry"]:
        out.append(f"radar OPERA, {name}: nessun quadrato asciutto in mezzo all'Europa, forse l'asciutto si scrive in un altro modo")
    if found["age_minutes"] > MAX_AGE_MINUTES:
        out.append(f"radar OPERA, {name}: l'ultima immagine ha {found['age_minutes']} minuti")
    return out


def trips(result):
    """I motivi per cui la sonda deve fallire: una forma cambiata ovunque sia, un silenzio solo se e' di tutti e due."""
    wrong = {name: _wrong(name, found) for name, found in result.items()}
    if all(wrong.values()):
        return [reason for reasons in wrong.values() for reason in reasons]
    return [reason for name, reasons in wrong.items() if "error" not in result[name] for reason in reasons if "minuti" not in reason]


def line(result):
    return "Radar OPERA: " + "; ".join(
        f"{name} {found['error'] if 'error' in found else str(found['age_minutes']) + ' minuti fa'}" for name, found in result.items())


if __name__ == "__main__":
    answer = probe()
    print(line(answer))
    problems = trips(answer)
    print("\n".join(problems) or "a posto")
    sys.exit(1 if problems else 0)
