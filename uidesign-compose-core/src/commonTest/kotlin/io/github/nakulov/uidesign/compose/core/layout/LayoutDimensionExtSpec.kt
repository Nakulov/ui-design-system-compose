package io.github.nakulov.uidesign.compose.core.layout

import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutDimension
import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutSizing
import io.github.nakulov.uidesign.foundation.size.Size
import io.kotest.core.spec.style.BehaviorSpec

class LayoutDimensionExtSpec : BehaviorSpec({
    val density = Density(density = 2f)

    withGivens(
        nameFn = { case -> "занимает место родителя: ${case.arg1}" },
        case(arg1 = LayoutSizing.Fill, arg2 = true),
        case(arg1 = LayoutSizing.Hug, arg2 = false),
        case(arg1 = LayoutSizing.Fixed(value = Size.S), arg2 = false),
    ) { sizing, expected ->
        shouldReturnTest(expected) {
            LayoutDimension(sizing = sizing).isFill()
        }
    }

    withGivens(
        nameFn = { case -> "границы: ${case.arg1}" },
        case(arg1 = LayoutDimension(sizing = LayoutSizing.Fill), arg2 = 0..Constraints.Infinity),
        case(arg1 = LayoutDimension(sizing = LayoutSizing.Fill, min = Size.S), arg2 = 48..Constraints.Infinity),
        case(arg1 = LayoutDimension(sizing = LayoutSizing.Fill, max = Size.Xl3), arg2 = 0..128),
    ) { dimension, expected ->
        shouldReturnTest(expected) {
            dimension.toPxBounds(density)
        }
    }

    withGivens(
        nameFn = { case -> "заданный размер: ${case.arg1}" },
        case(arg1 = LayoutDimension(sizing = LayoutSizing.Hug), arg2 = null),
        case(arg1 = LayoutDimension(sizing = LayoutSizing.Fill), arg2 = null),
        case(arg1 = LayoutDimension(sizing = LayoutSizing.Fixed(value = Size.S)), arg2 = 48),
        case(arg1 = LayoutDimension(sizing = LayoutSizing.Fixed(value = Size.Xl3), max = Size.S), arg2 = 48),
    ) { dimension, expected ->
        shouldReturnTest(expected) {
            dimension.toFixedPx(density)
        }
    }
})
