package io.github.nakulov.uidesign.compose.core.appearance

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.kotest.core.spec.style.BehaviorSpec

class AppearanceStateSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "доступен: ${case.arg1}, нажат или в фокусе: ${case.arg2}" },
        case(
            arg1 = true,
            arg2 = false,
            arg3 = makeDefaultPlain(),
        ),
        case(
            arg1 = true,
            arg2 = true,
            arg3 = makeActivePlain(),
        ),
        case(
            arg1 = false,
            arg2 = false,
            arg3 = makeDisabledPlain(),
        ),
        case(
            arg1 = false,
            arg2 = true,
            arg3 = makeDisabledPlain(),
        ),
    ) { isEnabled, isActive, expected ->
        shouldReturnTest(expected) {
            makeControl().getPlain(isEnabled, isPressed = isActive)
        }
        shouldReturnTest(expected) {
            makeFocusable().getPlain(isEnabled, isFocused = isActive)
        }
    }

    withGivens(
        nameFn = { case -> "выбран: ${case.arg1}, нажат: ${case.arg2}" },
        case(
            arg1 = false,
            arg2 = false,
            arg3 = makeDefaultPlain(),
        ),
        case(
            arg1 = true,
            arg2 = false,
            arg3 = makeSelectedPlain(),
        ),
        case(
            arg1 = true,
            arg2 = true,
            arg3 = makeSelectedPressedPlain(),
        ),
    ) { isSelected, isPressed, expected ->
        shouldReturnTest(expected) {
            makeSelectable().getPlain(
                isSelected,
                isEnabled = true,
                isPressed,
            )
        }
    }

    withGivens(
        nameFn = { case -> "обычный вид: ${case.arg1::class.simpleName}" },
        case(makeDefaultPlain()),
        case(makeControl()),
        case(makeFocusable()),
        case(makeSelectable()),
    ) { appearance ->
        shouldReturnTest(makeDefaultPlain()) {
            appearance.getDefaultPlain()
        }
    }
})
