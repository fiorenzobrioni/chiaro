package com.callbackdev.chiaro.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * How a widget card's ground is finished (DESIGN.md §2.7, owner, 30 Nov 2026): [FLAT],
 * the colour alone, as every card was before and every new card still is; or one of three lights
 * drawn from that colour, on any background the reader picked, each with a shape of its own so
 * that the four are told apart at a glance, on the card and in the settings' tiles (owner,
 * 1 Dec 2026, on the phone: the first Glow and Aurora "can hardly be told from the solid"):
 *
 * - [GLOW], a light in the upper-left corner, fuller in colour, over a ground that deepens away
 *   from it toward the lower right: the light of the launcher icon's ground, made a source;
 * - [GLASS], light from above and a thread of light along the top edge, a pane;
 * - [AURORA], two hues washed in from opposite corners, the liveliest.
 */
enum class WidgetFinish { FLAT, GLOW, GLASS, AURORA }

/**
 * What a finish paints over a card, in the order it is painted: the [base], then a [linear]
 * gradient (its angle read as a page reads one: 180 is top to bottom, 135 upper left to lower
 * right), then each of the [washes], then a hairline along one [edge].
 */
data class WidgetGround(
    val base: Color,
    val linear: Linear? = null,
    val washes: List<Wash> = emptyList(),
    val edge: Edge? = null,
) {
    data class Linear(val angleDegrees: Float, val stops: List<Pair<Float, Color>>)

    /**
     * A colour washed in from a [corner]: an ellipse centred on it, [width] and [height] times the
     * card's, its [color] at each stop's alpha from the corner (0) to the ellipse's edge (1).
     */
    data class Wash(
        val color: Color,
        val corner: Corner,
        val width: Float,
        val height: Float,
        val alphas: List<Pair<Float, Float>>,
    )

    enum class Corner { TOP_START, BOTTOM_END }

    /** A hairline along the top edge (light, on a dark ground) or the bottom one (dark, on a light ground). */
    data class Edge(val color: Color, val top: Boolean)

    /** Every colour the ground is painted in: what the inks must read on, everywhere. */
    val colors: List<Color>
        get() = listOf(base) + linear?.stops.orEmpty().map { it.second } + washes.map { it.color }
}

/**
 * [finish] over [base], the card's ground at full strength, for text set in [inks] as they are
 * drawn (alpha included); null for [WidgetFinish.FLAT], whose card is painted as it always was.
 *
 * Every colour painted keeps every ink at [MIN_INK_CONTRAST] or more: a shade that would go past
 * it is brought back to the last lightness that keeps it. That binds the light side of a finish
 * on a dark card (white on the seven colours has 1 to 6 points of OKLCH lightness to give), so a
 * finish is seen by other means: the dark side, which costs a light ink nothing, and colour, a
 * light made fuller rather than paler, hues turned far enough to read as two. An ink the flat
 * card itself carries under the bar is owed what the flat card gives it, no less. [inks] are the
 * inks of the card at full solidity, whatever its opacity, so that a finish is one picture that
 * only thins as the card does; an empty list binds nothing.
 *
 * Shades move in OKLCH, where a step of lightness looks the same size on every hue, and come back
 * into sRGB by losing chroma, never by changing hue. The light and dark surfaces have almost no
 * hue of their own, so their tints take [appHue], the app's own colour (an OKLCH hue, see
 * [oklchHue]): a white card deepening to grey reads as a shadow, to the app's blue as light.
 */
