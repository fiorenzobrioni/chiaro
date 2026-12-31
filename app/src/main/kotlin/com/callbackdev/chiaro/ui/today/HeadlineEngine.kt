package com.callbackdev.chiaro.ui.today

import com.callbackdev.chiaro.domain.AlertEngine
import com.callbackdev.chiaro.domain.ConditionWord
import com.callbackdev.chiaro.domain.DayPart
import com.callbackdev.chiaro.domain.MorningFrost
import com.callbackdev.chiaro.domain.NowcastEngine
import com.callbackdev.chiaro.domain.PossibleStorm
import com.callbackdev.chiaro.domain.WeatherStateEngine
import com.callbackdev.chiaro.domain.WmoCode
import com.callbackdev.chiaro.domain.model.HourlyForecast
import com.callbackdev.chiaro.domain.model.WeatherReport
import com.callbackdev.chiaro.domain.sky.SkyAlmanac
import com.callbackdev.chiaro.domain.RadarReading
import com.callbackdev.chiaro.domain.warnings.AwarenessHazard
import com.callbackdev.chiaro.domain.warnings.PlaceAwareness
import com.callbackdev.chiaro.domain.warnings.PlaceWarnings
import com.callbackdev.chiaro.domain.warnings.UsAlert
import com.callbackdev.chiaro.domain.warnings.UsHazard
import com.callbackdev.chiaro.domain.warnings.WarningHazard
import com.callbackdev.chiaro.domain.warnings.WarningLevel
import com.callbackdev.chiaro.domain.zone
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

/**
 * What the line at the top of Today says, before it says it in any language. The
 * renderer turns each case into one localized sentence; **null is a real answer** —
 * a day with nothing to warn about gets no line, never a filler ("Enjoy your day!"
 * is the exact species of invention the screen must not commit).
 *
 * The line **anticipates** (committente, 9 set 2026): what is happening now is the hero
 * right above it, so a sentence that repeated the hero would be the screen saying the
 * same thing twice. It looks for the next thing worth knowing — rain later today or
 * tomorrow, frost by morning, fog on the way, a wind already strong enough to matter —
 * and says the first one it finds, in this order.
 */
sealed interface Headline {

    /**
     * An official warning at orange or red for the place (Fase 11). Step zero of the
     * ladder: an authority grading the day outranks anything the model says about it.
     *
     * Yellow deliberately never gets here. In an Italian autumn yellow is a frequent
     * state, and a sentence that says the same thing one day in three stops being read;
     * the banner under the hero carries yellow, where it is one line among the day's
     * facts rather than the day's headline.
     */
    data class Official(
        val level: WarningLevel,
        /** At [level], in the issuer's own order — the banner and the notification agree. */
        val hazards: List<WarningHazard>,
        /** Whether the day carrying [level] is the one the reader is in. */
        val today: Boolean
    ) : Headline

    /**
     * A severe hour ahead (the same table the notifier uses — one definition of
     * "severe" in the whole app). [gustKph] is the strongest gust of the run when the
     * hazard is the wind (14.7, 27 Oct 2026), the number «raffiche fino a» says; null for
     * every other bucket.
     *
     * [word] is the hour's own, and [WeatherText.severe] says it where it tells more than the
     * hazard's general name, in the notification too (25 dic 2026; the storm hour with no
     * measurable rain, «Temporali possibili verso le 15:00», since 13 dic: «Temporale» was a
     * certainty over an hour every other surface calls a possibility). Under way it is the run's
     * one word, and null where the run changes it: the general name is then true of all of it.
     *
     * [ongoing] (13 dic 2026) is the hazard the hero shows already, the `current` block's state
     * or gust: [at] is then when it ends, the first hour after the one under way that is not it,
     * «Temporale fino alle 16:00 circa»; with [lasting], no such hour inside the window, and
     * [at] is where the window ends, «Temporale almeno fino alle 02:00». Until then a storm under
     * way was said as one arriving, «Temporale verso le 15:00» while it thundered.
     *
     * [then] (14 dic 2026, the review of PR #230) is another hazard that takes over a gale under
     * way before its gusts ease: its arrival, said after the gusts, «Raffiche fino a 95 km/h,
     * temporale verso le 16:00». The gale is the gust's, whatever the hour's code: until then its
     * run ended at the first hour of another bucket, and a storm hour with gusts of 95 read
     * «Raffiche fino a 85 km/h, in calo verso le 16:00», a calm that was a storm, with the lower
     * peak. Only the gale carries it: the hero has no wind on it, so the gusts under way are
     * still the sentence's to say. Under any other hazard the hero's word says what is under
     * way, and the one that takes its place is said as the arrival it is ([ongoing] false).
     */
    data class Severe(
        val bucket: AlertEngine.SevereBucket,
        val at: LocalDateTime,
        val gustKph: Double? = null,
        val word: ConditionWord? = null,
        val ongoing: Boolean = false,
        val lasting: Boolean = false,
        val then: Severe? = null
    ) : Headline

    /**
     * An orange or a red of the Aeronautica Militare for the place's region (20.3, 4 dic
     * 2026). Not step zero: it comes **after the place's own severe hour**. The alert above
     * is an authority grading the place's zone; this is one grading a whole region, and
     * where the forecast for the place itself has a severe hour, that hour is the more exact
     * thing to say and the level stays on its row, in its colour. With no such hour it is
     * the day's largest fact and leads, [region] first, because the sentence is otherwise
     * read as the place's.
     *
     * Yellow never gets here, for the reason it does not for the alert, and more so: a
     * yellow for fog over a region is on most days of a winter in the plain.
     */
    data class Awareness(
        val level: WarningLevel,
        /** At [level], in the order the row says them. */
        val hazards: List<AwarenessHazard>,
        val region: String,
        /** Whether the level is on or starts in the day the reader is in; else tomorrow. */
        val today: Boolean
    ) : Headline

    /**
     * The National Weather Service's warning or watch for a place in the United States (27 dic
     * 2026): the [Official] of there, on the same rung. An advisory stays on its card, as a yellow.
     */
    data class UsOfficial(val alerts: List<UsAlert>, val today: Boolean) : Headline

    /**
     * It rains, the radar says so and the forecast of this hour does not have it (27 dic 2026): the
     * fact alone. When it stops nobody can say, least of all the model that did not see it begin.
     */
    data class RadarRain(val falling: Falling) : Headline

    /**
     * The same rain where no radar speaks (31 dic 2026): more than half of the models have it and the place's own
     * does not. A possibility, which is what it is: there one time in two, and nobody has seen it.
     */
    data class VotedRain(val falling: Falling) : Headline

    /**
     * The next two hours, a quarter of an hour at a time (17 ott 2026): rain about to start,
     * to stop, or to hold, where the app has a 15-minute forecast it stands behind
     * ([com.callbackdev.chiaro.domain.NowcastCoverage]). It takes the place of [WetNow] and
     * [WetSoon] there, never of a warning or of a severe hour: the sentence and the section
     * under it read the same quarters, so the two cannot disagree about the next hour.
     *
     * [change] is when it starts (dry now) or stops (wet now), null when it does not stop
     * inside the window; [then] is the turn after it — the stop after a start, the return
     * after a stop — when the window has one. The minutes are counted from the reading's
     * own now; the words say them to the hour, never to the minute («entro un'ora», «verso le
     * 16:00»: measured, `HeadlineText.nextRain`).
     */
    data class NextRain(
        val falling: Falling,
        val intensity: NowcastEngine.Intensity,
        val wetNow: Boolean,
        val change: LocalDateTime?,
        val changeInMinutes: Long?,
        val then: LocalDateTime?,
        val thenInMinutes: Long?,
        /** Where the window ends: «until at least 16:07». */
        val until: LocalDateTime,
        /** The umbrella's next hour past the window, for a rain that stops inside it (26 dic 2026,
         * [WetNow.returnsAt]): «… potrebbe smettere entro un'ora, poi riprendere verso le 15:00». */
        val returnsAt: LocalDateTime? = null
    ) : Headline

    /**
     * Already wet: when it should stop, or the honest "not today".
     *
     * «Per il resto della giornata» ([stopsAt] and [atLeastUntil] both null) is said only of a
     * window that reaches the end of the day (13 dic 2026): the stop is looked for up to
     * midnight, or twelve hours when that is further, and a window that ends tomorrow with
     * the rain still falling says where it ends, [atLeastUntil], «Pioggia almeno fino alle
     * 02:00». Until then «per il resto della giornata» meant «no stop in twelve hours», and at
     * 03:00 it was said of a rain that stopped at 16:00.
     *
     * [turnsTo] (13 dic 2026) is what falls from [turnsAt] when it changes before it stops, the
     * rain that becomes snow as the air cools: «Neve dalle 17:00, fino alle 22:00 circa» under a
     * hero that says «Pioggia». Until then the stop was looked for as the first hour with
     * nothing falling, snow being something, and the sentence said «La pioggia dovrebbe
     * smettere verso le 22:00» of five hours of snow.
     *
     * [returnsAt] (26 dic 2026, the review of the icon and the sentences) is the umbrella's next
     * hour after [stopsAt], still today, and [returnsAs] what falls then: «Pausa verso le
     * 10:00, poi ancora pioggia dalle 15:00». Until then the sentence said the end alone, and on
     * the archives' mornings that began wet, 35 of the 223 that stopped had another umbrella hour the
     * same day, seen by the airport on 30: a reader who believed it left without one.
     */
    data class WetNow(
        val stopsAt: LocalDateTime?,
        val falling: Falling,
        val atLeastUntil: LocalDateTime? = null,
        val turnsTo: Falling? = null,
        val turnsAt: LocalDateTime? = null,
        val returnsAt: LocalDateTime? = null,
        val returnsAs: Falling? = null
    ) : Headline

    /** Dry now, likely wet later today: the umbrella sentence. [clearsAt] is the first
     * hour it stops (13 dic 2026: nothing falls and the chance is under half, as for the rain
     * under way; until then the chance alone, and «schiarisce dopo le…» could fall on an hour
     * the strip still draws wet and promised a sky the rain's end is not). [turnsTo] is what
     * falls from [turnsAt] when it changes inside the spell (13 dic 2026, as [WetNow]'s):
     * «Ombrello verso le 14:00, poi neve dalle 18:00», in the clearing's place. [storm] (13 dic
     * 2026) is the day's possible storm in the part of the day the umbrella's hour is in: «Ombrello
     * verso le 15:00, possibile qualche temporale», first of the second clauses, because the
     * lightning, the hail and the squall are the more dangerous half of that afternoon, and until
     * then the umbrella's rung, above the storm's, left them unsaid. [returnsAt] (26 dic 2026) is the
     * umbrella's next hour once the spell has cleared, as [WetNow]'s: «Ombrello verso le 08:00 e
     * ancora verso le 19:00», where «fino alle 10:00 circa» closed a day that had not finished. */
    data class WetSoon(
        val at: LocalDateTime,
        val pct: Int,
        val falling: Falling,
        val clearsAt: LocalDateTime?,
        val turnsTo: Falling? = null,
        val turnsAt: LocalDateTime? = null,
        val storm: Boolean = false,
        val returnsAt: LocalDateTime? = null
    ) : Headline

