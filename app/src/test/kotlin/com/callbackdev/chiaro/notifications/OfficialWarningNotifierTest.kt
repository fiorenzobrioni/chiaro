package com.callbackdev.chiaro.notifications

import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.domain.model.City
import com.callbackdev.chiaro.domain.model.Coordinates
import com.callbackdev.chiaro.domain.model.GpsCityId
import com.callbackdev.chiaro.domain.warnings.PlaceWarnings
import com.callbackdev.chiaro.domain.warnings.WarningHazard
import com.callbackdev.chiaro.domain.warnings.WarningHazard.HYDRAULIC
import com.callbackdev.chiaro.domain.warnings.WarningHazard.HYDROGEOLOGICAL
import com.callbackdev.chiaro.domain.warnings.WarningHazard.THUNDERSTORM
import com.callbackdev.chiaro.domain.warnings.WarningLevel
import com.callbackdev.chiaro.domain.warnings.WarningLevel.NONE
import com.callbackdev.chiaro.domain.warnings.WarningLevel.ORANGE
import com.callbackdev.chiaro.domain.warnings.WarningLevel.YELLOW
import com.callbackdev.chiaro.domain.warnings.WarningNotification
import com.callbackdev.chiaro.domain.warnings.WarningZone
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * The warning's two bodies, on the model of [SkyNotifierTest]: collapsed, one
 * sentence; expanded, the same sentence first, then one fact per line, the source
 * last. The clock is asserted by shape — the notifier follows the device's 12/24-hour
 * setting. The last test is the no-jargon rule: zone codes and bulletin ids are code.
 */
