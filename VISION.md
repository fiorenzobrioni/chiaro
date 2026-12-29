# VISION.md — Chiaro

> **The weather app that tells you what to do about it.**
> The same engine as the app it came from, with the code editor taken off.

Chiaro is the **daylight edition** of an earlier weather app drawn as a code editor («the earlier
app» in this document; it no longer exists, §7.3): the same
data layer, the same astronomy engine, the same rules engine, the same honesty — rendered for
somebody who has never opened a terminal. The earlier app is furniture for developers and was built that
way on purpose; Chiaro is the same product for everybody else.

It is not a replacement and not a rewrite. The two apps ship side by side, from the same developer
account, sharing a verified core (§7). The earlier app keeps its audience; Chiaro goes after the one
the earlier app deliberately excluded.

This document fixes the premise (§1), the positioning (§2), the product identity (§3), the design
language (§4), the screens (§5), the parity map (§6), the architecture and what is reused (§7),
localization (§8), data/battery/privacy (§9), the roadmap (§10), success criteria (§11) and the
decisions still open (§12).

---

## 1. The premise

### 1.1 Two editions, one engine

Everything below the UI in the earlier app is domain logic with no opinion about looking like a code
editor: an Open-Meteo client, a mapper, a Room history, a WorkManager sync job, a WMO code table,
an alert engine, a rules engine, and a full solar/lunar ephemeris. That is roughly two thirds of
the codebase and effectively all of the tests. Chiaro takes it as it stands and puts a Material 3
product on top.

The consequence to keep in mind through the whole document: **no feature in this VISION has to be
invented, only presented.** The engineering risk of Chiaro is not "can we compute the golden hour",
it is "can a person who does not know what a golden hour is understand why we are telling them".

### 1.2 What survives from the t-series

The skin is thrown away. The soul is not, because the soul was never the monospace font.

- **The file must not lie** becomes **the screen must not lie**. Missing data is absent, not zeroed.
  Stale data says how old it is instead of posing as current. Estimates are labeled. A number is
  never invented to fill a layout.
- **A verdict always ships with its arithmetic.** The earlier app prints `~ unstable  cloud 61%`; Chiaro
  prints a chip that says *So-so* with *61% cloud* next to it. The evidence travels with the
  judgement, always.
- **Battery is a feature.** One shared periodic job, no polling, no foreground services, no
  background location, inexact alarms only.
- **No account, no ads, no tracking, no API key.** Open-Meteo stays the provider precisely because
  it keeps the app free without a login wall.
- **PLANNING.md is a log**, not a backlog: every decision and every deviation recorded with its
  reason. The closed periods are archived, frozen, in `docs/planning/`. Tests run before any APK is built.

### 1.3 What is deliberately left behind

- The editor metaphor in full: no files, no tabs, no gutter, no syntax colors, no `$` commands,
  no diff hunks, no crontab, no JSON on screen.
- The fixed dark palette. Chiaro follows the system by default and supports dynamic color; the
  reader can force either mode (§4).
- Emoji as iconography (§4.5).
- Jargon of every kind. Not "translated jargon" — **absent** jargon. Where the earlier app taught the
  reader a borrowed word and glossed it in `HELP.md`, Chiaro simply never borrows it.
- The dot-notation vocabulary (`golden_hour.pm`, `next_6h.precip_chance_max`). It stays in the code
  as identifiers and never reaches a screen.

---

## 2. Positioning

### 2.1 The field

The Play Store's weather category is saturated at both ends and empty in the middle.

- **Everyday apps** (the pre-installed one, the big branded ones, the widget-first ones) answer
  "what is the temperature and will it rain". They are competent, ad-supported, account-hungry,
  and interchangeable. None of them knows anything about the sky beyond a sunrise time.
- **Sky apps for enthusiasts** (Astrospheric, Clear Outside, Ouranos, Solora and the astronomy
  almanacs) answer "will I see anything tonight" with cloud, seeing and transparency layers. They
  are excellent and they are unusable as an everyday weather app: the audience is astrophotographers
  and the UI says so.

Nothing in between asks the question most people actually have, which is neither of those two:
**"is it worth going outside, and when."**

### 2.2 The gap Chiaro takes

Three things Chiaro can do that the everyday apps structurally cannot, because they do not compute
them, and that the enthusiast apps will not do, because their audience is not this one:

1. **The sky's agenda, with a verdict.** Sunrise, golden hour, blue hour, the genuinely dark window,
   the moon, the meteor peaks — each with *will the sky allow it* answered from the same hourly
   cloud and precipitation forecast the app already downloads, and the number that decided it
   printed beside the answer. The engine exists and is tested; this is presentation work.
2. **Memory of the forecast.** The earlier app already stores every fetch as a snapshot and diffs the next
   days against the previous fetch. Nobody in the mainstream tells a user that Saturday's forecast
   *changed*: rain 70% → 30% is more actionable than either number alone. From 14 ott 2026 this was
   a section of Today, "What changed" (§5.2.6), and no longer a screen of its own: the Journal that
   read the whole history back was removed (§5.5). **Removed on 23 nov 2026** (committente): measured
   on the archives of Fase 18, a day's high moves by a degree or more from one run to the next in a
   quarter to a half of the comparisons, inside the forecast's own error, and three revisions in ten
   are taken back by the next run; the section said mostly the model's noise. Something that says
   what changes a plan may come back, designed and measured on its own.
3. **Alerts the user writes.** Not five fixed switches — an alert built from real variables
   ("rain in the next 6 hours above 70%", "tomorrow morning below 0°"), with templates for people
   who do not want to build anything, and a preview that runs the rule against today's data.

Two more differentiators are look-and-feel rather than data, and matter just as much on a store
page: **the sky canvas is computed** (§4.2), and **the app opens already answered** (§3.3).

### 2.3 The promise

> **Il meteo che ti dice se conviene uscire, e quando.**
> Weather that tells you whether it is worth going out, and when, and never invents anything
> to say it.

---

## 3. Product identity

### 3.1 What Chiaro is

A fast, honest, beautiful everyday weather app with a planner for the sky attached, free of ads,
accounts and tracking, that works offline with the last data it managed to fetch and says so.

### 3.2 What Chiaro is not

- Not a radar/satellite app: no map to browse (§12). Since 27 dic 2026 the radar answers two questions, in
  Italy: whether it is raining now, and where around the place. The whole country is the Protezione Civile's own map, a tap away.
  And a third, on that page and when it is asked for: which way it is going, by its last hour in motion, thirteen real images and nothing after the last.
- Not a social app. No sharing feed, no photo uploads, no community reports.
- Not an astronomy app. The sky section plans the naked-eye sky; seeing, transparency, Bortle
  ratings and telescope talk stay out.
- Not a dashboard for enthusiasts. Every advanced number is one tap deeper than the answer.
- Not a re-theme of the earlier app. A person who used both should recognize the honesty and nothing else.

### 3.3 Product principles

1. **Open and know.** The app renders the cached report before the network is even asked. There is
   no full-screen spinner in this product, ever: content first, freshness stated, refresh silent.
2. **One sentence before any number.** The top of the home screen is a computed line — "Umbrella
   around 17:00, clear after that" — built from the alert engine and the next hours. Numbers follow
   for the people who want them. On a day with nothing to warn about (since 12 ott 2026) the line says
   what a quiet day is still planned by: when the next rain is due and when it will be warmest —
   "Next rain Sunday, warmest around 16:00" (the high is printed right above), or "4° warmer than yesterday" when the history
   has yesterday — never a filler. **The day's peak divides it** (committente, 9 Dec 2026): until
   the warmest hour, and never before midday, the line is about today, past both about tonight
   and tomorrow. A frost of the
   night ahead is said from the peak on, with its night ("Frost tonight, low of 0°"; since 13 Dec
   2026 without the low's hour, which a day ahead is right within one hour a time in four in the
   Po valley), never at breakfast 21 hours early; tomorrow's umbrella and heat wait for the peak as
   well. A quiet morning whose sky still turns says how, without the stretch the hero already
   shows: "Mostly clear from the afternoon, warmest around 13:00"; a widget, which prints no
   word for the sky, says it first: "Cloudy, mostly clear from the afternoon". A morning whose
   ground is frozen under an air above zero opens with that (10 Dec 2026): "Ground frost this
   morning, mostly clear from the afternoon", and a morning whose air freezes too with "Frost this
   morning" (12 Dec 2026): until then the coldest mornings were the only frosty ones the line did
   not name, the frost being the hero's number. On a day that holds one sky the next rain follows
   the frost ("Ground frost this morning, next rain tomorrow"), the high only when there is none;
   on a widget "Clear, ground frost this morning". A fact already true, said because it is what
   somebody needs to know before leaving the house. An evening that already freezes ends its quiet
   line with "frost tonight" (12 Dec 2026), never over the fog, the wind or tomorrow's umbrella.
3. **Every number says what to do with it.** UV 7 is not a number, it is "burns in about 25 minutes,
   wear something". AQI 112 is "fine for a walk, not for a run". This is the mainstream inversion of
   the series' evidence rule: the earlier app ships the arithmetic with the verdict, Chiaro ships the
   verdict with the arithmetic.
4. **The screen must not lie** (§1.2), including about itself: a section with no data is not drawn.
5. **Depth is optional, never mandatory.** Three levels: the sentence, the card, the detail sheet.
   Nothing important lives only at level three.
6. **Speed is a feature with a number on it**: cold start to first painted content under 400 ms on a
   mid-range device, every navigation under one frame budget, no jank on the canvas.

---

## 4. Design language

The design system is called **Chiaro** as well, and its written form lives in `DESIGN.md`
(to be produced in Fase 1, the way `obsidian_syntax/DESIGN.md` did for the t-series).

### 4.1 Material 3 Expressive, done properly

Material 3 with the expressive type scale, shape scale and spring motion — used as a system, not as
defaults. Chiaro must read as *a designed Material app*, which means committing to the parts most
apps skip: real shape variety, real motion physics, button groups and FAB menus where they earn
their place, and a color scheme that is generated rather than hand-picked.

- **Dynamic color** available (Material You, wallpaper-derived) but **off by default since
  7 set 2026**: the app opens looking like itself, on the device and in the store screenshots
  alike, and the palette choice below only says something when the wallpaper is not answering
  for it. One tap brings the wallpaper back.
- **Two curated palettes, and the reader picks** (7 set 2026): *Paper*, the warm identity, and
  *Vivid*, the same design at the brightest colors a screen holds — cool white, an azure accent,
  saturated ramps and sky. It is one choice over the scheme, the semantic tokens and the canvas,
  and it applies even under dynamic color, because none of those ever followed the
  wallpaper. DESIGN §2.5 carries the rule they were derived by and the measurements.
- **The theme follows the phone**, and light and dark are complete and equal. Dark was the
  default for a few hours on 7 set 2026 (committente), on the grounds that the hero is a painted
  night sky for half of every day and that the vivid palette was picked for its dark scheme;
  the same committente reversed it the same day, and *Same as the phone* is the default again.
  The reason is the one the dark entry already stated as its own cost: an app that ignores the
  phone's light mode reads as broken, and a default is what most readers will ever see. Both
  dark schemes are one tap away, and a phone in dark mode still gets them without asking.
- **No skeuomorphic weather art.** No 3D glass droplets, no photographic backgrounds. The visual
  interest comes from color, gradient and motion driven by real data.
- **The sky moves, the weather icons do not** (11 Dec 2026). The icons moved from 7 set 2026,
  the animations of the family the app had then; the app's own family (§4.5) is still for now,
  and the drawn sky is what moves: on by default, off in one tap, and always off when the phone
  asks for less motion. DESIGN §7.1 has the rules and the costs.

### 4.2 The sky canvas (the signature)

The home screen's hero is a gradient computed from the actual sky above the active city: the sun's
altitude from the ephemeris (`AstronomyEngine`), the cloud cover and precipitation probability of
the current hour, and the moon's illumination at night. At 05:40 under 90% cloud it is a flat grey
blue; at 19:20 under a clear sky it is the amber the reader can see out of the window; at 02:00
under a full moon it is not black.