    /**
     * A danger past the twelve hours [Severe] reads (26 dic 2026, the committente, after the review of
     * the icon and the sentences): this evening's read at breakfast, tonight's, or tomorrow's. By the
     * part of the day, never by the hour: «Domani possibile temporale nel pomeriggio». Until then a
     * tomorrow whose icon was a storm was «Domani ombrello nel pomeriggio» or «Prossima pioggia
     * domani», or nothing under a hot evening: on the archives, 151 of the 199 evenings before such a
     * day did not name it.
     *
     * The same table as every «Maltempo» ([AlertEngine.severeBucket]), the gale included, and the
     * heaviest of the day, the one its icon draws ([WmoCode.severity]; the gale, which has no icon,
     * after the others). [parts] are the parts of the day with that danger; the night's only when
     * the day from six on has none ([tonight]).
     */
    data class DangerAhead(
        val bucket: AlertEngine.SevereBucket,
        val word: ConditionWord?,
        val parts: List<DayPart>,
        val tomorrow: Boolean,
        val gustKph: Double? = null
    ) : Headline {
        val tonight: Boolean get() = tomorrow && parts == listOf(DayPart.NIGHT)
    }

    /**
     * A thunderstorm possible later today though no hour of it is a storm (Fase 17.5, 19 nov
     * 2026): the parts of today still ahead in which the air could carry one
     * ([com.callbackdev.chiaro.domain.PossibleStorm.ahead]). «Possibile qualche temporale nel
     * pomeriggio»: a possibility, right about one day in two, never a hazard — a storm the
     * provider names is [Severe] and comes first.
     */
    data class StormPossible(val parts: List<DayPart>) : Headline

    /**
     * Heat today (14.6, 27 Oct 2026; 35 °C since 26 dic 2026): the feels-like reaches [HeadlineEngine.HEAT_FEELS_C]
     * in an hour of today. Ahead of it, the day's peak and its hour («Caldo: percepiti 41°
     * verso le 13:00»); in it already ([ongoing], the hero's own feels-like over the bar),
     * when it lets up — [until], the first hour under the bar, null when none of the next
     * day does — and the peak when it is still to come. The hero shows the feels-like of
     * now; the sentence, as always, says what comes next.
     */
    data class Heat(
        val ongoing: Boolean,
        val peakC: Double?,
        val peakAt: LocalDateTime?,
        val until: LocalDateTime?
    ) : Headline

    /** Nothing hot left today, hot tomorrow: tomorrow's peak feels-like and its hour. */
    data class HeatTomorrow(val peakC: Double, val peakAt: LocalDateTime) : Headline

    /**
     * A night's frost: its coldest hour at or under zero while it is not freezing now.
     * Anticipation only — a freezing afternoon is already the hero's number. A freezing morning
     * is the quiet sentence's since 12 dic 2026, «Gelo stamattina» ([Calm.airFreezes]): the
     * number alone left the coldest mornings the only frosty ones the page did not name.
     *
     * Which night is the day's peak's to say (committente, 9 dic 2026; [HeadlineEngine.nightAhead]):
     * until the peak, and midday, the night the reader is in, up to mid-morning; past both the
     * night ahead, up to tomorrow's mid-morning, which is [tonight] when its coldest hour comes
     * by the hour after the dawn, the night the hero's own line counts (10 dic 2026; a low a front
     * brings at nine is said by its hour alone). Until that day the window ran from any hour to
     * tomorrow at ten, and at 07:54 in Cavenago the sentence said «Gelo verso le 05:00» of the
     * next night, 21 hours away, over the morning's own news and with no word for its day.
     *
     * [at] is the coldest hour, for the ladder's order with the fog; **the sentence no longer
     * says it** (13 dic 2026, the committente): a day ahead, the hour of a frosty night's low is
     * right within one 26% of the time in the Po valley, 30% in all, and at the hour said the
     * airport was within 1 °C of its low 50% of the time there (`analyze_against_metar.py
     * --sentence-plan`, part 7). From 10 dic 2026 it was said as the low's hour, «più intenso
     * verso le…», «minima… verso le…», where «Gelo verso le 06:00» had read as a start. Now:
     * «Gelo stanotte, minima −2°», «Gelo domattina, minima −1°», and in the night the reader is
     * in «Gelo stamattina». [lowShown] is the hero printing that low already, from sunset
     * («Stanotte −2°», [Tonight]): the sentence then says «Gelo stanotte» alone.
     *
     * [tomorrowMorning] is the night ahead's low past the hour after its dawn, a front's (10 dic
     * 2026): «Gelo domattina, minima −1°». It is not the night's, so not «stanotte»; its low is
     * never the hero's «Stanotte», which stops before it, so it is always said. Neither flag is
     * the night the reader is in: «Gelo stamattina».
     */
    data class Frost(
        val at: LocalDateTime,
        val minC: Double,
        val tonight: Boolean = false,
        val lowShown: Boolean = false,
        val tomorrowMorning: Boolean = false
    ) : Headline


    /**
     * Fog on the way inside twelve hours, while it is not foggy now, **said by the part of the day**
     * since 13 dic 2026 («Nebbia in serata», «Nebbia stanotte», «Nebbia domattina»): measured on
     * the archive, the optimistic bound, when the fog comes the hour within one is right 38% of the
     * time in the Po valley and the part 65%, and half the fogs said never come (PLANNING, «Il piano
     * della review della frase: la sessione sul runner»). [at] stays the hour, for the ladder's
     * order with the frost. [freezing] (12 dic 2026) is
     * that fog at 0 °C or under, the state engine's freezing fog: «Nebbia gelata verso le 23:00».
     * Since that day a fog that comes before the air starts to freeze is said before the night's
     * frost, and a freezing fog keeps the frost in the sentence in the words the hour wears.
     */
    data class Fog(
        val at: LocalDateTime,
        val freezing: Boolean = false,
        /** [at] is on the day after the one the sentence is read on (13 dic 2026): «domattina». */
        val tomorrow: Boolean = false
    ) : Headline

    /** The wind is strong enough to be the day's fact: the hero has no wind on it.
     * [at] null is now; otherwise the first hour of today (or of the next six) that
     * reaches it, which the rows can say since they carry the wind (24 set 2026).
     *
     * Since 13 dic 2026 (the review of the day's sentence) the numbers are the run's strongest,
     * the consecutive hours over the bar from now or from [at], as the gale's are: «fino a» named
     * the first hour's, the weakest of a wind that rises. And [strong] says whether the steady
     * wind reaches the bar: when only the gusts do, the sentence says «Raffiche fino a…», where
     * «Vento forte» named a wind the hours do not have. */
    data class Wind(
        val speedKph: Double,
        val gustKph: Double,
        val at: LocalDateTime? = null,
        val strong: Boolean = speedKph >= HeadlineEngine.WIND_STRONG_KPH
    ) : Headline

    /**
     * A few drops, or flakes, at the umbrella's chance (26 dic 2026, the committente;
     * [AlertEngine.isFewDrops]): «Qualche goccia verso le 19:00», «Domani qualche goccia nel
     * pomeriggio», the words the week's rows have for such a spell. Until then it was «Ombrello», on
     * one sentence in six of those that said it. Low on the ladder, with the rain that is only
     * possible: a fog, a frost, tomorrow's storm or the heat say more.
     */
    data class FewDrops(val at: LocalDateTime, val falling: Falling, val tomorrow: Boolean = false) : Headline {
        val tonight: Boolean get() = tomorrow && DayPart.of(at) == DayPart.NIGHT
    }

    /** Rain possible today: the chance is at least half but under the umbrella bar. */
    data class WetMaybe(val at: LocalDateTime, val pct: Int, val falling: Falling) : Headline

    /**
     * Dry today, likely wet tomorrow: the first hour tomorrow over the umbrella bar.
     *
     * Said by the part of the day since 13 dic 2026 (the review of the day's sentence): «Domani
     * ombrello nel pomeriggio». The hour of a wet run is right 65% of the time a day ahead
     * against the METARs of 26 airports, under the two thirds the week's rows were held to, and
     * the part 78% (archivio 10, «La frase del giorno aperto»); the hero said «Domani ombrello
     * dalle 15:00» of a day whose row says «pioggia nel pomeriggio». An hour of the night ahead,
     * before six, is tonight's and keeps its hour, as today's umbrella keeps it: «Stanotte
     * ombrello dalle 03:00», where «Domani ombrello dalle 03:00» was said at seven in the evening.
     */
    data class WetTomorrow(val at: LocalDateTime, val pct: Int, val falling: Falling) : Headline {
        /** The hour is in the night ahead (before six), and the sentence says «stanotte». */
        val tonight: Boolean get() = DayPart.of(at) == DayPart.NIGHT
    }

