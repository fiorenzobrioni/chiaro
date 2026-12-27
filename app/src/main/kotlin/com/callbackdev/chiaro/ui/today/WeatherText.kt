package com.callbackdev.chiaro.ui.today

import android.content.Context
import java.util.Locale
import kotlin.math.roundToInt
import androidx.annotation.StringRes
import com.callbackdev.chiaro.R
import com.callbackdev.chiaro.domain.AlertEngine
import com.callbackdev.chiaro.domain.AmountBacking
import com.callbackdev.chiaro.domain.ConditionWord
import com.callbackdev.chiaro.domain.SnowLine
import com.callbackdev.chiaro.domain.model.AirQuality
import com.callbackdev.chiaro.domain.model.AqiScale
import com.callbackdev.chiaro.domain.model.CloudLayers
import com.callbackdev.chiaro.domain.model.HourlyForecast
import com.callbackdev.chiaro.domain.model.PollenLevel
import com.callbackdev.chiaro.domain.model.PollenReport
import com.callbackdev.chiaro.domain.model.WeatherCondition

/**
 * The WMO vocabulary and the meaning lines, as string resources — which is the whole
 * localization architecture of this app: everything on screen is prose or data, so
 * everything on screen is a resource (VISION §8). The domain carries no words of its
 * own for a condition since 24 set 2026 — the earlier app's English descriptions went — only
 * the code and the [ConditionWord] group it belongs to.
 *
 * The meaning bands are the product's editorial voice (DESIGN §1.2): every band is an
 * honest consequence, and a metric whose value has no consequence today still gets its
 * band's line — "nothing to do about it" is also an answer.
 */
object WeatherText {

    /** One word (or two) per WMO bucket. Day/night does not change the word. */
    @StringRes
    fun condition(wmoCode: Int): Int = condition(ConditionWord.of(wmoCode))

    /**
     * The word for a [ConditionWord], which is where the grouping of codes lives
     * (24 set 2026): this table only spells each group, so it can no longer disagree
     * with the engines about which codes belong together.
     *
     * Three words changed that day, each to what the code can promise under both of
     * the ways Open-Meteo writes it (see `WmoCode`): 96/99 are «Temporale forte», not
     * «con grandine» — outside the ICON family the code means a strong thunderstorm
     * and nobody forecast hail; 82 is «Rovesci forti», not «violenti» — it starts at
     * 7.6 mm/h, the same floor as «Pioggia forte»; and code 2 is «Nuvoloso», not «Poco
     * nuvoloso» — it is 50 to 80% of the sky, where the Italian bulletins' «poco
     * nuvoloso» is the few clouds of code 1.
     */
    @StringRes
    fun condition(word: ConditionWord): Int = when (word) {
        ConditionWord.CLEAR -> R.string.cond_clear
        ConditionWord.MOSTLY_CLEAR -> R.string.cond_mostly_clear
        ConditionWord.PARTLY_CLOUDY -> R.string.cond_partly_cloudy
        ConditionWord.OVERCAST -> R.string.cond_overcast
        ConditionWord.FOG -> R.string.cond_fog
        ConditionWord.DRIZZLE -> R.string.cond_drizzle
        ConditionWord.FREEZING_DRIZZLE -> R.string.cond_freezing_drizzle
        ConditionWord.RAIN_LIGHT -> R.string.cond_rain_light
        ConditionWord.RAIN -> R.string.cond_rain
        ConditionWord.RAIN_HEAVY -> R.string.cond_rain_heavy
        ConditionWord.FREEZING_RAIN -> R.string.cond_freezing_rain
        ConditionWord.SNOW_LIGHT -> R.string.cond_snow_light
        ConditionWord.SNOW -> R.string.cond_snow
        ConditionWord.SNOW_HEAVY -> R.string.cond_snow_heavy
        ConditionWord.SNOW_GRAINS -> R.string.cond_snow_grains
        ConditionWord.SHOWERS -> R.string.cond_showers
        ConditionWord.SHOWERS_HEAVY -> R.string.cond_showers_heavy
        ConditionWord.SNOW_SHOWERS -> R.string.cond_snow_showers
        ConditionWord.THUNDERSTORM -> R.string.cond_thunderstorm
        ConditionWord.THUNDERSTORM_STRONG -> R.string.cond_thunderstorm_strong
        ConditionWord.UNKNOWN -> R.string.cond_unknown
        ConditionWord.FREEZING_FOG -> R.string.cond_freezing_fog
        ConditionWord.RAIN_AND_SNOW -> R.string.cond_rain_and_snow
        ConditionWord.RAIN_LIKELY -> R.string.cond_rain_likely
        ConditionWord.SNOW_LIKELY -> R.string.cond_snow_likely
        ConditionWord.THUNDERSTORM_POSSIBLE -> R.string.cond_thunderstorm_possible
        ConditionWord.VEILED -> R.string.cond_veiled
        ConditionWord.SHOWERS_POSSIBLE -> R.string.cond_showers_possible
    }

