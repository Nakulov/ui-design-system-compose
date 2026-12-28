package io.github.nakulov.uidesign.compose.core.indicator

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import io.github.nakulov.uidesign.core.component.ComponentIndicator

// Зазор ничей: в нём не рисуют и не ловят касания ни носитель, ни бейдж. Поэтому слой, а не обрезка при рисовании:
// по форме слоя Compose ищет и цель касания.
internal fun Modifier.withIndicatorCutouts(cutoutsSupplier: () -> List<IndicatorCutout>): Modifier = graphicsLayer {
    val cutouts = cutoutsSupplier()
    clip = true
    shape = SurroundingShape(contentShape = null) { _, _ -> cutouts }
}

internal fun Modifier.withIndicatorGap(indicator: ComponentIndicator): Modifier {
    if (indicator.gap == null) return this
    // Без зазора форма выреза — форма самого бейджа: углы его прямоугольника у круглого бейджа — тоже зазор.
    val badge = indicator.copy(gap = null)
    return graphicsLayer {
        clip = true
        shape = SurroundingShape(badge.getCutoutShape()) { content, density ->
            listOf(density.makeGapCutout(indicator, content))
        }
    }
}
