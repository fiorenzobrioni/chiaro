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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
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
import com.callbackdev.chiaro.domain.RadarAbsence
import com.callbackdev.chiaro.domain.RadarArea
import com.callbackdev.chiaro.domain.RadarAround
import com.callbackdev.chiaro.domain.RadarBand
import com.callbackdev.chiaro.domain.RadarHour
import com.callbackdev.chiaro.domain.RadarLook
import com.callbackdev.chiaro.domain.RadarNow
import com.callbackdev.chiaro.domain.RadarMosaic
import com.callbackdev.chiaro.domain.RadarRoad
import com.callbackdev.chiaro.domain.RadarSnow
import com.callbackdev.chiaro.domain.WmoCode
import com.callbackdev.chiaro.ui.components.ChiaroSheet
import com.callbackdev.chiaro.ui.components.FittingText
import com.callbackdev.chiaro.ui.format.currentLocale
import com.callbackdev.chiaro.ui.icons.ChiaroIcons
import com.callbackdev.chiaro.ui.sky.SkyText
import com.callbackdev.chiaro.ui.theme.CardCorner
import com.callbackdev.chiaro.ui.theme.ChiaroMotion
import com.callbackdev.chiaro.ui.theme.ChiaroTheme
import com.callbackdev.chiaro.ui.theme.MapColors
import com.callbackdev.chiaro.ui.theme.forText
import com.callbackdev.chiaro.ui.theme.reducedMotion
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.asin
import kotlinx.coroutines.Dispatchers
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
         * What is fainter than a rain does not open it (30 dic 2026).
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
 * @property wet whether the radar has a rain at the place ([RadarNow.WET_MM_PER_HOUR]); the hero says it too, but for a light one the models have not confirmed.
 * @property faint whether there is something there that the rule does not call rain ([RadarBand.VERY_LIGHT]).
 */
data class RadarHere(val absence: RadarAbsence?, val view: RadarView?, val wet: Boolean, val faint: Boolean = false) {
    companion object {
        /** Null before the first look, and where there is no radar's image at all. */
        fun of(look: RadarLook?, now: Instant): RadarHere? {
            if (look == null) return null
            val seen = (look as? RadarLook.Seen)?.takeIf { RadarNow.absence(look, now) == null }
            val near = seen?.sight?.nearMmPerHour ?: 0.0
            val wet = near >= RadarNow.WET_MM_PER_HOUR
            return RadarHere(
                RadarNow.absence(look, now), seen?.area?.let(RadarView::whatever), wet, faint = !wet && near >= RadarBand.VERY_LIGHT.fromMmPerHour
            )
        }
    }
}

/** The section's and the page's title: what falls around the place may be snow, or not ([RadarSnow.maybe]). */
@StringRes
internal fun radarTitleRes(maySnow: Boolean): Int = if (maySnow) R.string.radar_title_cold else R.string.radar_title

/** «Nessuna pioggia vista entro 25 km»: seen, because the finest does not show, and within as far as the image goes. */
internal fun radarNone(context: Context, reachKm: Int, cold: Boolean): String =
    context.getString(if (cold) R.string.radar_none_cold else R.string.radar_none, reachKm)

/**
 * The image in its two lines, or in one where it has no rain: «A 4 km, verso est» and «Isolata, debole». They speak of the rain, from the hero's bar up;
 * what is fainter is the colour's to say and the scale's to name, but where it is all there is «no rain seen» would deny the map (30 dic 2026).
 */
internal fun radarLines(context: Context, view: RadarView, heroCode: Int, cold: Boolean): Pair<String, String?> = when {
    view.around.nearestKm != null -> radarWhere(context, view.around, heroCode, cold) to radarHow(context, view.around)
    view.around.faint -> context.getString(if (cold) R.string.radar_faint_cold else R.string.radar_faint, view.area.reachKm) to null
    else -> radarNone(context, view.area.reachKm, cold) to null
}

/**
 * «A 12 km, verso ovest», or «Piove qui» under a hero that says so where the radar sees it too: over a storm that
 * is the forecast's alone the image has no rain on the place, and its nearest is what the card says. Under a hero that does not say so, a light rain
 * the models have not confirmed ([RadarNow], 1 gen 2027), it is the radar that sees it, and «A 1 km» would deny the map.
 */
