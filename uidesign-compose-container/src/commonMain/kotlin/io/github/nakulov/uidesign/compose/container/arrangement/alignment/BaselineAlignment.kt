package io.github.nakulov.uidesign.compose.container.arrangement.alignment

internal class BaselineAlignment(
    private val sizes: List<Int>,
    private val baselines: List<Int>,
) {

    // Самая высокая часть над базовой линией: на этом расстоянии от начала строки проходит общая линия.
    private val ascent: Int = baselines.maxOrNull() ?: 0

    fun getSize(): Int {
        return sizes.indices
            .maxOfOrNull { index -> ascent + sizes[index] - baselines[index] } ?: 0
    }

    fun getOffset(baseline: Int): Int {
        return ascent - baseline
    }
}
