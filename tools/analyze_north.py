#!/usr/bin/env python3
"""I modelli a km al Nord, Milano per prima: l'analisi e il verdetto (PLANNING, «Il Nord prima di
tutto, Milano come riferimento», 16 dic 2026, «I modelli a km al Nord: il criterio, scritto prima
dei dati»).

Legge i file di tools/measure_north.py e applica il criterio cosi' com'e' scritto: per ogni cella
(un modello a km, una fascia, un giorno di anticipo) la temperatura e la pioggia, contro
`best_match` sulle stesse ore. Stampa accanto, senza decidere, ICON-D2 e ICON-EU, ogni stazione,
la notte e il giorno, l'errore con il segno, POD e FAR.

    python tools/analyze_north.py tools/measurements/north-*.json.gz

Solo libreria standard di Python 3.8+.
"""

import argparse
import datetime as dt
import glob
import gzip
import json
import random
import sys

KM_MODELS = ["meteoswiss_icon_ch1", "meteoswiss_icon_ch2", "italia_meteo_arpae_icon_2i"]
PRINTED = ["icon_d2", "icon_eu"]
SHORT = {"best_match": "best_match", "icon_d2": "ICON-D2", "icon_eu": "ICON-EU",
         "meteoswiss_icon_ch1": "ICON-CH1", "meteoswiss_icon_ch2": "ICON-CH2",
         "italia_meteo_arpae_icon_2i": "ICON-2I"}
BANDS = ["pianura", "rilievo", "montagna"]
DECIDING = ("winter", "summer")
MILAN_PERIODS = ("summer", "autumn")

# The criterion's numbers.
T_GAIN_C = 0.15
EXTREMES_WORSE_C = 0.05
MILAN_WORSE_C = 0.05
CSI_GAIN = 0.03
MILAN_CSI_WORSE = 0.02
MIN_WET = 30
MIN_STATIONS = 3
MIN_HOURS = 1000
MIN_DAY_HOURS = 18
WET_MODEL_MM = 0.1
WET_GAUGE_MM = 0.2
BLOCK_DAYS = 7
RESAMPLES = 2000
SEED = 20261216


# --------------------------------------------------------------------------------------- dati

def load(paths):
    periods = {}
    for path in paths:
        with gzip.open(path, "rt", encoding="utf-8") as f:
            data = json.load(f)
        periods[data["period"]["name"]] = data
    return periods


def model_t(st, day, model):
    """The model's temperature as the station's observation is made: the instant, or the mean
    of the hour that ends at i for MeteoSwiss."""
    fc = st["fc"].get(f"day{day}", {}).get(model)
    series = fc and fc.get("t")
    if not series:
        return None
    if st["network"] != "swiss":
        return series
    return [None] + [None if a is None or b is None else (a + b) / 2
                     for a, b in zip(series, series[1:])]


def model_p(st, day, model):
    fc = st["fc"].get(f"day{day}", {}).get(model)
    return fc and fc.get("p")


def obs_wet(st, i):
    v = st["obs"]["p"][i]
    if v is None:
        return None
    return v >= 0.5 if st["network"] == "metar" else v >= WET_GAUGE_MM - 1e-9


# ------------------------------------------------------------------------------ le unita' di conto

