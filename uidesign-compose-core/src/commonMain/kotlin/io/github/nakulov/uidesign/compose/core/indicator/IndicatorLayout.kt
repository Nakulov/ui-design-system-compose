package io.github.nakulov.uidesign.compose.core.indicator

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import io.github.nakulov.uidesign.compose.core.rendering.RenderChild
import io.github.nakulov.uidesign.core.component.ComponentIndicator
import io.github.nakulov.uidesign.foundation.cornerradius.CornerRadius
import io.github.nakulov.uidesign.runtime.Interaction

// Носитель с индикаторами у углов. Размер — только носителя. touchModifier получают индикаторы без своих событий.
@Composable
internal fun IndicatorLayout(
    indicators: List<ComponentIndicator>,
    cornerRadius: CornerRadius?,
    touchModifier: Modifier,
    interactionConsumer: (Interaction) -> Unit,
    modifier: Modifier,
    carrierAction: @Composable () -> Unit,
) {
    // Размер индикаторов известен только после измерения, а слой носителя читает вырезы позже.
    var cutouts by remember { mutableStateOf(emptyList<IndicatorCutout>()) }
    val hasGap = indicators.any { indicator -> indicator.gap != null }
    val carrierModifier = if (hasGap) Modifier.withIndicatorCutouts { cutouts } else Modifier
    Layout(
        contents = listOf(
            { Box(carrierModifier, propagateMinConstraints = true) { carrierAction() } },
            {
                indicators.forEach { indicator ->
                    IndicatorContent(
                        indicator,
                        touchModifier,
                        interactionConsumer,
                    )
                }
            },
        ),
        modifier = modifier,
        measurePolicy = IndicatorMeasurePolicy(indicators, cornerRadius) { value -> cutouts = value },
    )
}

// Касания — внутри слоя, отдельным узлом: маленькому узлу Compose расширяет область касания до 48 dp, и на узле слоя
// она перекрыла бы зазор.
@Composable
private fun IndicatorContent(
    indicator: ComponentIndicator,
    touchModifier: Modifier,
    interactionConsumer: (Interaction) -> Unit,
) {
    val content = indicator.content
    val modifier = if (content.events == null) touchModifier else Modifier
    Box(Modifier.withIndicatorGap(indicator)) {
        Box(modifier) { RenderChild(content, interactionConsumer = interactionConsumer) }
    }
}
