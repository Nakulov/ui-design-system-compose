package io.github.nakulov.uidesign.compose.container.event

import io.github.nakulov.uidesign.components.container.ContainerEvent
import io.github.nakulov.uidesign.components.container.ContainerInteraction

internal fun ContainerEvent.toInteraction(): ContainerInteraction {
    return when (this) {
        is ContainerEvent.Click -> ContainerInteraction.Click(event = this)
        is ContainerEvent.LongPress -> ContainerInteraction.LongPress(event = this)
    }
}
