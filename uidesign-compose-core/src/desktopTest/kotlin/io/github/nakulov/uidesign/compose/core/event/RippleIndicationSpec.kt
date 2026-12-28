package io.github.nakulov.uidesign.compose.core.event

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.IntOffset
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.components.container.ContainerEvent
import io.github.nakulov.uidesign.compose.core.CARRIER_COLOR
import io.github.nakulov.uidesign.compose.core.SCREEN_TAG
import io.github.nakulov.uidesign.compose.core.SampleScreen
import io.github.nakulov.uidesign.compose.core.UiDesign
import io.github.nakulov.uidesign.compose.core.makeAppearance
import io.github.nakulov.uidesign.compose.core.makeCarrier
import io.github.nakulov.uidesign.compose.core.makeCarrierPoint
import io.github.nakulov.uidesign.compose.core.makeRipple
import io.github.nakulov.uidesign.compose.core.makeRoundedCarrier
import io.github.nakulov.uidesign.compose.core.makeShadowCarrier
import io.github.nakulov.uidesign.compose.core.makeStrokedCarrier
import io.github.nakulov.uidesign.compose.core.makeSurfacePoint
import io.github.nakulov.uidesign.compose.core.screen.getScreenPixel
import io.github.nakulov.uidesign.compose.core.screen.getUiResult
import io.github.nakulov.uidesign.compose.core.theme.SampleTheme
import io.github.nakulov.uidesign.core.component.ComponentRenderers
import io.github.nakulov.uidesign.runtime.Payload
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.be
import io.mockk.every
import io.mockk.mockk
import io.mockk.spyk

