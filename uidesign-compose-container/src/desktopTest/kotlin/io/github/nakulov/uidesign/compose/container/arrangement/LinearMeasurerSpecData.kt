package io.github.nakulov.uidesign.compose.container.arrangement

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerHorizontalAlignment
import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerRowAlignment
import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerVerticalAlignment
import io.github.nakulov.uidesign.components.container.definitions.arrangement.ContainerArrangement
import io.github.nakulov.uidesign.components.container.definitions.distribution.horizontal.ContainerHorizontalDistribution
import io.github.nakulov.uidesign.components.container.definitions.distribution.line.ContainerLineDistribution
import io.github.nakulov.uidesign.components.container.definitions.distribution.vertical.ContainerVerticalDistribution
import io.github.nakulov.uidesign.compose.core.layout.fillHeight
import io.github.nakulov.uidesign.compose.core.layout.fillWidth
import io.github.nakulov.uidesign.compose.core.layout.hug
import io.github.nakulov.uidesign.core.layout.Layout
import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutDimension
import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutSizing
import io.github.nakulov.uidesign.foundation.size.Size
import io.github.nakulov.uidesign.foundation.spacing.Spacing
import androidx.compose.ui.layout.Layout as ComposeLayout

fun makeFixed(size: Int): LayoutDimension {
    return LayoutDimension(sizing = LayoutSizing.Fixed(value = Size.Custom(value = size)))
}

fun makeHug(): LayoutDimension {
    return LayoutDimension(sizing = LayoutSizing.Hug)
}

fun makeFill(): LayoutDimension {
    return LayoutDimension(sizing = LayoutSizing.Fill)
}

fun makeMaxFill(max: Int): LayoutDimension {
    return LayoutDimension(sizing = LayoutSizing.Fill, max = Size.Custom(value = max))
}

fun makeMinFill(min: Int): LayoutDimension {
    return LayoutDimension(sizing = LayoutSizing.Fill, min = Size.Custom(value = min))
}

fun makeBlock(size: IntSize, layout: Layout): SceneChild {
    return SceneChild(layout) { modifier ->
        ComposeLayout(modifier) { _, constraints ->
            layout(constraints.constrainWidth(size.width), constraints.constrainHeight(size.height)) {
                // Внутри блока располагать нечего.
            }
        }
    }
}

fun makeHugBlock(size: IntSize): SceneChild {
    return makeBlock(size, Layout.hug)
}

fun makeDivider(): SceneChild {
    return makeBlock(IntSize.Zero, Layout(width = makeFixed(size = 1), height = makeFill()))
}

fun makeText(size: IntSize, baseline: Int): SceneChild {
    return SceneChild(Layout.hug) { modifier ->
        ComposeLayout(modifier) { _, _ ->
            layout(
                size.width,
                size.height,
                mapOf(FirstBaseline to baseline),
            ) {
                // Внутри текста располагать нечего.
            }
        }
    }
}

fun makeLazyColumn(itemCount: Int): SceneChild {
    return SceneChild(Layout.hug) { modifier ->
        LazyColumn(modifier) {
            items(itemCount) {
                Box(Modifier.size(width = 50.dp, height = 10.dp))
            }
        }
    }
}

fun makeLazyRow(layout: Layout): SceneChild {
    return SceneChild(layout) { modifier ->
        LazyRow(modifier) {
            items(count = 2) {
                Box(Modifier.size(width = 50.dp, height = 10.dp))
            }
        }
    }
}

fun makeStretchedColumn(): List<SceneChild> {
    return listOf(
        makeHugBlock(IntSize(width = 80, height = 20)),
        makeBlock(IntSize.Zero, Layout(width = makeFill(), height = makeFixed(size = 1))),
    )
}

fun makeStretchedColumnBounds(): List<IntRect> {
    return listOf(
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 80, height = 21)),
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 80, height = 20)),
        IntRect(IntOffset(x = 0, y = 20), IntSize(width = 80, height = 1)),
    )
}

