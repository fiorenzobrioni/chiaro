package com.callbackdev.chiaro.ui.today

import android.content.Context
import androidx.annotation.StringRes
import com.callbackdev.chiaro.R
import com.callbackdev.chiaro.domain.AlertEngine
import com.callbackdev.chiaro.domain.DayPart
import com.callbackdev.chiaro.domain.NowcastEngine
import com.callbackdev.chiaro.domain.settings.UnitSettings
import com.callbackdev.chiaro.ui.format.Formats
import com.callbackdev.chiaro.ui.warnings.AwarenessText
import com.callbackdev.chiaro.ui.warnings.UsAlertText
import com.callbackdev.chiaro.ui.warnings.WarningText
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.util.Locale

/**
 * The headline sentence in words, on top of [HeadlineEngine]'s language-free answer.
 * A plain function on a [Context] so the Today screen and the two widgets that print
 * it (Fase 8) speak from the same mapping — two copies of "umbrella around 17:00"
 * would drift.
 *
 * [brief] is the same sentence for a card that has three lines of fourteen characters
 * (the Now widget, 8 set 2026): the umbrella keeps its hour and drops the clearing
 * clause, and "rain should stop around 17:00" becomes "rain until about 17:00". Same
 * fact, same hour, same hedge; it lives HERE rather than in the widget so the two
 * registers can never disagree about which sentence a forecast earns.
 *
 * [units] arrived with the frost and the wind (9 set 2026): a minimum and a gust are
 * numbers with a unit, and the unit is the reader's.
 *
 * **A number in the brief register carries its noun** (13 dic 2026, the committente, on his
 * card: «la temperatura dopo la virgola» was not clear): «Gelo stanotte, minima −1°», «Domani
 * caldo, percepiti 33°», never «Gelo stanotte, −1°» over a pair of figures that mean something
 * else. [numbers] false is the same sentence without its number, for a card that prints that
 * number already or has no room for it with its noun: «Gelo stanotte», «Domani caldo», «Caldo
 * verso le 15:00». The noun is what goes last.
 *
 * [highShown] is the hero, which prints the day's high right above (24 dic 2026): the quiet day's
 * peak is then its hour alone, «più caldo verso le 16:00». The summary folded in the shade prints
 * the high nowhere else and keeps it in the sentence.
 */
object HeadlineText {

