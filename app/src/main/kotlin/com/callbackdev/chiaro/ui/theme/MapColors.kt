package com.callbackdev.chiaro.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver

/**
 * What is under the radar's rain (DESIGN.md §2.3, 29 dic 2026): land, water and what is written on them. One set for light
 * and one for dark, **the same in both dresses and under any wallpaper**: a map is learned once, and a sea that takes the hue of a
 * photograph is not a sea. All of it quiet, because the rain on it is the saturated thing: the water is a greyed blue that no band of
 * the rain comes near. `PaletteContrastTest` measures the rain's rim and every name on each of these grounds.
 */
@Immutable
data class MapColors(
    /** The ground by its height: the plain, the hills (350 m) and the peaks (2 000 m). */
    val plain: Color,
    val hill: Color,
    val peak: Color,
    /** What a slope takes where it turns from the light, and where it faces it. */
    val shade: Color,
    val light: Color,
    /** The water at the shore and away from it, its edge and the rivers. */
    val shore: Color,
    val water: Color,
    val coast: Color,
    val river: Color,
    val border: Color,
    /** The towns' names and the place's ring, with [halo] around their letters. */
    val ink: Color,
    val halo: Color,
    /** The names of seas and lakes, with [waterHalo]. */
    val waterInk: Color,
    val waterHalo: Color,
    /** The two rings of the distance and their kilometres. */
    val ring: Color,
    /** The stripes over what the radar does not see. */
    val unseen: Color,
    /** The coast and the rivers where the rain covers them. */
    val underRain: Color,
    /**
     * The rain, one colour for each `RadarBand`: one blue that deepens with the rain by day and brightens with it by night, so the heaviest is always
     * the farthest from the ground. Areas that touch part by 1.5:1 at the least; the lightest does not clear 3:1 on the ground, [rainRim] does.
     * The very light one is the light's own blue as a [veil] (30 dic 2026): between it and the ground there is no room for one more tone.
     */
    val rain: List<Color>,
    /** Where the rain ends. */
    val rainRim: Color
) {
    /** The faintest band on a [ground], as it is seen. */
    fun veil(ground: Color): Color = rain.first().copy(alpha = VEIL_ALPHA).compositeOver(ground)

    companion object {
        const val VEIL_ALPHA = 0.4f
    }
}

internal val LightMapColors = MapColors(
    plain = Color(0xFFE9EDE0), hill = Color(0xFFEFEBDF), peak = Color(0xFFF4F2EC), shade = Color(0xFF6F6A58), light = Color(0xFFFFFFFF),
    shore = Color(0xFFCEDDE5), water = Color(0xFFBCCFDB), coast = Color(0xFF7D97A8), river = Color(0xFFA5BCCA), border = Color(0xFF8C8775),
    ink = Color(0xFF1B2126), halo = Color(0xFFFBFAF5), waterInk = Color(0xFF365569), waterHalo = Color(0xFFD2E0E8),
    ring = Color(0xFF4A5560), unseen = Color(0xFF6C767F), underRain = Color(0x8CFFFFFF),
    rain = listOf(Color(0xFF5DB8F5), Color(0xFF5DB8F5), Color(0xFF1C86DC), Color(0xFF0C4FAE), Color(0xFF1E1B73)), rainRim = Color(0xFF0C5C9E)
)

internal val DarkMapColors = MapColors(
    plain = Color(0xFF262D2B), hill = Color(0xFF2D302C), peak = Color(0xFF383935), shade = Color(0xFF000000), light = Color(0xFF9AA39C),
    shore = Color(0xFF142330), water = Color(0xFF0F1A24), coast = Color(0xFF4F6B7E), river = Color(0xFF354A5A), border = Color(0xFF7C8078),
    ink = Color(0xFFEEF2F5), halo = Color(0xFF1A2022), waterInk = Color(0xFF8FB2C9), waterHalo = Color(0xFF0F1A24),
    ring = Color(0xFFAEBAC4), unseen = Color(0xFF7C8791), underRain = Color(0x8CFFFFFF),
    rain = listOf(Color(0xFF0E6AA6), Color(0xFF0E6AA6), Color(0xFF1D9BE3), Color(0xFF7FD0FC), Color(0xFFE6F6FF)), rainRim = Color(0xFF2F93D3)
)

val LocalMapColors = staticCompositionLocalOf { LightMapColors }
