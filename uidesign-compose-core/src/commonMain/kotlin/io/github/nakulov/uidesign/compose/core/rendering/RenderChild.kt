package io.github.nakulov.uidesign.compose.core.rendering

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.nakulov.uidesign.compose.core.layout.withChildLayout
import io.github.nakulov.uidesign.core.component.Component
import io.github.nakulov.uidesign.core.component.Render
import io.github.nakulov.uidesign.runtime.Interaction

/**
 * Рисует ребёнка внутри другого компонента. Размер `fill` назначает раскладка родителя: `ComponentOverlay` или своя
 * с `getFillSize`.
 */
@Composable
public fun RenderChild(
    component: Component,
    modifier: Modifier = Modifier,
    interactionConsumer: (Interaction) -> Unit,
) {
    localComponentRenderers.current
        .Render(
            component,
            modifier.withChildLayout(component.layout),
            interactionConsumer,
        )
}
