package io.github.nakulov.uidesign.compose.core.indicator

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.unit.IntOffset
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.compose.core.SCREEN_TAG
import io.github.nakulov.uidesign.compose.core.SampleScreen
import io.github.nakulov.uidesign.compose.core.makeGaplessCarrier
import io.github.nakulov.uidesign.compose.core.makeRoundedCarrier
import io.github.nakulov.uidesign.compose.core.makeShadowCarrier
import io.github.nakulov.uidesign.compose.core.screen.getScreenPixel
import io.github.nakulov.uidesign.compose.core.screen.getUiResult
import io.kotest.core.spec.style.BehaviorSpec

@OptIn(ExperimentalTestApi::class)
class IndicatorLayoutSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "вид индикаторов, точка: ${case.arg3}" },
        case(
            arg1 = "бейдж за границей носителя",
            arg2 = makeShadowCarrier(),
            arg3 = IntOffset(x = 146, y = 34),
            arg4 = Color.Blue,
        ),
        case(
            arg1 = "вырез — и в фоне, и в тени",
            arg2 = makeShadowCarrier(),
            arg3 = IntOffset(x = 128, y = 45),
            arg4 = Color.White,
        ),
        case(
            arg1 = "без зазора выреза нет — под бейджем фон носителя",
            arg2 = makeGaplessCarrier(events = null),
            arg3 = IntOffset(x = 136, y = 44),
            arg4 = Color.Red,
        ),
        case(
            arg1 = "бейдж скруглённого носителя — в середине дуги",
            arg2 = makeRoundedCarrier(),
            arg3 = IntOffset(x = 125, y = 55),
            arg4 = Color.Blue,
        ),
        case(
            arg1 = "вырез круглого бейджа — круглый",
            arg2 = makeRoundedCarrier(),
            arg3 = IntOffset(x = 113, y = 66),
            arg4 = Color.Red,
        ),
        case(
            arg1 = "вырез маленького бейджа — по его размеру",
            arg2 = makeRoundedCarrier(),
            arg3 = IntOffset(x = 108, y = 60),
            arg4 = Color.Red,
        ),
        case(
            arg1 = "вырез большого бейджа — по его размеру",
            arg2 = makeRoundedCarrier(),
            arg3 = IntOffset(x = 77, y = 120),
            arg4 = Color.White,
        ),
    ) { name, component, point, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            getUiResult({ SampleScreen(component) }) { getScreenPixel(SCREEN_TAG, point) }
        }
    }
})
