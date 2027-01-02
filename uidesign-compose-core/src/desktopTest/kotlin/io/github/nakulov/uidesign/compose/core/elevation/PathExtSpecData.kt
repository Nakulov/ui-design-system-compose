package io.github.nakulov.uidesign.compose.core.elevation

import androidx.compose.ui.graphics.Path

fun makeTrianglePath(): Path {
    val path = Path()
    path.moveTo(x = 50f, y = 0f)
    path.lineTo(x = 100f, y = 50f)
    path.lineTo(x = 0f, y = 50f)
    path.close()
    return path
}
