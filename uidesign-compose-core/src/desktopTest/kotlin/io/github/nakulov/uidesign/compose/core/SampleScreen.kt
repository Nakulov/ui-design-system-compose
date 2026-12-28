package io.github.nakulov.uidesign.compose.core

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import io.github.nakulov.uidesign.components.container.Container
import io.github.nakulov.uidesign.components.container.ContainerEvent
import io.github.nakulov.uidesign.components.container.ContainerInteraction
import io.github.nakulov.uidesign.compose.core.appearance.getDefaultPlain
import io.github.nakulov.uidesign.compose.core.event.ComponentPress
import io.github.nakulov.uidesign.compose.core.layout.ComponentOverlay
import io.github.nakulov.uidesign.compose.core.rendering.ComponentRenderersBridge
import io.github.nakulov.uidesign.compose.core.rendering.Render
import io.github.nakulov.uidesign.compose.core.rendering.RenderChild
import io.github.nakulov.uidesign.compose.core.theme.ComponentTheme
import io.github.nakulov.uidesign.compose.core.theme.SampleTheme
import io.github.nakulov.uidesign.core.component.Component
import io.github.nakulov.uidesign.core.component.ComponentId
import io.github.nakulov.uidesign.runtime.Interaction

/**
 * Белый экран 300 с отступом 40: любой компонент — коробка из [ComponentRoot], как в модуле компонента.
 *
 * Исключение KT-TEST-6: заменяет модули компонентов, от которых core не зависит. Мок здесь не подходит: отрисовка —
 * `@Composable`.
 */
@Composable
fun SampleScreen(
    component: Component,
    isCarrierEnabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
    theme: ComponentTheme = SampleTheme(),
    interactionConsumer: (Interaction) -> Unit = {},
) {
    val renderers = ComponentRenderersBridge { model, modifier, consumer ->
        val container = model as? Container
        val press = ComponentPress(
            interactionFunction = { event -> makeInteraction(event) },
            isEnabled = isCarrierEnabled || model.id != ComponentId(value = CARRIER_ID),
            events = container?.events,
            interactionSource = interactionSource,
        )
        ComponentRoot(
            component = model,
            appearance = model.appearance
                .getDefaultPlain(),
            modifier = modifier,
            interactionConsumer = consumer,
            press = press,
        ) {
            ComponentOverlay {
                container?.children
                    ?.forEach { child -> RenderChild(child, interactionConsumer = consumer) }
            }
        }
    }
    val screen = Modifier.testTag(SCREEN_TAG)
        .background(Color.White)
        .size(size = 300.dp)
        .padding(all = 40.dp)
    UiDesign(theme, renderers) {
        Box(screen) { Render(component, interactionConsumer = interactionConsumer) }
    }
}

private fun makeInteraction(event: ContainerEvent): Interaction {
    return when (event) {
        is ContainerEvent.Click -> ContainerInteraction.Click(event = event)
        is ContainerEvent.LongPress -> ContainerInteraction.LongPress(event = event)
    }
}
