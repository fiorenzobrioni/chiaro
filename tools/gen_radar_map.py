#!/usr/bin/env python3
"""La carta sotto l'immagine del radar (PLANNING, «L'immagine del radar nei dintorni», 27 dic 2026, e «Il fondo della mappa del
radar», 29 dic 2026).

L'app non ha una mappa e non ne scarica: quel che sta sotto la pioggia e' tutto nell'APK, scritto da qui.

- `radar_map_it.json`: mari e laghi, fiumi, confini, i nomi di citta' e acque;
- `radar_shade_it.webp`: il rilievo, luce dall'alto a sinistra come le icone;
- `radar_height_it.webp`: la quota;
- `radar_shore_it.webp`: sull'acqua, quanto e' lontana la riva.

Da dove: il terreno, le acque e il corso dei fiumi dal Copernicus DEM GLO-90 (licenza aperta «F»: `licenses/README.md`); i confini
delle regioni dalle 187 zone di allerta che l'app ha gia' (`warning_zones_it.json`, Dipartimento della Protezione Civile, CC BY 4.0),
quelli fra gli altri paesi da Natural Earth (pubblico dominio); le citta' da GeoNames (CC BY 4.0) attraverso `geonamescache`.

Tutto e' **nel piano del mosaico** (`RadarImage.project`): l'app disegna senza proiettare niente. Il riquadro e il passo delle tre
immagini sono scritti nel json (`frame`), e chi le legge non li sa in altro modo: il fondo di un altro radar e' un altro lancio, con
un altro [AREA], un altro [project] e un altro elenco di zone, non un altro disegno. L'Europa intera non c'e' perche' nessuno la
leggerebbe (`PLANNING.md`, la stessa sezione). I file sono l'uscita dello strumento, mai toccati a mano.

    pip install numpy scipy pillow rasterio scikit-image shapely pyshp pyflwdir geonamescache
    python tools/gen_radar_map.py [--check] [--cache CARTELLA]

La prima volta scarica circa mezzo gigabyte nella cache, poi ci mette un minuto.
"""

import argparse
import io
import json
import math
import os
import sys
import unicodedata
import urllib.error
import urllib.request
from concurrent.futures import ThreadPoolExecutor

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ZONES = os.path.join(ROOT, "core", "data", "src", "main", "assets", "warning_zones_it.json")
ASSETS = os.path.join(ROOT, "app", "src", "main", "assets")
CACHE = os.path.join(os.path.expanduser("~"), ".cache", "chiaro-radar-map")

DEM = "https://copernicus-dem-90m.s3.amazonaws.com/{0}_DEM/{0}_DEM.tif"
WATER = "https://copernicus-dem-90m.s3.amazonaws.com/{0}_DEM/AUXFILES/{0}_WBM.tif"
BORDERS = "https://naturalearth.s3.amazonaws.com/10m_cultural/ne_10m_admin_0_boundary_lines_land.zip"
#: I gradi da scaricare: coprono il mosaico della Protezione Civile. Un quadrato che non c'e' e' mare aperto.
LATITUDES, LONGITUDES = range(34, 48), range(5, 20)
#: Il riquadro di lavoro, in km nel piano del mosaico: ovest, est, sud, nord. Piu' largo del mosaico dove l'Italia gli sta vicina all'orlo.
AREA = (-600, 600, -820, 660)
#: Il passo della griglia di lavoro, in km.
CELL = 0.25
#: Quanto fondo serve oltre l'Italia, in km: un luogo di confine ne vede 75, 106 negli angoli dell'immagine.
REACH = 110

