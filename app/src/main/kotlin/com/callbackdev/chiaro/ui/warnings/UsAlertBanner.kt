package com.callbackdev.chiaro.ui.warnings

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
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
import com.callbackdev.chiaro.data.warnings.UsAlertSource
import com.callbackdev.chiaro.domain.warnings.UsAlert
import com.callbackdev.chiaro.domain.warnings.WarningLevel
import com.callbackdev.chiaro.ui.components.ChiaroSheet
import com.callbackdev.chiaro.ui.components.FittingText
import com.callbackdev.chiaro.ui.format.currentLocale
import com.callbackdev.chiaro.ui.icons.ChiaroIcons
import com.callbackdev.chiaro.ui.theme.GroupCorner
import com.callbackdev.chiaro.ui.theme.balanced
import com.callbackdev.chiaro.ui.warnings.WarningText.colors
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * The National Weather Service's alerts on Today (27 dic 2026), in the place and the shape of the
 * Protezione Civile's [WarningBanner]: a place has one of the two. What is in force or ahead, the
 * highest class first and in its colour, then when, and who says it. Never drawn for none (§1.1):
 * Alerts is where an absence is an answer. With no alert to say, one that could not be read: the card is then
 * the Aeronautica's unread row, in `unknown` and with no class.
 */
@Composable
fun UsAlertBanner(
    alerts: List<UsAlert>,
    now: Instant,
    zone: ZoneId,
    timeFmt: DateTimeFormatter,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val first = alerts.firstOrNull()
    val context = LocalContext.current
    val locale = currentLocale()
    val palette = (first?.level ?: WarningLevel.NONE).colors
    val names = if (first == null) listOf(stringResource(R.string.us_alert_unread)) else UsAlertText.names(context, alerts)
    val headline = names.joinToString(" · ")
    val whenever = first?.let {
        UsAlertText.whenPhrase(context, it, now, zone, timeFmt, locale).replaceFirstChar { c -> c.titlecase(locale) }
    }
    val issuer = stringResource(R.string.us_alert_issuer)
    val detail = whenever?.let { stringResource(R.string.warning_banner_detail, it, issuer) } ?: issuer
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
            Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f)) {
                // Broken between two alerts, never inside a name, where one line does not hold them.
                FittingText(
                    listOf(headline, names.joinToString("\n")),
                    style = MaterialTheme.typography.titleMedium, color = palette.ink
                )
                FittingText(
                    listOfNotNull(detail, whenever?.let { stringResource(R.string.warning_banner_detail_stacked, it, issuer) }),
                    style = MaterialTheme.typography.bodyMedium, color = palette.ink
                )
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
 * What stands behind the card: each alert with its class, its hours, its office and the service's own
 * text, whole and in English; then what the three classes ask, and the one thing the app has to say
 * against itself: it looks once an hour, and a tornado does not wait.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsAlertSheet(
    place: String,
    alerts: List<UsAlert>,
    checkedAt: Instant?,
    now: Instant,
    zone: ZoneId,
    timeFmt: DateTimeFormatter,
    /** Something in the last answer could not be read. */
    unread: Boolean = false,
    /** The last look is too old to say there is none. */
    stale: Boolean = false,
    onDismiss: () -> Unit
) {
    ChiaroSheet(onDismissRequest = onDismiss) { UsAlertSheetBody(place, alerts, checkedAt, now, zone, timeFmt, unread, stale) }
}

@Composable
internal fun UsAlertSheetBody(
    place: String,
    alerts: List<UsAlert>,
    checkedAt: Instant?,
    now: Instant,
    zone: ZoneId,
    timeFmt: DateTimeFormatter,
    unread: Boolean = false,
    stale: Boolean = false
) {
    val context = LocalContext.current
    val locale = currentLocale()
    val today = now.atZone(zone).toLocalDate()
    val quiet = MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, bottom = 24.dp)
    ) {
        Text(stringResource(R.string.us_alert_sheet_title, place), style = MaterialTheme.typography.headlineSmall.balanced())
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(stringResource(R.string.us_alert_issuer), style = MaterialTheme.typography.bodyMedium, color = quiet)
            checkedAt?.let {
                Text(
                    stringResource(R.string.awareness_answer_last_look, AwarenessText.at(context, it, today, zone, timeFmt, locale)),
                    style = MaterialTheme.typography.bodyMedium, color = quiet
                )
            }
        }
        // «None» is said only of a look that was whole and is recent, as on Alerts.
        when {
            alerts.isNotEmpty() || unread -> Unit
            stale -> Text(stringResource(R.string.us_alert_stale), style = MaterialTheme.typography.bodyMedium)
            else -> Text(stringResource(R.string.us_alert_none), style = MaterialTheme.typography.bodyMedium)
        }
        alerts.forEach { alert ->
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                val palette = alert.level.colors
                Surface(color = palette.container, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = UsAlertText.name(context, alert),
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.ink,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Text(UsAlertText.range(context, alert, today, zone, timeFmt, locale), style = MaterialTheme.typography.bodyMedium)
                listOfNotNull(UsAlertText.original(context, alert), alert.office).joinToString(" · ").takeIf { it.isNotEmpty() }?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = quiet)
                }
                listOfNotNull(alert.description, alert.instruction).forEach { words ->
                    Text(
                        UsAlertText.unwrapped(words), style = MaterialTheme.typography.bodySmall, color = quiet,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
        if (unread) {
            Text(
                stringResource(if (alerts.isEmpty()) R.string.us_alert_sheet_unread_all else R.string.us_alert_sheet_unread_some),
                style = MaterialTheme.typography.bodyMedium
            )
        }
        HorizontalDivider()
        Text(stringResource(R.string.us_alert_meaning), style = MaterialTheme.typography.bodyMedium)
        Text(stringResource(R.string.us_alert_delay), style = MaterialTheme.typography.bodyMedium)
        TextButton(
            onClick = {
                // No browser: nothing happens, which beats a crash.
                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, UsAlertSource.SITE_URL.toUri())) }
            }
        ) {
            Text(stringResource(R.string.us_alert_open))
        }
    }
}
