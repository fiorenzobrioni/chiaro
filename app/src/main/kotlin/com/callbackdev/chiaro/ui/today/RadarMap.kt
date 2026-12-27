package com.callbackdev.chiaro.ui.today

import android.content.Context
import android.content.Intent
import androidx.annotation.StringRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.callbackdev.chiaro.R
import com.callbackdev.chiaro.data.radar.RadarSource
import com.callbackdev.chiaro.domain.NowcastEngine
import com.callbackdev.chiaro.domain.RadarArea
import com.callbackdev.chiaro.domain.RadarAround
import com.callbackdev.chiaro.domain.RadarHour
import com.callbackdev.chiaro.domain.RadarNow
import com.callbackdev.chiaro.domain.WeatherStateEngine
import com.callbackdev.chiaro.domain.WmoCode
import com.callbackdev.chiaro.ui.components.ChiaroSheet
import com.callbackdev.chiaro.ui.components.FittingText
import com.callbackdev.chiaro.ui.format.currentLocale
import com.callbackdev.chiaro.ui.sky.SkyText
import com.callbackdev.chiaro.ui.theme.CardCorner
import com.callbackdev.chiaro.ui.theme.ChiaroColors
import com.callbackdev.chiaro.ui.theme.ChiaroMotion
import com.callbackdev.chiaro.ui.theme.ChiaroTheme
import com.callbackdev.chiaro.ui.theme.reducedMotion
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.hypot
import kotlin.math.sqrt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * «Pioggia nei dintorni» (committente, 27 dic 2026; DESIGN §8.3d): the radar's image around the place, drawn by
 * the app, on Today only when there is rain to look at. The card says in two lines what the image answers and a
 * sentence cannot show, how far and on which side, a shower or a front; its page is the image itself at two distances.
 */
data class RadarView(val area: RadarArea, val around: RadarAround) {
    companion object {
        /** The closer of the image's two distances, and how near a rain has to be to open the section. */
        const val NEAR_KM = 25

        /**
         * The section, or null: rain within [NEAR_KM], or anywhere in the image on a page that already speaks of rain
         * ([expected]: now, or within two hours), whose reader is asking where it is. A dry map is a card with nothing on it.
         */
        fun of(area: RadarArea?, expected: Boolean): RadarView? {
            val around = area?.let(RadarAround::of) ?: return null
            val nearest = around.nearestKm ?: return null
            return if (nearest <= NEAR_KM || expected) RadarView(area, around) else null
        }
    }
}

/** What falls may be snow where the air at the place is this cold: the radar measures the water alone. */
@StringRes
internal fun radarTitleRes(tempC: Double): Int =
    if (tempC <= WeatherStateEngine.RAIN_SNOW_C + SNOW_MARGIN_C) R.string.radar_title_cold else R.string.radar_title

/** «A 12 km, verso ovest», or «Piove qui» under a hero that says so where the radar sees it too: over a storm that
 * is the forecast's alone the image has no rain on the place, and its nearest is what the card says. */
internal fun radarWhere(context: Context, around: RadarAround, heroCode: Int): String =
    if (around.here && WmoCode.isPrecipitation(heroCode)) {
        context.getString(
            with(HeadlineText) {
                Headline.Falling.of(heroCode).pick(R.string.radar_here_rain, R.string.radar_here_snow, R.string.radar_here_mixed)
            }
        )
    } else {
        context.getString(
            R.string.radar_away, maxOf(1, around.nearestKm ?: 1),
            context.getString(SkyText.bearingRes((around.bearing ?: 0).toDouble()))
        )
    }

/** «Sparsa, a tratti forte». */
internal fun radarHow(context: Context, around: RadarAround): String = context.getString(
    when (around.peak) {
        NowcastEngine.Intensity.LIGHT -> R.string.radar_how_light
        NowcastEngine.Intensity.MODERATE -> R.string.radar_how_moderate
        NowcastEngine.Intensity.HEAVY -> R.string.radar_how_heavy
    },
    context.getString(
        when (around.extent) {
            RadarAround.Extent.ISOLATED -> R.string.radar_isolated
            RadarAround.Extent.SCATTERED -> R.string.radar_scattered
            RadarAround.Extent.WIDESPREAD -> R.string.radar_widespread
        }
    )
)

