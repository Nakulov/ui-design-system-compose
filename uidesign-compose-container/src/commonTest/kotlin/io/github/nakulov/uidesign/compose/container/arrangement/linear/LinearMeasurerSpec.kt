package io.github.nakulov.uidesign.compose.container.arrangement.linear

import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.compose.container.arrangement.alignment.AxisAlignment
import io.github.nakulov.uidesign.compose.container.arrangement.distribution.AxisDistribution
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.ContainerPlacement
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeFill
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeMinFill
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec

class LinearMeasurerSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val hug = Constraints(maxWidth = 300, maxHeight = 300)
    val fixedWidth = Constraints(
        minWidth = 300,
        maxWidth = 300,
        maxHeight = 300,
    )
    val fixedHeight = Constraints(
        maxWidth = 300,
        minHeight = 100,
        maxHeight = 100,
    )
    val row = makeRow()
    val column = makeColumn(AxisAlignment.Start)
    val endColumn = makeColumn(AxisAlignment.End)
    val packedWrapRow = makeWrapRow(AxisDistribution.Packed(gap = 0, position = AxisAlignment.Start))
    val spacedWrapRow = makeWrapRow(AxisDistribution.SpaceBetween)

    withGivens(
        nameFn = { case -> case.arg1 },
        case(
            arg1 = "колонка hug: fill — по ширине остальных",
            arg2 = column,
            arg3 = hug,
            arg4 = makeStretchedColumnChildren(),
            arg5 = makeStretchedColumnPlacement(),
        ),
        case(
            arg1 = "колонка hug: min у fill больше остальных — по min",
            arg2 = column,
            arg3 = hug,
            arg4 = makeMinColumnChildren(),
            arg5 = makeMinColumnPlacement(),
        ),
        case(
            arg1 = "колонка 90: min 100 у fill не помещается — выходит за край по выравниванию",
            arg2 = endColumn,
            arg3 = Constraints(
                minWidth = 90,
                maxWidth = 90,
                maxHeight = 300,
            ),
            arg4 = makeNarrowMinColumnChildren(),
            arg5 = makeNarrowMinColumnPlacement(),
        ),
        case(
            arg1 = "колонка 64: fixed не сжимается и выходит за край по выравниванию",
            arg2 = endColumn,
            arg3 = Constraints(
                minWidth = 64,
                maxWidth = 64,
                maxHeight = 300,
            ),
            arg4 = makeFixedColumnChildren(),
            arg5 = makeFixedColumnPlacement(),
        ),
        case(
            arg1 = "колонка hug: только fill — всё доступное место",
            arg2 = column,
            arg3 = hug,
            arg4 = makeFillColumnChildren(),
            arg5 = makeFillColumnPlacement(),
        ),
        case(
            arg1 = "фото во всю высоту и кнопка fill: колонка hug — по ширине фото",
            arg2 = column,
            arg3 = hug,
            arg4 = makePhotoColumnChildren(),
            arg5 = makePhotoColumnPlacement(),
        ),
        case(
            arg1 = "внутри прокрутки: fill вдоль оси — по содержимому",
            arg2 = column,
            arg3 = Constraints(maxWidth = 300),
            arg4 = makeScrollColumnChildren(),
            arg5 = makeScrollColumnPlacement(),
        ),
        case(
            arg1 = "внутри прокрутки: fill поперёк оси — по содержимому",
            arg2 = row,
            arg3 = Constraints(maxWidth = 300),
            arg4 = makeScrollRowChildren(),
            arg5 = makeScrollRowPlacement(),
        ),
        case(
            arg1 = "строка hug: min у разделителя больше остальных — по min",
            arg2 = row,
            arg3 = hug,
            arg4 = makeMinDividerRowChildren(),
            arg5 = makeMinDividerRowPlacement(),
        ),
        case(
            arg1 = "строка: hug сжимается до остатка",
            arg2 = row,
            arg3 = hug,
            arg4 = makeShrunkRowChildren(),
            arg5 = makeShrunkRowPlacement(),
        ),
        case(
            arg1 = "строка с промежутком: hug сжимается до остатка без промежутка",
            arg2 = makeSpacedRow(),
            arg3 = hug,
            arg4 = makeSpacedRowChildren(),
            arg5 = makeSpacedRowPlacement(),
        ),
        case(
            arg1 = "строка: max первого fill — остальное второму",
            arg2 = row,
            arg3 = fixedWidth,
            arg4 = makeMaxRowChildren(),
            arg5 = makeMaxRowPlacement(),
        ),
        case(
            arg1 = "строка: разделитель fill рядом с fill вдоль строки",
            arg2 = row,
            arg3 = fixedWidth,
            arg4 = makeDividerRowChildren(),
            arg5 = makeDividerRowPlacement(),
        ),
        case(
            arg1 = "текст fill и кнопка hug: кнопка — во всю высоту текста",
            arg2 = row,
            arg3 = fixedWidth,
            arg4 = makeButtonRowChildren(),
            arg5 = makeButtonRowPlacement(),
        ),
        case(
            arg1 = "текст fill и кнопка hug: иконка ниже текста высоту кнопки не меняет",
            arg2 = row,
            arg3 = fixedWidth,
            arg4 = makeIconButtonRowChildren(),
            arg5 = makeIconButtonRowPlacement(),
        ),
        case(
            arg1 = "текст fill и две кнопки hug: не хватает места — вторая сжимается",
            arg2 = row,
            arg3 = fixedWidth,
            arg4 = makeTwoButtonRowChildren(),
            arg5 = makeTwoButtonRowPlacement(),
        ),
        case(
            arg1 = "текст fill и кнопка hug: высота строки задана — ширина кнопки не спрашивается",
            arg2 = row,
            arg3 = fixedHeight,
            arg4 = makeFixedHeightRowChildren(),
            arg5 = makeFixedHeightRowPlacement(),
        ),
        case(
            arg1 = "baseline: ребёнок без текста нижним краем на линии",
            arg2 = makeBaselineRow(),
            arg3 = hug,
            arg4 = makeBaselineChildren(),
            arg5 = makeBaselinePlacement(),
        ),
        case(
            arg1 = "baseline: fill поперёк — по высоте строки вместе с частью под линией",
            arg2 = makeBaselineRow(),
            arg3 = hug,
            arg4 = makeBaselineFillChildren(),
            arg5 = makeBaselineFillPlacement(),
        ),
        case(
            arg1 = "перенос: строки с промежутком",
            arg2 = makeWrapRow(AxisDistribution.Packed(gap = 4, position = AxisAlignment.Start)),
            arg3 = hug,
            arg4 = makeWrapChildren(),
            arg5 = makeWrapPlacement(),
        ),
        case(
            arg1 = "перенос: fill берёт остаток строки, без остатка — новую строку",
            arg2 = packedWrapRow,
            arg3 = hug,
            arg4 = makeWrapFillChildren(),
            arg5 = makeWrapFillPlacement(),
        ),
        case(
            arg1 = "перенос: fill поперёк — по высоте остальных",
            arg2 = packedWrapRow,
            arg3 = hug,
            arg4 = makeWrapCrossFillChildren(),
            arg5 = makeWrapCrossFillPlacement(),
        ),
        case(
            arg1 = "перенос: текст fill и кнопка hug — кнопка во всю высоту текста",
            arg2 = packedWrapRow,
            arg3 = hug,
            arg4 = makeWrapButtonRowChildren(),
            arg5 = makeWrapButtonRowPlacement(),
        ),
        case(
            arg1 = "перенос: высоту задаёт иконка — ширина кнопки не спрашивается",
            arg2 = packedWrapRow,
            arg3 = hug,
            arg4 = makeWrapIconButtonRowChildren(),
            arg5 = makeWrapIconButtonRowPlacement(),
        ),
        case(
            arg1 = "перенос и baseline: у каждой строки своя линия",
            arg2 = makeBaselineWrapRow(),
            arg3 = hug,
            arg4 = makeWrapBaselineChildren(),
            arg5 = makeWrapBaselinePlacement(),
        ),
        case(
            arg1 = "перенос: детей нет — промежуток между строками не в счёт",
            arg2 = makeWrapRow(AxisDistribution.Packed(gap = 4, position = AxisAlignment.Start)),
            arg3 = hug,
            arg4 = emptyList(),
            arg5 = ContainerPlacement(size = IntSize.Zero, offsets = emptyList()),
        ),
        case(
            arg1 = "перенос: фото во всю высоту и кнопка fill — кнопка по ширине фото",
            arg2 = makeWrapColumn(),
            arg3 = fixedHeight,
            arg4 = makeWrapPhotoColumnChildren(),
            arg5 = makeWrapPhotoColumnPlacement(),
        ),
        case(
            arg1 = "перенос: строки без своей высоты делят место поровну",
            arg2 = spacedWrapRow,
            arg3 = fixedHeight,
            arg4 = listOf(makeFillLine(makeFill(), height = 50), makeFillLine(makeFill(), height = 50)),
            arg5 = makeFillLinePlacement(secondLine = 50),
        ),
        case(
            arg1 = "перенос: строка без своей высоты не меньше min",
            arg2 = spacedWrapRow,
            arg3 = fixedHeight,
            arg4 = listOf(makeFillLine(makeMinFill(min = 80), height = 80), makeFillLine(makeFill(), height = 20)),
            arg5 = makeFillLinePlacement(secondLine = 80),
        ),
        case(
            arg1 = "перенос: колонки, дети в колонке у краёв",
            arg2 = makeWrapColumn(),
            arg3 = fixedHeight,
            arg4 = makeWrapColumnChildren(),
            arg5 = makeWrapColumnPlacement(),
        ),
    ) { _, arrangement, constraints, children, expected ->
        shouldReturnTest(expected) {
            LinearMeasurer(arrangement).createPlacement(children, constraints)
        }
    }
})