    fun of(
        context: Context,
        headline: Headline?,
        timeFmt: DateTimeFormatter,
        units: UnitSettings,
        brief: Boolean = false,
        numbers: Boolean = true,
        highShown: Boolean = false
    ): String? {
        val locale = Locale.getDefault()
        fun t(at: LocalDateTime): String = at.format(timeFmt)
        return when (headline) {
            null -> null
            // Step zero (Fase 11): an authority's orange or red, in the same shape in
            // both registers — the brief one drops «oggi», which the widget's own row
            // does not have room for, and keeps the level and what it is for.
            is Headline.Official -> {
                val phrase = context.getString(WarningText.phraseRes(headline.level))
                val hazards = WarningText.hazards(context, headline.hazards)
                // Tomorrow's keeps its day on the cards too (13 dic 2026): on a sunny day «Allerta
                // arancione · temporali» read as today's.
                if (brief) {
                    context.getString(
                        if (headline.today) R.string.headline_warning_brief else R.string.headline_warning_brief_tomorrow,
                        phrase, hazards
                    )
                } else {
                    context.getString(
                        if (headline.today) R.string.headline_warning_today
                        else R.string.headline_warning_tomorrow,
                        phrase,
                        hazards
                    )
                }
            }
            // The National Weather Service's (27 dic 2026): the same two registers.
            is Headline.UsOfficial -> {
                val names = UsAlertText.names(context, headline.alerts).take(2)
                    .joinToString(context.getString(R.string.warning_hazard_join))
                when {
                    !headline.today -> context.getString(R.string.headline_us_alert_tomorrow, names)
                    brief -> names
                    else -> context.getString(R.string.headline_us_alert_today, names)
                }
            }
            // The Aeronautica Militare's orange or red (20.3): the region first, because the
            // level is the region's and every other sentence here is the place's. Never the
            // alert's phrase.
            //
            // The brief one (20.4, 4 dic 2026) drops «oggi», as the alert's does (tomorrow keeps its
            // day since 13 dic 2026, «Livello arancione domani per vento · Lombardia»), and puts the
            // region LAST: «Livello arancione per temporali e vento · Emilia-Romagna», the
            // alert's own shape («Allerta arancione · temporali») with «Livello» where the
            // alert says «Allerta». Drawn on the cards, the region first took the whole first
            // line of a four-by-one, and the line under it was cut on «per t…»: the card said
            // whose level it was and not what it was for. Cut now, it loses the region, and
            // keeps the level and the phenomenon, which are what to do with it.
            is Headline.Awareness -> {
                val phrase = AwarenessText.phrase(context, headline.level)
                val hazards = AwarenessText.hazards(context, headline.hazards)
                if (brief) {
                    context.getString(
                        if (headline.today) R.string.headline_awareness_brief else R.string.headline_awareness_brief_tomorrow,
                        headline.region,
                        phrase,
                        hazards
                    )
                } else {
                    context.getString(
                        if (headline.today) R.string.headline_awareness_today
                        else R.string.headline_awareness_tomorrow,
                        headline.region,
                        phrase.replaceFirstChar { it.lowercase(locale) },
                        hazards
                    )
                }
            }
            // Under way (13 dic 2026): when it ends, in both registers.
            is Headline.Severe -> {
                val said = if (headline.ongoing) severeUntil(context, headline, ::t, units, locale, brief)
                else severeArrival(context, headline, ::t, units, locale, brief)
                // What to do with it (26 dic 2026, the committente): the name of freezing rain left
                // readers asking what it was. The cards have no room for it.
                if (headline.bucket == AlertEngine.SevereBucket.ICE && !brief) context.getString(R.string.headline_icy, said)
                else said
            }
            // The quarters (17 ott 2026): the same sentence in both registers, though no card
            // asks for it — the widgets pass no reading — because a card that one day does
            // must not get a second wording of the same fact.
            is Headline.RadarRain -> context.getString(
                // A card has room for the fact, and the page a tap away for who says it.
                if (brief) headline.falling.pick(
                    R.string.headline_radar_rain_brief, R.string.headline_radar_snow_brief, R.string.headline_radar_mixed_brief
                ) else headline.falling.pick(R.string.headline_radar_rain, R.string.headline_radar_snow, R.string.headline_radar_mixed)
            )
            is Headline.VotedRain -> context.getString(
                headline.falling.pick(R.string.headline_voted_rain, R.string.headline_voted_snow, R.string.headline_voted_mixed)
            )
            is Headline.NextRain -> nextRain(context, headline, ::t)
            is Headline.WetNow -> wetNow(context, headline, ::t, brief, locale)
            is Headline.DangerAhead -> dangerAhead(context, headline, units, locale, brief)
            is Headline.WetSoon -> {
                val clearsAt = headline.clearsAt?.takeUnless { brief }
                val start = context.getString(
                    headline.falling.pick(R.string.headline_wet_soon, R.string.headline_snow_soon, R.string.headline_mixed_soon),
                    t(headline.at)
                )
                val turnsTo = headline.turnsTo
                val turnsAt = headline.turnsAt
                when {
                    // The day's possible storm in the umbrella's part of the day (13 dic 2026), first
                    // of the second clauses: the more dangerous half of the afternoon.
                    headline.storm -> context.getString(
                        if (brief) R.string.headline_soon_storm_brief else R.string.headline_soon_storm, start
                    )
                    // What falls changes inside the spell (13 dic 2026): said in the clearing's place;
                    // the cards keep the change and leave its hour to the page.
                    turnsTo != null && turnsAt != null -> {
                        val noun = context.getString(turnsTo.noun()).replaceFirstChar { it.lowercase(locale) }
                        if (brief) context.getString(R.string.headline_soon_turns_brief, start, noun)
                        else context.getString(R.string.headline_soon_turns, start, noun, t(turnsAt))
                    }
                    // It clears and comes back (26 dic 2026): both hours, and no end between them.
                    headline.returnsAt != null -> context.getString(R.string.headline_soon_again, start, t(headline.returnsAt))
                    clearsAt != null -> context.getString(
                        headline.falling.pick(
                            R.string.headline_wet_soon_clearing,
                            R.string.headline_snow_soon_clearing,
                            R.string.headline_mixed_soon_clearing
                        ),
                        t(headline.at), t(clearsAt)
                    )
                    else -> start
                }
            }
            // The day's possible storm (17.5): the open day's own words, so the hero, the week
            // and the summaries say it one way; the cards a shorter form that fits them.
            is Headline.StormPossible ->
                if (brief) OpenDaySentenceText.stormBrief(context, headline.parts)
                else OpenDaySentenceText.stormLine(context, headline.parts)
            is Headline.Heat -> heat(context, headline, ::t, units, locale, brief, numbers)
            is Headline.HeatTomorrow -> when {
                brief && !numbers -> context.getString(R.string.headline_heat_tomorrow_bare)
                else -> context.getString(
                    if (brief) R.string.headline_heat_tomorrow_brief else R.string.headline_heat_tomorrow,
                    Formats.temperature(headline.peakC, units.temperature, locale),
                    t(headline.peakAt)
                )
            }
            // The frost (9 dic 2026): the night ahead says its night and its low; from sunset the hero
            // prints that low, and the sentence says the night alone. The night the reader is in,
            // after midnight, is «Gelo stamattina», its low the day's on the hero's line. A front's low
            // past the night is tomorrow morning's, always with its number. The cards keep the night
            // and the number, which the reader dresses and scrapes the car by, with its noun since 13
            // dic 2026, and without both where the card prints that low or has no room ([numbers]).
            // No hour since 13 dic 2026 (the committente): the hour of a frosty night's low is right
            // within one 26% of the time a day ahead in the Po valley (`analyze_against_metar.py
            // --sentence-plan`, part 7).
            is Headline.Frost -> {
                val low = Formats.temperature(headline.minC, units.temperature, locale)
                when {
                    headline.tomorrowMorning && brief && !numbers -> context.getString(R.string.headline_frost_morning_bare)
                    headline.tomorrowMorning && brief -> context.getString(R.string.headline_frost_morning_brief, low)
                    headline.tomorrowMorning -> context.getString(R.string.headline_frost_morning, low)
                    !headline.tonight -> context.getString(R.string.headline_frost)
                    brief && !numbers -> context.getString(R.string.headline_frost_tonight_hardest)
                    brief -> context.getString(R.string.headline_frost_tonight_brief, low)
                    headline.lowShown -> context.getString(R.string.headline_frost_tonight_hardest)
                    else -> context.getString(R.string.headline_frost_tonight, low)
                }
            }
            // By the part of the day since 13 dic 2026, never the hour: measured, the hour of a fog's
            // onset is right within one 38% of the time in the Po valley. A possibility since 27 dic
            // 2026: a fog that has not begun is seen in the part named 42% of the time.
            is Headline.Fog -> context.getString(
                when {
                    !headline.freezing -> R.string.headline_fog
                    brief -> R.string.headline_fog_freezing_brief
                    else -> R.string.headline_fog_freezing
                },
                context.getString(fogWhen(headline))
            )
            is Headline.Wind -> {
                // The bigger of the two is the number that matters; a gust under the
                // steady wind is not a gust worth naming.
                val top = Formats.wind(maxOf(headline.speedKph, headline.gustKph), units.windSpeed, locale)
                val at = headline.at
                when {
                    // Only the gusts reach the bar (13 dic 2026): «Raffiche», never «Vento forte» of a
                    // steady wind the hours do not have; the gale's own shape, in both registers.
                    !headline.strong && at == null -> context.getString(R.string.headline_gusts, top)
                    !headline.strong -> context.getString(R.string.headline_gusts_later, top, t(at!!))
                    at == null -> context.getString(
                        if (brief) R.string.headline_wind_brief else R.string.headline_wind, top
                    )
                    else -> context.getString(
                        if (brief) R.string.headline_wind_later_brief else R.string.headline_wind_later,
                        top, t(at)
                    )
                }
            }
            // The week's own words for a spell too small to be a wet day (26 dic 2026).
            is Headline.FewDrops -> {
                val what = context.getString(
                    headline.falling.pick(
                        R.string.day_sentence_light_drops, R.string.day_sentence_light_flakes, R.string.day_sentence_light_drops
                    )
                )
                when {
                    headline.tonight ->
                        context.getString(R.string.day_sentence_clause, what, context.getString(R.string.headline_when_tonight))
                    headline.tomorrow -> context.getString(
                        R.string.headline_danger_tomorrow, what, OpenDaySentenceText.whenIn(context, listOf(DayPart.of(headline.at)))
                    )
                    else -> context.getString(R.string.headline_severe_at, what, t(headline.at))
                }.replaceFirstChar { it.titlecase(locale) }
            }
            is Headline.WetMaybe -> context.getString(
                headline.falling.pick(
                    R.string.headline_wet_maybe, R.string.headline_snow_maybe, R.string.headline_mixed_maybe
                ),
                t(headline.at)
            )
            // Tomorrow by the part of the day, the night ahead by its hour (13 dic 2026).
            is Headline.WetTomorrow -> if (headline.tonight) {
                context.getString(
                    headline.falling.pick(
                        R.string.headline_wet_tonight, R.string.headline_snow_tonight, R.string.headline_mixed_tonight
                    ),
                    t(headline.at)
                )
            } else {
                context.getString(
                    headline.falling.pick(
                        R.string.headline_wet_tomorrow, R.string.headline_snow_tomorrow, R.string.headline_mixed_tomorrow
                    ),
                    context.getString(OpenDaySentenceText.inPartRes(DayPart.of(headline.at)))
                )
            }
            // A quiet day's sentence (12 ott 2026) is the screen's, not the cards': the
            // brief register keeps its own fallback, the sky right now, which is what a
            // card with three short lines is for. A day that still changes (9 dic 2026) gives
            // the cards its first change, which the sky's word under an icon of it cannot say,
            // and a night or a morning of ground frost gives them the frost (10 dic 2026), a
            // morning whose air freezes «gelo stamattina» (12 dic 2026).
            // A card has room for one clause after the word: the morning's frost, unless the
            // day's turn brings something falling, which keeps the card as it does on the ladder.
            is Headline.Calm -> when {
                !brief -> calm(context, headline, ::t, units, locale, highShown)
                headline.morningFrost && headline.turn?.dry != false -> frostBrief(context, headline, locale)
                else -> headline.turn?.let { OpenDaySentenceText.brief(context, it) }
                    ?: frostBrief(context, headline, locale)
                    ?: nextBrief(context, headline, locale)
            }
        }
    }

