package com.callbackdev.chiaro.ui.icons

import androidx.annotation.DrawableRes
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import com.callbackdev.chiaro.R
import com.callbackdev.chiaro.domain.WmoCode
import com.callbackdev.chiaro.domain.model.MoonPhase
import com.callbackdev.chiaro.domain.model.PollenLevel
import com.callbackdev.chiaro.domain.model.PollenReport
import com.callbackdev.chiaro.domain.sky.SkyVerdictKind
import com.callbackdev.chiaro.ui.components.VerdictKind
import com.callbackdev.chiaro.ui.today.WeatherText

/**
 * The weather icon set, behind one lookup (DESIGN.md §4.5, §13.1).
 *
 * **Every drawing is Chiaro's own** (11 Dec 2026): the conditions, the marks of the metrics,
 * the Sky's events and the moon's phases, drawn by `tools/draw_icons.py` in one variant, still,
 * once for a light ground (`ch_*`) and once for a dark one (`chn_*`). The files and
 * [ChiaroFamily] are the tool's; the policy is here, by hand, because it is the part a person
 * has to argue about: which weather code gets which drawing, which metric gets which mark.
 *
 * **A drawing is named by its light-ground file**, and [onGround] gives the one for the ground
 * it will sit on. The colours of each are measured against that ground alone, so the dress of
 * the app does not come into it.
 *
 * The `*Res` functions stay plain functions on purpose: they are unit-testable without
 * Compose, and the Glance widgets need resource ids, not ImageVectors.
 */
object ChiaroIcons {

    /**
     * A drawing for the ground it will sit on: itself on a light one, its twin on a dark one.
     * [darkGround] is the applied theme in the app and the card's own ground in a widget
     * (WidgetPalette).
     *
     * `getValue` and not `get`: a drawing that reached a screen without being in the family
     * is a loud failure in a test, never a silent blank.
     */
    @DrawableRes
    fun onGround(@DrawableRes drawing: Int, darkGround: Boolean = false): Int =
        if (darkGround) ChiaroFamily.darkOf.getValue(drawing) else drawing

