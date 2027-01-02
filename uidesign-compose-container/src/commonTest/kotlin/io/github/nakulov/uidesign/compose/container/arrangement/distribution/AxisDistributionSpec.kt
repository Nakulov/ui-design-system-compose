package io.github.nakulov.uidesign.compose.container.arrangement.distribution

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.compose.container.arrangement.alignment.AxisAlignment
import io.kotest.core.spec.style.BehaviorSpec

class AxisDistributionSpec : BehaviorSpec({
    val packedStart = AxisDistribution.Packed(gap = 10, position = AxisAlignment.Start)
    val packedCenter = AxisDistribution.Packed(gap = 10, position = AxisAlignment.Center)
    val packedEnd = AxisDistribution.Packed(gap = 10, position = AxisAlignment.End)

    withGivens(
        nameFn = { case -> "наименьший промежуток: ${case.arg1}" },
        case(arg1 = packedStart, arg2 = 10),
        case(arg1 = AxisDistribution.SpaceBetween, arg2 = 0),
    ) { distribution, expected ->
        shouldReturnTest(expected) {
            distribution.gap
        }
    }

    withGivens(
        nameFn = { case -> "место ${case.arg2}, дети ${case.arg3}: ${case.arg1}" },
        case(
            arg1 = packedStart,
            arg2 = 100,
            arg3 = makeChildSizes(),
            arg4 = makeOffsets(first = 0, second = 30),
        ),
        case(
            arg1 = packedCenter,
            arg2 = 100,
            arg3 = makeChildSizes(),
            arg4 = makeOffsets(first = 20, second = 50),
        ),
        case(
            arg1 = packedEnd,
            arg2 = 100,
            arg3 = makeChildSizes(),
            arg4 = makeOffsets(first = 40, second = 70),
        ),
        case(
            arg1 = AxisDistribution.SpaceBetween,
            arg2 = 100,
            arg3 = makeChildSizes(),
            arg4 = makeOffsets(first = 0, second = 70),
        ),
        case(
            arg1 = packedStart,
            arg2 = 40,
            arg3 = makeChildSizes(),
            arg4 = makeOffsets(first = 0, second = 30),
        ),
        case(
            arg1 = packedCenter,
            arg2 = 40,
            arg3 = makeChildSizes(),
            arg4 = makeOffsets(first = -10, second = 20),
        ),
        case(
            arg1 = packedEnd,
            arg2 = 40,
            arg3 = makeChildSizes(),
            arg4 = makeOffsets(first = -20, second = 10),
        ),
        case(
            arg1 = AxisDistribution.SpaceBetween,
            arg2 = 40,
            arg3 = makeChildSizes(),
            arg4 = makeOffsets(first = 0, second = 20),
        ),
        case(
            arg1 = AxisDistribution.SpaceBetween,
            arg2 = 110,
            arg3 = makeSingleChildSizes(),
            arg4 = makeSingleChildOffsets(),
        ),
        case(
            arg1 = AxisDistribution.SpaceBetween,
            arg2 = 110,
            arg3 = makeEqualChildSizes(),
            arg4 = makeEqualChildOffsets(),
        ),
        case(
            arg1 = AxisDistribution.SpaceBetween,
            arg2 = 110,
            arg3 = emptyList(),
            arg4 = emptyList(),
        ),
    ) { distribution, space, sizes, expected ->
        shouldReturnTest(expected) {
            distribution.getOffsets(space, sizes)
        }
    }
})
