package io.github.nakulov.uidesign.compose.core.event

import androidx.compose.foundation.Indication
import androidx.compose.foundation.combinedClickable
import androidx.compose.ui.Modifier
import io.github.nakulov.uidesign.core.event.Event
import io.github.nakulov.uidesign.runtime.Interaction

/**
 * Обрабатывает `Click` и `LongPress` из событий компонента. Нет ни одного — компонент не нажимается, и касание получает
 * внешний. Выключенный компонент касание не пропускает. Отклик на нажатие и наведение рисует [indication].
 */
public fun Modifier.withComponentPress(
    press: ComponentPress<*>?,
    interactionConsumer: (Interaction) -> Unit,
    indication: Indication?,
): Modifier {
    if (press == null || !press.isPressable) return this
    return combinedClickable(
        interactionSource = press.interactionSource,
        indication = indication,
        enabled = press.isEnabled,
        onLongClick = press.getAction(interactionConsumer) { event -> event is Event.LongPress },
        onClick = press.getAction(interactionConsumer) { event -> event is Event.Click } ?: {},
    )
}
