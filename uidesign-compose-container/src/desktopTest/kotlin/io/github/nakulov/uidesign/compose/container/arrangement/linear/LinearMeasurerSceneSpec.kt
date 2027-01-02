package io.github.nakulov.uidesign.compose.container.arrangement.linear

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntSize
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.shouldThrowExactlyTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerHorizontalAlignment
import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerRowAlignment
import io.github.nakulov.uidesign.compose.container.arrangement.ContainerScene
import io.github.nakulov.uidesign.compose.container.arrangement.makeBlock
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeFill
import io.github.nakulov.uidesign.compose.container.arrangement.measuring.makeFixed
import io.github.nakulov.uidesign.compose.core.layout.fillHeight
import io.github.nakulov.uidesign.compose.core.layout.fillWidth
import io.github.nakulov.uidesign.core.layout.Layout
import io.kotest.core.spec.style.BehaviorSpec

// Только то, что зависит от самого Compose: ленивые списки и прокрутка. Расчёт раскладки — в LinearMeasurerSpec.
class LinearMeasurerSceneSpec : BehaviorSpec({
    val row = makeRow(ContainerRowAlignment.Top)
    val column = makeColumn(ContainerHorizontalAlignment.Start)
    val fillRow = ContainerScene(row, Layout.fillWidth)
    val scroll = Modifier.verticalScroll(ScrollState(initial = 0))

    withGivens(
        nameFn = { case -> case.arg1 },
        case(
            arg1 = "колонка hug: ленивый список",
            arg2 = ContainerScene(column),
            arg3 = makeLazyListColumn(),
            arg4 = makeLazyListColumnBounds(),
        ),
        case(
            arg1 = "текст fill и ленивый список с заданной шириной",
            arg2 = fillRow,
            arg3 = makeLazyButtonRow(Layout(width = makeFixed(size = 60), height = makeFill())),
            arg4 = makeButtonRowBounds(),
        ),
        case(
            arg1 = "внутри прокрутки: fill вдоль оси — по содержимому",
            arg2 = ContainerScene(column, parentModifier = scroll),
            arg3 = listOf(makeBlock(IntSize(width = 20, height = 15), Layout.fillHeight)),
            arg4 = makeFullBounds(IntSize(width = 20, height = 15)),
        ),
        case(
            arg1 = "внутри прокрутки: fill поперёк оси — по содержимому",
            arg2 = ContainerScene(row, parentModifier = scroll),
            arg3 = listOf(
                makeBlock(IntSize(width = 20, height = 15), Layout(width = makeFixed(size = 20), height = makeFill())),
            ),
            arg4 = makeFullBounds(IntSize(width = 20, height = 15)),
        ),
    ) { _, scene, children, expected ->
        shouldReturnTest(expected) {
            scene.getBounds(children)
        }
    }

    // Ленивый список не отвечает, какой он ширины, — граница описана в KDoc ContainerView.
    shouldThrowExactlyTest<IllegalStateException>(
        options = TestOptions(name = "ленивый список hug во всю высоту рядом с fill вдоль строки"),
    ) {
        fillRow.getBounds(makeLazyButtonRow(Layout.fillHeight))
    }
})