    /**
     * A day with nothing to warn about (committente, 12 ott 2026). Until then such a day
     * had no sentence, and on most days the hero was «20° Coperto» and nothing else: the
     * number every other app prints, with the one line this screen exists for left empty.
     * This is not a filler — "Enjoy your day!" is still the exact species of invention the
     * screen must not commit — but the two facts a quiet day is still worth planning by:
     * when the dry spell ends ([dry]) and when it will be warmest ([warmth]). Either may be
     * missing; [HeadlineEngine.calm] answers null when both are.
     *
     * [turn] (committente, 9 dic 2026) is the rest of today in the words of today's row of the
     * week, said on a morning whose day still changes («Quasi sereno dal pomeriggio, massima 8°
     * verso le 13:00»), in [dry]'s place: in the morning the reader plans today, and the dry
     * spell is the week's fact, back past the day's peak. Null on a day that holds one sky.
     * It leaves unsaid the sky the hero's word says; [sayingNow] is the form for a surface with
     * no such word, which says it first.
     *
     * [morningFrost] (committente, 10 dic 2026) is the ground frost of the night the reader is
     * in, from midnight to its last frosty hour: the sentence's first half. Until then the
     * morning never said it: the peak ahead kept the frost's place ([Warmth.Frost]), on 78
     * frosty winter mornings out of 78 in Insubria at 06:30. «Stamattina» and never «adesso»:
     * the rule is measured on the morning, and hour by hour it holds three times in four there,
     * once in two on the Swiss plateau.
     *
     * [airFreezes] (committente, 12 dic 2026) is that morning with the air itself at 0 °C or
     * less, now or in an hour left of it: «Gelo stamattina» where an air over zero says «Brina
     * stamattina». By the time the quiet sentence is asked it is now: a later hour is the
     * ladder's «Gelo, più intenso verso le…», which comes first. «Now» is the hero's own
     * number, the `current` block, for the ladder and the sentence alike, never the row of
     * the hour (12 dic 2026, the review of PR #226): the two part around zero, and the
     * sentence must not say «Gelo» under a hero at 1°. Until then such a morning said neither:
     * the ladder's frost is a forecast and falls silent once the hour freezes («the hero's
     * number says it»), and the quiet sentence
     * took the ground frost only under an air over zero. So the coldest mornings, the ones the
     * evening had said «Gelo stanotte» of, were the only frosty ones the page did not name
     * (Cavenago, 12 dic 2026: −2° and frost on the grass and the cars, «Sereno dal pomeriggio»
     * under the hero). Counted on the frost archive at 07:30 in winter: said on 13% of the
     * mornings in Insubria, 19% in the valleys, 35% on the Swiss plateau, and right — the grass
     * at 0 °C or less in an hour left of the morning — 96 to 98 times in a hundred.
     *
     * The second half of a frosty morning (12 dic 2026, changing the choice of 10 dic 2026 for
     * a day of one sky) is what nothing above the sentence says: how the day changes ([turn]),
     * «Brina stamattina, quasi sereno dal pomeriggio»; else the next rain or snow ([dry], only a
     * [Dry.Until]), «Gelo stamattina, prossima pioggia domani»; else the peak ([warmth]),
     * «Brina stamattina, massima 8° verso le 13:00». The hero prints the high above the
     * sentence, so the peak is the half the frost can take without the page losing a fact; the
     * frost never takes the place of tomorrow's rain.
     *
     * [nowCode] is the sky's state for now where the surface prints no word for it ([sayingNow]):
     * a card says the frost after it, «Sereno, brina stanotte» (10 dic 2026).
     */
    data class Calm(
        val dry: Dry?,
        val warmth: Warmth?,
        val turn: OpenDaySentence.Sentence? = null,
        val morningFrost: Boolean = false,
        val nowCode: Int? = null,
        val airFreezes: Boolean = false
    ) : Headline {

        /** This sentence where the sky's word for now is not printed beside it (9 dic 2026): a
         * card with no line for the sky, the morning summary. «Velato, nuvoloso in serata»; and
         * since 10 dic 2026 the frost on a card, «Sereno, brina stanotte», after [nowCode]'s word. */
        fun sayingNow(nowCode: Int): Calm = copy(turn = turn?.copy(sayNow = true), nowCode = nowCode)

        sealed interface Dry {
            /** The first later day with something falling, [daysAhead] from today; [storm] when its
             * icon is a thunderstorm (26 dic 2026), «Possibili temporali giovedì» for «Prossima
             * pioggia giovedì». */
            data class Until(
                val date: LocalDate,
                val daysAhead: Int,
                val falling: Falling,
                val storm: Boolean = false
            ) : Dry

            /** Nothing falls on any of the [days] the forecast covers, today included. */
            data class Days(val days: Int) : Dry
        }

        sealed interface Warmth {
            /**
             * Today's warmest hour, still ahead and clearly warmer than now. [vsYesterdayC]
             * is today's high against yesterday's, when the history has yesterday and the
             * two are [HeadlineEngine.CALM_YESTERDAY_MIN_C] or more apart (13 ott 2026):
             * «4° più di ieri» is what a reader dresses by, and it takes the hour's place.
             */
            data class Peak(val at: LocalDateTime, val tempC: Double, val vsYesterdayC: Double? = null) : Warmth

            /** Past today's peak: tomorrow's range is the next thing to dress for. */
            data class Tomorrow(val lowC: Double, val highC: Double) : Warmth

            /**
             * Past today's peak, on a night whose ground freezes under an air that stays over
             * zero (Fase 19.3, committente, 2 dic 2026; [com.callbackdev.chiaro.domain.MorningFrost]):
             * «brina stanotte» in [Tomorrow]'s place, which only repeats the week's first row
             * under it. No hour: the rule is measured on the night, and the ground often
             * freezes right after sunset, an hour that reads oddly and helps nobody. And no
             * «brina adesso» for a frost already on the ground (committente, 10 dic 2026; it
             * was the form of 2 dic 2026): hour by hour the grass was at zero or less 61 to 76
             * times in a hundred in Insubria, 39 to 51 on the Swiss plateau, and «stanotte» is
             * the night the rule is measured on.
             */
            data object Frost : Warmth

            /**
             * From sunset, on an evening that already freezes — the hero's own number at 0 °C or
             * under — and a night whose air freezes too (committente, 12 dic 2026):
             * «gelo stanotte», in [Frost]'s place and with its rules. The ladder's «Gelo
             * stanotte» is a forecast and falls silent once the air freezes now («the hero's
             * number says it»), so the coldest evenings were the only frosty ones the sentence
             * and the cards did not name (Cavenago, 12 dic 2026: «Gelo domattina, minima −1°
             * verso le 09:00» until 20:30, then «Prossima pioggia giovedì» and «Sereno» from
             * 21:30, under air at 0°). A half of the quiet sentence, not a rung: the fog, the
             * wind and tomorrow's umbrella keep their place, and in a cold spell it never
             * takes the line from them. No number and no hour: from sunset the hero prints the
             * night's low already, and what a reader does with it is the same at every hour.
             * Counted on the frost archive at 20:30 in winter: at most 5% of the evenings in
             * Insubria, 13% in the valleys, 21% on the Swiss plateau, the night's air observed
             * at 0 °C or under on 96 to 100 of a hundred of them. Said only when an hour of the
             * night after this one freezes too: an evening at −0.3° that a front takes over
             * zero is no frosty night. Not before sunset (the review of PR #227): a freezing
             * afternoon, an ice day in a valley, is the hero's number, and tomorrow's range keeps
             * the second half, the one line that says how cold the night goes and whether
             * tomorrow thaws; from sunset the hero prints it. Counted on the archive, such an
             * afternoon is no day in Insubria and one winter day in twelve in the valleys.
             */
            data object Freeze : Warmth
        }
    }

    /**
     * What the sentence says is falling (25 set 2026). It was a snow-or-rain Boolean until
     * the state engine started writing rain and snow together (68/69): the icon, the word
     * and the chart's caption said both while the sentence said rain.
     */
    enum class Falling {
        RAIN, SNOW, MIXED;

        companion object {
            fun of(wmoCode: Int): Falling = when {
                WmoCode.of(wmoCode)?.phase == WmoCode.Phase.MIXED -> MIXED
                WmoCode.isSnow(wmoCode) -> SNOW
                else -> RAIN
            }

            fun of(falling: NowcastEngine.Falling): Falling = when (falling) {
                NowcastEngine.Falling.RAIN -> RAIN
                NowcastEngine.Falling.SNOW -> SNOW
                NowcastEngine.Falling.MIXED -> MIXED
            }
        }
    }
}

/**
 * The sentence at the top of Today (VISION §3.3.2), computed and testable with no
 * Android in sight. The rain thresholds are [AlertEngine]'s own: the sentence and the
 * notification must never disagree about what counts as "rain coming".
 *
 * Input contract: [report] is already trimmed by `WeatherRecency`, so `hourly[0]` is
 * the hour we are in.
 *
 * The ladder, first match wins:
 *
 * 0. an official warning at **orange or red** for the place **today** (Fase 11) — an
 *    authority grading the day outranks a model's reading of it;
 * 1. a severe hour inside [AlertEngine.SEVERE_LOOKAHEAD_HOURS] — a gale among them since
 *    14.7 (27 Oct 2026), at the place's own bar; under way already, when it ends (13 dic 2026);
 * 1a. the region's orange or red today (20.3), then **tomorrow's** official orange or red and
 *    the region's tomorrow (13 dic 2026: until then tomorrow's warning came first, and on a day
 *    with a storm at four the sentence said tomorrow and left today's storm unsaid);
 * 1b. where the quarters are read ([Headline.NextRain], 17 ott 2026): what falls in the next
 *    two hours, a quarter at a time — it starts, stops, or holds;
 * 2. wet now — when it stops;
 * 3. rain likely later **today** (or inside six hours, past midnight) — the umbrella;
 * 3a. a danger later **today**, past the twelve hours of step 1 ([Headline.DangerAhead], 26 dic 2026),
 *    unless an umbrella comes before it; then a thunderstorm **possible** later today (Fase 17.5, 19
 *    nov 2026): the day's possible storm, in the parts still ahead — after the umbrella, which names
 *    the hour rain comes;
 * 4. frost: the night the reader is in, up to mid-morning, and once the day is behind the night
 *    ahead, up to tomorrow's mid-morning;
 * 5. fog inside twelve hours, «Nebbia gelata» at 0 °C or under. Since 12 dic 2026 the two are
 *    one rung, what comes first first: a fog that comes by the hour the air starts to freeze is
 *    said before the frost, and a freezing fog, which says the frost too, by the night's coldest
 *    hour (the review of frost and ground frost: in the Po valley the evening's frost covered fog
 *    on one frosty evening in five, seen two times in three; PLANNING, «Il gelo dopo la nebbia»);
 *    a fog that comes later leaves the frost the line. The same for the morning's frost of the
 *    quiet sentence, «Gelo stamattina», which is no rung: before ten, with the hero at 0 °C or
 *    under, only a freezing fog of this same morning comes before it (12 dic 2026);
 * 5a. a danger **tomorrow**, once the day is behind (26 dic 2026): after a fog on tonight's way,
 *    which is met first, and before the frost, which the hero's «Stanotte» and tomorrow's row say too;
 * 5b. heat today (14.6, 27 Oct 2026): a feels-like of 35 °C ahead, or under way. After every danger
 *    since 26 dic 2026: it stood above the fog, and in the evening it kept the line from tomorrow's
 *    storm (44 evenings of the archives' summer, the storm heard on 32);
 * 6. a strong wind now, or later today (24 set 2026, when the rows gained the wind);
 * 7. **a few drops** today (26 dic 2026), then rain **possible** today — at least half, under the
 *    umbrella bar;
 * 8. rain likely **tomorrow**, once the day is behind;
 * 9. heat **tomorrow** (14.6), then a few drops tomorrow, once the day is behind.
 *
 * **The day's peak divides the sentence** (committente, 9 dic 2026; [dayAhead]): until it the
 * sentence is about today, past it about tonight and tomorrow — the switch the quiet sentence
 * and the ground frost already turned on, now the whole ladder's. In the morning a reader plans
 * the day, and tomorrow's frost, umbrella or heat, 20 hours and more away, took the line from
 * what today still does. They are said from the peak, in winter around one or two in the
 * afternoon, in time for the evening's plans, and never before midday ([nightAhead], the
 * review of the same day): a day that cools from midnight or never warms has its peak behind
 * from the start, and «stanotte» at 00:30 or at breakfast read as the wrong night. A morning
 * with nothing for today says tomorrow's rain anyway, in the quiet sentence («Prossima pioggia
 * domani»).
 *
 * The ground frost of a night whose air stays over zero (Fase 19.3) is no rung: it is the
 * second half of the quiet day's sentence in the evening ([calm], [Headline.Calm.Warmth.Frost]),
 * and since 10 dic 2026 its first half in the morning the frost is on ([Headline.Calm.morningFrost]).
 * A morning whose hour already freezes is no rung either (12 dic 2026): the frost rung falls
 * silent, and the quiet sentence says «Gelo stamattina» ([Headline.Calm.airFreezes]).
 *
 * Until 9 set 2026 the ladder stopped at step 3 and step 3 looked six hours out, so a
 * dry morning before a wet evening, a dry day before a wet tomorrow, a 60% afternoon
 * and a frosty night all said nothing (committente, from a device: «il widget non la
 * indica»). Silence is still the answer for a day with none of these; it is no longer
 * the answer for a day whose news is eight hours away.
 */
object HeadlineEngine {

    /** Under half, the sky has stopped promising rain: the "clear after that" bar, and
     * — read the other way — the floor of "rain possible". Internal since the evening
     * summary reads it too (21 set 2026): the app holds two bars for rain, the umbrella
     * one and this one, and a notification inventing a third would be a third opinion
     * on the same sky. */
    internal const val CLEAR_BELOW_PCT = 50

    /** How far past its trigger a sentence keeps looking for the turn it promises. */
    private const val TURN_LOOKAHEAD_HOURS = 12L

    /** Frost is at or under zero, like the drift strip's mark: a marker that fires at
     * +2 °C is one the reader learns to distrust. */
    private const val FROST_C = 0.0

