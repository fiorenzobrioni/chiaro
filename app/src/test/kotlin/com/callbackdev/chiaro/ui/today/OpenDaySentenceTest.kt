package com.callbackdev.chiaro.ui.today

import com.callbackdev.chiaro.domain.ConditionWord
import com.callbackdev.chiaro.domain.DayPart
import com.callbackdev.chiaro.domain.WmoCode
import com.callbackdev.chiaro.domain.model.HourlyForecast
import com.callbackdev.chiaro.domain.model.WeatherCondition
import com.callbackdev.chiaro.ui.today.OpenDaySentence.Fall
import com.callbackdev.chiaro.ui.today.OpenDaySentence.Register
import com.callbackdev.chiaro.ui.today.OpenDaySentence.Sentence
import com.callbackdev.chiaro.ui.today.OpenDaySentence.Sky
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The open day's sentence, language-free (PLANNING, «La frase del giorno aperto», 31 ott
 * 2026): the sky and what falls by the part of the day, and never a word the row's icon would
 * contradict.
 */
class OpenDaySentenceTest {

    private val zone = ZoneId.of("Europe/Rome")
    private val date = LocalDate.of(2026, 11, 3)

    private val clear = WmoCode.CLEAR.code
    private val mostlyClear = WmoCode.MAINLY_CLEAR.code
    private val cloudy = WmoCode.PARTLY_CLOUDY.code
    private val overcast = WmoCode.OVERCAST.code
    private val veiled = WmoCode.VEILED.code
    private val rain = WmoCode.RAIN_MODERATE.code
    private val drizzle = WmoCode.DRIZZLE_LIGHT.code

    private fun at(h: Int): LocalDateTime = date.atTime(h, 0)

    /** A sky code's own cloud, so a wet hour votes with the sky around it. */
    private fun cloudOf(code: Int) = when (code) {
        clear -> 10
        mostlyClear -> 30
        cloudy -> 65
        else -> 95
    }

    private fun hour(h: Int, code: Int, cloud: Int = cloudOf(code)) = HourlyForecast(
        time = at(h),
        at = at(h).atZone(zone).toInstant(),
        tempC = 12.0,
        condition = WeatherCondition(code),
        precipChancePct = 50,
        cloudCoverPct = cloud
    )

    /** A whole day: [sky] for every hour, [codes] where something else is the state. */
    private fun day(sky: (Int) -> Int = { overcast }, codes: Map<Int, Int> = emptyMap()) =
        (0..23).map { h -> codes[h]?.let { hour(h, it, cloudOf(sky(h))) } ?: hour(h, sky(h)) }

    /** The sun is down before 7 and from 19, as on an autumn day in Rome. */
    private fun of(label: Int, hours: List<HourlyForecast>) =
        OpenDaySentence.of(label, hours.map { StripHour(it, night = it.time.hour !in 7..18) })

    @Test
    fun `a steady sky is one stretch over the whole day`() {
        val s = of(clear, day({ clear }))!!
        assertEquals(listOf(Sky(clear, listOf(DayPart.MORNING, DayPart.AFTERNOON, DayPart.EVENING))), s.sky)
        assertTrue(s.falls.isEmpty())
    }

    @Test
    fun `the sky changes by the part of the day`() {
        val s = of(clear, day({ h -> if (h < 12) clear else overcast }))!!
        assertEquals(
            listOf(Sky(clear, listOf(DayPart.MORNING)), Sky(overcast, listOf(DayPart.AFTERNOON, DayPart.EVENING))),
            s.sky
        )
    }

