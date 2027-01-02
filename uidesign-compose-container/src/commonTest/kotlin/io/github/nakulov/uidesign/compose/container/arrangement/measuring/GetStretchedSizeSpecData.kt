package io.github.nakulov.uidesign.compose.container.arrangement.measuring

private const val SMALL_CHILD = 20

fun makeMeasuredSizes(large: Int): List<Int> {
    return listOf(SMALL_CHILD, large)
}
