package io.github.nakulov.uidesign.compose.core.screen

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ExperimentalTestApi

/**
 * Рисует содержимое и возвращает значения, которые оно передало в `valueConsumer`, — по порядку отрисовки. Для значений
 * из вложенного содержимого: результат одной `@Composable`-функции возвращает `getComposableValue`.
 *
 * Исключение KT-TEST-6: `setContent` результата не возвращает, без переменной значения из него не достать.
 */
@OptIn(ExperimentalTestApi::class)
fun <T> getComposableValues(contentConsumer: @Composable (valueConsumer: (T) -> Unit) -> Unit): List<T> {
    val values = mutableListOf<T>()
    return getUiResult({ contentConsumer { value -> values += value } }) { values.toList() }
}
