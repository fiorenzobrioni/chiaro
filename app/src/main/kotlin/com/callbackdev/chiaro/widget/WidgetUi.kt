package com.callbackdev.chiaro.widget

import android.app.LocaleManager
import android.app.WallpaperColors
import android.app.WallpaperManager
import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.text.LineBreaker
import android.os.Build
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import android.util.TypedValue
import android.view.View
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider as FixedColorProvider
import com.callbackdev.chiaro.MainActivity
import com.callbackdev.chiaro.ui.shell.ShellDestination
import com.callbackdev.chiaro.ui.shell.ShellTab
import com.callbackdev.chiaro.R
import com.callbackdev.chiaro.data.AppPalette
import com.callbackdev.chiaro.domain.settings.UnitSettings
import com.callbackdev.chiaro.domain.sky.SkyVerdictKind
import com.callbackdev.chiaro.domain.warnings.WarningLevel
import com.callbackdev.chiaro.ui.format.Formats
import com.callbackdev.chiaro.ui.icons.ChiaroIcons
import com.callbackdev.chiaro.ui.theme.ChiaroColors
import com.callbackdev.chiaro.ui.theme.ChiaroPalette
import com.callbackdev.chiaro.ui.theme.SkyGradient
import com.callbackdev.chiaro.ui.theme.SkyPalette
import com.callbackdev.chiaro.ui.theme.WidgetCardColor
import com.callbackdev.chiaro.ui.theme.WidgetFinish
import com.callbackdev.chiaro.ui.theme.WidgetGround
import com.callbackdev.chiaro.ui.theme.oklchHue
import com.callbackdev.chiaro.ui.theme.onSky
import com.callbackdev.chiaro.ui.theme.widgetGround
import com.callbackdev.chiaro.ui.theme.widgetSkyGround
import com.callbackdev.chiaro.ui.theme.paletteFor
import com.callbackdev.chiaro.ui.theme.widgetCardContainer
import com.callbackdev.chiaro.ui.today.SkySnapshot
import com.callbackdev.chiaro.ui.today.TodayUiState
import com.callbackdev.chiaro.ui.warnings.WarningText
import java.time.Duration
import java.time.Instant
import java.util.Locale
import kotlin.math.roundToInt

/**
 * The widgets' side of the design system (Fase 8, redrawn on device review): the
 * default dress is the app's OWN hero — the computed sky gradient with the measured
 * scrim baked in and white ink over it, exactly the §3.6 contract the canvas keeps.
 * The alternatives are a plain card in the app's schemes (dynamic or Chiaro), fixed
 * light, fixed dark, or following the system — each widget chooses for itself.
 */
data class WidgetSchemes(
    val light: ColorScheme,
    val dark: ColorScheme,
    /**
     * The dress the reader picked (DESIGN §2.5). It rides along even when the two
     * schemes above came from the wallpaper, because the semantic tokens and the sky
     * never followed the wallpaper in the first place (§2.3, §3.7) — so a widget under
     * dynamic color still paints the reader's ramps, verdicts and sky.
     */
    val dress: ChiaroPalette
)

fun widgetSchemes(context: Context, dynamicColor: Boolean, palette: AppPalette): WidgetSchemes {
    val dress = paletteFor(palette)
    return if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        WidgetSchemes(dynamicLightColorScheme(context), dynamicDarkColorScheme(context), dress)
    } else {
        WidgetSchemes(dress.lightScheme, dress.darkScheme, dress)
    }
}

/**
 * The model this widget draws, re-read INSIDE the composition whenever [WidgetRefresh]
 * ticks. [initial] is what `provideGlance` already loaded and [loadedAt] the revision it
 * loaded at, so the first frame costs nothing extra and only a real change re-reads.
 *
 * This is the whole of the Fase 8 repaint fix (device report, 4 set): Glance keeps a
 * composition alive for about forty-five seconds and `update()` does not restart
 * `provideGlance`, so a widget that loads its data before `provideContent` and observes
 * nothing afterwards repaints its OWN old numbers. [WidgetRefresh] carries the reason.
 */
@Composable
fun rememberWidgetModel(
    context: Context,
    appWidgetId: Int,
    initial: WidgetModel,
    loadedAt: Long
): WidgetModel {
    val revision by WidgetRefresh.revision.collectAsState()
    val model by produceState(initial, revision) {
        if (revision != loadedAt) value = WidgetData.load(context, appWidgetId)
    }
    return model
}

/** The plain sky dress for [model] ([skyGradientBitmap]), recomputed only when the sky or the
 * look really moves: a recomposition is not a reason to allocate another bitmap. */
@Composable
fun rememberSkyBitmap(model: WidgetModel): Bitmap? {
    val sky = model.content?.sky?.takeIf { model.look.background == WidgetBackground.SKY }
    val opacity = model.look.opacityPct
    val table = paletteFor(model.settings.palette).sky
    return remember(sky, opacity, table) { sky?.let { skyGradientBitmap(it, opacity, table) } }
}

/** The two schemes this widget writes in, rebuilt only when the choice behind them does. */
@Composable
fun rememberWidgetSchemes(
    context: Context,
    dynamicColor: Boolean,
    palette: AppPalette
): WidgetSchemes = remember(dynamicColor, palette) { widgetSchemes(context, dynamicColor, palette) }

/** The inks a widget writes with, resolved once per background choice, plus the one
 * fact a quantity ramp needs about the ground they all sit on. */
data class WidgetPalette(
    val primary: androidx.glance.unit.ColorProvider,
    val secondary: androidx.glance.unit.ColorProvider,
    val stale: androidx.glance.unit.ColorProvider,
    /** Whether the effective ground is dark — the sky card, a dark card, a dark
     * wallpaper behind a see-through card — so ramps pick the set that was SELECTED
     * for dark rather than the light one flipped (DESIGN §2.3). */
    val darkGround: Boolean,
    /** The reader's palette, carried so the ramps and verdicts on this card come from
     * the same dress as the app's (§2.5). */
    val dress: ChiaroPalette
) {
    /** The §2.3 set for the ground this card really has. */
    val colors: ChiaroColors get() = dress.colors(darkGround)
}

/**
 * The system's answer at render time: is the phone in night mode right now? Glance's
 * own day/night providers are resolved by the LAUNCHER, and a host that flips the
 * card without flipping the words leaves dark ink on a dark card (device report,
 * 3 set). Resolving every color here against one configuration makes that split
 * impossible; the Application repaints on every configuration change, so the answer
 * can only go stale while the process is dead, and the next sync corrects it.
 */
