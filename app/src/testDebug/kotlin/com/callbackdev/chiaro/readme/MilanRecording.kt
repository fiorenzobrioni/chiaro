package com.callbackdev.chiaro.readme

import android.content.Context
import com.callbackdev.chiaro.R
import com.callbackdev.chiaro.data.AppSettings
import com.callbackdev.chiaro.data.SkySubscription
import com.callbackdev.chiaro.data.mapper.WeatherReportMapper
import com.callbackdev.chiaro.data.radar.RadarSource
import com.callbackdev.chiaro.data.remote.dto.AirQualityResponseDto
import com.callbackdev.chiaro.data.remote.dto.ForecastResponseDto
import com.callbackdev.chiaro.data.remote.dto.GeocodingResponseDto
import com.callbackdev.chiaro.data.remote.dto.WitnessResponseDto
import com.callbackdev.chiaro.data.warnings.CapParser
import com.callbackdev.chiaro.data.warnings.DpcBulletinSource
import com.callbackdev.chiaro.data.warnings.PlaceWarningState
import com.callbackdev.chiaro.data.warnings.WarningZoneAssets
import com.callbackdev.chiaro.domain.RadarLook
import com.callbackdev.chiaro.domain.model.CacheStatus
import com.callbackdev.chiaro.domain.model.City
import com.callbackdev.chiaro.domain.model.Coordinates
import com.callbackdev.chiaro.domain.model.WeatherReport
import com.callbackdev.chiaro.domain.placeZone
import com.callbackdev.chiaro.domain.sky.SkyJobCatalog
import com.callbackdev.chiaro.domain.warnings.DpcBulletinReader
import com.callbackdev.chiaro.domain.warnings.OfficialWarningEngine
import com.callbackdev.chiaro.domain.warnings.WarningLevel
import com.callbackdev.chiaro.domain.rules.MaxRules
import com.callbackdev.chiaro.domain.rules.NotificationRule
import com.callbackdev.chiaro.ui.alerts.AlertsUiState
import com.callbackdev.chiaro.ui.alerts.RuleCardModel
import com.callbackdev.chiaro.ui.alerts.RuleText
import com.callbackdev.chiaro.ui.alerts.ruleReading
import com.callbackdev.chiaro.domain.WeatherNow
import com.callbackdev.chiaro.ui.sky.SkyStateBuilder
import com.callbackdev.chiaro.ui.sky.SkyUiState
import com.callbackdev.chiaro.ui.today.RadarGround
import com.callbackdev.chiaro.ui.today.TodayStateBuilder
import com.callbackdev.chiaro.ui.today.TodayUiState
import com.callbackdev.chiaro.widget.WidgetData
import com.callbackdev.chiaro.widget.WidgetKind
import com.callbackdev.chiaro.widget.WidgetLook
import com.callbackdev.chiaro.widget.WidgetModel
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody

/**
 * Milan as Open-Meteo and the Protezione Civile served it, recorded by
 * `tools/record_readme_data.py` into `src/test/resources/` under [folder]: the README's
 * pictures are drawn from real responses put through the app's own pipeline (the DTOs, the
 * mapper, the state builders), never from numbers made up to look good.
 *
 * The screens are drawn five minutes after the recording, as somebody opening the app
 * just after its refresh would see them. The settings are a fresh install's: the
 * pictures show the app a new reader gets, and follow its defaults when they change.
 *
 * More than one since 15 dic 2026 (the committente; `PLANNING.md`, «Le immagini del README:
 * il giorno si sceglie, i dati no»): [MilanRecording] is the one nearly every picture and
 * some thirty tests read, and a **scene** is one more recording, of another moment, for the
 * picture that needs that moment ([MilanGoldenHour]). The day and the hour of a recording
 * are chosen for what they show; what the provider answered is never touched.
 */
internal open class Recording(private val folder: String) {

    private val json = Json { ignoreUnknownKeys = true }

    private fun text(name: String): String =
        checkNotNull(javaClass.getResource("/$folder/$name")) {
            "src/test/resources/$folder/$name is missing: run tools/record_readme_data.py" +
                (if (folder == MainFolder) "" else " --scene ${folder.substringAfterLast('/')}")
        }.readText()

    /**
     * The other models' columns, recorded beside the forecast since 18.4 (23 nov 2026): the
     * fog's votes and the sky's mean (`ModelMean`), as a phone gets them. Null in a recording
     * from before, and the screens are then one model's, as a phone whose witnesses failed.
     */
    private val witnesses: WitnessResponseDto? =
        javaClass.getResource("/$folder/witnesses.json")?.readText()
            ?.let { json.decodeFromString(WitnessResponseDto.serializer(), it) }

