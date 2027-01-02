package io.github.nakulov.uidesign.compose.core.elevation

import androidx.compose.ui.geometry.Size
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.kotest.core.spec.style.BehaviorSpec

class RoundRectExtSpec : BehaviorSpec({
    val cardSize = Size(width = 100f, height = 100f)
    val grownSize = Size(width = 160f, height = 160f)
    val shrunkSize = Size(width = 80f, height = 80f)

    withGivens(
        nameFn = { case -> "${case.arg1}, spread: ${case.arg4}" },
        case(
            arg1 = "радиус растёт",
            arg2 = makeCardRoundRect(size = grownSize, radius = 50f),
            arg3 = makeCardRoundRect(size = cardSize, radius = 20f),
            arg4 = 30f,
        ),
        case(
            arg1 = "радиус уменьшается",
            arg2 = makeCardRoundRect(size = shrunkSize, radius = 10f),
            arg3 = makeCardRoundRect(size = cardSize, radius = 20f),
            arg4 = -10f,
        ),
        case(
            arg1 = "радиус не меньше нуля",
            arg2 = makeCardRoundRect(size = shrunkSize, radius = 0f),
            arg3 = makeCardRoundRect(size = cardSize, radius = 5f),
            arg4 = -10f,
        ),
        case(
            arg1 = "круг остаётся кругом",
            arg2 = makeCardRoundRect(size = grownSize, radius = 80f),
            arg3 = makeCardRoundRect(size = cardSize, radius = 50f),
            arg4 = 30f,
        ),
        case(
            arg1 = "прямые углы остаются прямыми",
            arg2 = makeTopRoundedRoundRect(size = grownSize, topRadius = 50f),
            arg3 = makeTopRoundedRoundRect(size = cardSize, topRadius = 20f),
            arg4 = 30f,
        ),
        case(
            arg1 = "разные углы меняются каждый от своего радиуса",
            arg2 = makeGrownDifferentCornersRoundRect(),
            arg3 = makeDifferentCornersRoundRect(),
            arg4 = 30f,
        ),
        case(
            arg1 = "без spread ничего не меняется",
            arg2 = makeTopRoundedRoundRect(size = cardSize, topRadius = 20f),
            arg3 = makeTopRoundedRoundRect(size = cardSize, topRadius = 20f),
            arg4 = 0f,
        ),
    ) { name, expected, roundRect, spread ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            roundRect.toSpread(spread)
        }
    }
})
