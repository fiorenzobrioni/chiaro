package com.callbackdev.chiaro.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/**
 * The colors Material has no slot for (DESIGN.md §2.3): verdicts, and the ramps that
 * carry a weather quantity.
 *
 * They do not follow the generated scheme and they must not: a verdict means the same
 * thing whatever the wallpaper is, and a rain ramp derived from someone's photo of a
 * sunset would stop being readable. The dark values are SELECTED for dark, never the
 * light ones flipped.
 */
@Immutable
data class VerdictColors(val ink: Color, val container: Color)

@Immutable
data class ChiaroColors(
    val pass: VerdictColors,
    val unstable: VerdictColors,
    val fail: VerdictColors,
    val unknown: VerdictColors,
    /**
     * The three levels of an official warning (Fase 11), one `VerdictColors` each
     * because they are the same shape of statement: a mark in the ink, a ground in the
     * container. They are NOT the verdict tokens under other names — `unstable` says
     * "this data is old", a yellow warning is an authority grading a day — and §2.3
     * carries the measurement that says the color cannot be the carrier anyway.
     */
    val warningYellow: VerdictColors,
    val warningOrange: VerdictColors,
    val warningRed: VerdictColors,
    /** Five steps, one hue, monotonic in luminance. Index 0 is "almost none".
     * This is the ramp of the MARKS — a sparkline, a drift cell, a swatch. It never
     * carries text: its light end is a fill on paper, not an ink (§2.3). */
    val rainRamp: List<Color>,
    /** The same quantity, selected for FIGURES: five steps, the same hue family, every
     * one of them at or above 4.5:1 on the surface (§2.3, §10). */
    val rainInkRamp: List<Color>,
    /** Seven steps, diverging, the middle one neutral. [temperatureAt] anchors it. */
    val temperatureRamp: List<Color>,
    /**
     * The details grid's tracks (design review, 23 set 2026): one hue per quantity, light
     * to dark, monotonic in luminance — MARKS, like [rainRamp], never ink. The UV index
     * is warm (the WHO's green-to-violet scale is a rainbow, §9.1, and its bands collapse
     * under deuteranopia; the word under the number carries the band), the air index is
     * violet, pollen is the green of what makes it. Humidity is water and draws on
     * [rainRamp].
     */
    val uvRamp: List<Color>,
    val airRamp: List<Color>,
    val pollenRamp: List<Color>,
    /** Five steps, diverging around 1013 hPa, the middle one neutral: low pressure a
     * slate blue, high a sand amber — the same light-peaked shape as [temperatureRamp]. */
    val pressureRamp: List<Color>
) {
    /**
     * "This data is old" and "the sky is iffy" are the same class of statement, so they
     * do not learn two colors.
     */
    val freshness: VerdictColors get() = unstable

    /** The ramp step for a probability, interpolated. For marks only: see [rainInkAt]. */
    fun rainAt(percent: Int): Color = sample(rainRamp, percent.coerceIn(0, 100) / 100f)

    /**
     * The ink for a printed probability. Zero is the quiet end of this ramp and not a
     * different color: a figure that jumped to the secondary text role at 0% read as the
     * heaviest thing in a row of pale blues, which is backwards — 0% is the one number in
     * the column with nothing to say (reported on device, 6 set 2026). Legibility is why
     * the fill ramp cannot do this job: `rainAt(15)` is 1.3:1 on paper.
     */
    fun rainInkAt(percent: Int): Color = sample(rainInkRamp, percent.coerceIn(0, 100) / 100f)

    /**
     * The ramp step for a temperature. The scale is anchored to the WORLD — −5 °C at one
     * end, 35 °C at the other, 15 °C exactly in the middle — and never to the range of
     * whatever is on screen (DESIGN.md §9.1): a scale that re-anchors itself makes a mild
     * week look like a heatwave.
     */
    fun temperatureAt(celsius: Double): Color =
        sample(temperatureRamp, (((celsius - ANCHOR_LOW) / (ANCHOR_HIGH - ANCHOR_LOW)).toFloat()).coerceIn(0f, 1f))

    /** A step of any of the tracks' ramps, for a position 0..1 on its world scale. */
    fun rampAt(ramp: List<Color>, fraction: Float): Color = sample(ramp, fraction.coerceIn(0f, 1f))

    private fun sample(ramp: List<Color>, t: Float): Color {
        val pos = t * (ramp.size - 1)
        val low = pos.toInt().coerceIn(0, ramp.size - 1)
        val high = (low + 1).coerceAtMost(ramp.size - 1)
        return lerp(ramp[low], ramp[high], pos - low)
    }

    companion object {
        const val ANCHOR_LOW = -5.0
        const val ANCHOR_MID = 15.0
        const val ANCHOR_HIGH = 35.0
    }
}

