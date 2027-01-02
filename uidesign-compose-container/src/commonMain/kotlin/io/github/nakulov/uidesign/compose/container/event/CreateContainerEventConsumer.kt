package io.github.nakulov.uidesign.compose.container.event

import io.github.nakulov.uidesign.components.container.ContainerEvent
import io.github.nakulov.uidesign.runtime.Interaction

// Отдельная функция, а не лямбда в ContainerView: код внутри @Composable тесты не проверяют.
internal fun createContainerEventConsumer(interactionConsumer: (Interaction) -> Unit): (ContainerEvent) -> Unit {
    return { event -> interactionConsumer(event.toInteraction()) }
}
