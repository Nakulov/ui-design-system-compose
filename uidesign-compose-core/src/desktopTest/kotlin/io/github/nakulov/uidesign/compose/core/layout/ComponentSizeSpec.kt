package io.github.nakulov.uidesign.compose.core.layout

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.compose.core.getUiResult
import io.github.nakulov.uidesign.core.layout.Layout
import io.kotest.core.spec.style.BehaviorSpec

private const val BOX_TAG = "box"

@OptIn(ExperimentalTestApi::class)
class ComponentSizeSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "место 400, содержимое 80, ширина: ${case.arg1}" },
        case(arg1 = makeHug(), arg2 = CHILD_SIZE),
        case(arg1 = makeFill(), arg2 = CHILD_SIZE),
        case(arg1 = makeFixed(size = 120), arg2 = 120),
    ) { dimension, expected ->
        shouldReturnTest(expected) {
            val size = Modifier.testTag(BOX_TAG)
                .withComponentSize(Layout(width = dimension, height = dimension))
            getUiResult({
                Box(Modifier.size(PLACE_SIZE.dp)) {
                    Box(size) { Box(Modifier.size(CHILD_SIZE.dp)) }
                }
            }) {
                onNodeWithTag(BOX_TAG).fetchSemanticsNode()
                    .size
                    .width
            }
        }
    }

    shouldReturnTest(expected = 0f, options = TestOptions(name = "компонент больше места не сдвинут влево")) {
        val large = Layout(width = makeFixed(size = 500), height = makeFixed(size = 500))
        getUiResult({
            Box(Modifier.size(PLACE_SIZE.dp)) {
                Box(Modifier.withComponentSize(large)) { Box(Modifier.testTag(BOX_TAG)) }
            }
        }) {
            onNodeWithTag(BOX_TAG).fetchSemanticsNode()
                .positionInRoot
                .x
        }
    }
})
