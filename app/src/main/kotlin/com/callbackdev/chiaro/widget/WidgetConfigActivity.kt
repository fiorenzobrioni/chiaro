package com.callbackdev.chiaro.widget

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.callbackdev.chiaro.data.ActiveSource
import com.callbackdev.chiaro.data.AppSettings
import com.callbackdev.chiaro.domain.model.GpsCityId
import com.callbackdev.chiaro.ui.theme.paletteFor
import com.callbackdev.chiaro.ui.today.SkySnapshot
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.callbackdev.chiaro.R
import com.callbackdev.chiaro.data.AppFont
import com.callbackdev.chiaro.data.AppPalette
import com.callbackdev.chiaro.data.ServiceLocator
import com.callbackdev.chiaro.data.ThemeMode
import com.callbackdev.chiaro.ui.theme.ChiaroTheme
import com.callbackdev.chiaro.ui.theme.WidgetCardColor
import androidx.compose.ui.graphics.toArgb
import androidx.compose.foundation.layout.height
import com.callbackdev.chiaro.ui.theme.SkyFinishes
import com.callbackdev.chiaro.ui.theme.WidgetFinish
import com.callbackdev.chiaro.ui.theme.WindowFinishes
import com.callbackdev.chiaro.ui.theme.onSky
import com.callbackdev.chiaro.ui.theme.onWindow
import com.callbackdev.chiaro.ui.theme.widgetSkyGround
import com.callbackdev.chiaro.ui.theme.windowGround
import com.callbackdev.chiaro.ui.theme.widgetCardContainer
import kotlinx.coroutines.flow.map
import kotlin.math.roundToInt

/**
 * The per-widget settings, reached from the launcher's own long-press reconfigure
 * flow (device review, 3 set): the place this instance shows — the app's active one,
 * or a pinned saved city, so two widgets can watch two cities — its background, and
 * how solid the card is. Every choice persists as it is tapped and repaints the one
 * widget it belongs to; "Done" just closes the door.
 */
class WidgetConfigActivity : ComponentActivity() {

    private var appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID

    /** Whether this visit changed the widget: one that changed nothing has nothing to settle. */
    private var changed = false

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        changed = savedInstanceState?.getBoolean(STATE_CHANGED) ?: false
        appWidgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }
        // The host expects this result whether or not anything changes.
        setResult(
            RESULT_OK,
            Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
        )

        val settingsStore = ServiceLocator.settingsStore(applicationContext)
        val kind = ChiaroWidgets.kindOf(applicationContext, appWidgetId)
        setContent {
            // This screen is part of the app, so it wears what the app wears: the
            // reader's theme, their answer on wallpaper colors, and their dress (§2.5).
            // Until the store's first emission the defaults hold, which is also what a
            // fresh install chose.
            val settings by settingsStore.settings.collectAsStateWithLifecycle(initialValue = null)
            ChiaroTheme(
                darkTheme = when (settings?.themeMode) {
                    ThemeMode.LIGHT -> false
                    ThemeMode.DARK -> true
                    ThemeMode.SYSTEM, null -> isSystemInDarkTheme()
                },
                dynamicColor = settings?.dynamicColor ?: false,
                palette = settings?.palette ?: AppPalette.VIVID,
                font = settings?.font ?: AppFont.GOOGLE_SANS
            ) {
                Scaffold(
                    topBar = {
                        TopAppBar(title = { Text(stringResource(R.string.widget_config_title)) })
                    }
                ) { padding ->
                    ConfigPage(padding) {
                        ConfigContent(
                            appWidgetId = appWidgetId,
                            modifier = Modifier.fillMaxSize(),
                            onDone = { finish() },
                            kind = kind,
                            onChanged = { changed = true }
                        )
                    }
                }
            }
        }
    }

    /**
     * The reader is leaving, by «Done», back or the home gesture: the widget is repainted
     * once more, so the home screen shows what this screen showed last even if a choice's
     * own repaint did not get through. Here and not at `onStop`, which comes after the home
     * screen is already drawn. Not for a rotation, which leaves nothing.
     */
    override fun onPause() {
        super.onPause()
        if (changed && !isChangingConfigurations) {
            changed = false
            ChiaroWidgets.settle(applicationContext, appWidgetId)
        }
    }

    /** A rotation builds the screen again: what it changed before is still to settle. */
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(STATE_CHANGED, changed)
    }

    private companion object {
        const val STATE_CHANGED = "changed"
    }
}

