package io.github.nakulov.uidesign.compose.container.arrangement

import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.compose.core.layout.fillWidth
import io.github.nakulov.uidesign.core.layout.Layout
import io.kotest.core.spec.style.BehaviorSpec

// Только то, что зависит от самого Compose: письмо справа налево и вложенный контейнер. Расчёт — в
// ContainerMeasurePolicySpec.
class ContainerMeasurePolicySceneSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> case.arg1 },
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
    ) { _, scene, children, expected ->
        shouldReturnTest(expected) {
            scene.getBounds(children)
        }
    }
})