    val fetchedAt: Instant = Instant.parse(
        json.parseToJsonElement(text("recording.json")).jsonObject.getValue("fetchedAt").jsonPrimitive.content
    )

    /** The moment every screen is drawn at. */
    val now: Instant = fetchedAt.plus(Duration.ofMinutes(5))

    /**
     * The Protezione Civile's radar at the place, in a recording that has its image ([RainScene], 27 dic 2026): the
     * whole file as it was served, handed to the app's own reader by the pieces it asks for. Null in the others,
     * whose moment had none recorded, and the pages are then drawn as before the first look.
     */
    private val radar: RadarLook? by lazy {
        val image = javaClass.getResource("/$folder/radar.tif")?.readBytes() ?: return@lazy null
        val at = Instant.parse(json.parseToJsonElement(text("recording.json")).jsonObject.getValue("radarAt").jsonPrimitive.content)
        val served = Interceptor { chain ->
            val request = chain.request()
            val range = request.header("Range")?.removePrefix("bytes=")?.split("-")
            val body = when {
                range != null -> image.copyOfRange(range[0].toInt(), range[1].toIntOrNull()?.plus(1) ?: image.size)
                "findLast" in request.url.encodedPath -> """{"lastProducts":[{"time":${at.toEpochMilli()}}]}""".toByteArray()
                else -> """{"url":"https://images.test/sri.tif"}""".toByteArray()
            }
            Response.Builder().request(request).protocol(Protocol.HTTP_1_1).message("-")
                .code(if (range != null) 206 else 200).body(body.toResponseBody()).build()
        }
        val source = RadarSource(OkHttpClient.Builder().addInterceptor(served).build())
        runBlocking { source.at(city, now, withArea = true, whole = true) }
    }

    val settings = AppSettings()

    /** The geocoder's first answer, mapped as `WeatherRepository` maps a search result. */
    val city: City = json.decodeFromString(GeocodingResponseDto.serializer(), text("geocoding.json"))
        .results.first()
        .let { place ->
            City(
                id = place.id,
                name = place.name,
                region = place.admin1,
                country = place.country ?: place.countryCode,
                coordinates = Coordinates(place.latitude, place.longitude),
                timezone = place.timezone,
                countryCode = place.countryCode,
                admin3 = place.admin3
            )
        }

    private val air = json.decodeFromString(AirQualityResponseDto.serializer(), text("air-quality.json"))

    val report: WeatherReport = WeatherReportMapper.map(
        city = city,
        forecast = json.decodeFromString(ForecastResponseDto.serializer(), text("forecast.json")),
        airQuality = air.current,
        pollenHours = air.hourly,
        fetchedAt = fetchedAt,
        cacheStatus = CacheStatus.MISS,
        witnesses = witnesses
    )

    /** The bulletin for Milan's zone, as `OfficialWarningReader.state` answers it. */
    fun warnings(context: Context): PlaceWarningState {
        val zone = WarningZoneAssets.load(context).locate(city.coordinates, city.admin3)
            ?: return PlaceWarningState.Unavailable
        val bulletin = DpcBulletinReader.toBulletin(CapParser.parse(text("bulletin.xml").byteInputStream()))
        val today = LocalDate.ofInstant(now, DpcBulletinSource.ZONE)
        return OfficialWarningEngine.forPlace(bulletin, zone, today)
            ?.let { PlaceWarningState.Current(it) }
            ?: PlaceWarningState.Stale(zone, bulletin.issuedAt)
    }

    fun today(
        context: Context,
        at: Instant = now,
        rules: List<NotificationRule> = yourRules(context)
    ): TodayUiState.Content {
        val graded = (warnings(context) as? PlaceWarningState.Current)?.warnings
            ?.takeIf { it.maxLevel != WarningLevel.NONE }
        val state = TodayStateBuilder.build(
            city = city,
            report = report,
            now = at,
            updateFrequencyMin = settings.updateFrequencyMin,
            userRefreshing = false,
            error = null,
            warnings = graded,
            // The same two rules the Alerts picture shows: a reader who made them sees them on
            // the day they hold.
            rules = rules,
            radar = radar,
            highestRainM = (radar as? RadarLook.Seen)?.area?.let { runBlocking { RadarGround.highestRain(context, it) } }
        )
        return checkNotNull(state as? TodayUiState.Content) {
            "the recording no longer covers its own moment: re-run tools/record_readme_data.py"
        }
    }

    /** A fresh install's subscriptions: the catalog's defaults, as the store seeds them. */
    private val subscriptions = SkyJobCatalog.defaults.map { SkySubscription(it.id) }

    fun sky(): SkyUiState.Content = SkyStateBuilder.build(
        city = city,
        report = report,
        subscriptions = subscriptions,
        settings = settings,
        now = now
    )

