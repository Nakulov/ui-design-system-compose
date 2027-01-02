package io.github.nakulov.uidesign.compose.core.corners

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.foundation.corners.CornerRadius
import io.kotest.core.spec.style.BehaviorSpec

class CornerRadiusExtSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "скругление: ${case.arg2}" },
        case(arg1 = RoundedCornerShape(12.dp), arg2 = CornerRadius.M),
        case(arg1 = RoundedCornerShape(100.dp), arg2 = CornerRadius.Custom(value = 100)),
    ) { expected, cornerRadius ->
        shouldReturnTest(expected) {
            cornerRadius.toShape()
        }
    }
})
