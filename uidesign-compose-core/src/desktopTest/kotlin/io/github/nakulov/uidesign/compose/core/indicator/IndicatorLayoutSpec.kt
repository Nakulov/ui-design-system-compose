package io.github.nakulov.uidesign.compose.core.indicator

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.components.container.ContainerEvent
import io.github.nakulov.uidesign.components.container.ContainerInteraction
import io.github.nakulov.uidesign.compose.core.SCREEN_TAG
import io.github.nakulov.uidesign.compose.core.SampleScreen
import io.github.nakulov.uidesign.compose.core.makeActiveBadgeCarrier
import io.github.nakulov.uidesign.compose.core.makeCard
import io.github.nakulov.uidesign.compose.core.makeCarrier
import io.github.nakulov.uidesign.compose.core.makeGapPoint
import io.github.nakulov.uidesign.compose.core.makeGaplessCarrier
import io.github.nakulov.uidesign.compose.core.makeRoundedCarrier
import io.github.nakulov.uidesign.compose.core.makeShadowCarrier
import io.github.nakulov.uidesign.compose.core.screen.getScreenPixel
import io.github.nakulov.uidesign.compose.core.screen.getUiResult
import io.github.nakulov.uidesign.runtime.Interaction
import io.github.nakulov.uidesign.runtime.Payload
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.be
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verifySequence

@OptIn(ExperimentalTestApi::class)
class IndicatorLayoutSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // На экран мок идёт через лямбду: Compose сравнивает параметры, и verifySequence увидел бы лишние вызовы equals.
    val interactionConsumer = mockk<(Interaction) -> Unit>()
    val click = ContainerEvent.Click(payload = mockk<Payload>())
    val otherClick = ContainerEvent.Click(payload = mockk<Payload>())
    val clickInteraction = ContainerInteraction.Click(event = click)

    withGivens(
        nameFn = { case -> "нажатие ${case.arg1}, точка: ${case.arg3}" },
        case(
            arg1 = "в зазор над нижним соседом — получает сосед",
            arg2 = makeSiblings(lowerEvents = setOf(click), upper = makeCarrier(events = setOf(otherClick))),
            arg3 = makeGapPoint(),
        ),
        case(
            arg1 = "в зазор маленького носителя над соседом — получает сосед",
            arg2 = makeSiblings(lowerEvents = setOf(click), upper = makeSmallCarrier(events = setOf(otherClick))),
            arg3 = makeSmallCarrierGapPoint(),
        ),
        case(
            arg1 = "в зазор маленького носителя в карточке — получает карточка",
            arg2 = makeCard(events = setOf(click), child = makeSmallCarrier(events = setOf(otherClick))),
            arg3 = makeSmallCarrierGapPoint(),
        ),
        case(
            arg1 = "в зазор у круглого бейджа над соседом — получает сосед",
            arg2 = makeSiblings(
                lowerEvents = setOf(click),
                upper = makeRoundedCarrier().copy(events = setOf(otherClick)),
            ),
            arg3 = makeRoundedGapPoint(),
        ),
        case(
            arg1 = "в зазор бейджа со своими событиями — получает карточка",
            arg2 = makeCard(
                events = setOf(click),
                child = makeActiveBadgeCarrier(events = setOf(otherClick), badgeEvents = setOf(otherClick)),
            ),
            arg3 = makeGapPoint(),
        ),
        case(
            arg1 = "рядом с бейджем за зазором — получает носитель",
            arg2 = makeCarrier(events = setOf(click)),
            arg3 = makeNearBadgePoint(),
        ),
    ) { _, component, point ->
        justRun { interactionConsumer(any()) }
        `when` {
            getUiResult({ SampleScreen(component) { interaction -> interactionConsumer(interaction) } }) {
                onNodeWithTag(SCREEN_TAG).performTouchInput { click(point) }
            }
            then {
                verifySequence { interactionConsumer(clickInteraction) }
            }
        }
    }

    given(name = "бейдж вырос, точка носителя стала зазором — нажатие получает сосед") {
        justRun { interactionConsumer(any()) }
        val small = makeCarrier(events = setOf(otherClick))
        val grown = makeGrownBadgeCarrier(events = setOf(otherClick))
        val shown = mutableStateOf(makeSiblings(lowerEvents = setOf(click), upper = small))
        // Снаружи экрана: при перерисовке Compose сравнил бы и мок, захваченный лямбдой экрана.
        val screenConsumer = { interaction: Interaction -> interactionConsumer(interaction) }
        `when` {
            getUiResult({ SampleScreen(shown.value, interactionConsumer = screenConsumer) }) {
                waitForIdle()
                shown.value = makeSiblings(lowerEvents = setOf(click), upper = grown)
                waitForIdle()
                onNodeWithTag(SCREEN_TAG).performTouchInput { click(makeGrownBadgeGapPoint()) }
            }
            then {
                verifySequence { interactionConsumer(clickInteraction) }
            }
        }
    }

    withGivens(
        nameFn = { case -> "тень бейджа, точка: ${case.arg2}" },
        case(
            arg1 = "в зазоре обрезана",
            arg2 = IntOffset(x = 135, y = 52),
            arg3 = be(Color.White),
        ),
        case(
            arg1 = "за зазором видна",
            arg2 = IntOffset(x = 158, y = 45),
            arg3 = be(Color.White).invert(),
        ),
    ) { name, point, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            getUiResult({ SampleScreen(makeShadowBadgeCarrier()) }) { getScreenPixel(SCREEN_TAG, point) }
        }
    }

    // 4 dp при плотности 2,625 — это 10,5 пикселя: носитель и бейдж должны округлить их одинаково.
    // Левая граница зазора — между точками 330 и 331.
    withGivens(
        nameFn = { case -> "граница зазора при дробной плотности, точка: ${case.arg3}" },
        case(
            arg1 = "носитель виден до зазора",
            arg2 = makeCarrier(events = null),
            arg3 = IntOffset(x = 330, y = 120),
            arg4 = be(Color.Red),
        ),
        case(
            arg1 = "тень бейджа видна до зазора",
            arg2 = makeShadowBadgeCarrier(),
            arg3 = IntOffset(x = 330, y = 121),
            arg4 = be(Color.Red).invert(),
        ),
        case(
            arg1 = "в зазоре нет ни носителя, ни тени бейджа",
            arg2 = makeShadowBadgeCarrier(),
            arg3 = IntOffset(x = 331, y = 120),
            arg4 = be(Color.White),
        ),
    ) { name, component, point, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            getUiResult({
                CompositionLocalProvider(LocalDensity provides Density(density = 2.625f)) { SampleScreen(component) }
            }) { getScreenPixel(SCREEN_TAG, point) }
        }
    }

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
            arg1 = "зазор только у соседнего бейджа — под бейджем без зазора фон носителя",
            arg2 = makePartialGapCarrier(),
            arg3 = IntOffset(x = 45, y = 135),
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