// Retuned on the color pass (3 set 2026): chroma up at held WCAG luminance, so every
// measured ratio of DESIGN.md §2.3 kept its number. `unknown` deliberately did not
// move: not knowing is not a state with a color. `PaletteContrastTest` re-measured.
internal val ChiaroLightColors = ChiaroColors(
    pass = VerdictColors(Color(0xFF005D2D), Color(0xFFD1EDD9)),
    unstable = VerdictColors(Color(0xFF7A5200), Color(0xFFFDE5AE)),
    fail = VerdictColors(Color(0xFF950700), Color(0xFFFFDCD7)),
    unknown = VerdictColors(Color(0xFF4F5359), Color(0xFFE7E7E4)),
    warningYellow = VerdictColors(Color(0xFF5C4700), Color(0xFFFCC800)),
    warningOrange = VerdictColors(Color(0xFF763900), Color(0xFFFFC299)),
    warningRed = VerdictColors(Color(0xFF990003), Color(0xFFFFBFB5)),
    rainRamp = listOf(
        Color(0xFFDFEFFC), Color(0xFFAFD9F6), Color(0xFF76BCEC),
        Color(0xFF2E97DE), Color(0xFF006FAC)
    ),
    rainInkRamp = listOf(
        Color(0xFF5F7281), Color(0xFF426780), Color(0xFF1D5C81),
        Color(0xFF00507E), Color(0xFF004470)
    ),
    temperatureRamp = listOf(
        Color(0xFF006FAC), Color(0xFF4CA5D8), Color(0xFF9CC9E7), Color(0xFFDCD7CC),
        Color(0xFFFABD72), Color(0xFFE67E00), Color(0xFFB85100)
    ),
    uvRamp = listOf(
        Color(0xFFFDE8B0), Color(0xFFFAC66A), Color(0xFFF29A2E),
        Color(0xFFD9661A), Color(0xFFA8400F)
    ),
    airRamp = listOf(
        Color(0xFFECE4F5), Color(0xFFCFB9E8), Color(0xFFA98AD3),
        Color(0xFF7E5AB5), Color(0xFF55338C)
    ),
    pollenRamp = listOf(
        Color(0xFFEEF3C8), Color(0xFFD2E08A), Color(0xFFA9C24A),
        Color(0xFF7C9A22), Color(0xFF556F12)
    ),
    pressureRamp = listOf(
        Color(0xFF5B7FA8), Color(0xFFA6BBD3), Color(0xFFDCD7CC),
        Color(0xFFE6C78A), Color(0xFFC99A3A)
    )
)

