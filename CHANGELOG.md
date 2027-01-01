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

### Fixed

- **The air quality no longer says «0, clean air» when the provider's feed is empty.** For a
  day in December 2026 Open-Meteo served zeros for the whole of Europe, and Today, the morning
  summary and the alerts on the air read them as clean air. Chiaro now tells an empty feed from
  a true zero: with an empty one the air and the pollen are not shown, and a true zero still is.
- **The widgets' finishes, and their sky, without bands.** Glass had a greyish stripe a third of the way down, and
  every finish and the sky showed faint steps in its shading. The light now runs in one smooth curve and is
  painted at the card's own pixels.
- **Sky reminders no longer get lost.** Two moments that begin together, like the sunrise and the
  morning's golden hour, or a reminder due while the phone was holding another back, left only one
  notification. Each now has its own, and one that came due while the phone was off arrives when it is
  back on, if its moment is still ahead.
- **The dark of the night where it begins after midnight.** In late spring and summer, from Aosta to
  Amsterdam, the Sky could show a dark window in broad daylight and offer stars at noon. The night is now
  the one between two noons.
- **Undo puts back the last place you removed**, and the message leaves by itself. With two removals in
  a row it could put back the first.
- **Alerts opens at once on a slow connection**, instead of staying empty until the bulletins answered.
- **The list of places speaks your unit**: it was in Celsius for everybody.
- **A clock set back no longer stops the updates**, and a full storage no longer hides a forecast that
  has arrived.
- **Under the midnight sun TalkBack says the sun never sets**, where it said it never rises.
- **The clouds go where the wind blows.** On Today and on the Sky they drifted the other way, against
  the snow falling in front of them, and jumped when the hour's wind changed.
- **The evening's light where it runs past midnight.** Far north the summer's blue hour was missing, and
  the ribbon of the day was already painted as night before the evening's dusk.
- **The window widget names the right day.** A full moon ten days away read «tomorrow»; it now says its
  date, and a moment already under way says «now».
- **The widgets' lists at the largest text sizes** are no longer cut, and a tall window on a foldable
  stays within what Android accepts.
- **The Southern Taurids peak in early November**, as the International Meteor Organization's calendar
  has them, not on 10 October.
- **The guide says what the app does today**: the widgets' chapter, what Chiaro sends, and seven facts
  about twilight, the blue and golden hours, the solstice and the white nights.

- **The humidity tile no longer calls damp air dry.** On a cold day it read «Dry, crisp air» under a
  humidity of 94%, in fog too. It now reads the humidity with the dew point.
- **The peak of the chance of rain says when it is tomorrow's.** At 19:00, «peaking at 23% around
  19:00» was the next day's hour and read as now.

- **A danger of one hour is said once.** Its notification repeated the hour under the sentence and gave the
  temperature as «-1° to -1°»; it is now one line, «Temperature -1°».
- **A danger has one name.** Today said freezing rain, a thunderstorm or heavy rain where the notification of
  the same hour said freezing drizzle, a strong thunderstorm or heavy showers. Heavy snow showers are heavy
  snow in both.
- **The rules read as sentences.** «When the temperature now is at least 12°» had no verb in Italian, and
  the gusts «is» in English.
- **A moonlit night no longer contradicts itself** on the Sky, where one line called the sky dark for
  hours and the next said it never was.
- **Settings say what Android's backup keeps.** The privacy row said that your places, alerts and
  settings stay on the phone; with Android's backup on, a copy of them is in your Google account. The
  copy is now made only when a screen lock can encrypt it, and your recent searches are left out.
- **The week's icons are the day's, not the small hours'.** A shower, a storm or an hour of freezing rain
  before six in the morning was the icon of the whole day. The icon now reads from six to midnight, and the day's
  sentence opens with its night.
- **A danger is said when it is due.** One hour of heavy snow or of a storm could read «all day» in the sentence of
  a day of the week.
- **A storm tomorrow is said tomorrow's storm.** The evening before, Today and the widgets said an umbrella, the
  next rain or the heat. They now say «Thunderstorm possible» with its part of the day, and so for ice, heavy snow
  and gales.