This is a differentiator precisely because it is not decoration: it is the same ephemeris that
drives the sky section, so the canvas cannot disagree with the data below it (there is a test for
that in the earlier app already — one engine, one sunrise). Competitors animate a generic loop; Chiaro
paints the sky it just described.

The canvas draws more than the gradient since 15 ott 2026 (DESIGN §3.5, §3.9): one shader paints
the hour's clouds at the cover the forecast gives, the high veils of its cirrus, the sun and the
moon where they stand, behind those clouds (19 ott 2026), the stars of a dark clear night, the rain
or snow of a wet hour, and moves them with the real wind — every
element from the data, so it is still the sky the screen describes and never a generic loop. It
moves only while the weather may move (the reader's switch, the system's animations, battery
saver, a page at rest, the canvas on screen), at 15 frames a second for a drift and 30 for a
fall, and it never lets a pixel grow brighter than the scrim's contract allows.

### 4.3 The daylight ribbon

A thin horizontal band, used on the canvas and on every day row of the week, showing night,
astronomical/nautical/civil twilight, daylight and the golden hours as color segments, with "now"
marked. It is the one component that says at a glance what a whole day of light looks like, it is
unique to this app, and it is recognizable in a store screenshot at thumbnail size. It comes free
from the ephemeris. Since 12 ott 2026 it also carries the day's forecast sky, painted with the
canvas' own colors hour by hour, with the wet hours marked under it: each day of the week says
*when* it is clear, grey or wet (DESIGN §4).

### 4.4 Type, shape, motion, density

- **One type family**, a humanist sans (Inter or the platform default; decided in Fase 1), never
  monospace — the t-series owns monospace and Chiaro must not read as its sibling.
- **The expressive type scale**, used with real contrast: the current temperature is display-sized,
  the headline sentence is a title, everything else is body. No mid-sized soup.
- **8dp grid**, generous corner radii from the M3 shape scale, cards with tonal surfaces and no
  drop shadows heavier than M3's elevation-1 (the series' distaste for fake depth survives, but as
  restraint rather than prohibition).
- **Spring motion** for every state change, shared-element transitions from a day row to its detail,
  predictive back everywhere.
- **Density**: the home screen fits Now, the sentence, and the beginning of the next hours above the
  fold on a 6.1" phone. Everything else is a scroll, never a tab.

### 4.5 Iconography (the emoji have to go)

The earlier app renders weather as Unicode emoji inside the JSON, which was right there and is wrong here:
emoji are rendered by the system font, differ per device and per OEM, cannot be tinted, and read as
cheap in a designed layout. Chiaro needs a **vector icon family**: one weight, two tones, animated
for four or five states (rain, snow, wind, sun, moon), covering the full WMO code table plus the
sky events.

This is the one substantial *new* asset the product needs and the one line item that costs real
design money. Options, in order of preference: adopt a permissively licensed open set (Meteocons and
similar sets are MIT — the license must be verified file by file before adoption), commission a
small custom set, or draw a minimal set in-house for v1 and commission later. Recorded here because
it is the only dependency in this document that code cannot satisfy.

**Decided twice.** The first option was taken in Fase 2: Meteocons (MIT), with the drawings it
lacked composed from its own. On 11 Dec 2026 the third was (the committente, on a board of the
whole set): **the family is the app's own**, 89 drawings (92 since 28 Dec 2026) in its three source colours, one
variant, still, drawn by a script, and Meteocons left the repo the same day. DESIGN §13.1 has
the family and its measurements.

### 4.6 Accessibility

Non-negotiable, and one of the reasons this edition exists.

- Every icon and every chip has a content description that says the *word*, not the glyph.
- Contrast checked in both schemes and against dynamic-color palettes, including the canvas: text
  over the gradient always sits on a scrim that guarantees the ratio.
- Full support for large font scales up to 200% — the layouts wrap, they do not clip.
- Reduced-motion honored (§4.2). No information carried by color alone: every verdict chip carries
  a word.
- TalkBack reading order verified per screen; the headline sentence is the first thing read.

---

## 5. The screens

### 5.1 Navigation model

Three bottom destinations (four until 14 ott 2026, when the Journal left, §5.5), a place switcher
in the app bar, and a horizontal pager between saved places. That is the fastest arrangement for this content and it is the one the audience already
knows from every other weather app.

```
┌──────────────────────────────────────┐
│  Milano  ⌄                       ⚙   │   app bar: place switcher + settings
│  ┌────────────────────────────────┐  │
│  │      the sky canvas            │  │   computed gradient + daylight ribbon
│  │  22°  Mostly clear             │  │
│  │  Umbrella around 17:00,        │  │   ← the headline sentence
│  │  clear after that.             │  │
│  └────────────────────────────────┘  │
│  ...                                 │
│                                      │
│      Today      Sky      Alerts      │   bottom navigation
└──────────────────────────────────────┘
```

Swiping left/right moves between saved places (dots on the app bar). Settings and place management
live in the app bar, not in a tab: they are visited once a month.

**On a wide window** (from 600dp: an open foldable, a tablet, a phone on its side; 15 ott 2026) the
three destinations move to a rail at the start, and Today stands in two panes under one sky that
runs across the page: today on the left (the next hours, the rest of the day), the days on the
right (the week), the details across both. Sky and Alerts stand in two panes on the
same devices (16 ott 2026): Sky with tonight and the next two days' moments on the left and the
calendar ahead on the right, Alerts with the answer and the issuer's warnings on the left and the
forecast's alerts, ready-made and the reader's own, on the right. DESIGN §8.12c has the numbers.

### 5.2 Today

The spine of the product, one vertical scroll, in this order:

1. **The canvas**: place, current temperature, condition with the feels-like beside it (14 Dec
   2026: it is the now's, and at the end of the day's figures it read as theirs), the day's high
   and low (from sunset, tonight's low and tomorrow's high in their place, 7 Dec 2026), the
   daylight ribbon, and the headline sentence (§3.3). Scrolled, the temperature goes under the
   pinned bar and the bar shows it, with the sky's icon (18 ott 2026).
2. **A freshness chip** when, and only when, it matters: "Updated 3 hours ago" in amber, tappable to
   retry. Pull to refresh; no FAB on this screen, because the app refreshes itself.
3. **Next hours**: a horizontal strip on a card of its own, the hour we are in («Now») and the
   24 after it, each with icon and temperature on one curve, seven hours to a 360dp phone; on a
   wet day a lane of bars under them, one an hour, as tall as the hour is likely on a 0–100%
   scale, with the chance printed from 20% (since 12 ott 2026) and one line naming the peak — so a
   wet stretch is a shape rather than twelve numbers (15 ott 2026; it was a separate chart).
4. **The rest of the day**: the merged timeline, and the second differentiator on this screen.
   Sun and sky events, weather turns ("rain starts around 17:00"), and the reader's own alerts
   that hold today, in one chronological list, one row a segment as the Sky draws its moments.
   **Every sight answers the product's first question, will the sky allow it** (15 ott 2026):
   the Sky tab's verdict, from the same engine on the same hours, with the number that decided
   it — until then only the Sky tab answered, and Today listed a golden hour with no word on
   whether it would happen. The moon's rising and setting stay on the Sky tab (13 ott 2026):
   they are the rows nobody plans an afternoon by. The sunset the evening's golden hour ends on
   is folded into it. This is `sky.crontab` plus the hourly forecast plus `alerts.rules`,
   collapsed into the artifact a person actually keeps in their head: what is going to happen
   today, in order. Its moments of the sky carry the Sky tab's names and open the Sky tab's
   page for the moment, with where to look (15 ott 2026); following a moment stays the Sky
   tab's to do. The rainbow's window opens a page of its own, with the compass and how high the
   arc will stand: your back to the sun is the half of a rainbow nobody knows. A rule's row is the answer its card on Alerts gives («true right now»), never a promise
   that the phone will ring.
5. **The week**: seven rows, a segment each, each with icon, rain probability, and one block of
   two tracks on one width: a min/max bar aligned across the whole week (so the week has a
   *shape*) over the daylight ribbon. Tapping a
   row (the section says once that the days open) expands it in place, inside its own segment, into
   that day's sentence, facts and hours. The sentence (31 Oct 2026) is the day's shape in words,
   what its ribbon draws: the sky by the part of the day and what falls, by the part of the day
   too up to the third day («Nuvoloso al mattino, pioggia in serata») and without a when on the
   last three rows («Coperto, pioggia»), never a number. Today's row says it too since 7 Dec 2026,
   on the hours still ahead («Sereno per il resto della giornata»): until then it was the one row
   with none. Both cuts are measured: the hour is not right often enough even tomorrow, the part
   of the day not from the fourth day. The ribbon keeps its hourly marks to the seventh: a shape
   suggests where a sentence asserts, and it sharpens as the day comes closer.
6. ~~**What changed**~~ — **removed on 23 nov 2026** (committente; §2, point 2): "Saturday
   improved", with "rain 70% → 30%" under it, two or three rows after the week. Measured, it
   reported mostly the model's run-to-run noise (a degree on a high five days out, inside the
   forecast's own error, taken back by the next run three times in ten). The page is cleaner
   without it; a section that says what changes a plan may take its place, with its own measure.
7. **Details**: air quality, pollen, UV, wind, humidity, pressure, visibility (in fog only, since
   27 Oct 2026), dew point — as a grid
   of small cards, segments of one group since 15 ott 2026, each with its number and its one-line meaning (§3.3). Cards for data the region
   does not have are not drawn (pollen outside Europe simply is not there).

**The next two hours** (17 ott 2026) sit between 2 and 3, before the hours, and only where a model
computes the quarter of an hour (northern Italy to Florence and Ancona, Switzerland, Austria,
Germany, Slovenia, Czechia, the United States) and only when something falls in them: a bar a
quarter on a fixed scale whose only axis is the words light, moderate and heavy, a caption that
says from when to when and the heaviest moment, and a page with every quarter and where the
forecast comes from. The headline sentence says it there to the hour, a start and an end both as
possibilities («Possibile pioggia debole entro un'ora», «La pioggia potrebbe smettere entro un'ora»;
in minutes until 13 Dec 2026, when the minutes were measured and did not hold; the start as a
certainty until 14 Dec 2026), taking the place of the hourly «wet now» and umbrella rungs, never
of a warning or a severe hour. Quarters and hours are the same model, so the two cannot disagree;
where the 15-minute series is the hourly one split in four, the section is not drawn (DESIGN §8.3c,
`PLANNING.md`, «La pioggia nelle prossime due ore»).

