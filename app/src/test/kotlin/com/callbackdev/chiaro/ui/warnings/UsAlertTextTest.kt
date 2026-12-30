package com.callbackdev.chiaro.ui.warnings

import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.domain.model.City
import com.callbackdev.chiaro.domain.model.Coordinates
import com.callbackdev.chiaro.domain.settings.UnitSettings
import com.callbackdev.chiaro.domain.warnings.UsAlert
import com.callbackdev.chiaro.domain.warnings.UsAlertEngine
import com.callbackdev.chiaro.domain.warnings.UsHazard
import com.callbackdev.chiaro.notifications.UsAlertNotifier
import com.callbackdev.chiaro.ui.today.Headline
import com.callbackdev.chiaro.ui.today.HeadlineText
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** The words of the National Weather Service's alerts, on the pages, in the sentence and in the shade. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "it")
class UsAlertTextTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val zone = ZoneId.of("America/New_York")
    private val clock = DateTimeFormatter.ofPattern("HH:mm")

    /** 27 dic 2026, 13:00 in New York. */
    private val now: Instant = Instant.parse("2026-12-27T18:00:00Z")

    private fun alert(event: String, onset: String = "2026-12-27T17:00:00Z", ends: String? = "2026-12-28T00:00:00Z") = UsAlert(
        key = event, event = event, kind = UsAlertEngine.kindOf(event), hazard = UsHazard.of(event),
        onset = Instant.parse(onset), ends = ends?.let(Instant::parse), expires = Instant.parse("2026-12-28T00:00:00Z"),
        sent = now, office = "NWS New York NY", description = "Winds.", instruction = "Stay\nindoors."
    )

    private fun name(event: String) = UsAlertText.name(context, alert(event))
    private fun whenever(alert: UsAlert) = UsAlertText.whenPhrase(context, alert, now, zone, clock, Locale.ITALIAN)

    @Test
    fun `in Italian the class and the hazard are said, the service's name stays for the sheet`() {
        assertEquals("Allerta: tornado", name("Tornado Warning"))
        assertEquals("Preallerta: vento", name("High Wind Watch"))
        assertEquals("Attenzione: nebbia fitta", name("Dense Fog Advisory"))
        assertEquals("High Wind Watch", UsAlertText.original(context, alert("High Wind Watch")))
        // No word of ours: the service's, once.
        assertEquals("Special Weather Statement", name("Special Weather Statement"))
        assertNull(UsAlertText.original(context, alert("Special Weather Statement")))
    }

    @Test
    @Config(qualifiers = "en")
    fun `in English its names stand as they are`() {
        assertEquals("High Wind Watch", name("High Wind Watch"))
        assertNull(UsAlertText.original(context, alert("High Wind Watch")))
    }

    @Test
    fun `its hours are the place's, and a river has none`() {
        assertEquals("fino alle 19:00", whenever(alert("Dense Fog Advisory")))
        assertEquals("fino a nuovo avviso", whenever(alert("Flood Warning", ends = null)))
        assertTrue(whenever(alert("High Wind Watch", "2026-12-28T15:00:00Z", "2026-12-29T00:00:00Z")).contains("10:00"))
    }

    /** 30 dic 2026: the hours of the first of seven stood under all of them, with no name. */
    @Test
    fun `hours not everybody's carry the name of whose they are`() {
        val wind = alert("High Wind Warning")
        val surf = alert("High Surf Warning")
        val later = Instant.parse("2026-12-28T02:00:00Z")
        val classes = UsAlertText.byClass(listOf(wind, surf, alert("Flood Watch"), alert("Flood Advisory")))
        assertEquals(listOf(2, 1, 1), classes.map { it.size })
        fun say(alerts: List<UsAlert>) = UsAlertText.leadWhen(context, alerts, now, zone, clock, Locale.ITALIAN)
        assertEquals("Fino alle 19:00", say(classes.first()))
        assertEquals("Allerta: vento, fino alle 19:00", say(listOf(wind, surf.copy(ends = later))))
        // The same alert for two stretches: the first one's, once.
        assertEquals("Attenzione: gelate, fino alle 19:00", say(listOf(alert("Frost Advisory"), alert("Frost Advisory", onset = "2026-12-28T06:00:00Z"))))
    }

    @Test
    fun `the closed notification says whose hours it gives`() {
        fun text(vararg alerts: UsAlert): String {
            UsAlertNotifier.notify(context, newYork, alerts.toList(), now)
            return shade().single().extras.getString(Notification.EXTRA_TEXT)!!
        }
        assertEquals("Fino alle 19:00 · National Weather Service", text(alert("High Wind Watch"), alert("Flood Watch")))
        assertEquals(
            "Preallerta: vento, fino alle 19:00 · National Weather Service",
            text(alert("High Wind Watch"), alert("Flood Watch", ends = "2026-12-28T02:00:00Z"))
        )
    }

    @Test
    fun `a name breaks after its class and after a comma`() {
        assertEquals(
            listOf("Allerta:", "vento,", "mare mosso a riva"), UsAlertText.pieces("Allerta: vento, mare mosso a riva")
        )
        assertEquals(listOf("Coastal Flood Warning"), UsAlertText.pieces("Coastal Flood Warning"))
    }

    @Test
    fun `the sentence of the day, on the hero and on a card`() {
        fun say(brief: Boolean, today: Boolean) = HeadlineText.of(
            context, Headline.UsOfficial(listOf(alert("High Wind Watch"), alert("Flood Watch")), today), clock, UnitSettings(), brief
        )
        assertEquals("Preallerta: vento, inondazioni, oggi", say(brief = false, today = true))
        assertEquals("Preallerta: vento, inondazioni", say(brief = true, today = true))
        assertEquals("Preallerta: vento, inondazioni, domani", say(brief = true, today = false))
    }

    @Test
    fun `the printer's line breaks go, the paragraphs and the points stay`() {
        assertEquals(
            "* WHAT...West winds 25 to 35 mph.\n\n* WHERE...Kern County.\n- One\n- Two",
            UsAlertText.unwrapped("* WHAT...West winds 25\nto 35 mph.\n\n\n* WHERE...Kern\nCounty.\n- One\n- Two\n")
        )
    }

    @Test
    fun `the notification says the alert, its hours, who and what to do`() {
        val manager = context.getSystemService(NotificationManager::class.java)
        val city = City(5128581, "New York", null, null, Coordinates(40.71, -74.0), "America/New_York", countryCode = "US")
        assertTrue(UsAlertNotifier.notify(context, city, listOf(alert("Tornado Warning"), alert("Flood Watch")), now))
        val extras = shadowOf(manager).allNotifications.single().extras
        assertEquals("Allerta: tornado · Preallerta: inondazioni · New York", extras.getString(Notification.EXTRA_TITLE))
        assertTrue(extras.getString(Notification.EXTRA_TEXT)!!.endsWith(" · National Weather Service"))
        val lines = extras.getCharSequence(Notification.EXTRA_BIG_TEXT).toString().lines()
        assertTrue(lines[0], lines[0].startsWith("Allerta: tornado, fino alle"))
        assertEquals(listOf("NWS New York NY", "", "Stay indoors."), lines.drop(2))
    }

    private val manager = context.getSystemService(NotificationManager::class.java)
    private val newYork = City(5128581, "New York", null, null, Coordinates(40.71, -74.0), "America/New_York", countryCode = "US")
    private fun shade() = shadowOf(manager).allNotifications

    @Test
    fun `what is in the shade follows the service, without a sound and only for what it said`() {
        val tornado = alert("Tornado Warning")
        val wind = alert("Wind Advisory")
        assertTrue(UsAlertNotifier.notify(context, newYork, listOf(tornado, wind), now))
        val posted = shade().single()
        // The same: not written again.
        UsAlertNotifier.refresh(context, listOf(newYork to listOf(tornado, wind)), now)
        assertSame(posted, shade().single())
        // Not read: it stays.
        UsAlertNotifier.refresh(context, listOf(newYork to null), now)
        assertSame(posted, shade().single())
        // The tornado's withdrawn, and a flood nobody has told yet: news is not a rewrite's to say.
        UsAlertNotifier.refresh(context, listOf(newYork to listOf(wind, alert("Flood Watch"))), now)
        val left = shade().single()
        assertEquals("Attenzione: vento · New York", left.extras.getString(Notification.EXTRA_TITLE))
        assertEquals(posted.`when`, left.`when`)
        assertTrue(left.flags and Notification.FLAG_ONLY_ALERT_ONCE != 0)
        // Its hours move, and it says the new ones.
        UsAlertNotifier.refresh(context, listOf(newYork to listOf(wind.copy(ends = Instant.parse("2026-12-28T02:00:00Z")))), now)
        assertTrue(shade().single().extras.getString(Notification.EXTRA_TEXT)!!.contains("21:00"))
        UsAlertNotifier.refresh(context, listOf(newYork to emptyList()), now)
        assertTrue(shade().isEmpty())
    }

    @Test
    fun `a place no longer followed takes its notification away, one the reader dismissed does not come back`() {
        val boston = newYork.copy(id = 7, name = "Boston")
        val wind = alert("Wind Advisory")
        UsAlertNotifier.notify(context, newYork, listOf(wind), now)
        UsAlertNotifier.notify(context, boston, listOf(wind), now)
        UsAlertNotifier.refresh(context, listOf(boston to listOf(wind)), now)
        assertEquals("Attenzione: vento · Boston", shade().single().extras.getString(Notification.EXTRA_TITLE))
        UsAlertNotifier.refresh(context, listOf(boston to listOf(wind), newYork to listOf(wind)), now)
        assertEquals(1, shade().size)
        UsAlertNotifier.refresh(context, emptyList(), now)
        assertTrue(shade().isEmpty())
    }
}
