package io.github.nakulov.uidesign.compose.core.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import io.github.nakulov.uidesign.foundation.typographyrole.TypographyStyle

const val TEXT_ROLE_NAME = "body"

fun makeRoleStyle(): TypographyStyle {
    return TypographyStyle(
        fontFamily = SampleTheme.FONT_NAME,
        fontWeight = 500,
        fontSize = 16f,
        lineHeight = 24f,
        letterSpacing = 0.5f,
    )
}

fun makeRoleTextStyle(): TextStyle {
    return TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp,
        lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
    )
}