**The official warning** sits between 2 and 3, and only on the days there is one (decided 9 set
2026, §12.8): a full-width banner in the level's own color carrying, in this order, a drawn warning
mark, the level as a *word* ("Allerta arancione"), the hazard ("per temporali"), the day it covers
("oggi fino a mezzanotte", "domani") and who says so with the time they said it ("Protezione Civile,
bollettino delle 15:19"). It is the card of record and the tap target: a sheet behind it lays out
every hazard for today and tomorrow, the zone the place falls in, what the level means in the
issuer's own words, the bulletin's note when it has one, and a way to open the bulletin itself. The
freshness chip stays where it is because it qualifies the hero; the banner is about the world, so it
leads the content. An orange or red level also takes the headline sentence (the top rung of its
ladder); a yellow one does not — in an Italian autumn yellow is a frequent state, and a sentence
that says the same thing every third day stops being read. Green is not drawn here: the absence of a
warning is stated once, on the Alerts screen, where it is the answer somebody came for. The week's
rows carry no marker for it (measured out of room at 360dp, DESIGN §8.5) — the banner names the
day.

**The Aeronautica Militare's levels** sit right under it, in Italy, on the days the region has one
(decided 4 dic 2026, §12.8; DESIGN §8.13b): a second voice, never a second alert. Two lines like
the banner's — "Livello giallo per nebbia", then "Lombardia, fino alle 13:00 · Aeronautica
Militare, emesso alle 10:33", the issue time as the banner says its bulletin's, and "ore 10:33"
where a phone is too narrow, so the issuer and its time stay one line — drawn as the banner is, at every level, a yellow included (the committente, 5 dic
2026: the two cards one family). Until that day a yellow was a row on the cards' own ground, so that
a yellow for fog on many winter days would not be the page's alarm; what keeps the two voices apart
now is what they say, never the same words. The word is never "allerta", which is the Protezione Civile's and the one the issuer's own
document asks not to be read into its levels; the region is in the sentence because the level is
the region's and the hour's state on the same page is the place's, and the two need not agree. A
sheet behind it says first when the levels were issued ("Emesso oggi alle 10:33"), then every
phenomenon with its hours, in two sentences what such a level is and is not, then, small, the
issuer's own words as it wrote them, who says it, and MeteoAlarm's
caveat on delays (20.6: the terms under which the levels are passed on ask for all three). A region
with entries the app could not read says "not readable" rather than nothing.

### 5.3 Sky

The differentiator with the most engineering already behind it.

- **Tonight**: the page opens on **the night it is about** (Fase 16.1, 10 nov 2026), as Today opens
  on its day: the sky from edge to edge up to the top of the screen, the place and the night's date
  on it, and where Today has the temperature **the verdict as the hero's figure** — *Great* /
  *So-so* / *No chance* / *Not sure yet* — for the dark window, with the numbers that decided it,
  and since Fase 28 the answer to *yes, but when*: the clearest run of hours inside the window, when
  that is not the whole of it. A verdict is one word over eight hours and the app has those hours.
  The dark window is the astronomical night **minus the hours the moon is up** (Fase 27): the
  intersection the guide page always described, so the page says "dark from 01:11 to 04:42" on a
  night the moon owns the first half, names what took the rest ("the moon is up until 01:11, 75%
  lit"), and states the sky it cannot offer at all when the moon is up from dusk to dawn. **The sky
  is the real one** (22 ott 2026, review of the Sky screen: it was the last gradient in a product
  whose hero and widget draw the scene), drawn by the window's own rules (`WindowScene`, shared with
  the window widget and the sky reminder's picture): the stars that are there, the moon where the
  stars' camera puts it, the four planets the eye can see (Mars and Saturn since 16.3), the Milky
  Way, the hour's cloud, the names of the brightest things where they stand, and at its foot where
  it looks and the hour it is drawn for («Looking SE at 21:00»). Of now while the night is in
  progress, of the night's middle otherwise, the hour its moon is read at, so the disc and the
  number agree. By day it is the night that is coming, and it is the night's in both themes. From 23
  set to 10 nov 2026 this was a card in the page, its sky 224 dp tall under a title, and the review
  that opened Fase 16 found the sky the smallest thing on a screen about the sky. **The night is a
  ribbon**, in the form of Today's: dusk to dawn, paler where the moon is up and where cloud is
  forecast, a disc on the hour the sky is drawn for. A finger on it moves the hour and not the
  camera, the window's direction being chosen once a night (the moon when it is up, else a peak
  night's radiant, else south), so the sky moves across a still view; a horizontal drag on the sky
  turns it, clouds, veil and rain with the stars (25 ott 2026: until then the clouds stood still
  while the sky slid behind them), and the turn holds while the page is open. **From the device**
  (committente, 22 ott 2026, after the first build): the hour held on the ribbon stays when the
  finger lifts, as an input chip whose × brings the whole night back, because «set the hour, then
  look around» was impossible with the 14 ott rule that let go on the lift; «Behind the clouds» is a
  filter chip at the sky's foot, the reader's own switch, the words keeping the forecast (kept
  across launches until 12 nov 2026; since then a look at the night it was asked on, which nothing
  saves, so the page always opens on the forecast's sky); and the picture's cover slides between the
  forecast's hours and is eased by a spring, so a finger moving through the night sees the clouds
  grow and not appear, while the numbers in the lines stay the hour's. Scrolled, the place stays
  pinned at the top with the verdict beside it, as Today's row keeps the temperature.
- **Explore the sky** (Fase 16.6 to 16.10, 11 and 12 nov 2026): «Explore», on the hero, opens the
  night on the whole screen, over the tabs: from the horizon to straight overhead, dragged in every
  direction, brought closer by a pinch or by two buttons, with the directions written along the
  horizon. **This reverses the decision of 22 ott 2026** («no full screen and no more names than the
  widget writes: a sky map is another app's expectation, and more names on a card this size are
  noise»). That was true of a card 224 dp tall; the review of 10 nov 2026 found its other half, that
  a reader could turn only sideways, between 10° and 65° of height, for tonight alone, with two
  names at most, and that touching a thing did nothing. It is still not §3.2's astronomy app: it is
  the naked-eye sky, and it answers the two questions a passer-by has, *what is that* and *what is
  worth looking at tonight*.
  - **When**: a panel at the foot with the hour and that hour's cloud, the night's ribbon to drag,
    and the night itself: the one before, the one after, any from a calendar. The hour's cloud dims
    the stars as one even veil, because the forecast says how much of the sky is covered and not
    which part; «Behind the clouds» is this page's own switch; past the end of the forecast the sky
    is drawn without clouds and says so.
  - **What is that**: a tap on the moon, a planet, one of the thirty-one named stars, a
    constellation's name or a shower's radiant brings the sky closer round it and opens a sheet:
    what it is and where it stands **in words** («Planet · in the south-west, halfway up»), the
    hour's sky as a verdict, when it rises, stands highest and sets, until when it is worth looking
    and what the eye makes of it. A bell only where the catalog has a moment about the thing, a page
    only where the guide has one: a star has neither, and the sheet does not feign them.
  - **Worth seeing**: the list of what a night holds (the moon, the planets that are up, eleven
    figures of stars anybody can find, the Milky Way when the sky is dark enough, a shower's radiant
    on its peak night), each with the hour it stands highest, where it stands then and the hours it
    is worth looking in. A row takes the sky to that hour and turns it to the thing.
  - **Constellations**: the eighty-eight, their lines and their names (the lines are d3-celestial's,
    BSD 3-Clause, credited in Settings and in the README), on until the reader turns them off.
  - **Point the phone**: on a phone with a compass the sky follows the phone, held up and turned; a
    finger that drags the sky takes it back. A mode and not a preference: the sensors are lit by a
    touch, never by a memory, and only while the page is in front.
  - **Out, because noise** (decided with the phase, 10 nov 2026): a camera in augmented reality,
    deep-sky catalogues, satellites (another source, another provider that moves), drawn
    mythological figures, scores and badges, and Mercury, which is visible a few days a year, low in
    the twilight: a row that nearly always says «not visible» is noise. **No jargon** holds here as
    everywhere: no right ascension, declination, magnitude or degrees on screen. Light pollution is
    not modelled, because no data says how much there is, and the guide says so once. Nothing new is
    asked of the provider: it is astronomy computed on the phone and the forecast the app already
    has.
- **The moments ahead**: a list of the reader's subscribed events (sunrise, golden hour, sunset,
  dark window, moon by default — four to five, never the full catalog), each **a row of Today's
  agenda** (Fase 16.2, 10 nov 2026): the hour at the row's start, a moment's end under its start,
  the name with the verdict and its evidence under it, a bell for a reminder at the row's end. Until then the next moment had a card of its own and the others a row with the hour at its
  end: two drawings here of what Today drew a third way. The list is an agenda, not a log: a moment
  that is over is replaced by its next occurrence under the day it falls on ("Tomorrow"), a window
  in progress says "Now" and how much of it is left, the first one says how soon it comes, and the
  moon's day-moment stays today's because it is a statement about today rather than an appointment.
  The window widget resolves its moments by the same rule, so the home screen and the app can never
  print two different sunrises.
- **Next events**: the calendar ahead, in two tiers (Fase 27). **Every subscribed line is there**,
  however far out — an eclipse years away is a row with its year and its contact times, and a line
  the sky skips keeps its row and says why. Under them, the nearest annual events for everybody:
  meteor peaks with their dates, full moon, solstice, equinox. The verdict travels with each where
  the forecast reaches that far, and an honest "too far out to say" where it does not. One instant
  is one row: two showers that peak on the same night share it and both are named. **A verdict
  refused for the data** (too old, or none yet) is no chip on any row of this screen (22 ott
  2026, the rule the widgets and the notifications follow since 21 ott): the row keeps the
  moment and its time, which the phone computes on its own, and the section says the reason
  once, with the data's real age («Updated 9 hours ago: the verdicts wait for a fresh
  forecast»), where «? Not sure yet» on every row blamed the hour for the age. And since 28 Oct
  2026 the page does not wait for somebody else to fetch: it asks for a fresh forecast itself, on
  Today's road and with its rules (the cache first, a silent request once the report is older
  than the provider's quarter of an hour, never under battery saver), the same keeper Alerts
  took on with 15.1. Until then a reader who opened the Sky without passing by Today found the
  job's last report, up to two hours old, and a night of «?» that one request would have answered.
  **A meteor shower's night is the whole night of its peak** (10 nov 2026), dusk to dawn, dated
  the evening it begins on; it was a window from the peak to dawn, sixteen minutes for the
  Geminids of 2026. And an event that has a night of its own (a shower, an eclipse of the moon,
  a full moon, two bodies close together) carries **«See that night's sky»** (16.9), which
  opens the explorer on that night, turned to it.
- **Add a moment**: the 62-job catalog, grouped (Sun · Night · Moon · Planets · Eclipses ·
  Seasons · Meteor showers), searchable by the words the rows print, each with a one-line
  explanation of what it is. This is where a person learns what a blue hour is, by adding one.
  (It read "32-job" and five groups until Fase 27: that was the count at Fase 5, and Fase 19
  added the dark-sky pair, the named quarters, the two eclipses, the annual facts and three
  showers without this line following. Fase 28 added the nine below and the search field;
  Fase 16.8 added Mars' and Saturn's nights, the sixty-first and the sixty-second.) It opens
  from «Add», beside the title of the moments (16.2): the floating button it had stood over
  the hour and the direction of the moment the reader was waiting for.
- **The nine sights of Fase 28**, which are what the section was always for — an event somebody
  can be sent outside to look at, in a sentence with a direction in it:
  - **The full moon at dusk**, the evening it comes up inside the twilight as a huge orange disc.
    An almanac answers the full moon with "03:14"; this is the evening.
  - **Earthshine**, evening and morning: the thin crescent with the rest of the disc lit by the
    earth. Most people have never been told it is a thing they can see.
  - **Venus and Jupiter** — morning star, evening star, and Jupiter's night — which are the two
    points of light a passer-by picks out without being taught, and the answer to "what is that
    bright star". They reopen a Fase 19 decision that planets were a project of their own; that
    is true of the category and not of these two (§7, `PlanetMath`). **Mars and Saturn joined
    them with Fase 16**: in the drawn sky from 16.3, as «Mars tonight» and «Saturn tonight» from
    16.8, the hours of the night each stands high enough to look at, on the rule the «Worth
    seeing» list uses, which is Jupiter's too since then; Mars says so in the months it is too
    faint to tell from the stars. Mercury stays out.
  - **Three conjunctions**: the moon beside each planet, and the two planets beside each other —
    listed only when the pair can actually be seen from here, because about half of them happen
    behind the sun.
- **The camera mark**: nine of the sixty-two carry it, and it is deliberately scarce — on a third of
  the catalog it would say nothing. It is also never an opinion: the rows that carry it print
  **which way to turn** ("towards west-north-west"), because a flag saying an event is worth
  photographing with no direction to point in is a taste, and this app does not render those.
  The solar eclipse is the one exclusion decided on safety rather than on the sight.
- **The guide to the events**: a page for every entry in that catalog — what it is, when it happens,
  what the clouds have to do with it, and what to read next. It has three doors, and none is
  redundant: the info button beside a catalog entry, which opens the page *inside* the sheet so the
  list survives and the button that adds it travels with the answer; **a tap on any row of the
  agenda** (23 set 2026), which opens the same page in a sheet over the list, carrying «remove
  from my moments» — or «add» on a row of the calendar for everybody — because most of what the
  agenda shows the reader never picked, and "what is that" arrives on the row; and the index,
  from the Sky screen and from the guide in Settings, for a reader who came to understand rather
  than to subscribe. The prose is ported from the earlier app's manual pages; the dotted names it was written
  around are not.
- **Reminders**: 15/30/60 minutes before, per moment, plus a default; inexact alarms, exactly as in
  the earlier app. A reminder for an event the sky will ruin is off by default.

Everything on this screen speaks words: `golden_hour.pm` is "Golden hour, evening", and the dot
notation never appears.

### 5.4 Alerts

Three groups, one screen (the first arrived with §12.8, 9 set 2026; the screen opened with two).

- **Official** (first, because it is the one nobody wrote): the warning in force for the place's
  zone, opening the same sheet as Today's banner — and, since the Alerts review of 14 ott 2026,
  as the answer of the card that heads the page, in the level's colour, with the window the phone
  may ring in next and the day of windows under it — and the three states the banner
  never has to draw, because here the absence *is* the answer: "No warning for *Nodo idraulico di
  Milano* · bulletin of 15:19", "Yesterday's bulletin; the next one usually lands by 16:00", and
  "Official warnings are available for places in Italy" until MeteoAlarm lands (Fase 12). Under
  that answer, in Italy, a second one in a block of its own (20.2, 4 dic 2026): the Aeronautica
  Militare's levels for the region, said here even when there are none ("Lombardia · Aeronautica
  Militare", "No intense weather reported", "Read at 09:20"), and "Levels not up to date" when
  the last look is more than six hours old, because an old absence is not an absence. The
  levels have their own switch under the warnings' (20.3, 4 dic 2026), on and from yellow as
  that one is: a notification for the region of the active place, once per phenomenon and
  day, a yellow without a sound; and an orange or a red of theirs is a step of Today's
  sentence, after the place's own severe hour ("Lombardia: orange level for wind, today"). The
  window the phone may ring in is the place's, not the switch's (15.2, 28 Oct 2026): a place
  outside every zone has no «15–17» on the card nor over the switch, and once today's bulletin
  is in hand its window is spent and the card names the next that can still ring. With no place
  at all the screen is the empty state Today and the Sky draw, with its own sentence, and
  nothing else. With it,
  the switch for its notifications and a plain description of what they send and when — "when the
  Protezione Civile issues a warning for this zone, as soon as the bulletin is out, usually between
  15:00 and 17:00; never more than one per bulletin" — and the level it starts from (yellow or
  orange). The switch lives here and not in Settings for the reason Fase 6 gave: next to what it
  governs.
