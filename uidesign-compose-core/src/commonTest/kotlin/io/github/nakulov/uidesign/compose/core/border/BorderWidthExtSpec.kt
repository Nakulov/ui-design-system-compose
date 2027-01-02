package io.github.nakulov.uidesign.compose.core.border

import androidx.compose.ui.unit.dp
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.foundation.border.BorderWidth
import io.kotest.core.spec.style.BehaviorSpec

class BorderWidthExtSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "толщина: ${case.arg2}" },
        case(arg1 = 2.dp, arg2 = BorderWidth.M),
        case(arg1 = 100.dp, arg2 = BorderWidth.Custom(value = 100)),
    ) { expected, width ->
        shouldReturnTest(expected) {
            width.toDp()
        }
    }
})
