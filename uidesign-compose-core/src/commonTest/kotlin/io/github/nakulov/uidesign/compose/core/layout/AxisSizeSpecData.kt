package io.github.nakulov.uidesign.compose.core.layout

import io.github.nakulov.uidesign.core.layout.LayoutDimension
import io.github.nakulov.uidesign.core.layout.LayoutSizing
import io.github.nakulov.uidesign.foundation.size.Size

const val PARENT_SIZE = 400
const val SMALL_SIBLING = 80
const val LARGE_SIBLING = 160

fun makeHug(): LayoutDimension {
    return LayoutDimension(sizing = LayoutSizing.Hug)
}

fun makeFill(): LayoutDimension {
    return LayoutDimension(sizing = LayoutSizing.Fill)
}

fun makeFixed(size: Int): LayoutDimension {
    return LayoutDimension(sizing = LayoutSizing.Fixed(value = Size.Custom(value = size)))
}

fun makeLooseParent(): AxisBounds {
    return AxisBounds(min = 0, max = PARENT_SIZE)
}

fun makeExactParent(): AxisBounds {
    return AxisBounds(min = PARENT_SIZE, max = PARENT_SIZE)
}
