package com.callbackdev.chiaro.ui.icons

import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource

/**
 * A weather condition as **data**, not as a drawing: the code and the hour of day, so
 * [ConditionIcon] chooses the drawing at the point of drawing, where the ground it will sit
 * on is in scope.
 */
@Immutable
data class ConditionGlyph(
    val wmoCode: Int,
    val night: Boolean = false,
    /** A day of the week that is mostly open: its rain, its snow and its storm have the sun behind them (26 dic 2026). */
    val open: Boolean = false
)

/**
 * The weather, drawn: Chiaro's own drawing for the code, for the ground of the applied theme.
 * It carries its own colours and takes no tint.
 */
@Composable
fun ConditionIcon(glyph: ConditionGlyph, modifier: Modifier = Modifier) {
    // The ground the icon is about to sit on: the APPLIED theme's surface, read off the
    // scheme itself, the same question `ChiaroIcons` asks for every other drawing.
    val darkGround = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    Icon(
        imageVector = ImageVector.vectorResource(
            ChiaroIcons.conditionRes(glyph.wmoCode, glyph.night, darkGround, glyph.open)
        ),
        contentDescription = null, // the row it sits in speaks once, via its semantics
        tint = Color.Unspecified, // the drawings carry their own measured colours
        modifier = modifier
    )
}
