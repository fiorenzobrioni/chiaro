#!/usr/bin/env python3
"""Draws Chiaro's own weather conditions: 28 drawings, each for a light and a dark ground.

    python tools/draw_conditions.py            # writes the drawables and the Kotlin table
    python tools/draw_conditions.py --check    # fails if what is on disk is not what it draws

THE TRIAL OF 11 DEC 2026 (committente, on a board of the whole set he approved that day): the
conditions leave Meteocons for a family drawn here. One variant only, no line and no filled
style, and no motion yet. The metric marks and the Sky's marks are still Meteocons' until the
trial is judged on a phone (`PLANNING.md`, «Le icone di Chiaro»).

The rules of the family:

- **Three hours, one light.** The app's three source colours paint it (DESIGN §2.2): the golden
  hour is the sun and the lightning, the daylight sky is what falls as water, the blue hour is
  the moon and the stars; the clouds are the paper in shade. Every closed shape carries ONE
  linear ramp, from its light tone at the upper left of its box to its full tone at the lower
  right: the light of the app's icon (`draw_launcher_icon.py`).
- **A full shape with a contour of its own hue.** A pastel fill cannot hold 3:1 on the paper
  (the cloud's is under 2:1), so the contour carries the contrast and the fill carries the
  colour. On a dark ground the fill is enough and the contour only softens the edge. CONTOUR
  below is measured against the surfaces of both dresses every time this runs, and the run
  fails under 3:1 (`ChiaroConditionsTest` measures the files again).
- **Seven bricks.** Sun, moon, cloud, drop, flake, bolt and veil: every state is a composition
  of them, so no state lacks a drawing and none is composed from another family's.
- **The sky climbs in steps**, as it did (ChiaroIcons.conditionLineRes): the cloud is 0, 52%,
  82% and 100% of itself from clear to overcast, and what falls from a closed sky falls from
  one cloud.
- **Possible is one sign fewer, and lighter**: two drops or flakes at POSSIBLE_ALPHA. That is
  under 3:1 on the paper (measured below and printed), where the rule the composed Meteocons
  followed was «60%, or as light as 3:1 allows». It is kept as approved and is an open point of
  the trial; the shape says it too (one sign fewer).

The geometry is the board's, unit for unit: a 64-unit box, paths written as on the board and
placed with the same translations and scales. Android's vectors have no `objectBoundingBox`
gradients, no dashes and no `<use>`, so this file resolves all three: every path is emitted in
absolute units, every ramp gets the two points that reproduce the SVG ramp on its box
(`linear_ramp`), and the dotted cloud of «not available» is its dots. A contour over a ramp is
written as a second path, for the reason given where it is written (`vector`).

It owns `res/drawable/ch_*.xml` (light ground), `chn_*.xml` (dark ground) and
`ui/icons/ChiaroConditions.kt`. Nothing there is edited by hand.
"""

import argparse
import math
import re
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from color_math import contrast, hex_to_rgb, rgb_to_hex  # noqa: E402

ROOT = Path(__file__).resolve().parent.parent
RES = ROOT / "app/src/main/res/drawable"
TABLE = ROOT / "app/src/main/kotlin/com/callbackdev/chiaro/ui/icons/ChiaroConditions.kt"

BOX = 64
#: The contour of an unscaled brick, in units of the box; a scaled brick keeps it (the board
#: gives the scaled ones a width that the scale brings back to this, to a few hundredths).
CONTOUR_WIDTH = 2.25

#: The ramps, light tone to full tone. The same on both grounds: the pastel is the identity.
RAMPS = {
    "sun": ("#FFEDB5", "#FFB83A"),
    "cloud": ("#FBFCFF", "#C3CEEB"),
    "storm": ("#E2E6F3", "#9FACD2"),
    "moon": ("#F4EEFC", "#B6A0E6"),
    "bolt": ("#FFE795", "#FFA41C"),
}
#: The sun's halo: one amber, half opaque from the disc's edge out to nothing.
HALO = "#FFC95A"
HALO_ALPHA = 0.5
HALO_FROM = 0.55

