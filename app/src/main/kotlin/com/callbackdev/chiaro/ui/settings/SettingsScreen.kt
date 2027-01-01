package com.callbackdev.chiaro.ui.settings

import com.callbackdev.chiaro.ui.components.rememberNotificationsAllowed
import com.callbackdev.chiaro.ui.components.rememberNotificationRequest
import com.callbackdev.chiaro.ui.sky.leadLabel
import com.callbackdev.chiaro.ui.sky.LeadPickerDialog
import com.callbackdev.chiaro.domain.sky.SkyLead
import android.app.LocaleManager
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.sp
import com.callbackdev.chiaro.ui.components.VerdictChip
import com.callbackdev.chiaro.ui.components.VerdictKind
import com.callbackdev.chiaro.ui.format.Formats
import com.callbackdev.chiaro.ui.icons.ConditionGlyph
import com.callbackdev.chiaro.ui.icons.ConditionIcon
import com.callbackdev.chiaro.ui.theme.ChiaroTheme
import com.callbackdev.chiaro.ui.theme.LocalChiaroType
import com.callbackdev.chiaro.ui.theme.SkyPalette
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.callbackdev.chiaro.ui.theme.ChiaroMotion
import com.callbackdev.chiaro.ui.theme.reducedMotion
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.runtime.Composable
import com.callbackdev.chiaro.ui.icons.WeatherIconSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.callbackdev.chiaro.ui.format.currentLocale
import com.callbackdev.chiaro.ui.theme.SectionBottom
import com.callbackdev.chiaro.ui.theme.SectionTop
import com.callbackdev.chiaro.BuildConfig
import com.callbackdev.chiaro.R
import com.callbackdev.chiaro.ui.components.SegmentedGroup
import com.callbackdev.chiaro.data.AppFont
import com.callbackdev.chiaro.data.AppPalette
import com.callbackdev.chiaro.data.AppSettings
import com.callbackdev.chiaro.data.ThemeMode
import com.callbackdev.chiaro.data.UpdateFrequencies
import com.callbackdev.chiaro.domain.settings.PressureUnit
import com.callbackdev.chiaro.domain.settings.TemperatureUnit
import com.callbackdev.chiaro.domain.settings.WindSpeedUnit

/**
 * Settings (VISION §5.7): standard M3 preferences, grouped, and the guide's front
 * door. Groups appear WITH the feature they control — notifications arrive with the
 * alert engine's surface (Fase 6), widgets with the widgets (Fase 8) — because a
 * switch that changes nothing yet would be the screen lying about what the app can
 * do (DESIGN §1.1).
 */
@Composable
fun SettingsRoute(
    onBack: () -> Unit,
    onOpenGuide: () -> Unit,
    onOpenCredits: () -> Unit,
    viewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory)
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    SettingsScreen(
        settings = settings,
        actions = SettingsActions(
            setTemperatureUnit = { viewModel.setTemperatureUnit(it) },
            setWindSpeedUnit = { viewModel.setWindSpeedUnit(it) },
            setPressureUnit = { viewModel.setPressureUnit(it) },
            setThemeMode = { viewModel.setThemeMode(it) },
            setDynamicColor = { viewModel.setDynamicColor(it) },
            setPalette = { viewModel.setPalette(it) },
            setFont = { viewModel.setFont(it) },
            setAnimatedSky = { viewModel.setAnimatedSky(it) },
            setUpdateFrequency = { viewModel.setUpdateFrequency(it) },
            setSkyDefaultLead = { viewModel.setSkyDefaultLead(it) },
            setSkyNotifyOnFail = { viewModel.setSkyNotifyOnFail(it) },
            resetToDefaults = { viewModel.resetToDefaults() }
        ),
        onBack = onBack,
        onOpenGuide = onOpenGuide,
        onOpenCredits = onOpenCredits
    )
}

