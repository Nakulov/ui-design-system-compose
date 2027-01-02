package io.github.nakulov.uidesign.compose.container.arrangement.linear

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import io.github.nakulov.uidesign.compose.container.arrangement.distribution.AxisDistribution
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.ContainerChild
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.ContainerMeasurer
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.ContainerPlacement
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.getStretchedSize

internal class LinearMeasurer(
    private val arrangement: LinearArrangement,
) : ContainerMeasurer {

    private val isHorizontal: Boolean = arrangement.orientation == Orientation.Horizontal
    private val distribution: AxisDistribution = arrangement.distribution
    private val lineDistribution: AxisDistribution = arrangement.lineDistribution

    override fun createPlacement(children: List<ContainerChild>, constraints: Constraints): ContainerPlacement {
        val widthRange = constraints.minWidth..constraints.maxWidth
        val heightRange = constraints.minHeight..constraints.maxHeight
        val mainRange = if (isHorizontal) widthRange else heightRange
        val crossRange = if (isHorizontal) heightRange else widthRange
        val linearChildren = children.map { child -> LinearChild(child, arrangement.orientation) }
        measureBeforeLines(
            linearChildren,
            mainRange.last,
            crossRange,
        )
        val lines = createLines(linearChildren, mainRange.last)
        lines.forEach { line -> line.measureMainFill(mainRange.last, crossRange.last) }
        measureWaiting(lines, crossRange)
        val mainSize = (lines.maxOfOrNull { line -> line.mainSize } ?: 0).coerceIn(mainRange)
        val crossSize = (lines.sumOf { line -> line.crossSize } + getLineGaps(lines)).coerceIn(crossRange)
        val lineOffsets = lineDistribution.getOffsets(crossSize, lines.map { line -> line.crossSize })
        return ContainerPlacement(
            size = if (isHorizontal) IntSize(mainSize, crossSize) else IntSize(crossSize, mainSize),
            offsets = lines.flatMapIndexed { index, line -> line.createOffsets(mainSize, lineOffsets[index]) },
        )
    }

    // Разбить детей на строки можно, только когда известен их размер вдоль оси. Кого измерить ещё рано, тому место
    // резервируется: второй раз измерить ребёнка Compose не даёт.
    private fun measureBeforeLines(
        children: List<LinearChild>,
        maxMain: Int,
        crossRange: IntRange,
    ) {
        val (reserved, measured) = children.partition { child -> child.isMainFill || child.isWaitingForCross }
        val (stretched, own) = measured.partition { child -> child.isCrossFill }
        val gaps = distribution.gap * (children.size - 1)
        val ownSpace = getReducedSpace(maxMain, reserved.sumOf { child -> child.reservedMain } + gaps)
        measureInOrder(
            own,
            ownSpace,
            crossRange.last,
        )
        val free = getReducedSpace(ownSpace, own.sumOf { child -> child.mainSize })
        val mutual = findMutual(
            reserved,
            stretched,
            isCrossKnown(own, crossRange),
        )
        if (isHorizontal && mutual.isNotEmpty()) {
            reserveInOrder(stretched, free)
        } else {
            // Размер вдоль оси нужен до деления места, поэтому точного размера строки такие дети не ждут.
            val stretchedCross = getStretchedCross(
                own = own,
                mutual = mutual,
                minCross = children.maxOfOrNull { child -> child.minCross } ?: 0,
                crossRange = crossRange,
            )
            measureInOrder(
                stretched,
                free,
                stretchedCross,
            )
        }
    }

    // Размер контейнера поперёк строкам переноса не подходит: их высота — по детям без fill, если такие есть.
    private fun isCrossKnown(own: List<LinearChild>, crossRange: IntRange): Boolean {
        return if (arrangement.isWrap) {
            isHorizontal && own.isNotEmpty()
        } else {
            crossRange.first == crossRange.last
        }
    }

    // Дети fill вдоль и fill поперёк ждут размер друг друга, измерить первым некого. Пример: в строке hug текст во
    // всю ширину рядом с кнопкой во всю высоту. Спрашивается ширина: высота текста без неё неизвестна.
    private fun findMutual(
        reserved: List<LinearChild>,
        stretched: List<LinearChild>,
        isCrossKnown: Boolean,
    ): List<LinearChild> {
        return if (isCrossKnown || stretched.isEmpty()) {
            emptyList()
        } else {
            reserved.filterNot { child -> child.isCrossFill }
        }
    }

    private fun getStretchedCross(
        own: List<LinearChild>,
        mutual: List<LinearChild>,
        minCross: Int,
        crossRange: IntRange,
    ): Int {
        val ownCross = if (own.isEmpty()) emptyList() else listOf(LinearLine(own, arrangement).getContentCross())
        return getStretchedSize(
            ownCross + mutual.map { child -> child.getContentWidth() },
            minCross,
            getLineCrossRange(crossRange),
        )
    }

    // Дети с известной шириной измеряются последними — по точной высоте строки.
    private fun reserveInOrder(children: List<LinearChild>, maxMain: Int) {
        var free = maxMain
        children.forEach { child ->
            child.reserveMain(minOf(child.getContentWidth(), free))
            free = getReducedSpace(free, child.reservedMain)
        }
    }

    private fun measureInOrder(
        children: List<LinearChild>,
        maxMain: Int,
        maxCross: Int,
    ) {
        var free = maxMain
        children.forEach { child ->
            child.maxMain = free
            child.measure(maxCross)
            free = getReducedSpace(free, child.mainSize)
        }
    }

    // При переносе каждому ребёнку доступна вся строка.
    private fun getReducedSpace(space: Int, occupied: Int): Int {
        return if (arrangement.isWrap || space == Constraints.Infinity) {
            space
        } else {
            (space - occupied).coerceAtLeast(minimumValue = 0)
        }
    }

    private fun createLines(children: List<LinearChild>, maxMain: Int): List<LinearLine> {
        if (!arrangement.isWrap) return listOf(LinearLine(children, arrangement))
        val ranges = createLineRanges(
            maxMain,
            distribution.gap,
            children.map { child -> getWrappedSize(child) },
        )
        return ranges.map { range -> LinearLine(children.slice(range), arrangement) }
    }

    private fun getWrappedSize(child: LinearChild): Int {
        return if (child.isMainFill) {
            // fill без места в строке переходит на новую, поэтому нужен хотя бы пиксель.
            child.reservedMain
                .coerceAtLeast(minimumValue = 1)
        } else if (child.isWaitingForCross) {
            child.reservedMain
        } else {
            child.mainSize
        }
    }

    private fun measureWaiting(lines: List<LinearLine>, crossRange: IntRange) {
        val lineRange = getLineCrossRange(crossRange)
        val (unknown, known) = lines.partition { line -> line.isCrossUnknown }
        known.forEach { line ->
            val size = line.getContentCross()
            line.measureWaiting(size.coerceIn(lineRange), lineRange)
        }
        val occupied = known.sumOf { line -> line.crossSize } + getLineGaps(lines)
        val sizes = createUnknownLineSizes(unknown, getFreeCross(crossRange.last, occupied))
        unknown.forEachIndexed { index, line -> line.measureWaiting(sizes[index], lineRange) }
    }

    // Строкам без своего размера достаётся поровну всё, что не заняли остальные, но не меньше min их детей.
    private fun createUnknownLineSizes(lines: List<LinearLine>, space: Int): List<Int> {
        return if (space == Constraints.Infinity) {
            lines.map { space }
        } else {
            createFillSizes(space, lines.map { line -> line.minCross..Constraints.Infinity })
        }
    }

    private fun getFreeCross(maxCross: Int, occupied: Int): Int {
        return if (maxCross == Constraints.Infinity) maxCross else maxCross - occupied
    }

    // Единственная строка без переноса занимает контейнер поперёк целиком, строки переноса — по содержимому.
    private fun getLineCrossRange(crossRange: IntRange): IntRange {
        return if (arrangement.isWrap) 0..crossRange.last else crossRange
    }

    private fun getLineGaps(lines: List<LinearLine>): Int {
        return lineDistribution.gap * (lines.size - 1)
    }
}
