package io.github.nakulov.uidesign.compose.container.arrangement.linear

import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import io.github.nakulov.uidesign.compose.container.arrangement.alignment.AxisAlignment
import io.github.nakulov.uidesign.compose.container.arrangement.alignment.BaselineAlignment
import io.github.nakulov.uidesign.compose.container.arrangement.distribution.AxisDistribution

internal class LinearLine(
    private val children: List<LinearChild>,
    private val arrangement: LinearArrangement,
) {

    val mainSize: Int
        get() = children.sumOf { child -> child.mainSize } + gaps

    val minCross: Int
        get() = children.maxOfOrNull { child -> child.minCross } ?: 0

    // В строке только дети, которые сами ждут её размер поперёк.
    val isCrossUnknown: Boolean
        get() = children.all { child -> child.isWaitingForCross }

    var crossSize: Int = 0
        private set

    private val distribution: AxisDistribution = arrangement.distribution
    private val alignment: AxisAlignment = arrangement.alignment
    private val gaps: Int = distribution.gap * (children.size - 1)

    fun measureMainFill(maxMain: Int, maxCross: Int) {
        val (filling, others) = children.partition { child -> child.isMainFill }
        if (maxMain != Constraints.Infinity) {
            val occupied = others.sumOf { child ->
                if (child.isWaitingForCross) {
                    child.reservedMain
                } else {
                    child.mainSize
                }
            }
            createFillSizes(maxMain - gaps - occupied, filling.map { child -> child.mainBounds })
                .forEachIndexed { index, size -> filling[index].maxMain = size }
        }
        filling.filterNot { child -> child.isCrossFill }
            .forEach { child -> child.measure(maxCross) }
    }

    // Размер по измеренным детям. min тех, кто ещё ждёт, тоже учитывается: иначе они вышли бы за край строки.
    fun getContentCross(): Int {
        val measured = children.filterNot { child -> child.isWaitingForCross }
        return maxOf(getCrossSize(measured), minCross)
    }

    fun measureWaiting(maxCross: Int, crossRange: IntRange) {
        children.filter { child -> child.isWaitingForCross }
            .forEach { child -> child.measure(maxCross) }
        val size = if (isCrossUnknown) getCrossSize(children) else maxCross
        crossSize = size.coerceIn(crossRange)
    }

    fun createOffsets(mainSpace: Int, lineOffset: Int): List<IntOffset> {
        val mainOffsets = distribution.getOffsets(mainSpace, children.map { child -> child.mainSize })
        return children.mapIndexed { index, child ->
            child.createOffset(mainOffsets[index], crossOffset = lineOffset + getCrossOffset(child))
        }
    }

    private fun getCrossSize(measured: List<LinearChild>): Int {
        val size = measured.maxOfOrNull { child -> child.crossSize } ?: 0
        return if (arrangement.isBaseline) maxOf(size, createBaselineAlignment().getSize()) else size
    }

    private fun getCrossOffset(child: LinearChild): Int {
        // fill занимает строку целиком, выравнивать по линии нечего.
        return if (arrangement.isBaseline && !child.isCrossFill) {
            createBaselineAlignment().getOffset(child.baseline)
        } else {
            alignment.getOffset(crossSize, child.crossSize)
        }
    }

    private fun createBaselineAlignment(): BaselineAlignment {
        val aligned = children.filterNot { child -> child.isCrossFill }
        return BaselineAlignment(
            sizes = aligned.map { child -> child.crossSize },
            baselines = aligned.map { child -> child.baseline },
        )
    }
}
