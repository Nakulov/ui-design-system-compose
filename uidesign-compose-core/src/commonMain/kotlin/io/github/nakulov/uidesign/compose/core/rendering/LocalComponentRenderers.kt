package io.github.nakulov.uidesign.compose.core.rendering

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import io.github.nakulov.uidesign.core.component.ComponentRenderers

internal val localComponentRenderers: ProvidableCompositionLocal<ComponentRenderers> = staticCompositionLocalOf {
    error(message = "Нет отрисовщиков: оберните экран в UiDesign(theme = …, renderers = …)")
}