/** The section's card: the image small, whole and still, and beside it what it says. */
@Composable
internal fun RadarCard(view: RadarView, heroCode: Int, onOpen: () -> Unit) {
    val context = LocalContext.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(CardCorner))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .clickable(onClickLabel = stringResource(R.string.radar_open), onClick = onOpen)
            .height(IntrinsicSize.Min)
    ) {
        RadarMap(
            view.area, rememberRadarPicture(view.area, CARD_DETAIL), reachKm = WIDE_KM, detailed = false,
            modifier = Modifier.size(ThumbSide).clearAndSetSemantics { }
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.weight(1f).padding(16.dp)
        ) {
            Text(radarWhere(context, view.around, heroCode), style = MaterialTheme.typography.titleMedium)
            Text(
                radarHow(context, view.around),
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** The section's page: the image at the reader's distance, its legend, and what it does not say. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RadarSheet(
    view: RadarView, title: String, heroCode: Int, zone: ZoneId, timeFmt: DateTimeFormatter, hourOf: (RadarHour) -> Flow<RadarHour>,
    onDismiss: () -> Unit
) {
    ChiaroSheet(onDismissRequest = onDismiss) { RadarPage(view, title, heroCode, zone, timeFmt, hourOf) }
}

/** It opens still, on the last image; [hourOf] brings the ones before it when the reader asks to see them move ([RadarMotion]). */
@Composable
internal fun RadarPage(
    view: RadarView,
    title: String,
    heroCode: Int,
    zone: ZoneId,
    timeFmt: DateTimeFormatter,
    hourOf: (RadarHour) -> Flow<RadarHour>,
    motion: RadarMotion = retain { RadarMotion(view) },
    initialReachKm: Int = if ((view.around.nearestKm ?: WIDE_KM) <= RadarView.NEAR_KM / 2) RadarView.NEAR_KM else WIDE_KM
) {
    LaunchedEffect(view) { motion.follow(view) }
    val context = LocalContext.current
    val reduced = reducedMotion()
    var reachKm by rememberSaveable { mutableIntStateOf(initialReachKm) }
    val quiet = MaterialTheme.colorScheme.onSurfaceVariant
    val locale = currentLocale()
    // The sentence is the last image's and stays while the hour goes by: it answers for now.
    val where = radarWhere(context, motion.view.around, heroCode)
    val how = radarHow(context, motion.view.around)
    val timeOf = { at: Instant -> LocalDateTime.ofInstant(at, zone).format(timeFmt) }
    val picture = rememberRadarPictures(motion)
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, bottom = 24.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(top = 8.dp)) {
            Text(title, style = MaterialTheme.typography.headlineSmall)
            // Broken between the two, never at the dot, where a large type leaves no room for one line.
            FittingText(
                listOf(stringResource(R.string.radar_sentence, where, how.replaceFirstChar { it.lowercase(locale) }), "$where\n$how"),
                style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface
            )
        }
        val described = stringResource(R.string.radar_image_desc, timeOf(motion.area.at), reachKm)
        RadarMap(
            motion.area, picture, reachKm = reachKm, detailed = true,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .widthIn(max = MapMax)
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(CardCorner))
                .semantics { contentDescription = described }
        )
        RadarHourControls(
            motion, timeOf, onAsk = { motion.ask(hourOf, play = !reduced) },
            modifier = Modifier.align(Alignment.CenterHorizontally).widthIn(max = MapMax)
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            modifier = Modifier.fillMaxWidth()
        ) {
            listOf(RadarView.NEAR_KM, WIDE_KM).forEach { km ->
                DistanceChip(km, selected = km == reachKm) { reachKm = km }
            }
        }
        // Of the whole hour once it is there, so that the legend does not come and go with the images.
        val seen = motion.hour?.takeIf { it.settled }?.let { hour -> hour.frames.indices.mapNotNull(hour::areaAt) } ?: listOf(motion.view.area)
        RadarLegend(blind = seen.any { it.hasBlind })
        Text(stringResource(R.string.radar_note), style = MaterialTheme.typography.bodyMedium)
        // Whose the image is and, under it, the way to theirs: the whole country and the hours before, which this page
        // leaves to them. Last, as on the sheets of the warnings.
        Column {
            Text(stringResource(R.string.radar_credit), style = MaterialTheme.typography.bodySmall, color = quiet)
            TextButton(
                onClick = {
                    // No browser: nothing happens, which beats a crash.
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, RadarSource.SITE_URL.toUri())) }
                },
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Text(stringResource(R.string.radar_site_open))
            }
        }
    }
}

