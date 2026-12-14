package com.gameshelf.app

import com.gameshelf.app.core.data.BackupManager
import com.gameshelf.app.core.data.GameStorage
import com.gameshelf.app.core.model.Game
import com.gameshelf.app.core.platform.InstalledGamesScanner
import com.gameshelf.app.core.platform.UsageTracker
import com.gameshelf.app.core.settings.LanguageManager
import com.gameshelf.app.core.settings.SettingsManager
import com.gameshelf.app.core.settings.ThemeManager
import com.gameshelf.app.feature.library.GameDetailsScreen
import com.gameshelf.app.feature.library.GameEditor
import com.gameshelf.app.feature.library.GameGridScreen
import com.gameshelf.app.feature.screens.HomeScreen
import com.gameshelf.app.feature.screens.StatsScreen
import com.gameshelf.app.feature.screens.WishlistScreen
import com.gameshelf.app.feature.settings.SettingsScreen
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp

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
    val context = LocalContext.current
    val storage = remember { GameStorage(context) }
    val usageTracker = remember { UsageTracker(context) }

    var games by remember { mutableStateOf(storage.getGames()) }
    var selectedPage by remember { mutableStateOf("Home") }
    var editingGame by remember { mutableStateOf<Game?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var gameToDelete by remember { mutableStateOf<Game?>(null) }
    var selectedGameId by remember { mutableStateOf<String?>(null) }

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

    val selectedGame = games.firstOrNull { it.id == selectedGameId }

    fun refreshGames() {
        games = storage.getGames()
    }

    fun refreshSettings() {
        settings = SettingsManager.getSettings(context)
    }

    // Scan installed games once when the app opens.
    LaunchedEffect(Unit) {
        val added = InstalledGamesScanner.scanAndAdd(context, storage)
        if (added > 0) refreshGames()
    }

    // Sync once when the app opens if automatic tracking is enabled.
    LaunchedEffect(settings.autoTrackPlaytime) {
        if (settings.autoTrackPlaytime && usageTracker.hasUsageAccess()) {
            usageTracker.syncTodayPlaytime(storage)
            refreshGames()
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use {
                    it.write(storage.exportData())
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
                val json = context.contentResolver.openInputStream(uri)
                    ?.bufferedReader()
                    ?.use { it.readText() }

                if (!json.isNullOrBlank() &&
                    BackupManager.restoreFromJson(context, json)
                ) {
                    refreshGames()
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
        Box(modifier = Modifier.fillMaxSize()) {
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
                            Icon(Icons.Default.Add, contentDescription = "Add Game")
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
                            showRecentlyPlayed = settings.showRecentlyPlayed,
                            onOpenLibrary = { selectedPage = "Library" }
                        )

                        "Library" -> GameGridScreen(
                            games = games,
                            accent = accent,
                            surface = surface,
                            onOpen = { game -> selectedGameId = game.id }
                        )

                        "Wishlist" -> WishlistScreen(
                            games = games,
                            accent = accent,
                            surface = surface,
                            showPlaytime = settings.showPlaytime,
                            compactCards = settings.compactGameCards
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
                                refreshSettings()
                            },
                            onLanguageChange = { code ->
                                LanguageManager.applyLanguage(context, code)
                                refreshSettings()
                            },
                            onSettingChange = { key, value ->
                                SettingsManager.updateSetting(context, key, value)
                                refreshSettings()
                            },
                            onUsageAccess = {
                                usageTracker.openUsageAccessSettings()
                            },
                            onSyncUsage = {
                                if (usageTracker.hasUsageAccess()) {
                                    usageTracker.syncTodayPlaytime(storage)
                                    refreshGames()
                                } else {
                                    usageTracker.openUsageAccessSettings()
                                }
                            },
                            onExport = {
                                exportLauncher.launch("gameshelf_backup.json")
                            },
                            onImport = {
                                importLauncher.launch(
                                    arrayOf("application/json", "text/json")
                                )
                            }
                        )
                    }
                }
            }

            // Details page, drawn on top of everything.
            if (selectedGame != null) {
                GameDetailsScreen(
                    game = selectedGame,
                    accent = accent,
                    surface = surface,
                    background = background,
                    onBack = { selectedGameId = null },
                    onEdit = {
                        editingGame = selectedGame
                        showEditor = true
                    },
                    onDelete = {
                        if (settings.confirmBeforeDelete) {
                            gameToDelete = selectedGame
                        } else {
                            storage.deleteGame(selectedGame.id)
                            selectedGameId = null
                            refreshGames()
                        }
                    }
                )
            }

            if (gameToDelete != null) {
                AlertDialog(
                    onDismissRequest = { gameToDelete = null },
                    title = { Text("Delete Game?") },
                    text = {
                        Text("Are you sure you want to delete ${gameToDelete?.title}?")
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                gameToDelete?.let { storage.deleteGame(it.id) }
                                gameToDelete = null
                                selectedGameId = null
                                refreshGames()
                            }
                        ) {
                            Text("Delete", color = Color(0xFFFF647C))
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { gameToDelete = null }) {
                            Text("Cancel")
                        }
                    },
                    containerColor = surface,
                    titleContentColor = Color.White,
                    textContentColor = Color.LightGray
                )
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
}
