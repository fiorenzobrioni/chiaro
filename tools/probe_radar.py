#!/usr/bin/env python3
"""Il radar della Protezione Civile, visto dalla sonda (27 dic 2026).

L'app legge l'ultima immagine SRI a pezzi (`RadarSource`, `RadarImage`) e tace su qualunque cosa non
riconosca: se il file o il servizio cambiano, il radar sparisce da tutti i telefoni senza un errore. La sonda
rifa' la stessa strada e lo dice: l'ultima immagine e la sua eta', l'indirizzo, la lettura per intervalli
di byte, e le voci del GeoTIFF da cui dipendono la riga e la colonna di un luogo. E, per l'ultima ora in
movimento (`RadarSource.hour`), che l'immagine di un'ora prima ci sia ancora e che il nome del file dica la sua ora:
a chi chiede un'ora che non c'e' il servizio da' quella prima, senza un errore.

Solo libreria standard. Da solo stampa il rapporto e esce con 1 se la sentinella scatta.

    python tools/probe_radar.py
"""

import datetime as dt
import json
import struct
import sys
import urllib.request

API = "https://radar-api.protezionecivile.it"
HEADERS = {"User-Agent": "weather-radar-format-check/1.0", "Origin": "https://radar.protezionecivile.it"}
#: Oltre, il canale e' fermo: un'immagine ogni cinque minuti, fuori dopo una decina.
MAX_AGE_MINUTES = 120
#: Cio' che `RadarImage.of` pretende: tag -> valore.
EXPECTED = {256: 1200, 257: 1400, 258: 32, 259: 5, 277: 1, 278: 1, 339: 3}
SCALE, TIE, CENTRE = (1000.0, 1000.0), (-600000.0, 650000.0), (12.5, 42.0)


def _get(url, headers, body=None):
    request = urllib.request.Request(url, data=body, headers=headers)
    with urllib.request.urlopen(request, timeout=40) as response:
        return response.status, response.read()


def probe():
    """Quel che il servizio risponde oggi; `error` se non risponde o non si legge."""
    try:
        stamp = json.loads(_get(f"{API}/findLastProductByType?type=SRI", HEADERS)[1])["lastProducts"][0]["time"]
        body = json.dumps({"productType": "SRI", "productDate": stamp}).encode()
        url = json.loads(_get(f"{API}/downloadProduct", {**HEADERS, "Content-Type": "application/json"}, body)[1])["url"]
        agent = {"User-Agent": HEADERS["User-Agent"]}
        status, head = _get(url, {**agent, "Range": "bytes=0-7"})
        if status != 206 or head[:4] != b"II*\0":
            return {"error": f"l'immagine non si legge a pezzi (HTTP {status}, {head[:4]!r})"}
        at = struct.unpack("<I", head[4:8])[0]
        tail = _get(url, {**agent, "Range": f"bytes={at}-"})[1]
        tags = {}
        for i in range(struct.unpack("<H", tail[:2])[0]):
            tag, kind, count, value = struct.unpack("<HHII", tail[2 + i * 12:14 + i * 12])
            tags[tag] = (value & 0xFFFF if kind == 3 else value, count)

        def doubles(tag, first, count):
            begin = tags[tag][0] - at + first * 8
            return struct.unpack(f"<{count}d", tail[begin:begin + count * 8])

        before = dt.datetime.fromtimestamp(stamp / 1000 - 3600, dt.timezone.utc)
        body = json.dumps({"productType": "SRI", "productDate": stamp - 3_600_000}).encode()
        key = json.loads(_get(f"{API}/downloadProduct", {**HEADERS, "Content-Type": "application/json"}, body)[1]).get("key", "")
        plane = {"scale": doubles(33550, 0, 2), "tie": doubles(33922, 3, 2), "centre": doubles(34736, 0, 2)}
    except (OSError, ValueError, KeyError, IndexError, TypeError, struct.error) as error:
        return {"error": f"{type(error).__name__}: {error}"}
    now = dt.datetime.now(dt.timezone.utc).timestamp()
    return {"stamp": dt.datetime.fromtimestamp(stamp / 1000, dt.timezone.utc).isoformat(), "age_minutes": round(now / 60 - stamp / 60000),
            "directory_bytes": len(tail), "tags": {str(t): tags.get(t, (None,))[0] for t in EXPECTED}, "strips": tags.get(273, (0, 0))[1],
            "hour_before": {"key": key, "is_its_own": before.strftime("%d-%m-%Y-%H-%M") in key}, **plane}


def trips(result):
    """I motivi per cui la sonda deve fallire."""
    if "error" in result:
        return [f"radar: {result['error']}"]
    found = [f"radar: il tag {tag} vale {result['tags'][str(tag)]}, l'app si aspetta {value}"
             for tag, value in EXPECTED.items() if result["tags"][str(tag)] != value]
    if (tuple(result["scale"]), tuple(result["tie"]), tuple(result["centre"])) != (SCALE, TIE, CENTRE) or result["strips"] != 1400:
        found.append("radar: la griglia o la proiezione sono cambiate")
    if not result["hour_before"]["is_its_own"]:
        found.append(f"radar: l'immagine di un'ora prima si chiama {result['hour_before']['key']!r}, e non dice la sua ora")
    if result["age_minutes"] > MAX_AGE_MINUTES:
        found.append(f"radar: l'ultima immagine ha {result['age_minutes']} minuti")
    return found


def line(result):
    if "error" in result:
        return f"Radar DPC: {result['error']}"
    return f"Radar DPC: immagine di {result['age_minutes']} minuti fa, {result['directory_bytes']} byte di indice"


if __name__ == "__main__":
    answer = probe()
    print(line(answer))
    problems = trips(answer)
    print("\n".join(problems) or "a posto")
    sys.exit(1 if problems else 0)