fun isNight(context: Context): Boolean =
    (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
        Configuration.UI_MODE_NIGHT_YES

/**
 * Whether the wallpaper behind a see-through card can carry DARK text, by the system's
 * own account: [WallpaperColors.HINT_SUPPORTS_DARK_TEXT], which the platform sets when
 * it has looked at the image and found it bright enough. A see-through card has no
 * ground of its own, and the phone's THEME is a bad proxy for what is behind it — a
 * light theme over a near-black wallpaper is common, and it made theme-following ink
 * invisible (device screenshot, 3 set).
 *
 * The hint is an AFFIRMATIVE signal and is read as one (device report, 4 set): dark ink
 * only when the system says the ground is bright, light ink in every other case — hint
 * absent, colors not extracted yet, a live wallpaper that answers nothing at all, or the
 * call failing outright. The 3-set version fell back to the theme when it got no answer,
 * and that is exactly the reported failure: a light theme over a black wallpaper wrote
 * black on black, while the same phone in dark mode was fine. Falling back the other way
 * cannot produce that, because a bright wallpaper is precisely the case the hint exists
 * to announce.
 *
 * The lock screen is asked as a second source: on the phones where the home wallpaper's
 * colors are unavailable the two are usually the same image, and one more answer is
 * better than none.
 */
fun wallpaperWantsDarkInk(context: Context): Boolean {
    val manager = runCatching { WallpaperManager.getInstance(context) }.getOrNull() ?: return false
    val colors = wallpaperColors(manager, WallpaperManager.FLAG_SYSTEM)
        ?: wallpaperColors(manager, WallpaperManager.FLAG_LOCK)
        ?: return false
    return colors.colorHints and WallpaperColors.HINT_SUPPORTS_DARK_TEXT != 0
}

private fun wallpaperColors(manager: WallpaperManager, which: Int): WallpaperColors? =
    runCatching { manager.getWallpaperColors(which) }.getOrNull()

/** [widgetInk]'s answer, dressed in the colors it names. The decision itself is pure
 * and lives next door precisely so a test can pin it (`WidgetInkTest`). */
private fun palette(ink: WidgetInk, schemes: WidgetSchemes): WidgetPalette {
    val (primary, secondary, stale) = inkColors(ink, schemes)
    return WidgetPalette(
        primary = FixedColorProvider(primary),
        secondary = FixedColorProvider(secondary),
        stale = FixedColorProvider(stale),
        darkGround = ink.darkGround,
        dress = schemes.dress
    )
}

/** The three inks [ink] names, as colours: the ink, the quiet one, the freshness one. */
private fun inkColors(ink: WidgetInk, schemes: WidgetSchemes): Triple<Color, Color, Color> = when (ink) {
    // The sky card's one white (DESIGN §2.8), as the app's canvas writes (§3.6).
    WidgetInk.ON_SKY -> Triple(SkyInk, SkyInk, SkyInk)
    // The coloured cards' white pair (§2.6), each colour picked to hold it at 4.6:1.
    WidgetInk.ON_COLOR -> Triple(Color.White, Color.White.copy(alpha = 0.75f), Color.White.copy(alpha = 0.85f))
    WidgetInk.ON_LIGHT -> Triple(
        schemes.light.onSurface,
        schemes.light.onSurfaceVariant,
        schemes.dress.lightColors.freshness.ink
    )
    WidgetInk.ON_DARK -> Triple(
        schemes.dark.onSurface,
        schemes.dark.onSurfaceVariant,
        schemes.dress.darkColors.freshness.ink
    )
}

/** The card's inner padding: the roomy default, and the tighter dress for the
 * one-cell widgets, whose bigger icon needs the air (device review, 3 set). */
val WidgetCardPadding = 14.dp
val WidgetCardPaddingTight = 12.dp

/** The air the Now widget's hero leaves above and below itself: it is one row, so
 * the glyph may own almost the whole height (4th device pass, measured). */
val WidgetCardPaddingSnug = 6.dp

/**
 * The Now widget's two kinds of edge, which are not each other (committente, 7 set: the
 * icon a little too close to the leading edge, the words decidedly close to the trailing
 * one). An edge carries either a glyph or words, and the two need different numbers.
 *
 * **A glyph edge takes 4 dp.** A weather drawing brings a margin of its own, so the edge
 * only needs the difference. Measured on the ink of the 28 conditions as the tool draws them
 * (11 Dec 2026): 7.1/64 of the box at the tightest (`showers_night`) and 7.9/64 at the
 * median, which is 10 to 11 dp at the ~89 dp box a one-cell grant leaves. 4 dp since 8 set
 * 2026, halved from 8 with the home screen beside a second weather widget for scale: the
 * median is not what a night home screen shows, and `clear_night`, the crescent, keeps 24%
 * of its box empty on that side (22.5% in the family before this one, which the 4 dp was
 * chosen on; 29% until the review of the sizes of 11 Dec 2026 drew the lone bodies larger,
 * `tools/draw_icons.py`, `alone`). Since the three-form
 * layout (8 set, evening) the same 4 dp is also the tall card's trailing inset, because
 * there it is the glyph that meets that edge.
 *
 * **A words edge takes [WidgetCardPadding], 14 dp** — the inset every widget's words
 * write at, since the same evening. It was 12 (the other one-cell widget's) while the
 * only thing on that edge was an optional high/low pair; a right-aligned sentence block
 * is a bigger thing to sit against a corner, and the reference widget insets its own
 * description by ~25 dp on a card with a much larger radius. Fourteen on a 24 dp corner
 * keeps the block clear of the curve, and the two dp came out of a column that no longer
 * has the pair to pay for. (The corner is the launcher's own since 13 ott 2026: 24 dp on
 * stock Android 16, the size this was measured on.)
 */
val WidgetCardPaddingLeading = 4.dp
val WidgetCardPaddingTrailing = WidgetCardPadding

/**
 * The card every widget lives in. The sky dress is the same gradient the app's canvas
 * computes for this exact moment, brought down in its own hues until the white pair reads
 * on it (DESIGN §2.8), plain ([skyBitmap]) or with the reader's finish; the reader's
 * opacity thins it, down to fully see-through — the ink always stays full strength. With
 * no report yet there is no sky to show, so SKY falls back to the system card rather
 * than inventing a weather-less gradient.
 */
@Composable
fun WidgetCard(
    model: WidgetModel,
    schemes: WidgetSchemes,
    skyBitmap: Bitmap?,
    contentPadding: Dp = WidgetCardPadding,
    /**
     * The two horizontal edges on their own, because what sits against them is not
     * the same thing: a weather drawing carries a margin of its own and text carries
     * none. The Now widget is the one card that needs the distinction — see
     * [WidgetCardPaddingLeading] for the measured numbers.
     */
    contentPaddingStart: Dp = contentPadding,
    contentPaddingEnd: Dp = contentPadding,
    /**
     * The two vertical edges on their own for the same reason: the Now widget's tall
     * form has a glyph against its top edge and words against its bottom one.
     */
    contentPaddingTop: Dp = contentPadding,
    contentPaddingBottom: Dp = contentPadding,
    /**
     * The screen this card opens (21 set 2026). Null is "just open the app", which
     * lands wherever the reader left it; a card whose material belongs to one tab
     * names that tab instead, because arriving on Today from «Momenti del cielo» asks
     * the reader to go and find again what they had just read on the home screen.
     */
    destination: ShellTab? = null,
    content: @Composable (WidgetPalette) -> Unit
) {
    val look = model.look
    val effectiveBackground = effectiveWidgetBackground(look, hasSky = skyBitmap != null)
    val alpha = look.opacityPct / 100f
    val context = LocalContext.current
    val night = isNight(context)
    val ink = resolveWidgetInk(context, look, schemes, hasSky = skyBitmap != null)
    val resolved = palette(ink, schemes)
    val sky = model.content?.sky
        ?.takeIf { effectiveBackground == WidgetBackground.SKY }
        ?.let { skyGradient(it, paletteFor(model.settings.palette).sky) }
    val finished = widgetFinishedGround(look, effectiveBackground, schemes, night, sky)
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            // The launcher's own corner (widget review, 13 ott 2026): it was a fixed 24 dp,
            // and beside the launcher's other widgets — 24 dp on stock Android 16, other
            // values where a phone's launcher sets its own — the card could wear a corner of
            // its own. The platform names the radius the
            // home screen gives its widgets, and every card of the family now takes it.
            .cornerRadius(android.R.dimen.system_app_widget_background_radius)
            // One door for all five cards, destination or not (21 set 2026): the intent
            // is what tells the platform which TASK this is, and a card that opened the
            // app with an intent of its own was opening a second one. The Intent
            // overload is the appwidget artifact's, not the base one's — qualified
            // rather than imported, because the two names would sit side by side and
            // the base one takes a ComponentName.
            .clickable(
                androidx.glance.appwidget.action.actionStartActivity(
                    ShellDestination.intent(context, MainActivity::class.java, destination)
                )
            )
    ) {
        if (finished != null) {
            FinishedGround(finished, alpha)
        } else if (effectiveBackground == WidgetBackground.SKY && skyBitmap != null) {
            Image(
                provider = ImageProvider(skyBitmap),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = GlanceModifier.fillMaxSize()
            )
        } else {
            val fill = FixedColorProvider(
                widgetCardFill(effectiveBackground, schemes, night, alpha, look.cardColor)
            )
            Box(modifier = GlanceModifier.fillMaxSize().background(fill)) {}
        }
        Box(
            modifier = GlanceModifier.fillMaxSize().padding(
                start = contentPaddingStart,
                top = contentPaddingTop,
                end = contentPaddingEnd,
                bottom = contentPaddingBottom
            )
        ) {
            content(resolved)
        }
    }
}

/** The ground a card really paints: SKY with no report yet has no sky to show, and
 * falls back to the system card rather than inventing a weather-less gradient. */
fun effectiveWidgetBackground(look: WidgetLook, hasSky: Boolean): WidgetBackground =
    if (look.background == WidgetBackground.SKY && !hasSky) WidgetBackground.SYSTEM else look.background

/**
 * The inks a card writes with, resolved exactly as [WidgetCard] resolves them — shared
 * with the arc widget's configuration preview (9 set 2026), so the preview cannot pick
 * an ink the launcher would not.
 *
 * The wallpaper is asked only when the card is see-through enough to matter AND the
 * reader has not already named an ink by picking a light or a dark card: it is a binder
 * round-trip, and [widgetInk] would throw the answer away in every other case anyway.
 */
fun resolveWidgetPalette(
    context: Context,
    look: WidgetLook,
    schemes: WidgetSchemes,
    hasSky: Boolean
): WidgetPalette = palette(resolveWidgetInk(context, look, schemes, hasSky), schemes)

