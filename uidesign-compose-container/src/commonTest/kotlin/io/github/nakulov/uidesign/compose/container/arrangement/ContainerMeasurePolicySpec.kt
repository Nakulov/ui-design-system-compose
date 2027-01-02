package io.github.nakulov.uidesign.compose.container.arrangement

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeMeasurable
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeTextPlaceable
import io.github.nakulov.uidesign.core.layout.definitions.position.pinned.LayoutPinReference
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verifySequence

private const val TEXT_BASELINE = 15

class ContainerMeasurePolicySpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val result = mockk<MeasureResult>()
    // Плотность 1: один dp — один пиксель.
    val scope = mockk<MeasureScope> {
        every { density } returns 1f
        every { layoutDirection } returns LayoutDirection.Ltr
        every {
            12.dp
                .roundToPx()
        } returns 12
        every {
            4.dp
                .roundToPx()
        } returns 4
        every {
            16.dp
                .roundToPx()
        } returns 16
        every {
            8.dp
                .roundToPx()
        } returns 8
    }
    val contentPadding = PaddingValues(
        start = 12.dp,
        top = 4.dp,
        end = 16.dp,
        bottom = 8.dp,
    )
    val policy = ContainerMeasurePolicy(makePackedColumn(), contentPadding)
    // measure и maxIntrinsicWidth — расширения внутри MeasurePolicy: вызвать их можно только с policy в роли this.
    val measureFunction: ContainerMeasurePolicy.(List<Measurable>) -> MeasureResult = { children ->
        scope.measure(children, Constraints(maxWidth = 300, maxHeight = 300))
    }
    val widthFunction: ContainerMeasurePolicy.(List<IntrinsicMeasurable>) -> Int = { children ->
        scope.maxIntrinsicWidth(children, Constraints.Infinity)
    }

    withGivens(
        nameFn = { case -> "закреплённый под текстом: ${case.arg1}" },
        case(
            arg1 = "конец и верх от края",
            arg2 = makeCloseLayout(LayoutPinReference.Edge),
            arg3 = Constraints(),
            arg4 = IntSize(width = 24, height = 24),
            arg5 = IntOffset(x = 84, y = 4),
        ),
        case(
            arg1 = "конец и верх от содержимого",
            arg2 = makeCloseLayout(LayoutPinReference.Content),
            arg3 = Constraints(),
            arg4 = IntSize(width = 24, height = 24),
            arg5 = IntOffset(x = 68, y = 8),
        ),
        case(
            arg1 = "начало и низ от края",
            arg2 = makeStartBottomLayout(),
            arg3 = Constraints(),
            arg4 = IntSize(width = 24, height = 24),
            arg5 = IntOffset(x = -4, y = 26),
        ),
        case(
            arg1 = "растяжение от края — по размеру контейнера с отступами",
            arg2 = makeStretchLayout(),
            arg3 = Constraints.fixed(width = 112, height = 46),
            arg4 = IntSize(width = 112, height = 46),
            arg5 = IntOffset(x = -4, y = 4),
        ),
    ) { _, pinnedLayout, pinnedConstraints, pinnedSize, pinnedOffset ->
        val pinned = makeTextPlaceable(pinnedSize, baseline = 5)
        val pinnedMeasurable = makeMeasurable(
            pinnedLayout,
            pinnedConstraints,
            pinned,
        )
        val text = makeTextPlaceable(IntSize(width = 100, height = 50), TEXT_BASELINE)
        val placementScope = mockk<Placeable.PlacementScope>(relaxUnitFun = true)
        val placementConsumer = slot<Placeable.PlacementScope.() -> Unit>()
        val expectedPlacementConsumer: Placeable.PlacementScope.() -> Unit = {
            pinned.placeRelative(pinnedOffset)
            text.placeRelative(IntOffset.Zero)
        }
        every {
            scope.layout(
                width = 100,
                height = 50,
                alignmentLines = mapOf(FirstBaseline to TEXT_BASELINE),
                placementBlock = capture(placementConsumer),
            )
        } returns result
        `when` {
            policy.measureFunction(listOf(pinnedMeasurable, makeTextMeasurable(text)))
            placementConsumer.captured
                .invoke(placementScope)
            then {
                verifySequence { placementScope.expectedPlacementConsumer() }
            }
        }
    }

    withGivens(
        nameFn = { case -> "линия контейнера: ${case.arg1}" },
        case(
            arg1 = "текст только у закреплённого — линии нет",
            arg2 = makePackedColumn(),
            arg3 = listOf(makeCloseMeasurable()),
            arg4 = IntSize.Zero,
            arg5 = AlignmentLine.Unspecified,
        ),
        case(
            arg1 = "закреплённых нет — по тексту ребёнка",
            arg2 = makePackedColumn(),
            arg3 = listOf(makeTextMeasurable(makeTextPlaceable(IntSize(width = 100, height = 50), TEXT_BASELINE))),
            arg4 = IntSize(width = 100, height = 50),
            arg5 = TEXT_BASELINE,
        ),
        case(
            arg1 = "фото и два текста под ним — по первому тексту",
            arg2 = makePackedColumn(),
            arg3 = makePhotoCardChildren(),
            arg4 = IntSize(width = 100, height = 116),
            arg5 = 83,
        ),
        case(
            arg1 = "первый текст ниже второго — всё равно по первому",
            arg2 = makeBottomRow(),
            arg3 = makeBottomRowChildren(),
            arg4 = IntSize(width = 168, height = 40),
            arg5 = 35,
        ),
    ) { _, arrangement, children, size, baseline ->
        val linePolicy = ContainerMeasurePolicy(arrangement, contentPadding)
        every {
            scope.layout(
                width = size.width,
                height = size.height,
                alignmentLines = mapOf(FirstBaseline to baseline),
                placementBlock = any(),
            )
        } returns result
        shouldReturnTest(expected = result) {
            linePolicy.measureFunction(children)
        }
    }

    shouldReturnTest(
        expected = 80,
        options = TestOptions(name = "ширина для внешнего контейнера: закреплённый не в счёт"),
    ) {
        policy.widthFunction(listOf(makeIntrinsicText(width = 80), makeIntrinsicClose(width = 200)))
    }
})
