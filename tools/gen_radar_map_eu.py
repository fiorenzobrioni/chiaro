#!/usr/bin/env python3
"""La carta sotto il radar fuori d'Italia: l'Europa che EUMETNET OPERA vede (PLANNING, «Il radar fuori d'Italia», R-E2, 31 dic 2026).

Lo stesso disegno di `gen_radar_map.py`, di cui usa l'acqua, i fiumi e il rilievo, sul piano di OPERA: il Lambert equivalente su 55 N,
10 E, dove stanno le sue immagini. Intera sarebbe piu' larga di quanto un WebP possa essere, quindi e' a riquadri di [TILE] km, in
`app/src/main/assets/radar_eu/`, `colonna_riga` dall'angolo di nord-ovest:

- `*_shade.webp`, `*_height.webp`, `*_shore.webp`: rilievo, quota e distanza dalla riva del solo riquadro. Uno che manca e' tutto piatto,
  a zero, o mare aperto;
- `*.json`: acque, fiumi, confini e nomi del riquadro **e di quel che si vede dal suo orlo** ([view]), cosi' un luogo ne legge uno solo.

Si disegna dove un luogo si puo' aprire: la terra che OPERA vede (`opera_coverage.png`, un quadrato ogni 10 km: visto in almeno meta' di
243 immagini di agosto e dicembre 2026), meno l'Italia, che ha il suo radar e la sua carta, e quel che se ne vede intorno.

Da dove: terreno e acque dal Copernicus DEM GLO-90; i confini da OpenStreetMap (ODbL), attraverso Overture Maps; i mari da Natural Earth
(pubblico dominio); citta' e laghi da GeoNames (CC BY 4.0), dove un quartiere e' detto tale o ha il codice di un comune piu' grande.

    pip install "numpy<2.6" scipy pillow rasterio scikit-image shapely pyshp pyflwdir pyproj pyarrow
    python tools/gen_radar_map_eu.py [--check] [--cache CARTELLA] [--out CARTELLA] [--only colonna_riga ...] [--jobs 2]

La prima volta scarica circa sei gigabyte e ci mette qualche decina di minuti; riprende da dove si era fermato.
"""

import argparse
import csv
import io
import json
import math
import os
import re
import sys
import time
import urllib.request
import zipfile
from concurrent.futures import ProcessPoolExecutor, ThreadPoolExecutor

import gen_radar_map as italy

