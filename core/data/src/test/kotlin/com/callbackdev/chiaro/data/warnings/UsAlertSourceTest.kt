package com.callbackdev.chiaro.data.warnings

import com.callbackdev.chiaro.domain.model.Coordinates
import com.callbackdev.chiaro.domain.warnings.UsAlert
import com.callbackdev.chiaro.domain.warnings.UsAlertClass
import java.time.Instant
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Read from eight entries the service had in force on 27 dic 2026, texts shortened. */
class UsAlertSourceTest {

    private val now: Instant = Instant.parse("2026-12-27T17:00:00Z")
    private val recorded = checkNotNull(javaClass.getResource("/nws/alerts-2026-12-27.json")).readText()
    private var asked: String? = null

    private fun source(code: Int = 200, body: String = recorded) = UsAlertSource(
        OkHttpClient.Builder().addInterceptor(
            Interceptor { chain ->
                asked = chain.request().url.toString()
                Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1).code(code).message("-")
                    .body(body.toResponseBody()).build()
            }
        ).build()
    )

    private fun read(code: Int = 200, body: String = recorded) =
        runBlocking { source(code, body).at(Coordinates(40.7143, -74.006), now) }

    @Test
    fun `the recorded answer reads, the sea's left out`() {
        val reading = read()!!
        assertEquals("https://api.weather.gov/alerts/active?point=40.71,-74.01", asked)
        assertEquals(
            setOf("Flood Watch", "Special Weather Statement", "High Wind Watch", "Dense Fog Advisory", "Flood Warning", "Winter Storm Warning"),
            reading.alerts.map { it.event }.toSet()
        )
        assertEquals(false, reading.unread)
        val wind = reading.alerts.first { it.event == "High Wind Watch" }
        assertEquals("KSTO.HW.A.0001.2026", wind.key)
        assertEquals(UsAlertClass.WATCH, wind.kind)
        assertEquals(Instant.parse("2026-12-31T03:00:00Z"), wind.ends)
        val statement = reading.alerts.first { it.event == "Special Weather Statement" }
        // It names no end, and is over when its text is: never «until further notice».
        assertEquals(Instant.parse("2026-12-27T13:30:00Z"), statement.ends)
        assertTrue(statement.key, "Special Weather Statement" in statement.key)
    }

    @Test
    fun `an entry that does not read is said, the others stay`() {
        val reading = read(body = recorded.replaceFirst("\"expires\": \"", "\"expires\": \"soon "))!!
        assertTrue(reading.unread)
        assertEquals(5, reading.alerts.size)
    }

    @Test
    fun `nothing in force is an answer, a failure is not`() {
        assertEquals(0, read(body = """{"type":"FeatureCollection","features":[]}""")!!.alerts.size)
        assertNull(read(code = 503, body = ""))
        assertNull(read(body = "<html>"))
        assertNull(read(body = "{}"))
    }

    @Test
    fun `a test, a cancellation and what is not weather are not alerts`() {
        assertEquals(0, read(body = recorded.replace("\"Actual\"", "\"Test\""))!!.alerts.size)
        assertEquals(0, read(body = recorded.replace(Regex("\"messageType\": \"\\w+\""), "\"messageType\": \"Cancel\""))!!.alerts.size)
        val child = recorded.replace("Special Weather Statement", "Child Abduction Emergency").replace("\"Met\"", "\"Rescue\"")
        assertTrue(read(body = child)!!.alerts.none { "Child" in it.event })
    }

    private fun entry(event: String, sent: String, vtec: String? = null, ends: String? = null, expires: String = "2027-01-09T00:00:00Z") =
        """{"features":[{"properties":{"id":"urn:$sent","status":"Actual","messageType":"Alert","category":"Met","event":"$event",
            "senderName":"NWS Eureka CA","sent":"$sent","onset":"$sent","expires":"$expires","ends":${ends?.let { "\"$it\"" }},
            "parameters":{${vtec?.let { "\"VTEC\":[\"$it\"]" }.orEmpty()}}}}]}"""

    /** As served at Arcata at 16:05 UTC on 27 dic 2026, an hour and a half after it was cancelled. */
    @Test
    fun `an alert that has been cancelled is not in force, whatever its message is called`() {
        val body = entry(
            "High Surf Advisory", "2026-12-27T06:33:00-08:00", "/O.CAN.KEKA.SU.Y.0010.000000T0000Z-261227T2100Z/",
            ends = "2026-12-27T13:00:00-08:00", expires = "2026-12-27T06:48:48-08:00"
        )
        val reading = read(body = body)!!
        assertTrue(reading.alerts.isEmpty())
        assertEquals(false, reading.unread)
        assertEquals(1, read(body = body.replace("O.CAN", "O.CON"))!!.alerts.size)
    }

    @Test
    fun `a river in flood has no end, and keeps its key into the new year`() {
        val line = "/O.CON.KAKQ.FL.W.0009.000000T0000Z-000000T0000Z/"
        fun flood(sent: String, held: List<UsAlert> = emptyList()) =
            source().read(entry("Flood Warning", sent, line), now, held)!!.alerts.single()
        val before = flood("2026-12-31T10:00:00-05:00")
        assertNull(before.ends)
        assertEquals("KAKQ.FL.W.0009.2026", before.key)
        assertEquals(before.key, flood("2027-01-01T10:00:00-05:00", held = listOf(before)).key)
    }

    @Test
    fun `a statement's day is the office's, not Greenwich's`() {
        fun key(sent: String) = read(body = entry("Special Weather Statement", sent))!!.alerts.single().key
        assertEquals(key("2026-12-27T18:30:00-05:00"), key("2026-12-27T19:30:00-05:00"))
        assertTrue(key("2026-12-27T19:30:00-05:00") != key("2026-12-28T08:00:00-05:00"))
    }
}
