package io.github.nakulov.uidesign.compose.core.appearance

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.Image

// Исключение KT-TEST-6: картинку Skia нельзя сравнить с ожидаемым цветом, точку из неё достаёт только Bitmap.
fun Image.getColor(point: IntOffset): Color {
    val argb = Bitmap.makeFromImage(this)
        .getColor(point.x, point.y)
    return Color(argb)
}
