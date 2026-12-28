package io.github.nakulov.uidesign.compose.core.layout

import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout

/**
 * Дети друг над другом. Ребёнок с `fill` получает место родителя, а в родителе по содержимому — размер самого большого
 * ребёнка без `fill`.
 *
 * Ограничение: в родителе по содержимому у одного ребёнка `fill` по ширине и `hug` по высоте, у другого — наоборот.
 * Размер `hug` известен только после измерения, поэтому первый по порядку ребёнок размера второго не учитывает.
 */
@Composable
public fun ComponentOverlay(
    modifier: Modifier = Modifier,
    contentAlignment: Alignment = Alignment.TopStart,
    contentAction: @Composable () -> Unit,
) {
    Layout(
        content = contentAction,
        modifier,
        measurePolicy = OverlayMeasurePolicy(alignment = contentAlignment),
    )
}
