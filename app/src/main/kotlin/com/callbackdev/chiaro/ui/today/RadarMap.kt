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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import androidx.core.net.toUri
import com.callbackdev.chiaro.R
import com.callbackdev.chiaro.data.radar.RadarSource
import com.callbackdev.chiaro.domain.NowcastEngine
import com.callbackdev.chiaro.domain.RadarAbsence
import com.callbackdev.chiaro.domain.RadarArea
import com.callbackdev.chiaro.domain.RadarAround
import com.callbackdev.chiaro.domain.RadarHour
import com.callbackdev.chiaro.domain.RadarLook
import com.callbackdev.chiaro.domain.RadarNow
import com.callbackdev.chiaro.domain.RadarRoad
import com.callbackdev.chiaro.domain.WeatherStateEngine
import com.callbackdev.chiaro.domain.WmoCode
import com.callbackdev.chiaro.ui.components.ChiaroSheet
import com.callbackdev.chiaro.ui.components.FittingText
import com.callbackdev.chiaro.ui.format.currentLocale
import com.callbackdev.chiaro.ui.icons.ChiaroIcons
import com.callbackdev.chiaro.ui.sky.SkyText
import com.callbackdev.chiaro.ui.theme.CardCorner
import com.callbackdev.chiaro.ui.theme.ChiaroColors
import com.callbackdev.chiaro.ui.theme.ChiaroMotion
import com.callbackdev.chiaro.ui.theme.ChiaroTheme
import com.callbackdev.chiaro.ui.theme.MapColors
import com.callbackdev.chiaro.ui.theme.forText
import com.callbackdev.chiaro.ui.theme.reducedMotion
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.asin
import kotlin.math.hypot
import kotlin.math.sqrt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

/**
 * «Pioggia nei dintorni» (committente, 27 dic 2026; DESIGN §8.3d): the radar's image around the place, drawn by
 * the app, on Today only when there is rain to look at. The card says in two lines what the image answers and a
 * sentence cannot show, how far and on which side, a shower or a front; its page is the image itself at two distances.
 */
data class RadarView(val area: RadarArea, val around: RadarAround) {
    /** The distance that shows the nearest rain best, of the ones the image has: on the card and as the page opens. */
    val bestKm: Int get() = if ((around.nearestKm ?: WIDE_KM) <= NEAR_KM / 2) NEAR_KM else minOf(WIDE_KM, area.reachKm)

    companion object {
        /** The closer of the image's two distances, and how near a rain has to be to open the section. */
        const val NEAR_KM = 25

        /** The image whatever it shows, no rain included. */
        fun whatever(area: RadarArea): RadarView = RadarView(area, RadarAround.of(area))

        /**
         * The section, or null: rain within [NEAR_KM], or anywhere in the image on a page that already speaks of rain
         * ([expected]: now, or within two hours), whose reader is asking where it is. A dry map is a card with nothing on it.
         */
        fun of(area: RadarArea?, expected: Boolean): RadarView? {
            val view = area?.let(::whatever) ?: return null
            val nearest = view.around.nearestKm ?: return null
            return if (nearest <= NEAR_KM || expected) view else null
        }
    }
}

/**
 * The radar at a place where there is one, whatever it says (28 dic 2026): what the last row of the details reads and what the radar's
 * page opens on, so that with a dry sky, or with no radar, the reader is told which of the two it is.
 *
 * @property absence why it has no word, or null.
 * @property view the image, where the look had one: the cards' look has none.
 * @property wet whether it rains at the place by the hero's own rule.
 */
data class RadarHere(val absence: RadarAbsence?, val view: RadarView?, val wet: Boolean) {
    companion object {
        /** Null before the first look, and abroad. */
        fun of(look: RadarLook?, now: Instant): RadarHere? {
            if (look == null) return null
            val seen = (look as? RadarLook.Seen)?.takeIf { RadarNow.absence(look, now) == null }
            return RadarHere(
                RadarNow.absence(look, now), seen?.area?.let(RadarView::whatever),
                wet = (seen?.sight?.nearMmPerHour ?: 0.0) >= RadarNow.WET_MM_PER_HOUR
            )
        }
    }
}

/** What falls may be snow where the air at the place is this cold: the radar measures the water alone. */
@StringRes
internal fun radarTitleRes(tempC: Double): Int =
    if (radarCold(tempC)) R.string.radar_title_cold else R.string.radar_title

internal fun radarCold(tempC: Double): Boolean = tempC <= WeatherStateEngine.RAIN_SNOW_C + SNOW_MARGIN_C

