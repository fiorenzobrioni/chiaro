#!/usr/bin/env python3
"""I livelli dell'Aeronautica Militare, visti dalla sonda (Fase 20, passo 20.5, 4 dic 2026).

L'app legge il feed italiano di MeteoAlarm (`AwarenessSource`) e **chiude sul sicuro**: una voce
che non sa leggere rende «non lette» le regioni, e la pagina lo dice. Resta quel che l'app non puo'
vedere da sola: il giorno che il feed cambia forma in un modo che il lettore accetta e legge male,
o che smette di rispondere su tutti i telefoni insieme. Questo modulo lo guarda una volta al mese
insieme alla sonda del provider (`probe_provider.py`, workflow `Probe provider`), accanto al
bollettino della Protezione Civile (`probe_dpc.py`), rifacendo in Python la lettura dell'app:

1. il feed Atom intero (`FEED_URL`, lo stesso di `AwarenessSource.FEED_URL`): deve essere un Atom
   con il suo `<updated>`;
2. ogni voce `Actual` e non `Cancel`: deve avere un `EMMA_ID` fra le venti regioni della tabella
   dell'app (`AwarenessAreas`, qui [AREAS]) e un CAP sullo stesso host del feed;
3. fino a [CAPS_TO_READ] CAP, uno per regione: ciascuno deve portare i parametri
   `awareness_level` e `awareness_type` con un numero che l'app conosce prima del primo punto e
   virgola, e un'area con l'`EMMA_ID` della sua voce. E' la regola dello spike dell'11 set 2026:
   livello e fenomeno si leggono solo da quei due numeri, mai dalla prosa di `cap:event`.

**Un feed senza voci e' una risposta**, non un guasto: nessuna regione ha un livello oggi.
**L'eta' di `<updated>` si scrive e non fa scattare niente**: il 4 dic 2026 si e' mosso anche a voci
ferme, ma non e' misurato se si muove in un giorno senza segnalazioni; la registrazione del 20.5
(`record_awareness.py`) lo dira', e allora potra' diventare una sentinella come l'eta' del
bollettino.

Le funzioni di lettura (`read_feed`, `read_cap`) le usano anche la registrazione e la sua analisi
(`record_awareness.py`, `analyze_awareness.py`): una lettura sola del formato, in Python.

Solo libreria standard di Python 3.9+. Da solo stampa il rapporto e esce con 1 se la sentinella
scatta; importato da `probe_provider.py` entra nel suo JSON (campo `awareness`) e nella sua
sentinella.

    python tools/probe_meteoalarm.py
"""

import datetime as dt
import sys
import time
import urllib.error
import urllib.parse
import urllib.request
import xml.etree.ElementTree as ET

FEED_URL = "https://feeds.meteoalarm.org/feeds/meteoalarm-legacy-atom-italy"
ATOM = "{http://www.w3.org/2005/Atom}"
CAP_IN_ATOM = "{urn:oasis:names:tc:emergency:cap:1.2}"
CAP_NS = "{urn:oasis:names:tc:emergency:cap:1.2}"

#: La tabella dell'app (`AwarenessAreas`): una regione, un `EMMA_ID`, esplicita e non dedotta.
AREAS = {
    "IT001": "Calabria", "IT002": "Trentino-Alto Adige", "IT003": "Lombardia",
    "IT004": "Valle d'Aosta", "IT005": "Piemonte", "IT006": "Veneto", "IT007": "Liguria",
    "IT008": "Emilia-Romagna", "IT009": "Toscana", "IT010": "Umbria", "IT011": "Marche",
    "IT012": "Lazio", "IT013": "Abruzzo", "IT014": "Molise", "IT015": "Puglia",
    "IT016": "Campania", "IT017": "Basilicata", "IT018": "Sicilia", "IT019": "Sardegna",
    "IT020": "Friuli-Venezia Giulia",
}

#: I numeri di `awareness_type` che l'app conosce (`AwarenessHazard`), con il loro nome.
HAZARDS = {
    1: "vento", 2: "neve e ghiaccio", 3: "temporali", 4: "nebbia", 5: "caldo intenso",
    6: "freddo intenso", 7: "mareggiate", 8: "incendi boschivi", 9: "valanghe",
    10: "pioggia", 12: "allagamenti", 13: "pioggia e allagamenti",
}

#: I numeri di `awareness_level`: 1 e' il verde, una risposta e non un errore.
LEVELS = {1: "verde", 2: "giallo", 3: "arancione", 4: "rosso"}

#: Un CAP per regione, al piu' tanti: la sonda guarda la forma, non conta le segnalazioni.
CAPS_TO_READ = 6

USER_AGENT = "chiaro-probe (+https://github.com/fiorenzobrioni/chiaro)"


def fetch(url, attempts=3):
    """Una richiesta con qualche ripetizione sui guasti passeggeri: (stato, corpo)."""
    req = urllib.request.Request(url, headers={"User-Agent": USER_AGENT})
    for attempt in range(attempts):
        try:
            with urllib.request.urlopen(req, timeout=60) as r:
                return r.status, r.read()
        except urllib.error.HTTPError as e:
            if e.code in (429, 502, 503) and attempt < attempts - 1:
                time.sleep(10 * (attempt + 1))
                continue
            return e.code, b""
        except (urllib.error.URLError, TimeoutError):
            if attempt < attempts - 1:
                time.sleep(5 * (attempt + 1))
                continue
            raise
    return None, b""


