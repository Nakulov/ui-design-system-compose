package io.github.nakulov.uidesign.compose.core.indicator

import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.MultiContentMeasurePolicy
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import io.github.nakulov.uidesign.core.component.ComponentIndicator
import io.github.nakulov.uidesign.foundation.cornerradius.CornerRadius

// Два содержимых: носитель и индикаторы, по узлу на индикатор. Размер — только носителя.
internal class IndicatorMeasurePolicy(
    private val indicators: List<ComponentIndicator>,
    private val cornerRadius: CornerRadius?,
    private val cutoutsConsumer: (List<IndicatorCutout>) -> Unit,
) : MultiContentMeasurePolicy {

    override fun MeasureScope.measure(measurables: List<List<Measurable>>, constraints: Constraints): MeasureResult {
        val (carriers, contents) = measurables
        val carrier = carriers.first()
            .measure(constraints)
        val radius = cornerRadius?.value ?: 0
        val placeables = contents.map { content -> content.measure(Constraints()) }
        val cutouts = indicators.zip(placeables) { indicator, content ->
            makeCutout(
                indicator = indicator,
                content = content.intSize,
                carrier = carrier.intSize,
                cornerRadius = radius.dp,
            )
        }
        cutoutsConsumer(cutouts.filterIndexed { index, _ -> indicators[index].gap != null })
        return layout(carrier.width, carrier.height) {
            carrier.place(IntOffset.Zero)
            placeables.zip(cutouts) { content, cutout -> content.place(cutout.getContentOffset(content.intSize)) }
        }
    }
}

private fun MeasureScope.makeCutout(
    indicator: ComponentIndicator,
    content: IntSize,
    carrier: IntSize,
    cornerRadius: Dp,
): IndicatorCutout {
    val cutout = makeGapCutout(indicator, content)
    val point = indicator.anchor
        .getPoint(
            carrier,
            cornerRadius.toPx(),
            layoutDirection,
        )
    return cutout.copy(offset = point.toTopLeft(cutout.size))
}

private val Placeable.intSize: IntSize
    get() = IntSize(width, height)
