package com.callbackdev.chiaro.data.warnings

import android.util.Xml
import java.io.InputStream
import org.xmlpull.v1.XmlPullParser

/**
 * One `<entry>` of MeteoAlarm's Atom, as strings: where the awareness is, where its CAP is,
 * and the three fields that say whether it is worth downloading. The level and the
 * phenomenon are NOT here: the entry carries them only as prose (`cap:event`, sixty forms
 * among twenty-two producers on 11 set 2026), and they are read from the CAP's parameters.
 */
data class AwarenessEntry(
    /** `cap:geocode` named `EMMA_ID`, or null when the entry has none. */
    val areaCode: String?,
    /** The `application/cap+xml` link. */
    val capUrl: String?,
    val identifier: String?,
    val expires: String?,
    val status: String?,
    val messageType: String?
)

/** The feed read whole: its own `<updated>` and every entry in the order it lists them. */
data class AwarenessAtom(
    val updated: String?,
    val entries: List<AwarenessEntry>
)

/**
 * A pull-parser for MeteoAlarm's legacy Atom, as thin as [CapParser]: the few elements the
 * source acts on, everything else skipped. Tested on the feed Italy served on 4 dic 2026
 * (`src/test/resources/meteoalarm`), seven yellow fogs over four regions.
 */
object AwarenessFeedParser {

    fun parse(input: InputStream): AwarenessAtom {
        val parser = Xml.newPullParser()
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, true)
        parser.setInput(input, null)
        parser.nextTag()
        require(parser.name == "feed") { "not an Atom feed: <${parser.name}>" }

        var updated: String? = null
        val entries = mutableListOf<AwarenessEntry>()
        parser.children {
            when (parser.name) {
                "updated" -> updated = parser.nextText().trim()
                "entry" -> entries += readEntry(parser)
                else -> parser.skip()
            }
        }
        return AwarenessAtom(updated = updated, entries = entries)
    }

    private fun readEntry(parser: XmlPullParser): AwarenessEntry {
        var areaCode: String? = null
        var capUrl: String? = null
        var identifier: String? = null
        var expires: String? = null
        var status: String? = null
        var messageType: String? = null
        parser.children {
            when (parser.name) {
                "geocode" -> {
                    var name = ""
                    var value = ""
                    parser.children {
                        when (parser.name) {
                            "valueName" -> name = parser.nextText()
                            "value" -> value = parser.nextText()
                            else -> parser.skip()
                        }
                    }
                    if (name.trim() == "EMMA_ID" && value.isNotBlank()) areaCode = value.trim()
                }
                "link" -> {
                    if (parser.getAttributeValue(null, "type") == "application/cap+xml") {
                        capUrl = parser.getAttributeValue(null, "href")
                    }
                    parser.skip()
                }
                "identifier" -> identifier = parser.nextText().trim()
                "expires" -> expires = parser.nextText().trim()
                "status" -> status = parser.nextText().trim()
                "message_type" -> messageType = parser.nextText().trim()
                else -> parser.skip()
            }
        }
        return AwarenessEntry(areaCode, capUrl, identifier, expires, status, messageType)
    }

    private inline fun XmlPullParser.children(onChild: () -> Unit) {
        while (next() != XmlPullParser.END_TAG) {
            if (eventType == XmlPullParser.START_TAG) onChild()
        }
    }

    private fun XmlPullParser.skip() {
        var depth = 1
        while (depth != 0) {
            when (next()) {
                XmlPullParser.END_TAG -> depth--
                XmlPullParser.START_TAG -> depth++
            }
        }
    }
}
