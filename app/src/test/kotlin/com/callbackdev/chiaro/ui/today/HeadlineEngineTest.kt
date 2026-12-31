package com.callbackdev.chiaro.ui.today

import com.callbackdev.chiaro.domain.AlertEngine
import com.callbackdev.chiaro.domain.ConditionWord
import com.callbackdev.chiaro.domain.DayPart
import com.callbackdev.chiaro.domain.WmoCode
import com.callbackdev.chiaro.domain.model.HourlyForecast
import com.callbackdev.chiaro.domain.model.WeatherCondition
import com.callbackdev.chiaro.domain.model.WeatherReport
import com.callbackdev.chiaro.domain.model.Wind
import com.callbackdev.chiaro.domain.sample.sampleWeatherReport
import com.callbackdev.chiaro.domain.warnings.AwarenessHazard
import com.callbackdev.chiaro.domain.warnings.AwarenessWindow
import com.callbackdev.chiaro.domain.warnings.HazardAwareness
import com.callbackdev.chiaro.domain.warnings.PlaceAwareness
import com.callbackdev.chiaro.domain.warnings.PlaceWarnings
import com.callbackdev.chiaro.domain.zone
import com.callbackdev.chiaro.domain.warnings.WarningHazard
import com.callbackdev.chiaro.domain.RadarReading
import com.callbackdev.chiaro.domain.warnings.UsAlert
import com.callbackdev.chiaro.domain.warnings.UsAlertEngine
import com.callbackdev.chiaro.domain.warnings.UsHazard
import com.callbackdev.chiaro.domain.warnings.WarningLevel
import com.callbackdev.chiaro.domain.warnings.WarningZone
import java.time.LocalDateTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The sentence is the most product-shaped logic in Fase 2, so it is tested the way the
 * engines are: a table of skies in, a claim out — including the claim of silence.
 *
 * Since 9 set 2026 the table is a ladder: the sentence anticipates, and the tests below
 * hold both what each rung says and which rung wins.
 */
class HeadlineEngineTest {

    private val now: LocalDateTime = LocalDateTime.of(2026, 9, 2, 14, 0)

    private val clear = WeatherCondition(0)
    private val fog = WeatherCondition(45)
    private val rain = WeatherCondition(63)
    private val snow = WeatherCondition(73)
    private val storm = WeatherCondition(95)

    /** One forecast hour: what the sky does, the chance of rain, the temperature. */
    private data class Hour(val condition: WeatherCondition, val pct: Int, val tempC: Double = 20.0)

    private infix fun WeatherCondition.at(pct: Int) = Hour(this, pct)

    /** Hours from `now`, one per entry. The sample report's own wind is a 12 km/h breeze. */
    private fun report(vararg hours: Hour) = report(hours.toList())

    private fun report(
        hours: List<Hour>,
        windKph: Double = 12.5,
        gustKph: Double = 18.0,
        start: LocalDateTime = now,
        /** What is falling now, as the hero shows it; by default the first hour's sky. */
        currentCondition: WeatherCondition? = null
    ) =
        sampleWeatherReport().let { sample ->
            sample.copy(
                // Fetched in the hour the rows start with, a minute in: the hero's block is that
                // hour's (13 dic 2026, the block read in an earlier hour has its own test).
                systemInfo = sample.systemInfo.copy(lastSync = start.atZone(rome).toInstant().plusSeconds(60)),
                current = sample.current.copy(
                    condition = currentCondition ?: hours.firstOrNull()?.condition ?: sample.current.condition,
                    wind = Wind(speedKph = windKph, degree = 310, gustKph = gustKph),
                    // The hero's number is the first hour's, as the block is at the hour's start:
                    // whether it freezes now is read on it (12 dic 2026).
                    tempC = hours.firstOrNull()?.tempC ?: sample.current.tempC
                ),
                hourly = hours.mapIndexed { i, hour ->
                    HourlyForecast(
                        time = start.plusHours(i.toLong()),
                        at = start.plusHours(i.toLong()).atZone(rome).toInstant(),
                        tempC = hour.tempC,
                        condition = hour.condition,
                        precipChancePct = hour.pct,
                        cloudCoverPct = 50,
                        // An amount where something falls, none under a sky (13 dic 2026: the dry
                        // spell reads the amounts).
                        precipMm = if (WmoCode.isPrecipitation(hour.condition.wmoCode)) 1.0 else 0.0
                    )
                }
            )
        }

    private fun quiet(hours: Int = 36) = List(hours) { clear at 10 }

    // ------------------------------------------------------------ step zero

    /** The fixture city's zone: the hours carry their own instant now. */
    private val rome: ZoneId = ZoneId.of("Europe/Rome")

    private val zone = WarningZone("Lomb-09", "Nodo Idraulico di Milano", "Lombardia")

    private fun levels(
        hydraulic: WarningLevel = WarningLevel.NONE,
        hydrogeological: WarningLevel = WarningLevel.NONE,
        thunderstorm: WarningLevel = WarningLevel.NONE
    ) = mapOf(
        WarningHazard.HYDRAULIC to hydraulic,
        WarningHazard.HYDROGEOLOGICAL to hydrogeological,
        WarningHazard.THUNDERSTORM to thunderstorm
    )

    private fun warnings(
        today: Map<WarningHazard, WarningLevel> = levels(),
        tomorrow: Map<WarningHazard, WarningLevel> = levels()
    ) = PlaceWarnings(
        zone = zone,
        bulletinId = "DPC_BULLETIN_2026_09_02_1",
        issuedAt = now.toLocalDate().atTime(15, 46),
        days = listOf(
            PlaceWarnings.DayWarnings(now.toLocalDate(), today),
            PlaceWarnings.DayWarnings(now.toLocalDate().plusDays(1), tomorrow)
        ),
        note = null
    )

    @Test
    fun `an orange warning outranks everything the model has to say`() {
        // A thunderstorm inside the severe window would otherwise be rung one.
        val severe = report(List(6) { storm at 90 })
        val headline = HeadlineEngine.headline(
            severe, now, warnings(today = levels(thunderstorm = WarningLevel.ORANGE))
        )
        val official = headline as Headline.Official
        assertEquals(WarningLevel.ORANGE, official.level)
        assertEquals(listOf(WarningHazard.THUNDERSTORM), official.hazards)
        assertTrue(official.today)
    }

    @Test
    fun `yellow never takes the sentence, however the day looks`() {
        val yellow = warnings(today = levels(hydraulic = WarningLevel.YELLOW))
        assertNull(HeadlineEngine.headline(report(quiet()), now, yellow))
    }

    @Test
    fun `a green bulletin leaves the ladder exactly as it was`() {
        assertNull(HeadlineEngine.headline(report(quiet()), now, warnings()))
    }

    /** Today before tomorrow when both carry the peak: a sentence about now beats one
     * about later, and only the day named decides which hazards are printed. */
    @Test
    fun `today wins the day and only the peak hazards are named`() {
        val both = warnings(
            today = levels(thunderstorm = WarningLevel.RED, hydrogeological = WarningLevel.YELLOW),
            tomorrow = levels(hydraulic = WarningLevel.RED)
        )
        val official = HeadlineEngine.headline(report(quiet()), now, both) as Headline.Official
        assertTrue(official.today)
        assertEquals(listOf(WarningHazard.THUNDERSTORM), official.hazards)
    }

    @Test
    fun `a peak that falls only tomorrow says so`() {
        val tomorrow = warnings(tomorrow = levels(hydraulic = WarningLevel.ORANGE))
        val official = HeadlineEngine.headline(report(quiet()), now, tomorrow) as Headline.Official
        assertEquals(false, official.today)
        assertEquals(listOf(WarningHazard.HYDRAULIC), official.hazards)
    }

    /** Two hazards at the same level print in the issuer's own tie-break, not in
     * declaration order: hydraulic, thunderstorms, hydrogeological. */
    @Test
    fun `hazards sharing the peak keep the issuer's order`() {
        val two = warnings(
            today = levels(hydrogeological = WarningLevel.ORANGE, hydraulic = WarningLevel.ORANGE)
        )
        val official = HeadlineEngine.headline(report(quiet()), now, two) as Headline.Official
        assertEquals(
            listOf(WarningHazard.HYDRAULIC, WarningHazard.HYDROGEOLOGICAL), official.hazards
        )
    }

    @Test
    fun `a quiet day says nothing`() {
        assertNull(HeadlineEngine.headline(report(quiet()), now))
    }

    @Test
    fun `rain within six hours is the umbrella sentence with its clearing`() {
        val report = report(
            clear at 5, clear at 10, rain at 75, rain at 80, clear at 40, clear at 10
        )
        val headline = HeadlineEngine.headline(report, now) as Headline.WetSoon
        assertEquals(now.plusHours(2), headline.at)
        assertEquals(75, headline.pct)
        assertEquals(now.plusHours(4), headline.clearsAt)
        assertEquals(Headline.Falling.RAIN, headline.falling)
    }

    @Test
    fun `the umbrella is an hour the engine calls wet, not a chance alone`() {
        // 75% over a sky, then rain at 80%: the sentence names the hour that is drawn wet.
        val later = report(clear at 5, clear at 75, rain at 80, clear at 10)
        assertEquals(now.plusHours(2), (HeadlineEngine.headline(later, now) as Headline.WetSoon).at)
        // «Rain possible» at 90% and nothing wet behind it is a possibility, said as one:
        // the strip draws it so, and «Umbrella around 3» over it was the page disagreeing.
        val possible = WeatherCondition(1061)
        val maybe = report(clear at 5, possible at 90, possible at 90, clear at 10)
        assertEquals(now.plusHours(1), (HeadlineEngine.headline(maybe, now) as Headline.WetMaybe).at)
    }

    @Test
    fun `no clearing in sight means no clearing promised`() {
        val report = report(List(24) { if (it < 2) clear at 5 else rain at 90 })
        val headline = HeadlineEngine.headline(report, now) as Headline.WetSoon
        assertNull(headline.clearsAt)
    }

    /**
     * Until 9 set 2026 the umbrella looked six hours out and this was a test of
     * silence. A dry afternoon before a wet evening is exactly the day a reader wants
     * told about at two o'clock, so the horizon is the rest of the local day.
     */
    @Test
    fun `rain later today is the umbrella sentence too`() {
        val hours = List(24) { i -> if (i >= 8) rain at 90 else clear at 10 } // 22:00 tonight
        val headline = HeadlineEngine.headline(report(hours), now) as Headline.WetSoon
        assertEquals(now.plusHours(8), headline.at)
    }

    @Test
    fun `rain after midnight is tomorrow's sentence, unless it is within six hours`() {
        // Seen at 14:00, rain from 03:00: tomorrow's business, said as tomorrow.
        val late = List(30) { i -> if (i >= 13) rain at 90 else clear at 10 }
        val tomorrow = HeadlineEngine.headline(report(late), now) as Headline.WetTomorrow
        assertEquals(now.plusHours(13), tomorrow.at)
        // 03:00 is the night ahead's: «Stanotte ombrello dalle 03:00» (13 dic 2026).
        assertTrue(tomorrow.tonight)
        // Tomorrow afternoon's is said by its part of the day.
        val afternoon = List(30) { i -> if (i >= 25) rain at 90 else clear at 10 }
        assertFalse((HeadlineEngine.headline(report(afternoon), now) as Headline.WetTomorrow).tonight)

        // Seen at 22:00, rain from 03:00: still tonight, the notifier's six hours.
        val evening = LocalDateTime.of(2026, 9, 2, 22, 0)
        val eveningReport = report(
            List(12) { i -> if (i >= 5) rain at 90 else clear at 10 },
            start = evening
        )
        val soon = HeadlineEngine.headline(eveningReport, evening) as Headline.WetSoon
        assertEquals(evening.plusHours(5), soon.at)
    }

    @Test
    fun `a chance of at least half is rain possible, not an umbrella`() {
        val report = report(clear at 10, clear at 30, clear at 55, clear at 60, clear at 20)
        val headline = HeadlineEngine.headline(report, now) as Headline.WetMaybe
        assertEquals(now.plusHours(2), headline.at)
        assertEquals(55, headline.pct)
    }

    @Test
    fun `under half is nothing to say`() {
        assertNull(HeadlineEngine.headline(report(clear at 10, clear at 45, clear at 49), now))
    }

    @Test
    fun `frost by morning is said while it is not freezing yet`() {
        val hours = List(20) { i ->
            Hour(clear, 5, tempC = when {
                i == 0 -> 6.0
                i == 15 -> -1.5 // 05:00
                else -> 3.0
            })
        }
        val headline = HeadlineEngine.headline(report(hours), now) as Headline.Frost
        assertEquals(now.plusHours(15), headline.at)
        assertEquals(-1.5, headline.minC, 0.001)
    }

    @Test
    fun `freezing now is the hero's number, not the sentence's`() {
        val hours = List(20) { Hour(clear, 5, tempC = -2.0) }
        assertNull(HeadlineEngine.headline(report(hours), now))
    }

    @Test
    fun `a frost past mid-morning tomorrow is not by morning`() {
        // The only sub-zero hour is at 11:00 tomorrow: outside the night's window.
        val hours = List(24) { i -> Hour(clear, 5, tempC = if (i == 21) -1.0 else 4.0) }
        assertNull(HeadlineEngine.headline(report(hours), now))
    }

    /** The rows of [report] under a clear sky in a calm (19.3): the night as the glass sees it. */
    private fun clearAndCalm(report: WeatherReport, cloud: Int = 0) =
        report.copy(hourly = report.hourly.map { it.copy(cloudCoverPct = cloud, windKph = 4.0) })

