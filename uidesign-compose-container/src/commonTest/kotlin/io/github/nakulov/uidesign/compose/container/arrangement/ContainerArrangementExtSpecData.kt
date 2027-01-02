package io.github.nakulov.uidesign.compose.container.arrangement

import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerHorizontalAlignment
import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerRowAlignment
import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerVerticalAlignment
import io.github.nakulov.uidesign.components.container.definitions.arrangement.ContainerArrangement
import io.github.nakulov.uidesign.components.container.definitions.distribution.horizontal.ContainerHorizontalDistribution
import io.github.nakulov.uidesign.components.container.definitions.distribution.line.ContainerLineDistribution
import io.github.nakulov.uidesign.components.container.definitions.distribution.vertical.ContainerVerticalDistribution
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.ContainerChild
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeChild
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeFixed
import io.github.nakulov.uidesign.core.layout.Layout
import io.github.nakulov.uidesign.foundation.spacing.Spacing

private const val NARROW_CHILD = 20
private const val WIDE_CHILD = 30

fun makeChildWidths(): List<Int> {
    return listOf(NARROW_CHILD, WIDE_CHILD)
}

// Размеры fixed, поэтому место у этих детей одно и то же при любой раскладке.
internal fun makeFixedChildren(): List<ContainerChild> {
    return listOf(
        makeChild(
            Layout(width = makeFixed(size = 150), height = makeFixed(size = 10)),
            Constraints(),
            IntSize(width = 150, height = 10),
        ),
        makeChild(
            Layout(width = makeFixed(size = 140), height = makeFixed(size = 20)),
            Constraints(),
            IntSize(width = 140, height = 20),
        ),
    )
}

fun makePackedRow(): ContainerArrangement {
    return ContainerArrangement.Horizontal(alignment = ContainerRowAlignment.Top, distribution = makePackedHorizontal())
}

fun makePackedWrapRow(): ContainerArrangement {
    return ContainerArrangement.HorizontalWrap(
        alignment = ContainerRowAlignment.Top,
        distribution = makePackedHorizontal(),
        lineDistribution = ContainerLineDistribution.SpaceBetween,
    )
}

fun makePackedColumn(): ContainerArrangement {
    return ContainerArrangement.Vertical(
        alignment = ContainerHorizontalAlignment.Start,
        distribution = makePackedVertical(),
    )
}

fun makePackedWrapColumn(): ContainerArrangement {
    return ContainerArrangement.VerticalWrap(
        alignment = ContainerHorizontalAlignment.Start,
        distribution = makePackedVertical(),
        lineDistribution = ContainerLineDistribution.SpaceBetween,
    )
}

fun makeCenterOverlay(): ContainerArrangement {
    return ContainerArrangement.Overlay(
        horizontal = ContainerHorizontalAlignment.Center,
        vertical = ContainerVerticalAlignment.Center,
    )
}

private fun makePackedHorizontal(): ContainerHorizontalDistribution {
    return ContainerHorizontalDistribution.Packed(gap = Spacing.S, position = ContainerHorizontalAlignment.Start)
}

private fun makePackedVertical(): ContainerVerticalDistribution {
    return ContainerVerticalDistribution.Packed(gap = Spacing.S, position = ContainerVerticalAlignment.Top)
}