/** Which ink [resolveWidgetPalette] dresses: [widgetInk]'s answer for this card, now. */
fun resolveWidgetInk(
    context: Context,
    look: WidgetLook,
    schemes: WidgetSchemes,
    hasSky: Boolean
): WidgetInk {
    val effectiveBackground = effectiveWidgetBackground(look, hasSky)
    val night = isNight(context)
    val delegatesInk = effectiveBackground == WidgetBackground.SKY ||
        effectiveBackground == WidgetBackground.SYSTEM
    val wallpaperCarriesDarkInk = look.opacityPct < InkTrustFloorPct && delegatesInk &&
        wallpaperWantsDarkInk(context)
    return widgetInk(effectiveBackground, look.opacityPct, night, wallpaperCarriesDarkInk)
}

/**
 * A card's ground with the reader's finish (DESIGN §2.7, 1 dic 2026), at full strength,
 * every colour it paints legible (4.6:1) under the ink, the quiet ink and the freshness ink
 * this ground carries when it is solid. Those inks at any opacity: a see-through card may
 * write in others (the wallpaper's say), which no ground can answer for, and a finish computed
 * for them changed its colours as the opacity crossed [InkTrustFloorPct], under the reader's
 * finger and unlike its tile in the settings. So a finish is one picture, and the opacity only
 * thins it. The light and dark surfaces take the scheme's own hue for their tints.
 *
 * The sky takes a finish too since 5 dic 2026 (committente: «abilitare la Finitura anche qui
 * per quanto è possibile», DESIGN §2.8): Glow and Glass, drawn from [sky]'s own colours, and
 * no aurora, whose hues the sky does not have ([onSky]).
 *
 * Null for a flat card, the plain sky included ([skyGradientBitmap] paints it); for a sky
 * with no [sky] to draw; and for a card with no ground left to finish: at no opacity a finish
 * would be bitmaps of nothing, sent at every repaint.
 */
fun widgetFinishedGround(
    look: WidgetLook,
    background: WidgetBackground,
    schemes: WidgetSchemes,
    night: Boolean,
    sky: SkyGradient? = null
): WidgetGround? {
    if (look.opacityPct <= 0) return null
    if (background == WidgetBackground.SKY) {
        val finish = look.finish.onSky()
        if (sky == null || finish == WidgetFinish.FLAT) return null
        return widgetSkyGround(finish, sky, SkyInks, SkyInkContrast)
    }
    if (look.finish == WidgetFinish.FLAT) return null
    val base = widgetCardFill(background, schemes, night, 1f, look.cardColor)
    val ink = widgetInk(background, FullOpacityPct, night, wallpaperCarriesDarkInk = false)
    val appHue = oklchHue((if (ink.darkGround) schemes.dark else schemes.light).primary)
    return widgetGround(look.finish, base, inkColors(ink, schemes).toList(), appHue)
}

/** A card that is all its own ground: the opacity [widgetFinishedGround] reads a ground's inks at. */
private const val FullOpacityPct = 100

/**
 * A finished ground under the card's content: the ground painted for the size the launcher
 * granted ([GroundPainter]), and the glass's thread on its edge, its two ends as painted and
 * the run between them stretched across the card. The card's corner clips both, as it clips a
 * flat card's colour.
 */
@Composable
private fun FinishedGround(ground: WidgetGround, alpha: Float) {
    val context = LocalContext.current
    val size = LocalSize.current
    val density = context.resources.displayMetrics.density
    val widthPx = (size.width.value * density).roundToInt()
    val heightPx = (size.height.value * density).roundToInt()
    val bitmap = remember(ground, widthPx, heightPx, alpha) {
        GroundPainter.paintGround(ground, widthPx, heightPx, alpha)
    }
    Image(
        provider = ImageProvider(bitmap),
        contentDescription = null,
        contentScale = ContentScale.FillBounds,
        modifier = GlanceModifier.fillMaxSize()
    )
    val edge = ground.edge ?: return
    val radiusPx = context.resources.getDimension(android.R.dimen.system_app_widget_background_radius)
    val strokePx = WidgetEdgeStroke.value * density
    val corner = if (edge.top) Alignment.TopStart else Alignment.BottomStart
    if (cardReadsRightToLeft(context)) {
        // A row runs from the right there and would set each end of the thread in the other's
        // corner, turned the wrong way: the whole strip, which reads the same from either side.
        val strip = remember(edge, widthPx, radiusPx, strokePx, alpha) {
            GroundPainter.paintEdge(edge, widthPx, radiusPx, strokePx, alpha)
        }
        Box(modifier = GlanceModifier.fillMaxSize(), contentAlignment = corner) {
            Image(
                provider = ImageProvider(strip),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = GlanceModifier.fillMaxWidth().height((strip.height / density).dp)
            )
        }
        return
    }
    val thread = remember(edge, widthPx, radiusPx, strokePx, alpha) {
        GroundPainter.paintThread(edge, widthPx, radiusPx, strokePx, alpha)
    }
    Box(modifier = GlanceModifier.fillMaxSize(), contentAlignment = corner) {
        // Each end at its own pixels, so the thread stays as sharp as it was painted.
        val end = GlanceModifier.width((thread.start.width / density).dp).fillMaxHeight()
        Row(modifier = GlanceModifier.fillMaxWidth().height((thread.start.height / density).dp)) {
            Image(
                provider = ImageProvider(thread.start),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = end
            )
            Image(
                provider = ImageProvider(thread.run),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = GlanceModifier.defaultWeight().fillMaxHeight()
            )
            Image(
                provider = ImageProvider(thread.end),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = end
            )
        }
    }
}

/**
 * Whether a card may be laid out from the right. Glance composes it in the direction of the
 * app's own language and the launcher inflates it under the phone's: either one reading right
 * to left is enough to carry what reads the same from both sides.
 */
internal fun cardReadsRightToLeft(context: Context): Boolean {
    val phone = runCatching { context.getSystemService(LocaleManager::class.java)?.systemLocales }.getOrNull()
    val rightToLeft = phone?.takeIf { !it.isEmpty }?.get(0)?.let(TextUtils::getLayoutDirectionFromLocale)
    return context.resources.configuration.layoutDirection == View.LAYOUT_DIRECTION_RTL ||
        rightToLeft == View.LAYOUT_DIRECTION_RTL
}

/** The glass's thread: one dp, the finest line a launcher draws the same on every density. */
val WidgetEdgeStroke = 1.dp

/**
 * A plain card's fill for a background that is not the sky, at the reader's opacity. A
 * coloured card ([WidgetBackground.COLOR], 19 set 2026) takes its ground from the table in
 * `ui/theme` rather than from either scheme: it is a colour the reader chose for this card,
 * not a surface the generator produced, and it does not follow the phone's mode for the
 * same reason the sky does not (DESIGN §2.6).
 */
fun widgetCardFill(
    background: WidgetBackground,
    schemes: WidgetSchemes,
    night: Boolean,
    alpha: Float,
    cardColor: WidgetCardColor
): Color = when (background) {
    WidgetBackground.LIGHT -> schemes.light.surface.copy(alpha = alpha)
    WidgetBackground.DARK -> schemes.dark.surface.copy(alpha = alpha)
    WidgetBackground.COLOR -> widgetCardContainer(cardColor).copy(alpha = alpha)
    else -> (if (night) schemes.dark.surface else schemes.light.surface).copy(alpha = alpha)
}

/** The canvas' gradient for [sky] in [table]: what the app's hero paints at this moment. */
fun skyGradient(sky: SkySnapshot, table: SkyPalette): SkyGradient = table.gradient(
    sunAltitudeDeg = sky.sunAltitudeDeg,
    cloudPct = sky.cloudPct,
    precipPct = sky.precipPct,
    moonIllumination = sky.moonIllumination,
    moonAltitudeDeg = sky.moonAltitudeDeg,
    lightPct = sky.lightPct
)

/**
 * The sky card's one ink (DESIGN §2.8, committente, 5 dic 2026): white on every line, the
 * place, the quiet lines and the freshness alike, as the hero writes (§3.6). Until then the card
 * wrote the white pair, its quiet lines at 75%, and its sky was held deeper to carry them.
 */
internal val SkyInk: Color = Color.White

/** [SkyInk] as the list of inks a ground is held for. */
internal val SkyInks: List<Color> = listOf(SkyInk)

/**
 * How far every colour the sky card paints keeps [SkyInk]: 4.8:1, past the 4.6 a word is owed,
 * because the brightest ground white at 4.6 would allow (Y 0.178) dropped the weather icon's sun
 * to 2.9:1, and at 4.8 (Y 0.169) that sun kept the 3:1 it had on the veiled sky. That was the
 * sun of the family before 11 Dec 2026; the app's own stands at 2.6:1 on that ground, a declared
 * exception (DESIGN §13.1) that `ChiaroFamilyTest` holds it to. `WidgetSkyGroundTest` holds
 * the sky.
 */
