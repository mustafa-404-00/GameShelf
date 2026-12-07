
package com.gameshelf.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF090910)
private val Panel = Color(0xFF171522)
private val Purple = Color(0xFF9B5CFF)
private val Muted = Color(0xFFAAA6BB)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GameShelfApp()
        }
    }
}

@Composable
fun GameShelfApp() {
    var selected by remember { mutableStateOf(0) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val storage = remember { GameStorage(context) }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Purple,
            background = Bg,
            surface = Panel
        )
    ) {
        Scaffold(
            containerColor = Bg,
            bottomBar = {
                NavigationBar(
                    containerColor = Panel
                ) {
                    val items = listOf(
                        "Home" to Icons.Default.Home,
                        "Library" to Icons.Default.SportsEsports,
                        "Wishlist" to Icons.Default.Favorite,
                        "Stats" to Icons.Default.BarChart,
                        "Settings" to Icons.Default.Settings
                    )

                    items.forEachIndexed { index, item ->
                        NavigationBarItem(
                            selected = selected == index,
                            onClick = { selected = index },
                            icon = {
                                Icon(
                                    item.second,
                                    contentDescription = item.first
                                )
                            },
                            label = { Text(item.first) }
                        )
                    }
                }
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                when (selected) {
                    0 -> HomeScreen(storage)
                    1 -> LibraryScreen(storage)
                    2 -> WishlistScreen()
                    3 -> StatsScreen(storage)
                    4 -> SettingsScreen()
                }
            }
        }
    }
}

@Composable
fun PageTitle(title: String, subtitle: String) {
    Column {
        Text(
            text = title,
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = subtitle,
            color = Muted,
            fontSize = 12.sp
        )
    }
}

@Composable
fun HomeScreen(storage: GameStorage) {
    val games = remember {
        mutableStateListOf<Game>().apply {
            addAll(storage.getGames())
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        PageTitle("GameShelf", "YOUR GAMING WORLD")

        Spacer(Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF30204F)
            )
        ) {
            Column(Modifier.padding(22.dp)) {
                Text(
                    "LEVEL UP YOUR GAMING LIFE",
                    color = Color(0xFFD9C2FF),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    "Your games.\nYour journey.",
                    color = Color.White,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Keep track of every adventure.",
                    color = Muted
                )
            }
        }

        Spacer(Modifier.height(22.dp))

        Text(
            "YOUR COLLECTION",
            color = Muted,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("GAMES", games.size.toString(), Modifier.weight(1f))
            StatCard(
                "COMPLETED",
                games.count { it.status == "Completed" }.toString(),
                Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(22.dp))

        Text(
            "RECENT GAMES",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp
        )

        Spacer(Modifier.height(12.dp))

        if (games.isEmpty()) {
            Text(
                "Your gaming journey starts here.",
                color = Muted
            )
        } else {
            games.takeLast(3).reversed().forEach { game ->
                GameCard(game)
            }
        }
    }
}

@Composable
fun StatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Panel
        )
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                value,
                color = Purple,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                label,
                color = Muted,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
fun GameCard(game: Game) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp),
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(
            containerColor = Panel
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.SportsEsports,
                contentDescription = null,
                tint = Purple,
                modifier = Modifier.size(32.dp)
            )

            Spacer(Modifier.width(14.dp))

            Column {
                Text(
                    game.title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "${game.platform} • ${game.status}",
                    color = Muted,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
fun LibraryScreen(storage: GameStorage) {
    val games = remember {
        mutableStateListOf<Game>().apply {
            addAll(storage.getGames())
        }
    }

    var showDialog by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var platform by remember { mutableStateOf("Android") }
    var status by remember { mutableStateOf("Playing") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        PageTitle("My Library", "YOUR GAME COLLECTION")

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = { showDialog = true },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Purple
            )
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Add New Game")
        }

        Spacer(Modifier.height(20.dp))

        Text(
            "${games.size} games in your collection",
            color = Muted
        )

        Spacer(Modifier.height(12.dp))

        if (games.isEmpty()) {
            Text(
                "Your library is empty. Add your first game!",
                color = Muted,
                modifier = Modifier.padding(vertical = 25.dp)
            )
        }

        games.forEach { game ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Panel
                )
            ) {
                Row(
                    modifier = Modifier.padding(15.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            game.title,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "${game.platform} • ${game.status}",
                            color = Muted,
                            fontSize = 12.sp
                        )
                    }

                    IconButton(
                        onClick = {
                            storage.deleteGame(game.id)
                            games.remove(game)
                        }
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = Color.Red
                        )
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Add New Game") },
            text = {
                Column {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Game Name") },
                        singleLine = true
                    )

                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = platform,
                        onValueChange = { platform = it },
                        label = { Text("Platform") },
                        singleLine = true
                    )

                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = status,
                        onValueChange = { status = it },
                        label = { Text("Status: Playing / Completed / Backlog") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (title.isNotBlank()) {
                            val game = Game(
                                title = title.trim(),
                                platform = platform.trim().ifBlank { "Android" },
                                status = status.trim().ifBlank { "Playing" }
                            )

                            storage.addGame(game)
                            games.add(game)

                            title = ""
                            platform = "Android"
                            status = "Playing"
                            showDialog = false
                        }
                    }
                ) {
                    Text("Add")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDialog = false }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun WishlistScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        PageTitle("Wishlist", "GAMES YOU WANT TO PLAY")

        Spacer(Modifier.height(25.dp))

        Icon(
            Icons.Default.FavoriteBorder,
            contentDescription = null,
            tint = Purple,
            modifier = Modifier.size(55.dp)
        )

        Spacer(Modifier.height(15.dp))

        Text(
            "Your wishlist is waiting.",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            "Save the games you want to play next.",
            color = Muted
        )
    }
}

@Composable
fun StatsScreen(storage: GameStorage) {
    val games = remember {
        storage.getGames()
    }

    val totalMinutes = games.sumOf { it.playtimeMinutes }
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        PageTitle("Gaming Stats", "YOUR GAMING OVERVIEW")

        Spacer(Modifier.height(22.dp))

        StatCard(
            "TOTAL GAMES",
            games.size.toString(),
            Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        StatCard(
            "COMPLETED GAMES",
            games.count { it.status == "Completed" }.toString(),
            Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        StatCard(
            "RECORDED PLAYTIME",
            "${hours}h ${minutes}m",
            Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(20.dp))

        Text(
            "More gaming statistics will appear here as your collection grows.",
            color = Muted
        )
    }
}

@Composable
fun SettingsScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        PageTitle("Settings", "MAKE GAMESHELF YOURS")

        Spacer(Modifier.height(22.dp))

        SettingItem("Appearance", "Customize app colors and themes")
        SettingItem("Language", "English / العربية")
        SettingItem("Data & Backup", "Manage your local game data")
        SettingItem("Notifications", "Gaming reminders and updates")
        SettingItem("About GameShelf", "Version 0.1.0")
    }
}

@Composable
fun SettingItem(title: String, subtitle: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Panel
        )
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                title,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                subtitle,
                color = Muted,
                fontSize = 12.sp
            )
        }
    }
}
