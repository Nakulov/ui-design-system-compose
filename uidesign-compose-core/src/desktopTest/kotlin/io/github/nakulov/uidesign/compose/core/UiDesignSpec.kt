package io.github.nakulov.uidesign.compose.core

import androidx.compose.ui.test.ExperimentalTestApi
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.uidesign.compose.core.rendering.localComponentRenderers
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
        val themes = mutableListOf<ComponentTheme>()
        getUiResult({
            UiDesign(light, renderers) {
                themes += localComponentTheme.current
                UiDesign(dark) { themes += localComponentTheme.current }
                themes += localComponentTheme.current
            }
        }) { themes.toList() }
    }

    shouldReturnTest(expected = renderers, options = TestOptions(name = "вложенная тема сохраняет отрисовщики")) {
        val found = mutableListOf<ComponentRenderers>()
        getUiResult({
            UiDesign(light, renderers) {
                UiDesign(dark) { found += localComponentRenderers.current }
            }
        }) { found.first() }
    }

    shouldThrowWithMessageTest<IllegalStateException>(
        message = "Нет темы: оберните экран в UiDesign(theme = …, renderers = …)",
    ) {
        getUiResult({ localComponentTheme.current }) {}
    }

    shouldThrowWithMessageTest<IllegalStateException>(
        message = "Нет отрисовщиков: оберните экран в UiDesign(theme = …, renderers = …)",
    ) {
        getUiResult({ UiDesign(light) {} }) {}
    }
})
