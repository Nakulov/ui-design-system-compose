package io.github.nakulov.uidesign.compose.core.appearance

import io.github.nakulov.uidesign.core.appearance.definitions.plain.AppearanceFill
import io.github.nakulov.uidesign.foundation.corners.CornerRadius

internal sealed interface PressFeedback {

    data object None : PressFeedback

    data object Default : PressFeedback

    data class Ripple(
        val fill: AppearanceFill,
        val cornerRadius: CornerRadius? = null,
    ) : PressFeedback
}
