package io.github.nakulov.uidesign.compose.core.rendering

import androidx.compose.ui.test.ExperimentalTestApi
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.uidesign.components.badge.Badge
import io.github.nakulov.uidesign.compose.core.UiDesign
import io.github.nakulov.uidesign.compose.core.getUiResult
import io.github.nakulov.uidesign.compose.core.theme.SampleTheme
import io.github.nakulov.uidesign.core.component.Component
import io.github.nakulov.uidesign.runtime.Interaction
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verifySequence

@OptIn(ExperimentalTestApi::class)
class RenderSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val interactionConsumer = mockk<(Interaction) -> Unit>()

    given(name = "модель внутри обёртки") {
        val badge = Badge()
        val renderConsumer = mockk<(Component, (Interaction) -> Unit) -> Unit>()
        justRun { renderConsumer(any(), any()) }
        val renderers = ComponentRenderersBridge { component, _, consumer -> renderConsumer(component, consumer) }
        `when` {
            getUiResult({
                UiDesign(SampleTheme(), renderers) { Render(badge, interactionConsumer = interactionConsumer) }
            }) {}
            then {
                verifySequence { renderConsumer(badge, interactionConsumer) }
            }
        }
    }
})
