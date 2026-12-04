#!/usr/bin/env python3
"""La registrazione dei livelli dell'Aeronautica Militare (Fase 20, passo 20.5, 4 dic 2026).

MeteoAlarm non ha un archivio libero (cercato il 4 dic 2026: il feed dice solo l'adesso), e la
domanda del 20.5 e' di settimane: quanti giorni un giallo per nebbia e' acceso per regione, e
quante volte i METAR della regione gli danno ragione. Allora si registra in avanti: il workflow
`Record awareness` fa girare questo script ogni tre ore e tiene il file su un ramo suo, mai su
`main`; l'analisi (`analyze_awareness.py`) lo mette contro i METAR quando le settimane ci sono.

Uno sguardo:

1. il feed intero, letto come lo legge l'app (`probe_meteoalarm.read_feed`);
2. per ogni voce viva (`Actual`, non `Cancel`, non scaduta) di tutte le venti regioni, il CAP se
   il suo identificatore non e' gia' nel file: livello e fenomeno solo dai due numeri dei
   parametri, come l'app; un CAP si scarica una volta sola in tutta la registrazione;
3. le segnalazioni che il file aveva vive e che il feed non porta piu' prima della loro scadenza
   prendono l'ora in cui sono sparite (`gone_at`): un aggiornamento le ha sostituite o ritirate,
   e la loro finestra vera finisce li', non alla scadenza scritta;
4. lo sguardo stesso, con l'`<updated>` del feed e il numero di voci, anche quando non cambia
   niente: e' da li' che si legge quanto spesso il feed si muove, cioe' se le sei ore di
   `AwarenessEngine.StaleAfter` sono la misura giusta, e se l'eta' di `<updated>` puo' fare da
   sentinella nella sonda.

Il file e' un JSON solo, riscritto a ogni sguardo, con la fonte e i diritti che il feed dichiara
(«terms equivalent to CC BY 4.0»): per segnalazione l'area, il fenomeno, il livello, la finestra,
l'invio e le ore in cui e' stata vista. Nessun testo dell'emittente. Un ritmo di tre ore e' di 1-4
richieste a sguardo verso `feeds.meteoalarm.org`, nessuna a Open-Meteo.

Solo libreria standard di Python 3.9+.

    python tools/record_awareness.py --file awareness-it.json
"""

import argparse
import datetime as dt
import io
import json
import os
import sys
import urllib.parse

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import probe_meteoalarm as ma  # noqa: E402

#: Il massimo di CAP nuovi in uno sguardo, come l'app (`AwarenessSource.MAX_CAPS`).
MAX_CAPS = 40


def empty():
    return {
        "source": ma.FEED_URL,
        "issuer": "Servizio Meteorologico dell'Aeronautica Militare, tramite MeteoAlarm",
        "rights": None,
        "what": "Fase 20, passo 20.5: i livelli del feed italiano di MeteoAlarm registrati ogni tre ore",
        "looks": [],
        "notices": [],
    }


def load(path):
    if not os.path.exists(path):
        return empty()
    with io.open(path, encoding="utf-8") as f:
        return json.load(f)


def save(path, record):
    tmp = path + ".tmp"
    with io.open(tmp, "w", encoding="utf-8", newline="\n") as f:
        json.dump(record, f, ensure_ascii=False, indent=1)
        f.write("\n")
    os.replace(tmp, path)


def key(n):
    """Una segnalazione: il suo CAP, l'area, il fenomeno e la finestra (le due lingue di un blocco
    sono la stessa segnalazione)."""
    return (n["identifier"], n["area"], n["hazard"], n["onset"], n["expires"])


