# Changelog

All notable changes to Chiaro are documented here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/); versions follow
[Semantic Versioning](https://semver.org/).

`release.yml` reads the section whose heading matches the tag being pushed and uses it
as the body of the GitHub Release, so a version's entry is written **before** its tag,
and kept to what somebody arriving at that page wants to read.

1.0.0 had no release before it, so its entry-by-entry development record is its own
document: [docs/CHANGELOG-1.0.0.md](./docs/CHANGELOG-1.0.0.md). From 1.1.0 on, version
sections are a normal size and live here alone.

## [Unreleased]

### Added

- **The Aeronautica Militare's levels, in Italy.** Fog, wind, snow and ice, thunderstorms, heat
  and cold: the levels the Servizio Meteorologico dell'Aeronautica Militare publishes for each
  region now appear on Today, under the Protezione Civile's warning: «Livello giallo per nebbia»
  with «Lombardia, fino alle 13:00 · Aeronautica Militare, emesso alle 10:33» (in English «Yellow
  level for fog»).
  They hold for a whole region and say how intense the phenomenon will be, which is the general
  picture somebody wants before driving across it; they are not the official alert, which stays
  the Protezione Civile's, and the app never calls them one. The row is drawn as the warning's,
  in the level's colour, and says «Livello» and «Aeronautica Militare» where the warning says
  «Allerta» and «Protezione Civile»; a tap opens every phenomenon with its hours. If there are
  entries the app cannot read, the row says so instead of staying silent. On Alerts the card at
  the top always answers, under the warning: the level and its hours, or «Nessun fenomeno intenso
  segnalato» with the hour it was read, or «Livelli non aggiornati» when that reading is too old
  to answer about now. A switch of their own on Alerts, «Avvisami dei fenomeni intensi», sends
  a notification for the region of the place you are looking at, once per phenomenon and day,
  from yellow or from orange: «Livello giallo · Lombardia», «Nebbia, dalle 18:00 · Aeronautica
  Militare». The notification speaks from now: its line gives the hours of what is new, and a
  level already under way is said by its end («fino alle 13:00»), never from yesterday. A
  yellow arrives without a sound, and none of them rings at night. An orange or a
  red also leads Today's sentence when the place's own forecast has nothing severe to say
  first: «Lombardia: livello arancione per vento, oggi», and so does the widgets' sentence, in a
  shorter form: «Livello arancione per vento · Lombardia». The row says when the levels were
  issued, as the warning's says its bulletin's: «Aeronautica Militare, emesso alle 10:33», or
  «Aeronautica Militare, ore 10:33» on a narrow phone, on one line. The sheet behind the row says
  it under its title, «Emesso oggi alle 10:33», and carries the Aeronautica
  Militare's own text, as it wrote it. Read through
  MeteoAlarm only when one of your places is in Italy: every ten minutes while Today or Alerts
  is open, at most once an hour in the background, so a notification can arrive up to an hour
  after the level is published.
- **Ground frost.** On a clear, calm night the ground freezes, and the grass and the cars go
  white, even while the air stays above zero, which the app never said: it spoke of frost only
  when the air itself fell to zero. Now, on a quiet evening, Today's sentence says it in its
  second half, «Dry for the next 7 days, ground frost tonight» (in Italian «Asciutto per i
  prossimi 7 giorni, brina stanotte»), where it used to repeat tomorrow's range; and the evening
  summary's night line says «Ground frost: possibly on the car by morning», and tomorrow's row on
  the week ends its sentence with «ground frost in the morning», or «frost in the morning» when
  the air itself freezes, the word the rest of the app uses for that night. On the morning itself the
  sentence opens with it, until the frost is over, and goes on with how the day changes or, when
  it does not, with the next rain, or the high when no rain is coming: «Ground frost this
  morning, mostly clear from the afternoon» («Brina stamattina, quasi sereno dal pomeriggio»),
  «Ground frost this morning, next rain tomorrow», «Ground frost this morning, high of 8° around
  13:00». A morning whose air freezes too opens with «Frost this morning» («Gelo stamattina»)
  in the same way, also when fog is due later in the day: until now the coldest mornings said
  nothing, the frost being only the big number. So does an evening that already freezes, at the end of its quiet sentence: «Next rain
  Thursday, frost tonight» («Prossima pioggia giovedì, gelo stanotte»), where it used to fall
  silent the moment the air reached zero. The widgets say it as well, after the
  sky's word: «Clear, ground frost tonight», «Clear, ground frost this morning», «Mostly clear,
  frost this morning», «Clear, frost tonight». Fog, wind and rain
  still come first, and a freezing night still says «Frost tonight, low of −2° around 07:00», unless
  fog comes before the frost: then the fog, «Freezing fog around 23:00» when it freezes. Measured
  against the ground of 27 Swiss stations: at the edge of the Po plain the air at zero caught one
  frozen night in four, this rule two in three; on a morning whose air is already at zero, the
  grass was frozen 96 to 98 times in a hundred.
- **A finish for the widgets.** In a widget's settings, under its background, choose how a
  plain card is finished: flat as before, or one of three lights drawn from its own colour.
  *Glow* is a light in the upper-left corner that falls away into a deeper ground; *Glass* takes
  the light from above, with a thread of light along the top edge; *Aurora*, the liveliest,
  washes two hues in from opposite corners. They work on the light, dark and coloured cards
  alike, and the words stay as easy to read as on a flat one. The sky («The sky now») takes Glow
  and Glass, drawn from its own colours; not Aurora, whose turned hues would be colours that sky
  does not have. A new card is flat.

- **«Velato», a sky of its own.** A sky wholly covered by a veil of high cloud, the milky sky
  where the sun still casts shadows, now says «Velato» (in English «High cloud») with its own
  icon: the sun, or the moon at night, crossed by two thin strokes of veil. Until now those
  hours said «Mostly clear» under a sky with no gap in it; about one daylight hour in thirteen
  in October.
- **A seventh colour for the widgets**: ochre, a dark gold, beside the six. The colours now
  start under the choices above them, so on most phones all seven stand in one row.
- **Drag the day.** The ribbon under the temperature is a handle: drag it through the hours
  still ahead and the sky above becomes the one forecast for that hour, with its temperature
  and its word. Drag it back and the hours already gone come back the same way, rain and snow
  included, marked as the models' estimate they are; the part of the ribbon already spent now
  shows its sky too. Let go and it is now again.
- **A moon just risen is amber.** In the dark, near the horizon, the moon takes the warm
  colour the low sun has, and turns white as it climbs.
- **Fog and thunderstorms in the sky.** An hour in fog draws a fog, thicker toward the ground,
  with the sun as a pale patch; a thunderstorm darkens its clouds and flashes inside them.
  Until now the sky above the word «Fog» drew whatever the cloud cover said.
- **A meteor now and then** on the peak night of a strong shower, when the sky is dark and
  open, running away from the shower's radiant. Each is its own (longer or shorter, quicker or
  slower, fainter or brighter) and crosses the open sky for a second or more, never behind
  the place's name or the words.
- **The Sky's sky and the window widget know the fog and the storm.** On a night in fog the
  Sky's sky draws the fog and writes no name on a star it has hidden; in a thunderstorm its
  clouds flash; rain and snow fall in it on the hours that have them; on the peak night of a
  shower a meteor crosses it now and then. The window
  widget draws the fog and a storm's dark clouds, held still. Until now only Today drew
  them, and under the word «Fog» the Sky showed a clear field of stars.
