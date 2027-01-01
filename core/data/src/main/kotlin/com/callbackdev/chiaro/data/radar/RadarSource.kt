package com.callbackdev.chiaro.data.radar

import com.callbackdev.chiaro.domain.RadarAbsence
import com.callbackdev.chiaro.domain.RadarArea
import com.callbackdev.chiaro.domain.RadarHour
import com.callbackdev.chiaro.domain.RadarLook
import com.callbackdev.chiaro.domain.RadarMosaic
import com.callbackdev.chiaro.domain.RadarNow
import com.callbackdev.chiaro.domain.RadarRoad
import com.callbackdev.chiaro.domain.RadarSight
import com.callbackdev.chiaro.domain.model.City
import java.io.File
import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

/**
 * The last image of the Protezione Civile's radar at a place (27 dic 2026): the platform's public API
 * (dpc-radar.readthedocs.io, «REST API», written «for third-party applications» too), its product SRI,
 * the rain at the ground in mm/h, one image every five minutes, CC BY-SA 4.0, the source «Radar-DPC».
 *
 * **When it does not answer**, or its last image is too old to be used, the same image is read from the files of the platform's own site
 * ([RadarTiles], 29 dic 2026). Whoever asks does not know the two apart but for [RadarArea.road], which the radar's page says.
 *
 * **Out of Italy** it is another radar's image, EUMETNET OPERA's ([OperaSource], 31 dic 2026), kept and given out by the same rules. Whoever asks says
 * where: a place is under one of the two, or under none.
 *
 * An image is 480 KB and a place needs about 15 of them: the directory at the file's end and five of its
 * rows, asked for by their bytes. Two small requests say which image is the last and where it is. The hour before it is
 * [hour]'s, for the radar's page alone and when it is asked for.
 *
 * **An addition, never a dependency**: whatever does not arrive or does not read is null, and the hero
 * stays the model's.
 *
 * **One look for the whole app**: Today and the cards on the home screen read the same one ([last]),
 * so that the two cannot tell two stories of one minute. It is kept in the app's cache directory,
 * because a card is often drawn by a process that has just started; what is older than [KEPT] goes at the next look.
 */
