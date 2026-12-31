package com.callbackdev.chiaro.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.callbackdev.chiaro.data.radar.RadarSource
import com.callbackdev.chiaro.sync.RadarRefresh
import com.callbackdev.chiaro.sync.WarningRefresh
import com.callbackdev.chiaro.data.ActiveSource
import com.callbackdev.chiaro.data.CityStore
import com.callbackdev.chiaro.data.GpsArrival
import com.callbackdev.chiaro.data.GpsRefix
import com.callbackdev.chiaro.data.LocationProvider
import com.callbackdev.chiaro.data.PowerSaveState
import com.callbackdev.chiaro.data.ServiceLocator
import com.callbackdev.chiaro.data.SettingsStore
import com.callbackdev.chiaro.data.WorkspaceStore
import com.callbackdev.chiaro.data.warnings.OfficialWarningReader
import com.callbackdev.chiaro.data.warnings.PlaceWarningState
import com.callbackdev.chiaro.data.warnings.StoredBulletin
import com.callbackdev.chiaro.domain.WeatherException
import com.callbackdev.chiaro.domain.WeatherFreshness
import com.callbackdev.chiaro.domain.model.City
import com.callbackdev.chiaro.domain.model.isUnnamed
import com.callbackdev.chiaro.domain.settings.UnitSettings
import com.callbackdev.chiaro.domain.RadarHour
import com.callbackdev.chiaro.domain.RadarLook
import com.callbackdev.chiaro.domain.RadarNow
import com.callbackdev.chiaro.domain.warnings.UsAlertEngine
import com.callbackdev.chiaro.domain.warnings.UsAlertReading
import com.callbackdev.chiaro.domain.warnings.WarningZone
import com.callbackdev.chiaro.domain.warnings.AwarenessFetchPolicy
import com.callbackdev.chiaro.ui.places.GpsError
import com.callbackdev.chiaro.ui.places.asGpsError
import java.time.Clock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * One page of the Today pager (VISION §5.1: swiping left/right moves between saved
 * places, with the device position as its own page while GPS is on). [key] is what
 * the pager and the per-page state cache identify a page by.
 */
sealed interface PlacePage {
    val key: String
    val city: City?

    data class Gps(val lastFix: City?) : PlacePage {
        override val key: String get() = "gps"
        override val city: City? get() = lastFix
    }

    data class Saved(override val city: City) : PlacePage {
        override val key: String get() = "city:${city.id}"
    }
}

/** The pager's whole input in one value, so pages and selection can never disagree
 * about which index is active. Null while the stores have not answered yet. */
data class PagerModel(val pages: List<PlacePage>, val activeIndex: Int)

