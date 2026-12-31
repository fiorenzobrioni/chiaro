package com.callbackdev.chiaro.data.radar

import com.callbackdev.chiaro.domain.RadarTurn
import java.io.EOFException
import java.io.InputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.zip.InflaterInputStream
import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * The rain of Europe as EUMETNET OPERA writes it (31 dic 2026; product NIMBUS RATE, its datasheet of 13 giu 2024), a «cloud optimized» GeoTIFF:
 * 1 900 by 2 200 squares of two kilometres in tiles of [TILE] by [TILE], each compressed by itself, two 32-bit floats a square, the rain in
 * mm/h and how good the reading is. The directory is in the first [HEADER] bytes and says where every tile is; a place is on one, two or four.
 *
 * **Not covered and dry are two values**: [NOT_COVERED] is out of every radar's reach, and a NaN is a signal under the noise, which is what a dry
 * sky gives. Read as Italy's file is, where only a number is a rain, a dry Paris would have been a place no radar sees.
 *
 * It reads this file and no other: anything it does not expect is null.
 */
internal class OperaImage private constructor(private val offsets: IntArray, private val sizes: IntArray) {

    /** The bytes of a tile. */
    fun bytesOf(tile: Int): IntRange = offsets[tile] until offsets[tile] + sizes[tile]

    companion object {
        const val WIDTH = 1900
        const val HEIGHT = 2200
        const val TILE = 512
        const val TILES_WIDE = 4
        private const val TILES = 20
        const val SQUARE_KM = 2
        private const val METRES = 2000.0

        /** The directory and its tables take 4 711 bytes, whatever the weather. */
        const val HEADER = 6144

        private const val BANDS = 2
        private const val NOT_COVERED = -9_000_000f

        fun of(head: ByteArray): OperaImage? = runCatching {
            val b = ByteBuffer.wrap(head).order(ByteOrder.LITTLE_ENDIAN)
            if (b.getShort(0).toInt() != 0x4949 || b.getShort(2).toInt() != 42) return null
            val at = b.getInt(4)
            val tags = (0 until (b.getShort(at).toInt() and 0xFFFF)).associate { i ->
                val entry = at + 2 + i * 12
                (b.getShort(entry).toInt() and 0xFFFF) to entry
            }
            fun short(tag: Int, default: Int = 0, second: Boolean = false): Int =
                tags[tag]?.let { b.getShort(it + if (second) 10 else 8).toInt() and 0xFFFF } ?: default
            fun table(tag: Int) = b.getInt(tags.getValue(tag) + 8)
            fun ints(tag: Int) = IntArray(b.getInt(tags.getValue(tag) + 4)) { b.getInt(table(tag) + it * 4) }
            fun doubles(tag: Int, count: Int) = List(count) { b.getDouble(table(tag) + it * 8) }
            val known = short(256) == WIDTH && short(257) == HEIGHT && short(258) == 32 && short(258, second = true) == 32 && short(259) == DEFLATE &&
                short(277) == BANDS && short(284, 1) == 1 && short(317, 1) == 1 && short(322) == TILE && short(323) == TILE &&
                short(339) == 3 && short(339, second = true) == 3 && doubles(33550, 2) == listOf(METRES, METRES) &&
                doubles(33922, 6).all { abs(it) < 1 } && doubles(34736, 4) == listOf(LAT_0, LON_0, EAST_0, NORTH_0)
            if (!known) return null
            val (offsets, sizes) = ints(324) to ints(325)
            OperaImage(offsets, sizes).takeIf { offsets.size == TILES && sizes.size == TILES && offsets.all { it > 0 } && sizes.all { it > 0 } }
        }.getOrNull()

        private const val DEFLATE = 8

        /**
         * The first [rows] rows of a tile's rain, 0 where dry and NaN where not covered, from its compressed bytes as they arrive: whoever needs only the
         * rows at its top leaves the rest of the download where it is.
         */
        fun rain(bytes: InputStream, rows: Int): FloatArray {
            val out = FloatArray(rows * TILE)
            val line = ByteArray(TILE * BANDS * 4)
            val floats = ByteBuffer.wrap(line).order(ByteOrder.LITTLE_ENDIAN).asFloatBuffer()
            val plain = InflaterInputStream(bytes, java.util.zip.Inflater(), 16 * 1024)
            for (r in 0 until rows) {
                var got = 0
                while (got < line.size) {
                    val more = plain.read(line, got, line.size - got)
                    if (more < 0) throw EOFException("$r rows of $rows")
                    got += more
                }
                for (c in 0 until TILE) {
                    val rain = floats[c * BANDS]
                    out[r * TILE + c] = when {
                        rain.isNaN() -> 0f
                        rain < NOT_COVERED -> Float.NaN
                        rain >= 0f && rain.isFinite() -> rain
                        else -> throw java.io.IOException("a rain of $rain")
                    }
                }
            }
            return out
        }

        /** The place's square, row and column; null outside the image. */
        fun cellOf(lat: Double, lon: Double): Pair<Int, Int>? {
            val (x, y) = project(lat, lon)
            val column = floor(x / METRES).toInt()
            val row = floor(-y / METRES).toInt()
            return (row to column).takeIf { row in 1 until HEIGHT - 1 && column in 1 until WIDTH - 1 }
        }

        private const val LAT_0 = 55.0
        private const val LON_0 = 10.0
        private const val EAST_0 = 1_950_000.0
        private const val NORTH_0 = -2_100_000.0
        private const val A = 6_378_137.0
        private const val F = 1 / 298.257223563
        private const val E2 = F * (2 - F)

        private fun authalic(sin: Double): Double {
            val e = sqrt(E2)
            return (1 - E2) * (sin / (1 - E2 * sin * sin) - ln((1 - e * sin) / (1 + e * sin)) / (2 * e))
        }

        private val POLE = authalic(1.0)
        private val RADIUS = A * sqrt(POLE / 2)
        private val BETA_0 = asin(authalic(sin(Math.toRadians(LAT_0))) / POLE)
        private val STRETCH = sin(Math.toRadians(LAT_0)).let { A * cos(Math.toRadians(LAT_0)) / sqrt(1 - E2 * it * it) / (RADIUS * cos(BETA_0)) }

        /**
         * The image's plane: the oblique Lambert equal-area on 55° N, 10° E, WGS 84 (Snyder, 1987, 24-17 to 24-20), metres east and north of the image's
         * north-west corner: the north of a place in it is negative. Within a millimetre of PROJ's at forty airports.
         */
        fun project(lat: Double, lon: Double): Pair<Double, Double> {
            val beta = asin(authalic(sin(Math.toRadians(lat))) / POLE)
            val away = Math.toRadians(lon - LON_0)
            val b = RADIUS * sqrt(2 / (1 + sin(BETA_0) * sin(beta) + cos(BETA_0) * cos(beta) * cos(away)))
            val x = b * STRETCH * cos(beta) * sin(away)
            val y = b / STRETCH * (cos(BETA_0) * sin(beta) - sin(BETA_0) * cos(beta) * cos(away))
            return x + EAST_0 to y + NORTH_0
        }

        /** Where the true north is in the plane, at a place. */
        fun turnAt(lat: Double, lon: Double): RadarTurn {
            val (x, y) = project(lat, lon)
            val (east, north) = project(lat + 0.01, lon)
            return RadarTurn(Math.toDegrees(atan2(east - x, north - y)))
        }
    }
}
