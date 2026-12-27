#!/usr/bin/env python3
"""Le allerte del National Weather Service, viste dalla sonda (27 dic 2026).

L'app chiede `api.weather.gov/alerts/active?point=…` (`UsAlertSource`) e chiude sul sicuro: una voce
che non si legge rende la lettura «non leggibile». Quel che l'app non vede da sola e' il servizio che
cambia forma su tutti i telefoni insieme: la sonda mensile rilegge qui i campi da cui l'app dipende.

1. la risposta per un punto (New York) deve essere una `FeatureCollection` con `features`, anche vuota:
   **nessuna allerta e' una risposta**, non un guasto;
2. le allerte in vigore in tutto il paese: ogni voce deve avere `id`, `event`, `status`, `sent` e
   `expires` con il fuso, e gli eventi che finiscono in Warning, Watch o Advisory devono esserci;
3. si scrive, senza far scattare niente, quanti eventi hanno un nome che l'app non traduce.

Solo libreria standard. Da solo stampa il rapporto e esce con 1 se la sentinella scatta.

    python tools/probe_nws.py
"""

import collections
import datetime as dt
import json
import sys
import urllib.request

BASE = "https://api.weather.gov/alerts/active"
POINT = "40.71,-74.01"
AGENT = "weather-alerts-format-check/1.0"
NEEDED = ("id", "event", "status", "sent", "expires")
CLASSES = ("Warning", "Watch", "Advisory")


def _get(url):
    request = urllib.request.Request(url, headers={"User-Agent": AGENT, "Accept": "application/geo+json"})
    with urllib.request.urlopen(request, timeout=40) as response:
        return json.load(response)


def probe():
    """Quel che il servizio risponde oggi; `error` se non risponde o non si legge."""
    try:
        point = _get(f"{BASE}?point={POINT}")["features"]
        country = _get(f"{BASE}?status=actual")["features"]
    except (OSError, ValueError, KeyError, TypeError) as error:
        return {"error": f"{type(error).__name__}: {error}"}
    broken = collections.Counter()
    events = collections.Counter()
    numbered = 0
    for feature in country:
        fields = feature.get("properties") or {}
        for name in NEEDED:
            if not fields.get(name):
                broken[name] += 1
        for name in ("sent", "expires"):
            try:
                if dt.datetime.fromisoformat(fields[name]).tzinfo is None:
                    broken[name + " senza fuso"] += 1
            except (KeyError, TypeError, ValueError):
                broken[name + " non letto"] += 1
        events[fields.get("event")] += 1
        numbered += bool((fields.get("parameters") or {}).get("VTEC"))
    return {
        "point": len(point), "country": len(country), "numbered": numbered, "broken": dict(broken),
        "classed": sum(n for event, n in events.items() if event and event.endswith(CLASSES)),
        "events": dict(events.most_common()),
    }


def trips(result):
    """I motivi per cui la sonda deve fallire."""
    if "error" in result:
        return [f"NWS: {result['error']}"]
    found = [f"NWS: {count} voci con «{name}» che l'app non legge" for name, count in result["broken"].items()]
    if result["country"] and not result["classed"]:
        found.append("NWS: nessun evento finisce in Warning, Watch o Advisory")
    if result["country"] and not result["numbered"]:
        found.append("NWS: nessuna voce porta il VTEC, da cui l'app riconosce un aggiornamento")
    return found


def line(result):
    if "error" in result:
        return f"NWS: {result['error']}"
    return (f"NWS: {result['country']} allerte nel paese, {result['numbered']} con il VTEC, "
            f"{len(result['events'])} nomi; {result['point']} a New York")


if __name__ == "__main__":
    answer = probe()
    print(line(answer))
    problems = trips(answer)
    print("\n".join(problems) or "a posto")
    sys.exit(1 if problems else 0)
