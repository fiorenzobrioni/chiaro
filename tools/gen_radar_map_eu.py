#!/usr/bin/env python3
"""La carta sotto il radar fuori d'Italia (PLANNING, «Il radar fuori d'Italia: il piano», R-E1, 31 dic 2026): **la prova**, su [PLACES].

Lo stesso disegno di `gen_radar_map.py`, di cui usa il terreno, l'acqua, i fiumi e il rilievo, su un altro piano: quello di EUMETNET
OPERA, il Lambert equivalente su 55 N, 10 E, dove stanno le sue immagini. Cambia quel che in Italia veniva dalle zone di allerta:

- **i confini** di stati e regioni da Natural Earth (pubblico dominio); in Francia le regioni e non i dipartimenti;
- **le citta'** da GeoNames (CC BY 4.0) direttamente, dove un quartiere e' detto tale (`PPLX`) o ha il codice di un comune piu' grande, con i nomi italiani e inglesi delle
  grandi dagli stessi file. Da settemila abitanti, come in Italia.

Non scrive negli asset dell'app: i quattro file vanno nella cartella che si dice, coi nomi che l'app legge. Dice quanto pesa un
chilometro quadrato, da cui si stima l'Europa intera.

    pip install numpy scipy pillow rasterio scikit-image shapely pyshp pyflwdir pyproj
    python tools/gen_radar_map_eu.py CARTELLA [--cache CARTELLA]
"""

import argparse
import csv
import io
import json
import os
import zipfile
import zlib

import gen_radar_map as italy

PLANE = "+proj=laea +lat_0=55 +lon_0=10 +x_0=1950000 +y_0=-2100000 +ellps=WGS84"
#: I luoghi della prova: il nome, dove sta.
PLACES = [("Parigi", 48.8566, 2.3522), ("Innsbruck", 47.2692, 11.4041), ("Salisburgo", 47.8095, 13.0550)]
#: I gradi del terreno: piu' larghi dei luoghi, perche' un fiume porta l'acqua di tutto quel che ha a monte.
LATITUDES, LONGITUDES = range(46, 51), range(0, 15)
#: Un nome italiano o inglese diverso dal suo si cerca solo per le citta' che ne hanno uno in uso.
KNOWN = 60_000
ADMIN = "https://naturalearth.s3.amazonaws.com/10m_cultural/ne_10m_admin_1_states_provinces.zip"
GEONAMES = "https://download.geonames.org/export/dump/"
#: A Meaux la Marna gira in un'ansa larga due chilometri, col canale che ne taglia il collo: il disegno passa di li', a 1,3 km dal ponte.
CROSSINGS = [
    ("Senna a Parigi", 48.8570, 2.3420), ("Marna a Lagny", 48.8790, 2.7070), ("Marna a La Ferté", 48.9480, 3.1290), ("Oise a Pontoise", 49.0470, 2.0990), ("Senna a Mantes", 48.9930, 1.7180),
    ("Inn a Innsbruck", 47.2700, 11.3890), ("Inn a Kufstein", 47.5840, 12.1640), ("Salzach a Salisburgo", 47.8020, 13.0430),
    ("Isar a Bad Tölz", 47.7600, 11.5520), ("Isarco a Bressanone", 46.7150, 11.6530), ("Enns a Schladming", 47.3960, 13.6870)]
LAKES = [
    ("Chiemsee", "Chiemsee", 47.88, 12.45), ("Attersee", "Attersee", 47.88, 13.55), ("Wolfgangsee", "Wolfgangsee", 47.745, 13.40),
    ("Mondsee", "Mondsee", 47.825, 13.375), ("Traunsee", "Traunsee", 47.87, 13.80), ("Königssee", "Königssee", 47.555, 12.98),
    ("Achensee", "Achensee", 47.44, 11.71), ("Tegernsee", "Tegernsee", 47.71, 11.735), ("Starnberger See", "Lake Starnberg", 47.90, 11.31),
    ("Ammersee", "Ammersee", 48.00, 11.12), ("Walchensee", "Walchensee", 47.59, 11.34)]