#: Sotto questa popolazione un nome non orienta nessuno; oltre confine, dove non si apre nessun luogo, bastano le citta'.
SMALLEST, SMALLEST_ABROAD, ABROAD_KM = 7000, 20000, 90
#: Un lago piu' piccolo e' una briciola, un'isola piu' piccola uno scoglio (km quadrati).
SMALLEST_LAKE, SMALLEST_ISLAND = 0.7, 0.25
#: Il bacino da cui un corso d'acqua si disegna, in km quadrati.
SMALLEST_BASIN = 300
#: Un fiume, e un punto dove di sicuro passa: chi lo disegna altrove sbaglia, e lo strumento si ferma ([RIVER_OFF] km).
CROSSINGS = [
    ("Arno a Pisa", 43.7155, 10.4015), ("Arno a Firenze", 43.7680, 11.2531), ("Tevere a Roma", 41.8905, 12.4770), ("Tevere a Orte", 42.4540, 12.4030),
    ("Po a Torino", 45.0620, 7.6960), ("Po a Piacenza", 45.0640, 9.7030), ("Po a Cremona", 45.1240, 9.9920), ("Po a Pontelagoscuro", 44.8880, 11.6080),
    ("Adige a Verona", 45.4400, 10.9990), ("Adige a Trento", 46.0710, 11.1130), ("Adda a Lodi", 45.3180, 9.5060), ("Ticino a Pavia", 45.1800, 9.1540),
    ("Dora Baltea a Ivrea", 45.4650, 7.8730), ("Piave a Ponte di Piave", 45.7170, 12.4530), ("Ombrone a Grosseto", 42.7480, 11.1300),
    ("Volturno a Capua", 41.1110, 14.2110), ("Tanaro ad Alessandria", 44.9200, 8.6050), ("Serchio a Ripafratta", 43.8190, 10.4130),
    ("Pescara a Pescara", 42.4640, 14.2110), ("Isonzo a Gradisca", 45.8910, 13.5060)]
RIVER_OFF = 1.0
#: GeoNames da' il nome inglese: in italiano queste si chiamano cosi'.
ITALIAN = {"Rome": "Roma", "Milan": "Milano", "Naples": "Napoli", "Turin": "Torino", "Genoa": "Genova", "Florence": "Firenze",
           "Venice": "Venezia", "Padua": "Padova", "Mantua": "Mantova", "Syracuse": "Siracusa",
           "Reggio Calabria": "Reggio di Calabria"}
#: Le citta' oltre confine che si chiamano altrimenti: in italiano e in inglese.
ABROAD = {"Nice": ("Nizza", "Nice"), "Geneva": ("Ginevra", "Geneva"), "Lausanne": ("Losanna", "Lausanne"), "Bern": ("Berna", "Bern"),
          "Ljubljana": ("Lubiana", "Ljubljana"), "Pula": ("Pola", "Pula"), "Rijeka": ("Fiume", "Rijeka"), "Koper": ("Capodistria", "Koper"),
          "Villach": ("Villaco", "Villach"), "Luzern": ("Lucerna", "Lucerne"), "Chur": ("Coira", "Chur"), "Sitten": ("Sion", "Sion"),
          "Klagenfurt am Wörthersee": ("Klagenfurt", "Klagenfurt")}
