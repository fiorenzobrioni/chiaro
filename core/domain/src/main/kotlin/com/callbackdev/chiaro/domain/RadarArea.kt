package com.callbackdev.chiaro.domain

import java.time.Duration
import java.time.Instant
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

/** By which of the Protezione Civile's two roads an image came: the same radar, the same moment (29 dic 2026). */
enum class RadarRoad {
    /** The service it offers to other applications, with the rain as it was written. */
    SERVICE,

    /** The files its own site is drawn from, the reserve: the rain in steps of 0.4 mm/h. */
    SITE
}

/**
 * Which of the two radars' images one is (31 dic 2026): each has its own plane, kilometres east and north of its own origin, so that the same two
 * numbers are two places far apart in the two of them; and its own pace.
 */
enum class RadarMosaic(
    /** From an image to the next. */
    val step: Duration,
    /** How old an image may be and still speak of now. */
    val maxAge: Duration
) {
    /** The Protezione Civile's: the transverse Mercator on 42° N, 12.5° E, a square a kilometre. Its age is the one its rule was measured with. */
    ITALY(Duration.ofMinutes(5), Duration.ofMinutes(25)),

    /**
     * EUMETNET OPERA's, the rest of Europe's: the Lambert equal-area on 55° N, 10° E, from the image's north-west corner, a square every two kilometres. An
     * image comes out thirteen minutes after its hour and the next a quarter later: the newest there is may be 28 minutes old.
     */
    EUROPE(Duration.ofMinutes(15), Duration.ofMinutes(30));

    /** The images of an hour, both its ends included. */
    val hourImages: Int = (60 / step.toMinutes()).toInt() + 1
}

/**
 * The radar's image around a place (27 dic 2026): [size] by [size] squares of [squareKm] kilometres, the place in the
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
    val road: RadarRoad = RadarRoad.SERVICE,
    val mosaic: RadarMosaic = RadarMosaic.ITALY,
    val squareKm: Int = 1,
    /** Kilometres from the place that the image answers for. Of a turned one there are squares beyond, for the corners of what is shown. */
    val reachKm: Int = size / 2 * squareKm,
    /** Where the true north is, in degrees clockwise from the plane's: 13 in Lisbon, by the Lambert of [RadarMosaic.EUROPE]. */
    val turn: RadarTurn = RadarTurn.NONE
) {
    init {
        require(rain.size == size * size)
    }

    /** The place's own square, in its row and in its column. */
    private val middle = size / 2

    /** The squares each way that are «at the place»: the five kilometres by five the rule was measured on, six by six where a square is two. */
    private val here = middle - 2 / squareKm..middle + 2 / squareKm

    fun rainAt(row: Int, column: Int): Float = rain[row * size + column]

    fun isSeen(row: Int, column: Int): Boolean = !rainAt(row, column).isNaN()

    /** Whether the two are around the same place, whatever their hours. */
    fun isAround(other: RadarArea): Boolean = size == other.size && isOfPlace(other)

    /** Whether it rains at the place by the hero's own rule: in the five kilometres around it ([RadarNow]). */
    fun rainsHere(): Boolean = here.any { row -> here.any { column -> isRain(row, column) } }

    /** Whether the radar sees the place at all, on its square or on one beside it: where it does not, no rain is not «dry». */
    val seesPlace: Boolean
        get() = (middle - 1..middle + 1).any { row -> (middle - 1..middle + 1).any { column -> isSeen(row, column) } }

    /**
     * What the image says of the place itself; null where it does not see it. A lone square that the map does not draw is not a rain here either
     * ([isRain]; in Italy every one by the place counts): the top cannot say that the radar sees it over a map with nothing on it.
     */
    fun sight(): RadarSight? = if (!seesPlace) null else RadarSight(
        at,
        hereMmPerHour = rainAt(middle, middle).takeUnless { it.isNaN() }?.let { if (isLone(middle, middle)) 0.0 else it.toDouble() },
        nearMmPerHour = here.flatMap { row -> here.map { column -> if (isLone(row, column)) 0f else rainAt(row, column) } }
            .filterNot { it.isNaN() }.maxOrNull()?.toDouble() ?: 0.0,
        mosaic = mosaic
    )

    private fun isLone(row: Int, column: Int): Boolean = isWet(row, column) && !isRain(row, column)

    /** Whether some of its squares are out of the radar's sight. */
    val hasBlind: Boolean by lazy { rain.any { it.isNaN() } }

    /** Whether there is rain anywhere in it. */
    fun hasRain(): Boolean = rain.any { it >= RadarNow.WET_MM_PER_HOUR }

    fun isWet(row: Int, column: Int): Boolean = rainAt(row, column) >= RadarNow.WET_MM_PER_HOUR

    /** Whether the two are of one place, as wide as each other or not. */
    fun isOfPlace(other: RadarArea): Boolean = mosaic == other.mosaic && placeEast == other.placeEast && placeNorth == other.placeNorth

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
        return !rainsHere() && here.any { row -> here.any { column -> isFaint(row, column) } }
    }

    /**
     * The same image for the eye and for the words, of a mosaic that leaves the marks of what is on the ground (31 dic 2026; [RadarMosaic.EUROPE] alone: Italy's
     * is given back as it is). Two of them, the «speckle» every radar network cleans, each on a single square:
     *
     * - **a hole in a rain**, dry with all eight around it wet: a mast or a wind turbine masked in the data. In 122 images one square in a
     *   thousand made 44% of the holes, and was one more often than not. It takes the lowest of its eight neighbours';
     * - **a cloudburst by itself**, with fewer than two neighbours of a heavy rain: 7% of the squares over thirty millimetres. It is as hard as the second of its
     *   neighbours.
     */
    fun mended(): RadarArea {
        if (mosaic == RadarMosaic.ITALY) return this
        val out = rain.copyOf()
        val around = FloatArray(8)
        for (row in 1 until size - 1) for (column in 1 until size - 1) {
            val own = rainAt(row, column)
            if (own.isNaN() || own >= RadarBand.VERY_LIGHT.fromMmPerHour && own < RadarBand.VERY_HEAVY.fromMmPerHour) continue
            var i = 0
            for (r in row - 1..row + 1) for (c in column - 1..column + 1) if (r != row || c != column) around[i++] = rainAt(r, c).takeUnless { it.isNaN() } ?: 0f
            around.sort()
            if (own < RadarBand.VERY_LIGHT.fromMmPerHour) {
                if (around[0] >= RadarNow.WET_MM_PER_HOUR) out[row * size + column] = around[0]
            } else if (around[6] < RadarBand.HEAVY.fromMmPerHour) {
                out[row * size + column] = around[6]
            }
        }
        return RadarArea(at, size, out, placeEast, placeNorth, west, north, road, mosaic, squareKm, reachKm, turn)
    }

    /** On a mosaic of two kilometres a lone square is an echo by the place too: around Budapest's airport they were four in five of what it saw (`docs/STATES.md` §11). */
    private fun isNear(row: Int, column: Int): Boolean = mosaic == RadarMosaic.ITALY && row in here && column in here

    /** The middle of a square, kilometres east and north of the place, by the true north. */
    fun eastOf(row: Int, column: Int): Double = turn.east(west + (column + 0.5) * squareKm - placeEast, north - (row + 0.5) * squareKm - placeNorth)

    fun northOf(row: Int, column: Int): Double = turn.north(west + (column + 0.5) * squareKm - placeEast, north - (row + 0.5) * squareKm - placeNorth)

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