    /** A night ends here, local time: its coldest hour is before it, and past it the sun
     * has had its say. The night `tools/analyze_frost.py` measures ends here too. */
    private val FROST_UNTIL = LocalTime.of(10, 0)

    /** The sentence speaks of tonight and tomorrow from here at the earliest ([nightAhead]):
     * before it the reader is planning the day, whatever the thermometer does. */
    private val LATER_FROM = LocalTime.NOON

    private const val FOG_LOOKAHEAD_HOURS = 12L

    /**
     * Heat is a feels-like of 35 °C, the notification's own bar ([AlertEngine.HEAT_FEELS_C]), since 26
     * dic 2026 (the committente). It was 32, DWD's first level of heat warning, on the word that a
     * page may say a hot afternoon where only a dangerous one rings. Counted on the archives' summer
     * at 13 Italian airports, the sentence was the heat's on 57 mornings in a hundred, and on 84 of a
     * hundred of those it had been the day before: the reason a yellow alert never takes the line. At
     * 35 it is 27 in a hundred. (Counted on a feels-like rebuilt from air, humidity and wind, without
     * the sun: the share is an order of size.) The hero prints the feels-like at any heat. Internal
     * because the summaries' heat lines read it too.
     *
     * **What the number is not** (13 dic 2026, the review of the day's sentence): DWD's levels are on
     * its own perceived temperature, the Klima-Michel model's, and the rows carry Open-Meteo's
     * `apparent_temperature`, another index (air, humidity, wind and the sun's radiation). No Italian
     * or European index is published per city as an open feed; a bar of the app's own would be
     * measured on the summer archives against an index rebuilt from the METARs (`PLANNING.md`, «La
     * frase del giorno dopo la review», step 11d).
     */
    internal const val HEAT_FEELS_C = AlertEngine.HEAT_FEELS_C

    /** How far an ongoing heat looks for the hour it lets up: tonight, at the most. */
    private const val HEAT_UNTIL_LOOKAHEAD_HOURS = 24L

    /** The "hold on to your hat" band of the wind tile's own scale, and the gust that
     * matters on its own whatever the steady wind is doing. */
    internal const val WIND_STRONG_KPH = 39.0
    private const val GUST_STRONG_KPH = 60.0

    /** The calm sentence's dry spell is said from three days of forecast: fewer is the
     * forecast running out, not a spell. */
    internal const val CALM_MIN_DRY_DAYS = 3

    /** Today's peak is news from a degree above now: the figures are whole degrees, and
     * a peak that prints as the hero's own number says nothing. */
    internal const val CALM_PEAK_MARGIN_C = 1.0

    /** Today against yesterday is news from three degrees: under it a body barely tells
     * the two days apart, and the sentence would say it most days of the year. */
    internal const val CALM_YESTERDAY_MIN_C = 3.0

    /** Two hours within half a degree of each other print as one whole number. */
    private const val PEAK_SAME_PRINT_C = 0.5

    /**
     * [warnings] is what the official-warnings step last wrote for this place, or null
     * where there is nothing (abroad, no bulletin, a bulletin whose days are over). It
     * is a parameter with a default so the widgets that call this can pick it up one
     * step at a time; the ladder below is the same either way.
     */
    fun headline(
        report: WeatherReport,
        now: LocalDateTime,
        warnings: PlaceWarnings? = null,
        /**
         * Today's reading of the quarters ([nextRain]), or null — the widgets pass none: a
         * card repainted once an hour cannot say «entro un'ora».
         */
        nextRain: Headline.NextRain? = null,
        /**
         * The Aeronautica Militare's levels for the place's region, or null: abroad, never
         * read, nothing ahead. The widgets pass none until their own step of the phase.
         */
        awareness: PlaceAwareness? = null,
        /**
         * Tonight's low as the hero prints it from sunset ([Tonight]), null while it prints the
         * day's: a frost whose low is that same number does not say it twice (9 dic 2026).
         */
        tonightLowC: Double? = null,
        /** The National Weather Service's alerts still ahead at the place (27 dic 2026). */
        usAlerts: List<UsAlert> = emptyList()
    ): Headline? {
        // Today's warning first; tomorrow's after today's severe hour and the region's today
        // (13 dic 2026): a storm at four is the more exact thing to say this morning, and the
        // warning of tomorrow keeps its banner, its notification and the evening.
        val official = official(warnings, now)
        if (official?.today == true) return official
        val usOfficial = usOfficial(usAlerts, now, report.zone())
        if (usOfficial?.today == true) return usOfficial

        val hours = report.hourly
        if (hours.isEmpty()) return official ?: usOfficial
        // The hero's block read in an earlier hour (13 dic 2026): a cache between two fetches, a
        // card between two syncs. The hour under way is then still a forecast, as every hour
        // after the block is, and the rungs read it with them; from an hour on the forecast for
        // now replaces the block ([com.callbackdev.chiaro.domain.CurrentEstimate]) and the hour
        // is the hero's again. Until then the hour boundary moved the sentence on its own:
        // «Ombrello verso le 14:00» became «verso le 15:00» at 14:01, the rain of 14:00 unsaid.
        val afterBlock = afterBlock(report)
        val ahead = if (afterBlock.size == hours.size) hours else hours.filter { !it.time.isBefore(now) }

        severe(report, now, ahead)?.let { return it }

        val regional = regional(awareness, now, report.zone())
        if (regional?.today == true) return regional
        official?.let { return it }
        usOfficial?.let { return it }
        regional?.let { return it }

        // Before the quarters and the hours, which are dry under it: their «smette» would be of a rain they never had.
        // The hour under way says what the now says (31 dic 2026): its own forecast was dry, so this is still a rain it missed.
        // And a rain only the votes have in the now is nobody's fact, whether or not its hour has it too.
        val missed = report.current.rainMissed && nextRain?.wetNow != true &&
            (report.current.radar == null || hours.first().saidByNow || !WmoCode.isPrecipitation(hours.first().condition.wmoCode))
        if (missed) {
            val falling = Headline.Falling.of(report.current.condition.wmoCode)
            return if (report.current.radar != null) Headline.RadarRain(falling) else Headline.VotedRain(falling)
        }

        nextRain?.let { return it.copy(returnsAt = returnAfter(it, ahead, now)) }

        // Wet NOW is the now the hero shows (device, Manaus, 15 ott 2026): the current
        // conditions, the last quarter of an hour, and not the hour under way. That hour is
        // wet when its forecast holds a few tenths of a millimetre at 39%, and the sentence
        // read it as rain falling: «Coperto», a dry «Ora» cell, and under them «la pioggia
        // dovrebbe smettere verso le 18:00» — the end of a rain the screen said was not
        // there. An hour that will be wet without being wet now is the next rungs' to tell.
        val current = hours.first()
        val today = now.toLocalDate()
        val fallingNow = report.current.condition.wmoCode
        if (WmoCode.isPrecipitation(fallingNow)) {
            val falling = Headline.Falling.of(fallingNow)
            // The stop is looked for to the end of the day, or twelve hours when that is further
            // (13 dic 2026): «per il resto della giornata» is then a window that reached midnight
            // with the rain still falling, never «no stop in twelve hours».
            val endOfDay = today.plusDays(1).atStartOfDay()
            val windowEnd = maxOf(endOfDay, now.plusHours(TURN_LOOKAHEAD_HOURS))
            val window = afterBlock.filter { it.time.isBefore(windowEnd) }
            val stop = stopIn(window)
            // The umbrella's next hour after the stop (26 dic 2026): a pause, not an end.
            val back = stop?.let { end -> backAfter(end.time, window, now) }
            val spell = if (stop == null) window else window.takeWhile { it.time.isBefore(stop.time) }
            // Where the rows say it still falls: the end of the last hour read.
            val reach = (window.lastOrNull() ?: current).time.plusHours(1)
            val atLeast = when {
                stop != null -> null
                windowEnd == endOfDay && !reach.isBefore(endOfDay) -> null
                else -> reach
            }
            val turn = turn(falling, spell)
            return Headline.WetNow(
                stopsAt = stop?.time,
                falling = falling,
                atLeastUntil = atLeast,
                turnsTo = turn?.first,
                turnsAt = turn?.second,
                returnsAt = back?.time,
                returnsAs = back?.let { Headline.Falling.of(it.condition.wmoCode) }
            )
        }

        // "Today" for the umbrella: the rest of the local day, and never less than the
        // notifier's six hours — at 22:00 the rain at 03:00 is still tonight's business.
        val soonEnd = now.plusHours(AlertEngine.PRECIP_LOOKAHEAD_HOURS)
        val todays = ahead.filter { it.time.toLocalDate() == today || !it.time.isAfter(soonEnd) }
        val stormParts = report.daily.firstOrNull { it.date == today }
            ?.let { PossibleStorm.ahead(it, hours, now) }
            .orEmpty()
        // A danger later today, past the twelve hours the severe step has read (26 dic 2026): an
        // umbrella that comes before it keeps the line, and the storm's own rain does not.
        val dangerToday = dangerAhead(report, ahead, today, tomorrow = false)
        // An umbrella's hour that is more than a few drops (26 dic 2026).
        fun umbrella(hour: HourlyForecast) = AlertEngine.isUmbrella(hour) && !AlertEngine.isFewDrops(hours, hour)
        todays.firstOrNull(::umbrella)?.takeUnless { umbrella ->
            dangerToday != null && AlertEngine.isSevere(umbrella, report.location.elevationM)
        }?.let { wetHour ->
            val after = hours.filter {
                it.time.isAfter(wetHour.time) && it.time.isBefore(wetHour.time.plusHours(TURN_LOOKAHEAD_HOURS))
            }
            val clearsAt = stopIn(after)
            // The umbrella's next hour once it has cleared (26 dic 2026), as the rain under way's.
            val back = clearsAt?.let { end -> backAfter(end.time, after, now) }
            val falling = Headline.Falling.of(wetHour.condition.wmoCode)
            // What falls through the spell, to its clearing or the same twelve hours (13 dic 2026).
            val spellEnd = clearsAt?.time ?: wetHour.time.plusHours(TURN_LOOKAHEAD_HOURS)
            val turn = turn(falling, hours.filter { it.time.isAfter(wetHour.time) && it.time.isBefore(spellEnd) })
                // What comes back is something else: the change is the thing to say.
                ?: back?.let { Headline.Falling.of(it.condition.wmoCode) to it.time }?.takeIf { it.first != falling }
            return Headline.WetSoon(
                at = wetHour.time,
                pct = wetHour.chance,
                falling = falling,
                clearsAt = clearsAt?.time,
                turnsTo = turn?.first,
                turnsAt = turn?.second,
                storm = wetHour.time.toLocalDate() == today && DayPart.of(wetHour.time) in stormParts,
                returnsAt = back?.time
            )
        }
        dangerToday?.let { return it }

        // A storm possible later today (17.5): the day's own possibility, read on the hours not
        // over yet, so an afternoon whose unstable hour has gone says nothing of it.
        stormParts.takeIf { it.isNotEmpty() }?.let { return Headline.StormPossible(it) }

        // The day's peak and midday divide the sentence (9 dic 2026): until both are behind,
        // today; past them, tonight and tomorrow.
        val later = nightAhead(report, now)

        // Fog on the way, only while it is not foggy now: "Fog" is the hero's own word
        // for the present, and the sentence is for what comes next. A fog at 0 °C or under says
        // so, «Nebbia gelata» (12 dic 2026).
        val fog = if (WmoCode.isFog(current.condition.wmoCode)) null else {
            val fogEnd = now.plusHours(FOG_LOOKAHEAD_HOURS)
            ahead.firstOrNull { !it.time.isAfter(fogEnd) && WmoCode.isFog(it.condition.wmoCode) }
                ?.let {
                    Headline.Fog(
                        at = it.time,
                        freezing = it.condition.wmoCode == WmoCode.RIME_FOG.code,
                        tomorrow = it.time.toLocalDate().isAfter(today)
                    )
                }
        }?.takeUnless { coming ->
            // This morning's frost first (12 dic 2026): before ten, with the hero's number already
            // at 0 °C or under, the quiet sentence says «Gelo stamattina», and a fog that comes
            // later, one the twelve hours reach at six in the evening, does not take its line:
            // what comes first first, as between the fog and the night's frost below. A freezing
            // fog of this same morning says the frost too, «Nebbia gelata verso le 08:00», and
            // keeps its place. Until that day any fog in twelve hours came before the morning's
            // frost, which is no rung.
            val morningEnd = today.atTime(MorningFrost.MORNING)
            now.isBefore(morningEnd) && report.current.tempC <= FROST_C &&
                !(coming.freezing && coming.at.isBefore(morningEnd))
        }

        // A night's frost, only as a forecast: if it is freezing now the hero says so, and in the
        // morning the quiet sentence too, «Gelo stamattina» (12 dic 2026, [calm]). The night the
        // reader is in first, to this morning at ten; the night ahead only once the day is behind
        // ([nightAhead]), and then to tomorrow at ten. «Now» is the hero's own number, the
        // `current` block (12 dic 2026), not the row of the hour, up to 59 minutes older: the two
        // part around zero, and the sentence said «Gelo stamattina» under a hero at 1°.
        var frost: Headline.Frost? = null
        var frostStarts: LocalDateTime? = null
        if (report.current.tempC > FROST_C) {
            val thisMorning = today.atTime(FROST_UNTIL)
            val tomorrowMorning = today.plusDays(1).atTime(FROST_UNTIL)
            val inNightRows = ahead.filter { !it.time.isAfter(thisMorning) }
            val nextNightRows = if (!later) emptyList() else ahead.filter { it.time.isAfter(thisMorning) && !it.time.isAfter(tomorrowMorning) }
            fun frostOf(night: List<HourlyForecast>) = night.minByOrNull { it.tempC }?.takeIf { it.tempC <= FROST_C }
            val inNight = frostOf(inNightRows)
            val nextNight = frostOf(nextNightRows)
            (inNight ?: nextNight)?.let { coldest ->
                // «Stanotte» for an hour of the night, the one after the dawn included: a low
                // the morning brings later (a front at nine) is tomorrow morning's.
                val tonight = inNight == null && inTheNight(report, coldest, today)
                frost = Headline.Frost(
                    at = coldest.time,
                    minC = coldest.tempC,
                    tonight = tonight,
                    // The same hour's number, read from the same rows: equal, or not the same low.
                    lowShown = tonightLowC == coldest.tempC,
                    tomorrowMorning = inNight == null && !tonight
                )
                frostStarts = (if (inNight != null) inNightRows else nextNightRows).first { it.tempC <= FROST_C }.time
            }
        }

        // The fog and the frost, what comes first first (12 dic 2026, the review of frost and ground
        // frost; until then the frost always came first). In the Po valley the evening's frost
        // covered fog on the way on one frosty evening in five, and the fog was seen two times in
        // three (PLANNING, «Il gelo dopo la nebbia»): fog is what tonight's drive meets, and nothing
        // else on the page says it, where the frost has the hero's «Stanotte», tomorrow's row and
        // the evening summary. A freezing fog says the frost too, «Nebbia gelata», and is said
        // first when it comes by the night's coldest hour. A plain fog that comes once the air
        // already freezes is not met first, nor a fog at six in the evening over a frost of the
        // morning the reader is in at eight: the frost keeps the line.
        val fogAhead = fog
        val frostAhead = frost
        if (fogAhead != null) {
            val fogFirst = frostAhead == null || !fogAhead.at.isAfter(frostStarts!!) ||
                (fogAhead.freezing && !fogAhead.at.isAfter(frostAhead.at))
            if (fogFirst) return fogAhead
        }

        // Tomorrow's danger, once the day is behind (26 dic 2026): a storm tomorrow afternoon is the
        // thing to plan by, and it was told as an umbrella, or not at all.
        if (later) dangerAhead(report, ahead, today.plusDays(1), tomorrow = true)?.let { return it }

        frostAhead?.let { return it }

        // Heat (14.6): ahead of it, the peak and its hour; in it, when it lets up. The
        // feels-like is the rows', like the wind: a row without one is never hot.
        heat(report, now, ahead)?.let { return it }

        // The hero has no wind on it, and a gale is the day's fact whatever the sky is
        // doing. Now first; then, since the rows carry the wind (24 set 2026), the first
        // hour of the umbrella's horizon that reaches the same bar — until then this was
        // the one step of the ladder that could not look ahead, and a gale at four was
        // news only at four. A row with no wind at all is not a calm one: it is skipped.
        // The numbers are the run's strongest (13 dic 2026): the hours over the bar that follow.
        fun windy(hour: HourlyForecast) =
            (hour.windKph ?: 0.0) >= WIND_STRONG_KPH || (hour.gustKph ?: 0.0) >= GUST_STRONG_KPH
        val wind = report.current.wind
        if (wind.speedKph >= WIND_STRONG_KPH || wind.gustKph >= GUST_STRONG_KPH) {
            val run = afterBlock.filter { it.time.toLocalDate() == today || !it.time.isAfter(soonEnd) }
                .takeWhile(::windy)
            return Headline.Wind(
                speedKph = (run.mapNotNull { it.windKph } + wind.speedKph).max(),
                gustKph = (run.mapNotNull { it.gustKph } + wind.gustKph).max()
            )
        }
        val windyAt = todays.indexOfFirst(::windy)
        if (windyAt >= 0) {
            val run = todays.drop(windyAt).takeWhile(::windy)
            return Headline.Wind(
                speedKph = run.maxOf { it.windKph ?: 0.0 },
                gustKph = run.maxOf { it.gustKph ?: 0.0 },
                at = run.first().time
            )
        }

        todays.firstOrNull(AlertEngine::isUmbrella)?.let {
            return Headline.FewDrops(at = it.time, falling = Headline.Falling.of(it.condition.wmoCode))
        }

        todays.indexOfFirst { it.chance >= CLEAR_BELOW_PCT }.takeIf { it >= 0 }?.let { i ->
            val maybe = todays[i]
            return Headline.WetMaybe(
                at = maybe.time,
                pct = maybe.chance,
                falling = maybeFalling(hours, hours.indexOf(maybe))
            )
        }

        // Tomorrow, once the day is behind (9 dic 2026): until then it is today's, and the quiet
        // sentence still names tomorrow's rain («Prossima pioggia domani») when today has nothing
        // to say. After midnight «domani» would read as the day just begun.
        if (!later) return null

        val tomorrow = today.plusDays(1)
        ahead.firstOrNull { it.time.toLocalDate() == tomorrow && umbrella(it) }
            ?.let { wet ->
                return Headline.WetTomorrow(
                    at = wet.time,
                    pct = wet.chance,
                    falling = Headline.Falling.of(wet.condition.wmoCode)
                )
            }

        // Heat tomorrow (14.6), the last rung: today has nothing hot left, or the rung above
        // the frost would have said it.
        ahead.filter { it.time.toLocalDate() == tomorrow && it.isHot }
            .maxByOrNull { it.feelsLikeC!! }
            ?.let { return Headline.HeatTomorrow(peakC = it.feelsLikeC!!, peakAt = it.time) }

        ahead.firstOrNull { it.time.toLocalDate() == tomorrow && AlertEngine.isUmbrella(it) }?.let {
            return Headline.FewDrops(at = it.time, falling = Headline.Falling.of(it.condition.wmoCode), tomorrow = true)
        }

        return null
    }