@Composable
internal fun ConfigContent(
    appWidgetId: Int,
    modifier: Modifier,
    onDone: () -> Unit,
    // Content options are not the same for all of them: the Sky card has none, the text
    // card draws no icons, and a switch that changes nothing must not be offered.
    kind: WidgetKind?,
    // Told of every choice, so the screen's owner knows there is something to settle as it
    // closes.
    onChanged: () -> Unit = {}
) {
    val context = androidx.compose.ui.platform.LocalContext.current.applicationContext
    val cityStore = remember { ServiceLocator.cityStore(context) }
    val widgetCityStore = remember { ServiceLocator.widgetCityStore(context) }
    val lookStore = remember { WidgetLookStore.get(context) }
    val appSettings by remember { ServiceLocator.settingsStore(context).settings }
        .collectAsStateWithLifecycle(initialValue = null)
    val cities by cityStore.cities.collectAsStateWithLifecycle(initialValue = emptyList())
    val location by cityStore.locationSettings.collectAsStateWithLifecycle(initialValue = null)
    val active by cityStore.activeSource.collectAsStateWithLifecycle(initialValue = null)
    val pinnedFlow = remember(appWidgetId) {
        widgetCityStore.pinned.map { it[appWidgetId] }
    }
    val pinnedId by pinnedFlow.collectAsStateWithLifecycle(initialValue = null)
    var look by remember { mutableStateOf<WidgetLook?>(null) }
    LaunchedEffect(appWidgetId) { look = lookStore.lookFor(appWidgetId, kind) }
    // The preview's model (23 set 2026): the widget's own loader, re-run when the place
    // changes, with this screen's look laid over it so a tap shows before the store has
    // finished writing it.
    var base by remember { mutableStateOf<WidgetModel?>(null) }
    LaunchedEffect(appWidgetId, pinnedId) {
        base = runCatching { WidgetData.load(context, appWidgetId) }.getOrNull()
    }

    // By the process, not in this screen's scope, which ends with the screen: a choice made
    // as the reader leaves is saved and repainted all the same (PLANNING, «I widget seguono
    // le loro impostazioni», 1 dic 2026).
    fun carryOut(write: suspend () -> Unit) {
        onChanged()
        ChiaroWidgets.applyFromSettings(context, appWidgetId, write)
    }
    fun save(next: WidgetLook) {
        look = next
        carryOut { lookStore.set(appWidgetId, next) }
    }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(bottom = 16.dp)
    ) {
        WidgetPreviewSection(
            appWidgetId = appWidgetId,
            kind = kind,
            model = base?.let { model -> look?.let { model.copy(look = it) } ?: model }
        )

        ConfigHeader(stringResource(R.string.widget_config_place))
        // The position is a place a widget can be pinned to (14 nov 2026, committente: with
        // the app on its second place the first one, the position, could not be chosen, and
        // the app's place stood in the list as one more city). Offered while it is switched
        // on and has a fix; the active row says which place it is following right now, so
        // «the app's place» and the same city further down read as the two choices they are.
        val position = location?.gpsCity?.takeIf { location?.useGps == true }
        val offered = buildSet {
            cities.forEach { add(it.id) }
            if (position != null) add(GpsCityId)
        }
        val gpsTitle = stringResource(R.string.places_gps_title)
        val activeName = when (val source = active) {
            is ActiveSource.Saved -> source.city.name
            is ActiveSource.Gps -> source.lastFix?.name ?: gpsTitle
            ActiveSource.None, null -> null
        }
        ConfigGroup {
            ConfigChoiceRow(
                label = stringResource(R.string.widget_config_active_place),
                note = activeName?.let { stringResource(R.string.widget_config_active_place_now, it) },
                // A pin that names nothing any more (a removed city, the position switched
                // off) is drawn by the loader as the app's place, so the radio says so too.
                selected = pinnedId == null || pinnedId !in offered,
                onPick = { carryOut { widgetCityStore.unpin(appWidgetId) } }
            )
            if (position != null) {
                ConfigChoiceRow(
                    label = gpsTitle,
                    note = position.name,
                    selected = pinnedId == GpsCityId,
                    onPick = { carryOut { widgetCityStore.pin(appWidgetId, GpsCityId) } }
                )
            }
            cities.forEach { city ->
                ConfigChoiceRow(
                    label = city.name,
                    selected = pinnedId == city.id,
                    onPick = { carryOut { widgetCityStore.pin(appWidgetId, city.id) } }
                )
            }
        }

        look?.let { current ->
            // The window's ground is its picture (20 ott 2026): a background and an opacity
            // would change nothing on it, and a switch that changes nothing is not offered.
            if (kind != WidgetKind.WINDOW) {
                ConfigHeader(stringResource(R.string.widget_config_background))
                ConfigGroup {
                    BackgroundSection(current, base?.content?.sky, appSettings, onPick = ::save)
                    ConfigDivider()
                    OpacityRow(
                        pct = current.opacityPct,
                        onChange = { look = current.copy(opacityPct = it) },
                        onDone = { look?.let(::save) }
                    )
                }
                // The sky takes Glow and Glass since 5 dic 2026 (DESIGN §2.8), drawn from the
                // sky of this moment; with no report yet there is no sky to finish (the card
                // falls back to the system's), and a choice that changes nothing is not offered.
                val sky = base?.content?.sky
                if (current.background != WidgetBackground.SKY || sky != null) {
                    ConfigHeader(stringResource(R.string.widget_config_finish))
                    ConfigGroup {
                        FinishSection(current, appSettings, sky, onPick = ::save)
                    }
                }
            } else {
                // The window takes Glass as a thread along its top edge since 5 dic 2026 (DESIGN
                // §2.8), and nothing that would repaint its picture; its tiles show the hour's sky,
                // so with no report yet there is nothing to show them on.
                val sky = base?.content?.sky
                if (sky != null) {
                    ConfigHeader(stringResource(R.string.widget_config_finish))
                    ConfigGroup {
                        FinishSection(current, appSettings, sky, window = true, onPick = ::save)
                    }
                }
            }

            // Now, Today and the text card carry the day's sentence and may hide it;
            // Today and the text card carry the day's range (the text card earns it the
            // same way Today does — it has a column of facts to put it in, where the Now
            // card had only the sentence's own edge to crowd); only Now has a one-row card
            // that can be laid two ways. The Sky widget's content is its subscriptions,
            // chosen on the Sky screen, so it has no content switch to offer here.
            if (kind == WidgetKind.NOW || kind == WidgetKind.TEXT || kind == WidgetKind.WINDOW) {
                val text = kind == WidgetKind.TEXT
                // The window's sentence is what the card is for (20 ott 2026): no switch for
                // it; of this group the window offers the warning alone.
                val window = kind == WidgetKind.WINDOW
                ConfigHeader(stringResource(R.string.widget_config_content))
                ConfigGroup {
                    if (!window) {
                        ConfigSwitchRow(
                            label = stringResource(R.string.widget_config_show_sentence),
                            note = stringResource(R.string.widget_config_show_sentence_note),
                            checked = current.showSentence,
                            onToggle = { save(current.copy(showSentence = it)) }
                        )
                    }
                    // «At a glance» carries the hours' card from three cells by two (13 ott
                    // 2026), so the hours' card's switches are its too, each saying where it
                    // shows.
                    val glance = kind == WidgetKind.NOW
                    if (text || glance) {
                        ConfigDivider()
                        ConfigSwitchRow(
                            label = stringResource(R.string.widget_config_show_range),
                            note = stringResource(
                                when {
                                    text -> R.string.widget_config_show_range_note_text
                                    glance -> R.string.widget_config_show_range_note_glance
                                    else -> R.string.widget_config_show_range_note
                                }
                            ),
                            checked = current.showDayRange,
                            onToggle = { save(current.copy(showDayRange = it)) }
                        )
                    }
                    // Fase 11: on by default, and on a day with no warning it changes
                    // nothing at all — which is the whole argument for leaving it on. The
                    // text card prints the level as a word rather than a chip, so it says so.
                    if (!window) ConfigDivider()
                    ConfigSwitchRow(
                        label = stringResource(R.string.widget_config_show_warning),
                        note = stringResource(
                            if (text) {
                                R.string.widget_config_show_warning_note_text
                            } else {
                                R.string.widget_config_show_warning_note
                            }
                        ),
                        checked = current.showWarning,
                        onToggle = { save(current.copy(showWarning = it)) }
                    )
                    // The window's own two (committente, 20 ott 2026): the hour's weather at the
                    // top left, and the sky behind the clouds; both off by default, both said
                    // on the card when on.
                    if (window) {
                        ConfigDivider()
                        ConfigSwitchRow(
                            label = stringResource(R.string.widget_config_window_weather),
                            note = stringResource(R.string.widget_config_window_weather_note),
                            checked = current.windowWeather,
                            onToggle = { save(current.copy(windowWeather = it)) }
                        )
                        ConfigDivider()
                        ConfigSwitchRow(
                            label = stringResource(R.string.widget_config_window_bare),
                            note = stringResource(R.string.widget_config_window_bare_note),
                            checked = current.windowBareSky,
                            onToggle = { save(current.copy(windowBareSky = it)) }
                        )
                    }
                    // The Today card's extra rank on a tall card (23 set 2026): the same
                    // switch as the text card's «Più tardi», saying what it is on this card.
                    if (glance) {
                        ConfigDivider()
                        ConfigSwitchRow(
                            label = stringResource(R.string.widget_config_show_days),
                            note = stringResource(R.string.widget_config_show_days_note),
                            checked = current.showLater,
                            onToggle = { save(current.copy(showLater = it)) }
                        )
                    }
                    if (text) {
                        // «Più tardi» and the glyph close the list: both only ever take
                        // space the card leaves empty, so they are the two switches whose
                        // effect depends on the size — which the preview above shows.
                        ConfigDivider()
                        ConfigSwitchRow(
                            label = stringResource(R.string.widget_config_show_later),
                            note = stringResource(R.string.widget_config_show_later_note),
                            checked = current.showLater,
                            onToggle = { save(current.copy(showLater = it)) }
                        )
                        ConfigDivider()
                        ConfigSwitchRow(
                            label = stringResource(R.string.widget_config_show_icon),
                            note = stringResource(R.string.widget_config_show_icon_note),
                            checked = current.showIcon,
                            onToggle = { save(current.copy(showIcon = it)) }
                        )
                    }
                }
            }
            // Offered on every card that draws weather glyphs, after the content so that
            // on the text card it lands right under the switch that brings it. The
            // reason to pick a family here is the card's own — its size, its ground, the
            // wallpaper behind it (see [WidgetIcons]). On the text widget it appears only once the glyph
            // has been turned on below: a switch that changes nothing must not be offered,
            // and until then that card draws none.
            if (kind != WidgetKind.TEXT || current.showIcon) {
                ConfigHeader(stringResource(R.string.widget_config_icons))
                ConfigGroup {
                    listOf(
                        WidgetIcons.APP to stringResource(R.string.widget_icons_app),
                        WidgetIcons.FILL to stringResource(R.string.settings_icons_fill),
                        WidgetIcons.LINE to stringResource(R.string.settings_icons_line)
                    ).forEach { (icons, label) ->
                        ConfigChoiceRow(
                            label = label,
                            selected = current.icons == icons,
                            onPick = { save(current.copy(icons = icons)) }
                        )
                    }
                }
            }
        }

        if (look != null) {
            ConfigResetButton { save(WidgetLook.defaultsFor(kind)) }
        }
        ConfigDoneButton(onDone)
    }
}

