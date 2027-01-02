package io.github.nakulov.uidesign.compose.core.size

import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.foundation.size.Size
import io.kotest.core.spec.style.BehaviorSpec

class SizeExtSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "размер: ${case.arg2}" },
        case(arg1 = 32.dp, arg2 = Size.M),
        case(arg1 = 100.dp, arg2 = Size.Custom(value = 100)),
    ) { expected, size ->
        shouldReturnTest(expected) {
            size.toDp()
        }
    }

    withGivens(
        nameFn = { case -> "размер в пикселях: ${case.arg1}" },
        case(
            arg1 = "целое число пикселей",
            arg2 = Size.M,
            arg3 = 2f,
            arg4 = 64,
        ),
        case(
            arg1 = "7,875 — округление вверх",
            arg2 = Size.Custom(value = 3),
            arg3 = 2.625f,
            arg4 = 8,
        ),
    ) { _, size, density, expected ->
        shouldReturnTest(expected) {
            size.toPx(Density(density))
        }
    }
})
