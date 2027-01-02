package io.github.nakulov.uidesign.compose.core.event

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.uidesign.core.event.Event
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.coJustRun
import io.mockk.coVerifySequence
import io.mockk.confirmVerified
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verifySequence

class EventModifierExtSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val eventConsumer = mockk<(Event) -> Unit> {
        justRun { this@mockk.invoke(any()) }
    }
    val outerAction = mockk<() -> Unit> {
        justRun { this@mockk.invoke() }
    }

    withGivens(
        nameFn = { case -> "нажатие получает компонент: ${case.arg1}" },
        case(arg1 = "click", arg2 = setOf(makeClick())),
        case(arg1 = "click и longPress", arg2 = setOf(makeClick(), makeLongPress())),
        case(arg1 = "первый из двух click", arg2 = setOf(makeClick(), makeOtherClick())),
    ) { _, events ->
        val scene = makeNestedScene(
            events = events,
            isEnabled = true,
            eventConsumer = eventConsumer,
            outerAction = outerAction,
        )
        `when` {
            scene.render()
            scene.sendPointerEvent(PointerEventType.Press, makeSceneCenter())
            scene.sendPointerEvent(PointerEventType.Release, makeSceneCenter())
            then {
                verifySequence { eventConsumer(makeClick()) }
                confirmVerified(outerAction)
            }
        }
    }

    withGivens(
        nameFn = { case -> "нажатие не получает никто: ${case.arg1}" },
        case(
            arg1 = "выключен, есть click",
            arg2 = setOf(makeClick()),
            arg3 = false,
        ),
        case(
            arg1 = "выключен, событий нет",
            arg2 = null,
            arg3 = false,
        ),
        case(
            arg1 = "только longPress",
            arg2 = setOf(makeLongPress()),
            arg3 = true,
        ),
    ) { _, events, isEnabled ->
        val scene = makeNestedScene(
            events = events,
            isEnabled = isEnabled,
            eventConsumer = eventConsumer,
            outerAction = outerAction,
        )
        `when` {
            scene.render()
            scene.sendPointerEvent(PointerEventType.Press, makeSceneCenter())
            scene.sendPointerEvent(PointerEventType.Release, makeSceneCenter())
            then {
                confirmVerified(eventConsumer, outerAction)
            }
        }
    }

    withGivens(
        nameFn = { case -> "нажатие получает внешний компонент: ${case.arg1}" },
        case(arg1 = "событий нет", arg2 = null),
        case(arg1 = "только событие не про нажатие", arg2 = setOf(makeFocus())),
    ) { _, events ->
        val scene = makeNestedScene(
            events = events,
            isEnabled = true,
            eventConsumer = eventConsumer,
            outerAction = outerAction,
        )
        `when` {
            scene.render()
            scene.sendPointerEvent(PointerEventType.Press, makeSceneCenter())
            scene.sendPointerEvent(PointerEventType.Release, makeSceneCenter())
            then {
                verifySequence { outerAction() }
                confirmVerified(eventConsumer)
            }
        }
    }

    given(name = "долгое нажатие: click после longPress не приходит") {
        val scene = makeInstantLongPressScene(setOf(makeClick(), makeLongPress()), eventConsumer)
        `when` {
            scene.render()
            scene.sendPointerEvent(PointerEventType.Press, makeSceneCenter())
            scene.sendPointerEvent(PointerEventType.Release, makeSceneCenter())
            then {
                verifySequence { eventConsumer(makeLongPress()) }
            }
        }
    }

    given(name = "нажатие и отпускание пишутся в переданный interactionSource") {
        val interactionSource = mockk<MutableInteractionSource> {
            coJustRun { emit(any()) }
        }
        val scene = makeClickScene(interactionSource, eventConsumer)
        `when` {
            scene.render()
            // Касание, а не мышь: мышь добавляет в источник ещё и наведение.
            scene.sendPointerEvent(PointerEventType.Press, makeSceneCenter(), type = PointerType.Touch)
            scene.sendPointerEvent(PointerEventType.Release, makeSceneCenter(), type = PointerType.Touch)
            then {
                coVerifySequence {
                    interactionSource.emit(ofType<PressInteraction.Press>())
                    interactionSource.emit(ofType<PressInteraction.Release>())
                }
            }
        }
    }
})
