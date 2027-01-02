package io.github.nakulov.uidesign.compose.container.arrangement.overlay

import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.ContainerChild
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.ContainerPlacement
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeAskedChild
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeChild
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeFillWidthChild
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeHugChild
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeMinFill
import io.github.nakulov.uidesign.compose.core.layout.fill
import io.github.nakulov.uidesign.compose.core.layout.fillHeight
import io.github.nakulov.uidesign.core.layout.Layout

// Ребёнок 100 × 60 и три fill: по ширине, по высоте и по обеим осям.
internal fun makeStretchedOverlay(): List<ContainerChild> {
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

internal fun makeStretchedOverlayPlacement(): ContainerPlacement {
    return ContainerPlacement(
        size = IntSize(width = 100, height = 60),
        offsets = listOf(
            IntOffset.Zero,
            IntOffset(x = 0, y = 40),
            IntOffset(x = 30, y = 0),
            IntOffset.Zero,
        ),
    )
}

// Ребёнок 80 × 40, fill с min 100 × 60 и fill по ширине.
internal fun makeMinOverlay(): List<ContainerChild> {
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

internal fun makeMinOverlayPlacement(): ContainerPlacement {
    return ContainerPlacement(
        size = IntSize(width = 100, height = 60),
        offsets = listOf(
            IntOffset(x = 10, y = 20),
            IntOffset.Zero,
            IntOffset(x = 0, y = 50),
        ),
    )
}

// Ширину задаёт второй ребёнок, высоту — первый.
internal fun makeMutualOverlay(): List<ContainerChild> {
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

internal fun makeMutualOverlayPlacement(): ContainerPlacement {
    return ContainerPlacement(
        size = IntSize(width = 80, height = 30),
        offsets = listOf(IntOffset.Zero, IntOffset.Zero),
    )
}

// Ширина контейнера — 300. Второй ребёнок на вопрос о ширине не отвечает.
internal fun makeFixedWidthOverlay(): List<ContainerChild> {
    return listOf(
        makeFillWidthChild(Constraints(maxWidth = 300, maxHeight = 300), IntSize(width = 300, height = 30)),
        makeChild(
            Layout.fillHeight,
            Constraints(maxWidth = 300, maxHeight = 30),
            IntSize(width = 80, height = 30),
        ),
    )
}

internal fun makeFixedWidthOverlayPlacement(): ContainerPlacement {
    return ContainerPlacement(
        size = IntSize(width = 300, height = 30),
        offsets = listOf(IntOffset.Zero, IntOffset(x = 110, y = 0)),
    )
}

internal fun makeFillOverlay(): List<ContainerChild> {
    return listOf(
        makeChild(
            Layout.fill,
            Constraints(maxWidth = 300, maxHeight = 300),
            IntSize(width = 300, height = 300),
        ),
    )
}

internal fun makeFillOverlayPlacement(): ContainerPlacement {
    return ContainerPlacement(size = IntSize(width = 300, height = 300), offsets = listOf(IntOffset.Zero))
}
