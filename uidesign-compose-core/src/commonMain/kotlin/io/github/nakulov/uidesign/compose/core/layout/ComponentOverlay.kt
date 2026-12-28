package io.github.nakulov.uidesign.compose.core.layout

import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout

/**
 * Дети друг над другом. Ребёнок с `fill` получает место родителя, а в родителе по содержимому — размер самого большого
 * ребёнка без `fill`.
 */
@Composable
public fun ComponentOverlay(
    modifier: Modifier = Modifier,
    contentAlignment: Alignment = Alignment.TopStart,
    contentAction: @Composable () -> Unit,
) {
    Layout(
        content = contentAction,
        modifier = modifier,
        measurePolicy = OverlayMeasurePolicy(alignment = contentAlignment),
    )
}
