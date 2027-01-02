package io.github.nakulov.uidesign.compose.container.arrangement.distribution

import io.github.nakulov.uidesign.compose.container.arrangement.alignment.AxisAlignment

internal sealed interface AxisDistribution {

    val gap: Int

    fun getOffsets(space: Int, sizes: List<Int>): List<Int>

    data class Packed(
        override val gap: Int,
        val position: AxisAlignment,
    ) : AxisDistribution {

        override fun getOffsets(space: Int, sizes: List<Int>): List<Int> {
            val occupied = sizes.sum() + gap * (sizes.size - 1)
            val start = position.getOffset(space, size = occupied)
            return List(sizes.size) { index ->
                val previous = sizes.take(index)
                start + previous.sum() + gap * index
            }
        }
    }

    data object SpaceBetween : AxisDistribution {

        override val gap: Int = 0

        override fun getOffsets(space: Int, sizes: List<Int>): List<Int> {
            val free = (space - sizes.sum()).coerceAtLeast(minimumValue = 0)
            val gapCount = (sizes.size - 1).coerceAtLeast(minimumValue = 1)
            return List(sizes.size) { index ->
                val previous = sizes.take(index)
                // Делится накопленное место, а не один промежуток: иначе остаток от деления сдвинул бы последний от
                // края.
                previous.sum() + free * index / gapCount
            }
        }
    }
}
