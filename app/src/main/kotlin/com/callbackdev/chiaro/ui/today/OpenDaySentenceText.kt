package com.callbackdev.chiaro.ui.today

import android.content.Context
import androidx.annotation.StringRes
import com.callbackdev.chiaro.R
import com.callbackdev.chiaro.domain.DayPart
import com.callbackdev.chiaro.domain.WmoCode
import com.callbackdev.chiaro.ui.today.OpenDaySentence.Fall
import com.callbackdev.chiaro.ui.today.OpenDaySentence.Register
import com.callbackdev.chiaro.ui.today.OpenDaySentence.Sky
import java.util.Locale

/**
 * [OpenDaySentence] in words (31 ott 2026): the sky's stretches first, then what falls, except
 * what falls from the night on, which opens the sentence (26 dic 2026, [of]), one clause each, joined by commas, with no full stop, like the hero's sentence. The words of the
 * sky and of what falls are the app's own condition words, the ones the row's icon and the
 * strip's cells speak, lowered after the first clause; the times are the parts of the day, and
 * a fall past the third day has none: «Coperto, pioggia». The day's possible storm (17.5) is the
 * last clause: «Nuvoloso, pioggia nel pomeriggio, possibile qualche temporale nel pomeriggio».
 */
object OpenDaySentenceText {

    /**
     * **The night first** (26 dic 2026, the committente). A row's day starts at midnight, so its
     * night is the one before the morning; said after the evening, «quasi sereno in serata,
     * pioviggine gelata nella notte, gelo al mattino» was read as the night and the morning
     * after. So what falls from the night on, or a storm that may, comes before a sky told by its
     * parts, and what is the night's alone before any sky: «Pioggia nella notte, poi coperto».
     * The morning's frost stands with the morning's sky ([skyWithFrost]). In front of a sky that
     * holds, «Coperto, pioggia dalla notte al pomeriggio» names no later hour to be read after,
     * and a clause with no when (past the third day) has none to be misread.
     *
     * **Where the row's icon is something falling, that opens the sentence** ([leading], 26 dic 2026).
     *
     * [rest] is today's row (7 dic 2026), read on its hours still ahead: a sky that holds is
     * «sereno per il resto della giornata», never «tutto il giorno» over a morning gone by.
     */
    fun of(context: Context, sentence: OpenDaySentence.Sentence?, rest: Boolean = false): String? {
        sentence ?: return null
        val locale = Locale.getDefault()
        val holds = sentence.sky.size == 1
        fun fromNight(parts: List<DayPart>, timed: Boolean) = timed && DayPart.NIGHT in parts &&
            if (holds) parts.size == 1 else parts.size < DayPart.entries.size
        val (nightFalls, falls) = sentence.falls.partition { fromNight(it.parts, it.timed) }
        val (nightStorm, storm) = listOfNotNull(sentence.storm).partition { fromNight(it.parts, it.timed) }
        fun storms(of: List<OpenDaySentence.Storm>) = of.map { storm(context, it.parts, it.timed) }
        val night = nightFalls.map { fall(context, it) } + storms(nightStorm)
        val now = listOfNotNull(nowToSay(context, sentence))
        val clauses = if (sentence.lead) {
            now + leading(context, sentence, night, falls, storm)
        } else {
            val others = night.size + falls.size + storm.size
            val sky = skyWithFrost(context, sentence, skyToSay(context, sentence, rest, room = OpenDaySentence.MAX_SAID - others))
                .mapIndexed { i, clause ->
                    if (i == 0 && holds && night.isNotEmpty()) context.getString(R.string.day_sentence_then, clause) else clause
                }
            now + night + sky + falls.map { fall(context, it) } + storms(storm)
        }
        if (clauses.isEmpty()) return null
        return clauses.mapIndexed { i, clause ->
            if (i == 0) clause.replaceFirstChar { it.titlecase(locale) } else clause
        }.joinToString(", ")
    }