    /** The ground frost (19.3, committente, 2 dic 2026) is the quiet sentence's second half in
     * the evening, in tomorrow's range's place: no rung of its own, no hour. */
    @Test
    fun `past the peak, a clear calm night over zero is the quiet sentence's frost`() {
        // 14:00 to 09:00: 7° and flat, so the day's peak is behind; 1° at 05:00.
        val hours = List(20) { i -> Hour(clear, 5, tempC = if (i == 15) 1.0 else 7.0) }
        val report = clearAndCalm(report(hours))
        assertNull(HeadlineEngine.headline(report, now))
        assertEquals(Headline.Calm.Warmth.Frost, HeadlineEngine.calm(report, now)?.warmth)
        // Under cloud the same air is only cold: tomorrow's range keeps its place.
        assertFalse(HeadlineEngine.calm(clearAndCalm(report(hours), cloud = 100), now)?.warmth is Headline.Calm.Warmth.Frost)
        // Nor in a wind: the rows of the other tests carry none.
        assertFalse(HeadlineEngine.calm(report(hours), now)?.warmth is Headline.Calm.Warmth.Frost)
    }

    @Test
    fun `by day the peak keeps its place, the frost waits for the evening`() {
        // 14:00 at 5°, 9° at 16:00: the peak is ahead, and the sentence says it.
        val hours = List(20) { i -> Hour(clear, 5, tempC = when (i) { 0 -> 5.0; 2 -> 9.0; 15 -> 1.0; else -> 7.0 }) }
        assertTrue(HeadlineEngine.calm(clearAndCalm(report(hours)), now)?.warmth is Headline.Calm.Warmth.Peak)
    }

    @Test
    fun `fog, a rain possible today and tomorrow's umbrella all come before the quiet sentence`() {
        val frosty = List(30) { i -> Hour(clear, 5, tempC = if (i == 15) 1.0 else 7.0) }
        assertNull(HeadlineEngine.headline(clearAndCalm(report(frosty)), now))

        val foggy = frosty.mapIndexed { i, h -> if (i == 12) Hour(fog, 5, tempC = 1.0) else h }
        assertEquals(now.plusHours(12), (HeadlineEngine.headline(clearAndCalm(report(foggy)), now) as Headline.Fog).at)

        val maybe = frosty.mapIndexed { i, h -> if (i == 3) h.copy(pct = 55) else h }
        assertTrue(HeadlineEngine.headline(clearAndCalm(report(maybe)), now) is Headline.WetMaybe)

        val tomorrow = frosty.mapIndexed { i, h -> if (i == 22) Hour(rain, 90, tempC = 7.0) else h }
        assertTrue(HeadlineEngine.headline(clearAndCalm(report(tomorrow)), now) is Headline.WetTomorrow)
    }

    @Test
    fun `one sentence a night - the air's frost keeps its own`() {
        val hours = List(20) { i -> Hour(clear, 5, tempC = if (i == 15) -1.5 else 3.0) }
        assertTrue(HeadlineEngine.headline(clearAndCalm(report(hours)), now) is Headline.Frost)
        // The quiet sentence leaves an evening whose air freezes to the ladder's «Gelo stanotte».
        assertFalse(HeadlineEngine.calm(clearAndCalm(report(hours)), now)?.warmth is Headline.Calm.Warmth.Frost)
    }

    /** In the evening a frost already on the ground is tonight's all the same (committente,
     * 10 dic 2026): «brina adesso» held hour by hour twice in three in Insubria. */
    @Test
    fun `in the evening a frost already on the ground is still tonight's`() {
        val six = now.withHour(18)
        val report = clearAndCalm(report(List(16) { Hour(clear, 5, tempC = 1.0) }, start = six))
        val calm = HeadlineEngine.calm(report, six.plusMinutes(30))!!
        assertEquals(Headline.Calm.Warmth.Frost, calm.warmth)
        assertFalse(calm.morningFrost)
    }

    /**
     * The morning the frost is on (committente, 10 dic 2026): from midnight to the night's last
     * frosty hour it is the sentence's first half, and the peak keeps the second. Until then the
     * peak ahead kept the frost's place, and no morning said it.
     */
    @Test
    fun `the morning's frost is the quiet sentence's first half, the peak after it`() {
        // Cavenago at 07:54 under a clear, calm sky: +1° and +2° until ten, the ground under zero.
        val morning = at(9, 7, 54)
        val report = clearAndCalm(cavenago(morning))
        assertNull(HeadlineEngine.headline(report, morning))
        val calm = HeadlineEngine.calm(report, morning)!!
        assertTrue(calm.morningFrost)
        assertNull(calm.dry)
        assertEquals(at(9, 13), (calm.warmth as Headline.Calm.Warmth.Peak).at)
        // After midnight too, the night the reader is in: never «stanotte» of it.
        val small = at(10, 0, 30)
        val mild = cavenagoTemps.map { Hour(clear, 5, tempC = it + 1.0) }
        val night = HeadlineEngine.calm(clearAndCalm(cavenago(small, mild)), small)!!
        assertTrue(night.morningFrost)
        assertFalse(night.warmth is Headline.Calm.Warmth.Frost)
        // Under cloud the same morning is only cold.
        assertFalse(HeadlineEngine.calm(clearAndCalm(cavenago(morning), cloud = 100), morning)?.morningFrost == true)
    }

    /** On a frosty morning whose day changes, the turn is the second half and the peak is not
     * said (committente, 10 dic 2026): the hero prints the high, and nothing else says the turn. */
    @Test
    fun `the morning's frost is followed by the day's turn, in the peak's place`() {
        val morning = at(9, 7, 54)
        val report = clearAndCalm(cavenago(morning))
        val sky = HeadlineEngine.calm(report, morning, todayRow = morningTurn)!!
        assertTrue(sky.morningFrost)
        assertEquals(morningTurn.sky, sky.turn?.sky)
        assertNull(sky.warmth)
        assertNull(sky.dry)
        // What falls later is a turn like any other: the frost first, the rain after.
        val drops = OpenDaySentence.Fall(
            com.callbackdev.chiaro.domain.ConditionWord.RAIN, WmoCode.Phase.LIQUID,
            OpenDaySentence.Register.LIGHT, listOf(DayPart.EVENING)
        )
        val wet = HeadlineEngine.calm(report, morning, todayRow = morningTurn.copy(falls = listOf(drops)))!!
        assertTrue(wet.morningFrost)
        assertEquals(listOf(drops), wet.turn?.falls)
        // Past the last frosty hour the morning's sentence is the turn and the peak again.
        val late = at(9, 10, 20)
        val after = HeadlineEngine.calm(clearAndCalm(cavenago(late)), late, todayRow = morningTurn)!!
        assertFalse(after.morningFrost)
    }

    /**
     * A morning whose hour freezes (committente, 12 dic 2026): the ladder's frost is a forecast
     * and has fallen silent, and the quiet sentence says the frost, «Gelo stamattina», in the
     * ground frost's place and with its halves. Cavenago on 12 dic 2026: −2° at seven, frost on
     * the grass and the cars, and nothing but «Sereno dal pomeriggio» under the hero.
     */
    @Test
    fun `a morning whose air freezes says the frost in the quiet sentence`() {
        // −1.5° at seven and eight, then the Cavenago of 9 dic 2026: 2° at nine, 8° at one.
        val frozen = cavenagoTemps.mapIndexed { i, t -> Hour(clear, 5, tempC = if (i <= 1) -1.5 else t) }
        val morning = at(9, 7, 54)
        val report = clearAndCalm(cavenago(morning, frozen))
        assertNull(HeadlineEngine.headline(report, morning))
        val calm = HeadlineEngine.calm(report, morning)!!
        assertTrue(calm.morningFrost)
        assertTrue(calm.airFreezes)
        assertEquals(at(9, 13), (calm.warmth as Headline.Calm.Warmth.Peak).at)
        // A day that changes says the turn after it, as after the ground frost.
        val sky = HeadlineEngine.calm(report, morning, todayRow = morningTurn)!!
        assertTrue(sky.airFreezes)
        assertEquals(morningTurn.sky, sky.turn?.sky)
        assertNull(sky.warmth)
        // At nine the air is over zero and the ground still frozen under the clear sky: the
        // ground frost, the morning's other word.
        val nine = at(9, 9, 10)
        val thawing = HeadlineEngine.calm(clearAndCalm(cavenago(nine, frozen)), nine)!!
        assertTrue(thawing.morningFrost)
        assertFalse(thawing.airFreezes)
        // Under cloud the ground does not freeze below its air, and the air alone says it.
        val grey = HeadlineEngine.calm(clearAndCalm(cavenago(morning, frozen), cloud = 100), morning)!!
        assertTrue(grey.morningFrost && grey.airFreezes)
    }

    /**
     * An evening that already freezes (committente, 12 dic 2026): the ladder's «Gelo stanotte» is a
     * forecast and falls silent, and the quiet sentence says «gelo stanotte» in the ground frost's
     * place. Cavenago on 12 dic 2026: from 21:30, at 0°, «Prossima pioggia giovedì» and «Sereno».
     */
    @Test
    fun `an evening that already freezes says the frost in the quiet sentence`() {
        val evening = at(9, 21, 30)
        // From 21:00 at −0.5° and colder through the night: Cavenago's evening of 9 dic 2026, colder.
        val freezing = cavenagoTemps.mapIndexed { i, t -> Hour(clear, 5, tempC = if (i >= 14) minOf(t - 2.5, -0.5) else t) }
        val report = cavenago(evening, freezing)
        assertNull(HeadlineEngine.headline(report, evening))
        assertEquals(Headline.Calm.Warmth.Freeze, HeadlineEngine.calm(report, evening)?.warmth)
        // From sunset the hero prints tomorrow's high: the frost stays, which is no number.
        assertEquals(Headline.Calm.Warmth.Freeze, HeadlineEngine.calm(report, evening, tomorrowShown = true)?.warmth)
        // Over zero now, the ladder's «Gelo stanotte» says the night, as before.
        val mild = report.copy(current = report.current.copy(tempC = 0.5))
        assertTrue(HeadlineEngine.headline(mild, evening) is Headline.Frost)
        // Fog on the way keeps its place: the frost is the quiet sentence's, never a rung.
        val foggy = freezing.mapIndexed { i, h -> if (i == 16) Hour(fog, 5, tempC = h.tempC) else h }
        assertTrue(HeadlineEngine.headline(cavenago(evening, foggy), evening) is Headline.Fog)
        // A freezing afternoon past its peak is the hero's number until sunset (the review of PR
        // #227): tomorrow's range keeps its place; from sunset, the frost.
        val iceDay = cavenagoTemps.mapIndexed { i, t -> Hour(clear, 5, tempC = if (i >= 8) -0.5 - i * 0.1 else t) }
        val afternoon = at(9, 15, 30)
        assertNull(HeadlineEngine.headline(cavenago(afternoon, iceDay), afternoon))
        assertFalse(HeadlineEngine.calm(cavenago(afternoon, iceDay), afternoon)?.warmth is Headline.Calm.Warmth.Freeze)
        val dusk = at(9, 17, 30)
        assertEquals(Headline.Calm.Warmth.Freeze, HeadlineEngine.calm(cavenago(dusk, iceDay), dusk)?.warmth)
        // Freezing now over a night a front takes over zero: no «gelo stanotte» of a night that
        // thaws. 0.6° after −0.3° keeps the day's peak behind.
        val front = cavenagoTemps.mapIndexed { i, t -> Hour(clear, 5, tempC = if (i == 14) -0.3 else if (i > 14) 0.6 else t) }
        assertNull(HeadlineEngine.headline(cavenago(evening, front), evening))
        assertFalse(HeadlineEngine.calm(cavenago(evening, front), evening)?.warmth is Headline.Calm.Warmth.Freeze)
        // A hero at −0.3° over a night the rows keep at +0.4° is no frost of the air: under a clear
        // calm sky the ground's, «brina stanotte».
        val overZero = cavenagoTemps.mapIndexed { i, t -> Hour(clear, 5, tempC = if (i >= 14) 0.4 else t) }
        val clearCalm = clearAndCalm(cavenago(evening, overZero))
        assertEquals(Headline.Calm.Warmth.Frost, HeadlineEngine.calm(clearCalm.copy(current = clearCalm.current.copy(tempC = -0.3)), evening)?.warmth)
    }

    /**
     * Whether the morning freezes now is the hero's own number, the `current` block, and not the
     * row of the hour (12 dic 2026, the review of PR #226): around zero the two part, and the
     * sentence said «Gelo stamattina» under a hero at 1°.
     */
    @Test
    fun `whether the morning freezes now is the hero's number, not the hour's row`() {
        val morning = at(9, 7, 54)
        fun withNow(report: WeatherReport, tempC: Double) = report.copy(current = report.current.copy(tempC = tempC))
        // The seven o'clock row at −0.3°, the block at 07:54 at +1°, then 2° at eight: the ground
        // still freezes under the clear sky, the air does not. «Brina stamattina» under «1°».
        val thawing = cavenagoTemps.mapIndexed { i, t -> Hour(clear, 5, tempC = if (i == 0) -0.3 else t) }
        val warmer = withNow(clearAndCalm(cavenago(morning, thawing)), 1.0)
        assertNull(HeadlineEngine.headline(warmer, morning))
        val brina = HeadlineEngine.calm(warmer, morning)!!
        assertTrue(brina.morningFrost)
        assertFalse(brina.airFreezes)
        // The other side: the row at +0.4°, the block at −0.6° under an overcast sky, where the
        // rows freeze nothing. The hero prints «−1°»: «Gelo stamattina», where it said nothing.
        val cooling = cavenagoTemps.mapIndexed { i, t -> Hour(clear, 5, tempC = if (i == 0) 0.4 else t) }
        val colder = withNow(clearAndCalm(cavenago(morning, cooling), cloud = 100), -0.6)
        assertNull(HeadlineEngine.headline(colder, morning))
        val gelo = HeadlineEngine.calm(colder, morning)!!
        assertTrue(gelo.morningFrost)
        assertTrue(gelo.airFreezes)
        // The ladder's frost reads the same number: a block at −0.6° is no forecast to make of an
        // hour at −1° ahead, which the quiet sentence says.
        val ahead = cavenagoTemps.mapIndexed { i, t -> Hour(clear, 5, tempC = when (i) { 0 -> 0.4; 1 -> -1.0; else -> t }) }
        assertFalse(HeadlineEngine.headline(withNow(cavenago(morning, ahead), -0.6), morning) is Headline.Frost)
        assertTrue(HeadlineEngine.headline(withNow(cavenago(morning, ahead), 0.6), morning) is Headline.Frost)
    }

