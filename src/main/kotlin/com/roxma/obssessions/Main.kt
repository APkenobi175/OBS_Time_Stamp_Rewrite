package com.roxma.obssessions

import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.roxma.obssessions.app.AppState
import com.roxma.obssessions.ui.App

fun main() = application {
    val scope = rememberCoroutineScope()
    val appState = remember { AppState(scope) }

    val windowState = rememberWindowState(
        width = 480.dp,
        height = 620.dp,
        position = WindowPosition(Alignment.Center),
    )

    Window(
        onCloseRequest = {
            if (appState.config.silentClose) {
                appState.saveAndExit()
                exitApplication()
            } else {
                appState.saveAndExit()
                exitApplication()
            }
        },
        title = "OBS Sessions",
        state = windowState,
    ) {
        App(appState) { exitApplication() }
    }
}