internal const val SkyInkContrast: Float = 4.8f

/**
 * The plain sky, rendered (DESIGN §2.8): the canvas' three stops top-to-bottom, each brought
 * down in its own hue until white reads on it at [SkyInkContrast] (uniform rule here — every
 * pixel of a widget can carry text), thinned by the widget's opacity so transparency thins the sky, never
 * the words. Until 5 dic 2026 it was the stops under the §3.6 scrim, a grey veil at 0.55.
 * Painted by [GroundPainter] like a finished ground, at a quarter of [SkyBitmapSide]: a
 * gradient enlarged by the launcher's filtering stays smooth.
 */
fun skyGradientBitmap(sky: SkySnapshot, opacityPct: Int, table: SkyPalette): Bitmap =
    GroundPainter.paintGround(
        widgetSkyGround(WidgetFinish.FLAT, skyGradient(sky, table), SkyInks, SkyInkContrast),
        SkyBitmapSide,
        SkyBitmapSide,
        opacityPct.coerceIn(0, 100) / 100f
    )

/** The side, in pixels, the plain sky is painted for: the launcher stretches it to the card. */
private const val SkyBitmapSide = 320

/**
 * The day's high and low, as the trailing edge of a hero row (committente, 4 set).
 *
 * Tabular figures are not available to Glance, so the pair is several Texts rather than
 * one: it is also the only way to give the two numbers two dresses. Nothing is drawn at
 * all when the report has no day left to describe (§1.1).
 *
 * **[marks]** (committente, 19 set 2026: «con le frecce su e giù ad indicare massima e
 * minima») puts the up and down marks before the two figures instead of a slash between
 * them. One composable and two dresses rather than two composables, because it is one
 * statement at two budgets: the marks dress is ~87 dp at 16 sp against the slash's ~56
 * («27°» and «15°»; ~100 at the widest pair the scale prints), which the text widget's
 * 174 dp trailing column carries easily and the Today widget's 113 dp one does not — so
 * Today keeps the slash, and the card with the room says it outright. The two figures rose
 * by 12 dp on 20 set when each mark stopped paying its own air out of its own box, and the
 * column that carries them has 30 dp to spare at the widest.
 *
 * **Which dress it wears decides how the two figures are sorted**, and that is the whole
 * difference between them (committente, 20 set 2026, on the device: the low read as the
 * smaller number of the two, and it was never meant to be a smaller number).
 *
 * - **With the marks**, both halves are set alike — same size, same weight, same ink, and
 *   the two marks tinted with it. ↑ and ↓ already say which is which, so the dimming was
 *   saying it a second time and charging a figure for it: §2.3's rule about verdicts read
 *   at this scale — the mark carries the meaning, the ink only ever seconds it, and where
 *   the mark is there the ink is free to stop shouting.
 * - **With the slash** there is no mark to carry it, so the ink stays the thing that sorts
 *   the pair: the high first and strong, the low after it and dimmed. That is the app's own
 *   emphasis, not a borrowed convention — the week's rows print the low in
 *   `onSurfaceVariant` and the high in the plain one for exactly this reason.
 */
@Composable
fun DayRange(
    highC: Double,
    lowC: Double,
    units: UnitSettings,
    palette: WidgetPalette,
    /** The pair's size. The default is the place name's, which is the rank the pair sits
     * at on every card that draws a place beside it. */
    size: TextUnit = DayRangeSp,
    marks: Boolean = false,
    /** The evening's pair ([CardPair.evening]): tonight's low and tomorrow's high, said in
     * words ([eveningPairText]) in the longest form that fits [room]. */
    evening: Boolean = false,
    /** The width the line may take: the far edge's column the card measures its sentence in. */
    room: Dp = Dp.Infinity
) {
    val locale = glanceLocale()
    val context = LocalContext.current
    // One dress for both figures in the marks form, and it is the high's: see the header
    // for why the low stops being dimmed the moment a ↓ stands in front of it.
    val strong = TextStyle(
        color = palette.primary,
        fontSize = size,
        fontWeight = FontWeight.Medium
    )
    if (evening) {
        // In the pair's own dress: one line, the figures' size, weight and ink.
        Text(
            text = eveningPairText(context, highC, lowC, units, size.value, room, locale),
            style = strong,
            maxLines = 1
        )
        return
    }
    val high = Formats.temperature(highC, units.temperature, locale)
    val low = Formats.temperature(lowC, units.temperature, locale)
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (marks) RangeMark(high = true, ink = palette.primary, size = size, context = context)
        Text(text = high, style = strong, maxLines = 1)
        if (marks) {
            // The air between the two halves is the mark's own leading padding, so the
            // row stays four children rather than five (Glance drops the eleventh child
            // of a container without a word, and every widget here counts them).
            RangeMark(
                high = false, ink = palette.primary, size = size, context = context,
                leading = RangeMarkGap
            )
        } else {
            // Punctuation, not prose: a slash between two temperatures reads the same in
            // every language this app speaks, so it stays in the code.
            Text(
                text = " / ",
                style = secondaryStyle(palette, size),
                maxLines = 1
            )
        }
        Text(
            text = low,
            style = if (marks) strong else secondaryStyle(palette, size),
            maxLines = 1
        )
    }
}

/**
 * The evening's pair in words (14 dic 2026, the committente: «la chiarezza delle informazioni
 * deve essere nel punto dove sono presenti le informazioni stesse, non altrove»): the longest of
 * three forms that fits [room] at [sizeSp], measured in the reader's font scale with the
 * family's slack ([RowFitSlack]). By day the marks stay: ↑ and ↓ under a place read as the day's
 * high and low in every weather app. In the evening they did not say that the figures had
 * become tonight's and tomorrow's, and the switch's note in the settings is not where a reader
 * looks.
 *
 * - «Stanotte −1° · domani 8°», the hero's own line (171 dp at 16 sp, 185 at «−12° · −3°"): a
 *   tablet's card, a four-by-one from ~412 dp.
 * - «Notte −1° · domani 8°» (149, 163): a four-by-one from ~380 dp, where the long form misses by
 *   1 to 6 dp at 398; and the committente's ~334 dp card, whose text at ~84% of the default
 *   leaves it 122 dp for a form of 117 (measured on 14 dic 2026, at the limit).
 * - «Stanotte −1°» alone (85, 94): the reference four-by-one (340 dp, 111–132 of column), a
 *   two-by-two. Tonight's low is the evening's figure; tomorrow's high comes back at midnight as
 *   the day's. One figure with its name is clearer than two without.
 */
internal fun eveningPairText(
    context: Context,
    highC: Double,
    lowC: Double,
    units: UnitSettings,
    sizeSp: Float,
    room: Dp,
    locale: Locale = Locale.getDefault()
): String {
    val high = Formats.temperature(highC, units.temperature, locale)
    val low = Formats.temperature(lowC, units.temperature, locale)
    val forms = listOf(
        context.getString(R.string.hero_tonight_tomorrow, low, high),
        context.getString(R.string.widget_pair_evening_short, low, high)
    )
    return forms.firstOrNull { measureWidgetText(context, it, sizeSp, medium = true) + RowFitSlack <= room }
        ?: context.getString(R.string.widget_pair_evening_low, low)
}

/**
 * The pair a card draws beside its sentence (13 dic 2026, the committente: «nel widget la frase
 * non mi sembra chiara, soprattutto la temperatura dopo la virgola»). By day the day's high and
 * low; **from sunset to midnight tonight's low and tomorrow's high**, as the hero's line has
 * said them since 7 dic 2026 ([com.callbackdev.chiaro.ui.today.Tonight]): at 23:28 a card still
 * printed the day's «↑10° ↓−2°», the low of a morning already gone, under «Gelo stanotte, −1°»,
 * two lows with no name. [evening] tells the card which pair it holds, and the card says it in
 * words ([eveningPairText]).
 */
internal data class CardPair(val highC: Double, val lowC: Double, val evening: Boolean)

/** [CardPair] for [content]: the hero's own evening figures, else the day's row. */
internal fun cardPair(content: TodayUiState.Content): CardPair? =
    content.tonight?.let { CardPair(highC = it.tomorrowHighC, lowC = it.lowC, evening = true) }
        ?: content.week.firstOrNull()?.forecast?.let { CardPair(highC = it.highC, lowC = it.lowC, evening = false) }

