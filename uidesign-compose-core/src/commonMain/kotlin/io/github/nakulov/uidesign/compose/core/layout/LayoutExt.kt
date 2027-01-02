package io.github.nakulov.uidesign.compose.core.layout

import io.github.nakulov.uidesign.core.layout.Layout
import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutDimension
import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutSizing
import io.github.nakulov.uidesign.foundation.size.Size

/** Ширина — всё доступное место, высота — по содержимому. */
public val Layout.Companion.fillWidth: Layout
    get() = Layout(
        width = LayoutDimension(sizing = LayoutSizing.Fill),
        height = LayoutDimension(sizing = LayoutSizing.Hug),
    )

/** Ширина — по содержимому, высота — всё доступное место. */
public val Layout.Companion.fillHeight: Layout
    get() = Layout(
        width = LayoutDimension(sizing = LayoutSizing.Hug),
        height = LayoutDimension(sizing = LayoutSizing.Fill),
    )

public val Layout.Companion.fill: Layout
    get() = Layout(
        width = LayoutDimension(sizing = LayoutSizing.Fill),
        height = LayoutDimension(sizing = LayoutSizing.Fill),
    )

public val Layout.Companion.hug: Layout
    get() = Layout(
        width = LayoutDimension(sizing = LayoutSizing.Hug),
        height = LayoutDimension(sizing = LayoutSizing.Hug),
    )

public fun Layout.Companion.makeSquare(size: Size): Layout {
    val side = LayoutDimension(sizing = LayoutSizing.Fixed(value = size))
    return Layout(width = side, height = side)
}
