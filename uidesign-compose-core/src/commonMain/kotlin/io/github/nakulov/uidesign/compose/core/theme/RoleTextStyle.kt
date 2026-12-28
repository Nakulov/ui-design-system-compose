package io.github.nakulov.uidesign.compose.core.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import io.github.nakulov.uidesign.foundation.typographyrole.TypographyRole

/**
 * Стиль текста роли в теме. Размеры — в `sp`: текст растёт вместе с системным размером шрифта.
 */
@Composable
public fun ComponentTheme.getTextStyle(role: TypographyRole): TextStyle {
    val style = typographies[role.name] ?: role.value
    return TextStyle(
        fontFamily = getFontFamily(style.fontFamily),
        fontWeight = FontWeight(style.fontWeight),
        fontSize = style.fontSize
            .sp,
        lineHeight = style.lineHeight
            .sp,
        letterSpacing = style.letterSpacing
            .sp,
        // Как в Figma: интервал делится поровну над и под строкой, у крайних строк не обрезается.
        lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
    )
}
