package io.github.nakulov.uidesign.compose.core.screen

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput

// Дольше задержки, с которой Compose показывает нажатие.
private const val PRESS_MILLIS = 200L

/**
 * Ставит палец в точку элемента с меткой [tag] и возвращает два состояния «нажат»: пока палец на экране и после
 * [releaseConsumer].
 *
 * Исключение KT-TEST-6: состояние «нажат» меняется при перерисовке, без переменной его из `setContent` не достать.
 */
@OptIn(ExperimentalTestApi::class)
fun getPressedStates(
    tag: String,
    point: Offset,
    screenConsumer: @Composable (MutableInteractionSource) -> Unit,
    releaseConsumer: ComposeUiTest.() -> Unit,
): List<Boolean> {
    val source = MutableInteractionSource()
    val states = mutableListOf<Boolean>()
    return getUiResult({
        val isPressed = source.collectIsPressedAsState()
        states += isPressed.value
        screenConsumer(source)
    }) {
        onNodeWithTag(tag).performTouchInput { down(point) }
        mainClock.advanceTimeBy(PRESS_MILLIS)
        waitForIdle()
        val held = states.last()
        releaseConsumer()
        waitForIdle()
        listOf(held, states.last())
    }
}
