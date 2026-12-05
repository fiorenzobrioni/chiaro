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

/**
 * The Aeronautica Militare's level as a notification (20.3), in Italian because the claim
 * worth a test is about a word: **the title and the line never say «allerta»**, which is the
 * Protezione Civile's notification beside this one. The clock is asserted by shape: the
 * notifier follows the device's 12/24-hour setting.
 */
@RunWith(RobolectricTestRunner::class)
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

    private fun post(awareness: PlaceAwareness = place(hazard(FOG))): Boolean =
        AwarenessNotifier.notify(context, AwarenessNotification(awareness, listOf("t")), now)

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

    @Test
    fun `expanded gives each window a line and the source last, and leaves the meaning to the sheet`() {
        post(place(hazard(WIND, ORANGE, "2026-12-04T11:00:00Z", "2026-12-04T22:59:00Z"), hazard(FOG)))
        val lines = expanded().lines()
        assertEquals("Livello arancione · Lombardia", title())
        assertTrue(lines[0], lines[0].startsWith("Vento, dalle "))
        assertEquals("", lines[1])
        assertTrue(lines[2], lines[2].startsWith("Vento, livello arancione: oggi, "))
        assertTrue(lines[2], lines[2].endsWith(" – mezzanotte"))
        assertTrue(lines[3], lines[3].startsWith("Nebbia, livello giallo: oggi "))
        assertTrue(lines[3], lines[3].contains(" – domani "))
        // Seen on a phone (20.6): the paragraph on what such a level is took the shade's room
        // and cut the source off. It is the sheet's, a tap away.
        assertTrue(lines.none { it.startsWith("Cosa vuol dire") })
        assertTrue(lines.last(), lines.last().startsWith("Servizio Meteorologico dell'Aeronautica Militare, tramite MeteoAlarm · emesso il "))
        assertEquals(5, lines.size)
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
