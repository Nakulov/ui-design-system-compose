package io.github.nakulov.uidesign.compose.core.theme

import androidx.compose.ui.graphics.Color
import io.github.nakulov.uidesign.core.appearance.AppearanceFill

internal fun ComponentTheme.getColor(fill: AppearanceFill): Color {
    return when (fill) {
        is AppearanceFill.Solid -> getColor(fill.value)
    }
}
