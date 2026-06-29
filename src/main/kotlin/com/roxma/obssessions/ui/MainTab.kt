package com.roxma.obssessions.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roxma.obssessions.app.AppState
import com.roxma.obssessions.model.toHhMmSs
import com.roxma.obssessions.obs.ObsState

@Composable
fun MainTab(appState: AppState, onExit: () -> Unit) {
    val obsState = appState.obsState
    var comment by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgColor)
            .padding(horizontal = 16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Hotkey: ${appState.config.hotkey.uppercase()}",
                fontSize = 12.sp,
                color = Muted,
            )
            Text(
                text = "${appState.session.timestamps.size} marked",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier
                    .background(Accent, RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            )
        }

        Text(
            text = "OBS Sessions",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF333333),
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(vertical = 12.dp),
        )

        Text("Comment (optional)", fontSize = 11.sp, color = Muted)
        OutlinedTextField(
            value = comment,
            onValueChange = { comment = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
                .onKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown && event.key == Key.Enter) {
                        appState.markTimestamp(comment.trim())
                        comment = ""
                        true
                    } else false
                },
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(fontSize = 14.sp),
        )

        Button(
            onClick = {
                appState.markTimestamp(comment.trim())
                comment = ""
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(backgroundColor = Accent),
            shape = RoundedCornerShape(4.dp),
        ) {
            Text("Mark Funny Moment", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }

        Spacer(Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = { appState.saveAndReset() },
                modifier = Modifier.weight(1f).height(44.dp),
                colors = ButtonDefaults.buttonColors(backgroundColor = Muted),
                shape = RoundedCornerShape(4.dp),
            ) {
                Text("Save & Start Fresh", fontSize = 13.sp, color = Color.White)
            }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = {
                    appState.saveAndExit()
                    onExit()
                },
                modifier = Modifier.weight(1f).height(44.dp),
                colors = ButtonDefaults.buttonColors(backgroundColor = Success),
                shape = RoundedCornerShape(4.dp),
            ) {
                Text("Save & Exit", fontSize = 13.sp, color = Color.White)
            }
        }

        Spacer(Modifier.weight(1f))

        Surface(
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
            color = BgStatus,
            shape = RoundedCornerShape(2.dp),
            elevation = 1.dp,
        ) {
            val statusText = when (obsState) {
                is ObsState.Recording -> "● Recording  ${obsState.elapsed.toHhMmSs()}"
                is ObsState.Idle -> "Not recording"
                is ObsState.Disconnected -> appState.statusMessage
            }
            Text(
                text = statusText,
                fontSize = 11.sp,
                color = Color(0xFF555555),
                modifier = Modifier.padding(8.dp).fillMaxWidth(),
            )
        }
    }
}
