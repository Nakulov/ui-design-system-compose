package io.github.nakulov.uidesign.compose.core.layout

import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp
import io.github.nakulov.uidesign.compose.core.size.toDp
import io.github.nakulov.uidesign.compose.core.size.toPx
import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutDimension
import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutSizing
import io.github.nakulov.uidesign.foundation.size.Size

/** Занимает ли компонент по этой оси всё место, которое ему даёт родитель. */
public fun LayoutDimension.isFill(): Boolean {
    return sizing == LayoutSizing.Fill
}

/** Границы размера `min` и `max` в пикселях; `max` не задан — `Constraints.Infinity`. */
public fun LayoutDimension.toPxBounds(density: Density): IntRange {
    val minPx = min?.toPx(density) ?: 0
    val maxPx = max?.toPx(density) ?: Constraints.Infinity
    return minPx..maxPx
}

/**
 * Размер `Fixed` в пикселях с учётом `min` и `max`; `null` — размер не задан.
 *
 * Ребёнку с таким размером родитель место не ограничивает: иначе `makeLayout` сообщит родителю сжатый размер, а
 * содержимое выйдет за край поровну в обе стороны.
 */
public fun LayoutDimension.toFixedPx(density: Density): Int? {
    val fixed = sizing as? LayoutSizing.Fixed ?: return null
    val size = fixed.value
    return size.toPx(density)
        .coerceIn(toPxBounds(density))
}

internal fun LayoutDimension.toMinDp(): Dp {
    return min?.toDp() ?: 0.dp
}

internal fun LayoutDimension.toMaxDp(): Dp {
    return max?.toDp() ?: Dp.Infinity
}

// Fixed должен соблюдать min и max, а requiredWidth и requiredHeight ставят размер как есть: Fixed(200) при max = 64
// остался бы 200.
internal fun LayoutDimension.toBoundedDp(size: Size): Dp {
    return size.toDp()
        .coerceIn(toMinDp(), toMaxDp())
}