internal val ChiaroDarkColors = ChiaroColors(
    pass = VerdictColors(Color(0xFF54DC88), Color(0xFF003F23)),
    unstable = VerdictColors(Color(0xFFFFBC27), Color(0xFF3F2F00)),
    fail = VerdictColors(Color(0xFFFFB4AB), Color(0xFF560705)),
    unknown = VerdictColors(Color(0xFFA8ADB6), Color(0xFF2B2B2E)),
    warningYellow = VerdictColors(Color(0xFFF4C100), Color(0xFF534000)),
    warningOrange = VerdictColors(Color(0xFFFFB889), Color(0xFF6B3300)),
    warningRed = VerdictColors(Color(0xFFFFB5AA), Color(0xFF8B0003)),
    rainRamp = listOf(
        Color(0xFF0E2E44), Color(0xFF004B6F), Color(0xFF006C98),
        Color(0xFF0092C8), Color(0xFF55BCEC)
    ),
    rainInkRamp = listOf(
        Color(0xFF768996), Color(0xFF759BB3), Color(0xFF71ADD0),
        Color(0xFF6FBFEB), Color(0xFF76D1FF)
    ),
    temperatureRamp = listOf(
        Color(0xFF63B8EA), Color(0xFF1791D2), Color(0xFF0070AB), Color(0xFF4A4740),
        Color(0xFF985E00), Color(0xFFC87400), Color(0xFFF29300)
    ),
    uvRamp = listOf(
        Color(0xFF4A2A08), Color(0xFF7A4210), Color(0xFFB8621A),
        Color(0xFFE8872A), Color(0xFFFFB55C)
    ),
    airRamp = listOf(
        Color(0xFF2A1B40), Color(0xFF432B66), Color(0xFF654292),
        Color(0xFF8E68C0), Color(0xFFBC9BEA)
    ),
    pollenRamp = listOf(
        Color(0xFF26300A), Color(0xFF3E4E12), Color(0xFF607A1E),
        Color(0xFF8BAA36), Color(0xFFB8D65E)
    ),
    pressureRamp = listOf(
        Color(0xFF7FA6D6), Color(0xFF4D6F96), Color(0xFF4A4740),
        Color(0xFF8C6A2E), Color(0xFFD6A24A)
    )
)

/**
 * The vivid palette's half of §2.3, GENERATED from the two sets above by
 * `tools/gen_vivid.py`: same hue, same WCAG luminance, chroma to the sRGB gamut edge or
 * ×1.8 of paper's, whichever comes first.
 *
 * Because contrast is a function of luminance alone and the luminance is held, **every
 * ratio §2.3 prints for the paper palette is the ratio these tokens measure too** —
 * `PaletteContrastTest` runs over both sets and asserts exactly that rather than taking
 * it on trust.
 *
 * Several tokens come out identical to paper's, the light verdict inks among them. That
 * is not the generator giving up: after the 3 set 2026 color pass those inks already sit
 * ON the gamut edge at the luminance 4.5:1 allows them, and sRGB has nothing left to
 * give at that brightness. Where the vivid palette is visibly vivid is the fills, the
 * ramps and the sky — the tokens whose luminance was never the constraint.
 *
 * Do not hand-edit: change the paper values, regenerate, and re-measure.
 */
internal val VividLightColors = ChiaroColors(
    pass = VerdictColors(Color(0xFF005D2D), Color(0xFFBFF2CE)),
    unstable = VerdictColors(Color(0xFF7A5200), Color(0xFFFFE5A8)),
    fail = VerdictColors(Color(0xFF950700), Color(0xFFFFDCD7)),
    unknown = VerdictColors(Color(0xFF4C535E), Color(0xFFE7E7E2)),
    warningYellow = VerdictColors(Color(0xFF5C4700), Color(0xFFFCC800)),
    warningOrange = VerdictColors(Color(0xFF763900), Color(0xFFFFC299)),
    warningRed = VerdictColors(Color(0xFF990003), Color(0xFFFFBFB5)),
    rainRamp = listOf(
        Color(0xFFDCEFFF), Color(0xFFA4DAFF), Color(0xFF57BEFF),
        Color(0xFF0097E8), Color(0xFF006FAC)
    ),
    rainInkRamp = listOf(
        Color(0xFF50738F), Color(0xFF136997), Color(0xFF005C88),
        Color(0xFF00507E), Color(0xFF004470)
    ),
    temperatureRamp = listOf(
        Color(0xFF006FAC), Color(0xFF00A6EB), Color(0xFF7BCCFF), Color(0xFFE0D7C3),
        Color(0xFFFFBB66), Color(0xFFE67E00), Color(0xFFB85100)
    ),
    uvRamp = listOf(
        Color(0xFFFFE8AA), Color(0xFFFFC559), Color(0xFFF89700),
        Color(0xFFDE6300), Color(0xFFAC3D00)
    ),
    airRamp = listOf(
        Color(0xFFF0E2FF), Color(0xFFD7B3FF), Color(0xFFB87AFF),
        Color(0xFF9138EF), Color(0xFF6300BA)
    ),
    pollenRamp = listOf(
        Color(0xFFEEF5A6), Color(0xFFCFE408), Color(0xFFA6C400),
        Color(0xFF7A9B00), Color(0xFF546F00)
    ),
    pressureRamp = listOf(
        Color(0xFF387FCA), Color(0xFF96BCE7), Color(0xFFE0D7C3),
        Color(0xFFFBC23E), Color(0xFFD09800)
    )
)

