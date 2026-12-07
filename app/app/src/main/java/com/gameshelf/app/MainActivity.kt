
package com.gameshelf.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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

private val Purple = Color(0xFF9B5CFF)
private val Bg = Color(0xFF090910)
private val Panel = Color(0xFF171522)
private val Muted = Color(0xFFAAA6BB)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GameShelfApp() }
    }
}

@Composable
fun GameShelfApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val storage = remember { GameStorage(context) }

    var selectedTab by remember { mutableIntStateOf(0) }
    var themeIndex by remember {
        mutableIntStateOf(
            context.getSharedPreferences("gameshelf_settings", 0)
                .getInt("theme", 0)
        )
    }

    val accents = listOf(
        Color(0xFF9B5CFF),
        Color(0xFF00C8FF),
        Color(0xFF00D69A),
        Color(0xFFFF8A32),
        Color(0xFFFF4D83),
        Color(0xFFE5C14B)
    )

    val accent = accents[themeIndex.coerceIn(accents.indices)]

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = accent,
            secondary = accent,
            background = Bg,
            surface = Panel
        )
    ) {
        Scaffold(
            containerColor = Bg,
            bottomBar = {
                NavigationBar(containerColor = Panel) {
                    val tabs = listOf(
                        Triple("Home", Icons.Default.Home, 0),
                        Triple("Library", Icons.Default.SportsEsports, 1),
                        Triple("Wishlist", Icons.Default.Favorite, 2),
                        Triple("Stats", Icons.Default.BarChart, 3),
                        Triple("Settings", Icons.Default.Settings, 4)
                    )

                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = selectedTab == tab.third,
                            onClick = { selectedTab = tab.third },
                            icon = {
                                Icon(tab.second, contentDescription = tab.first)
                            },
                            label = { Text(tab.first, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = accent,
                                selectedTextColor = accent,
                                indicatorColor = accent.copy(alpha = 0.15f)
                            )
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
                when (selectedTab) {
                    0 -> HomeScreen(storage, accent) { selectedTab = 1 }
                    1 -> LibraryScreen(storage, accent)
                    2 -> WishlistScreen(storage, accent)
                    3 -> StatsScreen(storage, accent)
                    4 -> SettingsScreen(themeIndex, accent) { newTheme ->
                        themeIndex = newTheme
                        context.getSharedPreferences("gameshelf_settings", 0)
                            .edit()
                            .putInt("theme", newTheme)
                            .apply()
                    }
                }
            }
        }
    }
}

@Composable
fun PageHeader(title: String, subtitle: String, accent: Color) {
    Column {
        Text(
            title,
            color = Color.White,
            fontSize = 27.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            subtitle.uppercase(),
            color = accent,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp
        )
    }
}

@Composable
fun SectionTitle(title: String, accent: Color) {
    Text(
        title,
        color = Color.White,
        fontSize = 17.sp,
        fontWeight = FontWeight.Bold
    )
}

@Composable
fun HomeScreen(storage: GameStorage, accent: Color, openLibrary: () -> Unit) {
    val games = remember { mutableStateListOf<Game>().apply { addAll(storage.getGames()) } }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        PageHeader("GameShelf", "YOUR GAMING UNIVERSE", accent)

        Spacer(Modifier.height(22.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF241A3A))
        ) {
            Column(Modifier.padding(22.dp)) {
                Text(
                    "WELCOME BACK, GAMER",
                    color = accent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    "Your next\nadventure awaits.",
                    color = Color.White,
                    fontSize = 29.sp,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 35.sp
                )
                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = openLibrary,
                    colors = ButtonDefaults.buttonColors(containerColor = accent)
                ) {
                    Text("Explore My Library", color = Color.White)
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.Default.ArrowForward, contentDescription = null)
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        SectionTitle("YOUR COLLECTION", accent)
        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OverviewCard("TOTAL GAMES", games.size.toString(), accent, Modifier.weight(1f))
            OverviewCard(
                "COMPLETED",
                games.count { it.status.equals("Completed", true) }.toString(),
                accent,
                Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(22.dp))
        SectionTitle("RECENTLY ADDED", accent)
        Spacer(Modifier.height(10.dp))

        if (games.isEmpty()) {
            EmptyState("Your library is empty", "Add your first game to get started.", accent)
        } else {
            games.takeLast(4).reversed().forEach {
                GameRow(it, accent)
            }
        }
    }
}