/**
 * One of the two marks, sized on the figure's own text size and the reader's font scale —
 * like the position pin, and for the reason that one gives: a glyph that stays put while
 * the words grow stops being part of the same line. It carries the words that name it, so
 * a screen reader says «massima 25°» rather than reading a number with no subject.
 *
 * **The air is on a wrapper and never on the mark** (20 set 2026), and this is the whole of
 * the «la freccia della minima è più piccola» the committente reported twice. Glance's
 * `padding` is `RemoteViews.setViewPadding` on the SAME view the size lands on, and an
 * `Image` scales its drawing to Fit what is left: an `ImageView` asked for a 16 dp box with
 * 8 dp of leading air and 2 of trailing drew the arrow in **6 dp**, beside a high mark that
 * had only the 2 to pay and drew at 14. Less than half the ink, at the same nominal size,
 * from a modifier that reads like it adds space. It was never the ink, which is why
 * repainting the low in the strong colour did not fix it.
 *
 * It is the same trap [WarningChipRow] records for the chip — «a chip's own padding sits
 * INSIDE its background, and a tinted gap is not a gap» — and the reason [PlaceLine] spaces
 * its pin with a `Spacer` instead. A `Box` and not a `Spacer` here only because the row
 * counts its children: this keeps the pair at four.
 */
@Composable
private fun RangeMark(
    high: Boolean,
    ink: androidx.glance.unit.ColorProvider,
    size: TextUnit,
    context: Context,
    leading: Dp = 0.dp
) {
    val box = (size.value * context.resources.configuration.fontScale).dp
    Box(modifier = GlanceModifier.padding(start = leading, end = RangeMarkTextGap)) {
        Image(
            provider = ImageProvider(ChiaroIcons.rangeMarkRes(high)),
            contentDescription = context.getString(
                if (high) R.string.widget_range_high else R.string.widget_range_low
            ),
            colorFilter = ColorFilter.tint(ink),
            modifier = GlanceModifier.size(box)
        )
    }
}

/**
 * What a [DayRange] occupies on its line, so a layout that has to leave room for one can
 * ask rather than guess ([measureWidgetText]'s own argument). It mirrors the composable
 * above it piece by piece — change one and this has to change with it.
 */
fun dayRangeWidth(
    context: Context,
    highC: Double,
    lowC: Double,
    units: UnitSettings,
    size: TextUnit = DayRangeSp,
    marks: Boolean = false
): Dp {
    val locale = Locale.getDefault()
    val high = Formats.temperature(highC, units.temperature, locale)
    val low = Formats.temperature(lowC, units.temperature, locale)
    val figures = measureWidgetText(context, high, size.value, medium = true) +
        measureWidgetText(context, low, size.value, medium = marks)
    if (!marks) return figures + measureWidgetText(context, " / ", size.value, medium = false)
    val box = (size.value * context.resources.configuration.fontScale).dp
    return figures + (box + RangeMarkTextGap) * 2 + RangeMarkGap
}

/** The air between a mark and its figure, and between the high's figure and the low's
 * mark: the same two numbers the place pin uses, one step apart. */
private val RangeMarkTextGap = 2.dp
private val RangeMarkGap = 8.dp

/** The pair sits at the place name's size: it is the same order of fact. */
private val DayRangeSp = WidgetType.Body.sp

/**
 * The empty states sit in the MIDDLE of the card, not at the top of it (committente,
 * 7 set — on the Now widget the "no forecast yet" line was jammed into the top corner
 * of a card that was otherwise empty).
 *
 * A card with content has a shape that decides where the words go: the hero row is
 * centred on the Now widget, the header is the top of a full column on Today and Sky.
 * A card with one or two lines in it has no such shape, and left at the top those lines
 * read like content that failed to finish loading rather than a message. Centred on the
 * card's own axis they read as the message they are — and it is the same treatment on
 * all three widgets, which is the other half of the report.
 */
private val EmptyStateModifier: GlanceModifier get() = GlanceModifier.fillMaxSize()

/** The honest empty state: no place yet, and the tap that fixes it. */
@Composable
fun NoPlaceContent(palette: WidgetPalette) {
    val context = LocalContext.current
    Column(
        modifier = EmptyStateModifier,
        verticalAlignment = Alignment.Vertical.CenterVertically
    ) {
        Text(
            text = context.getString(R.string.empty_no_place_title),
            style = TextStyle(
                color = palette.primary,
                fontSize = WidgetType.Body.sp,
                fontWeight = FontWeight.Medium
            )
        )
        Text(
            text = context.getString(R.string.widget_no_place_hint),
            style = TextStyle(color = palette.secondary, fontSize = WidgetType.Label.sp)
        )
    }
}

/** A place with no report yet: said plainly, never a grey zero (DESIGN §1.1). */
@Composable
fun NoDataContent(palette: WidgetPalette) {
    val context = LocalContext.current
    Column(
        modifier = EmptyStateModifier,
        verticalAlignment = Alignment.Vertical.CenterVertically
    ) {
        Text(
            text = context.getString(R.string.widget_no_data),
            style = TextStyle(color = palette.secondary, fontSize = WidgetType.Label.sp)
        )
    }
}

@Composable
fun secondaryStyle(palette: WidgetPalette, size: TextUnit): TextStyle =
    TextStyle(color = palette.secondary, fontSize = size)

/**
 * The place a card is showing, with the position pin before the name when that place
 * is the phone's own (device request, 7 set). It is Today's header rule (§5.1) carried
 * onto the home screen, for the reason that rule exists: a saved "Cavenago" and a fix
 * standing in Cavenago are two identical cards, and a card that is following the
 * reader around should say so. Same glyph as the app screen — see the drawable.
 *
 * The pin is sized on the name's own text size and the reader's font scale, like
 * [textInkBalance] and for the same reason: a glyph that stays put while the words
 * grow stops being part of the same line.
 *
 * **In the strong ink since 7 dic 2026** (committente, with the four-by-one over the
 * family's cards on the home screen: «scrivere in bianco pieno il nome della località che ora
 * sembra leggermente grigio»). The place is the card's label, the first words on it, and the
 * family writes its cards' labels in the strong ink; it was the quiet one, which on a coloured
 * card is white at 75%. Regular, as the sentence beside it is not ([PlaceWeight]).
 */
@Composable
fun PlaceLine(
    name: String,
    fromGps: Boolean,
    palette: WidgetPalette,
    size: TextUnit,
    modifier: GlanceModifier = GlanceModifier
) {
    val context = LocalContext.current
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
        if (fromGps) {
            Image(
                provider = ImageProvider(R.drawable.ic_place_pin),
                // The pin's own words, so the card reads "My position, Cavenago"
                // rather than showing a mark it never names.
                contentDescription = context.getString(R.string.places_gps_title),
                colorFilter = ColorFilter.tint(palette.primary),
                modifier = GlanceModifier.size(placePinSize(context, size.value))
            )
            Spacer(modifier = GlanceModifier.width(PlacePinGap))
        }
        Text(
            text = name,
            style = TextStyle(
                color = palette.primary,
                fontSize = size,
                fontWeight = PlaceWeight
            ),
            maxLines = 1
        )
    }
}

/**
 * The width [PlaceLine] takes for [name] at [sizeSp]: the name in the phone's own face
 * ([measureWidgetText]), the position pin and its gap when the place is the reader's
 * position, and the family's slack. What the one-row «At a glance» sizes its words' column
 * on ([nowRowLeading]).
 */
internal fun placeLineWidth(context: Context, name: String, fromGps: Boolean, sizeSp: Float): Dp =
    measureWidgetText(context, name, sizeSp, medium = false) +
        (if (fromGps) placePinSize(context, sizeSp) + PlacePinGap else 0.dp) + RowFitSlack

/**
 * **The place is Regular, in the strong ink** (committente, 8 dic 2026, on the four-by-one on
 * his phone: «valuta anche tu se forse è meglio tornare ad uno stile di testo un po' meno
 * "vistoso" per la località»). It was Medium for a day (7 dic 2026, «metti in Medium anche il
 * nome»), the weight the family's cards write their labels in. Those labels stand alone at
 * their cards' tops; this one has the day's sentence beside it in the same 16 sp, Medium and in
 * the same ink, and two lines in one type on one row ask to be read at once: on the phone the
 * name read as loud as the sentence, which is what the card is for. Regular keeps what the label
 * was given, the strong ink and the top line the family's labels stand on, and gives the row its
 * order back: the number Bold, the sentence Medium, the place Regular.
 *
 * It also costs a long name less width: «Cavenago di Brianza» is 145.3 dp at 16 sp in Roboto
 * Regular against 146.6 in Medium (the fonts' own advances), and a face that sets its Medium
 * wider than Roboto's gives back more. The column the name stands in is [textLeadingColumn]'s.
 */
internal val PlaceWeight = FontWeight.Normal