    /**
     * Today's row (7 dic 2026) passes the hours still ahead: the parts gone by are not said, a
     * part begun is read on what is left of it, and the morning's rain that is over is not in
     * the sentence any more than it is on the row.
     */
    @Test
    fun `today's row says only the parts still ahead`() {
        val whole = day({ h -> if (h < 12) overcast else if (h < 18) clear else cloudy }, codes = (8..10).associateWith { rain })
        val s = of(clear, whole.filter { it.time.hour >= 14 })!!
        assertEquals(listOf(Sky(clear, listOf(DayPart.AFTERNOON)), Sky(cloudy, listOf(DayPart.EVENING))), s.sky)
        assertTrue(s.falls.isEmpty())
        val evening = of(cloudy, whole.filter { it.time.hour >= 21 })!!
        assertEquals(listOf(Sky(cloudy, listOf(DayPart.EVENING))), evening.sky)
    }

    /** 26 dic 2026: a night that earned the label does not lend its word to the day's drops. */
    @Test
    fun `under an icon that is a sky the day's rain is light, whatever the night's was`() {
        val hours = day({ overcast }, codes = (0..3).associateWith { rain } + mapOf(15 to drizzle))
            .map { StripHour(it, night = it.hour() !in 7..18) }
        val s = OpenDaySentence.of(rain, hours, icon = overcast)!!
        assertEquals(listOf(Register.FULL, Register.LIGHT), s.falls.map { it.register })
        assertEquals(listOf(listOf(DayPart.NIGHT), listOf(DayPart.AFTERNOON)), s.falls.map { it.parts })
        assertFalse(s.lead)
        // Under an icon that falls the day's rain keeps its word, and leads.
        val wet = OpenDaySentence.of(rain, hours, icon = drizzle)!!
        assertTrue(wet.falls.all { it.register == Register.FULL } && wet.lead)
    }

    private fun HourlyForecast.hour() = time.hour

    @Test
    fun `clear to mostly clear is not a change, and a steady sky says the label's word`() {
        val s = of(mostlyClear, day({ h -> if (h < 12) clear else mostlyClear }))!!
        assertEquals(listOf(Sky(mostlyClear, listOf(DayPart.MORNING, DayPart.AFTERNOON, DayPart.EVENING))), s.sky)
    }

    @Test
    fun `the night does not vote for the day's sky`() {
        val s = of(clear, day({ h -> if (h < 6) overcast else clear }))!!
        assertEquals(listOf(Sky(clear, listOf(DayPart.MORNING, DayPart.AFTERNOON, DayPart.EVENING))), s.sky)
    }

    @Test
    fun `the hours before sunrise do not vote for the morning`() {
        // A winter morning: the sun up at 9, overcast until then and clear after. Counted
        // whole, three grey hours against three clear ones tied to the heavier, «Coperto al
        // mattino», the night's word over a morning of sun (the README's Milan, 26 Sep 2026).
        val hours = day({ h -> if (h < 9) overcast else clear })
            .map { StripHour(it, night = it.time.hour !in 9..16) }
        val s = OpenDaySentence.of(clear, hours)!!
        assertEquals(listOf(Sky(clear, listOf(DayPart.MORNING, DayPart.AFTERNOON, DayPart.EVENING))), s.sky)
    }

    @Test
    fun `the evening votes with all its hours, dark or light`() {
        val s = of(clear, day({ h -> if (h >= 19) overcast else clear }))!!
        assertEquals(
            listOf(Sky(clear, listOf(DayPart.MORNING, DayPart.AFTERNOON)), Sky(overcast, listOf(DayPart.EVENING))),
            s.sky
        )
    }

    /** 27 dic 2026 (STATES §7, «A fact or a possibility»). */
    @Test
    fun `a fog that has not begun is a possibility`() {
        val fog = WmoCode.FOG.code
        // Tomorrow's morning, and an evening: both ahead.
        assertEquals(
            listOf(Sky(fog, listOf(DayPart.MORNING), possible = true), Sky(clear, listOf(DayPart.AFTERNOON)), Sky(fog, listOf(DayPart.EVENING), possible = true)),
            of(clear, day({ h -> if (h in 13..17) clear else fog }))!!.sky
        )
        // Today's row starts at the hour under way: in it the morning's fog is a fact, the evening's not.
        assertEquals(
            listOf(false, false, true),
            of(clear, day({ h -> if (h in 12..17) clear else fog }).drop(9))!!.sky.map { it.possible }
        )
        // Today at nine with the sun still out, and the fog of the evening ahead.
        assertEquals(listOf(false, true), of(clear, day({ h -> if (h < 18) clear else fog }).drop(9))!!.sky.map { it.possible })
        // A day of fog from end to end has the icon's word.
        assertEquals(listOf(false), of(fog, day({ fog }))!!.sky.map { it.possible })
    }