    /**
     * The next rain on a card (26 dic 2026, the committente): «Sereno, pioggia domani», after the sky's
     * word for now, where a quiet day left the card with that word alone, beside an icon that says
     * it already: 31 to 41 cards in a hundred on the archives, and on more than half of them the page
     * knew the next rain. Null where the card prints the word on a line of its own ([Headline.Calm.
     * nowCode] null, the window's), whose foot is the sky's sentence, and on a dry spell.
     */
    private fun nextBrief(context: Context, headline: Headline.Calm, locale: Locale): String? {
        val next = headline.dry as? Headline.Calm.Dry.Until ?: return null
        val now = headline.nowCode ?: return null
        val said = if (next.storm) context.getString(R.string.headline_next_storm_brief, whenNext(context, next, locale))
        else context.getString(R.string.headline_next_brief, context.getString(next.falling.noun()), whenNext(context, next, locale))
        return context.getString(
            R.string.headline_calm_pair,
            context.getString(WeatherText.condition(now)),
            said.replaceFirstChar { it.lowercase(locale) }
        )
    }

    /** «Possibili temporali giovedì»: the next day that brings something is a storm's (26 dic 2026). */
    private fun nextStorm(context: Context, next: Headline.Calm.Dry.Until, locale: Locale): String =
        context.getString(R.string.headline_next_storm, whenNext(context, next, locale))