- **A warning stays in sight on Alerts.** While the Protezione Civile warns of something,
  scroll down among your alerts and the bar at the top keeps the warning's level, with its
  mark, beside the place. Nothing on a quiet day.
- **Point the phone at the sky.** In the explorer, on a phone with a compass, «Point the
  phone» hands the sky to the phone: hold it up and the page shows the sky behind it, turn
  and it turns with you, lean back and it looks up. Drag the sky and it is yours again;
  pinching and the two buttons only come closer; tap a thing and its sheet opens while the
  sky keeps following. The compass is read only while the switch is on, and the page says
  when it wants calibrating or when something nearby is pulling it.
- **Worth seeing, and the night of an event.** In the explorer, «Worth seeing» lists what the
  night holds: the moon, the planets that are up, the figures of stars anybody can find, the
  Milky Way, a shower's radiant, each with the hour it stands highest, where it stands then
  and the hours it is worth looking in. The night is at the head of the list: tonight, the
  night after, the night of an event ahead, or any other. Tap a row and the sky goes to that
  hour and turns to the thing. And under «Coming up», an event that has a night of its own
  carries «See that night's sky», which opens the explorer on that night, turned to it.
- **Touch a thing in the sky.** In the explorer, tap the moon, a planet, a star with a name,
  a constellation's name or a shower's radiant: the sky comes closer round it and a sheet
  says what it is and where it stands, in words, the sky of that hour, when it rises, when
  it stands highest and when it sets, and until when it is worth looking. A planet has a
  bell, «Tell me the evenings it is worth looking», and a shower «Tell me on the night of
  the peak»; both have a link to their page, and so has the moon.
- **Mars tonight, Saturn tonight.** Two new moments, sixty-two in all: the hours of the night
  each planet is high enough to look at, with a reminder if you want one. Mars says so on the
  months it is too faint to tell from the stars.
- **Mars and Saturn in the sky.** The drawn sky had Venus and Jupiter; it now has the four
  planets the eye can see, each where it really stands and named: Mars orange, Saturn a pale
  yellow, both as bright as they are that night.
- **The wind on a dial** in its tile, an arrow that flies with the wind.
- **Explore the sky.** «Explore», on the Sky's sky, opens the night on the whole screen, from
  the horizon to straight overhead: drag it any way to look around, pinch it or press the two
  buttons to come closer. The directions are written along the horizon, and the moon, the
  planets and the brightest stars are named where they stand. At its foot are the hour, with
  that hour's cloud, the night's ribbon to drag through the night, and the night itself: step
  to the one before or after, or pick any from a calendar. The hour's cloud dims the stars as
  it would, «Behind the clouds» shows the sky behind it, and past the end of the forecast the
  sky is drawn without clouds and says so. «Constellations» traces the eighty-eight and names
  them.
- **A switch for the sky.** Settings → Appearance → «Animated sky» holds the drawn sky still on
  its own, apart from the icons: for an older phone, or for a quieter screen. Until now the sky
  moved under the icons' switch, which did not say so.
- **A thunderstorm possible on the day.** Where the forecast names no storm but an hour of rain
  falls in unstable air, the day says «A chance of thunderstorms in the afternoon», with «Keep an
  eye on the sky»: in the open day's facts and its sentence, at the top of Today, and in the
  morning and evening summaries. Today says only the parts of the day still ahead. Checked
  against the thunder airports reported over a summer, an October and a winter, the storm days
  said in advance go from about a third to about two thirds, and such a day has its storm about
  one time in two. A possibility, and said as one: never an hour's icon, a warning or a
  notification of its own.

### Changed

- **What the air feels like stands beside the sky's word.** On Today it closed the line of the
  day's figures, «High 8° · low 1° · feels like −1°», and in the evening «Tonight −1° · tomorrow
  8° · feels like −1°» read as tomorrow's. It is the temperature of now, so it now stands with the
  word for now: «Clear · feels like −1°», a step smaller, and on a line of its own under the word
  when the two do not fit (a long word on a narrow phone, or large text).
- **The widgets' high and low follow the evening, and their numbers say what they are.** From
  sunset to midnight a widget shows tonight's low and tomorrow's high, as Today does, instead of
  the high and low of a day already over, and says so in words: «Stanotte −1° · domani 8°» where
  there is room, «Notte −1° · domani 8°» on most phones, «Stanotte −1°» on the narrowest cards. By
  day the ↑ and ↓ stay. The sentence above no longer repeats that low («Gelo stanotte»), and a
  number it does say has its name: «Gelo stanotte, minima −1°», «Domani caldo, percepiti 33°».
  Where a card has no room for both, the number goes and the words stay. The widget setting is
  now «Massima e minima» («High and low»), and its note says when they are tonight's and
  tomorrow's.
- **The next two hours are said to the hour, not the minute.** Where the forecast is computed
  every quarter of an hour, the sentence at the top said «Light rain in about 20 minutes, for
  about 30 minutes». Checked against what airports reported over three seasons, the quarter it
  named was right within a quarter of an hour less than one time in two, and within an hour seven
  in ten. It now says «Light rain possible within the hour», «Light rain possible around 16:00»,
  «The rain may stop within the hour»: a start is a possibility as an end is, because in the Po
  valley rain said within the hour was seen within it about one time in two. The card under it
  still draws every quarter, and its note says a start or an end can move by as much as an hour.
- **A warning for tomorrow says «tomorrow» on the widgets.** Its chip reads «Orange tomorrow»
  («Arancione domani») instead of a line that looked like today's.

- **Frost without the hour of the low.** «Frost tonight, low of −2°», «Frost tomorrow morning, low
  of −1°», «Frost this morning», and in the evening summary «Tonight a low of −4° · Freezing: ice on
  the glass»: the hour a night is coldest is too uncertain to name, and the sentences no longer say
  «around 06:00».

- **Fog on the way is said by the part of the day.** «Fog this evening», «Fog tonight», «Freezing
  fog tomorrow morning»: the hour a fog sets in is too uncertain to name, and the sentence no
  longer says «Fog around 23:00».

- **The sentence's second clauses say what matters.** An umbrella in an afternoon that may bring
  thunderstorms says so, «Umbrella around 15:00, a chance of thunderstorms»; the end of the rain is
  the hour nothing falls, «Umbrella around 14:00, until about 18:00», no longer a «clearing» on an
  hour still drawn wet. Tomorrow's umbrella is said by the part of the day, «Umbrella tomorrow in the
  afternoon», as the week's rows say it, and the night's by its hour, «Umbrella tonight from 03:00».
- **Gusts are gusts.** A wind whose gusts reach 60 km/h while the steady wind stays moderate is said
  «Gusts up to 66 km/h», and the number is the strongest of the windy hours, not the first.
- **«Next rain» is the next rainy day of the week.** It is the first day whose icon is rain, or
  that has an hour to take the umbrella for; a day with only a few drops no longer counts, and «Dry for the next 7 days» is said only when no hour has
  a measurable amount, at any chance, and no yellow warning for today's rain or storms is out: said
  that way, seven dry days were all dry four times in five in Italy. A «rain possible» hour below
  freezing says «snow possible».

