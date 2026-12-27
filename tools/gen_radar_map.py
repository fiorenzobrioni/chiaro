#!/usr/bin/env python3
"""La carta sotto l'immagine del radar (PLANNING, «L'immagine del radar nei dintorni», 27 dic 2026).

L'app non ha una mappa e non ne scarica: sotto la pioggia bastano i confini delle regioni, la costa e il nome di qualche
citta'. I confini sono le 187 zone di allerta che l'app ha gia' (`warning_zones_it.json`, Dipartimento della Protezione Civile,
CC BY 4.0) unite per regione; le citta' sono di GeoNames (CC BY 4.0) attraverso il pacchetto `geonamescache`.

Tutto e' scritto **nel piano del mosaico** (`RadarImage.project`), in decimi di chilometro: l'app disegna senza proiettare
niente. Il file e' l'uscita dello strumento, mai toccato a mano.

    pip install shapely geonamescache
    python tools/gen_radar_map.py [--check]
"""

import argparse
import json
import math
import os
import sys
import unicodedata

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ZONES = os.path.join(ROOT, "core", "data", "src", "main", "assets", "warning_zones_it.json")
OUT = os.path.join(ROOT, "app", "src", "main", "assets", "radar_map_it.json")
#: Sotto questa popolazione un nome non orienta nessuno, e a 25 km ce n'e' gia' abbastanza.
SMALLEST = 15000
#: Due confini piu' vicini di cosi', in decimi di km, sono lo stesso confine semplificato due volte.
SAME = 10
#: GeoNames da' il nome inglese: in italiano queste si chiamano cosi'.
ITALIAN = {"Rome": "Roma", "Milan": "Milano", "Naples": "Napoli", "Turin": "Torino", "Genoa": "Genova", "Florence": "Firenze",
           "Venice": "Venezia", "Padua": "Padova", "Mantua": "Mantova", "Syracuse": "Siracusa",
           "Reggio Calabria": "Reggio di Calabria"}


def project(lat, lon):
    """Le stesse formule di `RadarImage.project`: Mercatore trasversa su 42 N, 12.5 E, WGS 84."""
    a, f = 6378137.0, 1 / 298.257223563
    e2 = f * (2 - f)
    second = e2 / (1 - e2)

    def meridian(p):
        return a * ((1 - e2 / 4 - 3 * e2 ** 2 / 64 - 5 * e2 ** 3 / 256) * p
                    - (3 * e2 / 8 + 3 * e2 ** 2 / 32 + 45 * e2 ** 3 / 1024) * math.sin(2 * p)
                    + (15 * e2 ** 2 / 256 + 45 * e2 ** 3 / 1024) * math.sin(4 * p) - (35 * e2 ** 3 / 3072) * math.sin(6 * p))
    p = math.radians(lat)
    n = a / math.sqrt(1 - e2 * math.sin(p) ** 2)
    t, c = math.tan(p) ** 2, second * math.cos(p) ** 2
    d = math.radians(lon - 12.5) * math.cos(p)
    x = n * d * (1 + (1 - t + c) * d ** 2 / 6 + (5 - 18 * t + t * t + 72 * c - 58 * second) * d ** 4 / 120)
    y = meridian(p) - meridian(math.radians(42.0)) + n * math.tan(p) * d ** 2 * (
        0.5 + (5 - t + 9 * c + 4 * c * c) * d ** 2 / 24 + (61 - 58 * t + t * t + 600 * c - 330 * second) * d ** 4 / 720)
    return x / 100, y / 100


