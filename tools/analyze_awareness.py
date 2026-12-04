#!/usr/bin/env python3
"""I livelli dell'Aeronautica Militare contro i METAR (Fase 20, passo 20.5, 4 dic 2026).

Legge la registrazione di `record_awareness.py` e risponde alle due domande del 20.5, il nord
Italia per primo e poi il resto (la regola della serie: una fetta alla volta, e una regola deve
reggere in tutte):

1. **Quanto spesso un giallo per nebbia e' acceso**, per regione: giorni con un livello in
   vigore su giorni registrati. E' il giudizio della riga discreta sul giallo (PLANNING,
   «Fase 20», «Quel che non e' misurato»): se fosse acceso quasi sempre, o sbagliato quasi
   sempre, la riga si rilegge.
2. **Quanto ha ragione**: per ogni ora e per ogni giorno (ora di Roma), il livello per nebbia in
   vigore contro la nebbia vista da almeno un aeroporto della regione (METAR dall'archivio
   dell'Iowa Environmental Mesonet, gratuito e senza chiave, come `measure_against_metar.py`).
   La nebbia di un METAR: il gruppo `FG` o `FZFG`, oppure la visibilita' a 1 000 m o meno senza
   precipitazione (la soglia della nebbia dell'app, STATES §3). Un'ora entra solo se almeno un
   aeroporto della regione ha un rapporto in quell'ora: nessun dato non e' «niente nebbia».
   Le tavole sono le solite: colpiti, falsi allarmi, mancati, POD, FAR e CSI.

E, per il passo stesso:

3. **Le ore del feed**: a che ora escono le emissioni (il `sent` dei CAP), quante volte il
   contenuto cambia in un giorno, e l'eta' di `<updated>` nei giorni senza voci. E' la rilettura
   di `AwarenessEngine.StaleAfter` (sei ore, un giudizio) e della sentinella della sonda.

**Si conta solo da quando si registra**: le ore prima del primo sguardo non entrano, perche' una
segnalazione scaduta prima di quello sguardo il file non la puo' avere, e la nebbia di quelle ore
risulterebbe «mancata» (la prova del 4 dic 2026: undici ore cosi' in Lombardia, la mattina del giorno
in cui la registrazione e' partita).

**La finestra vera** di una segnalazione finisce alla sua scadenza, o al primo sguardo che non
l'ha piu' vista (`gone_at`): sostituita o ritirata. Con sguardi ogni tre ore e' una fine larga
fino a tre ore: lo si dice, non lo si corregge.

**Quel che la tavola non dice**: un livello e' per l'intera regione, gli aeroporti sono pochi
punti di pianura (la nebbia di una valle alpina non la vede nessun METAR, e un livello che la
dice conta come falso allarme); i fenomeni diversi dalla nebbia si contano e non si verificano.
Molise e Basilicata non hanno un aeroporto con i METAR e restano fuori dalla verifica.

Solo libreria standard di Python 3.9+. Scrive `tools/measurements/awareness-<inizio>-<fine>.json`.

    python tools/analyze_awareness.py --file awareness-it.json
    python tools/analyze_awareness.py --file awareness-it.json --start 2026-12-05 --end 2026-12-31
"""

import argparse
import collections
import csv
import datetime as dt
import io
import json
import os
import statistics
import sys
import time
import urllib.error
import urllib.parse
import urllib.request

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import probe_meteoalarm as ma  # noqa: E402

try:
    from zoneinfo import ZoneInfo
    ROME = ZoneInfo("Europe/Rome")
except Exception:  # un runner senza tzdata: l'ora solare, e un giorno sbaglia di un'ora
    ROME = dt.timezone(dt.timedelta(hours=1))

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT_DIR = os.path.join(ROOT, "tools", "measurements")
METAR_API = "https://mesonet.agron.iastate.edu/cgi-bin/request/asos.py"
USER_AGENT = "chiaro-measure (+https://github.com/fiorenzobrioni/chiaro)"

FOG = 4