    /**
     * After the frost, the next rain before the peak (committente, 12 dic 2026): on a morning of
     * one sky the hero prints the high above the sentence, and the rain of tomorrow is said by
     * nothing else. With a turn the turn keeps its place, as it does on any quiet morning.
     */
    @Test
    fun `a frosty morning of one sky says the next rain after the frost, not the peak`() {
        val wet = cavenagoTemps.mapIndexed { i, t ->
            when {
                i >= 26 -> Hour(rain, 90, tempC = t)
                i <= 1 -> Hour(clear, 5, tempC = -1.5)
                else -> Hour(clear, 5, tempC = t)
            }
        }
        val morning = at(9, 7, 54)
        // The 10th's label is its rain, as the mapper reads it from the same hours.
        val report = clearAndCalm(cavenago(morning, wet)).let { r ->
            r.copy(daily = listOf(9, 10, 11).map { d ->
                r.daily.first().copy(date = at(d, 0).toLocalDate(), condition = if (d == 10) rain else clear)
            })
        }
        assertNull(HeadlineEngine.headline(report, morning))
        val calm = HeadlineEngine.calm(report, morning)!!
        assertTrue(calm.morningFrost && calm.airFreezes)
        assertEquals(1, (calm.dry as Headline.Calm.Dry.Until).daysAhead)
        assertNull(calm.warmth)
        val sky = HeadlineEngine.calm(report, morning, todayRow = morningTurn)!!
        assertNull(sky.dry)
        assertEquals(morningTurn.sky, sky.turn?.sky)
        // Seven dry days are no rain to say: the peak after the frost, as before.
        val dry = clearAndCalm(cavenago(morning, wet.map { it.copy(condition = clear, pct = 5) })).let { r ->
            r.copy(daily = (9..15).map { d -> r.daily.first().copy(date = at(d, 0).toLocalDate(), condition = clear) })
        }
        val spell = HeadlineEngine.calm(dry, morning)!!
        assertNull(spell.dry)
        assertTrue(spell.warmth is Headline.Calm.Warmth.Peak)
    }

    // ------------------------------------- the day's peak divides the sentence (9 dic 2026)

    /**
     * Cavenago di Brianza on 9 dic 2026 as the screens showed it, from 07:00: 1° at seven, 8°
     * from 13:00 to 15:00, a night down to 0° at 05:00 on the 10th, then a morning back over
     * zero. At 07:54 the sentence said «Gelo verso le 05:00, minima 0°», of a night 21 hours
     * away (committente, «il gelo che ci sarà tra quasi 24 ore»).
     */
    private val cavenagoTemps = listOf(
        1.0, 2.0, 2.0, 4.0, 5.0, 7.0, 8.0, 8.0, 8.0, 6.0, 5.0, 4.0, 3.5, 3.0, 2.5, 2.0, 1.5, // 07–23
        1.0, 0.8, 0.5, 0.3, 0.1, 0.0, 0.2, 0.5, 1.5, 3.0, 4.5, 6.0, 7.0 // 00–12 of the 10th
    )
    private val cavenagoStart: LocalDateTime = LocalDateTime.of(2026, 12, 9, 7, 0)

    /** Cavenago read at [at]: the hours from the one [at] is in, as `WeatherRecency` trims them. */
    private fun cavenago(at: LocalDateTime, hours: List<Hour> = cavenagoTemps.map { Hour(clear, 5, tempC = it) }): WeatherReport {
        val from = java.time.Duration.between(cavenagoStart, at.withMinute(0)).toHours().toInt()
        return inBrianza(report(hours.drop(from), start = at.withMinute(0)))
    }

    /** The sample report is New York's: the dawn the frost's night ends at is read at the place,
     * and the hours here are stamped in Rome's zone. */
    private fun inBrianza(report: WeatherReport) = report.copy(
        location = report.location.copy(
            coordinates = com.callbackdev.chiaro.domain.model.Coordinates(45.58, 9.42),
            timezone = "Europe/Rome"
        )
    )

    private fun at(day: Int, hour: Int, minute: Int = 0) = LocalDateTime.of(2026, 12, day, hour, minute)

    @Test
    fun `the morning does not say the next night's frost`() {
        val morning = at(9, 7, 54)
        assertTrue(HeadlineEngine.dayAhead(cavenago(morning), morning))
        assertNull(HeadlineEngine.headline(cavenago(morning), morning))
        // Half past twelve: 7° now, 8° at one, a degree more: still the day's.
        val noon = at(9, 12, 30)
        assertNull(HeadlineEngine.headline(cavenago(noon), noon))
    }

    @Test
    fun `from the day's peak the night ahead's frost is said, with its night`() {
        val one = at(9, 13, 10)
        assertFalse(HeadlineEngine.dayAhead(cavenago(one), one))
        val frost = HeadlineEngine.headline(cavenago(one), one) as Headline.Frost
        assertEquals(at(10, 5), frost.at)
        assertEquals(0.0, frost.minC, 0.0)
        assertTrue(frost.tonight)
        assertFalse(frost.lowShown)
    }

    /** From sunset the hero prints «Stanotte 0°» ([Tonight]): the same hour's number. */
    @Test
    fun `from sunset the frost's low is the hero's, and is not said twice`() {
        val evening = at(9, 17, 5)
        val shown = HeadlineEngine.headline(cavenago(evening), evening, tonightLowC = 0.0) as Headline.Frost
        assertTrue(shown.tonight)
        assertTrue(shown.lowShown)
        // A low the hero's night does not hold (a frost after its dawn) keeps its number.
        val other = HeadlineEngine.headline(cavenago(evening), evening, tonightLowC = 0.4) as Headline.Frost
        assertFalse(other.lowShown)
    }

    @Test
    fun `after midnight the night the reader is in needs no word for its night`() {
        val late = at(10, 0, 30)
        val frost = HeadlineEngine.headline(cavenago(late), late) as Headline.Frost
        assertEquals(at(10, 5), frost.at)
        assertFalse(frost.tonight)
        assertFalse(frost.tomorrowMorning)
        // At five it freezes: the ladder's frost, a forecast, falls silent, and the quiet
        // sentence says it (12 dic 2026), «Gelo stamattina».
        val five = at(10, 5, 10)
        assertFalse(HeadlineEngine.headline(cavenago(five), five) is Headline.Frost)
        val calm = HeadlineEngine.calm(cavenago(five), five)!!
        assertTrue(calm.morningFrost && calm.airFreezes)
    }

    @Test
    fun `the night the reader is in comes before the night ahead`() {
        // A flat grey day, under half a degree gained: past its peak from the morning. 09:00 freezes,
        // and tomorrow's dawn harder: the sentence says the hour coming first.
        val eight = at(9, 8, 0)
        val flat = List(30) { i -> Hour(clear, 5, tempC = when (i) { 1 -> -0.2; 22 -> -2.0; else -> 0.6 + (if (i in 4..7) 0.4 else 0.0) }) }
        val report = inBrianza(report(flat, start = eight))
        assertFalse(HeadlineEngine.dayAhead(report, eight))
        val frost = HeadlineEngine.headline(report, eight) as Headline.Frost
        assertEquals(eight.plusHours(1), frost.at)
        assertFalse(frost.tonight)
    }

    /**
     * A flat grey day is past its peak from the morning, and the night ahead waited only for the
     * peak: at 08:00 it said «Gelo stanotte» of a night 22 hours away, the case of Cavenago again,
     * and «stanotte» at breakfast reads as the night just gone (review, 9 dic 2026). Midday too.
     */
    @Test
    fun `a flat day keeps its night ahead for after midday`() {
        val eight = at(9, 8, 0)
        val flat = List(30) { i -> Hour(clear, 5, tempC = when (i) { 22 -> -2.0; in 4..7 -> 1.0; else -> 0.6 }) }
        val morning = inBrianza(report(flat, start = eight))
        assertFalse(HeadlineEngine.dayAhead(morning, eight))
        assertFalse(HeadlineEngine.nightAhead(morning, eight))
        assertNull(HeadlineEngine.headline(morning, eight))
        val noon = at(9, 12, 0)
        val frost = HeadlineEngine.headline(inBrianza(report(flat.drop(4), start = noon)), noon) as Headline.Frost
        assertEquals(at(10, 6), frost.at)
        assertTrue(frost.tonight)
    }

    /** A day that cools from midnight (a cold front) has its peak at 00:00: at 00:30 «Gelo
     * stanotte… verso le 05:00» was a night 28 hours away, read as the one the reader is in. */
    @Test
    fun `a day that cools from midnight keeps its night ahead for after midday`() {
        // 3° at midnight on the 9th, down to −2° at 05:00 on the 10th, the night the reader is in over zero.
        val temps = List(36) { i -> if (i <= 29) 3.0 - i * 5.0 / 29 else -2.0 + (i - 29) * 0.5 }
        fun read(at: LocalDateTime) =
            inBrianza(report(temps.drop(at.hour).map { Hour(clear, 5, tempC = it) }, start = at.withMinute(0)))
        val late = at(9, 0, 30)
        assertFalse(HeadlineEngine.dayAhead(read(late), late))
        assertNull(HeadlineEngine.headline(read(late), late))
        val one = at(9, 13, 0)
        val frost = HeadlineEngine.headline(read(one), one) as Headline.Frost
        assertEquals(at(10, 5), frost.at)
        assertTrue(frost.tonight)
    }

    /** A front that brings its low at nine, after the dawn, is no night's: «Gelo stanotte… verso le
     * 09:00» put a morning hour in the night. Its hour alone says it. */
    @Test
    fun `a low after dawn is said by its hour, not as tonight's`() {
        val two = at(9, 14, 0)
        // From 14:00: 6°, a night at +1°, −1° at 09:00 on the 10th (Brianza's dawn is near 08:00).
        val temps = List(22) { i -> when (i) { 0 -> 6.0; 19 -> -1.0; else -> 1.0 } }
        val frost = HeadlineEngine.headline(inBrianza(report(temps.map { Hour(clear, 5, tempC = it) }, start = two)), two) as Headline.Frost
        assertEquals(at(10, 9), frost.at)
        assertFalse(frost.tonight)
        // Tomorrow morning's since 10 dic 2026: the hour alone named no day.
        assertTrue(frost.tomorrowMorning)
    }

    /**
     * A clear night is coldest right at sunrise, and the hero's «Stanotte −1°» counts the hour
     * after it ([Tonight.inNight]): that low is tonight's, with its number (10 dic 2026). Until
     * then «stanotte» stopped at the dawn, and at two in the afternoon this was «Gelo verso le
     * 08:00», of no night.
     */
    @Test
    fun `a low in the hour after dawn is tonight's`() {
        val two = at(9, 14, 0)
        // From 14:00: 6°, a night at +1°, −1° at 08:00 on the 10th, minutes after Brianza's dawn.
        val temps = List(22) { i -> when (i) { 0 -> 6.0; 18 -> -1.0; else -> 1.0 } }
        val report = inBrianza(report(temps.map { Hour(clear, 5, tempC = it) }, start = two))
        val frost = HeadlineEngine.headline(report, two, tonightLowC = -1.0) as Headline.Frost
        assertEquals(at(10, 8), frost.at)
        assertTrue(frost.tonight)
        assertTrue(frost.lowShown)
    }

    /**
     * The day's high is the whole day's, the hours gone included (10 dic 2026). Read on the hours
     * left alone, an evening hour a degree warmer than now (a föhn, a cloud deck) was a peak
     * again: the day went back to being ahead and «Gelo stanotte» fell silent until it passed.
     */
    @Test
    fun `an evening hour warmer than now is not the day's peak again`() {
        // Cavenago with 4.5° at 22:00 over 3° at 20:00, under a day that reached 8° at 13:00.
        val temps = cavenagoTemps.mapIndexed { i, t -> Hour(clear, 5, tempC = if (i == 15) 4.5 else t) }
        val evening = at(9, 20, 30)
        val left = cavenago(evening, temps)
        // A report with no hours gone has only the evening to read, and the day begins again.
        assertTrue(HeadlineEngine.dayAhead(left, evening))
        val read = left.copy(hoursSoFar = report(temps.take(13), start = cavenagoStart).hourly)
        assertFalse(HeadlineEngine.dayAhead(read, evening))
        assertTrue((HeadlineEngine.headline(read, evening) as Headline.Frost).tonight)
        assertFalse(HeadlineEngine.calm(read, evening)?.warmth is Headline.Calm.Warmth.Peak)
    }

    /** The peak is the first hour LEFT that prints the day's high: a mild small hour that printed
     * the same figure does not put the afternoon behind, a midnight warmer than it does. */
    @Test
    fun `the hours gone decide the day's high, not where its peak is`() {
        val eight = at(9, 8, 0)
        fun read(left: List<Double>, gone: List<Double>) =
            inBrianza(report(left.map { Hour(clear, 5, tempC = it) }, start = eight))
                .copy(hoursSoFar = report(gone.map { Hour(clear, 5, tempC = it) }, start = at(9, 0)).hourly)
        // 5° at 08:00 up to 8.0° at 15:00; 7.6° at 01:00 printed «8°» too.
        val afternoon = List(16) { i -> if (i < 7) 5.0 + i * 0.4 else 8.0 - (i - 7) * 0.5 }
        val mildNight = read(afternoon, gone = List(8) { i -> if (i == 1) 7.6 else 5.5 })
        assertTrue(HeadlineEngine.dayAhead(mildNight, eight))
        assertEquals(at(9, 15), (HeadlineEngine.calm(mildNight, eight)?.warmth as Headline.Calm.Warmth.Peak).at)
        // A front: 6° at midnight, 3° at 08:00, 5.2° at 14:00. The day's «6°» is behind.
        val bump = List(16) { i -> if (i == 6) 5.2 else 3.0 }
        assertFalse(HeadlineEngine.dayAhead(read(bump, gone = List(8) { i -> 6.0 - i * 0.4 }), eight))
    }

