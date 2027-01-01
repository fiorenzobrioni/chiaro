# DESIGN.md — Chiaro

The design system of Chiaro, written the way `obsidian_syntax/DESIGN.md` is written
for the terminal line: values first, reasons attached, nothing decorative left to
taste at implementation time.

It is Material 3, and the emphasis matters. Material is not a fallback for having no
design: it is a system with a color algorithm, a type scale, a shape scale and a
motion physics, and most apps that "use Material" use its defaults and stop. Chiaro
commits to it — generated color, the expressive scales, real motion — and adds the
three things Material has no opinion about because no other app needs them: a sky
computed from an ephemeris (§3), a ribbon of the day's light (§4), and the palettes
for weather quantities (§9).

**The one rule this document exists to enforce:** every visual decision here is either
a Material token, a value with a measured number beside it, or a rule with a test that
holds it. Nothing is "roughly amber".

---

## 1. Principles

### 1.1 The screen must not lie

The t-series' hard rule, in a UI with no text to say it. Its four visual forms:

| Situation | The earlier app said | Chiaro shows |
|---|---|---|
| data older than the interval | `# stale` | a freshness chip with the real age, in the warning role, tappable to retry |
| the provider has no data for here | the key is absent | the card is not drawn; the details sheet names what is unavailable and why |
| a computed value | a `//` disclaimer | the word "estimated" in the label, in `onSurfaceVariant` |
| a verdict | `~ unstable  cloud 61%` | the chip's word, plus the number that decided it, on the same line |

Two corollaries that cost layout work and are not negotiable. **A section with no data is
not drawn** — never a card with an em dash in it. And **no placeholder ever renders as a
value**: a skeleton must be visibly a skeleton, which in practice means it is a shimmer
of `surfaceContainerHigh`, never a grey "0°".

**A derived state is not a lie** (25 set 2026). The rule is about values, age and absence,
not about relaying the provider: the icon and the word of an hour are the app's reading of
the forecast, derived from the physical fields and allowed to differ from `weather_code`
(the fog repair, the day's code, the state engine in `docs/STATES.md`). What stays forbidden is
changing a number the model forecast: a probability, an amount or a temperature on screen is
the model's, or an estimate that says so.

### 1.2 Every number says what to do with it

The mainstream inversion of the series' evidence rule. UV 7 is a number, "burns in about
25 minutes" is the answer. Every metric card is a pair: the value in `titleLarge` and its
consequence in `bodySmall` / `onSurfaceVariant`, from a lookup keyed on the value's band.
No card ships without its second line, and if a metric has no honest second line, that
metric belongs in the details sheet and not on the home screen.

### 1.3 Depth is optional, never mandatory

Three levels, and nothing important lives only at the third: **the sentence** (the canvas
headline), **the card** (the number and its meaning), **the sheet** (everything, including
the technical fields). A reader who never taps anything must still be correctly informed.

### 1.4 What Chiaro never does

The anti-pattern list, kept short so it is actually remembered:

- No photographic or 3D weather art. No glass droplets, no animated cartoon clouds.
- No full-screen spinner. Ever. Content first, freshness stated (§1.1).
- No number without its unit, and no unit that disagrees with the setting.
- No color as the only carrier of meaning (§10).
- No "beginner mode" toggle. One app, understandable by default.
- No rainbow ramp for a quantity (§9.1), and no dual-axis chart anywhere.
- No jargon. Not translated jargon — absent jargon.

---

## 2. Color

### 2.1 The scheme is generated, not painted

Chiaro's color comes from Material's tonal palettes, and there are two sources for them:

1. **The generated schemes** (default, and two of them since §2.5): built from the source
   colors of §2.2 and §2.5 by the same tonal algorithm. This is the app looking like
   itself, which is what it does out of the box since 7 set 2026 — §13's second open item,
   resolved.
2. **Dynamic color** (a switch in settings): the palettes are derived from the reader's
   wallpaper by the platform. Chiaro consumes `dynamicLightColorScheme` /
   `dynamicDarkColorScheme` and never hardcodes a role over them. It reaches the Material
   roles only: the semantic tokens of §2.3 and the canvas of §3 never followed the
   wallpaper, and still do not.

Consequence for implementation: **no composable ever names a hex.** It names a role
(`MaterialTheme.colorScheme.primaryContainer`) or a semantic token (§2.3). A hex in a
screen file is a bug, and the sweep test in §12 fails the build over it.

### 2.2 The Chiaro source colors

Three hues, and each one is a time of day the product is actually about:

| Source | Hex | What it is |
|---|---|---|
| Primary | `#F1A000` | the golden hour |
| Secondary | `#007DB6` | daylight sky |
| Tertiary | `#70569C` | the blue hour |
| Neutral | `#8C857A` | warm, so the surfaces read as paper and not as aluminium |
| Neutral variant | `#8A8578` | outlines and dividers |
| Error | `#BA1A1A` | Material's, unchanged — a convention worth borrowing |

Roles resolve as tones off those palettes, exactly per Material (primary = P40 light /
P80 dark, primaryContainer = P90 / P30, and so on). The two that get named here because
everything else is measured against them:

| Role | Light | Dark |
|---|---|---|
| `surface` | `#FCF9F3` | `#16130E` |
| `primary` | `#835500` | `#FFB957` |

The two surfaces sit 17.6:1 apart, which is the headroom every token in §2.3 is
measured inside. Both, and the other 34 roles, are **generated**: `tools/gen_scheme.py`
takes each source color's hue and chroma in CIELAB LCh, sets L\* to the tone Material
names for the role, and clamps the chroma until the result fits in sRGB. Material's own
tone IS L\*, so the tone is exact and only the chroma is an approximation of HCT — a fine
trade for a scheme nobody sees unless they turn dynamic color off, and the reason
`PaletteContrastTest` asserts the outcome instead of trusting the method. The neutral
palettes are pinned to chroma 3 and 7 respectively: that is the difference between a
surface that reads as warm paper and one that reads as beige.

Amber as the primary is a deliberate risk. It is the least-used hue in a category that is
overwhelmingly blue, it is the color of the thing this app knows about that others do not,
and Material's tone system keeps it legible where a hand-picked amber would not be: the
primary role at tone 40 is a deep bronze, not a highlighter.

The palette was retuned once (3 Sep 2026, the color pass): every hue source, sky
anchor and quantity ramp had its chroma raised in OKLCh — ×1.22 to ×1.65 depending
on how washed the original was, raised once more after the first on-device look — at
**held WCAG luminance**, which is why every ratio
printed in this document survived the retune with at most a 0.04 drift. The neutrals
did not move: the warm paper is the identity, the chroma was the complaint. (The
amber primary at tone 40 barely moved either — it was already at the sRGB gamut
edge, which is its own kind of measurement.)

### 2.3 Semantic tokens Material does not have

Material has no slot for "the sky at nautical twilight" or "70% chance of rain". These
live in a `ChiaroColors` object behind a `CompositionLocal`, they are theme-aware, and
their dark values are **selected for dark**, never flipped.

**Verdicts** (§8.7). Green / amber / red is the classic color-vision trap, so the numbers
are stated rather than assumed: measured with the palette validator, `unstable`↔`fail`
separate by ΔE 0.7 under deuteranopia at ink weight. That is not fixable by re-picking
hues, which is exactly why **a verdict is never a colored dot: it is a glyph and a word**,
and the color is the third carrier, not the first.

| Verdict | ink (light) | container (light) | ink (dark) | container (dark) |
|---|---|---|---|---|
| pass | `#005D2D` 7.7:1 | `#D1EDD9` | `#54DC88` 10.6:1 | `#003F23` |
| unstable | `#7A5200` 6.6:1 | `#FDE5AE` | `#FFBC27` 11.0:1 | `#3F2F00` |
| fail | `#950700` 8.7:1 | `#FFDCD7` | `#FFB4AB` 10.9:1 | `#560705` |
| unknown | `#4F5359` 7.4:1 | `#E7E7E4` | `#A8ADB6` 8.2:1 | `#2B2B2E` |

Ratios are against the surface of §2.2; ink-on-container is 5.6:1 or better in both
schemes. `unknown` is deliberately the one hueless entry: not knowing is not a state with
a color, and a gray chip reads as "no answer" without anyone having to be taught it.

**Warning levels** (§8.13, Fase 11). The three grades of an official warning get a pair
each, and deliberately not the verdicts under other names: `unstable` says "this data is
old", a yellow warning is an authority grading tomorrow, and the two must be free to move
apart. One rule for all three, so the only thing that changes between them is the hue —
the ink at **8.5:1** on the surface in light and **11.0:1** in dark, the container at the
sRGB gamut edge for that hue at a held luminance:

| Level | ink (light) | container (light) | ink (dark) | container (dark) |
|---|---|---|---|---|
| yellow | `#5C4700` 8.5:1 | `#FCC800` | `#F4C100` 11.0:1 | `#534000` |
| orange | `#763900` 8.5:1 | `#FFC299` | `#FFB889` 11.0:1 | `#6B3300` |
| red | `#990003` 8.5:1 | `#FFBFB5` | `#FFB5AA` 11.0:1 | `#8B0003` |

Ink on container is 5.7:1 in light and 5.9:1 in dark. The containers sit **lower than the
verdicts'** — luminance .62 against their .78 — for a measured reason: up at .78, sRGB
holds .099, .046 and .038 of chroma for these three hues, so orange and red come out the
same pale pink; at .62 the three ceilings are .175, .088 and .075, and the yellow is a
yellow. The light red ink lands two units off `fail`'s `#950700`, which is what a shared
hue at a shared contrast does, and the pair is still its own token because the statements
are not the same one.

The separation between them, simulated for a deuteranope (Viénot, Brettel and Mollon 1999)
and measured in ΔE\*ab, with what a full-colour reader gets in brackets. A just-noticeable
difference on that scale is 2.3:

| Carrier | yellow ↔ orange | orange ↔ red | yellow ↔ red |
|---|---|---|---|
| light ink | 1.6 (21.2) | 2.7 (31.3) | 4.4 (52.6) |
| light container | 53.3 (56.4) | 15.4 (15.8) | 68.6 (72.2) |
| dark ink | 45.4 (50.5) | 18.5 (18.4) | 63.8 (68.9) |
| dark container | 1.7 (20.0) | 2.8 (29.1) | 4.5 (49.1) |

In each scheme **one of the two carriers keeps about nine tenths of its distance and the
other keeps under a tenth**: the ink collapses on paper, the container collapses in the
dark, and orange↔red is the weak pair either way. So a level is **a word and a glyph
before it is a colour**, exactly as a verdict is (§8.7) — the banner of §8.13 never says
"orange" in orange alone, and `PaletteContrastTest` asserts the collapse rather than
hoping for it. (The `unstable`↔`fail` figure above comes from the earlier app's own validator on
its own scale; it is not comparable with this table, and the two are kept apart on
purpose.)

**Rain** — a quantity, so a single hue, light to dark, monotonic in luminance (verified,
§12):

```
light  #DFEFFC  #AFD9F6  #76BCEC  #2E97DE  #006FAC     Y .84 .65 .46 .28 .14
dark   #0E2E44  #004B6F  #006C98  #0092C8  #55BCEC     Y .02 .06 .13 .25 .44
```

That is the ramp of the **marks** — the sparkline, the swatch — and it
cannot carry text: on paper its light end is 1.12:1 and its middle 1.96:1. So a printed
probability has a **second ramp of the same quantity, selected as ink** (6 set 2026, after
a device report: the week's 0% was the heaviest figure in a column of pale blues, because
it alone fell back to `onSurfaceVariant` at 8.9:1 while 15% was printing at 1.3:1). Same
hue family, same five steps, every one of them measured against the surface of §2.2:

```
light  #5F7281  #426780  #1D5C81  #00507E  #004470     4.7 5.7 6.9 8.2 9.7 : 1
dark   #768996  #759BB3  #71ADD0  #6FBFEB  #76D1FF     5.1 6.3 7.6 9.1 10.9 : 1
```

Two rules come with it. **Zero is the quiet end of this ramp, not another color**: a
probability of nothing is still a probability, and the figure with the least to say must
not be the loudest one in the column. **Since the review of 12 ott 2026 Today prints a chance only from
20%**, the state engine's own floor for a wet hour (`PROBABLE_PCT`): a strip of six «0%» and a
week of five was the loudest repetition on the page, and a figure under the floor has nothing
to plan by. The cell and the row keep their width (empty, never a dash), the ramp still colors
what is printed, the spoken description still says every figure, zero included, and the rain
chart is drawn only when the strip reaches the same 20%. And **the fill ramp never paints a figure** — where
a number is printed it is `rainInkAt`, where a mark is drawn it is `rainAt`.

**Temperature** — a diverging quantity, because it has a meaningful middle. Two hues and a
neutral midpoint, never a rainbow; the midpoint is anchored at **15 °C / 59 °F**, a fixed
comfortable reference, and **never at the min/max of what happens to be on screen** (a
scale that re-anchors itself makes a mild week look like a heatwave):

```
light  #006FAC  #4CA5D8  #9CC9E7  #DCD7CC  #FABD72  #E67E00  #B85100
dark   #63B8EA  #1791D2  #0070AB  #4A4740  #985E00  #C87400  #F29300
```

Luminance peaks at the midpoint in light and troughs at it in dark, so in both schemes the
middle recedes and the extremes come forward.

**The details grid's tracks** (design review, 23 set 2026, §8.6) — four quantities that
until then shared one `primary` bar, each now in a hue of its own. The three sequential
ones are **one hue, light to dark, monotonic in luminance**, and marks only: like the rain
fill ramp they never carry a figure. UV is warm — deliberately **not** the WHO's
green-yellow-orange-red-violet chart, which is a rainbow (§9.1) and whose bands collapse
under deuteranopia exactly as the verdicts' do; the band is the word under the number. The
air index is violet, pollen the green of what makes it. Pressure is **diverging** around
1013 hPa, shaped like the temperature ramp: the neutral middle is the lightest step in
light and the darkest in dark. Humidity is water and draws on the rain fill ramp above.

| Ramp | light | dark |
|---|---|---|
| `uvRamp` (UV index) | `#FDE8B0 #FAC66A #F29A2E #D9661A #A8400F` | `#4A2A08 #7A4210 #B8621A #E8872A #FFB55C` |
| `airRamp` (air index) | `#ECE4F5 #CFB9E8 #A98AD3 #7E5AB5 #55338C` | `#2A1B40 #432B66 #654292 #8E68C0 #BC9BEA` |
| `pollenRamp` (pollen) | `#EEF3C8 #D2E08A #A9C24A #7C9A22 #556F12` | `#26300A #3E4E12 #607A1E #8BAA36 #B8D65E` |
| `pressureRamp` (pressure) | `#5B7FA8 #A6BBD3 #DCD7CC #E6C78A #C99A3A` | `#7FA6D6 #4D6F96 #4A4740 #8C6A2E #D6A24A` |

**Freshness**: the `unstable` pair above, reused deliberately — "this data is old" and
"the sky is iffy" are the same class of statement and should not learn two colors. English
overloads the word, so: an official *warning* is an authority grading a day and wears the
three level pairs above, never this one.

**The land under the radar** (29 dic 2026, the committente; `MapColors`, `ui/theme/`): the one set of colours that is **the same in both dresses and under any wallpaper**, one for light and
one for dark. A map is learned once, and a sea that took the hue of a photograph would not be one. All of it is quiet, because the rain on it is the saturated thing: the plain a grey green, the
hills and the peaks towards ivory, the water a greyed blue (`#BCCFDB`, at night `#0F1A24`) that no band of the rain comes near. Measured on the five grounds (plain, hill, peak, shore, open water): the
rain's rim at 3.4:1 at the least, two bands side by side 1.4 with the land that comes through them, a town's name and the kilometres at 4.7, a sea's name on its water at 4.9, the coast on the plain 2.5. The water parts from the plain by tone alone 1.35:1 by day and 1.25 by night:
the edge and the shape say the rest, and a stronger sea would take the rain's place (`PaletteContrastTest`).

### 2.5 The second dress

Chiaro ships **two** generated palettes and the reader picks one in Settings. `PAPER` is
everything above and the default; `VIVID` is the same app at the brightest colors a
screen holds — asked for by the committente (7 set 2026), who wanted the saturated blue
of the launcher's other weather widget rather than warm paper.

It is a **choice of dress, not of accessibility**: every floor §10 sets is the same for
both, and every ratio §2.3 prints is the same number in both. That is not luck, it is
the rule the vivid tokens were derived by (`tools/gen_vivid.py`):

> keep the hue, hold the WCAG luminance, and take the chroma to the sRGB gamut edge — or
> to **×1.8** paper's chroma, whichever comes first.

Contrast is a function of luminance alone, so holding the luminance carries every
measured ratio across unchanged. The ×1.8 ceiling is what keeps a rule from becoming a
caricature: a token that is deliberately near-neutral — the diverging ramp's midpoint,
`unknown`, a night sky — would otherwise be dragged to the edge of the gamut and stop
being neutral, which is the one thing those tokens are for.

The Material roles are not derived that way; they are **generated by the same
`tools/gen_scheme.py` from their own sources**, because a tonal scheme is not a set of
tokens to nudge:

| Source | Hex | What it is |
|---|---|---|
| Primary | `#2C7BF2` | daylight sky, promoted |
| Secondary | `#FFB000` | the golden hour |
| Tertiary | `#7B57F0` | the blue hour |
| Neutral | `#7C8794` | cool, so the surfaces read as daylight and not as paper |
| Neutral variant | `#79859B` | outlines and dividers |
| Error | `#E01B24` | Material's, raised |

| Role | Light | Dark |
|---|---|---|
| `surface` | `#F6FAFF` | `#0D141B` |
| `primary` | `#015BBE` | `#B8C4FF` |

Those two surfaces sit 17.7:1 apart, the same headroom §2.2 measures its tokens inside.
The three hues are still the three times of day of §2.2 — this palette **promotes the
daylight sky to primary** rather than inventing a fourth. Amber stays, one role down: at
tone 40 an amber is a bronze whatever else changes around it, and a reader who asks for
brilliance is not asking for bronze. The neutrals are the other half of the difference:
chroma 6 and 14 instead of 3 and 7, which is what turns a warm white into a cool one.

The verdicts, measured against the surfaces above:

| Verdict | ink (light) | container (light) | ink (dark) | container (dark) |
|---|---|---|---|---|
| pass | `#005D2D` 7.7:1 | `#BFF2CE` | `#00E079` 10.5:1 | `#003F23` |
| unstable | `#7A5200` 6.6:1 | `#FFE5A8` | `#FFBC27` 11.0:1 | `#3F2F00` |
| fail | `#950700` 8.7:1 | `#FFDCD7` | `#FFB4AB` 10.9:1 | `#590001` |
| unknown | `#4C535E` 7.4:1 | `#E7E7E2` | `#A4ADBD` 8.2:1 | `#2B2B30` |

The three warning levels, measured against the same surfaces:

| Level | ink (light) | container (light) | ink (dark) | container (dark) |
|---|---|---|---|---|
| yellow | `#5C4700` 8.5:1 | `#FCC800` | `#F4C100` 11.0:1 | `#534000` |
| orange | `#763900` 8.5:1 | `#FFC299` | `#FFB889` 11.0:1 | `#6B3300` |
| red | `#990003` 8.5:1 | `#FFBFB5` | `#FFB5AA` 11.0:1 | `#8B0003` |

All six come through the generator unchanged, for the reason the next paragraph gives
about the inks: §2.3 picked every one of them AT the gamut edge for its hue, so there is
nothing left for a ×1.8 to take.

**Three of those inks are the paper values, unchanged, and that is the honest result
rather than an omission.** After the 3 set color pass the light inks already sat ON the
gamut edge at the luminance 4.5:1 allows them; sRGB has nothing left to give down there,
and no ceiling, boost or hand-picking invents it. Where the vivid palette is visibly
vivid is everywhere luminance was never the constraint: the fills, the ramps, the sky and
— on dark grounds — the icons (§13.1).

Rain, the marks:

```
light  #DCEFFF  #A4DAFF  #57BEFF  #0097E8  #006FAC     Y .84 .65 .46 .28 .14
dark   #002E4A  #004B6F  #006C98  #0092C8  #00BEFD     Y .02 .06 .13 .25 .44
```

Rain, the ink for a printed figure — its light end is 1.12:1 and its middle 1.96:1 on
this surface too, so the same two ramps for the same reason:

```
light  #50738F  #136997  #005C88  #00507E  #004470     4.8 5.7 6.9 8.2 9.7 : 1
dark   #688BA2  #539ECA  #22B1F1  #42C1FF  #76D1FF     5.1 6.3 7.6 9.1 10.9 : 1
```

Temperature, diverging, the midpoint still a neutral and still anchored at 15 °C:

```
light  #006FAC  #00A6EB  #7BCCFF  #E0D7C3  #FFBB66  #E67E00  #B85100
dark   #2FBAFF  #0091D5  #0070AB  #4C473A  #985E00  #C87400  #F29300
```

The details grid's tracks, through the same rule (`tools/gen_vivid.py` carries them since 23
set 2026):

| Ramp | light | dark |
|---|---|---|
| `uvRamp` (UV index) | `#FFE8AA #FFC559 #F89700 #DE6300 #AC3D00` | `#4D2900 #7E4000 #BD5F00 #EF8300 #FFB55C` |
| `airRamp` (air index) | `#F0E2FF #D7B3FF #B87AFF #9138EF #6300BA` | `#320D58 #4F0E8C #771CC4 #A14CF7 #C394FF` |
| `pollenRamp` (pollen) | `#EEF5A6 #CFE408 #A6C400 #7A9B00 #546F00` | `#253100 #3D4F00 #5E7B00 #88AB00 #B3D900` |
| `pressureRamp` (pressure) | `#387FCA #96BCE7 #E0D7C3 #FBC23E #D09800` | `#5CA6FE #2A6FB6 #4C473A #946800 #E29E00` |

### 2.6 The card colours a widget can wear

A home-screen widget's card is furniture on somebody's wallpaper, and since 19 set 2026 the
reader can choose what colour that piece of furniture is (committente: «possibilità di
mettere uno sfondo colorato: blu, blu chiaro, verde…»), beside the four choices that were
already there — the computed sky, light, dark, follow the system. It applies to all five
widgets, because a colour is a property of the card and not of what is printed on it.

This is the one table in the app that is **colour offered as colour**, and it is deliberate
rather than a hole in §2.1: the generated scheme answers "what does this role mean", and
this answers "what colour is this object", which is a different question and the reader's to
answer. Hence hexes, in `ui/theme/WidgetCardPalette.kt`, and a name in front of every swatch
on the configuration screen (§10: a fill that carries meaning has a word beside it).

**No new inks ship with them.** Ink and ground are a pair (§2.3), so seven colours without
their inks would be half a decision — and the Sky card measured what the other half costs
on 4 set, when a bare verdict colour on a card whose ground the app does not control came
back unreadable from a device. Instead every colour is picked dark enough to carry the pair
the app already has: **the white pair the sky card wrote with over its scrimmed sky** (in one
white since 5 dic 2026, §2.8), full strength for the ink, 75% for the quiet one, 85% for the
freshness one.

| Card | ground | white ink | quiet 75% | freshness 85% |
|---|---|---|---|---|
| blue | `#0F3B6B` | 11.3:1 | 7.1:1 | 8.6:1 |
| light blue | `#0F5580` | 8.0:1 | 5.2:1 | 6.3:1 |
| green | `#17572E` | 8.6:1 | 5.6:1 | 6.7:1 |
| sea green | `#0F5B5B` | 7.9:1 | 5.2:1 | 6.2:1 |
| violet | `#4A2C63` | 11.5:1 | 7.2:1 | 8.8:1 |
| terracotta | `#7A3320` | 9.0:1 | 5.8:1 | 7.0:1 |
| ochre | `#5C4A0E` | 8.6:1 | 5.7:1 | 6.8:1 |

The quiet ink is the floor that matters: it carries an 11 sp hour label, which needs 4.5:1,
and the worst of the seven gives 5.2. `PaletteContrastTest` asserts all twenty-one numbers and
`PaletteDocTest` asserts that this table is the code's.

Seven, and no two closer than **13 ΔE**, so picking one over another is picking a colour and
not a word — the blue is deeper than its first draft for exactly that reason: next to the
light blue it measured 9.4, and two names were doing the work a colour should do.

**The ochre joined on 15 nov 2026** (committente: a seventh colour that stands apart from the
six, in their style, and no other shade of violet). It is the hue the six left out, a dark
gold, 30 ΔE from its nearest (the terracotta), and it carries the white pair like the rest.
Seven is where the list stops. The dark grounds that still carry white ink have no hue left
that is not a near twin of one already here (a wine sits 19 ΔE from the terracotta, an olive
20 from the green, a slate is the dark card again); a series of bright colours would need a
dark ink measured on every mark the cards draw, and the light card already is that ground; and
a strip that scrolls sideways hides the colours it does not show. The strip starts under the
radio buttons, so seven 48 dp targets fit one row from a 384 dp phone; on a 360 dp phone they
wrap as four over three (`swatchesPerRow`).

A coloured card thins with the reader's opacity exactly as the sky does, and below
`InkTrustFloorPct` it hands the ink question to the wallpaper for the same reason the sky
does: choosing a colour is choosing a **ground**, not naming an ink, and at 20% solidity
that ground is mostly not there. Light and dark keep deciding at any solidity, because
those two ARE the reader naming an ink (`widgetInk`).

### 2.7 The finish over a card

Since 1 dic 2026 (committente, for the whole family: «meno piatto e più vivace, mantenendo un
design premium e pulito») a plain card, light, dark, the phone's or one of the seven colours,
can be **finished**, per widget: **flat**, as every card was and a new card still is, or one of
three lights drawn from the card's own colour. The sky takes two of them since 5 dic 2026, Glow
and Glass, drawn from its own colours, and no aurora (§2.8).

- **Glow** («Luce»): a light in the upper-left corner, fuller in colour (OKLCH chroma ×1.55),
  over a ground that deepens toward the lower right (−0.13 OKLCH lightness): the light of the
  icon's ground (§3.8), made a source.
- **Glass** («Vetro»): light from above (+0.09 at the top, −0.12 at the foot, −0.10 on a white
  card, in one curve with no stop between) and a one-dp
  thread of light along the top edge, following the launcher's corner; on a light card the
  thread is dark and at the foot, where a light one would not show, and the foot takes the
  scheme's hue (left to the surface's own grey it read as a shadow under the card).
- **Aurora**: two hues washed in from opposite corners, turned by 45 and 50 degrees at chroma
  ×1.45. From red to green a turn either way could land on yellow-olive, which goes muddy
  when dark, and two turns away from it would leave the colour behind. So one corner turns
  (away from olive, a green's as far as a sea blue, 52 degrees; a terracotta's toward amber,
  where a red has room before it) and the other is the card's own colour as a light, fuller
  and as light as the inks allow: a green card stays green. **An aurora deepens nothing**:
  depth is Glow's shape. With the second corner made deeper (the first version) the aurora on
  green, ochre and terracotta was Glow with a tint: 0.05 from it, card for card, and on a
  green card the faintest of the three finishes (0.033 from the flat card); it now stands
  0.10 from Glow and 0.04 to 0.05 from the flat card, the level of blue's (review of 1 dic
  2026, measured on the cards as a launcher receives them).

**Computed, never a table** (`ui/theme/WidgetFinish.kt`): a shade moves in OKLCH and comes back
into sRGB by chroma, so one rule serves the seven colours, both dresses' surfaces and the
wallpaper's colours; the light and dark surfaces, which have almost no hue, take the scheme's
primary hue for their tints, never grey (a white card deepening to grey reads as a shadow).
**The §2.6 pair still holds everywhere**: every colour a finish paints keeps the ink, the quiet
ink and the freshness ink at **4.6:1** or more (4.5 with room for the 8-bit rounding of a
painted gradient). They are the inks of the ground at full solidity, whatever the card's
opacity: **a finish is one picture, which the opacity only thins** (computed for the inks of a
see-through card, which bind nothing, it changed colours as the opacity crossed 50%, under
the reader's finger and unlike its tile in the settings), and a card at no opacity has none.
An ink the flat card itself carries under the bar is owed what the flat card gives it (no
dress has such a card; a wallpaper's scheme may). White on the seven colours has 1 to 6 points of OKLCH lightness to give
before the quiet ink drops under it, so a finish is seen by other means: the dark side, which
costs a light ink nothing, and colour. And it must be seen: every finish moves the card's colour
by **0.06 or more in OKLab**, three times what an eye tells apart side by side (the first Glow
and Aurora, at 0.03 to 0.05, could not be told from a flat card on the phone).
`WidgetFinishTest` asserts both, on every colour and both dresses' surfaces. That 0.06 is the
reach of the palette, a colour that may stand at full strength in one corner only: what the
whole card shows is measured on the painted bitmap (`GroundPainterTest`), where every finish
stands **0.03 from the flat card on average**, pixel by pixel, and as far from each of the
others, and Glow and Aurora 0.06 apart on a colour. The ink rule (`widgetInk`) does not
change: a finish never decides an ink.

**Painted, as the sky is** (`widget/GroundPainter.kt`): a `RemoteViews` takes no gradient built
at run time. The ground is painted at the card's own pixels, computed in floats and rounded once,
each pixel up or down by chance as often as its value asks (a grain). Until 22 dic 2026 it was a
quarter of the pixels with the platform's ordered dither, whose pattern, enlarged by the launcher,
came out as rows; and Glass had a stop at a third of the way, paler than the ones around it, which
drew a greyish stripe (committente: «si vedono delle bande»). A four-by-two card weighs about
1.8 MB where it weighed 110 KB. Glance sends every size of a card in one update, and Android
crashes the app whose update weighs more than a screen and a half, so the grounds of an update
share 3 MB: the upright size first at its own pixels, the others at a half or a third
(`groundScale`); the thread, one pixel sharp, at full size in a strip as tall
as the corner. A card carries the strip's two ends and a sliver of its run, stretched between
them, three bitmaps in a row: the whole strip weighed more than the ground under it (about
275 KB against 110 KB on a four-by-two card, at 2.6 density and a 28 dp corner), and a sixth
of it draws the same thread to within a level of alpha. Where a card reads right to left (the
phone's language, or the app's) a row would set each end in the other's corner, turned the
wrong way: there it carries the whole strip, which reads the same from both sides
(`cardReadsRightToLeft`). The settings show the four as tiles side by side after the
background, each the card's own ground so finished, the name under it: four in a row from a
360 dp phone at the default text size (a tile keeps 64 dp, times the text size), two over two
beyond. A 44 by 30 dp swatch was too small to tell a gradient from a flat colour.

### 2.8 The sky a card wears

**Since 5 dic 2026** (committente, from the home screen at 80% beside the family's cards: «i colori
sono un po' spenti, sia ora che durante la giornata… più vivaci, sempre in sintonia con gli altri
widget della famiglia»; and «il disegno è un po' piatto: abilitare la Finitura anche qui per quanto
è possibile») the «Il cielo di adesso» card wears the canvas' sky **brought down in its own hues**,
not under a grey veil (`widgetSky`, `widgetSkyGround` in `ui/theme/WidgetFinish.kt`), and since
the same afternoon («Sì, prova il bianco pieno su tutto il cielo») it writes in **one ink**, white,
as the hero does (§3.6).

**What it was.** The canvas' three stops under §3.6's scrim, `#101216` at 0.55, over every pixel
and at every hour. Grey laid on a colour takes its colour: the golden horizon of the committente's
morning came out `#716650`, a khaki at 0.03 of OKLCH chroma, beside a terracotta, a green and a
violet at 0.08 to 0.10; a night came out a greyer night. And it did not even hold the floor: the
veil was measured for full white (§3.6), and the card's quiet ink, white at 75%, stood at **3.76 to
4.0:1** on the lower half of a clear day sky.

**The rule.** Every stop comes down in OKLCH lightness, keeping its hue and its chroma (as much of
it as sRGB holds there), until white reads on it at **4.8:1** (`SkyInkContrast`): the 4.6 a word is
owed (§2.6) and a little more, because at 4.6 the brightest ground (Y 0.178) left the weather icon's
sun at 2.9:1, and at 4.8 (Y 0.169) that sun kept its 3:1 (the sun of the family before 11 Dec 2026; the app's own stands at 2.6:1 there, declared in §13.1). The three come down together, toward the depth the veil took them to, the scrim's own lightness (0.18), by the one
share the stop with least room needs: so the sky keeps its shape, a zenith deeper than its
horizon. Pressed toward black instead, a clear day's zenith came out deeper than under the veil and
a twentieth less colourful, which the depth of the scrim does not do. A stop at or under that
depth, and a sky every ink already reads on, a night's, are worn as they are: the veil only drew a
darker panel there, as it did on the hero until §3.6's change of 9 nov 2026. A warm stop turns
toward red as it deepens, by up to 12° once it has lost half its lightness: a yellow darkened in
place is an olive (Glow's deep corner, §2.7, turns for the same reason).

**One ink.** The place, the quiet lines and the freshness, all in white: the lines step down in
size and weight, not in brightness, as on the hero since its one-ink rule (§3.6). The morning's
first version kept the white pair (the quiet ink at 75%, the freshness at 85%) and held the sky for
the quiet ink, which cost the day 0.08 of lightness (the horizon at 0.47); one white gives it back.

Measured on the code, every stop of both tables, the sun from −90° to 90° under a clear, a 40%, an
overcast and a wet sky (`WidgetSkyGroundTest` holds each line):

| Moment (vivid) | horizon under the veil | the white pair's (morning) | horizon now | colour (C) | white on it |
|---|---|---|---|---|---|
| clear noon | `#586F7F` | `#33607B` | `#4A7793` | 0.037 → 0.066 | 5.26 → 4.83 |
| 9°, the committente's morning | `#6F6755` | `#725732` | `#886D47` | 0.029 → 0.064 | 5.60 → 4.86 |
| golden hour, 2° | `#7C6441` | `#844E00` | `#A0640C` | 0.059 → 0.118 | 5.59 → 4.86 |
| blue hour, −4° | `#5A4B63` | `#714F7C` | `#886693` | 0.043 → 0.079 | 8.01 → 4.81 |
| night, −40° | `#10193F` | `#0F2171` | `#0F2171`, the sky | 0.073 → 0.139 | 17.0 → 14.2 |

- **White reads on every colour** the card paints at 4.8:1 or more, plain or finished, at every
  moment. Under the veil the quiet ink stood at 3.76 to 4.0:1 on the lower half of a day sky.
- **Every stop with a hue keeps more colour than the veil left it**: 1.17 times at the least (a
  clear zenith at 12°), **1.73 times on average**.
- **Lighter, too**: by day the horizon is a little lighter than under the veil (OKLCH 0.53 → 0.55)
  with nearly twice its colour, and from the blue hour on it is lighter still; the night is the
  night.
- **The price, said plainly**: the brightest ground is Y 0.169, over the veiled sky's 0.149, so more
  of the icon family's colours fall under 3:1 there (§13.1, a declared exception). The sun of the
  family before 11 Dec 2026 did not, by construction; the app's own sun is at 2.6:1 there, and
  `ChiaroFamilyTest` holds it to that.
- An overcast stays grey: it has no hue to give back, and the table says what it says.

**The window's rows** (the same afternoon, from «hai verificato anche i colori del widget La
finestra?»). The window's picture is the hero's own sky, the same shader on the same table: nothing
there was dulled. The rows the tall window lists under it stood on the horizon under black at 45%: a
khaki under a golden horizon (`#8C6E41` where the rule gives `#A0640C`), a duller blue at noon where
white stood at 4.46:1 and the rows' quiet ink at 3.3:1, a night darker than the night. They now stand
on the horizon by this rule (`WindowPainter.rowsGround`), and the window writes in the card's one
white too (`WindowScrimTest`).

**The window's finish** (the same afternoon, from «Sì, fai il Vetro solo con il filo»). The window
takes two: **flat**, and **Glass reduced to its thread**, the white hairline the cards' Glass draws
along their top edge (`skyGlassEdge`, the sky card's own: white at 0.26, at 0.14 on an overcast's
grey), painted over the picture with the card's corner and nothing under it repainted
(`WindowFinishes`, `onWindow`, `WindowPainterTest`). The rest of the finishes would repaint a
picture whose every light stands where it really is: Glow's light in a corner is a light the sky
does not have (at night a patch that drowns the stars and their names there, by day a second glow
beside the sun), and Glass's light from above and its deeper foot are already the window's two
bands for its words, which a lighter top would fight. Measured on the recorded Milan: the thread
stands at **1.9:1** against a night sky and at **1.2:1** against a pale day sky, a sheen, as glass
catches the light; it is the family's thread and is not made louder for the window. The tiles in
the settings show the hour's sky with and without it (`windowGround`); a notification's picture of
the sky takes no finish.

**The finish on the sky.** Two of §2.7's three, drawn from the sky's own colours, every colour kept
for the inks as a card's finish keeps it:

- **Glow** («Luce»): the zenith's colour as a light in the upper-left corner, fuller (×1.55) and
  lighter (+0.12), and the horizon's deepened (−0.13, a warm one turned 12° toward red) in the
  lower-right. A card's Glow deepens across the whole card with a gradient of its own, which on a
  sky would paint over the sky, so the depth stays in its corner.
- **Glass** («Vetro»): the pane's light from above (+0.09 at the top) and its foot (−0.10), in one
  curve through the sky's own middle (`smoothThrough`), and the thread along the top edge, the fainter one only on
  an overcast's grey, as on the dark surface.
- **No aurora.** Its two corners are hues turned 45 and 50 degrees away from the ground's: on a
  sky, a violet or a green the sky does not have, which on a card that says «the sky now» reads as
  weather, and an aurora is a thing a sky can really show. An aurora kept from another ground is
  worn as the plain sky, and its tile is not offered (`SkyFinishes`, `onSky`).

On the painted card each of the three stands **0.03 or more from the other two** on average,
pixel by pixel, at dawn, morning, noon, overcast, rain, golden and blue hour, moonlit and dark night,
both tables, the bar every finish clears (`GroundPainterTest`). The plain sky is a ground like
the finished ones, painted by the same painter at the card's own size, and the settings show the three as tiles of the sky of this moment.

### 2.4 Rules for using color

- Roles, never hexes (§2.1). A role means the same thing in both dresses (§2.5); a
  composable never asks which one is on.
- Text wears text roles (`onSurface`, `onSurfaceVariant`) — **never a data color**. A
  colored mark may sit beside a label; the label itself stays ink.
- Any fill that carries meaning has a text or glyph companion (§10).
- On the canvas, text is white over the scrim contract of §3.6 and nowhere else.

---

## 3. The sky canvas

### 3.1 What it is

The hero of the Today screen is a gradient computed from the sky above the active city:
the sun's altitude from `AstronomyEngine`, the current hour's cloud cover and
precipitation probability, and at night the moon's illumination and altitude. It is not a
mood; it is the same data the screen below it is about, which is why it cannot contradict
that screen — one engine, one sunrise, and a test that says so.

### 3.2 The bands

Solar altitude picks the band; within a band the app interpolates on altitude so the
transition is continuous and a reader watching at sunset sees it move.

The rows are **anchors**, not buckets: a solar altitude between two of them renders as the
blend of the two, which is what makes a sunset move instead of snapping through seven
states. `SkyPaletteTest` holds that (no half-degree step may change the sky by more than
0.15, and the midpoint between two anchors must be neither of them).

| Band | Altitude | top | mid | bottom |
|---|---|---|---|---|
| Day | ≥ 12° | `#0090DA` | `#55B7F0` | `#BADFF6` |
| Low sun | 8° | `#3483CA` | `#80B7DE` | `#E8CEA3` |
| Golden hour | 4° | `#4B7FBB` | `#F49C04` | `#FFD083` |
| Horizon | 0° | `#4573AF` | `#E58800` | `#FFC268` |
| Civil / blue hour | −6° | `#203D73` | `#425DA4` | `#8D7CB7` |
| Nautical | −12° | `#172449` | `#27396A` | `#425187` |
| Astronomical | −18° | `#101934` | `#152143` | `#202D53` |
| Night | ≤ −90° | `#0D1323` | `#111A2D` | `#182237` |

The golden hour has **two** anchors, and that is a fix rather than a flourish: with one
anchor at the horizon, 3° above it rendered as the midpoint between a cool low sun and the
amber — a washed-out tan, and not what anybody means by the golden hour. Rendering the
palette and looking at it is what found that. No test would have.

The bands are the same in the light and dark schemes. The sky is not a surface: it does
not follow the reader's theme, because at 23:00 it is dark outside whatever the phone is
set to. This is the single deliberate exception to §2.1, and its scrim contract (§3.6) is
what makes it safe.

### 3.3 Cloud and rain

Cloud cover **desaturates each stop toward its own brightness** by `0.7 × cloudPct` and
then dims it by `0.15 × cloudPct`, so a fully overcast day keeps 30% of its color and
stays recognizably morning or evening. Before either, **the zenith stop comes toward the mid
stop by `0.6 × cloudPct`** (step 3 of the sky review, 19 ott 2026): a clear zenith is the
darkest part of the sky and the horizon the brightest, 2.7:1 by day, but a cloud deck is lit
from above and shows its base, so under it the zenith is no darker than the rest. Darkening
the clear zenith further, as the two rules alone did, put the top stop at 0.09 of luminance
under a wet overcast, under the shade of any cloud the scene draws (§3.9), and a gap in the
deck up there was a dark hole. `SkyPaletteTest` holds that an overcast is flatter than a clear
sky and that a wet overcast's zenith stays above a nimbostratus' shade.

The first draft of this section mixed every stop toward one fixed grey, and implementing
it found the hole: a fixed grey is brighter than a night sky, so an overcast midnight came
out brighter than a clear dusk. Clouds take the color out of a sky, not a fixed amount of
light into it. `SkyPaletteTest` now asserts both halves of that.

Precipitation probability above 50% multiplies value by `1 − 0.25 × (p − 50)/50`. Both are
applied after the band interpolation and before the moon lift, in that order, and the moon
lift is itself **scaled by `(1 − cloud)`**: clouds hide the moon, and without that factor
an overcast full-moon night rendered brighter than a clear one.

**The cloud in those rules is the light it takes** (23 nov 2026), `CloudLayers.lightTaken`, the
number the hour's word is read on, not the sky it covers. A 90% veil of cirrus and a 90% deck of
stratus were one grey, dimmed and flattened alike, while the word over them said «Velato» and
«Coperto» and the clouds drawn on them were a veil and a deck; in the week's ribbon, which has no
clouds of its own, the two days were the same band. So the zenith's flattening, the dimming, the
desaturation and the moon's hiding read `lightPct`, and the cover the light leaves, the veil,
**only whitens**: half a deck's desaturation (`VeilWhitening`, 0.5, chosen on the hero's pictures
beside 0, a 90% veil as blue as a clear sky, and 1, as grey as before and only brighter). An hour
something falls from keeps the whole cover, the canvas' own rule for its clouds (`cloudOpacity`):
what falls comes from a thick cloud whichever layer the model files it under, so under rain and
snow the sky, and the contrast of what falls on it (§3.9, `FallLightFloor`), are what they were,
pixel for pixel on the comparison pictures, by day and by night. The hero, its bar, the widgets,
the window, the Sky page's night (the window's stage, and the gradient it draws before the stage
is measured), Today's ribbons and the notification's ribbon pass the light; the explorer, whose
sky reads the cover alone, keeps it. `SkyPaletteTest` holds the order: a veil
brighter and more coloured than a deck of the same cover, less coloured than a clear sky.

### 3.4 The moon

At night only (altitude < −6°), and only while the moon is above the horizon, each stop is
lifted toward `#273458` by `illumination × clamp(moonAltitude/40°, 0, 1) × (1 − cloud)`. A full moon high in a clear sky makes a
visibly lighter canvas, which is both true and the reason the sky section says the dark
window is spoiled.

The lift target went up with the rest of the sky on the color pass (`#2A3550` → `#273458`),
and this line said the old value until the Fase 9 audit read the document against the
code. That is the drift `PaletteDocTest` now exists to prevent: a number in this file is
only worth printing if something fails when it stops being true.

### 3.5 Motion and cost

The canvas is **one AGSL shader** since the second review of Today (15 ott 2026): the
gradient of §3.2–3.4, drawn by the shader from the palette's three stops, and the scene
of §3.9 over it. **It composes in linear light** (review of the sky, 19 ott 2026): the stops
and the clouds' colours reach the shader as linear RGB, every mix happens there, and the
pixel is encoded back to sRGB at the end by the exact transfer curve, with half a level of
dither fixed per pixel. Mixed as sRGB values, as it was, the middle of a cloud's edge came out
darker than the light makes it (0.537 against 0.558 in luminance at half mix over the day
band's mid stop), the grey rim of clouds composed in gamma space; and without dither the night
band, seventeen levels of red over the whole height, drew in steps up to 110 px wide on an
OLED. The three stops themselves are still §3.2's: only what lies between them is lighter by
the difference between the two mixes, and the brightest stop, the one §3.6 is measured
against, is where it was. It replaced one gradient brush and the rule that went with it — «one shader,
one animation, 2 ms a frame, no particles, no parallax» — because a gradient alone was the
canvas' weakest state on the screen people see most: a grey-blue rectangle at noon under
cloud. The budget is now written in what a frame may do, and in when there is a frame at all:

- **per pixel, at most about twenty-eight value-noise samples** in the worst sky (a
  domain-warped cumulus with its light and its self-shadow, a cirrus veil, a fall; twenty
  until step 3 of the sky review, 19 ott 2026, which spends five more on the shadow, and
  twenty-five until the review of 9 nov 2026); a clear day spends almost none, because every
  layer is skipped when its amount is zero. **What 9 nov 2026 added, by layer**: the deck's
  border, two samples (15 for a deck in all: warp 4, field 4, border 2, lit edge 3, shadow 2);
  the rain's gusts, two (8 for a fall); the sun's shafts, eight, only under a broken deck on a
  dry hour; the fog, three, only in fog. So the two worst skies are a deck, a veil and a fall
  (15 + 5 + 8) and a broken deck with a veil and the shafts (15 + 5 + 8), 28 each. The
  clouds' evolution, the low sun's side of the sky, the lightning, the moon's seas, the
  meteor and the fourth plane of snow are arithmetic and hashes and cost no sample;
- **frames only while the sky may move**, 15 a second for a sky that drifts and 30 for one
  in which something falls or flashes (a storm's flash lasts a tenth of a second) — the rates
  their own speeds need (a cloud drifts a few dp a second) — and one frame asked for per
  step, never one per vsync. **One exception, three quarters of a second long** (9 nov 2026):
  while the canvas glides from one sky to the next (`SkyTransition`, §3.9) it is drawn at
  every frame of the glide, as any animation is, and at its own rate again when it rests.
  **And another, two seconds in forty-five** (17 nov 2026): while a meteor is in flight the
  canvas asks for 60 frames a second (`MeteorFps`), because a head at 110 dp/s jumps 7 dp a
  frame at fifteen;
- **and only for a sky that has something to move** (10 nov 2026, `SkyScene.moves`). The
  shader reads its clock in eight places, each behind an amount: the deck, the veil, the
  stars' twinkle, the meteor, the flash, the fog, the rain, the snow. A sky with none of
  them (a clear day, a clear dusk with only the planets out) is the same picture at every
  instant, and it was drawn fifteen times a second all the same. It is now one frame until
  it changes; `SkyShaderPixelTest` draws such a sky at two instants and gets the same pixels;
- **a glide only for a change that shows** (10 nov 2026, `skyDistance`, `GlideFrom`). The page
  hands the canvas a new sky every minute, the sun a quarter of a degree on, and each one
  started a glide: a second of shader at every frame of the screen, sixty times an hour, for
  a move nobody sees. A new sky nearer than a twentieth to the one on screen (of a colour's
  channel, of an amount, of the canvas for a body's place) is simply shown; from there up it
  is weather, or an hour dragged, and the canvas glides as before;
- **still, as one frame**, whenever any of these holds: the reader's «Animated sky» is off
  (Settings → Appearance; a switch of its own since 10 nov 2026, §7.1), the system asks for
  less motion, battery saver is on, the page or a strip on it is being scrolled or swiped
  (§7.1), or the canvas is not on screen (the item is disposed, the activity stopped);
- **the target**: under **3 ms of GPU a frame on a mid-range phone** (a Pixel 6a class
  device), so 15 frames a second cost under 5% of its GPU time. That figure has to be read
  on a device (`adb shell dumpsys gfxinfo`, the GPU profile): a cloud container has no GPU to
  measure it on. The review of 9 nov 2026 raised the worst sky by three samples and opened the
  check again, with the shafts named as the first thing to take out if the figure did not
  hold. **That second reading was not taken.** On 16 nov 2026 the committente looked at the
  sky on his own phone (the ribbon dragged, fog, a storm by day and by night), found it
  smooth and closed the check by eye, the shafts kept (PLANNING, «Le prove sul telefono del
  16 nov 2026»). Smooth says no frame is dropped, not what a frame costs: the target stands,
  as the number to read the day a phone is on a cable or somebody reports a warm one.

**minSdk stays 33**: `RuntimeShader` arrived in Android 13, which is already the floor. A
canvas that is not hardware-accelerated (a software snapshot) cannot draw a `RuntimeShader`
at all, and there the layer draws the palette's gradient alone, which is what the sky was
before.

### 3.6 The scrim contract

Text over the canvas is `#FFFFFF`, **secondary lines included** (`SkyPalette.Ink`), over a scrim
of `rgba(16,18,22,0.55)` fading to transparent, covering **both text bands** — the
bottom one under the temperature and the headline sentence, and, since the canvas owns
the top edge of the screen (Fase 3), a symmetric top one under the place switcher and
the status bar icons. One color, one alpha, both bands. The rule that makes this safe
is testable and tested: **for the brightest possible canvas (Day band, 0% cloud, its
brightest stop `#BADFF6`), white on the scrimmed band is 5.27:1** — above the 4.5:1
floor, and the alpha was chosen for that reason: 0.50 gives 4.53:1 and leaves no
headroom for a future band, 0.45 gives 3.95:1 and fails. If a band is ever added that
breaks it, `ScrimContractTest` fails rather than the reader squinting.

**One ink, and a secondary line is smaller, never thinner** (review of Today, 15 ott 2026).
This section used to allow secondary text at 70% white, and the feels-like, the estimate's
note and (at 85%) the ribbon's clock times wore it; but the 5.27:1 above was only ever
measured for full white. Over the same brightest scrimmed stop, white at 70% is **3.5:1**
and at 85% **4.3:1**, both under the floor, and higher up the canvas, where the scrim thins,
lower still. So every line on the canvas is `SkyPalette.Ink` at full strength and a
secondary line is set apart by its size (`bodyLarge`, `bodyMedium`, `labelSmall` under a
22sp word and an 88sp figure). The one translucent white left is the pager's other dots
(`SkyPalette.InkQuiet`), a mark and not text. **The names over the sky's picture** (the moon and
its phase, the planets, the stars, «Behind the clouds», on the Sky page's stage and on the window
widget) joined the one ink on 5 dic 2026 (committente, asked whether to: «tu cosa consigli
onestamente?»). They were white at 85% with the halo, and the moon's name stands on the brightest
ground a name has, the moon's glow on a lit cloud: measured on the recorded Milan, Y 0.198, where
85% reads **3.57:1** before its halo and full white **4.23:1**; seen side by side, the full white
name is crisper and still does not outshine the disc it names. The radiant's ring beside a shower's
name keeps 85%: a point of the sky marked, a mark like the pager's dots (`WindowPainterTest` holds
the name's full white; at 85% it fails). `ScrimContractTest` pins both halves: the thinner
whites fail, and no line under `ui/today/` names a white of its own.

**A halo under every line, and the scrim as it is** (step 7 of the sky review, 19 ott 2026,
decided on a measurement the committente delegated). The numbers above hold where the scrim
is full, which is the bottom of the canvas: the ribbon's clock times. Every line above them
sits on the scrim's ramp, and a mock-up of the hero over the brightest sky, with the contrast
read on the pixels just outside the glyphs (Roboto, the lines where Today lays them), found
the 88sp figure at **2.30:1** on a clear noon, the word at 2.85, the lines at 3.27, the times
at 5.28. A lighter scrim with a blurred halo on the text showed more sky and raised the figure
to 3.1, but took the times down to 3.0 to 4.1 and the lines with them: under a 1.5dp stroke a
blur keeps a third of its strength, so the halo helps the big figure and little else. So the
scrim does not move, and every text on the canvas wears a **halo** besides: the scrim's own
colour at 0.8, blurred by 3dp, dropped 1dp (`SkyPalette.InkHaloAlpha`, `InkHaloBlur`,
`InkHaloDrop`, `skyInkShadow`), on the hero's figure, word, lines and clock times, on the
place row while it stands on the sky (fading with its ink), and on the Settings preview. It
brings the figure over the 3:1 a large text needs and sets the white glyphs apart from the
white cloud tops the deck draws since §3.9's self-shadow. Function, like the scrim, not
decoration; it adds to the contract and replaces none of it, which is why the numbers above
and `ScrimContractTest` are untouched. The one alternative that would free the lower half of
the sky, the clock times off the canvas and onto the paper, is a layout decision for the
committente, not taken here.

**The scrim since 9 nov 2026: the sky's colour, as strong as the sky needs** (review of Today,
committente; `SkyPalette.scrimFor`, `scrimNeed`, `ScrimContractTest`). Two changes to the
brush, none to the contract or to the bands' shape: what is measured above is still what must
hold, and each change is measured against it.

- **Its colour is the sky's own zenith, as dark as the scrim.** The gradient's top stop, its
  hue kept, scaled in linear light to the luminance of the neutral scrim and never above it
  (the stored colour steps down until it is not, because at this depth one level of 8 bits is
  a twentieth of the luminance). Over a clear noon the veil under the text is `#001323`, a
  deep blue, where the neutral one was a grey laid on a blue sky; over an overcast it is the
  grey it was, and at night the night. Equal luminance is not equal contrast (a per-channel
  composite of another hue is another pixel), so it is measured: white over the tinted scrim
  clears the floor on every stop of every band of both tables, under 0, 50 and 100% of cloud,
  dry and wet, with and without a moon, and on the brightest sky it stands over 5.2 to 1,
  where the neutral scrim's own figure is; at an alpha of 0.45 it still fails. The halo keeps
  the neutral scrim's colour.
- **Under a warm sky the foot is warm** (24 Dec 2026, committente; `SkyPalette.footScrimFor`). At
  the golden hour the zenith's blue lay over amber, its complement, and the canvas' foot was olive
  mud at the one hour the sky is there to be looked at. The bottom band now goes from the zenith's
  veil to **Ember**, `#2C0808`, as far as the middle stop's red stands over its blue: all of it at
  4° and 0° of sun, a part under a sunset's clouds, none by day, at dusk and at night, where nothing
  changed. The top band keeps the zenith's. Measured as the rest: white over the full band clears
  **5.27:1** at the worst, over every table, altitude, cover and moon (`ScrimContractTest`); a
  brighter ember (`#460E0A`) looked the same and gave 4.90. On the band's ramp the lines lose 2 to
  3% of their contrast against the blue veil.
- **Its shape is the one it had: two bands across the whole width.** A third change was made
  the same day and taken back the same day (committente, from the README's screenshot: «la
  parte dove c'è il testo è più scura»). The hero told the canvas where its text stood, and
  the scrim was full inside the box of the figure and its lines and from the sentence down,
  fading round the box, so that the sky beside the figure was bare. It freed the sky and it
  read as a stain: a dark patch behind the text on a bright sky, with a side one could point
  at, where a band across the width reads as the canvas darkening toward its foot. So the
  bottom band is the band of before, from 45% of the height to full where the text ends, the
  figure on its ramp with the halo, as measured above; only its colour and its strength are
  new. Whoever shapes the scrim to the text again has this to start from: it was built
  (`SkyGuard`, in the history of 9 nov 2026) and it was the shape, not the feather, that
  was wrong.
- **It is as strong as the sky needs it.** The veil was the same over every sky, a night
  included that white already stands on at 12 to 1, where it only drew a darker panel into
  the dark. Its strength is now the alpha above times `scrimNeed`: the need is read on the
  brightest thing this sky draws under the text (its three stops, a third more where the low
  sun lights the horizon, the clouds' lit colour when a deck or a fall wears it, six tenths
  of it for a veil alone, the fog's colour in fog), none under a luminance of 0.06, where
  white clears 7 to 1 bare, all of it from 0.18, climbing between; a thunderstorm keeps all
  of it at any hour, since a flash may light the deck up to the cap. By day nothing changed;
  at night the sky under the text is the sky. Held twice: on the arithmetic, for every table,
  altitude, cover and moon, white over the scrim *at the strength that sky is given* over the
  brightest thing it draws clears the floor; and on the pixels the shader drew, for a moonlit
  deck, a moonless clear night with its Milky Way, a night of rain, a dusk, a noon and two
  moonlit veils (`SkyShaderPixelTest`).

Those three numbers are **SRC_OVER in sRGB values** — `scrim × α + sky × (1 − α)`, which
is what the brush does — held at the 8 bits per channel the framebuffer holds. They were
re-measured in the Fase 9 pass and two of them moved: the section had quoted 5.29 / 4.58
/ 3.95, three numbers from three arithmetics, one of which (4.58) no arithmetic reaches.
`ScrimContractTest` had a fourth, `Color.lerp`, which blends in Oklab — a perceptual mix,
not a composite. One model now, in both tests and in this line. The conclusion never
moved, and the correction sharpens it: 0.50 clears the floor by 0.03, which is not
headroom, it is luck.

**One declared exception: the window widget's caption by day** (committente, 22 ott 2026).
Its words stand on the last 70 dp of the picture under a veil that goes from nothing to its
strength at the card's edge, and by day white there measures **2.2–3.1:1** at the place's
line and the sentence's (the recorded Milan: clear, partly cloudy, overcast; 9:1 and more at
night). Two veils that reached 4.5 were made and looked at: the hero's ink on a long ramp, and
the sky's own colour at the strength the words need; both darkened the lower half of the card
on a clear day and marked the line between the pure sky and the band, and the picture is what
the card is for. So the band keeps the darkness it had and only its hue is the sky's
(§3.9). The widget's caption is a Glance text, which cannot carry §3.6's halo; whoever raises
this floor again has these three measurements to start from, in `PLANNING` («La finestra: la
fascia della didascalia nel colore del cielo», archive 07 when it is archived).

### 3.7 The vivid bands

The reader's palette (§2.5) picks the band table too, because the canvas is the loudest
thing on the screen and a vivid app with a muted sky would be a mixed message. Same nine
anchors, same altitudes, same mixing rules — derived from §3.2 by §2.5's one rule **and
one clause the semantic tokens do not get**, so their luminances are §3.2's luminances:

> and never below **0.65** of the chroma sRGB holds at that band's own luminance.

| Band | Altitude | top | mid | bottom |
|---|---|---|---|---|
| Day | ≥ 12° | `#0090DA` | `#2BB8FF` | `#AFE0FF` |
| Low sun | 8° | `#0082DC` | `#4BBAFF` | `#FACA78` |
| Golden hour | 4° | `#007DE5` | `#F49C00` | `#FFD083` |
| Horizon | 0° | `#006FDC` | `#E58800` | `#FFC268` |
| Civil / blue hour | −6° | `#003698` | `#2C52DB` | `#9571DE` |
| Nautical | −12° | `#0D1D65` | `#172F95` | `#3445C0` |
| Astronomical | −18° | `#09144B` | `#0C1B5E` | `#142479` |
| Night | ≤ −90° | `#050E3C` | `#051645` | `#041B5F` |

That clause was added on 8 set 2026, and the reason is an accident in the shape of the
first rule rather than a change of mind about it. ×1.8 is a **multiple of paper's
chroma**, which is exactly right for a token: it is what keeps a deliberately
near-neutral one near-neutral. A sky is not a token. Paper draws the night with the
least chroma of any band, so the multiplier was handing the least to the bands where the
gamut has the most left over — measured as a fraction of what sRGB holds at each band's
luminance, the vivid day sky ran at **1.00** of it and vivid midnight at **0.44**. The
dress was at its loudest on the one sky that is already bright, and at its quietest on
the sky the reader opens the app under all evening. The floor is a fraction of the gamut
rather than a multiple of paper precisely so that it can only ever raise a band the
multiplier left flat.

It moves three rows and no others: day, low sun, both golden anchors, the horizon and
the blue hour were already above 0.65 and come out of the generator byte for byte as
before. So the scrim measurement below did not move, and neither did the brown dusk two
paragraphs down. 0.65 was picked the way 1.8 was, by rendering the sheet and looking at
it (`tools/palette_sheet.py`); at 0.75 midnight starts reading as a royal blue rather
than as a night.

Every claim §3 makes about the canvas is a claim about brightness — darker after sunset,
an overcast midnight is not a dusk, a clear full moon out-shines a cloudy one — so held
luminance carries all of them across. The scrim contract is the one that does **not**
come free: §3.6 composites per channel, and a per-channel composite of a more saturated
color is a different pixel. Measured rather than assumed: white over the scrimmed vivid
brightest stop `#AFE0FF` is **5.26:1**, against paper's 5.27:1, and the same alpha is the
smallest that clears the floor (0.50 gives 4.56:1, 0.45 gives 3.99:1). `ScrimContractTest`
sweeps both tables at every half-degree.

And then the sheet was rendered and looked at, which is the step no test does. It shows
one thing the numbers do not: between 0° and −6° the vivid canvas runs **browner** than
paper's, because the blend is perceptual and Oklab's midpoint between a saturated amber
and a saturated violet is a saturated brown. It was left. It reads as a real dusk, it
lasts six degrees of solar altitude, and if it ever stops reading that way the fix is the
one §3.2 already used for the golden hour — another anchor, not a duller table.

---

### 3.8 The app icon

**The blue hour** (9 Nov 2026, chosen by the committente from three drawn candidates, when the
family's four marks were redrawn as one series; PLANNING, «L'icona nuova: l'ora blu»). A sky
on the whole badge, the sun half under the horizon in its light, the first star at the
upper right, and under the horizon the night's dark ground: the day and the night of the
canvas in one picture, three shapes and a ground. It replaced **the day in a ring** (23 set
2026), the sweep of the vivid sky around a dial with the sun on its path, when the family left
the ring with a small emblem for a symbol that fills the badge.

- **The sun's light is the weather icons'** (11 Dec 2026, committente, when the icons became the
  app's own, §13.1; PLANNING, «Il sole dell'icona dell'app nella luce della famiglia»). Until
  then the sun had three rays, and it was the last sun with rays in the app beside the Today
  tab's. Where the mark has its colours (the launcher's badge) the sun now has a **halo** and no
  rays, as the sun of every drawing: an amber that fades outwards, around a larger disc. Where
  the mark is **one ink** (the themed icon, the status-bar icon) the sun **keeps its three
  rays**, because one ink cannot draw a light: the rule the Today tab's silhouette already
  follows (§13.1). Both were drawn before choosing: in one ink a half disc on a bar without rays
  reads as a dish under its cover, and a halo drawn as a ring reads as a rainbow. The halo's
  amber is not the icons' (`#FFC95A` at 0.5): that one is a light on the app's papers, and over
  the badge's blue, its complement, it mixes to a grey (`#A0A8A0` over the sun); a paler amber,
  stronger (`#FFE08A` at 0.8), stays a light there (`#D9CE9C` at the same point), chosen from
  four drawn side by side. It is the one shape of the mark that is not lit from the upper left,
  being the light, and it is still the one amber accent the series allows.

- **Drawn by a script**: `tools/draw_launcher_icon.py` writes the three layers
  (`ic_launcher_background`, `ic_launcher_foreground`, `ic_launcher_monochrome`) and the
  status-bar icon; re-running it is the drawing, the XML is never edited by hand.
- **The family's rules**, the same in the five apps (Saldo joined the series the same day, with
  its wallet and card on a laguna teal): the badge's ground is the app's colour,
  lit from the upper left (here the sky, `#62AEFF` to `#1B5CC8`); the symbol is white with one
  amber accent (here the sun, `#FFD36A` to `#FDB528`); every shape carries a ramp from its light
  tone at the upper left to a darker one at the lower right, the same angle for every shape and
  every app, and no shadow (the launchers and the store add theirs).
- **The keyline**: the whole symbol stays within 28 units of the centre (measured 27.7), a
  circle of 56 dp on the 72 that show: a round mask leaves 8 dp of air all round, the other
  masks more, and none of them reaches it (Android's safe circle is 66 dp). Only the ground
  touches the edge, and it lives in the background layer, so a launcher's parallax moves the
  sun over it and never off it.
- **Geometry** (108-unit grid): the horizon at 65; in colour the sun's radius 14.5 and its
  halo's 24, the weather icons' proportion (14.5 to 23.5 there), full to 0.6 of the radius and
  nothing at its edge, cut at the ground's top so the band of sky under the sun is lit with the
  rest; in one ink the sun's radius 12.5 and its rays at −135°, −90° and −45° from 16.6 to 21.4
  at a width of 3.6, round ended; the star a four-pointed one of reach 5.6 at (68.5, 36); 2.6
  of sky between the sun and the ground. The halo's corner is 27.6 from the centre, inside the
  keyline, and it is nothing there.
- **Themed icon**: a drawable of its own (`ic_launcher_monochrome`), the mark in one ink with
  the sun's rays in place of its halo, the ground turned into a bar the width of the keyline,
  because the system reads only alpha and a ground that runs to the edge would fill the badge.
- **Status-bar icon** (`ic_stat_chiaro`): the same picture in one ink on the 24-unit grid, the
  sun with its rays, the horizon a bar, a little heavier, inside the 2 units of air of Android's
  system icons. It was the
  sun with a cloud in front of it (18 ott 2026), because the sun alone is the system's own
  brightness icon; the horizon and the star keep it apart from that one as the cloud did.
- **Why not the others**: «day and night» (the sun behind a cloud on a sky running to night,
  with stars) said the weather more, but four shapes were one too many at 32 px; «a clear
  night» (the moon behind a cloud) said only the night. The sun's curve over a horizon, among the
  candidates of 23 set 2026, read as a letter A below 48px: that one was a curve on a line; this
  one is a filled half-sun on a ground, in its halo (with its rays in one ink), and holds at
  32 px, drawn at that size in both forms on 11 Dec 2026.

### 3.9 The scene

What the shader draws over the gradient (second review of Today, 15 ott 2026,
`SkyScene`, `skyScene`, `SkySceneTest`). Every element is the forecast for the hour we are in
or the ephemeris, and none is chosen for looks — the canvas stays a computed sky (§3.1), now
with the parts of it a gradient could not say.

- **The layers** (16 ott 2026, `cloudDecks`): the provider's total is the random overlap of
  its three layers (measured on the four recorded forecasts, 672 hours: within 1% on average,
  10 at worst), so the scene splits it the same way. The low and middle layers are the
  **deck**, drawn as cumulus; the high one is the **veil**, drawn as cirrus behind it. Neither
  is ever more than the total, the number the hero's word comes from; with no layers, or
  layers that explain nothing of a cloudy total, the whole cover is the deck.
- **Cumulus**, in the **deck**: four octaves of value noise, each turned by 37°
  so the grid never lines up (unturned, it drew V-shapes), warped once by a two-octave field
  so the clouds billow (by 0.6 of a cell, not more: at 0.9 the warp folded the plane over
  itself here and there and every fold drew a crease drifting with the clouds). **Every corner
  of a noise cell is hashed from its own whole number, taken through `floor`** (device, 15 ott
  2026): written as `i + (1, 0)`, a GPU compiler may expand `(i.x + 1)·0.1031` into
  `i.x·0.1031 + 0.1031`, rounded twice, while the cell next door hashes the same corner from
  its own `floor`; the hash multiplies that one bit until, once in a few thousand corners, its
  last `fract` crosses a whole number, and the corner has two values. The clouds then carried a
  wedge with two sharp sides, a third-octave cell's size, that no CPU render showed; in dp so they have the same grain on every screen. **The deck is a
  plane seen from below** (step 4 of the sky review, 19 ott 2026): the canvas' rows are
  elevations, 45° at the top down to 15° at the bottom, and a row's ray meets the plane at
  1/tan(elevation) of its height, so overhead the clouds are near and big, toward the horizon
  far, small and flat together, and they drift across the screen 1.7 times faster at the top
  than at the bottom, the parallax a deck has. Until then the field was only squashed in height
  toward the bottom, by half, and the clouds were a wall, the same width at the top and at the
  bottom. The elevations span the canvas whatever its height (a taller canvas sees the same sky
  with a touch wider cells, never a horizon low enough to alias the noise), the scale is the old
  one at the middle row, 95 dp a cell, and `deckThreshold`'s table holds on the new sampling,
  measured on 24 canvases within 0.021 as before. The cirrus keeps its own stretch. **The clouds take the
  deck's share of the canvas** (16 ott 2026, `deckThreshold`, `SkyDeckTest`): the threshold is
  read from a table measured on the shader's own noise (1.8 million points, sixty 400 × 300 dp
  canvases along 100 000 dp of drift) at which the clouds' mean alpha is the deck, every 5%.
  The straight line from 0.80 to 0.16 it replaced drew 2% of cloud for 20% and 26% for 50%,
  and at 100% left 11% of the sky to the gradient: the blue hollows of an overcast seen on a
  device. A closed deck's threshold is under the noise's floor, so it has no gap at all. The
  shading flattens as the deck closes: a deck is one grey with soft folds, not a sky of lit
  puffs.
- **Light**: the edge of a cloud that faces the light is the lit one, and the light is the
  sun's or the moon's, **whichever gives more** (step 3, 19 ott 2026: the sun's from 1° down
  to −9°, so a dusk at −3° still lights the clouds over a thin crescent; the moon's by its
  illumination and altitude); the light's place is the body's own (§8.1c), the same bearing
  and altitude, and **a sun under the horizon stands under the canvas**, down to 40 dp below
  it at −12°, so what faces it at sunset is the clouds' undersides, which take the horizon's
  own colour (the lit colour follows the sun's light, not the day). The lit edge is read on
  the field's first three octaves 0.22 of a cell toward the light, with a gain of 3 (on all
  four at 0.16 and a gain of 4, as it was, the fourth octave's lattice combed the clouds along
  the light at half cover); the **self-shadow** is a cloud thicker toward the light than here,
  read on the two coarse octaves twice as far, which puts the undersides and the hollows into
  shade and gives a cumulus its body. **With no light the clouds are flat**: on a moonless
  night the shading goes to one tone, as a cloud with nothing to light it does. Near the light
  the clouds catch a rim. Gradient noise was tried for the deck the same day and left: it took
  the comb out but turned the cumulus into fractus, and a 25% sky into a mackerel one.
  **The lit side is one direction for the whole canvas**,
  from its middle toward the light (device, 15 ott 2026): taken pixel by pixel toward the
  light, the direction turned a full circle round it and the lit edge turned with it, which
  drew rings and arcs into the clouds as far as 150dp from the moon, the «geometric shape» a
  reader saw over the hero. The rim stays the light's own, a glow that fades with distance
  and has no direction to turn. **Lit** is a white with a breath of the sky by day, the
  horizon's own colour in the golden hour, the moon's grey at night (`SkyPalette.CloudNight`,
  stronger under a bright moon); **shade** is the lit colour toward the sky's top stop, darker
  by night and under a likely rain, and **grey as the deck closes** (16 ott 2026): 80% of the
  way to a grey of its own luminance at a closed deck, because the underside of a stratus is
  lit by the cloud and not by the blue above it. The luminance stays, so the folds and the
  cap do too. **Under a likely rain the lit colour dims as well** (19 ott 2026), by a quarter
  of the chance in sRGB value against the shade's 30%: the gradient already dimmed under rain
  (§3.3) and the clouds did not, so a 94% deck at 90% of rain drew light grey clouds with dark
  blue holes between them, the inverse of a nimbostratus. Now the sky's mid stop lands between
  the clouds' two colours and a gap is neither a hole nor a light.
- **Cirrus**, in the **veil**, drawn **before** the deck (16 ott 2026): from the ground a
  cirrus shows through the gaps of the clouds below it, never over them. Streaks stretched
  7.5 to 1 across the sky while the veil is scattered, drifting at **half the deck's speed**
  (19 ott 2026: a cirrus is five to eight times higher than a cumulus and its wind two or three
  times stronger, so across the sky it moves slower; at 1.8 times the deck's, as it was, the far
  layer overtook the near one, a parallax inside out);
  from 60% to 100% (cirrostratus) the stretch relaxes to 4 to 3 and the streaks give way to
  a milky sheet with a soft unevenness, at most 0.6 of the lit colour. Until then the veil
  was the high layer's *share* of the total and drawn over the deck, which also faded by
  three quarters of that share: a sky closed by high cloud was a screen of stripes.
- **Opacity** (16 ott 2026, `cloudOpacity`): how much of the light the cloud takes, which is
  not how much sky it covers. A low layer takes all its share, a middle one 0.8 of it
  (altostratus shows the sun «as through ground glass» when at all), a high one 0.3
  (cirrostratus never stops the sun from casting shadows, in the WMO cloud atlas' words; the
  README's Milan says it in the provider's UV, 0.75 under 100% low, 4.45 under 92% high,
  4.55 clear), combined like the cover and never more than it. A wet hour takes its whole
  cover, because what falls comes from a thick cloud whichever layer the model files it
  under. It dims the clouds' rim light and veils the sun and the moon (§8.1c).
- **Stars**, only when the sun is past −10° and fading in to −18°, times the open sky squared,
  less under a bright moon, twinkling slowly, thinning toward the horizon. Never by day, never
  under a closed sky. **They are the stars that are there** (step 6 of the sky review, 19 ott
  2026, `BrightStars`, `StarField`, `StarMap`): every star of the Yale Bright Star Catalogue
  brighter than magnitude 6.0, the eye's limit under a dark sky, 5 080 of them, a binary
  resource of `:core:domain` written by `tools/gen_bright_stars.py` (never edited by hand; at
  that count a Kotlin array of literals is over what a static initialiser may hold), placed
  by the engine for this instant and place like the moon is, and drawn by **the stars' own
  camera**: facing where the bodies' reader does (the equator; on Today's canvas the noon sun,
  §8.1c, which outside the tropics is the same), 65° of elevation at the top row down to 10°
  at the bottom, the azimuth through `tan` as a pinhole does, about ±29° on a phone. Each is
  as bright as its magnitude (a bent span from the limit to Sirius: a tenth of Sirius at the
  limit, a fifth at 4.5, a third at the third magnitude; the stars between 4.5 and 6 are the
  dust a dark sky has, specks and not discs), as warm as its B-V colour (blue-white to
  orange, a tint and never a saturated colour), and twinkles on a phase of its own. The engine
  places them once a minute; the shader does not loop over them, it reads a texture `StarMap`
  draws from the list (brightness, phase and warmth in the colour channels, the disc in the
  alpha), one read per pixel, nothing by day. Until then the stars were a hash, one in a few
  cells of 13dp, all alike. On a January evening in Milan the window holds Orion, and a reader
  may look up and check: the one thing on the canvas that is the sky itself and not a reading
  of it. Precession since J2000 moves a star by a third of a degree, under what a dp holds,
  and is not applied; light pollution is not modelled, because no data says how much there is.
  **The first camera was the deck's, 34° × 30°, and the catalogue stopped at 4.5** (20 ott
  2026, the committente from the device: «two or three stars»); measured for Milan, an
  October evening, Capricorn and Aquarius in the south under a gibbous moon, held 15 stars in
  that window and 3 under the third magnitude, halved again by the moon's rule; the wider
  camera holds 45 to 4.5 and 242 to 6.0 the same evening, 91 and 441 on a January one. Random
  stars were refused, alone or mixed in: a star a reader can disprove by looking up is the
  one thing this canvas must not draw. **Three frames, on purpose**: the deck's plane (45° to
  15°), the stars' camera (65° to 10°) and the bodies' band (§8.1c, 0° to 60° in 72dp and
  300° of azimuth in the width). Nobody compares a cloud with a star, and the band is a
  layout constraint; so the stars are the window south and the moon is on its band, the strip
  between the place row and the figure,
  and their distance on the screen is not the sky's. Whoever touches the shader next: that is
  not a bug to fix, it is written here so it is not fixed by mistake. (The sky's explorer,
  Fase 16.6, is none of the three: a free camera on a canvas of its own, §8.8d, where a
  star's distance from the moon IS the sky's.) **Venus and Jupiter
  among the stars** (20 ott 2026, `StarField.planets`): where the engine puts them (Fase 28,
  a few arcminutes), as bright as Sirius in the mapping and larger than it (1.4× and 1.2× the
  disc: −4 and −2 outshine every star, and the eye sees them as discs), a warm white, and
  steady: the shader reads a twinkle phase at the top of its channel as a planet and does not
  twinkle it, because a light that holds still is how a passer-by tells Venus from a star, and
  the stars' own phases stay under that mark. **They come out before the stars** (20 ott 2026,
  `uPlanets`): from the sun at −3°, fully at −5° (at −8° the dot was still faint over the dusk, looked at), where the stars wait for −10° and −18°,
  because Venus is seen in the bright dusk and that is where it is noticed; a moon takes a
  third of a planet where it takes two thirds of a star. The window names them there too. **Mars
  and Saturn among them** (10 nov 2026, Fase 16.3): the same steady light, and **as bright as a
  star of their brightness that night**, read off the stars' own scale at the planet's magnitude
  (`StarField.planetBrightness`), because theirs changes as Venus' and Jupiter's does not in any
  way a drawing shows: Mars runs from over Jupiter at a close opposition (−2.9) to a dot like the
  Plough's stars on the far side of the sun (+1.8), Saturn from −0.5 with its rings open to +1.2
  with them edge-on, and either drawn at the top of the scale would be a light the reader looks
  up and does not find. Venus and Jupiter are past the top of the scale on every night (it tops
  at Sirius, −1.5; Jupiter's faintest is −1.6) and are drawn as before. The disc is 1.1× a
  star's, under the first two; Mars is as warm as the scale goes short of Betelgeuse (0.95, its
  B-V of 1.4), Saturn a pale yellow (0.7) between Mars and Jupiter. The engine's places are good
  to an arcminute for Venus and Mars, two and a half for Jupiter, seven for Saturn (against JPL
  Horizons, `PlanetEphemerisTest`): under a dp of any canvas here. **The
  window widget's band** (22 ott 2026): by day the picture above the caption's strip and under
  the hour's words, as the hero's is the strip above its text, so a low sun stands over the
  words and not in them; at night the whole picture, because the moon is placed through the
  band's arithmetic at the spot the stars' camera gives it, and a band that ended over the
  words would lift a setting moon off its place. Its caption says the hour the sky is drawn
  for beside the compass («Looking SE at 21:30»), so the check the compass invites is honest.
  **The caption's veil is the sky's own colour** (22 ott 2026, from the device: under a clear
  sky the black veil read as a grey band detached from the picture): the last 70 dp, from
  nothing to its strength at the edge as before, in the sky's zenith taken halfway to the
  canvas' ink (`captionVeil`), at the strength that makes it as dark as the black veil at 50%
  was over what the picture really has under the words (`captionGround`, the 95th percentile
  of the strip; `todaysDarknessIn`). A clear sky's foot darkens into a deeper blue, an
  overcast one into a deeper grey, a night's into its navy, stopping at 0.85 where the navy
  cannot be as dark as black (white stays over 9:1 there). The contrast is the black veil's,
  the exception declared in §3.6. **The
  Sky hero's stage** (22 ott 2026 on the Tonight card, 224 dp tall; the top of the page's canvas
  since Fase 16.1, §8.8b) is the same window drawn live by `SkyShaderLayer`,
  the band the whole stage, the names placed by the same rules with the place row's seat,
  the compass line and the «Behind the clouds» chip at the foot as keep-outs, the cover sliding
  between the forecast's hours under a spring (`ChiaroMotion.effects`) and, since 28 ott 2026,
  its layers with it: the low and the middle as the deck, the high as the veil the stars show
  through, as the hero and the window widget already read them (`cloudDecks`), so a night of
  cirrus is a veil over the stars and not a bank of cumulus; an hour the model did not split is
  all deck, which is what the shader makes of no layers, and the picture never dips between a
  split hour and an unsplit one (`layerShares`). The headline over a scrim from the canvas' own top band
  with the ink halo of §3.6; under it the lines stand on the sky's bottom stop with 45% of
  black over it, the tall window's ground until 5 dic 2026 (§2.8). **The
  Milky Way** (20 ott 2026, `StarField.galacticFrame`, `uMilkyWay`): a band along the galactic
  plane where the plane is for this place and hour, drawn by the shader under the stars from
  two vectors the engine computes once a minute (the north galactic pole and the centre, in
  the stars' camera's frame): a Gaussian across the plane, 6° wide toward the anticentre and
  10° toward the centre, brighter toward Sagittarius, mottled by a noise fixed to the sky,
  thinner toward the horizon, a pale cool tint at a twentieth of linear light at most. It
  wants more dark than a star: the cover cubed and the moon's light squared, so a half moon or
  a thin veil takes it and only a dark, open, moonless sky shows it. A drawing of a real thing
  at its real place, with a model's profile: the rift from Cygnus to Scorpius and the band's
  clouds are not in it, and that is written here rather than drawn from nothing.
- **What falls**, only when the hour's **state** is wet (the state engine's, not the
  provider's code): rain as a veil and long slanted streaks, snow as flakes that fall and
  sway, at a strength from a third to full by the quarter hour just measured (4 mm an hour
  is full). **On three planes** since step 5 of the sky review (19 ott 2026): near, middle
  and far, each with its own size, speed and strength, the near one big and fast and the far
  one small, slow and faint, so the fall has depth. Rain: streaks of 1.8, 1.2 and 0.8 dp at
  160, 90 and 55 dp a second, leaning with the wind (a drop goes where the air goes while it
  falls, so the lean follows the drift's sign, up to 19°) and sliding along their own line.
  Snow: cells of 34, 22 and 14 dp with a flake in about two thirds of them, jittered inside
  the cell and of a size of its own, swaying, falling at 22, 14 and 8 dp a second and carried
  sideways by the wind in the plane's share. Until then there was one plane: the rain thin
  scratches crawling at 68 dp a second, the snow one flake a cell, never two close together,
  a lattice of dots. **What falls has a light of its own** (16 nov 2026,
  `SkyScene.fallLight`, `FallLightFloor`): the clouds' lit colour, and never under a relative
  luminance of 0.10, which is what that colour has under a full moon (0.093; 0.023 with no
  moon). Until then the drops and the flakes wore the clouds' lit colour and nothing else,
  and step 5 had left it so on purpose («on a moonless night the rain is all but invisible:
  nothing lights it, which is true outside too, and the hero's word says it rains»). Three
  things changed that: measured on the shader's own picture it was not a drizzle's matter,
  a snow of 4 mm an hour was ten levels of 255 from a dry sky at most; the Sky's hero draws
  what falls since the same day, and on a night with no dark window its words say «cloud
  100%» and not that it snows; and a drawing the app promises was not there half of every
  month. What falls in front of the reader is lit from where the reader stands, a street, a
  window: a convention, as the lit edges of a cloud are, and no number moves with it. By day
  and under a bright moon the clouds' light is over the floor and nothing changes. Chosen
  beside 0.06 (a light snow still all but gone) and 0.16 (brighter than the moonlit flakes).
- **Drift**: the clouds move with **the wind** — the hour's speed, a floor of 1.5 dp a second
  plus 0.3 a km/h, toward where the wind blows as the reader facing the equator sees it (in
  the north the west is on the right, in the south the east; the frame the sun and moon stand
  in, which on Today's canvas faces the noon sun, §8.1c), or as seen from where a window looks when it says so (`WindowScene`, 25 ott 2026): a
  window turned by a finger gives the bearing it looked at **before** the finger, the frame
  its clouds were laid in, and the turn carries the wind with the clouds. A wind along the
  line of sight still breathes at the floor. **Everything goes one way since 23 dic 2026**: the
  deck and the veil had the sign turned round and went against the wind, while the snow and the
  rain went with it (`SkyShaderPixelTest` measures the shift on the drawn pixels). And the way
  gone is **added up** at each frame (`carried`, `uTravel`), not time by speed, so an hour with
  another wind carries the clouds on from where they are and does not throw them across.
- **Turn** (25 ott 2026, `SkyScene.turn`, `uTurn`): where a window has been turned by a
  finger (the Sky's hero, VISION §5.3), the picture turns as one — a camera turning has no
  parallax, near or far, and the deck's own parallax stays the wind's. The veil, the rain and
  the snow, flat sheets, are read that many degrees further along, in dp through the stars'
  camera's focal length, the pixels a star moves for the same turn. The deck is a plane under
  a camera of its own (30° on the height against the stars' 55°, a focal length 1.8 times
  theirs), and **that camera turns**, by the angle that moves its centre by the same pixels
  (1.8 times smaller than the stars'), the ray's foot on the plane turned with it and the
  light's direction on screen turned into the field's frame: a rotation, which stretches
  nothing and comes back on itself. The first cut of the day read the deck like the sheets,
  the still picture that many pixels further along, and a plane seen 60° off a pinhole's axis
  is smeared along its rows: by the second circle the deck was horizontal lines (committente,
  from the device, the same day; measured in `SkyShaderPixelTest`, five circles on, the
  clouds' grain across the canvas was 0.054 of its grain down against the still deck's 0.354;
  after the fix it is 0.328, and the mean luminance 0.451 against 0.459). Until the turn the stars, the
  moon and the Milky Way turned and the clouds stood still, a backdrop sliding behind a
  stencil (committente, 25 ott 2026). The turn is carried **unwrapped** (a circle and a half
  is 540, not 180): the sheets the veil and the rain are read from have no period, and a wrap
  at north would make them jump; the deck's camera comes back on itself every 1.8 circles on
  its own. The clouds' light turns too: while the moon is what lights them, the light stands
  where the camera draws the moon and not where the bodies' band would have it, up to 75° off
  the axis (3.7 focal lengths out, past any phone's edge), so the lit edges face the moon the
  reader sees. Past 75° the pinhole cannot place it, and the light **turns on round the
  canvas** (committente, from the device, 25 ott 2026): from where it stood at the edge, at
  the same distance, its direction from the middle turns toward straight down as the bearing
  goes on to 180°, so a moon behind the reader lights the clouds from the foot of the
  picture, the near side, the one that faces it; both ways round meet there. Held at the edge,
  as the first cut had it, the bearing wrapped opposite the moon and the light leapt from one
  edge to the other, five widths in a degree: every lit edge in the deck changed side at
  once, at west whenever the moon was in the east. `WindowTurnTest` sweeps the full circle a
  degree at a time: the biggest step is a sixth of the picture (0.16, at the 75° edge where
  the pinhole's tangent runs fastest, and the direction there barely turns). `SkyShaderPixelTest`: a turn worth 60 px reads the sheets as the still sky
  60 px over, within 0.01 of luminance on three rows, and the deck's centre within 0.03 (the
  pinhole's own curvature, a row and a half from the centre); five circles on, the deck's
  grain and its mean are the still deck's. `WindowTurnTest`, `SkySceneTest`, `SkyDeckTest`.
- **What the review of 9 nov 2026 added** (committente, on a review of the engine against the
  skies a reader meets; every item drawn for a look by `SkyShaderPixelTest` under
  `CHIARO_RENDER_DIR` and held by a test there or in `SkySceneTest`):
  - **Fog.** The scene knew rain and snow and nothing else (`SkyFall`), so on an hour whose
    state was fog the canvas drew what the cover said, often a clear sky, under the word
    «Nebbia»: the one place the canvas contradicted the screen it is the hero of (§3.1). An
    hour in fog (the state engine's, `WmoCode.isFog`) now draws it: a bank over the sky, the
    bodies and the deck, from half its strength at the top of the canvas to all of it four
    fifths down, uneven by a slow field that drifts and breathes, in the clouds' light with
    three quarters of the hue gone (`fogColor`, capped like every cloud). As thick as the
    visibility the state was read on (`fogDensity`): 0.6 at the kilometre that makes it a fog,
    1 at 200 m or less, between the two where the witnesses called it and the hour has no
    number. It takes the stars, nine tenths of a disc and the clouds' rim; where the sun
    stands a pale patch is left.
  - **A thunderstorm.** On the three codes that are one (not 1095, a dry hour under a sky
    that might) the deck is three tenths darker, draws no sun at all, and **flashes from
    inside**: a patch wider than tall, uneven by the deck's own coarse folds, two pulses a
    quarter of a second apart and, in two cycles of three, a weaker one three seconds on, in a
    cycle of six and a half. Never three flashes in a second (WCAG 2.3.1), under the cap like
    every pixel, and the drops catch it. No bolt: where one falls is not something a forecast
    knows. A sky held still (time zero, a scroll, reduced motion) has no flash.
  - **The low sun's side of the sky.** Three stops down the canvas are the same from east to
    west, and a sunset is not: from 16° down the horizon brightens and warms toward the sun's
    place across the canvas and dims away from it, most between 3° and −2°, nothing under
    −10°, less under a cloud that takes the light, none in fog (`lowSun`, `sunAcross`, the
    sun's place under the horizon too). No sample; the cap holds it.
  - **A cloud's border, and its life.** Four octaves stop at a grain of 12dp and the border
    was a ramp 0.22 wide: clouds out of focus. Two finer octaves (5.6 and 2.8dp) now eat at
    the border alone, the ramp is 0.14 wide round the same middle, and they fade with
    distance, because toward the horizon the plane packs them under a pixel. `deckThreshold`
    was measured again on the new line, over four hundred canvases, and moved by under a
    hundredth. And the clouds **evolve**: the field that bends them walks in time, a hundredth
    of its cell a second, so a cloud watched for a minute changes shape and does not only
    slide. The thick of a cloud is a fifth darker than its edge at most (a dark heart under a
    lit crown; a closed deck has none), and its thin border lets the sun behind it through,
    near the sun only.
  - **The sun's shafts.** Under a broken deck (between 12% and 97% of it, strongest round a
    half) on a dry hour, the air is lit where the way to the sun is open and shaded where a
    cloud stands on it: the deck's coarse shape read at four distances from the sun along the
    line to the pixel, so what stands round the sun decides the whole line behind it. Quiet
    by design, the dearest thing the scene draws (eight samples), and the first to go if the
    device's figure does not hold (§3.5).
  - **The moon's face.** One flat tone until then: a button. It has its seas now, nine soft
    patches where they are with north up (Imbrium, Serenitatis, Tranquillitatis, Crisium,
    Fecunditatis, Nectaris, Procellarum, Nubium, Humorum), a quarter darker at most, a limb a
    sixth darker than the centre, and **the face turned as it is** for this place and hour:
    by where celestial north points at the moon, the bright limb's own projection with the
    pole where the sun was, so a moon rising in the east lies on its side. The moon's own
    axis (up to 24° off celestial north) and its libration are not applied. Arithmetic, and
    only inside the disc.
  - **A meteor**, on a strong shower's peak night only (the window's own rule,
    `WindowScene.peakRadiant`), with the radiant above the horizon, in the dark, under an
    open sky, a bright moon taking half: one trail about every 45 seconds, at a moment of its
    own in each period, running exactly **away from the radiant**, which is what makes a
    shower one. A drawing of something that happens that night, not a count: the app still
    prints no rate (`MeteorShowerTable`). **Placed and timed in Kotlin since 17 nov 2026**
    (`MeteorTrail`, committente: «very fast, and only at the very top»): the whole trail lies
    in **the open sky**, under the place row (and on the Sky's hero «Explore») and over the
    words or the stage's foot, 20 dp from the sides, 10 from the top and bottom; before, it
    started in the canvas' top 8–43% and, under a low radiant, ran up behind the place row
    (93–99% of the heads there at their brightest, on the shader's own arithmetic). **Each
    trail is its own**: 90–180 dp, ±30%, shorter near the radiant (seen end-on); 0.9–1.6 s of
    flight at about 110 dp/s, the short ones slower; brightness skewed to the middling, the
    bright one in ten wider (1.5–2.4 dp) with a larger glow round its head. It comes on in a
    fifth of its flight, dims to 35% through the last quarter, and leaves a 0.4 s train that
    shrinks into where it went out: no frame jumps by more than 5% of its light. And **a low star twinkles more** than
    a high one, 14% of its light at the top of the canvas to 40% at the foot: its light
    crosses more air.
  - **Rain in gusts, snow with a near plane.** Every plane of the rain is stronger here and
    weaker there by a slow field as wide as the canvas, moving with the fall, and a mist of it
    gathers toward the ground. The snow has a fourth plane right in front of the glass: cells
    of 90dp with a flake in half of them, 5 to 9dp wide and out of focus, which puts the three
    behind it at a distance.
  - **The sky between two skies** (`SkyTransition`, `ChiaroMotion.sky`, a spring of stiffness
    40 with no bounce). The hero's scene was handed to the shader as computed: at the turn of
    an hour, at a refresh, at a place that gets its forecast, the cover, the light and the
    colours changed in one frame. The canvas now glides from the sky it shows to the next in
    three quarters of a second, read in the draw phase (frames of the shader, not
    recompositions of the text): every amount and colour mixed, a body that is in one sky
    only keeping its place and fading, the angles turning the short way, the stars' list
    changing at the middle while their amount is mixed all the way. Where the weather may not
    move the new sky is simply there, and so is one too near the sky on screen to tell from
    it (10 nov 2026, §3.5: a minute of the sun is not a glide). The Sky's hero, which
    already slides its cover under a finger, keeps its own spring.
  - **A deck that closes** (10 nov 2026, committente, from a tablet: Huaraz three minutes
    before sunset, a drizzle under some 95% of cloud, drawn as brown clouds of one tone with
    their gaps cut out of them and an orange smudge where the sun stood. «Il colore sembra in
    tinta unita: è voluto?» Partly: a closed deck was flattened on purpose, 16 ott 2026. The
    rest was not.) Four rules, each held by `SkySceneTest` or `SkyShaderPixelTest`:
    **it loses its border**: the crisp, eaten border of 9 nov is a cumulus'; from 60% of deck
    to 95% the fine octaves let go and the ramp widens from 0.14 to 0.32 round the same
    middle, so a gap thins out instead of being cut (`deckThreshold` measured again, the
    values from 70% up lower by up to 0.025, the last −0.30 so the wider ramp still ends under
    the noise's floor). **It has its lights and darks**: flattened to soft folds it was one
    tone from edge to edge; it is now lighter where it is thin and darker where it is deep,
    by the field's own coarse octaves, up to a sixth either way at a closed deck and nothing
    under 55% of it. **The horizon's colour reaches the clouds as far as the sun does**: in the
    golden hour the lit colour takes the horizon's, and it took it under a deck no sun gets
    through; the clouds now keep that hour's brightness and lose four fifths of its hue at a
    full opacity (`WarmTaken`), so a closed deck at sunset is grey and a broken one is still
    lit from the horizon. **A sun on the horizon leaves no patch on a deck**: the pale patch a
    stratus lets through and, where a cloud stands, the tail in front of it go as the sun
    comes down its last twelve degrees, because a low sun shines along a deck and not through
    it; at noon the patch is what it was.
  - **Where these are drawn**: on Today's canvas and wherever the shader is (the border, the
    evolution, the gusts, the snow, the seas come with it to the Sky's hero and the window
    widget). **The fog, the storm and the meteor too, since 16 nov 2026** (`WindowScene.frame`):
    until then Today's hero alone asked for them, and under the word «Nebbia» on Today the
    Sky's hero drew a clear field of stars. The Sky's hero reads them off the night's hours
    (`NightHour.fog`, `.thunder`, the state as Today reads it): the fog slides between two
    hours as the cover does, a storm is its hour's, whole, and the meteors run from the
    radiant the window names. «Behind the clouds» takes the fog and the storm away with the
    cover. **No name is written in fog** (`WindowScene.labels`): the thinnest fog the canvas
    draws takes three fifths of every star, and a name would stand on a light the picture
    has put out. **A picture drawn once holds no flash and no trail** (the window widget, a
    reminder's picture): it is a sky held still, with what the canvas holds when it stands,
    the fog and the storm's dark deck, and a card repainted once an hour does not keep a deck
    lit white for that hour. **What falls, in the Sky's hero too** (the same day, a step
    later): its frame was asked for no rain and no snow, so a night of rain was a dry overcast
    over the words «pioggia 85%», and the storm it had just learnt flashed over a dry
    picture. The hour's state and millimetres now travel with the night's hours
    (`NightHour.fall`, `.fallMmPerHour`, Today's `fallOf`), the hour's own and not a blend,
    and «Behind the clouds» takes them away. **Not the wind** (committente, 16 nov 2026): the
    clouds' place in the shader is the clock times their speed, and a speed that changed with
    the hour would make the deck leap under a finger on the ribbon, where Today glides from one
    sky to the next (`SkyTransition`) and this stage does not; and the page is about what is
    behind the clouds, not how fast they go. The stage keeps the slow drift it had, and its
    rain falls nearly straight.
- **The cap**: every pixel is held under the luminance of the palette's brightest stop, the
  one §3.6 measured white against. The scene is drawn under the scrims like the gradient, and
  with the cap nothing it draws can cost the text its 4.5:1 — the clouds' colours are capped in
  Kotlin too, half a percent under, because an sRGB `Color` is stored at 8 bits and rounds up.
  In the shader the cap is exact since 19 ott 2026, a dot product on linear values (it was a
  2.2 power over sRGB values, a touch stricter than the curve); the half level of dither added
  after it is inside what the contract has to spare, 5.27:1 measured against 4.5 needed.

The sun and the moon (§8.1c) are part of the scene since 19 ott 2026: drawn by the same
shader behind the clouds, placed by the bodies' rules in the band the column reports, veiled
by the high layer globally and by the deck pixel by pixel, their glows in front of the clouds
reading the whole opacity. The clouds' light is the body's own place, by the same arithmetic.

## 4. The daylight ribbon

An 8dp band (6dp in compact rows, 4dp until 12 ott 2026) showing one day of light: night, astronomical, nautical
and civil twilight, the golden hours, daylight — drawn with the §3.2 middle stops, as **one
continuous gradient with rounded ends** (design review, 23 set 2026). It was a row of
hard-edged rectangles until then, and on the device it read as a barcode: the sky does not
change color on a line. Each phase keeps a solid core and blends into its neighbour across
the edge they share — 30% of the phase's width on each side, capped at 1.5% of the day — so
a long night stays night and a six-minute twilight is mostly transition, which is what a
twilight is (`ribbonStops`, tested).

On the canvas the current moment is a **14dp white disc** ringed in the scrim's ink at 35%,
standing out of the band on both sides, and the part of the day already spent is drawn at
**60% alpha**: the ribbon reads as "the day so far, and what is left of it" before any word
does. (This section had promised a dot since the first draft; the code drew a 2dp line.)

In the week's compact rows the night **leans toward the range bar's track**
(`surfaceContainerHighest`): nothing from the civil twilight up, 37.5% at −12°, 75% from
astronomical night down. Seven navy bars were the heaviest ink in the section while saying
the least, the night being the part of the day that is the same every day; faded, each row
shows its pill of light.

**The forecast sky** (committente, 12 ott 2026). Light alone, the week's ribbons *were*
seven identical stripes: a week moves sunset by a quarter of an hour, and 4dp does not show
it. So every stretch of the day the forecast covers is painted with
`SkyPalette.gradient(phase, cloud, chance).mid`, the very call that paints the canvas, with
the hour's cloud cover and chance interpolated in a straight line between hours and sampled
every ten minutes (the phases' own core edges stay among the stops, so a twilight is as
sharp as before). An overcast afternoon is the overcast canvas' grey-blue, a likely hour is
darker, a clear day is the light alone. The ribbon is the canvas carried through the day,
and the two cannot disagree.

- **Nothing is invented.** The ribbon draws no sky over an hour it was not given. Until 23
  nov 2026 the report kept no hour before the one we are in, and the canvas' spent part was
  bare light at 60% alpha: drawn that way, the README's Milan showed a bright clear morning
  on a day that had been overcast. Since then the report keeps today's hours from the
  place's midnight (`WeatherReport.hoursSoFar`, what the models said for them), and the
  canvas paints the spent part with its sky, still at 60% alpha, so a grey morning is grey.
  On **today's row** of the week, which says the rest of the day and has no dimming, the
  spent part still leans toward the track as far as the night does (0.75).
- **Rain is a mark, not a shade.** Every hour whose state has something falling (the state
  engine's, so `RAIN_LIKELY` is not one) gets a mark in a lane under the band: 2dp below it,
  3dp tall, one hour wide centred on the hour's label as the strip's cell is, 0.5dp short at
  each end so a run of wet hours still counts as hours, in the rain's ink ramp at the hour's
  chance. The lane is the **week's**: drawn on all seven rows when any day has a wet hour
  (+5dp a row), on none in a dry week, so the rows stay one height.
- **Every mark has its word**, at the precision the screen keeps for words (committente, 31 ott
  2026). On **today's** row the description adds the hours, «Pioggia dalle 15:00 alle 18:00,
  alle 20:00» («Neve», «Pioggia e neve» by the hours' phases, as the rain lane's caption), a run
  ending where its last hour ends: on the day itself an hour of rain is right 70% of the time,
  81% with the 20% floor. On the **other rows** it says what falls as their open day's sentence
  does (§8.5b): «Pioggia nel pomeriggio» up to the third day; from the fourth no when, and only
  what the label does not already name («Qualche goccia» under a label that is a sky). The
  drawing keeps its hourly marks to the seventh day: a shape suggests, a voice asserts.
- Measured on the README's Milan and on a live week of Glasgow rain (the comparison page,
  12 ott 2026): overcast and clear separate in luminance at 4dp (vivid day mid `#2BB8FF`,
  overcast ≈ `#748FA0`), modestly; the wet lane is what makes a wet day legible at a glance.
- **6dp in the rows** (committente, 12 ott 2026, from the week drawn at 4, 6 and 8dp side by
  side): at 4dp the grey of an overcast afternoon had to be looked for; at 8dp the ribbon is
  as thick as the 8dp range bar above it, and the row reads as two bars of one weight. At 6dp
  it reads at a glance and stays second to the range bar. The row is 48dp, up from 46.

It is the app's signature element and the one component that makes a week of rows read as
a season rather than seven identical stripes. It is also, deliberately, **a depiction and
not an encoding**: nobody has to decode a color into a phase, because every phase it shows
is named in text on the Sky screen, and the ribbon's own content description reads the
phases with their times. That is why it is allowed to be a natural sky gradient where §9.1
forbids rainbows for data.

**The ribbon is a handle on the day** (review of Today, 9 nov 2026, committente). Its disc
looked like a slider's thumb and was not one. On the canvas a finger dragged along the ribbon
now walks **the full hours of today**, those still ahead and, since 23 nov 2026, those
already gone by, one at a time with a tick under the finger, and for as long as it rests on an
hour the canvas draws that hour's sky (the sun and the moon where they stand at it, the hour's
own cover, layers, state, wind and amount: `TodayStateBuilder.skyOf`), the figure and the word
are that hour's, and the line under them says whose they are, «Previsione delle 18:00» ahead
and «Stima delle 9:00» behind, in the place of the day's high and low (or of the evening's
night and tomorrow): one line for one line,
so nothing on the canvas moves when the finger lands. Let go and it is now again. The disc
follows the finger and «now» keeps its place as a ring; the hour we are in is now's, on
neither side. The model's own hour, never a blend of two (the canvas glides between them,
§3.9, which is a drawing's motion and not a number). **An hour gone by is an estimate, not a
measurement**: Open-Meteo serves it from the latest run that covered it, a few hours ahead at
most, and the app has no observation to set beside it, so the line says «Stima» and never
«com'è andata». It is read with the same state engine as every hour ahead, rain, snow, fog
and storm included, and with no rule of its own: no new number, no new threshold, nothing to
measure that the engine's own measurement does not already cover. The reach is the ribbon, its times and the air over it, 54dp,
and it takes a horizontal drag only, so the page still scrolls from there. For a reader who
cannot drag, the same hours are two actions on the ribbon («Ora successiva», «Ora
precedente»), and the hour stays until they walk back to now. The week's and the widgets'
ribbons are not handles: only the canvas has a sky to show for an hour.

---

## 5. Typography---

## 5. Typography

**Google Sans** (variable, OFL) by default, with **Inter** (variable, OFL) the second
bundled face and the scale's own reference, and the platform sans as the third answer —
the reader picks (Settings → Appearance → Typeface, 20 set 2026). Never a monospace: the terminal
line owns that, and Chiaro must not read as its sibling. The one exception is nothing —
there is no exception.

| Role | Size / line | Weight | Where |
|---|---|---|---|
| `heroTemperature` (extended) | 88 / 88, −0.02em | 400 | the canvas' current temperature; grows with the reader's type to 130% and no further (§8.1a) |
| `heroVerdict` (extended) | 40 / 48 | 400 | the night's verdict on the Sky's canvas, where Today has the temperature (§8.8b); the largest size at which the longest word the app prints there («Presto per dirlo», «Niente da fare») keeps one line beside its mark on a 360dp phone; grows with the reader's type to 130%, as the figure does |
| `displayMedium` | Material | 400 | the app's name on the first run's sky (25 dic 2026; `displaySmall`, 36 / 44, until then) (its sentence `titleMedium`, a promise `titleMedium` over `bodyMedium`; a step's title `headlineLarge`, its text `bodyLarge`, the line under a button `bodySmall`; every line of it balanced, `LineBreak.Heading`: VISION §5.8) |
| `titleLarge` | 22 / 28 | 500 | the sky's word under the hero; a header's name |
| `titleMedium` | 16 / 24 | 600 | section titles, metric values |
| `bodyLarge` | 16 / 24 | 400 | the canvas' sentence of the day; a row's name (Today's day, the Sky's moments, Alerts' rows); prose in the guide |
| `bodyMedium` | 14 / 20 | 400 | card body |
| `bodySmall` | 12 / 16 | 400 | the fact under a tile's meaning, a verdict's number in a row, timestamps |
| `labelLarge` | 14 / 20 | 500 | buttons, chips, the hour strip's temperature |
| `labelSmall` | 11 / 16 | 500 | axis labels, ribbon legends |

**Every figure that sits in a column is tabular** (`FontFeatureSetting("tnum")`): the hour
strip, the week rows, the rows of the sky's moments. Proportional digits in a column are the
typographic equivalent of a wobbling table, and this app has a lot of columns.

**The hero is bold, and the bold is tracked in** (20 set 2026, from 300). The old rule
said a number in a body weight reads as a headline rather than as a reading, and at the
tile's 24sp it still stands — `readingValue` is untouched. At 64sp it did not: that figure
is not one reading among several, it is what the screen is for, and a hairline of it laid
over a painted sky read as ornament. The home-screen card has printed the same number Bold
since the day it shipped, and the app disagreeing with its own widget about it is what
opened the question. Bold alone would have been half the change: at display size the
default letter spacing is drawn for a paragraph, so the figures sit in their own way, and
−0.02em (−1.28sp at 64) is what turns the weight back into a number. Inter's own tracking
formula settles at about −0.022em by this size; this stops just short of it because the same
number must sit in Google Sans too, whose rounder shapes close up sooner.

**Regular since 9 nov 2026** (committente, on the review of Today; it changes the paragraph
above for the canvas' figure, and «A hero temperature is Bold» further down for the app's
side of it). At 88sp in bold the figure was the heaviest thing on a screen whose hero is the
sky behind it. Not back to the hairline of before 20 set: 400 is the lightest weight **both**
bundled families draw (Google Sans starts there), so the figure is one figure in either,
which Light 300 never was; and at 88sp a regular stroke is no hairline, the halo of §3.6
still closes round it. The tracking stays. **The cards keep their Bold**: a card's figure is 26 to 64sp
on a launcher's wallpaper, another size on another ground, and the household's rule below
still names them; the app and its widget print the same number in two weights again, which
is the price of this and is written here rather than found later.

**The typeface is a setting, and Google Sans is the default** (20 set 2026). The scale above is
one family deep: the choice swaps the family under all seventeen roles — Material's fifteen
plus `heroTemperature` and the tile's reading — and moves nothing else, not a size, not a
weight, not a line height (`TypographyFamilyTest` asks Material what its roles are by
reflection, so a role nobody copied fails there instead of quietly setting one line of the
app in a second font). The question was opened by the widgets, which never had a choice:
`RemoteViews` has no font-family API for Glance to expose, so a home-screen card is always
drawn in the phone's own sans, and the only way to make the app and the cards read alike is
to move the app.

Three answers, and the first two are **bundled**, which is the property that matters: the
same drawing on every phone.

- **Google Sans** (OFL 1.1, `ofl/googlesans`), the default since the device pass of the
  same day. Imported by `tools/import_google_sans.py` and cut down to what this app
  prints: the unused axes pinned (`GRAD=0`, and `opsz`, whose whole range here is one
  point), the glyph set reduced to Latin, Greek, Cyrillic and the punctuation a weather
  screen can print. That is 5.0MB upstream against 307KB in the APK, a third of Inter's
  own 880. Its `wght` axis **starts at 400**, so the family declares four faces where
  Inter declares five and a request for Light lands on Regular rather than on an invented
  weight; `FontAssetTest` reads both facts off the file, along with the `tnum` that made
  the face admissible at all.
- **Inter**, one tap away, and still the face this scale and the dp columns of §10 were
  measured against. That measurement is the one thing the default gives up, and it is
  worth naming: Google Sans is a shade wider and rounder, so the fixed columns of the
  week row and the hour strip meet their reflow a step sooner than their comments say.
  Nothing clips — there is no `maxLines` in `ui/` — and the numbers to re-measure, when
  somebody does, are those.
- **The phone's own sans**, which is a different font per device: missing weights
  synthesised rather than drawn, tabular figures that may silently not exist, columns
  measured against a face that is not this one. It stays on offer as the **closest** the
  app can get to the home-screen cards, and closest is the honest word — a card is
  inflated by the launcher, in its process and under its theme, so on a ROM whose system
  UI runs a different face from the one apps get, the card and the app still differ. The
  app also asks for tabular figures where a card cannot ask for anything, so even one
  font can draw the two differently (measured on a device, 20 set 2026: they did).

Both bundled faces travel in the APK whatever the setting says, so the credits name both,
always, and then say which one is on the screen — crediting a font the reader is not
reading is §1.1's kind of lie.

Rounding is a rule, not a call: temperatures to whole degrees **everywhere**, the current one
and the feels-like included since 24 set 2026 (committente). They carried one decimal
"because the source does", which confused the source's resolution with its accuracy: a
model's 2 m temperature is good to a degree or two, the hero may be an estimate between two
hours, and the general-purpose apps all print whole degrees — tenths belong to a station's
thermometer, which this app does not read. A rule's reading keeps its decimal
(«ora 21,4°»): there the tenth is why a threshold of 21 fired;
probabilities to whole percent; wind to whole units in km/h, mph, m/s and knots, and in
Beaufort the force with the scale's word, «6 Bft (strong breeze)», the force alone where the
word has its own line (the tile's value, a chart's label); pressure whole in hPa and mmHg and
to the hundredth in inHg («29.92», the precision that unit is read at: a tenth would be 3.4
hPa), its three-hour change signed in the same unit; distances, rain (mm) and snow (cm) to
one decimal below 10, whole above. The default units are km/h and hPa; the others (14.9, 28 Oct
2026) are for the readers whose services print them, and the arithmetic is one object in
`:core:domain` (`Units`) so that a tile and a rule never convert two ways.

**The widgets' own scale** is not this one and cannot be: a home-screen card is drawn by
`RemoteViews` at whatever size the launcher granted, so its layouts are arithmetic on the
grant (`WidgetUi.kt`, and a `*WidgetLayout.kt` per card). **Its sizes are six steps**
(`WidgetType.kt`, widget review of 13 ott 2026), each a role, and one role is one size on
every card:

| Step | sp | Role |
|---|---|---|
| Caption | 11 | read last: the stale marker, a plot's hour ticks, a strip's rain, a day's low |
| Label | 13 | a list's row and a strip's cell: an agenda line, an hour and its figure (the figure Medium), every chip's word, the line under a hero sentence |
| Body | 16 | the second thing read: the day's sentence, the place, a moment's name, the day's range |
| Title | 22 | the figure of a card whose hero is the drawing: the arc's one-row and one-cell number |
| Display | 30 | a hero wider than a temperature: the Sky card's clock, and the arc's number heading a panel or a two-cell card |
| Hero | 34+ | the current temperature on the weather cards; the tall Now card and the text card grow it with the grant |

**The card's corner is the launcher's** (`system_app_widget_background_radius`, 13 ott 2026,
from a fixed 24 dp, on the family's three apps at once): 24 dp on stock Android 16, whatever a
phone's own launcher gives its widgets elsewhere, so the card never wears a corner of its own
beside them. The arc's plot, a box inside the card, takes the launcher's inner radius
(`system_app_widget_inner_radius`, 16 dp on stock Android 16, from 8), and its paths are clipped
to it. Chips stay pills: their corner is half their height by design, not a box's.

**The arc's two night lines are two drawings** (13 ott 2026). The moon's path is round dots in
the moon's own pale (`ArcPalette.MoonLit`; the card's quiet ink where the plot has no sky), the
sun's course under the horizon long thin dashes in the quiet ink: in one ink and one rhythm the
two curves crossing under the horizon read as one line.

Before it each card had grown its own: twelve fixed sizes between 11 and 34, a place at 16
on one card and 13 on the next, a moment's name at 15 and 13, a strip's hour at 12 over a
week's day at 11, the verdict — the Sky card's answer — at 11, the smallest type on it.
`WidgetTypeTest` fails on a widget size that is not a step, with no exception since the text
card's sentence joined the scale too (18 to 16, committente, 13 ott 2026: see below). Display is the
step the review did not plan: «7:55 PM» at 34 sp is 128 dp, and a four-cell card's words
have 108 to 130 of it.

Four of
the five cards get their hierarchy from the weather glyph, which fills the height and is
the first thing read; the text widget (19 set 2026) has no glyph and builds the same
hierarchy out of type alone, in **four ranks that never differ by one of size, weight and
ink on its own** (`TextWidgetLayout.kt`): the temperature at 26 to 64sp Bold in the strong
ink (21 on a one-row card with old data, since 7 dic 2026: see below), scaled to the grant the
way the other cards scale their drawing; the day's sentence at 16sp Medium in the strong ink;
the day's range and the warning's word at 16sp Regular in the quiet one; the stale marker at
11sp. The place was the third rank, with the range, until 7 dic 2026; since then it is the card's
label, out of the ranks: the sentence's own 16sp Medium in the strong ink, told from the sentence
by its corner alone (below, «The place is the card's label»). The sentence was 18, two points over
the facts, until the committente put it on the widget scale (13 ott 2026): since then ranks
2 and 3 share a size and sort by weight and ink, as the Now card's sentence and place always
have, and the 2.64 dp a line gives back go to the number and the glyph. The order the budget spends in is the hierarchy written down: the number is
reserved first and the footnotes are bought last, and a section that does not fit is not
drawn.

**A one-row card never cuts its sentence for the day's range** (7 dic 2026, committente, on
«Umbrella tomorrow from 2…» in the README's four-by-one: «guarda la frase tagliata»). The column
beside the number fills a line of sentence first, then the warning, then the lines the sentence
needs at the column's width (counted with the platform's own line breaker, `widgetTextLines`,
4dp narrower than the column), then the range, then any line left. Until that day the range came
before the sentence's second line, on the belief that every brief sentence takes two lines at
four cells; counted at the reference column's 132dp, one sentence of each kind, 9 of 35 take
three lines or more in Italian («Possibile temporale nel pomeriggio») and 6 of 33 in English,
and the range cut them on their hour. On those days the range steps aside: a sentence cut on its
hour tells the reader nothing, and the high and low are still on the app's page. The text card's
row, the Now card's and the hours card's top row fill the same way (`TextRowPlan`).

**Which ceiling the number gets is a question about what it stands next to** — the rule
§13.1's glyphs live by (`RowIconMax`: the hero never outgrows the block beside it), read off
three different blocks. 44sp where it stands under the place with a column of prose beside
it; 56 on a narrow tall card, where it stands over its own sentence; 64 on the two-row form
from four cells up, where it stands BESIDE the words and the block beside it is 89.8dp tall.

**The weather glyph is optional here, and it is drawn into air rather than into a slot**
(20 set 2026). Every other card budgets for its drawing first and arranges the words around
it; this one computes all four of its plans without the glyph and then asks whether what is
left over is big enough to hold one (`TextWidgetLayout`'s four slot functions, which answer
a size or nothing). So turning it on costs no line of sentence, no warning, no range and no
dp of number, and where there is no air there is no drawing: three cells on one row and two
cells on two stay words whatever the switch says. Two slots, one per kind of empty space:
**beside the number**, in the rest of its line, which is air because a temperature is at
most 2.1 ems wide; and on the panel **over the words**, in the band that form keeps empty by
pinning its eyebrow to the top and its block to the bottom. 48 to 104 dp, one step under the
family's hero floor at the bottom end because here the glyph is not the hero, the number is.

**Height buys the text card a table, never a bigger ornament** (23 set 2026). From three
rows up the stack and the panel had air they could only spend on emptiness — the number is
capped at 56 and 64sp for the reasons above, and the air between the eyebrow and the block
simply grew. That air now buys **«Più tardi»**: the next hours as lines of type, three hours
apart on the clock (18:00, 21:00, 00:00 — times a reader says out loud, from the first one
at least 90 minutes ahead), each the time in the quiet ink, the temperature at rank 3 in the
strong one, the chance of rain in the rain ramp's ink when it is 30% or more, and the sky in
a word. It is the Today card's strip said in words, which is this card's premise. The rules
are the glyph's rules: budgeted LAST, after the number has reached its ceiling, in whole
rows, two at least (one hour is a second "now", not "later") and four at most (they already
reach the night); the panel keeps 16dp of its air even with a table in it, and the glyph
takes what the table leaves. So on every one-row card and on the reference two-row cards it
is not drawn at all, and turning it on changes no other line of any plan — both pinned by
`TextLaterTest`. The columns are fixed widths so the figures line up down the table the way a
timetable's do; the rain column exists only when some row has a figure for it, and the word
only where it keeps 84dp, so a two-cell card prints the time and the figures rather than
«Poc…». Hours are stepped on the instant, not on the label, so the night the clocks change
still shows rows three real hours apart.

**The other cards use height too** (23 set 2026, the widget review that followed). Rendered
at every grant from 1×1 to 4×4, the Now and Today cards had the text card's old problem:
from three rows up they stopped spending. Each now does with height what it can honestly do:

- **Now**: the tall form's glyph stops at the family's 104dp, and what it cannot use now goes
  to the number — from 34sp up to the text card's 56, never wider than the words' column holds.
  The reference two-by-two is unchanged (its glyph is 69dp, under the ceiling), and the glyph
  never shrinks for the number: it takes only the surplus.
- **Today**: the hero glyph has a ceiling of its own, **80dp**, because it stands in a row beside
  the words and every dp it grew came out of the sentence — on a three-row card the 104dp glyph
  squeezed «Ombrello verso le 20:00» to «Ombrello / verso le 20:…» with a hundred dp of air under
  it. 80 is the Now card's rule read off this row: the drawing never outgrows the block beside
  it (74dp of number, place and leading). And from three rows the card carries **the days** under
  the hours — name, drawing, high, low — in the same grid as the hours, today first, paid last
  and only whole (the same switch as the text card's «Più tardi»).
- **Sky** and **Arc** already spent their height on more moments, more agenda and the week, and
  keep their layouts.

**A widget's settings show the widget** (23 set 2026). Every card's configuration screen
opens on the card itself — not a Compose lookalike, which is what the arc card's screen had
until the same day, but the Glance composition the launcher runs (each receiver's
`*WidgetContent`), composed to `RemoteViews` with
`GlanceRemoteViews` and inflated with `RemoteViews.apply`, which is what a launcher does with
them. It sits on a wallpaper made of the reader's own containers, so a see-through card shows
it is see-through; it starts at the size the card really has on the home screen when the
launcher has said it, and chips below it show the other grants, each with one line saying
what that form carries. That is where a reader learns the card re-lays itself out as it is
resized — the home screen only ever shows one size. The preview swallows touches (the card's
own tap opens the app) and is one picture to a screen reader.

**A widget may measure its own text, and where two blocks share a row it must** (20 set
2026). Glance cannot measure text, which is why the Now card's wide row split its slack in
half: 118dp to the number and the place, 118 to the sentence. On a four-cell card that
printed «Cavenago di Brianza» as «Cavenago di Bri…» next to a column holding the word
«Sereno», 47dp of ink in 118dp of room. The measuring happens where it can — a `Paint` in
the app's process, at the size and weight the `Text` will get, in `Typeface.DEFAULT`, which
IS the face a widget is drawn in (a card is inflated by the launcher from `RemoteViews` and
never sees the app's bundled font: §5's own point about the widgets' scale, read the other
way). The rule that split then follows, in this order: the sentence keeps its measured
one-line width, capped at the even share, so a long sentence is never squeezed and the card
falls back to the layout it already had; the words take what the place line needs, never
below their own minimum, because the temperature lives in that column too; and the words
stop at whatever the sentence kept. Nothing ever comes out smaller than the even split, so
no card loses a dp it has today — the only space that moves is space one column was holding
and not using. A launcher whose system font differs from the one apps get measures a few
percent off ours, so every caller carries 4dp of slack and nothing here is a bound: a name
wider than measured ellipsises exactly as it did before.

**The Now card's one-row forms are the text card's, with the glyph in front of the number**
(15 nov 2026, committente: «lo vorrei proprio uguale nel layout, compreso la parte
tipografia»; **until 11 dic 2026**, when the drawing became the row's height and the place went
under the number: «The one-row Now card», below. This paragraph and the three after it are the
text card's still, and the Now card's history). The measuring above no longer runs on the Now card and the Today card's hero:
both lay their row out with the text card's numbers (`textLeadingColumn`, the number sized
to the height by `textRowHeroSp`'s budget, the far edge filled by `textRowPlan`), the place
on top at 16sp, under it the glyph and the Bold number on one line, the day's high and low
with their ↑ ↓ marks. The glyph stands in front of the number, its ink from under the place
to the number's baseline (42.0dp beside 29.0sp on the reference 85dp row since the evening of
8 dic 2026, below; until then the number's own line box: 38.3 beside 29.0 that morning, 43.9
beside 33.2 from 7 dic, 51.9 beside 39.3 before), so it takes no width from the place's column
and no height from the row: «Cavenago di Brianza» prints whole on the four-by-one, where the full-height glyph had
cut it to «Cavenago di Bri…». The card's leading inset is the glyph's 4dp, and every line of
words pays 10 back, so the place's first letter stands on the words' 14dp edge. **The glyph
stands 6dp further in than the inset** (`NowGlyphShift`, 16 nov 2026, committente, with the
card beside the family's: the drawing read as too close to the edge). The inset counts on
the margin a drawing keeps inside its box, which is a share of the box (9.2% for a cloud,
15.5% for the sun, measured on the shipped drawings), and on the 52dp glyph a cloud's ink
stood 8.8dp from the card's edge, under a place that starts at 14 and beside a ring that
inks its box to the edge at 14. With five, a cloud's ink was at 13.8dp, the snow's at 13.3
and the sun's at 17; on the 44dp glyph of 7 dic 2026 five left the cloud's at 13, and six put it
at 14.0, the snow's at 13.6 and the sun's at 16.8. One number for every drawing, so the temperature does not step
sideways when the weather changes; it comes out of the number's line, which has it to spare
on every one-row card of a launcher's 82dp row. **Five since 11 Dec 2026**, the same rule on
the app's own drawings, whose margins are wider (12.3% for the cloud, 20.1% for the sun alone,
§13.1): the cloud's ink at 14.2dp on the 42dp glyph, where six left it at 15.2. The one difference from the text card is the warning, a coloured chip here as on every
card with a drawing, budgeted at its own box. The second arrangement (glyph at the far edge)
went the same day.

**A one-row card's place stands at the family's top inset** (`RowPlaceTop`, 7 dic 2026,
committente, with the four-by-one over the family's cards on the home screen: «fare in modo che
il margine superiore sia uguale a quello delle app gemelle»). Every card of the family writes its
label from the top of the words' 14dp inset, and a home screen reads those labels as one line; a
one-row card centred its place and its number as one block in the snug 6dp, so its place stood
~6dp higher than the labels beside it. The place now stands at 14dp, at the top of the leading
column, and the number is centred in what is left with the snug 6dp of air under it (`RowLeading`;
the number's budget keeps the place's room, `rowPlaceRoom`: the 8dp down to the inset and the
place's line). The place is in the column's flow, never drawn over the number: drawn over it, it was
read last by TalkBack, because Android hands a card's views to a screen reader by where they
stand and, at a tie, the taller first (review, 7 dic 2026, `WidgetReadingOrderTest`). On the hours'
card the hero row is its content's height and the column with it: a column stretched to the row
makes Glance stretch the row to the card. **The number pays the 8dp**: 33.2sp on the reference 85dp row, about
the family's 34, with its glyph at 43.9dp, and its baseline where it was, ~16dp over the card's
bottom edge, where the family's last lines stand. The Now card, the text card and the Today card's
hero row all take it (the Today card keeps 30sp, `TodayHeroKeepSp`, a keep it can draw). Two
consequences follow and are written with it: a stale one-row card has a floor of its own
(`TextHeroStaleFloor`, 21sp: at 26 its column outgrew the card at font scale 1.15 and cut the
marker), and the text card's optional glyph is the number's line whole or nothing, the Now card's
rule (at 48dp or more, as it was, it would have left every one-row card). Laying the place's line
box over the number's to keep the 39sp was measured the same day and dropped: a place's
descenders came within a dp of the sun's rays, and «Bergamo» touched its own glyph.

**A one-row card's bottom margin is its top one** (`rowMargin`, 8 dic 2026, committente, with the
four-by-one under another weather card on his home screen: «il margine basso sia uguale a quello
alto in modo da avere simmetria… Il margine superiore deve rimanere uguale a ora»). The top
margin is the space over the place's capitals: the 14dp inset and the part of the place's line box
above a capital, 19.4dp in Roboto, 19.5 measured on his phone. The number's baseline now stands
the same distance over the card's bottom, where it stood ~16 (`rowHeroLine`, `rowAir`): the
capitals at the top and the figures at the bottom are where the eye measures a block of words. The
baseline and not the glyph, because the drawings end at different heights (a sun's rays, a
cloud's flat foot, the drops under it) and a margin measured on one would move with the weather;
the glyph mirror was measured the same day and left the number 25.4sp at 85dp, under the floor. The
block hangs from the bottom (`RowLeading`'s air), so where the number is at its ceiling the more
goes between the place and the number. **The number pays again**: 29.0sp on the reference 85dp
row (38.3dp glyph), 26.2 on the 82dp row two launchers grant, 39.5 on his 96dp row. Old data keeps
the fresh card's air and pays its marker out of the number, so the block's foot does not move when
the data ages. **Measured in the phone's face** (`RowFace`, `widgetRowFace`): the line box over and
under the baseline and the capital are read from the system font, as the descent already was,
because Roboto's estimate put the number 1.6dp low on his phone, a margin out of true; the tests
draw the card and measure the two margins within half a dp (`WidgetRowMarginsTest`). Only the
one-row cards: the hours' card's hero has the hours under it and no bottom edge to mirror, and
keeps its number (33.2sp, `cardBottom = false`); the Now card's form is decided on that same
budget, so three cells stay the place and the number. The text card's optional glyph follows its
own rule into the air the smaller number leaves, and three cells now draw it.

**A one-row card's number stops at the family's hero, and its glyph takes the height under the
place** (`NowRowHeroMax`, `nowRowGlyphSize`, 8 dic 2026, committente, with the four-by-one over the
family's cards: «la temperatura attuale mi sembra troppo grande da soffocare l'icona del meteo»).
Measured on his screenshot (read then as 398 × 96dp; see «His card, re-measured» below): the
number at ~39.5sp, its «6» 29dp tall, the sun's ink ~35dp, 1.2 times the figures; the family's big
numbers beside it at 34sp. The number on the Now
card's one-row forms now stops at the family's hero (`WidgetType.Hero`, 34sp), and the glyph is
the band between the place's line and the baseline: its ink's top 3dp under the place's line
(`NowGlyphPlaceAir`), its foot 1.5dp under the baseline (`NowGlyphBaselineDrop`, where a drawing's
foot reads as standing on the line), sized by the drawings' ink, 69% of the box from 15.5% to
84.5%. On his row 57.9dp beside 34sp (52.1 beside 39.5 would have been the same rule on the old
number), the ink 1.65 times the figures' height; on the reference 85dp row 42.0 beside 29.0, where
the height already set the number and only the glyph grows. Capped by the line's width (two cells
of a 101dp row: 55.6) and by the column's foot, and **never smaller than the number's line box**:
where the band is shorter (old data on a low row, a large font scale) the glyph is that line,
centred on it, as before. The text card is not touched: its icon is optional and its rule is that
switching it on never changes a word or a number (20 set 2026), so its number keeps its 44sp
ceiling. The hours' card's hero takes the same rule over its number's line (48.4dp, from 43.9).

**The band sizes the glyph; the figures centre it** (`nowRowGlyphBottom`, 8 dic 2026, the same
evening, committente, on six screenshots of his four-by-one: «sembra un po' sfalsato verso il
basso»). Placed as it was sized, its foot on the baseline, the drawing put all its extra height
above the figures: on his 96dp row its middle stood 10 to 11 px (~4.5dp) over the figures' on
all six cards, and a cloud, whose ink ends at 75% of its box and not at the sun's 84.5%, had its
foot 6 px over the baseline: neither on the figures' ground nor centred on them. The box is now
centred on the figures (its middle half a capital over the baseline), never lower than the
column's foot; its size does not change. The shipped drawings keep their body at the middle of
their box (sun, sun with clouds, clear night, cloud, overcast: 0.50), so the glyph does not move
with the weather, and drops, flakes and fog hang under it like a descender. **The number does
not move**, which was what was first asked: with a two-line sentence its baseline is the day's
range's on the far edge to the pixel (four cards of six), and it is the bottom margin that
mirrors the top one; 4dp up would have broken both. On the reference row the box goes 2.7dp
down, the sun's rays end 4.2dp under the baseline and 15.2 over the card's edge, their top 5.7dp
under the place's line (it was 3); on his row 6.4dp down. Where the column's foot stops it (the
hours' card, whose column ends at the number's descent; a one-row card from about 100dp up) the
box sits on that foot, its middle a little over the figures'.

**The one-row Now card is the drawing the row's height, with the number over the place beside
it** (`nowRowGlyphBox`, `nowRowBlock`, `nowRowLeading`, 11 dic 2026, committente, on his
four-by-one: «mettere l'icona a sinistra a tutta grandezza senza la scritta della località
sopra… a destra dell'icona in basso la località… sopra la località allineato a sinistra… la
temperatura corrente nella dimensione come è ora… i testi a destra del widget li lascerei così
come sono»). It changes his decisions of 15 nov and of 8 dic 2026 above for the Now card's
one-row forms and the hours' card's hero; the text card keeps every rule above. A place over
the row kept the drawing to what was left under it, the smallest sky on a home screen whose
other cards draw theirs the height of the card. Four sketches on a 398 × 96dp card (taken then for
his; below), his own request among them; he chose the fourth. Measured:

- **The drawing** is a box the row's height less the card's 14dp above and below, centred on the
  row: 57dp on the reference 85dp row (42.0 until then), 68 on a wider phone's 96 (57.9), 54 on a launcher's
  82, 73 on the other launcher's 101. The box and not the ink, which ends at a different height
  on every drawing. **Its box stands 6dp from the card's edge** (`NowGlyphShift`, two after the
  4dp inset): he asked for the side margin to be the one above and below, and read on the box
  that puts a cloud's ink 21 to 22.4dp from the edge and takes 8dp from the words for a margin
  nobody sees; with the box at 6 the ink stands on the words' 14 (a cloud's at 13.0dp on the
  reference row and 14.4 on the 96dp one, the sun's at 17.5 and 19.7). Never wider than leaves the
  widest number its line: on two cells of a row taller than 89dp it is 59.6dp beside 34sp.
- **The number and the place** stand beside it, left aligned, between the row's two margins
  (`rowMargin`, 19.4dp): the number's capitals as far under the card's top as the place's
  baseline over its bottom, so the card's ink is still centred as on 8 dic. The number takes
  what the height leaves once the place's line and 4dp of air are paid (`NowRowLineAir`), up to
  the family's 34sp: 29.07sp on the reference row and 26.02 on the 82dp one, where the place
  over the row left 29.05 and 26.19, and 34 on his. **The place is 13sp**
  (`NowRowPlaceSp`, the scale's Label), Regular in the strong ink: beside the drawing the words
  have 302dp on his card and 255 on the reference one, and «Cavenago di Brianza» with its pin
  is 165dp at 16sp and 135 at 13, so at 16 the sentence was left 125dp on his card and 78 on
  the reference one, under its narrowest column; at 13 it has 151 and 104.
- **The far edge keeps the width it had** wherever the place leaves it: the column of the
  number and the place is as wide as the place's line, measured in the phone's face with its
  pin and the family's 4dp of slack (`placeLineWidth`), never under the widest number and never
  under what leaves the sentence the text card's measure (132dp on the reference card, 174 on
  his). A name and its pin up to 107dp change nothing on the far edge; a longer one takes from
  the sentence down to its 104dp minimum and is cut after that. His own leaves the sentence
  151dp on his card and stands whole, to the dp, on the reference one. The row measures again,
  as it did until 15 nov (the first paragraph of this group); the form and the plan of the far
  edge's lines stay the grant's.
- **The form**: a row has a far edge where the words beside the drawing hold the sentence's
  104dp and still leave the number and a name 96 (`nowRowIsWide`): 297dp on the reference row,
  so four cells on every grid measured (320dp on a 101dp row with 7 to spare) and never three.
- **Old data's marker stands under the place** and the number pays for it, down to its 21sp
  floor: on the reference row the three lines are 3.1dp taller than the card between its
  margins, which give half each (17.8dp); on his row the number is 24.9sp between whole
  margins. Beside the drawing two cells leave the marker 74dp, so it says what fits
  (`markerTextFitting`): the whole line, or the age alone in its short form («8 h fa»), never
  a line cut on its number. The drawing does not change with the age of the data.
- **A screen reader hears the number, then the place**, then the far edge: the card is read
  as it is written, the order the two-row Now card has always had. It changes the review of
  7 dic 2026 for this card (the place first), which holds on the text card
  (`WidgetReadingOrderTest`).
- **The hours' card's hero is the same row** between its snug insets: at the band's 73dp
  ceiling the drawing is 57dp and the number 29.1sp, where it kept 33.2 beside 48.4dp. Its
  budget is not touched (`todayHeroTextHeight`, 68.7dp): the new row at the number's floor asks
  for 66.0, so every card that drew its rain row or its days still does.
- **Drawn and measured** (`WidgetRowMarginsTest`): the box between the insets and 6dp in, the
  number after the 8dp gap, the two margins within a dp of each other and of `rowMargin`. A dp
  where the text card holds half: at the tests' density a pixel is half a dp, and a line box
  ends a whole pixel under its baseline (8px at the place's 26, where the face says 7.05).

The picker's preview (`widget_now_preview.xml`) is redrawn in this form.

**The place is the card's label** (7 dic 2026, committente, the same day: «scrivere in bianco
pieno il nome della località»). Every card of the family writes a label at its top in the strong
ink, and a home screen reads them as one voice; Chiaro's place, the first words on its cards, was
16sp Regular in the quiet ink, white at 75% on a colour, and read grey and thin beside them. It is
now in the strong ink (`PlaceLine`) on every card where it stands at the top: the Now card's row,
the text card's every form, the Today card's hero row, as the window card already wrote it.
**Regular, not the family's Medium** (`PlaceWeight`, 8 dic 2026, committente: «valuta anche tu se
forse è meglio tornare ad uno stile di testo un po' meno "vistoso" per la località»). It was Medium
for a day («metti in Medium anche il nome»), the weight the family's labels are written in; but
those labels stand alone at their cards' tops, and this one has the day's sentence beside it in the
same 16sp, Medium and in the same ink. Two lines in one type on one row ask to be read at once, and
on his phone the name read as loud as the sentence the card is for. Regular keeps the strong ink
and the top line, and gives the row its order: the number Bold, the sentence Medium, the place
Regular. The window card keeps its Medium: its place is a caption over a picture, with no sentence
in its type beside it.

**The place's column grows past the reference card** (`TextPlaceColumnRoomy`, 8 dic 2026, the same
day: «se c'è anche l'icona del GPS la scritta "Cavenago di Brianza" viene troncata»). 168dp
(`TextPlaceColumnIdeal`) holds the name with the position's pin with 3dp to spare in Roboto, the
face it was measured in; a face a few percent wider cuts it on its last letters on a 398dp
four-by-one (his phone's, it was thought then; below). A card wider than the reference now gives the
place the next 16dp before the sentence takes the rest: the reference four-cell card is unchanged
(168 against 132), a 398dp card has 184 against 174, and the name stands whole with 19dp to spare.

**His card, re-measured** (14 Dec 2026). The «398 × 96dp» above was his screenshot read at 2.36
px/dp, a density guessed from the size of its text. Read with the app's own marks that do not move
with the text (the tab's 56 × 32dp pill, 156 × 89px; the hours' 42dp cells, 118px apart), his phone
is 2.8125 px/dp, 384dp wide, and his four-by-one is **~334 × 81dp**, the reference card's class.
His text is ~84% of the default size (the place, the sentence and the number's height agree), which
is what made a lower density look right: 2.8125 × 0.84 ≈ 2.36. So what was measured on his
screenshot in sp holds, and what was measured in dp (the card, its margins, its drawing) is 0.84 of
what is written; the rules stand, measured on cards of every size. The 398 × 96dp card stays in the
tests as a wider phone's (`NowWidgetLayoutTest`, `WidgetRowMarginsTest`), and his own is there too.

**A hero temperature is Bold** (20 set 2026, committente, with the cards side by side on
the home screen). It was the text widget's own weight for a day, on the argument that a
card with no drawing needs all three of size, weight and ink at its top rank; beside it the
Now and Today cards' 34sp Medium read as one more fact rather than as the thing the card is
for. The rule is the household's now and it names the *hero*, not the quantity: Now, Today
and the text card set the current temperature Bold, and the arc card does not, because
there the hero is the drawing and the number is one line of the strip beside it. The Today
strip's own hours stay Regular for the same reason — seven bold figures under a bold hero
is two heroes. The re-measure the change owes: Bold costs +2.3% of Medium's advance in
Google Sans and +2.0% in Inter over «−12°», ~1.5dp at 34sp, which the Now card's 66dp
number column absorbs (`TemperatureColumnMin`).

**The hero's degree is a ring a third of the figures' height** (`DegreeRingShare`, `HeroFigure`,
8 dic 2026, committente: «il pallino indicativo dei gradi nella temperatura attuale mi sembra
grande… sembra un po' massiccio»). A widget is set in the phone's face, and on his phone its «°»
stood at 48% of the figures' height with a stroke of 11px against the «6»'s 14: a second figure in
miniature. The launcher's own weather card beside it draws 38%, Google Sans 34%. The figures are
now a text and the degree a drawn ring after them, on every card's hero (the Now card, the text
card, the Today card's hero row): its top on the figures' top, 36% of their height, its stroke a
quarter of its width, 4% of an em of air before it (`DegreeRingGapEm`), tinted with the figures'
ink. A ring and not the font's sign in a lighter weight, because only a drawing stands at the same
place and the same proportion on every phone; it is placed by the phone's own bold face, measured at
1000px (`widgetHeroFace`: at 100px an «H» reads in whole pixels, 0.72em where Roboto's is 0.711).
A screen reader hears the figures' description, the whole temperature («6°»), and nothing from
the ring. The figures stay Bold: the lighter number he asked about would have stood thinner than
the family's 34sp Bold numbers on the same screen (stroke over height, measured on his screenshot:
0.21 here and on the family's cards, 0.17 on the launcher's). Only the hero: at 16sp the font's
own sign is in proportion (the day's high and low, the hours). `WidgetRowMarginsTest` draws the
cards and measures the ring's top and side on the real views, to a pixel.

**The day's high and low are sorted by their marks where they have them** (20 set 2026).
`DayRange` has two dresses and they no longer share an emphasis: with ↑ and ↓ in front of
the figures both halves are set alike — same size, same weight, same ink, marks tinted with
it — because §2.3's rule holds at this scale too, the mark carries the meaning and the ink
only seconds it. Dimming the low there was saying it twice and charging the low a figure's
worth of presence for it: on the device it simply read as the smaller number. With the
slash (the Today card, whose 113dp column will not take the marks) there is no mark to
carry it, so there the ink stays the thing that sorts the pair: high first and strong, low
after it and dimmed, which is the week rows' own emphasis.

**From sunset the pair is the night's and tomorrow's, in words** (13 and 14 Dec 2026, the
committente, on his four-by-one at 23:28: «Gelo stanotte, −1°» over «↑10° ↓−2°», two lows and
neither named). It follows the hero's line, which has said «Stanotte −1° · domani 8°» from
sunset to midnight since 7 Dec 2026 (`Tonight`): `cardPair` gives every card that draws the pair
tonight's low and tomorrow's high. **By day the marks; in the evening the words**, because ↑ and ↓
under a place read as the day's high and low in every weather app, and the evening's figures are
not those: «la chiarezza delle informazioni deve essere nel punto dove sono presenti le
informazioni stesse, non altrove» (the committente, 14 Dec 2026; for a day the switch's note in
the settings was the only place that said it). `eveningPairText` takes the longest of three forms
that fits the column the card measures its sentence in, at the reader's font scale with
`RowFitSlack`, measured at 16sp Medium:

| form | width | where it fits |
|---|---|---|
| «Stanotte −1° · domani 8°» (the hero's line) | 171dp, 185 at «−12° · −3°» | a four-by-one from ~412dp, every tablet's |
| «Notte −1° · domani 8°» | 149, 163 | from ~380dp (169–174 of column at 398); his ~334dp card with his smaller text, at the limit (122 for 117 + 4) |
| «Stanotte −1°» | 85, 94 | the reference four-by-one (340dp, 111–132), a two-by-two |

The last drops tomorrow's high: in the evening the night's low is the figure to act on, the high
comes back at midnight as the day's, and one figure with its name is clearer than two without.
The switch is «Massima e minima» (it was «… di oggi»), and its note says when they are whose. The
cards repaint at sunset and at midnight on the alarm that already repaints them when their
sentence changes (`WidgetData.sentenceChanges`). Drawn on the reference cards at 340, 380, 398, 412
and 600dp, «In parole» at one, two and three cells, the hours' card: each line whole.

**A number in a card's sentence says what it is, or is not there** (13 Dec 2026). The brief
register had dropped the noun with the hour: «Gelo stanotte, −1°», «Domani caldo, 33°» (a
feels-like, over a pair whose high was 28°). It says «Gelo stanotte, minima −1°», «Domani caldo,
percepiti 33°», «Caldo, percepiti 34° verso le 15:00». A card whose evening pair prints that low
says «Gelo stanotte», as the hero does over its own line. Where the named number would be cut
(`cardSentence`: the lines the card's plan gives against the lines the text needs at its
measure), the sentence goes without it, «Gelo stanotte», «Domani caldo», «Caldo verso le 15:00»:
the number goes, never the noun. Drawn on the reference cards: the two-by-two «A colpo d'occhio»
keeps «Gelo stanotte, minima −1°» on its two lines and says «Caldo verso le 15:00».

**Air around a drawing is a wrapper, never the drawing's own padding.** Glance's `padding`
is `RemoteViews.setViewPadding` on the same view its size lands on, and an `Image` scales
its provider to fit what is left, so `padding(start = 8, end = 2).size(16)` is a **6dp**
drawing rather than a 16dp one with air beside it. That is what made the day's low mark
read smaller than the high one — it was the half carrying the 8dp that separates the pair,
and it drew at 43% of its neighbour at the same nominal size, through two device passes
where the symptom looked like colour. The pin before a place name and the gap over a
warning chip already used a `Spacer` and a wrapper `Box` and say why in their own words;
`WidgetGlyphBoxTest` now holds it for every drawing in the widgets. A padded container of
a fixed WIDTH is a different thing and a correct one — a layout's padding comes out of its
children, not out of a bitmap.

Two **marks** sit inline with that type and do not break it (19 set 2026): the position pin
in front of a place the phone is standing in, and `ic_range_high`/`ic_range_low` before the
day's high and low — drawn rather than the characters ↑ and ↓, at the verdict marks' 2.4-of-24
weight, for the reason §13.1 gives about ✓ and ✗. A mark at the size of its own line, in
that line's ink, is punctuation; the card still carries no picture. What the card does not
carry at all is the next hours as figures: it had them on a tall form for a day, and on a
device they read as a second widget stapled under the first — the card that exists for the
hours is the Today widget.

---

## 6. Shape, elevation, spacing

**Shape** — Material's scale, assigned once:

| Component | Shape |
|---|---|
| canvas (bottom corners) | square: the sky has no corners; the page's sheet over it, 28dp top corners |
| a card that stands alone (the next moment, Alerts' answer, the guide's and the notifications' notices) | `CardCorner`, 28dp (Material's `extraLarge`) |
| a group's segments, and the details grid's tiles (`gridSegmentShape`) | `GroupCorner` 20dp outside, `GroupInnerCorner` 4dp where two meet, 2dp apart |
| a smaller card a 28 would make a pill: a tile standing alone, a banner of one statement (warning, error), the open day of the week | `GroupCorner`, 20dp |
| sheets, the compass' panels | large, 16dp |
| a ripple's own shape (the place target, a week row), skeleton blocks | medium, 12dp |
| chips, buttons, FAB | full |
| ribbon, bars, sparkline ends | 4dp round caps |

**Three card corners, written once** (`ui/theme/Shape.kt`, review of Today, 15 ott 2026).
The Sky's review gave the app its 28dp cards and its 20/4 segments as private constants of
the screens that drew them first, and Alerts followed; Today kept Material's 12 for its tiles
and banners, so beside the other two tabs it read as cut from older paper. The corners are
now named in the theme and every screen asks for them by name.

**Elevation**: tonal, not shadow. Hierarchy comes from `surface` →
`surfaceContainerLow` → `surfaceContainer` → `surfaceContainerHigh`. Shadow is permitted
at level 1 on scrolled app bars and at level 3 on the FAB, and nowhere else. The series'
distaste for fake depth survives the reskin as restraint rather than prohibition. (No screen
has a FAB since 12 nov 2026: the Sky's went into its section's title with Fase 16.2 and
Alerts' with its review, §8.9b. The rule stands for the day one comes back.)

**Spacing**: an 8dp grid with a 4dp sub-unit. Screen margin 16dp; card padding 16dp; gap
between cards 12dp; gap between sections 24dp; touch targets never below 48dp.

A **section header** costs 16dp above and 4dp below (`SectionTop`/`SectionBottom` in
`ui/theme/Shape.kt`); a **group header** inside a section costs 12dp above. The numbers are
written down because they grew apart before anyone compared them: three different values
across five screens (device review, 4 set).

Those are what the header **spends**, not what the eye sees — the neighbour adds its own,
and the neighbour is not the same everywhere:

- next to one of the app's own rows (8dp of vertical padding), 16 + 8 is the 24dp above
  and 4 + 8 the 12dp below;
- Today's list spaces nothing of its own since 15 ott 2026 (§8.0): its title asks for the
  whole 24 over it and 12 under it, and a notice asks for 12 over it;
- the **first** title on Today's paper, «Prossime ore» right under the sky, asks for 12
  (review of 12 ott 2026): the sheet's 24dp lip is already above it, and a section's whole
  24 more stood the sky and the hours apart over empty paper. With the freshness chip, a
  warning banner or the guide card between them it takes its 24;
- **Alerts' list spaces nothing of its own either** since its review of 12 nov 2026 (§8.9b):
  its titles are Today's (`SectionTitle`), 24 over and 12 under, and its groups add no air.
  It had kept `SectionTop`/`SectionBottom` from the day its rows were Material's, with 4dp
  around each group, and on the page that came out as 20 between sections and 8 under a
  title;
- **the Sky's titles are Today's too** since 16 nov 2026: it was the last page with a copy of
  its own (`SkySectionTitle`, 16 over and 4 under), which beside its segments came out as 17
  over «In arrivo» and 5 under it. The first day's heading under «I prossimi momenti» stands
  on the title's own 12 and adds none; a later day keeps its 8 over it
  (`SkyMomentsRowsTest`);
- next to a Material `ListItem` — the
  Settings rows — the gap is Material's, not ours: `ListItem` brings its own padding and a
  minimum height that centres its text, so the air under a header there is at least 12dp
  and usually a little more.

That last case is **deliberate and stays**. A list built out of `ListItem` looks right
because it follows the platform, and shaving 2dp off a component to match a number in this
document would be the design system arguing with Material over something no reader can
see. What the document asks for is one header cost everywhere, which is what the three
constants give.

The same holds for what Material 3 1.5 changed in the item (11 dic 2026, when the app left
the overload that 1.5 deprecates): 12dp and not 16 between the drawing in front and the text
and before what stands at the end, 10dp over and under every row (it was 8 for a row of one
or two lines, where it counts only once the content is taller than the row's minimum, and 12
for a row of three), and a button at the end laid out at its own 40dp, whose touch is still
48dp wide (`RecentSearchRowTest`). They are the platform's and they stay. **One thing is ours: the
corners are square** (`rowShapes()`). The item now rounds its container by the theme's
extra-small corner, 4dp; this app's rows are bands as wide as what holds them, one against
the next, and rounded they showed the ground behind in a notch at each end of every seam,
and under a saved place the red that waits behind a swipe at the row's four corners (drawn
before and after that day). **On a sheet a row is on the sheet's ground, or it is a segment** (25 dic
2026): Material gives a list item `surface`, the page's colour, and the catalog of the Sky and the
saved places stood as a white block on the tinted sheet, square, under a position row of a third
colour. The catalog's rows have no ground of their own; the places, the recents and the search's
answers are segments (§8.0's corners and 2dp) at `surfaceContainerHigh`, a step over the pages'
because the sheet is a step over the page, and the red is drawn only while a row is moving.

**Density**: on a 6.1" phone at default font size, the canvas, the headline sentence and
the first hours of the strip are above the fold. That is the layout's acceptance test.

---

## 7. Motion

Material 3 Expressive's spring physics, from `MaterialTheme.motionScheme`:

| Kind | Spec | Used for |
|---|---|---|
| spatial default | spring(damping 0.8, stiffness 380) | anything that moves or resizes |
| spatial fast | spring(damping 0.9, stiffness 800) | chips, toggles, small state |
| effects | spring(damping 1.0, stiffness 1600) | color, alpha, elevation |

A week row opens in place inside its own segment (§8.5b, since the day sheet left): the
segment's ground on the effects spring, its content on the spatial one; predictive back everywhere (`enableOnBackInvokedCallback`, the navigation's own
predictive pop, Material's sheets);
the pager between places moves the canvas with it, so switching city looks like turning to
another sky. **Reduced motion collapses every one of these to a 100 ms fade**, and the
canvas freezes (§3.5) and the weather icons stop (§7.1). No animation ever gates
information: a reader who disables motion sees the same content at the same moment.

**How the app knows** (Fase 9): Android has no `prefers-reduced-motion` of its own.
Accessibility → Remove animations and Developer options → Animator duration scale both
write `Settings.Global.ANIMATOR_DURATION_SCALE`, and zero is the answer — the same number
the platform's own animators read, so this is the API and not a way around a missing one.
`ChiaroTheme` reads it, watches it (the toggle lives outside the app, so a value read once
at start-up would be wrong for exactly the reader it is for) and publishes
`LocalReducedMotion`.

The app moves in these places and all of them ask (one is §7.1's icons): the week row's hour
strip opens with `ChiaroMotion.enter/exit`, the pager `scrollToPage`s instead of animating, the
rule editor's dry-run answer jumps into view instead of scrolling to it, and the hero's figure
stays on the sky with the rest of the hero, and the bar's number fades in (§8.1e, the same since 18 ott 2026 with the setting off). The rain chart that drew itself in
went with the chart (15 ott 2026). Until that pass
`ChiaroMotion.reducedMotionFadeMillis` was a constant nothing consulted, which is the
shape a design rule takes when it is only written down: true in this file, absent from
the APK. The canvas asks too since 15 ott 2026 (§3.5): under reduced motion its scene is one
still frame, the clouds where they stood.

**Between pages** (22 set 2026, Navigation 3). The shell's pages move with Saldo's
transition, value for value, because the committente asked for exactly that one: 300 ms
with `FastOutSlowInEasing`, the incoming page sliding a sixth of the width and fading in
while the outgoing one slides a sixth the other way and fades out. A push is the forward
direction; a pop, and a predictive back, is its reverse. A tab switch animates too, the
way `NavDisplay` reads it: away from Today it is a push, back to Today a pop, and between
two other tabs a push. The bottom bar slides down under a page that covers it (Settings,
the guide) and back up after, in the same 300 ms.

It is a tween, the one place the app does not use a spring, and on purpose: a predictive
back *seeks* the pop with the finger, and a seek needs a curve of known length to lay the
gesture's progress on. Reduced motion collapses it, and the bar's slide, to the 100 ms
fade like everything else. At Today's root back belongs to the system
(`enableOnBackInvokedCallback`), whose own gesture shows the home screen behind the app.

### 7.1 The weather moves

**The sky moves; the icons do not.** The canvas' clouds drift with the wind, its stars twinkle,
its rain and snow fall (15 ott 2026, §3.5, §3.9). The weather icons are still drawings since
11 Dec 2026, when the family became the app's own (§13.1): the committente asked for it without
animation for now. From 7 set 2026 to that day the conditions were the animated drawings of the
family before, each an `AnimatedVectorDrawable` in an `ImageView` over its still twin, under a
switch of their own, «Animated icons». The switch left with them. What that machinery was (the
twin, the hiding while a page scrolls, the conversion of the source's animation, the tests that
held it) is this section in the file's history before that date, for the day motion comes back.

**Under a switch of its own** (committente, 10 nov 2026): **Settings → Appearance → Animated
sky**, on as shipped, for Today's canvas and the Sky's, which are one shader: a shader over the
whole canvas fifteen or thirty times a second (§3.5), the one moving thing on the screen, whose
figure on a phone is still the open check of that section. The switch is where a reader on an
older phone holds the sky still. Off, the canvas is one still frame of the same sky, drawn again
when the sky changes, and the ribbon dragged through the hours (§4) still shows each hour's sky,
without the glide between them.

The switch is half the answer. The sky also holds still when the system asks for less motion,
the same `ANIMATOR_DURATION_SCALE` every other animation in the app reads (§7), so «Remove
animations» stops the weather too; and under battery saver, because the sky is the one moving
thing on the screen that costs a shader a frame.

**The sky holds still while the page moves** (9 set 2026 for the icons of that day, the sky's
rule since 15 ott 2026). For as long as a scroll is in progress, Today's list, a strip of hours
or the pager between places (`LocalMotionPaused`), the canvas draws no new frame, so the frames
of the scroll are the scroll's alone. The local flows down, so a strip dragged sideways could
only speak for itself: a nested scroller reports its scroll to the page (`PageScrolls`,
`ReportScrolling`), and the page holds its sky still while the list, the pager or any strip on
it moves. `PageScrollsTest` holds it, including a strip that leaves mid-fling.

**Not while the ribbon is dragged** (committente, 10 nov 2026). A finger on the hero's ribbon
walks the hours ahead (§4), and the canvas is redrawn at every frame of its glide (§3.5): the
sky is the thing the finger moves.

**A widget's sky is a picture**: the card's bitmap, drawn when the widget is (§2.8).

---

## 8. The component kit

Each entry is the contract; the Compose signatures land in Fase 1.

**8.0 Sections and containers** (15 ott 2026, the second review of Today). One grammar for
every list in the app, and the one rule it comes down to: **nothing stands bare on the paper
but a section's title.** A section is a `titleMedium` title on the paper (24dp over it, 12
under it) and its content on a container under it, of one of two kinds:

- **a card**, `CardCorner` (28dp), for a section that is one continuous thing: the tonight
  card, the next moment, Today's hours (§8.3);
- **a group of segments** (`SegmentedGroup`, §8.8), for a section that is a list: each row on
  its own `surfaceContainer` segment, 2dp apart, the group's outer corners 20dp and the inner
  ones 4dp. The Sky's moments, Alerts' rules, Settings, and on Today the rest of the day
  (§8.4), the week (§8.5) and the details grid (§8.6).

Notices (the freshness chip, the error and warning banners, the guide's card) are their own
containers and take 12dp over them. Until this review Today was the tab that did not follow it:
its hours, its agenda and its closed week stood on the paper, only the open day and the
details were contained, and beside Sky and Alerts the page read as cut from older paper. On
Today the list spaces nothing of its own (it spaced every item 12dp apart, which would have
pulled the week's segments into seven cards): each item says the air it needs.

The tonal step is the scheme's own, `surface` → `surfaceContainer`, **1.11:1** in both light
schemes and **1.13:1** in both dark ones (measured on the four schemes' values). It was
reconsidered in this review and kept: on the README's Milan beside the Sky tab the containers
read as containers, the fault was Today's bare sections and not the step, and a stronger one
would have changed every screen to fix one.

**Sheets** (17 ott 2026) are one component, `ChiaroSheet`: Material's bottom sheet with its
content taking only the bottom inset and its height capped at the window less the status bar
and 12dp, the content scrolling inside. Material pads a sheet's content by the part of the
status bar the sheet is under, so a sheet that came to rest inside that band changed its own
height as it moved and bounced until touched (the Places sheet, then the next quarters'
page). `OneSheetTest` fails the build over a `ModalBottomSheet` written anywhere else.

**8.1 SkyCanvas** — the gradient (§3), `heroTemperature`, condition, feels-like, the
headline sentence, the daylight ribbon with its two clock times, the scrim (§3.6). Since the
review of 12 ott 2026 the sentence stands **before** the ribbon, right under the word for the
sky, and the ribbon closes the canvas with **sunrise and sunset** printed under the points of
the band where they fall (`labelSmall`, tabular, in the canvas' one white (§3.6), cleared from semantics because
the ribbon's own description reads the same two times; neither on a day missing one of
them). Until then the band could be read only by somebody who already knew it. On a quiet day
the sentence is the calm one (`HeadlineEngine.calm`): the next day with something falling, or
the forecast's dry length from three days, and today's high while it is ahead (the first hour
that prints it, a degree over now), else tomorrow's range — «Prossima pioggia domenica,
massima 23° verso le 16:00». When today's high is three degrees or more from yesterday's, the
hour gives way to the difference — «massima 26°, 4° più di ieri» (13 ott 2026) — yesterday's
high read off the history, the newest commit of yesterday's date and the `high_c` it wrote for
it: no fetch, no new field, and silence on a phone that did not fetch yesterday. **On the canvas
the peak is its hour alone** (24 Dec 2026, `HeadlineText`'s `highShown`): «più caldo verso le
16:00», because the high stands two lines above it; the difference from yesterday keeps the
figure it is a difference of, and so does the morning summary, which folded prints the high
nowhere else. The sentence's lines are balanced, so an hour never stands alone on the second. Facts the forecast holds, never a filler; the widgets' brief
register leaves a quiet day to their own fallback, the sky right now, but for its turn (9 Dec 2026) and its ground frost (10 Dec 2026), said after that word. **The day's peak divides the
sentence** (committente, 9 Dec 2026): until it, today's news; past it, and past midday (a day that
cools from midnight or never warms has its peak behind from the start), the night's and tomorrow's
(the frost of the night ahead, «stanotte» up to the hour after the dawn, the night the hero's
evening line counts, since 10 Dec 2026; tomorrow's umbrella,
heat and range). The peak is the first hour left that prints the whole day's high (10 Dec 2026):
read on the hours left alone, a warmer evening hour made the day begin again. A quiet morning whose sky still turns
or brings something falling says its turn (today's row of the week) in the dry spell's place,
without the stretch the hero already names: «Quasi sereno dal pomeriggio, massima 8° verso le
13:00» under «Nuvoloso», where «Prossima pioggia domani» used to say the next day first. A card
has no line for the sky's word, so it says that word first and then the turn's one clause,
«Nuvoloso, quasi sereno dal pomeriggio», and so does the morning summary's line; the window, whose
weather line says the word already, gets the clause alone. A turn to the sky of now is none: under
«Quasi sereno» an afternoon «quasi sereno» is not said, and the quiet sentence stays. **At least 280dp plus the status
bar, and taller when its text needs it** (8 set 2026): everything on it is measured in sp
and the block was measured in dp, so at 100% type a two-line sentence left 2dp before the
hero climbed into the place row, and at 115% they overlapped by 30dp. The row's seat and
the hero are the two ends of one column, `SpaceBetween` on a floor rather than two things
aligned to opposite edges of a fixed box. The canvas' own bottom edge is straight (4 set,
kept on review 8 set): it is the ground the page opens on, not a card floating over it.

**The page is a sheet laid on the sky** (design review, 23 set 2026). The canvas used to
end on a ruler line from its darkest band — the bottom scrim at full strength — into the
near-white page, the two most distant colors on the screen touching edge to edge. Now the
page's first **24dp overlap the canvas** with **28dp top corners**, so the sky shows round
them and the darkest strip is under the paper; the lip is inside the 280dp floor, so the
skeleton's block still ends where the canvas does. The bottom scrim reaches its full 0.55
where the lip begins rather than at the canvas' edge, so §3.6 holds for the text exactly
as before. And the sheet **catches the light**: its first 120dp carry the canvas' bottom
stop at 16%, eased into `surface` — warm at sunset, blue at noon, barely there at night.
The glow is drawn by the canvas item past its own bounds, under the transparent items that
follow, and it is spent inside the height of the pinned place row, so when the canvas item
leaves the list the part that leaves with it is already hidden under that row's surface.

**8.1a The hero's three groups** (review of Today, 15 ott 2026). The canvas' text is three
things and is spaced as three: the **now** — the figure (`heroTemperature`), the sky's word at
`titleLarge` with **what the air feels like beside it** when it feels a degree or more off,
«Sereno · percepiti −1°» (at `bodyLarge`, tabular, on the word's baseline; 14 dic 2026, below),
and 4dp under it **the day's figures** at `bodyLarge`, tabular: «Massima 23° · minima 17°»; the
estimate's note 4dp under them (`bodyMedium`) — packed under the
figure, whose own line already leaves air under its digits; the **day's sentence**, 8dp below, at `bodyLarge`; and the **ribbon**,
20dp below that, with its clock times 4dp under it. Until then one 6dp step ran between every
line, and the sentence was `titleLarge` like the word above it: two lines about the day
outweighed one word about now, and the three read as a paragraph. Set as prose, the sentence
reads as one, and the eye takes the screen's order — the number, the word, the day.
The two steps were 12 and 16dp until 17 ott 2026: measured on a phone, that left the sentence
25dp of air under the figures and 26dp over the ribbon (a text line carries its leading on
both sides, the ribbon none), so it floated between the two. At 8 and 20 the air is 17 (word
to figures), 21 (figures to sentence), 30 (sentence to ribbon): each step larger than the one
above it, and the canvas the same height.

**The feels-like is the now's, and stands with the now** (14 dic 2026, the committente: «il
valore percepito messo lì in fondo alla riga potrebbe essere frainteso o non si capisce che è
riferito alla temperatura corrente»). From 15 ott 2026 it closed the day's figures, «Massima 8° ·
minima 1° · percepiti −1°», and from 7 dic, in the evening, «Stanotte −1° · domani 8° · percepiti
−1°» read as tomorrow's. It now stands beside the sky's word, the other thing the hero says about
this moment: the word at `titleLarge`, then « · percepiti −1°» a step down at the figures'
`bodyLarge`, tabular, on the word's baseline (`ConditionLine`). The figures' line is a pair again,
one phrase with its one capital. **Where the two do not fit one line** (`feelsBesideWord`, measured
on the now's own word in the reader's font) the feels-like takes a line of its own under the word,
«Percepiti −1°», never a break inside it. Measured in Inter with «−12°», the widest figure: at the
reader's default size the longest everyday word, «Temporali possibili», asks for about 330dp of
line, so on a phone of 360dp or more (328dp of hero) everything but «Condizioni sconosciute» (375)
stays on one line; at 1.3× text a 384dp phone sends the longest words down («Temporali
possibili», «Pioviggine che gela», «Pioggia possibile», 360–385), and «Sereno», «Coperto», «Quasi
sereno» (250–320) stay up everywhere. English runs longer: «Thunderstorms possible» is 388dp at
1×. Under a dragged hour the word is that hour's and the feels-like, the now's, steps aside
keeping its place, as the estimate's note does. A screen reader hears «Sereno, percepiti −1°».

**The figure is 88sp** (second review, 15 ott 2026; 64sp until then), the size a premium
weather app gives the one number it is opened for, and the day's high and low stand right
under the word: the number a reader looks for after the temperature was in the week's first
row, two screens down. **From sunset to midnight that line says the night and tomorrow**,
«Stanotte 3° · domani 11°» (committente, 7 dic 2026, `Tonight`): by then the high is over and
the low was often the morning's, so it spoke of what had passed. The night's low is the lowest
hour to the one after tomorrow's sunrise, tomorrow's the high its row prints; the sunset is the
hero's own sky turning to night, and where the sun does not set the day's line stays. One line
in one line's place, and the quiet sentence's «Domani tra 3° e 11°» is not said on the hero
while it stands there. At the reader's larger type the figure grows to **130%** and no
further (`heroStyle`, `HeroInBarTest`): at 200% «−12°» would be some 400dp wide on a 360dp
phone, and what a larger type is for, the words, still grows in full. The canvas' floor
grew by what the hero did (280 → 328dp: a 20dp taller line and the figures' 28), so the
skeleton still ends where the canvas does.

**8.1e The figure goes under the bar, and the bar's comes in** (committente, 18 ott 2026). The
temperature rides the canvas like the rest of the hero and scrolls away with the sky; the moment
its middle crosses the bar's bottom edge (`heroUnderBar`, on where the canvas measured it at rest,
arithmetic on the scroll), the bar's still icon and number come in together on the effects
spring's fade and a half-height slide (`CompactNow`), and they leave the same way when the page
is dragged back. **Two states and one line between them**, the same with or without reduced
motion (where the springs are §7's 100 ms fade). One announcement in the bar, the temperature.

Until that day the figure travelled into the bar (15 ott 2026): over 96dp of scroll it shrank to
`titleLarge` and slid into the slot by the gear, a pixel at a time with the finger, drawn in two
inks across the bar's edge. It was taken out because it had no rest between its two ends: a page
left a little scrolled kept the figure halfway, half-shrunk and astride the edge, and those 96dp
were exactly where a reader stops to read the day's range under it, so the halfway was the state
seen most. The continuity it bought is kept by the moment and the place: the bar's number comes in as the
big one goes under, beside the sky's icon where the eye already looks for it.

**8.1c The sun and the moon** (design review, 23 set 2026; drawn by the shader since the review
of the sky, 19 ott 2026) — drawn on the canvas where they
stand, in a band of sky the canvas' column keeps for them between the place row and the hero
(at least 56dp, more when the floor leaves more; the canvas grows by what that costs, because
a hero with no sky in it is a temperature on a gradient). **Across** by compass bearing as
seen facing the noon sun (24 nov 2026, below; the equator until then, which outside the tropics
is the same) — facing south east is left and west right, the scale running from
30° to 330° so a midsummer sunrise in the north-east still lands on screen, and a body behind
the reader coming back across the canvas instead of leaping; facing north the
sides swap — and **up** by altitude, the top of the band at 60°.
A winter sun stays near the middle and a summer one rises and sets near the edges, which is
true. Below the horizon a body is not drawn. The sun is a 22dp disc with a soft halo, white-gold
above the golden hour and reddening below it, veiled (not hidden) by cloud — and under a full
cover without its edge (24 set 2026: the disc fades out with the cloud while the glow keeps
its strength and spreads, because a crisp pale disc on a grey sky was read as the moon). What
veils both bodies is the cloud's **opacity** (§3.9, 16 ott 2026), not its cover: under a
closed high veil the sun keeps most of its disc in its halo; under a closed low deck it has
none and its glow dims from 0.55 to 0.30 at the core while it spreads wider, a faint broad
brightening. The day moon goes with the light behind a low deck; at night its disc goes and a
dim, wide glow stays where it is. The moon wears its
phase — lit limb toward the evening sun, the terminator an ellipse, the dark part the sky's own
but for a thin crescent's earthshine in the dark (24 nov 2026, below; 14% of the face at every
phase until then) — and is pale by day. Both are drawn inside their band, the halo spilling at most
14dp past it, so neither can stand behind text and cost it contrast; the colors are
`SkyPalette.SunHigh`, `SunLow`, `MoonFace` and `MoonLow`, shared by both palettes like `Moonlight`.

**In the shader, behind the clouds, in linear light** (19 ott 2026). Until then the bodies
were a Compose layer over the shader and over the scrim, veiled by the cloud's global opacity
alone and glowing in SRC_OVER paint: a full disc stood on a cumulus at 25% of cover, the
clouds' rim light was centred 19 to 42 dp from the drawn sun (the shader had its own idea of
where the band was), and a noon sun read as a pale sticker. Now `SkyShaderSource` draws them
from the same band (`SkyBand`, reported by the column) and the same rules (`SkyBodies.kt`):
- **behind the deck, pixel by pixel**: the sun's disc and its corona, the moon's disc, are gone
  where a cloud stands, so the global veil a disc wears is the high layer's opacity alone (the
  whole cover's on a wet hour); the glows in front of the clouds, the sun's long tail, the
  broad patch a thin cloud lets through, the moon's glow where a deck hides it, read the whole
  opacity as before;
- **light, not paint**: the sun's disc is added at three times the cap and its corona as light,
  so it burns to white; the moon reflects and is a colour over the sky, its lit face at the
  face's own luminance, 0.9, brighter than any sky;
- **the cap opens in the band**: §3.6's ceiling is the palette's brightest stop everywhere
  text can stand, and the band holds none by construction (`SkyColumn`), so inside it, 6 dp
  from its edges, the ceiling rises to white and a sun can be a sun. A body's glow is a
  **circle** round it, fading from its centre to nothing 8 dp past the band's nearer edge
  (past the edge it is a fifth of itself at most, under the cap), what `glowRadius` did for the
  old layer, never a window cut out of the band: cut in height alone, the tail of a noon sun
  drew a bright stripe across the whole canvas in the shader's first render. So nothing bright
  reaches the place row or the hero (`SkyShaderPixelTest` reads the pixels above the band and
  beside the sun). The glow is as big as the band lets it: a sun at the top of the band has
  19 dp under the place row and little more than its disc, one in the middle has 36;
- a **22° halo** under a closed cirrostratus was tried and left out: at four discs from the
  sun it does not fit a band of 72 dp, and squeezed to fit it was a second corona. It comes
  back if the band ever grows (§3.9's open item 7, the scrim);
- what used to be the layer's static draw now costs the shader a few samples per pixel inside
  the band and nothing outside it (every term is skipped when a body is under the horizon);
- **the moon is turned as the place sees it** (step 6, 19 ott 2026,
  `AstronomyEngine.moonBrightLimbAngle`): the bright limb points at the sun, the angle from
  the sun's and the moon's own places on the local sky (the sun's direction on the plane
  tangent to the sky at the moon, resolved on the axes of growing azimuth and growing
  altitude), and the phase's mask is turned onto it in the shader. Down toward a sun just set,
  the «boat» of a spring dusk; up toward one not yet risen; the «smile» of the tropics. It
  replaces the rule that put the lit limb on the right while waxing and on the left while
  waning, which is what this angle says when the sun is at the moon's height. Two limits:
  on the canvas it is approximate, because the bodies' band is a compressed azimuth-altitude
  frame and not a conformal one, so the angle is the sky's and the screen's only nearly; and
  at 22dp it reads on crescents and gibbous moons, not on a full one. The moon badge of a Sky
  with no coordinates (§8.8b) stays upright: it stands for a whole night, not for an instant. And the moon's
  distance from a star on the screen is not the sky's (20 ott 2026): the stars are drawn by
  their own camera (§3.9, 65° to 10° of elevation over the whole canvas) and the moon by this
  band (0° to 60° in 72dp), two frames on purpose, not a mismatch to correct.

**The review of 24 nov 2026** (the committente asked how the two bodies are drawn and what in
it was wrong; every finding read on the real shader's pictures and on the engine's own numbers,
PLANNING «Il sole e la luna dell'hero»). Three things changed, and the sun's drawing did not;
a control review the same day drew and counted the three again and corrected two of them
(PLANNING «La review di controllo del sole e della luna»), and what follows is the rule as it
stands:
- **the reader faces the noon sun, not the equator** (`facesNorth`: the place is south of the
  latitude the sun stands over, `AstronomyEngine.sunDeclination`, read at the day's noon so
  that a day has one frame). Outside the tropics that is the hemisphere, every day of the
  year, and no picture moved. Inside them the sun passes on the pole's side for part of the
  year, and a reader made to face the equator had it behind them: at Huaraz (9.5° south) on
  24 nov 2026 the disc stood at 0.87 of the width all morning, at 1.00 at 11:40, at 0.00 at
  12:00 and at 0.13 all afternoon, the sun at 79° overhead. Facing the sun it rises on one
  side, passes the middle at noon and sets on the other: the largest step in twenty minutes
  goes from 1.00 to 0.08 at Huaraz, from 1.00 to 0.04 at Singapore on 21 June, from 0.95 to
  0.18 at Mumbai on 10 June (a sun at 86°, whose bearing does turn that fast; this is the
  frame alone, and the rule for a body overhead, below, slows a high sun further). The stars'
  camera, the wind's side and the clouds' light read the same flag and turn with it; the
  window's sky by day stands in the same band and faces the same way (`WindowScene.bandNorth`),
  and at night the window and the Sky page look where their camera chooses and keep the
  hemisphere. On the two days a year the sun passes straight overhead the frame turns round,
  at midnight;
- **behind the reader a body comes back across the canvas** (`bodyAcross`, the control
  review). The scale holds 300° of bearing; in the sixty behind the reader a body stood on its
  edge and, straight behind, leapt to the other. Facing the noon sun cured the sun and gave
  the leap to the moon: the full moon stands opposite the sun, so in the months the canvas
  turned it is the bright moon that passes behind. Counted minute by minute over thirty days:
  at Huaraz from 10 nov 2026 the sun leapt on 30 days of 30 facing the equator and the moon at
  night on none; facing the noon sun, the sun on none and the moon on 11 nights of 27, the
  ones from 67% through full to 72%, the night of 24 nov with 188 of its 639 minutes on an
  edge; 14 nights of 28 at Singapore and 13 of 28 at Mumbai in June. And the midnight sun at
  Tromsø leapt every night, under either frame. Now, 30° either side of straight behind, a
  body goes from its edge through the middle to the other edge: no leap in any of those
  months, for either body, nor for the midnight sun, and within 150° of where the reader looks
  nothing changed (at Milan no body ever goes further round than that, at any season). A body
  that goes right round the sky has to cross a flat canvas twice, and the second crossing
  takes an hour or two;
- **overhead a body is drawn toward the middle** (`bodyAcross` with the altitude, the control
  review). A body at the zenith is neither east nor west, and its bearing turns half a circle
  in the minutes it passes: placed by its bearing alone it crossed most of the canvas in one
  of them. Counted over 2026 with the two rules above: the moon on 22 to 28 days a year in the
  tropics, up to 0.74 of the width in a minute (Mumbai, 12 June, at 89.9°), the sun on its 10
  to 15 days overhead, up to 0.38. From 75° of altitude up, the distance from the middle
  shrinks with the body's distance from the zenith, `cos(altitude)`, to nothing straight
  overhead. Counted again, the whole year at Huaraz, Singapore and Mumbai: no minute over a
  twentieth of the width, the largest 0.018 for the moon and 0.005 for the sun. Under 75° a
  place is its bearing's, to the last bit, and north of about 44° of latitude no body climbs
  that high: at Milan nothing moved, at Rome the moon by 0.004 at most, at Palermo by 0.026,
  the sun at none of the three;
- **the moon's dark part is the sky** (`earthshineShare`). It was 14% of the face at every
  phase and every hour: at 3% of phase a grey ball with a rim of light, at half a coin of two
  tones, by day a pale disc on the blue, so that a new moon beside the sun was a ghost. Now
  the earth's light shows where it is seen, which is where the Sky's own «earthshine» puts
  it: all of it on a crescent of 8% or less, none from 35%, and only in the dark, from the sun
  on the horizon (none) to −6° (all); at half the strength it had, 0.07 in linear light
  (`EarthshineLight`). And **a day moon has no glow** (the air round it is lit by the sun; it
  was drawn at 0.55), and its disc pales with the daylight, 0.95 at the end of civil twilight
  to 0.55 with the sun six degrees up, where it stepped from one to the other in the minute
  of sunrise;
- **a low moon is warmed by the air that reddens the low sun, in the dark** (`moonWarmth`:
  `horizonWarmth`, one rule for the two bodies, none from 12° up and all on the horizon, times
  what is left of the night, all of it from the end of civil twilight and none with the sun
  six degrees up): the face goes from `MoonFace` to `MoonLow`, `#F4C98A`, and its glow with
  it. A full moon rose, an hour after an amber sun had set, in the blue-white it has overhead.
  The first cut warmed it at every hour, and the control review drew it in the light: an amber
  moon rising at sunset was lost in the amber sky it rises in, and a low day moon was a
  grey-beige disc on the blue. By day the lit air between washes the colour out, and the moon
  is the white it was;
- **tried and left out**, each on a picture beside the one in use: the low sun's disc less
  overexposed (3× down to 1× or 0.6× on the horizon: a flat yellow disc, the burn that makes
  it a light gone), and a glow limited by each edge of the band instead of by the nearer one
  (a dome cut flat). **A limit that stays**: at the top of the band, a summer noon, the sun
  has little more than its disc, as the third point above says, and the cap closing at the
  band's edge takes the disc's upper rim from 255 to 239; only a taller band changes that.

The **hero** itself was re-set on 23 set 2026, with the bodies: the whole degrees and the degree sign at the
hero size (the tenths, first set at 55% on the same baseline, went on 24 set 2026 with
the rounding rule of §5); the condition at `titleLarge` (from the hero straight to 16sp was a cliff); and
the feels-like line **only when it differs by a degree or more** — "21°, feels like 21°" is a
number with nothing to do about it (§1.2).

**8.1d The estimated now** (24 set 2026, the engine review's second pass) — when the
provider's `current` block is over an hour old, the hero, the details and the widgets show
the forecast for this hour (`CurrentEstimate`) and the hero says **«Stima dalla
previsione»** under the condition, `bodyMedium` in the canvas' white (§3.6), the feels-like's own voice.
The details grid opens with one `bodySmall` line saying the same and how old the data is.
§1.1's third row, a computed value labelled as one; the freshness chip still states the age.

**8.1b The place row** — name, chevron, the place's own day and hour, the pager dots, the
gear. It is **pinned** (18 set 2026, device request): the city these numbers belong to must
not scroll away, which is the rule the other three tabs already kept by drawing their
header above their list. On Today it is an overlay and not a row above the list, because
the canvas still owns the top edge of the screen (§3.6) and the row still stands on the sky
when the page is at rest — so it is the one bar in the app with two grounds:

- **at the very top**: no ground of its own, white ink over the canvas' top scrim band,
  which is exactly where §3.6 measures its 5.27:1;
- **from the first scrolled pixel**: a ground of its own, **the page's** — `surface` with
  the theme's ink, the header Sky and Alerts draw (review of Today, 15 ott 2026, committente),
  so the three tabs have one bar once the page is being read. Ground, ink, the pager dots
  cross over together in **300 ms** (`FastOutSlowInEasing`; §7's 100 ms fade under reduced
  motion), and the status-bar icons with them. §7's effects spring, about a tenth of a second,
  read on the device as a snap; 300 ms is long enough to read as a change and short enough that
  the grey of its middle is gone before it is read. Nothing in between at rest, because in
  between is white ink over unscrimmed sky.

  Its history, because each step was tried on a device: until 23 set the bar took `surface`
  in one frame; from 23 set to 15 ott it stayed the scrimmed sky with white ink, which never
  flipped but was a slab of slate over the light page no other tab had. On 15 ott a ground
  that **followed the scroll** from the sky to the paper was tried and dropped the same day:
  the ground had to fade in as the scrimmed sky before it could lighten, and under the finger
  that read as the bar darkening with a jolt and then lightening. A bar always on the theme's
  paper, with the sky starting under it as on the other tabs, was considered and not made: the
  sky reaching the top of the screen, under the clock, is what Today is recognised by, and a
  bar above it would turn it into a picture inside a page.

**Compact** (23 set 2026): the bar carries the hero once it has scrolled up — the sky's still
icon and the temperature in whole degrees, beside the name (which then keeps to one line). They
come in together once the hero's figure has gone under the bar (§8.1e), on the effects spring;
before the canvas has measured the figure, once the canvas has climbed to within 120dp of the bar. **The place's day is the longest form that fits** (committente,
15 ott 2026; `FittingText`): «Venerdì 25 settembre · 12:15», else «Ven 25 set · 12:15», else
«Ven · 12:15», each measured at `labelLarge` against the width the line really has, so the line
never wraps and the bar never grows mid-scroll. Until then the date shortened to its weekday
whenever the temperature came in, on every phone; measured in Google Sans, the long form beside
the temperature needs up to 213dp («Wednesday 30 September · 12:15», 237 with «PM») where a
360dp phone leaves it about 190, and a 411dp phone fits them all. TalkBack hears the long form
whichever is drawn.

**The target is the place's whole block** (review of Today, 15 ott 2026), as on the other
tabs' header (§8.12b): the name and the place's hour together, 28 + 20 = 48dp, at least 48
wide (a page with no hour, the position's, keeps 48 by its minimum), clipped to a 12dp shape
and inset 8dp from the row's 16 so the ripple has room and the text stays on the margin; the
ripple takes the row's ink, white over the sky. One button to TalkBack, «Milano, venerdì 25
settembre · 12:15» with «Cambia luogo» as its action, the chevron silent. Until then only the
name's line was the target, about 28dp tall, and its ripple was a rectangle over the sky. The
pager dots stay outside it: where the page stands among the others is a fact, not a way in.
The chevron is 24dp beside a `titleLarge` name; the other tabs' is 18dp beside a `titleSmall`
place (§8.12b). Each is sized to its own line, and the two are not to be "aligned".

**The Sky's row is this one too** since Fase 16.1 (10 nov 2026, §8.8b): the same two grounds,
the same crossfade, the night's date where Today has the place's hour, the verdict where Today
has the temperature. **And Alerts' since its review of 12 nov 2026** (§8.9b), on the paper:
the place at `titleLarge` with its chevron, and «Avvisi» where the other two say the day and
the night, in the page's ink; no pin and no dots, as on the Sky; and in the bar, once the
answer has scrolled away, the warning's level while the bulletin warns of something (§8.9b,
16 nov 2026). It kept the tabs' header (§8.12b) until then, the tab's name
large and the place small under it, so the one line the three tabs share changed place and
size at the third.

The status-bar icons follow the same flip, because what is behind the status bar IS this
bar. The canvas keeps the row's seat empty with a spacer as tall as the bar really is,
measured and not quoted (the row grows with the type scale, with the dots and with the
place's hour), so the hero lands where it always did and can never climb under a bar it no
longer belongs to.

**8.2 FreshnessChip** — appears only when the data is older than the update interval.
Warning role, the real age ("3 hours ago"), tappable to retry, with a progress state while
retrying. Never a toast: a toast is gone before it is read.

**8.3 HourStrip** — horizontal, **the hour we are in and the 24 after it**, one cell an hour,
**42dp wide and touching** (second review of Today, 15 ott 2026): the hour, the sky's icon at
32dp, the temperature riding its curve, and on a wet strip the rain lane under them. At 42dp a
360dp phone shows seven hours, a 384dp one eight; the cells were 56dp with 4dp between them
and showed five. A cell is **132dp** tall at 100% type with the lane (16 + 4 + 32 + 4 + 42 + 4 +
14 + 16) and 102 without, and the skeleton quotes the tall number. **On Today it stands on a
card** (§8.0), `surfaceContainer` with 28dp corners and 16dp of air top and bottom: the 16dp
inner margin is the strip's `contentPadding`, so the first cell starts on the card's column and
the others slide under the card's rounded edge; the curve's dots are cut from that ground.

**«Ora» leads it** (same review): the first cell is the hour we are in, labelled «Ora» in
`onSurface` semibold, with the hero's own figures — the temperature now and its sky — and the
hour's chance. The strip used to start at the next full hour, so its first figure stood an hour
away from the hero's and the curve had no point where the reader stands.

**The temperature is a curve** (design review, 23 set 2026): each figure rides a dot on a line
drawn through the whole strip, so the evening's drop is a shape before it is six numbers. Every
cell draws its own piece — a quadratic from the midpoint with the cell before, through its own
point, to the midpoint with the cell after — and consecutive pieces share their midpoints and
tangents there, so the strip reads as one smooth line and stays a lazy row. The scale is
**1.5dp a degree, fixed**, around the strip's own middle (§9.1: a 10° drop is the same slope on
any day), over **16dp of travel** (2dp a degree over 24 until the strip was made compact); only
a range that will not fit is compressed, and the printed figures still say the truth. The line
is `outlineVariant`, the dot the temperature ramp's colour ringed in `outline`.

**The rain lane** (same review) is the strip's chance of rain as **a bar per hour**, on a 0–100%
scale anchored to the world: 14dp is 100%, a bar as tall as its hour is likely, in the rain's
**fill** ramp at that chance (§2.3, the ramp of the marks: an unlikely hour short and pale, a
likely one tall and full), 1dp of air each side so the bars of neighbouring hours nearly touch
and a wet afternoon is **one shape across the strip**, the way the ribbon's wet marks are; a
hairline `outlineVariant` floor under every hour, so an hour of 0% still stands on the lane. The
figure is printed under its bar from **20%** (the state engine's «probable», 12 ott 2026) in the
**ink** ramp, the one that clears 4.5:1; under it the cell stays empty, never a dash. An hour the
provider gave no probability for has an empty lane — never a zero bar, which is a forecast. A
strip where no hour reaches 20% has **no lane at all** and no caption: a lane kept for bars that
are never there would be a hole. Under the strip, on a wet day, **one line** says what the chance
is a chance of and when it peaks — «Probabilità di pioggia, massima 85% verso le 18:00» (snow,
or rain or snow, by the hours' phases) — the lane's caption and its text equivalent (§9.3).

The lane **replaced the rain chart** (§8.3b until 15 ott 2026): a 24-hour line chart under the
strip, with its scale, its gridlines, its ticks, a window following the strip's scroll and a tap
that scrolled the strip, about 100dp of card. It was the map of a strip that showed five hours;
a strip that shows seven or eight, with the shape of the rain in it, is its own map, and the
card went from some 310dp on a wet day to some 160 (130 dry).

**Midnight has a name**: the first hour of a new day prints the day's short name in `primary`
in place of «00», so «22 23 Gio 01» no longer reads as one evening. The cell still speaks the
hour. Not in a week row's own strip, which is one day already.

**8.3c The next two hours** (17 ott 2026) — «Pioggia nelle prossime 2 ore», a card of its own
(§8.0) **above** the hours, and the first section on the paper when it is there: the one section
about minutes, and the most urgent thing the page knows. Drawn only where a model computes the
quarter of an hour (`NowcastCoverage`: northern Italy to Florence and Ancona, Switzerland, Austria,
Germany, Slovenia, Czechia, the United States) and only when something falls in the window; a dry
window draws nothing (§1.1), and the hours' title then opens the paper as before. The title names
what falls (rain, snow, or both, by the window's own quarters), with «Ogni 15 minuti» as its hint.

The card is the sentence's arithmetic. The sentence at the top says it in words, to the hour and
never to the minute («Possibile pioggia debole entro un'ora», «Possibile pioggia debole verso le
16:00», «La pioggia potrebbe smettere entro un'ora»: since 13 Dec 2026, measured against the
airports' reports, the quarter it names is right within an hour seven times in ten and within a
quarter of an hour less than one in two; `PLANNING.md`, «Il piano della review della frase: la
chiusura»). A start is a possibility as an end is, and says no length (14 Dec 2026: «entro un'ora»
counted on a wet report seen inside the hour is right 48–59% of the time, 40–49% in the Po valley,
where nothing falls in three hours 27–32% of the times; `PLANNING.md`, «La review della PR #230»);
rain already falling keeps «almeno fino alle…». The card draws the model's quarters and its
caption gives the numbers:

- **A bar a quarter** on a time axis that starts where the reader stands, «Ora» at its left edge,
  the quarter we are in cut at now, and ends on the last whole quarter within two hours. 2dp of
  surface between neighbouring quarters (§9.2), so a spell is one shape; 4dp rounded tops on a flat
  base; a wet quarter is never under 3dp, because wet is not a hairline. A dry quarter draws nothing
  over the floor.
- **The height is a fixed scale** (§9.1): the square root of the rate over 16 mm/h for rain (2 cm/h
  for snow), so a light 0.4 mm/h stands a sixth of the way up and a cloudburst cannot flatten the rest.
  Past the top a bar stops there and the caption carries its number. The plot is **88dp at 100% type**
  and measured in text (`forText()`): at 200% the bands' words are twice as tall, and a plot held at
  88dp stacked them on each other (seen on the first render).
- **The only axis is words.** Two `outlineVariant` gridlines on the state engine's own ladder — the
  AMS's 2.5 and 7.6 mm/h for rain, Open-Meteo's 0.2 and 0.8 cm/h for snow — and in a gutter at the
  right, on the middle of each band, its word: «debole», «moderata», «forte». Under the floor, «Ora»
  and the half hours, each with a 1×3dp tick; a label that would touch the one before it is skipped.
- **One hue, a step per band** (§9.1, §2.3): the rain's fill ramp at 80%, 90% and 100% for light,
  moderate and heavy — darker as it gets heavier on paper, brighter in the dark. Measured on
  `surfaceContainer`: **3.02, 3.73, 4.66:1** on paper and **5.14, 6.31, 7.65:1** in the dark (the
  vivid dress within 0.04); the 70% stop, the first choice, was 2.48:1 and failed the 3:1 a mark
  owes its ground. `PaletteContrastTest` holds the floor and the order.
- **The caption** (`bodyMedium`, `onSurfaceVariant`), the chart's text equivalent (§9.3) and what
  TalkBack reads for the whole card: the spells, at most two («Dalle 13:00 alle 13:30, poi dalle 14:00
  in poi»), then the heaviest quarter with its rate and its word («più intensa verso le 13:15:
  24,0 mm/h, forte»). The canvas itself is silent to TalkBack.
- **Motion**: the bars rise once per fetch, left to right, the last one starting 35% of the way into
  a 700ms pass, each on `FastOutSlowIn` — the rain arriving the way it will. The window sliding by a
  quarter does not replay it. Under reduced motion the bars are simply there.

A tap opens **its page** (a bottom sheet): the title, the sentence, the chart again on its card, the
quarters as a group of segments — a wet quarter a row with a 4×20dp swatch of its bar's colour, its
stretch of the clock, its word and its amount in mm (cm for snow), a dry spell one row («niente»,
no amount: «0,0 mm» is a figure with nothing to plan by) — and then one line in `bodySmall`,
`onSurfaceVariant`: it is a model and says so, «non di un radar», and a start or an end can move by
a quarter or two. Only that (17 ott 2026): the three paragraphs that stood there (the source, the
0.1 mm and 20% rule, where the section is drawn) were a manual under a chart; where it is drawn
and what it is are the guide's.

**8.3d Rain nearby** (27 dic 2026, the committente) — «Pioggia nei dintorni», the radar's image around the place. In Italy, and
**only with rain to look at**: within 25 km, or anywhere within 75 on a page that already speaks of rain: falling now, in the next two
  hours' quarters, or an umbrella's hour that starts within two hours. A dry map is a card with nothing on it.
  25 km was put to the measurement's own data (24 airports, fifteen months): with the nearest rain within 10 km it arrives within two hours 42% of the time, at 10-20 km 21%, at
  20-30 11%, at 30-50 5%. The card would stand 18% of the time at 20 km, 24% at 30, 34% at 50.
- **Its place**: under the next two hours and above the hours. The quarters answer *when*, which is the first question of who sees rain, the image
  *where*, which is the second; with no quarters it is the paper's first section. The title's hint carries the image's hour, as the quarters' says «Ogni 15 minuti».
- **And a place that is always there** (28 dic 2026, the committente; `RadarRow`): **the last row of the details**, in every Italian place and in every weather. The section above comes and goes with the
  rain, and its absence said nothing: dry, or no radar? The row says which, in one line under the eyebrow «Radar della pioggia» (the family's `radar`, 24dp): the card's own two lines where there is rain,
  «Nessuna pioggia vista entro 25 km» where there is none («vista»: the finest does not show; and as far as it was read, never further), «Nessuna pioggia vista qui» where only the cards' look is in hand,
  «Non risponde · Tocca per riprovare», «Non copre questo luogo», «In pausa per il risparmio energetico · Tocca per guardarlo adesso». A tap opens the same page. It is a segment of the grid, on its ground, at its
  2dp and closing its corners, **as wide as the grid and with the chevron of what opens**: not a tile, because a tile is a number with what to do about it and opens nothing, and not a line of text on the
  paper, which is the foot's register and does not look like something to touch. The 75 km are asked for only on a page that speaks of rain or with the radar's page open: a dry day costs what it cost.
- **The card** (`CardCorner`, `surfaceContainer`): the image small on the left, 128dp to the edges, still, **at the distance its page opens on** (28 dic 2026: always at 75 km, a rain four away was under the place's own mark), with
  one ring that says the scale, 10 or 25 km; at its end the chevron of the warnings' cards; beside the image what it says, the
  distance and the side («A 6 km, verso sud-est», «Piove qui» under a hero that says so where the radar sees it too: over a storm that is the forecast's alone it says the nearest rain; «Il radar vede pioggia qui» under a hero that does not, a light rain the models have not confirmed, 1 gen 2027) over how much and how hard («Sparsa, a tratti forte»): a shower or a front.
  Never «in arrivo»: rain nearby came within the hour one time in two at best (`PLANNING.md`).
- **The page** (a sheet, like the quarters'): the image as wide as the page, 480dp at the most, **two distances, 25 and 75 km**, on its lower right corner (29 dic 2026; chips under the hour's controls until then): two words in a pill 34dp tall, small because what it covers is rain, and no name goes under it. Two and not a pinch: a square is a
  kilometre, 7dp at 25 km, and closer there is nothing more to see; 75 km is about an hour of a moving rain. Both are one picture, so the change is a zoom on the place and never a
  wait. It opens on 25 where the rain is within 12 km, else on 75. Where only the near rows are in hand «Entro 75 km» is off until the others come: what was not read is never drawn dry.
- **The place's name over the title** (28 dic 2026, the committente), `labelLarge` in `onSurfaceVariant`, one line: the sheet covers the one at Today's top. Not on the map, whose middle is for the rain on the place. It stands in the
  air under the sheet's handle, 14dp of it, so that nothing under it moves and the image is as large as it was.
- **It opens whole, and only the reader closes it** (28 dic 2026): at half height the image was cut and the way to the last hour was under the screen's foot. When the rain goes the page says «Nessuna pioggia vista entro 75 km», and when the
  radar falls silent «Il radar non risponde» over the last image, which keeps its hour. With no image yet, its room holds «Arriva l'immagine…» or why there is none, with «Riprova»: a plain ground, with no borders on it, that nobody
  takes for a dry map.
- **The land** (29 dic 2026, the committente; `RadarGround`): until then one flat ground with the borders and the coast in the same line, on which nobody could tell the sea from the plain, and a rain beside Garda looked like the
  lake that was not drawn. Now, from the bottom: the relief, lit from the upper left as the icons are; the rivers; seas and lakes, paler near the shore, with their edge; the rain; the borders, dashed and only on land, a
  country's longer and heavier; the rings, open where their kilometres are written; the names. Under the rain the coast and the rivers stay, faint: over a storm the reader still knows where they are. All of it is in the app and needs no network,
  its colours are §2.3's, and it is as quiet as it can be while still a map: **the rain is the loudest thing on it**, and a change that makes the land louder is wrong.
  - **The names**: a city heavier than a town (from 30 000 people at 25 km, 60 000 at 75), nine and eleven at the most, 36dp apart, down to 7 000 people. Seas and lakes in italic, in the water's own ink: a sea in open water, as near the place as it can be; a lake
    from 10 km² at 25 km, 35 at 75. The cities are written first, then the waters, then the towns: Lake Iseo's name had left no room for Bergamo's, on the committente's phone. A name never touches another, nor the edge.
  - **What the radar does not see is striped**: the grey it was, on a map that has a sea, would be one more water. The legend's square too.
  - **The card** has the relief, the waters and the great rivers, and neither borders nor names: at 128dp they would be scratches.
- **The rain** (29 dic 2026, the committente; `RadarRain`, `RadarBand`): the app's own drawing, no map service. **Four bands of one blue**, from 0.5, 2.5, 7.6 and 30 mm/h, **and a veil under them from 0.1** (below): the first three are every rain's of the app, the fourth the radar's own, because a heavy that
  begins at 7.6 and never ends drew a cloudburst as any heavy rain. It deepens with the rain by day and brightens with it by night (`MapColors.rain`, §2.3). The bands are **shapes and not a picture**: a line around the squares that reach each value, through every square's own and never past two
  neighbours', so a shower is round, its edge is sharp at any density and through the zoom, and what is drawn is what was seen. A rim of 1.2dp says where the rain ends. A tenth of the land comes through, enough for its shape and not for its colours.
  A square the radar does not see is named under the scale, never dry ground.
- **«Molto debole», the veil** (30 dic 2026, the committente, under a drizzle that the map left out; until then nothing was drawn under the hero's bar): from 0.1 mm/h, the light band's own blue at 40% with an edge of
  0.8dp, so the land is seen through it. Quieter than a rain because it is less than one: where it is seen something falls one time in five (STATES §11). Between the ground and the light band there is no room for one more tone
  (1.14:1 and 1.16 at the least, by day on open water), so the edge says where it begins. Drawn only in blocks, never a square or a line of them; under 0.1 it is a haze, over a third of that evening's image, and stays out.
  **The words stay the rain's** (the committente, the same evening): the distance, the side and how hard are of what is at 0.5 or more, and the veil is said by its colour and by its name in the scale. Where it is all there is the page says «Solo pioggia molto debole
  entro 75 km», because «Nessuna pioggia vista» would deny the map over it. It opens no section on Today, and the hero and the widgets do not read it. Who does not see the colour hears «sul luogo molto debole» on the last hour's track.
- **The scale**, right under the map (it was a row of three swatches under the hour's controls, with no number): a step for each band, five since 30 dic 2026, where it begins as a bare number, as on a ruler, and its name under it, on two lines if it has two words; the unit once on the last. Where the words do not fit whole, with a larger type, the steps stand two and two, or one under the other. A second line names the
  stripes, where there are some. «A tratti molto forte» needs three squares and a hundredth of the rain, half of heavy's share: a cloudburst is small by nature.
- **In the middle, the place**: a dark ring of 6dp (4.5 on the card) with 1.25dp of the ground around it, and no hue, which is the rain's. Open in the middle since 28 dic 2026: it was the ribbon's pale disc, whose halo hid 8 km of
  rain on the card, the nearest. A lone wet square is not drawn, as it was already not said (`RadarArea.isRain`), but within the five kilometres of the hero's rule. While a new image is drawn the one before it stays.
- **The last hour in motion** (27 dic 2026, the committente; `RadarHour`, `RadarMotion`). It answers *which way*, which a still image leaves to a guess. Under the image,
  always there: the hour of the image on it (`titleLarge`, tabular) over how far back it is («Ultima immagine», «30 minuti prima»), a tonal button, and a **track with thirteen ticks**, 48dp tall and as
  wide as the image, a tick every five minutes (seven every ten until 29 dic 2026: the committente, for a motion that flows). The track stands from the start with its ticks faint, so that asking for the hour moves nothing on the page: a sheet that grew by a
  track lifted the image from under the finger.
  - **Asked for, never offered by itself**: the page opens still. «L'ultima ora» (or a touch on the track) downloads twelve images, and the ticks filling are all the waiting there is to see: no spinner. The button is always the one
    thing a tap does now: «Annulla», «Pausa», «Riprendi», «Rivedi», «Riprova».
  - **One lap**, three tenths of a second an image and a second on the oldest, four and a half in all, where the eye takes in that the page has gone back an hour; it stops on the last. Never a loop.
  - **A clean cut** between two images and a mark that stands on a tick, never between two: nobody has seen the rain half way. No arrow, no «in arrivo», nothing after the last image. The sentence at the top stays the last image's: it
    answers for now.
  - **What is missing is seen**: an empty ring in `outline`, passed over by the lap and by the finger. With fewer than seven images of thirteen nothing plays and the line says «Immagini non arrivate».
  - **By hand**: a drag or a tap goes to the nearest image there is, with a tick under the finger (`SegmentTick`); the arrow keys and TalkBack's steps go to the next one, and TalkBack hears the image's hour and whether something falls on
    the place, or that the radar does not see it. With the system's animations off the hour is downloaded and does not play: the track is the way through it.
  - **Turned or unfolded**, the page keeps the images and where it stands (`retain`). Left open, the hour moves by a step with each new image, under the one being looked at; a step lost on the way is a hole,
    and with too little left to move the page goes back to the last image. The sentence is always the last image's there is, and every hour is counted from that one: «5 minuti prima» where the hour in hand stands behind it (28 dic 2026).
  - **The shapes**: each image's are made once, as it arrives, in about ten milliseconds, and are the same in motion and still (29 dic 2026: they were pictures, coarser in motion to weigh less).
- **«Pioggia o neve nei dintorni»** (`RadarSnow`, 29 dic 2026) in air of 3 °C and under at the place, **or with rain on a ground less than 300 m under the snow line of the hour**, or over it. Until then the place's air alone, and the title speaks of what is around it: it said «rain» of a snow
  nearby 40 to 47% of the times, now 8 to 12% (seventeen stations, a winter; `PLANNING.md`). Never «neve» alone, and no colour of its own on the map: measured, it was right eight times in ten at best, and a colour is a statement. It comes with the image and never a moment after. «Nessuna pioggia o neve» is still
  of the place's air, because there is no rain to look under.
- **The foot is two lines of names** (29 dic 2026, the committente), `bodySmall`: «Radar-DPC, Protezione Civile» and «Mappa: Copernicus e GeoNames». The licences and the notices are in Settings, whose rows say «Mappa del radar». Out of Italy (31 dic 2026) they are «OPERA, EUMETNET» and «Mappa: Copernicus, © OpenStreetMap e GeoNames», and there is no button under them: EUMETNET has no map for a reader to open. Today's foot says «Radar OPERA di EUMETNET, dati delle 17:30» where its image is over the hours. By which road the image came is said **only when it is not the usual one**: «· dal sito», on the first
  line. Two lines left the page that day: «Il radar mostra dove piove, non dove pioverà…», which the hour under the image and the scale's «da 0,5» already say to whoever comes back, and is the guide's for who comes the first time; and «Immagine dal loro servizio dati», which was said on every ordinary day.
- **The rest of Europe** (31 dic 2026, the committente) has the same card, row and page on EUMETNET OPERA's image, wherever that image is drawn. What differs is said, never hidden:
  - **the top takes a rain from the radar and never loses one to it**: «Piove: lo vede il radar», as in Italy, over a dry forecast; over a rain of the forecast's that the radar does not see the top keeps it, and the card says where the nearest one seen is;
  - **five images** in the last hour, at both distances, 0.7 s each: at twenty-five kilometres the rain jumps, eight to twelve kilometres an image, and nothing is drawn in between;
  - **a square alone** is not a rain on the place either; a hole of one square in a rain is closed with the least of its neighbours, a cloudburst of one square is as hard as the second of them (`RadarArea.mended`);
  - **the true north is up**: the file's leans up to 28 degrees, and the land, the rain, the stripes and «verso nord-est» are turned by it;
  - **a place no radar reaches** (Athens) keeps its row, «Non copre questo luogo»; one with no image at all (New York) has none.
- **The way to their map**, last on the page under the credit, a text button as on the warnings' sheets: «Apri la mappa della Protezione Civile». The label says
  whose it is and not «di più»: it leaves the app. It opens `radar.protezionecivile.it` on the rain in mm/h, the data this page draws (by itself the site opens on the
  reflectivity, in dBZ, another image of the same moment), on the whole of Italy, and its address never says the place. What is there, the country and the last three
  hours, is in the guide and not on the page.
- TalkBack reads the card's two lines and the page's sentence; the image says what it is and its hour.

**8.4 TimelineRow** — the rest of the day (VISION §5.2.4), **a group of segments** (§8.0, 15
ott 2026): one row a segment, and since Fase 16.2 (10 nov 2026) **the row the Sky draws its
moments and its calendar with** (§8.8). A row is the clock time in a
52dp tabular column (`labelLarge`, `onSurfaceVariant`, growing with the type; 48 until 16.2,
where «Adesso» broke as «Adess» over «o», on Today's rules that hold now too), the glyph at the
timeline's 34dp rung, and the name at `bodyLarge` with what follows it under it at `bodyMedium`
in `onSurfaceVariant`; 12dp of air at its start, 16 at its end, 64dp at least. In a group the
order is the clock column's to say: the 2dp thread drawn through the glyphs from 23 set went
with the bare rows.

- **Since the review of 9 nov 2026** (committente): **a span's end stands under its start**,
  in the clock column («18:36» over «19:15», the end a size down at `labelMedium`; TalkBack
  hears «fino alle 19:15»), and the line under the name is kept for what is not a time:
  «fino al tramonto», why the sky will not keep a moment. «Until 19:44» on a line of its own
  was a line of the row spent on half a time. And **the reader's rules that hold now are one
  row**: their names side by side as written («Bike · Run») over «2 tuoi avvisi valgono
  adesso». Two of them were two segments that said «Adesso» and a bell twice before the day's
  first moment, and the list opened on a screen of the reader's own alerts. One alone keeps
  its row and its message, as it would arrive; a rule that will hold at an hour of its own is
  a moment of the day and keeps its row there (`agendaRows`, `AgendaRowsTest`). The verdict
  chip stayed on its own line from the row's start until 24 Dec 2026 (below).
- **Names**: a moment of the sky is named as the Sky names it («Ora d'oro, sera», «Tramonto»,
  «Buio pieno», `SkyText.nameRes`); the morning's golden hour, which ends rather than starts
  here, keeps its own words. **The moon is not on Today's agenda** (committente, 13 ott 2026):
  on a dry day a moonrise led the list and the agenda was the Sky tab again; moonrise and
  moonset stay on the Sky tab and in the window widget's rows.
- **Spans**: the evening's golden hour runs **until sunset**, and says so («fino al tramonto,
  alle 19:15»); **the sunset's own row is folded into it** (15 ott 2026) — «fino alle 19:15»
  over «Tramonto 19:15» said one minute twice. Once the golden hour has begun its row is gone
  and the sunset is a row again. The blue hour runs to the sun at −6°, with a mark of its
  own since 25 ott 2026 (§13.1, `blue-hour`: since 9 nov 2026 the sun dashed under the line,
  the first stars).
- **The next moment** says how soon it comes, «Tra 6 ore» at `labelLarge` in `primary` over its
  name, the same line on the Sky (§8.8). Alone since 24 Dec 2026: «Il prossimo, oggi · tra 6 h
  19 min» said again what the section's title and the row's place say, and at 360dp left «min»
  on a line of its own. **Minutes under three hours, whole hours past them** (`soonText`, one
  for the two tabs): the exact time stands beside it. How much is left of a moment under way
  keeps its minutes.
- **The verdict**: every sight carries the Sky's verdict (§8.7), **last under its name and without
  a container** (`VerdictLine`, 24 Dec 2026, committente): the mark and the word in the verdict's
  ink, the number after them at `bodySmall`, quiet. As a chip it wanted 236dp where the name's
  column has 190, so it stood under the clock on a line of its own, 42dp of every row in no column
  with what it judged; the day's list is some 50dp shorter and the week as much nearer. Where the
  pair is wider than the column (beside the Sky's bell, 142dp; «Niente da fare» with «nuvole 86%,
  basse») the number stands whole under the word. What it costs is a mark one sees from afar: the
  answer is the glyph's, the word's and the ink's. It is the **same verdict** as the Sky
  tab's: `SkyVerdictEngine` on the job's own occurrence that day, over the same hours, stale
  data included (no opinion). An `UNKNOWN` is not drawn here — the moment's page says why — and
  a sight the sky has no occurrence of today says the Sky's reason in its line («La luna è su
  tutta la notte» under «Buio pieno 20:54»): the clock time is the sun's, and the sky will not
  keep it.
- **The reader's rules** that hold today stand among the moments (15 ott 2026): the Material
  bell in `primary` for a glyph, the rule's name and its message written out as its
  notification would write it, both the reader's words and never translated. The clock column
  says when: the hour the rule's subject points at if it is still ahead today, no earlier than
  the rule's hours open, and «Adesso» for a rule about this moment, which stands first. It is
  the answer the rule's card on Alerts gives (`RuleEngine.check`), never a promise that the
  phone will ring. A
  rule whose hours do not open again today is not a row, and while the reader's own alerts are
  switched off none is.
- **A moment of the sky opens the Sky's page for it** (`AgendaPageSheet`): what it is, and
  «Dove guardare» with the compass when it has a direction, without the Sky's button to follow
  it — following is the Sky's to do. The weather's turns and the rules open nothing. The
  press fills the segment.
- **The rainbow opens its own page** (`RainbowSheet`, 15 ott 2026), the Sky's page in its
  parts: the icon and the name, «Arcobaleno possibile», over the window and its rain; «Dove
  guardare» with the same compass; what a rainbow is in two sentences, because «your back to
  the sun» is the half nobody knows; **how high the arc will stand, in words** — its top is
  42° less the sun's altitude (`RainbowWindow.sight`), so «grande, quasi un semicerchio» from
  28° up, «a media altezza» from 14°, «una fascia appena sopra l'orizzonte» under it, never a
  degree on screen; and, quieter, that it is a possibility and why. **The direction is the
  moment's**: inside the window the bow's place now, opposite the sun as it stands (it moves
  about a compass point every two hours); ahead of it, the window's own, the one its row
  prints. The row also says until when, as the golden hour's does.
- **What the Sky's rows brought** (Fase 16.2, 10 nov 2026). A **bell** at the row's end, a
  target of its own, with 4dp after its 48dp box where the text keeps 16. The **camera** after
  the name's last word, on that word's line: the name is measured in the width less the
  mark's, so the mark always has its place (as an inline placeholder it broke onto a line of
  its own whenever the name alone filled the line: «Golden hour, evening» at 384dp, seen on
  the render). **No clock column** for a row of the calendar ahead, whose «when» is a date in
  prose, and an **empty** one for a moment with no hour among moments that have one, so the
  drawings of a group stay in one column. And **past 150% of type the clock is a line above
  the row** (§10), for every list that draws this row: «18:36 – 19:15» with the bell at its
  end, and the name has the row's width. At 200% a 104dp clock, the glyph and a bell left the
  name 90dp of a 360dp screen, and «La luna di oggi» with its line stood eight lines tall.

**8.5 DayRow** — the weekday, the sky's icon with **the chance of rain under it** on the ink
ramp (§2.3; printed from 20%), and **the day's two tracks as one block** between its printed
low and high: the **temperature range bar**, and under it, 4dp below and **on exactly the same
width**, the ribbon with the day's forecast sky and, in a week with rain, the wet lane under it
(§4, 12 ott 2026). The bar is one track per day, all seven **sharing one scale across the
week** so the week has a shape, filled with the diverging temperature ramp (§2.3) and anchored
at 15 °C; the low ends on the block's left and the high starts on its right, in tabular figures,
both hugging the bars they are the ends of, because a coloured bar is not a number. **Today's**
bar carries a 12dp disc at the temperature right now (23 set 2026), in the ramp's colour with
an `onSurface` ring, on the week's shared scale — where in its day the day is.

**One block** (second review of Today, 15 ott 2026). Until then the ribbon ran from under the
icon to the row's end while the bar stood between the low and the high: two bars of one day,
with two starts and two ends, the sunset on the ribbon nowhere near the evening on the bar.
Now they share both ends and read as one day, the temperature over the light. The chance
moved under the icon to give the block its width (a line held by all seven rows when any day
prints one, as the wet lane is), and the chevron went: the block is about 122dp at 360dp, the
ribbon's day 5dp an hour, enough to tell a clear afternoon from a grey one and to see the wet
marks. **Where the week keeps that line and a day has no chance to print**, the line is air, half
over the icon and half under it (24 Dec 2026): all of it under, a dry day's icon stood 8dp higher
than its own day and its own bar. The row's height does not change (`RowAlignmentTest`).

**Rain, snow and a storm of an open day have the sun behind them** (26 dic 2026, committente). Where at least half of the
hours of light from six on are neither closed, nor in fog, nor wet (`RestOfDay.open`), the row and the
widgets' days draw the storm with the sun behind its cloud, as a shower: of 171 days ahead whose icon was a
storm, 117 were so, a sunny day with an hour of storm in it. Rain and drizzle of such a day take the
showers' drawing (83 of 434 days of rain), snow the snow showers' (5 of 53), and the word stays the state's. An hour's icon never: rain and a
storm are a closed sky.

**A gale is marked on the closed row** (the same day): the wind's own drawing (`ch_wind`) on the chance's
line, after it, on a line's height, for a day whose gusts from six on reach the place's «Maltempo» bar (70
km/h, 100 from 1 600 m; `RestOfDay.galeKph`). A mark and no number: the gust is the open day's. The icon
does not turn into a wind: the day's sky is still worth its drawing. Until then a gale stood under a sun
until the row was opened. The line keeps the icon's width and takes its excess from the gaps, so no bar
moves; a week with a gale and no chance keeps the line too. TalkBack says «Raffiche fino a 84 km/h». Not on
the widgets' days, which have no line under their icon.

**A row that opens is said once** (same review): the section's title carries a quiet note at
its end, «Tocca un giorno per le sue ore» at `bodySmall` in `onSurfaceVariant`, where seven 18dp
chevrons said it seven times and took the block's width to do it. TalkBack still hears every
row's state («Aperto», «Chiuso») and its action in words («Mostra le ore», «Nascondi le ore»),
and the open day says so by its own segment (§8.5b). The press takes the shape it is handed: on
Today's week the segment's, elsewhere a 12dp one.

**Closed, a row is its range bar; open, it shows its ribbon; and it says that it opens**
(review of Today, 9 nov 2026, committente; it changes «One block» and «A row that opens is
said once» above). Seven rows of two bars 4dp apart read as seven double bars, and the
ribbon, the finer of the two, was the one nobody read at a glance. The closed week now says
each day's range on the week's scale and its chance under the icon; **the day's ribbon, its
sky hour by hour with the wet hours under it, comes with the day opened**, in full voice,
under the bar and on its width (the 0.4 the closed rows leaned by went with them). And every
row that opens **ends with a chevron**, 16dp, which turns when the day is open: the title's
«Tocca un giorno per le sue ore» said it once for seven rows and beside none of them, and is
gone. The chevron and its gap take 24dp from the block: about 98dp of bar at 360dp, and the
row splits in two from about 125% of type on a 360dp phone where it split from 145%
(`splitsRow`'s `trailing`, `DayRowSplitTest`). TalkBack hears what it heard.

**The closed week speaks its skies lower**: a closed row's ribbon leans 40% toward its track
(`DaylightRibbon`'s `quiet`), so the seven range bars, which are the week's figures, are read
before the seven skies under them; the open day draws its sky in full, and the change rides the
effects spring. The colours stay the sky's, only their weight drops, and the wet marks keep
their full ink: they are the rain's mark, not its shade.

**Where the row splits is measured, not quoted** (`splitsRow`, `DayRowSplitTest`): it becomes
two rows — the day and its sky on one, the low, the block and the high on the whole width under
it — when the block would get less than **72dp** beside the three text columns (grown with the
type), the icon and the four gaps: on a 360dp phone from about 145% type, on a 411dp one from
about 190%.

**8.5b The week and the open day** — **every day is a segment of the week's group** (§8.0, 15
ott 2026): seven `surfaceContainer` segments, 2dp apart, the row inside each with 12dp of air
at its sides and 10 above and below; still one lazy item each, so the seven rows arrive
one at a time. On a segment the range bar's empty track (and the colour the ribbon's night
leans toward) is `outlineVariant`: `surfaceContainerHighest` measured 1.11:1 against
`surfaceContainer` and the bar had no track (committente, device, when only the open day was a
card); with `outlineVariant` it is 1.46:1 in the light theme, 1.74 in the dark, and today's disc
cuts its ring from the segment. **Open, the day grows inside its own segment**, whose ground goes
one step up to `surfaceContainerHigh` on the effects spring: which day the facts and the hours
belong to is the segment they stand in. Until this review the closed rows stood on the paper and
the open one became a card 8dp inside the margin, the one section of the page with two grammars.
Its hour strip opens **on the hour before the first
daylight hour** (12 ott 2026; it opened on 00:00, six cells of night), and today's on the
hour we are in. An open week row shows, above its hours, the day's
**facts**: rain (mm, and over how many hours), snow (cm), the snow line, the strongest gust
from 39 km/h, the highest UV from 3, the pollen from «moderate» (27 dic 2026: today and the two or three days the
European model reaches, «Pollini alti: graminacee e alberi», with the plant at its level). One row per fact — the `Timeline` rung's glyph, the value
in `bodyMedium`, its consequence under it in `bodySmall` / `onSurfaceVariant` — and only the
facts that say something that day; a day with none draws no block. The closed row does not
change: §1.3 puts the numbers one level down. On a day the row draws wet, the UV's
consequence is said for its sunny spells («Nelle schiarite scotta in circa 45 minuti», 13 ott
2026): the peak is the hour the sun comes out, and a bare burn time under a rain icon read
as a promise for the whole day.

**The snow line** (Fase 14.8, 28 ott 2026): «Neve oltre i 1 200 m», the glyph the snowing
cloud (`ch_snow`, not the flake of the centimetres above it), the height **to the hundred
metres** grouped the locale's way («1.200 m», «1,200 m»: a snow line is a band a few hundred
metres deep, never a contour, and the hundred is what the Swiss and Italian services print).
The number is the model's own `snowfall_height` where the model carries one; otherwise the
freezing level less 300 m, and then the line says **«circa»** («Neve oltre i 1 200 m circa»):
an estimate says so (§1.1), and the subtraction is the app's. The row is drawn only on a day
whose precipitation is material enough to label it, from the lowest line of its wet hours,
and only when that line is within 1 500 m above the place or anywhere below it: a line at
2 800 m over Milan is every winter rain, a fact about somebody else's weather. The consequence
is the place's: above it, «Qui pioggia, neve sulle strade più in alto»; at or below it, «Neve
fin qui, pioggia più in basso». The evening summary carries the same line for tomorrow, with
the same words (§8.17).

**The day's possible storm** (Fase 17.5, 19 nov 2026; `PossibleStorm`, `docs/STATES.md` §6 and
§7): «Possibile qualche temporale nel pomeriggio», a fact row after what falls, with
«Tieni d'occhio il cielo» under it (the committente's choice over «Succede circa un giorno su
due», 19 nov 2026), and the last clause of the open day's sentence. The glyph is the storm
cloud without rain (`ch_thunderstorm_dry`), the drawing of an hour the provider calls a possible
storm; such an hour is never on a day that carries this row (the code speaks there, and the row
is not drawn), so one drawing never says two things in one segment. The one fact with no
number: what it says is that the air could. The part of the day as the sentence says a fall,
up to the third day; from the fourth «Possibile qualche temporale» alone; never «tutto il
giorno», which would read as a storm all day. Today's row says only the parts whose hours are
not over. **Never** the icon or the word of an hour, the day's icon, a notification of its own
or «Maltempo»; and never «Temporali possibili», the word of a storm-coded hour (1095).

**The open day's sentence** (committente, 31 ott 2026; `OpenDaySentence`, PLANNING «La frase
del giorno aperto»). The open day's first line, above the facts, on the row's column: the
day's shape in words, what its ribbon draws — «Nuvoloso al mattino, sereno dal pomeriggio»,
«Coperto, pioggia dal pomeriggio alla sera».
One sentence before the facts' numbers, as the hero's comes before the page's; the word
alone was weighed and left out, because it is the icon's, from the same code. `bodyMedium` in
`onSurface`, the size of the facts' values it stands over, 4dp above and below (8dp to the
first fact): the open day's first line, not a second headline. **The sky** by the part of the
day — morning, afternoon, evening — each read as the day's label reads the day (STATES §6,
step 3), on its daylight hours in the morning and the afternoon and on all its own in the
evening, and neighbouring parts of one look as one stretch (sun, sun and cloud, grey, fog:
clear to mostly clear is no change); a sky that holds all day says the label's own word,
«Sereno tutto il giorno», and is the bare word in front of what falls. **What falls**, in the
hours' own state words, the ribbon's marks, **by the part of the day** up to the third day
(«nel pomeriggio», «dal pomeriggio alla sera», «al mattino e in serata») and **without a when**
on the last three rows («Coperto, pioggia»): the hour, «dalle 17:00 alle 20:00», was to be said
as far out as it is right two times in three, and against the METARs it is right 65% of the time
already tomorrow; the part of the day holds the same bar to the third day (78%, 72%, 68%) and not
from the fourth (64%, 59%, 57%), where «it falls that day» still does (80%, 74%, 70%; PLANNING,
the same section and «I giorni 4–6 senza la parte del giorno»). Untimed, what falls is one clause
(«pioggia e neve», never «neve, pioggia» with nothing to tell them apart) and keeps the sky in
front of it even all day. Three runs or more are «a tratti»; a
wet hour that did not earn the day is «qualche goccia», «qualche fiocco», never «Pioggia»
under an icon that says «Nuvoloso»; a possibility («pioggia possibile», «temporali possibili»)
by the part of the day; a steady fall all day leaves the sky unsaid. **No number**: the amounts
are the facts'. **On today's row too since 7 dic 2026** (committente; PLANNING, «La frase sulla
riga di oggi e la riga della sera dell'hero»; until then it was the one row with none, its open
day starting from the numbers): the same sentence on the hours still ahead and the rest of the
day's label, its parts gone by unsaid, a sky that holds «per il resto della giornata» rather than
«tutto il giorno». By the part of the day like the others, though the hour would pass on the
first day (81%): the hours are the hero's, «Il resto della giornata»'s and the strip's right
under it. Never on a closed row (§8.5: the week is read at a
glance, and at 360dp there is no room). A label that says something falls with no wet hour on
the row to say it of draws no sentence rather than one that contradicts the icon.
**The night first** (committente, 26 dic 2026). A row's day starts at midnight, so its night is the
one before its morning: said after the evening, «quasi sereno in serata, pioviggine gelata nella
notte, gelo al mattino» was read as the night and the morning after. What falls from the night on,
or a storm that may, comes before a sky told by its parts; what is the night's alone, before any
sky («Pioggia nella notte, poi coperto»); and the morning's frost is said with the morning's sky,
and left to the fog's name under a «nebbia gelata».
So that day reads «Possibile pioviggine che gela nella notte, nebbia con gelo al mattino, nuvoloso
nel pomeriggio».
**The row's icon is the day from six on** (committente, the same day; STATES §6): the night, a storm's
too, is the sentence's to say. The chance beside it is of the same hours, and today's row draws the
icon's night once only dark hours are left, on the widgets too.
**What the icon draws comes first** (committente, the same day): under an icon that falls, «Pioggia in
serata, prima quasi sereno», «Pioggia nel pomeriggio, prima sereno, poi coperto», «Pioggia, per il resto
coperto» with no when; the sky is said of the parts nothing falls in, and «prima» and «poi» keep the
order of the day the clauses have lost. Under an icon that is a sky the sky opens, as before: the
examples above without a rain in their icon stand. **Three clauses at the most**, and the sky gives way.
A storm is a possibility here as in the hero, «Possibile temporale nel pomeriggio, per il resto sereno». **A danger is said of its
own parts of the day and no other**: «Neve fitta nella notte, pioggia e neve dal mattino al
pomeriggio», where past two clauses the heaviest word took the whole day.

**8.6 MetricTile** — on `surfaceContainer`, and in the details grid **a segment of it**
(review of Today, 15 ott 2026, committente): the tiles 2dp apart, the grid's four outer corners
at the 20dp `GroupCorner` and every corner where two tiles meet at 4dp (`gridSegmentShape`), so
the details read as one block of facts, as the Sky's and Alerts' rows read as groups. The odd
tile out takes the whole row and rounds both of its outer corners on the grid's edge. A tile on
its own (the guide's) takes the 20dp all round. Never ships without the meaning line (§1.2).

**Two groups, one grid** (second review of Today, 15 ott 2026). A tile is a **top** — the
eyebrow, the value as a **reading** (`ReadingValue`, light 24sp on a 32sp line, tabular: the
hero's voice at a tile's scale) and its track — and a **foot** — the facts behind the value
in `bodyMedium` (where the wind comes from in words, the gusts on the days they matter, the
dew point under the humidity, which pollen) and last the meaning line, `bodySmall` in
`onSurfaceVariant`. The foot is pushed to the tile's bottom, so the two tiles of a row, which
share a height, put their values on one line and their meanings on another; and **every row is
at least 160dp** (the tallest tile a day commonly draws, 158 at 100% type), so a row of two
short tiles stands as tall as one with a scale in it. Until then each tile stacked its lines
from the top and the grid was rows of four different heights with the meanings at four
different depths.

**A row is as tall as what it holds, and the wind has its dial** (review of Today, 9 nov 2026,
committente; it changes the 160dp floor above and the arrow's leaving, 11 set 2026). The two
tiles of a row still share a height, with the values on one line and the meanings on another;
but a row of two short tiles is no longer stretched to the tallest tile a day can draw, half
of it air. And the wind tile carries a **dial** at its top corner, beside the reading: a 40dp
ring with north marked at its top and an arrow across it that flies with the wind, from where
it comes to where it goes, by the true degrees (`WindCompass`, `windVector`). The arrow that
went on 11 set stood in a line of text at 16dp and was not good to look at there; this is the
size it never had. The words under it still say the direction, and are what TalkBack reads.

**The clouds' meaning is read on the light the cloud takes** (9 nov 2026). «Cielo chiuso»
was read on the total, at 80%, while the hero's word has been read on `CloudLayers.lightTaken`
since 26 ott 2026: on the README's Milan (86% of cloud, 66 of it low) the hero said «Partly
cloudy» and this tile, a scroll below, «Closed sky, grey light». The tile now closes the sky
where the state engine says overcast, on the same number and the same bucket
(`WeatherText.cloudMeaning`, `NewQuantitiesTextTest`), and that Milan reads «Sun at times».

**The eyebrow is the family's mark and a quiet label** (11 Dec 2026, committente, when the
weather icons became the app's own, §13.1; PLANNING, «I segni della famiglia nella griglia dei
dettagli»): the quantity's drawing in its own colours in a 24dp box, untinted, and the label at
`labelLarge` in `onSurfaceVariant`. The marks are the ones the open day and the alerts already
draw for the same quantities (`ChiaroIcons`: two drops for the rain, the snowflake, the sun
with «UV», the wind's three lines, the cloud, the drop for the humidity, the dial for the
pressure, the fog's bars for the visibility, three puffs for the air, the flower for the
pollens), so a quantity has one drawing in the app, where from 15 ott to 11 dic 2026 it had
two. The UV and the pollens are **not graded** here: the number is the value's to say, and at
this size a numeral on the sun is not a thing a reader sees (§13.1, the rule's second half).

Why colour came back, where the review of 15 ott 2026 took it out: until that day the eyebrow
was a 34–38dp weather drawing of the family before this one — a blue drop, a gauge with a red
needle, a green plant with a badge, ten drawings of ten styles side by side, the loudest and
least consistent thing on the page, louder than the values they introduced — and they could
not simply be tinted, because a flat tint collapses a coloured drawing into its silhouette
(device, 4 set 2026, «due sembrano uguali»). So the eyebrow became **one ink**: ten outlined
Material Icons at the label's size, 20dp, in the label's colour. The reason was the ten styles
and the size, and neither is left: the family is one hand in three colours, pastel, and at
24dp its drawings are 14 to 18dp on their longer side beside capitals of 10 (they are 0.60 to
0.75 of their box; at 20dp they were 12 to 15dp and the UV's letters a blot). Drawn on the
tiles' grounds before choosing, at 20, 22 and 24dp: the two light dresses and the dark paper.
**What it costs, measured** on the four schemes: the family's contours are held at 3:1 on the
papers (§13.1), and a tile's ground is a step from the paper, so on the light
`surfaceContainer` the ten marks' contours stand between 2.89:1 (the cloud's and the fog's;
the sun's 2.96) and 4.40, and on the light `secondaryContainer` of the notable tile between
2.60 and 3.96, three of the seven inks at 3 or over there and the snow's at 2.99; on the dark
grounds 3.48 at least.
The mark is never the
only carrier there: the label beside it says the word, and TalkBack reads the label, not the
mark. The label keeps one line by budget, not by truncation: beside a 24dp box a tile at 360dp
leaves it some 100dp, the widest («Qualità aria») wants 77, and 61 beside the wind's dial,
where «Vento» wants 40; past that it wraps and keeps its words.

**The track: one grey, the quantity's colour only up to the value** (same review). Where the
metric has a scale the world uses it is drawn as **its own scale**: 6dp tall, at rest **the
ink at 12%** — Material's own rest for a track, the same on every tile and on the notable one —
and the part up to the value in the quantity's ramp (§2.3) at full strength, the thresholds
the meaning line switches at cut in as 2dp gaps (§9.2's surface gap), and a **12dp disc on the
value** in the ramp's colour there, ringed in the tile's ground with a hairline of `outline`.
UV on 0–11 with the WHO's bands, humidity on 0–100 in water's ramp, air on 0–300 with the US
bands (0–100 with the EEA's in Europe), **pressure** on 980–1046 hPa diverging from 1013 (filled
from the middle out; its meaning line is the **tendency** since 12 ott 2026 — the hour we are in
against three hours on, steady under 1.6 hPa, quick from 3.6 — with the change as its note,
«−2,4 hPa nelle prossime 3 ore»), the day's rain and snow as steps, and pollen as five steps,
the level and those under it lit. Visibility (a logarithmic quantity), the clouds and the wind
(whose meaning is the gust) get none. **The visibility tile exists only in fog** (27 ott 2026,
Fase 14): the engine's state, confirmed twice, with the model's kilometres where the response
has them and «Nebbia: prudenza in strada» under (ice on the road under a freezing fog), or the
state's word in the value where the fog is read from the other models' visibility and the hour
has no number of its own; out of fog there is no tile, because the kilometres alone were right
about haze in 22% of the hours they said it (STATES §10), and a tile with no honest second line
is not drawn (CLAUDE.md, «Every number says what to do with it»). From 23 set to 15 ott 2026
the whole ramp was the track at 40%: six scales in six hues, every one a full-width gradient at rest, read across the grid
as six rainbows; now the grid is one grey with six lengths of colour, and "of what" stays the
eyebrow's to say.

**The notable tile** (same review, `notableDetail`, `DetailsNotableTest`). On a day one tile
says something, it stands on `secondaryContainer` with its ink, its meaning a step up at
`bodyMedium` in the container's ink, and TalkBack hears «Da notare oggi» with it. At most one,
and most days none: a grid where something is always highlighted has nothing highlighted. Each
threshold is where the tile's own meaning line turns — snow from 1 cm, rain from 10 mm, wind
from 39 km/h (or a day's gust from 62), air from «unhealthy for the sensitive» (US above 100, EU
above 60), UV from 6, pollen from «high», the visibility in fog (the state, which is the only
time the tile exists; the kilometres alone until 27 ott 2026), the dew point from 21° — and
the rain and the snow only where the day's hours carry them (5 dic 2026, STATES §7): an amount
they do not is said «Poco probabile» under its number, and a highlight over that would be the
emphasis disagreeing with the words. When two cross, the first of those wins: what changes the day for everyone, then what a body
has to mind, then comfort. Clouds and pressure are never the one. **The grid is never
reordered** for it: a tile that moved would cost the reader where to look. The emphasis is
not a fact said by colour alone (§10): the meaning line already says, in words, why the tile
matters, and the emphasis only points at it.

**The values stand on one baseline** (24 Dec 2026, `ValueLine`). In Google Sans a value with
letters («1015 hPa») is a taller line than one of digits («94%»), so two values side by side stood
2dp apart and their tracks with them. The value is placed by its baseline, 32sp under the eyebrow,
in a line that ends 8sp under it, with an intrinsic height of its own because the grid sizes its
rows by it (`RowAlignmentTest`).

**How the air feels reads the dew point and the humidity** (24 Dec 2026,
`WeatherText.dewPointMeaning`, `NewQuantitiesTextTest`). Under 10° of dew point the line was
always «Aria asciutta e frizzante»: over 94% on a Milan morning at 6°, and in every fog of the
winter. Now, under 10°: from 80% «Aria fredda e umida» (where ISO 9223 starts counting a surface as
wet; the air is then at 13° or less), from 60% «Aria né secca né umida» (the top of the 40–60% of a
comfortable room), under it «Aria asciutta e frizzante», or «Aria asciutta» alone from 18°, because
a hot wind is dry and not crisp. Between 10° and 16° «Gradevole», but «Aria umida» from 90%. From
16° up the dew point says it by itself, as before.

**The meaning comes first** (24 Dec 2026, committente; it changes «Two groups, one grid» above).
The meaning was the smallest and palest line of the tile, under the fact it explains: «Rugiada 5°»
at 14sp in the ink, «Aria fredda e umida» at 12 in the quiet one, on a grid whose rule is that every
number says what to do with it. Now the meaning is `bodyMedium` in the ink, and the fact under it
`bodySmall` in the quiet one. Both stand right under the scale and no longer at the tile's foot: the
sentences of a row start on one line, and a shorter tile's air is under its words, where between its
number and its meaning it read as a hole. The notable tile differs by its ground alone.

**A nothing lights nothing** (24 Dec 2026). A day with no rain prints «0 mm», without a tenth, and
its steps are all at rest with the disc at their start, as the UV's at 0; so are the pollens at
«Assenti», which is no level: their steps are the **four** that are.

**The tiles of 24 set 2026.** **Pioggia oggi**: the day's millimetres, a note with the hours
it lasts and — while the report is fresh — what fell in the hour just closed; its track is
**five steps** in water's ramp (0,2 / 2 / 10 / 30 mm), steps because millimetres are not
linear to a reader. **Neve oggi**, only on a day with snow, four steps (1 / 5 / 20 cm) on the
same ramp. Both decide their band on the number **as printed** (19,81 cm prints «20 cm» and
is read as 20). **Nuvole**: the total cover, a note naming the layer that makes it when one
does («soprattutto alte e sottili»), a meaning for the sun by day and the stars by night; no
track, because a veiled sun and a grey day are the same place on a 0–100 line. **Vento**
adds the day's strongest gust to its note when it is strong (≥ 39 km/h) and above what the
tile already shows. **Qualità aria** reads the **European index** (EEA, 2024 bands 20/40/
60/80, track 0–100) for places in Europe by country code, the US one elsewhere, with the
same six meaning lines matched on the EEA's advice. **Pollini** has **five** levels, MeteoSwiss'
per-species classes, the fifth «molto alti» (the first, «assenti», lights no step since 24 Dec 2026).

**8.7 VerdictChip and VerdictLine** — glyph + word + evidence, in that order: `✓ Great · 12% cloud`. Since
24 set 2026 the evidence names the cloud's layer when one makes the window's sky
(«nuvole 60%, alte»), on the Sky screen and in its notification. The layer is evidence only — it does not move the
verdict, whose thresholds were set on the total cover. The
container is the verdict container color, the text is the ink color. **Never the color
alone** (§2.3), never a bare dot, never a number without the word. The glyph is a drawing
(`ic_verdict_pass/unstable/fail/unknown`, one line weight, tinted with the ink), not the
`✓ ✗` characters: Roboto has neither, and a phone's symbol fallback font draws them in a
hand of its own (calligraphic on One UI, seen 9 set 2026). The same four marks serve the
chip and the window widget's rows.

**The chip where the verdict stands by itself, the line in a row of a list** (24 Dec 2026). The chip
is the Sky's bar, the explorer's panel and Settings' preview; Today's agenda, the Sky's moments and
its calendar, and the guide that explains them, wear `VerdictLine`: no container, the same glyph,
word and number. It is the choice the widgets' lists made on 9 set 2026 (a pill in a list was «a
punch in the eye»). The inks were picked for the surface and read on a row's `surfaceContainer` at
4.5:1 and over in every dress (`PaletteContrastTest`).

**On a widget the verdict has two dresses, by role** (widget review, 13 ott 2026; it had
three). The **hero** — the moment the Sky card is about — wears this chip: the mark, then
the word at the widget scale's 13 sp Medium, on the verdict's container, with the number
under it where the card is wide («Nuvole 19%», capitalized because there it is a line of its
own); where it is narrow, the chip shrinks to its mark in the round container. Every **row**
of a list — the Sky card's moments after the first, the arc's agenda — wears the bare mark in
the verdict's ink for the card's ground, in a slot every row keeps so the clocks stand in a
column. The Sky card's rows used to wear the word chip on a wide card and the round mark on a
narrow one; the bare mark is the one the committente chose for a list row (9 set 2026: a pill
in a list was «a punch in the eye»), so the two cards' lists now say a verdict the same way.
The wide chip's column is measured in the card's language (`skyVerdictColumn`): «Presto per
dirlo» with its mark is 124 dp, «Not sure yet» 102.

**8.8 MomentCard** — a sky event: name in plain words ("Golden hour, evening"), time,
verdict chip, the number behind it, a bell for a reminder. The dotted job id never appears.
**Since Fase 16.2 (10 nov 2026) it is the agenda's row** (§8.4): the hour in the clock column
at the row's start, a span's end under its start, the glyph, the name, the bell at the row's
end and the verdict under the name (on its own line until 24 Dec 2026, §8.4). Until then the Sky had two drawings of its own for a
moment (the time at the row's end, and the next one large in a card), and the golden hour a
reader had just seen on Today was a third. The leading glyph is the weather family in its
own colors (review, 8 set 2026: it was a 26dp silhouette in `onSurfaceVariant`, the last
place the family was tinted flat, and tinted flat the full moon and the new moon are the
same disc), **at the timeline's 34dp rung on the page**, moments and calendar alike. The
Sky's own 51dp rung (11 set 2026) was sized for a row with no clock column: beside a 52dp
clock and a bell it left the name `360 − 32 − 12 − 52 − 12 − 51 − 12 − 48 − 4` = 137dp of a
360dp screen, 154 at 34, and two sizes of one family on one page were two lists. It stays on
the guide's index, which has neither a clock nor a bell.
The catalog's check marks come from the subscription store, not from the rows on screen,
so a subscribed job with no row today still shows as subscribed.

**The chip had a line of its own, under the whole row** (12 set 2026; **until 24 Dec 2026**, when
the verdict in a row stopped being a chip, §8.7, and the measures below stopped deciding). Inside the list
item's text column it had `screen − 163` — the row's insets and fixed slots, `16 + 51
(the glyph) + 16 + 16 + 48 (the bell) + 16` — which is 221dp on a 384dp screen and 197 at
360. "✗ Niente da fare  nuvole 66%" measures 223, so it missed by **two dp** and what
wrapped was the number under the word: the one pair §8.7 does not allow to come apart.
Two dp is not a margin, and the widest pair the app can print ("Niente da fare" with
"pioggia 100%") wants about 236. Nothing of the bell reaches that line, so the line takes
the bell's column too: `screen − 99`, which is 285dp at 384 and 261 at 360, clear of 236
on both. It costs about 6dp of row height and puts 14dp of air over the chip instead of 6,
and those were the cheapest dp on the row: a 40dp bell would have bought 8 and a tighter
chip 4, neither of them a margin. In the agenda's row (16.2) the line starts at the row's
start and has `screen − 60`: 300dp at 360 (§8.4).

**8.8b The Sky's hero** (`TonightHero`; a card, `TonightCard`, from the design review of 23 set
2026 until Fase 16.1, 10 nov 2026) — the Sky screen opens on **the night it is about**, on a
canvas that reaches the screen's top edge, as Today opens on its sky (§8.1, the same
`SkyCanvas` with the page's sheet laid on its foot). Until then the night was a card inset
16dp in the page, its sky 224dp tall under a title, and the review of 10 nov 2026 found the sky
the smallest thing on a screen about the sky. The canvas is the night's **in both themes**,
dark for the reason the sky is dark at 23:00, so its ink is the canvas' white (§3.6) and its
verdict wears the **dark** verdict pair in the reader's dress (`ChiaroTheme.nightColors`). By
day it shows the night that is coming, at the night's middle, and says which hour that is.

- **How tall** (`skyHeroHeight`): the page less **144dp** (`PaperInSight`), so the section's
  title and the top of the first moment show under the sky and say that the page goes on;
  never less than Today's own canvas (§8.1), never more than **640dp**, past which a tall
  tablet would open on a sky and nothing else. On the reference phone (384 × 832dp, 752 over
  the bar) that is 608dp, of which the picture takes 360 to 410 (`TonightStageTest` holds it
  there since 11 dic 2026). The range was measured with Android 16's type; Android 17's sets
  the verdict's line 4dp taller, and the recording's night has 364dp of picture where it had
  368.
- **The stage**, from the top edge down to the words: the sky of the night's instant through
  the window's rules (§3.9, `WindowScene.frame`, unchanged by this step: the stars that are
  there, the moon where the stars' camera puts it, the planets, the Milky Way, the hour's
  clouds), the names of the brightest things written where they stand. The place row is
  pinned over its top (§8.1b) and no name is written under it. At its foot, in one 48dp row:
  **where it looks and the hour it is drawn for** at the start (`labelLarge`, silent to a
  screen reader because the stage's own description says the same words), and **«Behind the
  clouds»** at the end, a filter chip: **a look, not a setting** (12 nov 2026). It is held in
  memory for the night it was asked on and nothing saves it, so the next evening, or the
  next launch, opens on the forecast's sky; it was a saved preference from 22 ott 2026 until
  the card became the page's hero with the verdict as its figure, and a look left on one
  evening drew stars over every covered night after it. At a type of
  150% and over the two stand one over the other (§10): side by side the chip left the line
  three words wide. A horizontal drag turns the sky; the vertical one stays the page's. Under
  the place row, at the end, **«Explore»** (Fase 16.6): the door to the whole sky (§8.8d).
- **The picture stops where the words start** (`SkyCanvas`' `stage`), and the words stand on
  the sky's own bottom colour, the colour the picture's last row already is, with the
  picture's last 40dp fading into it so a deck of cloud ends in haze and not on a line. The
  board had the words on the picture, as Today has them. Measured on the reference phone: a
  camera as tall as the 608dp canvas spans its 55° at 11dp a degree and 34° across, and the
  240dp of words and sheet cover everything under **32°** of altitude; the window looks at
  the moon whenever the moon is up, so a moon under 32° (a full moon in June stays under 27° all
  night in Milan), Venus on any evening it is still up at dark and a radiant low in the east
  would have stood behind the verdict. Stopped at the words, the camera spans 55° over 360 to 410dp by how
  many lines the night has, 6.5dp a degree and 54° across at the least, and nothing it draws
  is under a word. The place row covers its top ten
  degrees, as the card's headline did.
- **The words**, where Today has the temperature, on the page's 16dp margin: **the verdict as
  the hero's figure**, its mark and its word at `heroVerdict` (40 / 48, §5) in the verdict's
  ink, still the mark and the word before the colour (§8.7); 0dp under it the number that
  decided it, with a capital because it opens its own line («Nuvole 12%», or the reason
  there is no number yet); then the dark hours as a sentence («Buio dalle 18:42 alle 05:24»),
  both at `bodyLarge`; then, at `bodyMedium` and 4dp apart, what the moon took and the
  clearest stretch, when there is either. Every line is white at full strength with the
  canvas' halo: the secondary ones are told apart by their size, as on Today, where the card
  had them at 72%. A night with **no dark window** has a word in the verdict's place («Notte
  di luna», «Mai del tutto buio», «Buio tutto il giorno») in white and with no mark: it is a
  statement of what the night is, not a verdict, with the night's mean cloud under it. The moon's
  night says its hours and its moon as the other nights say theirs, «Notte dalle 18:30 alle 05:49» and
  «La luna è sempre su, 99% illuminata» (25 dic 2026; it said «Il cielo è scuro dalle…» and then «non
  c'è una finestra davvero buia», two lines that read as one denying the other).
- **The night's ribbon**, 20dp under the words (`NightRibbon`): dusk to dawn **in the form of
  Today's ribbon** (§4), an 8dp band with round ends and the 14dp disc, where the card had a
  34dp strip with marks of its own. One handle for the day and one for the night. The band's
  colour is the night's own (the palette's mid stop for the sun's place, leaned 12% toward
  white so that it reads as a band on a night of its own colour), **washed 28% toward
  `SkyPalette.MoonWash`** where the moon is up, by the reading's own account of the moon, and
  **leaned up to 38% toward white by each hour's forecast cloud**, read between the hours as
  the picture reads it (`nightRibbonStops`). On a night under way the hours already over are
  the models' estimate, greyed like the rest: the report's own past (`hoursSoFar`, 24 nov
  2026), and the hours a report not refreshed still holds once the clock has passed them, as
  Today calls them:
  before that the stretch from dusk to the fetch had no hours and a finger there drew a clear
  sky under an overcast. An hour the forecast does not reach (past midnight, the evening
  before, which the report no longer carries) is drawn with no cloud. It is a depiction, as Today's is: every one of these is a sentence above it
  or the reading under a finger. **The disc stands on the instant the picture is of**: now
  while the night is under way, the night's middle before it, the finger's while an hour is
  held, with «now» left as a ring; the night already spent is at 60%, as the spent day is.
  The clearest stretch is a 3dp line under the band in the pass ink; the dark window's two
  times stand under its edges at `labelSmall` (one centred label when the window is too short
  for two; the night's two times on a night the moon owns). The strip's hour ticks, its
  hanging cloud, its scatter of stars and the window's frame did not fit 8dp and are gone;
  what they said is the band's colour, the two times and the sentences.

**The ribbon answers a finger** (committente, 14 ott 2026, on the card's strip; unchanged on
the ribbon). A horizontal drag along it, or a long press on it, asks for one instant of the
night: the disc goes there, the canvas draws that instant's sky through `ChiaroMotion.effects`
(the cover and its layers slide between the forecast's hours), and **the line under the
verdict becomes that instant's reading**, «02:05 · nuvole 5% · senza luna»: the hour's cloud,
its rain from the 20% the app prints a probability at, the moon. An hour already over opens on
«Stima delle 19:40», as on Today's ribbon; an instant with no hour under it on a night that has
hours says «disegnato senza nuvole» where the cloud goes, as the explorer does (24 nov 2026).
Neither decides anything: the verdict, the clearest stretch and the night's mean cloud read
the hours ahead only. One line for one line, as on
Today's ribbon, so nothing on the canvas moves when the finger lands; a night with no line
there gets none under a finger either. The reach is the band, its times and the 20dp over it.
The time settles on the clock's five minutes (dusk and dawn reachable at the two ends): the
forecast under it is hourly, and «02:07» would be a precision it does not have. Every whole
hour crossed is a `SegmentFrequentTick`, the window's edges a `SegmentTick`. **The hour stays
when the finger lifts** (22 ott 2026), so the reader can set it and then turn the sky: the
line at the stage's foot becomes an input chip with the same words and a cross, and the cross
is the way back to the night. It stands on the stage and not among the words, where the card
had it over its strip: a chip among the words would make them a line taller on the first
touch, the stage would shrink by it and the whole picture rescale under the finger. To a
screen reader the ribbon is an adjustable control in whole hours whose state is the reading,
because the hour-by-hour cloud is information no sentence above it carries.

**The bar** (§8.1b, §8.1e): the place row is Today's own, pinned, white on the night at rest
and the page's paper from the first scrolled pixel. Its second line is **the night the page is
about, by its evening's date** («Stanotte, martedì 10 novembre», the longest form that fits,
`nightDateForms`): after midnight the night under way is still the one that began yesterday.
The night is the astronomical one, dusk to dawn, never its dark window (27 nov 2026): after a
full moon the window ends when the moon rises, early in the evening, and the page stays on the
night outside until its dawn, with «Il buio è finito» in the verdict's place (white, no mark,
as a night with no window), the night's mean cloud of the hours to come under it, the dark
hours that were and when the moon came up. It never rolls to tomorrow's night under «Stanotte».
No position pin and no pager dots: the Sky has one place at a time. Once the verdict's middle
has gone under the bar, the bar carries it, as Today's carries the temperature: the verdict's
chip (§8.7, mark and word, no number) in the page's theme, or on a night with no dark window
the word that stood in its place, plain; one announcement, «Stanotte: Bello». The status-bar
icons are white while the canvas is behind them. Two pages now stand a sky behind the status
bar and a tab switch keeps both on screen for its length, so each holds a claim on the bar
while it is on screen and the bar follows the page that arrived last (`StatusBarIcons`): the
page that left used to hand the bar to the theme after the page that arrived had taken it.

**Without a place's coordinates** the canvas keeps the night's gradient (§3.2 at −24°, lifted
by the moon when it is up) and the moon is a badge under the place row, drawn in its phase
with its percentage (full white with the canvas' halo, as every line of the hero: it was
the one left at 72% and bare until the tail of Fase 16), at 35% while a held instant has
the moon down.

**8.8c Where to look** (committente, 14 ott 2026). A row with a bearing (the photographer's
hours, the moon at dusk and its earthshine, the Milky Way, Venus, Jupiter and the pairs:
`SkySights.bearing` decides, and most rows have none) opens its page with «Dove guardare»:
a `surfaceContainerHigh` card, the compass mark (`ic_compass`, the chrome hand), «Verso
ovest», and a tonal «Apri la bussola». The compass takes the sheet's place, opened all the
way; back returns to the page.

- **The dial** turns with the phone, so its north is the world's: ticks every 15°, longer at
  the eighths and the cardinals, the four letters localized (N E S O / N E S W) with north
  in `primary`. The event's own drawing sits in the centre; a `primary` line runs from it to
  a disc on the rim where the event will be; a fixed pointer over the top of the ring is
  the phone. Before the first reading only the ring and the pointer are drawn: letters
  before the sensor has spoken would be a north the app does not know.
- **One line says what to do**, `headlineSmall`: «Gira a destra», «Gira a sinistra», «È alle
  tue spalle: voltati», «Ci sei: è davanti a te» in `primary` with a `Confirm` haptic.
  «Ahead» is within 12° and takes 18 to leave, so a hand's tremor does not flick the word.
  It is a polite live region: TalkBack hears the word when it changes, not the needle.
- **Where the phone points**: flat, the top edge of the screen (by the display's
  rotation); held up as for a photo, the back of the phone, the camera's line of sight.
  Read as a device vector carried into the world by the rotation matrix, not through
  Euler angles, which are singular exactly where a camera is held; the switch between the
  two has a gap (|up| 0.4 / 0.6) so the boundary does not flicker. **True north**:
  `GeomagneticField`'s declination for the place, because the sky's bearings are true and
  a magnetometer's are not.
- **Calibration, honestly.** When the magnetometer reports itself unreliable or low, a
  `secondaryContainer` card shows the figure of eight drawn with a small phone travelling
  it and tilting (the wrist turn), still under reduced motion, and the words for the
  gesture; it goes away when the sensor recovers. Phones report that flag unevenly and some
  never report it, so the same gesture is one tap away under the dial («La direzione ti
  sembra sbagliata?»). A field outside 20–70 µT for a second and a half (the earth's is
  25–65) is not a calibration problem: a `tertiaryContainer` card says something nearby is
  pulling the needle and to move. While either card shows, the dial is drawn at 45%: the
  needle keeps moving, it stops claiming a confidence it does not have.
- **Battery**: the sensors are registered on resume and released on pause, only while the
  compass is on screen; never in the background. A phone with no magnetometer says so, and
  the direction in words.
- **No degrees**, here as on the rows: the dial is the picture of the number.

**The hero always answers** (committente, 14 ott 2026, review point 1). A night with no
dark window used to open on four lines of bold prose and no answer. It now has a word in the
verdict's place, at the verdict's own size (`heroVerdict` since Fase 16.1; `headlineMedium`
on the card): «Notte di luna», «Mai del tutto buio», «Buio tutto il giorno». **Not a verdict
and not dressed as one**: white, no mark, no verdict colour, because the four verdicts judge
a window and there is none to judge (a red «Niente da fare» would be false on the night the
moon is the sight). Under it, as a verdict carries its arithmetic, the night's mean cloud.
**The times are a sentence** (16.1), «Buio dalle 23:24 alle 05:35» at `bodyLarge`, on the
moon's night too, with what the moon does under it at `bodyMedium`; the polar and the white
night keep their one sentence, at `bodyLarge`. The card had the times large, `headlineSmall`
under a `labelLarge` label («Finestra buia», «Cielo scuro»): on the hero the verdict is the
one large thing, as the temperature is on Today, and the label went with the card.

**The moments are grouped by day** (same review): «Oggi» and «Domani» are `labelLarge`
headings in `primary` inside the section, and the rows lose the «Domani ·» each of them
carried — four rows saying the same word pushed the time, which is what a reader scans for,
to the middle of the line. **A moment that is happening says «Adesso» where its hour would
be**, which no heading can say, with how much of it is left over its name in the accent
(«Ancora 4 h 54 min») and until when under it: its start is behind the reader, and what they
can still use is the end. When none is happening, the **first** moment with an hour says how
soon («Tra 1 h 20 min», the words Today's agenda uses) within half a day. **Within a day the
rows with no hour of their own stand after the hours** (`dayOrder`, 16.2): the moon's phase,
which the state sorts by the noon its reminder is set for, and a moment the sky skips. In a
clock column a row with no clock has no place among the hours, and at the head of the list
the moon's row stood where the next moment is looked for.

**Every moment is a row, and the next one is the first** (Fase 16.2, 10 nov 2026; from the
review of 14 ott 2026, points 2 and 3, the next timed moment had a card of its own at the
head of the section, its time at `headlineMedium`, and the others their start time at the
end of the headline). The moments, and the calendar ahead, sit in grouped `surfaceContainer`
segments, 2 dp apart, 20 dp outer corners and 4 dp inner ones, inside the 16 dp margins:
Material 3 Expressive's grouped list, each segment the agenda's row (§8.4; the list is lazy,
so a group is drawn a `Segment` at a time). The moment a reader is waiting for is the first
row with an hour (`momentsHead`) and says so over its name. It has no card: a card was the
second drawing of a moment on a page whose moments Today draws once more. A date on the
calendar is not a clock time (its rows are days out): those rows have no clock column and
the date stays in the line under the name. The **verdict line starts at the row's start**:
«✗ Niente da fare  nuvole 86%, basse» (the layer added on 24 set) is about 262 dp, and from
the row's start it has 300 at 360 and 324 at 384.

**One action, and no settings, on the page** (committente, 14 ott 2026, review point 5; in
the title since Fase 16.2, 10 nov 2026). «Aggiungi», a text button with its plus, stands at
the end of the title «I prossimi momenti», where the list it adds to begins. From 14 ott 2026
it was an `ExtendedFloatingActionButton` at the bottom end, and on a page that opens on the
night it stood over the hour and the direction of the next moment (the README's own picture
showed it). A screen reader hears the whole of it, «Aggiungi un momento». **The button does
not move the title**: its 48dp box is placed on the title's 24dp line and counts for the
line alone, so the title stands where a title with no action does and, on a wide page, the
two panes' first titles share a line; the box hangs 12dp over the air above and below, and
the finger has all 48. The list keeps 16 dp under its last row (88 while the button floated
there). The «Promemoria» section that
closed the page (the usual reminder, «even under a covered sky», and the note that
reminders can be a few minutes early or late) moved: the two preferences to Settings, group
«Promemoria del cielo», and the note into the lead picker, where the reader is choosing a
time; a moment's own picker adds that the usual reminder is changed in Settings.

**«Annulla»** (same day, point 9). An add or a removal made from an event's page closes the
sheet, and the row that appeared or vanished may be off screen: a snackbar says it («“Ora
d'oro, sera” tolto dai tuoi momenti») with «Annulla», `Long` because it carries an action
somebody may need time to reach. Undoing a removal puts the line back **as it was**, its own
lead included (`SkySubscriptionStore.restore`; `add` would forget it); undoing an add removes
it. The screen is a `Scaffold` for this (until Fase 16.2 it also lifted the floating button
over the snackbar). The catalog's
rows need no snackbar (their mark turns in place, and a modal sheet would cover one): a line
removed there and tapped again within the same sheet comes back with its lead too.

**One moon** (same day, point 6). The card, «today's moon» and the widget read the moon at
one instant, the middle of the date's astronomical night (`MoonOfTheNight`; the local
midnight after it where there is none): the screen used to print 99% on the card and 98% on
the row, measured at noon. And a phase that names a quarter carries its quarter's day and
hour, «Luna piena domani alle 18:49 · 99% illuminata»: «Luna piena» alone, the evening before
the calendar's full moon, was the name of a two-day range read as the name of an instant.

**The calendar ahead counts down** — «8 ottobre · tra 15 giorni», «oggi», «domani», up to two
months out — and «too far out to say» is said **once**, as a footnote under the section,
instead of once a row: five consecutive rows ending «La previsione non arriva ancora così
lontano» were one sentence five times, each wrapped onto a second line. A verdict refused
for the data (none yet, or too old) is said once under the section too, with the data's real
age (22 ott 2026). The page of an
event that has a night of its own offers that night's sky (§8.8d; under its row from Fase 16.9 to
25 dic 2026).
**A shower's row lasts its night** (Fase 16.11): the night of the peak is the event, dusk to
dawn, and the row is the one in front of the reader until that dawn (`SkyUpcoming`, the
moments' own rule); asked for a start still ahead, the calendar had next year's from dusk.

**How close a pair passes is said in full moons** (the tail of Fase 16, 12 nov 2026): «a
circa 6 lune piene di distanza», the degrees doubled and rounded, and «a meno di due lune
piene di distanza» under one degree. It was «3° di distanza», the last degree printed on a
row of this page: a number with no picture for a reader who never held a protractor to the
sky, where the moon's width is the one everybody has seen, and on two pairs of three the
moon is in the sight. **The pages of the guide to the events keep their degrees**: a
twilight *is* the sun six, twelve or eighteen degrees down, the page is where a reader came
to have the word explained, and three twilights told apart by «a little», «more» and «a
lot» would explain nothing. That is where Fase 16's «no degrees» stops: none on a hero, a
row, a sheet or a list, which say where and how high in words; degrees where a page
defines a thing by them.

**A «?» says why on its row** (the tail of Fase 16). A moment past the forecast's last hour
printed «? Non si sa ancora» and nothing else: a verdict without its arithmetic (§8.7). The
reason joins the row's line, as on the calendar («La previsione non arriva ancora così
lontano»); the data's age or absence stays the section's to say, once.

**8.8d The explorer** (`SkyExploreScreen`, Fase 16.6 to 16.10, 11 and 12 nov 2026) — the sky of
one hour of one night on the whole screen, from the horizon to straight up, turned in every
direction by a finger and brought closer by two, with the hour, the night, the hour's cloud
and the constellations in the reader's hand. Opened by **«Explore»**, a pill under the place row at the
end of the hero's stage (§8.8b), with the tab's own mark, in the canvas' ink at 92% with the
scrim's dark on it (25 dic 2026: it wore the dark chip of «Dietro le nuvole», which only changes
what one looks at, and the page's best door was its least visible thing); no
name is written under it, and it is drawn only where there is a real sky to open, a place
with coordinates. It hands over the hour held on the ribbon and where the stage looks, so the
whole sky opens on the piece of it the reader was looking at. The page covers the tabs' bar
and the rail (§8.12) and is the night's in both themes, as the hero is.

- **A camera of its own** (`SkyCamera`, pure, `SkyCameraTest`), because the hero's sky is three
  fixed frames wired into the shader (§3.9) and none of them can look up: the stars' camera
  is a pinhole whose rows are altitudes, and that has no row for the zenith. **The explorer
  does not go through the weather's shader.** The camera is where it looks (bearing and
  height) and how wide (the angle the window's **shorter side** takes, so turning the phone
  does not zoom).
- **The projection is stereographic**, centred where the camera looks: a direction θ from the
  centre lands `2·f·tan(θ/2)` from the middle of the screen. It holds the zenith (nothing in
  it is an altitude, only the angle from where the camera looks); it keeps shapes (it is
  conformal: the Plough at the edge of a wide field is the Plough, larger, where a pinhole
  shears it); and it reaches past a right angle, so a phone held upright with 60° across is
  over 120° tall, horizon to zenith on one screen. **No roll**: the horizon is level through
  the middle and the zenith straight above it, always; looking straight up after facing
  south, the south is at the foot of the screen and the north at its top, as for someone who
  leaned back.
- **The field** runs from **15°** (the catalogue stops at the sixth magnitude and the app has
  nothing fainter to zoom onto: at 15° a phone holds some sixty stars and the Pleiades fill a
  thumb) to **90°** (170° top to bottom upright: the whole sky overhead, from one horizon to
  the other); it opens at **60°**, the hero's own scale. **The stars a field draws** stop at a
  magnitude that keeps them about as many on a dp of screen: all 5 080 up to 60°, then
  `6 − 4·log10(field / 60)`, 5.3 at the widest, because the count triples a magnitude and a
  field twice as wide holds four times the sky; a zoom that only made the dust denser would
  hide the figures in it. A light is drawn the fourth root of the zoom larger (1.4 at 15°, 0.9
  at 90°): a star is a point at any zoom, and a screen that came closer and drew every dot the
  same would not look closer.
- **A drag carries the sky**: the direction under the finger stays under the finger, exactly
  (the closed form of a camera with no roll: the bearing from how far across, the height from
  the turn that is left), wherever the camera's limits allow. They are two: straight up, and
  the floor, the height that puts **the horizon on its line**, which is also how it opens.
  The line is the page's (16.7): **12dp over what stands on the ground**, the panel and the
  row of buttons over it, read off where the page's foot starts (`horizonShare`), never lower
  than 0.82 of the window's height (the floor of a page with nothing tall at its foot, and of
  a wide window, where the panel is a card in the corner) and never as high as the middle of
  the screen (0.56 at most: a floor at the middle is a camera on the horizon). On a phone
  held upright it comes out near seven tenths. The floor depends on the field, so **widening
  the field never lets the ground in**: the horizon stays on its line and the sky opens over
  it. The ground is what the controls stand on and no more. A pinch keeps the sky between
  the fingers where it is; the **two buttons** on the ground at the end (48dp, a minus and a
  plus as strokes on the scrim, side by side) are the pinch for one hand, half as much again
  a press, each disabled at its end.
- **What is drawn**, bottom to top, on a plain canvas: the palette's own gradient for the
  sun's altitude, the moon and the hour's cloud (§3.2), the zenith's colour at the zenith and
  the horizon's on the horizon; the **Milky Way**, the shader's model (§3.9) as a grid of
  120 × 9 directions along the galactic plane filled in one call; the **constellations'
  lines** where the reader wants them (below); the **stars** the field holds, each
  where the engine puts it, with the hero's brightness, radius and tint
  (`SkyPalette.StarCool` to `StarWarm`), the ones from about the second magnitude up in a
  glow of three faint discs (a hard disc of 3dp reads as a button); the **four planets** by
  the hero's rules; the **moon** at 11dp with its phase turned toward the sun as the place
  sees it, the dark part the sky's, with the earth's light at 14% on a thin crescent in the dark
  (the hero's rule, §8.1c, 24 nov 2026; this paint mixes colours and the shader light, hence
  two strengths for one look), never darker than the sky, and the face warmed near the horizon
  in the dark as the hero's is; the lit part keeps under it the layer the whole disc wore, so
  under a veil it is as bright as it was;
  the sun, on the night of a place that has it up; then **the ground**, everything outside
  the horizon's circle (a stereographic projection draws the horizon as a circle, the sky
  inside), which hides what is under the horizon exactly; **the horizon's line** with the
  eight directions written over it in words, each on its tick; and **the names**: the moon
  with its phase, a peak night's radiant, the planets, and the named stars (the thirty-one of
  `NamedStars`: the window's eighteen of §3.9, the rest of the thirty brightest, the Pole Star)
  down to the first magnitude at the widest field and all of them from 45° in, the Pole Star
  at any field, by the window's own placing rules, none on another, on a direction's word or
  under what stands over the sky.
- **What shows is the hero's rule** (`starsShown`, `planetsShown`, `milkyWayShown`, one
  function each for the shader and for this canvas): the dark, the moon and **the hour's
  cloud** (16.7). The cloud is **one even veil**, the honest minimum, decided by looking at
  it: the forecast's cover for the hour, read between the hours as the hero reads it
  (`betweenHours`), takes the stars and the planets by the open sky squared and the Milky Way
  by its cube, lays the palette's overcast on the sky's colours, and pales the moon to the
  patch a covered moon is (a fifth of the disc left under a full cover, the glow gone first).
  At 100% the sky is flat, with no star and no figure, and the number beside the hour says
  why. The shader's deck on a free camera is another piece of work and is not here: a veil
  says how much of the sky is taken and does not pretend to know where. **«Dietro le
  nuvole»** is the hero's chip (§8.8b) and **this page's own switch** (12 nov 2026): it opens
  as the hero's picture was, as the page opens on the hero's hour and direction, and from
  there it changes this page alone and is not saved; on, the picture has no cover
  and the words keep the forecast. It is drawn only where there is a cover to take off.
  **Where the forecast has no such hour the sky is drawn without clouds and the line beside
  the hour says so and why**, never as a clear sky nobody forecast: «Disegnato senza nuvole:
  la previsione non arriva a questa notte», «…: questa notte è passata», «…: non c'è una
  previsione».
- **The constellations** (16.7, the data of 16.5): **«Costellazioni»**, a switch, on until
  the reader turns it off and remembered (`skyConstellations`): five thousand dots with no
  figure in them are dust to a reader who cannot name one. **The lines** are a hairline (1dp,
  the canvas' white at 0.3) under the stars, each segment between the two catalogue stars it
  joins and **stopped 5dp short of both**, so a line leads to a star and does not run through
  it; one call draws them all. **The names** are a region's and not a light's: `labelSmall`
  in capitals, spaced 1.2sp, at 0.62 of the white, centred on the point the source writes
  them at, the way a map writes a sea, so «LIRA» is not read as a star beside «Vega». Which
  are written follows the source's rank (16.5): the twenty-two a reader looks for first at
  any field, the next twenty-four from the resting field (60°) in, all eighty-eight closer
  than 45°. They are placed after the moon and the planets and **before the stars**: a reader
  who turned the figures on asked for their names. Lines and names fade with the stars they
  join and are gone where the stars are (by day, under a closed sky): a figure traced over a
  sky with no stars in it would be a chart, and this page is the sky.
- **The panel** at the foot (16.7, board 3) is **when** this sky is, on the canvas' dark at
  0.9 with its top corners rounded at 20dp. Top to bottom: **the hour**, `headlineMedium` in
  tabular figures, with **the hour's cloud** beside it on its baseline (`bodyMedium`), or the
  reason there is none; **the night's ribbon**, the hero's own (`NightRibbon`, §8.8b: the
  same band, the same finger, the same reading to a screen reader), its disc on the hour
  shown and «now» left as a ring while another hour is held, and **no disc when the hour is
  not the ribbon's** (16.9: a row of «Da vedere» can take the page to Venus in the dusk,
  before the astronomical night begins; the hour is printed over the ribbon, and a disc
  held at the ribbon's nearer end would point at an hour the page is not showing); and
  **the night**, «Stanotte,
  mercoledì 11 novembre» or «Notte di giovedì 12 novembre» (the longest form that fits,
  `titleSmall`), between two arrows that step to the night before and the night after, itself
  the button that opens the system's date picker, where a day is the evening a night begins
  on, from a year back to five ahead. **A white night's ribbon runs from sunset to
  sunrise** (`SkyStateBuilder.exploredNight`, the explorer's alone: the hero's white night
  stays a statement with no ribbon), because the ribbon is this page's one handle on the
  hour; the band is the twilight's own colours, its two times the sun's, and «Mai del tutto
  buio» stands under it. A date with no sunset in it, and the polar night, have no ribbon,
  and the panel says which sky that is in its place. On a window 600dp wide or more the panel is a card
  400dp wide in the corner and the sky keeps its floor.
- **Its time.** A night and an hour of it. With no hour held, the sky is the night's own
  instant: now while tonight is under way, and then it **follows the clock, a minute at a
  time** (a «now» twenty minutes old is a sky five degrees off), the night's middle
  otherwise. An hour held on one night goes with the reader to another at the same time on
  the clock, if that night has it. **The way back** stands on the ground beside the zoom,
  only where there is somewhere to go back to: «Adesso» while tonight is under way, from
  another night or another hour; «Stanotte» before dusk, from another night. The camera does
  not move when the hour does: the sky turns under it.
- **The switches stand at the top**, under the line that says where the camera looks, as
  chips on the scrim in the hero's own form (they wrap to a second row where the window is
  narrow); the time is at the foot. What the page draws is set up there; when it is drawn
  for is under the thumb.
- **«Punta il telefono»** (16.10) is the third switch, drawn only on a phone that has a
  compass (a magnetometer, and the fused rotation or the accelerometer to know which way is
  down: §8.8c's own sensor, asked to aim). On, **the camera is the phone's**: it looks where
  the back of the phone points and as high (`CompassMath.aim`), the field stays the
  reader's, and the page draws when the phone moves. **The height** is the back's own, exact
  at any tilt. **The bearing** is the back's up to 60° of height, where a phone tilted
  sideways changes nothing; from 60° to the zenith it slides to the screen's top edge turned
  round, because straight up the back has no bearing and a degree of tremor would spin the
  sky round the compass, and there the picture lies on the screen the way the screen lies
  under the sky; under the horizon the same, mirrored, so a phone lying flat points where
  its top edge points, as §8.8c reads it. True north by the place's declination, as there.
  **Steadied** (`SteadyAim`): a low-pass whose weight grows with how far the phone has moved
  (a twenty-fifth a reading within half a degree of where the sky stands, a third from five
  degrees off, at the sensor's fifty readings a second), and a step of a twentieth of a
  degree, a pixel at the resting field, under which nothing is said: a phone in a still hand
  or on a table asks for no drawing. The first reading does not throw the sky: the camera
  glides there in the 450 ms of a thing pointed at (at once with reduced motion), and after
  that it is the reading. Under the camera's floor the phone is pointing at the ground and
  the sky stops on its horizon. **A finger that drags the sky takes it back** and the switch
  goes off, as do the four actions the sky offers a screen reader; **two fingers and the two
  buttons change how close** and leave where it looks to the phone, the finger still down
  when the other lifts included (16.11: a touch that has been a pinch is one to its end, or
  the last finger's wander dragged the sky and took it back); **a tap on a thing opens
  its sheet and the camera stays the phone's**, neither closer nor turned; a row of «Da
  vedere» asked to be taken to its thing, and the switch goes off. **A mode, not a
  preference**: off every time the page is opened, and kept only with the page's own saved
  state (a rotation, or a page the system brings back as it was left), so the sensors are
  lit by a touch and never by a setting; they are registered while the switch is
  on, the page is in front and no sheet covers the sky, and released otherwise; the screen is
  kept lit while the switch is on, because a reader holding the phone up is looking and not
  touching. When the compass reports itself unreliable, or its field is not the earth's, **a
  box under the switches** says so in §8.8c's own sentences (the panel's scrim, 12dp corners,
  `labelLarge` over `bodySmall`, a polite live region) and goes when the reason does. The
  step asked for it **to be tried on a phone before it was kept**; the committente took the
  trial as done on 12 nov 2026 (PLANNING, «16.11») and the switch stays.
- **A thing pointed at** (16.8, board 4). **A tap takes the nearest of what this sky names
  within 24dp** (`ExplorePick`), measured to the edge of what is drawn: the moon from its
  limb, a planet, one of the thirty-one named stars, a radiant, and a constellation's name
  from its box, so a finger on Vega is Vega and a finger on «LIRA» beside it is the Lyre. A
  light answers while it shows enough to be named (`DomeLook.NamedFrom`); a star with no
  name answers nothing, because there is nothing true to say about it. **The camera glides
  to it** in 450 ms (at once under reduced motion; a finger on the sky ends the glide where
  it is), **closer**: to a field of 35° for a light, never wider than the resting 60° for a
  constellation, never further than the reader already was; the thing is brought to the
  middle of the sky the sheet leaves (0.34 of the height on a phone, beside the card on a
  wide window). **The camera is aimed with the highest horizon a foot can ask for** (0.56,
  16.11): the sheet is taller than the panel whose place it takes, and aimed over the
  panel's line a thing low in the sky (Saturn an hour after it rose, at 13°) stood behind
  its own sheet. On the reference phone a light from about 8° up now clears the tallest
  sheet with its ring; lower, the sheet says it is low and the roofs are in the way. **A ring** is drawn round a light, 13dp, the canvas' ink at 0.85, 1.5dp of
  line and nothing filled (the moon's stands 7dp off its limb); its name is written outside
  the ring; a constellation has no ring, its name is the mark. **The sheet** (`ObjectCard`)
  stands at the foot **in the time panel's place**, on the panel's own ground (the canvas'
  dark at 0.9, 20dp corners), at most 0.62 of the height and scrolling inside past it; while
  it is open the hour stands still and the sheet says which hour it is. Top to bottom: **the
  name** (`titleLarge`) with the cross that closes it; **what it is and where it stands, in
  words** (`bodyMedium`, quiet): «Pianeta · a sud-ovest, a metà cielo», the direction to the
  eighth of the compass and the height as a third of the way up (`SkyHeight`: «in basso», «a
  metà cielo», «in alto», and «sopra la testa» with no direction), never a degree; **the
  hour's sky as a verdict chip** (§8.7) with its number and its hour, «Bello · nuvole 12%
  alle 23:00», by the thresholds a row's window is judged by (`SkyVerdictEngine.ofWeather`);
  where the forecast has no such hour, **the panel's sentence stands in the chip's place**
  («Disegnato senza nuvole: la previsione non arriva a questa notte», quiet, 16.11), because
  the sheet covers the panel that said it and a night opened on a thing from the calendar
  was a clear sky with no word; **three boxes**, «Sorge», «Più alto»,
  «Tramonta» (the ink at 0.08, 12dp corners: label, the time in `titleMedium` tabular, the
  direction, and for the highest point the height too), each read as one sentence, and only
  the ones that are true: a thing that never sets from here has «Più alto» alone and the
  sentence «Non tramonta»; **until when it is worth looking** (the floors of the «Da
  vedere» list: 5° for the moon and Venus, 20° for a cluster, 10° for the rest) and **what
  the eye makes of
  it**, for the moon, the four planets and a radiant. Then **the bell**, only where the
  catalog has a line about the thing: Jupiter, Mars, Saturn (their night), Venus (the
  evening or the morning star, by the side of the night the reader is on), a radiant (its
  shower's peak, «Avvisami la notte del picco»). «Avvisami le sere in cui si vede bene»
  («le mattine» on the morning star's line, 16.11) adds the moment to the reader's own
  with a reminder that can ring (the usual lead, or the catalog's thirty minutes where the
  usual one is «mai»); set, it is filled, reads «Ti avviso…», and a tap clears the reminder
  and leaves the moment; set on a phone that does not let Chiaro notify, it says so under
  the button. And **«Cos'è, in una pagina»**, the moment's page of the guide (the moon's is
  «La luna di oggi»). **The moon has no bell, a star and a constellation neither bell nor
  page**: the sheet does not feign what the app does not have. A tap on empty sky, the
  cross and the back gesture put the panel back. For a reader who cannot point, the moon,
  the planets and the radiant on the screen are actions of the sky's own («Apri: Saturno»).
- **«Da vedere»** (16.9, board 5; `WorthSeeingSheet`, the list of 16.4): what the night the
  page is on holds, and at its head the night itself. Opened by **a chip at the end of the
  top row** (the canvas' ink at the chips' fill, `labelLarge`), it is **a bottom sheet in the
  app's theme**, as the calendar is: a list to choose from and not a part of the sky, where
  the sheet about a thing is in the page because there the sky stays in the reader's hand.
  Top to bottom: the title (`titleLarge`); **the night as chips** that wrap, «Stanotte», the
  night after («Domani», or «La notte dopo» past midnight with tonight under way, when
  tomorrow is the day the reader is already in), the nights of the next three events ahead
  that have one, each by its name and date («Geminidi · 13 dic»), and the calendar («Un'altra
  notte», or the date when the night is one the reader picked), the chosen one filled with
  its check; the night's date in full (`titleSmall`); where the forecast has no clouds for
  that night, **why the sky behind is drawn without them** («La previsione non arriva a
  questa notte: il cielo è disegnato senza nuvole»); one quiet line that says what the hour
  of a row is («Ognuna all'ora in cui sta più in alto»); then **the rows, the agenda's own**
  (`TimelineRow` in a segmented group, §8.4): the hour it stands highest in the clock
  column, the drawing (the moon as its phase of that night, the star for a planet, the
  falling star for a radiant, three stars for a figure and the Milky Way), the name, and
  under it two lines, **where it stands then, in words** («A sud, a metà cielo»; the moon's
  phase and «Ammasso di stelle» before it) and **the stretch it is worth looking in**
  («Dalle 18:03 alle 02:37»). **The sheet's night is the page's**: a chip turns the sky
  behind the sheet to that night, because a list about a night the sky is not showing would
  be a second night on one page. **A moon the phase calls new and the eye can see is a thin
  crescent**: the phase's name is the day's and «Luna nuova» owns a day and three quarters
  either side of the instant, so from one part in a hundred lit (the list's own floor) the
  row and the moon's sheet say «Falce sottile, 3% illuminata», and the row draws the
  crescent of its side, waxing after the new moon and waning before it, never the new
  moon's empty circle. **A row closes the sheet, takes the page to the row's hour
  and turns the camera to the thing**, with the sheet about it: the same glide and the same
  sheet as a finger's. Two rows are things no finger can land on, and the sheet knows them
  from the list alone: **a figure** (the Plough, the Summer Triangle, the Pleiades: stars
  and not a written name), with **one ring round all its stars**, from its middle to the
  furthest of them and 14dp of air, and no bell and no page, like a constellation; and **the
  Milky Way**, with no ring (the band is the mark), the bell and the page of its own moment.
  Their «until when» is the row's own stretch, so the sheet and the row say one hour. A
  night with nothing on the list says so in a sentence, never an empty sheet.
- **From the calendar ahead** (16.9, board 2): on the page of an event of «In arrivo» that has a
  night of its own (a shower, an eclipse of the moon, a full moon, two bodies together;
  `SkyEventNights`), **«Il cielo di quella notte»**, a block in the form of «Dove guardare» with the
  row's own date and the button «Guarda il cielo» (25 dic 2026, committente). It was a text button
  under the row: the same words three times in six rows, and a list at two heights. The page closes
  as the sky opens. It opens this page on that night, at the event's hour where the
  hour is the sight (an eclipse's middle, the instant of a pair) and otherwise at the hour
  the list has for the thing, turned to the thing with its sheet open, with no glide: the
  page is simply there. A date (a solstice), a day's event (an eclipse of the sun) and a sky
  with nothing of its own in it (a new moon) have no link.
- **Every place is the engine's.** The stars are turned from their catalogue places by one
  rotation, read off `AstronomyEngine.starHorizontal` at the three axes of the catalogue's
  frame, and `SkyDomeTest` asks the engine for every star again and finds each within a ten
  thousandth of a degree: there is no second copy of the sidereal time.
- **It draws when the camera or the hour changes, and at no other time** (Fase 16's rule for
  the battery). Nothing in this sky moves by itself, no twinkle and no drift, and the cover
  does not ease from one value to the next as the hero's does: the sky is worked out once for
  the instant (`SkyDome`, `DomeLook`) and the camera only places it. Following the clock is
  one frame a minute. `SkyExploreScreenTest` holds the page to it: a minute and a half of
  looking, with the clock still, asks for no drawing.
- **At the top**, the cross that closes it, **where the camera looks**, «Verso sud-est»
  (`titleMedium`, one line), or from 80° up «Dritto sopra la testa», where the bearing is the
  side of the screen's foot and not where anybody is looking, and at the end the chip that
  opens «Da vedere». To a screen reader the sky says the
  same line and carries **four actions**, turn left, turn right, look higher, look lower: a
  drag has no other form (§10).
- **What takes a touch** (the tail of Fase 16). The sky takes every touch that does not land
  on a control or on a ground of its own. The rows of controls (the top row, the switches,
  the row of the two buttons) are as wide as the screen and bare between their buttons: the
  buttons take their own taps and **the sky beside them is sky**, so a named star there
  answers and a tap there closes the sheet. **The time panel and the sheet are grounds**: a
  tap on them is theirs, and so is a finger that lands on the panel and moves, which used to
  reach the sky under it, turn it, and take it back from a phone that was pointing. No name
  is written under any of them, as before (the boxes the painter keeps out of).

**8.9 RuleSentence** — the alert builder as a sentence of tappable chips: *Notify me when*
`[rain, next 6 h]` *is* `[above]` `[70%]`. Every chip opens a picker; no free-text field
for a value with a range, which is how the earlier app's "a syntax error is not writable" property
survives into a UI with no syntax. The one free-text field with a rule is the name, and a
name is one rule's (15.4, 28 Oct 2026): typed while another rule has it (case and the blanks
around aside), the field turns to its error state with «Un altro avviso ha già questo nome.»
as its supporting text, and on closing the rule keeps the name it had, as it does with an
empty one. The name is the card's title and the notification's: two «Bici» confuse before
their history does. The field says it while it is typed and the close does not argue, because
a sheet that refuses to close over a name is a trap, and a dialog about it is a second screen
for a word.

**The value chip's slider thinks in the reader's units** (15.5, 28 Oct 2026), and the rule keeps
its °C, km/h and hPa: °F −22…113 a degree a step; mph 0–75 and knots 0–65 by five, m/s 0–35 by
one, the Beaufort forces 0–12 (gusts to 95 mph, 40 m/s, 80 kn); inches of mercury 28.0–31.0 by
a tenth, mmHg 710–790 by five. In metric the grids are the ones of before. Until then the slider
walked 1 °C a step under a Fahrenheit label («53,6°», «55,4°») and 5 km/h under a Beaufort one,
several positions to one force. A threshold the grid does not hold (saved in another unit)
reads as it is, «44,7 mph», until the thumb moves: a look rewrites nothing. The slider draws its
tick marks up to twenty steps (humidity, UV, the forces) and none past that: 74 marks under a
temperature and 99 under the millimetres were a comb, and the snap to the step is kept by hand.

**«Dove»** (15.12, 29 Oct 2026), under «In che orari» and in its grammar: `titleMedium`, two
`FilterChip`s, a `bodySmall` line in `onSurfaceVariant` that says what the choice does. «Il luogo
attivo» («Segue il luogo che hai aperto, ora Milano.») and a saved place, whose chip reads «Un
luogo salvato» until one is chosen and the place's name after («Vale sempre per Torino, qualunque
luogo tu abbia aperto.»); either chip opens «Dove vale», a sheet in the grammar of «Cosa
guardare»: «Il luogo attivo» first with the place it means now, then the saved places in the
reader's order with their region, the chosen one marked with the check. Never the position: it
is the active place by definition, and a rule bound to a fix would follow the reader anyway. Not
drawn while there is nothing to choose (no saved place, and the rule follows the active one). A
place gone says so on the line in `onSurface`, «Bormio non è più fra i tuoi luoghi: scegli dove
vale.», with neither chip selected. Rendered in both themes at 384 dp.

**8.9b The Alerts screen** (design review, 23 set 2026) — until then four loose switch rows of
three and four lines each, a row with a switch for the warnings under a group title of the same
words, and five more rows of templates: the densest block of text in the app, with nothing on it
that said which row was which before it was read. Now:

- **When they arrive**, first and only while a timed alert is on: twenty-four hours as a 10dp
  track with the windows the timed alerts come in — the morning summary 6–12 and the evening one
  18–23 painted with the sky of their hour (§3.2 middle stops, a depiction as the ribbon is), the
  bulletin 15–17 too since 25 dic 2026 (the low sun's, 8°; until then it was the yellow level's own
  colour, a yellow bar under «Nessuna allerta» on the page where that yellow is a grade) — each with its drawing over it, "now" as the ribbon's disc, the
  hours 0 · 6 · 12 · 18 · 24 under it, and on a line of words the alerts that come whenever the
  weather does. It answers what a list of switches cannot: when will this phone make a sound.
  One content description reads the windows.
- **Groups on one rounded ground** (`surfaceContainerLow`, 24dp corners): the warnings' switch
  with the level it starts from, and the four ready-made alerts, hairlines between rows starting
  where the text starts. Every row carries **its drawing** from the weather family (36dp; faded to
  40% while its switch is off, so a group says which rows are on before a switch is read), its
  title, **what it sends** in one sentence, and **when and how often** on a line of its own in the
  accent — the tail the four-line sentences used to end on.
- **The all-clear is an answer**: a check in `primary`, «Nessuna allerta» at `titleMedium`, the
  zone on its own line and the bulletin's hour under it, a chevron because it opens the bulletin.
  The three waiting states wear the same card with an info mark. Still the neutral ground, never a
  warning colour for the absence of a warning.
- **The rule cards** take the same 24dp shape and a drawing of what the first condition watches
  (frost for a temperature that must fall to zero, and since 19.3 for the ground frost,
  `next_Nh.frost`), faded while the rule is off.
- **The ideas live in the FAB's sheet** (14 ott 2026). They were cards in a sideways row
  (176 × 204dp) at the foot of the page until then, and later only while «I tuoi» was empty.

**In the Sky's shape** (committente, 14 ott 2026, the Alerts review, points 1 to 6). The design
review of 23 set gave the screen its groups; the Sky's review of 14 ott gave the app a second
way of grouping, and Alerts now follows it:

- **Segments, not one ground** (point 1). The warnings' switch and its level, the four
  ready-made alerts and the reader's own rules are `SegmentedGroup`s
  (`ui/components/SegmentedGroup.kt`, where the Sky's `segmentShape` now lives too): one
  `surfaceContainer` segment a row, 2 dp apart, 20 dp outside and 4 inside, and no hairlines.
  A rule is a segment of «I tuoi», no longer a loose 24 dp card. Settings moves with it
  (§8.15). A card that stands alone (the day strip, the bulletin's answer, the ideas) takes the
  Sky's card corner, 28 dp, and the ideas the segments' ground.
- **A warning in force leads** (point 2). Avvisi drew Today's banner, 12 dp and `titleSmall`:
  smaller than the all-clear card that takes its place on a quiet day. It is now a 28 dp card on
  the level's container, in the level's ink: the mark and the zone at `labelLarge` with a
  chevron, the hazards at `headlineSmall`, the days at `titleMedium`, who said so at
  `bodyMedium`, one sentence to TalkBack. The all-clear and the three waiting states are the
  same 28 dp card on `surfaceContainerHigh`, the Sky's next moment's ground. Today keeps its
  banner.
- **The hours in a column** (point 3). A ready-made alert with a window says it over its switch,
  `titleMedium` tabular, end-aligned: «15–17», «6–12», «18–23», so the group's hours read down
  its end edge as a day's times do on the Sky. Beside the title they did not fit: the text column
  is 180 dp at 360, and «Il riepilogo del mattino» broke in two. The two alerts that come at any
  hour have none. How often closes the description, in its ink («… pioggia. Una volta al
  giorno.»), where it was an accent line that broke over two and three lines.
- **One type scale, the Sky row's** (point 4): a row's name at `bodyLarge`, every line under it
  at `bodyMedium` in `onSurfaceVariant`, a card's label at `labelLarge` in `primary` («Quando
  arrivano»), and «Parti da un'idea» as a heading inside «I tuoi» in the grammar of «Oggi» and
  «Domani». An idea's title is `bodyLarge` too.
- **A rule wears its idea's drawing** (point 5): a rule whose conditions are still an idea's
  takes that idea's drawing, by the same match that marks the idea «Già aggiunto». «Bici» was
  under a thermometer and «Corsa» under raindrops; the first condition decides only for the rest.
- **The sentence scans** (point 6): two conditions on one quantity are one phrase,
  «la temperatura adesso fra 5° e 26°» for the inclusive pair and «sopra 0° e sotto 5°» for the
  strict one, with the quantity said once; the thresholds are set in `SemiBold` and `onSurface`
  over the quiet sentence (`RuleText.sentenceParts`). The words change, the rule does not, and
  the notification's own lines (one a condition, each with its reading) are untouched.
- **The Sky row's measures, not only its type** (15.7, 28 Oct 2026; the review's point 10).
  `AlertRow` and `RuleCard` spend what `SkyRow` spent (the Sky's row until Fase 16.2, when
  the moments took the agenda's, §8.8): 12 dp from the row's edge to the drawing,
  12 between the drawing and the text, 8 above and below, 72 the least a row is (`ListRow` in
  `ui/components`, one object for the two tabs, not two copies). They spent 16, 14 and 14 with
  no floor, and the twin lists had two densities. (Since 12 nov 2026, «In Today's shape»
  below: 12 above and below, and the drawing at 34.) The drawing stays at **36 dp**: the Sky's 51
  is for a column of sunrises and moons compared with each other, and a thermometer at 51 is a
  poster. Rendered side by side before keeping the 12: the 36 dp drawing at 12 from the edge does
  not float, its ink sits where the Sky's does, and the text columns start at 76 dp on Alerts and
  91 on the Sky at 384. The switch keeps its 16 at the end: unlike the bell it has no 48 dp box
  of air. **«Scattato l'ultima volta» says its day as the bulletin's hour is said** (point 11):
  «oggi alle 7:12», «ieri alle 7:12», «il giorno 25 ott alle 7:12» beyond that (`RuleText.firedAt`,
  the day only when it is not today, as `WarningText.issued`), where the head of the card said
  «di ieri alle 14:34» and this line «27 ott, 07:12». **«Cosa guardare» is a sheet** with four
  headings — «Adesso», «Prossime 6 ore», «Prossime 12 ore», «Oggi», the first word of every
  variable (`RuleText.variableGroups`) — in the grammar of the ideas' sheet: the heading at
  `labelLarge` in `primary`, the catalog's rows on the sheet's ground, the chosen one marked with
  the catalog's check in `primary` and `selected` for TalkBack, the question at its head at
  `titleMedium` because the chip that opens it says the variable, not what the list is for. It
  was a dialog of thirty-one radio buttons in the registry's order.
- **Tomorrow: a fifth group and an idea** (15.9, 29 Oct 2026; the review's «what a premium app
  has»). «Cosa guardare» gains «Domani» after «Oggi»: the same seven facts read off the row dated
  tomorrow (`tomorrow.*`: the high, the low, the rain's chance, the UV, the millimetres, the snow,
  the gusts), in today's order, so the two groups read line for line. The ideas gain «**Neve
  domani**» (tomorrow's snow at least 5 cm, any hour) after «Ghiaccio domattina», which stays on
  the next twelve hours: ice is a question about tonight, snow one about a date. It wears the
  snowing cloud (`ChiaroIcons.snowfall`), not the snowflake of the ice beside it in the sheet,
  and so does any rule on snow, so a rule made from it keeps its drawing when its threshold
  moves. A card's drawing reads a temperature by the variable's kind, where it looked for «temp»
  in the id: a day's high and low fell through to the cloud.
- **How much in the next hours** (15.10, 29 Oct 2026; the review: «quanto» is the difference
  between the umbrella and the boots). «Prossime 6 ore» and «Prossime 12 ore» gain two lines
  each after the rain's chance: «i millimetri di pioggia» and «la neve», the sums over the
  window's hours (`next_6h.precip_mm`, `next_12h.snow_cm`, …). **The next six hours are the hour
  you are in and the five after it**, for every variable that names them: the first six cells of
  Today's strip, «Ora» first, read by their instants. Until then the window left out the hour
  under way — the Bike's «rain in the next 6 hours» did not see the rain falling now — and held
  seven hours at the top of the hour; a peak in the hour under way is said as now. The rain is
  the total less the snow's water, the split the hour's state reads (STATES §1), so a night of
  snow never fills an umbrella rule; an hour of the window without its amounts, or a window the
  report does not cover whole, makes the rule skip, never a short sum. `{trigger.time}` is the
  hour each one peaks in. The slider: 0–50 mm by one on six hours, 0–100 on twelve (a day's own
  range), snow 0–50 cm on either; no ticks, past twenty positions.

**The Sky's structure** (committente, 14 ott 2026, the Alerts review, points 7, 9 and 10). The
page now behaves as the Sky did then: an answer at the head, one action as a FAB, «Annulla» in place
of a confirmation. (The Sky's action moved into its section's title with Fase 16.2, §8.8b;
Alerts' followed with its review of 12 nov 2026, «In Today's shape» below.)

- **A hero that always answers** (point 7). One 28 dp card on `surfaceContainerHigh` leads the
  page, where «Quando arrivano» (a diagram to decipher) stood over a separate status card. On top,
  the warnings' answer, one skeleton for every state: a mark and the issuer at `labelLarge` (with
  the chevron when it opens the bulletin), the answer, then what backs it, the zone last and small
  (25 dic 2026; the zone led, and «Nodo Idraulico di Milano» is a title only the issuer reads). A warning in force
  paints that block across the card's width in the level's container and ink (point 2's card,
  now the head of this one); «Nessuna allerta» is `headlineSmall` on the card's ground; the three
  states that wait on something say their reason at `titleMedium` under «Allerte ufficiali». Under
  the answer, only while a timed alert is on: **the window the phone may ring in next**, in the
  shape of the Sky's next moment (its drawing, «Il prossimo, oggi», «Adesso» or «Il prossimo,
  domani» in the accent over its name at `bodyLarge`, the hours at `titleMedium` tabular at the
  end), and the day strip under it, no longer a card of its own nor labelled. A window and not an
  alert: the screen cannot know whether today's summary has already come, so it names the hours
  it may, never a promise (`nextWindow`). The bulletin's window is named «Il bollettino»: the
  switch's «Avvisami delle allerte» is a command, not the name of something that comes.
  **The bulletin's window is the place's, not the switch's** (15.2, 28 Oct 2026): drawn, on the
  strip and over the switch, only for a place in a zone the issuer grades (`warnings` not
  `Unavailable`): abroad the card said «disponibili per i luoghi in Italia» and «Il prossimo,
  oggi · Il bollettino · 15–17» right under it. And the one arrival the screen can see is
  skipped: with today's bulletin in hand its window is spent, and the row names the next that
  can still ring («Il prossimo, oggi · Il riepilogo della sera» at four over a bulletin of
  14:34, where it said «Adesso · Il bollettino»); the summaries' windows are never spent,
  because the screen does not know whether a summary came. The switch's own line says the
  hours in words, «Di solito tra le 15 e le 17», where «in quella fascia» pointed at a column
  TalkBack does not read with it.
- **The day strip wears the night strip's marks** (point 8; the Sky's strip of the time, a
  ribbon since Fase 16.1, §8.8b): a 5dp tick at every whole hour from
  1 to 23 on the track's floor, `onSurface` at 30%, and "now" as a 1.5dp line through the track
  with a 2.5dp dot under it, in place of the daylight ribbon's disc. Nothing else of point 8: a
  lane with the reader's own rules' hours would repeat their cards, and say when a rule may speak
  rather than when it will.
- **One sentence under the strip, and no legend** (15.6, 28 Oct 2026). The line «In qualunque
  ora, se serve: Maltempo in arrivo · Pioggia nelle prossime ore · i tuoi avvisi» went: it repeated
  the titles of two switches a thumb's length below, and «i tuoi avvisi» was true only of the
  rules with no hours of their own. What stays is the quiet hours, «Dalle 22 alle 7 arrivano senza
  suono, tranne le allerte rosse e i promemoria del cielo», `bodySmall` in `onSurfaceVariant`,
  without the «(tratteggio)» that named the dash: a legend that explains a drawing in words is
  what the guide forbids itself (VISION §5.7), and the dash is under the hours it means.
- **«Nuovo avviso» is the FAB** (point 9; **until 12 nov 2026**, when it became «Aggiungi» in
  the title of «I tuoi», below: what this point says of the sheet and of the one way in still
  holds): extended at the top of the page, the icon alone once
  the list scrolls, gone at the ceiling (the sentence at the foot of «I tuoi» says why). It opens
  a sheet in the catalog's grammar: «Da zero» first (the blank idea, renamed from «Nuovo avviso»,
  which is now the FAB's word), then «Parti da un'idea» and the ideas as rows, the drawing in
  front and `+` or `✓` after; a row already added is inert and says «Già aggiunto» to TalkBack.
  The rows sit on the sheet's ground (`ListItem`'s default `surface` striped it, rendered). The
  FAB is the only way in: an empty «I tuoi» is one line at `bodyMedium` in `onSurfaceVariant`,
  «Gli avvisi che scrivi tu, per quello che fai: «Nuovo avviso» parte da un'idea o da zero.», so
  the title does not stand over nothing (§1.1). Until 14 ott 2026 the sideways row of idea cards
  was that empty state, and the page changed shape at the first alert (the committente saw it
  on device: two ways in to the same sheet, then one).
- **The message's placeholders are words on a chip** (15.8, 28 Oct 2026; the review's point 9).
  The saved message keeps `{current.temp_c}`, the engine's and the notification's; the field
  paints it as its phrase, «la temperatura adesso», on a chip of `secondaryContainer` with
  `onSecondaryContainer` ink and a thin space each side, and the id has no inside on screen:
  the arrows step over a chip, a tap lands on its nearer edge, a backspace after it takes the
  placeholder whole. Since 10 Dec 2026 that is the field's own doing: the field holds the
  saved text in a state and `PlaceholderChips` (an output transformation) replaces each
  placeholder with its words, and a range a transformation replaced is one piece for the
  field, for the keys and for the keyboard, which is handed the words and never the id.
  `PlaceholderCursor` adds the one case the field leaves open: a cursor asked for by its
  offset in the saved text (an accessibility service) goes after the chip, and a selection
  that ends inside one takes it whole. Until that day a `VisualTransformation` mapped the
  offsets by hand and a rule rewrote the one-brace deletion; Compose 1.13 deprecates that
  road, and the two fields draw the same (rendered side by side in both themes at 384 dp).
  A name the registry does not know stays as typed, because a typo is the one thing the
  reader must see.
  «Aggiungi un valore» inserts the id as before, and the chip appears where it lands. The field
  used to show «Si pedala: {current.temp_c} e pioggia al {next_6h.precip_chance_max}», the one
  place the dotted ids reached a screen (CLAUDE.md); «Direbbe: …» at the head of the editor still
  says the sentence with its numbers. Rendered in both themes at 384 dp: the chips sit in the line
  of text at its own size and the field wraps them with the words.
- **«Annulla», not «Eliminare questo avviso?»** (point 10). Deleting closes the editor and shows
  «"Bici" eliminato · Annulla», `Long`; undo puts the rule back as the sheet showed it (its unsaved
  name and message included), in its place and with its own id (`RuleStore.restore`), so its
  latches are its own again and its «last fired», kept by that id since 15.4 (28 Oct 2026; by
  name before), comes back with it. The screen is a `Scaffold` for this (and, until 12 nov
  2026, so that the FAB rose over the snackbar).
- **No place is the empty state** (15.2, 28 Oct 2026). `AlertsUiState.NoPlace` draws Today's
  «Nessun luogo» (§8.11, the same composable) with this page's sentence, «Aggiungi una città: gli
  avvisi e le allerte parlano di un luogo», and the one action, and nothing else. The page used
  to draw its head and its switches over nowhere: «disponibili per i luoghi in Italia» as the
  answer about no place, the bulletin's hours under it. The state is reached by removing the
  last place.
- **A rule bound to a place says where** (15.12, 29 Oct 2026), on a line of its own between its
  sentence and its hours, `bodyMedium` in `onSurfaceVariant`, and only when it is bound: «A
  Torino», «Ad Aosta» before an a (the euphonic d, `RuleText.placeAt`; English «In» either way).
  The line under it is that place's answer, read on that place's cache, so the line carries that
  forecast's age once it is past the stale bar, «A Torino · aggiornato 3 ore fa», or «nessuna
  previsione ancora»: the page's title states the active place's age, never this one's. A rule
  that follows the active place has no line: the page's header names its place. **A place
  gone** is said in full ink, «Bormio non c'è più: scegli dove vale»; the drawing fades and the
  switch is off, since on nowhere a rule cannot ring (`canRing`), and the switch opens «Dove
  vale» instead of turning anything on: a place picked there binds the rule and switches it on.
  Rendered in both themes at 384 dp: the line sits in the card's column like the hours do.

**In Today's shape** (committente, 12 nov 2026, the review of Alerts after Today's and the
Sky's). The two reviews before it changed what «as the other tabs» means, and Alerts had
stayed where they left it. Measured on the README's pictures at 384 dp before touching it:

- **The place leads the header** (§8.1b): Today's place row on the paper, «Milano ⌄» at
  `titleLarge` and «Avvisi» under it at `labelLarge`, one button to TalkBack («Milano,
  Avvisi», action «Cambia luogo»). The block is the same 48 dp the tabs' header was, so
  nothing under it moves. With no place the page keeps the tabs' header with the tab's name
  alone (§8.12b), as the Sky does.
- **«Aggiungi» in the title of «I tuoi»**, where the Sky has its own since Fase 16.2: the
  same button (`TitleAction` in `ui/components`: a plus and one word in a text button, 48 dp
  of target placed on the title's 24 dp line so the title does not move), the same word, and
  «Nuovo avviso» to a screen reader. The FAB of 14 ott 2026 stood over the one column of
  this page a finger aims at, the switches at the end of every row (on the README's picture
  it covered the first ready-made row's title; folded, it sat in the switches' column). The
  sheet it opens now says «Nuovo avviso» at its head, `titleMedium`, as «Cosa guardare» and
  «Dove vale» say theirs. Still the one way in, still gone at the ceiling. The page's last
  row keeps 16 dp under it (88 while a button floated there). When the forecast is stale the
  title's note («Aggiornato 3 ore fa») stands under the title, not beside the button: at a
  large type the three on one line left the title a few dp.
- **The bar carries the warning** (16 nov 2026, §8.1b, §8.1e): once the hero's answer has
  gone under the bar, the place row takes the level's mark and its phrase («Allerta
  arancione») on the level's container, the chip the Sky's bar carries its verdict in
  (`WarningInBar`, `labelLarge`, one announcement), so a reader down among their own rules
  still has the warning in sight. Today's line and Today's two states (`answerUnderBar`: the
  answer's middle over the list's top edge), on the same timed transition. **Only while the
  bulletin in hand warns of something** (`warningInBar`, the condition the hero colours its
  answer by): nothing on a quiet day, because an all-clear in the bar would be the green
  Today refuses to print (§1.1), and nothing while there is no answer to give (no bulletin
  yet, an old one, a place with none). A mark and a word before it is a colour (§2.3).
- **One rhythm, Today's** (§8.0, §6): 24 dp over a title and 12 under it. Measured: 20 and
  8, where Today has 24 and 12 (and the hero already stood 24 over its first title). The
  titles are Today's composable; `GroupTitle`, this page's copy of it, is gone.
- **The rows spend what the agenda's spend**: 12 dp above and below (`ListRow.Vertical`, 8
  until now; a row of four or five lines stood closer to its segment's edge than a one-line
  row of the agenda), and the drawing at the agenda's rung, **34 dp**
  (`WeatherIconSize.Timeline`), where Alerts had a 36 of its own chosen against a Sky at 51
  that is gone. The text column starts at 74 dp at 384.
- **The drawing stands beside its title, and the switches in one column** (25 dic 2026): centred on
  the row it stood beside the fourth line of a description; and a rule's row ended at 12dp where
  the ready-made ones end at 16.
- **A switch says what it watches in two lines** (25 dic 2026, committente): «Entro 12 ore: dal
  temporale al caldo intenso.», «Entro 6 ore, probabile almeno al 70%.». The kinds in full, how often
  at most and which arrive without a sound were three to eight lines in a 180dp column, and they are
  in the guide's chapter on Alerts, which had them already. A rule's hours and its last ring are one
  small line at the foot of its card, «Solo con la luce · mai scattato».
- **A rule's sentence has its verb** (25 dic 2026, `RuleText.operator`): «Quando la temperatura adesso
  **è** almeno 12°», «le raffiche adesso **sono** sopra 40 km/h». English had one since 25 set 2026 and
  Italian did without; the verb follows the quantity's number, a list a language
  (`rule_plural_variables`, held against the words by `RuleSentenceTest`). A second bound on the same
  quantity does not repeat it.
- **An empty «I tuoi» is a segment**: the sentence that says what the section is for («Gli
  avvisi che scrivi tu, per quello che fai: «Aggiungi» parte da un'idea o da zero.») was the
  one content of a section standing bare on the paper under its title (§8.0), `bodyMedium` in
  `onSurfaceVariant` with 16 dp around it on the group's one segment. The ceiling's sentence
  stays a footnote on the paper, as the Sky's and Today's are.
- **A row with a switch says its state** (§10): `toggleable` with the switch's role, on the
  five rows here and on every switch row of Settings. They were `clickable` with the role
  and a drawn switch that carries no state, so TalkBack said «interruttore» and never
  whether it was on. A rule's own switch, a target apart from its card, carries the rule's
  name: it was «acceso, interruttore» once a rule with nothing to say whose.
- **The day strip is as tall as its hours**: the drawing kept 14 dp for the hours under the
  track whatever the reader's type; they are 16 dp at 100% and 32 at 200%, where they were
  drawn 8 dp into the sentence under the strip.
- **«Un valore nel messaggio» is a sheet** in the groups of «Cosa guardare», after the two
  values of the alert itself: it was a dialog of some forty rows in the registry's order, the
  list 15.7 took away from the variable's picker and left here.

- **The windows' hours follow the phone's clock** (`AlertHours`; found by the review, done the
  same day on the committente's word). «6–12», «15–17», «18–23», the strip's 0 · 6 · 12 · 18 ·
  24 and «Dalle 22 alle 7» were hours of a twenty-four-hour day whatever the phone's setting,
  on a page whose every other hour («il bollettino di ieri alle 2:34 PM», a rule's bands)
  follows it. On a twelve-hour clock an hour is «6 PM», the hour strip's own pattern, and a
  window says its half of the day once when both ends share it: **«3–5 PM», «6–11 PM», «6
  AM–12 PM»**, still `titleMedium` tabular over the switch (the widest is about 86 dp, and
  takes them from that row's description). Under the track «12 AM · 6 AM · 12 PM · 6 PM · 12
  AM», and **the three of midnight, noon and midnight where five would run into each other**
  (measured as they are drawn, 4 dp apart at least: a large type). The quiet hours' sentence,
  the switch's «Usually between 3 PM and 5 PM», what TalkBack reads of the strip and the
  guide's chapter say the same clock. On a twenty-four-hour one nothing changes to the
  character, but the Italian «tra le 15:00 e le 17:00», which said «le 15 e le 17» where
  English already said «15:00».
- **One end of a band opens Material's dialog for a time** (`TimePickerDialog`; same day).
  It was the dial in a plain `AlertDialog`. The dial wants 316 to 384 dp of height (the
  library's numbers: it shrinks from a 256 dp face to a 200 one), the dialog's title, margins
  and buttons about 160 more, and a phone on its side or half a split screen has 360 to 410
  in all: the dial was cut, in a dialog that does not scroll, and it was the only way to say
  an hour. Now the dial **or two fields**, by the button Material draws for the choice
  (typing is the road for whoever cannot drag a hand round a clock, §10), and **only the
  fields under the library's floor for the dial** (`MinHeightForTimePicker`, 300 dp of
  window), where there is then nothing to toggle. The title («Dalle», «Alle»), the phone's
  clock, and «OK» refused on the other end's own time with its sentence, as they were.

Not touched, and written in §13: the bar when the answer has scrolled away.

**Is it true now** (committente, 14 ott 2026, the Alerts review, points 11 and 12):

- **On every rule's card** (point 11), under its sentence and its hours: the dry run as a line,
  a mark and a word first (§8.7). A full dot in `onSurface` when the rule holds, a ring in
  `onSurfaceVariant` when it does not or cannot be said, and no colour at all: «true» is not
  «good» here, and the verdict pairs would say something this line does not. «**Adesso sì**»;
  «**Adesso sì**, ma fuori orario fino alle 20:00»; «**Adesso no** · è 19,7°, serve sotto 5°»
  (the quantity named only when the rule watches more than one); «**Adesso non si può dire** ·
  … non ha un valore»; and, for a fact about a day before the hour it may speak from (§8.17b),
  «**Adesso sì**, può suonare dalle 12:00» (15.9, 29 Oct 2026): «Neve domani» at nine holds, and
  «Adesso sì» alone promised a sound that comes at noon. The number is the one the model
  forecast, beside the threshold it missed.
  No forecast for the place, no line. Read again every minute the page is watched. **On the
  report prepared for now** (15.1, 28 Oct 2026), the one Today reads (`WeatherNow`): the forecast
  for this minute in place of a `current` block over an hour old, the hours and the days gone
  dropped, «oggi» the row dated today — so the card and Today's agenda row answer one way on one
  rule. Until then the card read the raw cache, and said «Adesso sì» on yesterday's high and «è
  19,7°» off a block three hours old under a hero that said 15°. The page re-reads the cache
  silently past the provider's quarter of an hour, on Today's road and with its exceptions
  (never under battery saver, never a request of its own), and once the report is past the stale
  bar the «I tuoi» title carries the chip's words («Aggiornato 3 ore fa») at its end, `bodySmall`
  in `onSurfaceVariant` on the title's baseline, as Today's section titles carry a note; over an
  empty group there is no note, because an age qualifies cards.
- **At the head of the editor** (point 12): the same line on a `surfaceContainerHigh` segment
  above the name, with «Direbbe: «…»» under it when it would speak, recomputed at every chip, at
  the hours and at the message (after 300 ms without a keystroke), and since 15.1 every minute
  and at every report that lands, as the card under it is. «Prova adesso» is gone, and so
  is the scroll that carried its answer into view: the answer is read before anything is changed,
  as the Sky's is.

**8.10 JournalEntry** and **DriftStrip** — removed with the Journal (14 ott 2026, VISION
§5.5). What survived of them, Today's "What changed", was removed on 23 nov 2026 (VISION §2,
point 2: measured, it said mostly the model's run-to-run noise); what it was (§8.1): since the review of Today
(15 ott 2026) **a group of segments**, one row a revision — the day's sky as the week draws it
now, the day and its verdict at `bodyLarge` («Sabato 5 è migliorato»), the figures that moved
under it at `bodyMedium` in `onSurfaceVariant` («pioggia 70% → 30%»), one announcement a row,
no tap target. The judgement stays in the words and never in a colour. It was three loose
sentences at `bodyMedium`, the one section on the page with nothing to anchor the eye. The plan
had an arrow up or down for the quantity that moved; a revision often moves two the opposite
way (less rain, a lower high), and one arrow would have said half of it, so the row wears the
day's sky instead.

**8.11 States** — empty ("no place yet", with the one action that fixes it: one composable
for the three tabs, `titleLarge` and the sentence centred, since 28 Oct 2026, when the Sky's
own copy stood at the start edge at `titleMedium`), error (what
failed, in plain language at `bodyMedium`, and a retry, on `errorContainer` with the 20dp
`GroupCorner`), stale (§8.2), loading (blocks of `surfaceContainerHigh` that cannot be mistaken for a value,
§1.1). Today's skeleton is the page's shape, re-drawn whenever the page moves: the sky, a card
as tall as the hours', three of the agenda's segments, and the titles as bands of empty paper,
since a block where a word will be reads as a word that failed to load (15 ott 2026). The
«shimmer» this line promised was never drawn: a still block says "not yet" without motion.

**The page's last line** («Aggiornato alle 12:10 · dati Open-Meteo», `bodySmall` in
`onSurfaceVariant`) stands on the page's 16dp margin like the Sky's footnote, with 16dp under
it before the bar; it was centred, the one line on the paper not standing on the column
(review of Today, 15 ott 2026). **One line where it fits, else two broken at the dot**
(committente, 23 nov 2026, `FittingText`): with «nuvole da più modelli» (until 31 dic 2026; «da più modelli» since, the temperatures too) the line measures
360-400dp at 12sp against a phone's 328-380, and the paragraph's own wrap left «modelli» alone
under it. Measured on the width the line really has, in the reader's language and type size;
broken, the time stands alone and the source goes under it with a capital («Dati Open-Meteo,
nuvole da più modelli»). **The 16dp under it are all there is over the bar** (committente from
his phone, 24 nov 2026): the list also kept the system's navigation bar under its last line,
which over the shell's bottom bar is counted already (the page ends above the bar, the system's
inset included), so on a phone the page ended on a blank band as tall as the system's bar, a
line and more of empty paper, where Sky and Alerts end on their 16dp. The inset stays where the
page does reach the window's foot, beside the rail of a wide window (§8.12c). `TodayFootTest`
gives the system's bar a height and measures what is left under the line. **One rule for the
three tabs** since the same day (`LocalPageFoot`, said once by the shell): under a page's last
row, and under the snackbar that floats over it, the system's bar's height beside a rail and
nothing over the bottom bar. Sky and Alerts kept none anywhere, right on a phone and wrong on a
wide window, where their last row stood under the system's bar; Today's snackbar kept it
everywhere, and on a phone floated that much too high (`SkyFootTest`, `AlertsFootTest`).

**8.12 Navigation** — a Material 3 `NavigationBar` with three destinations (four until the
Journal left, 14 ott 2026), a place switcher in the app bar with a dots indicator, and a
horizontal pager between saved places. Since
22 set 2026 the shell is Navigation 3 (`ui/shell/ChiaroNavigation.kt`): one back stack per
tab, Today's stack always under the selected one so back from a tab's root lands on Today,
and the bar drawn over the pages rather than beside them, so it can slide away under
Settings, the guide and the sky's explorer (§8.8d) without re-laying out the page under it.
The motion is §7. From 600dp of window the bar becomes a rail (§8.12c).

**The bar and the rail stand on the paper** (`surface`, 24 Dec 2026), not on Material's
`surfaceContainer`: that is the cards' own ground, and a card scrolling under the bar melted into
it. The page now has one edge above, the pinned place row's, and the same one below. **The gear
stands on the page's margin**: the row ends 4dp from the screen's edge (`HeaderEndPadding`), and
the 12dp of air in the gear's 48dp box make the 16 the cards end on.

**8.12c Wide windows** (second review of Today, point 8, 15 ott 2026). Measured on a Pixel Fold's
open screen (841 × 701dp), a foldable held upright (701 × 841) and a 1280 × 800 tablet.

- **The rail.** From `RailMinWidth` = 600dp of window, Material's line between compact and medium,
  the three tabs stand on a `NavigationRail` 80dp wide at the start, in the bar's own
  `surfaceContainer`, the items in the middle of its height where a thumb reaches them on a device
  held by its sides. It slides in from the start where the bar slid up, and leaves under Settings and
  the guide the same way. **It starts under the status bar**, never behind it: over Today that band
  is the sky's, with white icons, and a rail reaching up behind the clock would put white digits on
  a pale container in the light theme. The tab pages leave the rail's width free at their start, as
  they leave the bar's height at their foot.
- **Today under the rail**, and Sky since Fase 16.1 (10 nov 2026). The two pages that open on a
  sky are laid out the full window, so the sky runs under the
  status bar across the whole width; `LocalRailInset` keeps everything else clear of the rail: the
  place row, the sun and the moon, the hero, the paper (whose sheet starts beside the rail, so its
  rounded corner shows) and every section.
- **Two panes from 640dp of paper** (`todayColumns`, the page less the rail). 640 is the paper at
  which a pane still holds the week's row on one line at 100% type (182dp of fixed columns, 72 of
  bars, the segment's 24, the section's 32: 310). The left pane is today (the next hours, the rest
  of the day), the right one the days (the week); the details run across both under
  them, then the footer. The two panes together stop at 1200dp and stand centred past it. Each pane
  keeps 8dp outside its sections' own 16: 24 at the page's edges, Material's margin, and a 32dp
  gutter. Under 640dp of paper the page is the phone's single column beside the rail, however wide.
- **The hero over the first pane.** The number, its word, the day's sentence and the ribbon take the
  left pane's width and start where its sections do; the sun and the moon keep the whole sky. The
  sky stays one canvas across the page: the panorama is the point of a wide sky.
- **The details across the page**, as many tiles a row as fit at a phone's tile (160dp), between
  two and four, preferring the count that leaves no short last row (`detailsPerRow`): nine tiles
  stand three by three, never four, four and a lonely one stretched across a tablet. In the right
  pane they made it twice the left one's height and left a screen of empty paper at the foot.
- **One scroll.** The two panes are one item of the list and scroll as one page: the hero's figure
  goes under the bar and the bar's comes in as on a phone (§8.1e), and there is one pull to refresh.
- **Sky and Alerts in two panes too** (16 ott 2026, replacing a single list centred at 840dp).
  Same rule, same numbers: `pageColumns`, from 640dp of paper (the page beside the rail), the panes
  at most 1200dp together and centred past it, 24dp at the edges and a 32dp gutter, so a device that
  shows Today in two panes shows every tab in two, and an upright foldable shows every tab in one.
  Measured before the change on the same three devices: on an open foldable the centred list was the
  whole 761dp of paper, the time of a row at one end and its bell 600dp away, the tonight card a band
  of navy with its words in the left third; on a landscape tablet 200dp of empty paper each side and
  a section and a half on screen. The page is said once (`PaneBlocks`): on a phone every block is
  still its own item in the order it always had, on a wide page the blocks go to their pane and the
  panes are one item, one scroll, as Today's.
  - **Sky**: the night's canvas across the page, its words over the left pane as Today's hero is
    (Fase 16.1; until then the night was a card at the head of the left pane); under it, on the
    left the moments of today and tomorrow, the next two days, as Today's left pane is today; on
    the right the calendar ahead with the guide's row, as Today's week. The two panes' first
    titles stand on one line.
  - **Alerts**: on the left the answer and the issuer's warnings it answers from; on the right the
    alerts read from the forecast, the ready-made ones and then the reader's own, which is the part
    that grows. With no alert of the reader's the two panes come out about as tall as each other.
  - The notifications-off card stands across both panes, as Today's banners do (on Sky, on the
    paper under the canvas). On Alerts the right pane's
    first title stands on the left card's top edge (`PaneTitleTop`, the card's own 8dp), not a
    section's 24 lower. (Until 12 nov 2026 a FAB ended where the right pane's sections do; the
    action is in the title of «I tuoi» now, at the right pane's own end.)
  - The sheets (an event's page, the rule editor, the catalog, the ideas) stay sheets: Material
    caps a bottom sheet at 640dp and centres it, and turning them into a detail pane is a layout of
    its own (open question 5).
- **The pushed pages** (Settings, the guide, the sky's pages) keep the full width for now: they carry
  their own top bar and back arrow, and centring them would put the arrow in the middle of a tablet.

**8.12b TabHeader** (14 ott 2026, review of the Sky screen, point 10) — the header of
Alerts, and of Sky until Fase 16.1 (10 nov 2026), when the Sky took Today's place row over its
own canvas (§8.8b) and kept this header only for the page with no place, where there is no sky
to stand a row on (and of the Journal, until it left on 14 ott): the tab's name at
`titleLarge`, the place under it at `titleSmall` with a chevron, Settings at the end. One composable (`ui/components/TabHeader.kt`) where there were
three copies, each of which made only the place's line clickable: a target about 20 dp tall,
under §6's 48. The target is now the name and the place together, 28 + 20 = 48 dp, at least
48 wide, clipped to a 12 dp shape and inset 8 dp so its ripple has room while the text stays
on the 16 dp margin. It is one button to TalkBack («Cielo, Milano», action «Cambia luogo»).
Today keeps its own header, over the sky, and since 15 ott 2026 the same target (§8.1b).
**Since 12 nov 2026 it is the header of a tab with no place, on Alerts as on the Sky**: with a
place Alerts draws Today's place row too (§8.1b, §8.9b), and no screen gives this one a place
to print.

**8.13 WarningBanner**, **WarningSheet** and the level chip (Fase 11) — an official warning
as it reaches a screen.

The **banner** sits on Today between the freshness chip and the guide card: the chip
qualifies the hero and talks about the data, the banner talks about the world, so it opens
the content rather than annotating the sky. A `Surface` the full width of `PagePadding`,
with the 20dp `GroupCorner` (§6, from 12dp on 15 ott 2026) and taking the click itself so the
press is clipped to that corner, said in Alerts' voice since the same day (the hazards at
`titleMedium`, when and who at `bodyMedium`, and the chevron Alerts' card carries, because the
banner opens the bulletin as the card does; it was `titleSmall` over `bodySmall`), the container of the **highest** level in it, 56dp minimum height;
`ic_warning` at 24dp in that level's ink on the left, then `titleSmall` — "Allerta
arancione per temporali", and with more than one grade "Allerta arancione per temporali,
gialla per rischio idrogeologico", ordered by level and then by the issuer's own tie-break
— over `bodySmall`: "Oggi fino a mezzanotte · Protezione Civile, bollettino delle 15:19".
**Where a line does not fit, it breaks where its phrases meet, never inside one** (the
committente, 5 dic 2026: «attenzionare agli a capo indesiderati»). The title is set
`balanced()`, lines of about one width: "Allerta gialla per / rischio idraulico", not
"Allerta gialla per rischio / idraulico". The second line is a `FittingText` of four forms, the
first that fits: on one line; the days over the source ("Oggi fino a mezzanotte" / "Protezione
Civile, bollettino delle 07:40"); the days over the source in the **short register** ("Protezione
Civile, ore 07:40", "…, ieri ore 15:07", "…, sab 5, 15:07": `WarningText.issuedShort`, the day
only when it is not today, as the whole phrase); and only where even that does not fit (a large
font), the source itself in two ("Protezione Civile," / "bollettino delle 07:40"). It had read
"… · Protezione / Civile, …", and at 360dp left "07:40" alone. **The issuer and its time are one
line** on every phone at the system's font (the committente, 5 dic 2026: «tutto su una riga»):
"Protezione Civile, bollettino delle 07:40" is 256dp and the line at 360dp is 232, where "…, ore
07:40" is 181 and "…, ieri ore 15:07" 201. The whole phrase wherever it fits, the short one only
where it does not, so a reader at 412dp still reads "bollettino di ieri alle 15:07" (282 of 284).
The AwarenessBanner under it breaks the same way, with the same short register (§8.13b). **One** TalkBack announcement for the
whole thing, never four, which reads the line whole whatever form is drawn. It is drawn only when the
highest level over the days still ahead is at least yellow and the bulletin has not
expired; green is not announced here at all (§1.1), it is answered in Avvisi where somebody
came to ask.

**When the bulletin was issued says its day only when that day is not today**
(`WarningText.issued`, committente 11 set 2026): "bollettino delle 15:07", "bollettino di
ieri alle 15:07", "bollettino del 10 set 2026 alle 15:07". The hour alone was what every
surface printed, and it lied by omission on the most ordinary reading there is: the
Dipartimento publishes in the afternoon for today **and tomorrow**, so a reader who opens
the app in the morning is looking at yesterday's bulletin — and a banner read at 12:33
saying "delle 15:07" named an hour that had not happened yet that day. One phrase, three
surfaces: the banner, Avvisi's quiet card, the notification. **The sheet is the
exception and always carries the full date** at its foot, because it is the provenance surface and
the attribution the licence asks for should not depend on when it is read.

`ic_warning` is **a drawing, never the character ⚠**, at the verdict marks' own 2.4 stroke
in a 24 box, for the reason those exist: the character is not in the app's face and the
phone draws it from whatever fallback it has. It is the mark of one category everywhere it
appears — banner, sheet, card, widget chip — and it is tinted, never recoloured.

The **sheet** (`ModalBottomSheet`) is the arithmetic behind the banner. Title "Allerta per
*Nodo Idraulico di Milano*" at `headlineSmall`, as the rain's and the rainbow's sheets; under it the
region with the issuer and when the bulletin came out (25 dic 2026: they were only at the foot, which
keeps the full date and the licence); then a grid, one row per hazard and
one column per day, each cell the **word** of its level inside that level's container —
"nessuna" in `unknown` grey, never an empty cell and never a colour on its own. Then "Cosa
vuol dire" for the highest level, in the issuer's own terms; then the bulletin's note, only
when it names this zone or its region, quoted and labelled as the bulletin's; then the
attribution the licence requires — "Dipartimento della Protezione Civile · bollettino
dell'8 settembre, 15:19 · CC BY 4.0" — and the link to the bulletin itself.

The **chip** is the same statement where a banner does not fit: `ic_warning` at 12dp in
the level's ink plus the level's word at 13sp (the widget scale's Label, since 13 ott 2026;
11 before) on the level's container, 10dp corner, 7/2 padding — the `VerdictChip` grammar at the widget's size. Avvisi's card leads with it, and
the home-screen widgets carry it.

**On a widget** the rule is what the card is ALREADY saying (`warningSlot`, one table for
all five cards). The day's sentence in its brief register IS the orange and the red
(«Allerta arancione · temporali»), so where that sentence is on the card there is no chip;
where it is not — the reader turned it off, or the arc's hero is showing the next light
moment instead — the chip takes the sentence's place and the card grows by nothing.
Since 13 dic 2026 **tomorrow's** orange or red comes after today's severe hour and the region's
level of today, and keeps its day on the card («Allerta arancione domani · temporali»): a card
whose sentence says «Temporale verso le 16:00» is not saying the warning, and the chip takes a
line of its own where the form has one, never the storm's place (`headlineIsWarning`). A chip whose
level is tomorrow's only says so in a form no longer than today's, «Arancione domani» («Orange
tomorrow»; «Allerta arancione domani» was cut on every card but the window's), and on the far edge
of a wide row, ~133dp on a four-by-one where it measures 134, the mark steps aside and the words
stay; TalkBack hears «Allerta arancione domani». The text card's word says the same.
**Yellow is never in the sentence** and needs a line of its own, so it appears only where
the form has one to spare: the Now widget wide and tall, the Today widget's hero row under
the sentence, the window's picture (its top-left corner, over the sky). Never on a form with one line — the Now widget's
narrow card, the window's strip and its narrow form — and never on the Sky card, whose subject is the
moments of the sky and where a chip about the ground would be a second one.

An orange or a red **of the Aeronautica Militare** in the sentence (20.4) changes nothing in this
table: it is not the alert, so it never stands for the alert's chip, and the alert, when there is
one at orange or red, is the sentence's step zero and comes before it. The levels have no chip of
their own (§8.13b).

The chip is a **line the card pays for**, and every budget subtracts the same number
(`warningChipHeight`, 20.52dp at the default font size, plus 4 of air). Where the line is
not there, the chip is not drawn: on the reference two-by-two Now card with its sentence
up, the glyph would fall to 44dp against the family's 52dp floor, so the yellow chip stays
home; turn the sentence off and its two lines pay for the chip twice over. The Today
widget's rain row yields first, as it already does to a stale marker. The arc's agenda
gives up a row before the drawing gives up a pixel.

**The text widget has no chip**, and says the level as a word instead (19 set 2026). The
chip exists because a widget's ground is a sky or somebody's wallpaper and a bare
coloured word on one of those was measured unreadable (the Sky card's verdicts, 4 set); a
chip answers that by bringing its own measured ground. A card whose whole premise is that
nothing is drawn on it cannot bring one, so it gives up the colour rather than the
legibility and prints «Allerta gialla» in the card's own strong ink at its rank-3 size.
That is not a downgrade of the rule but the rule's own floor: §2.3 makes the word the
carrier and the colour the reinforcement, and here there is only the carrier. Everything
else is unchanged — the same `warningSlot` table decides whether it appears at all, and it
costs that card a line of `TextFactSp` where the others pay `warningChipHeight`.

Its colours come from the pair the CARD's ground selects (`WidgetPalette.colors`), never
from the phone's theme: a light card under a dark system theme would otherwise wear a
dark-mode ink on a light-mode container, and the pair would stop being the measured pair.
Each chip is **one child** of its container — the gap above it is the wrapper's padding,
not a `Spacer` — because Glance draws at most ten children per container and drops the
rest without a word.

No zone code, no bulletin identifier and no CAP acronym reaches any of these surfaces. For
the thirteen zones whose Region never gave them a name — the seven of Basilicata and the
six of the Marche, whose `name` IS their code — a sentence names the region instead
("Allerta per una zona della regione Marche"), and the notification's "Zona di allerta:"
line, which has nothing left to put after the colon, is simply not drawn: a line without
its data is not drawn anywhere in this app. The noun is inside the string on purpose —
Italian wants "in Basilicata" and "nelle Marche", and those two Regions are exactly the
thirteen.

**8.13b AwarenessBanner** and **AwarenessSheet** (Fase 20, 4 dic 2026) — the Aeronautica
Militare's levels for the place's region, as they reach Today.

One surface right under the WarningBanner (§8.13), **drawn as it is, at every level** (the
committente, 5 dic 2026: «uniformarle», the Protezione Civile's card the model): the full width of
`PagePadding`, the 20dp `GroupCorner`, 56dp minimum height, the warning mark at 24dp in the level's
ink, two lines (`titleMedium`, set `balanced()`, over `bodyMedium`) in the same ink, the chevron,
all on the level's container. A yellow is the banner's yellow, an orange its orange. What keeps the
two voices apart is what they say, and it is never the same: «Livello» and «Aeronautica Militare»
here, «Allerta» and «Protezione Civile» there, the alert's always first.

- **Until 5 dic 2026 a yellow was quiet**: the cards' `surfaceContainer` with a **sign** of its
  own, the mark's triangle filled with the yellow and edged in its ink (`LevelSign`; drawn yellow
  alone, a mark stands at 1.3:1 on that ground, so the fill carried the hue and the edge the
  shape). The reason was frequency: a yellow for fog over a whole region is on for many days of a
  winter in the plain, and a full yellow surface every morning may stop being read. Stacked under
  the WarningBanner the two read as two families, one icon 8dp wider than the other, two grounds,
  two inks; the committente chose the one family, and the cost is that reason. If the winter shows
  it, the road back is here.
- **Not readable** (the region has entries, none could be read) draws the same card in `unknown`,
  the one hueless pair: no level is not a level with a colour. Its title is «Segnalazioni non
  leggibili»; the issuer is on its second line, where it was not split by a phone's width.
- **On Alerts** (below) the same rule: every level on its container with the mark, and two
  coloured answers stand **2dp apart**, as a group's segments do, the card's ground between them:
  two yellows that touched read as one answer, and they are two voices.

The first line is the sentence — "Livello giallo per nebbia", and with more than one grade a
clause a level, the highest first: "Livello arancione per vento, giallo per neve e ghiaccio e
nebbia". **Never "Allerta"**: that word is the banner's above it (`AwarenessTextTest` holds it).
The second line is where, when, who and **when it was issued**: "Lombardia, fino alle 13:00 ·
Aeronautica Militare, emesso alle 10:33", as the banner above says its bulletin's (the committente,
5 dic 2026: «aggiungi anche l'ora di emissione»; `AwarenessText.cardIssued`, the day only when it is
not today: "emesso ieri alle 18:20", "emesso gio 3 alle 18:20"). The region is always there: the
level is the region's. Where the card is too narrow for it, which on a phone is most days, a
`FittingText` takes the first form that fits, fewer lines first and the whole phrase before the
short one at the same count:

1. on one line (a tablet);
2. the region and the hour over the issuer and its time ("Lombardia, dalle 12:40" / "Aeronautica
   Militare, emesso alle 10:33", from about 384dp);
3. the same with the time in the **short register** of the banner above ("Aeronautica Militare,
   ore 10:33", "…, ieri ore 18:20", "…, gio 3, 18:20"; `AwarenessText.issuedShort`), at 360dp,
   where the whole phrase is 254dp of a 232dp line and the short one 199;
4. and 5. for a long region and a long hour, the region over the hour ("Friuli-Venezia Giulia," /
   "fino a domani alle 13:00"), with the whole time and then the short one;
6. and 7. only where neither register fits (a large font on a narrow phone, or English at 360dp,
   whose "yesterday 18:20" is 240dp), the time under the issuer ("Aeronautica Militare," /
   "emesso ieri alle 18:20"), the region and its hour split only if they must too.

**The issuer and its time are one line** in all but the last two, as the banner's, so that the
two cards read alike (the committente: «uniformità e pulizia visiva»). The short register drops
"emesso", never the day: "ore 10:33" is today's, any other day says itself. The line had wrapped
wherever the width fell, "Aeronautica / Militare". A region nothing could be read of has no time to
say: "Lombardia · Aeronautica Militare", or the issuer under the region at a large font. TalkBack
reads the whole line, the issue time whole, whatever form is drawn. The
hour is the one a reader says: the issuer's 12:59 is "fino alle 13:00", its 23:59 is "fino a
mezzanotte" of the day it covers, never "00:00" of the day after. The level is a word before it is a colour, as everywhere (§2.3).

The **sheet** (a `ChiaroSheet`): the title "Fenomeni intensi"; under it, at `bodyMedium` in
`onSurfaceVariant`, the region and the issuer ("Regione Lombardia · Aeronautica Militare", or the
issuer on a line of its own where a long region does not fit: "Friuli-Venezia Giulia", a phone,
a large type) and **the time of issue**, the day always said ("Emesso oggi alle 10:33", "Emesso
ieri alle 18:20", "Emesso gio 3 alle 18:20"). The time stood near the foot, in the credits' small
type, until 5 dic 2026, when the committente asked for it higher up: how old a reading is comes
before what it says. Each phenomenon as `titleMedium` with its level as a chip (the word on its container, 8dp corner) and
each of its windows whole on `bodyMedium` ("Oggi, 01:00 – 13:00", "Oggi 20:00 – domani 13:00");
the note for entries that could not be read; "Cosa vuol dire", `titleSmall` in `primary` over
two sentences: the level is the whole region's, and it is not the official alert ("Quanto sarà
intenso il fenomeno sull'intera regione. Non è l'allerta ufficiale, che è quella della Protezione
Civile."). Under a divider, everything small, at `bodySmall` in `onSurfaceVariant`: the issuer's
own text, the source (who, in full: the time is under the title, and said once), the
disclaimer, then a text button to the issuer's page. No area code, no identifier and no
acronym reaches either surface.

What sits under the divider is what MeteoAlarm's terms ask of whoever passes the levels on
(20.6, 4 dic 2026; the terms of 15 mar 2024, §5), placed where it answers the contract without
standing in the reader's way:

- **The issuer's text, unchanged.** Under "Il testo dell'Aeronautica Militare" at `labelLarge`,
  the CAP's `description` and `instruction` as written, in the app's language when the CAP has
  it (Italian and English both are there), else English, else the first: "Sono previsti fenomeni
  meteorologici di moderata intensità (DISCLAIMER: …)", "STARE (RIMANERE) ATTENTI. …". The
  terms let an app turn the levels into its own words only if the unmodified information goes
  with them. One text a level still ahead, the highest first, the newest issue's, with the
  level's word over each only when there is more than one. The CAP's `event` and `headline` are
  not shown: both say "Allerta", which this surface never says. No text written, no block: a
  heading over nothing would be a card with a dash in it.
- **The disclaimer**, the terms' own sentence with "questa app" for "this website": "Sono
  possibili ritardi tra questa app e il sito www.meteoalarm.org. Per le informazioni più
  aggiornate …". It is honest twice over: a page re-reads the feed every ten minutes, the
  shared job every hour.
- **"Cosa vuol dire" was three lines** until 20.6 and read at every opening; the committente
  found it «troppo verbosa». The issuer's caveat now says at length that a level is not the
  official alert, so the app's own paragraph keeps the two things that are its rule, and only
  those. It stays above the divider, at reading size: it is the one line of the sheet that is
  the app speaking about the level, not the contract.

**On Alerts, the second answer of the head card** (20.2, 4 dic 2026). Alerts is the page where an
absence is an answer (§8.9b, «A hero that always answers»), so there the levels are always said,
in a block of their own under the warnings' answer: the same skeleton (a 24dp mark, the label at
`labelLarge`, the answer, what backs it at `bodyMedium`) and one step down in weight, the answer
at `titleMedium` where «Nessuna allerta» is `headlineSmall`. The alert is the first voice and the
larger one; the two are never one sentence. The label is always the region and the issuer,
"Lombardia · Aeronautica Militare", which is why the region is not repeated in the answer.

- **A level**: the sentence of Today's row and its hours under it ("Dalle 18:00"). Yellow stays
  on the card's ground with the sign at 24dp; orange and red paint the block in the level's
  container and ink, as a warning in force does above.
- **Nothing ahead**: "Nessun fenomeno intenso segnalato", a check in `primary`, and "Letto alle
  09:20": the hour is part of the answer, a "none" holds for when somebody looked.
- **An old look** (more than six hours): "Livelli non aggiornati" over "Ultima lettura ieri alle
  13:40", the info mark in `onSurfaceVariant`. It replaces the "none", never a level: a level's
  hours are the issuer's and hold until they end, and it gains the "Ultima lettura" line.
- **Not readable**: "Segnalazioni non leggibili", the sign in `unknown`.
- **Never read**: "Ancora nessuna lettura" over "Arriva con il prossimo aggiornamento.", the one
  state with no tap.
- **Abroad**: not drawn.

A 1dp `outlineVariant` hair, inset 20dp, separates the two answers when both sit on the card's
ground; a coloured block is its own edge. The tap opens the sheet above, which for a quiet region
says "Nessun fenomeno intenso segnalato per la regione." in place of the list.

**The switch, the notification and the sentence** (20.3, 4 dic 2026).

- **The switch** is a `SegmentedGroup` of its own on Alerts, right under the official
  warnings' and built of the same two rows: the `AlertRow` ("Avvisami dei fenomeni intensi",
  the warning mark in `onSurfaceVariant`) and the "Avvisami da" chips, here "Giallo" and
  "Arancione" (a level is masculine, an alert is not). Its section title is the issuer's name,
  "Aeronautica Militare": the title above it says "Allerte ufficiali", and these are not one.
  No hours over the switch: the issuer has no window the app has measured.
- **The notification**: the title is the level and the region ("Livello arancione ·
  Lombardia"), the line the phenomena at that level, the hours of one and the issuer
  ("Vento, dalle 12:00 · Aeronautica Militare"). Expanded, a line a window ("Vento, livello
  arancione: oggi, 12:00 – mezzanotte"), then the source with the hour of issue. **It speaks
  from now** (7 dic 2026, the committente): the line's hours are the news', the first window
  at that level no earlier notification told ("Nebbia, da domani alle 01:00" and not the
  "fino alle 13:00" of last night's fog, told yesterday and still running when the issue of
  10:34 arrives), the first window when the news is under a higher level told before; and a
  window under way is said by its end ("Nebbia, livello giallo: fino alle 13:00"), never
  whole, whose start was "ieri 20:00". The sheet keeps every window whole, start included.
  It leaves the shade when its last window ends, and is written again when one ends or a new
  day comes (§8.17, "A warning's notification stays true"). Plain text,
  no picture: the alert's grid is hazards by day, and these are windows of hours with no
  drawing yet. Until 20.6 a "Cosa vuol dire" paragraph sat between the two: on a phone the
  platform cut the expanded view inside it and the source never showed (the committente's
  screenshot, 4 dic 2026). The title already says "Livello", never "Allerta", and the sheet
  says the rest a tap away.
- **How fresh**: the shared job looks at the feed at most once an hour (`AwarenessFetchPolicy.Every`);
  a page that shows the levels, Today or Alerts, looks again every ten minutes while it is open
  (`OnScreen`, 20.6), which is the terms' longest delay for real-time redistribution. Under
  battery saver neither page looks again once it holds a reading, like Today's other re-reads.
- **How loud**: two channels of its own, each a step under the alert's. Orange and red at
  `IMPORTANCE_DEFAULT` (a sound, no heads-up), yellow at `IMPORTANCE_LOW` (no sound). Nothing of
  the levels rings between 22 and 7, a red included.
- **The hero's sentence** takes an orange or a red after the place's own severe hour: the
  region, a colon, the level in lower case, what for, the day ("Lombardia: livello arancione
  per vento, oggi"). The preposition is avoided on purpose: "in Lombardia" is "nel Lazio" and
  "nelle Marche".
- **On the widgets** (20.4, 4 dic 2026, the committente): the same step, in the brief register,
  which drops «oggi» (tomorrow keeps its day since 13 dic 2026, "Livello arancione domani per
  vento · Lombardia") and puts the region **last**: "Livello arancione per temporali e vento ·
  Emilia-Romagna", the alert's own shape ("Allerta arancione · temporali") with "Livello" where
  the alert says "Allerta". Drawn on the reference cards with the region first, the four-by-one
  "In parole" gave the region its first line and cut the second on "per t…": whose level, and
  not what for. Region last, the longest case (two phenomena, Emilia-Romagna) loses the region
  on the narrow cards and keeps the level and the first phenomenon on every one; with one
  phenomenon the whole sentence fits. **No chip** for the levels on a widget: a chip on a card
  is the place's alert (`warningSlot`), and a yellow level, which is never in the sentence, is
  never on a card. The issuer is not on the card; it is on the row under the hero, a tap away.

**8.13c UsAlertBanner** and **UsAlertSheet** (27 dic 2026) — the National Weather Service's alerts,
for a place in the United States, where 8.13 stands for one in Italy: a place has one of the two.
- **The class is the colour**: a warning red, a watch orange, an advisory yellow, on the levels'
  pairs (§2.3), with the word always there. A statement, an outlook, an «Air Quality Alert» are the lowest.
- **The words**: in English the service's own name, «High Wind Watch»; in Italian the class and the
  hazard, «Preallerta: vento, inondazioni», a class said once. A name the app has no word for stays
  the service's in both. Never «Livello», which is the Aeronautica Militare's.
- **The banner**: every alert ahead, the highest class first, over the hours and the issuer. The hours are
  the ones they all share, else the first one's **with its name**, «Allerta: vento, fino a domani alle 01:00» (`leadWhen`,
  30 dic 2026; the notification's closed line too). Two alerts break between them, never inside a name, and a name too long
  for its line breaks after its class or a comma, never inside a hazard («mare mosso a riva»; `UsAlertNames`). With no alert to say and one that could not be read,
  «Allerte non leggibili» over the issuer, in `unknown`, as the Aeronautica's (§8.13b).
- **The sheet**: each alert on its colour with its hours, the service's name and office, its text
  whole and in English (only its line breaks, set at 69 letters for a printer, are joined); then what
  the three classes ask, and that Chiaro looks about once an hour and may miss a short warning.
- **On Alerts the highest class alone is the answer** (30 dic 2026), at `headlineSmall` as the Protezione Civile's, with its
  hours at `titleMedium`; the other classes stand under it, a class a line, at `titleMedium`. The bulletin has three hazards at
  most, this service had seven alerts in three classes on San Francisco. The hours are the
  banner's rule, over that class alone; the sheet has everybody's.
- **Alerts** says every state: in force, none, not up to date (a look over two hours old), not
  readable; and beside an alert that reads, a line for the ones that do not, as the sheet does. «Fino a nuovo avviso» is said
  only where the service names no end: a statement ends when its text does.
- **The notification** says what still holds: one withdrawn leaves it, hours that move are written again, without a sound, for
  every place followed. The sentence of the day takes a warning or a watch on the Protezione Civile's rung.

**8.13d The radar on Today** (27 dic 2026): no new surface. The word, the drawing, the sky and the «Now» cell are the hero's
own, in the state the radar gives (`docs/STATES.md` §5); the sentence of a rain the forecast did not have is «Sta piovendo: lo
vede il radar», with no end to it; the rain tile's line under a dry day is then «La previsione non aveva la pioggia di adesso»,
where «Niente ombrello oggi» would contradict the hero. The page's foot names the radar in **one line more of its own paragraph**, in the register of the line over it
(the committente, 27 dic 2026, from the phone: a second paragraph with the license in it stood badly, and «Pioggia di adesso: …» read as rain falling):
«Aggiornato alle 14:32 / Dati Open-Meteo, da più modelli / Radar della Protezione Civile, dati delle 14:35» («dati» and never «immagine» here: on a dry day the page has no image, and
a reader looked for one; the word is the radar page's, §8.3d). Where the radar
should have spoken and did not, the foot has no line for it: since 28 dic 2026 the radar's own row, right over it, says so and offers to ask again (§8.3d): no answer, or an image over 25 minutes old; a place not covered; the battery
saver (only with no look under 25 minutes old in the app: the cards' is the page's too). No colour, nothing before the first look, nothing abroad.
The license is with the others, in Settings → «Dati e crediti».

**The cards say what the page says** (same day, the committente: «deve esserci coerenza altrimenti non si capisce chi mente»). They read the same
look, in the brief register: «Sta piovendo». A look that changes the radar's word paints them again at once; when the image grows old, the alarm that
already ends a sentence asks for a new one where the radar had changed the card's now.

**8.14 NotificationsOffCard** (21 set 2026) — the one card in the kit that is about the app
rather than about the weather: the screen is promising a notification the phone will not
deliver, and says so. It wears the app's card corner, 28dp, with 20dp of inner air (§6, 15 ott
2026), as Today's one-time card pointing at the guide does: the two notices are one kind of card,
and both speak Alerts' scale, the title at `titleMedium` and the sentence at `bodyMedium` (from
`titleSmall` and `bodySmall`).

It is the standing repair for a hole VISION §5.8 left open. Four ready-made alerts ship
switched ON, and the permission was asked only by the act of switching one on — which a
fresh install never does. The switches said yes, the phone said nothing, and the only road
to the runtime dialog was to turn an alert off and on again. The dialog alone could not be
the repair either: Android shows it at most twice per install and then `launch()` returns
refused without drawing anything, and where the permission is held but notifications were
switched off in Settings it returns granted without drawing anything — a button that does
nothing, twice over. A card can be offered again every time, and says what is wrong before
it offers the fix.

A `Card` on `secondaryContainer` at the page's 16dp margin, above everything else on the
screen: `titleSmall` — "Le notifiche sono spente" — over `bodySmall` naming what is
promised and why it cannot arrive, then a `TextButton`. **The button says which door it
opens**: «Consenti le notifiche» where the system will still show its dialog, «Apri le
impostazioni» where it will not, because a button that promises a dialog and silently hands
over a settings screen is the same broken promise one layer down. A refusal that comes back
with no dialog left to show opens the settings screen in that same tap; one refusal is
taken as a refusal and forces nothing.

It is `secondaryContainer` and not the warning or error roles for the reason §1.1 gives
Avvisi's quiet card: this is a state of the app, not a state of the world, and the warning
inks belong to the weather. No icon, like the guide card it is shaped after — the words
carry it, and §2.3 wants the carrier before the colour.

**It is drawn only while something is really on**, and both halves of that are the rule.
On Avvisi: any ready-made switch, the official warnings, or an enabled rule of the reader's
own. On Sky: any subscribed moment or calendar row whose lead is not «mai» — the default
lead on its own is what a moment *adopts*, not a promise anybody has been made. With
everything off there is no promise to break and no card, because a screen that scolds a
reader about a permission it needs for nothing is inventing a problem, which is the same
fault in the other direction.

It re-reads the system on every `ON_RESUME`, because the repair usually happens **outside**
the app — in the settings page the card sent them to — and a card still sitting there after
the permission was granted is the same lie the other way round.

**Its second voice: a channel the phone has silenced** (15.3, 28 Oct 2026). The permission is
held and the master switch is on, but one channel was set to «none» in the system's settings,
or by a long press on one notification; `allowed` stays true, every `notify` on that channel
returns false, and the rule's card said «never fired» for life — the review's «it never warns
me». Same card, same place, its own words: `titleMedium` «Un avviso è silenziato» (plural
«Alcuni avvisi sono silenziati») over `bodyMedium` «Il telefono ha silenziato «I tuoi avvisi»:
non può arrivare», the channel named **by the name the system shows for it** — the word the
reader will look for on the settings page — and the button always «Apri le impostazioni»,
because no dialog can un-mute a channel: it opens that channel's own page
(`ACTION_CHANNEL_NOTIFICATION_SETTINGS`), the app's page where a device has none. Several
muted, one card that lists them in the page's order, in the reader's language («Maltempo» e «I
tuoi avvisi»), and opens the first. It is drawn only over a channel one of the switches below
promises on — the storm's switch carries the heat's channel too, the warnings' carries the
yellow only while it starts from yellow, the reader's channel only with an enabled rule — and
never while notifications are off altogether, where the first voice already says nothing can
arrive. A channel is created by the first `notify` on it, so a channel never created is not
muted and draws nothing. On Avvisi, the row whose channels are **all** muted fades its icon
like a row that is off (`OffAlpha`, 0.4): a row that cannot ring is off whatever its switch
says; one muted channel of two does not fade the row, because the other still arrives, and
the card names the one that will not. Re-read on every `ON_RESUME`, like the first voice,
and for the same reason. **The Sky has the second voice too** (15.13, 29 Oct 2026): with a bell
set and the reminders' one channel muted, the same card in the singular, «Il telefono ha
silenziato «Promemoria del cielo»: non può arrivare», with the button that opens that channel's
page; under the same rules as on Avvisi, so never over a channel never created and never while
notifications are off altogether.

---

**8.15 Settings** (design review, 23 set 2026) — the list was Material's plain rows under blue
headers, with the privacy note as a paragraph among eleven credits. Now:

- **The guide is a card** in `primaryContainer` at the top, with its mark and a chevron: it is
  the one thing on the screen that is not a setting.
- **Every group is a column of segments** (`SegmentedGroup`, since the Alerts review of 14 ott
  2026: one `surfaceContainer` segment a row, 2 dp apart, 20 dp outside and 4 inside), the
  grouping of the Sky and of Alerts, so the screens of switches and values look like one app.
  Until then each group sat on one `surfaceContainerLow` ground with hairlines, the Alerts
  screen's grouping of 23 set. The guide card and the appearance preview stand
  alone, at the Sky's card corner, 28 dp. A row whose tap leaves the app (a credit, the code, the
  system's language page) carries an arrow up and out, `ic_outward`, and one that opens a page of Chiaro's a
  chevron (25 dic 2026; both were the chevron); a fact with nothing to
  change (version, developer, copyright) carries none.
- **Privacy is a row, the credits a page, and about three rows** (25 dic 2026, committente). The
  privacy note stood open on the amber container, thirteen lines on the loudest ground of the page, and
  read as a warning: it is a segment that says the promise and one line on it, and opens on the whole
  account. «Informazioni» is the version with who wrote it, the code with its license, and «Dati e
  riconoscimenti», which opens a page of its own (`CreditsScreen`) with the six credits, each still
  the way to its source, as their licenses ask. They were eleven rows, with the GPL named twice.
- **The guide's chapters** (25 dic 2026) are cards on `surfaceContainerLow` at the card corner, 28 dp, 8 dp
  apart: the glyph at 24 dp in `primary`, the title at `titleMedium`, a chevron that turns, 60 dp at least.
  The ground is one step under the segments', so the samples inside (tiles, a moment's row) keep theirs.
- **The appearance previews itself**: above the appearance group, a slice of the canvas in the
  reader's palette at the golden hour (3°, where the two palettes differ most) with a
  temperature in their typeface and a condition in their icon set, and under it a verdict chip,
  a rain figure and a temperature bar in their semantic colours. Every choice below changes
  something in it the moment it is made. Silent to a screen reader: the rows say every choice.
- **Privacy is its own group and a statement**: a card in `secondaryContainer` with a lock, one
  line in `titleSmall` («Niente account, niente pubblicità, niente tracciamento.») and three
  facts, each checked against the code — no server of Chiaro's own, so places, alerts and settings
  stay on the phone; Open-Meteo gets only the place asked about or searched for, a position
  rounded to ~1 km (`LocationProvider`, two decimals); the official warnings bulletin comes from
  the Protezione Civile's GitHub repository, with no place attached (added in the review of 30 ott
  2026: the card had left that host out); no identifier.
- **The credits are a group of their own** («Dati e riconoscimenti»), apart from who made the app.
  The weather icons' line says «adattate per Chiaro»: the MIT licence does not ask for it, but a
  composed drawing is not the illustrator's, and the credit must not say it is.
- **Reset is an outlined button in the error colour** at the foot, not one more row: it is the one
  thing on the screen that undoes the others.
- **The order is the family's** (review of 30 ott 2026, against Passo's and Tempo's pages): what
  the app does first (units, updates, the sky's reminders, a «Widget» group of two facts), then
  the appearance, then language, privacy, about, credits. A row that leaves the app
  (the language row included) carries the arrow up and out (25 dic 2026; the chevron until then); the top bar keeps the
  page's colour as the list scrolls (25 dic 2026: it tinted, as on the sisters' pages, and the tint
  was the rows' own ground, which melted into it as they did into the bottom bar). What the family does not share is the
  grouping itself: Chiaro's segments against their one ground with hairlines (DESIGN §8.8). Kept
  on purpose, because here the segments are the Sky's and Alerts' too.

**8.16 A widget's own settings** (design review of «In parole», then of the other four cards,
23 set 2026) — the screen the launcher opens on long-press was one flat list: place, five
backgrounds, six colours, a slider, four switches, all radio rows under blue labels; the arc
card's own screen was the same list, twice as long, under a Compose copy of the card. Both
screens are now built from one kit (`WidgetConfigKit.kt`), so the five read as one:

- **The card comes first** on every widget: the real composition (§5, «A widget's settings
  show the widget») on a wallpaper of `primaryContainer`→`tertiaryContainer`, the sizes as
  chips under it («Com'è ora» first when the launcher has said the size), the form's one line in
  `bodyMedium` and the resize hint under it in `bodySmall`.
- **The Settings screen's groups**: `surfaceContainer` (since 25 dic 2026, the rows' ground
  everywhere; a step paler until then), 24dp corners, hairlines between
  switches, the heading in `titleSmall` primary above each card — so the widget's settings read
  as part of the same app rather than as a system dialog.
- **The background rows show their answer**: each carries a 44×30dp swatch of the ground it
  paints — the real sky of this moment when there is a report, the light and dark cards, the
  phone's two answers on a diagonal, the chosen colour. «Un colore» opens the card colours as a
  strip of 36dp swatches, the chosen one ringed and ticked in white (every card colour is a dark
  ground under white ink, §2.6), with its name under the strip. One `BackgroundSection` for both
  screens (`WidgetConfigChoicesTest`).
- **The chips are the grants the launcher can give**: each card's list is checked against its
  provider's own minimum (`WidgetPreviewSizesTest`), and the line under them is read off the
  same form functions the card lays itself out with.
- **The arc screen's twelve questions are twelve groups**; the warning and the week, each a
  heading over one switch, became one group, «Altro sulla card»; reset is the outlined button in
  the error colour, as in Settings.
- **Opacity is a row** with its value in the primary ink at the end, the slider under it.
- **Notes say what the card does, not what another card does**: the text card prints the warning
  as a word, so its note no longer promises a chip; the range note names its two arrows.

**8.17 Notifications** (review of the messages, 23 set 2026) — collapsed is the sentence,
expanded is that sentence plus the story, one fact per line with its consequence (Fase 6b).
What the review changed:

- **A picture where it says something faster than the lines**, in a custom expanded body
  (`notification_expanded.xml`, decorated by the system) with the big text kept on the
  notification for every surface that does not inflate custom views:
  - under a **rain alert** (an umbrella, or «Maltempo» for heavy rain), the next twelve hours
    of rain chance as bars on the world's 0–100%, a dashed 50% guide, the alert's window lit
    behind its bars («Maltempo»'s in the unstable container, the umbrella's in the primary),
    the worst hour labelled;
  - under a **storm, freezing-rain or heavy-snow alert** (20 Nov 2026, the review of PR #185),
    the same twelve hours as bars of what falls, millimetres an hour (centimetres for the
    snow), on the world's 0 to twice the heavy floor (7.6 mm/h and 0.8 cm/h, the state
    engine's own grades), so that the floor is the dashed guide at half height as the gale's
    bar is; the window lit in the storm's container, the most an hour brings labelled in its
    unit; one ink for the quantity, as the gale's. Until then they drew the rain's chance, and
    a storm rings at any chance: bars at 8% under «Temporale verso le 16» read as «unlikely»,
    the contradiction 17.1 took out of the text. No picture when nothing falls in the twelve
    hours: a row of empty bars is a chart of nothing;
  - under a **gale alert** (14.7, 27 Oct 2026), the same twelve hours as bars of the strongest
    gust on the world's 0–140 km/h (MeteoSwiss' level 5 in the lowlands, so the bar sits at
    half height and a hurricane fills the chart), the place's own bar as the dashed guide
    where the rain's chart has its 50%, the window lit in the storm's container, the
    strongest hour labelled in the reader's unit; one ink for the quantity, the hours under
    the bar in the quiet one — the verdict is the band, the guide and the label, never a hue;
  - under the **two summaries**, the day as Today draws it: the temperature as a curve
    coloured on the world scale with a soft area fading to its foot, high and low marked,
    the rain as its own row of bars under it (never a second axis, §9.1), and under the
    hours **the daylight ribbon** (§4, 21 ott 2026): the hero's own phases and forecast sky
    through the same functions, as the chart's baseline — what is left of today in the
    morning, all of tomorrow in the evening. Until then the night was a cool tint of the
    primary in rounded boxes over the curve, the one element of a notification with no
    sibling on any screen; the low's figure changes side rather than land on the rain's
    label or leave the picture;
  - under an **official warning**, the Dipartimento's grid: hazards by day, each cell its
    level's word on its level's container, «nessuno» as a hairline pill in the quiet ink.
  - under a **sky reminder** (21 ott 2026, `SkyPictures`), the scene of its moment: the
    window widget's and the hero's drawing of that hour's sky (§3.9), moon with phase and
    tilt, the stars that are out, the planets, the forecast's clouds, the brightest
    things named — one bitmap for both grounds, because a picture of the sky has no dress
    to follow the shade with; drawn only from a forecast hour the moment falls in, never
    from a report the verdict refused as stale. On 23 set 2026 the reminder got no picture
    because «a verdict is a word and a number»: true of the charts the app had then, and
    not of the picture the app has had since 20 ott, which is the hero of the screen the
    reminder opens and the sky the verdict is about.
  Nothing else gets one: a fired rule is the reader's own message. Each picture has a
  content description with its text equivalent.
- **Painted for both grounds, picked by the shade** (device report, 30 set 2026): every picture
  is painted twice, with the day scheme and with the night one, and the body carries both;
  its `values`/`values-night` visibilities show the one for the shade the system is drawing
  on. The app cannot choose: a notification is never repainted, the shade's night mode at
  reading is not the one at posting, and a morning summary painted with the night inks put
  near-white figures and hours on the pale day shade. The system re-inflates the body when
  the mode changes, which is the one moment that knows the ground.
- **A shade the app does not paint**: the ground under the picture is the system's — pale on a
  Pixel, grey and see-through on a Samsung — so the temperature line has a faint edge in the
  ground's ink (onSurface at 16% by day, 24% by night) under its world-scale colour, whose mild
  end otherwise thinned into the grey; the night is a rounded band per run of night hours,
  the rain window's shape, not a box in the corner; the low's figure hangs below and beside
  its dot, where the curve cannot be, instead of on the first hour's label.
- **Heights under the ceiling, and the lines measured before the post** (21 ott 2026,
  `NotificationFit`): the platform clips an expanded custom view at 256dp, so the pictures
  are 65–95dp at a phone's width, and no taller on a wider one; how many lines of details fit under this picture
  and this headline at the reader's font scale is arithmetic the notifier does, and which
  lines go in is measured — flowed with a `StaticLayout` at 14sp in the width the system's
  template leaves a custom body (the screen less 92dp, stock Android 12–16, less an 8% maker
  allowance for One UI's wider face), whole lines worth-first up to the budget, the view's
  `maxLines` set to the same number. Until then the view had a fixed cap of five visual lines
  and `ellipsize="end"`, and on a phone whose lines wrapped (Italian at a larger font, a rainy
  morning's sixth line, the evening's two long lines, a warning's note) it cut the last
  visible line's tail and dropped what followed without a word: the device report of 21 ott.
  Under the picture only what the picture does not draw: the rain's peak line under the rain
  chart, the summary's range under the day chart and the warning's note under the grid stay
  in the long text, whose every line is kept for the surfaces without a picture.
  `NotificationFitRenderTest` posts every pictured kind in Italian and English at 360, 384
  and 411dp and three font scales and inflates the bodies through the platform's template:
  no ellipsis anywhere; since 6 Dec 2026 also at a tablet's 600 and 800dp.
- **A line breaks where its phrases meet** (6 Dec 2026, from the S24 Ultra, where «Stanotte
  minima -1° verso le 04:00 · Gelo:» ended a row over «ghiaccio sui vetri al mattino»). A line
  with no form on one row is stacked at its seams (` · `): the fact over its consequence, each
  part a row that begins as a sentence, in the order of the banners' forms — fewer rows first,
  the whole phrase before the short one at the same count, so a short form on one row still
  wins. Where no form has every row on one line (a phrase longer than a row: a narrow phone, a
  large font) the long form is the view's to wrap, as before, stacked only where that costs no
  line. The Aeronautica Militare's notification, which has no picture and so shows its big
  text in the shade, lays it out the same way: the line over its issuer, the windows under
  «Nebbia, livello giallo:» where one of them does not fit a row, the source broken where its
  name allows («Servizio Meteorologico» / «dell'Aeronautica Militare, tramite MeteoAlarm»),
  never inside it. The other big texts, kept for the surfaces without the picture, are not
  stacked. The width a row must fit is the narrowest the shade may give: a phone's portrait
  column, and on a large screen the narrower of its portrait panel and the half of a split
  shade (AOSP's `sw600dp`/`sw720dp` margins; 492dp of column at 800×1280); the 8% maker
  allowance was measured on One UI 8 the same day (269dp of text at 384, where it gives
  268.6). Since 10 Dec 2026 it is also never wider than the column of the template redesigned
  in 2025, the one Android 17's image draws, which starts the content 20dp further in (248dp
  of text at 360 where Android 16's has 268; `NotificationFit.RedesignedStartDp`): under 342dp
  of screen that is the narrower of the two. And the text is measured at the size the view
  draws it, in whole pixels: at 1.15 on a 2x screen the exact size is 32.8px, the view's 33,
  and a row measured at the first was 3% shorter than the view made it. The render test runs
  on both Android images, 16's and 17's: they are two templates.
- **The picture stops at 95dp** (`notif_chart_max_height`, 6 Dec 2026) and stands at the
  column's start, under the text's edge: on a phone it spans the column as before, and on a
  tablet a picture that kept its proportions grew to 137dp at 600 and 192 at 800, took the body
  past the ceiling and left no line under it.
- **The brand's accent** (`notification_accent`, the vivid primary) on the small icon's disc,
  and the small icon itself is the launcher icon's blue hour in one ink (§3.8).
- **Words**: the morning summary says when it rains today, not only how likely; the night is
  «Stanotte minima 9°», not «fino a 9°»; a fired rule's reading carries its unit and the
  reader's decimal mark («· ora 21,4°», where it printed «— valore 21.4»), and each
  condition starts as a sentence.
- **The summaries lead with the day's sentence** (21 ott 2026): the hero's and the widgets'
  (`HeadlineEngine`, the official warnings at its top, the quiet day's own sentence after the
  ladder), in the longest form that fits one collapsed line — the full sentence, the widgets'
  brief one, a quiet day's two halves one at a time — with a full stop, because a line of the
  shade is a sentence where the hero's is a line. Until then the summary was the one surface
  that led with the provider's code and its numbers («Coperto. Minima 17°, massima 23°,
  pioggia 8%»), against §1's first rule. The numbers follow: the picture labels the high and
  the low where they happen, the long text says them as its first line. A day with no sentence
  keeps the factual line, whose rain clause prints only from the headline's «possible» floor
  (50%): «pioggia 8%» and «pioggia 0%» under a hero that says «asciutto» were two opinions on
  one sky. The morning's daylight line is the evening's: once the sun is up, the sunset and
  today's light against yesterday's («Tramonto 19:15 · 3 minuti di luce in meno di ieri»);
  before sunrise, the pair.
- **One hour, one temperature** (25 dic 2026). A danger of a single hour has no line for its
  hours: the collapsed line has just said it («Possibile pioviggine che gela verso le 08:00.»). And where
  the run's low and high print the same degree, always so over one hour, the line is
  «Temperatura -1°» and not «Temperatura da -1° a -1°»; what decides is the printed degree, in
  the reader's unit. The day chart's text equivalent and the quiet evening's sentence follow the
  same rule: «temperatura intorno a 3°», «domani intorno a 3°».

**8.17b Which notifications, and when** (review of the catalogue, 23 set 2026). The set stays
the same — storm, rain, the two summaries, official warnings, sky reminders, the reader's
rules — because each answers a question the others do not, and the review found no
notification to remove. What changed is **when** they speak:

- **An arrival is announced once, at its start.** «In arrivo» fires on the hour a run of
  weather begins, never on weather already falling; one spell across noon or a storm across
  midnight is one notification; the storm's rain never adds a second one.
- **A bulletin that repeats itself is quiet.** What a warning notification told is kept cell
  by cell (day, hazard, level); the next afternoon's bulletin saying the same is the
  card's to show. A new day or a higher level is news.
- **A warning's notification stays true while it stays in the shade** (7 dic 2026, the
  committente). Its words are a day's, and it is read when the reader looks: posted at 16:00
  with "Domani: arancione", the Protezione Civile's said the same the morning of the orange.
  So each carries the issuer's day it was written for (and the Aeronautica's the end of its
  first window), and at every run the shared job makes anyway, one still in the shade from an
  earlier day, or past the end of one of its windows, is written again from what it still has
  to say: no sound, no heads-up (a red included), under the time it first arrived so it
  neither rings nor climbs the shade; with nothing left at the reader's level it is taken away;
  one the reader dismissed is never brought back. And the system takes each away by itself at
  its last hour (`setTimeoutAfter`): the Aeronautica's when its last window ends, the
  Protezione Civile's at the midnight closing its last graded day. The timer is the system's,
  so nothing of the app wakes for it, and the rewrite rides on the job's run: no wake-up of its
  own. Between midnight and the first run after it the old words stand; it is night.
  What a rewrite may say (8 dic 2026, the review): **only what it said**, less what is over. The
  Aeronautica's carries the phenomena it told, each at its level, and a phenomenon it did not
  carry, or a higher level, is news, which comes with a sound or not at all. **The reader's
  channels**: a level on a channel they muted is not written in, and does not take away the
  level they kept (the Aeronautica's is written without it; the Protezione Civile's, whose grid
  cannot be drawn without its highest level, stays as it is until its midnight). **A region not
  read** (entries the app could not read) keeps its notification as it was: the source fails
  closed. **A place no longer followed** is not read any more, and its notification goes when it
  is due. The Protezione Civile's notification is filed under the place's own tag: until that
  day the id alone said whose, `3000 + id % 1000`, and two places could write over each other.
- **Every other notification leaves when what it says is over** (7 dic 2026, the committente),
  on the same system timer, so nothing of the app wakes for it: «In arrivo» (rain, storm, gale,
  heat) at the end of its run of hours, and an open-ended run (the data stop before the
  weather does) at the end of the forecast in hand; the morning summary at the midnight closing
  its day; the evening one at the midnight that starts the day it is about, when that day's
  morning summary takes over. The reader's rules: one on today at midnight, one on tomorrow at
  the midnight closing tomorrow, one on the next hours at the end of the hours it read (8 dic
  2026: `next_6h` said at 11:50 reads 11 to 16 and goes at 17:00; until then the end of the
  half-day it spoke in, which took it away at noon with the rain still ahead), one with hours
  of its own at the end of the band (the sunset, for «con la luce»), except a rule on a day's
  facts, which stays for its date: «domani gelo» said in a 7–9 band is still
  tomorrow's at ten. A rule on the conditions of now (`current.*`, «vento oltre 50 km/h») has
  no hour: its notification is taken away at the run that finds the condition false again,
  when its latch re-arms, and only the one posted for that place. A sky reminder at the end of
  its window, an instant 30 minutes after it; a window whose end could not be found again stays.
  One whose alarm the device held back past that end is not posted at all: it would announce a
  moment that is over, and its timer could not take it away.
  The sky reminder says the time and not the wait: «Alle 18:32», where it said «Tra 30 minuti,
  alle 18:32», true when posted and wrong at every later reading; a moment on another day says
  its day («Martedì alle 18:32»: the time alone would read as today's, «domani» would be wrong
  by the morning).
- **A fact about today speaks once, from 06:00** (rules on `today.*`).
- **A fact about tomorrow speaks once for its date, from 12:00 the day before** (rules on
  `tomorrow.*`, 15.9, 29 Oct 2026). In the morning the summary says today and the reader plans
  today; from the afternoon tomorrow is the day being planned, with an afternoon left to act in;
  at 18 the evening summary closes it, and the rule, keyed on the date it is about, never
  speaks a second time beside it. Past midnight «tomorrow» is the next date, and waits for noon.
  A rule with hours of its own speaks in its first band, the reader's morning winning over noon
  as their five o'clock wins over six: under a noon floor a «7–9» rule on tomorrow could never
  speak at all.
- **Quiet hours, 22–7 on the phone's clock**: everything arrives, nothing rings — except a red
  official warning and the sky reminders, which the reader set for the night. The Alerts
  screen's day strip draws them as a dashed line under the track, with one sentence saying so.
- **A downpour needs the ensemble's agreement to be «Maltempo»** (24 set 2026; the storm too
  until 17 nov 2026). A downpour code (RAIN) under a 20% chance of rain is not severe, for the
  alert, the Today headline, the widgets and the rules' `wmo_severe` alike
  (`AlertEngine.isSevere`, one definition). Measured on 148 runs over 31 places and 60 days
  against ERA5 rain: under 20% the run saw 1 mm 33% of the time and 5 mm 6% (any five hours:
  12% and 3%); at 20–29% 75%, at 30% and over 96%. **A storm code has no floor**: against the
  thunder the airports report the chance of rain says nothing about it, a storm under 20% had
  thunder within an hour more often than one over it, and in the Po valley the floor took one
  storm day in three off the page (`docs/STATES.md` §11, «The provider's hazards»). Ice and
  snow keep their code alone (dangerous in small amounts), and so does an hour whose chance
  the model does not serve.
- **The heat is a hazard of the app's own** (14.6, 27 Oct 2026): no code says it, the
  feels-like the rows carry does. The Today sentence takes a perceived 35 °C, the notification's bar
  (since 26 dic 2026, committente; 32, DWD's first level, until then: it was the sentence of more than
  half the summer's mornings in Italy), after every danger, the fog and the frost — ahead of it the day's peak
  and its hour, «Caldo: percepiti 41° verso le 13:00»; in it, when it lets up, «Caldo fino alle
  23:00», with the peak while it is still to come — and tomorrow's heat as its last rung. The
  notification «Caldo intenso» takes a perceived 35 °C for two of the next twelve hours,
  between DWD's two levels (32 and 38). Once per hot day and place, on the severe-weather switch and a channel of its own, with
  the morning summary's picture (the rest of today's temperature over its light, the heat's own
  shape), then its hours with what to do in them — water and shade through the middle of the
  day; from 38, out only in the morning and the evening — the thermometer's own range, now,
  and the UV. The two summaries carry the same line when their sentence does not say it. The
  Ministero della Salute's bulletins (three levels, 27 cities) stay out: no open feed per city.
- **The ground frost is the quiet evening's second half** (Fase 19.3, 1–2 Dec 2026, committente;
  `docs/STATES.md` §6 and §7): where the air itself freezes the Today sentence keeps the frost,
  and since 12 Dec 2026 says the fog on the way first when it comes before the air starts to freeze
  («Nebbia gelata verso le 23:00» when that fog freezes, which says the frost too)
  (since 9 Dec 2026 «Gelo stanotte, minima −2° verso le 07:00» from the day's peak; since 10 Dec
  2026 «Gelo, più intenso verso le 07:00» in the night the reader is in, where «Gelo verso le
  07:00» read as the hour it starts, and «Gelo domattina, minima −1° verso le 09:00» for a
  front's low past the night; since 13 Dec 2026, the committente, without the low's hour, which
  is right within one 26% of the time a day ahead in the Po valley: «Gelo stanotte, minima −2°»,
  «Gelo stamattina», «Gelo domattina, minima −1°», and the night line «Stanotte minima −1° ·
  Gelo: …»); where it stays over zero and a clear, calm night freezes the ground, the
  quiet day's sentence, past the day's peak, says «Asciutto per i prossimi 7 giorni, brina
  stanotte» («Dry for the next 7 days, ground frost tonight») where it said «domani tra 0° e 8°»,
  the week's first row again, and «brina stanotte» also once it is on the ground (until 10 Dec
  2026 «brina adesso», which held hour by hour twice in three). **One sentence, two facts,
  as the quiet day's always was**: in the evening the frost takes the weakest half's place, never
  the dry spell's and never the day's peak. **In the morning it is on, the first half** (10 Dec
  2026, committente): from midnight to the night's last frosty hour, in the dry spell's place,
  and after it how the day changes, «Brina stamattina, quasi sereno dal pomeriggio», or the peak
  on a day that holds one sky, «Brina stamattina, massima 8° verso le 13:00» (the high is on the
  hero's line already, the turn nowhere); «stamattina», never «adesso». **A morning whose air
  freezes too says «Gelo stamattina»** (12 Dec 2026, committente; «Frost this morning»), in the
  same place and with the same halves: the frost rung falls silent once the hour freezes, and the
  number alone left the coldest mornings the only frosty ones nothing named (right 96–98 times in
  a hundred on the frost archive). A fog later in the day waits for it; a freezing fog of the same
  morning, which says the frost too, does not. Whether it freezes now is the hero's own number, never the
  row of the hour (same day): the word never contradicts the figure above it. **An evening that
  already freezes says «gelo stanotte»** (same day), from sunset, as the quiet evening's second
  half in «brina stanotte»'s place (before it a freezing afternoon is the hero's number, and
  tomorrow's range keeps its place), never as a rung: the fog on the way, the wind and tomorrow's umbrella keep
  the line, and a cold spell does not hear it every evening over them. **On a day of one sky the second half is the next rain** when
  there is one, «Brina stamattina, prossima pioggia domani», and the peak only after it (12 Dec
  2026): the frost takes only what the hero already prints. **On the cards too**
  (10 Dec 2026): after the sky's word for now, «Sereno, brina stanotte», «Sereno, brina stamattina»,
  «Quasi sereno, gelo stamattina», «Sereno, gelo stanotte», and alone on the window's line when its weather line says the
  word. On a card the frost takes the turn's clause until the last frozen hour of the morning, at
  ten at the latest; what falls keeps it. **No hour** (the ground often freezes
  right after sunset, and «dalle 18:00» read oddly) and **never «sui vetri»**: the rule is measured
  on the night and on the ground. The evening summary's night line says «Brina: possibile sul
  vetro dell'auto al mattino» where it said «Notte fredda, cappotto se esci» (without «al mattino»
  where the row cannot hold it, so it stacks under the night instead of wrapping inside the
  phrase, 12 Dec 2026). Never a notification
  of its own: the reader's idea «Ghiaccio domattina» is the bell, and reads the same frost since
  that day. **On the week, tomorrow's row only**: with the morning's sky in the open day's
  sentence, «Sereno tutto il giorno, brina al mattino», «nebbia con gelo al mattino» (26 Dec 2026), where the rule is measured, «gelo al mattino» when the night's air
  freezes too (12 Dec 2026: the word the hero and the summary use); no other row says it. **Never a drawing**: the window widget's glass turned white on those nights for a day
  (19.4), and stopped (committente, 2 Dec 2026): the sentence says it, and the drawing cost more
  code and more of the sky than it told.
- **A storm possible on the day is a sentence, not a notification** (Fase 17.5, 19 nov 2026,
  `docs/STATES.md` §7): on a day no hour of which is a storm, CAPE of 500 J/kg or more over an
  hour of measurable, probable rain says «Possibile qualche temporale nel pomeriggio». The Today
  sentence takes it after the umbrella and before the heat, for the parts of today still ahead;
  the morning summary says it as a line after the rain, «· Tieni d'occhio il cielo», when its
  sentence did not; the evening's after tomorrow's rain and snow line, «Domani possibile
  qualche temporale nel pomeriggio · Tieni d'occhio il cielo». The cards' brief register:
  «Possibile temporale nel pomeriggio», or «oggi» over more than one part. Right about one day
  in two: no channel, no sound, no «Maltempo».
  **The twelve hours are the rules' own** (15.10, 29 Oct 2026, `WeatherReport.hoursAhead`): the
  hour under way and the eleven after it. The heat counts hours rather than announcing an
  arrival, so the hour under way is one of them — two hot hours, this one and the next, used to
  count as one — and a peak in it is said «Percepiti fino a 39°, adesso.», where «verso le
  14:00» at 14:30 named an hour already begun. The arrival alerts keep their window: they look
  for the hour a run starts, and leave the hour under way out on purpose.
- **The wind is «Maltempo»** (14.7, 27 Oct 2026): the one hazard no code carries, read off
  the rows' gust against the place's own bar — 70 km/h under 1 600 m, 100 from there up,
  MeteoSwiss' level 2 (its table has two bars and one line that moves, 1 000 m on the plains
  and the Jura, 1 600 m in the Alps; the app keeps the Alpine line, the bar that rings more
  where the two disagree) — with the elevation the forecast response carries, and the
  lowland bar where it carries none. One definition for the sentence, the notification, the
  widgets and the rules (`AlertEngine.severeBucket`, the code's hazard first, the gust after
  it), so a storm with a squall is the storm. The sentence is the gale's run and its peak,
  «Raffiche fino a 112 km/h verso le 00:00», in the reader's unit; the notification is the
  storm's — title, channel, one per gale and place, a gale across midnight one gale — with
  the gusts of the next twelve hours drawn (§8.17), the window's hours, the rain's peak when
  the window has an hour from 50% (the gale's alert covers the umbrella's run, so it carries
  its fact), the thermometer's range, now, the wind of now. The day's row never changes its
  word for the wind: the mark on its closed row (26 dic 2026) and the gust line it opens on are where a
  windy day shows. Measured on the
  winter of the fog (`PLANNING.md`, «14.7»): 35 notifications in two months over 26 cities,
  20 of them at Keflavik, Palermo and Catania, none in the Po valley.
- **The ideas**: «Caldo forte» (today's high ≥ 33°) joins as the heat's twin of «Ghiaccio
  domattina»; «Una notte senza pioggia» became «Dodici ore asciutte», because the rule has no
  hour and fired at nine in the morning with «Stanotte…», and on 15.6 (28 Oct 2026) left the
  ideas altogether: a rule on the next twelve hours' rain alone, firing up to twice a day,
  said nothing a reader had asked for. The rules made from it stay, as the reader's text. It
  comes back as the clear night the day the registry has a cloud variable and an hour.
  «Neve domani» (tomorrow's snow ≥ 5 cm) joins after «Ghiaccio domattina» on 15.9 (29 Oct
  2026), once the registry can read tomorrow: five centimetres is where a dusting becomes the
  road, the car and the morning, and it speaks at noon the day before.
- **The snow line in the evening** (14.8, 28 Oct 2026): when tomorrow is wet enough to be
  labelled so and the lowest line of its wet hours is within 1 500 m above the place or below
  it, the evening summary says «Domani neve oltre i 1 200 m circa · Qui pioggia, neve sulle
  strade più in alto», after tomorrow's rain and before its heat, with the open day's own
  words (§8.5b) and its «circa» when the line is the freezing level less 300 m rather than the
  model's. Not a hazard and not a notification of its own: a line of the summary, cut like
  the others when the body is short.

## 9. Charts and quantities

### 9.1 The three rules

1. **A quantity gets one hue, light to dark** (rain). A quantity with a meaningful middle
   gets two hues and a neutral midpoint (temperature). Never a rainbow, in either case.
2. **One axis.** No chart in this app ever carries two scales.
3. **The scale is anchored to the world, not to the data on screen** — 15 °C for
   temperature, 0–100% for probabilities. A self-scaling axis turns a quiet week into a
   dramatic one.

### 9.2 Marks

2px lines, 4px rounded ends anchored to the baseline, markers ≥ 8dp, a 2px surface gap
between adjacent fills, recessive gridlines (`outlineVariant` at 1dp, horizontal only).

The one deliberate exception to the 8dp marker: a **per-point dot on a dense series** — the
dots on the hour strip's temperature curve (§8.3) — is rhythm rather than a marker. It says where
the hours are, and every value is printed over it. An axis tick is not a gridline and lives
outside the plot: 1dp, 3dp long, under the baseline.
Direct labels on the extremes only — never a number on every point.

### 9.3 Every chart has a text equivalent

The hour strip prints every temperature on its curve and every chance from 20% under its bar,
and a wet strip's caption says the peak in words; the range bar's ends are printed; the next two
hours' caption says the spells and the heaviest quarter, and its page lists every quarter (§8.3c). This is both the accessibility floor and §1.2: a picture of a number is not a
number.

---

## 10. Accessibility

- **Contrast**: every ink token ≥ 4.5:1 against its surface, measured in §2.3 and asserted
  in §12. Non-text marks ≥ 3:1, with one declared exception measured and argued in §13.1
  (the weather icon on the widget's Cielo card, where the ground is a mid-tone sky). A quantity that is both drawn and printed therefore owns
  two ramps, and the fill one never paints a figure (§2.3). The canvas is covered by the scrim contract (§3.6).
- **Never color alone**: verdicts carry a glyph and a word; chart series are direct-labeled.
- **Type scale to 200%**: layouts wrap and reflow, they do not clip or ellipsize a value.
  The week rows and the metric grid are the two places this is tested, and both have a
  `fontScale = 2f` preview beside their normal one so the check is a thing you look at.
  Clipping was never the risk — there is not one `maxLines` in `ui/` — but **a column
  measured in dp holding text measured in sp comes apart on its own**: at 200% the week
  row's four columns, the hour cell, the timeline's clock and the Journal's strip date all
  held text twice their width, and nothing was cut off because it wrapped mid-value into
  a line the row had no height for. Two rules, in `ui/theme/TextScale.kt`: a column that
  holds text is **measured in text** (`Dp.forText()`, capped at 2.0 where the system's own
  slider stops), and past **1.5** a row of columns becomes **two rows** — the metric grid
  drops to one column, and the agenda's row puts its clock on a line above the name (§8.4,
  since Fase 16.2). 1.5 is measured, not round: above it the range bar had under 48dp left,
  which is a smudge and not a bar. The week row, which the number was measured on, asks its
  own width since 15 ott 2026 (§8.5) and splits into "which day, what kind of day" and "how
  warm" wherever its bar would fall under 48dp.
- **TalkBack**: reading order is canvas → sentence → freshness → content. Every icon has a
  description that says the word ("mostly cloudy"), never the glyph — or `null` where the
  words are right beside it and the row speaks once, which is the case for every one of the
  35 nulls in `ui/`. The ribbon reads its phases with times. Charts announce their extremes
  and their current value. Every row that can be removed can be removed without a gesture
  (`customActions`, Fase 9's predecessor pass), and the explorer's sky can be turned and
  raised without one (§8.8d).
- **Reduced motion**: §7. **Touch targets**: ≥ 48dp, always. Two things the app drew were
  smaller than that — the week row at 46dp (a 38dp icon, 4dp of gap, a 4dp ribbon; 48dp since
  the 6dp ribbon of 12 ott 2026) and the freshness chip at 32dp — and the Fase 9 pass went to
  fix them and found nothing to fix:
  Compose expands a pointer node's bounds to the platform's minimum touch target, so a
  `clickable` of any size is already 48dp to a finger. Worth writing down because the
  expansion has one hole: it reserves no **space**, so two small targets sitting closer
  than their expanded bounds fight over the taps between them. Neither case is that — the
  week's rows are 12dp apart and hold one target each, the chip is alone in its row. If a
  layout ever puts two small targets side by side, `minimumInteractiveComponentSize()` is
  the answer, and it costs layout height; spending that height where nothing is ambiguous
  buys the reader nothing.
- **Color vision**: the status set's measured CVD separation is in §2.3, and the mitigation
  is structural, not hopeful.

---

## 11. Localization in the UI

Everything on screen is prose or data, so **everything localizes** (VISION §8) — there is
no code register in this product to protect. Two mechanical consequences for design:

- Italian runs 15–25% longer than English. Every label is laid out for the longer string;
  no single-line assumption survives without a wrap test.
- Numbers and dates go through the locale's formatter, always: decimal separator, day
  names, 12/24-hour clock. A hand-built `"$h:$m"` is a bug — and so is a hand-built
  `"$pct%"`, which is the same sentence with a different unit and which the Fase 9 IT/EN
  pass found in five places. `Formats.percent` now, and `FormatsTest` checks every
  function in the file against **both** shipped languages side by side, because the
  failure mode of a formatter is being right in the language it was written in.
- A printed value never has a word welded into it in Kotlin. The air-quality tile printed
  its index with the acronym written into the source, and Kotlin is the one place a
  language cannot reach; the whole value is `metric_air_value` now.
- `Formats.dayLong` writes `EEEE d MMMM` rather than asking for a localized skeleton, and
  that is a decision, not an oversight: java.time cannot build "weekday, day, month,
  no year" per locale (that is ICU's `DateTimePatternGenerator`, reachable on Android only
  through `getBestDateTimePattern`, which would cost the file its purity and its unit
  tests). The order is correct for both shipped languages. Revisit it with the third.
- RTL is not a target language today, but no layout may hardcode left/right — start/end
  only, so that decision stays cheap.

---

## 12. Implementation and the guards

```
ui/theme/
  Color.kt      raw tokens, private to the package
  Scheme.kt     the four generated ColorSchemes of §2.2 and §2.5
  ChiaroColors.kt   the semantic extras of §2.3 and §2.5, behind a CompositionLocal
  SkyPalette.kt     the canvas bands of §3.2 and §3.7, and the mixing rules of §3.3–3.4
  Palettes.kt       the two dresses, gathered: scheme + tokens + sky, picked by AppPalette
  Type.kt Shape.kt Motion.kt
  ChiaroTheme.kt    the entry point
```

Two generators sit behind those files and neither's output is hand-edited:
`tools/gen_scheme.py` (the four schemes) and `tools/gen_vivid.py` (the vivid semantic
tokens under §2.5's ceiling, and the sky bands under that ceiling plus §3.7's floor), both
on the shared color arithmetic in `tools/color_math.py`. The icons' colours are a third
tool's, `tools/draw_icons.py` (§13.1), which measures every contour with the same arithmetic
before it writes a file.

Seven tests keep this document from rotting, in the series' habit of turning a design rule
into something CI can fail:

- **`PaletteContrastTest`** asserts every ratio printed in §2.3 and the monotonicity of the
  three ramps, and walks the printed probability from 0 to 100 to hold every step of it
  above the §10 floor. If a token is re-picked, the numbers in this file must be re-measured.
  Since §2.5 it runs over **both dresses**, and adds the two claims that make a second
  dress cheap: the vivid tokens hold the paper luminances, and the diverging ramp's
  midpoint is still a neutral in both.
- **`PaletteDocTest`** asserts the other half of that, and the half that had quietly gone
  wrong: it **reads this file** and checks that §2.2's and §2.5's named roles, §2.3's and
  §2.5's verdict tables and ramps, §3.2's and §3.7's eight bands each, §3.4's moon target
  and §3.6's and §3.7's scrim numbers are the values the app actually holds — hexes *and*
  printed numbers. Every check is **scoped to its section** since the second dress: the
  document now prints two tables of every shape, and a sweep of the whole file would
  happily measure the vivid ramp against the paper Kotlin and pass. It was
  written in Fase 9 because the audit that went looking found the moon's lift target still
  printing its pre-color-pass value, six days after the pass. Everything else matched, so
  the color pass was done; but "was done" is only sayable after looking, and this is what
  looks now.
- **`ScrimContractTest`** asserts §3.6 against the brightest band — of every band table
  (§3.7), at every half-degree, because the scrim composites per channel and that is the
  one contract held luminance does not carry across on its own.
- **`NoRawColorTest`** sweeps the UI sources and fails on a hex literal outside
  `ui/theme/`. It caught its first violation the day it was written — the canvas' own
  scrim color, which now lives in `SkyPalette` where `ScrimContractTest` guards the value
  the canvas actually paints with instead of a copy of it.
- **`SkyPaletteTest`** holds the canvas' claims, for every band table: darker after
  sunset, continuous at every altitude, an anchor renders as itself and a midpoint as
  neither, an overcast midnight is not a dusk, and an overcast full moon does not
  out-shine a clear one. Plus §3.7's own: the two tables anchor at the same altitudes and
  the same luminances, and drift by at most 0.0112 between anchors — because the blend is
  perceptual and a midpoint between two saturated colors is not the midpoint between two
  dull ones.
- **`ChiaroFamilyTest`** holds §13.1: every state the engine can say, every job of the Sky's
  catalog and every phase of the moon has a drawing of the family on both grounds; the app
  names every drawing the tool writes and no other weather drawing; every contour holds 3:1
  on the surfaces of both dresses, with the declared exceptions each held to the drawings it
  is for; and the platform's renderer, which is the widgets' and the notifications', draws
  each file with its contour.
- **`MotionTest`** holds §7's table and the one rule under it: the three springs are the
  three springs, and every one of them becomes the same 100 ms fade when motion is reduced.
- **`TextScaleTest`** holds §10's two rules; **`DayRowSplitTest`** the week row's own
  arithmetic since it measures its width (§8.5).
- **`StringsParityTest`** holds §11: every translatable string in both languages, the same
  format arguments, the same plural quantities, no blanks, and no `%` that would throw at
  the moment a sentence is needed. **`FormatsTest`** holds the other side of it — the
  formatter itself, in Italian and English at once.

And two things that are not tests, because they cannot be. **`tools/palette_sheet.py`**
renders both palettes to an HTML sheet, reading the hexes out of the Kotlin sources so it
can never drift from them. Run it and look at the result whenever a color moves: it is
what found that the golden hour was not golden at 3°, which every contrast and
monotonicity test in the suite had passed without complaint.
**`ChiaroFamilyTest`** does the same for §13.1 when `CHIARO_RENDER_DIR` names a folder: it
draws the whole family through the platform's renderer, on a light and a dark ground, at the
board's size and at the size of an hour's cell, because a test can say a contour holds 3:1 and
only a person can say a cloud looks like a cloud.

---

## 13. Open items

1. ~~The icon family~~ — **Chiaro's own since 11 Dec 2026**, drawn by `tools/draw_icons.py`
   (the committente, on a board of the whole set: the 28 conditions tried on a phone that day,
   then the rest). 92 drawings (the radar's dial since 28 Dec 2026): the conditions (and, since 26 Dec 2026, the storm of an open
   day, with its rain and without: the showers' sky with the storm's cloud and lightning), the marks of the metrics with the graded UV
   and pollens, the Sky's events, the moon's phases. Each is drawn twice, for a light ground
   (`ch_*`) and a dark one (`chn_*`), in **one variant** (no line and filled styles) and
   **still**.

   **Three hours, one light.** The app's three source colours paint it (§2.2): the golden hour
   is the sun and the lightning, the daylight sky is what falls as water, the blue hour is the
   moon and the stars; the clouds are the paper in shade. Every closed shape carries one linear
   ramp, from its light tone at the upper left of its box to its full tone at the lower right,
   the light of the app's icon (§3.8). The ramps are the same on both grounds: sun
   `#FFEDB5→#FFB83A`, cloud `#FBFCFF→#C3CEEB`, storm cloud `#E2E6F3→#9FACD2`, moon
   `#F4EEFC→#B6A0E6`, lightning `#FFE795→#FFA41C`, drop `#C4E6F8→#4BA6DB`, the eclipsed moon
   `#FBDDD3→#E9A093`; the sun's halo is `#FFC95A` at 50% from 55% of its radius out to nothing.

   **A full shape with a contour of its own hue.** A pastel fill does not hold 3:1 on the paper
   (the cloud's is under 2:1), so the contour, 2.25 units of a 64 box with round joins, carries
   the contrast and the fill carries the colour; on a dark ground the fill is enough and the
   contour softens the edge. The tool measures every contour on the surfaces of both dresses at
   each run and does not write under 3:1; `ChiaroFamilyTest` measures the files again.

   | | on the paper | on the dark ground |
   |---|---|---|
   | sun, lightning | `#C27A00` 3.29:1 | `#F2B544` 10.12:1 |
   | cloud, fog, horizon | `#7C8BB8` 3.20:1 | `#93A1CC` 7.24:1 (fog `#AAB6DA` 9.19:1) |
   | storm cloud | `#63729C` 4.52:1 | `#7B89B5` 5.37:1 |
   | moon | `#7A5FB0` 4.88:1 | `#A792DD` 6.88:1 |
   | rain | `#2A86C0` 3.79:1 | `#7CC4EE` 9.69:1 |
   | snow | `#5F7FD0` 3.68:1 | `#C3D0F7` 12.07:1 |
   | star | `#8A6FC2` 3.89:1 | `#D6C8F5` 11.86:1 |
   | wind | `#54889D` 3.71:1 | `#A9D3E2` 11.56:1 |
   | eclipsed moon | `#B5584A` 4.48:1 | `#E9A196` 8.82:1 |

   **The exceptions to the floor are declared**, and the test holds each to the drawings it is
   for. A second sign beside a first that holds the floor is lighter: the two drops or flakes
   of a possible state at 60% (2.13:1 and 2.06:1 on the paper; the shape says it too, one sign
   fewer), the echo under the horizon (1.90:1), the two outer trails of a meteor (1.97:1). The
   zodiacal light is a light and not a body: it has no contour and fades from the horizon up,
   as the halo fades outwards, and the horizon and the stars hold the floor. The number of the
   UV stands on the sun's disc, the same on both grounds, and is measured against the disc:
   `#7A4A00`, 4.34:1 on its full tone. The widget's sky card is the last one, and it has a
   paragraph of its own below.

   **Few bricks.** Sun, moon, cloud, drop, flake, bolt, veil and star: a state or a mark is a
   composition of them and of plain strokes, so nothing lacks a drawing. The sky climbs in
   steps as it did, the cloud at 0, 52%, 82% and 100% of itself from clear to overcast. **A
   graded mark says its level with what the tile already says** (§1.2): the UV is the sun with
   its number, drawn in strokes because a vector has no text; a pollen is its plant (the ear of
   grass, the tree, the sprig) over four points, as many full as its level.

   **A contour over a ramp is a path of its own.** The platform's renderer, which is the
   widgets' and the notifications', paints a path's fill and stroke with one paint and leaves
   the fill's shader on it: a solid stroke came out in the fill's ramp and the contour was
   gone, where Compose's renderer drew it. Two paths have no paint to share.

   **The navigation bar keeps silhouettes** (`ic_tab_today`, `ic_tab_sky`, the tool's too): the
   bar says which tab is open with one tint, and a pastel drawing would not change with it,
   would lose its sun on the open tab's amber pill, and would say «it is sunny» where the bar
   means «the forecast». The Sky's is the family's moon with its four-pointed stars at
   Material's weight (a 2 dp line, 20 dp of drawing); the sun keeps its rays, which the
   family's sun does not have, because one colour cannot draw a halo; the bell is Material's.
   The app's own mark follows the same rule since 11 Dec 2026 (§3.8): a halo on the launcher's
   badge, rays on the themed icon and in the status bar.

   **The family before this one was Meteocons** (github.com/basmilius/meteocons, MIT): v2 from
   Fase 2, v3 from Fase 13, brought in by an importer, with the drawings it lacked composed
   from its own, in a line and a filled style, each for two grounds, the conditions animated
   since 7 set 2026. It left the repo on 11 Dec 2026 (the committente: «togli tutto»): 4 164
   drawables, twelve tools, four tables, eight tests, and the three choices that picked among
   its variants, «Weather icons» and «Animated icons» in Settings and a card's own icon style
   in a widget's. Its account, some 570 lines, is this section in the file's history before
   that date. What it learned and still holds is said here, in the present.

   **The reasons of the mapping are beside its arms** in `ChiaroIcons`, and `ConditionIconsTest`
   and `SkyMomentIconTest` hold the table: codes 0 to 3 are four drawings a reader tells apart
   (codes 1 and 2 shared one for three phases, and no test asked); overcast is one cloud, a
   second behind it read as a moon, and everything that falls from a closed sky falls from
   that cloud; a shower is the «poco nuvoloso» sky with what falls; a possible state has one
   sign fewer and lighter; freezing rain is what falls over a slab of ice
   (26 Dec 2026: a crystal beside the drops was read as rain and snow).

   **The sizes are one ladder, `ui/icons/WeatherIconSize`**: the hour strip 32dp, the week row
   38, the agenda's and the Sky's rows 34, a page's one glyph 42, the events guide's index 51,
   each with its measurement in that file. The order is the reading order: the strip is
   scanned sideways, the week is read down, a line of prose leads with the smallest glyph. The
   rungs were set on the family before, and they are kept: this one fills its box alike, the
   ink of the 28 conditions 48 units of 64 wide at the median, the plain cloud 32 tall where
   the old one was 30 (measured 11 Dec 2026 on the files the tool writes).

   **A body keeps its size from one drawing to the next, and a body alone takes more of its
   box** (the review of the sizes, the committente, 11 Dec 2026). The family before was brought
   to one size by its importer, every drawing to a geometric mean of 0.69 of its box, whatever
   it showed: that is the «zoom» those drawings had, and it left with them. This family is not
   normalised, on purpose: the cloud of the overcast sky is the cloud the rain falls from, so
   a row of hours does not jump when it starts to rain. What that left was the bodies alone:
   the board draws one sun, 14.5 units of radius, alone and beside a cloud, and alone it took
   0.49 of its box among clouds 0.75 wide and showers 0.82 tall; a phase of the moon took
   0.44, a dot at a row's 20dp. So `alone()` in the tool draws them larger about their middle:

   | | was | is |
   |---|---|---|
   | the sun alone (clear, veiled, the UV's, the golden hour) | r 14.5, 0.49 of the box | r 18, 0.60 |
   | the moon's eight phases, the eclipsed moon | r 13 and 14.5, 0.44 and 0.49 | r 18, 0.60 |
   | the clear night, the veiled night's moon, the eclipsed sun, the pollen's flower | 0.50 to 0.55 | a fifth more, 0.60 to 0.65 |

   The contour keeps its 2.25 units, one line weight in the family, and the UV's number grows
   with its disc, strokes included. Nothing with a cloud moved. The geometric mean of a
   drawing's ink now runs from 0.60 to 0.81 for the conditions (0.49 to 0.81 before), and
   `ChiaroFamilyTest` holds the floor, the 0.60 of the lone bodies, and the air the widgets
   count on: a condition's ink inside 0.06 to 0.95 of its box in height, 0.10 to 0.95 across.

   **The widgets are not on the ladder, and their drawings grew where the card had the room**
   (the same review: «più grandi, senza sacrificare il resto del layout»). The hours' strip
   draws 36dp where it drew 32 and the days' row 32 where it drew 28, each into the 2dp of
   air it had over and under it, so the rows are as tall as they were: the card's rows are
   budgeted on those heights to the dp, and 2dp more on each take the days off a three-row
   card three cells wide when it carries a warning, the range and the rain. The air between a drawing and its
   two lines of text is the drawing's own (2.4dp at the least, 5 for a rain). The list of
   hours on the narrow tall card draws 28dp in its 30dp row (24 before), the Sky's rows 22 in
   their 24 (20 before). **The one-row card's glyph did not grow, because it has no room to**:
   its box is centred on the figures, and what a larger one meets first is the place's line,
   2.0dp over a night's showers on the reference row's 42dp glyph, 3.4 over a day's, 5.0 over
   a rain's cloud, where the rule asks for 3. Its drawings are larger all the same where they
   were small: the sun there is the sun alone. A card still places its glyph on the leading
   margin of its drawings, 7 to 8 units of 64 for everything with a cloud and 13 for the
   sun's disc (its halo comes to 3).

   **The graded marks, the rule in two halves** (Fase 13, and a device report of 11 set 2026):
   a glyph may only say a level the tile already computes and already says in words (§1.2),
   **and that a reader can actually see.** So the UV is graded per unit, because the tile
   prints the integer, and a pollen at the four levels the tile says, with no drawing for
   «none», which the tile does not draw. The wind is not graded: its words have five bands,
   and the Beaufort number is said nowhere on screen. The pressure is not graded either: what
   tells one dial from another is where a needle points, and at a tile's size that is not a
   thing a reader sees. The details grid's eyebrows are this family's since 11 Dec 2026
   (§8.6; until then ten Material glyphs in one ink), and none is graded there: at 24dp the
   level is the value's and the track's to say.

   **The one ground the family does not clear, declared.** The widget's **Cielo** card is the
   sky brought down in its own hues for one white ink (§2.8), and at its brightest that ground
   is **Y 0.169**, a mid-tone: an ink clears 3:1 there only at Y ≥ 0.61 or Y ≤ 0.02, with
   nothing in between, and most of a weather family lives between those two. On it the card
   draws the dark ground's drawings (measured 11 Dec 2026 on the files the tool writes):

   | | light tone | full tone | contour |
   |---|---|---|---|
   | cloud | 4.68:1 | 3.05:1 | 1.88:1 |
   | sun | 4.12:1 | 2.78:1 | 2.62:1 |
   | lightning | 3.91:1 | 2.42:1 | 2.62:1 |
   | storm cloud | 3.85:1 | 2.13:1 | 1.39:1 |
   | drop | 3.66:1 | 1.78:1 | 2.51:1 |

   Every ramp's light tone clears the floor, so every shape is there from its lit side; only
   the cloud's full tone does, and 9 of the family's 11 contours fall short. The sun is the
   case a reader looks at: its contour is at 2.62:1 and its fill runs from 4.12 down to 2.78,
   where the sun of the family before stood at 3.00, which is what `SkyInkContrast` is 4.8
   rather than 4.6 for (§2.8). `ChiaroFamilyTest` holds the new sun to 2.6, so it cannot get
   lighter unseen; whether 2.6 is enough at noon is a phone's to say, and it is open
   (`PLANNING.md`, «Le icone di Chiaro»).

   Three ways out were measured in September 2026 and turned down, and the reasoning stands.
   Putting **every** colour above the floor means a near-white family where a cloud, a
   raindrop and a sun stop being different things. Raising the scrim needs alpha ≈ 0.93,
   which is a black card with the memory of a sky behind it. Tinting the glyph to the card's
   own ink is the cheap and complete fix, and **the committente turned it down on product
   grounds: the coloured icons are much of what makes the widget worth looking at, and a
   monochrome silhouette buys a ratio at the cost of the thing itself.**

2. ~~Dynamic color default~~ — **resolved 7 set 2026, the other way**: dynamic color
   ships **off**, and the generated vivid scheme of §2.5 is what a fresh install wears.
   The reason the item existed was that a wallpaper-derived scheme makes every store
   screenshot a different app; the reason it resolved this way is that it also makes the
   palette choice invisible — with dynamic color on, a dress reaches only the ramps and
   the sky, which is exactly what the first device look reported as "barely a change".
   On device and in the store, the app now looks like itself. It stays one tap away for
   readers who want their wallpaper back.
3. ~~The brand mark~~ — **shipped, 3 set 2026**: the icon family's starry-night
   crescent, fill style, set low in the badge over two calm waves; everything inside the
   33-unit safe circle, and the `<monochrome>` layer reuses the same drawable.
   **Repainted in the vivid dress, 7 set 2026** (committente), that being the palette a
   fresh install wears since item 2 above resolved. It is hand-drawn, so it does not
   come out of a generator, but it moves by the same rule `tools/gen_scheme.py` uses:
   each ink keeps the CIELAB lightness it was drawn at and takes its hue and chroma from
   the vivid source of §2.5. Moon and near wave `#3589AC` → `#317DF5`, stars `#C27D08` →
   `#BB8000`, far wave `#6493A5` → `#6288E8`, ground `#F4F1EA` → `#E9F2FC`. Holding the
   lightness holds the badge's contrasts against its own ground — 2.99 → 3.00 stars,
   3.50 → 3.45 moon, 2.97 → 2.99 far wave — and the stars barely move because at L\* 58
   both palettes' ambers are already on the sRGB gamut edge, which is the same fact
   §2.5 records about the tokens that do not move.
4. **`heroTemperature`** is an extended type role, not a Material one. Confirm it survives
   contact with the expressive scale rather than becoming `displayLarge` with a tighter
   line height.
5. **The pushed pages on a wide window** (§8.12c, 15 ott 2026). Settings and the guide still take
   the whole window (the rail leaves under them as the bar did), the sky's guide and its event
   pages the whole width beside it. They want their own
   reading column with the top bar kept at the window's edges (a list-detail pane for Settings
   on an expanded window is the candidate), measured on the same three devices as Today. The
   same question holds for the sheets Sky and Alerts open (an event's page, the rule editor):
   on an expanded window the detail pane beside the list is the candidate, where today the
   sheet rises over both panes (16 ott 2026).
6. ~~Alerts' bar when the answer has scrolled away~~ — **shipped, 16 nov 2026** (§8.9b): the
   level's mark and its phrase while the bulletin in hand warns of something, nothing on a
   quiet day. Proposed in the review of 12 nov 2026, taken as proposed.
