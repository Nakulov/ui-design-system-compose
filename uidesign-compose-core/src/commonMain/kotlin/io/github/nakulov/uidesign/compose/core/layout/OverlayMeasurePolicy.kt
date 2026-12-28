package io.github.nakulov.uidesign.compose.core.layout

import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.constrain
import io.github.nakulov.uidesign.core.layout.LayoutDimension

internal data class OverlayMeasurePolicy(
    private val alignment: Alignment,
) : MeasurePolicy {

    override fun MeasureScope.measure(measurables: List<Measurable>, constraints: Constraints): MeasureResult {
        val placeables = measureChildren(measurables, constraints)
        val size = constraints.constrain(getMaxSize(placeables.values))
        return layout(size.width, size.height) {
            // Порядок детей — порядок слоёв, а не порядок измерения.
            measurables.forEach { child ->
                val placeable = placeables.getValue(child)
                val offset = alignment.align(
                    size = IntSize(placeable.width, placeable.height),
                    space = size,
                    layoutDirection = layoutDirection,
                )
                placeable.place(offset)
            }
        }
    }
}

private fun Density.measureChildren(
    measurables: List<Measurable>,
    constraints: Constraints,
): Map<Measurable, Placeable> {
    val widths = mutableListOf<Int>()
    val heights = mutableListOf<Int>()
    // Сначала дети без fill: по их размеру растягиваются остальные.
    return measurables.sortedBy { child -> child.getFillAxisCount() }
        .associateWith { child ->
            val width = child.childLayout
                ?.width
            val height = child.childLayout
                ?.height
            val childConstraints = makeConstraints(
                width = getChildBounds(
                    width,
                    constraints.widthBounds,
                    widths,
                ),
                height = getChildBounds(
                    height,
                    constraints.heightBounds,
                    heights,
                ),
            )
            val placeable = child.measure(childConstraints)
            if (!width.isFill) widths += placeable.width
            if (!height.isFill) heights += placeable.height
            placeable
        }
}

private fun Density.getChildBounds(
    dimension: LayoutDimension?,
    parent: AxisBounds,
    siblingSizes: List<Int>,
): AxisBounds {
    // min родителя ребёнку не передаётся: иначе ребёнок меньше min прижался бы к началу, а не встал по выравниванию.
    val contentBounds = parent.copy(min = 0)
    if (dimension == null || !dimension.isFill) return contentBounds
    val size = getFillSize(
        dimension,
        parent,
        siblingSizes,
    )
    return size?.let { value -> makeExactBounds(value) } ?: contentBounds
}

private fun Measurable.getFillAxisCount(): Int {
    val layout = childLayout
    return listOf(layout?.width, layout?.height).count { dimension -> dimension.isFill }
}

private fun getMaxSize(placeables: Collection<Placeable>): IntSize {
    val width = placeables.maxOfOrNull { child -> child.width }
    val height = placeables.maxOfOrNull { child -> child.height }
    return IntSize(width ?: 0, height ?: 0)
}