fun widgetGround(finish: WidgetFinish, base: Color, inks: List<Color>, appHue: Float): WidgetGround? {
    if (finish == WidgetFinish.FLAT) return null
    val shades = Shades(base, inks)
    val neutral = shades.chroma < NEUTRAL_CHROMA
    val lightGround = shades.lightness > 0.5
    return when (finish) {
        WidgetFinish.FLAT -> null

        WidgetFinish.GLOW -> {
            // The source: full colour where the card is lit; the ground falls away from it.
            val (lit, near, far) = when {
                neutral && lightGround -> Triple(
                    shades.at(0.03, appHue, 0.0),
                    shades.at(-0.05, appHue, 0.03),
                    shades.at(-0.13, appHue, 0.05),
                )

                neutral -> Triple(
                    shades.at(0.13, appHue, 0.07),
                    shades.at(0.0, appHue, 0.03),
                    shades.at(-0.08, appHue, 0.02),
                )

                // A warm colour darkened in place goes brown: it turns toward red as it deepens.
                else -> Triple(
                    shades.moved(0.12, chromaTimes = 1.55),
                    shades.moved(-0.03, chromaTimes = 1.15),
                    shades.moved(-0.13, if (shades.hue in WARM_HUES) -12.0 else 0.0),
                )
            }
            WidgetGround(
                base,
                linear = WidgetGround.Linear(135f, listOf(0f to near, 1f to far)),
                washes = listOf(
                    WidgetGround.Wash(lit, WidgetGround.Corner.TOP_START, 1.2f, 1.7f, GLOW_ALPHAS),
                ),
            )
        }

        WidgetFinish.GLASS -> WidgetGround(
            base,
            // One curve from the head to the foot. Until 22 Dec 2026 it was four stops joined by
            // straight runs, the second paler in chroma than the ones around it: a greyish stripe a
            // third of the way down, and an edge the eye draws wherever a slope turns (owner, on
            // the phone: "I see bands").
            linear = WidgetGround.Linear(
                180f,
                smoothRun(
                    from = shades.moved(0.09, chromaTimes = GLASS_CHROMA),
                    // A white pane's foot takes the app's hue, as Glow's deep corner does: left to
                    // its own grey it reads as a shadow under the card, not as glass.
                    to = if (neutral && lightGround) {
                        shades.at(-0.1, appHue, GLASS_FOOT_TINT)
                    } else {
                        shades.moved(-0.12, chromaTimes = GLASS_CHROMA)
                    },
                ),
            ),
            edge = when {
                !neutral -> WidgetGround.Edge(Color.White.copy(alpha = 0.26f), top = true)

                // On a white card a light thread at the top would not show: a dark one at the foot.
                lightGround -> WidgetGround.Edge(Color.Black.copy(alpha = 0.08f), top = false)

                else -> WidgetGround.Edge(Color.White.copy(alpha = 0.14f), top = true)
            },
        )

        WidgetFinish.AURORA -> {
            val (topStart, bottomEnd) = when {
                neutral && lightGround -> shades.at(-0.04, appHue - 35, 0.09) to shades.at(-0.06, appHue + 45, 0.09)

                neutral -> shades.at(0.08, appHue - 40, 0.10) to shades.at(0.05, appHue + 45, 0.11)

                shades.hue in TURNS_TOWARD_OLIVE -> {
                    // From red to green, a turn either way could land on yellow-olive, which goes
                    // muddy when dark, and two turns away from it would leave the colour behind (a
                    // green card all teal, a terracotta one all rose). So one corner turns, away
                    // from olive (a green's as far as a sea blue) or, where a red has room before
                    // it, toward amber; and the other is the card's own colour as a light, fuller
                    // and as light as the inks allow: Glow's source, in the opposite corner. Never
                    // deeper: depth is Glow's, and an aurora that deepened was Glow with a tint.
                    val turn = when {
                        shades.hue <= EMBER -> 24.0
                        shades.hue < OLIVE -> -42.0
                        else -> 52.0
                    }
                    // A terracotta's own light leans to red, so that amber and it read as two.
                    val own = if (shades.hue <= EMBER) -8.0 else 0.0
                    shades.moved(0.04, turn, 1.5) to shades.moved(0.12, own, 1.55)
                }

                else -> shades.moved(0.04, -45.0, 1.45) to shades.moved(-0.02, 50.0, 1.45)
            }
            val alphas = falloff(reach = 1f)
            WidgetGround(
                base,
                washes = listOf(
                    WidgetGround.Wash(topStart, WidgetGround.Corner.TOP_START, 1.1f, 1.5f, alphas),
                    WidgetGround.Wash(bottomEnd, WidgetGround.Corner.BOTTOM_END, 1.1f, 1.5f, alphas),
                ),
            )
        }
    }
}

