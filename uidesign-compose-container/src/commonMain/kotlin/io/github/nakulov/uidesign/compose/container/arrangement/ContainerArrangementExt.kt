package io.github.nakulov.uidesign.compose.container.arrangement

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.ui.unit.Density
import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerRowAlignment
import io.github.nakulov.uidesign.components.container.definitions.arrangement.ContainerArrangement
import io.github.nakulov.uidesign.components.container.definitions.distribution.line.ContainerLineDistribution
import io.github.nakulov.uidesign.compose.container.arrangement.alignment.AxisAlignment
import io.github.nakulov.uidesign.compose.container.arrangement.alignment.toAxisAlignment
import io.github.nakulov.uidesign.compose.container.arrangement.distribution.AxisDistribution
import io.github.nakulov.uidesign.compose.container.arrangement.distribution.toAxisDistribution
import io.github.nakulov.uidesign.compose.container.arrangement.linear.LinearArrangement
import io.github.nakulov.uidesign.compose.container.arrangement.linear.LinearMeasurer
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.ContainerMeasurer
import io.github.nakulov.uidesign.compose.container.arrangement.overlay.OverlayMeasurer
import io.github.nakulov.uidesign.compose.core.spacing.toPx

internal fun ContainerArrangement.createMeasurer(density: Density): ContainerMeasurer {
    return when (this) {
        is ContainerArrangement.Horizontal -> LinearMeasurer(toLinearArrangement(density))
        is ContainerArrangement.Vertical -> LinearMeasurer(toLinearArrangement(density))
        is ContainerArrangement.HorizontalWrap -> LinearMeasurer(toLinearArrangement(density))
        is ContainerArrangement.VerticalWrap -> LinearMeasurer(toLinearArrangement(density))
        is ContainerArrangement.Overlay -> OverlayMeasurer(horizontal.toAxisAlignment(), vertical.toAxisAlignment())
    }
}

internal fun ContainerArrangement.Horizontal.toLinearArrangement(density: Density): LinearArrangement {
    return createSingleLineArrangement(
        orientation = Orientation.Horizontal,
        isBaseline = alignment == ContainerRowAlignment.Baseline,
        alignment = alignment.toAxisAlignment(),
        distribution = distribution.toAxisDistribution(density),
    )
}

internal fun ContainerArrangement.Vertical.toLinearArrangement(density: Density): LinearArrangement {
    return createSingleLineArrangement(
        orientation = Orientation.Vertical,
        isBaseline = false,
        alignment = alignment.toAxisAlignment(),
        distribution = distribution.toAxisDistribution(density),
    )
}

internal fun ContainerArrangement.HorizontalWrap.toLinearArrangement(density: Density): LinearArrangement {
    return LinearArrangement(
        orientation = Orientation.Horizontal,
        isWrap = true,
        isBaseline = alignment == ContainerRowAlignment.Baseline,
        alignment = alignment.toAxisAlignment(),
        distribution = distribution.toAxisDistribution(density),
        lineDistribution = createLineDistribution(
            lineDistribution,
            alignment.toAxisAlignment(),
            density,
        ),
    )
}

internal fun ContainerArrangement.VerticalWrap.toLinearArrangement(density: Density): LinearArrangement {
    return LinearArrangement(
        orientation = Orientation.Vertical,
        isWrap = true,
        isBaseline = false,
        alignment = alignment.toAxisAlignment(),
        distribution = distribution.toAxisDistribution(density),
        lineDistribution = createLineDistribution(
            lineDistribution,
            alignment.toAxisAlignment(),
            density,
        ),
    )
}

// Ширина по ширинам детей, без раскладки. Полная раскладка на каждом уровне вложенности спрашивала бы и измеряла
// ребёнка заново, и работа удваивалась бы с каждым уровнем.
internal fun ContainerArrangement.getContentWidth(widths: List<Int>, density: Density): Int {
    return when (this) {
        is ContainerArrangement.Horizontal -> getRowWidth(widths, distribution.toAxisDistribution(density))

        is ContainerArrangement.HorizontalWrap -> getRowWidth(widths, distribution.toAxisDistribution(density))

        is ContainerArrangement.Vertical,
        is ContainerArrangement.VerticalWrap,
        is ContainerArrangement.Overlay,
        -> widths.maxOrNull() ?: 0
    }
}

private fun getRowWidth(widths: List<Int>, distribution: AxisDistribution): Int {
    val gapCount = (widths.size - 1).coerceAtLeast(minimumValue = 0)
    return widths.sum() + distribution.gap * gapCount
}

// Положение группы строк задаёт alignment контейнера: своего у распределения строк нет.
private fun createLineDistribution(
    distribution: ContainerLineDistribution,
    position: AxisAlignment,
    density: Density,
): AxisDistribution {
    return when (distribution) {
        ContainerLineDistribution.SpaceBetween -> AxisDistribution.SpaceBetween

        is ContainerLineDistribution.Packed -> AxisDistribution.Packed(
            gap = distribution.gap
                .toPx(density),
            position = position,
        )
    }
}

// Строка одна и занимает контейнер поперёк целиком, поэтому распределять строки не нужно.
private fun createSingleLineArrangement(
    orientation: Orientation,
    isBaseline: Boolean,
    alignment: AxisAlignment,
    distribution: AxisDistribution,
): LinearArrangement {
    return LinearArrangement(
        orientation = orientation,
        isWrap = false,
        isBaseline = isBaseline,
        alignment = alignment,
        distribution = distribution,
        lineDistribution = AxisDistribution.Packed(gap = 0, position = AxisAlignment.Start),
    )
}
