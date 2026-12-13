#!/usr/bin/env python3
"""Analisi della brina del mattino (PLANNING, Fase 19, step 19.1) sul file di
`tools/measure_frost.py`. Nessuna rete: si rifa' con soglie diverse quante volte serve.

**La notte** e' quella che la frase di Oggi guarda gia' («Gelo verso le…», `HeadlineEngine`,
`FROST_UNTIL`): dalle 18 della sera prima alle 10 del mattino, ora locale (Europe/Zurich). Una
notte conta solo se l'osservazione ne copre almeno l'80%, e la previsione altrettanto.

**Quel che si e' visto**, due bersagli:

- **A, il suolo gelato**: la minima dell'aria a 5 cm sull'erba a 0 °C o meno in qualche ora
  della notte. E' quel che MeteoSwiss misura, e l'approssimazione della brina che si usa: non e'
  il vetro, e lo si scrive;
- **B, il suolo gelato e saturo**: in una stessa ora il suolo a 0 °C o meno e la rugiada a 2 m
  non piu' di 1 °C sotto il suolo, cioe' l'aria abbastanza umida da posare ghiaccio. Un
  controllo di sensibilita': il grado di tolleranza e' una scelta, l'erba e' piu' fredda dei
  5 cm.

**Le regole** in gara, sulla previsione delle stesse ore:

- **R0, oggi**: l'aria a 2 m a 0 °C o meno (la frase, la riga della minima, l'idea d'allerta);
- **R1, la superficie del modello**: `soil_temperature_0cm` a 0 °C o meno (solo il giorno 1:
  le corse precedenti non la portano);
- **Rk, l'irraggiamento**: in qualche ora `t2 - k * sereno * calmo <= 0`, dove `sereno` e'
  `1 - copertura/100` e `calmo` e' 1 col vento a `w` km/h o meno, 0 altrimenti; con o senza la
  condizione d'umidita' `t2 - rugiada <= d`. Con k = 0 e' R0. La griglia si sceglie
  sull'inverno, in pianura e nelle valli, per l'HSS sul bersaglio A al giorno 1, e si legge
  poi sull'autunno, che non l'ha vista.

Punteggi: POD (le notti viste che la regola ha detto), FAR (le notti dette che non c'erano),
CSI, HSS (contro il caso, come per la nebbia, STATES §11), bias (dette / viste).

**Il mattino** (`--morning`, 9 dic 2026, PLANNING «La brina del mattino: la variante misurata»): le
frasi promettono il mattino («brina al mattino», «sul vetro dell'auto al mattino»), e il bersaglio
A e' la notte. Il bersaglio M e' l'erba a 0 °C o meno nelle ore in cui si guarda, da due ore prima
dell'alba del luogo a un'ora dopo (l'alba di NOAA, sulle coordinate della stazione). Contro M si
leggono la regola dell'app, la variante che chiede il suolo gelato in quelle stesse ore (o da una o
tre ore prima dell'alba), e tre forme piu' rigide (k = 5, due ore di fila, l'aria vicina alla
rugiada), anche sulle sole notti in cui la previsione tiene l'aria sopra zero: quelle della brina.

**La brina e l'umidita'** (`--brina`, 13 dic 2026, PLANNING «La frase del giorno dopo la review»):
la parola «brina» promette ghiaccio posato, e il ghiaccio si posa solo se il suolo scende sotto il
punto di brina dell'aria. Sulle notti della brina (l'aria prevista sopra zero tutta la notte) si
legge la regola dell'app contro la stessa regola con la condizione di deposito nella stessa ora:
il suolo stimato (`t2 - 6 * sereno * calmo`) non piu' di `d` gradi sopra il punto di brina della
rugiada prevista (Magnus, sull'acqua e sul ghiaccio), con `d` da 0 a 6. I bersagli: A, e B con la
tolleranza di 0 e di 1 °C (B0, B1), che e' il bersaglio giusto per la parola.

    python tools/analyze_frost.py
    python tools/analyze_frost.py tools/measurements/frost-2025-10-01-2026-11-30.json.gz
    python tools/analyze_frost.py --morning
    python tools/analyze_frost.py --brina
"""

import argparse
import datetime as dt
import glob
import gzip
import itertools
import json
import math
import os
import sys
from zoneinfo import ZoneInfo