    /** Before midday a flat morning is the day's: no tomorrow's range, and its turn if it has one. */
    @Test
    fun `a flat morning says the day, tomorrow's range waits for midday`() {
        val eight = at(9, 8, 0)
        val flat = List(30) { Hour(clear, 5, tempC = 5.0) }
        fun read(at: LocalDateTime) = inBrianza(report(flat, start = at)).let { r ->
            r.copy(daily = listOf(9, 10).map { d -> r.daily.first().copy(date = at(d, 0).toLocalDate(), condition = clear, lowC = 2.0, highC = 6.0) })
        }
        assertNull(HeadlineEngine.calm(read(eight), eight)?.warmth)
        assertTrue(HeadlineEngine.calm(read(eight), eight, todayRow = morningTurn)?.turn != null)
        val one = at(9, 13, 0)
        assertTrue(HeadlineEngine.calm(read(one), one)?.warmth is Headline.Calm.Warmth.Tomorrow)
        assertNull(HeadlineEngine.calm(read(one), one, todayRow = morningTurn)?.turn)
    }

    @Test
    fun `tomorrow's umbrella waits for the peak, and the quiet sentence names it`() {
        // Rain at 90% from 09:00 on the 10th.
        val wet = cavenagoTemps.mapIndexed { i, t -> if (i >= 26) Hour(rain, 90, tempC = t) else Hour(clear, 5, tempC = t) }
        val morning = at(9, 7, 54)
        // The 10th's label is its rain, as the mapper reads it from the same hours.
        val report = cavenago(morning, wet).let { r ->
            r.copy(daily = listOf(9, 10, 11).map { d ->
                r.daily.first().copy(date = at(d, 0).toLocalDate(), condition = if (d == 10) rain else clear)
            })
        }
        // The frost waits too: at 07:54 the ladder has nothing for today.
        assertNull(HeadlineEngine.headline(report, morning))
        val calm = HeadlineEngine.calm(report, morning)!!
        assertEquals(1, (calm.dry as Headline.Calm.Dry.Until).daysAhead)
        val afternoon = at(9, 14, 0)
        // From the peak the frost comes first, then tomorrow's umbrella when it does not freeze.
        assertTrue(HeadlineEngine.headline(cavenago(afternoon, wet), afternoon) is Headline.Frost)
        val mild = wet.map { it.copy(tempC = it.tempC + 3.0) }
        assertTrue(HeadlineEngine.headline(cavenago(afternoon, mild), afternoon) is Headline.WetTomorrow)
    }

    @Test
    fun `tomorrow's heat waits for the peak`() {
        // Rome's 30 July at 07:00 is hot itself; read the 31st's heat from a mild 30th.
        val seven = romeMorning
        val mild = rome(seven) { if (it.time.toLocalDate() == seven.toLocalDate()) 28.0 else it.feelsLikeC }
        assertTrue(HeadlineEngine.dayAhead(mild, seven))
        assertFalse(HeadlineEngine.headline(mild, seven) is Headline.HeatTomorrow)
        val evening = seven.withHour(20)
        assertTrue(HeadlineEngine.headline(rome(evening) { if (it.time.toLocalDate() == seven.toLocalDate()) 28.0 else it.feelsLikeC }, evening) is Headline.HeatTomorrow)
    }

    // ------------------------------------------- the quiet morning's turn (9 dic 2026)

    private val morningTurn = OpenDaySentence.Sentence(
        sky = listOf(
            OpenDaySentence.Sky(WmoCode.OVERCAST.code, listOf(DayPart.MORNING)),
            OpenDaySentence.Sky(WmoCode.MAINLY_CLEAR.code, listOf(DayPart.AFTERNOON, DayPart.EVENING))
        ),
        falls = emptyList()
    )

    @Test
    fun `a quiet morning that still changes says its turn in the dry spell's place`() {
        val morning = at(9, 7, 54)
        val calm = HeadlineEngine.calm(cavenago(morning), morning, todayRow = morningTurn)!!
        assertNull(calm.dry)
        // The sky of now is the first hour's, clear.
        assertEquals(morningTurn.copy(skip = 1, nowCode = WmoCode.CLEAR.code), calm.turn)
        assertTrue(calm.warmth is Headline.Calm.Warmth.Peak)
        assertTrue(calm.sayingNow(WmoCode.CLEAR.code).turn!!.sayNow)
    }

    /** Under «Quasi sereno», an afternoon «quasi sereno» is no turn: the quiet sentence stays. */
    @Test
    fun `a turn to the sky of now is none`() {
        val morning = at(9, 7, 54)
        val mostlyClear = cavenagoTemps.map { Hour(WeatherCondition(WmoCode.MAINLY_CLEAR.code), 5, tempC = it) }
        val calm = HeadlineEngine.calm(cavenago(morning, mostlyClear), morning, todayRow = morningTurn)!!
        assertNull(calm.turn)
        assertTrue(calm.warmth is Headline.Calm.Warmth.Peak)
    }

    @Test
    fun `past the peak, or on a day that holds one sky, there is no turn`() {
        val afternoon = at(9, 14, 0)
        assertNull(HeadlineEngine.calm(cavenago(afternoon), afternoon, todayRow = morningTurn)?.turn)
        val morning = at(9, 7, 54)
        val holds = OpenDaySentence.Sentence(listOf(OpenDaySentence.Sky(WmoCode.OVERCAST.code, listOf(DayPart.MORNING, DayPart.AFTERNOON))), emptyList())
        assertNull(HeadlineEngine.calm(cavenago(morning), morning, todayRow = holds)?.turn)
    }

    @Test
    fun `fog on the way is said, fog now is not`() {
        val ahead = report(clear at 5, clear at 5, clear at 5, fog at 5, fog at 5, clear at 5)
        assertEquals(now.plusHours(3), (HeadlineEngine.headline(ahead, now) as Headline.Fog).at)

        val already = report(fog at 5, fog at 5, clear at 5)
        assertNull(HeadlineEngine.headline(already, now))
    }

    /**
     * Fog on the way before the night's frost (12 dic 2026, the review of frost and ground frost):
     * fog is what tonight's drive meets first, and nothing else on the page says it, where the
     * frost has the hero's «Stanotte», tomorrow's row and the evening summary. A fog at 0 °C or
     * under is the freezing fog it is, and keeps the frost said.
     */
    @Test
    fun `fog on the way comes before the night's frost, and a freezing one says so`() {
        // 14:00 at 3°, fog from 23:00 at 1°, the night down to −2° at 05:00.
        val foggy = List(20) { i ->
            when (i) {
                9, 10 -> Hour(fog, 5, tempC = 1.0)
                15 -> Hour(clear, 5, tempC = -2.0)
                else -> Hour(clear, 5, tempC = 3.0)
            }
        }
        val fogFirst = HeadlineEngine.headline(report(foggy), now) as Headline.Fog
        assertEquals(now.plusHours(9), fogFirst.at)
        assertFalse(fogFirst.freezing)
        // Without the fog, the frost as before.
        assertTrue(HeadlineEngine.headline(report(foggy.map { if (it.condition == fog) it.copy(condition = clear) else it }), now) is Headline.Frost)
        // The fog at −1°, the engine's freezing fog (48): «Nebbia gelata».
        val rime = foggy.mapIndexed { i, h -> if (i == 9 || i == 10) Hour(WeatherCondition(48), 5, tempC = -1.0) else h }
        assertTrue((HeadlineEngine.headline(report(rime), now) as Headline.Fog).freezing)
        // What comes first first, read at 20:00: a fog at 06:00 after the air starts to freeze at
        // 04:00 leaves the frost the line; a fog at 03:00, before it, takes it.
        val evening = now.withHour(20)
        fun night(fogAt: Int) = List(16) { i ->
            when (i) {
                fogAt -> Hour(fog, 5, tempC = 1.0)
                8 -> Hour(clear, 5, tempC = -0.5)
                9 -> Hour(clear, 5, tempC = -2.0)
                else -> Hour(clear, 5, tempC = 3.0)
            }
        }
        assertTrue(HeadlineEngine.headline(report(night(fogAt = 10), start = evening), evening) is Headline.Frost)
        assertTrue(HeadlineEngine.headline(report(night(fogAt = 7), start = evening), evening) is Headline.Fog)
    }

    /**
     * A morning that already freezes (12 dic 2026): «Gelo stamattina» is the quiet sentence's, no
     * rung, and a fog the twelve hours reach at six in the evening came before it. What comes
     * first first: the fog waits for the frost to end; a freezing fog of this same morning, which
     * says the frost too, keeps its place.
     */
    @Test
    fun `a morning that already freezes keeps the line over a later fog`() {
        val morning = at(9, 7, 30)
        // −1.5° now and at eight, then the Cavenago of 9 dic 2026; fog from 18:00.
        val hours = cavenagoTemps.mapIndexed { i, t ->
            when (i) {
                0, 1 -> Hour(clear, 5, tempC = -1.5)
                11, 12 -> Hour(fog, 5, tempC = t)
                else -> Hour(clear, 5, tempC = t)
            }
        }
        val report = cavenago(morning, hours)
        assertNull(HeadlineEngine.headline(report, morning))
        val calm = HeadlineEngine.calm(report, morning)!!
        assertTrue(calm.morningFrost && calm.airFreezes)
        // Past ten the frost is over, and the fog is said.
        val late = at(9, 10, 30)
        assertTrue(HeadlineEngine.headline(cavenago(late, hours), late) is Headline.Fog)
        // A freezing fog at nine, this same morning: «Nebbia gelata verso le 09:00».
        val rime = hours.mapIndexed { i, h -> if (i == 2) Hour(WeatherCondition(48), 5, tempC = -1.0) else h }
        val fog = HeadlineEngine.headline(cavenago(morning, rime), morning) as Headline.Fog
        assertTrue(fog.freezing)
        assertEquals(at(9, 9), fog.at)
        // Over zero now, the morning has no frost of its own to keep: the fog as always.
        val mild = hours.mapIndexed { i, h -> if (i <= 1) h.copy(tempC = 2.0) else h }
        assertTrue(HeadlineEngine.headline(cavenago(morning, mild), morning) is Headline.Fog)
    }

    /** The morning the reader is in (12 dic 2026): a frost at eight is met before a fog at six
     * in the evening, ten hours on, which the twelve hours of the fog's horizon reach. */
    @Test
    fun `a morning's frost keeps the line over the evening's fog`() {
        val morning = at(9, 7, 30)
        // +0.5° now, −1° at eight, fog from 18:00 on the 9th.
        val hours = cavenagoTemps.mapIndexed { i, t ->
            when (i) {
                0 -> Hour(clear, 5, tempC = 0.5)
                1 -> Hour(clear, 5, tempC = -1.0)
                11, 12 -> Hour(fog, 5, tempC = t)
                else -> Hour(clear, 5, tempC = t)
            }
        }
        assertTrue(HeadlineEngine.headline(cavenago(morning, hours), morning) is Headline.Frost)
    }

    @Test
    fun `a strong wind now is the day's fact`() {
        val gusty = report(quiet(), windKph = 25.0, gustKph = 65.0)
        val headline = HeadlineEngine.headline(gusty, now) as Headline.Wind
        assertEquals(65.0, headline.gustKph, 0.001)

        val steady = report(quiet(), windKph = 42.0, gustKph = 45.0)
        assertTrue(HeadlineEngine.headline(steady, now) is Headline.Wind)

        val breeze = report(quiet(), windKph = 30.0, gustKph = 50.0)
        assertNull(HeadlineEngine.headline(breeze, now))
    }

    /** 13 dic 2026: «fino a» is the run's strongest, not its first hour's, and a wind whose
     * steady speed stays under the bar is said by its gusts. */
    @Test
    fun `the wind says the run's strongest, and gusts alone are gusts`() {
        val rising = report(quiet(), windKph = 25.0, gustKph = 62.0).let { r ->
            r.copy(hourly = r.hourly.mapIndexed { i, h ->
                h.copy(windKph = 25.0, gustKph = when (i) { 1 -> 66.0; 2 -> 64.0; else -> 20.0 })
            })
        }
        val gusts = HeadlineEngine.headline(rising, now) as Headline.Wind
        assertEquals(66.0, gusts.gustKph, 0.001)
        assertFalse(gusts.strong)
        assertTrue((HeadlineEngine.headline(report(quiet(), windKph = 42.0, gustKph = 45.0), now) as Headline.Wind).strong)
        val later = report(quiet()).let { r ->
            r.copy(hourly = r.hourly.mapIndexed { i, h ->
                h.copy(windKph = 15.0, gustKph = when (i) { 4 -> 61.0; 5 -> 68.0; 6 -> 63.0; else -> 25.0 })
            })
        }
        val rise = HeadlineEngine.headline(later, now) as Headline.Wind
        assertEquals(now.plusHours(4), rise.at)
        assertEquals(68.0, rise.gustKph, 0.001)
    }

    /** 13 dic 2026: a «rain possible» hour of sky takes the phase a likely hour takes. */
    @Test
    fun `rain possible below freezing is snow possible`() {
        val cold = List(6) { i -> Hour(clear, if (i == 2) 55 else 10, tempC = -4.0) }
        assertEquals(Headline.Falling.SNOW, (HeadlineEngine.headline(report(cold), now) as Headline.WetMaybe).falling)
        val mild = cold.map { it.copy(tempC = 6.0) }
        assertEquals(Headline.Falling.RAIN, (HeadlineEngine.headline(report(mild), now) as Headline.WetMaybe).falling)
        // A snowy hour next to it gives its phase whatever the air.
        val nearSnow = mild.mapIndexed { i, h -> if (i == 3) Hour(snow, 40, tempC = 6.0) else h }
        assertEquals(Headline.Falling.SNOW, (HeadlineEngine.headline(report(nearSnow), now) as Headline.WetMaybe).falling)
    }

    /** 13 dic 2026: the umbrella's end is an hour with nothing falling, as the rain's under way. */
    @Test
    fun `the umbrella ends where nothing falls, not where the chance drops`() {
        val report = report(clear at 5, rain at 80, rain at 40, rain at 30, clear at 20, clear at 5)
        val headline = HeadlineEngine.headline(report, now) as Headline.WetSoon
        assertEquals(now.plusHours(4), headline.clearsAt)
    }

