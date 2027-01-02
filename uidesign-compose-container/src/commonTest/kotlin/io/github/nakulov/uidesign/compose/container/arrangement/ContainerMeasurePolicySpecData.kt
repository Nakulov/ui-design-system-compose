package io.github.nakulov.uidesign.compose.container.arrangement

import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeFixed
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeHugChild
import io.github.nakulov.uidesign.core.layout.Layout
import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutDimension
import io.github.nakulov.uidesign.core.layout.definitions.position.LayoutPosition
import io.github.nakulov.uidesign.core.layout.definitions.position.pinned.LayoutPinReference
import io.github.nakulov.uidesign.core.layout.definitions.position.pinned.horizontal.LayoutPinHorizontal
import io.github.nakulov.uidesign.core.layout.definitions.position.pinned.vertical.LayoutPinVertical
import io.github.nakulov.uidesign.foundation.spacing.Spacing

// Высота 24, верх — в 8 от края или содержимого.
fun makePinnedLayout(
    width: LayoutDimension,
    horizontal: LayoutPinHorizontal,
    relativeTo: LayoutPinReference,
): Layout {
    return Layout(
        width = width,
        height = makeFixed(size = 24),
        position = LayoutPosition.Pinned(
            horizontal = horizontal,
            vertical = LayoutPinVertical.Top(offset = Spacing.S),
            relativeTo = relativeTo,
        ),
    )
}

// Крестик 24 × 24 у правого верхнего края контейнера.
fun makeCloseLayout(): Layout {
    return makePinnedLayout(
        width = makeFixed(size = 24),
        horizontal = LayoutPinHorizontal.End(offset = Spacing.S),
        relativeTo = LayoutPinReference.Edge,
    )
}

// Колонка 100 × 50 с закреплённым ребёнком.
fun makePinnedColumn(pinned: Measurable): List<Measurable> {
    return listOf(
        makeHugChild(Constraints(maxWidth = 300, maxHeight = 300), IntSize(width = 100, height = 50)),
        pinned,
    )
}

fun makePinnedColumnBounds(pinned: IntRect): List<IntRect> {
    return listOf(
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 100, height = 50)),
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 100, height = 50)),
        pinned,
    )
}