// Ребёнок 80, fill с min 100 и ещё один fill.
fun makeMinColumn(): List<SceneChild> {
    return listOf(
        makeHugBlock(IntSize(width = 80, height = 20)),
        makeBlock(IntSize(width = 0, height = 10), Layout(width = makeMinFill(min = 100), height = makeHug())),
        makeBlock(IntSize(width = 0, height = 10), Layout.fillWidth),
    )
}

fun makeMinColumnBounds(): List<IntRect> {
    return listOf(
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 100, height = 40)),
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 80, height = 20)),
        IntRect(IntOffset(x = 0, y = 20), IntSize(width = 100, height = 10)),
        IntRect(IntOffset(x = 0, y = 30), IntSize(width = 100, height = 10)),
    )
}

fun makeNarrowMinColumnBounds(): List<IntRect> {
    return listOf(
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 90, height = 40)),
        IntRect(IntOffset(x = 10, y = 0), IntSize(width = 80, height = 20)),
        IntRect(IntOffset(x = -10, y = 20), IntSize(width = 100, height = 10)),
        IntRect(IntOffset(x = 0, y = 30), IntSize(width = 90, height = 10)),
    )
}

// Текст высотой 40 и разделитель fill с min 60.
fun makeMinDividerRow(): List<SceneChild> {
    return listOf(
        makeHugBlock(IntSize(width = 50, height = 40)),
        makeBlock(IntSize.Zero, Layout(width = makeFixed(size = 1), height = makeMinFill(min = 60))),
    )
}

fun makeMinDividerRowBounds(): List<IntRect> {
    return listOf(
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 51, height = 60)),
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 50, height = 40)),
        IntRect(IntOffset(x = 50, y = 0), IntSize(width = 1, height = 60)),
    )
}

fun makeMaxRow(): List<SceneChild> {
    return listOf(
        makeBlock(IntSize(width = 0, height = 10), Layout(width = makeMaxFill(max = 64), height = makeHug())),
        makeBlock(IntSize(width = 0, height = 10), Layout.fillWidth),
    )
}

fun makeMaxRowBounds(): List<IntRect> {
    return listOf(
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 300, height = 10)),
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 64, height = 10)),
        IntRect(IntOffset(x = 64, y = 0), IntSize(width = 236, height = 10)),
    )
}

fun makeDividerRow(): List<SceneChild> {
    return listOf(makeBlock(IntSize(width = 50, height = 40), Layout.fillWidth), makeDivider())
}

fun makeDividerRowBounds(): List<IntRect> {
    return listOf(
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 300, height = 40)),
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 299, height = 40)),
        IntRect(IntOffset(x = 299, y = 0), IntSize(width = 1, height = 40)),
    )
}

fun makeLazyListColumn(): List<SceneChild> {
    return listOf(makeLazyColumn(itemCount = 2), makeHugBlock(IntSize(width = 30, height = 20)))
}

fun makeLazyListColumnBounds(): List<IntRect> {
    return listOf(
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 50, height = 40)),
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 50, height = 20)),
        IntRect(IntOffset(x = 0, y = 20), IntSize(width = 30, height = 20)),
    )
}

fun makeShrunkRow(): List<SceneChild> {
    return listOf(makeHugBlock(IntSize(width = 250, height = 10)), makeHugBlock(IntSize(width = 100, height = 10)))
}

fun makeShrunkRowBounds(): List<IntRect> {
    return listOf(
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 300, height = 10)),
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 250, height = 10)),
        IntRect(IntOffset(x = 250, y = 0), IntSize(width = 50, height = 10)),
    )
}

// Место единственного ребёнка, который занял контейнер целиком.
fun makeFullBounds(size: IntSize): List<IntRect> {
    return listOf(IntRect(IntOffset.Zero, size), IntRect(IntOffset.Zero, size))
}

// Текст во всю ширину и кнопка во всю высоту.
fun makeButtonRow(): List<SceneChild> {
    return listOf(
        makeBlock(IntSize(width = 100, height = 40), Layout.fillWidth),
        makeBlock(IntSize(width = 60, height = 20), Layout.fillHeight),
    )
}