/**
 * What the background question offers, in the order it asks it: the sky, light, dark, the
 * system, and a colour. Data rather than a list built inside the composable, so that
 * `WidgetConfigChoicesTest` can hold the one promise this section makes — **every kind of
 * card, on every widget** — without a screenshot. A [WidgetBackground] added without a row
 * here now fails the build rather than going missing from five settings screens at once.
 */
internal val WidgetBackgroundChoices: List<Pair<WidgetBackground, Int>> = listOf(
    WidgetBackground.SKY to R.string.widget_bg_sky,
    WidgetBackground.LIGHT to R.string.settings_theme_light,
    WidgetBackground.DARK to R.string.settings_theme_dark,
    WidgetBackground.SYSTEM to R.string.settings_theme_system,
    WidgetBackground.COLOR to R.string.widget_bg_color
)

/** The seven colours a [WidgetBackground.COLOR] card can wear, in the order they are asked,
 * and pinned the same way: a [WidgetCardColor] with no row is a colour no reader can pick. */
internal val WidgetCardColorChoices: List<Pair<WidgetCardColor, Int>> = listOf(
    WidgetCardColor.BLUE to R.string.widget_color_blue,
    WidgetCardColor.AZURE to R.string.widget_color_azure,
    WidgetCardColor.GREEN to R.string.widget_color_green,
    WidgetCardColor.TEAL to R.string.widget_color_teal,
    WidgetCardColor.PLUM to R.string.widget_color_plum,
    WidgetCardColor.CLAY to R.string.widget_color_clay,
    WidgetCardColor.OCHRE to R.string.widget_color_ochre
)

