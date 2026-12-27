package com.callbackdev.chiaro.ui.today

import com.callbackdev.chiaro.domain.AlertEngine
import com.callbackdev.chiaro.domain.ConditionWord
import com.callbackdev.chiaro.domain.DayPart
import com.callbackdev.chiaro.domain.WeatherStateEngine
import com.callbackdev.chiaro.domain.WmoCode
import com.callbackdev.chiaro.domain.model.HourlyForecast

/**
 * The open day's sentence (committente, 31 ott 2026; PLANNING, «La frase del giorno aperto»):
 * the shape of a day of the week in words, what its ribbon draws — «Nuvoloso al mattino,
 * sereno dal pomeriggio, pioggia in serata». Language-free like [HeadlineEngine]: this decides
 * what the sentence says, [OpenDaySentenceText] spells it.
 *
 * The rules it was approved with, each kept here:
 *
 * - **No number.** The amounts, the gust and the UV are the facts under it.
 * - **The same states as the row's icon and ribbon**, so it cannot contradict them. The sky
 *   is read the way the day's label reads it (STATES §6, step 3) on each part of the day; a
 *   sky that holds all day takes the label's own word. What falls is the hours' own states,
 *   the ribbon's wet marks. A wet hour that did not earn the day (the label is a sky) is
 *   [Register.LIGHT], «qualche goccia», never «Pioggia» under an icon that says «Nuvoloso».
 *   A label that says something falls with no wet hour on the row to say it of (the label
 *   reads the provider's slots, the row its own hours: they part by an hour at the day's
 *   edge) draws no sentence rather than one that contradicts the icon.
 * - **Vaguer far out, as measured.** What falls was to be said by the hour («dalle 17:00
 *   alle 20:00») as far out as an hour is right two times in three, and by the part of the day
 *   beyond. Against the METARs of 26 airports in two periods the hour is right 65% of the time
 *   already tomorrow, under the bar, so no row says the hour. The part of the day («nel
 *   pomeriggio») holds the bar up to the third day and not from the fourth, where «it falls
 *   that day» still does: the last three rows say what falls without when ([TIMED_UNTIL_LEAD],
 *   the committente's decision on those numbers). Three runs or more are «a tratti».
 * - **The day's possible storm is its last clause** (Fase 17.5, 19 nov 2026): «possibile qualche
 *   temporale nel pomeriggio», from the day's own field, never from an hour's state — no hour
 *   of such a day is a storm, or the code would have spoken and the field would be empty.
 * - **What the icon draws comes first** (26 dic 2026, the committente, after the review of the icon
 *   and the sentences): where the row's icon is something falling, that opens the sentence, and the
 *   sky follows for the parts it does not fall in, «Pioggia in serata, prima quasi sereno». Until
 *   then the sky came first on seven wet days in ten, 32 letters before the first word of the rain
 *   ([Sentence.lead]). Under an icon that is a sky the sky still opens.
 * - **Three clauses at the most** ([MAX_SAID], the same day): one day in eleven had four or more. The
 *   sky is what gives way, first where something falls, then the evening's; the strip draws it all.
 * - **The morning's ground frost is said with the morning's sky** (Fase 19.3, committente, 2 dic
 *   2026; the last clause until 26 dic 2026, when [OpenDaySentenceText] put the night first):
 *   «brina al mattino», on tomorrow's row only, where the rule is measured
 *   ([WeekDay.frost]); «gelo al mattino» when the night's air freezes too (12 dic 2026,
 *   [WeekDay.freeze]), the word the hero and the evening summary use for that night.
 * - **Not a closed row**: the caller's to keep (TodayWeek). **Today's row says it too** since
 *   7 dic 2026 (committente; PLANNING, «La frase sulla riga di oggi e la riga della sera
 *   dell'hero»), changing rule 4 of 31 ott 2026: on the hours still ahead and the rest of the
 *   day's label, by the part of the day like the others, its parts gone by unsaid. Measured
 *   that way on 6 dic 2026: what falls right 79–91% with its part, the sky in two stretches
 *   61–65% from the morning, 52–57% from 13:00 (written there, with the slices).
 */
object OpenDaySentence {

