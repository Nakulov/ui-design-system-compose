package io.github.nakulov.uidesign.compose.core.padding

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.unit.dp
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.core.padding.Padding
import io.github.nakulov.uidesign.foundation.spacing.Spacing
import io.kotest.core.spec.style.BehaviorSpec

class PaddingExtSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "отступы: ${case.arg2}" },
        case(
            arg1 = PaddingValues(16.dp),
            arg2 = Padding.All(value = Spacing.L),
        ),
        case(
            arg1 = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            arg2 = Padding.Symmetric(horizontal = Spacing.L, vertical = Spacing.S),
        ),
        case(
            arg1 = PaddingValues(
                start = 4.dp,
                top = 8.dp,
                end = 12.dp,
                bottom = 16.dp,
            ),
            arg2 = Padding.Sides(
                start = Spacing.Xs,
                top = Spacing.S,
                end = Spacing.M,
                bottom = Spacing.L,
            ),
        ),
    ) { expected, padding ->
        shouldReturnTest(expected) {
            padding.toPaddingValues()
        }
    }
})
