package io.github.nakulov.uidesign.compose.container.arrangement.distribution

import androidx.compose.ui.unit.Density
import io.github.nakulov.uidesign.components.container.definitions.distribution.horizontal.ContainerHorizontalDistribution
import io.github.nakulov.uidesign.compose.container.arrangement.alignment.toAxisAlignment
import io.github.nakulov.uidesign.compose.core.spacing.toPx

internal fun ContainerHorizontalDistribution.toAxisDistribution(density: Density): AxisDistribution {
    return when (this) {
        ContainerHorizontalDistribution.SpaceBetween -> AxisDistribution.SpaceBetween

        is ContainerHorizontalDistribution.Packed -> AxisDistribution.Packed(
            gap = gap.toPx(density),
            position = position.toAxisAlignment(),
        )
    }
}
