package io.github.nakulov.uidesign.compose.core

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import io.github.nakulov.uidesign.compose.core.appearance.withComponentAppearance
import io.github.nakulov.uidesign.compose.core.event.ComponentPress
import io.github.nakulov.uidesign.compose.core.event.hasLongPress
import io.github.nakulov.uidesign.compose.core.event.isPressable
import io.github.nakulov.uidesign.compose.core.event.rememberRippleIndication
import io.github.nakulov.uidesign.compose.core.event.withComponentPress
import io.github.nakulov.uidesign.compose.core.event.withForwardedPress
import io.github.nakulov.uidesign.compose.core.indicator.IndicatorLayout
import io.github.nakulov.uidesign.compose.core.layout.withComponentPadding
import io.github.nakulov.uidesign.compose.core.layout.withComponentSize
import io.github.nakulov.uidesign.compose.core.theme.localComponentTheme
import io.github.nakulov.uidesign.core.appearance.Appearance
import io.github.nakulov.uidesign.core.component.Component
import io.github.nakulov.uidesign.core.component.ComponentTestId
import io.github.nakulov.uidesign.runtime.Interaction

/**
 * Коробка компонента: размеры, отступы, оформление, нажатия, отклик на них и индикаторы базовой модели. Модуль
 * компонента рисует только [contentAction]. [appearance] — вид в текущем состоянии, его выбирает `getPlain`; без [press]
 * компонент не нажимается. Содержимое нажимаемого компонента обрезается по скруглению и без `clip`.
 */
@Composable
public fun ComponentRoot(
    component: Component,
    appearance: Appearance.Plain,
    modifier: Modifier,
    interactionConsumer: (Interaction) -> Unit,
    press: ComponentPress<*>? = null,
    contentAction: @Composable () -> Unit,
) {
    val interactionSource = press?.interactionSource ?: remember { MutableInteractionSource() }
    val observedPress = press?.copy(interactionSource = interactionSource)
    val currentPress by rememberUpdatedState(observedPress)
    val currentConsumer by rememberUpdatedState(interactionConsumer)
    IndicatorLayout(
        indicators = component.indicators
            .orEmpty(),
        cornerRadius = appearance.cornerRadius,
        touchModifier = Modifier.withForwardedPress(
            pressSupplier = { currentPress },
            consumerSupplier = { currentConsumer },
            isPressable = press.isPressable,
            hasLongPress = press.hasLongPress,
        ),
        interactionConsumer = interactionConsumer,
        modifier = modifier.withTestTag(component.testId)
            .withComponentSize(component.layout),
    ) {
        val theme = localComponentTheme.current
        // Выключенный компонент касание ловит, но не откликается.
        val ripple = if (press.isPressable && press?.isEnabled == true) theme.getRipple(appearance) else null
        val pressModifier = Modifier.withComponentPress(
            observedPress,
            interactionConsumer,
            indication = ripple?.let { value -> rememberRippleIndication(value) },
        )
        val boxModifier = Modifier.withComponentAppearance(
            appearance,
            theme,
            pressModifier.takeIf { press.isPressable },
        )
        Box(boxModifier.withComponentPadding(component.padding), propagateMinConstraints = true) { contentAction() }
    }
}

private fun Modifier.withTestTag(testId: ComponentTestId?): Modifier {
    if (testId == null) return this
    return testTag(testId.value)
}
