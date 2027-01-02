package io.github.nakulov.uidesign.compose.container.arrangement.distribution

private const val SMALL_CHILD = 20
private const val LARGE_CHILD = 30
private const val EQUAL_CHILD = 10
private const val START_OFFSET = 0
private const val SECOND_EQUAL_OFFSET = 33
private const val THIRD_EQUAL_OFFSET = 66
private const val LAST_EQUAL_OFFSET = 100

fun makeOffsets(first: Int, second: Int): List<Int> {
    return listOf(first, second)
}

fun makeSingleChildOffsets(): List<Int> {
    return listOf(START_OFFSET)
}

fun makeEqualChildOffsets(): List<Int> {
    return listOf(
        START_OFFSET,
        SECOND_EQUAL_OFFSET,
        THIRD_EQUAL_OFFSET,
        LAST_EQUAL_OFFSET,
    )
}

fun makeChildSizes(): List<Int> {
    return listOf(SMALL_CHILD, LARGE_CHILD)
}

fun makeSingleChildSizes(): List<Int> {
    return listOf(SMALL_CHILD)
}

fun makeEqualChildSizes(): List<Int> {
    return listOf(
        EQUAL_CHILD,
        EQUAL_CHILD,
        EQUAL_CHILD,
        EQUAL_CHILD,
    )
}