    @Test
    fun `a tie goes to the lighter look, then the heavier word`() {
        // 23 nov 2026, the README's Tuesday: the morning's daylight, 7 to 11, has two hours of sun
        // and cloud, two grey ones and one of sun, then a grey afternoon. The tie between the
        // first two went to the grey, and «Overcast» stood over a morning whose strip showed the
        // sun; it goes to the lighter look now (measured: PLANNING, «Le tre cose del 23 nov 2026»).
        val codes = mapOf(7 to cloudy, 8 to cloudy, 9 to overcast, 10 to overcast, 11 to clear)
        val s = of(overcast, day({ h -> codes[h] ?: overcast }))!!
        assertEquals(
            listOf(Sky(cloudy, listOf(DayPart.MORNING)), Sky(overcast, listOf(DayPart.AFTERNOON, DayPart.EVENING))),
            s.sky
        )
        // Fog still wins its tie: a warning before it is a sky.
        val fog = mapOf(7 to WmoCode.FOG.code, 8 to WmoCode.FOG.code, 9 to clear, 10 to clear, 11 to cloudy)
        val foggy = of(clear, day({ h -> fog[h] ?: clear }))!!
        assertEquals(Sky(WmoCode.FOG.code, listOf(DayPart.MORNING), possible = true), foggy.sky.first())
    }

    /**
     * The veil is a look of the sun (committente, 17 nov 2026): the sun is there under it,
     * so clear to veiled is not a change a reader looks up for, as clear to mostly clear is
     * not. Within the stretch the word is the most frequent, and the heavier in a tie.
     */
    @Test
    fun `a veil stays with the sun, and names the stretch when it holds it`() {
        val s = of(veiled, day({ h -> if (h < 12) clear else veiled }))!!
        assertEquals(listOf(Sky(veiled, listOf(DayPart.MORNING, DayPart.AFTERNOON, DayPart.EVENING))), s.sky)
        // A veil that gives way to a grey afternoon is two stretches.
        val grey = of(overcast, day({ h -> if (h < 12) veiled else overcast }))!!
        assertEquals(
            listOf(Sky(veiled, listOf(DayPart.MORNING)), Sky(overcast, listOf(DayPart.AFTERNOON, DayPart.EVENING))),
            grey.sky
        )
        // A morning of two clear hours and two veiled ones, then sun: the tie is the veil's.
        val codes = mapOf(7 to clear, 8 to clear, 9 to veiled, 10 to veiled, 11 to mostlyClear)
        val tie = of(cloudy, day({ h -> codes[h] ?: if (h < 12) clear else cloudy }))!!
        assertEquals(Sky(veiled, listOf(DayPart.MORNING)), tie.sky.first())
    }

    @Test
    fun `fog in the morning is a sky of its own`() {
        val s = of(clear, day({ h -> if (h < 12) WmoCode.FOG.code else clear }))!!
        assertEquals(
            listOf(Sky(WmoCode.FOG.code, listOf(DayPart.MORNING), possible = true), Sky(clear, listOf(DayPart.AFTERNOON, DayPart.EVENING))),
            s.sky
        )
    }

