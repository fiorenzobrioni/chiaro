package com.callbackdev.chiaro.domain

import java.time.Duration
import java.time.Instant
import kotlin.math.abs

/**
 * The radar's last hour around a place (committente, 27 dic 2026; DESIGN §8.3d): [COUNT] images, one every [STEP], the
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
        require(frames.size == COUNT && frames.last() is Frame.Seen)
    }

    /** The image the hour ends on. */
    val last: RadarArea get() = (frames.last() as Frame.Seen).area

    /** Nothing more is on its way. */
    val settled: Boolean get() = frames.none { it is Frame.Waiting }

    /** Whether there is enough of it to see something move: with fewer than [ENOUGH] images it is jumps. */
    val moves: Boolean get() = settled && frames.count { it is Frame.Seen } >= ENOUGH

    val missing: Int get() = frames.count { it is Frame.Missing }

    fun areaAt(index: Int): RadarArea? = (frames.getOrNull(index) as? Frame.Seen)?.area

    /** The first image that is there, from [index] on; null past the last. */
    fun from(index: Int): Int? = (index until COUNT).firstOrNull { areaAt(it) != null }

    /** The image that is there nearest to [index]: a finger stops on images only. The last always is there. */
    fun nearest(index: Int): Int = frames.indices.filter { areaAt(it) != null }.minBy { abs(it - index) }

    /** The next image that is there from [index] on one side, past any hole; [index] itself at the end. */
    fun beside(index: Int, forward: Boolean): Int =
        (if (forward) index + 1 until COUNT else index - 1 downTo 0).firstOrNull { areaAt(it) != null } ?: index

    fun with(frame: Frame): RadarHour = RadarHour(frames.map { if (it.at == frame.at) frame else it })

    /** The same hour with nothing more to wait for: what has not arrived is missing. */
    fun settle(): RadarHour = RadarHour(frames.map { if (it is Frame.Waiting) Frame.Missing(it.at) else it })

    /** The same hour asked again: only what did not arrive. */
    fun again(): RadarHour = RadarHour(frames.map { if (it is Frame.Missing) Frame.Waiting(it.at) else it })

    /** The hour one image later, when [area] is the next one: everything in it is already in hand. Null when it is not. */
    fun next(area: RadarArea): RadarHour? =
        if (settled && area.at == last.at + STEP && area.isAround(last)) RadarHour(frames.drop(1) + Frame.Seen(area)) else null

    companion object {
        /**
         * Ten minutes and not the radar's five, which would cost twice as much: at 50 km/h a rain moves 8 km between two images,
         * eight squares, and the eye joins them.
         */
        val STEP: Duration = Duration.ofMinutes(10)

        const val COUNT = 7

        const val ENOUGH = 4

        /** The hour that ends on [last], with everything before it still to ask. */
        fun endingOn(last: RadarArea): RadarHour = RadarHour(
            (COUNT - 1 downTo 1).map { Frame.Waiting(last.at - STEP.multipliedBy(it.toLong())) } + Frame.Seen(last)
        )
    }
}
