package com.callbackdev.chiaro.ui.format

import com.callbackdev.chiaro.domain.settings.PressureUnit
import com.callbackdev.chiaro.domain.settings.TemperatureUnit
import com.callbackdev.chiaro.domain.settings.Units
import com.callbackdev.chiaro.domain.settings.WindSpeedUnit
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.pow

/**
 * Every number the screen prints goes through here, because DESIGN.md §5 makes
 * rounding a rule and §11 makes the locale's formatter non-negotiable. Pure
 * functions: locale and the 12/24-hour preference are parameters, so the whole
 * file is testable without a device.
 */
object Formats {

    fun temperature(
        celsius: Double,
        unit: TemperatureUnit,
        locale: Locale,
        decimals: Int = 0
    ): String {
        val value = when (unit) {
            TemperatureUnit.CELSIUS -> celsius
            TemperatureUnit.FAHRENHEIT -> celsius * 9.0 / 5.0 + 32.0
        }
        // A value that rounds away to zero keeps its sign through `%f`, so −0.4 °C
        // printed **"-0°"** — a reading nobody writes by hand, and the one thing the
        // sub-zero end of the scale got wrong. At this precision that value IS zero,
        // so it is formatted as zero. The threshold mirrors `%f`'s own HALF_UP: −0.5
        // still rounds to −1°, and every other negative keeps its sign.
        val roundsToZero = abs(value) * 10.0.pow(decimals) < 0.5
        return String.format(locale, "%.${decimals}f°", if (roundsToZero) 0.0 else value)
    }

    /** A difference of temperature, whole degrees: a span, so no offset — 3 °C apart is
     * 5 °F apart, not 37. */
    fun temperatureDifference(celsius: Double, unit: TemperatureUnit, locale: Locale): String {
        val value = when (unit) {
            TemperatureUnit.CELSIUS -> celsius
            TemperatureUnit.FAHRENHEIT -> celsius * 9.0 / 5.0
        }
        return String.format(locale, "%.0f°", value)
    }

    /**
     * A speed in the reader's unit, whole (§5): «18 km/h», «11 mph», «5 m/s», «10 kn».
     * Beaufort (14.9) is a force and its word, «6 Bft (strong breeze)», the number being
     * the band the km/h fall in ([Units.beaufort]) and the word the scale's: the Met
     * Office's in English, the Italian scale's in Italian. [short] drops the word, «6 Bft»,
     * for a tile's value and a chart's label, where the word has its own line or no room.
     */
    fun wind(kph: Double, unit: WindSpeedUnit, locale: Locale, short: Boolean = false): String {
        val value = Units.speedFromKph(kph, unit)
        return when (unit) {
            WindSpeedUnit.KMH -> String.format(locale, "%.0f km/h", value)
            WindSpeedUnit.MPH -> String.format(locale, "%.0f mph", value)
            WindSpeedUnit.M_S -> String.format(locale, "%.0f m/s", value)
            WindSpeedUnit.KNOTS -> String.format(locale, "%.0f kn", value)
            WindSpeedUnit.BEAUFORT -> {
                val force = String.format(locale, "%d Bft", value.toInt())
                if (short) force else "$force (${beaufortWord(kph, locale)})"
            }
        }
    }

    /**
     * The Beaufort scale's word for a speed, lower case, to stand inside a sentence or
     * after the force: the Met Office's descriptive terms in English (its own «severe gale»
     * for force 9 is a house term; the scale's is «strong gale») and the Italian scale's in
     * Italian. Here rather than in the resources because the word is part of the number's
     * format, and `Formats` prints without a device; the two languages are the two the app
     * ships, English the fallback like everywhere else.
     */
    fun beaufortWord(kph: Double, locale: Locale): String {
        val words = if (locale.language == "it") BeaufortItalian else BeaufortEnglish
        return words[Units.beaufort(kph)]
    }

    private val BeaufortEnglish = listOf(
        "calm", "light air", "light breeze", "gentle breeze", "moderate breeze", "fresh breeze",
        "strong breeze", "near gale", "gale", "strong gale", "storm", "violent storm", "hurricane"
    )

    private val BeaufortItalian = listOf(
        "calma", "bava di vento", "brezza leggera", "brezza tesa", "vento moderato", "vento teso",
        "vento fresco", "vento forte", "burrasca", "burrasca forte", "tempesta", "fortunale", "uragano"
    )

    /** Distances to one decimal below ten, whole above (§5). */
    fun kilometers(km: Double, locale: Locale): String =
        if (km < 10) String.format(locale, "%.1f km", km) else String.format(locale, "%.0f km", km)

    /**
     * A pressure in the reader's unit: whole hectopascals and millimetres of mercury
     * («1013 hPa», «760 mmHg»), inches of mercury to the hundredth («29.92 inHg», the
     * precision that unit is read at: a hundredth is a third of a hectopascal).
     */
    fun pressure(mb: Double, unit: PressureUnit, locale: Locale): String {
        val value = Units.pressureFromHpa(mb, unit)
        return when (unit) {
            PressureUnit.HPA -> String.format(locale, "%.0f hPa", value)
            PressureUnit.INHG -> String.format(locale, "%.2f inHg", value)
            PressureUnit.MMHG -> String.format(locale, "%.0f mmHg", value)
        }
    }

