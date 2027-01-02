package io.github.nakulov.uidesign.compose.container.arrangement.linear

private const val SMALL_CHILD = 30
private const val MEDIUM_CHILD = 40
private const val LARGE_CHILD = 50
private const val OVERSIZED_CHILD = 120

fun makeWrappedSizes(): List<Int> {
    return listOf(
        MEDIUM_CHILD,
        LARGE_CHILD,
        SMALL_CHILD,
    )
}

fun makeOversizedSizes(): List<Int> {
    return listOf(
        MEDIUM_CHILD,
        OVERSIZED_CHILD,
        SMALL_CHILD,
    )
}

fun makeSeparateRanges(): List<IntRange> {
    return listOf(
        0..0,
        1..1,
        2..2,
    )
}
