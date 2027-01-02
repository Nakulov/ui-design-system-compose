package io.github.nakulov.uidesign.compose.container

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layoutId
import io.github.nakulov.uidesign.components.container.Container
import io.github.nakulov.uidesign.compose.container.arrangement.ContainerMeasurePolicy
import io.github.nakulov.uidesign.compose.container.event.createContainerEventConsumer
import io.github.nakulov.uidesign.compose.core.component.makeComponent
import io.github.nakulov.uidesign.compose.core.padding.toPaddingValues
import io.github.nakulov.uidesign.core.component.ComponentRenderers
import io.github.nakulov.uidesign.core.component.Render
import io.github.nakulov.uidesign.runtime.Interaction

/**
 * Рисует контейнер [component] и располагает его детей.
 *
 * Детей рисуют [renderers]. Каждый ребёнок должен применить `modifier`, который получил: через него контейнер узнаёт
 * размеры и закрепление ребёнка. Ребёнок, который его не применил, стоит в потоке по содержимому.
 *
 * [interactionConsumer] получает нажатия всего дерева: на сам контейнер — `ContainerInteraction`, на ребёнка со своим
 * `click` — только событие ребёнка.
 *
 * Ленивому списку и `BoxWithConstraints` с высотой `fill` задайте ширину `fixed` или `fill`, если рядом стоит ребёнок с
 * шириной `fill`. То же — контейнеру, внутри которого они лежат. Иначе их ширина нужна до измерения, а сообщить её они
 * не могут: Compose завершится ошибкой.
 */
@Composable
public fun ContainerView(
    component: Container,
    renderers: ComponentRenderers,
    modifier: Modifier,
    interactionConsumer: (Interaction) -> Unit,
) {
    val arrangement = component.arrangement
    val padding = component.padding
    val measurePolicy = remember(arrangement, padding) {
        ContainerMeasurePolicy(arrangement, padding.toPaddingValues())
    }
    val containerModifier = modifier.makeComponent(
        component,
        component.events,
        eventConsumer = createContainerEventConsumer(interactionConsumer),
    )
    Layout(
        content = {
            component.children
                ?.forEachIndexed { index, child ->
                    // По id ребёнок узнаётся, когда рядом вставили соседа: его состояние не сбрасывается.
                    key(child.id ?: index) {
                        renderers.Render(
                            child,
                            Modifier.layoutId(child.layout),
                            interactionConsumer,
                        )
                    }
                }
        },
        containerModifier,
        measurePolicy,
    )
}
