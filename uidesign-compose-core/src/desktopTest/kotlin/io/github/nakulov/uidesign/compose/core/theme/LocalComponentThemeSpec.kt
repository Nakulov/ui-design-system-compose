package io.github.nakulov.uidesign.compose.core.theme

import androidx.compose.ui.test.ExperimentalTestApi
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.uidesign.compose.core.screen.getUiResult
import io.kotest.core.spec.style.BehaviorSpec

@OptIn(ExperimentalTestApi::class)
class LocalComponentThemeSpec : BehaviorSpec({
    shouldThrowWithMessageTest<IllegalStateException>(
        message = "Нет темы: оберните экран в UiDesign(theme = …, renderers = …)",
    ) {
        getUiResult({ localComponentTheme.current }) {}
    }
})