/**
 * The background question (19 set 2026; shared with the arc widget's own screen until that
 * screen went with the arc, 20 ott 2026):
 * the sky, light, dark, the system — and a colour, whose six options only appear once the
 * reader has picked it. Nested rather than six more rows in the same list, because the
 * question is really two: what KIND of card, and then which colour, and a flat list of ten
 * makes the first question look like a colour picker with four odd entries in it.
 *
 * Shared because the two screens were already printing the same four rows from two copies
 * of the same list, and a fifth kind is exactly the change that makes one of the copies
 * quietly out of date. It is ONE composable for all five widgets on purpose: the card is
 * furniture on somebody's wallpaper whatever is printed on it, so the question is the same
 * question on every one of them, and «Un colore» has been on all five since the day it
 * landed (committente, 20 set 2026, asking for exactly that — it was already true).
 *
 * **Rows that show their answer since 23 set 2026**: each kind of card carries a swatch of
 * the ground it paints — the sky as it is right now when there is a report to draw it from,
 * the two fixed cards, the phone's half-and-half, the colour picked — and the six colours
 * are a strip of swatches rather than six more rows, with the chosen one's name printed
 * under the strip (a swatch is never the only label, DESIGN §10). The rows only: the
 * caller puts them on a [ConfigGroup] under its own heading, with the opacity after them.
 */
