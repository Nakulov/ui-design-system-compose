package io.github.nakulov.uidesign.compose.container.arrangement.distribution

import androidx.compose.ui.unit.Density
import io.github.nakulov.uidesign.components.container.definitions.distribution.vertical.ContainerVerticalDistribution
import io.github.nakulov.uidesign.compose.container.arrangement.alignment.toAxisAlignment
import io.github.nakulov.uidesign.compose.core.spacing.toPx

internal fun ContainerVerticalDistribution.toAxisDistribution(density: Density): AxisDistribution {
    return when (this) {
        ContainerVerticalDistribution.SpaceBetween -> AxisDistribution.SpaceBetween

        is ContainerVerticalDistribution.Packed -> AxisDistribution.Packed(
            gap = gap.toPx(density),
            position = position.toAxisAlignment(),
        )
    }
}
