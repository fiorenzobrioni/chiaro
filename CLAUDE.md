# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in
this repository.

## What this repository is

**Chiaro** is an Android weather app (Kotlin 2.4 / Jetpack Compose Material 3) built for
a general audience: a computed sky as the hero, one sentence before any number, an agenda
of the day's sun and sky with a verdict, and alerts the reader writes themselves. Free, no account, no ads, no API key.

It was born as the **daylight edition of an earlier weather app** by the same developer, one
drawn as a code editor: its data layer, alert engine, rules engine and astronomy engine, with
the code-editor UI replaced. **Since 23 set 2026 it is an independent product**, and since
17 dic 2026 that app no longer exists: the documents and the comments call it «the earlier
app», never by name. The core is Chiaro's own — a fix is made here, for this app.

Source of truth:

- `VISION.md` — the product: positioning against the store field (§2), identity (§3),
  design language (§4), every screen (§5), the parity map with the earlier app it started from
  (§6), the module split (§7), the roadmap (§10), the decisions still open (§12).
- `DESIGN.md` — the design system: color (generated, plus the semantic tokens Material
  has no slot for), the sky canvas, the daylight ribbon, type, shape, motion, the
  component kit, the chart rules, accessibility. Every value carries its measured number.
- `PLANNING.md` — the live plan: its rules, the state, what is still open, and the log of
  the current period. **Keep it updated as work progresses**, recording every decision and
  deviation with its reason (the series' rule). Since 21 ott 2026 it is split:
  - **Write only in `PLANNING.md`**: a new `##` section at the end of its log, dated, with who
    asked. A box ticked or opened goes in its «Aperto» list.
  - **`docs/planning/NN-<period>.md` is the archive**, the closed periods from Fase 0 on,
    **frozen**: never edit it. A decision that changes an archived one is written in
    `PLANNING.md`, naming the archived file and section it changes.
  - **To find a section** cited by name in the code («PLANNING, Fase 11», «I dati nuovi a
    schermo»), grep `PLANNING.md` first, then `docs/planning/README.md`, the index of every
    archived `##`/`###` heading with its file and line, and read from that line. Never load an
    archive file whole: they run to 4 000 lines.
  - **Archive** when the log passes ~1 000 lines or at a release, whichever first, as
    `PLANNING.md` «Come è fatto» says, then run `python tools/planning_index.py`
    (`--check` tells if the index is behind).
- `docs/STATES.md` — what an hour, a quarter and a day *are*: the state engine's rules in
  order, every threshold with its reason and measurement. Living: kept in step with
  `WeatherStateEngine` and the day's code.

## Build and commands

Stack: Kotlin 2.4 (compiled by AGP 9's built-in Kotlin: no kotlin-android plugin) + Compose
(Material 3), Gradle 9.8 / AGP 9.5, version catalog in `gradle/libs.versions.toml`.
Package/applicationId: `com.callbackdev.chiaro`. minSdk 33 (system per-app language picker,
one runtime path for POST_NOTIFICATIONS, themed icons, full java.time), compileSdk 37.2,
targetSdk 37. Robolectric's tests run on the Android 17 image (`robolectric.properties`,
`sdk=37`, since 11 Dec 2026); the notifications' fit is drawn on Android 16's as well
(`NotificationFitRenderTest`: the two have two templates).

- Build debug APK: `./gradlew :app:assembleDebug` (output: `app/build/outputs/apk/debug/app-debug.apk`)
- All unit tests: `./gradlew test :app:testDebugUnitTest`
- One module: `./gradlew :core:domain:test` — one class: `--tests "com.callbackdev.chiaro.domain.SomeTest"`
- `NotificationFitRenderTest` runs in a JVM of its own since 10 Dec 2026 (the native crash of
  CI's debug tests, `PLANNING.md`, «La CI che cade e passa al rilancio»): `./gradlew test` runs
  it with the rest, by itself it is `./gradlew :app:testDebugRenderUnitTest`, and
  `:app:testDebugUnitTest --tests` no longer finds it.
- Lint: `./gradlew :app:lintDebug`
- Installable minified build: `./gradlew :app:assembleRelease -PsignReleaseWithDebugKey`
- On a machine with no system JDK, prepend `JAVA_HOME="/c/Program Files/Android/Android Studio/jbr"`.
- If Maven Central answers `429 Too Many Requests` (common on shared cloud runners and
  sandboxed containers; retrying does not help), route it through Google's mirror with the
  opt-in init script: `./gradlew --init-script tools/maven-mirror.init.gradle.kts
  --no-configuration-cache <tasks>`. It also points Robolectric's runtime download of
  `android-all` at the mirror, which a 429 otherwise fails as `LocationProviderTest` and
  friends. The build files are not changed and local machines keep using Maven Central; CI's
  workflows apply the script to every run of theirs by themselves (copied into Gradle's
  `init.d`, 1 Dec 2026).

**Modules**: `:core:domain` is **pure Kotlin/JVM** and must stay that way. If a class in
it needs a `Context` or a `Resources`, it is in the wrong module. `:core:data` is the
Android library with the Open-Meteo client, the mapper, Room and DataStore. `:core:sync`
holds the single periodic WorkManager job (fetch, alerts, rules, sky observation); its
notifiers are text and live in `:app` behind the `SyncNotifiers` interface. `:app` holds
everything visible.

**Debug signing**: `keystore/debug.keystore` is intentionally committed (alias
`chiaro-debug`, store/key password `android`) so debug APKs from CI and any machine share
one signature. Do not regenerate it. Debug builds carry `applicationIdSuffix ".debug"`, so
they install side by side with the release-signed app.

**Release signing**: the real keystore lives OUTSIDE the repo; the `release` signingConfig
is created only when the four `CHIARO_KEYSTORE*` properties are all set (from
`~/.gradle/gradle.properties` locally, from `ORG_GRADLE_PROJECT_*` env vars in CI). On an
unconfigured checkout the release build is unsigned by default;
`-PsignReleaseWithDebugKey` signs it with the committed debug key so the minified build is
installable for testing (R8 breakage shows up nowhere else), and stays opt-in so an
unconfigured checkout can never produce an installable release by accident.

**CI**: `.github/workflows/android-ci.yml` runs on every push. Tests and lint run *before*
the APKs: a red suite must never produce an installable artifact. Since 10 Dec 2026 the unit
tests run through `tools/retry_on_jvm_crash.sh`: when a test JVM crashes in native code and no
test failed, they run once more, the run says so, and the JVM's report is in the
`jvm-crash-reports` artifact (read it: the cause is still open in `PLANNING.md`). A test that
failed is never run again. Robolectric's Android images are kept between runs (`actions/cache`).

## Design constraints (non-negotiable)

The full system is `DESIGN.md`; these are the rules that get broken by accident.

- **Roles, never hexes.** No composable outside `ui/theme/` names a color literal.
  `NoRawColorTest` fails the build over it.
- **The screen must not lie.** A section with no data is not drawn, never a card with a
  dash in it. Stale data states its real age. Estimates say so. No placeholder ever
  renders as a value: a skeleton must look like a skeleton, never like a grey zero.
- **Numbers are what models forecast; states are the app's.** Chiaro is not a relay of the API.
  What an hour or a day *is* (its icon and its word: rain, showers, snow, fog, ice, sky)
  is the app's reading of the forecast, derived from the physical fields (amounts, phase,
  probability, temperature, visibility, cloud), and it may differ from `weather_code`: the
  fog repair and the day's code already do this, and the state engine (`docs/STATES.md`)
  extends it. An hour may come from one model and the next from another (that is what
  `best_match` already is). Since 22 Nov 2026 (the committente, Fase 18; it replaces the
  rule of 27 Oct 2026 that the app never averages two models into a number):
  A number on screen is what a model forecast, or a combination of models that the app has
  measured to be closer to what happens than the single model it replaces; never a value
  changed to make a screen agree, never a guess. A combination is a rule like a state's:
  written down with its reason, its measurement against observations and the slice where it
  does not hold, tested, and named where the page says where its data come from.
  Two are in the app: the cloud of every hour, and since 31 Dec 2026 the temperature from the second day (`ModelMean`), one recipe for the high and the low.
  Precipitation **amounts** are never averaged: the mean of two rains is a drizzle no model
  forecast. **Probabilities may be combined** (27 Dec 2026, the committente; until then they were
  under the same ban, for a reason that is the amounts'), under the rule above like any number:
  the day's chance, today and tomorrow, is the ensemble's highest hour and the model's own wet
  hour, a vote each (`docs/STATES.md` §6).
  A combination's criterion is written **before its numbers, per quantity, with the worsening it
  tolerates in a slice** (27 Dec 2026): one slice a little worse does not by itself keep out what
  is better everywhere else, and what fails is not cut to the slices that pass on the same data.
  **Since 31 Dec 2026 a new rule starts from the sources** (the committente; `PLANNING.md`, «Come è fatto»): a definition, the
  literature or what a model's own makers say of it gives the rule, simple and one for every place and season as far as it can be;
  **one** measurement then asks whether it does harm, not which threshold is best. **Only on data of the models in use**: what a model said before
  its last change (a new version, a new grid, a new archive) is not used, to choose or to decide. Before measuring, update the table of the changes
  (`docs/STATES.md` §12, «Which version is in use») and start from the latest among the models the rule reads; too few days is «not known», never a longer look back. Small differences decide nothing, and a rule is reopened only for an error seen again or a model that
  changes version.
  An estimate on screen says it is one. A **state** may read several models — that is what the witnesses
  are for: fog is two models' votes, filtered by the mean of their humidities without the
  highest and the lowest (17 Nov 2026) — and what it reads from them reaches a screen as a
  number only as a combination that passed its own measurement; the mean humidity did not
  (measured that day, it is further from the METARs than the own model's). Every rule that
  derives a state is written down with its reason and its measurement, and tested.
- **Every number says what to do with it.** A metric tile is a value plus its consequence.
  A metric with no honest second line belongs in the details sheet, not on the home screen.
  The visibility tile is the example (27 Oct 2026): drawn only when the state is fog, with
  «prudenza in strada» under the kilometres; out of fog the kilometres have no honest second
  line (the «haze» they printed was right 22% of the time) and the tile is not drawn. Since
  17 Nov 2026 it prints the kilometres only where they are a fog's (1 km or less), else the
  state's word: «4 km — prudenza in strada» would be the tile contradicting itself.
- **A verdict ships with its arithmetic**, and is a glyph and a word before it is a color:
  green/amber/red do not separate under deuteranopia (measured, `DESIGN.md` §2.3).
- **No full-screen spinner, ever.** Cached content first, freshness stated, refresh silent.
- **One hue for a quantity, two plus a neutral for a diverging one, never a rainbow.** No
  dual-axis chart. Scales anchor to the world (15 °C, 0-100%), never to what is on screen.
- **No jargon.** Not translated jargon: absent jargon. The dot-notation identifiers
  (`golden_hour.pm`, `current.temp_c`) stay in the code and never reach a screen.
- **No emoji as iconography.** The weather icons are a vector family, and since 11 Dec 2026
  it is **Chiaro's own** (`DESIGN.md` §13.1; `PLANNING.md`, «Le icone di Chiaro»):
  `tools/draw_icons.py` draws its 92 drawings (the 28 conditions, the storm of an open day, the marks of the metrics and of the radar
  with the graded UV and pollens, the Sky's events, the moon's phases), one variant, for a
  light and a dark ground, still. **Nothing under `res/drawable/ch_*`, `chn_*`,
  `ui/icons/ChiaroFamily.kt`, `ic_tab_today.xml` or `ic_tab_sky.xml` (the navigation bar's two
  silhouettes) is edited by hand**: re-running the tool IS the drawing, and `python
  tools/draw_icons.py --check` says whether the files are what it draws. A drawing is named by
  its light-ground id (`R.drawable.ch_*`) and `ChiaroIcons.onGround` gives the one for the
  ground it stands on; a new drawing is a new entry in the tool. `ChiaroFamilyTest` reads the
  app's sources and fails over a drawing named there that the family does not have, over one
  the family has and no screen names, and over a contour under 3:1 that is not one of the
  declared exceptions; `ConditionIconsTest` and `SkyMomentIconTest` hold which drawing a state
  and a moment of the sky take. Until that day the family was Meteocons v3, imported and
  composed by tools of its own, in a line and a filled style, animated: it left the repo with
  its tools, its tables, its tests and the settings that chose among its variants (the
  committente, «togli tutto»). There is no icon style and no animated icon to bring back by
  accident: one drawing per thing.
- **The app icon is a script's output.** `tools/draw_launcher_icon.py` writes
  `ic_launcher_background.xml`, `ic_launcher_foreground.xml`, `ic_launcher_monochrome.xml` and
  `ic_stat_chiaro.xml`: change the script and re-run it, never the XML (`DESIGN.md` §3.8). The
  mark is the blue hour, on the family's rules: the app's colour as the ground, a white symbol
  with one amber accent, light from the upper left, the symbol inside a 56 dp keyline.
- **Localization**: everything on screen is prose or data, so **everything localizes**
  (IT/EN, system per-app language picker). There is no code register in this product to
  protect, which is the one rule of the terminal line that does not survive the reskin.
  The reader's own alert messages are user content and are never translated.

## README screenshots

The pictures of the app's screens in the root `README.md` (`docs/screenshots/*.png`) are
drawn by `ReadmeScreenshots` (`app/src/testDebug/.../readme/`), widgets included, from a recorded Milan
(`app/src/test/resources/readme/`, written by `tools/record_readme_data.py`; one main
recording and, since 15 Dec 2026, its scenes), in English,
and only on request:
`./gradlew :app:testDebugUnitTest --tests "*ReadmeScreenshots" -PupdateScreenshots` (plus
the mirror init script in the sandbox). Without the property the tests are skipped, so no
ordinary run rewrites an image. Standing rules (committente, 25 set 2026):

- **Regenerate them** in the same change whenever it alters what an existing one shows, and
  look at every regenerated image before committing.
- **Add one** when a change brings something worth showing (a new screen, a new section),
  with its caption and alt text in the README; **drop one** whose screen is gone. Keep the
  set small: the meaningful views only.
- **Re-record the data** (`python3 tools/record_readme_data.py`) only when the recording no
  longer holds what a screen needs (a new field the old response does not have), or to show
  the app on a better day (below); a re-recording changes every picture and is the Milan some
  thirty tests of the app read (`MilanRecording`), so it is a change of its own, with the
  whole suite run again.
- **The day is chosen, the data are not** (committente, 15 Dec 2026; `PLANNING.md`, «Le
  immagini del README: il giorno si sceglie, i dati no»). A recording is made on a day and at
  an hour chosen for what they show (a clear morning with a clear evening and night behind
  it), because a true picture of a dull day undersells the app; what the provider answered is
  never edited. The main recording is made **before 12:00** (the morning summary's picture is
  the alert found at the recording's own moment), and its air tile is looked at: with an empty
  feed, as on 14-15 Dec 2026, the pictures have no air and no pollen. The recorder says both.
- **A scene is one more real recording**, for the picture that is of another moment
  (`--scene golden`, the golden hour of the foldable; `app/src/test/resources/readme/<scene>/`,
  `MilanGoldenHour`; `--scene rain --place Pisa`, 27 Dec 2026, the radar's page, with the radar's image whole beside the
  forecast of the same moment, `RainScene`). A scene of the rain is of the city where it rains that day, and the README
  names it; every other picture stays Milan's. Never a later hour drawn from the morning's recording where the page
  shows: it would carry the recording's age as the app's.
- The widgets are drawn too (`widgets.png`, `widget-window.png`): Glance composes each
  one into the `RemoteViews` a launcher receives, applied to a real view and drawn through
  the GPU pipeline so the outline-rounded corners come out round. A widget change
  regenerates them like a screen change does.
- So is the morning summary (`notification-summary.png`): the alert the engine finds in the
  recording, posted by `AlertNotifier`, decorated by the platform's own template on a day
  and a night shade of stock Android. A change to the notifications' text or pictures
  regenerates it. It is the one picture drawn on Android 16's image (`@Config(sdk = [36])`,
  11 Dec 2026): applied by a test, Android 17's template draws its expander wrong.
- **No invented data.** Every picture comes from the recording or from what a reader makes
  with the app's own words (the alerts are created from its ideas).

## Writing `README.md` (root file only)

**No em dashes (`—`) or en dashes (`–`) in the root `README.md`.** Rewrite the sentence
rather than swapping in a hyphen: use a colon when the clause explains, a full stop when
the thoughts are separate, parentheses for an aside. Same house style as the
family's, deliberately scoped to that one file: every other file keeps normal
punctuation.

## The family

Chiaro belongs to a family of five apps by callbackdev, with Passo, Saldo, Tempo and Tetto. The
sister apps are named **only** in the root `README.md` («The family») and in the project's
documents (VISION, PLANNING, DESIGN): never in a string the app shows, its guide included,
and never in the code, comments and tests included (committente, 10 ott 2026). A comment
says why a value is what it is, not which sister has it too.

## Domain notes

- **Provider**: Open-Meteo (forecast, air quality, geocoding), no API key. Astronomy is
  computed locally by `:core:domain` and works offline.
- **The state of an hour is the app's, not `weather_code`** (25 set 2026,
  `WeatherStateEngine` in `:core:domain`, measured on 26 cities and 4 342 hours): the icon
  and the word come from the amounts, the snowfall, the convective part, the probability,
  the temperature, the humidity and wind, the witnesses' visibility (fog) and the cloud
  cover, and the provider's code is read
  only where those are missing or for what the app cannot see (thunderstorms, freezing
  rain). Precipitation needs ≥ 0.1 mm (the probability's own floor) and ≥ 20% (the
  «Maltempo» floor; heavy snow exempt); ≥ 60% with nothing measurable is «probabile», a
  possibility and never a wet hour; the sky is the cloud cover on the provider's 20/50/80.
  `rain` and `showers` change meaning with the model (the UK's rain holds its showers,
  Svalbard's showers hold snow): the liquid is always the total minus `snowfall` / 0.7.
  Whether a rain is a shower is the air's and the shape's since 19 Nov 2026 (CAPE ≥ 100
  J/kg, or an episode of one or two hours in air with CAPE ≥ 10), not `showers`, which is
  the model's scheme (ICON-D2 leaves it almost empty) and made the word change with the day
  of the forecast; `showers` still decides snow showers, and rain only without CAPE. A
  thunderstorm HOUR is still only the provider's code; where the code is silent, an hour of
  measurable, probable rain at CAPE ≥ 500 J/kg makes the DAY say «Possibile qualche temporale
  nel pomeriggio» (`PossibleStorm`, 19 Nov 2026): a possibility, right about one day in two,
  never an hour's icon, the day's icon, a notification or «Maltempo».
  Every threshold and its reason is in `docs/STATES.md`, the living reference of the
  engine: a rule changes there, in the code and in its test in the same change.
- **Rain in Italy is the models' votes: more than half for the next 24 hours, two of three up to 72** (31 Dec 2026, `HourVotes`, `docs/STATES.md` §3, rule 3b, and §11). The hour's own model and the witnesses, ICON-2I among them, a vote each at 0.1 mm, at least three answers.
  With the majority the hour rains at any chance, and where its own model has nothing the amount is one model's, never a mean; without it the own model's rain is «possibile» (1062, 1072, 1080), a possibility of its hour and a rain of its day. A danger is never taken away. It is written in the response before anything reads it
  (`withVotedRain`), so the strip, the day, the alerts and the widgets read one rain. **From 24 to 72 hours it is two of three**, the own model, ICON-2I and IFS, at a chance of 20% or more (rule 3c): from afar six votes gain nothing and those three do. Past 72 hours, where ICON-2I did not answer, and outside Italy, the own model is alone. The same majority is the now's with no radar (`RadarNow`).
- **Fog is two models, never one** (17 Nov 2026, the committente, after a false «Nebbia» at
  Cavenago di Brianza: ICON-D2's 240 m against the witnesses' 1.4–18 km and a village in
  sight). Each model votes: each witness (ECMWF IFS 9 km, UKMO 10 km, KNMI and DMI HARMONIE
  Europe 5.5 km; GFS left in 14.2) with its visibility at 1 km or less, the hour's own
  model with its air at ≥ 98% in a wind of ≤ 12 km/h. Two votes make a fog, kept by the
  provider's fog code or persisting into a neighbouring hour, under a mean humidity of all
  the models, without the highest and the lowest, of ≥ 93% (`docs/STATES.md` §3, rule 5,
  §11 «Two models», §12). **`best_match`'s visibility is not read**: DWD removes it from
  ICON, ICON-EU and ICON-D2 on **30 Nov 2026** (feed migration; Open-Meteo: «Visibility is
  only available until November 2026»), `best_match` in Italy is the ICON family for the
  first five days, and the rule is the same before and after that day, so nothing in the
  app changes on it. The served fog code contradicts the served visibility 68% of the times
  it says fog (6 Sep 2026, 23 cities, 3 864 hours) and never decides alone; with fewer than
  two votes — no witnesses, one model's word — there is no fog. Measured on 26 airports and
  1 442 fogs: CSI 0.299 against 0.283 for the rule of 27 Oct as it would have run from
  December, ahead in the Po valley and elsewhere. The visibility tile follows the same state
  (drawn only in fog, never «haze» from a number the mist measurement found wrong 78% of the
  time, STATES §10), with the kilometres only where they are a fog's.
- **Reading the provider's `weather_code`** (inherited from the earlier app's Fase 13b/13c,
  re-measured 6 Sep 2026 over 23 cities and 3 864 hours; now rules 1–2 of the engine and
  the day's label on its states): the day's code comes from the day's own hours, and
  precipitation must be material before it labels the day (≥ 1 mm or ≥ 3 hours, hazard
  codes exempt): one
  hour of 0.1 mm at 1% probability was printing "Drizzle" over a whole day. `visibility`
  and `precipitation_probability` are model-dependent and therefore **nullable all the
  way to the screen** — §1.1 in the data layer: the visibility tile is not drawn, the
  hour cell prints nothing, and the rain sparkline breaks rather than plotting a zero
  nobody forecast.
- **Battery is a feature**: one shared periodic job for sync, alerts, rules and sky
  observation; inexact alarms for reminders (hence the 15 minute floor and no
  `SCHEDULE_EXACT_ALARM`); no foreground service, no background location, no FCM.
  That is where the cost is paid, and **not** on a screen the reader just opened: the
  report cache TTL is `WeatherFreshness.ProviderResolution` (15 min, Open-Meteo's own
  `"interval": 900`), never `update_frequency_min`. Using the polling interval as the
  TTL let a battery setting decide how old the hero may be while somebody is looking
  at it — an hour by default, two at the top of the range, with the freshness chip
  silent because a cache hit is never stale. Today re-reads when the page comes back
  (`WhileSubscribed`) and, past those 15 minutes, on its minute tick; both silently,
  and neither under battery saver (`PowerSaveState`) — but `push()` still runs there,
  because the stated age and the recency trim cost nothing and freezing them would
  trade battery for a page that lies about the hour. A pull to refresh and a page with
  nothing to show yet are never postponed.
- **Offline**: the last successful report per place is kept with no TTL and carries a week
  of forecast, so the app is never blank. `WeatherRecency` drops the hours that have
  already happened; `WeatherFreshness` decides whether to trust what is left.
- **Storage is bounded by time and by owner** (14 ott 2026, when the Journal left with
  every table and column only it read). `weather_history` is today's forecast high and the
  rules that fired on it, one commit per 15-minute window (a fetch inside it rewrites the
  last commit), three days a place and never fewer than two rows; it feeds yesterday's high
  and Alerts' «last fired», nothing else (until 23 Nov 2026 it kept the week, for Today's
  «What changed», which left the app that day). `report_cache`
  keeps a followed place up to the forecast horizon and at most 8 places no longer
  followed; `StoredDataSweep` empties a place no longer followed after a week, and the
  rules' latches of a removed place or a deleted rule go at the next commit. A new thing
  written to disk comes with its bound, or it is a leak.
- **Two voices on the weather's dangers in Italy, never one** (4 Dec 2026, the committente,
  Fase 20; it changes his decision of 9 Sep 2026 that MeteoAlarm's Italian feed is not read).
  The **alert** is the Protezione Civile's (`Warning*`, the bulletin, «Allerta gialla»). The
  Aeronautica Militare's levels, read from MeteoAlarm's Italian feed, are a separate model
  (`Awareness*`): a level for a whole region that says how intense a phenomenon will be, and
  its own CAP says it is not the official alert. So the two are never merged into one level,
  an awareness is **never called «allerta»** on any surface (`AwarenessTextTest` fails over
  it), and it always carries its region and its issuer. Since 5 Dec 2026 (the committente) its
  card is drawn as the alert's at every level, a yellow included: the level's container, its ink,
  the same mark; what keeps the two voices apart is the words («Livello», «Aeronautica
  Militare»), and on Alerts two coloured answers stand 2dp apart so they never read as one
  (until that day a yellow was a quiet row). Since 20.3 (4 Dec 2026) the levels have a notification and a
  switch of their own in Alerts, on and from yellow like the alert's (the committente), keyed
  by region and on channels of their own, each a step quieter than the alert's: a yellow makes
  no sound and nothing of theirs rings at night. An orange or a red is also a step of the
  hero's sentence, **after** the place's own severe hour and with the region first; that
  sentence is the one surface where the issuer is not in the words, and it is on the row right
  under it. Since 20.4 the widgets' sentence takes the same step, in a brief register with the
  region **last** («Livello arancione per vento · Lombardia», so a narrow card cuts the region
  and keeps what the level is for), and the levels have **no chip** on a widget: a chip there
  is the place's alert, and a yellow is never on a card. MeteoAlarm's terms (15 Mar 2024, §5)
  are the contract the levels come under, and 20.6 met them: the issuer's own `description` and
  `instruction` go unchanged in the sheet beside the app's words (never its `event` and
  `headline`, which say «Allerta»), with the time of issue (under the sheet's title since
  5 Dec 2026), the link to meteoalarm.org and the
  terms' disclaimer on delays, and a page that shows the levels re-reads the feed every ten
  minutes (`AwarenessFetchPolicy.OnScreen`, the terms' longest delay) while the shared job keeps
  its hour. The source **fails closed**: a region with entries the app
  could not read is «not readable» on screen, never a silence; level and phenomenon are read
  only from the CAP's `awareness_level` and `awareness_type` numbers, never from the Atom's
  prose. One look an hour at most, in the shared job, and only with a place in Italy
  (`PLANNING.md`, «Fase 20»; DESIGN §8.13b).
- **In the United States the official alert is the National Weather Service's** (27 Dec 2026, the
  committente). `UsAlert*` is a model of its own, because the service answers for a point with events
  that have their own hours, not with a level a zone and a day; it takes the surfaces, the switch and
  the channels of the Protezione Civile's, and a place has one of the two. The class is the event's
  last word (warning red, watch orange, everything else yellow); what is for people at sea is dropped,
  an unknown weather event is shown under the service's own name. It **fails closed**: an entry that
  does not read makes the reading «not readable», and «no alerts» is said only of a whole look under
  two hours old. An update is the same event (the VTEC's number, with the year it was first read in: a flood
  does not ring again on 1 January), so an alert rings once. **A cancelled alert is still served among the ones
  in force**, and not always as a «Cancel» message: the VTEC's action says it (`UsAlertEngine.isClosed`). One look an
  hour in the shared job and one every ten minutes on a page: a tornado warning can be missed, and
  the sheet, the guide and the README say so. The monthly probe checks the feed (`tools/probe_nws.py`).
- **The hero's rain is the radar's, in Italy** (27 Dec 2026, the committente; `RadarNow`, `RadarSource`, `docs/STATES.md` §5
  and §11). Whether it rains *now* is read from the Protezione Civile's Radar-DPC (product SRI, public API, CC BY-SA 4.0:
  whose it is and its data's hour at Today's foot, never «immagine» there: on a dry day the page has none; the license in Settings). The rule is the measured one, in an image 25 minutes old at most: 2.5 mm/h within 5 km is rain, **from 0.5 to there it is rain if at least two of the models have it** (1 Jan 2027:
  a light rain dries up under the beam; the radar's card then says «Il radar vede pioggia qui» under a dry top), under 0.1 it is dry, and **between 0.1 and 0.5 at least half of the models decide** (31 Dec 2026: the hour's own and the witnesses, ICON-2I among them; `HourlyForecast.witnessRainMm`). **With no radar more than half
  decides alone, in Italy only** (`RadarNow.byModels`, `CurrentConditions.votedRain`), and the sentence says «possibile»: the witnesses' rain is not asked elsewhere. **The hour under way follows the now, both ways** (`HourlyForecast.saidByNow`): its state alone, never its amount or its chance, and never a danger of the hour. It touches the now, on Today **and on the widgets, which read the same look** (`RadarRefresh` is the one road to it:
  a page and a card that disagree is a defect) and its hour, and nothing else: no later hour, no notification (those have the votes of `HourVotes`, never the radar); it never cancels a
  thunderstorm or a freezing rain, keeps an hour of looks in the cache directory, and is **an addition, never a dependency**: anything missing or unknown is no radar, and the models' votes stand in.
  About 15 KB a look for a card in Italy (out of it 23 to 240, 1.7 MB a day at the median city for a card on an hourly job, measured on 1 Jan 2027), by byte ranges, every five minutes at most with Today open, once a job for the places a card is on, and again when an image that changed a
  card's now grows old. **When the service does not answer, or its last image is too old, the same image is read from the files of the platform's own site** (`RadarTiles`, 29 Dec 2026, the committente,
  after more than a day of 503s with the images being made as always): a WebP whose red is the rain, 0 to 100 mm/h in 255 steps, onto the service's own squares, so that nobody past `RadarSource` knows the two apart but for
  `RadarArea.road`, which the radar's page says in small type, and only when it is this one. It is not a documented road, so it is a reserve and never the first, a file of another shape is no image, and a missing one is «not covered», never dry.
  The monthly probe checks both files' shapes (`tools/probe_radar.py`). **The image around the place** (`RadarView`, DESIGN §8.3d) is a section over the hours only with rain to show, and never says «in arrivo»; since 28 Dec 2026 its page is always reached from the last row of the details (`RadarRow`), which
  says what the radar sees as far as it was read, or why it says nothing;
  its **last hour in motion** (`RadarHour`, `RadarMotion`) is downloaded only on a tap, thirteen images in steps of five minutes (29 Dec 2026), thirty-six requests, about a megabyte, two images at a time: real images with their own hour, a clean cut between two, nothing after the last. Asked for an hour
  it has no image of, the platform answers with **the image before it and no error**: the hour is read in the file's name (`key`), and another's is a hole, never shown under the hour asked for;
  the page reads 25 km of rows first, 25 to 50 KB, and the whole 75 only with rain in them or on the page, or with the radar's own page open, 50 to 135, and the land under it (`radar_map_it.json` and the three `radar_*_it.webp`, 29 dic 2026: relief, waters, rivers, borders, names) is `tools/gen_radar_map.py`'s output, never edited by hand: the tool checks that each river passes where it does. The rest of Europe (31 dic 2026) is `radar_eu/`, squares of 400 km in OPERA's own plane, the output of `tools/gen_radar_map_eu.py`, and a `RadarArea` says which mosaic it is of (`RadarMosaic`: its plane, its pace, how old an image may be). **`RadarSource` reads EUMETNET OPERA's images too** (`OperaSource`, `OperaImage`: public files with no key, CC BY 4.0, a quarter of an hour, squares of two kilometres, two stores), and Today shows them with Italy's own card, row and page: the pages, the widgets and the job gate on `RadarSource.mosaicOf`; `RadarNow.covers` is Italy's image alone (San Marino and the Vatican with it, whose witnesses are asked for their rain as Italy's). A place with no country code has no radar where Italy's image reaches (1 Jan 2027), and a held look is of one mosaic and never given back as the other's. The image drawn and read is `RadarArea.mended` (a hole of one square closed, a cloudburst of one lowered), and a lone square is no rain on the map nor at the top. In its files **under the noise (NaN) is dry and −9 999 000 is not covered**, never one for the other. **Out of Italy the radar adds a rain to the now and never takes one away** (the committente; `RadarNow`, `docs/STATES.md` §5 and §11): Italy's rule there would take away one true rain in two. Its plane leans (13° in Lisbon), and the turn is made where things are drawn and said (`RadarTurn`), never on the values. Where the pictures stand is written in the file; the colours are `MapColors`, the same in both dresses, and the rain stays the loudest thing on the map. The rain itself is shapes and not a picture (`RadarRain`), in the bands of `RadarBand`: the last, from 30 mm/h, is the radar's alone, never a forecast's (DESIGN §2.3, §8.3d), and the first, «Molto debole» from 0.1 (30 Dec 2026), is **the map's alone**: where it is seen something falls one time in five, so the colour and the scale say it, the words stay the rain's (but «Solo pioggia molto debole» where it is all there is), and by itself it makes neither the hero nor the widgets say rain: the models' votes do (31 Dec 2026). **Snow is not drawn on it** (29 Dec 2026, measured on 17 stations: right 85% of the times at best, 90 asked): the radar measures the water, and what the app says is the title's «rain or snow»,
  in air of 3 °C at the place or with rain on ground less than 300 m under the hour's snow line (`RadarSnow`).
- **The engines are tested, and they are Chiaro's.** They came from the earlier app and have been
  this app's own since 23 set 2026: change them here, with their tests, for what Chiaro
  needs. There is no upstream to keep in step with and no shared core to extract.
- **The provider is a moving target** (27 Oct 2026). Open-Meteo changes feeds and the
  composition of `best_match` without notice (ECMWF IFS HRES joined it everywhere in
  Oct 2025; DWD drops the visibility on 30 Nov 2026; which regional model serves a country
  is an order of rules in `ForecastapiController.swift`, not a table). So: every variable
  the engine reads has a named source and a stated road when it is missing (STATES §4), a
  claim about which model `best_match` is somewhere is a measurement with a date, never a
  recollection, and `tools/probe_provider.py` (workflow `Probe provider`, monthly and on
  request) records at 46 reference cities which model `best_match` is per variable and
  lead day, where the quarter of an hour is really computed, and which variables arrive
  null — and **fails when a variable full last month is empty now**. Since 30 Oct 2026 the
  same run also checks the app's other feed, the Protezione Civile's bulletin on GitHub
  (`tools/probe_dpc.py`, field `bulletin`): newest stamp, its age, a CAP that still reads,
  the fallback still there; a bulletin older than two days or unreadable trips the sentinel
  too, because a dark channel is mute in the same way as «no warning today». Since 4 Dec 2026
  it also checks the third feed, MeteoAlarm's Italian one with the Aeronautica Militare's levels
  (`tools/probe_meteoalarm.py`, field `awareness`): an Atom with its `<updated>`, every entry in
  one of the twenty regions of the app's table, CAPs that still carry the two numbers the app
  reads; an empty feed is an answer and trips nothing. A red probe is
  the day the provider or the channel changed something: the work starts from its table, in
  `tools/measurements/probe-<date>.json`. The workflow keeps the last twelve probes in the
  tree (17 Nov 2026); an older one, a file a comment cites by date included, is in the
  history: `git log -- tools/measurements/probe-<date>.json`.
- **An empty feed is not a zero** (15 Dec 2026, the committente; `PLANNING.md`, «L'aria a zero:
  il feed vuoto non è uno zero»). From 14 Dec 2026, 11:35 UTC, to 15 Dec, 13:29 UTC, Open-Meteo
  served 0 for every pollutant of the European air model: two daily runs stored empty, and a
  stored 0 is a value, not a null. Today printed «0, clean air» over a Milan at 49 to 80 on the
  EEA's scale. The app tells that 0 from a true one by the **carbon monoxide**, which it asks
  for only as this witness and never prints: never under 39 µg/m³ in 39 744 hours of 18 places,
  0.0 everywhere in the empty runs. Carbon monoxide at 0 **with** an index at 0 is no air and
  no pollen (`WeatherReportMapper.isEmptyFeed`); an index at 0 beside a carbon monoxide that
  is there is the air's own and is printed. A provider's 0 that a screen would print as good
  news gets the same question before it gets a tile: what would this field be if the feed were
  empty, and what tells the two apart.
- **Free and without a key is a constraint, not a default** (committente, 27 Oct 2026).
  Open-Meteo's non-commercial tier counts calls per IP address and application — 600 a
  minute, 5 000 an hour, 10 000 a day, where a request weighs `variables / 10` beyond ten
  variables and `weeks / 2` beyond two — with no SLA, and its maintainer refused API keys
  for the free tier on 18 Oct 2026 (#2219) after the Central-Europe overload of #2220.
  Hence: every request the app sends carries its weight in calls in a comment beside its
  variable list (today: forecast 5.3, witnesses 2.8, in Italy 4.0 since 31 Dec 2026 with the rain and ICON-2I, air 1 — 9.1 a fetch that asks them all, 10.3 in Italy, 6.3 the ones between,
  since the witnesses are asked every three hours, 27 Dec 2026: 7.2 on average for an hourly job, 7.6 in Italy; measured by
  the probe, the air at 1 with nine variables since 15 Dec 2026 as with eight; 7.9 until the witnesses' cloud layers came in on 22 Nov 2026 for the sky of
  three models, 7.8 until `cape` on 19 Nov 2026). Witnesses read again are read **with the `best_match`
  they were asked beside** (`WitnessedBestDto`), or a witness that is `best_match` itself would vote twice; a new request or variable writes the new sum in `PLANNING.md`; no scheduled
  fetch is pinned to the full hour (the provider drops requests at XX:00 under load). The
  measurement APIs (Ensemble, Historical Forecast, Previous Runs, Single Runs, Satellite
  Radiation) are in the free tier too, not paid ones (open-meteo.com/en/pricing and
  /en/terms, read 22 Nov 2026: only the lowest paid plan, *Standard*, lacks them): the limit
  is the same, non-commercial use and the weight of each request. The measurement tools call
  them from a runner with an address of its own; one enters the app only with its weight
  written beside its variable list, like every request.