    /** 24 set 2026: the rows carry the wind, so a gale this afternoon is news this morning. */
    @Test
    fun `a strong wind later today is announced with its hour`() {
        val calmNow = report(quiet())
        val later = calmNow.copy(
            hourly = calmNow.hourly.mapIndexed { i, h ->
                // 68 km/h: strong, and under the gale's bar (14.7, 70), which is the severe rung's.
                h.copy(windKph = 15.0, gustKph = if (i == 4) 68.0 else 25.0)
            }
        )
        val headline = HeadlineEngine.headline(later, now) as Headline.Wind
        assertEquals(now.plusHours(4), headline.at)
        assertEquals(68.0, headline.gustKph, 0.001)
        // Now wins over later, and still says no hour.
        val gustyNow = report(quiet(), windKph = 25.0, gustKph = 65.0)
        assertNull((HeadlineEngine.headline(gustyNow, now) as Headline.Wind).at)
        // Rows without wind (a cache from before) are not calm rows: nothing is said.
        assertNull(HeadlineEngine.headline(calmNow, now))
        // Tomorrow's gale is tomorrow's danger (26 dic 2026), by its part of the day.
        val tomorrow = calmNow.copy(
            hourly = calmNow.hourly.mapIndexed { i, h -> h.copy(gustKph = if (i == 20) 90.0 else 20.0) }
        )
        val gale = HeadlineEngine.headline(tomorrow, now) as Headline.DangerAhead
        assertEquals(AlertEngine.SevereBucket.WIND, gale.bucket)
        assertEquals(listOf(DayPart.MORNING), gale.parts)
        assertEquals(90.0, gale.gustKph!!, 0.001)
    }

    @Test
    fun `the ladder - today's umbrella over frost, frost over maybe, maybe over tomorrow`() {
        val frostyMaybe = List(30) { i ->
            Hour(clear, if (i == 3) 55 else 5, tempC = if (i == 15) -1.0 else 4.0)
        }
        assertTrue(HeadlineEngine.headline(report(frostyMaybe), now) is Headline.Frost)

        val frostyUmbrella = frostyMaybe.mapIndexed { i, h -> if (i == 3) h.copy(condition = rain, pct = 80) else h }
        assertTrue(HeadlineEngine.headline(report(frostyUmbrella), now) is Headline.WetSoon)

        val maybeThenTomorrow = List(30) { i ->
            when {
                i == 3 -> clear at 55
                i >= 20 -> rain at 90 // 10:00 tomorrow
                else -> clear at 5
            }
        }
        assertTrue(HeadlineEngine.headline(report(maybeThenTomorrow), now) is Headline.WetMaybe)
    }

    @Test
    fun `already raining says when it stops`() {
        val report = report(rain at 90, rain at 85, rain at 60, clear at 30, clear at 5)
        val headline = HeadlineEngine.headline(report, now) as Headline.WetNow
        assertEquals(now.plusHours(3), headline.stopsAt)
        assertEquals(Headline.Falling.RAIN, headline.falling)
    }

    /** Manaus, 15 ott 2026: the hour under way holds a little rain at 39%, nothing falls now,
     * and the hero says overcast. The sentence must not announce the end of a rain the screen
     * says is not there. */
    @Test
    fun `a wet hour with nothing falling now is not rain stopping`() {
        val overcast = WeatherCondition(3)
        val report = report(
            listOf(rain at 39, rain at 43, overcast at 44, overcast at 43, overcast at 39) + quiet(20),
            currentCondition = overcast
        )
        val headline = HeadlineEngine.headline(report, now)
        assertTrue("not wet now: $headline", headline !is Headline.WetNow)
    }

    @Test
    fun `raining with no end in the horizon is the honest rest-of-day`() {
        val report = report(List(24) { rain at 90 })
        val headline = HeadlineEngine.headline(report, now) as Headline.WetNow
        assertNull(headline.stopsAt)
    }

    /** 13 dic 2026: «per il resto della giornata» was «no stop in twelve hours»; now it is a
     * window that reached midnight, and an afternoon whose rain outlasts it says where it ends. */
    @Test
    fun `an afternoon rain that outlasts the window says until at least where it ends`() {
        val headline = HeadlineEngine.headline(report(List(24) { rain at 90 }), now) as Headline.WetNow
        assertNull(headline.stopsAt)
        // 14:00 plus twelve hours, the rows read up to the one that starts at 01:00.
        assertEquals(now.plusHours(12), headline.atLeastUntil)
    }

    @Test
    fun `a morning rain that reaches midnight is the rest of the day`() {
        val morning = now.withHour(9)
        val headline = HeadlineEngine.headline(report(List(20) { rain at 90 }, start = morning), morning) as Headline.WetNow
        assertNull(headline.stopsAt)
        assertNull(headline.atLeastUntil)
    }

    @Test
    fun `at night the stop is looked for to the end of the day, not twelve hours`() {
        // 03:00, rain until 16:00: thirteen hours, past the old horizon, which said «for the rest
        // of the day» of a dry evening.
        val night = now.withHour(3)
        val hours = List(13) { rain at 90 } + List(10) { clear at 10 }
        val headline = HeadlineEngine.headline(report(hours, start = night), night) as Headline.WetNow
        assertEquals(night.plusHours(13), headline.stopsAt)
        assertNull(headline.atLeastUntil)
    }

    @Test
    fun `rain that turns to snow says the snow and its hour`() {
        val hours = List(3) { rain at 90 } + List(3) { snow at 90 } + List(6) { clear at 10 }
        val headline = HeadlineEngine.headline(report(hours), now) as Headline.WetNow
        assertEquals(Headline.Falling.RAIN, headline.falling)
        assertEquals(Headline.Falling.SNOW, headline.turnsTo)
        assertEquals(now.plusHours(3), headline.turnsAt)
        assertEquals(now.plusHours(6), headline.stopsAt)
    }

    @Test
    fun `the sleet between rain and snow is the turn's own, one snowy hour among rain is none`() {
        val mixed = WeatherCondition(68)
        val sleet = listOf(rain at 90, rain at 90, mixed at 90, snow at 90, snow at 90) + List(6) { clear at 10 }
        val turning = HeadlineEngine.headline(report(sleet), now) as Headline.WetNow
        assertEquals(Headline.Falling.SNOW, turning.turnsTo)
        assertEquals(now.plusHours(3), turning.turnsAt)

        val hesitating = listOf(rain at 90, rain at 90, snow at 90, rain at 90, rain at 90) + List(6) { clear at 10 }
        val steady = HeadlineEngine.headline(report(hesitating), now) as Headline.WetNow
        assertNull(steady.turnsTo)
        assertNull(steady.turnsAt)
    }

    @Test
    fun `the umbrella says the snow that follows, in the clearing's place`() {
        val hours = listOf(clear at 5, rain at 80, rain at 85, snow at 85, snow at 80, clear at 10, clear at 5)
        val headline = HeadlineEngine.headline(report(hours), now) as Headline.WetSoon
        assertEquals(Headline.Falling.RAIN, headline.falling)
        assertEquals(Headline.Falling.SNOW, headline.turnsTo)
        assertEquals(now.plusHours(3), headline.turnsAt)
    }

    /** 13 dic 2026: a block read in an earlier hour (a card between two syncs) leaves the hour
     * under way a forecast, and the hour boundary no longer moves the sentence by itself. */
    @Test
    fun `a block read in an earlier hour leaves the hour under way to the forecast`() {
        val later = now.plusMinutes(5)
        val hours = listOf(rain at 80, rain at 85, clear at 10, clear at 5)
        val fresh = report(hours, currentCondition = clear)
        // Fetched at 14:01: the hour under way is the hero's, dry, and the umbrella is the next hour's.
        assertEquals(now.plusHours(1), (HeadlineEngine.headline(fresh, later) as Headline.WetSoon).at)
        // Fetched at 13:10: the hour under way is still the forecast's, and its rain is said.
        val old = fresh.copy(systemInfo = fresh.systemInfo.copy(lastSync = now.minusMinutes(50).atZone(rome).toInstant()))
        assertEquals(now, (HeadlineEngine.headline(old, later) as Headline.WetSoon).at)
        // A rain read at 13:10 that the rows end at 14:00 stops at 14:00, not an hour later.
        val stopping = report(listOf(clear at 10, clear at 5, clear at 5), currentCondition = rain).let {
            it.copy(systemInfo = it.systemInfo.copy(lastSync = now.minusMinutes(50).atZone(rome).toInstant()))
        }
        assertEquals(now, (HeadlineEngine.headline(stopping, later) as Headline.WetNow).stopsAt)
    }

    @Test
    fun `snow speaks as snow`() {
        val report = report(clear at 5, snow at 80, snow at 85, clear at 20)
        val headline = HeadlineEngine.headline(report, now) as Headline.WetSoon
        assertEquals(Headline.Falling.SNOW, headline.falling)
    }

    @Test
    fun `rain and snow together speak as both`() {
        // 25 set 2026: the state engine writes 68/69, and the sentence said rain alone.
        val mixed = WeatherCondition(68)
        val soon = HeadlineEngine.headline(report(clear at 5, mixed at 80, mixed at 85, clear at 20), now)
        assertEquals(Headline.Falling.MIXED, (soon as Headline.WetSoon).falling)
        val wetNow = HeadlineEngine.headline(report(List(24) { mixed at 90 }), now)
        assertEquals(Headline.Falling.MIXED, (wetNow as Headline.WetNow).falling)
    }

    @Test
    fun `likely snow speaks as snow, and is never snowing now`() {
        val likelySnow = WeatherCondition(1071)
        val headline = HeadlineEngine.headline(report(List(24) { likelySnow at 80 }), now)
        // A possibility since 17 nov 2026, whatever its chance: «Snow possible around…».
        assertEquals(Headline.Falling.SNOW, (headline as Headline.WetMaybe).falling)
    }

    @Test
    fun `a storm outranks the umbrella`() {
        val report = report(clear at 5, rain at 80, storm at 90, clear at 10)
        val headline = HeadlineEngine.headline(report, now) as Headline.Severe
        assertEquals(AlertEngine.SevereBucket.THUNDER, headline.bucket)
        assertEquals(now.plusHours(2), headline.at)
    }

    @Test
    fun `a storm twelve hours out already leads`() {
        val hours = List(24) { i -> if (i == 11) storm at 90 else clear at 5 }
        val headline = HeadlineEngine.headline(report(hours), now)
        assertTrue(headline is Headline.Severe)
    }

    @Test
    fun `a storm at 10 percent is the headline too`() {
        // The banner and the notifications read one definition (AlertEngine.severeBucket),
        // and since 17 nov 2026 a storm code needs no chance of rain behind it.
        val report = report(clear at 5, storm at 10, rain at 80, clear at 10)
        val headline = HeadlineEngine.headline(report, now) as Headline.Severe
        assertEquals(AlertEngine.SevereBucket.THUNDER, headline.bucket)
        assertEquals(now.plusHours(1), headline.at)
    }

    /** 13 dic 2026: a storm code over an hour with no rain is the engine's 1095, «Temporali
     * possibili» on the strip and in the notification, and the sentence says it so. */
    @Test
    fun `a storm hour with no rain is said as possible`() {
        val dryStorm = WeatherCondition(WmoCode.THUNDERSTORM_POSSIBLE.code)
        val possible = HeadlineEngine.headline(report(clear at 5, dryStorm at 30, clear at 10), now) as Headline.Severe
        assertEquals(AlertEngine.SevereBucket.THUNDER, possible.bucket)
        assertEquals(ConditionWord.THUNDERSTORM_POSSIBLE, possible.word)
        assertEquals(now.plusHours(1), possible.at)
        val certain = HeadlineEngine.headline(report(clear at 5, storm at 90, clear at 10), now) as Headline.Severe
        assertEquals(ConditionWord.THUNDERSTORM, certain.word)
    }

    /** 25 dic 2026, from the committente's tablet: «Pioggia gelata verso le 08:00» on the page over
     * a notification that said «Pioviggine gelata» of the same hour. The hour ahead gives its own
     * word; under way, a run that changes word takes the general name. */
    @Test
    fun `freezing drizzle is told from freezing rain`() {
        val drizzle = WeatherCondition(56)
        val rain = WeatherCondition(66)
        fun ahead(first: WeatherCondition) =
            HeadlineEngine.headline(report(clear at 5, first at 40, rain at 40, clear at 10), now) as Headline.Severe
        assertEquals(AlertEngine.SevereBucket.ICE, ahead(drizzle).bucket)
        assertEquals(ConditionWord.FREEZING_DRIZZLE, ahead(drizzle).word)
        assertEquals(ConditionWord.FREEZING_RAIN, ahead(rain).word)
        fun underWay(then: WeatherCondition) =
            HeadlineEngine.headline(report(drizzle at 40, then at 40, clear at 10), now) as Headline.Severe
        assertTrue(underWay(drizzle).ongoing)
        assertEquals(ConditionWord.FREEZING_DRIZZLE, underWay(drizzle).word)
        assertNull(underWay(rain).word)
    }

    /** 13 dic 2026: the hour under way was skipped, and a storm in progress read as one
     * arriving at the next hour. */
    @Test
    fun `a storm under way says when it ends`() {
        val headline = HeadlineEngine.headline(
            report(storm at 90, storm at 90, storm at 80, clear at 10, clear at 5), now.plusMinutes(20)
        ) as Headline.Severe
        assertEquals(AlertEngine.SevereBucket.THUNDER, headline.bucket)
        assertTrue(headline.ongoing)
        assertFalse(headline.lasting)
        assertEquals(now.plusHours(3), headline.at)
    }

    @Test
    fun `a storm under way past the window says until at least where it ends`() {
        val headline = HeadlineEngine.headline(report(List(24) { storm at 90 }), now) as Headline.Severe
        assertTrue(headline.ongoing)
        assertTrue(headline.lasting)
        // The rows read to 02:00, twelve hours on; the last one ends at 03:00.
        assertEquals(now.plusHours(13), headline.at)
    }

    @Test
    fun `a possible storm under way stays possible, a real one in the run makes it one`() {
        val dryStorm = WeatherCondition(WmoCode.THUNDERSTORM_POSSIBLE.code)
        val possible = HeadlineEngine.headline(report(dryStorm at 30, dryStorm at 30, clear at 10), now) as Headline.Severe
        assertTrue(possible.ongoing)
        assertEquals(ConditionWord.THUNDERSTORM_POSSIBLE, possible.word)
        val real = HeadlineEngine.headline(report(dryStorm at 30, storm at 80, clear at 10), now) as Headline.Severe
        assertTrue(real.ongoing)
        assertNull(real.word)
    }