#: Quartieri che GeoNames conta come citta'; in Italia li toglie l'elenco dei comuni.
QUARTERS = {"Hötting", "Pradl", "Juan-les-Pins", "Plaine du Var", "Annecy-le-Vieux", "Sankt Peter", "Sankt Martin"}
#: Dove l'acqua corre sottoterra e il terreno da solo disegnerebbe fiumi che non ci sono: le Murge e il Salento, il Carso.
KARST = [
    [(41.22, 16.45), (40.86, 16.35), (40.62, 16.85), (40.40, 17.10), (39.70, 18.10), (39.75, 18.60), (40.60, 18.20), (41.15, 16.95)],
    [(45.77, 13.60), (45.72, 13.55), (45.55, 13.80), (45.56, 14.15), (45.70, 14.05), (45.80, 13.80)],
]
#: I mari, dove il nome puo' stare: il poligono dice di quale mare si parla, il posto lo trova l'app nell'acqua piu' aperta che vede.
#: Italiano, inglese, i vertici in latitudine e longitudine. Il primo che contiene un punto e' il suo.
SEAS = [
    ("Mar Ligure", "Ligurian Sea", [(44.6, 7.4), (44.6, 9.9), (43.9, 10.4), (42.95, 10.75), (43.02, 9.4), (42.6, 8.4), (43.1, 7.3)]),
    ("Golfo di Trieste", "Gulf of Trieste", [(45.85, 13.2), (45.85, 13.9), (45.52, 13.7), (45.62, 13.2)]),
    ("Mare Adriatico", "Adriatic Sea", [(45.9, 12.0), (45.9, 14.8), (43.0, 17.5), (41.0, 19.8), (40.1, 19.6), (40.1, 18.5), (41.6, 15.4), (43.5, 13.0), (44.8, 12.0)]),
    ("Golfo di Taranto", "Gulf of Taranto", [(40.6, 16.6), (40.6, 17.6), (39.8, 18.35), (39.0, 17.25), (39.4, 16.4)]),
    ("Mar Ionio", "Ionian Sea", [(40.1, 18.3), (40.1, 19.9), (36.0, 19.9), (36.0, 15.15), (37.95, 15.4), (38.1, 15.64), (37.9, 15.9), (38.9, 16.4), (39.8, 18.35)]),
    ("Stretto di Sicilia", "Strait of Sicily", [(38.0, 12.4), (37.7, 12.8), (36.7, 15.1), (34.8, 15.15), (34.8, 10.0), (37.6, 10.0)]),
    ("Mare di Sardegna", "Sea of Sardinia", [(41.35, 9.15), (41.3, 7.0), (38.6, 7.0), (38.9, 8.7), (40.3, 8.7)]),
    ("Mar Tirreno", "Tyrrhenian Sea", [(43.02, 9.4), (42.95, 10.75), (41.4, 13.3), (40.1, 16.0), (38.35, 16.0), (38.0, 15.6), (37.9, 12.4), (38.0, 9.3), (41.3, 9.2)]),
]
#: I laghi che hanno un nome per chi guarda: italiano, inglese, un punto dentro.
LAKES = [
    ("Lago di Garda", "Lake Garda", 45.60, 10.68), ("Lago Maggiore", "Lake Maggiore", 45.93, 8.60), ("Lago di Como", "Lake Como", 46.03, 9.26),
    ("Lago d'Iseo", "Lake Iseo", 45.72, 10.07), ("Lago di Lugano", "Lake Lugano", 45.96, 8.98), ("Lago d'Orta", "Lake Orta", 45.81, 8.40),
    ("Lago di Varese", "Lake Varese", 45.82, 8.74), ("Lago d'Idro", "Lake Idro", 45.77, 10.52), ("Lago Trasimeno", "Lake Trasimeno", 43.13, 12.10),
    ("Lago di Bolsena", "Lake Bolsena", 42.60, 11.93), ("Lago di Bracciano", "Lake Bracciano", 42.12, 12.23), ("Lago di Vico", "Lake Vico", 42.32, 12.17),
    ("Lago di Varano", "Lake Varano", 41.88, 15.74), ("Lago di Lesina", "Lake Lesina", 41.88, 15.45), ("Lago Omodeo", "Lake Omodeo", 40.13, 8.92),
    ("Lago di Campotosto", "Lake Campotosto", 42.53, 13.38), ("Lago di Massaciuccoli", "Lake Massaciuccoli", 43.835, 10.33),
    ("Lago di Fogliano", "Lake Fogliano", 41.40, 12.905), ("Lago di Ginevra", "Lake Geneva", 46.45, 6.55),
]
#: Una laguna e' mare anche per il satellite: il posto del nome e la sua area si dicono qui.
LAGOONS = [("Laguna di Venezia", "Venetian Lagoon", 45.375, 12.255, 550.0)]


def project(lat, lon):
    """Le stesse formule di `RadarImage.project`: Mercatore trasversa su 42 N, 12.5 E, WGS 84. In decimi di chilometro."""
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


#: Lo stesso piano, per chi legge le immagini del terreno.
PLANE = "+proj=tmerc +lat_0=42 +lon_0=12.5 +k=1 +datum=WGS84"
WEST, EAST, SOUTH, NORTH = AREA
ROWS, COLUMNS = round((NORTH - SOUTH) / CELL), round((EAST - WEST) / CELL)


def cell(x, y):
    """La riga e la colonna, con i decimali, di un punto in decimi di km."""
    return (NORTH - y / 10) / CELL - 0.5, (x / 10 - WEST) / CELL - 0.5


def fetch(url, path):
    """Un file nella cache, una volta sola; None dove non c'e' (un quadrato di solo mare)."""
    if os.path.exists(path):
        return path if os.path.getsize(path) else None
    try:
        with urllib.request.urlopen(url, timeout=120) as answer:
            body = answer.read()
    except urllib.error.HTTPError as error:
        if error.code not in (403, 404):
            raise
        body = b""
    with open(path + ".part", "wb") as f:
        f.write(body)
    os.replace(path + ".part", path)
    return path if body else None


