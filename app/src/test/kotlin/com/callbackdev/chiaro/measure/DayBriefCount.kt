package com.callbackdev.chiaro.measure

import com.callbackdev.chiaro.data.mapper.WeatherReportMapper
import com.callbackdev.chiaro.data.remote.dto.AirQualityCurrentDto
import com.callbackdev.chiaro.data.remote.dto.AirQualityHourlyDto
import com.callbackdev.chiaro.data.remote.dto.CurrentDto
import com.callbackdev.chiaro.data.remote.dto.DailyDto
import com.callbackdev.chiaro.data.remote.dto.ForecastResponseDto
import com.callbackdev.chiaro.data.remote.dto.HourlyDto
import com.callbackdev.chiaro.data.remote.dto.WitnessResponseDto
import com.callbackdev.chiaro.domain.AlertEngine
import com.callbackdev.chiaro.domain.DayAmounts
import com.callbackdev.chiaro.domain.MorningFrost
import com.callbackdev.chiaro.domain.PossibleStorm
import com.callbackdev.chiaro.domain.model.CacheStatus
import com.callbackdev.chiaro.domain.model.City
import com.callbackdev.chiaro.domain.model.Coordinates
import com.callbackdev.chiaro.notifications.EveningDetails
import com.callbackdev.chiaro.ui.today.DetailKind
import com.callbackdev.chiaro.ui.today.Headline
import com.callbackdev.chiaro.ui.today.HeadlineEngine
import com.callbackdev.chiaro.ui.today.OpenDaySentence
import com.callbackdev.chiaro.ui.today.TimelineKind
import com.callbackdev.chiaro.ui.today.TodayStateBuilder
import com.callbackdev.chiaro.ui.today.TodayUiState
import com.callbackdev.chiaro.ui.today.WeatherText
import com.callbackdev.chiaro.ui.today.notableDetail
import java.io.File
import java.io.OutputStreamWriter
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.descriptors.buildClassSerialDescriptor
import kotlinx.serialization.encoding.CompositeDecoder
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.decodeFromStream
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import org.junit.Assume.assumeTrue
import org.junit.Test

/**
 * The count of «La giornata» (PLANNING, Fase 21, «21.1 — Il conto e la misura»): the app's own
 * pipeline run on past days, as a phone would have shown them. Not a check of the app: a
 * measurement, opt-in like the README's pictures, and skipped by every ordinary run.
 *
 * For each airport and day of `tools/measurements/daybrief-*.json.gz` (written by
 * `tools/measure_day_brief.py`: the app's forecast, witnesses and air requests, from Open-Meteo's
 * archive), at 07:00, 13:00 and 19:00 on the place's clock: the response cut to what a fetch at
 * that moment holds (from the place's midnight, the week after it), with an empty `current`
 * block, which the mapper replaces with the forecast for the moment as it does a block with a
 * hole in it ([com.callbackdev.chiaro.domain.CurrentEstimate]); the air of that hour and the
 * pollen of that day; then [WeatherReportMapper.map] and [TodayStateBuilder.build], without the
 * quarters (the archive has none), the warnings or the levels (it has neither).
 *
 * From the page it writes, one line per moment, to `tools/measurements/daybrief-count.json.gz`:
 * the rung of the hero's sentence; the day's facts above the bars of the phase's rule 3, each
 * with whether the hero or «Il resto della giornata» already says it (rule 2); the amounts that
 * are no row of the list but light the details' tile; today's sentence of the day's shape
 * ([OpenDaySentence], on the hours left) against the row's icon. `tools/analyze_day_brief.py`
 * makes the tables.
 *
 *     CHIARO_DAY_BRIEF_COUNT=1 ./gradlew :app:testDebugUnitTest --tests "*DayBriefCount" --rerun
 *
 * (plus the mirror init script in the sandbox).
 */
class DayBriefCount {

    @Test
    fun count() {
        assumeTrue("Run with CHIARO_DAY_BRIEF_COUNT=1", System.getenv("CHIARO_DAY_BRIEF_COUNT") != null)
        val dir = listOf(File("tools/measurements"), File("../tools/measurements")).first { it.isDirectory }
        val inputs = dir.listFiles { f -> f.name.matches(Regex("daybrief-\\d{4}-\\d{2}-\\d{2}-\\d{4}-\\d{2}-\\d{2}\\.json\\.gz")) }
            .orEmpty().sortedBy { it.name }
        check(inputs.isNotEmpty()) { "no daybrief-*.json.gz in $dir: run tools/measure_day_brief.py" }
        val out = File(dir, "daybrief-count.json.gz")
        var lines = 0
        var failed = 0
        OutputStreamWriter(GZIPOutputStream(out.outputStream()), Charsets.UTF_8).use { writer ->
            for (input in inputs) {
                readArchive(input) { period, station ->
                    for (record in countStation(period, station)) {
                        writer.write(record.toString())
                        writer.write("\n")
                        lines++
                        if (record.containsKey("error")) failed++
                    }
                }
            }
        }
        println("DayBriefCount: $lines moments, $failed not built, in $out")
    }

