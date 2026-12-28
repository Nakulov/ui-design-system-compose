package io.github.nakulov.uidesign.compose.core

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.NonRestartableComposable
import io.github.nakulov.uidesign.compose.core.rendering.localComponentRenderers
import io.github.nakulov.uidesign.compose.core.theme.ComponentTheme
import io.github.nakulov.uidesign.compose.core.theme.localComponentTheme
import io.github.nakulov.uidesign.core.component.ComponentRenderers

/**
 * Обёртка части экрана: задаёт тему и отрисовщики всем компонентам внутри. Корневой нужны оба параметра; вложенная
 * меняет только тему, а отрисовщики берёт у внешней.
 */
// Своего состояния нет, только передаёт значения: перезапускать её отдельно от вызывающего не нужно.
@NonRestartableComposable
@Composable
public fun UiDesign(
    theme: ComponentTheme,
    renderers: ComponentRenderers = localComponentRenderers.current,
    contentAction: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        localComponentTheme provides theme,
        localComponentRenderers provides renderers,
        content = contentAction,
    )
}