def terrain(cache):
    """La quota in metri e, da 0 a 1, quanto di ogni quadrato e' mare, lago e fiume."""
    import numpy as np
    import rasterio
    from rasterio.transform import from_origin
    from rasterio.warp import Resampling, reproject, transform_bounds
    names = [f"Copernicus_DSM_COG_30_N{la:02d}_00_E{lo:03d}_00" for la in LATITUDES for lo in LONGITUDES]
    with ThreadPoolExecutor(12) as pool:
        heights = list(pool.map(lambda n: fetch(DEM.format(n), os.path.join(cache, n + "_DEM.tif")), names))
        waters = list(pool.map(lambda n: fetch(WATER.format(n), os.path.join(cache, n + "_WBM.tif")), names))
    out = {"height": np.zeros((ROWS, COLUMNS), "f4"), "sea": np.ones((ROWS, COLUMNS), "f4"),
           "lake": np.zeros((ROWS, COLUMNS), "f4"), "river": np.zeros((ROWS, COLUMNS), "f4")}
    #: Le classi della maschera d'acqua del Copernicus DEM: 1 il mare, 2 un lago, 3 un fiume.
    layers = [("height", heights, None), ("sea", waters, 1), ("lake", waters, 2), ("river", waters, 3)]

    def place(job):
        path, kind = job
        with rasterio.open(path) as tile:
            box = transform_bounds(tile.crs, PLANE, *tile.bounds)
            left, right = max(0, int((box[0] / 1000 - WEST) / CELL) - 4), min(COLUMNS, int((box[2] / 1000 - WEST) / CELL) + 4)
            top, foot = max(0, int((NORTH - box[3] / 1000) / CELL) - 4), min(ROWS, int((NORTH - box[1] / 1000) / CELL) + 4)
            if left >= right or top >= foot:
                return None
            values = tile.read(1).astype("f4")
            here = np.full((foot - top, right - left), -9999, "f4")
            reproject(values if kind is None else (values == kind).astype("f4"), here, src_transform=tile.transform, src_crs=tile.crs,
                      dst_transform=from_origin((WEST + left * CELL) * 1000, (NORTH - top * CELL) * 1000, CELL * 1000, CELL * 1000),
                      dst_crs=PLANE, resampling=Resampling.average, dst_nodata=-9999)
            return top, left, here
    with ThreadPoolExecutor() as pool:
        for name, paths, kind in layers:
            for piece in pool.map(place, [(p, kind) for p in paths if p]):
                if piece:
                    top, left, here = piece
                    view = out[name][top:top + here.shape[0], left:left + here.shape[1]]
                    view[here > -9000] = here[here > -9000]
    return out


def shading(height):
    """Quanta luce prende ogni quadrato, 0-1: tre luci, la prima da nord-ovest. La pianura sta a [FLAT]."""
    import numpy as np
    from scipy import ndimage
    smooth = ndimage.gaussian_filter(np.maximum(height, 0), 0.8)
    north, east = np.gradient(smooth, CELL * 1000)
    slope = np.arctan(STEEPER * np.hypot(north, east))
    facing = np.arctan2(north, -east)

    def light(azimuth, high):
        return math.sin(math.radians(high)) * np.cos(slope) + \
            math.cos(math.radians(high)) * np.sin(slope) * np.cos(math.radians(450 - azimuth) - facing)
    return sum(weight * light(azimuth, high) for weight, azimuth, high in LIGHTS)


#: Il terreno e' alzato di tanto prima di illuminarlo: a queste scale una collina vera non farebbe ombra.
STEEPER = 3.0
LIGHTS = ((0.6, 315, 45), (0.2, 270, 50), (0.2, 0, 50))
FLAT = sum(weight * math.sin(math.radians(high)) for weight, _, high in LIGHTS)
#: Un grigio dell'immagine delle quote sono dieci metri, uno di quella delle rive cento.
HEIGHT_STEP, SHORE_STEP = 10.0, 0.1
#: L'immagine del rilievo ha il passo della griglia, le altre due sono lisce: basta un quadrato ogni quattro.
COARSE = 4


def water_of(ground):
    """L'acqua ferma, mare e laghi, 0-1 e senza briciole."""
    import numpy as np
    from scipy import ndimage
    water = ndimage.gaussian_filter(np.maximum(ground["sea"], ground["lake"]), 0.45)
    eight = np.ones((3, 3))
    for wet, least in ((True, SMALLEST_LAKE), (False, SMALLEST_ISLAND)):
        kind = (water > 0.5) == wet
        pieces, count = ndimage.label(kind, eight if wet else None)
        small = kind & (ndimage.sum(kind, pieces, np.arange(count + 1))[pieces] * CELL ** 2 < least)
        # Con il suo orlo, o ne resterebbe il contorno; mai quello di chi rimane.
        water[ndimage.binary_dilation(small, eight) & ~(kind & ~small)] = 0.0 if wet else 1.0
    return water


