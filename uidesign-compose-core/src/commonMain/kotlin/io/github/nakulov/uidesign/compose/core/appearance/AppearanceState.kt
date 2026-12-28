package io.github.nakulov.uidesign.compose.core.appearance

import io.github.nakulov.uidesign.core.appearance.Appearance

/**
 * Вид нажимаемого компонента. Недоступный важнее нажатого.
 */
public fun Appearance.Control.getPlain(isEnabled: Boolean, isPressed: Boolean): Appearance.Plain {
    return when {
        !isEnabled -> disabled
        isPressed -> pressed
        else -> default
    }
}

/**
 * Вид компонента с фокусом ввода. Недоступный важнее фокуса.
 */
public fun Appearance.Focusable.getPlain(isEnabled: Boolean, isFocused: Boolean): Appearance.Plain {
    return when {
        !isEnabled -> disabled
        isFocused -> focused
        else -> default
    }
}

/**
 * Вид выбираемого компонента: сначала положение выбора, внутри него — состояние нажатия.
 */
public fun Appearance.Selectable.getPlain(
    isSelected: Boolean,
    isEnabled: Boolean,
    isPressed: Boolean,
): Appearance.Plain {
    val control = if (isSelected) selected else unselected
    return control.getPlain(isEnabled, isPressed)
}

// Вид в обычном состоянии: по нему берётся форма компонента, состояние которого снаружи неизвестно.
internal fun Appearance.getDefaultPlain(): Appearance.Plain {
    return when (this) {
        is Appearance.Plain -> this
        is Appearance.Control -> default
        is Appearance.Focusable -> default
        is Appearance.Selectable -> unselected.default
    }
}