- **The day's sentence says what is under way, and when it ends.** A thunderstorm already on the
  hero no longer reads as one arriving at the next hour: «Thunderstorm until about 16:00», and
  likewise heavy rain, heavy snow, freezing rain and a gale («Gusts up to 92 km/h, easing around
  18:00»). A gale that a thunderstorm takes over says the storm, «Gusts up to 95 km/h, thunderstorm
  around 16:00», and never gusts that ease. A storm hour with no rain is said as the strip and the notification say it,
  «Thunderstorms possible around 15:00», never as a certain storm. «Rain for the rest of the day»
  only when the rain lasts to midnight; an afternoon rain that outlasts the twelve hours ahead says
  «Rain until at least 02:00», and a rain at night that stops at four in the afternoon says so.
- **Rain that turns to snow is said.** When what falls changes before it stops, the sentence says
  the change and its hour: «Snow from 17:00, until about 22:00» under a hero that says «Rain»,
  «Umbrella around 14:00, then snow from 18:00», and the other way round. Until now it said «Rain
  should stop around 22:00» over five hours of snow.
- **Tomorrow's warning waits for today's storm, and says «tomorrow» on the widgets.** An orange or
  red warning for tomorrow no longer takes the sentence from a thunderstorm forecast for this
  afternoon, nor from the region's level for today; on the widgets it reads «Orange warning
  tomorrow · thunderstorms» instead of a line that looked like today's, and when the sentence says
  today's storm the warning's chip keeps a line of its own where the card has one.
- **The widgets keep their sentence true between two updates.** A card used to keep «Rain until
  about 15:00» until the next sync, up to two hours later. It now repaints from the data it already
  has when its sentence would change, within ten minutes of that moment: no download, and an alarm
  that never wakes the phone. It keeps doing so on a phone that has been offline for hours.

- **The weather icons are Chiaro's own.** Every drawing of the weather is new: the sky of an
  hour and of a day, the marks of wind, humidity, pressure, UV and pollens, the moments of the
  Sky page and the phases of the moon, on the screens, the widgets and the notifications. Full
  pastel shapes lit from the upper left, in the app's three colours: amber for the sun, blue for
  what falls, violet for the night. A possible rain or snow is one sign fewer, and lighter. The
  UV mark carries its number and a pollen its plant with its level in four points. They are one
  drawing, and still. The Sky tab of the bar is the same moon and stars, in one colour. On the
  widgets they are larger where the card had the room: the hours and the days of «At a glance»,
  the list of hours on its narrow card, the rows of the Sky's cards. The tiles of the details
  on Today carry the same marks in their colours, where they had grey outlines of another hand:
  rain, snow, UV, wind and the rest have one drawing in the whole app.

- **The morning sentence is about the morning.** Until the warmest hour of the day the sentence
  under the temperature speaks of today; after it, of tonight and tomorrow. At breakfast it no
  longer announces a frost 21 hours away («Frost around 05:00, low 0°»): the night's frost comes
  from the afternoon, and says it is tonight's, «Frost tonight, low of 0° around 05:00» (in
  Italian «Gelo stanotte, minima 0° verso le 05:00»), or «hardest around 05:00» once the hero
  prints tonight's low itself. Tomorrow's umbrella and heat wait for the afternoon too: from the day's
  warmest hour, and never before midday, so a day that cools from midnight or a flat grey morning
  does not speak of the wrong night. Tonight runs to the hour after sunrise, where a clear night
  is coldest, as the hero's «Tonight» already counted it; and an evening hour that turns a degree
  milder no longer brings the day's sentence back for that hour. In the night you are in, the
  frost says what its hour is, «Frost, hardest around 06:00» («Gelo, più intenso verso le 06:00»),
  where «Frost around 06:00» read as the hour it starts; a front's low later in the morning is
  «Frost tomorrow morning, low of −1° around 09:00». On a quiet
  morning whose sky is going to change, the sentence says how, leaving out the part the hero
  already shows: under «Cloudy», «Mostly clear from the afternoon, high of 8° around 13:00». The
  widgets and the morning summary say the same, after the sky's word for now, which they print
  nowhere else: «Cloudy, mostly clear from the afternoon».
- **In the evening the hero looks at the night.** From sunset to midnight the line under the
  sky's word no longer says the day's high and low, which by then are behind you, but tonight's
  low and tomorrow's high: «Stanotte 3° · domani 11°» (in English «Tonight 3° · tomorrow 11°»).
  On a quiet evening the sentence under it no longer repeats tomorrow's range. Where the sun does
  not set, the day's line stays.
- **Today's row has its sentence.** Opened, it starts like the other six days, with the shape of
  what is left of the day: «Sereno nel pomeriggio, coperto in serata», «Coperto, pioggia in
  serata», «Sereno per il resto della giornata».
- **A light shower that is not likely is said as possible.** An hour of light showers under a
  60% chance now reads «Showers possible» («Rovesci possibili») with a drawing of its own, the
  showers' sun and cloud with two light drops instead of three, where it said «Showers»: against the airports' reports such an hour saw rain about
  one time in three. The day keeps its showers, which the forecast places far better than the
  hour: its icon, its millimetres and its snow line are as before, and its sentence says when
  they may come, «showers possible in the afternoon». Showers above that chance, and heavier
  ones, are said as before.
- **A day's rain says how likely it is.** The millimetres under an open day, and on Today's rain
  tile, are what the model forecasts for the whole day, every hour at any chance. When the day's
  hours carry them, the line under them is what it was: «A wet day: dress for it». When no hour
  of the day is likely enough to be drawn wet, the line says «Unlikely: check again later»
  where it said «A wet day» under a dry icon and a strip with no drop; when only a few hours are,
  under a day whose icon is its sky, «Unlikely: a few drops at most». Snow the same way, and the
  tile is no longer highlighted for an amount the day does not carry.
- **«Snow tomorrow» needs a chance.** The idea now rings for five centimetres of snow tomorrow
  at a chance of at least 20%, the same floor under which the app never draws an hour of snow.
  Alerts already made from the idea keep what they were written with.
- **The warning's card keeps its words whole.** On a phone the Protezione Civile's card on Today
  broke its second line wherever the width fell: «Oggi fino a mezzanotte · Protezione / Civile,
  bollettino delle 07:40», and on a narrow phone it left «07:40» alone on a line. Now it breaks
  where its phrases meet, the days over the source; and its title is set in lines of about one
  width, so «idraulico» no longer stands alone under «Allerta gialla per rischio». The same on
  Alerts' answer. On a narrow phone, where «Protezione Civile, bollettino delle 07:40» does not
  fit, the card says «Protezione Civile, ore 07:40», so the issuer and its time stay on one line.
- **A livelier sky on the widgets.** On «The sky now» background a widget no longer lays a grey
  veil over the sky: each colour is darkened in its own hue, only as far as the words need. A
  golden hour stays amber, a blue hour violet, a night deep blue, with nearly twice the colour on
  average, and by day the card is a little lighter than it was. Everything on it is written in
  full white, as on the app's own sky, so the names and hours under the temperature are as easy to
  read as the temperature itself.
- **The names on the sky in full white.** The moon, the planets and the stars named over the sky
  on the Sky page and on the window widget are now written in full white, like every other word
  there, and read more easily over a lit cloud.