    /** «domani», «giovedì». */
    private fun whenNext(context: Context, next: Headline.Calm.Dry.Until, locale: Locale): String =
        if (next.daysAhead == 1) context.getString(R.string.headline_next_tomorrow)
        else next.date.dayOfWeek.getDisplayName(TextStyle.FULL, locale)

    /**
     * A danger past the next twelve hours (26 dic 2026): «Domani possibile temporale nel pomeriggio»,
     * «Domani raffiche fino a 85 km/h in serata», «Possibile temporale stanotte». The words are the
     * danger's own ahead ([WeatherText.severeAhead]), the parts the open day's. Over more
     * than one part tomorrow's card says the day alone; the ice says what to do with it where there is room, as in its own hour.
     */
    private fun dangerAhead(
        context: Context,
        headline: Headline.DangerAhead,
        units: UnitSettings,
        locale: Locale,
        brief: Boolean
    ): String {
        val gust = headline.gustKph
        val what = if (headline.bucket == AlertEngine.SevereBucket.WIND && gust != null) {
            context.getString(R.string.headline_gusts, Formats.wind(gust, units.windSpeed, locale))
        } else {
            WeatherText.severeAhead(context, headline.bucket, headline.word, brief)
        }
        val parts = if (brief && headline.tomorrow && headline.parts.size > 1) emptyList() else headline.parts
        val said = when {
            headline.tonight ->
                context.getString(R.string.day_sentence_clause, what, context.getString(R.string.headline_when_tonight))
            // The cards say the storm's kind, not its grade: with it the part of the day fell off.
            headline.tomorrow && brief && headline.bucket == AlertEngine.SevereBucket.THUNDER ->
                context.getString(R.string.headline_storm_tomorrow_brief, OpenDaySentenceText.whenIn(context, parts))
            headline.tomorrow -> context.getString(
                R.string.headline_danger_tomorrow,
                what.replaceFirstChar { it.lowercase(locale) },
                OpenDaySentenceText.whenIn(context, parts)
            )
            else -> context.getString(R.string.day_sentence_clause, what, OpenDaySentenceText.whenIn(context, parts))
        }.trim().replaceFirstChar { it.titlecase(locale) }
        return if (headline.bucket == AlertEngine.SevereBucket.ICE && !brief) context.getString(R.string.headline_icy, said) else said
    }

