package io.github.nakulov.uidesign.compose.container.arrangement

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import io.github.nakulov.uidesign.components.container.definitions.arrangement.ContainerArrangement
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.ContainerChild
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.getLayout
import io.github.nakulov.uidesign.compose.container.position.PinnedArea
import io.github.nakulov.uidesign.compose.container.position.createEdgeArea
import io.github.nakulov.uidesign.core.layout.definitions.position.LayoutPosition
import io.github.nakulov.uidesign.core.layout.definitions.position.pinned.LayoutPinReference

// contentPadding — отступы самого контейнера: закреплённый ребёнок может отсчитывать место от его края, а не от
// содержимого. Свой Layout ребёнок передаёт через Modifier.layoutId.
internal class ContainerMeasurePolicy(
    private val arrangement: ContainerArrangement,
    private val contentPadding: PaddingValues,
) : MeasurePolicy {

    override fun MeasureScope.measure(measurables: List<Measurable>, constraints: Constraints): MeasureResult {
        val children = measurables.map { measurable -> ContainerChild(measurable, density = this) }
        val flowing = children.filter { child -> child.pinned == null }
        val placement = arrangement.createMeasurer(density = this)
            .createPlacement(flowing, constraints)
        val size = placement.size
        val flowingOffsets = flowing.zip(placement.offsets)
        // После размера контейнера: закреплённые дети на него не влияют.
        measurePinned(
            children,
            size,
            scope = this,
        )
        // После измерения: место у конечной стороны зависит от размера ребёнка.
        val pinnedOffsets = createPinnedOffsets(
            children,
            size,
            scope = this,
        )
        val offsets = (flowingOffsets + pinnedOffsets).toMap()
        // Compose сам берёт линию самого верхнего текста и ошибается дважды: считает закреплённых детей и принимает
        // «текста нет» у вложенного контейнера за самую верхнюю линию. Поэтому контейнер всегда задаёт линию сам.
        return layout(
            size.width,
            size.height,
            createTextLines(flowingOffsets),
        ) {
            // Порядок детей — порядок слоёв, в том числе для закреплённых. При письме справа налево placeRelative
            // отсчитывает место справа.
            children.forEach { child ->
                child.placeable
                    .placeRelative(offsets.getValue(child))
            }
        }
    }

    // Внешний контейнер спрашивает ширину, когда она нужна ему до измерения. Ответ по умолчанию раскладывал бы всех
    // детей заново.
    override fun IntrinsicMeasureScope.maxIntrinsicWidth(measurables: List<IntrinsicMeasurable>, height: Int): Int {
        val widths = measurables.filterNot { measurable -> isPinned(measurable) }
            .map { measurable -> measurable.maxIntrinsicWidth(Constraints.Infinity) }
        return arrangement.getContentWidth(widths, density = this)
    }

    private fun measurePinned(
        children: List<ContainerChild>,
        contentSize: IntSize,
        scope: MeasureScope,
    ) {
        children.forEach { child ->
            child.pinned
                ?.let { pinned ->
                    val area = createPinnedArea(
                        pinned.relativeTo,
                        contentSize,
                        scope,
                    )
                    child.measure(area.getConstraints(child.layout, pinned))
                }
        }
    }

    private fun createPinnedOffsets(
        children: List<ContainerChild>,
        contentSize: IntSize,
        scope: MeasureScope,
    ): List<Pair<ContainerChild, IntOffset>> {
        return children.mapNotNull { child ->
            child.pinned
                ?.let { pinned ->
                    val area = createPinnedArea(
                        pinned.relativeTo,
                        contentSize,
                        scope,
                    )
                    child to area.getOffset(pinned, IntSize(child.width, child.height))
                }
        }
    }

    private fun createPinnedArea(
        reference: LayoutPinReference,
        contentSize: IntSize,
        scope: MeasureScope,
    ): PinnedArea {
        return when (reference) {
            LayoutPinReference.Edge -> scope.createEdgeArea(contentSize, contentPadding)

            LayoutPinReference.Content -> PinnedArea(
                horizontal = 0..contentSize.width,
                vertical = 0..contentSize.height,
                density = scope,
            )
        }
    }

    private fun createTextLines(offsets: List<Pair<ContainerChild, IntOffset>>): Map<AlignmentLine, Int> {
        // Контракт: «по базовой линии своего первого текста» — первого по порядку детей, а не самого верхнего.
        val line = offsets.firstNotNullOfOrNull { (child, offset) ->
            child.findTextBaseline()
                ?.let { baseline -> offset.y + baseline }
        }
        return mapOf(FirstBaseline to (line ?: AlignmentLine.Unspecified))
    }

    private fun isPinned(measurable: IntrinsicMeasurable): Boolean {
        val layout = measurable.getLayout()
        return layout.position is LayoutPosition.Pinned
    }
}