- **The place on the widgets in full white, and lower on a single row.** Every widget now writes
  the place in the strong colour of the words beside it, full white on a colour, where it was a
  lighter shade, in the regular weight, a step quieter than the day's sentence beside it. On
  «In words» one row high the place now stands at the top margin other widgets keep, so the
  labels along a home screen read as one line.
- **A single-row widget has the same margin at the bottom as at the top.** On «In words» one row
  high, the temperature now stands as far above the card's bottom edge as the place's capitals
  stand below its top, measured in your phone's own font, so the card reads balanced beside other
  widgets. The temperature is a little smaller to make room (29 sp on a four-by-one, from 39).
  «In words» three cells wide now has room for the weather icon, when it is on. «At a glance» one
  row high keeps the same two margins around its temperature and its place.
- **A long place name stays whole on a wide four-by-one.** A card wider than the usual four cells
  gives the place a little more room before the sentence takes the rest, so «Cavenago di Brianza»
  with the position mark no longer loses its last letters in a wider system font.
- **«At a glance» one row high: the weather icon as tall as the card, the temperature over the
  place.** The icon stands at the left, as tall as the card less its top and bottom margins
  (57 dp on a usual four-by-one, 68 on a taller one), and beside it the temperature with the
  place under it, a step smaller. The temperature stops at the size of the big numbers on the
  cards around it (34 sp). The sentence, the warning and the day's high and low keep their side
  of the card and the width they had; a very long place name takes some of it rather than being
  cut, so «Cavenago di Brianza» with the position mark stays whole on a four-by-one. On two
  cells the place has the room beside the icon, less than it had, and with old data the card
  says the age in its short form («8 h ago») where the whole line would be cut. «At a glance»
  with the hours opens with the same row. A screen reader says the temperature, then the place.
- **A lighter degree sign on the widgets.** The degree after the big temperature is now a small
  ring at the top of the figures, a third of their height, instead of your phone's own «°», which
  stood almost half their height and as heavy as a figure. A screen reader still says «6°».
- **The window widget takes the Glass finish.** In its settings, «Finish» now offers Flat and
  Glass: a thin line of light along the top edge, the glass of the window, over a picture that is
  otherwise left as the sky is.
- **The window widget's list stands on the sky's colour.** Under the picture of the tall window,
  the moments now stand on the horizon's own colour, amber at the golden hour and blue at noon,
  where they stood on a greyed one, and are written in white like the rest of the card.
- **«Ice tomorrow morning» watches the ground frost.** The idea now rings for the frost of the
  next twelve hours, the clear, calm nights over zero included, not only for an air below zero;
  your own alerts can watch «ground frost in the next 6 or 12 hours» too. Alerts already made
  from the idea keep what they were written with.
- **Today's row is the rest of the day.** Its icon, its chance of rain and what it opens on
  (the rain, the gusts, the UV) are the hours still ahead, the ones its ribbon draws: a night of
  rain no longer puts a rain icon on a day of sun. The bar keeps the whole day's high and low,
  with where you are now on it.
- **A veiled sky looks veiled.** The sky at the top of Today, the widgets and the day ribbons
  greyed under any cloud by how much of the sky it covered, so a thin veil of high cloud was as
  grey as an overcast. They now darken by how much light the cloud takes, as the word over them
  does: a veil whitens the blue, a low deck greys it. Under rain and snow nothing changes.
- **A tie goes to the lighter sky**, in the day's sentence and in the week's icons. «Overcast» no
  longer stands over a morning that is half sun and cloud: measured against the satellite, on the
  parts and the days that tie, the lighter sky is the one people saw more often (in the summer's
  parts, more than twice as often). A tie with fog still says fog.

- **The clouds of three models.** The cloud of every hour, and the sky word, drawing, ribbon,
  tile and Sky verdict that read it, is now the average of three weather models: the one
  Open-Meteo picks for the place, ECMWF's and the Met Office's. Against the satellite, over the
  summer of 2026 at 26 airports, the sky it says was right in 84% of the daylight hours instead
  of 77%, and it said «no sun» under a sun that was out about five times less often. Every other number
  is still the one model's. An update asks for a little more (9.1 of the free service's calls
  instead of 7.9).

- **Fog is two models, never one.** An hour is «Fog» only where two forecast models see it:
  another model with its visibility under a kilometre, or the main one with saturated air in a
  calm, under air the models agree is near saturation. One model's low visibility alone no
  longer writes «Fog» over a morning of haze, and the rule is ready for 30 November, when the
  German models stop publishing their visibility: nothing changes on that day. Measured against
  what 26 airports saw: a sixth fewer false fogs, and nearly all the real ones. The visibility tile shows the
  kilometres only where they are a fog's, and the word otherwise.
- **The first run opens on what Chiaro is.** A welcome page comes before any question: the
  name, its sentence, and three promises (a sentence before the numbers, the moments of the
  sky with their verdicts, free with no account). Then the place and the notifications, as
  before, in one frame where only the words slide and the buttons stay put; back from the
  place returns to the welcome. The notifications' page now names what a fresh install has
  switched on (the morning and evening summaries, severe weather, rain on the way and, in
  Italy, the official warnings), where it promised "your own alerts" that did not exist yet.
  The quiet way past reads «Later». No line of it ends on a word alone.
- **«Behind the clouds» is a look, not a setting.** The switch on the Sky's sky used to be
  remembered: left on, the page opened every covered evening on a starry sky under the
  verdict that said otherwise. It now lasts for the night you asked it on, while the app is
  open, and the page opens on the forecast's sky again. In the explorer the switch is that
  page's own: it opens as the picture was and changes nothing outside it.
- **Jupiter tonight keeps to evenings worth going out for.** At the very end of its season
  in the evening sky, and the first mornings of the next, Jupiter clears the roofs for a few
  minutes in a sky still light: about ten times a year the moment gave that as its window,
  with a reminder. It now says Jupiter is too low, as it does the weeks it is behind the sun.
- **A sky with more in it.** Clouds have a finer edge and change shape as they drift; at
  sunset the horizon is brighter toward the sun than away from it; the sun sends shafts
  through a broken sky; the moon has its seas and is turned as it really is; rain comes in
  gusts and snow has depth. A sky that closes over is grey with lights and darks of its own,
  at sunset too, where it used to turn one brown tone. The sky now glides from one hour's
  weather to the next instead of switching.
- **More sky behind the numbers.** The dark veil under the text wears the sky's own colour
  and is only as strong as the sky needs: at night there is none. The temperature is set
  lighter.
- **Sky opens on the night.** The page starts with tonight's sky from edge to edge, as Today
  starts with the day's: the place and the night's date on it, the verdict in large type where
  Today has the temperature, and the night as a ribbon to drag, like the day's. Scroll, and the
  place stays at the top with the verdict beside it. Until now the night was a card in the
  page, and its sky the smallest thing on a screen about the sky.
- **The Sky's moments are the rows of Today's agenda.** The hour stands at the start of the
  row, a moment's end under its start, the bell at the end and the verdict below. The first
  moment says how soon it comes; one that is happening says «Now» and how much of it is left.
  The next moment no longer has a card of its own, and the calendar ahead wears the same row.
- **«Add» is in the moments' title.** The floating button is gone: it stood over the hour and
  the direction of the moment you were waiting for.