- **Ready-made**: severe weather (and, since step 14.6 on 27 Oct 2026, intense heat on the same
  switch: a perceived 35 °C for two of the next twelve hours, once a hot day, with its own
  channel), rain or snow in the next hours, the morning summary and the evening one
  — switches with a plain description of what each will actually send and when. The two summaries
  are twins and say so: the same voice, different day — since 21 ott 2026 the voice is the day's
  sentence, the one Today's hero and the widgets say, with the numbers after it (DESIGN §8.17).
  The morning's subject is today, between 6 and 12; the evening's is **tomorrow**, between 18 and
  23, because by 20:00 today is no longer a decision and tomorrow is. The night in between is not a fifth switch: it rides in the evening
  one's expanded notification, where the low, its hour and what it asks of the reader sit above
  tomorrow's umbrella window and tomorrow's sunrise. **Both are on by default** (21 set 2026,
  committente), where they shipped silent. The old argument — a digest nobody asked for is the one
  notification a weather app gets uninstalled over — is the right argument about a digest and the
  wrong one about these two: a sentence before any number, said at the hour the day is still a
  decision, is what this app is for, and an install that never opened Avvisi was getting the
  warnings and none of the reading. The pair is capped at one notification each, at fixed hours,
  and off in two taps. A channel the phone has silenced is said on the page (15.3, 28 Oct
  2026): the card that says notifications are off has a second voice, «Il telefono ha
  silenziato «I tuoi avvisi»: non può arrivare», naming the channel by the system's own name,
  with the button that opens that channel's settings page; several muted, one card that lists
  them. The row whose channels are all muted fades like a row that is off. A channel that was
  never created — nothing has fired on it yet — is not muted, and the card is not drawn
  (DESIGN §8.14).
- **Yours**: the rules engine, approached from the answer rather than the syntax.
  - **Templates first**: "Tell me when I can ride", "Ice tomorrow morning" (since 1 Dec 2026,
    Fase 19.3, the ground frost of the next twelve hours, `next_12h.frost`: the morning's frost,
    which a clear, calm night brings under an air over zero; until then the air at 0 °C), "Snow tomorrow"
    (15.9, 29 Oct 2026: tomorrow's snow at least 5 cm), "A window to run", "A run in the cold",
    "High UV", "Serious heat". Picking one creates a real rule with sensible
    thresholds, already on. ("A clear night" was sketched here and shipped as "Twelve dry hours",
    the one clearness the registry could verify; it left on 28 Oct 2026, Fase 15.6, and comes
    back the day the registry has a cloud variable and an hour.) **The first card is "New alert"** (26 set 2026): a rule from
    scratch, for what no idea covers, started from one neutral condition and opened straight in
    the builder. Since the Alerts review (14 ott 2026) **"New alert" is the screen's one action**,
    a FAB that opens the ideas in a sheet with **"From scratch"** at its head, and the only way in
    (14 ott 2026): an empty "Yours" is one line that says what the section is for, not a row of
    ideas that vanished at the first alert. Since the review of 12 nov 2026 the action is
    **"Add", in the title of "Yours"**, where the Sky has the same button for its moments: the
    FAB stood over the switches. The sheet is named "New alert"; it is still the only way in.
  - **The builder** is a sentence with three tappable chips: *Notify me when* **[rain, next 6 h]**
    *is* **[above]** **[70%]**, plus up to two more conditions (three in all since 26 set 2026:
    a range is two) and the message. Pickers, never a text field for a value that has a range:
    the property the earlier app bought with token-by-token editing — a syntax error cannot be
    written — is kept, and it costs nothing in a chip UI. **A name is one rule's** (15.4,
    28 Oct 2026): the name field says so while a name another rule has is typed, and on closing
    the rule keeps the name it had; an idea added twice is numbered («Bici 2»). The name is the
    card's title and the notification's. **The value's slider moves in the reader's units**
    (15.5, 28 Oct 2026): a degree Fahrenheit, a mile an hour, a force, a tenth of an inch of
    mercury; the rule is saved in °C, km/h and hPa whatever the setting, so changing a unit
    changes no alert. **«What to watch» is a sheet in four groups** (15.7, 28 Oct 2026): now,
    the next six hours, the next twelve, today, the chosen one marked, where a dialog listed
    thirty-one radio buttons in the registry's order. **And a fifth, tomorrow** (15.9, 29 Oct
    2026): today's seven facts read off tomorrow's row, so «snow tomorrow at least 5 cm» can be
    written at all, where «Ice tomorrow morning» was a stand-in on the next twelve hours. A rule
    on tomorrow speaks once for the date it is about, from noon the day before: the morning is
    today's, the afternoon plans tomorrow, the evening summary closes it. Before noon its card
    says «True right now, it may ring from 12:00». **And how much in the next hours** (15.10,
    29 Oct 2026): the millimetres of rain and the centimetres of snow of the next six and twelve
    hours, summed, where only the chance was there: how much is the difference between the
    umbrella and the boots. The rain is the total less the snow's water, as the hour's state
    reads it; a window with an hour unaccounted for is not a sum. «The next six hours» are the
    hour you are in and the five after it, for every alert that names them: the first six cells
    of the strip on Today, so the rain falling now counts. The cards take the Sky's row measures
    and say when they last fired the way the bulletin's hour is said: «today at», «yesterday
    at», the day beyond that. **The message's values are words on a chip** (15.8, 28 Oct
    2026): the saved message keeps the placeholder the engine reads, the field paints it as
    the phrase the reader picked («the temperature now»), a backspace takes the chip whole, and
    a value the app does not know stays as typed. No dotted id reaches a screen any more.
  - **Its hours** (26 set 2026): *any time*, *in daylight* (sunrise to sunset at the place,
    computed on the phone, so it follows the season) or *one or two bands* of the reader's own.
    Outside them the rule is silent; inside, it speaks at most once per band (once per day of
    light). The ride and run ideas are born *in daylight*: the Bike rule fired at 21:47, true
    about the weather and useless about the hour.
  - **Its place** (15.11 and 15.12, 29 Oct 2026): *the active place*, which it follows wherever
    the reader goes (every rule before), or *one of the saved places*, for which it holds
    whatever place is open: snow at the mountain house watched from the city. Never the
    position, which is the active place by definition. A bound rule is read on its own place's
    forecast and clock, by the job (one more fetch per period while it is on, 7.9 calls) and on
    its card, which says where («A Bormio») and that forecast's age when it is old; its «last
    fired» is that place's, and Today lists among the day's rows only the rules read on the
    place on the page. A place removed does not move its rules to another in silence: they go
    off, the card says «Bormio non c'è più: scegli dove vale», and the switch asks where before
    it turns anything on.
  - **Preview** runs the rule against the current data and says what it would have done, with no
    notification posted. Since the Alerts review (14 ott 2026) it is not a button: it stands at
    the head of the builder and changes with every chip, and (15.1, 28 Oct 2026) with the clock
    and with every report that lands.
  - Each rule card shows its sentence, its state, whether it holds **right now** (and if not,
    which condition misses and by how much), and when it last fired. «Right now» is read on the
    same report Today reads, prepared for this minute (15.1, 28 Oct 2026): the forecast for now
    in place of a reading over an hour old, today's row for «today»; the page refreshes silently
    past the provider's quarter of an hour as Today does, and when what it has is past the stale
    bar the group's title says its age, so a card never answers about this morning as if it were
    now. «Last fired» is the rule's own (15.4, 28 Oct 2026): the history names a rule by its id
    and its name, and is read by the id, so a rename keeps its past and two rules never share
    one; the rows written before carry the name alone and are read by it until they age out.
    **A rule switched back on is re-armed** (15.4): off, it is never evaluated, so its latch
    never discharged, and «Temperatura adesso ≥ 20», true and fired, switched off and on again,
    stayed silent until the next false.
  - **Deleting** a rule asks nothing: the sheet closes with "Undo", which puts it back as it was
    (14 ott 2026, as the Sky undoes a moment).

### 5.5 Journal (removed 14 ott 2026)

The Journal read the history table back as prose: a line per forecast revision, alert fired, sky
moment observed and failed update, a heat strip of how the week's forecast had drifted, and a check of
how the forecast did on the days already over. It was removed on the committente's call, with every
table and column only it read (`PLANNING.md`, «Via il Diario»).

The honest reason: it was the earlier app's `git log` read as prose, an answer to a question the general
audience of this product does not ask — a weather app is opened for what is coming, for seconds — and
its one piece that does answer one, "Saturday improved: rain 70% → 30%", already lived on Today
(§5.2.6), where it stayed until 23 nov 2026, when it was removed too. The forecast check was the weakest of it: three days of evidence at most,
and the model's own analysis standing in for a measurement. Offline honesty, which it also carried,
lives in the freshness chip and in the cards' stated ages.

### 5.6 Places

A bottom sheet from the app bar: saved places (with current temperature next to each, reorderable),
the GPS entry pinned at the top with its own treatment, search-as-you-type with recent searches, and
swipe-to-remove with undo. The active place is a tap; the pager is a swipe. Adding a place is the
one place a FAB earns its keep.