/**
 * The finishes a sky card takes (DESIGN.md §2.8, owner, 5 Dec 2026): all but [WidgetFinish.AURORA],
 * whose turned hues on a sky would be colours that sky does not have, read as weather.
 */
val SkyFinishes: List<WidgetFinish> = listOf(WidgetFinish.FLAT, WidgetFinish.GLOW, WidgetFinish.GLASS)

/** This finish as a sky card wears it: one a sky does not take is the plain sky. */
fun WidgetFinish.onSky(): WidgetFinish = if (this in SkyFinishes) this else WidgetFinish.FLAT

/**
 * The finishes the window widget takes (DESIGN §2.8, committente, 5 dic 2026): flat, and Glass
 * reduced to its thread along the top edge, the glass of the window. Its picture is the sky of
 * this hour with every light where it really stands, so a finish may frame it and never repaint
 * it: Glow's light in a corner would be a light the sky does not have (a patch that drowns the
 * stars at night, a second glow beside the sun by day), and Glass's light from above would fight
 * the band that keeps the hour's words legible at the top.
 */
val WindowFinishes: List<WidgetFinish> = listOf(WidgetFinish.FLAT, WidgetFinish.GLASS)

/** This finish as the window wears it: one the window does not take is flat. */
fun WidgetFinish.onWindow(): WidgetFinish = if (this in WindowFinishes) this else WidgetFinish.FLAT

/**
 * The glass's thread on a sky, along the top edge: white at 0.26, and at 0.14 where the sky has
 * no hue, an overcast's grey, the card's own rule (§2.7). The sky card's Glass wears it over
 * [sky] brought down ([widgetSkyGround]); the window wears it alone over its picture.
 */
fun skyGlassEdge(sky: SkyGradient): WidgetGround.Edge = WidgetGround.Edge(
    Color.White.copy(alpha = if (Oklch.of(sky.mid).c < NEUTRAL_CHROMA) 0.14f else 0.26f),
    top = true,
)

/**
 * The window's finish as its tile in the settings shows it: the hour's sky as the window draws
 * it, its own colours top to bottom, and for Glass the thread over it ([skyGlassEdge]).
 */
fun windowGround(finish: WidgetFinish, sky: SkyGradient): WidgetGround = WidgetGround(
    sky.mid,
    linear = WidgetGround.Linear(180f, listOf(0f to sky.top, 0.5f to sky.mid, 1f to sky.bottom)),
    edge = if (finish.onWindow() == WidgetFinish.GLASS) skyGlassEdge(sky) else null,
)

/**
 * The sky a widget card wears (DESIGN.md §2.8, owner, 5 Dec 2026): [sky], the canvas' three stops
 * for this moment, brought down to where every one of [inks] reads on each of them at [bar], in
 * its own hue and colour, never under a grey veil.
 *
 * Until then the card was the sky under the canvas' neutral scrim at 0.55 (§3.6), over every pixel
 * and at every hour: grey laid on a golden horizon is khaki, on a night a greyer night, and the
 * quiet ink still stood at 3.8 to 4.0:1 on the lower half of a day sky. Here the stops come down in
 * OKLCH lightness, keeping their hue and their chroma (as much of it as sRGB holds there), toward
 * the depth the veil took them to, the scrim's own lightness, and all three by the one share the
 * stop with least room needs: the sky keeps its shape, a zenith deeper than its horizon, and every
 * stop keeps more colour than the veil left it. Pressed toward black instead, the clear zenith of
 * a day came out deeper than under the veil and a twentieth less colourful. A stop at or under
 * that depth, and a sky every ink already reads on, a night's, are not touched. A warm stop turns
 * toward red as it deepens, by up to [SKY_WARM_TURN] degrees, as Glow's deep corner does: a yellow
 * darkened in place is an olive.
 *
 * [inks] are light inks, the white a sky card writes with; for dark ones no lightness under the
 * sky's own would help, and the sky is returned as it is. [bar] is [MIN_INK_CONTRAST] or more: the
 * sky card asks a little more of its white, for its weather icon's sake.
 */