- **Large type keeps a moment readable.** Past 150% of type the hour moves to a line of its
  own above the name, on Today's agenda and on the Sky, instead of squeezing the name into a
  few letters a line.
- **How close two bodies pass is said in full moons.** A close pass under «Coming up» read
  «3° apart»; it reads «about 6 full moons apart», a width in the sky everybody has seen.
- **A shorter page.** Your alerts that hold now share one row; a moment's start and end stand
  together beside it; each day of the week is one bar with a mark that says it opens, and its
  ribbon of sky comes with the day opened; the detail tiles are as tall as what they say.
- **The cloud tile agrees with the sky above it.** «Closed sky» is now read on the light the
  clouds take, as the word under the temperature is: a high veil over a broken deck no longer
  reads «Partly cloudy» at the top and «Closed sky» below.

- **A new icon**: the blue hour, the sun on the horizon under the first star, on the sky. The
  sun stands in its halo, as in the weather icons. The notifications' small icon is the same
  picture in one colour, where the sun has three rays.
- **Clearer sky icons.** The meteor showers are a shooting star; the blue hour and the white
  nights show the sun just under the horizon with the first stars; full darkness and the Milky
  Way are stars without the moon; the full moon at dusk rises as a full moon; a lunar eclipse
  has the Earth's red shadow, so it no longer looks like any full moon; the zodiacal light is a
  cone of light over the horizon instead of a sun.
- **The icons hold still while you drag the day**, as they do while the page scrolls, so the
  screen no longer flickers under the finger.
- **A lighter sky on the phone.** A clear sky, where nothing moves, is no longer redrawn
  fifteen times a second, and the sky no longer glides at every minute for a move of the sun
  nobody sees: it glides when the weather changes, or when you drag the day.

- **A meteor shower's night is the whole night.** A shower that peaks in the small hours was
  a window from its peak to dawn, sixteen minutes for the Geminids of 2026, dated the morning
  after. It is now the night the peak falls in, from dark to dawn, dated the evening it
  begins on: the row, which stays under «Coming up» until that dawn, the reminder (which
  comes at nightfall and no longer before dawn), the radiant in the drawn sky.
- **Alerts opens on the place, like Today and Sky.** The page's header says the place first
  and «Alerts» under it, as the other two tabs say the place and then the day or the night.
- **«Add» is in the title of «Yours».** The floating «New alert» button is gone: it stood
  over the switches. «Add» sits beside the title of your own alerts, as it does beside the
  Sky's moments, and opens the same ideas.
- **Alerts breathes like Today.** The same air between its sections and inside its rows as
  on Today, and the same size for its drawings.
- **Sky breathes like Today.** The same air over and under «Coming up» as on Today and on
  Alerts: it stood closer to the moments above it and to its own list.
- **«A value in the message» is grouped.** The values an alert's message can quote are in a
  sheet under «Now», «Next 6 hours», «Next 12 hours», «Today» and «Tomorrow», as the list of
  things to watch is; it was one long list in a dialog.
- **No hours of rain over a day with no wet hour.** Beside a day's millimetres the page says
  over how many hours they fall, every hour the forecast gives an amount to. On a day whose
  hours the app draws all dry, the amounts too unlikely to call rain, it said «2.4 mm in 9
  hours» all the same. There the hours are now left out, and the millimetres stay.
- **Lighter on the forecast service.** A refresh asks for less: six air readings nothing on
  the page showed are no longer downloaded, nor two forecast fields the app works out
  itself.
- **The umbrella is for rain the forecast can measure.** «Rain on the way» and Today's
  «Umbrella around…» now want an hour the app draws wet, at a chance of 70% or more. A high
  chance over an hour with nothing measurable in it, the one the strip calls «Rain possible»,
  no longer rings: such an hour rained less than half the time around Milan. Today says it
  as what it is, «Rain possible around…».
- **The pollen level is the day's.** The level was read off the count of the hour you opened
  the app in, and pollen swings through the day: on four days of the season in five it
  crossed two levels or more, low after lunch and high by evening. It is now the level of
  the day's average, the one the scale is written for.
- **A thunderstorm no longer needs a chance of rain behind it.** A storm the forecast put on
  the place under a chance of rain below 20% was left out of the warning, the top of Today
  and the week. Checked against the thunder airports reported through the summer of 2026,
  those storms came as often as the others, and around Milan the app was silent on one storm
  day in three. It now says them all.
- **«Showers» are the air's, not the model's.** A rain is now «Showers» when the air is unstable,
  or when it comes in a burst of an hour or two in air with some energy in it. Until now it
  followed how the forecast model splits its rain, and that changes with the model serving the
  day: in the north of Italy the same rain was «Rain» for the first two days and «Showers» from
  the third. Checked against what airports reported, «Showers» now catches about half the summer
  showers in Europe instead of one in ten, and is right more often when it says one; in winter,
  when a short drizzle is no shower, it stays out of the way. Snow showers are as before.

### Removed

- **«Weather icons» and «Animated icons» in the settings, and the icon style in a widget's
  settings.** The weather icons are one family now, the app's own, in one variant and still:
  there is nothing left to choose between. «Animated sky» stays where it was.

- **«What changed»**, the section of Today that said how the latest update moved the days ahead.
  Measured on a summer and a winter of forecasts, a day's high moves by a degree or more from one
  run of the model to the next in a quarter to a half of the comparisons, inside the forecast's
  own error, and three revisions in ten are taken back by the next run: the section said mostly
  the model's noise. Today is shorter without it.

### Fixed

- **The summary's air quality is the number Today shows.** In Europe the morning summary
  printed the American index while Today's tile printed the European one: «Air quality 71» in
  the notification and 47 on the tile, for the same place at the same hour. The summary now
  says the index the place reads, with the line that goes with it on that scale.
- **A widget one row high no longer cuts its sentence for the day's high and low.** On a
  four-by-one with the high and low turned on, a sentence that needed three lines was cut on
  its second: «Umbrella tomorrow from 2…», the hour gone. The sentence now gets the lines it
  needs first; on a day it needs the whole row the high and low step aside, and they are back
  the next day the sentence is shorter. A warning still comes before them both.

- **A warning's notification stays true while it stays in the shade.** It said its days as
  they were when it arrived: posted at 16:00 with «Tomorrow: orange», the Protezione Civile's
  notification said the same on the morning of the orange. Now, at the run the app makes anyway,
  a notification still in the shade from the day before is written again in the new day's
  words, without a sound and under the time it first arrived; the Aeronautica Militare's is also
  written again when one of its windows ends, so it never lists hours that are over. One you have
  dismissed never comes back. And each leaves the shade by itself once its last hour is over: the
  Aeronautica's when its last window ends, the Protezione Civile's at the midnight that closes
  its last day with a level, on a timer of the system's: the app is never woken for any of this.
  Written again, a notification says only what it said, less what is over: a phenomenon or a
  level it did not carry is news, and comes with a sound or not at all. A level whose channel
  you muted is not written in, and no longer takes away the one you kept; a region whose
  entries the app could not read keeps its notification as it was; and the notification of a
  place you no longer follow goes when it is due. Two places no longer share one slot for the
  Protezione Civile's notification, where one could be written over with the other's levels.