internal fun radarWhere(context: Context, around: RadarAround, heroCode: Int, cold: Boolean): String = when {
    around.here && WmoCode.isPrecipitation(heroCode) -> radarFallsHere(context, heroCode)
    around.here -> radarSeesHere(context, cold)
    else -> context.getString(
        R.string.radar_away, maxOf(1, around.nearestKm ?: 1),
        context.getString(SkyText.bearingRes((around.bearing ?: 0).toDouble()))
    )
}

/** «Il radar vede pioggia qui»: under a top that does not say so. */
private fun radarSeesHere(context: Context, cold: Boolean): String =
    context.getString(if (cold) R.string.radar_sees_here_cold else R.string.radar_sees_here)

private fun radarFallsHere(context: Context, heroCode: Int): String = context.getString(
    with(HeadlineText) {
        Headline.Falling.of(heroCode).pick(R.string.radar_here_rain, R.string.radar_here_snow, R.string.radar_here_mixed)
    }
)

/** «Sparsa, a tratti forte». */
internal fun radarHow(context: Context, around: RadarAround): String = context.getString(
    when (around.peak) {
        RadarBand.VERY_LIGHT, RadarBand.LIGHT -> R.string.radar_how_light
        RadarBand.MODERATE -> R.string.radar_how_moderate
        RadarBand.HEAVY -> R.string.radar_how_heavy
        RadarBand.VERY_HEAVY -> R.string.radar_how_very_heavy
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
internal fun RadarCard(view: RadarView, heroCode: Int, cold: Boolean, onOpen: () -> Unit) {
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
            view.area, rememberRadarPicture(view.area), reachKm = view.bestKm, detailed = false,
            modifier = Modifier.size(ThumbSide).clearAndSetSemantics { }
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.weight(1f).padding(start = 16.dp, top = 16.dp, bottom = 16.dp)
        ) {
            Text(radarWhere(context, view.around, heroCode, cold), style = MaterialTheme.typography.titleMedium)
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
        here.wet -> radarSeesHere(context, cold) to null
        here.faint -> context.getString(if (cold) R.string.radar_faint_here_cold else R.string.radar_faint_here) to null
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
    hourOf: (RadarHour) -> Flow<RadarHour>, onRetry: () -> Unit, onDismiss: () -> Unit, place: String? = null,
    /** Whose image it is, for when there is none to say so. */
    mosaic: RadarMosaic = RadarMosaic.ITALY
) {
    ChiaroSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberBottomSheetState(
            initialValue = SheetValue.Hidden, enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
        ),
        // The place's line stands in the air the handle leaves under it: nothing of the page moves down for it.
        handleTrim = if (place == null) 0.dp else PlaceLineRoom
    ) { RadarSheetContent(here, asking, title, heroCode, cold, zone, timeFmt, hourOf, onRetry, place, mosaic) }
}

@Composable
internal fun RadarSheetContent(
    here: RadarHere?, asking: Boolean, title: String, heroCode: Int, cold: Boolean, zone: ZoneId, timeFmt: DateTimeFormatter,
    hourOf: (RadarHour) -> Flow<RadarHour>, onRetry: () -> Unit, place: String? = null, mosaic: RadarMosaic = RadarMosaic.ITALY
) {
    val kept = retain { mutableStateOf<RadarView?>(null) }
    val fresh = here?.view
    LaunchedEffect(fresh) { if (fresh != null) kept.value = fresh }
    val view = fresh ?: kept.value
    val absence = here?.absence?.takeUnless { asking || it == RadarAbsence.PAUSED }
    if (view != null) {
        RadarPage(view, title, heroCode, zone, timeFmt, hourOf, cold = cold, absence = absence.takeIf { fresh == null }, place = place)
    } else {
        RadarNoImage(title, waiting = here == null || asking || here.absence == RadarAbsence.PAUSED, absence, onRetry, place, mosaic)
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
private fun RadarNoImage(title: String, waiting: Boolean, absence: RadarAbsence?, onRetry: () -> Unit, place: String?, mosaic: RadarMosaic) {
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
        RadarCredit(mosaic = mosaic)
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
        // The distances stand on the map, in the corner its names leave them (29 dic 2026): they are the map's own, and under it is the room of what it says.
        Box(
            Modifier.align(Alignment.CenterHorizontally).widthIn(max = MapMax).fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(CardCorner))
        ) {
            var kept by remember { mutableStateOf(IntSize.Zero) }
            RadarMap(
                motion.area, picture, reachKm = reachKm, detailed = true, corner = kept,
                modifier = Modifier.fillMaxSize().semantics { contentDescription = described }
            )
            DistanceSwitch(
                reachKm, upTo = motion.area.reachKm, onPick = { wanted = it },
                modifier = Modifier.align(Alignment.BottomEnd).onSizeChanged { kept = it }.padding(8.dp)
            )
        }
        // Of the whole hour once it is there, so that the scale does not change with the images.
        val seen = motion.hour?.takeIf { it.settled }?.let { hour -> hour.frames.indices.mapNotNull(hour::areaAt) } ?: listOf(motion.view.area)
        RadarScale(blind = seen.any { it.hasBlind }, modifier = Modifier.align(Alignment.CenterHorizontally).widthIn(max = MapMax))
        RadarHourControls(
            motion, timeOf, onAsk = { motion.ask(hourOf, play = !reduced) },
            modifier = Modifier.align(Alignment.CenterHorizontally).widthIn(max = MapMax)
        )
        RadarCredit(motion.area.road, motion.area.mosaic)
    }
}

/**
 * Whose the image and the map under it are and, under that, the way to theirs: the whole country and the hours before, which this page leaves to them. Last, as on
 * the sheets of the warnings. The names alone (29 dic 2026, the committente): the licences and the notices are the credits' in Settings. By which road the
 * image came is said only when it is not the usual one ([RadarRoad]).
 *
 * Out of Italy (31 dic 2026) the image is EUMETNET's, which has no map for a reader to open.
 */
@Composable
internal fun RadarCredit(road: RadarRoad? = null, mosaic: RadarMosaic = RadarMosaic.ITALY) {
    val context = LocalContext.current
    Column {
        Text(
            // With no image there is no map either, and nobody to thank for it.
            listOfNotNull(
                stringResource(
                    when {
                        mosaic == RadarMosaic.EUROPE -> R.string.radar_credit_europe
                        road == RadarRoad.SITE -> R.string.radar_credit_site
                        else -> R.string.radar_credit
                    }
                ),
                road?.let { stringResource(if (mosaic == RadarMosaic.EUROPE) R.string.radar_map_credit_europe else R.string.radar_map_credit) }
            ).joinToString("\n"),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (mosaic == RadarMosaic.ITALY) TextButton(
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

/**
 * The two distances, in a corner of the map: one is always on, and the one the image does not reach is off. The words are TalkBack's («Entro 25 km»): on the map
 * the number is enough. Small, because what it covers is rain; the finger still has forty-eight dp of it, which Compose gives to whatever is touched.
 */
@Composable
private fun DistanceSwitch(reachKm: Int, upTo: Int, onPick: (Int) -> Unit, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val map = ChiaroTheme.map
    Row(modifier.shadow(3.dp, CircleShape).background(map.halo).selectableGroup()) {
        listOf(RadarView.NEAR_KM, WIDE_KM).forEach { km ->
            val on = km == reachKm
            val enabled = km <= upTo
            val said = stringResource(R.string.radar_within, km)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (on) scheme.secondaryContainer else Color.Transparent)
                    .selectable(selected = on, enabled = enabled, role = Role.RadioButton) { onPick(km) }
                    .semantics { contentDescription = said }
                    .heightIn(min = 34.dp)
                    .padding(horizontal = 10.dp)
            ) {
                Text(
                    stringResource(R.string.radar_ring, km), softWrap = false, style = MaterialTheme.typography.labelMedium,
                    color = (if (on) scheme.onSecondaryContainer else map.ink).copy(alpha = if (enabled) 1f else 0.38f),
                    modifier = Modifier.clearAndSetSemantics { }
                )
            }
        }
    }
}

@StringRes
private fun bandName(band: RadarBand): Int = when (band) {
    RadarBand.VERY_LIGHT -> R.string.radar_band_very_light
    RadarBand.LIGHT -> R.string.nowcast_band_light
    RadarBand.MODERATE -> R.string.nowcast_band_moderate
    RadarBand.HEAVY -> R.string.nowcast_band_heavy
    RadarBand.VERY_HEAVY -> R.string.radar_band_very_heavy
}

/**
 * What the blues mean, right under the map: a step for each band, where it begins and its name; and the stripes, where there are some. Five steps side by
 * side where their words fit whole, else two and two, or one under the other: a word broken in half is what a larger type was not asked for. The number
 * comes first, bare, as on a ruler: it is where the step begins, and a name of two words takes two lines under it (30 dic 2026, with the fifth step).
 */
@Composable
internal fun RadarScale(blind: Boolean, modifier: Modifier = Modifier) {
    val map = ChiaroTheme.map
    val locale = currentLocale()
    val number = remember(locale) { NumberFormat.getNumberInstance(locale).apply { maximumFractionDigits = 1 } }
    val quiet = MaterialTheme.colorScheme.onSurfaceVariant
    val (nameStyle, fromStyle) = MaterialTheme.typography.labelMedium to MaterialTheme.typography.bodySmall
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val names = RadarBand.entries.map { stringResource(bandName(it)).replaceFirstChar { c -> c.titlecase(locale) } }
    val numbers = RadarBand.entries.map { number.format(it.fromMmPerHour) }
    // The unit once, on the last of the row: on each it would be the same word five times.
    val short = numbers.mapIndexed { i, from -> if (i == numbers.lastIndex) stringResource(R.string.radar_band_rate, from) else from }
    val whole = numbers.map { stringResource(R.string.radar_band_from_rate, it) }
    val said = names.zip(numbers).map { (name, from) -> stringResource(R.string.radar_band_desc, name, from) }
    fun wide(names: List<String>, lines: List<String>) = with(density) {
        maxOf(names.maxOf { measurer.measure(it, nameStyle).size.width }, lines.maxOf { measurer.measure(it, fromStyle).size.width }).toDp()
    }
    val colors = RadarBand.entries.map { if (it == RadarBand.VERY_LIGHT) map.veil(map.plain) else map.rain[it.ordinal] }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = modifier.fillMaxWidth()) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            if (wide(names.flatMap { it.split(' ') }, short) <= (maxWidth - StepGap * (names.size - 1)) / names.size) {
                Row(horizontalArrangement = Arrangement.spacedBy(StepGap)) {
                    RadarBand.entries.forEach { band ->
                        val i = band.ordinal
                        val first = if (i == 0) 5.dp else 0.dp
                        val last = if (i == names.lastIndex) 5.dp else 0.dp
                        Column(Modifier.weight(1f).clearAndSetSemantics { contentDescription = said[i] }) {
                            Box(
                                Modifier.fillMaxWidth().height(10.dp)
                                    .clip(RoundedCornerShape(topStart = first, bottomStart = first, topEnd = last, bottomEnd = last)).background(colors[i])
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(short[i], style = fromStyle, color = quiet, softWrap = false)
                            Text(names[i], style = nameStyle)
                        }
                    }
                }
            } else {
                val across = if (wide(names, whole) <= (maxWidth - 16.dp) / 2 - SwatchSide - 12.dp) 2 else 1
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    names.indices.chunked(across).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            row.forEach { i ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.weight(1f).clearAndSetSemantics { contentDescription = said[i] }
                                ) {
                                    Box(Modifier.size(SwatchSide).clip(RoundedCornerShape(6.dp)).background(colors[i]))
                                    Column {
                                        Text(names[i], style = nameStyle)
                                        Text(whole[i], style = fromStyle, color = quiet)
                                    }
                                }
                            }
                            // The last one keeps to its column.
                            if (row.size < across) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
        if (blind) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    Modifier.size(width = 24.dp, height = 12.dp).clip(RoundedCornerShape(3.dp))
                        .drawBehind { drawRect(map.unseen, alpha = UNSEEN_TINT); stripes(map.unseen) }
                )
                Text(stringResource(R.string.radar_unseen), style = nameStyle, color = quiet)
            }
        }
    }
}

