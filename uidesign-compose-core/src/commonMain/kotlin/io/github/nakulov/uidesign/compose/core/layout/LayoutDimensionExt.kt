package io.github.nakulov.uidesign.compose.core.layout

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp
import io.github.nakulov.uidesign.compose.core.size.toDp
import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutDimension
import io.github.nakulov.uidesign.foundation.size.Size

internal fun LayoutDimension.toMinDp(): Dp {
    return min?.toDp() ?: 0.dp
}

internal fun LayoutDimension.toMaxDp(): Dp {
    return max?.toDp() ?: Dp.Infinity
}

// Fixed должен соблюдать min и max, а requiredWidth и requiredHeight ставят размер как есть: Fixed(200) при max = 64
// остался бы 200.
internal fun LayoutDimension.toBoundedDp(size: Size): Dp {
    return size.toDp()
        .coerceIn(toMinDp(), toMaxDp())
}
