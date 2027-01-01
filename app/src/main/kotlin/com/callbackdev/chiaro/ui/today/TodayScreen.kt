package com.callbackdev.chiaro.ui.today

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.onSizeChanged
import com.callbackdev.chiaro.ui.shell.LocalRailInset
import com.callbackdev.chiaro.ui.shell.LocalPageFoot
import com.callbackdev.chiaro.ui.shell.pageColumns
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.callbackdev.chiaro.R
import com.callbackdev.chiaro.domain.settings.UnitSettings
import com.callbackdev.chiaro.domain.sky.SkySights
import com.callbackdev.chiaro.ui.components.FreshnessChip
import com.callbackdev.chiaro.ui.components.TitleActionEnd
import com.callbackdev.chiaro.ui.components.TitleLine
import com.callbackdev.chiaro.ui.components.onTheLine
import com.callbackdev.chiaro.ui.firstrun.gpsErrorText
import com.callbackdev.chiaro.ui.format.Formats
import com.callbackdev.chiaro.ui.components.FittingText
import com.callbackdev.chiaro.ui.format.currentLocale
import com.callbackdev.chiaro.ui.icons.ConditionGlyph
import com.callbackdev.chiaro.ui.components.LocalMotionPaused
import com.callbackdev.chiaro.ui.components.LocalPageScrolls
import com.callbackdev.chiaro.ui.components.PageScrolls
import com.callbackdev.chiaro.ui.places.PlacesSheet
import com.callbackdev.chiaro.ui.places.PlacesViewModel
import com.callbackdev.chiaro.ui.sky.AgendaPageSheet
import com.callbackdev.chiaro.ui.sky.LookTarget
import com.callbackdev.chiaro.ui.theme.ChiaroTheme
import com.callbackdev.chiaro.ui.theme.SkyPalette
import com.callbackdev.chiaro.ui.theme.reducedMotion
import com.callbackdev.chiaro.data.radar.RadarSource
import com.callbackdev.chiaro.domain.RadarHour
import com.callbackdev.chiaro.domain.RadarMosaic
import com.callbackdev.chiaro.domain.RadarSnow
import com.callbackdev.chiaro.domain.model.City
import com.callbackdev.chiaro.ui.warnings.AwarenessBanner
import com.callbackdev.chiaro.ui.warnings.AwarenessSheet
import com.callbackdev.chiaro.ui.warnings.UsAlertBanner
import com.callbackdev.chiaro.ui.warnings.UsAlertSheet
import com.callbackdev.chiaro.ui.warnings.WarningBanner
import com.callbackdev.chiaro.ui.warnings.WarningSheet
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.flowOf

/**
 * Today (VISION §5.2): the canvas, the sentence, the hours, the day, the week, the
 * details — one vertical scroll, cached content first, and nothing on it the data did
 * not say.
 */
@Composable
fun TodayRoute(
    onOpenSettings: () -> Unit,
    onOpenGuide: () -> Unit,
    todayViewModel: TodayViewModel = viewModel(factory = TodayViewModel.Factory),
    placesViewModel: PlacesViewModel = viewModel(factory = PlacesViewModel.Factory)
) {
    val pager by todayViewModel.pager.collectAsStateWithLifecycle()
    val units by todayViewModel.units.collectAsStateWithLifecycle()
    val locating by todayViewModel.locating.collectAsStateWithLifecycle()
    val locationError by todayViewModel.locationError.collectAsStateWithLifecycle()
    val guideCard by todayViewModel.guideCardVisible.collectAsStateWithLifecycle()
    // Resolved here, in composition, because a snackbar is shown from a coroutine and
    // a coroutine has no Resources: what travels down is the sentence, already said.
    val locationErrorMessage = locationError?.let { stringResource(gpsErrorText(it)) }
    var placesOpen by remember { mutableStateOf(false) }
    // Opening the guide is what the card was for: the two roads share the exit.
    val openGuideFromCard = {
        todayViewModel.dismissGuideCard()
        onOpenGuide()
    }

    when (val model = pager) {
        // The stores have not answered yet: a skeleton under a bare header, never a
        // wrong screen for one frame.
        null -> GlobalFrame(onOpenPlaces = { placesOpen = true }, onOpenSettings = onOpenSettings) {
            TodaySkeleton()
        }
        else -> if (model.pages.isEmpty()) {
            GlobalFrame(onOpenPlaces = { placesOpen = true }, onOpenSettings = onOpenSettings) {
                NoPlaceState(onOpenPlaces = { placesOpen = true })
            }
        } else {
            PagedToday(
                model = model,
                units = units,
                locating = locating,
                locationErrorMessage = locationErrorMessage,
                guideCardVisible = guideCard,
                stateFor = todayViewModel::stateFor,
                onRefresh = todayViewModel::refresh,
                onSettled = todayViewModel::setActive,
                onResumed = todayViewModel::resumed,
                onLocationErrorShown = todayViewModel::dismissLocationError,
                onOpenPlaces = { placesOpen = true },
                onOpenSettings = onOpenSettings,
                onOpenGuide = openGuideFromCard,
                onDismissGuideCard = todayViewModel::dismissGuideCard,
                radar = remember(todayViewModel) {
                    RadarAsks(todayViewModel::radarHour, todayViewModel::radarPageOpen, todayViewModel::radarRetry)
                }
            )
        }
    }
    if (placesOpen) {
        PlacesSheet(viewModel = placesViewModel, onDismiss = { placesOpen = false })
    }
}

/**
 * What the radar's page asks for: the images of the hour before, to be looked at whole while it is open, and to be asked again. By itself, a
 * page with nobody to ask: the hour's earlier images do not arrive, and the page says so.
 */
internal class RadarAsks(
    val hour: (City, RadarHour) -> Flow<RadarHour> = { _, hour -> flowOf(hour.settle()) },
    val onPage: (city: City, open: Boolean) -> Unit = { _, _ -> },
    val onRetry: (City) -> Unit = {}
)

