package io.github.nakulov.uidesign.compose.core.rendering

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.components.badge.Badge
import io.github.nakulov.uidesign.compose.core.UiDesign
import io.github.nakulov.uidesign.compose.core.layout.makeFill
import io.github.nakulov.uidesign.compose.core.screen.getUiResult
import io.github.nakulov.uidesign.compose.core.theme.SampleTheme
import io.github.nakulov.uidesign.core.component.Component
import io.github.nakulov.uidesign.core.layout.Layout
import io.github.nakulov.uidesign.foundation.size.Size
import io.github.nakulov.uidesign.runtime.Interaction
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verifySequence

private const val ROOT_TAG = "root"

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

    withGivens(
        nameFn = { case -> "корень экрана 400 × 300: ${case.arg2}" },
        case(
            arg1 = "fill у корня экрана — всё место",
            arg2 = makeFill(),
            arg3 = Rect(
                left = 0f,
                top = 0f,
                right = 400f,
                bottom = 300f,
            ),
        ),
        case(
            arg1 = "fill с min больше места — начало содержимого не уходит за край",
            arg2 = makeFill().copy(min = Size.Custom(value = 500)),
            arg3 = Rect(
                left = 0f,
                top = 0f,
                right = 500f,
                bottom = 500f,
            ),
        ),
    ) { name, fill, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            val renderers = ComponentRenderersBridge { _, modifier, _ -> Box(modifier.testTag(ROOT_TAG)) }
            getUiResult({
                UiDesign(SampleTheme(), renderers) {
                    Box(Modifier.size(width = 400.dp, height = 300.dp)) {
                        Render(
                            Badge(layout = Layout(width = fill, height = fill)),
                            interactionConsumer = interactionConsumer,
                        )
                    }
                }
            }) {
                onNodeWithTag(ROOT_TAG).fetchSemanticsNode()
                    .boundsInRoot
            }
        }
    }
})
