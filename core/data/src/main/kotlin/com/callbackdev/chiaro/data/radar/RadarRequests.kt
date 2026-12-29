package com.callbackdev.chiaro.data.radar

import com.callbackdev.chiaro.domain.RadarArea
import java.io.IOException
import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response

/** What either road to the radar's image has of one hour at a place ([RadarSource], [RadarTiles]). */
internal sealed interface RadarFound {
    data class Image(val area: RadarArea) : RadarFound

    /** There is no image of that hour: not yet, or not any more. */
    data object None : RadarFound

    /** Something did not arrive or did not read. */
    data object Failed : RadarFound
}

/**
 * One request, dropped the moment who asked stops waiting. A blocking call hears no cancellation: on a network
 * that stalls the cards' alarm, which has five seconds, waited for the client's thirty at every request.
 */
internal suspend fun <T> OkHttpClient.ask(request: Request, read: (Response) -> T): T = suspendCancellableCoroutine { waiting ->
    val call = newCall(request)
    waiting.invokeOnCancellation { call.cancel() }
    waiting.resumeWith(runCatching { call.execute().use(read) })
}

/** What does not arrive, or does not read, is null. */
internal inline fun <T> quietly(read: () -> T?): T? = try {
    read()
} catch (_: IOException) {
    null
} catch (_: IllegalArgumentException) {
    null // an answer that is not the expected one
} catch (_: NoSuchElementException) {
    null
}
