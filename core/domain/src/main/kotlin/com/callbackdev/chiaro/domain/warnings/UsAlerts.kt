package com.callbackdev.chiaro.domain.warnings

import com.callbackdev.chiaro.domain.model.City
import java.time.Duration
import java.time.Instant

// The National Weather Service's alerts, for places in the United States (committente, 27 dic
// 2026; PLANNING, «Le allerte del NWS»). The authority itself, as the Dipartimento is in Italy, so
// these ARE the official alert; but not a bulletin a day with a level a zone. The service answers
// for a point, with what is in force there now: tens of kinds of event, each with its own hours and
// its own text. Hence a model of its own and not more values in [WarningHazard], whose bulletin says
// whole days: «oggi fino a mezzanotte» of a warning that ends at seven would be a lie.

/**
 * The service's own three steps, and the level each is drawn at: an advisory asks to be aware, a
 * watch to be ready, a warning to act. The last word of the event says which.
 */
enum class UsAlertClass(val level: WarningLevel) {
    ADVISORY(WarningLevel.YELLOW),
    WATCH(WarningLevel.ORANGE),
    WARNING(WarningLevel.RED)
}

/** What an alert is of, as far as the app has a word of its own for it; [OTHER] says the service's. */
enum class UsHazard(private vararg val words: String) {
    TORNADO("tornado"),
    HURRICANE("hurricane", "typhoon", "extreme wind"),
    TROPICAL_STORM("tropical"),
    STORM_SURGE("storm surge"),
    TSUNAMI("tsunami"),
    THUNDERSTORM("thunderstorm"),
    FLASH_FLOOD("flash flood"),
    COASTAL_FLOOD("coastal flood", "lakeshore flood"),
    FLOOD("flood", "hydrologic"),
    ICE("ice storm", "freezing rain"),
    FREEZING_FOG("freezing fog"),
    SNOW("blizzard", "winter", "snow"),
    AVALANCHE("avalanche"),
    WIND("wind"),
    HEAT("heat"),
    COLD("cold"),
    FROST("freeze", "frost"),
    FOG("fog"),
    FIRE("red flag", "fire"),
    DUST("dust"),
    AIR("air quality", "air stagnation", "smoke", "ashfall"),
    SURF("surf", "rip current", "beach"),
    OTHER;

    companion object {
        /** The first whose words the event has: the order is the enum's, «flash flood» before «flood»,
         * «extreme cold» and «wind chill» after the wind that is not in them. */
        fun of(event: String): UsHazard {
            val name = event.lowercase()
            if ("wind chill" in name) return COLD
            return entries.firstOrNull { hazard -> hazard.words.any { it in name } } ?: OTHER
        }
    }
}

/** One alert in force, or still ahead, at a point. */
data class UsAlert(
    /**
     * The same event across its updates: the office, the phenomenon, the class and its number from
     * the VTEC line, with the year it was first read in ([UsAlertEngine.keyOf]). Every update has a
     * new CAP identifier, and three a day would have rung three times. Where there is no VTEC (a
     * special statement, an air quality alert): the office, the name and the office's day, so that
     * kind rings once a day at most.
     */
    val key: String,
    /** The service's name for it, «High Wind Watch». */
    val event: String,
    val kind: UsAlertClass,
    val hazard: UsHazard,
    val onset: Instant,
    /** Null is «until further notice», which only the service can say: a river in flood has no hour
     * ([UsAlertEngine.isOpenEnded]). A statement that names no end ends with its text. */
    val ends: Instant?,
    /** When this text is replaced or lapses, which is not when the event ends. */
    val expires: Instant,
    val sent: Instant,
    /** The office that wrote it, «NWS Caribou ME». */
    val office: String?,
    /** The service's own words, unchanged and in English. */
    val description: String?,
    val instruction: String?
) {
    val level: WarningLevel get() = kind.level

    fun isOver(now: Instant): Boolean = !now.isBefore(ends ?: expires)
}

/** What the service answered for one place, and when. */
data class UsAlertReading(
    val checkedAt: Instant,
    val alerts: List<UsAlert>,
    /** Something in the answer could not be read: what is here is not all there is. */
    val unread: Boolean = false
)

/** What a page may say of a place: an absence is an answer only when somebody has just looked. */
sealed interface UsAlertAnswer {

    /** Not a place of the service's. */
    data object NotCovered : UsAlertAnswer

    /** One of its places, and never asked. */
    data object Waiting : UsAlertAnswer

    /** [alerts] still ahead, the highest class first; [stale] when the last look is too old to say «none». */
    data class Read(
        val alerts: List<UsAlert>,
        val checkedAt: Instant,
        val stale: Boolean,
        val unread: Boolean
    ) : UsAlertAnswer
}

