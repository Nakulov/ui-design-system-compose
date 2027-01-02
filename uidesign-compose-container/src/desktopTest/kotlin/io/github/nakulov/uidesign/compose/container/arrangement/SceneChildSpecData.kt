package io.github.nakulov.uidesign.compose.container.arrangement

import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import io.github.nakulov.uidesign.compose.core.layout.hug
import io.github.nakulov.uidesign.core.layout.Layout
import androidx.compose.ui.layout.Layout as ComposeLayout

fun makeBlock(size: IntSize, layout: Layout): SceneChild {
    return SceneChild(layout) { modifier ->
        ComposeLayout(modifier) { _, constraints ->
            layout(constraints.constrainWidth(size.width), constraints.constrainHeight(size.height)) {
                // Внутри блока располагать нечего.
            }
        }
    }
}

fun makeHugBlock(size: IntSize): SceneChild {
    return makeBlock(size, Layout.hug)
}

fun makeText(size: IntSize, baseline: Int): SceneChild {
    return SceneChild(Layout.hug) { modifier ->
        ComposeLayout(modifier) { _, _ ->
            layout(
                size.width,
                size.height,
                mapOf(FirstBaseline to baseline),
            ) {
                // Внутри текста располагать нечего.
            }
        }
    }
}
