package com.callbackdev.chiaro.ui.today

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapRegionDecoder
import android.graphics.BitmapShader
import android.graphics.Matrix
import android.graphics.Rect as PixelRect
import android.graphics.Shader
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import com.callbackdev.chiaro.domain.RadarArea
import com.callbackdev.chiaro.domain.RadarSnow
import com.callbackdev.chiaro.ui.theme.MapColors
import kotlin.math.abs
import kotlin.math.floor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.double
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * What is under the rain: `radar_map_it.json` and its three pictures (`radar_shade_it`, `radar_height_it`, `radar_shore_it`), written by
 * `tools/gen_radar_map.py` in the mosaic's own plane. Where the pictures stand and how fine they are is in the file ([Frame]) and nowhere in
 * here: another radar's ground would be other files.
 */
internal class RadarLand(
    val frame: Frame,
    /** Seas and lakes less their islands, closed; the number is the size in tenths of a square kilometre. */
    val waters: List<Shape>,
    /** The number is the basin in square kilometres. */
    val rivers: List<Shape>,
    /** The number is 1 for a country's border, 0 for a region's. */
    val borders: List<Shape>,
    /** The largest first. */
    val towns: List<Town>,
    /** The first that holds a point is the sea of that point. */
    val seas: List<Sea>,
    /** The largest first, each at the point farthest from its shores. */
    val lakes: List<Lake>
) {
    /** Where the pictures stand, in kilometres: their west and north, a pixel of the shade and one of the other two; the grey of flat
     * ground, the metres of a grey of the heights and the kilometres of one of the shores. */
    class Frame(
        val west: Double, val north: Double, val cell: Double, val coarse: Double, val flat: Int, val metres: Double, val shore: Double
    )

    /** East and north, one after the other, tenths of a kilometre. */
    class Shape(val number: Int, val points: IntArray)

    class Name(private val italian: String, private val english: String) {
        fun said(inItalian: Boolean): String = if (inItalian) italian else english
    }

    class Town(val name: Name, val east: Double, val north: Double, val people: Int)
    class Sea(val name: Name, private val corners: DoubleArray) {
        fun holds(east: Double, north: Double): Boolean {
            var inside = false
            var j = corners.size / 2 - 1
            for (i in 0 until corners.size / 2) {
                val (x, y) = corners[2 * i] to corners[2 * i + 1]
                val (u, v) = corners[2 * j] to corners[2 * j + 1]
                if ((y > north) != (v > north) && east < (u - x) * (north - y) / (v - y) + x) inside = !inside
                j = i
            }
            return inside
        }
    }

    class Lake(val name: Name, val east: Double, val north: Double, val sizeKm2: Double)

    companion object {
        @Volatile
        private var held: RadarLand? = null

        /** Read once, off the main thread; null when it does not read, and the rain is drawn without it. */
        suspend fun load(context: Context): RadarLand? = held ?: withContext(Dispatchers.IO) {
            runCatching {
                read(Json.parseToJsonElement(context.assets.open("radar_map_it.json").use { it.readBytes().decodeToString() }).jsonObject)
            }.getOrNull()?.also { held = it }
        }

        private fun read(root: JsonObject): RadarLand {
            fun rows(key: String): List<JsonArray> = root.getValue(key).jsonArray.map { it.jsonArray }
            fun JsonArray.text(i: Int) = get(i).jsonPrimitive.content
            fun JsonArray.km(i: Int) = get(i).jsonPrimitive.int / 10.0
            fun shapes(key: String) = rows(key).map { row ->
                val points = IntArray(row.size - 1) { row[it + 1].jsonPrimitive.int }
                for (i in 2 until points.size) points[i] += points[i - 2]
                Shape(row[0].jsonPrimitive.int, points)
            }
            val frame = root.getValue("frame").jsonObject
            fun number(key: String) = frame.getValue(key).jsonPrimitive.double
            return RadarLand(
                Frame(
                    number("west") / 10, number("north") / 10, number("cell"), number("coarse"), number("flat").toInt(), number("metres"),
                    number("shore")
                ),
                shapes("water"), shapes("rivers"), shapes("borders"),
                rows("towns").map { Town(Name(it.text(0), it.text(if (it.size > 4) 4 else 0)), it.km(1), it.km(2), it[3].jsonPrimitive.int) },
                rows("seas").map { row -> Sea(Name(row.text(0), row.text(1)), DoubleArray(row.size - 2) { row.km(it + 2) }) },
                rows("lakes").map { Lake(Name(it.text(0), it.text(1)), it.km(2), it.km(3), it[4].jsonPrimitive.double) }
            )
        }
    }
}