    /**
     * The last lead day whose falls say their part of the day (committente, 31 ott 2026, on the
     * numbers of PLANNING «La frase del giorno aperto»): «nel pomeriggio» is right 78%, 72% and
     * 68% of the time on days 1 to 3 (the third 67.0% in winter, 71.4% in October), and 64%,
     * 59% and 57% on days 4 to 6, under the two thirds the hour was held to, where «it falls
     * that day» is still right 80%, 74% and 70%. Tomorrow is lead 1.
     */
    const val TIMED_UNTIL_LEAD = 3

    /** Three runs or more are a broken day: «a tratti». */
    private const val SCATTERED_RUNS = 3

    /** Past this many clauses, what falls is one clause in the day's heaviest word: a sentence
     * never turns into a list. */
    private const val MAX_CLAUSES = 2

    /** The clauses a sentence may have in all (26 dic 2026); a sky under an icon of its own keeps one. */
    internal const val MAX_SAID = 3

    /** One stretch of sky: [code]'s word over consecutive [parts] ([DayPart], on the place's
     * clock: the day's possible storm cuts the day in the same places). */
    data class Sky(val code: Int, val parts: List<DayPart>, val possible: Boolean = false)

    enum class Register {
        /** What the hours' states call it: the day's label says something falls. */
        FULL,

        /** A wet hour under a label that is a sky: «qualche goccia», «qualche fiocco». */
        LIGHT,

        /** A possibility (1061, 1071, 1080, 1095): never wet. A day whose label its possible
         * showers earn wears «Rovesci» ([com.callbackdev.chiaro.domain.WmoCode.ofDay]) and says
         * «rovesci possibili» with the parts they may come in: the day's shower, the hours'
         * window. */
        POSSIBLE
    }

    /**
     * Something falling, or possible, over [parts] (in order, contiguous or not): [word] is the
     * heaviest of its hours' states, the one the strip's icons wear; [phase] picks the light
     * register's drop or flake. Untimed ([timed] false, the rows past [TIMED_UNTIL_LEAD]) it is
     * said without its parts.
     */
    data class Fall(
        val word: ConditionWord,
        val phase: WmoCode.Phase,
        val register: Register,
        val parts: List<DayPart>,
        val scattered: Boolean = false,
        val timed: Boolean = true
    ) {
        /** A fall said over the whole day, steady: the sky under it goes without saying. An
         * untimed one says no «tutto il giorno», and keeps the sky in front of it. */
        val allDay: Boolean get() = timed && !scattered && parts.size == DayPart.entries.size
    }

    /**
     * The day's possible storm (Fase 17.5): the [parts] of the day in which one is possible
     * though no hour is a storm, said with them when [timed], as a fall is.
     */
    data class Storm(val parts: List<DayPart>, val timed: Boolean)

    /**
     * [sky] is empty when a steady fall takes the whole day; [falls] when nothing falls;
     * [storm] null when no storm is possible beyond what the hours say.
     *
     * The last three are a quiet morning's turn ([turn], 9 dic 2026). [skip] is the leading
     * stretches of [sky] the sky's word for now says already, left unsaid; [nowCode] is the code
     * of that word, the hero's ([com.callbackdev.chiaro.domain.model.CurrentConditions.condition]);
     * [sayNow] says it first, on a surface that has no such word of its own: a card with no line
     * for the sky, the morning summary. «Velato, nuvoloso in serata» there, «Nuvoloso in serata»
     * under the hero's «Velato».
     */
    data class Sentence(
        val sky: List<Sky>,
        val falls: List<Fall>,
        val storm: Storm? = null,
        val frost: Boolean = false,
        val skip: Int = 0,
        val nowCode: Int? = null,
        val sayNow: Boolean = false,
        /** The night's air freezes too (12 dic 2026): «gelo al mattino» for [frost]'s «brina». */
        val freeze: Boolean = false,
        /** The row's icon is something falling (26 dic 2026): what falls opens the sentence. */
        val lead: Boolean = false
    )

    /** The sentence of a row of the week, as its open segment prints it. */
    fun of(row: WeekDay, timed: Boolean): Sentence? =
        of(row.forecast.condition.wmoCode, row.hours, timed, row.storm, row.frost, row.freeze, row.icon.wmoCode)

