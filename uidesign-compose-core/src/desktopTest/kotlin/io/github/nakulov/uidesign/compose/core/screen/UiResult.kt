package io.github.nakulov.uidesign.compose.core.screen

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest

/**
 * Рисует содержимое и возвращает то, что прочитано с экрана: значение сравнивает `shouldReturnTest`.
 *
 * Исключение KT-TEST-6: `runComposeUiTest` результата не возвращает, без переменной значение из него не достать.
 */
@OptIn(ExperimentalTestApi::class)
fun <T> getUiResult(contentAction: @Composable () -> Unit, resultFunction: suspend ComposeUiTest.() -> T): T {
    val results = mutableListOf<T>()
    runComposeUiTest {
        setContent(contentAction)
        results += resultFunction()
    }
    return results.first()
}
