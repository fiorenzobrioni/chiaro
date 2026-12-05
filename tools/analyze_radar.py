#!/usr/bin/env python3
"""L'analisi della misura del radar (PLANNING, Fase 22, 22.1), sui file di `measure_radar.py`.

La domanda: su «sta piovendo adesso, qui?», detto dal METAR, il radar della Protezione Civile
sbaglia meno dell'ora di `best_match` come il motore la legge? Nell'ordine:

1. **Il campione**: quante osservazioni, quante con precipitazione alla stazione (DZ, RA, SN, SG,
   PL, GR, GS, UP fra i fenomeni del METAR, non «nelle vicinanze» ne' «recente»; un TS senza
   precipitazione non conta), per fetta e per meta'. Sotto `MIN_WET` osservazioni bagnate in una
   cella la misura **lo dice e non conclude**.
2. **La griglia**: per soglia (da 0,05 a 1 mm/h) e intorno (il pixel, 3, 5, 11, 21 km di lato) il
   CSI del radar sulla meta' dei giorni che sceglie (A, i giorni pari dall'epoca) e su quella
   che verifica (B, i dispari): la soglia e l'intorno si scelgono su A, una coppia sola per tutta
   l'Italia, perche' la regola deve reggere al nord e nel resto.
3. **Il cancello** (scritto prima dei numeri, 5 dic 2026): sulla meta' B, nella pianura padana e
   nel resto d'Italia separatamente, il radar con la coppia scelta su A ha un CSI di almeno
   `CSI_MARGIN` sopra l'ora del modello e un HSS piu' alto, con almeno `MIN_WET` osservazioni
   bagnate per fetta. Vale sull'immagine dello stesso minuto del METAR (il radar senza ritardo,
   la stima ottimista) e su quella di mezz'ora prima (la pessimista): l'app vedrebbe un'immagine
   vecchia di 10-16 minuti, in mezzo. Se passa nella prima e non nella seconda, il cancello non
   e' deciso e lo dice. **La premessa non ha retto** (5 dic 2026, sui 207 giorni): l'immagine di
   mezz'ora prima va meglio di quella dello stesso minuto: il radar vede la pioggia in quota, e
   probabilmente la vede prima che la stazione la dica a terra. Il verdetto si stampa allora due volte: secondo
   la regola scritta, e all'eta' che l'app vedrebbe davvero.
3b. **La curva del ritardo** sul campione intero: l'immagine da mezz'ora dopo il METAR a
   un'ora e mezza prima, per fetta e per stagione.
4. **Dove non concordano**: le osservazioni in cui radar e modello dicono cose diverse, e chi
   aveva ragione. E' la tabella che decide il valore della 22.2.
5. **A parte**: la pioviggine (DZ senza RA ne' SN), la neve, i temporali, la stagione (l'estate
   da maggio a settembre contro l'autunno), gli aeroporti uno per uno (quanto il radar non vede,
   quanto prende e quanto inventa).
6. **Il ritardo ogni 5 minuti**, se c'e' il file delle immagini dei giorni bagnati
   (`measure_radar.py --lag-days`): dove sta il picco, e il cancello all'eta' dell'app.

«Bagnata» per il modello e' la regola del motore (docs/STATES.md, regola 3): almeno 0,1 mm
nell'ora e una probabilita' di almeno il 20% (o nessuna), la neve forte (>= 2 cm/h) a ogni
probabilita'; l'ora e' quella che contiene il METAR. Se l'archivio ha il quarto d'ora, si
confronta anche «l'hero»: il quarto appena chiuso dove il modello lo calcola (i quattro quarti
dell'ora non tutti uguali), altrimenti l'ora.

Il radar tace (non entra nel confronto, si conta a parte) quando l'immagine manca o il pixel
dell'aeroporto non e' visto da nessun radar; dentro l'intorno conta solo quel che e' visto.

Solo libreria standard.

    python tools/analyze_radar.py tools/measurements/radar-2026-05-12-2026-12-04.json.gz
"""