    @Test
    fun `a gale under way says its strongest gust and when it eases`() {
        val gusts = listOf(80.0, 85.0, 92.0, 40.0, 30.0)
        val windy = report(List(5) { clear at 5 }, gustKph = 80.0).let { r ->
            r.copy(hourly = r.hourly.mapIndexed { i, hour -> hour.copy(gustKph = gusts[i], windKph = 30.0) })
        }
        val headline = HeadlineEngine.headline(windy, now) as Headline.Severe
        assertEquals(AlertEngine.SevereBucket.WIND, headline.bucket)
        assertTrue(headline.ongoing)
        assertEquals(now.plusHours(3), headline.at)
        assertEquals(92.0, headline.gustKph!!, 0.001)
        assertNull(headline.then)
    }

    /** 14 dic 2026 (the review of PR #230): the gale's run ended at the first hour of another
     * bucket, and a storm hour with gusts of 95 read «Raffiche fino a 85 km/h, in calo verso le
     * 16:00». The run is the gusts', and the storm that takes it over is said as its arrival. */
    @Test
    fun `a gale a storm takes over keeps its gusts and says the storm's arrival`() {
        val gusts = listOf(80.0, 85.0, 95.0, 95.0, 30.0, 20.0)
        val skies = listOf(clear, clear, storm, storm, clear, clear)
        val front = report(skies.map { it at 80 }, gustKph = 80.0, currentCondition = clear).let { r ->
            r.copy(hourly = r.hourly.mapIndexed { i, hour -> hour.copy(gustKph = gusts[i], windKph = 30.0) })
        }
        val headline = HeadlineEngine.headline(front, now.plusMinutes(20)) as Headline.Severe
        assertEquals(AlertEngine.SevereBucket.WIND, headline.bucket)
        assertTrue(headline.ongoing)
        // The strongest gust of the whole run, the storm's hours included; it eases after them.
        assertEquals(95.0, headline.gustKph!!, 0.001)
        assertEquals(now.plusHours(4), headline.at)
        val next = headline.then!!
        assertEquals(AlertEngine.SevereBucket.THUNDER, next.bucket)
        assertEquals(now.plusHours(2), next.at)
        assertFalse(next.ongoing)
        // A storm with no gusts at the hour the gale ends: still its arrival, never «in calo».
        val calmStorm = front.copy(hourly = front.hourly.mapIndexed { i, hour -> if (i >= 2) hour.copy(gustKph = 30.0) else hour })
        val ended = HeadlineEngine.headline(calmStorm, now.plusMinutes(20)) as Headline.Severe
        assertEquals(85.0, ended.gustKph!!, 0.001)
        assertEquals(now.plusHours(2), ended.then!!.at)
    }

    /** 14 dic 2026: under a hazard the hero names, the one that takes its place is the arrival. */
    @Test
    fun `a storm that heavy snow follows says the snow's arrival, not the storm's end`() {
        val heavySnow = WeatherCondition(WmoCode.SNOW_HEAVY.code)
        val headline = HeadlineEngine.headline(
            report(storm at 90, storm at 90, heavySnow at 90, heavySnow at 90, clear at 5), now.plusMinutes(20)
        ) as Headline.Severe
        assertEquals(AlertEngine.SevereBucket.SNOW, headline.bucket)
        assertFalse(headline.ongoing)
        assertEquals(now.plusHours(2), headline.at)
    }

    /** 27 dic 2026: a rain the forecast did not have is said as the fact it is, with no end to it. */
    @Test
    fun `a rain only the radar has is said by the radar, unless this hour has it too`() {
        fun seen(report: WeatherReport) = report.copy(
            current = report.current.copy(
                condition = rain, radar = RadarReading(now.atZone(rome).toInstant(), RadarReading.Effect.RAIN)
            )
        )
        assertEquals(
            Headline.RadarRain(Headline.Falling.RAIN),
            HeadlineEngine.headline(seen(report(clear at 5, clear at 5, rain at 80)), now)
        )
        assertTrue(HeadlineEngine.headline(seen(report(rain at 80, rain at 80, clear at 5)), now) is Headline.WetNow)
        // A danger ahead still comes first.
        assertTrue(HeadlineEngine.headline(seen(report(clear at 5, storm at 90)), now) is Headline.Severe)
    }

    /** 31 dic 2026: the same rain with no radar is the other models', said as possible and never as seen. */
    @Test
    fun `a rain only the other models have is said as possible`() {
        fun voted(report: WeatherReport) = report.copy(
            current = report.current.copy(condition = rain, votedRain = RadarReading.Effect.RAIN)
        )
        assertEquals(
            Headline.VotedRain(Headline.Falling.RAIN),
            HeadlineEngine.headline(voted(report(clear at 5, clear at 5, rain at 80)), now)
        )
        // Its hour may have it too, by the same votes: still nobody's fact.
        assertEquals(Headline.VotedRain(Headline.Falling.RAIN), HeadlineEngine.headline(voted(report(rain at 80, rain at 80, clear at 5)), now))
        // The hour under way that only repeats the now is still a rain its forecast missed.
        val follows = voted(report(rain at 5, clear at 5, clear at 5)).let { r -> r.copy(hourly = listOf(r.hourly.first().copy(saidByNow = true)) + r.hourly.drop(1)) }
        assertEquals(Headline.VotedRain(Headline.Falling.RAIN), HeadlineEngine.headline(follows, now))
    }

    private fun usAlert(event: String, inHours: Long, zone: java.time.ZoneId = report(quiet()).zone()) = UsAlert(
        key = event, event = event, kind = UsAlertEngine.kindOf(event), hazard = UsHazard.of(event),
        onset = now.plusHours(inHours).atZone(zone).toInstant(), ends = now.plusHours(inHours + 6).atZone(zone).toInstant(),
        expires = now.plusHours(inHours + 6).atZone(zone).toInstant(), sent = now.atZone(zone).toInstant(),
        office = null, description = null, instruction = null
    )

    /** 27 dic 2026: the National Weather Service's stands on the rung of the Protezione Civile's. */
    @Test
    fun `a warning or a watch of today leads, an advisory only silences the dry spell`() {
        val stormy = report(clear at 5, storm at 90, clear at 10)
        fun said(vararg alerts: UsAlert, of: WeatherReport = stormy) = HeadlineEngine.headline(of, now, usAlerts = alerts.toList())
        val both = said(usAlert("High Wind Watch", 1), usAlert("Tornado Warning", 0)) as Headline.UsOfficial
        assertEquals(listOf("Tornado Warning"), both.alerts.map { it.event })
        assertTrue(both.today)
        assertTrue(said(usAlert("High Wind Watch", 24)) is Headline.Severe)
        assertFalse((said(usAlert("High Wind Watch", 24), of = report(quiet())) as Headline.UsOfficial).today)
        assertTrue(said(usAlert("High Wind Watch", 72), of = report(quiet())) !is Headline.UsOfficial)
        assertTrue(said(usAlert("Flood Advisory", 0), of = report(quiet())) !is Headline.UsOfficial)
        val zone = report(quiet()).zone()
        assertTrue(HeadlineEngine.wetWarningToday(null, null, now, zone, listOf(usAlert("Flood Advisory", 0))))
        assertFalse(HeadlineEngine.wetWarningToday(null, null, now, zone, listOf(usAlert("Dense Fog Advisory", 0))))
    }

    /** 13 dic 2026: tomorrow's warning came first and left today's storm unsaid. */
    @Test
    fun `tomorrow's orange waits for today's storm, today's region and today's orange do not`() {
        val tomorrowOrange = warnings(tomorrow = levels(thunderstorm = WarningLevel.ORANGE))
        val stormy = report(clear at 5, storm at 90, clear at 10)
        assertTrue(HeadlineEngine.headline(stormy, now, tomorrowOrange) is Headline.Severe)
        val quietDay = HeadlineEngine.headline(report(quiet()), now, tomorrowOrange) as Headline.Official
        assertFalse(quietDay.today)
        // The region's orange today comes before the place's of tomorrow.
        val regionToday = region(regional(WarningLevel.ORANGE))
        assertTrue(HeadlineEngine.headline(report(quiet()), now, tomorrowOrange, awareness = regionToday) is Headline.Awareness)
        // Today's orange is still step zero, over today's storm.
        val todayOrange = warnings(today = levels(thunderstorm = WarningLevel.ORANGE))
        assertTrue(HeadlineEngine.headline(stormy, now, todayOrange) is Headline.Official)
    }

    @Test
    fun `an empty report says nothing rather than inventing`() {
        assertNull(HeadlineEngine.headline(sampleWeatherReport().copy(hourly = emptyList()), now))
    }

    // ------------------------------------------- the quiet day's sentence (12 ott 2026)

    /** [days] daily rows from today, each a condition; hours from [hours], starting now. */
    private fun calmReport(hours: List<Hour>, vararg days: WeatherCondition) =
        report(hours).copy(
            daily = days.mapIndexed { i, condition ->
                com.callbackdev.chiaro.domain.model.DailyForecast(
                    now.toLocalDate().plusDays(i.toLong()), 24.0 + i, 14.0 + i, condition, 10, 5
                )
            }
        )

    /** A warm afternoon: 20° now, peaking at 23° three hours out, then cooling. */
    private val warmingDay = List(10) { i -> Hour(clear, 10, tempC = if (i == 3) 23.0 else 20.0) }

    @Test
    fun `the ladder still answers no on a quiet day, and calm answers the quiet day`() {
        val r = calmReport(warmingDay, clear, clear, clear, rain, clear, clear, clear)
        assertNull(HeadlineEngine.headline(r, now))
        val calm = HeadlineEngine.calm(r, now)!!
        val dry = calm.dry as Headline.Calm.Dry.Until
        assertEquals(now.toLocalDate().plusDays(3), dry.date)
        assertEquals(3, dry.daysAhead)
        assertEquals(Headline.Falling.RAIN, dry.falling)
        val peak = calm.warmth as Headline.Calm.Warmth.Peak
        assertEquals(now.plusHours(3), peak.at)
        assertEquals(23.0, peak.tempC, 0.0)
    }

    @Test
    fun `the peak is the first hour that prints the high`() {
        val hours = List(10) { i -> Hour(clear, 10, tempC = when (i) { 2 -> 22.7; 3 -> 22.9; else -> 20.0 }) }
        val peak = HeadlineEngine.calm(calmReport(hours, clear, clear), now)!!.warmth as Headline.Calm.Warmth.Peak
        assertEquals(now.plusHours(2), peak.at)
        assertEquals(22.7, peak.tempC, 0.0)
    }

    /** 13 dic 2026: the next rain is the next day whose label is rain, the icon its row wears; a
     * wet hour under a label that is a sky («qualche goccia» on its row) is no next rain, and no
     * day of «asciutto» either. Until then the hour alone said «Prossima pioggia domani». */
    @Test
    fun `a wet hour under a dry label is no next rain, and no dry spell either`() {
        // 36 hours from 14:00: tomorrow 20:00 drops a little, though tomorrow's label says clear.
        val hours = List(36) { i -> if (i == 30) rain at 30 else clear at 10 }
        val drops = HeadlineEngine.calm(calmReport(hours, clear, clear, clear, clear), now)
        assertNull(drops?.dry)
        // With the day after labelled rain, that day is the next rain.
        val rainy = HeadlineEngine.calm(calmReport(hours, clear, clear, rain, clear), now)!!
        assertEquals(2, (rainy.dry as Headline.Calm.Dry.Until).daysAhead)
    }

    /** 14 dic 2026 (the review of PR #230): an hour the umbrella is for under a label that stayed
     * a sky is the next rain, as the ladder says it from the day's peak. Until then the morning
     * said «Prossima pioggia venerdì» and the afternoon «Domani ombrello in serata». */
    @Test
    fun `an umbrella hour under a dry label is the next rain, as the ladder says it later`() {
        // Tomorrow 20:00 at 80%; the peak at 17:00 keeps the morning's sentence the quiet one.
        val hours = List(48) { i -> Hour(if (i == 30) rain else clear, if (i == 30) 80 else 10, tempC = if (i == 3) 23.0 else 20.0) }
        val r = calmReport(hours, clear, clear, rain, clear)
        assertNull(HeadlineEngine.headline(r, now))
        val dry = HeadlineEngine.calm(r, now)!!.dry as Headline.Calm.Dry.Until
        assertEquals(1, dry.daysAhead)
        assertEquals(Headline.Falling.RAIN, dry.falling)
        // Past the peak the ladder names the same hour.
        val evening = r.copy(hourly = r.hourly.drop(5))
        assertEquals(now.plusHours(30), (HeadlineEngine.headline(evening, now.plusHours(5)) as Headline.WetTomorrow).at)
    }

    /** 13 dic 2026: a yellow for rain or storms today, the Protezione Civile's or the region's, takes
     * no rung, and the quiet sentence does not say «asciutto» over its banner. */
    @Test
    fun `a yellow for today's rain silences the dry spell`() {
        val yellow = warnings(today = levels(thunderstorm = WarningLevel.YELLOW))
        val week = calmReport(warmingDay, clear, clear, clear, clear, clear, clear, clear)
        assertEquals(Headline.Calm.Dry.Days(7), HeadlineEngine.calm(week, now)!!.dry)
        assertNull(HeadlineEngine.calm(week, now, warnings = yellow)?.dry)
        val regionRain = region(regional(WarningLevel.YELLOW, AwarenessHazard.RAIN))
        assertNull(HeadlineEngine.calm(week, now, awareness = regionRain)?.dry)
        // A yellow for fog is no word on the rain.
        val regionFog = region(regional(WarningLevel.YELLOW, AwarenessHazard.FOG))
        assertEquals(Headline.Calm.Dry.Days(7), HeadlineEngine.calm(week, now, awareness = regionFog)!!.dry)
    }

