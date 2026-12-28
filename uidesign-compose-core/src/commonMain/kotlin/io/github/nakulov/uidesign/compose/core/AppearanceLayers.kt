package io.github.nakulov.uidesign.compose.core

import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.nakulov.uidesign.compose.core.appearance.withComponentStroke
import io.github.nakulov.uidesign.compose.core.appearance.withComponentSurface
import io.github.nakulov.uidesign.compose.core.event.RippleLayer
import io.github.nakulov.uidesign.compose.core.theme.localComponentTheme
import io.github.nakulov.uidesign.core.appearance.Appearance

// Оформление компонента и отклик на interactionSource; без него отклика нет. Отклик — между наложением и обводкой,
// поэтому обводка на внешней коробке, остальное оформление — на внутренней.
@Composable
internal fun AppearanceLayers(
    appearance: Appearance.Plain,
    interactionSource: InteractionSource?,
    modifier: Modifier,
    contentAction: @Composable () -> Unit,
) {
    val theme = localComponentTheme.current
    val ripple = theme.getRipple(appearance)
    Box(modifier.withComponentStroke(appearance, theme), propagateMinConstraints = true) {
        Box(Modifier.withComponentSurface(appearance, theme), propagateMinConstraints = true) { contentAction() }
        if (interactionSource != null && ripple != null) {
            RippleLayer(
                appearance,
                interactionSource,
                ripple,
            )
        }
    }
}