def deltas(points):
    """Una linea come il suo primo punto e le differenze, in decimi di km interi; None se si riduce a un punto."""
    whole = [(round(x), round(y)) for x, y in points]
    flat = [whole[0][0], whole[0][1]]
    for (ax, ay), (bx, by) in zip(whole, whole[1:]):
        if (ax, ay) != (bx, by):
            flat += [bx - ax, by - ay]
    return flat if len(flat) > 2 else None


def points_of(flat):
    """Il contrario di [deltas]."""
    points, x, y = [], 0, 0
    for i in range(0, len(flat), 2):
        x, y = x + flat[i], y + flat[i + 1]
        points.append((x, y))
    return points


def shapes(water):
    """I contorni dell'acqua ferma, chiusi: riempiti pari e dispari sono mare e laghi meno le isole. Prima l'area in decimi di km quadrati."""
    import numpy as np
    from shapely.geometry import Polygon
    from skimage import measure
    # Un orlo asciutto tutto intorno chiude il mare dove il riquadro finisce.
    found = []
    for ring in measure.find_contours(np.pad(water, 1), 0.5):
        points = [((WEST + (c - 0.5) * CELL) * 10, (NORTH - (r - 0.5) * CELL) * 10) for r, c in ring]
        shape = Polygon(points)
        line = shape.exterior.simplify(1.0).coords
        flat = deltas(line) if len(line) > 3 else None
        if flat:
            found.append((shape.area / 100, flat))
    return [[max(1, round(area * 10)), *flat] for area, flat in sorted(found, key=lambda s: (-s[0], s[1]))]


#: Quanto si scava il letto di un fiume, in metri, e il vuoto piu' largo che si chiude fra due suoi tratti, in quadrati.
BED_M, BED_GAP = 40, 6


def linked(bed):
    """I tratti di letto uniti a quelli vicini, ognuno per la via piu' corta."""
    import numpy as np
    from scipy import ndimage
    from scipy.spatial import cKDTree
    from skimage.draw import line
    pieces, _ = ndimage.label(bed, np.ones((3, 3)))
    spots, own = np.argwhere(bed), pieces[bed]
    near = cKDTree(spots).query_pairs(BED_GAP, output_type="ndarray")
    near = near[own[near[:, 0]] != own[near[:, 1]]]
    if not len(near):
        return bed.copy()
    pair, gap = np.sort(own[near], 1), ((spots[near[:, 0]] - spots[near[:, 1]]) ** 2).sum(1)
    order = np.lexsort((near[:, 1], near[:, 0], gap, pair[:, 1], pair[:, 0]))
    first = np.r_[True, (np.diff(pair[order], axis=0) != 0).any(1)]
    out = bed.copy()
    for i, j in near[order[first]]:
        out[line(*spots[i], *spots[j])] = True
    return out


