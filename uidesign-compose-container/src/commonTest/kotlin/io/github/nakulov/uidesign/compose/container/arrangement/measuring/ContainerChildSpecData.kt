package io.github.nakulov.uidesign.compose.container.arrangement.measuring

import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.LayoutIdParentData
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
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

fun makePlaceable(size: IntSize): Placeable {
    return makeTextPlaceable(size, AlignmentLine.Unspecified)
}

fun makeTextPlaceable(size: IntSize, baseline: Int): Placeable {
    return mockk {
        every { width } returns size.width
        every { height } returns size.height
        every { this@mockk[FirstBaseline] } returns baseline
    }
}

// Ребёнок знает один ответ: в месте constraints он становится placeable. Другое место, второе измерение и вопрос о
// ширине роняют тест, поэтому спека проверяет и то, какое место раскладка дала ребёнку.
fun makeMeasurable(
    layout: Layout,
    constraints: Constraints,
    placeable: Placeable,
): Measurable {
    val layoutIdData = makeLayoutIdData(layout)
    return mockk {
        every { parentData } returns layoutIdData
        every { measure(constraints) } returns placeable andThenThrows IllegalStateException(SECOND_MEASURE)
    }
}

// Компонент не применил modifier, поэтому своего Layout контейнеру не передал.
fun makeMeasurableWithoutLayout(): Measurable {
    return mockk {
        every { parentData } returns null
    }
}

internal fun makeChild(
    layout: Layout,
    constraints: Constraints,
    size: IntSize,
): ContainerChild {
    val measurable = makeMeasurable(
        layout,
        constraints,
        makePlaceable(size),
    )
    return ContainerChild(measurable, makeDensity())
}

internal fun makeHugChild(constraints: Constraints, size: IntSize): ContainerChild {
    return makeChild(
        Layout.hug,
        constraints,
        size,
    )
}

internal fun makeFillWidthChild(constraints: Constraints, size: IntSize): ContainerChild {
    return makeChild(
        Layout.fillWidth,
        constraints,
        size,
    )
}

internal fun makeTextChild(
    constraints: Constraints,
    size: IntSize,
    baseline: Int,
): ContainerChild {
    val measurable = makeMeasurable(
        Layout.hug,
        constraints,
        makeTextPlaceable(size, baseline),
    )
    return ContainerChild(measurable, makeDensity())
}

// Ребёнок, ширину которого раскладка спрашивает до измерения.
internal fun makeAskedChild(
    layout: Layout,
    contentWidth: Int,
    constraints: Constraints,
    size: IntSize,
): ContainerChild {
    val layoutIdData = makeLayoutIdData(layout)
    val placeable = makePlaceable(size)
    val measurable = mockk<Measurable> {
        every { parentData } returns layoutIdData
        every { maxIntrinsicWidth(Constraints.Infinity) } returns contentWidth
        every { measure(constraints) } returns placeable andThenThrows IllegalStateException(SECOND_MEASURE)
    }
    return ContainerChild(measurable, makeDensity())
}

// Один dp — один пиксель.
fun makeDensity(): Density {
    return Density(density = 1f)
}

fun makeLayoutIdData(layout: Layout): LayoutIdParentData {
    return mockk {
        every { layoutId } returns layout
    }
}
