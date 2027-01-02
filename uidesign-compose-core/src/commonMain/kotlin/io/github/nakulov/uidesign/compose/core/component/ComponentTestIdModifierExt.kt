package io.github.nakulov.uidesign.compose.core.component

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import io.github.nakulov.uidesign.core.component.definitions.ComponentTestId

internal fun Modifier.makeTestId(testId: ComponentTestId?): Modifier {
    if (testId == null) return this
    return testTag(testId.value)
}
