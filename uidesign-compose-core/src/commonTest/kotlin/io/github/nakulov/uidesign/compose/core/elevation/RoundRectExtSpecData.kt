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

fun makeDifferentCornersRoundRect(): RoundRect {
    return RoundRect(
        rect = Rect(Offset.Zero, Size(width = 100f, height = 100f)),
        topLeft = CornerRadius(x = 5f),
        topRight = CornerRadius(x = 10f),
        bottomRight = CornerRadius(x = 15f),
        bottomLeft = CornerRadius(x = 20f),
    )
}

fun makeGrownDifferentCornersRoundRect(): RoundRect {
    return RoundRect(
        rect = Rect(Offset.Zero, Size(width = 160f, height = 160f)),
        topLeft = CornerRadius(x = 35f),
        topRight = CornerRadius(x = 40f),
        bottomRight = CornerRadius(x = 45f),
        bottomLeft = CornerRadius(x = 50f),
    )
}