    /**
     * What falls first, then the sky (26 dic 2026, the committente): «Pioggia in serata, prima quasi
     * sereno», «Pioggia al mattino, poi nuvoloso», «Pioggia nel pomeriggio, per il resto sereno». The
     * row's icon is what falls, and the reader who opens the row on a drop looks for when.
     *
     * The sky is said of the parts nothing falls in; under a rain it goes without saying. «Prima» and
     * «poi» keep the order the clauses have lost: «Pioggia in serata, sereno al mattino» would read as
     * the next morning, the misreading that put the night first the same day. One sky on both sides,
     * or beside a fall with no when, is «per il resto»; two on one side keep their parts. The
     * morning's frost stands with the morning's sky, and after the night's rain where the morning is wet.
     * Past [OpenDaySentence.MAX_SAID] clauses the sky gives way, the shorter stretch first, a fog last.
     */
    private fun leading(
        context: Context,
        sentence: OpenDaySentence.Sentence,
        night: List<String>,
        falls: List<Fall>,
        storm: List<OpenDaySentence.Storm>
    ): List<String> {
        val wet = sentence.falls.filter { it.timed }.flatMap { it.parts }.toSet()
        val dry = sentence.sky.drop(sentence.skip)
            .map { it.copy(parts = it.parts - wet) }.filter { it.parts.isNotEmpty() }
        val morning = sentence.sky.firstOrNull { DayPart.MORNING in it.parts }
        val frost = context.getString(if (sentence.freeze) R.string.open_day_freeze else R.string.open_day_frost)
            .takeIf { sentence.frost && (morning?.code != WmoCode.RIME_FOG.code || morning.possible) }
        val frostWithSky = frost != null && dry.any { DayPart.MORNING in it.parts }
        val what = night + listOfNotNull(frost.takeUnless { frostWithSky }) + falls.map { fall(context, it) } +
            // In the one part something falls in, the storm has the same when.
            storm.map { storm(context, it.parts, it.timed && it.parts.toSet() != wet) }

        fun said(sky: Sky, part: Boolean): String {
            val word = word(context, sky)
            return when {
                frostWithSky && DayPart.MORNING in sky.parts -> withFrost(context, sky, frost!!)
                part -> context.getString(R.string.day_sentence_clause, word, and(context, parts(context, sky.parts)))
                else -> word
            }
        }
        // Around what falls by day: a night's rain has said its own hour, and opens the sentence.
        val byDay = (wet - DayPart.NIGHT).ifEmpty { wet }
        val before = if (byDay.isEmpty()) emptyList() else dry.filter { it.parts.last() < byDay.min() }
        val after = if (byDay.isEmpty()) emptyList() else dry.filter { it.parts.first() > byDay.max() }
        val one = dry.map { it.code }.distinct().size == 1
        val sky: List<Pair<Sky, String>> = when {
            // On and off over every part that has a sky: the sky between is still worth its word.
            dry.isEmpty() -> sentence.sky.singleOrNull()
                ?.takeIf { sentence.skip == 0 && sentence.falls.any(Fall::scattered) }
                ?.let { listOf(it to context.getString(R.string.day_sentence_otherwise, word(context, it))) }
                .orEmpty()
            one && before.size != dry.size && after.size != dry.size ->
                listOf(dry.first() to context.getString(R.string.day_sentence_otherwise, said(dry.first().copy(parts = dry.flatMap { it.parts }), part = false)))
            else -> dry.map { stretch ->
                stretch to when (stretch) {
                    in before -> said(stretch, part = before.size > 1 || stretch.possible).let {
                        when {
                            // «Prima possibile nebbia» would read as «as soon as possible».
                            stretch.possible -> it
                            before.size == 1 -> context.getString(R.string.day_sentence_before, it)
                            stretch == before.first() -> context.getString(R.string.day_sentence_before_first, it)
                            else -> it
                        }
                    }
                    in after -> said(stretch, part = after.size > 1).let {
                        if (stretch == after.first()) context.getString(R.string.day_sentence_then, it) else it
                    }
                    else -> said(stretch, part = true)
                }
            }
        }
        val room = (OpenDaySentence.MAX_SAID - what.size).coerceAtLeast(0)
        val kept = sky.sortedWith(compareBy({ !WmoCode.isFog(it.first.code) }, { -it.first.parts.size })).take(room).toSet()
        return what + sky.filter { it in kept }.map { it.second }
    }

