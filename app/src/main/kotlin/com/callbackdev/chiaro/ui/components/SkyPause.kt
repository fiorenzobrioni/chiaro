package com.callbackdev.chiaro.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * The page is moving, so the drawn sky holds still (DESIGN.md §7.1, 9 set 2026).
 *
 * Provided true by whatever is scrolling (Today's list, the Sky's, the pager between places)
 * for as long as the scroll is in progress: a sky redrawn at every frame under a list that is
 * moving takes the frames the scroll needs (§3.5). Default false.
 *
 * Only the sky reads it: Today's canvas and the Sky's stage. It was born for the weather icons
 * (9 set 2026), which moved until 11 Dec 2026 and are still drawings since; the sky has read
 * it since it became a shader (15 ott 2026), and it is the sky's alone now.
 */
val LocalMotionPaused = staticCompositionLocalOf { false }

/**
 * Whatever is scrolling anywhere on a page (committente, 15 ott 2026). [LocalMotionPaused]
 * flows down, so a strip scrolling sideways inside the page cannot tell the sky above it. A
 * nested scroller reports its scroll here ([ReportScrolling]) and the page that owns this
 * holds its sky still while any of them moves.
 */
@Stable
class PageScrolls {
    private var moving by mutableIntStateOf(0)

    /** True while at least one scroller on the page is moving. */
    val any: Boolean get() = moving > 0

    internal fun start() { moving++ }
    internal fun stop() { moving = (moving - 1).coerceAtLeast(0) }
}

/** The page's [PageScrolls], or null outside a page that listens (a preview, the guide). */
val LocalPageScrolls = staticCompositionLocalOf<PageScrolls?> { null }

/** Tells the page a scroller of it is moving, for as long as [scrolling] holds. */
@Composable
fun ReportScrolling(scrolling: Boolean) {
    val page = LocalPageScrolls.current ?: return
    DisposableEffect(scrolling, page) {
        if (scrolling) {
            page.start()
            onDispose { page.stop() }
        } else {
            onDispose { }
        }
    }
}
