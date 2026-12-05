package com.callbackdev.chiaro.ui.warnings

import android.content.Context
import androidx.annotation.StringRes
import com.callbackdev.chiaro.R
import com.callbackdev.chiaro.domain.warnings.AwarenessHazard
import com.callbackdev.chiaro.domain.warnings.AwarenessWindow
import com.callbackdev.chiaro.domain.warnings.PlaceAwareness
import com.callbackdev.chiaro.domain.warnings.WarningLevel
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * The words for the Aeronautica Militare's awareness levels (Fase 20, 4 dic 2026), one
 * vocabulary for the row on Today and the sheet behind it, as [WarningText] is for the
 * Protezione Civile's.
 *
 * **Never the word «allerta».** The issuer's own CAP says its levels «non rappresentano i
 * messaggi di Allerta Ufficiali che vengono emessi dal Servizio Nazionale di Protezione
 * Civile»: they say how intense a phenomenon will be over a region, not what it will do to
 * the ground. So it is a «livello giallo per nebbia», with the region and the issuer beside
 * it, and «Allerta gialla» stays the Dipartimento's sentence.
 */
object AwarenessText {

    /** «nebbia» — the phenomenon, lower case, as it goes inside a sentence. */
    @StringRes
    fun hazardRes(hazard: AwarenessHazard): Int = when (hazard) {
        AwarenessHazard.WIND -> R.string.awareness_hazard_wind
        AwarenessHazard.SNOW_ICE -> R.string.awareness_hazard_snow_ice
        AwarenessHazard.THUNDERSTORM -> R.string.awareness_hazard_thunderstorm
        AwarenessHazard.FOG -> R.string.awareness_hazard_fog
        AwarenessHazard.HEAT -> R.string.awareness_hazard_heat
        AwarenessHazard.COLD -> R.string.awareness_hazard_cold
        AwarenessHazard.COASTAL -> R.string.awareness_hazard_coastal
        AwarenessHazard.FOREST_FIRE -> R.string.awareness_hazard_forest_fire
        AwarenessHazard.AVALANCHE -> R.string.awareness_hazard_avalanche
        AwarenessHazard.RAIN -> R.string.awareness_hazard_rain
        AwarenessHazard.FLOOD -> R.string.awareness_hazard_flood
        AwarenessHazard.RAIN_FLOOD -> R.string.awareness_hazard_rain_flood
    }

    /** «Livello giallo» — the level as a phrase that opens the sentence. */
    @StringRes
    private fun phraseRes(level: WarningLevel): Int = when (level) {
        WarningLevel.RED -> R.string.awareness_phrase_red
        WarningLevel.ORANGE -> R.string.awareness_phrase_orange
        else -> R.string.awareness_phrase_yellow
    }

    /** «Livello arancione», for a title or the hero's sentence (20.3). */
    fun phrase(context: Context, level: WarningLevel): String = context.getString(phraseRes(level))

    /** «vento e nebbia» — phenomena as they go inside a sentence, in the order given. */
    fun hazards(context: Context, hazards: List<AwarenessHazard>): String =
        list(context, hazards.map { context.getString(hazardRes(it)) })

    /**
     * «Livello arancione per vento, giallo per neve e ghiaccio e nebbia» — every phenomenon
     * still ahead, a clause a level, the highest first; or, when the region has entries and
     * none could be read, the sentence that says so.
     */
    fun sentence(context: Context, awareness: PlaceAwareness): String {
        if (awareness.hazards.isEmpty()) return context.getString(R.string.awareness_unread)
        return awareness.hazards.groupBy({ it.level }, { it.hazard }).entries
            .sortedByDescending { it.key }
            .mapIndexed { index, (level, hazards) ->
                val what = list(context, hazards.map { context.getString(hazardRes(it)) })
                if (index == 0) {
                    context.getString(R.string.warning_clause_first, context.getString(phraseRes(level)), what)
                } else {
                    context.getString(
                        R.string.warning_clause_more, context.getString(WarningText.levelWordRes(level)), what
                    )
                }
            }
            .joinToString(context.getString(R.string.warning_clause_join))
    }