- **A rain that stops and comes back says so.** «Rain should stop around 10:00» left out the rain of the
  afternoon; it is now a break, with the hour it starts again.
- **The week's chance of rain is of the hours its icon shows.** A sunny day could read 90% for a rain that ended before
  six.
- **A few drops under a cloud are called that.** After a rainy night the week said «showers in the afternoon» under
  the icon of a dry day.
- **Today's row has a night.** After dark a clear evening still wore a sun, in the week and on the widgets.
- **A day of the week tells its night first.** The rain of the small hours was said after the evening, with
  the morning's frost, and read as the night after.

### New

- **Is it raining now? In Italy the radar answers.** The top of Today reads the Protezione Civile's radar, data about
  ten minutes old: a rain the forecast missed is said, and one that is not there is not. On 24 airports it saw 72% of the
  rains against 55% before. The widgets say the same. Where the radar cannot see or does not answer,
  the last row of the details says so.
- **A drizzle the radar barely hears is no longer called fog or dry.** Between 0.1 and 0.5 millimetres an hour it rains if at least half
  of the models have rain there too, ItaliaMeteo's ICON-2I among them. When the radar is missing it rains if more than half of them say so,
  and the sentence says «possible». On 24 Italian airports in December 2026 Today and the widgets see 74% of the rains, from 64%, and are right as often;
  with no radar 60%, from 52%, and right more often.
- **The hour you are in agrees with the top.** The ribbon, today's row and its first hour could stay dry under a top that said rain, or the other way round.
- **A light rain the radar sees has to have two models with it.** Up to 2.5 millimetres an hour it can dry up in the air before it reaches the
  ground, and the top of Today said «it is raining» over a dry street. Now at least two of the models must have rain there too; without them only the radar's
  card says it, «The radar sees rain here». In December, at 24 Italian airports, the top is right 77% of the times from 74%, and sees 69% of the rains from 72%.
- **Rain nearby, seen by the radar.** When it rains within 25 km of a place in Italy, or within 75 with rain expected in the next two hours, Today shows the radar's image with how
  far it is and on which side. A tap opens it whole, within 25 or 75 km, on a map of Chiaro's own: mountains, sea, lakes and rivers with their names, borders and towns, by day and by night, with nothing more to download. The rain is in four blues, from light to very heavy (30 mm/h and more), with the number each begins at. The title says «rain or snow» when it falls on ground near the snow line, not only when it is cold at your place. At its foot, the way to the Protezione Civile's own map, for the whole of Italy.
- **Very light rain on the radar's map.** From 0.1 millimetres an hour, drawn as a pale veil: a drizzle the map left out until now. Often nothing of it falls on the ground, so the top of Today counts it as rain only when the models agree.
- **The radar is always there.** The last row of Today's details says how far around no rain is seen, or that the radar is not answering, and opens its image in any weather.
- **A second road to the radar.** When the Protezione Civile's data service does not answer, the same radar is read from the files of its website, on Today and on the widgets. The foot of the radar's
  page says so in small type.
- **Which way the rain is going.** On the radar's page, «The last hour» plays the images of the hour before, one every five minutes, once and then it stops. A finger on the dots moves through them. They are
  downloaded only when asked for, about a megabyte in all, and an image that did not arrive leaves its dot empty. It shows where the rain has been, never where it will be.
- **Official warnings in the United States.** For a place there Chiaro shows the National Weather Service's
  alerts, on Today, on Alerts, in the day's sentence and as a notification: advisory, watch or warning, each
  with its own hours and the service's own text. It looks about once an hour, so keep the phone's emergency
  alerts on for tornadoes and flash floods.
- **The pollen of the days ahead.** An open day of the week says how much and which, «High pollen: grass and
  trees», from moderate up: today and the two or three days after it, for places in Europe.
