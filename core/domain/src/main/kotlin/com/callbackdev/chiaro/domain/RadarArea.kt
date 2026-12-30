package com.callbackdev.chiaro.domain

import java.time.Instant
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.roundToInt

/** By which of the Protezione Civile's two roads an image came: the same radar, the same moment (29 dic 2026). */
enum class RadarRoad {
    /** The service it offers to other applications, with the rain as it was written. */
    SERVICE,

    /** The files its own site is drawn from, the reserve: the rain in steps of 0.4 mm/h. */
    SITE
}

/**
 * The radar's image around a place (27 dic 2026): [size] by [size] squares of a kilometre, the place in the
 * middle one, the first row the northernmost. In the mosaic's own plane, kilometres east and north of its
 * origin, which is also the plane the borders under it are written in.
 */
class RadarArea(
    val at: Instant,
    val size: Int,
    /** The rain of each square, mm/h, a row after the other; NaN where the radar does not see. */
    private val rain: FloatArray,
    /** Where the place is. */
    val placeEast: Double,
    val placeNorth: Double,
    /** The north-west corner of the first square. */
    val west: Double,
    val north: Double,
    val road: RadarRoad = RadarRoad.SERVICE
) {
    init {
        require(rain.size == size * size)
    }

    /** Kilometres from the place to the image's nearest side. */
    val reachKm: Int get() = size / 2

    fun rainAt(row: Int, column: Int): Float = rain[row * size + column]

    fun isSeen(row: Int, column: Int): Boolean = !rainAt(row, column).isNaN()

    /** Whether the two are around the same place, whatever their hours. */
    fun isAround(other: RadarArea): Boolean = size == other.size && placeEast == other.placeEast && placeNorth == other.placeNorth

    /** Whether it rains at the place by the hero's own rule: in the five kilometres around it ([RadarNow]). */
    fun rainsHere(): Boolean {
        val near = reachKm - 2..reachKm + 2
        return near.any { row -> near.any { column -> isWet(row, column) } }
    }

    /** Whether the radar sees the place at all, on its square or on one beside it: where it does not, no rain is not «dry». */
    val seesPlace: Boolean
        get() = (reachKm - 1..reachKm + 1).any { row -> (reachKm - 1..reachKm + 1).any { column -> isSeen(row, column) } }

    /** Whether some of its squares are out of the radar's sight. */
    val hasBlind: Boolean by lazy { rain.any { it.isNaN() } }

    /** Whether there is rain anywhere in it. */
    fun hasRain(): Boolean = rain.any { it >= RadarNow.WET_MM_PER_HOUR }

    fun isWet(row: Int, column: Int): Boolean = rainAt(row, column) >= RadarNow.WET_MM_PER_HOUR

    /** Whether the two are of one place, as wide as each other or not. */
    fun isOfPlace(other: RadarArea): Boolean = placeEast == other.placeEast && placeNorth == other.placeNorth

    /**
     * Whether a wet square is a rain to speak of and to draw: one lone square is an echo of a hill or of a plane as often as it is a
     * shower. In the five kilometres around the place every one counts, because there the hero's own rule reads it. The words
     * have had this rule since 27 dic 2026 and the picture since the day after: under «no rain seen» a speck was the page contradicting itself.
     */
    fun isRain(row: Int, column: Int): Boolean =
        isWet(row, column) && (isNear(row, column) || beside(row, column, RadarNow.WET_MM_PER_HOUR) >= 2)

    /**
     * Whether a square has the faintest of what the map draws ([RadarBand.VERY_LIGHT]; 30 dic 2026), and nothing more: under the bar of
     * the hero's rule, or a lone square over it with this all around. Three beside it and not two: so faint, a block of squares is something and
     * a line of them is noise. By the place too, where no rule reads it.
     */
    fun isFaint(row: Int, column: Int): Boolean = rainAt(row, column) >= RadarBand.VERY_LIGHT.fromMmPerHour && !isRain(row, column) &&
        beside(row, column, RadarBand.VERY_LIGHT.fromMmPerHour) >= 3

    /** Whether the faintest is all the radar sees at the place, in the five kilometres of [rainsHere]. */
    fun isFaintHere(): Boolean {
        val near = reachKm - 2..reachKm + 2
        return !rainsHere() && near.any { row -> near.any { column -> isFaint(row, column) } }
    }

    private fun isNear(row: Int, column: Int): Boolean = row in reachKm - 2..reachKm + 2 && column in reachKm - 2..reachKm + 2

    /** How many of the eight squares around one have [bar] or more. */
    private fun beside(row: Int, column: Int, bar: Double): Int {
        var count = 0
        for (r in row - 1..row + 1) for (c in column - 1..column + 1) {
            if ((r != row || c != column) && r in 0 until size && c in 0 until size && rainAt(r, c) >= bar) count++
        }
        return count
    }

    /** Two looks at one image from one place are one: the page is not drawn again for them. */
    override fun equals(other: Any?): Boolean = other is RadarArea && at == other.at && isAround(other) &&
        rain.contentEquals(other.rain)

    override fun hashCode(): Int = 31 * at.hashCode() + size
}

/**
 * How hard a square's rain falls. The three in the middle are the ladder every rain of the app climbs (the AMS's: light under 2.5 mm/h, heavy
 * from 7.6); the last is the radar's own (29 dic 2026, the committente): it sees a square kilometre and five minutes where a forecast's
 * hour is a mean, so its heavy had no top and a cloudburst was drawn as any heavy rain. Thirty millimetres an hour is where «nubifragio» is
 * commonly said to begin.
 *
 * The first is the map's alone (30 dic 2026, the committente, under a drizzle that the map left out: 0.21 mm/h): what the radar measures and the
 * hero's rule does not call rain, because one time in five something falls where it is seen (`docs/STATES.md` §11, «The radar's drizzle»). So it is
 * drawn, and never said to be a rain that falls. Under it the image is a haze that covered a third of the image that evening.
 */