    /**
     * The name of a danger, for Today's sentence and for «Maltempo in arrivo» alike (25 dic 2026,
     * the committente): one table, because each had its own and one hour was freezing rain on
     * the page and freezing drizzle in the shade, «Temporale» and «Temporale forte».
     *
     * [word] is the hour's own, said where it tells more than the danger's general name: a storm
     * that is only possible or is a strong one, freezing drizzle, heavy showers. Heavy snow showers
     * (86) are not among them: their word is «Rovesci di neve», which leaves out the «heavy» the
     * alert is about, so they are «Neve fitta» in both. Null, or a run that changes word, is the
     * general name. Not for the gale, which is said by its gusts.
     */
    @StringRes
    fun severe(bucket: AlertEngine.SevereBucket, word: ConditionWord?): Int = condition(
        when (bucket) {
            AlertEngine.SevereBucket.THUNDER -> word?.takeIf {
                it == ConditionWord.THUNDERSTORM_POSSIBLE || it == ConditionWord.THUNDERSTORM_STRONG
            } ?: ConditionWord.THUNDERSTORM
            AlertEngine.SevereBucket.ICE ->
                word?.takeIf { it == ConditionWord.FREEZING_DRIZZLE } ?: ConditionWord.FREEZING_RAIN
            AlertEngine.SevereBucket.RAIN ->
                word?.takeIf { it == ConditionWord.SHOWERS_HEAVY } ?: ConditionWord.RAIN_HEAVY
            AlertEngine.SevereBucket.SNOW -> ConditionWord.SNOW_HEAVY
            AlertEngine.SevereBucket.WIND -> error("a gale is said by its gusts")
        }
    )

    /**
     * The name of a danger still ahead, for the sentence and the notification: [severe], and
     * freezing rain or drizzle as a possibility (26 dic 2026, the committente), «Possibile
     * pioviggine che gela». Ahead, the provider's code is right in its hour 12 times in 34 and
     * within an hour 16 (docs/STATES.md §11), and a certainty right one time in three teaches the
     * reader not to believe the next. Never silent, because a trace of it is enough to fall on;
     * and the hour's own cell keeps the plain word, as its icon does.
     *
     * **And the thunderstorm, for the same reason** (26 dic 2026, the committente, after the review of
     * the icon and the sentences): «Possibile temporale verso le 16:00». On the archives a storm ahead
     * said by its hour was heard at the airport within an hour either side 161 times in 370 (44%),
     * under the ice's 47%, at any distance from now, and in its part of the day 48%. «Temporali
     * possibili», the storm over a dry hour, says it already. Heavy rain and heavy snow keep their
     * plain word: something fell within an hour of all 23 heavy rains said ahead.
     */
    fun severeAhead(
        context: Context,
        bucket: AlertEngine.SevereBucket,
        word: ConditionWord?,
        brief: Boolean = false
    ): String {
        val name = context.getString(severe(bucket, word))
        return when (bucket) {
            AlertEngine.SevereBucket.ICE -> possible(context, name, brief)
            AlertEngine.SevereBucket.THUNDER ->
                when {
                    word == ConditionWord.THUNDERSTORM_POSSIBLE -> name
                    // The cards' English lost the hour behind «Strong thunderstorm possible».
                    brief && word == ConditionWord.THUNDERSTORM_STRONG -> context.getString(R.string.storm_strong_brief)
                    else -> possible(context, name)
                }
            else -> name
        }
    }

