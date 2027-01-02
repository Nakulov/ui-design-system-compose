package io.github.nakulov.uidesign.compose.core.appearance

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.foundation.corners.CornerRadius
import io.kotest.core.spec.style.BehaviorSpec

class AppearanceExtSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> case.arg1 },
        case(
            arg1 = "plain: обычный",
            arg2 = makeDefaultPlain(),
            arg3 = makeDefaultPlain(),
            arg4 = true,
            arg5 = false,
            arg6 = false,
            arg7 = false,
        ),
        case(
            arg1 = "plain: выключен, выбран, нажат и в фокусе",
            arg2 = makeDefaultPlain(),
            arg3 = makeDefaultPlain(),
            arg4 = false,
            arg5 = true,
            arg6 = true,
            arg7 = true,
        ),
        case(
            arg1 = "control: обычный",
            arg2 = makeDefaultPlain(),
            arg3 = makeControl(),
            arg4 = true,
            arg5 = false,
            arg6 = false,
            arg7 = false,
        ),
        case(
            arg1 = "control: нажат",
            arg2 = makePressedPlain(),
            arg3 = makeControl(),
            arg4 = true,
            arg5 = false,
            arg6 = true,
            arg7 = false,
        ),
        case(
            arg1 = "control: выключен",
            arg2 = makeDisabledPlain(),
            arg3 = makeControl(),
            arg4 = false,
            arg5 = false,
            arg6 = false,
            arg7 = false,
        ),
        case(
            arg1 = "control: выключен и нажат",
            arg2 = makeDisabledPlain(),
            arg3 = makeControl(),
            arg4 = false,
            arg5 = false,
            arg6 = true,
            arg7 = false,
        ),
        case(
            arg1 = "control: в фокусе",
            arg2 = makeDefaultPlain(),
            arg3 = makeControl(),
            arg4 = true,
            arg5 = false,
            arg6 = false,
            arg7 = true,
        ),
        case(
            arg1 = "focusable: обычный",
            arg2 = makeDefaultPlain(),
            arg3 = makeFocusable(),
            arg4 = true,
            arg5 = false,
            arg6 = false,
            arg7 = false,
        ),
        case(
            arg1 = "focusable: в фокусе",
            arg2 = makeFocusedPlain(),
            arg3 = makeFocusable(),
            arg4 = true,
            arg5 = false,
            arg6 = false,
            arg7 = true,
        ),
        case(
            arg1 = "focusable: выключен",
            arg2 = makeDisabledPlain(),
            arg3 = makeFocusable(),
            arg4 = false,
            arg5 = false,
            arg6 = false,
            arg7 = false,
        ),
        case(
            arg1 = "focusable: выключен и в фокусе",
            arg2 = makeDisabledPlain(),
            arg3 = makeFocusable(),
            arg4 = false,
            arg5 = false,
            arg6 = false,
            arg7 = true,
        ),
        case(
            arg1 = "focusable: нажат",
            arg2 = makeDefaultPlain(),
            arg3 = makeFocusable(),
            arg4 = true,
            arg5 = false,
            arg6 = true,
            arg7 = false,
        ),
        case(
            arg1 = "selectable: не выбран",
            arg2 = makeDefaultPlain(),
            arg3 = makeSelectable(),
            arg4 = true,
            arg5 = false,
            arg6 = false,
            arg7 = false,
        ),
        case(
            arg1 = "selectable: не выбран и нажат",
            arg2 = makePressedPlain(),
            arg3 = makeSelectable(),
            arg4 = true,
            arg5 = false,
            arg6 = true,
            arg7 = false,
        ),
        case(
            arg1 = "selectable: не выбран и выключен",
            arg2 = makeDisabledPlain(),
            arg3 = makeSelectable(),
            arg4 = false,
            arg5 = false,
            arg6 = false,
            arg7 = false,
        ),
        case(
            arg1 = "selectable: выбран",
            arg2 = makeSelectedDefaultPlain(),
            arg3 = makeSelectable(),
            arg4 = true,
            arg5 = true,
            arg6 = false,
            arg7 = false,
        ),
        case(
            arg1 = "selectable: выбран и нажат",
            arg2 = makeSelectedPressedPlain(),
            arg3 = makeSelectable(),
            arg4 = true,
            arg5 = true,
            arg6 = true,
            arg7 = false,
        ),
        case(
            arg1 = "selectable: выбран и выключен",
            arg2 = makeSelectedDisabledPlain(),
            arg3 = makeSelectable(),
            arg4 = false,
            arg5 = true,
            arg6 = false,
            arg7 = false,
        ),
    ) { name, expected, appearance, isEnabled, isSelected, isPressed, isFocused ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            appearance.toPlain(
                isEnabled = isEnabled,
                isSelected = isSelected,
                isPressed = isPressed,
                isFocused = isFocused,
            )
        }
    }

    withGivens(
        nameFn = { case -> "отклик на нажатие: ${case.arg1}" },
        case(
            arg1 = "plain",
            arg2 = PressFeedback.Default,
            arg3 = makeDefaultPlain(),
            arg4 = false,
        ),
        case(
            arg1 = "control",
            arg2 = PressFeedback.Ripple(fill = makePressedOverlay(), cornerRadius = CornerRadius.Custom(value = 2)),
            arg3 = makeControl(),
            arg4 = false,
        ),
        case(
            arg1 = "control: pressed без overlay",
            arg2 = PressFeedback.Default,
            arg3 = makeControlWithoutOverlay(),
            arg4 = false,
        ),
        case(
            arg1 = "selectable: не выбран",
            arg2 = PressFeedback.Ripple(fill = makePressedOverlay(), cornerRadius = CornerRadius.Custom(value = 2)),
            arg3 = makeSelectable(),
            arg4 = false,
        ),
        case(
            arg1 = "selectable: выбран",
            arg2 = PressFeedback.Ripple(
                fill = makeSelectedPressedOverlay(),
                cornerRadius = CornerRadius.Custom(value = 6),
            ),
            arg3 = makeSelectable(),
            arg4 = true,
        ),
        case(
            arg1 = "focusable",
            arg2 = PressFeedback.None,
            arg3 = makeFocusable(),
            arg4 = false,
        ),
    ) { name, expected, appearance, isSelected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            appearance.toPressFeedback(isSelected)
        }
    }

    withGivens(
        nameFn = { case -> "видимость фокуса, доступен: ${case.arg2}, в фокусе: ${case.arg3}" },
        case(
            arg1 = true,
            arg2 = true,
            arg3 = true,
        ),
        case(
            arg1 = false,
            arg2 = true,
            arg3 = false,
        ),
        case(
            arg1 = false,
            arg2 = false,
            arg3 = true,
        ),
        case(
            arg1 = false,
            arg2 = false,
            arg3 = false,
        ),
    ) { expected, isEnabled, isFocused ->
        shouldReturnTest(expected) {
            isFocusVisible(isEnabled, isFocused)
        }
    }
})
