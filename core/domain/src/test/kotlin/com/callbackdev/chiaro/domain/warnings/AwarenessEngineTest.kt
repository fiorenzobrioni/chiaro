package com.callbackdev.chiaro.domain.warnings

import java.time.Duration
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The reading of the awareness feed, on the shapes the Aeronautica's CAP had on 3 dic 2026
 * (a yellow fog over a whole region, a night and the morning after as two entries) and on
 * the ones that must fail closed.
 */
class AwarenessEngineTest {

    private fun cap(
        level: String? = "2; yellow; Moderate",
        type: String? = "4; Fog",
        onset: String? = "2026-12-04T01:00:00+01:00",
        expires: String? = "2026-12-05T12:59:00+01:00",
        areas: List<CapArea> = listOf(CapArea("Emilia e Romagna", mapOf("EMMA_ID" to "IT008")))
    ) = CapAlert(
        identifier = "2.49.0.0.380.3.IT.261203103403.014",
        sent = "2026-12-03T10:34:03+01:00",
        note = null,
        infos = listOf(
            CapInfo(
                event = "Yellow Fog Warning",
                onset = onset,
                expires = expires,
                severity = "Moderate",
                areas = areas,
                parameters = buildMap {
                    level?.let { put("awareness_level", it) }
                    type?.let { put("awareness_type", it) }
                }
            )
        )
    )

    @Test
    fun `a CAP reads into a notice by its numbers, in the issuer's hours`() {
        val notice = AwarenessEngine.notices(cap())!!.single()
        assertEquals("2.49.0.0.380.3.IT.261203103403.014:IT008", notice.id)
        assertEquals("IT008", notice.areaCode)
        assertEquals(AwarenessHazard.FOG, notice.hazard)
        assertEquals(WarningLevel.YELLOW, notice.level)
        assertEquals(Instant.parse("2026-12-04T00:00:00Z"), notice.onset)
        assertEquals(Instant.parse("2026-12-05T11:59:00Z"), notice.expires)
        assertEquals(Instant.parse("2026-12-03T09:34:03Z"), notice.sent)
    }

    @Test
    fun `the number is read, whatever the producer wrote after it`() {
        // The forms twelve producers wrote on 4 dic 2026.
        assertEquals(AwarenessHazard.WIND, AwarenessEngine.notices(cap(type = "1; Wind"))!!.single().hazard)
        assertEquals(AwarenessHazard.SNOW_ICE, AwarenessEngine.notices(cap(type = "2; snow-ice"))!!.single().hazard)
        assertEquals(AwarenessHazard.COLD, AwarenessEngine.notices(cap(type = "6; low-temperature"))!!.single().hazard)
        assertEquals(AwarenessHazard.RAIN, AwarenessEngine.notices(cap(type = "10; rain"))!!.single().hazard)
        assertEquals(AwarenessHazard.FLOOD, AwarenessEngine.notices(cap(type = "12; Flooding"))!!.single().hazard)
        assertEquals(WarningLevel.ORANGE, AwarenessEngine.notices(cap(level = "3; Orange; Severe"))!!.single().level)
        assertEquals(WarningLevel.RED, AwarenessEngine.notices(cap(level = "4; red; Extreme"))!!.single().level)
    }

    @Test
    fun `every type of the profile has a phenomenon, and eleven has none`() {
        assertEquals(
            listOf(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 12, 13),
            AwarenessHazard.entries.map { it.type }
        )
        assertNull(AwarenessHazard.ofType(11))
    }

    @Test
    fun `green is read and says nothing`() {
        assertEquals(emptyList<AwarenessNotice>(), AwarenessEngine.notices(cap(level = "1; green; Minor")))
    }

