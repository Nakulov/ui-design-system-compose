package io.github.nakulov.uidesign.compose.core.theme

import androidx.compose.ui.graphics.Color

/**
 * Отклик компонента на нажатие и наведение: волна от точки касания и подсветка. Прозрачность части — от 0 до 1, `null`
 * её выключает.
 */
public data class ComponentRipple(
    val color: Color,
    val pressAlpha: Float? = null,
    val hoverAlpha: Float? = null,
)
