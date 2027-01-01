package io.github.nakulov.uidesign.compose.core.padding

import androidx.compose.foundation.layout.PaddingValues
import io.github.nakulov.uidesign.compose.core.spacing.toDp
import io.github.nakulov.uidesign.core.padding.Padding

public fun Padding.toPaddingValues(): PaddingValues {
    return when (this) {
        is Padding.All -> PaddingValues(value.toDp())

        is Padding.Symmetric -> PaddingValues(horizontal = horizontal.toDp(), vertical = vertical.toDp())

        is Padding.Sides -> PaddingValues(
            start = start.toDp(),
            top = top.toDp(),
            end = end.toDp(),
            bottom = bottom.toDp(),
        )
    }
}