fun makeLazyButtonRow(layout: Layout): List<SceneChild> {
    return listOf(makeBlock(IntSize(width = 100, height = 40), Layout.fillWidth), makeLazyRow(layout))
}

fun makeButtonRowBounds(): List<IntRect> {
    return listOf(
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 300, height = 40)),
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 240, height = 40)),
        IntRect(IntOffset(x = 240, y = 0), IntSize(width = 60, height = 40)),
    )
}

fun makeIconButtonRow(): List<SceneChild> {
    return listOf(
        makeHugBlock(IntSize(width = 24, height = 24)),
        makeBlock(IntSize(width = 100, height = 40), Layout.fillWidth),
        makeBlock(IntSize(width = 60, height = 20), Layout.fillHeight),
    )
}

fun makeIconButtonRowBounds(): List<IntRect> {
    return listOf(
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 300, height = 40)),
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 24, height = 24)),
        IntRect(IntOffset(x = 24, y = 0), IntSize(width = 216, height = 40)),
        IntRect(IntOffset(x = 240, y = 0), IntSize(width = 60, height = 40)),
    )
}

fun makeTwoButtonRow(): List<SceneChild> {
    return listOf(
        makeBlock(IntSize(width = 100, height = 40), Layout.fillWidth),
        makeBlock(IntSize(width = 200, height = 20), Layout.fillHeight),
        makeBlock(IntSize(width = 200, height = 20), Layout.fillHeight),
    )
}

fun makeTwoButtonRowBounds(): List<IntRect> {
    return listOf(
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 300, height = 40)),
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 0, height = 40)),
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 200, height = 40)),
        IntRect(IntOffset(x = 200, y = 0), IntSize(width = 100, height = 40)),
    )
}

// Фото во всю высоту и кнопка во всю ширину.
fun makePhotoColumn(): List<SceneChild> {
    return listOf(
        makeBlock(IntSize(width = 80, height = 50), Layout.fillHeight),
        makeBlock(IntSize(width = 60, height = 20), Layout.fillWidth),
    )
}

fun makePhotoColumnBounds(): List<IntRect> {
    return listOf(
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 80, height = 300)),
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 80, height = 280)),
        IntRect(IntOffset(x = 0, y = 280), IntSize(width = 80, height = 20)),
    )
}

fun makeBaselineChildren(): List<SceneChild> {
    return listOf(
        makeText(IntSize(width = 30, height = 20), baseline = 15),
        makeHugBlock(IntSize(width = 10, height = 10)),
        makeDivider(),
    )
}

fun makeBaselineBounds(): List<IntRect> {
    return listOf(
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 41, height = 20)),
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 30, height = 20)),
        IntRect(IntOffset(x = 30, y = 5), IntSize(width = 10, height = 10)),
        IntRect(IntOffset(x = 40, y = 0), IntSize(width = 1, height = 20)),
    )
}

fun makeBaselineFillChildren(): List<SceneChild> {
    return listOf(
        makeText(IntSize(width = 30, height = 20), baseline = 15),
        makeHugBlock(IntSize(width = 10, height = 40)),
        makeBlock(IntSize(width = 20, height = 10), Layout.fillHeight),
    )
}

fun makeBaselineFillBounds(): List<IntRect> {
    return listOf(
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 60, height = 45)),
        IntRect(IntOffset(x = 0, y = 25), IntSize(width = 30, height = 20)),
        IntRect(IntOffset(x = 30, y = 0), IntSize(width = 10, height = 40)),
        IntRect(IntOffset(x = 40, y = 0), IntSize(width = 20, height = 45)),
    )
}

fun makeWrapChildren(): List<SceneChild> {
    return listOf(
        makeHugBlock(IntSize(width = 200, height = 20)),
        makeHugBlock(IntSize(width = 80, height = 10)),
        makeHugBlock(IntSize(width = 150, height = 10)),
    )
}

fun makeWrapBounds(): List<IntRect> {
    return listOf(
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 288, height = 34)),
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 200, height = 20)),
        IntRect(IntOffset(x = 208, y = 0), IntSize(width = 80, height = 10)),
        IntRect(IntOffset(x = 0, y = 24), IntSize(width = 150, height = 10)),
    )
}

