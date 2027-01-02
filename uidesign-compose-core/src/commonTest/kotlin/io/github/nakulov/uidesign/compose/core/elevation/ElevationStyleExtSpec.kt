package io.github.nakulov.uidesign.compose.core.elevation

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.foundation.elevation.Elevation
import io.kotest.core.spec.style.BehaviorSpec

class ElevationStyleExtSpec : BehaviorSpec({
    val density = Density(density = 2f)
    val style = Elevation.M.value
    val wideSize = Size(width = 200f, height = 40f)
    val tallSize = Size(width = 40f, height = 200f)

    withGivens(
        nameFn = { case -> "тень, blur: ${case.arg2.blur}" },
        case(
            arg1 = Shadow(
                radius = 6.5.dp,
                color = Color.Red,
                spread = 0.dp,
                offset = DpOffset(x = 0.dp, y = 2.dp),
            ),
            arg2 = style,
        ),
        case(
            arg1 = Shadow(
                radius = 0.dp,
                color = Color.Red,
                spread = 0.dp,
                offset = DpOffset(x = 3.dp, y = 5.dp),
            ),
            arg2 = style.copy(
                offsetX = 3f,
                offsetY = 5f,
                blur = 0.25f,
                spread = -4f,
            ),
        ),
    ) { expected, elevationStyle ->
        shouldReturnTest(expected) {
            elevationStyle.toShadow(color = Color.Red, density = density)
        }
    }

    withGivens(
        nameFn = { case -> "размер тени, spread: ${case.arg2}" },
        case(arg1 = Size(width = 320f, height = 160f), arg2 = 30f),
        case(arg1 = Size(width = 160f, height = 0f), arg2 = -10f),
        case(arg1 = wideSize, arg2 = 0f),
    ) { expected, spread ->
        shouldReturnTest(expected) {
            style.copy(spread = spread)
                .getShadowSize(wideSize, density)
        }
    }

    withGivens(
        nameFn = { case -> "видимость, цвет: ${case.arg2}, размер: ${case.arg3}, spread: ${case.arg4}" },
        case(arg1 = true, arg2 = Color.Red, arg3 = tallSize, arg4 = 0f),
        case(arg1 = true, arg2 = Color.Red, arg3 = tallSize, arg4 = -9f),
        case(arg1 = false, arg2 = Color.Red, arg3 = tallSize, arg4 = -10f),
        case(arg1 = false, arg2 = Color.Red, arg3 = wideSize, arg4 = -10f),
        case(arg1 = false, arg2 = Color.Transparent, arg3 = tallSize, arg4 = 0f),
    ) { expected, color, size, spread ->
        shouldReturnTest(expected) {
            style.copy(spread = spread).isVisible(
                color = color,
                size = size,
                density = density,
            )
        }
    }
})