/**
 * The pager between places (VISION §5.1): one page per saved place, plus the device
 * position while GPS is on. Settling on a page IS selecting it — the pager and the
 * sheet write the same store, so they can never disagree about what is active.
 *
 * There is deliberately no app bar (device decision, 2 set): the place row lives ON
 * the sky it labels, over the canvas' top scrim, and swiping to another place carries
 * its name with it. The §8.1 collapse — the row and the temperature condensing into a
 * persistent bar on scroll — remains the motion pass' work.
 */
@Composable
internal fun PagedToday(
    model: PagerModel,
    units: UnitSettings,
    locating: Boolean,
    locationErrorMessage: String?,
    guideCardVisible: Boolean?,
    stateFor: (PlacePage) -> StateFlow<TodayUiState>,
    onRefresh: (PlacePage) -> Unit,
    onSettled: (PlacePage) -> Unit,
    onResumed: (PlacePage) -> Unit,
    onLocationErrorShown: () -> Unit,
    onOpenPlaces: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenGuide: () -> Unit,
    onDismissGuideCard: () -> Unit,
    radar: RadarAsks = RadarAsks()
) {
    val pages by rememberUpdatedState(model.pages)
    val activeIndex by rememberUpdatedState(model.activeIndex)
    // The pager starts on the store's active place every time Today enters the composition,
    // and its page is not saved (10 nov 2026). It was (`rememberPagerState`), and Today
    // leaves the composition while Sky or Alerts is on screen: a place chosen from their
    // sheet found the pager, on the way back, restored on the page it had been left on. The
    // active place is the store's to keep; a second copy of it can only disagree.
    val pagerState = remember {
        PagerState(currentPage = model.activeIndex.coerceIn(0, model.pages.lastIndex)) { pages.size }
    }

    // Selection made elsewhere (the sheet, a removal) → the pager follows. Only the
    // reader's own finger holds it back: a scroll of ours that was cut short by the
    // next change is taken over, and a pager left between two pages is brought home
    // even when its nearest page is already the target (20 ott 2026: turning the
    // position on from the sheet left Today stopped halfway between two places).
    val reduced = reducedMotion()
    val dragged by pagerState.interactionSource.collectIsDraggedAsState()
    LaunchedEffect(model.activeIndex, pages.size, reduced) {
        val target = model.activeIndex
        val atRest = target == pagerState.currentPage && pagerState.currentPageOffsetFraction == 0f
        if (target in pages.indices && !atRest && !dragged) {
            // The page arrives either way; with motion off it arrives without the
            // sideways travel, which on a full-screen pager is the largest movement
            // in the app (§7).
            if (reduced) pagerState.scrollToPage(target) else pagerState.animateScrollToPage(target)
        }
    }
    // The pager settled → that is the selection now. Read by key, not by index: a page
    // inserted before this one (the position, turned on) moves its index without the
    // reader going anywhere, and reporting that move as a settle wrote the old place
    // back over the position the sheet had just selected.
    //
    // The page the pager stands on when it enters the composition is where it was put, not
    // where the reader went, and is not a selection (10 nov 2026): reported as one, it was
    // the write that put the old place back over a place chosen from Sky or Alerts, and the
    // pager then travelled to the new place and back again. Only with nothing active does
    // that first page say something the store does not know yet. The position page's fix on
    // landing is the resume's below, which an effect entering a resumed screen receives too.
    LaunchedEffect(pagerState) {
        var landing = true
        snapshotFlow { pages.getOrNull(pagerState.settledPage) }
            .distinctUntilChangedBy { it?.key }
            .collect { settled ->
                val placed = landing && activeIndex in pages.indices
                landing = false
                if (!placed) settled?.let(onSettled)
            }
    }
    // Coming back to the front is the moment the position is most likely to be wrong,
    // and the settle above does not fire on a warm resume, nor on landing. Silent and gated:
    // usually it costs nothing.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        pages.getOrNull(pagerState.currentPage)?.let(onResumed)
    }

    // A fix the reader asked for and did not get, said once. Everything else about a
    // failed fix stays silent by design.
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(locationErrorMessage) {
        val message = locationErrorMessage ?: return@LaunchedEffect
        snackbar.showSnackbar(message = message, withDismissAction = true)
        onLocationErrorShown()
    }

    // The status bar icons follow what is under them, which since 18 set 2026 is the
    // pinned place row: white over a page with a report — the row stands on the canvas'
    // top scrim at rest, and since 23 set 2026 it keeps that same scrimmed sky as its
    // ground once the page scrolls (DESIGN §8.1b) — and theme ink over the plain states.
    val currentPage = pages.getOrNull(pagerState.currentPage.coerceIn(0, pages.lastIndex))
    val currentState = currentPage?.let { stateFor(it).collectAsStateWithLifecycle().value }
    var canvasBehindBar by remember { mutableStateOf(true) }
    StatusBarIcons(overCanvas = currentState is TodayUiState.Content && canvasBehindBar)

    Surface(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize()) {
            // A swipe between places moves whole pages: the sky holds still on both
            // of them while it does (DESIGN §7.1); each page adds its own list's scroll.
            CompositionLocalProvider(LocalMotionPaused provides pagerState.isScrollInProgress) {
            HorizontalPager(
                state = pagerState,
                key = { pages[it].key },
                modifier = Modifier.fillMaxSize()
            ) { index ->
                val page = pages.getOrNull(index) ?: return@HorizontalPager
                val state by stateFor(page).collectAsStateWithLifecycle()
                TodayPage(
                    state = state,
                    title = pageTitle(page),
                    isGps = page is PlacePage.Gps,
                    dots = if (pages.size > 1) index to pages.size else null,
                    units = units,
                    // Taking the position again IS the refresh on that page, so a
                    // pull there keeps spinning until the fix lands. Only a pull:
                    // `locating` is never set by the automatic paths.
                    locating = locating && page is PlacePage.Gps,
                    guideCardVisible = guideCardVisible,
                    onRefresh = { onRefresh(page) },
                    onOpenPlaces = onOpenPlaces,
                    onOpenSettings = onOpenSettings,
                    onOpenGuide = onOpenGuide,
                    onDismissGuideCard = onDismissGuideCard,
                    isCurrent = index == pagerState.currentPage,
                    onCanvasBehindBar = { canvasBehindBar = it },
                    radar = radar
                )
            }
            }
            // Clear of the system's bar where the page reaches the window's foot, and not
            // lifted by its height again over the shell's bottom bar ([LocalPageFoot]).
            SnackbarHost(
                hostState = snackbar,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = LocalPageFoot.current)
            )
        }
    }
}