    /**
     * What a widget of [kind] knows, as `WidgetData.load` builds it: Today's own state
     * over the report, the moments judged by `WidgetData.momentsFor`, and the look a
     * newly placed widget of that kind wears.
     */
    fun widget(context: Context, kind: WidgetKind, at: Instant = now): WidgetModel {
        val zone = placeZone(report, city)
        return WidgetModel(
            settings = settings,
            look = WidgetLook.defaultsFor(kind),
            city = city,
            fromGps = false,
            content = today(context, at),
            moments = WidgetData.momentsFor(
                jobs = subscriptions.mapNotNull { SkyJobCatalog.byId(it.jobId) },
                city = city,
                zone = zone,
                now = at,
                report = report,
                settings = settings
            ),
            zone = zone,
            warning = (warnings(context) as? PlaceWarningState.Current)?.warnings
                ?.takeIf { it.maxLevel != WarningLevel.NONE },
            warningTomorrow = WidgetData.warningTomorrow(
                (warnings(context) as? PlaceWarningState.Current)?.warnings, at, zone
            ),
            tonight = SkyStateBuilder.build(city, report, subscriptions, settings, at).tonight
        )
    }

    /**
     * Two rules a reader makes with two taps: the Bike and the Run ideas, created exactly
     * as `AlertsViewModel.addFromTemplate` creates them (the idea's name and message, its
     * conditions and hours, switched on). The app's own words, so the picture puts no sentence in a
     * reader's mouth; never fired yet, because nothing has run. Named by their titles, since
     * an idea added among them (15.9) moves the others' places in the list.
     */
    fun yourRules(context: Context): List<NotificationRule> =
        listOf(R.string.tpl_bike_title, R.string.tpl_run_title)
            .map { title -> RuleText.templates.single { it.titleRes == title } }
            .mapIndexed { index, template ->
                NotificationRule(
                    id = index + 1L,
                    name = context.getString(template.nameRes),
                    conditions = template.conditions,
                    message = context.getString(template.messageRes),
                    window = template.window
                )
            }

    fun alerts(context: Context, rules: List<NotificationRule> = emptyList()): AlertsUiState.Content = AlertsUiState.Content(
        placeName = city.name,
        notifications = settings.notifications,
        // Each rule read against the recording at its own moment, as the screen reads it.
        rules = rules.map { rule ->
            val zone = placeZone(report, city)
            // On the report prepared for now, as the page reads it since 15.1: five minutes
            // after the fetch that is the recording itself, so the preparation changes nothing.
            val read = checkNotNull(WeatherNow.prepare(report, now))
            RuleCardModel(
                rule, lastFired = null,
                now = ruleReading(rule, read, zone, now.atZone(zone).toLocalDateTime(), settings.units, context)
            )
        },
        lastSync = report.systemInfo.lastSync,
        canAdd = rules.size < MaxRules,
        units = settings.units,
        zone = placeZone(report, city),
        warnings = warnings(context)
    )
}

/** The folder of the recording nearly everything reads; a scene's is a folder inside it. */
private const val MainFolder = "readme"

/**
 * The recording nearly every picture is drawn from, and the Milan some thirty tests of the
 * app read: a morning, because the morning summary's picture is the alert the engine finds
 * at the recording's own moment, inside the summary's window (6 to 12).
 */
internal object MilanRecording : Recording(MainFolder) {

    /**
     * The night the README's night picture is drawn at (20 ott 2026; the recording of 23 nov
     * 2026, Fase 18.4): the recording's own evening, 19:00 of the day it was fetched, the first
     * full hour of full night (the sun at −23°). Chosen on the recording, not for looks: it is
     * also the night's most open hour (48% of cloud, the others 81 to 100%), the moon a day
     * from full stands low in the east, and the stars are the few the cloud and the moon leave.
     * The forecast is the morning run's, so by then the page honestly wears its «updated 9
     * hours ago» chip; the picture stops above it, see [ReadmeScreenshots.todayNight].
     */
    val night: Instant = Instant.parse("2026-11-23T18:00:00Z")
}

/**
 * The scene of the golden hour (15 dic 2026): Milan recorded again in the last hour of a
 * clear day's sun, for the one picture that is of that hour, the open foldable. Until then
 * the foldable was the morning's page drawn wider, the same sky as the picture beside it;
 * a later hour drawn from the morning's recording would have carried its «Updated 6 hours
 * ago», which is the recording's age and not the app's.
 */
internal object MilanGoldenHour : Recording("$MainFolder/golden")

/**
 * The scene of the rain (the committente, 27 dic 2026): the one recording that is not Milan's, because the radar's
 * picture needs rain around the place and that day it rained elsewhere. The forecast and the radar's image are of
 * the same moment, and the README names the city.
 */
internal object RainScene : Recording("$MainFolder/rain")
