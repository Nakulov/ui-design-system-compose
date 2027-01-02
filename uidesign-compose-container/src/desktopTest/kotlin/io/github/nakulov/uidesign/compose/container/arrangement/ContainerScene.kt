package io.github.nakulov.uidesign.compose.container.arrangement

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.round
import io.github.nakulov.uidesign.components.container.definitions.arrangement.ContainerArrangement
import io.github.nakulov.uidesign.compose.core.layout.hug
import io.github.nakulov.uidesign.compose.core.layout.makeLayout
import io.github.nakulov.uidesign.compose.core.padding.makePadding
import io.github.nakulov.uidesign.compose.core.padding.toPaddingValues
import io.github.nakulov.uidesign.core.layout.Layout
import io.github.nakulov.uidesign.core.padding.Padding
import io.github.nakulov.uidesign.foundation.spacing.Spacing
import androidx.compose.ui.layout.Layout as ComposeLayout

private const val SCENE_SIZE = 300

// Исключение KT-TEST-6: Compose отдаёт места детей только обратным вызовом после раскладки. Функция собирает их в
// список, который сравнивается с ожидаемым целиком.
class ContainerScene(
    private val arrangement: ContainerArrangement,
    private val layout: Layout = Layout.hug,
    private val padding: Padding = Padding.All(value = Spacing.Zero),
    private val layoutDirection: LayoutDirection = LayoutDirection.Ltr,
    private val parentModifier: Modifier = Modifier,
) {

    // Место контейнера, затем места детей по порядку — в сцене 300 × 300, один dp — один пиксель.
    fun getBounds(children: List<SceneChild>): List<IntRect> {
        val bounds = MutableList(children.size + 1) { IntRect.Zero }
        val scene = ImageComposeScene(width = SCENE_SIZE, height = SCENE_SIZE) {
            CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                Box(parentModifier) {
                    Container(children) { index, place -> bounds[index] = getBounds(place) }
                }
            }
        }
        scene.render()
        scene.close()
        return bounds
    }

    @Composable
    private fun Container(children: List<SceneChild>, placeConsumer: (Int, LayoutCoordinates) -> Unit) {
        val modifier = Modifier.onGloballyPositioned { place -> placeConsumer(/* p1 = */ 0, place) }
            .makeLayout(layout)
            .makePadding(padding)
        ComposeLayout(
            content = {
                children.forEachIndexed { index, child ->
                    val childModifier = Modifier.layoutId(child.layout)
                        .onGloballyPositioned { place -> placeConsumer(index + 1, place) }
                        .makeLayout(child.layout)
                    child.contentConsumer(childModifier)
                }
            },
            modifier,
            ContainerMeasurePolicy(arrangement, padding.toPaddingValues()),
        )
    }

    private fun getBounds(place: LayoutCoordinates): IntRect {
        val position = place.positionInRoot()
        return IntRect(position.round(), place.size)
    }
}