class Tally:
    """Sums per block of seven days: what a cell and its bootstrap are made of."""

    def __init__(self):
        self.blocks = {}

    def block(self, period, day_index):
        key = (period, day_index // BLOCK_DAYS)
        return self.blocks.setdefault(key, {
            "n": 0, "ex": 0.0, "eb": 0.0, "sx": 0.0, "sb": 0.0,       # hourly temperature
            "nn": 0, "exn": 0.0, "ebn": 0.0,                           # night hours (18-06 UTC)
            "nd": 0, "exmin": 0.0, "ebmin": 0.0, "exmax": 0.0, "ebmax": 0.0,  # days
            "hx": 0, "mx": 0, "fx": 0, "hb": 0, "mb": 0, "fb": 0, "wet": 0,   # wet hours
            "stations": set(), "wet_stations": set(),
        })

    def total(self, periods=None):
        out = {}
        for (period, _), b in self.blocks.items():
            if periods and period not in periods:
                continue
            for k, v in b.items():
                if isinstance(v, set):
                    out.setdefault(k, set()).update(v)
                else:
                    out[k] = out.get(k, 0) + v
        return out


def tally_station(tally, period, st, day, model):
    xt, bt = model_t(st, day, model), model_t(st, day, "best_match")
    xp, bp = model_p(st, day, model), model_p(st, day, "best_match")
    ot = st["obs"]["t"]
    count = len(ot)
    if xt and bt:
        for d in range(count // 24):
            hours = []
            for i in range(d * 24, d * 24 + 24):
                o, x, b = ot[i], xt[i], bt[i]
                if o is None or x is None or b is None:
                    continue
                hours.append((o, x, b))
                blk = tally.block(period, d)
                blk["n"] += 1
                blk["ex"] += abs(x - o)
                blk["eb"] += abs(b - o)
                blk["sx"] += x - o
                blk["sb"] += b - o
                blk["stations"].add(st["id"])
                if i % 24 >= 18 or i % 24 < 6:
                    blk["nn"] += 1
                    blk["exn"] += abs(x - o)
                    blk["ebn"] += abs(b - o)
            if len(hours) >= MIN_DAY_HOURS:
                blk = tally.block(period, d)
                o_min, o_max = min(h[0] for h in hours), max(h[0] for h in hours)
                blk["nd"] += 1
                blk["exmin"] += abs(min(h[1] for h in hours) - o_min)
                blk["ebmin"] += abs(min(h[2] for h in hours) - o_min)
                blk["exmax"] += abs(max(h[1] for h in hours) - o_max)
                blk["ebmax"] += abs(max(h[2] for h in hours) - o_max)
    if xp and bp:
        for i in range(count):
            w = obs_wet(st, i)
            if w is None or xp[i] is None or bp[i] is None:
                continue
            blk = tally.block(period, i // 24)
            xw, bw = xp[i] >= WET_MODEL_MM - 1e-9, bp[i] >= WET_MODEL_MM - 1e-9
            blk["wet"] += w
            if w:
                blk["wet_stations"].add(st["id"])
            for wet_model, h, m, f in ((xw, "hx", "mx", "fx"), (bw, "hb", "mb", "fb")):
                if wet_model and w:
                    blk[h] += 1
                elif w:
                    blk[m] += 1
                elif wet_model:
                    blk[f] += 1


def mae_gain(t):
    return (t["eb"] - t["ex"]) / t["n"] if t["n"] else None


def csi(h, m, f):
    return h / (h + m + f) if h + m + f else None


def csi_gain(t):
    a, b = csi(t["hx"], t["mx"], t["fx"]), csi(t["hb"], t["mb"], t["fb"])
    return None if a is None or b is None else a - b


def bootstrap(tally, periods, stat, rng):
    """The 95% interval of [stat] over block resamplings, each period resampled within itself."""
    by_period = {}
    for (period, _), b in tally.blocks.items():
        if period in periods:
            by_period.setdefault(period, []).append(b)
    if not by_period:
        return None
    values = []
    for _ in range(RESAMPLES):
        acc = {}
        for blocks in by_period.values():
            for _ in range(len(blocks)):
                b = blocks[rng.randrange(len(blocks))]
                for k, v in b.items():
                    if not isinstance(v, set):
                        acc[k] = acc.get(k, 0) + v
        s = stat(acc)
        if s is not None:
            values.append(s)
    if len(values) < RESAMPLES // 2:
        return None
    values.sort()
    return values[int(0.025 * len(values))], values[int(0.975 * len(values)) - 1]


# ------------------------------------------------------------------------------------- le celle

def tallies(periods, band, day, model, milan_only=False, which=None):
    t = Tally()
    for name, data in periods.items():
        if which and name not in which:
            continue
        for st in data["stations"].values():
            if milan_only and not st.get("milan"):
                continue
            if not milan_only:
                if st["terrain"]["band"] != band:
                    continue
                # The autumn is downloaded for Milan's second season only (criterion).
                if name == "autumn":
                    continue
            tally_station(t, name, st, day, model)
    return t


def fmt(v, digits=2, sign=True):
    if v is None:
        return "—"
    return f"{v:+.{digits}f}" if sign else f"{v:.{digits}f}"


def verdict(periods, rng):
    print("\n## Il verdetto, cella per cella\n")
    print("Temperatura: guadagno orario per periodo (best_match − modello, °C; serve ≥ +0,15 in "
          "inverno e in estate), intervallo al 95% sui due insieme, minima e massima (modello − "
          "best_match, ≤ +0,05), Milano città in pianura (≤ +0,05). Pioggia: ΔCSI per periodo "
          "(≥ +0,03, con ≥ 30 ore bagnate), intervallo, Milano (≥ −0,02).\n")
    print("| Modello | Fascia | Giorno | Staz. | Ore inv. / est. | ΔT inv. | ΔT est. | IC 95% | "
          "Δmin | Δmax | Milano ΔT | **T** | Bagnate inv./est. | ΔCSI inv. | ΔCSI est. | IC 95% | "
          "Milano ΔCSI | **Pioggia** |")
    print("|" + "---|" * 18)
    passed = []
    for model in KM_MODELS:
        last = max((int(k[3:]) for data in periods.values() for st in data["stations"].values()
                    for k, v in st["fc"].items() if (v.get(model) or {}).get("t")), default=0)
        for band in BANDS:
            for day in range(1, last + 1):
                t = tallies(periods, band, day, model)
                per = {p: t.total([p]) for p in DECIDING}
                both = t.total(DECIDING)
                if not both.get("n"):
                    continue
                enough = all(per[p].get("n", 0) >= MIN_HOURS
                             and len(per[p].get("stations", ())) >= MIN_STATIONS for p in DECIDING)
                gains = {p: mae_gain(per[p]) if per[p].get("n") else None for p in DECIDING}
                ci = bootstrap(t, DECIDING, mae_gain, rng)
                dmin = (both["exmin"] - both["ebmin"]) / both["nd"] if both.get("nd") else None
                dmax = (both["exmax"] - both["ebmax"]) / both["nd"] if both.get("nd") else None
                milan = None
                if band == "pianura":
                    mt = tallies(periods, band, day, model, milan_only=True,
                                 which=MILAN_PERIODS).total()
                    milan = -mae_gain(mt) if mt.get("n") else None
                if not enough:
                    t_verdict = "non decide"
                else:
                    ok = (all(gains[p] is not None and gains[p] >= T_GAIN_C - 1e-9 for p in DECIDING)
                          and ci is not None and ci[0] > 0
                          and dmin is not None and dmin <= EXTREMES_WORSE_C + 1e-9
                          and dmax is not None and dmax <= EXTREMES_WORSE_C + 1e-9
                          and (band != "pianura" or (milan is not None
                                                     and milan <= MILAN_WORSE_C + 1e-9)))
                    t_verdict = "**entra**" if ok else "no"
                # Rain.
                wet = {p: per[p].get("wet", 0) for p in DECIDING}
                cg = {p: csi_gain(per[p]) if per[p].get("n") or per[p].get("wet") else None
                      for p in DECIDING}
                cci = bootstrap(t, DECIDING, csi_gain, rng)
                mc = None
                if band == "pianura":
                    mt = tallies(periods, band, day, model, milan_only=True,
                                 which=MILAN_PERIODS).total()
                    mc = csi_gain(mt) if mt else None
                if any(wet[p] < MIN_WET for p in DECIDING) or not enough:
                    p_verdict = "non decide"
                else:
                    ok = (all(cg[p] is not None and cg[p] >= CSI_GAIN - 1e-9 for p in DECIDING)
                          and cci is not None and cci[0] > 0
                          and (band != "pianura" or (mc is not None and mc >= -MILAN_CSI_WORSE - 1e-9)))
                    p_verdict = "**entra**" if ok else "no"
                if "entra" in t_verdict:
                    passed.append((model, band, day, "temperatura", gains))
                if "entra" in p_verdict:
                    passed.append((model, band, day, "pioggia", cg))
                print(f"| {SHORT[model]} | {band} | {day} | {len(both.get('stations', ()))} | "
                      f"{per['winter'].get('n', 0)} / {per['summer'].get('n', 0)} | "
                      f"{fmt(gains['winter'])} | {fmt(gains['summer'])} | "
                      f"{'—' if ci is None else f'{ci[0]:+.2f}…{ci[1]:+.2f}'} | {fmt(dmin)} | "
                      f"{fmt(dmax)} | {fmt(milan)} | {t_verdict} | {wet['winter']} / {wet['summer']} | "
                      f"{fmt(cg['winter'], 3)} | {fmt(cg['summer'], 3)} | "
                      f"{'—' if cci is None else f'{cci[0]:+.3f}…{cci[1]:+.3f}'} | {fmt(mc, 3)} | "
                      f"{p_verdict} |")
    print()
    if passed:
        print("Celle che passano:")
        for model, band, day, what, g in passed:
            print(f"- {SHORT[model]}, {band}, giorno {day}, {what}: {g}")
    else:
        print("**Nessuna cella passa.**")


# ------------------------------------------------------------------------------ quel che si stampa

def overview(periods):
    print("\n## Errore medio assoluto della temperatura oraria, per fascia e giorno (°C)\n")
    print("Ogni modello sulle ore che ha in comune con best_match; tra parentesi best_match sulle "
          "stesse ore. Inverno ed estate insieme.\n")
    models = ["best_match"] + PRINTED + KM_MODELS
    print("| Fascia | Giorno | " + " | ".join(SHORT[m] for m in models) + " |")
    print("|" + "---|" * (len(models) + 2))
    for band in BANDS:
        for day in range(1, 6):
            cells = []
            for m in models:
                t = tallies(periods, band, day, m).total(DECIDING)
                if not t.get("n"):
                    cells.append("—")
                elif m == "best_match":
                    cells.append(f"{t['eb'] / t['n']:.2f}")
                else:
                    cells.append(f"{t['ex'] / t['n']:.2f} ({t['eb'] / t['n']:.2f})")
            print(f"| {band} | {day} | " + " | ".join(cells) + " |")


def ratio(a, n):
    return f"{a / n:.2f}" if n else "—"


def milan(periods):
    print("\n## Milano città (Brera, Juvara, Lambrate, Zavattari), estate e autunno\n")
    models = ["best_match"] + PRINTED + KM_MODELS
    print("| Giorno | Modello | Ore | MAE | Bias | MAE notte | Minima | Massima | CSI | POD | FAR |")
    print("|" + "---|" * 11)
    for day in range(1, 6):
        for m in models:
            t = tallies(periods, None, day, m, milan_only=True, which=MILAN_PERIODS).total()
            if not t.get("n"):
                continue
            key = "b" if m == "best_match" else "x"
            n = t["n"]
            h, mi, f = t[f"h{key}"], t[f"m{key}"], t[f"f{key}"]
            print(f"| {day} | {SHORT[m]} | {n} | {t[f'e{key}'] / n:.2f} | {t[f's{key}'] / n:+.2f} | "
                  f"{ratio(t[f'e{key}n'], t['nn'])} | "
                  f"{ratio(t[f'e{key}min'], t['nd'])} | {ratio(t[f'e{key}max'], t['nd'])} | "
                  f"{fmt(csi(h, mi, f), 2, False)} | "
                  f"{fmt(h / (h + mi) if h + mi else None, 2, False)} | "
                  f"{fmt(f / (h + f) if h + f else None, 2, False)} |")


def stations(periods):
    print("\n## Per stazione, giorno 1, tutti i periodi scaricati (MAE °C, bias tra parentesi)\n")
    models = ["best_match"] + PRINTED + KM_MODELS
    print("| Stazione | Rete | Fascia | Rilievo m | " + " | ".join(SHORT[m] for m in models) + " |")
    print("|" + "---|" * (len(models) + 4))
    seen = {}
    for name, data in periods.items():
        for sid, st in data["stations"].items():
            seen.setdefault(sid, []).append((name, st))
    for sid, items in seen.items():
        st0 = items[0][1]
        cells = []
        for m in models:
            t = Tally()
            for name, st in items:
                tally_station(t, name, st, 1, m)
            tt = t.total()
            if not tt.get("n"):
                cells.append("—")
                continue
            key = "b" if m == "best_match" else "x"
            cells.append(f"{tt[f'e{key}'] / tt['n']:.2f} ({tt[f's{key}'] / tt['n']:+.1f})")
        print(f"| {st0['name']} | {st0['network']} | {st0['terrain']['band']} | "
              f"{st0['terrain']['relief']:.0f} | " + " | ".join(cells) + " |")


def main():
    parser = argparse.ArgumentParser(description=__doc__.split("\n")[0])
    parser.add_argument("files", nargs="*")
    args = parser.parse_args()
    paths = args.files or sorted(glob.glob("tools/measurements/north-*.json.gz"))
    periods = load(paths)
    print(f"# I modelli a km al Nord ({dt.date.today().isoformat()})\n")
    for name, data in periods.items():
        n = len(data["stations"])
        print(f"- {name}: {data['period']['start']} – {data['period']['end']}, {n} stazioni")
    stations(periods)
    overview(periods)
    milan(periods)
    verdict(periods, random.Random(SEED))


if __name__ == "__main__":
    sys.exit(main())
