package io.github.nakulov.uidesign.compose.core.layout

import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.nakulov.uidesign.core.layout.Layout
import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutDimension
import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutSizing
import io.github.nakulov.uidesign.core.layout.definitions.position.LayoutPosition
import io.github.nakulov.uidesign.core.layout.definitions.position.pinned.horizontal.LayoutPinHorizontal
import io.github.nakulov.uidesign.core.layout.definitions.position.pinned.vertical.LayoutPinVertical
import io.github.nakulov.uidesign.foundation.spacing.Spacing

fun makeWidthLayout(width: LayoutDimension): Layout {
    return Layout(width = width, height = LayoutDimension(sizing = LayoutSizing.Hug))
}

fun makeHeightLayout(height: LayoutDimension): Layout {
    return Layout(width = LayoutDimension(sizing = LayoutSizing.Hug), height = height)
}

fun makeHugWidthModifier(): Modifier {
    return Modifier.widthIn(min = 0.dp, max = Dp.Infinity)
}

fun makePinnedLayout(): Layout {
    return Layout(
        width = LayoutDimension(sizing = LayoutSizing.Fill),
        height = LayoutDimension(sizing = LayoutSizing.Hug),
        position = LayoutPosition.Pinned(
            horizontal = LayoutPinHorizontal.End(offset = Spacing.S),
            vertical = LayoutPinVertical.Top(offset = Spacing.S),
        ),
    )
}
