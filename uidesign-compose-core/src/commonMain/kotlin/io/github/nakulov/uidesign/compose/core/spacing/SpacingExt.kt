package io.github.nakulov.uidesign.compose.core.spacing

import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.nakulov.uidesign.compose.core.size.toRoundedPx
import io.github.nakulov.uidesign.foundation.spacing.Spacing

public fun Spacing.toDp(): Dp {
    return value.dp
}

public fun Spacing.toPx(density: Density): Int {
    return toDp().toRoundedPx(density)
}
