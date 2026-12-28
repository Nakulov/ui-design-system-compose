package io.github.nakulov.uidesign.compose.core.indicator

import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import io.github.nakulov.uidesign.core.component.ComponentIndicator

// Содержимое индикатора вместе с зазором, в координатах содержимого. Зазор — в целых пикселях: носитель и бейдж берут
// вырез отсюда, иначе при дробной плотности их границы разошлись бы на пиксель.
internal fun Density.makeGapCutout(indicator: ComponentIndicator, content: IntSize): IndicatorCutout {
    val gap = indicator.gap
        ?.value ?: 0
    val space = gap.dp
        .roundToPx()
    return IndicatorCutout(
        offset = IntOffset(-space, -space),
        size = IntSize(content.width + space * 2, content.height + space * 2),
        shape = indicator.getCutoutShape(),
    )
}
