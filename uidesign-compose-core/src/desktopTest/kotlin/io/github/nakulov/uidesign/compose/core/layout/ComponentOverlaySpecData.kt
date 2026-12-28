package io.github.nakulov.uidesign.compose.core.layout

import androidx.compose.ui.Modifier
import io.github.nakulov.uidesign.core.layout.Layout
import io.github.nakulov.uidesign.core.layout.LayoutDimension
import io.github.nakulov.uidesign.foundation.size.Size

const val PLACE_SIZE = 400
const val FIXED_PARENT_SIZE = 200
const val CHILD_SIZE = 80

fun makeHugModifier(): Modifier {
    return makeModelModifier(makeHug())
}

fun makeWideHugModifier(min: Int): Modifier {
    return makeModelModifier(makeHug().copy(min = Size.Custom(value = min)))
}

fun makeFillModifier(): Modifier {
    return makeModelModifier(makeFill())
}

fun makeFixedModifier(size: Int): Modifier {
    return makeModelModifier(makeFixed(size))
}

// То, что получает компонент: layout для родителя от RenderChild и свой размер от ComponentRoot.
private fun makeModelModifier(dimension: LayoutDimension): Modifier {
    val layout = Layout(width = dimension, height = dimension)
    return Modifier.withChildLayout(layout)
        .withComponentSize(layout)
}
