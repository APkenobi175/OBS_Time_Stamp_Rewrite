package com.roxma.obssessions.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roxma.obssessions.app.AppState
import com.roxma.obssessions.model.toHhMmSs
import kotlinx.coroutines.launch

@Composable
fun TimestampsTab(appState: AppState) {
    val timestamps = appState.session.timestamps
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier.fillMaxSize().background(BgColor).padding(horizontal = 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Current Session", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Button(
                onClick = {
                    if (timestamps.isNotEmpty()) {
                        val text = timestamps.joinToString("\n") { ts ->
                            ts.elapsed.toHhMmSs() + if (ts.comment.isNotBlank()) "  —  ${ts.comment}" else ""
                        }
                        scope.launch {
                            clipboard.setClipEntry(
                                androidx.compose.ui.platform.ClipEntry(
                                    java.awt.datatransfer.StringSelection(text)
                                )
                            )
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(backgroundColor = Muted),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            ) {
                Text("Copy To Clipboard", fontSize = 11.sp, color = Color.White)
            }
        }

        if (timestamps.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    "No timestamps yet — start recording and hit your hotkey.",
                    fontSize = 13.sp,
                    color = Muted,
                )
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                itemsIndexed(timestamps) { index, ts ->
                    TimestampRow(
                        timestamp = ts,
                        onEditComment = { newComment -> appState.editComment(index, newComment) },
                        onDelete = { appState.removeTimestamp(index) },
                    )
                }
            }
        }
    }
}
