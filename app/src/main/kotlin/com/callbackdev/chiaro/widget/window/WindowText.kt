package com.callbackdev.chiaro.widget.window

import android.content.Context
import android.text.format.DateFormat
import com.callbackdev.chiaro.R
import com.callbackdev.chiaro.domain.sky.Planet
import com.callbackdev.chiaro.ui.format.Formats
import com.callbackdev.chiaro.ui.sky.SkyText
import com.callbackdev.chiaro.ui.sky.meanCloud
import com.callbackdev.chiaro.ui.today.TodayUiState
import com.callbackdev.chiaro.ui.today.WeatherText
import com.callbackdev.chiaro.widget.WidgetModel
import com.callbackdev.chiaro.widget.dayOfMoment
import com.callbackdev.chiaro.widget.headline
import com.callbackdev.chiaro.widget.sentence
import java.time.Instant
import java.time.ZoneId
import java.util.Locale

/**
 * Every word the window prints, built off a [Context] so the card and the configuration
 * screen's preview say the same things. One sentence under the sky: at night the Sky
 * tab's own verdict for tonight with the numbers that decided it, or, when a bright moon
 * leaves no dark window, the fact of the moon; by day the next moment of light with its
 * verdict, as the Sky card names it; and, with no moment ahead, the day's sentence.
 *
 * A verdict the engine refused for want of fresh data is not printed (21 ott 2026, from the
 * device: six hours offline read «Not sure yet tonight» at 05:49, which blames the hour for
 * what was the data's age). The age is already in the corner; the sentence falls back to
 * what the phone computes on its own, the next moment's name and clock, which reaches this
 * card already without a verdict ([WidgetData.momentsFor] drops it for every card).
 */
internal object WindowText {

    /** The sentence at the foot of the picture. [withMoon] is false when the picture names the
     * moon itself: one moon number per card, the disc's. With the hour's weather on, the day's
     * headline as «In words» prints it (committente, 21 ott 2026): the line above says the
     * hour, this one what the day does next. On a quiet day there is no headline, and the
     * sky's sentence stays rather than repeat the word of the line above; a quiet morning that
     * still changes has its turn (9 dic 2026), which is what the day does next, without the
     * sky's word the line above says ([headline], not [sentence]). */
    fun caption(context: Context, model: WidgetModel, night: Boolean, at: Instant, withMoon: Boolean = true): String {
        val content = model.content ?: return ""
        if (model.look.windowWeather) headline(context, content, model.settings.units)?.let { return it }
        if (night) tonight(context, model, withMoon)?.let { return it }
        nextMoment(context, model, at)?.let { return it }
        return sentence(context, content, model.settings.units)
    }

    /**
     * Tonight, as the Sky tab judges it: null when the state has nothing to say about it. The
     * moon's number here is the night's middle, the one that decided the verdict, and the
     * same the Sky tab prints; [withMoon] false leaves it out, because the picture names the
     * moon with its phase of now and two numbers for one moon on one card read as a mistake.
     */
    fun tonight(context: Context, model: WidgetModel, withMoon: Boolean = true): String? {
        val tonight = model.tonight ?: return null
        val moon = tonight.moonIlluminationPct?.takeIf { withMoon }
        val verdict = tonight.verdict
        if (verdict?.isRefusedForData == true) return null
        // The night's dark window is over and the night is not (27 nov 2026): the hero's
        // statement, with the hours still to come, never «moonlit all night» of a night whose
        // first hour was dark.
        if (tonight.windowPassed) {
            val cloud = meanCloud(tonight.hours)
            return when {
                moon != null && cloud != null -> context.getString(R.string.window_passed_cloud, moon, cloud)
                moon != null -> context.getString(R.string.window_passed, moon)
                cloud != null -> context.getString(R.string.window_passed_cloud_named, cloud)
                else -> context.getString(R.string.window_passed_named)
            }
        }
        if (verdict != null) {
            val word = context.getString(SkyText.verdictWordRes(verdict.kind))
            val cloud = verdict.cloudPct
            return when {
                cloud != null && moon != null -> context.getString(R.string.window_tonight, word, cloud, moon)
                cloud != null -> context.getString(R.string.window_tonight_cloud, word, cloud)
                else -> context.getString(R.string.window_tonight_word, word)
            }
        }
        // No dark window tonight: the moon takes it. The facts, then.
        if (tonight.moonIlluminationPct != null) {
            // The hero's own number: the night's hours still to come ([meanCloud]).
            val cloud = meanCloud(tonight.hours)
            return when {
                moon != null && cloud != null -> context.getString(R.string.window_moonlit_cloud, moon, cloud)
                moon != null -> context.getString(R.string.window_moonlit, moon)
                cloud != null -> context.getString(R.string.window_moonlit_cloud_named, cloud)
                else -> context.getString(R.string.window_moonlit_named)
            }
        }
        return null
    }

