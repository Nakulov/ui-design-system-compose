package io.github.nakulov.uidesign.compose.container.arrangement

import androidx.compose.foundation.gestures.Orientation

internal data class LinearArrangement(
    val orientation: Orientation,
    val isWrap: Boolean,
    val isBaseline: Boolean,
    val alignment: AxisAlignment,
    val distribution: AxisDistribution,
    val lineDistribution: AxisDistribution,
)
