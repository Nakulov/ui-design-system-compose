package io.github.nakulov.uidesign.compose.core.color

import androidx.compose.ui.graphics.Color
import io.github.nakulov.uidesign.foundation.color.definitions.ThemedColor

internal fun ThemedColor.toColor(isDark: Boolean): Color {
    val color = if (isDark) dark else light
    return Color(color.argb)
}