**The GPS entry's tap is the swipe's** (30 Oct 2026). It selects the position and closes the sheet at
once, on the place the last fix found and its weather; the position is re-taken behind it, silently,
only when the last fix is older than five minutes, and the page moves only if the reader has, with the
new place's weather in hand: what swiping onto the position page on Today does, by the same code. It
used to ask for a new fix every time and hold the sheet open for up to fifteen seconds over a page that
had already switched behind it. Two cases keep the sheet: the permission or the phone's location off
(read without a fix, and said under the row), and no place found yet (the tap then looks out loud, as
turning the position on does). Asking for the position now is the pull on its page.

### 5.7 Settings and the guide

Standard M3 preferences, grouped: units, appearance (theme, palette, typeface, dynamic color,
canvas motion), update
frequency, notifications, widgets, language, about. Reset is a destructive-styled item with a
confirmation dialog rather than a two-tap `$` command.

`HELP.md` becomes **the guide**: a tour of the three screens — what each one answers, what it can do,
and the things a screen cannot say out loud (that the sky is computed rather than photographed, that
a reminder is loose on purpose) — closing on where the numbers come from. It teaches by showing the
app's OWN components as examples, each captioned as one: the verdict chips, a details tile, the
freshness chip, two rows of the week. Reachable from
settings and from a one-time card on the home screen.

Two rules hold it in shape. It **never teaches a control**, because a control that needs explaining is
a bug in this edition: it says what a screen is for, never which button to press. And it **never
justifies an absence** — the chapter on why there is no radar map was cut on the committente's call
(4th device pass): a guide is where a product says what it does, and the useful half of that chapter,
where the answer to "is it about to rain?" actually lives, belongs in the tour of Today.

**Since 25 dic 2026 it opens on its chapters** (committente): the map of the three screens, then seven
titles, each closed and a tap from what it says; several may be open. And it is half as long: 5 400 words became 2 600, and no paragraph is
over 120 (the Sky's «Stanotte» was 522). What left is what the screens say by themselves, and every
how-to the first rule had let in. What stays is what no screen can say: what a verdict is about, what
a model cannot know, where a number comes from, what each voice on the dangers is and is not.

### 5.8 First run

**Three pages since 12 nov 2026: what Chiaro is, the place, the notifications.** The run used to
open on the question, the name and its sentence over «Usa la mia posizione», with nothing between
the icon and a permission to say what the app does. The welcome says it, and asks nothing: the
name and its sentence on the app's own sky, and three promises in words, each true of the app as it
is: a sentence before the numbers (Today), the moments of the sky with a verdict on whether you will
see them (Sky), free with no account (no ads, no tracking). The alerts are not a promise of the welcome because
they have a page of their own, two pages on. «Iniziamo» moves on. It is not stored: a run
reopened after the process died starts from it again, and costs a tap.

Then the place, one page and two answers: use my location, or search for a place. Skipping
(«Più tardi») is allowed and lands on a real "no place yet" state, exactly as the earlier app's
`ActiveSource.None`. No carousel, no account, no permission asked before the sentence explaining
why it is asked.

**And then one more screen, for notifications** (21 set 2026). The rule this section used to state —
"requested the first time the reader turns on something that needs them, never at startup" — was
honest about the *when* and wrong about the *whether*, because four ready-made alerts ship switched
ON (§5.4). A fresh install therefore never turns anything on, so the permission was never asked, and
the switches promised four notifications that could not arrive. The only road to the dialog was to
turn an alert off and on again, which is not a road anybody finds.

So the question is put, once, on a step of its own after the place has been answered — a notification
is a promise about a place, and on the screen before it there is no place yet. It is a screen of
words with an explicit «Consenti», never the system dialog on arrival: Android shows that dialog at
most twice per install and after that it does nothing at all, so it is spent on a tap that asked for
it. «Più tardi» is a real answer and costs nothing. Skipping the place skips this too, and an
upgrade is never stopped by it. It names what a fresh install has switched on (12 nov 2026): the
morning and evening summaries, severe weather, rain or snow on the way and, in Italy, the official
warnings; until then it said "your own alerts" too, to a reader who had written none.

The standing repair is on the screen that makes the promise: Avvisi (and Sky, for its reminders)
draws a card for as long as something is switched on that the phone will not deliver, with the one
button that fixes it — the runtime dialog where the system will still show one, the app's own page in
the system settings where it will not (DESIGN §8.14). Unlike the dialog it can be offered again every
time, and it disappears by itself the moment the permission is granted. Both screens say a channel
the phone has silenced the same way (Avvisi since 15.3, the Sky's reminders since 15.13, 29 Oct
2026): the card's second voice names the channel and opens its page.

**The frame** (18 ott 2026, the family's onboarding review; the welcome and the motion, 12 nov
2026). **Since 25 dic 2026 the frame opens on the sky** (committente, who had asked for no picture on 12 nov):
Today's canvas with the page's heading on it, the day for the welcome, the golden hour for the place,
the evening for the alerts, each gliding into the next. It is an example's sky, as Settings' preview
is, because there is no place yet to have one of; and the first thing the app shows is what it is.
The words stand on the paper under it, at the start of the line, and are fewer. Until then every
page was words centered in the room above the buttons on an empty ground. The
buttons are at the bottom, where a thumb reaches them (they sat under the words, so they moved with
the length of the text, and were 40 dp tall; they are 52): the wide one that moves on, the line
under it in `bodySmall` saying what it does with what it asks for, a real alternative outlined,
and «Più tardi» in text alone. The type is the family's: the name `displayMedium` over its
sentence in `titleMedium`, a promise `titleMedium` over `bodyMedium`, a step's title
`headlineLarge` over `bodyLarge`; every line of it balanced (`LineBreak.Heading`), so a short
text never ends on a word alone. No progress bar: the run is three pages,
and a screen reader hears «Passaggio 1 di 3» on the heading. The heading is the name alone, not
the launcher's label (a debug build read «Chiaro (dev)»). A location refused for good turns «Usa
la mia posizione» into «Apri le impostazioni», where the request would otherwise come back
refused with no dialog and the button do nothing; and a refusal is said under the page's words
in their quiet ink, with the way on (search for a city, or allow it later from the places), not
the error's, which stays for a switched-off location or a fix that never came. Only the words
move: a page slides a sixth of the width and fades in 300 ms, as the app's pages do, the other
way when it goes back, and fades alone under reduced motion; the buttons change in place. The
way back is the system's, from the place to the welcome; the notifications have none, because
the place they follow is answered and stored, and its road back is the places sheet.

### 5.9 Widgets

Glance, **three cards in the picker** since 13 ott 2026 (the widget review): «At a glance», «In
words» and, since 20 ott 2026, «The window», which took the day's arc's place. There were five,
and two of them were another one at another size: «The hours ahead» was «At a glance» with the
next hours under it, and «Sky moments» was a list the arc's own card had the room and the
grammar for. Each now lives inside the card it was a size or a setting of, as described below;
the two retired providers stay declared and hidden from the picker (`hide_from_picker`), so a
card already on a home screen keeps working and is offered to no one new. **The day's arc is
gone** (20 ott 2026, committente: «not very interesting, and not premium»): a chart of the sun's
path, a row of temperatures, four moments and the week, three lists and a diagram to learn, on
a home screen whose point is the sky itself. Its code went with it, unlike the two of 13
October, because nothing of it lives anywhere else and three thousand lines for a card the
picker no longer offers is weight the series refuses; an arc already on a home screen goes. Every card wears the launcher's own corner
(`system_app_widget_background_radius`), as the family's other cards do. Matching the app's
dynamic color:


- **Now**: icon, temperature, place — and, where the card has room, the day's sentence: the same
  headline Today opens with, in a shorter register, or the sky's present state when there is
  nothing to warn about. Since 15 nov 2026 its one-row forms are «In words»' own, type sizes
  included, with the weather icon in front of the number at the number's height: the place on
  top, the icon and the temperature under it, the sentence and the day's high and low (↑ ↓)
  against the far edge — so the place keeps its whole column. The card has three forms and the
  grant picks one — a one-row card at two or three cells is the place over the icon and the
  number, at four it adds the sentence against its far edge, and a two-row card stacks glyph,
  number, sentence and place — so resizing changes what
  fits, never what is true. (This replaced a per-widget switch on 8 set 2026: the state used to be
  a setting precisely so a card would not rewrite itself under a reader's fingers, and a season of
  living beside the launcher's own weather widget, which reflows, showed that reflowing is what the
  reader expects a widget to do.)
- **At a glance carries the hours** (13 ott 2026): from three cells by two rows the card is what
  «The hours ahead» was, and below that size what it always was. The hours card itself, kept
  declared and hidden for the home screens that had it, went on 22 ott 2026 as the Sky moments
  card did: its content is this card's tall form, and nothing else of it was reachable. The two cards had one hero row
  since 8 set; on a home screen they were one card at two sizes, and the tall form «At a glance»
  drew at three cells by two was a glyph in one corner, three lines in the other and nothing in
  the middle. The hours' switches (the day's range, the next days) are on its settings now,
  each saying the size it shows at. **Its tall forms hold data, not air** (same day, the rest
  of the review): narrow and three rows up it keeps the two-by-two's hero at its own height and
  lists the next hours under it, one per line; at four by four the hours take two rows, the
  next fourteen instead of seven, in the third of the card that was air.
- **Today** (the hours' card, retired from the picker on 13 ott 2026 and drawn by «At a glance»
  from three cells by two): now plus the next hours strip. Since 8 set 2026 the head of the card IS the Now
  widget's wide row — since 15 nov 2026 the place over the icon and the temperature, the day's
  sentence against the far edge and the day's high and low under it when asked for, at the
  four-by-one's own size — and the strip hangs under it.
- **In words** (19 set 2026, committente: «un widget 4x1, ridimensionabile, con informazioni solo
  testuali»): the Now widget's facts with nothing drawn on the card — no weather glyph, no position
  pin, no chip, no mark. It is not the Now widget with the icon deleted: a card that loses its
  drawing loses the thing that made it readable across a room, so the hierarchy is rebuilt out of
  type, in four ranks that differ by size and weight and ink at once. The temperature is the
  drawing now — Bold, and sized to the grant the way the other cards size their glyph — with the
  place set two ranks under it as the card's eyebrow, the day's sentence at its shoulder, and the
  official warning and the day's high and low as facts under that. Three cells already carry the
  sentence here, one better than the Now card manages, because there is no glyph to pay for first;
  and the leading column is sized to the NAME rather than to a share of the row, so a place as long
  as «Cavenago di Brianza» is printed whole. Two rows pin the place to the top of the card and
  everything else to the bottom, with the air between them — one column under four cells, and from
  four up a panel: the number on the leading side at a size the one-row card cannot afford (it
  stands beside the words there rather than under them), the sentence and the day's range
  right-aligned against the far edge. There are no hourly temperatures on any form: they were
  there for a day, and on a device they read as a second widget stapled under the first — the card
  that exists for the hours is the Today widget. The warning's chip
  becomes the level's word alone, because a chip is the device that carries its own measured ground
  and this card has no ground to draw. The weather glyph is an option the reader turns on per
  widget (20 set 2026), and it is drawn into air rather than into a slot: all four plans are
  computed without it, so it costs no line of anything, and where the card leaves no room it
  simply is not drawn — beside the number where its line has room to spare, over the words
  in the panel's own empty band, and nowhere at three cells on one row or two cells on two.
  Two marks stay, both asked for from the device on 19 set
  2026: the position pin in front of a place the phone is standing in — the first pass spelled it
  out in words and the words ate the place name — and the up and down marks before the day's high
  and low. A mark at the size of its own line, in that line's ink, is punctuation; the card still
  carries no picture. Everything else is the household's: the same model, the same sentence, the
  same warning table, the same refusal to invent.