    /**
     * Whether the day is still ahead (committente, 9 dic 2026): today's warmest hour, the first
     * that prints the day's high, is still to come and at least [CALM_PEAK_MARGIN_C] warmer than
     * the hour now is in. The quiet sentence turned on it since 12 ott 2026 (the peak while it is
     * ahead, then tomorrow's range), the ground frost since 2 dic 2026; since 9 dic 2026 the whole
     * sentence does: before it the day's own news, after it the night's and tomorrow's.
     *
     * A day whose warmth is behind, or flat (a foggy day that gains half a degree), is past its
     * peak from the morning: it has no warmth left to plan by, and its night is the next thing.
     * Before dawn it is ahead, the afternoon still to come. [report] is trimmed to now, and the
     * high is the whole day's ([todaysPeak], 10 dic 2026): an evening hour warmer than now is not
     * the day beginning again.
     */
    internal fun dayAhead(report: WeatherReport, now: LocalDateTime): Boolean {
        val hours = report.hourly
        val current = hours.firstOrNull() ?: return false
        val peak = todaysPeak(report, now.toLocalDate()) ?: return false
        return peak.time.isAfter(current.time) && peak.tempC - current.tempC >= CALM_PEAK_MARGIN_C
    }

    /**
     * Whether the sentence may speak of tonight and tomorrow (review of 9 dic 2026): the day's
     * peak behind ([dayAhead] false) **and** midday ([LATER_FROM]) too. The peak alone let a
     * day that cools from midnight (a cold front) or never warms (a grey, flat day) turn at
     * 00:00 or at breakfast, and «Gelo stanotte, minima −2° verso le 05:00» at 00:30 was a
     * night 28 hours away read as the one the reader was in; «domani» after midnight reads as
     * the day just begun. Before both, the sentence is the day's.
     */
    internal fun nightAhead(report: WeatherReport, now: LocalDateTime): Boolean =
        !now.toLocalTime().isBefore(LATER_FROM) && !dayAhead(report, now)

    /**
     * Whether [now] is past today's sunset at the place (12 dic 2026, «gelo stanotte»): the hour the
     * hero turns to «Stanotte … · domani …». A day with no sunset counts as evening: in the polar
     * night the sun never rises, and a polar day's freezing evening is no case to plan for.
     */
    private fun afterSunset(report: WeatherReport, now: LocalDateTime): Boolean {
        val sunset = SkyAlmanac.solarDay(now.toLocalDate(), report.zone(), report.location.coordinates).sunset
        return sunset == null || !now.atZone(report.zone()).toInstant().isBefore(sunset)
    }

    /**
     * Whether [hour] is still the night's: on the evening of [today], or up to the hour after its
     * own dawn (the place's sunrise; a day with none is all night or all day, and freezes only in
     * the first). The hour after the dawn is the night's since 10 dic 2026 ([Tonight.inNight]): a
     * clear night's air is coldest right at sunrise, the hero's «Stanotte −2°» counts that hour,
     * and stopping at the dawn itself said one frost in ten of an Insubrian winter, one in three
     * of its autumn, as «Gelo verso le 08:00» at two in the afternoon, with no night and no low
     * (PLANNING, «Il gelo: l'ora dopo l'alba e il picco del giorno intero»). A front's low
     * later in the morning is still said by its hour alone.
     */
    private fun inTheNight(report: WeatherReport, hour: HourlyForecast, today: LocalDate): Boolean {
        if (hour.time.toLocalDate() == today) return true
        val sunrise = SkyAlmanac.solarDay(hour.time.toLocalDate(), report.zone(), report.location.coordinates).sunrise
        return sunrise == null || Tonight.inNight(hour.at, sunrise)
    }