    /**
     * The rest of today as the hero says it on a quiet morning (committente, 9 dic 2026;
     * PLANNING, «La frase del mattino e il gelo della sera»): today's row's [sentence] when the
     * day still changes — a second stretch of sky, or something falling too little for a rung
     * of its own — and null when it holds one sky with nothing falling, which the quiet sentence
     * says better («Asciutto per i prossimi 7 giorni…»).
     *
     * What the reader is in is the hero's, whose word is [nowCode]'s ([Sentence.skip]): the
     * stretch of sky that holds the part of the day [now] is in is left unsaid, and so is a
     * stretch after it, or before the morning, that the same word names. Under «Nuvoloso»,
     * «Coperto al mattino, quasi sereno dal pomeriggio» named the same sky twice in two words;
     * «Quasi sereno dal pomeriggio» says only what is coming, and «Nuvoloso in serata» under
     * «Nuvoloso» would say a change that is none. A day with nothing left to say once those are
     * gone has no turn. Before the morning (the night's hours belong to no stretch) the morning
     * is still to come, and is said unless it is the sky of now.
     */
    fun turn(sentence: Sentence?, now: java.time.LocalDateTime, nowCode: Int): Sentence? {
        sentence ?: return null
        if (sentence.sky.size < 2 && sentence.falls.isEmpty()) return null
        val part = DayPart.of(now)
        val word = ConditionWord.of(nowCode)
        var skip = if (sentence.sky.firstOrNull()?.parts?.contains(part) == true) 1 else 0
        while (skip < sentence.sky.size && ConditionWord.of(sentence.sky[skip].code) == word) skip++
        if (skip == sentence.sky.size && sentence.falls.isEmpty() && sentence.storm == null) return null
        return sentence.copy(skip = skip, nowCode = nowCode)
    }

    /**
     * The sentence of a day whose label is [dayCode] and whose hours are [day] (one local day,
     * in order, each with whether the sun is down), its falls with their part of the day when
     * [timed] (a lead day up to [TIMED_UNTIL_LEAD]) and without it, in one clause, otherwise.
     * [storm] is the day's possible storm ([com.callbackdev.chiaro.domain.model.DailyForecast.
     * possibleStorm]), its last clause, timed as the falls are: «nel pomeriggio» is right on 91%
     * of the days a storm comes (STATES §11), measured on the first day; up to the third it holds
     * the bar the falls were held to, and past it the clause has no when, as theirs has none.
     * Null when it has nothing true to say: no hours, no sky to read, or a label the hours
     * cannot back.
     */
    fun of(
        dayCode: Int,
        day: List<StripHour>,
        timed: Boolean = true,
        storm: List<DayPart> = emptyList(),
        frost: Boolean = false,
        freeze: Boolean = false,
        /** What the row draws ([WeekDay.icon]): the sky it names, where it is one, is the sentence's
         * when that holds all day. The falls are the whole day's, its night's too. */
        icon: Int = dayCode
    ): Sentence? {
        if (day.isEmpty()) return null
        val hours = day.map { it.hour }
        fun falls(code: Int) = WmoCode.of(code)?.let { it.isPrecipitation || it.hazard != null } == true
        // The day's state or its drawing: the two are read on hours that part by one at midnight.
        val drawnFalls = falls(icon)
        val stateFalls = drawnFalls || falls(dayCode)

        val wetHours = hours.filter { WmoCode.isPrecipitation(it.condition.wmoCode) }
        val broken = runs(wetHours) >= SCATTERED_RUNS
        // A day whose night alone earned the label (26 dic 2026, the committente): the night's rain
        // keeps its word, and from six on, under an icon that is a sky, it is «qualche goccia».
        // Until then the night lent its register to the day, «Rovesci nel pomeriggio» under a cloud.
        val (nightHours, dayHours) = wetHours.partition { DayPart.of(it.time) == DayPart.NIGHT }
        val wet = if (stateFalls && !drawnFalls && timed && nightHours.isNotEmpty() && dayHours.isNotEmpty()) {
            inParts(nightHours, wet = true, broken = broken, timed) + inParts(dayHours, wet = false, broken = broken, timed)
        } else {
            inParts(wetHours, wet = if (timed && dayHours.isNotEmpty()) drawnFalls else stateFalls, broken = broken, timed)
        }
        val stormParts = wetHours.filter { danger(it)?.hazard == AlertEngine.SevereBucket.THUNDER }.map { DayPart.of(it.time) }
        val possible = hours.filter { WmoCode.of(it.condition.wmoCode)?.let { w -> w.likely || w == WmoCode.THUNDERSTORM_POSSIBLE } == true }
            // A possibility of rain beside rain that falls is the same rain said twice; a
            // possible thunderstorm is a hazard of its own, said unless the same part of the day
            // has a storm (26 dic 2026: «temporale in serata, temporali possibili in serata»).
            .filter {
                if (it.condition.wmoCode == WmoCode.THUNDERSTORM_POSSIBLE.code) DayPart.of(it.time) !in stormParts
                else wet.isEmpty()
            }
        val falls = wet + inParts(possible, wet = null, broken = false, timed)
        if (falls.isEmpty() && drawnFalls) return null

        // Steady over every part, in one clause or in more («neve fitta nella notte, neve dal
        // mattino alla sera»): the sky under it goes without saying.
        val steady = !broken && falls.filter { it.timed && it.register == Register.FULL }.flatMap { it.parts }.toSet().size == DayPart.entries.size
        val sky = if (steady) emptyList() else fogAhead(sky(icon, day), hours.first())
        val possibleStorm = storm.takeIf { it.isNotEmpty() }?.let { Storm(it, timed) }
        if (sky.isEmpty() && falls.isEmpty() && possibleStorm == null && !frost) return null
        return Sentence(sky, falls, possibleStorm, frost, freeze = frost && freeze, lead = drawnFalls && falls.isNotEmpty())
    }

