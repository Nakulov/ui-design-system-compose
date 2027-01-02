package io.github.nakulov.uidesign.compose.container.arrangement

import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerHorizontalAlignment
import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerRowAlignment
import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerVerticalAlignment
import io.github.nakulov.uidesign.components.container.definitions.arrangement.ContainerArrangement
import io.github.nakulov.uidesign.components.container.definitions.distribution.horizontal.ContainerHorizontalDistribution
import io.github.nakulov.uidesign.components.container.definitions.distribution.line.ContainerLineDistribution
import io.github.nakulov.uidesign.components.container.definitions.distribution.vertical.ContainerVerticalDistribution
import io.github.nakulov.uidesign.foundation.spacing.Spacing

private const val NARROW_CHILD = 20
private const val WIDE_CHILD = 30

fun makeChildWidths(): List<Int> {
    return listOf(NARROW_CHILD, WIDE_CHILD)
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
