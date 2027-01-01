package com.callbackdev.chiaro.ui.today

import android.content.Context
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.retain.RetainObserver
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.callbackdev.chiaro.R
import com.callbackdev.chiaro.domain.RadarArea
import com.callbackdev.chiaro.domain.RadarHour
import com.callbackdev.chiaro.ui.theme.ChiaroMotion
import com.callbackdev.chiaro.ui.theme.reducedMotion
import com.callbackdev.chiaro.ui.theme.reflowForText
import com.callbackdev.chiaro.ui.theme.tabular
import java.time.Duration
import java.time.Instant
import kotlin.math.roundToInt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

/**
 * The radar's page in motion (committente, 27 dic 2026; DESIGN §8.3d): which image it shows, the hour before it when the
 * reader has asked for it, and the one lap it plays. Kept across a rotation or an unfolding, so that what was
 * downloaded is not downloaded again, and gone with the page, its requests too.
 */
@Stable
internal class RadarMotion(view: RadarView) : RetainObserver {

    /** The last image there is: what the sentence speaks of, and what an image's age is counted from. */
    var latest by mutableStateOf(view)
        private set

    /** The image the page stands on: the last, or the one the hour in hand ends on, which may be behind it. */
    var view by mutableStateOf(view)
        private set

    /** Null until it is asked for. */
    var hour by mutableStateOf<RadarHour?>(null)
        private set

    var index by mutableIntStateOf(view.area.mosaic.hourImages - 1)
        private set

    var playing by mutableStateOf(false)
        private set

    /** The place of the last image on the track: thirteen of them in Italy, five elsewhere. */
    val last: Int get() = view.area.mosaic.hourImages - 1

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var asking: Job? = null

    val loading: Boolean get() = hour?.settled == false
    val ready: Boolean get() = hour?.moves == true

    /** The hour was asked for and too little of it came. */
    val failed: Boolean get() = hour?.let { it.settled && !it.moves } == true

    val area: RadarArea get() = hour?.areaAt(index) ?: view.area

    /** Asks for the hour, or for what did not arrive of it, and plays it when it is there. */
    fun ask(load: (RadarHour) -> Flow<RadarHour>, play: Boolean) {
        val wanted = hour?.again() ?: RadarHour.endingOn(view.area)
        hour = wanted
        asking?.cancel()
        asking = scope.launch {
            // Whatever goes wrong on the way is images that did not arrive, never a crash.
            load(wanted).catch { }.collect { hour = it }
            hour = hour?.settle()
            if (play && ready) play()
        }
    }

    /** Back to the still page, and the requests are dropped. */
    fun forget() {
        asking?.cancel()
        hour = null
        view = latest
        index = last
        playing = false
    }

    /** From where it stands, or from the start when it stands at the end ([lap]). */
    fun play() {
        playing = ready
    }

    fun pause() {
        playing = false
    }

    fun goTo(image: Int) {
        playing = false
        index = image
    }

    /**
     * One lap: a clean cut from an image to the next, because nobody has seen the rain half way between the two. The first stays
     * longer, for the eye to take in that the page has gone back an hour; it stops on the last, and starts again only by hand.
     * No image is gone to before it is [drawn]: a map with its rain still to come would be a dry one under that hour.
     */
    suspend fun lap(drawn: suspend (RadarArea) -> Unit) {
        var started = index != last
        while (playing) {
            val hour = hour ?: return
            val next = hour.from(if (started) index + 1 else 0)
            if (next == null) {
                playing = false
                return
            }
            if (started) delay(if (index == hour.from(0)) FIRST_MS else if (hour.frames.size > FEW) IMAGE_MS else FEW_MS)
            hour.areaAt(next)?.let { drawn(it) }
            // Stopped meanwhile, by the button or by a finger on another image, which this one must not take the page from
            // (28 dic 2026: the composition hears of it a frame later); or the hour moved on by a step ([follow]), and
            // what was the next image has another place in it.
            if (!playing || this.hour !== hour) continue
            started = true
            index = next
        }
    }

    /**
     * A new image has come while the page was open, or a wider one of the same moment. With no hour asked for, the page goes to it. An hour
     * moves on by a step with nothing to download, under the image the reader is looking at. A step lost on the way does not throw it
     * away ([RadarHour.next]). While it is still arriving it waits, the page saying how far behind it stands; half an hour behind,
     * or at another place, the page is still again.
     */
    fun follow(fresh: RadarView) {
        if (fresh == latest) return
        val same = fresh.area.isOfPlace(latest.area)
        // An older image, or a narrower one of the same moment, has nothing to add to the one in hand.
        if (same && (fresh.area.at < latest.area.at || fresh.area.at == latest.area.at && fresh.area.size < latest.area.size)) return
        latest = fresh
        val held = hour?.takeUnless { failed }
        if (same && held != null && fresh.area.size <= held.last.size) {
            val next = held.next(fresh.area)
            if (next != null) {
                val steps = (Duration.between(held.last.at, fresh.area.at).toMinutes() / fresh.area.mosaic.step.toMinutes()).toInt()
                hour = next
                view = fresh
                if (index != last) index = next.nearest(maxOf(0, index - steps))
                return
            }
            if (Duration.between(held.last.at, fresh.area.at) < HELD) return
        }
        forget()
    }

