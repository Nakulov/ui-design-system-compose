package io.github.nakulov.uidesign.compose.core.elevation

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import io.github.nakulov.uidesign.foundation.elevation.definitions.ElevationStyle
import kotlin.math.round
import kotlin.math.sqrt

// Spread не передаётся: его рисует SpreadShape, иначе тень увеличилась бы дважды.
internal fun ElevationStyle.toShadow(color: Color, density: Density): Shadow {
    return Shadow(
        radius = getShadowRadius(density),
        color = color,
        offset = DpOffset(x = offsetX.dp, y = offsetY.dp),
    )
}

internal fun ElevationStyle.isVisible(
    color: Color,
    size: Size,
    density: Density,
): Boolean {
    // Отрицательный spread может быть больше компонента: Compose на тени без размера падает.
    val shadowSize = getShadowSize(size, density)
    return color.alpha > 0f && shadowSize.width > 0f && shadowSize.height > 0f
}

internal fun ElevationStyle.getShadowSize(size: Size, density: Density): Size {
    val growth = spread * density.density * 2
    return Size(width = size.width + growth, height = size.height + growth)
}

private fun ElevationStyle.getShadowRadius(density: Density): Dp {
    // Сила размытия в px: в Figma — blur / 2, в Compose — radius / √3 + 0,5. Отсюда radius = √3 / 2 × (blur − 1).
    val blurPx = blur * density.density
    val radiusPx = (blurPx - 1).coerceAtLeast(minimumValue = 0f) * sqrt(x = 3f) / 2
    // При дробном радиусе Compose сдвигает тень почти на 1 px.
    return (round(radiusPx) / density.density).dp
}