    /** «Possibile pioggia che gela», «Possibile temporale», of the [name] a dangerous hour goes by;
     * «Forse pioggia che gela» on the cards ([brief]), whose three lines the longer word pushed the
     * hour out of. */
    internal fun possible(context: Context, name: String, brief: Boolean = false): String {
        val locale = Locale.getDefault()
        return context.getString(
            if (brief) R.string.freezing_possible_brief else R.string.freezing_possible,
            name.replaceFirstChar { it.lowercase(locale) }
        ).replaceFirstChar { it.titlecase(locale) }
    }

    /** Burn-time bands for unprotected fair skin — estimates, and worded as such. */
    @StringRes
    fun uvMeaning(uvIndex: Int): Int = when {
        uvIndex <= 2 -> R.string.uv_meaning_low
        uvIndex <= 5 -> R.string.uv_meaning_moderate
        uvIndex <= 7 -> R.string.uv_meaning_high
        uvIndex <= 10 -> R.string.uv_meaning_very_high
        else -> R.string.uv_meaning_extreme
    }

    /**
     * The meaning line of a day's PEAK UV, said for the day its row draws (13 ott 2026).
     *
     * `uv_index_max` is the brightest hour of the day, and the provider's UV dims under
     * low, thick cloud but hardly under a high veil (the README's Milan: 0.75 under 100%
     * low cloud at 11:00 on 25 Sep, 4.45 under 92% of high cloud at 13:00 on 29 Sep,
     * against 4.55 on a clear 28 Sep). On a wet day, then, the peak is the hour the rain
     * stops and the sun comes out, and «UV fino a 4 · Scotta in circa 45 minuti» under a
     * rain icon read as a burn promised for the whole wet Sunday (Milan, 18 Oct 2026:
     * 4.3 mm in 18 hours at 46-52% an hour, the peak still 4, the clear-sky value of
     * mid-October). The number stays the model's; the line says the time is the sunny
     * spells'. Only on a wet day: an overcast day can be high cloud, which burns as if
     * it were not there, and «in the sunny spells» would undersell it.
     */
    @StringRes
    fun uvPeakMeaning(uvIndex: Int, day: WeatherCondition): Int =
        if (!wetDay(day)) uvMeaning(uvIndex) else when {
            uvIndex <= 2 -> R.string.uv_meaning_low
            uvIndex <= 5 -> R.string.uv_meaning_moderate_spells
            uvIndex <= 7 -> R.string.uv_meaning_high_spells
            uvIndex <= 10 -> R.string.uv_meaning_very_high_spells
            else -> R.string.uv_meaning_extreme_spells
        }

    /**
     * A day the row draws with something falling, or with a storm: its label is
     * precipitation, which the mapper gives a day only when it is material, or a hazard
     * (a storm possible in dry hours is still the day's word).
     */
    private fun wetDay(day: WeatherCondition): Boolean =
        day.wmo?.let { it.isPrecipitation || it.hazard != null } == true

    /**
     * Said for the wind a body feels, which on a gusty day is the gust: the tile passes
     * the gust here when [gustsMaterial] says it counts, because "noticeable, not a
     * bother" over a line reading "gusts up to 45 km/h" is the tile arguing with itself.
     */
    @StringRes
    fun windMeaning(speedKph: Double): Int = when {
        speedKph < 5 -> R.string.wind_meaning_calm
        speedKph < 20 -> R.string.wind_meaning_light
        speedKph < 39 -> R.string.wind_meaning_moderate
        speedKph < 62 -> R.string.wind_meaning_strong
        else -> R.string.wind_meaning_gale
    }

    /**
     * Whether the gusts earn a line of their own (card review, 8 set 2026): at least
     * 25 km/h, and at least half again the steady wind. Below that the two numbers say
     * the same thing and the second is noise; above it the gust is the number that
     * takes the hat, and hiding it would be the tile understating the day.
     */
    fun gustsMaterial(speedKph: Double, gustKph: Double): Boolean =
        gustKph >= 25.0 && gustKph >= speedKph * 1.5

