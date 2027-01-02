package io.github.nakulov.uidesign.compose.core.appearance

import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.material.ripple.RippleAlpha
import androidx.compose.material.ripple.createRippleModifierNode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.node.DelegatingNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.unit.Dp

internal class PressRippleNode(
    interactionSource: InteractionSource,
    color: Color,
    private val shape: Shape,
) : DelegatingNode(),
    DrawModifierNode {

    // Узел ripple сам обрезает волну только по прямоугольнику, поэтому рисуем его вручную. Тип DrawModifierNode
    // библиотека не обещает: при обновлении Compose это проверяет PressRippleSpec.
    private val rippleNode = delegate(
        createRippleModifierNode(
            interactionSource = interactionSource,
            bounded = true,
            radius = Dp.Unspecified,
            color = { color },
            rippleAlpha = {
                RippleAlpha(
                    draggedAlpha = 0f,
                    focusedAlpha = 0f,
                    hoveredAlpha = 0f,
                    pressedAlpha = color.alpha,
                )
            },
        ),
    ) as DrawModifierNode

    override fun ContentDrawScope.draw() {
        drawContent()
        val outline = shape.createOutline(
            size,
            layoutDirection,
            density = this,
        )
        val path = Path()
        path.addOutline(outline)
        val rippleScope = ContentlessDrawScope(this)
        clipPath(path) {
            rippleNode.drawTo(rippleScope)
        }
    }
}

// DrawModifierNode рисует только со своим получателем: draw — расширение ContentDrawScope внутри узла.
private fun DrawModifierNode.drawTo(scope: ContentDrawScope) {
    scope.draw()
}
