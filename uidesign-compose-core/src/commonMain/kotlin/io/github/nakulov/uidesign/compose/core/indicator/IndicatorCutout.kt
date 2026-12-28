package io.github.nakulov.uidesign.compose.core.indicator

import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize

// Вырез под индикатор. Начало координат — угол содержимого или носителя: его выбирает функция, создающая вырез.
internal data class IndicatorCutout(
    val offset: IntOffset,
    val size: IntSize,
    val shape: Shape,
)

// Индикатор стоит по центру своего выреза.
internal fun IndicatorCutout.getContentOffset(content: IntSize): IntOffset {
    return offset + IntOffset((size.width - content.width) / 2, (size.height - content.height) / 2)
}
