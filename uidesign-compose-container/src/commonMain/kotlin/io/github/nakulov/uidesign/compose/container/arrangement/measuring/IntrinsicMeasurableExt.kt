package io.github.nakulov.uidesign.compose.container.arrangement.measuring

import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.LayoutIdParentData
import io.github.nakulov.uidesign.compose.core.layout.hug
import io.github.nakulov.uidesign.core.layout.Layout

// Готовый layoutId из Compose объявлен только для Measurable, а на вопрос о ширине приходят IntrinsicMeasurable.
internal fun IntrinsicMeasurable.getLayout(): Layout {
    val layoutIdData = parentData as? LayoutIdParentData
    // Компонент не применил modifier, который получил от контейнера, — стоит в потоке по содержимому.
    return layoutIdData?.layoutId as? Layout ?: Layout.hug
}