#: The contours and the small signs, per ground. The light ones are the deep tones that hold
#: 3:1 on the paper; the dark ones are lighter, where the fill already stands out.
CONTOUR = {
    "light": {
        "sun": "#C27A00", "cloud": "#7C8BB8", "storm": "#63729C", "moon": "#7A5FB0",
        "rain": "#2A86C0", "snow": "#5F7FD0", "fog": "#7C8BB8", "star": "#8A6FC2",
    },
    "dark": {
        "sun": "#F2B544", "cloud": "#93A1CC", "storm": "#7B89B5", "moon": "#A792DD",
        "rain": "#7CC4EE", "snow": "#C3D0F7", "fog": "#AAB6DA", "star": "#D6C8F5",
    },
}
#: The surfaces a set can meet: both dresses (DESIGN §2.5), as `IconContrastTest` reads them.
GROUNDS = {"light": ("#FCF9F3", "#F6FAFF"), "dark": ("#16130E", "#0D141B")}
FLOOR = 3.0
POSSIBLE_ALPHA = 0.6

# The bricks, as the board writes them.
CLOUD = "M19 48A9 9 0 0 1 19 30A12 12 0 0 1 42.9 28.5A10 10 0 1 1 46 48Z"
MOON = "M29.9 18.2A14 14 0 1 0 45.4 36.2A12 12 0 0 1 29.9 18.2Z"
STAR = "M0-6q.8 5.2 6 6q-5.2.8-6 6q-.8-5.2-6-6q5.2-.8 6-6Z"
FLAKE = "M0-3.6V3.6M-3.1-1.8L3.1 1.8M-3.1 1.8L3.1-1.8"
BOLT = "M35 36L27 47h5.2l-3 10l11.5-14H35l3.5-7Z"
RAIN3 = "M23 46l-3.6 9M33 46l-3.6 9M43 46l-3.6 9"
RAIN2 = "M27 46l-3.6 9M39 46l-3.6 9"
DRIZZLE = "M23 46l-1.2 3M33 46l-1.2 3M43 46l-1.2 3M28 53l-1.2 3M38 53l-1.2 3"
VEIL = "M10 33H44M22 41H56"
BARS = "M10 41H54M16 48.5H50M10 56H40"
SUN_CENTRE, SUN_DISC, SUN_HALO = (32.0, 32.0), 14.5, 23.5


# ---------------------------------------------------------------- geometry

_TOKEN = re.compile(r"[MmLlHhVvAaQqZz]|-?(?:\d+\.\d*|\.\d+|\d+)")
_ARITY = {"M": 2, "L": 2, "H": 1, "V": 1, "A": 7, "Q": 4, "Z": 0}


def parse(d: str):
    """An SVG path as absolute commands: M, L, A, Q and Z only (H, V and the relative
    forms are resolved here)."""
    tokens = _TOKEN.findall(d)
    out, i, x, y, start = [], 0, 0.0, 0.0, (0.0, 0.0)
    while i < len(tokens):
        cmd = tokens[i]
        i += 1
        rel, kind = cmd.islower(), cmd.upper()
        args = [float(t) for t in tokens[i:i + _ARITY[kind]]]
        i += _ARITY[kind]
        ox, oy = (x, y) if rel else (0.0, 0.0)
        if kind == "Z":
            out.append(("Z",))
            x, y = start
        elif kind == "H":
            x = args[0] + ox
            out.append(("L", x, y))
        elif kind == "V":
            y = args[0] + oy
            out.append(("L", x, y))
        elif kind == "A":
            rx, ry, rot, large, sweep, ex, ey = args
            x, y = ex + ox, ey + oy
            out.append(("A", rx, ry, rot, large, sweep, x, y))
        elif kind == "Q":
            cx, cy, ex, ey = args
            out.append(("Q", cx + ox, cy + oy, ex + ox, ey + oy))
            x, y = ex + ox, ey + oy
        else:
            x, y = args[0] + ox, args[1] + oy
            out.append((kind, x, y))
            if kind == "M":
                start = (x, y)
    return out


