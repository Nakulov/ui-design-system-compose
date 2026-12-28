package io.github.nakulov.uidesign.compose.core.appearance

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.compose.core.screen.getScreenPixel
import io.github.nakulov.uidesign.compose.core.screen.getUiResult
import io.github.nakulov.uidesign.compose.core.theme.SampleTheme
import io.github.nakulov.uidesign.core.appearance.Appearance
import io.github.nakulov.uidesign.foundation.borderwidth.BorderWidth
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.be

private const val SCREEN_TAG = "screen"

@OptIn(ExperimentalTestApi::class)
class ComponentAppearanceSpec : BehaviorSpec({
    // Белый экран 180, на нём компонент 100 с отступом 40; содержимое — чёрный квадрат 20 в углу компонента.
    val screen = Modifier.testTag(SCREEN_TAG)
        .background(Color.White)
        .size(size = 180.dp)
    val content = Modifier.size(size = 20.dp)
        .background(Color.Black)

    withGivens(
        nameFn = { case -> "точка: ${case.arg3}, вид: ${case.arg2}" },
        case(
            arg1 = "фон",
            arg2 = makeRoundedAppearance(),
            arg3 = makeCenterPoint(),
            arg4 = be(Color.Red),
        ),
        case(
            arg1 = "без фона — прозрачный",
            arg2 = Appearance.Plain(),
            arg3 = makeCenterPoint(),
            arg4 = be(Color.White),
        ),
        case(
            arg1 = "содержимое над фоном",
            arg2 = makeRoundedAppearance(),
            arg3 = makeContentPoint(),
            arg4 = be(Color.Black),
        ),
        case(
            arg1 = "наложение над содержимым",
            arg2 = makeOverlayAppearance(),
            arg3 = makeContentPoint(),
            arg4 = be(Color.Blue),
        ),
        case(
            arg1 = "наложение обрезано по скруглению и без clip",
            arg2 = makeOverlayAppearance(),
            arg3 = makeCornerPoint(),
            arg4 = be(Color.Black),
        ),
        case(
            arg1 = "содержимое с clip обрезано по скруглению",
            arg2 = makeRoundedAppearance().copy(clip = true),
            arg3 = makeCornerPoint(),
            arg4 = be(Color.White),
        ),
        case(
            arg1 = "обводка над наложением",
            arg2 = makeStrokeAppearance(BorderWidth.L),
            arg3 = IntOffset(x = 41, y = 90),
            arg4 = be(Color.Green),
        ),
        case(
            arg1 = "обводка нулевой толщины не рисуется",
            arg2 = makeStrokeAppearance(BorderWidth.Zero),
            arg3 = IntOffset(x = 40, y = 90),
            arg4 = be(Color.Blue),
        ),
        case(
            arg1 = "тень видна под компонентом",
            arg2 = makeShadowAppearance(),
            arg3 = IntOffset(x = 90, y = 145),
            arg4 = be(Color.White).invert(),
        ),
    ) { name, appearance, point, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            val component = Modifier.padding(all = 40.dp)
                .size(size = 100.dp)
                .withComponentStroke(appearance, SampleTheme())
                .withComponentSurface(appearance, SampleTheme())
            getUiResult({
                Box(screen) {
                    Box(component) { Box(content) }
                }
            }) { getScreenPixel(SCREEN_TAG, point) }
        }
    }
})
