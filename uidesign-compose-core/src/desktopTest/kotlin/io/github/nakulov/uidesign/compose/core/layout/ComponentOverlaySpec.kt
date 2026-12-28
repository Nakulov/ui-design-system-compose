package io.github.nakulov.uidesign.compose.core.layout

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.compose.core.getUiResult
import io.kotest.core.spec.style.BehaviorSpec

private const val CHILD_TAG = "child"

@OptIn(ExperimentalTestApi::class)
class ComponentOverlaySpec : BehaviorSpec({
    val hug = makeHugModifier()
    val fill = makeFillModifier().testTag(CHILD_TAG)
    val fixed80 = makeFixedModifier(CHILD_SIZE)
    val content = Modifier.testTag(CHILD_TAG)
        .size(CHILD_SIZE.dp)

    withGivens(
        nameFn = { case -> "ширина fill, место 400: ${case.arg1}" },
        case<String, @Composable () -> Unit, Int>(
            arg1 = "родитель hug, рядом ребёнок 80",
            arg2 = {
                ComponentOverlay(hug) {
                    Box(fill)
                    Box(fixed80)
                }
            },
            arg3 = CHILD_SIZE,
        ),
        case(
            arg1 = "родитель hug, все дети fill — по содержимому",
            arg2 = {
                ComponentOverlay(hug) {
                    Box(fill) { Box(Modifier.size(CHILD_SIZE.dp)) }
                }
            },
            arg3 = CHILD_SIZE,
        ),
        case(
            arg1 = "родитель hug, рядом обёртка hug с ребёнком 80",
            arg2 = {
                ComponentOverlay(hug) {
                    Box(fill)
                    ComponentOverlay(hug) { Box(fixed80) }
                }
            },
            arg3 = CHILD_SIZE,
        ),
        case(
            arg1 = "родитель 200",
            arg2 = {
                ComponentOverlay(makeFixedModifier(FIXED_PARENT_SIZE)) { Box(fill) }
            },
            arg3 = FIXED_PARENT_SIZE,
        ),
        case(
            arg1 = "рядом список шириной 80",
            arg2 = {
                ComponentOverlay(hug) {
                    Box(fill)
                    LazyColumn(hug) { item { Box(Modifier.size(CHILD_SIZE.dp)) } }
                }
            },
            arg3 = CHILD_SIZE,
        ),
        case(
            arg1 = "рядом текст шириной 80",
            arg2 = {
                ComponentOverlay(hug) {
                    Box(fill)
                    BasicText(text = "текст", modifier = fixed80)
                }
            },
            arg3 = CHILD_SIZE,
        ),
    ) { name, contentAction, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            getUiResult({
                Box(Modifier.size(PLACE_SIZE.dp)) { contentAction() }
            }) {
                onNodeWithTag(CHILD_TAG).fetchSemanticsNode()
                    .size
                    .width
            }
        }
    }

    withGivens(
        nameFn = { case -> "ребёнок 80 по центру: ${case.arg1}" },
        case(
            arg1 = "родитель 200",
            arg2 = makeFixedModifier(FIXED_PARENT_SIZE),
            arg3 = fixed80,
        ),
        case(
            arg1 = "родитель hug с min 200, ребёнок fill",
            arg2 = makeWideHugModifier(min = FIXED_PARENT_SIZE),
            arg3 = makeFillModifier(),
        ),
    ) { name, parent, child ->
        shouldReturnTest(expected = Offset(x = 60f, y = 60f), options = TestOptions(name)) {
            getUiResult({
                Box(Modifier.size(PLACE_SIZE.dp)) {
                    ComponentOverlay(parent, Alignment.Center) {
                        Box(child) { Box(content) }
                    }
                }
            }) {
                onNodeWithTag(CHILD_TAG).fetchSemanticsNode()
                    .positionInRoot
            }
        }
    }
})
