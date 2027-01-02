package io.github.nakulov.uidesign.compose.container.arrangement

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.nakulov.uidesign.components.container.definitions.arrangement.ContainerArrangement
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot

private const val MAX_SIZE = 300

// Исключение KT-TEST-6: ContainerMeasurePolicy отдаёт размер и места детей только вызовами layout и placeRelative из
// Compose. Класс собирает их в список, который сравнивается с ожидаемым целиком.
class MeasuredContainer(
    private val arrangement: ContainerArrangement,
    private val constraints: Constraints = Constraints(maxWidth = MAX_SIZE, maxHeight = MAX_SIZE),
    private val contentPadding: Int = 0,
) {

    // Место содержимого, затем места детей в порядке слоёв. Ноль — начало содержимого: внутренний отступ применяет не
    // раскладка, а makePadding. Один dp — один пиксель.
    fun getBounds(children: List<Measurable>): List<IntRect> {
        val bounds = mutableListOf<IntRect>()
        val policy = ContainerMeasurePolicy(arrangement, PaddingValues(contentPadding.dp))
        policy.measureChildren(
            createMeasureScope(bounds),
            children,
            constraints,
        )
        return bounds
    }

    private fun createMeasureScope(bounds: MutableList<IntRect>): MeasureScope {
        val placementScope = createPlacementScope(bounds)
        val placementConsumer = slot<Placeable.PlacementScope.() -> Unit>()
        return mockk {
            every { density } returns 1f
            every { layoutDirection } returns LayoutDirection.Ltr
            every { contentPadding.dp.roundToPx() } returns contentPadding
            every {
                layout(
                    width = any(),
                    height = any(),
                    alignmentLines = any(),
                    placementBlock = capture(placementConsumer),
                )
            } answers {
                bounds += IntRect(IntOffset.Zero, IntSize(width = firstArg(), height = secondArg()))
                placementConsumer.captured
                    .invoke(placementScope)
                mockk()
            }
        }
    }

    private fun createPlacementScope(bounds: MutableList<IntRect>): Placeable.PlacementScope {
        val placeable = slot<Placeable>()
        val offset = slot<IntOffset>()
        return mockk {
            every { capture(placeable).placeRelative(capture(offset), any()) } answers {
                val child = placeable.captured
                bounds += IntRect(offset.captured, IntSize(child.width, child.height))
            }
        }
    }
}

private fun ContainerMeasurePolicy.measureChildren(
    scope: MeasureScope,
    children: List<Measurable>,
    constraints: Constraints,
) {
    scope.measure(children, constraints)
}