    @Test
    fun `what falls is said by the part of the day`() {
        val s = of(rain, day(codes = mapOf(17 to rain, 18 to rain, 19 to rain)))!!
        assertEquals(
            listOf(Fall(ConditionWord.RAIN, WmoCode.Phase.LIQUID, Register.FULL, listOf(DayPart.AFTERNOON, DayPart.EVENING))),
            s.falls
        )
        assertEquals(listOf(Sky(overcast, listOf(DayPart.MORNING, DayPart.AFTERNOON, DayPart.EVENING))), s.sky)
    }

    @Test
    fun `two runs of one word are one clause, their parts apart`() {
        val s = of(rain, day(codes = mapOf(9 to rain, 10 to rain, 20 to rain, 21 to rain)))!!
        assertEquals(listOf(DayPart.MORNING, DayPart.EVENING), s.falls.single().parts)
        assertTrue(!s.falls.single().scattered)
    }

    @Test
    fun `a wet hour that did not earn the day is light`() {
        val s = of(cloudy, day({ cloudy }, mapOf(15 to drizzle)))!!
        val fall = s.falls.single()
        assertEquals(Register.LIGHT, fall.register)
        assertEquals(listOf(DayPart.AFTERNOON), fall.parts)
        assertEquals(listOf(Sky(cloudy, listOf(DayPart.MORNING, DayPart.AFTERNOON, DayPart.EVENING))), s.sky)
    }

    @Test
    fun `light snow keeps its flake`() {
        val s = of(overcast, day(codes = mapOf(8 to WmoCode.SNOW_SLIGHT.code)))!!
        assertEquals(WmoCode.Phase.FROZEN, s.falls.single().phase)
        assertEquals(Register.LIGHT, s.falls.single().register)
    }

    @Test
    fun `a hazard is never light`() {
        val s = of(overcast, day(codes = mapOf(7 to WmoCode.FREEZING_DRIZZLE_LIGHT.code)))!!
        assertEquals(Register.FULL, s.falls.single().register)
        assertEquals(ConditionWord.FREEZING_DRIZZLE, s.falls.single().word)
    }

    private val storm = WmoCode.THUNDERSTORM.code
    private val heavySnow = WmoCode.SNOW_HEAVY.code
    private val snow = WmoCode.SNOW_MODERATE.code

    private fun said(s: Sentence) = s.falls.map { it.word to it.parts }

    /** 26 dic 2026, Munich's 29 January: one hour of heavy snow and one of freezing drizzle in a
     * day of snow and drizzle were «pioviggine gelata tutto il giorno». */
    @Test
    fun `a danger is said of its own parts, and what falls beside it is one clause`() {
        val codes = (0..5).associateWith { snow } + (4 to heavySnow) + (6..11).associateWith { snow } +
            (12..19).associateWith { drizzle } + (20 to WmoCode.FREEZING_DRIZZLE_LIGHT.code)
        val s = of(heavySnow, day(codes = codes))!!
        assertEquals(
            listOf(
                ConditionWord.SNOW_HEAVY to listOf(DayPart.NIGHT),
                ConditionWord.RAIN_AND_SNOW to listOf(DayPart.MORNING, DayPart.AFTERNOON),
                ConditionWord.FREEZING_DRIZZLE to listOf(DayPart.EVENING)
            ),
            said(s)
        )
        // Something falls in every part, steadily: the sky goes without saying, as it did in one clause.
        assertTrue(s.sky.isEmpty())
    }

    @Test
    fun `dangers too many for a clause each are said by kind, in the name true of all`() {
        val strong = WmoCode.THUNDERSTORM_STRONG.code
        val s = of(strong, day(codes = mapOf(8 to strong, 9 to strong, 14 to storm, 20 to strong)))!!
        assertEquals(listOf(ConditionWord.THUNDERSTORM to listOf(DayPart.MORNING, DayPart.AFTERNOON, DayPart.EVENING)), said(s))
        val two = of(strong, day(codes = mapOf(8 to strong, 14 to storm)))!!
        assertEquals(listOf(ConditionWord.THUNDERSTORM_STRONG to listOf(DayPart.MORNING), ConditionWord.THUNDERSTORM to listOf(DayPart.AFTERNOON)), said(two))
    }

