package io.github.nakulov.uidesign.compose.sample.app.desktop

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

private const val WINDOW_TITLE = "UI Design Sample"

// Компонент — один на приложение, поэтому создаётся до окна.
fun main() {
    val component = DaggerAppComponent.create()
    application {
        Window(onCloseRequest = { exitApplication() }, title = WINDOW_TITLE) {
            SampleApp(component)
        }
    }
}