/**
 * The page itself, from the settings and not from the view model: what [SettingsRoute]
 * draws, and what the README's screenshots draw (25 set 2026).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SettingsScreen(
    settings: AppSettings?,
    actions: SettingsActions,
    onBack: () -> Unit,
    onOpenGuide: () -> Unit,
    onOpenCredits: () -> Unit
) {
    // The bar stays the page's (25 dic 2026), as the guide's and the three tabs' headers do. From 30
    // ott 2026 it tinted once the list scrolled, and the tint was the rows' own ground: they melted
    // into it, as they did into the bottom bar until the same day.
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                }
            )
        }
    ) { padding ->
        // Until the store's first answer the list is simply not there: half a screen
        // of defaults that might be about to change is a lie with good intentions.
        settings?.let { current ->
            SettingsList(
                settings = current,
                actions = actions,
                onOpenGuide = onOpenGuide,
                onOpenCredits = onOpenCredits,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            )
        }
    }
}

/**
 * What the app is built out of (its own page since 25 dic 2026, from «Data and credits»; six rows
 * at the foot of Settings until then). The credits are exactly what `licenses/README.md` says
 * travels inside the APK, and whose data the screens show: a bundled font is somebody's work, and
 * CC BY asks for the name and the way to it, so every row still opens its source.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CreditsScreen(font: AppFont, onBack: () -> Unit) {
    val context = LocalContext.current
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_group_credits)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 8.dp)
        ) {
            SettingsGroup(
                {
                    ValueRow(
                        label = stringResource(R.string.settings_data_source),
                        value = stringResource(R.string.settings_data_source_note),
                        onClick = { openUrl(context, "https://open-meteo.com") },
                        external = true
                    )
                },
                {
                    // The official warnings' attribution (Fase 11): CC BY 4.0 asks for it, and
                    // the sheet that shows a warning carries the same line where it is met.
                    ValueRow(
                        label = stringResource(R.string.settings_credit_warnings),
                        value = stringResource(R.string.settings_credit_warnings_note),
                        onClick = {
                            openUrl(
                                context,
                                "https://mappe.protezionecivile.gov.it/it/mappe-rischi/bollettino-di-criticita/"
                            )
                        },
                        external = true
                    )
                },
                {
                    // The radar (27 dic 2026): CC BY-SA 4.0 asks for the source and the license, and the page
                    // it opens has both; Today's foot names whose the image is, where it is met.
                    ValueRow(
                        label = stringResource(R.string.settings_credit_radar),
                        value = stringResource(R.string.settings_credit_radar_note),
                        onClick = { openUrl(context, "https://dpc-radar.readthedocs.io/it/latest/") },
                        external = true
                    )
                },
                {
                    // The rest of Europe's radar (31 dic 2026): CC BY 4.0, whose terms the page it opens has.
                    ValueRow(
                        label = stringResource(R.string.settings_credit_radar_europe),
                        value = stringResource(R.string.settings_credit_radar_europe_note),
                        onClick = { openUrl(context, "https://eumetnet.github.io/openradardata-documentation/") },
                        external = true
                    )
                },
                {
                    // What is under the radar's image: the borders are the warning zones' (CC BY 4.0), the towns GeoNames'.
                    ValueRow(
                        label = stringResource(R.string.settings_credit_map),
                        value = stringResource(R.string.settings_credit_map_note),
                        onClick = { openUrl(context, "https://www.geonames.org") },
                        external = true
                    )
                },
                {
                    // The borders under Europe's (31 dic 2026): the ODbL asks for this notice, and for the way to the licence, which is the page's.
                    ValueRow(
                        label = stringResource(R.string.settings_credit_borders),
                        value = stringResource(R.string.settings_credit_borders_note),
                        onClick = { openUrl(context, "https://www.openstreetmap.org/copyright") },
                        external = true
                    )
                },
                {
                    // The relief, the coasts and the rivers under it (29 dic 2026). The licence dictates the notice word for word and asks for the
                    // disclaimer with it, in any language (art. 6), and not where: whole they were nine lines among rows of two, and since 31 dic 2026
                    // they are one tap away, as the privacy's (the committente).
                    OpeningRow(
                        stringResource(R.string.settings_credit_terrain), stringResource(R.string.settings_credit_terrain_summary),
                        stringResource(R.string.settings_credit_terrain_note),
                        stringResource(R.string.settings_credit_terrain_open) to {
                            openUrl(context, "https://dataspace.copernicus.eu/explore-data/data-collections/copernicus-contributing-missions/collections-description/COP-DEM")
                        }
                    )
                },
                {
                    ValueRow(
                        label = stringResource(R.string.settings_credit_us_alerts),
                        value = stringResource(R.string.us_alert_issuer),
                        onClick = { openUrl(context, "https://www.weather.gov") },
                        external = true
                    )
                },
                {
                    // The Aeronautica Militare's levels (Fase 20): MeteoAlarm's terms ask for
                    // the issuer and the network to be named, here and where one is met.
                    ValueRow(
                        label = stringResource(R.string.settings_credit_awareness),
                        value = stringResource(R.string.settings_credit_awareness_note),
                        onClick = { openUrl(context, "https://meteoalarm.org/it/live/region/IT") },
                        external = true
                    )
                },
                {
                    // The lines of the constellations (Fase 16.5): the file ships from the
                    // step that wrote it, so the credit is here before the lines are drawn.
                    ValueRow(
                        label = stringResource(R.string.settings_credit_constellations),
                        value = stringResource(R.string.settings_credit_constellations_note),
                        onClick = { openUrl(context, "https://github.com/ofrohn/d3-celestial") },
                        external = true
                    )
                },
                {
                    ValueRow(
                        label = stringResource(R.string.settings_credit_font),
                        value = fontCreditNote(font),
                        onClick = { openUrl(context, fontCreditUrl(font)) },
                        external = true
                    )
                },
                {
                    ValueRow(
                        label = stringResource(R.string.settings_credit_ui_icons),
                        value = stringResource(R.string.settings_credit_ui_icons_note),
                        onClick = { openUrl(context, "https://github.com/google/material-design-icons") },
                        external = true
                    )
                }
            )
        }
    }
}

/** The credits' page as the shell opens it. */
@Composable
fun CreditsRoute(onBack: () -> Unit, viewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory)) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    settings?.let { CreditsScreen(it.font, onBack) }
}

