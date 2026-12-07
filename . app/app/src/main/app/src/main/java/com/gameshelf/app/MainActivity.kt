package com.gameshelf.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF090910)
private val Surface = Color(0xFF171522)
private val Purple = Color(0xFF9B5CFF)
private val Muted = Color(0xFFAAA6BB)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GameShelfApp() }
    }
}

@Composable
fun GameShelfApp() {
    var selected by remember { mutableIntStateOf(0) }

    val items = listOf(
        "Home" to Icons.Default.Home,
        "Library" to Icons.Default.SportsEsports,
        "Wishlist" to Icons.Default.Favorite,
        "Stats" to Icons.Default.BarChart,
        "Settings" to Icons.Default.Settings
    )

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Purple,
            background = Bg,
            surface = Surface
        )
    ) {
        Scaffold(
            containerColor = Bg,
            bottomBar = {
                NavigationBar(
                    containerColor = Surface
                ) {
                    items.forEachIndexed { index, item ->
                        NavigationBarItem(
                            selected = selected == index,
                            onClick = { selected = index },
                            icon = {
                                Icon(item.second, contentDescription = item.first)
                            },
                            label = {
                                Text(item.first, fontSize = 10.sp)
                            }
                        )
                    }
                }
            }
        ) { padding ->
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                when (selected) {
                    0 -> HomeScreen()
                    1 -> LibraryScreen()
                    2 -> WishlistScreen()
                    3 -> StatsScreen()
                    4 -> SettingsScreen()
                }
            }
        }
    }
}

@Composable
fun PageTitle(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(title, color = Color.White,
            fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Muted, fontSize = 13.sp)
    }
}

@Composable
fun HomeScreen() {
    Column(
        Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        PageTitle("GameShelf", "YOUR GAMING WORLD")

        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF271442)
            )
        ) {
            Column(Modifier.padding(20.dp)) {
                Text("LEVEL UP YOUR COLLECTION",
                    color = Purple, fontSize = 11.sp,
                    fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Text("Your games.\nYour journey.",
                    color = Color.White, fontSize = 27.sp,
                    fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text("Every game has a story.",
                    color = Muted, fontSize = 13.sp)
            }
        }

        Text("YOUR OVERVIEW", color = Muted,
            fontSize = 12.sp, fontWeight = FontWeight.Bold)

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("GAMES", "00", Modifier.weight(1f))
            StatCard("PLAYTIME", "0h", Modifier.weight(1f))
            StatCard("COMPLETED", "00", Modifier.weight(1f))
        }

        Text("RECENT GAMES", color = Color.White,
            fontSize = 18.sp, fontWeight = FontWeight.Bold)

        GameCard("⚔️", "Elden Ring", "Action • RPG")
        GameCard("🪓", "God of War", "Action • Adventure")
        GameCard("🤠", "Red Dead Redemption 2", "Open World")
    }
}

@Composable
fun StatCard(title: String, value: String, modifier: Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = Surface
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(title, color = Muted, fontSize = 9.sp)
            Spacer(Modifier.height(8.dp))
            Text(value, color = Purple,
                fontSize = 21.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun GameCard(emoji: String, name: String, genre: String) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = Surface
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier.padding(15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(emoji, fontSize = 30.sp)
            Spacer(Modifier.width(15.dp))
            Column {
                Text(name, color = Color.White,
                    fontWeight = FontWeight.Bold)
                Text(genre, color = Muted, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun LibraryScreen() {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        PageTitle("My Library", "YOUR PERSONAL COLLECTION")
        GameCard("⚔️", "Elden Ring", "Action • RPG")
        GameCard("🪓", "God of War", "Action • Adventure")
        GameCard("🤠", "Red Dead Redemption 2", "Open World")
    }
}

@Composable
fun WishlistScreen() {
    Column(Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)) {
        PageTitle("Wishlist", "GAMES TO PLAY NEXT")
        Text("Your wishlist is waiting for its first game.",
            color = Muted)
    }
}

@Composable
fun StatsScreen() {
    Column(Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)) {
        PageTitle("Statistics", "YOUR GAMING JOURNEY")
        StatCard("TOTAL GAMES", "0", Modifier.fillMaxWidth())
        StatCard("TOTAL PLAYTIME", "0h", Modifier.fillMaxWidth())
        StatCard("COMPLETED GAMES", "0", Modifier.fillMaxWidth())
        Text("Automatic tracking will be configured in a later step.",
            color = Muted, fontSize = 12.sp)
    }
}

@Composable
fun SettingsScreen() {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        PageTitle("Settings", "MAKE IT YOURS")
        SettingItem("🎨", "Appearance", "Themes and colors")
        SettingItem("🏠", "Home Screen", "Customize your dashboard")
        SettingItem("🎮", "Game Tracking", "Usage access and tracking")
        SettingItem("🔔", "Notifications", "Manage alerts")
        SettingItem("🔒", "Privacy", "Your data and permissions")
        SettingItem("💾", "Backup", "Export and restore data")
        SettingItem("🌐", "Language", "App language")
        SettingItem("ℹ️", "About GameShelf", "Version 0.1.0")
    }
}

@Composable
fun SettingItem(icon: String, title: String, subtitle: String) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = Surface
        ),
        shape = RoundedCornerShape(15.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Text(icon, fontSize = 23.sp)
            Spacer(Modifier.width(13.dp))
            Column {
                Text(title, color = Color.White,
                    fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = Muted, fontSize = 11.sp)
            }
        }
    }
}