- **Every notification leaves the shade when what it says is over**, on the same timer of the
  system's. «Rain on the way» goes when the rain it announced has stopped, and so do the storm,
  the gale and the heat; the morning summary at midnight; the evening summary at the midnight
  that starts the day it is about. Your own rules go with what they read: one on today at
  midnight, one on tomorrow at the end of tomorrow, one on the next hours at the end of the
  hours it read («rain in the next 6 hours» said at 11:50 goes at 17:00, not at noon with the
  rain still ahead), one with hours of its own at the end of its band; one
  on the conditions of now («wind over 50 km/h») when the condition is no longer true. A sky
  reminder goes when its moment is over, half an hour after it for a moment with no length, and
  one the phone delivers only after its moment is over is no longer posted.
- **A sky reminder says the time, not the wait.** «At 18:32», where it said «In 30 minutes, at
  18:32», which was wrong a minute later; a moment on another day says its day («Tuesday at
  18:32»).
- **Notifications break their lines between phrases.** Opened in the shade, a line too long
  for the phone no longer wraps wherever the width ends («Tonight a low of -1° around 04:00 ·
  Freezing:» over «ice on the glass by morning»): it is stacked where its phrases meet, the
  fact over what it means, in the same room and with the same words. The Aeronautica Militare's
  notification lays out its windows under their phenomenon («Fog, yellow level:» over «Today
  17:00 – tomorrow 11:00») and breaks the source where its name allows, never inside a date,
  an hour or a name. On a tablet the picture of a summary or a warning no longer grows with the
  wide panel and pushes every line out of it: it stops at the height it has on a phone, and the
  lines under it are back.
- **Today keeps its warnings when you come back to it.** Back on Today from another screen,
  or after the app had been closed, the row of an official warning could be missing until a
  pull to refresh or the next minute, while Alerts showed it. Two parts of the page were being
  prepared at the same moment, and the one without the warning could be drawn last.
- **A widget keeps up with its settings.** A choice made just before leaving a widget's
  settings, a place, a colour, the opacity, what the card shows, now always reaches the widget,
  which is drawn once more as the settings close. It could stay as it was until something else
  redrew it.
- **Sky: «Tonight» is tonight.** On the evenings after a full moon, once the moon was up,
  the Sky page jumped to the next night under the word «Tonight» (at 20:20 on a Friday it
  said «Tonight, Saturday 28 November»). It now stays on the night outside until dawn and says
  that the dark is over, with the hour the moon came up and the cloud still to come.
- **Sky: the night's first hours keep their clouds.** Dragging the ribbon under the verdict
  back toward dusk, on a night already under way, drew a clear starry sky over the hours
  before the last update, whatever the forecast said for them. Those hours now have their
  clouds, rain and fog, marked as the models' estimate they are («Estimate for 18:40»), on
  the hero and in Explore; they draw the sky and decide nothing, so the night's verdict is
  unchanged. Past midnight, where the evening's hours are no longer in the forecast, the line
  says the sky is drawn without clouds.
- **Today no longer ends on an empty band.** Under the page's last line, «Updated at…», a
  phone showed a strip of blank paper as tall as the system's navigation bar. The page now
  ends on its margin, like Sky and Alerts, and its messages no longer float that much too high.
- **On a tablet the last row is not under the system's bar.** On a wide window Sky and Alerts
  ended under the system's navigation bar; they now keep clear of it, as Today does.
- **In the tropics the sun no longer jumps across the sky at noon.** On the days the sun passes
  on the pole's side of a place between the tropics, the sky at the top of Today kept it at one
  edge all morning, moved it across the whole width in the minutes of noon and kept it at the
  other edge all afternoon. The sky now looks toward where the sun is highest that day: it
  rises on one side, passes the middle at noon and sets on the other. And whatever passes
  behind that view, the moon on some tropical nights or the midnight sun in the far north,
  comes back across the sky instead of jumping from one edge to the other, and a sun or a
  moon straight overhead stands in the middle. Nothing changes at the latitudes in between.
- **The moon's dark side is dark.** The unlit part of the moon was drawn as a grey disc at
  every phase, and as a pale one by day, so a half moon looked like a coin of two tones and a
  new moon stood beside the sun. It now shows only where it is really seen: faintly, on a thin
  crescent in the dusk or before dawn. By day the moon has no halo, and it pales gradually
  through the twilight instead of in the minute of sunrise. The sky to explore draws the same
  moon.

- **The sky at the top of Today draws the clouds its word names.** It took how much cloud there
  is from the full hour, up to 59 minutes earlier, and everything else from the present: at times
  it drew a heavy sky under «Mostly clear» and a Clouds tile of 41%. It now draws the present's own
  cover, the one the word and the tile read.

- **A storm warning no longer quotes a chance of rain.** «Severe weather» said «Thunderstorm
  around 16:00, rain 8%» since a storm needs no chance of rain behind it, and «rain» over heavy
  snow. The chance is now said only when the danger is the rain itself. Its picture follows:
  under a thunderstorm or freezing rain it draws how many millimetres fall each hour, under
  heavy snow how many centimetres, instead of the chance of rain.
- **The estimate's note reads right.** Under values estimated from the forecast, the note said
  «the latest data is from Updated 2 hours ago»; it is now two sentences.
- **«Overcast» no longer sits over «the rain stops in 30 minutes».** The top of Today says
  whether it is raining now, and the next two hours what comes after: when the model's quarter
  just gone is dry and the one under way is wet, the sentence now says the rain is starting
  («Light rain any minute now, for about 30 minutes») instead of stopping.
- **Drizzle on the hour is drizzle.** In the first quarter of every hour the top of Today read
  the quarter just gone with the next hour's chance of rain, and could say «Overcast» over the
  drizzle the hour before was forecast to bring. It now reads it with its own hour's.
- **Snow on the way says snow.** The alert for rain in the next hours also rings for snow,
  and said «Umbrella around 8: rain at 80%» over it. It now says «Snow on the way» and
  «Snow around 8», and «Rain and snow» when both fall. Its switch on Alerts is «Rain or snow
  in the next hours» and says what it takes, an hour of rain or snow at least 70% likely
  within 6 hours; the guide says the same, and the channel in the phone's settings takes
  the new name the next time the alert arrives.
- **The lightest rain reaches the top of Today.** Outside central Europe and the United
  States no model forecasts the quarter of an hour, and the lightest hours of rain arrived
  as quarters of nothing: the top said «Overcast» through an hour the strip under it called
  drizzle, one wet hour in five. It now reads the hour there, as the strip does. In the south
  of Tuscany and of the Marche the next-two-hours card no longer counts on quarters nobody
  computes.
- **Rain and snow show on a dark night.** On a night without a moon the drawn sky was black
  under the word «Snow»: the flakes and the drops were drawn in the clouds' light, and a dark
  night has none. They now keep a light of their own, the one a full moon gives. On Today, on
  Sky and in the window widget; by day nothing changes.
- **«Not sure yet» where the forecast stops.** A moment that runs past the forecast's last
  hour, the night a week from now, was judged on the hours that were there and printed as if
  it were the whole of it. It now says the forecast does not reach that far yet.
- **A moment the forecast does not reach says so.** Under «The moments ahead» it showed
  «Not sure yet» and nothing else; the row now says why, as the calendar's rows do.
