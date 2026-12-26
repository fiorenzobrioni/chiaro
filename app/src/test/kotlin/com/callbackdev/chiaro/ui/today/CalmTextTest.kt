package com.callbackdev.chiaro.ui.today

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.domain.ConditionWord
import com.callbackdev.chiaro.domain.DayPart
import com.callbackdev.chiaro.domain.WmoCode
import com.callbackdev.chiaro.domain.settings.UnitSettings
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The quiet day's sentence in words (12 ott 2026): the dry spell and the warmth, each
 * alone or both; in the widgets' brief register only its turn (9 dic 2026) or its ground frost
 * (10 dic 2026).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "it")
class CalmTextTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val timeFmt: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    private val sunday: LocalDate = LocalDate.of(2026, 9, 27)

    private fun text(calm: Headline.Calm, brief: Boolean = false) =
        HeadlineText.of(context, calm, timeFmt, UnitSettings(), brief = brief)

    private val peak = Headline.Calm.Warmth.Peak(LocalDateTime.of(2026, 9, 25, 16, 0), 22.7)

    @Test
    fun `the spell and the peak make one sentence`() {
        val calm = Headline.Calm(Headline.Calm.Dry.Until(sunday, 2, Headline.Falling.RAIN), peak)
        assertEquals("Prossima pioggia domenica, massima 23° verso le 16:00", text(calm))
    }

    /** The hero prints the high right above the sentence (24 dic 2026): the peak is its hour. The
     * difference from yesterday keeps the figure it is a difference of. */
    @Test
    fun `under a printed high the peak is its hour alone`() {
        fun hero(calm: Headline.Calm) = HeadlineText.of(context, calm, timeFmt, UnitSettings(), highShown = true)
        assertEquals(
            "Prossima pioggia domenica, più caldo verso le 16:00",
            hero(Headline.Calm(Headline.Calm.Dry.Until(sunday, 2, Headline.Falling.RAIN), peak))
        )
        assertEquals("Più caldo verso le 16:00", hero(Headline.Calm(null, peak)))
        assertEquals("Massima 23°, 3° meno di ieri", hero(Headline.Calm(null, peak.copy(vsYesterdayC = -3.0))))
    }

    /** 26 dic 2026: a card says the next rain after the sky's word, which its icon says already; a
     * card that prints the word on a line of its own ([Headline.Calm.nowCode] null) keeps its foot. */
    @Test
    fun `a quiet card says the next rain after the sky`() {
        val rain = Headline.Calm(Headline.Calm.Dry.Until(sunday, 1, Headline.Falling.RAIN), peak)
        assertEquals("Sereno, pioggia domani", text(rain.sayingNow(WmoCode.CLEAR.code), brief = true))
        val snow = Headline.Calm(Headline.Calm.Dry.Until(sunday, 2, Headline.Falling.SNOW), null)
        assertEquals("Coperto, neve domenica", text(snow.sayingNow(WmoCode.OVERCAST.code), brief = true))
        assertNull(text(rain, brief = true))
        assertNull(text(Headline.Calm(Headline.Calm.Dry.Days(7), peak).sayingNow(WmoCode.CLEAR.code), brief = true))
    }

    /** 26 dic 2026: the next day that brings something wears a storm. */
    @Test
    fun `the next rain is a storm where its day is one`() {
        val storm = Headline.Calm(Headline.Calm.Dry.Until(sunday, 2, Headline.Falling.RAIN, storm = true), peak)
        assertEquals("Possibili temporali domenica, massima 23° verso le 16:00", text(storm))
        assertEquals("Sereno, forse temporali domenica", text(storm.sayingNow(WmoCode.CLEAR.code), brief = true))
    }

    /** One countdown for Today and the Sky (24 dic 2026): minutes while they matter, then hours. */
    @Test
    fun `how soon is in minutes under three hours and in whole hours past them`() {
        val said = listOf(0L, 18, 60, 80, 179, 180, 209, 210, 379).map { soonText(context.resources, it) }
        assertEquals(
            listOf(null, "tra 18 min", "tra 1 ora", "tra 1 h 20 min", "tra 2 h 59 min", "tra 3 ore", "tra 3 ore", "tra 4 ore", "tra 6 ore"),
            said
        )
    }

    @Test
    fun `tomorrow is tomorrow and snow is snow`() {
        val calm = Headline.Calm(Headline.Calm.Dry.Until(sunday, 1, Headline.Falling.SNOW), null)
        assertEquals("Prossima neve domani", text(calm))
    }

    @Test
    fun `a whole dry forecast and tomorrow's range`() {
        val calm = Headline.Calm(Headline.Calm.Dry.Days(7), Headline.Calm.Warmth.Tomorrow(14.1, 25.9))
        assertEquals("Asciutto per i prossimi 7 giorni, domani tra 14° e 26°", text(calm))
    }

    /** 25 dic 2026: «domani tra 3° e 3°» is no range; the printed degree decides. */
    @Test
    fun `a tomorrow of one degree is not a range`() {
        val calm = Headline.Calm(Headline.Calm.Dry.Days(7), Headline.Calm.Warmth.Tomorrow(2.6, 3.4))
        assertEquals("Asciutto per i prossimi 7 giorni, domani intorno a 3°", text(calm))
    }

    /** The ground frost (Fase 19.3, 2 dic 2026): the evening's second half, in tomorrow's range's
     * place, with no hour and never «sui vetri». */
    @Test
    fun `a frosty evening's second half is the frost`() {
        val frost = Headline.Calm(Headline.Calm.Dry.Days(7), Headline.Calm.Warmth.Frost)
        assertEquals("Asciutto per i prossimi 7 giorni, brina stanotte", text(frost))
        // Alone too, and never «brina adesso» (10 dic 2026).
        assertEquals("Brina stanotte", text(Headline.Calm(null, Headline.Calm.Warmth.Frost)))
    }

    /** The morning the frost is on (10 dic 2026): the first half; after it how the day changes,
     * or the high on a day that holds one sky. */
    @Test
    fun `a frosty morning's first half is the frost`() {
        val morning = Headline.Calm(null, Headline.Calm.Warmth.Peak(LocalDateTime.of(2026, 12, 9, 13, 0), 8.0), morningFrost = true)
        assertEquals("Brina stamattina, massima 8° verso le 13:00", text(morning))
        assertEquals("Brina stamattina", text(Headline.Calm(null, null, morningFrost = true)))
        // The morning summary has no hero above its line, and says the frost first all the same.
        assertEquals("Brina stamattina, massima 8° verso le 13:00", text(morning.sayingNow(WmoCode.CLEAR.code)))
    }

    /** A frosty morning whose sky turns (committente, 10 dic 2026): the turn after the frost, and
     * no high, which the hero prints above the sentence. A card keeps the frost. */
    @Test
    fun `a frosty morning says its turn after the frost`() {
        val sky = listOf(
            OpenDaySentence.Sky(WmoCode.CLEAR.code, listOf(DayPart.MORNING)),
            OpenDaySentence.Sky(WmoCode.OVERCAST.code, listOf(DayPart.AFTERNOON, DayPart.EVENING))
        )
        val turn = OpenDaySentence.Sentence(sky = sky, falls = emptyList(), skip = 1, nowCode = WmoCode.CLEAR.code)
        val morning = Headline.Calm(null, null, turn, morningFrost = true)
        assertEquals("Brina stamattina, coperto dal pomeriggio", text(morning))
        // No word for now after the frost, on the summary either.
        assertEquals("Brina stamattina, coperto dal pomeriggio", text(morning.sayingNow(WmoCode.CLEAR.code)))
        assertEquals("Sereno, brina stamattina", text(morning.sayingNow(WmoCode.CLEAR.code), brief = true))
        assertEquals("Brina stamattina", text(morning, brief = true))

        // Something falling later is said after the frost too; a card, with room for one clause,
        // keeps what falls.
        val drops = OpenDaySentence.Fall(ConditionWord.RAIN, WmoCode.Phase.LIQUID, OpenDaySentence.Register.LIGHT, listOf(DayPart.EVENING))
        val wet = Headline.Calm(null, null, turn.copy(falls = listOf(drops)), morningFrost = true)
        assertEquals("Brina stamattina, coperto dal pomeriggio, qualche goccia in serata", text(wet))
        assertEquals("Qualche goccia in serata", text(wet, brief = true))
        assertEquals("Sereno, qualche goccia in serata", text(wet.sayingNow(WmoCode.CLEAR.code), brief = true))
    }

    /** An evening that already freezes (committente, 12 dic 2026): «gelo stanotte», in the ground
     * frost's place, on the hero, the cards and the summary. */
    @Test
    fun `an evening that already freezes says the frost`() {
        val rain = Headline.Calm.Dry.Until(sunday, 2, Headline.Falling.RAIN)
        val evening = Headline.Calm(rain, Headline.Calm.Warmth.Freeze)
        assertEquals("Prossima pioggia domenica, gelo stanotte", text(evening))
        assertEquals("Gelo stanotte", text(Headline.Calm(null, Headline.Calm.Warmth.Freeze)))
        assertEquals("Sereno, gelo stanotte", text(evening.sayingNow(WmoCode.CLEAR.code), brief = true))
        assertEquals("Gelo stanotte", text(evening, brief = true))
    }

    /** A morning whose air freezes too (committente, 12 dic 2026): «Gelo stamattina», in the
     * ground frost's place and with its halves, on the hero, the cards and the summary. */
    @Test
    fun `a morning whose air freezes says the frost`() {
        val high = Headline.Calm.Warmth.Peak(LocalDateTime.of(2026, 12, 12, 15, 0), 7.4)
        val morning = Headline.Calm(null, high, morningFrost = true, airFreezes = true)
        assertEquals("Gelo stamattina, massima 7° verso le 15:00", text(morning))
        assertEquals("Gelo stamattina", text(Headline.Calm(null, null, morningFrost = true, airFreezes = true)))
        assertEquals("Sereno, gelo stamattina", text(morning.sayingNow(WmoCode.CLEAR.code), brief = true))
        assertEquals("Gelo stamattina", text(morning, brief = true))
        val sky = listOf(
            OpenDaySentence.Sky(WmoCode.PARTLY_CLOUDY.code, listOf(DayPart.MORNING)),
            OpenDaySentence.Sky(WmoCode.CLEAR.code, listOf(DayPart.AFTERNOON, DayPart.EVENING))
        )
        val turn = OpenDaySentence.Sentence(sky = sky, falls = emptyList(), skip = 1, nowCode = WmoCode.MAINLY_CLEAR.code)
        val turning = Headline.Calm(null, null, turn, morningFrost = true, airFreezes = true)
        assertEquals("Gelo stamattina, sereno dal pomeriggio", text(turning))
        assertEquals("Quasi sereno, gelo stamattina", text(turning.sayingNow(WmoCode.MAINLY_CLEAR.code), brief = true))
    }

    /** After a frosty morning's frost, the next rain before the peak (committente, 12 dic 2026):
     * the hero prints the high, and nothing else says tomorrow's rain. */
    @Test
    fun `a frosty morning says the next rain after the frost`() {
        val rain = Headline.Calm.Dry.Until(sunday, 1, Headline.Falling.RAIN)
        assertEquals("Brina stamattina, prossima pioggia domani", text(Headline.Calm(rain, null, morningFrost = true)))
        assertEquals(
            "Gelo stamattina, prossima neve domenica",
            text(Headline.Calm(Headline.Calm.Dry.Until(sunday, 3, Headline.Falling.SNOW), null, morningFrost = true, airFreezes = true))
        )
        // A card keeps the frost, as it always has: it says no dry spell.
        assertEquals("Sereno, brina stamattina", text(Headline.Calm(rain, null, morningFrost = true).sayingNow(WmoCode.CLEAR.code), brief = true))
    }

    /** On a card the frost comes after the sky's word for now, as a morning's turn does (10 dic
     * 2026); alone where the card prints that word on a line of its own. */
    @Test
    fun `a card says the frost after the sky of now`() {
        val evening = Headline.Calm(Headline.Calm.Dry.Days(7), Headline.Calm.Warmth.Frost)
        assertEquals("Sereno, brina stanotte", text(evening.sayingNow(WmoCode.CLEAR.code), brief = true))
        assertEquals("Brina stanotte", text(evening, brief = true))
        val morning = Headline.Calm(null, peak, morningFrost = true)
        assertEquals("Sereno, brina stamattina", text(morning.sayingNow(WmoCode.CLEAR.code), brief = true))
        assertEquals("Brina stamattina", text(morning, brief = true))
        // A quiet day with no frost still leaves the card to the sky's word.
        assertNull(text(Headline.Calm(Headline.Calm.Dry.Days(7), peak).sayingNow(WmoCode.CLEAR.code), brief = true))
    }

    @Test
    fun `the warmth alone keeps its capital`() {
        assertEquals("Massima 23° verso le 16:00", text(Headline.Calm(null, peak)))
    }

    @Test
    fun `the widgets' brief register leaves a quiet day to its own fallback`() {
        assertNull(text(Headline.Calm(Headline.Calm.Dry.Days(7), peak), brief = true))
    }

    @Test
    fun `against yesterday the high drops its hour`() {
        val warmer = Headline.Calm(null, peak.copy(vsYesterdayC = 3.6))
        assertEquals("Massima 23°, 4° più di ieri", text(warmer))
        val cooler = Headline.Calm(Headline.Calm.Dry.Days(7), peak.copy(vsYesterdayC = -3.2))
        assertEquals("Asciutto per i prossimi 7 giorni, massima 23°, 3° meno di ieri", text(cooler))
    }

    /** A quiet morning that still changes (9 dic 2026): its turn in the spell's place, then the
     * peak; on a card, the turn alone. */
    @Test
    fun `a quiet morning's turn takes the spell's place`() {
        val turn = OpenDaySentence.Sentence(
            sky = listOf(
                OpenDaySentence.Sky(WmoCode.OVERCAST.code, listOf(DayPart.MORNING)),
                OpenDaySentence.Sky(WmoCode.MAINLY_CLEAR.code, listOf(DayPart.AFTERNOON, DayPart.EVENING))
            ),
            falls = emptyList(),
            skip = 1,
            nowCode = WmoCode.OVERCAST.code
        )
        val calm = Headline.Calm(null, Headline.Calm.Warmth.Peak(LocalDateTime.of(2026, 12, 9, 13, 0), 8.0), turn)
        assertEquals("Quasi sereno dal pomeriggio, massima 8° verso le 13:00", text(calm))
        assertEquals("Quasi sereno dal pomeriggio", text(calm, brief = true))
        // A card with no line for the sky, the morning summary: the sky of now first.
        assertEquals("Coperto, quasi sereno dal pomeriggio, massima 8° verso le 13:00", text(calm.sayingNow(WmoCode.OVERCAST.code)))
        assertEquals("Coperto, quasi sereno dal pomeriggio", text(calm.sayingNow(WmoCode.OVERCAST.code), brief = true))
    }
}