    /** «vento», «vento e nebbia», «vento, nebbia e pioggia». */
    private fun list(context: Context, words: List<String>): String = when (words.size) {
        0 -> ""
        1 -> words.single()
        else -> words.dropLast(1).joinToString(context.getString(R.string.warning_clause_join)) +
            context.getString(R.string.warning_hazard_join) + words.last()
    }

    /**
     * When a window holds, from where the reader stands: «fino alle 13:00», «fino a domani
     * alle 13:00» for one under way, «dalle 20:00», «da domani alle 01:00» for one to come.
     * The hours are the PLACE's ([zone]), which for an Italian region is the issuer's too.
     */
    fun whenPhrase(
        context: Context,
        window: AwarenessWindow,
        now: Instant,
        zone: ZoneId,
        timeFmt: DateTimeFormatter,
        locale: Locale
    ): String {
        val today = now.atZone(zone).toLocalDate()
        return if (window.isOn(now)) {
            val end = shownEnd(window.expires, zone)
            val time = end.time?.format(timeFmt)
            when {
                time == null -> when (end.date) {
                    today -> context.getString(R.string.awareness_until_today_midnight)
                    today.plusDays(1) -> context.getString(R.string.awareness_until_tomorrow_midnight)
                    else -> context.getString(R.string.awareness_until_day_midnight, day(end.date, locale))
                }
                end.date == today -> context.getString(R.string.awareness_until_today, time)
                end.date == today.plusDays(1) -> context.getString(R.string.awareness_until_tomorrow, time)
                else -> context.getString(R.string.awareness_until_day, day(end.date, locale), time)
            }
        } else {
            val start = LocalDateTime.ofInstant(window.onset, zone)
            val time = start.format(timeFmt)
            when (start.toLocalDate()) {
                today -> context.getString(R.string.awareness_from_today, time)
                today.plusDays(1) -> context.getString(R.string.awareness_from_tomorrow, time)
                else -> context.getString(R.string.awareness_from_day, day(start.toLocalDate(), locale), time)
            }
        }
    }

    /**
     * A window whole, for the sheet: «Oggi, 01:00 – 13:00», «Oggi 20:00 – domani 13:00»,
     * «Oggi, 01:00 – mezzanotte».
     */
    fun range(
        context: Context,
        window: AwarenessWindow,
        today: LocalDate,
        zone: ZoneId,
        timeFmt: DateTimeFormatter,
        locale: Locale
    ): String {
        val start = LocalDateTime.ofInstant(window.onset, zone)
        val end = shownEnd(window.expires, zone)
        fun name(date: LocalDate) = when (date) {
            today -> context.getString(R.string.awareness_day_today)
            today.plusDays(1) -> context.getString(R.string.awareness_day_tomorrow)
            today.minusDays(1) -> context.getString(R.string.awareness_day_yesterday)
            else -> day(date, locale)
        }
        val from = name(start.toLocalDate())
        val until = end.time?.format(timeFmt) ?: context.getString(R.string.awareness_midnight)
        return if (start.toLocalDate() == end.date) {
            context.getString(
                R.string.awareness_range_one_day,
                from.replaceFirstChar { it.titlecase(locale) }, start.format(timeFmt), until
            )
        } else {
            context.getString(
                R.string.awareness_range_days,
                from.replaceFirstChar { it.titlecase(locale) }, start.format(timeFmt),
                name(end.date), until
            )
        }
    }

    /**
     * When a look was, from where the reader stands: «alle 10:42», «ieri alle 18:20», «gio 3
     * alle 18:20». It goes after «Letto» and «Ultima lettura» on Alerts (20.2).
     */
    fun at(
        context: Context,
        instant: Instant,
        today: LocalDate,
        zone: ZoneId,
        timeFmt: DateTimeFormatter,
        locale: Locale
    ): String {
        val local = LocalDateTime.ofInstant(instant, zone)
        val time = local.format(timeFmt)
        return when (local.toLocalDate()) {
            today -> context.getString(R.string.awareness_at_today, time)
            today.minusDays(1) -> context.getString(R.string.awareness_at_yesterday, time)
            else -> context.getString(R.string.awareness_at_day, day(local.toLocalDate(), locale), time)
        }
    }

