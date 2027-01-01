package com.callbackdev.chiaro.data.radar

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.callbackdev.chiaro.domain.RadarArea
import com.callbackdev.chiaro.domain.RadarRoad
import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlin.math.PI
import kotlin.math.asinh
import kotlin.math.floor
import kotlin.math.tan
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import okhttp3.OkHttpClient
import okhttp3.Request

/**
 * The same radar by another road (committente, 29 dic 2026; `PLANNING.md`, «Il radar di riserva: i file del sito»): the files the
 * Protezione Civile's own site draws its map from, for when the service [RadarSource] asks does not answer. From 28 dic 2026 the
 * service was down for more than a day with every image being made and published here as always.
 *
 * They look like pictures and are data: a square of the web's map, 256 by 256, whose red is the rain, 0 to 255 for 0 to 100 mm/h (the
 * site's own code: `srcMin:0,srcMax:100`), and whose transparency is where the radar does not see. So a value is a step of
 * 0.4 mm/h, a little smoothed on the sides of a shower, and the bar of 0.5 falls at 0.59 (measured, `docs/STATES.md` §11, «Raining now»).
 *
 * **Not a documented road**: the platform's documentation names this store for another file and says that the site is drawn from such
 * tiles, not where they are nor how they read. Hence a reserve and never the first, and hence nothing it does not
 * expect is read: a file of another shape is no image, and the monthly probe looks at one (`tools/probe_radar.py`).
 *
 * The address is made of the hour and of the square, about 225 km wide: the place is not in it.
 */
