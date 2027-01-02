package io.github.nakulov.uidesign.compose.core.appearance

import io.github.nakulov.uidesign.core.appearance.Appearance
import io.github.nakulov.uidesign.core.appearance.definitions.plain.AppearanceFill
import io.github.nakulov.uidesign.foundation.color.ColorRoleCustom
import io.github.nakulov.uidesign.foundation.color.definitions.ThemedColor
import io.github.nakulov.uidesign.foundation.corners.CornerRadius
import io.github.nakulov.uidesign.runtime.ColorValue

fun makeControl(): Appearance.Control {
    return Appearance.Control(
        default = makeDefaultPlain(),
        pressed = makePressedPlain().copy(overlay = makePressedOverlay()),
        disabled = makeDisabledPlain(),
    )
}

fun makeControlWithoutOverlay(): Appearance.Control {
    return Appearance.Control(
        default = makeDefaultPlain(),
        pressed = makePressedPlain(),
        disabled = makeDisabledPlain(),
    )
}

fun makeFocusable(): Appearance.Focusable {
    return Appearance.Focusable(
        default = makeDefaultPlain(),
        focused = makeFocusedPlain(),
        disabled = makeDisabledPlain(),
    )
}

fun makeSelectable(): Appearance.Selectable {
    return Appearance.Selectable(
        unselected = makeControl(),
        selected = Appearance.Control(
            default = makeSelectedDefaultPlain(),
            pressed = makeSelectedPressedPlain().copy(overlay = makeSelectedPressedOverlay()),
            disabled = makeSelectedDisabledPlain(),
        ),
    )
}

fun makeDefaultPlain(): Appearance.Plain {
    return makeRoundedPlain(radius = 1)
}

fun makePressedPlain(): Appearance.Plain {
    return makeRoundedPlain(radius = 2)
}

fun makeFocusedPlain(): Appearance.Plain {
    return makeRoundedPlain(radius = 3)
}

fun makeDisabledPlain(): Appearance.Plain {
    return makeRoundedPlain(radius = 4)
}

fun makeSelectedDefaultPlain(): Appearance.Plain {
    return makeRoundedPlain(radius = 5)
}

fun makeSelectedPressedPlain(): Appearance.Plain {
    return makeRoundedPlain(radius = 6)
}

fun makeSelectedDisabledPlain(): Appearance.Plain {
    return makeRoundedPlain(radius = 7)
}

fun makePressedOverlay(): AppearanceFill {
    return makeFill(hex = "#00000014")
}

fun makeSelectedPressedOverlay(): AppearanceFill {
    return makeFill(hex = "#FFFFFF29")
}

private fun makeRoundedPlain(radius: Int): Appearance.Plain {
    return Appearance.Plain(cornerRadius = CornerRadius.Custom(value = radius))
}

private fun makeFill(hex: String): AppearanceFill {
    val color = ColorValue(hex)
    return AppearanceFill.Solid(value = ColorRoleCustom(value = ThemedColor(light = color, dark = color)))
}