- Now, Today and In words let the reader turn the sentence off per widget, and Now can lay its
  one-row card the other way round — glyph in the trailing corner, the sentence at the number's shoulder,
  the tall card's composition pressed into one row — so a home screen can carry the two looks.
- **The window** (20 ott 2026): the sky of this hour over the reader's place, drawn by the hero's
  own scene into the card — the gradient, the clouds, the sun, the moon as it looks, the stars
  that are there, the four planets the eye sees among them — with the place and one sentence at its foot:
  tonight's verdict with the numbers that decided it, or, under a moon that leaves no dark
  window, the fact of the moon; by day the next moment of light with its verdict. The brightest
  things in it are named where they stand (the moon with its phase, the planets, two stars
  at most; nothing under a cover of 60% or more, nothing over the words; one moon number per
  card: when the disc carries its phase of now, the sentence leaves out the night's middle's), and the caption says
  where the window looks: at the moon when it is up at night; else, on a shower's peak night, at
  its radiant, ringed and named («Perseids, from here»: the point the meteors trace back to,
  from the catalogue's own table, 20 ott 2026: the eight strong showers on every peak night, the
  five weak ones only for a reader who follows them, because a fresh install follows no shower
  and must still see the Perseids, and «Taurids, from here» for five an hour is a promise the
  sky will not keep); else at the equator. On a
  card there is no hero text to keep a band for, so the moon stands where the stars' camera puts
  it and its distance from a star is the sky's, the one place in the product where it is. Four
  forms by the grant (`WindowLayout.kt`): a strip on one row, the narrow window on two cells, the
  window at three or four by two, and the tall card at three rows and up, which carries the
  moments the reader follows under the picture with their verdicts, the Sky card's own rows. The
  shader draws it off screen; where there is no GPU to draw with, a plain fallback draws the
  gradient, the stars as dots and the moon as a disc, and says nothing it cannot draw. It
  repaints with the household, once a sync and on the hour, and the stars move 15° an hour: so at
  full night (the sun under −12°) the picture is drawn for the middle of the hour it stands for,
  thirty minutes on, seven degrees ahead when fresh and seven behind at the end instead of fifteen
  behind (committente, 20 ott 2026); by day and in twilight it is drawn for now, because there the
  sky changes in minutes. No quarter-hour repaint: a wake-up of its own for a card glanced at, and
  one Doze would defer anyway; the reader who sets the sync to a quarter hour has it. **The caption
  says the hour the sky is drawn for** beside where the window looks («Looking SE at 21:30»;
  committente, 22 ott 2026, from the device: the compass invites a check against the sky, and a
  card a hand's width behind it was read as the moon drawn in the wrong place): the instant as
  computed, in the place's zone, never rounded, and only at night with the compass, because by
  day the sun stands on the hero's band, a convention that asks no check. **By day the band is the
  picture above the caption's strip**, and under the hour's words when they are on, as the hero's
  band is the strip above its text (§8.1c): with the band set to the whole picture, a sun under 25°,
  which is most of a late October day in Milan and all of a December one, stood in the caption.
  At night the band stays the whole picture, because the moon is placed through it where the
  stars' camera puts it, and a low moon stays low, behind the words or on the edge: the price of
  a picture that can be checked. **The band under the words is the sky's own colour**
  (committente, 22 ott 2026): the same band and darkness as before, a deeper blue under a clear
  sky instead of a grey that read as detached from the picture; its contrast by day stays
  2–3:1, a declared exception (DESIGN §3.6) chosen after two veils that met 4.5:1 darkened half
  the card. **A place
  that keeps another time carries a live clock** beside its name (committente, 20 ott 2026: a
  night sky at three in the afternoon asks what time it is there): the platform's own clock view
  inside the card, kept by the launcher minute by minute in the place's zone, because a time
  painted into the picture would be a minute stale and then an hour; by offset and not by zone
  name, so Paris gets none on a phone in Rome, and none at all for the phone's own place, whose
  clock is the launcher's. **Two switches of its own** (committente, 20 ott 2026): «the hour's
  weather» puts the temperature and the sky's word at the top left of the picture, and nothing
  else, so the picture stays the subject and the rest of the card stays the sky's; «behind the
  clouds» draws the sky without this hour's clouds, veil, rain and snow, the stars, the moon and
  the sun where they stand, with «Behind the clouds» written in the picture, because a sky that
  is not the forecast's has to say so, while the sentence, the numbers and the moments keep the
  weather. Both off by default. With the hour's weather on, the tall card's rows are the next
  hours as «In words» prints them (the same table, three hours apart), in place of the sky's
  moments: the one place the two modes differ in substance, so a reader who wants the weather
  under the picture gets the hours and not the moments, with the picture still the subject
  and the sentence still the sky's. **Out, a windscreen and the frost on the glass** (committente, 1–2 Dec 2026): a widget
  showing the view through a car's windscreen (iced, wet or dry, mountains on the horizon, the
  visibility of the hour) was evaluated and left out, the window's sky with a frame over it,
  mountains nobody can check covering the low sky, and a visibility the app does not read; what
  was worth keeping of it, the morning's frost, is a sentence (STATES §6). The window drew it on
  its glass for a day, white from the edges in, and stopped: more code and more of the sky than it
  told (PLANNING, archive 18, «Il parabrezza no, la brina sì: la Fase 19», and «La brina senza
  disegno»).
- **Sky moments** (retired from the picker on 13 ott 2026, removed on 22 ott 2026): the moments
  in front of the reader and their verdicts, on the Now widget's grammar. The window took its
  list (the compact rows, the verdict as a bare mark, the day named when it is not today), and
  a card kept only for the home screens that still had it was an implementation kept for
  compatibility, which this product does not do (committente, 22 ott 2026): the code went,
  git keeps it, and a card still placed goes with the update.

A widget never invents: with stale data it says how old it is, with no place configured it says so
and opens the app, and no layout ever pads itself out to fill the space it was given.

**A tap opens the screen the card was showing** (21 set 2026, committente): **Sky** is the Sky
screen's own material — its moments, its verdicts — so it lands on Sky rather than on Today, which
was asking the reader to go and find again what they had just read on the home screen. The other
cards open the app as they always did, wherever the reader left it, **the window among them**
(committente, 20 ott 2026, from the device): its picture is Today's hero, and a tap on the sky
lands on the sky, bigger, with its numbers under it; the day's arc landed on Sky.

All five open it through **one intent, and it is the launcher's own** (`ShellDestination`, the same
day, from the device) — and so does every notification, which lands on the screen it is about by the
same rule: a sky reminder on Sky, a fired rule and an official warning on Alerts, where their cards
and the warning's arithmetic are, and the four built-in alerts on Today, because storms, rain and
both summaries ARE the weather and Alerts is only where the switch that sent them lives. Android identifies a task by the intent that made it, so a card that opened
the app its own way opened a second copy of the app — which the reader saw, as two home screens one
behind the other, and as a closing animation the launcher did not own. The destination rides as an
extra, where it changes nothing about which task this is, and the activity is `singleTask` so there
is one instance to route to.

**The card each one wears** is the reader's, per widget: a blue card (the default since 21 set 2026,
committente), the computed sky, a light card, a dark one, one that follows the phone — and, since
19 set 2026, one of six colours (seven since 15 nov 2026, with the ochre)
(committente: «possibilità di mettere uno sfondo colorato: blu, blu chiaro, verde…»). The colours
are the one place in this product where colour is offered as colour rather than as meaning, and
they ship with no new inks: each one is picked dark enough to carry the white pair the sky card
already uses, and DESIGN §2.6 prints the eighteen measurements that say so.

The sky was the default until 21 set 2026 and is still the app's own hero, one row away. What it is
not is the right thing to meet on a home screen it has never seen: it is a photograph of the
weather behind a card of facts, and on a busy wallpaper the two grounds argue — which is what the
scrim and the opacity slider exist to manage, and a default should not need managing. A flat
coloured card is the launcher's own grammar and reads at arm's length on any wallpaper.

**The official warning on a widget** (§12.8, 9 set 2026) follows the launcher's own habit — the
system weather widgets this app lives beside show a warning line when the national service issues
one — and follows the app's sentence rule. On an orange or red day the sentence already *is* the
warning, so the widget adds a chip only where the sentence is off, in the sentence's slot. A yellow
warning, which the sentence never carries, gets a chip of its own — the drawn mark and the level as
a word on the level's container color — where the form has room for one more line (the wide and
tall Now, Today's hero row, the window's picture) and nowhere on the one-row cards. On the text widget
the same table decides and the level is the word by itself in the card's own ink: a chip is the
device that brings its own measured ground, and that card cannot bring one without drawing it.
Now, Today, In words and the window offer the warning and have it on by default: it draws nothing on a
day without a warning, and on a day with one it is the line a reader would least want a widget to
leave out. Sky does not offer it —
that card is about the sky's moments, and a chip about the ground would be a second subject.

**The Aeronautica Militare's levels on a widget** (20.4, 4 dic 2026, the committente) are what
Today says and nothing more: an orange or a red is the card's sentence when the place has no worse
hour, in a short form that leads with the level and the phenomenon and ends with the region
("Livello arancione per vento · Lombardia"). No chip: on a card a chip is the place's alert, and a
yellow level stays on Today and Alerts.

---

## 6. Parity map

Nothing in the earlier app is dropped. Everything moves to the surface that fits a Material product.

| The earlier app | Chiaro |
|---|---|
| `weather_data.json` (current, air quality, pollen, astronomical, hourly, daily, system info) | **Today**: canvas, next hours, week, details grid |
| `README.md` tab (human summary, `## Status`) | **The headline sentence** + the "rest of the day" timeline |
| `sky.crontab` (51 jobs, verdicts, `--notify`) | **Sky**: moments, verdicts with evidence, reminders |
| `cities.json` (search, saved cities, GPS entry) | **Places** sheet + the place pager |
| `settings.config` | **Settings** |
| `alerts.rules` (user rules, dry run, master switch) | **Alerts → Yours**: templates + chip builder + preview |
| built-in alert toggles | **Alerts → Ready-made** |
| `history.diff` + `forecast.diff` + `sky_runs.log` + fired-rule check lines | **Journal** until 14 ott 2026; then Today's "What changed" (removed 23 nov 2026) and Alerts' «last fired», which remains |
| `HELP.md` + its `init` command | **Guide** + first run |
| widget (its `--now` line, terminal tiers) | **Widgets** (Now / Today / In words / Sky / the window) |
| theme profiles Obsidian/Dracula/Monokai | dynamic color + curated palette, light and dark |
| — (nothing: the earlier app reads no official feed) | **Official warnings** — Protezione Civile in Italy (Fase 11), MeteoAlarm elsewhere (Fase 12); the one feature that is Chiaro's before it is the series' (§12.8) |

---

## 7. Architecture

### 7.1 Modules

```
:core:domain    pure Kotlin/JVM. models, WMO codes, freshness/recency,
                AlertEngine, rules/, sky/ (ephemeris, catalog, verdicts, reminders),
                warnings/ (the official-warning model, the zone index, the level engine — Fase 11)
:core:data      Android library. Open-Meteo APIs + DTOs + mapper, WeatherRepository,
                Room history, disk cache, DataStore stores, LocationProvider,
                warnings/ (one adapter per issuer: the Protezione Civile bulletins, then MeteoAlarm)
:core:sync      Android library. the single WorkManager job, the alarm scheduler,
                the notification *decisions* (never the notification copy)
:app            everything visible: Compose UI, Glance widgets, notification rendering, strings
```

The split is not ceremony: it is what makes the core extractable later (§7.3) and it is what keeps
a designer's change from being able to break the ephemeris.

### 7.2 What is reused, adapted, dropped

**Reused essentially verbatim** (with the package renamed and the JVM test suite coming along, which
is the real prize — the engine arrives already verified):