    /** A severe hour ahead, by the hour it arrives: «Possibile temporale verso le 16:00», «Neve
     * fitta verso le 16:00»: the storm and the ice as possibilities ([WeatherText.severeAhead]). */
    private fun severeArrival(
        context: Context,
        headline: Headline.Severe,
        t: (LocalDateTime) -> String,
        units: UnitSettings,
        locale: Locale,
        brief: Boolean
    ): String = when (headline.bucket) {
        // The gale (14.7): the run's strongest gust in the reader's unit, and the hour
        // it starts; without a number (a run whose rows lost their gust between the
        // engine and the text, unreachable today) the hour alone.
        AlertEngine.SevereBucket.WIND -> headline.gustKph?.let { gust ->
            context.getString(
                R.string.headline_severe_wind, Formats.wind(gust, units.windSpeed, locale), t(headline.at)
            )
        } ?: context.getString(R.string.headline_severe_wind_bare, t(headline.at))
        else -> context.getString(
            R.string.headline_severe_at,
            WeatherText.severeAhead(context, headline.bucket, headline.word, brief), t(headline.at)
        )
    }

    /**
     * A hazard under way (13 dic 2026): when it ends, «Temporale fino alle 16:00 circa», or where the
     * window that does not see the end stops, «Temporale almeno fino alle 02:00»; the gale with its
     * strongest gust, «Raffiche fino a 90 km/h, in calo verso le 18:00», and when another hazard
     * takes it over that arrival in the end's place, «Raffiche fino a 95 km/h, temporale verso le
     * 16:00» (14 dic 2026). One form for the page and the cards: it is as short as the arrival's.
     */
    private fun severeUntil(
        context: Context,
        headline: Headline.Severe,
        t: (LocalDateTime) -> String,
        units: UnitSettings,
        locale: Locale,
        brief: Boolean
    ): String {
        if (headline.bucket == AlertEngine.SevereBucket.WIND) {
            val gust = headline.gustKph?.let { Formats.wind(it, units.windSpeed, locale) }
                ?: return context.getString(R.string.headline_severe_wind_bare, t(headline.at))
            headline.then?.let { next ->
                return context.getString(
                    R.string.headline_severe_wind_then,
                    gust,
                    severeArrival(context, next, t, units, locale, brief).replaceFirstChar { it.lowercase(locale) }
                )
            }
            return context.getString(
                if (headline.lasting) R.string.headline_severe_wind_until_at_least else R.string.headline_severe_wind_until,
                gust, t(headline.at)
            )
        }
        val what = context.getString(WeatherText.severe(headline.bucket, headline.word))
        return context.getString(
            if (headline.lasting) R.string.headline_severe_until_at_least else R.string.headline_severe_until,
            what, t(headline.at)
        )
    }

    /**
     * Wet now: when it stops, «La pioggia dovrebbe smettere verso le 18:00» (on the cards «Pioggia
     * fino alle 18:00 circa»); the rest of the day only of a window that reached midnight; where
     * the window ends when it did not, «Pioggia almeno fino alle 02:00» (13 dic 2026). When what
     * falls changes first, the change and then the end, «Neve dalle 17:00, fino alle 22:00 circa»,
     * under the hero's word for what falls now (13 dic 2026); the cards the change alone. When it stops
     * and comes back (26 dic 2026), the pause and the return: «Pausa verso le 10:00, poi ancora pioggia
     * dalle 15:00».
     */
    private fun wetNow(
        context: Context,
        headline: Headline.WetNow,
        t: (LocalDateTime) -> String,
        brief: Boolean,
        locale: Locale
    ): String {
        val falling = headline.falling
        val stopsAt = headline.stopsAt
        val atLeast = headline.atLeastUntil
        val turnsTo = headline.turnsTo
        val turnsAt = headline.turnsAt
        if (turnsTo != null && turnsAt != null) {
            val noun = context.getString(turnsTo.noun())
            return when {
                brief -> context.getString(R.string.headline_now_turns, noun, t(turnsAt))
                stopsAt != null -> context.getString(R.string.headline_now_turns_stopping, noun, t(turnsAt), t(stopsAt))
                atLeast != null -> context.getString(R.string.headline_now_turns_at_least, noun, t(turnsAt), t(atLeast))
                else -> context.getString(R.string.headline_now_turns, noun, t(turnsAt))
            }
        }
        val back = headline.returnsAt
        if (stopsAt != null && back != null) {
            val returns = headline.returnsAs ?: falling
            return context.getString(
                if (returns == falling && !brief) R.string.headline_pause else R.string.headline_pause_turns,
                t(stopsAt), context.getString(returns.noun()).replaceFirstChar { it.lowercase(locale) }, t(back)
            )
        }
        return when {
            stopsAt != null -> context.getString(
                if (brief) {
                    falling.pick(
                        R.string.headline_wet_now_stopping_brief,
                        R.string.headline_snow_now_stopping_brief,
                        R.string.headline_mixed_now_stopping_brief
                    )
                } else {
                    falling.pick(
                        R.string.headline_wet_now_stopping,
                        R.string.headline_snow_now_stopping,
                        R.string.headline_mixed_now_stopping
                    )
                },
                t(stopsAt)
            )
            atLeast != null -> context.getString(
                falling.pick(
                    R.string.headline_wet_now_at_least,
                    R.string.headline_snow_now_at_least,
                    R.string.headline_mixed_now_at_least
                ),
                t(atLeast)
            )
            else -> context.getString(
                if (brief) {
                    falling.pick(
                        R.string.headline_wet_now_brief,
                        R.string.headline_snow_now_brief,
                        R.string.headline_mixed_now_brief
                    )
                } else {
                    falling.pick(R.string.headline_wet_now, R.string.headline_snow_now, R.string.headline_mixed_now)
                }
            )
        }
    }

