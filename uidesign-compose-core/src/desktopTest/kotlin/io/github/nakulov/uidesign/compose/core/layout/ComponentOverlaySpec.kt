package io.github.nakulov.uidesign.compose.core.layout

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.compose.core.screen.getUiResult
import io.kotest.core.spec.style.BehaviorSpec

private const val CHILD_TAG = "child"
private const val TEXT = "текст"

@OptIn(ExperimentalTestApi::class)
class ComponentOverlaySpec : BehaviorSpec({
    val hug = makeHugModifier()
    val fill = makeFillModifier().testTag(CHILD_TAG)
    val fixed80 = makeFixedModifier(CHILD_SIZE)
    val content = Modifier.testTag(CHILD_TAG)
        .size(CHILD_SIZE.dp)
    val small = Modifier.size(SMALL_SIZE.dp)

    withGivens(
        nameFn = { case -> "размер fill, место 400: ${case.arg1}" },
        case<String, @Composable () -> Unit, IntSize>(
            arg1 = "родитель hug, рядом ребёнок 80",
            arg2 = {
                ComponentOverlay(hug) {
                    Box(fill)
                    Box(fixed80)
                }
            },
            arg3 = IntSize(CHILD_SIZE, CHILD_SIZE),
        ),
        case(
            arg1 = "родитель hug, все дети fill — по содержимому",
            arg2 = {
                ComponentOverlay(hug) {
                    Box(fill) { Box(Modifier.size(CHILD_SIZE.dp)) }
                }
            },
            arg3 = IntSize(CHILD_SIZE, CHILD_SIZE),
        ),
        case(
            arg1 = "родитель hug, рядом обёртка hug с ребёнком 80",
            arg2 = {
                ComponentOverlay(hug) {
                    Box(fill)
                    ComponentOverlay(hug) { Box(fixed80) }
                }
            },
            arg3 = IntSize(CHILD_SIZE, CHILD_SIZE),
        ),
        case(
            arg1 = "родитель 200",
            arg2 = {
                ComponentOverlay(makeFixedModifier(FIXED_PARENT_SIZE)) { Box(fill) }
            },
            arg3 = IntSize(FIXED_PARENT_SIZE, FIXED_PARENT_SIZE),
        ),
        case(
            arg1 = "рядом список шириной 80",
            arg2 = {
                ComponentOverlay(hug) {
                    Box(fill)
                    LazyColumn(hug) { item { Box(Modifier.size(CHILD_SIZE.dp)) } }
                }
            },
            arg3 = IntSize(CHILD_SIZE, CHILD_SIZE),
        ),
        case(
            arg1 = "fill только по ширине, рядом ребёнок 80",
            arg2 = {
                ComponentOverlay(hug) {
                    Box(makeFillWidthModifier().testTag(CHILD_TAG)) { Box(small) }
                    Box(fixed80)
                }
            },
            arg3 = IntSize(CHILD_SIZE, SMALL_SIZE),
        ),
        case(
            arg1 = "fill по ширине, после него сосед шириной 120 с fill по высоте",
            arg2 = {
                ComponentOverlay(hug) {
                    Box(makeFillWidthModifier().testTag(CHILD_TAG)) { Box(small) }
                    Box(makeFillHeightModifier(WIDE_SIZE))
                }
            },
            arg3 = IntSize(WIDE_SIZE, SMALL_SIZE),
        ),
        case(
            arg1 = "ширина 120 и fill по высоте, после него сосед высотой 40 с fill по ширине",
            arg2 = {
                ComponentOverlay(hug) {
                    Box(makeFillHeightModifier(WIDE_SIZE).testTag(CHILD_TAG))
                    Box(makeFillWidthModifier()) { Box(small) }
                }
            },
            arg3 = IntSize(WIDE_SIZE, SMALL_SIZE),
        ),
    ) { name, contentAction, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            getUiResult({
                Box(Modifier.size(PLACE_SIZE.dp)) { contentAction() }
            }) {
                onNodeWithTag(CHILD_TAG).fetchSemanticsNode()
                    .size
            }
        }
    }

    given(name = "размер fill, место 400: рядом текст по содержимому") {
        val textSize = getUiResult({
            Box(Modifier.size(PLACE_SIZE.dp)) { BasicText(TEXT, Modifier.testTag(CHILD_TAG)) }
        }) {
            onNodeWithTag(CHILD_TAG).fetchSemanticsNode()
                .size
        }
        shouldReturnTest(textSize) {
            getUiResult({
                Box(Modifier.size(PLACE_SIZE.dp)) {
                    ComponentOverlay(hug) {
                        Box(fill)
                        BasicText(TEXT, hug)
                    }
                }
            }) {
                onNodeWithTag(CHILD_TAG).fetchSemanticsNode()
                    .size
            }
        }
    }

    withGivens(
        nameFn = { case -> "положение ребёнка 80: ${case.arg1}, ${case.arg5}" },
        case(
            arg1 = "по центру, родитель 200",
            arg2 = makeFixedModifier(FIXED_PARENT_SIZE),
            arg3 = fixed80,
            arg4 = Alignment.Center,
            arg5 = LayoutDirection.Ltr,
            arg6 = Offset(x = 60f, y = 60f),
        ),
        case(
            arg1 = "по центру, родитель hug с min 200, ребёнок fill",
            arg2 = makeWideHugModifier(min = FIXED_PARENT_SIZE),
            arg3 = makeFillModifier(),
            arg4 = Alignment.Center,
            arg5 = LayoutDirection.Ltr,
            arg6 = Offset(x = 60f, y = 60f),
        ),
        // Родитель 200 стоит у правого края места 400, ребёнок — у правого края родителя.
        case(
            arg1 = "в начале строки, родитель 200",
            arg2 = makeFixedModifier(FIXED_PARENT_SIZE),
            arg3 = fixed80,
            arg4 = Alignment.TopStart,
            arg5 = LayoutDirection.Rtl,
            arg6 = Offset(x = 320f, y = 0f),
        ),
    ) { name, parent, child, alignment, direction, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            getUiResult({
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    Box(Modifier.size(PLACE_SIZE.dp)) {
                        ComponentOverlay(parent, alignment) {
                            Box(child) { Box(content) }
                        }
                    }
                }
            }) {
                onNodeWithTag(CHILD_TAG).fetchSemanticsNode()
                    .positionInRoot
            }
        }
    }
})
