package io.github.nakulov.uidesign.compose.core.rendering

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.nakulov.uidesign.compose.core.layout.withScreenFill
import io.github.nakulov.uidesign.core.component.Component
import io.github.nakulov.uidesign.runtime.Interaction

/**
 * Рисует модель экрана отрисовщиками из обёртки `UiDesign`. Размер `fill` у корня модели — всё выделенное место.
 */
@Composable
public fun Render(
    component: Component,
    modifier: Modifier = Modifier,
    interactionConsumer: (Interaction) -> Unit,
) {
    RenderChild(
        component,
        modifier.withScreenFill(component.layout),
        interactionConsumer,
    )
}
