package io.github.nakulov.uidesign.compose.core.indicator

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.foundation.cornerradius.CornerRadius
import io.github.nakulov.uidesign.foundation.spacing.Spacing
import io.kotest.core.spec.style.BehaviorSpec

class GapCutoutSpec : BehaviorSpec({
    // 4 dp при плотности 2,625 — это 10,5 пикселя.
    withGivens(
        nameFn = { case -> "вырез бейджа 50 на 40, плотность: ${case.arg1}, зазор: ${case.arg2}" },
        case(
            arg1 = 2.625f,
            arg2 = Spacing.Xs,
            arg3 = IndicatorCutout(
                offset = IntOffset(x = -11, y = -11),
                size = IntSize(width = 72, height = 62),
                shape = RoundedCornerShape(size = 12.dp),
            ),
        ),
        case(
            arg1 = 1f,
            arg2 = Spacing.Xs,
            arg3 = IndicatorCutout(
                offset = IntOffset(x = -4, y = -4),
                size = IntSize(width = 58, height = 48),
                shape = RoundedCornerShape(size = 12.dp),
            ),
        ),
        case(
            arg1 = 2.625f,
            arg2 = null,
            arg3 = IndicatorCutout(
                offset = IntOffset.Zero,
                size = IntSize(width = 50, height = 40),
                shape = RoundedCornerShape(size = 8.dp),
            ),
        ),
    ) { density, gap, expected ->
        shouldReturnTest(expected) {
            Density(density).makeGapCutout(makeBadgeIndicator(CornerRadius.S, gap), IntSize(width = 50, height = 40))
        }
    }
})
