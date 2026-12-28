package io.github.nakulov.uidesign.compose.core.appearance

import io.github.nakulov.uidesign.core.appearance.Appearance
import io.github.nakulov.uidesign.foundation.cornerradius.CornerRadius

fun makeDefaultPlain(): Appearance.Plain {
    return Appearance.Plain(cornerRadius = CornerRadius.Xs)
}

/** Нажатый или в фокусе. */
fun makeActivePlain(): Appearance.Plain {
    return Appearance.Plain(cornerRadius = CornerRadius.S)
}

fun makeDisabledPlain(): Appearance.Plain {
    return Appearance.Plain(cornerRadius = CornerRadius.M)
}

fun makeSelectedPlain(): Appearance.Plain {
    return Appearance.Plain(cornerRadius = CornerRadius.L)
}

fun makeSelectedPressedPlain(): Appearance.Plain {
    return Appearance.Plain(cornerRadius = CornerRadius.Xl)
}

fun makeSelectedDisabledPlain(): Appearance.Plain {
    return Appearance.Plain(cornerRadius = CornerRadius.Full)
}

fun makeControl(): Appearance.Control {
    return Appearance.Control(
        default = makeDefaultPlain(),
        pressed = makeActivePlain(),
        disabled = makeDisabledPlain(),
    )
}

fun makeFocusable(): Appearance.Focusable {
    return Appearance.Focusable(
        default = makeDefaultPlain(),
        focused = makeActivePlain(),
        disabled = makeDisabledPlain(),
    )
}

fun makeSelectable(): Appearance.Selectable {
    return Appearance.Selectable(
        unselected = makeControl(),
        selected = Appearance.Control(
            default = makeSelectedPlain(),
            pressed = makeSelectedPressedPlain(),
            disabled = makeSelectedDisabledPlain(),
        ),
    )
}