LOCAL = ZoneInfo("Europe/Zurich")
UTC = dt.timezone.utc
EVENING, MORNING = 18, 10
COVERAGE = 0.8
SATURATION_TOLERANCE = 1.0

LOWLAND = ("insubria", "plateau", "valleys")
SLICES = [("insubria", ("insubria",)), ("altopiano", ("plateau",)), ("valli", ("valleys",)),
          ("montagna", ("mountains",)), ("pianura e valli", LOWLAND)]
PERIOD_NAMES = ["inverno 2025-26", "autunno 2026"]

# Up to 10: the first run (1 Dec 2026) stopped at 6 and chose 6, a value on the grid's edge.
GRID_K = list(range(0, 11))
# 12 km/h is the calm the fog already reads (STATES, `FOG_CALM_KPH`).
GRID_WIND = [5, 10, 12, 15, 20, None]
GRID_DEW = [None, 2, 3, 5]


def nights(period):
    """(morning date, hour indices) for every night wholly inside the period."""
    first = dt.datetime.fromisoformat(period["start"]).replace(tzinfo=UTC)
    day = dt.date.fromisoformat(period["start"]) + dt.timedelta(days=1)
    last = dt.date.fromisoformat(period["end"])
    while day <= last:
        start = dt.datetime.combine(day - dt.timedelta(days=1), dt.time(EVENING), LOCAL)
        end = dt.datetime.combine(day, dt.time(MORNING), LOCAL)
        a = int((start - first).total_seconds() // 3600)
        b = int((end - first).total_seconds() // 3600)
        if a >= 0 and b <= period["hours"]:
            yield day, range(a, b)
        day += dt.timedelta(days=1)


def covered(series, hours):
    return series is not None and sum(series[i] is not None for i in hours) >= COVERAGE * len(hours)


def observed(obs, hours):
    """(A, B, air) for one night, or None when the station saw too little of it."""
    t5, td, t2 = obs["t5_min"], obs["td"], obs["t2_min"]
    if not covered(t5, hours):
        return None
    ground = any(t5[i] is not None and t5[i] <= 0 for i in hours)
    saturated = None
    if covered(td, hours):
        saturated = any(t5[i] is not None and td[i] is not None and t5[i] <= 0
                        and td[i] - t5[i] >= -SATURATION_TOLERANCE for i in hours)
    air = any(t2[i] is not None and t2[i] <= 0 for i in hours) if covered(t2, hours) else None
    return ground, saturated, air


def radiative(k, wind_cap, dew_gap):
    """The rule Rk: some hour where the air less k degrees of clear, calm sky is at 0 °C or
    under, and (with a dew gap) the air is that close to its dew point."""
    def rule(fc, hours):
        t2, cc, wind, td = fc.get("t2"), fc.get("cc"), fc.get("wind"), fc.get("td")
        needed = [t2] + ([cc, wind] if k else []) + ([td] if dew_gap is not None else [])
        if not all(covered(series, hours) for series in needed):
            return None
        for i in hours:
            if t2[i] is None:
                continue
            cooling = 0.0
            if k:
                if cc[i] is None or wind[i] is None:
                    continue
                calm = wind_cap is None or wind[i] <= wind_cap
                cooling = k * (1 - cc[i] / 100) * (1 if calm else 0)
            if t2[i] - cooling > 0:
                continue
            if dew_gap is not None and (td[i] is None or t2[i] - td[i] > dew_gap):
                continue
            return True
        return False
    return rule


def surface(fc, hours):
    soil = fc.get("soil0")
    if not covered(soil, hours):
        return None
    return any(soil[i] is not None and soil[i] <= 0 for i in hours)


def rule_name(k, wind_cap, dew_gap):
    if k == 0 and dew_gap is None:
        return "R0 aria <= 0"
    parts = [f"k={k}"]
    if k:
        parts.append(f"vento<={wind_cap}" if wind_cap is not None else "vento qualsiasi")
    if dew_gap is not None:
        parts.append(f"t2-rugiada<={dew_gap}")
    return "Rk " + ", ".join(parts)


def grid():
    seen = set()
    for k, wind_cap, dew_gap in itertools.product(GRID_K, GRID_WIND, GRID_DEW):
        key = (k, wind_cap if k else None, dew_gap)
        if key in seen:
            continue
        seen.add(key)
        yield key


class Table:
    """The contingency counts of one rule on one set of nights."""

    def __init__(self):
        self.a = self.b = self.c = self.d = 0

    def add(self, said, seen):
        if said and seen:
            self.a += 1
        elif said:
            self.b += 1
        elif seen:
            self.c += 1
        else:
            self.d += 1

    @property
    def n(self):
        return self.a + self.b + self.c + self.d

    def scores(self):
        a, b, c, d = self.a, self.b, self.c, self.d
        pod = a / (a + c) if a + c else float("nan")
        far = b / (a + b) if a + b else float("nan")
        csi = a / (a + b + c) if a + b + c else float("nan")
        den = (a + c) * (c + d) + (a + b) * (b + d)
        hss = 2 * (a * d - b * c) / den if den else float("nan")
        bias = (a + b) / (a + c) if a + c else float("nan")
        return pod, far, csi, hss, bias


def evaluate(document, rule, lead, target, period_index, parts):
    """The table of [rule] at [lead] against [target] (0 = A, 1 = B) on the nights of one
    period at the stations of [parts]."""
    table = Table()
    for station in document["stations"]:
        if station["slice"] not in parts:
            continue
        period = station["periods"][period_index]
        fc = period.get(lead) or {}
        for _, hours in nights(period):
            seen = observed(period["obs"], hours)
            if seen is None or seen[target] is None:
                continue
            said = rule(fc, hours)
            if said is None:
                continue
            table.add(said, seen[target])
    return table


def row(label, table):
    pod, far, csi, hss, bias = table.scores()
    return (f"| {label} | {table.n} | {table.a + table.c} | {table.a + table.b} | {table.a} | "
            f"{pod:.2f} | {far:.2f} | {csi:.2f} | {hss:.2f} | {bias:.2f} |")


HEADER = ("| | notti | viste | dette | colpite | POD | FAR | CSI | HSS | bias |\n"
          "|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|")


def base_rates(document):
    print("## Le notti viste: il suolo e l'aria (osservati)\n")
    print("| fetta | periodo | notti | suolo <= 0 | saturo | aria <= 0 |")
    print("|---|---|---:|---:|---:|---:|")
    for name, parts in SLICES:
        for p, period_name in enumerate(PERIOD_NAMES):
            n = ground = saturated = air = 0
            for station in document["stations"]:
                if station["slice"] not in parts:
                    continue
                period = station["periods"][p]
                for _, hours in nights(period):
                    seen = observed(period["obs"], hours)
                    if seen is None:
                        continue
                    n += 1
                    ground += seen[0]
                    saturated += bool(seen[1])
                    air += bool(seen[2])
            print(f"| {name} | {period_name} | {n} | {ground} | {saturated} | {air} |")
    print()


def use_mean_cloud(document):
    """Replaces every forecast's cover with the mean of `best_match`'s and the witnesses' that
    have the hour, rounded to the percent: the cover an hour of the app carries since 22 Nov
    2026 (`ModelMean.sky`). `best_match`'s missing leaves the hour missing, as in the app.
    False when the file has no witnesses (a file from before 19.2)."""
    found = False
    for station in document["stations"]:
        for period in station["periods"]:
            for lead in ("day0", "day1"):
                fc = period.get(lead) or {}
                witnesses = [s for s in (fc.get("witness_cc") or {}).values() if s]
                if fc.get("cc") is None or not witnesses:
                    continue
                found = True
                mean = []
                for i, own in enumerate(fc["cc"]):
                    if own is None:
                        mean.append(None)
                        continue
                    values = [own] + [s[i] for s in witnesses if s[i] is not None]
                    mean.append(int(sum(values) / len(values) + 0.5))
                fc["cc"] = mean
    return found


def sunrise(lat, lon, day):
    """NOAA's sunrise (zenith 90.833 degrees) for [day], UTC; None in a polar night or day."""
    gamma = 2 * math.pi / 365 * (day.timetuple().tm_yday - 1)
    eqt = 229.18 * (0.000075 + 0.001868 * math.cos(gamma) - 0.032077 * math.sin(gamma)
                    - 0.014615 * math.cos(2 * gamma) - 0.040849 * math.sin(2 * gamma))
    decl = (0.006918 - 0.399912 * math.cos(gamma) + 0.070257 * math.sin(gamma)
            - 0.006758 * math.cos(2 * gamma) + 0.000907 * math.sin(2 * gamma)
            - 0.002697 * math.cos(3 * gamma) + 0.00148 * math.sin(3 * gamma))
    x = (math.cos(math.radians(90.833)) / (math.cos(math.radians(lat)) * math.cos(decl))
         - math.tan(math.radians(lat)) * math.tan(decl))
    if abs(x) > 1:
        return None
    minutes = 720 - 4 * (lon + math.degrees(math.acos(x))) - eqt
    return dt.datetime.combine(day, dt.time(0), UTC) + dt.timedelta(minutes=minutes)


def dawn_hours(period, station, day, before, after=1):
    """The hour indices whose start lies from [before] hours before the station's dawn to
    [after] hours after it: the morning a reader looks at the grass and the car."""
    first = dt.datetime.fromisoformat(period["start"]).replace(tzinfo=UTC)
    rise = sunrise(station["lat"], station["lon"], day)
    if rise is None:
        return range(0)
    a = math.ceil((rise - dt.timedelta(hours=before) - first).total_seconds() / 3600)
    b = math.ceil((rise + dt.timedelta(hours=after) - first).total_seconds() / 3600)
    return range(max(a, 0), min(b, period["hours"]))


def frozen_morning(obs, hours):
    """M: the grass at 0 °C or less in some hour of the morning, or None when the station saw
    too little of it."""
    seen = [obs["t5_min"][i] for i in hours if obs["t5_min"][i] is not None]
    if not seen or len(seen) < 0.6 * len(hours):
        return None
    return any(value <= 0 for value in seen)


def stricter(k=6, consecutive=1, dew_gap=None):
    """The app's rule (k = 6, calm at 12 km/h) made stricter one way at a time: a smaller k, a
    frost of [consecutive] hours in a row, or the air within [dew_gap] of its dew point."""
    def rule(fc, hours):
        t2, cc, wind, td = fc["t2"], fc["cc"], fc["wind"], fc["td"]
        if sum(t2[i] is not None for i in hours) < COVERAGE * len(hours):
            return None
        run = 0
        for i in hours:
            ok = False
            if t2[i] is not None:
                calm = wind[i] is not None and wind[i] <= 12
                clear = 0.0 if cc[i] is None else 1 - cc[i] / 100
                ok = t2[i] - (k * clear if calm else 0) <= 0
                if ok and dew_gap is not None:
                    ok = td[i] is not None and t2[i] - td[i] <= dew_gap
            run = run + 1 if ok else 0
            if run >= consecutive:
                return True
        return False
    return rule


def morning(document):
    """The rule against the morning (M) and the night (A), and the variants (`--morning`)."""
    app = stricter()
    rules = [("regola dell'app (la notte)", lambda fc, hours, dawn: app(fc, hours))]
    for before in (1, 2, 3):
        rules.append((f"variante: il suolo gelato da {before} h prima dell'alba a 1 h dopo",
                      lambda fc, hours, dawn, before=before: app(fc, [i for i in dawn[before] if i in hours])
                      if any(i in hours for i in dawn[before]) else None))
    for label, rule in (("k = 5", stricter(k=5)), ("due ore di fila", stricter(consecutive=2)),
                        ("aria - rugiada <= 3", stricter(dew_gap=3))):
        rules.append((label, lambda fc, hours, dawn, rule=rule: rule(fc, hours)))
    for brina in (False, True):
        title = "solo le notti della brina (l'aria prevista sopra zero)" if brina else "tutte le notti"
        print(f"## Il mattino: {title}\n")
        print("| fetta | periodo | anticipo | regola | bersaglio | notti | viste | dette | colpite | "
              "POD | FAR | CSI | HSS | bias |")
        print("|---|---|---|---|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|")
        for name, parts in (("insubria", ("insubria",)), ("pianura e valli", LOWLAND)):
            for p, period_name in enumerate(PERIOD_NAMES):
                for lead in ("day0", "day1"):
                    for label, rule in rules:
                        tables = {"M": Table(), "A": Table()}
                        for station in document["stations"]:
                            if station["slice"] not in parts:
                                continue
                            period = station["periods"][p]
                            fc = period.get(lead) or {}
                            if not fc.get("t2"):
                                continue
                            for day, hours in nights(period):
                                night = observed(period["obs"], hours)
                                if night is None:
                                    continue
                                if brina and any(fc["t2"][i] is not None and fc["t2"][i] <= 0 for i in hours):
                                    continue
                                dawn = {b: dawn_hours(period, station, day, b) for b in (1, 2, 3)}
                                said = rule(fc, hours, dawn)
                                if said is None:
                                    continue
                                tables["A"].add(said, night[0])
                                seen = frozen_morning(period["obs"], dawn[2])
                                if seen is not None:
                                    tables["M"].add(said, seen)
                        day_name = "giorno 1" if lead == "day0" else "un giorno prima"
                        for target in ("M", "A"):
                            print(row(f"{name} | {period_name} | {day_name} | {label} | {target}",
                                      tables[target]))
        print()


def frost_point(td):
    """The frost point (°C) of air whose dew point over water is [td]: Magnus's vapour pressure
    over water (WMO, 6.112 hPa, 17.62, 243.12) solved over ice (22.46, 272.62)."""
    e = 6.112 * math.exp(17.62 * td / (243.12 + td))
    x = math.log(e / 6.112)
    return 272.62 * x / (22.46 - x)


def deposition(gap=None):
    """The app's rule (k = 6, calm at 12 km/h) with, when [gap] is given, the ground estimate no
    more than [gap] degrees over the frost point of the forecast dew point in the same hour."""
    def rule(fc, hours):
        t2, cc, wind, td = fc["t2"], fc["cc"], fc["wind"], fc["td"]
        if sum(t2[i] is not None for i in hours) < COVERAGE * len(hours):
            return None
        for i in hours:
            if t2[i] is None:
                continue
            calm = wind[i] is not None and wind[i] <= 12
            clear = 0.0 if cc[i] is None else 1 - cc[i] / 100
            ground = t2[i] - (6 * clear if calm else 0)
            if ground > 0:
                continue
            # A missing dew point is no dry air: the hour keeps the app's rule.
            if gap is not None and t2[i] > 0 and td[i] is not None and ground > frost_point(td[i]) + gap:
                continue
            return True
        return False
    return rule


def brina(document):
    """The app's rule against the same with the deposition test, on the brina's nights (`--brina`)."""
    rules = [("regola dell'app", deposition())] + [(f"suolo <= brina + {d}", deposition(d)) for d in range(0, 7)]
    print("## La brina e l'umidita': solo le notti della brina (l'aria prevista sopra zero)\n")
    print("| fetta | periodo | anticipo | regola | bersaglio | notti | viste | dette | colpite | "
          "POD | FAR | CSI | HSS | bias |")
    print("|---|---|---|---|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|")
    for name, parts in SLICES:
        for p, period_name in enumerate(PERIOD_NAMES):
            for lead in ("day0", "day1"):
                for label, rule in rules:
                    tables = {"A": Table(), "B0": Table(), "B1": Table()}
                    for station in document["stations"]:
                        if station["slice"] not in parts:
                            continue
                        period = station["periods"][p]
                        fc = period.get(lead) or {}
                        if not fc.get("t2") or not fc.get("td"):
                            continue
                        obs = period["obs"]
                        for _, hours in nights(period):
                            if any(fc["t2"][i] is not None and fc["t2"][i] <= 0 for i in hours):
                                continue
                            if not covered(obs["t5_min"], hours) or not covered(obs["td"], hours):
                                continue
                            said = rule(fc, hours)
                            if said is None:
                                continue
                            t5, td = obs["t5_min"], obs["td"]
                            frozen = [i for i in hours if t5[i] is not None and t5[i] <= 0]
                            tables["A"].add(said, bool(frozen))
                            for key, tolerance in (("B0", 0.0), ("B1", 1.0)):
                                tables[key].add(said, any(td[i] is not None and td[i] - t5[i] >= -tolerance
                                                          for i in frozen))
                    day_name = "giorno 1" if lead == "day0" else "un giorno prima"
                    for target in ("B1", "B0", "A"):
                        print(row(f"{name} | {period_name} | {day_name} | {label} | {target}", tables[target]))
    print()


def has_forecasts(document):
    return any(period.get("day0") for station in document["stations"]
               for period in station["periods"])


def main():
    parser = argparse.ArgumentParser(description=__doc__.split("\n")[0])
    parser.add_argument("file", nargs="?", help="il file di measure_frost.py (l'ultimo se manca)")
    parser.add_argument("--top", type=int, default=8, help="quante regole della griglia stampare")
    parser.add_argument("--cloud", choices=("mean", "best"), default="mean",
                        help="la copertura dell'app, la media dei tre modelli (di norma), o "
                             "quella del solo best_match, su cui e' stato misurato il 19.1")
    parser.add_argument("--morning", action="store_true",
                        help="la regola contro la brina del mattino, la variante dell'alba e le "
                             "forme piu' rigide (9 dic 2026)")
    parser.add_argument("--brina", action="store_true",
                        help="la regola contro il suolo gelato e saturo, con e senza la condizione "
                             "di deposito sul punto di brina previsto (13 dic 2026)")
    parser.add_argument("--rule", help="la regola da leggere al posto della scelta della "
                                       "griglia: k,vento (es. 5,12; vento 'any' per nessuna soglia)")
    args = parser.parse_args()
    path = args.file or sorted(glob.glob(os.path.join(
        os.path.dirname(os.path.abspath(__file__)), "measurements", "frost-*.json.gz")))[-1]
    with gzip.open(path, "rt", encoding="utf-8") as handle:
        document = json.load(handle)
    cloud = "best_match"
    if args.cloud == "mean":
        cloud = "la media dei tre modelli" if use_mean_cloud(document) else \
            "best_match (il file non ha i testimoni)"
    print(f"# {os.path.basename(path)}, {len(document['stations'])} stazioni, "
          f"copertura: {cloud}\n")

    if args.morning:
        morning(document)
        return
    if args.brina:
        brina(document)
        return
    base_rates(document)
    if not has_forecasts(document):
        print("Nessuna previsione nel file: solo le osservazioni.")
        return

    # The grid, chosen on the winter, lowland and valleys, target A, day 1.
    ranked = []
    for key in grid():
        table = evaluate(document, radiative(*key), "day0", 0, 0, LOWLAND)
        ranked.append((table.scores()[3], key, table))
    # A tie goes to the rule with fewer conditions: a wind cap or a dew gap that changes no
    # night is a threshold with no reason.
    ranked.sort(key=lambda item: (-round(item[0], 4),
                                  (item[1][1] is not None) + (item[1][2] is not None),
                                  item[1][0]))
    print("## La griglia sull'inverno (pianura e valli, suolo gelato, giorno 1), per HSS\n")
    print(HEADER)
    for _, key, table in ranked[:args.top]:
        print(row(rule_name(*key), table))
    r0 = next(table for _, key, table in ranked if key == (0, None, None))
    print(row(rule_name(0, None, None) + " (oggi)", r0))
    print()
    best = ranked[0][1]
    chosen = "scelta"
    if args.rule:
        k, wind = args.rule.split(",")
        best = (int(k), None if wind == "any" else int(wind), None)
        chosen = "regola dell'app"

    # The curve: for every k its best wind cap and dew gap on the winter, and what that rule
    # does on the autumn it did not see. A peak inside the grid, not on its edge, is a choice.
    print("## La curva di k (pianura e valli, suolo gelato, giorno 1)\n")
    print("| k | la migliore sull'inverno | HSS inverno | HSS autunno | HSS autunno, Insubria |")
    print("|---:|---|---:|---:|---:|")
    for k in GRID_K:
        top = next(item for item in ranked if item[1][0] == k)
        rule = radiative(*top[1])
        autumn = evaluate(document, rule, "day0", 0, 1, LOWLAND).scores()[3]
        insubria = evaluate(document, rule, "day0", 0, 1, ("insubria",)).scores()[3]
        print(f"| {k} | {rule_name(*top[1])} | {top[0]:.2f} | {autumn:.2f} | {insubria:.2f} |")
    print()

    contenders = [("R0 aria <= 0 (oggi)", radiative(0, None, None), ("day0", "day1")),
                  ("R1 superficie del modello <= 0", surface, ("day0",)),
                  (rule_name(*best) + f" ({chosen})", radiative(*best), ("day0", "day1"))]
    for target, target_name in ((0, "A, suolo gelato"), (1, "B, suolo gelato e saturo")):
        for p, period_name in enumerate(PERIOD_NAMES):
            print(f"## {target_name}: {period_name}\n")
            print(HEADER)
            for name, parts in SLICES:
                for label, rule, leads in contenders:
                    for lead in leads:
                        day = "giorno 1" if lead == "day0" else "un giorno prima"
                        table = evaluate(document, rule, lead, target, p, parts)
                        if table.n:
                            print(row(f"{name} · {label} · {day}", table))
            print()


if __name__ == "__main__":
    sys.exit(main())
