package io.github.nakulov.uidesign.compose.core.indicator

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.toOffset
import androidx.compose.ui.unit.toSize

// Вырезает индикаторы из всего, что рисует носитель, вместе с тенью. Не слоем: слой обрезал бы и содержимое, которое
// выступает за носитель, а его обрезает только clip модели.
internal fun Modifier.withIndicatorCutouts(cutoutsSupplier: () -> List<IndicatorCutout>): Modifier = drawWithContent {
    val path = Path()
    cutoutsSupplier().forEach { cutout ->
        val size = cutout.size
        val outline = cutout.shape
            .createOutline(
                size.toSize(),
                layoutDirection,
                density = this,
            )
        val form = Path()
        form.addOutline(outline)
        val offset = cutout.offset
        path.addPath(form, offset.toOffset())
    }
    clipPath(path, ClipOp.Difference) {
        this@drawWithContent.drawContent()
    }
}