def look(record, now):
    """Uno sguardo al feed, aggiunto a [record]. Ritorna la riga del registro."""
    at = now.isoformat(timespec="seconds")
    entry = {"at": at}
    try:
        status, body = ma.fetch(ma.FEED_URL)
        if status != 200:
            entry["error"] = "feed: HTTP %s" % status
            record["looks"].append(entry)
            return entry
        feed = ma.read_feed(body)
    except Exception as e:
        entry["error"] = "%s: %s" % (type(e).__name__, e)
        record["looks"].append(entry)
        return entry

    record["rights"] = feed["rights"] or record.get("rights")
    entry["updated"] = feed["updated"]
    entry["entries"] = len(feed["entries"])
    host = urllib.parse.urlsplit(ma.FEED_URL).hostname
    live = [e for e in feed["entries"] if ma.live(e, now)]
    entry["live"] = len(live)

    by_key = {key(n): n for n in record["notices"]}
    known_ids = {n["identifier"] for n in record["notices"]}
    in_feed = {e["identifier"] for e in live if e["identifier"]}
    fetched, new, unread = {}, 0, []
    for e in live:
        ident = e["identifier"]
        if ident in known_ids or ident in fetched:
            continue
        if e["area"] not in ma.AREAS:
            unread.append({"area": e["area"], "why": "area fuori dalla tabella"})
            continue
        url = e["cap_url"]
        if not url or urllib.parse.urlsplit(url).hostname != host or len(fetched) >= MAX_CAPS:
            unread.append({"area": e["area"], "why": "CAP assente, fuori host o oltre il massimo"})
            continue
        try:
            st, cap_body = ma.fetch(url)
            cap = ma.read_cap(cap_body) if st == 200 else None
            why = None if st == 200 else "CAP HTTP %s" % st
        except Exception as ex:
            cap, why = None, "%s: %s" % (type(ex).__name__, ex)
        fetched[ident] = cap
        if cap is None:
            unread.append({"area": e["area"], "why": why})
            continue
        problems = ma.cap_problems(cap, e["area"])
        if problems:
            unread.append({"area": e["area"], "why": "; ".join(problems)})
        for n in cap["notices"]:
            if n["area"] not in ma.AREAS or n["hazard"] not in ma.HAZARDS or n["level"] not in ma.LEVELS:
                continue
            item = {
                "identifier": cap["identifier"] or ident,
                "area": n["area"],
                "hazard": n["hazard"],
                "level": n["level"],
                "onset": n["onset"],
                "expires": n["expires"],
                "sent": cap["sent"],
                "msg_type": cap["msg_type"],
                "first_seen": at,
                "last_seen": at,
            }
            k = key(item)
            if k not in by_key:
                by_key[k] = item
                record["notices"].append(item)
                new += 1

    # Quel che il feed porta ancora e' visto adesso; quel che era vivo e non c'e' piu' e' sparito.
    for n in record["notices"]:
        expires = ma.instant(n["expires"])
        if n["identifier"] in in_feed:
            n["last_seen"] = at
            n.pop("gone_at", None)
        elif "gone_at" not in n and expires is not None and expires > now:
            n["gone_at"] = at
    entry["new"] = new
    if unread:
        entry["unread"] = unread
    record["looks"].append(entry)
    return entry


def main():
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(encoding="utf-8")
    ap = argparse.ArgumentParser(description=__doc__.split("\n")[0])
    ap.add_argument("--file", required=True, help="il file della registrazione, creato se manca")
    args = ap.parse_args()
    record = load(args.file)
    entry = look(record, dt.datetime.now(dt.timezone.utc))
    save(args.file, record)
    if "error" in entry:
        print("Sguardo fallito: %s" % entry["error"])
        sys.exit(1)
    regions = sorted({n["area"] for n in record["notices"] if n.get("last_seen") == entry["at"]})
    print("%s: <updated> %s, %d voci vive, %d segnalazioni nuove; regioni con un livello: %s"
          % (entry["at"], entry["updated"], entry["live"], entry["new"],
             ", ".join(ma.AREAS[r] for r in regions) or "nessuna"))
    for u in entry.get("unread", []):
        print(" - non letta: %s (%s)" % (ma.AREAS.get(u["area"], u["area"]), u["why"]))
    print("Nel file: %d sguardi, %d segnalazioni" % (len(record["looks"]), len(record["notices"])))


if __name__ == "__main__":
    main()