    /**
     * The drawing for a WMO code, as drawn for a light ground: what [onGround] is asked with.
     *
     * **Codes 0, 1, 2 and 3 are four drawings that climb in steps.** Measured on 1 680 hours,
     * code 1 carries a median 25% of cloud against code 2's 64%, two buckets that do not
     * overlap between their tenth and ninetieth percentiles: drawn as one, one hour in six
     * was half again cloudier than forecast under a word that said otherwise, and drawn as
     * the plain sun, 0 and 1 were the same sky for 17,2% of hours. So the cloud grows 0, 52%,
     * 82% and 100% of itself, the sun stays whole and in its place until the cloud covers it,
     * and between two neighbours exactly one thing changes: the thing that changes in the sky.
     *
     * **Showers are code 2 with what falls**: the same sun and cloud with the drops or the
     * flakes under it, because a shower is the sky that lets the sun back between two of
     * them. The possible shower (1080) is the same sky with one drop fewer and the two left
     * lighter: from 80 to 1080 one thing changes, how sure the drops are.
     *
     * **The veiled sky is the sun or the moon crossed by two strokes** (17 nov 2026): a
     * covered sky that keeps its sun. No cloud is drawn, since what covers it is a sheet, and
     * it is the only sky drawn with strokes, so in the hour strip it is told from the one
     * cloud and from the larger one by its shape.
     *
     * Rain, drizzle and snow take their cloud with them, one cloud, the overcast sky's,
     * rather than falling out of nothing: from the same hours, when it rains the sky IS
     * closed (code 51 never below 88% of cover, code 61 never below 87%). A rainy hour after
     * a grey one changes one thing.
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
    fun conditionDrawing(wmoCode: Int, night: Boolean = false, open: Boolean = false): Int = when (WmoCode.of(wmoCode)) {
        WmoCode.CLEAR -> if (night) R.drawable.ch_clear_night else R.drawable.ch_clear_day
        WmoCode.MAINLY_CLEAR -> if (night) R.drawable.ch_mostly_clear_night else R.drawable.ch_mostly_clear_day
        WmoCode.PARTLY_CLOUDY -> if (night) R.drawable.ch_partly_cloudy_night else R.drawable.ch_partly_cloudy_day
        WmoCode.VEILED -> if (night) R.drawable.ch_veiled_night else R.drawable.ch_veiled_day
        // One cloud says overcast and nothing else, and everything that falls from a closed
        // sky falls from that same one cloud (the icon review of 13 ott 2026).
        WmoCode.OVERCAST -> R.drawable.ch_overcast
        WmoCode.FOG, WmoCode.RIME_FOG -> if (night) R.drawable.ch_fog_night else R.drawable.ch_fog_day
        // A day of the week that is mostly open (26 dic 2026) draws its rain, and its snow, as the showers do,
        // with the sun behind the cloud; the word stays the rain's.
        WmoCode.DRIZZLE_LIGHT, WmoCode.DRIZZLE_MODERATE, WmoCode.DRIZZLE_DENSE ->
            if (open) R.drawable.ch_showers_day else R.drawable.ch_drizzle
        // Likely rain is a possibility, never drawn as a downpour, and not as a drizzle that
        // falls either: in the hour strip, where there are no words, a 60% chance and a rain
        // were one drawing (Fase 14.13). One drop fewer, and the two left lighter.
        WmoCode.RAIN_LIKELY, WmoCode.RAIN_POSSIBLE -> R.drawable.ch_rain_possible
        // Freezing rain is rain: what falls is liquid, and it freezes on the ground. So it is
        // that same rain or drizzle over a slab of ice (26 dic 2026; until then a crystal beside
        // the drops, which readers took for rain and snow). The word and the «Maltempo» banner, which fires for ice at any chance,
        // say the rest.
        WmoCode.FREEZING_DRIZZLE_LIGHT, WmoCode.FREEZING_DRIZZLE_DENSE -> R.drawable.ch_freezing_drizzle
        WmoCode.FREEZING_RAIN_LIGHT, WmoCode.FREEZING_RAIN_HEAVY -> R.drawable.ch_freezing_rain
        WmoCode.RAIN_AND_SNOW_LIGHT, WmoCode.RAIN_AND_SNOW -> R.drawable.ch_sleet
        WmoCode.RAIN_SLIGHT, WmoCode.RAIN_MODERATE, WmoCode.RAIN_HEAVY ->
            if (open) R.drawable.ch_showers_day else R.drawable.ch_rain
        WmoCode.SNOW_SLIGHT, WmoCode.SNOW_MODERATE, WmoCode.SNOW_HEAVY, WmoCode.SNOW_GRAINS ->
            if (open) R.drawable.ch_snow_showers_day else R.drawable.ch_snow
        // Likely snow: its word says «probabile», and so does its drawing (Fase 14.13).
        WmoCode.SNOW_LIKELY, WmoCode.SNOW_POSSIBLE -> R.drawable.ch_snow_possible
        WmoCode.SHOWERS_SLIGHT, WmoCode.SHOWERS_MODERATE ->
            if (night) R.drawable.ch_showers_night else R.drawable.ch_showers_day
        // A possible shower (6 dic 2026) is a shower of its day and a possibility of its hour,
        // and is drawn as both: the showers' sky with the possible rain's drops. With likely
        // rain's closed cloud it changed sky beside a real shower instead of rain.
        WmoCode.SHOWERS_POSSIBLE ->
            if (night) R.drawable.ch_showers_possible_night else R.drawable.ch_showers_possible_day
        // A violent shower closes the sky: the rain's drawing, its one cloud (13 ott 2026).
        // The word says how hard, as it does for heavy rain.
        WmoCode.SHOWERS_HEAVY -> if (open) R.drawable.ch_showers_day else R.drawable.ch_rain
        WmoCode.SNOW_SHOWERS_SLIGHT, WmoCode.SNOW_SHOWERS_HEAVY ->
            if (night) R.drawable.ch_snow_showers_night else R.drawable.ch_snow_showers_day
        // A storm with its rain, and a storm over a dry hour without (25 set 2026). One cloud
        // and no sun: a storm is a closed sky. Not on a day of the week that is mostly open (26 dic
        // 2026): there the storm is an hour of it, and the sun stands behind its cloud, as the showers'.
        WmoCode.THUNDERSTORM, WmoCode.THUNDERSTORM_STRONG, WmoCode.THUNDERSTORM_SEVERE ->
            if (open) R.drawable.ch_thunderstorm_day else R.drawable.ch_thunderstorm
        WmoCode.THUNDERSTORM_POSSIBLE ->
            if (open) R.drawable.ch_thunderstorm_dry_day else R.drawable.ch_thunderstorm_dry
        null -> R.drawable.ch_not_available
    }

    /**
     * The icon for a WMO code. [night] picks the nocturnal variant where one exists — a
     * clear night is not a sunny day, and that is the only place in the mapping where
     * the distinction changes anything. [open] is a day's, never an hour's: the rain, the snow or the storm of a day mostly
     * open ([com.callbackdev.chiaro.domain.RestOfDay.open]).
     */
    @DrawableRes
    fun conditionRes(wmoCode: Int, night: Boolean = false, darkGround: Boolean = false, open: Boolean = false): Int =
        onGround(conditionDrawing(wmoCode, night, open), darkGround)