    /**
     * The comfort scale that humidity alone cannot honestly claim — and, since the card
     * review of 8 set 2026, the meaning line of the ONE humidity tile: the dew point is
     * the better predictor of how the air feels, and two tiles saying "comfortable" and
     * "pleasant" one under the other were the same fact told twice. The dew point itself
     * stays on the tile as a printed note.
     */
    @StringRes
    fun dewPointMeaning(celsius: Double, humidityPct: Int, airC: Double): Int = when {
        // Under 10° of dew point the vapour is little, and until 24 dic 2026 that alone was
        // read as «dry, crisp air»: at 6° and 94% too, and in every fog of the winter, under
        // the very percentage that denied it. How dry the air is, is the humidity's to say.
        celsius < 10 -> when {
            humidityPct >= DAMP_PCT -> R.string.dew_meaning_cold_damp
            humidityPct >= DRY_BELOW_PCT -> R.string.dew_meaning_neither
            airC < CRISP_BELOW_C -> R.string.dew_meaning_dry
            else -> R.string.dew_meaning_dry_warm
        }
        // Mild air next to saturation (a summer dawn, an October fog) is damp before it is pleasant.
        celsius < 16 && humidityPct >= SOAKED_PCT -> R.string.dew_meaning_damp
        celsius < 16 -> R.string.dew_meaning_pleasant
        celsius < 21 -> R.string.dew_meaning_sticky
        celsius < 24 -> R.string.dew_meaning_muggy
        else -> R.string.dew_meaning_oppressive
    }

    /** From here surfaces stay wet: ISO 9223 counts a metal's «time of wetness» over 80%. Under a
     * dew point of 10° this is air at 13° or less, hence «cold». */
    private const val DAMP_PCT = 80

    /** The upper end of the 40–60% an indoor air is kept at: under it, «dry» is what it is. */
    private const val DRY_BELOW_PCT = 60

    /** Within reach of the fog's own humidity (93%, STATES §3): a milder air is damp only here. */
    private const val SOAKED_PCT = 90

    /** Dry air is crisp while it is cool; at 28° it is only dry. */
    private const val CRISP_BELOW_C = 18.0

    /**
     * What a night's lowest hour asks of the reader, for the evening summary — the one
     * place the app talks about a temperature nobody is standing in yet.
     *
     * The bands are the decisions, not the thermometer: at or under zero there is ice
     * to scrape and plants to cover (the same 0 °C the drift strip and the headline
     * call frost — a third definition of freezing is a third answer); under 5 the cold
     * reaches what is left outside; under 13 it reaches a body that goes out; under 16
     * it reaches the bedroom too, so the window is ajar and not open (26 set 2026: a
     * 14° low was telling the reader to sleep with it open, and a room aired all night
     * on 14-15° wakes up near 16); under 21 it is the night a window can stay open on;
     * above it, the night that does not cool down, which is the only reason the number
     * matters at all.
     *
     * [frost] is the morning's frost of the same night (Fase 19.3, 1 dic 2026,
     * `MorningFrost`): a clear, calm night freezes the ground under an air that stays over
     * zero, and «a cold night, a coat if you go out» under a low of +2 was the line saying
     * nothing of the windscreen. One line a night, as the sentence has it: the air at zero
     * keeps its own, the glass takes the cold band's place.
     */
    @StringRes
    fun nightMeaning(lowC: Double, frost: Boolean = false): Int = when {
        lowC <= 0 -> R.string.night_meaning_freezing
        frost -> R.string.night_meaning_frost
        lowC < 5 -> R.string.night_meaning_cold
        lowC < 13 -> R.string.night_meaning_cool
        lowC < 16 -> R.string.night_meaning_ajar
        lowC < 21 -> R.string.night_meaning_mild
        else -> R.string.night_meaning_warm
    }

