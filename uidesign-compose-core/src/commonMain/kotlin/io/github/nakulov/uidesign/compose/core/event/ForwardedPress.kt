package io.github.nakulov.uidesign.compose.core.event

import androidx.compose.foundation.gestures.PressGestureScope
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import io.github.nakulov.uidesign.core.event.Event
import io.github.nakulov.uidesign.runtime.Interaction

// Передаёт компоненту касания его части, нарисованной отдельно, например индикатора без своих событий. Для чтения с
// экрана и клавиатуры это не вторая кнопка: их обслуживает withComponentPress. Значения приходят через функции: новая
// лямбда при перерисовке не должна прерывать начатое нажатие.
internal fun Modifier.withForwardedPress(
    pressSupplier: () -> ComponentPress<*>?,
    consumerSupplier: () -> (Interaction) -> Unit,
    isPressable: Boolean,
    hasLongPress: Boolean,
): Modifier {
    if (!isPressable) return this
    val longPressConsumer = { _: Offset ->
        pressSupplier().send(consumerSupplier()) { event -> event is Event.LongPress }
    }
    return pointerInput(hasLongPress) {
        detectTapGestures(
            onPress = { position -> emitPress(pressSupplier(), position) },
            // Без LongPress долгое касание — обычный Click, как у самого компонента.
            onLongPress = longPressConsumer.takeIf { hasLongPress },
            onTap = {
                pressSupplier().send(consumerSupplier()) { event -> event is Event.Click }
            },
        )
    }
}

private suspend fun PressGestureScope.emitPress(press: ComponentPress<*>?, position: Offset) {
    if (press == null || !press.isEnabled) return
    val source = press.interactionSource ?: return
    val interaction = PressInteraction.Press(position)
    var end: PressInteraction = PressInteraction.Cancel(interaction)
    source.emit(interaction)
    try {
        if (tryAwaitRelease()) end = PressInteraction.Release(interaction)
    } finally {
        // Часть могла исчезнуть под пальцем: ожидание отменено, но компонент не должен остаться нажатым.
        source.tryEmit(end)
    }
}

private fun ComponentPress<*>?.send(interactionConsumer: (Interaction) -> Unit, eventPredicate: (Event) -> Boolean) {
    if (this == null || !isEnabled) return
    getAction(interactionConsumer, eventPredicate)?.invoke()
}
