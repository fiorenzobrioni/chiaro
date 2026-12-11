package com.callbackdev.chiaro.ui.icons

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import androidx.compose.ui.graphics.Color
import com.callbackdev.chiaro.R
import com.callbackdev.chiaro.data.WeatherIcons
import com.callbackdev.chiaro.domain.WmoCode
import com.callbackdev.chiaro.domain.model.MoonPhase
import com.callbackdev.chiaro.domain.sky.SkyJobCatalog
import com.callbackdev.chiaro.ui.theme.ChiaroDarkScheme
import com.callbackdev.chiaro.ui.theme.ChiaroLightScheme
import com.callbackdev.chiaro.ui.theme.VividDarkScheme
import com.callbackdev.chiaro.ui.theme.VividLightScheme
import java.io.File
import kotlin.math.pow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.GraphicsMode

/**
 * Chiaro's own weather icons (committente, 11 Dec 2026, `tools/draw_icons.py`): that every
 * drawing a screen can ask for is one of the family's, on every road and with none left to the
 * family it replaced; that what ships holds the contrast the tool measured; and that the
 * platform draws them as the board does.
 *
 * It reads the emitted files and not the tool's table, for the reason `IconContrastTest`
 * gives: what ships is the file.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ChiaroFamilyTest {

    private val drawables = File("src/main/res/drawable")

    private fun files(prefix: String) =
        drawables.listFiles { f -> f.extension == "xml" && f.name.startsWith(prefix) }.orEmpty().toList()

    private fun own(lineRes: Int, dark: Boolean): Int? =
        (if (dark) ChiaroFamily.darkOf else ChiaroFamily.lightOf)[lineRes]

    /** One of the family's on both grounds, whatever the style, and still. */
    private fun assertOwn(what: String, lineRes: Int) {
        listOf(false, true).forEach { dark ->
            val drawing = own(lineRes, dark)
            assertTrue("$what has no drawing of the family (dark=$dark)", drawing != null)
            WeatherIcons.entries.forEach { style ->
                assertEquals(
                    "$what ($style, dark=$dark) is not the family's drawing",
                    drawing,
                    ChiaroIcons.styledRes(lineRes, style, dark)
                )
                // Still for now: the twin of the drawing it replaced would be another
                // drawing moving in its place.
                assertNull("$what ($style, dark=$dark) moves", ChiaroIcons.movingRes(lineRes, style, dark))
            }
        }
    }

    @Test
    fun `every state takes one of the family's conditions`() {
        val conditions = ChiaroFamily.conditions.map { ChiaroFamily.byName.getValue(it) }.toSet()
        val codes = WmoCode.entries.map { it.code } + listOf(-1, 4, 999)
        codes.forEach { code ->
            listOf(false, true).forEach { night ->
                val line = ChiaroIcons.conditionLineRes(code, night)
                assertOwn("code $code (night=$night)", line)
                assertTrue(
                    "code $code (night=$night) takes a drawing that is not a condition",
                    ChiaroFamily.lightOf.getValue(line) in conditions
                )
            }
        }
    }

    @Test
    fun `every moment of the sky and every phase of the moon takes one of the family's`() {
        SkyJobCatalog.all.forEach { job -> assertOwn("the sky's ${job.id}", ChiaroIcons.skyJobLineRes(job.id)) }
        MoonPhase.entries.forEach { phase ->
            listOf(false, true).forEach { dark ->
                WeatherIcons.entries.forEach { style ->
                    val drawing = ChiaroIcons.moonPhaseRes(phase, style, dark)
                    assertTrue(
                        "$phase ($style, dark=$dark) is not the family's",
                        drawing in (if (dark) ChiaroFamily.darkOf else ChiaroFamily.lightOf).values
                    )
                }
            }
        }
    }

    /**
     * **None is left out.** The policies name a drawing by the line id of the family this one
     * replaced, so a drawing left to that family is an id named in the sources and missing
     * from [ChiaroFamily]: this reads every source and layout of the app and fails over one.
     * The four tables of the old family are not sources of the app's choices: they list what
     * was imported.
     */
    @Test
    fun `no drawing the app names is left to the family this one replaced`() {
        val tables = setOf("MeteoconsSets.kt", "ComposedIcons.kt", "ComposedFalls.kt", "SkyMarks.kt", "ChiaroFamily.kt")
        val named = Regex("""R\.drawable\.(mc3[a-z]*_[a-z0-9_]+)""")
        val left = mutableListOf<String>()
        File("src/main/kotlin").walkTopDown()
            .filter { it.extension == "kt" && it.name !in tables }
            .forEach { file ->
                named.findAll(file.readText()).forEach { match ->
                    val name = match.groupValues[1]
                    val id = R.drawable::class.java.getField(name).getInt(null)
                    if (id !in ChiaroFamily.lightOf || id !in ChiaroFamily.darkOf) left += "${file.name}: $name"
                }
            }
        val inXml = Regex("""@drawable/(mc3[a-z]*_[a-z0-9_]+)""")
        File("src/main").walkTopDown()
            .filter { it.extension == "xml" }
            .forEach { file -> inXml.findAll(file.readText()).forEach { left += "${file.name}: ${it.groupValues[1]}" } }
        assertTrue("still drawn by the old family:\n" + left.distinct().joinToString("\n"), left.isEmpty())
    }

    @Test
    fun `the two grounds hold the same drawings, and no file is outside the table`() {
        assertEquals(89, ChiaroFamily.byName.size)
        assertEquals(28, ChiaroFamily.conditions.size)
        assertTrue(ChiaroFamily.byName.keys.containsAll(ChiaroFamily.conditions))
        assertEquals(ChiaroFamily.lightOf.keys, ChiaroFamily.darkOf.keys)
        assertEquals(ChiaroFamily.byName.values.toSet(), ChiaroFamily.lightOf.values.toSet())
        assertEquals(ChiaroFamily.byName.size, ChiaroFamily.darkOf.values.toSet().size)
        val names = ChiaroFamily.byName.keys.map { it.replace("-", "_") }.toSet()
        assertEquals("light files", names, files("ch_").map { it.nameWithoutExtension.removePrefix("ch_") }.toSet())
        assertEquals("dark files", names, files("chn_").map { it.nameWithoutExtension.removePrefix("chn_") }.toSet())
    }

    private fun channel(c: Float) =
        if (c <= 0.03928f) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)

    private fun luminance(color: Color) =
        0.2126 * channel(color.red) + 0.7152 * channel(color.green) + 0.0722 * channel(color.blue)

    private fun contrast(a: Color, b: Color): Double {
        val (hi, lo) = listOf(luminance(a), luminance(b)).sortedDescending()
        return (hi + 0.05) / (lo + 0.05)
    }

    private val inkAttr = Regex("""android:(?:strokeColor|fillColor)="#([0-9A-Fa-f]{6})"""")

    /** The drawings with a second sign lighter than the first: the possible states (two drops
     * or flakes at 60%), the echo under the horizon, the outer trails of what falls. */
    private fun hasSecondSign(name: String) =
        "possible" in name || name.endsWith("_horizon.xml") || "meteor" in name || "falling_stars" in name

    /**
     * The contour is what holds the drawing on its ground (the pastel fill does not, on the
     * paper), so every contour and every small sign owes 3:1 on both dresses' surfaces.
     *
     * **The exceptions are declared, not hidden**, and each is held to the drawings it is for:
     * - a second sign beside a first that holds the floor is lighter (a stroke with an alpha):
     *   the two drops or flakes of a possible state, as the committente approved them, the
     *   echo under the horizon, the outer trails of a meteor. About 2:1 on the paper, printed
     *   by the tool;
     * - the number of the UV stands on the sun's disc, the same on both grounds, and is
     *   measured against the disc's two tones;
     * - the unlit part of the moon is a fill inside the ring's contour, as a ramp is.
     */
    @Test
    fun `every contour clears 3 to 1 on the ground its set is drawn for`() {
        val sets = listOf(
            "chn_" to listOf(ChiaroDarkScheme.surface, VividDarkScheme.surface),
            "ch_" to listOf(ChiaroLightScheme.surface, VividLightScheme.surface)
        )
        val disc = listOf(Color(0xFFFFEDB5), Color(0xFFFFB83A))
        val offenders = mutableListOf<String>()
        sets.forEach { (prefix, grounds) ->
            val set = files(prefix)
            assertEquals("the $prefix* set is not whole: run tools/draw_icons.py", 89, set.size)
            set.forEach { file ->
                val uv = file.name.removePrefix(prefix).startsWith("uv")
                val moon = file.name.removePrefix(prefix).startsWith("moon_")
                file.readText().split("<path").drop(1).forEach { path ->
                    if ("android:strokeAlpha" in path) {
                        assertTrue("${file.name}: a lighter sign where none is declared", hasSecondSign(file.name))
                    } else {
                        inkAttr.findAll(path).forEach { match ->
                            val hex = match.groupValues[1].uppercase()
                            val ink = Color(0xFF000000 or hex.toLong(16))
                            val worst = when {
                                uv && hex == Numeral -> disc.minOf { contrast(ink, it) }
                                moon && hex in Shades -> Double.MAX_VALUE
                                else -> grounds.minOf { contrast(ink, it) }
                            }
                            if (worst < 3.0) offenders += "${file.name} #$hex %.2f:1".format(worst)
                        }
                    }
                }
            }
        }
        assertTrue("a contour under 3:1 (tools/draw_icons.py):\n" + offenders.joinToString("\n"), offenders.isEmpty())
    }

    private fun drawn(res: Int, side: Int = Side): Bitmap {
        val drawable = checkNotNull(RuntimeEnvironment.getApplication().getDrawable(res))
        drawable.setBounds(0, 0, side, side)
        return Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888).also { drawable.draw(Canvas(it)) }
    }

    private fun named(name: String, dark: Boolean = false): Bitmap {
        val light = ChiaroFamily.byName.getValue(name)
        if (!dark) return drawn(light)
        val line = ChiaroFamily.lightOf.entries.first { it.value == light }.key
        return drawn(ChiaroFamily.darkOf.getValue(line))
    }

    /** A point of the 64-unit box, in the bitmap's pixels. */
    private fun Bitmap.at(x: Float, y: Float): Int = getPixel((x * width / 64f).toInt(), (y * height / 64f).toInt())

    private fun light(pixel: Int) = luminance(Color(pixel))

    private fun Bitmap.ink(): Int =
        (0 until width * height).count { AndroidColor.alpha(getPixel(it % width, it / width)) > 200 }

    /**
     * The platform's renderer, which is the widgets' and the notifications', draws what the
     * board shows: ink in every drawing, the ramp lit from the upper left, the halo fading out,
     * a possible sign lighter than a sure one.
     */
    @Test
    fun `the platform draws them as the board does`() {
        (ChiaroFamily.lightOf.values + ChiaroFamily.darkOf.values).forEach { res ->
            val ink = drawn(res).ink()
            assertTrue("drawing $res is almost empty: $ink pixels", ink > Side * Side / 50)
        }

        val sun = named("clear-day")
        assertEquals("the sun's centre is not opaque", 255, AndroidColor.alpha(sun.at(32f, 32f)))
        assertTrue(
            "the sun is not lit from the upper left",
            light(sun.at(25f, 25f)) > light(sun.at(39f, 39f)) + 0.05
        )
        val nearHalo = AndroidColor.alpha(sun.at(32f, 14f))
        val farHalo = AndroidColor.alpha(sun.at(32f, 10f))
        assertTrue("the halo does not fade outwards: $nearHalo then $farHalo", nearHalo in (farHalo + 1)..140)
        assertEquals("the corner of the box is not empty", 0, AndroidColor.alpha(sun.at(1f, 1f)))
        // The contour is its own ink. The platform paints a path's fill and stroke with one
        // paint and leaves the fill's shader on it, so a contour written in the same path as
        // its ramp comes out in the ramp and disappears: the tool writes it as a path of its
        // own, and this is the pixel that says so (the top of the disc's edge).
        assertTrue(
            "the sun's contour is not drawn in its own ink",
            light(sun.at(32f, 17.5f)) < light(sun.at(32f, 21f)) - 0.2
        )

        val cloud = named("overcast")
        assertTrue(
            "the cloud is not lit from the upper left",
            light(cloud.at(24f, 28f)) > light(cloud.at(46f, 42f)) + 0.03
        )
        assertTrue(
            "the cloud's contour is not drawn in its own ink",
            light(cloud.at(32f, 47f)) < light(cloud.at(32f, 43f)) - 0.2
        )

        // The first drop of the rain and of the possible rain, at the middle of its stroke.
        val sure = AndroidColor.alpha(named("rain").at(21.2f, 50.5f))
        val possible = AndroidColor.alpha(named("rain-possible").at(25.2f, 50.5f))
        assertEquals("a sure drop is not opaque", 255, sure)
        assertTrue("a possible drop is not lighter than a sure one: $possible", possible in 120..190)

        System.getenv("CHIARO_RENDER_DIR")?.let { dir ->
            sheet(File(dir, "chiaro-family.png"))
            // One drawing large on both grounds, to judge a shape: CHIARO_RENDER_ONE names it.
            System.getenv("CHIARO_RENDER_ONE")?.let { name ->
                val side = 320
                val page = Bitmap.createBitmap(side * 2, side, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(page)
                listOf(false to 0xFFFCF9F3.toInt(), true to 0xFF16130E.toInt()).forEachIndexed { i, (dark, ground) ->
                    canvas.save()
                    canvas.clipRect(i * side, 0, (i + 1) * side, side)
                    canvas.drawColor(ground)
                    canvas.restore()
                    val light = ChiaroFamily.byName.getValue(name)
                    val res = if (dark) ChiaroFamily.darkOf.getValue(ChiaroFamily.lightOf.entries.first { it.value == light }.key) else light
                    canvas.drawBitmap(drawn(res, side), i * side.toFloat(), 0f, null)
                }
                File(dir, "chiaro-one.png").outputStream().use { page.compress(Bitmap.CompressFormat.PNG, 100, it) }
            }
        }
    }

    /**
     * What a graded mark is for: the level it says is in the drawing. A number is its strokes
     * on the sun's disc, so two numbers are two drawings and a bigger one has more ink; a
     * pollen has one more full point at each level, on both grounds; a phase of the moon is lit
     * on the side it is lit in the sky, and by as much.
     */
    @Test
    fun `a graded mark draws its level`() {
        val numbers = (listOf("uv") + (1..11).map { "uv-$it" } + "uv-11-plus").map { named(it) }
        numbers.forEach { bitmap ->
            // The disc under the number is the sun's, and the number is darker than it.
            val darkest = (20..44).minOf { x -> (24..40).minOf { y -> light(bitmap.at(x.toFloat(), y.toFloat())) } }
            assertTrue("a UV mark has no number on its disc", darkest < 0.2)
        }
        val shapes = numbers.map { bitmap -> (0 until Side * Side).map { bitmap.getPixel(it % Side, it / Side) } }
        assertEquals("two UV marks are one drawing", shapes.size, shapes.toSet().size)

        listOf("grass", "tree", "weed").forEach { plant ->
            listOf(false, true).forEach { dark ->
                val full = listOf("low", "moderate", "high", "very-high").map { level ->
                    val bitmap = named("pollen-$plant-$level", dark)
                    // The four points stand at y 54; a full one is opaque at its centre.
                    listOf(20f, 28f, 36f, 44f).count { x -> AndroidColor.alpha(bitmap.at(x, 54f)) == 255 }
                }
                assertEquals("the points of $plant (dark=$dark)", listOf(1, 2, 3, 4), full)
            }
        }

        // The lit part is the moon's ramp (0.42 at its fullest) and the shade is darker (0.24), on the paper.
        fun lit(name: String, x: Float) = light(named(name).at(x, 32f)) > 0.33
        val phases = listOf(
            "moon-new" to (false to false), "moon-waxing-crescent" to (false to true),
            "moon-first-quarter" to (false to true), "moon-waxing-gibbous" to (false to true),
            "moon-full" to (true to true), "moon-waning-gibbous" to (true to false),
            "moon-last-quarter" to (true to false), "moon-waning-crescent" to (true to false)
        )
        phases.forEach { (name, sides) ->
            // Near the two limbs: a waxing moon is lit on the right, in the north.
            assertEquals("$name, left limb", sides.first, lit(name, 22.5f))
            assertEquals("$name, right limb", sides.second, lit(name, 41.5f))
        }
        // And the middle of the disc tells a crescent from a gibbous moon.
        assertEquals(false, lit("moon-waxing-crescent", 32f))
        assertEquals(true, lit("moon-waxing-gibbous", 32f))
        assertEquals(false, lit("moon-waning-crescent", 32f))
        assertEquals(true, lit("moon-waning-gibbous", 32f))
    }

    /** Every drawing on the surface of its ground, for a look at the whole family. */
    private fun sheet(out: File) {
        val cell = 132
        val names = ChiaroFamily.byName.keys.toList()
        val columns = 10
        val rows = (names.size + columns - 1) / columns
        val page = Bitmap.createBitmap(columns * cell, rows * cell * 2, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(page)
        listOf(false to 0xFFFCF9F3.toInt(), true to 0xFF16130E.toInt()).forEachIndexed { half, (dark, ground) ->
            val top = half * rows * cell
            canvas.save()
            canvas.clipRect(0, top, page.width, top + rows * cell)
            canvas.drawColor(ground)
            canvas.restore()
            names.forEachIndexed { index, name ->
                val left = (index % columns) * cell + (cell - Side) / 2f
                val y = top + (index / columns) * cell + (cell - Side) / 2f
                canvas.drawBitmap(named(name, dark), left, y, null)
            }
        }
        out.parentFile?.mkdirs()
        out.outputStream().use { page.compress(Bitmap.CompressFormat.PNG, 100, it) }
        // And at the size of an hour of the strip, where a contour is little more than a pixel:
        // drawn at 32 px and shown three times as large, pixel for pixel.
        val small = 32
        val perRow = 15
        val smallRows = (names.size + perRow - 1) / perRow
        val strip = Bitmap.createBitmap(perRow * (small + 8), smallRows * (small + 8) * 2, Bitmap.Config.ARGB_8888)
        val stripCanvas = Canvas(strip)
        listOf(false to 0xFFFCF9F3.toInt(), true to 0xFF16130E.toInt()).forEachIndexed { half, (dark, ground) ->
            val top = half * smallRows * (small + 8)
            stripCanvas.save()
            stripCanvas.clipRect(0, top, strip.width, top + smallRows * (small + 8))
            stripCanvas.drawColor(ground)
            stripCanvas.restore()
            names.forEachIndexed { index, name ->
                val light = ChiaroFamily.byName.getValue(name)
                val res = if (dark) ChiaroFamily.darkOf.getValue(ChiaroFamily.lightOf.entries.first { it.value == light }.key) else light
                stripCanvas.drawBitmap(
                    drawn(res, small),
                    (index % perRow) * (small + 8) + 4f,
                    top + (index / perRow) * (small + 8) + 4f,
                    null
                )
            }
        }
        val shown = Bitmap.createScaledBitmap(strip, strip.width * 3, strip.height * 3, false)
        File(out.parentFile, "chiaro-family-small.png").outputStream().use { shown.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private companion object {
        const val Side = 96

        /** The number on the sun's disc, and the unlit moon on each ground (`WITHIN` in the tool). */
        const val Numeral = "7A4A00"
        val Shades = setOf("8D7BBE", "3B3452")
    }
}