internal class RadarTiles(
    private val client: OkHttpClient,
    private val baseUrl: String = BASE_URL,
    /** The file's pixels, ARGB and not premultiplied, or null where it is not a picture of [SIDE] by [SIDE]. */
    private val pixelsOf: (ByteArray) -> IntArray? = ::decode
) {
    /** Which pixel each square of an image falls on: the same for every hour of a place, so worked out once and not thirteen times. */
    private class Squares(val row: Int, val column: Int, val reach: Int) {
        val side = 2 * reach + 1
        val pixels = IntArray(side * side) { i ->
            val r = row - reach + i / side
            val c = column - reach + i % side
            if (r in 0 until HEIGHT && c in 0 until WIDTH) pixelAt(r, c) else OUTSIDE
        }
        val tiles: Set<Int> = HashSet<Int>().also { all -> for (pixel in pixels) if (pixel != OUTSIDE) all += tileOf(pixel) }
        val placeTile: Int = tileOf(pixels[pixels.size / 2])
    }

    @Volatile
    private var lastSquares: Squares? = null

    /** The newest image around a place, looked for back from the clock: nothing says which is the last. */
    suspend fun last(lat: Double, lon: Double, reach: Int, now: Instant): RadarArea? {
        val newest = now.minus(READY_AFTER).epochSecond.let { Instant.ofEpochSecond(it - Math.floorMod(it, STEP.seconds)) }
        for (back in 0 until TRIES) when (val found = at(lat, lon, reach, newest.minus(STEP.multipliedBy(back.toLong())))) {
            is RadarFound.Image -> return found.area
            RadarFound.None -> Unit
            RadarFound.Failed -> return null
        }
        return null
    }

    /**
     * The image of [at], [reach] kilometres each way, on the squares of the service's own image: whoever draws it or reads it does not know the
     * two apart. A place is on one file, two or four of them. One that is missing beside the place's own is a stretch nobody sees,
     * never a dry one.
     */
    suspend fun at(lat: Double, lon: Double, reach: Int, at: Instant): RadarFound {
        val (east, north) = RadarImage.project(lat, lon)
        val column = floor((east - LEFT) / METRES).toInt()
        val row = floor((TOP - north) / METRES).toInt()
        if (row !in 0 until HEIGHT || column !in 0 until WIDTH) return RadarFound.Failed
        val squares = lastSquares?.takeIf { it.row == row && it.column == column && it.reach == reach }
            ?: Squares(row, column, reach).also { lastSquares = it }
        val tiles = coroutineScope { squares.tiles.map { tile -> async { tile to tile(tile, at) } }.awaitAll().toMap() }
        if (tiles.values.any { it is Tile.Failed }) return RadarFound.Failed
        if (tiles[squares.placeTile] is Tile.None) return RadarFound.None
        val rain = FloatArray(squares.pixels.size) { i ->
            val pixel = squares.pixels[i]
            val tile = if (pixel == OUTSIDE) null else tiles[tileOf(pixel)] as? Tile.Rain
            tile?.at(pixel / WORLD % SIDE, pixel % WORLD % SIDE) ?: Float.NaN
        }
        return RadarFound.Image(
            RadarArea(
                at = at, size = squares.side, rain = rain, placeEast = east / 1000, placeNorth = north / 1000,
                west = (LEFT + (column - reach) * METRES) / 1000, north = (TOP - (row - reach) * METRES) / 1000, road = RadarRoad.SITE
            )
        )
    }

    private sealed interface Tile {
        class Rain(private val pixels: IntArray) : Tile {
            fun at(y: Int, x: Int): Float = pixels[y * SIDE + x].let { if (it ushr 24 == 0) Float.NaN else (it shr 16 and 0xFF) * MOST / 255f }
        }

        data object None : Tile
        data object Failed : Tile
    }

    /** One file. The store says 403 of one it does not have, as it does of any it does not show. */
    private suspend fun tile(tile: Int, at: Instant): Tile {
        val url = "$baseUrl/SRI/${PATH.format(at)}/$ZOOM/${tile % TILES}/${tile / TILES}/sri.webp"
        return quietly {
            client.ask(Request.Builder().url(url).build()) { answer ->
                when {
                    answer.isSuccessful -> pixelsOf(answer.body.bytes())?.takeIf(::isRain)?.let(Tile::Rain)
                    answer.code == 403 || answer.code == 404 -> Tile.None
                    else -> null
                }
            }
        } ?: Tile.Failed
    }

    /** Green and blue are empty in every file: one with a colour is a picture, and its red is not a rain. */
    private fun isRain(pixels: IntArray): Boolean =
        pixels.size == SIDE * SIDE && pixels.all { it ushr 24 == 0 || it ushr 24 == 0xFF && it and 0xFFFF == 0 }

    companion object {
        const val BASE_URL = "https://s3-prod-dpc-radar-webp-cache.s3.eu-south-1.amazonaws.com"

        /** The web's map at its closest zoom here: a pixel is 0.8 to 1 km over Italy, the image's own square. */
        private const val ZOOM = 7
        private const val TILES = 1 shl ZOOM
        private const val SIDE = 256
        private const val WORLD = TILES * SIDE
        private const val OUTSIDE = -1

        /** The rain of a full red, mm/h. */
        private const val MOST = 100f

        /** The service's image, square by square ([RadarImage] reads the same from its file). */
        private const val WIDTH = 1200
        private const val HEIGHT = 1400
        private const val LEFT = -600_000.0
        private const val TOP = 650_000.0
        private const val METRES = 1000.0

        private val STEP: Duration = Duration.ofMinutes(5)

        /** An image is there 7.2 to 7.6 minutes after its hour, all its files together (560 of them, 28 and 29 dic 2026). */
        private val READY_AFTER: Duration = Duration.ofMinutes(8)

        /** The newest and the two before it: an older one has little of its twenty-five minutes left. */
        private const val TRIES = 3

        private val PATH = DateTimeFormatter.ofPattern("yyyy/MM/dd/HHmm").withZone(ZoneOffset.UTC)

        /** Whether the image is drawn as far as a place, in Italy or not. */
        fun reaches(lat: Double, lon: Double): Boolean {
            val (x, y) = RadarImage.project(lat, lon)
            return x >= LEFT && x < LEFT + WIDTH * METRES && y <= TOP && y > TOP - HEIGHT * METRES
        }

        /** Which pixel of the whole map, a row after the other, the middle of a square falls on. */
        private fun pixelAt(row: Int, column: Int): Int {
            val (lat, lon) = RadarImage.unproject(LEFT + (column + 0.5) * METRES, TOP - (row + 0.5) * METRES)
            val x = floor((lon + 180) / 360 * WORLD).toInt()
            val y = floor((1 - asinh(tan(Math.toRadians(lat))) / PI) / 2 * WORLD).toInt()
            return y * WORLD + x
        }

        private fun tileOf(pixel: Int): Int = pixel / WORLD / SIDE * TILES + pixel % WORLD / SIDE

        private fun decode(bytes: ByteArray): IntArray? {
            val asWritten = BitmapFactory.Options().apply {
                inPreferredConfig = Bitmap.Config.ARGB_8888
                inPremultiplied = false
                inScaled = false
            }
            val picture = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, asWritten) ?: return null
            if (picture.width != SIDE || picture.height != SIDE) return null
            return IntArray(SIDE * SIDE).also { picture.getPixels(it, 0, SIDE, 0, 0, SIDE, SIDE) }
        }
    }
}
