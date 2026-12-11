package com.callbackdev.chiaro.ui.icons

import androidx.annotation.DrawableRes
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import com.callbackdev.chiaro.R
import com.callbackdev.chiaro.data.WeatherIcons
import com.callbackdev.chiaro.domain.WmoCode
import com.callbackdev.chiaro.domain.model.MoonPhase
import com.callbackdev.chiaro.domain.model.PollenLevel
import com.callbackdev.chiaro.domain.model.PollenReport
import com.callbackdev.chiaro.domain.sky.SkyVerdictKind
import com.callbackdev.chiaro.ui.components.VerdictKind
import com.callbackdev.chiaro.ui.today.WeatherText

/**
 * The reader's icon style, provided by `MainActivity` from the settings alongside the
 * theme. FILL is the default a fresh install sees (15 ott 2026; LINE from 6 set); the accessors below read
 * this so every screen switches together, with no screen ever asked to care.
 *
 * `WeatherIcons.FILL` means Meteocons' **`flat`** since Fase 13, and the enum kept its
 * name on purpose: `flat` is what this app already shipped as its filled set — the v2
 * `fill` with every gradient flattened to its face color by the importer. Renaming the
 * constant would migrate a stored preference and rewrite a settings string, both to
 * describe the same drawing.
 */
val LocalWeatherIcons = staticCompositionLocalOf { WeatherIcons.FILL }

/**
 * The weather icon set, behind one lookup (DESIGN.md §4.5, §13.1).
 *
 * **Since 11 Dec 2026 every drawing a screen shows is Chiaro's own** ([ChiaroFamily], drawn by
 * `tools/draw_icons.py`): the conditions, the marks of the metrics, the Sky's events and the
 * moon's phases, one variant, for a light and for a dark ground. What follows is the family
 * they replaced, whose line ids are still the keys the policies below turn on: **Meteocons v3**
 * (github.com/basmilius/meteocons, MIT), imported as vector drawables by
 * `tools/import_meteocons_v3.py` from the `line` and `flat` styles and re-anchored by
 * `tools/reanchor.py` for the ground each set is picked for. The tables are generated
 * into [MeteoconsSets] from `tools/shipped_icons.py`; the policy — which weather code
 * gets which drawing, which metric gets which mark — is here, by hand, because it is
 * the part a person has to argue about.
 *
 * **Four sets, chosen by style and ground, and the dress no longer comes into it.**
 * Until Fase 13 the line set owed BOTH surfaces at once, which pinned every color into
 * Y ∈ [0.120, 0.283] and is why its sun was a bronze; the vivid palette got a second
 * line set to escape that ceiling on dark grounds. v3 ships a set per ground, so each
 * one only ever meets the surface it was measured against, the ceiling is gone on dark
 * (the sun is a real gold there), and `AppPalette` has nothing left to decide about an
 * icon. That is why these functions no longer take one.
 *
 * The `*Res` functions stay plain functions on purpose: they are unit-testable without
 * Compose, and the Glance widgets need resource ids, not ImageVectors — which is also
 * why they take the style as a parameter, while the `@Composable` accessors read
 * [LocalWeatherIcons].
 */
object ChiaroIcons {

    /**
     * The face of a drawing in one of the four sets: the composed drawings first, the
     * imported family after.
     *
     * Four tables and not one because only one of them is rewritten by
     * `tools/import_meteocons_v3.py` on every run; [ComposedIcons] is written by
     * `tools/compose_sun_cloud.py`, [ComposedFalls] by `tools/compose_falls.py` (Fase 14.13)
     * and [SkyMarks] by `tools/compose_sky_marks.py`, and they have to survive that. The
     * order matters in one direction only — no name is in two tables — so a composed
     * drawing is found first and an imported one falls through.
     *
     * `getValue` on the family and not `get`: a drawing that reached a screen without
     * being in the shipping list is a loud failure in a test, never a silent blank.
     */
    @DrawableRes
    private fun faceOf(
        @DrawableRes lineRes: Int,
        composed: Map<Int, Int>,
        falls: Map<Int, Int>,
        marks: Map<Int, Int>,
        family: Map<Int, Int>
    ): Int = composed[lineRes] ?: falls[lineRes] ?: marks[lineRes] ?: family.getValue(lineRes)

    /**
     * The style applied to a line resource id: the sibling for the style the reader
     * chose and the ground the icon will sit on. [darkGround] is the applied theme in
     * the app and the card's own ground in a widget (WidgetPalette).
     *
     * **Chiaro's own drawings come first, and for them the style chooses nothing**
     * (committente, 11 Dec 2026: the conditions as a trial, then the whole set the same day):
     * the drawings of `tools/draw_icons.py` are one variant, drawn for a light and for a dark
     * ground, and [ChiaroFamily] is keyed on the same line id as the four tables. Every id
     * this file names is in it (`ChiaroFamilyTest` reads the sources and fails over one that
     * is not), so what follows the `?:` is reached by no screen: it stays for the ids of the
     * family this one replaced, until that family leaves the repo.
     */
    @DrawableRes
    fun styledRes(
        @DrawableRes lineRes: Int,
        style: WeatherIcons,
        darkGround: Boolean = false
    ): Int = (if (darkGround) ChiaroFamily.darkOf else ChiaroFamily.lightOf)[lineRes] ?: when {
        style == WeatherIcons.FILL && darkGround ->
            faceOf(lineRes, ComposedIcons.flatDarkOf, ComposedFalls.flatDarkOf, SkyMarks.flatDarkOf, MeteoconsSets.flatDarkOf)
        style == WeatherIcons.FILL ->
            faceOf(lineRes, ComposedIcons.flatOf, ComposedFalls.flatOf, SkyMarks.flatOf, MeteoconsSets.flatOf)
        darkGround ->
            faceOf(lineRes, ComposedIcons.lineDarkOf, ComposedFalls.lineDarkOf, SkyMarks.lineDarkOf, MeteoconsSets.lineDarkOf)
        else -> lineRes
    }