/** «Nessuna pioggia vista entro 25 km»: seen, because the finest does not show, and within as far as the image goes. */
internal fun radarNone(context: Context, reachKm: Int, cold: Boolean): String =
    context.getString(if (cold) R.string.radar_none_cold else R.string.radar_none, reachKm)

/** The image in its two lines, or in one where it has no rain: «A 4 km, verso est» and «Isolata, debole». */
internal fun radarLines(context: Context, view: RadarView, heroCode: Int, cold: Boolean): Pair<String, String?> =
    if (view.around.nearestKm == null) radarNone(context, view.area.reachKm, cold) to null
    else radarWhere(context, view.around, heroCode) to radarHow(context, view.around)

/** «A 12 km, verso ovest», or «Piove qui» under a hero that says so where the radar sees it too: over a storm that
 * is the forecast's alone the image has no rain on the place, and its nearest is what the card says. */
internal fun radarWhere(context: Context, around: RadarAround, heroCode: Int): String =
    if (around.here && WmoCode.isPrecipitation(heroCode)) {
        radarFallsHere(context, heroCode)
    } else {
        context.getString(
            R.string.radar_away, maxOf(1, around.nearestKm ?: 1),
            context.getString(SkyText.bearingRes((around.bearing ?: 0).toDouble()))
        )
    }

private fun radarFallsHere(context: Context, heroCode: Int): String = context.getString(
    with(HeadlineText) {
        Headline.Falling.of(heroCode).pick(R.string.radar_here_rain, R.string.radar_here_snow, R.string.radar_here_mixed)
    }
)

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
        // At the distance the page opens on (28 dic 2026): at seventy-five kilometres a rain four away stood under the place's own mark.
        RadarMap(
            view.area, rememberRadarPicture(view.area, CARD_DETAIL), reachKm = view.bestKm, detailed = false,
            modifier = Modifier.size(ThumbSide).clearAndSetSemantics { }
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.weight(1f).padding(start = 16.dp, top = 16.dp, bottom = 16.dp)
        ) {
            Text(radarWhere(context, view.around, heroCode), style = MaterialTheme.typography.titleMedium)
            Text(
                radarHow(context, view.around),
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        OpensMark()
    }
}

/** What a card that opens a page ends with, as the warnings' do; TalkBack has the action's own words. */
@Composable
private fun OpensMark() {
    Icon(
        Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 8.dp)
    )
}

/**
 * The radar's fixed place on Today (committente, 28 dic 2026; DESIGN §8.3d): the last row of the details, as wide as the grid and on
 * its ground, whatever the weather. The section over the hours comes with the rain and goes with it; this one stays, says in a
 * line what the radar sees or why it does not, and opens the same page. A row and not a tile: a tile is a number and what to do with it, and
 * opens nothing.
 */
@Composable
internal fun RadarRow(here: RadarHere, heroCode: Int, cold: Boolean, shape: Shape, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val (line, note) = radarRowLines(context, here, heroCode, cold)
    val quiet = MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .clickable(onClickLabel = stringResource(R.string.radar_open), onClick = onOpen)
            .padding(start = 16.dp, top = 16.dp, bottom = 16.dp)
    ) {
        Column(Modifier.weight(1f)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(ChiaroIcons.radar, contentDescription = null, tint = Color.Unspecified, modifier = Modifier.size(24.dp.forText()))
                Text(stringResource(R.string.radar_row_title), style = MaterialTheme.typography.labelLarge, color = quiet)
            }
            Text(line, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
            note?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = quiet, modifier = Modifier.padding(top = 2.dp)) }
        }
        OpensMark()
    }
}

/** What the row says: the image's own two lines, or that there is no rain as far as it was read, or why there is no radar. */
internal fun radarRowLines(context: Context, here: RadarHere, heroCode: Int, cold: Boolean): Pair<String, String?> = when (here.absence) {
    RadarAbsence.UNAVAILABLE -> context.getString(R.string.radar_row_unavailable) to context.getString(R.string.radar_row_retry)
    RadarAbsence.BLIND -> context.getString(R.string.radar_row_blind) to null
    RadarAbsence.PAUSED -> context.getString(R.string.radar_row_paused) to context.getString(R.string.radar_row_ask)
    null -> when {
        here.view != null -> radarLines(context, here.view, heroCode, cold)
        // The cards' look reads the place alone: it is all that is said.
        here.wet && WmoCode.isPrecipitation(heroCode) -> radarFallsHere(context, heroCode) to null
        else -> context.getString(if (cold) R.string.radar_none_here_cold else R.string.radar_none_here) to null
    }
}

