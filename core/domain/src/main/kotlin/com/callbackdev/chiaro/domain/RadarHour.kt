package com.callbackdev.chiaro.domain

import java.time.Duration
import java.time.Instant
import kotlin.math.abs

/**
 * The radar's last hour around a place (committente, 27 dic 2026; DESIGN §8.3d): thirteen images, one every five minutes (five, one a quarter, outside Italy), the
 * oldest first, the last one the image the page already shows. It says which way the rain is going by showing where
 * it was: nothing between two images, nothing after the last, and a missing one is a hole with its own hour, never
 * the image before it under another hour.
 */
data class RadarHour(val frames: List<Frame>) {

    sealed interface Frame {
        val at: Instant

        /** Asked, or about to be. */
        data class Waiting(override val at: Instant) : Frame

        data class Seen(val area: RadarArea) : Frame {
            override val at: Instant get() = area.at
        }

        /** It did not arrive, or there is none of that hour. */
        data class Missing(override val at: Instant) : Frame
    }

    init {
        val last = frames.last()
        require(last is Frame.Seen && frames.size == last.area.mosaic.hourImages)
    }

    /** The image the hour ends on. */
    val last: RadarArea get() = (frames.last() as Frame.Seen).area

    private val step: Duration get() = last.mosaic.step

    /** Nothing more is on its way. */
    val settled: Boolean get() = frames.none { it is Frame.Waiting }

    /** Whether there is enough of it to see something move: with half of its images or fewer it is jumps. */
    val moves: Boolean get() = settled && 2 * frames.count { it is Frame.Seen } > frames.size

    val missing: Int get() = frames.count { it is Frame.Missing }

    fun areaAt(index: Int): RadarArea? = (frames.getOrNull(index) as? Frame.Seen)?.area

    /** The first image that is there, from [index] on; null past the last. */
    fun from(index: Int): Int? = (index until frames.size).firstOrNull { areaAt(it) != null }

    /** The image that is there nearest to [index]: a finger stops on images only. The last always is there. */
    fun nearest(index: Int): Int = frames.indices.filter { areaAt(it) != null }.minBy { abs(it - index) }

    /** The next image that is there from [index] on one side, past any hole; [index] itself at the end. */
    fun beside(index: Int, forward: Boolean): Int =
        (if (forward) index + 1 until frames.size else index - 1 downTo 0).firstOrNull { areaAt(it) != null } ?: index

    fun with(frame: Frame): RadarHour = RadarHour(frames.map { if (it.at == frame.at) frame else it })

    /** The same hour with nothing more to wait for: what has not arrived is missing. */
    fun settle(): RadarHour = RadarHour(frames.map { if (it is Frame.Waiting) Frame.Missing(it.at) else it })

    /** The same hour asked again: only what did not arrive. */
    fun again(): RadarHour = RadarHour(frames.map { if (it is Frame.Missing) Frame.Waiting(it.at) else it })

    /**
     * The hour that ends on [area], an image one or more steps on, with what is already in hand; a step that was lost on the way is a
     * hole like any other (28 dic 2026: until then one lost step threw the hour away). Null where [area] is not on one of its steps or is of
     * another place, and where too little would be left to see something move.
     */
    fun next(area: RadarArea): RadarHour? {
        val minutes = Duration.between(last.at, area.at).toMinutes()
        val steps = (minutes / step.toMinutes()).toInt()
        if (!settled || !area.isAround(last) || steps !in 1 until frames.size || last.at + step.multipliedBy(steps.toLong()) != area.at) return null
        val lost = (1 until steps).map { Frame.Missing(last.at + step.multipliedBy(it.toLong())) }
        return RadarHour(frames.drop(steps) + lost + Frame.Seen(area)).takeIf { it.moves }
    }

    companion object {
        /**
         * The hour that ends on [last], with everything before it still to ask, at the image's own pace: in Italy five minutes (committente, 29 dic 2026;
         * ten until then, for half the bytes). What moves is smoother: on 499 cores of heavy rain of the summer of 2025 31% had left where they
         * stood after ten minutes, and 12% after five.
         */
        fun endingOn(last: RadarArea): RadarHour = RadarHour(
            (last.mosaic.hourImages - 1 downTo 1).map { Frame.Waiting(last.at - last.mosaic.step.multipliedBy(it.toLong())) } + Frame.Seen(last)
        )
    }
}
