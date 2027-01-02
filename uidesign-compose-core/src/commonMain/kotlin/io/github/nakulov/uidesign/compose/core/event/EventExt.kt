package io.github.nakulov.uidesign.compose.core.event

import io.github.nakulov.uidesign.core.event.Event

internal inline fun <reified T : Event, E : Event> Set<E>.findEvent(): E? {
    return firstOrNull { event -> event is T }
}
