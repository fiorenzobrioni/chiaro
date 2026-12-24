package com.callbackdev.chiaro.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlin.math.abs

/**
 * The sky canvas (DESIGN.md §3): a gradient computed from the sky above the active city
 * rather than chosen to look nice.
 *
 * It does not follow the reader's theme, and that is the one deliberate exception to
 * "roles, never hexes": at 23:00 it is dark outside whatever the phone is set to. What
 * makes the exception safe is the scrim contract of §3.6, which `ScrimContractTest`
 * holds — for every band of every table below, not just for the one we think is
 * brightest.
 */
@Immutable
data class SkyGradient(val top: Color, val mid: Color, val bottom: Color) {
    fun stops(): List<Color> = listOf(top, mid, bottom)
}

/**
 * One band table and the rules that mix it. There are two of them ([Paper] and [Vivid],
 * §3.7), because the reader picks a palette and the sky is the loudest thing in it; the
 * mixing is shared, so the two skies can differ in saturation and in nothing else.
 */
@Immutable
class SkyPalette internal constructor(
    /**
     * The rows of DESIGN.md §3.2 as ANCHORS on solar altitude, not as buckets: a value
     * between two anchors is the blend of the two, which is what makes a sunset move
     * instead of snapping through seven states.
     */
    internal val anchors: List<Pair<Double, SkyGradient>>
) {

    /**
     * The canvas for one moment.
     *
     * Order matters and is part of the spec: band, then cloud, then rain, then the moon
     * — with the moon's lift scaled DOWN by the cloud cover, because clouds hide the
     * moon. (Applying the lift after the cloud mix without that scaling would have made
     * an overcast full-moon night brighter than a clear one, which is how the
     * implementation found the hole in the first draft of §3.4.)
     *
     * @param sunAltitudeDeg the sun's altitude, from AstronomyEngine
     * @param cloudPct 0..100
     * @param precipPct 0..100
     * @param moonIllumination 0..1
     * @param moonAltitudeDeg the moon's altitude; below the horizon it contributes nothing
     * @param lightPct the share of the light the cloud takes, 0..[cloudPct]
     *   (`CloudLayers.lightTaken`, the number the hour's word is read on); by default the
     *   whole cover, which is what a sky with no layers, or one something falls from, has.
     */
    fun gradient(
        sunAltitudeDeg: Double,
        cloudPct: Int = 0,
        precipPct: Int = 0,
        moonIllumination: Double = 0.0,
        moonAltitudeDeg: Double = -90.0,
        lightPct: Int = cloudPct
    ): SkyGradient {
        val interpolated = interpolate(sunAltitudeDeg)
        val cover = (cloudPct.coerceIn(0, 100) / 100f)
        // The cloud the sky's colour answers to (23 nov 2026, DESIGN §3.3): the light it takes,
        // not the sky it covers. A 90% veil of cirrus and a 90% deck of stratus were one grey,
        // dimmed and flattened alike, while the word over them said «Velato» and «Coperto» and
        // the clouds drawn on them were a veil and a deck. The deck's rules — the flat zenith,
        // the dimming, the moon hidden — follow the light; the cover the light leaves, the veil,
        // only whitens the blue, at [VeilWhitening] of a deck's desaturation.
        val cloud = (lightPct.coerceIn(0, 100) / 100f).coerceAtMost(cover)
        val veil = cover - cloud
        // An overcast is flat (step 3 of the sky review, 19 ott 2026): the zenith comes toward
        // the mid stop by 0.6 of the cover before the desaturation below. A clear zenith is the
        // darkest part of the sky and the horizon the brightest, 2.7:1 by day; a cloud deck is
        // lit from above and shows its base, so under it the zenith is no darker than the rest,
        // and often brighter. Darkening the clear zenith further, as the rules below did on
        // their own, put the top stop at 0.09 of luminance under a wet overcast, under the
        // shade of any cloud the scene draws, and a gap in the deck up there was a dark hole.
        val base = listOf(
            lerp(interpolated[0], interpolated[1], CloudZenith * cloud),
            interpolated[1],
            interpolated[2]
        )
        val clouded = base.map { stop ->
            val grey = stop.red * 0.2126f + stop.green * 0.7152f + stop.blue * 0.0722f
            val flat = lerp(stop, Color(grey, grey, grey, stop.alpha), CloudDesaturation * (cloud + VeilWhitening * veil))
            val dim = 1f - CloudDarkening * cloud
            Color(flat.red * dim, flat.green * dim, flat.blue * dim, flat.alpha)
        }
        val rain = if (precipPct > 50) 1f - 0.25f * ((precipPct.coerceAtMost(100) - 50) / 50f) else 1f
        val rained = clouded.map { Color(it.red * rain, it.green * rain, it.blue * rain, it.alpha) }
        val moonlit = if (sunAltitudeDeg < -6.0 && moonAltitudeDeg > 0.0) {
            val altitude = (moonAltitudeDeg / 40.0).coerceIn(0.0, 1.0)
            val lift = (moonIllumination.coerceIn(0.0, 1.0) * altitude * (1.0 - cloud)).toFloat()
            rained.map { lerp(it, Moonlight, lift) }
        } else {
            rained
        }
        return SkyGradient(moonlit[0], moonlit[1], moonlit[2])
    }

    /** The brightest canvas this palette can produce — what the scrim has to survive. */
    fun brightestBottomStop(): Color = anchors.first().second.bottom

    private fun interpolate(altitude: Double): List<Color> {
        val clamped = altitude.coerceIn(-90.0, 90.0)
        val upper = anchors.last { it.first >= clamped }
        val lower = anchors.first { it.first <= clamped }
        if (upper.first == lower.first) return upper.second.stops()
        val span = upper.first - lower.first
        val t = (if (abs(span) < 1e-9) 0.0 else (upper.first - clamped) / span).toFloat()
        return upper.second.stops().zip(lower.second.stops()) { a, b -> lerp(a, b, t) }
    }

    companion object {

        /**
         * The bands of DESIGN.md §3.2, and the app's default sky.
         *
         * Retuned on the color pass (3 set 2026, raised once more after the device look
         * the same evening): chroma up in OKLCh — ×1.65 for the day sky, tapering to
         * ×1.22 at night — at HELD WCAG luminance, so the scrim contract
         * and every brightness ordering the tests assert survived the retune by
         * construction. The day sky was the whole point: it was the most washed-out
         * thing on the screen it was supposed to be the hero of.
         */
        val Paper = SkyPalette(
            listOf(
                90.0 to SkyGradient(Color(0xFF0090DA), Color(0xFF55B7F0), Color(0xFFBADFF6)),
                12.0 to SkyGradient(Color(0xFF0090DA), Color(0xFF55B7F0), Color(0xFFBADFF6)),
                8.0 to SkyGradient(Color(0xFF3483CA), Color(0xFF80B7DE), Color(0xFFE8CEA3)),
                // TWO golden anchors, not one. With a single anchor at the horizon the
                // golden hour was only golden in its last minutes: at 3° the canvas
                // rendered as the midpoint between a cool low sun and the amber, which
                // is a washed-out tan and is not what anybody means by the golden hour.
                // Rendering the sheet and looking at it is what found this; no test
                // would have.
                4.0 to SkyGradient(Color(0xFF4B7FBB), Color(0xFFF49C04), Color(0xFFFFD083)),
                0.0 to SkyGradient(Color(0xFF4573AF), Color(0xFFE58800), Color(0xFFFFC268)),
                -6.0 to SkyGradient(Color(0xFF203D73), Color(0xFF425DA4), Color(0xFF8D7CB7)),
                -12.0 to SkyGradient(Color(0xFF172449), Color(0xFF27396A), Color(0xFF425187)),
                -18.0 to SkyGradient(Color(0xFF101934), Color(0xFF152143), Color(0xFF202D53)),
                -90.0 to SkyGradient(Color(0xFF0D1323), Color(0xFF111A2D), Color(0xFF182237))
            )
        )

        /**
         * The same nine anchors of §3.7, GENERATED from [Paper] by `tools/gen_vivid.py`:
         * same hue, same WCAG luminance, chroma to the sRGB gamut edge or ×1.8, whichever
         * comes first — and never below 0.65 of what the gamut holds at that band's own
         * luminance, which is the clause the sky has and the semantic tokens do not.
         *
         * The floor was added on 8 set 2026 and it moves the last three rows and nothing
         * else. ×1.8 is a multiple of paper's chroma, and paper drew the night with the
         * least of it, so the multiplier was handing the least to the bands where the
         * gamut has the most left: measured as a fraction of that gamut, the day sky ran
         * at 1.00 and midnight at 0.44. The dress was loudest on the one sky that is
         * already bright. Everything from the blue hour up was above the floor already
         * and comes out unchanged, so §3.7's scrim measurement did not move.
         *
         * Holding the luminance is what makes a second sky cheap rather than frightening.
         * Every claim §3 makes is a claim about brightness — darker after sunset, an
         * overcast midnight is not a dusk, white survives the scrim — and brightness is
         * exactly what this table does not change. `SkyPaletteTest` and
         * `ScrimContractTest` run over both tables anyway, because "by construction" is
         * a thing you say after the test passes.
         *
         * Do not hand-edit: change [Paper], regenerate, and re-measure.
         */
        val Vivid = SkyPalette(
            listOf(
                90.0 to SkyGradient(Color(0xFF0090DA), Color(0xFF2BB8FF), Color(0xFFAFE0FF)),
                12.0 to SkyGradient(Color(0xFF0090DA), Color(0xFF2BB8FF), Color(0xFFAFE0FF)),
                8.0 to SkyGradient(Color(0xFF0082DC), Color(0xFF4BBAFF), Color(0xFFFACA78)),
                4.0 to SkyGradient(Color(0xFF007DE5), Color(0xFFF49C00), Color(0xFFFFD083)),
                0.0 to SkyGradient(Color(0xFF006FDC), Color(0xFFE58800), Color(0xFFFFC268)),
                -6.0 to SkyGradient(Color(0xFF003698), Color(0xFF2C52DB), Color(0xFF9571DE)),
                -12.0 to SkyGradient(Color(0xFF0D1D65), Color(0xFF172F95), Color(0xFF3445C0)),
                -18.0 to SkyGradient(Color(0xFF09144B), Color(0xFF0C1B5E), Color(0xFF142479)),
                -90.0 to SkyGradient(Color(0xFF050E3C), Color(0xFF051645), Color(0xFF041B5F))
            )
        )

        /** Both tables, so a sweep test cannot forget the one that was added second. */
        val entries: List<SkyPalette> = listOf(Paper, Vivid)

        /**
         * How much of a stop's color a fully overcast sky removes, and how much of its
         * brightness.
         *
         * Clouds take the COLOR out of a sky, not a fixed amount of light into it: the
         * first draft of §3.3 mixed every stop toward one grey, which made an overcast
         * midnight brighter than a clear dusk. Desaturating each stop toward its own
         * brightness keeps an overcast noon grey and an overcast midnight dark, which is
         * the thing anyone looking out of a window already knows.
         */
        private const val CloudDesaturation = 0.7f
        private const val CloudDarkening = 0.15f

        /**
         * How much of a deck's desaturation the cover a veil leaves the light through takes
         * (23 nov 2026): half. A sky under cirrostratus is milky, not grey, and it keeps the
         * brightness and the shape of a clear one, so the veil whitens and does not dim. Chosen
         * on the hero's pictures beside 0 (a 90% veil as blue as a clear sky, against the word
         * «Velato») and 1 (as grey as before, only brighter).
         */
        private const val VeilWhitening = 0.5f

        /** How far a full cover brings the zenith stop toward the mid one, before the two
         * rules above: an overcast is flat, not a darker blue. */
        private const val CloudZenith = 0.6f

        /**
         * The discs drawn on the canvas (design review, 23 set 2026): the sun high, the
         * sun low (it reddens as it nears the horizon, which is the same air that makes
         * the golden hour), and the moon's lit face. Shared by both palettes, like
         * [Moonlight]: the reader picks a sky, not a sun.
         */
        val SunHigh = Color(0xFFFFF6DC)
        val SunLow = Color(0xFFFFB35C)
        val MoonFace = Color(0xFFF1F3F8)

        /**
         * The moon's face on the horizon (24 nov 2026): the amber of a moon just risen, seen
         * through the air that reddens the low sun, paler than [SunLow] because the moon is
         * no source and has less to lose. In the dark the face goes from [MoonFace] at twelve
         * degrees to this on the horizon, as the sun goes from [SunHigh] to [SunLow]; by day
         * it stays [MoonFace], because the lit air between washes the colour out.
         */
        val MoonLow = Color(0xFFF4C98A)

        /**
         * The lights of the explorer's sky (Fase 16.6, 11 nov 2026), which a plain canvas
         * draws and not the shader: a star from blue-white to orange by its own colour, and
         * the Milky Way's pale blue. The three are the tints the shader mixes for the same
         * things (`SkyShaderSource`), so the sky a reader opens from the hero is the hero's.
         */
        val StarCool = Color(0xFFB8D1FF)
        val StarWarm = Color(0xFFFFDB9E)
        val MilkyWayGlow = Color(0xFFBDCCEB)

        /**
         * The wash of the moon's hours on the Sky hero's night ribbon (14 ott 2026, on the card's strip).
         * It was [MoonFace] at 10–30%, the same white the forecast's cloud hangs in, so a
         * moonlit clear hour and a cloudy moonless one were one grey. Moonlight is warm to
         * the eye against a night sky, and a pale straw tells the two apart without being
         * mistaken for the amber «so-so» frame, which is a line and not a fill; the moon's
         * own disc drawn in the stretch says it in a mark as well as a hue.
         */
        val MoonWash = Color(0xFFF2DFA6)

        /** What moonlight lifts a night sky toward. Shared: the moon is not part of the
         * palette the reader picked, it is the same moon. */
        internal val Moonlight = Color(0xFF273458)

        /**
         * The scrim of DESIGN.md §3.6, living here rather than in the component that
         * paints it — which is where the first draft put it, until `NoRawColorTest`
         * pointed out that a hex outside `ui/theme/` is a hex outside `ui/theme/`
         * whatever its excuse. It belongs here anyway: the scrim is part of the sky's
         * contract, and now `ScrimContractTest` guards the value the canvas actually
         * uses instead of a copy of it.
         */
        /** The clouds' colour under a bright moon, before the gradient tints it (§3.9). */
        val CloudNight = Color(0xFF8C95A8)

        val ScrimColor = Color(0xFF101216)

        /**
         * The scrim over [gradient] (DESIGN §3.6, 9 nov 2026): the sky's own zenith, as dark as
         * [ScrimColor]. Its top stop keeps its hue and is scaled, in linear light, to the
         * scrim's own luminance, so over a blue sky the veil under the text is a deep blue
         * and not a grey laid on it, over an overcast it is the grey it was, and at night it
         * is the night. The luminance is the one the contract was measured with, and white
         * over it is measured again for every band of every table (`ScrimContractTest`):
         * a per-channel composite of another hue is another pixel. A zenith with no light at
         * all, or already darker than the scrim, wears [ScrimColor] itself.
         */
        fun scrimFor(gradient: SkyGradient): Color {
            fun linear(c: Float) = if (c <= 0.04045f) c / 12.92f else Math.pow(((c + 0.055f) / 1.055f).toDouble(), 2.4).toFloat()
            fun srgb(v: Float) = if (v <= 0.0031308f) v * 12.92f else (1.055 * Math.pow(v.toDouble(), 1 / 2.4) - 0.055).toFloat()
            fun luminance(c: Color) = 0.2126f * linear(c.red) + 0.7152f * linear(c.green) + 0.0722f * linear(c.blue)
            val top = gradient.top
            val target = luminance(ScrimColor)
            val has = luminance(top)
            if (has <= target) return ScrimColor
            // A colour is stored at 8 bits a channel and at this depth one level is a
            // twentieth of the luminance: the scale steps down until the stored colour is no
            // lighter than the scrim, so the rounding can never go the contract's wrong way.
            var k = target / has
            repeat(12) {
                val veil = Color(srgb(linear(top.red) * k), srgb(linear(top.green) * k), srgb(linear(top.blue) * k))
                if (luminance(veil) <= target) return veil
                k *= 0.97f
            }
            return ScrimColor
        }

        /**
         * The bottom band's scrim (24 dic 2026): [scrimFor], and [Ember] as far as the sky under
         * the text is warm. The zenith's blue over the golden hour's amber is its complement, and
         * the two made an olive mud of the canvas' foot at the one hour the sky is there to be
         * looked at. How warm is read on the middle stop, red over blue: none of it by day, at
         * dusk and at night, a part of it under a sunset's clouds.
         */
        fun footScrimFor(gradient: SkyGradient): Color {
            val veil = scrimFor(gradient)
            val warmth = ((gradient.mid.red - gradient.mid.blue) / FullWarmth).coerceIn(0f, 1f)
            fun mix(cold: Float, ember: Float) = cold + (ember - cold) * warmth
            return Color(mix(veil.red, Ember.red), mix(veil.green, Ember.green), mix(veil.blue, Ember.blue))
        }

        /** A sunset's last red, dark enough that white over it keeps the contract (5.2:1 at the
         * worst, `ScrimContractTest`); a brighter one (`#460E0A`) looked the same and gave 4.9. */
        internal val Ember = Color(0xFF2C0808)

        /** The middle stop's red over its blue from which the foot is all [Ember]; the two
         * anchors of the golden hour stand at 0.94 and 0.90. */
        private const val FullWarmth = 0.5f

        /**
         * 0.55, and the number has a reason: against the brightest stop either palette
         * can produce, white lands at 5.27:1 (paper) and 5.28:1 (vivid). 0.50 gives
         * 4.57:1 and leaves no headroom for a band added later; 0.45 gives 3.97:1 and
         * fails outright. Measured as the brush composites — `scrim × α + sky × (1 − α)`
         * in sRGB values — which is not what `Color.lerp` does (DESIGN.md §3.6).
         */
        const val ScrimAlpha = 0.55f

        /**
         * The one ink of text on the canvas (DESIGN.md §3.6, review of Today, 15 ott 2026):
         * white at full strength, for the secondary lines too. Those were white at 70% (the
         * feels-like, the estimate's note) and 85% (the ribbon's clock times), and the
         * contract's 5.27:1 was measured for full white only: over the same brightest
         * scrimmed stop, 70% is about 3.5:1 and 85% about 4.3:1, both under the 4.5 a line
         * of text needs. A secondary line on the sky is set apart by its SIZE, never by a
         * thinner white. `ScrimContractTest` holds both halves of that.
         */
        val Ink = Color.White

        /**
         * A mark on the canvas that is not text and says "not this one": the pager's other
         * dots. The selected dot is [Ink]; this one only has to be told apart from it.
         */
        val InkQuiet = Color.White.copy(alpha = 0.4f)

        /**
         * The halo under every text on the canvas (step 7 of the sky review, 19 ott 2026):
         * the scrim's own colour at [InkHaloAlpha], blurred by [InkHaloBlur] round the glyphs
         * and dropped [InkHaloDrop] under them ([skyInkShadow]). Measured on a mock-up of the
         * hero over the brightest sky, with the contrast read on the pixels just outside the
         * glyphs: the scrim's 5.27:1 holds where the scrim is full, the ribbon's times, and
         * every line above sits on its ramp, the 88sp figure at 2.30:1 on a clear noon, under
         * the 3:1 a large text needs. The halo raises the figure over 3:1 and the lines a
         * little; a lighter scrim with a halo instead lost the ribbon's times (3.0 to 4.1:1),
         * because a blur under a 1.5dp stroke keeps a third of its strength. So the scrim
         * stays as it is and the halo adds to it: function, like the scrim, not decoration.
         */
        const val InkHaloAlpha = 0.8f
        val InkHaloBlur = 3.dp
        val InkHaloDrop = 1.dp
    }
}

/** The canvas text's halo as a text shadow, in this density's pixels: [SkyPalette.ScrimColor]
 * at [alpha], blurred and dropped by [SkyPalette.InkHaloBlur] and [SkyPalette.InkHaloDrop]. */
@Composable
fun skyInkShadow(alpha: Float = SkyPalette.InkHaloAlpha): Shadow = with(LocalDensity.current) {
    Shadow(
        color = SkyPalette.ScrimColor.copy(alpha = alpha),
        offset = Offset(0f, SkyPalette.InkHaloDrop.toPx()),
        blurRadius = SkyPalette.InkHaloBlur.toPx()
    )
}

/** The sky table the app is currently painting with, so a composable deep in the tree
 * does not have to be handed the reader's palette to draw one gradient. */
val LocalSkyPalette = staticCompositionLocalOf { SkyPalette.Paper }
