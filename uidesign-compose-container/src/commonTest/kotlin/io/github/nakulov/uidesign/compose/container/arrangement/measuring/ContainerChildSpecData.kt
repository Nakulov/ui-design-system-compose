package io.github.nakulov.uidesign.compose.container.arrangement.measuring

import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.LayoutIdParentData
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import io.github.nakulov.uidesign.compose.core.layout.fillWidth
import io.github.nakulov.uidesign.compose.core.layout.hug
import io.github.nakulov.uidesign.core.layout.Layout
import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutDimension
import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutSizing
import io.github.nakulov.uidesign.foundation.size.Size
import io.mockk.every
import io.mockk.mockk

private const val SECOND_MEASURE = "Ребёнок измерен второй раз"

fun makeFixed(size: Int): LayoutDimension {
    return LayoutDimension(sizing = LayoutSizing.Fixed(value = Size.Custom(value = size)))
}

fun makeHug(): LayoutDimension {
    return LayoutDimension(sizing = LayoutSizing.Hug)
}

fun makeFill(): LayoutDimension {
    return LayoutDimension(sizing = LayoutSizing.Fill)
}

fun makeMaxFill(max: Int): LayoutDimension {
    return LayoutDimension(sizing = LayoutSizing.Fill, max = Size.Custom(value = max))
}

fun makeMinFill(min: Int): LayoutDimension {
    return LayoutDimension(sizing = LayoutSizing.Fill, min = Size.Custom(value = min))
}

// Ребёнок знает один ответ: в месте constraints его размер — size, какой дал бы makeLayout. Другое место, второе
// измерение и вопрос о ширине роняют тест, поэтому спека проверяет и то, какое место раскладка дала ребёнку.
fun makeChild(
    layout: Layout,
    constraints: Constraints,
    size: IntSize,
): Measurable {
    val layoutIdData = makeLayoutIdData(layout)
    val placeable = makePlaceable(size, AlignmentLine.Unspecified)
    return mockk {
        every { parentData } returns layoutIdData
        every { measure(constraints) } returns placeable andThenThrows IllegalStateException(SECOND_MEASURE)
    }
}

fun makeHugChild(constraints: Constraints, size: IntSize): Measurable {
    return makeChild(
        Layout.hug,
        constraints,
        size,
    )
}

fun makeFillWidthChild(constraints: Constraints, size: IntSize): Measurable {
    return makeChild(
        Layout.fillWidth,
        constraints,
        size,
    )
}

// Ребёнок, ширину которого раскладка спрашивает до измерения.
fun makeAskedChild(
    layout: Layout,
    contentWidth: Int,
    constraints: Constraints,
    size: IntSize,
): Measurable {
    val layoutIdData = makeLayoutIdData(layout)
    val placeable = makePlaceable(size, AlignmentLine.Unspecified)
    return mockk {
        every { parentData } returns layoutIdData
        every { maxIntrinsicWidth(Constraints.Infinity) } returns contentWidth
        every { measure(constraints) } returns placeable andThenThrows IllegalStateException(SECOND_MEASURE)
    }
}

fun makeTextChild(
    constraints: Constraints,
    size: IntSize,
    baseline: Int,
): Measurable {
    val layoutIdData = makeLayoutIdData(Layout.hug)
    val placeable = makePlaceable(size, baseline)
    return mockk {
        every { parentData } returns layoutIdData
        every { measure(constraints) } returns placeable andThenThrows IllegalStateException(SECOND_MEASURE)
    }
}

// Компонент не применил modifier, поэтому своего Layout контейнеру не передал.
fun makeChildWithoutLayout(constraints: Constraints, size: IntSize): Measurable {
    val placeable = makePlaceable(size, AlignmentLine.Unspecified)
    return mockk {
        every { parentData } returns null
        every { measure(constraints) } returns placeable andThenThrows IllegalStateException(SECOND_MEASURE)
    }
}

private fun makeLayoutIdData(layout: Layout): LayoutIdParentData {
    return mockk {
        every { layoutId } returns layout
    }
}

private fun makePlaceable(size: IntSize, baseline: Int): Placeable {
    return mockk {
        every { width } returns size.width
        every { height } returns size.height
        every { this@mockk[FirstBaseline] } returns baseline
    }
}
