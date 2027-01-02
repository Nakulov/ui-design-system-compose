package io.github.nakulov.uidesign.compose.core.event

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.platform.ViewConfiguration
import androidx.compose.ui.unit.DpSize
import io.github.nakulov.uidesign.components.pressable.PressableEvent
import io.github.nakulov.uidesign.components.textfield.TextFieldEvent
import io.github.nakulov.uidesign.core.event.Event
import io.github.nakulov.uidesign.runtime.JsonPayload
import io.mockk.every
import io.mockk.mockk
import kotlinx.serialization.json.JsonPrimitive

private const val SCENE_SIZE = 100

fun makeClick(): PressableEvent.Click {
    return PressableEvent.Click(payload = makePayload(action = "openProduct"))
}

fun makeOtherClick(): PressableEvent.Click {
    return PressableEvent.Click(payload = makePayload(action = "openProfile"))
}

fun makeLongPress(): PressableEvent.LongPress {
    return PressableEvent.LongPress(payload = makePayload(action = "copyLink"))
}

fun makeFocus(): TextFieldEvent.Focus {
    return TextFieldEvent.Focus(payload = makePayload(action = "trackFocus"))
}

fun makeSceneCenter(): Offset {
    return Offset(x = 50f, y = 50f)
}

fun makeNestedScene(
    events: Set<Event>?,
    isEnabled: Boolean,
    eventConsumer: (Event) -> Unit,
    outerAction: () -> Unit,
): ImageComposeScene {
    return ImageComposeScene(width = SCENE_SIZE, height = SCENE_SIZE) {
        val outerModifier = Modifier.fillMaxSize()
            .clickable(
                interactionSource = null,
                indication = null,
                onClick = outerAction,
            )
        val innerModifier = Modifier.fillMaxSize()
            .makeEvents(
                events = events,
                interactionSource = MutableInteractionSource(),
                isEnabled = isEnabled,
                eventConsumer = eventConsumer,
            )
        Box(outerModifier) {
            Box(innerModifier)
        }
    }
}

fun makeClickScene(interactionSource: MutableInteractionSource, eventConsumer: (Event) -> Unit): ImageComposeScene {
    return ImageComposeScene(width = SCENE_SIZE, height = SCENE_SIZE) {
        val modifier = Modifier.fillMaxSize()
            .makeEvents(
                setOf(makeClick()),
                interactionSource,
                eventConsumer = eventConsumer,
            )
        Box(modifier)
    }
}

fun makeInstantLongPressScene(events: Set<Event>, eventConsumer: (Event) -> Unit): ImageComposeScene {
    val viewConfiguration = makeInstantLongPressConfiguration()
    return ImageComposeScene(width = SCENE_SIZE, height = SCENE_SIZE) {
        val modifier = Modifier.fillMaxSize()
            .makeEvents(
                events,
                MutableInteractionSource(),
                eventConsumer = eventConsumer,
            )
        CompositionLocalProvider(LocalViewConfiguration provides viewConfiguration) {
            Box(modifier)
        }
    }
}

private fun makeInstantLongPressConfiguration(): ViewConfiguration {
    return mockk {
        every { longPressTimeoutMillis } returns 0L
        every { minimumTouchTargetSize } returns DpSize.Zero
        every { touchSlop } returns 0f
    }
}

private fun makePayload(action: String): JsonPayload {
    return JsonPayload(json = JsonPrimitive(action))
}
