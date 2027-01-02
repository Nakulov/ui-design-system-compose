package io.github.nakulov.uidesign.compose.core.appearance

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.kotest.core.spec.style.BehaviorSpec

class PressRippleSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "до нажатия: ${case.arg1}" },
        case(
            arg1 = "центр",
            arg2 = Color.Blue,
            arg3 = IntOffset(x = 50, y = 50),
        ),
        case(
            arg1 = "содержимое в срезанном углу",
            arg2 = Color.Red,
            arg3 = IntOffset(x = 3, y = 3),
        ),
        case(
            arg1 = "пустой срезанный угол",
            arg2 = Color.Transparent,
            arg3 = IntOffset(x = 96, y = 3),
        ),
    ) { name, expected, point ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            makeRoundRippleScene(MutableInteractionSource()).render()
                .getColor(point)
        }
    }

    withGivens(
        nameFn = { case -> "волна разошлась: ${case.arg1}" },
        case(
            arg1 = "центр",
            arg2 = Color(BLUE_UNDER_RIPPLE),
            arg3 = IntOffset(x = 50, y = 50),
        ),
        case(
            arg1 = "край круга",
            arg2 = Color(BLUE_UNDER_RIPPLE),
            arg3 = IntOffset(x = 50, y = 4),
        ),
        case(
            arg1 = "содержимое под волной",
            arg2 = Color(color = 0xFF7F0000),
            arg3 = IntOffset(x = 25, y = 55),
        ),
        case(
            arg1 = "содержимое в срезанном углу",
            arg2 = Color.Red,
            arg3 = IntOffset(x = 3, y = 3),
        ),
        case(
            arg1 = "пустой срезанный угол",
            arg2 = Color.Transparent,
            arg3 = IntOffset(x = 96, y = 3),
        ),
    ) { name, expected, point ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            val interactionSource = MutableInteractionSource()
            val scene = makeRoundRippleScene(interactionSource)
            scene.render()
            interactionSource.tryEmit(makeCenterPress())
            // Анимация начинается с первого кадра после нажатия, к следующему волна уже разошлась.
            scene.render(nanoTime = 1_000_000_000)
            scene.render(nanoTime = 2_000_000_000)
                .getColor(point)
        }
    }
})