csv.field_size_limit(1 << 30)
HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(italy.ASSETS, "radar_eu")
COVERAGE = os.path.join(HERE, "opera_coverage.png")
PLANE = "+proj=laea +lat_0=55 +lon_0=10 +x_0=1950000 +y_0=-2100000 +ellps=WGS84"
#: L'immagine di OPERA, in km: dall'origine del piano verso est e verso sud.
WIDE, TALL = 3800, 4400
CELL = italy.CELL
#: Un riquadro; quanti per lato se ne fanno insieme; quanto terreno intorno serve ai loro fiumi, che portano l'acqua di quel che hanno a
#: monte: oltre i ventimila km quadrati un fiume e' gia' della classe piu' grande.
TILE, GROUP, MARGIN = 400, 2, 400
#: Quel che un luogo vede per parte: i 75 km e il margine dello zoom.
SEEN = 80
COLUMNS, ROWS = -(-WIDE // TILE), -(-TALL // TILE)
#: Un nome italiano o inglese diverso dal suo si cerca solo per le citta' che ne hanno uno in uso.
KNOWN = 60_000
#: Un lago piu' piccolo non ha posto per il nome (km quadrati).
NAMED_LAKE = 6.0
GEONAMES = "https://download.geonames.org/export/dump/"
MARINE = "https://naturalearth.s3.amazonaws.com/10m_physical/ne_10m_geography_marine_polys.zip"
COUNTRIES = "https://naturalearth.s3.amazonaws.com/10m_cultural/ne_10m_admin_0_countries.zip"
#: I confini di OpenStreetMap come li pubblica Overture Maps, gia' divisi fra terra e mare. Tiene in linea solo le ultime uscite: quando
#: questa non c'e' piu' si mette la nuova, e i confini si guardano.
OVERTURE = "https://overturemaps-us-west-2.s3.amazonaws.com/release/2026-12-16.0/theme=divisions/type=division_boundary/" \
    "part-00000-8be416e0-d1e7-5a3e-9fc5-84e440db41e9-c000.zstd.parquet"
#: I paesi che l'immagine tocca, e quelli di cui si disegnano anche le regioni: altrove il livello e' quello dei comuni, o quasi.
STATES = "AD AL AT BA BE BG BY CH CZ DE DK EE ES FI FR GB GR HR HU IE IS IT LI LT LU LV MC MD ME MK MT NL NO PL PT RO RS SE SI SK SM UA XK".split()
WITH_REGIONS = "AT BE CH DE ES FI FR GB HR IT NL NO PL PT RO SE SK CZ DK HU IE BG".split()
#: Dove l'acqua corre sottoterra e il terreno da solo disegnerebbe fiumi che non ci sono: le Dinaridi dal Carso al Montenegro. Li' un
#: fiume si disegna se il satellite ne vede il letto per almeno [SEEN_BED] della sua lunghezza. Latitudine e longitudine.
KARST = [[(45.85, 13.55), (45.97, 14.10), (45.955, 14.29), (45.90, 14.60), (45.75, 14.85), (45.35, 15.10), (44.95, 15.95), (44.30, 16.60), (43.90, 17.30), (43.30, 18.20), (42.95, 19.20),
          (42.30, 19.40), (41.80, 19.30), (42.30, 18.30), (42.90, 17.20), (43.40, 15.80), (44.20, 14.90), (44.80, 13.70)]]
SEEN_BED = 0.35
#: Un fiume e un punto dove passa di sicuro.
CROSSINGS = [
    ("Senna a Parigi", 48.8570, 2.3420), ("Marna a Lagny", 48.8790, 2.7070), ("Senna a Rouen", 49.4370, 1.0920), ("Loira a Orléans", 47.8960, 1.9040),
    ("Loira a Nantes", 47.2070, -1.5480), ("Garonna a Tolosa", 43.5990, 1.4380), ("Garonna a Bordeaux", 44.8380, -0.5630), ("Rodano a Lione", 45.7570, 4.8400),
    ("Rodano ad Avignone", 43.9530, 4.8010), ("Saona a Mâcon", 46.3060, 4.8350), ("Mosella a Metz", 49.1200, 6.1700), ("Reno a Basilea", 47.5600, 7.5900),
    ("Reno a Strasburgo", 48.5740, 7.8020), ("Reno a Colonia", 50.9410, 6.9630), ("Meno a Francoforte", 50.1070, 8.6820), ("Meno a Würzburg", 49.7930, 9.9260),
    ("Neckar a Heidelberg", 49.4130, 8.7090), ("Danubio a Ulma", 48.3950, 9.9920), ("Danubio a Ratisbona", 49.0210, 12.0970), ("Danubio a Vienna", 48.2250, 16.4100),
    ("Danubio a Budapest", 47.4990, 19.0440), ("Danubio a Belgrado", 44.8240, 20.4500), ("Inn a Innsbruck", 47.2700, 11.3890), ("Salzach a Salisburgo", 47.8020, 13.0430),
    ("Isar a Monaco", 48.1320, 11.5870), ("Elba a Dresda", 51.0550, 13.7390), ("Elba ad Amburgo", 53.5400, 9.9900), ("Elba a Magdeburgo", 52.1300, 11.6480),
    ("Weser a Brema", 53.0740, 8.8030), ("Moldava a Praga", 50.0860, 14.4120), ("Oder a Breslavia", 51.1140, 17.0400), ("Oder a Francoforte", 52.3480, 14.5570),
    ("Vistola a Varsavia", 52.2470, 21.0330), ("Vistola a Cracovia", 50.0520, 19.9340), ("Vistola a Toruń", 53.0050, 18.6050), ("Varta a Poznań", 52.4080, 16.9430),
    ("Nemunas a Kaunas", 54.8960, 23.8800), ("Daugava a Riga", 56.9480, 24.0950), ("Tamigi a Londra", 51.5080, -0.1200), ("Tamigi a Reading", 51.4620, -0.9650),
    ("Severn a Worcester", 52.1890, -2.2250), ("Trent a Nottingham", 52.9380, -1.1380), ("Shannon a Limerick", 52.6670, -8.6270), ("Tago a Toledo", 39.8560, -4.0190),
    ("Tago a Santarém", 39.2230, -8.6760), ("Duero a Zamora", 41.4990, -5.7500), ("Douro a Porto", 41.1410, -8.6130), ("Ebro a Saragozza", 41.6590, -0.8770),
    ("Guadalquivir a Siviglia", 37.3855, -6.0130), ("Guadalquivir a Cordova", 37.8770, -4.7780), ("Guadiana a Badajoz", 38.8830, -6.9750),
    ("Sava a Zagabria", 45.7830, 15.9700), ("Sava a Lubiana", 46.0995, 14.5317), ("Drava a Maribor", 46.5560, 15.6450), ("Tibisco a Seghedino", 46.2500, 20.1530),
    ("Mureș ad Arad", 46.1700, 21.3200), ("Olt a Râmnicu Vâlcea", 45.0990, 24.3780), ("Neretva a Mostar", 43.3370, 17.8150), ("Glomma a Kongsvinger", 60.1900, 12.0000),
    ("Aare a Berna", 46.9470, 7.4530), ("Reno a Colonia-Düsseldorf", 51.2280, 6.7680), ("Mosa a Liegi", 50.6400, 5.5750), ("Mosa a Maastricht", 50.8490, 5.6950)]


def set_up():
    """Lo strumento italiano su questo piano."""
    from pyproj import Transformer
    plane = Transformer.from_crs(4326, PLANE, always_xy=True)

    def project(lat, lon):
        x, y = plane.transform(lon, lat)
        return x / 100, y / 100
    italy.project, italy.PLANE, italy.KARST, italy.CROSSINGS = project, PLANE, [], []
#: Un'isola piu' piccola (km quadrati) a 75 km non e' disegnata, e il chiaro delle sue rive sarebbe una macchia in mezzo al mare.
SHORED_ISLAND = 2.5


def stand(west, north, rows, columns):
    """La griglia dello strumento italiano su un pezzo di Europa: l'angolo in km, i quadrati."""
    italy.WEST, italy.NORTH, italy.ROWS, italy.COLUMNS = west, north, rows, columns
    italy.EAST, italy.SOUTH = west + columns * CELL, north - rows * CELL


def view(column, row):
    """Quanto oltre l'orlo vede un luogo del riquadro, in km. L'app mette il nord vero in alto e il piano resta girato, di 13 gradi a Lisbona e di 28 a
    Reykjavik: gli angoli di quel che si vede arrivano piu' in la' dei lati."""
    from pyproj import Transformer
    back, turn = Transformer.from_crs(PLANE, 4326, always_xy=True), 0.0
    for u in (0, 0.5, 1):
        for v in (0, 0.5, 1):
            lon, lat = back.transform((column + u) * TILE * 1000, -(row + v) * TILE * 1000)
            (x, y), (a, b) = italy.project(lat, lon), italy.project(lat + 0.05, lon)
            turn = max(turn, abs(math.atan2(a - x, b - y)))
    return math.ceil((SEEN * (math.cos(turn) + math.sin(turn)) + 2) / CELL / 4) * CELL * 4


def near_land(cache):
    """Un quadrato ogni 4 km: dove si disegna, cioe' entro [italy.REACH] da una terra che OPERA vede e che non e' l'Italia."""
    import numpy as np
    import shapefile
    from PIL import Image
    from rasterio.features import rasterize
    from rasterio.transform import from_origin
    from scipy import ndimage
    from shapely.geometry import shape
    from shapely.ops import transform
    covered = np.kron(np.array(Image.open(COVERAGE)), np.ones((5, 5), bool))  # 2 km
    path = italy.fetch(COUNTRIES, os.path.join(cache, os.path.basename(COUNTRIES)))
    lands, ours = [], []
    for item in shapefile.Reader(path, encoding="utf-8").iterShapeRecords():
        west, south, east, north = item.shape.bbox
        if item.record["CONTINENT"] in ("Europe", "Asia", "Africa") and north > 30 and west < 60:
            part = shape(item.shape.__geo_interface__).buffer(0)
            from shapely.geometry import box
            part = transform(lambda lo, la, z=None: tuple(v / 10 for v in italy.project(la, lo)), part.intersection(box(-32, 30, 52, 74)))
            if not part.is_empty:
                (ours if item.record["ADM0_A3"] in ("ITA", "SMR", "VAT") else lands).append(part)
    frame = dict(out_shape=covered.shape, transform=from_origin(0, 0, 2, 2), all_touched=True)
    open_to = rasterize(lands, **frame).astype(bool) & ~rasterize(ours, **{**frame, "all_touched": False}).astype(bool) & covered
    return ndimage.distance_transform_edt(~open_to) * 2 <= italy.REACH


def degrees(near):
    """I gradi del terreno che servono: quel che si disegna e quel che gli sta a monte."""
    import numpy as np
    from pyproj import Transformer
    from scipy import ndimage
    back = Transformer.from_crs(PLANE, 4326, always_xy=True)
    rows, columns = np.where(ndimage.distance_transform_edt(~near[::5, ::5]) <= 12)
    lon, lat = back.transform((columns + 0.5) * 10_000, -(rows + 0.5) * 10_000)
    return sorted({(math.floor(a), math.floor(b)) for a, b in zip(lat, lon)})


def terrain(cache, near):
    """La quota e l'acqua di tutta l'immagine, su disco: un file per grandezza, letto a pezzi."""
    import numpy as np
    import rasterio
    from rasterio.transform import from_origin
    from rasterio.warp import Resampling, reproject, transform_bounds
    rows, columns = round(TALL / CELL), round(WIDE / CELL)
    kinds = {"height": (None, "<i2"), "sea": (1, "u1"), "lake": (2, "u1"), "river": (3, "u1")}
    paths = {name: os.path.join(cache, f"europe-{name}.npy") for name in kinds}
    done = os.path.join(cache, "europe-done")
    if os.path.exists(done):
        return paths
    grids = {name: np.lib.format.open_memmap(paths[name], "w+", dtype=kind, shape=(rows, columns)) for name, (_, kind) in kinds.items()}
    grids["sea"][:] = 255

    def tile(at):
        lat, lon = at
        name = f"Copernicus_DSM_COG_30_{'N' if lat >= 0 else 'S'}{abs(lat):02d}_00_{'E' if lon >= 0 else 'W'}{abs(lon):03d}_00"
        for attempt in range(5):
            try:
                return (italy.fetch(italy.DEM.format(name), os.path.join(cache, name + "_DEM.tif")),
                        italy.fetch(italy.WATER.format(name), os.path.join(cache, name + "_WBM.tif")))
            except OSError:
                time.sleep(2 ** attempt)
        raise SystemExit(f"{name}: non si scarica")

    def place(files):
        out = []
        for path, names in zip(files, (("height",), ("sea", "lake", "river"))):
            if not path:
                continue
            with rasterio.open(path) as source:
                box = transform_bounds(source.crs, PLANE, *source.bounds, densify_pts=41)
                left, right = max(0, int(box[0] / 1000 / CELL) - 4), min(columns, int(box[2] / 1000 / CELL) + 4)
                top, foot = max(0, int(-box[3] / 1000 / CELL) - 4), min(rows, int(-box[1] / 1000 / CELL) + 4)
                if left >= right or top >= foot:
                    continue
                values = source.read(1)
                for name in names:
                    here = np.full((foot - top, right - left), -9999, "f4")
                    kind = kinds[name][0]
                    reproject(values.astype("f4") if kind is None else (values == kind).astype("f4"), here, src_transform=source.transform,
                              src_crs=source.crs, dst_transform=from_origin(left * CELL * 1000, -top * CELL * 1000, CELL * 1000, CELL * 1000),
                              dst_crs=PLANE, resampling=Resampling.average, dst_nodata=-9999)
                    out.append((name, top, left, here))
        return out
    wanted = degrees(near)
    with ThreadPoolExecutor(12) as pool:
        files = [f for f in pool.map(tile, wanted) if any(f)]
    with ThreadPoolExecutor(4) as pool:
        for count, pieces in enumerate(pool.map(place, files)):
            for name, top, left, here in pieces:
                view, seen = grids[name][top:top + here.shape[0], left:left + here.shape[1]], here > -9000
                view[seen] = np.round(here[seen] * (1 if name == "height" else 255))
            if count % 200 == 0:
                print(f"terreno {count}/{len(files)}", flush=True)
    for grid in grids.values():
        grid.flush()
    with open(done, "w") as f:
        f.write("ok")
    return paths


def outlines(cache):
    """I confini nel piano, ogni tratto una volta e solo sulla terra: 1 fra due stati, 0 fra due regioni."""
    import pyarrow.parquet as parquet
    from shapely import from_wkb
    from shapely.geometry import LineString
    path = os.path.join(cache, "overture-boundaries.parquet")
    if not os.path.exists(path):
        urllib.request.urlretrieve(OVERTURE, path + ".part")
        os.replace(path + ".part", path)
    out = []
    for row in parquet.read_table(path, columns=["geometry", "subtype", "class", "country", "bbox"],
                                  filters=[("subtype", "in", ["country", "region"]), ("class", "=", "land")]).to_pylist():
        box = row["bbox"]
        if box["xmin"] > 45 or box["xmax"] < -26 or box["ymax"] < 33 or box["ymin"] > 73 or row["subtype"] == "region" and row["country"] not in WITH_REGIONS:
            continue
        shape = from_wkb(row["geometry"])
        for part in getattr(shape, "geoms", [shape]):
            out.append((int(row["subtype"] == "country"), LineString([italy.project(la, lo) for lo, la, *_ in part.coords])))
    return out


def geonames(cache, codes, keep):
    """Le righe di GeoNames che [keep] vuole, paese per paese, e i loro nomi italiani e inglesi."""
    rows, said = [], {}

    def lines(path, name):
        with zipfile.ZipFile(path) as z:
            yield from csv.reader(io.TextIOWrapper(z.open(name), "utf-8"), delimiter="\t", quoting=csv.QUOTE_NONE)
    for code in codes:
        path = italy.fetch(f"{GEONAMES}{code}.zip", os.path.join(cache, f"geonames-{code}.zip"))
        ours = [row for row in lines(path, f"{code}.txt") if keep(row)] if path else []
        rows += ours
        home = AT_HOME.get(code)
        ids = {row[0] for row in ours if home or row[6] == "H" or int(row[14]) >= KNOWN}
        path = italy.fetch(f"{GEONAMES}alternatenames/{code}.zip", os.path.join(cache, f"names-{code}.zip")) if ids else None
        for row in lines(path, f"{code}.txt") if path else ():
            # Il preferito vince; i nomi storici e quelli di scherzo non sono nomi.
            if row[1] in ids and row[2] in ("it", "en", home) and "1" not in row[6:8]:
                key, preferred = (row[1], row[2]), row[4] == "1"
                if key not in said or preferred and not said[key][1]:
                    said[key] = row[3], preferred
    return rows, {key: name for key, (name, _) in said.items()}


#: Dove il nome italiano o quello inglese di GeoNames non e' quello che si usa; None toglie una riga sbagliata (abitanti di un'altra).
ITALIAN = {
    "Málaga": "Malaga", "Pristina": "Pristina", "Aarhus": "Aarhus", "Elche": "Elche", "Halle": "Halle", "'s-Hertogenbosch": "'s-Hertogenbosch",
    "Székesfehérvár": "Székesfehérvár", "Plovdiv": "Plovdiv", "Cadiz": "Cadice", "A Coruña": "La Coruña", "San Sebastián": "San Sebastián",
    "Ludwigshafen am Rhein": "Ludwigshafen", "Lviv": "Leopoli", "Odesa": "Odessa", "Mechelen": "Mechelen",
    "Århus": "Aarhus", "Marburg an der Lahn": "Marburg", "Hanau am Main": "Hanau", "Almere Stad": "Almere", "Saint Andrews": "St Andrews",
    "Port-Vladimir": None, "Meikle Earnock": None, "Klinteby Frihed": None, "Santo António dos Olivais": None, "Černý Most": None}
ENGLISH = {"San Sebastián": "San Sebastián", "Ruse": "Ruse", "Århus": "Aarhus", "Almere Stad": "Almere", "Saint Andrews": "St Andrews"}
#: Il nome di casa, dove quello di GeoNames e' di un'altra lingua del paese: in Finlandia spesso e' lo svedese.
AT_HOME = {"FI": "fi"}
#: Righe che darebbero a un lago grande il nome di un suo angolo.
NOT_LAKES = {"Kleiner Wannsee", "Krampnitzsee"}
#: Qui l'italiano dei file e' una traslitterazione che nessuno legge: vale il nome inglese.
AS_ENGLISH = ("UA", "BY")
#: Quanti abitanti per km quadrato ha una citta' fitta: dice fin dove arriva.
CROWDED = 2500


def short(name):
    """Il nome come sta su una carta: uno solo dei due di un paese basco, senza il fiume fra parentesi ne' il titolo anseatico."""
    name = re.sub(r"^(Universitäts- und )?Hansestadt ", "", re.sub(r" \(.*\)$", "", name))
    return name.split(" / ")[-1]


def towns(rows, said, near):
    """Le citta', le piu' grandi prima: nome, est, nord, abitanti e il nome inglese se e' un altro."""
    kept, codes = [], {}
    for row in sorted((r for r in rows if r[6] == "P"), key=lambda r: (-int(r[14]), r[0])):
        x, y = italy.project(float(row[4]), float(row[5]))
        if not (0 <= x < WIDE * 10 and 0 <= -y < TALL * 10 and near[int(-y / 20), int(x / 20)]) or ITALIAN.get(row[1], "") is None:
            continue
        # Una citta' sola dove il codice dice lo stesso comune, e dove il suo comincia con quello di una piu' grande ed e' dentro quella: gli
        # arrondissement di Parigi, i quartieri di Varsavia, di Londra e di Madrid sono scritti come citta'.
        code = tuple(c for c in [row[8], *row[10:14]] if c)
        part = row[13] and code in codes
        for size in range(2, len(code) + 1):
            for u, v, people in codes.get(code[:size], ()):
                part = part or math.hypot(x - u, y - v) / 10 < math.sqrt(people / CROWDED / math.pi)
        if part:
            continue
        codes.setdefault(code, []).append((x, y, int(row[14])))
        key = row[0]
        name = said.get((key, AT_HOME.get(row[8])), row[1])
        english = ENGLISH.get(name) or said.get((key, "en") if int(row[14]) >= KNOWN else None, name)
        ours = ITALIAN.get(name) or (english if row[8] in AS_ENGLISH else said.get((key, "it") if int(row[14]) >= KNOWN else None, name))
        ours, english = ITALIAN.get(ours) or short(ours), short(english)
        kept.append([ours, round(x), round(y), int(row[14])] + ([english] if english != ours else []))
    return sorted(kept, key=lambda t: (-t[3], t[0]))


def seas(cache):
    """I mari di Natural Earth, i piu' piccoli prima: il primo che contiene un punto e' il suo."""
    import shapefile
    from shapely.geometry import Polygon, box, shape
    from shapely.ops import transform
    out = []
    path = italy.fetch(MARINE, os.path.join(cache, os.path.basename(MARINE)))
    for item in shapefile.Reader(path, encoding="utf-8").iterShapeRecords():
        ours, english = item.record["name_it"], item.record["name_en"]
        if not ours or not english:
            continue
        part = shape(item.shape.__geo_interface__).buffer(0).intersection(box(-32, 30, 52, 74))
        if part.is_empty:
            continue
        part = transform(lambda lo, la, z=None: italy.project(la, lo), part.segmentize(0.5)).buffer(0)
        name = SEA_NAMES.get(english, (ours[0].upper() + ours[1:], english))
        out += [(piece.area, *name, piece.simplify(8)) for piece in getattr(part, "geoms", [part]) if piece.geom_type == "Polygon"]
    # Quelli della carta italiana prima di tutti: davanti a Nizza Natural Earth ha solo il Mediterraneo.
    ours = [(name, english, Polygon([italy.project(*corner) for corner in ring]).buffer(0)) for name, english, ring in italy.SEAS]
    return ours + [found[1:] for found in sorted(out, key=lambda s: s[0])]


#: I nomi di Natural Earth che non si leggono su una carta.
SEA_NAMES = {"North Atlantic Ocean": ("Oceano Atlantico", "Atlantic Ocean"), "Atlantic Ocean": ("Oceano Atlantico", "Atlantic Ocean")}


def lakes(water, shore, rows, said):
    """I laghi col nome, i piu' grandi prima, ognuno nel punto piu' lontano dalle rive."""
    import numpy as np
    from scipy import ndimage
    pieces, _ = ndimage.label(water > 0.5, np.ones((3, 3)))
    size = np.bincount(pieces.ravel()) * CELL ** 2
    size[0] = 0
    best = {}
    for row in rows:
        if row[6] != "H" or row[1] in NOT_LAKES:
            continue
        r, c = (int(round(v)) for v in italy.cell(*italy.project(float(row[4]), float(row[5]))))
        if not (2 <= r < italy.ROWS - 2 and 2 <= c < italy.COLUMNS - 2):
            continue
        around = pieces[r - 2:r + 3, c - 2:c + 3]
        piece = around[2, 2] or around.max()
        # Quel che e' piu' grande del Ladoga e' mare.
        if piece and NAMED_LAKE <= size[piece] < 20_000 and len(row[3]) >= best.get(piece, (-1,))[0]:
            best[piece] = len(row[3]), row
    found = ndimage.find_objects(pieces)
    out = []
    for piece, (_, row) in best.items():
        spot = found[piece - 1]
        inside = np.where(pieces[spot] == piece, shore[spot], -1)
        r, c = np.unravel_index(inside.argmax(), inside.shape)
        name = said.get((row[0], AT_HOME.get(row[8])), row[1])
        ours, english = (said.get((row[0], language), name) for language in ("it", "en"))
        out.append([ours, english, round((italy.WEST + (spot[1].start + c + 0.5) * CELL) * 10), round((italy.NORTH - (spot[0].start + r + 0.5) * CELL) * 10),
                    round(float(size[piece]), 1)])
    return sorted(out, key=lambda l: (-l[4], l[0]))


SHARED = {}


def share(cache):
    """Quel che ogni gruppo di riquadri legge, letto una volta per processo."""
    if not SHARED:
        import pickle
        set_up()
        with open(os.path.join(cache, "europe-shared.pickle"), "rb") as f:
            SHARED.update(pickle.load(f))
    return SHARED


def group(job):
    """I riquadri di un gruppo: nome del file e contenuto."""
    import numpy as np
    from scipy import ndimage
    from shapely.geometry import LineString, Polygon, box
    from shapely.ops import unary_union
    from shapely.prepared import prep
    first_column, first_row, only, cache = job
    known = share(cache)
    side = round((GROUP * TILE + 2 * MARGIN) / CELL)
    west, north = first_column * TILE - MARGIN, -(first_row * TILE - MARGIN)
    stand(west, north, side, side)
    ground = {}
    top, left = round(-north / CELL), round(west / CELL)
    for name, path in known["terrain"].items():
        whole = np.load(path, mmap_mode="r")
        out = np.full((side, side), 1.0 if name == "sea" else 0.0, "f4")
        r0, r1, c0, c1 = max(0, top), min(whole.shape[0], top + side), max(0, left), min(whole.shape[1], left + side)
        out[r0 - top:r1 - top, c0 - left:c1 - left] = whole[r0:r1, c0:c1] / (1 if name == "height" else 255)
        ground[name] = out
    coarse_near = np.zeros((side // 8, side // 8), bool)  # 2 km
    r0, r1, c0, c1 = max(0, top // 8), min(known["near"].shape[0], (top + side) // 8), max(0, left // 8), min(known["near"].shape[1], (left + side) // 8)
    coarse_near[r0 - top // 8:r1 - top // 8, c0 - left // 8:c1 - left // 8] = known["near"][r0:r1, c0:c1]
    near = np.repeat(np.repeat(coarse_near, 8, 0), 8, 1)
    water = italy.water_of(ground)
    shore = ndimage.distance_transform_edt(water > 0.5) * CELL
    dry, count = ndimage.label(water <= 0.5)
    islets = np.bincount(dry.ravel(), minlength=count + 1) * CELL ** 2 < SHORED_ISLAND
    islets[0] = False
    open_shore = ndimage.distance_transform_edt((water > 0.5) | islets[dry]) * CELL
    off = ndimage.distance_transform_edt(water <= 0.5) * CELL
    light = np.where(near & (water <= 0.5), italy.shading(ground["height"]), italy.FLAT)
    karst = unary_union([Polygon([italy.project(*corner) for corner in area]) for area in KARST])
    bed = ndimage.maximum_filter(ground["river"] > 0.04, 3)
    streams = []
    for basin, *flat in italy.rivers(ground, water, near):
        line = LineString(italy.points_of(flat))
        under = line.intersection(karst) if line.intersects(karst) else None
        for part in getattr(under, "geoms", [under]):
            if part is None or part.length == 0:
                continue
            cells = [[int(round(v)) for v in italy.cell(p.x, p.y)] for p in (part.interpolate(at) for at in np.arange(0, part.length + 1, 5))]
            if np.mean([bed[min(max(r, 0), side - 1), min(max(c, 0), side - 1)] for r, c in cells]) < SEEN_BED:
                line = line.difference(part.buffer(0.5))
        streams += [(basin, piece) for piece in getattr(line, "geoms", [line]) if piece.length > 10]
    named = lakes(np.where(near, water, 0), shore, known["features"], known["said"])
    files = {}
    for column in range(first_column, min(first_column + GROUP, COLUMNS)):
        for row in range(first_row, min(first_row + GROUP, ROWS)):
            name = f"{column}_{row}"
            r, c = round((row * TILE + north) / CELL), round((column * TILE - west) / CELL)
            beyond = view(column, row)
            n, v = round(TILE / CELL), round(beyond / CELL)
            cut = slice(r, r + n), slice(c, c + n)
            if only and name not in only or not near[cut].any():
                continue

            def coarse(values):
                return values[cut].reshape(n // italy.COARSE, italy.COARSE, n // italy.COARSE, italy.COARSE).mean((1, 3))
            high = coarse(np.where(near, np.maximum(ground["height"], 0), 0)) / italy.HEIGHT_STEP
            sea = coarse(np.where(near, open_shore, 0)) / italy.SHORE_STEP
            if (near[cut] & (water[cut] <= 0.5)).any():
                files[f"{name}_shade.webp"] = italy.picture(light[cut] * 255, 50)
                files[f"{name}_height.webp"] = italy.picture(high, 60)
                files[f"{name}_shore.webp"] = italy.picture(sea, 60)
            # Le linee e i nomi, anche di quel che si vede oltre il riquadro.
            wide = slice(r - v, r + n + v), slice(c - v, c + n + v)
            frame = box((column * TILE - beyond) * 10, -((row + 1) * TILE + beyond) * 10, ((column + 1) * TILE + beyond) * 10, -(row * TILE - beyond) * 10)
            stand(column * TILE - beyond, -(row * TILE - beyond), n + 2 * v, n + 2 * v)
            waters = italy.shapes(np.where(ndimage.binary_dilation(near[wide], iterations=4), water[wide], 0))
            stand(west, north, side, side)
            inside = prep(frame)

            def pieces(line):
                part = line.intersection(frame) if inside.intersects(line) else None
                return [p for p in getattr(part, "geoms", [part]) if p is not None and p.geom_type == "LineString" and p.length > 10]
            rivers = [[basin, *flat] for basin, line in streams for p in pieces(line) if (flat := italy.deltas(p.coords))]
            lines = []
            for state, line in known["borders"]:
                for part in pieces(line):
                    run = []
                    for at in [*np.arange(0, part.length, 5), part.length, None]:
                        point = part.interpolate(at) if at is not None else None
                        if point is not None:
                            i, j = (min(max(int(round(q)), 0), side - 1) for q in italy.cell(point.x, point.y))
                            if off[i, j] > 0.4 and near[i, j]:
                                run.append((point.x, point.y))
                                continue
                        if len(run) > 3 and (flat := italy.deltas(LineString(run).simplify(1.5).coords)):
                            lines.append([state, *flat])
                        run = []
            box_of = frame.bounds

            def within(x, y):
                return box_of[0] <= x <= box_of[2] and box_of[1] <= y <= box_of[3]
            waters_named = []
            for ours, english, area in known["seas"]:
                part = area.intersection(frame) if inside.intersects(area) else None
                for piece in getattr(part, "geoms", [part]):
                    if piece is not None and piece.geom_type == "Polygon" and piece.area > 2_000:
                        waters_named.append([ours, english, *(round(q) for point in piece.exterior.coords[:-1] for q in point)])
            text = json.dumps({
                "frame": {"west": 0, "north": 0, "cell": CELL, "coarse": CELL * italy.COARSE, "flat": round(italy.FLAT * 255), "metres": italy.HEIGHT_STEP,
                          "shore": italy.SHORE_STEP, "tile": TILE},
                "water": waters, "rivers": sorted(rivers, key=lambda q: (-q[0], q[1:])), "borders": sorted(lines),
                "towns": [t for t in known["towns"] if within(t[1], t[2])], "seas": waters_named, "lakes": [l for l in named if within(l[2], l[3])]
            }, ensure_ascii=False, separators=(",", ":")) + "\n"
            files[f"{name}.json"] = text.encode()
    return files


def crossings(folder):
    """I fiumi fuori dal loro letto, fra quelli dei riquadri che ci sono."""
    from shapely.geometry import LineString, Point
    held, wrong = {}, []
    for name, la, lo in CROSSINGS:
        spot = Point(*italy.project(la, lo))
        path = os.path.join(folder, f"{int(spot.x // (TILE * 10))}_{int(-spot.y // (TILE * 10))}.json")
        if not os.path.exists(path):
            continue
        if path not in held:
            with open(path, encoding="utf-8") as f:
                held[path] = [LineString(italy.points_of(flat)) for _, *flat in json.load(f)["rivers"]]
        away = min((line.distance(spot) for line in held[path]), default=9e9) / 10
        if away > italy.RIVER_OFF:
            wrong.append(f"{name}: {away:.1f} km")
    return wrong


def main():
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--check", action="store_true", help="dice se i file sono quelli che lo strumento scrive")
    parser.add_argument("--cache", default=italy.CACHE, help="dove stanno i file scaricati (%(default)s)")
    parser.add_argument("--out", default=OUT, help="dove vanno i riquadri (%(default)s)")
    parser.add_argument("--only", nargs="*", help="solo questi riquadri, colonna_riga")
    parser.add_argument("--jobs", type=int, default=2, help="gruppi insieme: circa quattro gigabyte di memoria l'uno")
    args = parser.parse_args()
    import pickle
    os.makedirs(args.cache, exist_ok=True)
    os.makedirs(args.out, exist_ok=True)
    set_up()
    shared = os.path.join(args.cache, "europe-shared.pickle")
    near = near_land(args.cache)
    if not os.path.exists(shared):
        ground = terrain(args.cache, near)
        codes = [c for c in STATES if c not in ("XK",)] + ["XK", "RU", "FO", "JE", "GG", "IM", "GI", "AX", "SJ"]

        def keep(row):
            if row[6] == "P":
                return int(row[14] or 0) >= italy.SMALLEST and row[7] not in ("PPLX", "PPLH", "PPLQ", "PPLW")
            return row[6] == "H" and row[7] in ("LK", "LKS", "RSV", "LGN", "LKC", "LKO")
        rows, said = geonames(args.cache, codes, keep)
        with open(shared + ".part", "wb") as f:
            pickle.dump({"terrain": ground, "near": near, "borders": outlines(args.cache), "seas": seas(args.cache), "said": said,
                         "towns": towns(rows, said, near), "features": [r for r in rows if r[6] == "H"]}, f)
        os.replace(shared + ".part", shared)
    jobs = []
    for column in range(0, COLUMNS, GROUP):
        for row in range(0, ROWS, GROUP):
            names = {f"{c}_{r}" for c in range(column, column + GROUP) for r in range(row, row + GROUP)}
            if not args.only or names & set(args.only):
                size = TILE // 2
                if near[row * size:(row + GROUP) * size, column * size:(column + GROUP) * size].any():
                    jobs.append((column, row, args.only, args.cache))
    behind, total, kept = [], 0, set()
    with ProcessPoolExecutor(args.jobs) as pool:
        for files in pool.map(group, jobs):
            for name, body in files.items():
                path = os.path.join(args.out, name)
                kept.add(name)
                total += len(body)
                if args.check:
                    if not os.path.exists(path) or not italy.same(name, body, open(path, "rb").read()):
                        behind.append(name)
                    continue
                with open(path, "wb") as f:
                    f.write(body)
            print(f"{len(kept)} file, {total / 1e6:.1f} MB", flush=True)
    if not args.only:
        for name in set(os.listdir(args.out)) - kept:
            behind.append(name) if args.check else os.remove(os.path.join(args.out, name))
    wrong = crossings(args.out)
    if wrong:
        print("Fiumi fuori dal loro letto: " + "; ".join(wrong))
    if args.check:
        print("in pari" if not behind else f"da rifare ({', '.join(sorted(behind)[:8])}…): python tools/gen_radar_map_eu.py")
    return 1 if behind or wrong else 0


if __name__ == "__main__":
    sys.exit(main())