@Composable
private fun DistanceChip(km: Int, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(stringResource(R.string.radar_within, km), softWrap = false) },
        leadingIcon = if (selected) {
            { Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(FilterChipDefaults.IconSize)) }
        } else null
    )
}

/** The three bands by name, as the quarters' chart names them, and the squares nobody sees where there are some. */
@Composable
private fun RadarLegend(blind: Boolean) {
    val colors = ChiaroTheme.colors
    val ink = MaterialTheme.colorScheme.onSurfaceVariant
    val hidden = blindColor()
    val locale = currentLocale()
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        val bands = NowcastEngine.Intensity.entries.map { stringResource(bandRes(it)) to colors.radarBand(it) }
        val all = if (blind) bands + (stringResource(R.string.radar_unseen) to hidden) else bands
        all.forEach { (name, color) ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.size(12.dp).clip(RoundedCornerShape(3.dp)).background(color))
                Text(name.replaceFirstChar { it.titlecase(locale) }, style = MaterialTheme.typography.labelMedium, color = ink)
            }
        }
    }
}

/**
 * The rain's fill ramp, further apart than on the quarters' bars: areas that touch must part from each other
 * (1.4:1 at the least, `PaletteContrastTest`). The lightest band does not clear a mark's 3:1 on the ground, and no
 * light band could beside two darker ones; its rim does, and the rim is what says where the rain ends.
 */
internal object RadarColors {
    fun ChiaroColors.band(intensity: NowcastEngine.Intensity): Color = rainAt(
        when (intensity) {
            NowcastEngine.Intensity.LIGHT -> 45
            NowcastEngine.Intensity.MODERATE -> 75
            NowcastEngine.Intensity.HEAVY -> 100
        }
    )

    fun ChiaroColors.rim(): Color = rainAt(90)
}

internal fun ChiaroColors.radarBand(intensity: NowcastEngine.Intensity): Color = with(RadarColors) { band(intensity) }

@Composable
private fun blindColor(): Color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)

/** [area]'s rain in the theme's colours, made off the main thread; null while it is. */
@Composable
internal fun rememberRadarPicture(area: RadarArea, detail: Int): ImageBitmap? {
    val inks = radarInks()
    val made by produceState<Pair<RadarArea, ImageBitmap>?>(null, area, inks, detail) {
        value = area to withContext(Dispatchers.Default) { inks.draw(area, detail) }
    }
    return made?.takeIf { it.first == area }?.second
}

/**
 * The picture of the image [motion] is on, and the lap that turns them. In motion each is drawn once, as its image arrives, at
 * half the detail (1.5 MB instead of 5.8: seven of them are held together); the last one, and any other the reader stops on,
 * at the page's own. A picture is only ever the one of its own hour: the lap waits for the next to be drawn.
 */
