package io.github.nakulov.uidesign.compose.container.arrangement

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.LayoutIdParentData
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import io.github.nakulov.uidesign.components.container.definitions.arrangement.ContainerArrangement
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.ContainerChild
import io.github.nakulov.uidesign.compose.container.position.PinnedArea
import io.github.nakulov.uidesign.compose.container.position.createEdgeArea
import io.github.nakulov.uidesign.core.layout.Layout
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
        val (pinned, flowing) = children.partition { child -> child.isPinned }
        val size = arrangement.createMeasurer(density = this)
            .produceSize(flowing, constraints)
        // После размера контейнера: закреплённые дети на него не влияют.
        pinned.forEach { child ->
            measurePinned(
                child,
                size,
                scope = this,
            )
        }
        // Compose сам берёт линию самого верхнего текста, закреплённые дети тоже в счёт. Чтобы метка в углу не сбивала
        // baseline, контейнер с закреплёнными задаёт линию по остальным.
        val textLines = if (pinned.isEmpty()) emptyMap() else createTextLines(flowing)
        return layout(
            size.width,
            size.height,
            textLines,
        ) {
            // Порядок детей — порядок слоёв, в том числе для закреплённых. При письме справа налево placeRelative
            // отсчитывает место справа.
            children.forEach { child ->
                child.placeable
                    .placeRelative(child.offset)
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

    private fun createTextLines(children: List<ContainerChild>): Map<AlignmentLine, Int> {
        val lines = children.mapNotNull { child -> child.findTextLine() }
        return mapOf(FirstBaseline to (lines.minOrNull() ?: AlignmentLine.Unspecified))
    }

    private fun isPinned(measurable: IntrinsicMeasurable): Boolean {
        val layoutIdData = measurable.parentData as? LayoutIdParentData
        val layout = layoutIdData?.layoutId as? Layout
        return layout?.position is LayoutPosition.Pinned
    }

    private fun measurePinned(
        child: ContainerChild,
        contentSize: IntSize,
        scope: MeasureScope,
    ) {
        val layout = child.layout
        val pinned = layout.position as? LayoutPosition.Pinned ?: return
        val area = when (pinned.relativeTo) {
            LayoutPinReference.Edge -> scope.createEdgeArea(contentSize, contentPadding)

            LayoutPinReference.Content -> PinnedArea(
                horizontal = 0..contentSize.width,
                vertical = 0..contentSize.height,
                density = scope,
            )
        }
        child.measure(area.getConstraints(layout, pinned))
        child.offset = area.getOffset(pinned, IntSize(child.width, child.height))
    }
}
