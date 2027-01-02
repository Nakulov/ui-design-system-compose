package io.github.nakulov.uidesign.compose.core.elevation

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect

internal fun RoundRect.toSpread(spread: Float): RoundRect {
    return copy(
        right = right + spread * 2,
        bottom = bottom + spread * 2,
        topLeftCornerRadius = topLeftCornerRadius.toSpread(spread),
        topRightCornerRadius = topRightCornerRadius.toSpread(spread),
        bottomRightCornerRadius = bottomRightCornerRadius.toSpread(spread),
        bottomLeftCornerRadius = bottomLeftCornerRadius.toSpread(spread),
    )
}

private fun CornerRadius.toSpread(spread: Float): CornerRadius {
    // Прямой угол остаётся прямым, как в Figma.
    if (x == 0f || y == 0f) return this
    return CornerRadius(
        x = (x + spread).coerceAtLeast(minimumValue = 0f),
        y = (y + spread).coerceAtLeast(minimumValue = 0f),
    )
}