    /**
     * The moving sibling of a static drawing, or **null** when this family has none —
     * which is the honest answer for the metric marks and for "not available", and the
     * signal the caller needs to fall back to the still one rather than to invent
     * motion. It is the answer for all of Chiaro's own drawings (11 Dec 2026): they are
     * still for now, and the twin of the Meteocons drawing each one replaced would be
     * another drawing starting to move in its place.
     */
    @DrawableRes
    fun movingRes(
        @DrawableRes lineRes: Int,
        style: WeatherIcons,
        darkGround: Boolean = false
    ): Int? = if (lineRes in ChiaroFamily.lightOf) {
        null
    } else (ComposedIcons.movingOf[lineRes] ?: ComposedFalls.movingOf[lineRes]
        ?: MeteoconsSets.movingOf[lineRes])?.let {
        when {
            style == WeatherIcons.FILL && darkGround -> it.flatDark
            style == WeatherIcons.FILL -> it.flat
            darkGround -> it.lineDark
            else -> it.line
        }
    }

    /**
     * The line drawing for a WMO code, before any style or ground is applied: the seam
     * [movingRes] and [styledRes] are both keyed on.
     *
     * **Codes 0, 1 and 2 are three different drawings** (12 set 2026), and it took three
     * goes. They shared one until Fase 13, which was the defect that opened the phase:
     * measured on 1 680 hours, code 1 carries a median 25% of cloud against code 2's 64%,
     * two buckets that do not overlap between their tenth and ninetieth percentiles. One
     * hour in six was drawn half again cloudier than forecast, under a word
     * (`cond_mostly_clear`) that said otherwise.
     *
     * Fase 13 gave code 1 Meteocons' own `mostly-clear`, and that was wrong the other way
     * round: measured in the source its cloud is **56 units of 128 against
     * partly-cloudy's 80** — 70% of the cloud for a sky that carries 39% of the cover —
     * and its sun shrinks from a 36-unit disc to 23, while at a quarter of cover the sun
     * is fully out. So on 11 set 2026 code 1 was given the plain sun instead: honest in
     * the words, mute in the hour strip and the week row, where there are none. That cost
     * was written down rather than waved past — 0 and 1 drew the same sky for 17,2% of
     * hours — and it is the reason this came back.
     *
     * **Code 1 now takes `sun-one-cloud`, which this repo composes rather than imports**
     * (committente, 12 set 2026; the recipe and its measurements are in the head of
     * `tools/compose_sun_cloud.py`). It is `clear-day` untouched — the same paths, the
     * same 0,92 scale, the same place — plus `cloudy`'s silhouette at 48,88% in the
     * bottom-right corner, cut out of the sun by the very mask `partly-cloudy` already
     * uses. Measured: the cloud is **43,1 units against partly-cloudy's 99,2** (43%,
     * where the shelved `mostly-clear` sits at 72%), the air between cloud and rays is
     * 1,80 to 2,45 against Meteocons' own 2,48, and the sun keeps seven rays of eight —
     * the south-east one stands behind the cloud. Between 0 and 1 exactly one thing
     * changes, and it is the thing that changes in the sky.
     *
     * **Code 2 takes `sun-half-cloud`, composed the same way** (committente, 13 ott 2026,
     * after the widget review): the same untouched sun, in the same place, with
     * `cloudy`'s silhouette at 78% over a third of its disc and its south and south-east
     * rays. It replaced Meteocons' `partly-cloudy`, a full cloud with a sliver of sun in
     * the corner, because the four skies did not climb in steps: from 1 to 2 the sun went
     * from whole to a sliver and moved corner, the cloud from small to full, and at the
     * hour strip's 32 dp the sliver was a few pixels, so 2 read as 3. Now the cloud grows
     * 0 → 49% → 78% → 100% and the sun goes whole → whole → a third hidden → gone. At
     * night the cloud sits higher and further right (the recipe's own centre), where the
     * crescent's lower horn goes under it instead of poking out beside it.
     *
     * **Showers are code 2 with what falls** (same day): `sun-half-cloud-rain` and
     * `-snow`, the same sun and cloud with the drops or flakes of Meteocons'
     * `partly-cloudy-*-rain/-snow` hung from the cloud's floor. They used to take those
     * drawings whole, which carry the sliver of sun behind a full cloud that code 2 had
     * just left: beside the new ladder a shower read as another sky, not as the same sky
     * raining. Now 2 → 80 changes one thing, the drops. The possible shower (1080, 6 dic
     * 2026) is the same sky with one drop fewer and the two left lighter: 80 → 1080 changes
     * one thing again, how sure the drops are.
     *
     * **The veiled sky takes `sun-veiled`** (committente, 17 nov 2026, chosen on a board
     * of candidates): `clear-day` or `clear-night` untouched, crossed by two strokes of
     * `haze` — its grey, its line, its round cap — over the top of the disc, at 47 and 58 of
     * 128, staggered. A covered sky that keeps its sun: no cloud is drawn, since what covers
     * it is a sheet, and the sun is whole below the veil. On the ladder it sits between the
     * one cloud and the larger one, and it is the only sky drawn with strokes, so at 32 dp it
     * is told from both by its shape. Its strokes drift as `fog-day`'s lines do.
     *
     * The imported `mostly-clear` stays in the repo, unused, for the day the choice is
     * revisited again. Most apps collapse 0 and 1 for a poorer reason, having no such
     * drawing at all: Home Assistant's Open-Meteo integration maps both to `sunny`.
     *
     * Rain, drizzle and snow take their cloud with them (one cloud, the overcast sky's) rather than
     * falling out of nothing: from the same hours, when it rains the sky IS closed —
     * code 51 never below 88% of cover, code 61 never below 87%. Showers keep the
     * partly-cloudy sky, because a shower is the sky that lets the sun back between two
     * of them.
     *
     * An unrecognised code draws **`not-available`**, not a cloud. The word beside it
     * already says "unknown conditions", and a cloud there would be the screen
     * inventing weather nobody forecast.
     *
     * **96 and 99 draw the plain thunderstorm** since 24 set 2026, like their word
     * («Temporale forte»): outside the ICON family Open-Meteo writes 96 for a strong
     * thunderstorm and never writes 99, so the hail these drew was hail nobody
     * forecast. The branches are the [WmoCode] entries, so a code the table gains
     * cannot fall through to a drawing by accident.
     */
    @DrawableRes
    fun conditionLineRes(wmoCode: Int, night: Boolean = false): Int = when (WmoCode.of(wmoCode)) {
        WmoCode.CLEAR -> if (night) R.drawable.mc3_clear_night else R.drawable.mc3_clear_day
        WmoCode.MAINLY_CLEAR -> if (night) ComposedIcons.mostlyClearNight else ComposedIcons.mostlyClearDay
        WmoCode.PARTLY_CLOUDY -> if (night) ComposedIcons.partlyCloudyNight else ComposedIcons.partlyCloudyDay
        // The veil (17 nov 2026): the same untouched sun or moon, crossed over the top of its
        // disc by two strokes of `haze`. No cloud, because the cover is a sheet and the sun is
        // there; set where it does not read as a sunset nor cut the level rays.
        WmoCode.VEILED -> if (night) ComposedIcons.veiledNight else ComposedIcons.veiledDay
        // `cloudy`, one cloud, since the review of 12 ott 2026: `overcast` draws a second,
        // darker cloud peeking over the first, and at the strip's and the week's sizes
        // that back cloud read as a crescent — «partly cloudy at night» at 13:00, beside
        // the real night glyph at 04:00. One cloud says overcast and nothing else. Since
        // the icon review of 13 ott 2026 everything that falls from a closed sky falls
        // from that same one cloud (`drizzle`, `rain`, `sleet`, `snow`, the storms): the
        // `overcast-*` drawings carried the back cloud too, the same crescent beside the
        // drops, and a rainy hour after a grey one changed two things where one changed.
        WmoCode.OVERCAST -> R.drawable.mc3_cloudy
        WmoCode.FOG, WmoCode.RIME_FOG -> if (night) R.drawable.mc3_fog_night else R.drawable.mc3_fog_day
        WmoCode.DRIZZLE_LIGHT, WmoCode.DRIZZLE_MODERATE, WmoCode.DRIZZLE_DENSE -> R.drawable.mc3_drizzle
        // Likely rain is a possibility, never drawn as a downpour. Until Fase 14.13 it took
        // the drizzle, the lightest rain there is (25 set 2026), and in the hour strip, where
        // there are no words, a 60% chance and a drizzle that falls were one drawing. Now it
        // is the drizzle's cloud with one drop fewer and the two left lighter
        // (`tools/compose_falls.py`): the possibility drawn as such.
        WmoCode.RAIN_LIKELY -> ComposedFalls.rainPossible
        // Freezing rain is rain: what falls is liquid, and it freezes on the ground. The
        // family has no drawing of that, so until Fase 14.13 it drew plain rain and drizzle,
        // the one danger of the table without a glyph of its own (`overcast-sleet` — drops AND
        // flakes — went to rain and snow together, which is exactly what it draws, 25 set
        // 2026). Now it is that same rain or drizzle with the crystal of `snowflake` under the
        // cloud, bottom right, where the ice forms: on the ground. The word and the
        // «Maltempo» banner, which fires for ice at any chance, say the rest.
        WmoCode.FREEZING_DRIZZLE_LIGHT, WmoCode.FREEZING_DRIZZLE_DENSE -> ComposedFalls.freezingDrizzle
        WmoCode.FREEZING_RAIN_LIGHT, WmoCode.FREEZING_RAIN_HEAVY -> ComposedFalls.freezingRain
        WmoCode.RAIN_AND_SNOW_LIGHT, WmoCode.RAIN_AND_SNOW -> R.drawable.mc3_sleet
        WmoCode.RAIN_SLIGHT, WmoCode.RAIN_MODERATE, WmoCode.RAIN_HEAVY -> R.drawable.mc3_rain
        WmoCode.SNOW_SLIGHT, WmoCode.SNOW_MODERATE, WmoCode.SNOW_HEAVY, WmoCode.SNOW_GRAINS ->
            R.drawable.mc3_snow
        // Likely snow shared the one snow under a cloud until Fase 14.13, its word saying
        // «probabile» and its drawing not; now the same cloud with one flake fewer, lighter.
        WmoCode.SNOW_LIKELY -> ComposedFalls.snowPossible
        WmoCode.SHOWERS_SLIGHT, WmoCode.SHOWERS_MODERATE ->
            if (night) ComposedIcons.showersNight else ComposedIcons.showersDay
        // A possible shower (6 dic 2026) is a shower of its day and a possibility of its hour,
        // and is drawn as both: the showers' sky, where the sun comes back between two cells,
        // with one drop fewer and the two left lighter, the rule likely rain is drawn by. With
        // likely rain's closed cloud it changed sky beside a real shower instead of rain.
        WmoCode.SHOWERS_POSSIBLE ->
            if (night) ComposedIcons.showersPossibleNight else ComposedIcons.showersPossibleDay
        // A violent shower closes the sky: the rain's drawing, its one cloud (13 ott 2026;
        // `extreme-rain` was the darker double cloud, the back one a crescent again). The
        // word says how hard, as it does for heavy rain.
        WmoCode.SHOWERS_HEAVY -> R.drawable.mc3_rain
        WmoCode.SNOW_SHOWERS_SLIGHT, WmoCode.SNOW_SHOWERS_HEAVY ->
            if (night) ComposedIcons.snowShowersNight else ComposedIcons.snowShowersDay
        // A storm with its rain, and a storm over a dry hour without (25 set 2026). One cloud
        // and no sun since 13 ott 2026: `thunderstorms-day-*` was the sliver of sun behind a
        // full cloud that code 2 and the showers left that day, and a storm is a closed sky.
        WmoCode.THUNDERSTORM, WmoCode.THUNDERSTORM_STRONG, WmoCode.THUNDERSTORM_SEVERE ->
            R.drawable.mc3_thunderstorms_rain
        WmoCode.THUNDERSTORM_POSSIBLE -> R.drawable.mc3_thunderstorms
        null -> R.drawable.mc3_not_available
    }

