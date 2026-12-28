package io.github.nakulov.uidesign.compose.core.appearance

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.kotest.core.spec.style.BehaviorSpec

class AppearanceStateSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "доступен: ${case.arg2}, нажат: ${case.arg3}" },
        case(
            arg1 = "Control: обычный вид",
            arg2 = true,
            arg3 = false,
            arg4 = makeDefaultPlain(),
        ),
        case(
            arg1 = "Control: вид нажатия",
            arg2 = true,
            arg3 = true,
            arg4 = makeActivePlain(),
        ),
        case(
            arg1 = "Control: вид недоступного",
            arg2 = false,
            arg3 = false,
            arg4 = makeDisabledPlain(),
        ),
        case(
            arg1 = "Control: недоступный важнее нажатия",
            arg2 = false,
            arg3 = true,
            arg4 = makeDisabledPlain(),
        ),
    ) { name, isEnabled, isPressed, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            makeControl().getPlain(isEnabled, isPressed)
        }
    }

    withGivens(
        nameFn = { case -> "доступен: ${case.arg2}, в фокусе: ${case.arg3}" },
        case(
            arg1 = "Focusable: обычный вид",
            arg2 = true,
            arg3 = false,
            arg4 = makeDefaultPlain(),
        ),
        case(
            arg1 = "Focusable: вид фокуса",
            arg2 = true,
            arg3 = true,
            arg4 = makeActivePlain(),
        ),
        case(
            arg1 = "Focusable: вид недоступного",
            arg2 = false,
            arg3 = false,
            arg4 = makeDisabledPlain(),
        ),
        case(
            arg1 = "Focusable: недоступный важнее фокуса",
            arg2 = false,
            arg3 = true,
            arg4 = makeDisabledPlain(),
        ),
    ) { name, isEnabled, isFocused, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            makeFocusable().getPlain(isEnabled, isFocused)
        }
    }

    withGivens(
        nameFn = { case -> "выбран: ${case.arg1}, доступен: ${case.arg2}, нажат: ${case.arg3}" },
        case(
            arg1 = false,
            arg2 = true,
            arg3 = false,
            arg4 = makeDefaultPlain(),
        ),
        case(
            arg1 = false,
            arg2 = true,
            arg3 = true,
            arg4 = makeActivePlain(),
        ),
        case(
            arg1 = false,
            arg2 = false,
            arg3 = false,
            arg4 = makeDisabledPlain(),
        ),
        case(
            arg1 = true,
            arg2 = true,
            arg3 = false,
            arg4 = makeSelectedPlain(),
        ),
        case(
            arg1 = true,
            arg2 = true,
            arg3 = true,
            arg4 = makeSelectedPressedPlain(),
        ),
        case(
            arg1 = true,
            arg2 = false,
            arg3 = false,
            arg4 = makeSelectedDisabledPlain(),
        ),
    ) { isSelected, isEnabled, isPressed, expected ->
        shouldReturnTest(expected) {
            makeSelectable().getPlain(
                isSelected,
                isEnabled,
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
