package io.github.nakulov.uidesign.compose.core.component

import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import io.github.nakulov.uidesign.compose.core.appearance.makeAppearance
import io.github.nakulov.uidesign.compose.core.event.makeEvents
import io.github.nakulov.uidesign.compose.core.layout.makeLayout
import io.github.nakulov.uidesign.compose.core.padding.makePadding
import io.github.nakulov.uidesign.core.component.Component
import io.github.nakulov.uidesign.core.event.Event

/**
 * Применяет общую часть нажимаемого компонента [component]: метку `testId`, размеры, вид, нажатия и отступы.
 * Своё компонент добавляет после неё.
 *
 * [events] — события того же компонента, например `container.events`. Отдельный параметр сохраняет их тип:
 * [eventConsumer] получает `ContainerEvent`, а не общий `Event`.
 *
 * [interactionSource] передаёт компонент, который сам следит за нажатием, например меняет по нему содержимое.
 *
 * `id` и `layout.position` не применяются: они нужны родителю.
 */
@Composable
public fun <E : Event> Modifier.makeComponent(
    component: Component,
    events: Set<E>?,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    isEnabled: Boolean = true,
    isSelected: Boolean = false,
    eventConsumer: (E) -> Unit,
): Modifier {
    // Нажатия — после вида: обрезка по скруглению ограничивает и область нажатия. И до отступов: они тоже нажимаются.
    return makeFrame(
        component = component,
        interactionSource = interactionSource,
        isEnabled = isEnabled,
        isSelected = isSelected,
    )
        .makeEvents(
            events = events,
            interactionSource = interactionSource,
            isEnabled = isEnabled,
            eventConsumer = eventConsumer,
        )
        .makePadding(component.padding)
}

/**
 * Применяет общую часть компонента [component], который не обрабатывает `click` и `longPress`: метку `testId`,
 * размеры, вид и отступы. Своё компонент добавляет после неё.
 *
 * [interactionSource] — источник, в который компонент сообщает о фокусе, например источник поля ввода; `null` —
 * следить не за чем.
 *
 * `id` и `layout.position` не применяются: они нужны родителю.
 */
@Composable
public fun Modifier.makeComponent(
    component: Component,
    interactionSource: InteractionSource? = null,
    isEnabled: Boolean = true,
    isSelected: Boolean = false,
): Modifier {
    return makeFrame(
        component = component,
        interactionSource = interactionSource,
        isEnabled = isEnabled,
        isSelected = isSelected,
    )
        .makePadding(component.padding)
}

// Отступы добавляет вызывающий, последними: размеры, фон и обводка относятся к компоненту вместе с отступами.
@Composable
private fun Modifier.makeFrame(
    component: Component,
    interactionSource: InteractionSource?,
    isEnabled: Boolean,
    isSelected: Boolean,
): Modifier {
    // Размеры — до вида: фон и обводка рисуются по границе заданного размера.
    return makeTestId(component.testId)
        .makeLayout(component.layout)
        .makeAppearance(
            appearance = component.appearance,
            isEnabled = isEnabled,
            isSelected = isSelected,
            interactionSource = interactionSource,
        )
}
