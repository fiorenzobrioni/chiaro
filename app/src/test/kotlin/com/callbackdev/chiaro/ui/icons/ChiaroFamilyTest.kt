package com.callbackdev.chiaro.ui.icons

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import androidx.compose.ui.graphics.Color
import com.callbackdev.chiaro.domain.WmoCode
import com.callbackdev.chiaro.domain.model.MoonPhase
import com.callbackdev.chiaro.domain.sky.SkyJobCatalog
import com.callbackdev.chiaro.ui.theme.ChiaroDarkScheme
import com.callbackdev.chiaro.ui.theme.ChiaroLightScheme
import com.callbackdev.chiaro.ui.theme.VividDarkScheme
import com.callbackdev.chiaro.ui.theme.VividLightScheme
import com.callbackdev.chiaro.widget.SkyInkContrast
import java.io.File
import kotlin.math.pow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.GraphicsMode

/**
 * Chiaro's own weather icons (committente, 11 Dec 2026, `tools/draw_icons.py`): that every
 * drawing a screen can ask for is one of the family's, on every road, and that the family
 * that was here before is gone; that what ships holds the contrast the tool measured; and
 * that the platform draws them as the board does.
 *
 * It reads the emitted files and not the tool's table: what ships is the file, and a hand
 * edit to a drawable would slip past a table nobody re-runs.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ChiaroFamilyTest {

    private val drawables = File("src/main/res/drawable")

    private fun files(prefix: String) =
        drawables.listFiles { f -> f.extension == "xml" && f.name.startsWith(prefix) }.orEmpty().toList()

    /** One of the family's, with its twin for a dark ground. */
    private fun assertOwn(what: String, drawing: Int) {
        assertTrue("$what is not a drawing of the family", drawing in ChiaroFamily.byName.values)
        assertEquals("$what on a light ground", drawing, ChiaroIcons.onGround(drawing, darkGround = false))
        assertEquals(
            "$what on a dark ground",
            ChiaroFamily.darkOf.getValue(drawing),
            ChiaroIcons.onGround(drawing, darkGround = true)
        )
    }

    @Test
    fun `every state takes one of the family's conditions`() {
        val conditions = ChiaroFamily.conditions.map { ChiaroFamily.byName.getValue(it) }.toSet()
        val codes = WmoCode.entries.map { it.code } + listOf(-1, 4, 999)
        codes.forEach { code ->
            listOf(false, true).forEach { night ->
                val drawing = ChiaroIcons.conditionDrawing(code, night)
                assertOwn("code $code (night=$night)", drawing)
                assertTrue("code $code (night=$night) takes a drawing that is not a condition", drawing in conditions)
                listOf(false, true).forEach { dark ->
                    assertEquals(
                        ChiaroIcons.onGround(drawing, dark),
                        ChiaroIcons.conditionRes(code, night, dark)
                    )
                }
            }
        }
    }

    @Test
    fun `every moment of the sky and every phase of the moon takes one of the family's`() {
        SkyJobCatalog.all.forEach { job ->
            val drawing = ChiaroIcons.skyJobDrawing(job.id)
            assertOwn("the sky's ${job.id}", drawing)
            assertEquals(ChiaroFamily.darkOf.getValue(drawing), ChiaroIcons.skyJobRes(job.id, darkGround = true))
        }
        MoonPhase.entries.forEach { phase ->
            val light = ChiaroIcons.moonPhaseRes(phase)
            assertOwn("the moon's $phase", light)
            assertEquals(ChiaroFamily.darkOf.getValue(light), ChiaroIcons.moonPhaseRes(phase, darkGround = true))
        }
    }

    /**
     * **None is left out, and none is left over.** Every drawing the app's sources name is
     * one of the family's, so [ChiaroIcons.onGround] finds its twin; every drawing of the
     * family is named by the sources, so the APK carries none that no code asks for; and
     * nothing in the sources or the resources names a drawing of the family that was here
     * until 11 Dec 2026, whose files are gone.
     */
    @Test
    fun `the app names every drawing of the family and no other weather drawing`() {
        val sources = File("src/main/kotlin").walkTopDown()
            .filter { it.extension == "kt" && it.name != "ChiaroFamily.kt" }.toList()
        val named = Regex("""R\.drawable\.(ch_[a-z0-9_]+)""")
        val names = sources.flatMap { file -> named.findAll(file.readText()).map { it.groupValues[1] } }.toSet()
        val family = ChiaroFamily.byName.keys.map { "ch_" + it.replace("-", "_") }.toSet()
        assertEquals("named by the app and not in the family", emptySet<String>(), names - family)
        assertEquals("in the family and named by nothing", emptySet<String>(), family - names)

        val old = Regex("""\bmc3[a-z]*_[a-z0-9_]+|\bmc_ease_[a-z0-9_]+""")
        val left = File("src/main").walkTopDown()
            .filter { it.extension == "kt" || it.extension == "xml" }
            .flatMap { file -> old.findAll(file.readText()).map { "${file.name}: ${it.value}" } }
            .toList()
        assertTrue("still named from the old family:\n" + left.distinct().joinToString("\n"), left.isEmpty())
        assertTrue("files of the old family are still here", files("mc3").isEmpty())
    }

    @Test
    fun `the two grounds hold the same drawings, and no file is outside the table`() {
        assertEquals(89, ChiaroFamily.byName.size)
        assertEquals(28, ChiaroFamily.conditions.size)
        assertTrue(ChiaroFamily.byName.keys.containsAll(ChiaroFamily.conditions))
        assertEquals(ChiaroFamily.byName.values.toSet(), ChiaroFamily.darkOf.keys)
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

    /**
     * **A declared shortfall, held where it is.** A widget's sky card at its brightest (the
     * luminance white keeps [SkyInkContrast] on, DESIGN §2.5) is a mid-tone ground where the
     * sun of this family is under 3:1: its contour 2.62:1, its fill from 2.78:1 to 4.12:1.
     * The family before this one kept 3:1 there with a darker gold. It is an open point for a
     * phone at noon (`PLANNING.md`, «Le icone di Chiaro»), so this does not assert the floor:
     * it asserts that the sun does not get lighter than what was declared.
     */
    @Test
    fun `the sun on the brightest sky card is no lighter than declared`() {
        val brightest = 1.05 / SkyInkContrast - 0.05
        val inks = inkAttr.findAll(File(drawables, "chn_clear_day.xml").readText())
            .map { Color(0xFF000000 or it.groupValues[1].toLong(16)) }.toList()
        assertTrue("no sun colours found", inks.isNotEmpty())
        val ratios = inks.map { (luminance(it) + 0.05) / (brightest + 0.05) }
        assertTrue("the sun on the brightest sky card: $ratios", ratios.min() >= 2.6)
    }

    private fun drawn(res: Int, side: Int = Side): Bitmap {
        val drawable = checkNotNull(RuntimeEnvironment.getApplication().getDrawable(res))
        drawable.setBounds(0, 0, side, side)
        return Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888).also { drawable.draw(Canvas(it)) }
    }

    private fun named(name: String, dark: Boolean = false): Bitmap {
        val light = ChiaroFamily.byName.getValue(name)
        return drawn(if (dark) ChiaroFamily.darkOf.getValue(light) else light)
    }

    /** A point of the 64-unit box, in the bitmap's pixels. */
    private fun Bitmap.at(x: Float, y: Float): Int = getPixel((x * width / 64f).toInt(), (y * height / 64f).toInt())

    private fun light(pixel: Int) = luminance(Color(pixel))

    /** The box of a drawing's ink, in shares of its side: left, top, right, bottom. A sign
     * drawn lighter, a possible rain or the echo under a horizon (0.6), is ink; the halo is a
     * light (0.5 at its fullest) and stays under the floor. */
    private fun Bitmap.inkBox(): List<Float> {
        var left = width; var top = height; var right = -1; var bottom = -1
        for (y in 0 until height) for (x in 0 until width) {
            if (AndroidColor.alpha(getPixel(x, y)) > 140) {
                if (x < left) left = x
                if (x > right) right = x
                if (y < top) top = y
                if (y > bottom) bottom = y
            }
        }
        return listOf(left / width.toFloat(), top / height.toFloat(), (right + 1) / width.toFloat(), (bottom + 1) / height.toFloat())
    }

    /**
     * The review of the sizes (11 Dec 2026). The drawings are not brought to one size, as the
     * family before was: a body keeps its size from one drawing to the next, so a cloud does
     * not jump when it starts to rain. What is held instead:
     *
     * - **a body alone takes 0.60 of its box**, the sun and the moon's disc at the same 18
     *   units of radius, where the board's 14.5 left the sun at 0.49 among clouds 0.75 wide;
     * - **no drawing is small in its box**: the two sides of its ink have a geometric mean of
     *   0.48 at the least (the thermometer, which is tall and thin), 0.60 for a condition;
     * - **the air the widgets count on**: a condition's ink stays inside 0.06 to 0.95 of the
     *   box in height and 0.10 to 0.95 in width. The hours' strip stands its glyph against
     *   its two lines of text on that (`StripIconSize`), and the row's glyph is shifted in
     *   from the card's edge by it (`NowGlyphShift`).
     */
    @Test
    fun `the drawings fill their box, and keep the air the widgets count on`() {
        fun mean(box: List<Float>) = kotlin.math.sqrt((box[2] - box[0]) * (box[3] - box[1]))
        val phases = ChiaroFamily.byName.keys.filter { it.startsWith("moon-") && it != "moon-star" }
        assertEquals(MoonPhase.entries.size, phases.size)
        (listOf("clear-day", "uv", "uv-11-plus") + phases).forEach { name ->
            val box = named(name).inkBox()
            assertEquals("$name across", 0.60f, box[2] - box[0], 0.02f)
            assertEquals("$name in height", 0.60f, box[3] - box[1], 0.02f)
        }
        ChiaroFamily.byName.forEach { (name, res) ->
            val box = drawn(res).inkBox()
            val floor = if (name in ChiaroFamily.conditions) 0.58f else 0.46f
            assertTrue("$name is small in its box: ${mean(box)}", mean(box) >= floor)
        }
        ChiaroFamily.conditions.forEach { name ->
            listOf(false, true).forEach { dark ->
                val box = named(name, dark).inkBox()
                assertTrue("$name (dark=$dark) starts at ${box[1]} of its box", box[1] >= 0.06f)
                assertTrue("$name (dark=$dark) ends at ${box[3]} of its box", box[3] <= 0.955f)
                assertTrue("$name (dark=$dark) is ${box[0]} to ${box[2]} across", box[0] >= 0.10f && box[2] <= 0.95f)
            }
        }
    }

    private fun Bitmap.ink(): Int =
        (0 until width * height).count { AndroidColor.alpha(getPixel(it % width, it / width)) > 200 }

    /**
     * The platform's renderer, which is the widgets' and the notifications', draws what the
     * board shows: ink in every drawing, the ramp lit from the upper left, the halo fading out,
     * a possible sign lighter than a sure one.
     */
    @Test
    fun `the platform draws them as the board does`() {
        (ChiaroFamily.darkOf.keys + ChiaroFamily.darkOf.values).forEach { res ->
            val ink = drawn(res).ink()
            assertTrue("drawing $res is almost empty: $ink pixels", ink > Side * Side / 50)
        }

        val sun = named("clear-day")
        assertEquals("the sun's centre is not opaque", 255, AndroidColor.alpha(sun.at(32f, 32f)))
        assertTrue(
            "the sun is not lit from the upper left",
            light(sun.at(25f, 25f)) > light(sun.at(39f, 39f)) + 0.05
        )
        // The sun alone: its disc ends at 14 of the box, its halo at 2.8.
        val nearHalo = AndroidColor.alpha(sun.at(32f, 10f))
        val farHalo = AndroidColor.alpha(sun.at(32f, 5f))
        assertTrue("the halo does not fade outwards: $nearHalo then $farHalo", nearHalo in (farHalo + 1)..140)
        assertEquals("the corner of the box is not empty", 0, AndroidColor.alpha(sun.at(1f, 1f)))
        // The contour is its own ink. The platform paints a path's fill and stroke with one
        // paint and leaves the fill's shader on it, so a contour written in the same path as
        // its ramp comes out in the ramp and disappears: the tool writes it as a path of its
        // own, and this is the pixel that says so (the top of the disc's edge).
        assertTrue(
            "the sun's contour is not drawn in its own ink",
            light(sun.at(32f, 14f)) < light(sun.at(32f, 18f)) - 0.2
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
                    val res = if (dark) ChiaroFamily.darkOf.getValue(light) else light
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
            // The disc alone is 18 units of radius: the limbs are at 14 and at 50.
            assertEquals("$name, left limb", sides.first, lit(name, 18.5f))
            assertEquals("$name, right limb", sides.second, lit(name, 45.5f))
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
                val res = if (dark) ChiaroFamily.darkOf.getValue(light) else light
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
