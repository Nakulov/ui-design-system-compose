package io.github.nakulov.uidesign.compose.core.appearance

import androidx.compose.ui.graphics.drawscope.ContentDrawScope

internal class ContentlessDrawScope(
    private val scope: ContentDrawScope,
) : ContentDrawScope by scope {

    override fun drawContent() {
        // Содержимое уже нарисовано без обрезки: второй раз оно легло бы поверх и обрезалось по форме волны.
    }
}
