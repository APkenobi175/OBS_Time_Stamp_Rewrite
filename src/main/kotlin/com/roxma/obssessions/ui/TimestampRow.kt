package com.roxma.obssessions.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import com.roxma.obssessions.model.Timestamp
import com.roxma.obssessions.model.toHhMmSs

@Composable
fun TimestampRow(
    timestamp: Timestamp,
    onEditComment: ((String) -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
) {
    var editing by remember { mutableStateOf(false) }
    var editText by remember(timestamp.comment) { mutableStateOf(timestamp.comment) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .background(BgCard, RoundedCornerShape(4.dp))
            .border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = timestamp.elapsed.toHhMmSs(),
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = Accent,
            modifier = Modifier.width(80.dp),
        )

        if (editing && onEditComment != null) {
            TextField(
                value = editText,
                onValueChange = { editText = it },
                modifier = Modifier
                    .weight(1f)
                    .onKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown) {
                            when (event.key) {
                                Key.Enter, Key.Escape -> {
                                    onEditComment(editText.trim())
                                    editing = false
                                    true
                                }
                                else -> false
                            }
                        } else false
                    },
                singleLine = true,
                colors = TextFieldDefaults.textFieldColors(backgroundColor = Color.White),
                textStyle = LocalTextStyle.current.copy(fontSize = 13.sp),
            )
        } else {
            Text(
                text = timestamp.comment.ifBlank { "(no comment)" },
                fontSize = 13.sp,
                color = if (timestamp.comment.isBlank()) Muted else Color(0xFF333333),
                modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
            )
        }

        if (onEditComment != null) {
            Button(
                onClick = {
                    if (editing) {
                        onEditComment(editText.trim())
                        editing = false
                    } else {
                        editing = true
                    }
                },
                colors = ButtonDefaults.buttonColors(backgroundColor = Accent),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                modifier = Modifier.height(28.dp),
            ) {
                Text(if (editing) "Save" else "Edit", fontSize = 11.sp, color = Color.White)
            }
        }

        if (onDelete != null) {
            Spacer(Modifier.width(4.dp))
            Button(
                onClick = onDelete,
                colors = ButtonDefaults.buttonColors(backgroundColor = Danger),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                modifier = Modifier.height(28.dp),
            ) {
                Text("X", fontSize = 11.sp, color = Color.White)
            }
        }
    }
}
