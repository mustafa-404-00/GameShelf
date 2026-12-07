
package com.gameshelf.app

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import java.io.File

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

    val context = androidx.compose.ui.platform.LocalContext.current
    val storage = remember { GameStorage(context) }
    val usageTracker = remember { UsageTracker(context) }

    var games by remember {
        mutableStateOf(storage.getGames())
    }

    var selectedPage by remember {
        mutableStateOf("Home")
    }

    var editingGame by remember {
        mutableStateOf<Game?>(null)
    }

    var showEditor by remember {
        mutableStateOf(false)
    }

    var selectedThemeId by remember {
        mutableStateOf(ThemeManager.getSavedTheme(context).id)
    }

    var settings by remember {
        mutableStateOf(SettingsManager.getSettings(context))
    }

    val theme = ThemeManager.getTheme(selectedThemeId)

    val background = theme.background
    val surface = theme.surface
    val accent = theme.primary
    val textColor = theme.text

    fun refreshGames() {
        games = storage.getGames()
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->

        if (uri != null) {
            try {
                val backup = BackupManager.createBackup(context)

                if (backup != null) {
                    context.contentResolver.openOutputStream(uri)?.use {
                        it.write(backup.readBytes())
                    }
                }
            } catch (_: Exception) {
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->

        if (uri != null) {
            try {
                val json = context.contentResolver
                    .openInputStream(uri)
                    ?.bufferedReader()
                    ?.use { it.readText() }

                if (!json.isNullOrBlank()) {
                    if (BackupManager.restoreFromJson(context, json)) {
                        refreshGames()
                    }
                }
            } catch (_: Exception) {
            }
        }
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = accent,
            secondary = theme.secondary,
            background = background,
            surface = surface,
            onPrimary = Color.White,
            onBackground = textColor,
            onSurface = textColor
        )
    ) {

        Scaffold(
            containerColor = background,
            bottomBar = {
                NavigationBar(
                    containerColor = surface,
                    contentColor = accent
                ) {
                    val pages = listOf(
                        Triple("Home", Icons.Default.Home, "Home"),
                        Triple("Library", Icons.Default.VideogameAsset, "Library"),
                        Triple("Wishlist", Icons.Default.Favorite, "Wishlist"),
                        Triple("Stats", Icons.Default.BarChart, "Stats"),
                        Triple("Settings", Icons.Default.Settings, "Settings")
                    )

                    pages.forEach { (title, icon, page) ->
                        NavigationBarItem(
                            selected = selectedPage == page,
                            onClick = { selectedPage = page },
                            icon = {
                                Icon(icon, contentDescription = title)
                            },
                            label = {
                                Text(title, fontSize = 10.sp)
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = accent,
                                selectedTextColor = accent,
                                indicatorColor = accent.copy(alpha = 0.15f),
                                unselectedIconColor = Color.Gray,
                                unselectedTextColor = Color.Gray
                            )
                        )
                    }
                }
            },
            floatingActionButton = {
                if (selectedPage == "Library") {
                    FloatingActionButton(
                        onClick = {
                            editingGame = null
                            showEditor = true
                        },
                        containerColor = accent,
                        contentColor = Color.White
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Add Game"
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

                when (selectedPage) {

                    "Home" -> HomeScreen(
                        games = games,
                        accent = accent,
                        surface = surface,
                        onOpenLibrary = {
                            selectedPage = "Library"
                        }
                    )

                    "Library" -> LibraryScreen(
                        games = games,
                        accent = accent,
                        surface = surface,
                        onEdit = { game ->
                            editingGame = game
                            showEditor = true
                        },
                        onDelete = { game ->
                            storage.deleteGame(game.id)
                            refreshGames()
                        }
                    )

                    "Wishlist" -> WishlistScreen(
                        games = games,
                        accent = accent,
                        surface = surface
                    )

                    "Stats" -> StatsScreen(
                        games = games,
                        accent = accent,
                        surface = surface
                    )

                    "Settings" -> SettingsScreen(
                        settings = settings,
                        themeId = selectedThemeId,
                        accent = accent,
                        surface = surface,
                        usageEnabled = usageTracker.hasUsageAccess(),
                        onThemeChange = { id ->
                            ThemeManager.saveTheme(context, id)
                            selectedThemeId = id
                            settings = SettingsManager.getSettings(context)
                        },
                        onLanguageChange = { code ->
                            LanguageManager.applyLanguage(context, code)
                            settings = SettingsManager.getSettings(context)
                        },
                        onSettingChange = { key, value ->
                            SettingsManager.updateSetting(
                                context,
                                key,
                                value
                            )
                            settings = SettingsManager.getSettings(context)
                        },
                        onUsageAccess = {
                            usageTracker.openUsageAccessSettings()
                        },
                        onSyncUsage = {
                            usageTracker.syncTodayPlaytime(storage)
                            refreshGames()
                        },
                        onExport = {
                            exportLauncher.launch("gameshelf_backup.json")
                        },
                        onImport = {
                            importLauncher.launch(arrayOf("application/json", "text/json"))
                        }
                    )
                }
            }
        }

        if (showEditor) {
            GameEditor(
                accent = accent,
                initialGame = editingGame,
                onDismiss = {
                    showEditor = false
                    editingGame = null
                },
                onSave = { game ->
                    if (editingGame == null) {
                        storage.addGame(game)
                    } else {
                        storage.updateGame(game)
                    }

                    refreshGames()
                    showEditor = false
                    editingGame = null
                }
            )
        }
    }
}

@Composable
fun PageTitle(
    title: String,
    subtitle: String,
    accent: Color
) {
    Column(
        modifier = Modifier.padding(bottom = 18.dp)
    ) {
        Text(
            title,
            color = Color.White,
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            subtitle,
            color = accent,
            fontSize = 13.sp
        )
    }
}

@Composable
fun HomeScreen(
    games: List<Game>,
    accent: Color,
    surface: Color,
    onOpenLibrary: () -> Unit
) {
    val stats = StatsManager.calculate(games)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp),
        contentPadding = PaddingValues(vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        item {
            PageTitle(
                "GameShelf",
                "Your personal gaming universe",
                accent
            )
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        surface,
                        RoundedCornerShape(22.dp)
                    )
                    .padding(20.dp)
            ) {
                Text(
                    "YOUR COLLECTION",
                    color = Color.Gray,
                    fontSize = 11.sp
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    "${stats.totalGames}",
                    color = accent,
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "Games in your library",
                    color = Color.White
                )

                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = onOpenLibrary,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent
                    )
                ) {
                    Text("Open Library")
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        Icons.Default.ArrowForward,
                        contentDescription = null
                    )
                }
            }
        }

        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryCard(
                    "Playing",
                    stats.playingGames.toString(),
                    accent,
                    surface,
                    Modifier.weight(1f)
                )

                SummaryCard(
                    "Completed",
                    stats.completedGames.toString(),
                    accent,
                    surface,
                    Modifier.weight(1f)
                )

                SummaryCard(
                    "Wishlist",
                    stats.wishlistGames.toString(),
                    accent,
                    surface,
                    Modifier.weight(1f)
                )
            }
        }

        item {
            Text(
                "Recently Added",
                color = Color.White,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )
        }

        if (games.isEmpty()) {
            item {
                EmptyMessage(
                    "Your library is empty",
                    "Add your first game to get started",
                    accent
                )
            }
        } else {
            items(
                games.sortedByDescending { it.addedAt }.take(5),
                key = { it.id }
            ) { game ->
                GameCard(
                    game = game,
                    accent = accent,
                    surface = surface
                )
            }
        }
    }
}

