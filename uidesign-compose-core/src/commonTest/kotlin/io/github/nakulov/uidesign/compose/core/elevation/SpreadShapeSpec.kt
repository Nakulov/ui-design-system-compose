package io.github.nakulov.uidesign.compose.core.elevation

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic

class SpreadShapeSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val density = Density(density = 2f)
    val componentSize = Size(width = 200f, height = 100f)
    val shadowSize = Size(width = 320f, height = 220f)
    val shadowRect = Rect(
        left = 0f,
        top = 0f,
        right = 320f,
        bottom = 220f,
    )
    val shrunkShadowSize = Size(width = 160f, height = 60f)
    val shrunkShadowRect = Rect(
        left = 0f,
        top = 0f,
        right = 160f,
        bottom = 60f,
    )

    withGivens(
        nameFn = { case -> "форма: ${case.arg1}, spread: ${case.arg5}" },
        case(
            arg1 = "прямоугольник",
            arg2 = Outline.Rectangle(shadowRect),
            arg3 = RectangleShape,
            arg4 = shadowSize,
            arg5 = 30.dp,
        ),
        case(
            arg1 = "прямоугольник",
            arg2 = Outline.Rectangle(shrunkShadowRect),
            arg3 = RectangleShape,
            arg4 = shrunkShadowSize,
            arg5 = (-10).dp,
        ),
        case(
            arg1 = "радиус 20",
            arg2 = Outline.Rounded(makeCardRoundRect(size = shadowSize, radius = 100f)),
            arg3 = RoundedCornerShape(20.dp),
            arg4 = shadowSize,
            arg5 = 30.dp,
        ),
        case(
            arg1 = "радиус 20",
            arg2 = Outline.Rounded(makeCardRoundRect(size = shrunkShadowSize, radius = 20f)),
            arg3 = RoundedCornerShape(20.dp),
            arg4 = shrunkShadowSize,
            arg5 = (-10).dp,
        ),
    ) { name, expected, shape, size, spread ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            SpreadShape(shape = shape, spread = spread).createOutline(
                size,
                LayoutDirection.Ltr,
                density,
            )
        }
    }

    given(name = "произвольный контур") {
        val path = mockk<Path>()
        val stretchedPath = mockk<Path> {
            every { getBounds() } returns shadowRect
        }
        val shape = mockk<Shape> {
            every {
                createOutline(
                    componentSize,
                    LayoutDirection.Ltr,
                    density,
                )
            } returns Outline.Generic(path)
        }
        mockkStatic(Path::toStretched) {
            every { path.toStretched(from = componentSize, to = shadowSize) } returns stretchedPath
            shouldReturnTest(shadowRect) {
                val outline = SpreadShape(shape = shape, spread = 30.dp).createOutline(
                    shadowSize,
                    LayoutDirection.Ltr,
                    density,
                )
                outline.bounds
            }
        }
    }
})
