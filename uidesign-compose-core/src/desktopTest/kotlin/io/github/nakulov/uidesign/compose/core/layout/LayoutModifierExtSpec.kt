package io.github.nakulov.uidesign.compose.core.layout

import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutDimension
import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutSizing
import io.github.nakulov.uidesign.foundation.size.Size
import io.kotest.core.spec.style.BehaviorSpec

class LayoutModifierExtSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "ширина: ${case.arg1}" },
        case(
            arg1 = LayoutDimension(sizing = LayoutSizing.Hug),
            arg2 = Modifier.widthIn(min = 0.dp, max = Dp.Infinity)
                .heightIn(min = 0.dp, max = Dp.Infinity),
        ),
        case(
            arg1 = LayoutDimension(sizing = LayoutSizing.Hug, min = Size.S, max = Size.Xl3),
            arg2 = Modifier.widthIn(min = 24.dp, max = 64.dp)
                .heightIn(min = 0.dp, max = Dp.Infinity),
        ),
        case(
            arg1 = LayoutDimension(sizing = LayoutSizing.Fill),
            arg2 = Modifier.widthIn(min = 0.dp, max = Dp.Infinity)
                .fillMaxWidth()
                .heightIn(min = 0.dp, max = Dp.Infinity),
        ),
        case(
            arg1 = LayoutDimension(sizing = LayoutSizing.Fill, max = Size.Xl3),
            arg2 = Modifier.widthIn(min = 0.dp, max = 64.dp)
                .fillMaxWidth()
                .heightIn(min = 0.dp, max = Dp.Infinity),
        ),
        case(
            arg1 = LayoutDimension(sizing = LayoutSizing.Fixed(value = Size.Custom(value = 200))),
            arg2 = Modifier.requiredWidth(200.dp)
                .heightIn(min = 0.dp, max = Dp.Infinity),
        ),
        case(
            arg1 = LayoutDimension(sizing = LayoutSizing.Fixed(value = Size.Custom(value = 200)), max = Size.Xl3),
            arg2 = Modifier.requiredWidth(64.dp)
                .heightIn(min = 0.dp, max = Dp.Infinity),
        ),
        case(
            arg1 = LayoutDimension(sizing = LayoutSizing.Fixed(value = Size.Xs), min = Size.S),
            arg2 = Modifier.requiredWidth(24.dp)
                .heightIn(min = 0.dp, max = Dp.Infinity),
        ),
    ) { width, expected ->
        shouldReturnTest(
            expected = expected,
            options = TestOptions(name = "цепочка модификаторов"),
        ) {
            Modifier.makeLayout(makeWidthLayout(width))
        }
    }

    withGivens(
        nameFn = { case -> "высота: ${case.arg1}" },
        case(
            arg1 = LayoutDimension(sizing = LayoutSizing.Hug),
            arg2 = makeHugWidthModifier().heightIn(min = 0.dp, max = Dp.Infinity),
        ),
        case(
            arg1 = LayoutDimension(sizing = LayoutSizing.Hug, min = Size.S, max = Size.Xl3),
            arg2 = makeHugWidthModifier().heightIn(min = 24.dp, max = 64.dp),
        ),
        case(
            arg1 = LayoutDimension(sizing = LayoutSizing.Fill),
            arg2 = makeHugWidthModifier().heightIn(min = 0.dp, max = Dp.Infinity)
                .fillMaxHeight(),
        ),
        case(
            arg1 = LayoutDimension(sizing = LayoutSizing.Fill, max = Size.Xl3),
            arg2 = makeHugWidthModifier().heightIn(min = 0.dp, max = 64.dp)
                .fillMaxHeight(),
        ),
        case(
            arg1 = LayoutDimension(sizing = LayoutSizing.Fixed(value = Size.Custom(value = 200))),
            arg2 = makeHugWidthModifier().requiredHeight(200.dp),
        ),
        case(
            arg1 = LayoutDimension(sizing = LayoutSizing.Fixed(value = Size.Custom(value = 200)), max = Size.Xl3),
            arg2 = makeHugWidthModifier().requiredHeight(64.dp),
        ),
        case(
            arg1 = LayoutDimension(sizing = LayoutSizing.Fixed(value = Size.Xs), min = Size.S),
            arg2 = makeHugWidthModifier().requiredHeight(24.dp),
        ),
    ) { height, expected ->
        shouldReturnTest(
            expected = expected,
            options = TestOptions(name = "цепочка модификаторов"),
        ) {
            Modifier.makeLayout(makeHeightLayout(height))
        }
    }

    shouldReturnTest(
        expected = Modifier.widthIn(min = 0.dp, max = Dp.Infinity)
            .fillMaxWidth()
            .heightIn(min = 0.dp, max = Dp.Infinity),
        options = TestOptions(name = "position Pinned не меняет размеры"),
    ) {
        Modifier.makeLayout(makePinnedLayout())
    }
})
