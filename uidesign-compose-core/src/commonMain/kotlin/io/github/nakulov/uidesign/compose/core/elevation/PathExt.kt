package io.github.nakulov.uidesign.compose.core.elevation

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path

internal fun Path.toStretched(from: Size, to: Size): Path {
    val matrix = Matrix()
    matrix.scale(x = to.width / from.width, y = to.height / from.height)
    // Копия: исходный контур принадлежит форме компонента, она может отдать его ещё раз.
    val stretched = Path()
    stretched.addPath(this)
    stretched.transform(matrix)
    return stretched
}