@Composable
private fun rememberRadarPictures(motion: RadarMotion): ImageBitmap? {
    val inks = radarInks()
    val drawn = remember(inks) { mutableStateMapOf<RadarArea, ImageBitmap>() }
    val hour = motion.hour
    LaunchedEffect(hour, drawn) {
        val areas = hour?.let { it.frames.indices.mapNotNull(it::areaAt) }.orEmpty()
        drawn.keys.retainAll(areas.toSet())
        areas.forEach { area -> if (area !in drawn) drawn[area] = withContext(Dispatchers.Default) { inks.draw(area, MOTION_DETAIL) } }
    }
    LaunchedEffect(motion.playing, drawn) {
        if (motion.playing) motion.lap { area -> snapshotFlow { area in drawn }.first { it } }
    }
    val last = rememberRadarPicture(motion.view.area, PAGE_DETAIL)
    val area = motion.area
    val still by produceState<Pair<RadarArea, ImageBitmap>?>(null, area, motion.playing, inks) {
        if (motion.playing || area == motion.view.area) {
            value = null
        } else {
            // Not for the images a finger only crosses.
            delay(STILL_AFTER_MS)
            value = area to withContext(Dispatchers.Default) { inks.draw(area, PAGE_DETAIL) }
        }
    }
    return if (area == motion.view.area) last ?: drawn[area] else still?.takeIf { it.first == area }?.second ?: drawn[area]
}

/** The rain's colours in the theme, one thing to key a picture on. */
private data class RadarInks(val bands: List<Color>, val edge: Color, val blind: Color) {
    fun draw(area: RadarArea, detail: Int): ImageBitmap = radarBitmap(area, bands, edge, blind, detail)
}

@Composable
private fun radarInks(): RadarInks {
    val colors = ChiaroTheme.colors
    return RadarInks(NowcastEngine.Intensity.entries.map { colors.radarBand(it) }, with(RadarColors) { colors.rim() }, blindColor())
}

/**
 * The image drawn: the rain in its three bands, the regions' borders and the coast over it, the place in the middle with
 * rings that say the distance, and on the page the names of the towns. Changing distance is a zoom on the place,
 * never another picture.
 */
@Composable
internal fun RadarMap(area: RadarArea, image: ImageBitmap?, reachKm: Int, detailed: Boolean, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val ground = scheme.surfaceContainerHigh
    val land by produceState<RadarLand?>(RadarLand.held) { value = RadarLand.load(context) }
    val reduced = reducedMotion()
    val reach by animateFloatAsState(reachKm.toFloat(), ChiaroMotion.spatial(reduced), label = "radar reach")
    val measurer = rememberTextMeasurer()
    val townStyle = MaterialTheme.typography.labelSmall.copy(color = scheme.onSurface)
    val ringStyle = MaterialTheme.typography.labelSmall.copy(color = scheme.onSurfaceVariant)
    val italian = currentLocale().language == "it"
    val ringText = stringResource(R.string.radar_ring)
    Canvas(modifier.background(ground)) {
        val scale = size.minDimension / (2 * reach)
        val centre = Offset(size.width / 2, size.height / 2)
        fun at(east: Double, north: Double) =
            Offset(centre.x + ((east - area.placeEast) * scale).toFloat(), centre.y - ((north - area.placeNorth) * scale).toFloat())
        clipRect {
            image?.let {
                val corner = at(area.west, area.north)
                val side = (area.size * scale).toInt()
                drawImage(
                    it, dstOffset = IntOffset(corner.x.toInt(), corner.y.toInt()), dstSize = IntSize(side, side),
                    filterQuality = FilterQuality.Medium
                )
            }
            val line = Stroke(width = (if (detailed) 1.25.dp else 0.75.dp).toPx(), join = StrokeJoin.Round)
            land?.lines?.forEach { points ->
                val path = Path()
                var near = false
                for (i in 0 until points.size / 2) {
                    val p = at(points[2 * i] / 10.0, points[2 * i + 1] / 10.0)
                    if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
                    near = near || (p.x in -size.width..2 * size.width && p.y in -size.height..2 * size.height)
                }
                if (near) drawPath(path, scheme.outline, style = line)
            }
            val taken = mutableListOf(Rect(centre, PlaceRing.toPx() + 4.dp.toPx()))
            if (detailed) {
                rings(reachKm).forEach { km ->
                    val radius = km * scale
                    drawCircle(scheme.outlineVariant, radius, centre, style = Stroke(1.dp.toPx()))
                    val text = measurer.measure(ringText.format(km), ringStyle)
                    val corner = Offset(centre.x - text.size.width / 2f, centre.y - radius - text.size.height / 2f)
                    label(text, corner, ground)
                    taken += Rect(corner, androidx.compose.ui.geometry.Size(text.size.width.toFloat(), text.size.height.toFloat()))
                }
                towns(land, area, reachKm, italian, measurer, townStyle, ground, scheme.onSurface, taken, ::at)
            }
            // The place: the day's ribbon's own mark, a pale disc in a dark ring, and no hue, which is the rain's.
            val dot = (if (detailed) PlaceDot else PlaceDot * 0.8f).toPx()
            drawCircle(ground, dot + 3.dp.toPx(), centre)
            drawCircle(scheme.onSurface, dot + 1.dp.toPx(), centre)
            drawCircle(ground, dot - 1.5.dp.toPx(), centre)
        }
    }
}

