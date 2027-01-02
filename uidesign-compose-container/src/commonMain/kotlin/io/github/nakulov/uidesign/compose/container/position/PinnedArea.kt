package io.github.nakulov.uidesign.compose.container.position

import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import io.github.nakulov.uidesign.compose.core.layout.toFixedPx
import io.github.nakulov.uidesign.compose.core.layout.toPxBounds
import io.github.nakulov.uidesign.core.layout.Layout
import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutDimension
import io.github.nakulov.uidesign.core.layout.definitions.position.LayoutPosition

// Ноль — начало содержимого, после внутреннего отступа контейнера, поэтому край контейнера — в точке минус отступ.
// Содержимое 100, отступ 10: область от содержимого — 0..100, от края — -10..110. От края ребёнок встаёт в угол
// контейнера, будто внутреннего отступа нет.
// Горизонталь отсчитывается от начальной стороны: при письме справа налево — от правой.
internal class PinnedArea(
    private val horizontal: IntRange,
    private val vertical: IntRange,
    private val density: Density,
) {

    fun getConstraints(layout: Layout, pinned: LayoutPosition.Pinned): Constraints {
        val horizontalPin = pinned.horizontal
            .toAxisPin(density)
        val verticalPin = pinned.vertical
            .toAxisPin(density)
        val width = getSizeRange(
            layout.width,
            horizontalPin,
            horizontal,
        )
        val height = getSizeRange(
            layout.height,
            verticalPin,
            vertical,
        )
        return Constraints(
            minWidth = width.first,
            maxWidth = width.last,
            minHeight = height.first,
            maxHeight = height.last,
        )
    }

    // Место не ограничено областью: при отрицательном смещении ребёнок выходит за неё. Обрезает его только clip
    // контейнера, если он включён.
    fun getOffset(pinned: LayoutPosition.Pinned, size: IntSize): IntOffset {
        return IntOffset(
            x = pinned.horizontal
                .toAxisPin(density)
                .getOffset(horizontal, size.width),
            y = pinned.vertical
                .toAxisPin(density)
                .getOffset(vertical, size.height),
        )
    }

    private fun getSizeRange(
        dimension: LayoutDimension,
        pin: AxisPin,
        area: IntRange,
    ): IntRange {
        // Fixed местом не ограничен: иначе он сжался бы до размера контейнера.
        if (dimension.toFixedPx(density) != null) return 0..Constraints.Infinity
        val bounds = dimension.toPxBounds(density)
        // min больше области — ребёнок выходит за её край, как и в потоке.
        if (pin !is AxisPin.Stretch) return 0..maxOf(area.last - area.first, bounds.first)
        val size = pin.getSize(area)
            .coerceIn(bounds)
        return size..size
    }
}
