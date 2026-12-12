package com.callbackdev.chiaro.notifications

import android.Manifest
import android.app.Application
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.content.res.Configuration
import android.os.LocaleList
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.R
import com.callbackdev.chiaro.domain.AlertEngine
import com.callbackdev.chiaro.domain.AlertKind
import com.callbackdev.chiaro.domain.AlertState
import com.callbackdev.chiaro.domain.model.WeatherCondition
import com.callbackdev.chiaro.domain.model.WeatherReport
import com.callbackdev.chiaro.domain.warnings.PlaceWarnings
import com.callbackdev.chiaro.domain.warnings.WarningHazard
import com.callbackdev.chiaro.domain.warnings.WarningLevel
import com.callbackdev.chiaro.domain.warnings.WarningNotification
import com.callbackdev.chiaro.domain.warnings.WarningZone
import com.callbackdev.chiaro.readme.MilanRecording
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The expanded bodies as the shade draws them, with no ellipsis anywhere (21 ott 2026,
 * device report: «the message ends in dots, the last characters are missing»). Every kind
 * that carries a picture is posted from the recorded Milan — a dry morning and a wet one,
 * the rain and the storm, the evening with and without tomorrow's rain, an official warning
 * with and without the bulletin's note — in Italian and in English, at the widths a phone
 * has (360, 384 and 411 dp) and a tablet's (600 and 800 dp, since 6 dic 2026) and at three
 * font scales, each posted and inflated on a context with that configuration, as a phone
 * would. The body is inflated through the platform's own template (`recoverBuilder`),
 * measured at the shade's width, and each of its three text views must show every character
 * it was given: the fit before the post is what makes that true.
 *
 * On two Android images, 16's and 17's (10 dic 2026), because they are two templates: the
 * one redesigned in 2025, which Android 17's image draws, starts the content 20 dp further
 * in, and on it five bodies of the larger fonts ended in an ellipsis that Android 16's did
 * not show ([NotificationFit.RedesignedStartDp], and the text's size in whole pixels).
 *
 * And the rows break where their phrases meet (6 dic 2026, from a screenshot on the S24
 * Ultra): from 384 dp up, a line that does not fit is stacked at its seam, so no row with a
 * seam wraps and no visual line begins or ends on the seam's dot.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "sw384dp-w384dp-h832dp-xhdpi", sdk = [36, 37])
class NotificationFitRenderTest {

    private val app: Application = ApplicationProvider.getApplicationContext()

    @Before
    fun grant() {
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
    }

    private class Case(val name: String, val post: (Context) -> Boolean)

    private fun cases(): List<Case> {
        val report = MilanRecording.report
        val settings = MilanRecording.settings
        val noon = report.location.localTime
        val today = noon.toLocalDate()
        fun alerts(r: WeatherReport, at: java.time.LocalDateTime) =
            AlertEngine.evaluate(r, settings.notifications, AlertState(), at, "fit")
        val wet = report.copy(hourly = report.hourly.map { h ->
            if (h.time.toLocalDate() == today && h.time.hour in 14..17) {
                h.copy(precipChancePct = 75, condition = WeatherCondition(61))
            } else h
        })
        // A storm at 15:00 with the rain it brings: since 20 nov 2026 the storm's picture is what
        // falls (`NotificationCharts.amountHours`), and a storm in dry hours has none to fit.
        val stormy = report.copy(hourly = report.hourly.map { h ->
            if (h.time.toLocalDate() != today) return@map h
            when (h.time.hour) {
                15 -> h.copy(precipChancePct = 60, condition = WeatherCondition(95), precipMm = 6.0)
                14, 16 -> h.copy(precipMm = 1.2)
                else -> h
            }
        })
        val evening = report.copy(location = report.location.copy(localTime = noon.withHour(20).withMinute(0)))
        val tomorrow = today.plusDays(1)
        val wetTomorrow = evening.copy(hourly = report.hourly.map { h ->
            if (h.time.toLocalDate() == tomorrow && h.time.hour in 9..13) {
                h.copy(precipChancePct = 80, condition = WeatherCondition(61))
            } else h
        })
        // The heat (14.6): the recorded Milan's September has none, so its afternoon is
        // lifted into a Roman July — the fit is what this test measures, not the sky.
        val hot = report.copy(hourly = report.hourly.map { h ->
            if (h.time.toLocalDate() == today && h.time.hour in 11..18) {
                h.copy(feelsLikeC = 36.0 + (h.time.hour - 11) * 0.7, tempC = h.tempC + 12)
            } else h
        })
        // The gale (14.7): the recorded Milan has none either; its afternoon gets a bora's
        // gusts, for the fit of «Raffiche fino a 101 km/h verso le 16:00» and its body.
        val windy = report.copy(hourly = report.hourly.map { h ->
            if (h.time.toLocalDate() == today && h.time.hour in 13..17) {
                h.copy(gustKph = 85.0 + (h.time.hour - 13) * 4.0 + (if (h.time.hour == 16) 4.0 else 0.0), windKph = 45.0)
            } else h
        })
        val zone = WarningZone("Lomb-09", "Nodo Idraulico di Milano", "Lombardia")
        fun levels(t: WarningLevel = WarningLevel.NONE, g: WarningLevel = WarningLevel.NONE) =
            mapOf(WarningHazard.THUNDERSTORM to t, WarningHazard.HYDROGEOLOGICAL to g, WarningHazard.HYDRAULIC to WarningLevel.NONE)
        val warning = PlaceWarnings(
            zone = zone, bulletinId = "DPC_BULLETIN_FIT", issuedAt = today.atTime(15, 7),
            days = listOf(
                PlaceWarnings.DayWarnings(today, levels(t = WarningLevel.ORANGE, g = WarningLevel.YELLOW)),
                PlaceWarnings.DayWarnings(tomorrow, levels(t = WarningLevel.YELLOW))
            ),
            // A note of the Dipartimento's usual length, a sample for the probe only.
            note = "Si segnala la possibilità di rovesci e temporali anche di forte intensità, con grandine e " +
                "raffiche di vento, in estensione dai settori occidentali verso quelli orientali nel corso del pomeriggio."
        )
        fun summary(r: WeatherReport, at: java.time.LocalDateTime, kind: AlertKind) =
            alerts(r, at).first { it.kind == kind }
        // The night's frost and ground frost (12 dic 2026): the recorded Milan's November evening,
        // its night from 20:00 to ten the next morning taken under zero, or kept at +1.5° under a
        // clear sky in a calm, which freezes the ground and not the air.
        fun night(r: WeatherReport, tempC: Double) = r.copy(hourly = r.hourly.map { h ->
            if (!h.time.isBefore(evening.location.localTime) && !h.time.isAfter(tomorrow.atTime(10, 0))) {
                h.copy(tempC = tempC, cloudCoverPct = 0, windKph = 3.0, condition = WeatherCondition(0), precipChancePct = 0)
            } else h
        })
        val frosty = night(evening, -2.0)
        val groundFrost = night(evening, 1.5)
        return listOf(
            Case("daily") { AlertNotifier.notify(it, summary(report, noon, AlertKind.DAILY_SUMMARY), report, settings.units) },
            Case("daily-wet") { AlertNotifier.notify(it, summary(wet, noon, AlertKind.DAILY_SUMMARY), wet, settings.units) },
            Case("rain") { AlertNotifier.notify(it, summary(wet, noon, AlertKind.PRECIPITATION), wet, settings.units) },
            Case("severe") { AlertNotifier.notify(it, summary(stormy, noon, AlertKind.SEVERE), stormy, settings.units) },
            Case("heat") { AlertNotifier.notify(it, summary(hot, noon, AlertKind.HEAT), hot, settings.units) },
            Case("wind") { AlertNotifier.notify(it, summary(windy, noon, AlertKind.SEVERE), windy, settings.units) },
            Case("evening") {
                AlertNotifier.notify(it, summary(evening, evening.location.localTime, AlertKind.EVENING_SUMMARY), evening, settings.units)
            },
            Case("evening-wet") {
                AlertNotifier.notify(it, summary(wetTomorrow, wetTomorrow.location.localTime, AlertKind.EVENING_SUMMARY), wetTomorrow, settings.units)
            },
            Case("evening-frost") {
                AlertNotifier.notify(it, summary(frosty, frosty.location.localTime, AlertKind.EVENING_SUMMARY), frosty, settings.units)
            },
            Case("evening-ground-frost") {
                AlertNotifier.notify(it, summary(groundFrost, groundFrost.location.localTime, AlertKind.EVENING_SUMMARY), groundFrost, settings.units)
            },
            Case("warning") {
                OfficialWarningNotifier.notify(it, WarningNotification("fit:warn", warning), MilanRecording.city, today, java.time.ZoneId.of("Europe/Rome"))
            },
            Case("warning-nonote") {
                OfficialWarningNotifier.notify(it, WarningNotification("fit:warn2", warning.copy(note = null)), MilanRecording.city, today, java.time.ZoneId.of("Europe/Rome"))
            }
        )
    }

    /** A context configured as a phone of [widthDp] at [fontScale] in [locale]. */
    private fun phone(widthDp: Int, fontScale: Float, locale: Locale): Context =
        app.createConfigurationContext(
            Configuration(app.resources.configuration).apply {
                smallestScreenWidthDp = widthDp
                screenWidthDp = widthDp
                screenHeightDp = Heights.getValue(widthDp)
                this.fontScale = fontScale
                setLocales(LocaleList(locale))
                uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or Configuration.UI_MODE_NIGHT_NO
            }
        )

    private class Shown(
        val label: String,
        val lines: Int,
        val ellipsis: Int,
        val hidden: Boolean,
        /** Each visual line's text, as the view broke it. */
        val visual: List<String> = emptyList(),
        /** Each row (between hard breaks) and the visual lines it took. */
        val rows: List<Pair<String, Int>> = emptyList()
    )

    /** The three text views of the body, inflated and measured as the shade would. */
    private fun render(context: Context, n: Notification, widthDp: Int): List<Shown> {
        val density = context.resources.displayMetrics.density
        val widthPx = ((widthDp - ShadeSideMarginDp * 2) * density).toInt()
        val body = Notification.Builder.recoverBuilder(context, n).createBigContentView()
            .apply(context, FrameLayout(context))
        body.measure(
            View.MeasureSpec.makeMeasureSpec(widthPx, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        )
        body.layout(0, 0, widthPx, body.measuredHeight)
        return listOf("title" to R.id.notif_title, "headline" to R.id.notif_headline, "details" to R.id.notif_details)
            .mapNotNull { (label, id) ->
                val tv = body.findViewById<TextView>(id) ?: return@mapNotNull null
                if (tv.visibility != View.VISIBLE) return@mapNotNull null
                val layout = tv.layout ?: return@mapNotNull null
                val last = tv.lineCount - 1
                // A line past maxLines is not laid out at all: the text's own line count
                // against the view's is what tells a hidden line.
                val hidden = layout.getLineEnd(last) < tv.text.length
                val text = tv.text.toString()
                val visual = (0..last).map { text.substring(layout.getLineStart(it), layout.getLineEnd(it)).trimEnd('\n') }
                var start = 0
                val rows = text.split('\n').map { row ->
                    val end = start + row.length
                    val taken = if (row.isEmpty()) 1 else layout.getLineForOffset(end - 1) - layout.getLineForOffset(start) + 1
                    start = end + 1
                    row to taken
                }
                Shown(label, tv.lineCount, layout.getEllipsisCount(last), hidden, visual, rows)
            }
    }

    @Test
    fun `no body ends in an ellipsis on any phone, at any font size, in either language`() {
        val failures = ArrayList<String>()
        val defaultLocale = Locale.getDefault()
        try {
            for (locale in listOf(Locale.ITALY, Locale.UK)) {
                Locale.setDefault(locale)
                for (widthDp in Heights.keys) for (fontScale in listOf(1.0f, 1.15f, 1.3f)) {
                    val context = phone(widthDp, fontScale, locale)
                    val manager = context.getSystemService(NotificationManager::class.java)
                    for (case in cases()) {
                        manager.cancelAll()
                        assertTrue("${case.name} not posted", case.post(context))
                        val posted = shadowOf(manager).allNotifications.single()
                        assertTrue("${case.name} has no pictured body", posted.bigContentView != null)
                        for (shown in render(context, posted, widthDp)) {
                            if (shown.ellipsis > 0 || shown.hidden) {
                                failures += "${case.name} ${locale.language} ${widthDp}dp ×$fontScale ${shown.label}: " +
                                    "${shown.lines} lines, ellipsis ${shown.ellipsis}, hidden ${shown.hidden}"
                            }
                        }
                    }
                }
            }
        } finally {
            Locale.setDefault(defaultLocale)
        }
        assertEquals(failures.joinToString("\n"), 0, failures.size)
    }

    /**
     * From 384 dp up, at the default font, no visual line of a pictured body begins or ends on
     * the seam's dot, and a row that has a seam wraps only where stacking it would take more
     * lines (one of its phrases longer than a row, which this sandbox's face has more often
     * than One UI's): a line that did not fit is stacked where its phrases meet. On the S24
     * Ultra (6 dic 2026) «· Gelo:» ended a line over «ghiaccio sui vetri al mattino».
     */
    @Test
    fun `from 384 dp up a row breaks where its phrases meet, never on the dot`() {
        val failures = ArrayList<String>()
        val defaultLocale = Locale.getDefault()
        try {
            for (locale in listOf(Locale.ITALY, Locale.UK)) {
                Locale.setDefault(locale)
                for (widthDp in Heights.keys.filter { it >= 384 }) {
                    val context = phone(widthDp, 1.0f, locale)
                    val manager = context.getSystemService(NotificationManager::class.java)
                    for (case in cases()) {
                        manager.cancelAll()
                        assertTrue("${case.name} not posted", case.post(context))
                        val details = render(context, shadowOf(manager).allNotifications.single(), widthDp)
                            .firstOrNull { it.label == "details" } ?: continue
                        val where = "${case.name} ${locale.language} ${widthDp}dp"
                        details.visual.filter { it.trim().startsWith("·") || it.trim().endsWith("·") }
                            .forEach { failures += "$where: a line on the dot «$it»" }
                        val paint = NotificationFit.paint(context)
                        val width = NotificationFit.textWidthPx(context)
                        details.rows.filter { (row, taken) ->
                            NotificationFit.Seam in row && taken > 1 &&
                                NotificationFit.lines(NotificationFit.stacked(row, locale), paint, width) <=
                                NotificationFit.lines(row, paint, width)
                        }.forEach { (row, taken) -> failures += "$where: «$row» wraps over $taken lines" }
                    }
                }
            }
        } finally {
            Locale.setDefault(defaultLocale)
        }
        assertEquals(failures.joinToString("\n"), 0, failures.size)
    }

    /**
     * The night's frost and ground frost (12 dic 2026): from 384 dp up, at the default font, the
     * evening's night row never wraps inside its phrases: stacked where they meet, «Stanotte
     * minima 2° verso le 06:00» over «Brina: possibile sul vetro dell'auto», each a line, or
     * whole on one line where it fits (a tablet). Until that day the ground
     * frost's long consequence held no row, and the row wrapped inside it, «· Brina:» over
     * «possibile sul vetro dell'auto al mattino».
     */
    @Test
    fun `the night's frost row is stacked at its seam, a phrase a line`() {
        val failures = ArrayList<String>()
        val defaultLocale = Locale.getDefault()
        val frostWords = listOf("Gelo:", "Brina:", "Freezing:", "Ground frost:")
        try {
            for (locale in listOf(Locale.ITALY, Locale.UK)) {
                Locale.setDefault(locale)
                for (widthDp in Heights.keys.filter { it >= 384 }) {
                    val context = phone(widthDp, 1.0f, locale)
                    val manager = context.getSystemService(NotificationManager::class.java)
                    for (case in cases().filter { it.name.startsWith("evening-") && it.name.endsWith("frost") }) {
                        manager.cancelAll()
                        assertTrue("${case.name} not posted", case.post(context))
                        val details = render(context, shadowOf(manager).allNotifications.single(), widthDp)
                            .first { it.label == "details" }
                        val where = "${case.name} ${locale.language} ${widthDp}dp"
                        // The row that says the frost holds one line: stacked under the night where the
                        // whole does not fit, beside it on a tablet, where it does. Never wrapped inside.
                        val frostRow = details.rows.firstOrNull { (row, _) -> frostWords.any { it in row } }
                        if (frostRow == null) failures += "$where: no row says the frost: ${details.rows}"
                        else if (frostRow.second > 1) failures += "$where: «${frostRow.first}» wraps over ${frostRow.second} lines"
                    }
                }
            }
        } finally {
            Locale.setDefault(defaultLocale)
        }
        assertEquals(failures.joinToString("\n"), 0, failures.size)
    }

    /** The budget holds on the stock template too: never more visual lines than the view's cap. */
    @Test
    fun `the details stay within the view's lines on the widest font`() {
        Locale.setDefault(Locale.ITALY)
        val context = phone(384, 1.3f, Locale.ITALY)
        val manager = context.getSystemService(NotificationManager::class.java)
        for (case in cases()) {
            manager.cancelAll()
            assertTrue(case.post(context))
            val details = render(context, shadowOf(manager).allNotifications.single(), 384).firstOrNull { it.label == "details" }
                ?: continue
            assertTrue("${case.name}: ${details.lines} lines", details.lines <= NotificationFit.MaxDetailLines)
        }
    }

    private companion object {
        /** The shade's margin at each side of a notification, stock Android. */
        const val ShadeSideMarginDp = 12

        /** The widths probed and the long side of each: three phones and two tablets. */
        val Heights = linkedMapOf(360 to 780, 384 to 832, 411 to 914, 600 to 960, 800 to 1280)
    }
}