/** The position page standing on the place it has weather for, said in one sentence. */
@Composable
private fun ElsewhereNote(km: Int, place: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = Icons.Outlined.LocationOn,
            contentDescription = null, // the sentence says it
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = stringResource(R.string.today_elsewhere, km, place),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
internal fun pageTitle(page: PlacePage): String = when (page) {
    is PlacePage.Gps -> page.lastFix?.name ?: stringResource(R.string.places_gps_title)
    is PlacePage.Saved -> page.city.name
}

/** White over the canvas needs dark icons off; the plain states follow the theme —
 * the APPLIED theme, read off the surface itself, because since Fase 4 the reader can
 * force light or dark against the system and the icons must follow the choice. */
@Composable
internal fun StatusBarIcons(overCanvas: Boolean) {
    val activity = LocalActivity.current
    val darkTheme = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    // Two pages draw a sky behind the status bar since Fase 16.1 (10 nov 2026), Today and
    // Sky, and a tab switch keeps both on screen for the length of its transition: the page
    // that leaves handed the bar back to the theme AFTER the page that arrives had taken it,
    // and the clock stood dark on a night sky. So each page holds a claim for as long as it
    // is on screen, and the bar follows the page that arrived last; with none, the theme.
    val claim = remember { BarClaim() }
    DisposableEffect(activity) {
        val claims = activity?.let { barClaims.getOrPut(it) { ArrayList() } }
        claims?.add(claim)
        onDispose {
            claims?.remove(claim)
            // Leaving — a tab switch, an overlay — hands the bar to the page still under
            // it, or back to the theme.
            activity?.applyBarClaims(claim.darkTheme)
        }
    }
    DisposableEffect(overCanvas, darkTheme, activity) {
        claim.overCanvas = overCanvas
        claim.darkTheme = darkTheme
        activity?.applyBarClaims(darkTheme)
        onDispose { }
    }
}

/** One page's say on the status bar's icons, for as long as it is on screen. */
private class BarClaim {
    var overCanvas = false
    var darkTheme = false
}

/** The claims of the pages on screen, in the order they arrived, by activity (main thread). */
private val barClaims = java.util.WeakHashMap<android.app.Activity, MutableList<BarClaim>>()

private fun android.app.Activity.applyBarClaims(darkTheme: Boolean) {
    val over = barClaims[this]?.lastOrNull()?.overCanvas ?: false
    WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = !over && !darkTheme
}

/**
 * One place's page: what the pager draws for each place, and, being a function of its
 * state alone, what the README's screenshots draw from a recorded forecast (25 set 2026).
 */
@Composable
internal fun TodayPage(
    state: TodayUiState,
    title: String,
    isGps: Boolean,
    dots: Pair<Int, Int>?,
    units: UnitSettings,
    locating: Boolean,
    guideCardVisible: Boolean?,
    onRefresh: () -> Unit,
    onOpenPlaces: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenGuide: () -> Unit,
    onDismissGuideCard: () -> Unit,
    isCurrent: Boolean,
    onCanvasBehindBar: (Boolean) -> Unit,
    radar: RadarAsks = RadarAsks()
) {
    when (state) {
        is TodayUiState.Content ->
            ContentState(
                state, title, isGps, dots, units, locating, guideCardVisible,
                onRefresh, onOpenPlaces, onOpenSettings, onOpenGuide,
                onDismissGuideCard, isCurrent, onCanvasBehindBar, radar
            )
        else -> Column(modifier = Modifier.fillMaxSize().padding(start = LocalRailInset.current)) {
            PlaceHeader(
                title = title,
                isGps = isGps,
                // No report, so no timezone and no honest hour: the phone's own would
                // be a guess wearing the place's name.
                localNow = null,
                dots = dots,
                onOpenPlaces = onOpenPlaces,
                onOpenSettings = onOpenSettings,
                contentColor = MaterialTheme.colorScheme.onSurface,
                dotInactive = MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(HeaderPadding)
            )
            when (state) {
                TodayUiState.Starting -> TodaySkeleton()
                TodayUiState.NoPlace -> NoPlaceState(onOpenPlaces)
                is TodayUiState.Empty -> EmptyPage(state, locating, onRefresh)
                is TodayUiState.Content -> Unit // handled above
            }
        }
    }
}

/**
 * A page with no report yet takes the pull like a page with one (17 ott 2026). It had
 * none: the gesture that refreshes every other page did nothing here, and here is
 * exactly where a reader whose first fetch failed, or is still waiting on a service
 * slow to answer, tries it. The column scrolls so that the drag reaches the box.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EmptyPage(state: TodayUiState.Empty, locating: Boolean, onRefresh: () -> Unit) {
    PullToRefreshBox(
        isRefreshing = state.userRefreshing || locating,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            EmptyState(state, onRefresh)
        }
    }
}

// ---------------------------------------------------------------------------------
// Content
// ---------------------------------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ContentState(
    content: TodayUiState.Content,
    title: String,
    isGps: Boolean,
    dots: Pair<Int, Int>?,
    units: UnitSettings,
    locating: Boolean,
    guideCardVisible: Boolean?,
    onRefresh: () -> Unit,
    onOpenPlaces: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenGuide: () -> Unit,
    onDismissGuideCard: () -> Unit,
    isCurrent: Boolean,
    onCanvasBehindBar: (Boolean) -> Unit,
    radar: RadarAsks = RadarAsks()
) {
    val locale = currentLocale()
    val is24h = android.text.format.DateFormat.is24HourFormat(LocalContext.current)
    val timeFmt = remember(locale, is24h) { Formats.timeFormatter(is24h, locale) }

    // The place row is PINNED over the list since 18 set 2026 (device request): the
    // city these numbers belong to must not scroll away, which is the rule the other
    // three tabs already kept by drawing their header above their list. Here it is an
    // overlay rather than a row above the list, because the canvas still owns the top
    // edge of the screen (§3.6) and the row still stands on the sky when the page
    // is at rest.
    //
    // At the very top the bar is transparent over the canvas' top scrim band, which is
    // exactly where §3.6 measures its white. From the first scrolled pixel it carries a
    // ground of its own, and that ground follows the scroll (committente, 15 ott 2026): the
    // scrimmed sky at first, fading into the page's `surface` as the page climbs, and the
    // paper exactly when the page's edge reaches the bar, which is then the header Sky and
    // Alerts draw. The ink follows the ground ([placeBarColors]), so no point of the scroll
    // sets the name on a ground it does not read on. When the hero has scrolled away the bar
    // also carries the temperature and the sky's icon: the reader who is down in the details
    // still has the one number the page is about.
    val listState = rememberLazyListState()
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val density = LocalDensity.current

    // The canvas keeps the row's seat empty: a spacer as tall as the bar really is,
    // measured rather than quoted because the row grows with the type scale, with the
    // pager dots and with the place's own hour. [PlainHeaderHeight] is only the floor it
    // stands on before the first layout.
    val reduced = reducedMotion()
    var headerHeight by remember(statusTop) { mutableStateOf(statusTop + PlainHeaderHeight) }
    val skyGradient = ChiaroTheme.sky.gradient(
        sunAltitudeDeg = content.sky.sunAltitudeDeg,
        cloudPct = content.sky.cloudPct,
        precipPct = content.sky.precipPct,
        moonIllumination = content.sky.moonIllumination,
        moonAltitudeDeg = content.sky.moonAltitudeDeg,
        lightPct = content.sky.lightPct
    )
    // The bar at rest stands on the sky; from the first scrolled pixel it is the page's own,
    // as on Sky and Alerts (committente, 15 ott 2026). The change is a crossfade of
    // [BarCrossfadeMillis], ground, ink and dots together. Tried and dropped the same day: a
    // ground that followed the scroll from the sky to the paper, which on the device read as
    // the bar darkening with a jolt under the finger and then lightening again.
    val atTop by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0
        }
    }
    val crossfade = barCrossfade<Color>(reduced)
    // The transparent end is the same color at zero alpha, not `Color.Transparent`:
    // colors interpolate perceptually here, and fading in from a transparent BLACK would
    // draw a veil of the wrong hue on the way.
    val paper = MaterialTheme.colorScheme.surface
    val headerGround by animateColorAsState(
        targetValue = if (atTop) paper.copy(alpha = 0f) else paper,
        animationSpec = crossfade,
        label = "place row ground"
    )
    val headerInk by animateColorAsState(
        targetValue = if (atTop) SkyPalette.Ink else MaterialTheme.colorScheme.onSurface,
        animationSpec = crossfade,
        label = "place row ink"
    )
    val headerDotInk by animateColorAsState(
        targetValue = if (atTop) SkyPalette.InkQuiet else MaterialTheme.colorScheme.outlineVariant,
        animationSpec = crossfade,
        label = "place row dots"
    )
    // The canvas' halo under the row's text while it stands on the sky (DESIGN §3.6, 19 ott
    // 2026), fading with the ink on the same crossfade so it never pops on or off.
    val headerHalo by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (atTop) SkyPalette.InkHaloAlpha else 0f,
        animationSpec = barCrossfade<Float>(reduced),
        label = "place row halo"
    )
    // The status bar shows what is behind it, and what is behind it is this bar: the sky at
    // rest, white icons; the page once scrolled, the theme's.
    LaunchedEffect(isCurrent, atTop) { if (isCurrent) onCanvasBehindBar(atTop) }
    // The hero is gone once its number's middle has gone under the bar (DESIGN §8.1e, 18 ott
    // 2026): the canvas measures where the number rests, and the rest is arithmetic on the
    // scroll. The bar's own icon and number then come in on a timed transition, the same with
    // or without reduced motion, so the bar holds the number or does not and never a half of
    // it. Until the figure is measured, the canvas' bottom climbing to within [HeroReach] of
    // the bar stands in for it.
    val figure = remember { HeroFigure() }
    val heroGone by remember {
        derivedStateOf {
            val barBottom = with(density) { headerHeight.toPx() }
            if (figure.measured) {
                heroUnderBar(listState.canvasTop(), figure.rest, figure.size, barBottom)
            } else {
                val first = listState.layoutInfo.visibleItemsInfo.firstOrNull() ?: return@derivedStateOf false
                first.index > 0 ||
                    first.offset + first.size < with(density) { (headerHeight + HeroReach).roundToPx() }
            }
        }
    }
    var pageWidth by remember { mutableStateOf(0) }

    // Which day of the week is open, hoisted out of the week because the week is no
    // longer one composable: each row is its own lazy item (8 set 2026), so the seven
    // rows arrive one at a time instead of in the frame the section enters.
    // Reset when the week itself changes, as before.
    var expandedDay by remember(content.week.firstOrNull()?.forecast?.date) {
        mutableStateOf<java.time.LocalDate?>(null)
    }

    // The warning's own sheet, hoisted here for the same reason the week's expansion is:
    // the banner is a lazy item and its state must outlive being scrolled off.
    var warningSheetOpen by rememberSaveable(content.warnings?.bulletinId) {
        mutableStateOf(false)
    }
    content.warnings?.let { warning ->
        if (warningSheetOpen) {
            WarningSheet(
                warnings = warning,
                today = content.now.toLocalDate(),
                timeFmt = timeFmt,
                onDismiss = { warningSheetOpen = false }
            )
        }
    }

    // The National Weather Service's (27 dic 2026), hoisted for the same reason.
    var usAlertSheetOpen by rememberSaveable { mutableStateOf(false) }
    if (usAlertSheetOpen && content.drawsUsAlerts) {
        UsAlertSheet(
            place = content.city.name,
            alerts = content.usAlerts,
            unread = content.usUnread,
            checkedAt = content.usCheckedAt,
            now = content.now.atZone(content.zone).toInstant(),
            zone = content.zone,
            timeFmt = timeFmt,
            onDismiss = { usAlertSheetOpen = false }
        )
    }
    // The awareness' sheet (Fase 20), hoisted for the same reason.
    var awarenessSheetOpen by rememberSaveable { mutableStateOf(false) }
    content.awareness?.let { awareness ->
        if (awarenessSheetOpen) {
            AwarenessSheet(
                awareness = awareness,
                now = content.now.atZone(content.zone).toInstant(),
                zone = content.zone,
                timeFmt = timeFmt,
                onDismiss = { awarenessSheetOpen = false }
            )
        }
    }

    // The Sky's page for a moment of the day (review of Today, 15 ott 2026), hoisted here
    // like the warning's sheet: the row that opened it is a lazy item.
    var agendaPage by rememberSaveable { mutableStateOf<String?>(null) }
    var agendaBearing by rememberSaveable { mutableStateOf<Double?>(null) }
    var agendaWhen by rememberSaveable { mutableStateOf("") }
    agendaPage?.let { id ->
        AgendaPageSheet(
            jobId = id,
            onOpenRelated = {
                agendaPage = it
                agendaBearing = null
            },
            onDismiss = { agendaPage = null },
            look = agendaBearing?.let { LookTarget(it, agendaWhen) },
            coordinates = content.report.location.coordinates
        )
    }

    // The next two hours' page (17 ott 2026), hoisted like the others: its card is a lazy item.
    var nextRainOpen by rememberSaveable { mutableStateOf(false) }
    val nowcast = content.nowcast
    // Closed for good, not hidden: a page left "open" under a dry window would come back by
    // itself the next time it rains.
    LaunchedEffect(nowcast == null) { if (nowcast == null) nextRainOpen = false }
    if (nextRainOpen && nowcast != null) {
        NextRainSheet(
            reading = nowcast,
            zone = content.zone,
            timeFmt = timeFmt,
            locale = locale,
            currentCode = content.report.current.condition.wmoCode,
            onDismiss = { nextRainOpen = false }
        )
    }

    // The radar's page (27 dic 2026), hoisted like the quarters'. Only the reader closes it (28 dic 2026): it closed itself when the
    // rain left the twenty-five kilometres, under the finger that was moving through the hour.
    var radarOpen by rememberSaveable { mutableStateOf(false) }
    val radarView = content.radarView
    val mosaic = RadarSource.mosaicOf(content.city)
    if (radarOpen && mosaic != null) key(content.city.cacheKey) {
        DisposableEffect(Unit) {
            radar.onPage(content.city, true)
            onDispose { radar.onPage(content.city, false) }
        }
        RadarSheet(
            here = content.radarHere,
            place = title,
            asking = content.radarAsking,
            cold = RadarSnow.isCold(content.report.current.tempC),
            onRetry = { radar.onRetry(content.city) },
            title = stringResource(radarTitleRes(content.radarMaySnow)),
            heroCode = content.report.current.condition.wmoCode,
            zone = content.zone,
            timeFmt = timeFmt,
            hourOf = { hour -> radar.hour(content.city, hour) },
            onDismiss = { radarOpen = false },
            mosaic = mosaic
        )
    }

    // The rainbow's page (15 ott 2026), hoisted like the agenda's: its row is a lazy item.
    var rainbowItem by remember { mutableStateOf<TimelineItem?>(null) }
    rainbowItem?.let { item ->
        RainbowSheet(
            item = item,
            now = content.now,
            zone = content.zone,
            coordinates = content.report.location.coordinates,
            timeFmt = timeFmt,
            onDismiss = { rainbowItem = null }
        )
    }

    // Both halves are the reader's own gesture and nothing else (Fase 3b): the pull
    // indicator means "doing what you just asked", so an automatic fetch and an
    // automatic re-fix leave it alone — VISION §5.2, refresh silent.
    // While the page moves the drawn sky holds still (DESIGN §7.1, 9 set 2026), so the frames
    // go to the scroll. The pager's swipe says the same thing one level up, and so does any
    // strip on the page that is being dragged sideways: the week's open day, the next hours
    // (committente, 15 ott 2026). They report through [LocalPageScrolls].
    val scrolls = remember { PageScrolls() }
    val pageMoving = LocalMotionPaused.current || listState.isScrollInProgress || scrolls.any
    CompositionLocalProvider(
        LocalMotionPaused provides pageMoving,
        LocalPageScrolls provides scrolls
    ) {
    PullToRefreshBox(
        isRefreshing = content.userRefreshing || locating,
        onRefresh = onRefresh
    ) {
        // The page's rhythm is the items' own since 15 ott 2026: a section is a title on the
        // paper and its content on a container under it (DESIGN §8.0), and a group's segments
        // stand 2dp apart where the list's even 12dp gap would have pulled the week's seven
        // segments apart into seven cards. So the list spaces nothing, and every item says
        // what air it needs: [ItemGap] over a notice, [SectionTitle]'s 24 over a section.
        // A wide page stands in two panes under the sky (DESIGN §8.12c, 15 ott 2026): the
        // hours and the rest of the day, which are about today, on the left under the hero;
        // the week and the details, which are about the days and the air, on
        // the right. The sky stays one, across the whole page.
        val railInset = LocalRailInset.current
        // The page's width once the list has measured it; the window's before, which is the
        // same width (the page is the window's, rail included) and keeps the first frame
        // from laying out a phone's column on a tablet.
        val windowWidth = LocalWindowInfo.current.containerSize.width
        val columns = with(density) {
            pageColumns((if (pageWidth > 0) pageWidth else windowWidth).toDp(), railInset)
        }
        val paper = Modifier.padding(start = columns.start, end = columns.end)
        // The first title on the paper (review of 12 ott 2026): the sheet's own 24dp lip
        // is already above it, and a section's whole 24 more made a band of empty paper
        // between the sky and the hours — the hours VISION §4.4 wants above the fold,
        // pushed down by nothing. With a chip, a banner or the guide card in between, it
        // keeps a section's air to stand apart from them.
        val opensThePaper = content.error == null && !content.isStale &&
            content.warnings == null && content.awareness == null && !content.drawsUsAlerts && guideCardVisible != true
        val firstTitleTop = if (opensThePaper) ItemGap else SectionGap
        val restOfDay: @Composable () -> Unit = {
            RestOfDay(content, timeFmt, units, onOpenRainbow = { rainbowItem = it }) { item, job ->
                agendaPage = job.id
                // Where to look, for the rows that have a direction: the same rule
                // and the same instant the Sky's row asks (SkySights.bearing).
                agendaBearing = SkySights.bearing(
                    job,
                    item.at.atZone(content.zone).toInstant(),
                    content.report.location.coordinates
                )
                agendaWhen = listOfNotNull(item.at, item.until)
                    .joinToString(" – ") { it.format(timeFmt) }
            }
        }
        // Each row says that it opens, with the chevron at its end (9 nov 2026): the title
        // said it once for seven rows, in a line beside none of them.
        val weekTitle: @Composable (Dp) -> Unit = { top ->
            SectionTitle(stringResource(R.string.section_week), top = top)
        }
        val onToggleDay: (java.time.LocalDate) -> Unit = { date ->
            expandedDay = if (expandedDay == date) null else date
        }
        // The next two hours (17 ott 2026), first on the paper when something falls in them:
        // the most urgent thing the page knows, and the only section about minutes.
        val nextRainTitle: @Composable () -> Unit = {
            nowcast?.let {
                SectionTitle(
                    stringResource(nextRainTitleRes(it)),
                    top = firstTitleTop,
                    hint = stringResource(R.string.nowcast_hint)
                )
            }
        }
        val nextRainCard: @Composable () -> Unit = {
            nowcast?.let {
                NextRainCard(
                    reading = it,
                    zone = content.zone,
                    timeFmt = timeFmt,
                    locale = locale,
                    // Once per fetch: the window sliding by a quarter is not new rain.
                    animationKey = content.lastSync,
                    onOpen = { nextRainOpen = true }
                )
            }
        }
        // Where it rains now (27 dic 2026), after when it will: the quarters answer the first question of who
        // sees rain, and the image the second. With no quarters it is the first section of the paper.
        val radarTitle: @Composable () -> Unit = {
            radarView?.let {
                SectionTitle(
                    stringResource(radarTitleRes(content.radarMaySnow)),
                    top = if (nowcast != null) SectionGap else firstTitleTop,
                    hint = stringResource(
                        R.string.radar_hint, LocalDateTime.ofInstant(it.area.at, content.zone).format(timeFmt)
                    )
                )
            }
        }
        val radarCard: @Composable () -> Unit = {
            radarView?.let { RadarCard(it, content.report.current.condition.wmoCode, content.radarMaySnow, onOpen = { radarOpen = true }) }
        }
        val hoursTitleTop = if (nowcast != null || radarView != null) SectionGap else firstTitleTop
        // The system's navigation bar under the last line, only where the page reaches the
        // window's foot ([LocalPageFoot], 24 nov 2026): over the shell's bottom bar the list counted
        // it again, and on a phone the page ended on a blank band as tall as the system's bar.
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().onSizeChanged { pageWidth = it.width },
            contentPadding = PaddingValues(bottom = LocalPageFoot.current)
        ) {
            item(key = "hero") {
                CanvasHeader(
                    content, skyGradient, units, timeFmt, locale, headerHeight, figure,
                    columns = columns,
                    railInset = railInset
                )
            }

            if (content.error != null) {
                item(key = "error") { Box(paper.padding(top = ItemGap)) { ErrorBanner(content.error, onRefresh) } }
            }
            if (content.isStale) {
                item(key = "freshness") {
                    Box(paper) {
                        FreshnessChip(
                            age = freshnessAge(content.lastSync),
                            onRetry = onRefresh,
                            modifier = Modifier.padding(start = 16.dp, top = ItemGap, end = 16.dp)
                        )
                    }
                }
            }
            // The reader is elsewhere and this is still the place they left (20 ott 2026):
            // said with the age, which it qualifies, because the pin by the name reads
            // «you are here» and the numbers must not be taken for the new place's.
            content.elsewhereKm?.let { km ->
                item(key = "elsewhere") {
                    Box(paper) {
                        ElsewhereNote(
                            km = km,
                            place = content.city.name,
                            modifier = Modifier.padding(start = 16.dp, top = ItemGap, end = 16.dp)
                        )
                    }
                }
            }
            // The official warning (Fase 11, DESIGN §8.13): after the chip, which
            // qualifies the hero, and before the guide card, because it opens the
            // content rather than annotating the sky. Never drawn for a green day —
            // `warnings` is null there — and never drawn as an error.
            content.warnings?.let { warning ->
                item(key = "warning") {
                    Box(paper) {
                        WarningBanner(
                            warnings = warning,
                            // The PLACE's day, like every other date on this screen: the
                            // bulletin's own days are the issuer's, and for an Italian
                            // place the two are the same one.
                            today = content.now.toLocalDate(),
                            timeFmt = timeFmt,
                            onOpen = { warningSheetOpen = true },
                            modifier = Modifier.padding(start = 16.dp, top = ItemGap, end = 16.dp)
                        )
                    }
                }
            }
            // The National Weather Service's alerts, in the same place: a place has one of the two.
            if (content.drawsUsAlerts) {
                item(key = "us-alert") {
                    Box(paper) {
                        UsAlertBanner(
                            alerts = content.usAlerts,
                            now = content.now.atZone(content.zone).toInstant(),
                            zone = content.zone,
                            timeFmt = timeFmt,
                            onOpen = { usAlertSheetOpen = true },
                            modifier = Modifier.padding(start = 16.dp, top = ItemGap, end = 16.dp)
                        )
                    }
                }
            }
            // The Aeronautica Militare's awareness for the region (Fase 20, DESIGN §8.13b):
            // under the Protezione Civile's banner, which is the official voice and leads.
            content.awareness?.let { awareness ->
                item(key = "awareness") {
                    Box(paper) {
                        AwarenessBanner(
                            awareness = awareness,
                            now = content.now.atZone(content.zone).toInstant(),
                            zone = content.zone,
                            timeFmt = timeFmt,
                            onOpen = { awarenessSheetOpen = true },
                            modifier = Modifier.padding(start = 16.dp, top = ItemGap, end = 16.dp)
                        )
                    }
                }
            }
            // The one-time pointer to the guide (VISION 5.7): true shows it, false
            // and null both draw nothing - a card that flashed while the store was
            // still answering would be shown to everyone and dismissed by nobody.
            if (guideCardVisible == true) {
                item(key = "guide") {
                    Box(paper.padding(top = ItemGap)) {
                        GuideCard(onOpen = onOpenGuide, onDismiss = onDismissGuideCard)
                    }
                }
            }

            if (columns.twoPanes) {
                // The panes are one item: two columns of a lazy list cannot scroll as one
                // page, and a wide page holds both of them in a screen or two anyway.
                item(key = "panes") {
                    Row(paper) {
                        Column(Modifier.weight(1f)) {
                            nextRainTitle()
                            nextRainCard()
                            radarTitle()
                            radarCard()
                            SectionTitle(stringResource(R.string.section_next_hours), top = hoursTitleTop)
                            NextHours(content, units, is24h, timeFmt, locale)
                            if (content.timeline.isNotEmpty()) {
                                SectionTitle(stringResource(R.string.section_rest_of_day))
                                restOfDay()
                            }
                        }
                        Column(Modifier.weight(1f)) {
                            // The second pane's first title on the first one's line.
                            if (content.week.isNotEmpty()) {
                                weekTitle(firstTitleTop)
                                WeekColumn(content, units, is24h, locale, expandedDay, onToggleDay)
                            }
                        }
                    }
                }
                // The details under both panes, across the page (§8.12c): in one pane they
                // were the tallest thing on it and left the other a screen of empty paper;
                // across, the grid takes three or four tiles a row at a phone's tile width,
                // and the two panes above come out about as tall as each other.
                item(key = "details-title") { Box(paper) { SectionTitle(stringResource(R.string.section_details)) } }
                item(key = "details") { Box(paper) { Details(content, units, locale, onOpenRadar = { radarOpen = true }) } }
                item(key = "foot") { Box(paper) { DataFooter(content, timeFmt) } }
                return@LazyColumn
            }

            if (nowcast != null) {
                item(key = "quarters-title") { Box(paper) { nextRainTitle() } }
                item(key = "quarters") { Box(paper) { nextRainCard() } }
            }
            if (radarView != null) {
                item(key = "radar-title") { Box(paper) { radarTitle() } }
                item(key = "radar") { Box(paper) { radarCard() } }
            }
            item(key = "hours-title") {
                Box(paper) { SectionTitle(stringResource(R.string.section_next_hours), top = hoursTitleTop) }
            }
            item(key = "hours") { Box(paper) { NextHours(content, units, is24h, timeFmt, locale) } }

            if (content.timeline.isNotEmpty()) {
                item(key = "day-title") { Box(paper) { SectionTitle(stringResource(R.string.section_rest_of_day)) } }
                item(key = "day") { Box(paper) { restOfDay() } }
            }

            if (content.week.isNotEmpty()) {
                item(key = "week-title") { Box(paper) { weekTitle(SectionGap) } }
                weekRows(
                    content = content,
                    units = units,
                    is24h = is24h,
                    locale = locale,
                    expandedDay = expandedDay,
                    onToggle = onToggleDay,
                    modifier = paper
                )
            }

            item(key = "details-title") { Box(paper) { SectionTitle(stringResource(R.string.section_details)) } }
            item(key = "details") { Box(paper) { Details(content, units, locale, onOpenRadar = { radarOpen = true }) } }
            item(key = "foot") { Box(paper) { DataFooter(content, timeFmt) } }
        }

        // After the list so it stands over it, inside the pull box so the refresh
        // indicator still comes down in front of it.
        PlaceHeader(
            title = title,
            isGps = isGps,
            localNow = if (isGps) {
                null
            } else {
                val day = content.now.toLocalDate()
                val time = content.now.format(timeFmt)
                listOf(
                    Formats.dayLong(day, locale),
                    Formats.dayMedium(day, locale),
                    Formats.dayLabel(day, locale)
                ).map { "$it · $time" }
            },
            dots = dots,
            onOpenPlaces = onOpenPlaces,
            onOpenSettings = onOpenSettings,
            contentColor = headerInk,
            dotInactive = headerDotInk,
            shadow = if (headerHalo > 0.01f) com.callbackdev.chiaro.ui.theme.skyInkShadow(headerHalo) else null,
            compactVisible = heroGone,
            compact = {
                // Whole degrees, like every other temperature below the hero: the bar is a
                // reminder of the number, and the tenths would cost the place's name its room.
                CompactNow(
                    temperature = Formats.temperature(content.report.current.tempC, units.temperature, locale),
                    glyph = ConditionGlyph(content.report.current.condition.wmoCode, content.night),
                    color = headerInk
                )
            },
            modifier = Modifier
                .align(Alignment.TopCenter)
                // First in the chain: what the canvas must leave empty is the whole bar,
                // status-bar inset and padding included.
                .onSizeChanged { size ->
                    headerHeight = with(density) { size.height.toDp() }
                }
                .background(headerGround)
                .statusBarsPadding()
                // Beside the rail, whose band of status bar is this bar's ground (§8.12c).
                .padding(start = LocalRailInset.current)
                .padding(HeaderPadding)
        )
    }
    }
}

/**
 * The page's last line: when these numbers arrived, and where they came from.
 *
 * Until now the page said when only when it had bad news — the freshness chip appears
 * past twice the polling interval and is silent otherwise — so a reader who simply
 * wanted to know how recent the hero was had nowhere to look. This is the quiet half
 * of the same fact, and the two do different jobs: the chip is a warning and carries a
 * relative age ("7 hours ago") plus a way out; this is a statement and carries the
 * clock time, which is what you check against your own watch.
 *
 * At the FOOT of the page on purpose. A timestamp is reference, not headline, and the
 * top of this screen is spoken for by the sky, the temperature and the sentence of the
 * day — VISION §5.2's order, one thing before any number. It also gives the page an
 * ending and puts the attribution where a colophon goes.
 *
 * The hour is the PLACE's, like every other hour on this screen. It is a defensible
 * either way — the fetch happened on the reader's clock — but a footer in a different
 * timezone from the strip right above it is a line that has to be read twice, and for
 * the overwhelming case (the place you are in) the two are the same hour anyway.
 */
@Composable
internal fun DataFooter(content: TodayUiState.Content, timeFmt: DateTimeFormatter) {
    // The radar's line, where there is one (27 dic 2026): whose it is and of when, in the register of the line
    // over it. That it is missing, and why, is the radar's own row's, right over this foot (28 dic 2026). Its license is with the
    // others, in Settings (the committente).
    // Out of Italy (31 dic 2026) the image may be over the hours with no word on the top: a rain of the forecast's that the radar does not see on the place.
    val radar = (content.report.current.radar?.let { it.mosaic to it.at } ?: content.radarView?.area?.let { it.mosaic to it.at })
        ?.let { (mosaic, at) -> (if (mosaic == RadarMosaic.EUROPE) R.string.today_radar_source_europe else R.string.today_radar_source) to at }
    val radarLine = radar?.let { (words, at) -> stringResource(words, LocalDateTime.ofInstant(at, content.zone).format(timeFmt)) }
    val locale = currentLocale()
    val updated = stringResource(
        R.string.today_updated_at,
        LocalDateTime.ofInstant(content.lastSync, content.zone).format(timeFmt)
    )
    // Only where the mean was made: without witnesses the cloud is the one model's.
    val source = stringResource(
        if (content.cloudsFromModels) R.string.today_data_source_clouds else R.string.today_data_source
    )
    // One line where it fits, else two broken at the dot (23 nov 2026): with the clouds of
    // several models the line is 360-400dp at 12sp, past a phone's 328-380, and the paragraph's
    // own wrap left «modelli» or «più modelli» alone under it. When the line does not fit, the
    // time stands on its own and the source under it, with a capital as a line's first word.
    val stacked = "$updated\n${source.replaceFirstChar { it.titlecase(locale) }}"
    FittingText(
        // The radar is one line more of the same paragraph, never a second one under it.
        candidates = listOfNotNull(
            "$updated · $source".takeIf { radarLine == null },
            radarLine?.let { "$updated · $source\n$it" },
            radarLine?.let { "$stacked\n$it" } ?: stacked
        ),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        // On the page's margin, like the Sky's footnote (review of Today, 15 ott 2026): a
        // centred line was the one thing on the paper not standing on the 16dp column.
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 16.dp)
    )
}