    @Test
    fun `a possible storm is not said in a part that has a storm`() {
        val possible = WmoCode.THUNDERSTORM_POSSIBLE.code
        assertEquals(listOf(ConditionWord.THUNDERSTORM), of(storm, day(codes = mapOf(19 to storm, 21 to possible)))!!.falls.map { it.word })
        assertEquals(
            listOf(ConditionWord.THUNDERSTORM, ConditionWord.THUNDERSTORM_POSSIBLE),
            of(storm, day(codes = mapOf(15 to storm, 21 to possible)))!!.falls.map { it.word }
        )
    }

    @Test
    fun `on a broken day a clause of one run is not on and off`() {
        val s = of(rain, day(codes = mapOf(2 to rain, 4 to rain, 15 to drizzle)))!!
        assertEquals(listOf(true, false), s.falls.map { it.scattered })
    }

    /** 26 dic 2026: the icon is the day from six on, the falls the whole day's. */
    @Test
    fun `a night's rain is said under an icon that is a sky`() {
        val s = OpenDaySentence.of(rain, day({ cloudy }, (1..4).associateWith { rain }).map { StripHour(it, night = it.time.hour !in 7..18) }, icon = cloudy)!!
        assertEquals(cloudy, s.sky.single().code)
        // Really there, so by its name and not «qualche goccia».
        assertEquals(Register.FULL, s.falls.single().register)
        assertEquals(listOf(DayPart.NIGHT), s.falls.single().parts)
        // And never «qualche goccia» under an icon of rain, whatever the day's state.
        val drawn = OpenDaySentence.of(cloudy, day({ cloudy }, (21..23).associateWith { drizzle }).map { StripHour(it, night = it.time.hour !in 7..18) }, icon = drizzle)!!
        assertEquals(Register.FULL, drawn.falls.single().register)
    }

    @Test
    fun `three runs are a broken day`() {
        val s = of(rain, day(codes = mapOf(8 to rain, 13 to rain, 19 to rain)))!!
        val fall = s.falls.single()
        assertTrue(fall.scattered)
        assertEquals(listOf(DayPart.MORNING, DayPart.AFTERNOON, DayPart.EVENING), fall.parts)
    }

    @Test
    fun `parts of different words are separate clauses`() {
        val s = of(
            WmoCode.SNOW_MODERATE.code,
            day(codes = mapOf(7 to WmoCode.SNOW_MODERATE.code, 8 to WmoCode.SNOW_MODERATE.code, 15 to rain))
        )!!
        assertEquals(listOf(ConditionWord.SNOW, ConditionWord.RAIN), s.falls.map { it.word })
        assertEquals(listOf(DayPart.MORNING), s.falls[0].parts)
        assertEquals(listOf(DayPart.AFTERNOON), s.falls[1].parts)
    }

    @Test
    fun `more than two clauses are one, in the day's heaviest word`() {
        val codes = mapOf(3 to WmoCode.SNOW_SLIGHT.code, 9 to rain, 15 to WmoCode.SNOW_SLIGHT.code)
        val s = of(rain, day(codes = codes))!!
        val fall = s.falls.single()
        assertEquals(ConditionWord.RAIN_AND_SNOW, fall.word)
        assertEquals(listOf(DayPart.NIGHT, DayPart.MORNING, DayPart.AFTERNOON), fall.parts)
    }

    @Test
    fun `rain and snow in one part is rain and snow`() {
        val s = of(rain, day(codes = mapOf(10 to WmoCode.SNOW_SLIGHT.code, 11 to rain)))!!
        assertEquals(ConditionWord.RAIN_AND_SNOW, s.falls.single().word)
    }

