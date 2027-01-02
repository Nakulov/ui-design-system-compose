package io.github.nakulov.uidesign.compose.container.arrangement

import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeChild
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeChildWithoutLayout
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeFixed
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeHug
import io.github.nakulov.uidesign.core.layout.definitions.position.pinned.LayoutPinReference
import io.github.nakulov.uidesign.core.layout.definitions.position.pinned.horizontal.LayoutPinHorizontal
import io.github.nakulov.uidesign.foundation.spacing.Spacing
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec

class ContainerMeasurePolicySpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val column = MeasuredContainer(makePackedColumn(), contentPadding = 12)

    withGivens(
        nameFn = { case -> case.arg1 },
        case(
            arg1 = "закреплён от края, поверх отступов",
            arg2 = makePinnedColumn(
                makeChild(
                    makeCloseLayout(),
                    Constraints(),
                    IntSize(width = 24, height = 24),
                ),
            ),
            arg3 = makePinnedColumnBounds(IntRect(IntOffset(x = 80, y = -4), IntSize(width = 24, height = 24))),
        ),
        case(
            arg1 = "закреплён от содержимого",
            arg2 = makePinnedColumn(
                makeChild(
                    makePinnedLayout(
                        width = makeFixed(size = 24),
                        horizontal = LayoutPinHorizontal.End(offset = Spacing.S),
                        relativeTo = LayoutPinReference.Content,
                    ),
                    Constraints(),
                    IntSize(width = 24, height = 24),
                ),
            ),
            arg3 = makePinnedColumnBounds(IntRect(IntOffset(x = 68, y = 8), IntSize(width = 24, height = 24))),
        ),
        case(
            arg1 = "закреплён и растянут между краями",
            arg2 = makePinnedColumn(
                makeChild(
                    makePinnedLayout(
                        width = makeHug(),
                        horizontal = LayoutPinHorizontal.Stretch(start = Spacing.S, end = Spacing.M),
                        relativeTo = LayoutPinReference.Edge,
                    ),
                    Constraints(minWidth = 104, maxWidth = 104),
                    IntSize(width = 104, height = 24),
                ),
            ),
            arg3 = makePinnedColumnBounds(IntRect(IntOffset(x = -4, y = -4), IntSize(width = 104, height = 24))),
        ),
        case(
            arg1 = "закреплён, fixed больше контейнера не сжимается",
            arg2 = makePinnedColumn(
                makeChild(
                    makePinnedLayout(
                        width = makeFixed(size = 200),
                        horizontal = LayoutPinHorizontal.End(offset = Spacing.S),
                        relativeTo = LayoutPinReference.Edge,
                    ),
                    Constraints(),
                    IntSize(width = 200, height = 24),
                ),
            ),
            arg3 = makePinnedColumnBounds(IntRect(IntOffset(x = -96, y = -4), IntSize(width = 200, height = 24))),
        ),
        case(
            arg1 = "ребёнок не применил modifier — в потоке по содержимому",
            arg2 = listOf(
                makeChildWithoutLayout(
                    Constraints(maxWidth = 300, maxHeight = 300),
                    IntSize(width = 20, height = 10),
                ),
            ),
            arg3 = listOf(
                IntRect(IntOffset.Zero, IntSize(width = 20, height = 10)),
                IntRect(IntOffset.Zero, IntSize(width = 20, height = 10)),
            ),
        ),
        case(
            arg1 = "детей нет — содержимое пустое",
            arg2 = emptyList(),
            arg3 = listOf(IntRect.Zero),
        ),
    ) { _, children, expected ->
        shouldReturnTest(expected) {
            column.getBounds(children)
        }
    }
})