    /**
     * The first of the hours left today that prints the day's high, not the hundredth of a degree
     * above it: 22.7° at 16:00 and 22.9° at 17:00 both read «23°» in the strip, and the sentence
     * must name the hour the reader sees the number at. Null when no hour left does: the day's
     * high is behind.
     *
     * The high is the whole day's, the hours already gone included
     * ([WeatherReport.hoursSoFar]), since 10 dic 2026. Until then it was the highest of the hours
     * left, and an evening hour a degree warmer than now (a föhn, a cloud deck coming in) was a
     * «peak» again: the day went back to being ahead, «Gelo stanotte» fell silent for that hour
     * (on one frosty evening in nine of an Insubrian winter) and the quiet sentence called 4° at
     * ten at night the day's «massima». A report with no hours gone (one read at midnight, a
     * test's) reads as before.
     */
    private fun todaysPeak(report: WeatherReport, today: LocalDate): HourlyForecast? {
        val left = report.hourly.filter { it.time.toLocalDate() == today }
        val top = (report.hoursSoFar.filter { it.time.toLocalDate() == today } + left)
            .maxOfOrNull { it.tempC } ?: return null
        return left.firstOrNull { it.tempC > top - PEAK_SAME_PRINT_C }
    }

    /**
     * Step 1, the severe hour (the same table the notifier reads; the gale since 14.7).
     *
     * **Under way** (13 dic 2026): when the hero's now is a hazard already — the `current`
     * block's state, read with its own chance as the table reads an hour, or its gust at the
     * place's bar — the sentence says when it ends: the first hour after the one under way that
     * is not that hazard, inside the window. Until then the hour under way was skipped (the
     * rows ahead start after it), and a storm in progress read as one arriving at the next hour.
     * A gale's run is counted on the gusts, and where another hazard takes over, in the run or
     * at the hour that ends it, the sentence says that arrival and never an end (14 dic 2026,
     * [Headline.Severe.then]).
     *
     * **Ahead**, the first severe hour inside [AlertEngine.SEVERE_LOOKAHEAD_HOURS], as before;
     * said in its own word ([Headline.Severe.word]).
     */
    private fun severe(report: WeatherReport, now: LocalDateTime, ahead: List<HourlyForecast>): Headline.Severe? {
        val hours = report.hourly
        // The place's own gust bar (14.7): the elevation the report carries, or the lowland's.
        val elevation = report.location.elevationM
        val severeEnd = now.plusHours(AlertEngine.SEVERE_LOOKAHEAD_HOURS)
        val block = report.current
        val nowBucket = AlertEngine.severeBucket(block.condition.wmoCode, block.precipitation.chancePct)
            ?: AlertEngine.SevereBucket.WIND.takeIf { block.wind.gustKph >= AlertEngine.windGustBar(elevation) }
        // A severe hour as its arrival: the form of the hours ahead.
        fun arrival(hour: HourlyForecast, bucket: AlertEngine.SevereBucket) = Headline.Severe(
            bucket = bucket,
            at = hour.time,
            gustKph = if (bucket == AlertEngine.SevereBucket.WIND) {
                AlertEngine.peakGust(hours, hour.time, elevation)
            } else {
                null
            },
            word = ConditionWord.of(hour.condition.wmoCode)
        )
        if (nowBucket != null) {
            val window = afterBlock(report).filter { !it.time.isAfter(severeEnd) }
            val wind = nowBucket == AlertEngine.SevereBucket.WIND
            // The gale runs on its gusts, through an hour whose code is another hazard (14 dic
            // 2026): the table gives such an hour to its code, and the gusts do not ease in it.
            val run = window.takeWhile {
                if (wind) AlertEngine.isWind(it, elevation) else AlertEngine.severeBucket(it, elevation) == nowBucket
            }
            val end = window.getOrNull(run.size)
            // Another hazard takes over (14 dic 2026), inside the gale or at the hour that ends
            // the run: «fino alle 16:00 circa» of a storm that heavy snow follows at four, or «in
            // calo verso le 16:00» of gusts a storm takes up, promised an end the day does not have.
            val next = (run + listOfNotNull(end)).firstNotNullOfOrNull { hour ->
                AlertEngine.severeBucket(hour, elevation)?.takeIf { it != nowBucket }?.let { arrival(hour, it) }
            }
            // The hero says a storm, the ice, the downpour, the snow under way: what comes next
            // is the arrival. It has no wind on it, so the gale keeps its gusts and says the
            // arrival after them.
            if (next != null && !wind) return next
            return Headline.Severe(
                bucket = nowBucket,
                at = end?.time ?: (run.lastOrNull() ?: hours.first()).time.plusHours(1),
                gustKph = if (wind) (run.mapNotNull { it.gustKph } + block.wind.gustKph).max() else null,
                word = ConditionWord.of(block.condition.wmoCode)
                    .takeIf { word -> run.all { ConditionWord.of(it.condition.wmoCode) == word } },
                ongoing = true,
                lasting = end == null,
                then = next
            )
        }
        return ahead.asSequence()
            .takeWhile { !it.time.isAfter(severeEnd) }
            .firstNotNullOfOrNull { hour -> AlertEngine.severeBucket(hour, elevation)?.let { arrival(hour, it) } }
    }

    /**
     * The rows after the hour the hero's block was read in (13 dic 2026): the hours after the one
     * under way, as `hourly[0]` is the hour now is in; all of them when the block comes from an
     * earlier hour (fetched before the hour under way began, and not yet replaced by the forecast
     * for now). A block that is an estimate is the hour under way's own.
     */
    private fun afterBlock(report: WeatherReport): List<HourlyForecast> {
        val hours = report.hourly
        val earlier = !report.current.estimated && hours.firstOrNull()?.at?.isAfter(report.systemInfo.lastSync) == true
        return if (earlier) hours else hours.drop(1)
    }

    /**
     * What a «rain possible» hour would bring (13 dic 2026, the review of the day's sentence): the
     * phase the state engine gives a likely hour with nothing measurable (rule 4, STATES §3), read
     * on the rows: the hour's own state when it says one, else the nearest hour within
     * [WeatherStateEngine.LIKELY_PHASE_REACH_HOURS] where something falls, else snow at
     * [WeatherStateEngine.RAIN_SNOW_C] or under. Until then an hour of sky at 55% took its words
     * from its sky code, which is no phase, and at −4 °C the sentence said «Possibile pioggia».
     */
    private fun maybeFalling(hours: List<HourlyForecast>, i: Int): Headline.Falling {
        val own = hours.getOrNull(i) ?: return Headline.Falling.RAIN
        WmoCode.of(own.condition.wmoCode)?.takeIf { it.phase != WmoCode.Phase.NONE }
            ?.let { return Headline.Falling.of(it.code) }
        for (distance in 1..WeatherStateEngine.LIKELY_PHASE_REACH_HOURS) {
            for (j in intArrayOf(i - distance, i + distance)) {
                val near = hours.getOrNull(j) ?: continue
                if (WmoCode.isPrecipitation(near.condition.wmoCode)) return Headline.Falling.of(near.condition.wmoCode)
            }
        }
        return if (own.tempC <= WeatherStateEngine.RAIN_SNOW_C) Headline.Falling.SNOW else Headline.Falling.RAIN
    }

    /**
     * The danger [Headline.DangerAhead] says of [date], on the hours still [ahead]: the heaviest one
     * from six on, else the night's. Null with none. The severe step has already read the next
     * twelve hours, so what is left here is past them.
     */
    private fun dangerAhead(
        report: WeatherReport,
        ahead: List<HourlyForecast>,
        date: LocalDate,
        tomorrow: Boolean
    ): Headline.DangerAhead? {
        val elevation = report.location.elevationM
        fun bucket(hour: HourlyForecast) = AlertEngine.severeBucket(hour, elevation)
        fun weight(hour: HourlyForecast) =
            if (bucket(hour) == AlertEngine.SevereBucket.WIND) 0 else WmoCode.of(hour.condition.wmoCode)?.severity ?: 0
        val severe = ahead.filter { it.time.toLocalDate() == date && bucket(it) != null }
        val said = severe.filter { DayPart.of(it.time) != DayPart.NIGHT }.ifEmpty { severe }
        val worst = said.maxByOrNull(::weight) ?: return null
        val kind = bucket(worst)!!
        val hours = said.filter { bucket(it) == kind }
        return Headline.DangerAhead(
            bucket = kind,
            word = ConditionWord.of(worst.condition.wmoCode),
            parts = hours.map { DayPart.of(it.time) }.distinct().sorted(),
            tomorrow = tomorrow,
            gustKph = if (kind == AlertEngine.SevereBucket.WIND) hours.mapNotNull { it.gustKph }.maxOrNull() else null
        )
    }

    /**
     * The hour a rain ends in [hours]: the first that clears ([clears]) and is not a dip of one hour
     * inside the same spell (26 dic 2026), the umbrella's own hour right after it, as the
     * notification's runs count it ([AlertEngine], «One quiet hour inside a run does not end it»).
     */
    private fun stopIn(hours: List<HourlyForecast>): HourlyForecast? =
        hours.filterIndexed { i, hour -> clears(hour) && hours.getOrNull(i + 1)?.let(AlertEngine::isUmbrella) != true }
            .firstOrNull()

    /**
     * The umbrella's next hour after [stop] that is still today's, by the umbrella's own today: the
     * local day, or six hours. The rain of the next dawn is not the end of a pause.
     */
    private fun backAfter(stop: LocalDateTime, hours: List<HourlyForecast>, now: LocalDateTime): HourlyForecast? {
        val soonEnd = now.plusHours(AlertEngine.PRECIP_LOOKAHEAD_HOURS)
        return hours.firstOrNull {
            it.time.isAfter(stop) && (it.time.toLocalDate() == now.toLocalDate() || !it.time.isAfter(soonEnd)) &&
                AlertEngine.isUmbrella(it) && !AlertEngine.isFewDrops(hours, it)
        }
    }

    /** The same after a rain the quarters see stopping ([Headline.NextRain.returnsAt]), past their
     * window: inside it the quarters speak. */
    private fun returnAfter(rain: Headline.NextRain, ahead: List<HourlyForecast>, now: LocalDateTime): LocalDateTime? {
        if (!rain.wetNow || rain.change == null || rain.then != null) return null
        return backAfter(rain.until.minusSeconds(1), ahead, now)?.time
    }

    /** An hour that says the rain is over: nothing falls in it, and its chance is under half.
     * An hour with no forecast chance is not evidence that it clears: the sentence waits for
     * an hour that actually says so (Fase 26). */
    private fun clears(hour: HourlyForecast): Boolean =
        !WmoCode.isPrecipitation(hour.condition.wmoCode) &&
            (hour.precipChancePct ?: return false) < CLEAR_BELOW_PCT

