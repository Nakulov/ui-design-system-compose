package io.github.nakulov.uidesign.compose.core.theme

import androidx.compose.ui.graphics.Color
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.core.appearance.Appearance
import io.kotest.core.spec.style.BehaviorSpec

class DefaultRippleSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "вид: ${case.arg2}, isDark: ${case.arg3}" },
        case(
            arg1 = "светлый фон в тёмной теме — чёрный",
            arg2 = makeFilledAppearance(hex = "#FFFFFF"),
            arg3 = true,
            arg4 = Color.Black,
        ),
        case(
            arg1 = "тёмный фон в светлой теме — белый",
            arg2 = makeFilledAppearance(hex = "#000080"),
            arg3 = false,
            arg4 = Color.White,
        ),
        case(
            arg1 = "непрозрачное наложение важнее фона",
            arg2 = makeOverlaidAppearance(hex = "#000080"),
            arg3 = false,
            arg4 = Color.White,
        ),
        case(
            arg1 = "полупрозрачное наложение смешивается с фоном",
            arg2 = makeOverlaidAppearance(hex = "#0000801A"),
            arg3 = true,
            arg4 = Color.Black,
        ),
        case(
            arg1 = "полупрозрачный фон в тёмной теме — белый",
            arg2 = makeFilledAppearance(hex = "#FFFFFF80"),
            arg3 = true,
            arg4 = Color.White,
        ),
        case(
            arg1 = "без фона в тёмной теме — белый",
            arg2 = Appearance.Plain(),
            arg3 = true,
            arg4 = Color.White,
        ),
        case(
            arg1 = "без фона в светлой теме — чёрный",
            arg2 = Appearance.Plain(),
            arg3 = false,
            arg4 = Color.Black,
        ),
    ) { name, appearance, isDark, color ->
        shouldReturnTest(makeDefaultRipple(color), options = TestOptions(name)) {
            SampleTheme(isDark = isDark).getRipple(appearance)
        }
    }
})
