package io.github.nakulov.uidesign.compose.core.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import io.github.nakulov.uidesign.core.appearance.Appearance
import io.github.nakulov.uidesign.core.appearance.AppearanceFill

// Прозрачность слоёв состояния из Material 3.
private const val PRESS_ALPHA = 0.1f
private const val HOVER_ALPHA = 0.08f

// На фоне такой яркости чёрный и белый одинаково контрастны по WCAG: ярче — заметнее чёрный, темнее — белый.
private const val CONTRAST_LUMINANCE = 0.179f

internal fun ComponentTheme.getDefaultRipple(appearance: Appearance.Plain): ComponentRipple {
    return ComponentRipple(
        color = if (hasDarkSurface(appearance)) Color.White else Color.Black,
        pressAlpha = PRESS_ALPHA,
        hoverAlpha = HOVER_ALPHA,
    )
}

// Сквозь полупрозрачный фон видно то, что под компонентом, а его цвет неизвестен: судим по теме.
private fun ComponentTheme.hasDarkSurface(appearance: Appearance.Plain): Boolean {
    val surface = getSurfaceColor(appearance.overlay).compositeOver(getSurfaceColor(appearance.background))
    if (surface.alpha < 1f) return isDark
    return surface.luminance() < CONTRAST_LUMINANCE
}

private fun ComponentTheme.getSurfaceColor(fill: AppearanceFill?): Color {
    if (fill == null) return Color.Transparent
    return getColor(fill)
}
