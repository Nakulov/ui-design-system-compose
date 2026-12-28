package io.github.nakulov.uidesign.compose.core.event

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import io.github.nakulov.uidesign.compose.core.theme.ComponentRipple

// Экземпляр не меняется вместе с темой: с новым Compose пересоздал бы узел отклика и оборвал волну.
@Composable
internal fun rememberRippleIndication(ripple: ComponentRipple): RippleIndication {
    val currentRipple by rememberUpdatedState(ripple)
    return remember { RippleIndication(rippleSupplier = { currentRipple }) }
}