    @Test
    fun `rain all day leaves the sky unsaid`() {
        val s = of(rain, day(codes = (0..23).associateWith { rain }))!!
        assertTrue(s.sky.isEmpty())
        assertEquals(DayPart.entries.toList(), s.falls.single().parts)
        assertTrue(s.falls.single().allDay)
    }

    @Test
    fun `a label that says rain with no wet hour on the row draws nothing`() {
        assertNull(of(rain, day()))
    }

    @Test
    fun `a possibility is said by the part of the day`() {
        val s = of(overcast, day(codes = mapOf(14 to WmoCode.RAIN_LIKELY.code, 15 to WmoCode.RAIN_LIKELY.code)))!!
        val fall = s.falls.single()
        assertEquals(Register.POSSIBLE, fall.register)
        assertEquals(ConditionWord.RAIN_LIKELY, fall.word)
        assertEquals(listOf(DayPart.AFTERNOON), fall.parts)
    }

    @Test
    fun `a possibility beside rain that falls is not said, a possible storm is`() {
        val codes = mapOf(9 to rain, 10 to rain, 15 to WmoCode.RAIN_LIKELY.code, 18 to WmoCode.THUNDERSTORM_POSSIBLE.code)
        val s = of(WmoCode.THUNDERSTORM_POSSIBLE.code, day(codes = codes))!!
        assertEquals(listOf(ConditionWord.RAIN, ConditionWord.THUNDERSTORM_POSSIBLE), s.falls.map { it.word })
        assertEquals(Register.FULL, s.falls[0].register)
        assertEquals(Register.POSSIBLE, s.falls[1].register)
        assertEquals(listOf(DayPart.EVENING), s.falls[1].parts)
    }

    @Test
    fun `a wet hour votes with its own cloud`() {
        val hours = day({ clear }, mapOf(13 to drizzle, 14 to drizzle)).map {
            if (it.time.hour in 13..14) it.copy(cloudCoverPct = 95) else it
        }
        // Two overcast hours out of six do not make the afternoon grey.
        assertEquals(1, of(clear, hours)!!.sky.size)
    }

    @Test
    fun `past the third day what falls is one clause with no part of the day`() {
        val codes = mapOf(7 to WmoCode.SNOW_MODERATE.code, 8 to WmoCode.SNOW_MODERATE.code, 15 to rain)
        val s = OpenDaySentence.of(WmoCode.SNOW_MODERATE.code, day(codes = codes).map { StripHour(it, night = it.time.hour !in 7..18) }, timed = false)!!
        val fall = s.falls.single()
        assertEquals(ConditionWord.RAIN_AND_SNOW, fall.word)
        assertTrue(!fall.timed)
    }

    @Test
    fun `untimed rain all day keeps the sky in front of it`() {
        val hours = day(codes = (0..23).associateWith { rain }).map { StripHour(it, night = it.time.hour !in 7..18) }
        val s = OpenDaySentence.of(rain, hours, timed = false)!!
        assertEquals(listOf(Sky(overcast, listOf(DayPart.MORNING, DayPart.AFTERNOON, DayPart.EVENING))), s.sky)
        assertTrue(!s.falls.single().allDay)
    }

    @Test
    fun `untimed, a broken day is still scattered and a light one still light`() {
        val strip = { codes: Map<Int, Int>, sky: (Int) -> Int -> day(sky, codes).map { StripHour(it, night = it.time.hour !in 7..18) } }
        assertTrue(OpenDaySentence.of(rain, strip(mapOf(8 to rain, 13 to rain, 19 to rain)) { overcast }, timed = false)!!.falls.single().scattered)
        val light = OpenDaySentence.of(cloudy, strip(mapOf(15 to drizzle)) { cloudy }, timed = false)!!.falls.single()
        assertEquals(Register.LIGHT, light.register)
        assertTrue(!light.timed)
    }

    @Test
    fun `no hours, no sentence`() {
        assertNull(of(clear, emptyList()))
    }

    // ------------------------------------------------ the day's possible storm (17.5)

