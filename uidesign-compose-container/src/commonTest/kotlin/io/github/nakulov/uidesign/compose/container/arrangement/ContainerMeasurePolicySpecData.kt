package io.github.nakulov.uidesign.compose.container.arrangement

import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeFixed
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeLayoutIdData
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeMeasurable
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeTextPlaceable
import io.github.nakulov.uidesign.compose.core.layout.hug
import io.github.nakulov.uidesign.core.layout.Layout
import io.github.nakulov.uidesign.core.layout.definitions.position.LayoutPosition
import io.github.nakulov.uidesign.core.layout.definitions.position.pinned.LayoutPinReference
import io.github.nakulov.uidesign.core.layout.definitions.position.pinned.horizontal.LayoutPinHorizontal
import io.github.nakulov.uidesign.core.layout.definitions.position.pinned.vertical.LayoutPinVertical
import io.github.nakulov.uidesign.foundation.spacing.Spacing
import io.mockk.every
import io.mockk.mockk

fun makeTextMeasurable(placeable: Placeable): Measurable {
    return makeMeasurable(
        Layout.hug,
        Constraints(maxWidth = 300, maxHeight = 300),
        placeable,
    )
}

fun makeCloseMeasurable(relativeTo: LayoutPinReference, placeable: Placeable): Measurable {
    return makeMeasurable(
        makeCloseLayout(relativeTo),
        Constraints(),
        placeable,
    )
}

fun makeClosePlaceable(): Placeable {
    return makeTextPlaceable(IntSize(width = 24, height = 24), baseline = 5)
}

fun makeIntrinsicText(width: Int): IntrinsicMeasurable {
    return makeIntrinsicMeasurable(Layout.hug, width)
}

fun makeIntrinsicClose(width: Int): IntrinsicMeasurable {
    return makeIntrinsicMeasurable(makeCloseLayout(LayoutPinReference.Edge), width)
}

private fun makeIntrinsicMeasurable(layout: Layout, width: Int): IntrinsicMeasurable {
    val layoutIdData = makeLayoutIdData(layout)
    return mockk {
        every { parentData } returns layoutIdData
        every { maxIntrinsicWidth(Constraints.Infinity) } returns width
    }
}

// Крестик 24 × 24 в правом верхнем углу, смещения — 8.
private fun makeCloseLayout(relativeTo: LayoutPinReference): Layout {
    return Layout(
        width = makeFixed(size = 24),
        height = makeFixed(size = 24),
        position = LayoutPosition.Pinned(
            horizontal = LayoutPinHorizontal.End(offset = Spacing.S),
            vertical = LayoutPinVertical.Top(offset = Spacing.S),
            relativeTo = relativeTo,
        ),
    )
}
