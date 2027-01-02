package io.github.nakulov.uidesign.compose.core.spacing

import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.foundation.spacing.Spacing
import io.kotest.core.spec.style.BehaviorSpec

class SpacingExtSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "отступ: ${case.arg2}" },
        case(arg1 = 12.dp, arg2 = Spacing.M),
        case(arg1 = 100.dp, arg2 = Spacing.Custom(value = 100)),
    ) { expected, spacing ->
        shouldReturnTest(expected) {
            spacing.toDp()
        }
    }

    shouldReturnTest(expected = 24, options = TestOptions(name = "отступ в пикселях")) {
        Spacing.M.toPx(Density(density = 2f))
    }
})
