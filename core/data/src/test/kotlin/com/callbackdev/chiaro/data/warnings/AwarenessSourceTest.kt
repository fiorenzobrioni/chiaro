package com.callbackdev.chiaro.data.warnings

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.domain.warnings.AwarenessAreas
import com.callbackdev.chiaro.domain.warnings.AwarenessEngine
import com.callbackdev.chiaro.domain.warnings.AwarenessFeed
import com.callbackdev.chiaro.domain.warnings.AwarenessHazard
import com.callbackdev.chiaro.domain.warnings.WarningLevel
import java.io.IOException
import java.time.Instant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * The awareness feed against what MeteoAlarm really served for Italy on 4 dic 2026 at 08:36
 * UTC (`src/test/resources/meteoalarm`): seven yellow fogs over Piemonte, Lombardia, Veneto
 * and Emilia-Romagna, and the CAP of one of them. The transport is an interceptor, so what
 * the source asks for is on the record: a look at an unchanged feed is one request, and a
 * region nobody has a place in costs none.
 */
@RunWith(RobolectricTestRunner::class)
class AwarenessSourceTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    @After
    fun tearDown() {
        scope.cancel()
    }

    private val transport = FakeTransport()
    private val source = AwarenessSource(OkHttpClient.Builder().addInterceptor(transport).build())

    /** The morning the feed was recorded: every window but the night's is still ahead. */
    private val morning: Instant = Instant.parse("2026-12-04T08:40:00Z")
    private val stamp = "2026-12-04T08:36:06.355031Z"

    private fun resource(name: String): ByteArray =
        checkNotNull(javaClass.getResourceAsStream("/meteoalarm/$name")) { "fixture missing: $name" }.use { it.readBytes() }

    private val feedBytes = resource("italy_20261204.atom")
    private val capText = String(resource("cap_fog_emilia_20261203.xml"), Charsets.ISO_8859_1)

    /** The recorded CAP re-addressed: the issuer writes one a window, alike but for these. */
    private fun capFor(id: String, area: String, onset: String, expires: String): ByteArray = capText
        .replace("2.49.0.0.380.3.IT.261203103403.014", id)
        .replace("<value>IT008</value>", "<value>$area</value>")
        .replace("2026-12-04T01:00:00+01:00", onset)
        .replace("2026-12-05T12:59:00+01:00", expires)
        .toByteArray(Charsets.ISO_8859_1)

    /** The feed and a CAP for every entry of it, as the feed describes each. */
    private fun serveTheFourth() {
        transport.route("/feeds/meteoalarm-legacy-atom-italy") { transport.respond(it, 200, feedBytes) }
        AwarenessFeedParser.parse(feedBytes.inputStream()).entries.forEach { entry ->
            val (onset, expires) = Windows.getValue(entry.identifier!!)
            transport.route(entry.capUrl!!.substringAfter("meteoalarm.org")) {
                transport.respond(it, 200, capFor(entry.identifier!!, entry.areaCode!!, onset, expires))
            }
        }
    }

    private fun fetch(held: AwarenessFeed? = null, wanted: Set<String> = setOf("IT003"), now: Instant = morning) =
        runBlocking { source.fetch(held, wanted, now) }

    private fun caps() = transport.requests.count { "/api/v1/warnings/" in it.url.encodedPath }

    @Test
    fun `the recorded feed parses - its stamp, seven entries, four regions`() {
        val atom = AwarenessFeedParser.parse(feedBytes.inputStream())
        assertEquals(stamp, atom.updated)
        assertEquals(7, atom.entries.size)
        assertEquals(setOf("IT003", "IT005", "IT006", "IT008"), atom.entries.map { it.areaCode }.toSet())
        assertTrue(atom.entries.all { it.status == "Actual" && it.messageType == "Update" })
        assertTrue(atom.entries.all { it.capUrl!!.startsWith("https://feeds.meteoalarm.org/api/v1/warnings/feeds-italy/") })
        assertEquals("2026-12-05T11:59:00+00:00", atom.entries.first().expires)
        assertEquals("2.49.0.0.380.3.IT.261203103403.014", atom.entries.first().identifier)
    }

    @Test
    fun `the recorded CAP reads - a yellow fog over Emilia-Romagna by its parameters`() {
        val cap = CapParser.parse(resource("cap_fog_emilia_20261203.xml").inputStream())
        val info = cap.infos.first()
        assertEquals("2; yellow; Moderate", info.parameters["awareness_level"])
        assertEquals("4; Fog", info.parameters["awareness_type"])
        val notice = AwarenessEngine.notices(cap)!!.single()
        assertEquals(AwarenessHazard.FOG, notice.hazard)
        assertEquals(WarningLevel.YELLOW, notice.level)
        assertEquals("IT008", notice.areaCode)
        assertEquals(Instant.parse("2026-12-04T00:00:00Z"), notice.onset)
        assertEquals(Instant.parse("2026-12-05T11:59:00Z"), notice.expires)
    }

    /** The issuer's own words travel with the notice, unchanged, one per language (20.6). */
    @Test
    fun `the recorded CAP's description and instruction are kept as written, in both its languages`() {
        val cap = CapParser.parse(resource("cap_fog_emilia_20261203.xml").inputStream())
        val texts = AwarenessEngine.notices(cap)!!.single().texts
        assertEquals(listOf("en", "it"), texts.map { it.language })
        val it = texts.single { it.language == "it" }
        assertTrue(it.description!!, it.description!!.startsWith("Sono previsti fenomeni meteorologici di moderata intensità"))
        assertTrue(it.description!!, it.description!!.contains("non rappresentano i messaggi di Allerta Ufficiali"))
        assertEquals(
            "STARE (RIMANERE) ATTENTI. Tenersi aggiornati con le previsioni del tempo più recenti. " +
                "Aspettarsi alcuni disagi minori per le attività all'aria aperta.",
            it.instruction
        )
        assertTrue(texts.single { it.language == "en" }.instruction!!.startsWith("BE AWARE"))
    }

    @Test
    fun `a first look - the feed, and the CAPs of the reader's region only`() {
        serveTheFourth()
        val feed = (fetch() as AwarenessFetchResult.Fresh).feed
        assertEquals(stamp, feed.stamp)
        assertEquals(setOf("IT003"), feed.areas)
        assertTrue(feed.unread.isEmpty())
        assertEquals(2, feed.notices.size)
        assertTrue(feed.notices.all { it.areaCode == "IT003" && it.hazard == AwarenessHazard.FOG })
        // One feed and Lombardia's two entries: Piemonte, Veneto and Emilia cost nothing.
        assertEquals(3, transport.requests.size)
        assertEquals(2, caps())
    }

    @Test
    fun `an unchanged feed is one request, dropped at its stamp`() {
        serveTheFourth()
        val held = (fetch() as AwarenessFetchResult.Fresh).feed
        transport.requests.clear()
        assertEquals(AwarenessFetchResult.Unchanged, fetch(held))
        assertEquals(1, transport.requests.size)
    }

    @Test
    fun `a place added in another region reads that region, and nothing twice`() {
        serveTheFourth()
        val held = (fetch() as AwarenessFetchResult.Fresh).feed
        transport.requests.clear()
        val feed = (fetch(held, wanted = setOf("IT003", "IT008")) as AwarenessFetchResult.Fresh).feed
        assertEquals(setOf("IT003", "IT008"), feed.areas)
        assertEquals(4, feed.notices.size)
        // Lombardia's two CAPs are in hand by their identifier: only Emilia's two are asked.
        assertEquals(2, caps())
    }

    @Test
    fun `a window already over is not asked for`() {
        serveTheFourth()
        // 13:00 on the 4th: the night's windows of Lombardia, Veneto and Piemonte are over.
        val feed = (fetch(now = Instant.parse("2026-12-04T12:00:00Z")) as AwarenessFetchResult.Fresh).feed
        assertEquals(1, feed.notices.size)
        assertEquals(1, caps())
    }

    @Test
    fun `a CAP that does not come or does not read leaves its region unread, not quiet`() {
        serveTheFourth()
        // The second entry of Lombardia answers 404; the first an awareness this build has no number for.
        transport.route(LombardiaTomorrow) { transport.respond(it, 404, ByteArray(0)) }
        val missing = (fetch() as AwarenessFetchResult.Fresh).feed
        assertEquals(setOf("IT003"), missing.unread)
        assertEquals(1, missing.notices.size)

        transport.requests.clear()
        val unknown = Windows.keys.first { it.endsWith(".011") }
        transport.route(LombardiaTomorrow) {
            transport.respond(
                it, 200,
                String(capFor(unknown, "IT003", "2026-12-05T01:00:00+01:00", "2026-12-05T12:59:00+01:00"), Charsets.ISO_8859_1)
                    .replace("4; Fog", "14; Something new").toByteArray(Charsets.ISO_8859_1)
            )
        }
        assertEquals(setOf("IT003"), (fetch() as AwarenessFetchResult.Fresh).feed.unread)
    }

    @Test
    fun `an entry nobody can place leaves every region unread`() {
        val noArea = String(feedBytes, Charsets.UTF_8).replaceFirst("<valueName>EMMA_ID</valueName>", "<valueName>NUTS2</valueName>")
        transport.route("/feeds/meteoalarm-legacy-atom-italy") { transport.respond(it, 200, noArea.toByteArray()) }
        val feed = (fetch(wanted = setOf("IT012")) as AwarenessFetchResult.Fresh).feed
        assertEquals(setOf("IT012"), feed.unread)
        assertTrue(feed.notices.isEmpty())
    }

    @Test
    fun `an area the table does not have leaves every region unread`() {
        // The day Italy is cut another way: Lombardia's entries under a code nobody knows.
        val recut = String(feedBytes, Charsets.UTF_8).replace("<value>IT003</value>", "<value>IT321</value>")
        transport.route("/feeds/meteoalarm-legacy-atom-italy") { transport.respond(it, 200, recut.toByteArray()) }
        val feed = (fetch(wanted = setOf("IT003", "IT012")) as AwarenessFetchResult.Fresh).feed
        assertEquals(setOf("IT003", "IT012"), feed.unread)
        assertTrue(feed.notices.isEmpty())
        assertEquals(1, transport.requests.size)
    }

    @Test
    fun `a CAP that speaks of another region than its entry's leaves the region unread`() {
        serveTheFourth()
        val id = Windows.keys.first { it.endsWith(".011") }
        transport.route(LombardiaTomorrow) {
            transport.respond(it, 200, capFor(id, "IT005", "2026-12-05T01:00:00+01:00", "2026-12-05T12:59:00+01:00"))
        }
        val feed = (fetch() as AwarenessFetchResult.Fresh).feed
        assertEquals(setOf("IT003"), feed.unread)
        assertEquals(1, feed.notices.size)
        assertTrue(feed.notices.all { it.areaCode == "IT003" })
    }

    @Test
    fun `a CAP link off the feed's host is not followed`() {
        val elsewhere = String(feedBytes, Charsets.UTF_8)
            .replace("https://feeds.meteoalarm.org/api/v1/warnings/", "https://example.org/api/v1/warnings/")
        transport.route("/feeds/meteoalarm-legacy-atom-italy") { transport.respond(it, 200, elsewhere.toByteArray()) }
        val feed = (fetch() as AwarenessFetchResult.Fresh).feed
        assertEquals(setOf("IT003"), feed.unread)
        assertEquals(1, transport.requests.size)
    }

    @Test
    fun `a quiet region in a feed that reads is covered and empty`() {
        serveTheFourth()
        val feed = (fetch(wanted = setOf("IT012")) as AwarenessFetchResult.Fresh).feed
        assertEquals(setOf("IT012"), feed.areas)
        assertTrue(feed.notices.isEmpty() && feed.unread.isEmpty())
        assertEquals(1, transport.requests.size)
    }

    @Test
    fun `no network, an error, a page that is not the feed - each fails and keeps the reading`() {
        transport.offline = true
        assertEquals(WarningFetchFailure.OFFLINE, (fetch() as AwarenessFetchResult.Failed).reason)
        transport.offline = false
        transport.route("/feeds/meteoalarm-legacy-atom-italy") { transport.respond(it, 503, ByteArray(0)) }
        assertEquals(WarningFetchFailure.SERVICE, (fetch() as AwarenessFetchResult.Failed).reason)
        transport.route("/feeds/meteoalarm-legacy-atom-italy") { transport.respond(it, 200, "<html><body>maintenance</body></html>".toByteArray()) }
        assertEquals(WarningFetchFailure.MALFORMED, (fetch() as AwarenessFetchResult.Failed).reason)
    }

    @Test
    fun `the connection dropping on a CAP fails the look whole`() {
        serveTheFourth()
        transport.route(LombardiaTomorrow) { throw IOException("reset") }
        assertEquals(WarningFetchFailure.OFFLINE, (fetch() as AwarenessFetchResult.Failed).reason)
    }

    // --- the table against the zones, and the store ------------------------------------

    @Test
    fun `every region of the bundled zones has its area, and every area a region`() {
        val index = WarningZoneAssets.load(ApplicationProvider.getApplicationContext())
        val regions = index.all.map { it.region }.toSet()
        assertEquals(AwarenessAreas.regions, regions)
        assertEquals(AwarenessAreas.codes, regions.map { AwarenessAreas.codeOf(it) }.toSet())
    }

    @Test
    fun `the reading survives the store, and a notice this build cannot name unreads its region`() = runBlocking {
        serveTheFourth()
        val feed = (fetch(wanted = setOf("IT003", "IT008")) as AwarenessFetchResult.Fresh).feed
        val dataStore = PreferenceDataStoreFactory.create(scope = scope) { tmp.newFile("warnings.preferences_pb") }
        val json = Json { ignoreUnknownKeys = true }
        val store = OfficialWarningStore(dataStore, json)
        assertNull(store.awareness.first())
        assertNull(store.awarenessAttempt.first())
        store.setAwareness(feed)
        store.markAwarenessAttempt(morning)
        assertEquals(feed, store.awareness.first())
        assertEquals(Instant.ofEpochMilli(morning.toEpochMilli()), store.awarenessAttempt.first())

        // A build to come writes a phenomenon this one has no word for.
        val key = androidx.datastore.preferences.core.stringPreferencesKey("awareness_it")
        dataStore.updateData { prefs ->
            prefs.toMutablePreferences().apply { this[key] = this[key]!!.replaceFirst("\"FOG\"", "\"VOLCANIC_ASH\"") }
        }
        val reread = store.awareness.first()!!
        assertEquals(3, reread.notices.size)
        assertEquals(1, reread.unread.size)
    }

    private class FakeTransport : Interceptor {
        private val routes = linkedMapOf<String, (Request) -> Response>()
        val requests = mutableListOf<Request>()
        var offline = false

        fun route(suffix: String, handler: (Request) -> Response) {
            routes[suffix] = handler
        }

        fun respond(request: Request, code: Int, body: ByteArray) =
            Response.Builder()
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .code(code)
                .message(if (code == 200) "OK" else "")
                .body(body.toResponseBody(null))
                .build()

        override fun intercept(chain: Interceptor.Chain): Response {
            val request = chain.request()
            requests += request
            if (offline) throw IOException("offline")
            val handler = routes.entries.firstOrNull { request.url.toString().endsWith(it.key) }?.value
            return handler?.invoke(request) ?: respond(request, 404, ByteArray(0))
        }
    }

    private companion object {
        /** The CAP of Lombardia's second entry (`.011`), tomorrow's window. */
        const val LombardiaTomorrow = "/api/v1/warnings/feeds-italy/b0d250ef-94a8-4da7-85f9-4c4f6ce824ee"

        /** Each entry's window as the recorded feed gives it, in the issuer's offset. */
        val Windows = mapOf(
            "2.49.0.0.380.3.IT.261203103403.014" to ("2026-12-04T01:00:00+01:00" to "2026-12-05T12:59:00+01:00"),
            "2.49.0.0.380.3.IT.261203103403.015" to ("2026-12-05T01:00:00+01:00" to "2026-12-05T12:59:00+01:00"),
            "2.49.0.0.380.3.IT.261203103403.011" to ("2026-12-05T01:00:00+01:00" to "2026-12-05T12:59:00+01:00"),
            "2.49.0.0.380.3.IT.261203103403.012" to ("2026-12-03T20:00:00+01:00" to "2026-12-04T12:59:00+01:00"),
            "2.49.0.0.380.3.IT.261203103403.010" to ("2026-12-03T20:00:00+01:00" to "2026-12-04T12:59:00+01:00"),
            "2.49.0.0.380.3.IT.261203103403.008" to ("2026-12-03T20:00:00+01:00" to "2026-12-04T12:59:00+01:00"),
            "2.49.0.0.380.3.IT.261203103403.009" to ("2026-12-05T01:00:00+01:00" to "2026-12-05T12:59:00+01:00")
        )
    }
}
