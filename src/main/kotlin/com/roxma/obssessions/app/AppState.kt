package com.roxma.obssessions.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.roxma.obssessions.hotkey.GlobalHotkey
import com.roxma.obssessions.model.Session
import com.roxma.obssessions.model.Timestamp
import com.roxma.obssessions.obs.ObsClient
import com.roxma.obssessions.obs.ObsState
import com.roxma.obssessions.obs.RecordingStoppedEvent
import com.roxma.obssessions.store.AppConfig
import com.roxma.obssessions.store.ConfigStore
import com.roxma.obssessions.store.SessionStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import java.nio.file.Path
import kotlin.time.Duration

class AppState(
    private val scope: CoroutineScope,
    private val configStore: ConfigStore = ConfigStore(),
    private val sessionStore: SessionStore = SessionStore(),
    val obsClient: ObsClient = ObsClient(scope),
) {
    var config by mutableStateOf(configStore.load())
        private set

    var session by mutableStateOf(Session())
        private set

    var statusMessage by mutableStateOf("Connecting to OBS...")
        private set

    var obsState by mutableStateOf<ObsState>(ObsState.Disconnected)
        private set

    val hotkey = GlobalHotkey(onHotkeyPressed = { markTimestamp("") })

    init {
        obsClient.state.onEach { state ->
            obsState = state
            statusMessage = when (state) {
                is ObsState.Disconnected -> "OBS not connected. Start OBS and try again."
                is ObsState.Idle -> "Not recording"
                is ObsState.Recording -> "Recording"
            }
        }.launchIn(scope)

        obsClient.recordingStopped.onEach { event ->
            onRecordingStopped(event)
        }.launchIn(scope)

        hotkey.targetKey = config.hotkey
        hotkey.register()
        connectObs()
    }

    fun connectObs() {
        statusMessage = "Connecting to OBS..."
        obsClient.connect(config.host, config.port, config.password)
    }

    fun markTimestamp(comment: String = ""): String? {
        val state = obsState
        if (state !is ObsState.Recording) {
            statusMessage = "OBS is not recording."
            return null
        }
        val ts = Timestamp(elapsed = state.elapsed, comment = comment)
        session = session.mark(ts)
        val label = "Marked: ${formatElapsed(state.elapsed)}" +
            if (comment.isNotBlank()) "  —  \"$comment\"" else ""
        statusMessage = label
        return label
    }

    fun editComment(index: Int, text: String) {
        session = session.editComment(index, text)
    }

    fun removeTimestamp(index: Int) {
        session = session.removeAt(index)
    }

    fun saveAndReset() {
        saveSession(obsOutputPath = null)
        session = Session()
        statusMessage = "Ready for next session."
    }

    fun saveAndExit(): Boolean {
        saveSession(obsOutputPath = null)
        hotkey.unregister()
        obsClient.disconnect()
        return true
    }

    fun saveConfig(newConfig: AppConfig) {
        configStore.save(newConfig)
        config = newConfig
        hotkey.targetKey = newConfig.hotkey
        connectObs()
    }

    fun changeHotkey(newKey: String) {
        val updated = config.copy(hotkey = newKey.lowercase())
        configStore.save(updated)
        config = updated
        hotkey.targetKey = updated.hotkey
        statusMessage = "Hotkey set: ${updated.hotkey.uppercase()}"
    }

    fun startHotkeyCapture(onCaptured: (String) -> Unit) {
        hotkey.onKeyCaptured = { key ->
            changeHotkey(key)
            onCaptured(key)
        }
        hotkey.capturing = true
    }

    fun loadSessionFile(path: Path): List<Timestamp> {
        return sessionStore.load(path)
    }

    fun listSessionFiles(): List<Path> {
        val dir = Path.of(config.saveDir)
        return sessionStore.listSessionFiles(dir)
    }

    fun currentElapsed(): Duration? {
        return (obsState as? ObsState.Recording)?.elapsed
    }

    private fun onRecordingStopped(event: RecordingStoppedEvent) {
        saveSession(obsOutputPath = event.outputPath)
        session = Session()
    }

    private fun saveSession(obsOutputPath: String?) {
        if (session.timestamps.isEmpty()) return

        val outputPath = when (val resolution = sessionStore.resolveOutputPath(obsOutputPath)) {
            is SessionStore.PathResolution.FromObs -> resolution.path
            is SessionStore.PathResolution.NeedsFallback -> sessionStore.fallbackPath(Path.of(config.saveDir))
        }
        sessionStore.save(session, outputPath)
    }

    private fun formatElapsed(d: Duration): String {
        val total = d.inWholeSeconds
        val h = total / 3600
        val m = (total % 3600) / 60
        val s = total % 60
        return "%02d:%02d:%02d".format(h, m, s)
    }
}
