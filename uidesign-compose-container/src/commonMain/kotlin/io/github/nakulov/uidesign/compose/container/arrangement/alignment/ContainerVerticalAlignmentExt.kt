package io.github.nakulov.uidesign.compose.container.arrangement.alignment

import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerVerticalAlignment

internal fun ContainerVerticalAlignment.toAxisAlignment(): AxisAlignment {
    return when (this) {
        ContainerVerticalAlignment.Top -> AxisAlignment.Start
        ContainerVerticalAlignment.Center -> AxisAlignment.Center
        ContainerVerticalAlignment.Bottom -> AxisAlignment.End
    }
}
