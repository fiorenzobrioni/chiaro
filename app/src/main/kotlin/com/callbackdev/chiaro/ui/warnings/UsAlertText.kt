package com.callbackdev.chiaro.ui.warnings

import android.content.Context
import androidx.annotation.StringRes
import com.callbackdev.chiaro.R
import com.callbackdev.chiaro.domain.warnings.AwarenessWindow
import com.callbackdev.chiaro.domain.warnings.UsAlert
import com.callbackdev.chiaro.domain.warnings.UsAlertClass
import com.callbackdev.chiaro.domain.warnings.UsHazard
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * The words for the National Weather Service's alerts (27 dic 2026). In English they are the
 * service's own, «High Wind Watch», which is what the reader's radio and phone say too; in Italian
 * the class and the hazard are said («Preallerta: vento forte»), because «watch» and «warning» are
 * the two words that must not be guessed. A hazard the app has no word for keeps the service's name
 * in both. The text under it is quoted, never translated (VISION §8).
 */
object UsAlertText {

    /** «Warning», «Watch», «Advisory». */
    @StringRes
    fun kindRes(kind: UsAlertClass): Int = when (kind) {
        UsAlertClass.WARNING -> R.string.us_alert_warning
        UsAlertClass.WATCH -> R.string.us_alert_watch
        UsAlertClass.ADVISORY -> R.string.us_alert_advisory
    }

    @StringRes
    private fun hazardRes(hazard: UsHazard): Int? = when (hazard) {
        UsHazard.TORNADO -> R.string.us_hazard_tornado
        UsHazard.HURRICANE -> R.string.us_hazard_hurricane
        UsHazard.TROPICAL_STORM -> R.string.us_hazard_tropical_storm
        UsHazard.STORM_SURGE -> R.string.us_hazard_storm_surge
        UsHazard.TSUNAMI -> R.string.us_hazard_tsunami
        UsHazard.THUNDERSTORM -> R.string.us_hazard_thunderstorm
        UsHazard.FLASH_FLOOD -> R.string.us_hazard_flash_flood
        UsHazard.COASTAL_FLOOD -> R.string.us_hazard_coastal_flood
        UsHazard.FLOOD -> R.string.us_hazard_flood
        UsHazard.ICE -> R.string.us_hazard_ice
        UsHazard.FREEZING_FOG -> R.string.us_hazard_freezing_fog
        UsHazard.SNOW -> R.string.us_hazard_snow
        UsHazard.AVALANCHE -> R.string.us_hazard_avalanche
        UsHazard.WIND -> R.string.us_hazard_wind
        UsHazard.HEAT -> R.string.us_hazard_heat
        UsHazard.COLD -> R.string.us_hazard_cold
        UsHazard.FROST -> R.string.us_hazard_frost
        UsHazard.FOG -> R.string.us_hazard_fog
        UsHazard.FIRE -> R.string.us_hazard_fire
        UsHazard.DUST -> R.string.us_hazard_dust
        UsHazard.AIR -> R.string.us_hazard_air
        UsHazard.SURF -> R.string.us_hazard_surf
        UsHazard.OTHER -> null
    }

    /** The strings that are the service's own language: its names stand as they are there. */
    private fun quotes(context: Context): Boolean = context.getString(R.string.us_alert_language) == "en"

    fun name(context: Context, alert: UsAlert): String {
        val hazard = hazardRes(alert.hazard)?.takeUnless { quotes(context) } ?: return alert.event
        return context.getString(R.string.us_alert_name, context.getString(kindRes(alert.kind)), context.getString(hazard))
    }

    /** The service's own name, for the sheet, where the app said another. */
    fun original(context: Context, alert: UsAlert): String? = alert.event.takeIf { name(context, alert) != it }

    /**
     * Every alert once, the highest class first: «High Wind Watch», «Flood Watch»; in Italian a class
     * is said once with all it is for, «Preallerta: vento, inondazioni».
     */
    fun names(context: Context, alerts: List<UsAlert>): List<String> =
        alerts.groupBy { if (quotes(context) || hazardRes(it.hazard) == null) it.event else it.kind.name }.values.map { same ->
            val hazards = same.mapNotNull { hazardRes(it.hazard) }.distinct()
            if (hazards.size < 2) name(context, same.first())
            else context.getString(
                R.string.us_alert_name, context.getString(kindRes(same.first().kind)), hazards.joinToString { context.getString(it) }
            )
        }

    /** [alerts] by class, the highest first: what Alerts says large, and what it says under it. */
    fun byClass(alerts: List<UsAlert>): List<List<UsAlert>> =
        alerts.groupBy { it.kind }.values.sortedByDescending { it.first().level }

    /**
     * When [alerts] hold, for a surface that says them together: the hours they all share, else the
     * first one's with its name, «Allerta: vento, fino a domani alle 01:00». Without the name they
     * read as everybody's, and they are not: of 209 zones with more than one alert, one had them all
     * at the same hours (30 dic 2026).
     */
    fun leadWhen(
        context: Context, alerts: List<UsAlert>, now: Instant, zone: ZoneId, timeFmt: DateTimeFormatter, locale: Locale
    ): String {
        val hours = alerts.map { whenPhrase(context, it, now, zone, timeFmt, locale) }
        return if (hours.distinct().size == 1) hours.first().replaceFirstChar { it.titlecase(locale) }
        else "${name(context, alerts.first())}, ${hours.first()}"
    }

    /**
     * The pieces of a name a line may break between, each kept whole: after the class and after a
     * hazard's comma, never inside «mare mosso a riva»; an English name is one piece.
     */
    fun pieces(name: String): List<String> = name.split(PieceBreak)

    private val PieceBreak = Regex("(?<=[,:]) ")

    fun sentence(context: Context, alerts: List<UsAlert>): String = names(context, alerts).joinToString(" · ")

    /** «until 19:00», «from tomorrow at 13:00», «until further notice». */
    fun whenPhrase(context: Context, alert: UsAlert, now: Instant, zone: ZoneId, timeFmt: DateTimeFormatter, locale: Locale): String {
        val ends = alert.ends
        if (ends == null && !alert.onset.isAfter(now)) return context.getString(R.string.us_alert_open_ended)
        return AwarenessText.whenPhrase(context, window(alert), now, zone, timeFmt, locale)
    }

    /** The whole stretch, for the sheet. */
    fun range(context: Context, alert: UsAlert, today: LocalDate, zone: ZoneId, timeFmt: DateTimeFormatter, locale: Locale): String =
        if (alert.ends == null) context.getString(R.string.us_alert_open_ended).replaceFirstChar { it.titlecase(locale) }
        else AwarenessText.range(context, window(alert), today, zone, timeFmt, locale)

    private fun window(alert: UsAlert) = AwarenessWindow(alert.level, alert.onset, alert.ends ?: alert.expires)

    /**
     * The service's text with its lines joined: it breaks them at sixty-nine letters, for a printer,
     * and a phone breaks them again. The paragraphs and the points of a list stay, and no word changes.
     */
    fun unwrapped(text: String): String = text.lines().fold(StringBuilder()) { out, line ->
        val words = line.trim()
        when {
            words.isEmpty() -> if (!out.endsWith("\n\n") && out.isNotEmpty()) out.append(if (out.endsWith("\n")) "\n" else "\n\n")
            out.isEmpty() || out.endsWith("\n") -> out.append(words)
            words.startsWith("- ") || words.startsWith("* ") -> out.append('\n').append(words)
            else -> out.append(' ').append(words)
        }
        out
    }.toString().trim()
}
