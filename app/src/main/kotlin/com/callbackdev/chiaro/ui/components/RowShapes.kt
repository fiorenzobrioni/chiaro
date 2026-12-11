package com.callbackdev.chiaro.ui.components

import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.RectangleShape

/**
 * A list row's corners: square (11 dic 2026). Material 3 1.5 rounds a list item's container by
 * the theme's extra-small corner, 4dp, where it was a rectangle. The rows of this app are
 * bands as wide as what holds them, one against the next: rounded, the ground behind showed
 * in a notch at each end of every seam, and under a saved place the red that waits behind a
 * swipe showed at the row's four corners (drawn that day, before and after).
 */
@Composable
fun rowShapes(): ListItemShapes = ListItemDefaults.shapes(shape = RectangleShape)