def place(cmds, tx=0.0, ty=0.0, s=1.0):
    """SVG's `translate(tx,ty) scale(s)`: scaled about the origin, then moved."""
    out = []
    for c in cmds:
        k = c[0]
        if k == "Z":
            out.append(c)
        elif k == "A":
            out.append(("A", c[1] * s, c[2] * s, c[3], c[4], c[5], c[6] * s + tx, c[7] * s + ty))
        else:
            pts = [v * s + (tx if j % 2 == 0 else ty) for j, v in enumerate(c[1:])]
            out.append((k, *pts))
    return out


def circle(cx, cy, r):
    return [("M", cx - r, cy), ("A", r, r, 0, 1, 1, cx + r, cy), ("A", r, r, 0, 1, 1, cx - r, cy), ("Z",)]


def _arc_points(x0, y0, rx, ry, large, sweep, x1, y1, n=96):
    """The points of an SVG arc without rotation (none of the bricks has one)."""
    dx, dy = (x0 - x1) / 2, (y0 - y1) / 2
    lam = dx * dx / (rx * rx) + dy * dy / (ry * ry)
    if lam > 1:
        rx, ry = rx * math.sqrt(lam), ry * math.sqrt(lam)
    num = rx * rx * ry * ry - rx * rx * dy * dy - ry * ry * dx * dx
    den = rx * rx * dy * dy + ry * ry * dx * dx
    coef = math.sqrt(max(0.0, num / den)) * (1 if large != sweep else -1)
    cxp, cyp = coef * rx * dy / ry, -coef * ry * dx / rx
    cx, cy = cxp + (x0 + x1) / 2, cyp + (y0 + y1) / 2
    a0 = math.atan2((dy - cyp) / ry, (dx - cxp) / rx)
    a1 = math.atan2((-dy - cyp) / ry, (-dx - cxp) / rx)
    da = a1 - a0
    if sweep == 0 and da > 0:
        da -= 2 * math.pi
    if sweep == 1 and da < 0:
        da += 2 * math.pi
    return [(cx + rx * math.cos(a0 + da * t / n), cy + ry * math.sin(a0 + da * t / n)) for t in range(1, n + 1)]


def flatten(cmds):
    """The path as polylines, one per subpath: for the box of a shape and the length of one."""
    lines, cur, x, y, start = [], [], 0.0, 0.0, (0.0, 0.0)
    for c in cmds:
        k = c[0]
        if k == "M":
            if cur:
                lines.append(cur)
            x, y = c[1], c[2]
            start, cur = (x, y), [(x, y)]
        elif k == "L":
            x, y = c[1], c[2]
            cur.append((x, y))
        elif k == "A":
            cur.extend(_arc_points(x, y, c[1], c[2], c[4], c[5], c[6], c[7]))
            x, y = c[6], c[7]
        elif k == "Q":
            for t in range(1, 25):
                u = t / 24
                cur.append(((1 - u) ** 2 * x + 2 * u * (1 - u) * c[1] + u * u * c[3],
                            (1 - u) ** 2 * y + 2 * u * (1 - u) * c[2] + u * u * c[4]))
            x, y = c[3], c[4]
        else:
            cur.append(start)
            x, y = start
    if cur:
        lines.append(cur)
    return lines


def box(cmds):
    pts = [p for line in flatten(cmds) for p in line]
    xs, ys = [p[0] for p in pts], [p[1] for p in pts]
    return min(xs), min(ys), max(xs), max(ys)


def linear_ramp(cmds):
    """The two points of the ramp SVG draws with `x1=0 y1=0 x2=1 y2=1` on a shape's box.

    In the box's own units the ramp runs along its diagonal, so on a box that is not square
    its lines of equal colour are not perpendicular to the diagonal: they follow u + v, with u
    and v the two fractions of the box. In user units that is a ramp along (1/w, 1/h) from the
    upper-left corner, as long as it takes u + v to reach 2.
    """
    x0, y0, x1, y1 = box(cmds)
    w, h = x1 - x0, y1 - y0
    reach = 2 / (1 / (w * w) + 1 / (h * h))
    return x0, y0, x0 + reach / w, y0 + reach / h


