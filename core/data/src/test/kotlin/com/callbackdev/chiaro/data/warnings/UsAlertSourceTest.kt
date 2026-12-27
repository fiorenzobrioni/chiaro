package com.callbackdev.chiaro.data.warnings

import com.callbackdev.chiaro.domain.model.Coordinates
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
        assertNull(statement.ends)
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
}
