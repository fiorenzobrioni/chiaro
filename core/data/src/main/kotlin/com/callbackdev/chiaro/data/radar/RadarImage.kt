package com.callbackdev.chiaro.data.radar

import com.callbackdev.chiaro.domain.RadarArea
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.time.Instant
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/**
 * The radar's image as the Protezione Civile writes it, a GeoTIFF of one 32-bit float a square
 * kilometre, mm/h (27 dic 2026), read a few rows at a time: the directory says where each strip is,
 * and a place needs five of the 1 400. Android has no TIFF reader, and this one reads this file and no other:
 * anything it does not expect is null, and then there is no radar.
 */
internal class RadarImage private constructor(
    private val width: Int,
    private val height: Int,
    private val compressed: Boolean,
    private val offsets: IntArray,
    private val sizes: IntArray,
    private val left: Double,
    private val top: Double,
    private val metres: Double
) {
    /** The place's square, or null outside the mosaic (with the two squares around it that are read). */
    fun cellOf(lat: Double, lon: Double): Pair<Int, Int>? {
        val (x, y) = project(lat, lon)
        val column = floor((x - left) / metres).toInt()
        val row = floor((top - y) / metres).toInt()
        return (row to column).takeIf { row in REACH until height - REACH && column in REACH until width - REACH }
    }

    /** The rows within [reach] squares of [row], as far as the mosaic goes. */
    private fun rowsAround(row: Int, reach: Int): IntRange = maxOf(0, row - reach)..minOf(height - 1, row + reach)

    /** The bytes of the rows around [row], one after the other in the file; null if they are not. */
    fun bytesAround(row: Int, reach: Int = REACH): IntRange? {
        val rows = rowsAround(row, reach)
        if (rows.zipWithNext().any { (a, b) -> offsets[b] < offsets[a] + sizes[a] }) return null
        return offsets[rows.first] until offsets[rows.last] + sizes[rows.last]
    }

    /** What is around a square: rows that do not read are not a place the radar does not see. */
    sealed interface Cells {
        /** The square's own rain, null where only its neighbours are seen, and the heaviest of the five by five. */
        data class Seen(val here: Double?, val near: Double) : Cells

        /** None of the nine nearest squares is seen. */
        data object Unseen : Cells
        data object Unreadable : Cells
    }

    /** The squares within [reach] of a square, from the [bytes] of [bytesAround] with [bytesReach]: a row after
     * the other, NaN where the radar does not see or the mosaic ends; null where the rows do not read. */
    private fun squares(bytes: ByteArray, bytesReach: Int, row: Int, column: Int, reach: Int): FloatArray? {
        val side = 2 * reach + 1
        val out = FloatArray(side * side) { Float.NaN }
        val base = offsets[rowsAround(row, bytesReach).first]
        for (r in rowsAround(row, reach)) {
            val from = offsets[r] - base
            if (from + sizes[r] > bytes.size) return null
            val strip = bytes.copyOfRange(from, from + sizes[r])
            val raw = if (compressed) unpack(strip, width * 4) ?: return null else strip
            if (raw.size < width * 4) return null
            val floats = ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN).asFloatBuffer()
            for (c in maxOf(0, column - reach)..minOf(width - 1, column + reach)) {
                val rain = floats[c]
                if (rain.isFinite() && rain >= 0f) out[(r - row + reach) * side + c - column + reach] = rain
            }
        }
        return out
    }

    /** What the radar saw around a square, from the [bytes] of [bytesAround] with [bytesReach]. */
    fun read(bytes: ByteArray, row: Int, column: Int, bytesReach: Int = REACH): Cells {
        val seen = squares(bytes, bytesReach, row, column, REACH) ?: return Cells.Unreadable
        val side = 2 * REACH + 1
        val nearest = (REACH - 1..REACH + 1).flatMap { r -> (REACH - 1..REACH + 1).map { c -> seen[r * side + c] } }
        if (nearest.all { it.isNaN() }) return Cells.Unseen
        return Cells.Seen(
            here = seen[REACH * side + REACH].takeUnless { it.isNaN() }?.toDouble(),
            near = seen.filterNot { it.isNaN() }.max().toDouble()
        )
    }

    /** The image of [reach] kilometres around a place, from the same [bytes]. */
    fun area(bytes: ByteArray, row: Int, column: Int, reach: Int, lat: Double, lon: Double, at: Instant): RadarArea? {
        val (x, y) = project(lat, lon)
        return RadarArea(
            at = at, size = 2 * reach + 1, rain = squares(bytes, reach, row, column, reach) ?: return null,
            placeEast = x / 1000, placeNorth = y / 1000,
            west = (left + (column - reach) * metres) / 1000, north = (top - (row - reach) * metres) / 1000
        )
    }

    companion object {
        /** Two squares each way: the five by five the rule was measured on. */
        const val REACH = 2

        /** The first bytes: the byte order, the magic number and where the directory is. */
        const val HEADER = 8

        /** Where the directory starts, from the file's first [HEADER] bytes. */
        fun directoryAt(header: ByteArray): Int? {
            if (header.size < HEADER || header[0] != 'I'.code.toByte() || header[1] != 'I'.code.toByte()) return null
            val b = ByteBuffer.wrap(header).order(ByteOrder.LITTLE_ENDIAN)
            return b.getInt(4).takeIf { b.getShort(2).toInt() == 42 && it >= HEADER }
        }

        /** The directory and its tables, from [at] to the file's end ([tail]). */
        fun of(tail: ByteArray, at: Int): RadarImage? = runCatching {
            val b = ByteBuffer.wrap(tail).order(ByteOrder.LITTLE_ENDIAN)
            val tags = (0 until (b.getShort(0).toInt() and 0xFFFF)).associate { i ->
                val entry = 2 + i * 12
                (b.getShort(entry).toInt() and 0xFFFF) to entry
            }
            fun count(tag: Int) = b.getInt(tags.getValue(tag) + 4)
            fun short(tag: Int, default: Int): Int =
                tags[tag]?.let { b.getShort(it + 8).toInt() and 0xFFFF } ?: default
            fun table(tag: Int): Int = b.getInt(tags.getValue(tag) + 8) - at
            fun ints(tag: Int): IntArray {
                val from = table(tag)
                return IntArray(count(tag)) { b.getInt(from + it * 4) }
            }
            fun doubles(tag: Int): DoubleArray {
                val from = table(tag)
                return DoubleArray(count(tag)) { b.getDouble(from + it * 8) }
            }
            val scale = doubles(33550)
            val tie = doubles(33922)
            val centre = doubles(34736)
            val height = short(257, 0)
            val known = short(258, 0) == 32 && short(339, 0) == 3 && short(277, 1) == 1 && short(278, 0) == 1 &&
                short(317, 1) == 1 && short(259, 1) in setOf(1, 5) && scale[0] == scale[1] && scale[0] > 0 &&
                tie[0] == 0.0 && tie[1] == 0.0 && centre.toList() == listOf(LON_0, LAT_0) && count(273) == height
            if (!known) return null
            RadarImage(
                width = short(256, 0), height = height, compressed = short(259, 1) == 5,
                offsets = ints(273), sizes = ints(279), left = tie[3], top = tie[4], metres = scale[0]
            )
        }.getOrNull()

        /**
         * TIFF's LZW: codes of 9 to 12 bits, the most significant first, one entry early.
         *
         * A row is read when its last byte is written, and the code that says the end is not waited for (31 dic 2026): the platform's files
         * write it at the width of before when the row's last code is the one that would widen them. Read a bit wider it was a code with
         * no room left, the whole row was thrown away, and with one such row in 151 the radar's page had no image.
         */
        fun unpack(data: ByteArray, size: Int): ByteArray? {
            val out = ByteArray(size)
            var written = 0
            // An entry is a stretch of what is already written: where it starts and how long it is.
            val starts = IntArray(4097)
            val lengths = IntArray(4097)
            var next = FIRST
            var width = 9
            var before = -1
            var beforeLength = 0
            var bits = 0
            var held = 0
            for (byte in data) {
                bits = (bits shl 8) or (byte.toInt() and 0xFF)
                held += 8
                while (held >= width) {
                    val code = (bits ushr (held - width)) and ((1 shl width) - 1)
                    held -= width
                    bits = bits and ((1 shl held) - 1)
                    if (code == CLEAR) {
                        next = FIRST
                        width = 9
                        before = -1
                        continue
                    }
                    if (code == END) return out.takeIf { written == size }
                    val at = written
                    if (code < CLEAR) {
                        if (written >= size) return null
                        out[written++] = code.toByte()
                    } else {
                        if (before < 0 || code > next) return null
                        // The entry this very code is about to make: the one before and its first byte.
                        val from = if (code == next) before else starts[code]
                        val length = if (code == next) beforeLength + 1 else lengths[code]
                        if (written + length > size) return null
                        repeat(length) { out[written++] = out[from + it] }
                    }
                    if (written == size) return out
                    if (before >= 0 && next < 4096) {
                        starts[next] = before
                        lengths[next] = beforeLength + 1
                        next++
                    }
                    before = at
                    beforeLength = written - at
                    width = when {
                        next < 511 -> 9
                        next < 1023 -> 10
                        next < 2047 -> 11
                        else -> 12
                    }
                }
            }
            return out.takeIf { written == size }
        }

        private const val CLEAR = 256
        private const val END = 257
        private const val FIRST = 258

        private const val LON_0 = 12.5
        private const val LAT_0 = 42.0

        /**
         * The mosaic's plane: the transverse Mercator on 42° N, 12.5° E, WGS 84, scale 1 (Snyder, 1987,
         * 8-9 and 8-10). Against the coordinates its archive prints for every square: the same square at the 24
         * airports of the measurement.
         */
        fun project(lat: Double, lon: Double): Pair<Double, Double> {
            val a = 6_378_137.0
            val f = 1 / 298.257223563
            val e2 = f * (2 - f)
            val second = e2 / (1 - e2)
            fun meridian(p: Double) = a * (
                (1 - e2 / 4 - 3 * e2 * e2 / 64 - 5 * e2 * e2 * e2 / 256) * p -
                    (3 * e2 / 8 + 3 * e2 * e2 / 32 + 45 * e2 * e2 * e2 / 1024) * sin(2 * p) +
                    (15 * e2 * e2 / 256 + 45 * e2 * e2 * e2 / 1024) * sin(4 * p) -
                    (35 * e2 * e2 * e2 / 3072) * sin(6 * p)
                )
            val p = Math.toRadians(lat)
            val n = a / sqrt(1 - e2 * sin(p) * sin(p))
            val t = tan(p) * tan(p)
            val c = second * cos(p) * cos(p)
            val d = Math.toRadians(lon - LON_0) * cos(p)
            val d2 = d * d
            val x = n * d * (1 + (1 - t + c) * d2 / 6 + (5 - 18 * t + t * t + 72 * c - 58 * second) * d2 * d2 / 120)
            val y = meridian(p) - meridian(Math.toRadians(LAT_0)) + n * tan(p) * d2 *
                (0.5 + (5 - t + 9 * c + 4 * c * c) * d2 / 24 + (61 - 58 * t + t * t + 600 * c - 330 * second) * d2 * d2 / 720)
            return x to y
        }

        /** Back from the plane to latitude and longitude, in degrees (Snyder, 1987, 8-17 to 8-25, 3-24 and 3-26). */
        fun unproject(x: Double, y: Double): Pair<Double, Double> {
            val a = 6_378_137.0
            val f = 1 / 298.257223563
            val e2 = f * (2 - f)
            val second = e2 / (1 - e2)
            val p0 = Math.toRadians(LAT_0)
            val quarter = 1 - e2 / 4 - 3 * e2 * e2 / 64 - 5 * e2 * e2 * e2 / 256
            val m0 = a * (
                quarter * p0 - (3 * e2 / 8 + 3 * e2 * e2 / 32 + 45 * e2 * e2 * e2 / 1024) * sin(2 * p0) +
                    (15 * e2 * e2 / 256 + 45 * e2 * e2 * e2 / 1024) * sin(4 * p0) - (35 * e2 * e2 * e2 / 3072) * sin(6 * p0)
                )
            val mu = (m0 + y) / (a * quarter)
            val e1 = (1 - sqrt(1 - e2)) / (1 + sqrt(1 - e2))
            val foot = mu + (3 * e1 / 2 - 27 * e1 * e1 * e1 / 32) * sin(2 * mu) + (21 * e1 * e1 / 16 - 55 * e1 * e1 * e1 * e1 / 32) * sin(4 * mu) +
                (151 * e1 * e1 * e1 / 96) * sin(6 * mu)
            val bend = 1 - e2 * sin(foot) * sin(foot)
            val n = a / sqrt(bend)
            val r = a * (1 - e2) / (bend * sqrt(bend))
            val t = tan(foot) * tan(foot)
            val c = second * cos(foot) * cos(foot)
            val d = x / n
            val d2 = d * d
            val lat = foot - n * tan(foot) / r * d2 *
                (0.5 - (5 + 3 * t + 10 * c - 4 * c * c - 9 * second) * d2 / 24 + (61 + 90 * t + 298 * c + 45 * t * t - 252 * second - 3 * c * c) * d2 * d2 / 720)
            val lon = d * (1 - (1 + 2 * t + c) * d2 / 6 + (5 - 2 * c + 28 * t - 3 * c * c + 8 * second + 24 * t * t) * d2 * d2 / 120) / cos(foot)
            return Math.toDegrees(lat) to LON_0 + Math.toDegrees(lon)
        }
    }
}
