package io.github.nakulov.uidesign.compose.core.elevation

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size

fun makeCardRoundRect(size: Size, radius: Float): RoundRect {
    return RoundRect(rect = Rect(Offset.Zero, size), cornerRadius = CornerRadius(radius))
}

fun makeTopRoundedRoundRect(size: Size, topRadius: Float): RoundRect {
    return RoundRect(
        rect = Rect(Offset.Zero, size),
        topLeft = CornerRadius(topRadius),
        topRight = CornerRadius(topRadius),
    )
}
