package io.github.nakulov.uidesign.compose.container.position

import androidx.compose.ui.unit.Density
import io.github.nakulov.uidesign.compose.core.spacing.toPx
import io.github.nakulov.uidesign.core.layout.definitions.position.pinned.vertical.LayoutPinVertical

internal fun LayoutPinVertical.toAxisPin(density: Density): AxisPin {
    return when (this) {
        is LayoutPinVertical.Top -> AxisPin.Start(offset = offset.toPx(density))
        is LayoutPinVertical.Center -> AxisPin.Center(offset = offset.toPx(density))
        is LayoutPinVertical.Bottom -> AxisPin.End(offset = offset.toPx(density))
        is LayoutPinVertical.Stretch -> AxisPin.Stretch(start = top.toPx(density), end = bottom.toPx(density))
    }
}
