package com.roxma.obssessions.obs

import kotlin.time.Duration

sealed interface ObsState {
    data object Disconnected : ObsState
    data object Idle : ObsState
    data class Recording(val elapsed: Duration) : ObsState
}

data class RecordingStoppedEvent(val outputPath: String?)
