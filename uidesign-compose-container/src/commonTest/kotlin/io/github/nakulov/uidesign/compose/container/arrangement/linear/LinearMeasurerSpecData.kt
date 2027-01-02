package io.github.nakulov.uidesign.compose.container.arrangement.linear

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import io.github.nakulov.uidesign.compose.container.arrangement.alignment.AxisAlignment
import io.github.nakulov.uidesign.compose.container.arrangement.distribution.AxisDistribution
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.ContainerChild
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.ContainerPlacement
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

internal fun makeStretchedColumnChildren(): List<ContainerChild> {
    return listOf(
        makeHugChild(Constraints(maxWidth = 300, maxHeight = 299), IntSize(width = 80, height = 20)),
        makeChild(
            Layout(width = makeFill(), height = makeFixed(size = 1)),
            Constraints(maxWidth = 80),
            IntSize(width = 80, height = 1),
        ),
    )
}

internal fun makeStretchedColumnPlacement(): ContainerPlacement {
    return ContainerPlacement(
        size = IntSize(width = 80, height = 21),
        offsets = listOf(IntOffset.Zero, IntOffset(x = 0, y = 20)),
    )
}

// Ребёнок 80, fill с min 100 и ещё один fill.
internal fun makeMinColumnChildren(): List<ContainerChild> {
    return listOf(
        makeHugChild(Constraints(maxWidth = 300, maxHeight = 300), IntSize(width = 80, height = 20)),
        makeMinFillChild(),
        makeFillWidthChild(Constraints(maxWidth = 100, maxHeight = 270), IntSize(width = 100, height = 10)),
    )
}

internal fun makeMinColumnPlacement(): ContainerPlacement {
    return ContainerPlacement(
        size = IntSize(width = 100, height = 40),
        offsets = listOf(
            IntOffset.Zero,
            IntOffset(x = 0, y = 20),
            IntOffset(x = 0, y = 30),
        ),
    )
}

// Те же дети в колонке шириной 90: fill с min 100 всё равно получает 100.
internal fun makeNarrowMinColumnChildren(): List<ContainerChild> {
    return listOf(
        makeHugChild(Constraints(maxWidth = 90, maxHeight = 300), IntSize(width = 80, height = 20)),
        makeMinFillChild(),
        makeFillWidthChild(Constraints(maxWidth = 90, maxHeight = 270), IntSize(width = 90, height = 10)),
    )
}

internal fun makeNarrowMinColumnPlacement(): ContainerPlacement {
    return ContainerPlacement(
        size = IntSize(width = 90, height = 40),
        offsets = listOf(
            IntOffset(x = 10, y = 0),
            IntOffset(x = -10, y = 20),
            IntOffset(x = 0, y = 30),
        ),
    )
}

internal fun makeFixedColumnChildren(): List<ContainerChild> {
    return listOf(
        makeChild(
            Layout(width = makeFixed(size = 200), height = makeHug()),
            Constraints(maxHeight = 300),
            IntSize(width = 200, height = 10),
        ),
    )
}

internal fun makeFixedColumnPlacement(): ContainerPlacement {
    return ContainerPlacement(size = IntSize(width = 64, height = 10), offsets = listOf(IntOffset(x = -136, y = 0)))
}

internal fun makeFillColumnChildren(): List<ContainerChild> {
    return listOf(makeFillWidthChild(Constraints(maxWidth = 300, maxHeight = 300), IntSize(width = 300, height = 10)))
}

internal fun makeFillColumnPlacement(): ContainerPlacement {
    return ContainerPlacement(size = IntSize(width = 300, height = 10), offsets = listOf(IntOffset.Zero))
}

