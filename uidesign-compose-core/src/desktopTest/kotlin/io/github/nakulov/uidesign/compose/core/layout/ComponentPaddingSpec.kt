package io.github.nakulov.uidesign.compose.core.layout

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.compose.core.screen.getUiResult
import io.github.nakulov.uidesign.core.padding.Padding
import io.github.nakulov.uidesign.foundation.spacing.Spacing
import io.kotest.core.spec.style.BehaviorSpec

private const val CONTENT_TAG = "content"

@OptIn(ExperimentalTestApi::class)
class ComponentPaddingSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "отступы ${case.arg1}, ${case.arg2}" },
        case(
            arg1 = Padding.All(value = Spacing.S),
            arg2 = LayoutDirection.Ltr,
            arg3 = Rect(
                left = 8f,
                top = 8f,
                right = 92f,
                bottom = 92f,
            ),
        ),
        case(
            arg1 = Padding.Symmetric(horizontal = Spacing.L, vertical = Spacing.Xs),
            arg2 = LayoutDirection.Ltr,
            arg3 = Rect(
                left = 16f,
                top = 4f,
                right = 84f,
                bottom = 96f,
            ),
        ),
        case(
            arg1 = makeSidesPadding(),
            arg2 = LayoutDirection.Ltr,
            arg3 = Rect(
                left = 4f,
                top = 8f,
                right = 84f,
                bottom = 76f,
            ),
        ),
        case(
            arg1 = makeSidesPadding(),
            arg2 = LayoutDirection.Rtl,
            arg3 = Rect(
                left = 16f,
                top = 8f,
                right = 96f,
                bottom = 76f,
            ),
        ),
    ) { padding, direction, expected ->
        shouldReturnTest(expected) {
            val modifier = Modifier.size(size = 100.dp)
                .withComponentPadding(padding)
                .testTag(CONTENT_TAG)
            getUiResult({
                CompositionLocalProvider(LocalLayoutDirection provides direction) { Box(modifier) }
            }) {
                onNodeWithTag(CONTENT_TAG).fetchSemanticsNode()
                    .boundsInRoot
            }
        }
    }
})
