package io.github.nakulov.uidesign.compose.core.layout

import androidx.compose.ui.Modifier
import io.github.nakulov.uidesign.core.layout.Layout
import io.github.nakulov.uidesign.core.layout.LayoutDimension
import io.github.nakulov.uidesign.foundation.size.Size

const val PLACE_SIZE = 400
const val FIXED_PARENT_SIZE = 200
const val WIDE_SIZE = 120
const val CHILD_SIZE = 80
const val SMALL_SIZE = 40

fun makeHugModifier(): Modifier {
    return makeModelModifier(makeHug(), makeHug())
}

fun makeWideHugModifier(min: Int): Modifier {
    val dimension = makeHug().copy(min = Size.Custom(value = min))
    return makeModelModifier(dimension, dimension)
}

fun makeFillModifier(): Modifier {
    return makeModelModifier(makeFill(), makeFill())
}

/** По ширине — fill, по высоте — hug. */
fun makeFillWidthModifier(): Modifier {
    return makeModelModifier(makeFill(), makeHug())
}

/** Ширина задана точно, по высоте — fill. */
fun makeFillHeightModifier(width: Int): Modifier {
    return makeModelModifier(makeFixed(width), makeFill())
}

fun makeFixedModifier(size: Int): Modifier {
    return makeModelModifier(makeFixed(size), makeFixed(size))
}

// То, что получает компонент: layout для родителя от RenderChild и свой размер от ComponentRoot.
private fun makeModelModifier(width: LayoutDimension, height: LayoutDimension): Modifier {
    val layout = Layout(width = width, height = height)
    return Modifier.withChildLayout(layout)
        .withComponentSize(layout)
}
