package io.github.nakulov.uidesign.compose.container.position

import androidx.compose.ui.unit.Density
import io.github.nakulov.uidesign.core.layout.Layout
import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutDimension
import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutSizing
import io.github.nakulov.uidesign.core.layout.definitions.position.LayoutPosition
import io.github.nakulov.uidesign.core.layout.definitions.position.pinned.horizontal.LayoutPinHorizontal
import io.github.nakulov.uidesign.core.layout.definitions.position.pinned.vertical.LayoutPinVertical
import io.github.nakulov.uidesign.foundation.size.Size
import io.github.nakulov.uidesign.foundation.spacing.Spacing

private const val PIXEL_DENSITY = 2f

// Содержимое 100 × 50, при плотности 2 отступ 4 — 8 пикселей.
internal fun makeContentArea(): PinnedArea {
    return PinnedArea(
        horizontal = 0..100,
        vertical = 0..50,
        density = Density(PIXEL_DENSITY),
    )
}

// Закрепление от края контейнера: внутренний отступ на ребёнка не действует. Содержимое то же, 100 × 50, отступы
// контейнера — 10 по горизонтали и 6 по вертикали. Ноль — начало содержимого, поэтому край — в -10 и -6, и ребёнок со
// смещением 8 и 4 встаёт в -2 и -2, а не в 8 и 4, как от содержимого.
internal fun makeEdgeArea(): PinnedArea {
    return PinnedArea(
        horizontal = -10..110,
        vertical = -6..56,
        density = Density(PIXEL_DENSITY),
    )
}

fun makeStartPin(): LayoutPosition.Pinned {
    return LayoutPosition.Pinned(
        horizontal = LayoutPinHorizontal.Start(offset = Spacing.Xs),
        vertical = LayoutPinVertical.Top(offset = Spacing.Xs2),
    )
}

fun makeCenterPin(): LayoutPosition.Pinned {
    return LayoutPosition.Pinned(
        horizontal = LayoutPinHorizontal.Center(offset = Spacing.Xs),
        vertical = LayoutPinVertical.Center(offset = Spacing.Xs2),
    )
}

fun makeEndPin(): LayoutPosition.Pinned {
    return LayoutPosition.Pinned(
        horizontal = LayoutPinHorizontal.End(offset = Spacing.Xs),
        vertical = LayoutPinVertical.Bottom(offset = Spacing.Xs2),
    )
}

fun makeStretchPin(): LayoutPosition.Pinned {
    return LayoutPosition.Pinned(
        horizontal = LayoutPinHorizontal.Stretch(start = Spacing.Xs, end = Spacing.S),
        vertical = LayoutPinVertical.Stretch(top = Spacing.Xs2, bottom = Spacing.S),
    )
}

fun makeWideStretchPin(): LayoutPosition.Pinned {
    return LayoutPosition.Pinned(
        horizontal = LayoutPinHorizontal.Stretch(start = Spacing.Xl3, end = Spacing.Xl3),
        vertical = LayoutPinVertical.Stretch(top = Spacing.Xl3, bottom = Spacing.Xl3),
    )
}

fun makeMinLayout(): Layout {
    return Layout(
        width = LayoutDimension(sizing = LayoutSizing.Hug, min = Size.Xl3),
        height = LayoutDimension(sizing = LayoutSizing.Hug),
    )
}

fun makeMaxLayout(): Layout {
    return Layout(
        width = LayoutDimension(sizing = LayoutSizing.Hug, max = Size.S),
        height = LayoutDimension(sizing = LayoutSizing.Hug),
    )
}