    /**
     * The sky's clauses with the morning's frost among them (19.3; its place since 26 dic 2026,
     * until then the last clause): «brina al mattino», «gelo al mattino» when the night's air
     * freezes too. Inside the clause of a sky that is the morning's alone, «nebbia con gelo al
     * mattino»; before one that goes past the morning; right after a sky that holds all day.
     * Unsaid under a freezing fog of the morning, whose name says it, as on the hero.
     */
    private fun skyWithFrost(context: Context, sentence: OpenDaySentence.Sentence, sky: List<String>): List<String> {
        if (!sentence.frost) return sky
        val frost = context.getString(if (sentence.freeze) R.string.open_day_freeze else R.string.open_day_frost)
        val first = sentence.sky.getOrNull(sentence.skip)
        if (first?.code == WmoCode.RIME_FOG.code && !first.possible && DayPart.MORNING in first.parts) return sky
        return when {
            sentence.sky.size < 2 || first == null -> sky + frost
            first.parts == listOf(DayPart.MORNING) ->
                listOf(withFrost(context, first, frost)) + sky.drop(1)
            else -> listOf(frost) + sky
        }
    }

    /**
     * The turn of a quiet morning on a card of three short lines (committente, 9 dic 2026): one
     * clause, what falls when something does, else the first sky still to come — «Quasi sereno
     * dal pomeriggio» — after the sky's word for now when the card has no line of its own for
     * it ([OpenDaySentence.Sentence.sayNow]): «Velato, quasi sereno dal pomeriggio». The rest of
     * the sentence is the app's page.
     */
    fun brief(context: Context, sentence: OpenDaySentence.Sentence): String? {
        val clause = sentence.falls.firstOrNull()?.let { fall(context, it) }
            ?: skyToSay(context, sentence, rest = true).firstOrNull()
            ?: sentence.storm?.let { storm(context, it.parts, it.timed) }
            ?: return null
        return listOfNotNull(nowToSay(context, sentence), clause).joinToString(", ")
            .replaceFirstChar { it.titlecase(Locale.getDefault()) }
    }

    /**
     * The sky's clauses as the sentence says them: without the stretches the sky's word for now
     * says already ([OpenDaySentence.Sentence.skip], 9 dic 2026), and in the [room] the other clauses
     * leave (26 dic 2026): what goes is a stretch something falls all over, then the last one that is
     * no fog. Never the first, nor under two: the icon over it is a sky, and a day that changes
     * keeps its change.
     */
    private fun skyToSay(
        context: Context,
        sentence: OpenDaySentence.Sentence,
        rest: Boolean,
        room: Int = OpenDaySentence.MAX_SAID
    ): List<String> {
        val wet = sentence.falls.filter { it.timed }.flatMap { it.parts }
        val said = sentence.sky.zip(
            sky(context, sentence.sky, alone = sentence.falls.isEmpty() && sentence.storm == null, rest = rest)
        ).drop(sentence.skip).toMutableList()
        while (said.size > maxOf(room, 2)) {
            val later = said.drop(1)
            val goes = later.lastOrNull { (stretch, _) -> wet.containsAll(stretch.parts) }
                ?: later.lastOrNull { (stretch, _) -> !WmoCode.isFog(stretch.code) }
                ?: later.last()
            said.remove(goes)
        }
        return said.map { it.second }
    }

    /** The sky's word for now, first, where the surface has none of its own (9 dic 2026): the
     * hero's word, on a card or in the morning summary. */
    private fun nowToSay(context: Context, sentence: OpenDaySentence.Sentence): String? =
        sentence.nowCode?.takeIf { sentence.sayNow }?.let { word(context, it) }

