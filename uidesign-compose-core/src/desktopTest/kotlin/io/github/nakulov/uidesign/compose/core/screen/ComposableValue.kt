package io.github.nakulov.uidesign.compose.core.screen

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ExperimentalTestApi

/**
 * Вызывает `@Composable`-функцию на экране и возвращает её результат: значение сравнивает `shouldReturnTest`.
 *
 * Исключение KT-TEST-6: `setContent` результата не возвращает, без переменной значение из него не достать.
 */
@OptIn(ExperimentalTestApi::class)
fun <T> getComposableValue(valueSupplier: @Composable () -> T): T {
    val values = mutableListOf<T>()
    return getUiResult({ values += valueSupplier() }) { values.first() }
}