/**
 * A one-row card's leading column: [place] at the family's top inset ([RowPlaceTop], where the
 * reason is), and under it [block], the number and what goes with it, standing on [air]: on a
 * one-row card [rowAir], so the number's baseline is as far over the card's bottom as the
 * place's capitals are under its top ([rowMargin], 8 dic 2026). The block hangs from the
 * bottom, so where the number is capped and the height has more than it, the more goes between
 * the place and the number and never under the baseline.
 * [top] is that inset from the top of this column: the whole of it on a card with no top padding
 * of its own, less the card's own where it has some (the hours' card). [modifier] gives the
 * column its width and, on a one-row card, the row's height. The hours' card's hero wraps its
 * content instead, with no air: there the column is its content's height, and the row centres
 * it. The text card's alone since 11 dic 2026, when the one-row «At a glance» put its place
 * under its number ([NowHeroRow]).
 *
 * **The place is in the column's flow, not drawn over the block** (review, 7 dic 2026). Drawn
 * over it, as it was for the morning of that day, it was the last child of its box, and Android
 * hands a card's views to a screen reader sorted by where they stand and, at a tie, the taller
 * first: TalkBack read «6°, Domani ombrello dalle 21:00, Milano», the place last, where every
 * other card says the place first (measured on the recording, `WidgetReadingOrderTest`).
 *
 * The budget counts the place's line at the estimate (21.12 dp at 16 sp) and the face draws its
 * own (21.5 in the tests' Roboto): the box under it is that much shorter, and the block, taller
 * than its box by as much, gives it out of its last child, the air: the number stands under the
 * place's real line, 0.4 dp lower than the budget, and the bottom margin is that much short of
 * the top one. That air is the card's headroom for the
 * reason the card lends its vertical insets back ([textCardPaddingVertical]): a face that boxes
 * taller than the estimate grows into it before the box clips a line.
 */
@Composable
internal fun RowLeading(
    modifier: GlanceModifier,
    top: Dp,
    place: @Composable () -> Unit,
    air: Dp,
    block: @Composable () -> Unit
) {
    Column(modifier = modifier) {
        Spacer(modifier = GlanceModifier.height(top))
        place()
        Box(
            modifier = GlanceModifier.defaultWeight().fillMaxWidth(),
            contentAlignment = Alignment.BottomStart
        ) {
            Column(modifier = GlanceModifier.fillMaxWidth()) {
                block()
                Spacer(modifier = GlanceModifier.height(air))
            }
        }
    }
}

/**
 * **The hero temperature: the figures in Bold, the degree a ring of its own** (committente,
 * 8 dic 2026, [DegreeRingShare]). [text] is the formatted temperature («6°», «−12°»); its
 * figures are one `Text`, and the ring after them an `Image` with its top on the figures'
 * top, measured in the phone's bold face ([widgetHeroFace]) at the size the `TextView`
 * really draws (a non-linear font scale included, as [measureWidgetText] resolves it).
 *
 * A screen reader hears the figures' description, the whole temperature, and nothing from
 * the ring: «6°», as before the two were split. The row is the figures' line box, so every
 * budget that counts this number's line counts this row; its width is under the old one
 * ([TempEmWidth]). Two children, against Glance's ten; the ring's air is its wrapper's, never
 * its own box's (`WidgetGlyphBoxTest`'s rule).
 */
@Composable
internal fun HeroFigure(
    text: String,
    sizeSp: Float,
    palette: WidgetPalette,
    modifier: GlanceModifier = GlanceModifier
) {
    val context = LocalContext.current
    val figures = text.removeSuffix("°")
    Row(verticalAlignment = Alignment.Top, modifier = modifier) {
        Text(
            text = figures,
            style = TextStyle(
                color = palette.primary,
                fontSize = sizeSp.sp,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1,
            modifier = GlanceModifier.semantics { contentDescription = text }
        )
        if (figures.length < text.length) {
            val em = widgetTextEm(context, sizeSp)
            val face = widgetHeroFace()
            Box(modifier = GlanceModifier.padding(start = degreeRingGap(em), top = degreeRingTop(em, face))) {
                Image(
                    provider = ImageProvider(R.drawable.widget_degree_ring),
                    contentDescription = null, // the figures' own description says the degree
                    colorFilter = ColorFilter.tint(palette.primary),
                    modifier = GlanceModifier.size(degreeRingSize(em, face))
                )
            }
        }
    }
}

/** The size a widget's `TextView` draws [sizeSp] at, in dp: the platform's own conversion,
 * so a reader's non-linear font scale is the one applied. */
internal fun widgetTextEm(context: Context, sizeSp: Float): Dp {
    val metrics = context.resources.displayMetrics
    return (TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sizeSp, metrics) / metrics.density).dp
}

/**
 * The width one line of a widget's text really takes, **measured and not estimated**
 * (20 set 2026). Glance cannot measure text and a layout that has to share a row between
 * two blocks of words has to know how wide one of them is, so the measuring happens where
 * it can: a `Paint` in this process, at the size and weight the `Text` will be given.
 *
 * The face is [Typeface.DEFAULT] — the system font — because that is what a widget is
 * drawn in: a home-screen card is inflated by the launcher from `RemoteViews` and never
 * sees the app's own bundled face, which is the whole reason Settings' «the phone's font»
 * is the closest the app gets to its own widgets. So this is the same font, the same size
 * and the same weight the reader will see, not a guess about them.
 *
 * What it cannot promise: a launcher on a phone whose system interface runs a different
 * face from the one apps get measures a few percent off ours. That is why every caller
 * keeps [RowFitSlack] and why nothing here is a hard bound — a name that comes out wider
 * than we measured ellipsises exactly as it did before, which is the state we started from.
 *
 * The size is resolved through [TypedValue] rather than `scaledDensity` so that a reader's
 * non-linear font scale is the one the platform will really apply.
 */
fun measureWidgetText(context: Context, text: String, sizeSp: Float, medium: Boolean): Dp {
    val metrics = context.resources.displayMetrics
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = if (medium) WidgetMediumTypeface else Typeface.DEFAULT
        textSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sizeSp, metrics)
    }
    return (paint.measureText(text) / metrics.density).dp
}

/**
 * How many lines [text] takes in a column [width] wide: the platform's own line breaker, at
 * the size, weight and face [measureWidgetText] measures with, and with a `TextView`'s own
 * defaults (the high-quality strategy, no hyphens), so it breaks where the launcher's
 * `TextView` will. Counted [RowFitSlack] narrower than the column, for that slack's reason: a
 * face that comes out a little wider on the launcher's side breaks a word earlier, and the
 * plan must already have paid for that line. A count, never a layout: the `Text` still
 * breaks itself, so a sentence counted one line long that takes two is cut as before.
 */
fun widgetTextLines(context: Context, text: String, sizeSp: Float, medium: Boolean, width: Dp): Int {
    val metrics = context.resources.displayMetrics
    val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = if (medium) WidgetMediumTypeface else Typeface.DEFAULT
        textSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sizeSp, metrics)
    }
    val px = ((width - RowFitSlack).value * metrics.density).toInt().coerceAtLeast(1)
    return StaticLayout.Builder.obtain(text, 0, text.length, paint, px)
        .setBreakStrategy(LineBreaker.BREAK_STRATEGY_HIGH_QUALITY)
        .setHyphenationFrequency(Layout.HYPHENATION_FREQUENCY_NONE)
        .setIncludePad(false)
        .build()
        .lineCount
}

/** `sans-serif-medium`, the family Glance's [FontWeight.Medium] resolves to on the
 * launcher's side: measuring Medium text with the Regular face reads ~2% narrow.
 *
 * `by lazy` and not a plain initializer: this file's top-level properties are read by the
 * pure layout tests, and a `Typeface` built while the class loads would drag the whole of
 * `WidgetUi` onto a device. Nothing constructs it until something really measures. */
private val WidgetMediumTypeface: Typeface by lazy {
    Typeface.create("sans-serif-medium", Typeface.NORMAL)
}

/**
 * The system font's line box under the baseline, in ems, **measured** for the reason
 * [measureWidgetText] gives: the card is drawn in the phone's face, not the app's. A
 * `TextView` with its font padding on (a widget's always is) ends its last line at the
 * face's `bottom`, so that is the number. A face that answers something implausible gets
 * Roboto's own ([TextDescentEm]).
 */
fun widgetTextDescentEm(): Float {
    val paint = Paint().apply {
        typeface = Typeface.DEFAULT
        textSize = 100f
    }
    return (paint.fontMetrics.bottom / 100f).takeIf { it in 0.15f..0.45f } ?: TextDescentEm
}

/**
 * The system font's line box and capitals, **measured** as [widgetTextDescentEm] is: what a
 * one-row card needs to stand its number's baseline as far over the bottom as the place's
 * capitals are under the top ([RowFace]). The capital is an «H»'s ink. A face that answers
 * something implausible gets Roboto's own ([RobotoRowFace]).
 */
