
package com.gameshelf.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun GameEditor(
    accent: androidx.compose.ui.graphics.Color,
    initialGame: Game? = null,
    onDismiss: () -> Unit,
    onSave: (Game) -> Unit
) {
    var title by remember { mutableStateOf(initialGame?.title ?: "") }
    var platform by remember {
        mutableStateOf(initialGame?.platform ?: "Android")
    }
    var status by remember {
        mutableStateOf(initialGame?.status ?: "Playing")
    }
    var packageName by remember {
        mutableStateOf(initialGame?.packageName ?: "")
    }

    val platforms = listOf(
        "Android",
        "PC",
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

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(22.dp),
        title = {
            Text(if (initialGame == null) "Add Game" else "Edit Game")
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Game name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Platform", style = MaterialTheme.typography.labelMedium)

                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    platforms.forEach { option ->
                        FilterChip(
                            selected = platform == option,
                            onClick = { platform = option },
                            label = { Text(option) }
                        )
                    }
                }

                Text("Game status", style = MaterialTheme.typography.labelMedium)

                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    statuses.forEach { option ->
                        FilterChip(
                            selected = status == option,
                            onClick = { status = option },
                            label = { Text(option) }
                        )
                    }
                }

                OutlinedTextField(
                    value = packageName,
                    onValueChange = { packageName = it },
                    label = { Text("Android package name (optional)") },
                    placeholder = { Text("com.example.game") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank(),
                onClick = {
                    val game = if (initialGame == null) {
                        Game(
                            title = title.trim(),
                            platform = platform,
                            status = status,
                            packageName = packageName.trim()
                        )
                    } else {
                        initialGame.copy(
                            title = title.trim(),
                            platform = platform,
                            status = status,
                            packageName = packageName.trim()
                        )
                    }

                    onSave(game)
                }
            ) {
                Text("Save", color = accent)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Icon(Icons.Default.Close, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Cancel")
            }
        }
    )
}
