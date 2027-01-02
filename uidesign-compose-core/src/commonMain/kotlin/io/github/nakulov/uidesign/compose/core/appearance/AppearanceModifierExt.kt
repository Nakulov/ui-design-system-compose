package io.github.nakulov.uidesign.compose.core.appearance

import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import io.github.nakulov.uidesign.compose.core.corners.toShape
import io.github.nakulov.uidesign.compose.core.elevation.makeShadow
import io.github.nakulov.uidesign.core.appearance.Appearance

/**
 * Применяет вид [appearance] для текущего состояния компонента: тень, фон, отклик на нажатие, наложение, обводку
 * и обрезку.
 *
 * Отступы добавляются после него: фон и обрезка идут по границе компонента, а не по отступам.
 *
 * [interactionSource] — источник нажатия и фокуса, тот же, что у `makeEvents` или поля ввода; `null` — компонент
 * не нажимается и не получает фокус, отклика на нажатие нет. Источник создаётся один раз: после подмены во время
 * нажатия компонент может остаться нажатым до следующего касания.
 *
 * Отклик на нажатие у `Control` и `Selectable` — волна цвета `pressed.overlay`, у `Focusable` его нет. У `Plain`
 * и там, где `pressed.overlay` не задан, — `LocalIndication`: его задаёт приложение, иначе Compose рисует серый
 * прямоугольник. По скруглению `LocalIndication` обрезается, только если включён `isClip`.
 *
 * Фокус с клавиатуры у `Control` и `Selectable` — ровное затемнение цвета `pressed.overlay`, пока фокус не уйдёт.
 * У `Plain` и там, где `pressed.overlay` не задан, его рисует `LocalIndication`, у `Focusable` — вид `focused`.
 */
@Composable
public fun Modifier.makeAppearance(
    appearance: Appearance,
    isEnabled: Boolean = true,
    isSelected: Boolean = false,
    interactionSource: InteractionSource? = null,
): Modifier {
    val isPressed = interactionSource?.collectIsPressedAsState()
        ?.value ?: false
    val isFocused = interactionSource?.collectIsFocusedAsState()
        ?.value ?: false
    val plain = appearance.toPlain(
        isEnabled = isEnabled,
        isSelected = isSelected,
        isPressed = isPressed,
        isFocused = isFocused,
    )
    val plainModifier = makePlain(plain)
    // Отклик — после clip: рисуется поверх содержимого, под наложением и обводкой, и обрезается вместе с содержимым.
    return interactionSource?.let { source ->
        plainModifier.makePressFeedback(
            appearance.toPressFeedback(isSelected),
            source,
            isFocused = isFocusVisible(isEnabled, isFocused),
        )
    } ?: plainModifier
}

@Composable
private fun Modifier.makePlain(plain: Appearance.Plain): Modifier {
    val shape = plain.cornerRadius
        ?.toShape() ?: RectangleShape
    // Тень — до clip: он обрезает всё, что выходит за границы компонента.
    val shadowed = plain.shadow
        ?.let { shadow -> makeShadow(shadow, shape) } ?: this
    // Обводка и наложение рисуют сначала всё, что после них, затем себя: обводка раньше — значит, выше.
    val stroked = plain.stroke
        ?.let { stroke -> shadowed.makeStroke(stroke, shape) } ?: shadowed
    val overlaid = plain.overlay
        ?.let { fill -> stroked.makeOverlay(fill, shape) } ?: stroked
    val filled = plain.background
        ?.let { fill -> overlaid.makeBackground(fill, shape) } ?: overlaid
    // clip — последний: обрезает только содержимое.
    return if (plain.isClip) filled.clip(shape) else filled
}
