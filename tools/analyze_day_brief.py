#!/usr/bin/env python3
"""Le tabelle del conto di «La giornata» (PLANNING, Fase 21, «21.1 — Il conto e la misura»).

Legge `tools/measurements/daybrief-count.json.gz`, scritto dal test `DayBriefCount` di `:app` (il
motore Kotlin dell'app sulle risposte di `tools/measure_day_brief.py`): una riga per aeroporto,
giorno e ora (7, 13, 19), con il gradino della frase dell'hero, i fatti del giorno sopra la loro
soglia (la regola 3 della fase), quali di questi dice gia' l'hero e quali «Il resto della
giornata» (la regola 2), le quantita' che accendono la tessera dei Dettagli, e cosa dice la frase
della forma di oggi rispetto all'icona della riga.

Una **riga della card** e' un fatto sopra soglia che ne' l'hero ne' «Il resto della giornata»
dicono; la card ne disegna al piu' quattro (la regola 4), e qui si contano fino a «4 e piu'».

**Il criterio**, scritto nel piano prima dei numeri (archivio 19, «21.1»), reso qui operativo
prima di lanciare il conto (6 dic 2026):

- (a) la card ha **almeno una riga** oltre la frase alle 7 in almeno un giorno su tre;
- (b) **la frase dice piu' dell'icona** alle 7 in almeno un giorno su due: due tratti di cielo, o
  una caduta con la sua parte (ogni caduta che non sia «tutto il giorno» nel registro pieno: le
  gocce, il possibile, a tratti, al mattino...), o il temporale possibile;
- la card **entra** se (a) o (b); e' **rumore** se in piu' di due giorni su tre alle 7 direbbe
  solo quel che dice l'icona (la frase uguale all'icona e nessuna riga): allora la frase va sulla
  riga di oggi della settimana e la fase si chiude li';
- si legge **sulla pianura padana, in ciascun periodo** (la regola 10 della fase: il nord Italia
  per primo), e si stampa per ogni gruppo; alle 13 e alle 19 si stampa e non decide (alle 19
  parla la sera, che e' del 21.5);
- **un tipo di riga e' un «si'»** se e' una riga in almeno un momento su cinquanta (2%), alle 7 o
  alle 13, in almeno un periodo, nella pianura padana o sui 39 aeroporti insieme; altrimenti
  «no», con quel che lo dice al suo posto (l'hero, il resto della giornata) o la soglia che non
  raggiunge.

Dopo i primi numeri (inverno ed estate, 6 dic 2026) si sono aggiunte due descrizioni, che non
cambiano il criterio: accanto a (b) e al rumore le stesse quote **senza il cielo in due tratti**, che
la misura della frase contro il satellite non regge (`analyze_against_metar.py --today-sentence`); e **il
vento, da cosa**: quanta parte delle righe del vento viene dal vento medio da 39, dalla raffica da
62, dalla sola raffica fra 39 e 61 che la tessera mostra al posto del vento.

    python tools/analyze_day_brief.py
    python tools/analyze_day_brief.py tools/measurements/daybrief-count.json.gz
"""

import collections
import gzip
import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DEFAULT = ROOT / "tools/measurements/daybrief-count.json.gz"

PO_VALLEY = {"LIML", "LIMC", "LIME", "LIMF", "LIPX", "LIPE", "LIPZ"}
EUROPE = {"LSZH", "EDDM", "LOWW", "LFPG", "EHAM", "EGLL", "LEMD", "LGAV", "ENGM", "ESSA", "EFHK",
          "BIKF", "ENSB"}
GROUPS = ("pianura padana", "resto d'Italia", "Europa", "mondo", "tutti")
PERIODS = ("winter", "summer", "october")
PERIOD_NAMES = {"winter": "inverno 2025-26", "summer": "estate 2026", "october": "ottobre 2026"}
HOURS = (7, 13, 19)

