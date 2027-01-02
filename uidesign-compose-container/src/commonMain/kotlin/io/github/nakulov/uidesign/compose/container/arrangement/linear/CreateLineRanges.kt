package io.github.nakulov.uidesign.compose.container.arrangement.linear

// Ребёнок длиннее строки занимает её один.
internal fun createLineRanges(
    space: Int,
    gap: Int,
    sizes: List<Int>,
): List<IntRange> {
    val ranges = mutableListOf<IntRange>()
    var first = 0
    var occupied = 0
    sizes.forEachIndexed { index, size ->
        val extended = occupied + gap + size
        if (index == first) {
            occupied = size
        } else if (extended <= space) {
            occupied = extended
        } else {
            ranges += first..<index
            first = index
            occupied = size
        }
    }
    if (sizes.isNotEmpty()) ranges += first..sizes.lastIndex
    return ranges
}
