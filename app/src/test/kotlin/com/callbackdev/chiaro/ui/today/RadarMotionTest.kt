package com.callbackdev.chiaro.ui.today

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.click
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.R
import com.callbackdev.chiaro.domain.RadarArea
import com.callbackdev.chiaro.domain.RadarHour
import com.callbackdev.chiaro.domain.RadarHour.Frame
import com.callbackdev.chiaro.domain.WmoCode
import com.callbackdev.chiaro.ui.theme.ChiaroTheme
import com.callbackdev.chiaro.ui.theme.LocalReducedMotion
import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The radar's last hour on its page (27 dic 2026): asked for, played once, walked by hand, and gone with the page. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "it-rIT-w384dp-h1000dp-xhdpi")
class RadarMotionTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val last: Instant = Instant.parse("2026-12-27T16:50:00Z")

    /** A shower of nine squares that reaches the place at [last], four kilometres an image from the west. */
    private fun area(at: Instant): RadarArea {
        val away = (Duration.between(at, last).toMinutes() * 8 / 10).toInt()
        return RadarArea(at, 151, FloatArray(151 * 151) { i ->
            if (i % 151 - 75 in -away - 1..-away + 1 && i / 151 in 74..76) 3f else 0f
        }, 0.5, -0.5, -75.0, 75.0)
    }

    private fun view(at: Instant = last) = RadarView.of(area(at), expected = true)!!

    /** What the service gives back: all of it, but the images of [gone]. */
    private fun answer(hour: RadarHour, vararg gone: Int): RadarHour = hour.frames.foldIndexed(hour) { i, known, frame ->
        if (frame !is Frame.Waiting) known else known.with(if (i in gone) Frame.Missing(frame.at) else Frame.Seen(area(frame.at)))
    }

    private val asked = mutableListOf<RadarHour>()
    private var shown by mutableStateOf(true)
    private var current by mutableStateOf<RadarView?>(null)

    private fun open(reduced: Boolean = false, on: ComponentActivity = compose.activity, hourOf: (RadarHour) -> Flow<RadarHour>) {
        if (current == null) current = view()
        on.setContent {
            ChiaroTheme(dynamicColor = false) {
                CompositionLocalProvider(LocalReducedMotion provides reduced) {
                    if (shown) RadarPage(
                        current!!, "Pioggia", WmoCode.RAIN_SLIGHT.code, ZoneOffset.UTC, DateTimeFormatter.ofPattern("HH:mm"),
                        hourOf = { asked += it; hourOf(it) }
                    )
                }
            }
        }
    }

    private fun tap(word: Int) = compose.onNodeWithText(context.getString(word)).performScrollTo().performClick()

    private fun has(text: String) = compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()

    private fun has(word: Int) = has(context.getString(word))

    private val track = SemanticsMatcher("the hour's track") { it.config.getOrNull(SemanticsActions.SetProgress) != null }

    private fun stands() = compose.onNode(track).fetchSemanticsNode().config[SemanticsProperties.StateDescription]

    private val hours = (12 downTo 0).map { DateTimeFormatter.ofPattern("HH:mm").withZone(ZoneOffset.UTC).format(last - Duration.ofMinutes(it * 5L)) }

    /** The hours the page goes through until it says it can be seen again. The pictures are drawn off the main thread, by the real clock. */
    private fun lap(): List<String> {
        val seen = mutableListOf<String>()
        val until = System.currentTimeMillis() + 20_000
        while (!has(R.string.radar_hour_replay)) {
            check(System.currentTimeMillis() < until) { "the lap does not end: $seen" }
            hours.single(::has).let { if (seen.lastOrNull() != it) seen += it }
            Thread.sleep(5)
            compose.mainClock.advanceTimeBy(100)
        }
        // It leaves from the last, where the page was, as soon as the oldest is drawn.
        return seen.dropWhile { it == "16:50" } + hours.single(::has)
    }

    @Test
    fun `it opens still on the last image, and asks for nothing by itself`() {
        open { error("never asked") }
        compose.mainClock.advanceTimeBy(5_000)
        compose.onNodeWithText("16:50").assertIsDisplayed()
        assertTrue(has(R.string.radar_hour_latest))
        assertTrue(asked.isEmpty())
        compose.onNode(track).assertDoesNotExist()
    }

    @Test
    fun `a tap plays the hour once, from the oldest, and stops on the last`() {
        open { flowOf(answer(it)) }
        compose.mainClock.autoAdvance = false
        tap(R.string.radar_hour_show)
        compose.mainClock.advanceTimeByFrame()
        assertEquals(hours, lap().distinct())
        // The answer of now did not follow the images.
        assertTrue(has("Piove qui · isolata, a tratti moderata"))
        compose.mainClock.advanceTimeBy(10_000)
        assertTrue(has("16:50"))
        assertTrue(has(R.string.radar_hour_replay))
        assertEquals(1, asked.size)
        // Seen again, nothing is asked again.
        tap(R.string.radar_hour_replay)
        compose.mainClock.advanceTimeByFrame()
        assertEquals("15:50", lap().first())
        assertEquals(1, asked.size)
    }

    @Test
    fun `a hole is passed over, and its hour is never shown`() {
        open { flowOf(answer(it, 4, 6)) }
        compose.mainClock.autoAdvance = false
        tap(R.string.radar_hour_show)
        compose.mainClock.advanceTimeByFrame()
        assertEquals(hours - "16:10" - "16:20", lap().distinct())
        val said = compose.onNode(track).fetchSemanticsNode().config[SemanticsProperties.ContentDescription].single()
        assertTrue(said, "2 immagini non sono arrivate" in said)
    }

    @Test
    fun `too few images do not move, and asking again asks for those alone`() {
        open { hour -> flowOf(answer(hour, *(if (asked.size == 1) IntArray(7) { it } else intArrayOf()))) }
        compose.mainClock.autoAdvance = false
        tap(R.string.radar_hour_show)
        compose.mainClock.advanceTimeByFrame()
        assertTrue(has(R.string.radar_hour_failed))
        assertTrue(has("16:50"))
        compose.onNode(track).assertDoesNotExist()
        tap(R.string.error_retry)
        compose.mainClock.advanceTimeByFrame()
        assertEquals(7, asked[1].frames.count { it is Frame.Waiting })
        assertEquals("15:50", lap().first())
    }

    /** With the system's animations off nothing plays: the hour is walked by hand, and by a screen reader's steps. */
    @Test
    fun `with motion off there is the track alone`() {
        open(reduced = true) { flowOf(answer(it, 10)) }
        tap(R.string.radar_hour_show)
        compose.mainClock.advanceTimeBy(5_000)
        assertTrue(has("16:50"))
        assertFalse(has(R.string.radar_hour_replay))
        assertEquals("16:50, pioggia o neve sul luogo", stands())
        fun step(to: Float) = compose.onNode(track).performSemanticsAction(SemanticsActions.SetProgress) { it(to) }
        step(11f)
        assertEquals("16:45, sul luogo non cade niente", stands())
        // 16:40 did not arrive: a step onto it goes on to the one before.
        step(10f)
        assertEquals("16:35, sul luogo non cade niente", stands())
        step(10f)
        assertEquals("16:45, sul luogo non cade niente", stands())
        assertTrue(has("5 minuti prima"))
        step(0f)
        assertTrue(has("Un'ora prima"))
    }

    @Test
    fun `a finger stops on the images, and stops the lap`() {
        open { flowOf(answer(it)) }
        compose.mainClock.autoAdvance = false
        tap(R.string.radar_hour_show)
        compose.mainClock.advanceTimeByFrame()
        assertTrue(has(R.string.radar_hour_pause))
        compose.onNode(track).performTouchInput { down(centerLeft); moveTo(center); up() }
        compose.mainClock.advanceTimeByFrame()
        assertTrue(has("16:20"))
        assertTrue(has(R.string.radar_hour_resume))
        compose.mainClock.advanceTimeBy(5_000)
        assertTrue(has("16:20"))
    }

    @Test
    fun `the page closed drops what was still being asked, and so does the button`() {
        var running = 0
        open { flow<RadarHour> { running++; try { awaitCancellation() } finally { running-- } } }
        tap(R.string.radar_hour_show)
        compose.waitForIdle()
        assertEquals(1, running)
        assertTrue(has(R.string.radar_hour_loading))
        tap(R.string.action_cancel)
        compose.waitForIdle()
        assertEquals(0, running)
        assertTrue(has(R.string.radar_hour_show))
        tap(R.string.radar_hour_show)
        compose.waitForIdle()
        assertEquals(1, running)
        shown = false
        compose.waitForIdle()
        assertEquals(0, running)
    }

    /** Turned or unfolded, the page keeps what it has downloaded and where it stands. */
    @Test
    fun `the hour outlives a new configuration`() {
        val service = { hour: RadarHour -> flowOf(answer(hour)) }
        open(reduced = true, hourOf = service)
        tap(R.string.radar_hour_show)
        compose.waitForIdle()
        compose.onNode(track).performSemanticsAction(SemanticsActions.SetProgress) { it(6f) }
        assertTrue(has("16:20"))
        compose.activityRule.scenario.recreate()
        compose.activityRule.scenario.onActivity { open(reduced = true, on = it, hourOf = service) }
        compose.waitForIdle()
        assertTrue(has("16:20"))
        assertEquals(1, asked.size)
    }

    @Test
    fun `whatever goes wrong on the way is images that did not arrive`() {
        open { flow { throw SecurityException("no network for you") } }
        tap(R.string.radar_hour_show)
        compose.waitForIdle()
        assertTrue(has(R.string.radar_hour_failed))
    }

    /** The radar has a new image every five minutes, and the hour goes on with each. */
    @Test
    fun `left open, the hour goes on by its own step and the page is never of two hours at once`() {
        fun minutes(m: Long) = view(last + Duration.ofMinutes(m))
        val still = RadarMotion(view())
        still.follow(minutes(5))
        assertEquals(minutes(5), still.view)

        val open = RadarMotion(view()).apply { ask({ flowOf(answer(it)) }, play = false) }
        assertTrue(open.ready)
        open.goTo(3)
        val under = open.area
        open.follow(minutes(5))
        assertEquals(last + Duration.ofMinutes(5), open.view.area.at)
        assertEquals(open.view.area, open.hour!!.last)
        // The image under the finger is the same one, a step further back.
        assertEquals(under, open.area)
        assertEquals(2, open.index)
        // A step missed is a hole.
        open.follow(minutes(15))
        assertEquals(minutes(15).area, open.hour!!.last)
        assertEquals(1, open.hour!!.missing)
        assertEquals(under, open.area)
        // An image older than the one in hand, or a narrower one of its moment, is nothing new.
        open.follow(minutes(5))
        assertEquals(minutes(15), open.latest)
        // Too far on for what is in hand to move, and it is still again.
        open.follow(minutes(55))
        assertNull(open.hour)
        assertEquals(minutes(55).area, open.area)

        // Still arriving, it waits: what the sentence speaks of is the last there is, and the hours are counted from it.
        val arriving = RadarMotion(view()).apply { ask({ flow { awaitCancellation() } }, play = false) }
        arriving.follow(minutes(5))
        assertEquals(last, arriving.view.area.at)
        assertEquals(minutes(5), arriving.latest)
        assertTrue(arriving.loading)
        arriving.follow(minutes(30))
        assertNull(arriving.hour)
        assertEquals(minutes(30), arriving.view)

        val failed = RadarMotion(view()).apply { ask({ flowOf(it.settle()) }, play = false) }
        assertTrue(failed.failed)
        failed.follow(minutes(5))
        assertNull(failed.hour)
        assertEquals(minutes(5), failed.view)
    }

    /** The oldest image arrives last and the lap starts from it: until it is drawn the page stays where it is. */
    @Test
    fun `no image is gone to before it is drawn`() = runBlocking {
        val motion = RadarMotion(view()).apply { ask({ flowOf(answer(it)) }, play = true) }
        assertTrue(motion.playing)
        val drawn = CompletableDeferred<Unit>()
        val lap = launch { motion.lap { drawn.await() } }
        yield()
        assertEquals(motion.last, motion.index)
        drawn.complete(Unit)
        yield()
        assertEquals(0, motion.index)
        lap.cancel()
    }

    @Test
    fun `the tick under a finger`() {
        assertEquals(0, imageAt(-5f, 320f, 10f, 12))
        assertEquals(0, imageAt(20f, 320f, 10f, 12))
        assertEquals(1, imageAt(30f, 320f, 10f, 12))
        assertEquals(12, imageAt(400f, 320f, 10f, 12))
    }

    /** 28 dic 2026: a finger on the fifth image in the middle of the lap ended on the third, where the lap was going. */
    @Test
    fun `the lap does not take the page from under a finger`() = runBlocking {
        val motion = RadarMotion(view()).apply { ask({ flowOf(answer(it)) }, play = true) }
        val lap = launch { motion.lap { } }
        kotlinx.coroutines.delay(1_200)
        motion.goTo(4)
        kotlinx.coroutines.delay(700)
        assertEquals(4, motion.index)
        assertFalse(motion.playing)
        lap.cancel()
    }

    private var here by mutableStateOf<RadarHere?>(null)
    private var asking by mutableStateOf(false)
    private var retried = 0
    private var place by mutableStateOf<String?>(null)

    @androidx.compose.runtime.Composable
    private fun Sheet(whole: Boolean) = ChiaroTheme(dynamicColor = false) {
        val time = DateTimeFormatter.ofPattern("HH:mm")
        if (whole) RadarSheet(
            here, asking, "Pioggia nei dintorni", WmoCode.RAIN_SLIGHT.code, false, ZoneOffset.UTC, time, { flowOf(answer(it)) }, { retried++ }, {}, place
        ) else RadarSheetContent(
            here, asking, "Pioggia nei dintorni", WmoCode.RAIN_SLIGHT.code, false, ZoneOffset.UTC, time, { flowOf(answer(it)) }, { retried++ }
        )
    }

    private fun seen(at: Instant = last, area: RadarArea = area(at)) = RadarHere(null, RadarView.whatever(area), wet = area.rainsHere())

    /** 28 dic 2026: it opened at half height, and the way to the hour was under the screen's foot. */
    @Test
    @Config(qualifiers = "it-rIT-w384dp-h832dp-xhdpi")
    fun `the page opens whole, with the way to the hour on it`() {
        here = seen()
        compose.activity.setContent { Sheet(whole = true) }
        compose.waitForIdle()
        val button = compose.onNodeWithText(context.getString(R.string.radar_hour_show)).fetchSemanticsNode()
        assertTrue("${button.positionInWindow}", button.positionInWindow.y + button.size.height < 832 * 2)
    }

    /** The committente, 28 dic 2026: the place's name over the title, and nothing else moved nor made smaller for it. */
    @Test
    @Config(qualifiers = "it-rIT-w384dp-h832dp-xhdpi")
    fun `the place's name stands over the title and moves nothing`() {
        here = seen()
        compose.activity.setContent { Sheet(whole = true) }
        compose.waitForIdle()
        fun stand(text: String) = compose.onNodeWithText(text).fetchSemanticsNode().let { it.positionInWindow to it.size }
        val words = listOf("Pioggia nei dintorni", "L'ultima ora", "16:50")
        fun map() = compose.onNodeWithContentDescription("Immagine del radar", substring = true).fetchSemanticsNode()
            .let { it.positionInWindow to it.size }
        val before = words.map(::stand) + map()
        place = "Anterselva di Sotto"
        compose.waitForIdle()
        assertEquals(before, words.map(::stand) + map())
        val (at, size) = stand("Anterselva di Sotto")
        assertTrue(at.y + size.height <= before.first().first.y)
    }

    /** The rain that goes, and the radar that falls silent, leave the page to the reader. */
    @Test
    fun `the page stays when its rain has gone, and when the radar has`() {
        here = seen()
        compose.activity.setContent { Sheet(whole = false) }
        compose.waitForIdle()
        assertTrue(has("Piove qui · isolata, a tratti moderata"))
        val dry = last + Duration.ofMinutes(5)
        here = seen(area = RadarArea(dry, 151, FloatArray(151 * 151), 0.5, -0.5, -75.0, 75.0))
        compose.waitForIdle()
        assertTrue(has("Nessuna pioggia vista entro 75 km"))
        assertTrue(has("16:55"))
        here = RadarHere(com.callbackdev.chiaro.domain.RadarAbsence.UNAVAILABLE, null, wet = false)
        compose.waitForIdle()
        assertTrue(has(R.string.radar_page_unavailable))
        assertTrue(has("16:55"))
    }

    /** Where only the near rows are in hand the page does not draw a dry country around them. */
    @Test
    fun `a dry image of twenty-five kilometres is not one of seventy-five`() {
        here = seen(area = RadarArea(last, 51, FloatArray(51 * 51), 0.5, -0.5, -25.0, 25.0))
        asking = true
        compose.activity.setContent { Sheet(whole = false) }
        compose.waitForIdle()
        assertTrue(has("Nessuna pioggia vista entro 25 km"))
        compose.onNodeWithContentDescription("Entro 75 km").assertIsNotEnabled()
        compose.onNodeWithContentDescription("Entro 25 km").assertIsSelected()
        here = seen(area = RadarArea(last, 151, FloatArray(151 * 151), 0.5, -0.5, -75.0, 75.0))
        asking = false
        compose.waitForIdle()
        assertTrue(has("Nessuna pioggia vista entro 75 km"))
        compose.onNodeWithContentDescription("Entro 75 km").assertIsSelected()
    }

    /** Small on the map (29 dic 2026), because what it covers is rain; not small for the finger, which has seven dp more above it and below. */
    @Test
    fun `the distances take a finger a little off them`() {
        here = seen()
        compose.activity.setContent { Sheet(whole = false) }
        compose.waitForIdle()
        fun touch(km: Int, off: Int) = compose.onNodeWithContentDescription("Entro $km km").performTouchInput {
            click(androidx.compose.ui.geometry.Offset(width / 2f, if (off < 0) off.dp.toPx() else height + off.dp.toPx()))
        }
        compose.onNodeWithContentDescription("Entro 25 km").assertIsSelected()
        touch(75, off = -6)
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Entro 75 km").assertIsSelected()
        touch(25, off = 6)
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Entro 25 km").assertIsSelected()
    }

    @Test
    fun `with no image the page waits for one, and then says why there is none`() {
        asking = true
        compose.activity.setContent { Sheet(whole = false) }
        compose.waitForIdle()
        assertTrue(has(R.string.radar_page_waiting))
        assertFalse(has(R.string.error_retry))
        here = RadarHere(com.callbackdev.chiaro.domain.RadarAbsence.UNAVAILABLE, null, wet = false)
        asking = false
        compose.waitForIdle()
        assertTrue(has(R.string.radar_page_unavailable))
        tap(R.string.error_retry)
        assertEquals(1, retried)
        here = RadarHere(com.callbackdev.chiaro.domain.RadarAbsence.BLIND, null, wet = false)
        compose.waitForIdle()
        assertTrue(has(R.string.radar_page_blind))
        assertFalse(has(R.string.error_retry))
        assertTrue(has(R.string.radar_site_open))
    }
}
