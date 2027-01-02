package io.github.nakulov.uidesign.compose.container.arrangement.linear

import androidx.compose.ui.unit.Constraints
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.kotest.core.spec.style.BehaviorSpec

class CreateLineRangesSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "место ${case.arg1}, промежуток 10, дети ${case.arg2}" },
        case(
            arg1 = 100,
            arg2 = makeWrappedSizes(),
            arg3 = listOf(0..1, 2..2),
        ),
        case(
            arg1 = 99,
            arg2 = makeWrappedSizes(),
            arg3 = listOf(0..0, 1..2),
        ),
        case(
            arg1 = 100,
            arg2 = makeOversizedSizes(),
            arg3 = makeSeparateRanges(),
        ),
        case(
            arg1 = Constraints.Infinity,
            arg2 = makeWrappedSizes(),
            arg3 = listOf(0..2),
        ),
        case(
            arg1 = 100,
            arg2 = emptyList(),
            arg3 = emptyList(),
        ),
    ) { space, sizes, expected ->
        shouldReturnTest(expected) {
            createLineRanges(
                space,
                gap = 10,
                sizes,
            )
        }
    }
})