@Composable
fun SummaryCard(
    title: String,
    value: String,
    accent: Color,
    surface: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(surface, RoundedCornerShape(16.dp))
            .padding(13.dp)
    ) {
        Text(
            value,
            color = accent,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            title,
            color = Color.LightGray,
            fontSize = 11.sp
        )
    }
}

@Composable
fun LibraryScreen(
    games: List<Game>,
    accent: Color,
    surface: Color,
    onEdit: (Game) -> Unit,
    onDelete: (Game) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var selectedPlatform by remember { mutableStateOf("All") }

    val platforms = listOf(
        "All",
        "Android",
        "PC",
        "PlayStation",
        "Xbox",
        "Nintendo Switch",
        "Other"
    )

    val filtered = games.filter { game ->
        val matchesSearch = game.title.contains(
            search,
            ignoreCase = true
        )

        val matchesPlatform =
            selectedPlatform == "All" ||
            game.platform.equals(selectedPlatform, true)

        matchesSearch && matchesPlatform
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp)
    ) {

        Spacer(Modifier.height(20.dp))

        PageTitle(
            "My Library",
            "${games.size} games collected",
            accent
        )

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text("Search your games...")
            },
            leadingIcon = {
                Icon(Icons.Default.Search, null)
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = accent,
                cursorColor = accent,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            )
        )

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.horizontalScroll(
                rememberScrollState()
            ),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            platforms.forEach { platform ->
                FilterChip(
                    selected = selectedPlatform == platform,
                    onClick = {
                        selectedPlatform = platform
                    },
                    label = {
                        Text(platform)
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = accent.copy(alpha = 0.2f),
                        selectedLabelColor = accent
                    )
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                EmptyMessage(
                    "No games found",
                    "Try another search or add a game",
                    accent
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                items(filtered, key = { it.id }) { game ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.weight(1f)) {
                            GameCard(
                                game = game,
                                accent = accent,
                                surface = surface
                            )
                        }

                        IconButton(
                            onClick = { onEdit(game) }
                        ) {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = "Edit",
                                tint = accent
                            )
                        }

                        IconButton(
                            onClick = { onDelete(game) }
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Delete",
                                tint = Color(0xFFFF647C)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GameCard(
    game: Game,
    accent: Color,
    surface: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                surface,
                RoundedCornerShape(16.dp)
            )
            .padding(15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .size(48.dp)
                .background(
                    accent.copy(alpha = 0.15f),
                    RoundedCornerShape(12.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.SportsEsports,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(27.dp)
            )
        }

        Spacer(Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                game.title,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )

            Text(
                "${game.platform} • ${game.status}",
                color = Color.LightGray,
                fontSize = 12.sp
            )

            Text(
                StatsManager.formatPlaytime(game.playtimeMinutes),
                color = accent,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
fun WishlistScreen(
    games: List<Game>,
    accent: Color,
    surface: Color
) {
    val wishlist = games.filter {
        it.status.equals("Wishlist", true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(18.dp)
    ) {
        Spacer(Modifier.height(8.dp))

        PageTitle(
            "Wishlist",
            "Games you want to play",
            accent
        )

        if (wishlist.isEmpty()) {
            EmptyMessage(
                "Nothing here yet",
                "Games marked as Wishlist will appear here",
                accent
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(wishlist, key = { it.id }) { game ->
                    GameCard(game, accent, surface)
                }
            }
        }
    }
}

@Composable
fun StatsScreen(
    games: List<Game>,
    accent: Color,
    surface: Color
) {
    val stats = StatsManager.calculate(games)
    val report = GamingWrapped.generate(games)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        item {
            Spacer(Modifier.height(8.dp))

            PageTitle(
                "Gaming Stats",
                "Your gaming activity",
                accent
            )
        }

        item {
            SummaryCard(
                "Total Games",
                stats.totalGames.toString(),
                accent,
                surface,
                Modifier.fillMaxWidth()
            )
        }

        item {
            SummaryCard(
                "Total Playtime",
                StatsManager.formatPlaytime(
                    stats.totalPlaytimeMinutes
                ),
                accent,
                surface,
                Modifier.fillMaxWidth()
            )
        }

        item {
            SummaryCard(
                "Completion",
                "${StatsManager.getCompletionPercentage(stats)}%",
                accent,
                surface,
                Modifier.fillMaxWidth()
            )
        }

        item {
            Text(
                "Game Status",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            StatsLine("Playing", stats.playingGames, accent)
            StatsLine("Completed", stats.completedGames, accent)
            StatsLine("Backlog", stats.backlogGames, accent)
            StatsLine("Wishlist", stats.wishlistGames, accent)
            StatsLine("On Hold", stats.onHoldGames, accent)
        }

        item {
            Text(
                "Gaming Wrapped",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(surface, RoundedCornerShape(18.dp))
                    .padding(16.dp)
            ) {
                Text(
                    "Most Played Game",
                    color = Color.Gray,
                    fontSize = 12.sp
                )

                Text(
                    report.mostPlayedGame,
                    color = accent,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    "Favorite Platform: ${report.favoritePlatform}",
                    color = Color.White
                )

                Spacer(Modifier.height(10.dp))

                report.achievements.forEach {
                    Text(
                        "🏆 $it",
                        color = Color.White,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(vertical = 3.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun StatsLine(
    title: String,
    count: Int,
    accent: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, color = Color.LightGray)
        Text(
            count.toString(),
            color = accent,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun SettingsScreen(
    settings: AppSettings,
    themeId: String,
    accent: Color,
    surface: Color,
    usageEnabled: Boolean,
    onThemeChange: (String) -> Unit,
    onLanguageChange: (String) -> Unit,
    onSettingChange: (String, Boolean) -> Unit,
    onUsageAccess: () -> Unit,
    onSyncUsage: () -> Unit,
    onExport: () -> Unit,
    onImport: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp),
        contentPadding = PaddingValues(vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        item {
            PageTitle(
                "Settings",
                "Customize your GameShelf",
                accent
            )
        }

        item {
            SettingsSection("Appearance", surface)

            Text(
                "Accent Theme",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )

            ThemeManager.getAllThemes().forEach { theme ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onThemeChange(theme.id)
                        }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(24.dp)
                            .background(
                                theme.primary,
                                RoundedCornerShape(8.dp)
                            )
                    )

                    Spacer(Modifier.width(12.dp))

                    Text(
                        theme.name,
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )

                    if (themeId == theme.id) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = null,
                            tint = theme.primary
                        )
                    }
                }
            }
        }

        item {
            SettingsSection("Language", surface)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onLanguageChange("en") },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (settings.languageCode == "en") accent else surface
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("English")
                }

                Button(
                    onClick = { onLanguageChange("ar") },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (settings.languageCode == "ar") accent else surface
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("العربية")
                }
            }
        }

        item {
            SettingsSection("Preferences", surface)

            SettingSwitch(
                "Auto Track Playtime",
                settings.autoTrackPlaytime,
                accent
            ) {
                onSettingChange("auto_track_playtime", it)
            }

            SettingSwitch(
                "Notifications",
                settings.notificationsEnabled,
                accent
            ) {
                onSettingChange("notifications_enabled", it)
            }

            SettingSwitch(
                "Confirm Before Delete",
                settings.confirmBeforeDelete,
                accent
            ) {
                onSettingChange("confirm_before_delete", it)
            }

            SettingSwitch(
                "Show Recently Played",
                settings.showRecentlyPlayed,
                accent
            ) {
                onSettingChange("show_recently_played", it)
            }

            SettingSwitch(
                "Compact Game Cards",
                settings.compactGameCards,
                accent
            ) {
                onSettingChange("compact_game_cards", it)
            }

            SettingSwitch(
                "Show Playtime",
                settings.showPlaytime,
                accent
            ) {
                onSettingChange("show_playtime", it)
            }
        }

        item {
            SettingsSection("Playtime Tracking", surface)

            Text(
                if (usageEnabled) {
                    "Usage Access is enabled"
                } else {
                    "Usage Access permission is required"
                },
                color = if (usageEnabled) accent else Color(0xFFFFB45C)
            )

            Button(
                onClick = onUsageAccess,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = surface
                )
            ) {
                Text("Open Usage Access Settings")
            }

            Button(
                onClick = onSyncUsage,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent
                )
            ) {
                Icon(Icons.Default.Sync, null)
                Spacer(Modifier.width(8.dp))
                Text("Sync Playtime")
            }
        }

        item {
            SettingsSection("Backup & Restore", surface)

            Button(
                onClick = onExport,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent
                )
            ) {
                Icon(Icons.Default.FileUpload, null)
                Spacer(Modifier.width(8.dp))
                Text("Export Backup")
            }

            Button(
                onClick = onImport,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = surface
                )
            ) {
                Icon(Icons.Default.FileDownload, null)
                Spacer(Modifier.width(8.dp))
                Text("Import Backup")
            }
        }
    }
}

@Composable
fun SettingsSection(
    title: String,
    surface: Color
) {
    Text(
        title,
        color = Color.White,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 10.dp, bottom = 8.dp)
    )
}

@Composable
fun SettingSwitch(
    title: String,
    checked: Boolean,
    accent: Color,
    onChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            color = Color.White,
            modifier = Modifier.weight(1f),
            fontSize = 14.sp
        )

        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = accent,
                checkedTrackColor = accent.copy(alpha = 0.35f)
            )
        )
    }
}

@Composable
fun EmptyMessage(
    title: String,
    subtitle: String,
    accent: Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(25.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Default.SportsEsports,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(45.dp)
        )

        Spacer(Modifier.height(12.dp))

        Text(
            title,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )

        Text(
            subtitle,
            color = Color.Gray,
            fontSize = 12.sp
        )
    }
}