    @Test
    fun `what cannot be read is null, never an empty list`() {
        assertNull(AwarenessEngine.notices(cap(level = null)))
        assertNull(AwarenessEngine.notices(cap(type = null)))
        assertNull(AwarenessEngine.notices(cap(level = "5; purple")))
        assertNull(AwarenessEngine.notices(cap(type = "11; ?")))
        assertNull(AwarenessEngine.notices(cap(type = "Fog")))
        assertNull(AwarenessEngine.notices(cap(onset = null)))
        assertNull(AwarenessEngine.notices(cap(expires = "tomorrow")))
        assertNull(AwarenessEngine.notices(cap(areas = emptyList())))
        assertNull(AwarenessEngine.notices(cap(areas = listOf(CapArea("Lombardia", emptyMap())))))
        assertNull(AwarenessEngine.notices(cap().copy(infos = emptyList())))
    }

    @Test
    fun `a CAP over two areas is a notice for each`() {
        val notices = AwarenessEngine.notices(
            cap(
                areas = listOf(
                    CapArea("Lombardia", mapOf("EMMA_ID" to "IT003")),
                    CapArea("Veneto", mapOf("EMMA_ID" to "IT006"))
                )
            )
        )!!
        assertEquals(listOf("IT003", "IT006"), notices.map { it.areaCode })
        assertEquals(2, notices.map { it.id }.distinct().size)
    }

    // --- a place ---------------------------------------------------------------------

    private val noon: Instant = Instant.parse("2026-12-04T11:00:00Z")

    private fun notice(
        area: String = "IT003",
        hazard: AwarenessHazard = AwarenessHazard.FOG,
        level: WarningLevel = WarningLevel.YELLOW,
        onset: String,
        expires: String,
        id: String = "$area-$hazard-$onset"
    ) = AwarenessNotice(
        id = id, areaCode = area, hazard = hazard, level = level,
        onset = Instant.parse(onset), expires = Instant.parse(expires),
        sent = Instant.parse("2026-12-03T09:34:03Z")
    )

    private fun feed(vararg notices: AwarenessNotice, areas: Set<String> = setOf("IT003"), unread: Set<String> = emptySet()) =
        AwarenessFeed(stamp = "s", readAt = noon, areas = areas, notices = notices.toList(), unread = unread)

    /** Lombardia as the feed had it on 4 dic 2026: last night to today 13, then tomorrow 01 to 13. */
    private val lombardia = feed(
        notice(onset = "2026-12-03T19:00:00Z", expires = "2026-12-04T11:59:00Z"),
        notice(onset = "2026-12-05T00:00:00Z", expires = "2026-12-05T11:59:00Z")
    )

    @Test
    fun `a region's fog, its two windows in order`() {
        val place = AwarenessEngine.forPlace(lombardia, "Lombardia", noon)!!
        assertEquals("Lombardia", place.region)
        assertEquals(WarningLevel.YELLOW, place.maxLevel)
        assertFalse(place.unread)
        val fog = place.hazards.single()
        assertEquals(AwarenessHazard.FOG, fog.hazard)
        assertEquals(2, fog.windows.size)
        assertTrue(fog.peak.isOn(noon))
        assertEquals(Instant.parse("2026-12-04T11:59:00Z"), fog.peak.expires)
        assertEquals(Instant.parse("2026-12-03T09:34:03Z"), place.sentAt)
    }

    @Test
    fun `a window over is dropped, and the last one over leaves nothing`() {
        val afternoon = Instant.parse("2026-12-04T12:00:00Z")
        val fog = AwarenessEngine.forPlace(lombardia, "Lombardia", afternoon)!!.hazards.single()
        assertEquals(1, fog.windows.size)
        assertFalse(fog.peak.isOn(afternoon))
        assertNull(AwarenessEngine.forPlace(lombardia, "Lombardia", Instant.parse("2026-12-05T12:00:00Z")))
    }

