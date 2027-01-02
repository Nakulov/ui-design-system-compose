package io.github.nakulov.uidesign.compose.container.arrangement.linear

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.kotest.core.spec.style.BehaviorSpec

class CreateFillSizesSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "${case.arg1}, место ${case.arg2}" },
        case(
            arg1 = "поровну",
            arg2 = 300,
            arg3 = listOf(makeFreeBounds(), makeFreeBounds()),
            arg4 = makeTwoFillSizes(first = 150, second = 150),
        ),
        case(
            arg1 = "max первого — остальное второму",
            arg2 = 300,
            arg3 = listOf(makeMaxBounds(max = 64), makeFreeBounds()),
            arg4 = makeTwoFillSizes(first = 64, second = 236),
        ),
        case(
            arg1 = "min первого — остальное второму",
            arg2 = 300,
            arg3 = listOf(makeMinBounds(min = 200), makeFreeBounds()),
            arg4 = makeTwoFillSizes(first = 200, second = 100),
        ),
        case(
            arg1 = "max у обоих — место остаётся",
            arg2 = 300,
            arg3 = listOf(makeMaxBounds(max = 64), makeMaxBounds(max = 64)),
            arg4 = makeTwoFillSizes(first = 64, second = 64),
        ),
        case(
            arg1 = "min не помещаются",
            arg2 = 300,
            arg3 = listOf(makeMinBounds(min = 200), makeMinBounds(min = 200)),
            arg4 = makeTwoFillSizes(first = 200, second = 200),
        ),
        case(
            arg1 = "остаток от деления — первым",
            arg2 = 101,
            arg3 = makeThreeFreeBounds(),
            arg4 = makeThreeFillSizes(
                first = 34,
                second = 34,
                third = 33,
            ),
        ),
        case(
            arg1 = "места нет",
            arg2 = -20,
            arg3 = listOf(makeFreeBounds(), makeFreeBounds()),
            arg4 = makeTwoFillSizes(first = 0, second = 0),
        ),
    ) { _, space, bounds, expected ->
        shouldReturnTest(expected) {
            createFillSizes(space, bounds)
        }
    }
})