    /**
     * «Golden hour at 18:36 · Great», «Sunrise tomorrow at 07:14» past midnight, «Dark window now»
     * of one already open, «Full moon, 24 Dec at 02:28» of one further on. Until 23 dic 2026 every
     * day that was not today read «tomorrow»: a full moon ten days away, and a window opened
     * the evening before.
     */
    fun nextMoment(context: Context, model: WidgetModel, at: Instant): String? {
        val next = model.moments.firstOrNull() ?: return null
        val zone = model.zone
        val name = context.getString(SkyText.shortNameRes(next.job.id))
        val clock = next.start.atZone(zone).format(
            Formats.timeFormatter(DateFormat.is24HourFormat(context), Locale.getDefault())
        )
        val today = at.atZone(zone).toLocalDate()
        val date = next.start.atZone(zone).toLocalDate()
        val line = when {
            next.inProgress -> context.getString(R.string.window_next_now, name)
            date == today -> context.getString(R.string.window_next_at, name, clock)
            date == today.plusDays(1) -> context.getString(R.string.window_next_tomorrow_at, name, clock)
            else -> context.getString(R.string.window_next_day_at, name, dayOfMoment(date, today), clock)
        }
        val verdict = next.verdict?.let { context.getString(SkyText.verdictWordRes(it.kind)) }
        return if (verdict != null) context.getString(R.string.window_next_verdict, line, verdict) else line
    }

    /** «20° · Overcast»: the hour's temperature and the sky's word, the Now card's own, for the
     * window's weather line (committente, 20 ott 2026). */
    fun weatherLine(context: Context, content: TodayUiState.Content, model: WidgetModel): String =
        context.getString(
            R.string.window_weather_line,
            Formats.temperature(content.report.current.tempC, model.settings.units.temperature, Locale.getDefault()),
            context.getString(WeatherText.condition(content.report.current.condition.wmoCode))
        )

    /**
     * «Looking SE at 21:30»: where the window faces and the hour its sky is drawn for, so the
     * stars can be checked against the sky and the check is honest (committente, 22 ott 2026).
     * A card repainted on the hour and at each sync is a hand's width behind the sky by the
     * end of its hour, and a reader who looks where the compass says finds the moon a little
     * on: the hour says which sky this is. The instant is the picture's own
     * ([WindowPicture.drawnAt]: the hour's middle at full night, now otherwise), as it was
     * computed, never rounded to the hour.
     */
    fun looking(context: Context, facingDeg: Double, drawnAt: Instant, zone: ZoneId): String {
        val clock = drawnAt.atZone(zone).format(
            Formats.timeFormatter(DateFormat.is24HourFormat(context), Locale.getDefault())
        )
        return context.getString(R.string.window_looking, context.getString(SkyText.bearingRes(facingDeg)), clock)
    }

    /** The moon's name on the sky, with its phase: «Moon 99%». */
    fun moonLabel(context: Context, illuminationPct: Int): String =
        context.getString(R.string.window_label_moon, illuminationPct)

    /** «Perseids, from here»: the radiant named on its peak night, with the Sky tab's own name. */
    fun radiantLabel(context: Context, jobId: String): String =
        context.getString(R.string.window_label_radiant, context.getString(SkyText.shortNameRes(jobId)))

    fun planetLabel(context: Context, planet: Planet): String = context.getString(
        when (planet) {
            Planet.VENUS -> R.string.window_label_venus
            Planet.JUPITER -> R.string.window_label_jupiter
            Planet.MARS -> R.string.window_label_mars
            Planet.SATURN -> R.string.window_label_saturn
        }
    )
}
