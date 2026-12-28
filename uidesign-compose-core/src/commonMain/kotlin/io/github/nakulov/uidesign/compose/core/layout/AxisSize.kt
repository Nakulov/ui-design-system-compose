package io.github.nakulov.uidesign.compose.core.layout

import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import io.github.nakulov.uidesign.core.layout.LayoutDimension
import io.github.nakulov.uidesign.core.layout.LayoutSizing
import io.github.nakulov.uidesign.foundation.size.Size

/**
 * Размер, который родитель назначает ребёнку с `fill` по оси: всё место, если размер родителя задан точно, иначе размер
 * самого большого соседа без `fill`. Таких соседей нет — `null`: ребёнок измеряется по содержимому.
 */
public fun Density.getFillSize(
    dimension: LayoutDimension,
    parent: AxisBounds,
    siblingSizes: List<Int>,
): Int? {
    val limits = getLimits(dimension)
    val size = if (parent.isExact) parent.max else siblingSizes.maxOrNull()
    return size?.coerceIn(parent.min, parent.max)
        ?.coerceIn(limits.min, limits.max)
}

// fill без точных границ ведёт себя как hug: его размер назначает только родитель, иначе родитель hug растянулся бы на
// всё место.
internal fun Density.getOwnBounds(dimension: LayoutDimension, parent: AxisBounds): AxisBounds {
    val limits = getLimits(dimension)
    val sizing = dimension.sizing
    return when {
        sizing is LayoutSizing.Fixed -> makeExactBounds(toPx(sizing.value).coerceIn(limits.min, limits.max))
        sizing is LayoutSizing.Fill && parent.isExact -> parent
        else -> limits.copy(max = minOf(limits.max, parent.max).coerceAtLeast(limits.min))
    }
}

// У корня экрана нет родителя-компонента, который назначил бы размер fill. Ось без границы, например высота внутри
// прокрутки, остаётся по содержимому.
internal fun Density.getScreenBounds(dimension: LayoutDimension, screen: AxisBounds): AxisBounds {
    if (!dimension.isFill || screen.max == Constraints.Infinity) return screen
    val size = getFillSize(
        dimension,
        parent = makeExactBounds(screen.max),
        siblingSizes = emptyList(),
    )
    return makeExactBounds(size ?: screen.max)
}

internal fun makeExactBounds(size: Int): AxisBounds = AxisBounds(min = size, max = size)

internal val LayoutDimension?.isFill: Boolean
    get() = this?.sizing == LayoutSizing.Fill

private fun Density.getLimits(dimension: LayoutDimension): AxisBounds {
    val min = dimension.min
        ?.let { size -> toPx(size) }
    val max = dimension.max
        ?.let { size -> toPx(size) }
    return AxisBounds(min = min ?: 0, max = max ?: Constraints.Infinity)
}

private fun Density.toPx(size: Size): Int {
    val value = size.value
    return value.dp
        .roundToPx()
}
