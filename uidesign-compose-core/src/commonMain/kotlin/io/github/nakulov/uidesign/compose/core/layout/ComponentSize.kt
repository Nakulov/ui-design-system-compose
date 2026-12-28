package io.github.nakulov.uidesign.compose.core.layout

import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import io.github.nakulov.uidesign.core.layout.Layout

/**
 * Размер компонента по его `layout`. Компонент больше места в родителе выступает за конец строки и вниз, а не в обе
 * стороны.
 */
public fun Modifier.withComponentSize(layout: Layout): Modifier = layout { measurable, constraints ->
    val width = getOwnBounds(layout.width, constraints.widthBounds)
    val height = getOwnBounds(layout.height, constraints.heightBounds)
    val placeable = measurable.measure(makeConstraints(width, height))
    layout(constraints.constrainWidth(placeable.width), constraints.constrainHeight(placeable.height)) {
        placeable.placeRelative(x = 0, y = 0)
    }
}

internal fun Modifier.withScreenFill(layout: Layout): Modifier = layout { measurable, constraints ->
    val width = getScreenBounds(layout.width, constraints.widthBounds)
    val height = getScreenBounds(layout.height, constraints.heightBounds)
    val placeable = measurable.measure(makeConstraints(width, height))
    // min больше места: узел больше ограничений Compose поставил бы по центру, и начало содержимого ушло бы за край.
    layout(constraints.constrainWidth(placeable.width), constraints.constrainHeight(placeable.height)) {
        placeable.placeRelative(x = 0, y = 0)
    }
}

internal val Constraints.widthBounds: AxisBounds
    get() = AxisBounds(min = minWidth, max = maxWidth)

internal val Constraints.heightBounds: AxisBounds
    get() = AxisBounds(min = minHeight, max = maxHeight)

internal fun makeConstraints(width: AxisBounds, height: AxisBounds): Constraints {
    return Constraints(
        minWidth = width.min,
        maxWidth = width.max,
        minHeight = height.min,
        maxHeight = height.max,
    )
}
