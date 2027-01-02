package io.github.nakulov.uidesign.compose.container.arrangement.overlay

import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerHorizontalAlignment
import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerVerticalAlignment
import io.github.nakulov.uidesign.components.container.definitions.arrangement.ContainerArrangement
import io.github.nakulov.uidesign.compose.container.arrangement.MeasuredContainer
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec

class OverlayMeasurerSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val container = MeasuredContainer(
        ContainerArrangement.Overlay(
            horizontal = ContainerHorizontalAlignment.Center,
            vertical = ContainerVerticalAlignment.Bottom,
        ),
    )

    withGivens(
        nameFn = { case -> "наложение: ${case.arg1}" },
        case(
            arg1 = "fill — по размеру остальных",
            arg2 = makeStretchedOverlay(),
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
            arg2 = makeMinOverlay(),
            arg3 = listOf(
                IntRect(IntOffset(x = 0, y = 0), IntSize(width = 100, height = 60)),
                IntRect(IntOffset(x = 10, y = 20), IntSize(width = 80, height = 40)),
                IntRect(IntOffset(x = 0, y = 0), IntSize(width = 100, height = 60)),
                IntRect(IntOffset(x = 0, y = 50), IntSize(width = 100, height = 10)),
            ),
        ),
        case(
            arg1 = "fill по ширине и fill по высоте — по размеру друг друга",
            arg2 = makeMutualOverlay(),
            arg3 = listOf(
                IntRect(IntOffset(x = 0, y = 0), IntSize(width = 80, height = 30)),
                IntRect(IntOffset(x = 0, y = 0), IntSize(width = 80, height = 30)),
                IntRect(IntOffset(x = 0, y = 0), IntSize(width = 80, height = 30)),
            ),
        ),
        case(
            arg1 = "только fill — всё доступное место",
            arg2 = makeFillOverlay(),
            arg3 = listOf(
                IntRect(IntOffset(x = 0, y = 0), IntSize(width = 300, height = 300)),
                IntRect(IntOffset(x = 0, y = 0), IntSize(width = 300, height = 300)),
            ),
        ),
        case(
            arg1 = "детей нет",
            arg2 = emptyList(),
            arg3 = listOf(IntRect.Zero),
        ),
    ) { _, children, expected ->
        shouldReturnTest(expected) {
            container.getBounds(children)
        }
    }
})
