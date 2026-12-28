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
import io.github.nakulov.uidesign.core.layout.LayoutSizing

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
                    layoutDirection,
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
    val layouts = measurables.map { child -> child.childLayout }
    val widths = getFixedSizes(layouts.map { layout -> layout?.width }, constraints.widthBounds).toMutableList()
    val heights = getFixedSizes(layouts.map { layout -> layout?.height }, constraints.heightBounds).toMutableList()
    // Сначала дети без fill: по их размеру растягиваются остальные. Дальше — fill по одной оси: ребёнок с hug по другой
    // раньше ребёнка с fixed, потому что fixed соседи уже знают, а размер hug — только после измерения.
    val order = compareBy<Measurable>({ child -> child.getFillAxisCount() }, { child -> child.getFixedAxisCount() })
    return measurables.sortedWith(order)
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

// Размер fixed известен из модели ещё до измерения.
private fun Density.getFixedSizes(dimensions: List<LayoutDimension?>, parent: AxisBounds): List<Int> {
    return dimensions.filterNotNull()
        .filter { dimension -> dimension.isFixed }
        .map { dimension -> getOwnBounds(dimension, parent).max }
}

private fun Measurable.getFillAxisCount(): Int {
    val layout = childLayout
    return listOf(layout?.width, layout?.height).count { dimension -> dimension.isFill }
}

private fun Measurable.getFixedAxisCount(): Int {
    val layout = childLayout
    return listOf(layout?.width, layout?.height).count { dimension -> dimension.isFixed }
}

private val LayoutDimension?.isFixed: Boolean
    get() = this?.sizing is LayoutSizing.Fixed

private fun getMaxSize(placeables: Collection<Placeable>): IntSize {
    val width = placeables.maxOfOrNull { child -> child.width }
    val height = placeables.maxOfOrNull { child -> child.height }
    return IntSize(width ?: 0, height ?: 0)
}
