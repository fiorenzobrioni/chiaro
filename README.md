<div align="center">

# 🌤️ Chiaro

**Weather that tells you whether it is worth going out, and when.**

An Android weather app with a planner for the sky attached.
Free, no account, no ads, no tracking, no API key.

![Platform](https://img.shields.io/badge/platform-Android-2E6B3E?labelColor=FCFAF6)
![Release](https://img.shields.io/github/v/release/fiorenzobrioni/chiaro?label=release&labelColor=FCFAF6&color=2E6B3E)
![CI](https://img.shields.io/github/actions/workflow/status/fiorenzobrioni/chiaro/android-ci.yml?branch=main&label=CI&labelColor=FCFAF6&color=2E6B3E)
![License](https://img.shields.io/badge/license-GPL--3.0-007DB6?labelColor=FCFAF6)
![minSdk](https://img.shields.io/badge/minSdk-33-70569C?labelColor=FCFAF6)
![Kotlin](https://img.shields.io/badge/Kotlin-2.4-F1A000?labelColor=FCFAF6)
![Compose](https://img.shields.io/badge/UI-Compose%20Material%203-007DB6?labelColor=FCFAF6)
![API key](https://img.shields.io/badge/API%20key-none%20needed-2E6B3E?labelColor=FCFAF6)

[**⬇️ Download the latest release**](https://github.com/fiorenzobrioni/chiaro/releases/latest)

<sub>This page follows `main`, so between two releases it can be ahead of the download.
What is waiting for the next one is under "Unreleased" in [CHANGELOG.md](./CHANGELOG.md).</sub>

</div>

## What Chiaro is

Chiaro answers the question people actually have: is it worth going outside, and when. It
opens on a computed sky and one sentence ("Umbrella around 17:00, until about 19:00"), with
the numbers underneath, and every number says what to do with it: UV 8 is "burns in about 15
minutes, cover up", not an 8. In Italy the weather radar says whether it is raining right now, and
in most of Europe it shows the rain nearby: how far, on which side. At night the sky is the real one: the stars in
front of you facing south (north, south of the equator), drawn where they stand, the Milky Way
where it crosses, as faint as the moon leaves it, and the moon with its true phase and tilt.

Around the forecast: an agenda of the sky (golden hour, dark window, moon, planets, meteor
peaks) with a verdict on each moment, the whole night sky to explore with a finger, alerts
you write yourself, and the official warnings: in Italy the Protezione Civile bulletin, with the
Aeronautica Militare's levels for the region under it, in the United States the National Weather
Service's alerts. It works offline with the last data
it fetched, and says how old that data is.

## Screenshots

<table>
  <tr>
    <td align="center" width="25%"><img src="docs/screenshots/today-now.png" width="200" alt="The sky canvas, a morning sky under a high veil drawn with its clouds, with the temperature, the condition High cloud and what the air feels like beside it, the day's high and low, the sentence on how the day turns (partly cloudy in the evening, warmest around 14:00) and the daylight ribbon, then the next hours on a card of their own and the start of the rest of the day"><br><sub><b>Today</b>: the sky, then the numbers</sub></td>
    <td align="center" width="25%"><img src="docs/screenshots/today-day.png" width="200" alt="The rest of the day as a list of rows: your Run alert, which holds right now, the evening golden hour until sunset with its verdict So-so at 38% cloud, the blue hour So-so under high cloud, and full darkness with the moon up all night"><br><sub><b>The rest of the day</b>, with a verdict on each moment</sub></td>
    <td align="center" width="25%"><img src="docs/screenshots/today-week.png" width="200" alt="The week on one shared temperature scale, each day a row with its temperature bar and a mark that says it opens, and tomorrow open inside its own row: its ribbon of light and sky under the bar with the evening's rain marked, its sentence, light rain in the evening, before that partly cloudy in the morning, overcast in the afternoon, then its millimetres, its snow line and its hours"><br><sub><b>The week</b>, on one temperature scale</sub></td>
    <td align="center" width="25%"><img src="docs/screenshots/today-details.png" width="200" alt="The details grid: wind, clouds, humidity, pressure, air quality and pollen, each with what its number means first and the fact behind it small under it, and at the foot the hour of the update and where the data come from, the data from several models"><br><sub><b>Details</b>: every number with its meaning</sub></td>
  </tr>
</table>

<p align="center"><img src="docs/screenshots/today-night.png" width="384" alt="Today at 19:00 in the dark theme: a night of broken cloud over Milan, the moon a day before full low among the clouds, then 7 degrees, Mostly clear and what the air feels like, tonight's low and tomorrow's high (the day's high and low are behind it by then), the line that says it is estimated from the forecast, the sentence about tomorrow and the daylight ribbon with its dot past sunset"><br><sub><b>At night</b>: the stars that are there, the moon as it looks</sub></p>

<p align="center"><img src="docs/screenshots/today-radar.png" width="300" alt="Rain nearby, the page of the weather radar around Pisa: the city's name over the title, the lines that say it is raining here, scattered and very heavy in places, then the image within 25 kilometres: the rain in four blues with a pale veil of very light rain around them, with a cloudburst's dark core beside Livorno and a smaller shower next to the place, over a quiet map with the Ligurian Sea, the hills in relief, the Arno and the Serchio, the towns from Viareggio to Livorno and two rings at 10 and 20 kilometres, and in its corner the two distances, 25 and 75 kilometres; under it the scale of the five steps, very light, light, moderate, heavy and very heavy, with the millimetres an hour each begins at, the hour of the image, 17:50, the button for the last hour and its track of thirteen dots with the mark on the last, then two small lines with whose the radar and the map are, and the button that opens the Protezione Civile's own map"><br><sub><b>Rain nearby</b>, in Italy: what the radar sees around the place, here a shower the forecast did not have</sub></p>

<p align="center"><img src="docs/screenshots/today-foldable.png" width="520" alt="Today on an open foldable at the golden hour: the tabs on a rail at the left, a clear sky going from violet to orange across the whole page, the sun low and a thin moon beside it, with the temperature, the sky's word and what the air feels like, the day's high and low, its sentence (the next rain on Thursday, ground frost tonight) and the daylight ribbon with its mark just before sunset over the left half, then two panes under it, the next hours and the rest of the day on the left, the week on the right"><br><sub><b>On a foldable or a tablet</b>, at the golden hour: the sky across the page, today on the left, the week on the right</sub></p>

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/sky-tonight.png" width="250" alt="In the dark theme: the page opens on tonight's sky, the real one of the night's middle, with the place and the night's date on it, the Explore pill that opens the whole sky under the gear, where it looks and the hour at its foot, a word for the night with its numbers and its dark hours, and the night's ribbon a finger can drag; under it the moments ahead begin, with Add beside their title and the first one saying how soon it comes"><br><sub><b>Sky</b>: tonight, and the moments ahead</sub></td>
    <td align="center"><img src="docs/screenshots/sky-explore.png" width="250" alt="The whole night sky on the full screen at 19:00, looking east from Milan: the moon a day before full with its glow over a sky half hidden by cloud, and the horizon with its direction written on it; at the top where the sky is looking, the Worth seeing list and three switches, Constellations, Behind the clouds and Point the phone; at the foot the two buttons that come closer, the hour with its 48% cloud, the night's ribbon to drag and the night between its two arrows"><br><sub><b>Explore the sky</b>: the whole night, from the horizon up</sub></td>
    <td align="center"><img src="docs/screenshots/sky-ahead.png" width="250" alt="Under the pinned place row, which carries the night's word beside the place: tomorrow's sunrise in its row, the hour at the start, the bell at the end and its verdict No chance at 99% cloud; then the calendar ahead, the meteor peaks past the forecast horizon, each with its date and how many days away it is"><br><sub><b>The calendar ahead</b>, honestly dated</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/sky-explore-event.png" width="250" alt="The night of an event, opened from its page: the full-screen sky of the Geminids' night looking south, the constellations traced, a ring where the meteors seem to come from, and the sheet about the shower over it: where it stands, the line that says the sky is drawn without clouds because the forecast does not reach that night, the hours its point rises, stands highest and sets, how long it is worth looking, and the button that asks for a reminder on the night of the peak"><br><sub><b>An event's night</b>: what it is, and when to look</sub></td>
    <td align="center"><img src="docs/screenshots/alerts.png" width="250" alt="Alerts, under the place's name: one card at the top with the answer of the official Protezione Civile bulletin for the zone, the window the phone may ring in next and the day of alerts drawn under it, then the switch that follows the bulletin and the level it starts from, and under it the title of the Aeronautica Militare's own group"><br><sub><b>Alerts</b> and the official bulletin</sub></td>
    <td align="center"><img src="docs/screenshots/alerts-yours.png" width="250" alt="Your own alerts: two rules made from the ideas, Bike and Run, each written out as its sentence with the thresholds in bold, its hours (only in daylight) and whether it is true right now, with its switch, under the summaries with their hours in a column and a title that carries Add at its end"><br><sub><b>Your own alerts</b>, written as sentences</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/settings.png" width="250" alt="Settings, at Appearance: a live preview of the sky with a temperature and its word, an icon, a verdict and a scale, above the rows of the theme, the palette and the typeface and the switches for the animated sky and the wallpaper's colours"><br><sub><b>Appearance</b>, with a live preview</sub></td>
    <td align="center"><img src="docs/screenshots/widgets.png" width="250" alt="Widgets: At a glance on one row, In words, The window by day with the veiled sky of the hour and the next moment of light, and At a glance two rows tall with the next hours"><br><sub><b>Widgets</b>: At a glance, In words, The window, the next hours</sub></td>
    <td align="center"><img src="docs/screenshots/widget-window.png" width="250" alt="The window widget: at night over Milan, the moon a day before full with its glow and the stars where they stand, the place, the age of the data where the compass and the hour of the sky would stand, and tonight's sentence at its foot; and by day, taller, the veiled sky with the moments you follow and their verdicts under it"><br><sub><b>The window</b>: the sky of this hour, the moments you follow</sub></td>
  </tr>
</table>

<p align="center"><img src="docs/screenshots/notification-summary.png" width="300" alt="The morning summary for Milan opened in the notification shade, on a light and on a dark shade: the day's sentence, the rest of the day's temperature as a curve with its high and low over the ribbon of the day's light, then the temperature now, the UV, the wind, the sunset with the light gained or lost on yesterday, and the air quality, each with what it means"><br><sub><b>The morning summary</b>, opened</sub></p>

Drawn by the app's own screens from real data for Milan, and for Pisa where the radar needed rain
(recorded Open-Meteo forecasts, a Protezione Civile bulletin and an image of its radar), in English
(the app also speaks Italian). The day and the hour of a recording, and the city of the rain, are
chosen for what they show; what the provider answered is never edited. The
phone's status bar and the launcher are not in the pictures. The command that redraws them is
in [Build](#build).

## Features

- 🌤️ **Today**: a sky computed from the sun, the clouds and the moon, and one sentence on what is coming (the umbrella's hour, a storm, the ground frost of a clear, calm night). Drag the ribbon under the temperature and the sky, the number and the word become that hour's.
- ☔ **The next two hours**: in northern Italy, the Alps, Germany and the United States, rain and snow a quarter of an hour at a time, and a sentence that says whether it may start within the hour or around what time, and whether it may stop.
- 🕐 **The next hours**: temperature as a curve and the chance of rain. Under them, the rest of the day as one timeline: the moments of light, your alerts that hold, and the window a rainbow could stand in when the sun is low and rain is likely.
- 📅 **The week**: seven days on one temperature scale. Open a day for its ribbon of light and sky, its shape in one sentence, then its hours.
- 🔢 **Details**: UV, wind, clouds, air quality, pollen, each with the line that says what to do with it. The week says the pollen of the first days ahead too.
- 🌅 **Sky**: tonight's sky with its verdict and the night as a ribbon to drag, the moments ahead with a compass for where to look, and a catalog of 62, all computed on the phone.
- 🔭 **Explore the sky**: the night on the whole screen, from the horizon to straight overhead. Drag it, pinch it, change the hour or the night. Tap the moon, a planet or a star to read what it is, where it stands and when it rises and sets. A list says what is worth seeing, the constellations are traced and named, and the sky follows the phone when you point it.
- 🔔 **Sky reminders**: a bell on any moment, quiet when clouds will hide it.
- 🚨 **Official warnings**: in Italy, the Protezione Civile bulletin, located by where a place is, offline too. Under it, the Aeronautica Militare's levels for the region (fog, wind, snow, heat, cold), said as what they are: a level for a whole region, not the official alert. In the United States, the National Weather Service's alerts at the place, each with its own hours and its own text. Chiaro looks about once an hour, so a tornado warning can arrive late: keep the phone's emergency alerts on.
- 📡 **Is it raining now?** In Italy the Protezione Civile's radar answers, with data about ten minutes old. A light rain can dry up before it reaches the ground, so there at least two of the models must have rain too; where it sees only a trace at least half, and where it cannot see more than half. When there is rain nearby, Today shows the radar's image of it above the hours: how far, on which side, a shower or a front, within 25 or 75 km. In any weather the last row of the details says what the radar sees, or that it is not answering, and opens the same page. That page plays the last hour, one image every five minutes, to see which way the rain is going, and leads to the Protezione Civile's own map, for the whole of Italy. The widgets say the same rain. In the rest of Europe the image is EUMETNET's, the national weather services' radars together: coarser, one every fifteen minutes and up to half an hour old. A rain it sees is said at the top of Today and on the widgets; a rain it does not see is not taken away, because it misses many (two in three in December, in our test on 40 airports). Greece, Turkey, Albania and a few other areas are not covered.
- ⚠️ **Alerts**: four ready-made switches, plus your own rules written as sentences: what to watch (now, the next hours, today or tomorrow, the millimetres that will fall included), the hours they may ring in, where they hold (the place you have open, or one saved place whatever you are looking at), and whether each one is true right now.
- 📍 **Places**: saved places side by side, search as you type, optional coarse location.
- 🏠 **Three widgets**: At a glance (the next hours and days as it grows), In words, and The window (the sky of this hour with the moon and the stars where they stand, and the moments you follow under it), each configured on its own: the sky, a plain card or one of seven colours, flat or with a finish (Glow, Glass, Aurora).
- 📖 **The guide**: what each screen answers, and what a screen cannot say out loud.
- 🎨 **Appearance**: two palettes, three typefaces, light or dark, and weather icons drawn for this app.
- 📴 **Offline, honestly**: the last report is always there, with its real age.
- 🇮🇹 🇬🇧 **Italian and English**, through the system per-app language picker.

## Principles

| | |
|---|---|
| 🖥️ **The screen must not lie** | a section with no data is not drawn. Stale data states its age, estimates say so |
| 💬 **One sentence before any number** | the top of Today is a computed line; the numbers follow |
| 🔢 **Every number says what to do with it** | a value plus its consequence, or it lives one tap deeper |
| 📴 **Offline-first** | the cached report renders before the network is asked; the astronomy never needs one |
| 🔒 **Privacy-first** | no account, no analytics, no crash reporting. Coarse location only, optional, never in the background. Only the place you ask about goes to Open-Meteo, and to the National Weather Service when it is in the United States. The radar is asked for a piece of its image, never for a place |
| 🔋 **Battery is a feature** | one shared periodic job, inexact alarms, no foreground service, no push service |

## The data

The forecast is [Open-Meteo](https://open-meteo.com/)'s. The radar and the official warnings
are read from the public feeds of who issues them, the Aeronautica Militare's levels through
MeteoAlarm. All of it is free, **with no API key and no account**.

| What | Source |
|---|---|
| Current conditions, hourly, daily, every 15 minutes *(where a model computes it)* | Open-Meteo Forecast API |
| Other models' view of fog, which two models must see before Chiaro says it *(ECMWF, Met Office, KNMI and DMI models)* | Open-Meteo Forecast API |
| The cloud of every hour, the average of three models *(the one Open-Meteo picks for the place, ECMWF and Met Office)* | Open-Meteo Forecast API |
| The temperature from the second day on, drawn towards the average of the same three models | Open-Meteo Forecast API |
| Other models' word on whether it rains, a vote each: now and for the next 24 hours, and up to the third day ECMWF's and ICON-2I's alone *(Italy only: ECMWF, Met Office, KNMI, DMI and ItaliaMeteo's ICON-2I)* | Open-Meteo Forecast API |
| Air quality, pollen *(Europe only)* | Open-Meteo Air Quality API |
| Place search | Open-Meteo Geocoding API |
| Rain right now, and the image of the rain nearby *(Italy)* | Radar-DPC, Dipartimento della Protezione Civile |
| Rain right now that the forecast missed, and the image of the rain nearby *(the rest of Europe)* | OPERA, EUMETNET |
| Official warnings *(Italy only)* | Dipartimento della Protezione Civile |
| Official warnings *(United States only)* | National Weather Service |
| Intensity levels by region *(Italy only)* | Servizio Meteorologico dell'Aeronautica Militare, through MeteoAlarm |
| Sun, moon, planets, stars, twilight, meteor peaks, the verdicts | computed on the device, offline |

The icon and the word of each hour are Chiaro's own reading of the forecast's physical fields
(amounts, probability, temperature, visibility, humidity, clouds by layer), checked against what
airports, satellites and ground stations actually saw. The numbers on screen are the model's, with three exceptions
measured to be worth it. The cloud of each hour is the average of three models, because against
the satellite it is closer to the sky people saw than any one of them (right in 84% of the summer's
daylight hours, against 77% for the model alone). The temperature is the place's own model's until this
hour tomorrow, and from there it leans more and more on the average of the three. The chance of rain of today and tomorrow is a little
higher than their rainiest hour's when the model does put rain in the day: a day can get wet in
any of its hours.

## Install

Android 13 (API 33) or newer.

1. Download `chiaro-vX.Y.Z.apk` from the [latest release](https://github.com/fiorenzobrioni/chiaro/releases/latest).
2. Open it on the phone and allow installs from that source when Android asks.
3. On the first run, use your position or search for a place.

**Verify the download.** Put the APK and its `.sha256` file in one folder and run
`sha256sum -c chiaro-vX.Y.Z.apk.sha256`. To check that the APK is genuine, compare its signing
certificate (`apksigner verify --print-certs`, or AppVerifier on the phone) with this SHA-256
fingerprint:

```
7B:05:E2:47:E4:22:F9:1F:E7:BD:FA:C9:E6:3E:72:2C:BB:6A:3A:7E:8D:43:56:36:66:53:6A:DA:75:8E:7B:22
```

**Updates.** Chiaro does not check for updates itself. Use GitHub's "Watch, Custom, Releases"
notifications, or [Obtainium](https://github.com/ImranR98/Obtainium). Every release installs
over the previous one and keeps your places, alerts and settings. The notes of each version
are in [CHANGELOG.md](./CHANGELOG.md).

## Roadmap

Two things are being considered, with no date:

- **Official warnings in the rest of Europe**, from MeteoAlarm. In Italy the alert stays the
  Protezione Civile's.
- **Chiaro's weather for other apps**, through the weather broadcast Gadgetbridge listens to,
  off by default ([#72](https://github.com/fiorenzobrioni/chiaro/issues/72)).

Out of scope on purpose: radar and satellite maps to browse (the radar's image is the rain around
your place, not a map of the country), tides, aurora, Wear OS, a second forecast provider. The plan, with every decision and its reason, is in [PLANNING.md](./PLANNING.md) (the closed periods in [docs/planning](./docs/planning/README.md)).

## Build

Requires JDK 21. No signing setup, no API key, no local properties: clone and build.

```bash
./gradlew :app:assembleDebug          # app/build/outputs/apk/debug/app-debug.apk
./gradlew test :app:testDebugUnitTest # every module's tests
./gradlew :app:lintDebug              # lint
```

For an installable minified build to test with:
`./gradlew :app:assembleRelease -PsignReleaseWithDebugKey`. It is signed with the debug key
committed in `keystore/`, on purpose, so builds from CI and any machine share one signature.
Debug builds carry `applicationIdSuffix ".debug"` and install side by side with the release.

CI runs the tests and lint **before** building the APKs, so a red suite never produces an
installable artifact. A `vX.Y.Z` tag runs the same gates, then publishes the signed APK, its
checksum and the R8 mapping, with the matching [CHANGELOG.md](./CHANGELOG.md) section as the
release notes.

README screenshots:
`./gradlew :app:testDebugUnitTest --tests "*ReadmeScreenshots" -PupdateScreenshots`.

## Tech stack

- **Kotlin** 2.4, **Jetpack Compose** with Material 3, Gradle 9.8 and AGP 9.5, minSdk **33**
  (Android 13), compile SDK **37.2**, target SDK **37**
- **Retrofit**, **OkHttp** and **kotlinx.serialization** (Open-Meteo, the radar, the warnings), **Room** (the update
  history), **DataStore** (settings, places, rules), **WorkManager** (the one periodic job),
  **Glance** (the widgets)
- **Coroutines** and **Flow**, a hand-rolled `ServiceLocator` instead of a DI framework,
  **Navigation 3**, and charts drawn on a Compose canvas rather than by a charting library
- Weather icons of its own as vector drawables, drawn by a script, never by hand
- Unit tests on the JVM for every engine (alerts, rules, astronomy, weather states), with
  Robolectric where Android is unavoidable; the design rules (no raw colours, measured
  contrast) are tests too

```text
Compose UI → ViewModel → :core:data (repository, stores) → Open-Meteo, the radar and
                      │                                    the warnings, Room, DataStore
                      ↘ :core:domain (pure engines: states, alerts, rules, astronomy)
```

## Project structure

```text
chiaro/
├── app/                    # everything visible
│   └── src/main/kotlin/com/callbackdev/chiaro/
│       ├── notifications/  # alert, rule and sky notifiers; the reminder alarms
│       ├── widget/         # Glance: the three home-screen widgets
│       └── ui/             # theme, components, shell and one package per screen
├── core/
│   ├── domain/             # pure Kotlin: states, alerts, rules, astronomy, the weather model
│   ├── data/               # Open-Meteo client, mapper, radar, official warnings, Room, DataStore
│   └── sync/               # the one periodic job
├── docs/                   # STATES.md, the closed periods of the plan, the README screenshots
├── tools/                  # icon drawing, palette generators, the provider's probes, the
│                           # measurements against observations, the README data recorder
├── licenses/               # what ships inside the APK and is not ours
└── keystore/               # the shared debug key (deliberately committed)
```

`:core:domain` is pure Kotlin: a class in it that needs a `Context` is in the wrong module.

## Project documentation

| File | Contents |
|---|---|
| [VISION.md](./VISION.md) | the product: positioning, identity, every screen, the roadmap, the open decisions |
| [DESIGN.md](./DESIGN.md) | the design system: colour, the sky canvas, type, motion, charts, accessibility, each value with its measured number |
| [PLANNING.md](./PLANNING.md) | the live plan: the state, what is open, and the current log of decisions with their reasons |
| [docs/STATES.md](./docs/STATES.md) | what an hour, a quarter and a day are: the state engine's rules, each threshold with its reason and measurement |
| [docs/planning](./docs/planning/README.md) | the closed periods of that log, frozen, with an index of every section |
| [CHANGELOG.md](./CHANGELOG.md) | what shipped, per version; a section is written before its tag |
| [CLAUDE.md](./CLAUDE.md) | the operating rules for AI-assisted development in this repo |

## The family

Chiaro is one of five focused apps with the same look and the same rules:
[Passo](https://github.com/fiorenzobrioni/passo) (steps),
[Tempo](https://github.com/fiorenzobrioni/tempo) (clock and agenda),
[Saldo](https://github.com/fiorenzobrioni/saldo) (personal finance) and
[Tetto](https://github.com/fiorenzobrioni/tetto) (budget).

## License

[GPL-3.0](./LICENSE) © 2026 Fiorenzo Brioni

Weather data by [Open-Meteo](https://open-meteo.com/) (CC BY 4.0); warning zones by the
Dipartimento della Protezione Civile (CC BY 4.0); alerts in the United States by the National Weather
Service; rain right now in Italy from the Radar-DPC platform of the Dipartimento della Protezione Civile
(CC BY-SA 4.0), and its image in the rest of Europe from EUMETNET [OPERA](https://eumetnet.github.io/openradardata-documentation/)
(CC BY 4.0). Borders under it © [OpenStreetMap](https://www.openstreetmap.org/copyright) contributors, Overture Maps
Foundation (ODbL). The relief, the coasts and the rivers under the radar are produced using Copernicus WorldDEM-90
© DLR e.V. 2010-2014 and © Airbus Defence and Space GmbH 2014-2018 provided under COPERNICUS by the European
Union and ESA; all rights reserved. Intensity levels by the Servizio Meteorologico
dell'Aeronautica Militare, through [MeteoAlarm](https://meteoalarm.org/) (EUMETNET). Time
delays between the app and meteoalarm.org are possible: for the most up to date levels, as the
national services publish them, see [meteoalarm.org](https://meteoalarm.org/).
[Google Sans](https://fonts.google.com/specimen/Google+Sans) and
[Inter](https://github.com/rsms/inter) under the SIL Open Font License 1.1. Constellation lines from
[d3-celestial](https://github.com/ofrohn/d3-celestial) by Olaf Frohn under BSD 3-Clause. Full
attributions in [licenses/](./licenses/).