- **The rain nearby in most of Europe.** Outside Italy too Today now shows the radar's image of the rain around the place, with
  its own page, within 25 or 75 kilometres, and the last hour to play back: how far the rain is, on which side, a shower or a
  front. The image is EUMETNET's, the national weather services' radars together, one every fifteen minutes, over a map of
  Europe drawn like Italy's, which works offline and makes the app about 10 MB larger. A rain that radar sees and the forecast missed is said at the top of Today
  and on the widgets; one it does not see is not taken away, because it misses many. Greece, Turkey, Albania and a few other areas are not covered.
- **San Marino and the Vatican have the rain radar.** They stand inside the image of the Protezione Civile's,
  and until now it was read for places in Italy alone.

### Changed

- **In Italy the rain of the next 24 hours is more than half of the models'.** Six are asked: the place's own, ECMWF's, the Met Office's, KNMI's, DMI's and ItaliaMeteo's. On 24 airports in
  December 2026 the hours said rainy with nothing falling are a quarter fewer, and a little more of the rain is seen. For the two days after, two of three decide: the place's own, ItaliaMeteo's and ECMWF's. A rain that only the place's own model has is now «possible». The amount is always one model's, never an average.
- **The temperatures of the days ahead lean on three models.** Until this time tomorrow nothing changes; from there the average of the
  place's own model, which counts twice, ECMWF's and the Met Office's counts more and more, whole from the third day. Four to seven
  days ahead the low is about a tenth of a degree closer to what airports measured; the high is closer in the Po valley and about the same elsewhere.
- **Lighter updates. The models that confirm the fog and the sky are asked every three hours instead of at every
  update, and when they do not answer the last ones stand in. A fifth less traffic for the free service Chiaro relies on.
- **A heat that lasts no longer rings every day.** The notification comes when it begins, every three days while it
  lasts, and when it reaches a feels-like of 38°. Today still says it every day.
- **Fog on the way is a possibility**, «Fog possible this evening»: it comes less than one time in two. The fog you
  are in is still a fact, and so is the morning's frost beside it.
- **The chance of rain of today and tomorrow is the day's.** It was the rainiest hour's, and a day can get wet in any
  of its hours: where the forecast puts rain in the day it is now higher. Checked on 4 672 days at 26 airports.
- **A wet day opens on its rain.** The sentence of a day of the week says what falls first and then the sky,
  «Rain in the evening, mostly clear before that», in three parts at the most.
- **The widgets say the next rain.** On a quiet day «Clear, rain tomorrow» stands where «Clear» repeated the icon.
- **A few drops are not an umbrella.** Under a millimetre and three hours, Today and the widgets say «A few drops
  around 19:00», and the rain's notification stays silent: both keep the umbrella for a rain that needs one.
- **Rain, snow or a storm in a sunny day is drawn with its sun**, in the week and on the widgets, and a gale has its mark under
  the day's icon.
- **A storm on the way is a possibility**, in the sentence and in its notification: it comes at the hour named less
  than one time in two.
- **Heat speaks from a feels-like of 35°**, the notification's own bar, and never over a storm. From 32° it was the
  sentence of most summer mornings.
- **Freezing rain says what it is.** In Italian it is «Pioggia che gela», water that turns to ice on the
  ground, in the place of «Pioggia gelata». While it is on the way it is a possibility, with what to do
  about it, and its icon is drops over a slab of ice, where drops and a crystal read as rain and snow.
- **The first run opens on the sky.** The name and the first questions stand on Chiaro's own sky, from day
  to evening, with fewer words under it.
- **«Explore» can be seen**, a light pill on the night; and an event's page has the way to its night's sky,
  which was a link under every row.
- **Alerts and Settings say it shorter.** The switches in two lines (the guide keeps the rest), privacy in a
  row that opens, the credits on a page of their own.
- **The guide opens on its chapters**, each a tap from what it says, and is half as long.
- **Shorter notes.** A widget's settings say each option in a line, an arrow, ↗, marks what leaves the app, and
  the official warning's page says who issued it and when under its title.
- **One ground for every list.** The places and the Sky's catalog stood on patches of another colour, the
  places with square corners; Settings' bar and the widgets' settings had colours of their own.
- **Alerts says who answers.** The card opens with «Protezione Civile», with the zone small under the
  answer; the bulletin's hours are no longer painted in the yellow of a yellow warning.