    @Composable
    fun condition(wmoCode: Int, night: Boolean = false): ImageVector = drawn(conditionDrawing(wmoCode, night))

    /** One drawing per [MoonPhase] name, the same classifier the report carries. */
    @DrawableRes
    fun moonPhaseRes(phase: MoonPhase, darkGround: Boolean = false): Int =
        onGround(moonPhaseDrawing(phase), darkGround)

    /** The drawing for a phase before its ground, so [skyJobDrawing] can name a moon by its
     * phase. */
    @DrawableRes
    private fun moonPhaseDrawing(phase: MoonPhase): Int = when (phase) {
        MoonPhase.NEW_MOON -> R.drawable.ch_moon_new
        MoonPhase.WAXING_CRESCENT -> R.drawable.ch_moon_waxing_crescent
        MoonPhase.FIRST_QUARTER -> R.drawable.ch_moon_first_quarter
        MoonPhase.WAXING_GIBBOUS -> R.drawable.ch_moon_waxing_gibbous
        MoonPhase.FULL_MOON -> R.drawable.ch_moon_full
        MoonPhase.WANING_GIBBOUS -> R.drawable.ch_moon_waning_gibbous
        MoonPhase.LAST_QUARTER -> R.drawable.ch_moon_last_quarter
        MoonPhase.WANING_CRESCENT -> R.drawable.ch_moon_waning_crescent
    }