/** What the list can ask of the store, as functions: the list is then a plain composable
 * a test or a preview can draw. */
internal class SettingsActions(
    val setTemperatureUnit: (TemperatureUnit) -> Unit,
    val setWindSpeedUnit: (WindSpeedUnit) -> Unit,
    val setPressureUnit: (PressureUnit) -> Unit,
    val setThemeMode: (ThemeMode) -> Unit,
    val setDynamicColor: (Boolean) -> Unit,
    val setPalette: (AppPalette) -> Unit,
    val setFont: (AppFont) -> Unit,
    val setAnimatedSky: (Boolean) -> Unit,
    val setUpdateFrequency: (Int) -> Unit,
    val setSkyDefaultLead: (Int?) -> Unit,
    val setSkyNotifyOnFail: (Boolean) -> Unit,
    val resetToDefaults: () -> Unit
)

/**
 * The list, redrawn on the design review of 23 set 2026: the guide as a card of its own at
 * the top, every group on one rounded ground (the grouping the Alerts screen got the same
 * day, so the two settings-like screens of the app look like one app), a live preview of
 * the appearance above the choices that change it, the privacy note as a statement rather
 * than a paragraph among the credits, and the credits in a group of their own.
 *
 * The order since the review of 30 ott 2026 is the family's: what the app does first
 * (units, updates, the sky's reminders, the widgets), then how it looks, then the language,
 * privacy, about and the credits. Appearance had been second, before any feature.
 */
