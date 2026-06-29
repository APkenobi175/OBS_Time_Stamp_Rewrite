package com.roxma.obssessions.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roxma.obssessions.app.AppState
import com.roxma.obssessions.model.Timestamp
import java.nio.file.Path
import kotlin.io.path.nameWithoutExtension

@Composable
fun HistoryTab(appState: AppState) {
    var files by remember { mutableStateOf<List<Path>>(emptyList()) }
    var selectedIndex by remember { mutableStateOf(-1) }
    var selectedTimestamps by remember { mutableStateOf<List<Timestamp>>(emptyList()) }
    var selectedName by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        files = appState.listSessionFiles()
    }

    Column(modifier = Modifier.fillMaxSize().background(BgColor)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Past Recording Sessions", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Button(
                onClick = { files = appState.listSessionFiles() },
                colors = ButtonDefaults.buttonColors(backgroundColor = Muted),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            ) {
                Text("Refresh", fontSize = 11.sp, color = Color.White)
            }
        }

        Row(modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp)) {
            // Session list
            Column(modifier = Modifier.width(160.dp).fillMaxHeight()) {
                Text("Sessions", fontSize = 11.sp, color = Muted, modifier = Modifier.padding(bottom = 4.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(BgCard)
                ) {
                    if (files.isEmpty()) {
                        item {
                            Text(
                                "(no sessions found)",
                                fontSize = 11.sp,
                                color = Muted,
                                modifier = Modifier.padding(8.dp),
                            )
                        }
                    } else {
                        itemsIndexed(files) { index, file ->
                            val isSelected = index == selectedIndex
                            Text(
                                text = file.nameWithoutExtension,
                                fontSize = 11.sp,
                                color = if (isSelected) Color.White else Color.Black,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(if (isSelected) Accent else Color.Transparent)
                                    .clickable {
                                        selectedIndex = index
                                        try {
                                            selectedTimestamps = appState.loadSessionFile(file)
                                            selectedName = file.nameWithoutExtension
                                        } catch (_: Exception) {
                                            selectedTimestamps = emptyList()
                                            selectedName = "Error loading file"
                                        }
                                    }
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.width(6.dp))
            Divider(modifier = Modifier.width(1.dp).fillMaxHeight(), color = Color(0xFFD0D3D8))
            Spacer(Modifier.width(6.dp))

            // Detail view
            Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                Text(
                    text = if (selectedName.isNotBlank())
                        "$selectedName  ·  ${selectedTimestamps.size} timestamp(s)"
                    else
                        "Select a session to view",
                    fontSize = 12.sp,
                    color = Muted,
                    modifier = Modifier.padding(bottom = 4.dp),
                )

                if (selectedTimestamps.isEmpty() && selectedName.isNotBlank()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No timestamps in this session.", fontSize = 13.sp, color = Muted)
                    }
                } else {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(selectedTimestamps) { ts ->
                            TimestampRow(timestamp = ts)
                        }
                    }
                }
            }
        }
    }
}
