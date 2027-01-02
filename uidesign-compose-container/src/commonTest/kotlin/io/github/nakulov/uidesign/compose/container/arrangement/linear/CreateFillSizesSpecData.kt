package io.github.nakulov.uidesign.compose.container.arrangement.linear

import androidx.compose.ui.unit.Constraints

fun makeFreeBounds(): IntRange {
    return 0..Constraints.Infinity
}

fun makeMinBounds(min: Int): IntRange {
    return min..Constraints.Infinity
}

fun makeMaxBounds(max: Int): IntRange {
    return 0..max
}

fun makeThreeFreeBounds(): List<IntRange> {
    return listOf(
        makeFreeBounds(),
        makeFreeBounds(),
        makeFreeBounds(),
    )
}

fun makeTwoFillSizes(first: Int, second: Int): List<Int> {
    return listOf(first, second)
}

fun makeThreeFillSizes(
    first: Int,
    second: Int,
    third: Int,
): List<Int> {
    return listOf(
        first,
        second,
        third,
    )
}
