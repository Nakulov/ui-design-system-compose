package io.github.nakulov.uidesign.compose.core.appearance

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import io.github.nakulov.uidesign.compose.core.theme.ComponentTheme
import io.github.nakulov.uidesign.compose.core.theme.getColor
import io.github.nakulov.uidesign.core.appearance.Appearance
import io.github.nakulov.uidesign.core.appearance.AppearanceFill
import io.github.nakulov.uidesign.core.appearance.AppearanceStroke
import io.github.nakulov.uidesign.foundation.cornerradius.CornerRadius
import io.github.nakulov.uidesign.foundation.elevation.Elevation

/**
 * Слои оформления снизу вверх: тень, фон, содержимое, наложение, обводка. Наложение обрезается по скруглению всегда,
 * содержимое — только с `clip`.
 */
public fun Modifier.withComponentAppearance(appearance: Appearance.Plain, theme: ComponentTheme): Modifier {
    val shape = makeShape(appearance.cornerRadius)
    val background = appearance.background
        ?.let { fill -> theme.getColor(fill) }
    val overlay = appearance.overlay
        ?.let { fill -> theme.getColor(fill) }
    return withShadow(
        appearance.shadow,
        shape,
        theme,
    )
        .background(background ?: Color.Transparent, shape)
        .withStroke(
            appearance.stroke,
            shape,
            theme,
        )
        .withOverlay(overlay, shape)
        .withClip(appearance.clip, shape)
}

// Радиус больше половины меньшей стороны Compose уменьшает сам, поэтому full даёт полукруги.
private fun makeShape(cornerRadius: CornerRadius?): Shape {
    val radius = cornerRadius?.value ?: 0
    return RoundedCornerShape(radius.dp)
}

private fun ComponentTheme.getColor(fill: AppearanceFill): Color {
    return when (fill) {
        is AppearanceFill.Solid -> getColor(fill.value)
    }
}

private fun Modifier.withShadow(
    elevation: Elevation?,
    shape: Shape,
    theme: ComponentTheme,
): Modifier {
    val style = elevation?.value ?: return this
    val shadow = Shadow(
        radius = style.blur
            .dp,
        color = theme.getColor(style.color),
        spread = style.spread
            .dp,
        offset = makeOffset(style.offsetX, style.offsetY),
    )
    return dropShadow(shape, shadow)
}

private fun makeOffset(x: Float, y: Float): DpOffset = DpOffset(x.dp, y.dp)

private fun Modifier.withStroke(
    stroke: AppearanceStroke?,
    shape: Shape,
    theme: ComponentTheme,
): Modifier {
    val borderWidth = stroke?.width ?: return this
    val width = borderWidth.value
    // border с нулевой толщиной рисует линию в один пиксель.
    if (width == 0) return this
    return border(
        width.dp,
        theme.getColor(stroke.color),
        shape,
    )
}

private fun Modifier.withOverlay(color: Color?, shape: Shape): Modifier {
    if (color == null) return this
    return drawWithContent {
        drawContent()
        val outline = shape.createOutline(
            size,
            layoutDirection,
            density = this,
        )
        drawOutline(outline, color)
    }
}

private fun Modifier.withClip(isClipped: Boolean, shape: Shape): Modifier {
    if (!isClipped) return this
    return clip(shape)
}
