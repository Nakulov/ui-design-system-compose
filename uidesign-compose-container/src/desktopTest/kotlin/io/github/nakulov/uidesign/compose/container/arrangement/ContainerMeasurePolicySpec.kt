package io.github.nakulov.uidesign.compose.container.arrangement

import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.compose.core.layout.fillWidth
import io.github.nakulov.uidesign.core.layout.Layout
import io.github.nakulov.uidesign.core.layout.definitions.position.pinned.LayoutPinReference
import io.github.nakulov.uidesign.core.layout.definitions.position.pinned.horizontal.LayoutPinHorizontal
import io.github.nakulov.uidesign.foundation.spacing.Spacing
import io.kotest.core.spec.style.BehaviorSpec

class ContainerMeasurePolicySpec : BehaviorSpec({
    val columnScene = makePaddedScene(makePackedColumn())

    withGivens(
        nameFn = { case -> case.arg1 },
        case(
            arg1 = "закреплён от края, поверх отступов",
            arg2 = columnScene,
            arg3 = makePinnedColumn(makeCloseBlock()),
            arg4 = makePinnedColumnBounds(IntRect(IntOffset(x = 92, y = 8), IntSize(width = 24, height = 24))),
        ),
        case(
            arg1 = "закреплён от содержимого",
            arg2 = columnScene,
            arg3 = makePinnedColumn(
                makePinnedBlock(
                    width = makeFixed(size = 24),
                    horizontal = LayoutPinHorizontal.End(offset = Spacing.S),
                    relativeTo = LayoutPinReference.Content,
                ),
            ),
            arg4 = makePinnedColumnBounds(IntRect(IntOffset(x = 80, y = 20), IntSize(width = 24, height = 24))),
        ),
        case(
            arg1 = "закреплён и растянут между краями",
            arg2 = columnScene,
            arg3 = makePinnedColumn(
                makePinnedBlock(
                    width = makeHug(),
                    horizontal = LayoutPinHorizontal.Stretch(start = Spacing.S, end = Spacing.M),
                    relativeTo = LayoutPinReference.Edge,
                ),
            ),
            arg4 = makePinnedColumnBounds(IntRect(IntOffset(x = 8, y = 8), IntSize(width = 104, height = 24))),
        ),
        case(
            arg1 = "закреплён, fixed больше контейнера не сжимается",
            arg2 = columnScene,
            arg3 = makePinnedColumn(
                makePinnedBlock(
                    width = makeFixed(size = 200),
                    horizontal = LayoutPinHorizontal.End(offset = Spacing.S),
                    relativeTo = LayoutPinReference.Edge,
                ),
            ),
            arg4 = makePinnedColumnBounds(IntRect(IntOffset(x = -84, y = 8), IntSize(width = 200, height = 24))),
        ),
        case(
            arg1 = "письмо справа налево — строка начинается справа, закреплённый у конца — слева",
            arg2 = makeRightToLeftScene(makePackedRow()),
            arg3 = listOf(
                makeHugBlock(IntSize(width = 40, height = 50)),
                makeHugBlock(IntSize(width = 60, height = 50)),
                makeCloseBlock(),
            ),
            arg4 = listOf(
                IntRect(IntOffset(x = 0, y = 0), IntSize(width = 132, height = 74)),
                IntRect(IntOffset(x = 80, y = 12), IntSize(width = 40, height = 50)),
                IntRect(IntOffset(x = 12, y = 12), IntSize(width = 60, height = 50)),
                IntRect(IntOffset(x = 8, y = 8), IntSize(width = 24, height = 24)),
            ),
        ),
        case(
            arg1 = "вложенная строка во всю высоту рядом с текстом во всю ширину",
            arg2 = makePaddedScene(makePackedRow()),
            arg3 = listOf(makeBlock(IntSize(width = 100, height = 40), Layout.fillWidth), makeNestedRow()),
            arg4 = listOf(
                IntRect(IntOffset(x = 0, y = 0), IntSize(width = 300, height = 64)),
                IntRect(IntOffset(x = 12, y = 12), IntSize(width = 210, height = 40)),
                IntRect(IntOffset(x = 230, y = 12), IntSize(width = 58, height = 40)),
            ),
        ),
        case(
            arg1 = "baseline: вложенный контейнер — по своему первому тексту, закреплённая метка не в счёт",
            arg2 = makeBaselineScene(),
            arg3 = makeCardRow(),
            arg4 = makeCardRowBounds(),
        ),
        case(
            arg1 = "baseline: во вложенном контейнере текст только в закреплённой метке — нижним краем на линии",
            arg2 = makeBaselineScene(),
            arg3 = makeImageCardRow(),
            arg4 = makeImageCardRowBounds(),
        ),
        case(
            arg1 = "ребёнок не применил modifier — в потоке по содержимому",
            arg2 = columnScene,
            arg3 = listOf(makeChildWithoutModifier()),
            arg4 = listOf(IntRect(IntOffset.Zero, IntSize(width = 44, height = 34)), IntRect.Zero),
        ),
        case(
            arg1 = "детей нет — размер равен отступам",
            arg2 = columnScene,
            arg3 = emptyList(),
            arg4 = listOf(IntRect(IntOffset.Zero, IntSize(width = 24, height = 24))),
        ),
    ) { _, scene, children, expected ->
        shouldReturnTest(expected) {
            scene.getBounds(children)
        }
    }
})
