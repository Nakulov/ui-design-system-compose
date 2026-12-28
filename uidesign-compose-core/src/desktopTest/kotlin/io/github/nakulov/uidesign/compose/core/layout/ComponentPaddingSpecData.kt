package io.github.nakulov.uidesign.compose.core.layout

import io.github.nakulov.uidesign.core.padding.Padding
import io.github.nakulov.uidesign.foundation.spacing.Spacing

/** Слева 4, сверху 8, справа 16, снизу 24. */
fun makeSidesPadding(): Padding {
    return Padding.Sides(
        start = Spacing.Xs,
        top = Spacing.S,
        end = Spacing.L,
        bottom = Spacing.Xl,
    )
}