@Composable
private fun SettingsList(
    settings: AppSettings,
    actions: SettingsActions,
    onOpenGuide: () -> Unit,
    onOpenCredits: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    // Saveable: a picker left open survives the rotation that would otherwise close it.
    var dialog by rememberSaveable { mutableStateOf<SettingsDialog?>(null) }
    val notificationsAllowed by rememberNotificationsAllowed()
    val notificationRequest = rememberNotificationRequest()

    LazyColumn(modifier = modifier, contentPadding = PaddingValues(bottom = 24.dp)) {
        // The guide first: the row a new reader is here for — now a card, because it is
        // the one thing on this screen that is not a setting.
        item { GuideCard(onOpenGuide) }

        item { GroupHeader(stringResource(R.string.settings_group_units)) }
        item {
            SettingsGroup(
                {
                    ValueRow(
                        label = stringResource(R.string.settings_temperature),
                        value = temperatureLabel(settings.units.temperature),
                        onClick = { dialog = SettingsDialog.TEMPERATURE }
                    )
                },
                {
                    ValueRow(
                        label = stringResource(R.string.settings_wind),
                        value = windLabel(settings.units.windSpeed),
                        onClick = { dialog = SettingsDialog.WIND }
                    )
                },
                {
                    ValueRow(
                        label = stringResource(R.string.settings_pressure),
                        value = pressureLabel(settings.units.pressure),
                        onClick = { dialog = SettingsDialog.PRESSURE }
                    )
                }
            )
        }

        item { GroupHeader(stringResource(R.string.settings_group_updates)) }
        item {
            SettingsGroup(
                {
                    ValueRow(
                        label = stringResource(R.string.settings_update_frequency),
                        value = frequencyLabel(settings.updateFrequencyMin),
                        onClick = { dialog = SettingsDialog.FREQUENCY }
                    )
                }
            )
        }

        // The Sky's two reminder preferences, moved here from the bottom of the Sky screen
        // (review point 5, 14 ott 2026): a page about tonight is not where a default is
        // kept. A moment's own bell still opens on its screen, and its picker says this
        // is where the usual one lives.
        item { GroupHeader(stringResource(R.string.settings_group_sky_reminders)) }
        item {
            SettingsGroup(
                {
                    ValueRow(
                        label = stringResource(R.string.sky_default_lead),
                        value = leadLabel(SkyLead.ofMinutes(settings.skyNotifyDefaultMin)),
                        onClick = { dialog = SettingsDialog.SKY_LEAD }
                    )
                },
                {
                    SwitchRow(
                        label = stringResource(R.string.sky_notify_on_fail),
                        note = stringResource(R.string.sky_notify_on_fail_note),
                        checked = settings.skyNotifyOnFail,
                        onChange = actions.setSkyNotifyOnFail
                    )
                }
            )
        }

        // The widgets (review of 30 ott 2026): nothing on this screen said they existed,
        // while the guide has a chapter on them and VISION §5.7 lists them here. Two facts,
        // because nothing here changes a placed card: each one keeps its own look, edited
        // from the launcher's own door (`WidgetConfigActivity`), and the app has no pin
        // request to offer in their place.
        item { GroupHeader(stringResource(R.string.settings_group_widgets)) }
        item {
            SettingsGroup(
                {
                    InfoRow(
                        stringResource(R.string.settings_widget_add),
                        stringResource(
                            R.string.settings_widget_add_note,
                            stringResource(R.string.widget_now_label),
                            stringResource(R.string.widget_window_label),
                            stringResource(R.string.widget_text_label)
                        )
                    )
                },
                {
                    InfoRow(
                        stringResource(R.string.settings_widget_change),
                        stringResource(R.string.settings_widget_change_note)
                    )
                }
            )
        }

        item { GroupHeader(stringResource(R.string.settings_group_appearance)) }
        // What the choices below look like together, drawn with them: the sky of
        // the reader's palette, their typeface, a weather icon, a verdict in their colours.
        // A palette called «Carta» or «Brillante» is a word until it is seen.
        item { AppearancePreview(settings) }
        item {
            SettingsGroup(
                {
                    ValueRow(
                        label = stringResource(R.string.settings_theme),
                        value = themeLabel(settings.themeMode),
                        onClick = { dialog = SettingsDialog.THEME }
                    )
                },
                {
                    ValueRow(
                        label = stringResource(R.string.settings_palette),
                        value = paletteLabel(settings.palette),
                        onClick = { dialog = SettingsDialog.PALETTE }
                    )
                },
                {
                    ValueRow(
                        label = stringResource(R.string.settings_font),
                        value = fontLabel(settings.font),
                        onClick = { dialog = SettingsDialog.FONT }
                    )
                },
                {
                    // The sky's own switch (10 nov 2026): the note says it is the one to
                    // turn off on a phone that struggles.
                    SwitchRow(
                        label = stringResource(R.string.settings_animated_sky),
                        note = stringResource(R.string.settings_animated_sky_note),
                        checked = settings.animatedSky,
                        onChange = actions.setAnimatedSky
                    )
                },
                {
                    // The palette row stays live with this on (unlike the family's, which
                    // grey it out): in Chiaro the palette still paints the sky and the
                    // scales, and the note says exactly that.
                    SwitchRow(
                        label = stringResource(R.string.settings_dynamic_color),
                        note = stringResource(R.string.settings_dynamic_color_note),
                        checked = settings.dynamicColor,
                        onChange = actions.setDynamicColor
                    )
                }
            )
        }

        item { GroupHeader(stringResource(R.string.settings_group_language)) }
        item {
            SettingsGroup(
                {
                    // Leaves the app for the system's page, so it carries the mark every
                    // other row that leaves carries (review of 30 ott 2026).
                    ValueRow(
                        label = stringResource(R.string.settings_language),
                        value = currentLanguageLabel(),
                        external = true,
                        onClick = {
                            // The system per-app picker (minSdk 33): one place to change it,
                            // the same place every app has.
                            context.startActivity(
                                Intent(
                                    Settings.ACTION_APP_LOCALE_SETTINGS,
                                    Uri.fromParts("package", context.packageName, null)
                                )
                            )
                        }
                    )
                }
            )
        }

        // The privacy note, before the credits and on its own (committente, 23 set 2026:
        // «eccessivamente verbosa, vorrei una nota semplice e veritiera»).
        item { GroupHeader(stringResource(R.string.settings_privacy)) }
        item { SettingsGroup({ PrivacyRow() }) }

        // Three rows (25 dic 2026), which were eleven: who wrote it is with the version, the
        // license with the code it is the license of, and the credits have a page of their own.
        item { GroupHeader(stringResource(R.string.settings_group_about)) }
        item {
            SettingsGroup(
                {
                    InfoRow(
                        stringResource(R.string.settings_version, BuildConfig.VERSION_NAME),
                        stringResource(R.string.settings_copyright_note)
                    )
                },
                {
                    ValueRow(
                        label = stringResource(R.string.settings_source_code),
                        value = stringResource(R.string.settings_source_code_note),
                        onClick = { openUrl(context, "https://github.com/fiorenzobrioni/chiaro") },
                        external = true
                    )
                },
                {
                    ValueRow(
                        label = stringResource(R.string.settings_group_credits),
                        value = stringResource(R.string.settings_credits_note),
                        onClick = onOpenCredits,
                        opens = true
                    )
                }
            )
        }

        item {
            // Destructive styling, then a dialog that says exactly what resets and
            // what does not (VISION §5.7). A button at the foot rather than one more
            // row: it is the one thing on the screen that undoes the others.
            OutlinedButton(
                onClick = { dialog = SettingsDialog.RESET },
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 24.dp)
            ) {
                Text(stringResource(R.string.settings_reset))
            }
        }
    }

    when (dialog) {
        SettingsDialog.TEMPERATURE -> RadioDialog(
            title = stringResource(R.string.settings_temperature),
            options = TemperatureUnit.entries.map { it to temperatureLabel(it) },
            selected = settings.units.temperature,
            onSelect = { actions.setTemperatureUnit(it); dialog = null },
            onDismiss = { dialog = null }
        )
        SettingsDialog.WIND -> RadioDialog(
            title = stringResource(R.string.settings_wind),
            options = WindSpeedUnit.entries.map { it to windLabel(it) },
            selected = settings.units.windSpeed,
            onSelect = { actions.setWindSpeedUnit(it); dialog = null },
            onDismiss = { dialog = null }
        )
        SettingsDialog.PRESSURE -> RadioDialog(
            title = stringResource(R.string.settings_pressure),
            options = PressureUnit.entries.map { it to pressureLabel(it) },
            selected = settings.units.pressure,
            onSelect = { actions.setPressureUnit(it); dialog = null },
            onDismiss = { dialog = null }
        )
        SettingsDialog.THEME -> RadioDialog(
            title = stringResource(R.string.settings_theme),
            options = ThemeMode.entries.map { it to themeLabel(it) },
            selected = settings.themeMode,
            onSelect = { actions.setThemeMode(it); dialog = null },
            onDismiss = { dialog = null }
        )
        SettingsDialog.PALETTE -> RadioDialog(
            title = stringResource(R.string.settings_palette),
            explanation = stringResource(R.string.settings_palette_note),
            options = AppPalette.entries.map { it to paletteLabel(it) },
            selected = settings.palette,
            onSelect = { actions.setPalette(it); dialog = null },
            onDismiss = { dialog = null }
        )
        SettingsDialog.FONT -> RadioDialog(
            title = stringResource(R.string.settings_font),
            explanation = stringResource(R.string.settings_font_note),
            options = AppFont.entries.map { it to fontLabel(it) },
            selected = settings.font,
            onSelect = { actions.setFont(it); dialog = null },
            onDismiss = { dialog = null }
        )
        SettingsDialog.FREQUENCY -> RadioDialog(
            title = stringResource(R.string.settings_update_frequency),
            explanation = stringResource(R.string.settings_update_frequency_note),
            options = UpdateFrequencies.map { it to frequencyLabel(it) },
            selected = settings.updateFrequencyMin,
            onSelect = { actions.setUpdateFrequency(it); dialog = null },
            onDismiss = { dialog = null }
        )
        SettingsDialog.SKY_LEAD -> LeadPickerDialog(
            title = stringResource(R.string.sky_default_lead),
            defaultLead = SkyLead.ofMinutes(settings.skyNotifyDefaultMin),
            current = settings.skyNotifyDefaultMin ?: 0,
            perMoment = false,
            onPick = { minutes ->
                val lead = minutes?.takeIf { it > 0 }
                actions.setSkyDefaultLead(lead)
                // POST_NOTIFICATIONS is asked by the tap that needs it (VISION §5.8).
                if (lead != null && !notificationsAllowed) notificationRequest.ask()
                dialog = null
            },
            onDismiss = { dialog = null }
        )
        SettingsDialog.RESET -> AlertDialog(
            onDismissRequest = { dialog = null },
            title = { Text(stringResource(R.string.settings_reset_dialog_title)) },
            text = { Text(stringResource(R.string.settings_reset_dialog_body)) },
            confirmButton = {
                TextButton(onClick = { actions.resetToDefaults(); dialog = null }) {
                    Text(
                        text = stringResource(R.string.settings_reset_confirm),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { dialog = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
        null -> Unit
    }
}

/** The guide's front door, as the one card on the screen that is not a setting. */
@Composable
private fun GuideCard(onOpenGuide: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        shape = CardShape,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(CardShape)
            .clickable(onClick = onOpenGuide)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            // The privacy card's icon and title size, so the two cards of the page agree
            // (review of 30 ott 2026; they were 28 dp and titleMedium here).
            Icon(Icons.Outlined.Info, contentDescription = null, modifier = Modifier.size(24.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(stringResource(R.string.guide_entry_title), style = MaterialTheme.typography.titleSmall)
                Text(stringResource(R.string.guide_entry_subtitle), style = MaterialTheme.typography.bodyMedium)
            }
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null)
        }
    }
}

/**
 * The appearance, drawn with itself (design review, 23 set 2026): a slice of Today's sky in
 * the reader's palette at the golden hour — where the two palettes differ most — with a
 * temperature in their typeface on it, and under it, on the paper, a condition in their icon
 * set, a verdict and a rain figure in their semantic colours. Every choice in the group below
 * changes something in it, the moment it is made. A picture, silent to a screen reader: the
 * rows under it say every choice in words.
 *
 * **The sky is Today's own** (15 ott 2026): the scene with its clouds, still, and the sun
 * where Today would draw it; a flat gradient showed a palette nobody meets on Today any more.
 * The icon stands on the paper, where Today's icons live since the canvas lost its own, and
 * the sky's word agrees with the verdict's number: 20% of cloud is «Quasi sereno», not the
 * «Nuvoloso» this said until then.
 */
@Composable
private fun AppearancePreview(settings: AppSettings) {
    val locale = currentLocale()
    val palette = ChiaroTheme.sky
    val sky = palette.gradient(sunAltitudeDeg = PreviewAltitude, cloudPct = PreviewCloud)
    val scene = remember(palette, sky) {
        com.callbackdev.chiaro.ui.components.skyScene(
            palette = palette,
            gradient = sky,
            sunAltitudeDeg = PreviewAltitude,
            sunAzimuthDeg = PreviewSunAzimuth,
            moonAltitudeDeg = -30.0,
            moonAzimuthDeg = 0.0,
            moonIllumination = 0.0,
            moonLimbAngleDeg = 0.0,
            southern = false,
            cloudPct = PreviewCloud,
            layers = null,
            precipPct = 0,
            fall = com.callbackdev.chiaro.ui.components.SkyFall.NONE,
            fallMmPerHour = 0.0,
            windKph = 0.0,
            windFromDeg = 0
        )
    }
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = CardShape,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
            .clearAndSetSemantics { }
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(PreviewSky)
            ) {
                // The sun as Today draws it, low in the west, in the band the number leaves:
                // the upper half of the slice, 8dp under its top (19 ott 2026: the shader
                // draws it, where the layer over the shader used to).
                com.callbackdev.chiaro.ui.components.SkyShaderLayer(
                    gradient = sky,
                    scene = scene,
                    moving = false,
                    modifier = Modifier.matchParentSize(),
                    band = com.callbackdev.chiaro.ui.components.SkyBand(top = 8.dp, height = PreviewSky / 2 - 8.dp)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                0.4f to Color.Transparent,
                                1f to SkyPalette.ScrimColor.copy(alpha = SkyPalette.ScrimAlpha)
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    // With the canvas' halo, as on Today (DESIGN §3.6, 19 ott 2026).
                    val halo = com.callbackdev.chiaro.ui.theme.skyInkShadow()
                    Text(
                        text = Formats.temperature(PreviewTempC, settings.units.temperature, locale),
                        style = LocalChiaroType.current.heroTemperature.copy(fontSize = 44.sp, lineHeight = 48.sp, shadow = halo),
                        color = SkyPalette.Ink
                    )
                    Text(
                        text = stringResource(com.callbackdev.chiaro.ui.today.WeatherText.condition(PreviewCode)),
                        style = MaterialTheme.typography.titleMedium.copy(shadow = halo),
                        color = SkyPalette.Ink
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                ConditionIcon(
                    glyph = ConditionGlyph(PreviewCode),
                    modifier = Modifier.size(WeatherIconSize.Strip)
                )
                VerdictChip(
                    kind = VerdictKind.PASS,
                    label = stringResource(R.string.verdict_pass),
                    evidence = stringResource(R.string.sky_evidence_cloud).format(PreviewCloud)
                )
                Text(
                    text = Formats.percent(PreviewRain, locale),
                    style = MaterialTheme.typography.labelLarge,
                    color = ChiaroTheme.colors.rainInkAt(PreviewRain)
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(ChiaroTheme.colors.temperatureAt(8.0), ChiaroTheme.colors.temperatureAt(24.0))
                            )
                        )
                )
            }
        }
    }
}

