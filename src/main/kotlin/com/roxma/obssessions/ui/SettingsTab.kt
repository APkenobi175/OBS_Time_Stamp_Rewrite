package com.roxma.obssessions.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roxma.obssessions.app.AppState
import com.roxma.obssessions.store.AppConfig
import javax.swing.JFileChooser

@Composable
fun SettingsTab(appState: AppState) {
    val config = appState.config
    var host by remember(config) { mutableStateOf(config.host) }
    var port by remember(config) { mutableStateOf(config.port.toString()) }
    var password by remember(config) { mutableStateOf(config.password) }
    var saveDir by remember(config) { mutableStateOf(config.saveDir) }
    var silentClose by remember(config) { mutableStateOf(config.silentClose) }
    var saved by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgColor)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SettingsField("OBS Host", host) { host = it }
        SettingsField("OBS Port", port) { port = it }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Password", fontSize = 12.sp, modifier = Modifier.width(100.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                modifier = Modifier.width(240.dp),
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                textStyle = LocalTextStyle.current.copy(fontSize = 13.sp),
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Save Folder", fontSize = 12.sp, modifier = Modifier.width(100.dp))
            OutlinedTextField(
                value = saveDir,
                onValueChange = { saveDir = it },
                modifier = Modifier.width(180.dp),
                singleLine = true,
                textStyle = LocalTextStyle.current.copy(fontSize = 13.sp),
            )
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = {
                    val chooser = JFileChooser(saveDir)
                    chooser.fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
                    if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
                        saveDir = chooser.selectedFile.absolutePath
                    }
                },
                colors = ButtonDefaults.buttonColors(backgroundColor = Muted),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            ) {
                Text("Browse", fontSize = 11.sp, color = Color.White)
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = silentClose, onCheckedChange = { silentClose = it })
            Text("X button saves & quits without prompt", fontSize = 12.sp)
        }

        Spacer(Modifier.height(4.dp))

        var capturingHotkey by remember { mutableStateOf(false) }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    capturingHotkey = true
                    appState.startHotkeyCapture { capturingHotkey = false }
                },
                colors = ButtonDefaults.buttonColors(backgroundColor = Muted),
                shape = RoundedCornerShape(4.dp),
            ) {
                Text(
                    if (capturingHotkey) "Press any key..." else "Change Hotkey",
                    fontSize = 13.sp,
                    color = Color.White,
                )
            }

            Button(
                onClick = {
                    val newConfig = AppConfig(
                        host = host.trim().ifBlank { "localhost" },
                        port = port.trim().toIntOrNull() ?: 4455,
                        password = password,
                        hotkey = config.hotkey,
                        saveDir = saveDir.trim(),
                        geometry = config.geometry,
                        silentClose = silentClose,
                    )
                    appState.saveConfig(newConfig)
                    saved = true
                },
                colors = ButtonDefaults.buttonColors(backgroundColor = Success),
                shape = RoundedCornerShape(4.dp),
            ) {
                Text("Save Settings", fontSize = 13.sp, color = Color.White)
            }
        }

        if (saved) {
            Text("Settings saved.", fontSize = 12.sp, color = Success)
            LaunchedEffect(Unit) {
                kotlinx.coroutines.delay(2000)
                saved = false
            }
        }
    }
}

@Composable
private fun SettingsField(label: String, value: String, onValueChange: (String) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontSize = 12.sp, modifier = Modifier.width(100.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.width(240.dp),
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(fontSize = 13.sp),
        )
    }
}
