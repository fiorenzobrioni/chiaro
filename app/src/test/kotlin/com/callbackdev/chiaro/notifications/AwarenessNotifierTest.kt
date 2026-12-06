package com.callbackdev.chiaro.notifications

import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.domain.warnings.AwarenessHazard
import com.callbackdev.chiaro.domain.warnings.AwarenessHazard.FOG
import com.callbackdev.chiaro.domain.warnings.AwarenessHazard.WIND
import com.callbackdev.chiaro.domain.warnings.AwarenessNotification
import com.callbackdev.chiaro.domain.warnings.AwarenessWindow
import com.callbackdev.chiaro.domain.warnings.HazardAwareness
import com.callbackdev.chiaro.domain.warnings.PlaceAwareness
import com.callbackdev.chiaro.domain.warnings.WarningLevel
import com.callbackdev.chiaro.domain.warnings.WarningLevel.ORANGE
import com.callbackdev.chiaro.domain.warnings.WarningLevel.RED
import com.callbackdev.chiaro.domain.warnings.WarningLevel.YELLOW
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The Aeronautica Militare's level as a notification (20.3), in Italian because the claim
 * worth a test is about a word: **the title and the line never say «allerta»**, which is the
 * Protezione Civile's notification beside this one. The clock is asserted by shape: the
 * notifier follows the device's 12/24-hour setting. Native graphics, because the opened body
 * is laid out by measuring its rows (6 dic 2026), and the legacy mode measures no text.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "it")
class AwarenessNotifierTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val manager = context.getSystemService(NotificationManager::class.java)

    /** 4 dic 2026, 10:00 in Rome. */
    private val now: Instant = Instant.parse("2026-12-04T09:00:00Z")

    private fun hazard(
        hazard: AwarenessHazard,
        level: WarningLevel = YELLOW,
        onset: String = "2026-12-04T17:00:00Z",
        expires: String = "2026-12-05T07:59:00Z"
    ) = HazardAwareness(hazard, listOf(AwarenessWindow(level, Instant.parse(onset), Instant.parse(expires))))

    private fun place(vararg hazards: HazardAwareness, region: String = "Lombardia") =
        PlaceAwareness(region, hazards.toList(), unread = false, sentAt = Instant.parse("2026-12-04T09:34:00Z"))

    private fun post(awareness: PlaceAwareness = place(hazard(FOG)), at: Instant = now): Boolean =
        AwarenessNotifier.notify(context, AwarenessNotification(awareness, listOf("t")), at)

    private fun posted() = shadowOf(manager).allNotifications.single()
    private fun title() = posted().extras.getString(Notification.EXTRA_TITLE)
    private fun collapsed() = posted().extras.getString(Notification.EXTRA_TEXT).orEmpty()
    private fun expanded() = posted().extras.getCharSequence(Notification.EXTRA_BIG_TEXT).toString()

    @Test
    fun `the title is the level and the region, the line the phenomenon, its hours and who says it`() {
        assertTrue(post())
        assertEquals("Livello giallo · Lombardia", title())
        val line = collapsed()
        assertTrue(line, line.startsWith("Nebbia, dalle "))
        assertTrue(line, line.endsWith(" · Aeronautica Militare"))
    }

    @Test
    fun `neither the title nor the line says allerta, at any level`() {
        listOf(YELLOW, ORANGE, RED).forEach { level ->
            val awareness = place(hazard(WIND, level), hazard(FOG))
            assertFalse(AwarenessNotifier.title(context, awareness).contains("allerta", ignoreCase = true))
            assertFalse(AwarenessNotifier.collapsed(context, awareness, now).contains("allerta", ignoreCase = true))
        }
    }

    private val windAndFog get() = place(hazard(WIND, ORANGE, "2026-12-04T11:00:00Z", "2026-12-04T22:59:00Z"), hazard(FOG))

    /** Where there is room (a tablet's column), a line a window, and the source over its hour. */
    @Test
    @Config(qualifiers = "it-sw800dp-w800dp-h1280dp")
    fun `expanded gives each window a line and the source last, and leaves the meaning to the sheet`() {
        post(windAndFog)
        val lines = expanded().lines()
        assertEquals("Livello arancione · Lombardia", title())
        assertTrue(lines[0], lines[0].startsWith("Vento, dalle "))
        assertTrue(lines[0], lines[0].endsWith(" · Aeronautica Militare"))
        assertEquals("", lines[1])
        assertTrue(lines[2], lines[2].startsWith("Vento, livello arancione: oggi, "))
        assertTrue(lines[2], lines[2].endsWith(" – mezzanotte"))
        assertTrue(lines[3], lines[3].startsWith("Nebbia, livello giallo: oggi "))
        assertTrue(lines[3], lines[3].contains(" – domani "))
        // Seen on a phone (20.6): the paragraph on what such a level is took the shade's room
        // and cut the source off. It is the sheet's, a tap away.
        assertTrue(lines.none { it.startsWith("Cosa vuol dire") })
        assertEquals("Servizio Meteorologico dell'Aeronautica Militare, tramite MeteoAlarm", lines[4])
        assertTrue(lines[5], lines[5].startsWith("Emesso il "))
        assertEquals(6, lines.size)
    }

    /**
     * From the device (6 dic 2026, an S24 Ultra at 384 dp): «oggi 17:00 – domani» over
     * «11:00», «dell'Aeronautica» over «Militare». On a phone's width every row of the opened
     * body holds one line, the breaks are where the phrases meet, and nothing is left out:
     * each phenomenon and level over its windows, the source over its hour of issue.
     */
    @Test
    @Config(qualifiers = "it-sw384dp-w384dp-h832dp")
    fun `on a phone every row of the opened body is a line, broken where its phrases meet`() {
        post(windAndFog)
        val rows = expanded().lines()
        rows.filter { it.isNotEmpty() }.forEach { assertTrue(it, NotificationFit.rowsFit(context, it)) }
        assertTrue(rows.none { it.endsWith("·") || it.startsWith("·") })
        // The phenomenon and who says it: one row where they fit it, a row each where not.
        assertTrue(rows[0], rows[0].startsWith("Vento, dalle "))
        assertTrue(rows.toString(), rows[0].endsWith(" · Aeronautica Militare") || rows[1] == "Aeronautica Militare")
        // Each phenomenon and level over its windows, every window whole.
        val wind = rows.indexOf("Vento, livello arancione:")
        assertTrue(rows.toString(), wind > 0)
        assertTrue(rows[wind + 1], rows[wind + 1].startsWith("Oggi, ") && rows[wind + 1].endsWith(" – mezzanotte"))
        val fog = rows.indexOf("Nebbia, livello giallo:")
        assertEquals(rows.toString(), wind + 2, fog)
        assertTrue(rows[fog + 1], rows[fog + 1].startsWith("Oggi ") && rows[fog + 1].contains(" – domani "))
        // The source whole, its name never broken inside, and its hour last.
        val source = rows.drop(fog + 2)
        assertEquals("Servizio Meteorologico dell'Aeronautica Militare, tramite MeteoAlarm", source.dropLast(1).joinToString(" "))
        assertTrue(source.none { it.endsWith("Aeronautica") || it.startsWith("Militare") })
        assertTrue(source.last(), source.last().startsWith("Emesso il 4 dic 2026, "))
        // The collapsed line is left whole: the system gives it one line and cuts the rest.
        assertTrue(collapsed(), collapsed().endsWith(" · Aeronautica Militare"))
    }

    /** The device's case (6 dic 2026): a fog under way and the next night's, read at 19:54. The
     * line over its issuer, and one head over both windows. */
    @Test
    @Config(qualifiers = "it-sw384dp-w384dp-h832dp")
    fun `a phenomenon's windows share one head`() {
        post(
            place(
                HazardAwareness(
                    FOG,
                    listOf(
                        AwarenessWindow(YELLOW, Instant.parse("2026-12-04T16:00:00Z"), Instant.parse("2026-12-05T09:59:00Z")),
                        AwarenessWindow(YELLOW, Instant.parse("2026-12-05T16:00:00Z"), Instant.parse("2026-12-06T09:59:00Z"))
                    )
                )
            ),
            at = Instant.parse("2026-12-04T18:54:00Z")
        )
        val rows = expanded().lines()
        assertTrue(rows[0], rows[0].startsWith("Nebbia, fino a domani alle "))
        assertEquals("Aeronautica Militare", rows[1])
        val head = rows.indexOf("Nebbia, livello giallo:")
        assertTrue(rows.toString(), head > 0)
        assertEquals(1, rows.count { it.startsWith("Nebbia, livello") })
        assertTrue(rows[head + 1], rows[head + 1].startsWith("Oggi 17:00 – domani "))
        assertTrue(rows[head + 2], rows[head + 2].startsWith("Domani 17:00 – "))
        rows.filter { it.isNotEmpty() }.forEach { assertTrue(it, NotificationFit.rowsFit(context, it)) }
    }

    @Test
    fun `a yellow goes on a channel that makes no sound, an orange on one that does not take the screen`() {
        post()
        assertEquals(AwarenessNotifier.CHANNEL_YELLOW, posted().channelId)
        assertEquals(
            NotificationManager.IMPORTANCE_LOW,
            manager.getNotificationChannel(AwarenessNotifier.CHANNEL_YELLOW).importance
        )
        assertEquals(
            NotificationManager.IMPORTANCE_DEFAULT,
            manager.getNotificationChannel(AwarenessNotifier.CHANNEL_HIGH).importance
        )
        assertEquals(AwarenessNotifier.CHANNEL_HIGH, AwarenessNotifier.channelFor(ORANGE))
        assertEquals(AwarenessNotifier.CHANNEL_HIGH, AwarenessNotifier.channelFor(RED))
    }

    @Test
    fun `the channels are not the alert's`() {
        assertNotEquals(OfficialWarningNotifier.CHANNEL_HIGH, AwarenessNotifier.CHANNEL_HIGH)
        assertNotEquals(OfficialWarningNotifier.CHANNEL_YELLOW, AwarenessNotifier.CHANNEL_YELLOW)
    }

    @Test
    fun `one notification a region - a new issue replaces it, another region stands beside it`() {
        post()
        post(place(hazard(FOG), hazard(WIND, ORANGE)))
        assertEquals(1, shadowOf(manager).allNotifications.size)
        post(place(hazard(FOG), region = "Piemonte"))
        assertEquals(2, shadowOf(manager).allNotifications.size)
        assertEquals(4003, AwarenessNotifier.notificationId("Lombardia"))
        assertEquals(4005, AwarenessNotifier.notificationId("Piemonte"))
    }

    @Test
    fun `a muted channel posts nothing and says so`() {
        post()
        manager.getNotificationChannel(AwarenessNotifier.CHANNEL_YELLOW).importance =
            NotificationManager.IMPORTANCE_NONE
        manager.cancelAll()
        assertFalse(post())
        assertTrue(shadowOf(manager).allNotifications.isEmpty())
    }
}
