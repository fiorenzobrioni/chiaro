package com.callbackdev.chiaro.ui.today

import com.callbackdev.chiaro.domain.DayPart
import com.callbackdev.chiaro.domain.model.City
import com.callbackdev.chiaro.domain.model.Coordinates
import com.callbackdev.chiaro.domain.model.DailyForecast
import com.callbackdev.chiaro.domain.model.HourlyForecast
import com.callbackdev.chiaro.domain.model.WeatherCondition
import com.callbackdev.chiaro.domain.sample.sampleWeatherReport
import com.callbackdev.chiaro.domain.warnings.PlaceWarnings
import com.callbackdev.chiaro.domain.warnings.WarningHazard
import com.callbackdev.chiaro.domain.warnings.WarningLevel
import com.callbackdev.chiaro.domain.warnings.WarningZone
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TodayStateBuilderTest {

    private val zone = ZoneId.of("Europe/Rome")
    private val milan = City(
        id = 1L, name = "Milano", region = "Lombardia", country = "Italia",
        coordinates = Coordinates(45.4643, 9.1895), timezone = "Europe/Rome"
    )
    private val date: LocalDate = LocalDate.of(2026, 9, 2)
    private val clear = WeatherCondition(0)

    private fun report(fetchedAt: LocalDateTime, hours: Int = 48) =
        sampleWeatherReport().copy(
            location = sampleWeatherReport().location.copy(
                city = "Milano",
                coordinates = milan.coordinates,
                timezone = "Europe/Rome",
                localTime = fetchedAt
            ),
            hourly = (0 until hours).map {
                HourlyForecast(
                    time = fetchedAt.withMinute(0).plusHours(it.toLong()),
                    at = fetchedAt.withMinute(0).plusHours(it.toLong()).atZone(zone).toInstant(),
                    tempC = 20.0,
                    condition = clear,
                    precipChancePct = 10,
                    cloudCoverPct = 20
                )
            },
            daily = (0 until 7).map {
                DailyForecast(date.plusDays(it.toLong()), 24.0, 14.0, clear, 10, 5)
            },
            systemInfo = sampleWeatherReport().systemInfo.copy(
                lastSync = fetchedAt.atZone(zone).toInstant()
            )
        )

    // -------------------------------------------------- the official warning (Fase 11)

    private fun warnings(level: WarningLevel) = PlaceWarnings(
        zone = WarningZone("Lomb-09", "Nodo Idraulico di Milano", "Lombardia"),
        bulletinId = "DPC_BULLETIN_2026_09_02_1",
        issuedAt = date.atTime(15, 46),
        days = listOf(
            PlaceWarnings.DayWarnings(
                date,
                mapOf(
                    WarningHazard.HYDRAULIC to WarningLevel.NONE,
                    WarningHazard.HYDROGEOLOGICAL to WarningLevel.NONE,
                    WarningHazard.THUNDERSTORM to level
                )
            )
        ),
        note = null
    )

    private fun content(warnings: PlaceWarnings?): TodayUiState.Content {
        val fetched = LocalDateTime.of(2026, 9, 2, 12, 0)
        val now = LocalDateTime.of(2026, 9, 2, 12, 30).atZone(zone).toInstant()
        return TodayStateBuilder.build(milan, report(fetched), now, 60, false, null, warnings)
            as TodayUiState.Content
    }

    /** A green bulletin is an answer in Avvisi and NOTHING on this screen: no banner,
     * no sentence, no card with a dash in it (DESIGN §1.1). */
    @Test
    fun `a bulletin with nothing above NONE draws no banner and no sentence`() {
        val built = content(warnings(WarningLevel.NONE))
        assertEquals(null, built.warnings)
        assertTrue(built.headline !is Headline.Official)
    }

    @Test
    fun `a yellow warning reaches the banner and not the sentence`() {
        val built = content(warnings(WarningLevel.YELLOW))
        assertEquals(WarningLevel.YELLOW, built.warnings?.maxLevel)
        assertTrue(built.headline !is Headline.Official)
    }

    @Test
    fun `an orange warning reaches both`() {
        val built = content(warnings(WarningLevel.ORANGE))
        assertEquals(WarningLevel.ORANGE, built.warnings?.maxLevel)
        assertEquals(WarningLevel.ORANGE, (built.headline as Headline.Official).level)
    }

    @Test
    fun `no bulletin at all leaves the screen exactly as it was`() {
        assertEquals(null, content(null).warnings)
    }

    /** The morning's ground frost on the week (Fase 19.3, 2 dic 2026): tomorrow's row only, where
     * the rule is measured; the day after, the same frosty night says nothing. */
    @Test
    fun `the frost is said on tomorrow's row and on no other`() {
        val fetched = LocalDateTime.of(2026, 9, 2, 12, 0)
        val cold = report(fetched, hours = 72).let { r ->
            r.copy(hourly = r.hourly.map { it.copy(tempC = 2.0, cloudCoverPct = 0, windKph = 4.0) })
        }
        val now = LocalDateTime.of(2026, 9, 2, 12, 30).atZone(zone).toInstant()
        val content = TodayStateBuilder.build(milan, cold, now, 60, false, null) as TodayUiState.Content
        val frosty = content.week.filter { it.frost }.map { it.forecast.date }
        assertEquals(listOf(date.plusDays(1)), frosty)
        // A ground frost under an air at +2°: «brina», not the air's frost.
        assertFalse(content.week.any { it.freeze })
        // The same night with its air at −1° (12 dic 2026): «gelo al mattino» on that row only.
        val colder = cold.copy(hourly = cold.hourly.map { it.copy(tempC = -1.0) })
        val freezing = TodayStateBuilder.build(milan, colder, now, 60, false, null) as TodayUiState.Content
        assertEquals(listOf(date.plusDays(1)), freezing.week.filter { it.freeze }.map { it.forecast.date })
        assertEquals(
            listOf(date.plusDays(1)),
            freezing.week.filter { it.frost && it.freeze }.map { it.forecast.date }
        )
    }

    @Test
    fun `a fresh report builds content with the strip starting at the next full hour`() {
        val fetched = LocalDateTime.of(2026, 9, 2, 12, 0)
        val now = LocalDateTime.of(2026, 9, 2, 12, 30).atZone(zone).toInstant()
        val state = TodayStateBuilder.build(milan, report(fetched), now, 60, false, null)
        val content = state as TodayUiState.Content
        assertEquals(TodayStateBuilder.STRIP_HOURS, content.strip.size)
        assertEquals(
            LocalDateTime.of(2026, 9, 2, 13, 0),
            content.strip.first().hour.time
        )
        assertTrue("noon is not night", !content.night)
        assertTrue("fresh data is not stale", !content.isStale)
        assertTrue("a clear day has sun events left at 12:30", content.timeline.isNotEmpty())
        assertEquals(7, content.week.size)
    }

    @Test
    fun `three quiet hours later the same report is content, aged and trimmed`() {
        val fetched = LocalDateTime.of(2026, 9, 2, 9, 0)
        val now = LocalDateTime.of(2026, 9, 2, 12, 10).atZone(zone).toInstant()
        val content =
            TodayStateBuilder.build(milan, report(fetched), now, 60, false, null) as TodayUiState.Content
        // hours 9, 10 and 11 have already happened and must not be in the report
        assertEquals(LocalDateTime.of(2026, 9, 2, 12, 0), content.report.hourly.first().time)
        assertTrue("3h > 2×60min: stale", content.isStale)
    }

    @Test
    fun `a report past its horizon is empty, not a lie about last week`() {
        val fetched = LocalDateTime.of(2026, 8, 24, 9, 0)
        val now = LocalDateTime.of(2026, 9, 2, 12, 0).atZone(zone).toInstant()
        val state = TodayStateBuilder.build(
            milan, report(fetched, hours = 24), now, 60, false, null
        )
        assertTrue(state is TodayUiState.Empty)
    }

    @Test
    fun `the timeline is only what is still ahead today`() {
        val fetched = LocalDateTime.of(2026, 9, 2, 12, 0)
        val now = LocalDateTime.of(2026, 9, 2, 23, 30).atZone(zone).toInstant()
        val content =
            TodayStateBuilder.build(milan, report(fetched), now, 60, false, null) as TodayUiState.Content
        val lateEvening = LocalDateTime.of(2026, 9, 2, 23, 30)
        content.timeline.forEach {
            assertTrue("${it.kind} at ${it.at} is not ahead", it.at.isAfter(lateEvening))
            assertEquals(date, it.at.toLocalDate())
        }
    }

    /** The arc widget's window (9 set 2026): the same rule, cut a day later, and the
     * timeline is exactly its first day. */
    @Test
    fun `the agenda reaches past midnight and the timeline is its first day`() {
        val fetched = LocalDateTime.of(2026, 9, 2, 12, 0)
        val nowLocal = LocalDateTime.of(2026, 9, 2, 21, 0)
        val report = report(fetched)
        val agenda = TodayStateBuilder.agenda(report, zone, nowLocal, nowLocal.plusHours(24))
        assertTrue(
            "tomorrow's sunrise is in the next twenty-four hours",
            agenda.any { it.kind == TimelineKind.SUNRISE && it.at.toLocalDate() == date.plusDays(1) }
        )
        assertTrue(agenda.all { it.at.isAfter(nowLocal) && !it.at.isAfter(nowLocal.plusHours(24)) })
        assertEquals(agenda.sortedBy { it.at }, agenda)
        val content = TodayStateBuilder.build(
            milan, report, nowLocal.atZone(zone).toInstant(), 60, false, null
        ) as TodayUiState.Content
        // Today's timeline is the agenda's first day without the moon, which stays on the
        // Sky tab and in the window widget's rows (13 ott 2026), and without the sunset the
        // golden hour now ends on (15 ott 2026); its rows carry their verdicts.
        val golden = agenda.firstOrNull { it.kind == TimelineKind.GOLDEN_EVENING }
        assertEquals(
            agenda.filter {
                it.at.toLocalDate() == date &&
                    it.kind != TimelineKind.MOONRISE && it.kind != TimelineKind.MOONSET &&
                    !(it.kind == TimelineKind.SUNSET && golden != null && it.at == golden.until)
            }.map { it.at to it.kind },
            content.timeline.map { it.at to it.kind }
        )
    }

    // ------------------------------------------- the ribbon's sky (DESIGN §4, 12 ott 2026)

    /** The report keeps no hour before the one we are in, so both of today's ribbons, the
     * canvas' and the row's, start their sky there, and every later day has its whole day
     * closed by the next midnight. */
    @Test
    fun `today's sky starts at the hour we are in and later days are whole`() {
        val built = content(null)
        assertEquals(12 / 24f, built.sky.hours.first().at, 1e-6f)
        assertEquals(12 / 24f, built.week.first().sky.first().at, 1e-6f)
        val tomorrow = built.week[1].sky
        assertEquals(0f, tomorrow.first().at, 0f)
        assertEquals(1f, tomorrow.last().at, 0f)
    }

    /** The evening's golden and blue hours are spans (review of 12 ott 2026): the golden
     * hour ends at the sunset the agenda lists, the blue hour after it begins. */
    /** 26 dic 2026: once what is left of today is dark, today's row draws its night; no other row does. */
    @Test
    fun `today's row draws the night once only the night is left`() {
        fun week(hour: Int): List<WeekDay> {
            val at = date.atTime(hour, 10)
            return (TodayStateBuilder.build(milan, report(at), at.atZone(zone).toInstant(), 60, false, null) as TodayUiState.Content).week
        }
        assertFalse(week(12).first().night)
        val late = week(21)
        assertTrue(late.first().night)
        assertTrue(late.drop(1).none { it.night })
        // After midnight the day is ahead: its morning is what the row reads.
        assertFalse(week(2).first().night)
    }

    /** 26 dic 2026: a rain of the small hours is not the chance beside a sun. */
    @Test
    fun `a row's chance is of the hours its icon reads`() {
        val at = date.atTime(12, 10)
        val wetNight = report(at).let { r ->
            r.copy(hourly = r.hourly.map { if (it.time.toLocalDate() == date.plusDays(1) && it.time.hour == 3) it.copy(precipChancePct = 90) else it })
        }
        val tomorrow = (TodayStateBuilder.build(milan, wetNight, at.atZone(zone).toInstant(), 60, false, null) as TodayUiState.Content).week[1]
        assertEquals(10, tomorrow.chancePct)
    }

    /** 27 dic 2026: the model's wet hour has a vote today and tomorrow, and none from the third day. */
    @Test
    fun `a wet hour lifts the chance of today and tomorrow alone`() {
        val at = date.atTime(12, 10)
        val wet = report(at, hours = 72).let { r ->
            r.copy(hourly = r.hourly.map { if (it.time.hour == 15) it.copy(precipMm = 0.4, precipChancePct = 30) else it })
        }
        val week = (TodayStateBuilder.build(milan, wet, at.atZone(zone).toInstant(), 60, false, null) as TodayUiState.Content).week
        assertEquals(listOf(65, 65, 30), week.take(3).map { it.chancePct })
    }

    @Test
    fun `the evening hours carry where they end`() {
        val nowLocal = LocalDateTime.of(2026, 9, 2, 12, 30)
        val agenda = TodayStateBuilder.agenda(report(LocalDateTime.of(2026, 9, 2, 12, 0)), zone, nowLocal, date.atTime(23, 59))
        val golden = agenda.single { it.kind == TimelineKind.GOLDEN_EVENING }
        val sunset = agenda.single { it.kind == TimelineKind.SUNSET }
        val blue = agenda.single { it.kind == TimelineKind.BLUE_EVENING }
        assertEquals(sunset.at, golden.until)
        assertTrue(blue.until!!.isAfter(blue.at))
        assertEquals(null, sunset.until)
    }

    // ---------------------------------------------- the day's verdicts and rules (15 ott 2026)

    /** «Ora d'oro, until 19:15» over «Tramonto 19:15» said one time twice: the sunset the
     * golden hour ends on is folded into it; the widget's agenda keeps both. */
    @Test
    fun `the sunset folds into the golden hour that ends on it`() {
        val timeline = content(null).timeline
        val golden = timeline.single { it.kind == TimelineKind.GOLDEN_EVENING }
        assertTrue(timeline.none { it.kind == TimelineKind.SUNSET && it.at == golden.until })
    }

    /** Once the golden hour has begun its row is gone, and the sunset keeps its own. */
    @Test
    fun `inside the golden hour the sunset is a row again`() {
        val fetched = LocalDateTime.of(2026, 9, 2, 12, 0)
        val agenda = TodayStateBuilder.agenda(report(fetched), zone, LocalDateTime.of(2026, 9, 2, 12, 30), date.atTime(23, 59))
        val golden = agenda.single { it.kind == TimelineKind.GOLDEN_EVENING }
        val inside = golden.at.plusMinutes(5)
        val timeline = (TodayStateBuilder.build(
            milan, report(fetched), inside.atZone(zone).toInstant(), 60, false, null
        ) as TodayUiState.Content).timeline
        assertTrue(timeline.any { it.kind == TimelineKind.SUNSET })
    }

    /** «Will the sky allow it» on Today is the Sky tab's answer: the same engine on the same
     * hours over the job's own window. A sky of 20% cloud and 10% rain is a clear golden hour. */
    @Test
    fun `a sight carries the Sky's verdict and a weather turn carries none`() {
        val timeline = content(null).timeline
        val golden = timeline.single { it.kind == TimelineKind.GOLDEN_EVENING }
        assertEquals(com.callbackdev.chiaro.domain.sky.SkyVerdictKind.PASS, golden.verdict?.kind)
        assertEquals(20, golden.verdict?.cloudPct)
        assertTrue(timeline.filter { it.kind.skyJob == null }.all { it.verdict == null })
    }

    /** Stale data does not get to hold an opinion, here as on the Sky tab. */
    @Test
    fun `a report too old to trust judges nothing`() {
        val fetched = LocalDateTime.of(2026, 9, 2, 9, 0)
        val now = LocalDateTime.of(2026, 9, 2, 12, 30).atZone(zone).toInstant()
        // Polled every hour: stale after two, and this one is three and a half.
        val timeline = (TodayStateBuilder.build(milan, report(fetched), now, 60, false, null)
            as TodayUiState.Content).timeline
        val golden = timeline.single { it.kind == TimelineKind.GOLDEN_EVENING }
        assertEquals(com.callbackdev.chiaro.domain.sky.SkyVerdictKind.UNKNOWN, golden.verdict?.kind)
    }

    private fun rule(
        id: Long,
        variable: String,
        op: com.callbackdev.chiaro.domain.rules.RuleOp,
        threshold: Double,
        window: com.callbackdev.chiaro.domain.rules.RuleWindow = com.callbackdev.chiaro.domain.rules.RuleWindow.Always,
        enabled: Boolean = true
    ) = com.callbackdev.chiaro.domain.rules.NotificationRule(
        id = id,
        name = "rule $id",
        enabled = enabled,
        conditions = listOf(com.callbackdev.chiaro.domain.rules.RuleCondition(variable, op, threshold)),
        message = "msg {trigger.value}",
        window = window
    )

    private fun timelineWith(vararg rules: com.callbackdev.chiaro.domain.rules.NotificationRule): List<TimelineItem> {
        val fetched = LocalDateTime.of(2026, 9, 2, 12, 0)
        val now = LocalDateTime.of(2026, 9, 2, 12, 30).atZone(zone).toInstant()
        return (TodayStateBuilder.build(
            milan, report(fetched), now, 60, false, null, rules = rules.toList()
        ) as TodayUiState.Content).timeline
    }

    /** A rule about this moment holds now, and stands before every moment still ahead. */
    @Test
    fun `a rule that holds now is the first row, at now`() {
        val timeline = timelineWith(rule(1, "current.temp_c", com.callbackdev.chiaro.domain.rules.RuleOp.GT, 15.0))
        val first = timeline.first()
        assertEquals(TimelineKind.ALERT, first.kind)
        assertTrue(first.now)
        assertEquals(1L, first.rule?.rule?.id)
    }

    /** A rule whose hours open later today is a row at the hour it would speak. */
    @Test
    fun `a rule outside its hours is a row when they open`() {
        val evening = com.callbackdev.chiaro.domain.rules.RuleWindow(
            com.callbackdev.chiaro.domain.rules.RuleWindowKind.HOURS,
            listOf(com.callbackdev.chiaro.domain.rules.RuleBand(17 * 60, 19 * 60))
        )
        val row = timelineWith(rule(2, "current.temp_c", com.callbackdev.chiaro.domain.rules.RuleOp.GT, 15.0, evening))
            .single { it.kind == TimelineKind.ALERT }
        assertEquals(LocalDateTime.of(2026, 9, 2, 17, 0), row.at)
        assertTrue(!row.now)
    }

    /** The rules bound to a place are rows of that place's day only (15.12, 29 Oct 2026): a
     * rule bound to Bormio holds on Bormio's forecast, and Milano's page is not where it is
     * read. Bound to the page's own place, it is a row like one that follows the active place. */
    @Test
    fun `a rule bound to another place is no row of this one's day`() {
        val holds = rule(6, "current.temp_c", com.callbackdev.chiaro.domain.rules.RuleOp.GT, 15.0)
        val timeline = timelineWith(
            holds,
            holds.copy(id = 7, place = com.callbackdev.chiaro.domain.rules.RulePlace(milan.id, milan.name)),
            holds.copy(id = 8, place = com.callbackdev.chiaro.domain.rules.RulePlace(3181554, "Bormio"))
        )
        assertEquals(
            listOf(6L, 7L),
            timeline.filter { it.kind == TimelineKind.ALERT }.map { it.rule?.rule?.id }
        )
    }

    /** No row for a rule that does not hold, one that is off, or one whose hours are over. */
    @Test
    fun `a rule that does not hold, is off, or is done for the day is no row`() {
        val morning = com.callbackdev.chiaro.domain.rules.RuleWindow(
            com.callbackdev.chiaro.domain.rules.RuleWindowKind.HOURS,
            listOf(com.callbackdev.chiaro.domain.rules.RuleBand(7 * 60, 9 * 60))
        )
        val timeline = timelineWith(
            rule(3, "current.temp_c", com.callbackdev.chiaro.domain.rules.RuleOp.LT, 0.0),
            rule(4, "current.temp_c", com.callbackdev.chiaro.domain.rules.RuleOp.GT, 15.0, enabled = false),
            rule(5, "current.temp_c", com.callbackdev.chiaro.domain.rules.RuleOp.GT, 15.0, morning)
        )
        assertTrue(timeline.none { it.kind == TimelineKind.ALERT })
    }

    // ----------------------------------------------- yesterday off the history (13 ott 2026)

    private fun commit(at: LocalDateTime, high: String?) =
        at.atZone(zone).toInstant() to (high?.let { mapOf("2026-09-01.high_c" to it) } ?: emptyMap())

    private fun yesterdayHigh(vararg commits: Pair<java.time.Instant, Map<String, String>>) =
        TodayStateBuilder.yesterdayHigh(commits.toList(), { it.first }, { it.second }, date, zone)

    @Test
    fun `yesterday's high is the newest of yesterday's commits`() {
        assertEquals(
            24.5,
            yesterdayHigh(
                commit(LocalDateTime.of(2026, 9, 1, 8, 0), "26.0"),
                commit(LocalDateTime.of(2026, 9, 1, 22, 0), "24.5"),
                // Today's commits are not yesterday's, whatever they say about it.
                commit(LocalDateTime.of(2026, 9, 2, 9, 0), "30.0")
            )!!,
            0.0
        )
    }

    @Test
    fun `no commit of yesterday's, or none with its high, is no yesterday`() {
        assertEquals(null, yesterdayHigh(commit(LocalDateTime.of(2026, 9, 2, 9, 0), "30.0")))
        assertEquals(null, yesterdayHigh(commit(LocalDateTime.of(2026, 9, 1, 22, 0), null)))
        assertEquals(null, yesterdayHigh())
    }

    @Test
    fun `Today's agenda has no moon`() {
        assertTrue(content(null).timeline.none {
            it.kind == TimelineKind.MOONRISE || it.kind == TimelineKind.MOONSET
        })
    }

    // -------------------------------------------------- the next two hours (17 ott 2026)

    private fun withQuarters(vararg mm: Double, readQuarters: Boolean = true): TodayUiState.Content {
        val fetched = LocalDateTime.of(2026, 9, 2, 12, 0)
        val now = LocalDateTime.of(2026, 9, 2, 12, 5).atZone(zone).toInstant()
        val wet = report(fetched).let { r ->
            r.copy(
                // The ensemble backs the hours, so a measurable quarter is a wet one.
                hourly = r.hourly.map { it.copy(precipChancePct = 70) },
                nowcast = com.callbackdev.chiaro.domain.model.Nowcast(
                    mm.mapIndexed { i, v ->
                        com.callbackdev.chiaro.domain.model.QuarterHour(
                            fetched.atZone(zone).toInstant().plusSeconds(900L * i), v, 0.0
                        )
                    }
                )
            )
        }
        return TodayStateBuilder.build(milan, wet, now, 60, false, null, readQuarters = readQuarters)
            as TodayUiState.Content
    }

    @Test
    fun `rain in the quarters ahead is the section and the sentence`() {
        val content = withQuarters(0.0, 0.0, 0.3, 0.3, *DoubleArray(12))
        assertTrue(content.nowcast?.wet == true)
        assertTrue(content.headline is Headline.NextRain)
    }

    @Test
    fun `a dry window draws no section`() {
        val content = withQuarters(*DoubleArray(16))
        assertEquals(null, content.nowcast)
        assertTrue(content.headline !is Headline.NextRain)
    }

    @Test
    fun `the widgets' state reads no quarters, and keeps the hourly sentence`() {
        // A home-screen card is repainted once a sync: «in about 45 minutes» would outlive
        // its truth there (seen on a device, 17 ott 2026).
        val content = withQuarters(0.0, 0.0, 0.3, 0.3, *DoubleArray(12), readQuarters = false)
        assertEquals(null, content.nowcast)
        assertTrue(content.headline !is Headline.NextRain)
    }

    // ------------------------------------- the Aeronautica's level on the widgets (20.4)

    private fun awareness(level: WarningLevel) = com.callbackdev.chiaro.domain.warnings.PlaceAwareness(
        region = "Lombardia",
        hazards = listOf(
            com.callbackdev.chiaro.domain.warnings.HazardAwareness(
                com.callbackdev.chiaro.domain.warnings.AwarenessHazard.WIND,
                listOf(
                    com.callbackdev.chiaro.domain.warnings.AwarenessWindow(
                        level,
                        LocalDateTime.of(2026, 9, 2, 6, 0).atZone(zone).toInstant(),
                        LocalDateTime.of(2026, 9, 2, 23, 59).atZone(zone).toInstant()
                    )
                )
            )
        ),
        unread = false,
        sentAt = null
    )

    /** The state a card builds: no quarters, the store's bulletin and the store's level. */
    private fun widgetState(level: WarningLevel, warnings: PlaceWarnings? = null): TodayUiState.Content {
        val fetched = LocalDateTime.of(2026, 9, 2, 12, 0)
        val now = LocalDateTime.of(2026, 9, 2, 12, 30).atZone(zone).toInstant()
        return TodayStateBuilder.build(
            milan, report(fetched), now, 60, false, null, warnings,
            readQuarters = false, awareness = awareness(level)
        ) as TodayUiState.Content
    }

    /** The widgets say what Today says (the committente, 4 dic 2026): an orange is the
     * card's sentence, a yellow never is, and the place's own alert still comes first. */
    @Test
    fun `the widgets' state carries the region's orange into the sentence, never its yellow`() {
        val orange = widgetState(WarningLevel.ORANGE).headline as Headline.Awareness
        assertEquals("Lombardia", orange.region)
        assertEquals(WarningLevel.ORANGE, orange.level)
        assertTrue(widgetState(WarningLevel.YELLOW).headline !is Headline.Awareness)
        assertTrue(widgetState(WarningLevel.RED, warnings(WarningLevel.ORANGE)).headline is Headline.Official)
    }

    // ------------------------------------------------ the day's possible storm (17.5)

    @Test
    fun `today's row carries the storm still ahead, the other days their own field`() {
        // Noon on 2 Sep: today's unstable wet hour is at 15:00, tomorrow's field is the evening.
        val fetched = LocalDateTime.of(2026, 9, 2, 12, 0)
        val base = report(fetched)
        val stormy = base.copy(
            hourly = base.hourly.map {
                if (it.time == date.atTime(15, 0)) {
                    it.copy(condition = WeatherCondition(61), precipMm = 1.0, precipChancePct = 40, capeJkg = 900.0)
                } else {
                    it.copy(precipMm = 0.0, capeJkg = 50.0)
                }
            },
            daily = base.daily.mapIndexed { i, day ->
                when (i) {
                    0 -> day.copy(possibleStorm = listOf(DayPart.MORNING, DayPart.AFTERNOON))
                    1 -> day.copy(possibleStorm = listOf(DayPart.EVENING))
                    else -> day
                }
            }
        )
        val content = TodayStateBuilder.build(
            milan, stormy, LocalDateTime.of(2026, 9, 2, 12, 30).atZone(zone).toInstant(), 60, false, null
        ) as TodayUiState.Content
        // Today's morning is over: only the afternoon's hour is ahead.
        assertEquals(listOf(DayPart.AFTERNOON), content.week[0].storm)
        assertEquals(listOf(DayPart.EVENING), content.week[1].storm)
        assertEquals(emptyList<DayPart>(), content.week[2].storm)
        // And the hero's sentence says it.
        assertEquals(Headline.StormPossible(listOf(DayPart.AFTERNOON)), content.headline)
    }
}
