package io.github.nakulov.uidesign.compose.core.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import io.github.nakulov.uidesign.core.appearance.Appearance
import io.github.nakulov.uidesign.foundation.typographyrole.TypographyStyle
import io.github.nakulov.uidesign.runtime.ColorValue

/**
 * Тема части экрана. Темы пишет приложение: их может быть сколько угодно, вложенная действует только внутри себя.
 */
public interface ComponentTheme {

    /** Какой из двух цветов роли брать: `light` или `dark`. */
    public val isDark: Boolean

    /** Цвета, которые тема меняет, — по имени роли. Остальные роли берут цвет из самого алиаса. */
    public val colors: Map<String, ColorValue>
        get() = emptyMap()

    /** Стили текста, которые тема меняет, — по имени роли. */
    public val typographies: Map<String, TypographyStyle>
        get() = emptyMap()

    /**
     * Отклик нажимаемого компонента с видом [appearance]; `null` — без отклика. По умолчанию цвет контрастен фону
     * компонента. Чтобы поменять только часть, тема берёт стандартный отклик: `super.getRipple(appearance)`.
     */
    public fun getRipple(appearance: Appearance.Plain): ComponentRipple? = getDefaultRipple(appearance)

    /** Шрифт по имени из [TypographyStyle.fontFamily]. */
    @Composable
    public fun getFontFamily(name: String): FontFamily
}