fun widgetSky(sky: SkyGradient, inks: List<Color>, bar: Float = MIN_INK_CONTRAST): SkyGradient {
    val stops = sky.stops().map { Oklch.of(it) }
    val depth = Oklch.of(SkyPalette.ScrimColor).l
    val share = stops.filter { it.l > depth }
        .minOfOrNull { stop -> (readableLightness(stop, inks, bar) - depth) / (stop.l - depth) }
        ?.coerceIn(0.0, 1.0)
        ?: 1.0
    if (share >= 1.0) return sky
    val worn = stops.map { stop ->
        if (stop.l <= depth) return@map Oklch(readableLightness(stop, inks, bar), stop.c, stop.h).toColor()
        val lightness = depth + (stop.l - depth) * share
        val deepened = 1.0 - lightness / stop.l
        val warm = stop.h in WARM_HUES && stop.c >= NEUTRAL_CHROMA
        val turn = if (warm) SKY_WARM_TURN * (deepened / SKY_FULL_TURN_AT).coerceAtMost(1.0) else 0.0
        val moved = Oklch(lightness, stop.c, stop.h + turn)
        // A turn of hue moves the luminance a little: the stop is held to its inks again.
        Oklch(readableLightness(moved, inks, bar), moved.c, moved.h).toColor()
    }
    return SkyGradient(worn[0], worn[1], worn[2])
}

/**
 * The ground a sky card paints for [finish] (DESIGN.md §2.8): [widgetSky]'s three stops from top to
 * bottom, and over them the light the finish draws from the sky's own colours, each kept legible
 * for [inks] at [bar] as a card's finish keeps them (§2.7).
 *
 * - [WidgetFinish.GLOW]: the zenith's colour as a light in the upper-left corner, fuller and
 *   lighter, and the horizon's deepened in the lower-right one. A card's Glow deepens across the
 *   whole card; on a sky that would paint over the sky, so the depth stays in its corner.
 * - [WidgetFinish.GLASS]: the pane's light from above and its foot, laid on the sky's own stops,
 *   and the thread along the top edge.
 * - [WidgetFinish.FLAT], and [WidgetFinish.AURORA], which a sky does not take ([SkyFinishes]): the
 *   sky alone.
 */
fun widgetSkyGround(
    finish: WidgetFinish,
    sky: SkyGradient,
    inks: List<Color>,
    bar: Float = MIN_INK_CONTRAST
): WidgetGround {
    val worn = widgetSky(sky, inks, bar)
    val plain = WidgetGround.Linear(180f, listOf(0f to worn.top, 0.5f to worn.mid, 1f to worn.bottom))
    val zenith = Shades(worn.top, inks, bar)
    val horizon = Shades(worn.bottom, inks, bar)
    return when (finish.onSky()) {
        WidgetFinish.GLOW -> {
            val warm = horizon.hue in WARM_HUES && horizon.chroma >= NEUTRAL_CHROMA
            WidgetGround(
                worn.mid,
                linear = plain,
                washes = listOf(
                    WidgetGround.Wash(
                        zenith.moved(0.12, chromaTimes = 1.55),
                        WidgetGround.Corner.TOP_START,
                        1.2f,
                        1.7f,
                        GLOW_ALPHAS,
                    ),
                    WidgetGround.Wash(
                        horizon.moved(-0.13, if (warm) -12.0 else 0.0),
                        WidgetGround.Corner.BOTTOM_END,
                        1.2f,
                        1.7f,
                        GLOW_ALPHAS,
                    ),
                ),
            )
        }

        WidgetFinish.GLASS -> WidgetGround(
            worn.mid,
            linear = WidgetGround.Linear(
                180f,
                // Through the sky's own middle in one curve: until 22 Dec 2026 a stop at a third of
                // the way, paler than the ones around it, drew a line across the card (§2.7).
                smoothThrough(
                    head = zenith.moved(0.09, chromaTimes = GLASS_CHROMA),
                    middle = worn.mid,
                    foot = horizon.moved(-0.1),
                ) { Oklch(readableLightness(it, inks, bar), it.c, it.h) },
            ),
            edge = skyGlassEdge(worn),
        )

        else -> WidgetGround(worn.mid, linear = plain)
    }
}