    /**
     * A change of pressure, signed, for the barometer's tendency («+2,4 hPa», «-0.07 inHg»,
     * «+1,8 mmHg»): one decimal, two in inches, where a tenth would be the whole three-hour
     * swing. A span, so no offset, like [temperatureDifference].
     */
    fun pressureChange(deltaHpa: Double, unit: PressureUnit, locale: Locale): String {
        val value = Units.pressureFromHpa(deltaHpa, unit)
        return when (unit) {
            PressureUnit.HPA -> String.format(locale, "%+.1f hPa", value)
            PressureUnit.INHG -> String.format(locale, "%+.2f inHg", value)
            PressureUnit.MMHG -> String.format(locale, "%+.1f mmHg", value)
        }
    }

    /** Whether an amount below prints as nothing, «0» with no decimal: a zero has no tenths. */
    fun printsZero(amount: Double): Boolean = amount < 0.05

    /** Rain, one decimal below ten millimetres and whole above, like distances (§5); none is «0 mm». */
    fun millimetres(mm: Double, locale: Locale): String =
        if (mm < 10 && !printsZero(mm)) String.format(locale, "%.1f mm", mm) else String.format(locale, "%.0f mm", mm)

    /** Snow depth, by the same rule. */
    fun centimetres(cm: Double, locale: Locale): String =
        if (cm < 10 && !printsZero(cm)) String.format(locale, "%.1f cm", cm) else String.format(locale, "%.0f cm", cm)

    /** A count of hours, in the locale's digits. */
    fun hours(hours: Int, locale: Locale): String = String.format(locale, "%d", hours)

    /**
     * A height above the sea, to the hundred metres, grouped the locale's way («1.200 m»,
     * «1,200 m»): the snow line (14.8). A snow line is a band a few hundred metres deep,
     * never a contour, and the model's 1 720 printed to the metre would be a precision
     * the forecast does not have; the hundred is what the Swiss and Italian services print.
     */
    fun altitude(metres: Int, locale: Locale): String =
        String.format(locale, "%,d m", Math.round(metres / 100.0) * 100)

    /**
     * A probability or a proportion. It went through here on the Fase 9 IT/EN pass,
     * having been `"$pct%"` in five places until then.
     *
     * In Italian and English that template is right, which is exactly why it survived
     * five readings: §11's rule is not "the output must differ", it is that a number the
     * screen prints is the locale's to shape — digits included. A hand-built `"$h:$m"`
     * is called out in the document by name; a hand-built percentage is the same
     * sentence with a different unit.
     */
    fun percent(value: Int, locale: Locale): String = String.format(locale, "%d%%", value)

    /** Clock times honor the reader's 12/24-hour system setting, always. */
    fun timeFormatter(is24Hour: Boolean, locale: Locale): DateTimeFormatter =
        DateTimeFormatter.ofPattern(if (is24Hour) "HH:mm" else "h:mm a", locale)

    /** The hour strip's compact label: "17" or "5 PM". */
    fun hourLabel(time: LocalDateTime, is24Hour: Boolean, locale: Locale): String =
        time.format(DateTimeFormatter.ofPattern(if (is24Hour) "HH" else "h a", locale))

    /**
     * An hour said as a clock time: "17:00" or "5 PM". For a row of hours that stands next
     * to a row of days, where a bare "13 14 15" reads as the 13th, 14th and 15th of the
     * month (widget review, 13 ott 2026: the home-screen card's hours sat right over
     * «Today Sat Sun»). A twelve-hour clock already says it with its "PM", so only the
     * twenty-four-hour label gains its minutes.
     */
    fun hourClockLabel(time: LocalDateTime, is24Hour: Boolean, locale: Locale): String =
        time.truncatedTo(java.time.temporal.ChronoUnit.HOURS)
            .format(DateTimeFormatter.ofPattern(if (is24Hour) "HH:mm" else "h a", locale))

    /** A week row's day name: short, capitalized the locale's way. */
    fun dayLabel(date: java.time.LocalDate, locale: Locale): String =
        date.format(DateTimeFormatter.ofPattern("EEE", locale))
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }

    /** The whole day written out — "Sunday 7 September", "Domenica 7 settembre".
     * Capitalized like [dayLabel]: Italian writes its weekdays in lower case inside a
     * sentence, and this one is not inside anything. */
    fun dayLong(date: java.time.LocalDate, locale: Locale): String =
        date.format(DateTimeFormatter.ofPattern("EEEE d MMMM", locale))
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }

    /** The day in short — "Sun 7 Sep", "Dom 7 set": the date kept, the words abbreviated, for
     * a line that has no room for [dayLong] (the place row beside the bar's temperature). */
    fun dayMedium(date: java.time.LocalDate, locale: Locale): String =
        date.format(DateTimeFormatter.ofPattern("EEE d MMM", locale))
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }
}
