package com.callbackdev.chiaro.widget.window

import android.app.Application
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.glance.appwidget.ExperimentalGlanceRemoteViewsApi
import androidx.glance.appwidget.GlanceRemoteViews
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.R
import com.callbackdev.chiaro.readme.MilanRecording
import com.callbackdev.chiaro.ui.format.Formats
import com.callbackdev.chiaro.ui.today.WeatherText
import com.callbackdev.chiaro.ui.today.Headline
import com.callbackdev.chiaro.widget.headline
import com.callbackdev.chiaro.widget.laterHours
import com.callbackdev.chiaro.widget.sentence
import java.time.Instant
import java.util.Locale
import com.callbackdev.chiaro.widget.WidgetKind
import com.callbackdev.chiaro.widget.WidgetModel
import com.callbackdev.chiaro.widget.widgetSchemes
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The window's weather line (20 ott 2026): the hour's temperature and word, only when asked for. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "en-rGB-w384dp-h832dp-xhdpi")
class WindowWeatherTest {

    private val app: Application = ApplicationProvider.getApplicationContext()

    @OptIn(ExperimentalGlanceRemoteViewsApi::class)
    private fun texts(model: WidgetModel, size: DpSize = DpSize(340.dp, 189.dp)): List<String> {
        val composed = runBlocking {
            GlanceRemoteViews().compose(app, size) {
                WindowWidgetContent(model, widgetSchemes(app, model.settings.dynamicColor, model.settings.palette), null)
            }
        }
        val view = composed.remoteViews.apply(app, FrameLayout(app))
        val found = ArrayList<String>()
        fun walk(v: View) {
            if (v is TextView) found += v.text.toString()
            if (v is ViewGroup) for (i in 0 until v.childCount) walk(v.getChildAt(i))
        }
        walk(view)
        return found
    }

    @Test
    fun `the hour's weather is the Now card's own words, and only on request`() {
        val model = MilanRecording.widget(app, WidgetKind.WINDOW)
        val line = WindowText.weatherLine(app, model.content!!, model)
        // The recording of 23 nov 2026 at 09:40: 84% of cover, mostly high (the mean of three
        // models, 18.3), and its light taken under half: «High cloud», the «Velato» of 17 nov
        // 2026, as the hero above it says.
        assertEquals("6° · High cloud", line)
        assertFalse(line in texts(model))
        assertTrue(line in texts(model.copy(look = model.look.copy(windowWeather = true))))
    }

    /** On the tall card the hour's weather brings the next hours under the picture, the «In
     * words» table's own rows, in place of the sky's moments (committente, 20 ott 2026). */
    @Test
    fun `with the hour's weather on, the tall card's rows are the next hours, not the moments`() {
        val model = MilanRecording.widget(app, WidgetKind.WINDOW)
        val content = checkNotNull(model.content)
        val tall = DpSize(340.dp, 293.dp)
        val hours = laterHours(content.strip, content.now)
        assertTrue(hours.size >= 3)
        val clock = Formats.timeFormatter(android.text.format.DateFormat.is24HourFormat(app), Locale.getDefault())
        val firstHour = hours.first().hour.time.format(clock)
        val firstMoment = app.getString(R.string.sky_short_golden)

        val sky = texts(model, tall)
        assertTrue("the sky's rows: $sky", firstMoment in sky)
        assertFalse(firstHour in sky)

        val weather = texts(model.copy(look = model.look.copy(windowWeather = true)), tall)
        assertTrue("the hours' rows: $weather", firstHour in weather)
        assertTrue(app.getString(WeatherText.condition(hours.first().hour.condition.wmoCode)) in weather)
        assertFalse(firstMoment in weather)
    }