private val StepGap = 2.dp
private val SwatchSide = 24.dp

/**
 * [area]'s rain as shapes, made off the main thread. While the next one is made the one before it stays, of the same place
 * (28 dic 2026: at every new image the map was dry for as long as the drawing took); null when there is none.
 */
@Composable
internal fun rememberRadarPicture(area: RadarArea): RadarPicture? {
    val made by produceState<RadarPicture?>(null, area) { value = withContext(Dispatchers.Default) { RadarPicture.of(area) } }
    return made?.takeIf { it.area.isOfPlace(area) }
}

/**
 * The picture of the image [motion] is on, and the lap that turns them: each is made once, as its image arrives. A picture is only ever the one of
 * its own hour: the lap waits for the next to be made.
 */
@Composable
private fun rememberRadarPictures(motion: RadarMotion): RadarPicture? {
    val made = remember { mutableStateMapOf<RadarArea, RadarPicture>() }
    val hour = motion.hour
    LaunchedEffect(hour) {
        val areas = hour?.let { it.frames.indices.mapNotNull(it::areaAt) }.orEmpty()
        made.keys.retainAll(areas.toSet())
        areas.forEach { area -> if (area !in made) made[area] = withContext(Dispatchers.Default) { RadarPicture.of(area) } }
    }
    LaunchedEffect(motion.playing) {
        if (motion.playing) motion.lap { area -> snapshotFlow { area in made }.first { it } }
    }
    val last = rememberRadarPicture(motion.view.area)
    val area = motion.area
    return if (area == motion.view.area) last?.takeIf { it.area == area } ?: made[area] ?: last else made[area]
}

