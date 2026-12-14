package com.gameshelf.app.feature.library

import com.gameshelf.app.core.model.Game
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

@Composable
fun GameEditor(
    accent: Color,
    initialGame: Game? = null,
    onDismiss: () -> Unit,
    onSave: (Game) -> Unit
) {
    var title by remember(initialGame) {
        mutableStateOf(initialGame?.title ?: "")
    }

    var platform by remember(initialGame) {
        mutableStateOf(initialGame?.platform ?: "Android")
    }

    var status by remember(initialGame) {
        mutableStateOf(initialGame?.status ?: "Playing")
    }

    var packageName by remember(initialGame) {
        mutableStateOf(initialGame?.packageName ?: "")
    }

    var playtime by remember(initialGame) {
        mutableStateOf(
            initialGame?.playtimeMinutes?.toString() ?: "0"
        )
    }

    var error by remember {
        mutableStateOf(false)
    }

    val platforms = listOf(
        "Android",
        "iOS",
        "PC",
        "Steam",
        "PlayStation",
        "Xbox",
        "Nintendo Switch",
        "Other"
    )

    val statuses = listOf(
        "Playing",
        "Completed",
        "Backlog",
        "Wishlist",
        "On Hold"
    )

    Dialog(onDismissRequest = onDismiss) {

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF171321)
            )
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 650.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {

                Text(
                    text = if (initialGame == null) {
                        "Add New Game"
                    } else {
                        "Edit Game"
                    },
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                )

                Spacer(Modifier.height(18.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        error = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Game Title") },
                    singleLine = true,
                    isError = error,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accent,
                        cursorColor = accent,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedLabelColor = accent,
                        unfocusedLabelColor = Color.Gray
                    )
                )

                if (error) {
                    Text(
                        "Please enter a game title",
                        color = Color(0xFFFF647C),
                        fontSize = 12.sp
                    )
                }

                Spacer(Modifier.height(18.dp))

                Text(
                    "Platform",
                    color = Color.White,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                )

                Spacer(Modifier.height(8.dp))

                platforms.chunked(2).forEach { group ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        group.forEach { item ->
                            FilterChip(
                                selected = platform == item,
                                onClick = { platform = item },
                                label = { Text(item, fontSize = 11.sp) },
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = accent.copy(alpha = 0.2f),
                                    selectedLabelColor = accent
                                )
                            )
                        }

                        if (group.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    "Game Status",
                    color = Color.White,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                )

                Spacer(Modifier.height(8.dp))

                statuses.chunked(2).forEach { group ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        group.forEach { item ->
                            FilterChip(
                                selected = status == item,
                                onClick = { status = item },
                                label = { Text(item, fontSize = 11.sp) },
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = accent.copy(alpha = 0.2f),
                                    selectedLabelColor = accent
                                )
                            )
                        }

                        if (group.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                OutlinedTextField(
                    value = packageName,
                    onValueChange = { packageName = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Android Package Name (Optional)") },
                    placeholder = {
                        Text("com.example.game")
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accent,
                        cursorColor = accent,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedLabelColor = accent,
                        unfocusedLabelColor = Color.Gray
                    )
                )

                Spacer(Modifier.height(14.dp))

                OutlinedTextField(
                    value = playtime,
                    onValueChange = {
                        if (it.isEmpty() || it.all { char -> char.isDigit() }) {
                            playtime = it
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Total Playtime (Minutes)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accent,
                        cursorColor = accent,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedLabelColor = accent,
                        unfocusedLabelColor = Color.Gray
                    )
                )

                Spacer(Modifier.height(22.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {

                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel")
                    }

                    Button(
                        onClick = {
                            if (title.isBlank()) {
                                error = true
                            } else {
                                val old = initialGame

                                val game = Game(
                                    id = old?.id ?: java.util.UUID.randomUUID().toString(),
                                    title = title.trim(),
                                    platform = platform,
                                    status = status,
                                    playtimeMinutes = playtime.toIntOrNull()?.coerceAtLeast(0) ?: 0,
                                    packageName = packageName.trim(),
                                    addedAt = old?.addedAt ?: System.currentTimeMillis(),
                                    lastPlayedAt = old?.lastPlayedAt ?: 0L
                                )

                                onSave(game)
                            }
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accent
                        )
                    ) {
                        Text(
                            if (initialGame == null) "Add Game" else "Save Changes"
                        )
                    }
                }
            }
        }
    }
}
