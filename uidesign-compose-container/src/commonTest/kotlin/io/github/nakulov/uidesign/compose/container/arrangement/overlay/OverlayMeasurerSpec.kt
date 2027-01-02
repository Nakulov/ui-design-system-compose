package io.github.nakulov.uidesign.compose.container.arrangement.overlay

import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.compose.container.arrangement.alignment.AxisAlignment
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.ContainerPlacement
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec

class OverlayMeasurerSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val hug = Constraints(maxWidth = 300, maxHeight = 300)
    val fixedWidth = Constraints(
        minWidth = 300,
        maxWidth = 300,
        maxHeight = 300,
    )
    val measurer = OverlayMeasurer(horizontal = AxisAlignment.Center, vertical = AxisAlignment.End)

    withGivens(
        nameFn = { case -> "наложение: ${case.arg1}" },
        case(
            arg1 = "fill — по размеру остальных",
            arg2 = hug,
            arg3 = makeStretchedOverlay(),
            arg4 = makeStretchedOverlayPlacement(),
        ),
        case(
            arg1 = "min у fill больше остальных — по min",
            arg2 = hug,
            arg3 = makeMinOverlay(),
            arg4 = makeMinOverlayPlacement(),
        ),
        case(
            arg1 = "fill по ширине и fill по высоте — по размеру друг друга",
            arg2 = hug,
            arg3 = makeMutualOverlay(),
            arg4 = makeMutualOverlayPlacement(),
        ),
        case(
            arg1 = "fill по ширине и fill по высоте: ширина задана — у ребёнка не спрашивается",
            arg2 = fixedWidth,
            arg3 = makeFixedWidthOverlay(),
            arg4 = makeFixedWidthOverlayPlacement(),
        ),
        case(
            arg1 = "только fill — всё доступное место",
            arg2 = hug,
            arg3 = makeFillOverlay(),
            arg4 = makeFillOverlayPlacement(),
        ),
        case(
            arg1 = "детей нет",
            arg2 = hug,
            arg3 = emptyList(),
            arg4 = ContainerPlacement(size = IntSize.Zero, offsets = emptyList()),
        ),
    ) { _, constraints, children, expected ->
        shouldReturnTest(expected) {
            measurer.createPlacement(children, constraints)
        }
    }
})