    @Composable
    fun moonPhase(phase: MoonPhase): ImageVector = drawn(moonPhaseDrawing(phase))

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
    fun skyJobDrawing(jobId: String): Int = when (jobId) {
        "sun.rise", "twilight.civil.am", "sun.latest_rise" -> R.drawable.ch_sunrise
        "sun.set", "twilight.civil.pm", "sun.earliest_set" -> R.drawable.ch_sunset
        // The plain sun: the star itself, where the moment is about where it stands
        // rather than about a horizon it is crossing.
        "solar.noon", "earth.perihelion", "earth.aphelion" -> conditionDrawing(0)
        // The golden hour keeps the sun and loses the horizon line: see [goldenHour].
        "golden_hour.am", "golden_hour.pm" -> R.drawable.ch_clear_day
        // The blue hour (committente, 25 ott 2026): the sun just under the horizon, dashed as
        // the new moon is, with the first stars over it, which is what defines it: the sun
        // from -4° to -6° under the line. The white nights take it too (9 nov 2026): nights
        // that never get dark, the sun just under the horizon all night, where the starry
        // night with its moon said the opposite. The nautical twilight keeps the star, the
        // sky of the first stars.
        "blue_hour.am", "blue_hour.pm",
        "night.white.start", "night.white.end" -> R.drawable.ch_blue_hour
        "twilight.nautical.am", "twilight.nautical.pm" -> R.drawable.ch_star
        "twilight.astronomical.am", "twilight.astronomical.pm" -> R.drawable.ch_starry_night
        // Full darkness is the astronomical night with the moon under the horizon, and the
        // moon is what the Milky Way's core cannot stand: three stars and no moon (9 nov
        // 2026), where the starry night's crescent said the opposite.
        "darkness.window", "milky_way.core" -> R.drawable.ch_three_stars
        // The zodiacal light is a faint cone of light standing out of the horizon in full
        // darkness (9 nov 2026): a glow, where the equinoxes' sun on the horizon was a
        // daytime picture of a thing seen only at night.
        "zodiacal.am", "zodiacal.pm" -> R.drawable.ch_zodiacal_light
        "moon.rise" -> R.drawable.ch_moonrise
        "moon.set" -> R.drawable.ch_moonset
        "moon.new" -> moonPhaseDrawing(MoonPhase.NEW_MOON)
        "moon.first_quarter" -> moonPhaseDrawing(MoonPhase.FIRST_QUARTER)
        "moon.last_quarter" -> moonPhaseDrawing(MoonPhase.LAST_QUARTER)
        "moon.today", "moon.phase", "moon.full",
        "moon.closest_full" -> moonPhaseDrawing(MoonPhase.FULL_MOON)
        // The full moon with the Earth's shadow in red (9 nov 2026): as the full moon itself
        // the list showed «Luna piena» and «Eclissi di Luna» as one picture.
        "eclipse.lunar" -> R.drawable.ch_lunar_eclipse
        "eclipse.solar" -> R.drawable.ch_solar_eclipse
        // A moonrise is what the full moon at dusk IS: the moonrise with the full disc
        // (9 nov 2026), where a crescent drew a full moon as a sickle.
        "moon.full_at_dusk" -> R.drawable.ch_full_moonrise
        "earthshine.pm" -> moonPhaseDrawing(MoonPhase.WAXING_CRESCENT)
        "earthshine.am" -> moonPhaseDrawing(MoonPhase.WANING_CRESCENT)
        // A planet to the naked eye IS a bright point of light, so the star is the honest
        // drawing for it: a planet's own would be a disk nobody sees («the evening star» is
        // what people call Venus).
        "venus.evening", "venus.morning", "jupiter.night", "mars.night", "saturn.night" -> R.drawable.ch_star
        // The pairs are two things in one place, and their drawing says so (14 ott 2026): the
        // moon beside a star, or two stars.
        "conjunction.moon_venus", "conjunction.moon_jupiter" -> R.drawable.ch_moon_star
        "conjunction.venus_jupiter" -> R.drawable.ch_two_stars
        "equinox.spring", "solstice.summer",
        "equinox.autumn", "solstice.winter" -> R.drawable.ch_horizon
        // The meteor showers: a star falling with three trails behind it (9 nov 2026). One
        // streak across the box read as a strike-through in a row, and at 20 px as a dash.
        else -> R.drawable.ch_meteor
    }

    /** [skyJobDrawing] for a ground: what the Glance widgets ask for. */
    @DrawableRes
    fun skyJobRes(jobId: String, darkGround: Boolean = false): Int =
        onGround(skyJobDrawing(jobId), darkGround)

    /** The same, for the app's own screens. */
    @Composable
    fun skyJob(jobId: String): ImageVector = drawn(skyJobDrawing(jobId))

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
     * A full-colour illustration is deliberately not used here: this slot wants a mark at
     * the verdict weight that takes the level's ink.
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

    /** The vector of a drawing on the applied theme's ground: the one seam every accessor
     * below shares. */
    @Composable
    private fun drawn(@DrawableRes drawing: Int): ImageVector =
        ImageVector.vectorResource(onGround(drawing, darkGround()))