    /**
     * [nightMeaning]'s band, or null where it has no shorter form: the frost's and the ground
     * frost's without «al mattino» (12 dic 2026), for a notification's row that cannot hold the
     * long one. The night line already says the night («Stanotte minima 1° verso le 06:00»), and
     * stacked under it «Brina: possibile sul vetro dell'auto» holds one row where the long form,
     * at 384 dp, wrapped inside its phrase, «· Brina:» over «possibile sul vetro…».
     */
    @StringRes
    fun nightMeaningShort(lowC: Double, frost: Boolean = false): Int? = when {
        lowC <= 0 -> R.string.night_meaning_freezing_short
        frost -> R.string.night_meaning_frost_short
        else -> null
    }

    /**
     * What a feels-like asks of the reader (14.6, 27 Oct 2026), for the heat alert and the
     * summaries' heat lines: DWD's two levels of heat warning, a perceived 32 °C («starke
     * Wärmebelastung») and 38 («extreme»), as the two decisions a hot day comes down to —
     * water and shade through the middle of the day, or the day planned around it. Said
     * only from the headline's bar (32), so the first band starts where the sentence does.
     */
    @StringRes
    fun heatMeaning(feelsLikeC: Double): Int =
        if (feelsLikeC < HEAT_EXTREME_C) R.string.heat_meaning_strong else R.string.heat_meaning_extreme

    /** DWD's second level, «extreme Wärmebelastung»: a perceived 38 °C. */
    const val HEAT_EXTREME_C = com.callbackdev.chiaro.domain.AlertEngine.HEAT_EXTREME_C

    /**
     * What a snow line means at a place [elevationM] metres up (14.8): above the place,
     * the rain here is snow on the roads higher up; at or below it, the snow is the
     * place's own and the line is where it turns to rain. The second line of the day's
     * fact and of the evening's line, so the two never read the same height differently.
     */
    @StringRes
    fun snowLineMeaning(line: SnowLine, elevationM: Double?): Int =
        if (line.reaches(elevationM)) R.string.snow_line_meaning_here else R.string.snow_line_meaning_above

    /** Tendencies, not forecasts: absolute pressure only says which way to lean. */
    @StringRes
    fun pressureMeaning(mb: Double): Int = when {
        mb < 1000 -> R.string.pressure_meaning_low
        mb <= 1020 -> R.string.pressure_meaning_normal
        else -> R.string.pressure_meaning_high
    }

    /**
     * Which way the barometer is going (review of 12 ott 2026). The absolute value printed
     * «Alta: tende al sereno» under a sky 86% closed: a high pressure is a slow, regional
     * fact, and the tile was contradicting the window. The tendency is what a barometer is
     * read for, and it is the consequence the tile owes (§1.2).
     *
     * Read on the forecast's own hours — the hour we are in against the one three hours
     * on, the span the barometric tendency is defined over — because the report keeps no
     * hour before the present: this is where the barometer is **going**, not where it has
     * been. The bands are the marine forecasts' (WMO): under 1.6 hPa in three hours is
     * steady, from 3.6 it is quick. Null where either hour carries no pressure, or the
     * hour three on is missing.
     */
    fun pressureTrend(hours: List<HourlyForecast>): PressureTrend? {
        val first = hours.firstOrNull() ?: return null
        val from = first.pressureMb ?: return null
        val later = hours.firstOrNull { java.time.Duration.between(first.at, it.at).toHours() >= TREND_HOURS }
            ?.takeIf { java.time.Duration.between(first.at, it.at).toHours() == TREND_HOURS }
            ?: return null
        val to = later.pressureMb ?: return null
        val delta = to - from
        val direction = when {
            delta <= -TREND_QUICK_HPA -> PressureTrend.Direction.FALLING_FAST
            delta <= -TREND_STEADY_HPA -> PressureTrend.Direction.FALLING
            delta >= TREND_STEADY_HPA -> PressureTrend.Direction.RISING
            else -> PressureTrend.Direction.STEADY
        }
        return PressureTrend(direction, delta)
    }

    /** The barometer's way, and the change over [TREND_HOURS] that decided it. */
    data class PressureTrend(val direction: Direction, val deltaHpa: Double) {
        enum class Direction { FALLING_FAST, FALLING, STEADY, RISING }
    }