    @Test
    fun `windows that overlap or touch at one level are one`() {
        // Emilia-Romagna on 4 dic 2026: 01:00 today to 13 tomorrow, and 01:00 to 13 tomorrow again.
        val emilia = feed(
            notice(area = "IT008", onset = "2026-12-04T00:00:00Z", expires = "2026-12-05T11:59:00Z"),
            notice(area = "IT008", onset = "2026-12-05T00:00:00Z", expires = "2026-12-05T11:59:00Z"),
            areas = setOf("IT008")
        )
        val fog = AwarenessEngine.forPlace(emilia, "Emilia-Romagna", noon)!!.hazards.single()
        assertEquals(
            listOf(AwarenessWindow(WarningLevel.YELLOW, Instant.parse("2026-12-04T00:00:00Z"), Instant.parse("2026-12-05T11:59:00Z"))),
            fog.windows
        )
        // :59 and the :00 after it touch.
        val touching = feed(
            notice(onset = "2026-12-04T00:00:00Z", expires = "2026-12-04T11:59:00Z"),
            notice(onset = "2026-12-04T12:00:00Z", expires = "2026-12-04T22:59:00Z")
        )
        assertEquals(1, AwarenessEngine.forPlace(touching, "Lombardia", noon)!!.hazards.single().windows.size)
    }

    @Test
    fun `a level that rises is its own window, and the phenomenon takes the higher`() {
        val rising = feed(
            notice(hazard = AwarenessHazard.WIND, onset = "2026-12-04T06:00:00Z", expires = "2026-12-04T17:59:00Z"),
            notice(
                hazard = AwarenessHazard.WIND, level = WarningLevel.ORANGE,
                onset = "2026-12-04T18:00:00Z", expires = "2026-12-05T05:59:00Z"
            )
        )
        val wind = AwarenessEngine.forPlace(rising, "Lombardia", noon)!!.hazards.single()
        assertEquals(2, wind.windows.size)
        assertEquals(WarningLevel.ORANGE, wind.level)
        assertEquals(Instant.parse("2026-12-04T18:00:00Z"), wind.peak.onset)
    }

    @Test
    fun `the highest level first, then the profile's order`() {
        val day = feed(
            notice(hazard = AwarenessHazard.FOG, onset = "2026-12-04T00:00:00Z", expires = "2026-12-04T22:00:00Z"),
            notice(hazard = AwarenessHazard.WIND, onset = "2026-12-04T00:00:00Z", expires = "2026-12-04T22:00:00Z"),
            notice(
                hazard = AwarenessHazard.SNOW_ICE, level = WarningLevel.ORANGE,
                onset = "2026-12-04T00:00:00Z", expires = "2026-12-04T22:00:00Z"
            )
        )
        assertEquals(
            listOf(AwarenessHazard.SNOW_ICE, AwarenessHazard.WIND, AwarenessHazard.FOG),
            AwarenessEngine.forPlace(day, "Lombardia", noon)!!.hazards.map { it.hazard }
        )
    }

    @Test
    fun `another region's notices are not this one's`() {
        val both = feed(
            notice(area = "IT006", onset = "2026-12-04T00:00:00Z", expires = "2026-12-04T22:00:00Z"),
            areas = setOf("IT003", "IT006")
        )
        assertNull(AwarenessEngine.forPlace(both, "Lombardia", noon))
        assertEquals(1, AwarenessEngine.forPlace(both, "Veneto", noon)!!.hazards.size)
    }

    @Test
    fun `nothing is said of a region the reading did not cover, or the table does not know`() {
        assertNull(AwarenessEngine.forPlace(null, "Lombardia", noon))
        assertNull(AwarenessEngine.forPlace(lombardia, "Veneto", noon))
        assertNull(AwarenessEngine.forPlace(lombardia, "Ticino", noon))
    }

