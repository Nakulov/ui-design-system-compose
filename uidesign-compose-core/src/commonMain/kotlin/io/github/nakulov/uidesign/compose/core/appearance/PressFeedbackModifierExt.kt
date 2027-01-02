package io.github.nakulov.uidesign.compose.core.appearance

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import io.github.nakulov.uidesign.compose.core.color.toColor
import io.github.nakulov.uidesign.compose.core.corners.toShape
import io.github.nakulov.uidesign.core.appearance.definitions.plain.AppearanceFill

@Composable
internal fun Modifier.makePressFeedback(feedback: PressFeedback, interactionSource: InteractionSource): Modifier {
    return when (feedback) {
        is PressFeedback.None -> this

        is PressFeedback.Default -> indication(interactionSource, LocalIndication.current)

        is PressFeedback.Ripple -> {
            val shape = feedback.cornerRadius
                ?.toShape() ?: RectangleShape
            when (val fill = feedback.fill) {
                is AppearanceFill.Solid -> {
                    val color = fill.value
                        .toColor()
                    indication(interactionSource, PressRipple(color = color, shape = shape))
                }
            }
        }
    }
}