object UsAlertEngine {

    /** The States and the territories the service answers for, by the geocoder's country code. */
    private val Covered = setOf("US", "PR", "VI", "GU", "AS", "MP")

    fun covers(city: City): Boolean = city.countryCode?.uppercase() in Covered

    /**
     * How old a look may be before «no alerts» stops being an answer. Two hours, where the levels of
     * Italy have six: a thunderstorm warning lives half an hour.
     */
    val StaleAfter: Duration = Duration.ofHours(2)

    /**
     * For who is at sea, on a point that is a city: San Juan's answer on 27 dic 2026 was a «Small
     * Craft Advisory». «Storm Warning» is the sea's too; on land it is a winter or a tropical one.
     */
    private val AtSea = setOf(
        "small craft", "gale", "hazardous seas", "freezing spray", "brisk wind", "low water",
        "marine weather", "special marine"
    )

    fun isMarine(event: String): Boolean {
        val name = event.lowercase()
        return AtSea.any { it in name } || name == "storm warning" || name == "storm watch" ||
            name.startsWith("hurricane force wind")
    }

    /**
     * The step an event is of. A name that ends in none of the three (a statement, an «Air Quality
     * Alert», an outlook) is the lowest; an emergency is the highest.
     */
    fun kindOf(event: String): UsAlertClass {
        val name = event.lowercase()
        return when {
            name.endsWith("warning") || "emergency" in name -> UsAlertClass.WARNING
            name.endsWith("watch") -> UsAlertClass.WATCH
            else -> UsAlertClass.ADVISORY
        }
    }

    /**
     * «/O.EXT.KCAR.FA.A.0005.261228T1800Z-…/» → «KCAR.FA.A.0005.2026», of the first line that is
     * not the closing of another event: a watch that becomes a warning carries both, the watch's
     * with «UPG». Null without one.
     *
     * The numbers start again every January and the line does not say of which year it is, so
     * [year] is the one of the text; but an event that goes on into the new year keeps its number
     * and is the one already [held], or every river in flood would ring again on 1 January. Only a
     * new event («NEW») never takes a held one's year.
     */
    fun keyOf(vtec: List<String>, year: Int, held: Collection<String> = emptyList()): String? {
        val event = inForce(vtec) ?: return null
        val number = event.subList(2, 6).joinToString(".")
        return held.firstOrNull { event[1] != "NEW" && it.startsWith("$number.") } ?: "$number.$year"
    }

    /**
     * Whether [vtec] only closes events: a cancellation. The service leaves one among the alerts in
     * force for hours, under the event's own name and end, and not always as a «Cancel» message (27 dic
     * 2026: a High Surf Advisory «has been cancelled», an «Alert» still served after an hour and a half).
     */
    fun isClosed(vtec: List<String>): Boolean = events(vtec).isNotEmpty() && inForce(vtec) == null

    /** Whether the event has no end the service can say, which it writes as an hour of zeros. */
    fun isOpenEnded(vtec: List<String>): Boolean = inForce(vtec)?.getOrNull(6)?.endsWith("-000000T0000Z") == true

    private fun events(vtec: List<String>): List<List<String>> = vtec.map { it.trim('/').split('.') }.filter { it.size >= 6 }

    private fun inForce(vtec: List<String>): List<String>? = events(vtec).firstOrNull { it[1] !in Closing }

    private val Closing = setOf("UPG", "CAN", "EXP")

    fun live(reading: UsAlertReading, now: Instant): List<UsAlert> =
        reading.alerts.filterNot { it.isOver(now) }
            .sortedWith(compareByDescending<UsAlert> { it.level }.thenBy { it.onset })

    fun answer(city: City, reading: UsAlertReading?, now: Instant): UsAlertAnswer = when {
        !covers(city) -> UsAlertAnswer.NotCovered
        reading == null -> UsAlertAnswer.Waiting
        else -> UsAlertAnswer.Read(
            alerts = live(reading, now),
            checkedAt = reading.checkedAt,
            stale = Duration.between(reading.checkedAt, now) > StaleAfter,
            unread = reading.unread
        )
    }

    /**
     * The alerts a notification says for a place, or empty: every one from [minLevel] up, when at
     * least one of them has not been [told]. An event that changes its hours is not news; one that
     * goes from a watch to a warning is another event, with another key.
     */
    fun toSay(alerts: List<UsAlert>, minLevel: WarningLevel, placeKey: String, told: Set<String>): List<UsAlert> {
        val worth = alerts.filter { it.level >= maxOf(minLevel, WarningLevel.YELLOW) }
        return if (worth.all { token(placeKey, it) in told }) emptyList() else worth
    }

    fun token(placeKey: String, alert: UsAlert): String = "$placeKey:${alert.key}"
}