@Composable
internal fun BackgroundSection(
    look: WidgetLook,
    sky: SkySnapshot? = null,
    app: AppSettings? = null,
    onPick: (WidgetLook) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val dynamic = app?.dynamicColor ?: false
    val dress = app?.palette ?: AppPalette.VIVID
    val schemes = remember(dynamic, dress) { widgetSchemes(context, dynamic, dress) }
    val skyImage = remember(sky, dress) {
        sky?.let { skyGradientBitmap(it, 100, paletteFor(dress).sky).asImageBitmap() }
    }
    val colors = MaterialTheme.colorScheme
    val fallback = Brush.linearGradient(listOf(colors.primaryContainer, colors.tertiaryContainer))
    val night = isNight(context)
    val inset = 16.dp
    WidgetBackgroundChoices.forEach { (background, labelRes) ->
        ConfigChoiceRow(
            label = stringResource(labelRes),
            selected = look.background == background,
            onPick = { onPick(look.copy(background = background)) },
            inset = inset,
            trailing = {
                GroundSwatch(background, look, schemes, skyImage, night, fallback)
            }
        )
    }
    if (look.background == WidgetBackground.COLOR) {
        // The swatches' 48dp targets centre each 36dp disc 6dp in: the first disc lines up with
        // the radio buttons above it, not with their labels (15 nov 2026, the seventh colour:
        // starting under the labels the strip lost 40dp, and seven targets no longer fitted the
        // group on a 384dp phone), and the strip runs to the group's edge less its own 2dp.
        ColorSwatches(look.cardColor, start = inset - 6.dp, end = 2.dp) {
            onPick(look.copy(cardColor = it))
        }
    }
}

