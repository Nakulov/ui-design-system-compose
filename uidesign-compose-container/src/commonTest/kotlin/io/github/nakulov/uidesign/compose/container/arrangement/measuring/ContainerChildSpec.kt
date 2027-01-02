package io.github.nakulov.uidesign.compose.container.arrangement.measuring

import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.compose.core.layout.hug
import io.github.nakulov.uidesign.core.layout.Layout
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec

class ContainerChildSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val constraints = Constraints(maxWidth = 300, maxHeight = 200)
    val size = IntSize(width = 30, height = 20)

    shouldReturnTest(
        expected = Layout.hug,
        options = TestOptions(name = "ребёнок не применил modifier — в потоке по содержимому"),
    ) {
        ContainerChild(makeMeasurableWithoutLayout(), makeDensity()).layout
    }

    withGivens(
        nameFn = { case -> "базовая линия: ${case.arg1}" },
        case(
            arg1 = "у текста — своя",
            arg2 = makeTextChild(
                constraints,
                size,
                baseline = 15,
            ),
            arg3 = 15,
        ),
        case(
            arg1 = "без текста — нижний край",
            arg2 = makeHugChild(constraints, size),
            arg3 = 20,
        ),
    ) { _, child, expected ->
        shouldReturnTest(expected) {
            child.measure(maxWidth = 300, maxHeight = 200)
            child.baseline
        }
    }

    withGivens(
        nameFn = { case -> "место ребёнка: ${case.arg1}" },
        case(
            arg1 = "fixed не ограничено",
            arg2 = makeFixed(size = 400),
            arg3 = Constraints(maxHeight = 200),
        ),
        case(
            arg1 = "min больше места",
            arg2 = makeMinFill(min = 400),
            arg3 = Constraints(maxWidth = 400, maxHeight = 200),
        ),
    ) { _, width, expectedConstraints ->
        val child = makeChild(
            Layout(width = width, height = makeHug()),
            expectedConstraints,
            IntSize(width = 400, height = 20),
        )
        shouldReturnTest(expected = 400) {
            child.measure(maxWidth = 300, maxHeight = 200)
            child.width
        }
    }
})
