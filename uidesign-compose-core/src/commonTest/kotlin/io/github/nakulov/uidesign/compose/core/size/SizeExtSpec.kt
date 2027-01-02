package io.github.nakulov.uidesign.compose.core.size

import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import io.github.nakulov.kotestkit.TestOptions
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

    shouldReturnTest(expected = 64, options = TestOptions(name = "размер в пикселях")) {
        Size.M.toPx(Density(density = 2f))
    }
})