FACTS = ("RAIN_WINDOW", "RAIN_MAYBE", "STORM", "WIND", "AIR", "UV", "POLLEN", "HEAT", "FROST")
FACT_NAMES = {
    "RAIN_WINDOW": "la finestra della pioggia (l'ombrello)",
    "RAIN_MAYBE": "la pioggia possibile (dal 50%)",
    "STORM": "il temporale possibile",
    "WIND": "il vento (39 km/h, raffiche 62)",
    "AIR": "l'aria (scadente per i sensibili)",
    "UV": "l'UV (da 6)",
    "POLLEN": "il polline (alto)",
    "HEAT": "il caldo (percepiti 32°)",
    "FROST": "la brina (o il gelo) stanotte",
}
ROW_SHARE = 0.02
MAX_ROWS = 4


def group_of(icao):
    if icao in PO_VALLEY:
        return "pianura padana"
    if icao.startswith("LI"):
        return "resto d'Italia"
    if icao in EUROPE:
        return "Europa"
    return "mondo"


def rows_of(r):
    said = set(r["hero"]) | set(r["timeline"])
    return [f for f in r["notable"] if f not in said]


def pct(n, d):
    return f"{n / d:5.1%}" if d else "    —"


def main(path):
    records = []
    with gzip.open(path, "rt", encoding="utf-8") as f:
        for line in f:
            records.append(json.loads(line))
    errors = [r for r in records if "error" in r]
    good = [r for r in records if "error" not in r]
    print(f"IL CONTO DI «LA GIORNATA» (21.1): {len(records)} momenti, {len(errors)} senza pagina")
    if errors:
        why = collections.Counter(r["error"].split(":")[0] for r in errors)
        print("  senza pagina: " + ", ".join(f"{k} {v}" for k, v in why.most_common(5)))

    by = collections.defaultdict(list)   # (group, period, hour) -> records
    for r in good:
        for g in (group_of(r["icao"]), "tutti"):
            by[(g, r["period"], r["hour"])].append(r)
            by[(g, "insieme", r["hour"])].append(r)

    # What the data held: a fact whose input is missing cannot be over its bar.
    print("\nI DATI (alle 13): quota dei momenti con l'UV, le raffiche, la percepita, la CAPE, l'aria, "
          "il polline, i testimoni nel cielo")
    for g in GROUPS:
        for p in PERIODS:
            rs = by.get((g, p, 13), [])
            if rs:
                cells = "  ".join(f"{k[4:] if k.startswith('has_') else k} {pct(sum(r[k] for r in rs), len(rs))}"
                                  for k in ("has_uv", "has_gust", "has_feels", "has_cape", "has_air", "has_pollen",
                                            "witnesses"))
                print(f"  {g:<16}{PERIOD_NAMES[p]:<18}{len(rs):>5}  {cells}")

    print("\nIL GRADINO DELLA FRASE DELL'HERO (i cinque più frequenti)")
    for hour in HOURS:
        for g in ("pianura padana", "tutti"):
            for p in PERIODS:
                rs = by.get((g, p, hour), [])
                if not rs:
                    continue
                rung = collections.Counter(r["rung"].split(":")[0] if not r["rung"].startswith("Severe")
                                           else r["rung"] for r in rs)
                top = ", ".join(f"{k} {v / len(rs):.0%}" for k, v in rung.most_common(5))
                print(f"  {hour:>2}:00 {g:<16}{PERIOD_NAMES[p]:<18}{top}")

    print("\nI FATTI DEL GIORNO, alle 7 e alle 13: sopra soglia / detti dall'hero / detti dal resto della "
          "giornata / RIGA (sopra soglia e non detti)")
    for hour in (7, 13):
        for g in ("pianura padana", "tutti"):
            for p in PERIODS:
                rs = by.get((g, p, hour), [])
                if not rs:
                    continue
                print(f"  {hour:>2}:00 {g}, {PERIOD_NAMES[p]} ({len(rs)} momenti)")
                for fact in FACTS:
                    n = sum(fact in r["notable"] for r in rs)
                    hero = sum(fact in r["notable"] and fact in r["hero"] for r in rs)
                    tl = sum(fact in r["notable"] and fact not in r["hero"] and fact in r["timeline"] for r in rs)
                    row = sum(fact in rows_of(r) for r in rs)
                    print(f"      {FACT_NAMES[fact]:<40} {pct(n, len(rs))}  hero {pct(hero, len(rs))}  "
                          f"resto {pct(tl, len(rs))}  RIGA {pct(row, len(rs))}")
                amounts = collections.Counter(a for r in rs for a in r["amounts"])
                print(f"      (fuori elenco: la neve da 1 cm {pct(amounts['SNOW'], len(rs))}, "
                      f"la pioggia da 10 mm {pct(amounts['RAIN'], len(rs))})")

    print("\nQUANTE RIGHE (0, 1, 2, 3, 4 e più) e LA FRASE DI OGGI (nessuna / come l'icona / più dell'icona)")
    verdicts = {}
    for hour in HOURS:
        print(f"\n  alle {hour}:00")
        for g in GROUPS:
            for p in PERIODS + ("insieme",):
                rs = by.get((g, p, hour), [])
                if not rs:
                    continue
                n = len(rs)
                counts = collections.Counter(min(len(rows_of(r)), MAX_ROWS) for r in rs)
                says = collections.Counter(r["sentence"] for r in rs)
                one_row = sum(len(rows_of(r)) >= 1 for r in rs) / n
                more = says["more"] / n
                noise = sum(r["sentence"] == "icon" and not rows_of(r) for r in rs) / n
                no_card = sum(r["sentence"] == "none" and not rows_of(r) for r in rs) / n
                dist = " ".join(f"{pct(counts[k], n)}" for k in range(MAX_ROWS + 1))
                print(f"    {g:<16}{(PERIOD_NAMES.get(p, p)):<18}{n:>5}  righe {dist}   "
                      f"frase {pct(says['none'], n)} {pct(says['icon'], n)} {pct(says['more'], n)}   "
                      f"solo l'icona {noise:5.1%}  nessuna card {no_card:5.1%}")
                # Added on 6 Dec 2026 after the first numbers, a description beside the criterion:
                # today's sentence measured against the satellite (--today-sentence) found the sky
                # in two stretches right in 61-65% of the parts that change, under the two thirds;
                # so (b) is also shown counting only a fall with its part and the possible storm.
                def falls_more(r):
                    return r["storm"] or any(not (f.startswith("FULL") and f.endswith(":all")) for f in r["falls"])
                falls_only = sum(falls_more(r) for r in rs) / n
                noise_falls = sum(not falls_more(r) and not rows_of(r) for r in rs) / n
                verdicts[(g, p, hour)] = (one_row, more, noise, falls_only, noise_falls)

    print("\nIL CRITERIO, alle 7: (a) almeno una riga ≥ 1/3; (b) la frase più dell'icona ≥ 1/2; "
          "rumore se solo l'icona > 2/3")
    for g in GROUPS:
        for p in PERIODS:
            v = verdicts.get((g, p, 7))
            if not v:
                continue
            a, b, noise, falls_only, noise_falls = v
            enters = (a >= 1 / 3 or b >= 1 / 2) and noise <= 2 / 3
            print(f"  {g:<16}{PERIOD_NAMES[p]:<18}(a) {a:5.1%} {'sì' if a >= 1 / 3 else 'no'}   "
                  f"(b) {b:5.1%} {'sì' if b >= 1 / 2 else 'no'}   rumore {noise:5.1%} "
                  f"{'SÌ' if noise > 2 / 3 else 'no'}   → {'ENTRA' if enters else 'NON ENTRA'}   "
                  f"| senza il cielo in due tratti: (b) {falls_only:5.1%}, rumore {noise_falls:5.1%}"
                  f"{' SÌ' if noise_falls > 2 / 3 else ''}")
    po = [verdicts.get(("pianura padana", p, 7)) for p in PERIODS]
    if all(po):
        enters = all((a >= 1 / 3 or b >= 1 / 2) and noise <= 2 / 3 for a, b, noise, _, _ in po)
        print(f"  → sulla pianura padana, in ciascun periodo: la card {'ENTRA' if enters else 'NON ENTRA'}")

    print(f"\nI TIPI DI RIGA: «sì» se è una riga in almeno il {ROW_SHARE:.0%} dei momenti, alle 7 o alle 13, "
          "in un periodo, nella pianura padana o su tutti")
    for fact in FACTS:
        best = (0.0, None)
        said_hero = said_tl = notable = total = 0
        for g in ("pianura padana", "tutti"):
            for p in PERIODS:
                for hour in (7, 13):
                    rs = by.get((g, p, hour), [])
                    if not rs:
                        continue
                    share = sum(fact in rows_of(r) for r in rs) / len(rs)
                    if share > best[0]:
                        best = (share, f"{g}, {PERIOD_NAMES[p]}, alle {hour}")
                    if g == "tutti":
                        total += len(rs)
                        notable += sum(fact in r["notable"] for r in rs)
                        said_hero += sum(fact in r["notable"] and fact in r["hero"] for r in rs)
                        said_tl += sum(fact in r["notable"] and fact not in r["hero"] and fact in r["timeline"]
                                       for r in rs)
        yes = best[0] >= ROW_SHARE
        where = f"al massimo {best[0]:.1%} ({best[1]})" if best[1] else "mai"
        why = "" if yes else (f"; sopra soglia {notable / total:.1%}, di cui detto dall'hero "
                              f"{said_hero / notable:.0%} e dal resto della giornata {said_tl / notable:.0%}"
                              if notable else "; mai sopra soglia")
        print(f"  {FACT_NAMES[fact]:<40} {'SÌ' if yes else 'NO'}: {where}{why}")

    # Added on 6 Dec 2026 after the first numbers (winter and summer): a description, not a
    # criterion. The wind's row joins two bars of `notableDetail`, the wind the tile shows (the
    # gust where it is material) from 39 km/h and the gust of today's row from 62: which one
    # lights it.
    print("\nIL VENTO, DA COSA: fra le righe del vento alle 7 e alle 13, il vento medio da 39; se no la "
          "raffica da 62 (la burrasca); se no la sola raffica mostrata fra 39 e 61 (tutto sulle ore "
          "che restano: la raffica è quella della riga di oggi, che `RestOfDay` legge da lì)")
    for g in ("pianura padana", "tutti"):
        for p in PERIODS:
            for hour in (7, 13):
                rs = [r for r in by.get((g, p, hour), []) if "WIND" in rows_of(r) and "wind_shown" in r]
                if not rs:
                    continue
                speed = sum(r["wind_speed"] >= 39 for r in rs)
                gale = sum(r["wind_speed"] < 39 and r.get("gust_left", 0) >= 62 for r in rs)
                shown = len(rs) - speed - gale
                n = len(by.get((g, p, hour), []))
                print(f"  {g:<16}{PERIOD_NAMES[p]:<18}alle {hour:>2}  righe {pct(len(rs), n)} dei momenti:   "
                      f"medio {pct(speed, n)}   burrasca {pct(gale, n)}   solo raffica 39-61 {pct(shown, n)}")

    print("\nORE O PARTI: la finestra della pioggia sopra soglia alle 7 e alle 13 (tutti, insieme), "
          "chi la dice già")
    for hour in (7, 13):
        rs = by.get(("tutti", "insieme", hour), [])
        n = sum("RAIN_WINDOW" in r["notable"] for r in rs)
        if not n:
            continue
        hero = sum("RAIN_WINDOW" in r["notable"] and "RAIN_WINDOW" in r["hero"] for r in rs)
        tl = sum("RAIN_WINDOW" in r["notable"] and "RAIN_WINDOW" not in r["hero"] and "RAIN_WINDOW" in r["timeline"]
                 for r in rs)
        print(f"  alle {hour}: {n} finestre; l'hero {hero / n:.1%}, il resto della giornata {tl / n:.1%}, "
              f"nessuno {(n - hero - tl) / n:.1%}")
    return 0


if __name__ == "__main__":
    sys.exit(main(Path(sys.argv[1]) if len(sys.argv) > 1 else DEFAULT))