    /** How many runs of consecutive hours [wet] makes, by the instant as the ribbon's marks
     * are spoken ([DaylightPhases.wetRuns]): the night a zone falls back holds 02:00 twice. */
    private fun runs(wet: List<HourlyForecast>): Int =
        if (wet.isEmpty()) 0 else 1 + wet.zipWithNext().count { (a, b) -> b.at.isAfter(a.at.plusSeconds(3_600)) }

    /**
     * [hours] said by the parts of the day they fall in: each part takes the word of its hours,
     * and parts of one word are one clause. Untimed, they are always one: «neve, pioggia» with no
     * when to tell them apart would be a list, «pioggia e neve» is the day. [wet] is whether the
     * label says something falls, null for the possibilities.
     *
     * **A danger is said of its own parts and no other** (committente, 26 dic 2026). Past
     * [MAX_CLAUSES] the clauses were one, in the day's heaviest word, over every part something
     * fell in: one hour of heavy snow was «neve fitta tutto il giorno», one of a storm «temporale
     * dalla notte alla sera», 44 of the 304 clauses that named a danger over a year's three
     * periods at 26 airports. Now the clauses that become one are the others', and the dangers',
     * when they alone are too many, by kind and in the name true of all of them.
     */
    private fun inParts(hours: List<HourlyForecast>, wet: Boolean?, broken: Boolean, timed: Boolean): List<Fall> {
        if (hours.isEmpty()) return emptyList()
        val byPart = hours.groupBy { DayPart.of(it.time) }.toSortedMap()
        if (!timed) return listOf(hours.fall(wet, byPart.keys.toList(), scattered = broken).copy(timed = false))
        fun clauses(parts: Map<DayPart, List<HourlyForecast>>): List<Group> =
            parts.entries.fold(emptyList()) { said, (part, inPart) ->
                val last = said.lastOrNull()?.takeIf { it.hours.word() == inPart.word() }
                if (last == null) said + Group(inPart, listOf(part))
                else said.dropLast(1) + Group(last.hours + inPart, last.parts + part)
            }
        val (inDanger, others) = byPart.entries.partition { (_, inPart) -> inPart.any { danger(it) != null } }
        val dangers = clauses(inDanger.associate { it.toPair() }).let { said ->
            if (said.size <= MAX_CLAUSES) said
            else said.groupBy { it.hours.mapNotNull(::danger).maxBy { code -> code.severity }.hazard!! }
                .map { (kind, ofKind) -> Group(ofKind.flatMap { it.hours }, ofKind.flatMap { it.parts }, general(kind).takeIf { ofKind.size > 1 }) }
        }
        val plain = clauses(others.associate { it.toPair() }).let { said ->
            if (said.size < 2 || dangers.size + said.size <= MAX_CLAUSES) said
            else listOf(Group(said.flatMap { it.hours }, said.flatMap { it.parts }))
        }
        return (dangers + plain).sortedBy { it.parts.first() }.map {
            // A broken day is «a tratti» in the clauses that are broken themselves (26 dic 2026):
            // one hour of drizzle in the afternoon is not.
            it.hours.fall(wet, it.parts, scattered = broken && runs(it.hours) > 1, name = it.name)
        }
    }

