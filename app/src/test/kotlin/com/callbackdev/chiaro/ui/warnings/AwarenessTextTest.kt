package com.callbackdev.chiaro.ui.warnings

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.domain.warnings.AwarenessHazard
import com.callbackdev.chiaro.domain.warnings.AwarenessHazard.FOG
import com.callbackdev.chiaro.domain.warnings.AwarenessHazard.SNOW_ICE
import com.callbackdev.chiaro.domain.warnings.AwarenessHazard.WIND
import com.callbackdev.chiaro.domain.warnings.AwarenessWindow
import com.callbackdev.chiaro.domain.warnings.HazardAwareness
import com.callbackdev.chiaro.domain.warnings.PlaceAwareness
import com.callbackdev.chiaro.domain.warnings.WarningLevel
import com.callbackdev.chiaro.domain.settings.UnitSettings
import com.callbackdev.chiaro.domain.warnings.WarningLevel.ORANGE
import com.callbackdev.chiaro.domain.warnings.WarningLevel.RED
import com.callbackdev.chiaro.domain.warnings.WarningLevel.YELLOW
import com.callbackdev.chiaro.ui.today.Headline
import com.callbackdev.chiaro.ui.today.HeadlineText
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The words of the Aeronautica Militare's awareness levels (Fase 20). The claim worth a test
 * of its own: **no sentence here says «allerta»**, which is the Protezione Civile's word and
 * the one the issuer's own CAP asks not to be read into its levels.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "it")
class AwarenessTextTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val rome: ZoneId = ZoneId.of("Europe/Rome")
    private val clock: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    private val it: Locale = Locale.ITALIAN

    /** 4 dic 2026, 10:00 in Rome. */
    private val now: Instant = Instant.parse("2026-12-04T09:00:00Z")

    private fun window(onset: String, expires: String, level: WarningLevel = YELLOW) =
        AwarenessWindow(level, Instant.parse(onset), Instant.parse(expires))

    private fun hazard(hazard: AwarenessHazard, level: WarningLevel = YELLOW) =
        HazardAwareness(hazard, listOf(window("2026-12-04T00:00:00Z", "2026-12-04T11:59:00Z", level)))

    private fun place(vararg hazards: HazardAwareness, unread: Boolean = false) =
        PlaceAwareness("Lombardia", hazards.toList(), unread, sentAt = Instant.parse("2026-12-03T09:34:03Z"))

    @Test
    fun `one phenomenon, one level`() {
        assertEquals("Livello giallo per nebbia", AwarenessText.sentence(context, place(hazard(FOG))))
    }

    @Test
    fun `a clause a level, the highest first, and a list read as a list`() {
        assertEquals(
            "Livello arancione per vento, giallo per neve e ghiaccio e nebbia",
            AwarenessText.sentence(context, place(hazard(WIND, ORANGE), hazard(SNOW_ICE), hazard(FOG)))
        )
        assertEquals(
            "Livello giallo per vento, temporali e nebbia",
            AwarenessText.sentence(
                context, place(hazard(WIND), hazard(AwarenessHazard.THUNDERSTORM), hazard(FOG))
            )
        )
    }

    @Test
    fun `a region nothing could be read of says so`() {
        assertEquals(
            // The issuer is on the card's second line (5 dic 2026): in the title its name was
            // where a phone broke the line, «dell'Aeronautica / Militare».
            "Segnalazioni non leggibili",
            AwarenessText.sentence(context, place(unread = true))
        )
    }

    @Test
    fun `nothing here says allerta`() {
        val all = AwarenessHazard.entries.map { hazard(it, WarningLevel.RED) }
        listOf(place(*all.toTypedArray()), place(hazard(FOG)), place(unread = true)).forEach {
            assertFalse(AwarenessText.sentence(context, it).contains("allerta", ignoreCase = true))
        }
    }

    @Test
    fun `under way - until its hour, the fifty-ninth minute said as the hour it means`() {
        // Until 12:59 in Rome today, the issuer's way of writing 13.
        assertEquals(
            "fino alle 13:00",
            AwarenessText.whenPhrase(context, window("2026-12-03T19:00:00Z", "2026-12-04T11:59:00Z"), now, rome, clock, it)
        )
        assertEquals(
            "fino a domani alle 13:00",
            AwarenessText.whenPhrase(context, window("2026-12-04T00:00:00Z", "2026-12-05T11:59:00Z"), now, rome, clock, it)
        )
        assertEquals(
            "fino a dom 6 alle 18:30",
            AwarenessText.whenPhrase(context, window("2026-12-04T00:00:00Z", "2026-12-06T17:30:00Z"), now, rome, clock, it)
        )
    }

    @Test
    fun `a window that ends with its day ends at midnight, of that day`() {
        // 23:59 in Rome on Saturday the 5th: not «dom 6 alle 00:00».
        assertEquals(
            "fino a mezzanotte",
            AwarenessText.whenPhrase(context, window("2026-12-04T00:00:00Z", "2026-12-04T22:59:00Z"), now, rome, clock, it)
        )
        assertEquals(
            "fino a domani a mezzanotte",
            AwarenessText.whenPhrase(context, window("2026-12-04T00:00:00Z", "2026-12-05T22:59:00Z"), now, rome, clock, it)
        )
        assertEquals(
            "fino a dom 6 a mezzanotte",
            AwarenessText.whenPhrase(context, window("2026-12-04T00:00:00Z", "2026-12-06T23:00:00Z"), now, rome, clock, it)
        )
        assertEquals(
            "Oggi, 01:00 – mezzanotte",
            AwarenessText.range(
                context, window("2026-12-04T00:00:00Z", "2026-12-04T22:59:00Z"),
                now.atZone(rome).toLocalDate(), rome, clock, it
            )
        )
    }

    @Test
    fun `when a look was, from where the reader stands`() {
        val today = now.atZone(rome).toLocalDate()
        fun at(instant: String) = AwarenessText.at(context, Instant.parse(instant), today, rome, clock, it)
        assertEquals("alle 09:42", at("2026-12-04T08:42:00Z"))
        assertEquals("ieri alle 18:20", at("2026-12-03T17:20:00Z"))
        assertEquals("mer 2 alle 18:20", at("2026-12-02T17:20:00Z"))
    }

    @Test
    fun `when the levels were issued, the day always said`() {
        // The sheet's line under its title (5 dic 2026): «oggi» spelled out, unlike [at].
        val today = now.atZone(rome).toLocalDate()
        fun issued(instant: String) = AwarenessText.issued(context, Instant.parse(instant), today, rome, clock, it)
        assertEquals("Emesso oggi alle 09:42", issued("2026-12-04T08:42:00Z"))
        assertEquals("Emesso ieri alle 18:20", issued("2026-12-03T17:20:00Z"))
        assertEquals("Emesso mer 2 alle 18:20", issued("2026-12-02T17:20:00Z"))
        // The place's midnight, not UTC's: 00:30 in Rome is today there.
        assertEquals("Emesso oggi alle 00:30", issued("2026-12-03T23:30:00Z"))
    }

    @Test
    fun `the card says when the levels were issued, whole and short, the day only when not today`() {
        // The card's line after the issuer (5 dic 2026), as the Protezione Civile's card says
        // its bulletin's: «Aeronautica Militare, emesso alle 09:42», or where that does not
        // fit, «Aeronautica Militare, ore 09:42».
        val today = now.atZone(rome).toLocalDate()
        fun whole(instant: String) = AwarenessText.cardIssued(context, Instant.parse(instant), today, rome, clock, it)
        fun short(instant: String) = AwarenessText.issuedShort(context, Instant.parse(instant), today, rome, clock, it)
        assertEquals("emesso alle 09:42", whole("2026-12-04T08:42:00Z"))
        assertEquals("emesso ieri alle 18:20", whole("2026-12-03T17:20:00Z"))
        assertEquals("emesso mer 2 alle 18:20", whole("2026-12-02T17:20:00Z"))
        assertEquals("ore 09:42", short("2026-12-04T08:42:00Z"))
        assertEquals("ieri ore 18:20", short("2026-12-03T17:20:00Z"))
        assertEquals("mer 2, 18:20", short("2026-12-02T17:20:00Z"))
        // The place's midnight, not UTC's.
        assertEquals("emesso alle 00:30", whole("2026-12-03T23:30:00Z"))
        assertEquals("ore 00:30", short("2026-12-03T23:30:00Z"))
    }

    @Test
    fun `the answers of Alerts do not say allerta either`() {
        listOf(
            com.callbackdev.chiaro.R.string.awareness_answer_none,
            com.callbackdev.chiaro.R.string.awareness_answer_stale,
            com.callbackdev.chiaro.R.string.awareness_answer_unread,
            com.callbackdev.chiaro.R.string.awareness_answer_waiting,
            com.callbackdev.chiaro.R.string.awareness_answer_waiting_detail,
            com.callbackdev.chiaro.R.string.awareness_sheet_none,
            com.callbackdev.chiaro.R.string.awareness_banner_issuer,
            com.callbackdev.chiaro.R.string.awareness_banner_source,
            com.callbackdev.chiaro.R.string.awareness_card_issued_today,
            com.callbackdev.chiaro.R.string.awareness_card_issued_yesterday,
            com.callbackdev.chiaro.R.string.awareness_card_issued_day
        ).forEach { assertFalse(context.getString(it).contains("allerta", ignoreCase = true)) }
    }

    @Test
    fun `to come - from its hour`() {
        assertEquals(
            "dalle 20:00",
            AwarenessText.whenPhrase(context, window("2026-12-04T19:00:00Z", "2026-12-05T11:59:00Z"), now, rome, clock, it)
        )
        assertEquals(
            "da domani alle 01:00",
            AwarenessText.whenPhrase(context, window("2026-12-05T00:00:00Z", "2026-12-05T11:59:00Z"), now, rome, clock, it)
        )
    }

    @Test
    fun `a window whole, for the sheet`() {
        val today = now.atZone(rome).toLocalDate()
        assertEquals(
            "Domani, 01:00 – 13:00",
            AwarenessText.range(context, window("2026-12-05T00:00:00Z", "2026-12-05T11:59:00Z"), today, rome, clock, it)
        )
        assertEquals(
            "Ieri 20:00 – oggi 13:00",
            AwarenessText.range(context, window("2026-12-03T19:00:00Z", "2026-12-04T11:59:00Z"), today, rome, clock, it)
        )
        assertEquals(
            "Oggi 01:00 – domani 13:00",
            AwarenessText.range(context, window("2026-12-04T00:00:00Z", "2026-12-05T11:59:00Z"), today, rome, clock, it)
        )
    }

    // ------------------------------------------------------------ the hero's sentence (20.3)

    private fun headline(level: WarningLevel, today: Boolean, brief: Boolean = false, vararg hazards: AwarenessHazard) =
        HeadlineText.of(
            context,
            Headline.Awareness(level, hazards.toList().ifEmpty { listOf(WIND) }, "Lombardia", today),
            clock, UnitSettings(), brief = brief
        )!!

    @Test
    fun `the hero's sentence leads with the region, and says the level, what for and which day`() {
        assertEquals("Lombardia: livello arancione per vento, oggi", headline(ORANGE, today = true))
        assertEquals("Lombardia: livello rosso per vento, domani", headline(RED, today = false))
        assertEquals(
            "Lombardia: livello arancione per vento e neve e ghiaccio, oggi",
            headline(ORANGE, true, false, WIND, SNOW_ICE)
        )
        // The brief one, for the cards (20.4), drops the day and puts the region last, so a
        // card too narrow for it cuts the region and keeps what the level is for.
        assertEquals("Livello arancione per vento · Lombardia", headline(ORANGE, today = true, brief = true))
        // Tomorrow keeps its day on the cards (13 dic 2026), as the alert's does.
        assertEquals("Livello arancione domani per vento · Lombardia", headline(ORANGE, today = false, brief = true))
    }

    @Test
    fun `the hero's sentence does not say allerta, and neither do the switch and its channels`() {
        listOf(ORANGE, RED).forEach { level ->
            listOf(true, false).forEach { brief ->
                assertFalse(headline(level, today = true, brief = brief).contains("allerta", ignoreCase = true))
            }
        }
        listOf(
            com.callbackdev.chiaro.R.string.alerts_group_awareness,
            com.callbackdev.chiaro.R.string.awareness_switch_title,
            com.callbackdev.chiaro.R.string.awareness_switch_desc,
            com.callbackdev.chiaro.R.string.awareness_switch_when,
            com.callbackdev.chiaro.R.string.awareness_from_yellow,
            com.callbackdev.chiaro.R.string.awareness_from_orange,
            com.callbackdev.chiaro.R.string.notif_channel_awareness_high,
            com.callbackdev.chiaro.R.string.notif_channel_awareness_yellow,
            com.callbackdev.chiaro.R.string.notif_awareness_collapsed,
            com.callbackdev.chiaro.R.string.notif_awareness_window
        ).forEach { assertFalse(context.getString(it).contains("allerta", ignoreCase = true)) }
    }
}