/** The finishes, from the quietest to the liveliest. Every [WidgetFinish] has its tile. */
internal val WidgetFinishChoices: List<Pair<WidgetFinish, Int>> = listOf(
    WidgetFinish.FLAT to R.string.widget_finish_flat,
    WidgetFinish.GLOW to R.string.widget_finish_glow,
    WidgetFinish.GLASS to R.string.widget_finish_glass,
    WidgetFinish.AURORA to R.string.widget_finish_aurora
)

/**
 * The tiles a [background] offers: on the sky, the finishes it takes ([SkyFinishes]); on the
 * [window], whose ground is its picture, its own two ([WindowFinishes]); in the same order.
 */
internal fun finishChoicesFor(background: WidgetBackground, window: Boolean = false): List<Pair<WidgetFinish, Int>> =
    when {
        window -> WidgetFinishChoices.filter { (finish, _) -> finish in WindowFinishes }
        background == WidgetBackground.SKY -> WidgetFinishChoices.filter { (finish, _) -> finish in SkyFinishes }
        else -> WidgetFinishChoices
    }

/**
 * Flat, or one of the three lights over the plain ground picked (DESIGN §2.7, 1 dic 2026), as
 * four tiles side by side, each this card's own ground so finished and large enough to show it
 * (committente: at a swatch's size the four "seem almost the same"), the name under each. Four
 * to a row where a tile keeps its width at the reader's text size, else two over two.
 *
 * On the sky (5 dic 2026, DESIGN §2.8) three, flat, Glow and Glass, each drawn on [sky], the
 * sky of this moment, as the card paints it; an aurora stored from another ground reads as the
 * plain sky there, and its tile is the one chosen. On the [window] two, flat and Glass, the
 * thread over the hour's sky ([windowGround]); a finish it does not take reads as flat.
 */
@Composable
internal fun FinishSection(
    look: WidgetLook,
    app: AppSettings?,
    sky: SkySnapshot? = null,
    window: Boolean = false,
    onPick: (WidgetLook) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val dynamic = app?.dynamicColor ?: false
    val dress = app?.palette ?: AppPalette.VIVID
    val schemes = remember(dynamic, dress) { widgetSchemes(context, dynamic, dress) }
    val night = isNight(context)
    val density = androidx.compose.ui.platform.LocalDensity.current
    val skyCard = !window && look.background == WidgetBackground.SKY
    val gradient = remember(sky, dress) { sky?.let { skyGradient(it, paletteFor(dress).sky) } }
    val choices = finishChoicesFor(look.background, window)
    val chosen = when {
        window -> look.finish.onWindow()
        skyCard -> look.finish.onSky()
        else -> look.finish
    }
    BoxWithConstraints(Modifier.padding(horizontal = FinishGroupInset, vertical = FinishGroupInset)) {
        val perRow = finishTilesPerRow(choices.size, maxWidth, density.fontScale)
        val tileWidth = (maxWidth - FinishTileGap * (perRow - 1)) / perRow
        val pictureSize = androidx.compose.ui.unit.DpSize(tileWidth - FinishTileRing * 2, FinishTileHeight)
        // Rows of equal weights, so rounding can never push the last tile onto a line of its own.
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(FinishTileGap)) {
            choices.chunked(perRow).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(FinishTileGap)) {
                    row.forEach { (finish, label) ->
                        // The finish itself, whole: a tile does not thin with the card's opacity.
                        val shown = look.copy(finish = finish, opacityPct = 100)
                        // Keyed by what is painted: a tile is repainted when its picture
                        // changes, and only then.
                        val ground = when {
                            window && gradient != null -> windowGround(finish, gradient)
                            skyCard && gradient != null -> widgetSkyGround(finish, gradient, SkyInks, SkyInkContrast)
                            else -> widgetFinishedGround(shown, shown.background, schemes, night)
                        }
                        val fill = widgetCardFill(shown.background, schemes, night, 1f, shown.cardColor)
                        val picture = remember(ground, fill, density.density, pictureSize) {
                            finishSwatch(ground, fill, density.density, pictureSize)
                        }
                        FinishTile(picture, stringResource(label), chosen == finish, Modifier.weight(1f)) {
                            onPick(look.copy(finish = finish))
                        }
                    }
                }
            }
        }
    }
}

