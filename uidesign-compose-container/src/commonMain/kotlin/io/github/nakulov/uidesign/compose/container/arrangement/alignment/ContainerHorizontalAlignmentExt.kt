package io.github.nakulov.uidesign.compose.container.arrangement.alignment

import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerHorizontalAlignment

internal fun ContainerHorizontalAlignment.toAxisAlignment(): AxisAlignment {
    return when (this) {
        ContainerHorizontalAlignment.Start -> AxisAlignment.Start
        ContainerHorizontalAlignment.Center -> AxisAlignment.Center
        ContainerHorizontalAlignment.End -> AxisAlignment.End
    }
}
