package com.callbackdev.chiaro.notifications

import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.domain.warnings.AwarenessHazard
import com.callbackdev.chiaro.domain.warnings.AwarenessHazard.FOG
import com.callbackdev.chiaro.domain.warnings.AwarenessHazard.WIND
import com.callbackdev.chiaro.domain.warnings.AwarenessNotification
import com.callbackdev.chiaro.domain.warnings.AwarenessStanding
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
        // The window under way by its end (7 dic 2026): its start, 17:00, is behind the reader.
        assertTrue(rows[head + 1], rows[head + 1].startsWith("Fino a domani alle "))
        assertTrue(rows[head + 2], rows[head + 2].startsWith("Domani 17:00 – "))
        rows.filter { it.isNotEmpty() }.forEach { assertTrue(it, NotificationFit.rowsFit(context, it)) }
    }

    /** Lombardia on 4 dic 2026, as the feed had it: last night's fog until 13:00, then 01:00 to 13:00. */
    private val lastNightAndNext = HazardAwareness(
        FOG,
        listOf(
            AwarenessWindow(YELLOW, Instant.parse("2026-12-03T19:00:00Z"), Instant.parse("2026-12-04T11:59:00Z")),
            AwarenessWindow(YELLOW, Instant.parse("2026-12-05T00:00:00Z"), Instant.parse("2026-12-05T11:59:00Z"))
        )
    )

    /**
     * The committente's question (7 dic 2026): «ieri… oggi… domani…» in a notification. The
     * issue of 10:34 arrives with last night's fog still running, told the day before; the
     * news is the next night. The line names the news' hours, and nothing says «ieri»: the
     * window under way is said by its end.
     */
    @Test
    @Config(qualifiers = "it-sw384dp-w384dp-h832dp")
    fun `the line says the news, and a window under way is said from now, never from yesterday`() {
        val at = Instant.parse("2026-12-04T09:40:00Z") // 10:40 in Rome
        val news = HazardAwareness(FOG, lastNightAndNext.windows.drop(1))
        AwarenessNotifier.notify(
            context, AwarenessNotification(place(lastNightAndNext), listOf("t"), listOf(news)), at
        )
        assertEquals("Nebbia, da domani alle 01:00 · Aeronautica Militare", collapsed())
        val rows = expanded().lines()
        assertTrue(rows.toString(), rows.none { it.contains("ieri", ignoreCase = true) })
        // Said from now the window under way is short, and on this phone both are a row each,
        // where «Ieri 20:00 – oggi 13:00» put them under a head.
        val under = rows.indexOf("Nebbia, livello giallo: fino alle 13:00")
        assertTrue(rows.toString(), under > 0)
        assertEquals("Nebbia, livello giallo: domani, 01:00 – 13:00", rows[under + 1])
        rows.filter { it.isNotEmpty() }.forEach { assertTrue(it, NotificationFit.rowsFit(context, it)) }
    }

    /** Where there is room, the same two windows a line each, and still no «ieri». */
    @Test
    @Config(qualifiers = "it-sw800dp-w800dp-h1280dp")
    fun `on a wide column the window under way is a line of its own, said from now`() {
        val at = Instant.parse("2026-12-04T09:40:00Z")
        AwarenessNotifier.notify(context, AwarenessNotification(place(lastNightAndNext), listOf("t")), at)
        val rows = expanded().lines()
        assertTrue(rows.toString(), "Nebbia, livello giallo: fino alle 13:00" in rows)
        assertTrue(rows.toString(), "Nebbia, livello giallo: domani, 01:00 – 13:00" in rows)
        assertTrue(rows.toString(), rows.none { it.contains("ieri", ignoreCase = true) })
        // With no news named (every window new), the line gives the first, under way.
        assertEquals("Nebbia, fino alle 13:00 · Aeronautica Militare", collapsed())
    }

    // --- while it stays in the shade (7 dic 2026) ---------------------------------------

    private val tenForty: Instant = Instant.parse("2026-12-04T09:40:00Z")

    private fun postLastNightAndNext() = AwarenessNotifier.notify(
        context,
        AwarenessNotification(
            place(lastNightAndNext), listOf("t"), listOf(HazardAwareness(FOG, lastNightAndNext.windows.drop(1)))
        ),
        tenForty
    )

    /** What the region still has to say once last night's window is over. */
    private val nextNightOnly get() = place(HazardAwareness(FOG, lastNightAndNext.windows.drop(1)))

    @Test
    fun `it leaves the shade when its last window ends, and says when its first one does`() {
        postLastNightAndNext()
        val end = Instant.parse("2026-12-05T11:59:00Z")
        assertEquals(java.time.Duration.between(tenForty, end).toMillis(), posted().timeoutAfter)
        assertEquals("2026-12-04", posted().extras.getString(NotificationRewrite.ExtraDay))
        assertEquals(
            Instant.parse("2026-12-04T11:59:00Z").toEpochMilli(),
            posted().extras.getLong(NotificationRewrite.ExtraNextEnd)
        )
    }

    /** At 13:30 the fog of last night is over: the notification no longer lists it. */
    @Test
    @Config(qualifiers = "it-sw384dp-w384dp-h832dp")
    fun `once a window is over the notification is written again without it, silently`() {
        postLastNightAndNext()
        val first = posted()
        val afterLunch = Instant.parse("2026-12-04T12:30:00Z")
        AwarenessNotifier.refresh(context, mapOf("Lombardia" to says(nextNightOnly)), afterLunch)
        val again = posted()
        val rows = expanded().lines()
        assertTrue(rows.toString(), rows.none { it.contains("13:00") && it.contains("fino") })
        assertTrue(rows.toString(), "Nebbia, livello giallo: domani, 01:00 – 13:00" in rows)
        assertEquals("Nebbia, da domani alle 01:00 · Aeronautica Militare", collapsed())
        assertEquals(first.`when`, again.`when`)
        assertTrue(again.flags and Notification.FLAG_ONLY_ALERT_ONCE != 0)
    }

    /** The next morning at 07:00: «domani» is today, and the fog under way is said by its end. */
    @Test
    fun `the next morning it is written again in the day's words`() {
        postLastNightAndNext()
        val morning = Instant.parse("2026-12-05T06:00:00Z")
        AwarenessNotifier.refresh(context, mapOf("Lombardia" to says(nextNightOnly)), morning)
        assertEquals("Nebbia, fino alle 13:00 · Aeronautica Militare", collapsed())
        assertFalse(expanded(), expanded().contains("domani", ignoreCase = true))
        assertEquals("2026-12-05", posted().extras.getString(NotificationRewrite.ExtraDay))
    }

    @Test
    fun `still true it is left as it is, with nothing left it goes, dismissed it never comes back`() {
        postLastNightAndNext()
        val first = expanded()
        val later = Instant.parse("2026-12-04T10:40:00Z")
        AwarenessNotifier.refresh(context, mapOf("Lombardia" to says(nextNightOnly)), later)
        assertEquals(first, expanded())
        val nextNoon = Instant.parse("2026-12-05T11:00:00Z")
        AwarenessNotifier.refresh(context, mapOf("Lombardia" to AwarenessStanding.Over), nextNoon)
        assertTrue(shadowOf(manager).allNotifications.isEmpty())
        postLastNightAndNext()
        manager.cancel(AwarenessNotifier.notificationId("Lombardia"))
        AwarenessNotifier.refresh(context, mapOf("Lombardia" to says(nextNightOnly)), nextNoon)
        assertTrue(shadowOf(manager).allNotifications.isEmpty())
    }

    private fun says(awareness: PlaceAwareness) = AwarenessStanding.Says(awareness)

    private val nextMorning: Instant = Instant.parse("2026-12-05T06:00:00Z")

    /**
     * The review of 8 dic 2026, point 5: a rewrite says what the notification said, less what is
     * over. A phenomenon it did not carry, or a level above the one it carried, is news, and news
     * comes with a sound or not at all.
     */
    @Test
    fun `a rewrite adds no phenomenon and no level the notification did not carry`() {
        postLastNightAndNext()
        val wind = hazard(WIND, ORANGE, onset = "2026-12-05T08:00:00Z", expires = "2026-12-05T20:00:00Z")
        val fogOrange = HazardAwareness(
            FOG, nextNightOnly.hazards.single().windows + AwarenessWindow(
                ORANGE, Instant.parse("2026-12-05T14:00:00Z"), Instant.parse("2026-12-05T18:00:00Z")
            )
        )
        AwarenessNotifier.refresh(context, mapOf("Lombardia" to says(place(fogOrange, wind))), nextMorning)
        assertEquals("Livello giallo · Lombardia", title())
        assertFalse(expanded(), expanded().contains("Vento"))
        assertFalse(expanded(), expanded().contains("arancione"))
        assertEquals(mapOf(FOG to YELLOW), AwarenessNotifier.carried(posted()))
    }

    /**
     * The review of 8 dic 2026, point 4: a region with entries the app could not read keeps its
     * notification as it was.
     */
    @Test
    fun `a region not read keeps its notification as it is`() {
        postLastNightAndNext()
        val first = expanded()
        AwarenessNotifier.refresh(context, mapOf("Lombardia" to AwarenessStanding.Unread), nextMorning)
        assertEquals(first, expanded())
    }

    /**
     * The review of 8 dic 2026, point 7: a region no followed place is in any more is not read,
     * and its notification goes.
     */
    @Test
    fun `a region no longer read loses its notification when it is due`() {
        postLastNightAndNext()
        AwarenessNotifier.refresh(context, emptyMap(), tenForty)
        assertEquals(1, shadowOf(manager).allNotifications.size)
        AwarenessNotifier.refresh(context, emptyMap(), nextMorning)
        assertTrue(shadowOf(manager).allNotifications.isEmpty())
    }

    /**
     * The review of 8 dic 2026, point 3: the orange channel muted, a yellow in the shade, an
     * orange added to its fog. The orange is not written in, and does not take the yellow away
     * with it.
     */
    @Test
    fun `a muted channel neither enters a rewrite nor takes the kept level away`() {
        post(place(hazard(FOG, ORANGE), hazard(WIND)))
        manager.getNotificationChannel(AwarenessNotifier.CHANNEL_HIGH).let {
            it.importance = NotificationManager.IMPORTANCE_NONE
            manager.createNotificationChannel(it)
        }
        AwarenessNotifier.refresh(
            context, mapOf("Lombardia" to says(place(hazard(FOG, ORANGE), hazard(WIND)))), nextMorning
        )
        assertEquals("Livello giallo · Lombardia", title())
        assertTrue(expanded(), expanded().contains("Vento"))
        assertFalse(expanded(), expanded().contains("Nebbia"))
        // Nothing left on an open channel: it goes.
        AwarenessNotifier.refresh(
            context, mapOf("Lombardia" to says(place(hazard(FOG, ORANGE)))), nextMorning.plusSeconds(86_400)
        )
        assertTrue(shadowOf(manager).allNotifications.isEmpty())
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