def num(v: float) -> str:
    text = f"{v:.3f}".rstrip("0").rstrip(".")
    return "0" if text in ("-0", "") else text


def data(cmds) -> str:
    return " ".join(c[0] if c[0] == "Z" else c[0] + ",".join(num(v) for v in c[1:]) for c in cmds)


# ---------------------------------------------------------------- the bricks

def shape(cmds, ramp=None, halo=None, solid=None, contour=None, width=CONTOUR_WIDTH, cap=False, alpha=1.0):
    return {"cmds": cmds, "ramp": ramp, "halo": halo, "solid": solid, "contour": contour,
            "width": width, "cap": cap, "alpha": alpha}


def sun(tx=0.0, ty=0.0, s=1.0):
    cx, cy = SUN_CENTRE[0] * s + tx, SUN_CENTRE[1] * s + ty
    return [shape(circle(cx, cy, SUN_HALO * s), halo=(cx, cy, SUN_HALO * s)),
            shape(circle(cx, cy, SUN_DISC * s), ramp="sun", contour="sun")]


def cloud(tx=0.0, ty=0.0, s=1.0, storm=False):
    name = "storm" if storm else "cloud"
    return [shape(place(parse(CLOUD), tx, ty, s), ramp=name, contour=name)]


def moon(tx=0.0, ty=0.0, s=1.0):
    return [shape(place(parse(MOON), tx, ty, s), ramp="moon", contour="moon")]


def star(tx, ty, s):
    return [shape(place(parse(STAR), tx, ty, s), solid="star")]


def flakes(spots, s=1.0, alpha=1.0, tx=0.0, ty=0.0):
    cmds = [c for (x, y) in spots for c in place(parse(FLAKE), x + tx, y + ty, s)]
    return [shape(cmds, contour="snow", width=2 * s, cap=True, alpha=alpha)]


def rain(d, tx=0.0, ty=0.0, alpha=1.0):
    return [shape(place(parse(d), tx, ty), contour="rain", width=3.2, cap=True, alpha=alpha)]


def strokes(d):
    return [shape(parse(d), contour="fog", width=3.4, cap=True)]


def bolt():
    return [shape(parse(BOLT), ramp="bolt", contour="sun", width=1.8)]


def dots(cmds, every=6.7, first=0.05, r=1.7):
    """A dotted line drawn as its dots: SVG's `stroke-dasharray="0.1 6.6"` with round caps."""
    out = []
    for line in flatten(cmds):
        want, walked = first, 0.0
        for (ax, ay), (bx, by) in zip(line, line[1:]):
            seg = math.hypot(bx - ax, by - ay)
            while seg > 0 and want <= walked + seg:
                t = (want - walked) / seg
                out.extend(circle(ax + (bx - ax) * t, ay + (by - ay) * t, r))
                want += every
            walked += seg
    return [shape(out, solid="fog")]


# The placements the board repeats: the cloud that has something falling from it, the smaller
# one of the showers with its sun or moon behind, and what falls moved under that one.
def cloud_up(storm=False):
    return cloud(-1, -8, storm=storm)


def showers_sky(night):
    return (moon(-8, -11, 0.9) if night else sun(-8, -10)) + cloud(9, 4, 0.8)


UNDER_SHOWERS = (2.5, 2.0)
SNOW3 = [(22, 50), (32, 54), (42, 50)]
SNOW2 = [(26, 51), (38, 51)]
CRYSTAL = [(44, 52)]