    // ------------------------------------------------------------------ the archive, one station at a time

    @Serializable
    private data class StoredForecast(
        val latitude: Double,
        val longitude: Double,
        val timezone: String,
        @SerialName("utc_offset_seconds") val utcOffsetSeconds: Int? = null,
        val elevation: Double? = null,
        val hourly: HourlyDto,
        val daily: DailyDto
    )

    @Serializable
    private data class StoredAir(
        @SerialName("utc_offset_seconds") val utcOffsetSeconds: Int? = null,
        val hourly: JsonObject
    )

    @Serializable
    private data class Station(
        val icao: String,
        val name: String,
        val lat: Double,
        val lon: Double,
        val country: String,
        val forecast: StoredForecast,
        val witnesses: WitnessResponseDto? = null,
        val air: StoredAir? = null
    )

    private val json = Json { ignoreUnknownKeys = true }

    /**
     * The file's stations handed to [each] as they are decoded, so a summer of 39 airports is
     * never in memory at once; the other keys of the file are skipped.
     */
    @OptIn(ExperimentalSerializationApi::class)
    private fun readArchive(file: File, each: (period: String, station: Station) -> Unit) {
        val stations = ListSerializer(Station.serializer())
        // A list that is handed on station by station instead of being built.
        fun eachStation(period: String) = object : KSerializer<Unit> {
            override val descriptor: SerialDescriptor = stations.descriptor

            override fun deserialize(decoder: Decoder) {
                val list = decoder.beginStructure(descriptor)
                while (true) {
                    val i = list.decodeElementIndex(descriptor)
                    if (i == CompositeDecoder.DECODE_DONE) break
                    each(period, list.decodeSerializableElement(descriptor, i, Station.serializer()))
                }
                list.endStructure(descriptor)
            }

            override fun serialize(encoder: Encoder, value: Unit) = error("read only")
        }
        val reader = object : KSerializer<Unit> {
            override val descriptor: SerialDescriptor = buildClassSerialDescriptor("DayBriefArchive") {
                element("period", String.serializer().descriptor)
                element("stations", stations.descriptor)
            }

            override fun deserialize(decoder: Decoder) {
                val top = decoder.beginStructure(descriptor)
                var period = "?"
                while (true) {
                    when (val index = top.decodeElementIndex(descriptor)) {
                        CompositeDecoder.DECODE_DONE -> break
                        0 -> period = top.decodeStringElement(descriptor, 0)
                        1 -> top.decodeSerializableElement(descriptor, 1, eachStation(period))
                        else -> error("unexpected element $index")
                    }
                }
                top.endStructure(descriptor)
            }

            override fun serialize(encoder: Encoder, value: Unit) = error("read only")
        }
        GZIPInputStream(file.inputStream().buffered()).use { json.decodeFromStream(reader, it) }
    }

    // ------------------------------------------------------------------ one station

    private val label = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")