import collections
import datetime as dt
import gzip
import json
import os
import sys

import analyze_against_metar as aam

THRESHOLDS = (0.05, 0.1, 0.15, 0.2, 0.3, 0.5, 0.75, 1.0)
WINDOWS = (1, 3, 5, 11, 21)
LAGS = (-30, 0, 30, 60, 90)
GATE_LAGS = (0, 30)
# The age of the image the app would read: 10-16 minutes behind (PLANNING, «Il radar misurato dal
# PC del committente»).
APP_LAGS = (10, 15)
# The gate's margins, written before the numbers (PLANNING, 22.1): the same as ICON-2I's (14.4).
CSI_MARGIN = 0.02
MIN_WET = 30
MEASURABLE_MM = 0.1
PROBABLE_PCT = 20
HEAVY_SNOW_CM = 2.0
SLICES = (("pianura padana", aam.PO_VALLEY), ("resto d'Italia", aam.ITALY_SOUTH))


# ---------------------------------------------------------------------------------- punteggi

class Score:
    def __init__(self):
        self.hit = self.miss = self.false = self.none = 0

    def add(self, said, seen):
        if said and seen:
            self.hit += 1
        elif seen:
            self.miss += 1
        elif said:
            self.false += 1
        else:
            self.none += 1

    @property
    def n(self):
        return self.hit + self.miss + self.false + self.none

    @property
    def seen(self):
        return self.hit + self.miss

    @property
    def csi(self):
        d = self.hit + self.miss + self.false
        return self.hit / d if d else 0.0

    @property
    def pod(self):
        return self.hit / self.seen if self.seen else 0.0

    @property
    def far(self):
        said = self.hit + self.false
        return self.false / said if said else 0.0

    @property
    def hss(self):
        n = self.n
        if not n:
            return 0.0
        said, seen = self.hit + self.false, self.seen
        right = self.hit + self.none
        chance = (said * seen + (n - said) * (n - seen)) / n
        return (right - chance) / (n - chance) if n != chance else 0.0

    @property
    def errors(self):
        return self.miss + self.false

    def row(self, name):
        return (f"  {name:<34} oss {self.n:>6}  bagnate {self.seen:>5}  dette {self.hit + self.false:>5}  "
                f"prese {self.hit:>5}  perse {self.miss:>5}  false {self.false:>5}  errori {self.errors:>5}  "
                f"POD {self.pod:4.0%}  FAR {self.far:4.0%}  CSI {self.csi:4.2f}  HSS {self.hss:4.2f}")


# -------------------------------------------------------------------------------- le righe

def side_of(half):
    return 2 * half + 1


def window_indices(half, w):
    side, r = side_of(half), w // 2
    return [(half + dy) * side + half + dx for dy in range(-r, r + 1) for dx in range(-r, r + 1)]


def radar_cell(record, half):
    """{index: mm/h} of the wet pixels and the set of the blind ones, or None without image."""
    if record is None:
        return None
    blind, wet = record
    side = side_of(half)
    if isinstance(blind, int):
        blind = set(range(side * side)) if blind == side * side else set()
    else:
        blind = set(blind)
    return {i: v for i, v in wet}, blind


def model_series(st):
    """Hour start -> (mm, snow cm, probability) for the hour that starts then, as the engine
    reads it; quarter end -> mm, and the hours whose four quarters are not all equal."""
    hours = {}
    f = (st.get("forecast") or {}).get("hourly") or {}
    p = (st.get("probability") or {}).get("hourly") or {}
    pop = dict(zip(p.get("time", []), p.get("precipitation_probability", [])))
    times = f.get("time", [])
    for i in range(len(times) - 1):
        # Open-Meteo's hourly amount is the sum of the PRECEDING hour: the hour that starts at
        # times[i] is labelled times[i + 1].
        label = times[i + 1]
        mm = f["precipitation"][i + 1]
        if mm is None:
            continue
        hours[times[i]] = (mm, f["snowfall"][i + 1] or 0.0, pop.get(label))
    quarters = {}
    q = (st.get("quarters") or {}).get("minutely_15") or {}
    for t, v in zip(q.get("time", []), q.get("precipitation", [])):
        if v is not None:
            quarters[t] = v
    shaped = set()
    for hour in hours:
        start = dt.datetime.strptime(hour, "%Y-%m-%dT%H:%M")
        four = [quarters.get((start + dt.timedelta(minutes=15 * k)).strftime("%Y-%m-%dT%H:%M"))
                for k in range(1, 5)]
        if None not in four and len(set(four)) > 1:
            shaped.add(hour)
    return hours, quarters, shaped


