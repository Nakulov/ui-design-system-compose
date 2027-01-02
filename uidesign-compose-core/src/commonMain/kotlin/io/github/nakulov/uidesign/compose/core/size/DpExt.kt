package io.github.nakulov.uidesign.compose.core.size

import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import kotlin.math.roundToInt

// roundToPx из Compose доступен только внутри Density. Округление то же: до ближайшего пикселя.
internal fun Dp.toRoundedPx(density: Density): Int {
    return (value * density.density).roundToInt()
}