    /** When the fog comes, by the part of the day and the day (13 dic 2026). */
    @StringRes
    private fun fogWhen(fog: Headline.Fog): Int = when (DayPart.of(fog.at)) {
        DayPart.NIGHT -> R.string.headline_when_tonight
        DayPart.MORNING -> if (fog.tomorrow) R.string.headline_when_tomorrow_morning else R.string.headline_when_this_morning
        DayPart.AFTERNOON -> if (fog.tomorrow) R.string.headline_when_tomorrow_afternoon else R.string.headline_when_this_afternoon
        DayPart.EVENING -> R.string.headline_when_this_evening
    }

    /** What falls, as the name the sentence starts with (13 dic 2026). */
    @StringRes
    private fun Headline.Falling.noun(): Int =
        pick(R.string.headline_falling_rain, R.string.headline_falling_snow, R.string.headline_falling_mixed)

    /**
     * The ground frost on a card (committente, 10 dic 2026): «Sereno, brina stanotte», the sky's
     * word for now and then the frost, as a quiet morning's turn is said there; «Brina stanotte»
     * alone where the card prints the word on a line of its own ([Headline.Calm.nowCode] null,
     * the window's weather line). Until then the cards left the frost to the app's page, and a
     * frosty evening read «Sereno» and nothing else. Null when the quiet day has no frost.
     */
    private fun frostBrief(context: Context, headline: Headline.Calm, locale: Locale): String? {
        val frost = frostRes(headline) ?: return null
        val clause = context.getString(frost)
        val now = headline.nowCode ?: return clause
        return context.getString(
            R.string.headline_calm_pair,
            context.getString(WeatherText.condition(now)),
            clause.replaceFirstChar { it.lowercase(locale) }
        )
    }

    /** The quiet day's ground frost in words: this morning's or tonight's, and the frost of the
     * air when it freezes too (12 dic 2026), «Gelo stamattina», «Gelo stanotte». */
    @StringRes
    private fun frostRes(headline: Headline.Calm): Int? = when {
        headline.morningFrost && headline.airFreezes -> R.string.headline_calm_freeze_morning
        headline.morningFrost -> R.string.headline_calm_frost_morning
        headline.warmth is Headline.Calm.Warmth.Frost -> R.string.headline_calm_frost_tonight
        headline.warmth is Headline.Calm.Warmth.Freeze -> R.string.headline_calm_freeze_tonight
        else -> null
    }

    /** A turn of the sky alone, with nothing falling and no storm possible. */
    private val OpenDaySentence.Sentence.dry: Boolean get() = falls.isEmpty() && storm == null