@Composable
fun OverviewCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Panel)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(value, color = accent, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(4.dp))
            Text(label, color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun GameRow(game: Game, accent: Color, trailing: @Composable (() -> Unit)? = null) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Panel)
    ) {
        Row(
            Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(45.dp)
                    .background(accent.copy(alpha = 0.15f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.SportsEsports, contentDescription = null, tint = accent)
            }

            Spacer(Modifier.width(12.dp))

            Column(Modifier.weight(1f)) {
                Text(game.title, color = Color.White, fontWeight = FontWeight.Bold)
                Text(
                    "${game.platform}  •  ${game.status}",
                    color = Muted,
                    fontSize = 11.sp
                )
            }

            trailing?.invoke()
        }
    }
}

@Composable
fun EmptyState(title: String, description: String, accent: Color) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 30.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Default.SportsEsports,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(42.dp)
        )
        Spacer(Modifier.height(12.dp))
        Text(title, color = Color.White, fontWeight = FontWeight.Bold)
        Text(description, color = Muted, fontSize = 12.sp)
    }
}

@Composable
fun LibraryScreen(storage: GameStorage, accent: Color) {
    val games = remember { mutableStateListOf<Game>().apply { addAll(storage.getGames()) } }
    var search by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("All") }
    var showAdd by remember { mutableStateOf(false) }

    val visibleGames = games.filter {
        val matchesSearch = it.title.contains(search, ignoreCase = true)
        val matchesFilter = filter == "All" ||
            it.status.equals(filter, ignoreCase = true)
        matchesSearch && matchesFilter
    }

    Column(Modifier.fillMaxSize().padding(20.dp)) {
        PageHeader("My Library", "MANAGE YOUR GAMES", accent)
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search your games...") },
            leadingIcon = { Icon(Icons.Default.Search, null) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp)
        )

        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            listOf("All", "Playing", "Completed", "Backlog").forEach { option ->
                FilterChip(
                    selected = filter == option,
                    onClick = { filter = option },
                    label = { Text(option, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = accent.copy(alpha = 0.2f),
                        selectedLabelColor = accent
                    )
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = { showAdd = true },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = accent)
        ) {
            Icon(Icons.Default.Add, null)
            Spacer(Modifier.width(7.dp))
            Text("Add a Game")
        }

        Spacer(Modifier.height(14.dp))
        Text("${visibleGames.size} games", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(8.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            items(visibleGames, key = { it.id }) { game ->
                GameRow(game, accent) {
                    IconButton(onClick = {
                        storage.deleteGame(game.id)
                        games.remove(game)
                    }) {
                        Icon(Icons.Default.Delete, null, tint = Color(0xFFFF5B68))
                    }
                }
            }
        }
    }

    if (showAdd) {
        AddGameDialog(accent, onDismiss = { showAdd = false }) { title, platform, status ->
            val game = Game(title = title, platform = platform, status = status)
            storage.addGame(game)
            games.add(game)
            showAdd = false
        }
    }
}

