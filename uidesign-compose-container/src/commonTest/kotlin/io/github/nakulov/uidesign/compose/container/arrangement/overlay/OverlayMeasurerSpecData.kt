package io.github.nakulov.uidesign.compose.container.arrangement.overlay

import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeAskedChild
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeChild
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeFillWidthChild
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeHugChild
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeMinFill
import io.github.nakulov.uidesign.compose.core.layout.fill
import io.github.nakulov.uidesign.compose.core.layout.fillHeight
import io.github.nakulov.uidesign.core.layout.Layout

// Ребёнок 100 × 60 и три fill: по ширине, по высоте и по обеим осям.
fun makeStretchedOverlay(): List<Measurable> {
    return listOf(
        makeHugChild(Constraints(maxWidth = 300, maxHeight = 300), IntSize(width = 100, height = 60)),
        makeFillWidthChild(Constraints(maxWidth = 100, maxHeight = 300), IntSize(width = 100, height = 20)),
        makeAskedChild(
            layout = Layout.fillHeight,
            contentWidth = 40,
            constraints = Constraints(maxWidth = 300, maxHeight = 60),
            size = IntSize(width = 40, height = 60),
        ),
        makeChild(
            Layout.fill,
            Constraints(maxWidth = 100, maxHeight = 60),
            IntSize(width = 100, height = 60),
        ),
    )
}

// Ребёнок 80 × 40, fill с min 100 × 60 и fill по ширине.
fun makeMinOverlay(): List<Measurable> {
    return listOf(
        makeHugChild(Constraints(maxWidth = 300, maxHeight = 300), IntSize(width = 80, height = 40)),
        makeChild(
            Layout(width = makeMinFill(min = 100), height = makeMinFill(min = 60)),
            Constraints(maxWidth = 100, maxHeight = 60),
            IntSize(width = 100, height = 60),
        ),
        makeFillWidthChild(Constraints(maxWidth = 100, maxHeight = 300), IntSize(width = 100, height = 10)),
    )
}

// Ширину задаёт второй ребёнок, высоту — первый.
fun makeMutualOverlay(): List<Measurable> {
    return listOf(
        makeFillWidthChild(Constraints(maxWidth = 80, maxHeight = 300), IntSize(width = 80, height = 30)),
        makeAskedChild(
            layout = Layout.fillHeight,
            contentWidth = 80,
            constraints = Constraints(maxWidth = 300, maxHeight = 30),
            size = IntSize(width = 80, height = 30),
        ),
    )
}

fun makeFillOverlay(): List<Measurable> {
    return listOf(
        makeChild(
            Layout.fill,
            Constraints(maxWidth = 300, maxHeight = 300),
            IntSize(width = 300, height = 300),
        ),
    )
}