enum class RadarBand(val fromMmPerHour: Double) {
    VERY_LIGHT(0.1),
    LIGHT(RadarNow.WET_MM_PER_HOUR),
    MODERATE(WeatherStateEngine.RAIN_LIGHT_MAX_MM),
    HEAVY(WeatherStateEngine.RAIN_MODERATE_MAX_MM),
    VERY_HEAVY(30.0);

    companion object {
        fun of(mmPerHour: Double): RadarBand = entries.last { it == VERY_LIGHT || mmPerHour >= it.fromMmPerHour }
    }
}

/** The image in words: how far the rain is and on which side, how much of it there is, how hard it falls. */
data class RadarAround(
    /** Whole kilometres to the nearest rain, null where there is none in the image. */
    val nearestKm: Int?,
    /** From the place towards it, degrees from the north. */
    val bearing: Int?,
    val extent: Extent,
    val peak: RadarBand,
    /** Whether the radar sees it rain at the place itself ([RadarArea.rainsHere]). */
    val here: Boolean,
    /** The nearest of what is fainter than a rain ([RadarArea.isFaint]), or null: everything above is without it. */
    val faint: Faint? = null
) {
    /** @property here whether it is at the place ([RadarArea.isFaintHere]). */
    data class Faint(val km: Int, val bearing: Int, val here: Boolean)

    /**
     * Whether the words begin with the faint one: it is at the place, or there is no rain, or the rain is well past it. Every rain has a faint edge,
     * a kilometre or two nearer than itself, and that is not another thing to say.
     */
    val tellsFaint: Boolean get() = faint != null && !here && (faint.here || nearestKm == null || faint.km <= nearestKm - APART_KM)

    /** The nearest of what the words speak of. */
    val saidKm: Int? get() = if (tellsFaint) faint?.km else nearestKm

    /** What tells a shower from a front, by the share of the image that is wet. */
    enum class Extent { ISOLATED, SCATTERED, WIDESPREAD }

    companion object {
        /** Under a tenth of the image a few showers, over a third a front or a wide rain: the forecasters' own
         * «isolated» and «widespread» (National Weather Service: 10-20% and over 55%), a little lower
         * because a radar's square is wet or it is not. */
        private const val SCATTERED_SHARE = 0.10
        private const val WIDESPREAD_SHARE = 0.35

        /** A band names the rain only where it is a part of it, never for one square. */
        private const val MODERATE_SHARE = 0.10
        private const val HEAVY_SHARE = 0.02
        /** A cloudburst is small by nature: half of heavy's share, and as many squares. */
        private const val VERY_HEAVY_SHARE = 0.01
        private const val HEAVY_SQUARES = 3

        private const val APART_KM = 10

        fun of(area: RadarArea): RadarAround {
            var nearest = Double.MAX_VALUE
            var towards = 0.0
            var faintest = Double.MAX_VALUE
            var faintTowards = 0.0
            var wet = 0
            var seen = 0
            val atLeast = IntArray(RadarBand.entries.size)
            for (row in 0 until area.size) for (column in 0 until area.size) {
                val east = area.west + column + 0.5 - area.placeEast
                val north = area.north - row - 0.5 - area.placeNorth
                val away = hypot(east, north)
                // The image is a square and its distances are round: a corner is further than what it says it shows.
                if (away > area.reachKm || !area.isSeen(row, column)) continue
                seen++
                if (!area.isRain(row, column)) {
                    if (away < faintest && area.isFaint(row, column)) {
                        faintest = away
                        faintTowards = Math.toDegrees(atan2(east, north))
                    }
                    continue
                }
                wet++
                for (band in 0..RadarBand.of(area.rainAt(row, column).toDouble()).ordinal) atLeast[band]++
                if (away < nearest) {
                    nearest = away
                    towards = Math.toDegrees(atan2(east, north))
                }
            }
            val share = if (seen == 0) 0.0 else wet.toDouble() / seen
            return RadarAround(
                nearestKm = nearest.takeIf { wet > 0 }?.roundToInt(),
                bearing = towards.takeIf { wet > 0 }?.let(::bearing),
                extent = when {
                    share >= WIDESPREAD_SHARE -> Extent.WIDESPREAD
                    share >= SCATTERED_SHARE -> Extent.SCATTERED
                    else -> Extent.ISOLATED
                },
                peak = RadarBand.entries.last { band ->
                    val squares = atLeast[band.ordinal]
                    when (band) {
                        RadarBand.VERY_HEAVY -> squares >= HEAVY_SQUARES && squares >= wet * VERY_HEAVY_SHARE
                        RadarBand.HEAVY -> squares >= HEAVY_SQUARES && squares >= wet * HEAVY_SHARE
                        RadarBand.MODERATE -> squares > 0 && squares >= wet * MODERATE_SHARE
                        RadarBand.LIGHT, RadarBand.VERY_LIGHT -> true
                    }
                },
                here = area.rainsHere(),
                faint = if (faintest == Double.MAX_VALUE) null else Faint(faintest.roundToInt(), bearing(faintTowards), area.isFaintHere())
            )
        }

        private fun bearing(degrees: Double): Int = ((degrees + 360) % 360).roundToInt() % 360
    }
}