/**
 * The privacy note (committente, 23 set 2026): «eccessivamente verbosa, vorrei una nota
 * semplice e veritiera della filosofia di privacy dell'app». Three facts, each checked
 * against the code: there is no account, no advertising and no analytics SDK in the build;
 * the app has no server of its own, so everything it keeps is on the phone; and the one
 * thing it sends is the request for the weather — to Open-Meteo, with a position the
 * location provider has already rounded to two decimals (~1 km), and no identifier.
 */
@Composable
private fun PrivacyRow() = OpeningRow(
    stringResource(R.string.settings_privacy_headline), stringResource(R.string.settings_privacy_summary), stringResource(R.string.settings_privacy_body)
)

/** A row that opens on the whole of what it says; [link] is the way out of the app under it, where there is one. */
@Composable
private fun OpeningRow(headline: String, summary: String, whole: String, link: Pair<String, () -> Unit>? = null) {
    // The promise and one line on it, and the whole account a tap away (25 dic 2026). It stood open
    // on the amber container, thirteen lines on the loudest ground of the page: it read as a warning.
    var open by rememberSaveable { mutableStateOf(false) }
    val reduced = reducedMotion()
    val turn by animateFloatAsState(if (open) 180f else 0f, ChiaroMotion.spatialFast(reduced), label = "privacy chevron")
    val state = stringResource(if (open) R.string.week_day_state_open else R.string.week_day_state_closed)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { open = !open }
            .semantics(mergeDescendants = true) { stateDescription = state }
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(headline, style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Outlined.KeyboardArrowDown,
                contentDescription = null, // the row says open or closed
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 8.dp).rotate(turn)
            )
        }
        AnimatedVisibility(visible = open, enter = ChiaroMotion.enter(reduced), exit = ChiaroMotion.exit(reduced)) {
            Column {
                Text(
                    text = whole,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 12.dp)
                )
                link?.let { (words, open) -> TextButton(onClick = open) { Text(words) } }
            }
        }
    }
}

