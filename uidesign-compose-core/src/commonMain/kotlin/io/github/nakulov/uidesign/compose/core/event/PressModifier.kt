package io.github.nakulov.uidesign.compose.core.event

import androidx.compose.foundation.combinedClickable
import androidx.compose.ui.Modifier
import io.github.nakulov.uidesign.core.event.Event
import io.github.nakulov.uidesign.runtime.Interaction

/**
 * Обрабатывает `Click` и `LongPress` из событий компонента. Нет ни одного — компонент не нажимается, и касание получает
 * внешний. Выключенный компонент касание не пропускает.
 */
public fun Modifier.withComponentPress(
    press: ComponentPress<*>?,
    interactionConsumer: (Interaction) -> Unit,
): Modifier {
    if (press == null || !press.isPressable) return this
    return combinedClickable(
        interactionSource = press.interactionSource,
        // Отклик рисует AppearanceLayers: отсюда он лёг бы поверх обводки.
        indication = null,
        enabled = press.isEnabled,
        onLongClick = press.getAction(interactionConsumer) { event -> event is Event.LongPress },
        onClick = press.getAction(interactionConsumer) { event -> event is Event.Click } ?: {},
    )
}