internal val VividDarkColors = ChiaroColors(
    pass = VerdictColors(Color(0xFF00E079), Color(0xFF003F23)),
    unstable = VerdictColors(Color(0xFFFFBC27), Color(0xFF3F2F00)),
    fail = VerdictColors(Color(0xFFFFB4AB), Color(0xFF590001)),
    unknown = VerdictColors(Color(0xFFA4ADBD), Color(0xFF2B2B30)),
    warningYellow = VerdictColors(Color(0xFFF4C100), Color(0xFF534000)),
    warningOrange = VerdictColors(Color(0xFFFFB889), Color(0xFF6B3300)),
    warningRed = VerdictColors(Color(0xFFFFB5AA), Color(0xFF8B0003)),
    rainRamp = listOf(
        Color(0xFF002E4A), Color(0xFF004B6F), Color(0xFF006C98),
        Color(0xFF0092C8), Color(0xFF00BEFD)
    ),
    rainInkRamp = listOf(
        Color(0xFF688BA2), Color(0xFF539ECA), Color(0xFF22B1F1),
        Color(0xFF42C1FF), Color(0xFF76D1FF)
    ),
    temperatureRamp = listOf(
        Color(0xFF2FBAFF), Color(0xFF0091D5), Color(0xFF0070AB), Color(0xFF4C473A),
        Color(0xFF985E00), Color(0xFFC87400), Color(0xFFF29300)
    ),
    uvRamp = listOf(
        Color(0xFF4D2900), Color(0xFF7E4000), Color(0xFFBD5F00),
        Color(0xFFEF8300), Color(0xFFFFB55C)
    ),
    airRamp = listOf(
        Color(0xFF320D58), Color(0xFF4F0E8C), Color(0xFF771CC4),
        Color(0xFFA14CF7), Color(0xFFC394FF)
    ),
    pollenRamp = listOf(
        Color(0xFF253100), Color(0xFF3D4F00), Color(0xFF5E7B00),
        Color(0xFF88AB00), Color(0xFFB3D900)
    ),
    pressureRamp = listOf(
        Color(0xFF5CA6FE), Color(0xFF2A6FB6), Color(0xFF4C473A),
        Color(0xFF946800), Color(0xFFE29E00)
    )
)

val LocalChiaroColors = staticCompositionLocalOf { ChiaroLightColors }

/** The semantic palette of §2.3, next to `MaterialTheme.colorScheme` rather than inside
 * it: Material's ColorScheme is a fixed set of roles and adding to it is not on offer. */
object ChiaroTheme {
    val colors: ChiaroColors
        @Composable @ReadOnlyComposable get() = LocalChiaroColors.current

    /**
     * The semantic palette selected for a DARK ground whatever the reader's theme is, in
     * the reader's dress: for the one surface outside the canvas that is always night,
     * the Sky's hero (the tonight card of 23 set 2026). Its verdict pairs are the dark ones because
     * the ground under them is dark, the same argument §3 makes for the sky itself.
     */
    val nightColors: ChiaroColors
        @Composable @ReadOnlyComposable get() = paletteFor(LocalAppPalette.current).colors(dark = true)

    /** The band table the reader's palette paints the canvas with (§3.7). Same reason
     * it lives here and not in `colorScheme`: Material has no slot for a sky. */
    val sky: SkyPalette
        @Composable @ReadOnlyComposable get() = LocalSkyPalette.current

    /** The ground under the radar's rain: [MapColors], the same in both dresses. */
    val map: MapColors
        @Composable @ReadOnlyComposable get() = LocalMapColors.current
}