@OptIn(ExperimentalTestApi::class)
class RippleIndicationSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val events = setOf(ContainerEvent.Click(payload = mockk<Payload>()))
    val pressable = makeCarrier(events)
    val yellowTheme = spyk(SampleTheme()) {
        every { getRipple(any()) } returns makeRipple(Color.Yellow)
    }
    // Темы сравниваются по значению: равную Compose за новую не посчитает.
    val cyanTheme = spyk(SampleTheme(isDark = true)) {
        every { getRipple(any()) } returns makeRipple(Color.Cyan)
    }

    withGivens(
        nameFn = { case -> "палец на носителе, точка: ${case.arg3}, носитель включён: ${case.arg4}" },
        case(
            arg1 = "волна над наложением",
            arg2 = makeStrokedCarrier(events),
            arg3 = makeSurfacePoint(),
            arg4 = true,
            arg5 = be(Color.Yellow),
        ),
        case(
            arg1 = "обводка над волной",
            arg2 = makeStrokedCarrier(events),
            arg3 = IntOffset(x = 41, y = 90),
            arg4 = true,
            arg5 = be(Color.Green),
        ),
        case(
            arg1 = "за скруглением волны нет",
            arg2 = makeRoundedCarrier().copy(events = events),
            arg3 = IntOffset(x = 137, y = 137),
            arg4 = true,
            arg5 = be(Color.White),
        ),
        case(
            arg1 = "тень волна не закрывает",
            arg2 = makeShadowCarrier().copy(events = events),
            arg3 = IntOffset(x = 90, y = 145),
            arg4 = true,
            arg5 = be(Color.Yellow).invert(),
        ),
        case(
            arg1 = "тень нажимаемого не обрезана",
            arg2 = makeShadowCarrier().copy(events = events),
            arg3 = IntOffset(x = 90, y = 145),
            arg4 = true,
            arg5 = be(Color.White).invert(),
        ),
        case(
            arg1 = "содержимое нажимаемого за границей обрезано и без clip",
            arg2 = makeShadowCarrier().copy(events = events),
            arg3 = IntOffset(x = 200, y = 80),
            arg4 = true,
            arg5 = be(Color.White),
        ),
        case(
            arg1 = "бейдж волна не закрывает",
            arg2 = pressable,
            arg3 = IntOffset(x = 136, y = 44),
            arg4 = true,
            arg5 = be(Color.Blue),
        ),
        case(
            arg1 = "у выключенного волны нет",
            arg2 = pressable,
            arg3 = makeSurfacePoint(),
            arg4 = false,
            arg5 = be(Color.Red),
        ),
        case(
            arg1 = "у носителя без событий волны нет",
            arg2 = makeCarrier(events = null),
            arg3 = makeSurfacePoint(),
            arg4 = true,
            arg5 = be(Color.Red),
        ),
    ) { name, component, point, isCarrierEnabled, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            getUiResult({ SampleScreen(component, isCarrierEnabled, theme = yellowTheme) }) {
                onNodeWithTag(SCREEN_TAG).performTouchInput { down(makeCarrierPoint()) }
                getScreenPixel(SCREEN_TAG, point)
            }
        }
    }

    withGivens(
        nameFn = { case -> "палец на носителе, отклик темы: ${case.arg2}" },
        case(
            arg1 = "нажатие без наведения",
            arg2 = makeRipple(Color.Yellow).copy(hoverAlpha = null),
            arg3 = Color.Yellow,
        ),
        case(
            arg1 = "нажатие выключено",
            arg2 = makeRipple(Color.Yellow).copy(pressAlpha = null),
            arg3 = Color.Red,
        ),
        case(
            arg1 = "отклика нет",
            arg2 = null,
            arg3 = Color.Red,
        ),
    ) { name, ripple, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            every { yellowTheme.getRipple(any()) } returns ripple
            getUiResult({ SampleScreen(pressable, theme = yellowTheme) }) {
                onNodeWithTag(SCREEN_TAG).performTouchInput { down(makeCarrierPoint()) }
                getScreenPixel(SCREEN_TAG, makeSurfacePoint())
            }
        }
    }

    withGivens(
        nameFn = { case -> "мышь над носителем, отклик темы: ${case.arg2}" },
        case(
            arg1 = "подсветка без нажатия",
            arg2 = makeRipple(Color.Yellow).copy(pressAlpha = null),
            arg3 = Color.Yellow,
        ),
        case(
            arg1 = "подсветка выключена",
            arg2 = makeRipple(Color.Yellow).copy(hoverAlpha = null),
            arg3 = Color.Red,
        ),
    ) { name, ripple, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            every { yellowTheme.getRipple(any()) } returns ripple
            getUiResult({ SampleScreen(pressable, theme = yellowTheme) }) {
                onNodeWithTag(SCREEN_TAG).performMouseInput { moveTo(makeCarrierPoint()) }
                getScreenPixel(SCREEN_TAG, makeSurfacePoint())
            }
        }
    }

    shouldReturnTest(
        expected = Color.Cyan,
        options = TestOptions(name = "тема сменилась во время нажатия — волна осталась и сменила цвет"),
    ) {
        val theme = mutableStateOf(yellowTheme)
        getUiResult({ SampleScreen(pressable, theme = theme.value) }) {
            onNodeWithTag(SCREEN_TAG).performTouchInput { down(makeCarrierPoint()) }
            waitForIdle()
            theme.value = cyanTheme
            getScreenPixel(SCREEN_TAG, makeSurfacePoint())
        }
    }

    shouldReturnTest(expected = Color.Cyan, options = TestOptions(name = "вложенная тема — волна её цвета")) {
        getUiResult({
            UiDesign(yellowTheme, mockk<ComponentRenderers>()) { SampleScreen(pressable, theme = cyanTheme) }
        }) {
            onNodeWithTag(SCREEN_TAG).performTouchInput { down(makeCarrierPoint()) }
            getScreenPixel(SCREEN_TAG, makeSurfacePoint())
        }
    }

    shouldReturnTest(expected = Color.Yellow, options = TestOptions(name = "тема получает вид компонента")) {
        val redOnlyTheme = spyk(SampleTheme()) {
            every { getRipple(any()) } returns null
            every { getRipple(makeAppearance(CARRIER_COLOR)) } returns makeRipple(Color.Yellow)
        }
        getUiResult({ SampleScreen(pressable, theme = redOnlyTheme) }) {
            onNodeWithTag(SCREEN_TAG).performTouchInput { down(makeCarrierPoint()) }
            getScreenPixel(SCREEN_TAG, makeSurfacePoint())
        }
    }

    shouldReturnTest(expected = Color.Red, options = TestOptions(name = "выключен во время нажатия — волны нет")) {
        val isEnabled = mutableStateOf(value = true)
        getUiResult({ SampleScreen(pressable, isEnabled.value, theme = yellowTheme) }) {
            onNodeWithTag(SCREEN_TAG).performTouchInput { down(makeCarrierPoint()) }
            waitForIdle()
            isEnabled.value = false
            getScreenPixel(SCREEN_TAG, makeSurfacePoint())
        }
    }
})
