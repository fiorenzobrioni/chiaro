package com.callbackdev.chiaro.ui.warnings

import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.callbackdev.chiaro.R
import com.callbackdev.chiaro.domain.warnings.LevelIssuerText
import com.callbackdev.chiaro.domain.warnings.PlaceAwareness
import com.callbackdev.chiaro.domain.warnings.WarningLevel
import com.callbackdev.chiaro.ui.components.ChiaroSheet
import com.callbackdev.chiaro.ui.components.FittingText
import com.callbackdev.chiaro.ui.format.currentLocale
import com.callbackdev.chiaro.ui.icons.ChiaroIcons
import com.callbackdev.chiaro.ui.theme.GroupCorner
import com.callbackdev.chiaro.ui.theme.balanced
import com.callbackdev.chiaro.ui.theme.VerdictColors
import com.callbackdev.chiaro.ui.warnings.WarningText.colors
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * The Aeronautica Militare's awareness for the place's region, as one surface on Today under
 * the Protezione Civile's banner (Fase 20, 4 dic 2026; DESIGN §8.13b).
 *
 * **Drawn as [WarningBanner] is, at every level** (committente, 5 dic 2026): the level's
 * container as the ground, its ink for the mark, both lines and the chevron, the same 24dp
 * mark in the same place, the same two lines breaking the same way. Until that day a yellow
 * sat on the cards' own ground with a sign of its own, so that a yellow for fog on many winter
 * days would not be a full yellow surface every morning; stacked under the Dipartimento's
 * banner the two read as two families, and the committente chose the one family. What keeps
 * the two voices apart is what they say, and it is never the same: «Livello giallo» and
 * «Aeronautica Militare» here, «Allerta gialla» and «Protezione Civile» there.
 *
 * A region with entries none of which could be read draws too, in `unknown`, with no level:
 * «not readable» is the honest form of what would otherwise be a silence.
 */
@Composable
fun AwarenessBanner(
    awareness: PlaceAwareness,
    now: Instant,
    zone: ZoneId,
    timeFmt: DateTimeFormatter,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val locale = currentLocale()
    // No level (unread) is NONE, whose colours are `unknown`: the one hueless pair.
    val palette = awareness.maxLevel.colors
    val headline = AwarenessText.sentence(context, awareness)
    val whenPhrase = awareness.hazards.firstOrNull()?.let { first ->
        AwarenessText.whenPhrase(context, first.peak, now, zone, timeFmt, locale)
    }
    // The issuer with the time it issued the levels (committente, 5 dic 2026), as the
    // Protezione Civile's card carries its bulletin's: «Aeronautica Militare, emesso alle
    // 10:33», or «…, ore 10:33» where that does not fit. Null only for a region nothing could
    // be read of, which has no time to say and keeps the issuer alone.
    val today = now.atZone(zone).toLocalDate()
    val sent = awareness.sentAt
    val source = sent?.let {
        stringResource(
            R.string.awareness_banner_source, AwarenessText.cardIssued(context, it, today, zone, timeFmt, locale)
        )
    } ?: stringResource(R.string.awareness_banner_issuer)
    val sources = listOfNotNull(
        source,
        sent?.let {
            stringResource(
                R.string.awareness_banner_source, AwarenessText.issuedShort(context, it, today, zone, timeFmt, locale)
            )
        }
    )
    val detail = whenPhrase?.let { stringResource(R.string.awareness_banner_detail, awareness.region, it, source) }
        ?: stringResource(R.string.awareness_banner_detail_unread, awareness.region)
    // Where the line does not fit, it breaks where its phrases meet and never inside one
    // (committente, 5 dic 2026), as [WarningBanner]'s does: on a phone it read «Lombardia,
    // dalle 12:40 · Aeronautica / Militare». So the region and the hour over the issuer and
    // its time, then the time in the short register, then, for a long region and a long
    // hour, the region over the hour with the same two: fewer lines first, and the whole
    // phrase before the short one at the same count. The issuer and its time stay one line
    // in all of them; only where neither register fits (a large font on a narrow phone) does
    // the time go under the issuer, and the region and its hour split only if they must too.
    // Drawn only: TalkBack reads [detail], the whole phrase.
    val details = if (whenPhrase == null) {
        // At a large font «Lombardia · Aeronautica / Militare»: the region over the issuer.
        listOf(detail, stringResource(R.string.awareness_banner_detail_unread_stacked, awareness.region))
    } else {
        val stacked = R.string.awareness_banner_detail_stacked
        val split = R.string.awareness_banner_detail_split
        val sourceInTwo = sent?.let {
            stringResource(
                R.string.awareness_banner_source_stacked,
                AwarenessText.cardIssued(context, it, today, zone, timeFmt, locale)
            )
        }
        listOf(detail) +
            listOf(stacked, split).flatMap { form -> sources.map { stringResource(form, awareness.region, whenPhrase, it) } } +
            listOfNotNull(sourceInTwo).flatMap { inTwo ->
                listOf(stacked, split).map { form -> stringResource(form, awareness.region, whenPhrase, inTwo) }
            }
    }
    Surface(
        onClick = onOpen,
        color = palette.container,
        shape = RoundedCornerShape(GroupCorner),
        modifier = modifier
            .fillMaxWidth()
            .clearAndSetSemantics { contentDescription = "$headline. $detail" }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .defaultMinSize(minHeight = 56.dp)
                .padding(start = 16.dp, top = 12.dp, end = 8.dp, bottom = 12.dp)
        ) {
            Icon(
                painter = painterResource(ChiaroIcons.warningMarkRes()),
                contentDescription = null, // the surface's own semantics say it
                tint = palette.ink,
                modifier = Modifier.size(24.dp)
            )
            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(headline, style = MaterialTheme.typography.titleMedium.balanced(), color = palette.ink)
                FittingText(details, style = MaterialTheme.typography.bodyMedium, color = palette.ink)
            }
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null, // the surface's own semantics say it opens
                tint = palette.ink
            )
        }
    }
}

