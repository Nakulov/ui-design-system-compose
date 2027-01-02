package io.github.nakulov.uidesign.compose.container.arrangement

import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerHorizontalAlignment
import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerRowAlignment
import io.github.nakulov.uidesign.components.container.definitions.arrangement.ContainerArrangement
import io.github.nakulov.uidesign.components.container.definitions.distribution.horizontal.ContainerHorizontalDistribution
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeFill
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeFixed
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeLayoutIdData
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeMeasurable
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makePlaceable
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeTextPlaceable
import io.github.nakulov.uidesign.compose.core.layout.hug
import io.github.nakulov.uidesign.core.layout.Layout
import io.github.nakulov.uidesign.core.layout.definitions.position.LayoutPosition
import io.github.nakulov.uidesign.core.layout.definitions.position.pinned.LayoutPinReference
import io.github.nakulov.uidesign.core.layout.definitions.position.pinned.horizontal.LayoutPinHorizontal
import io.github.nakulov.uidesign.core.layout.definitions.position.pinned.vertical.LayoutPinVertical
import io.github.nakulov.uidesign.foundation.spacing.Spacing
import io.mockk.every
import io.mockk.mockk

fun makeTextMeasurable(placeable: Placeable): Measurable {
    return makeMeasurable(
        Layout.hug,
        Constraints(maxWidth = 300, maxHeight = 300),
        placeable,
    )
}

fun makeCloseMeasurable(): Measurable {
    return makeMeasurable(
        makeCloseLayout(LayoutPinReference.Edge),
        Constraints(),
        makeTextPlaceable(IntSize(width = 24, height = 24), baseline = 5),
    )
}

// Фото без текста и два текста под ним, промежуток — 8.
fun makePhotoCardChildren(): List<Measurable> {
    return listOf(
        makeMeasurable(
            Layout.hug,
            Constraints(maxWidth = 300, maxHeight = 284),
            makePlaceable(IntSize(width = 100, height = 60)),
        ),
        makeMeasurable(
            Layout.hug,
            Constraints(maxWidth = 300, maxHeight = 224),
            makeTextPlaceable(IntSize(width = 100, height = 20), baseline = 15),
        ),
        makeMeasurable(
            Layout.hug,
            Constraints(maxWidth = 300, maxHeight = 204),
            makeTextPlaceable(IntSize(width = 100, height = 20), baseline = 15),
        ),
    )
}

fun makeBottomRow(): ContainerArrangement {
    return ContainerArrangement.Horizontal(
        alignment = ContainerRowAlignment.Bottom,
        distribution = ContainerHorizontalDistribution.Packed(
            gap = Spacing.S,
            position = ContainerHorizontalAlignment.Start,
        ),
    )
}

// Второй текст выше первого, поэтому его линия — 30, а линия первого — 20 + 15.
fun makeBottomRowChildren(): List<Measurable> {
    return listOf(
        makeMeasurable(
            Layout.hug,
            Constraints(maxWidth = 292, maxHeight = 300),
            makeTextPlaceable(IntSize(width = 100, height = 20), baseline = 15),
        ),
        makeMeasurable(
            Layout.hug,
            Constraints(maxWidth = 192, maxHeight = 300),
            makeTextPlaceable(IntSize(width = 60, height = 40), baseline = 30),
        ),
    )
}

fun makeIntrinsicText(width: Int): IntrinsicMeasurable {
    return makeIntrinsicMeasurable(Layout.hug, width)
}

fun makeIntrinsicClose(width: Int): IntrinsicMeasurable {
    return makeIntrinsicMeasurable(makeCloseLayout(LayoutPinReference.Edge), width)
}

// Ребёнок 24 × 24 в левом нижнем углу, смещения — 8.
fun makeStartBottomLayout(): Layout {
    return Layout(
        width = makeFixed(size = 24),
        height = makeFixed(size = 24),
        position = LayoutPosition.Pinned(
            horizontal = LayoutPinHorizontal.Start(offset = Spacing.S),
            vertical = LayoutPinVertical.Bottom(offset = Spacing.S),
            relativeTo = LayoutPinReference.Edge,
        ),
    )
}

// Ребёнок растянут по обеим осям, смещения — 8.
fun makeStretchLayout(): Layout {
    return Layout(
        width = makeFill(),
        height = makeFill(),
        position = LayoutPosition.Pinned(
            horizontal = LayoutPinHorizontal.Stretch(start = Spacing.S, end = Spacing.S),
            vertical = LayoutPinVertical.Stretch(top = Spacing.S, bottom = Spacing.S),
            relativeTo = LayoutPinReference.Edge,
        ),
    )
}

// Крестик 24 × 24 в правом верхнем углу, смещения — 8.
fun makeCloseLayout(relativeTo: LayoutPinReference): Layout {
    return Layout(
        width = makeFixed(size = 24),
        height = makeFixed(size = 24),
        position = LayoutPosition.Pinned(
            horizontal = LayoutPinHorizontal.End(offset = Spacing.S),
            vertical = LayoutPinVertical.Top(offset = Spacing.S),
            relativeTo = relativeTo,
        ),
    )
}

private fun makeIntrinsicMeasurable(layout: Layout, width: Int): IntrinsicMeasurable {
    val layoutIdData = makeLayoutIdData(layout)
    return mockk {
        every { parentData } returns layoutIdData
        every { maxIntrinsicWidth(Constraints.Infinity) } returns width
    }
}