/**
 * The radar's page: the image at the reader's distance, its legend, and what it does not say. It opens whole (28 dic 2026: at half height
 * the way to the last hour was under the screen's foot, and the image was cut), and stays for as long as the reader does: the rain that goes
 * and a radar that falls silent leave the last image under its own hour and say so. With no image yet, it waits for one or says that it did not come.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RadarSheet(
    here: RadarHere?, asking: Boolean, title: String, heroCode: Int, cold: Boolean, zone: ZoneId, timeFmt: DateTimeFormatter,
    hourOf: (RadarHour) -> Flow<RadarHour>, onRetry: () -> Unit, onDismiss: () -> Unit, place: String? = null
) {
    ChiaroSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberBottomSheetState(
            initialValue = SheetValue.Hidden, enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
        ),
        // The place's line stands in the air the handle leaves under it: nothing of the page moves down for it.
        handleTrim = if (place == null) 0.dp else PlaceLineRoom
    ) { RadarSheetContent(here, asking, title, heroCode, cold, zone, timeFmt, hourOf, onRetry, place) }
}

@Composable
internal fun RadarSheetContent(
    here: RadarHere?, asking: Boolean, title: String, heroCode: Int, cold: Boolean, zone: ZoneId, timeFmt: DateTimeFormatter,
    hourOf: (RadarHour) -> Flow<RadarHour>, onRetry: () -> Unit, place: String? = null
) {
    val kept = retain { mutableStateOf<RadarView?>(null) }
    val fresh = here?.view
    LaunchedEffect(fresh) { if (fresh != null) kept.value = fresh }
    val view = fresh ?: kept.value
    val absence = here?.absence?.takeUnless { asking || it == RadarAbsence.PAUSED }
    if (view != null) {
        RadarPage(view, title, heroCode, zone, timeFmt, hourOf, cold = cold, absence = absence.takeIf { fresh == null }, place = place)
    } else {
        RadarNoImage(title, waiting = here == null || asking || here.absence == RadarAbsence.PAUSED, absence, onRetry, place)
    }
}

/**
 * The page's title, and over it whose surroundings these are (committente, 28 dic 2026): the sheet covers the name at Today's top, and on the
 * map the middle keeps to the rain. Small and quiet, on one line: a long name in the title would take a second one from the image.
 */
@Composable
private fun RadarTitle(title: String, place: String?) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.padding(top = if (place == null) 8.dp else 0.dp)) {
        place?.let {
            Text(
                it, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        }
        Text(title, style = MaterialTheme.typography.headlineSmall)
    }
}

/** The page with nothing to draw: the image's own room, with the words in it, so that the image comes where they were. */
@Composable
private fun RadarNoImage(title: String, waiting: Boolean, absence: RadarAbsence?, onRetry: () -> Unit, place: String?) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, bottom = 24.dp)
    ) {
        RadarTitle(title, place)
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .widthIn(max = MapMax)
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(CardCorner))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(24.dp)
            ) {
                Text(
                    stringResource(
                        when {
                            waiting -> R.string.radar_page_waiting
                            absence == RadarAbsence.BLIND -> R.string.radar_page_blind
                            else -> R.string.radar_page_unavailable
                        }
                    ),
                    style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                )
                // A place the radar does not cover is not covered a moment later either.
                if (!waiting && absence != RadarAbsence.BLIND) {
                    FilledTonalButton(onClick = onRetry) { Text(stringResource(R.string.error_retry)) }
                }
            }
        }
        RadarCredit()
    }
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
    cold: Boolean = false,
    /** Why the radar has no word now, over the last image it gave. */
    absence: RadarAbsence? = null,
    /** The place's name, as Today's top says it. */
    place: String? = null,
    motion: RadarMotion = retain { RadarMotion(view) },
    initialReachKm: Int = if ((view.around.nearestKm ?: WIDE_KM) <= RadarView.NEAR_KM / 2) RadarView.NEAR_KM else WIDE_KM
) {
    LaunchedEffect(view) { motion.follow(view) }
    val context = LocalContext.current
    val reduced = reducedMotion()
    var wanted by rememberSaveable { mutableIntStateOf(initialReachKm) }
    // Never past the image: where only the near rows have come, what is beyond them is not dry.
    val reachKm = minOf(wanted, motion.area.reachKm)
    val locale = currentLocale()
    // The sentence is the last image's and stays while the hour goes by: it answers for now.
    val (where, how) = when (absence) {
        null -> radarLines(context, motion.latest, heroCode, cold)
        RadarAbsence.BLIND -> stringResource(R.string.radar_page_blind) to null
        else -> stringResource(R.string.radar_page_unavailable) to null
    }
    val timeOf = { at: Instant -> LocalDateTime.ofInstant(at, zone).format(timeFmt) }
    val picture = rememberRadarPictures(motion)
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, bottom = 24.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            RadarTitle(title, place)
            // Broken between the two, never at the dot, where a large type leaves no room for one line.
            FittingText(
                if (how == null) listOf(where)
                else listOf(stringResource(R.string.radar_sentence, where, how.replaceFirstChar { it.lowercase(locale) }), "$where\n$how"),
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
                DistanceChip(km, selected = km == reachKm, enabled = km <= motion.area.reachKm) { wanted = km }
            }
        }
        // Of the whole hour once it is there, so that the legend does not come and go with the images.
        val seen = motion.hour?.takeIf { it.settled }?.let { hour -> hour.frames.indices.mapNotNull(hour::areaAt) } ?: listOf(motion.view.area)
        RadarLegend(blind = seen.any { it.hasBlind })
        Text(stringResource(R.string.radar_note), style = MaterialTheme.typography.bodyMedium)
        RadarCredit(motion.area.road)
    }
}

