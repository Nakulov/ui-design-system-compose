package io.github.nakulov.uidesign.compose.core.color

import androidx.compose.ui.graphics.Color
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.foundation.color.definitions.ThemedColor
import io.github.nakulov.uidesign.runtime.ColorValue
import io.kotest.core.spec.style.BehaviorSpec

class ThemedColorExtSpec : BehaviorSpec({
    val themedColor = ThemedColor(light = ColorValue(hex = "#333333"), dark = ColorValue(hex = "#CCCCCC80"))

    withGivens(
        nameFn = { case -> "тёмный режим: ${case.arg2}" },
        case(arg1 = Color(color = 0xFF333333), arg2 = false),
        case(arg1 = Color(color = 0x80CCCCCC), arg2 = true),
    ) { expected, isDark ->
        shouldReturnTest(expected) {
            themedColor.toColor(isDark)
        }
    }
})