    @Test
    fun `an unread region is an answer of its own, with or without what was read`() {
        val nothingRead = AwarenessEngine.forPlace(feed(unread = setOf("IT003")), "Lombardia", noon)!!
        assertTrue(nothingRead.unread)
        assertTrue(nothingRead.hazards.isEmpty())
        assertEquals(WarningLevel.NONE, nothingRead.maxLevel)
        assertNull(nothingRead.sentAt)

        val partly = AwarenessEngine.forPlace(lombardia.copy(unread = setOf("IT003")), "Lombardia", noon)!!
        assertTrue(partly.unread)
        assertEquals(1, partly.hazards.size)
    }

    // --- the answer, for the page where an absence is one (20.2) ------------------------

    @Test
    fun `outside Italy there is no answer to give, and a region never read is waiting`() {
        assertEquals(AwarenessAnswer.NotCovered, AwarenessEngine.answer(lombardia, null, noon, noon))
        assertEquals(AwarenessAnswer.NotCovered, AwarenessEngine.answer(lombardia, "Ticino", noon, noon))
        assertEquals(AwarenessAnswer.Waiting("Lombardia"), AwarenessEngine.answer(null, "Lombardia", null, noon))
        assertEquals(AwarenessAnswer.Waiting("Lazio"), AwarenessEngine.answer(lombardia, "Lazio", noon, noon))
    }

    @Test
    fun `a region read with nothing ahead is quiet, which Today does not draw and Alerts says`() {
        val read = AwarenessEngine.answer(feed(), "Lombardia", noon, noon) as AwarenessAnswer.Read
        assertTrue(read.awareness.quiet)
        assertFalse(read.stale)
        assertEquals(noon, read.checkedAt)
        assertNull(AwarenessEngine.forPlace(feed(), "Lombardia", noon))
    }

    @Test
    fun `what is ahead is the same reading Today draws`() {
        val read = AwarenessEngine.answer(lombardia, "Lombardia", noon, noon) as AwarenessAnswer.Read
        assertEquals(AwarenessEngine.forPlace(lombardia, "Lombardia", noon), read.awareness)
        assertFalse(read.awareness.quiet)
    }

    @Test
    fun `the answer is as old as the last look that reached the feed, and stale past six hours`() {
        // The reading is of noon; the same stamp was found again five hours later.
        val later = noon.plus(Duration.ofHours(5))
        val evening = noon.plus(Duration.ofHours(11))
        val fresh = AwarenessEngine.answer(feed(), "Lombardia", later, evening) as AwarenessAnswer.Read
        assertEquals(later, fresh.checkedAt)
        assertFalse(fresh.stale)
        val old = AwarenessEngine.answer(feed(), "Lombardia", later, later.plus(Duration.ofHours(6)).plusSeconds(1))
        assertTrue((old as AwarenessAnswer.Read).stale)
        // No mark (a reading written before the mark existed): as old as the reading itself.
        val unmarked = AwarenessEngine.answer(feed(), "Lombardia", null, evening) as AwarenessAnswer.Read
        assertEquals(noon, unmarked.checkedAt)
        assertTrue(unmarked.stale)
        // A mark behind the reading it confirms is a clock set back: the reading's own hour.
        val behind = AwarenessEngine.answer(feed(), "Lombardia", noon.minus(Duration.ofDays(1)), noon)
        assertEquals(noon, (behind as AwarenessAnswer.Read).checkedAt)
    }

    @Test
    fun `an old look keeps what it holds, whose hours are the issuer's`() {
        val nextDay = Instant.parse("2026-12-05T06:00:00Z")
        val read = AwarenessEngine.answer(lombardia, "Lombardia", noon, nextDay) as AwarenessAnswer.Read
        assertTrue(read.stale)
        assertEquals(1, read.awareness.hazards.single().windows.size)
    }

    // --- what is worth a notification (20.3) --------------------------------------------

    private fun worth(
        feed: AwarenessFeed,
        from: WarningLevel = WarningLevel.YELLOW,
        told: Set<String> = emptySet(),
        at: Instant = noon
    ) = AwarenessEngine.notificationFor(
        AwarenessEngine.answer(feed, "Lombardia", at, at).let { (it as AwarenessAnswer.Read).awareness },
        "IT003", from, told, at
    )

