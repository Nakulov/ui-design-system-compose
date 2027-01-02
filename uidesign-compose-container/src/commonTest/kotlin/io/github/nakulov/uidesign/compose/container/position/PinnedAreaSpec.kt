package io.github.nakulov.uidesign.compose.container.position

import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.compose.core.layout.hug
import io.github.nakulov.uidesign.compose.core.layout.makeSquare
import io.github.nakulov.uidesign.core.layout.Layout
import io.github.nakulov.uidesign.foundation.size.Size
import io.kotest.core.spec.style.BehaviorSpec

class PinnedAreaSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "размер в области 100 × 50: ${case.arg1}" },
        case(
            arg1 = "по содержимому — не больше области",
            arg2 = Layout.hug,
            arg3 = makeEndPin(),
            arg4 = Constraints(maxWidth = 100, maxHeight = 50),
        ),
        case(
            arg1 = "по содержимому, min больше области",
            arg2 = makeMinLayout(),
            arg3 = makeEndPin(),
            arg4 = Constraints(maxWidth = 128, maxHeight = 50),
        ),
        case(
            arg1 = "растянут между сторонами",
            arg2 = Layout.hug,
            arg3 = makeStretchPin(),
            arg4 = Constraints.fixed(width = 76, height = 30),
        ),
        case(
            arg1 = "растянут, смещения больше области",
            arg2 = Layout.hug,
            arg3 = makeWideStretchPin(),
            arg4 = Constraints.fixed(width = 0, height = 0),
        ),
        case(
            arg1 = "растянут, max меньше места",
            arg2 = makeMaxLayout(),
            arg3 = makeStretchPin(),
            arg4 = Constraints.fixed(width = 48, height = 30),
        ),
        case(
            arg1 = "заданный размер не ограничен",
            arg2 = Layout.makeSquare(Size.Xl3),
            arg3 = makeStretchPin(),
            arg4 = Constraints(),
        ),
    ) { _, layout, pinned, expected ->
        shouldReturnTest(expected) {
            makeContentArea().getConstraints(layout, pinned)
        }
    }

    withGivens(
        nameFn = { case -> "место ${case.arg1}, размер ${case.arg4}" },
        case(
            arg1 = "у начала содержимого",
            arg2 = makeContentArea(),
            arg3 = makeStartPin(),
            arg4 = IntSize(width = 20, height = 10),
            arg5 = IntOffset(x = 8, y = 4),
        ),
        case(
            arg1 = "по центру содержимого",
            arg2 = makeContentArea(),
            arg3 = makeCenterPin(),
            arg4 = IntSize(width = 20, height = 10),
            arg5 = IntOffset(x = 48, y = 24),
        ),
        case(
            arg1 = "у конца содержимого",
            arg2 = makeContentArea(),
            arg3 = makeEndPin(),
            arg4 = IntSize(width = 20, height = 10),
            arg5 = IntOffset(x = 72, y = 36),
        ),
        case(
            arg1 = "между сторонами содержимого",
            arg2 = makeContentArea(),
            arg3 = makeStretchPin(),
            arg4 = IntSize(width = 76, height = 30),
            arg5 = IntOffset(x = 8, y = 4),
        ),
        case(
            arg1 = "у конца содержимого, выходит с незакреплённой стороны",
            arg2 = makeContentArea(),
            arg3 = makeEndPin(),
            arg4 = IntSize(width = 120, height = 10),
            arg5 = IntOffset(x = -28, y = 36),
        ),
        case(
            arg1 = "у начального края контейнера",
            arg2 = makeEdgeArea(),
            arg3 = makeStartPin(),
            arg4 = IntSize(width = 20, height = 10),
            arg5 = IntOffset(x = -2, y = -2),
        ),
        case(
            arg1 = "у конечного края контейнера",
            arg2 = makeEdgeArea(),
            arg3 = makeEndPin(),
            arg4 = IntSize(width = 20, height = 10),
            arg5 = IntOffset(x = 82, y = 42),
        ),
    ) { _, area, pinned, size, expected ->
        shouldReturnTest(expected) {
            area.getOffset(pinned, size)
        }
    }
})
