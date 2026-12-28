package io.github.nakulov.uidesign.compose.core.event

import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import io.github.nakulov.uidesign.compose.core.appearance.makeShape
import io.github.nakulov.uidesign.compose.core.theme.ComponentRipple
import io.github.nakulov.uidesign.core.appearance.Appearance

// Отдельный слой, а не indication самого компонента: иначе обрезка по скруглению срезала бы и содержимое.
@Composable
internal fun BoxScope.RippleLayer(
    appearance: Appearance.Plain,
    interactionSource: InteractionSource,
    ripple: ComponentRipple,
) {
    val currentRipple by rememberUpdatedState(ripple)
    val indication = remember { RippleIndication(rippleSupplier = { currentRipple }) }
    Box(
        Modifier.matchParentSize()
            .clip(makeShape(appearance.cornerRadius))
            .indication(interactionSource, indication),
    )
}
