package io.github.nakulov.uidesign.compose.container.arrangement.linear

import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerHorizontalAlignment
import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerRowAlignment
import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerVerticalAlignment
import io.github.nakulov.uidesign.components.container.definitions.arrangement.ContainerArrangement
import io.github.nakulov.uidesign.components.container.definitions.distribution.horizontal.ContainerHorizontalDistribution
import io.github.nakulov.uidesign.components.container.definitions.distribution.line.ContainerLineDistribution
import io.github.nakulov.uidesign.components.container.definitions.distribution.vertical.ContainerVerticalDistribution
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeAskedChild
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeChild
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeFill
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeFillWidthChild
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeFixed
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeHug
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeHugChild
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeMaxFill
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeMinFill
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeTextChild
import io.github.nakulov.uidesign.compose.core.layout.fillHeight
import io.github.nakulov.uidesign.core.layout.Layout
import io.github.nakulov.uidesign.core.layout.definitions.dimension.LayoutDimension
import io.github.nakulov.uidesign.foundation.spacing.Spacing

fun makeStretchedColumn(): List<Measurable> {
    return listOf(
        makeHugChild(Constraints(maxWidth = 300, maxHeight = 299), IntSize(width = 80, height = 20)),
        makeChild(
            Layout(width = makeFill(), height = makeFixed(size = 1)),
            Constraints(maxWidth = 80),
            IntSize(width = 80, height = 1),
        ),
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
fun makeMinColumn(): List<Measurable> {
    return listOf(
        makeHugChild(Constraints(maxWidth = 300, maxHeight = 300), IntSize(width = 80, height = 20)),
        makeMinFillChild(),
        makeFillWidthChild(Constraints(maxWidth = 100, maxHeight = 270), IntSize(width = 100, height = 10)),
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

// Те же дети в колонке шириной 90: fill с min 100 всё равно получает 100.
fun makeNarrowMinColumn(): List<Measurable> {
    return listOf(
        makeHugChild(Constraints(maxWidth = 90, maxHeight = 300), IntSize(width = 80, height = 20)),
        makeMinFillChild(),
        makeFillWidthChild(Constraints(maxWidth = 90, maxHeight = 270), IntSize(width = 90, height = 10)),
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
fun makeMinDividerRow(): List<Measurable> {
    return listOf(
        makeHugChild(Constraints(maxWidth = 299, maxHeight = 300), IntSize(width = 50, height = 40)),
        makeChild(
            Layout(width = makeFixed(size = 1), height = makeMinFill(min = 60)),
            Constraints(maxHeight = 60),
            IntSize(width = 1, height = 60),
        ),
    )
}

fun makeMinDividerRowBounds(): List<IntRect> {
    return listOf(
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 51, height = 60)),
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 50, height = 40)),
        IntRect(IntOffset(x = 50, y = 0), IntSize(width = 1, height = 60)),
    )
}

fun makeMaxRow(): List<Measurable> {
    return listOf(
        makeChild(
            Layout(width = makeMaxFill(max = 64), height = makeHug()),
            Constraints(maxWidth = 64, maxHeight = 300),
            IntSize(width = 64, height = 10),
        ),
        makeFillWidthChild(Constraints(maxWidth = 236, maxHeight = 300), IntSize(width = 236, height = 10)),
    )
}

fun makeMaxRowBounds(): List<IntRect> {
    return listOf(
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 300, height = 10)),
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 64, height = 10)),
        IntRect(IntOffset(x = 64, y = 0), IntSize(width = 236, height = 10)),
    )
}

fun makeDividerRow(): List<Measurable> {
    return listOf(
        makeFillWidthChild(Constraints(maxWidth = 299, maxHeight = 300), IntSize(width = 299, height = 40)),
        makeDivider(height = 40),
    )
}

fun makeDividerRowBounds(): List<IntRect> {
    return listOf(
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 300, height = 40)),
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 299, height = 40)),
        IntRect(IntOffset(x = 299, y = 0), IntSize(width = 1, height = 40)),
    )
}

// Второму ребёнку нужно 100, но осталось 50.
fun makeShrunkRow(): List<Measurable> {
    return listOf(
        makeHugChild(Constraints(maxWidth = 300, maxHeight = 300), IntSize(width = 250, height = 10)),
        makeHugChild(Constraints(maxWidth = 50, maxHeight = 300), IntSize(width = 50, height = 10)),
    )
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
fun makeButtonRow(): List<Measurable> {
    return listOf(
        makeFillWidthChild(Constraints(maxWidth = 240, maxHeight = 300), IntSize(width = 240, height = 40)),
        makeSmallButton(),
    )
}

fun makeButtonRowBounds(): List<IntRect> {
    return listOf(
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 300, height = 40)),
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 240, height = 40)),
        IntRect(IntOffset(x = 240, y = 0), IntSize(width = 60, height = 40)),
    )
}