@Composable
fun AddGameDialog(
    accent: Color,
    onDismiss: () -> Unit,
    onAdd: (String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var platform by remember { mutableStateOf("Android") }
    var status by remember { mutableStateOf("Playing") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Game") },
        text = {
            Column {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Game name") },
                    singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = platform,
                    onValueChange = { platform = it },
                    label = { Text("Platform") },
                    singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                Text("Game status", color = Muted, fontSize = 12.sp)
                Spacer(Modifier.height(5.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("Playing", "Completed", "Backlog").forEach {
                        FilterChip(
                            selected = status == it,
                            onClick = { status = it },
                            label = { Text(it, fontSize = 10.sp) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (title.isNotBlank()) {
                        onAdd(
                            title.trim(),
                            platform.trim().ifBlank { "Android" },
                            status
                        )
                    }
                }
            ) { Text("Add", color = accent) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun WishlistScreen(storage: GameStorage, accent: Color) {
    val games = remember {
        mutableStateListOf<Game>().apply {
            addAll(storage.getGames().filter { it.status.equals("Wishlist", true) })
        }
    }
    var showAdd by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().padding(20.dp)) {
        PageHeader("Wishlist", "YOUR NEXT ADVENTURES", accent)
        Spacer(Modifier.height(18.dp))

        Button(
            onClick = { showAdd = true },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = accent)
        ) {
            Icon(Icons.Default.Add, null)
            Spacer(Modifier.width(6.dp))
            Text("Add to Wishlist")
        }

        Spacer(Modifier.height(18.dp))

        if (games.isEmpty()) {
            EmptyState("Nothing on your wishlist yet", "Save games you want to play later.", accent)
        } else {
            LazyColumn {
                items(games, key = { it.id }) { game ->
                    GameRow(game, accent) {
                        IconButton(onClick = {
                            storage.deleteGame(game.id)
                            games.remove(game)
                        }) {
                            Icon(Icons.Default.Delete, null, tint = Color(0xFFFF5B68))
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        AddGameDialog(accent, onDismiss = { showAdd = false }) { title, platform, _ ->
            val game = Game(title = title, platform = platform, status = "Wishlist")
            storage.addGame(game)
            games.add(game)
            showAdd = false
        }
    }
}

@Composable
fun StatsScreen(storage: GameStorage, accent: Color) {
    val games = remember { storage.getGames() }
    val completed = games.count { it.status.equals("Completed", true) }
    val playing = games.count { it.status.equals("Playing", true) }
    val backlog = games.count { it.status.equals("Backlog", true) }
    val wishlist = games.count { it.status.equals("Wishlist", true) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        PageHeader("Your Stats", "YOUR GAMING JOURNEY", accent)
        Spacer(Modifier.height(22.dp))

        OverviewCard("TOTAL GAMES", games.size.toString(), accent, Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        OverviewCard("PLAYING NOW", playing.toString(), accent, Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        OverviewCard("COMPLETED", completed.toString(), accent, Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        OverviewCard("BACKLOG", backlog.toString(), accent, Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        OverviewCard("WISHLIST", wishlist.toString(), accent, Modifier.fillMaxWidth())

        Spacer(Modifier.height(22.dp))
        Text(
            "Playtime tracking will be added in a later stage. These stats currently use your saved game statuses.",
            color = Muted,
            fontSize = 12.sp
        )
    }
}

@Composable
fun SettingsScreen(
    themeIndex: Int,
    accent: Color,
    onThemeChange: (Int) -> Unit
) {
    val themeNames = listOf(
        "Neon Purple",
        "Cyber Blue",
        "Matrix Green",
        "Sunset Orange",
        "Pulse Pink",
        "Gold Edition"
    )
    val colors = listOf(
        Color(0xFF9B5CFF),
        Color(0xFF00C8FF),
        Color(0xFF00D69A),
        Color(0xFFFF8A32),
        Color(0xFFFF4D83),
        Color(0xFFE5C14B)
    )

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        PageHeader("Settings", "MAKE IT YOURS", accent)
        Spacer(Modifier.height(22.dp))

        Text("ACCENT THEMES", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))

        themeNames.forEachIndexed { index, name ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 9.dp)
                    .clickable { onThemeChange(index) },
                colors = CardDefaults.cardColors(
                    containerColor = if (themeIndex == index) accent.copy(alpha = 0.16f) else Panel
                ),
                shape = RoundedCornerShape(15.dp)
            ) {
                Row(
                    Modifier.padding(15.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(25.dp)
                            .background(colors[index], RoundedCornerShape(50))
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(name, color = Color.White, modifier = Modifier.weight(1f))
                    if (themeIndex == index) {
                        Icon(Icons.Default.CheckCircle, null, tint = accent)
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        Text("APP INFORMATION", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = Panel),
            shape = RoundedCornerShape(15.dp)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("GameShelf", color = Color.White, fontWeight = FontWeight.Bold)
                Text("Version 0.1.0", color = Muted, fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Your personal gaming library. Your data is stored locally on this device.",
                    color = Muted,
                    fontSize = 12.sp
                )
            }
        }
    }
}