/**
 * The Today screens' state machine — plural since Fase 3: one flow of pages, one
 * state per page, built on the same rule as ever: **cache first, network after, and
 * no page ever goes blank to wait.** A refresh is addressed to one page, because
 * pulling on Milano is not a request to spend two GETs on every neighbour the pager
 * keeps warm.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class TodayViewModel(
    private val repository: com.callbackdev.chiaro.data.WeatherRepository,
    private val cityStore: CityStore,
    private val settingsStore: SettingsStore,
    private val workspaceStore: WorkspaceStore,
    private val locationProvider: LocationProvider,
    private val warnings: OfficialWarningReader? = null,
    /**
     * Asks the warnings leg of the job to run for the active place, `force` skipping its
     * cadence (11 set 2026). A function and not a Context because this class has never
     * held one: the factory binds it, and a test hands in a recorder.
     */
    private val fetchWarnings: (suspend (force: Boolean) -> Unit)? = null,
    /** The Aeronautica Militare's awareness levels (Fase 20); [fetchWarnings] asks for them too. */
    private val awareness: com.callbackdev.chiaro.data.warnings.AwarenessReader? = null,
    /** The National Weather Service's alerts as last read, by place (27 dic 2026). */
    private val usReadings: kotlinx.coroutines.flow.Flow<Map<String, UsAlertReading>>? = null,
    /** The radar's last image at a place, where there is one (27 dic 2026), whole or as near as it needs to be; it keeps its own pace, but for a reader who insists. */
    private val radarAt: (suspend (city: City, now: java.time.Instant, whole: Boolean, insist: Boolean) -> RadarLook?)? = null,
    /** The last look anybody had at a place, with nothing asked: what the cards on the home screen read. */
    private val radarLast: (suspend (city: City) -> RadarLook?)? = null,
    /** The hour before that image, for the radar's page and only when the reader asks for it. */
    private val radarHourOf: ((city: City, hour: RadarHour) -> kotlinx.coroutines.flow.Flow<RadarHour>)? = null,
    /** How high the ground is under the highest rain of an image, in metres: whether it may be snow is read on it (29 dic 2026). */
    private val radarHeight: (suspend (area: com.callbackdev.chiaro.domain.RadarArea) -> Double?)? = null,
    private val clock: Clock = Clock.systemUTC(),
    private val powerSave: PowerSaveState = PowerSaveState.Off,
    /** The reader's rules, for the rows of the day they hold on (15 ott 2026). */
    private val ruleStore: com.callbackdev.chiaro.data.RuleStore? = null,
    /** The silent road to the position, the one the Places sheet's row takes too: the
     * app's single instance in the factory, so the two callers of one gesture wait for
     * each other (30 ott 2026). */
    private val gpsRefix: GpsRefix = GpsRefix(
        cityStore, locationProvider, GpsArrival(cityStore, repository, locationProvider), clock
    )
) : ViewModel() {

    /** Whether a fix moves the position page, decided with its weather (20 ott 2026). */
    private val arrival = GpsArrival(cityStore, repository, locationProvider)

    /** Carries the cacheKey of the page whose reader pulled. */
    private val refreshRequests = MutableSharedFlow<String>(extraBufferCapacity = 4)

    /** The images of [hour] still to come at [city], asked for as long as somebody collects them. Under battery saver too: a tap is an ask. */
    fun radarHour(city: City, hour: RadarHour): kotlinx.coroutines.flow.Flow<RadarHour> =
        radarHourOf?.invoke(city, hour) ?: kotlinx.coroutines.flow.flowOf(hour.settle())

    /**
     * The last look at the radar of each place, for as long as this object lives (28 dic 2026). A page's flow stops five seconds after the
     * reader leaves it, and it started again with none: for the time of an answer the top went from the radar's rain back to the forecast's
     * clear sky, the card left the page and came back, and the radar's own page closed with the hour it had downloaded.
     */
    private val radarLooks = java.util.concurrent.ConcurrentHashMap<String, RadarLook>()

    /** The place whose radar page is open: it is then asked for whole, whatever the weather. */
    private val radarPage = MutableStateFlow<String?>(null)

    /** Counts the readers' own asks from that page («Riprova»), so that each is one. */
    private val radarAgain = MutableSharedFlow<String>(extraBufferCapacity = 4)

    /** The radar's page of [city] was opened or closed. */
    fun radarPageOpen(city: City, open: Boolean) {
        if (open) radarPage.value = city.cacheKey else radarPage.compareAndSet(city.cacheKey, null)
    }

    /** The reader asked for the image again, on the radar's page. */
    fun radarRetry(city: City) {
        radarAgain.tryEmit(city.cacheKey)
    }

    private val pageStates = mutableMapOf<String, StateFlow<TodayUiState>>()

    /**
     * True while a position acquisition **the reader asked for** is in flight, so the
     * GPS page's pull keeps spinning: a fix can take up to fifteen seconds, and a
     * gesture that answers with nothing reads as a broken one.
     *
     * Deliberately not set by the automatic paths (Fase 3b). It used to be, and since
     * landing on the page re-fixes and landing happens at every launch, the reader met
     * a spinning pull indicator on every single app start — for work nobody had asked
     * for, over content that was already on screen and already right.
     */
    private val locatingFlow = MutableStateFlow(false)
    val locating: StateFlow<Boolean> = locatingFlow.asStateFlow()

    /**
     * Why an explicitly requested fix failed, said in words once (Fase 3b). An
     * automatic fix that fails stays silent — the last position with real weather
     * beats an error over numbers that are still true — but a pull that silently
     * changes nothing is how a revoked permission stayed invisible forever.
     */
    private val locationErrorFlow = MutableStateFlow<GpsError?>(null)
    val locationError: StateFlow<GpsError?> = locationErrorFlow.asStateFlow()

    /** One acquisition at a time in this ViewModel; the provider coalesces across
     * the other one. */
    private var acquiring = false

    val pager: StateFlow<PagerModel?> = combine(
        cityStore.locationSettings,
        cityStore.cities,
        cityStore.activeSource
    ) { location, cities, active ->
        val pages = buildList {
            if (location.useGps) add(PlacePage.Gps(location.gpsCity))
            cities.forEach { add(PlacePage.Saved(it)) }
        }
        val activeIndex = when (active) {
            is ActiveSource.Gps -> pages.indexOfFirst { it is PlacePage.Gps }
            is ActiveSource.Saved -> pages.indexOfFirst {
                it is PlacePage.Saved && it.city.id == active.city.id
            }
            ActiveSource.None -> -1
        }
        PagerModel(pages, activeIndex)
        // Kept for as long as the ViewModel lives, not while Today is on screen (10 nov
        // 2026). Today leaves the composition under Sky and Alerts, and five seconds later
        // this stopped listening: a place chosen from their sheet found here, on the way
        // back, the model of before, and the pager opened on the old place and then
        // travelled to the new one in front of the reader. It listens to one preferences
        // file that speaks only when it is written: nothing is polled to keep it current.
    }.stateIn(viewModelScope, SharingStarted.Lazily, null)

    /** The reader's units (Fase 4). Starts on the defaults — the same values a fresh
     * install chose — and follows the store from its first answer on. */
    val units: StateFlow<UnitSettings> = settingsStore.settings
        .map { it.units }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UnitSettings())

    /** The one-time guide card (VISION §5.7). Null until the store answers: a card
     * that flashes and leaves would be shown to everyone exactly once, dismissed by
     * nobody. */
    val guideCardVisible: StateFlow<Boolean?> = workspaceStore.guideCardDismissed
        .map { dismissed -> !dismissed }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Used or waved away, the card is done: both roads end here. */
    fun dismissGuideCard() {
        viewModelScope.launch { workspaceStore.dismissGuideCard() }
    }

    /** The state of one page, created on first request and shared from then on. */
    fun stateFor(page: PlacePage): StateFlow<TodayUiState> {
        // A GPS page with no fix can only mean the enable flow was cut short: the
        // sheet's row is the way back, and "no place" is the only honest word for it.
        val city = page.city ?: return MutableStateFlow(TodayUiState.NoPlace)
        val key = if (page is PlacePage.Gps) "gps:${city.cacheKey}" else page.key
        return pageStates.getOrPut(key) {
            settingsStore.settings
                .map { it.updateFrequencyMin }
                .distinctUntilChanged()
                .flatMapLatest { cityStates(city, it, isGps = page is PlacePage.Gps) }
                .flowOn(Dispatchers.Default)
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TodayUiState.Starting)
        }
    }

    /**
     * Pull-to-refresh and the freshness chip, for the page the reader is on.
     *
     * On the device-position page the refresh takes the POSITION again first (device
     * report, 4 set): the fix was only ever re-taken when the source was enabled or
     * its row tapped in the sheet, so someone who drove to the next town and pulled
     * got fresh numbers for the town they had left. "My position" means where the
     * reader is now — refreshing it is refreshing the place, not only its weather.
     */
    fun refresh(page: PlacePage) {
        when (page) {
            is PlacePage.Saved -> refreshRequests.tryEmit(page.city.cacheKey)
            is PlacePage.Gps -> viewModelScope.launch { relocate(page) }
        }
    }

    /** The error banner's own dismissal, and what the snackbar calls once it has been
     * read: an error is worth saying once, not until the reader taps it away. */
    fun dismissLocationError() {
        locationErrorFlow.value = null
    }

    /**
     * The app came back to the front (Fase 3b). The pager settles once and does not
     * settle again on a warm resume, so before this the position page could sit on a
     * fix taken before a three-hour drive while its weather refreshed happily beside
     * it — the position was re-taken at every cold start, which is when it was least
     * likely to be wrong, and never when it was most likely to be. Silent, and gated
     * by the same interval as everything else, so on the ordinary resume it does
     * nothing at all.
     */
    fun resumed(page: PlacePage) {
        if (page !is PlacePage.Gps) return
        viewModelScope.launch { gpsRefix.run() }
    }

    /** The pager settled on [page]: that IS the selection (VISION §5.6 — the active
     * place is a tap, the pager is a swipe; both end in the same store). Swiping onto
     * the position page also re-takes the fix by the road the tap on its row in the sheet
     * takes ([GpsRefix], one object for both since 30 ott 2026): the two roads to the
     * same page cannot answer with two different towns, nor wait in two different ways. */
    fun setActive(page: PlacePage) {
        viewModelScope.launch {
            when (page) {
                is PlacePage.Gps -> {
                    cityStore.setActiveGps()
                    gpsRefix.run()
                }
                is PlacePage.Saved -> cityStore.setActive(page.city)
            }
        }
    }

    /**
     * Re-takes the device position because the reader asked out loud — the pull — which
     * is the only road on this page that shows a spinner, bypasses the interval and
     * reports a failure. Landing and coming back take [GpsRefix], silent and gated.
     *
     * Nothing is cancelled: the page keeps whatever it was showing until the new fix
     * lands.
     */
    private suspend fun relocate(page: PlacePage.Gps) {
        val previous = page.lastFix
        // A moved fix rebuilds the page under a new cacheKey and the state for that
        // key fetches on its own: asking for a refresh here as well would spend two
        // GETs on the same arrival.
        if (acquire(previous)) return
        // Same place (or no fix at all): the reader still asked for new numbers.
        previous?.let { refreshRequests.tryEmit(it.cacheKey) }
    }

    /**
     * Takes the position now, hands it to the store to adopt, and answers whether the
     * PLACE changed. The [acquiring] flag is only about this object doing one pull at a
     * time; the provider's own throttle is what keeps a pull and a silent run from paying
     * twice for one position.
     */
    private suspend fun acquire(previous: City?): Boolean {
        if (acquiring) return false

        acquiring = true
        locatingFlow.value = true
        val fix = try {
            locationProvider.currentFix(
                maxAge = LocationProvider.Now,
                timeout = LocationProvider.DefaultTimeout
            )
        } catch (e: WeatherException) {
            locationErrorFlow.value = e.asGpsError()
            null
        } finally {
            acquiring = false
            locatingFlow.value = false
        }
        if (fix == null) return false

        // The adoption rule is shared, so every road to a fix obeys it: under two
        // kilometres this keeps the place and takes only its better name, and past them
        // the page moves only with the new place's weather in hand (20 ott 2026).
        val adopted = arrival.take(fix, clock.instant())
        return adopted.cacheKey != previous?.cacheKey
    }

    private fun cityStates(city: City, updateFrequencyMin: Int, isGps: Boolean): Flow<TodayUiState> =
        channelFlow {
            // Two flags, not one (Fase 3b): [inFlight] is the guard against two
            // fetches racing, [userRefreshing] is the only thing the pull indicator
            // is allowed to believe. They used to be the same variable, which is how
            // an automatic fetch came to spin a gesture's spinner.
            var inFlight = false
            var userRefreshing = false
            var error: TodayError? = null
            var report = repository.cachedReport(city)
            // How long the tick waits to ask again after a failure (19 ott 2026).
            val backoff = RefreshBackoff()
            var yesterdayHighC: Double? = null
            var rules: List<com.callbackdev.chiaro.domain.rules.NotificationRule> = emptyList()
            // The official warning for this place (Fase 11). The zone is looked up once —
            // it decodes a 290 KB asset the first time and cannot change under a place —
            // and only for a place that might be in one: a reader whose places are all
            // abroad never pays for the index at all.
            var warningState: PlaceWarningState = PlaceWarningState.Unavailable
            var bulletin: StoredBulletin? = null
            var zone: WarningZone? = null
            var zoneResolved = false
            // The Aeronautica Militare's awareness for the place's region (Fase 20). The
            // region is the zone's, looked up once and only when there is a reading at all:
            // the step is inert with no place in Italy, and then nothing is ever decoded.
            var awarenessFeed: com.callbackdev.chiaro.domain.warnings.AwarenessFeed? = null
            var placeAwareness: com.callbackdev.chiaro.domain.warnings.PlaceAwareness? = null
            var region: String? = null
            var usReading: UsAlertReading? = null
            // The look of before, while it is young enough to be judged, or the one the cards read: the page opens on the
            // radar's word and not on the forecast's until the radar answers.
            var radar: RadarLook? = if (RadarSource.mosaicOf(city) == null) null else RadarNow.newest(
                clock.instant(), radarLooks[city.cacheKey], runCatching { radarLast?.invoke(city) }.getOrNull()
            )
            // The ground under its rain, told with it: a title that changed a moment after the image would be read twice. A look with no
            // image leaves the one before, because the page keeps that image too.
            suspend fun heightOf(look: RadarLook?, before: Double?): Double? =
                (look as? RadarLook.Seen)?.area?.let { area -> runCatching { radarHeight?.invoke(area) }.getOrNull() }
                    ?: before.takeIf { (look as? RadarLook.Seen)?.area == null }
            var highestRainM: Double? = heightOf(radar, null)
            // A reader is waiting for the radar, on its own page.
            var radarAsking = false
            // Whether the page as last built has rain now or in the next two hours: its reader is asking where it is.
            var speaksOfRain = false
            var regionResolved = false
            // On the position page, how far the reader is from [city] while the place they
            // reached waits for its weather (20 ott 2026); and whether one is waiting.
            var elsewhereKm: Int? = null

            // One page built at a time (4 dic 2026). This flow runs on Dispatchers.Default and
            // its collectors push from several threads at once: the bulletin's and the
            // awareness' both answer the moment the page comes back. A build takes tens of
            // milliseconds, so the bulletin's push could read the awareness as still null, be
            // overtaken by the awareness' own push, and send last: the page kept a state with
            // no row of the Aeronautica until the minute tick or a pull (the committente, on
            // the phone, on every return to Today; reproduced in TodayViewModelPushTest, two
            // returns in eight). In line, the last build to send is the last to read.
            //
            // And what the build reads is changed in the same line (8 dic 2026), by [change].
            // Changed outside it, the minute tick could read the levels' reading of before,
            // lose the thread to the collector that wrote the new one and pushed it, and then
            // write its own answer from the old reading over it and push that: the row of the
            // Aeronautica off the page, or on it from a reading already replaced, until the
            // next tick. In line, each change is made on what the change before it left.
            val pushLock = Mutex()

            suspend fun push(change: () -> Unit = {}) = pushLock.withLock {
                change()
                val current = report
                send(
                    if (current == null) {
                        TodayUiState.Empty(city, userRefreshing, error)
                    } else {
                        val built = TodayStateBuilder.build(
                            city, current, clock.instant(), updateFrequencyMin,
                            userRefreshing, error,
                            (warningState as? PlaceWarningState.Current)?.warnings,
                            yesterdayHighC,
                            rules,
                            awareness = placeAwareness,
                            // Read at the minute of the build: an alert ends at its own hour.
                            usAlerts = usReading?.let { UsAlertEngine.live(it, clock.instant()) }.orEmpty(),
                            radar = radar,
                            highestRainM = highestRainM
                        )
                        if (built is TodayUiState.Content) {
                            speaksOfRain = built.speaksOfRain
                            built.copy(
                                radarAsking = radarAsking,
                                elsewhereKm = elsewhereKm, usCheckedAt = usReading?.checkedAt, usUnread = usReading?.unread == true
                            )
                        } else built
                    }
                )
            }

            // Yesterday's high for the quiet day's sentence (13 ott 2026), off the history the
            // fetches write: three days of commits a place, read when the data moves, never on
            // the minute tick and never a fetch.
            suspend fun refreshHistory() {
                yesterdayHighC = runCatching {
                    val current = report ?: return@runCatching null
                    val zone = com.callbackdev.chiaro.domain.placeZone(current, city)
                    TodayStateBuilder.yesterdayHigh(
                        repository.historyFor(city),
                        at = { java.time.Instant.ofEpochSecond(it.timestampEpochSeconds) },
                        forecast = { repository.forecast(it) },
                        today = clock.instant().atZone(zone).toLocalDate(),
                        zone = zone
                    )
                }.getOrNull()
            }

            suspend fun fetch(userAsked: Boolean) {
                // A pull during an automatic fetch joins it (17 ott 2026): it used to be
                // dropped without a word, and on a page with nothing yet, waiting on a
                // service that took thirty seconds to fail, the gesture did nothing at
                // all. A second request is not started; the one running is the answer,
                // and the indicator says it is being waited for.
                if (inFlight) {
                    if (userAsked && !userRefreshing) {
                        userRefreshing = true
                        push()
                    }
                    return
                }
                // Battery saver postpones the fetches nobody asked for out loud: the
                // one on landing and the one the tick makes past the fifteen minutes.
                // Never a pull, and never a page that has nothing to show yet — the
                // alternative there is a skeleton, which is not a cheaper screen but
                // an empty one. What still happens under saver is `push()`: the age,
                // the freshness verdict and the recency trim cost no radio and no
                // disk, and letting them freeze would trade battery for a page that
                // lies about the hour (§1.1).
                if (!userAsked && report != null && powerSave.isOn()) return
                inFlight = true
                userRefreshing = userAsked
                // An automatic fetch has nothing to announce, so it does not even
                // spend a frame saying it started.
                if (userAsked) push()
                backoff.attempting(clock.instant())
                try {
                    // No `ttl` of its own since 6 set 2026: the repository's
                    // WeatherFreshness.ProviderResolution applies. Handing it the
                    // polling interval meant landing on this page an hour after the
                    // last sync showed that sync's numbers as the present.
                    report = repository.getWeather(city, forceRefresh = userAsked)
                    // A fetch that landed is the sign of being online: a position page still
                    // titled by its coordinates asks the geocoder for its name now (22 ott 2026).
                    if (isGps && city.isUnnamed) arrival.nameShown()
                    error = null
                    backoff.succeeded()
                    refreshHistory()
                } catch (e: WeatherException) {
                    backoff.failed()
                    error = when (e) {
                        is WeatherException.NoNetwork -> TodayError.OFFLINE
                        is WeatherException.ApiError,
                        is WeatherException.Unreachable -> TodayError.SERVICE
                        else -> TodayError.UNKNOWN
                    }
                } finally {
                    inFlight = false
                    userRefreshing = false
                    push()
                }
            }

            // The bulletin, asked for by THIS SCREEN (11 set 2026). Until now the step
            // ran only from the periodic job, so a fresh install showed nothing official
            // for up to an hour and a pull to refresh did not help — the behaviour Fase
            // 11's plan specified and never wired.
            //
            // It runs silently in both senses: no notification (speaking stays the
            // job's, as it is for the weather's own alerts) and no spinner, because the
            // bulletin is not what the reader pulled for. The result arrives through the
            // store collector below, like every other bulletin. Battery saver postpones
            // the one nobody asked for, the same gate `fetch` uses — but never a pull,
            // and never a page that has no bulletin at all yet.
            suspend fun refreshWarnings(userAsked: Boolean) {
                val ask = fetchWarnings ?: return
                if (!userAsked && bulletin != null && powerSave.isOn()) return
                runCatching { ask(userAsked) }
            }

            // The radar (27 dic 2026), only while the page is watched and under the fetches' own rule on
            // battery saver. It is asked at every tick and answers from memory until its pace is up.
            // On its own, and one at a time: a slow answer must not hold the minute tick.
            var looking: Job? = null
            fun refreshRadar(userAsked: Boolean, insist: Boolean = false) {
                val ask = radarAt ?: return
                if (RadarSource.mosaicOf(city) == null) return
                // One at a time, and a reader's tap waits its turn: the look under way may be of the near rows alone.
                val before = looking?.takeIf { it.isActive }
                if (before != null && !insist) return
                val saving = !userAsked && powerSave.isOn()
                looking = launch {
                    if (insist) push { radarAsking = true }
                    before?.join()
                    // Under battery saver nothing is asked, and an image still good is read: the page's own or the job's,
                    // which is the one the cards say. Without one the page says why.
                    val seen = if (saving) {
                        val last = runCatching { radarLast?.invoke(city) }.getOrNull()
                        RadarNow.newest(clock.instant(), radar, last) ?: RadarLook.Paused
                    } else {
                        val whole = speaksOfRain || radarPage.value == city.cacheKey
                        runCatching { ask(city, clock.instant(), whole, insist) }.getOrDefault(RadarLook.NoAnswer)
                    }
                    if (seen != null) radarLooks[city.cacheKey] = seen
                    val height = heightOf(seen, highestRainM)
                    if (seen != radar || insist) push {
                        radar = seen
                        highestRainM = height
                        radarAsking = false
                    }
                }
            }

            // The cached report goes out FIRST (Fase 3b). The revisions need a Room
            // query and a dozen JSON decodes, and they feed a section far down the
            // page: waiting for them held the whole screen on its skeleton for work
            // nothing visible was waiting on.
            push()
            refreshHistory()
            push()
            // The bulletin follows the store: the step writes it, this re-reads it. The
            // day it is read against is the ISSUER's, and the minute tick above
            // re-evaluates it, so a page left open over midnight stops showing
            // yesterday's grades.
            warnings?.let { reader ->
                launch {
                    reader.bulletin.collect { stored: StoredBulletin? ->
                        if (!zoneResolved) {
                            zone = runCatching { reader.zoneOf(city) }.getOrNull()
                            zoneResolved = true
                        }
                        push {
                            bulletin = stored
                            warningState = reader.state(zone, stored, reader.today())
                        }
                    }
                }
            }
            awareness?.let { reader ->
                launch {
                    reader.feed.collect { feed ->
                        if (feed != null && !regionResolved) {
                            region = runCatching { reader.regionOf(city) }.getOrNull()
                            regionResolved = true
                        }
                        push {
                            awarenessFeed = feed
                            placeAwareness = reader.state(region, feed, clock.instant())
                        }
                    }
                }
            }
            usReadings?.takeIf { UsAlertEngine.covers(city) }?.let { readings ->
                launch {
                    readings.map { it[city.cacheKey] }.distinctUntilChanged().collect { push { usReading = it } }
                }
            }
            // The reader's rules (15 ott 2026): a row of the day for each one that is on.
            // Re-read when the rules move. The master switch over them all, which emptied
            // the list, went with 15.6 (28 Oct 2026): a rule's own switch is the whole of it.
            ruleStore?.let { store ->
                launch {
                    store.rules
                        .map { all -> all.filter { it.enabled } }
                        .distinctUntilChanged()
                        .collect { push { rules = it } }
                }
            }
            if (isGps) {
                launch {
                    cityStore.locationSettings
                        .map { settings -> settings.arrival?.let { GpsArrival.distanceKm(city, it) } }
                        .distinctUntilChanged()
                        .collect { push { elsewhereKm = it } }
                }
            }
            launch { fetch(userAsked = false) }
            refreshRadar(userAsked = false)
            // The radar's own page, opened (or found open on the way back to the app) and asked again by hand. A tap is an ask:
            // battery saver does not postpone it.
            launch { radarPage.collect { if (it == city.cacheKey) refreshRadar(userAsked = true, insist = true) } }
            launch { radarAgain.collect { if (it == city.cacheKey) refreshRadar(userAsked = true, insist = true) } }
            // When the page last asked for the official documents: the tick asks again every
            // ten minutes while the page stays open (20.6), because MeteoAlarm's terms ask
            // for the levels on screen to be at most that far behind the site. The steps'
            // own paces decide whether the network is touched.
            var warningsAskedAt = clock.instant()
            launch { refreshWarnings(userAsked = false) }
            launch {
                refreshRequests.filter { it == city.cacheKey }.collect {
                    refreshRadar(userAsked = true)
                    fetch(userAsked = true)
                    refreshWarnings(userAsked = true)
                }
            }
            // The minute tick: the stated age, the staleness verdict and the recency
            // trim all move with the clock even when no new data does.
            //
            // And past the provider's own resolution the DATA moves too (device, 6 set
            // 2026). A page left open does not freeze at the fetch that opened it:
            // once the report is older than the fifteen minutes Open-Meteo publishes
            // on, the next tick re-reads it. Silent, like every automatic fetch, and
            // free when the page is not on screen — this whole flow is cancelled five
            // seconds after the reader leaves it.
            //
            // A failed fetch leaves the report exactly that old, so the tick used to ask
            // again every minute for as long as an outage lasted (19 ott 2026). It now
            // waits what [RefreshBackoff] says: a minute, then two, four, eight, then the
            // provider's own quarter of an hour. A pull never waits.
            launch {
                while (true) {
                    delay(60_000)
                    val now = clock.instant()
                    val old = report?.let { !WeatherFreshness.isFresh(it.systemInfo.lastSync, now) } == true
                    if (elsewhereKm != null) {
                        // The reader is elsewhere: what the tick asks for is the weather of
                        // where they are, on the same backoff, and once it lands the page
                        // moves there and this flow is let go (20 ott 2026). Refreshing the
                        // place they left would spend the request on the lesser answer.
                        if (backoff.isDue(now) && !powerSave.isOn()) {
                            backoff.attempting(now)
                            if (arrival.retry()) backoff.succeeded() else backoff.failed()
                        }
                    } else if (old && backoff.isDue(now)) {
                        fetch(userAsked = false)
                    }
                    refreshRadar(userAsked = false)
                    if (!WeatherFreshness.isFresh(warningsAskedAt, now, AwarenessFetchPolicy.OnScreen)) {
                        warningsAskedAt = now
                        refreshWarnings(userAsked = false)
                    }
                    push {
                        // The bulletin ages with the clock the way the report does: past
                        // midnight yesterday's "tomorrow" is today and the day after it is
                        // gone, and neither costs a byte to re-decide.
                        warnings?.let { reader ->
                            // The document in hand, not a fresh read: the collector above
                            // holds it, and a tick that hit the disk once a minute for a
                            // value that changes once a day is the cost this app does not pay.
                            warningState = reader.state(zone, bulletin, reader.today())
                        }
                        // A window of the awareness ends at its own hour, with no fetch to say so.
                        awareness?.let { placeAwareness = it.state(region, awarenessFeed, now) }
                    }
                }
            }
            awaitClose { }
        }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                TodayViewModel(
                    repository = ServiceLocator.weatherRepository(app),
                    cityStore = ServiceLocator.cityStore(app),
                    settingsStore = ServiceLocator.settingsStore(app),
                    workspaceStore = ServiceLocator.workspaceStore(app),
                    locationProvider = ServiceLocator.locationProvider(app),
                    warnings = ServiceLocator.warningReader(app),
                    fetchWarnings = { force -> WarningRefresh.run(app, force) },
                    awareness = ServiceLocator.awarenessReader(app),
                    usReadings = ServiceLocator.usAlertStore(app).readings,
                    radarAt = { city, now, whole, insist -> RadarRefresh.look(app, city, now, whole, insist) },
                    radarLast = { city -> ServiceLocator.radarSource(app).last(city) },
                    radarHourOf = { city, hour -> ServiceLocator.radarSource(app).hour(city, hour) },
                    radarHeight = { area -> RadarGround.highestRain(app, area) },
                    powerSave = PowerSaveState.of(app),
                    ruleStore = ServiceLocator.ruleStore(app),
                    gpsRefix = ServiceLocator.gpsRefix(app)
                )
            }
        }
    }
}
