package io.github.nakulov.uidesign.compose.container.arrangement.linear

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import io.github.nakulov.uidesign.compose.container.arrangement.SceneChild
import io.github.nakulov.uidesign.compose.container.arrangement.makeBlock
import io.github.nakulov.uidesign.compose.container.arrangement.makeHugBlock
import io.github.nakulov.uidesign.compose.core.layout.fillWidth
import io.github.nakulov.uidesign.compose.core.layout.hug
import io.github.nakulov.uidesign.core.layout.Layout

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

fun makeLazyButtonRow(layout: Layout): List<SceneChild> {
    return listOf(makeBlock(IntSize(width = 100, height = 40), Layout.fillWidth), makeLazyRow(layout))
}

private fun makeLazyColumn(itemCount: Int): SceneChild {
    return SceneChild(Layout.hug) { modifier ->
        LazyColumn(modifier) {
            items(itemCount) {
                Box(Modifier.size(width = 50.dp, height = 10.dp))
            }
        }
    }
}

private fun makeLazyRow(layout: Layout): SceneChild {
    return SceneChild(layout) { modifier ->
        LazyRow(modifier) {
            items(count = 2) {
                Box(Modifier.size(width = 50.dp, height = 10.dp))
            }
        }
    }
}