def rivers(ground, water, near):
    """I corsi d'acqua: dove il terreno porta l'acqua di almeno [SMALLEST_BASIN] km quadrati. Prima il bacino in km quadrati."""
    import numpy as np
    import pyflwdir
    from affine import Affine
    from scipy import ndimage
    from shapely.geometry import LineString, Point, Polygon
    from shapely.ops import unary_union
    # In pianura argini e case tengono il fiume piu' alto dei campi, e il terreno da solo lo manderebbe in un canale. Il satellite vede il
    # letto a tratti: i tratti vicini si uniscono, e li' si scava.
    carved = ground["height"] - BED_M * linked(ground["river"] > 0.04) - np.where(ground["lake"] > 0.5, 25, 0)
    flow = pyflwdir.from_dem(np.where(ground["sea"] > 0.5, -9999, carved).astype("f4"), nodata=-9999.0,
                             transform=Affine(CELL * 1000, 0, WEST * 1000, 0, -CELL * 1000, NORTH * 1000), latlon=False)
    basin = flow.upstream_area("km2")
    wrong = []
    karst = [Polygon([project(*corner) for corner in area]) for area in KARST]
    found = []
    for feature in flow.streams(mask=basin >= SMALLEST_BASIN, uparea=np.round(basin).astype("i4")):
        points = np.array(feature["geometry"]["coordinates"]) / 100
        # Le otto direzioni fanno scalini: la media di un chilometro e mezzo li toglie, i capi restano dove si uniscono.
        smooth = np.column_stack([ndimage.gaussian_filter1d(points[:, i], 2.0, mode="nearest") for i in (0, 1)])
        smooth[0], smooth[-1] = points[0], points[-1]
        row, column = cell(smooth[:, 0], smooth[:, 1])
        spots = np.clip(np.round([row, column]).astype(int), 0, [[ROWS - 1], [COLUMNS - 1]])
        wet = ndimage.minimum_filter1d((water[spots[0], spots[1]] > 0.5).astype(int), 5)
        middle = Point(smooth[len(smooth) // 2])
        if wet.all() or not near[spots[0], spots[1]].any() or any(area.contains(middle) for area in karst):
            continue
        flat = deltas(LineString(smooth).simplify(1.0).coords)
        if flat:
            # L'ultimo punto sta gia' nel fiume in cui entra: il bacino suo e' quello del punto prima.
            last = np.round(cell(*points[-2])).astype(int)
            found.append([int(basin[last[0], last[1]]), *flat])
    every = unary_union([LineString(points_of(flat)) for _, *flat in found])
    for name, la, lo in CROSSINGS:
        off = every.distance(Point(*project(la, lo))) / 10
        if off > RIVER_OFF:
            wrong.append(f"{name}: passa a {off:.1f} km")
    if wrong:
        raise SystemExit("Fiumi fuori dal loro letto. " + "; ".join(wrong))
    return sorted(found, key=lambda r: (-r[0], r[1:]))


def decode(ring, scale):
    """Un anello di `warning_zones_it.json`: longitudine e latitudine intere, il primo punto e poi le differenze."""
    points, lat, lon = [], 0, 0
    for i in range(0, len(ring) - 1, 2):
        lon, lat = lon + ring[i], lat + ring[i + 1]
        points.append((lat / scale, lon / scale))
    return points


def regions():
    """Le regioni come poligoni nel piano, dalle zone di allerta."""
    from shapely.geometry import Polygon
    from shapely.ops import unary_union
    with open(ZONES, encoding="utf-8") as f:
        data = json.load(f)
    scale = 10 ** data["precision"]
    found = {}
    for zone in data["zones"]:
        for ring in zone["rings"]:
            points = decode(ring, scale)
            if len(points) >= 4:
                # Un soffio di margine: due zone semplificate a parte non combaciano al metro.
                found.setdefault(zone["region"], []).append(Polygon([project(la, lo) for la, lo in points]).buffer(8))
    return [unary_union(pieces).buffer(-8).simplify(5) for pieces in found.values()]


#: Due confini piu' vicini di cosi', in decimi di km, sono lo stesso confine semplificato due volte.
SAME = 10


def borders(outlines, water, near, cache):
    """I confini sulla terra, ogni tratto una volta sola: prima 1 per quello di uno stato, 0 per quello di una regione. La costa non e' un
    confine: la disegna l'acqua, e un contorno di zona che la segue a mezzo chilometro ne farebbe due."""
    import numpy as np
    import shapefile
    from scipy import ndimage
    from shapely.geometry import LineString, Point, box
    from shapely.ops import linemerge, nearest_points, unary_union
    country = unary_union([shape.buffer(8) for shape in outlines]).buffer(-8)
    rings = [part.exterior for shape in outlines for part in getattr(shape, "geoms", [shape]) if part.area > 400]  # 4 km quadrati
    kept = []
    # Un confine fra due regioni e' in due anelli che non combaciano al metro: il primo resta, del secondo solo quel che
    # non lo ripete, riattaccato dove lo lascia.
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
                for end, first in ((points[0], True), (points[-1], False)):
                    close = nearest_points(Point(end), drawn)[1]
                    if close.distance(Point(end)) <= 2 * SAME:
                        points.insert(0 if first else len(points), (close.x, close.y))
            kept.append(LineString(points))
    lines = [(line, None) for line in kept]
    path = fetch(BORDERS, os.path.join(cache, os.path.basename(BORDERS)))
    frame = box(*project(35, 3), *project(48, 21))
    ours = country.buffer(60)
    for shape in shapefile.Reader(path).iterShapes():
        parts = [*shape.parts, len(shape.points)]
        for start, end in zip(parts, parts[1:]):
            points = [project(la, lo) for lo, la in shape.points[start:end] if 30 < la < 52 and -2 < lo < 26]
            if len(points) < 2:
                continue
            rest = LineString(points).intersection(frame).difference(ours)
            lines += [(line, 1) for line in getattr(rest, "geoms", [rest]) if line.length > 3 * SAME]
    # Lontano dalla riva piu' di quanto il contorno di una zona se ne scosta.
    off = ndimage.distance_transform_edt(water <= 0.5) * CELL
    inner = country.buffer(-15)
    found = []
    for line, abroad in lines:
        run, of = [], None
        for at in [*np.arange(0, line.length, 5), None]:
            state = None
            if at is not None:
                point = line.interpolate(at)
                row, column = (min(max(int(round(v)), 0), top - 1) for v, top in zip(cell(point.x, point.y), (ROWS, COLUMNS)))
                if off[row, column] > (0.4 if abroad else 1.3) and near[row, column]:
                    state = abroad if abroad is not None else int(not inner.contains(point))
            if run and state is not None and state != of:
                run.append((point.x, point.y))  # dove uno finisce l'altro comincia
            if state != of:
                if len(run) > 1 and LineString(run).length > 2 * SAME:
                    found.append([of, *deltas(LineString(run).simplify(5).coords)])
                run, of = [], state
            if state is not None:
                run.append((point.x, point.y))
    return sorted(found)


def towns(country):
    """Le citta', le piu' grandi prima: nome, est, nord, popolazione e, se in inglese e' un altro, il nome inglese."""
    import geonamescache
    from shapely.geometry import Point
    found, real = [], comuni()
    for city in geonamescache.GeonamesCache(min_city_population=5000).get_cities().values():
        x, y = project(city["latitude"], city["longitude"]) if abs(city["longitude"] - 12.5) < 12 and 33 < city["latitude"] < 50 else (9e9, 9e9)
        name, english = city["name"], city["name"]
        if city["countrycode"] in ("IT", "SM"):
            name = ITALIAN.get(name, name)
            # Il nome di un comune, e dentro la zona di quel comune: una frazione puo' chiamarsi come un paese lontano.
            if city["population"] < SMALLEST or not any(zone.distance(Point(x, y)) < 50 for zone in real.get(plain(name), [])):
                continue
        else:
            # Oltre confine i quartieri sono fra le citta' come qui, ma nessun elenco li dice: li lascia fuori la popolazione.
            if city["population"] < SMALLEST_ABROAD or name in QUARTERS or not abs(x) < 9e8 or country.distance(Point(x, y)) > ABROAD_KM * 10:
                continue
            name, english = ABROAD.get(name, (name, name))
        found.append([name, round(x), round(y), city["population"]] + ([english] if english != name else []))
    return sorted(found, key=lambda r: (-r[3], r[0]))


def comuni():
    """Dove sta ogni comune, a meno della sua zona di allerta: GeoNames conta fra le citta' anche i quartieri, che un comune non sono."""
    from shapely.geometry import MultiPolygon, Polygon
    with open(ZONES, encoding="utf-8") as f:
        data = json.load(f)
    scale, found = 10 ** data["precision"], {}
    for zone in data["zones"]:
        rings = [decode(ring, scale) for ring in zone["rings"]]
        area = MultiPolygon([Polygon([project(la, lo) for la, lo in ring]) for ring in rings if len(ring) >= 4]).buffer(0)
        for name in zone["comuni"]:
            found.setdefault(plain(name), []).append(area)
    return found


def plain(name):
    """Senza accenti ne' apostrofi: i due elenchi non li scrivono allo stesso modo."""
    bare = unicodedata.normalize("NFD", name.lower())
    return "".join(c for c in bare if c.isalnum())


def names(water, shore):
    """I mari come poligoni, i laghi come il punto piu' lontano dalle rive e la loro area in km quadrati."""
    import numpy as np
    from scipy import ndimage
    seas = [[name, english, *(round(v) for la, lo in ring for v in project(la, lo))] for name, english, ring in SEAS]
    pieces, _ = ndimage.label(water > 0.5, np.ones((3, 3)))
    lakes = []
    for name, english, la, lo in LAKES:
        row, column = (int(round(v)) for v in cell(*project(la, lo)))
        around = pieces[row - 8:row + 9, column - 8:column + 9]
        if not around.any():
            raise SystemExit(f"{name}: nessuna acqua a {la}, {lo}")
        own = pieces == np.bincount(around[around > 0]).argmax()
        r, c = np.unravel_index(np.where(own, shore, -1).argmax(), shore.shape)
        lakes.append([name, english, round((WEST + (c + 0.5) * CELL) * 10), round((NORTH - (r + 0.5) * CELL) * 10), round(own.sum() * CELL ** 2, 1)])
    lakes += [[name, english, *(round(v) for v in project(la, lo)), size] for name, english, la, lo, size in LAGOONS]
    return seas, sorted(lakes, key=lambda l: (-l[4], l[0]))


def picture(values, quality):
    import numpy as np
    from PIL import Image
    out = io.BytesIO()
    Image.fromarray(np.clip(np.round(values), 0, 255).astype("u1")).save(out, "WEBP", quality=quality, method=6)
    return out.getvalue()


def draw(cache):
    """I quattro file, per nome."""
    import numpy as np
    from scipy import ndimage
    from shapely.ops import unary_union
    ground = terrain(cache)
    water = water_of(ground)
    shore = ndimage.distance_transform_edt(water > 0.5) * CELL
    outlines = regions()
    country = unary_union(outlines)
    # Il riquadro delle immagini e' il piu' piccolo che contiene l'Italia e quel che le si vede intorno; oltre [REACH] e' piatto.
    from rasterio.features import rasterize
    from rasterio.transform import from_origin
    land = rasterize([country], (ROWS, COLUMNS), transform=from_origin(WEST * 10, NORTH * 10, CELL * 10, CELL * 10))
    near = ndimage.distance_transform_edt(land == 0) * CELL <= REACH
    rows, columns = np.where(near.any(1))[0], np.where(near.any(0))[0]
    top, foot = rows[0] // COARSE * COARSE, -(-(rows[-1] + 1) // COARSE) * COARSE
    left, right = columns[0] // COARSE * COARSE, -(-(columns[-1] + 1) // COARSE) * COARSE
    cut = (slice(top, foot), slice(left, right))

    def coarse(values):
        return values[cut].reshape((foot - top) // COARSE, COARSE, (right - left) // COARSE, COARSE).mean((1, 3))
    light = np.where(near & (water <= 0.5), shading(ground["height"]), FLAT)
    seas, lakes = names(water, shore)
    text = json.dumps({
        "source": "Terreno, acque e fiumi: prodotto da Copernicus WorldDEM-90, (c) DLR e.V. 2010-2014 e (c) Airbus Defence and Space GmbH "
                  "2014-2018, forniti da COPERNICUS, Unione europea ed ESA; tutti i diritti riservati. Confini: zone di allerta del "
                  "Dipartimento della Protezione Civile (CC BY 4.0) e Natural Earth. Citta': GeoNames (CC BY 4.0)",
        "unit": "decimi di km nel piano del mosaico Radar-DPC",
        "frame": {"west": round((WEST + left * CELL) * 10), "north": round((NORTH - top * CELL) * 10), "cell": CELL, "coarse": CELL * COARSE,
                  "flat": round(FLAT * 255), "metres": HEIGHT_STEP, "shore": SHORE_STEP},
        "water": shapes(np.where(ndimage.binary_dilation(near, iterations=4), water, 0)), "rivers": rivers(ground, water, near),
        "borders": borders(outlines, water, near, cache), "towns": towns(country), "seas": seas, "lakes": lakes
    }, ensure_ascii=False, separators=(",", ":")) + "\n"
    return {
        "radar_map_it.json": text.encode(),
        "radar_shade_it.webp": picture(light[cut] * 255, 50),
        "radar_height_it.webp": picture(coarse(np.where(near, np.maximum(ground["height"], 0), 0)) / HEIGHT_STEP, 60),
        "radar_shore_it.webp": picture(coarse(np.where(near, shore, 0)) / SHORE_STEP, 60)
    }


def same(name, ours, theirs):
    """Il json alla lettera; un'immagine a meno di quel che cambia fra due versioni del suo codificatore."""
    if name.endswith(".json"):
        return ours == theirs
    import numpy as np
    from PIL import Image
    a, b = (np.asarray(Image.open(io.BytesIO(x)).convert("L")).astype(int) for x in (ours, theirs))
    return a.shape == b.shape and abs(a - b).mean() < 1


def main():
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--check", action="store_true", help="dice se i file sono quelli che lo strumento scrive")
    parser.add_argument("--cache", default=CACHE, help="dove stanno i file scaricati (%(default)s)")
    args = parser.parse_args()
    os.makedirs(args.cache, exist_ok=True)
    behind = []
    for name, body in draw(args.cache).items():
        path = os.path.join(ASSETS, name)
        if args.check:
            with open(path, "rb") as f:
                if not same(name, body, f.read()):
                    behind.append(name)
            continue
        with open(path, "wb") as f:
            f.write(body)
        print(f"{os.path.relpath(path, ROOT)}: {len(body) / 1000:.0f} KB")
    if args.check:
        print("in pari" if not behind else f"da rifare ({', '.join(behind)}): python tools/gen_radar_map.py")
    return 1 if behind else 0


if __name__ == "__main__":
    sys.exit(main())
