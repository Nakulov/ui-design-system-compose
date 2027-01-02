package io.github.nakulov.uidesign.compose.core.elevation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.dp
import io.github.nakulov.uidesign.compose.core.color.toColor
import io.github.nakulov.uidesign.foundation.elevation.Elevation

/**
 * Рисует тень [elevation] под компонентом, только снаружи его формы: сквозь прозрачный фон тень не видна.
 *
 * Вызывается до фона и до `clip`: тень выходит за границы компонента, `clip` её обрежет.
 *
 * [shape] — форма компонента, та же, что у его фона: иначе углы тени и фона не совпадут. Радиус углов тени меняется
 * вместе со `spread`, прямые углы остаются прямыми.
 */
@Composable
public fun Modifier.makeShadow(elevation: Elevation, shape: Shape): Modifier {
    val style = elevation.value
    val color = style.color.toColor()
    // Painter рисует только со своим получателем: draw — расширение DrawScope внутри Painter.
    val drawConsumer: Painter.(DrawScope, Size) -> Unit = { scope, shadowSize -> scope.draw(shadowSize) }
    return drawWithCache {
        val isVisible = style.isVisible(
            color,
            size,
            density = this,
        )
        val spread = style.spread.dp
        val shadowSize = style.getShadowSize(size, density = this)
        val painter = obtainShadowContext().createDropShadowPainter(
            shape = SpreadShape(shape = shape, spread = spread),
            shadow = style.toShadow(color, density = this),
        )
        val outline = shape.createOutline(
            size,
            layoutDirection,
            density = this,
        )
        val path = Path()
        path.addOutline(outline)
        onDrawBehind {
            if (isVisible) {
                clipPath(path, clipOp = ClipOp.Difference) {
                    translate(left = -spread.toPx(), top = -spread.toPx()) {
                        painter.drawConsumer(this, shadowSize)
                    }
                }
            }
        }
    }
}