- `domain/model/`, `domain/WeatherCodes`, `WeatherFreshness`, `WeatherRecency`, `WeatherException`
- `domain/AlertEngine`, `domain/rules/` (variables, engine, messages, rule model)
- `domain/sky/` in full: `AstronomyMath`, `AstronomyEngine`, `SkyJobCatalog`, `MeteorShowerTable`,
  `SkyVerdictEngine`, `SkyAlmanac`, `SkyScheduler`, `SkyReminderPolicy`
- `data/` in full: `remote/`, `mapper/`, `WeatherRepository`, `local/` (Room v4 schema unchanged —
  the Journal reads exactly the columns that already exist), all DataStore stores
- `notifications/WeatherSyncWorker`, `AlertScheduler`, `SkyAlarmScheduler`, `SkyAlarmReceiver`

**Adapted**: the notifiers (same decisions, new copy and new channels), `WeatherLocalization`'s
translation tables (they move into `:core:domain` and stay, they are the WMO vocabulary), the widget
content builder (rewritten for Glance, the freshness logic kept).

**Dropped entirely**: everything under `ui/` (the editor kit, the document builders, the syntax
highlighters, the terminal components), the RemoteViews widget layouts, the three theme profiles.
That is around 6,000 lines of UI thrown away and roughly 8,000 lines of engine kept — the ratio is
the whole argument for this project.

**Small refactors the extraction requires**, all mechanical and worth doing in Fase 0:

- `TemperatureUnit`/`WindSpeedUnit`/`UnitSettings` move from `data` into `:core:domain`, because
  `RuleVariables` reads them and the domain must not depend on the data layer.
- The two places where a document builder takes an Android `Resources` do not travel: in Chiaro all
  prose is a Compose string resource read at the composable, so the core stays Android-free where it
  claims to be.
- `ServiceLocator` stays hand-rolled (no DI framework — the series' rule holds), with the graph
  split per module.

### 7.3 The shared-core decision

Three options were considered:

1. **Copy at fork.** The series' own precedent (two sister apps copied the editor kit from the earlier app
   and never linked it). Zero infrastructure, immediate, and it means a provider change has to be
   fixed twice.
2. **Extract `weather-core` into its own repo**, consumed by both apps via git subtree or a
   published artifact. Correct, and it puts a release process between the developer and a one-line
   fix.
3. **Monorepo**: both apps as modules of one repository. Cheapest technically, and it makes the two
   products look like one on GitHub, which they are not.

**Decision: option 1 now, option 2 when it bites twice.** Chiaro is seeded by copying the core, and
a ledger records the exact commit each core file came from. The first time the same
bug has to be fixed in both repos, the ledger is what makes the extraction a mechanical afternoon
rather than an archaeology project. The `:core:*` modules exist from day one for exactly that reason:
the extraction must never require moving code between packages.

**Superseded on 23 set 2026 (committente): the pairing is over.** Chiaro's `:core` is its own:
fixes are made here, and option 2 is off the table, there being no second consumer to share a
core with. **On 17 dic 2026 (committente) the earlier app no longer exists**: its repository is
gone, the ledger went with it, and this document no longer names it. Where it compares Chiaro
with the earlier app (§1, §6), it is describing where Chiaro came from, not a sibling it has to
stay in step with.

### 7.4 Engineering rules kept

The series' stack, brought forward since (10 dic 2026: Kotlin 2.4, Compose M3, Gradle 9.8/AGP 9.5,
version catalog, minSdk 33, compile 37.2, target 37), same CI shape (tests and lint before any APK, artifacts for debug and release plus the
R8 mapping), same signing arrangement (committed debug keystore, real key outside the repo behind
four properties, `-PsignReleaseWithDebugKey` for smoke tests), same `applicationIdSuffix ".debug"`
so the dev build installs side by side. `applicationId`: `com.callbackdev.chiaro`. License: GPL-3.0,
as the rest of the series.

---

## 8. Localization

Italian and English through the system per-app language picker, as the series.

The three-register rule (code / data / prose) that the earlier app spent a whole phase on **does not
survive, because its problem does not exist here**: there is no code register on screen. No keys, no
filenames, no `$` commands, no git chrome. Everything Chiaro renders is prose or data, and therefore
**everything Chiaro renders is localized**, with no exceptions to guard and no reflection test to
keep honest.

Two consequences worth stating. Identifiers (`golden_hour.pm`, `current.temp_c`) remain English in
the code and never surface — if one ever does, that is a bug with a test. And the user's own alert
messages are user content: never translated, ever.

A third arrived with the official warnings (§12.8): **an issuer's words are quoted, never
translated.** The structured part of a warning — the level, the hazard, the day, the zone's name as
data — localizes like everything else, so an English reader sees "Orange warning for thunderstorms".
The free text an authority wrote (the Protezione Civile's note, a MeteoAlarm description or
instruction) is shown in the language the authority wrote it, labelled as theirs; where the issuer
publishes two languages, as MeteoAlarm does, the reader's is picked. A machine translation of a
civil-protection instruction is a sentence nobody signed.

---

## 9. Data, battery, privacy

- **Provider**: Open-Meteo (forecast, air quality, geocoding), no API key, attributed in the guide.
  Astronomy is computed locally and works offline. The forecast request carries six hours of
  15-minute amounts (17 ott 2026), read only where a model computes them; it is the same call,
  not a second one.
- **Network**: one fetch per active place per interval (15/30/60/120 min, default 60), a 15-minute
  in-memory/disk TTL in front of it, CONNECTED-constrained. Nothing polls.
- **Battery**: one periodic WorkManager job for everything (sync, alerts, rules, sky reminders),
  inexact alarms for reminders, no foreground service, no background location, no FCM.
- **Offline**: the last successful report per place is kept with no TTL and carries a week of
  forecast, so the app is never blank; recency drops the hours that have already happened, and the
  freshness chip says how old the answer is.
- **Storage** (14 ott 2026): bounded by time and by owner. The history keeps three days of forecasts
  a place (never fewer than two commits, one commit per fifteen minutes at most); the response cache
  keeps a followed place up to the forecast horizon and at most eight places no longer followed; a
  place the app stops following leaves the disk entirely after a week. Nothing else is written.
- **Official warnings** (§12.8): Open-Meteo has none, so they come from the issuers themselves, free
  and without a key. In Italy the Dipartimento della Protezione Civile's daily bulletins (criticality
  by 16:00, vigilance by 15:00; CC BY 4.0, attributed on the sheet and in the guide), a few
  kilobytes of CAP a day fetched inside the same periodic job, never on their own timer; elsewhere,
  from Fase 12, MeteoAlarm's per-country Atom and CAP feeds (terms equivalent to CC BY 4.0 plus the
  issuer's name and the time of issue, both of which the banner prints anyway). In Italy the
  Protezione Civile is the only *alert*: MeteoAlarm's Italian feed says of itself that it is not
  the official one. Since 4 dic 2026 that feed is read too, as what it is: the Aeronautica
  Militare's intensity levels by region, a second voice with its own model and its own row (§5.2,
  §12.8). One look an hour at most, inside the same periodic job and only with a place in Italy:
  one request when nothing changed, the feed (11 KB) and a 4 KB document per new entry of the
  reader's regions when something did. The host sees at most the region of a place. In the United
  States the National Weather Service (`api.weather.gov`, public domain, 27 dic 2026): one request an
  hour a place, 230 bytes when there is nothing; it sees the place, rounded to about a kilometre.
- **The radar, in Italy** (§12.5, 27 dic 2026): the Protezione Civile's Radar-DPC, product SRI, free and without a key,
  CC BY-SA 4.0. Five small requests every five minutes at most, with Today on screen; the service sees a strip of an
  image asked for, a hundred and fifty kilometres high for the page and five for a card, as wide as Italy, never a place. Where a card stands on an Italian place the periodic job
  looks too, once a run. When that service does not answer the same image is read from the files of the platform's own site (29 dic 2026), by a square of 225 km. The last hour in motion is thirty-six requests more, only when the reader asks for it on the radar's page, and dropped with the page.
- **Privacy**: no account, no analytics, no crash reporting that leaves the device without consent,
  no advertising ID, coarse location only and only when the reader turns it on. The privacy policy
  fits in a paragraph, and that paragraph is a feature on the store page.

---

## 10. Roadmap

**Fase 0** — Repo, CI, signing, version catalog, `:core:*` seeded from the earlier app with the refactors
of §7.2, the whole inherited test suite green.
**Fase 1** — `DESIGN.md`: color (dynamic + fallback), type, shape, motion, the canvas spec, the
ribbon spec, the icon decision. Compose theme and the component kit.
**Fase 2** — Today: canvas, headline sentence, next hours, week, details grid.
**Fase 3** — Places: pager, search, GPS, no-place state, first run.
**Fase 4** — Settings and the guide.
**Fase 5** — Sky: tonight, moments, catalog, reminders.
**Fase 6** — Alerts: ready-made, templates, chip builder, preview.
**Fase 7** — Journal: entries, forecast-drift chart (removed 14 ott 2026, §5.5).
**Fase 8** — Widgets (Now, Today, Sky).
**Fase 9** — Accessibility and performance pass with numbers (§3.3.6), IT/EN sweep.
**Fase 10** — Store assets, screenshots, listing, v1.0.0 release.
**Fase 11** — Official warnings, first layer: the Protezione Civile bulletins for places in Italy —
model, zone index, banner and sheet, the Alerts group, notifications, the widget chip, the Journal
line (§12.8; planned 9 set 2026).
**Fase 12** — Official warnings, second layer: MeteoAlarm for places outside Italy, behind the same
model and the same surfaces.

**MVP is Fase 0–5 plus Fase 8**: an everyday weather app with the sky planner and a widget. Alerts
and Journal are v1.0 targets and not MVP targets only because their engines are already written and
their UI can land late without blocking anything else.

**Deliberately out of scope for v1**: radar and satellite imagery (no provider), tides, aurora,
air-quality forecasting beyond the current index, Wear OS, sharing, a second forecast provider.
Severe-weather government bulletins were on this list until 9 set 2026; they are Fase 11–12 now,
after v1.0.0 (§12.8).

---

## 11. Success criteria

The first release succeeds if a person who has never heard of the earlier app can install Chiaro, add their
city in one screen, and:

- get an answer to "do I need a jacket" before they have finished reading the screen;
- learn what a golden hour is because the app made them curious, not because it made them study;
- be told once that Saturday got better, and remember that no other app has ever told them that;
- set up a rain alert without knowing that a rules engine exists;
- never wonder whether a number on screen is real;
- never see an ad, a login, or a permission they did not understand.

And the deeper test, inherited from the series: **does adding a feature make the app better, or just
bigger?**

> **North star:** the sky above your city, told in one sentence, with everything behind that sentence
> one tap away, and nothing on the screen that the data did not say.

---

## 12. Decisions

The first is settled and recorded here with its reason, as the series does. The rest are open.

1. **The name: Chiaro — decided, and deliberately not translated.** It means both *clear sky* and
   *clear to understand*, which are the product's two promises, and one word carries both. The
   English translation was considered and rejected: **Clear** is a common adjective already worn by
   several unrelated apps, it can never be owned, and a name that generic contributes nothing on a
   store page — a search for it returns everybody else. "Chiaro" as a single bare word appears to be
   unused in the weather category, it is pronounceable by a non-Italian reader, and short foreign
   words have a long history as app brands precisely because they are distinctive rather than
   descriptive. Discoverability is bought by the store subtitle, not by the name: *Chiaro — Meteo e
   cielo* / *Chiaro — Weather & Sky* carries the search terms while the name carries the identity.
   Still to do before a listing: a trademark check (an unrelated ICT company ships an app called
   "Chiaro App", different class, but the check is not optional). Alternates kept warm if that check
   fails: **Sereno** (nearby collision: "Meteo: Cielo Sereno"), **Vega**, **Aperto**.
2. **The family.** If the reskin extends to the siblings, the daylight line reads best as
   **Chiaro** (weather) · **Passo** (steps) · **Ritmo** (habits): one Italian word each, meaningful
   in its own domain, and the exact opposite pole of the terminal line.