/** Words on the image keep the ground around their letters: a name over a heavy rain is still read. */
private fun DrawScope.label(text: TextLayoutResult, corner: Offset, ground: Color) {
    drawText(text, color = ground, topLeft = corner, drawStyle = Stroke(3.dp.toPx(), join = StrokeJoin.Round))
    // The fill is said: a layout keeps the last style it was drawn with, and the name came out as its own halo.
    drawText(text, color = text.layoutInput.style.color, topLeft = corner, drawStyle = Fill)
}

/** The largest towns that fit, a name never over another nor cut by the edge; the place's own is the dot. */
private fun DrawScope.towns(
    land: RadarLand?, area: RadarArea, reachKm: Int, italian: Boolean, measurer: TextMeasurer, style: TextStyle, ground: Color,
    ink: Color, taken: MutableList<Rect>, at: (Double, Double) -> Offset
) {
    var drawn = 0
    val bounds = Rect(Offset.Zero, size)
    for (town in land?.towns.orEmpty()) {
        if (drawn == MAX_TOWNS) break
        val away = hypot(town.east - area.placeEast, town.north - area.placeNorth)
        if (away > reachKm * 1.4 || away < OWN_TOWN_KM) continue
        val spot = at(town.east, town.north)
        val text = measurer.measure(if (italian) town.name else town.english, style)
        val gap = 5.dp.toPx()
        val width = text.size.width.toFloat()
        val height = text.size.height.toFloat()
        val corner = listOf(
            Offset(spot.x + gap, spot.y - height / 2), Offset(spot.x - gap - width, spot.y - height / 2)
        ).firstOrNull { c ->
            val box = Rect(c, androidx.compose.ui.geometry.Size(width, height)).inflate(3.dp.toPx())
            bounds.contains(box.topLeft) && bounds.contains(box.bottomRight) && taken.none { it.overlaps(box) }
        } ?: continue
        drawCircle(ground, 3.dp.toPx(), spot)
        drawCircle(ink, 2.dp.toPx(), spot)
        label(text, corner, ground)
        taken += Rect(corner, androidx.compose.ui.geometry.Size(width, height)).inflate(3.dp.toPx())
        drawn++
    }
}

private fun rings(reachKm: Int): List<Int> = if (reachKm <= RadarView.NEAR_KM) listOf(10, 20) else listOf(25, 50)

/**
 * The squares as a picture: [detail] pixels a kilometre, the rain between two squares' centres read between their values, so that
 * a band has a shape and not a staircase; its outer edge in [edge], the one that clears 3:1 on the ground. A square the radar does not see stays one, never a dry one.
 */