@RunWith(RobolectricTestRunner::class)
class OfficialWarningNotifierTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val manager = context.getSystemService(NotificationManager::class.java)
    private val today: LocalDate = LocalDate.of(2026, 9, 9)
    private val milano = City(
        3_173_435, "Milano", "Lombardia", "Italia", Coordinates(45.4643, 9.1895), "Europe/Rome",
        countryCode = "IT", admin3 = "Comune di Milano"
    )
    private val zone = WarningZone("Lomb-09", "Nodo Idraulico di Milano", "Lombardia")

    private fun levels(
        hydraulic: WarningLevel = NONE,
        hydrogeological: WarningLevel = NONE,
        thunderstorm: WarningLevel = NONE
    ) = mapOf(HYDRAULIC to hydraulic, HYDROGEOLOGICAL to hydrogeological, THUNDERSTORM to thunderstorm)

    private fun warnings(
        todayLevels: Map<WarningHazard, WarningLevel> = levels(thunderstorm = ORANGE, hydrogeological = YELLOW),
        tomorrowLevels: Map<WarningHazard, WarningLevel> = levels(thunderstorm = YELLOW),
        note: String? = null,
        issuedAt: java.time.LocalDateTime = today.atTime(15, 46)
    ) = PlaceWarnings(
        zone = zone,
        bulletinId = "DPC_BULLETIN_2026_09_09_6506",
        issuedAt = issuedAt,
        days = listOf(
            PlaceWarnings.DayWarnings(today, todayLevels),
            PlaceWarnings.DayWarnings(today.plusDays(1), tomorrowLevels)
        ),
        note = note
    )

    private val rome: ZoneId = ZoneId.of("Europe/Rome")

    /** 9 set 2026, 16:00 in Rome: the bulletin of 15:46 has just come. */
    private val afternoon: Instant = Instant.parse("2026-09-09T14:00:00Z")

    private fun post(warnings: PlaceWarnings = warnings(), city: City = milano): Boolean =
        OfficialWarningNotifier.notify(
            context, WarningNotification("3173435:warn:DPC_BULLETIN_2026_09_09_6506:ORANGE", warnings), city, today,
            rome, afternoon
        )

    private fun posted() = shadowOf(manager).allNotifications.single()
    private fun extras() = posted().extras
    private fun title() = extras().getString(Notification.EXTRA_TITLE)
    private fun collapsed() = extras().getString(Notification.EXTRA_TEXT).orEmpty()
    private fun expanded() = extras().getCharSequence(Notification.EXTRA_BIG_TEXT).toString()

    @Test
    fun `collapsed is the hazards, the day and the bulletin's hour on one line`() {
        assertTrue(post())
        assertEquals("Orange warning · Milano", title())
        val text = collapsed()
        assertTrue(text, text.startsWith("Thunderstorms, today until midnight · bulletin of "))
        assertEquals(OfficialWarningNotifier.CHANNEL_HIGH, posted().channelId)
    }

    /**
     * Il caso normale di ogni mattina: il Dipartimento pubblica nel pomeriggio per oggi
     * E domani, quindi una notifica riletta il giorno dopo parla di un bollettino di
     * ieri. Fino all'11 set 2026 diceva solo l'ora, e l'ora da sola si legge come di
     * oggi (segnalazione del committente, da uno screenshot delle 12:33).
     */
    @Test
    fun `a bulletin from another day says which day, not just the hour`() {
        assertTrue(post(warnings(issuedAt = today.minusDays(1).atTime(15, 7))))
        val text = collapsed()
        // L'ora la formatta l'orologio del telefono (qui 12 ore), quindi si fissa
        // quel che questa modifica decide: che il GIORNO ci sia.
        assertTrue(text, text.contains("· bulletin of yesterday at "))
    }

    @Test
    fun `expanded gives each fact a line and ends with the source`() {
        post()
        val lines = expanded().lines()
        assertEquals(lines.joinToString("\n"), 7, lines.size)
        assertEquals(collapsed(), lines[0])
        assertEquals("", lines[1])
        assertEquals("Today: thunderstorms orange · hydrogeological yellow", lines[2])
        assertEquals("Tomorrow: thunderstorms yellow", lines[3])
        assertEquals("Warning zone: Nodo Idraulico di Milano", lines[4])
        assertEquals("What it means: Fenomeni diffusi o intensi e possibili danni.", lines[5])
        assertTrue(lines[6], lines[6].startsWith("Dipartimento della Protezione Civile · bulletin of "))
    }

    @Test
    fun `the bulletin's note is quoted when there is one for this zone`() {
        post(warnings(note = "Per la giornata di oggi: Regione Lombardia: si rimanda al bollettino regionale."))
        val lines = expanded().lines()
        assertEquals(8, lines.size)
        assertEquals("Bulletin note: Per la giornata di oggi: Regione Lombardia: si rimanda al bollettino regionale.", lines[6])
        assertTrue(lines[7].startsWith("Dipartimento della Protezione Civile"))
    }

    @Test
    fun `two hazards at the top level share the sentence, in the Dipartimento's order`() {
        post(warnings(todayLevels = levels(hydrogeological = ORANGE, thunderstorm = ORANGE)))
        assertTrue(collapsed(), collapsed().startsWith("Thunderstorms and hydrogeological risk, today until midnight · "))
    }

    @Test
    fun `a warning for tomorrow alone says tomorrow, for both days says both`() {
        post(warnings(todayLevels = levels(), tomorrowLevels = levels(hydraulic = ORANGE)))
        assertTrue(collapsed(), collapsed().startsWith("Hydraulic risk, tomorrow · "))
        manager.cancelAll()
        post(warnings(todayLevels = levels(hydraulic = ORANGE), tomorrowLevels = levels(hydraulic = ORANGE)))
        assertTrue(collapsed(), collapsed().startsWith("Hydraulic risk, today and tomorrow · "))
    }

    @Test
    @Config(qualifiers = "it")
    fun `everything localizes except the Dipartimento's own words`() {
        post()
        assertEquals("Allerta arancione · Milano", title())
        assertTrue(collapsed(), collapsed().startsWith("Temporali, oggi fino a mezzanotte · bollettino delle "))
        val lines = expanded().lines()
        assertEquals("Oggi: temporali arancione · idrogeologico giallo", lines[2])
        assertEquals("Domani: temporali giallo", lines[3])
        assertEquals("Zona di allerta: Nodo Idraulico di Milano", lines[4])
        assertEquals("Cosa vuol dire: Fenomeni diffusi o intensi e possibili danni.", lines[5])
        assertTrue(lines[6], lines[6].startsWith("Dipartimento della Protezione Civile · bollettino delle "))
    }

    @Test
    fun `yellow has its own channel, and green posts nothing`() {
        post(warnings(todayLevels = levels(hydraulic = YELLOW), tomorrowLevels = levels()))
        assertEquals(OfficialWarningNotifier.CHANNEL_YELLOW, posted().channelId)
        assertEquals("Yellow warning · Milano", title())
        manager.cancelAll()
        assertFalse(post(warnings(todayLevels = levels(), tomorrowLevels = levels())))
        assertEquals(0, shadowOf(manager).allNotifications.size)
    }

    @Test
    fun `one id per place, the position with its own`() {
        assertEquals(3435, OfficialWarningNotifier.notificationId(milano))
        assertEquals(3000, OfficialWarningNotifier.notificationId(milano.copy(id = GpsCityId)))
        post()
        assertTrue(shadowOf(manager).getNotification(3435) != null)
    }

    /** No jargon (CLAUDE.md): the zone code and the bulletin id stay in the code. */
    @Test
    fun `no zone code or bulletin identifier reaches the notification`() {
        post()
        val everything = listOf(title(), collapsed(), expanded()).joinToString("\n")
        assertFalse(everything, everything.contains("Lomb-09"))
        assertFalse(everything, everything.contains("DPC_BULLETIN"))
    }

    /**
     * The thirteen zones the Region never named (Basilicata's seven, the Marche's six)
     * carry their code as their name. The zone line has nothing to print that is not a
     * code, so it is not printed — the same rule every other line here follows — and
     * the rest of the notification is unchanged (Fase 11, third step).
     */
    @Test
    fun `an unnamed zone loses its line instead of leaking its code`() {
        val unnamed = warnings().copy(zone = WarningZone("Basi-A1", "Basi-A1", "Basilicata"))
        post(unnamed)
        val everything = listOf(title(), collapsed(), expanded()).joinToString("\n")
        assertFalse(everything, everything.contains("Basi-A1"))
        assertFalse(everything, everything.contains("Warning zone:"))
        assertTrue(everything, everything.contains("What it means:"))
    }

    /** The Dipartimento's grid (23 set 2026): drawn on every warning, and the big text
     * keeps the per-day lines the picture replaces in the pictured body. */
    @Test
    fun `a warning carries its level grid and keeps its day lines in the text`() {
        post()
        assertTrue(posted().bigContentView != null)
        assertEquals(com.callbackdev.chiaro.R.layout.notification_expanded, posted().bigContentView.layoutId)
        assertTrue(expanded(), expanded().lines().any { it.startsWith("Today: ") })
    }

    /** Under the grid (21 ott 2026): the zone, the meaning and the source — the licence's
     * attribution, which the note, a paragraph, used to push out of the five lines the body
     * has. The note stays in the long text, where every line is kept. */
    @Test
    fun `under the grid the source is always there and the note is not`() {
        val note = "Si segnala la possibilità di rovesci e temporali anche di forte intensità, con grandine e " +
            "raffiche di vento, in estensione dai settori occidentali verso quelli orientali nel corso del pomeriggio."
        post(warnings(note = note))
        val body = posted().bigContentView.apply(context, android.widget.FrameLayout(context))
        val pictured = body.findViewById<android.widget.TextView>(com.callbackdev.chiaro.R.id.notif_details).text.toString().lines()
        assertTrue(pictured.toString(), pictured.any { it.startsWith("Dipartimento della Protezione Civile") })
        assertTrue(pictured.toString(), pictured.none { it.startsWith("Bulletin note:") })
        assertTrue(pictured.toString(), pictured.none { it.startsWith("Today: ") })
        assertTrue(expanded(), expanded().lines().any { it.startsWith("Bulletin note:") })
    }

    // --- while it stays in the shade (7 dic 2026) ---------------------------------------

    @Test
    fun `it leaves the shade at the midnight closing its last graded day`() {
        post()
        // Tomorrow is graded yellow: the notification holds until 00:00 of the day after, in Rome.
        val end = Instant.parse("2026-09-10T22:00:00Z")
        assertEquals(Duration.between(afternoon, end).toMillis(), posted().timeoutAfter)
        // Graded today only, it goes at tonight's midnight.
        manager.cancelAll()
        post(warnings(tomorrowLevels = levels()))
        assertEquals(Duration.ofHours(8).toMillis(), posted().timeoutAfter)
    }

    /** The bulletin of 15:46 as it reads the next morning: today's grading, the day before gone. */
    private val nextMorningWarnings
        get() = warnings().copy(days = listOf(PlaceWarnings.DayWarnings(today.plusDays(1), levels(thunderstorm = YELLOW))))

    private val nextMorning: Instant = Instant.parse("2026-09-10T05:00:00Z")

    /**
     * The committente's case (7 dic 2026): posted at 16:00 with «Domani», the notification said
     * the same the next morning. Written again for the new day: «Today» is the day it is, the
     * bulletin is yesterday's, and the reader is not told twice: no sound, the first time kept.
     */
    @Test
    fun `a notification from yesterday is written again for today, silently, under its first time`() {
        post()
        val first = posted()
        assertTrue(first.extras.getCharSequence(Notification.EXTRA_BIG_TEXT).toString().contains("\nTomorrow: "))
        OfficialWarningNotifier.refresh(context, listOf(milano to nextMorningWarnings), today.plusDays(1), rome, nextMorning)
        val again = shadowOf(manager).allNotifications.single()
        val body = again.extras.getCharSequence(Notification.EXTRA_BIG_TEXT).toString()
        assertTrue(body, body.contains("\nToday: "))
        assertFalse(body, body.contains("Tomorrow: "))
        assertTrue(collapsed(), collapsed().contains("bulletin of yesterday at "))
        assertEquals(first.`when`, again.`when`)
        assertTrue(again.flags and Notification.FLAG_ONLY_ALERT_ONCE != 0)
        assertEquals("2026-09-10", again.extras.getString(NotificationRewrite.ExtraDay))
        // Its end is the same midnight, counted from the rewrite.
        assertEquals(Duration.ofHours(17).toMillis(), again.timeoutAfter)
    }

    @Test
    fun `written today, it is left as it is`() {
        post()
        val first = expanded()
        OfficialWarningNotifier.refresh(context, listOf(milano to nextMorningWarnings), today, rome, afternoon)
        assertEquals(first, expanded())
    }

    @Test
    fun `nothing left takes it away, and one the reader dismissed never comes back`() {
        post()
        OfficialWarningNotifier.refresh(context, listOf(milano to null), today.plusDays(1), rome, nextMorning)
        assertTrue(shadowOf(manager).allNotifications.isEmpty())
        post()
        manager.cancel(OfficialWarningNotifier.notificationId(milano))
        OfficialWarningNotifier.refresh(context, listOf(milano to nextMorningWarnings), today.plusDays(1), rome, nextMorning)
        assertTrue(shadowOf(manager).allNotifications.isEmpty())
    }
}