def number(value):
    """«2; yellow; Moderate» → 2: il numero prima del primo punto e virgola, e solo quello."""
    try:
        return int((value or "").split(";", 1)[0].strip())
    except ValueError:
        return None


def instant(text):
    """Un'ora del CAP o dell'Atom come datetime con fuso, o None."""
    if not text:
        return None
    try:
        return dt.datetime.fromisoformat(text.strip().replace("Z", "+00:00"))
    except ValueError:
        return None


def read_feed(body):
    """Il feed letto come lo legge l'app: il suo `<updated>`, i diritti, e ogni voce con area,
    identificatore, stato, tipo di messaggio, finestra, invio e indirizzo del CAP."""
    root = ET.fromstring(body)
    if root.tag != ATOM + "feed":
        raise ValueError("radice %s, non un feed Atom" % root.tag)
    entries = []
    for e in root.findall(ATOM + "entry"):
        area = None
        for g in e.findall(CAP_IN_ATOM + "geocode"):
            if (g.findtext("valueName") or g.findtext(ATOM + "valueName") or "").strip() == "EMMA_ID":
                area = (g.findtext("value") or g.findtext(ATOM + "value") or "").strip() or None
        cap_url = None
        for link in e.findall(ATOM + "link"):
            if link.get("type") == "application/cap+xml":
                cap_url = link.get("href")
        entries.append({
            "area": area,
            "identifier": (e.findtext(CAP_IN_ATOM + "identifier") or "").strip() or None,
            "status": (e.findtext(CAP_IN_ATOM + "status") or "").strip() or None,
            "msg_type": (e.findtext(CAP_IN_ATOM + "message_type") or "").strip() or None,
            "event": (e.findtext(CAP_IN_ATOM + "event") or "").strip() or None,
            "onset": (e.findtext(CAP_IN_ATOM + "onset") or "").strip() or None,
            "expires": (e.findtext(CAP_IN_ATOM + "expires") or "").strip() or None,
            "sent": (e.findtext(CAP_IN_ATOM + "sent") or "").strip() or None,
            "cap_url": cap_url,
        })
    return {
        "updated": (root.findtext(ATOM + "updated") or "").strip() or None,
        "rights": (root.findtext(ATOM + "rights") or "").strip() or None,
        "entries": entries,
    }


def live(entry, now):
    """Una voce che l'app legge: `Actual` (o senza stato), non `Cancel`, non scaduta."""
    if entry["status"] not in (None, "Actual"):
        return False
    if entry["msg_type"] == "Cancel":
        return False
    expires = instant(entry["expires"])
    return expires is None or expires > now


def read_cap(body):
    """Le segnalazioni di un CAP, una per blocco `info` e area, con i due numeri dei parametri:
    {identifier, sent, msg_type, notices: [{area, hazard, level, onset, expires, language}]}.
    Un blocco senza i due parametri, o con un numero che l'app non conosce, entra con il numero
    a None: e' la sonda a dire che non si legge, non questa funzione."""
    root = ET.fromstring(body)
    if root.tag != CAP_NS + "alert":
        raise ValueError("radice %s, non un CAP 1.2" % root.tag)
    notices = []
    for info in root.findall(CAP_NS + "info"):
        params = {}
        for p in info.findall(CAP_NS + "parameter"):
            params[(p.findtext(CAP_NS + "valueName") or "").strip()] = p.findtext(CAP_NS + "value")
        for area in info.findall(CAP_NS + "area"):
            code = None
            for g in area.findall(CAP_NS + "geocode"):
                if (g.findtext(CAP_NS + "valueName") or "").strip() == "EMMA_ID":
                    code = (g.findtext(CAP_NS + "value") or "").strip() or None
            notices.append({
                "area": code,
                "hazard": number(params.get("awareness_type")),
                "level": number(params.get("awareness_level")),
                "onset": (info.findtext(CAP_NS + "onset") or info.findtext(CAP_NS + "effective") or "").strip() or None,
                "expires": (info.findtext(CAP_NS + "expires") or "").strip() or None,
                "language": (info.findtext(CAP_NS + "language") or "").strip() or None,
            })
    return {
        "identifier": (root.findtext(CAP_NS + "identifier") or "").strip() or None,
        "sent": (root.findtext(CAP_NS + "sent") or "").strip() or None,
        "status": (root.findtext(CAP_NS + "status") or "").strip() or None,
        "msg_type": (root.findtext(CAP_NS + "msgType") or "").strip() or None,
        "notices": notices,
    }


