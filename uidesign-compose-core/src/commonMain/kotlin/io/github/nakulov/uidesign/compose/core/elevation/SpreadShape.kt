package io.github.nakulov.uidesign.compose.core.elevation

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection

// Spread из Compose не подходит: он не меняет радиус углов. Поэтому форма сама строит контур увеличенной тени:
// на входе — размер тени, контур берётся по размеру компонента и увеличивается на spread.
internal data class SpreadShape(
    private val shape: Shape,
    private val spread: Dp,
) : Shape {

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val spreadPx = spread.value * density.density
        val growth = spreadPx * 2
        val componentSize = Size(width = size.width - growth, height = size.height - growth)
        val outline = shape.createOutline(
            componentSize,
            layoutDirection,
            density,
        )
        return when (outline) {
            is Outline.Rectangle -> {
                val rect = outline.rect
                Outline.Rectangle(rect.copy(right = rect.right + growth, bottom = rect.bottom + growth))
            }

            is Outline.Rounded -> {
                val roundRect = outline.roundRect
                    .toSpread(spreadPx)
                Outline.Rounded(roundRect)
            }

            is Outline.Generic -> {
                val path = outline.path
                    .toStretched(from = componentSize, to = size)
                Outline.Generic(path)
            }
        }
    }
}