    /**
     * The words TalkBack says for a week row's wet marks on the rows the sentence speaks for
     * (committente, 31 ott 2026; §4.6, every mark has its word): what falls as the sentence says
     * it, by the part of the day up to the third day and without when beyond, and not the
     * possibilities, which draw no mark. Untimed, a clause the row's icon already [named] would
     * repeat it and is left out; «qualche goccia» under an icon that is a sky stays, and so does a
     * night's rain the icon does not draw (26 dic 2026). Null when nothing is left.
     */
    fun marks(context: Context, sentence: OpenDaySentence.Sentence?, named: Boolean = true): String? {
        val clauses = sentence?.falls.orEmpty()
            .filter { it.register != Register.POSSIBLE && (it.timed || !named || it.register == Register.LIGHT) }
            .map { fall(context, it) }
        if (clauses.isEmpty()) return null
        return clauses.joinToString(", ").replaceFirstChar { it.titlecase(Locale.getDefault()) }
    }

    /**
     * The day's possible storm as a clause (Fase 17.5, 19 nov 2026): «possibile qualche temporale
     * nel pomeriggio», its parts said as the sentence says what falls («dal pomeriggio alla
     * sera», «al mattino e in serata»). No when past the third day ([timed] false), as a fall has
     * none there, and none when every part of the day is in it: «tutto il giorno» would read as a
     * storm all day, and the possibility is of an hour somewhere in it. Lower case, a clause; the
     * caller capitalizes it where it starts a line. Never «Temporali possibili», the word of an
     * hour the provider codes a storm (1095), which the day's possibility is not.
     */
    fun storm(context: Context, parts: List<DayPart>, timed: Boolean = true): String {
        val what = context.getString(R.string.storm_possible)
        if (!timed || parts.isEmpty() || parts.size == DayPart.entries.size) return what
        return context.getString(R.string.day_sentence_clause, what, and(context, parts(context, parts)))
    }

    /** [storm] starting a line: «Possibile qualche temporale nel pomeriggio». */
    fun stormLine(context: Context, parts: List<DayPart>, timed: Boolean = true): String =
        storm(context, parts, timed).replaceFirstChar { it.titlecase(Locale.getDefault()) }

    /**
     * The same for a card of three short lines (the widgets' brief register): «Possibile
     * temporale nel pomeriggio» for one part, «Possibile temporale oggi» for more, which would
     * not fit; what is left of today is the card's day.
     */
    fun stormBrief(context: Context, parts: List<DayPart>): String =
        parts.singleOrNull()?.let { context.getString(R.string.headline_storm_brief, context.getString(inPart(it))) }
            ?: context.getString(R.string.headline_storm_brief_today)

    /** The sky's clauses. A sky that holds all day is «tutto il giorno» on its own («per il
     * resto della giornata» on today's row, [rest]), and its bare word in front of what falls:
     * «Coperto, pioggia nel pomeriggio». */
    private fun sky(context: Context, sky: List<Sky>, alone: Boolean, rest: Boolean): List<String> {
        if (sky.size == 1) {
            val word = word(context, sky.single().code)
            val holds = if (rest) R.string.day_sentence_rest_of_day_of else R.string.day_sentence_all_day_of
            return listOf(if (alone) context.getString(holds, word) else word)
        }
        return sky.mapIndexed { i, stretch ->
            val word = word(context, stretch)
            val parts = stretch.parts
            val time = when {
                parts.size == 1 -> context.getString(inPart(parts.single()))
                i == 0 -> context.getString(untilPart(parts.last()))
                else -> context.getString(fromPart(parts.first()))
            }
            context.getString(R.string.day_sentence_clause, word, time)
        }
    }

    private fun fall(context: Context, fall: Fall): String {
        val what = when (fall.register) {
            Register.LIGHT -> context.getString(
                if (fall.phase == WmoCode.Phase.FROZEN) R.string.day_sentence_light_flakes
                else R.string.day_sentence_light_drops
            )
            else -> {
                val name = context.getString(WeatherText.condition(fall.word))
                // Freezing rain and the storm are possibilities here as in the hero's sentence (26 dic
                // 2026, WeatherText.severeAhead).
                val bucket = WmoCode.entries.firstOrNull { it.word == fall.word }?.hazard
                (if (bucket != null) WeatherText.severeAhead(context, bucket, fall.word) else name).lowered()
            }
        }
        if (!fall.timed) {
            return if (fall.scattered) context.getString(R.string.day_sentence_scattered_untimed, what) else what
        }
        val time = and(context, parts(context, fall.parts))
        return context.getString(
            if (fall.scattered) R.string.day_sentence_clause_scattered else R.string.day_sentence_clause,
            what, time
        )
    }

