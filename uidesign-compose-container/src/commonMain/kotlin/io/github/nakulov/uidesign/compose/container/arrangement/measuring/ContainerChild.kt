package io.github.nakulov.uidesign.compose.container.arrangement.measuring

import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import io.github.nakulov.uidesign.compose.core.layout.hug
import io.github.nakulov.uidesign.compose.core.layout.toFixedPx
import io.github.nakulov.uidesign.compose.core.layout.toPxBounds
import io.github.nakulov.uidesign.core.layout.Layout
import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutDimension
import io.github.nakulov.uidesign.core.layout.definitions.position.LayoutPosition

internal class ContainerChild(
    private val measurable: Measurable,
    val density: Density,
) {

    // Компонент не применил modifier, который получил от контейнера, — стоит в потоке по содержимому.
    val layout: Layout = measurable.layoutId as? Layout ?: Layout.hug

    val isPinned: Boolean
        get() = layout.position is LayoutPosition.Pinned

    val minWidth: Int
        get() = getMinSize(layout.width)

    val minHeight: Int
        get() = getMinSize(layout.height)

    val width: Int
        get() = placeable.width

    val height: Int
        get() = placeable.height

    // Ребёнок без текста встаёт на линию нижним краем.
    val baseline: Int
        get() = findTextBaseline() ?: placeable.height

    val placeable: Placeable
        get() = measured

    var offset: IntOffset = IntOffset.Zero

    private lateinit var measured: Placeable

    // Базовая линия ребёнка от верха контейнера; null — текста нет.
    fun findTextLine(): Int? {
        val textBaseline = findTextBaseline() ?: return null
        return offset.y + textBaseline
    }

    // Второй раз измерить ребёнка Compose не даёт, а спросить ширину до измерения можно. Ленивые списки и
    // BoxWithConstraints без заданной ширины на такой вопрос отвечают ошибкой.
    fun getContentWidth(): Int {
        return measurable.maxIntrinsicWidth(Constraints.Infinity)
    }

    fun measure(constraints: Constraints) {
        measured = measurable.measure(constraints)
    }

    fun measure(maxWidth: Int, maxHeight: Int) {
        val constraints = Constraints(
            maxWidth = getMaxSize(layout.width, maxWidth),
            maxHeight = getMaxSize(layout.height, maxHeight),
        )
        measure(constraints)
    }

    private fun findTextBaseline(): Int? {
        return placeable[FirstBaseline].takeIf { line -> line != AlignmentLine.Unspecified }
    }

    private fun getMaxSize(dimension: LayoutDimension, space: Int): Int {
        return if (dimension.toFixedPx(density) == null) {
            // Места меньше min — ребёнок выходит за край: сжать его значило бы нарушить модель.
            maxOf(space, getMinSize(dimension))
        } else {
            Constraints.Infinity
        }
    }

    private fun getMinSize(dimension: LayoutDimension): Int {
        val bounds = dimension.toPxBounds(density)
        return bounds.first
    }
}
