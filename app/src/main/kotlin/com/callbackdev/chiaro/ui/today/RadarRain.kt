package com.callbackdev.chiaro.ui.today

import android.graphics.Bitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.asImageBitmap
import com.callbackdev.chiaro.domain.RadarArea
import com.callbackdev.chiaro.domain.RadarBand
import com.callbackdev.chiaro.domain.RadarTurn
import kotlin.math.sqrt

/**
 * The rain of an image as shapes (29 dic 2026), one for each [RadarBand] and each within the one before it: where it rains at least that
 * hard. In kilometres from the place, east to the right and south down, as the land is ([RadarGround]). Until that day it was a picture of
 * eight pixels a kilometre, whose steps a dense screen showed: a line is sharp at any density, and through the zoom.
 */
internal class RadarPicture(val area: RadarArea, val rain: List<Path>, val unseen: ImageBitmap?) {
    companion object {
        fun of(area: RadarArea) = RadarPicture(area, rainShapes(area), unseenBitmap(area))
    }
}

/** How many points a kilometre the rain is read at between the squares' centres: at twenty-five kilometres one every two dp. */
private const val FINE = 4

/** The squares repeated past the image's edge, so that a rain cut there does not end in sight with a shore of its own. */
private const val BEYOND = 3

/** The most a faint square is drawn as: a hair under the bar of the rain that is said. */
private val JUST_FAINT = sqrt(RadarBand.LIGHT.fromMmPerHour.toFloat()) * 0.999f

internal fun rainShapes(area: RadarArea): List<Path> = rainRings(area).map { rings ->
    Path().apply {
        fillType = PathFillType.EvenOdd
        rings.forEach { ring ->
            for (i in 0 until ring.size / 2) if (i == 0) moveTo(ring[0], ring[1]) else lineTo(ring[2 * i], ring[2 * i + 1])
            close()
        }
    }
}

/** The shapes as their closed rings, to fill even and odd: the points one after the other, east and south of the place by the true north. */
internal fun rainRings(area: RadarArea): List<List<FloatArray>> {
    val side = area.size + 2 * BEYOND
    // The square root brings a cloudburst and a light rain near enough for what lies between them to mean something.
    val root = FloatArray(side * side) { i ->
        val row = (i / side - BEYOND).coerceIn(0, area.size - 1)
        val column = (i % side - BEYOND).coerceIn(0, area.size - 1)
        val rain = area.rainAt(row, column)
        // A lone square is not drawn, as it is not said ([RadarArea.isRain]); within a fainter rain it is as faint as that.
        when {
            rain.isNaN() -> 0f
            rain < RadarBand.VERY_LIGHT.fromMmPerHour || area.isRain(row, column) -> sqrt(rain)
            area.isFaint(row, column) -> minOf(sqrt(rain), JUST_FAINT)
            else -> 0f
        }
    }
    val each = FINE * area.squareKm
    val fine = (side - 1) * each + 1
    val field = between(between(root, side, side, fine, each), side, fine, fine, each)
    // Dry all around, past what is ever seen: every shape closes.
    for (i in 0 until fine) {
        field[i] = 0f
        field[(fine - 1) * fine + i] = 0f
        field[i * fine] = 0f
        field[i * fine + fine - 1] = 0f
    }
    val west = (area.west - area.placeEast + (0.5 - BEYOND) * area.squareKm).toFloat()
    val top = (area.placeNorth - area.north + (0.5 - BEYOND) * area.squareKm).toFloat()
    val next = IntArray(2 * fine * fine) { NONE }
    return RadarBand.entries.map { band ->
        contour(field, fine, sqrt(band.fromMmPerHour.toFloat()), next, west, top).onEach { ring -> ring.turn(area.turn) }
    }
}

/** Points east and south of the place by the plane's north, as they are by the true one. */
private fun FloatArray.turn(by: RadarTurn) {
    if (by == RadarTurn.NONE) return
    for (i in 0 until size / 2) {
        val (east, north) = this[2 * i].toDouble() to -this[2 * i + 1].toDouble()
        this[2 * i] = by.east(east, north).toFloat()
        this[2 * i + 1] = -by.north(east, north).toFloat()
    }
}