    /**
     * «Possibile pioggia debole entro un'ora»; «Possibile neve moderata verso le 16:00»; «La pioggia
     * potrebbe smettere entro un'ora, poi riprendere»; «Pioggia moderata almeno fino alle 16:00».
     *
     * **A start is a possibility, as an end is** (14 dic 2026, the review of PR #230, the
     * committente): «entro un'ora» stood as a certainty at 66–68%, a share that counts the
     * sentence right when the onset the reports saw *may* fall inside the hour; counted on a
     * wet report seen inside the hour it is 48–59%, and in the Po valley 57–59% the first way
     * and 40–49% the second, with nothing falling in three hours 27–32% of the times
     * (`analyze_against_metar.py --nowcast-timing`, the «visto» columns). Under the two in three
     * where the reader lives, and the end, at 64%, already said «potrebbe». So «Possibile pioggia
     * debole entro un'ora», the register of «Possibile pioggia verso le…»; and no «almeno fino
     * alle…» after it, which gave a certain length to a rain that may not come. Rain already
     * falling keeps it («Pioggia moderata almeno fino alle 16:00»): that one is seen.
     *
     * Said to the hour, never to the minute (13 dic 2026, PLANNING, «Il piano della review della
     * frase: la chiusura»): measured on the archive's quarters against the airports' reports, the
     * first wet quarter is right within fifteen minutes 46% of the time and within thirty 58%,
     * under the two in three a time in minutes or half hours would need; within an hour 72%. So a
     * start under an hour away is «entro un'ora» (66–68% within the hour from now), one further
     * away the clock's hour nearest its quarter («verso le 16:00», 68% within an hour), and the
     * spell's length in minutes is not said. An end is weaker still (within an hour 64%; a
     * quarter of the times the rain was still falling three hours on), so a stop is a
     * possibility, «potrebbe smettere», by the same hour, and the return after it has no time.
     */
    internal fun nextRain(context: Context, headline: Headline.NextRain, t: (LocalDateTime) -> String): String {
        fun whenOf(minutes: Long?, at: LocalDateTime): String =
            if (minutes != null && minutes < SAY_THE_HOUR_FROM_MIN) context.getString(R.string.nowcast_when_within_hour)
            else context.getString(R.string.nowcast_when_at, t(nearestHour(at)))
        val change = headline.change
        val then = headline.then
        if (!headline.wetNow && change != null) {
            // A possibility, with no length (14 dic 2026). The noun goes inside the sentence in
            // Italian («Possibile pioggia debole…») and heads it in English («Light rain
            // possible…»): lowered here, and the sentence's first letter raised again.
            val locale = Locale.getDefault()
            return context.getString(
                R.string.nowcast_starts,
                context.getString(nounRes(headline.falling, headline.intensity)).replaceFirstChar { it.lowercase(locale) },
                whenOf(headline.changeInMinutes, change)
            ).replaceFirstChar { it.titlecase(locale) }
        }
        if (change == null) {
            return context.getString(
                R.string.nowcast_lasts,
                context.getString(nounRes(headline.falling, headline.intensity)),
                t(headline.until)
            )
        }
        val stops = context.getString(
            headline.falling.pick(R.string.nowcast_stops_rain, R.string.nowcast_stops_snow, R.string.nowcast_stops_mixed),
            whenOf(headline.changeInMinutes, change)
        )
        if (then == null) {
            // Past the two hours the umbrella's hours know the return (26 dic 2026).
            val back = headline.returnsAt ?: return stops
            return context.getString(R.string.nowcast_pair, stops, context.getString(R.string.nowcast_resumes_at, t(back)))
        }
        return context.getString(R.string.nowcast_pair, stops, context.getString(R.string.nowcast_resumes))
    }

    /** From this many minutes away, a turn is said by the clock's hour; nearer, «within the hour». */
    internal const val SAY_THE_HOUR_FROM_MIN = 60L

    /** The clock's hour nearest a quarter: 15:15 is 15:00, 15:30 and 15:45 are 16:00. */
    internal fun nearestHour(at: LocalDateTime): LocalDateTime =
        at.plusMinutes(30).truncatedTo(ChronoUnit.HOURS)

    @StringRes
    internal fun nounRes(falling: Headline.Falling, intensity: NowcastEngine.Intensity): Int {
        val light = NowcastEngine.Intensity.LIGHT
        val heavy = NowcastEngine.Intensity.HEAVY
        return when (falling) {
            Headline.Falling.RAIN -> when (intensity) {
                light -> R.string.nowcast_noun_rain_light
                heavy -> R.string.nowcast_noun_rain_heavy
                else -> R.string.nowcast_noun_rain_moderate
            }
            Headline.Falling.SNOW -> when (intensity) {
                light -> R.string.nowcast_noun_snow_light
                heavy -> R.string.nowcast_noun_snow_heavy
                else -> R.string.nowcast_noun_snow_moderate
            }
            Headline.Falling.MIXED -> when (intensity) {
                light -> R.string.nowcast_noun_mixed_light
                heavy -> R.string.nowcast_noun_mixed_heavy
                else -> R.string.nowcast_noun_mixed_moderate
            }
        }
    }

    /**
     * «Caldo: percepiti 41° verso le 13:00» ahead of it; in it, «Caldo fino alle 23:00, picco
     * 41° verso le 13:00», or without the peak once it has passed, or «Caldo per il resto
     * della giornata» when no hour of the next day drops under the bar. The brief register
     * keeps the hour and drops the peak clause, as the umbrella drops its clearing; ahead of the
     * heat it says «percepiti» with its number, or the hour alone without it ([numbers]).
     */
    private fun heat(
        context: Context,
        headline: Headline.Heat,
        t: (LocalDateTime) -> String,
        units: UnitSettings,
        locale: Locale,
        brief: Boolean,
        numbers: Boolean = true
    ): String {
        fun deg(c: Double) = Formats.temperature(c, units.temperature, locale)
        if (!headline.ongoing) {
            if (brief && !numbers) return context.getString(R.string.headline_heat_bare, t(headline.peakAt!!))
            return context.getString(
                if (brief) R.string.headline_heat_brief else R.string.headline_heat,
                deg(headline.peakC!!),
                t(headline.peakAt!!)
            )
        }
        val until = headline.until
        val peakAt = headline.peakAt
        return when {
            until == null -> context.getString(
                if (brief) R.string.headline_heat_all_day_brief else R.string.headline_heat_all_day
            )
            brief || peakAt == null -> context.getString(R.string.headline_heat_until, t(until))
            else -> context.getString(R.string.headline_heat_until_peak, t(until), deg(headline.peakC!!), t(peakAt))
        }
    }