/**
 * A section's title on the paper (DESIGN §6, §8.0): [SectionGap] over it, the 24 every
 * screen keeps between one section and the next, and 12 under it, down to its container.
 *
 * Alerts' titles too, since its review of 12 nov 2026: it kept a copy of this one that spent
 * 16 over and 4 under, which beside a group of segments came out as 20 and 8 on the page.
 * [action] is a section's own action at the title's end, «Aggiungi» on Alerts' «I tuoi», laid
 * out as the Sky lays its own ([onTheLine]): the button does not make the title's line taller.
 * With an action the [hint] stands under the title, on a line of its own: beside the button
 * the two would leave the title a few dp at a large type.
 */
@Composable
internal fun SectionTitle(
    text: String,
    top: Dp = SectionGap,
    hint: String? = null,
    action: (@Composable () -> Unit)? = null
) {
    if (action != null) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = top, end = TitleActionEnd, bottom = ItemGap)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                Box(Modifier.onTheLine(TitleLine)) { action() }
            }
            hint?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    // The page's 16 at the end, which the row gives up for the button's own.
                    modifier = Modifier.padding(end = 16.dp - TitleActionEnd)
                )
            }
        }
        return
    }
    Row(
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, top = top, end = 16.dp, bottom = ItemGap)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f)
        )
        hint?.let {
            // A note on the section, not a label of it: quiet, on the title's baseline side.
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.End
            )
        }
    }
}

/** Between one section and the next. */
internal val SectionGap = 24.dp

/** Over a notice (the chip, a banner, the guide card) and under a section's title. */
internal val ItemGap = 12.dp
