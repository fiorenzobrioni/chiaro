#!/usr/bin/env python3
"""Il radar della Protezione Civile, visto dalla sonda (27 dic 2026).

L'app legge l'ultima immagine SRI a pezzi (`RadarSource`, `RadarImage`) e tace su qualunque cosa non
riconosca: se il file o il servizio cambiano, il radar sparisce da tutti i telefoni senza un errore. La sonda
rifa' la stessa strada e lo dice: l'ultima immagine e la sua eta', l'indirizzo, la lettura per intervalli
di byte, e le voci del GeoTIFF da cui dipendono la riga e la colonna di un luogo. E, per l'ultima ora in
movimento (`RadarSource.hour`), che l'immagine di un'ora prima ci sia ancora e che il nome del file dica la sua ora:
a chi chiede un'ora che non c'e' il servizio da' quella prima, senza un errore.

E la riserva (`RadarTiles`, 29 dic 2026): i file del sito della piattaforma, che l'app legge quando il servizio non risponde e che nessuna
documentazione descrive. Si guarda quello dell'Italia centrale: che ci sia, di quando e', e che sia ancora un WebP senza perdita di 256 per 256.
Che il rosso valga 0-100 mm/h lo dice il codice del sito, e qui non si vede: a confermarlo e' il confronto con l'immagine del servizio
(`RainSceneTest`).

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
#: I file del sito e quello dell'Italia centrale, come li chiede `RadarTiles`.
SITE = "https://s3-prod-dpc-radar-webp-cache.s3.eu-south-1.amazonaws.com"
SITE_TILE = "7/68/47"
#: Cio' che `RadarImage.of` pretende: tag -> valore.
EXPECTED = {256: 1200, 257: 1400, 258: 32, 259: 5, 277: 1, 278: 1, 339: 3}
SCALE, TIE, CENTRE = (1000.0, 1000.0), (-600000.0, 650000.0), (12.5, 42.0)


def _get(url, headers, body=None):
    request = urllib.request.Request(url, data=body, headers=headers)
    with urllib.request.urlopen(request, timeout=40) as response:
        return response.status, response.read()


def probe():
    """Quel che rispondono oggi il servizio e, a parte, i file del sito (`site`); `error` se non risponde o non si legge."""
    return {**_probe_service(), "site": probe_site()}


def _probe_service():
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


def probe_site():
    """Il file piu' recente del sito, cercato all'indietro dall'orologio come fa l'app, o `error`."""
    now = dt.datetime.now(dt.timezone.utc)
    newest = now - dt.timedelta(minutes=8)
    newest -= dt.timedelta(minutes=newest.minute % 5, seconds=newest.second, microseconds=newest.microsecond)
    why = "nessuna immagine"
    for back in range(6):
        at = newest - dt.timedelta(minutes=5 * back)
        try:
            _, data = _get(f"{SITE}/SRI/{at:%Y/%m/%d/%H%M}/{SITE_TILE}/sri.webp", {"User-Agent": HEADERS["User-Agent"]})
        except OSError as error:
            why = f"{type(error).__name__}: {error}"
            continue
        lossless = data[:4] == b"RIFF" and data[8:16] == b"WEBPVP8L" and data[20] == 0x2F
        size = struct.unpack("<I", data[21:25])[0] if lossless else 0
        return {"stamp": at.isoformat(), "age_minutes": round((now - at).total_seconds() / 60), "bytes": len(data), "lossless": lossless,
                "side": [(size & 0x3FFF) + 1, (size >> 14 & 0x3FFF) + 1] if lossless else None}
    return {"error": why}


def trips(result):
    """I motivi per cui la sonda deve fallire: il servizio e la sua riserva."""
    return _trips_service(result) + _trips_site(result["site"])


def _trips_site(site):
    if "error" in site:
        return [f"radar, i file del sito: {site['error']}"]
    if not site["lossless"] or site["side"] != [256, 256]:
        return [f"radar, i file del sito: non e' piu' un WebP senza perdita di 256 per 256 ({site})"]
    return []


def _trips_service(result):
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
    site = result["site"]
    reserve = f"; i file del sito: {site['error'] if 'error' in site else str(site['age_minutes']) + ' minuti fa'}"
    if "error" in result:
        return f"Radar DPC: {result['error']}{reserve}"
    return f"Radar DPC: immagine di {result['age_minutes']} minuti fa, {result['directory_bytes']} byte di indice{reserve}"


if __name__ == "__main__":
    answer = probe()
    print(line(answer))
    problems = trips(answer)
    print("\n".join(problems) or "a posto")
    sys.exit(1 if problems else 0)