internal fun widgetRowFace(): RowFace {
    val paint = Paint().apply {
        typeface = Typeface.DEFAULT
        textSize = 100f
    }
    val metrics = paint.fontMetrics
    val capital = Rect().also { paint.getTextBounds("H", 0, 1, it) }
    val face = RowFace(topEm = -metrics.top / 100f, bottomEm = metrics.bottom / 100f, capEm = -capital.top / 100f)
    val plausible = face.topEm in 0.8f..1.4f && face.bottomEm in 0.15f..0.45f && face.capEm in 0.5f..0.9f &&
        face.capEm < face.topEm
    return if (plausible) face else RobotoRowFace
}

/**
 * The hero figures' face, measured as [widgetRowFace] is: what stands the degree ring on the
 * figures' top ([degreeRingTop]). Two differences, both for a ring that has to sit on an
 * edge to the pixel at a hero's size. The face is the bold one the figures are drawn in, so a
 * phone whose bold has a line box of its own gets its own. And it is read at 1000 px, because
 * an «H»'s ink comes back in whole pixels: at 100 px Roboto's 0.711 em capitals read 0.72,
 * and the ring stood half a dp over the figures at 56 sp (measured on the drawn card,
 * 8 dic 2026). A face that answers something implausible gets the regular one's.
 */
internal fun widgetHeroFace(): RowFace {
    val paint = Paint().apply {
        typeface = WidgetBoldTypeface
        textSize = HeroFaceProbePx
    }
    val metrics = paint.fontMetrics
    val capital = Rect().also { paint.getTextBounds("H", 0, 1, it) }
    val face = RowFace(
        topEm = -metrics.top / HeroFaceProbePx,
        bottomEm = metrics.bottom / HeroFaceProbePx,
        capEm = -capital.top / HeroFaceProbePx
    )
    val plausible = face.topEm in 0.8f..1.4f && face.bottomEm in 0.15f..0.45f && face.capEm in 0.5f..0.9f &&
        face.capEm < face.topEm
    return if (plausible) face else widgetRowFace()
}

private const val HeroFaceProbePx = 1000f

/** Built when something measures, for the reason [WidgetMediumTypeface] gives. */
private val WidgetBoldTypeface: Typeface by lazy { Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }

/** The air a measured width is given before it is used as a width: the launcher's font
 * is not this process's font, and a block that asks for exactly what it measured wraps
 * or ellipsises on the first phone that rounds the other way. */
val RowFitSlack = 4.dp

/** The app screen puts a 20dp pin before a 22sp title; the ratio travels, the numbers
 * do not — a widget's name is 16sp. */
private fun placePinSize(context: Context, fontSizeSp: Float): Dp =
    (fontSizeSp * PinToText * context.resources.configuration.fontScale).dp

/**
 * The pin's box is the text's size. **1.0 since 8 set 2026** (committente, on the
 * screenshot beside the launcher's own widget: «ours is smaller, and it does not look
 * good»), from 0.9. The drawing fills 20 of its 24 units top to bottom, so at 0.9 a
 * 16sp name got 12 dp of pin — the cap height and no more — where the reference's pin
 * stands ~13.5 dp, a cap height and a descender. At 1.0 the ink is 13.3 dp: the same
 * mark at the same size, on every widget that prints a place.
 */
private const val PinToText = 1.0f
private val PlacePinGap = 4.dp

/**
 * Whether the card prints its marker line (20 ott 2026): old data, or a position page
 * still on the place it has weather for while the reader is elsewhere. The second has its
 * own reason to be said, because the pin beside the name reads «you are here», and a
 * forecast twenty minutes old is not stale, so the age alone would print nothing.
 */
val TodayUiState.Content.marked: Boolean get() = isStale || elsewhereKm != null

/**
 * The marker line's words: the age, the move, or both, the move first because the age of
 * a place the reader has left is the lesser news. One line, as the age always was, and
 * both in their short forms: on a two-row card «You've moved · 8 hours ago» was cut at
 * «8 hou…», which drops exactly the number the line is there for.
 */
fun markerText(context: Context, content: TodayUiState.Content, now: Instant): String {
    if (content.elsewhereKm == null) return staleText(context, content.lastSync, now)
    if (!content.isStale) return context.getString(R.string.widget_elsewhere)
    return context.getString(
        R.string.widget_elsewhere_age,
        context.getString(R.string.widget_elsewhere_short),
        shortAge(context, content.lastSync, now)
    )
}

/**
 * The marker in the longest form a column of [width] holds (11 dic 2026, when the one-row
 * «At a glance» put it under the place, beside the drawing: 74 dp on two cells). The whole
 * of it where it fits, measured in the phone's face with the family's slack; else the move's
 * short word when the move is all it says, and otherwise **the age alone**, in its short
 * form: a line cut on its number has dropped what it is there for, and stale data states
 * its age before anything else it could say.
 */
fun markerTextFitting(context: Context, content: TodayUiState.Content, now: Instant, width: Dp): String {
    val whole = markerText(context, content, now)
    if (measureWidgetText(context, whole, StaleSp, medium = false) + RowFitSlack <= width) return whole
    if (content.elsewhereKm != null && !content.isStale) return context.getString(R.string.widget_elsewhere_short)
    return shortAge(context, content.lastSync, now)
}

/** «8 h fa» without the «Aggiornato», for the line that has to hold the move too. */
private fun shortAge(context: Context, lastSync: Instant, now: Instant): String {
    val age = Duration.between(lastSync, now)
    return when {
        age.toDays() >= 1 -> context.resources.getQuantityString(
            R.plurals.widget_days_ago, age.toDays().toInt(), age.toDays().toInt()
        )
        age.toHours() >= 1 -> context.resources.getQuantityString(
            R.plurals.widget_hours_ago, age.toHours().toInt(), age.toHours().toInt()
        )
        else -> context.resources.getQuantityString(
            R.plurals.widget_minutes_ago,
            age.toMinutes().coerceAtLeast(1).toInt(),
            age.toMinutes().coerceAtLeast(1).toInt()
        )
    }
}

/** The stale marker (VISION §5.9): with old data the widget says how old. */
fun staleText(context: Context, lastSync: Instant, now: Instant): String {
    val age = Duration.between(lastSync, now)
    return when {
        age.toDays() >= 1 -> context.resources.getQuantityString(
            R.plurals.freshness_days_ago, age.toDays().toInt(), age.toDays().toInt()
        )
        age.toHours() >= 1 -> context.resources.getQuantityString(
            R.plurals.freshness_hours_ago, age.toHours().toInt(), age.toHours().toInt()
        )
        else -> context.resources.getQuantityString(
            R.plurals.freshness_minutes_ago,
            age.toMinutes().coerceAtLeast(1).toInt(),
            age.toMinutes().coerceAtLeast(1).toInt()
        )
    }
}

/**
 * The hero glyph's size: it fills the height the launcher really granted, between a
 * floor and a ceiling (committente, 3 set — "as big as the Samsung one"). A fixed
 * number could only ever be right on one cell size, and a drawing fills from half to
 * four fifths of its box (the sun and the crescent of the clear sky are 31 and 35 units of
 * 64), so the box has to be generous before the glyph reads at arm's length. The floor
 * keeps a squeezed widget legible; the ceiling stops a tall grant from turning the
 * icon into a poster.
 *
 * Measured on the device's own screenshot (4th pass): the launcher grants the Now
 * widget about 101 dp of height, so 12 dp of card padding on each side left a 77 dp
 * box against the neighbouring widget's 87 dp — the reason the Now widget now keeps
 * only 6 dp above and below.
 */
/**
 * The band of empty leading a block of words carries above its capitals, so the row
 * beside it can balance the same band underneath.
 *
 * A text block is taller than the ink you can see: the system font leaves roughly a
 * quarter of an em above the capitals of "23°", while the last line's descenders (the
 * g of "Cavenago") reach the very bottom of its box. Centre such a block against an
 * icon and the ICON reads high — measured at 5 dp on the device's own screenshot (5th
 * device pass), which is exactly half that band, the half the block's own asymmetry
 * is worth. Padding the block by the band at the bottom makes it symmetric around its
 * own ink, and then plain vertical centring lands the two inks on one line.
 *
 * It follows the reader's font scale, because the band is made of text — read off a
 * Context rather than a composition local for the same reason [isNight] is: a widget
 * is recomposed by the Application on every configuration change, and there is no
 * `LocalConfiguration` on the launcher's side of the fence. What it does
 * not chase is the drawing: measured over the 28 conditions, their ink sits within 2% of
 * the centre of its box at the median, and the fog 6% low, its bars hanging under the sun
 * on purpose. That is the drawing's composition, not a defect, and a per-icon table to
 * "fix" it would be the app arguing with its own artwork.
 */