/** One finish: its picture in a ring (the chosen one's in the accent) and its name under it. */
@Composable
private fun FinishTile(
    picture: androidx.compose.ui.graphics.ImageBitmap,
    label: String,
    chosen: Boolean,
    modifier: Modifier,
    onPick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(FinishTileCorner + FinishTileRing))
            .selectable(selected = chosen, onClick = onPick, role = Role.RadioButton)
            .padding(bottom = 4.dp)
    ) {
        androidx.compose.foundation.Image(
            bitmap = picture,
            contentDescription = null,
            contentScale = androidx.compose.ui.layout.ContentScale.FillBounds,
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = if (chosen) 2.dp else 1.dp,
                    color = if (chosen) scheme.primary else scheme.outlineVariant,
                    shape = RoundedCornerShape(FinishTileCorner + FinishTileRing)
                )
                .padding(FinishTileRing)
                .height(FinishTileHeight)
                .clip(RoundedCornerShape(FinishTileCorner))
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (chosen) androidx.compose.ui.text.font.FontWeight.Medium else androidx.compose.ui.text.font.FontWeight.Normal,
            color = if (chosen) scheme.primary else scheme.onSurface,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
}

/**
 * A tile's picture at [size]: [ground], painted by the same painter as the card's, thread
 * included; or [fill] alone, the flat card.
 */
private fun finishSwatch(
    ground: com.callbackdev.chiaro.ui.theme.WidgetGround?,
    fill: Color,
    density: Float,
    size: androidx.compose.ui.unit.DpSize
): androidx.compose.ui.graphics.ImageBitmap {
    val w = (size.width.value * density).roundToInt().coerceAtLeast(1)
    val h = (size.height.value * density).roundToInt().coerceAtLeast(1)
    val bitmap = androidx.core.graphics.createBitmap(w, h)
    val canvas = android.graphics.Canvas(bitmap)
    if (ground == null) {
        canvas.drawColor(fill.toArgb())
    } else {
        val painted = GroundPainter.paintGround(ground, w, h, 1f)
        canvas.drawBitmap(painted, null, android.graphics.Rect(0, 0, w, h), android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG))
        ground.edge?.let { edge ->
            val strip = GroundPainter.paintEdge(edge, w, FinishTileCorner.value * density, WidgetEdgeStroke.value * density, 1f)
            canvas.drawBitmap(strip, 0f, if (edge.top) 0f else (h - strip.height).toFloat(), null)
        }
    }
    return bitmap.asImageBitmap()
}

private val FinishTileHeight = 52.dp
private val FinishTileCorner = 12.dp

/** The ring a tile wears: the chosen one's border, and the air between it and the picture. */
private val FinishTileRing = 3.dp
private val FinishTileGap = 8.dp

/** The air between the group's edge and its tiles, on every side. */
private val FinishGroupInset = 12.dp

/**
 * The narrowest a tile may be at the default text size before the four go two over two: room
 * for the longest name with air on both sides, and the 70 dp a 360 dp phone, the narrowest in
 * use, leaves each of four (at 72 it missed one row by two dp).
 */
private val FinishTileMinWidth = 64.dp

/**
 * How many of [count] finishes stand in a row [width] wide: all of them where each keeps
 * [FinishTileMinWidth] at the reader's text size ([fontScale]), else two, so that four are two
 * over two and never three and one.
 */