    override fun onRetained() = Unit
    override fun onEnteredComposition() = Unit
    override fun onExitedComposition() = Unit
    override fun onRetired() = scope.cancel()
    override fun onUnused() = scope.cancel()

    companion object {
        /** Past this without a step to go on with, an hour is of another moment than the page's sentence. */
        val HELD: Duration = Duration.ofMinutes(30)

        /** Thirteen images in four seconds and a half; seven of them had half a second each. */
        const val IMAGE_MS = 300L
        const val FIRST_MS = 1_000L

        /** Out of Italy they are five (31 dic 2026), a quarter of an hour apart: from one to the next the rain has gone eight to twelve kilometres, and the eye has to find it again. */
        const val FEW_MS = 700L
        private const val FEW = 7
    }
}

/**
 * Under the image: its hour, always there, and the way to see it move. The track with its ticks stands from the start, so
 * that nothing on the page moves when the hour is asked for: its ticks fill as the images arrive, and that is all the waiting
 * there is to see.
 */
@Composable
internal fun RadarHourControls(motion: RadarMotion, timeOf: (Instant) -> String, onAsk: () -> Unit, modifier: Modifier = Modifier) {
    val reduced = reducedMotion()
    Column(modifier.fillMaxWidth()) {
        if (reflowForText()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ImageHour(motion, timeOf)
                HourButton(motion, reduced, onAsk)
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                ImageHour(motion, timeOf, Modifier.weight(1f))
                HourButton(motion, reduced, onAsk)
            }
        }
        HourTrack(motion.hour ?: RadarHour.endingOn(motion.view.area), motion, timeOf, onAsk)
    }
}

/** «16:20» over «30 minuti prima»: the image's own hour, and how far back it is from the last there is, which an hour kept open may not have. */
@Composable
private fun ImageHour(motion: RadarMotion, timeOf: (Instant) -> String, modifier: Modifier = Modifier) {
    val before = Duration.between(motion.area.at, motion.latest.area.at).toMinutes().toInt()
    Column(modifier) {
        Text(timeOf(motion.area.at), style = MaterialTheme.typography.titleLarge.tabular())
        val told = motion.loading || motion.failed
        Text(
            when {
                motion.loading -> stringResource(R.string.radar_hour_loading)
                motion.failed -> stringResource(R.string.radar_hour_failed)
                before == 0 -> stringResource(R.string.radar_hour_latest)
                before == 60 -> stringResource(R.string.radar_hour_ago)
                else -> stringResource(R.string.radar_hour_minutes, before)
            },
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            // Said aloud when it is about the reader's own ask, never at every image of the lap.
            modifier = if (told) Modifier.semantics { liveRegion = LiveRegionMode.Polite } else Modifier
        )
    }
}

/** One button whose word is what a tap does now. With motion off the hour is asked for and never plays: the track is the way through it. */
@Composable
private fun HourButton(motion: RadarMotion, reduced: Boolean, onAsk: () -> Unit) {
    if (reduced && motion.ready) return
    val play = Icons.Filled.PlayArrow
    val (icon, word) = when {
        motion.loading -> Icons.Outlined.Close to R.string.action_cancel
        motion.failed -> Icons.Outlined.Refresh to R.string.error_retry
        motion.hour == null -> play.takeUnless { reduced } to R.string.radar_hour_show
        motion.playing -> ImageVector.vectorResource(R.drawable.ic_pause) to R.string.radar_hour_pause
        motion.index == motion.last -> play to R.string.radar_hour_replay
        else -> play to R.string.radar_hour_resume
    }
    FilledTonalButton(
        onClick = {
            when {
                motion.loading -> motion.forget()
                motion.hour == null || motion.failed -> onAsk()
                motion.playing -> motion.pause()
                else -> motion.play()
            }
        },
        contentPadding = if (icon != null) ButtonDefaults.ButtonWithIconContentPadding else ButtonDefaults.ContentPadding
    ) {
        if (icon != null) Icon(icon, contentDescription = null, modifier = Modifier.padding(end = ButtonDefaults.IconSpacing).size(ButtonDefaults.IconSize))
        Text(stringResource(word), softWrap = false)
    }
}

/**
 * The hour as thirteen ticks and a mark that stands on one of them, never between two. A tick is full when its image is there, faint
 * until it is, and an empty ring when it did not come; the finger goes to the nearest there is. Touched before the hour has been
 * asked for, it asks.
 */