    @Test
    fun `a level never told is news, a token for each day it touches from today on`() {
        val notification = worth(lombardia)!!
        // Last night's window touches 3 and 4 dic: the 3rd is gone, and is not told.
        assertEquals(
            listOf("IT003:FOG:2026-12-04:YELLOW", "IT003:FOG:2026-12-05:YELLOW"),
            notification.told
        )
        assertEquals(AwarenessHazard.FOG, notification.awareness.hazards.single().hazard)
    }

    @Test
    fun `told once, the same days are not news, and a new day is`() {
        val told = worth(lombardia)!!.told.toSet()
        assertNull(worth(lombardia, told = told))
        // The next morning's issue: tonight again, and the night after.
        val next = feed(
            notice(onset = "2026-12-05T00:00:00Z", expires = "2026-12-05T11:59:00Z"),
            notice(onset = "2026-12-06T00:00:00Z", expires = "2026-12-06T11:59:00Z")
        )
        val tomorrow = Instant.parse("2026-12-05T09:40:00Z")
        assertEquals(
            listOf("IT003:FOG:2026-12-05:YELLOW", "IT003:FOG:2026-12-06:YELLOW"),
            worth(next, told = told, at = tomorrow)!!.told
        )
    }

    /**
     * The morning of 4 dic 2026 (7 dic, the committente): the issue of 10:34 found last
     * night's fog, told the day before, running until 13:00, and a new night ahead. The news
     * is the new night alone, and it is what the collapsed line names the hours of.
     */
    @Test
    fun `the news is the windows the reader has not been told, not the one already running`() {
        val fresh = worth(lombardia)!!
        assertEquals(2, fresh.news.single().windows.size)
        val yesterday = setOf("IT003:FOG:2026-12-03:YELLOW", "IT003:FOG:2026-12-04:YELLOW")
        val notification = worth(lombardia, told = yesterday)!!
        // The notification still carries both windows: the fog under way is in force.
        assertEquals(2, notification.awareness.hazards.single().windows.size)
        val news = notification.news.single()
        assertEquals(AwarenessHazard.FOG, news.hazard)
        assertEquals(listOf(Instant.parse("2026-12-05T00:00:00Z")), news.windows.map { it.onset })
    }

    @Test
    fun `a window under the level asked for is never the news`() {
        val both = feed(
            notice(onset = "2026-12-04T10:00:00Z", expires = "2026-12-04T15:59:00Z"),
            notice(level = WarningLevel.ORANGE, onset = "2026-12-04T16:00:00Z", expires = "2026-12-04T22:59:00Z")
        )
        val news = worth(both, from = WarningLevel.ORANGE)!!.news.single()
        assertEquals(listOf(WarningLevel.ORANGE), news.windows.map { it.level })
    }

    @Test
    fun `a level that went up is news, one that came down is not`() {
        val orange = feed(
            notice(level = WarningLevel.ORANGE, onset = "2026-12-04T10:00:00Z", expires = "2026-12-04T22:59:00Z")
        )
        val yellow = feed(notice(onset = "2026-12-04T10:00:00Z", expires = "2026-12-04T22:59:00Z"))
        val toldYellow = worth(yellow)!!.told.toSet()
        assertEquals(listOf("IT003:FOG:2026-12-04:ORANGE"), worth(orange, told = toldYellow)!!.told)
        val toldOrange = worth(orange)!!.told.toSet()
        assertNull(worth(yellow, told = toldOrange))
    }

