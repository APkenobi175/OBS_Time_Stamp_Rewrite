package com.roxma.obssessions.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.roxma.obssessions.app.AppState

@Composable
fun App(appState: AppState, onExit: () -> Unit) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabTitles = listOf("Main", "Timestamps", "History", "Settings")

    MaterialTheme {
        Column(modifier = Modifier.fillMaxSize().background(BgColor)) {
            TabRow(
                selectedTabIndex = selectedTab,
                backgroundColor = BgCard,
                contentColor = Accent,
            ) {
                tabTitles.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) },
                    )
                }
            }

            when (selectedTab) {
                0 -> MainTab(appState, onExit)
                1 -> TimestampsTab(appState)
                2 -> HistoryTab(appState)
                3 -> SettingsTab(appState)
            }
        }
    }
}
