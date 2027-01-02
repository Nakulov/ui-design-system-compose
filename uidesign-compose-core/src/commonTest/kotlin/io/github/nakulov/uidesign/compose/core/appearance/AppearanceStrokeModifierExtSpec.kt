package io.github.nakulov.uidesign.compose.core.appearance

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.foundation.border.BorderWidth
import io.kotest.core.spec.style.BehaviorSpec

class AppearanceStrokeModifierExtSpec : BehaviorSpec({
    val shape = RoundedCornerShape(12.dp)
    val modifier = Modifier.padding(8.dp)
    val borderedModifier = modifier.border(
        width = 2.dp,
        color = Color.Red,
        shape = shape,
    )

    withGivens(
        nameFn = { case -> "толщина: ${case.arg2}" },
        case(arg1 = modifier, arg2 = BorderWidth.Zero),
        case(arg1 = modifier, arg2 = BorderWidth.Custom(value = 0)),
        case(arg1 = borderedModifier, arg2 = BorderWidth.M),
    ) { expected, width ->
        shouldReturnTest(expected) {
            modifier.makeBorder(
                width = width,
                color = Color.Red,
                shape = shape,
            )
        }
    }
})
