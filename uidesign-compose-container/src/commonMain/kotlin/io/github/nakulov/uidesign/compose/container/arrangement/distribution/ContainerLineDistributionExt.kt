package io.github.nakulov.uidesign.compose.container.arrangement.distribution

import androidx.compose.ui.unit.Density
import io.github.nakulov.uidesign.components.container.definitions.distribution.line.ContainerLineDistribution
import io.github.nakulov.uidesign.compose.container.arrangement.alignment.AxisAlignment
import io.github.nakulov.uidesign.compose.core.spacing.toPx

// Положение группы строк задаёт alignment контейнера: своего у распределения строк нет.
internal fun ContainerLineDistribution.toAxisDistribution(
    alignment: AxisAlignment,
    density: Density,
): AxisDistribution {
    return when (this) {
        ContainerLineDistribution.SpaceBetween -> AxisDistribution.SpaceBetween
        is ContainerLineDistribution.Packed -> AxisDistribution.Packed(gap = gap.toPx(density), position = alignment)
    }
}