    /** The parts touched, as ranges: «nel pomeriggio», «dal mattino alla sera», «al mattino
     * e in serata»; all four are «tutto il giorno». */
    private fun parts(context: Context, parts: List<DayPart>): List<String> {
        if (parts.size == DayPart.entries.size) return listOf(context.getString(R.string.day_sentence_all_day))
        val ranges = mutableListOf<MutableList<DayPart>>()
        parts.sorted().forEach { part ->
            val last = ranges.lastOrNull()
            if (last != null && last.last().ordinal + 1 == part.ordinal) last += part else ranges += mutableListOf(part)
        }
        return ranges.map { range ->
            if (range.size == 1) context.getString(inPart(range.single()))
            else context.getString(
                R.string.day_sentence_range,
                context.getString(fromPart(range.first())),
                context.getString(toPart(range.last()))
            )
        }
    }

    private fun and(context: Context, items: List<String>): String = when (items.size) {
        0 -> ""
        1 -> items.single()
        else -> context.getString(R.string.day_sentence_and, items.dropLast(1).joinToString(", "), items.last())
    }

    /** The sky's word, a fog that has not begun as a possibility (27 dic 2026). */
    private fun word(context: Context, sky: Sky): String = word(context, sky.code).let {
        if (sky.possible) context.getString(R.string.day_sentence_possible, it) else it
    }

    /**
     * The morning's sky with its frost: «sereno con gelo al mattino». Before a fog that is only
     * possible the frost comes first and keeps its certainty: «gelo al mattino con possibile nebbia», the fog's plain name,
     * since «gelata» would say the frost twice.
     */
    private fun withFrost(context: Context, sky: Sky, frost: String): String =
        if (sky.possible) context.getString(R.string.day_sentence_with, frost, word(context, sky.copy(code = WmoCode.FOG.code)))
        else context.getString(R.string.day_sentence_with, word(context, sky), frost)

    private fun word(context: Context, code: Int): String = context.getString(WeatherText.condition(code)).lowered()

    private fun String.lowered(): String = replaceFirstChar { it.lowercase(Locale.getDefault()) }

    /** «nel pomeriggio», «dal pomeriggio alla sera»: [parts] as the sentences say them; empty for none. */
    internal fun whenIn(context: Context, parts: List<DayPart>): String =
        if (parts.isEmpty()) "" else and(context, parts(context, parts))

    /** «nel pomeriggio»: the part of the day as the sentences say it, for the hero's tomorrow too. */
    @StringRes
    internal fun inPartRes(part: DayPart): Int = inPart(part)

    @StringRes
    private fun inPart(part: DayPart): Int = when (part) {
        DayPart.NIGHT -> R.string.day_sentence_in_night
        DayPart.MORNING -> R.string.day_sentence_in_morning
        DayPart.AFTERNOON -> R.string.day_sentence_in_afternoon
        DayPart.EVENING -> R.string.day_sentence_in_evening
    }

    @StringRes
    private fun fromPart(part: DayPart): Int = when (part) {
        DayPart.NIGHT -> R.string.day_sentence_from_night
        DayPart.MORNING -> R.string.day_sentence_from_morning
        DayPart.AFTERNOON -> R.string.day_sentence_from_afternoon
        DayPart.EVENING -> R.string.day_sentence_from_evening
    }

    @StringRes
    private fun toPart(part: DayPart): Int = when (part) {
        // A range never ends where the day begins; the night's «to» is its «in».
        DayPart.NIGHT -> R.string.day_sentence_in_night
        DayPart.MORNING -> R.string.day_sentence_to_morning
        DayPart.AFTERNOON -> R.string.day_sentence_to_afternoon
        DayPart.EVENING -> R.string.day_sentence_to_evening
    }

    @StringRes
    private fun untilPart(part: DayPart): Int = when (part) {
        DayPart.NIGHT, DayPart.MORNING -> R.string.day_sentence_until_morning
        DayPart.AFTERNOON -> R.string.day_sentence_until_afternoon
        DayPart.EVENING -> R.string.day_sentence_until_evening
    }
}
