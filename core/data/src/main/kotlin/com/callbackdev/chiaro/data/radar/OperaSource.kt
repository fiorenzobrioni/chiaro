package com.callbackdev.chiaro.data.radar

import com.callbackdev.chiaro.domain.RadarArea
import com.callbackdev.chiaro.domain.RadarMosaic
import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.ceil
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.selects.select
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.OkHttpClient
import okhttp3.Request

/**
 * The radar of the rest of Europe (31 dic 2026; `PLANNING.md`, «Il radar fuori d'Italia»): EUMETNET OPERA's rain rate, the mosaic of the national
 * weather services' radars, an image a quarter of an hour, CC BY 4.0, from the public files of its Open Radar Data service
 * (eumetnet.github.io/openradardata-documentation), with no key. Not its API, that gives an anonymous caller 200 requests.
 *
 * A file's name is its hour, so nothing has to be asked which is the last: one that is not there yet is a 404. An image is two megabytes and a place
 * needs its header and the tile it is on, seventy to two hundred kilobytes as a rule, and of the tile the rows down to the last it shows. The same
 * files are on a second store by another provider, which is asked when the first does not answer or does not have one: on 11 nov 2026 the first
 * was down for weeks, and on 30 dic the second missed six hours.
 *
 * What is asked is a tile, a thousand kilometres wide: the place is not in it.
 */
internal class OperaSource(private val client: OkHttpClient, private val stores: List<String> = listOf(FIRST, SECOND)) {

    /** The newest image around a place, [reach] kilometres each way; null where there is none worth using or it did not arrive. */
    suspend fun last(lat: Double, lon: Double, reach: Int, now: Instant, patience: Duration): RadarArea? {
        val step = RadarMosaic.EUROPE.step
        val newest = now.minus(READY_AFTER).epochSecond.let { Instant.ofEpochSecond(it - Math.floorMod(it, step.seconds)) }
        for (back in 0..1) {
            val at = newest.minus(step.multipliedBy(back.toLong()))
            if (Duration.between(at, now) > RadarMosaic.EUROPE.maxAge) return null
            when (val found = at(lat, lon, reach, at, patience)) {
                is RadarFound.Image -> return found.area
                RadarFound.None -> Unit
                RadarFound.Failed -> return null
            }
        }
        return null
    }

    /**
     * The image of [at], from the first store that has it. The second is asked when the first has none or fails, and when it has been silent for [patience]:
     * then both are on their way, because on a slow network the first is a download and not a silence, and the one that arrives is the image. [down]
     * remembers for who asks more than one that the first store has just failed.
     */
    suspend fun at(lat: Double, lon: Double, reach: Int, at: Instant, patience: Duration, down: AtomicBoolean = AtomicBoolean(false)): RadarFound {
        val (row, column) = OperaImage.cellOf(lat, lon) ?: return RadarFound.Failed
        val (one, two) = if (down.get()) stores.asReversed() else stores
        return coroutineScope {
            fun ask(store: String) = async { quietly { from(store, lat, lon, row, column, reach, at) } ?: RadarFound.Failed }
            val first = ask(one)
            val said = withTimeoutOrNull(patience.toMillis()) { first.await() }
            if (said is RadarFound.Image) return@coroutineScope said
            if (said != RadarFound.None && one == stores.first()) down.set(true)
            val second = ask(two)
            val sooner = if (said != null) second.await() else select { listOf(first, second).forEach { way -> way.onAwait { it } } }
            val found = when {
                sooner is RadarFound.Image -> listOf(sooner)
                said != null -> listOf(said, sooner)
                else -> listOf(first.await(), second.await())
            }
            coroutineContext.cancelChildren()
            found.firstOrNull { it is RadarFound.Image } ?: found.firstOrNull { it == RadarFound.None } ?: RadarFound.Failed
        }
    }

    private suspend fun from(store: String, lat: Double, lon: Double, row: Int, column: Int, reach: Int, at: Instant): RadarFound? {
        val url = "$store/${PATH.format(at)}"
        val head = client.ask(ranged(url, 0 until OperaImage.HEADER)) { answer ->
            when (answer.code) {
                206 -> answer.body.bytes()
                404 -> return@ask null
                else -> throw java.io.IOException("HTTP ${answer.code}")
            }
        } ?: return RadarFound.None
        val image = OperaImage.of(head) ?: return null
        val turn = OperaImage.turnAt(lat, lon)
        // As far as the corners of what is shown with the north up, and two squares more: what is by the place is told from an echo by its neighbours and
        // theirs, and a card, which asks for the place alone, has to read it as the page does.
        val half = ceil(turn.cornerOf(reach.toDouble()) / OperaImage.SQUARE_KM).toInt() + 2
        val side = 2 * half + 1
        val rows = maxOf(0, row - half)..minOf(OperaImage.HEIGHT - 1, row + half)
        val columns = maxOf(0, column - half)..minOf(OperaImage.WIDTH - 1, column + half)
        val rain = FloatArray(side * side) { Float.NaN }
        coroutineScope {
            (rows.first / TILE..rows.last / TILE).flatMap { r -> (columns.first / TILE..columns.last / TILE).map { c -> r to c } }.map { (r, c) ->
                async {
                    val needed = minOf(TILE, rows.last - r * TILE + 1)
                    val tile = client.ask(ranged(url, image.bytesOf(r * OperaImage.TILES_WIDE + c))) { answer ->
                        if (answer.code == 206) OperaImage.rain(answer.body.byteStream(), needed) else throw java.io.IOException("HTTP ${answer.code}")
                    }
                    for (y in maxOf(rows.first, r * TILE)..minOf(rows.last, r * TILE + needed - 1)) {
                        for (x in maxOf(columns.first, c * TILE)..minOf(columns.last, (c + 1) * TILE - 1)) {
                            rain[(y - row + half) * side + x - column + half] = tile[(y - r * TILE) * TILE + x - c * TILE]
                        }
                    }
                }
            }.awaitAll()
        }
        val (x, y) = OperaImage.project(lat, lon)
        return RadarFound.Image(
            RadarArea(
                at = at, size = side, rain = rain, placeEast = x / 1000, placeNorth = y / 1000,
                west = (column - half) * OperaImage.SQUARE_KM.toDouble(), north = -(row - half) * OperaImage.SQUARE_KM.toDouble(),
                mosaic = RadarMosaic.EUROPE, squareKm = OperaImage.SQUARE_KM, reachKm = reach, turn = turn
            )
        )
    }

    private fun ranged(url: String, bytes: IntRange) = Request.Builder().url(url).header("Range", "bytes=${bytes.first}-${bytes.last}").build()

    companion object {
        const val FIRST = "https://s3.r1.cloud.eumetsat.int/openradar-24h"
        const val SECOND = "https://object-store.os-api.cci1.ecmwf.int/openradar-24h-backup"

        private const val TILE = OperaImage.TILE

        /** An image is on both stores 12.1 to 12.9 minutes after its hour (302 of them, 30 and 31 dic 2026). */
        val READY_AFTER: Duration = Duration.ofMinutes(13)

        private val PATH = DateTimeFormatter.ofPattern("yyyy/MM/dd'/OPERA/COMP/OPERA@'yyyyMMdd'T'HHmm'@0@RATE.tiff'").withZone(ZoneOffset.UTC)
    }
}
