package io.github.nakulov.uidesign.compose.core.appearance

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import io.github.nakulov.uidesign.compose.core.color.toColor
import io.github.nakulov.uidesign.core.appearance.definitions.plain.AppearanceFill

@Composable
internal fun Modifier.makeBackground(fill: AppearanceFill, shape: Shape): Modifier {
    return when (fill) {
        is AppearanceFill.Solid -> {
            val color = fill.value
                .toColor()
            background(color, shape)
        }
    }
}

@Composable
internal fun Modifier.makeOverlay(fill: AppearanceFill, shape: Shape): Modifier {
    return when (fill) {
        is AppearanceFill.Solid -> {
            val color = fill.value
                .toColor()
            drawWithCache {
                val outline = shape.createOutline(
                    size,
                    layoutDirection,
                    density = this,
                )
                onDrawWithContent {
                    drawContent()
                    drawOutline(outline, color)
                }
            }
        }
    }
}
