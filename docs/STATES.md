# STATES.md — Chiaro

What an hour, a quarter of an hour and a day **are**: the icon and the word the app shows, and
the rules that decide them. A living reference: it describes the engine as the code has it
today, every threshold with its reason and its measurement. The history of how each rule was
reached stays in the planning archive (see the end).

**Numbers are what models forecast; states are the app's.** Nothing here changes an amount, a
probability or a temperature on screen to make it agree with a state. A number on screen is a
model's, or a combination of models measured to be closer to what happens than the model it
replaces, written down in its own section with its measurement and the slice where it does not
hold: since 22 Nov 2026 **the hour's cloud is the mean of three models** (rule 6, §11 «The sky
of three models»), and since 31 Dec 2026 **the temperature from the second day leans on the same three**
(§11, «The temperature of the days ahead»). Amounts are never combined; a probability may be, and since
27 Dec 2026 the chance of today's and tomorrow's row is (§6, «The near day's chance»). The engine reads the numbers and returns one state, which may
differ from the provider's `weather_code`.

**Changing a rule** means changing it here, in the code and in its test, in the same change,
and writing the decision in `PLANNING.md` with the measurement behind it.

Where it lives:

| What | Code | Test |
|---|---|---|
| The hour | `core/domain/.../WeatherStateEngine.kt` | `WeatherStateEngineTest` |
| The states the app adds (68, 69, 1003, 1061, 1062, 1071, 1072, 1080, 1095) | `core/domain/.../WmoCode.kt` | `WmoCodeTest` |
| The day, the current block, the series | `core/data/.../mapper/WeatherReportMapper.kt` | `WeatherReportMapperTest` |
| The quarter of an hour | `core/domain/.../NowcastEngine.kt` | `NowcastEngineTest` |
| What a day's amount means (§7) | `core/domain/.../DayAmounts.kt`; `WeatherText.rainMeaning`, `snowMeaning` | `DayAmountsTest`, `NewQuantitiesTextTest`, `DayFactsTest`, `RainTileTest` |
| The measurement | `tools/measure_states.py`, `tools/analyze_states.py`, workflow `Measure states` | data in `tools/measurements/` |
| Against what was seen (§11) | `tools/measure_against_metar.py`, `tools/analyze_against_metar.py` | `tools/measurements/metar-*.json.gz` |
| The witnesses (§12) | `core/data/.../mapper/Witnesses.kt`, `OpenMeteoWitnessApi` | `WitnessesTest` |
| The provider's hazards (§11) | `tools/measure_hazards.py`, `tools/analyze_against_metar.py --hazards` | `tools/measurements/hazards-*.json.gz` |
| The day's possible storm (§6) | `core/domain/.../PossibleStorm.kt`, `DayPart.kt`; the day's rows in `WeatherReportMapper` | `PossibleStormTest`, `WeatherReportMapperTest` |
| The veiled sky (§3, rule 6) | `tools/analyze_against_metar.py --veiled` | `tools/measurements/metar-*.json.gz` |
| The sky of three models (§3, rule 6; §11) | `core/domain/.../ModelMean.kt`; `Witnesses.skyAt` and `withMeanSky` in the mapper; `tools/analyze_against_metar.py --sky-blend` | `ModelMeanTest`, `WitnessesTest`, `WeatherReportMapperTest`; `tools/measurements/metar-*.json.gz` |
| Showers (§3, rule 3; §11) | `tools/measure_hazards.py`, `tools/analyze_against_metar.py --showers` | `tools/measurements/hazards-*.json.gz` (the winter's since 19 Nov 2026) |
| Possible showers (§3, rule 3; §5; §6; §11) | `WeatherStateEngine.possibleShower`, `WmoCode.SHOWERS_POSSIBLE` and `ofDay`, `NowcastEngine`; `tools/analyze_against_metar.py --possible-showers` | `WeatherStateEngineTest`, `NowcastEngineTest`, `RestOfDayTest`, `WeatherReportMapperTest`; `tools/measurements/hazards-*.json.gz` |
| Whether it rains now (§5; §11) | `core/domain/.../RadarNow.kt`; `Witnesses.rainAt`; `tools/measure_current_models.py`, `tools/analyze_against_metar.py --current` | `RadarNowTest`, `WitnessesTest`; `tools/measurements/current-*.json.gz` |
| The temperature of the days ahead (§11) | `ModelMean.temperature`; `Witnesses.temperaturesAt` and `meanTemperatures` in the mapper; `--blend-choice`, `--current` | `ModelMeanTest`, `WeatherReportMapperTest` |
| The morning's frost (§6; §11) | `core/domain/.../MorningFrost.kt`; `tools/measure_frost.py`, `tools/analyze_frost.py`, workflow `Measure frost` | `MorningFrostTest`, `RuleVariablesTest`; `tools/measurements/frost-*.json.gz` |

---

## 1. Why the app decides

Verified on 25 Sep 2026 in Open-Meteo's source (`WeatherCode.calculate`) and documentation,
then measured on 26 cities, 7 days, 4 342 hours (§9).

- **The code starts ten times below the probability.** Open-Meteo writes a drizzle code from
  0.01 mm/h and a snow code from 0.01 cm/h, but `precipitation_probability` is the share of
  ensemble members seeing **more than 0.1 mm**, and hourly amounts are rounded to 0.1 mm. A
  snowflake over «0%» is the provider's arithmetic, not a forecast: 88 hours of the
  measurement carried a precipitation code under 20%.
- **For the ICON family the code is DWD's `ww`**, relayed as it is: 19 hours said «overcast»
  over a measurable amount of the same response, and in Italy, France and Germany the sky code
  disagreed with the cloud cover in 10-29% of the hours (Cagliari 29%, Trento 27%, Milan 17%;
  0-1% elsewhere, where Open-Meteo derives the code from that same cloud cover).
- **Every shower under 1.3 mm/h is «drizzle»**, and 1 mm/h is «dense drizzle».
- **A thunderstorm code comes from CAPE and lifted index**, before and independently of any
  precipitation, so it appears over dry hours. That is the source; in the data (17 Nov 2026,
  §11, «The provider's hazards») the code is the ICON family's, and where `best_match` is
  another model it is almost never written: no hour of it at Miami, Chicago, Houston, Denver,
  Tokyo, Oslo or Amsterdam through a summer of thunder.
- **`freezing_rain` is not a variable** (the request answers HTTP 400): freezing rain is only
  known from the codes 56/57/66/67.
- **`rain` and `showers` change meaning with the model.** In the UK `rain` already holds the
  showers; in Svalbard `showers` holds convective snow (the same water in `showers` and in
  `snowfall`, code 85). The only reliable liquid is **total − snowfall / 0.7**, which held in
  all 585 wet hours of the measurement. `WeatherReportMapper.rainOf` (the minimum of the two
  readings) gives the right answer in both cases.
- **The fog code contradicts the visibility of the same response 68% of the times it says
  fog** (6 Sep 2026, 23 cities, 3 864 hours).

What the app cannot do, said plainly: with no observations and no history it cannot
**calibrate**, that is make the forecast more accurate. It can make what it shows
**coherent and readable**, which is what this engine does.

## 2. The thresholds

| Constant | Value | Reason |
|---|---|---|
| `MEASURABLE_MM` | 0.1 mm | The smallest amount a response states, and the one the probability counts from. Under it is a trace. |
| `PROBABLE_PCT` | 20% | `AlertEngine`'s floor for «Maltempo»; under it bulletins do not name precipitation. Under it an amount is a trace of the single model that the ensemble does not back. Measured against the METARs of 24 airports (§11): the best floor, with 30%, of every one tried, and better than IMPROVER's probability alone. |
| `LIKELY_PCT` | 60% | Where the US National Weather Service starts saying «likely»: rule 4's floor, and the chance under which a light shower is a possibility of its hour (6 Dec 2026, rule 3; §11, «Possible showers»). |
| `HourVotes.FEWEST` / `REACH_HOURS` / `FAR_REACH_HOURS` | 3 / 24 h / 72 h | Under three answers there is no majority. The six votes' gain is in the runs' first hours and gone a day ahead, where two of three gain (§11); 72 hours is how far ICON-2I runs. |
| `FOG_VISIBILITY_M` | 1 000 m | The WMO definition of fog, and the provider's own: a witness whose visibility is this or less votes for fog (rule 5). |
| `FOG_SATURATED_PCT` / `FOG_CALM_KPH` | 98% / 12 km/h | The hour's own model votes for fog when its air is at least this humid in a wind this light or lighter: saturation in a calm, how fog is diagnosed where a model has no visibility (Zhou and Du 2010, NCEP's multi-model fog; 12 km/h is about the 7 knots the US National Weather Service puts between radiation fog and the wind that mixes it away). On a plateau, §11. |
| `FOG_VOTES` | 2 | How many models must see the fog: never one model's word (17 Nov 2026, §11). |
| `FOG_MEAN_HUMIDITY_PCT` | 93% | The air the models agree on, the mean of every humidity of the hour without the highest and the lowest, under which a fog does not stand however many vote: a filter, never a vote, never printed (17 Nov 2026, §11). |
| `SNOW_CM_PER_MM` | 0.7 | Open-Meteo's ratio: 7 cm of snow = 10 mm of water. |
| `RAIN_SNOW_C` | 1.0 °C | Mean 2 m temperature where rain and snow are equally likely over northern-hemisphere land (Jennings et al., Nature Communications, 2018). Used only when the model gives no phase. |
| `LIKELY_PHASE_REACH_HOURS` | 3 h | How far a likely hour looks for a measured one to borrow its phase. |
| Drizzle under | 0.5 mm/h | The «a few drops» end of light rain. |
| Rain light / heavy | 2.5 / 7.6 mm/h | The AMS Glossary's intensities, and Open-Meteo's own floors for 61/63/65 and 80/81/82. |
| `SHOWER_CAPE_JKG` | 100 J/kg | A rain is a shower in air with this much convective energy (the higher of the hour's two ends): against the SH and TS of the METARs it takes the summer's showers at Europe's airports from 10% to about half (§11, «Showers»), a Heidke score of 0.06 → 0.34 there; worse in the Po valley's summer, 0.28 → 0.22 on 131 hours (§10). |
| `SHOWER_EPISODE_MAX_HOURS` / `SHOWER_EPISODE_CAPE_JKG` | 2 h / 10 J/kg | …or when its episode is this short, in air with at least this much energy: a shower is brief, and a short winter drizzle in stable air is not one (the Po valley's winter: no SH or TS seen, 52 hours called «Rovesci» without the energy floor, none with it; 25 J/kg costs a little summer). |
| Snow moderate / heavy | 0.2 / 0.8 cm/h | Open-Meteo's own snowfall ladder (71/73/75). |
| Sky | 20 / 50 / 80% | Open-Meteo's cloud cover buckets (clear, mainly clear, partly cloudy, overcast), applied since 26 Oct 2026 to the share of the sun's light the cloud takes, not to the share of sky it covers (rule 6). |
| `VEILED_COVER_PCT` / `VEILED_LIGHT_PCT` | 80% / 50% | «Velato» (17 Nov 2026, rule 6): a cover from which the sky has no gap (Open-Meteo's own «overcast» bucket), under cloud that takes less than half the light (where rule 6's words of sun end). Measured against the satellite: the sun dominates in 73% of those hours (§10). At 90% of cover 308 hours instead of 368, sun in 70%: the provider's step kept. |
| Layer opacity | low 1, middle 0.8, high 0.3 | What each layer takes of the light, against a low one's whole (the WMO cloud atlas: a high veil never stops the sun from casting shadows). The canvas uses the same numbers (`CloudLayers.lightTaken`). |
| Wet day | 1 mm or 3 hours | The Met Office's «wet day»; three hours keeps a long soft drizzle (§6). |
| `CLEAR_CALM_DROP_C` / `CALM_KPH` | 6 °C / 12 km/h | The morning's frost (§6): how far under the air a clear, calm night takes the ground, on the cover of three models, and the calm it needs, the fog's own. Measured against the ground MeteoSwiss observes at 5 cm (§11, «The morning's frost»): 5, 6 and 7 score the same on the winter, 6 holds the autumn in Insubria where 5 falls away, and says the frost a little less often than the ground freezes; any cap from 10 km/h scores within 0.01 of none. |
| The frost's night | 18:00–10:00 | The night the frost is said for, from the evening before to where «by morning» has always ended for the frost sentence. |

## 3. The hour

The input is the hour as a row shows it: the amounts, the probability and the provider's code
of the **interval** (Open-Meteo's next slot, «sum of the preceding hour»), and the temperature,
cloud cover, humidity and wind of the **instant** it starts, with the witnesses' visibility and
humidity for the same instant (§12). `best_match`'s own visibility is not an input since 17 Nov
2026: ICON's goes on 30 Nov 2026, and the rules are the same before and after.

The rules, in order; **the first that answers decides**:

1. **Thunderstorm**: the provider's 95/96/99, **at any chance of rain** (17 Nov 2026; «when
   probable», ≥ 20%, until then). The chance is of precipitation, not of lightning, and against
   the thunder the airports report it says nothing about a storm code: one under 20% had
   thunder within an hour 59% of the time, one at 20% or over 34% (§11, «The provider's
   hazards»). The engine neither invents a storm hour nor removes one. Over an hour with no
   measurable rain it is **1095 «Temporali possibili»**, still a hazard. 96/99 stay «heavy»,
   without hail. Known limit, measured the same day: the code is the ICON family's. Where
   `best_match` is another model the provider almost never writes it, and no hour there is a
   storm (§10); since 19 Nov 2026 the CAPE says a storm is **possible on the day** where the
   code is silent (§6, «The day's possible storm»), never in an hour.
2. **Freezing rain**: the provider's 56/57/66/67, **at any probability**, as `AlertEngine`
   always had it: ice is dangerous in any amount. In Italian it is «Pioggia che gela» and
   «Pioviggine che gela» since 26 Dec 2026 (the Aeronautica Militare's name; its «pioggia gelata»
   is ice pellets), and while it is ahead the sentences and the notification say it as a
   possibility, on its 12 hours right of 34 (§7, §11).
3. **Measurable and probable precipitation** (≥ 0.1 mm and ≥ 20% or unknown). The phase comes
   from the model's own split: snow's water = `snowfall / 0.7`, liquid = total − snow's water.
   - **Rain and snow** when both parts are measurable: **68** (under 2.5 mm/h in all) or **69**.
     A part that is heavy on its own names the hour and keeps its warning: snow ≥ 0.8 cm/h is
     heavy snow, liquid ≥ 7.6 mm/h is heavy rain.
   - **Snow** when the snow's water dominates: **snow showers** (85, heavy 86 from 0.8 cm/h)
     when `showers` ≥ half the snow's water, otherwise 71/73/75 at 0.2 and 0.8 cm/h.
   - **Rain** otherwise: **showers** (80, 81 from 2.5, 82 from 7.6 mm/h) **when the air or
     the shape says convection** (19 Nov 2026, §11, «Showers»): the hour's CAPE (the higher of
     its two ends) is **100 J/kg or more**, or its episode — the run of consecutive hours with a
     measurable, probable amount it belongs to — lasts **one or two hours** in air with **CAPE
     of 10 J/kg or more**; **at any intensity**. Otherwise drizzle (51) under 0.5 mm/h, light
     rain (61) to 2.5, rain (63) to 7.6, heavy rain (65) beyond. 53 and 55 are never produced:
     1 mm/h is light rain, not «dense drizzle». `showers` is not read for rain: it is the
     model's own scheme (ICON-D2 resolves convection and leaves it almost empty, ICON-EU
     parametrizes it), and the word changed with the day of the forecast. Without CAPE (a cache
     entry from before 19 Nov 2026) the old reading stands: the convective liquid,
     `min(showers, liquid)`, at least half. An hour judged on its own (the present) takes the
     CAPE and the episode of the row its rain falls in (§5); with none, the CAPE alone decides.
     **An episode that reaches either end of the series** — today's midnight, the horizon — has
     no known length, and the CAPE alone decides too (20 Nov 2026, the review of PR #185): a
     rain from 20:00 to 01:00 shows one hour of itself after midnight, and counted it was
     «Rovesci» in air of 10 J/kg. The archives' series are two months long, and their two ends
     do not move the measure of §11.
   - **A light shower the ensemble does not call likely is a possibility** (6 Dec 2026, §11,
     «Possible showers»): a shower under 2.5 mm/h (80) at a chance **under 60%** is **1080
     «Rovesci possibili»**. A shower is the air's, and where and when a cell passes over a point
     no model places: against the METARs of 26 European airports these hours saw rain 34% of the
     time, as often as rule 4's «Pioggia possibile» (39%), against 58% for the other showers and
     55% for a rain that is not a shower at the same chance and under 1 mm. A possibility like
     rule 4's for the hour (`WmoCode.likely`: not wet, no «it is raining», the showers' sky with
     the possible rain's lighter drops, §8), **a shower for the day** (`WmoCode.ofDay`, §6): the days these hours alone
     label «Rovesci» saw rain on 45 of 52. With no chance stated it stays a shower: there is
     nothing to read the possibility from. Snow showers are not touched: the rule was measured
     on rain, and snow's showers never were (§10). Heavier showers (81, 82) are said at any
     chance the hour is wet at.
   - **An improbable amount** (under 20%) is a trace of the model, and the hour falls to its
     sky, **except heavy snow**, which `AlertEngine` warns about at any chance: the engine
     removes a distortion, never a warning.
   **3b. In Italy (and in San Marino and the Vatican, since 1 Jan 2027), the models' votes, for the next 24 hours** (31 Dec 2026, `HourVotes`, §11 «Every hour by the votes»). The hour's own model and the witnesses, ICON-2I among them, vote with 0.1 mm or more; with fewer than three answers there is no vote and 3 stands alone.
   - **More than half have rain**: the hour rains, at any chance. Where its own model has none the amount is **one model's**, the middle one of those that have rain (the lower of two), never a mean; it goes in the day's sums, and its phase is the temperature's (rain over 1 °C).
   - **The own model has it and most do not**: a possibility, **1062 «Pioggia possibile»**, **1072 «Neve possibile»** or 1080 for a shower. Not a wet hour, and **a rain of its day** (§6), with its own amount. Never a danger: heavy rain, heavy snow, a storm and freezing rain stand.
   - A light shower under 60% stays «possible» with the majority too: that rule is the summer's, and there is no summer of today's models to read.

   **3c. From 24 to 72 hours, two of three** (31 Dec 2026, `HourVotes.farAgreed`, `farMissed`): the hour's own model, ICON-2I and IFS. Both others have rain, its own has none and the chance is 20% or more: it rains, with the **smaller** of their amounts. Its own alone has it, under 60%: a possibility, as in 3b. In every other case 3 stands,
   its floor of 20% included. Where ICON-2I did not answer (a run missed, past its 72 hours) the own model is alone.
4. **Likely, with nothing to measure** (< 0.1 mm and ≥ 60%): **1061 «Pioggia possibile»** or
   **1071 «Neve possibile»** («probabile» until 26 Oct 2026: such an hour was wet 49% of the time
   against the METARs, §11; the identifiers keep their name). The phase is the hour's own when the model gave it one (a trace
   of snow or rain, a precipitation code), else the nearest hour within 3 hours with a
   measurable amount, else snow at ≤ 1 °C. A state of **possibility**: it draws the light
   precipitation, never the full one; it is not a wet hour (`WmoCode.likely`, outside
   `isPrecipitation`), so the headline does not say «it is raining», it does not label the
   day, and it carries no millimetres.
5. **Fog where two models see it** (17 Nov 2026, §11, «Two models»). Each model votes, the
   way the ensembles of the Met Office (IMPROVER) and of NCEP decide fog from several models:
   - **each witness** (§12) whose **visibility is 1 000 m or less**: one vote;
   - **the hour's own model** when its **air is at 98% or more in a wind of 12 km/h or
     less**: one vote. Saturation in a calm is how fog is diagnosed where a model has no
     visibility, and from 30 Nov 2026 the ICON family serves none over Italy. Its own
     visibility is **not read**, before or after that day: the rule is one.

   **Two votes** make a fog. Kept where the provider's code says fog; **invented only where two
   votes persist into a neighbouring hour of the same series**, because fog is not one hour long
   (writing fog into an hour whose neighbours are clear nearly doubled the week's fog/non-fog
   transitions: 10 in the provider's series, 18 repaired hour by hour, 14 with this rule). And,
   kept or invented, only under **air the models agree is near saturation**: the mean of every
   humidity of the hour, its own model's and the witnesses', **without the highest and the
   lowest**, at **93% or more** (the committente's idea, 17 Nov 2026). The mean is a filter, not
   a vote, and never a number on screen: as an estimate of the air it is worse than the own
   model alone (§11). **One model's word never makes fog**: not its visibility (Lissone, 26 Oct
   2026: 140 m under three other models 24–28 km away; Cavenago, 17 Nov 2026: ICON-D2's 240 m
   under the witnesses' 1.4 to 18 km, the airports around in 2–7 km of haze, the next village in
   sight), not its saturated air, and not the provider's code (§11: it says fog 4 361 times for
   955 seen, 2 425 of them over air clear for five kilometres). **Freezing fog (48)** at ≤ 0 °C,
   the fog that deposits rime. Precipitation comes before fog: in rain, low visibility is the
   rain.
6. **Sky** from the **share of the sun's light the cloud takes** (`CloudLayers.lightTaken`:
   each layer by its opacity, low 1, middle 0.8, high 0.3, combined at random and never more
   than the total), on the 20/50/80 buckets, not from the code. Until 26 Oct 2026 it was the
   total cover, and 90% of high veil read «overcast» under a sun casting shadows: against the
   satellite, the total called 55% of 4 380 daylight hours right and said overcast under a
   visible sun in 17.5% of them; the light calls 66% right and does it in 5.8% (§11). The sky
   drawn at the top of the page reads the same formula for its clouds' light, and the cloud
   tile names the layer, so the word, the picture and the number say the same thing. With no
   layers it is the total.

   **The cloud it reads is three models'** (22 Nov 2026, Fase 18.3, `ModelMean`): the total and
   the three layers of every hour, and of the current block, are the mean of `best_match`'s and
   of the two global witnesses' (ECMWF IFS 9 km, the Met Office's 10 km), at equal weight, from
   the first hour. A model counts only with all four numbers, a witness that is `best_match`
   itself only once (§12), and KNMI's and DMI's cloud is not in it (they run two and a half days,
   over Europe only). The mean is made before anything reads the cloud, so the state, the sky
   drawn, the ribbon, the cloud tile and the Sky's verdict read one cloud. Why: over Europe
   `best_match` is the ICON family, the furthest of the models measured from the satellite, and
   it says «no sun» twice as often as it happens. Against the satellite on the daylight hours
   of the first day (§11, «The sky of three models»): in the summer of 2026, 25 489 hours, right
   in 83.6% against 76.5% (Heidke 0.33 → 0.44), the Po valley 79% → 88% and elsewhere 75% →
   82%, «no sun» under a visible sun in 0.6% of the hours against 3.3%; in October 78% against
   66%. It is not «take another model's cloud»: the mean beats IFS alone (83%, 0.37) and UKMO
   alone. The fog (rule 5) does not read it: each model votes with its own numbers.

   **A covered sky that keeps its sun is «Velato»** (1003, 17 Nov 2026): a cover of **80% or
   more** whose cloud takes **less than half** of the light. The light alone had called it
   «Sereno» or «Quasi sereno», true about the sun and not about the sky, which had no gap in
   it: against the satellite (`tools/analyze_against_metar.py --veiled`, §10) those hours are
   7.6% of the daylight (5.5% in the Po valley), the sun dominates in 73% of them, some sun in
   23%, none in 4%, and their median clearness is 0.86, against 0.97 under a cover below 50%
   and 0.77 for the covered hours that say «Nuvoloso». Day and night: the state reads the
   cloud, and at night the stars are behind the same veil. Without layers the light is the
   cover, never under half at 80%: no veil is read without them. On the ladder of skies
   (`WmoCode.severity`, which breaks the day's ties) it sits between
   «Quasi sereno» and «Nuvoloso», because under it the sun is there more often than under the
   covered hours called «Nuvoloso» (73% against 58%). On the cloud of three models (above) it is
   rarer in summer, 5.6% of the daylight hours of 2026 against 8.3% on `best_match`'s cloud, the
   sun dominating in 69% of them against 72%; about as frequent in October, 7.6% against 7.2%,
   the sun dominating in 73% of both.

## 4. Missing inputs

Every input may be missing: an older cache entry, a model that does not carry it. A missing
input **switches off only the rule that needs it**, and that part of the decision falls back
on the provider's code, as the app did before the engine:

- no amount: the provider's precipitation code stands;
- no `snowfall`: the phase comes from the provider's code (snow or rain), else from the
  temperature at 1 °C;
- no CAPE: whether a rain is a shower is read as before 19 Nov 2026, from `showers`; no
  `showers` either: the provider's shower codes (80-82, 85-86) say whether the hour is
  convective, as they do for snow with no `showers`;
- fog (rule 5) has **no fallback**: whatever is missing, fewer than two votes is no fog. No
  witnesses (the request failed, a cache entry from before them, a place outside KNMI's and
  DMI's domain from the fourth day on, where two remain) leaves one vote at most: no fog, one
  model's word. Witnesses written on another offset than the forecast's are no witnesses
  either (5 Dec 2026): the provider writes each response on the offset in force when its
  request landed, so two requests either side of a clock change give the same labels to hours
  an hour apart, and a vote on the wrong row is worse than none. The same holds for the mean
  of the sky below. A model with no visibility, no humidity or no wind does not vote; no humidity
  anywhere leaves the mean nothing to read, and no fog. The provider's code never makes fog
  alone (27 Oct 2026; until then its verdict stood where the visibility was missing, the rule §11
  found worst of every one tried). `best_match`'s visibility missing, or a witness's copy,
  changes nothing: it is not read;
- no cloud cover: the provider's sky stands, else overcast; no layers: the sky is the total's;
- no witnesses (the request failed, a cache entry from before 22 Nov 2026 without their layers),
  or a witness without one of its four cloud numbers: that witness is not in the mean, and with
  neither the sky is `best_match`'s alone, as it was until that day; an hour whose own model
  lacks one of the four keeps its own cloud;
- no CAPE (a cache entry from before 19 Nov 2026, a model without it): the day's possible storm
  is not read, and says nothing rather than «no storm» (§6); an hour without it does not vote;
- no probability: the hour counts as probable (the probability is model-dependent and nullable
  all the way to the screen).

## 5. The present and the quarter of an hour

- **The radar first, in Italy** (and in San Marino and the Vatican, since 31 Dec 2026, their witnesses' rain asked for since 1 Jan 2027) (27 Dec 2026, `RadarNow`; measured in §11, «Raining now»). Whether something falls now is
  the Protezione Civile's radar's to say where it sees the place, in an image 25 minutes old at most: it does when the heaviest of the 5 km around it is 2.5 mm/h or
  more, it does not under 0.1. **From 0.5 to 2.5, the app's light rain, it does if at least two of the models have 0.1 mm in the hour** (1 Jan 2027, §11, «A light rain on the radar»):
  the radar measures the water where its beam is, and under it a light rain can dry up before the ground. Where fewer than three models answered the radar is enough, as it was. **Between 0.1 and 0.5 half of the models decide** (31 Dec 2026, §11, «The models' votes on the rain of now»): it rains
  when at least half of them, the hour's own and the witnesses with ICON-2I, have 0.1 mm in the hour, and its state is a drizzle; with no witness it is dry, as it was. A rain the block did not have takes its strength
  from the place's own square (0.5 mm/h at least) and its phase from the temperature; a rain the radar does not see leaves the sky of the
  cloud. Where the two agree the block keeps its state, and **a thunderstorm or a freezing rain of the block is not taken
  away**: the bar was measured on whether something falls, and a freezing drizzle is what a radar hears least. Only the now, on Today and
  on the widgets, which read the same look: no hour, no day, no notification. When the Protezione Civile's service does not answer the same image is read from
  the files of its site (29 Dec 2026, `RadarTiles`), whose steps of 0.4 mm/h put the bar at 0.59 (§11). Quarters that are dry under a rain only the radar has are not «about to stop», and the
  sentence says the fact with no end to it.
- **In the rest of Europe the radar adds a rain and never takes one away** (31 Dec 2026, the committente; `RadarNow`, measured in §11, «The European radar outside Italy»). Where EUMETNET OPERA's image, half an hour old at most, has
  0.5 mm/h or more in the six kilometres around the place, on more than a lone square, it rains, with the strength of the place's own square and the phase of its temperature, on the now, its hour and the widgets. A rain of the block that the radar
  does not see stands: its silence is «under the noise», and something falls 54% of those times. Where the two agree on a rain the hour's row becomes wet with them, if it was not (1 Jan 2027). Between 0.1 and 0.5 it decides nothing, and there are no votes.
- **In Italy with no radar, the models' votes** (31 Dec 2026, `RadarNow.byModels`): the image missing, old or blind, it rains when **more than half** of the models say so, three at the least, the block with
  its own quarter and its hour's chance, the witnesses with the hour; and a rain of the block that most do not have is not falling. How hard is one model's amount, the middle one of those that have rain: never
  a mean. A storm, a possible storm or a freezing rain of the block is not touched. Nobody has seen it, so the sentence says «Possibile pioggia in questo momento». Outside Italy the block speaks, as before.
- **The hour under way follows the now** (31 Dec 2026, `RadarNow.withHour`, §11 «The top and the hour under way»), where the radar or the votes have spoken, both ways: the ribbon, today's row and its first hour are drawn from the row. Its state alone: the amount and the chance stay the forecast's. A danger of the hour is not
  taken away, and the hours after it are the forecast's. The notifications read neither the radar nor the votes.
- **The current block** passes through the same engine. Its amounts cover 15 minutes
  (`interval` 900) and are brought to the hour before the thresholds, with **the probability
  of the hour its quarter falls in** (17 Nov 2026), as every quarter of the next two hours has
  its own hour's: until then it took the hour under way's, which in the first quarter of every
  hour is the next one (Cavenago di Brianza, 13:12: the block 12:45-13:00, 0.4 mm/h in an hour
  at 38%, read with 13-14's 5% and called «Coperto» over drizzle). The chance stated to an
  alert (`current.precipitation.chancePct`) stays the hour under way's. It never says «likely»
  (`likely = false`: it describes now). **Its fog follows its row** (26 Oct 2026): the block
  may invent fog only where the series does, in the row it falls in (`fogPersists` on the
  rows' votes at that row and its neighbours); its own votes are the row's witnesses and its
  own model's, from the block's own humidity and wind, and its mean humidity is the block's
  with the row's witnesses' (rule 5, 17 Nov 2026). Its numbers are the model's, interpolated
  like the rows', not an observation: until 26 Oct 2026 the block invented fog from its own
  visibility alone, and Lissone at 09:45 read «Nebbia» on 380 m under
  code 3, in a model fog one hour long (4 km at 08:00, 140 m at 09:00, 1.2 km at 10:00), with
  «Coperto» in the strip below and a part-sunny sky with excellent visibility on the spot. It
  can say «Temporali possibili»: the storm warning is the present's. **Its showers follow its
  row too** (19 Nov 2026, rule 3): the row's CAPE and the row's episode, so the hero never says
  «Rovesci» over a cell that says «Pioggia»; the block has no CAPE of its own and, alone, no
  episode. The row is the one whose hour the block's rain falls in, the hour its amount and its
  chance come from: in the first quarter of an hour, the hour ending (20 Nov 2026, the review of
  PR #185: at 13:00 the block 12:45–13:00 was read with 13–14's air and episode, and a shower
  that stopped at 13:00 was «Pioggia» for a quarter of an hour after «Rovesci»). Its fog keeps
  the row of the hour the block's label falls in: fog is an instant's, not an interval's. **What the series decides about the row is counted once** (19 Nov 2026,
  `WeatherReportMapper.seriesOf`): the fog's persistence and the rain's episode are written into
  each row on the series the strip is drawn from, the hours that exist (a missing hour's
  neighbours are each other's, as the series has had it since 19 Oct 2026), and the block reads
  them off its row. Until then it counted both again on the rows with their holes, where a
  missing hour ends a run, and next to an hour the provider left without a code and a cloud it
  could say «Rovesci» over «Pioggia», or «Coperto» under a cell saying «Nebbia». **Its possible
  shower is the row's too** (6 Dec 2026, rule 3): a light shower at the block's rate in an hour
  under 60% is «Rovesci possibili», as the cell under it. **«Ora» is the model**, and the page says so only where it is an estimate: as every
  app of its kind, with the source and the hour in the foot of the page (measured in the review
  of 19 Nov 2026, and left so).
- **Where the quarter is the hour cut in four, the block reads the hour's amounts** (17 Nov
  2026, `WeatherReportMapper.cutInFour`). `best_match` has a computed quarter where it is
  ICON-D2 or HRRR (`NowcastCoverage`); everywhere else Open-Meteo serves the hour's amount spread evenly over four quarters, each
  rounded to 0.1 mm, and the block is one of them: an hour of 0.1 mm is four quarters of 0.0,
  and the hero said the sky over a cell that said drizzle. Measured that day on 24 cities
  outside the two models, a week each: **184 of the 819 hours the engine calls wet (22%)**
  carry exactly 0.1 mm; seen live at Singapore and Bogotá, the block at 0.0 inside an hour of
  0.1 mm at 47% and 39%. In Italy it is everything south of ICON-D2's data: Rome, Naples and
  Bari had every wet hour flat. The rule is read off the series, not off a table: the request
  asks for the three quarters before the block's (`past_minutely_15`), so the four quarters of
  its hour are always there; **all four equal, and no nowcast at the place**, and the state
  takes the precipitation, snowfall and showers of that hour, the numbers the strip reads,
  with the same chance. A model that computes the quarter gives a wet hour a shape (Milan,
  Bergamo, Brescia, Bologna, Parma, Novara: none of their wet hours flat in three days) and
  the block keeps its own quarter, «the hero decides whether it rains now».
  So does a place with a nowcast whatever its quarters: the section's sentences are written
  against the block's own quarter, and a wet hero over quarters that all round to nothing
  would be «the rain stops in a moment» for an hour. The amount printed for the last quarter
  stays the block's own.
- **A quarter of an hour** (the next-two-hours section, `NowcastEngine`) is the engine's state
  on the quarter as an hourly rate (× 4), with **the probability of its hour**: a quarter in an
  hour under 20% is a trace, as the hour is, so the section and the hour icons say the same
  thing. Freezing rain, which the amounts do not show, takes its hour's state in the measurable
  quarters only, and so does **a possible shower** (6 Dec 2026): an hour whose shower the app
  does not place holds no quarter that places it, so the section draws no rain in it, as the
  strip draws none (on 6 Dec 2026 the quarters ICON-D2 computes wet inside such hours, the
  shower read from the model's `showers` for want of CAPE in that file, saw rain at the Po
  valley's airports about one time in five; the file was not kept). **Whether it is falling now is the hero's** (17 Nov 2026): the current block
  is the quarter just ended, the section starts with the one under way, and when they disagree
  the hero decides. A wet hero over dry quarters is rain about to stop («La pioggia potrebbe
  smettere entro un'ora»; «… smette a momenti» from 17 Oct to 13 Dec 2026); a dry hero over a
  wet quarter is rain about to start («Possibile pioggia debole entro un'ora», «dalle 12:30 alle 13:00»),
  never rain that is already falling and stops: at Cavenago di Brianza at 12:32 the page said
  «Coperto» over «La pioggia smette tra circa 30 minuti». **The sentence says the quarters to the
  hour** (13 Dec 2026): on the archive's quarters at 13 airports inside ICON-D2's grid, three
  seasons, read every half hour seven minutes into a quarter, the first wet quarter said against
  the reports' onset was right within 15 minutes 46% of the time, within 30 58%, within 60 72%
  (2 559 starts; the Po valley 31–50% within 15); an end within 60 minutes 64% (2 125), and one
  time in four the rain was still falling three hours on. A start under an hour away is «entro
  un'ora» (66–68%), one further the clock's hour nearest its quarter (68%), a stop «potrebbe
  smettere» by the same hours, and no length in minutes is said
  (`tools/analyze_against_metar.py --nowcast-timing`). **A start is a possibility too** (14 Dec
  2026, the review of PR #230): the 66–68% counts «entro un'ora» right when the onset the
  half-hourly reports saw *may* lie inside the hour; counted on a report with something falling
  inside it (the same report's «visto» columns) it is 59% under ten minutes away, 57% at 10–30,
  48% at 30–60, and in the Po valley 57–59% the first way and 49%, 49%, 40% the second, with
  nothing falling in three hours 27–32% of the times (20–22% everywhere). Under two in three
  where the reader lives, and the end, at 64%, already said «potrebbe»: so «Possibile pioggia
  debole entro un'ora», «Possibile neve moderata verso le 16:00», with no «almeno fino alle…»
  after it, which gave a certain length to a rain that may not come. Rain already falling keeps
  its «almeno fino alle 16:00».

## 6. The day

The day's state comes from its own hours' states, not from `daily.weather_code`, which is the
`max()` of 24 codes («the most severe condition») and picks the least representative hour
there is: one 3 am fog code labelled a clear August day «Foggy», one night CAPE spike a week of
thunderstorms. Three steps, in order:

1. **A hazard claims the day** (freezing anything, the heavy grades, every thunderstorm),
   whatever else falls, at night too: scoping it to daylight turned 8 night thunderstorms out
   of 56 days into «Overcast». The test is `AlertEngine.severeBucket`'s: a downpour under 20%
   is dropped entirely, millimetres included; a storm, like ice and heavy snow, at any chance
   (17 Nov 2026, §11: until then the storm had the downpour's floor, and in the Po valley it
   took 39 storm days of 109 off the week, 33 of them with a storm).
2. **Rain that is really there labels the day**: the wet hours have to reach **1 mm** over the
   day or last **3 hours**; one hour of 0.1 mm at 1% used to print «Drizzle» over a whole day.
   Measured on 161 days: the pair moves 5 days out of 73, all of them one or two hours of
   0.0-0.4 mm; the weakest day it keeps is six hours and 0.6 mm, a day you take a jacket for.
   The phase that brought more water names the day; the heaviest intensity inside it picks the
   word (by `WmoCode.severity`, never by the WMO number, which is not an order of severity).
   **Each hour speaks as it does of its day** (`WmoCode.ofDay`, 6 Dec 2026): a possible shower
   (1080) is a shower (80) here, and in the day's amounts, its hours, its snow line and whether
   the day is dry. The model places a shower in its day far better than in its hour: the days
   that these hours alone label «Rovesci» saw rain on 45 of 52 (§11, «Possible showers»), their
   hours one time in three. Such a day wears «Rovesci» and its sentence says «rovesci possibili»
   with the parts of the day they may come in: the day's shower, the hours' window.
3. **Otherwise the daylight's sky**: the most frequent sky of the daylight hours, **ties to the
   lighter one** by `WmoCode.severity` (23 Nov 2026; to the heavier from 17 Nov 2026, by the
   number until then, which was the ladder only while the skies were 0–3: the veil's 1003 would
   have won every tie, fog's too). Fog keeps its tie, a warning before a sky. Measured against
   the satellite on the days that tie (`analyze_against_metar.py --sky-ties`, «giorno», the first
   day's daylight with the sun above 15°): the satellite sees the look of the lighter sky in 73.6%
   of their hours against 58.0% for the heavier (summer 2026, 141 days), 72.6% against 57.1%
   (October, 74 days); the open day's sentence takes this word when its sky is one stretch, so
   the two tie the same way. A precipitation hour that did not earn the day votes with the sky
   of its own cloud cover.

Dates the hourly run does not reach keep the provider's code; a day with nothing to read has no
row. The three steps live in `DayLabel` (`core/domain`) since 23 Nov 2026, read by the mapper on
the provider's slots and by Today on the rest of today (below): one rule, not two copies.

**Today's row is the rest of the day** (committente, 23 Nov 2026, `RestOfDay`). Its icon, its
word, its chance and the facts it opens on (the rain and the hours it falls over, the snow, the
snow line, the gusts, the UV) are the three steps above read on the hours still ahead, the ones
its ribbon draws, when the page is looked at; its high and low stay the whole day's, because its
bar wears «now» on that range. Paris, 23 Nov 2026 at 09:30: 1.2 mm between midnight and six, then
sun; the row said «Pioggia» over a ribbon of sun. The report's day stays the provider's whole day:
the reader's rules and the summaries read that one.

**The icon of a row is the day from six on** (26 Dec 2026, the committente; `RestOfDay.icon`,
`WeekDay.icon`): the three steps above on the hours that start from six to midnight, out of the ones
the row's strip shows. A day starts at midnight and Chiaro draws one icon for it, where a service with
a day and a night icon puts the small hours in the night's: one hour of freezing drizzle at 00:00 was
the icon of a Sunday of fog and cloud. It holds for every state, the dangers too: a storm said only
for the hours before six was heard from six on 6 times in 50, against 113 in 173. **The drawing
alone**, in the week, on the widgets and to a screen reader: the day's state keeps its night, and with
it what the sentence, the next rain, the amounts, the summaries and the reader's rules read. The
night is the sentence's first clause. Measured in §11, «The icon from six on».

**The chance beside it is of the same hours** (26 Dec 2026, the committente, `RestOfDay.chancePct`): the
highest from six on. For a few hours that day it stayed the whole day's, the night's only mark on the
closed row, and a sun wore «90%»: of 382 days ahead whose icon was a sky and whose chance was a half
or more, 139 took it from the hours before six alone. The day's own chance keeps its night, for the
summaries and the rules.

**The near day's chance** (27 Dec 2026, the committente, `RestOfDay.chancePct`, `near`): a day can get
wet in any of its hours, so the highest of them is the least the day can be, and printed as the day's it
said 20–40% of days that saw rain one time in two. On **today's and tomorrow's** row, where one of those
hours is wet by rule 3 (0.1 mm or more at 20% or more, the same hour), the chance is **halfway between
the highest hour and 100**: the ensemble has one vote, the model that rains the other. Never under the
highest hour, so the row never says less than its own strip. With no such hour, and from the third day,
it is the highest hour as before: the model's own wet hour is as right about tomorrow as about today,
and much less from there (§11, «The day's chance»). The row alone: the hours, the icon, the
notifications, the summaries and the reader's rules keep the provider's numbers.

**Today's row draws the icon's night** once every hour it reads is dark
(`WeekDay.night`), in the week and on the widgets: until then a clear evening wore a sun, on 853 of the
1 462 evenings already dark at 18:20.

**The day's possible storm** (Fase 17.4, 19 Nov 2026, `PossibleStorm`): beside its state, a day
carries the parts of it (night to 6, morning to 12, afternoon to 18, evening to midnight, on the
place's clock: `DayPart`, the parts the open day's sentence names) in which **an hour has CAPE of
500 J/kg or more** (the higher of the hour's two ends) **over a measurable amount at a chance of
20% or more, or none** (rule 3's «measurable and probable»), **only where no hour of the day is
a storm** (rule 1) **and the day's label is not one**. Where the code is, the code speaks. The
hours are the day's rows, the ones that start on it, each with its slot after (the label reads
the provider's slots, an hour apart at the day's edge: both are asked, so a day never says a
storm is possible beside an icon or a strip that says there is one).

- **A possibility, never a state.** It is no hour's icon or word, not the day's label, not a
  hazard (`SevereBucket`), no notification of its own, and no reader's rule reads it: by the
  hour it names it is right one time in ten (§10), by the day one time in two, as «Pioggia
  possibile» is by the hour. Measured against the airports' thunder (§11): with the code alone
  the app names 32% of the storm days, right 64% of the time (CSI 0.27); with this beside it,
  66%, right 57% (0.44). When the day is right, the storm falls in a part it names 91% of the
  time.
- **500 J/kg sits on the plateau**: 300 scores the same by the day and is right less often in
  Europe, 1 000 scores lower everywhere.
- **Empty and null are two answers**: empty when nothing is possible beyond what the hours say
  (dry, stable, or the code speaks); null when no hour of the day carries CAPE (a cache entry
  from before it was asked for, a model without it), where «no storm» would be a forecast
  nobody made.

How the screens say it is §7's.

**The morning's frost** (Fase 19.2, 1–2 Dec 2026, `MorningFrost`): a night, from 18:00 the
evening before to 10:00, **freezes the ground** — the grass, the roofs, the cars — when in some hour
**the air at 2 m less 6 °C of clear, calm sky is at 0 °C or less**:
`t − 6 × (1 − cover/100) × calm ≤ 0`, calm being a wind of 12 km/h or less (the fog's own calm,
`FOG_CALM_KPH`), the cover the hour's as the app has it, the mean of three models (rule 6).

- **A statement about a night, never a state.** No hour's icon or word, not the day's label, not
  a hazard. Its first frosty hour is when the glass whitens; the night's coldest air says whether
  the air itself freezes, the «Gelo» the app always said (in the morning, «Gelo stamattina» since
  12 Dec 2026, §7). A freezing air is always a frosty night,
  at any sky and in any wind: the drop only adds nights to it.
- **Why**: until 19.2 the app's only answer to «will I have to scrape the windscreen?» was the air
  at 0 °C, which a clear, calm night beats by several degrees: the ground radiates its heat to a
  cloudless sky and, with no wind to mix the air, freezes under +3 °C. At the edge of the Po plain
  the air at 0 °C saw one frozen night in four in the winter and one in eight in the autumn; this
  rule two in three and one in two (§11).
- **By day the drop is not the sky's**: the rules' `next_Nh.frost` reads the rule at night and the
  air alone by day (`MorningFrost.frosty`): a clear, calm afternoon at +3 °C is not a frosty one.
- **No humidity, no surface of the model**: a condition on the dew point never scored, and the
  model's own surface temperature (`soil_temperature_0cm`) scored under the rule and would cost a
  tenth of a call (§11). The rule reads what the app already asks for.

How the screens say it is §7's.

## 7. How the screens use the states

- **The probability is printed from 20%** (`PROBABLE_PCT`), the floor under which the app never
  calls an hour wet: in the hour strip, the open day's strip and the week (there, of the hours from six
  on, as the icon: §6). Under it the cell
  stays empty; the spoken description still says the figure.
- **Wet means the engine's state** wherever a surface asks whether an hour is wet (the
  daylight ribbon, the sky's rain and snow, the next-two-hours section): no surface keeps its
  own threshold. A surface that asks it of a **day** reads the hour as it speaks of its day
  (`WmoCode.fallsInDay`, 6 Dec 2026): the day's label, its amounts and their hours, its snow
  line, and the hero's «dry for N days», for which a possible shower is a shower.
- **«X mm in N ore» is the model's, both numbers** (17 Nov 2026,
  `WeatherReportMapper.precipHours`). Beside a day's millimetres the page says over how many
  hours they fall: the hours of the day the model gives an amount to, the hours that total is
  the sum of. It is Open-Meteo's `precipitation_hours`, counted by the app from the hourly
  series it already has and not asked for: equal to it on 616 city-days of 616 (20 cities of
  the north of Italy and 24 elsewhere, a week back and a week ahead). The states decide one
  thing, whether the hours are said at all: on a day with no wet hour the note is not written
  and the millimetres stand alone (12 of the 141 days with a line of rain in the north, 9 of
  179 elsewhere; Turin's 22 Nov, 2.4 mm over nine hours all under 20%, printed «2.4 mm in 9
  hours» over a strip with no rain in it).

  It is not the count of the hours the strip draws wet, which was tried that day and
  withdrawn at the committente's review. That count agrees with the strip, and beside the
  day's total it states a rate the day does not have: on the same days the sentence gave a
  rate above the day's heaviest hour on 7 of 129 notes in the north and 8 of 170 elsewhere
  (Cuneo, 10 Nov: 10.0 mm over six hours, two of them wet, «10 mm in 2 hours» with no hour
  over 3.1 mm). Summing the millimetres of the wet hours alone would keep the sentence whole
  and change the day's rain on half the days that have any (71 of 141, 78 of 179): a number
  is never the app's. What is left, and said here: the count is the model's and the strip's
  wet cells are the app's, and they are two hours or more apart on 16 of 129 notes in the
  north and 26 of 170 elsewhere.
- **What the amount means is the states', not the sum's** (5 Dec 2026, the committente;
  `DayAmounts`, `DailyForecast.fallHours`). The line under a day's millimetres or centimetres
  (the open day's facts, Today's rain and snow tiles) is a verdict on the day, and the day is
  the app's reading. The amount itself stays the model's sum. Why: Cavenago di Brianza,
  Friday 11 Dec 2026 seen six days ahead, «15 mm di pioggia — Giornata bagnata: vestiti di
  conseguenza» under a sky icon, «Nuvoloso tutto il giorno», and a strip with no drop and no
  chance printed: every hour of the day was under 20%. The rule is the open day's sentence's
  (above), by what falls, on the hours the label and the sums are read from (the provider's
  slots; today's row, the hours ahead):

  | The day's hours | The rain's line | The snow's line |
  |---|---|---|
  | The label says something falls (precipitation or a hazard) and hours of this kind fall | by the amount, as before | by the amount, as before |
  | The label is a sky, some hours of this kind fall | «Poco probabile: al più qualche goccia» | «Poco probabile: al più qualche fiocco» |
  | No hour of this kind falls | «Poco probabile: ricontrolla più avanti» | the same |

  Only from the band that asks something of the reader: under 2 mm the rain's line is «Qualche
  goccia, niente di serio» and under 1 cm the snow's «Una spolverata», which a day the states
  call dry does not contradict, and they stay. A day whose hours have no state (a date the hourly
  run does not reach) speaks as before. The details grid's highlight follows the line: an amount
  said «unlikely» is not the tile to notice. How often, in the two recordings of 26 cities (25
  Sep and 1 Oct 2026, 364 days, the engine's floor applied to the hours): of the 118 days with a
  line of rain, 20 have no wet hour, 6 of them from 2 mm (Miami, 25 Sep: 17.5 mm, the day's
  highest chance 15%; Bari, 7 Oct: 8.4 mm, 13%).

  The idea «Neve domani» reads the same floor (5 Dec 2026): `tomorrow.snow_cm` ≥ 5 **and**
  `tomorrow.precip_pct` ≥ 20, so that five centimetres no hour draws do not ring over a row
  without snow. A heavy-snow hour, drawn at any chance (rule 3), is «Maltempo»'s to say. The
  reader's own rules on `today/tomorrow.precip_mm` and `snow_cm` keep reading the model's sums:
  a number in a rule is the number the reader chose.
- **The open day's sentence reads the same states** (31 Oct 2026, `OpenDaySentence`; the night
  first since 26 Dec 2026, DESIGN §8.5b; **a danger is said of its own parts and no other** since
  the same day, where past two clauses its word took every part something fell in, 44 of the 304
  clauses of a danger; «on and off» is of a clause that is): the sky
  of a part of the day is step 3 of §6 on that part's hours (the daylight's in the morning and
  the afternoon, all of them in the evening), the stretches by look (sun, with the veil; sun and
  cloud; grey; fog), and a sky that holds all day takes the label's word. **Two looks that tie go
  to the lighter** (23 Nov 2026; the heavier until then, as the label's tie goes): two hours of
  sun and cloud and two grey ones said «Overcast» over a morning whose strip showed the sun.
  Measured on the first day's daylight against the satellite (`analyze_against_metar.py
  --sky-ties`, the parts that tie, 4% of them): the look said is the one the satellite sees in
  60.5% of the hours with the lighter against 25.6% with the heavier (summer 2026, 191 parts),
  46.8% against 32.9% (October, 75 parts); the lighter says «sun» under a mostly grey sky in 15
  and 12 parts, where the heavier said «grey» under a mostly sunny one in 18 and 11. Fog still
  wins its tie (not measured; a warning before a sky). Within a look the word's tie still goes
  to the heavier; what falls is the wet hours' own states, the ribbon's marks, and
  a wet hour under a label that is a sky (it did not earn the day) is said lighter, «qualche
  goccia», so the sentence never names rain under an icon that does not. A label that says
  something falls with no wet hour on the row (the label reads the provider's slots, the row its
  own hours) draws no sentence. **From six on the register is the icon's** (26 Dec 2026, the committente):
  a day that only its night made wet says the night's rain in its word and the day's as «qualche goccia»,
  where the night lent its register and a cloud stood over «rovesci nel pomeriggio» (24 of 4 216 days
  ahead). **What the icon draws opens the sentence** (26 Dec 2026, the committente;
  `OpenDaySentence.Sentence.lead`): under an icon that falls, what falls first and then the sky of the
  parts it does not fall in, «Pioggia in serata, prima quasi sereno», «Pioggia al mattino, poi nuvoloso»,
  «Pioggia nel pomeriggio, per il resto sereno»; under an icon that is a sky, the sky first as before.
  Three clauses at the most, and the sky gives way: a stretch something falls all over, then the
  shorter, a fog last (§11, «The sentences after the review»).
- **A fact or a possibility: six times in ten** (27 Dec 2026, the committente). A sentence states what
  is on the way when it is right six times in ten or more, rule 4's own bar and the US National
  Weather Service's «likely»; under it the sentence says «possibile». One bar for every word, where
  each had been decided on its own, and the fog alone was left stating what comes less than half the time:

  | What a sentence says is coming | Right | Said as |
  |---|---:|---|
  | The umbrella / a few drops, around the hour named | 94% / 81% | a fact |
  | A freezing morning, a frosty night's air | 96% and more | a fact |
  | **Fog that has not begun, on the hero, in the part of the day named** | **42%** (305 of 730) | **possible** |
  | **Fog of an evening / of a morning, on the open day** | **48% / 63%** | **possible** |
  | A storm on the way, within an hour | 44% | possible |
  | Freezing rain, within an hour | 47% | possible |
  | The next two hours' rain, where the reader lives | 40–49% | possible |
  | A light shower under 60%, a likely hour with nothing measurable (a state's own word) | 34%, 39% | possible |

  The fog's rows are `analyze_against_metar.py --fog-ahead`, 26 airports, the first day of every run: the
  best case. **The morning's 63% is over the bar and says «possibile» all the same**: it counts the fogs the
  night has already made, one that begins in the morning is seen 37% of the time, and the hero says that fog
  on the same page. **A fact stay** the fog the page is in (today's row in a morning of fog) and a day that is
  fog from end to end, the icon's word. The morning's frost keeps its certainty: «gelo al mattino con possibile
  nebbia», never «nebbia gelata», which would make the frost a possibility.

  **Not under the bar's rule**: the hours of the strip and their icons, which draw the model's hour (a fog
  there is right 41% of the time); the gale, a fact by its measure (§11, «The gales»); the next rain
  named five days out or more in the Po valley, where a day of rain is right 51–59% of the time (62% and more
  over all 26 airports).
- **The day's possible storm is said, never drawn** (Fase 17.5, 19 Nov 2026; §6): «Possibile
  qualche temporale nel pomeriggio» («A chance of thunderstorms in the afternoon»), its parts
  as the open day's sentence says a fall's. Where: a fact row of the open day with «Tieni
  d'occhio il cielo» under it, the open day's sentence as its last clause, a rung of Today's
  sentence after the umbrella and before the heat, a line of the morning summary (when its
  sentence did not say it) and of the evening one (tomorrow's). Never: an hour's icon or word,
  the day's icon, a notification of its own, «Maltempo», the reader's rules. Never the word of
  1095, «Temporali possibili», which is an hour the provider codes a storm. **Today says only
  the parts whose hours are not over** (`PossibleStorm.ahead`, the rule re-read on the rows
  from the hour under way): the day's field cut where the clock stands would keep an afternoon
  whose unstable hour has gone. Since 23 Nov 2026 the rest of the day decides, as Today's row
  does: a storm that came in the night emptied the day's field (the code spoke) and kept the
  afternoon's possibility unsaid; now only a day with no CAPE, or a storm hour still ahead,
  says nothing. **The part up to the third day**, as the falls (`OpenDaySentence.
  TIMED_UNTIL_LEAD`); the part was measured on the first day only (§11: in a part named on 91%
  of the days a storm comes), and from the fourth the clause has no when. Over all four parts no
  when either: «tutto il giorno» would read as a storm all day.
- **The morning's frost is said in the quiet evening's sentence** (Fase 19.3, 1–2 Dec 2026,
  committente; §6). Where the air itself freezes, Today's sentence keeps its frost rung, **with
  the fog on the way, what comes first first** since 12 Dec 2026 (committente): a fog that comes by
  the hour the air starts to freeze is said before the frost, and a freezing fog, which says the
  frost too («Nebbia gelata verso le 23:00», the engine's code 48), by the night's coldest hour; a
  fog that comes later, as one at six in the evening over a frost of the morning at eight, leaves
  the frost the line. Fog is what tonight's drive meets and nothing else on the page says it, where
  the frost has the hero's «Stanotte», tomorrow's row and the evening summary: in the Po valley the
  frost covered fog on one frosty evening in five (`tools/analyze_against_metar.py
  --frost-ladder`, winter 2025-26: 18 of 98 at 20:30, the fog seen 12 times), and 16 of those 18
  are said first now.
  Tomorrow's umbrella stays under the frost: the evening is when the frost is acted on, and the
  umbrella is the morning's first rung the next day, besides tomorrow's row and the summary's line
  (since 9 Dec 2026, committente: the night ahead only from the day's peak and midday, «Gelo
  stanotte, minima… verso le…» for a low by the hour after the dawn, the night the hero's «Stanotte»
  counts (10 Dec 2026, `Tonight.inNight`), «Gelo, più intenso verso le…» in the night the
  reader is in, and «Gelo domattina, minima… verso le…» for a front's low later in the morning
  (10 Dec 2026: the hour is the low's, and every form now says so, where «Gelo verso le…» read
  as the hour the frost starts); `HeadlineEngine`). **Since 13 Dec 2026 no form says the low's
  hour** (the committente, on `analyze_against_metar.py --sentence-plan`, part 7: a day ahead the
  hour of a frosty night's low is right within one 26% of the time in the Po valley, and the
  airport is within 1 °C of its low at the hour said 50% of the time there): «Gelo stanotte,
  minima −2°», «Gelo stanotte» once the hero prints the low, «Gelo domattina, minima −1°», and in
  the night the reader is in «Gelo stamattina»; the evening summary's night line says «Stanotte
  minima −4° · Gelo: …». The day's peak is the first
  hour left that prints the whole day's high, the hours gone included (10 Dec 2026): an evening
  hour warmer than now does not put the day ahead again. Where the air does not freeze and the ground does, the frost is no rung of
  the ladder: it is **the second half of the quiet day's sentence, past the day's peak**, in
  tomorrow's range's place, which only repeated the week's first row: «Asciutto per i prossimi 7
  giorni, brina stanotte» («…, ground frost tonight»: «Frost» alone is the air's), also once
  it is on the ground: «brina adesso», the form of 2 Dec 2026, left on 10 Dec 2026 (committente),
  because hour by hour the grass was at zero or less 61 to 76 times in a hundred in Insubria and
  39 to 51 on the plateau, and the night is what the rule is measured on. By day the peak keeps its place, and anything the ladder says
  (the fog, the wind, the rain of today and tomorrow) comes first. **In the morning the frost is on**
  (10 Dec 2026, committente), from midnight to the night's last frosty hour, it is the sentence's
  **first half**, in the dry spell's place. The second half is how the day changes, «Brina
  stamattina, quasi sereno dal pomeriggio», and the peak only on a day that holds one sky,
  «Brina stamattina, massima 8° verso le 13:00»: the hero prints the high above the sentence
  and the summaries under it, and nothing else says the turn. Until then no morning said it (the peak ahead kept its
  place on 78 frosty winter mornings out of 78 in Insubria at 06:30). «Stamattina», never
  «adesso»: where it is said at 06:30 the grass freezes in some hour left of the morning on 75%
  of the winter's mornings in Insubria and 59% on the plateau, and hour by hour less. A turn that
  brings something falling is said after the frost like any other («Brina stamattina, coperto dal
  pomeriggio, qualche goccia in serata»); a card, with room for one clause, keeps what falls.
  **A morning whose air freezes too says «Gelo stamattina»** (12 Dec 2026, committente; «Frost
  this morning»), in the same place and with the same halves: the frost rung is a forecast and
  falls silent once the hour now is in freezes («the hero's number says it»), and until that day
  the quiet sentence took the morning's frost only under an air over zero, so the coldest
  mornings, the ones the evening had said «Gelo stanotte» of, were the only frosty ones the page
  did not name (Cavenago, 12 Dec 2026: −2°, frost on the grass and the cars, «Sereno dal
  pomeriggio»). **«Now» is the hero's own number**, the `current` block, for the rung and the
  sentence alike (12 Dec 2026, the review of PR #226), never the row of the hour, up to 59
  minutes older: around zero the two part, and the sentence said «Gelo stamattina» under a hero
  at 1°. A hero at 0° or under before ten is a frosty morning whatever the rows say; the ground's
  rule still reads the rows, where it is measured. **It comes before a later fog** (12 Dec 2026,
  committente): «Gelo stamattina» is the quiet sentence's and no rung, and until that day any fog
  in the twelve hours the fog rung reads, one at six in the evening, took its line; now, before
  ten with the hero at 0 °C or under, only a freezing fog of this same morning comes before it
  («Nebbia gelata verso le 08:00», which says the frost too), what comes first first as between
  the fog and the night's frost. Rare: in the Po valley at 07:30, 2 of 105 freezing mornings of the
  winter 2025-26 (`--frost-ladder`, «Il mattino che gela»). Once the air is over zero again and the ground still freezes, the same morning
  says «Brina stamattina». Counted on the frost archive (`tools/measurements/frost-2025-10-01-
  2026-11-30.json.gz`, the day's own forecast, the cover of three models; PLANNING, «Gelo
  stamattina», 12 Dec 2026), at 07:30 in winter: said on 13% of the mornings in Insubria, 19% in
  the valleys, 35% on the plateau; right, the grass at 0 °C or less in an hour left of the
  morning, 98%, 98% and 96% of the times (the ground frost 77%, 83%, 53%); with it the frosty
  mornings the page names go from 40% to 69% in Insubria, 35% to 66% in the valleys, 13% to 82%
  on the plateau. The afternoon keeps the rule: a freezing afternoon is the hero's number.
  **An evening that already freezes says «gelo stanotte»** (12 Dec 2026, committente; «frost
  tonight»), from sunset, as the quiet evening's second half in «brina stanotte»'s place,
  when the hero's number is at 0 °C or under and the night's air freezes too, in an hour after the
  one now is in (an evening at −0.3° that a front takes over zero is no frosty night): the rung's «Gelo
  stanotte, minima…» is a forecast and falls silent once it freezes now, and the coldest evenings
  were the only frosty ones the sentence and the cards did not name (Cavenago, 12 Dec 2026:
  «Gelo domattina, minima −1° verso le 09:00» until 20:30, then «Prossima pioggia giovedì» and
  «Sereno» from 21:30, at 0°). **Not a rung**, by choice: as a rung it would have taken the line
  from fog on the way, the wind and tomorrow's umbrella on the coldest evenings, said itself
  every evening of a cold spell (Chur, five evenings at −5° to −8° by 20:30), and named an hour
  for a low that was often now (Vaduz, Aigle); as a half it is said only where the sentence had
  nothing else to say, with no number and no hour (the hero prints the night's low from sunset).
  Counted on the frost archive at 20:30 in winter: at most 5% of the evenings in Insubria, 13% in
  the valleys, 21% on the plateau, the night's air observed at 0 °C or under on 24 of 24, 69 of
  72 and 221 of 224 of them. **Not before sunset** (the review of PR #227): a freezing afternoon
  past its peak, an ice day, is the hero's number, and tomorrow's range keeps the second half,
  the one line then that says how cold the night goes and whether tomorrow thaws; from sunset the
  hero prints it («Stanotte … · domani …»). Counted on the archive: no such afternoon in
  Insubria, 41 of 540 winter days in the valleys, 104 of 1 080 on the plateau. The ground frost
  keeps its place from the peak: there the air is over zero and the number does not say it.
  **On a day of one sky the frost's second half is the next rain** when there is
  one (12 Dec 2026, committente, changing the choice of 10 Dec 2026), «Brina stamattina,
  prossima pioggia domani», and the peak only after it: the hero prints the high, and nothing
  else says tomorrow's rain. **No hour**: the rule is
  measured on the night, and the ground often freezes right after sunset (on four frosty nights in
  ten at 18:00, seen and said alike), an hour that reads oddly and helps nobody. **Never «sui
  vetri»**: the rule is measured on the ground (§10). The widgets say it since 10 Dec 2026, after
  the sky's word for now as they say a morning's turn, «Sereno, brina stanotte», «Sereno, brina
  stamattina» (the frost alone where the card prints the word on a line of its own); until then
  their brief register left a quiet day to the sky's state, the frost with it. The summaries say
  the quiet sentence or its halves.
  **Tomorrow's row** says it too, with the morning's sky in the open day's sentence (its last
  clause until 26 Dec 2026), «sereno con brina al mattino», and no other row does: the rule is measured on the night ahead and said the day before (Heidke 0.57 in
  Insubria), and from the day after the cloud and wind it reads are not measured. **«Gelo al
  mattino» when the night's air freezes too** (12 Dec 2026, committente; «frost in the
  morning»): until then the row said «brina» of a night at −4°, under a hero that said «Gelo
  stanotte» and a summary that said «Gelo: ghiaccio sui vetri».
  The evening summary's night line says «Brina: possibile sul vetro dell'auto al mattino» where it
  said «Notte fredda», whatever the sentence above it (a low under zero keeps «Gelo: ghiaccio sui
  vetri»); where the row cannot hold it, without «al mattino», stacked under the night («Brina:
  possibile sul vetro dell'auto», 12 Dec 2026: the long one wrapped inside its phrase at 384 dp).
  On a narrow line the evening's collapsed sentence keeps «Gelo stanotte» or «Brina stanotte»
  before the dry spell, as the morning keeps its frost (12 Dec 2026). The reader's rules read `next_6h.frost` and `next_12h.frost`, the rule at night and the
  air alone by day (`MorningFrost.frosty`), and the idea «Ghiaccio domattina» reads
  `next_12h.frost` since that day; the rules already made from it keep the 0 °C they were written
  with. Never: an hour's icon or word, the day's icon, «Maltempo», a drawing (the window widget
  drew it for a day, and stopped, committente, 2 Dec 2026).
- **Every reader inherits the state**: the headline, the alerts, the reader's rules, the
  widgets, the notifications. The engine lives in `:core:domain` and is called by the mapper
  precisely so that no screen reads the raw code and contradicts another.
- **The umbrella is a wet hour, not a chance alone** (17 Nov 2026, `AlertEngine.isUmbrella`).
  «Rain coming» is an hour whose state is precipitation at a chance of 70% or more, in one
  definition: the notification «Pioggia in arrivo», its window, the evening's line about
  tomorrow and Today's «Ombrello verso le…». Until then it was the chance alone, which also
  rang on «Pioggia possibile», nothing measurable under a high chance: against the METARs of
  §11 such an hour was wet 42% of the time at 70–79% (301 hours) and 61% from 80% (555), and
  in the Po valley 45% from 80% (86). Measured where the alert rings, on the first hour of a
  run (`AlertEngine.firstArrival`), over the two archives:

  | | Arrivals | Wet in the hour named | Within an hour either side | Rain within six hours |
  |---|---:|---:|---:|---:|
  | Chance ≥ 70% (until 17 Nov 2026), all 26 airports | 698 | 68% | 87% | 93% |
  | **Wet and ≥ 70%**, all 26 airports | 694 | **74%** | **91%** | **95%** |
  | Chance ≥ 70%, Po valley | 123 | 66% | 86% | 93% |
  | **Wet and ≥ 70%**, Po valley | 119 | **79%** | **94%** | **96%** |

  As many alerts, because a run still rings, on its first wet hour; the hour it names is
  right more often. 63 runs of the 698 go silent (11 in the Po valley): it rained during 49%
  of them (3 of the 11). In the south of Italy (6 airports) nothing moves: 55% and 77% before
  and after. A possibility at 70% or more is still said, as one: Today's «Possibile pioggia
  verso le…». The notification says what falls, from the hour's own state: «Neve in arrivo»,
  «Pioggia e neve in arrivo»; until then it said «Ombrello… pioggia 80%» over an hour of
  snow, a quarter of the winter's umbrella hours outside Italy (454 of 1 720).
- **Today's sentence reads the states of the whole spell, and says the one under way** (13 Dec
  2026, the committente, after the review of the day's sentence; `HeadlineEngine`, `PLANNING.md`,
  «La frase del giorno dopo la review»). These rules, no new threshold:
  - **1095 in its own word.** A storm hour with no measurable rain is «Maltempo» (rule 1), and the
    sentence says it as the hour's icon and the notification do: «Temporali possibili verso le
    15:00», never «Temporale», which is a certainty.
  - **One name for a danger, the page's and the notification's** (25 Dec 2026, the committente;
    `WeatherText.severe`). The hour's own word where it tells more than the danger's general name:
    «Temporali possibili» (1095), «Temporale forte» (96, 99), «Pioviggine che gela» (56, 57), «Rovesci
    forti» (82). Heavy snow showers (86) are «Neve fitta» in both, because their word, «Rovesci di
    neve», leaves out the heavy. Under way, a run that changes word takes the general name, which is
    true of all of it.
  - **Freezing rain ahead is a possibility, and says what to do with it** (26 Dec 2026, the
    committente, whose readers asked what «pioggia gelata» was; `WeatherText.severeAhead`):
    «Possibile pioviggine che gela verso le 20:00: strade e marciapiedi ghiacciati», «Forse
    pioviggine che gela verso le 20:00» on the cards. The code is right in its hour 35% of the
    times it is said, 47% within an hour (§11): it is said, because a trace is enough to fall on,
    and not as a certainty. The hour's cell and the icon keep the plain word, and the ice under way
    has no «possibile»: the hero already names it.
  - **A storm ahead is a possibility too** (26 Dec 2026, the committente): «Possibile temporale verso le
    16:00», on the page, the cards, the notification and in the open day's sentence. Said by its hour it
    was heard within an hour either side 44% of the times (161 of 370), under the ice's 47%, at any
    distance from now. Heavy rain and heavy snow keep their plain word.
  - **A danger past the twelve hours has a step of its own** (26 Dec 2026, the committente;
    `Headline.DangerAhead`): this evening's at breakfast, and, once the day is behind, tonight's or
    tomorrow's, by the part of the day, «Domani possibile temporale nel pomeriggio», «Domani raffiche
    fino a 84 km/h in serata». The table is «Maltempo»'s, the danger the heaviest from six on, the one the
    icon draws. After a fog on tonight's way, before the frost, the heat and tomorrow's umbrella. Until
    then a storm tomorrow was «Domani ombrello…», «Prossima pioggia domani», or nothing under a hot
    evening. The quiet sentence's next rain says it as well, «Possibili temporali giovedì», and counts a
    day of «Temporali possibili», which it skipped.
  - **The heat speaks from 35 °C, the notification's bar, and after every danger** (26 Dec 2026, the
    committente; 32 °C from 14.6): at 32 it was the sentence of 57 summer mornings in a hundred at the
    Italian airports, 84 in a hundred of them for the second day running; at 35, 27.
  - **A rain that stops and comes back the same day says both** (26 Dec 2026, the committente): «Pausa
    verso le 10:00, poi ancora pioggia dalle 15:00», «Ombrello verso le 08:00 e ancora verso le 17:00»,
    and with the quarters «… potrebbe smettere entro un'ora, poi riprendere verso le 15:00». What comes
    back is an umbrella's hour, today or within six hours; one dry hour between two of them is no pause.
  - **A few drops are no umbrella** (26 Dec 2026, the committente; `AlertEngine.isFewDrops`): a spell that
    would not label a day, under 1 mm and three hours (§6), is «Qualche goccia verso le 19:00», «Domani
    qualche goccia nel pomeriggio», the week's own words, and stands low on the ladder, just above the rain
    that is only possible. The umbrella later the same day is said in its place. Around the hour named
    such drops brought something 81% of the time and more than a light rain 8%; the umbrellas left 94%
    and 26%. **The rain's notification does not ring on them** (the committente, the same day): there is
    nothing to do about them, and the umbrella that comes after them in the same half day keeps its ring.
  - **A quiet card says the next rain after the sky's word** (26 Dec 2026, the committente): «Sereno,
    pioggia domani». Alone, the word repeated the icon beside it. The window, whose weather line has the
    word, keeps the sky's sentence at its foot.
  - **The hazard under way says when it ends.** When the hero's now (the `current` block's state,
    with its chance, or its gust at the place's bar) is a severe bucket already, the sentence names
    the first hour after the one under way that is not that bucket: «Temporale fino alle 16:00
    circa»; with none inside the twelve hours, where they end: «… almeno fino alle 02:00». Until
    then the hour under way was skipped and a storm in progress was announced at the next hour.
  - **A hazard that another takes over says that arrival, never an end** (14 Dec 2026, the review
    of PR #230). A gale under way runs on its gusts (`AlertEngine.isWind`), through an hour whose
    code is another hazard: the table gives a storm hour with gusts of 95 km/h to the storm, the
    gale's run stopped there, and the sentence read «Raffiche fino a 85 km/h, in calo verso le
    16:00» of a front that brought a storm and stronger gusts at four. Now the number is the
    strongest gust of the whole run and the other hazard's arrival takes the end's place:
    «Raffiche fino a 95 km/h, temporale verso le 16:00». Under a hazard the hero names (a storm,
    freezing rain, a downpour, heavy snow) the hour that ends its run being another hazard, the
    sentence is that arrival, «Neve fitta verso le 16:00», and no «fino alle 16:00 circa»: the
    hero already says what is under way, and the day has no end at four.
  - **What falls is read over the spell.** Wet now, the end is the first hour with nothing falling
    and a chance under half, looked for to midnight or twelve hours, whichever is further, and «for
    the rest of the day» is said only of a window that reached midnight; otherwise «until at least»
    where it ends. A change of phase inside the spell, rain to snow or back, is said from the hour
    it holds: two wet hours of the other phase in a row, or the spell's last; the mixed hour between
    the two is the change's own, and one hour of snow between two of rain is none. «Neve dalle
    17:00, fino alle 22:00 circa», «Ombrello verso le 14:00, poi neve dalle 18:00».
  - **A block read in an earlier hour leaves the hour under way to the forecast.** A cache between
    two fetches, a card between two syncs: until `CurrentEstimate` replaces the block (an hour on),
    the hour under way is read as the hours after the block are, so the hour boundary does not move
    the sentence by itself. Where the forecast's hour under way no longer has what the block shows,
    the end said is the hour just turned, «Temporale fino alle 14:00 circa» read at 14:40, until
    the estimate takes the block's place (an hour after the block was read at the longest; on a card between two syncs it is the
    ordinary case). Left
    so on purpose (14 Dec 2026, the review of PR #230): the hero still draws the block's storm, and
    a sentence that went on to «Prossima pioggia domani» under it would contradict the hero with
    no reason given, where the end just passed is the forecast's own reading of a block grown old.
- **What the sentence says of later hours, after the review's plan** (13 Dec 2026, the committente;
  `HeadlineEngine`, `PLANNING.md`, «Il piano della review della frase: i passi senza misure nuove»):
  - **The umbrella ends where nothing falls**, as the rain under way does (no precipitation state
    and a chance under half), and says so, «Ombrello verso le 14:00, fino alle 18:00 circa»: the
    chance alone fell on hours the strip draws wet, and «schiarisce» promised a sky.
  - **The day's possible storm rides with the umbrella** when the umbrella's hour is in one of its
    parts: «Ombrello verso le 15:00, possibile qualche temporale», first of the second clauses.
  - **Tomorrow's umbrella is said by the part of the day** («Domani ombrello nel pomeriggio»), on
    the measurement that took the hours out of the week's rows (the hour of a run right 65% a day
    ahead, the part 78%); the night ahead, before six, keeps its hour, «Stanotte ombrello dalle
    03:00».
  - **A «rain possible» hour of sky takes rule 4's phase**: its own state's, else the nearest wet
    hour's within three hours, else snow at 1 °C or under.
  - **The wind's number is the run's strongest**, and a wind whose steady speed stays under 39 km/h
    is said by its gusts, «Raffiche fino a 66 km/h».
  - **The next rain is the next day whose label is rain**, the icon of its row, or that has an
    hour the umbrella is for (`AlertEngine.isUmbrella`, a precipitation code at 70% or more; 14 Dec
    2026, the review of PR #230: an hour at 80% under a label that stayed a sky was «Domani
    ombrello in serata» from the day's peak and «Prossima pioggia venerdì» in the morning of the
    same forecast; one hour of 0.1 mm at 20% still does not count); a spell of dry days
    only when no hour of it has a measurable amount at any chance; and neither under an authority's
    yellow for today's rain (the Protezione Civile's at any hazard, the region's for rain,
    thunderstorms or floods). The spell is measured (`analyze_against_metar.py --sentence-plan`,
    zero calls): seven days said dry were all dry 77% of the time in the Po valley, 82% in the rest
    of Italy, 60% in the rest of Europe and 27% in its winter, the known limit; a day said dry this
    way was dry 88% of the time, 82% with the engine's 20% floor.
  - **Fog on the way is said by the part of the day**, «Possibile nebbia in serata», «Possibile nebbia
    stanotte» (a possibility since 27 Dec 2026, below), never by the hour: on the archive, the optimistic bound, the onset
    of a fog said within twelve hours is right within an hour 38% of the time in the Po valley
    when it comes, the part 65%, and 56% of the fogs said there do not come in fourteen hours. The
    hour of a frosty night's low is right within an hour 26% of the time a day ahead in the Po
    valley (the airport within 1 °C of its low at the hour said 50%): since the same day, the
    committente's, no frost sentence and no night line says it (above, «The morning's frost»).
  - **Measured and left as they are** (same command): the umbrella on a three-hour window (two wet
    hours at 50% scores 0.33 against the hour at 70%'s 0.37), the hour a fog lifts (right within an
    hour 52% of the time in the Po valley, so no «Nebbia fino alle…»), the ladder by distance (18
    mornings of 17 098 have a nearer fog, wind or frost under a far umbrella), rain on frozen ground
    (69 morning hours in a winter and an October, the freezing rain among them already the provider's
    code, rule 2).
- **The reader's rules sum the amounts on the same split** (15.10, 29 Oct 2026): the rows carry
  each hour's total and snowfall (interval values, from the slot after the row, as the
  probability), and «the millimetres of rain in the next 6 hours» is the sum of total −
  snowfall / 0.7, never under zero, over the window's hours — the hour under way and the five
  after it, as every rule on the next hours reads them; the snow is the sum of the snowfall. No `snowfall` in one hour of the window, and neither sum is said: the rule's number
  is not a state, and the provider's code cannot stand in for an amount.

## 8. The drawings

The drawings are the app's own since 11 Dec 2026 (`tools/draw_icons.py`, DESIGN §13.1): one for
each state, for a light and for a dark ground, still. What the states that needed a decision
take:

- **Velato** takes the sun, or the moon at night, whole, crossed by two staggered strokes of
  veil (17 Nov 2026, chosen by the committente on a board of candidates). No cloud: what
  covers the sky is a sheet, and the sun is whole under it.
- **Rain and snow** takes the closed cloud with two drops and a flake between them.
- **Freezing rain** takes what falls (drizzle for 56/57, rain for 66/67) **over a slab
  of ice** (26 Dec 2026): the crystal it had beside its drops since Fase 14.13 (27 Oct 2026) was
  read as rain and snow, and what freezes is the ground. Before that the state drew plain rain, the
  one danger of the table without a glyph of its own. The
  danger is still the word's and the «Maltempo» banner's.
- **A thunderstorm that rains** takes the storm cloud with the lightning between two drops;
  «Temporali possibili» keeps the lightning without drops. **On a day that is mostly open** (26 Dec 2026,
  `RestOfDay.open`: half of its hours of light from six on neither closed, foggy nor wet) both take the sun
  behind the cloud, **and so do rain and drizzle**, which take the showers' drawing and keep their word, **and snow**, which takes the snow showers', in the week and on the widgets' days: the drawing says the day, the state does not
  change, and an hour's storm keeps its closed cloud.
- **Rain possible** takes the rain's cloud with one drop fewer and the two left lighter;
  **snow possible** the snow's cloud with one flake fewer, lighter (same step and date): a
  possibility drawn as such, where until then a 60% chance and a drizzle that falls were one
  drawing in the hour strip. Lighter is 60% of the ink, which on a light ground is under 3:1
  (2.13:1 the drops, 2.06:1 the flakes): a declared exception (DESIGN §13.1), beside a cloud
  that holds the floor, and there the count says it before the colour does.
- **Showers possible** (6 Dec 2026, rule 3; the committente, the same day) takes the showers'
  own sky, the sun or the moon behind the cloud, with **one drop fewer and the two left
  lighter**, by the rule and at the lightness of the possible rain. It is a shower of its day
  and a possibility of its hour, and is drawn as both: beside a real shower it changes one
  thing, how sure the drops are. For the few hours before it had its drawing it took the
  possible rain's, the closed cloud of a likely rain, and beside a shower the hour changed
  sky, the sun gone, where only the rain's certainty had.

## 9. The measurement (25 Sep 2026)

26 cities chosen by phenomenon, 7 days, 4 342 hours as the app shows them; 585 with ≥ 0.1 mm
(13.5%). Raw data: `tools/measurements/states-2026-09-25.json`. Disagreements in the raw data:

| | hours | % |
|---|---:|---:|
| A. precipitation code under 20% | 88 | 2.0 |
| B. sky or fog code over ≥ 0.1 mm of the same response | 19 | 0.4 |
| C. dry (< 0.1 mm) at ≥ 50 / 60 / 70% | 103 / 56 / 20 | 2.4 / 1.3 / 0.5 |

The engine changes the word of **795 hours out of 4 342 (18.3%)**:

- **Sky, 472 hours**, a European fact (the ICON `ww` above). Most frequent: mainly clear →
  clear 161, partly cloudy → mainly clear 104, partly cloudy ↔ overcast 64.
- **Rain and showers, 244**: drizzle → showers 120 (Reykjavik, 0.4 mm/h convective), drizzle →
  light rain 95 (London, 0.9 mm/h), drizzle → sky 71 and other wet → sky 13 (under 20%), sky →
  rain 9 (case B: Naples, 0.2 mm at 98% under «overcast»).
- **Likely, 56** (case C from 60%): Bari, Oslo, Tokyo, Singapore; two of snow in Longyearbyen.
- **Fog, 23**: 18 become freezing fog (Longyearbyen, −4 °C), 5 drizzle hours under 20% with
  visibility ≤ 1 km become fog (Singapore).
- **Thunderstorm (14) and snow (25)**: unchanged.

The Kotlin engine re-run on the same hours matches the Python prototype in 4 339 of them; the 3
differences are the intended rounding tolerance (`measurable` accepts 0.0999… as 0.1).

## 10. Limits and what is still open

- **Showers of rain, measured; of snow, never** (19 Nov 2026, rule 3, §11 «Showers»). A rain is
  a shower from its CAPE and its episode's shape, against the METARs' SH and TS in three seasons;
  a snow shower is still the model's `showers` at half the snow's water, never set against what
  was seen (the snow showers of the archives are too few and Svalbard's `showers` holds the same
  water as `snowfall`). Two limits of the rain's rule, said: in winter it is worth little, as
  every rule tried (CSI 0.13 over Europe's airports, like the one it replaced), and its energy
  floor on the episode, 10 J/kg, was added after the winter was seen, the one slice where the
  rule as first written misbehaved (the Po valley's winter, 52 false «Rovesci» in 996 rain
  hours with no SH or TS reported); at 25 J/kg the winter reads the same and the summer a little
  lower (0.40 against 0.44 at ICON-D2's airports), so 10 is the floor that costs least. Measured on
  the first day of each run: at day 3 and beyond the CAPE is another model's (ICON-EU's,
  ECMWF's), and what that does to the word is not measured; nor what the shape does where a model
  is served at three or six hours and spread over the hours, where no episode is one or two hours
  long. **Where it is worse than the rule it replaced**, by the Heidke score (§11, recounted on
  19 Nov 2026): the **Po valley's summer**, 0.28 → 0.22, saying «Rovesci» 74 times for 45 seen
  (38 before): the CAPE of 100 J/kg is there in Lombardy's summer rain whether it is convective
  or not, and the shape alone would score 0.33. 131 hours of one summer, too few to tune a rule
  of its own for one region on; counted again after the summer of 2027. And **outside Europe in
  winter**, 0.17 → 0.07 (the tropics' wet season, where the CAPE is high all the time).
- **Possible showers, on two METARs an hour** (6 Dec 2026, rule 3, §11). A METAR says what
  falls in the ten minutes before it, and two of them see a shower of ten minutes less often
  than a rain of an hour: the share of «Rovesci possibili» hours that saw rain is too low by an
  amount nobody measured. The rule rests on the comparison between classes counted the same way
  (34% against 58% for the other showers and 39% for «Pioggia possibile»), not on the 34% alone;
  outside Europe the METARs are one an hour and the rule was not measured there. **Where it
  does not hold**, on few hours: the Po valley's October, rain in 64% of 25 hours, and the
  winter outside Italy, 51% of 43. Measured on the first day of each run, as every rule of §11.
  The quarters' rule (§5) was read on a file not kept, with the model's `showers` for want of
  CAPE.
- **The hero's quarter where it is computed** (6 Dec 2026, measured on ICON-D2's quarters at the
  Po valley's seven airports, 12 May – 4 Dec 2026, on a file not kept). The hero catches less of
  the rain the airports see than the hour does (51% against 62%) and calls less that does not
  fall (25% against 33%); where the two disagree — a dry block in a wet hour — rain was seen 47%
  of the time, and under 0.4 mm in the hour, where a quarter rounded to 0.1 mm has no room to
  draw a shape, the block's dry was still right 56% of the time. Reading the hour there was
  tried and **not taken**: it would trade cases the block gets right for a better CSI, which
  counts no right «no». The hero keeps its quarter.
- **Not measured, because September has no winter**: rain and snow together, a thunderstorm
  without rain, liquid rain at ≤ 0 °C. The rules for the first two are written and tested
  without a measurement behind them. Re-run `Measure states` between December and February.
  The phase has since been measured against a winter's METARs (§11): of 4 995 hours,
  `best_match` called 92 rain where rain and snow fell together and 45 «both» where only snow
  did; the rule for rain and snow together stands, the thunderstorm without rain is still
  unmeasured.
- **Deduced freezing rain** (measurable liquid at ≤ 0 °C) was decided and kept off until a
  winter was measured: a deduced state that fires a «Maltempo» alert would be the app's most
  expensive false alarm. **Measured on 17 Nov 2026, and it stays off** (§11, «The provider's
  hazards»): over the winter of 26 airports it says freezing rain in 145 hours and is right in
  22 (15%; 23% within an hour either side), against 12 of 34 (35%; 47%) for the provider's
  code, and with the 20% floor 17 of 111. Rule 2 stands as it is. Its limit is the same as the
  storm's: the code is the ICON family's, right one time in two at Munich and Vienna and never
  written at Helsinki, which saw 45 hours of freezing rain.
- **The storm outside the ICON family** (17 Nov 2026, §11). Where `best_match` is HRRR, GFS,
  the Met Office, KNMI, MET Nordic or JMA the provider writes almost no thunderstorm code: in
  the summer of 2026 Miami reported thunder in 142 hours, Atlanta in 78, Chicago in 70, Houston
  in 64, Denver in 57, Tokyo in 31, Amsterdam in 18, and the code said one hour among them all.
  The app there never says «Temporale». A storm deduced from CAPE (≥ 500 J/kg over a
  measurable, probable amount) would see 318 of the 447 storm days outside Europe where the
  code sees 109, as often right by the day (54% against 57%) and right in the hour it names
  one time in ten: a possibility of the day, not an hour's hazard. **Built so on 19 Nov 2026**
  (Fase 17.4, §6, «The day's possible storm»), everywhere the code is silent and not only
  outside the ICON family: by the day it adds in the Po valley too (§11). October's 33 storm
  days score as the summer's, 0.39 by the place's day against 0.22 for the code; **the winter**,
  counted by step 17.6 with its own archive (§11, «…and the winter»), adds less: 0.29 against
  0.20, its days right 31%, nearly all of them the tropics' wet season, three in Europe and none
  in the Po valley. What it does not have is **a lead day past the first**, because the archive
  is the first hours of every run: the part of the day is said up to the third day, as a
  fall's is (17.5, §7), on the falls' measure and not its own.
- **The morning's frost, measured on the ground, not on the glass** (1–2 Dec 2026, §11). No
  network observes the frost on a car: MeteoSwiss's air at 5 cm over grass is the nearest
  observation kept hour by hour, the DWD's real hoar frost (`REIF`) ended with its manual
  observations (the last station in 2011), and the METARs say neither. The glass is a little
  warmer than the grass, and the rule says the frost a little less often than the ground freezes
  (bias 0.86 on the winter's plain and valleys); how much less the glass freezes is not measured.
  **Where it does not hold**: the mountains' winter on the stricter target (the ground frozen with
  the air near saturation), Heidke 0.43 against 0.40 for the air alone, saying it a fifth too
  often: up there a dry air leaves the ground frozen with nothing on it. **Measured in
  Switzerland**: the Insubric stations stand for the Po plain, ten kilometres from it; the plain
  itself has no free ground observation.
- **Out, for now**: hail (no Open-Meteo model forecasts it), ground ice after rain (a sentence
  or an alert, not an icon).
- **«Maltempo» by the hour does not lose the big totals** (measured in the review of 19 Nov 2026,
  and left so). The heavy-rain bar is an hour's, 7.6 mm/h; a day can pile up 30 mm without one
  hour over it. Over the three METAR archives, 70 days with 30 mm or more: 5 stayed silent, one
  of 30 from 50 mm up (Bologna, 24 Dec 2025: 50.2 mm, its heaviest hour 5.9), and in Italy such
  a day is the Protezione Civile bulletin's.
- **Mist (1–5 km), measured and left out** (26 Oct 2026, §11): the model's visibility between 1
  and 5 km is right about mist in 22% of the hours it says it (741 of 3 400), and misses 69% of
  the mist seen; a humidity or a witness does not mend it. A state wrong in 78% of the hours it
  is drawn is the screen lying; it comes back if a model with a better visibility diagnostic does.
  The visibility tile followed on 27 Oct 2026: drawn only in fog, the engine's state, never a
  «haze» line from the kilometres alone. Since 17 Nov 2026 it prints the model's kilometres only
  where they are a fog's, 1 km or less: fog is two models' votes, the model's own visibility is
  not one of them, and «4 km — prudenza in strada» would be the tile contradicting itself;
  otherwise, and where the model has none (ICON from 30 Nov 2026), it prints the state's word.
- **The phase, measured for a vote and left to `best_match`** (§11): over 4 995 hours of
  precipitation seen and forecast, `best_match`'s rain, snow or both is right 94% of the time,
  the witnesses' majority 95%. The engine's split stays the model's.
- **The Sky's verdict reads the cover, not the fog: measured, and left so** (16 Nov
  2026, `tools/analyze_against_metar.py --fog-cover`, on the October and the winter archives of
  §11). A moment's verdict («great», «so-so», «no chance») is the mean cover of its window and
  the chance of rain; whether an hour is fog is not one of its inputs, and since that day the
  Sky's own picture draws the fog over it. Where the hour has a visibility of its own the two
  agree by themselves: of the 2 191 hours rule 5 calls fog, `best_match`'s cover is over 65%
  in 98.2% (the model counts its fog as low cloud), 26 to 65% in 1.5%, 25% or under in 0.3%.
  Where DWD drops the visibility and the fog is read from the witnesses, the fog and the cover
  come from two models: of 2 123 fog hours the cover is over 65% in 93.0%, 26 to 65% in 5.5%
  (116 hours), 25% or under in 1.5% (32). In those 148 hours the airport saw clear air, five
  kilometres or more, in 84, mist in 25 and fog in 39: a rule that closed the sky on every
  hour in fog would be wrong about more of the hours it changes than it mends, because under
  an open sky the fog is more often the engine's mistake than the cover's. Counted per hour,
  where the verdict reads a window's mean, so an upper bound. What leaving it costs: from
  December, in ICON's countries, in about 7% of the hours the app calls fog a page draws the
  fog and a moment's verdict does not say «no chance», and in a quarter of those the fog was
  there. No rule, the committente's decision on these numbers the same day. **Re-run on the
  rule of 17 Nov 2026** (two models, everywhere; the same tool, its first pass): of 1 898 fog
  hours the cover is over 65% in 91.8%, 26 to 65% in 5.8% (110), 25% or under in 2.4% (45);
  in those 155 the airport saw clear air in 83, mist in 26 and fog in 46. The same picture,
  8% of the fog hours instead of 7%, and the same decision stands.
- **«Velato» has no winter either** (17 Nov 2026, rule 6). Until that day a sky wholly veiled
  by high cloud was «Sereno» or «Quasi sereno», and the measurement that made it a state of its
  own is October's, the satellite's only month with the layers: 368 hours of 4 845 (7.6%; 84
  of 1 527 in the Po valley, 5.5%), in 354 of them the high layer the largest, the sun
  dominating in 73% (Po valley 80%) and gone in 4%. What a veil does with December's low sun
  is not measured: `--veiled` runs again with «The sky's measurement has no winter», below.
- **The sky's measurement has no winter**: the satellite archive starts after January 2026.
  Re-run `tools/measure_against_metar.py` on a winter when it has one; the fog has both.
- **The sky of three models is measured on the first day and by daylight** (22 Nov 2026, rule
  6). The layers are only in the archive of the first hours of each run: from the second day
  the measure reads the total cover alone, where the mean also wins on every day (summer, day 5:
  57.2% → 68.7%, Heidke 0.15 → 0.24). The night has no satellite: its only truth is the METAR's
  okta, a weak one (a European METAR reports the cloud under 1 500 m, and NSC or CAVOK says
  nothing of a veil above), against which the mean cover is closer by night as by day (summer,
  night: 2.92 → 2.22 okta, the class right 26% → 34%). And no winter, for the reason above.

## 11. The measurement against what was seen (26 Oct 2026)

§9 measured what the provider says against itself. This one measures the states against the
sky: what each rule, and each variant of it, would have said hour by hour, against what was
observed. `tools/measure_against_metar.py` downloads, for 26 airports chosen by phenomenon
(the Po valley first, for its fog, then the regions where `best_match` uses UKMO, AROME,
HARMONIE, MET Nordic and ECMWF, and the snow of the north; Bari and Catania since step 14.4,
for the south that ICON-2I would serve) and for two periods, **October 2026** (26 Sep –
25 Oct) and **winter** (1 Dec 2025 – 31 Jan 2026):

- what each model had forecast for those hours: Open-Meteo's archive of the first hours of every
  run, for `best_match` and the candidate witnesses (raw data, `tools/measurements/metar-*.json.gz`);
- the **METARs** of the same airports (the Iowa Environmental Mesonet's archive): visibility and
  phenomena, the truth for fog, mist and the phase;
- the **solar radiation seen by satellite** over the same point (Open-Meteo's satellite archive,
  EUMETSAT): the truth for the sky, as the share of the clear-sky light that reached the ground
  (over 0.7, the sun dominates; under 0.4, it is gone), because a European METAR reports only the
  clouds under 1 500 m and does not say whether the sun was out;
- for the Italian airports, **the previous runs** of `best_match`, ICON-EU, ICON-D2 and ICON-2I
  (Open-Meteo's Previous Runs API, step 14.4): what each said for the same hours 24 and 48 hours
  earlier, the app's day 2 and day 3. They carry the temperature, humidity, total cloud, amounts
  and code per lead day, not the visibility nor the cloud layers.

`tools/analyze_against_metar.py` scores the rules on the app's own rows (instants from the hour's
slot, amounts from the next), against the METAR within 30 minutes and the satellite's hour. Known
limits: the archive is the first day of each run, not the fifth (days 2 and 3 exist for Italy
only, from the previous runs); it has the precipitation probability for `best_match` only, so
the 20% floor is not in any comparison between models; an airport is not a city centre.

**Fog**, 41 873 dry hours with a METAR, 1 410 of them foggy (under 1 km):

| Rule | Said | Right | Missed | False (over air clear to 5 km) | CSI |
|---|---:|---:|---:|---:|---:|
| Until 26 Oct 2026 (persistence) | 3 144 | 887 (63%) | 523 | 2 257 (1 556) | 0.24 |
| + own humidity ≥ 97% | 2 420 | 824 (58%) | 586 | 1 596 (953) | 0.27 |
| + one witness (< 1 km or ≥ 97%) | 2 426 | 783 (56%) | 627 | 1 643 (1 074) | 0.26 |
| + most witnesses (≥ 95%) | 1 870 | 691 (49%) | 719 | 1 179 (700) | 0.27 |
| **+ own humidity ≥ 95% and one witness** | **2 076** | **753 (53%)** | **657** | **1 323 (764)** | **0.28** |
| Own humidity ≥ 95% alone (no witnesses) | 2 612 | 853 (60%) | 557 | 1 759 (1 078) | 0.27 |

(The tables of this section were decided on 24 airports. Since step 14.4, 27 Oct 2026, the files
carry Bari and Catania too, and a re-run reads 45 605 dry hours and 1 442 fogs: today's rule says
2 093 / 759 / 1 334, CSI 0.27, the rule chosen in 14.2 2 019 / 764 / 1 255, CSI 0.28. The order of
the variants does not change; the tables keep the numbers they were decided on.)

The rule chosen takes the false fogs down by 41% and the ones over clear air by half, and keeps
85% of the real fogs the old rule caught. Fog stays the hardest state there is (a CSI of 0.28 is
what it is; the Met Office calls a model's visibility «inherently poor»): the gain is in no
longer inventing it where the air is plainly clear. Where the old rule went most wrong:
Longyearbyen (527 hours said, 9 seen), Zürich (458 / 163), Munich (493 / 170), Milan Linate in
October (28 / 0).

**Fog without `best_match`'s visibility** (27 Oct 2026, Fase 14, step 14.2). DWD removes the
visibility from ICON, ICON-EU and ICON-D2 on 30 Nov 2026, and `best_match` over Italy is the
ICON family for the first five days (PLANNING, 14.1): from December the hour's own visibility
there is null, or filled by Open-Meteo with the largest model that carries one, IFS at 9 km.
The same 41 873 dry hours and 1 410 fogs, scored with `visibility_best_match` **not read at
all**, on what remains: the hour's own code and humidity, and the witnesses' visibility and
humidity. Two candidate witnesses join IFS, UKMO and GFS: the HARMONIE-AROME Europe of KNMI and
of DMI (5.5 km, with a visibility; the same series in 29% of the hours and two runs otherwise;
absent over Palermo, Cagliari, Madrid, Athens and Longyearbyen). A witness «sees fog» as in
rule 5: under 1 km, or its air at ≥ 97%. «Lent» is a visibility the hour does not have taken
from a witness's series, with rule 5's own shape on it: under 1 km, kept by the hour's own code
or persisting into a neighbouring hour of that series.

| Rule, with no visibility of the hour's own | Said | Right | Missed | False (over air clear to 5 km) | CSI |
|---|---:|---:|---:|---:|---:|
| Today's rule with its own visibility (the reference, above) | 2 076 | 753 (53%) | 657 | 1 323 (764) | 0.28 |
| (i) The provider's code alone (§4, «no visibility», until 14.3) | 4 361 | 955 (68%) | 455 | 3 406 (2 425) | 0.20 |
| (i) The code, own humidity ≥ 95%, one witness | 2 835 | 800 (57%) | 610 | 2 035 (1 284) | 0.23 |
| (ii) Own humidity ≥ 97% and one witness of the four, no visibility of any kind | 3 153 | 907 (64%) | 503 | 2 246 (1 411) | 0.25 |
| (ii) Own humidity ≥ 95% and two witnesses of the four | 2 951 | 863 (61%) | 547 | 2 088 (1 282) | 0.25 |
| One witness's visibility alone, persistent: IFS | 3 179 | 683 (49%) | 718 | 2 496 (1 918) | 0.18 |
| UKMO | 1 214 | 467 (33%) | 943 | 747 (450) | 0.22 |
| GFS | 707 | 70 (5%) | 1 340 | 637 (535) | 0.03 |
| KNMI | 620 | 265 (19%) | 1 112 | 355 (182) | 0.15 |
| DMI | 711 | 338 (25%) | 1 025 | 373 (179) | 0.19 |
| (iii) IFS's visibility lent, own humidity ≥ 95%, one other witness (UKMO or KNMI) | 1 481 | 570 (41%) | 831 | 911 (522) | 0.25 |
| (iii) The lowest of IFS, UKMO and GFS lent, own humidity ≥ 95%, two witnesses | 1 846 | 643 (46%) | 767 | 1 203 (724) | 0.25 |
| (iii) The lowest of IFS, UKMO, KNMI and DMI lent, own humidity ≥ 95% | 2 538 | 825 (59%) | 585 | 1 713 (1 053) | 0.26 |
| **(iii) The lowest of IFS, UKMO, KNMI and DMI lent, own humidity ≥ 95%, two witnesses** | **1 996** | **751 (53%)** | **659** | **1 245 (691)** | **0.28** |
| (iii) The same, persistence alone (the own code never kept) | 1 971 | 743 (53%) | 667 | 1 228 (684) | 0.28 |
| (iii) The same, own humidity ≥ 97% | 1 629 | 668 (47%) | 742 | 961 (510) | 0.28 |
| (iv) IFS's visibility in place of the hour's own, today's rule as it is, IFS voting (Open-Meteo's fill, unrecognised by the mapper) | 1 934 | 624 (45%) | 777 | 1 310 (841) | 0.23 |
| (iv) The same, IFS not voting | 1 438 | 551 (39%) | 850 | 887 (511) | 0.24 |

By period and by place, as said / right / false, with the CSI:

| | Today's rule | The code alone | **The rule chosen** | IFS's fill under today's rule |
|---|---|---|---|---|
| Winter, 27 646 h, 1 257 fogs | 1 824 / 671 / 1 153, 0.28 | 3 730 / 880 / 2 850, 0.21 | **1 830 / 689 / 1 141, 0.29** | 1 724 / 572 / 1 152, 0.24 |
| October, 14 227 h, 153 fogs | 252 / 82 / 170, 0.25 | 631 / 75 / 556, 0.11 | **166 / 62 / 104, 0.24** | 210 / 52 / 158, 0.17 |
| Po valley (7 airports), 13 145 h, 620 fogs | 734 / 265 / 469, 0.24 | 1 677 / 445 / 1 232, 0.24 | **806 / 283 / 523, 0.25** | 805 / 236 / 569, 0.20 |
| Elsewhere, 28 728 h, 790 fogs | 1 342 / 488 / 854, 0.30 | 2 684 / 510 / 2 174, 0.17 | **1 190 / 468 / 722, 0.31** | 1 129 / 388 / 741, 0.25 |

Per airport, the rule chosen against today's (said / right): Malpensa 62 / 21 against 105 / 40,
Bergamo 49 / 11 against 50 / 14, Munich 201 / 76 against 343 / 126, Zürich 362 / 121 against
403 / 146; Turin 40 / 20 against 26 / 15, Bologna 194 / 35 against 133 / 31, Verona 205 / 86
against 174 / 62, Venice 178 / 88 against 147 / 80, Vienna 171 / 109 against 151 / 96, Oslo
117 / 38 against 59 / 22. What goes with the hour's own visibility is ICON-D2's 2 km at the foot
of the Alps; what comes is the valley floor, and every fog the own model alone wrote over
clear air. The code alone would be the worst rule there is: it catches the most (68%) and says
fog 4 361 times for 955 seen, 2 425 of them over air clear for five kilometres, the Lissone error
at scale, so it never decides alone (Fase 14, decision of 27 Oct 2026).

**The rule chosen, in the engine from 14.3 (27 Oct 2026) to 17 Nov 2026**, when two models
replaced it (below, «Two models»). The hour's visibility is its own where
the response carries one of its own (not a witness's copy, below); otherwise the lowest the
witnesses forecast for that instant. Fog at ≤ 1 km on that series, kept by the own code or
persisting into a neighbouring hour of the same series; confirmed by the own humidity at
≥ 95% and by the witnesses that see it: **one** when the visibility is the hour's own (today's
rule, 0.28), **two** when it is lent, the lender being one of them (0.28 on the same hours,
with 78 fewer false fogs and 73 fewer over clear air). The witnesses become IFS, UKMO, KNMI and
DMI: GFS's visibility is right in 5% of the fogs seen (CSI 0.03) and adding it to the four costs
two points (0.26). KNMI and DMI are one run in 29% of their hours and count twice there; the
numbers above include it. Four models and four variables weigh 1.6 calls a fetch against 1.2.

**The copies, per variable.** How often `best_match`'s visibility is exactly a witness's, hour
by hour, against how often the mapper's test (temperature and cloud, §12) recognises that
witness as `best_match`: IFS 8 886 hours, 2 208 recognised (Longyearbyen, where IFS is
`best_match` whole) and **6 678 not: Oslo, Stockholm and Helsinki, every hour of both periods**,
where MET Nordic serves the temperature and has no visibility, so Open-Meteo's fill from IFS is
already there, and today's vote is IFS confirming itself (row (iv), which at Oslo is today's
rule: 59 said, 22 right); DMI 2 807 (Keflavik, whole, recognised); KNMI 1 518 (Amsterdam a third
of the hours, Keflavik where KNMI is DMI, none recognised); UKMO 131 and GFS 25, chance; ICON-EU
13 449 (the south of Italy, Madrid, Athens: recognised in every winter hour and in a third of
October's, the elevation correction of 14.1). So the recognition is **per variable** (14.3): a
visibility equal to a witness's for the six hours either side is that witness's, the hour has
none of its own, and the number counts once — as the witness's, among the lowest the hour
borrows, with two witnesses to see the fog and that one among them (the row chosen above, at
every hour). Needed today over the north of Europe and over Marseille, not only in Italy from
December. Since 17 Nov 2026 `best_match`'s visibility is not read at all, so a copy can no
longer count twice, and the mapper's test per variable is gone with it.

**The engine re-run on the same hours** (14.3, 27 Oct 2026), through the mapper's own
`Witnesses` and the two archives: with the hour's own visibility never read it matches the
prototype in every one of the 41 873 hours (1 996 said, 751 right, 1 245 false). As it ships —
the own visibility where it is really the hour's, the witnesses' lowest where it is a copy or
missing — 2 182 said, 801 right, 1 381 false, CSI 0.29, of which 217 said on a lent visibility
with 82 right: Oslo, Stockholm and Helsinki, where today's rule, IFS confirming its own fill,
said 113 for 48 right of 155 seen (CSI 0.22 against 0.28; 47 false over clear air against 93).
The same hours with the own visibility read everywhere and the four witnesses voting, the fill
unrecognised, score 2 078 / 767 / 1 311: KNMI and DMI in GFS's place catch 14 more fogs and
say 12 fewer false ones than the three of 26 Oct (2 076 / 753 / 1 323).

**Two models** (17 Nov 2026, the committente; `tools/analyze_against_metar.py --fog-votes`).
Cavenago di Brianza, that morning at 10:00: the hero said «Nebbia 7°» on ICON-D2's 240 m, with
the four witnesses at 1.4, 18, 5 and 2.4 km; the airports around saw 2 to 7 km of haze (Orio's
SYNOP 91% of humidity against ICON-D2's 98%), and the committente, outside, the next village.
The one vote that let it stand was DMI's humidity at exactly 97%, under a visibility of its own
of 2.4 km. Asked for a rule ready for 30 Nov 2026 and the same before it, measured on the 26
airports, 45 605 dry hours, 1 442 fogs, with `best_match`'s visibility read by no row but the
references:

| Rule | Said | Right | Missed | False (over air clear to 5 km) | CSI |
|---|---:|---:|---:|---:|---:|
| The rule of 27 Oct as it ran, ICON's visibility read | 2 205 | 808 (56%) | 634 | 1 397 (789) | 0.285 |
| The rule of 27 Oct from December, ICON's gone | 2 019 | 764 (53%) | 678 | 1 255 (701) | 0.283 |
| **Two models: witnesses ≤ 1 km, the own model at ≥ 98% in ≤ 12 km/h; mean ≥ 93%** | **1 807** | **747 (52%)** | **695** | **1 060 (579)** | **0.299** |
| The same, the own model voting with its visibility where it has one | 1 706 | 730 (51%) | 712 | 976 (505) | 0.302 |
| The same, persistence alone (the code never keeps) | 1 729 | 726 (50%) | 716 | 1 003 (548) | 0.297 |
| The same, without the mean | 2 097 | 790 (55%) | 652 | 1 307 (764) | 0.287 |
| 99% / 12 km/h / mean 94% (the first proposal) | 1 562 | 682 (47%) | 760 | 880 (461) | 0.294 |
| Days 4–7, only IFS and UKMO: the rule of 27 Oct from December | 1 646 | 624 (43%) | 818 | 1 022 (585) | 0.253 |
| Days 4–7, only IFS and UKMO: two models | 1 728 | 668 (46%) | 774 | 1 060 (634) | 0.267 |

By slice, CSI of the rule of 27 Oct as it ran / from December / two models: Po valley (7
airports, 620 fogs) 0.249 / 0.248 / **0.254**; elsewhere (822 fogs) 0.308 / 0.310 / **0.336**;
winter 0.285 / 0.288 / **0.303**; October 0.283 / 0.241 / **0.255**. Against the rule it replaces
as it would run from December: 16% fewer false fogs, 17% fewer over clear air, 2% fewer real
ones caught, and ahead in every slice. Against the rule as it ran with ICON's visibility, ahead
everywhere but October (0.255 against 0.283, on 153 fogs), and ICON's visibility goes anyway.

- **Why not the own visibility where there is one** (0.302): the gain is all in Italy before
  30 Nov 2026, where ICON's visibility goes; elsewhere the two score the same (0.336), and a rule
  that read it would change on that day. One rule, before and after, was the brief.
- **The thresholds sit on a plateau**: 98–100% for the own model, 8–16 km/h, 93–95% for the
  mean, CSI 0.285 to 0.299 everywhere, and 98 / 12 / 93 is ahead of the first proposal on every
  slice (all, Po valley, elsewhere, winter, October). 100% loses October (0.21): a model rarely
  writes it.
- **The mean is a filter, not a number**: as an estimate of the air it is worse than the own
  model alone, 5.58 points off the METAR's humidity against 5.40 (Po valley 6.06 against 5.33;
  with the METAR at 93% or more, 5.23 against 4.35, and in the Po valley 5.74 against 4.39),
  because the witnesses are coarser (9–10 km against ICON-D2's 2) and a mean can only pull
  saturated air down. Where two models already see the fog, it takes 247 false fogs off for 43
  real ones. It decides nothing else and reaches no screen.
- **The witnesses' humidity vote is gone**: in the rule of 27 Oct a witness «saw fog» at 97%
  whatever its visibility, and that vote bought 169 real fogs for 559 false ones; it is what
  kept Cavenago's.
- **Days 4–7**: KNMI and DMI run three days, then IFS, UKMO and the own model remain, and two
  of three must see it: 0.267 against 0.253, measured by dropping the two from day-1 hours (the
  archive has no later lead with a visibility). **A ceiling, not a measure** (the review of
  19 Nov 2026): beyond the first days IFS and UKMO serve their visibility every 3 and then 6
  hours, interpolated between (live at Milan: 30 points of 46 on days 5–6 were the mean of their
  neighbours), and over an interpolated series the persistence is true by construction. Sampled
  the way it arrives, the same rule scores 0.249 every 3 hours and 0.225 every 6 (Po valley
  0.211 and 0.188), the fogs taken falling from 46% to 39% to 32% and the ones said as right as
  before. The error of the lead itself is in no archive here; its measure was planned (17.7) and
  dropped by the committente as one that would improve nothing.
- **One series counted twice**: KNMI and DMI are the same run in part of their hours; where they
  were the only two votes of a fog said, 5 hours of 1 807 (1 right). Left so.
- **The engine re-run on the same hours**: the Kotlin engine through the mapper's own
  `Witnesses`, every hour of the two archives, matches the prototype in all 45 605 (1 807 said,
  747 right, 1 060 false; 0 differences).

**The provider's hazards** (17 Nov 2026, the review of the engine; `tools/measure_hazards.py`
and `tools/analyze_against_metar.py --hazards`). Rules 1 and 2 relay the provider's code, and
were the two hazard rules never set against what was seen: the storm's floor of 24 Sep 2026
had been measured against the rain of a reanalysis. Here the truth is the airports' own: TS
at the station in the hour, and TS or VCTS in it or in the hour either side («within an
hour»); FZRA or FZDZ for the freezing rain. `best_match` as the archive kept it, with its
chance of rain, CAPE and ICON-D2's lightning potential: the summer of 2026 (1 Jun – 31 Aug) at
the 26 airports and at 13 outside Europe (the United States, the tropics, Asia), October 2026
and the winter of the archives above. 142 838 hours with a report.

Thunderstorm, hour by hour:

| | Said | Thunder in the hour | Within an hour | Seen | CSI |
|---|---:|---:|---:|---:|---:|
| The code at ≥ 20% (rule 1 until 17 Nov 2026), Po valley | 148 | 60 (41%) | 104 (70%) | 250 | 0.18 |
| **The code at any chance** (rule 1), Po valley | 220 | 101 (46%) | 163 (74%) | 250 | 0.27 |
| The code at ≥ 20%, rest of Italy | 230 | 24 (10%) | 60 (26%) | 134 | 0.07 |
| The code at any chance, rest of Italy | 236 | 24 (10%) | 61 (26%) | 134 | 0.07 |
| The code at ≥ 20%, rest of Europe | 105 | 38 (36%) | 63 (60%) | 180 | 0.15 |
| The code at any chance, rest of Europe | 133 | 45 (34%) | 70 (53%) | 180 | 0.17 |
| The code at ≥ 20%, outside Europe | 539 | 49 (9%) | 119 (22%) | 1 090 | 0.03 |
| The code at any chance, outside Europe | 548 | 50 (9%) | 120 (22%) | 1 090 | 0.03 |

And by the day, a day with an hour said against a day with thunder reported: in the Po valley
70 days said and 52 right (74%) with the floor, 109 and 85 (78%) without it, of 157 seen; the
39 days the floor took off the week had a storm in 33. Over all 39 airports 379 days and 225
right (59%) become 436 and 265 (61%), of 824.

**The day's possible storm** (19 Nov 2026, Fase 17.4, §6; `--hazards`, «Il temporale possibile
del giorno»): on the days no hour has the code, an hour with CAPE ≥ 500 J/kg over ≥ 0.1 mm at ≥
20% (or no chance). The summer and October of the 39 airports, the archives with CAPE (the
winter's has none), a day against a day with TS or VCTS in any of its reports:

| Slice (storm days) | The code: said, right, taken, CSI | The level: days added, right | Together: right, taken, CSI |
|---|---|---|---|
| Po valley (157) | 109, 78%, 54%, 0.47 | 30, 60% | 74%, 66%, **0.53** |
| Rest of Italy (58) | 29, 52%, 26%, 0.21 | 39, 41% | 46%, 53%, **0.33** |
| Rest of Europe (125) | 57, 65%, 30%, 0.26 | 52, 56% | 61%, 53%, **0.39** |
| Outside Europe (447) | 195, 57%, 25%, 0.21 | 390, 53% | 54%, 71%, **0.45** |
| All (787) | 390, 64%, 32%, 0.27 | 511, 53% | 57%, 66%, **0.44** |

UTC days, as the table above. On the place's own day, the app's, every slice holds the gain: all
0.27 → 0.42 (775 storm days), the Po valley 0.46 → 0.54, the rest of Italy 0.21 → 0.34, the rest
of Europe 0.24 → 0.37, outside Europe 0.21 → 0.42; the summer 0.27 → 0.43, October 0.22 → 0.39.
The floor: together with the code, CAPE ≥ 300 scores 0.44 (right 55%; in the rest of Europe 51%
against 61%), ≥ 1 000 0.40 (in the rest of Europe it takes 35% of the storm days instead of
53%).

**By the Heidke score** (19 Nov 2026, the external review of Fase 17; the three seasons, the
place's day): a storm day is rare, 13% of the days (6% in the rest of Europe, 25% outside it), so
the CSI is not flattered here, and the HSS goes the same way in every slice: all 0.35 → 0.50, the
Po valley 0.59 → 0.66, the rest of Italy 0.35 → 0.43, the rest of Europe 0.36 → 0.52, outside
Europe 0.22 → 0.39; the summer 0.33 → 0.48, October 0.33 → 0.53, the winter 0.31 → 0.42. By
the UTC day the code and the level together say 1.21 storm days for each one seen (the code
alone 0.51; outside Europe 1.38): a storm day said a little more often than one comes, as a
possibility may be.

The part of the day, on the 507 days the level says (by the place's day): right on the day 50%,
and the storm (TS or VCTS) in a part it names 45%: **91% of the days that are right** (Po valley
95% of 29 days, rest of Italy 88% of 38, rest of Europe 93% of 51, outside Europe 90% of 389).
«The afternoon», said every time, would be right 29%. It names one part on 230 days, two on 151,
three on 86, all four on 40 (in Europe one part on 92 of 118 days; the four are the tropics'). A
first lead day only: the archive is the first hours of every run.

**…and the winter** (counted again on 19 Nov 2026 with step 17.6's archive, December 2025 –
January 2026, the place's day): the code alone 0.20, with the level 0.29; the level's 118 days are
right 31% (the summer's 49%), and when right the storm is in the part named 84% of the time. All
but three of them are outside Europe, where December and January are the tropics' wet season;
in Europe the winter adds three days, in the Po valley none. Over the three seasons, 881 storm
days: the code alone 0.26, with the level 0.40, the level's days right 46%.

- **The chance of rain is not a chance of lightning.** By the chance of a storm-coded hour,
  thunder within an hour: under 5%, 48% of 46 hours; 5–9%, 71% of 24; 10–19%, 64% of 45;
  20–39%, 44% of 75; 40–69%, 29% of 194; 70% and over, 34% of 753. Under 20% in all, 59% of
  115 hours; at 20% or over, 34% of 1 022. It falls as the chance rises: a low chance is a
  summer storm a convection-permitting model puts on the point and an ensemble cannot
  confirm, a high one is a front, or a monsoon, with a storm code in it. What does say
  something is the amount: 5 mm or more under a storm code had thunder within an hour in 93%
  of the hours under 20% and 52% of those over.
- **Where the floor acted.** 115 hours in all, 90 of them at the ten airports ICON-D2 serves
  (the Po valley, Munich, Zürich, Vienna): thunder within an hour in 71% of those, as in the
  hours it kept (70%), and 45 days it left with no storm said, 35 of them with one. Elsewhere
  it dropped 25 hours, with thunder near in 4, and 12 days, 5 with a storm.
- **The code is the ICON family's.** Hours the code said at 20% or over against hours with
  thunder at the station, over the periods each airport has: Bergamo 30 / 46, Verona 30 /
  46, Turin 19 / 53, Linate 19 / 32; Rome 71 / 25 and Naples 69 / 47, most of them in autumn
  and winter, where the code is right one hour in ten; Hong Kong 278 / 95, Delhi 111 / 77. And
  Miami 0 / 142, Atlanta 1 / 78, Chicago 0 / 70, Houston 0 / 64, Denver 0 / 57, Tokyo 0 / 31,
  Kuala Lumpur 20 / 164, Singapore 3 / 67, Oslo 0 / 23, Amsterdam 0 / 18 (§10).
- **CAPE under the code and the lightning potential, measured and not read.** A CAPE floor
  under the code only loses storms (Po valley, CAPE ≥ 500: 34 hours said for 13 right). The
  CAPE is read since 19 Nov 2026 beside the code, never under it: the day's possible storm,
  below. ICON-D2's lightning
  potential at 5 J/kg or more is the surest sign there is, 19 right of 26 in the Po valley and
  24 within an hour, and sees one storm hour in thirteen; added to the code it buys 15 hours
  for 12 right. A variable for 15 hours a summer over seven airports: not asked for.

Freezing rain, the winter (the summer and October have none): rule 2, the code at any chance,
says 34 hours and is right in 12 (35%), 16 within an hour (47%), of 121 seen; with a 20% floor
19 and 7; with an amount of 0.1 mm or more 21 and 8. A floor loses hits and buys no precision.
Deduced from measurable liquid at 0 °C or under: 145 said, 22 right (15%), 34 within an hour.
Per airport, said / right within an hour / seen: Vienna 15 / 13 / 50, Munich 16 / 3 / 8,
Zürich 2 / 0 / 0, Helsinki 0 / 0 / 45, Longyearbyen 0 / 0 / 13 (§10).

**Sky**, 4 380 daylight hours of October with the sun above 15°, dry and without fog, at the 23
airports the satellite sees:

| Sky from | Right | «Overcast» under a visible sun | «Sunny» under a closed sky |
|---|---:|---:|---:|
| The total cover (until 26 Oct 2026) | 55% | 17.5% | 0.1% |
| Low + middle layers | 66% | 6.9% | 0.6% |
| max(low, middle) | 68% | 5.6% | 0.8% |
| **The light the layers take (1, 0.8, 0.3)** | **66%** | **5.8%** | **0.5%** |

The light is chosen over max(low, middle), two points behind it, because it is the formula the
canvas already lights its clouds with: the word and the picture come from one arithmetic. The
ranking holds with the satellite's thresholds moved to 0.6/0.3 and 0.8/0.5.

**The icon from six on** (26 Dec 2026, the committente). The app's own engine and sentence on every day
of the three archives, as tomorrow's row at 18:20: 4 447 days at 26 airports. A wet icon against
something falling from six on, in two reports or more:

| | Wet icons | True | Of the wet days | HSS |
|---|---:|---:|---:|---:|
| Winter, the whole day → from six | 487 → 434 | 90% → **94%** | 66% → 62% | 0.612 → 0.608 |
| Summer | 424 → 353 | 75% → **84%** | 68% → 64% | 0.644 → **0.664** |
| October | 178 → 160 | 88% → **95%** | 67% → 65% | 0.648 → **0.677** |

**The cost**: 73 days lose the icon of a rain or a storm that did come from six on; their sentence says the
night's. 97 lose one that did not.

**The day's chance** (27 Dec 2026, the committente; §6, «The near day's chance»;
`analyze_against_metar.py --day-chance`). The row's number, on its hours from six on, against something
falling at the airport in one of them or more, on the first day of every run. The form was chosen on the
three archives (4 770 days) and the criterion written before the other two periods were downloaded
(`tools/measure_day_chance.py`: February to May and 26 Oct to 24 Dec 2026, 26 airports, 4 672 days):

| | Days | Brier, the highest hour | With the model's vote |
|---|---:|---:|---:|
| The three archives it was chosen on | 4 770 | 0.1174 | 0.1108 |
| **The two periods nobody had looked at** | 4 672 | 0.1144 | **0.1076** (−5.9%) |
| February to May, Po valley / elsewhere | 840 / 2 278 | 0.0721 / 0.1256 | 0.0695 / 0.1202 |
| 26 Oct to 24 Dec, Po valley / elsewhere | 420 / 1 134 | 0.0519 / 0.1463 | 0.0471 / 0.1329 |

On the 1 507 days with a wet hour it said 83% and says 92%, and 91% saw rain.

- **Today and tomorrow alone.** Per lead day, how often a day the model gives 0.1 mm to in some hour saw
  rain: 79, 78, 62, 61, 59, 51, 51% in the Po valley from day 1 to day 7 (summer 70, 69, 49%), 88, 87, 79,
  77, 74, 69, 66% elsewhere. The provider keeps no chance per lead day, so the combination itself is measured
  on the first day; tomorrow takes it because the vote is as good there.
- **The rain of IFS and UKMO as further votes: not taken.** With the same floor they add under 1% to the
  score, for 0.4 calls a fetch.
- **Where it does not gain**: against rain in two hours or more the score is level (0.0974 → 0.0977), worse in
  the Po valley's spring and summer (0.0734 → 0.0788, 0.0915 → 0.0966): the number is the chance that
  something falls, not of a wet day. On today's row from 21:00 on it says a little too much (88% for 83% seen).
- **More skies wear a high number**: of the 4 770 days, the ones whose hours do not earn a wet icon and whose
  chance is a half or more go from 300 to 424, and as many as before of them saw rain (67%).

**The gales** (27 Dec 2026, the committente; `analyze_against_metar.py --gales`,
`tools/measure_gales_heat.py`). «Maltempo»'s gust, 70 km/h, had a source (MeteoSwiss' table) and no check.
Per day of the place, the strongest gust `best_match` said against the strongest seen, at 41 airports and 14
MeteoSwiss stations, October 2025 to April 2026 and June to 24 December 2026, 22 907 days. A METAR reports
the ten minutes before it, so its gale is 70 km/h times *k*, the METAR's share of the true maximum where an
airport has both (Zürich, Geneva): 0.81 as the criterion had it, 0.83 to 0.89 with the days picked fairly.

| Days said at 70 km/h | Said | Seen, k 0.81 / 0.88 / 1 | Of the gales seen, k 0.81 / 0.88 |
|---|---:|---:|---:|
| All | 452 | **82 / 73 / 58%** | 32 / 42% |
| Italy | 156 | 69 / 60 / 39% | 31 / 43% |
| Rest of Europe | 237 | 95 / 85 / 69% | 33 / 45% |
| Switzerland (true maximum, no k) | 59 | 63% | 30% |
| Said the day before, all | 512 | 77 / 68 / 50% | |

- **The gale stays a fact**, today and for tomorrow, and «fino a» keeps its number: the gust seen is 1.09 or 1.01
  times the one said (median, k 0.81 or 0.88), inside the 15% set beforehand.
- **The bar stays 70.** With k at 0.81 a bar of 60 passed the criterion (CSI 0.34 → 0.50 and 0.24 → 0.36); with
  0.88 it loses in Italy, with 0.95 the best is 70, and in Switzerland, where the truth needs no k, it gains nothing
  in the first period and 0.03 in the second. It would ring two and a half times as often (1 125 days for 452) for
  days that had a gale one time in two at best. A change that hangs on a correction is not made.
- **What it misses is the limit**: two gales in three, or more than one in two, come unsaid. In the Po valley it is
  weak both ways, on few days: 27 said, 10 seen (k 0.81), mostly a summer storm's gust on one point.

**The heat** (27 Dec 2026; `analyze_against_metar.py --heat`). A feels-like of 35 °C for two hours against the
bulletin of the Ministry of Health, whose levels are set on each city's mortality: a day of level 2 or 3 in one of
its 27 cities, 2024 and 2025 to choose (5 022 days), 2026 to check (3 186). The levels are onData's archive of the
bulletins (CC-BY 4.0), a truth that is itself a forecast of up to two days.

| Rule | 2024–25, CSI | 2026: said | Right | Of the days at risk | CSI |
|---|---:|---:|---:|---:|---:|
| **35 °C for two hours (the app's)** | **0.49** | 40% | 63% | 83% | 0.56 |
| 34 °C, the second day in a row | 0.48 | 43% | 62% | 87% | 0.57 |
| 35 °C, the second day in a row | 0.46 | 34% | 70% | 76% | 0.57 |
| 36 °C | 0.44 | 30% | 73% | 71% | 0.56 |
| 35 °C after a night of 20 °C or more | 0.42 | 37% | 63% | 76% | 0.52 |
| A mean of the day of 27 °C | 0.41 | 46% | 55% | 83% | 0.50 |

- **The bar stays 35, by its measure**: the best of the 43 tried on the years it was chosen on, and none beats it by
  the 0.05 set beforehand on the third. The bar came from DWD's levels, written for another index; it holds here. It
  rings on 5% of the days of level 0, 44% of level 1, 71% of level 2 and 84% of level 3.
- **Where it does not hold**: one number for every city, where the risk is each city's own. On the southern coasts
  most of what it says is a usual summer (Reggio Calabria right 20% of the time, Messina 22%, Catania 31%, Naples
  33%), and in the hills it says too little (Campobasso 33 days of 108, Perugia 66 of 129). A bar that knows the
  place's own summer is a rule to write and to check on a summer nobody has looked at.
- **How often it rings**: 29% of the days of three summers (25 May to 20 September), Rome 49% (57, 40 and 76 days),
  Milan 31%; 85% of those days are in spells of three or more. **So a heat that lasts does not ring every
  day** (the committente, the same day; `AlertEngine.HEAT_QUIET_DAYS`): when it begins, every three days, and in
  between the day it first reaches a perceived 38 °C for two hours. Of the 391 spells of level 2 or 3, told on one
  of their days or the day before:

  | The notification | A summer and a city | Rome | Milan | Spells told |
  |---|---:|---:|---:|---:|
  | Every heat day (until 27 Dec 2026) | 34.0 | 58 | 37 | 86% |
  | **Every three days, or at 38 °C** | **15.2** | **23** | **17** | **83%** |
  | Every three days | 14.1 | 21 | 15 | 81% |
  | Every four days, or at 38 °C | 12.7 | 19 | 14 | 77% |

  The page, its sentence and the summaries say the heat every day, as before.

**The sentences after the review** (26 Dec 2026, the committente). The app's own engine on the same
archives read at 07:20, 13:20 and 18:20 with a week ahead of them (4 216 days, 12 648 readings, the day's own
forecast; no quarters, no gusts, the feels-like rebuilt from air, humidity and wind), before and after the
changes of that day:

| | Before | After |
|---|---:|---:|
| Evenings before a day whose icon is a danger that do not name it | 151 of 199 | **22** |
| Summer mornings at the Italian airports whose sentence is the heat | 57% | **27%** |
| Mornings that begin wet and stop: another umbrella hour today, unsaid | 35 of 223 | **0** |
| Cards that say the sky's word alone, morning / midday / evening | 31 / 41 / 39% | **20 / 23 / 24%** |
| Days ahead with a sky for an icon and a chance of 50% or more | 382 | **254** |
| Evenings already dark whose row draws a sun | 853 of 1 462 | **0** |
| Wet days ahead whose sentence opens on the sky | 70% | **5%, a frost** |
| Days ahead told in four clauses or more | 9% | **1%** |

The 22 are evenings of rain now, an umbrella tonight or a nearer danger. A storm said for tomorrow was
heard on 66 of 119 days (55%), the icon's own share: a possibility, and said as one. The pauses were true: on
31 of the 34 it rained again.

**Two rules measured that day and left out.** *The fog before sunrise*, for a winter's fog from six to
eight that the hours of light vote out of «Sereno al mattino» (`--early-fog`): said for two foggy hours
or more it is seen 30 times in 62 (48%), under the 62% of «Nebbia al mattino» (73 of 118), and lengthens the
sentence; the strip shows it. *Two hours of freezing rain to label the day* (`--hazard-hours`): seen 1 day in
7 with one hour, 7 in 8 with more, on fifteen days in all and none in Italy, where heavy rain and heavy
snow are as good with one hour (14 of 14); the icon from six on answers the case that asked for it.

**Mist** (1–5 km, where the engine says no fog), 2 377 hours seen: the model's visibility says it
3 400 times and is right 741 (CSI 0.15); with a humidity 0.15, with a witness 0.10. Left out (§10).

**Rain** (26 Oct 2026, measured with `best_match`'s probability as the archive kept it, downloaded by
the workflow `Measure against METAR`), 47 of the 48 airport-periods: an hour is wet when a METAR inside
it reports something falling at the station.

| An hour is wet when | Said | Right | Missed | False | CSI |
|---|---:|---:|---:|---:|---:|
| ≥ 0.1 mm, any probability | 8 033 | 5 649 (63%) | 3 249 | 2 384 | 0.50 |
| **≥ 0.1 mm and ≥ 20% (the engine)** | **6 756** | **5 110 (57%)** | **3 788** | **1 646** | **0.48** |
| ≥ 0.1 mm and ≥ 30% | 6 336 | 4 907 (55%) | 3 991 | 1 429 | 0.48 |
| ≥ 0.1 mm and ≥ 50% | 5 493 | 4 443 (50%) | 4 455 | 1 050 | 0.45 |
| Probability ≥ 40% alone | 7 933 | 5 523 (62%) | 3 375 | 2 410 | 0.49 |
| Probability ≥ 50% alone (IMPROVER's node) | 7 027 | 5 119 (58%) | 3 779 | 1 908 | 0.47 |
| The engine, with IMPROVER's drizzle (visibility < 5 km or low cloud ≥ 85%) | 5 949 | 4 620 (52%) | 4 278 | 1 329 | 0.45 |

The 20% floor stands: it sits on the plateau (0.48 from 20% to 30%), the hours it removes under it
are a trace more often than rain, and a floor of none would trade 738 more false hours for 539 more
right ones. Deciding by the probability alone, as IMPROVER does, is no better at any floor. IMPROVER's
drizzle condition is left out: the 807 drizzle hours it would remove were wet 61% of the time (the
ones it keeps, 76%). And «likely» (nothing measurable at ≥ 60%) was wet in 49% of 1 134 hours (37%
at 60–69%, 42% at 70–79%, 61% from 80%): a possibility, as rule 4 draws it, and not a forecast of
rain, so its word became «possibile» / «possible» the same day. Understating the hours from 80% is
the smaller fault than promising rain on the others.

**Phase**, 4 995 hours with precipitation in the METAR and in `best_match`: right 94%; the
witnesses' majority, on the 4 720 where they had a phase, 95%. Left to `best_match` (§10).

**Showers** (19 Nov 2026, Fase 17.6; `tools/analyze_against_metar.py --showers` on the three
`hazards-*` archives, which carry `showers` and CAPE: the summer and October of 2026 and the
winter of 2025-26, the last downloaded that day). On the hours rule 3 calls rain and the airport
saw wet, the storm-coded hours out (they are rule 1's), against SH or TS at the station in the
hour; Europe, and the airports outside it that write ICAO METARs (the United States' do not
write SH). Until that day a rain was a shower when `showers` was at least half of the liquid,
and `showers` changes with the model: ICON-D2 resolves convection and its column is almost
empty (1.5% of the total at Milan over 92 days, against ICON-EU's 25%), so in the north of Italy
the same event was «Pioggia» on days 1-2 and «Rovesci» from the third. CSI, with the hours said
in brackets; since 19 Nov 2026 beside it the Heidke skill score (HSS), and the CSI of saying
«Rovesci» over every rain, which is the share of the rain hours that are showers («Always»):

| Slice, season (SH/TS seen) | Always | `showers` ≥ half (until 19 Nov 2026): CSI / HSS | CAPE ≥ 100 or a 1-2 h episode | **…the episode with CAPE ≥ 10** |
|---|---:|---:|---:|---:|
| Po valley, winter (0) | 0.00 | 0 / 0 (5) | 0 / 0 (52) | **0 / 0 (0)** |
| Po valley, summer (45) | 0.34 | 0.34 / 0.28 (38) | 0.40 / 0.25 (77) | **0.38 / 0.22 (74)** |
| Po valley, October (7) | 0.03 | 0.00 / −0.04 (12) | 0.12 / 0.16 (60) | **0.14 / 0.21 (49)** |
| Rest of Italy, winter (105) | 0.13 | 0.17 / 0.11 (352) | 0.16 / 0.12 (228) | **0.16 / 0.12 (205)** |
| Rest of Italy, summer (7) | 0.37 | 0.39 / 0.06 (18) | 0.32 / −0.11 (18) | **0.32 / −0.11 (18)** |
| Rest of Italy, October (18) | 0.20 | 0.19 / 0.00 (64) | 0.21 / 0.04 (73) | **0.22 / 0.05 (71)** |
| Rest of Europe, winter (143) | 0.10 | 0.07 / 0.05 (111) | 0.11 / 0.12 (139) | **0.10 / 0.12 (71)** |
| Rest of Europe, summer (499) | 0.33 | 0.06 / 0.03 (79) | 0.38 / 0.34 (454) | **0.38 / 0.36 (418)** |
| Rest of Europe, October (157) | 0.15 | 0.04 / −0.01 (63) | 0.17 / 0.17 (145) | **0.17 / 0.19 (103)** |
| ICON-D2's ten airports, winter (43) | 0.04 | 0.04 / 0.07 (7) | 0.06 / 0.07 (65) | **0.02 / 0.04 (1)** |
| ICON-D2's ten airports, summer (171) | 0.47 | 0.16 / 0.09 (47) | 0.44 / 0.28 (168) | **0.44 / 0.30 (152)** |
| ICON-D2's ten airports, October (63) | 0.16 | 0.00 / −0.06 (12) | 0.11 / 0.01 (82) | **0.10 / 0.04 (54)** |
| Europe, winter (248) | 0.08 | 0.13 / 0.15 (468) | 0.13 / 0.14 (419) | **0.13 / 0.17 (276)** |
| Europe, summer (551) | 0.34 | 0.10 / 0.06 (135) | 0.38 / 0.32 (549) | **0.38 / 0.34 (510)** |
| Europe, October (182) | 0.13 | 0.07 / 0.02 (139) | 0.17 / 0.15 (278) | **0.17 / 0.18 (223)** |
| Outside Europe, winter (160) | 0.44 | 0.33 / 0.17 (133) | 0.43 / 0.08 (288) | **0.42 / 0.07 (287)** |
| Outside Europe, summer (949) | 0.61 | 0.22 / 0.02 (385) | 0.60 / 0.14 (1 326) | **0.60 / 0.16 (1 317)** |

The rule of 19 Nov 2026 is the last column (rule 3). The step was to take the middle one if it
doubled the summer at ICON-D2's airports without going under the old rule in any winter slice:
it doubles it, and goes under by 0.01 in the rest of Italy, while in the Po valley in winter,
where two months of METARs report no SH or TS at all, its short episodes call 52 hours of 996
«Rovesci» (5 before). The episode counts only in air with some energy: the guard was added after
the winter was seen, and the committente chose it on these numbers; at 25 J/kg the winter is the
same and the summer a little lower (0.40 at ICON-D2's airports, 0.37 in Europe). In winter no
rule is worth much (0.13 in Europe for all three), and the last column is
within one or two hits of the old one in every slice. The engine's episode is the run of hours
with a measurable, probable amount; the same run on the model's amounts alone scores within 0.02
of it in the summer (storm hours included).

**The same table by the Heidke score** (19 Nov 2026, the external review of Fase 17). The CSI
counts no right «no», so where the event is frequent it rewards saying it often, and saying it
always scores its frequency: in summer a third to a half of the rain hours are showers, and
«Rovesci» on every rain would score 0.34 in Europe and 0.47 at ICON-D2's airports, the latter more
than the rule chosen. The HSS is the share of the hits beyond those chance would make with the
same frequencies, 0 for «always» and for «never». Read so, the choice of 19 Nov 2026 holds: in
Europe the rule is the best of the three columns, or level with the best, in every season (summer
0.06 → 0.34, October 0.02 → 0.18, winter 0.15 → 0.17), and the energy floor on the episode is
worth its place by this score too (Europe's winter 0.14 without it, 0.17 with it). It is a skill
of the rule and not of the season. What the CSI hid: the **Po valley's summer** gets worse, 0.28
→ 0.22, saying «Rovesci» 74 times for 45 seen (CSI 0.34 → 0.38 only because it says it twice as
often); **outside Europe in winter**, 0.17 → 0.07; the rest of Italy's summer, seven showers in
eighteen hours, says nothing either way. No single floor wins everywhere: the shape alone is the
best in the Po valley's summer (0.33), CAPE ≥ 50 or the shape at ICON-D2's airports (0.34). With
one summer of each, a rule per region would be tuned on noise; the limit is said in §10, and
`--showers` prints the HSS, the bias and «always» beside every CSI since that day.

**Possible showers** (6 Dec 2026; `tools/analyze_against_metar.py --possible-showers` on the
three `hazards-*` archives). On the hours rule 3 calls rain, the storm- and ice-coded ones out,
how often the airport saw something fall in the hour, by class: the light showers under 60% (the
shower by rule 3's own CAPE and episode), the other showers, the rain that is not a shower under
60% and under 1 mm, and the hours rule 4 calls «Pioggia possibile». Europe only, on the hours
with two METARs, so that every class is seen the same way:

| Slice (hours of «Rovesci possibili») | «Rovesci possibili» | Other showers | Rain, < 60% and < 1 mm | «Pioggia possibile» |
|---|---:|---:|---:|---:|
| Po valley (113) | **33%** | 57% | 56% | 27% |
| Rest of Italy (293) | **24%** | 55% | 49% | 44% |
| Rest of Europe (279) | **44%** | 60% | 57% | 41% |
| Europe, winter 2025-26 (174) | **31%** | 63% | 55% | 50% |
| Europe, summer 2026 (328) | **32%** | 58% | 53% | 30% |
| Europe, October 2026 (183) | **39%** | 53% | 59% | 47% |
| **Europe (685)** | **34%** | 58% | 55% | 39% |

Below one in two in every slice of at least fifty hours, and level with the hours the app has
called a possibility since 26 Oct 2026; the slices where it is not, on fewer hours, are in §10.
**The day**: the days that these hours alone label «Rovesci» (1 mm or three hours, step 2 of §6),
on the place's day, the storm and ice days out, saw rain on 9 of 10 in the Po valley, 14 of 20
in the rest of Italy and 22 of 22 in the rest of Europe (87%); the days where they do not reach
the label, on 63%; the days labelled by other rain, 97%. So the hour is a possibility and the
day a shower (`WmoCode.ofDay`). Where the light showers came from: the shower is rule 3's since
19 Nov 2026; a chance under 60% is the NWS's line, rule 4's; under 2.5 mm/h is the AMS's light
rain, the engine's 80 — no threshold of its own. A first count the same day, over all the
showers of the light class under 1 mm, found the same (Europe 45%, the Po valley 30%, the rest
of Italy 22%).

### The sky of three models (22 Nov 2026)

Fase 18.3, `tools/analyze_against_metar.py --sky-blend`, the criterion written in `PLANNING.md`
(«Fase 18», «I criteri, scritti prima dell'estate») before the summer was downloaded, and met
there. The daylight hours of the first day with the sun above 15° and no precipitation or fog
seen; the sky from the light the layers take (`opacity`), against the satellite's clearness; the
mean of each number of `best_match`, IFS and UKMO, a model counting only whole and a copy of
`best_match` once.

| Summer 2026, 25 489 hours | Right | Heidke | Said: sun / some / none | «None» under a sun seen |
|---|---:|---:|---|---:|
| `best_match` (the app until then) | 76.5% | 0.33 | 75 / 14 / 11 | 3.3% |
| ICON-EU | 71.7% | 0.32 | 67 / 21 / 12 | 3.9% |
| ICON-D2 (13 338 hours) | 71.9% | 0.31 | 68 / 18 / 14 | 5.1% |
| IFS | 82.7% | 0.37 | 86 / 7 / 7 | 1.7% |
| UKMO | 81.6% | 0.35 | 85 / 8 / 7 | 1.9% |
| KNMI, DMI (20 341 hours) | 76.1%, 76.3% | 0.31 | 80 / 3–4 / 16–17 | 6.5%, 5.8% |
| **The mean of three** | **83.6%** | **0.44** | 83 / 12 / 5 | **0.6%** |
| *Seen by the satellite* | | | *83 / 13 / 4* | |

- **By group**: the Po valley 79.3% → 88.3% (Heidke 0.29 → 0.34), elsewhere 75.4% → 81.8%
  (0.34 → 0.45). In October (5 112 hours) 66.1% → 77.6% (0.37 → 0.50), the Po valley 67% → 81%,
  «none» under a sun seen 5.8% → 1.0%.
- **The mean with KNMI and DMI too** scores the same (83.7%, 0.44): not worth two models that run
  two and a half days over Europe only.
- **From the second day**, on the total cover alone (the runs carry no layers): the mean wins on
  every day of the summer, right 65.1% → 71.1% on the first and 56.0% → 67.0% on the seventh.
- **Against the METAR's okta**, the number of the tile and of the Sky's verdict: 2.77 → 2.22 okta
  by day and 2.92 → 2.22 by night, the class right 22% → 34% and 26% → 34% (summer).

### The morning's frost (1–2 Dec 2026)

Fase 19.1 and 19.2, `tools/measure_frost.py` (workflow `Measure frost`) and
`tools/analyze_frost.py`, the file `tools/measurements/frost-2025-10-01-2026-11-30.json.gz`.
27 MeteoSwiss stations in four slices (Insubria, the edge of the Po plain, under 400 m: Stabio,
Magadino, Lugano, Locarno-Monti, Grono; the plateau, 300–600 m, twelve; the inner valleys under
700 m, six; the mountains over 1 000 m, four). The night from 18:00 to 10:00, local time. Seen:
**A**, the air at 5 cm over grass at 0 °C or less in some hour (`tre005hn`); **B**, the same with
the dew point at 2 m no more than 1 °C under it, the air wet enough to lay ice. The forecast as
the app reads it: `best_match`'s air and wind, the cover of three models (`best_match`, IFS,
UKMO), the archive's first hours of every run («day 1») and the runs of the day before
(`previous_day1`). The rule chosen on the winter 2025-26 (October to April), read on the autumn
2026 (October and November).

The nights seen (A, and the air at 2 m at 0 °C or less): Insubria 379 and 193 of 1 055 in the
winter, 60 and 20 of 300 in the autumn; the plateau 1 263 and 703 of 2 531, 134 and 61 of 720; the
valleys 678 and 387 of 1 266, 84 and 35 of 358; the mountains 710 and 623 of 844, 156 and 117 of
240. In Insubria the ground freezes twice as many nights as the air in the winter, three times in
the autumn.

| Target A, Heidke (POD / FAR) | The air at 0 °C (the app until 19.2) | **The rule, day 1** | The rule, the day before |
|---|---|---|---|
| Insubria, winter | 0.29 (0.24 / 0.00) | **0.60** (0.68 / 0.21) | 0.57 |
| Insubria, autumn | 0.17 (0.12 / 0.00) | **0.54** (0.52 / 0.24) | 0.55 |
| The plateau, winter | 0.46 (0.48 / 0.04) | **0.68** (0.80 / 0.13) | 0.63 |
| The plateau, autumn | 0.50 (0.39 / 0.02) | **0.74** (0.73 / 0.16) | 0.59 |
| The valleys, winter | 0.25 (0.27 / 0.02) | **0.58** (0.68 / 0.10) | 0.55 |
| The valleys, autumn | 0.25 (0.18 / 0.00) | **0.56** (0.56 / 0.23) | 0.53 |
| The mountains, winter | 0.50 (0.76 / 0.00) | **0.71** (0.94 / 0.04) | 0.71 |
| The mountains, autumn | 0.46 (0.56 / 0.02) | **0.71** (0.85 / 0.07) | 0.72 |

- **Target B** goes the same way on the plain and the valleys (winter 0.34 → 0.60, autumn
  0.33 → 0.62) and does not in the mountains' winter (0.40 → 0.43, bias 1.20): §10.
- **The drop** (plain and valleys, day 1, winter → autumn, each with its best wind cap): 0 → 0.38 / 0.36, 2 → 0.47 / 0.46,
  4 → 0.60 / 0.55, **5 → 0.64 / 0.62, 6 → 0.64 / 0.64, 7 → 0.64 / 0.66**, 8 → 0.63 / 0.60,
  10 → 0.60 / 0.56; Insubria's autumn 0.48 at 5, 0.54 at 6, 0.62 at 7. Five was chosen first on
  `best_match`'s own cover (19.1: 0.64 / 0.65 at 5 and 6 on the winter) and fell away in
  Insubria's autumn on the cover the app reads, which is rarely cloudless; six by the
  committente (2 Dec 2026), as good or better everywhere but the mountains' winter (0.71 against
  0.73), and still under the ground's frequency (bias 0.86), where seven says the frost as often
  as the ground freezes.
- **The wind**: a cap from 10 km/h up scores within 0.01 of none; the fog's 12 km/h is kept, one
  physics for both. **The dew point**: a condition `t − dew point ≤ d` never entered the best
  rules. **The model's surface** (`soil_temperature_0cm`, day 1 only: the runs of the day before do
  not carry it): Insubria 0.49 / 0.44, the plain and valleys 0.47 / 0.45, under the rule.
- **The morning** (9 Dec 2026, the committente, after a «brina» at Cavenago that the morning did
  not keep; `tools/analyze_frost.py --morning`, `PLANNING.md`, «La brina del mattino: la variante
  misurata»). The sentences promise the morning, and target A is the night: target **M** is the
  grass at 0 °C or less from two hours before the station's dawn to one hour after. The rule
  reads M as well as A, and says it as often as it happens (Insubria's winter, day 1: Heidke 0.62,
  FAR 0.26, bias 0.99; on the nights whose forecast air stays over zero, those of «brina», 0.54,
  FAR 0.34). A rule that asks the ground frozen in those same hours (one, two or three hours
  before dawn) cuts the false alarms and loses more mornings: 0.59, 0.48 on the nights of «brina»,
  worse in all four of Insubria's cells; the forecast's frost of the small hours says the morning's
  better than the forecast's dawn, whose cloud and air are hours off. Stricter in other ways is no
  better either: k = 5 the same score with fewer alarms and fewer frosts (0.54, FAR 0.26, bias
  0.76), two frosty hours in a row better in the autumn and worse in the winter, the air within
  3 °C of its dew point far worse (0.35). The rule stays as it is.
- **The deposition** (13 Dec 2026, the review of the day's sentence; `tools/analyze_frost.py
  --brina`, `PLANNING.md`, «La frase del giorno dopo la review»). «Brina» promises ice laid on the
  glass, which needs the ground under the air's frost point; the rule reads no humidity. Tried on
  the nights of «brina» (the forecast air over zero all night): the rule with the ground estimate
  no more than `d` degrees over the frost point of the forecast dew point (Magnus over water and
  over ice) in the same hour, `d` from 0 to 6, against target B (and B0, the dew point not under
  the ground). On the plain and the valleys the frozen ground is nearly always a saturated one
  (Insubria 255 of 288 brina nights, the plateau 647 of 662, the valleys 478 of 494), and the
  forecast dew point takes away more true nights than false ones: `d` = 0 is worse everywhere
  (Insubria's winter 0.45 → 0.42, its autumn 0.44 → 0.35, the valleys 0.48 → 0.39), from `d` = 3
  nothing moves (the plain and valleys 0.50 → 0.51). Only the mountains' dry winter air gains a
  little (0.41 → 0.44 at `d` = 2, bias 1.15 → 1.04), and their autumn loses (0.60 → 0.58). The
  false «brina» of the plain comes from the forecast cover and wind, not from the air's moisture.
  The rule stays as it is.

### Raining now: the radar against the hero (27 Dec 2026)

In the app since the same day (§5). The Protezione Civile's radar
mosaic (IT-DPC-SRI, 1 km, an image 10 or 20 minutes old as on a phone) against the hero's own «it is
raining», at 24 Italian airports, 196 235 METARs of June–August and October–December 2025. The rule (the
strongest rain within 5 km from 0.5 mm/h, the app where the radar does not see) was chosen on four months and
checked on August and December: CSI **0.55 against 0.40**, right 70% against 59%, 72% of the rains seen
against 55%. In August the hero sees 35% of the rains under way, the radar 83%. It does not help in the Po
valley's December (0.52 against 0.56), whose drizzle it hears about one time in four. Read as a forecast the same image
is ahead at 30 minutes (0.50 against 0.40) and level at 60 (0.42). `tools/measure_radar.py`,
`analyze_against_metar.py --radar`; `PLANNING.md`, «Il radar: R1, il risultato». Snow was too little to judge (18 reports, 17 seen).

**By the reserve** (29 Dec 2026): the files of the platform's own site hold the same rain in steps of 100/255 mm/h, so the bar of 0.5 falls on 0.59. The criterion,
written first: in the months of control still ahead of the app alone, both in what is right and in what is seen. It is: right **72%** and seen **69%** against 59% and
55%, CSI 0.54 (the service's image 70%, 72%, 0.55), ahead in every slice but the same one, the Po valley's December (0.50 against 0.56, the service's 0.52). The measurement rounds the
archive's image and does not smooth it as the files do on the sides of a shower; on the one image had by both roads (27 Dec 2026, 16:50 UTC, the whole of Italy) the two say the same of
99.4% of the squares, and where they differ it is the service that has a rain of 0.5 to 0.6.

### The radar's drizzle: between 0.1 and 0.5 mm/h (30 Dec 2026)

Measured and **not adopted**. Under 0.5 mm/h the radar says dry and takes the model's rain away: on the evening of 30 Dec 2026 it measured 0.21 mm/h over a drizzle
at Novegro. The rule tried, one and chosen before: from 0.1 to 0.5 within 5 km the radar decides nothing and the model's word stands. On the months nobody had looked at (`radar-soon`:
June–August 2024, January–May and September 2025; 24 Italian airports, 305 822 METARs). The criterion, written first, asked that in the moments the rule changes something fall at least half of the
times, and 40% in every slice:

| 0.1–0.5 mm/h within 5 km: something falls | the model has rain (what the rule changes) | the model is dry |
|---|---:|---:|
| all | **48%** of 1 820 | 14% of 8 328 |
| Po valley, January–March | 77% of 344 | 38% of 872 |
| Po valley, April–September | 42% of 278 | 11% of 1 957 |
| elsewhere, January–March | 49% of 693 | 27% of 1 514 |
| elsewhere, April–September | **30%** of 505 | 6% of 3 985 |

The other two conditions hold: CSI 0.529 → 0.543, right 69.0% → 67.2%, seen 69.4% → 73.9%. «It rains from 0.1 up», which is what a hero that always agrees with the map would take, is right 52% of
the times (CSI 0.463). The season and the place part the good cases from the bad ones, perhaps because a faint rain dries up in a warm air (not measured): the Po valley's winter is where a rule may be, and it
wants months nobody has looked at. So under 0.5 mm/h **the map draws it and names it in its scale**, and the hero did not read it until the day after (next section).
`analyze_against_metar.py --radar-drizzle`; `PLANNING.md`, «La pioviggine del radar».

### The models' votes on the rain of now (31 Dec 2026)

From a drizzle at Cavenago di Brianza that the page called fog: 0.39 mm/h on the radar, nothing in ICON-D2, rain in all four witnesses. Chosen on 2024-25 and **decided on the models in use**: 13 May to 29 Dec 2026,
all of it after ECMWF's cycle 50r1 (12 May 2026), because Open-Meteo's archive keeps what each version said then («not suitable for long time series due to model version changes over time»). An image every three hours for the first table, every METAR for the second; the 90% interval draws the
days again with all their airports.

| With the radar: 0.1–0.5 mm/h is rain if half of the models have it | before | since: right / seen / CSI | difference of CSI (90%) |
|---|---:|---:|---:|
| Italy, 24 airports, 40 106 reports | 66% / 70% / 0.515 | 64% / 77% / **0.537** | +0.022 (+0.011, +0.033) |
| Po valley, October–December | 79% / 68% / 0.579 | 78% / 80% / 0.658 | +0.079 (+0.051, +0.108) |
| Po valley, May–September | 57% / 87% / 0.527 | 53% / 90% / 0.500 | −0.027 (−0.044, −0.010) |
| Elsewhere, October–December | 66% / 67% / 0.502 | 65% / 72% / 0.516 | +0.014 (+0.004, +0.024) |
| Elsewhere, May–September | 53% / 70% / 0.431 | 51% / 73% / 0.426 | −0.006 (−0.017, +0.006) |

The year of 2024-25 says the same, 0.523 → 0.542 on 510 839 reports. **Where it does not hold**: the Po valley's warm months, a little worse. One rule for the year all the same: a bar lowered to 0.1 with no votes
falls to 0.33 there.

The second table is of **half** of the models, the rule of the morning: since the evening of the same day it takes **more than half** (next section).

| With no radar: rain if half of the models have it | before | since: right / seen / CSI | difference of CSI (90%) |
|---|---:|---:|---:|
| Italy, 257 251 reports | 54% / 48% / 0.339 | 48% / 70% / **0.401** | +0.063 (+0.050, +0.075) |
| Po valley, all | 82% / 51% / 0.459 | 63% / 76% / 0.520 | +0.062 (+0.042, +0.082) |
| Rest of Europe (**not adopted**) | 69% / 59% / 0.463 | 62% / 69% / 0.486 | +0.022 (+0.016, +0.029) |

The criterion let what is right fall by five points at most: in Italy it falls by 3.0 with the four witnesses and 5.3 with ICON-2I, kept because its own criterion was the CSI and three tenths decide nothing; in the rest of Europe by 7, so there the rule
is not used. **The cost, said**: with no radar the Po valley's «it rains» is wrong four times in ten, where it was two. `--current`, `--now-votes`, `--radar-votes`; `PLANNING.md`, «Le misure e i modelli che cambiano».

**On the ICON of today alone** (1–29 Dec 2026, after its native grid; §12): with the radar 0.541 → 0.599, +0.058 (+0.015, +0.100), right 77% → 76%, seen 64% → 74%; with no radar in Italy 0.372 → 0.443, +0.071 (+0.046, +0.097), right 57% → 52%, seen 52% → 75%; in the rest of
Europe right falls by 6.3 points and it stays out. The tables above hold months of the ICON before, and the warm ones are all of them.

### A light rain on the radar (1 Jan 2027)

From Segrate, 18:10: the top said rain under a dry, overcast sky. The radar had seen 1 to 1.5 mm/h over the whole area since 17:45, and of the six models one (IFS) had 0.1 mm in the hour. Linate, Malpensa and Turin reported nothing falling, Malpensa under 1.2 mm/h from a cloud
at 1,700-2,600 m. It is rain that dries up in the air: NOAA's MRMS, which corrects it with a model's humidity, calls it «false light precipitation» (inside.nssl.noaa.gov/mrms/?p=219).

**The rule**, from two principles and no threshold of its own: what is light is doubtful, up to where the app's light rain ends (2.5 mm/h), and one model is no witness (the fog's rule; IFS has too much light rain by ECMWF's own account). Measured on December 2026, every half hour,
24 airports, 31 331 reports, 2 002 with something falling:

| 0.5–2.5 mm/h is rain | right | seen | CSI | difference (90%) |
|---|---:|---:|---:|---:|
| always (before) | 73.6% | 72.2% | 0.573 | |
| **with two models** | **76.9%** | 68.7% | 0.570 | −0.003 (−0.019, +0.004) |
| with one | 75.4% | 71.0% | 0.576 | +0.003 (−0.003, +0.008) |
| with half of them | 78.1% | 65.9% | 0.556 | −0.017 (−0.043, −0.002) |

Something falls, by how many models have rain:

| radar | 0 | 1 | 2 | 3 or more |
|---|---:|---:|---:|---:|
| 0.5–2.5 mm/h | 30% of 79 | 47% of 96 | 56% of 113 | 79% of 720 |
| 2.5 and more | 38% of 24 | 72% of 36 | 66% of 70 | 87% of 570 |

**Of the 175 rains it takes away, 69 were falling (39%)**. Of the criterion's four conditions it meets three (under half of those cases, at most five points of what is seen, no slice clearly worse) and **misses one by three thousandths**: a CSI that does not fall. It is a draw, and it enters as one: what is said is right more often, and
fewer rains are seen. With one model the CSI is a hair better and the evening it comes from stays wrong. **Where it does not gain**: outside the Po valley, 0.504 → 0.494 (−0.032, +0.003), against 0.699 → 0.705 (−0.006, +0.027) in it. The candidate was «half of them» until the archives of
2024-25 and of May–November 2026, of the models before, showed it loses nine rains in a hundred; changed before December was read. The warm months, whose showers the models miss, are not measured on the models in use: on those of before, May–November, CSI 0.534 → 0.559.
`tools/measure_radar_light.py`, `analyze_against_metar.py --radar-light`; `PLANNING.md`, «Il radar sopra Segrate».

### The top and the hour under way (31 Dec 2026)

Could the top say rain over an hour under way that is dry? Not in the strip, whose «Ora» is the top's; but in the ribbon, today's row and its first hour, whose row was the forecast's. 1–29 Dec 2026, 24 Italian airports, 4 993 moments with the radar and 32 383 without.

- **With the radar** the two disagreed that way in 2.2% of the moments (1.8% before the votes), and something fell in the hour 72% (65–80) of the times: the hour was wrong. The hour that follows the top, both ways: CSI 0.426 → 0.577, right 66% → 85%, seen 55% → 65%; on the report after, which the radar had not seen, +0.147 (+0.096, +0.206).
- **With no radar** it was the top. With half of the models, a rain its own model did not have was there 36% (30–41) of the times, and 18% where KNMI and DMI are missing, the south and the islands. With **more than half**, 53%, 41% there. All the reports:

| With no radar, Italy | right | seen | CSI |
|---|---:|---:|---:|
| the place's own model | 57% | 52% | 0.372 |
| at least half | 52% | 75% | 0.443 |
| **more than half** | **64%** | 60% | **0.452** |

### Every hour by the votes (31 Dec 2026)

In Italy, 24 airports, 1–29 Dec 2026, 16 644 hours, 1 308 with something falling. More than half of the models against the hour's own at 20%. «Ahead» is how old the run is; the chance is the last run's at every distance, for both.

| Ahead | before: right / seen / CSI | since | difference (90%) | false hours |
|---|---:|---:|---:|---:|
| the last run | 63% / 53% / 0.409 | 71% / 57% / **0.461** | +0.053 (+0.029, +0.077) | 403 → **301** |
| a day | 63% / 51% / 0.395 | 68% / 48% / 0.388 | −0.006 (−0.032, +0.019) | 387 → 294 |
| two days | 59% / 53% / 0.385 | 59% / 52% / 0.383 | −0.002 (−0.027, +0.031) | 492 → 476 |

So the six are used for the next 24 hours and no further: a day ahead it gains nothing, and in the south and the islands it loses (0.289 → 0.246, −0.042 (−0.080, −0.007)). **Where it does not gain** in the first day either: the south and the islands (0.287 → 0.295), where KNMI and DMI do
not reach some of the airports. **The day**: with the possible hours counted in it, 61% of the days with two hours of rain are said against 53%, right 91% against 90%; left out of it they gain nothing. The day's mean amount goes from 0.94 to 1.09 mm.

**After them, two of three** between the hour's own, ICON-2I and IFS at 20% (rule 3c):

| Ahead | before: right / seen / CSI | two of three | difference (90%) | false hours |
|---|---:|---:|---:|---:|
| the last run (not used) | 63% / 53% / 0.409 | 65% / 59% / 0.452 | +0.043 (+0.030, +0.053) | 403 → 411 |
| a day | 63% / 51% / 0.395 | 64% / 56% / **0.425** | +0.030 (+0.009, +0.047) | 387 → 401 |
| two days | 59% / 53% / 0.385 | 60% / 56% / **0.406** | +0.021 (+0.011, +0.031) | 492 → 493 |

In no zone worse: the south and the islands 0.289 → 0.295 and 0.246 → 0.260. With no chance at all in either rule, which here is fresher than it would have been, the gain is the same (+0.030, +0.028). **Where it does not hold**: the first ten days of December a day ahead, on 107 hours of rain (0.248 → 0.217). The two rules disagree on
3.2 hours in 100, so an hour that comes within the day can change with the rule: between a day before and the last run an hour changes 3.7 times in 100, where with the own model alone it was 3.0. `--hour-votes`; `PLANNING.md`, «Ogni ora coi voti, in Italia».

### The temperature of the days ahead (31 Dec 2026)

From the second day an hour's temperature is the place's own model's drawn towards the mean of itself, counted twice, of ECMWF's and of the Met Office's: not at all within 24 hours of the report, in a straight line to the whole of it at
72 (`ModelMean.temperature`). The feels-like moves by as much, and the day's high and low by as much as the extremes of its hours. The states read the model's own. The recipe was chosen among three on the seen periods (27 842 days);
**decided on 26 Oct – 29 Dec 2026**, never looked at, 26 airports, days 4 to 7, the high and the low each on its own:

| | before | since | difference (90%) |
|---|---:|---:|---:|
| High, all | – | – | −0.03 °C (−0.05, −0.01) |
| High, Po valley / elsewhere | 1.72 / 1.37 | 1.59 / 1.38 | −0.13 (−0.19, −0.07) / +0.01 (−0.01, +0.04) |
| Low, all | – | – | −0.12 °C (−0.14, −0.09) |
| Low, Po valley / elsewhere | 1.42 / 1.87 | 1.39 / 1.73 | −0.03 (−0.08, +0.02) / −0.15 (−0.18, −0.11) |

**On the ICON of today alone** (runs from 1 Dec 2026, after its native grid; §12): the low −0.10 °C (−0.14, −0.05), confirmed; **the high +0.00 (−0.04, +0.04), not known**: −0.15 in the Po valley, +0.06 elsewhere. It does no harm and is one
recipe with the low; the high is judged again on a winter of new data.

One recipe for both. **Where it does not hold**: the Po valley's summer low, 1.48 → 1.58 °C, a tenth the committente accepts for one rule. `--blend-choice`, `--current`.

### The European radar outside Italy (31 Dec 2026)

Measured, and **in the app since the same day** (§5). EUMETNET OPERA's rain rate (2 km, a quarter of an hour, CC BY 4.0) against the app's now at 40 airports of 26 countries, 1–29 Dec 2026, on the models in use: 532 images, each read 13 to 28 minutes old as on a phone, 10 637 moments.
The rule comes from what the network says of its product: the lowest beam passes over a faint rain and over snow far from a radar, and «undetect» is «at or below the noise», so an echo is evidence and a silence is not. It rains if the place's own model says so, **or** if the radar has 0.5 mm/h in the nine squares around it.

| | right | seen | CSI | difference (90%) |
|---|---:|---:|---:|---:|
| The place's own model, as now | 76.5% | 54.6% | 0.467 | |
| **The radar adds a rain, and never takes one away** | 73.5% | 60.4% | 0.496 | +0.029 (+0.020, +0.038) |
| Italy's rule, both ways | 81.6% | 48.3% | 0.435 | −0.032 (−0.051, −0.015) |

It passes its criterion, no part of Europe worse. **The rule as it is in the app**, where a lone square is not a rain (the top cannot say that the radar sees what the map does not draw), was measured the same day at **40 other airports** nobody had looked at, 1–30 Dec 2026, 552 images, 10 922 moments, its criterion written first (`--opera-again`):

| | right | seen | CSI | difference (90%) |
|---|---:|---:|---:|---:|
| The place's own model | 68.0% | 56.2% | 0.444 | |
| **The app's rule** | 67.8% | 61.5% | 0.476 | +0.032 (+0.025, +0.039) |
| The same, with the lone squares | 67.5% | 62.4% | 0.480 | +0.035 (+0.029, +0.042) |

It passes. Where the radar alone has the rain, 144 moments, something falls **66% (61–71)** of the times; no part of Europe worse. The lone squares: of the 30 moments they would add at the new airports half are rains (35–63), so there they cost and gain nothing; at the first forty, Budapest among them, 36% of 99.
The weeks are the same as the first time's, so the weather is. Not measured: the hour under way that follows, as in Italy. **At the first forty airports and with the lone squares**, where the radar alone had the rain something fell 54% (47–61) of the times: Budapest, 11 of 57, under echoes that never move, and 68% without it. Those echoes are what the filter is for: with it the same forty give 63% (55–72). The warm months are not known.
Italy's rule is not to be copied: where the model has rain and this radar has none, something falls 54% of the times. `tools/measure_opera.py`, `analyze_against_metar.py --opera`; `PLANNING.md`, «Il radar fuori d'Italia: l'esito».

### Rain within the hour, against the radar around the place (27 Dec 2026)

Measured and **not adopted**. Should the app drop a rain it announces within the hour when the radar sees none around? The rule (no 0.2 mm/h within 15 km) was
chosen on June–August and October–December 2025 and checked on months never looked at, January–May and September 2025 and June–August 2024: 8 190
announcements at 24 Italian airports. It drops 20% of them, and those come true 18% of the time; the ones left are right 53% of the time against 46%. The criterion,
written first, asked for ten points and a quarter of the announcements. And 37% of the dropped ones come within two hours: late, not wrong. With no announcement,
rain within 10 km arrives within the hour 24% of the time: near is not coming. `tools/measure_radar_soon.py`, `analyze_against_metar.py --radar-soon`;
`PLANNING.md`, «La pioggia tra poco: il risultato».

## 12. The witnesses

Since 26 Oct 2026 the app asks Open-Meteo, beside the forecast, for the same hours from
other model families (`OpenMeteoWitnessApi`): since 27 Oct 2026 ECMWF's IFS at 9 km, the Met
Office's global 10 km, and the HARMONIE-AROME Europe of KNMI and of DMI at 5.5 km (NOAA's GFS
until then: its visibility is right in 5% of the fogs seen, §11, and it left when the two
HARMONIE came in with 14.2). Temperature, cloud with its three layers (since 22 Nov 2026),
visibility and humidity, nothing else. Since 17 Nov 2026 each votes on fog with its visibility,
beside the own model's vote from its humidity and wind, and adds its humidity to the mean that
filters the fog (rule 5). Since 22 Nov 2026 the two global ones lend their cloud to the hour's
(rule 6, «The cloud it reads is three models'»): the only number of theirs that reaches a
screen, inside a mean measured against the satellite. Every other number on screen stays
`best_match`'s.

- **Not ICON-EU**: measured on 15 cities, `best_match` is the ICON family all week across Italy
  (ICON-D2 for two days where it reaches, then ICON-EU, then ICON global), and ICON-D2 runs inside
  ICON-EU: the same physics, the same mistakes.
- **Never `best_match` twice**: where `best_match` is one of the four (ECMWF over Sydney, the
  north of Europe from the fourth day, Longyearbyen; the Met Office over London; DMI over
  Keflavik), the mapper (`Witnesses`) recognises it from the numbers, temperature within 0.05 °C
  and cloud within 0.5% for the six hours either side, and leaves it out of that hour's vote.
  From the numbers and not from a table of Open-Meteo's choices, which can change tomorrow.
- **And never one number twice**: Open-Meteo fills a variable the chosen model lacks from the
  largest model that carries it, so `best_match` can serve MET Nordic's temperature with IFS's
  visibility (Oslo, Stockholm, Helsinki, every hour of both periods of §11; Marseille under
  AROME; Italy from 30 Nov 2026 under ICON). From 27 Oct 2026 the mapper recognised that one
  column (equal within half a metre for the six hours either side) so that IFS would not
  confirm itself; since 17 Nov 2026 `best_match`'s visibility is not read at all, and the fill
  cannot count twice by construction.
- **Where they are not**: KNMI and DMI answer over Europe (not Palermo, Cagliari, Madrid, Athens,
  Longyearbyen, nor Sydney) and for three days; outside, the response simply has no column of
  theirs, or nulls, and the two global ones remain (verified live on 27 Oct 2026 at Palermo,
  Sydney and Milan).
- **KNMI and DMI stay two votes** (measured in the review of 19 Nov 2026, and left so). They are
  the same model, HARMONIE-AROME (over Milan the cover is identical in 50 hours of 70, the
  visibility in 14, and in the others one says 100 m and the other 50 km), and one vote for the
  family was proposed. On the 45 605 hours of §11: four witnesses, a vote each, CSI 0.299 (Po
  valley 0.254); one vote for the family when either sees it, 0.299 (0.250); only when both do,
  0.289 (0.238); KNMI alone 0.284, DMI alone 0.292. One vote for the family scores the same and a
  hair lower in the Po valley; keeping one of the two is worse everywhere. The two runs start at
  different hours and carry something one alone does not.
- **No witness is missing** (live at Milan, 19 Nov 2026): the visibility comes only from ICON-D2
  and ICON-EU (until 30 Nov 2026), IFS 9 km, UKMO, KNMI, DMI, GFS and CMA GRAPES; not AROME,
  ARPEGE, ICON-2I, ICON-CH, ICON global, GEM, JMA nor IFS 0.25°. GFS is out on its measure
  (§11); CMA gave a fixed 30 km through the fog of 18–19 Nov 2026 with Linate at 200–600 m, as GFS
  gave 24 km. The Met Office's 2 km answers at Milan and Turin and not at Venice (HTTP 400): no
  witness for a rule that must hold everywhere. The four are the choice by exhaustion.
- **Best-effort**: a failed request costs the vote, never the report. The witnesses are written
  into the disk cache beside the forecast, so a report re-mapped from disk says the states the
  network's did, and an entry fetched with another list of witnesses is not a fresh hit
  (`ReportDiskCache.CURRENT_REQUEST`): the vote never changes its mind between a fetch and a
  re-read.
- **Asked every three hours, not at every fetch** (27 Dec 2026, the committente;
  `WeatherRepository.WITNESSES_TTL`). The two global ones have a new run every six hours, DMI every three,
  KNMI every hour: at every fetch they were 2.8 calls of its 9.1 to hear mostly the same answer. In between the
  held ones are read again. Three things keep the vote what it was:
  - **the copy test reads the `best_match` they came with** (`WitnessedBestDto`), not the forecast of now: over
    London or Oslo a newer run of the same model no longer has the same numbers, and it would have voted twice
    on the fog and counted double in the sky;
  - held ones that are not on the forecast's hours (the day after, a clock change) are asked again at once;
  - an answer that does not come leaves the held ones for up to six hours, one run of the global models. Until
    then a failed request was an hour with no fog and the sky of one model.

  What it gives up is not measured: KNMI's vote may be three hours older, and no archive keeps a run by its age.
- **What it costs**: 3.3 KB gzipped beside the forecast's 4.5 KB with three models (26 Oct 2026,
  Lissone), 17.8 KB raw with four over Milan; for Open-Meteo's count, 16 variables from four
  models over 7 days weigh **1.6 calls** a fetch (1.2 with three), and a fetch 7.9: forecast
  5.3, witnesses 1.6, air 1 (2.8 and 9.1 since 22 Nov 2026, with the layers of the cloud; 6.3 when the
  witnesses are held and 7.2 on average since 27 Dec 2026; 19 Nov 2026, with `cape`; 7.8 from 17 Nov 2026, 8.4 until then,
  with the six pollutants nothing read, `current.is_day` and `precipitation_hours`).
- **In Italy a fifth, for the rain alone** (31 Dec 2026, the committente): ItaliaMeteo and Arpae's ICON-2I, 2.2 km, two runs a day, three days. It votes with the others on whether it rains now (§5), their rain asked with the rest: 4.0 calls a
  request there, 2.8 elsewhere. It has no visibility: no vote on the fog, and its humidity is not in the fog's mean.
- **Which version is in use** (31 Dec 2026, the committente). Open-Meteo's archive keeps what each version said then («not suitable for long time series due to model version changes over time»), so a measurement starts from the last change of the models it reads, and this table is brought up to date from the sources before each:

  | Model | Last change | What | Next announced |
  |---|---|---|---|
  | ICON, ICON-EU, ICON-D2 (`best_match` in Italy) | **30 Nov 2026** | the native grid behind the same names, visibility gone (Open-Meteo's DWD page) | – |
  | ECMWF IFS | 12 May 2026 | cycle 50r1: convection, a little more light rain | – |
  | Met Office global | 21 Jan 2026 | OS47 | OS48, end of February or March 2027 |
  | ICON-2I | 17 Jun 2026 | soil moisture drawn to ICON-EU's | – |
  | KNMI HARMONIE | cycle 43, no change since May 2026 found | | **cycle 46, mid January 2027** (KNMI, 14 Oct 2026: put off from 2026) |
  | DMI HARMONIE | the same model, of the same consortium; no date of its own found | | the same, not confirmed |

  So today a rule that reads `best_match` in Italy is measured from 1 Dec 2026, and nothing warm is.
- **What they may say on screen**: the cloud's mean (rule 6) and the temperature's (§11), nothing else. The vote ends in a state (rules 5, §5). A word about
  their agreement on a far day was measured in 14.10 (28 Oct 2026, PLANNING «14.10»): on
  11 910 airport-days three to seven days ahead, from the whole runs per lead day, the spread
  between `best_match` and the witnesses on the day's high goes with the error later observed
  (Spearman 0.27; the high's mean error is 3.1 °C when the spread is 4 °C or more against
  1.4 °C below it), but «the models disagree» as a sentence about the day — the high then
  2 °C or more off — is true in 56% of the days at a 3 °C spread and 61% at 4 °C, and reaches
  two thirds only at 6 °C, said on one day in a hundred; the sky's spread, on the total cover,
  no better (51% of far days are wrong in silence). The spread says how wrong the forecast is
  on average, not whether this day is wrong, and the app has no honest sentence for an
  average: 14.11 does not exist.

## History

The reasoning, the alternatives refused (a probability floor and cap, rewriting numbers, a
filter in the ViewModel) and the decisions of 25 Sep 2026 are in the planning archive:
`docs/planning/04-verso-1.1.0.md`, «Il motore degli stati: dal codice del provider allo stato
dell'app», with its code review the same day. «Velato» was measured and proposed in
`docs/planning/15-novembre-16-17.md` («La review del motore, punto 5») and built on 17 Nov 2026
(`PLANNING.md`, «Velato»). The day's possible storm was measured in the review of 19 Nov 2026
and built the same day (`PLANNING.md`, «Fase 17 — Il motore dopo la review esterna», point 3,
and «17.4»). The possible showers were measured and built on 6 Dec 2026 (`PLANNING.md`, «I
rovesci possibili»), from a signal seen the day before against the METARs. The morning's frost was measured and built in the Fase 19 (`PLANNING.md`, «Il
parabrezza no, la brina sì: la Fase 19» and the sections after it, 1–2 Dec 2026), born of a
proposal for a windscreen widget that did not ship. The day's rules were inherited from the earlier app's
phases 13b, 13c and 26 and refined on 24 Sep 2026 (`04-verso-1.1.0.md`, «La soglia del
maltempo», «Neve a 0%»). The index of every archived section is `docs/planning/README.md`.
