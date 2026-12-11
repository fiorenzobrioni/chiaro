package com.callbackdev.chiaro.ui.icons

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import androidx.compose.ui.graphics.Color
import com.callbackdev.chiaro.data.WeatherIcons
import com.callbackdev.chiaro.domain.WmoCode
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
 * Chiaro's own conditions (the trial of 11 Dec 2026, `tools/draw_conditions.py`): that every
 * state reaches one of them on every road, that what ships holds the contrast the tool
 * measured, and that the platform draws them as the board does.
 *
 * It reads the emitted files and not the tool's table, for the reason `IconContrastTest`
 * gives: what ships is the file.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ChiaroConditionsTest {

    private val drawables = File("src/main/res/drawable")

    private fun files(prefix: String) =
        drawables.listFiles { f -> f.extension == "xml" && f.name.startsWith(prefix) }.orEmpty().toList()

    @Test
    fun `every state takes one of Chiaro's drawings, whatever the style, and none moves`() {
        val codes = WmoCode.entries.map { it.code } + listOf(-1, 4, 999)
        codes.forEach { code ->
            listOf(false, true).forEach { night ->
                val line = ChiaroIcons.conditionLineRes(code, night)
                listOf(false, true).forEach { dark ->
                    val own = (if (dark) ChiaroConditions.darkOf else ChiaroConditions.lightOf)[line]
                    assertTrue("code $code (night=$night) has no drawing of the family", own != null)
                    WeatherIcons.entries.forEach { style ->
                        assertEquals(
                            "code $code (night=$night, $style, dark=$dark) is not the family's drawing",
                            own,
                            ChiaroIcons.styledRes(line, style, dark)
                        )
                        // Still for now: the twin of the drawing it replaced would be another
                        // drawing moving in its place.
                        assertNull(
                            "code $code (night=$night, $style, dark=$dark) moves",
                            ChiaroIcons.movingRes(line, style, dark)
                        )
                    }
                }
            }
        }
    }

    @Test
    fun `the two grounds hold the same 28 drawings, and no file is outside the table`() {
        assertEquals(28, ChiaroConditions.byName.size)
        assertEquals(ChiaroConditions.lightOf.keys, ChiaroConditions.darkOf.keys)
        assertEquals(ChiaroConditions.byName.values.toSet(), ChiaroConditions.lightOf.values.toSet())
        assertEquals(28, ChiaroConditions.darkOf.values.toSet().size)
        val names = ChiaroConditions.byName.keys.map { it.replace("-", "_") }.toSet()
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

    /**
     * The contour is what holds the drawing on its ground (the pastel fill does not, on the
     * paper), so every contour and every small sign owes 3:1 on both dresses' surfaces.
     *
     * **The one exception is declared, not hidden**: the two drops or flakes of a possible
     * state are drawn at 60% as the committente approved them, which is under 3:1 on the paper
     * (2.1:1, printed by the tool). The test holds that exception to the possible states alone.
     */
    @Test
    fun `every contour clears 3 to 1 on the ground its set is drawn for`() {
        val sets = listOf(
            "chn_" to listOf(ChiaroDarkScheme.surface, VividDarkScheme.surface),
            "ch_" to listOf(ChiaroLightScheme.surface, VividLightScheme.surface)
        )
        val offenders = mutableListOf<String>()
        sets.forEach { (prefix, grounds) ->
            val set = files(prefix)
            assertEquals("the $prefix* set is not whole: run tools/draw_conditions.py", 28, set.size)
            set.forEach { file ->
                file.readText().split("<path").drop(1).forEach { path ->
                    if ("android:strokeAlpha" in path) {
                        assertTrue("${file.name}: only a possible state is drawn lighter", "possible" in file.name)
                    } else {
                        inkAttr.findAll(path).forEach { match ->
                            val ink = Color(0xFF000000 or match.groupValues[1].toLong(16))
                            val worst = grounds.minOf { contrast(ink, it) }
                            if (worst < 3.0) offenders += "${file.name} #${match.groupValues[1]} %.2f:1".format(worst)
                        }
                    }
                }
            }
        }
        assertTrue("a contour under 3:1 (tools/draw_conditions.py):\n" + offenders.joinToString("\n"), offenders.isEmpty())
    }

    private fun drawn(res: Int, side: Int = Side): Bitmap {
        val drawable = checkNotNull(RuntimeEnvironment.getApplication().getDrawable(res))
        drawable.setBounds(0, 0, side, side)
        return Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888).also { drawable.draw(Canvas(it)) }
    }

    /** A point of the 64-unit box, in the bitmap's pixels. */
    private fun Bitmap.at(x: Float, y: Float): Int = getPixel((x * width / 64f).toInt(), (y * height / 64f).toInt())

    private fun light(pixel: Int) = luminance(Color(pixel))

    /**
     * The platform's renderer, which is the widgets' and the notifications', draws what the
     * board shows: ink in every drawing, the ramp lit from the upper left, the halo fading out,
     * a possible sign lighter than a sure one.
     */
    @Test
    fun `the platform draws them as the board does`() {
        (ChiaroConditions.lightOf.values + ChiaroConditions.darkOf.values).forEach { res ->
            val bitmap = drawn(res)
            val ink = (0 until Side * Side).count { AndroidColor.alpha(bitmap.getPixel(it % Side, it / Side)) > 200 }
            assertTrue("drawing $res is almost empty: $ink pixels", ink > Side * Side / 50)
        }

        val sun = drawn(ChiaroConditions.byName.getValue("clear-day"))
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

        val cloud = drawn(ChiaroConditions.byName.getValue("overcast"))
        assertTrue(
            "the cloud is not lit from the upper left",
            light(cloud.at(24f, 28f)) > light(cloud.at(46f, 42f)) + 0.03
        )
        assertTrue(
            "the cloud's contour is not drawn in its own ink",
            light(cloud.at(32f, 47f)) < light(cloud.at(32f, 43f)) - 0.2
        )

        // The first drop of the rain and of the possible rain, at the middle of its stroke.
        val sure = AndroidColor.alpha(drawn(ChiaroConditions.byName.getValue("rain")).at(21.2f, 50.5f))
        val possible = AndroidColor.alpha(drawn(ChiaroConditions.byName.getValue("rain-possible")).at(25.2f, 50.5f))
        assertEquals("a sure drop is not opaque", 255, sure)
        assertTrue("a possible drop is not lighter than a sure one: $possible", possible in 120..190)

        System.getenv("CHIARO_RENDER_DIR")?.let { dir -> sheet(File(dir, "chiaro-conditions.png")) }
    }

    /** Every drawing on the surface of its ground, for a look at the whole family. */
    private fun sheet(out: File) {
        val cell = 132
        val names = ChiaroConditions.byName.keys.toList()
        val columns = 10
        val rows = (names.size + columns - 1) / columns
        val page = Bitmap.createBitmap(columns * cell, rows * cell * 2, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(page)
        listOf(
            ChiaroConditions.lightOf to 0xFFFCF9F3.toInt(),
            ChiaroConditions.darkOf to 0xFF16130E.toInt()
        ).forEachIndexed { half, (table, ground) ->
            val top = half * rows * cell
            canvas.save()
            canvas.clipRect(0, top, page.width, top + rows * cell)
            canvas.drawColor(ground)
            canvas.restore()
            val light = ChiaroConditions.lightOf.entries.associate { (key, own) -> own to key }
            names.forEachIndexed { index, name ->
                val res = table.getValue(light.getValue(ChiaroConditions.byName.getValue(name)))
                val left = (index % columns) * cell + (cell - Side) / 2f
                val y = top + (index / columns) * cell + (cell - Side) / 2f
                canvas.drawBitmap(drawn(res), left, y, null)
            }
        }
        out.parentFile?.mkdirs()
        out.outputStream().use { page.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private companion object {
        const val Side = 96
    }
}
