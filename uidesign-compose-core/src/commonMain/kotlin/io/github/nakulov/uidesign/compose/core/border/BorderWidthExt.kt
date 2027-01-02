package io.github.nakulov.uidesign.compose.core.border

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.nakulov.uidesign.foundation.border.BorderWidth

public fun BorderWidth.toDp(): Dp {
    return value.dp
}
