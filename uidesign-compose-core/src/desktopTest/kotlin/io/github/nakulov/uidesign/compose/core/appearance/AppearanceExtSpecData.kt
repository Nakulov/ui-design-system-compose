package io.github.nakulov.uidesign.compose.core.appearance

import io.github.nakulov.uidesign.core.appearance.Appearance
import io.github.nakulov.uidesign.foundation.corners.CornerRadius

fun makeControl(): Appearance.Control {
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
            pressed = makeSelectedPressedPlain(),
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

private fun makeRoundedPlain(radius: Int): Appearance.Plain {
    return Appearance.Plain(cornerRadius = CornerRadius.Custom(value = radius))
}