    /**
     * Where what falls changes inside a [spell] that started as [falling] (13 dic 2026): the
     * first wet hour of something else that the next wet hour keeps, or the spell's last wet
     * hour. One hour of snow between two of rain is the model hesitating at the edge, not the
     * day turning; the hour of sleet between the rain and the snow is the turn's own, and the
     * snow is said from the hour it holds. Null when it does not change.
     */
    private fun turn(falling: Headline.Falling, spell: List<HourlyForecast>): Pair<Headline.Falling, LocalDateTime>? {
        val wet = spell.filter { WmoCode.isPrecipitation(it.condition.wmoCode) }
        wet.forEachIndexed { i, hour ->
            val other = Headline.Falling.of(hour.condition.wmoCode)
            if (other == falling) return@forEachIndexed
            val next = wet.getOrNull(i + 1)
            if (next == null || Headline.Falling.of(next.condition.wmoCode) == other) return other to hour.time
        }
        return null
    }

    /**
     * The heat rung (14.6). Over the bar now — the `current` block's feels-like, the number
     * the hero prints — the sentence says when it lets up: the first hour after now under
     * the bar, inside [HEAT_UNTIL_LOOKAHEAD_HOURS], with the peak when it is still ahead.
     * Under it now, the hottest hour of today still to come, if one reaches the bar. Today
     * is the local day, not the umbrella's six hours past midnight: a hot 02:00 is tonight's
     * number on the hero when it comes.
     */
    private fun heat(report: WeatherReport, now: LocalDateTime, ahead: List<HourlyForecast>): Headline.Heat? {
        val today = now.toLocalDate()
        val hotToday = ahead.filter { it.time.toLocalDate() == today && it.isHot }
        if (report.current.feelsLikeC >= HEAT_FEELS_C) {
            val until = report.hourly.asSequence()
                .filter { it.time.isAfter(now) }
                .takeWhile { it.time.isBefore(now.plusHours(HEAT_UNTIL_LOOKAHEAD_HOURS)) }
                .firstOrNull { (it.feelsLikeC ?: return@firstOrNull false) < HEAT_FEELS_C }
            // The peak clause only while the peak is still to come: a later hour hotter than
            // now by the calm sentence's margin. Past the peak the hours ahead are cooler
            // than the hero's number, and «picco 38° verso le 16» under a hero at 39° would
            // be the page announcing its own past.
            val peak = hotToday.filter { it.time.isAfter(now) }.maxByOrNull { it.feelsLikeC!! }
                ?.takeIf { it.feelsLikeC!! >= report.current.feelsLikeC + CALM_PEAK_MARGIN_C }
            return Headline.Heat(ongoing = true, peakC = peak?.feelsLikeC, peakAt = peak?.time, until = until?.time)
        }
        val peak = hotToday.maxByOrNull { it.feelsLikeC!! } ?: return null
        return Headline.Heat(ongoing = false, peakC = peak.feelsLikeC, peakAt = peak.time, until = null)
    }

    /**
     * The sentence for a day [headline] has nothing to say about (12 ott 2026), or null
     * when even that has nothing true to offer. Kept apart from the ladder on purpose:
     * [headline] still answers "is there anything to warn about", and null there still
     * means no. The widgets' brief register says the turn of a quiet day (9 dic 2026) or its
     * ground frost (10 dic 2026), and keeps its own fallback, the sky right now, for the rest.
     *
     * - **Dry**: only when no hour left today has something falling (the state engine's
     *   own call for the day, so a likely hour does not count, a possible shower and a wet
     *   one at 20% do), and no authority warns of today's rain ([wetWarningToday], 13 dic
     *   2026). Then the first later day whose label is precipitation ends the spell (13 dic
     *   2026: the icon its row wears; until then any wet hour too), or that has an hour the
     *   umbrella is for (14 dic 2026: what the ladder says of tomorrow from the peak); with none,
     *   the spell is the forecast's length when no hour of it has a drop — said only from
     *   [CALM_MIN_DRY_DAYS] days, because "dry for the next 2 days" is the week
     *   running out, not news.
     * - **Warmth**: today's warmest hour (the first that prints its figure) while it is
     *   still ahead and at least [CALM_PEAK_MARGIN_C] warmer than the hour we are in (a
     *   peak equal to the hero is the hero again); past it and past midday ([nightAhead],
     *   9 dic 2026), tomorrow's range, and between the two nothing: a flat morning is the
     *   day's, not tomorrow's. With
     *   [yesterdayHighC] — yesterday's high as the history last wrote it — the peak says
     *   how far today is from yesterday instead of its hour, from three degrees. Past the
     *   peak, on a night whose ground freezes under an air over zero, the ground frost in
     *   tomorrow's range's place (Fase 19.3, 2 dic 2026). With [tomorrowShown] — the hero
     *   already prints tomorrow's high under the sky's word, from sunset ([Tonight], 7 dic
     *   2026) — tomorrow's range is not said: the same number twice in four lines. The frost
     *   stays, which is no number; the evening's summary, which has no such line, keeps it all.
     * - **The morning's frost** (10 dic 2026): from midnight to the last frosty hour of the night
     *   the reader is in, the ground frost is the first half ([Headline.Calm.morningFrost]),
     *   «Brina stamattina», and since 12 dic 2026 «Gelo stamattina» when the air freezes too
     *   ([Headline.Calm.airFreezes]): the ladder's frost has fallen silent by then, the hour
     *   being under zero. The second half is the turn when the day changes, else the next rain,
     *   else the peak (12 dic 2026: the hero prints the high, and nothing else says the rain).
     * - **The turn** (9 dic 2026): until the day is behind ([nightAhead]), [todayRow] — today's row
     *   of the week in its sentence ([OpenDaySentence]) — takes the dry spell's place when the day
     *   still changes from the sky of now, the hero's word ([OpenDaySentence.turn]). The warmth
     *   stays.
     */
    fun calm(
        report: WeatherReport,
        now: LocalDateTime,
        yesterdayHighC: Double? = null,
        tomorrowShown: Boolean = false,
        todayRow: OpenDaySentence.Sentence? = null,
        /** The place's official warnings and the region's levels, as the ladder reads them: a
         * yellow for rain or storms today silences the dry spell (13 dic 2026, [wetWarningToday]). */
        warnings: PlaceWarnings? = null,
        awareness: PlaceAwareness? = null,
        usAlerts: List<UsAlert> = emptyList()
    ): Headline.Calm? {
        val hours = report.hourly
        if (hours.isEmpty()) return null
        val today = now.toLocalDate()
        val todays = hours.filter { it.time.toLocalDate() == today }

        val dry: Headline.Calm.Dry? = if (todays.any { it.isWet } || wetWarningToday(warnings, awareness, now, report.zone(), usAlerts)) {
            null
        } else {
            // The next rain is the next day whose label says something falls (13 dic 2026), the
            // icon its row wears: one hour of 0.1 mm at 20% said «Prossima pioggia domani» over a
            // row whose icon is a sky and whose sentence says «qualche goccia».
            //
            // Or the next day with an hour the umbrella is for (14 dic 2026, the review of PR
            // #230): an hour at 80% under a label that stayed a sky (under 1 mm and three hours)
            // is what the ladder says from the day's peak, «Domani ombrello in serata», and the
            // morning said «Prossima pioggia venerdì» of the same forecast. One definition of
            // «rain coming» ([AlertEngine.isUmbrella]); the 0.1 mm at 20% stays out, and since 26 dic
            // 2026 a few drops at any chance, which the ladder does not call an umbrella either.
            val laterDays = report.daily.filter { it.date.isAfter(today) }
            //
            // Or the next day whose label is a danger (26 dic 2026): «Temporali possibili», a storm
            // over dry hours, is no precipitation, and the day was skipped for a later rain.
            val wetDay = laterDays.firstOrNull { day ->
                WmoCode.isPrecipitation(day.condition.wmoCode) ||
                    WmoCode.of(day.condition.wmoCode)?.hazard != null ||
                    hours.any {
                        it.time.toLocalDate() == day.date && AlertEngine.isUmbrella(it) && !AlertEngine.isFewDrops(hours, it)
                    }
            }
            val days = report.daily.count { !it.date.isBefore(today) }
            // A spell of days only when no hour of it has a measurable amount, at any chance (13 dic
            // 2026, measured: `analyze_against_metar.py --sentence-plan`, «il periodo asciutto»). So
            // «asciutto» never stands over a row that says «qualche goccia», and the claim is the one
            // measured: seven days said dry were all dry 77% of the times in the Po valley, 82% in
            // the rest of Italy, 60% in the rest of Europe (27% in its winter, the known limit);
            // a day said dry was dry 88% of the times this way, 82% with the engine's 20% floor. An
            // hour with no amount is not a dry one.
            val noDrop = hours.all { hour -> hour.precipMm?.let { it < WeatherStateEngine.MEASURABLE_MM - 1e-9 } ?: false } &&
                laterDays.none { WmoCode.of(it.condition.wmoCode)?.hazard != null }
            when {
                wetDay != null -> Headline.Calm.Dry.Until(
                    date = wetDay.date,
                    daysAhead = java.time.temporal.ChronoUnit.DAYS.between(today, wetDay.date).toInt(),
                    falling = Headline.Falling.of(
                        hours.firstOrNull { it.time.toLocalDate() == wetDay.date && it.isWet }
                            ?.condition?.wmoCode ?: wetDay.condition.wmoCode
                    ),
                    storm = WmoCode.of(wetDay.condition.wmoCode)?.hazard == AlertEngine.SevereBucket.THUNDER
                )
                days >= CALM_MIN_DRY_DAYS && noDrop -> Headline.Calm.Dry.Days(days)
                else -> null
            }
        }

        val day = dayAhead(report, now)
        val later = nightAhead(report, now)
        // The ground frost still to say (19.3): of the night the reader is in until its morning
        // ends, of the night ahead after. In the evening a night whose air freezes is the
        // ladder's «Gelo stanotte», and the quiet sentence leaves it, until the air freezes now:
        // then the ladder falls silent and the quiet sentence says «gelo stanotte» (12 dic 2026,
        // [Headline.Calm.Warmth.Freeze]). In the morning the ladder
        // has said «Gelo, più intenso verso le…» while the hour was over zero, and falls silent
        // once it freezes: from then the quiet sentence says it, «Gelo stamattina» (12 dic 2026).
        val frost = MorningFrost.ahead(hours, now)
        val thisMorning = now.toLocalTime().isBefore(MorningFrost.MORNING)
        // Whether the night ahead's air freezes in an hour after the one now is in (12 dic 2026),
        // to its morning at ten: «gelo stanotte» is said of the night, not of this hour alone.
        val nightEnd = MorningFrost.nextMorning(now).atTime(MorningFrost.MORNING)
        val nightFreezesLater = hours.drop(1).any { it.time.isBefore(nightEnd) && it.tempC <= FROST_C }
        // Whether this morning's air freezes (12 dic 2026): the hero's own number for now, the
        // `current` block, which the ladder's frost reads too, or an hour left of the morning. Not
        // the row of the hour now is in, up to 59 minutes older: around zero the two part, and
        // «Gelo stamattina» stood under a hero at 1°, «Brina stamattina» under one at −1°.
        val airFreezes = thisMorning && (
            report.current.tempC <= FROST_C ||
                hours.drop(1).any { it.time.isBefore(today.atTime(MorningFrost.MORNING)) && it.tempC <= FROST_C }
            )
        val warmth: Headline.Calm.Warmth? =
            if (day) {
                val peak = todaysPeak(report, today)!!
                // Today's high against yesterday's, both the day's own `highC` — the figure
                // the history wrote down for yesterday — so the two are the same kind of
                // number. Under the margin it is not news, and the hour stays.
                val todayHigh = report.daily.firstOrNull { it.date == today }?.highC
                val vsYesterday = if (todayHigh != null && yesterdayHighC != null) {
                    (todayHigh - yesterdayHighC).takeIf { kotlin.math.abs(it) >= CALM_YESTERDAY_MIN_C }
                } else {
                    null
                }
                Headline.Calm.Warmth.Peak(at = peak.time, tempC = peak.tempC, vsYesterdayC = vsYesterday)
            } else {
                // The ground frost before tomorrow's range (19.3, committente, 2 dic 2026): the
                // night ahead's, and tomorrow's range, only once the day is behind ([nightAhead],
                // 9 dic 2026), «brina stanotte» also when it is on the ground already. The frost
                // of the night the reader is in, after midnight, is the sentence's first half
                // (below, 10 dic 2026), and a flat morning's warmth is nothing.
                frost?.takeIf { later }
                    ?.let { night ->
                        when {
                            !night.airFreezes -> Headline.Calm.Warmth.Frost
                            // Freezing now (12 dic 2026): the ladder's frost has fallen silent.
                            // Over zero now, its «Gelo stanotte» has said the night already. And
                            // an hour of the night after this one freezes too: an evening at −0.3°
                            // under a front that takes the night over zero is no frosty night.
                            // From sunset only (the review of PR #227): before it a freezing
                            // afternoon is the hero's number, and tomorrow's range keeps its place,
                            // the one line that says how cold the night goes and whether tomorrow
                            // thaws; from sunset the hero prints that range itself ([Tonight]).
                            report.current.tempC <= FROST_C && nightFreezesLater && afterSunset(report, now) ->
                                Headline.Calm.Warmth.Freeze
                            else -> null
                        }
                    }
                    ?: report.daily.takeIf { later }?.takeUnless { tomorrowShown }
                        ?.firstOrNull { it.date == today.plusDays(1) }
                        ?.let { Headline.Calm.Warmth.Tomorrow(lowC = it.lowC, highC = it.highC) }
            }

        // The morning's own news (9 dic 2026): until the day is behind, a day that still changes
        // says how, in the dry spell's place; the spell is the week's, and is back after.
        val turn = if (later) null else OpenDaySentence.turn(todayRow, now, report.current.condition.wmoCode)

        // The frost of the morning the reader is in (10 dic 2026), from midnight to its last
        // frosty hour: the first half, «Brina stamattina», or «Gelo stamattina» where the air
        // freezes too (12 dic 2026). After it the turn, when the day changes; else the next rain
        // (12 dic 2026); the peak only when neither is there: the hero prints the day's high above
        // the sentence, the summaries under it, and nothing else says the turn or the rain.
        // A hero at zero or under is a frosty morning whatever the rows say: the number is what
        // the reader sees.
        if (thisMorning && (frost != null || airFreezes)) {
            val rain = (dry as? Headline.Calm.Dry.Until)?.takeIf { turn == null }
            return Headline.Calm(
                dry = rain,
                warmth = warmth.takeIf { turn == null && rain == null },
                turn = turn,
                morningFrost = true,
                airFreezes = airFreezes
            )
        }

        if (turn != null) return Headline.Calm(dry = null, warmth = warmth, turn = turn)

        return if (dry == null && warmth == null) null else Headline.Calm(dry, warmth)
    }