    /** The tile's meaning: the tendency when it moves, the absolute reading when it holds. */
    @StringRes
    fun pressureMeaning(mb: Double, trend: PressureTrend?): Int = when (trend?.direction) {
        PressureTrend.Direction.FALLING_FAST -> R.string.pressure_trend_falling_fast
        PressureTrend.Direction.FALLING -> R.string.pressure_trend_falling
        PressureTrend.Direction.RISING -> R.string.pressure_trend_rising
        PressureTrend.Direction.STEADY, null -> pressureMeaning(mb)
    }

    private const val TREND_HOURS = 3L
    private const val TREND_STEADY_HPA = 1.6
    private const val TREND_QUICK_HPA = 3.6

    /**
     * The visibility tile's line, which exists only in fog (27 ott 2026): the road is the
     * consequence, and the ice on it when the fog deposits rime. The «haze» lines of the
     * kilometres alone went with the measurement that found them wrong 78% of the time
     * (`docs/STATES.md` §10).
     */
    @StringRes
    fun visibilityMeaning(condition: WeatherCondition): Int =
        if (condition.word == ConditionWord.FREEZING_FOG) R.string.visibility_meaning_freezing_fog
        else R.string.visibility_meaning_fog

    /** US AQI bands, said as what a body can do in them (VISION §3.3.3). */
    @StringRes
    fun aqiMeaning(aqi: Int): Int = when {
        aqi <= 50 -> R.string.aqi_meaning_good
        aqi <= 100 -> R.string.aqi_meaning_moderate
        aqi <= 150 -> R.string.aqi_meaning_sensitive
        aqi <= 200 -> R.string.aqi_meaning_unhealthy
        aqi <= 300 -> R.string.aqi_meaning_very_unhealthy
        else -> R.string.aqi_meaning_hazardous
    }

    /**
     * The European index (EEA, bands revised 2024: 0-20 good, 20-40 fair, 40-60 moderate,
     * 60-80 poor, 80-100 very poor, above extremely poor), said with the same six lines
     * the US scale uses, matched on the EEA's own advice for the general population:
     * nothing to change through «moderate», cut the intense effort when «poor», less time
     * outside when «very poor», indoors past 100 (24 set 2026).
     */
    @StringRes
    fun euAqiMeaning(aqi: Int): Int = when {
        aqi <= 20 -> R.string.aqi_meaning_good
        aqi <= 60 -> R.string.aqi_meaning_moderate
        aqi <= 80 -> R.string.aqi_meaning_sensitive
        aqi <= 100 -> R.string.aqi_meaning_very_unhealthy
        else -> R.string.aqi_meaning_hazardous
    }

    /** The air's line on the scale the place reads. */
    @StringRes
    fun airMeaning(air: AirQuality): Int =
        if (air.scale == AqiScale.EUROPEAN) euAqiMeaning(air.shownIndex) else aqiMeaning(air.shownIndex)

    /**
     * A day's rain in bands (24 set 2026): under 0.2 mm nothing falls that anyone notices,
     * under 2 a few drops, under 10 an umbrella, under 30 a wet day, above that abundant —
     * one millimetre is the Met Office's «wet day», ten the WMO's «heavy precipitation
     * day», thirty where Italian civil protection bulletins start talking about ground
     * effects. The index is the band, for the track's steps.
     */
    fun rainBand(mm: Double): Int = rainBandOf(asPrinted(mm))

    private fun rainBandOf(mm: Double): Int = when {
        mm < 0.2 -> 0
        mm < 2.0 -> 1
        mm < 10.0 -> 2
        mm < 30.0 -> 3
        else -> 4
    }

    const val RAIN_BANDS = 5

    /**
     * The amount as `Formats.millimetres`/`centimetres` print it — a decimal below ten,
     * whole above — so the band is decided on the number the reader sees: 19.81 cm prints
     * «20 cm», and a line for «under 20» beside it would be the tile arguing with itself.
     */
    private fun asPrinted(amount: Double): Double =
        if (amount < 10) Math.round(amount * 10) / 10.0 else Math.round(amount).toDouble()

