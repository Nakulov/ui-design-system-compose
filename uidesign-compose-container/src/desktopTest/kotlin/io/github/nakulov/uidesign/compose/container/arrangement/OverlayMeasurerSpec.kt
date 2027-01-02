package io.github.nakulov.uidesign.compose.container.arrangement

import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerHorizontalAlignment
import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerVerticalAlignment
import io.github.nakulov.uidesign.components.container.definitions.arrangement.ContainerArrangement
import io.github.nakulov.uidesign.compose.core.layout.fill
import io.github.nakulov.uidesign.compose.core.layout.fillHeight
import io.github.nakulov.uidesign.compose.core.layout.fillWidth
import io.github.nakulov.uidesign.core.layout.Layout
import io.kotest.core.spec.style.BehaviorSpec

class OverlayMeasurerSpec : BehaviorSpec({
    val scene = ContainerScene(
        ContainerArrangement.Overlay(
            horizontal = ContainerHorizontalAlignment.Center,
            vertical = ContainerVerticalAlignment.Bottom,
        ),
    )

    withGivens(
        nameFn = { case -> "наложение: ${case.arg1}" },
        case(
            arg1 = "fill — по размеру остальных",
            arg2 = listOf(
                makeHugBlock(IntSize(width = 100, height = 60)),
                makeBlock(IntSize(width = 50, height = 20), Layout.fillWidth),
                makeBlock(IntSize(width = 40, height = 20), Layout.fillHeight),
                makeBlock(IntSize.Zero, Layout.fill),
            ),
            arg3 = listOf(
                IntRect(IntOffset(x = 0, y = 0), IntSize(width = 100, height = 60)),
                IntRect(IntOffset(x = 0, y = 0), IntSize(width = 100, height = 60)),
                IntRect(IntOffset(x = 0, y = 40), IntSize(width = 100, height = 20)),
                IntRect(IntOffset(x = 30, y = 0), IntSize(width = 40, height = 60)),
                IntRect(IntOffset(x = 0, y = 0), IntSize(width = 100, height = 60)),
            ),
        ),
        case(
            arg1 = "min у fill больше остальных — по min",
            arg2 = listOf(
                makeHugBlock(IntSize(width = 80, height = 40)),
                makeBlock(IntSize.Zero, Layout(width = makeMinFill(min = 100), height = makeMinFill(min = 60))),
                makeBlock(IntSize(width = 0, height = 10), Layout.fillWidth),
            ),
            arg3 = listOf(
                IntRect(IntOffset(x = 0, y = 0), IntSize(width = 100, height = 60)),
                IntRect(IntOffset(x = 10, y = 20), IntSize(width = 80, height = 40)),
                IntRect(IntOffset(x = 0, y = 0), IntSize(width = 100, height = 60)),
                IntRect(IntOffset(x = 0, y = 50), IntSize(width = 100, height = 10)),
            ),
        ),
        case(
            arg1 = "fill по ширине и fill по высоте — по размеру друг друга",
            arg2 = listOf(
                makeBlock(IntSize(width = 50, height = 30), Layout.fillWidth),
                makeBlock(IntSize(width = 80, height = 20), Layout.fillHeight),
            ),
            arg3 = listOf(
                IntRect(IntOffset(x = 0, y = 0), IntSize(width = 80, height = 30)),
                IntRect(IntOffset(x = 0, y = 0), IntSize(width = 80, height = 30)),
                IntRect(IntOffset(x = 0, y = 0), IntSize(width = 80, height = 30)),
            ),
        ),
        case(
            arg1 = "только fill — всё доступное место",
            arg2 = listOf(makeBlock(IntSize.Zero, Layout.fill)),
            arg3 = makeFullBounds(IntSize(width = 300, height = 300)),
        ),
        case(
            arg1 = "детей нет",
            arg2 = emptyList(),
            arg3 = listOf(IntRect.Zero),
        ),
    ) { _, children, expected ->
        shouldReturnTest(expected) {
            scene.getBounds(children)
        }
    }
})