    /**
     * The sentence's reading of the quarters (17 ott 2026), or null when they say nothing
     * worth a sentence: no reading, or a dry window under a dry sky. Wet now is the hero's
     * now ([currentCode], the `current` block's state) as well as the quarter's: [NowcastEngine.Reading.endingNow] is the rain the reader
     * sees, about to stop, and its sentence says so at once rather than at the next hour.
     */
    fun nextRain(reading: NowcastEngine.Reading?, zone: ZoneId, currentCode: Int): Headline.NextRain? {
        if (reading == null) return null
        fun local(at: Instant) = LocalDateTime.ofInstant(at, zone)
        fun minutes(at: Instant) = Duration.between(reading.now, at).toMinutes().coerceAtLeast(0)
        val runs = reading.runs
        val ongoing = runs.firstOrNull { it.ongoing }
        return when {
            ongoing != null -> {
                val next = runs.getOrNull(runs.indexOf(ongoing) + 1)
                Headline.NextRain(
                    falling = Headline.Falling.of(ongoing.falling),
                    intensity = ongoing.intensity,
                    wetNow = true,
                    change = if (ongoing.lasting) null else local(ongoing.end),
                    changeInMinutes = if (ongoing.lasting) null else minutes(ongoing.end),
                    then = next?.let { local(it.start) },
                    thenInMinutes = next?.let { minutes(it.start) },
                    until = local(reading.until)
                )
            }
            reading.endingNow -> {
                val next = runs.firstOrNull()
                Headline.NextRain(
                    // What stops is what the hero shows falling, the quarter just measured.
                    falling = Headline.Falling.of(currentCode),
                    intensity = NowcastEngine.intensityOf(currentCode) ?: NowcastEngine.Intensity.LIGHT,
                    wetNow = true,
                    change = local(reading.now),
                    changeInMinutes = 0,
                    then = next?.let { local(it.start) },
                    thenInMinutes = next?.let { minutes(it.start) },
                    until = local(reading.until)
                )
            }
            runs.isNotEmpty() -> {
                val first = runs.first()
                Headline.NextRain(
                    falling = Headline.Falling.of(first.falling),
                    intensity = first.intensity,
                    wetNow = false,
                    change = local(first.start),
                    changeInMinutes = minutes(first.start),
                    then = if (first.lasting) null else local(first.end),
                    thenInMinutes = if (first.lasting) null else minutes(first.end),
                    until = local(reading.until)
                )
            }
            else -> null
        }
    }

    /**
     * Step zero. Today before tomorrow when both carry the peak — a sentence about now
     * beats a sentence about later — and the hazards are the ones AT the peak on the
     * day named, not every hazard the day carries: "orange for thunderstorms" must not
     * become "orange for thunderstorms and hydrogeological risk" because the second was
     * yellow.
     */
    private fun official(warnings: PlaceWarnings?, now: LocalDateTime): Headline.Official? {
        if (warnings == null) return null
        val level = warnings.maxLevel
        if (level < WarningLevel.ORANGE) return null
        val today = now.toLocalDate()
        val day = warnings.peakDays.firstOrNull { it.date == today } ?: warnings.peakDays.first()
        val hazards = WarningHazard.displayOrder.filter { day.levels[it] == level }
        if (hazards.isEmpty()) return null
        return Headline.Official(level = level, hazards = hazards, today = day.date == today)
    }

    /** The highest class, a watch or more, today before tomorrow; later than that is the card's. */
    private fun usOfficial(alerts: List<UsAlert>, now: LocalDateTime, zone: ZoneId): Headline.UsOfficial? {
        val today = now.toLocalDate()
        val byDay = alerts.filter { it.level >= WarningLevel.ORANGE }
            .groupBy { maxOf(LocalDateTime.ofInstant(it.onset, zone).toLocalDate(), today) }
        val day = listOf(today, today.plusDays(1)).firstOrNull { it in byDay } ?: return null
        val said = byDay.getValue(day)
        val peak = said.maxOf { it.level }
        return Headline.UsOfficial(said.filter { it.level == peak }, today = day == today)
    }

    /** The service's hazards that are the rain's or the snow's. */
    private val WET_US = setOf(
        UsHazard.THUNDERSTORM, UsHazard.FLASH_FLOOD, UsHazard.FLOOD, UsHazard.SNOW, UsHazard.ICE,
        UsHazard.HURRICANE, UsHazard.TROPICAL_STORM
    )

    /**
     * Whether an authority has a word on today's rain at the place (13 dic 2026, the review of the
     * day's sentence): the Protezione Civile's bulletin at yellow or more today, every hazard of
     * which is the rain's (hydraulic, hydrogeological, thunderstorms), or the region's level at
     * yellow or more for rain, thunderstorms or floods in a window that is on or starts today. A
     * yellow takes no rung of the ladder (Fase 11), but the quiet sentence must not say «Asciutto
     * per i prossimi 7 giorni» above a banner that warns of today's storms.
     */
    internal fun wetWarningToday(
        warnings: PlaceWarnings?,
        awareness: PlaceAwareness?,
        now: LocalDateTime,
        zone: ZoneId,
        usAlerts: List<UsAlert> = emptyList()
    ): Boolean {
        val today = now.toLocalDate()
        val official = warnings?.days?.firstOrNull { it.date == today }?.let { it.maxLevel >= WarningLevel.YELLOW } == true
        if (official) return true
        val dayEnd = today.plusDays(1).atStartOfDay(zone).toInstant()
        val from = now.atZone(zone).toInstant()
        if (usAlerts.any { it.hazard in WET_US && it.onset.isBefore(dayEnd) && !it.isOver(from) }) return true
        return awareness?.hazards.orEmpty()
            .filter { it.hazard in WET_AWARENESS }
            .flatMap { it.windows }
            .any { it.level >= WarningLevel.YELLOW && it.onset.isBefore(dayEnd) && it.expires.isAfter(from) }
    }

    /** The region's phenomena that are the rain's. */
    private val WET_AWARENESS = setOf(
        AwarenessHazard.RAIN, AwarenessHazard.THUNDERSTORM, AwarenessHazard.FLOOD, AwarenessHazard.RAIN_FLOOD
    )

    /**
     * The region's orange or red, for today before tomorrow as the alert's is. The day is the
     * one the first window at the level starts in, in the place's own calendar; a level that
     * starts later than tomorrow is the row's to say, the sentence has no word for that day.
     */
    private fun regional(awareness: PlaceAwareness?, now: LocalDateTime, zone: ZoneId): Headline.Awareness? {
        if (awareness == null) return null
        val level = awareness.maxLevel
        if (level < WarningLevel.ORANGE) return null
        val today = now.toLocalDate()
        val starts = awareness.hazards.filter { it.level == level }
            .map { it.hazard to LocalDateTime.ofInstant(it.peak.onset, zone).toLocalDate() }
        val todays = starts.filter { !it.second.isAfter(today) }
        val said = todays.ifEmpty { starts.filter { it.second == today.plusDays(1) } }
        if (said.isEmpty()) return null
        return Headline.Awareness(
            level = level,
            hazards = said.map { it.first },
            region = awareness.region,
            today = todays.isNotEmpty()
        )
    }

    /**
     * Something falls in this hour for its day, by the app's own state of it: a likely hour does
     * not, a possible shower does ([WmoCode.ofDay], 6 dic 2026). Read only by [calm]'s «dry»,
     * which is a sentence about days: a day of possible showers is not a dry one.
     */
    private val HourlyForecast.isWet: Boolean get() = WmoCode.fallsInDay(condition.wmoCode)

    /** A missing chance meets no threshold (§1.1): it is not a zero, it is silence. */
    private val HourlyForecast.chance: Int get() = precipChancePct ?: -1

    /** Over the heat bar by its feels-like; a row without one (a cache from before) is not. */
    private val HourlyForecast.isHot: Boolean get() = feelsLikeC?.let { it >= HEAT_FEELS_C } == true
}
