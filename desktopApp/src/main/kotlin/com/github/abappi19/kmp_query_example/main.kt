package com.github.abappi19.kmp_query_example

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Kmpqueryexample",
    ) {
        App()
    }
}