def conditions():
    """Every drawing, by its name: the board's 28, in the board's order."""
    sx, sy = UNDER_SHOWERS
    out = {
        "clear-day": sun(),
        "mostly-clear-day": sun(-5, -6) + cloud(30, 29, 0.52),
        "partly-cloudy-day": sun(-9, -10) + cloud(12.3, 15.2, 0.82),
        "overcast": cloud(-1, -1),
        "veiled-day": sun() + strokes(VEIL),
        "fog-day": sun(9.6, 3, 0.7) + strokes(BARS),
        "drizzle": cloud_up() + rain(DRIZZLE),
        "rain": cloud_up() + rain(RAIN3),
        "rain-possible": cloud_up() + rain(RAIN2, alpha=POSSIBLE_ALPHA),
        "showers-day": showers_sky(False) + rain(RAIN3, sx, sy),
        "showers-possible-day": showers_sky(False) + rain(RAIN2, sx, sy, POSSIBLE_ALPHA),
        "snow": cloud_up() + flakes(SNOW3),
        "snow-possible": cloud_up() + flakes(SNOW2, alpha=POSSIBLE_ALPHA),
        "snow-showers-day": showers_sky(False) + flakes(SNOW3, tx=sx, ty=sy),
        "sleet": cloud_up() + rain("M23 46l-3.6 9M43 46l-3.6 9") + flakes([(32, 51)]),
        "freezing-rain": cloud_up() + rain("M21 46l-3.6 9M31 46l-3.6 9") + flakes(CRYSTAL, 1.5),
        "freezing-drizzle": cloud_up() + rain("M21 46l-1.2 3M30 46l-1.2 3M25.5 53l-1.2 3") + flakes(CRYSTAL, 1.5),
        "thunderstorm": cloud_up(storm=True) + rain("M20 46l-3.6 9M48 46l-3.6 9") + bolt(),
        "thunderstorm-dry": cloud_up(storm=True) + bolt(),
        "not-available": dots(place(parse(CLOUD), -1, -1)),
        "clear-night": moon(-0.2, -3.2, 1.1) + star(48, 23, 0.9),
        "mostly-clear-night": moon(-2, -5) + cloud(30, 29, 0.52),
        "partly-cloudy-night": moon(-4, -6, 0.9) + cloud(12.3, 15.2, 0.82),
        "veiled-night": moon(3, 0) + strokes(VEIL),
        "fog-night": moon(9, 2, 0.72) + strokes(BARS),
        "showers-night": showers_sky(True) + rain(RAIN3, sx, sy),
        "showers-possible-night": showers_sky(True) + rain(RAIN2, sx, sy, POSSIBLE_ALPHA),
        "snow-showers-night": showers_sky(True) + flakes(SNOW3, tx=sx, ty=sy),
    }
    return out


#: Which drawing of the family each one replaces: the id `ChiaroIcons` is keyed on, the line
#: drawing on a light ground, so the policy that picks a drawing for a code does not move.
REPLACES = {
    "clear-day": "mc3_clear_day", "clear-night": "mc3_clear_night",
    "mostly-clear-day": "mc3_sun_one_cloud_day", "mostly-clear-night": "mc3_sun_one_cloud_night",
    "partly-cloudy-day": "mc3_sun_half_cloud_day", "partly-cloudy-night": "mc3_sun_half_cloud_night",
    "overcast": "mc3_cloudy",
    "veiled-day": "mc3_sun_veiled_day", "veiled-night": "mc3_sun_veiled_night",
    "fog-day": "mc3_fog_day", "fog-night": "mc3_fog_night",
    "drizzle": "mc3_drizzle", "rain": "mc3_rain", "rain-possible": "mc3_rain_possible",
    "showers-day": "mc3_sun_half_cloud_rain_day", "showers-night": "mc3_sun_half_cloud_rain_night",
    "showers-possible-day": "mc3_sun_half_cloud_rain_possible_day",
    "showers-possible-night": "mc3_sun_half_cloud_rain_possible_night",
    "snow": "mc3_snow", "snow-possible": "mc3_snow_possible",
    "snow-showers-day": "mc3_sun_half_cloud_snow_day", "snow-showers-night": "mc3_sun_half_cloud_snow_night",
    "sleet": "mc3_sleet", "freezing-rain": "mc3_freezing_rain", "freezing-drizzle": "mc3_freezing_drizzle",
    "thunderstorm": "mc3_thunderstorms_rain", "thunderstorm-dry": "mc3_thunderstorms",
    "not-available": "mc3_not_available",
}


