package io.github.nakulov.uidesign.compose.core.layout

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.uidesign.core.layout.Layout
import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutDimension
import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutSizing
import io.github.nakulov.uidesign.foundation.size.Size
import io.kotest.core.spec.style.BehaviorSpec

class LayoutExtSpec : BehaviorSpec({
    shouldReturnTest(
        expected = Layout(
            width = LayoutDimension(sizing = LayoutSizing.Fill),
            height = LayoutDimension(sizing = LayoutSizing.Hug),
        ),
        options = TestOptions(name = "fillWidth"),
    ) {
        Layout.fillWidth
    }

    shouldReturnTest(
        expected = Layout(
            width = LayoutDimension(sizing = LayoutSizing.Hug),
            height = LayoutDimension(sizing = LayoutSizing.Fill),
        ),
        options = TestOptions(name = "fillHeight"),
    ) {
        Layout.fillHeight
    }

    shouldReturnTest(
        expected = Layout(
            width = LayoutDimension(sizing = LayoutSizing.Fill),
            height = LayoutDimension(sizing = LayoutSizing.Fill),
        ),
        options = TestOptions(name = "fill"),
    ) {
        Layout.fill
    }

    shouldReturnTest(
        expected = Layout(
            width = LayoutDimension(sizing = LayoutSizing.Hug),
            height = LayoutDimension(sizing = LayoutSizing.Hug),
        ),
        options = TestOptions(name = "hug"),
    ) {
        Layout.hug
    }

    shouldReturnTest(
        expected = Layout(
            width = LayoutDimension(sizing = LayoutSizing.Fixed(value = Size.Xl3)),
            height = LayoutDimension(sizing = LayoutSizing.Fixed(value = Size.Xl3)),
        ),
        options = TestOptions(name = "makeSquare"),
    ) {
        Layout.makeSquare(Size.Xl3)
    }
})
