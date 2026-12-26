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
        // The fog before sunrise (26 dic 2026), then the sky that opens over it.
        val earlyFog = sentence.earlyFog?.let { context.getString(R.string.day_sentence_early_fog, word(context, it)) }
        val (frostFirst, skyClauses) = skyWithFrost(context, sentence, skyToSay(context, sentence, rest))
        val then = earlyFog != null || (holds && night.isNotEmpty())
        val sky = skyClauses.mapIndexed { i, clause ->
            if (i == 0 && then) context.getString(R.string.day_sentence_then, clause) else clause
        }
        val clauses = listOfNotNull(nowToSay(context, sentence)) + night + listOfNotNull(frostFirst, earlyFog) + sky +
            falls.map { fall(context, it) } + storms(storm)
        if (clauses.isEmpty()) return null
        return clauses.mapIndexed { i, clause ->
            if (i == 0) clause.replaceFirstChar { it.titlecase(locale) } else clause
        }.joinToString(", ")
    }

    /**
     * The sky's clauses with the morning's frost among them (19.3; its place since 26 dic 2026,
     * until then the last clause): «brina al mattino», «gelo al mattino» when the night's air
     * freezes too. Inside the clause of a sky that is the morning's alone, «nebbia con gelo al
     * mattino»; before one that goes past the morning, as the first of the pair returned; right
     * after a sky that holds all day. Unsaid under a freezing fog of the morning, whose name says
     * it, as on the hero.
     */
    private fun skyWithFrost(
        context: Context,
        sentence: OpenDaySentence.Sentence,
        sky: List<String>
    ): Pair<String?, List<String>> {
        if (!sentence.frost) return null to sky
        val frost = context.getString(if (sentence.freeze) R.string.open_day_freeze else R.string.open_day_frost)
        val first = sentence.sky.getOrNull(sentence.skip)
        if (first?.code == WmoCode.RIME_FOG.code && DayPart.MORNING in first.parts) return null to sky
        return when {
            sentence.sky.size < 2 || first == null -> null to sky + frost
            first.parts == listOf(DayPart.MORNING) ->
                null to listOf(context.getString(R.string.day_sentence_with, word(context, first.code), frost)) + sky.drop(1)
            else -> frost to sky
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

    /** The sky's clauses as the sentence says them: without the stretches the sky's word for now
     * says already ([OpenDaySentence.Sentence.skip], 9 dic 2026). */
    private fun skyToSay(context: Context, sentence: OpenDaySentence.Sentence, rest: Boolean): List<String> =
        sky(context, sentence.sky, alone = sentence.falls.isEmpty() && sentence.storm == null && sentence.earlyFog == null, rest = rest)
            .drop(sentence.skip)

    /** The sky's word for now, first, where the surface has none of its own (9 dic 2026): the
     * hero's word, on a card or in the morning summary. */
    private fun nowToSay(context: Context, sentence: OpenDaySentence.Sentence): String? =
        sentence.nowCode?.takeIf { sentence.sayNow }?.let { word(context, it) }

    /**
     * The words TalkBack says for a week row's wet marks on the rows the sentence speaks for
     * (committente, 31 ott 2026; §4.6, every mark has its word): what falls as the sentence says
     * it, by the part of the day up to the third day and without when beyond, and not the
     * possibilities, which draw no mark. Untimed, a clause the day's label already names would
     * repeat the label and is left out; «qualche goccia» under a label that is a sky stays. Null
     * when nothing is left.
     */
    fun marks(context: Context, sentence: OpenDaySentence.Sentence?): String? {
        val clauses = sentence?.falls.orEmpty()
            .filter { it.register != Register.POSSIBLE && (it.timed || it.register == Register.LIGHT) }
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
            val word = word(context, stretch.code)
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
                // Freezing rain is a possibility here as in the hero's sentence (26 dic 2026).
                val ice = WmoCode.entries.any { it.word == fall.word && it.phase == WmoCode.Phase.FREEZING }
                (if (ice) WeatherText.possibleIce(context, name) else name).lowered()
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

    private fun word(context: Context, code: Int): String = context.getString(WeatherText.condition(code)).lowered()

    private fun String.lowered(): String = replaceFirstChar { it.lowercase(Locale.getDefault()) }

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
