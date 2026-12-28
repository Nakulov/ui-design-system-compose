package io.github.nakulov.uidesign.compose.core.rendering

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.nakulov.uidesign.components.badge.Badge
import io.github.nakulov.uidesign.components.container.Container
import io.github.nakulov.uidesign.components.image.Image
import io.github.nakulov.uidesign.components.pressable.Pressable
import io.github.nakulov.uidesign.components.scrolllist.ScrollList
import io.github.nakulov.uidesign.components.text.Text
import io.github.nakulov.uidesign.components.textfield.TextField
import io.github.nakulov.uidesign.core.component.Component
import io.github.nakulov.uidesign.core.component.ComponentRenderers
import io.github.nakulov.uidesign.runtime.Interaction

typealias RenderConsumer = @Composable (Component, Modifier, (Interaction) -> Unit) -> Unit

// Мост к моку: функции ComponentRenderers — @Composable, every и verify их не вызовут. Тест передаёт сюда мок
// обычной функции или отрисовку одной модели.
class ComponentRenderersBridge(
    private val renderConsumer: RenderConsumer,
) : ComponentRenderers {

    @Composable
    override fun Badge(
        component: Badge,
        modifier: Modifier,
        interactionConsumer: (Interaction) -> Unit,
    ) {
        renderConsumer(
            component,
            modifier,
            interactionConsumer,
        )
    }

    @Composable
    override fun Container(
        component: Container,
        modifier: Modifier,
        interactionConsumer: (Interaction) -> Unit,
    ) {
        renderConsumer(
            component,
            modifier,
            interactionConsumer,
        )
    }

    @Composable
    override fun Image(
        component: Image,
        modifier: Modifier,
        interactionConsumer: (Interaction) -> Unit,
    ) {
        renderConsumer(
            component,
            modifier,
            interactionConsumer,
        )
    }

    @Composable
    override fun Pressable(
        component: Pressable,
        modifier: Modifier,
        interactionConsumer: (Interaction) -> Unit,
    ) {
        renderConsumer(
            component,
            modifier,
            interactionConsumer,
        )
    }

    @Composable
    override fun ScrollList(
        component: ScrollList,
        modifier: Modifier,
        interactionConsumer: (Interaction) -> Unit,
    ) {
        renderConsumer(
            component,
            modifier,
            interactionConsumer,
        )
    }

    @Composable
    override fun Text(
        component: Text,
        modifier: Modifier,
        interactionConsumer: (Interaction) -> Unit,
    ) {
        renderConsumer(
            component,
            modifier,
            interactionConsumer,
        )
    }

    @Composable
    override fun TextField(
        component: TextField,
        modifier: Modifier,
        interactionConsumer: (Interaction) -> Unit,
    ) {
        renderConsumer(
            component,
            modifier,
            interactionConsumer,
        )
    }

    @Composable
    override fun Other(
        component: Component,
        modifier: Modifier,
        interactionConsumer: (Interaction) -> Unit,
    ) {
        renderConsumer(
            component,
            modifier,
            interactionConsumer,
        )
    }
}