def wet_hour(mm, snow, pop):
    measurable = mm >= MEASURABLE_MM - 1e-9
    probable = pop is None or pop >= PROBABLE_PCT
    return measurable and (probable or snow >= HEAVY_SNOW_CM)


def rows(radar, ground, lags=LAGS):
    """One row per routine METAR at a radar minute: what was seen, what the model said, the
    radar's cells at the same minute and [lags] minutes earlier."""
    half = radar["half"]
    minutes = set(radar["minutes"])
    images = radar["images"]
    by_icao = {st["icao"]: st for st in ground["stations"]}
    out = []
    for k, st in enumerate(radar["stations"]):
        g = by_icao.get(st["icao"])
        if g is None:
            continue
        hours, quarters, shaped = model_series(g)
        days = set(radar.get("days") or [])
        for at, o in aam.observations(g["metar"]):
            if at.minute not in minutes or (days and at.date().isoformat() not in days):
                continue
            key = at.strftime("%Y-%m-%dT%H:%M")
            hour = at.replace(minute=0).strftime("%Y-%m-%dT%H:%M")
            model = hours.get(hour)
            model_wet = None if model is None else wet_hour(*model)
            hero_wet = None
            if model is not None:
                if hour in shaped:
                    # the quarter just closed: at :20 the one ending at :15, at :50 at :45
                    end = at.replace(minute=at.minute // 15 * 15)
                    qmm = quarters.get(end.strftime("%Y-%m-%dT%H:%M"))
                    hero_wet = None if qmm is None else (
                        qmm >= MEASURABLE_MM - 1e-9 and (model[2] is None or model[2] >= PROBABLE_PCT))
                else:
                    hero_wet = model_wet
            cells = {}
            for lag in lags:
                lk = (at - dt.timedelta(minutes=lag)).strftime("%Y-%m-%dT%H:%M")
                rec = images.get(lk)
                cells[lag] = radar_cell(rec[k] if rec else None, half)
            wx = o["wx"]
            tokens = [t for t in wx.split() if not t.startswith(("VC", "RE"))]
            out.append({
                "icao": st["icao"], "at": at, "seen": o["precip"],
                "drizzle": o["precip"] and any("DZ" in t for t in tokens)
                           and not any(("RA" in t or "SN" in t) for t in tokens),
                "snow": o["snow"], "storm": any("TS" in t for t in tokens),
                "model": model_wet, "hero": hero_wet, "cells": cells,
                "half": "A" if at.date().toordinal() % 2 == 0 else "B",
                "summer": at.month in (5, 6, 7, 8, 9),
            })
    return out


def radar_says(cell, half, threshold, window):
    """True or False, or None when the radar is silent (no image, the airport's pixel blind)."""
    if cell is None:
        return None
    wet, blind = cell
    center = half * side_of(half) + half
    if center in blind:
        return None
    return any(wet.get(i, 0.0) >= threshold - 1e-9 for i in window_indices(half, window))


# --------------------------------------------------------------------------------- l'analisi

def slice_of(icao):
    for name, members in SLICES:
        if icao in members:
            return name
    return None


def compare(rs, half, threshold, window, lag, keep=lambda r: True, model_key="model"):
    """The radar and the model scored on the same reports: those where both answer."""
    radar, model = Score(), Score()
    for r in rs:
        if not keep(r) or r[model_key] is None:
            continue
        said = radar_says(r["cells"][lag], half, threshold, window)
        if said is None:
            continue
        radar.add(said, r["seen"])
        model.add(r[model_key], r["seen"])
    return radar, model


def main(path):
    with gzip.open(path, "rt", encoding="utf-8") as f:
        radar = json.load(f)
    base = os.path.basename(path)
    ground_path = os.path.join(os.path.dirname(path), base.replace("radar-", "radar-metar-", 1))
    with gzip.open(ground_path, "rt", encoding="utf-8") as f:
        ground = json.load(f)
    half = radar["half"]
    rs = rows(radar, ground)
    has_model = any(r["model"] is not None for r in rs)
    has_quarters = any(r["hero"] is not None and r["hero"] != r["model"] for r in rs)

    print(f"RADAR contro METAR e modello, {radar['start']} - {radar['end']}, immagini ai minuti {radar['minutes']}")
    print(f"  immagini nel file {len(radar['images'])}, mancanti nell'archivio {len(radar['missing'])}")
    if not has_model:
        print("  il file dei METAR non ha ancora il modello (measure_radar.py --add-model): solo il radar\n")

    # 1. the sample
    print("\n1. IL CAMPIONE (METAR ai minuti del radar)")
    tally = collections.Counter()
    for r in rs:
        s = slice_of(r["icao"])
        cell = r["cells"][0]
        silent = radar_says(cell, half, 0.1, 1) is None
        tally[(s, r["half"], "oss")] += 1
        tally[(s, r["half"], "bagnate")] += r["seen"]
        tally[(s, r["half"], "radar muto")] += silent
        tally[(s, r["half"], "modello muto")] += r["model"] is None
    for s, _ in SLICES:
        for h in "AB":
            n, w = tally[(s, h, "oss")], tally[(s, h, "bagnate")]
            print(f"  {s:<16} meta' {h}: {n:>6} osservazioni, {w:>5} bagnate ({w / n if n else 0:.1%}), "
                  f"radar muto {tally[(s, h, 'radar muto')]:>5}, modello assente {tally[(s, h, 'modello muto')]:>5}")
    few = [(s, h) for s, _ in SLICES for h in "AB" if tally[(s, h, "bagnate")] < MIN_WET]
    if few:
        print(f"  POCHE osservazioni bagnate (< {MIN_WET}) in {few}: la misura non conclude dove sono poche.")

    # 2. the grid, radar alone (CSI), on A and B
    print("\n2. LA GRIGLIA: CSI del radar senza ritardo, tutta Italia (A sceglie | B verifica)")
    print("   soglia  " + "  ".join(f"{w:>2} km A  {w:>2} km B" for w in WINDOWS))
    best = None
    for t in THRESHOLDS:
        cells = []
        for w in WINDOWS:
            a, _ = compare(rs, half, t, w, 0, lambda r: r["half"] == "A",
                           "model" if has_model else "seen")
            b, _ = compare(rs, half, t, w, 0, lambda r: r["half"] == "B",
                           "model" if has_model else "seen")
            cells.append(f"   {a.csi:4.2f}     {b.csi:4.2f}")
            if best is None or a.csi > best[0]:
                best = (a.csi, t, w)
        print(f"   {t:5.2f}  " + "".join(cells))
    _, t_best, w_best = best
    print(f"\n   scelta su A: soglia {t_best} mm/h, intorno {w_best} km (CSI {best[0]:.2f} su A)")
    for s, members in SLICES:
        sb = None
        for t in THRESHOLDS:
            for w in WINDOWS:
                a, _ = compare(rs, half, t, w, 0, lambda r, m=members: r["half"] == "A" and r["icao"] in m,
                               "model" if has_model else "seen")
                if sb is None or a.csi > sb[0]:
                    sb = (a.csi, t, w)
        print(f"   (per sapere: la coppia migliore su A della sola {s} e' {sb[1]} mm/h, {sb[2]} km, CSI {sb[0]:.2f})")

    if not has_model:
        return 0

    # 3. the gate
    print(f"\n3. IL CANCELLO: meta' B, radar ({t_best} mm/h, {w_best} km) contro l'ora del modello")
    verdicts = {}
    for lag in GATE_LAGS:
        label = "senza ritardo" if lag == 0 else f"immagine di {lag} minuti prima"
        print(f"  {label}:")
        ok = True
        for s, members in SLICES:
            rd, md = compare(rs, half, t_best, w_best, lag, lambda r, m=members: r["half"] == "B" and r["icao"] in m)
            print(rd.row(f"{s}: radar"))
            print(md.row(f"{s}: modello (ora)"))
            if has_quarters:
                _, hd = compare(rs, half, t_best, w_best, lag,
                                lambda r, m=members: r["half"] == "B" and r["icao"] in m, "hero")
                print(hd.row(f"{s}: modello (hero, quarto)"))
            enough = rd.seen >= MIN_WET
            passes = rd.csi >= md.csi + CSI_MARGIN and rd.hss > md.hss
            ok = ok and enough and passes
            print(f"    -> {'passa' if passes else 'NON passa'}"
                  f"{'' if enough else f' (ma solo {rd.seen} bagnate: non conclude)'}")
        verdicts[lag] = ok
    if verdicts[0] and verdicts[30]:
        verdict = "PASSA: il radar batte l'ora del modello nel nord e nel resto, anche con mezz'ora di ritardo"
    elif not verdicts[0]:
        verdict = "NON PASSA: il radar non batte l'ora del modello nemmeno senza ritardo"
    else:
        verdict = ("NON DECISO: passa senza ritardo e non con mezz'ora; l'app vedrebbe 10-16 minuti: "
                   "serve l'immagine di un quarto d'ora prima")
    print(f"\n  VERDETTO secondo la regola scritta: {verdict}")
    print(f"  (con l'immagine di mezz'ora prima soltanto: {'passa' if verdicts[30] else 'NON passa'} "
          f"nel nord e nel resto; all'eta' dell'app, 10-16 minuti, la sezione 6)")

    # 3b. the curve
    print(f"\n3b. LA CURVA DEL RITARDO, tutti i giorni ({t_best} mm/h, {w_best} km): CSI del radar con "
          f"l'immagine di N minuti prima del METAR (negativo: dopo)")
    for s_name, members in SLICES:
        for season, keep in (("estate", lambda r: r["summer"]), ("autunno", lambda r: not r["summer"])):
            line = []
            for lag in LAGS:
                rd, md = compare(rs, half, t_best, w_best, lag, lambda r, m=members, k=keep: r["icao"] in m and k(r))
                line.append(f"{lag:+d}: {rd.csi:4.2f}")
            print(f"  {s_name:<16} {season:<8} modello {md.csi:4.2f}   radar " + "  ".join(line))

    # 4. where they disagree
    print("\n4. DOVE NON CONCORDANO (tutti i giorni, coppia scelta, senza ritardo)")
    for s, members in SLICES + (("tutta Italia", aam.PO_VALLEY | aam.ITALY_SOUTH),):
        d = collections.Counter()
        for r in rs:
            if r["icao"] not in members or r["model"] is None:
                continue
            said = radar_says(r["cells"][0], half, t_best, w_best)
            if said is None or said == r["model"]:
                continue
            d[("radar", said, r["seen"])] += 1
        rw_md = d[("radar", True, True)] + d[("radar", True, False)]
        rd_mw = d[("radar", False, True)] + d[("radar", False, False)]
        print(f"  {s:<16} radar bagnato, modello asciutto: {rw_md:>5}, pioveva in {d[('radar', True, True)]:>5} "
              f"({d[('radar', True, True)] / rw_md if rw_md else 0:.0%})   "
              f"radar asciutto, modello bagnato: {rd_mw:>5}, pioveva in {d[('radar', False, True)]:>5} "
              f"({d[('radar', False, True)] / rd_mw if rd_mw else 0:.0%})")

    # 5. apart
    print("\n5. A PARTE (tutti i giorni, coppia scelta, senza ritardo)")
    groups = (
        ("pioviggine (DZ sola)", lambda r: r["drizzle"]),
        ("neve (SN)", lambda r: r["snow"]),
        ("temporale (TS)", lambda r: r["storm"]),
    )
    for name, keep in groups:
        rd, md = compare(rs, half, t_best, w_best, 0, keep)
        print(f"  {name:<22} osservate {rd.seen:>5}: il radar ne prende {rd.hit:>5} ({rd.pod:4.0%}), "
              f"il modello {md.hit:>5} ({md.pod:4.0%})")
    print("  la stagione:")
    for name, keep in (("estate (mag-set)", lambda r: r["summer"]), ("autunno (ott-dic)", lambda r: not r["summer"])):
        for s, members in SLICES:
            rd, md = compare(rs, half, t_best, w_best, 0, lambda r, k=keep, m=members: k(r) and r["icao"] in m)
            print(rd.row(f"{name}, {s}: radar"))
            print(md.row(f"{name}, {s}: modello"))
    print("  gli aeroporti (radar muto = immagine mancante o pixel non visto):")
    for st in radar["stations"]:
        mine = [r for r in rs if r["icao"] == st["icao"]]
        silent = sum(radar_says(r["cells"][0], half, t_best, w_best) is None for r in mine)
        rd, md = compare(rs, half, t_best, w_best, 0, lambda r, i=st["icao"]: r["icao"] == i)
        print(f"   {st['icao']} {st['name']:<24} muto {silent / len(mine) if mine else 0:4.0%}  bagnate {rd.seen:>4}  "
              f"radar POD {rd.pod:4.0%} FAR {rd.far:4.0%} CSI {rd.csi:4.2f}   "
              f"modello POD {md.pod:4.0%} FAR {md.far:4.0%} CSI {md.csi:4.2f}")

    # 6. the delay
    lag_path = os.path.join(os.path.dirname(path), base.replace("radar-", "radar-lag-", 1))
    if not os.path.exists(lag_path):
        print("\n6. IL RITARDO: manca il file delle immagini ogni 5 minuti (measure_radar.py --lag-days)")
        return 0
    with gzip.open(lag_path, "rt", encoding="utf-8") as f:
        lagged = json.load(f)
    lags = tuple(range(-30, 65, 5))
    lr = rows(lagged, ground, lags)
    print(f"\n6. IL RITARDO ogni 5 minuti: {len(lagged['days'])} giorni bagnati scelti dai METAR, "
          f"{len(lagged['images'])} immagini ({t_best} mm/h, {w_best} km)")
    print("   CSI del radar con l'immagine di N minuti prima del METAR; il modello sulle stesse osservazioni")
    for s_name, members in SLICES + (("tutta Italia", aam.PO_VALLEY | aam.ITALY_SOUTH),):
        for season, keep in (("estate", lambda r: r["summer"]), ("autunno", lambda r: not r["summer"]),
                             ("tutto", lambda r: True)):
            line, peak = [], None
            for lag in lags:
                rd, md = compare(lr, half, t_best, w_best, lag,
                                 lambda r, m=members, k=keep: r["icao"] in m and k(r))
                line.append(f"{lag:+d}:{rd.csi:4.2f}")
                if peak is None or rd.csi > peak[0]:
                    peak = (rd.csi, lag)
            print(f"  {s_name:<16} {season:<8} bagnate {md.seen:>4}  modello {md.csi:4.2f}  picco {peak[1]:+d} min  "
                  + " ".join(line))
    print("\n   il cancello all'eta' dell'app, su questi giorni:")
    for lag in APP_LAGS:
        for s_name, members in SLICES:
            rd, md = compare(lr, half, t_best, w_best, lag, lambda r, m=members: r["icao"] in m)
            passes = rd.csi >= md.csi + CSI_MARGIN and rd.hss > md.hss
            print(rd.row(f"{lag} min, {s_name}: radar"))
            print(md.row(f"{lag} min, {s_name}: modello"))
            print(f"    -> {'passa' if passes else 'NON passa'}")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1]))