/** How far a plane's north is from the true one at a place, and what is east and north of it by the true one. */
class RadarTurn(val degrees: Double) {
    private val cos = cos(Math.toRadians(degrees))
    private val sin = sin(Math.toRadians(degrees))

    fun east(planeEast: Double, planeNorth: Double): Double = planeEast * cos - planeNorth * sin
    fun north(planeEast: Double, planeNorth: Double): Double = planeEast * sin + planeNorth * cos

    /** And back: the plane's east and north of what is [east] and [north] by the true one. */
    fun planeEast(east: Double, north: Double): Double = east * cos + north * sin
    fun planeNorth(east: Double, north: Double): Double = north * cos - east * sin

    /** How far along the plane's axes the corner reaches of a square seen [half] each way with its north up. */
    fun cornerOf(half: Double): Double = half * (abs(cos) + abs(sin))

    override fun equals(other: Any?): Boolean = other is RadarTurn && degrees == other.degrees
    override fun hashCode(): Int = degrees.hashCode()

    companion object {
        /** Italy's mosaic is drawn as it is: its plane leans four degrees at the most, at the country's western edge. */
        val NONE = RadarTurn(0.0)
    }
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
    /** Whether there is something fainter than a rain ([RadarArea.isFaint]): the map draws it, and everything above is without it. */
    val faint: Boolean = false
) {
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

        fun of(area: RadarArea): RadarAround {
            var nearest = Double.MAX_VALUE
            var towards = 0.0
            var faint = false
            var wet = 0
            var seen = 0
            val atLeast = IntArray(RadarBand.entries.size)
            for (row in 0 until area.size) for (column in 0 until area.size) {
                val east = area.eastOf(row, column)
                val north = area.northOf(row, column)
                val away = hypot(east, north)
                // The image is a square and its distances are round: a corner is further than what it says it shows.
                if (away > area.reachKm || !area.isSeen(row, column)) continue
                seen++
                if (!area.isRain(row, column)) {
                    faint = faint || area.isFaint(row, column)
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
                bearing = towards.takeIf { wet > 0 }?.let { ((it + 360) % 360).roundToInt() % 360 },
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
                faint = faint
            )
        }
    }
}