    /** «Prossima pioggia domenica, massima 23° verso le 16:00»: the dry spell, then the
     * warmth ([highShown]: «più caldo verso le 16:00», where the high is printed beside it), either alone when the other is missing. On a morning that still changes the
     * turn in the spell's place (9 dic 2026): «Quasi sereno dal pomeriggio, massima 8° verso
     * le 13:00», in today's row's own words. On a frosty morning the frost first (10 and 12 dic
     * 2026), then the one half the engine kept: «Gelo stamattina, quasi sereno dal pomeriggio»,
     * «Brina stamattina, prossima pioggia domani», «Brina stamattina, massima 8° verso le 13:00». */
    private fun calm(
        context: Context,
        headline: Headline.Calm,
        t: (LocalDateTime) -> String,
        units: UnitSettings,
        locale: Locale,
        highShown: Boolean
    ): String? {
        val dry = when (val d = headline.dry) {
            // Else the turn, in the spell's place (9 dic 2026).
            null -> headline.turn?.takeUnless { headline.morningFrost }?.let { OpenDaySentenceText.of(context, it, rest = true) }
            is Headline.Calm.Dry.Until -> if (d.storm) nextStorm(context, d, locale) else context.getString(
                d.falling.pick(R.string.headline_next_rain, R.string.headline_next_snow, R.string.headline_next_mixed),
                whenNext(context, d, locale)
            )
            is Headline.Calm.Dry.Days ->
                context.resources.getQuantityString(R.plurals.headline_dry_days, d.days, d.days)
        }
        fun deg(c: Double) = Formats.temperature(c, units.temperature, locale)
        val warmth = when (val w = headline.warmth) {
            null -> null
            is Headline.Calm.Warmth.Peak -> when {
                w.vsYesterdayC == null -> if (highShown) {
                    context.getString(R.string.headline_peak_hour, t(w.at))
                } else {
                    context.getString(R.string.headline_peak, deg(w.tempC), t(w.at))
                }
                else -> context.getString(
                    if (w.vsYesterdayC > 0) R.string.headline_peak_warmer else R.string.headline_peak_cooler,
                    deg(w.tempC),
                    Formats.temperatureDifference(kotlin.math.abs(w.vsYesterdayC), units.temperature, locale)
                )
            }
            is Headline.Calm.Warmth.Tomorrow -> {
                // Two ends that print the same degree are no range (25 dic 2026).
                val low = deg(w.lowC)
                val high = deg(w.highC)
                if (low == high) context.getString(R.string.headline_tomorrow_flat, low)
                else context.getString(R.string.headline_tomorrow_range, low, high)
            }
            // The ground frost (19.3), in the evening's second half: «brina stanotte».
            is Headline.Calm.Warmth.Frost -> context.getString(R.string.headline_calm_frost_tonight)
            // An evening that already freezes (12 dic 2026): «gelo stanotte», in the same place.
            is Headline.Calm.Warmth.Freeze -> context.getString(R.string.headline_calm_freeze_tonight)
        }
        fun pair(first: String?, second: String?): String? = when {
            first != null && second != null -> context.getString(
                R.string.headline_calm_pair,
                first,
                second.replaceFirstChar { it.lowercase(locale) }
            )
            else -> first ?: second
        }
        // The morning's frost first, «Brina stamattina» or «Gelo stamattina» (10 and 12 dic 2026),
        // then the day's turn, the next rain or the peak, whichever the engine kept. The turn
        // without the sky's word for now, on every surface: the frost has said the morning.
        if (headline.morningFrost) {
            val turn = headline.turn?.let { OpenDaySentenceText.of(context, it.copy(sayNow = false), rest = true) }
            return pair(frostRes(headline)?.let(context::getString), turn ?: dry ?: warmth)
        }
        return pair(dry, warmth)
    }

    /** The sentence for what falls: rain, snow, or both (25 set 2026). */
    @StringRes
    internal fun Headline.Falling.pick(@StringRes rain: Int, @StringRes snow: Int, @StringRes mixed: Int): Int =
        when (this) {
            Headline.Falling.RAIN -> rain
            Headline.Falling.SNOW -> snow
            Headline.Falling.MIXED -> mixed
        }
}
