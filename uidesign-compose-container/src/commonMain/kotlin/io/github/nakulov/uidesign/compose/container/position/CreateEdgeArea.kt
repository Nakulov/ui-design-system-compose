package io.github.nakulov.uidesign.compose.container.position

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.unit.IntSize

internal fun MeasureScope.createEdgeArea(contentSize: IntSize, contentPadding: PaddingValues): PinnedArea {
    val start = contentPadding.calculateStartPadding(layoutDirection)
        .roundToPx()
    val end = contentPadding.calculateEndPadding(layoutDirection)
        .roundToPx()
    val top = contentPadding.calculateTopPadding()
        .roundToPx()
    val bottom = contentPadding.calculateBottomPadding()
        .roundToPx()
    return PinnedArea(
        horizontal = -start..contentSize.width + end,
        vertical = -top..contentSize.height + bottom,
        density = this,
    )
}
