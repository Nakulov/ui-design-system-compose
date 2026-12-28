package io.github.nakulov.uidesign.compose.core.screen

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.IntOffset

/**
 * Цвет точки элемента с меткой [tag].
 *
 * Исключение KT-TEST-6: Compose отдаёт снимок экрана картинкой, а сравнить можно только цвет точки.
 */
@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.getScreenPixel(tag: String, point: IntOffset): Color {
    val pixels = onNodeWithTag(tag).captureToImage()
        .toPixelMap()
    return pixels[point.x, point.y]
}
