package io.github.nakulov.uidesign.compose.container.event

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.components.container.ContainerEvent
import io.github.nakulov.uidesign.components.container.ContainerInteraction
import io.github.nakulov.uidesign.runtime.Interaction
import io.github.nakulov.uidesign.runtime.JsonPayload
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verifySequence
import kotlinx.serialization.json.JsonPrimitive

class CreateContainerEventConsumerSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val interactionConsumer = mockk<(Interaction) -> Unit> {
        justRun { this@mockk.invoke(any()) }
    }
    val click = ContainerEvent.Click(payload = JsonPayload(json = JsonPrimitive(value = "openProduct")))
    val longPress = ContainerEvent.LongPress(payload = JsonPayload(json = JsonPrimitive(value = "copyLink")))

    withGivens(
        nameFn = { case -> "событие: ${case.arg1}" },
        case(arg1 = click, arg2 = ContainerInteraction.Click(event = click)),
        case(arg1 = longPress, arg2 = ContainerInteraction.LongPress(event = longPress)),
    ) { event, interaction ->
        `when` {
            createContainerEventConsumer(interactionConsumer).invoke(event)
            then {
                verifySequence { interactionConsumer(interaction) }
            }
        }
    }
})
