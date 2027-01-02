package io.github.nakulov.uidesign.compose.core.color

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import io.github.nakulov.uidesign.foundation.color.ColorRole

/**
 * Цвет роли для текущего режима: его задаёт [LocalDarkTheme], а если он не задан — система.
 */
@Composable
public fun ColorRole.toColor(): Color {
    return value.toColor(isDark = LocalDarkTheme.current ?: isSystemInDarkTheme())
}