fun textInkBalance(context: Context, fontSizeSp: Float): Dp =
    textInkBalance(fontSizeSp, context.resources.configuration.fontScale)

/** The same band as pure arithmetic, so a layout budget can be pinned by a test. */
fun textInkBalance(fontSizeSp: Float, fontScale: Float): Dp =
    (fontSizeSp * LeadingAboveCaps * fontScale).dp

/** Ascender minus cap height, as a fraction of the font size. The device's own font
 * measures about 0.30 em; 0.24 is the value taken, because a last line that ends
 * without a descender gives part of the band back at the bottom. */
private const val LeadingAboveCaps = 0.24f

/**
 * The height one line of text really occupies in a Glance `Text`: the TextView keeps
 * `includeFontPadding`, so a line is the font's top-to-bottom box rather than its
 * ascent plus descent — about 1.32 em for the system font (Roboto: 2146 + 555 units
 * of 2048) — scaled by the reader's font size. Used where a layout has to reserve for
 * words it cannot measure (the Now widget's tall form) and where it counts how many
 * lines a height holds. An estimate, and named as one: the budgets that rest on it
 * keep a band of slack ([textInkBalance]) that absorbs a font whose box is a few
 * hundredths taller.
 */
fun textLineHeight(fontSizeSp: Float, fontScale: Float): Dp =
    (fontSizeSp * LineBoxEm * fontScale).dp

/**
 * [textLineHeight] the other way round: the biggest text size whose line box still fits
 * [room]. The four cards with a drawing on them size that drawing to the grant
 * ([heroIconSize]); the text widget has no drawing and sizes its NUMBER to the grant
 * instead, which is the same question asked about a figure — and it needs the same
 * arithmetic read backwards. Never negative: a budget that has run out asks for 0 sp and
 * gets it, and the caller's own floor decides what to do about that.
 */
fun textSizeForLine(room: Dp, fontScale: Float): Float =
    (room.value / (LineBoxEm * fontScale.coerceAtLeast(0.1f))).coerceAtLeast(0f)

private const val LineBoxEm = 1.32f

fun heroIconSize(
    available: Dp,
    min: Dp = HeroIconMin,
    max: Dp = HeroIconMax
): Dp = available.coerceIn(min, max)

private val HeroIconMin = 52.dp
internal val HeroIconMax = 104.dp

/** The rain figure's ink: the §2.3 INK ramp — the one selected for figures rather
 * than for marks — resolved on the ground the card really has, zero included. The
 * app strip's own rule: 0% is the quiet end of the scale, not a second color, and the
 * fill ramp never carries text (its light end is 1.3:1 on paper). */
fun rainInk(pct: Int, palette: WidgetPalette): androidx.glance.unit.ColorProvider =
    FixedColorProvider(palette.colors.rainInkAt(pct))

/**
 * The official warning's chip (Fase 11, DESIGN §8.13): `ic_warning` in the level's ink
 * and the level's word, on the level's container — the Sky card's `VerdictChip` grammar
 * at the size a home-screen card can afford. One TalkBack string for the pair, because a
 * screen reader should say «Allerta gialla», never «triangle, Allerta gialla».
 *
 * The colours come from [WidgetPalette.colors], which is the dress read against the
 * ground THIS CARD really has — not against the phone's theme. A light card under a dark
 * system theme is the trap: theme-resolved colours put a dark-mode ink on a light-mode
 * container, and the pair stops being the measured pair.
 */
@Composable
fun WarningChip(level: WarningLevel, palette: WidgetPalette, tomorrow: Boolean = false, room: Dp? = null) {
    val context = LocalContext.current
    val colors = palette.colors
    val pair = when (level) {
        WarningLevel.RED -> colors.warningRed
        WarningLevel.ORANGE -> colors.warningOrange
        else -> colors.warningYellow
    }
    // Tomorrow's level says its day (13 dic 2026), in the short form «Arancione domani» beside the
    // mark, on the level's ground: «Allerta arancione domani» was cut on every card but the
    // window's, drawn on the reference cards, and the mark says «allerta». Where the chip stands in
    // a column that measures under it ([room]: a wide row's far edge, ~133 dp on a four-by-one,
    // where «Arancione domani» takes 134 and «Allerta arancione» 129), the mark steps aside and
    // the words stay: the level and its day are what the chip is for. TalkBack hears the whole.
    val word = if (tomorrow) context.getString(tomorrowRes(level)) else context.getString(WarningText.phraseRes(level))
    val marked = !tomorrow || room == null ||
        measureWidgetText(context, word, WarningChipSp, medium = true) + WarningChipGlyph + WarningChipTextGap +
        WarningChipPadH * 2 + RowFitSlack <= room
    val spoken = if (tomorrow) {
        context.getString(com.callbackdev.chiaro.R.string.widget_warning_tomorrow, context.getString(WarningText.phraseRes(level)))
    } else {
        word
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = GlanceModifier
            .background(FixedColorProvider(pair.container))
            .cornerRadius(WarningChipCorner)
            .padding(horizontal = WarningChipPadH, vertical = WarningChipPadV)
            .semantics { contentDescription = spoken }
    ) {
        if (marked) {
            Image(
                provider = ImageProvider(ChiaroIcons.warningMarkRes()),
                contentDescription = null, // the row's own semantics say the word
                colorFilter = ColorFilter.tint(FixedColorProvider(pair.ink)),
                modifier = GlanceModifier.size(WarningChipGlyph)
            )
            Spacer(modifier = GlanceModifier.width(WarningChipTextGap))
        }
        Text(
            text = word,
            style = TextStyle(
                color = FixedColorProvider(pair.ink),
                fontSize = WarningChipSp.sp,
                fontWeight = FontWeight.Medium
            ),
            maxLines = 1
        )
    }
}

/** The level and «tomorrow» in the chip's short form (13 dic 2026): «Arancione domani». */
@androidx.annotation.StringRes
internal fun tomorrowRes(level: WarningLevel): Int = when (level) {
    WarningLevel.RED -> com.callbackdev.chiaro.R.string.widget_warning_tomorrow_red
    WarningLevel.ORANGE -> com.callbackdev.chiaro.R.string.widget_warning_tomorrow_orange
    else -> com.callbackdev.chiaro.R.string.widget_warning_tomorrow_yellow
}

/**
 * The chip with the air above it, as ONE child of whatever column it joins: the gap is
 * the wrapper's padding rather than a `Spacer`, for the reason the arc's agenda gives —
 * Glance draws at most ten children per container and drops the rest without a word, so
 * a line that costs two children costs twice what it looks like. The padding is on the
 * box and not on the chip because a chip's own padding sits INSIDE its background, and
 * a tinted gap is not a gap.
 */
@Composable
fun WarningChipRow(
    level: WarningLevel,
    palette: WidgetPalette,
    topGap: Dp = 0.dp,
    tomorrow: Boolean = false,
    room: Dp? = null
) {
    Box(modifier = GlanceModifier.padding(top = topGap)) {
        WarningChip(level, palette, tomorrow, room)
    }
}

/** The air between the mark and its word, the Sky chip's own. */
internal val WarningChipTextGap = 4.dp

/** The verdict pair, resolved at render time like every other widget color: same
 * fixed semantics as in the app — a verdict means the same thing whatever the
 * wallpaper is (DESIGN §2.3) — and ink and container resolve together, so no
 * host can ever pair one mode's chip with the other mode's word. */
fun verdictInk(
    kind: SkyVerdictKind,
    night: Boolean,
    dress: ChiaroPalette
): androidx.glance.unit.ColorProvider = FixedColorProvider(verdictColors(kind, night, dress).ink)

fun verdictContainer(
    kind: SkyVerdictKind,
    night: Boolean,
    dress: ChiaroPalette
): androidx.glance.unit.ColorProvider =
    FixedColorProvider(verdictColors(kind, night, dress).container)

private fun verdictColors(kind: SkyVerdictKind, night: Boolean, dress: ChiaroPalette) =
    dress.colors(night).let {
        when (kind) {
            SkyVerdictKind.PASS -> it.pass
            SkyVerdictKind.UNSTABLE -> it.unstable
            SkyVerdictKind.FAIL -> it.fail
            SkyVerdictKind.UNKNOWN -> it.unknown
        }
    }

/**
 * The locale a card formats in, read from the context Glance composes with rather than
 * from `Locale.getDefault()`: the same answer, but Compose 1.10's lint refuses the default
 * inside any composable (`NonObservableLocale`, 22 set 2026), and Glance has no
 * `LocalConfiguration` to take it from. A card is recomposed on every update, and a change
 * of language restarts the process, so there is nothing to observe beyond this read.
 */
@Composable
fun glanceLocale(): Locale = LocalContext.current.resources.configuration.locales[0]
