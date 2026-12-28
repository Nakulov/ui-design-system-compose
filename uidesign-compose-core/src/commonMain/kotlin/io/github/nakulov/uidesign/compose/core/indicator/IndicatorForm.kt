package io.github.nakulov.uidesign.compose.core.indicator

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.round
import io.github.nakulov.uidesign.compose.core.appearance.getDefaultPlain
import io.github.nakulov.uidesign.core.component.ComponentIndicator
import io.github.nakulov.uidesign.core.component.ComponentIndicatorAnchor
import kotlin.math.sqrt

// Середина дуги отстоит от обеих сторон угла на r · (1 − 1/√2).
private val ARC_MIDDLE = 1 - 1 / sqrt(x = 2f)

// Центр индикатора — в вершине прямого угла или в середине дуги скруглённого. Радиус — в пикселях.
internal fun ComponentIndicatorAnchor.getPoint(
    carrier: IntSize,
    cornerRadius: Float,
    layoutDirection: LayoutDirection,
): Offset {
    val inset = cornerRadius.coerceAtMost(minOf(carrier.width, carrier.height) / 2f) * ARC_MIDDLE
    val isStart = this == ComponentIndicatorAnchor.TopStart || this == ComponentIndicatorAnchor.BottomStart
    val isTop = this == ComponentIndicatorAnchor.TopStart || this == ComponentIndicatorAnchor.TopEnd
    val isLeft = isStart == (layoutDirection == LayoutDirection.Ltr)
    return Offset(
        x = if (isLeft) inset else carrier.width - inset,
        y = if (isTop) inset else carrier.height - inset,
    )
}

internal fun Offset.toTopLeft(size: IntSize): IntOffset {
    val half = Offset(size.width / 2f, size.height / 2f)
    return (this - half).round()
}

// Форма индикатора, расширенная на зазор. Прямые углы остаются прямыми.
internal fun ComponentIndicator.getCutoutShape(): Shape {
    val appearance = content.appearance
        .getDefaultPlain()
    val radius = appearance.cornerRadius
        ?.value ?: 0
    val space = gap?.value ?: 0
    return if (radius == 0) {
        RectangleShape
    } else {
        RoundedCornerShape((radius + space).dp)
    }
}
