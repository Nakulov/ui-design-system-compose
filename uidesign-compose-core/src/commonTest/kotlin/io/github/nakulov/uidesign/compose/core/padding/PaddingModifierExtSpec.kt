package io.github.nakulov.uidesign.compose.core.padding

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.uidesign.core.padding.Padding
import io.github.nakulov.uidesign.foundation.spacing.Spacing
import io.kotest.core.spec.style.BehaviorSpec

class PaddingModifierExtSpec : BehaviorSpec({
    shouldReturnTest(
        expected = Modifier.padding(8.dp)
            .padding(PaddingValues(16.dp)),
        options = TestOptions(name = "отступ добавлен в конец цепочки"),
    ) {
        Modifier.padding(8.dp)
            .makePadding(Padding.All(value = Spacing.L))
    }
})
