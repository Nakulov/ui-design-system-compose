package io.github.nakulov.uidesign.compose.container.arrangement.linear

// Место, которое ребёнок fill не взял из-за max, получают остальные.
internal fun createFillSizes(space: Int, bounds: List<IntRange>): List<Int> {
    val share = findFillShare(space, bounds)
    val sizes = bounds.map { range -> share.coerceIn(range) }
    val remainder = (space - sizes.sum()).coerceAtLeast(minimumValue = 0)
    // Остаток от деления — по пикселю первым из тех, кто ещё может вырасти: иначе у края останется щель.
    val growing = bounds.indices
        .filter { index -> share in bounds[index] && share < bounds[index].last }
        .take(remainder)
    return sizes.mapIndexed { index, size ->
        if (index in growing) {
            size + 1
        } else {
            size
        }
    }
}

// Наибольшая доля, при которой дети помещаются. С ростом доли сумма размеров не убывает, поэтому подходит деление
// пополам.
private fun findFillShare(space: Int, bounds: List<IntRange>): Int {
    var low = 0
    var high = space.coerceAtLeast(minimumValue = 0)
    while (low < high) {
        val middle = high - (high - low) / 2
        val occupied = bounds.sumOf { range -> middle.coerceIn(range) }
        if (occupied <= space) {
            low = middle
        } else {
            high = middle - 1
        }
    }
    return low
}