# ---------------------------------------------------------------- the files

NL = "\n"
HEADER = """<?xml version="1.0" encoding="utf-8"?>
<!-- Drawn by tools/draw_conditions.py: Chiaro's own "{name}", for a {ground} ground.
     Do not edit by hand: change the script and run it again. -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"{aapt}
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="{box}"
    android:viewportHeight="{box}">
"""


def argb(colour: str, alpha: float = 1.0) -> str:
    return "#%02X%s" % (round(alpha * 255), colour.lstrip("#").upper())


def vector(name: str, ground: str, shapes) -> str:
    inks = CONTOUR[ground]
    # The namespace of the inline ramps, only where a shape has one (the dotted cloud has none).
    aapt = NL + '    xmlns:aapt="http://schemas.android.com/aapt"' if any(s["ramp"] or s["halo"] for s in shapes) else ""
    out = [HEADER.format(name=name, ground=ground, box=BOX, aapt=aapt)]
    for sh in shapes:
        where = f'android:pathData="{data(sh["cmds"])}"'
        attrs, line = [where], []
        if sh["solid"]:
            attrs.append(f'android:fillColor="{inks[sh["solid"]]}"')
        if sh["contour"]:
            line.append(f'android:strokeColor="{inks[sh["contour"]]}"')
            line.append(f'android:strokeWidth="{num(sh["width"])}"')
            line.append('android:strokeLineJoin="round"')
            if sh["cap"]:
                line.append('android:strokeLineCap="round"')
            if sh["alpha"] < 1:
                line.append(f'android:strokeAlpha="{num(sh["alpha"])}"')
        pad = NL + " " * 8
        # A contour over a ramp is a path of its own: the platform's renderer paints the fill
        # and the stroke of one path with one paint, and the fill's shader stays on it, so a
        # solid stroke comes out in the fill's ramp and the contour is gone (seen on Android
        # 17's image, 11 Dec 2026; Compose's renderer does not do it). Two paths have no paint
        # to share.
        contour_alone = ""
        if line and sh["ramp"]:
            contour_alone = f"    <path{pad}{pad.join([where] + line)}/>{NL}"
        else:
            attrs += line
        if sh["ramp"]:
            light, full = RAMPS[sh["ramp"]]
            x0, y0, x1, y1 = linear_ramp(sh["cmds"])
            fill = (f'        <aapt:attr name="android:fillColor">{NL}'
                    f'            <gradient android:type="linear" android:startX="{num(x0)}" android:startY="{num(y0)}"'
                    f' android:endX="{num(x1)}" android:endY="{num(y1)}"'
                    f' android:startColor="{argb(light)}" android:endColor="{argb(full)}"/>{NL}'
                    f'        </aapt:attr>{NL}')
        elif sh["halo"]:
            cx, cy, r = sh["halo"]
            fill = (f'        <aapt:attr name="android:fillColor">{NL}'
                    f'            <gradient android:type="radial" android:centerX="{num(cx)}" android:centerY="{num(cy)}"'
                    f' android:gradientRadius="{num(r)}">{NL}'
                    f'                <item android:offset="0" android:color="{argb(HALO, HALO_ALPHA)}"/>{NL}'
                    f'                <item android:offset="{num(HALO_FROM)}" android:color="{argb(HALO, HALO_ALPHA)}"/>{NL}'
                    f'                <item android:offset="1" android:color="{argb(HALO, 0)}"/>{NL}'
                    f'            </gradient>{NL}'
                    f'        </aapt:attr>{NL}')
        else:
            fill = ""
        if fill:
            out.append(f"    <path{pad}{pad.join(attrs)}>{NL}{fill}    </path>{NL}")
        else:
            out.append(f"    <path{pad}{pad.join(attrs)}/>{NL}")
        out.append(contour_alone)
    out.append("</vector>" + NL)
    return "".join(out)


