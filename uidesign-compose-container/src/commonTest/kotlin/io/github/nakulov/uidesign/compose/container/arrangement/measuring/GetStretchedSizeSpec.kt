package io.github.nakulov.uidesign.compose.container.arrangement.measuring

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.kotest.core.spec.style.BehaviorSpec

class GetStretchedSizeSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "fill в месте 40..300, min ${case.arg3}: ${case.arg1}" },
        case(
            arg1 = "по самому большому из остальных",
            arg2 = makeMeasuredSizes(large = 80),
            arg3 = 0,
            arg4 = 80,
        ),
        case(
            arg1 = "остальные меньше min",
            arg2 = makeMeasuredSizes(large = 80),
            arg3 = 100,
            arg4 = 100,
        ),
        case(
            arg1 = "остальные меньше контейнера",
            arg2 = makeMeasuredSizes(large = 30),
            arg3 = 0,
            arg4 = 40,
        ),
        case(
            arg1 = "остальные больше места",
            arg2 = makeMeasuredSizes(large = 500),
            arg3 = 0,
            arg4 = 300,
        ),
        case(
            arg1 = "остальных нет",
            arg2 = emptyList(),
            arg3 = 100,
            arg4 = 300,
        ),
    ) { _, sizes, min, expected ->
        shouldReturnTest(expected) {
            getStretchedSize(
                sizes,
                min,
                range = 40..300,
            )
        }
    }
})
