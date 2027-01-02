package io.github.nakulov.uidesign.compose.container.arrangement

import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize

internal interface ContainerMeasurer {

    fun produceSize(children: List<ContainerChild>, constraints: Constraints): IntSize
}
