# Third-party licenses

Chiaro itself is GPL-3.0 (`LICENSE` at the repo root). What ships inside the APK and is
not ours:

| What | License | Where |
|---|---|---|
| [Inter](https://github.com/rsms/inter) (the app's typeface, bundled as `res/font/inter_variable.ttf`) | SIL Open Font License 1.1 | `Inter-OFL.txt` |
| [Google Sans](https://fonts.google.com/specimen/Google+Sans) (the app's second typeface, one Settings tap away, bundled as `res/font/google_sans_variable.ttf`: the upstream `ofl/googlesans` variable font with its unused axes pinned and its glyph set cut to what this app prints, by `tools/import_google_sans.py`) | SIL Open Font License 1.1 | `GoogleSans-OFL.txt` |
| [Warning zone geometry](https://github.com/pcm-dpc/DPC-Bollettini-Criticita-Idrogeologica-Idraulica) (the Dipartimento della Protezione Civile's 187 criticality zones, simplified to 500 m and bundled as `core/data/src/main/assets/warning_zones_it.json` so a place is located offline by where it is) | CC BY 4.0 | the source repo's own notice |
| [GeoNames](https://www.geonames.org) (name and position of the towns under the radar's image, in Italy from 7 000 people and beyond its borders from 20 000; outside Italy, in `radar_eu/`, the towns from 7 000 and the lakes, straight from its own files, by `tools/gen_radar_map_eu.py`; through the `geonamescache` package, by `tools/gen_radar_map.py`, into `app/src/main/assets/radar_map_it.json`, with the regions' borders joined from the warning zones above) | CC BY 4.0 | the site's own notice |
| Copernicus DEM GLO-90 (the relief, the coasts, the lakes and the course of the rivers under the radar's image: `tools/gen_radar_map.py` derives `radar_shade_it.webp`, `radar_height_it.webp`, `radar_shore_it.webp` and the waters of `radar_map_it.json`, and `tools/gen_radar_map_eu.py` the same for the rest of Europe in `radar_eu/`, from its heights and its water mask, read from the [public bucket on AWS](https://copernicus-dem-90m.s3.amazonaws.com/readme.html) on 29 Dec 2026). The notice its licence dictates: «produced using Copernicus WorldDEM-90 © DLR e.V. 2010-2014 and © Airbus Defence and Space GmbH 2014-2018 provided under COPERNICUS by the European Union and ESA; all rights reserved». The organisations in charge of the Copernicus programme by law or by delegation do not incur any liability for any use of the Copernicus WorldDEM-90. Who redistributes these files is bound by the same two sentences | [free licence for the general public](https://docs.sentinel-hub.com/api/latest/static/files/data/dem/resources/license/License-COPDEM-30.pdf) (art. 4: reproduction, distribution, adaptation; art. 6: the notices), the one the bucket links for GLO-30 and GLO-90. The PDF inside each tile is another one, of the restricted `-R` series | the notice here and in Settings |
| [Natural Earth](https://www.naturalearthdata.com) (the borders between the other countries, in the same file; the names of the seas in `app/src/main/assets/radar_eu/`) | public domain | asks for nothing |
| [OpenStreetMap](https://www.openstreetmap.org/copyright) (the borders of countries and regions under the European radar's image, in the `.json` files of `app/src/main/assets/radar_eu/`, simplified to 150 m; taken from the `division_boundary` file of [Overture Maps](https://docs.overturemaps.org/attribution), release 2026-12-16.0, by `tools/gen_radar_map_eu.py`). © OpenStreetMap contributors, Overture Maps Foundation. The `borders` lists of those files are a database derived from it and come under the same license | [ODbL 1.0](https://opendatacommons.org/licenses/odbl/1-0/) | the notice here, in Settings and at the foot of the page that shows them |
| [d3-celestial](https://github.com/ofrohn/d3-celestial) by Olaf Frohn (the lines of the eighty-eight constellations and the point each name is written at, from `data/constellations.lines.json` and `data/constellations.json` at commit `7e720a3`, read on 10 Nov 2026; `tools/gen_constellations.py` moves every end of a line onto the star of the Yale catalogue it stands on and writes `core/domain/src/main/resources/.../sky/constellations.bin`. The in-app credit says «adapted for Chiaro» for that reason. The names of the constellations are not taken from it: they are the app's own strings) | BSD 3-Clause | `d3-celestial-BSD-3-Clause.txt` |
| [Material Icons](https://github.com/google/material-design-icons) — the outlined `place` glyph, copied into `res/drawable/ic_place_pin.xml` because a widget cannot draw the Compose `ImageVector` the app screens use (until 11 Dec 2026 also ten outlined glyphs for the details grid's eyebrows, which are the app's own drawings since) | Apache 2.0 | `MaterialIcons-Apache-2.0.txt` |

Weather data comes from [Open-Meteo](https://open-meteo.com), which is free for
non-commercial use under CC BY 4.0 and needs no API key.

The rain of now, in Italy, is read from the Protezione Civile's
[Radar-DPC](https://dpc-radar.readthedocs.io/it/latest/) platform, CC BY-SA 4.0: the app says whether it rains at a place
and, with rain nearby, draws the image around it in its own colours, with the source and the license under it.
The rain of the rest of Europe is read from the public files of EUMETNET's
[OPERA](https://eumetnet.github.io/openradardata-documentation/) programme, the mosaic of the national weather services' radars, CC BY 4.0, and
drawn in the app's own colours.
The alerts of places in the United States are the [National Weather Service](https://www.weather.gov)'s, in the public domain.

The stars the sky draws are the Yale Bright Star Catalogue, 5th edition (Hoffleit & Warren
1991), which is in the public domain and asks for nothing: `tools/gen_bright_stars.py` says
where it is read from.

None of these attributions live only in this file. Every one of them is a row in
Settings → «Data and credits», each linking to its source, and the guide names Open-Meteo
where it explains where the numbers come from: a licence that asks for credit is not
satisfied by a file the reader never opens.
