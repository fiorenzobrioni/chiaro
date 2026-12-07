package com.callbackdev.chiaro.notifications

import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.domain.rules.NotificationRule
import com.callbackdev.chiaro.domain.rules.RuleCondition
import com.callbackdev.chiaro.domain.rules.RuleOp
import com.callbackdev.chiaro.domain.rules.RuleTrigger
import com.callbackdev.chiaro.domain.sample.sampleWeatherReport
import com.callbackdev.chiaro.domain.settings.UnitSettings
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * «Why it fired» (23 set 2026, notification review): each condition as a sentence that
 * starts like one, and the value that was read WITH its unit and the reader's decimal
 * mark — it printed «valore 21.4», a bare number in the code's decimal point.
 */
@RunWith(RobolectricTestRunner::class)
class RuleNotifierTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val manager = context.getSystemService(NotificationManager::class.java)

    private fun post(message: String = "Fuori {current.temp_c}°"): String {
        manager.cancelAll()
        val report = sampleWeatherReport().let { it.copy(current = it.current.copy(tempC = 21.4)) }
        RuleNotifier.notify(
            context,
            RuleTrigger(
                rule = NotificationRule(
                    id = 7, name = "Bici",
                    conditions = listOf(RuleCondition("current.temp_c", RuleOp.GT, 15.0)),
                    message = message
                ),
                fingerprint = null, latchKey = null, value = 21.4, at = null
            ),
            cityLabel = "Milano",
            report = report,
            now = LocalDate.of(2026, 9, 23).atTime(9, 0),
            units = UnitSettings()
        )
        return shadowOf(manager).allNotifications.single()
            .extras.getCharSequence(Notification.EXTRA_BIG_TEXT).toString()
    }

    private fun collapsed(): String =
        shadowOf(manager).allNotifications.single().extras.getString(Notification.EXTRA_TEXT).orEmpty()

    /** The reader's message keeps its words; only the number takes the reader's mark. */
    @Config(qualifiers = "it")
    @Test
    fun `a placeholder writes the reader's decimal mark`() {
        post()
        assertEquals("Fuori 21,4°", collapsed())
    }

    @Test
    fun `the reading has its unit`() {
        val why = post().lines().last()
        assertTrue(why, why.endsWith(" · now 21.4°"))
        assertTrue(why, why.first().isUpperCase())
    }

    @Config(qualifiers = "it")
    @Test
    fun `and the reader's decimal mark`() {
        val why = post().lines().last()
        assertTrue(why, why.endsWith(" · ora 21,4°"))
        assertEquals(why.first().uppercaseChar(), why.first())
    }

    /** The value carries its unit; a unit the author already wrote is not printed twice —
     * every message saved before the change says «{current.temp_c}°». */
    @Config(qualifiers = "it")
    @Test
    fun `a placeholder brings its unit, once`() {
        post("Fuori {current.temp_c}")
        assertEquals("Fuori 21,4°", collapsed())
        post("Fuori {current.temp_c}°")
        assertEquals("Fuori 21,4°", collapsed())
        post("Fuori {current.temp_c} °")
        assertEquals("Fuori 21,4 °", collapsed())
    }

    // --- leaving the shade (7 dic 2026) ---

    private fun postTrigger(latchKey: String?, until: java.time.LocalDateTime?): Notification {
        manager.cancelAll()
        RuleNotifier.notify(
            context,
            RuleTrigger(
                rule = NotificationRule(
                    id = 7, name = "Bici",
                    conditions = listOf(RuleCondition("current.temp_c", RuleOp.GT, 15.0)),
                    message = "m"
                ),
                fingerprint = if (latchKey == null) "f" else null, latchKey = latchKey,
                value = 21.4, at = null, until = until
            ),
            cityLabel = "Milano",
            report = sampleWeatherReport(),
            now = LocalDate.of(2026, 9, 23).atTime(9, 0),
            units = UnitSettings()
        )
        return shadowOf(manager).allNotifications.single()
    }

    @Test
    fun `a rule's notification leaves when what it spoke for is over, on the system's timer`() {
        val posted = postTrigger(latchKey = null, until = LocalDate.of(2026, 9, 23).atTime(12, 0))
        assertEquals(java.time.Duration.ofHours(3).toMillis(), posted.timeoutAfter)
        // An instant rule has no end of its own: no timer.
        assertEquals(0L, postTrigger(latchKey = "k:7", until = null).timeoutAfter)
    }

    @Test
    fun `an instant rule's notification goes when its latch does, and only its own`() {
        postTrigger(latchKey = "milano:7", until = null)
        RuleNotifier.withdraw(context, setOf("torino:7"))
        assertEquals(1, manager.activeNotifications.size)
        RuleNotifier.withdraw(context, setOf("milano:7"))
        assertTrue(manager.activeNotifications.isEmpty())
        // A rule's notification with no latch is never taken away by one.
        postTrigger(latchKey = null, until = LocalDate.of(2026, 9, 23).atTime(12, 0))
        RuleNotifier.withdraw(context, setOf("milano:7"))
        assertEquals(1, manager.activeNotifications.size)
    }
}