    private fun countStation(period: String, st: Station): List<JsonObject> {
        val f = st.forecast
        val zone = ZoneId.of(f.timezone)
        val offset = ZoneOffset.ofTotalSeconds(f.utcOffsetSeconds ?: 0)
        fun labelOf(at: Instant): String = LocalDateTime.ofInstant(at, offset).format(label)

        val hourlyJson = json.encodeToJsonElement(HourlyDto.serializer(), f.hourly).jsonObject
        val dailyJson = json.encodeToJsonElement(DailyDto.serializer(), f.daily).jsonObject
        val hourIndex = f.hourly.time.withIndex().associate { (i, t) -> t to i }
        val dayIndex = f.daily.time.withIndex().associate { (i, t) -> t to i }
        val witnessTimes = st.witnesses?.time?.withIndex()?.associate { (i, t) -> t to i }.orEmpty()
        val airOffset = ZoneOffset.ofTotalSeconds(st.air?.utcOffsetSeconds ?: f.utcOffsetSeconds ?: 0)
        val airHourly = st.air?.hourly
        val airTimes = (airHourly?.get("time") as? JsonArray)?.map { (it as JsonPrimitive).content }.orEmpty()
        val airIndex = airTimes.withIndex().associate { (i, t) -> t to i }
        val city = City(
            id = st.icao.hashCode().toLong(),
            name = st.name,
            region = null,
            country = st.country,
            coordinates = Coordinates(st.lat, st.lon),
            timezone = f.timezone,
            countryCode = st.country
        )

        // The days of the period proper: the file holds one before (yesterday's high) and seven
        // after (the last day's week).
        val first = LocalDate.parse(f.daily.time.first()).plusDays(1)
        val last = LocalDate.parse(f.daily.time.last()).minusDays(7)
        val out = mutableListOf<JsonObject>()
        var date = first
        while (!date.isAfter(last)) {
            val midnight = date.atStartOfDay(zone).toInstant()
            val from = hourIndex[labelOf(midnight)]?.let { (it - 2).coerceAtLeast(0) }
            val providerDay = LocalDateTime.ofInstant(midnight.plusSeconds(3 * 3600), offset).toLocalDate()
            val dayFrom = dayIndex[providerDay.toString()]
            if (from == null || dayFrom == null) {
                for (hour in HOURS) out += failure(st, period, date, hour, "the archive does not reach this day")
                date = date.plusDays(1)
                continue
            }
            val until = (from + 8 * 24 + 2).coerceAtMost(f.hourly.time.size)
            val hourly = json.decodeFromJsonElement(HourlyDto.serializer(), slice(hourlyJson, from, until))
            val daily = json.decodeFromJsonElement(
                DailyDto.serializer(), slice(dailyJson, dayFrom, (dayFrom + 8).coerceAtMost(f.daily.time.size))
            )
            val witnesses = st.witnesses?.let { w ->
                val a = witnessTimes[f.hourly.time[from]]
                val b = witnessTimes[f.hourly.time[until - 1]]
                if (a == null || b == null) null else w.copy(hourly = slice(w.hourly, a, b + 1))
            }
            val yesterdayHigh = dayIndex[providerDay.minusDays(1).toString()]
                ?.let { f.daily.temperatureMaxC.getOrNull(it) }

            for (hour in HOURS) {
                val now = date.atTime(hour, 0).atZone(zone).toInstant()
                out += try {
                    val forecast = ForecastResponseDto(
                        latitude = f.latitude,
                        longitude = f.longitude,
                        timezone = f.timezone,
                        utcOffsetSeconds = f.utcOffsetSeconds,
                        elevation = f.elevation,
                        // Empty: the mapper stands the forecast for this moment in its place.
                        current = CurrentDto(time = labelOf(now)),
                        hourly = hourly,
                        daily = daily
                    )
                    val airLabel = LocalDateTime.ofInstant(now, airOffset).format(label)
                    val air = airIndex[airLabel]?.let { i ->
                        AirQualityCurrentDto(
                            time = airLabel,
                            usAqi = intAt(airHourly, "us_aqi", i),
                            europeanAqi = intAt(airHourly, "european_aqi", i)
                        )
                    }
                    val pollen = airHourly?.let { pollenOf(it, airTimes, airLabel.substring(0, 10)) }
                    val report = WeatherReportMapper.map(
                        city = city,
                        forecast = forecast,
                        airQuality = air,
                        fetchedAt = now,
                        cacheStatus = CacheStatus.MISS,
                        witnesses = witnesses,
                        pollenHours = pollen
                    )
                    val content = TodayStateBuilder.build(
                        city = city,
                        report = report,
                        now = now,
                        updateFrequencyMin = 60,
                        userRefreshing = false,
                        error = null,
                        yesterdayHighC = yesterdayHigh,
                        readQuarters = false
                    ) as? TodayUiState.Content
                    content?.let { moment(st, period, date, hour, it) }
                        ?: failure(st, period, date, hour, "no page")
                } catch (e: Exception) {
                    failure(st, period, date, hour, "${e.javaClass.simpleName}: ${e.message}")
                }
            }
            date = date.plusDays(1)
        }
        return out
    }

    private fun slice(block: JsonObject, from: Int, until: Int): JsonObject =
        JsonObject(block.mapValues { (_, v) -> if (v is JsonArray) JsonArray(v.subList(from, until.coerceAtMost(v.size))) else v })

    private fun intAt(block: JsonObject?, name: String, i: Int): Int? =
        ((block?.get(name) as? JsonArray)?.getOrNull(i) as? JsonPrimitive)?.content?.toDoubleOrNull()?.toInt()