    /**
     * The icon for a WMO code. [night] picks the nocturnal variant where one exists — a
     * clear night is not a sunny day, and that is the only place in the mapping where
     * the distinction changes anything.
     */
    @DrawableRes
    fun conditionRes(
        wmoCode: Int,
        night: Boolean = false,
        style: WeatherIcons = WeatherIcons.LINE,
        darkGround: Boolean = false
    ): Int = styledRes(conditionLineRes(wmoCode, night), style, darkGround)

    @Composable
    fun condition(wmoCode: Int, night: Boolean = false): ImageVector =
        ImageVector.vectorResource(
            conditionRes(wmoCode, night, LocalWeatherIcons.current, darkGround())
        )

    /** One drawing per [MoonPhase] name — the same classifier the report carries. */
    @DrawableRes
    fun moonPhaseRes(
        phase: MoonPhase,
        style: WeatherIcons = WeatherIcons.LINE,
        darkGround: Boolean = false
    ): Int = styledRes(moonPhaseLineRes(phase), style, darkGround)

    /** The undressed drawing for a phase, so [skyJobLineRes] can name a moon by its
     * phase without going through a ground it has not been told about yet. */
    @DrawableRes
    private fun moonPhaseLineRes(phase: MoonPhase): Int = when (phase) {
        MoonPhase.NEW_MOON -> R.drawable.mc3_moon_new
        MoonPhase.WAXING_CRESCENT -> R.drawable.mc3_moon_waxing_crescent
        MoonPhase.FIRST_QUARTER -> R.drawable.mc3_moon_first_quarter
        MoonPhase.WAXING_GIBBOUS -> R.drawable.mc3_moon_waxing_gibbous
        MoonPhase.FULL_MOON -> R.drawable.mc3_moon_full
        MoonPhase.WANING_GIBBOUS -> R.drawable.mc3_moon_waning_gibbous
        MoonPhase.LAST_QUARTER -> R.drawable.mc3_moon_last_quarter
        MoonPhase.WANING_CRESCENT -> R.drawable.mc3_moon_waning_crescent
    }