def lines():
    """I confini delle regioni e la costa, ogni tratto una volta sola, come differenze fra un punto e il successivo."""
    from shapely.geometry import LineString, Point, Polygon
    from shapely.ops import linemerge, nearest_points, unary_union
    with open(ZONES, encoding="utf-8") as f:
        data = json.load(f)
    scale = 10 ** data["precision"]
    regions = {}
    for zone in data["zones"]:
        for ring in zone["rings"]:
            points = decode(ring, scale)
            if len(points) >= 4:
                # Un soffio di margine: due zone semplificate a parte non combaciano al metro.
                regions.setdefault(zone["region"], []).append(Polygon([project(la, lo) for la, lo in points]).buffer(8))
    outlines = [unary_union(shapes).buffer(-8).simplify(5) for shapes in regions.values()]
    # Gli anelli piccoli sono briciole della semplificazione, o isole che a queste scale sono un punto.
    rings = [part.exterior for shape in outlines for part in getattr(shape, "geoms", [shape]) if part.area > 400]  # 4 km quadrati
    # Un confine fra due regioni e' in due anelli che non combaciano al metro: il primo resta, del secondo solo quel che
    # non lo ripete, riattaccato dove lo lascia.
    kept = []
    for ring in sorted(rings, key=lambda r: -r.length):
        if not kept:
            kept.append(ring)
            continue
        drawn = unary_union(kept)
        rest = ring.difference(drawn.buffer(SAME))
        rest = linemerge(rest) if rest.geom_type == "MultiLineString" else rest
        for line in getattr(rest, "geoms", [rest]):
            if line.length < 3 * SAME:
                continue
            points = list(line.coords)
            if points[0] != points[-1]:
                for end, at in ((points[0], 0), (points[-1], len(points))):
                    near = nearest_points(Point(end), drawn)[1]
                    if near.distance(Point(end)) <= 2 * SAME:
                        points.insert(at if at == 0 else len(points), (near.x, near.y))
            kept.append(LineString(points))
    found = []
    for line in kept:
        points = [(round(x), round(y)) for x, y in line.simplify(5).coords]
        flat = [points[0][0], points[0][1]]
        for (ax, ay), (bx, by) in zip(points, points[1:]):
            if (ax, ay) != (bx, by):
                flat += [bx - ax, by - ay]
        if len(flat) > 2:
            found.append(flat)
    return sorted(found)


def decode(ring, scale):
    """Un anello di `warning_zones_it.json`: longitudine e latitudine intere, il primo punto e poi le differenze."""
    points, lat, lon = [], 0, 0
    for i in range(0, len(ring) - 1, 2):
        lon, lat = lon + ring[i], lat + ring[i + 1]
        points.append((lat / scale, lon / scale))
    return points


def towns():
    import geonamescache
    found, real = [], comuni()
    for city in geonamescache.GeonamesCache(min_city_population=SMALLEST).get_cities().values():
        if city["countrycode"] not in ("IT", "SM") or city["population"] < SMALLEST:
            continue
        x, y = project(city["latitude"], city["longitude"])
        name = city["name"]
        if plain(ITALIAN.get(name, name)) not in real:
            continue
        row = [ITALIAN.get(name, name), round(x), round(y), city["population"]]
        if ITALIAN.get(name, name) != name:
            row.append(name)
        found.append(row)
    return sorted(found, key=lambda r: (-r[3], r[0]))


def comuni():
    """I nomi dei comuni, dalle zone di allerta: GeoNames conta fra le citta' anche i quartieri, un comune no."""
    with open(ZONES, encoding="utf-8") as f:
        return {plain(name) for zone in json.load(f)["zones"] for name in zone["comuni"]}


def plain(name):
    """Senza accenti ne' apostrofi: i due elenchi non li scrivono allo stesso modo."""
    bare = unicodedata.normalize("NFD", name.lower())
    return "".join(c for c in bare if c.isalnum())


def main():
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--check", action="store_true", help="dice se il file e' quello che lo strumento scrive")
    args = parser.parse_args()
    text = json.dumps({
        "source": "Zone di allerta del Dipartimento della Protezione Civile (CC BY 4.0), unite per regione; citta' di GeoNames (CC BY 4.0)",
        "unit": "decimi di km nel piano del mosaico Radar-DPC", "lines": lines(), "towns": towns()
    }, ensure_ascii=False, separators=(",", ":")) + "\n"
    if args.check:
        with open(OUT, encoding="utf-8") as f:
            same = f.read() == text
        print("in pari" if same else "da rifare: python tools/gen_radar_map.py")
        return 0 if same else 1
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    with open(OUT, "w", encoding="utf-8", newline="\n") as f:
        f.write(text)
    print(f"{os.path.relpath(OUT, ROOT)}: {len(text.encode()) / 1000:.0f} KB")
    return 0


if __name__ == "__main__":
    sys.exit(main())