    /** 13 dic 2026, measured: the spell is said only when no hour has a measurable amount, at
     * any chance; a trace at 10% is a drop. */
    @Test
    fun `a measurable amount at a low chance is no dry spell`() {
        val trace = calmReport(warmingDay, clear, clear, clear, clear, clear, clear, clear).let { r ->
            r.copy(hourly = r.hourly.mapIndexed { i, h -> if (i == 6) h.copy(precipMm = 0.2) else h })
        }
        assertNull(HeadlineEngine.calm(trace, now)?.dry)
    }

    @Test
    fun `no wet day in sight is the forecast's own length, and only from three days`() {
        val week = HeadlineEngine.calm(calmReport(warmingDay, clear, clear, clear, clear, clear, clear, clear), now)!!
        assertEquals(Headline.Calm.Dry.Days(7), week.dry)
        val short = HeadlineEngine.calm(calmReport(warmingDay, clear, clear), now)!!
        assertNull(short.dry)
    }

    @Test
    fun `a wet hour left today says nothing about a dry spell`() {
        // 20% and 0.2 mm is a wet hour to the state engine, and under every rung of the ladder.
        val hours = listOf(clear at 10, rain at 20, clear at 10)
        val calm = HeadlineEngine.calm(calmReport(hours, clear, clear, clear, clear), now)
        assertNull(calm?.dry)
    }

    @Test
    fun `snow names the next day as snow`() {
        val calm = HeadlineEngine.calm(calmReport(warmingDay, clear, clear, snow, clear), now)!!
        assertEquals(Headline.Falling.SNOW, (calm.dry as Headline.Calm.Dry.Until).falling)
    }

    @Test
    fun `past the peak, or with a peak no warmer than now, tomorrow's range is the warmth`() {
        val cooling = List(10) { i -> Hour(clear, 10, tempC = 20.0 - i) }
        val flat = List(10) { Hour(clear, 10, tempC = 20.0) }
        listOf(cooling, flat).forEach { hours ->
            val calm = HeadlineEngine.calm(calmReport(hours, clear, clear), now)!!
            assertEquals(Headline.Calm.Warmth.Tomorrow(lowC = 15.0, highC = 25.0), calm.warmth)
        }
    }

    /** From sunset the hero prints tomorrow's high under the sky's word (7 dic 2026, [Tonight]):
     * the quiet sentence does not say it again, and with no dry spell to name it says nothing. */
    @Test
    fun `with tomorrow on the hero's line, the quiet sentence leaves tomorrow's range out`() {
        val cooling = List(10) { i -> Hour(clear, 10, tempC = 20.0 - i) }
        val calm = HeadlineEngine.calm(calmReport(cooling, clear, clear, clear, clear), now, tomorrowShown = true)!!
        assertNull(calm.warmth)
        assertEquals(Headline.Calm.Dry.Days(4), calm.dry)
        assertNull(HeadlineEngine.calm(calmReport(cooling, clear, clear), now, tomorrowShown = true))
    }

    @Test
    fun `nothing true to say is still nothing`() {
        // One day of forecast, past its peak: no spell to name and no tomorrow.
        val cooling = List(5) { i -> Hour(clear, 10, tempC = 20.0 - i) }
        assertNull(HeadlineEngine.calm(calmReport(cooling, clear), now))
        assertNull(HeadlineEngine.calm(sampleWeatherReport().copy(hourly = emptyList()), now))
    }

    // ------------------------------------------- today against yesterday (13 ott 2026)

    @Test
    fun `three degrees from yesterday's high take the hour's place`() {
        // calmReport's today is 24.0 high.
        val warmer = HeadlineEngine.calm(calmReport(warmingDay, clear, clear), now, yesterdayHighC = 20.5)!!
        assertEquals(3.5, (warmer.warmth as Headline.Calm.Warmth.Peak).vsYesterdayC!!, 1e-9)
        val cooler = HeadlineEngine.calm(calmReport(warmingDay, clear, clear), now, yesterdayHighC = 28.0)!!
        assertEquals(-4.0, (cooler.warmth as Headline.Calm.Warmth.Peak).vsYesterdayC!!, 1e-9)
    }

    @Test
    fun `under three degrees, or with no yesterday, the hour stays`() {
        val close = HeadlineEngine.calm(calmReport(warmingDay, clear, clear), now, yesterdayHighC = 22.0)!!
        assertNull((close.warmth as Headline.Calm.Warmth.Peak).vsYesterdayC)
        val none = HeadlineEngine.calm(calmReport(warmingDay, clear, clear), now)!!
        assertNull((none.warmth as Headline.Calm.Warmth.Peak).vsYesterdayC)
    }

    // ------------------------------------------------------------ the wind (14.7, 27 Oct 2026)

    /** Trieste's bora of 23–25 Dec 2025 as Today reads it at [at], the place [elevationM] metres up. */
    private fun trieste(at: LocalDateTime, elevationM: Double? = WinterGales.Trieste.elevationM) =
        sampleWeatherReport().let { sample ->
            val hours = WinterGales.Trieste.hours().filter { !it.time.isBefore(at.withMinute(0)) }
            val first = hours.first()
            sample.copy(
                location = sample.location.copy(city = "Trieste", elevationM = elevationM),
                current = sample.current.copy(
                    condition = first.condition,
                    tempC = first.tempC,
                    wind = Wind(speedKph = first.windKph!!, degree = 65, gustKph = first.gustKph!!)
                ),
                hourly = hours
            )
        }

    @Test
    fun `a gale ahead leads the ladder, with the run's strongest gust`() {
        // The evening of the 23rd: rain at 73% from 19:00 would be the umbrella; the bora
        // reaches 70 km/h at midnight and outranks it, saying the 112 of the morning after.
        val evening = LocalDateTime.of(2025, 12, 23, 18, 0)
        val headline = HeadlineEngine.headline(trieste(evening), evening) as Headline.Severe
        assertEquals(AlertEngine.SevereBucket.WIND, headline.bucket)
        assertEquals(LocalDateTime.of(2025, 12, 24, 0, 0), headline.at)
        assertEquals(112.0, headline.gustKph!!, 0.001)
    }

    @Test
    fun `in the mountains the bar is higher, and the evening is the umbrella's`() {
        // At 16:00 the horizon ends at 04:00; at 1 700 m the first hour over 100 km/h is 05:00.
        val afternoon = LocalDateTime.of(2025, 12, 23, 16, 0)
        assertTrue(HeadlineEngine.headline(trieste(afternoon, elevationM = 1700.0), afternoon) is Headline.WetSoon)
        assertTrue(HeadlineEngine.headline(trieste(afternoon), afternoon) is Headline.Severe)
    }

    @Test
    fun `a storm's gust is the storm, not a second headline`() {
        val report = report(clear at 5, storm at 90, clear at 10).let { r ->
            r.copy(hourly = r.hourly.map { if (it.condition == storm) it.copy(gustKph = 95.0) else it })
        }
        val headline = HeadlineEngine.headline(report, now) as Headline.Severe
        assertEquals(AlertEngine.SevereBucket.THUNDER, headline.bucket)
        assertNull(headline.gustKph)
    }

    // ------------------------------------------------------------ the heat (14.6, 27 Oct 2026)

    /**
     * Rome, 30–31 July 2026 from the archive, as Today reads it at [at]: the hours from the
     * one under way, the hero's feels-like that hour's.
     */
    private fun rome(at: LocalDateTime, feelsLike: (HourlyForecast) -> Double? = { it.feelsLikeC }) =
        sampleWeatherReport().let { sample ->
            val hours = RomeHeatWave.hours()
                .filter { !it.time.isBefore(at.withMinute(0)) }
                .map { it.copy(feelsLikeC = feelsLike(it)) }
            sample.copy(
                current = sample.current.copy(
                    condition = hours.first().condition,
                    tempC = hours.first().tempC,
                    feelsLikeC = hours.first().feelsLikeC ?: hours.first().tempC
                ),
                hourly = hours
            )
        }

    private val romeMorning: LocalDateTime = LocalDateTime.of(2026, 7, 30, 7, 0)

    @Test
    fun `heat ahead says the day's peak and its hour`() {
        val heat = HeadlineEngine.headline(rome(romeMorning), romeMorning) as Headline.Heat
        assertEquals(false, heat.ongoing)
        assertEquals(41.3, heat.peakC!!, 0.001)
        assertEquals(LocalDateTime.of(2026, 7, 30, 13, 0), heat.peakAt)
        assertNull(heat.until)
    }

    @Test
    fun `heat under way says when it lets up, and the peak only while it is still to come`() {
        // 10:00, feels like 36.9: over the bar (35 °C since 26 dic 2026) until 20:00, the peak at 13:00 ahead.
        val ten = LocalDateTime.of(2026, 7, 30, 10, 0)
        val heat = HeadlineEngine.headline(rome(ten), ten) as Headline.Heat
        assertEquals(true, heat.ongoing)
        assertEquals(LocalDateTime.of(2026, 7, 30, 20, 0), heat.until)
        assertEquals(41.3, heat.peakC!!, 0.001)
        assertEquals(LocalDateTime.of(2026, 7, 30, 13, 0), heat.peakAt)
        // 15:00, feels like 37.7, every hour ahead cooler: no peak clause, the hour it lets up.
        val three = ten.withHour(15)
        val later = HeadlineEngine.headline(rome(three), three) as Headline.Heat
        assertEquals(true, later.ongoing)
        assertNull(later.peakAt)
        assertEquals(LocalDateTime.of(2026, 7, 30, 20, 0), later.until)
    }

    @Test
    fun `heat that does not let up within the day says so`() {
        // A night that does not cool: every hour of the next day over the bar.
        val ten = LocalDateTime.of(2026, 7, 30, 10, 0)
        val heat = HeadlineEngine.headline(rome(ten) { 36.0 }, ten) as Headline.Heat
        assertEquals(true, heat.ongoing)
        assertNull(heat.until)
        assertNull(heat.peakAt)
    }

    @Test
    fun `the ladder - the umbrella and the fog over the heat, the heat over the wind`() {
        val report = rome(romeMorning)
        val wet = report.copy(hourly = report.hourly.mapIndexed { i, h -> if (i == 2) h.copy(precipChancePct = 80, condition = rain) else h })
        assertTrue(HeadlineEngine.headline(wet, romeMorning) is Headline.WetSoon)
        val foggy = report.copy(hourly = report.hourly.mapIndexed { i, h -> if (i == 2) h.copy(condition = fog) else h })
        assertTrue(HeadlineEngine.headline(foggy, romeMorning) is Headline.Fog)
        val gusty = report.copy(current = report.current.copy(wind = Wind(speedKph = 25.0, degree = 310, gustKph = 65.0)))
        assertTrue(HeadlineEngine.headline(gusty, romeMorning) is Headline.Heat)
    }

    /** 26 dic 2026: the notification's bar, and no danger waits behind the heat. */
    @Test
    fun `under 35 the heat says nothing, and a storm tomorrow comes before it`() {
        assertNull(HeadlineEngine.headline(rome(romeMorning) { 34.0 }, romeMorning))
        val five = romeMorning.withHour(17)
        assertTrue(HeadlineEngine.headline(rome(five), five) is Headline.Heat)
        val stormy = rome(five).let { r ->
            r.copy(hourly = r.hourly.map { if (it.time.dayOfMonth == 31 && it.time.hour in 15..16) it.copy(condition = storm) else it })
        }
        val danger = HeadlineEngine.headline(stormy, five) as Headline.DangerAhead
        assertEquals(listOf(DayPart.AFTERNOON), danger.parts)
        assertTrue(danger.tomorrow)
        // In the morning the day is the day's: tomorrow waits for its peak.
        assertTrue(HeadlineEngine.headline(stormy.copy(hourly = rome(romeMorning).hourly.map {
            if (it.time.dayOfMonth == 31 && it.time.hour == 15) it.copy(condition = storm) else it
        }), romeMorning) is Headline.Heat)
    }

    // ------------------------------------------------ the danger past twelve hours (26 dic 2026)

    /** [quiet] hours from [now], 14:00, with [codes] at their distance in hours. */
    private fun withDanger(vararg codes: Pair<Int, Hour>, start: LocalDateTime = now) =
        report(quiet().toMutableList().also { hours -> codes.forEach { (i, hour) -> hours[i] = hour } }, start = start)

    @Test
    fun `tomorrow's danger is said as itself, not as an umbrella`() {
        // 26 hours on: 16:00 tomorrow, at 90%, which was «Domani ombrello nel pomeriggio».
        val headline = HeadlineEngine.headline(withDanger(26 to (storm at 90)), now) as Headline.DangerAhead
        assertEquals(AlertEngine.SevereBucket.THUNDER, headline.bucket)
        assertEquals(ConditionWord.THUNDERSTORM, headline.word)
        assertEquals(listOf(DayPart.AFTERNOON), headline.parts)
        // The heaviest from six on, with its own parts; the night's only when the day has none.
        val heavier = withDanger(14 to (WeatherCondition(65) at 80), 20 to (WeatherCondition(65) at 80), 29 to (storm at 30))
        assertEquals(listOf(DayPart.EVENING), (HeadlineEngine.headline(heavier, now) as Headline.DangerAhead).parts)
        val night = HeadlineEngine.headline(withDanger(14 to (storm at 30)), now) as Headline.DangerAhead
        assertTrue(night.tonight)
    }

    @Test
    fun `tomorrow's danger comes after tonight's fog and before tonight's frost`() {
        val foggy = withDanger(4 to (fog at 10), 26 to (storm at 90))
        assertTrue(HeadlineEngine.headline(foggy, now) is Headline.Fog)
        val frosty = withDanger(14 to Hour(clear, 10, tempC = -2.0), 26 to (WeatherCondition(75) at 90))
        assertEquals(AlertEngine.SevereBucket.SNOW, (HeadlineEngine.headline(frosty, now) as Headline.DangerAhead).bucket)
    }

