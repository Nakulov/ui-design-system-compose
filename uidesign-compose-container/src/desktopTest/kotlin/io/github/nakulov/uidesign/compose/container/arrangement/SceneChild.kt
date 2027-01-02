package io.github.nakulov.uidesign.compose.container.arrangement

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.nakulov.uidesign.core.layout.Layout

class SceneChild(
    val layout: Layout,
    val contentConsumer: @Composable (Modifier) -> Unit,
)
