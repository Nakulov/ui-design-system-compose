package io.github.nakulov.uidesign.compose.core.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily

// Самая короткая тема приложения. Не мок: getFontFamily — @Composable, every её не вызовет; остальное меняет spyk.
data class SampleTheme(
    override val isDark: Boolean = false,
) : ComponentTheme {

    @Composable
    override fun getFontFamily(name: String): FontFamily = FontFamily.Monospace
}