/**
 * The highest lightness, at [stop]'s own or under it, at which every one of [inks] reads at [bar] on
 * [stop]'s hue and chroma: [stop]'s own where they already do, and where even black would not help
 * them (dark inks), [stop]'s own too.
 */
private fun readableLightness(stop: Oklch, inks: List<Color>, bar: Float): Double {
    fun reads(lightness: Double): Boolean {
        val ground = Oklch(lightness, stop.c, stop.h).toColor()
        return inks.all { contrastRatio(it.compositeOver(ground), ground) >= bar }
    }
    if (reads(stop.l) || !reads(0.0)) return stop.l
    var good = 0.0
    var bad = stop.l
    repeat(SEARCH_STEPS) {
        val mid = (good + bad) / 2
        if (reads(mid)) good = mid else bad = mid
    }
    return good
}

/** How far a warm stop of the sky card turns toward red when it loses [SKY_FULL_TURN_AT] of its lightness or more. */
private const val SKY_WARM_TURN = -12.0

/** The share of its lightness a warm stop of the sky card loses where it has turned all of [SKY_WARM_TURN]. */
private const val SKY_FULL_TURN_AT = 0.5

/** The light's fall from its corner, the same on a card and on a sky: whole at the corner, gone at 0.7 of the ellipse. */
private val GLOW_ALPHAS = falloff(reach = 0.7f)

/**
 * The stops of one unbroken run between two shades: straight in OKLab, so neither its lightness
 * nor its colour turns back on the way, and eased a little at both ends, so nothing on the card
 * starts or stops at a line.
 */
private fun smoothRun(from: Color, to: Color): List<Pair<Float, Color>> {
    val head = Oklch.of(from)
    val foot = Oklch.of(to)
    return (0..CURVE_STEPS).map { step ->
        val t = step / CURVE_STEPS.toDouble()
        val eased = (1 - RUN_EASE) * t + RUN_EASE * smoothstep(t)
        t.toFloat() to head.towards(foot, eased).toColor()
    }
}

/**
 * The stops of one curve from [head] to [foot] through [middle] at the half: a monotone cubic in
 * OKLab, so its slope never jumps and no channel overshoots a shade it passes. Each step is
 * [held] to what the ground must keep, since a mix of two readable shades is not promised to be.
 */
private fun smoothThrough(head: Color, middle: Color, foot: Color, held: (Oklch) -> Oklch): List<Pair<Float, Color>> {
    val knots = listOf(head, middle, foot).map { Oklch.of(it).lab() }
    fun channel(i: Int, t: Double): Double {
        val (from, half, to) = knots.map { it[i] }
        val first = half - from
        val second = to - half
        val turn = if (first * second > 0) 2 * first * second / (first + second) else 0.0
        val upper = t <= 0.5
        val u = if (upper) t * 2 else t * 2 - 1
        val run = if (upper) first else second
        // The free end's slope is the one that leaves the curve straightest there.
        val end = (3 * run - turn) / 2
        val (start, stop) = if (upper) end to turn else turn to end
        val origin = if (upper) from else half
        return origin + run * smoothstep(u) + u * (1 - u) * (start * (1 - u) - stop * u)
    }
    return (0..CURVE_STEPS).map { step ->
        val t = step / CURVE_STEPS.toDouble()
        t.toFloat() to held(Oklch.ofLab(channel(0, t), channel(1, t), channel(2, t))).toColor()
    }
}

/** A wash's strength from its corner (1) to [reach] of its ellipse (0), with no turn in between. */
private fun falloff(reach: Float): List<Pair<Float, Float>> {
    val run = (0..CURVE_STEPS).map { step ->
        val t = step / CURVE_STEPS.toDouble()
        (t * reach).toFloat() to smoothstep(1 - t).toFloat()
    }
    return if (reach < 1f) run + (1f to 0f) else run
}