@Composable
private fun HourTrack(hour: RadarHour, motion: RadarMotion, timeOf: (Instant) -> String, onAsk: () -> Unit) {
    val context = LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val reduced = reducedMotion()
    val latest by rememberUpdatedState(hour)
    val live = hour.moves
    fun goTo(image: Int) {
        if (image != motion.index) haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
        motion.goTo(image)
    }
    val filled = hour.frames.map { frame ->
        animateFloatAsState(if (frame is RadarHour.Frame.Seen) 1f else 0f, ChiaroMotion.spatialFast(reduced), label = "tick").value
    }
    val touch = remember { MutableInteractionSource() }
    val focused by touch.collectIsFocusedAsState()
    val ask by rememberUpdatedState(onAsk)
    val name = stringResource(R.string.radar_hour_track)
    val gone = if (hour.missing == 0) "" else pluralStringResource(R.plurals.radar_hour_missing, hour.missing, hour.missing)
    val gestures = if (!live) Modifier.pointerInput(motion) { detectTapGestures { if (motion.hour == null) ask() } } else Modifier
        .pointerInput(Unit) {
            fun at(x: Float) = latest.nearest(imageAt(x, size.width.toFloat(), TrackInset.toPx(), latest.frames.size - 1))
            detectHorizontalDragGestures(onDragStart = { goTo(at(it.x)) }) { change, _ ->
                change.consume()
                goTo(at(change.position.x))
            }
        }
        .pointerInput(Unit) {
            detectTapGestures { goTo(latest.nearest(imageAt(it.x, size.width.toFloat(), TrackInset.toPx(), latest.frames.size - 1))) }
        }
        .onKeyEvent { event ->
            val forward = when (event.key) {
                Key.DirectionRight -> true
                Key.DirectionLeft -> false
                else -> return@onKeyEvent false
            }
            if (event.type == KeyEventType.KeyDown) goTo(latest.beside(motion.index, forward))
            true
        }
        .focusable(interactionSource = touch)
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(TrackHeight)
            // Before the hour is there the button says it all, and a control that does nothing is not one.
            .then(if (!live) Modifier else Modifier.semantics {
                contentDescription = if (gone.isEmpty()) name else "$name. $gone"
                stateDescription = imageState(context, motion.area, timeOf)
                progressBarRangeInfo = ProgressBarRangeInfo(motion.index.toFloat(), 0f..motion.last.toFloat(), motion.last - 1)
                setProgress { target ->
                    // A step onto a hole goes past it: the nearest image would be the one it starts from.
                    val to = target.roundToInt().coerceIn(0, motion.last)
                    val image = latest.nearest(to).takeIf { it != motion.index } ?: latest.beside(motion.index, to > motion.index)
                    (to != motion.index).also { if (it) motion.goTo(image) }
                }
            })
            .then(gestures)
    ) {
        val inset = TrackInset.toPx()
        val step = (size.width - 2 * inset) / motion.last
        fun spot(i: Int) = Offset(inset + i * step, size.height / 2)
        val ring = Tick.toPx() / 2
        for (i in 0 until motion.last) {
            // The line stops short of the ticks, so that an empty one is seen to be empty.
            val gap = ring + 4.dp.toPx()
            val passed = live && i < motion.index
            drawLine(
                if (passed) scheme.primary else scheme.outlineVariant,
                spot(i) + Offset(gap, 0f), spot(i + 1) - Offset(gap, 0f), 2.dp.toPx(), StrokeCap.Round
            )
        }
        hour.frames.forEachIndexed { i, frame ->
            when (frame) {
                is RadarHour.Frame.Missing -> drawCircle(scheme.outline, ring - 0.75.dp.toPx(), spot(i), style = Stroke(1.5.dp.toPx()))
                else -> {
                    drawCircle(scheme.outlineVariant, ring * 0.6f, spot(i))
                    drawCircle(scheme.primary, ring * filled[i], spot(i))
                }
            }
        }
        if (focused) drawCircle(scheme.primary, Thumb.toPx() / 2 + 4.dp.toPx(), spot(motion.index), alpha = 0.24f)
        drawCircle(scheme.primary, Thumb.toPx() / 2, spot(motion.index))
    }
}

/** The tick under [x] on a track [width] wide with [inset] at each end, whose last one is [last]. */
internal fun imageAt(x: Float, width: Float, inset: Float, last: Int): Int =
    ((x - inset) / (width - 2 * inset) * last).roundToInt().coerceIn(0, last)

/** «16:20, precipitazioni sul luogo»: what the image says to who does not see it. */
internal fun imageState(context: Context, area: RadarArea, timeOf: (Instant) -> String): String = context.getString(
    when {
        area.rainsHere() -> R.string.radar_hour_wet
        area.isFaintHere() -> R.string.radar_hour_faint
        area.seesPlace -> R.string.radar_hour_dry
        else -> R.string.radar_hour_blind
    },
    timeOf(area.at)
)

private val TrackHeight = 48.dp
/** Half the mark: at the ends it stands whole, flush with the image's sides. */
private val TrackInset = 10.dp
private val Thumb = 20.dp
private val Tick = 8.dp