    @Test
    fun `from orange a yellow is not said, and is not in what the notification carries`() {
        assertNull(worth(lombardia, from = WarningLevel.ORANGE))
        val both = feed(
            notice(onset = "2026-12-04T10:00:00Z", expires = "2026-12-04T22:59:00Z"),
            notice(
                hazard = AwarenessHazard.WIND, level = WarningLevel.ORANGE,
                onset = "2026-12-04T12:00:00Z", expires = "2026-12-04T22:59:00Z"
            )
        )
        val notification = worth(both, from = WarningLevel.ORANGE)!!
        assertEquals(listOf(AwarenessHazard.WIND), notification.awareness.hazards.map { it.hazard })
        assertEquals(listOf("IT003:WIND:2026-12-04:ORANGE"), notification.told)
        // From yellow both are said, the orange first.
        assertEquals(
            listOf(AwarenessHazard.WIND, AwarenessHazard.FOG),
            worth(both)!!.awareness.hazards.map { it.hazard }
        )
    }

    @Test
    fun `a window closed at midnight does not touch the day after, and the days are Rome's`() {
        // 23:59 in Rome on the 4th is 22:59 UTC; 00:30 in Rome on the 5th is 23:30 UTC of the 4th.
        val untilMidnight = feed(notice(onset = "2026-12-04T10:00:00Z", expires = "2026-12-04T22:59:00Z"))
        assertEquals(listOf("IT003:FOG:2026-12-04:YELLOW"), worth(untilMidnight)!!.told)
        val pastMidnight = feed(notice(onset = "2026-12-04T23:30:00Z", expires = "2026-12-05T05:00:00Z"))
        assertEquals(listOf("IT003:FOG:2026-12-05:YELLOW"), worth(pastMidnight)!!.told)
    }

    @Test
    fun `a quiet region and one that could not be read earn no notification`() {
        assertNull(worth(feed()))
        assertNull(worth(feed(unread = setOf("IT003"))))
    }

    @Test
    fun `the level is the region's - a token does not name a place`() {
        val told = worth(lombardia)!!.told
        assertTrue(told.all { it.startsWith("IT003:") })
    }

    // --- while a notification stays in the shade (7 dic 2026) -----------------------------

    @Test
    fun `what a notification still has to say - the windows not over, at the reader's level`() {
        // At noon on the 4th last night's window is under way: both are said.
        val atNoon = AwarenessEngine.standing(lombardia, "Lombardia", WarningLevel.YELLOW, noon)!!
        assertEquals(2, atNoon.hazards.single().windows.size)
        assertEquals(Instant.parse("2026-12-04T11:59:00Z"), atNoon.nextEnd)
        assertEquals(Instant.parse("2026-12-05T11:59:00Z"), atNoon.endsAt)
        // At 13:30 it is over, and only the next night is left.
        val afterLunch = Instant.parse("2026-12-04T12:30:00Z")
        val later = AwarenessEngine.standing(lombardia, "Lombardia", WarningLevel.YELLOW, afterLunch)!!
        assertEquals(listOf(Instant.parse("2026-12-05T00:00:00Z")), later.hazards.single().windows.map { it.onset })
        // From orange a yellow says nothing; once every window is over, nothing is left.
        assertNull(AwarenessEngine.standing(lombardia, "Lombardia", WarningLevel.ORANGE, noon))
        assertNull(AwarenessEngine.standing(lombardia, "Lombardia", WarningLevel.YELLOW, Instant.parse("2026-12-05T12:00:00Z")))
        assertNull(AwarenessEngine.standing(lombardia, "Lazio", WarningLevel.YELLOW, noon))
    }

