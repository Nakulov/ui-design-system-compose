package io.github.nakulov.uidesign.compose.core.size

import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.nakulov.uidesign.foundation.size.Size

public fun Size.toDp(): Dp {
    return value.dp
}

public fun Size.toPx(density: Density): Int {
    return toDp().toRoundedPx(density)
}