internal fun finishTilesPerRow(count: Int, width: androidx.compose.ui.unit.Dp, fontScale: Float): Int {
    val each = (width - FinishTileGap * (count - 1)) / count
    return if (each >= FinishTileMinWidth * fontScale) count else 2
}

/** One ground, the size of a card corner: a rounded rectangle, not a dot, because what is
 * being chosen is the card's whole face. */
@Composable
private fun GroundSwatch(
    background: WidgetBackground,
    look: WidgetLook,
    schemes: WidgetSchemes,
    skyImage: androidx.compose.ui.graphics.ImageBitmap?,
    night: Boolean,
    fallback: Brush
) {
    val app = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(10.dp)
    val modifier = Modifier
        .size(width = 44.dp, height = 30.dp)
        .clip(shape)
        .border(1.dp, app.outlineVariant, shape)
    when (background) {
        WidgetBackground.SKY -> if (skyImage != null) {
            androidx.compose.foundation.Image(
                bitmap = skyImage,
                contentDescription = null,
                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                modifier = modifier
            )
        } else {
            Box(modifier.background(fallback))
        }
        // The phone's choice, drawn as both of its answers on a diagonal.
        WidgetBackground.SYSTEM -> androidx.compose.foundation.Canvas(modifier) {
            drawRect(schemes.light.surface)
            val path = androidx.compose.ui.graphics.Path().apply {
                moveTo(size.width, 0f)
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }
            drawPath(path, schemes.dark.surface)
        }
        else -> Box(
            modifier.background(widgetCardFill(background, schemes, night, 1f, look.cardColor))
        )
    }
}

/**
 * The seven colours as swatches across the group, the chosen one ringed and ticked, and its
 * name under the strip — the swatch shows the colour, the word says which one it is.
 *
 * Each colour is a 48dp target around its 36dp disc, side by side, and the strip wraps
 * (16 Oct 2026): a fixed row of six 36dp discs wanted 266dp where a 360dp phone leaves the
 * group 256, so the last one was squeezed into an oval, and every disc was a target under
 * the 48dp a finger needs. When it wraps, its rows are balanced ([swatchesPerRow]): four and
 * three on a 360dp phone, never six and one alone under them.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColorSwatches(
    selected: WidgetCardColor,
    start: androidx.compose.ui.unit.Dp,
    end: androidx.compose.ui.unit.Dp,
    onPick: (WidgetCardColor) -> Unit
) {
    Column(modifier = Modifier.padding(start = start, end = end, bottom = 12.dp)) {
        BoxWithConstraints {
            FlowRow(
                maxItemsInEachRow = swatchesPerRow(WidgetCardColorChoices.size, maxWidth),
                modifier = Modifier.selectableGroup()
            ) {
                WidgetCardColorChoices.forEach { (color, labelRes) ->
                    val chosen = color == selected
                    val name = stringResource(labelRes)
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(48.dp)
                            .selectable(selected = chosen, onClick = { onPick(color) }, role = Role.RadioButton)
                            .semantics { contentDescription = name }
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .border(
                                    width = if (chosen) 2.dp else 0.dp,
                                    color = if (chosen) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    shape = CircleShape
                                )
                                .padding(if (chosen) 4.dp else 0.dp)
                                .clip(CircleShape)
                                .background(widgetCardContainer(color))
                        ) {
                            if (chosen) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    // Every card colour is a dark ground under white ink (§2.6).
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
        Text(
            text = stringResource(WidgetCardColorChoices.first { it.first == selected }.second),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
}

/** A swatch's touch target: the 48dp a finger needs, never less to fit one more. */
private val SwatchTarget = 48.dp

/**
 * How many swatches a row of the colour strip holds: all of them where they fit, and where
 * they do not, as few rows as they need, balanced, so a narrow phone shows four over three
 * and never one colour alone under the rest.
 */
internal fun swatchesPerRow(count: Int, width: androidx.compose.ui.unit.Dp): Int {
    val fits = (width / SwatchTarget).toInt().coerceIn(1, count.coerceAtLeast(1))
    val rows = (count + fits - 1) / fits
    return (count + rows - 1) / rows
}
