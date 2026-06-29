package com.roxma.obssessions.obs

import io.obswebsocket.community.client.OBSRemoteController
import io.obswebsocket.community.client.message.event.outputs.RecordStateChangedEvent
import io.obswebsocket.community.client.message.request.record.GetRecordStatusRequest
import io.obswebsocket.community.client.message.response.record.GetRecordStatusResponse
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

class ObsClient(private val scope: CoroutineScope) {

    private val _state = MutableStateFlow<ObsState>(ObsState.Disconnected)
    val state: StateFlow<ObsState> = _state.asStateFlow()

    private val _recordingStopped = MutableSharedFlow<RecordingStoppedEvent>(extraBufferCapacity = 4)
    val recordingStopped: SharedFlow<RecordingStoppedEvent> = _recordingStopped.asSharedFlow()

    private var controller: OBSRemoteController? = null
    private var pollingJob: Job? = null

    fun connect(host: String, port: Int, password: String) {
        disconnect()

        try {
            controller = OBSRemoteController.builder()
                .host(host)
                .port(port)
                .password(password)
                .connectionTimeout(5)
                .autoConnect(false)
                .lifecycle()
                .onReady { onReady() }
                .onDisconnect { onDisconnect() }
                .onControllerError { onDisconnect() }
                .onCommunicatorError { onDisconnect() }
                .and()
                .registerEventListener(RecordStateChangedEvent::class.java) { onRecordStateChanged(it) }
                .build()

            controller?.connect()
        } catch (_: Exception) {
            _state.value = ObsState.Disconnected
        }
    }

    fun disconnect() {
        pollingJob?.cancel()
        pollingJob = null
        try {
            controller?.disconnect()
        } catch (_: Exception) {
        }
        controller = null
        _state.value = ObsState.Disconnected
    }

    private fun onReady() {
        checkInitialRecordingState()
    }

    private fun onDisconnect() {
        pollingJob?.cancel()
        pollingJob = null
        _state.value = ObsState.Disconnected
    }

    private fun checkInitialRecordingState() {
        val ctrl = controller ?: return
        try {
            ctrl.sendRequest(
                GetRecordStatusRequest.builder().build()
            ) { response: GetRecordStatusResponse ->
                if (response.outputActive == true) {
                    val durationMs = response.outputDuration?.toLong() ?: 0L
                    _state.value = ObsState.Recording(durationMs.milliseconds)
                    startPolling()
                } else {
                    _state.value = ObsState.Idle
                }
            }
        } catch (_: Exception) {
            _state.value = ObsState.Idle
        }
    }

    private fun onRecordStateChanged(event: RecordStateChangedEvent) {
        when (event.outputState) {
            "OBS_WEBSOCKET_OUTPUT_STARTED" -> {
                _state.value = ObsState.Recording(Duration.ZERO)
                startPolling()
            }

            "OBS_WEBSOCKET_OUTPUT_STOPPED" -> {
                pollingJob?.cancel()
                pollingJob = null
                _state.value = ObsState.Idle
                _recordingStopped.tryEmit(RecordingStoppedEvent(event.outputPath))
            }

            "OBS_WEBSOCKET_OUTPUT_STARTING",
            "OBS_WEBSOCKET_OUTPUT_STOPPING" -> {}
        }
    }

    private fun startPolling() {
        pollingJob?.cancel()
        pollingJob = scope.launch {
            while (isActive) {
                delay(500)
                pollElapsed()
            }
        }
    }

    private fun pollElapsed() {
        val ctrl = controller ?: return
        try {
            ctrl.sendRequest(
                GetRecordStatusRequest.builder().build()
            ) { response: GetRecordStatusResponse ->
                if (response.outputActive == true) {
                    val durationMs = response.outputDuration?.toLong() ?: 0L
                    _state.value = ObsState.Recording(durationMs.milliseconds)
                }
            }
        } catch (_: Exception) {
        }
    }
}
