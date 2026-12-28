package io.github.nakulov.uidesign.compose.core.layout

import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.nakulov.uidesign.core.padding.Padding
import io.github.nakulov.uidesign.foundation.spacing.Spacing

/**
 * Внутренние отступы компонента. `start` и `end` меняются местами при письме справа налево.
 */
public fun Modifier.withComponentPadding(padding: Padding): Modifier {
    return when (padding) {
        is Padding.All -> padding(toDp(padding.value))

        is Padding.Symmetric -> padding(toDp(padding.horizontal), toDp(padding.vertical))

        is Padding.Sides -> padding(
            start = toDp(padding.start),
            top = toDp(padding.top),
            end = toDp(padding.end),
            bottom = toDp(padding.bottom),
        )
    }
}

private fun toDp(spacing: Spacing): Dp {
    val value = spacing.value
    return value.dp
}
