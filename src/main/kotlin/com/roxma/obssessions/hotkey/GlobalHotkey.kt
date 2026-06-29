package com.roxma.obssessions.hotkey

import com.github.kwhat.jnativehook.GlobalScreen
import com.github.kwhat.jnativehook.NativeHookException
import com.github.kwhat.jnativehook.keyboard.NativeKeyEvent
import com.github.kwhat.jnativehook.keyboard.NativeKeyListener
import java.util.logging.Level
import java.util.logging.Logger

class GlobalHotkey(
    private val onHotkeyPressed: () -> Unit,
) : NativeKeyListener {

    var targetKey: String = "f12"
        set(value) {
            field = value.lowercase()
        }

    var capturing: Boolean = false
    var onKeyCaptured: ((String) -> Unit)? = null

    fun register() {
        Logger.getLogger(GlobalScreen::class.java.`package`.name).level = Level.OFF

        try {
            GlobalScreen.registerNativeHook()
        } catch (_: NativeHookException) {
        }
        GlobalScreen.addNativeKeyListener(this)
    }

    fun unregister() {
        GlobalScreen.removeNativeKeyListener(this)
        try {
            GlobalScreen.unregisterNativeHook()
        } catch (_: Exception) {
        }
    }

    override fun nativeKeyPressed(event: NativeKeyEvent) {
        val keyName = NativeKeyEvent.getKeyText(event.keyCode).lowercase()

        if (capturing) {
            capturing = false
            onKeyCaptured?.invoke(keyName)
            return
        }

        if (keyName == targetKey) {
            onHotkeyPressed()
        }
    }

    override fun nativeKeyReleased(event: NativeKeyEvent) {}
    override fun nativeKeyTyped(event: NativeKeyEvent) {}
}