class RadarSource(
    private val client: OkHttpClient,
    private val baseUrl: String = BASE_URL,
    /** Where the looks outlive the process; null keeps them in memory alone. */
    private val file: File? = null,
    operaStores: List<String> = listOf(OperaSource.FIRST, OperaSource.SECOND)
) {
    private val tiles = RadarTiles(client)
    private val opera = OperaSource(client, operaStores)

    @Serializable
    private data class Held(
        val askedAtMs: Long,
        /** When the image is of; null where nothing answered. */
        val imageAtMs: Long? = null,
        val hereMmPerHour: Double? = null,
        /** Null where the image does not see the place. */
        val nearMmPerHour: Double? = null,
        /** Whose image it is: a place whose country is learnt later changes radar, and a look of the other one is not its own (1 gen 2027). */
        val mosaic: RadarMosaic = RadarMosaic.ITALY,
        /** Whether the last ask brought nothing, and what is here is from the one before. */
        val failed: Boolean = false,
        /** How many images in a row did not see the place. */
        val blind: Int = 0
    ) {
        fun look(): RadarLook = when {
            imageAtMs == null -> RadarLook.NoAnswer
            nearMmPerHour == null -> RadarLook.Blind(Instant.ofEpochMilli(imageAtMs), mosaic)
            else -> RadarLook.Seen(RadarSight(Instant.ofEpochMilli(imageAtMs), hereMmPerHour, nearMmPerHour, mosaic))
        }
    }

    private val held: ConcurrentHashMap<String, Held> by lazy {
        val kept = runCatching { file?.takeIf { it.exists() }?.readText()?.let { Json.decodeFromString<Map<String, Held>>(it) } }
        ConcurrentHashMap(kept.getOrNull().orEmpty())
    }

    private val areas = ConcurrentHashMap<String, RadarArea>()

    /** The last ask that wanted the image too, and how wide, so that one that failed is not made again at every minute. */
    private data class AreaAsk(val askedAtMs: Long, val whole: Boolean)

    private val areaAsked = ConcurrentHashMap<String, AreaAsk>()

    /** The places whose last ask brought less than was asked for: a reader who asks again is not made to wait for the pace. */
    private val fellShort: MutableSet<String> = ConcurrentHashMap.newKeySet()

    /** The last look at [city], whatever its age and with nothing asked: whoever reads it judges it. */
    suspend fun last(city: City): RadarLook? =
        withContext(Dispatchers.IO) { mosaicOf(city)?.let { heldOf(city.cacheKey, it) }?.look() }

    /** The look in hand, if it is of the image the place is on. */
    private fun heldOf(key: String, mosaic: RadarMosaic): Held? = held[key]?.takeIf { it.mosaic == mosaic }

    /**
     * Whether the ask of [before] still stands: it is not [PACE] old, or it brought an image that is still the last there can be. OPERA's comes every quarter of
     * an hour, and asked for every five minutes it would be two answers of «not yet» out of three; of a place it does not see, once an hour.
     *
     * An ask that failed stands for [PACE] and no longer, as in Italy; and a place is one the radars do not see after [BLIND_IMAGES] in a row, because a radar
     * that misses an image is back at the next (1 gen 2027: in Iași about twenty times in December, and each was up to an hour with no radar).
     */
    private fun stands(before: Held, now: Instant): Boolean {
        val asked = Duration.between(Instant.ofEpochMilli(before.askedAtMs), now).abs()
        if (asked < PACE) return true
        if (before.mosaic == RadarMosaic.ITALY || before.imageAtMs == null || before.failed) return false
        return if (before.blind >= BLIND_IMAGES) asked < BLIND_PACE
        else now < Instant.ofEpochMilli(before.imageAtMs).plus(before.mosaic.step).plus(OperaSource.READY_AFTER)
    }

    /**
     * The look at [city], null where no image reaches, asked again only when the last ask is [PACE] old, failed or
     * not: an image comes every five minutes, and a service that does not answer is not asked every
     * minute. A look that fails keeps the image in hand, whose age is judged by who reads it.
     *
     * [withArea] is the page's ask, for the image around: the rows of [NEAR_REACH] kilometres, and those of [AREA_REACH] only when
     * there is rain in the first ones, or at once when the page wants them all ([whole]: it speaks of rain, or the radar's own page
     * is open). What comes back says how wide it is: a dry image of twenty-five kilometres is an answer too (28 dic 2026, for
     * the row under the details), and never one of seventy-five. Measured on 27 dic 2026: 25 to 50 KB with a dry sky around, 50 to 135
     * with the whole image. It is kept in memory alone.
     *
     * [insist] is a reader's own tap: an ask that failed is made again at once, and one that did not is still not repeated.
     */
    suspend fun at(
        city: City, now: Instant, withArea: Boolean = false, whole: Boolean = false, insist: Boolean = false
    ): RadarLook? {
        val mosaic = mosaicOf(city) ?: return null
        val key = city.cacheKey
        return withContext(Dispatchers.IO) {
            val before = heldOf(key, mosaic)
            if (before != null && stands(before, now) &&
                !(insist && key in fellShort) && (!withArea || answers(key, before, whole))
            ) return@withContext withArea(city, before.look())
            // An image older than the one in hand is not a newer look: a service in trouble gave out one of six days before.
            val (lat, lon) = city.coordinates
            val fresh = (if (mosaic == RadarMosaic.ITALY) look(lat, lon, withArea, whole, now) else abroad(lat, lon, withArea, now))
                ?.takeUnless { before?.imageAtMs != null && (it.imageAt?.toEpochMilli() ?: 0) < before.imageAtMs }
            if (fresh is RadarLook.Seen) fresh.area?.let { areas[key] = it } ?: areas.remove(key)
            val short = fresh == null || whole && fresh is RadarLook.Seen && fresh.area == null
            if (short) fellShort += key else fellShort -= key
            val after = when (fresh) {
                is RadarLook.Seen ->
                    Held(now.toEpochMilli(), fresh.sight.at.toEpochMilli(), fresh.sight.hereMmPerHour, fresh.sight.nearMmPerHour, mosaic)
                is RadarLook.Blind -> fresh.at.toEpochMilli().let { at ->
                    // The same image read twice is one image.
                    val blind = (before?.blind ?: 0) + if (before != null && before.blind > 0 && before.imageAtMs == at) 0 else 1
                    Held(now.toEpochMilli(), at, mosaic = mosaic, blind = blind)
                }
                else -> (before ?: Held(0, mosaic = mosaic)).copy(askedAtMs = now.toEpochMilli(), failed = true)
            }
            held[key] = after
            if (withArea) areaAsked[key] = AreaAsk(after.askedAtMs, whole)
            keep(now)
            withArea(city, after.look())
        }
    }

    /** Whether the ask of [before] is the answer to one that wants the image too: it was made for it, or there is nothing to draw. */
    private fun answers(key: String, before: Held, whole: Boolean): Boolean {
        if (before.imageAtMs != null && before.nearMmPerHour == null) return true
        val asked = areaAsked[key]?.takeIf { it.askedAtMs == before.askedAtMs }
        val reach = areas[key]?.takeIf { it.at.toEpochMilli() == before.imageAtMs }?.reachKm ?: 0
        return if (whole) asked?.whole == true || reach >= AREA_REACH else asked != null || reach > 0
    }

    /** The image in hand, when it is the one [look] speaks of. */
    private fun withArea(city: City, look: RadarLook): RadarLook =
        if (look is RadarLook.Seen) look.copy(area = areas[city.cacheKey]?.takeIf { it.at == look.sight.at }) else look

    /** The looks still worth something, written whole beside the old ones and moved over them. */
    @Synchronized
    private fun keep(now: Instant) {
        held.values.removeIf { Duration.between(Instant.ofEpochMilli(it.askedAtMs), now).abs() > KEPT }
        areas.keys.retainAll(held.keys)
        areaAsked.keys.retainAll(held.keys)
        fellShort.retainAll(held.keys)
        val file = file ?: return
        runCatching {
            val fresh = File(file.path + ".new")
            fresh.writeText(Json.encodeToString(held.toMap()))
            fresh.renameTo(file)
        }
    }

    /**
     * The images of [hour] still to come, around [city] and as wide as its last one: the same hour given back every time one
     * arrives or is known not to. Only for who asked to see it move, on the radar's page (27 dic 2026): three requests an image,
     * thirty-six in all, and from half a megabyte to one and a half; from the site's files one to four an image, and a few KB; out of Italy
     * four images, two requests each as a rule.
     * [AT_ONCE] at a time, because with five together the service answered some with a 503. The newest first: what a network that
     * drops leaves is then the stretch nearest to now. What has not arrived [within] that long is not waited for. In memory alone, and
     * dropped with whoever collects it.
     */
    fun hour(city: City, hour: RadarHour, within: Duration = HOUR_WAIT): Flow<RadarHour> = channelFlow {
        val turn = Semaphore(AT_ONCE)
        // The page's own image came by the reserve, or the service has just failed: the others are asked of the site first.
        val down = AtomicBoolean(hour.last.road == RadarRoad.SITE)
        val one = Mutex()
        var known = hour
        withTimeoutOrNull(within.toMillis()) {
            for (frame in hour.frames.reversed()) if (frame is RadarHour.Frame.Waiting) {
                // The turn is taken here and not in the coroutine: launched all together, they took it in any order.
                turn.acquire()
                launch {
                    val area = try {
                        past(city, frame.at, hour.last.reachKm, down)
                    } finally {
                        turn.release()
                    }
                    one.withLock {
                        known = known.with(area?.let(RadarHour.Frame::Seen) ?: RadarHour.Frame.Missing(frame.at))
                        send(known)
                    }
                }
            }
        }
        if (!known.settled) send(known.settle())
    }.flowOn(Dispatchers.IO)

    /**
     * The image of [at] by either road, or null: one more try of a road that failed, none of one that has no image of that hour. The
     * service first, and the site first from when the service has failed ([down]).
     */
    private suspend fun past(city: City, at: Instant, reach: Int, down: AtomicBoolean): RadarArea? {
        val (lat, lon) = city.coordinates
        if (mosaicOf(city) != RadarMosaic.ITALY) {
            val first = opera.at(lat, lon, reach, at, PAGE_PATIENCE, down)
            if (first is RadarFound.Failed) delay(RETRY_AFTER.toMillis())
            val found = if (first is RadarFound.Failed) opera.at(lat, lon, reach, at, PAGE_PATIENCE, down) else first
            return (found as? RadarFound.Image)?.area?.mended()
        }
        val roads = RadarRoad.entries.toMutableSet()
        repeat(2) { attempt ->
            if (attempt > 0) delay(RETRY_AFTER.toMillis())
            for (road in if (down.get()) listOf(RadarRoad.SITE, RadarRoad.SERVICE) else listOf(RadarRoad.SERVICE, RadarRoad.SITE)) {
                if (road !in roads) continue
                val found = if (road == RadarRoad.SERVICE) ofService(lat, lon, at, reach) else tiles.at(lat, lon, reach, at)
                when (found) {
                    is RadarFound.Image -> return found.area
                    RadarFound.None -> roads -= road
                    RadarFound.Failed -> if (road == RadarRoad.SERVICE) down.set(true)
                }
            }
            if (roads.isEmpty()) return null
        }
        return null
    }

    private suspend fun ofService(lat: Double, lon: Double, at: Instant, reach: Int): RadarFound = quietly {
        val product = productOf(at.toEpochMilli()) ?: return@quietly null
        // Asked for an hour it has no image of, the service answers with the one before it, and no error (measured
        // on 27 dic 2026): the file's own name says which image it is, and one of another hour is a hole.
        if (!product.isOf(at)) return RadarFound.None
        val image = imageAt(product.url) ?: return@quietly null
        val (row, column) = image.cellOf(lat, lon) ?: return RadarFound.None
        val rows = image.bytesAround(row, reach) ?: return@quietly null
        val bytes = bytes(product.url, "${rows.first}-${rows.last}") ?: return@quietly null
        image.area(bytes, row, column, reach, lat, lon, at)?.let(RadarFound::Image)
    } ?: RadarFound.Failed

    /**
     * The service's look and, where it has none worth using, the site's. A service that fails is left at once; one that is silent is given
     * [PAGE_PATIENCE], and half of it for a card, whose alarm has five seconds in all, before the site is asked too. The site's
     * image is then the one, and without it whatever the service still says.
     */
    private suspend fun look(lat: Double, lon: Double, withArea: Boolean, whole: Boolean, now: Instant): RadarLook? = coroutineScope {
        val service = async { quietly { read(lat, lon, withArea, whole) } }
        val patience = if (withArea) PAGE_PATIENCE else CARD_PATIENCE
        val said = withTimeoutOrNull(patience.toMillis()) { service.await() }
        if (said != null && RadarNow.absence(said, now) != RadarAbsence.UNAVAILABLE) {
            said
        } else {
            val reserve = tiles.last(lat, lon, if (withArea) AREA_REACH else RadarImage.REACH, now)?.let { lookOf(it, withArea) }
            if (reserve != null) service.cancel()
            reserve ?: service.await()
        }
    }

    /**
     * OPERA's look. Its tile has to be read down to the place's own row in any case, and the page's image is only a little more of it: it is asked for whole
     * at once.
     */
    private suspend fun abroad(lat: Double, lon: Double, withArea: Boolean, now: Instant): RadarLook? =
        opera.last(lat, lon, if (withArea) AREA_REACH else RadarImage.REACH, now, if (withArea) PAGE_PATIENCE else CARD_PATIENCE)?.let { lookOf(it, withArea) }

    private fun lookOf(area: RadarArea, withArea: Boolean): RadarLook =
        area.mended().let { mended -> mended.sight()?.let { RadarLook.Seen(it, mended.takeIf { withArea }) } } ?: RadarLook.Blind(area.at, area.mosaic)

    private suspend fun read(lat: Double, lon: Double, withArea: Boolean, whole: Boolean): RadarLook? {
        val reach = if (!withArea) RadarImage.REACH else if (whole) AREA_REACH else NEAR_REACH
        val stamp = lastImage() ?: return null
        val url = productOf(stamp)?.url ?: return null
        val image = imageAt(url) ?: return null
        val (row, column) = image.cellOf(lat, lon) ?: return RadarLook.Blind(Instant.ofEpochMilli(stamp))
        val rows = image.bytesAround(row, reach) ?: return null
        val bytes = bytes(url, "${rows.first}-${rows.last}") ?: return null
        return when (val cells = image.read(bytes, row, column, reach)) {
            RadarImage.Cells.Unreadable -> null
            RadarImage.Cells.Unseen -> RadarLook.Blind(Instant.ofEpochMilli(stamp))
            is RadarImage.Cells.Seen -> RadarLook.Seen(
                RadarSight(Instant.ofEpochMilli(stamp), cells.here, cells.near),
                if (withArea) area(image, url, bytes, rows, row, column, lat, lon, Instant.ofEpochMilli(stamp), reach) else null
            )
        }
    }

    /**
     * The image in hand, [reach] kilometres wide, or the whole one when it is worth its bytes: the rows above and below the ones already
     * here. When those do not arrive it is the one in hand, which is true as far as it goes.
     */
    private suspend fun area(
        image: RadarImage, url: String, near: ByteArray, nearRows: IntRange, row: Int, column: Int, lat: Double, lon: Double,
        at: Instant, reach: Int
    ): RadarArea? {
        val inHand = image.area(near, row, column, reach, lat, lon, at) ?: return null
        if (reach == AREA_REACH || !inHand.hasRain()) return inHand
        val wide = quietly {
            val all = image.bytesAround(row, AREA_REACH) ?: return@quietly null
            val above = if (all.first < nearRows.first) bytes(url, "${all.first}-${nearRows.first - 1}") ?: return@quietly null else ByteArray(0)
            val below = if (all.last > nearRows.last) bytes(url, "${nearRows.last + 1}-${all.last}") ?: return@quietly null else ByteArray(0)
            image.area(above + near + below, row, column, AREA_REACH, lat, lon, at)
        }
        return wide ?: inHand
    }

    private suspend fun lastImage(): Long? = text(api("findLastProductByType?type=$PRODUCT").build())?.let {
        Json.parseToJsonElement(it).jsonObject.getValue("lastProducts").jsonArray
            .firstOrNull()?.jsonObject?.getValue("time")?.jsonPrimitive?.long
    }

    /** A file of the platform's: where it is, for five minutes, and its name, which carries its hour in UTC. */
    private class Product(val url: String, private val key: String?) {
        fun isOf(at: Instant): Boolean = key?.contains(KEY_HOUR.format(at)) == true
    }

    private suspend fun productOf(stamp: Long): Product? = text(
        api("downloadProduct")
            .post("""{"productType":"$PRODUCT","productDate":$stamp}""".toRequestBody("application/json".toMediaType()))
            .build()
    )?.let { Json.parseToJsonElement(it).jsonObject }?.let { Product(it.getValue("url").jsonPrimitive.content, it["key"]?.jsonPrimitive?.content) }

    /**
     * The image's directory. It stands at the file's end and its length does not change with the rain (11 814 bytes in more than twenty
     * images of 27 dic 2026 and of the two days before), so that once one has been read the others are asked for their end at once, with no
     * request for the header that says where it starts. An end that does not read as a directory is asked the long way.
     */
    private suspend fun imageAt(url: String): RadarImage? {
        directorySize?.let { size ->
            val end = client.ask(ranged(url, "-$size")) { answer ->
                val starts = answer.header("Content-Range")?.substringAfter("bytes ")?.substringBefore('-')?.toIntOrNull()
                if (answer.code == 206 && starts != null) starts to answer.body.bytes() else null
            }
            end?.let { (at, bytes) -> RadarImage.of(bytes, at) }?.let { return it }
        }
        val at = RadarImage.directoryAt(bytes(url, "0-${RadarImage.HEADER - 1}") ?: return null) ?: return null
        val directory = bytes(url, "$at-") ?: return null
        return RadarImage.of(directory, at)?.also { directorySize = directory.size }
    }

    @Volatile
    private var directorySize: Int? = null

    /** The documentation asks for the platform's own `origin` in every request. */
    private fun api(path: String) = Request.Builder().url("$baseUrl/$path").header("Origin", ORIGIN)

    private suspend fun text(request: Request): String? = client.ask(request) { if (it.isSuccessful) it.body.string() else null }

    /** Only a partial answer is read: a server that ignored the range would send the whole image. */
    private suspend fun bytes(url: String, range: String): ByteArray? =
        client.ask(ranged(url, range)) { if (it.code == 206) it.body.bytes() else null }

    private fun ranged(url: String, range: String) = Request.Builder().url(url).header("Range", "bytes=$range").build()

    companion object {
        const val BASE_URL = "https://radar-api.protezionecivile.it"
        private const val ORIGIN = "https://radar.protezionecivile.it"
        private const val PRODUCT = "SRI"

        /**
         * The platform's own page, where the radar's page sends whoever wants the whole of Italy (27 dic 2026). By itself it
         * opens on the reflectivity, in dBZ; this opens it on the rain the app reads, so that the two say one thing. With no
         * place in it: the page starts on the whole country, and the reader's place stays on the phone.
         */
        const val SITE_URL = "$ORIGIN/?productType=$PRODUCT"

        /** The pace of Italy's images, and of the asks that brought nothing. */
        val PACE: Duration = Duration.ofMinutes(5)

        /** Of a place Europe's radars do not see; under [KEPT], or it would be forgotten before. */
        private val BLIND_PACE: Duration = Duration.ofMinutes(55)

        /** The images in a row that say a place is out of reach, and not that its radar has missed one. */
        private const val BLIND_IMAGES = 2

        /**
         * The image a place is on: Italy's first, then Europe's as far as it is drawn, or none. Whether its radars see the place, the image says: from Athens to
         * the Moroccan coast there is an image and nobody looking.
         *
         * **A place with no country** (the phone's geocoder did not answer) has Europe's only where Italy's image does not reach (1 gen 2027). Where both do nobody
         * knows whose it is: Rome was told that the radar does not cover it. There it has none, until its country is known.
         */
        fun mosaicOf(city: City): RadarMosaic? = when {
            RadarNow.covers(city) -> RadarMosaic.ITALY
            city.countryCode == null && RadarTiles.reaches(city.coordinates.lat, city.coordinates.lon) -> null
            OperaImage.cellOf(city.coordinates.lat, city.coordinates.lon) != null -> RadarMosaic.EUROPE
            else -> null
        }

        /** The page's image: seventy-five kilometres each way, its wider zoom. */
        const val AREA_REACH = 75

        /** Its closer zoom, and how near a rain has to be to be shown on a page that speaks of none. */
        const val NEAR_REACH = 25

        /** The images of the hour asked for together. */
        private const val AT_ONCE = 2

        /** How long the service may be silent before the site is asked too. It answers in 0.7 to 3 seconds; its 503s of 28 dic 2026 in one or two. */
        private val PAGE_PATIENCE: Duration = Duration.ofSeconds(4)
        private val CARD_PATIENCE: Duration = Duration.ofSeconds(2)

        /** Past this whoever is waiting is told: a network that has not carried a megabyte and a half by then is not carrying it. */
        val HOUR_WAIT: Duration = Duration.ofSeconds(45)

        private val RETRY_AFTER: Duration = Duration.ofSeconds(1)

        private val KEY_HOUR = DateTimeFormatter.ofPattern("dd-MM-yyyy-HH-mm").withZone(ZoneOffset.UTC)

        /** Past this a look is of no use to anybody. */
        val KEPT: Duration = Duration.ofHours(1)
    }
}
