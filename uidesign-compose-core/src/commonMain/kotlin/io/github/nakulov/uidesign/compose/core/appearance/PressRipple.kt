package io.github.nakulov.uidesign.compose.core.appearance

import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.node.DelegatableNode

internal data class PressRipple(
    private val color: Color,
    private val shape: Shape,
) : IndicationNodeFactory {

    override fun create(interactionSource: InteractionSource): DelegatableNode {
        return PressRippleNode(
            interactionSource,
            color,
            shape,
        )
    }
}
