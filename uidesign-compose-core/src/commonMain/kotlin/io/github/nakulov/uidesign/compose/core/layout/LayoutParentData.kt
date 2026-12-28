package io.github.nakulov.uidesign.compose.core.layout

import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.IntrinsicMeasurable
import io.github.nakulov.uidesign.core.layout.Layout

/**
 * `layout` модели, которую нарисовал `RenderChild`. У другого содержимого его нет.
 */
public val IntrinsicMeasurable.childLayout: Layout?
    get() = (parentData as? ChildLayout)?.layout

internal fun Modifier.withChildLayout(layout: Layout): Modifier = then(ChildLayout(layout = layout))
