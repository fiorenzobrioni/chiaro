package com.callbackdev.chiaro.ui.today

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import kotlin.math.hypot

/** A name on the radar's map and where it stands; [spot] is its town's own point, which a water has not. */
internal class MapName(val text: String, val kind: Kind, val box: Rect, val spot: Offset? = null) {
    enum class Kind { CITY, TOWN, WATER }
}

/**
 * The names of a map of [view] pixels, [scale] of them a kilometre, a name never over another nor cut by the edge, nor on what is already [taken].
 * The cities first: from the phone (29 dic 2026), around Cavenago with a larger type, Lake Iseo's name had left no room for Bergamo's. Then
 * the waters, that have few places to be, then the towns that fit.
 */
internal fun Density.placeNames(
    ground: RadarGround, reachKm: Int, scale: Float, view: Size, italian: Boolean, taken: List<Rect>, measure: (String, MapName.Kind) -> Size
): List<MapName> {
    val near = reachKm <= RadarView.NEAR_KM
    val margin = 3.dp.toPx()
    val bounds = Rect(Offset.Zero, view)
    val boxes = taken.toMutableList()
    val names = mutableListOf<MapName>()
    fun free(box: Rect) = bounds.contains(box.topLeft) && bounds.contains(box.bottomRight) && boxes.none { it.overlaps(box) }
    fun at(east: Double, north: Double) =
        Offset(view.center.x + ((east - ground.east) * scale).toFloat(), view.center.y - ((north - ground.north) * scale).toFloat())
    fun put(name: MapName) {
        names += name
        boxes += name.box.inflate(margin)
    }

    val (gap, dot) = 6.dp.toPx() to 5.dp.toPx()
    fun towns(cities: Boolean) {
        for (town in ground.towns) {
            if (names.count { it.spot != null } == if (near) TOWNS_NEAR else TOWNS_WIDE) return
            if ((town.people >= if (near) CITY_NEAR else CITY_WIDE) != cities) continue
            if (hypot(town.east - ground.east, town.north - ground.north) < if (near) OWN_TOWN_NEAR_KM else OWN_TOWN_WIDE_KM) continue
            val spot = at(town.east, town.north)
            val mark = Rect(spot, dot)
            if (!free(mark) || names.any { it.spot != null && (it.spot - spot).getDistance() < TownsApart.toPx() }) continue
            val kind = if (cities) MapName.Kind.CITY else MapName.Kind.TOWN
            val text = town.name.said(italian)
            val size = measure(text, kind)
            val (left, right) = spot.x - gap - size.width to spot.x + gap
            val (above, under) = spot.y - gap - size.height to spot.y + gap
            // Beside it, over it, under it; then at its corners, which say a little less whose the name is.
            val corner = listOf(
                Offset(right, spot.y - size.height / 2), Offset(left, spot.y - size.height / 2),
                Offset(spot.x - size.width / 2, above), Offset(spot.x - size.width / 2, under),
                Offset(right - gap / 2, above + gap), Offset(right - gap / 2, under - gap),
                Offset(left + gap / 2, above + gap), Offset(left + gap / 2, under - gap)
            ).firstOrNull { free(Rect(it, size).inflate(margin)) } ?: continue
            put(MapName(text, kind, Rect(corner, size), spot))
            boxes += mark
        }
    }

    towns(cities = true)
    // A lake is named where its water is, and the name may reach over the shore: on two lines it seldom does.
    ground.lakes.filter { it.sizeKm2 >= if (near) LAKE_NEAR_KM2 else LAKE_WIDE_KM2 }.forEach { lake ->
        val text = lake.name.said(italian).replaceFirst(LAST_SPACE, "\n")
        val size = measure(text, MapName.Kind.WATER)
        val middle = at(lake.east, lake.north) - size.center
        val aside = listOf(0f to 0f, 0f to -0.6f, 0f to 0.6f, -0.6f to 0f, 0.6f to 0f)
        aside.map { (x, y) -> Rect(middle + Offset(x * size.width, y * size.height), size) }.firstOrNull(::free)
            ?.let { put(MapName(text, MapName.Kind.WATER, it)) }
    }
    seas(ground, reachKm, scale, view, italian, margin, ::free, measure, ::put)
    towns(cities = false)
    return names
}

/** A sea is named in open water, whole on it; where there is much of it, as near the place as it can. */
private fun Density.seas(
    ground: RadarGround, reachKm: Int, scale: Float, view: Size, italian: Boolean, margin: Float, free: (Rect) -> Boolean,
    measure: (String, MapName.Kind) -> Size, put: (MapName) -> Unit
) {
    fun offshore(at: Offset) = ground.offshoreKm(((at.x - view.center.x) / scale).toDouble(), ((at.y - view.center.y) / scale).toDouble())
    val step = view.minDimension / SEA_STEPS
    val spots = (1 until SEA_STEPS).flatMap { r -> (1 until SEA_STEPS).map { c -> Offset(c * step, r * step) } }
        .map { it to offshore(it) }
        .filter { it.second > 0 }
        .sortedWith(compareByDescending<Pair<Offset, Double>> { minOf(it.second, reachKm * OPEN_WATER) }.thenBy { (it.first - view.center).getDistance() })
    val written = mutableSetOf<RadarLand.Name>()
    for ((spot, _) in spots) {
        val name = ground.seaAt(((spot.x - view.center.x) / scale).toDouble(), ((spot.y - view.center.y) / scale).toDouble()) ?: continue
        if (name in written) continue
        val text = name.said(italian)
        val size = measure(text, MapName.Kind.WATER)
        val box = Rect(spot - size.center, size)
        val afloat = listOf(box.topLeft, box.topRight, box.bottomLeft, box.bottomRight).all { offshore(it) * scale >= 6.dp.toPx() }
        if (!afloat || !free(box.inflate(2 * margin))) continue
        put(MapName(text, MapName.Kind.WATER, box))
        written += name
    }
}

/** How many towns at the most at the two distances, how large one is to be a city, and how near the place it is the place's own. */
private const val TOWNS_NEAR = 9
private const val TOWNS_WIDE = 11
private const val CITY_NEAR = 30_000
private const val CITY_WIDE = 60_000
private const val OWN_TOWN_NEAR_KM = 4.0
private const val OWN_TOWN_WIDE_KM = 9.0
private val TownsApart = 36.dp

/** The smallest lake that is named, in square kilometres. */
private const val LAKE_NEAR_KM2 = 10.0
private const val LAKE_WIDE_KM2 = 35.0
private val LAST_SPACE = Regex(" (?=\\S+$)")

private const val SEA_STEPS = 20
/** Open enough, as a share of the distance shown: past it a spot is no better for being farther from the shore. */
private const val OPEN_WATER = 0.2
