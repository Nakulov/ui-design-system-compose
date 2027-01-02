package io.github.nakulov.uidesign.compose.container.arrangement.linear

import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerHorizontalAlignment
import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerRowAlignment
import io.github.nakulov.uidesign.components.container.definitions.distribution.line.ContainerLineDistribution
import io.github.nakulov.uidesign.compose.container.arrangement.MeasuredContainer
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeChild
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeFill
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeFillWidthChild
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeFixed
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeHug
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeMinFill
import io.github.nakulov.uidesign.core.layout.Layout
import io.github.nakulov.uidesign.foundation.spacing.Spacing
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec

class LinearMeasurerSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val row = makeRow(ContainerRowAlignment.Top)
    val column = makeColumn(ContainerHorizontalAlignment.Start)
    val endColumn = makeColumn(ContainerHorizontalAlignment.End)
    val fillRow = MeasuredContainer(
        row,
        Constraints(
            minWidth = 300,
            maxWidth = 300,
            maxHeight = 300,
        ),
    )
    val baselineRow = MeasuredContainer(makeRow(ContainerRowAlignment.Baseline))
    val wrapRow = makeWrapRow(ContainerLineDistribution.Packed(gap = Spacing.Zero))
    val fixedHeight = Constraints(
        maxWidth = 300,
        minHeight = 100,
        maxHeight = 100,
    )

    withGivens(
        nameFn = { case -> case.arg1 },
        case(
            arg1 = "колонка hug: fill — по ширине остальных",
            arg2 = MeasuredContainer(column),
            arg3 = makeStretchedColumn(),
            arg4 = makeStretchedColumnBounds(),
        ),
        case(
            arg1 = "колонка hug: min у fill больше остальных — по min",
            arg2 = MeasuredContainer(column),
            arg3 = makeMinColumn(),
            arg4 = makeMinColumnBounds(),
        ),
        case(
            arg1 = "колонка 90: min 100 у fill не помещается — выходит за край по выравниванию",
            arg2 = MeasuredContainer(
                endColumn,
                Constraints(
                    minWidth = 90,
                    maxWidth = 90,
                    maxHeight = 300,
                ),
            ),
            arg3 = makeNarrowMinColumn(),
            arg4 = makeNarrowMinColumnBounds(),
        ),
        case(
            arg1 = "строка hug: min у разделителя больше остальных — по min",
            arg2 = MeasuredContainer(row),
            arg3 = makeMinDividerRow(),
            arg4 = makeMinDividerRowBounds(),
        ),
        case(
            arg1 = "строка: max первого fill — остальное второму",
            arg2 = fillRow,
            arg3 = makeMaxRow(),
            arg4 = makeMaxRowBounds(),
        ),
        case(
            arg1 = "строка: разделитель fill рядом с fill вдоль строки",
            arg2 = fillRow,
            arg3 = makeDividerRow(),
            arg4 = makeDividerRowBounds(),
        ),
        case(
            arg1 = "колонка hug: только fill — всё доступное место",
            arg2 = MeasuredContainer(column),
            arg3 = listOf(
                makeFillWidthChild(Constraints(maxWidth = 300, maxHeight = 300), IntSize(width = 300, height = 10)),
            ),
            arg4 = makeFullBounds(IntSize(width = 300, height = 10)),
        ),
        case(
            arg1 = "строка: hug сжимается до остатка",
            arg2 = MeasuredContainer(row),
            arg3 = makeShrunkRow(),
            arg4 = makeShrunkRowBounds(),
        ),
        case(
            arg1 = "колонка 64: fixed не сжимается и выходит за край по выравниванию",
            arg2 = MeasuredContainer(
                endColumn,
                Constraints(
                    minWidth = 64,
                    maxWidth = 64,
                    maxHeight = 300,
                ),
            ),
            arg3 = listOf(
                makeChild(
                    Layout(width = makeFixed(size = 200), height = makeHug()),
                    Constraints(maxHeight = 300),
                    IntSize(width = 200, height = 10),
                ),
            ),
            arg4 = listOf(
                IntRect(IntOffset(x = 0, y = 0), IntSize(width = 64, height = 10)),
                IntRect(IntOffset(x = -136, y = 0), IntSize(width = 200, height = 10)),
            ),
        ),
        case(
            arg1 = "текст fill и кнопка hug: кнопка — во всю высоту текста",
            arg2 = fillRow,
            arg3 = makeButtonRow(),
            arg4 = makeButtonRowBounds(),
        ),
        case(
            arg1 = "текст fill и кнопка hug: иконка ниже текста высоту кнопки не меняет",
            arg2 = fillRow,
            arg3 = makeIconButtonRow(),
            arg4 = makeIconButtonRowBounds(),
        ),
        case(
            arg1 = "текст fill и две кнопки hug: не хватает места — вторая сжимается",
            arg2 = fillRow,
            arg3 = makeTwoButtonRow(),
            arg4 = makeTwoButtonRowBounds(),
        ),
        case(
            arg1 = "фото во всю высоту и кнопка fill: колонка hug — по ширине фото",
            arg2 = MeasuredContainer(column),
            arg3 = makePhotoColumn(),
            arg4 = makePhotoColumnBounds(),
        ),
        case(
            arg1 = "baseline: ребёнок без текста нижним краем на линии",
            arg2 = baselineRow,
            arg3 = makeBaselineChildren(),
            arg4 = makeBaselineBounds(),
        ),
        case(
            arg1 = "baseline: fill поперёк — по высоте строки вместе с частью под линией",
            arg2 = baselineRow,
            arg3 = makeBaselineFillChildren(),
            arg4 = makeBaselineFillBounds(),
        ),
        case(
            arg1 = "перенос: строки с промежутком",
            arg2 = MeasuredContainer(makeWrapRow(ContainerLineDistribution.Packed(gap = Spacing.Xs))),
            arg3 = makeWrapChildren(),
            arg4 = makeWrapBounds(),
        ),
        case(
            arg1 = "перенос: fill берёт остаток строки, без остатка — новую строку",
            arg2 = MeasuredContainer(wrapRow),
            arg3 = makeWrapFillChildren(),
            arg4 = makeWrapFillBounds(),
        ),
        case(
            arg1 = "перенос: fill поперёк — по высоте остальных",
            arg2 = MeasuredContainer(wrapRow),
            arg3 = makeWrapCrossFillChildren(),
            arg4 = makeWrapCrossFillBounds(),
        ),
        case(
            arg1 = "перенос: строки без своей высоты делят место поровну",
            arg2 = MeasuredContainer(makeWrapRow(ContainerLineDistribution.SpaceBetween), fixedHeight),
            arg3 = listOf(
                makeFillLine(makeFill(), height = 50),
                makeFillLine(makeFill(), height = 50),
            ),
            arg4 = makeFillLineBounds(first = 50, second = 50),
        ),
        case(
            arg1 = "перенос: строка без своей высоты не меньше min",
            arg2 = MeasuredContainer(makeWrapRow(ContainerLineDistribution.SpaceBetween), fixedHeight),
            arg3 = listOf(
                makeFillLine(makeMinFill(min = 80), height = 80),
                makeFillLine(makeFill(), height = 20),
            ),
            arg4 = makeFillLineBounds(first = 80, second = 20),
        ),
        case(
            arg1 = "перенос: колонки, дети в колонке у краёв",
            arg2 = MeasuredContainer(makeWrapColumn(), fixedHeight),
            arg3 = makeWrapColumnChildren(),
            arg4 = makeWrapColumnBounds(),
        ),
    ) { _, container, children, expected ->
        shouldReturnTest(expected) {
            container.getBounds(children)
        }
    }
})