    /** The hours of one clause and the parts it says, in [name] where their own word would not do. */
    private class Group(val hours: List<HourlyForecast>, val parts: List<DayPart>, val name: ConditionWord? = null)

    /** The code of an hour that is a danger, null for any other. */
    private fun danger(hour: HourlyForecast): WmoCode? = WmoCode.of(hour.condition.wmoCode)?.takeIf { it.hazard != null }

    /** The name true of every hour of a [kind] of danger, as the hero's for a run that changes word. */
    private fun general(kind: AlertEngine.SevereBucket): ConditionWord = when (kind) {
        AlertEngine.SevereBucket.THUNDER -> ConditionWord.THUNDERSTORM
        AlertEngine.SevereBucket.ICE -> ConditionWord.FREEZING_RAIN
        AlertEngine.SevereBucket.RAIN -> ConditionWord.RAIN_HEAVY
        AlertEngine.SevereBucket.SNOW -> ConditionWord.SNOW_HEAVY
        AlertEngine.SevereBucket.WIND -> error("a gale has no code of its own")
    }

    /** The clause a group of hours makes. A hazard keeps its own word in every register:
     * ice and storms are never «qualche goccia». */
    private fun List<HourlyForecast>.fall(
        wet: Boolean?,
        parts: List<DayPart>,
        scattered: Boolean,
        name: ConditionWord? = null
    ): Fall {
        val word = name ?: word()
        val hazard = any { danger(it) != null }
        val register = when {
            wet == null -> Register.POSSIBLE
            wet || hazard -> Register.FULL
            else -> Register.LIGHT
        }
        return Fall(word, phase(), register, parts, scattered)
    }

    /**
     * The word a group of hours goes by: a hazard first, by severity (ice and storms are
     * named whatever else falls, as the day's label names them); rain and snow in one
     * group are «pioggia e neve»; otherwise the heaviest state's word.
     */
    private fun List<HourlyForecast>.word(): ConditionWord {
        val codes = mapNotNull { WmoCode.of(it.condition.wmoCode) }
        codes.filter { it.hazard != null }.maxByOrNull { it.severity }?.let { return it.word }
        val phases = codes.filter { it.isPrecipitation }.map { it.phase }.toSet()
        if (WmoCode.Phase.MIXED in phases || (WmoCode.Phase.FROZEN in phases && WmoCode.Phase.LIQUID in phases)) {
            return ConditionWord.RAIN_AND_SNOW
        }
        return codes.maxBy { it.severity }.word
    }

    /** Frozen when only snow falls, for the light register's flake; otherwise what falls. */
    private fun List<HourlyForecast>.phase(): WmoCode.Phase {
        val phases = mapNotNull { WmoCode.of(it.condition.wmoCode)?.phase }.filter { it != WmoCode.Phase.NONE }.toSet()
        return when {
            phases == setOf(WmoCode.Phase.FROZEN) -> WmoCode.Phase.FROZEN
            WmoCode.Phase.FREEZING in phases -> WmoCode.Phase.FREEZING
            phases.isEmpty() -> WmoCode.Phase.NONE
            WmoCode.Phase.FROZEN in phases -> WmoCode.Phase.MIXED
            else -> phases.first()
        }
    }

