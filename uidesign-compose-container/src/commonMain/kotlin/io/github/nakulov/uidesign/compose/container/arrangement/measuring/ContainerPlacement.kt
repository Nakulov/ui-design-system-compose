package io.github.nakulov.uidesign.compose.container.arrangement.measuring

import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize

// offsets — места детей в том порядке, в котором их передали раскладке.
internal data class ContainerPlacement(
    val size: IntSize,
    val offsets: List<IntOffset>,
)
