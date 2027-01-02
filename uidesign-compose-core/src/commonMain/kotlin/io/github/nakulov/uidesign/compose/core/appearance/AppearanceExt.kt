package io.github.nakulov.uidesign.compose.core.appearance

import io.github.nakulov.uidesign.core.appearance.Appearance

internal fun Appearance.toPlain(
    isEnabled: Boolean,
    isSelected: Boolean,
    isPressed: Boolean,
    isFocused: Boolean,
): Appearance.Plain {
    return when (this) {
        is Appearance.Plain -> this

        is Appearance.Control -> toPlain(isEnabled, isPressed)

        is Appearance.Selectable -> {
            val control = if (isSelected) selected else unselected
            control.toPlain(isEnabled, isPressed)
        }

        is Appearance.Focusable -> toPlain(isEnabled, isFocused)
    }
}

private fun Appearance.Control.toPlain(isEnabled: Boolean, isPressed: Boolean): Appearance.Plain {
    return when {
        !isEnabled -> disabled

        // Наложение нажатого состояния рисует волна: вместе они затемнили бы компонент дважды.
        isPressed -> pressed.copy(overlay = null)

        else -> default
    }
}

private fun Appearance.Focusable.toPlain(isEnabled: Boolean, isFocused: Boolean): Appearance.Plain {
    return when {
        !isEnabled -> disabled
        isFocused -> focused
        else -> default
    }
}
