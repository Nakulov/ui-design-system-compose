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

    val measurer = OverlayMeasurer(horizontal = AxisAlignment.Center, vertical = AxisAlignment.End)

    withGivens(
        nameFn = { case -> "наложение: ${case.arg1}" },
        case(
            arg1 = "fill — по размеру остальных",
            arg2 = makeStretchedOverlay(),
            arg3 = makeStretchedOverlayPlacement(),
        ),
        case(
            arg1 = "min у fill больше остальных — по min",
            arg2 = makeMinOverlay(),
            arg3 = makeMinOverlayPlacement(),
        ),
        case(
            arg1 = "fill по ширине и fill по высоте — по размеру друг друга",
            arg2 = makeMutualOverlay(),
            arg3 = makeMutualOverlayPlacement(),
        ),
        case(
            arg1 = "только fill — всё доступное место",
            arg2 = makeFillOverlay(),
            arg3 = makeFillOverlayPlacement(),
        ),
        case(
            arg1 = "детей нет",
            arg2 = emptyList(),
            arg3 = ContainerPlacement(size = IntSize.Zero, offsets = emptyList()),
        ),
    ) { _, children, expected ->
        shouldReturnTest(expected) {
            measurer.createPlacement(children, Constraints(maxWidth = 300, maxHeight = 300))
        }
    }
})
