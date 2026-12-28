package io.github.nakulov.uidesign.compose.core.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily

// Самая короткая тема приложения. Не мок: getFontFamily — @Composable, every её не вызовет; остальное меняет spyk.
data class SampleTheme(
    override val isDark: Boolean = false,
) : ComponentTheme {

    companion object {

        const val FONT_NAME = "Inter"
    }

    // Другое имя даёт другой шрифт: иначе тест стиля не заметил бы, что в тему пришло не то имя.
    @Composable
    override fun getFontFamily(name: String): FontFamily {
        return if (name == FONT_NAME) FontFamily.Monospace else FontFamily.Default
    }
}