    /** The pollen of the day [day] (the provider's), as the app asks for it: one day of hours. */
    private fun pollenOf(block: JsonObject, times: List<String>, day: String): AirQualityHourlyDto? {
        val rows = times.indices.filter { times[it].startsWith(day) }
        if (rows.isEmpty()) return null
        fun col(name: String): List<Double?> =
            (block[name] as? JsonArray)?.let { a -> rows.map { (a.getOrNull(it) as? JsonPrimitive)?.content?.toDoubleOrNull() } }
                .orEmpty()
        return AirQualityHourlyDto(
            time = rows.map { times[it] },
            grassPollen = col("grass_pollen"),
            birchPollen = col("birch_pollen"),
            alderPollen = col("alder_pollen"),
            olivePollen = col("olive_pollen"),
            ragweedPollen = col("ragweed_pollen"),
            mugwortPollen = col("mugwort_pollen")
        )
    }

    // ------------------------------------------------------------------ one moment

    /** The day's facts of the phase's rule 3, in `notableDetail`'s order; the amounts apart. */
    private enum class Fact { RAIN_WINDOW, RAIN_MAYBE, STORM, WIND, AIR, UV, POLLEN, HEAT, FROST }

    private enum class Amount { SNOW, RAIN }

    private fun moment(st: Station, period: String, date: LocalDate, hour: Int, content: TodayUiState.Content): JsonObject {
        val report = content.report
        val now = content.now
        val today = now.toLocalDate()
        val ahead = report.hourly.filter { !it.time.isBefore(now.withMinute(0)) }
        val todays = ahead.filter { it.time.toLocalDate() == today }
        val rest = content.week.firstOrNull { it.forecast.date == today }
        val day = report.daily.firstOrNull { it.date == today }

        // Rule 3: each fact over the bar the app already has, read on what is left of today.
        val window = EveningDetails.tomorrowRain(ahead, today)
        val maybe = if (window != null) null else EveningDetails.tomorrowRainPeak(ahead, today)
            ?.takeIf { it.pct >= HeadlineEngine.CLEAR_BELOW_PCT }
        val windShown = todays.maxOfOrNull { h ->
            val speed = h.windKph ?: 0.0
            val gust = h.gustKph ?: speed
            if (WeatherText.gustsMaterial(speed, gust)) gust else speed
        } ?: 0.0
        fun notable(
            windShownKph: Double = 0.0,
            dayGustKph: Double? = null,
            air: com.callbackdev.chiaro.domain.model.AirQuality? = null,
            uv: Int? = null,
            pollen: com.callbackdev.chiaro.domain.model.PollenLevel? = null
        ) = notableDetail(
            rainMm = null, snowCm = null, windShownKph = windShownKph, dayGustKph = dayGustKph, air = air,
            uvNow = uv, pollen = pollen, fog = false, dewPointC = -99.0
        )
        val facts = buildMap {
            put(Fact.RAIN_WINDOW, window != null)
            put(Fact.RAIN_MAYBE, maybe != null)
            put(Fact.STORM, day?.let { PossibleStorm.ahead(it, report.hourly, now) }.orEmpty().isNotEmpty())
            put(Fact.WIND, notable(windShownKph = windShown, dayGustKph = rest?.forecast?.gustMaxKph) == DetailKind.WIND)
            put(Fact.AIR, report.airQuality?.let { notable(air = it) == DetailKind.AIR } == true)
            put(Fact.UV, notable(uv = rest?.forecast?.uvIndexMax) == DetailKind.UV)
            put(Fact.POLLEN, report.pollen?.let { notable(pollen = WeatherText.pollenWorst(it)) == DetailKind.POLLEN } == true)
            put(Fact.HEAT, EveningDetails.heatPeak(ahead, today) != null)
            put(Fact.FROST, MorningFrost.ahead(report.hourly, now) != null)
        }
        val amounts = rest?.forecast?.let { f ->
            listOfNotNull(
                Amount.SNOW.takeIf {
                    notableDetail(null, f.snowCm, 0.0, null, null, null, null, false, -99.0,
                        snowBacking = DayAmounts.snow(f)) == DetailKind.SNOW
                },
                Amount.RAIN.takeIf {
                    notableDetail(f.rainMm, null, 0.0, null, null, null, null, false, -99.0,
                        rainBacking = DayAmounts.rain(f)) == DetailKind.RAIN
                }
            )
        }.orEmpty()

        // Rule 2: what the hero says, and what the rest of the day lists.
        val headline = content.headline
        val hero = saidBy(headline)
        val timeline = buildSet {
            if (content.timeline.any { it.kind == TimelineKind.RAIN_START || it.kind == TimelineKind.RAIN_STOP }) {
                add(Fact.RAIN_WINDOW)
                add(Fact.RAIN_MAYBE)
            }
        }

        // Today's sentence of the day's shape, on the hours left, against the row's icon.
        val sentence = rest?.let {
            OpenDaySentence.of(it.forecast.condition.wmoCode, it.hours, timed = true, storm = it.storm)
        }
        val says = when {
            sentence == null -> "none"
            sentence.sky.size >= 2 || sentence.storm != null ||
                sentence.falls.any { it.register != OpenDaySentence.Register.FULL || !it.allDay } -> "more"
            else -> "icon"
        }

        return buildJsonObject {
            put("icao", st.icao)
            put("period", period)
            put("date", date.toString())
            put("hour", hour)
            put("rung", rung(headline))
            putJsonArray("notable") { facts.filterValues { it }.keys.forEach { add(JsonPrimitive(it.name)) } }
            putJsonArray("hero") { hero.forEach { add(JsonPrimitive(it.name)) } }
            putJsonArray("timeline") { timeline.forEach { add(JsonPrimitive(it.name)) } }
            putJsonArray("amounts") { amounts.forEach { add(JsonPrimitive(it.name)) } }
            put("sentence", says)
            put("sky", sentence?.sky?.size ?: 0)
            putJsonArray("falls") {
                sentence?.falls?.forEach { add(JsonPrimitive("${it.register}${if (it.allDay) ":all" else ""}")) }
            }
            put("storm", sentence?.storm != null)
            put("icon", rest?.forecast?.condition?.wmoCode ?: -1)
            // What the data had: a fact whose input is missing cannot be over its bar.
            put("has_uv", todays.any { it.uvIndex != null })
            put("has_gust", todays.any { it.gustKph != null })
            put("has_feels", todays.any { it.feelsLikeC != null })
            put("has_cape", todays.any { it.capeJkg != null })
            put("has_air", report.airQuality != null)
            put("has_pollen", report.pollen != null)
            put("witnesses", report.systemInfo.cloudsFromModels)
            // The wind's two bars apart, all on the hours left: the strongest wind the tile would
            // show (the gust where it is material), the strongest mean wind, and the gust of
            // today's row, which [com.callbackdev.chiaro.domain.RestOfDay] reads from those hours.
            put("wind_shown", windShown)
            put("wind_speed", todays.maxOfOrNull { it.windKph ?: 0.0 } ?: 0.0)
            rest?.forecast?.gustMaxKph?.let { put("gust_left", it) }
        }
    }