/** By which of their roads the image on the page came ([RadarRoad]): in words, because «API» is nobody's but who writes one. */
@StringRes
private fun roadRes(road: RadarRoad): Int = when (road) {
    RadarRoad.SERVICE -> R.string.radar_road_service
    RadarRoad.SITE -> R.string.radar_road_site
}

/**
 * Whose the image is, by which road it came and, under it, the way to theirs: the whole country and the hours before, which this page leaves to them. Last, as on
 * the sheets of the warnings.
 */
@Composable
private fun RadarCredit(road: RadarRoad? = null) {
    val context = LocalContext.current
    Column {
        Text(
            // With no image there is no map either, and nobody to thank for it.
            (listOf(stringResource(R.string.radar_credit)) + road?.let {
                listOf(stringResource(roadRes(it)), stringResource(R.string.radar_map_credit))
            }.orEmpty()).joinToString("\n"),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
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

@Composable
private fun DistanceChip(km: Int, selected: Boolean, enabled: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        enabled = enabled,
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
    val unseen = ChiaroTheme.map.unseen
    val locale = currentLocale()
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        val bands = NowcastEngine.Intensity.entries.map { stringResource(bandRes(it)) to colors.radarBand(it) }
        val all = if (blind) bands + (stringResource(R.string.radar_unseen) to null) else bands
        all.forEach { (name, color) ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    Modifier.size(12.dp).clip(RoundedCornerShape(3.dp)).then(
                        if (color != null) Modifier.background(color)
                        else Modifier.drawBehind { drawRect(unseen, alpha = UNSEEN_TINT); stripes(unseen) }
                    )
                )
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

    fun ChiaroColors.rim(): Color = rainAt(96)
}

internal fun ChiaroColors.radarBand(intensity: NowcastEngine.Intensity): Color = with(RadarColors) { band(intensity) }

/** An image drawn, and the image it is of, which says where on the map it goes. */
internal class RadarPicture(val area: RadarArea, val bitmap: ImageBitmap, val unseen: ImageBitmap?)

/**
 * [area]'s rain in the theme's colours, made off the main thread. While the next one is made the one before it stays, of the same place
 * (28 dic 2026: at every new image the map was dry for as long as the drawing took); null when there is none.
 */
@Composable
internal fun rememberRadarPicture(area: RadarArea, detail: Int): RadarPicture? {
    val inks = radarInks()
    val made by produceState<RadarPicture?>(null, area, inks, detail) {
        value = withContext(Dispatchers.Default) { inks.draw(area, detail) }
    }
    return made?.takeIf { it.area.isOfPlace(area) }
}

/**
 * The picture of the image [motion] is on, and the lap that turns them. In motion each is drawn once, as its image arrives, at
 * half the detail (1.5 MB instead of 5.8: thirteen of them are held together); the last one, and any other the reader stops on,
 * at the page's own. A picture is only ever the one of its own hour: the lap waits for the next to be drawn.
 */
@Composable
private fun rememberRadarPictures(motion: RadarMotion): RadarPicture? {
    val inks = radarInks()
    val drawn = remember(inks) { mutableStateMapOf<RadarArea, RadarPicture>() }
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
    val still by produceState<RadarPicture?>(null, area, motion.playing, inks) {
        if (motion.playing || area == motion.view.area) {
            value = null
        } else {
            // Not for the images a finger only crosses.
            delay(STILL_AFTER_MS)
            value = withContext(Dispatchers.Default) { inks.draw(area, PAGE_DETAIL) }
        }
    }
    return if (area == motion.view.area) last?.takeIf { it.area == area } ?: drawn[area] ?: last
    else still?.takeIf { it.area == area } ?: drawn[area]
}

/** The rain's colours in the theme, one thing to key a picture on. */
private data class RadarInks(val bands: List<Color>, val edge: Color) {
    fun draw(area: RadarArea, detail: Int) = RadarPicture(area, radarBitmap(area, bands, edge, detail), unseenBitmap(area))
}

@Composable
private fun radarInks(): RadarInks {
    val colors = ChiaroTheme.colors
    return RadarInks(NowcastEngine.Intensity.entries.map { colors.radarBand(it) }, with(RadarColors) { colors.rim() })
}

/** The land under [area] in the theme's colours; null until it is made, and where its files do not read. */
@Composable
internal fun rememberRadarGround(area: RadarArea): Pair<RadarGround, RadarGround.Picture>? {
    val context = LocalContext.current
    val colors = ChiaroTheme.map
    val made by produceState(RadarGroundShelf.held(area, colors), area.placeEast, area.placeNorth, colors) {
        value = RadarGroundShelf.held(area, colors) ?: RadarGround.around(context, area)?.let { ground ->
            withContext(Dispatchers.Default) { ground to ground.paint(colors) }
        }?.also { RadarGroundShelf.last = it }
    }
    return made?.takeIf { (ground, picture) -> ground.isOf(area) && picture.colors == colors }
}

/** The last ground drawn: the page opens on the one its card has under the finger, not on a plain that fills a moment later. */
private object RadarGroundShelf {
    @Volatile
    var last: Pair<RadarGround, RadarGround.Picture>? = null

    fun held(area: RadarArea, colors: MapColors) = last?.takeIf { (ground, picture) -> ground.isOf(area) && picture.colors == colors }
}

/**
 * The image drawn: the land with its relief, its waters and its rivers ([RadarGround]), the rain in its three bands over it, and over the
 * rain what tells the reader where they are: the borders, the place in the middle with rings that say the distance, and on the page
 * the names of towns, seas and lakes. Changing distance is a zoom on the place, never another picture.
 */
@Composable
internal fun RadarMap(area: RadarArea, picture: RadarPicture?, reachKm: Int, detailed: Boolean, modifier: Modifier = Modifier) {
    val colors = ChiaroTheme.map
    val land = rememberRadarGround(area)
    val reach by animateFloatAsState(reachKm.toFloat(), ChiaroMotion.spatial(reducedMotion()), label = "radar reach")
    val measurer = rememberTextMeasurer()
    val type = MaterialTheme.typography
    val styles = remember(type, colors) {
        MapStyles(
            city = type.labelLarge.copy(color = colors.ink, fontWeight = FontWeight.SemiBold),
            town = type.labelMedium.copy(color = colors.ink),
            water = type.labelMedium.copy(color = colors.waterInk, fontStyle = FontStyle.Italic, textAlign = TextAlign.Center),
            ring = type.labelSmall.copy(color = colors.ring)
        )
    }
    val italian = currentLocale().language == "it"
    val ringText = stringResource(R.string.radar_ring)
    Canvas(modifier.background(colors.plain)) {
        val scale = size.minDimension / (2 * reach)
        val near = reachKm <= RadarView.NEAR_KM
        clipRect {
            land?.let { (ground, painted) -> ground(ground, painted, scale, near, detailed) }
            picture?.let { rain(it, area, land?.first, colors, scale, near, detailed) }
            if (detailed) land?.let { (ground, _) -> borders(ground, colors, scale) }
            val taken = mutableListOf(Rect(center, PlaceRing.toPx() + 7.dp.toPx()))
            // One ring on the card, whose picture is of two scales: it says which.
            rings(reachKm).let { if (detailed) it else it.take(1) }.forEach { km ->
                taken += ring(measurer.measure(ringText.format(km), styles.ring), km * scale, colors)
            }
            if (detailed) land?.let { (ground, _) -> names(ground, reachKm, scale, italian, measurer, styles, colors, taken) }
            // The place: a dark ring with a thin edge of the ground around it, and no hue, which is the rain's. Open in the middle (28 dic
            // 2026): it was the ribbon's pale disc, and with its halo it hid the rain that matters most, the one on the place.
            val ring = (if (detailed) PlaceRing else PlaceRing * 0.75f).toPx()
            val ink = 2.dp.toPx()
            val edge = 1.25.dp.toPx()
            drawCircle(colors.halo, ring + edge / 2, center, style = Stroke(edge))
            drawCircle(colors.ink, ring - ink / 2, center, style = Stroke(ink))
        }
    }
}

private class MapStyles(val city: TextStyle, val town: TextStyle, val water: TextStyle, val ring: TextStyle)

/** What [draw]s in kilometres from the place, at [scale] pixels each: a stroke's width is divided by it. */
private inline fun DrawScope.inKm(scale: Float, draw: DrawScope.() -> Unit) = withTransform({
    translate(center.x, center.y)
    scale(scale, scale, Offset.Zero)
}, draw)

private fun RadarGround.waters(near: Boolean): Path = if (near) waters else largeWaters

/** The rivers' widths, the great ones first; the smallest only from near, and never on the card. */
private fun riverWidths(near: Boolean, detailed: Boolean): List<Float> = when {
    near && detailed -> listOf(2.6f, 1.8f, 1.1f)
    near || detailed -> listOf(1.7f, 1.1f, 0f)
    else -> listOf(1.2f, 0.8f, 0f)
}

private fun coastWidth(detailed: Boolean) = if (detailed) 0.9f else 0.6f

private fun DrawScope.rivers(ground: RadarGround, color: Color, scale: Float, near: Boolean, detailed: Boolean, mode: BlendMode = BlendMode.SrcOver) =
    ground.rivers.zip(riverWidths(near, detailed)).forEach { (path, width) ->
        if (width > 0) drawPath(
            path, color, style = Stroke(width.dp.toPx() / scale, cap = StrokeCap.Round, join = StrokeJoin.Round), blendMode = mode
        )
    }

private fun DrawScope.ground(ground: RadarGround, painted: RadarGround.Picture, scale: Float, near: Boolean, detailed: Boolean) {
    val tile = painted.land
    withTransform({
        translate(center.x + tile.x * scale, center.y + tile.y * scale)
        scale(tile.kmPerPixel * scale, tile.kmPerPixel * scale, Offset.Zero)
    }) { drawImage(tile.image, filterQuality = FilterQuality.Medium) }
    inKm(scale) {
        // Before the lakes, which a river crosses under.
        rivers(ground, painted.colors.river, scale, near, detailed)
        drawPath(ground.waters(near), painted.water)
        drawPath(ground.waters(near), painted.colors.coast, style = Stroke(coastWidth(detailed).dp.toPx() / scale, join = StrokeJoin.Round))
    }
}

/** The rain, with the coast and the rivers still faintly there under it, and stripes over what the radar does not see. */
private fun DrawScope.rain(
    picture: RadarPicture, area: RadarArea, ground: RadarGround?, colors: MapColors, scale: Float, near: Boolean, detailed: Boolean
) {
    val corner = Offset(
        center.x + ((picture.area.west - area.placeEast) * scale).toFloat(), center.y - ((picture.area.north - area.placeNorth) * scale).toFloat()
    )
    val at = IntOffset(corner.x.toInt(), corner.y.toInt())
    val side = (picture.area.size * scale).toInt()
    inLayer {
        drawImage(picture.bitmap, dstOffset = at, dstSize = IntSize(side, side), filterQuality = FilterQuality.Medium)
        if (ground != null) inKm(scale) {
            rivers(ground, colors.underRain, scale, near, detailed, BlendMode.SrcAtop)
            drawPath(
                ground.waters(near), colors.underRain, style = Stroke(coastWidth(detailed).dp.toPx() / scale, join = StrokeJoin.Round),
                blendMode = BlendMode.SrcAtop
            )
        }
    }
    picture.unseen?.let { unseen ->
        inLayer {
            drawRect(colors.unseen, alpha = UNSEEN_TINT)
            stripes(colors.unseen)
            drawImage(unseen, dstOffset = at, dstSize = IntSize(side, side), filterQuality = FilterQuality.Low, blendMode = BlendMode.DstIn)
        }
    }
}

private inline fun DrawScope.inLayer(draw: DrawScope.() -> Unit) {
    drawContext.canvas.saveLayer(Rect(Offset.Zero, size), Paint())
    draw()
    drawContext.canvas.restore()
}

/** The convention for «no data here»: a flat grey, on a map that has a sea, would be one more water. */
internal fun DrawScope.stripes(color: Color) {
    val step = 7.dp.toPx()
    var x = -size.height
    while (x < size.width) {
        drawLine(color, Offset(x, size.height), Offset(x + size.height, 0f), strokeWidth = 1.dp.toPx(), alpha = STRIPE_ALPHA)
        x += step
    }
}

/** The borders, dashed so that none is taken for a road or a shore: a country's longer and heavier. */
private fun DrawScope.borders(ground: RadarGround, colors: MapColors, scale: Float) = inKm(scale) {
    fun dashed(width: Float, on: Float, off: Float) = Stroke(
        width.dp.toPx() / scale, join = StrokeJoin.Round,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(on.dp.toPx() / scale, off.dp.toPx() / scale))
    )
    drawPath(ground.regions, colors.border, style = dashed(1f, 4f, 3f))
    drawPath(ground.countries, colors.border, style = dashed(1.5f, 8f, 3f))
}

/** A ring open at its top, where its kilometres are written: a line through a word is a word struck out. */
private fun DrawScope.ring(text: TextLayoutResult, radius: Float, colors: MapColors): Rect {
    val half = text.size.width / 2f + 4.dp.toPx()
    val gap = Math.toDegrees(asin((half / radius).coerceAtMost(1f)).toDouble()).toFloat()
    drawArc(
        colors.ring.copy(alpha = RING_ALPHA), startAngle = 270 + gap, sweepAngle = 360 - 2 * gap, useCenter = false,
        topLeft = center - Offset(radius, radius), size = Size(2 * radius, 2 * radius), style = Stroke(1.dp.toPx())
    )
    val corner = Offset(center.x - text.size.width / 2f, center.y - radius - text.size.height / 2f)
    label(text, corner, colors.halo)
    return Rect(corner, text.size.toSize())
}

/** Words on the image keep the ground around their letters: a name over a heavy rain is still read. */
private fun DrawScope.label(text: TextLayoutResult, corner: Offset, ground: Color) {
    drawText(text, color = ground, topLeft = corner, drawStyle = Stroke(3.dp.toPx(), join = StrokeJoin.Round))
    // The fill is said: a layout keeps the last style it was drawn with, and the name came out as its own halo.
    drawText(text, color = text.layoutInput.style.color, topLeft = corner, drawStyle = Fill)
}

/** The names, a name never over another nor cut by the edge: the waters first, that have one place to be, then the largest towns that fit. */
private fun DrawScope.names(
    ground: RadarGround, reachKm: Int, scale: Float, italian: Boolean, measurer: TextMeasurer, styles: MapStyles, colors: MapColors,
    taken: MutableList<Rect>
) {
    val near = reachKm <= RadarView.NEAR_KM
    val margin = 3.dp.toPx()
    val bounds = Rect(Offset.Zero, size)
    fun free(box: Rect) = bounds.contains(box.topLeft) && bounds.contains(box.bottomRight) && taken.none { it.overlaps(box) }
    fun at(east: Double, north: Double) =
        Offset(center.x + ((east - ground.east) * scale).toFloat(), center.y - ((north - ground.north) * scale).toFloat())

    val written = mutableSetOf<RadarLand.Name>()
    // A lake is named where its water is, and the name may reach over the shore: on two lines it seldom does.
    ground.lakes.filter { it.sizeKm2 >= if (near) LAKE_NEAR_KM2 else LAKE_WIDE_KM2 }.forEach { lake ->
        val text = measurer.measure(lake.name.said(italian).replaceFirst(LAST_SPACE, "\n"), styles.water)
        val box = Rect(at(lake.east, lake.north) - text.size.toSize().center, text.size.toSize())
        if (free(box)) {
            label(text, box.topLeft, colors.waterHalo)
            taken += box.inflate(margin)
        }
    }
    // A sea is named in open water, whole on it; where there is much of it, as near the place as it can.
    val step = size.minDimension / SEA_STEPS
    val spots = (1 until SEA_STEPS).flatMap { r -> (1 until SEA_STEPS).map { c -> Offset(c * step, r * step) } }
        .map { it to ground.offshoreKm(((it.x - center.x) / scale).toDouble(), ((it.y - center.y) / scale).toDouble()) }
        .filter { it.second > 0 }
        .sortedWith(compareByDescending<Pair<Offset, Double>> { minOf(it.second, reachKm * OPEN_WATER) }.thenBy { (it.first - center).getDistance() })
    for ((spot, _) in spots) {
        val name = ground.seaAt(((spot.x - center.x) / scale).toDouble(), ((spot.y - center.y) / scale).toDouble()) ?: continue
        if (name in written) continue
        val text = measurer.measure(name.said(italian), styles.water)
        val box = Rect(spot - text.size.toSize().center, text.size.toSize())
        val afloat = listOf(box.topLeft, box.topRight, box.bottomLeft, box.bottomRight).all {
            ground.offshoreKm(((it.x - center.x) / scale).toDouble(), ((it.y - center.y) / scale).toDouble()) * scale >= 6.dp.toPx()
        }
        if (!afloat || !free(box.inflate(2 * margin))) continue
        label(text, box.topLeft, colors.waterHalo)
        taken += box.inflate(margin)
        written += name
    }
    var left = if (near) TOWNS_NEAR else TOWNS_WIDE
    val drawn = mutableListOf<Offset>()
    val (gap, dot) = 6.dp.toPx() to 5.dp.toPx()
    for (town in ground.towns) {
        if (left == 0) break
        if (hypot(town.east - ground.east, town.north - ground.north) < if (near) OWN_TOWN_NEAR_KM else OWN_TOWN_WIDE_KM) continue
        val spot = at(town.east, town.north)
        val mark = Rect(spot, dot)
        if (!free(mark) || drawn.any { (it - spot).getDistance() < TownsApart.toPx() }) continue
        val city = town.people >= if (near) CITY_NEAR else CITY_WIDE
        val text = measurer.measure(town.name.said(italian), if (city) styles.city else styles.town)
        val (width, height) = text.size.width.toFloat() to text.size.height.toFloat()
        val corner = listOf(
            Offset(spot.x + gap, spot.y - height / 2), Offset(spot.x - gap - width, spot.y - height / 2),
            Offset(spot.x - width / 2, spot.y - gap - height), Offset(spot.x - width / 2, spot.y + gap)
        ).firstOrNull { free(Rect(it, Size(width, height)).inflate(margin)) } ?: continue
        val radius = (if (city) 2.6.dp else 2.dp).toPx()
        drawCircle(colors.halo, radius + 1.2.dp.toPx(), spot)
        drawCircle(colors.ink, radius, spot)
        label(text, corner, colors.halo)
        taken += Rect(corner, Size(width, height)).inflate(margin)
        taken += mark
        drawn += spot
        left--
    }
}

private fun rings(reachKm: Int): List<Int> = if (reachKm <= RadarView.NEAR_KM) listOf(10, 20) else listOf(25, 50)

/**
 * The squares as a picture: [detail] pixels a kilometre, the rain between two squares' centres read between their values, so that
 * a band has a shape and not a staircase; its outer edge in [edge], the one that clears 3:1 on the ground. What the radar does not see is [unseenBitmap]'s.
 */
internal fun radarBitmap(area: RadarArea, bands: List<Color>, edge: Color, detail: Int): ImageBitmap {
    val side = area.size * detail
    // The square root brings a cloudburst and a light rain near enough for what lies between them to mean something.
    val root = FloatArray(area.size * area.size) { i ->
        val rain = area.rainAt(i / area.size, i % area.size)
        // A lone wet square is not drawn, as it is not said ([RadarArea.isRain]).
        if (rain.isNaN() || area.isWet(i / area.size, i % area.size) && !area.isRain(i / area.size, i % area.size)) 0f else sqrt(rain)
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
                else -> 0
            }
        }
    }
    val fill = IntArray(3) { bands[it].toArgb() }
    val rim = edge.toArgb()
    val pixels = IntArray(side * side) { p ->
        when (val b = band[p].toInt()) {
            0 -> 0
            else -> {
                val x = p % side
                val y = p / side
                val outer = b == 1 && (
                    x > 0 && band[p - 1] == ZERO || x < side - 1 && band[p + 1] == ZERO ||
                        y > 0 && band[p - side] == ZERO || y < side - 1 && band[p + side] == ZERO
                    )
                if (outer) rim else fill[b - 1]
            }
        }
    }
    return android.graphics.Bitmap.createBitmap(pixels, side, side, android.graphics.Bitmap.Config.ARGB_8888).asImageBitmap()
}

