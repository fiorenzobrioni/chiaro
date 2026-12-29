package com.callbackdev.chiaro.ui.today

import android.content.Context
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Density
import androidx.test.core.app.ApplicationProvider
import kotlin.math.hypot
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/** Which names the radar's map has, and where (29 dic 2026). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class RadarNamesTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val land = checkNotNull(runBlocking { RadarLand.load(context) })
    private val view = Size(352 * 2.4f, 352 * 2.4f)

    /** The names around a point in kilometres, with a type [scale] times the usual one: a letter is a little over half as wide as it is tall. */
    private fun names(east: Double, north: Double, reachKm: Int, scale: Float = 1f, taken: List<Rect> = emptyList(), italian: Boolean = true) =
        with(Density(2.4f)) {
            placeNames(RadarGround.of(context, land, east, north), reachKm, view.width / (2 * reachKm), view, italian, taken) { text, kind ->
                val sp = if (kind == MapName.Kind.CITY) 14f else 12f
                val lines = text.split("\n")
                Size(lines.maxOf { it.length } * sp * 0.58f * scale * 2.4f, lines.size * sp * 1.4f * scale * 2.4f)
            }
        }

    /** The committente's own place and phone: Lake Iseo's name stood where Bergamo's would, and Bergamo was not on the map. */
    @Test
    fun `around Cavenago there is Bergamo, whatever the type`() {
        listOf(1f, 1.15f, 1.3f).forEach { scale ->
            val said = names(-240.95, 402.94, 75, scale).map { it.text }
            assertTrue("$scale: $said", "Bergamo" in said && "Milano" in said && "Brescia" in said)
            assertTrue("$scale: $said", "Lago di\nComo" in said)
        }
    }

    @Test
    fun `no name is over another, over a mark, or cut`() {
        val corner = Rect(Offset(view.width - 300, view.height - 130), view.let { Offset(it.width, it.height) })
        val places = mutableListOf<RadarLand.Town>()
        land.towns.forEach { t -> if (places.none { hypot(it.east - t.east, it.north - t.north) < 170 }) places += t }
        places.forEach { place ->
            listOf(25, 75).forEach { reach ->
                val names = names(place.east, place.north, reach, 1.2f, listOf(corner))
                names.forEachIndexed { i, name ->
                    val where = "${place.name.said(true)} $reach: ${name.text}"
                    assertTrue(where, name.box.left >= 0 && name.box.top >= 0 && name.box.right <= view.width && name.box.bottom <= view.height)
                    assertTrue(where, !name.box.overlaps(corner))
                    names.drop(i + 1).forEach { other -> assertTrue("$where / ${other.text}", !name.box.overlaps(other.box)) }
                    names.mapNotNull { it.spot }.forEach { assertTrue("$where on a mark", !name.box.contains(it)) }
                }
                assertEquals(names.size, names.distinctBy { it.text }.size)
            }
        }
    }

    @Test
    fun `the seas are named in the reader's language, and a lake where it is`() {
        val genoa = land.towns.first { it.name.said(true) == "Genova" }
        assertTrue(names(genoa.east, genoa.north, 75).any { it.text == "Mar Ligure" })
        assertTrue(names(genoa.east, genoa.north, 75, italian = false).any { it.text == "Ligurian Sea" })
        val garda = land.towns.first { it.name.said(true) == "Desenzano del Garda" }
        assertTrue(names(garda.east, garda.north, 25).any { it.text == "Lago di\nGarda" })
    }
}
