package io.github.nakulov.uidesign.compose.core.event

import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.material3.ripple.RippleNodeConfiguration
import androidx.compose.material3.ripple.RippleNodeConfiguration.DragConfiguration
import androidx.compose.material3.ripple.RippleNodeConfiguration.FocusConfiguration
import androidx.compose.material3.ripple.RippleNodeConfiguration.HoverConfiguration
import androidx.compose.material3.ripple.RippleNodeConfiguration.PressConfiguration
import androidx.compose.material3.ripple.createRippleModifierNode
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.unit.Dp
import io.github.nakulov.uidesign.compose.core.theme.ComponentRipple

// Рипл приходит функцией: библиотека следит за состоянием, которое та читает, и меняет цвет, не обрывая волну.
internal data class RippleIndication(
    private val rippleSupplier: () -> ComponentRipple,
) : IndicationNodeFactory {

    override fun create(interactionSource: InteractionSource): DelegatableNode {
        return createRippleModifierNode(interactionSource) { rippleSupplier().toConfiguration() }
    }
}

private fun ComponentRipple.toConfiguration(): RippleNodeConfiguration {
    return RippleNodeConfiguration(
        isBounded = true,
        radius = Dp.Unspecified,
        color = { color },
        pressConfiguration = pressAlpha?.let { alpha -> PressConfiguration.Opacity(alpha) } ?: PressConfiguration.None,
        focusConfiguration = FocusConfiguration.None,
        hoverConfiguration = hoverAlpha?.let { alpha -> HoverConfiguration.Opacity(alpha) } ?: HoverConfiguration.None,
        dragConfiguration = DragConfiguration.None,
    )
}