#: Gli aeroporti di ogni regione con i METAR nell'archivio IEM (verificato il 4 dic 2026 sui
#: tre giorni prima: tutti rispondono; i militari solo nelle loro ore di servizio).
STATIONS = {
    "IT004": ["LIMW"],
    "IT005": ["LIMF", "LIMZ", "LIMN"],
    "IT003": ["LIML", "LIMC", "LIME", "LIPO", "LIPL"],
    "IT002": ["LIPB"],
    "IT006": ["LIPX", "LIPZ", "LIPH", "LIPS", "LIPU"],
    "IT020": ["LIPQ", "LIPI", "LIPA"],
    "IT007": ["LIMJ", "LIMG"],
    "IT008": ["LIPE", "LIMP", "LIPK", "LIPR", "LIPC"],
    "IT009": ["LIRQ", "LIRP", "LIRS"],
    "IT010": ["LIRZ"],
    "IT011": ["LIPY"],
    "IT012": ["LIRF", "LIRA", "LIRV", "LIRL", "LIRG"],
    "IT013": ["LIBP"],
    "IT014": [],
    "IT015": ["LIBD", "LIBR", "LIBA", "LIBG", "LIBV"],
    "IT016": ["LIRN", "LIRI"],
    "IT017": [],
    "IT001": ["LICR", "LICA"],
    "IT018": ["LICC", "LICJ"],
    "IT019": ["LIEE", "LIEO", "LIEA"],
}

#: Il nord per primo: le otto regioni a nord dell'Appennino.
NORTH = ["IT004", "IT005", "IT003", "IT002", "IT006", "IT020", "IT007", "IT008"]

#: Le precipitazioni che abbassano la visibilita' senza essere nebbia.
PRECIP = ("RA", "SN", "DZ", "PL", "GR", "GS", "SG", "UP", "IC")


def hour_floor(t):
    return t.replace(minute=0, second=0, microsecond=0)


def get(url, attempts=4):
    req = urllib.request.Request(url, headers={"User-Agent": USER_AGENT})
    for attempt in range(attempts):
        try:
            with urllib.request.urlopen(req, timeout=180) as r:
                return r.read()
        except (urllib.error.URLError, TimeoutError):
            if attempt == attempts - 1:
                raise
            time.sleep(10 * (attempt + 1))


def metars(icaos, start, end):
    """Ogni rapporto, di routine e speciale, del periodo, per aeroporto: {icao: [(ora UTC,
    visibilita' in m, gruppi)]}. Una richiesta per tutti: l'archivio la regge, e una per
    aeroporto ne costava dieci minuti."""
    stop = end + dt.timedelta(days=1)
    params = [("station", icao) for icao in icaos] + [("data", "vsby"), ("data", "wxcodes"),
              ("year1", start.year), ("month1", start.month), ("day1", start.day),
              ("year2", stop.year), ("month2", stop.month), ("day2", stop.day),
              ("tz", "Etc/UTC"), ("format", "onlycomma"), ("latlon", "no"),
              ("missing", "null"), ("direct", "no"), ("report_type", 3), ("report_type", 4)]
    text = get("%s?%s" % (METAR_API, urllib.parse.urlencode(params))).decode("utf-8")
    out = {icao: [] for icao in icaos}
    for row in csv.DictReader(io.StringIO(text)):
        try:
            at = dt.datetime.strptime(row["valid"], "%Y-%m-%d %H:%M").replace(tzinfo=dt.timezone.utc)
        except (KeyError, ValueError):
            continue
        vsby = row.get("vsby")
        meters = float(vsby) * 1609.344 if vsby not in (None, "", "null") else None
        out.setdefault(row.get("station"), []).append(
            (at, meters, (row.get("wxcodes") or "").replace("null", "").split()))
    return out


def is_fog(meters, codes):
    """La nebbia di un METAR: `FG` o `FZFG`, o 1 000 m o meno senza precipitazione."""
    if any(c.lstrip("+-") in ("FG", "FZFG") for c in codes):
        return True
    if meters is None or meters > 1000:
        return False
    return not any(p in c for c in codes for p in PRECIP if not c.startswith("VC"))


