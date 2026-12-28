package io.github.nakulov.uidesign.compose.core.theme

import io.github.nakulov.uidesign.foundation.colorrole.ThemedColor
import io.github.nakulov.uidesign.runtime.ColorValue

const val COLOR_ROLE_NAME = "primary"
const val CUSTOM_ROLE_NAME = "custom"

/** Светлый — красный, тёмный — синий. */
fun makeThemedColor(): ThemedColor {
    return ThemedColor(light = ColorValue(hex = "#FF0000"), dark = ColorValue(hex = "#0000FF"))
}

fun makeGreenColor(): ColorValue {
    return ColorValue(hex = "#00FF00")
}