- **Today, tidied.** The navigation bar takes the page's colour, so the cards no longer melt into it;
  in the week every icon stands level with its day; in the details the values of a row share one
  line. The day's next moment says «In 6 hours» and nothing more, as on the Sky; no rain is «0 mm»; the
  sentence no longer repeats the high printed above it.
- **In the details, what a number means comes before the number behind it.** «Cold, damp air» is now
  the line you read, with the dew point small under it.
- **The verdict stands under its moment's name**, on Today and on the Sky, without a pill around it:
  the lists are shorter and the week is nearer.
- **The golden hour keeps its colour to the foot of the sky**, where it used to turn olive.

## [2.1.0] - 2026-12-15

**The whole night sky to explore, the Aeronautica Militare's levels in Italy, ground frost, and
weather icons of Chiaro's own.** The Sky opens on tonight's sky and lets you walk through it
with a finger or by pointing the phone. In Italy the Aeronautica Militare's levels stand under
the Protezione Civile's warning. The day's sentence says the ground frost, a possible
thunderstorm and what is already under way, and says less where the forecast knows less: an
hour instead of a minute, a part of the day instead of an hour.

Android 13 (API 33) or newer. Installs over 2.0.0 and keeps your places, alerts, widgets and
settings. **What does not come with you**: «What changed» on Today, and the choice of an icon
style, in the settings and on the widgets (see Removed). Check the download with the `.sha256`
file beside the APK, and the signing certificate against the fingerprint in the
[README](https://github.com/fiorenzobrioni/chiaro#install).

### New

- **Explore the sky.** «Explore», on the Sky's sky, opens the night on the whole screen, from
  the horizon to straight overhead: drag it, pinch it, change the hour or the night. The moon,
  the planets and the brightest stars are named where they stand, and «Constellations» traces
  the eighty-eight.
- **Touch a thing in the sky, or point the phone at it.** Tap the moon, a planet, a star with a
  name or a shower's radiant to read what it is, where it stands and when it rises and sets. On
  a phone with a compass, «Point the phone» makes the sky follow the phone. «Worth seeing»
  lists what the night holds, and an event under «Coming up» opens the sky of its night.
- **The Aeronautica Militare's levels, in Italy.** Fog, wind, snow and ice, thunderstorms, heat
  and cold, for the whole region, under the Protezione Civile's warning on Today and on Alerts,
  with a switch and a notification of their own (a yellow makes no sound, none rings at
  night). They say how intense a phenomenon will be and are never called an alert. An orange or
  a red also leads Today's sentence and the widgets'.
- **Ground frost.** On a clear, calm night the grass and the cars go white while the air stays
  above zero. Today's sentence, the summaries, the week and the widgets now say it, and a
  frosty morning opens with it. Measured against the ground of 27 Swiss stations.
- **A thunderstorm possible on the day.** Where the forecast names no storm but rain falls in
  unstable air, the day says «A chance of thunderstorms in the afternoon». Such a day has its
  storm about one time in two, and it is said as a possibility: never an hour's icon, a warning
  or a notification of its own.
- **«High cloud», a sky of its own** (in Italian «Velato»): the milky sky under a veil of high
  cloud, with its icon, where the app said «Mostly clear».
- **Drag the day.** The ribbon under the temperature is a handle: the sky, the temperature and
  the word become that hour's, ahead and back. Let go and it is now again.
- **More in the drawn sky.** Fog and thunderstorms, Mars and Saturn beside Venus and Jupiter,
  an amber moon just risen, a meteor now and then on the peak night of a strong shower. The
  Sky's sky and the window widget draw the fog and the storm too.
- **Mars tonight, Saturn tonight.** Two new moments, sixty-two in all.
- **A finish and a seventh colour for the widgets.** A plain card can be flat or take one of
  three lights (Glow, Glass, Aurora); ochre joins the six colours.
- **The wind on a dial** in its tile, and **«Animated sky»** in Settings → Appearance, which
  holds the drawn sky still.
- **A warning stays in sight on Alerts** while you scroll down among your alerts.

### Changed

- **The weather icons are Chiaro's own.** Every drawing of the weather is new, on the screens,
  the widgets and the notifications: one family, in one variant, still. The app's icon is new
  too: the blue hour.
- **The clouds of three models.** The cloud of every hour, and the sky's word and drawing that
  read it, is the average of three weather models. Against the satellite, over the summer of
  2026 at 26 airports, the sky it says was right in 84% of the daylight hours instead of 77%.
- **Fog is two models, never one**, and «Showers» are said when the air is unstable, not when
  one model's scheme says so. A light shower that is not likely is «Showers possible».
- **The sentence says less where the forecast knows less.** The next two hours to the hour, not
  the minute («Light rain possible within the hour»); frost without the hour of the low; fog by
  the part of the day; the umbrella only for rain the forecast can measure.
- **And more where it knows.** What is under way and when it ends («Thunderstorm until about
  16:00»), rain that turns to snow, gusts said as gusts, the morning's sentence about the
  morning and the evening's about the night and tomorrow.
- **Today.** What the air feels like stands beside the sky's word. From sunset the line under
  it says tonight's low and tomorrow's high. Today's row of the week is the rest of the day and
  has its sentence, a day's rain says how likely it is, and the pollen level is the day's.
- **Sky opens on the night**, tonight's sky from edge to edge, as Today opens on the day. Its
  moments are the rows of Today's agenda, and «Behind the clouds» is a look that lasts the
  visit, no longer a setting.
- **Alerts opens on the place**, like Today and Sky. On both pages «Add» is in the section's
  title, where a floating button stood over the last row.
- **Widgets.** A livelier sky behind them and words in full white; «At a glance» one row high
  redrawn, the icon as tall as the card and the temperature over the place; tonight's low and
  tomorrow's high from sunset; a sentence kept true between two updates, with no download; a
  warning for tomorrow that says «tomorrow».
- **The ideas «Snow tomorrow» and «Ice tomorrow morning».** The first now needs a chance of at
  least 20%, the second watches the ground frost too. Alerts already made from them keep what
  they were written with.
- **The first run opens on what Chiaro is**, before it asks for a place.

### Removed

- **«What changed»**, the section of Today that said how the latest update moved the days
  ahead. Measured on a summer and a winter of forecasts, three revisions in ten were taken back
  by the next run: it said mostly the model's noise.
- **«Weather icons» and «Animated icons» in the settings, and the icon style in a widget's
  settings.** The icons are one family now, still, and there is nothing left to choose between.
  «Animated sky» stays.

### Fixed

- **Notifications stay true, and leave by themselves.** A warning's notification no longer
  says «Tomorrow» on the morning it is about, every notification leaves the shade when what it
  says is over, a sky reminder says the time and not the wait, and long lines break between
  phrases.
- **The summary's air quality is the number Today shows**: in Europe the notification printed
  the American index beside the tile's European one.
- **Sky.** «Tonight» is tonight on the evenings after a full moon, the night's first hours keep
  their clouds, the Quadrantids peak in January, and a moment past the end of the forecast says
  «Not sure yet».
- **The drawn sky.** It draws the clouds its word names, the moon's dark side is dark, rain and
  snow show on a moonless night, and in the tropics the sun no longer jumps across the sky at
  noon.
- **Words that contradicted each other.** A storm warning no longer quotes a chance of rain,
  «Overcast» no longer sits over «the rain stops in 30 minutes», drizzle on the hour is
  drizzle, and snow on the way says snow.
- **Widgets.** A card one row high no longer cuts its sentence for the high and low, a widget
  keeps up with its settings, and one can watch your position while the app looks at another
  place.
- **Today keeps its warnings when you come back to it**, and a place chosen from Sky or Alerts
  stays chosen.
- **Easier to read and to reach.** TalkBack says whether a switch is on, the alerts' hours
  follow the phone's twelve-hour clock, an alert's hour can be typed where the clock does not
  fit (a phone held sideways), and on a tablet the last row is clear of the system's bar.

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
