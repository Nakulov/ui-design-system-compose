package io.github.nakulov.uidesign.compose.container.arrangement.measuring

// Размер ребёнка fill — по самому большому из остальных, но не меньше min. Опереться не на кого — всё доступное место.
internal fun getStretchedSize(
    sizes: List<Int>,
    min: Int,
    range: IntRange,
): Int {
    return sizes.maxOrNull()
        ?.coerceAtLeast(min)
        ?.coerceIn(range) ?: range.last
}
