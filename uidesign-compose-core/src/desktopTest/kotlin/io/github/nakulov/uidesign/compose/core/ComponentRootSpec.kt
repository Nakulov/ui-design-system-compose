package io.github.nakulov.uidesign.compose.core

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.components.container.ContainerEvent
import io.github.nakulov.uidesign.runtime.Interaction
import io.github.nakulov.uidesign.runtime.Payload
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.be
import io.mockk.mockk

// Дольше задержки, с которой Compose показывает нажатие.
private const val PRESS_MILLIS = 200L

@OptIn(ExperimentalTestApi::class)
class ComponentRootSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val click = ContainerEvent.Click(payload = mockk<Payload>())
    val cardClick = ContainerEvent.Click(payload = mockk<Payload>())
    val longPress = ContainerEvent.LongPress(payload = mockk<Payload>())
    val pressable = makeCarrier(events = setOf(click, longPress))
    val longPressable = makeCarrier(events = setOf(longPress))

    withGivens(
        nameFn = { case -> "нажатие: ${case.arg1}" },
        case(
            arg1 = "на носитель",
            arg2 = pressable,
            arg3 = makeCarrierPoint(),
            arg4 = makeSentClick(click),
        ),
        case(
            arg1 = "на бейдж без событий — получает носитель",
            arg2 = pressable,
            arg3 = makeBadgePoint(),
            arg4 = makeSentClick(click),
        ),
        case(
            arg1 = "на бейдж за границей носителя — получает носитель",
            arg2 = pressable,
            arg3 = makeOuterBadgePoint(),
            arg4 = makeSentClick(click),
        ),
        case(
            arg1 = "на вырез — не получает никто",
            arg2 = pressable,
            arg3 = makeGapPoint(),
            arg4 = emptyList(),
        ),
        case(
            arg1 = "на вырез в карточке — получает карточка",
            arg2 = makeCard(events = setOf(click), child = longPressable),
            arg3 = makeGapPoint(),
            arg4 = makeSentClick(click),
        ),
        case(
            arg1 = "на индикатор со своими событиями",
            arg2 = makeActiveBadgeCarrier(events = setOf(longPress), badgeEvents = setOf(click)),
            arg3 = makeBadgePoint(),
            arg4 = makeSentClick(click),
        ),
        case(
            arg1 = "только долгое нажатие, касание короткое",
            arg2 = longPressable,
            arg3 = makeCarrierPoint(),
            arg4 = emptyList(),
        ),
        case(
            arg1 = "на носитель в карточке — карточка не получает",
            arg2 = makeCard(events = setOf(cardClick), child = pressable),
            arg3 = makeCarrierPoint(),
            arg4 = makeSentClick(click),
        ),
        case(
            arg1 = "только долгое нажатие в карточке, касание короткое",
            arg2 = makeCard(events = setOf(click), child = longPressable),
            arg3 = makeCarrierPoint(),
            arg4 = emptyList(),
        ),
        case(
            arg1 = "без событий — получает карточка",
            arg2 = makeCard(events = setOf(click), child = makeCarrier(events = null)),
            arg3 = makeCarrierPoint(),
            arg4 = makeSentClick(click),
        ),
    ) { name, component, point, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            val sent = mutableListOf<Interaction>()
            getUiResult({ SampleScreen(component) { interaction -> sent += interaction } }) {
                onNodeWithTag(SCREEN_TAG).performTouchInput { click(point) }
                sent.toList()
            }
        }
    }

    withGivens(
        nameFn = { case -> "долгое нажатие: ${case.arg1}" },
        case(
            arg1 = "на носитель",
            arg2 = pressable,
            arg3 = makeCarrierPoint(),
            arg4 = makeSentLongPress(longPress),
        ),
        case(
            arg1 = "на бейдж — получает носитель",
            arg2 = pressable,
            arg3 = makeBadgePoint(),
            arg4 = makeSentLongPress(longPress),
        ),
        case(
            arg1 = "на носитель только с Click",
            arg2 = makeCarrier(events = setOf(click)),
            arg3 = makeCarrierPoint(),
            arg4 = makeSentClick(click),
        ),
        case(
            arg1 = "на бейдж, у носителя только Click",
            arg2 = makeCarrier(events = setOf(click)),
            arg3 = makeBadgePoint(),
            arg4 = makeSentClick(click),
        ),
    ) { name, component, point, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            val sent = mutableListOf<Interaction>()
            getUiResult({ SampleScreen(component) { interaction -> sent += interaction } }) {
                onNodeWithTag(SCREEN_TAG).performTouchInput { longClick(point) }
                sent.toList()
            }
        }
    }

    withGivens(
        nameFn = { case -> "выключенный носитель: ${case.arg1}" },
        case(
            arg1 = "нажатие на носитель",
            arg2 = pressable,
            arg3 = makeCarrierPoint(),
        ),
        case(
            arg1 = "нажатие на бейдж",
            arg2 = pressable,
            arg3 = makeBadgePoint(),
        ),
        case(
            arg1 = "в карточке — карточка не получает",
            arg2 = makeCard(events = setOf(cardClick), child = pressable),
            arg3 = makeCarrierPoint(),
        ),
    ) { name, component, point ->
        shouldReturnTest(emptyList(), options = TestOptions(name)) {
            val sent = mutableListOf<Interaction>()
            getUiResult({
                SampleScreen(component, isCarrierEnabled = false) { interaction -> sent += interaction }
            }) {
                onNodeWithTag(SCREEN_TAG).performTouchInput { click(point) }
                sent.toList()
            }
        }
    }

    withGivens(
        nameFn = { case -> "носитель нажат, палец на экране: ${case.arg1}" },
        case(arg1 = "на носителе", arg2 = makeCarrierPoint()),
        case(arg1 = "на бейдже", arg2 = makeBadgePoint()),
    ) { name, point ->
        shouldReturnTest(listOf(true, false), options = TestOptions(name)) {
            val source = MutableInteractionSource()
            val states = mutableListOf<Boolean>()
            getUiResult({
                val isPressed = source.collectIsPressedAsState()
                states += isPressed.value
                SampleScreen(pressable, interactionSource = source)
            }) {
                onNodeWithTag(SCREEN_TAG).performTouchInput { down(point) }
                mainClock.advanceTimeBy(PRESS_MILLIS)
                waitForIdle()
                val held = states.last()
                onNodeWithTag(SCREEN_TAG).performTouchInput { up() }
                waitForIdle()
                listOf(held, states.last())
            }
        }
    }

    shouldReturnTest(
        expected = listOf(true, false),
        options = TestOptions(name = "бейдж исчез под пальцем — носитель не остаётся нажатым"),
    ) {
        val source = MutableInteractionSource()
        val states = mutableListOf<Boolean>()
        val shown = mutableStateOf(pressable)
        getUiResult({
            val isPressed = source.collectIsPressedAsState()
            states += isPressed.value
            SampleScreen(shown.value, interactionSource = source)
        }) {
            onNodeWithTag(SCREEN_TAG).performTouchInput { down(makeBadgePoint()) }
            mainClock.advanceTimeBy(PRESS_MILLIS)
            waitForIdle()
            val held = states.last()
            shown.value = pressable.copy(indicators = null)
            waitForIdle()
            listOf(held, states.last())
        }
    }

    shouldReturnTest(
        expected = IntSize(width = 100, height = 100),
        options = TestOptions(name = "индикатор не меняет размер носителя, метка теста — id"),
    ) {
        getUiResult({ SampleScreen(pressable) }) {
            onNodeWithTag(CARRIER_ID).fetchSemanticsNode()
                .size
        }
    }

    withGivens(
        nameFn = { case -> "вид: ${case.arg1}" },
        case(
            arg1 = "фон носителя",
            arg2 = IntOffset(x = 90, y = 110),
            arg3 = be(Color.Red),
        ),
        case(
            arg1 = "бейдж за границей носителя",
            arg2 = IntOffset(x = 146, y = 34),
            arg3 = be(Color.Blue),
        ),
        case(
            arg1 = "вырез — и в фоне, и в тени",
            arg2 = IntOffset(x = 128, y = 45),
            arg3 = be(Color.White),
        ),
        case(
            arg1 = "содержимое без clip видно за носителем",
            arg2 = IntOffset(x = 200, y = 80),
            arg3 = be(Color.Green),
        ),
        case(
            arg1 = "тень на месте",
            arg2 = IntOffset(x = 90, y = 145),
            arg3 = be(Color.White).invert(),
        ),
    ) { name, point, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            getUiResult({ SampleScreen(makeShadowCarrier()) }) { getScreenPixel(SCREEN_TAG, point) }
        }
    }
})