3. **The icon set** (§4.5): adopt, commission, or draw. This is the only item with a real cost.
4. **The shared core** (§7.3): confirm copy-now, or pay for the extraction up front.
5. **Radar.** The most-requested feature Chiaro cannot have with this provider. Decide whether v2
   adds a second provider for imagery, or whether "no radar" stays a stated position.
   **Re-examined 9 set 2026, and left open on purpose.** A free, official, no-key source exists for
   Italy: the Protezione Civile's Radar-DPC platform (WMTS tiles of the national mosaic, a REST API
   for the raw GeoTIFF every 5 minutes, CC BY-SA; measured that day — a zoom-6 tile is 3.5 KB, the
   VMI GeoTIFF 619 KB at 1 km, the latest frame 11 minutes old, and the tile service serves *only*
   the latest frame whatever its documentation says about `time`). It would cost a map component
   Chiaro does not have, a palette that is not Chiaro's, and it covers one country. The committente
   chose to build nothing and change nothing for now; the numbers are in `PLANNING.md` (Fase 11,
   «Le misure») so the decision, when it comes, starts from facts.
   **Decided 27 dic 2026 (the committente): «is it raining now», in Italy, and no map.** Measured first
   (`docs/STATES.md` §11): on the hero's now the radar is right 70% of the times against 59%, and sees 72% of the
   rains against 55%. The source is the platform's public API, whose documentation is written for third-party
   applications too and whose products are CC BY-SA 4.0, commercial use included, with «Radar-DPC» credited. A place costs
   about 15 KB for a card and 25 to 135 for the page, read by bytes from a 480 KB image. An addition, never a dependency: when it
   does not answer, the hero is the model's.
   **And the image, the same day** (the committente): where it rains around the place, at 25 and 75 km, drawn by the app on borders it already had
   (DESIGN §8.3d), over the hours only when there is rain, and since 28 dic 2026 always a tap away in the last row of the details. It stays short of a map: nothing to browse, no past frames, no forecast drawn as if it were seen.
   **And the last hour, the same day** (the committente), which changes «no past frames»: on that page and when it is asked for, thirteen images in five-minute steps (seven in ten until 29 dic 2026), played once. Thirty-six requests and about a megabyte. It still says
   nothing of what comes next.

6. **Monetization.** Free with no ads is assumed. If that ever changes, the honest form is a paid
   version, never an ad slot or a subscription wall in front of data that is free upstream.
7. **Whether the two editions cross-link** on the store, and how much of the earlier app's story to tell on
   Chiaro's listing.
8. **Official warnings — decided 9 set 2026: yes, in two layers, the Protezione Civile first.**
   Open-Meteo has no warnings and its maintainer has said he has no plans for them; the WMO's
   Severe Weather Information Centre is a viewer with no API; Alert-Hub's free country feed for
   Italy held a hundred Slovenian and Swiss alerts and not one Italian on the day it was measured.
   Two sources survived: MeteoAlarm (33 European countries, open Atom and CAP, bilingual text,
   CC BY 4.0-equivalent terms) and, for Italy, the Dipartimento della Protezione Civile's own daily
   bulletins on GitHub (CC BY 4.0, a CAP file per bulletin, the 156 alert zones with their
   municipalities). The order is the committente's, and it inverts the first proposal for three
   reasons: MeteoAlarm's Italian feed states in its own CAP that it is *not* the official alert of
   the Servizio Nazionale di Protezione Civile, so leading with it would have put the wrong voice in
   front of the readers the app is tested with; the Protezione Civile's bulletin can be checked
   against the sky and the regional bulletin the same afternoon, which MeteoAlarm cannot; and "in
   Italy the Protezione Civile is the only voice" is one precedence rule per country, not a merge.
   One model in `:core:domain`, one adapter per issuer, one set of surfaces (§5.2, §5.4, §5.5, §5.9);
   Fase 12 adds an adapter and a line, not a screen. Recorded with its measurements in
   `PLANNING.md`, Fase 11 and 12.

   **Layer two was built and not shipped (11 set 2026), and the reason is worth more than the
   code.** The whole of Fase 12 was written on a branch — twenty-eight countries, real polygons,
   847 green tests — and then dropped. Not because it failed to work, but because of *how* it
   failed when it did: where a warning's area could not be matched, the screen said "no warning"
   instead of "not covered". Ljubljana, tried on a device, had seventy-three live warnings and
   the app asserted calm. A silent false negative is the one failure a safety feature may not
   have, and the app's own rule (§1.1, §5.4) already says so: an absence is stated, never
   implied. Before that layer returns it needs to **fail closed** — a feed with entries and no
   match is an uncovered place, not a quiet one — and it needs its country table verified against
   the live feeds rather than against a hand-written list. `PLANNING.md`, Fase 12, carries the
   measurements, the audit and the Slovenian case in full.

   **Changed 4 dic 2026 (the committente, Fase 20): the Italian feed is read.** Not as an alert,
   and not instead of anything. The reason of 9 set stands — the Aeronautica Militare's document
   says it is not the official alert — and becomes the rule of how it is shown: a separate model
   beside the Protezione Civile's, never merged with it and never called "allerta"; a level over a
   whole region, said with the region and the issuer. What changed is the weighing: fog, wind,
   heat and cold have no Protezione Civile bulletin at all, the other weather apps carry these
   levels, and somebody about to drive across a region wants the general picture even when it is
   not their village's. It returns **failing closed**, as the paragraph above asked: a region
   with entries that could not be read is "not readable" on screen, and the table of the twenty
   regions is checked against MeteoAlarm's own geocode list and against the app's bundled zones.
   Italy only; the rest of Europe stays where §12.9 and `PLANNING.md` left it. Not measured yet:
   how often a yellow is on and how often the airports agree with it (Fase 20, step 20.5).

   **Changed 27 dic 2026 (the committente): the United States, from the National Weather
   Service.** It is the authority there, as the Protezione Civile is in Italy, so its alerts are the
   official warning of the place and take the same surfaces and the same switch. What sank layer two
   cannot happen here: the service is asked for a point and does the geometry itself, so there is no
   area of ours to fail to match, and a look that failed, is old or could not be read whole is said
   as that. It has a model of its own (`UsAlert`): events with a start and an end, not levels by day.
   The cost, stated in the app: one look an hour cannot promise a tornado warning, which lives half
   an hour, and the sheet, the guide and the README send to the phone's own emergency alerts.

9. **Global warnings — examined 11 set 2026, and the answer is that MeteoAlarm is not the thing
   to replace.** Two WMO properties were weighed while Fase 12 was on the bench.

   The **World Weather Information Service** (`worldweather.wmo.int`) is worldwide and carries
   **no warnings at all**: its per-city JSON holds a five-to-seven-day forecast and monthly
   climate normals, and five payloads were read field by field without finding a severity, an
   onset or a hazard anywhere. Its coverage is also uneven in a way that would embarrass a
   screen — 3 597 cities across 173 countries, but 590 of them in Belgium, 30 in Italy, **none
   in the United Kingdom**, and several answering with zero forecast days. Wrong service,
   nothing to adapt.

   The **Register of Alerting Authorities** (`alertingauthority.wmo.int`) is the real thing in
   that family: the official list of who may issue an alert, with each authority's CAP feed.
   Measured — 303 authorities over 200 countries, but only **158 declare a feed**, covering
   **129 countries**, and 21 of the 220 URLs are plain `http`. Fourteen sampled feeds all
   answered. Two findings decide the matter:

   - **In Europe the Register points back at MeteoAlarm.** Several European members declare
     `feeds.meteoalarm.org` as their own feed, so "replacing MeteoAlarm with the Register"
     would add an indirection to reach the same bytes.
   - **Outside Europe the national CAPs carry their geometry inline** — 104 polygons in one
     Colombian document, 6 Saudi, 2 Canadian, 2 Kuwaiti, against **zero** in seven MeteoAlarm
     producers. So the Register would not repeat the United Kingdom problem; it would have a
     different one.

   **They are not alternatives, they are different layers.** MeteoAlarm is a *harmoniser*:
   thirty services reduced to one awareness scale, one taxonomy of fourteen hazards, one
   profile — and it still leaks (sixty spellings of `event`). The Register harmonises nothing;
   it is a directory. The debts differ in kind: MeteoAlarm's missing geometry is a **one-off**,
   paid once and checkable at build time, while heterogeneity across 129 producers is
   **continuous and unbounded**.

   The argument that settles it is not technical. Chiaro is an app for the weather where you
   live, and its warnings are a safety feature for that place, not an atlas. Patchy global
   coverage reintroduces exactly the silence the reader cannot read — "calm" or "not covered" —
   which is the same defect that kept Fase 12 off `main`. **So: no replacement, ever, as a
   matter of architecture.** If global is ever wanted it is added per country behind the same
   `WarningSource` seam. Two caveats kept on the record: MeteoAlarm is run by a **single
   operator** (GeoSphere Austria), so a degradation there degrades twenty-eight countries at
   once, which is the one respect in which the Register is more resilient; and the harmonisation
   argument weakens if MeteoAlarm ever proves poor in the field. The one piece of the Register
   worth taking regardless is small and additive: it is the authoritative answer to **who the
   alerting authority is** in a country.
10. **The fog after DWD — decided 27 Oct 2026 (Fase 14).** DWD removes the visibility from
    the ICON family on 30 Nov 2026, and `best_match` in Italy is ICON for five days of the
    week. The fog rule keeps its principle and changes its input: the visibility the engine
    reads is the one the fetch has — its own where present, the witnesses' otherwise — the
    hour's own humidity stays mandatory, and the provider's fog code never decides alone.
    The thresholds come from the measurement against the METARs with `best_match`'s
    visibility removed (step 14.2), and if the new rule holds today's score it ships before
    the cut-off, not on it. `PLANNING.md`, Fase 14.
11. **A finer model is measured before it is used — decided 27 Oct 2026.** ICON-2I (ARPAE,
    2.2 km, 72 h) covers all of Italy and is not in `best_match`; south of the ICON-D2 grid
    the app runs on ICON-EU at 7 km. It enters the report, hour by hour and only where it
    wins, after `tools/measure_against_metar.py` scores it against ICON-EU and ICON-D2 per
    lead day at the Italian airports, with the criterion written before the numbers
    (steps 14.4 and 14.5). The same road for any model after it: no number on screen comes
    from a model that was not measured here first. Measured on 27 Oct 2026 (step 14.4, the
    criterion written before the numbers): ICON-2I beat `best_match` nowhere on the wet hour
    and the temperature together, and it is not in the report; 14.5 does not exist.
12. **Heat and wind are hazards of the app's own — decided 27 Oct 2026.** The hazard table
    had thunderstorms, ice, heavy rain and heavy snow, all read off a code; heat (the
    deadliest weather in Italy) and gusts (which the Protezione Civile's bulletin does not
    carry) were nobody's. They join the headline and the notifications at thresholds taken
    from the national services (DWD's felt 32/38 °C; MeteoSwiss' gust bars by elevation),
    steps 14.6 and 14.7. The heat shipped with 14.6 (27 Oct 2026): the sentence from a
    perceived 32 °C (35 since 26 Dec 2026), the notification from 35 for two hours, on the
    severe-weather switch;
    the reader's rules read the feels-like high ahead. The wind shipped with 14.7 (27 Oct
    2026), and its ladder was corrected on the way: the «70/90/110 km/h by elevation» the
    step recalled is MeteoSwiss' levels 2–4 of one row; the table itself (May 2021) has two
    bars, 70 km/h below a line and 100 from it, the line at 1 000 m on the plains and the
    Jura and at 1 600 m in the Alps. Chiaro keeps the Alpine line everywhere (70 under
    1 600 m, 100 from it), the bar that rings more where the two disagree; the gust is the
    first hazard of «Maltempo» no code carries, read off the rows and the place's own
    elevation, and it never relabels a day (`PLANNING.md`, «14.7»).
