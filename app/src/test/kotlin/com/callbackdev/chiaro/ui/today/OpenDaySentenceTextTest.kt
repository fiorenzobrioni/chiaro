package com.callbackdev.chiaro.ui.today

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.domain.ConditionWord
import com.callbackdev.chiaro.domain.DayPart
import com.callbackdev.chiaro.domain.WmoCode
import com.callbackdev.chiaro.ui.today.OpenDaySentence.Fall
import com.callbackdev.chiaro.ui.today.OpenDaySentence.Register
import com.callbackdev.chiaro.ui.today.OpenDaySentence.Sentence
import com.callbackdev.chiaro.ui.today.OpenDaySentence.Sky
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The open day's sentence in words (31 ott 2026): the clauses, their joints, the parts of the
 * day as ranges, no full stop. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "it")
class OpenDaySentenceTextTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    private val allDay = listOf(DayPart.MORNING, DayPart.AFTERNOON, DayPart.EVENING)
    private val overcast = listOf(Sky(WmoCode.OVERCAST.code, allDay))

    private fun rain(vararg parts: DayPart, register: Register = Register.FULL, scattered: Boolean = false) =
        Fall(ConditionWord.RAIN, WmoCode.Phase.LIQUID, register, parts.toList(), scattered)

    private fun text(sentence: Sentence?) = OpenDaySentenceText.of(context, sentence)

    @Test
    fun `a steady dry sky holds all day`() {
        assertEquals("Sereno tutto il giorno", text(Sentence(listOf(Sky(WmoCode.CLEAR.code, allDay)), emptyList())))
    }

    /**
     * Today's row (7 dic 2026) is read on the hours still ahead: a sky that holds is «per il resto
     * della giornata», since by the afternoon «tutto il giorno» would take in a morning gone by.
     * Stretches and falls keep their parts, which are the parts left.
     */
    @Test
    fun `today's row holds for the rest of the day`() {
        val rest = listOf(DayPart.AFTERNOON, DayPart.EVENING)
        assertEquals(
            "Sereno per il resto della giornata",
            OpenDaySentenceText.of(context, Sentence(listOf(Sky(WmoCode.CLEAR.code, rest)), emptyList()), rest = true)
        )
        assertEquals(
            "Coperto, pioggia in serata",
            OpenDaySentenceText.of(context, Sentence(listOf(Sky(WmoCode.OVERCAST.code, rest)), listOf(rain(DayPart.EVENING))), rest = true)
        )
        val turning = listOf(Sky(WmoCode.CLEAR.code, listOf(DayPart.AFTERNOON)), Sky(WmoCode.OVERCAST.code, listOf(DayPart.EVENING)))
        assertEquals(
            "Sereno nel pomeriggio, coperto in serata",
            OpenDaySentenceText.of(context, Sentence(turning, emptyList()), rest = true)
        )
    }

    /** The morning's ground frost (Fase 19.3, 2 dic 2026), tomorrow's row only: with the morning's
     * sky since 26 dic 2026, never after the evening, where it was the next day's. */
    @Test
    fun `the morning's frost stands with the morning's sky`() {
        assertEquals(
            "Sereno tutto il giorno, brina al mattino",
            text(Sentence(listOf(Sky(WmoCode.CLEAR.code, allDay)), emptyList(), frost = true))
        )
        assertEquals("Coperto, brina al mattino, pioggia nel pomeriggio", text(Sentence(overcast, listOf(rain(DayPart.AFTERNOON)), frost = true)))
        // The night's air freezes too (12 dic 2026): the word the hero and the summary use.
        assertEquals(
            "Sereno tutto il giorno, gelo al mattino",
            text(Sentence(listOf(Sky(WmoCode.CLEAR.code, allDay)), emptyList(), frost = true, freeze = true))
        )
    }

    private val turning = listOf(
        Sky(WmoCode.FOG.code, listOf(DayPart.MORNING)),
        Sky(WmoCode.PARTLY_CLOUDY.code, listOf(DayPart.AFTERNOON)),
        Sky(WmoCode.MAINLY_CLEAR.code, listOf(DayPart.EVENING))
    )
    private val ice = Fall(ConditionWord.FREEZING_DRIZZLE, WmoCode.Phase.FREEZING, Register.FULL, listOf(DayPart.NIGHT))

    /** 26 dic 2026, the committente's phone, Bellusco: «Nebbia al mattino, nuvoloso nel pomeriggio,
     * quasi sereno in serata, pioviggine gelata nella notte, gelo al mattino» over a drizzle of
     * midnight and one, read as the night after. */
    @Test
    fun `the night comes first, and the frost with the morning`() {
        assertEquals(
            "Possibile pioviggine che gela nella notte, nebbia con gelo al mattino, nuvoloso nel pomeriggio",
            text(Sentence(turning, listOf(ice), frost = true, freeze = true))
        )
        // A sky that goes past the morning: the frost before it.
        val later = listOf(Sky(WmoCode.CLEAR.code, listOf(DayPart.MORNING, DayPart.AFTERNOON)), Sky(WmoCode.OVERCAST.code, listOf(DayPart.EVENING)))
        assertEquals("Brina al mattino, sereno fino al pomeriggio, coperto in serata", text(Sentence(later, emptyList(), frost = true)))
    }

    /** The same Sunday, two hours later: «nebbia gelata con gelo al mattino» would say it twice. */
    @Test
    fun `a freezing fog of the morning says the frost`() {
        val sky = listOf(
            Sky(WmoCode.RIME_FOG.code, listOf(DayPart.MORNING)),
            Sky(WmoCode.PARTLY_CLOUDY.code, listOf(DayPart.AFTERNOON)),
            Sky(WmoCode.FOG.code, listOf(DayPart.EVENING))
        )
        assertEquals(
            "Possibile pioviggine che gela nella notte, nebbia gelata al mattino, nebbia in serata",
            text(Sentence(sky, listOf(ice), frost = true, freeze = true))
        )
    }

    /** 27 dic 2026: a fog that has not begun is a possibility, and the morning's frost is not. */
    @Test
    fun `a fog ahead is possible, and leaves the frost its certainty`() {
        val fog = turning.mapIndexed { i, sky -> if (i == 0) sky.copy(possible = true) else sky }
        assertEquals("Possibile nebbia al mattino, nuvoloso nel pomeriggio, quasi sereno in serata", text(Sentence(fog, emptyList())))
        val frosty = "Gelo al mattino con possibile nebbia, nuvoloso nel pomeriggio, quasi sereno in serata"
        assertEquals(frosty, text(Sentence(fog, emptyList(), frost = true, freeze = true)))
        // «Nebbia gelata» would say the frost twice, and make it a possibility.
        val rime = listOf(fog[0].copy(code = WmoCode.RIME_FOG.code)) + fog.drop(1)
        assertEquals(frosty, text(Sentence(rime, emptyList(), frost = true, freeze = true)))
        // After what falls, and before it without «prima»: «il prima possibile» is another thing.
        assertEquals(
            "Pioggia dal pomeriggio alla sera, possibile nebbia al mattino",
            text(Sentence(listOf(fog[0], Sky(WmoCode.OVERCAST.code, listOf(DayPart.AFTERNOON, DayPart.EVENING))), listOf(rain(DayPart.AFTERNOON, DayPart.EVENING)), lead = true))
        )
    }

    @Test
    fun `what is the night's alone comes before a sky that holds`() {
        assertEquals("Pioggia nella notte, poi coperto", text(Sentence(overcast, listOf(rain(DayPart.NIGHT)))))
        assertEquals(
            "Possibile pioviggine che gela nella notte, poi coperto, pioggia in serata",
            text(Sentence(overcast, listOf(ice, rain(DayPart.EVENING))))
        )
        assertEquals("Possibile qualche temporale nella notte, poi coperto", text(Sentence(overcast, emptyList(), storm(DayPart.NIGHT))))
        // Over a sky told by its parts, whatever begins in the night.
        assertEquals(
            "Pioggia dalla notte al mattino, nebbia al mattino, nuvoloso nel pomeriggio",
            text(Sentence(turning, listOf(rain(DayPart.NIGHT, DayPart.MORNING))))
        )
        // With no when there is no night to misread.
        assertEquals("Coperto, possibile pioviggine che gela", text(Sentence(overcast, listOf(ice.copy(timed = false)))))
    }

    @Test
    @Config(qualifiers = "en")
    fun `the night first, in English`() {
        assertEquals(
            "Freezing drizzle possible overnight, fog with frost in the morning, partly cloudy in the afternoon",
            text(Sentence(turning, listOf(ice), frost = true, freeze = true))
        )
        assertEquals("Rain overnight, then overcast", text(Sentence(overcast, listOf(rain(DayPart.NIGHT)))))
    }

    @Test
    fun `the sky's stretches, each by its parts`() {
        val sky = listOf(Sky(WmoCode.CLEAR.code, listOf(DayPart.MORNING)), Sky(WmoCode.OVERCAST.code, listOf(DayPart.AFTERNOON, DayPart.EVENING)))
        assertEquals("Sereno al mattino, coperto dal pomeriggio", text(Sentence(sky, emptyList())))
        val later = listOf(Sky(WmoCode.PARTLY_CLOUDY.code, listOf(DayPart.MORNING, DayPart.AFTERNOON)), Sky(WmoCode.OVERCAST.code, listOf(DayPart.EVENING)))
        assertEquals("Nuvoloso fino al pomeriggio, coperto in serata", text(Sentence(later, emptyList())))
        val three = listOf(
            Sky(WmoCode.FOG.code, listOf(DayPart.MORNING)),
            Sky(WmoCode.MAINLY_CLEAR.code, listOf(DayPart.AFTERNOON)),
            Sky(WmoCode.OVERCAST.code, listOf(DayPart.EVENING))
        )
        assertEquals("Nebbia al mattino, quasi sereno nel pomeriggio, coperto in serata", text(Sentence(three, emptyList())))
    }

    @Test
    fun `a steady sky is its bare word in front of what falls`() {
        assertEquals("Coperto, pioggia nel pomeriggio", text(Sentence(overcast, listOf(rain(DayPart.AFTERNOON)))))
    }

    // ------------------------------------------------ what falls first (26 dic 2026)

    private val clearing = listOf(
        Sky(WmoCode.CLEAR.code, listOf(DayPart.MORNING)),
        Sky(WmoCode.PARTLY_CLOUDY.code, listOf(DayPart.AFTERNOON)),
        Sky(WmoCode.OVERCAST.code, listOf(DayPart.EVENING))
    )

    /** A row whose icon falls: what falls, then the sky of the parts it does not fall in. */
    private fun lead(sky: List<Sky>, vararg falls: Fall, storm: OpenDaySentence.Storm? = null, frost: Boolean = false) =
        text(Sentence(sky, falls.toList(), storm, frost, lead = true))

    @Test
    fun `under an icon that falls, what falls comes first`() {
        val fair = listOf(Sky(WmoCode.MAINLY_CLEAR.code, allDay))
        assertEquals("Pioggia in serata, prima quasi sereno", lead(fair, rain(DayPart.EVENING)))
        assertEquals("Pioggia al mattino, poi quasi sereno", lead(fair, rain(DayPart.MORNING)))
        assertEquals("Pioggia nel pomeriggio, per il resto quasi sereno", lead(fair, rain(DayPart.AFTERNOON)))
        assertEquals("Pioggia al mattino e in serata, per il resto quasi sereno", lead(fair, rain(DayPart.MORNING, DayPart.EVENING)))
        assertEquals("Pioggia dal mattino alla sera", lead(fair, rain(*allDay.toTypedArray())))
        assertEquals(
            "Pioggia a tratti dal mattino alla sera, per il resto quasi sereno",
            lead(fair, rain(*allDay.toTypedArray(), scattered = true))
        )
    }

    @Test
    fun `the skies around it keep the order of the day`() {
        assertEquals("Pioggia in serata, prima sereno al mattino, nuvoloso nel pomeriggio", lead(clearing, rain(DayPart.EVENING)))
        assertEquals("Pioggia nel pomeriggio, prima sereno, poi coperto", lead(clearing, rain(DayPart.AFTERNOON)))
        assertEquals("Pioggia al mattino, poi nuvoloso nel pomeriggio, coperto in serata", lead(clearing, rain(DayPart.MORNING)))
        // The night has said its own hour: «prima» is before the afternoon's rain.
        assertEquals("Pioggia nella notte e nel pomeriggio, prima sereno, poi coperto", lead(clearing, rain(DayPart.NIGHT, DayPart.AFTERNOON)))
        // With no when there is no before and no after.
        assertEquals("Pioggia, per il resto coperto", lead(overcast, rain(DayPart.EVENING).copy(timed = false)))
    }

    @Test
    fun `three clauses at the most, and the sky gives way`() {
        val snow = Fall(ConditionWord.SNOW, WmoCode.Phase.FROZEN, Register.FULL, listOf(DayPart.EVENING))
        assertEquals("Pioggia nel pomeriggio, neve in serata, prima sereno", lead(clearing, rain(DayPart.AFTERNOON), snow))
        assertEquals(
            "Pioggia in serata, possibile qualche temporale nel pomeriggio, prima sereno al mattino",
            lead(clearing, rain(DayPart.EVENING), storm = storm(DayPart.AFTERNOON))
        )
        // The storm in the rain's own part has the same when.
        assertEquals("Pioggia in serata, possibile qualche temporale, prima coperto", lead(overcast, rain(DayPart.EVENING), storm = storm(DayPart.EVENING)))
        // Under an icon that is a sky, the sky something falls all over goes first.
        assertEquals(
            "Sereno al mattino, nuvoloso nel pomeriggio, qualche goccia in serata",
            text(Sentence(clearing, listOf(rain(DayPart.EVENING, register = Register.LIGHT))))
        )
    }

    @Test
    fun `the frost keeps the morning, dry or wet`() {
        assertEquals("Pioggia in serata, prima coperto con brina al mattino", lead(overcast, rain(DayPart.EVENING), frost = true))
        assertEquals("Brina al mattino, pioggia al mattino, poi coperto", lead(overcast, rain(DayPart.MORNING), frost = true))
    }

    @Test
    fun `a storm of the day is a possibility here too`() {
        val thunder = Fall(ConditionWord.THUNDERSTORM, WmoCode.Phase.LIQUID, Register.FULL, listOf(DayPart.AFTERNOON))
        assertEquals("Possibile temporale nel pomeriggio, per il resto coperto", lead(overcast, thunder))
    }

    @Test
    @Config(qualifiers = "en")
    fun `what falls first, in English`() {
        assertEquals("Rain in the evening, overcast before that", lead(overcast, rain(DayPart.EVENING)))
        assertEquals("Rain in the evening, before that clear in the morning, partly cloudy in the afternoon", lead(clearing, rain(DayPart.EVENING)))
        assertEquals("Rain in the morning, then overcast", lead(overcast, rain(DayPart.MORNING)))
        assertEquals("Rain in the afternoon, otherwise overcast", lead(overcast, rain(DayPart.AFTERNOON)))
    }

    @Test
    fun `the parts of the day as ranges`() {
        assertEquals(
            "Coperto, pioggia dal pomeriggio alla sera",
            text(Sentence(overcast, listOf(rain(DayPart.AFTERNOON, DayPart.EVENING))))
        )
        assertEquals(
            "Coperto, pioggia dalla notte al pomeriggio",
            text(Sentence(overcast, listOf(rain(DayPart.NIGHT, DayPart.MORNING, DayPart.AFTERNOON))))
        )
        assertEquals("Coperto, pioggia nella notte e in serata", text(Sentence(overcast, listOf(rain(DayPart.NIGHT, DayPart.EVENING)))))
        assertEquals(
            "Coperto, pioggia a tratti dal mattino alla sera",
            text(Sentence(overcast, listOf(rain(*allDay.toTypedArray(), scattered = true))))
        )
        assertEquals("Pioggia tutto il giorno", text(Sentence(emptyList(), listOf(rain(*DayPart.entries.toTypedArray())))))
    }

    @Test
    fun `the light register is a few drops or a few flakes`() {
        val cloudy = listOf(Sky(WmoCode.PARTLY_CLOUDY.code, allDay))
        assertEquals(
            "Nuvoloso, qualche goccia nel pomeriggio",
            text(Sentence(cloudy, listOf(rain(DayPart.AFTERNOON, register = Register.LIGHT))))
        )
        val flakes = Fall(ConditionWord.SNOW_LIGHT, WmoCode.Phase.FROZEN, Register.LIGHT, listOf(DayPart.MORNING))
        assertEquals("Nuvoloso, qualche fiocco al mattino", text(Sentence(cloudy, listOf(flakes))))
    }

    @Test
    fun `the words are the states' own`() {
        val falls = listOf(
            Fall(ConditionWord.SNOW, WmoCode.Phase.FROZEN, Register.FULL, listOf(DayPart.MORNING)),
            Fall(ConditionWord.RAIN_LIKELY, WmoCode.Phase.LIQUID, Register.POSSIBLE, listOf(DayPart.EVENING))
        )
        assertEquals("Coperto, neve al mattino, pioggia possibile in serata", text(Sentence(overcast, falls)))
    }

    @Test
    fun `past the third day what falls has no when`() {
        val untimed = { f: Fall -> f.copy(timed = false) }
        assertEquals("Coperto, pioggia", text(Sentence(overcast, listOf(untimed(rain(DayPart.AFTERNOON, DayPart.EVENING))))))
        assertEquals(
            "Coperto, pioggia a tratti",
            text(Sentence(overcast, listOf(untimed(rain(*allDay.toTypedArray(), scattered = true)))))
        )
        val cloudy = listOf(Sky(WmoCode.PARTLY_CLOUDY.code, allDay))
        assertEquals(
            "Nuvoloso, qualche goccia",
            text(Sentence(cloudy, listOf(untimed(rain(DayPart.AFTERNOON, register = Register.LIGHT)))))
        )
        val possible = Fall(ConditionWord.THUNDERSTORM_POSSIBLE, WmoCode.Phase.NONE, Register.POSSIBLE, listOf(DayPart.EVENING), timed = false)
        val sky = listOf(Sky(WmoCode.CLEAR.code, listOf(DayPart.MORNING)), Sky(WmoCode.OVERCAST.code, listOf(DayPart.AFTERNOON, DayPart.EVENING)))
        assertEquals("Sereno al mattino, coperto dal pomeriggio, temporali possibili", text(Sentence(sky, listOf(possible))))
    }

    @Test
    fun `nothing to say is null`() {
        assertNull(text(null))
        assertNull(text(Sentence(emptyList(), emptyList())))
    }

    // ------------------------------------------------ the day's possible storm (17.5)

    private fun storm(vararg parts: DayPart, timed: Boolean = true) = OpenDaySentence.Storm(parts.toList(), timed)

    @Test
    fun `the possible storm is the last clause, with its part of the day`() {
        assertEquals(
            "Coperto, pioggia nel pomeriggio, possibile qualche temporale nel pomeriggio",
            text(Sentence(overcast, listOf(rain(DayPart.AFTERNOON)), storm(DayPart.AFTERNOON)))
        )
        assertEquals(
            "Coperto, qualche goccia nel pomeriggio, possibile qualche temporale dal pomeriggio alla sera",
            text(Sentence(overcast, listOf(rain(DayPart.AFTERNOON, register = Register.LIGHT)), storm(DayPart.AFTERNOON, DayPart.EVENING)))
        )
        assertEquals(
            "Coperto, possibile qualche temporale nella notte e nel pomeriggio",
            text(Sentence(overcast, emptyList(), storm(DayPart.NIGHT, DayPart.AFTERNOON)))
        )
    }

    @Test
    fun `a sky beside a possible storm is not «tutto il giorno»`() {
        // A sky that holds all day is its bare word in front of the storm, as in front of a fall.
        assertEquals("Coperto, possibile qualche temporale in serata", text(Sentence(overcast, emptyList(), storm(DayPart.EVENING))))
    }

    @Test
    fun `no when past the third day, nor over the whole day`() {
        assertEquals(
            "Coperto, pioggia, possibile qualche temporale",
            text(Sentence(overcast, listOf(rain(DayPart.AFTERNOON).copy(timed = false)), storm(DayPart.AFTERNOON, timed = false)))
        )
        // All four parts: «tutto il giorno» would read as a storm all day.
        assertEquals("possibile qualche temporale", OpenDaySentenceText.storm(context, DayPart.entries.toList()))
    }

    @Test
    fun `the line and the cards' brief form`() {
        assertEquals("Possibile qualche temporale nel pomeriggio", OpenDaySentenceText.stormLine(context, listOf(DayPart.AFTERNOON)))
        assertEquals("Possibile temporale nel pomeriggio", OpenDaySentenceText.stormBrief(context, listOf(DayPart.AFTERNOON)))
        assertEquals("Possibile temporale oggi", OpenDaySentenceText.stormBrief(context, listOf(DayPart.AFTERNOON, DayPart.EVENING)))
    }

    @Test
    @Config(qualifiers = "en")
    fun `the possible storm in English`() {
        assertEquals(
            "Overcast, rain in the afternoon, a chance of thunderstorms in the afternoon",
            text(Sentence(overcast, listOf(rain(DayPart.AFTERNOON)), storm(DayPart.AFTERNOON)))
        )
        assertEquals("A chance of thunderstorms from the afternoon into the evening", OpenDaySentenceText.stormLine(context, listOf(DayPart.AFTERNOON, DayPart.EVENING)))
        assertEquals("Chance of storms in the afternoon", OpenDaySentenceText.stormBrief(context, listOf(DayPart.AFTERNOON)))
        assertEquals("Chance of storms today", OpenDaySentenceText.stormBrief(context, listOf(DayPart.MORNING, DayPart.EVENING)))
    }

    @Test
    @Config(qualifiers = "en")
    fun `in English`() {
        val sky = listOf(Sky(WmoCode.CLEAR.code, listOf(DayPart.MORNING)), Sky(WmoCode.OVERCAST.code, listOf(DayPart.AFTERNOON, DayPart.EVENING)))
        assertEquals(
            "Clear in the morning, overcast from the afternoon, rain in the evening",
            text(Sentence(sky, listOf(rain(DayPart.EVENING))))
        )
        assertEquals(
            "Overcast, a few drops in the afternoon",
            text(Sentence(overcast, listOf(rain(DayPart.AFTERNOON, register = Register.LIGHT))))
        )
        assertEquals(
            "Overcast, rain on and off from the morning into the evening",
            text(Sentence(overcast, listOf(rain(*allDay.toTypedArray(), scattered = true))))
        )
        assertEquals(
            "Partly cloudy through the afternoon, overcast in the evening",
            text(Sentence(listOf(Sky(WmoCode.PARTLY_CLOUDY.code, listOf(DayPart.MORNING, DayPart.AFTERNOON)), Sky(WmoCode.OVERCAST.code, listOf(DayPart.EVENING))), emptyList()))
        )
        assertEquals("Mostly clear all day", text(Sentence(listOf(Sky(WmoCode.MAINLY_CLEAR.code, allDay)), emptyList())))
        assertEquals(
            "Overcast, rain on and off",
            text(Sentence(overcast, listOf(rain(*allDay.toTypedArray(), scattered = true).copy(timed = false))))
        )
    }

    /**
     * A quiet morning's turn (9 dic 2026): the stretch the reader is in goes, the hero says it; on
     * a card, one clause, what falls first. Where nothing beside it says the sky of now (a card,
     * the morning summary), that word comes first.
     */
    @Test
    fun `the turn leaves the stretch the hero shows`() {
        val sky = listOf(Sky(WmoCode.OVERCAST.code, listOf(DayPart.MORNING)), Sky(WmoCode.MAINLY_CLEAR.code, listOf(DayPart.AFTERNOON, DayPart.EVENING)))
        val turn = Sentence(sky, emptyList(), skip = 1, nowCode = WmoCode.VEILED.code)
        assertEquals("Quasi sereno dal pomeriggio", OpenDaySentenceText.of(context, turn, rest = true))
        assertEquals("Quasi sereno dal pomeriggio", OpenDaySentenceText.brief(context, turn))
        val wet = Sentence(overcast, listOf(rain(DayPart.EVENING)), skip = 1, nowCode = WmoCode.OVERCAST.code)
        assertEquals("Pioggia in serata", OpenDaySentenceText.of(context, wet, rest = true))
        val turningWet = Sentence(sky, listOf(rain(DayPart.EVENING)), skip = 1, nowCode = WmoCode.VEILED.code)
        assertEquals("Pioggia in serata", OpenDaySentenceText.brief(context, turningWet))
    }

    @Test
    fun `where nothing says the sky of now, the turn says it first`() {
        val sky = listOf(Sky(WmoCode.OVERCAST.code, listOf(DayPart.MORNING)), Sky(WmoCode.MAINLY_CLEAR.code, listOf(DayPart.AFTERNOON, DayPart.EVENING)))
        val turn = Sentence(sky, emptyList(), skip = 1, nowCode = WmoCode.VEILED.code, sayNow = true)
        assertEquals("Velato, quasi sereno dal pomeriggio", OpenDaySentenceText.of(context, turn, rest = true))
        assertEquals("Velato, quasi sereno dal pomeriggio", OpenDaySentenceText.brief(context, turn))
        val wet = turn.copy(falls = listOf(rain(DayPart.EVENING)))
        assertEquals("Velato, pioggia in serata", OpenDaySentenceText.brief(context, wet))
        // Before dawn the morning is said too, after the night's sky.
        assertEquals("Sereno, coperto al mattino", OpenDaySentenceText.brief(context, turn.copy(skip = 0, nowCode = WmoCode.CLEAR.code)))
    }
}
