package io.github.nakulov.uidesign.compose.container.arrangement.alignment

import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerRowAlignment

internal fun ContainerRowAlignment.toAxisAlignment(): AxisAlignment {
    return when (this) {
        // При baseline дети стоят по линии текста, а строки прижаты к верху.
        ContainerRowAlignment.Top, ContainerRowAlignment.Baseline -> AxisAlignment.Start

        ContainerRowAlignment.Center -> AxisAlignment.Center

        ContainerRowAlignment.Bottom -> AxisAlignment.End
    }
}
