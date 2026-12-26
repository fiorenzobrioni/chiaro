package com.callbackdev.chiaro.data

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Test
import org.w3c.dom.Element

/** What Settings says of Android's backup, held to the rules Android reads (26 dic 2026). */
class BackupRulesTest {
    private val rules =
        DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(backupRules()).documentElement

    @Test
    fun `the backup carries the stores, without the recent searches`() {
        for (section in listOf("cloud-backup", "device-transfer")) {
            assertEquals(listOf("datastore"), paths(section))
            assertEquals(listOf("datastore/search_history.preferences_pb"), paths(section, "exclude"))
        }
    }

    @Test
    fun `the cloud copy is made only when it can be encrypted`() {
        val cloud = rules.getElementsByTagName("cloud-backup").item(0) as Element
        assertEquals("true", cloud.getAttribute("disableIfNoEncryptionCapabilities"))
    }

    private fun paths(section: String, tag: String = "include"): List<String> {
        val nodes = (rules.getElementsByTagName(section).item(0) as Element).getElementsByTagName(tag)
        return (0 until nodes.length).map { (nodes.item(it) as Element).getAttribute("path") }
    }

    /** The app's backup rules, found from this module's folder, where the unit tests run. */
    private fun backupRules(): File {
        val relative = "app/src/main/res/xml/data_extraction_rules.xml"
        return generateSequence(File("").absoluteFile) { it.parentFile }.map { File(it, relative) }.first { it.isFile }
    }
}
