package io.github.nakulov.uidesign.compose.core.event

import androidx.compose.foundation.interaction.MutableInteractionSource
import io.github.nakulov.uidesign.core.event.Event
import io.github.nakulov.uidesign.runtime.Interaction

/**
 * Нажатия компонента: события из модели и то, как компонент превращает своё событие в [Interaction]. По
 * [interactionSource] компонент узнаёт, что нажат.
 */
public data class ComponentPress<E : Event>(
    val interactionFunction: (E) -> Interaction,
    val isEnabled: Boolean = true,
    val events: Set<E>? = null,
    val interactionSource: MutableInteractionSource? = null,
)

// Выключенный компонент тоже нажимаемый: касание он не пропускает к внешнему.
internal val ComponentPress<*>?.isPressable: Boolean
    get() = this != null && (!isEnabled || hasLongPress || hasEvent { event -> event is Event.Click })

internal val ComponentPress<*>?.hasLongPress: Boolean
    get() = this != null && hasEvent { event -> event is Event.LongPress }

internal fun <E : Event> ComponentPress<E>.getAction(
    interactionConsumer: (Interaction) -> Unit,
    eventPredicate: (Event) -> Boolean,
): (() -> Unit)? {
    val event = events?.find(eventPredicate) ?: return null
    return { interactionConsumer(interactionFunction(event)) }
}

private fun ComponentPress<*>.hasEvent(eventPredicate: (Event) -> Boolean): Boolean {
    return events.orEmpty()
        .any(eventPredicate)
}