private enum class SettingsDialog {
    TEMPERATURE, WIND, PRESSURE, THEME, PALETTE, FONT, FREQUENCY, SKY_LEAD, RESET
}

@Composable
private fun GroupHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(
            start = 20.dp, end = 16.dp, top = SectionTop, bottom = SectionBottom
        )
    )
}

/**
 * Rows that belong together, one segment each: the grouped list of the Sky and of the
 * Alerts screen (the Alerts review, point 1, 14 ott 2026). Until then the rows sat on one
 * `surfaceContainerLow` ground with hairlines between them, the Alerts screen's grouping
 * of 23 set 2026, so the two screens of switches and values look like one app; they move
 * together, and with the Sky.
 */
@Composable
private fun SettingsGroup(vararg rows: @Composable () -> Unit) {
    SegmentedGroup(segments = rows.toList())
}

/** A preference row: what it is, what it currently says, tap to change — or, with
 * [opens], the way to another page of the app, or with [external] out of it (a system page, a web
 * page): the chevron for the first, an arrow up and out for the second (25 dic 2026; both were the
 * chevron, and nothing said which rows leave Chiaro). */
@Composable
private fun ValueRow(label: String, value: String, onClick: () -> Unit, external: Boolean = false, opens: Boolean = false) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, style = MaterialTheme.typography.bodyLarge)
            Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (external || opens) {
            Icon(
                imageVector = if (external) {
                    ImageVector.vectorResource(R.drawable.ic_outward)
                } else {
                    Icons.AutoMirrored.Outlined.KeyboardArrowRight
                },
                contentDescription = null, // the row's label says where it goes
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}

/** A fact with nothing to change. */
@Composable
private fun InfoRow(label: String, value: String) {
    Column(
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/**
 * A switch row: the row is the touch target, the switch only shows the state. `toggleable`
 * and not `clickable` with the switch's role (the Alerts review, 12 nov 2026, which found the
 * same row there): the drawn switch has no state of its own, and the row was a switch to
 * TalkBack with nothing to say whether it was on.
 */
@Composable
private fun SwitchRow(label: String, note: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Switch, onValueChange = onChange)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, style = MaterialTheme.typography.bodyLarge)
            Text(note, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = null)
    }
}

