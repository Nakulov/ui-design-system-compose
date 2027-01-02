package io.github.nakulov.uidesign.compose.container.arrangement

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerHorizontalAlignment
import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerRowAlignment
import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerVerticalAlignment
import io.github.nakulov.uidesign.components.container.definitions.arrangement.ContainerArrangement
import io.github.nakulov.uidesign.components.container.definitions.distribution.horizontal.ContainerHorizontalDistribution
import io.github.nakulov.uidesign.components.container.definitions.distribution.line.ContainerLineDistribution
import io.github.nakulov.uidesign.components.container.definitions.distribution.vertical.ContainerVerticalDistribution
import io.github.nakulov.uidesign.compose.container.arrangement.alignment.AxisAlignment
import io.github.nakulov.uidesign.compose.container.arrangement.distribution.AxisDistribution
import io.github.nakulov.uidesign.compose.container.arrangement.linear.LinearArrangement
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.ContainerPlacement
import io.github.nakulov.uidesign.foundation.spacing.Spacing
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec

class ContainerArrangementExtSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val density = Density(density = 2f)

    withGivens(
        nameFn = { case -> "раскладка: ${case.arg1}" },
        case(
            arg1 = makePackedRow(),
            arg2 = IntSize(width = 300, height = 20),
            arg3 = listOf(IntOffset.Zero, IntOffset(x = 166, y = 0)),
        ),
        case(
            arg1 = makePackedColumn(),
            arg2 = IntSize(width = 150, height = 40),
            arg3 = listOf(IntOffset.Zero, IntOffset(x = 0, y = 26)),
        ),
        case(
            arg1 = makePackedWrapRow(),
            arg2 = IntSize(width = 150, height = 30),
            arg3 = listOf(IntOffset.Zero, IntOffset(x = 0, y = 10)),
        ),
        case(
            arg1 = makePackedWrapColumn(),
            arg2 = IntSize(width = 290, height = 20),
            arg3 = listOf(IntOffset.Zero, IntOffset(x = 150, y = 0)),
        ),
        case(
            arg1 = makeCenterOverlay(),
            arg2 = IntSize(width = 150, height = 20),
            arg3 = listOf(IntOffset(x = 0, y = 5), IntOffset(x = 5, y = 0)),
        ),
    ) { arrangement, size, offsets ->
        shouldReturnTest(expected = ContainerPlacement(size = size, offsets = offsets)) {
            arrangement.createMeasurer(density)
                .createPlacement(makeFixedChildren(), Constraints(maxWidth = 300, maxHeight = 40))
        }
    }

    withGivens(
        nameFn = { case -> "horizontal, выравнивание: ${case.arg1}" },
        case(
            arg1 = ContainerRowAlignment.Top,
            arg2 = AxisAlignment.Start,
            arg3 = false,
        ),
        case(
            arg1 = ContainerRowAlignment.Center,
            arg2 = AxisAlignment.Center,
            arg3 = false,
        ),
        case(
            arg1 = ContainerRowAlignment.Bottom,
            arg2 = AxisAlignment.End,
            arg3 = false,
        ),
        case(
            arg1 = ContainerRowAlignment.Baseline,
            arg2 = AxisAlignment.Start,
            arg3 = true,
        ),
    ) { rowAlignment, alignment, isBaseline ->
        shouldReturnTest(
            expected = LinearArrangement(
                orientation = Orientation.Horizontal,
                isWrap = false,
                isBaseline = isBaseline,
                alignment = alignment,
                distribution = AxisDistribution.SpaceBetween,
                lineDistribution = AxisDistribution.Packed(gap = 0, position = AxisAlignment.Start),
            ),
        ) {
            ContainerArrangement.Horizontal(
                alignment = rowAlignment,
                distribution = ContainerHorizontalDistribution.SpaceBetween,
            ).toLinearArrangement(density)
        }
    }

    withGivens(
        nameFn = { case -> "vertical, положение группы: ${case.arg1}" },
        case(arg1 = ContainerVerticalAlignment.Top, arg2 = AxisAlignment.Start),
        case(arg1 = ContainerVerticalAlignment.Center, arg2 = AxisAlignment.Center),
        case(arg1 = ContainerVerticalAlignment.Bottom, arg2 = AxisAlignment.End),
    ) { verticalPosition, position ->
        shouldReturnTest(
            expected = LinearArrangement(
                orientation = Orientation.Vertical,
                isWrap = false,
                isBaseline = false,
                alignment = AxisAlignment.Center,
                distribution = AxisDistribution.Packed(gap = 16, position = position),
                lineDistribution = AxisDistribution.Packed(gap = 0, position = AxisAlignment.Start),
            ),
        ) {
            ContainerArrangement.Vertical(
                alignment = ContainerHorizontalAlignment.Center,
                distribution = ContainerVerticalDistribution.Packed(gap = Spacing.S, position = verticalPosition),
            ).toLinearArrangement(density)
        }
    }

    withGivens(
        nameFn = { case -> "horizontalWrap, положение строк — из alignment: ${case.arg1}" },
        case(
            arg1 = ContainerRowAlignment.Bottom,
            arg2 = AxisAlignment.End,
            arg3 = false,
        ),
        case(
            arg1 = ContainerRowAlignment.Baseline,
            arg2 = AxisAlignment.Start,
            arg3 = true,
        ),
    ) { rowAlignment, alignment, isBaseline ->
        shouldReturnTest(
            expected = LinearArrangement(
                orientation = Orientation.Horizontal,
                isWrap = true,
                isBaseline = isBaseline,
                alignment = alignment,
                distribution = AxisDistribution.Packed(gap = 16, position = AxisAlignment.Start),
                lineDistribution = AxisDistribution.Packed(gap = 8, position = alignment),
            ),
        ) {
            ContainerArrangement.HorizontalWrap(
                alignment = rowAlignment,
                distribution = ContainerHorizontalDistribution.Packed(
                    gap = Spacing.S,
                    position = ContainerHorizontalAlignment.Start,
                ),
                lineDistribution = ContainerLineDistribution.Packed(gap = Spacing.Xs),
            ).toLinearArrangement(density)
        }
    }

    shouldReturnTest(
        expected = LinearArrangement(
            orientation = Orientation.Vertical,
            isWrap = true,
            isBaseline = false,
            alignment = AxisAlignment.End,
            distribution = AxisDistribution.SpaceBetween,
            lineDistribution = AxisDistribution.SpaceBetween,
        ),
        options = TestOptions(name = "verticalWrap: spaceBetween в колонках и между ними"),
    ) {
        ContainerArrangement.VerticalWrap(
            alignment = ContainerHorizontalAlignment.End,
            distribution = ContainerVerticalDistribution.SpaceBetween,
            lineDistribution = ContainerLineDistribution.SpaceBetween,
        ).toLinearArrangement(density)
    }

    withGivens(
        nameFn = { case -> "ширина по детям ${case.arg2}: ${case.arg1}" },
        case(
            arg1 = makePackedRow(),
            arg2 = makeChildWidths(),
            arg3 = 66,
        ),
        case(
            arg1 = makePackedRow(),
            arg2 = emptyList(),
            arg3 = 0,
        ),
        case(
            arg1 = makePackedWrapRow(),
            arg2 = makeChildWidths(),
            arg3 = 66,
        ),
        case(
            arg1 = makePackedColumn(),
            arg2 = makeChildWidths(),
            arg3 = 30,
        ),
        case(
            arg1 = makePackedColumn(),
            arg2 = emptyList(),
            arg3 = 0,
        ),
        case(
            arg1 = makePackedWrapColumn(),
            arg2 = makeChildWidths(),
            arg3 = 30,
        ),
        case(
            arg1 = makeCenterOverlay(),
            arg2 = makeChildWidths(),
            arg3 = 30,
        ),
    ) { arrangement, widths, expected ->
        shouldReturnTest(expected) {
            arrangement.getContentWidth(widths, density)
        }
    }
})