def windows(record, period_end):
    """Per regione e fenomeno, le finestre vere (inizio, fine, livello) di ogni segnalazione."""
    out = collections.defaultdict(list)
    for n in record["notices"]:
        onset, expires = ma.instant(n["onset"]), ma.instant(n["expires"])
        if not onset or not expires:
            continue
        end = expires
        gone = ma.instant(n.get("gone_at"))
        if gone and gone < end:
            end = gone
        out[(n["area"], n["hazard"])].append((onset, min(end, period_end), n["level"]))
    return out


def level_at(wins, hour):
    """Il livello piu' alto in vigore in qualche momento dell'ora, 0 se nessuno."""
    nxt = hour + dt.timedelta(hours=1)
    return max((lv for a, b, lv in wins if a < nxt and b > hour), default=0)


def scores(hit, false, miss):
    pod = hit / (hit + miss) if hit + miss else None
    far = false / (hit + false) if hit + false else None
    csi = hit / (hit + false + miss) if hit + false + miss else None
    return {"hit": hit, "false": false, "miss": miss,
            "pod": round(pod, 3) if pod is not None else None,
            "far": round(far, 3) if far is not None else None,
            "csi": round(csi, 3) if csi is not None else None}


def fog_region(area, wins, obs, hours):
    """Ore e giorni di una regione: il livello per nebbia contro la nebbia di almeno un aeroporto."""
    by_hour = collections.defaultdict(lambda: [False, False])  # [ha dati, ha nebbia]
    for icao, rows in obs.items():
        for at, meters, codes in rows:
            h = hour_floor(at)
            by_hour[h][0] = True
            if is_fog(meters, codes):
                by_hour[h][1] = True
    hour_table = collections.Counter()
    days = collections.defaultdict(lambda: {"data": False, "fog": False, "level": 0, "hours_on": 0})
    for h in hours:
        lv = level_at(wins, h)
        day = h.astimezone(ROME).date()
        d = days[day]
        if lv:
            d["level"] = max(d["level"], lv)
            d["hours_on"] += 1
        has_data, fog = by_hour.get(h, (False, False))
        if not has_data:
            continue
        d["data"] = True
        d["fog"] = d["fog"] or fog
        hour_table[(bool(lv), fog)] += 1
    day_table = collections.Counter((d["level"] > 0, d["fog"]) for d in days.values() if d["data"])
    return {
        "days": len(days),
        "days_with_data": sum(1 for d in days.values() if d["data"]),
        "days_on": {ma.LEVELS[lv]: sum(1 for d in days.values() if d["level"] == lv) for lv in (2, 3, 4)},
        "fog_days": sum(1 for d in days.values() if d["fog"]),
        "hours": scores(hour_table[(True, True)], hour_table[(True, False)], hour_table[(False, True)]),
        "hours_with_data": sum(hour_table.values()),
        "day_scores": scores(day_table[(True, True)], day_table[(True, False)], day_table[(False, True)]),
        "per_day": {str(k): v for k, v in sorted(days.items())},
    }


def cadence(record, start, end):
    """Le ore del feed: le emissioni, i cambi di contenuto per giorno, gli sguardi, `<updated>`.
    Il primo sguardo non e' un cambio: e' la registrazione che comincia."""
    first_look = record["looks"][0]["at"] if record["looks"] else None
    sent = sorted({n["sent"] for n in record["notices"] if n.get("sent")})
    issues = collections.defaultdict(list)
    for s in sent:
        t = ma.instant(s)
        if t and start <= t < end:
            issues[str(t.astimezone(ROME).date())].append(t.astimezone(ROME).strftime("%H:%M"))
    changes = collections.defaultdict(set)
    for n in record["notices"]:
        for field in ("first_seen", "gone_at"):
            if field == "first_seen" and n.get(field) == first_look:
                continue
            t = ma.instant(n.get(field))
            if t and start <= t < end:
                changes[str(t.astimezone(ROME).date())].add(t.astimezone(ROME).strftime("%H:%M"))
    looks = [ma.instant(l["at"]) for l in record["looks"] if not l.get("error")]
    looks = [t for t in looks if t and start <= t < end]
    gaps = [(b - a).total_seconds() / 3600 for a, b in zip(looks, looks[1:])]
    quiet_ages = []
    for l in record["looks"]:
        if l.get("error") or l.get("live"):
            continue
        at, up = ma.instant(l["at"]), ma.instant(l.get("updated"))
        if at and up and start <= at < end:
            quiet_ages.append(round((at - up).total_seconds() / 3600, 1))
    return {
        "issues_by_day": dict(sorted(issues.items())),
        "content_changes_by_day": {k: sorted(v) for k, v in sorted(changes.items())},
        "looks": len(looks),
        "failed_looks": sum(1 for l in record["looks"] if l.get("error")),
        "look_gap_hours": {"median": round(statistics.median(gaps), 1) if gaps else None,
                           "max": round(max(gaps), 1) if gaps else None},
        "updated_age_hours_when_quiet": {"looks": len(quiet_ages),
                                         "max": max(quiet_ages) if quiet_ages else None},
    }