/**
 * Each of the [rows] of [values], [columns] long, read at [out] points, [each] of them a square, and laid as a column of the answer: called twice it does both ways. The curve
 * passes through every square's own value and never past two neighbours' (a monotone cubic, its slopes the harmonic mean of the steps at the two
 * sides): a shower is round, and no rain is drawn that the radar did not see, nor any taken away.
 */
private fun between(values: FloatArray, columns: Int, rows: Int, out: Int, each: Int): FloatArray {
    val answer = FloatArray(rows * out)
    val slope = FloatArray(columns)
    for (r in 0 until rows) {
        val at = r * columns
        for (c in 1 until columns - 1) {
            val before = values[at + c] - values[at + c - 1]
            val after = values[at + c + 1] - values[at + c]
            slope[c] = if (before * after <= 0f) 0f else 2 * before * after / (before + after)
        }
        for (i in 0 until out) {
            val c = (i / each).coerceAtMost(columns - 2)
            val t = (i - c * each) / each.toFloat()
            val (a, b) = values[at + c] to values[at + c + 1]
            answer[i * rows + r] = if (a == b) a else {
                val (t2, t3) = t * t to t * t * t
                (2 * t3 - 3 * t2 + 1) * a + (t3 - 2 * t2 + t) * slope[c] + (3 * t2 - 2 * t3) * b + (t3 - t2) * slope[c + 1]
            }
        }
    }
    return answer
}

private const val NONE = -1

/**
 * The line at [level] around everything at or over it (marching squares), as closed rings to fill even and odd. [field] is [side] points a side, and dry on its
 * edge. A crossing is named by the step it is on: along a row the number of its first point, along a column that and [side]²; [next] is where
 * the line goes from each, given empty and left empty.
 */
private fun contour(field: FloatArray, side: Int, level: Float, next: IntArray, west: Float, top: Float): List<FloatArray> {
    val down = side * side
    val starts = ArrayList<Int>()
    val steps = IntArray(4)
    val wet = BooleanArray(4)
    for (r in 0 until side - 1) for (c in 0 until side - 1) {
        val i = r * side + c
        // Clockwise from the upper left, and the steps between each corner and the one after it.
        wet[0] = field[i] >= level
        wet[1] = field[i + 1] >= level
        wet[2] = field[i + side + 1] >= level
        wet[3] = field[i + side] >= level
        val count = wet.count { it }
        if (count == 0 || count == 4) continue
        steps[0] = i
        steps[1] = down + i + 1
        steps[2] = i + side
        steps[3] = down + i
        // The line enters where wet turns dry and leaves where dry turns wet: the square beyond the step sees them the other way round, and goes on.
        val saddle = count == 2 && wet[0] == wet[2]
        val joined = saddle && (field[i] + field[i + 1] + field[i + side] + field[i + side + 1]) / 4 >= level
        for (e in 0 until 4) {
            if (!wet[e] || wet[(e + 1) % 4]) continue
            val out = when {
                !saddle -> (1..3).first { k -> !wet[(e + k) % 4] && wet[(e + k + 1) % 4] }
                joined -> 1
                else -> 3
            }
            next[steps[e]] = steps[(e + out) % 4]
            starts += steps[e]
        }
    }
    val rings = ArrayList<FloatArray>()
    var points = FloatArray(256)
    for (start in starts) {
        var at = start
        var count = 0
        while (next[at] != NONE) {
            val along = at < down
            val i = if (along) at else at - down
            val a = field[i]
            val t = (level - a) / (field[if (along) i + 1 else i + side] - a)
            if (count + 2 > points.size) points = points.copyOf(points.size * 2)
            points[count++] = west + (i % side + if (along) t else 0f) / FINE
            points[count++] = top + (i / side + if (along) 0f else t) / FINE
            at = next[at].also { next[at] = NONE }
        }
        if (count > 0) rings += points.copyOf(count)
    }
    return rings
}

/** Where the radar does not see, a pixel a square: the shape of the stripes. Null where it sees everything. */
internal fun unseenBitmap(area: RadarArea): ImageBitmap? {
    if (!area.hasBlind) return null
    val pixels = IntArray(area.size * area.size) { if (area.isSeen(it / area.size, it % area.size)) 0 else -1 }
    return Bitmap.createBitmap(pixels, area.size, area.size, Bitmap.Config.ARGB_8888).asImageBitmap()
}