/** The land under [area] in the theme's colours; null until it is made, and where its files do not read. */
@Composable
internal fun rememberRadarGround(area: RadarArea): Pair<RadarGround, RadarGround.Picture>? {
    val context = LocalContext.current
    val colors = ChiaroTheme.map
    val made by produceState(RadarGroundShelf.held(area, colors), area.mosaic, area.placeEast, area.placeNorth, colors) {
        value = RadarGroundShelf.held(area, colors) ?: withContext(Dispatchers.Default) {
            RadarGround.around(context, area)?.let { it to it.paint(colors) }?.also { RadarGroundShelf.last = it }
        }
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
 * The image drawn: the land with its relief, its waters and its rivers ([RadarGround]), the rain in its bands over it, and over the
 * rain what tells the reader where they are: the borders, the place in the middle with rings that say the distance, and on the page
 * the names of towns, seas and lakes. Changing distance is a zoom on the place, never another picture.
 */
@Composable
internal fun RadarMap(
    area: RadarArea, picture: RadarPicture?, reachKm: Int, detailed: Boolean, modifier: Modifier = Modifier,
    /** What stands on its lower right corner, in pixels: no name goes under it. */
    corner: IntSize = IntSize.Zero
) {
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
            picture?.let { rain(it, land?.first, colors, scale, near, detailed) }
            if (detailed) land?.let { (ground, _) -> borders(ground, colors, scale) }
            val taken = mutableListOf(Rect(center, PlaceRing.toPx() + 7.dp.toPx()))
            // One ring on the card, whose picture is of two scales: it says which.
            rings(reachKm).let { if (detailed) it else it.take(1) }.forEach { km ->
                taken += ring(measurer.measure(ringText.format(km), styles.ring), km * scale, colors)
            }
            if (detailed) land?.let { (ground, _) ->
                taken += Rect(Offset(size.width - corner.width, size.height - corner.height), corner.toSize())
                fun laid(text: String, kind: MapName.Kind) = measurer.measure(text, styles.of(kind))
                placeNames(ground, reachKm, scale, size, italian, taken) { text, kind -> laid(text, kind).size.toSize() }.forEach { name ->
                    name.spot?.let { spot ->
                        val radius = (if (name.kind == MapName.Kind.CITY) 2.6.dp else 2.dp).toPx()
                        drawCircle(colors.halo, radius + 1.2.dp.toPx(), spot)
                        drawCircle(colors.ink, radius, spot)
                    }
                    label(laid(name.text, name.kind), name.box.topLeft, if (name.kind == MapName.Kind.WATER) colors.waterHalo else colors.halo)
                }
            }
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

private class MapStyles(val city: TextStyle, val town: TextStyle, val water: TextStyle, val ring: TextStyle) {
    fun of(kind: MapName.Kind): TextStyle = when (kind) {
        MapName.Kind.CITY -> city
        MapName.Kind.TOWN -> town
        MapName.Kind.WATER -> water
    }
}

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

/** The faintest as a veil the land is seen under, with a thin edge; the rain, a breath of the land through it and the coast and the rivers faintly there, its rim around it, and stripes over what the radar does not see. */
private fun DrawScope.rain(picture: RadarPicture, ground: RadarGround?, colors: MapColors, scale: Float, near: Boolean, detailed: Boolean) {
    val veil = picture.rain[RadarBand.VERY_LIGHT.ordinal]
    inKm(scale) {
        drawPath(veil, colors.rain.first(), alpha = MapColors.VEIL_ALPHA)
        drawPath(veil, colors.rainRim, style = Stroke((if (detailed) 0.8f else 0.5f).dp.toPx() / scale, join = StrokeJoin.Round))
    }
    inLayer(RAIN_ALPHA) {
        inKm(scale) {
            picture.rain.forEachIndexed { band, shape -> if (band >= RadarBand.LIGHT.ordinal) drawPath(shape, colors.rain[band]) }
            if (ground != null) {
                rivers(ground, colors.underRain, scale, near, detailed, BlendMode.SrcAtop)
                drawPath(
                    ground.waters(near), colors.underRain, style = Stroke(coastWidth(detailed).dp.toPx() / scale, join = StrokeJoin.Round),
                    blendMode = BlendMode.SrcAtop
                )
            }
        }
    }
    inKm(scale) {
        drawPath(picture.rain[RadarBand.LIGHT.ordinal], colors.rainRim, style = Stroke((if (detailed) 1.2f else 0.8f).dp.toPx() / scale, join = StrokeJoin.Round))
    }
    picture.unseen?.let { unseen ->
        val area = picture.area
        val corner = Offset(
            center.x + ((area.west - area.placeEast) * scale).toFloat(), center.y - ((area.north - area.placeNorth) * scale).toFloat()
        )
        val side = (area.size * area.squareKm * scale).toInt()
        inLayer {
            drawRect(colors.unseen, alpha = UNSEEN_TINT)
            stripes(colors.unseen)
            // In a layer of its own, that a turned image leaves nothing outside: what is past it is the mask's too.
            drawContext.canvas.saveLayer(Rect(Offset.Zero, size), Paint().apply { blendMode = BlendMode.DstIn })
            withTransform({ rotate(-area.turn.degrees.toFloat(), center) }) {
                drawImage(
                    unseen, dstOffset = IntOffset(corner.x.toInt(), corner.y.toInt()), dstSize = IntSize(side, side), filterQuality = FilterQuality.Low
                )
            }
            drawContext.canvas.restore()
        }
    }
}

private inline fun DrawScope.inLayer(alpha: Float = 1f, draw: DrawScope.() -> Unit) {
    drawContext.canvas.saveLayer(Rect(Offset.Zero, size), Paint().apply { this.alpha = alpha })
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

private fun rings(reachKm: Int): List<Int> = if (reachKm <= RadarView.NEAR_KM) listOf(10, 20) else listOf(25, 50)

/** The wider of the two distances: the whole image ([com.callbackdev.chiaro.data.radar.RadarSource.AREA_REACH]). */
internal const val WIDE_KM = 75

private const val RING_ALPHA = 0.4f
private const val UNSEEN_TINT = 0.12f
/** Enough for the land's shape to come through, and too little for its colours to change the rain's. */
internal const val RAIN_ALPHA = 0.9f
private const val STRIPE_ALPHA = 0.5f
private val ThumbSide = 128.dp
/** The place's line, 20dp, and the 2 under it, less the 8 that stand over the title without it. */
private val PlaceLineRoom = 14.dp
private val MapMax = 480.dp
private val PlaceRing = 6.dp