    /**
     * When the levels were issued, from where the reader stands: «Emesso oggi alle 10:33»,
     * «Emesso ieri alle 18:20», «Emesso gio 3 alle 18:20». The sheet's second line under its
     * title (committente, 5 dic 2026): how old the reading is, before what it says. «Oggi»
     * is said, unlike in [at]: on a line of its own, «Emesso alle 10:33» leaves the day to
     * be guessed, and the day is what the line is there for.
     */
    fun issued(
        context: Context,
        instant: Instant,
        today: LocalDate,
        zone: ZoneId,
        timeFmt: DateTimeFormatter,
        locale: Locale
    ): String {
        val local = LocalDateTime.ofInstant(instant, zone)
        val time = local.format(timeFmt)
        return when (local.toLocalDate()) {
            today -> context.getString(R.string.awareness_issued_today, time)
            today.minusDays(1) -> context.getString(R.string.awareness_issued_yesterday, time)
            else -> context.getString(R.string.awareness_issued_day, day(local.toLocalDate(), locale), time)
        }
    }

    /**
     * When the levels were issued, as the card on Today says it after the issuer: «emesso
     * alle 10:33», «emesso ieri alle 18:20», «emesso gio 3 alle 18:20» (committente, 5 dic
     * 2026). The day only when it is not today, as the Protezione Civile's card says its
     * bulletin's («bollettino delle 07:40»): on the card the issuer is the subject and the
     * hour of today needs no day, where the sheet's line, standing alone, does ([issued]).
     */
    fun cardIssued(
        context: Context,
        instant: Instant,
        today: LocalDate,
        zone: ZoneId,
        timeFmt: DateTimeFormatter,
        locale: Locale
    ): String {
        val local = LocalDateTime.ofInstant(instant, zone)
        val time = local.format(timeFmt)
        return when (local.toLocalDate()) {
            today -> context.getString(R.string.awareness_card_issued_today, time)
            today.minusDays(1) -> context.getString(R.string.awareness_card_issued_yesterday, time)
            else -> context.getString(R.string.awareness_card_issued_day, day(local.toLocalDate(), locale), time)
        }
    }

    /**
     * [cardIssued] in the short register, for a card too narrow for it: «ore 10:33», «ieri
     * ore 18:20», «gio 3, 18:20», the Protezione Civile's card's ([WarningText.issuedShort]).
     * At 360dp «Aeronautica Militare, emesso alle 10:33» is 254dp of a 232dp line, and
     * «Aeronautica Militare, ore 10:33» is 199.
     */
    fun issuedShort(
        context: Context,
        instant: Instant,
        today: LocalDate,
        zone: ZoneId,
        timeFmt: DateTimeFormatter,
        locale: Locale
    ): String = WarningText.issuedShort(context, LocalDateTime.ofInstant(instant, zone), today, timeFmt, locale)

    /** Where a window ends: [time] null is the midnight that closes [date]. */
    private class End(val date: LocalDate, val time: LocalTime?)

    /**
     * The end as a reader says it. The issuer closes a window at :59 («12:59»), its way of
     * writing «until 13»: the minute after is the hour it means, and the one printed. At
     * 23:59 that hour is the midnight closing the day, said as a word and of that day:
     * «fino a dom 6 alle 00:00» names the day after the one the window covers.
     */
    private fun shownEnd(expires: Instant, zone: ZoneId): End {
        val local = LocalDateTime.ofInstant(expires, zone)
        return when {
            local.hour == 23 && local.minute == 59 -> End(local.toLocalDate(), null)
            local.hour == 0 && local.minute == 0 -> End(local.toLocalDate().minusDays(1), null)
            local.minute == 59 -> local.plusMinutes(1).let { End(it.toLocalDate(), it.toLocalTime().withSecond(0).withNano(0)) }
            else -> End(local.toLocalDate(), local.toLocalTime())
        }
    }

    private fun day(date: LocalDate, locale: Locale): String =
        date.format(DateTimeFormatter.ofPattern("EEE d", locale))
}