    /**
     * What a day's rain means, by its band where the day's own hours back it ([backing],
     * 5 dic 2026, `DayAmounts`). The millimetres are the model's, every hour at any chance; the
     * line under them is a verdict on the day, and the day is the app's reading: an umbrella,
     * «a wet day» or «abundant» over a day whose icon, sentence and strip say no rain was the
     * page contradicting itself (Cavenago di Brianza, 11 Dec 2026 six days ahead: «15 mm —
     * Giornata bagnata» under «Nuvoloso tutto il giorno»). Under the umbrella's band the line
     * already asks nothing of the reader and stays; from it, a rain the label does not carry is
     * «unlikely, a few drops at most» when some hours fall (the sentence's own «qualche
     * goccia»), and «unlikely: check again later» when none does.
     */
    @StringRes
    fun rainMeaning(mm: Double, backing: AmountBacking = AmountBacking.DAY, icy: Boolean = false): Int {
        // Of a rain that freezes the amount says nothing (26 dic 2026): two tenths were «qualche
        // goccia, niente di serio» over a road of ice.
        if (icy) return R.string.rain_meaning_ice
        val band = rainBand(mm)
        if (backing != AmountBacking.DAY && band >= 2) {
            return if (backing == AmountBacking.HOURS) R.string.rain_meaning_unlikely_drops else R.string.fall_meaning_unlikely
        }
        return when (band) {
            0 -> R.string.rain_meaning_none
            1 -> R.string.rain_meaning_drops
            2 -> R.string.rain_meaning_umbrella
            3 -> R.string.rain_meaning_wet
            else -> R.string.rain_meaning_heavy
        }
    }

    /** Snow on the ground by the day's end, in bands of what it does to a journey. */
    fun snowBand(cm: Double): Int = snowBandOf(asPrinted(cm))

    private fun snowBandOf(cm: Double): Int = when {
        cm < 1.0 -> 0
        cm < 5.0 -> 1
        cm < 20.0 -> 2
        else -> 3
    }

    const val SNOW_BANDS = 4

    /** The snow's line, on [rainMeaning]'s rule (5 dic 2026): a dusting asks nothing and stays;
     * from «slippery roads» up, snow the day's hours do not carry is said as unlikely. */
    @StringRes
    fun snowMeaning(cm: Double, backing: AmountBacking = AmountBacking.DAY): Int {
        val band = snowBand(cm)
        if (backing != AmountBacking.DAY && band >= 1) {
            return if (backing == AmountBacking.HOURS) R.string.snow_meaning_unlikely_flakes else R.string.fall_meaning_unlikely
        }
        return when (band) {
            0 -> R.string.snow_meaning_dusting
            1 -> R.string.snow_meaning_slippery
            2 -> R.string.snow_meaning_shovel
            else -> R.string.snow_meaning_heavy
        }
    }

    /**
     * What the cloud does to the sky, by day to the sun and by night to the stars
     * (24 set 2026). The layer is what the total cannot say: 90% of high veil still lets
     * the sun through, 90% of low cloud is a grey day.
     *
     * **«Closed» is read on the light the cloud takes, as the hero's word is** (9 nov 2026).
     * It was read on the total, at 80%, while the state engine reads the sky on
     * [CloudLayers.lightTaken] since 26 ott 2026: on the README's Milan, 86% of cloud of which
     * the low deck was 66 and the rest a veil, the hero said «Partly cloudy» and this tile,
     * a scroll below it, «Closed sky, grey light». One sky, two readings, on one page. The
     * same number on the same bucket now: the sky is closed where the engine says overcast.
     */
    @StringRes
    fun cloudMeaning(totalPct: Int, layers: CloudLayers?, night: Boolean): Int {
        val taken = (CloudLayers.lightTaken(totalPct, layers) * 100).roundToInt()
        return when {
            totalPct < CloudLayers.MIN_PCT -> if (night) R.string.cloud_meaning_open_night else R.string.cloud_meaning_open
            layers?.dominant() == CloudLayers.Layer.HIGH -> if (night) R.string.cloud_meaning_veiled_night else R.string.cloud_meaning_veiled
            taken >= CLOSED_SKY_FROM -> if (night) R.string.cloud_meaning_closed_night else R.string.cloud_meaning_closed
            else -> if (night) R.string.cloud_meaning_broken_night else R.string.cloud_meaning_broken
        }
    }