    /**
     * The sky of the morning, the afternoon and the evening, and neighbouring parts of one
     * look as one stretch: the sun's (clear and mostly clear), the sun and cloud's, the
     * grey's, the fog's. Clear to mostly clear is not a change a reader looks up for.
     *
     * A part's sky is read the way the day's label reads the day's (STATES §6, step 3): **the
     * daylight's hours vote** in the morning and the afternoon, as the label counts only
     * those — the hours before sunrise are the night's, and two of them, overcast at 6 and
     * 7, made «Coperto al mattino» of a morning whose four hours of light had sun in them
     * (the README's Milan, 26 Sep 2026). The evening keeps all its hours: it is the evening
     * dark or light, and in winter it has no daylight to vote. A part with no hour of light
     * (the polar night) votes with all of them. A wet or possible hour votes with its own
     * cloud. The most frequent look wins, ties to the lighter (fog excepted), as the label's own
     * tie goes since 23 nov 2026; then within it the most frequent word, ties to the heavier
     * (clear against mostly clear, a veil against either: not measured, and the same look).
     *
     * A sky that holds all day says the label's own word when the label is a sky, so the
     * sentence and the icon never name two skies.
     */
    private fun sky(dayCode: Int, day: List<StripHour>): List<Sky> {
        val parts = DayPart.SKY.mapNotNull { part ->
            val inPart = day.filter { DayPart.of(it.hour.time) == part }
            val voters = if (part == DayPart.EVENING) inPart else inPart.filter { !it.night }.ifEmpty { inPart }
            voters.takeIf { it.isNotEmpty() }?.let { part to it.map { h -> skyOf(h.hour) } }
        }
        if (parts.isEmpty()) return emptyList()
        val stretches = mutableListOf<Stretch>()
        parts.forEach { (part, skies) ->
            val look = look(mostFrequent(skies))
            val previous = stretches.lastOrNull()
            if (previous != null && previous.look == look) {
                previous.parts += part
                previous.skies += skies
            } else {
                stretches += Stretch(look, mutableListOf(part), skies.toMutableList())
            }
        }
        if (stretches.size == 1) {
            val code = dayCode.takeIf { WmoCode.of(it)?.let { w -> w.phase == WmoCode.Phase.NONE && w.hazard == null } == true }
                ?: mostFrequent(stretches.single().skies)
            return listOf(Sky(code, stretches.single().parts))
        }
        return stretches.map { Sky(mostFrequent(it.skies), it.parts) }
    }

    /**
     * A fog that has not begun is a possibility (27 dic 2026, `docs/STATES.md` §7, «A fact or a
     * possibility»): in the evening it is seen 48% of the time, and one that begins in the morning
     * 37%. The «nebbia al mattino» of a day ahead is seen on 63%, with the fogs the night has
     * already made: it says the same, because the hero says that fog on the same page. A fact stay
     * the fog now is in — today's row starts at [first], the hour under way — and a day that is fog
     * from end to end, which has the icon's word and no part.
     */
    private fun fogAhead(sky: List<Sky>, first: HourlyForecast): List<Sky> {
        if (sky.size < 2) return sky
        val underWay = first.time.hour > 0 && WmoCode.isFog(first.condition.wmoCode)
        return sky.mapIndexed { i, s -> s.copy(possible = WmoCode.isFog(s.code) && !(i == 0 && underWay)) }
    }

    /** The sky an hour shows: its own state when that is a sky or a fog, otherwise the one
     * its cloud makes by the light its layers take (rule 6), as the day's label reads it. */
    private fun skyOf(hour: HourlyForecast): Int {
        val code = WmoCode.of(hour.condition.wmoCode)
        return if (code != null && code.phase == WmoCode.Phase.NONE && code.hazard == null) code.code
        else WeatherStateEngine.skyOf(hour.cloudCoverPct, hour.cloudLayers)
    }

    /**
     * The most frequent look; within it the most frequent word, ties to the heavier.
     *
     * Two looks that tie go to the LIGHTER since 23 nov 2026 (committente; PLANNING, «Le tre
     * cose del 23 nov 2026»): two hours of sun and cloud and two grey ones said «Overcast» over
     * a morning whose strip showed the sun, the sentence denying its own icons. Measured on the
     * daylight of the first day against the satellite (`analyze_against_metar.py --sky-ties`):
     * in the parts that tie, the satellite sees the look said in 60.5% of the hours with the
     * lighter against 25.6% with the heavier in the summer of 2026, 46.8% against 32.9% in
     * October. Fog still wins a tie: it was not measured, and it is a warning before it is a sky.
     */
    private fun mostFrequent(skies: List<Int>): Int {
        val look = skies.groupingBy(::look).eachCount()
            .maxWith(compareBy({ it.value }, { it.key == Look.FOG }, { -it.key.ordinal })).key
        return skies.filter { look(it) == look }.groupingBy { it }.eachCount()
            .maxWith(compareBy({ it.value }, { WmoCode.of(it.key)?.severity ?: -1 })).key
    }

    private enum class Look { SUN, SUN_AND_CLOUD, GREY, FOG }

    private class Stretch(val look: Look, val parts: MutableList<DayPart>, val skies: MutableList<Int>)

    private fun look(code: Int): Look = when {
        WmoCode.isFog(code) -> Look.FOG
        code == WmoCode.OVERCAST.code -> Look.GREY
        code == WmoCode.PARTLY_CLOUDY.code -> Look.SUN_AND_CLOUD
        else -> Look.SUN
    }
}