/** A card on its own (the guide, the preview, privacy): the Sky's card corner, 28 dp, since the
 * groups became segments (the Alerts review, point 1, 14 ott 2026). */
private val CardShape = RoundedCornerShape(28.dp)
private val PreviewSky = 132.dp
/** The golden hour: where the two palettes' skies differ most. */
private const val PreviewAltitude = 3.0
private const val PreviewTempC = 21.0
/** «Quasi sereno»: the word the app says for [PreviewCloud] of cloud. */
private const val PreviewCode = 1
private const val PreviewCloud = 20
/** West of south-west, a golden-hour sun on the right of a northern sky. */
private const val PreviewSunAzimuth = 255.0
private const val PreviewRain = 30

/**
 * One dialog shape for every multiple-choice preference: pickers, never a free-text
 * field for a value with a range (the same property the alert builder keeps, §5.4).
 */
@Composable
private fun <T> RadioDialog(
    title: String,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
    explanation: String? = null
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(Modifier.selectableGroup()) {
                if (explanation != null) {
                    Text(
                        text = explanation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }
                options.forEach { (value, label) ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = value == selected,
                                onClick = { onSelect(value) },
                                role = Role.RadioButton
                            )
                            .padding(vertical = 10.dp)
                    ) {
                        RadioButton(selected = value == selected, onClick = null)
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(start = 12.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        }
    )
}

@Composable
private fun temperatureLabel(unit: TemperatureUnit): String = when (unit) {
    TemperatureUnit.CELSIUS -> stringResource(R.string.settings_temp_celsius)
    TemperatureUnit.FAHRENHEIT -> stringResource(R.string.settings_temp_fahrenheit)
}

@Composable
private fun windLabel(unit: WindSpeedUnit): String = when (unit) {
    WindSpeedUnit.KMH -> stringResource(R.string.settings_wind_kmh)
    WindSpeedUnit.MPH -> stringResource(R.string.settings_wind_mph)
    WindSpeedUnit.M_S -> stringResource(R.string.settings_wind_ms)
    WindSpeedUnit.KNOTS -> stringResource(R.string.settings_wind_knots)
    WindSpeedUnit.BEAUFORT -> stringResource(R.string.settings_wind_beaufort)
}

@Composable
private fun pressureLabel(unit: PressureUnit): String = when (unit) {
    PressureUnit.HPA -> stringResource(R.string.settings_pressure_hpa)
    PressureUnit.INHG -> stringResource(R.string.settings_pressure_inhg)
    PressureUnit.MMHG -> stringResource(R.string.settings_pressure_mmhg)
}

@Composable
private fun fontLabel(font: AppFont): String = when (font) {
    AppFont.INTER -> stringResource(R.string.settings_font_inter)
    AppFont.GOOGLE_SANS -> stringResource(R.string.settings_font_google_sans)
    AppFont.SYSTEM -> stringResource(R.string.settings_font_system)
}

/**
 * The typefaces credit, and which of them the reader is actually reading.
 *
 * Both bundled faces travel in the APK whatever the setting says — one is the default,
 * the other is one tap away — so the OFL attribution names both, always. What the choice
 * changes is which one is on the screen, and a credits row that said "Inter" to somebody
 * reading the app in Google Sans would be the screen telling them something that is not
 * true (DESIGN §1.1, the same rule the palette note learned).
 */
@Composable
private fun fontCreditNote(font: AppFont): String {
    val credit = stringResource(R.string.settings_credit_font_note)
    val inUse = when (font) {
        AppFont.SYSTEM -> stringResource(R.string.settings_credit_font_inuse_system)
        else -> stringResource(R.string.settings_credit_font_inuse, fontLabel(font))
    }
    return "$credit · $inUse"
}

/** The tap goes where the credit points: to the face being read, or — when that face is
 * the phone's and belongs to nobody this app can credit — to the licence the two bundled
 * ones share. */
private fun fontCreditUrl(font: AppFont): String = when (font) {
    AppFont.INTER -> "https://rsms.me/inter/"
    AppFont.GOOGLE_SANS -> "https://fonts.google.com/specimen/Google+Sans"
    AppFont.SYSTEM -> "https://openfontlicense.org"
}

@Composable
private fun paletteLabel(palette: AppPalette): String = when (palette) {
    AppPalette.PAPER -> stringResource(R.string.settings_palette_paper)
    AppPalette.VIVID -> stringResource(R.string.settings_palette_vivid)
}

@Composable
private fun themeLabel(mode: ThemeMode): String = when (mode) {
    ThemeMode.SYSTEM -> stringResource(R.string.settings_theme_system)
    ThemeMode.LIGHT -> stringResource(R.string.settings_theme_light)
    ThemeMode.DARK -> stringResource(R.string.settings_theme_dark)
}

@Composable
private fun frequencyLabel(minutes: Int): String = when (minutes) {
    15 -> stringResource(R.string.settings_freq_15)
    30 -> stringResource(R.string.settings_freq_30)
    60 -> stringResource(R.string.settings_freq_60)
    else -> stringResource(R.string.settings_freq_120)
}

/** What the app is speaking right now: the reader's pick, or the phone's language. */
@Composable
private fun currentLanguageLabel(): String {
    val context = LocalContext.current
    val appLocales = context.getSystemService(LocaleManager::class.java).applicationLocales
    if (appLocales.isEmpty) return stringResource(R.string.settings_language_system)
    val locale = appLocales[0]
    return locale.getDisplayLanguage(locale)
        .replaceFirstChar { if (it.isLowerCase()) it.titlecase(currentLocale()) else it.toString() }
}

private fun openUrl(context: android.content.Context, url: String) {
    // A phone with no browser answers with nothing happening, which is better than
    // a crash and honest enough for a link that also states its destination.
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
}