private fun smoothstep(t: Double): Double = t * t * (3 - 2 * t)

/** Enough straight pieces that a curve shows no corner. */
private const val CURVE_STEPS = 16

/** How much of the pane's run is eased; the rest is straight, so no stretch of it stands still. */
private const val RUN_EASE = 0.35

/** The pane holds a little more colour than the card, from its head to its foot. */
private const val GLASS_CHROMA = 1.12

/** How far apart two colours are, in OKLab: about 0.02 is the least an eye tells apart side by side. */
fun oklabDistance(a: Color, b: Color): Float {
    val p = Oklch.of(a)
    val q = Oklch.of(b)
    val da = p.c * cos(p.h * PI / 180) - q.c * cos(q.h * PI / 180)
    val db = p.c * sin(p.h * PI / 180) - q.c * sin(q.h * PI / 180)
    return sqrt((p.l - q.l).pow(2) + da * da + db * db).toFloat()
}

/** The hue of [color] in OKLCH, in degrees from 0 to 360: the app's hue a finish lends a neutral ground. */
fun oklchHue(color: Color): Float = Oklch.of(color).h.toFloat()

/** The lightness of [color] in OKLCH, from 0 to 1: a step of it looks the same size on every hue. */
fun oklchLightness(color: Color): Float = Oklch.of(color).l.toFloat()

/** The chroma of [color] in OKLCH: how much colour it has, whatever its lightness. */
fun oklchChroma(color: Color): Float = Oklch.of(color).c.toFloat()

/**
 * 4.5:1, WCAG's bar for text and DESIGN §10's (`PaletteContrastTest`), with room for the 8-bit rounding
 * and the dither of a painted gradient.
 */
const val MIN_INK_CONTRAST: Float = 4.6f

/** WCAG's contrast ratio between two opaque colours. */
fun contrastRatio(a: Color, b: Color): Float {
    val la = a.luminance()
    val lb = b.luminance()
    return (max(la, lb) + 0.05f) / (min(la, lb) + 0.05f)
}

/** Below this OKLCH chroma a ground has no hue worth turning: the light and dark surfaces. The seven colours start at 0.068. */
private const val NEUTRAL_CHROMA = 0.04

/** The chroma of the app's hue at the foot of a white pane of glass: a tint, not a colour. */
private const val GLASS_FOOT_TINT = 0.03

private val WARM_HUES = 20.0..130.0

private val TURNS_TOWARD_OLIVE = 7.0..187.0
private const val OLIVE = 97.0

/** Up to this hue a colour is a red or a terracotta, with room to turn toward amber before olive. */
private const val EMBER = 60.0

/** The shades of one ground, each kept legible for its inks at [bar]. */
private class Shades(private val base: Color, private val inks: List<Color>, private val bar: Float = MIN_INK_CONTRAST) {
    private val lch = Oklch.of(base)
    val lightness: Double get() = lch.l
    val chroma: Double get() = lch.c
    val hue: Double get() = lch.h

    // What each ink is owed: the bar, or what the flat card gives it where that is already less
    // (no dress has such a card; a wallpaper's scheme may). A finish never costs an ink more.
    private val owed = inks.map { min(bar, contrastRatio(it.compositeOver(base), base)) }
    private val lightInks = inks.isNotEmpty() && inks.first().compositeOver(base).luminance() > base.luminance()

    fun moved(dL: Double, dH: Double = 0.0, chromaTimes: Double = 1.0): Color = at(dL, hue + dH, chroma * chromaTimes)

    fun at(dL: Double, h: Number, c: Number): Color {
        val hue = h.toDouble()
        val chroma = c.toDouble()
        val target = (lch.l + dL).coerceIn(0.0, 1.0)
        val wanted = Oklch(target, chroma, hue).toColor()
        if (legible(wanted)) return wanted
        // The nearest lightness that keeps every ink, between the target and the far end where
        // they read for sure (black under light inks, white under dark ones).
        var good = if (lightInks) 0.0 else 1.0
        // Inks on both sides of the ground leave no such end: the flat colour, which owes nothing.
        if (!legible(Oklch(good, chroma, hue).toColor())) return base
        var bad = target
        repeat(SEARCH_STEPS) {
            val mid = (good + bad) / 2
            if (legible(Oklch(mid, chroma, hue).toColor())) good = mid else bad = mid
        }
        return Oklch(good, chroma, hue).toColor()
    }