    /** With the hour's weather on, the line under the place is the day's headline as «In words»
     * prints it (committente, 21 ott 2026); on a quiet day the sky's sentence, never the hour's
     * word a second time. */
    @Test
    fun `with the hour's weather on, the caption is the day's headline, or the sky's on a quiet day`() {
        val model = MilanRecording.widget(app, WidgetKind.WINDOW)
        val content = checkNotNull(model.content)
        val at = Instant.now()
        val weatherLook = model.look.copy(windowWeather = true)

        val frost = model.copy(
            look = weatherLook,
            content = content.copy(headline = Headline.Frost(content.now.plusHours(3), -2.0))
        )
        val said = checkNotNull(headline(app, frost.content!!, frost.settings.units))
        assertEquals(said, WindowText.caption(app, frost, night = false, at = at))
        assertTrue("the headline under the place: ${texts(frost)}", said in texts(frost))
        // The sky mode keeps the sky's sentence whatever the day's headline.
        assertFalse(said == WindowText.caption(app, frost.copy(look = model.look), night = false, at = at))

        val quiet = model.copy(look = weatherLook, content = content.copy(headline = null))
        assertEquals(
            WindowText.caption(app, quiet.copy(look = model.look), night = false, at = at),
            WindowText.caption(app, quiet, night = false, at = at)
        )
    }

    /**
     * A quiet morning that still changes (9 dic 2026): the recorded Milan at 09:40, «High cloud»
     * and partly cloudy in the evening. A card with no line for the sky says the word first; the
     * window with the hour's weather, whose line says it, gets the turn alone, never the word twice.
     */
    @Test
    fun `a card says the sky of now before the turn, the window's weather line keeps it`() {
        val model = MilanRecording.widget(app, WidgetKind.WINDOW)
        val content = checkNotNull(model.content)
        val calm = content.headline as Headline.Calm
        assertTrue("the recording's morning has its turn", calm.turn != null)
        val word = app.getString(WeatherText.condition(content.report.current.condition.wmoCode))
        val turn = checkNotNull(headline(app, content, model.settings.units))
        assertFalse(turn, turn.startsWith(word))
        val card = sentence(app, content, model.settings.units)
        assertEquals("$word, ${turn.replaceFirstChar { it.lowercase(Locale.ENGLISH) }}", card)

        val weather = model.copy(look = model.look.copy(windowWeather = true))
        assertEquals(turn, WindowText.caption(app, weather, night = false, at = Instant.now()))
        assertTrue(WindowText.weatherLine(app, content, weather).endsWith(word))
    }

    /**
     * A quiet evening of ground frost (10 dic 2026): the cards say the frost after the sky's word
     * for now, as they say a morning's turn; the window with the hour's weather the frost alone.
     * Until then a frosty evening left the cards to the sky's word and nothing else.
     */
    @Test
    fun `a card says the ground frost after the sky of now, the window's weather line the frost alone`() {
        val model = MilanRecording.widget(app, WidgetKind.WINDOW)
        val frosty = checkNotNull(model.content).copy(
            headline = Headline.Calm(Headline.Calm.Dry.Days(7), Headline.Calm.Warmth.Frost)
        )
        val word = app.getString(WeatherText.condition(frosty.report.current.condition.wmoCode))
        assertEquals("$word, ground frost tonight", sentence(app, frosty, model.settings.units))
        assertEquals("Ground frost tonight", headline(app, frosty, model.settings.units))
        val morning = frosty.copy(headline = Headline.Calm(null, null, morningFrost = true))
        assertEquals("$word, ground frost this morning", sentence(app, morning, model.settings.units))
        // A morning whose air freezes too (12 dic 2026): the frost, on the cards and the window.
        val freezing = frosty.copy(headline = Headline.Calm(null, null, morningFrost = true, airFreezes = true))
        assertEquals("$word, frost this morning", sentence(app, freezing, model.settings.units))
        assertEquals("Frost this morning", headline(app, freezing, model.settings.units))
        val weather = model.copy(content = frosty, look = model.look.copy(windowWeather = true))
        assertEquals("Ground frost tonight", WindowText.caption(app, weather, night = true, at = Instant.now()))
        // An evening that already freezes (12 dic 2026): the frost, in the same places.
        val evening = frosty.copy(headline = Headline.Calm(Headline.Calm.Dry.Days(7), Headline.Calm.Warmth.Freeze))
        assertEquals("$word, frost tonight", sentence(app, evening, model.settings.units))
        assertEquals("Frost tonight", headline(app, evening, model.settings.units))
        val freezingWindow = model.copy(content = evening, look = model.look.copy(windowWeather = true))
        assertEquals("Frost tonight", WindowText.caption(app, freezingWindow, night = true, at = Instant.now()))
    }
}
