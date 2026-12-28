package io.github.nakulov.uidesign.compose.core.indicator

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.roundToIntSize
import androidx.compose.ui.unit.toOffset
import androidx.compose.ui.unit.toSize

// Запас в пикселях больше любого экрана: слой не должен обрезать тень и содержимое, которые выступают за компонент.
private const val SURROUNDING_SPACE = 10_000f

// Всё вокруг компонента, кроме вырезов. contentShape — форма самого компонента: она остаётся, даже если лежит в вырезе.
internal class SurroundingShape(
    private val contentShape: Shape?,
    private val cutoutsFunction: (IntSize, Density) -> List<IndicatorCutout>,
) : Shape {

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val holes = Path()
        cutoutsFunction(size.roundToIntSize(), density).forEach { cutout ->
            val cutoutSize = cutout.size
            val outline = cutout.shape
                .createOutline(
                    cutoutSize.toSize(),
                    layoutDirection,
                    density,
                )
            val offset = cutout.offset
            holes.addPath(outline.toPath(), offset.toOffset())
        }
        val content = contentShape?.createOutline(
            size,
            layoutDirection,
            density,
        )
        val gaps = content?.let { outline -> holes - outline.toPath() } ?: holes
        val bounds = Rect(Offset.Zero, size)
        val surrounding = Outline.Rectangle(bounds.inflate(SURROUNDING_SPACE))
        return Outline.Generic(surrounding.toPath() - gaps)
    }
}

private fun Outline.toPath(): Path {
    val path = Path()
    path.addOutline(outline = this)
    return path
}
