package io.github.nakulov.uidesign.compose.core.theme

import androidx.compose.ui.graphics.Color
import io.github.nakulov.uidesign.core.appearance.Appearance
import io.github.nakulov.uidesign.core.appearance.AppearanceFill
import io.github.nakulov.uidesign.foundation.colorrole.ColorRole
import io.github.nakulov.uidesign.foundation.colorrole.ThemedColor
import io.github.nakulov.uidesign.runtime.ColorValue

const val LIGHT_COLOR = "#FFFFFF"
const val DARK_COLOR = "#000080"

fun makeDefaultRipple(color: Color): ComponentRipple {
    return ComponentRipple(color = color, pressAlpha = 0.1f, hoverAlpha = 0.08f)
}

fun makeFilledAppearance(hex: String): Appearance.Plain {
    return Appearance.Plain(background = makeSolidFill(hex))
}

/** Наложение на белом фоне. */
fun makeOverlaidAppearance(hex: String): Appearance.Plain {
    return makeFilledAppearance(LIGHT_COLOR).copy(overlay = makeSolidFill(hex))
}

private fun makeSolidFill(hex: String): AppearanceFill {
    val color = ThemedColor(light = ColorValue(hex), dark = ColorValue(hex))
    return AppearanceFill.Solid(value = ColorRole.Custom(value = color))
}
