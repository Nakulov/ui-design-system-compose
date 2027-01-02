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

internal fun Appearance.toPressFeedback(isSelected: Boolean): PressFeedback {
    return when (this) {
        is Appearance.Plain -> PressFeedback.Default

        is Appearance.Control -> toPressFeedback()

        is Appearance.Selectable -> {
            val control = if (isSelected) selected else unselected
            control.toPressFeedback()
        }

        // Поле ввода тоже сообщает о нажатиях, но отвечает на них видом focused.
        is Appearance.Focusable -> PressFeedback.None
    }
}

internal fun isFocusVisible(isEnabled: Boolean, isFocused: Boolean): Boolean {
    return isEnabled && isFocused
}

private fun Appearance.Control.toPlain(isEnabled: Boolean, isPressed: Boolean): Appearance.Plain {
    return when {
        !isEnabled -> disabled

        // Наложение нажатого состояния рисует волна: вместе они затемнили бы компонент дважды.
        isPressed -> pressed.copy(overlay = null)

        else -> default
    }
}

// Цвет и форма — всегда из pressed: сменись они в момент нажатия, волна создалась бы заново и пропала.
private fun Appearance.Control.toPressFeedback(): PressFeedback {
    val fill = pressed.overlay ?: return PressFeedback.Default
    return PressFeedback.Ripple(fill = fill, cornerRadius = pressed.cornerRadius)
}

private fun Appearance.Focusable.toPlain(isEnabled: Boolean, isFocused: Boolean): Appearance.Plain {
    return when {
        !isEnabled -> disabled
        isFocused -> focused
        else -> default
    }
}