fun makeIconButtonRow(): List<Measurable> {
    return listOf(
        makeHugChild(Constraints(maxWidth = 300, maxHeight = 300), IntSize(width = 24, height = 24)),
        makeFillWidthChild(Constraints(maxWidth = 216, maxHeight = 300), IntSize(width = 216, height = 40)),
        makeSmallButton(),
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

// Обеим кнопкам нужно по 200.
fun makeTwoButtonRow(): List<Measurable> {
    return listOf(
        makeFillWidthChild(Constraints(maxWidth = 0, maxHeight = 300), IntSize(width = 0, height = 40)),
        makeLargeButton(width = 200),
        makeLargeButton(width = 100),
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
fun makePhotoColumn(): List<Measurable> {
    return listOf(
        makeAskedChild(
            layout = Layout.fillHeight,
            contentWidth = 80,
            constraints = Constraints(maxWidth = 300, maxHeight = 280),
            size = IntSize(width = 80, height = 280),
        ),
        makeFillWidthChild(Constraints(maxWidth = 80, maxHeight = 300), IntSize(width = 80, height = 20)),
    )
}

fun makePhotoColumnBounds(): List<IntRect> {
    return listOf(
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 80, height = 300)),
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 80, height = 280)),
        IntRect(IntOffset(x = 0, y = 280), IntSize(width = 80, height = 20)),
    )
}

fun makeBaselineChildren(): List<Measurable> {
    return listOf(
        makeTextChild(
            Constraints(maxWidth = 299, maxHeight = 300),
            IntSize(width = 30, height = 20),
            baseline = 15,
        ),
        makeHugChild(Constraints(maxWidth = 269, maxHeight = 300), IntSize(width = 10, height = 10)),
        makeDivider(height = 20),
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

fun makeBaselineFillChildren(): List<Measurable> {
    return listOf(
        makeTextChild(
            Constraints(maxWidth = 300, maxHeight = 300),
            IntSize(width = 30, height = 20),
            baseline = 15,
        ),
        makeHugChild(Constraints(maxWidth = 270, maxHeight = 300), IntSize(width = 10, height = 40)),
        makeChild(
            Layout.fillHeight,
            Constraints(maxWidth = 260, maxHeight = 45),
            IntSize(width = 20, height = 45),
        ),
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

fun makeWrapChildren(): List<Measurable> {
    return listOf(
        makeHugChild(Constraints(maxWidth = 300, maxHeight = 300), IntSize(width = 200, height = 20)),
        makeHugChild(Constraints(maxWidth = 300, maxHeight = 300), IntSize(width = 80, height = 10)),
        makeHugChild(Constraints(maxWidth = 300, maxHeight = 300), IntSize(width = 150, height = 10)),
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

fun makeWrapFillChildren(): List<Measurable> {
    return listOf(
        makeHugChild(Constraints(maxWidth = 300, maxHeight = 300), IntSize(width = 200, height = 10)),
        makeFillWidthChild(Constraints(maxWidth = 92, maxHeight = 300), IntSize(width = 92, height = 10)),
        makeHugChild(Constraints(maxWidth = 300, maxHeight = 300), IntSize(width = 300, height = 10)),
        makeFillWidthChild(Constraints(maxWidth = 300, maxHeight = 300), IntSize(width = 300, height = 10)),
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

fun makeWrapCrossFillChildren(): List<Measurable> {
    return listOf(
        makeHugChild(Constraints(maxWidth = 300, maxHeight = 300), IntSize(width = 40, height = 20)),
        makeChild(
            Layout.fillHeight,
            Constraints(maxWidth = 300, maxHeight = 20),
            IntSize(width = 40, height = 20),
        ),
    )
}

fun makeWrapCrossFillBounds(): List<IntRect> {
    return listOf(
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 88, height = 20)),
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 40, height = 20)),
        IntRect(IntOffset(x = 48, y = 0), IntSize(width = 40, height = 20)),
    )
}

// Ребёнок шириной 200 занимает свою строку, высоту ему задаёт только контейнер.
fun makeFillLine(dimension: LayoutDimension, height: Int): Measurable {
    return makeChild(
        Layout(width = makeFixed(size = 200), height = dimension),
        Constraints(maxHeight = height),
        IntSize(width = 200, height = height),
    )
}

fun makeFillLineBounds(first: Int, second: Int): List<IntRect> {
    return listOf(
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 200, height = 100)),
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 200, height = first)),
        IntRect(IntOffset(x = 0, y = first), IntSize(width = 200, height = second)),
    )
}

fun makeWrapColumnChildren(): List<Measurable> {
    return listOf(
        makeHugChild(Constraints(maxWidth = 300, maxHeight = 100), IntSize(width = 10, height = 30)),
        makeHugChild(Constraints(maxWidth = 300, maxHeight = 100), IntSize(width = 20, height = 50)),
        makeHugChild(Constraints(maxWidth = 300, maxHeight = 100), IntSize(width = 30, height = 60)),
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

private fun makeMinFillChild(): Measurable {
    return makeChild(
        Layout(width = makeMinFill(min = 100), height = makeHug()),
        Constraints(maxWidth = 100, maxHeight = 280),
        IntSize(width = 100, height = 10),
    )
}

private fun makeDivider(height: Int): Measurable {
    return makeChild(
        Layout(width = makeFixed(size = 1), height = makeFill()),
        Constraints(maxHeight = height),
        IntSize(width = 1, height = height),
    )
}

private fun makeSmallButton(): Measurable {
    return makeAskedChild(
        layout = Layout.fillHeight,
        contentWidth = 60,
        constraints = Constraints(maxWidth = 60, maxHeight = 40),
        size = IntSize(width = 60, height = 40),
    )
}

private fun makeLargeButton(width: Int): Measurable {
    return makeAskedChild(
        layout = Layout.fillHeight,
        contentWidth = 200,
        constraints = Constraints(maxWidth = width, maxHeight = 40),
        size = IntSize(width = width, height = 40),
    )
}
