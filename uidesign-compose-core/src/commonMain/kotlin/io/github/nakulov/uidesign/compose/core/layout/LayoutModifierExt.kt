package io.github.nakulov.uidesign.compose.core.layout

import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp
import io.github.nakulov.uidesign.compose.core.size.toDp
import io.github.nakulov.uidesign.core.layout.Layout
import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutDimension
import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutSizing
import io.github.nakulov.uidesign.foundation.size.Size

/**
 * Применяет ширину и высоту из [layout].
 *
 * `Fixed` не сжимается до места в родителе. `position` не применяется: его знает только родитель.
 */
public fun Modifier.makeLayout(layout: Layout): Modifier {
    return makeWidth(layout.width)
        .makeHeight(layout.height)
}

private fun Modifier.makeWidth(width: LayoutDimension): Modifier {
    return when (val sizing = width.sizing) {
        LayoutSizing.Hug -> makeWidthBounds(width)

        // Границы раньше размера: fillMaxWidth берёт уже ограниченную ширину, иначе max не действует.
        LayoutSizing.Fill -> makeWidthBounds(width)
            .fillMaxWidth()

        is LayoutSizing.Fixed -> requiredWidth(width.toBoundedDp(sizing.value))
    }
}

private fun Modifier.makeHeight(height: LayoutDimension): Modifier {
    return when (val sizing = height.sizing) {
        LayoutSizing.Hug -> makeHeightBounds(height)

        // Границы раньше размера — как в makeWidth.
        LayoutSizing.Fill -> makeHeightBounds(height)
            .fillMaxHeight()

        is LayoutSizing.Fixed -> requiredHeight(height.toBoundedDp(sizing.value))
    }
}

private fun Modifier.makeWidthBounds(width: LayoutDimension): Modifier {
    return widthIn(min = width.toMinDp(), max = width.toMaxDp())
}

private fun Modifier.makeHeightBounds(height: LayoutDimension): Modifier {
    return heightIn(min = height.toMinDp(), max = height.toMaxDp())
}

private fun LayoutDimension.toMinDp(): Dp {
    return min?.toDp() ?: 0.dp
}

private fun LayoutDimension.toMaxDp(): Dp {
    return max?.toDp() ?: Dp.Infinity
}

// Fixed должен соблюдать min и max, а requiredWidth и requiredHeight ставят размер как есть: Fixed(200) при max = 64
// остался бы 200.
private fun LayoutDimension.toBoundedDp(size: Size): Dp {
    return size.toDp()
        .coerceIn(toMinDp(), toMaxDp())
}