    /** The share of the light a sky takes from which it is closed: the state engine's own
     * bucket for «overcast» (`WeatherStateEngine`, STATES §3 rule 6). */
    private const val CLOSED_SKY_FROM = 80

    /** The note under the cloud's value: which layer makes it, when one does. */
    @StringRes
    fun cloudLayerNote(layer: CloudLayers.Layer): Int = when (layer) {
        CloudLayers.Layer.LOW -> R.string.cloud_note_low
        CloudLayers.Layer.MID -> R.string.cloud_note_mid
        CloudLayers.Layer.HIGH -> R.string.cloud_note_high
    }

    @StringRes
    fun pollenLevel(level: PollenLevel): Int = when (level) {
        PollenLevel.NONE -> R.string.pollen_level_none
        PollenLevel.LOW -> R.string.pollen_level_low
        PollenLevel.MODERATE -> R.string.pollen_level_moderate
        PollenLevel.HIGH -> R.string.pollen_level_high
        PollenLevel.VERY_HIGH -> R.string.pollen_level_very_high
    }

    @StringRes
    fun pollenMeaning(worst: PollenLevel): Int = when (worst) {
        PollenLevel.NONE -> R.string.pollen_meaning_none
        PollenLevel.LOW -> R.string.pollen_meaning_low
        PollenLevel.MODERATE -> R.string.pollen_meaning_moderate
        PollenLevel.HIGH -> R.string.pollen_meaning_high
        PollenLevel.VERY_HIGH -> R.string.pollen_meaning_very_high
    }

    /** The level the pollen tile prints: the worst of the three families. */
    fun pollenWorst(pollen: PollenReport): PollenLevel =
        listOf(pollen.grass, pollen.tree, pollen.weed).maxBy { it.ordinal }

    /** The families of [pollenFamiliesAtWorst] as a list in words, «graminacee e alberi»; null with none. */
    fun pollenFamilies(context: android.content.Context, pollen: PollenReport): String? {
        val names = pollenFamiliesAtWorst(pollen).map(context::getString)
        return when (names.size) {
            0 -> null
            1 -> names[0]
            2 -> context.getString(R.string.list_two, names[0], names[1])
            else -> context.getString(R.string.list_three, names[0], names[1], names[2])
        }
    }

    /**
     * A day's pollen as a fact of the open day (27 dic 2026): «Pollini alti: graminacee e alberi».
     * From «moderate» up, as the UV's fact: under it the line would ask nothing of the day, and
     * a «none» for a day ahead is the zero an empty feed looks like.
     */
    fun pollenFact(context: android.content.Context, pollen: PollenReport): String? {
        val worst = pollenWorst(pollen).takeIf { it >= PollenLevel.MODERATE } ?: return null
        val locale = context.resources.configuration.locales[0]
        return context.getString(
            R.string.day_fact_pollen, context.getString(pollenLevel(worst)).lowercase(locale), pollenFamilies(context, pollen)
        ).replaceFirstChar { it.titlecase(locale) }
    }

    /**
     * WHICH pollen is at that level, in the catalog's order (card review, 8 set 2026):
     * "high" alone tells an allergic reader nothing they can act on, "grass" does.
     * Empty when nothing is in the air, so the tile prints no line rather than naming
     * three absent families.
     */
    @StringRes
    fun pollenFamiliesAtWorst(pollen: PollenReport): List<Int> {
        val worst = pollenWorst(pollen)
        if (worst == PollenLevel.NONE) return emptyList()
        return buildList {
            if (pollen.grass == worst) add(R.string.pollen_family_grass)
            if (pollen.tree == worst) add(R.string.pollen_family_tree)
            if (pollen.weed == worst) add(R.string.pollen_family_weed)
        }
    }
}
