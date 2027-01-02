package io.github.nakulov.uidesign.compose.container.arrangement.linear

import androidx.compose.foundation.gestures.Orientation
import io.github.nakulov.uidesign.compose.container.arrangement.alignment.AxisAlignment
import io.github.nakulov.uidesign.compose.container.arrangement.distribution.AxisDistribution

internal data class LinearArrangement(
    val orientation: Orientation,
    val isWrap: Boolean,
    val isBaseline: Boolean,
    val alignment: AxisAlignment,
    val distribution: AxisDistribution,
    val lineDistribution: AxisDistribution,
)
