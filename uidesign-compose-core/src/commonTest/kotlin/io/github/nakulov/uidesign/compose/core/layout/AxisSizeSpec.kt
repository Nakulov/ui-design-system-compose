package io.github.nakulov.uidesign.compose.core.layout

import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.foundation.size.Size
import io.kotest.core.spec.style.BehaviorSpec

class AxisSizeSpec : BehaviorSpec({
    val density = Density(density = 2f)

    withGivens(
        nameFn = { case -> "свои границы: ${case.arg2}, родитель: ${case.arg3}" },
        case(
            arg1 = "hug — не больше родителя",
            arg2 = makeHug(),
            arg3 = makeLooseParent(),
            arg4 = AxisBounds(min = 0, max = PARENT_SIZE),
        ),
        case(
            arg1 = "hug не растягивается в точных границах",
            arg2 = makeHug(),
            arg3 = makeExactParent(),
            arg4 = AxisBounds(min = 0, max = PARENT_SIZE),
        ),
        case(
            arg1 = "hug с min и max",
            arg2 = makeHug().copy(min = Size.Custom(value = 10), max = Size.Custom(value = 60)),
            arg3 = makeLooseParent(),
            arg4 = AxisBounds(min = 20, max = 120),
        ),
        case(
            arg1 = "min больше места в родителе",
            arg2 = makeHug().copy(min = Size.Custom(value = 300)),
            arg3 = makeLooseParent(),
            arg4 = AxisBounds(min = 600, max = 600),
        ),
        case(
            arg1 = "fixed — в пикселях, место родителя не важно",
            arg2 = makeFixed(size = 50),
            arg3 = AxisBounds(min = 0, max = 30),
            arg4 = AxisBounds(min = 100, max = 100),
        ),
        case(
            arg1 = "fixed больше max",
            arg2 = makeFixed(size = 50).copy(max = Size.Custom(value = 40)),
            arg3 = makeLooseParent(),
            arg4 = AxisBounds(min = 80, max = 80),
        ),
        case(
            arg1 = "fixed меньше min",
            arg2 = makeFixed(size = 50).copy(min = Size.Custom(value = 60)),
            arg3 = makeLooseParent(),
            arg4 = AxisBounds(min = 120, max = 120),
        ),
        case(
            arg1 = "fill в точных границах",
            arg2 = makeFill(),
            arg3 = makeExactParent(),
            arg4 = makeExactParent(),
        ),
        case(
            arg1 = "fill без точных границ не растягивается",
            arg2 = makeFill(),
            arg3 = makeLooseParent(),
            arg4 = makeLooseParent(),
        ),
    ) { name, dimension, parent, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            density.getOwnBounds(dimension, parent)
        }
    }

    withGivens(
        nameFn = { case -> "размер fill: ${case.arg2}, родитель: ${case.arg3}, соседи: ${case.arg4}" },
        case(
            arg1 = "родитель задан точно — всё место",
            arg2 = makeFill(),
            arg3 = makeExactParent(),
            arg4 = listOf(SMALL_SIBLING),
            arg5 = PARENT_SIZE,
        ),
        case(
            arg1 = "родитель hug — самый большой сосед",
            arg2 = makeFill(),
            arg3 = makeLooseParent(),
            arg4 = listOf(SMALL_SIBLING, LARGE_SIBLING),
            arg5 = LARGE_SIBLING,
        ),
        case(
            arg1 = "сосед меньше min родителя",
            arg2 = makeFill(),
            arg3 = AxisBounds(min = 200, max = PARENT_SIZE),
            arg4 = listOf(SMALL_SIBLING),
            arg5 = 200,
        ),
        case(
            arg1 = "max ребёнка меньше места",
            arg2 = makeFill().copy(max = Size.Custom(value = 100)),
            arg3 = makeExactParent(),
            arg4 = emptyList(),
            arg5 = 200,
        ),
        case(
            arg1 = "min ребёнка больше места",
            arg2 = makeFill().copy(min = Size.Custom(value = 300)),
            arg3 = makeExactParent(),
            arg4 = emptyList(),
            arg5 = 600,
        ),
        case(
            arg1 = "соседей нет — по содержимому",
            arg2 = makeFill(),
            arg3 = makeLooseParent(),
            arg4 = emptyList(),
            arg5 = null,
        ),
    ) { name, dimension, parent, siblings, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            density.getFillSize(
                dimension,
                parent,
                siblings,
            )
        }
    }

    withGivens(
        nameFn = { case -> "корень экрана: ${case.arg2}, место: ${case.arg3}" },
        case(
            arg1 = "fill — всё место",
            arg2 = makeFill(),
            arg3 = makeLooseParent(),
            arg4 = makeExactParent(),
        ),
        case(
            arg1 = "hug — без изменений",
            arg2 = makeHug(),
            arg3 = makeLooseParent(),
            arg4 = makeLooseParent(),
        ),
        case(
            arg1 = "fill внутри прокрутки — без изменений",
            arg2 = makeFill(),
            arg3 = AxisBounds(min = 0, max = Constraints.Infinity),
            arg4 = AxisBounds(min = 0, max = Constraints.Infinity),
        ),
    ) { name, dimension, screen, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            density.getScreenBounds(dimension, screen)
        }
    }
})
