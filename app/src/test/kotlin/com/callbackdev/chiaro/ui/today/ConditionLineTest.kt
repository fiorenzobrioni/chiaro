package com.callbackdev.chiaro.ui.today

import android.content.Context
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.createFontFamilyResolver
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.core.app.ApplicationProvider
import com.callbackdev.chiaro.R
import com.callbackdev.chiaro.ui.theme.ChiaroTypography
import com.callbackdev.chiaro.ui.theme.tabular
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * What the air feels like, beside the sky's word (14 dic 2026, the committente: at the end of the
 * day's figures «percepiti −1°» read as theirs). On the word's line where the two fit, on a line
 * of its own where they do not ([ConditionLine], [feelsBesideWord]).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "it")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ConditionLineTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    /** Measured at a density of 1, so a pixel is a dp. */
    private fun beside(word: String, feels: String, widthDp: Int, fontScale: Float = 1f): Boolean =
        feelsBesideWord(
            TextMeasurer(createFontFamilyResolver(context), Density(1f, fontScale), LayoutDirection.Ltr),
            word, ChiaroTypography.titleLarge,
            " · " + feels.replaceFirstChar { it.lowercase() }, ChiaroTypography.bodyLarge.tabular(),
            widthDp
        )

    private val feels get() = context.getString(R.string.feels_like, "-12°")

    @Test
    fun `the feels-like stands beside a word on a phone's hero`() {
        // A 384 dp phone leaves the hero 352 dp.
        assertTrue(beside(context.getString(R.string.cond_clear), feels, 352))
        assertTrue(beside(context.getString(R.string.cond_mostly_clear), feels, 352))
        assertTrue(beside(context.getString(R.string.cond_thunderstorm_possible), feels, 352))
    }

    @Test
    fun `where the two do not fit one line it takes its own`() {
        assertFalse(beside(context.getString(R.string.cond_unknown), feels, 300))
        assertFalse(beside(context.getString(R.string.cond_clear), feels, 150))
    }

    @Test
    fun `a larger font asks for more room`() {
        val word = context.getString(R.string.cond_thunderstorm_possible)
        assertTrue(beside(word, feels, 352, fontScale = 1f))
        assertFalse(beside(word, feels, 352, fontScale = 1.3f))
    }

    @Test
    fun `it says it is the feels-like`() {
        assertEquals("Percepiti -12°", feels)
    }
}