    private fun legible(ground: Color): Boolean =
        inks.indices.all { contrastRatio(inks[it].compositeOver(ground), ground) >= owed[it] }
}

private const val SEARCH_STEPS = 24

/** A colour in OKLCH (Björn Ottosson, 2020): lightness 0 to 1, chroma, hue in degrees. */
private data class Oklch(val l: Double, val c: Double, val h: Double) {
    /** Back to sRGB at this lightness and hue, chroma lowered until the colour exists there. */
    fun toColor(): Color {
        var rgb = linear(c)
        if (!inGamut(rgb)) {
            var lo = 0.0
            var hi = c
            repeat(SEARCH_STEPS) {
                val mid = (lo + hi) / 2
                if (inGamut(linear(mid))) lo = mid else hi = mid
            }
            rgb = linear(lo)
        }
        return Color(encode(rgb[0]), encode(rgb[1]), encode(rgb[2]))
    }

    /** The colour [t] of the way to [other], along a straight line in OKLab. */
    fun towards(other: Oklch, t: Double): Oklch {
        val (l, a, b) = lab().zip(other.lab()) { from, to -> from + (to - from) * t }
        return ofLab(l, a, b)
    }

    /** Its three OKLab coordinates, the ones a mix is taken in. */
    fun lab(): DoubleArray = doubleArrayOf(l, c * cos(h * PI / 180), c * sin(h * PI / 180))

    private fun linear(chroma: Double): DoubleArray {
        val a = chroma * cos(h * PI / 180)
        val b = chroma * sin(h * PI / 180)
        val long = (l + 0.3963377774 * a + 0.2158037573 * b).pow(3)
        val medium = (l - 0.1055613458 * a - 0.0638541728 * b).pow(3)
        val short = (l - 0.0894841775 * a - 1.2914855480 * b).pow(3)
        return doubleArrayOf(
            4.0767416621 * long - 3.3077115913 * medium + 0.2309699292 * short,
            -1.2684380046 * long + 2.6097574011 * medium - 0.3413193965 * short,
            -0.0041960863 * long - 0.7034186147 * medium + 1.7076147010 * short,
        )
    }

    companion object {
        fun of(color: Color): Oklch {
            val r = decode(color.red)
            val g = decode(color.green)
            val b = decode(color.blue)
            val l = cbrt(0.4122214708 * r + 0.5363325363 * g + 0.0514459929 * b)
            val m = cbrt(0.2119034982 * r + 0.6806995451 * g + 0.1073969566 * b)
            val s = cbrt(0.0883024619 * r + 0.2817188376 * g + 0.6299787005 * b)
            val okL = 0.2104542553 * l + 0.7936177850 * m - 0.0040720468 * s
            val okA = 1.9779984951 * l - 2.4285922050 * m + 0.4505937099 * s
            val okB = 0.0259040371 * l + 0.7827717662 * m - 0.8086757660 * s
            return ofLab(okL, okA, okB)
        }

        fun ofLab(l: Double, a: Double, b: Double): Oklch =
            Oklch(l, sqrt(a * a + b * b), (atan2(b, a) * 180 / PI + 360) % 360)

        private const val GAMUT_SLACK = 1e-6

        private fun inGamut(rgb: DoubleArray): Boolean = rgb.all { it in -GAMUT_SLACK..1 + GAMUT_SLACK }

        private fun decode(v: Float): Double = if (v <= 0.04045f) v / 12.92 else ((v + 0.055) / 1.055).pow(2.4)

        private fun encode(v: Double): Float {
            val x = v.coerceIn(0.0, 1.0)
            return (if (x <= 0.0031308) 12.92 * x else 1.055 * x.pow(1 / 2.4) - 0.055).toFloat()
        }
    }
}