    /**
     * What the hero's sentence already says of the day's facts (rule 2, the phase's «una tabella
     * sola, dal gradino ai fatti detti»): the notifier's `saysRain`, `saysHeat` and `saysStorm`,
     * and the rest of the ladder read the same way. A severe hour names its hazard; a
     * thunderstorm hour is the storm said, not the possibility of one.
     */
    private fun saidBy(headline: Headline?): Set<Fact> = when (headline) {
        is Headline.Severe -> when (headline.bucket) {
            AlertEngine.SevereBucket.WIND -> setOf(Fact.WIND)
            AlertEngine.SevereBucket.THUNDER -> setOf(Fact.STORM)
            else -> setOf(Fact.RAIN_WINDOW, Fact.RAIN_MAYBE)
        }
        is Headline.NextRain, is Headline.WetNow, is Headline.WetSoon, is Headline.WetMaybe ->
            setOf(Fact.RAIN_WINDOW, Fact.RAIN_MAYBE)
        is Headline.StormPossible -> setOf(Fact.STORM)
        is Headline.Heat -> setOf(Fact.HEAT)
        is Headline.Frost -> setOf(Fact.FROST)
        is Headline.Wind -> setOf(Fact.WIND)
        is Headline.Calm -> if (headline.warmth is Headline.Calm.Warmth.Frost) setOf(Fact.FROST) else emptySet()
        else -> emptySet()
    }

    private fun rung(headline: Headline?): String = when (headline) {
        null -> "none"
        is Headline.Severe -> "Severe:${headline.bucket}"
        is Headline.Calm -> "Calm:" + listOfNotNull(
            headline.dry?.javaClass?.simpleName?.let { "dry.$it" },
            headline.warmth?.javaClass?.simpleName?.let { "warmth.$it" }
        ).joinToString("+")
        else -> headline.javaClass.simpleName
    }

    private fun failure(st: Station, period: String, date: LocalDate, hour: Int, why: String) = buildJsonObject {
        put("icao", st.icao)
        put("period", period)
        put("date", date.toString())
        put("hour", hour)
        put("error", why)
    }

    private companion object {
        val HOURS = listOf(7, 13, 19)
    }
}