    @Test
    fun `an evening storm read at breakfast is said by its part, over its own umbrella`() {
        val seven = now.withHour(7)
        // 21:00, fourteen hours on: past the severe step, and wet at 90%.
        val report = withDanger(14 to (storm at 90), start = seven)
        assertEquals(
            Headline.DangerAhead(AlertEngine.SevereBucket.THUNDER, ConditionWord.THUNDERSTORM, listOf(DayPart.EVENING), tomorrow = false),
            HeadlineEngine.headline(report, seven)
        )
        // An umbrella before it keeps the line.
        assertTrue(HeadlineEngine.headline(withDanger(3 to (rain at 90), 14 to (storm at 90), start = seven), seven) is Headline.WetSoon)
    }

    @Test
    fun `the next rain knows a storm day, a dry storm's too`() {
        fun next(code: Int): Headline.Calm.Dry.Until {
            val r = report(quiet())
            val days = (0..2).map { r.daily.first().copy(date = now.toLocalDate().plusDays(it.toLong()), condition = if (it == 2) WeatherCondition(code) else clear) }
            return HeadlineEngine.calm(r.copy(daily = days), now)!!.dry as Headline.Calm.Dry.Until
        }
        assertTrue(next(95).storm)
        assertTrue(next(WmoCode.THUNDERSTORM_POSSIBLE.code).storm)
        assertFalse(next(63).storm)
    }

    // ------------------------------------------------ a few drops (26 dic 2026)

    /** [report] with [mm] in the hours at their distance from its first. */
    private fun WeatherReport.amounts(vararg mm: Pair<Int, Double>) =
        copy(hourly = hourly.mapIndexed { i, h -> mm.toMap()[i]?.let { h.copy(precipMm = it) } ?: h })

    @Test
    fun `a few drops are said as such, under everything that says more`() {
        val hours = quiet().toMutableList().also { it[3] = rain at 80 }
        val drops = HeadlineEngine.headline(report(hours).amounts(3 to 0.2), now) as Headline.FewDrops
        assertEquals(now.plusHours(3), drops.at)
        // The umbrella later today is the one to say.
        val wetter = hours.toMutableList().also { it[7] = rain at 80 }
        assertEquals(now.plusHours(7), (HeadlineEngine.headline(report(wetter).amounts(3 to 0.2), now) as Headline.WetSoon).at)
        // A frost tonight, a fog on the way: before them.
        val frosty = hours.toMutableList().also { it[14] = Hour(clear, 10, tempC = -2.0) }
        assertTrue(HeadlineEngine.headline(report(frosty).amounts(3 to 0.2), now) is Headline.Frost)
        val foggy = hours.toMutableList().also { it[5] = fog at 10 }
        assertTrue(HeadlineEngine.headline(report(foggy).amounts(3 to 0.2), now) is Headline.Fog)
    }

    @Test
    fun `a few drops tomorrow are no umbrella tomorrow, and no return after a pause`() {
        val hours = quiet().toMutableList().also { it[25] = rain at 80 }
        val drops = HeadlineEngine.headline(report(hours).amounts(25 to 0.3), now) as Headline.FewDrops
        assertTrue(drops.tomorrow)
        assertFalse(drops.tonight)
        val raining = listOf(rain at 90, rain at 90, clear at 10, clear at 10, clear at 10, rain at 80) + quiet(20)
        assertNull((HeadlineEngine.headline(report(raining).amounts(5 to 0.2), now) as Headline.WetNow).returnsAt)
    }

    // ------------------------------------------------ a rain that comes back (26 dic 2026)

    @Test
    fun `a rain that stops and comes back today says its pause`() {
        val eight = now.withHour(8)
        val hours = List(2) { rain at 90 } + List(5) { clear at 10 } + List(3) { rain at 80 } + List(20) { clear at 10 }
        val headline = HeadlineEngine.headline(report(hours, start = eight), eight) as Headline.WetNow
        assertEquals(eight.withHour(10), headline.stopsAt)
        assertEquals(eight.withHour(15), headline.returnsAt)
        assertEquals(Headline.Falling.RAIN, headline.returnsAs)
        // Under the umbrella's bar it is not said to come back.
        val weak = List(2) { rain at 90 } + List(5) { clear at 10 } + List(3) { rain at 40 } + List(20) { clear at 10 }
        assertNull((HeadlineEngine.headline(report(weak, start = eight), eight) as Headline.WetNow).returnsAt)
    }

    @Test
    fun `one dry hour is no pause, and tomorrow's rain no return`() {
        val dip = listOf(rain at 90, rain at 90, clear at 40, rain at 80, rain at 80) + quiet(20)
        val headline = HeadlineEngine.headline(report(dip), now) as Headline.WetNow
        assertEquals(now.plusHours(5), headline.stopsAt)
        assertNull(headline.returnsAt)
        // 14:00, a stop at 16:00 and rain from 01:00: the night's, not the end of a pause.
        val dawn = List(2) { rain at 90 } + List(9) { clear at 10 } + List(3) { rain at 90 } + quiet(12)
        assertNull((HeadlineEngine.headline(report(dawn), now) as Headline.WetNow).returnsAt)
    }

    @Test
    fun `the umbrella says when it is needed again`() {
        val eight = now.withHour(8)
        val hours = listOf(clear at 10, rain at 80, clear at 10, clear at 10, clear at 10, rain at 80) + List(20) { clear at 10 }
        val headline = HeadlineEngine.headline(report(hours, start = eight), eight) as Headline.WetSoon
        assertEquals(eight.withHour(9), headline.at)
        assertEquals(eight.withHour(13), headline.returnsAt)
        // Snow in its place is the change to say.
        val turning = listOf(clear at 10, rain at 80, clear at 10, clear at 10, clear at 10, snow at 80) + List(20) { clear at 10 }
        val snowy = HeadlineEngine.headline(report(turning, start = eight), eight) as Headline.WetSoon
        assertEquals(Headline.Falling.SNOW, snowy.turnsTo)
        assertEquals(eight.withHour(13), snowy.turnsAt)
    }

    @Test
    fun `heat tomorrow is the last rung`() {
        // 23:00 on the 30th, feels like 31.8: nothing hot left today, the 31st peaks at 13:00.
        val night = LocalDateTime.of(2026, 7, 30, 23, 0)
        val tomorrow = HeadlineEngine.headline(rome(night), night) as Headline.HeatTomorrow
        assertEquals(41.0, tomorrow.peakC, 0.001)
        assertEquals(LocalDateTime.of(2026, 7, 31, 13, 0), tomorrow.peakAt)
        // Tomorrow's umbrella comes first.
        val wet = rome(night).let { r -> r.copy(hourly = r.hourly.map { if (it.time.hour == 9) it.copy(precipChancePct = 90, condition = rain) else it }) }
        assertTrue(HeadlineEngine.headline(wet, night) is Headline.WetTomorrow)
    }

    @Test
    fun `a row without a feels-like is never hot`() {
        // A cache from before the rows carried one: the day stays silent rather than hot.
        assertNull(HeadlineEngine.headline(rome(romeMorning) { null }, romeMorning))
    }

    // ------------------------------------------- the day's possible storm (17.5, 19 nov 2026)

    /**
     * Rome's hot 30 July at [at], with a shower in unstable air at 15:00 (1 mm at 40%, CAPE
     * 900 J/kg: under the umbrella's bar, so the umbrella does not speak) and the day's own
     * field [storm] — what the mapper read on the whole day.
     */
    private fun stormyRome(at: LocalDateTime, storm: List<DayPart>? = listOf(DayPart.AFTERNOON)) =
        rome(at).let { r ->
            val day = sampleWeatherReport().daily.first().copy(date = romeMorning.toLocalDate(), possibleStorm = storm)
            r.copy(
                hourly = r.hourly.map {
                    if (it.time == romeMorning.withHour(15)) {
                        it.copy(condition = WeatherCondition(61), precipMm = 1.0, precipChancePct = 40, capeJkg = 900.0)
                    } else {
                        it.copy(capeJkg = 50.0)
                    }
                },
                daily = listOf(day)
            )
        }

    @Test
    fun `a storm possible this afternoon comes after the umbrella and before the heat`() {
        assertEquals(
            Headline.StormPossible(listOf(DayPart.AFTERNOON)),
            HeadlineEngine.headline(stormyRome(romeMorning), romeMorning)
        )
        // An umbrella at 09:00 names the hour rain comes: it speaks first.
        val wet = stormyRome(romeMorning).let { r ->
            r.copy(hourly = r.hourly.map { if (it.time.hour == 9) it.copy(precipChancePct = 80, condition = rain) else it })
        }
        val morningUmbrella = HeadlineEngine.headline(wet, romeMorning) as Headline.WetSoon
        // The storm is the afternoon's: the morning's umbrella does not carry it.
        assertFalse(morningUmbrella.storm)
        // An umbrella in the afternoon carries it, in its second clause (13 dic 2026).
        val afternoon = stormyRome(romeMorning).let { r ->
            r.copy(hourly = r.hourly.map { if (it.time.hour == 14) it.copy(precipChancePct = 80, condition = rain) else it })
        }
        assertTrue((HeadlineEngine.headline(afternoon, romeMorning) as Headline.WetSoon).storm)
    }

    @Test
    fun `the hour under way still counts, an hour gone does not`() {
        // 15:30, in the unstable hour: still said. 16:00, past it: the afternoon has nothing
        // possible left, and the heat speaks.
        val halfPast = romeMorning.withHour(15).withMinute(30)
        assertTrue(HeadlineEngine.headline(stormyRome(halfPast), halfPast) is Headline.StormPossible)
        val four = romeMorning.withHour(16)
        assertTrue(HeadlineEngine.headline(stormyRome(four), four) is Headline.Heat)
    }

    @Test
    fun `a day with no CAPE says nothing, whatever its hours look like`() {
        assertTrue(HeadlineEngine.headline(stormyRome(romeMorning, storm = null), romeMorning) is Headline.Heat)
    }

    @Test
    fun `a storm that has passed does not silence the afternoon's possibility`() {
        // 23 nov 2026, the rest of the day (`PossibleStorm.ahead`): the day's field is empty
        // because the code spoke, in an hour already gone; the afternoon's unstable hour is
        // still ahead, and the hero says it, as the week's row does.
        assertEquals(
            Headline.StormPossible(listOf(DayPart.AFTERNOON)),
            HeadlineEngine.headline(stormyRome(romeMorning, storm = emptyList()), romeMorning)
        )
    }

    // ------------------------------------------------------------ the region's level (20.3)

    /** A level of the Aeronautica Militare over Lombardia, [startsIn] hours from [now] (14:00). */
    private fun regional(
        level: WarningLevel,
        hazard: AwarenessHazard = AwarenessHazard.WIND,
        startsIn: Long = -1,
        lastsHours: Long = 6
    ): HazardAwareness {
        val onset = now.plusHours(startsIn).atZone(report(quiet()).zone()).toInstant()
        return HazardAwareness(hazard, listOf(AwarenessWindow(level, onset, onset.plusSeconds(lastsHours * 3600))))
    }

    private fun region(vararg hazards: HazardAwareness) =
        PlaceAwareness("Lombardia", hazards.toList(), unread = false, sentAt = null)

    @Test
    fun `the region's orange leads a day the place's own forecast has nothing severe in`() {
        // An umbrella hour would otherwise be the sentence.
        val wet = report(clear at 5, rain at 80, clear at 10)
        val headline = HeadlineEngine.headline(
            wet, now, awareness = region(regional(WarningLevel.ORANGE))
        ) as Headline.Awareness
        assertEquals(WarningLevel.ORANGE, headline.level)
        assertEquals(listOf(AwarenessHazard.WIND), headline.hazards)
        assertEquals("Lombardia", headline.region)
        assertTrue(headline.today)
    }

    @Test
    fun `a yellow of the region never takes the sentence`() {
        val yellow = region(regional(WarningLevel.YELLOW, AwarenessHazard.FOG))
        assertNull(HeadlineEngine.headline(report(quiet()), now, awareness = yellow))
        assertTrue(HeadlineEngine.headline(report(clear at 5, rain at 80), now, awareness = yellow) is Headline.WetSoon)
    }

    /** The order of the three: the alert for the place's zone, the place's own severe hour,
     * then the level for the whole region. */
    @Test
    fun `the alert and the place's own severe hour both come before the region's level`() {
        val orange = region(regional(WarningLevel.ORANGE))
        val stormy = report(clear at 5, storm at 90, clear at 10)
        assertTrue(HeadlineEngine.headline(stormy, now, awareness = orange) is Headline.Severe)
        val alert = warnings(today = levels(thunderstorm = WarningLevel.ORANGE))
        assertTrue(HeadlineEngine.headline(report(quiet()), now, alert, awareness = orange) is Headline.Official)
        // A yellow alert is no sentence, and leaves the region's orange its place.
        val yellowAlert = warnings(today = levels(hydraulic = WarningLevel.YELLOW))
        assertTrue(HeadlineEngine.headline(report(quiet()), now, yellowAlert, awareness = orange) is Headline.Awareness)
    }

    @Test
    fun `today before tomorrow, only the phenomena at the peak, and never a day it has no word for`() {
        val both = region(
            regional(WarningLevel.RED, AwarenessHazard.WIND, startsIn = 3),
            regional(WarningLevel.RED, AwarenessHazard.SNOW_ICE, startsIn = 20),
            regional(WarningLevel.YELLOW, AwarenessHazard.FOG)
        )
        val today = HeadlineEngine.headline(report(quiet()), now, awareness = both) as Headline.Awareness
        assertTrue(today.today)
        assertEquals(listOf(AwarenessHazard.WIND), today.hazards)

        val later = region(regional(WarningLevel.ORANGE, startsIn = 20))
        val tomorrow = HeadlineEngine.headline(report(quiet()), now, awareness = later) as Headline.Awareness
        assertFalse(tomorrow.today)

        // Starting the day after tomorrow: the row says it, the sentence has no word for it.
        val far = region(regional(WarningLevel.ORANGE, startsIn = 40))
        assertNull(HeadlineEngine.headline(report(quiet()), now, awareness = far))
    }

    @Test
    fun `a level that started yesterday and is still on is today's`() {
        val since = region(regional(WarningLevel.ORANGE, startsIn = -20, lastsHours = 30))
        assertTrue((HeadlineEngine.headline(report(quiet()), now, awareness = since) as Headline.Awareness).today)
    }
}