internal fun radarBitmap(area: RadarArea, bands: List<Color>, edge: Color, blind: Color, detail: Int): ImageBitmap {
    val side = area.size * detail
    // The square root brings a cloudburst and a light rain near enough for what lies between them to mean something.
    val root = FloatArray(area.size * area.size) { i ->
        area.rainAt(i / area.size, i % area.size).let { if (it.isNaN()) 0f else sqrt(it) }
    }
    val steps = floatArrayOf(
        sqrt(RadarNow.WET_MM_PER_HOUR.toFloat()), sqrt(RadarAround.LIGHT_MAX.toFloat()), sqrt(RadarAround.MODERATE_MAX.toFloat())
    )
    val band = ByteArray(side * side)
    for (y in 0 until side) {
        val v = (y + 0.5f) / detail - 0.5f
        val r = v.toInt().coerceIn(0, area.size - 2)
        val fy = (v - r).coerceIn(0f, 1f)
        for (x in 0 until side) {
            val u = (x + 0.5f) / detail - 0.5f
            val c = u.toInt().coerceIn(0, area.size - 2)
            val fx = (u - c).coerceIn(0f, 1f)
            val i = r * area.size + c
            val above = root[i] + (root[i + 1] - root[i]) * fx
            val below = root[i + area.size] + (root[i + area.size + 1] - root[i + area.size]) * fx
            val value = above + (below - above) * fy
            band[y * side + x] = when {
                value >= steps[2] -> 3
                value >= steps[1] -> 2
                value >= steps[0] -> 1
                area.isSeen(y / detail, x / detail) -> 0
                else -> -1
            }
        }
    }
    val fill = IntArray(3) { bands[it].toArgb() }
    val rim = edge.toArgb()
    val unseen = blind.toArgb()
    val pixels = IntArray(side * side) { p ->
        when (val b = band[p].toInt()) {
            0 -> 0
            -1 -> unseen
            else -> {
                val x = p % side
                val y = p / side
                val outer = b == 1 && (
                    x > 0 && band[p - 1] <= 0 || x < side - 1 && band[p + 1] <= 0 ||
                        y > 0 && band[p - side] <= 0 || y < side - 1 && band[p + side] <= 0
                    )
                if (outer) rim else fill[b - 1]
            }
        }
    }
    return android.graphics.Bitmap.createBitmap(pixels, side, side, android.graphics.Bitmap.Config.ARGB_8888).asImageBitmap()
}

/** What is under the rain: `radar_map_it.json`, written by `tools/gen_radar_map.py` in the mosaic's own plane. */
internal class RadarLand(
    /** East and north, one after the other, tenths of a kilometre. */
    val lines: List<IntArray>,
    /** The largest first. */
    val towns: List<Town>
) {
    class Town(val name: String, val english: String, val east: Double, val north: Double)

    companion object {
        @Volatile
        var held: RadarLand? = null
            private set

        /** Read once, off the main thread; null when it does not read, and the rain is drawn without it. */
        suspend fun load(context: Context): RadarLand? = held ?: withContext(Dispatchers.IO) {
            runCatching {
                val root = Json.parseToJsonElement(context.assets.open("radar_map_it.json").use { it.readBytes().decodeToString() }).jsonObject
                RadarLand(
                    lines = root.getValue("lines").jsonArray.map { line ->
                        val points = IntArray(line.jsonArray.size) { line.jsonArray[it].jsonPrimitive.int }
                        for (i in 2 until points.size) points[i] += points[i - 2]
                        points
                    },
                    towns = root.getValue("towns").jsonArray.map { row ->
                        val town = row.jsonArray
                        val name = town[0].jsonPrimitive.content
                        Town(
                            name, town.getOrNull(4)?.jsonPrimitive?.content ?: name,
                            town[1].jsonPrimitive.int / 10.0, town[2].jsonPrimitive.int / 10.0
                        )
                    }
                )
            }.getOrNull()?.also { held = it }
        }
    }
}

/** The wider of the two distances: the whole image ([com.callbackdev.chiaro.data.radar.RadarSource.AREA_REACH]). */
internal const val WIDE_KM = 75

private const val SNOW_MARGIN_C = 2.0
/** At twenty-five kilometres a square is seven dp wide: eight pixels keep a shower's edge round. */
private const val PAGE_DETAIL = 8
private const val MOTION_DETAIL = 4
private const val STILL_AFTER_MS = 150L
private const val CARD_DETAIL = 3
private const val MAX_TOWNS = 9
private const val OWN_TOWN_KM = 4.0
private val ThumbSide = 128.dp
private val MapMax = 480.dp
private val PlaceDot = 5.dp
private val PlaceRing = 9.dp