/** Where the radar does not see, a pixel a square: the shape of the stripes. Null where it sees everything. */
internal fun unseenBitmap(area: RadarArea): ImageBitmap? {
    if (!area.hasBlind) return null
    val pixels = IntArray(area.size * area.size) { if (area.isSeen(it / area.size, it % area.size)) 0 else -1 }
    return android.graphics.Bitmap.createBitmap(pixels, area.size, area.size, android.graphics.Bitmap.Config.ARGB_8888).asImageBitmap()
}

/** The wider of the two distances: the whole image ([com.callbackdev.chiaro.data.radar.RadarSource.AREA_REACH]). */
internal const val WIDE_KM = 75

private const val SNOW_MARGIN_C = 2.0
/** At twenty-five kilometres a square is seven dp wide: eight pixels keep a shower's edge round. */
private const val PAGE_DETAIL = 8
private const val MOTION_DETAIL = 4
private const val STILL_AFTER_MS = 150L
private const val CARD_DETAIL = 3
private const val ZERO: Byte = 0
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
private const val RING_ALPHA = 0.4f
private const val UNSEEN_TINT = 0.12f
private const val STRIPE_ALPHA = 0.5f
private val ThumbSide = 128.dp
/** The place's line, 20dp, and the 2 under it, less the 8 that stand over the title without it. */
private val PlaceLineRoom = 14.dp
private val MapMax = 480.dp
private val PlaceRing = 6.dp