    @Composable
    fun moonPhase(phase: MoonPhase): ImageVector =
        ImageVector.vectorResource(
            moonPhaseRes(phase, LocalWeatherIcons.current, darkGround())
        )

    /**
     * **The drawing for a sky moment, by its job id — and there is one table, not two**
     * (21 set 2026, committente, from a home screen: «l'icona dell'evento "Luna piena al
     * crepuscolo" non sembra corretta ed è diversa da quella che compare nell'app»).
     *
     * It was exactly that. The Sky screen and the Sky widget each carried their own
     * `when`, the screen's was kept up with the catalog and the widget's was not, and
     * Fase 19 and Fase 28 between them added twenty-five jobs the widget had never heard
     * of — the planets, the pairs, the eclipses, the four moons the calendar names, the
     * earthshine, the zodiacal light, the white nights, the Milky Way, the earliest sunset
     * and the latest sunrise, the perihelion and the aphelion, and the full moon at dusk
     * the reader was looking at.
     * All of them fell through to the meteor shower's drawing, so a card and a screen
     * showing the same subscription showed two different pictures of it.
     *
     * So the policy lives here now, once, in the one object that owns which drawing a
     * thing gets, and `SkyScreen` and the window widget's rows both read it. `SkyMomentIconTest` walks
     * [com.callbackdev.chiaro.domain.sky.SkyJobCatalog] and fails the build when a job is
     * added without one, because the way this drifted was silence: an unlisted id is a
     * legal `when` and a wrong picture.
     *
     * The fallback is the meteor shower's own drawing, which is what it is FOR: the
     * catalog's thirteen `meteor.*.peak` jobs are the arm that has no other name.
     */
    @DrawableRes
    fun skyJobLineRes(jobId: String): Int = when (jobId) {
        "sun.rise", "twilight.civil.am", "sun.latest_rise" -> R.drawable.mc3_sunrise
        "sun.set", "twilight.civil.pm", "sun.earliest_set" -> R.drawable.mc3_sunset
        // The plain sun: the star itself, where the moment is about where it stands
        // rather than about a horizon it is crossing.
        "solar.noon", "earth.perihelion", "earth.aphelion" -> conditionLineRes(0)
        // The golden hour keeps the sun and loses the horizon line — see [goldenHour]
        // for the 6 units in a 128 box that made three moments one picture.
        "golden_hour.am", "golden_hour.pm" -> R.drawable.mc3_clear_day
        // The blue hour (committente, 25 ott 2026; redrawn 9 nov 2026): the sun just under
        // the horizon, dashed as the new moon is, with the first stars over it, composed by
        // tools/compose_sky_marks.py. It was the star, the nautical twilight's and Venus's,
        // which said nothing of what defines it: the sun from -4° to -6° under the line.
        // The white nights take it too (9 nov 2026): nights that never get dark, the sun
        // just under the horizon all night, where the starry night with its moon said the
        // opposite. The nautical twilight keeps the star, the sky of the first stars.
        "blue_hour.am", "blue_hour.pm",
        "night.white.start", "night.white.end" -> R.drawable.mc3_horizon_star
        "twilight.nautical.am", "twilight.nautical.pm" -> R.drawable.mc3_star
        "twilight.astronomical.am", "twilight.astronomical.pm" -> R.drawable.mc3_starry_night
        // Full darkness is the astronomical night with the moon under the horizon, and the
        // moon is what the Milky Way's core cannot stand: three stars and no moon (9 nov
        // 2026), where the starry night's crescent said the opposite.
        "darkness.window", "milky_way.core" -> R.drawable.mc3_three_stars
        // The zodiacal light is a faint cone of light standing out of the horizon in full
        // darkness (9 nov 2026): it was `horizon`, a sun with its rays and the equinoxes'
        // drawing, a daytime picture of a thing seen only at night.
        "zodiacal.am", "zodiacal.pm" -> R.drawable.mc3_zodiacal_light
        "moon.rise" -> R.drawable.mc3_moonrise
        "moon.set" -> R.drawable.mc3_moonset
        "moon.new" -> moonPhaseLineRes(MoonPhase.NEW_MOON)
        "moon.first_quarter" -> moonPhaseLineRes(MoonPhase.FIRST_QUARTER)
        "moon.last_quarter" -> moonPhaseLineRes(MoonPhase.LAST_QUARTER)
        "moon.today", "moon.phase", "moon.full",
        "moon.closest_full" -> moonPhaseLineRes(MoonPhase.FULL_MOON)
        // The full moon with the Earth's shadow in red (9 nov 2026): it was the full moon
        // itself, so the list showed «Luna piena» and «Eclissi di Luna» as one picture.
        "eclipse.lunar" -> R.drawable.mc3_lunar_eclipse
        "eclipse.solar" -> R.drawable.mc3_solar_eclipse
        // A moonrise is what the full moon at dusk IS: the moonrise with the full disc in
        // the crescent's place (9 nov 2026), where the crescent drew a full moon as a sickle.
        "moon.full_at_dusk" -> R.drawable.mc3_full_moonrise
        "earthshine.pm" -> moonPhaseLineRes(MoonPhase.WAXING_CRESCENT)
        "earthshine.am" -> moonPhaseLineRes(MoonPhase.WANING_CRESCENT)
        // A planet to the naked eye IS a bright point of light, so the family's own star
        // is the honest drawing for it — Meteocons has no planets and inventing one would
        // be a disk nobody sees («the evening star» is what people call Venus).
        "venus.evening", "venus.morning", "jupiter.night", "mars.night", "saturn.night" -> R.drawable.mc3_star
        // The pairs are two things in one place, and since 14 ott 2026 their drawing says
        // so (review point 7, tools/compose_sky_marks.py): the moon beside a star, or two
        // stars. They were the star alone, the fifth thing it meant.
        "conjunction.moon_venus", "conjunction.moon_jupiter" -> R.drawable.mc3_moon_star
        "conjunction.venus_jupiter" -> R.drawable.mc3_two_stars
        "equinox.spring", "solstice.summer",
        "equinox.autumn", "solstice.winter" -> R.drawable.mc3_horizon
        // The meteor showers: a star falling with three trails behind it (9 nov 2026,
        // tools/compose_sky_marks.py). It was the falling stars without the moon Meteocons
        // draws them across (14 ott 2026), whose stars stood halfway along one streak across
        // the box: in a row it read as a strike-through, at 20 px as a dash.
        else -> R.drawable.mc3_meteor
    }

