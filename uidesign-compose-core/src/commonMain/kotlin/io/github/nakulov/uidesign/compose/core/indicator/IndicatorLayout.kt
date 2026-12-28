package io.github.nakulov.uidesign.compose.core.indicator

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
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
    // Размер индикаторов известен только после измерения, а вырез читает его при рисовании.
    var cutouts by remember { mutableStateOf(emptyList<IndicatorCutout>()) }
    Layout(
        contents = listOf(
            { Box(Modifier.withIndicatorCutouts { cutouts }, propagateMinConstraints = true) { carrierAction() } },
            { indicators.forEach { indicator -> CutoutHole(indicator) } },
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

@Composable
private fun IndicatorContent(
    indicator: ComponentIndicator,
    touchModifier: Modifier,
    interactionConsumer: (Interaction) -> Unit,
) {
    val content = indicator.content
    val modifier = if (content.events == null) touchModifier else Modifier
    Box(modifier) { RenderChild(content, interactionConsumer = interactionConsumer) }
}

// Нажатие на вырез до носителя не доходит: узел сверху забирает касание, но не поглощает — его получает то, что видно
// сквозь вырез.
@Composable
private fun CutoutHole(indicator: ComponentIndicator) {
    val hole = Modifier.clip(indicator.getCutoutShape())
        .pointerInput(Unit) {}
    val modifier = if (indicator.gap == null) Modifier else hole
    Box(modifier)
}