/**
 * The land around one place, ready to draw: made once, off the main thread, and the same at both distances. The paths are in kilometres
 * from the place, east to the right and **south down**, so that drawing them is a change of scale.
 */
internal class RadarGround private constructor(
    val east: Double,
    val north: Double,
    /** Every sea and lake in sight, and the ones that at the wider distance are still a shape and not a speck. */
    val waters: Path,
    val largeWaters: Path,
    /** The rivers by how much land they drain, the great ones first ([RIVER_BASINS]). */
    val rivers: List<Path>,
    val countries: Path,
    val regions: Path,
    val towns: List<RadarLand.Town>,
    val lakes: List<RadarLand.Lake>,
    private val seas: List<RadarLand.Sea>,
    private val frame: RadarLand.Frame,
    private val shade: Grid,
    private val height: Grid,
    private val shore: Grid
) {
    fun isOf(area: RadarArea): Boolean = east == area.placeEast && north == area.placeNorth

    /** How far a point is from the nearest shore, in kilometres; 0 on land. In kilometres from the place, south down. */
    fun offshoreKm(x: Double, y: Double): Double = shore.at(east + x, north - y) * frame.shore

    fun seaAt(x: Double, y: Double): RadarLand.Name? = seas.firstOrNull { it.holds(east + x, north - y) }?.name

    /** The two pictures in the theme's colours: the relief, and the water that darkens away from its shore, to fill the paths with. */
    class Picture(val colors: MapColors, val land: Tile, water: Tile) {
        val water: Brush = object : ShaderBrush() {
            private val shader = BitmapShader(water.bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP).apply {
                filterMode = BitmapShader.FILTER_MODE_LINEAR
                setLocalMatrix(Matrix().apply { setScale(water.kmPerPixel, water.kmPerPixel); postTranslate(water.x, water.y) })
            }

            override fun createShader(size: Size): Shader = shader
        }
    }

    /** An image and where it stands: its corner in kilometres from the place, and how many a pixel is. */
    class Tile(val bitmap: Bitmap, val x: Float, val y: Float, val kmPerPixel: Float) {
        val image: ImageBitmap = bitmap.asImageBitmap()
    }

    fun paint(colors: MapColors): Picture {
        val low = IntArray(SHADES) { step ->
            val metres = step * PEAK_M / (SHADES - 1)
            (if (metres < HILL_M) lerp(colors.plain, colors.hill, metres / HILL_M)
            else lerp(colors.hill, colors.peak, (metres - HILL_M) / (PEAK_M - HILL_M))).toArgb()
        }
        val (dark, bright) = colors.shade.toArgb() to colors.light.toArgb()
        val land = shade.tile { i, x, y ->
            val turned = (shade.values[i] - frame.flat) / 255f
            val metres = height.at(x, y) * frame.metres
            val ground = low[(metres / PEAK_M * (SHADES - 1)).toInt().coerceIn(0, SHADES - 1)]
            if (turned < 0) mix(ground, dark, (-turned * SHADE).coerceAtMost(SHADE_MOST)) else mix(ground, bright, (turned * LIGHT).coerceAtMost(LIGHT_MOST))
        }
        val (near, off) = colors.shore.toArgb() to colors.water.toArgb()
        val water = shore.tile { i, _, _ -> mix(near, off, (shore.values[i] * frame.shore / DEEP_KM).toFloat().coerceAtMost(1f)) }
        return Picture(colors, land, water)
    }

    private inline fun Grid.tile(color: (Int, Double, Double) -> Int): Tile {
        val pixels = IntArray(values.size) { i -> color(i, west + (i % columns + 0.5) * km, top - (i / columns + 0.5) * km) }
        val image = Bitmap.createBitmap(pixels, columns, rows, Bitmap.Config.ARGB_8888)
        return Tile(image, (west - east).toFloat(), (this@RadarGround.north - top).toFloat(), km.toFloat())
    }

    /** A piece of one of the three pictures: greys of 0-255, the first at the north-western corner ([west], [top]), [km] each. */
    internal class Grid(val columns: Int, val rows: Int, val west: Double, val top: Double, val km: Double, val values: IntArray) {
        /** Between the four nearest centres; the edge's own beyond it. */
        fun at(east: Double, north: Double): Double {
            val u = ((east - west) / km - 0.5).coerceIn(0.0, columns - 1.0)
            val v = ((top - north) / km - 0.5).coerceIn(0.0, rows - 1.0)
            val c = u.toInt().coerceAtMost(columns - 2)
            val r = v.toInt().coerceAtMost(rows - 2)
            val (fu, fv) = u - c to v - r
            val i = r * columns + c
            val above = values[i] + (values[i + 1] - values[i]) * fu
            val below = values[i + columns] + (values[i + columns + 1] - values[i + columns]) * fu
            return above + (below - above) * fv
        }
    }

    companion object {
        /** What is kept around the place: the wider distance, and a margin for a zoom that overshoots. */
        const val HALF_KM = WIDE_KM + 10.0

        /** From how many square kilometres of land a river is great, large and drawn at all (the file has none smaller than the last). */
        val RIVER_BASINS = listOf(20_000, 1_500, 0)

        /** In tenths of a square kilometre, as the file has it: under this a lake at seventy-five kilometres is a speck. */
        private const val LARGE_WATER = 25
        private const val HILL_M = 350f
        private const val PEAK_M = 1_950f
        private const val SHADES = 256
        /** How much of the two inks a slope takes for what it loses or gains of the light, and the most it takes. */
        private const val SHADE = 0.44f
        private const val SHADE_MOST = 0.5f
        private const val LIGHT = 0.80f
        private const val LIGHT_MOST = 0.6f
        /** The water is at its own colour this far from the shore. */
        private const val DEEP_KM = 5.0

        /** The last one made: the page opens on the land its card already has. */
        @Volatile
        var held: RadarGround? = null
            private set

        private val one = Mutex()

        /**
         * The land around [area]'s place; null when the files do not read. Who asks while it is being made waits for that one. The lock is taken and
         * left off the caller's thread: a page that goes away half way, its dispatcher with it, would otherwise leave it closed for everybody.
         */
        suspend fun around(context: Context, area: RadarArea): RadarGround? = held?.takeIf { it.isOf(area) } ?: withContext(Dispatchers.Default) {
            one.withLock {
                held?.takeIf { it.isOf(area) } ?: RadarLand.load(context)?.let { land ->
                    runCatching { of(context, land, area.placeEast, area.placeNorth) }.getOrNull()
                }?.also { held = it }
            }
        }

        /** How high the ground is under the highest of [area]'s rain, in metres; null with no rain, and where the files do not read. */
        suspend fun highestRain(context: Context, area: RadarArea): Double? {
            if (!area.hasRain()) return null
            val land = RadarLand.load(context) ?: return null
            return withContext(Dispatchers.Default) {
                runCatching {
                    val height = held?.takeIf { it.isOf(area) }?.height
                        ?: read(context, "radar_height_it.webp", land.frame, land.frame.coarse, area.placeEast, area.placeNorth, 0)
                    RadarSnow.highestRain(area) { east, north -> height.at(east, north) * land.frame.metres }
                }.getOrNull()
            }
        }

        internal fun of(context: Context, land: RadarLand, east: Double, north: Double): RadarGround {
            fun path(shapes: List<RadarLand.Shape>, closed: Boolean) = Path().apply {
                fillType = PathFillType.EvenOdd
                shapes.forEach { shape -> addShape(shape.points, east, north, closed) }
            }
            val riverClass = land.rivers.groupBy { river -> RIVER_BASINS.indexOfFirst { river.number >= it } }
            fun inSight(e: Double, n: Double) = maxOf(abs(e - east), abs(n - north)) <= HALF_KM
            fun picture(name: String, km: Double, dry: Int) = read(context, name, land.frame, km, east, north, dry)
            return RadarGround(
                east, north,
                waters = path(land.waters, closed = true),
                largeWaters = path(land.waters.filter { it.number >= LARGE_WATER }, closed = true),
                rivers = RIVER_BASINS.indices.map { path(riverClass[it].orEmpty(), closed = false) },
                countries = path(land.borders.filter { it.number == 1 }, closed = false),
                regions = path(land.borders.filter { it.number == 0 }, closed = false),
                towns = land.towns.filter { inSight(it.east, it.north) },
                lakes = land.lakes.filter { inSight(it.east, it.north) },
                seas = land.seas, frame = land.frame,
                shade = picture("radar_shade_it.webp", land.frame.cell, land.frame.flat),
                height = picture("radar_height_it.webp", land.frame.coarse, 0),
                shore = picture("radar_shore_it.webp", land.frame.coarse, 0)
            )
        }

        /** The piece of a picture within [HALF_KM] of the place; [beyond] where the picture ends. */
        private fun read(
            context: Context, name: String, frame: RadarLand.Frame, km: Double, east: Double, north: Double, beyond: Int
        ): Grid {
            // Even corners: a WebP is cut only there, and from an odd one the decoder answers with a row or a column more, before the piece.
            val left = floor((east - HALF_KM - frame.west) / km / 2).toInt() * 2
            val top = floor((frame.north - north - HALF_KM) / km / 2).toInt() * 2
            val side = (2 * HALF_KM / km).toInt() + 4
            val values = IntArray(side * side) { beyond }
            val decoder = checkNotNull(context.assets.open(name).use { BitmapRegionDecoder.newInstance(it) })
            try {
                val piece = PixelRect(left, top, left + side, top + side)
                if (piece.intersect(0, 0, decoder.width, decoder.height)) {
                    val bitmap = decoder.decodeRegion(piece, null)
                    check(bitmap.width == piece.width() && bitmap.height == piece.height()) { "$name: ${bitmap.width}x${bitmap.height} for $piece" }
                    val pixels = IntArray(bitmap.width * bitmap.height)
                    bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
                    for (r in 0 until bitmap.height) for (c in 0 until bitmap.width) {
                        // A grey: any of its three channels.
                        values[(piece.top - top + r) * side + piece.left - left + c] = (pixels[r * bitmap.width + c] shr 8) and 0xFF
                    }
                    bitmap.recycle()
                }
            } finally {
                decoder.recycle()
            }
            return Grid(side, side, frame.west + left * km, frame.north - top * km, km, values)
        }

        private fun Path.addShape(points: IntArray, east: Double, north: Double, closed: Boolean) {
            var (west, right) = Double.MAX_VALUE to -Double.MAX_VALUE
            var (foot, top) = Double.MAX_VALUE to -Double.MAX_VALUE
            val km = DoubleArray(points.size) { i ->
                if (i % 2 == 0) points[i] / 10.0 - east else north - points[i] / 10.0
            }
            for (i in 0 until km.size / 2) {
                west = minOf(west, km[2 * i]); right = maxOf(right, km[2 * i])
                foot = minOf(foot, km[2 * i + 1]); top = maxOf(top, km[2 * i + 1])
            }
            if (west > HALF_KM || right < -HALF_KM || foot > HALF_KM || top < -HALF_KM) return
            // A sea is as long as the country: only the piece in sight is filled.
            val drawn = if (closed) clipToSquare(km, HALF_KM) else km
            for (i in 0 until drawn.size / 2) {
                val (x, y) = drawn[2 * i].toFloat() to drawn[2 * i + 1].toFloat()
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            if (closed && drawn.isNotEmpty()) close()
        }
    }
}

/** A closed shape cut to the square of [half] around the origin (Sutherland and Hodgman): where it leaves the square it follows its side. */
internal fun clipToSquare(points: DoubleArray, half: Double): DoubleArray {
    var from = points
    for (side in 0 until 4) {
        val axis = side / 2
        val sign = if (side % 2 == 0) 1.0 else -1.0
        val count = from.size / 2
        val out = ArrayList<Double>(from.size + 8)
        for (i in 0 until count) {
            val j = (i + count - 1) % count
            val a = half - sign * from[2 * j + axis]
            val b = half - sign * from[2 * i + axis]
            if ((a >= 0) != (b >= 0)) {
                val t = a / (a - b)
                for (k in 0..1) out += if (k == axis) sign * half else from[2 * j + k] + (from[2 * i + k] - from[2 * j + k]) * t
            }
            if (b >= 0) { out += from[2 * i]; out += from[2 * i + 1] }
        }
        from = out.toDoubleArray()
    }
    return from
}

/** [share] of [b] over [a], both opaque. */
private fun mix(a: Int, b: Int, share: Float): Int {
    fun channel(shift: Int): Int {
        val (u, v) = ((a shr shift) and 0xFF) to ((b shr shift) and 0xFF)
        return (u + (v - u) * share + 0.5f).toInt() shl shift
    }
    return (0xFF shl 24) or channel(16) or channel(8) or channel(0)
}
