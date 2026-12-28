package io.github.nakulov.uidesign.compose.core

import androidx.compose.ui.test.ExperimentalTestApi
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.uidesign.compose.core.rendering.localComponentRenderers
import io.github.nakulov.uidesign.compose.core.screen.getComposableValues
import io.github.nakulov.uidesign.compose.core.screen.getUiResult
import io.github.nakulov.uidesign.compose.core.theme.ComponentTheme
import io.github.nakulov.uidesign.compose.core.theme.SampleTheme
import io.github.nakulov.uidesign.compose.core.theme.localComponentTheme
import io.github.nakulov.uidesign.core.component.ComponentRenderers
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.mockk

@OptIn(ExperimentalTestApi::class)
class UiDesignSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val light = SampleTheme(isDark = false)
    val dark = SampleTheme(isDark = true)
    val renderers = mockk<ComponentRenderers>()

    shouldReturnTest(
        expected = listOf(
            light,
            dark,
            light,
        ),
        options = TestOptions(name = "вложенная тема действует только внутри себя"),
    ) {
        getComposableValues<ComponentTheme> { themeConsumer ->
            UiDesign(light, renderers) {
                themeConsumer(localComponentTheme.current)
                UiDesign(dark) { themeConsumer(localComponentTheme.current) }
                themeConsumer(localComponentTheme.current)
            }
        }
    }

    shouldReturnTest(
        expected = listOf(renderers),
        options = TestOptions(name = "вложенная тема сохраняет отрисовщики"),
    ) {
        getComposableValues<ComponentRenderers> { renderersConsumer ->
            UiDesign(light, renderers) {
                UiDesign(dark) { renderersConsumer(localComponentRenderers.current) }
            }
        }
    }

    shouldThrowWithMessageTest<IllegalStateException>(
        message = "Нет отрисовщиков: оберните экран в UiDesign(theme = …, renderers = …)",
    ) {
        getUiResult({ UiDesign(light) {} }) {}
    }
})
