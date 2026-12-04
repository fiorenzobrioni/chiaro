package com.callbackdev.chiaro.ui.warnings

import android.content.Intent
import androidx.compose.foundation.background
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.callbackdev.chiaro.R
import com.callbackdev.chiaro.domain.warnings.PlaceAwareness
import com.callbackdev.chiaro.domain.warnings.WarningLevel
import com.callbackdev.chiaro.ui.components.ChiaroSheet
import com.callbackdev.chiaro.ui.format.currentLocale
import com.callbackdev.chiaro.ui.icons.ChiaroIcons
import com.callbackdev.chiaro.ui.theme.GroupCorner
import com.callbackdev.chiaro.ui.warnings.WarningText.colors
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/**
 * The Aeronautica Militare's awareness for the place's region, as one surface on Today under
 * the Protezione Civile's banner (Fase 20, 4 dic 2026; DESIGN §8.13b).
 *
 * The same two lines as [WarningBanner] — what and how much, then where, when and who — and
 * a different weight on purpose. **A yellow sits on the page's own card ground**, with only
 * its mark on the level's colour: a level over a whole region, yellow for fog on many days of a
 * winter in the plain, is a fact of the day and not the page's alarm, and a full yellow
 * surface every morning is one nobody reads by February. **An orange or a red takes the
 * level's container**, as the Dipartimento's banner does: those are the days it is rare.
 *
 * A region with entries none of which could be read draws too, on the card ground and with
 * no level: «not readable» is the honest form of what would otherwise be a silence.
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
    val level = awareness.maxLevel
    val loud = level >= WarningLevel.ORANGE
    val palette = level.colors
    val ground = if (loud) palette.container else MaterialTheme.colorScheme.surfaceContainer
    val ink = if (loud) palette.ink else MaterialTheme.colorScheme.onSurface
    val quiet = if (loud) palette.ink else MaterialTheme.colorScheme.onSurfaceVariant
    val headline = AwarenessText.sentence(context, awareness)
    val detail = awareness.hazards.firstOrNull()?.let { first ->
        stringResource(
            R.string.awareness_banner_detail,
            awareness.region,
            AwarenessText.whenPhrase(context, first.peak, now, zone, timeFmt, locale)
        )
    } ?: stringResource(R.string.awareness_banner_detail_unread, awareness.region)
    Surface(
        onClick = onOpen,
        color = ground,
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
            if (loud) {
                Icon(
                    painter = painterResource(ChiaroIcons.warningMarkRes()),
                    contentDescription = null, // the surface's own semantics say it
                    tint = palette.ink,
                    modifier = Modifier.size(24.dp)
                )
            } else {
                // The level's own pair, ink on container, at the size of a mark: the yellow
                // is measured as a ground for its ink (DESIGN §2.3), never as an ink on the
                // card, where it stands 1.3:1 by day. No level (unread) wears `unknown`.
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(28.dp)
                        .background(palette.container, RoundedCornerShape(8.dp))
                ) {
                    Icon(
                        painter = painterResource(ChiaroIcons.warningMarkRes()),
                        contentDescription = null,
                        tint = palette.ink,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(headline, style = MaterialTheme.typography.titleMedium, color = ink)
                Text(detail, style = MaterialTheme.typography.bodyMedium, color = quiet)
            }
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null, // the surface's own semantics say it opens
                tint = quiet
            )
        }
    }
}

/**
 * What stands behind the row: every phenomenon with its level as a word and each of its
 * windows whole, what such a level is and is not (the issuer's own caveat, in the app's
 * words: a region, an intensity, never the official alert), who says it and when, and the
 * way to the issuer's own page.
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
    val context = LocalContext.current
    val locale = currentLocale()
    val today = now.atZone(zone).toLocalDate()
    val dateFmt = DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG).withLocale(locale)
    ChiaroSheet(onDismissRequest = onDismiss) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, bottom = 24.dp)
        ) {
            Text(
                text = stringResource(R.string.awareness_sheet_title),
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = stringResource(R.string.awareness_sheet_where, awareness.region),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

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
            Text(
                text = awareness.sentAt?.atZone(zone)?.let { sent ->
                    stringResource(
                        R.string.awareness_sheet_source_issued,
                        sent.toLocalDate().format(dateFmt), sent.toLocalTime().format(timeFmt)
                    )
                } ?: stringResource(R.string.awareness_sheet_source),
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
}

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
