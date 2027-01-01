package io.github.nakulov.uidesign.compose.core.padding

import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import io.github.nakulov.uidesign.core.padding.Padding

public fun Modifier.makePadding(padding: Padding): Modifier {
    return padding(padding.toPaddingValues())
}