    /**
     * A region with entries the app could not read keeps its notification as it is (8 dic
     * 2026): what was read of it, or nothing, is not what the issuer says of it.
     */
    @Test
    fun `at a rewrite a region not read stays, one read says or is over`() {
        val says = AwarenessEngine.rewriteOf(lombardia, "Lombardia", WarningLevel.YELLOW, noon)
        assertEquals(2, (says as AwarenessStanding.Says).awareness.hazards.single().windows.size)
        assertEquals(
            AwarenessStanding.Over,
            AwarenessEngine.rewriteOf(lombardia, "Lombardia", WarningLevel.YELLOW, Instant.parse("2026-12-05T12:00:00Z"))
        )
        assertEquals(AwarenessStanding.Over, AwarenessEngine.rewriteOf(lombardia, "Lombardia", WarningLevel.ORANGE, noon))
        // Nothing read of it, or a part: until that day the first was «over», and its
        // notification went.
        assertEquals(
            AwarenessStanding.Unread,
            AwarenessEngine.rewriteOf(feed(unread = setOf("IT003")), "Lombardia", WarningLevel.YELLOW, noon)
        )
        assertEquals(
            AwarenessStanding.Unread,
            AwarenessEngine.rewriteOf(lombardia.copy(unread = setOf("IT003")), "Lombardia", WarningLevel.YELLOW, noon)
        )
        // Another region's entries not read are not this one's.
        assertTrue(
            AwarenessEngine.rewriteOf(lombardia.copy(unread = setOf("IT012")), "Lombardia", WarningLevel.YELLOW, noon)
                is AwarenessStanding.Says
        )
    }

    @Test
    fun `only - the windows let through, the phenomena left with one, their words`() {
        val day = feed(
            notice(hazard = AwarenessHazard.FOG, onset = "2026-12-04T00:00:00Z", expires = "2026-12-04T22:00:00Z")
                .copy(texts = listOf(words("it", "giallo"))),
            notice(
                hazard = AwarenessHazard.WIND, level = WarningLevel.ORANGE,
                onset = "2026-12-04T13:00:00Z", expires = "2026-12-04T22:59:00Z"
            ).copy(texts = listOf(words("it", "arancione"))),
            notice(hazard = AwarenessHazard.WIND, onset = "2026-12-05T06:00:00Z", expires = "2026-12-05T17:59:00Z")
        )
        val place = AwarenessEngine.forPlace(day, "Lombardia", noon)!!
        val yellows = place.only { _, level -> level == WarningLevel.YELLOW }
        assertEquals(setOf(AwarenessHazard.FOG, AwarenessHazard.WIND), yellows.hazards.map { it.hazard }.toSet())
        assertEquals(WarningLevel.YELLOW, yellows.hazards.single { it.hazard == AwarenessHazard.WIND }.level)
        assertEquals(listOf(WarningLevel.YELLOW), yellows.issuerTexts.map { it.level })
        val fog = place.only { hazard, _ -> hazard == AwarenessHazard.FOG }
        assertEquals(listOf(AwarenessHazard.FOG), fog.hazards.map { it.hazard })
        // A level's words stay while one of its windows does, under any phenomenon.
        val wind = place.only { hazard, _ -> hazard == AwarenessHazard.WIND }
        assertEquals(listOf(WarningLevel.ORANGE, WarningLevel.YELLOW), wind.issuerTexts.map { it.level })
        assertTrue(place.only { _, _ -> false }.hazards.isEmpty())
        assertEquals(place, place.only { _, _ -> true })
    }

    // --- the table and the pace --------------------------------------------------------

    @Test
    fun `twenty regions, twenty codes`() {
        assertEquals(20, AwarenessAreas.regions.size)
        assertEquals((1..20).map { "IT%03d".format(it) }.toSet(), AwarenessAreas.codes)
        assertEquals("IT003", AwarenessAreas.codeOf("Lombardia"))
        assertEquals("IT008", AwarenessAreas.codeOf("Emilia-Romagna"))
        AwarenessAreas.regions.forEach { assertEquals(it, AwarenessAreas.regionOf(AwarenessAreas.codeOf(it)!!)) }
        assertNull(AwarenessAreas.regionOf("IT021"))
        assertNull(AwarenessAreas.codeOf("Emilia e Romagna"))
    }

