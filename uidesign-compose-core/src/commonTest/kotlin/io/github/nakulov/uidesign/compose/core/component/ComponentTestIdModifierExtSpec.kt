package io.github.nakulov.uidesign.compose.core.component

import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.core.component.definitions.ComponentTestId
import io.kotest.core.spec.style.BehaviorSpec

class ComponentTestIdModifierExtSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "testId: ${case.arg1}" },
        case(
            arg1 = ComponentTestId(value = TEST_ID),
            arg2 = Modifier.padding(8.dp)
                .testTag(TEST_ID),
        ),
        case(arg1 = null, arg2 = Modifier.padding(8.dp)),
    ) { testId, expected ->
        shouldReturnTest(expected, options = TestOptions(name = "цепочка модификаторов")) {
            Modifier.padding(8.dp)
                .makeTestId(testId)
        }
    }
})
