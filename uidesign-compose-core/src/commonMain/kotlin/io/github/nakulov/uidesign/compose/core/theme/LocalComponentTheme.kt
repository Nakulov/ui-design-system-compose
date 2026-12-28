package io.github.nakulov.uidesign.compose.core.theme

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Тема части экрана, в которой стоит компонент. Задаёт её обёртка `UiDesign`.
 */
public val localComponentTheme: ProvidableCompositionLocal<ComponentTheme> = staticCompositionLocalOf {
    error(message = "Нет темы: оберните экран в UiDesign(theme = …, renderers = …)")
}
