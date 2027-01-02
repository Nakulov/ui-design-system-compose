package io.github.nakulov.uidesign.compose.container.position

import androidx.compose.ui.unit.Density
import io.github.nakulov.uidesign.compose.core.spacing.toPx
import io.github.nakulov.uidesign.core.layout.definitions.position.pinned.horizontal.LayoutPinHorizontal

internal fun LayoutPinHorizontal.toAxisPin(density: Density): AxisPin {
    return when (this) {
        is LayoutPinHorizontal.Start -> AxisPin.Start(offset = offset.toPx(density))
        is LayoutPinHorizontal.Center -> AxisPin.Center(offset = offset.toPx(density))
        is LayoutPinHorizontal.End -> AxisPin.End(offset = offset.toPx(density))
        is LayoutPinHorizontal.Stretch -> AxisPin.Stretch(start = start.toPx(density), end = end.toPx(density))
    }
}
