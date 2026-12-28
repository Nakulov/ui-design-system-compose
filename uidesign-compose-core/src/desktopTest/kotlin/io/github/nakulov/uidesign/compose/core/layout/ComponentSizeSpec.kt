package io.github.nakulov.uidesign.compose.core.layout

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.compose.core.screen.getUiResult
import io.github.nakulov.uidesign.core.layout.Layout
import io.kotest.core.spec.style.BehaviorSpec

private const val BOX_TAG = "box"

@OptIn(ExperimentalTestApi::class)
class ComponentSizeSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "место 400, содержимое 80, ширина: ${case.arg1}, высота: ${case.arg2}" },
        case(
            arg1 = makeHug(),
            arg2 = makeHug(),
            arg3 = IntSize(CHILD_SIZE, CHILD_SIZE),
        ),
        case(
            arg1 = makeFill(),
            arg2 = makeFill(),
            arg3 = IntSize(CHILD_SIZE, CHILD_SIZE),
        ),
        case(
            arg1 = makeFixed(WIDE_SIZE),
            arg2 = makeHug(),
            arg3 = IntSize(WIDE_SIZE, CHILD_SIZE),
        ),
        case(
            arg1 = makeFill(),
            arg2 = makeFixed(WIDE_SIZE),
            arg3 = IntSize(CHILD_SIZE, WIDE_SIZE),
        ),
    ) { width, height, expected ->
        shouldReturnTest(expected) {
            val size = Modifier.testTag(BOX_TAG)
                .withComponentSize(Layout(width = width, height = height))
            getUiResult({
                Box(Modifier.size(PLACE_SIZE.dp)) {
                    Box(size) { Box(Modifier.size(CHILD_SIZE.dp)) }
                }
            }) {
                onNodeWithTag(BOX_TAG).fetchSemanticsNode()
                    .size
            }
        }
    }

    // Компонент 500 на месте 400 начинается у начала строки и выступает за её конец.
    withGivens(
        nameFn = { case -> "компонент больше места: ${case.arg1}" },
        case(arg1 = LayoutDirection.Ltr, arg2 = 0f),
        case(arg1 = LayoutDirection.Rtl, arg2 = -100f),
    ) { direction, expected ->
        shouldReturnTest(expected) {
            val large = Layout(width = makeFixed(size = 500), height = makeFixed(size = 500))
            val component = Modifier.withComponentSize(large)
                .testTag(BOX_TAG)
            getUiResult({
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    Box(Modifier.size(PLACE_SIZE.dp)) { Box(component) }
                }
            }) {
                onNodeWithTag(BOX_TAG).fetchSemanticsNode()
                    .positionInRoot
                    .x
            }
        }
    }
})
