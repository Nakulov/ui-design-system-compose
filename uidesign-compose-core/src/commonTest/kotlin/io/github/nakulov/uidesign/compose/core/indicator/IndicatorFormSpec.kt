package io.github.nakulov.uidesign.compose.core.indicator

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.core.component.ComponentIndicatorAnchor
import io.github.nakulov.uidesign.foundation.cornerradius.CornerRadius
import io.github.nakulov.uidesign.foundation.spacing.Spacing
import io.kotest.core.spec.style.BehaviorSpec

class IndicatorFormSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "вершина прямого угла: ${case.arg1}, ${case.arg2}" },
        case(
            arg1 = ComponentIndicatorAnchor.TopStart,
            arg2 = LayoutDirection.Ltr,
            arg3 = Offset.Zero,
        ),
        case(
            arg1 = ComponentIndicatorAnchor.TopEnd,
            arg2 = LayoutDirection.Ltr,
            arg3 = Offset(x = 200f, y = 0f),
        ),
        case(
            arg1 = ComponentIndicatorAnchor.BottomStart,
            arg2 = LayoutDirection.Ltr,
            arg3 = Offset(x = 0f, y = 100f),
        ),
        case(
            arg1 = ComponentIndicatorAnchor.BottomEnd,
            arg2 = LayoutDirection.Ltr,
            arg3 = Offset(x = 200f, y = 100f),
        ),
        case(
            arg1 = ComponentIndicatorAnchor.TopStart,
            arg2 = LayoutDirection.Rtl,
            arg3 = Offset(x = 200f, y = 0f),
        ),
        case(
            arg1 = ComponentIndicatorAnchor.BottomEnd,
            arg2 = LayoutDirection.Rtl,
            arg3 = Offset(x = 0f, y = 100f),
        ),
    ) { anchor, direction, expected ->
        shouldReturnTest(expected) {
            anchor.getPoint(
                makeCarrierSize(),
                cornerRadius = 0f,
                direction,
            )
        }
    }

    // Середина дуги: 0,29 радиуса от обеих сторон.
    withGivens(
        nameFn = { case -> "середина дуги, радиус: ${case.arg1}" },
        case(arg1 = 40f, arg2 = IntOffset(x = 12, y = 12)),
        case(arg1 = 9999f, arg2 = IntOffset(x = 15, y = 15)),
    ) { radius, expected ->
        shouldReturnTest(expected) {
            val point = ComponentIndicatorAnchor.TopStart.getPoint(
                makeCarrierSize(),
                radius,
                LayoutDirection.Ltr,
            )
            point.toTopLeft(IntSize.Zero)
        }
    }

    shouldReturnTest(expected = IntOffset(x = 190, y = -10), options = TestOptions(name = "центр — в точке угла")) {
        Offset(x = 200f, y = 0f).toTopLeft(IntSize(width = 20, height = 20))
    }

    withGivens(
        nameFn = { case -> "форма выреза: радиус ${case.arg1}, зазор ${case.arg2}" },
        case(
            arg1 = CornerRadius.S,
            arg2 = Spacing.Xs,
            arg3 = RoundedCornerShape(size = 12.dp),
        ),
        case(
            arg1 = CornerRadius.S,
            arg2 = null,
            arg3 = RoundedCornerShape(size = 8.dp),
        ),
        case(
            arg1 = null,
            arg2 = Spacing.Xs,
            arg3 = RectangleShape,
        ),
    ) { radius, gap, expected ->
        shouldReturnTest(expected) {
            makeBadgeIndicator(radius, gap).getCutoutShape()
        }
    }
})
