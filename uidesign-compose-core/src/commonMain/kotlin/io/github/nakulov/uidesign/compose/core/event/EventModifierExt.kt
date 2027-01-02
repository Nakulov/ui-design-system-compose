package io.github.nakulov.uidesign.compose.core.event

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.Modifier
import io.github.nakulov.uidesign.core.event.Event
import io.github.nakulov.uidesign.core.event.EventClick
import io.github.nakulov.uidesign.core.event.EventLongPress

/**
 * Обрабатывает нажатия из набора [events]: `click` и `longPress`. Остальные события набора обрабатывает сам компонент.
 *
 * Вызывается после `makeAppearance` и до отступов: отступы компонента тоже нажимаются. Отклик на нажатие рисует
 * `makeAppearance`, если получил тот же [interactionSource]; без него нажатие сработает, но видно его не будет.
 *
 * Выключенный компонент гасит нажатие: оно не срабатывает и не уходит к внешнему компоненту. Доступный компонент
 * без `click` и `longPress` нажатие пропускает, его получает внешний компонент.
 *
 * [eventConsumer] получает сработавшее событие из [events]. После `longPress` событие `click` не приходит.
 */
public fun <E : Event> Modifier.makeEvents(
    events: Set<E>?,
    interactionSource: MutableInteractionSource,
    isEnabled: Boolean = true,
    eventConsumer: (E) -> Unit,
): Modifier {
    val click = events?.firstOrNull { event -> event is EventClick }
    val longPress = events?.firstOrNull { event -> event is EventLongPress }
    if (isEnabled && click == null && longPress == null) return this
    val longPressAction: (() -> Unit)? = longPress?.let { event -> { eventConsumer(event) } }
    return combinedClickable(
        interactionSource = interactionSource,
        // Отклик рисует makeAppearance: только он знает форму и порядок слоёв.
        indication = null,
        enabled = isEnabled,
        onLongClick = longPressAction,
        onClick = {
            click?.let { event -> eventConsumer(event) }
        },
    )
}
