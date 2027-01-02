package io.github.nakulov.uidesign.compose.core.elevation

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.kotest.core.spec.style.BehaviorSpec

class PathExtSpec : BehaviorSpec({
    val componentSize = Size(width = 100f, height = 50f)
    val shadowSize = Size(width = 160f, height = 110f)
    val path = makeTrianglePath()

    shouldReturnTest(
        expected = Rect(Offset.Zero, shadowSize),
        options = TestOptions(name = "контур растянут до размера тени"),
    ) {
        path.toStretched(from = componentSize, to = shadowSize)
            .getBounds()
    }

    shouldReturnTest(
        expected = Rect(Offset.Zero, componentSize),
        options = TestOptions(name = "исходный контур не меняется"),
    ) {
        path.toStretched(from = componentSize, to = shadowSize)
        path.getBounds()
    }
})
