package io.github.nakulov.uidesign.compose.container.arrangement.alignment

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.kotest.core.spec.style.BehaviorSpec

class AxisAlignmentSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "ребёнок ${case.arg2}, место 100: ${case.arg1}" },
        case(
            arg1 = AxisAlignment.Start,
            arg2 = 30,
            arg3 = 0,
        ),
        case(
            arg1 = AxisAlignment.Center,
            arg2 = 30,
            arg3 = 35,
        ),
        case(
            arg1 = AxisAlignment.End,
            arg2 = 30,
            arg3 = 70,
        ),
        case(
            arg1 = AxisAlignment.Center,
            arg2 = 120,
            arg3 = -10,
        ),
        case(
            arg1 = AxisAlignment.End,
            arg2 = 120,
            arg3 = -20,
        ),
    ) { alignment, size, expected ->
        shouldReturnTest(expected) {
            alignment.getOffset(space = 100, size)
        }
    }
})
