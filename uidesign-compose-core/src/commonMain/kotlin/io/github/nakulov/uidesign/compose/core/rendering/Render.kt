package io.github.nakulov.uidesign.compose.core.rendering

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.nakulov.uidesign.core.component.Component
import io.github.nakulov.uidesign.core.component.Render
import io.github.nakulov.uidesign.runtime.Interaction

/**
 * Рисует модель экрана отрисовщиками из обёртки `UiDesign`.
 */
@Composable
public fun Render(
    component: Component,
    modifier: Modifier = Modifier,
    interactionConsumer: (Interaction) -> Unit,
) {
    localComponentRenderers.current
        .Render(
            component,
            modifier,
            interactionConsumer,
        )
}