    @Test
    fun `the look - at once for what was never read, then once an hour`() {
        val wanted = setOf("IT003")
        val lately = noon.minus(Duration.ofMinutes(20))
        assertFalse(AwarenessFetchPolicy.shouldFetch(noon, null, emptySet(), null))
        assertTrue(AwarenessFetchPolicy.shouldFetch(noon, null, wanted, lately))
        assertTrue(AwarenessFetchPolicy.shouldFetch(noon, lombardia, setOf("IT003", "IT006"), lately))
        assertFalse(AwarenessFetchPolicy.shouldFetch(noon, lombardia, wanted, lately))
        assertTrue(AwarenessFetchPolicy.shouldFetch(noon, lombardia, wanted, noon.minus(Duration.ofHours(1))))
        assertTrue(AwarenessFetchPolicy.shouldFetch(noon, lombardia, wanted, null))
    }

    /** A page asks at ten minutes, MeteoAlarm's own bound on how late a shown level may be (20.6). */
    @Test
    fun `a page looks again after ten minutes, the job after an hour`() {
        val wanted = setOf("IT003")
        val page = AwarenessFetchPolicy.OnScreen
        assertFalse(AwarenessFetchPolicy.shouldFetch(noon, lombardia, wanted, noon.minus(Duration.ofMinutes(9)), page))
        assertTrue(AwarenessFetchPolicy.shouldFetch(noon, lombardia, wanted, noon.minus(Duration.ofMinutes(10)), page))
        assertFalse(AwarenessFetchPolicy.shouldFetch(noon, lombardia, wanted, noon.minus(Duration.ofMinutes(10))))
    }

    // ------------------------------------------------------------ the issuer's words (20.6)

    private fun words(language: String, description: String) = IssuerText(language, description, "$description!")

    @Test
    fun `the issuer's words - one a level, the highest first, the newest issue's`() {
        val older = notice(id = "a:IT003", onset = "2026-12-04T17:00:00Z", expires = "2026-12-05T07:59:00Z")
            .copy(texts = listOf(words("it", "vecchio")), sent = Instant.parse("2026-12-03T09:00:00Z"))
        val newer = notice(id = "b:IT003", onset = "2026-12-05T17:00:00Z", expires = "2026-12-06T07:59:00Z")
            .copy(texts = listOf(words("it", "giallo"), words("en", "yellow")), sent = Instant.parse("2026-12-04T10:18:00Z"))
        val orange = notice(id = "c:IT003", hazard = AwarenessHazard.WIND, level = WarningLevel.ORANGE,
            onset = "2026-12-04T13:00:00Z", expires = "2026-12-04T22:59:00Z")
            .copy(texts = listOf(words("it", "arancione")))
        val place = AwarenessEngine.forPlace(feed(older, newer, orange), "Lombardia", noon)!!
        assertEquals(listOf(WarningLevel.ORANGE, WarningLevel.YELLOW), place.issuerTexts.map { it.level })
        assertEquals("giallo", place.issuerTexts[1].inLanguage("it")!!.description)
        assertEquals("yellow", place.issuerTexts[1].inLanguage("en")!!.description)
        // No German: English, the language every CAP of the feed carries.
        assertEquals("yellow", place.issuerTexts[1].inLanguage("de")!!.description)
        // Only Italian written: that, rather than nothing.
        assertEquals("arancione", place.issuerTexts[0].inLanguage("en")!!.description)
    }

    @Test
    fun `no words written, no words to show`() {
        assertTrue(AwarenessEngine.forPlace(lombardia, "Lombardia", noon)!!.issuerTexts.isEmpty())
    }

    /** The phone's clock was set back (23 dic 2026): the attempt is in the future, and is no look. */
    @Test
    fun `an attempt from the future does not stop the looks`() {
        assertTrue(AwarenessFetchPolicy.shouldFetch(noon, lombardia, setOf("IT003"), noon.plus(Duration.ofDays(2))))
    }
}