def other_hazards(wins, hours):
    """I fenomeni diversi dalla nebbia: giorni con un livello in vigore, per regione e livello."""
    out = {}
    for (area, hazard), ws in sorted(wins.items()):
        if hazard == FOG:
            continue
        days = collections.defaultdict(int)
        for h in hours:
            lv = level_at(ws, h)
            if lv:
                day = h.astimezone(ROME).date()
                days[day] = max(days[day], lv)
        if days:
            out.setdefault(ma.AREAS[area], {})[ma.HAZARDS[hazard]] = {
                ma.LEVELS[lv]: sum(1 for v in days.values() if v == lv) for lv in (2, 3, 4)}
    return out


def fmt(s):
    return "-" if s is None else ("%.2f" % s)


def main():
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(encoding="utf-8")
    ap = argparse.ArgumentParser(description=__doc__.split("\n")[0])
    ap.add_argument("--file", required=True, help="la registrazione di record_awareness.py")
    ap.add_argument("--start", help="primo giorno (Roma), di default il primo sguardo")
    ap.add_argument("--end", help="ultimo giorno (Roma) incluso, di default l'ultimo sguardo")
    ap.add_argument("--out", help="dove scrivere il JSON (di default tools/measurements)")
    args = ap.parse_args()
    with io.open(args.file, encoding="utf-8") as f:
        record = json.load(f)
    looks = [ma.instant(l["at"]) for l in record["looks"] if not l.get("error")]
    if not looks:
        sys.exit("Nessuno sguardo riuscito nella registrazione.")
    first = dt.date.fromisoformat(args.start) if args.start else looks[0].astimezone(ROME).date()
    last = dt.date.fromisoformat(args.end) if args.end else looks[-1].astimezone(ROME).date()
    # Mai prima del primo sguardo: quel che era scaduto prima, il file non lo ha.
    start = max(dt.datetime.combine(first, dt.time(), ROME).astimezone(dt.timezone.utc),
                hour_floor(min(looks)))
    end = min(dt.datetime.combine(last + dt.timedelta(days=1), dt.time(), ROME).astimezone(dt.timezone.utc),
              hour_floor(max(looks)) + dt.timedelta(hours=1))
    hours = []
    h = hour_floor(start)
    while h < end:
        hours.append(h)
        h += dt.timedelta(hours=1)
    ndays = (last - first).days + 1
    print("Registrazione: %d sguardi, %d segnalazioni; analisi dal %s al %s (%d giorni)"
          % (len(record["looks"]), len(record["notices"]), first, last, ndays))
    if ndays < 21:
        print("ATTENZIONE: meno di tre settimane, i numeri sono di prova e non una misura.")

    wins = windows(record, end)
    every = [icao for stations in STATIONS.values() for icao in stations]
    print("METAR di %d aeroporti dall'archivio IEM..." % len(every))
    observed = metars(every, first - dt.timedelta(days=1), last)
    regions = {}
    for slice_name, areas in (("nord", NORTH), ("resto", [a for a in STATIONS if a not in NORTH])):
        print()
        print("== %s ==" % slice_name.upper())
        print("%-22s %6s %6s %6s %6s %6s | ore: %4s %4s %4s %8s | giorni: %3s %3s %3s %8s %8s %8s"
              % ("regione", "giorni", "giallo", "aranc", "rosso", "nebbia",
                 "col", "fal", "man", "CSI", "col", "fal", "man", "POD", "FAR", "CSI"))
        tot_h, tot_d = collections.Counter(), collections.Counter()
        for area in areas:
            stations = STATIONS[area]
            if not stations:
                print("%-22s senza aeroporti con i METAR: non misurabile" % ma.AREAS[area])
                continue
            obs = {icao: observed.get(icao, []) for icao in stations}
            r = fog_region(area, wins.get((area, FOG), []), obs, hours)
            r["stations"] = {icao: len(rows) for icao, rows in obs.items()}
            regions[area] = dict(r, slice=slice_name, name=ma.AREAS[area])
            hs, ds = r["hours"], r["day_scores"]
            for k in ("hit", "false", "miss"):
                tot_h[k] += hs[k]
                tot_d[k] += ds[k]
            on = r["days_on"]
            print("%-22s %6d %6d %6d %6d %6d | ore: %4d %4d %4d %8s | giorni: %3d %3d %3d %8s %8s %8s"
                  % (ma.AREAS[area], r["days_with_data"], on["giallo"], on["arancione"], on["rosso"], r["fog_days"],
                     hs["hit"], hs["false"], hs["miss"], fmt(hs["csi"]),
                     ds["hit"], ds["false"], ds["miss"], fmt(ds["pod"]), fmt(ds["far"]), fmt(ds["csi"])))
        sh = scores(tot_h["hit"], tot_h["false"], tot_h["miss"])
        sd = scores(tot_d["hit"], tot_d["false"], tot_d["miss"])
        print("%-22s %34s | ore: %4d %4d %4d %8s | giorni: %3d %3d %3d %8s %8s %8s"
              % ("totale " + slice_name, "", sh["hit"], sh["false"], sh["miss"], fmt(sh["csi"]),
                 sd["hit"], sd["false"], sd["miss"], fmt(sd["pod"]), fmt(sd["far"]), fmt(sd["csi"])))
        regions["_" + slice_name] = {"hours": sh, "day_scores": sd}

    others = other_hazards(wins, hours)
    if others:
        print()
        print("Altri fenomeni, giorni con un livello (contati, non verificati):")
        for region, hz in others.items():
            for hazard, by in hz.items():
                print("  %s, %s: %s" % (region, hazard, ", ".join("%s %d" % (k, v) for k, v in by.items() if v)))

    cad = cadence(record, start, end)
    print()
    print("Le ore del feed (ora di Roma):")
    for day, times in cad["issues_by_day"].items():
        print("  %s emissioni %s; cambi visti %s" % (day, ", ".join(times),
                                                    ", ".join(cad["content_changes_by_day"].get(day, []))))
    print("  sguardi %d (falliti %d), intervallo mediano %s h, massimo %s h"
          % (cad["looks"], cad["failed_looks"], cad["look_gap_hours"]["median"], cad["look_gap_hours"]["max"]))
    q = cad["updated_age_hours_when_quiet"]
    print("  <updated> negli sguardi senza voci: %d sguardi, eta' massima %s h" % (q["looks"], q["max"]))

    out = args.out or os.path.join(OUT_DIR, "awareness-%s-%s.json" % (first, last))
    os.makedirs(os.path.dirname(out), exist_ok=True)
    with io.open(out, "w", encoding="utf-8", newline="\n") as f:
        json.dump({"from": str(first), "to": str(last), "days": ndays,
                   "notices": len(record["notices"]), "looks": len(record["looks"]),
                   "regions": regions, "other_hazards": others, "cadence": cad,
                   "fog_rule": "FG o FZFG, o visibilita' <= 1000 m senza precipitazione; "
                               "un'ora conta se almeno un aeroporto della regione ha un rapporto"},
                  f, ensure_ascii=False, indent=1)
        f.write("\n")
    print()
    print("Scritto %s" % os.path.relpath(out, ROOT))


if __name__ == "__main__":
    main()