    /** The ground the icon is about to sit on: the APPLIED theme's surface, read off
     * the scheme itself. A reader can force the theme against the system, and the
     * icon must follow the choice the way the status bar does. */
    @Composable
    private fun darkGround(): Boolean =
        MaterialTheme.colorScheme.surface.luminance() < 0.5f

    // The details grid. Each accessor names the METRIC, not the drawing, so a better
    // drawing later is a one-line change here and nothing else.
    val wind: ImageVector @Composable get() = drawn(R.drawable.ch_wind)
    val humidity: ImageVector @Composable get() = drawn(R.drawable.ch_humidity)
    val visibility: ImageVector @Composable get() = drawn(R.drawable.ch_visibility)
    val uv: ImageVector @Composable get() = drawn(R.drawable.ch_uv)

    /**
     * The graded marks. The rule for one is the same rule a second verdict has to pass
     * (DESIGN §1.2): **a glyph may only say a level the tile already computes and says in
     * words, and that a reader can actually see.** The UV and the pollens pass it; the wind
     * and the pressure do not, and keep one mark each.
     */
    @Composable
    fun uv(index: Int): ImageVector = drawn(
        when {
            index <= 0 -> R.drawable.ch_uv
            index >= 12 -> R.drawable.ch_uv_11_plus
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
        R.drawable.ch_uv_1, R.drawable.ch_uv_2, R.drawable.ch_uv_3,
        R.drawable.ch_uv_4, R.drawable.ch_uv_5, R.drawable.ch_uv_6,
        R.drawable.ch_uv_7, R.drawable.ch_uv_8, R.drawable.ch_uv_9,
        R.drawable.ch_uv_10, R.drawable.ch_uv_11
    )

    /**
     * The pressure mark is **not** graded, and the reason is the rule's second half
     * (11 set 2026, from a device report: «non ha indicazione»). A dial is graded by where
     * its needle points, and at the tile's 34dp a needle's angle is not a thing a reader
     * tells from another: the grade was arithmetically right and optically absent. The band
     * is in «Nella norma», where it reads.
     */
    val pressure: ImageVector @Composable get() = drawn(R.drawable.ch_pressure)

    /** The radar's dial (28 dic 2026): the last row of Today's details. */
    val radar: ImageVector @Composable get() = drawn(R.drawable.ch_radar)

    /** The thermometer, not the drop (4 set 2026): the dew point and the humidity sit one
     * under the other in the details grid, and as two drops they were one drawing twice.
     * A dew point is a temperature, so it gets the instrument that reads one; the drop stays
     * the humidity mark alone. This is what §13.1's «the accessor names the metric, not the
     * drawing» is for. */
    val dewPoint: ImageVector @Composable get() = drawn(R.drawable.ch_thermometer)

    val precipitation: ImageVector @Composable get() = drawn(R.drawable.ch_precipitation)

    /** The day's snow (24 set 2026). The same drawing as [frost], named for the other
     * question: how much falls, not whether it freezes (§13.1). */
    val snow: ImageVector @Composable get() = drawn(R.drawable.ch_frost)

    /** The snow line (14.8): the snowing cloud, so the line and the day's centimetres,
     * which stand one over the other in the open day, do not share a glyph. */
    val snowLine: ImageVector @Composable get() = drawn(R.drawable.ch_snow)

    /** The day's possible storm (Fase 17.5): the storm cloud without its rain, the drawing of
     * an hour the provider calls a possible storm (1095). Such an hour is never on a day that
     * carries this fact (the code speaks there, and the fact is not drawn), so the open day
     * never shows the one glyph for two things; and the rain, if any, is the rain line's. */
    val possibleStorm: ImageVector @Composable get() = drawn(R.drawable.ch_thunderstorm_dry)

    /** Snow to come (15.9, 29 Oct 2026): the «Neve domani» idea and any rule on snow. The
     * snowing cloud, not [frost]'s snowflake, because the two ideas stand side by side in the
     * sheet and ask two questions — whether it freezes, how much falls. */
    val snowfall: ImageVector @Composable get() = drawn(R.drawable.ch_snow)

    /** Freezing, not snow: the ice alerts ask whether the minimum reaches zero, and the
     * question there is ice, not precipitation. The accessor names the metric (§13.1),
     * which is why it is not called `snowflake`. */
    val frost: ImageVector @Composable get() = drawn(R.drawable.ch_frost)

    /** Cold that is not yet ice (26 set 2026): the «Corsa al freddo» idea, between 0 and
     * 5°. The snowflake is [frost]'s, and this band is exactly the one above it. */
    val colder: ImageVector @Composable get() = drawn(R.drawable.ch_colder)
    /** The air with what hangs in it: three puffs rising, the largest mark that says it.
     * Three specks alone were the smallest mark in the grid, and mute beside the sun and the
     * grass (11 set 2026, committente). */
    val airQuality: ImageVector @Composable get() = drawn(R.drawable.ch_air)

    /** The flower: the pollens before a plant is named, and with no pollen at all. */
    val pollen: ImageVector @Composable get() = drawn(R.drawable.ch_pollen)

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
        return drawn(
            when {
                family == null -> R.drawable.ch_pollen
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
            R.drawable.ch_pollen_grass_low, R.drawable.ch_pollen_grass_moderate,
            R.drawable.ch_pollen_grass_high, R.drawable.ch_pollen_grass_very_high
        ),
        TREE(
            R.drawable.ch_pollen_tree_low, R.drawable.ch_pollen_tree_moderate,
            R.drawable.ch_pollen_tree_high, R.drawable.ch_pollen_tree_very_high
        ),
        WEED(
            R.drawable.ch_pollen_weed_low, R.drawable.ch_pollen_weed_moderate,
            R.drawable.ch_pollen_weed_high, R.drawable.ch_pollen_weed_very_high
        )
    }

    // The day's timeline and the Sky screen.
    /** The rain-over glyph: a cloud with nothing falling out of it. */
    val cloud: ImageVector @Composable get() = drawn(R.drawable.ch_overcast)
    val sunrise: ImageVector @Composable get() = drawn(R.drawable.ch_sunrise)
    val sunset: ImageVector @Composable get() = drawn(R.drawable.ch_sunset)
    val moonrise: ImageVector @Composable get() = drawn(R.drawable.ch_moonrise)
    val moonset: ImageVector @Composable get() = drawn(R.drawable.ch_moonset)
    val horizon: ImageVector @Composable get() = drawn(R.drawable.ch_horizon)

    /**
     * The golden hour is **not** a horizon glyph (11 set 2026, from a screenshot): a sun on
     * the line beside the sunset's made «Ora d'oro» at 19:02 and «Tramonto» at 19:41 two rows
     * carrying one picture. The plain sun says the thing that actually separates them: in
     * the golden hour the sun is still **above** the horizon, at sunrise and sunset it is
     * crossing it. Whoever crosses keeps the line.
     */
    val goldenHour: ImageVector @Composable get() = drawn(R.drawable.ch_clear_day)
    val star: ImageVector @Composable get() = drawn(R.drawable.ch_star)
    val starryNight: ImageVector @Composable get() = drawn(R.drawable.ch_starry_night)
    val fallingStars: ImageVector @Composable get() = drawn(R.drawable.ch_falling_stars)

    /** The moon over the sun (Fase 19). */
    val solarEclipse: ImageVector @Composable get() = drawn(R.drawable.ch_solar_eclipse)

    /** The rainbow itself, not the weather it is made of (Fase 13). */
    val rainbow: ImageVector @Composable get() = drawn(R.drawable.ch_rainbow)

    // The navigation bar. Silhouettes the bar tints to one color, at the weight of the
    // Material bell beside them, and since 11 Dec 2026 drawn by `tools/draw_icons.py` in the
    // family's shapes: its head says why they are not the family's pastel drawings.
    val tabToday: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_today)
    val tabSky: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.ic_tab_sky)
}
