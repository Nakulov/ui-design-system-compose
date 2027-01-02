package io.github.nakulov.uidesign.compose.core.appearance

import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import io.github.nakulov.uidesign.compose.core.border.toDp
import io.github.nakulov.uidesign.compose.core.color.toColor
import io.github.nakulov.uidesign.core.appearance.definitions.plain.AppearanceStroke
import io.github.nakulov.uidesign.foundation.border.BorderWidth

/**
 * Рисует обводку [stroke] внутри границ компонента, поверх содержимого: размер компонента не меняется.
 *
 * [shape] — форма компонента, та же, что у его фона: иначе углы обводки и фона не совпадут.
 */
@Composable
public fun Modifier.makeStroke(stroke: AppearanceStroke, shape: Shape): Modifier {
    return makeBorder(
        width = stroke.width,
        color = stroke.color.toColor(),
        shape = shape,
    )
}

internal fun Modifier.makeBorder(
    width: BorderWidth,
    color: Color,
    shape: Shape,
): Modifier {
    // 0.dp в Compose — это Dp.Hairline: border нарисовал бы линию в 1 пиксель.
    if (width.value == 0) return this
    return border(
        width = width.toDp(),
        color = color,
        shape = shape,
    )
}