// Фото во всю высоту и кнопка во всю ширину.
internal fun makePhotoColumnChildren(): List<ContainerChild> {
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

internal fun makePhotoColumnPlacement(): ContainerPlacement {
    return ContainerPlacement(
        size = IntSize(width = 80, height = 300),
        offsets = listOf(IntOffset.Zero, IntOffset(x = 0, y = 280)),
    )
}

// У прокрутки нет границы по высоте.
internal fun makeScrollColumnChildren(): List<ContainerChild> {
    return listOf(
        makeChild(
            Layout.fillHeight,
            Constraints(maxWidth = 300),
            IntSize(width = 20, height = 15),
        ),
    )
}

internal fun makeScrollColumnPlacement(): ContainerPlacement {
    return ContainerPlacement(size = IntSize(width = 20, height = 15), offsets = listOf(IntOffset.Zero))
}

internal fun makeScrollRowChildren(): List<ContainerChild> {
    return listOf(
        makeChild(
            Layout(width = makeFixed(size = 20), height = makeFill()),
            Constraints(),
            IntSize(width = 20, height = 15),
        ),
    )
}

internal fun makeScrollRowPlacement(): ContainerPlacement {
    return ContainerPlacement(size = IntSize(width = 20, height = 15), offsets = listOf(IntOffset.Zero))
}

// Текст высотой 40 и разделитель fill с min 60.
internal fun makeMinDividerRowChildren(): List<ContainerChild> {
    return listOf(
        makeHugChild(Constraints(maxWidth = 299, maxHeight = 300), IntSize(width = 50, height = 40)),
        makeChild(
            Layout(width = makeFixed(size = 1), height = makeMinFill(min = 60)),
            Constraints(maxHeight = 60),
            IntSize(width = 1, height = 60),
        ),
    )
}

internal fun makeMinDividerRowPlacement(): ContainerPlacement {
    return ContainerPlacement(
        size = IntSize(width = 51, height = 60),
        offsets = listOf(IntOffset.Zero, IntOffset(x = 50, y = 0)),
    )
}

// Второму ребёнку нужно 100, но осталось 50.
internal fun makeShrunkRowChildren(): List<ContainerChild> {
    return listOf(
        makeHugChild(Constraints(maxWidth = 300, maxHeight = 300), IntSize(width = 250, height = 10)),
        makeHugChild(Constraints(maxWidth = 50, maxHeight = 300), IntSize(width = 50, height = 10)),
    )
}

internal fun makeShrunkRowPlacement(): ContainerPlacement {
    return ContainerPlacement(
        size = IntSize(width = 300, height = 10),
        offsets = listOf(IntOffset.Zero, IntOffset(x = 250, y = 0)),
    )
}

// Промежуток 8: второму ребёнку нужно 100, но осталось 92.
internal fun makeSpacedRowChildren(): List<ContainerChild> {
    return listOf(
        makeHugChild(Constraints(maxWidth = 292, maxHeight = 300), IntSize(width = 200, height = 10)),
        makeHugChild(Constraints(maxWidth = 92, maxHeight = 300), IntSize(width = 92, height = 10)),
    )
}

internal fun makeSpacedRowPlacement(): ContainerPlacement {
    return ContainerPlacement(
        size = IntSize(width = 300, height = 10),
        offsets = listOf(IntOffset.Zero, IntOffset(x = 208, y = 0)),
    )
}

internal fun makeMaxRowChildren(): List<ContainerChild> {
    return listOf(
        makeChild(
            Layout(width = makeMaxFill(max = 64), height = makeHug()),
            Constraints(maxWidth = 64, maxHeight = 300),
            IntSize(width = 64, height = 10),
        ),
        makeFillWidthChild(Constraints(maxWidth = 236, maxHeight = 300), IntSize(width = 236, height = 10)),
    )
}

internal fun makeMaxRowPlacement(): ContainerPlacement {
    return ContainerPlacement(
        size = IntSize(width = 300, height = 10),
        offsets = listOf(IntOffset.Zero, IntOffset(x = 64, y = 0)),
    )
}

internal fun makeDividerRowChildren(): List<ContainerChild> {
    return listOf(
        makeFillWidthChild(Constraints(maxWidth = 299, maxHeight = 300), IntSize(width = 299, height = 40)),
        makeDivider(height = 40),
    )
}

internal fun makeDividerRowPlacement(): ContainerPlacement {
    return ContainerPlacement(
        size = IntSize(width = 300, height = 40),
        offsets = listOf(IntOffset.Zero, IntOffset(x = 299, y = 0)),
    )
}

// Текст во всю ширину и кнопка во всю высоту.
internal fun makeButtonRowChildren(): List<ContainerChild> {
    return listOf(
        makeFillWidthChild(Constraints(maxWidth = 240, maxHeight = 300), IntSize(width = 240, height = 40)),
        makeSmallButton(),
    )
}

internal fun makeButtonRowPlacement(): ContainerPlacement {
    return ContainerPlacement(
        size = IntSize(width = 300, height = 40),
        offsets = listOf(IntOffset.Zero, IntOffset(x = 240, y = 0)),
    )
}

internal fun makeIconButtonRowChildren(): List<ContainerChild> {
    return listOf(
        makeHugChild(Constraints(maxWidth = 300, maxHeight = 300), IntSize(width = 24, height = 24)),
        makeFillWidthChild(Constraints(maxWidth = 216, maxHeight = 300), IntSize(width = 216, height = 40)),
        makeSmallButton(),
    )
}

internal fun makeIconButtonRowPlacement(): ContainerPlacement {
    return ContainerPlacement(
        size = IntSize(width = 300, height = 40),
        offsets = listOf(
            IntOffset.Zero,
            IntOffset(x = 24, y = 0),
            IntOffset(x = 240, y = 0),
        ),
    )
}

// Обеим кнопкам нужно по 200.
internal fun makeTwoButtonRowChildren(): List<ContainerChild> {
    return listOf(
        makeFillWidthChild(Constraints(maxWidth = 0, maxHeight = 300), IntSize(width = 0, height = 40)),
        makeLargeButton(width = 200),
        makeLargeButton(width = 100),
    )
}

internal fun makeTwoButtonRowPlacement(): ContainerPlacement {
    return ContainerPlacement(
        size = IntSize(width = 300, height = 40),
        offsets = listOf(
            IntOffset.Zero,
            IntOffset.Zero,
            IntOffset(x = 200, y = 0),
        ),
    )
}

// Высота строки — 100. Кнопка на вопрос о ширине не отвечает.
internal fun makeFixedHeightRowChildren(): List<ContainerChild> {
    return listOf(
        makeFillWidthChild(Constraints(maxWidth = 240, maxHeight = 100), IntSize(width = 240, height = 40)),
        makeChild(
            Layout.fillHeight,
            Constraints(maxWidth = 300, maxHeight = 100),
            IntSize(width = 60, height = 100),
        ),
    )
}

internal fun makeFixedHeightRowPlacement(): ContainerPlacement {
    return ContainerPlacement(
        size = IntSize(width = 300, height = 100),
        offsets = listOf(IntOffset.Zero, IntOffset(x = 240, y = 0)),
    )
}

internal fun makeBaselineChildren(): List<ContainerChild> {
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

internal fun makeBaselinePlacement(): ContainerPlacement {
    return ContainerPlacement(
        size = IntSize(width = 41, height = 20),
        offsets = listOf(
            IntOffset.Zero,
            IntOffset(x = 30, y = 5),
            IntOffset(x = 40, y = 0),
        ),
    )
}

internal fun makeBaselineFillChildren(): List<ContainerChild> {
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

internal fun makeBaselineFillPlacement(): ContainerPlacement {
    return ContainerPlacement(
        size = IntSize(width = 60, height = 45),
        offsets = listOf(
            IntOffset(x = 0, y = 25),
            IntOffset(x = 30, y = 0),
            IntOffset(x = 40, y = 0),
        ),
    )
}

internal fun makeWrapChildren(): List<ContainerChild> {
    return listOf(
        makeHugChild(Constraints(maxWidth = 300, maxHeight = 300), IntSize(width = 200, height = 20)),
        makeHugChild(Constraints(maxWidth = 300, maxHeight = 300), IntSize(width = 80, height = 10)),
        makeHugChild(Constraints(maxWidth = 300, maxHeight = 300), IntSize(width = 150, height = 10)),
    )
}

internal fun makeWrapPlacement(): ContainerPlacement {
    return ContainerPlacement(
        size = IntSize(width = 288, height = 34),
        offsets = listOf(
            IntOffset.Zero,
            IntOffset(x = 208, y = 0),
            IntOffset(x = 0, y = 24),
        ),
    )
}

internal fun makeWrapFillChildren(): List<ContainerChild> {
    return listOf(
        makeHugChild(Constraints(maxWidth = 300, maxHeight = 300), IntSize(width = 200, height = 10)),
        makeFillWidthChild(Constraints(maxWidth = 92, maxHeight = 300), IntSize(width = 92, height = 10)),
        makeHugChild(Constraints(maxWidth = 300, maxHeight = 300), IntSize(width = 300, height = 10)),
        makeFillWidthChild(Constraints(maxWidth = 300, maxHeight = 300), IntSize(width = 300, height = 10)),
    )
}

internal fun makeWrapFillPlacement(): ContainerPlacement {
    return ContainerPlacement(
        size = IntSize(width = 300, height = 30),
        offsets = listOf(
            IntOffset.Zero,
            IntOffset(x = 208, y = 0),
            IntOffset(x = 0, y = 10),
            IntOffset(x = 0, y = 20),
        ),
    )
}

internal fun makeWrapCrossFillChildren(): List<ContainerChild> {
    return listOf(
        makeHugChild(Constraints(maxWidth = 300, maxHeight = 300), IntSize(width = 40, height = 20)),
        makeChild(
            Layout.fillHeight,
            Constraints(maxWidth = 300, maxHeight = 20),
            IntSize(width = 40, height = 20),
        ),
    )
}

internal fun makeWrapCrossFillPlacement(): ContainerPlacement {
    return ContainerPlacement(
        size = IntSize(width = 88, height = 20),
        offsets = listOf(IntOffset.Zero, IntOffset(x = 48, y = 0)),
    )
}

internal fun makeWrapButtonRowChildren(): List<ContainerChild> {
    return listOf(
        makeFillWidthChild(Constraints(maxWidth = 232, maxHeight = 300), IntSize(width = 232, height = 40)),
        makeSmallButton(),
    )
}

internal fun makeWrapButtonRowPlacement(): ContainerPlacement {
    return ContainerPlacement(
        size = IntSize(width = 300, height = 40),
        offsets = listOf(IntOffset.Zero, IntOffset(x = 240, y = 0)),
    )
}

// Иконка, текст fill и кнопка во всю высоту, которая на вопрос о ширине не отвечает.
internal fun makeWrapIconButtonRowChildren(): List<ContainerChild> {
    return listOf(
        makeHugChild(Constraints(maxWidth = 300, maxHeight = 300), IntSize(width = 40, height = 30)),
        makeFillWidthChild(Constraints(maxWidth = 184, maxHeight = 300), IntSize(width = 184, height = 20)),
        makeChild(
            Layout.fillHeight,
            Constraints(maxWidth = 300, maxHeight = 30),
            IntSize(width = 60, height = 30),
        ),
    )
}

internal fun makeWrapIconButtonRowPlacement(): ContainerPlacement {
    return ContainerPlacement(
        size = IntSize(width = 300, height = 30),
        offsets = listOf(
            IntOffset.Zero,
            IntOffset(x = 48, y = 0),
            IntOffset(x = 240, y = 0),
        ),
    )
}

// Две строки: в первой линия текста на 15, во второй — на 30.
internal fun makeWrapBaselineChildren(): List<ContainerChild> {
    return listOf(
        makeTextChild(
            Constraints(maxWidth = 300, maxHeight = 300),
            IntSize(width = 200, height = 20),
            baseline = 15,
        ),
        makeHugChild(Constraints(maxWidth = 300, maxHeight = 300), IntSize(width = 80, height = 10)),
        makeTextChild(
            Constraints(maxWidth = 300, maxHeight = 300),
            IntSize(width = 200, height = 20),
            baseline = 10,
        ),
        makeTextChild(
            Constraints(maxWidth = 300, maxHeight = 300),
            IntSize(width = 60, height = 40),
            baseline = 30,
        ),
    )
}

internal fun makeWrapBaselinePlacement(): ContainerPlacement {
    return ContainerPlacement(
        size = IntSize(width = 288, height = 60),
        offsets = listOf(
            IntOffset.Zero,
            IntOffset(x = 208, y = 5),
            IntOffset(x = 0, y = 40),
            IntOffset(x = 208, y = 20),
        ),
    )
}

internal fun makeWrapPhotoColumnChildren(): List<ContainerChild> {
    return listOf(
        makeAskedChild(
            layout = Layout.fillHeight,
            contentWidth = 80,
            constraints = Constraints(maxWidth = 300, maxHeight = 80),
            size = IntSize(width = 80, height = 80),
        ),
        makeFillWidthChild(Constraints(maxWidth = 80, maxHeight = 100), IntSize(width = 80, height = 20)),
    )
}

internal fun makeWrapPhotoColumnPlacement(): ContainerPlacement {
    return ContainerPlacement(
        size = IntSize(width = 80, height = 100),
        offsets = listOf(IntOffset.Zero, IntOffset(x = 0, y = 80)),
    )
}

// Ребёнок шириной 200 занимает свою строку, высоту ему задаёт только контейнер.
internal fun makeFillLine(dimension: LayoutDimension, height: Int): ContainerChild {
    return makeChild(
        Layout(width = makeFixed(size = 200), height = dimension),
        Constraints(maxHeight = height),
        IntSize(width = 200, height = height),
    )
}

internal fun makeFillLinePlacement(secondLine: Int): ContainerPlacement {
    return ContainerPlacement(
        size = IntSize(width = 200, height = 100),
        offsets = listOf(IntOffset.Zero, IntOffset(x = 0, y = secondLine)),
    )
}

internal fun makeWrapColumnChildren(): List<ContainerChild> {
    return listOf(
        makeHugChild(Constraints(maxWidth = 300, maxHeight = 100), IntSize(width = 10, height = 30)),
        makeHugChild(Constraints(maxWidth = 300, maxHeight = 100), IntSize(width = 20, height = 50)),
        makeHugChild(Constraints(maxWidth = 300, maxHeight = 100), IntSize(width = 30, height = 60)),
    )
}

internal fun makeWrapColumnPlacement(): ContainerPlacement {
    return ContainerPlacement(
        size = IntSize(width = 54, height = 100),
        offsets = listOf(
            IntOffset.Zero,
            IntOffset(x = 0, y = 50),
            IntOffset(x = 24, y = 0),
        ),
    )
}

internal fun makeRow(): LinearArrangement {
    return makeSingleRow(isBaseline = false, gap = 0)
}

internal fun makeSpacedRow(): LinearArrangement {
    return makeSingleRow(isBaseline = false, gap = 8)
}

internal fun makeBaselineRow(): LinearArrangement {
    return makeSingleRow(isBaseline = true, gap = 0)
}

internal fun makeColumn(alignment: AxisAlignment): LinearArrangement {
    return LinearArrangement(
        orientation = Orientation.Vertical,
        isWrap = false,
        isBaseline = false,
        alignment = alignment,
        distribution = makeStartDistribution(gap = 0),
        lineDistribution = makeStartDistribution(gap = 0),
    )
}

internal fun makeWrapRow(lineDistribution: AxisDistribution): LinearArrangement {
    return makeMultilineRow(isBaseline = false, lineDistribution = lineDistribution)
}

internal fun makeBaselineWrapRow(): LinearArrangement {
    return makeMultilineRow(isBaseline = true, lineDistribution = makeStartDistribution(gap = 0))
}

internal fun makeWrapColumn(): LinearArrangement {
    return LinearArrangement(
        orientation = Orientation.Vertical,
        isWrap = true,
        isBaseline = false,
        alignment = AxisAlignment.Start,
        distribution = AxisDistribution.SpaceBetween,
        lineDistribution = makeStartDistribution(gap = 4),
    )
}

private fun makeSingleRow(isBaseline: Boolean, gap: Int): LinearArrangement {
    return LinearArrangement(
        orientation = Orientation.Horizontal,
        isWrap = false,
        isBaseline = isBaseline,
        alignment = AxisAlignment.Start,
        distribution = makeStartDistribution(gap),
        lineDistribution = makeStartDistribution(gap = 0),
    )
}

private fun makeMultilineRow(isBaseline: Boolean, lineDistribution: AxisDistribution): LinearArrangement {
    return LinearArrangement(
        orientation = Orientation.Horizontal,
        isWrap = true,
        isBaseline = isBaseline,
        alignment = AxisAlignment.Start,
        distribution = makeStartDistribution(gap = 8),
        lineDistribution = lineDistribution,
    )
}

private fun makeStartDistribution(gap: Int): AxisDistribution {
    return AxisDistribution.Packed(gap = gap, position = AxisAlignment.Start)
}

private fun makeMinFillChild(): ContainerChild {
    return makeChild(
        Layout(width = makeMinFill(min = 100), height = makeHug()),
        Constraints(maxWidth = 100, maxHeight = 280),
        IntSize(width = 100, height = 10),
    )
}

private fun makeDivider(height: Int): ContainerChild {
    return makeChild(
        Layout(width = makeFixed(size = 1), height = makeFill()),
        Constraints(maxHeight = height),
        IntSize(width = 1, height = height),
    )
}

private fun makeSmallButton(): ContainerChild {
    return makeAskedChild(
        layout = Layout.fillHeight,
        contentWidth = 60,
        constraints = Constraints(maxWidth = 60, maxHeight = 40),
        size = IntSize(width = 60, height = 40),
    )
}

private fun makeLargeButton(width: Int): ContainerChild {
    return makeAskedChild(
        layout = Layout.fillHeight,
        contentWidth = 200,
        constraints = Constraints(maxWidth = width, maxHeight = 40),
        size = IntSize(width = width, height = 40),
    )
}