def res_name(name: str, ground: str) -> str:
    return ("ch_" if ground == "light" else "chn_") + name.replace("-", "_")


def table(names) -> str:
    def rows(ground):
        return NL.join(f"        R.drawable.{REPLACES[n]} to R.drawable.{res_name(n, ground)}," for n in names)

    by_name = NL.join(f'        "{n}" to R.drawable.{res_name(n, "light")},' for n in names)
    return f'''package com.callbackdev.chiaro.ui.icons

import com.callbackdev.chiaro.R

/**
 * Chiaro's own conditions: the {len(names)} drawings of the trial of 11 Dec 2026, one per ground.
 *
 * **Written by `tools/draw_conditions.py`, never edited by hand**: the head of the tool says
 * what the family is and why. The key is the id `ChiaroIcons` has always turned on, the line
 * drawing on a light ground of the drawing each one replaces, so the policy that gives a code
 * its drawing (`ChiaroIcons.conditionLineRes`) did not move.
 *
 * One variant: the reader's icon style does not choose between two of these, and none has a
 * moving twin yet.
 */
internal object ChiaroConditions {{

    /** On a light ground. */
    val lightOf: Map<Int, Int> = mapOf(
{rows("light")}
    )

    /** On a dark ground. */
    val darkOf: Map<Int, Int> = mapOf(
{rows("dark")}
    )

    /** The drawings by their name in the tool, on a light ground. */
    val byName: Map<String, Int> = mapOf(
{by_name}
    )
}}
'''


def measure():
    """The contours against the surfaces they meet. Fails under the floor."""
    lines, bad = [], []
    for ground, inks in CONTOUR.items():
        for role, colour in inks.items():
            worst = min(contrast(hex_to_rgb(colour), hex_to_rgb(g)) for g in GROUNDS[ground])
            lines.append(f"  {ground:5} {role:6} {colour}  {worst:.2f}:1")
            if worst < FLOOR:
                bad.append(f"{ground} {role} {colour}: {worst:.2f}:1")
    # What the approved lightness of a possible sign comes to on the paper: printed, not held.
    for role in ("rain", "snow"):
        ink, paper = hex_to_rgb(CONTOUR["light"][role]), hex_to_rgb(GROUNDS["light"][0])
        mixed = tuple(POSSIBLE_ALPHA * a + (1 - POSSIBLE_ALPHA) * b for a, b in zip(ink, paper))
        lines.append(f"  light possible {role} {rgb_to_hex(mixed)}  "
                     f"{contrast(mixed, paper):.2f}:1 (open point, see the head)")
    return lines, bad


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__.split(NL)[0])
    parser.add_argument("--check", action="store_true", help="write nothing; fail if the files differ")
    args = parser.parse_args()

    lines, bad = measure()
    print(NL.join(lines))
    if bad:
        print("under the floor of %.0f:1: %s" % (FLOOR, "; ".join(bad)), file=sys.stderr)
        return 1

    drawn = conditions()
    assert set(drawn) == set(REPLACES), set(drawn) ^ set(REPLACES)
    files = {TABLE: table(list(drawn))}
    for name, shapes in drawn.items():
        for ground in ("light", "dark"):
            files[RES / (res_name(name, ground) + ".xml")] = vector(name, ground, shapes)

    stale = [p for p, text in files.items()
             if not p.exists() or p.read_text(encoding="utf-8").replace("\r\n", NL) != text]
    if args.check:
        if stale:
            print("not what the tool draws: " + ", ".join(p.name for p in stale), file=sys.stderr)
            return 1
        print(f"{len(files)} files are what the tool draws")
        return 0
    for p, text in files.items():
        p.write_text(text, encoding="utf-8", newline=NL)
    print(f"wrote {len(files)} files ({len(stale)} changed)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
