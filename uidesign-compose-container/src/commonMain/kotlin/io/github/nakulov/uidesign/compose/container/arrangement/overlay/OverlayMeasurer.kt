package io.github.nakulov.uidesign.compose.container.arrangement.overlay

import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.constrain
import io.github.nakulov.uidesign.compose.container.arrangement.alignment.AxisAlignment
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.ContainerChild
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.ContainerMeasurer
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.ContainerPlacement
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.getStretchedSize
import io.github.nakulov.uidesign.compose.core.layout.isFill
import io.github.nakulov.uidesign.core.layout.Layout

internal class OverlayMeasurer(
    private val horizontal: AxisAlignment,
    private val vertical: AxisAlignment,
) : ContainerMeasurer {

    override fun createPlacement(children: List<ContainerChild>, constraints: Constraints): ContainerPlacement {
        val widthRange = constraints.minWidth..constraints.maxWidth
        val heightRange = constraints.minHeight..constraints.maxHeight
        val minWidth = children.maxOfOrNull { child -> child.minWidth } ?: 0
        val minHeight = children.maxOfOrNull { child -> child.minHeight } ?: 0
        val (fillWidth, ownWidth) = children.partition { child -> isFillWidth(child.layout) }
        val (fillHeight, own) = ownWidth.partition { child -> isFillHeight(child.layout) }
        val (fillBoth, fillWidthOnly) = fillWidth.partition { child -> isFillHeight(child.layout) }
        // fill растягивается до размера, который задали остальные, поэтому измеряется после них.
        own.forEach { child -> child.measure(widthRange.last, heightRange.last) }
        // Дети fill по ширине и fill по высоте ждут размер друг друга: ширину вторых приходится спросить заранее.
        val isWidthAsked = fillWidthOnly.isNotEmpty() && widthRange.first != widthRange.last
        val askedWidths = if (isWidthAsked) fillHeight.map { child -> child.getContentWidth() } else emptyList()
        val width = getStretchedSize(
            own.map { child -> child.width } + askedWidths,
            minWidth,
            widthRange,
        )
        fillWidthOnly.forEach { child -> child.measure(width, heightRange.last) }
        val height = getStretchedSize(
            (own + fillWidthOnly).map { child -> child.height },
            minHeight,
            heightRange,
        )
        fillHeight.forEach { child -> child.measure(widthRange.last, height) }
        val measured = own + fillWidthOnly + fillHeight
        val fullWidth = getStretchedSize(
            measured.map { child -> child.width },
            minWidth,
            widthRange,
        )
        val fullHeight = getStretchedSize(
            measured.map { child -> child.height },
            minHeight,
            heightRange,
        )
        fillBoth.forEach { child -> child.measure(fullWidth, fullHeight) }
        val size = getSize(children, constraints)
        return ContainerPlacement(size = size, offsets = children.map { child -> createOffset(child, size) })
    }

    private fun isFillWidth(layout: Layout): Boolean {
        return layout.width
            .isFill()
    }

    private fun isFillHeight(layout: Layout): Boolean {
        return layout.height
            .isFill()
    }

    private fun getSize(children: List<ContainerChild>, constraints: Constraints): IntSize {
        val contentSize = IntSize(
            width = children.maxOfOrNull { child -> child.width } ?: 0,
            height = children.maxOfOrNull { child -> child.height } ?: 0,
        )
        return constraints.constrain(contentSize)
    }

    private fun createOffset(child: ContainerChild, size: IntSize): IntOffset {
        return IntOffset(
            x = horizontal.getOffset(size.width, child.width),
            y = vertical.getOffset(size.height, child.height),
        )
    }
}