    /** [skyJobLineRes] dressed for a ground: what the Glance widgets ask for. */
    @DrawableRes
    fun skyJobRes(
        jobId: String,
        style: WeatherIcons = WeatherIcons.LINE,
        darkGround: Boolean = false
    ): Int = styledRes(skyJobLineRes(jobId), style, darkGround)

    /** The same, for the app's own screens. */
    @Composable
    fun skyJob(jobId: String): ImageVector = styled(skyJobLineRes(jobId))

    /**
     * The verdict's mark as a drawing (9 set 2026): the series' `✓ ~ ✗ ?`, one path each,
     * at one line weight, tinted with the verdict's ink wherever it is shown. They were
     * characters until a device pass read the X as handwriting — U+2713 and U+2717 are not
     * in Roboto, and the phone draws them from a symbol fallback font in a hand of its own
     * (calligraphic on One UI, another on a Pixel). A drawing is the same shape on every
     * phone, and the shape is the point: a verdict is a glyph and a word before it is a
     * color (DESIGN §2.3, §8.7). One drawing per verdict, never two on one shape.
     */
    @DrawableRes
    fun verdictMarkRes(kind: VerdictKind): Int = when (kind) {
        VerdictKind.PASS -> R.drawable.ic_verdict_pass
        VerdictKind.UNSTABLE -> R.drawable.ic_verdict_unstable
        VerdictKind.FAIL -> R.drawable.ic_verdict_fail
        VerdictKind.UNKNOWN -> R.drawable.ic_verdict_unknown
    }

