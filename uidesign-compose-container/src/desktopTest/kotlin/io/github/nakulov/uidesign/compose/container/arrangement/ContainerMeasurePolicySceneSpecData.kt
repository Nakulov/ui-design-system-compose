package io.github.nakulov.uidesign.compose.container.arrangement

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.nakulov.uidesign.components.container.definitions.alignment.ContainerRowAlignment
import io.github.nakulov.uidesign.components.container.definitions.arrangement.ContainerArrangement
import io.github.nakulov.uidesign.compose.container.arrangement.linear.makeRow
import io.github.nakulov.uidesign.compose.core.layout.fillHeight
import io.github.nakulov.uidesign.compose.core.layout.hug
import io.github.nakulov.uidesign.compose.core.padding.toPaddingValues
import io.github.nakulov.uidesign.core.layout.Layout
import io.github.nakulov.uidesign.core.padding.Padding
import io.github.nakulov.uidesign.foundation.spacing.Spacing
import androidx.compose.ui.layout.Layout as ComposeLayout

// Контейнер с отступами 12 со всех сторон.
fun makePaddedScene(arrangement: ContainerArrangement): ContainerScene {
    return makeDirectedScene(arrangement, LayoutDirection.Ltr)
}

fun makeRightToLeftScene(arrangement: ContainerArrangement): ContainerScene {
    return makeDirectedScene(arrangement, LayoutDirection.Rtl)
}

fun makeCloseBlock(): SceneChild {
    return makeBlock(IntSize(width = 24, height = 24), makeCloseLayout())
}

// Вложенная строка шириной 58: дети 20 и 30, промежуток 8. Закреплённый ребёнок шириной 24 на ширину не влияет.
fun makeNestedRow(): SceneChild {
    val closeBlock = makeCloseBlock()
    val childModifier = Modifier.layoutId(Layout.hug)
    return SceneChild(Layout.fillHeight) { modifier ->
        ComposeLayout(
            content = {
                Box(childModifier.size(width = 20.dp, height = 10.dp))
                Box(childModifier.size(width = 30.dp, height = 10.dp))
                closeBlock.contentConsumer(Modifier.layoutId(closeBlock.layout))
            },
            modifier,
            ContainerMeasurePolicy(makePackedRow(), makeMediumPadding().toPaddingValues()),
        )
    }
}

fun makeBaselineScene(): ContainerScene {
    return ContainerScene(makeRow(ContainerRowAlignment.Baseline))
}

// Текст и карточка: картинка, промежуток 8, такой же текст. В углу карточки — метка с текстом.
fun makeCardRow(): List<SceneChild> {
    val title = makeTitle()
    val card = makeBadgeCard {
        title.contentConsumer(Modifier.layoutId(title.layout))
    }
    return listOf(title, card)
}

// Текст и карточка, в которой, кроме метки, текста нет.
fun makeImageCardRow(): List<SceneChild> {
    val card = makeBadgeCard {
        // Под картинкой ничего нет.
    }
    return listOf(makeTitle(), card)
}

fun makeImageCardRowBounds(): List<IntRect> {
    return listOf(
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 80, height = 35)),
        IntRect(IntOffset(x = 0, y = 15), IntSize(width = 40, height = 20)),
        IntRect(IntOffset(x = 40, y = 0), IntSize(width = 40, height = 30)),
    )
}

fun makeCardRowBounds(): List<IntRect> {
    return listOf(
        IntRect(IntOffset(x = 0, y = 0), IntSize(width = 80, height = 58)),
        IntRect(IntOffset(x = 0, y = 38), IntSize(width = 40, height = 20)),
        IntRect(IntOffset(x = 40, y = 0), IntSize(width = 40, height = 58)),
    )
}

private fun makeTitle(): SceneChild {
    return makeText(IntSize(width = 40, height = 20), baseline = 15)
}

private fun makeBadgeCard(contentAction: @Composable () -> Unit): SceneChild {
    val badge = makeText(IntSize(width = 10, height = 8), baseline = 5)
    val closeBlock = makeCloseBlock()
    val imageModifier = Modifier.layoutId(Layout.hug)
    return SceneChild(Layout.hug) { modifier ->
        ComposeLayout(
            content = {
                Box(imageModifier.size(width = 40.dp, height = 30.dp))
                contentAction()
                badge.contentConsumer(Modifier.layoutId(closeBlock.layout))
            },
            modifier,
            ContainerMeasurePolicy(makePackedColumn(), makeMediumPadding().toPaddingValues()),
        )
    }
}

private fun makeDirectedScene(arrangement: ContainerArrangement, layoutDirection: LayoutDirection): ContainerScene {
    return ContainerScene(
        arrangement,
        padding = makeMediumPadding(),
        layoutDirection = layoutDirection,
    )
}

private fun makeMediumPadding(): Padding {
    return Padding.All(value = Spacing.M)
}