    private fun withStorm(label: Int, hours: List<HourlyForecast>, storm: List<DayPart>, timed: Boolean = true) =
        OpenDaySentence.of(label, hours.map { StripHour(it, night = it.time.hour !in 7..18) }, timed, storm)

    @Test
    fun `the day's possible storm rides on the sentence, timed as its falls`() {
        val wet = day(codes = mapOf(15 to rain, 16 to rain))
        val s = withStorm(rain, wet, listOf(DayPart.AFTERNOON))!!
        assertEquals(OpenDaySentence.Storm(listOf(DayPart.AFTERNOON), timed = true), s.storm)
        assertEquals(listOf(DayPart.AFTERNOON), s.falls.single().parts)
        // Past the third day the storm has no when, as the fall beside it.
        val far = withStorm(rain, wet, listOf(DayPart.AFTERNOON), timed = false)!!
        assertEquals(OpenDaySentence.Storm(listOf(DayPart.AFTERNOON), timed = false), far.storm)
    }

    @Test
    fun `no possible storm, no clause`() {
        assertNull(withStorm(rain, day(codes = mapOf(15 to rain)), emptyList())!!.storm)
        assertNull(of(rain, day(codes = mapOf(15 to rain)))!!.storm)
    }

    // ------------------------------------------- the quiet morning's turn (9 dic 2026)

    private val morningTurn = Sentence(
        sky = listOf(Sky(overcast, listOf(DayPart.MORNING)), Sky(mostlyClear, listOf(DayPart.AFTERNOON, DayPart.EVENING))),
        falls = emptyList()
    )

    private val wetEvening = Fall(ConditionWord.RAIN, WmoCode.Phase.LIQUID, Register.FULL, listOf(DayPart.EVENING), false)

    @Test
    fun `a day in two skies is a turn, without the stretch the reader is in`() {
        val turn = OpenDaySentence.turn(morningTurn, at(8), veiled)!!
        assertEquals(1, turn.skip)
        assertEquals(veiled, turn.nowCode)
        assertFalse(turn.sayNow)
        assertEquals(morningTurn.sky, turn.sky)
        // Before dawn the morning is still to come: the whole sentence.
        assertEquals(0, OpenDaySentence.turn(morningTurn, at(3), clear)!!.skip)
        // Unless the night's sky is the morning's: then it goes without saying, as the stretch now does.
        assertEquals(1, OpenDaySentence.turn(morningTurn, at(3), overcast)!!.skip)
    }

    /** Under «Quasi sereno», a morning overcast as a whole and an afternoon «quasi sereno» are no
     * change from now: «Quasi sereno dal pomeriggio» would say one that is none (9 dic 2026). */
    @Test
    fun `a stretch the sky of now names is no turn`() {
        assertNull(OpenDaySentence.turn(morningTurn, at(8), mostlyClear))
        // What falls later still is.
        val wet = OpenDaySentence.turn(morningTurn.copy(falls = listOf(wetEvening)), at(8), mostlyClear)!!
        assertEquals(2, wet.skip)
        // A third stretch, another sky: what is said starts there.
        val three = morningTurn.copy(sky = morningTurn.sky.take(1) + Sky(mostlyClear, listOf(DayPart.AFTERNOON)) + Sky(clear, listOf(DayPart.EVENING)))
        assertEquals(2, OpenDaySentence.turn(three, at(8), mostlyClear)!!.skip)
    }

    @Test
    fun `one sky is no turn, one sky with something falling is`() {
        val holds = Sentence(listOf(Sky(overcast, listOf(DayPart.MORNING, DayPart.AFTERNOON, DayPart.EVENING))), emptyList())
        assertNull(OpenDaySentence.turn(holds, at(8), overcast))
        assertEquals(1, OpenDaySentence.turn(holds.copy(falls = listOf(wetEvening)), at(8), overcast)!!.skip)
        assertNull(OpenDaySentence.turn(null, at(8), overcast))
    }
}