    /** The same, for the domain's own kind — the widgets hold verdicts, not chip kinds. */
    @DrawableRes
    fun verdictMarkRes(kind: SkyVerdictKind): Int = verdictMarkRes(
        when (kind) {
            SkyVerdictKind.PASS -> VerdictKind.PASS
            SkyVerdictKind.UNSTABLE -> VerdictKind.UNSTABLE
            SkyVerdictKind.FAIL -> VerdictKind.FAIL
            SkyVerdictKind.UNKNOWN -> VerdictKind.UNKNOWN
        }
    )

    /**
     * The official warning's mark (Fase 11, DESIGN §8.13): one drawing, at the verdict
     * marks' weight, for every surface that carries a level — the banner, the sheet, the
     * card in Avvisi and the widgets' chip. It is tinted with the
     * level's ink and never recoloured, and it is a drawing for the reason the verdict
     * marks are: ⚠ is not in the app's face.
     *
     * Meteocons v3 HAS `code-yellow`/`code-orange`/`code-red`, and they are deliberately
     * not used here: they are full-colour illustrations, and this slot wants a mark at
     * the verdict weight that takes the level's ink. The family's `*-alert` drawings are
     * imported for the **kind** of hazard instead, which is a different question.
     */
    @DrawableRes
    fun warningMarkRes(): Int = R.drawable.ic_warning

    /**
     * The marks for a day's high and low (committente, 19 set 2026), at the verdict marks'
     * weight and drawn for the same reason: ↑ and ↓ are not reliably in the app's face, and
     * a fallback font draws them in its own hand at its own weight. Tinted at use with the
     * ink of the figure each one stands before.
     */
    @DrawableRes
    fun rangeMarkRes(high: Boolean): Int =
        if (high) R.drawable.ic_range_high else R.drawable.ic_range_low