/**
 * What stands behind the row: every phenomenon with its level as a word and each of its
 * windows whole, what such a level is and is not in one short line of the app's own (a
 * region, an intensity, never the official alert), and under the divider what MeteoAlarm's
 * terms ask of whoever shows its information (20.6, 4 dic 2026): the issuer's own words
 * unchanged, who says it, the disclaimer on delays, and the way to the site. When it was
 * issued, which the terms ask too, stands under the title (5 dic 2026).
 *
 * The order is the reader's: how old the reading is, then what holds and when, the paragraph
 * a contract asks for comes last and small. The meaning used to be three lines, read at every opening (the
 * committente, 4 dic 2026: «troppo verbosa»); the issuer's text now says the same at length,
 * in its own caveat, so the app's line keeps only the two things that are its rule: the whole
 * region, and not the official alert.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AwarenessSheet(
    awareness: PlaceAwareness,
    now: Instant,
    zone: ZoneId,
    timeFmt: DateTimeFormatter,
    onDismiss: () -> Unit
) {
    ChiaroSheet(onDismissRequest = onDismiss) {
        AwarenessSheetBody(awareness, now, zone, timeFmt)
    }
}

/** The sheet's content, apart from its window: what a render check can draw (20.6). */
@Composable
internal fun AwarenessSheetBody(
    awareness: PlaceAwareness,
    now: Instant,
    zone: ZoneId,
    timeFmt: DateTimeFormatter
) {
    val context = LocalContext.current
    val locale = currentLocale()
    val today = now.atZone(zone).toLocalDate()
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, bottom = 24.dp)
    ) {
        Text(
            text = stringResource(R.string.awareness_sheet_title),
            style = MaterialTheme.typography.headlineSmall
        )
        // Where, who and when, under the title (committente, 5 dic 2026): the time of issue
        // was the sheet's last line but one, in the small type of the credits, and how old a
        // reading is belongs before what it says. Each line is one thing and never breaks
        // inside: a region too long for «Regione … · Aeronautica Militare» on a phone
        // («Friuli-Venezia Giulia», «Trentino-Alto Adige») puts the issuer on a line of its
        // own, rather than letting the line wrap wherever the width falls.
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            FittingText(
                candidates = listOf(
                    stringResource(R.string.awareness_sheet_where, awareness.region),
                    stringResource(R.string.awareness_sheet_where_stacked, awareness.region)
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            awareness.sentAt?.let { sent ->
                Text(
                    text = AwarenessText.issued(context, sent, today, zone, timeFmt, locale),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        awareness.hazards.forEach { hazard ->
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(AwarenessText.hazardRes(hazard.hazard))
                            .replaceFirstChar { it.titlecase(locale) },
                        style = MaterialTheme.typography.titleMedium
                    )
                    AwarenessLevelChip(hazard.level)
                }
                hazard.windows.forEach { window ->
                    // The level beside a window only when the phenomenon has more than one.
                    val range = AwarenessText.range(context, window, today, zone, timeFmt, locale)
                    Text(
                        text = if (hazard.windows.any { it.level != hazard.level }) {
                            stringResource(
                                R.string.awareness_sheet_window_level,
                                range, stringResource(WarningText.levelWordRes(window.level))
                            )
                        } else {
                            range
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
        if (awareness.quiet) {
            // Opened from Alerts on a quiet region (20.2): the sheet is then what such a
            // level is, with the answer said once more over it.
            Text(
                text = stringResource(R.string.awareness_sheet_none),
                style = MaterialTheme.typography.bodyMedium
            )
        }
        if (awareness.unread) {
            Text(
                text = stringResource(
                    if (awareness.hazards.isEmpty()) R.string.awareness_sheet_unread_all
                    else R.string.awareness_sheet_unread_some
                ),
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = stringResource(R.string.awareness_sheet_meaning_title),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = stringResource(R.string.awareness_sheet_meaning),
                style = MaterialTheme.typography.bodyMedium
            )
        }

        HorizontalDivider()
        IssuerTexts(awareness.issuerTexts, locale.language)
        // Who, in full, as the terms name it; when is under the title, and said once.
        Text(
            text = stringResource(R.string.awareness_sheet_source),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        // The disclaimer MeteoAlarm's terms ask every redistributor to publish (§5).
        Text(
            text = stringResource(R.string.awareness_sheet_delay),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        TextButton(
            onClick = {
                // No browser: nothing happens, which beats a crash for a link that
                // states its destination anyway.
                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, IssuerUrl.toUri())) }
            },
            modifier = Modifier.padding(top = 4.dp)
        ) {
            Text(stringResource(R.string.awareness_sheet_open))
        }
    }
}

/**
 * The warning mark as the sign on a road: the triangle **filled** with the level's container,
 * its edge and its stroke in the level's ink (committente, 4 dic 2026: the mark alone, in the
 * level's colour, in place of the first drawing's badge, a rounded square that read as a
 * button). The fill is what makes it the level's colour, and the edge is what makes it a
 * shape: a mark drawn in the yellow alone stands 1.3:1 on the card's ground by day, and the
 * yellow is measured as a ground for its ink (DESIGN §2.3), never as an ink. By night the
 * pair turns over, a bright edge on a dark fill, and the sign is still the same sign.
 *
 * Since 5 dic 2026 a level is drawn on its own container everywhere, with the plain mark in
 * its ink, as the Protezione Civile's is; the sign stays where there is no container to stand
 * on, the «not readable» answer of Alerts, in `unknown`.
 *
 * The fill is the path of `ic_warning`'s triangle, on its 24 box; the drawing itself goes on
 * top untouched, so the two cannot drift apart without [SignTriangle] saying where.
 */
@Composable
internal fun LevelSign(palette: VerdictColors, signSize: Dp = SignSize) {
    val fill = palette.container
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(signSize)) {
        Canvas(Modifier.size(signSize)) {
            val unit = size.width / 24f
            val triangle = Path().apply {
                SignTriangle.forEachIndexed { index, (x, y) ->
                    if (index == 0) moveTo(x * unit, y * unit) else lineTo(x * unit, y * unit)
                }
                close()
            }
            drawPath(triangle, fill)
        }
        Icon(
            painter = painterResource(ChiaroIcons.warningMarkRes()),
            contentDescription = null, // the surface's own semantics say it
            tint = palette.ink,
            modifier = Modifier.size(signSize)
        )
    }
}

/**
 * The issuer's own words, unchanged, in the app's language when it wrote one (20.6): the
 * description and the instruction of each level still ahead, the highest first, with the
 * level's word over each only when there is more than one. Nothing when the issuer wrote
 * none: a heading over an empty block would be a card with a dash in it.
 */
@Composable
private fun IssuerTexts(levels: List<LevelIssuerText>, language: String) {
    val shown = levels.mapNotNull { level -> level.inLanguage(language)?.let { level.level to it } }
    if (shown.isEmpty()) return
    val locale = currentLocale()
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = stringResource(R.string.awareness_sheet_issuer_title),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        shown.forEach { (level, text) ->
            if (shown.size > 1) {
                Text(
                    text = stringResource(WarningText.levelWordRes(level)).replaceFirstChar { it.titlecase(locale) },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            listOfNotNull(text.description, text.instruction).forEach { words ->
                Text(
                    text = words,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/** The sign stands at a row's icon, not at a banner's mark: 32dp leaves the fill room to be seen. */
private val SignSize = 32.dp

/** The triangle of `ic_warning.xml`, «M12,4 L21,19.4 L3,19.4 Z», on its 24 box. */
private val SignTriangle = listOf(12f to 4f, 21f to 19.4f, 3f to 19.4f)

/** MeteoAlarm's own page for Italy, the address every CAP of the feed gives in `<web>` (4 dic 2026). */
private const val IssuerUrl = "https://meteoalarm.org/it/live/region/IT"

/** The level as a word on its own container: never the colour alone (DESIGN §2.3). */
@Composable
private fun AwarenessLevelChip(level: WarningLevel) {
    val palette = level.colors
    Surface(color = palette.container, shape = RoundedCornerShape(8.dp)) {
        Text(
            text = stringResource(WarningText.levelWordRes(level)),
            style = MaterialTheme.typography.labelLarge,
            color = palette.ink,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}
