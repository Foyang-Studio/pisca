package tech.foyang.pisca.desktop

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import tech.foyang.pisca.app.App

fun main() =
    application {
        Window(onCloseRequest = ::exitApplication, title = "Pisca") {
            App(platform = "Desktop")
        }
    }