def cap_problems(cap, area):
    """Quel che rende un CAP illeggibile per l'app, come frasi: vuoto se si legge."""
    out = []
    if not cap["notices"]:
        out.append("nessun blocco info con un'area")
    for n in cap["notices"]:
        if n["hazard"] not in HAZARDS:
            out.append("awareness_type %r non e' un fenomeno che l'app conosce" % n["hazard"])
        if n["level"] not in LEVELS:
            out.append("awareness_level %r non e' un livello che l'app conosce" % n["level"])
    if cap["notices"] and not any(n["area"] == area for n in cap["notices"]):
        out.append("nessuna area con l'EMMA_ID %s della sua voce" % area)
    return sorted(set(out))


def probe(now=None):
    """Il feed com'e' adesso: la forma, le voci, qualche CAP. Mai un'eccezione fuori: un guasto e'
    un campo `error`, e la sentinella decide."""
    now = now or dt.datetime.now(dt.timezone.utc)
    out = {"feed": FEED_URL, "checked_at": now.isoformat(timespec="seconds")}
    try:
        status, body = fetch(FEED_URL)
        out["feed_status"] = status
        if status != 200:
            out["error"] = "feed: HTTP %s" % status
            return out
        out["feed_bytes"] = len(body)
        feed = read_feed(body)
        out["updated"] = feed["updated"]
        updated = instant(feed["updated"])
        if updated:
            out["updated_age_hours"] = round((now - updated).total_seconds() / 3600, 1)
        entries = [e for e in feed["entries"] if live(e, now)]
        out["entries"] = len(feed["entries"])
        out["live_entries"] = len(entries)
        out["regions"] = sorted({e["area"] for e in entries if e["area"] in AREAS})
        host = urllib.parse.urlsplit(FEED_URL).hostname
        out["no_area"] = sum(1 for e in entries if e["area"] is None)
        out["unknown_areas"] = sorted({e["area"] for e in entries if e["area"] and e["area"] not in AREAS})
        out["off_host"] = sum(1 for e in entries
                              if e["cap_url"] and urllib.parse.urlsplit(e["cap_url"]).hostname != host)
        out["no_cap"] = sum(1 for e in entries if not e["cap_url"])
        caps, seen = [], set()
        for e in entries:
            if len(caps) >= CAPS_TO_READ or e["area"] in seen or e["area"] not in AREAS or not e["cap_url"]:
                continue
            if urllib.parse.urlsplit(e["cap_url"]).hostname != host:
                continue
            seen.add(e["area"])
            st, cap_body = fetch(e["cap_url"])
            one = {"area": e["area"], "status": st}
            if st == 200:
                try:
                    cap = read_cap(cap_body)
                    one["notices"] = len(cap["notices"])
                    one["problems"] = cap_problems(cap, e["area"])
                except Exception as ex:
                    one["problems"] = ["%s: %s" % (type(ex).__name__, ex)]
            else:
                one["problems"] = ["HTTP %s" % st]
            caps.append(one)
        out["caps"] = caps
    except Exception as e:
        out["error"] = "%s: %s" % (type(e).__name__, e)
    return out


def trips(result):
    """Quel che fa scattare la sentinella, come frasi per il registro."""
    if "error" in result:
        return ["feed MeteoAlarm: %s" % result["error"]]
    out = []
    if not result.get("updated"):
        out.append("feed MeteoAlarm: nessun <updated>, su cui l'app decide se rileggere")
    if result.get("no_area"):
        out.append("feed MeteoAlarm: %d voci senza EMMA_ID (l'app rende non lette tutte le regioni)"
                   % result["no_area"])
    if result.get("unknown_areas"):
        out.append("feed MeteoAlarm: aree fuori dalla tabella delle venti regioni: %s"
                   % ", ".join(result["unknown_areas"]))
    if result.get("off_host") or result.get("no_cap"):
        out.append("feed MeteoAlarm: %d CAP fuori dall'host del feed, %d voci senza CAP"
                   % (result.get("off_host", 0), result.get("no_cap", 0)))
    for cap in result.get("caps", []):
        if cap.get("problems"):
            out.append("feed MeteoAlarm: il CAP di %s non si legge (%s)"
                       % (AREAS.get(cap["area"], cap["area"]), "; ".join(cap["problems"])))
    return out


def line(result):
    """Una riga per la tabella della sonda."""
    if "error" in result:
        return "Feed MeteoAlarm: %s" % result["error"]
    parts = ["Feed MeteoAlarm: %d KB, %d voci vive" % (result.get("feed_bytes", 0) // 1024, result.get("live_entries", 0))]
    if result.get("regions"):
        parts.append("regioni %s" % ", ".join(AREAS[c] for c in result["regions"]))
    else:
        parts.append("nessuna regione con un livello")
    if "updated_age_hours" in result:
        parts.append("<updated> %.1f ore fa" % result["updated_age_hours"])
    caps = result.get("caps", [])
    if caps:
        good = sum(1 for c in caps if not c.get("problems"))
        parts.append("%d CAP letti su %d" % (good, len(caps)))
    return "; ".join(parts)


def main():
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(encoding="utf-8")
    result = probe()
    print(line(result))
    tripped = trips(result)
    if tripped:
        print()
        print("SENTINELLA: il feed dei livelli non e' piu' quello che l'app legge.")
        for t in tripped:
            print(" - " + t)
        sys.exit(1)


if __name__ == "__main__":
    main()
