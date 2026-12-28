package io.github.nakulov.uidesign.compose.core.appearance

import androidx.compose.ui.unit.IntOffset
import io.github.nakulov.uidesign.core.appearance.Appearance
import io.github.nakulov.uidesign.core.appearance.AppearanceFill
import io.github.nakulov.uidesign.core.appearance.AppearanceStroke
import io.github.nakulov.uidesign.foundation.borderwidth.BorderWidth
import io.github.nakulov.uidesign.foundation.colorrole.ColorRole
import io.github.nakulov.uidesign.foundation.colorrole.ThemedColor
import io.github.nakulov.uidesign.foundation.cornerradius.CornerRadius
import io.github.nakulov.uidesign.foundation.elevation.Elevation
import io.github.nakulov.uidesign.runtime.ColorValue

fun makeRoundedAppearance(): Appearance.Plain {
    return Appearance.Plain(background = makeFill(hex = "#FF0000"), cornerRadius = CornerRadius.Xl)
}

fun makeOverlayAppearance(): Appearance.Plain {
    return makeRoundedAppearance().copy(overlay = makeFill(hex = "#0000FF"))
}

fun makeStrokeAppearance(width: BorderWidth): Appearance.Plain {
    return makeOverlayAppearance().copy(
        stroke = AppearanceStroke(width = width, color = makeColor(hex = "#00FF00")),
    )
}

fun makeShadowAppearance(): Appearance.Plain {
    return makeRoundedAppearance().copy(shadow = Elevation.Xl)
}

/** Середина компонента. */
fun makeCenterPoint(): IntOffset {
    return IntOffset(x = 90, y = 90)
}

/** Чёрный квадрат содержимого. */
fun makeContentPoint(): IntOffset {
    return IntOffset(x = 55, y = 55)
}

/** Угол компонента, который срезает скругление. */
fun makeCornerPoint(): IntOffset {
    return IntOffset(x = 41, y = 41)
}

private fun makeFill(hex: String): AppearanceFill {
    return AppearanceFill.Solid(value = makeColor(hex))
}

private fun makeColor(hex: String): ColorRole {
    return ColorRole.Custom(value = ThemedColor(light = ColorValue(hex), dark = ColorValue(hex)))
}
