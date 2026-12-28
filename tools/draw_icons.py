#!/usr/bin/env python3
"""Draws Chiaro's own weather icons: every condition, metric mark and sky mark the app shows,
each for a light and a dark ground.

    python tools/draw_icons.py            # writes the drawables and the Kotlin table
    python tools/draw_icons.py --check    # fails if what is on disk is not what it draws

THE FAMILY (committente, 11 Dec 2026). He approved it on a board of the whole set, tried the 28
conditions on a phone the same day, and asked for all the rest: the marks of the metrics, the
graded UV and pollens, the Sky's events and the moon's phases. One variant only, no line and no
filled style, and no motion yet (`PLANNING.md`, «Le icone di Chiaro»).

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
  fails under 3:1 (`ChiaroFamilyTest` measures the files again).
- **Few bricks.** Sun, moon, cloud, drop, flake, bolt, veil and star: every state and every
  mark is a composition of them and of plain strokes, so nothing lacks a drawing.
- **The sky climbs in steps** (ChiaroIcons.conditionDrawing): the cloud is 0, 52%, 82% and 100%
  of itself from clear to overcast, and what falls from a closed sky falls from one cloud.
- **Possible is one sign fewer, and lighter**: two drops or flakes at POSSIBLE_ALPHA. That is
  under 3:1 on the paper (measured below and printed). It is kept as approved; the shape says
  it too (one sign fewer). The echo under the horizon and the two outer trails of the meteor
  are lighter in the same way: a second sign beside a first one that holds the floor.
- **A mark says its level with what the tile already says** (DESIGN §1.2): the UV is the sun
  with its number, drawn in strokes because a vector has no text; a pollen is its plant with
  four points under it, as many full as the level.

The geometry is the board's, unit for unit: a 64-unit box, paths written as on the board and
placed with the same translations and scales. Android's vectors have no `objectBoundingBox`
gradients, no dashes, no text and no `<use>`, so this file resolves all four: every path is
emitted in absolute units, every ramp gets the two points that reproduce the SVG ramp on its
box (`linear_ramp`), a dashed or dotted line is its dashes or dots, and a number is its strokes
(GLYPHS). A contour over a ramp is written as a second path, for the reason given where it is
written (`vector`).

One departure from the board, the review of the sizes of the same day (`alone`, DESIGN §13.1):
a body that stands alone in its box, the sun, the moon's disc, the clear night's moon, is drawn
larger than the board has it, and everything with a cloud is as the board has it.

What the board did not have and is drawn here on its rules: the UV from 1 to 11+, the three
plants of the pollens (the ear of grass, the tree, the sprig) at four levels, the zodiacal
light and the falling stars.

It owns `res/drawable/ch_*.xml` (light ground), `chn_*.xml` (dark ground),
`ui/icons/ChiaroFamily.kt`, and the two silhouettes of the navigation bar that are the
weather's, `ic_tab_today.xml` and `ic_tab_sky.xml` (`tabs`). Nothing there is edited by hand.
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
TABLE = ROOT / "app/src/main/kotlin/com/callbackdev/chiaro/ui/icons/ChiaroFamily.kt"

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
    "drop": ("#C4E6F8", "#4BA6DB"),
    "rose": ("#FBDDD3", "#E9A093"),
}
#: The sun's halo: one amber, half opaque from the disc's edge out to nothing.
HALO = "#FFC95A"
HALO_ALPHA = 0.5
HALO_FROM = 0.55
#: A light that is not a body (the zodiacal light): the ground's ink of its role, this opaque
#: where it starts and nothing where it ends.
GLOW_ALPHA = 0.85

#: The contours and the small signs, per ground. The light ones are the deep tones that hold
#: 3:1 on the paper; the dark ones are lighter, where the fill already stands out.
CONTOUR = {
    "light": {
        "sun": "#C27A00", "cloud": "#7C8BB8", "storm": "#63729C", "moon": "#7A5FB0",
        "rain": "#2A86C0", "snow": "#5F7FD0", "fog": "#7C8BB8", "star": "#8A6FC2",
        "wind": "#54889D", "rose": "#B5584A",
    },
    "dark": {
        "sun": "#F2B544", "cloud": "#93A1CC", "storm": "#7B89B5", "moon": "#A792DD",
        "rain": "#7CC4EE", "snow": "#C3D0F7", "fog": "#AAB6DA", "star": "#D6C8F5",
        "wind": "#A9D3E2", "rose": "#E9A196",
    },
}
#: The inks that stand on a shape and not on the ground, so the ground's floor is not theirs:
#: the number on the sun's disc (the same on both grounds, as the disc is; measured against the
#: disc's two tones) and the unlit part of the moon inside its ring.
WITHIN = {
    "light": {"numeral": "#7A4A00", "shade": "#8D7BBE"},
    "dark": {"numeral": "#7A4A00", "shade": "#3B3452"},
}
#: The surfaces a set can meet: both dresses (DESIGN §2.5), as `ChiaroFamilyTest` reads them.
GROUNDS = {"light": ("#FCF9F3", "#F6FAFF"), "dark": ("#16130E", "#0D141B")}
FLOOR = 3.0
POSSIBLE_ALPHA = 0.6
#: The second signs: the echo under the horizon, and the two outer trails of the meteor.
ECHO_ALPHA = 0.6
TRAIL_ALPHA = 0.55
#: A stroke that is a sign and not a contour: the veil, the horizon, the arrows, the wind.
SIGN_WIDTH = 3.4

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
DROP = "M32 10C27 18 18 28 18 38a14 14 0 0 0 28 0C46 28 37 18 32 10Z"
THERMO = "M27 15a5 5 0 0 1 10 0V38.5a9 9 0 1 1-10 0Z"
HALF_DISC = "M17.5 44a14.5 14.5 0 0 1 29 0Z"
HORIZON = "M8 44H56"
FLOWER = [(32, 22.5), (41, 29.1), (37.6, 39.7), (26.4, 39.7), (23, 29.1)]

#: The numbers and the two letters of the UV, as strokes in a cell 10 units tall (6 wide, the
#: 1 is 4 and the plus 5): a vector has no text, and the family's small signs are strokes.
GLYPHS = {
    "0": (6, "M3 0A3 3 0 0 1 6 3V7A3 3 0 0 1 0 7V3A3 3 0 0 1 3 0Z"),
    "1": (4, "M0.4 2.6L3 0V10"),
    "2": (6, "M0.4 2.9A2.7 2.7 0 1 1 5 4.9L0.4 10H6"),
    "3": (6, "M0.5 1.9A2.6 2.6 0 1 1 3 5A2.6 2.6 0 1 1 0.5 8.3"),
    "4": (6, "M4.4 10V0L0 6.8H6"),
    "5": (6, "M5.4 0H1.3L0.8 4.5A3.1 3.1 0 1 1 0.3 8.4"),
    "6": (6, "M4.8 0.3Q0.3 3 0.3 7A2.7 2.7 0 1 0 5.7 7A2.7 2.7 0 1 0 0.3 7"),
    "7": (6, "M0.3 0H5.8L2.2 10"),
    "8": (6, "M3 0A2.5 2.5 0 1 1 3 5A2.5 2.5 0 1 1 3 0ZM3 5A2.5 2.5 0 1 1 3 10A2.5 2.5 0 1 1 3 5Z"),
    "9": (6, "M1.2 9.7Q5.7 7 5.7 3A2.7 2.7 0 1 0 0.3 3A2.7 2.7 0 1 0 5.7 3"),
    "U": (6, "M0 0V6.5A3 3 0 0 0 6 6.5V0"),
    "V": (6, "M0 0L3 9.6L6 0"),
    "+": (5, "M0 5H5M2.5 2.5V7.5"),
}


# ---------------------------------------------------------------- geometry

_TOKEN = re.compile(r"[MmLlHhVvAaQqCcZz]|-?(?:\d+\.\d*|\.\d+|\d+)")
_ARITY = {"M": 2, "L": 2, "H": 1, "V": 1, "A": 7, "Q": 4, "C": 6, "Z": 0}


def parse(d: str):
    """An SVG path as absolute commands: M, L, A, Q, C and Z only (H, V and the relative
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
        elif kind == "C":
            pts = [v + (ox if j % 2 == 0 else oy) for j, v in enumerate(args)]
            out.append(("C", *pts))
            x, y = pts[4], pts[5]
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


def turn(cmds, degrees, cx=32.0, cy=32.0):
    """SVG's `rotate(degrees cx cy)`, for paths whose arcs are of circles."""
    cos, sin = math.cos(math.radians(degrees)), math.sin(math.radians(degrees))

    def at(x, y):
        return cx + (x - cx) * cos - (y - cy) * sin, cy + (x - cx) * sin + (y - cy) * cos

    out = []
    for c in cmds:
        if c[0] == "Z":
            out.append(c)
        elif c[0] == "A":
            out.append(("A", *c[1:6], *at(c[6], c[7])))
        else:
            pts = [v for j in range(1, len(c), 2) for v in at(c[j], c[j + 1])]
            out.append((c[0], *pts))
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
        elif k == "C":
            for t in range(1, 33):
                u = t / 32
                a, b, d, e = (1 - u) ** 3, 3 * u * (1 - u) ** 2, 3 * u * u * (1 - u), u ** 3
                cur.append((a * x + b * c[1] + d * c[3] + e * c[5], a * y + b * c[2] + d * c[4] + e * c[6]))
            x, y = c[5], c[6]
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

def shape(cmds, ramp=None, halo=None, solid=None, contour=None, width=CONTOUR_WIDTH, cap=False, alpha=1.0,
          glow=None):
    return {"cmds": cmds, "ramp": ramp, "halo": halo, "solid": solid, "contour": contour,
            "width": width, "cap": cap, "alpha": alpha, "glow": glow}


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


def sign(d, role="fog", width=SIGN_WIDTH, alpha=1.0, tx=0.0, ty=0.0, s=1.0):
    """A stroke that is a sign: a line with round ends, in the ink of its role."""
    return [shape(place(parse(d), tx, ty, s), contour=role, width=width, cap=True, alpha=alpha)]


def strokes(d):
    return sign(d)


def disc(cx, cy, r, ramp, contour, width=CONTOUR_WIDTH):
    return [shape(circle(cx, cy, r), ramp=ramp, contour=contour, width=width)]


def spot(cx, cy, r, role):
    return [shape(circle(cx, cy, r), solid=role)]


def full(d, ramp, contour, tx=0.0, ty=0.0, s=1.0):
    return [shape(place(parse(d), tx, ty, s), ramp=ramp, contour=contour)]


def big_star(tx, ty, s):
    """The star as a shape of its own, where it is the subject: the moon's ramp and contour."""
    return [shape(place(parse(STAR), tx, ty, s), ramp="moon", contour="moon")]


def drop(tx=0.0, ty=0.0, s=1.0):
    return full(DROP, "drop", "rain", tx, ty, s)


def dashes(cmds, on, off):
    """A dashed line drawn as its dashes: SVG's `stroke-dasharray="on off"`."""
    out = []
    for line in flatten(cmds):
        walked, period = 0.0, on + off
        for (ax, ay), (bx, by) in zip(line, line[1:]):
            seg = math.hypot(bx - ax, by - ay)
            if seg == 0:
                continue
            for k in range(int(walked // period), int((walked + seg) // period) + 1):
                a, b = max(k * period, walked), min(k * period + on, walked + seg)
                if b > a:
                    ta, tb = (a - walked) / seg, (b - walked) / seg
                    pa = (ax + (bx - ax) * ta, ay + (by - ay) * ta)
                    pb = (ax + (bx - ax) * tb, ay + (by - ay) * tb)
                    if out and out[-1][0] == "L" and math.hypot(out[-1][1] - pa[0], out[-1][2] - pa[1]) < 1e-9:
                        out.append(("L", *pb))
                    else:
                        out += [("M", *pa), ("L", *pb)]
            walked += seg
    return out


def numeral(text, s, gap, width):
    """A number or two letters in strokes, centred on the sun's disc."""
    cells = [GLYPHS[ch] for ch in text]
    total = sum(w for w, _ in cells) * s + gap * (len(cells) - 1)
    x, y, cmds = SUN_CENTRE[0] - total / 2, SUN_CENTRE[1] - 5 * s, []
    for w, d in cells:
        cmds += place(parse(d), x, y, s)
        x += w * s + gap
    return [shape(cmds, contour="numeral", width=width, cap=True)]


def bolt(tx=0.0, ty=0.0):
    return [shape(place(parse(BOLT), tx, ty), ramp="bolt", contour="sun", width=1.8)]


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
#: **A body alone takes more of its box** (the review of the sizes, 11 Dec 2026). The board
#: draws one sun, 14.5 units of radius, alone and beside a cloud; alone it left three quarters
#: of its box empty (0.49 of it across, where a cloud is 0.75 wide and a shower 0.82 tall), and
#: on a row the reader saw a small sun among large clouds. So the sun and the moon's disc alone
#: are drawn at 18, 0.60 of the box, and the other lone bodies by a fifth more. The contour
#: keeps its width: one line weight in the whole family.
ALONE_DISC = 18.0
ALONE = ALONE_DISC / SUN_DISC
ALONE_SMALL = 1.2


def alone(shapes, s=ALONE, about=None, signs=False):
    """The shapes drawn larger about a point (their own middle, if none is given): the paths,
    the halo and, when `signs`, the strokes that are signs; never the contour."""
    if about is None:
        x0, y0, x1, y1 = box([c for sh in shapes if sh["halo"] is None for c in sh["cmds"]])
        about = ((x0 + x1) / 2, (y0 + y1) / 2)
    tx, ty = about[0] * (1 - s), about[1] * (1 - s)
    out = []
    for sh in shapes:
        new = dict(sh, cmds=place(sh["cmds"], tx, ty, s))
        if sh["halo"]:
            cx, cy, r = sh["halo"]
            new["halo"] = (cx * s + tx, cy * s + ty, r * s)
        if signs and sh["cap"]:
            new["width"] = sh["width"] * s
        out.append(new)
    return out


def cloud_up(storm=False):
    return cloud(-1, -8, storm=storm)


def showers_sky(night, storm=False):
    return (moon(-8, -11, 0.9) if night else sun(-8, -10)) + cloud(9, 4, 0.8, storm=storm)


UNDER_SHOWERS = (2.5, 2.0)
SNOW3 = [(22, 50), (32, 54), (42, 50)]
SNOW2 = [(26, 51), (38, 51)]
#: What falls freezes on the ground: the ground is a slab of ice under the drops (26 Dec 2026).
#: Until then it was a crystal beside them, and drops with a crystal read as rain and snow.
ICE_SLAB = "M14 54.8H51L48 59.6H11Z"


def ice():
    return [shape(parse(ICE_SLAB), ramp="drop", contour="snow", width=CONTOUR_WIDTH)]


def conditions():
    """Every drawing, by its name: the board's 28, in the board's order."""
    sx, sy = UNDER_SHOWERS
    out = {
        "clear-day": alone(sun()),
        "mostly-clear-day": sun(-5, -6) + cloud(30, 29, 0.52),
        "partly-cloudy-day": sun(-9, -10) + cloud(12.3, 15.2, 0.82),
        "overcast": cloud(-1, -1),
        "veiled-day": alone(sun()) + strokes(VEIL),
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
        "freezing-rain": cloud_up() + rain("M21 44.6l-2.7 6.6M32 44.6l-2.7 6.6M43 44.6l-2.7 6.6") + ice(),
        "freezing-drizzle": cloud_up() + rain("M20.8 46.2l-1.2 3M31.8 46.2l-1.2 3M42.8 46.2l-1.2 3") + ice(),
        "thunderstorm": cloud_up(storm=True) + rain("M20 46l-3.6 9M48 46l-3.6 9") + bolt(),
        "thunderstorm-dry": cloud_up(storm=True) + bolt(),
        # A storm on a day that is mostly open (26 Dec 2026, DESIGN §13.1): the showers' sky, with the
        # storm's cloud, for the week's rows alone. An hour of storm keeps the closed cloud.
        "thunderstorm-day": (showers_sky(False, storm=True) + rain("M20 46l-3.6 9M48 46l-3.6 9", sx + 1, sy)
                             + bolt(sx, sy)),
        "thunderstorm-dry-day": showers_sky(False, storm=True) + bolt(sx, sy),
        "not-available": dots(place(parse(CLOUD), -1, -1)),
        "clear-night": alone(moon(-0.2, -3.2, 1.1) + star(48, 23, 0.9), ALONE_SMALL),
        "mostly-clear-night": moon(-2, -5) + cloud(30, 29, 0.52),
        "partly-cloudy-night": moon(-4, -6, 0.9) + cloud(12.3, 15.2, 0.82),
        "veiled-night": alone(moon(3, 0), ALONE_SMALL) + strokes(VEIL),
        "fog-night": moon(9, 2, 0.72) + strokes(BARS),
        "showers-night": showers_sky(True) + rain(RAIN3, sx, sy),
        "showers-possible-night": showers_sky(True) + rain(RAIN2, sx, sy, POSSIBLE_ALPHA),
        "snow-showers-night": showers_sky(True) + flakes(SNOW3, tx=sx, ty=sy),
    }
    return out


# ---------------------------------------------------------------- the marks

def uv(text):
    """The sun alone with its number on it: both larger ([ALONE]), the number's strokes too."""
    if text == "UV":
        figures = numeral("UV", 0.9, 2.0, 2.2)
    elif len(text) == 1:
        figures = numeral(text, 1.15, 0.0, 2.5)
    elif len(text) == 2:
        figures = numeral(text, 0.95, 2.2, 2.3)
    else:
        figures = numeral(text, 0.85, 1.8, 2.1)
    return alone(sun() + figures, about=SUN_CENTRE, signs=True)


def thermometer(ink, from_y, tx=0.0):
    return (full(THERMO, "cloud", "cloud", tx) + sign(f"M32 {from_y}V46", ink, tx=tx)
            + spot(32 + tx, 46, 5, ink))


def flower(tx=0.0, ty=0.0, s=1.0):
    petals = [d for (x, y) in FLOWER for d in disc(x * s + tx, y * s + ty, 6.2 * s, "moon", "moon")]
    return petals + disc(32 * s + tx, 32 * s + ty, 5.4 * s, "sun", "sun")


def grass(tx=0.0, ty=0.0, s=1.0):
    """The ear of grass: what the pollen of the grasses comes from, on its stalk between two
    leaves."""
    return (sign("M32 30V54", "sun", tx=tx, ty=ty, s=s)
            + full("M32 52Q19 47 14 30Q28 35 32 46Z", "moon", "moon", tx, ty, s)
            + full("M32 52Q45 47 50 30Q36 35 32 46Z", "moon", "moon", tx, ty, s)
            + full("M32 8Q39 20 32 33Q25 20 32 8Z", "sun", "sun", tx, ty, s))


def tree(tx=0.0, ty=0.0, s=1.0):
    return (sign("M32 36V54M32 46L39 39", "sun", tx=tx, ty=ty, s=s)
            + disc(32 * s + tx, 23 * s + ty, 14 * s, "moon", "moon"))


def sprig(tx=0.0, ty=0.0, s=1.0):
    """The weeds: a stem with its leaves to the two sides and a bud at the top."""
    return (sign("M32 54V15", "sun", tx=tx, ty=ty, s=s)
            + full("M32 46Q20 46 16 34Q28 35 32 46Z", "moon", "moon", tx, ty, s)
            + full("M32 38Q44 38 48 26Q36 27 32 38Z", "moon", "moon", tx, ty, s)
            + full("M32 29Q23 29 20 19Q29 20 32 29Z", "moon", "moon", tx, ty, s)
            + disc(32 * s + tx, 12 * s + ty, 4 * s, "sun", "sun"))


def levelled(plant, level):
    """A plant over its four points, as many full as its level: the board's «with the level»."""
    points = []
    for i, x in enumerate((20, 28, 36, 44)):
        if i < level:
            points += spot(x, 54, 2.8, "moon")
        else:
            points += [shape(circle(x, 54, 2.2), contour="moon", width=1.6)]
    return plant(6.4, 0, 0.8) + points


def horizon_sun():
    return full(HALF_DISC, "sun", "sun") + sign(HORIZON)


def moon_phase(lit):
    """The moon's disc in shade, its lit part over it, the ring around both."""
    ring = [shape(circle(32, 32, 13), contour="moon")]
    if lit == "full":
        return disc(32, 32, 13, "moon", "moon")
    shade = spot(32, 32, 13, "shade")
    if lit is None:
        return shade + ring
    return shade + [shape(parse(lit), ramp="moon")] + ring


def snowflake():
    arm = parse("M32 32V11M27 16l5 5l5-5")
    return [shape([c for k in range(6) for c in turn(arm, 60 * k)], contour="snow", width=SIGN_WIDTH, cap=True)]


def marks():
    """The marks of the metrics, of the Sky and of the moon: the board's 37, the graded ones
    it asked to derive, the two it left to draw, and the radar's."""
    out = {
        "wind": sign("M10 25H35a5.5 5.5 0 1 0-5.5-5.5M10 35H47a5.5 5.5 0 1 1-5.5 5.5M10 45H27a5 5 0 1 1-5 5", "wind"),
        "humidity": drop(),
        "precipitation": drop(-2.5, 4.5, 0.82) + drop(27.5, 24, 0.5),
        "uv": uv("UV"),
    }
    for n in range(1, 12):
        out[f"uv-{n}"] = uv(str(n))
    out["uv-11-plus"] = uv("11+")
    out.update({
        "pressure": (disc(32, 32, 19, "cloud", "cloud")
                     + sign("M18.5 32h3.5M32 18.5v3.5M45.5 32h-3.5", "cloud", width=2)
                     + sign("M32 32L40.5 23.5", "sun") + spot(32, 32, 3.2, "sun")),
        "thermometer": thermometer("sun", 25),
        "colder": thermometer("rain", 37, tx=-7) + sign("M47 22V38M42 33l5 5l5-5", "rain"),
        "visibility": sign("M12 21H44M20 29.5H52M12 38H48M22 46.5H46"),
        "air": disc(19, 47, 6, "cloud", "cloud") + disc(30, 34, 8.5, "cloud", "cloud") + disc(45, 21, 10.5, "cloud", "cloud"),
        "pollen": alone(flower(), ALONE_SMALL),
        # Not on the board (28 Dec 2026): the radar's dial, the gauge's own disc with a ring, the beam and a rain on it.
        "radar": (disc(32, 32, 19, "cloud", "cloud") + [shape(circle(32, 32, 10), contour="cloud", width=2)]
                  + sign("M32 32L44.5 21.5", "rain") + spot(32, 32, 2.8, "rain") + spot(23.5, 38, 3.6, "rain")),
    })
    for plant, draw in (("grass", grass), ("tree", tree), ("weed", sprig)):
        for level, word in enumerate(("low", "moderate", "high", "very-high"), start=1):
            out[f"pollen-{plant}-{word}"] = levelled(draw, level)
    arc = parse("M17.5 38a14.5 14.5 0 0 0 29 0")
    out.update({
        "frost": snowflake(),
        "sunrise": horizon_sun() + sign("M32 22V10M27 15l5-5l5 5", "sun"),
        "sunset": horizon_sun() + sign("M32 10V22M27 17l5 5l5-5", "sun"),
        "horizon": horizon_sun() + sign("M20 52H44", alpha=ECHO_ALPHA),
        "blue-hour": (sign("M8 38H56") + [shape(dashes(arc, 3, 4.2), contour="sun", cap=True)]
                      + star(22, 20, 1) + star(42, 14, 0.75) + star(47, 28, 0.5)),
        "moonrise": moon(4, 5, 0.68) + sign(HORIZON) + sign("M47 36V22M42 27l5-5l5 5", "star"),
        "moonset": moon(4, 5, 0.68) + sign(HORIZON) + sign("M47 22V36M42 31l5 5l5-5", "star"),
        "full-moonrise": full(HALF_DISC, "moon", "moon") + sign(HORIZON) + sign("M32 22V10M27 15l5-5l5 5", "star"),
        "star": big_star(32, 32, 3),
        "two-stars": big_star(24, 37, 2.1) + big_star(45, 21, 1.4),
        "moon-star": moon(-5, 3) + big_star(48, 20, 1.4),
        "three-stars": big_star(25, 36, 2.2) + big_star(47, 19, 1.3) + star(48, 47, 0.8),
        "starry-night": moon(-3, 3) + star(46, 18, 0.9) + star(52, 34, 0.6) + star(12, 13, 0.55),
        "meteor": (sign("M31 35L50 16", "star") + sign("M37 43L53 27M22 29L37 14", "star", alpha=TRAIL_ALPHA)
                   + big_star(21, 45, 1.8)),
        # Not on the board: two stars falling, each with its one trail, where the meteor is one
        # star with three.
        "falling-stars": (sign("M27 37L41 23", "star") + big_star(19, 45, 1.5)
                          + sign("M46 42L56 32", "star", alpha=TRAIL_ALPHA) + big_star(40, 48, 1.0)),
        "solar-eclipse": alone(sun() + [shape(circle(38.5, 26.5, 12.5), solid="moon", contour="moon")], ALONE_SMALL,
                               about=SUN_CENTRE),
        "lunar-eclipse": disc(32, 32, ALONE_DISC, "rose", "rose") + star(53, 13, 0.6) + star(10, 49, 0.5),
        "rainbow": (sign("M9 45a23 23 0 0 1 46 0", "sun", width=4.4) + sign("M15.5 45a16.5 16.5 0 0 1 33 0", "rain", width=4.4)
                    + sign("M22 45a10 10 0 0 1 20 0", "moon", width=4.4)),
        # Not on the board: a cone of faint light standing out of the horizon, leaning as the
        # ecliptic does, under the stars of a dark sky. A light and not a body, so it has no
        # contour: it fades from the horizon up, as the sun's halo fades outwards, and the
        # horizon and the stars are the signs that hold the floor.
        "zodiacal-light": ([shape(parse("M21 46Q30 27 42 9Q44 29 47 46Z"), glow=("moon", 34, 46, 42, 9))] + sign("M8 46H56")
                           + star(53, 21, 0.65) + star(14, 24, 0.75) + star(22, 11, 0.45)),
        "moon-new": alone(moon_phase(None), ALONE_DISC / 13),
        "moon-waxing-crescent": alone(moon_phase("M32 19a13 13 0 0 1 0 26a7.5 13 0 0 0 0-26Z"), ALONE_DISC / 13),
        "moon-first-quarter": alone(moon_phase("M32 19a13 13 0 0 1 0 26Z"), ALONE_DISC / 13),
        "moon-waxing-gibbous": alone(moon_phase("M32 19a13 13 0 0 1 0 26a7.5 13 0 0 1 0-26Z"), ALONE_DISC / 13),
        "moon-full": alone(moon_phase("full"), ALONE_DISC / 13),
        "moon-waning-gibbous": alone(moon_phase("M32 19a13 13 0 0 0 0 26a7.5 13 0 0 0 0-26Z"), ALONE_DISC / 13),
        "moon-last-quarter": alone(moon_phase("M32 19a13 13 0 0 0 0 26Z"), ALONE_DISC / 13),
        "moon-waning-crescent": alone(moon_phase("M32 19a13 13 0 0 0 0 26a7.5 13 0 0 1 0-26Z"), ALONE_DISC / 13),
    })
    return out


# ---------------------------------------------------------------- the files

NL = "\n"
HEADER = """<?xml version="1.0" encoding="utf-8"?>
<!-- Drawn by tools/draw_icons.py: Chiaro's own "{name}", for a {ground} ground.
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
    inks = {**CONTOUR[ground], **WITHIN[ground]}
    # The namespace of the inline ramps, only where a shape has one (the dotted cloud has none).
    aapt = NL + '    xmlns:aapt="http://schemas.android.com/aapt"' if any(s["ramp"] or s["halo"] or s["glow"] for s in shapes) else ""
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
        elif sh["glow"]:
            role, x0, y0, x1, y1 = sh["glow"]
            fill = (f'        <aapt:attr name="android:fillColor">{NL}'
                    f'            <gradient android:type="linear" android:startX="{num(x0)}" android:startY="{num(y0)}"'
                    f' android:endX="{num(x1)}" android:endY="{num(y1)}"'
                    f' android:startColor="{argb(inks[role], GLOW_ALPHA)}" android:endColor="{argb(inks[role], 0)}"/>{NL}'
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


def table(conditions, names) -> str:
    dark = NL.join(f"        R.drawable.{res_name(n, 'light')} to R.drawable.{res_name(n, 'dark')}," for n in names)
    by_name = NL.join(f'        "{n}" to R.drawable.{res_name(n, "light")},' for n in names)
    states = NL.join("        " + ", ".join(f'"{n}"' for n in conditions[i:i + 4]) + "," for i in range(0, len(conditions), 4))
    return f'''package com.callbackdev.chiaro.ui.icons

import com.callbackdev.chiaro.R

/**
 * Chiaro's own weather icons: the {len(names)} drawings of the family, each drawn twice.
 *
 * **Written by `tools/draw_icons.py`, never edited by hand**: the head of the tool says what
 * the family is and why. A drawing is named by its `ch_*` file, the one for a light ground;
 * [darkOf] gives the `chn_*` one drawn for a dark ground.
 */
internal object ChiaroFamily {{

    /** The drawing for a dark ground, by the one for a light ground. */
    val darkOf: Map<Int, Int> = mapOf(
{dark}
    )

    /** The drawings by their name in the tool, for a light ground. */
    val byName: Map<String, Int> = mapOf(
{by_name}
    )

    /** The names of the conditions among them: what an hour or a day can be. */
    val conditions: Set<String> = setOf(
{states}
    )
}}
'''


# ---------------------------------------------------------------- the navigation bar

#: Material's own measures for a glyph of the bar: a 2 dp line in a 24 dp box, 20 dp of drawing.
TAB_STROKE = BOX * 2 / 24
TAB_LIVE = BOX * 20 / 24

TAB_HEADER = """<?xml version="1.0" encoding="utf-8"?>
<!-- Drawn by tools/draw_icons.py: the {tab} tab, {what}
     A silhouette in one colour, which the bar tints: the family's shapes at Material's weight
     (a 2 dp line, 20 dp of drawing), beside Material's own bell.
     Do not edit by hand: change the script and run it again. -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="{box}"
    android:viewportHeight="{box}">
"""


def tab_path(cmds, filled: bool) -> str:
    pad = NL + " " * 8
    attrs = [f'android:pathData="{data(cmds)}"']
    if filled:
        attrs.append('android:fillColor="#FF000000"')
    else:
        attrs += ['android:strokeColor="#FF000000"', f'android:strokeWidth="{num(TAB_STROKE)}"',
                  'android:strokeLineCap="round"', 'android:strokeLineJoin="round"']
    return f"    <path{pad}{pad.join(attrs)}/>{NL}"


def tabs():
    """The two tabs that are the weather's: Today's sun and the Sky's moon with its stars.

    **Not the pastel drawings**: the bar says which tab is open with one tint, and a drawing in
    its own colours would not change with it, would lose its sun on the open tab's amber pill,
    and would say «it is sunny» where the bar means «the forecast». So the bar keeps a
    silhouette, in the family's shapes: the Sky is the family's moon with its four-pointed
    stars, where it was another family's crescent with three five-pointed ones. The sun keeps
    its rays, which the family's sun does not have: its halo is a light, and one colour cannot
    draw a light.
    """
    ray = [("M", 32.0, 32 - 19.4), ("L", 32.0, 32 - TAB_LIVE / 2 + TAB_STROKE / 2)]
    today = circle(32, 32, 11.2) + [c for k in range(8) for c in turn(ray, 45 * k)]

    moon_at = place(parse(MOON), -0.2, -3.2, 1.1)
    stars_at = place(parse(STAR), 49, 21, 1.2) + place(parse(STAR), 54, 39, 0.55)
    mx0, my0, mx1, my1 = box(moon_at)
    sx0, sy0, sx1, sy1 = box(stars_at)
    # The moon's line is drawn at Material's weight after the scale, so its half is taken off
    # the room before fitting: k is what brings the whole to 20 dp.
    x0, y0, x1, y1 = min(mx0, sx0), min(my0, sy0), max(mx1, sx1), max(my1, sy1)
    k = (TAB_LIVE - TAB_STROKE) / max(x1 - x0, y1 - y0)
    tx, ty = 32 - k * (x0 + x1) / 2, 32 - k * (y0 + y1) / 2
    sky_moon, sky_stars = place(moon_at, tx, ty, k), place(stars_at, tx, ty, k)
    return {
        "ic_tab_today.xml": TAB_HEADER.format(tab="Today", what="a sun with its rays.", box=BOX)
        + tab_path(today, False) + "</vector>" + NL,
        "ic_tab_sky.xml": TAB_HEADER.format(tab="Sky", what="the family's moon and stars.", box=BOX)
        + tab_path(sky_moon, False) + tab_path(sky_stars, True) + "</vector>" + NL,
    }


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
    for what, role, alpha in (("possible", "rain", POSSIBLE_ALPHA), ("possible", "snow", POSSIBLE_ALPHA),
                              ("echo", "fog", ECHO_ALPHA), ("trail", "star", TRAIL_ALPHA)):
        ink, paper = hex_to_rgb(CONTOUR["light"][role]), hex_to_rgb(GROUNDS["light"][0])
        mixed = tuple(alpha * a + (1 - alpha) * b for a, b in zip(ink, paper))
        lines.append(f"  light {what} {role} {rgb_to_hex(mixed)}  "
                     f"{contrast(mixed, paper):.2f}:1 (a second sign, see the head)")
    # The number stands on the sun's disc, on both grounds: its floor is against the disc.
    numeral = hex_to_rgb(WITHIN["light"]["numeral"])
    worst = min(contrast(numeral, hex_to_rgb(tone)) for tone in RAMPS["sun"])
    lines.append(f"  numeral on the disc {WITHIN['light']['numeral']}  {worst:.2f}:1")
    if worst < FLOOR:
        bad.append(f"numeral on the disc: {worst:.2f}:1")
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

    states = conditions()
    others = marks()
    assert not set(states) & set(others), set(states) & set(others)
    drawn = {**states, **others}
    files = {TABLE: table(list(states), list(drawn))}
    for name, shapes in drawn.items():
        for ground in ("light", "dark"):
            files[RES / (res_name(name, ground) + ".xml")] = vector(name, ground, shapes)
    for file, text in tabs().items():
        files[RES / file] = text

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