fun makeWrapFillChildren(): List<SceneChild> {
    return listOf(
        makeHugBlock(IntSize(width = 200, height = 10)),
        makeBlock(IntSize(width = 0, height = 10), Layout.fillWidth),
        makeHugBlock(IntSize(width = 300, height = 10)),
        makeBlock(IntSize(width = 0, height = 10), Layout.fillWidth),
    )
}

fun makeWrapFillBounds(): List<IntRect> {
    return listOf(
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 300, height = 30)),
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 200, height = 10)),
        IntRect(IntOffset(x = 208, y = 0), IntSize(width = 92, height = 10)),
        IntRect(IntOffset(x = 0, y = 10), IntSize(width = 300, height = 10)),
        IntRect(IntOffset(x = 0, y = 20), IntSize(width = 300, height = 10)),
    )
}

fun makeWrapCrossFillChildren(): List<SceneChild> {
    return listOf(
        makeHugBlock(IntSize(width = 40, height = 20)),
        makeBlock(IntSize(width = 40, height = 10), Layout.fillHeight),
    )
}

fun makeWrapCrossFillBounds(): List<IntRect> {
    return listOf(
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 88, height = 20)),
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 40, height = 20)),
        IntRect(IntOffset(x = 48, y = 0), IntSize(width = 40, height = 20)),
    )
}

// Каждый ребёнок занимает свою строку, высоту обоим задаёт только контейнер.
fun makeFillLines(firstHeight: LayoutDimension): List<SceneChild> {
    return listOf(
        makeBlock(IntSize.Zero, Layout(width = makeFixed(size = 200), height = firstHeight)),
        makeBlock(IntSize.Zero, Layout(width = makeFixed(size = 200), height = makeFill())),
    )
}

fun makeFillLineBounds(first: Int, second: Int): List<IntRect> {
    return listOf(
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 200, height = 100)),
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 200, height = first)),
        IntRect(IntOffset(x = 0, y = first), IntSize(width = 200, height = second)),
    )
}

fun makeWrapColumnChildren(): List<SceneChild> {
    return listOf(
        makeHugBlock(IntSize(width = 10, height = 30)),
        makeHugBlock(IntSize(width = 20, height = 50)),
        makeHugBlock(IntSize(width = 30, height = 60)),
    )
}

fun makeWrapColumnBounds(): List<IntRect> {
    return listOf(
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 54, height = 100)),
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 10, height = 30)),
        IntRect(IntOffset(x = 0, y = 50), IntSize(width = 20, height = 50)),
        IntRect(IntOffset(x = 24, y = 0), IntSize(width = 30, height = 60)),
    )
}

fun makeRow(alignment: ContainerRowAlignment): ContainerArrangement {
    return ContainerArrangement.Horizontal(alignment = alignment, distribution = makeStartDistribution(Spacing.Zero))
}

fun makeColumn(alignment: ContainerHorizontalAlignment): ContainerArrangement {
    return ContainerArrangement.Vertical(
        alignment = alignment,
        distribution = ContainerVerticalDistribution.Packed(
            gap = Spacing.Zero,
            position = ContainerVerticalAlignment.Top,
        ),
    )
}

fun makeWrapRow(lineDistribution: ContainerLineDistribution): ContainerArrangement {
    return ContainerArrangement.HorizontalWrap(
        alignment = ContainerRowAlignment.Top,
        distribution = makeStartDistribution(Spacing.S),
        lineDistribution = lineDistribution,
    )
}

fun makeWrapColumn(): ContainerArrangement {
    return ContainerArrangement.VerticalWrap(
        alignment = ContainerHorizontalAlignment.Start,
        distribution = ContainerVerticalDistribution.SpaceBetween,
        lineDistribution = ContainerLineDistribution.Packed(gap = Spacing.Xs),
    )
}

private fun makeStartDistribution(gap: Spacing): ContainerHorizontalDistribution {
    return ContainerHorizontalDistribution.Packed(gap = gap, position = ContainerHorizontalAlignment.Start)
}
