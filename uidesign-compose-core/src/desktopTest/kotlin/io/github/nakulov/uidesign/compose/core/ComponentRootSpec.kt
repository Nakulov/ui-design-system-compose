package io.github.nakulov.uidesign.compose.core

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.components.container.ContainerEvent
import io.github.nakulov.uidesign.components.container.ContainerInteraction
import io.github.nakulov.uidesign.compose.core.screen.getPressedStates
import io.github.nakulov.uidesign.compose.core.screen.getScreenPixel
import io.github.nakulov.uidesign.compose.core.screen.getUiResult
import io.github.nakulov.uidesign.runtime.Interaction
import io.github.nakulov.uidesign.runtime.Payload
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.be
import io.mockk.confirmVerified
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verifySequence

@OptIn(ExperimentalTestApi::class)
class ComponentRootSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // На экран мок идёт через лямбду: Compose сравнивает параметры, и verifySequence увидел бы лишние вызовы equals.
    val interactionConsumer = mockk<(Interaction) -> Unit>()
    val click = ContainerEvent.Click(payload = mockk<Payload>())
    val cardClick = ContainerEvent.Click(payload = mockk<Payload>())
    val carrierClick = ContainerEvent.Click(payload = mockk<Payload>())
    val longPress = ContainerEvent.LongPress(payload = mockk<Payload>())
    val pressable = makeCarrier(events = setOf(click, longPress))
    val longPressable = makeCarrier(events = setOf(longPress))
    val clickInteraction = ContainerInteraction.Click(event = click)
    val longPressInteraction = ContainerInteraction.LongPress(event = longPress)

    withGivens(
        nameFn = { case -> "нажатие ${case.arg1}, точка: ${case.arg3}" },
        case(
            arg1 = "на носитель",
            arg2 = pressable,
            arg3 = makeCarrierPoint(),
        ),
        case(
            arg1 = "на бейдж без событий — получает носитель",
            arg2 = pressable,
            arg3 = makeBadgePoint(),
        ),
        case(
            arg1 = "на бейдж за границей носителя — получает носитель",
            arg2 = pressable,
            arg3 = makeOuterBadgePoint(),
        ),
        case(
            arg1 = "на бейдж без зазора — получает носитель",
            arg2 = makeGaplessCarrier(events = setOf(click)),
            arg3 = makeBadgePoint(),
        ),
        case(
            arg1 = "на вырез в карточке — получает карточка",
            arg2 = makeCard(events = setOf(click), child = longPressable),
            arg3 = makeGapPoint(),
        ),
        case(
            arg1 = "на индикатор со своими событиями — носитель не получает",
            arg2 = makeActiveBadgeCarrier(events = setOf(carrierClick), badgeEvents = setOf(click)),
            arg3 = makeBadgePoint(),
        ),
        case(
            arg1 = "на носитель в карточке — карточка не получает",
            arg2 = makeCard(events = setOf(cardClick), child = pressable),
            arg3 = makeCarrierPoint(),
        ),
        case(
            arg1 = "на носитель без событий — получает карточка",
            arg2 = makeCard(events = setOf(click), child = makeCarrier(events = null)),
            arg3 = makeCarrierPoint(),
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

    withGivens(
        nameFn = { case -> "нажатие ${case.arg1}, точка: ${case.arg3}, носитель включён: ${case.arg4}" },
        case(
            arg1 = "на вырез",
            arg2 = pressable,
            arg3 = makeGapPoint(),
            arg4 = true,
        ),
        case(
            arg1 = "короткое, у носителя только долгое",
            arg2 = longPressable,
            arg3 = makeCarrierPoint(),
            arg4 = true,
        ),
        case(
            arg1 = "короткое, у носителя в карточке только долгое",
            arg2 = makeCard(events = setOf(click), child = longPressable),
            arg3 = makeCarrierPoint(),
            arg4 = true,
        ),
        case(
            arg1 = "на носитель",
            arg2 = pressable,
            arg3 = makeCarrierPoint(),
            arg4 = false,
        ),
        case(
            arg1 = "на бейдж",
            arg2 = pressable,
            arg3 = makeBadgePoint(),
            arg4 = false,
        ),
        case(
            arg1 = "на носитель в карточке",
            arg2 = makeCard(events = setOf(cardClick), child = pressable),
            arg3 = makeCarrierPoint(),
            arg4 = false,
        ),
    ) { _, component, point, isCarrierEnabled ->
        `when` {
            getUiResult({
                SampleScreen(component, isCarrierEnabled) { interaction -> interactionConsumer(interaction) }
            }) {
                onNodeWithTag(SCREEN_TAG).performTouchInput { click(point) }
            }
            then {
                confirmVerified(interactionConsumer)
            }
        }
    }

    withGivens(
        nameFn = { case -> "долгое нажатие ${case.arg1}, точка: ${case.arg3}" },
        case(
            arg1 = "на носитель",
            arg2 = pressable,
            arg3 = makeCarrierPoint(),
            arg4 = longPressInteraction,
        ),
        case(
            arg1 = "на бейдж — получает носитель",
            arg2 = pressable,
            arg3 = makeBadgePoint(),
            arg4 = longPressInteraction,
        ),
        case(
            arg1 = "на носитель только с Click",
            arg2 = makeCarrier(events = setOf(click)),
            arg3 = makeCarrierPoint(),
            arg4 = clickInteraction,
        ),
        case(
            arg1 = "на бейдж, у носителя только Click",
            arg2 = makeCarrier(events = setOf(click)),
            arg3 = makeBadgePoint(),
            arg4 = clickInteraction,
        ),
    ) { _, component, point, expected ->
        justRun { interactionConsumer(any()) }
        `when` {
            getUiResult({ SampleScreen(component) { interaction -> interactionConsumer(interaction) } }) {
                onNodeWithTag(SCREEN_TAG).performTouchInput { longClick(point) }
            }
            then {
                verifySequence { interactionConsumer(expected) }
            }
        }
    }

    withGivens(
        nameFn = { case -> "палец на экране, точка: ${case.arg2}" },
        case(arg1 = "носитель нажат, палец на носителе", arg2 = makeCarrierPoint()),
        case(arg1 = "носитель нажат, палец на бейдже", arg2 = makeBadgePoint()),
    ) { name, point ->
        shouldReturnTest(listOf(true, false), options = TestOptions(name)) {
            getPressedStates(
                tag = SCREEN_TAG,
                point = point,
                screenConsumer = { source -> SampleScreen(pressable, interactionSource = source) },
                releaseConsumer = { onNodeWithTag(SCREEN_TAG).performTouchInput { up() } },
            )
        }
    }

    shouldReturnTest(
        expected = listOf(true, false),
        options = TestOptions(name = "бейдж исчез под пальцем — носитель не остаётся нажатым"),
    ) {
        val shown = mutableStateOf(pressable)
        getPressedStates(
            tag = SCREEN_TAG,
            point = makeBadgePoint(),
            screenConsumer = { source -> SampleScreen(shown.value, interactionSource = source) },
            releaseConsumer = { shown.value = pressable.copy(indicators = null) },
        )
    }

    withGivens(
        nameFn = { case -> "размер носителя, layout корня: ${case.arg2.layout}" },
        case(
            arg1 = "индикатор не меняет размер носителя, метка теста — testId",
            arg2 = pressable,
            arg3 = IntSize(width = 100, height = 100),
        ),
        case(
            arg1 = "носитель с fill занимает карточку",
            arg2 = makeCard(events = null, child = makeFillCarrier()),
            arg3 = IntSize(width = 200, height = 200),
        ),
    ) { name, component, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            getUiResult({ SampleScreen(component) }) {
                onNodeWithTag(CARRIER_TAG).fetchSemanticsNode()
                    .size
            }
        }
    }

    withGivens(
        nameFn = { case -> "вид, точка: ${case.arg3}" },
        case(
            arg1 = "фон носителя",
            arg2 = makeShadowCarrier(),
            arg3 = IntOffset(x = 90, y = 110),
            arg4 = be(Color.Red),
        ),
        case(
            arg1 = "содержимое без clip видно за носителем",
            arg2 = makeShadowCarrier(),
            arg3 = IntOffset(x = 200, y = 80),
            arg4 = be(Color.Green),
        ),
        case(
            arg1 = "тень на месте",
            arg2 = makeShadowCarrier(),
            arg3 = IntOffset(x = 90, y = 145),
            arg4 = be(Color.White).invert(),
        ),
        case(
            arg1 = "в отступе — фон носителя",
            arg2 = makePaddedCarrier(),
            arg3 = IntOffset(x = 48, y = 48),
            arg4 = be(Color.Red),
        ),
        case(
            arg1 = "содержимое сдвинуто на отступ",
            arg2 = makePaddedCarrier(),
            arg3 = IntOffset(x = 60, y = 60),
            arg4 = be(Color.Green),
        ),
        case(
            arg1 = "фон носителя с fill — на всю карточку",
            arg2 = makeCard(events = null, child = makeFillCarrier()),
            arg3 = IntOffset(x = 200, y = 200),
            arg4 = be(Color.Red),
        ),
    ) { name, component, point, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            getUiResult({ SampleScreen(component) }) { getScreenPixel(SCREEN_TAG, point) }
        }
    }
})
