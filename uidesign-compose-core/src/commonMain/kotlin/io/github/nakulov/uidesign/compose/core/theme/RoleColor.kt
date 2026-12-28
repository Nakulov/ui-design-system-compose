package io.github.nakulov.uidesign.compose.core.theme

import androidx.compose.ui.graphics.Color
import io.github.nakulov.uidesign.foundation.colorrole.ColorRole

/**
 * Цвет роли в теме. [ColorRole.Custom] тема не меняет: его цвета записаны в модели.
 */
public fun ComponentTheme.getColor(role: ColorRole): Color {
    val themed = colors[role.name].takeIf { role !is ColorRole.Custom }
    val own = role.value
    val color = themed ?: if (isDark) own.dark else own.light
    return Color(color.argb)
}