    /** The same mark as a vector, for the app's own screens. */
    val warning: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.ic_warning)

    /** The styled vector for a line id: the one seam every accessor below shares. */
    @Composable
    private fun styled(@DrawableRes lineRes: Int): ImageVector =
        ImageVector.vectorResource(styledRes(lineRes, LocalWeatherIcons.current, darkGround()))

    /** The ground the icon is about to sit on: the APPLIED theme's surface, read off
     * the scheme itself — a reader can force the theme against the system, and the
     * icon must follow the choice the way the status bar does. */
    @Composable
    private fun darkGround(): Boolean =
        MaterialTheme.colorScheme.surface.luminance() < 0.5f

    // The details grid. Each accessor names the METRIC, not the drawing, so a better
    // drawing later is a one-line change here and nothing else.
    val wind: ImageVector @Composable get() = styled(R.drawable.mc3_wind)
    val humidity: ImageVector @Composable get() = styled(R.drawable.mc3_humidity)
    val visibility: ImageVector @Composable get() = styled(R.drawable.mc3_mist)
    val uv: ImageVector @Composable get() = styled(R.drawable.mc3_uv_index)

    /**
     * The graded marks (Fase 13). Meteocons v3 draws these metrics at their own levels,
     * and the rule for using one is the same rule a second verdict has to pass
     * (DESIGN §1.2): **a glyph may only say a level the tile already computes and says in
     * words.** Where the family's grades and the app's bands do not line up, the generic
     * mark stays — that is why the wind tile below is not graded, and why the barometer's
     * `very-high` and `extreme` are imported but not shipped: `pressureMeaning` has three
     * bands, not five. The pollen's `very-high` ships since 24 set 2026, when the levels
     * became MeteoSwiss' per-species classes and gained the fourth above nothing.
     */
    @Composable
    fun uv(index: Int): ImageVector = styled(
        when {
            index <= 0 -> R.drawable.mc3_uv_index
            index >= 12 -> R.drawable.mc3_uv_index_11_plus
            else -> UV_GRADES[index - 1]
        }
    )

    /**
     * The UV mark carries the number, so it may be graded per unit rather than per band:
     * the tile prints "7" and the drawing says 7. A band-graded glyph beside a printed
     * integer would be the picture and the number disagreeing about how precise the
     * forecast is.
     */
    private val UV_GRADES = intArrayOf(
        R.drawable.mc3_uv_index_1, R.drawable.mc3_uv_index_2, R.drawable.mc3_uv_index_3,
        R.drawable.mc3_uv_index_4, R.drawable.mc3_uv_index_5, R.drawable.mc3_uv_index_6,
        R.drawable.mc3_uv_index_7, R.drawable.mc3_uv_index_8, R.drawable.mc3_uv_index_9,
        R.drawable.mc3_uv_index_10, R.drawable.mc3_uv_index_11
    )

    /**
     * The pressure mark is **not** graded, and the reason is the rule's missing half
     * (11 set 2026, from a device report: «non ha indicazione»).
     *
     * Meteocons draws five barometers and the app has three bands, so the arithmetic
     * lined up — but the thing that grades them is a needle **2 units wide in a 128-unit
     * box**, which at the tile's 34dp is half a device-independent pixel. The grade was
     * arithmetically right and optically absent: a dial that looks like it should be
     * pointing at something and is not. §1.2's rule needed the other half, now written
     * down: a glyph may only say a level the tile already says in words **and that a
     * reader can actually see**. The band is in «Nella norma», where it reads.
     */
    val pressure: ImageVector @Composable get() = styled(R.drawable.mc3_barometer)

    /** The thermometer, not the raindrop (4 set 2026). Meteocons draws `humidity` as
     * `raindrop` with a % laid over it, so the two tiles that sit one under the other
     * in the details grid were the same drawing twice — told apart only by a white
     * glyph the reader has to look for, and not at all once anything tints them flat.
     * A dew point is a temperature, so it gets the instrument that reads one; the
     * drop stays the humidity mark alone. This is what §13.1's «the accessor names
     * the metric, not the drawing» is for. */
    val dewPoint: ImageVector @Composable get() = styled(R.drawable.mc3_thermometer)

    val precipitation: ImageVector @Composable get() = styled(R.drawable.mc3_raindrops)

    /** The day's snow (24 set 2026). The same drawing as [frost], named for the other
     * question: how much falls, not whether it freezes (§13.1). */
    val snow: ImageVector @Composable get() = styled(R.drawable.mc3_snowflake)

    /** The snow line (14.8): the snowing cloud, so the line and the day's centimetres,
     * which stand one over the other in the open day, do not share a glyph. */
    val snowLine: ImageVector @Composable get() = styled(R.drawable.mc3_snow)

    /** The day's possible storm (Fase 17.5): the storm cloud without its rain, the drawing of
     * an hour the provider calls a possible storm (1095). Such an hour is never on a day that
     * carries this fact (the code speaks there, and the fact is not drawn), so the open day
     * never shows the one glyph for two things; and the rain, if any, is the rain line's. */
    val possibleStorm: ImageVector @Composable get() = styled(R.drawable.mc3_thunderstorms)

    /** Snow to come (15.9, 29 Oct 2026): the «Neve domani» idea and any rule on snow. The
     * snowing cloud, not [frost]'s snowflake, because the two ideas stand side by side in the
     * sheet and ask two questions — whether it freezes, how much falls. */
    val snowfall: ImageVector @Composable get() = styled(R.drawable.mc3_snow)

    /** Freezing, not snow: the ice alerts ask whether the minimum reaches zero, and the
     * question there is ice, not precipitation. The accessor names the metric (§13.1),
     * which is why it is not called `snowflake`. */
    val frost: ImageVector @Composable get() = styled(R.drawable.mc3_snowflake)

    /** Cold that is not yet ice (26 set 2026): the «Corsa al freddo» idea, between 0 and
     * 5°. The snowflake is [frost]'s, and this band is exactly the one above it. */
    val colder: ImageVector @Composable get() = styled(R.drawable.mc3_thermometer_colder)
    /**
     * `smoke`, not `smoke-particles` (11 set 2026, committente). Meteocons draws the
     * particles alone as three specks that fill a third of their box — the smallest mark
     * in the grid, and mute beside the sun and the grass. `smoke` is the same particles
     * with the air they hang in, twice the ink, and it is what an air-quality reading is
     * about. The one cost is declared: when visibility drops into its hazy band the tile
     * beside this one draws a cloud with lines while this one draws a cloud with dots,
     * and at 34dp those are close. Below 10km, and the words differ.
     */
    val airQuality: ImageVector @Composable get() = styled(R.drawable.mc3_smoke)

    /**
     * A real pollen drawing at last (Fase 13). It was `dust` from Fase 2 to here, with
     * a note saying so: Meteocons v2 had no pollen icon and airborne grains are the
     * dust icon's literal subject, which made it an honest stand-in rather than a lie.
     * v3 has the family, in three plants and four levels, and `WeatherText.pollenWorst`
     * already computes exactly that — so the tile can name the plant instead of the
     * dust in the air.
     */
    val pollen: ImageVector @Composable get() = styled(R.drawable.mc3_pollen)

    /**
     * The plant, at its level. The tile already computes both — `pollenWorst` for the
     * level and `pollenFamiliesAtWorst` for who is at it — and already prints them, so
     * the drawing is allowed to say the same thing.
     *
     * Ties go to the catalogue's order, the same order the note lists them in, so the
     * glyph names the first plant the sentence names. `NONE` keeps the generic mark:
     * there is no "no pollen" drawing, and inventing one would be a level the tile does
     * not have.
     */
    @Composable
    fun pollen(report: PollenReport): ImageVector {
        val worst = WeatherText.pollenWorst(report)
        val family = when (worst) {
            PollenLevel.NONE -> null
            report.grass -> Plant.GRASS
            report.tree -> Plant.TREE
            else -> Plant.WEED
        }
        return styled(
            when {
                family == null -> R.drawable.mc3_pollen
                worst == PollenLevel.LOW -> family.low
                worst == PollenLevel.MODERATE -> family.moderate
                worst == PollenLevel.HIGH -> family.high
                else -> family.veryHigh
            }
        )
    }

    private enum class Plant(
        @DrawableRes val low: Int,
        @DrawableRes val moderate: Int,
        @DrawableRes val high: Int,
        @DrawableRes val veryHigh: Int
    ) {
        GRASS(
            R.drawable.mc3_pollen_grass_low, R.drawable.mc3_pollen_grass_moderate,
            R.drawable.mc3_pollen_grass_high, R.drawable.mc3_pollen_grass_very_high
        ),
        TREE(
            R.drawable.mc3_pollen_tree_low, R.drawable.mc3_pollen_tree_moderate,
            R.drawable.mc3_pollen_tree_high, R.drawable.mc3_pollen_tree_very_high
        ),
        WEED(
            R.drawable.mc3_pollen_weed_low, R.drawable.mc3_pollen_weed_moderate,
            R.drawable.mc3_pollen_weed_high, R.drawable.mc3_pollen_weed_very_high
        )
    }

    // The day's timeline and the Sky screen.
    /** The rain-over glyph: a cloud with nothing falling out of it. */
    val cloud: ImageVector @Composable get() = styled(R.drawable.mc3_cloudy)
    val sunrise: ImageVector @Composable get() = styled(R.drawable.mc3_sunrise)
    val sunset: ImageVector @Composable get() = styled(R.drawable.mc3_sunset)
    val moonrise: ImageVector @Composable get() = styled(R.drawable.mc3_moonrise)
    val moonset: ImageVector @Composable get() = styled(R.drawable.mc3_moonset)
    val horizon: ImageVector @Composable get() = styled(R.drawable.mc3_horizon)

    /**
     * The golden hour, and it is **not** the horizon glyph any more (11 set 2026, from a
     * screenshot): `sunrise`, `horizon` and `sunset` are the same drawing apart from a
     * bump in the middle of the line, **6 units in a 128 box** — 1.6dp at the agenda's
     * 34dp — so «Ora d'oro» at 19:02 and «Tramonto» at 19:41 were two rows carrying one
     * picture. Meteocons has no golden-hour drawing, but the plain sun says the thing
     * that actually separates them: in the golden hour the sun is still **above** the
     * horizon, at sunrise and sunset it is crossing it. Whoever crosses keeps the line.
     */
    val goldenHour: ImageVector @Composable get() = styled(R.drawable.mc3_clear_day)
    val star: ImageVector @Composable get() = styled(R.drawable.mc3_star)
    val starryNight: ImageVector @Composable get() = styled(R.drawable.mc3_starry_night)
    val fallingStars: ImageVector @Composable get() = styled(R.drawable.mc3_falling_stars)

    /** The moon over the sun: the one eclipse drawing the family has (Fase 19). */
    val solarEclipse: ImageVector @Composable get() = styled(R.drawable.mc3_solar_eclipse)

    /**
     * An actual rainbow (Fase 13). Until v3 this was `partly-cloudy-day-rain` under a
     * note admitting it was not a substitute — it is literally the weather a rainbow is
     * made of, which is what the row it marks says, but it is not the thing.
     */
    val rainbow: ImageVector @Composable get() = styled(R.drawable.mc3_rainbow)

    // The navigation bar. Silhouettes the bar tints to one color, at the weight of the
    // Material bell beside them, and since 11 Dec 2026 drawn by `tools/draw_icons.py` in the
    // family's shapes: its head says why they are not the family's pastel drawings.
    val tabToday: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_today)
    val tabSky: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_sky)
}