def set_up():
    """Lo strumento italiano su questo piano e su questo riquadro."""
    from pyproj import Transformer
    plane = Transformer.from_crs(4326, PLANE, always_xy=True)

    def project(lat, lon):
        x, y = plane.transform(lon, lat)
        return x / 100, y / 100
    corners = [project(la, lo) for la in (LATITUDES[0], LATITUDES[-1] + 1) for lo in range(LONGITUDES[0], LONGITUDES[-1] + 2)]
    west, east = (int(f(x for x, _ in corners) // 100 * 10) for f in (min, max))
    south, north = (int(f(y for _, y in corners) // 100 * 10) for f in (min, max))
    italy.project, italy.PLANE = project, PLANE
    italy.LATITUDES, italy.LONGITUDES = LATITUDES, LONGITUDES
    italy.WEST, italy.EAST, italy.SOUTH, italy.NORTH = west, east + 10, south, north + 10
    italy.ROWS, italy.COLUMNS = round((italy.NORTH - italy.SOUTH) / italy.CELL), round((italy.EAST - italy.WEST) / italy.CELL)
    italy.KARST, italy.CROSSINGS, italy.SEAS, italy.LAKES, italy.LAGOONS = [], CROSSINGS, [], LAKES, []


def borders(water, near, frame, cache):
    """1 fra due stati, 0 fra due regioni; la costa non e' un confine."""
    import numpy as np
    import shapefile
    from scipy import ndimage
    from shapely.geometry import LineString, Polygon
    from shapely.ops import linemerge, unary_union

    def lines_of(shape):
        merged = linemerge(shape) if shape.geom_type == "MultiLineString" else shape
        return [line for line in getattr(merged, "geoms", [merged]) if line.geom_type in ("LineString", "LinearRing") and line.length > 30]
    states, regions = [], {}
    for shape in shapefile.Reader(italy.fetch(italy.BORDERS, os.path.join(cache, os.path.basename(italy.BORDERS)))).iterShapes():
        ends = [*shape.parts, len(shape.points)]
        states += [LineString([italy.project(la, lo) for lo, la in shape.points[a:b]]) for a, b in zip(ends, ends[1:])
                   if any(LATITUDES[0] - 2 < la < LATITUDES[-1] + 3 and LONGITUDES[0] - 3 < lo < LONGITUDES[-1] + 4 for lo, la in shape.points[a:b])]
    states = unary_union(states).intersection(frame)
    for item in shapefile.Reader(italy.fetch(ADMIN, os.path.join(cache, os.path.basename(ADMIN))), encoding="utf-8").iterShapeRecords():
        west, south, east, north = item.shape.bbox
        if east < LONGITUDES[0] - 1 or west > LONGITUDES[-1] + 2 or north < LATITUDES[0] - 1 or south > LATITUDES[-1] + 2:
            continue
        country = item.record["iso_a2"]
        key = country, item.record["region"] if country in ("FR", "IT") else item.record["name"]
        ends = [*item.shape.parts, len(item.shape.points)]
        for a, b in zip(ends, ends[1:]):
            piece = Polygon([italy.project(la, lo) for lo, la in item.shape.points[a:b]]).buffer(0)
            if piece.intersects(frame):
                regions.setdefault(key, []).append(piece)
    # Natural Earth da' a due vicini gli stessi vertici: gli orli uniti sono ogni confine una volta sola.
    edges = unary_union([unary_union(parts).boundary.intersection(frame) for parts in regions.values()])
    inner = lines_of(edges.difference(states.buffer(12)))
    off, found = ndimage.distance_transform_edt(water <= 0.5) * italy.CELL, []
    for line, of in [(line, 1) for line in lines_of(states)] + [(line, 0) for line in inner]:
        run = []
        for at in [*np.arange(0, line.length, 5), None]:
            here = None
            if at is not None:
                point = line.interpolate(at)
                row, column = (min(max(int(round(v)), 0), top - 1) for v, top in zip(italy.cell(point.x, point.y), (italy.ROWS, italy.COLUMNS)))
                here = (point.x, point.y) if off[row, column] > 0.4 and near[row, column] else None
            if here:
                run.append(here)
            elif run:
                if len(run) > 6:
                    found.append([of, *italy.deltas(LineString(run).simplify(1.5).coords)])
                run = []
    return sorted(found)


def towns(near, cache):
    """Le citta', le piu' grandi prima, come nel file italiano: nome, est, nord, abitanti e il nome inglese se e' un altro."""
    path = italy.fetch(GEONAMES + "cities5000.zip", os.path.join(cache, "cities5000.zip"))
    found = []
    with zipfile.ZipFile(path) as z:
        for row in csv.reader(io.TextIOWrapper(z.open("cities5000.txt"), "utf-8"), delimiter="\t", quoting=csv.QUOTE_NONE):
            lat, lon, people = float(row[4]), float(row[5]), int(row[14])
            if row[7] in ("PPLX", "PPLH", "PPLQ", "PPLW") or people < italy.SMALLEST or not (LATITUDES[0] <= lat <= LATITUDES[-1] + 1 and LONGITUDES[0] <= lon <= LONGITUDES[-1] + 1):
                continue
            x, y = italy.project(lat, lon)
            r, c = (int(round(v)) for v in italy.cell(x, y))
            if near[r, c]:
                found.append((row[0], row[8], row[1], round(x), round(y), people, tuple(row[8:9] + row[10:14]) if row[13] else row[0]))
    # Dove il codice dice il comune, un comune e' una citta' sola: gli arrondissement di Parigi sono scritti come citta' e non come quartieri.
    largest = {}
    for town in sorted(found, key=lambda f: f[5]):
        largest[town[6]] = town
    found = [f[:6] for f in largest.values()]
    said = {}
    for country in {f[1] for f in found if f[5] >= KNOWN}:
        ids = {f[0] for f in found if f[1] == country and f[5] >= KNOWN}
        with zipfile.ZipFile(italy.fetch(f"{GEONAMES}alternatenames/{country}.zip", os.path.join(cache, f"names-{country}.zip"))) as z:
            for row in csv.reader(io.TextIOWrapper(z.open(f"{country}.txt"), "utf-8"), delimiter="\t", quoting=csv.QUOTE_NONE):
                # Il preferito vince; i nomi storici e quelli di scherzo non sono nomi.
                if row[1] in ids and row[2] in ("it", "en") and not (len(row) > 7 and (row[6] == "1" or row[7] == "1")):
                    key, preferred = (row[1], row[2]), row[4] == "1"
                    if key not in said or preferred and not said[key][1]:
                        said[key] = row[3], preferred
    out = []
    for number, _, name, x, y, people in found:
        ours, english = (said.get((number, language), (name,))[0] for language in ("it", "en"))
        out.append([ours, x, y, people] + ([english] if english != ours else []))
        if people >= KNOWN and ours != name or english != name:
            print(f"   {name}: {ours} / {english}")
    return sorted(out, key=lambda t: (-t[3], t[0]))


def draw(cache):
    """I quattro file per nome, e i chilometri quadrati di terra disegnata."""
    import numpy as np
    from scipy import ndimage
    from shapely.geometry import Point
    from shapely.ops import unary_union
    ground = italy.terrain(cache)
    water = italy.water_of(ground)
    shore = ndimage.distance_transform_edt(water > 0.5) * italy.CELL
    spots = np.ones((italy.ROWS, italy.COLUMNS), bool)
    for _, la, lo in PLACES:
        r, c = (int(round(v)) for v in italy.cell(*italy.project(la, lo)))
        spots[r, c] = False
    near = ndimage.distance_transform_edt(spots) * italy.CELL <= italy.REACH
    rows, columns = np.where(near.any(1))[0], np.where(near.any(0))[0]
    step = italy.COARSE
    top, foot = rows[0] // step * step, -(-(rows[-1] + 1) // step) * step
    left, right = columns[0] // step * step, -(-(columns[-1] + 1) // step) * step
    cut = (slice(top, foot), slice(left, right))

    def coarse(values):
        return values[cut].reshape((foot - top) // step, step, (right - left) // step, step).mean((1, 3))
    light = np.where(near & (water <= 0.5), italy.shading(ground["height"]), italy.FLAT)
    seas, lakes = italy.names(water, shore)
    frame = unary_union([Point(*italy.project(la, lo)).buffer((italy.REACH + 5) * 10) for _, la, lo in PLACES])
    text = json.dumps({
        "source": "Terreno, acque e fiumi: prodotto da Copernicus WorldDEM-90, (c) DLR e.V. 2010-2014 e (c) Airbus Defence and Space GmbH "
                  "2014-2018, forniti da COPERNICUS, Unione europea ed ESA; tutti i diritti riservati. Confini: Natural Earth. Citta': GeoNames (CC BY 4.0)",
        "unit": "decimi di km nel piano di EUMETNET OPERA",
        "frame": {"west": round((italy.WEST + left * italy.CELL) * 10), "north": round((italy.NORTH - top * italy.CELL) * 10), "cell": italy.CELL,
                  "coarse": italy.CELL * step, "flat": round(italy.FLAT * 255), "metres": italy.HEIGHT_STEP, "shore": italy.SHORE_STEP},
        "water": italy.shapes(np.where(ndimage.binary_dilation(near, iterations=4), water, 0)), "rivers": italy.rivers(ground, water, near),
        "borders": borders(water, near, frame, cache), "towns": towns(near, cache), "seas": seas, "lakes": lakes
    }, ensure_ascii=False, separators=(",", ":")) + "\n"
    files = {
        "radar_map_it.json": text.encode(),
        "radar_shade_it.webp": italy.picture(light[cut] * 255, 50),
        "radar_height_it.webp": italy.picture(coarse(np.where(near, np.maximum(ground["height"], 0), 0)) / italy.HEIGHT_STEP, 60),
        "radar_shore_it.webp": italy.picture(coarse(np.where(near, shore, 0)) / italy.SHORE_STEP, 60)}
    for name, la, lo in PLACES:
        r, c = (int(round(v)) for v in italy.cell(*italy.project(la, lo)))
        half = round(75 / italy.CELL)
        piece = len(italy.picture(light[r - half:r + half, c - half:c + half] * 255, 50))
        print(f"{name}: il rilievo di 150 x 150 km pesa {piece / 1000:.0f} KB, {piece / 22_500:.2f} byte al km quadrato")
    return files, near.sum() * italy.CELL ** 2


def main():
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("out", help="dove scrivere i quattro file; mai negli asset dell'app")
    parser.add_argument("--cache", default=italy.CACHE, help="dove stanno i file scaricati (%(default)s)")
    args = parser.parse_args()
    os.makedirs(args.cache, exist_ok=True)
    os.makedirs(args.out, exist_ok=True)
    set_up()
    files, size = draw(args.cache)
    total = 0
    for name, body in files.items():
        with open(os.path.join(args.out, name), "wb") as f:
            f.write(body)
        packed = len(body) if name.endswith(".webp") else len(zlib.compress(body, 9))
        total += packed
        print(f"{name}: {len(body) / 1000:.0f} KB, nell'APK {packed / 1000:.0f}")
    print(f"{size:.0f} km quadrati, {total / size:.2f} byte l'uno")


if __name__ == "__main__":
    main()