- **A reminder agrees with its row.** The reminder of a moment that lasts (the dark window,
  a shower's night) was judged on its first hour, and could say «Great» of a night the Sky
  called «So-so». It is judged on the whole of it, as the row is.
- **The Quadrantids in January.** They peak on the third or fourth of January, and from the
  first the app showed next year's, on their own night too. The row, the reminder and the
  radiant in the drawn sky are this January's.
- **«Adesso» on one line.** In Italian the word broke in two in the hour's column of a row
  that holds now, on Today's agenda.
- **A place chosen from Sky or Alerts stays chosen.** Coming back to Today put the place you
  had left back in its stead, sometimes after sliding halfway to the new one.
- **TalkBack says whether a switch is on.** The switches of Alerts and of Settings were read
  as switches with no state; and each of your own alerts' switches now says whose it is.
- **The day of alerts at a large type.** The hours under the strip at the head of Alerts were
  drawn over the sentence below them once the type was large.
- **Alerts on a twelve-hour clock.** The hours the alerts arrive in read «15–17» and «18–23»
  whatever the phone's clock, beside a bulletin «at 2:34 PM». They follow the phone now:
  «3–5 PM», «6–11 PM», and so do the quiet hours, the day strip and the guide.
- **Picking an hour on a phone held sideways.** The clock for an alert's hours did not fit a
  low window and was cut. It now comes with a button to type the hour instead, and a window
  too low for the clock shows the two fields alone.
- **The icon of «At a glance» stands clear of the card's edge.** On one row a cloud now
  starts on the margin the words keep on the other cards; it stood closer to the edge than
  anything else on the card.
- **Today's high and low on the one-row «At a glance».** With the switch on, a card four
  cells wide now prints them at the far edge under the sentence; until now only the card
  three cells by two did, and the switch looked broken on the other.
- **A widget can watch your position while the app looks at another place.** The widget's
  settings offered the saved places only, so with the app on its second place the position,
  the first, could not be chosen. It is a choice of its own now, and «The app's active place»
  says which place it is following right now.
- **The overcast cloud is the size of the other clouds.** It was drawn larger than the same
  cloud in the rain icons and was the heaviest drawing in the hour strip.

## [2.0.0] - 2026-11-02

**Heat, gales and the snow line, alerts for any of your places, and three tabs instead of
four.** The forecast now says more of what changes a day: heat ahead of time, strong gusts,
where the rain turns to snow, the rain of the next two hours. Your alerts can watch tomorrow and
your other places, Today, Sky and Alerts read the same way, and a new widget, the window, shows
the sky of this hour. The Journal is gone, and three older widgets with it: that is why this is
2.0.

Android 13 (API 33) or newer. Installs over 1.1.0 and keeps your places, alerts and settings.
**What does not come with you**: the Journal and its history, and the «Sky moments», «The
hours ahead» and «The day's arc» widgets, which disappear from the home screen; place a window
or a taller «At a glance» in their stead (see Removed). Check the download with the `.sha256`
file beside the APK, and the signing certificate against the fingerprint in the
[README](https://github.com/fiorenzobrioni/chiaro#install).

### New

- **The window**, a new widget: the sky of this hour over your place, with the clouds, the sun,
  the moon as it looks and the stars and planets that are out, the brightest named, and
  tonight's verdict or the next moment of light. Taller, the moments you follow.
- **Heat.** A feels-like of 32 °C or more is said ahead of time at the top of Today, and an
  «Intense heat» notification rings when a feels-like of 35 °C lasts two hours or more.
- **Gales.** Gusts of 70 km/h or more (100 km/h from 1,600 m up) are severe weather, in the
  sentence and in the notification.
- **The snow line.** A rainy or snowy day, opened, says where the rain turns to snow, when that
  is near enough to matter where you are.
- **The open day's sentence.** An opened day of the week starts with its shape in one sentence:
  «Partly cloudy in the morning, clear from the afternoon».
- **Rain in the next two hours**, a quarter of an hour at a time, where the forecast is really
  computed every 15 minutes: northern Italy, France, central Europe and the United States.
- **Alerts for a place of their own.** An alert can watch one of your saved places, whatever
  place you have open.
- **Alerts about tomorrow, and about how much.** Tomorrow's high, low, rain, snow, gusts and UV;
  the millimetres of rain and centimetres of snow of the next 6 or 12 hours; a «Snow tomorrow»
  idea.
- **Units.** Wind in km/h, mph, m/s, knots or Beaufort; pressure in hPa, inHg or mmHg.
- **Tonight, hour by hour.** Drag along the night strip on the Sky screen and the card paints
  that hour's sky, clouds and moon.
- **A compass for where to look**, on the sky moments that have a direction.
- **A silenced alert says so.** When the phone has silenced one of Chiaro's notification
  channels, Alerts and Sky say which, with a button to its settings.
- **Split screen on BYD cars.** Chiaro carries the mark BYD's DiLink system looks for before it
  offers an app in split screen (#143, contributed by zuosus; not yet confirmed on a car). It
  needs a head unit on Android 13 or newer, such as DiLink 5.1 or DiLink 100: older DiLink units
  cannot install Chiaro.

### Changed

- **Today in the shape of Sky and Alerts.** The temperature and the sky's word, the day's
  sentence, then the ribbon; every day of the week opens on a card of its own.
- **The ribbon shows the sky**: the forecast's clouds hour by hour, the wet hours marked,
  sunrise and sunset under it.
- **A sentence on quiet days too**: when the next rain is due, when it is warmest, whether it is
  warmer or cooler than yesterday.
- **The sky says what you see.** An hour's word and icon come from how much light the clouds
  take, layer by layer: against satellite pictures, right in 66% of daylight hours instead of
  55%.
- **Fog needs a second opinion**, and keeps working after the German models stop forecasting
  the visibility on 30 November: 41% fewer invented fogs against airport reports. The
  Visibility tile shows only in fog.
- **«Rain possible» instead of «Rain likely»**, and four new icons: freezing rain, freezing
  drizzle, rain possible, snow possible.
- **Sky.** Tonight's card shows the real sky (stars, moon, planets, the hour's clouds), the next
  moment stands out, and adding or removing a moment can be undone.
- **Alerts opens with an answer**: whether there is a warning, and when your phone may ring
  next. Every alert says whether it is true right now; «New alert» is a floating button; the
  values in a message are words on a chip; thresholds move in your units.
- **The morning and evening summaries open with the day's sentence**, and a notification's
  lines always fit the screen.
- **Widgets**: one type scale, your launcher's corners, more on tall cards.
- **Settings, reviewed**, with a «Widgets» group; «My position» in Places opens at once.
- **Pressure says which way it is going**, and the chance of rain is printed from 20%.

### Removed

- **The Journal.** The fourth tab, with its log of updates, its trend strip, «How the forecast
  did» and the history of warnings and sky moments. «What changed» stays on Today.
- **The «Sky moments», «The hours ahead» and «The day's arc» widgets.** A card still on a home
  screen disappears; place a window or a taller «At a glance» in its stead.
- **The «Twelve dry hours» idea.** Alerts you made from it stay.

### Fixed

- **Alerts on saved places ring** even when the place you have open cannot be read, and an
  alert whose place you removed goes off at once.
- **Your alerts' «True right now» reads what Today reads**, and an alert edited or switched
  back on rings again.
- **Widgets on another place stay fresh** with no alerts on, and keep their settings on a new
  phone.
- **The Sky refreshes its forecast itself**, and an old forecast no longer prints «?» on every
  moment.
- **No fog over a clear morning**, and the right hour the night the clocks go back.
- **Closing a day of the week no longer crashes the app**, and «What changed» survives a pull
  to refresh.
- **A place reached offline gets its name** once you are back online.
- **Easier to read and to reach**: the sky's small text on a bright sky, the place name as one
  button, TalkBack reading the week as the screen shows it.

## [1.1.0] - 2026-10-01

**A clearer page, and an app that reads the forecast itself.** Each hour's icon and word now
come from Chiaro's own reading of the forecast's numbers, every screen has been redrawn, and
alerts, widgets and notifications do more with less noise.

Android 13 (API 33) or newer. Installs over 1.0.0 and keeps your places, alerts and settings.
Check the download with the `.sha256` file beside the APK, and the signing certificate against
the fingerprint in the
[README](https://github.com/fiorenzobrioni/chiaro#install).

### New

- **The forecast, read by Chiaro.** An hour's icon and word come from the rain, snow, chance,
  temperature, visibility and clouds; the numbers on screen stay the model's.
- **How much, not only how likely.** Today's rain and snow in millimetres, the cloud layer,
  and each day's rain, gusts and UV when you open it.
- **Your alerts' hours.** Any time, only in daylight, or one or two bands of your own.
- **A «New alert» card** to start from scratch, a «Serious heat» idea, and new things to watch
  (today's rain and snow, gusts, the European air index).
- **Journal: how the forecast did**, on the days already over.
- **Notifications with pictures**: the next hours of rain, the day's temperature, the warning
  levels. Quiet from 22:00 to 7:00, except red warnings and sky reminders.
- **«In words» shows the next hours** on a tall card, and every widget's settings show the
  card itself at its real size.
- **A new app icon**: the day in a ring.

### Changed

- **Today, redrawn.** The ribbon as light, the sun and moon in the sky, the next hours as a
  curve, the temperature in whole degrees, the forecast for now when the data is old.
- **Sky, redrawn.** Tonight as a night sky, the moments grouped by day with a countdown.
- **Alerts and Journal, lighter to read**, and Settings with a live preview of the appearance.
- **The hours mean the hour that starts.** «15 · 60%» is the chance from 15 to 16.
- **Air quality on the European scale in Europe**, and pollen on each species' own scale.
- **Fewer false alarms.** A storm with under 20% chance no longer raises «Bad weather»; rain
  is announced once per spell.
- **Back follows your finger**, with a preview of the page behind it.

### Fixed

- «In words» no longer drops its temperature on days with a warning, or cuts its last line.
- An overcast sun no longer looks like the moon.
- The week's word follows the day, not its single worst hour.
- A forecast without UV no longer empties the app.
- A rule about today no longer fires twice a day.

## [1.0.0] - 2026-09-21

**The first release.** Chiaro answers the question people actually have: is it worth
going outside, and when. A computed sky as the hero, one sentence before any number, an
agenda of the day's sun and sky with a verdict on each moment, a journal of how the
forecast changed, and alerts the reader writes themselves. Free, no account, no ads, no
tracking, no API key.

Android 13 (API 33) or newer. The APK on this page is minified and signed with the
release key; `mapping.txt` beside it is what makes a stack trace from it readable.

### What is in it

- **Today** — one scroll that starts with a **computed sky**: a gradient built from the real
  position of the sun, the cloud cover and the moon, carrying the place, the temperature and
  the **headline sentence** ("umbrella around 17:00, clearing after 19:00"), which is absent
  when there is nothing worth saying. Under it the next 24 hours with a rain sparkline, the
  rest of the day as one merged timeline of sun, moon and weather turns, what changed when
  the last update moved the week, the seven days on one shared temperature scale, and a
  details grid where every number carries its consequence: UV 8 is "burns in about 15
  minutes, cover up", not an 8.
- **Sky** — tonight's verdict on the dark window with the numbers that decided it, the
  moments ahead as an agenda rather than a log, the calendar of what is coming (meteor peaks,
  the next full moon, solstices and equinoxes) with an honest "too far out to say" past the
  forecast's horizon, and a catalog of **60 moments** in seven groups, each teaching what it
  is in one line. Nine carry a camera and a direction to look in. All computed on the device,
  with no network at all.
- **Sky reminders** — a bell on any moment, delivered by a single deliberately inexact alarm
  (15 minute floor, no exact-alarm permission asked), re-armed on boot, and suppressed when
  the sky is going to hide the event unless you ask for it anyway.
- **Official warnings** — in Italy, the Protezione Civile's criticality bulletin. The 187
  zones are bundled as geometry, so a place is located by where it is rather than by how its
  name is spelled, offline and for the device position too. A level is always a word and a
  glyph before it is a colour.
- **Alerts** — four ready-made switches that say exactly what they send and when, then your
  own: five templates, and a builder that is a sentence of tappable chips. Values are picked
  and never typed, so an alert cannot be written wrong. **Try it now** runs a rule against the
  forecast already on the phone and says what it would have done, posting nothing. Your
  message is your content: never rewritten, never translated.
- **Journal** — every update is already a row in the database, read back as prose and grouped
  by day: forecast revisions with their numbers, alerts that fired, sky moments observed, and
  updates that failed with their reason in plain language. Under it the forecast drift strip,
  built entirely from data already on disk.
- **Places** — a horizontal pager between saved places, with search as you type, recent
  searches, reorder, and swipe to remove with an undo. Location is coarse only and optional,
  never taken in the background.
- **Five home-screen widgets** in Glance — Now, Today, In words, Sky and The day's arc, the
  last resizing from one cell to sixteen. Each configured on its own, reading the same
  builders the app reads, so the home screen and the app cannot print two different sunrises.
- **First run** — one screen and two answers, and the location permission asked only after
  the sentence explaining why. Then the notification question, put in words before the system
  puts it in a dialog. Skipping is allowed and lands on a real "no place yet" state.
- **The guide** — a tour of the four screens in both languages, teaching with the app's own
  components. It never explains a control: a control that needs explaining is a bug here.
- **Appearance** — two palettes (Paper and Vivid), three typefaces (Google Sans, Inter, the
  phone's own), two weather-icon families drawn from Meteocons v3 by a tool rather than by
  hand, animated unless the phone asks for less motion, in light, dark or whatever the system
  is doing.
- **Offline, honestly** — the last successful report per place is kept with no TTL, so the app
  is never blank. Hours that have already happened are dropped, stale data states its real
  age, and there is no full-screen spinner in this product.
- **Battery as a feature** — one shared periodic job carries the fetch, the alerts, the rules
  and the sky observation. No foreground service, no background location, no push service.
- **Italian and English** through the system per-app language picker. Everything Chiaro
  renders is prose or data, so everything localizes, notifications and widgets included.

### Deliberately not in 1.0.0

Radar and satellite imagery (the provider has none, and that is a stated position rather than
a gap to hide), tides, aurora, air-quality forecasting beyond the current index, Wear OS,
sharing, and a second provider.

### The full record

Chiaro reached 1.0.0 with no release before it, so the entry-by-entry development history is
long enough to be its own document: it is in
[docs/CHANGELOG-1.0.0.md](https://github.com/fiorenzobrioni/chiaro/blob/main/docs/CHANGELOG-1.0.0.md).
